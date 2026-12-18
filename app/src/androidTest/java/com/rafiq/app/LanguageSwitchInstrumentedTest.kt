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
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Acceptance A-0.2 (plan 28): the runtime language switch works. Run on API 26 (AppCompat in-process path) and on
 * API 34 and 35 (system LocaleManager path) by CI. Persistence across process death is NOT tested here (manual S5).
 *
 * Lifecycle rules (docs/DECISIONS/0009):
 *  - The switch goes through the product code path `LanguageSwitcher.apply`, issued from the LIVE resumed activity
 *    (on API 33+ AppCompat ignores the call when no activity is alive).
 *  - A locale change recreates the activity, so no Activity or ActivityScenario handle is used as the source of
 *    truth. The lifecycle registry (main thread only) is asked for the currently RESUMED MainActivity every time;
 *    an Activity reference never leaves the main-thread block that read it, only an immutable [Snapshot] does.
 *  - ONE ActivityScenario keeps the app alive and provides `recreate()` for the genuinely new instance. A second
 *    scenario is not launched: in update C the original scenario's activity was destroyed by that
 *    ("Cannot run onActivity since Activity has been destroyed already").
 *
 * Every step logs under tag RafiqLangTest: requested tag, AppCompat, system LocaleManager (API 33+), the
 * activity's resource locales, layout direction, app label and the activity identity.
 */
@RunWith(AndroidJUnit4::class)
class LanguageSwitchInstrumentedTest {

    private companion object {
        const val TAG = "RafiqLangTest"
        const val POLL_MS = 50L
        const val TIMEOUT_MS = 10_000L
    }

    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()

    /** Immutable values read on the main thread from one resumed activity instance. */
    private data class Snapshot(
        val identity: Int,
        val language: String,
        val locales: String,
        val direction: Int,
        val appName: String,
        val appCompat: String,
        val system: String,
    )

    /** Identities (System.identityHashCode) of every MainActivity instance observed so far. Main thread only. */
    private val seenIdentities = linkedSetOf<Int>()

    /** Runs [block] on the main thread and returns its result; failures are rethrown, never swallowed. */
    private fun <T> onMain(block: () -> T): T {
        var result: Result<T>? = null
        instrumentation.runOnMainSync { result = runCatching(block) }
        return result!!.getOrThrow()
    }

    private fun systemLocalesOnMain(): String =
        if (Build.VERSION.SDK_INT >= 33) {
            (instrumentation.targetContext.getSystemService(Context.LOCALE_SERVICE) as LocaleManager)
                .applicationLocales.toLanguageTags()
        } else {
            "n/a(sdk<33)"
        }

    /** The one authoritative live-activity lookup. MAIN THREAD ONLY (registry requirement). Null if none resumed. */
    private fun resumedMainActivityOnMain(): MainActivity? =
        ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(Stage.RESUMED)
            .filterIsInstance<MainActivity>()
            .firstOrNull { it.packageName == instrumentation.targetContext.packageName }

    private fun snapshotOnMain(activity: Activity): Snapshot {
        val c = activity.resources.configuration
        val identity = System.identityHashCode(activity)
        seenIdentities.add(identity)
        return Snapshot(
            identity = identity,
            language = c.locales[0].language,
            locales = c.locales.toLanguageTags(),
            direction = c.layoutDirection,
            appName = activity.getString(R.string.app_name),
            appCompat = AppCompatDelegate.getApplicationLocales().toLanguageTags(),
            system = systemLocalesOnMain(),
        )
    }

    private fun stagesOnMain(): String {
        val registry = ActivityLifecycleMonitorRegistry.getInstance()
        return listOf(Stage.CREATED, Stage.STARTED, Stage.RESUMED, Stage.PAUSED, Stage.STOPPED)
            .joinToString(" ") { "${it.name}=${registry.getActivitiesInStage(it).size}" }
    }

    private fun log(step: String, requested: String, snap: Snapshot?, extra: String = "") {
        Log.i(
            TAG,
            "$step: sdk=${Build.VERSION.SDK_INT} requested='$requested' appCompat='${snap?.appCompat}' system='${snap?.system}' " +
                "resourceLocales='${snap?.locales}' layoutDirection=${snap?.direction} appName='${snap?.appName}' " +
                "identity=${snap?.identity} $extra"
        )
    }

    /** Issues the switch through the product code path, from the currently resumed live activity. */
    private fun switchFromResumedActivity(choice: LanguageChoice) {
        onMain {
            val activity = resumedMainActivityOnMain()
                ?: throw AssertionError("no resumed MainActivity to switch to '${choice.tag}' from (stages: ${stagesOnMain()})")
            log("before switch", choice.tag, snapshotOnMain(activity), "stages[${stagesOnMain()}]")
            LanguageSwitcher.apply(choice)
        }
    }

