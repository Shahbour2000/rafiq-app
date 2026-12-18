package com.rafiq.app

import android.app.LocaleManager
import android.content.Context
import android.os.Build
import android.os.LocaleList
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry
import androidx.test.runner.lifecycle.Stage
import org.junit.Assert.assertEquals
import org.junit.rules.ExternalResource

/**
 * Shared, activity-lifecycle-safe observation helpers for the UI-driven language tests (0009, gaps G1-G3).
 * Same rules as LanguageSwitchInstrumentedTest: the lifecycle registry is read on the main thread only, an Activity
 * never leaves that block (only the immutable [Observed] does), polling has a monotonic bounded deadline.
 */
internal object LanguageTestSupport {
    const val TAG = "RafiqLangUiTest"
    const val TIMEOUT_MS = 10_000L
    private const val POLL_MS = 50L

    /** What one RESUMED MainActivity instance shows. [decorDirection] is the real window's resolved direction. */
    data class Observed(
        val language: String,
        val direction: Int,
        val decorDirection: Int,
        val appName: String,
        val appCompat: String,
    )

    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()

    private fun <T> onMain(block: () -> T): T {
        var result: Result<T>? = null
        instrumentation.runOnMainSync { result = runCatching(block) }
        return result!!.getOrThrow()
    }

    /** Null while no MainActivity is RESUMED (for example during the recreation after a language change). */
    fun observeResumed(): Observed? = onMain {
        ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(Stage.RESUMED)
            .filterIsInstance<MainActivity>()
            .firstOrNull { it.packageName == instrumentation.targetContext.packageName }
            ?.let { activity ->
                val config = activity.resources.configuration
                Observed(
                    language = config.locales[0].language,
                    direction = config.layoutDirection,
                    decorDirection = activity.window.decorView.layoutDirection,
                    appName = activity.getString(R.string.app_name),
                    appCompat = AppCompatDelegate.getApplicationLocales().toLanguageTags(),
                )
            }
    }

    /** Polls until a RESUMED MainActivity shows [language]; fails with the last observation if the bound passes. */
    fun awaitObserved(step: String, language: String): Observed {
        val start = System.nanoTime()
        val deadline = start + TIMEOUT_MS * 1_000_000
        var last: Observed? = null
        while (true) {
            val current = observeResumed()
            if (current != null) last = current
            if (current != null && current.language == language) {
                Log.i(TAG, "$step: reached '$language' after ${(System.nanoTime() - start) / 1_000_000} ms: $current")
                return current
            }
            if (System.nanoTime() >= deadline) break
            Thread.sleep(POLL_MS)
        }
        throw AssertionError("$step: no resumed MainActivity showed '$language' within ${TIMEOUT_MS}ms; last observed: $last")
    }

    /**
     * Language, label, configuration direction AND the window's resolved direction must all agree.
     * [storedOverride] is the app-level language that must be stored: a tag for an explicit choice, "" for "system default"
     * (no override), so the "system" state is distinguished from an explicit choice that happens to match it.
     */
    fun assertShows(step: String, o: Observed, language: String, rtl: Boolean, appName: String, storedOverride: String) {
        val direction = if (rtl) View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR
        val state = "$step: $o"
        assertEquals("language [$state]", language, o.language)
        assertEquals("configuration layout direction [$state]", direction, o.direction)
        assertEquals("window layout direction [$state]", direction, o.decorDirection)
        assertEquals("app name [$state]", appName, o.appName)
        assertEquals("stored app language override [$state]", storedOverride, o.appCompat.substringBefore('-'))
    }

    /** No activity or scenario involved: the system service directly on 33+, AppCompat's in-process store below. */
    fun resetAppLocaleToSystem() {
        val target = instrumentation.targetContext
        if (Build.VERSION.SDK_INT >= 33) {
            val manager = target.getSystemService(Context.LOCALE_SERVICE) as LocaleManager
            manager.applicationLocales = LocaleList.getEmptyLocaleList()
            assertEquals("reset must leave no system app locale", "", manager.applicationLocales.toLanguageTags())
        }
        instrumentation.runOnMainSync { AppCompatDelegate.setApplicationLocales(LocaleListCompat.getEmptyLocaleList()) }
        instrumentation.waitForIdleSync()
    }
}

/** Resets the app locale before the activity launches and after the test; use as the OUTER rule (order = 0). */
internal class ResetAppLocaleRule : ExternalResource() {
    override fun before() = LanguageTestSupport.resetAppLocaleToSystem()
    override fun after() = LanguageTestSupport.resetAppLocaleToSystem()
}
