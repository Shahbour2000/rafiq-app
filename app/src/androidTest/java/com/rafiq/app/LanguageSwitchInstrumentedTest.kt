package com.rafiq.app

import android.app.Activity
import android.app.LocaleManager
import android.content.Context
import android.os.Build
import android.os.LocaleList
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry
import androidx.test.runner.lifecycle.Stage
import com.rafiq.app.core.domain.LanguageChoice
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Acceptance A-0.2 (plan 28): the runtime language switch works. Run on API 26 (AppCompat in-process path) and on
 * API 34 (system LocaleManager path) by CI. Persistence across process death is NOT tested here (manual S5).
 *
 * The switch is made from a LIVE activity, as the real app does (the language radio in ShellScreen). On API 33+
 * AppCompatDelegate.setApplicationLocales finds the system LocaleManager through an active activity delegate and
 * silently does nothing when none exists (androidx AppCompatDelegate.getLocaleManagerForApplication returns null),
 * so a switch issued with no live activity is not a valid test of the product. See docs/DECISIONS/0009.
 *
 * Every step logs, under tag RafiqLangTest, the requested tag and the four independent views of the state:
 * AppCompat, system LocaleManager (API 33+), the activity's resource configuration, and the localized label.
 */
@RunWith(AndroidJUnit4::class)
class LanguageSwitchInstrumentedTest {

    private companion object {
        const val TAG = "RafiqLangTest"
        const val POLL_MS = 50L
        const val MAX_POLLS = 200 // 10 s upper bound for the system to recreate the activity
    }

    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()

    /** Values read from one activity instance. */
    private data class Snapshot(val language: String, val locales: String, val direction: Int, val appName: String)

    private fun snapshot(activity: Activity): Snapshot {
        val c = activity.resources.configuration
        return Snapshot(c.locales[0].language, c.locales.toLanguageTags(), c.layoutDirection, activity.getString(R.string.app_name))
    }

    private fun systemLocales(): String =
        if (Build.VERSION.SDK_INT >= 33) {
            val manager = instrumentation.targetContext.getSystemService(Context.LOCALE_SERVICE) as LocaleManager
            manager.applicationLocales.toLanguageTags()
        } else {
            "n/a(sdk<33)"
        }

    private fun liveActivities(): String {
        val registry = ActivityLifecycleMonitorRegistry.getInstance()
        return listOf(Stage.CREATED, Stage.STARTED, Stage.RESUMED, Stage.PAUSED, Stage.STOPPED)
            .joinToString(" ") { "${it.name}=${registry.getActivitiesInStage(it).size}" }
    }

    private fun log(step: String, requested: String, activity: Activity?) {
        val snap = activity?.let { snapshot(it) }
        Log.i(
            TAG,
            "$step: sdk=${Build.VERSION.SDK_INT} requested='$requested' " +
                "appCompat='${AppCompatDelegate.getApplicationLocales().toLanguageTags()}' system='${systemLocales()}' " +
                "resourceLocales='${snap?.locales}' layoutDirection=${snap?.direction} appName='${snap?.appName}' " +
                "activities[${liveActivities()}]"
        )
    }

    /** Issues the switch from the live activity, like the UI does. */
    private fun switchFromActivity(scenario: ActivityScenario<MainActivity>, choice: LanguageChoice) {
        scenario.onActivity { activity ->
            log("before switch", choice.tag, activity)
            LanguageSwitcher.apply(choice)
        }
    }

    /**
     * The system recreates the activity after the locale change, asynchronously. Waits for a condition (the live
     * activity reports the expected language), bounded, logs polls/elapsed, and returns the snapshot of the
     * recreated activity. Not a fixed sleep: it returns as soon as the condition holds.
     */
    private fun awaitActivityLanguage(scenario: ActivityScenario<MainActivity>, expectedLanguage: String): Snapshot {
        val start = System.nanoTime()
        var polls = 0
        var last: Snapshot? = null
        while (polls <= MAX_POLLS) {
            try {
                scenario.onActivity { last = snapshot(it) }
            } catch (e: RuntimeException) {
                // activity between instances while it is being recreated: retry
            }
            if (last?.language == expectedLanguage) break
            Thread.sleep(POLL_MS)
            polls++
        }
        val elapsed = (System.nanoTime() - start) / 1_000_000
        scenario.onActivity { log("after switch (polls=$polls elapsedMs=$elapsed)", expectedLanguage, it) }
        return last ?: error("no activity snapshot after switching to $expectedLanguage (polls=$polls)")
    }

    private fun assertLanguageUi(step: String, snap: Snapshot, language: String, direction: Int, appName: String) {
        val state = "$step: $snap system='${systemLocales()}' appCompat='${AppCompatDelegate.getApplicationLocales().toLanguageTags()}'"
        assertEquals("language [$state]", language, snap.language)
        assertEquals("layout direction [$state]", direction, snap.direction)
        assertEquals("app name [$state]", appName, snap.appName)
        if (Build.VERSION.SDK_INT >= 33) {
            assertEquals("system LocaleManager [$state]", language, systemLocales().substringBefore('-'))
        }
        assertEquals("AppCompat locales [$state]", language, AppCompatDelegate.getApplicationLocales().toLanguageTags().substringBefore('-'))
    }

    @Before
    fun startFromSystemLanguage() = resetToSystem()

    @After
    fun cleanUp() = resetToSystem()

    /** Never depends on a live activity: the system service is used directly on 33+, the in-process store below. */
    private fun resetToSystem() {
        if (Build.VERSION.SDK_INT >= 33) {
            val manager = instrumentation.targetContext.getSystemService(Context.LOCALE_SERVICE) as LocaleManager
            manager.applicationLocales = LocaleList.getEmptyLocaleList()
        }
        instrumentation.runOnMainSync { AppCompatDelegate.setApplicationLocales(LocaleListCompat.getEmptyLocaleList()) }
        instrumentation.waitForIdleSync()
        Log.i(TAG, "reset: system='${systemLocales()}' appCompat='${AppCompatDelegate.getApplicationLocales().toLanguageTags()}'")
    }

    @Test
    fun switchesToArabicWithRightToLeftLayoutAndBackToEnglish() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            // Arabic
            switchFromActivity(scenario, LanguageChoice.ARABIC)
            val arabic = awaitActivityLanguage(scenario, "ar")
            assertLanguageUi("arabic", arabic, "ar", View.LAYOUT_DIRECTION_RTL, "رفيق")

            // English (the step that failed on API 34 before: switch issued with no live activity)
            switchFromActivity(scenario, LanguageChoice.ENGLISH)
            val english = awaitActivityLanguage(scenario, "en")
            assertLanguageUi("english", english, "en", View.LAYOUT_DIRECTION_LTR, "Rafiq")

            // A freshly launched activity, while the first is still alive, must also get English.
            ActivityScenario.launch(MainActivity::class.java).use { fresh ->
                fresh.onActivity { log("fresh activity", "en", it) }
                var snap: Snapshot? = null
                fresh.onActivity { snap = snapshot(it) }
                assertLanguageUi("fresh english", snap!!, "en", View.LAYOUT_DIRECTION_LTR, "Rafiq")
            }

            // Back to Arabic: no stale state after a round trip.
            switchFromActivity(scenario, LanguageChoice.ARABIC)
            val arabicAgain = awaitActivityLanguage(scenario, "ar")
            assertLanguageUi("arabic again", arabicAgain, "ar", View.LAYOUT_DIRECTION_RTL, "رفيق")
        }
    }
}