    /**
     * Polls (bounded, monotonic deadline, short interval) for a resumed MainActivity whose snapshot satisfies
     * [accept]. Returns that fresh snapshot. If none appears before the deadline the test fails with the last
     * observation; a stale snapshot is never returned as a result.
     */
    private fun awaitResumed(step: String, requested: String, accept: (Snapshot) -> Boolean): Snapshot {
        val start = System.nanoTime()
        val deadline = start + TIMEOUT_MS * 1_000_000
        var polls = 0
        var lastSeen: Snapshot? = null
        while (true) {
            val current = onMain { resumedMainActivityOnMain()?.let { snapshotOnMain(it) } }
            if (current != null) lastSeen = current
            if (current != null && accept(current)) {
                val elapsed = (System.nanoTime() - start) / 1_000_000
                log("$step (polls=$polls elapsedMs=$elapsed)", requested, current, "stages[${onMain { stagesOnMain() }}]")
                return current
            }
            if (System.nanoTime() >= deadline) break
            Thread.sleep(POLL_MS)
            polls++
        }
        throw AssertionError("$step: no resumed MainActivity matched within ${TIMEOUT_MS}ms (polls=$polls); last observed (not a result): $lastSeen")
    }

    private fun awaitActivityLanguage(step: String, language: String): Snapshot =
        awaitResumed(step, language) { it.language == language }

    private fun assertLanguageUi(step: String, snap: Snapshot, language: String, direction: Int, appName: String) {
        val state = "$step: $snap"
        assertEquals("language [$state]", language, snap.language)
        assertEquals("layout direction [$state]", direction, snap.direction)
        assertEquals("app name [$state]", appName, snap.appName)
        assertEquals("AppCompat locales [$state]", language, snap.appCompat.substringBefore('-'))
        if (Build.VERSION.SDK_INT >= 33) {
            assertEquals("system LocaleManager [$state]", language, snap.system.substringBefore('-'))
        }
    }

    @Before
    fun startFromSystemLanguage() = resetToSystem()

    @After
    fun cleanUp() {
        // A cleanup failure must not hide the test's own failure; it is logged loudly instead.
        try {
            resetToSystem()
        } catch (t: Throwable) {
            Log.e(TAG, "cleanup failed, locale state may leak into the next run", t)
        }
    }

    /** Uses no activity or scenario: the system service directly on 33+, the in-process store below that. */
    private fun resetToSystem() {
        if (Build.VERSION.SDK_INT >= 33) {
            val manager = instrumentation.targetContext.getSystemService(Context.LOCALE_SERVICE) as LocaleManager
            manager.applicationLocales = LocaleList.getEmptyLocaleList()
        }
        instrumentation.runOnMainSync { AppCompatDelegate.setApplicationLocales(LocaleListCompat.getEmptyLocaleList()) }
        instrumentation.waitForIdleSync()
        Log.i(TAG, "reset: sdk=${Build.VERSION.SDK_INT} system='${onMain { systemLocalesOnMain() }}'")
    }

    @Test
    fun switchesToArabicWithRightToLeftLayoutAndBackToEnglish() {
        // The scenario only starts and keeps the app alive (and later recreates the activity); it is never asked
        // for an Activity, so a recreated or destroyed instance cannot break the test.
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            // 1-3. initial activity, identity recorded
            val initial = awaitResumed("initial activity", "-") { true }

            // 4-5. Arabic
            switchFromResumedActivity(LanguageChoice.ARABIC)
            val arabic = awaitActivityLanguage("after switch to ar", "ar")
            assertLanguageUi("arabic", arabic, "ar", View.LAYOUT_DIRECTION_RTL, "رفيق")

            // 6-7. English from the currently resumed live activity
            switchFromResumedActivity(LanguageChoice.ENGLISH)
            val english = awaitActivityLanguage("after switch to en", "en")
            assertLanguageUi("english", english, "en", View.LAYOUT_DIRECTION_LTR, "Rafiq")

            // 8-10. genuinely new activity instance that must start in English/LTR
            val seenBefore = onMain { seenIdentities.toSet() }
            scenario.recreate()
            val fresh = awaitResumed("fresh activity after recreate", "en") {
                it.identity !in seenBefore && it.language == "en"
            }
            assertFalse("fresh activity must be a new instance; seen=$seenBefore fresh=${fresh.identity}", fresh.identity in seenBefore)
            assertLanguageUi("fresh english", fresh, "en", View.LAYOUT_DIRECTION_LTR, "Rafiq")
            Log.i(TAG, "identities: initial=${initial.identity} arabic=${arabic.identity} english=${english.identity} fresh=${fresh.identity}")

            // 11-12. round trip back to Arabic from the currently resumed activity
            switchFromResumedActivity(LanguageChoice.ARABIC)
            val arabicAgain = awaitActivityLanguage("after switch back to ar", "ar")
            assertLanguageUi("arabic again", arabicAgain, "ar", View.LAYOUT_DIRECTION_RTL, "رفيق")
        }
        // 13. @After resets the locale state without touching the closed scenario.
    }
}
