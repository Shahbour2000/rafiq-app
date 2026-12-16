package com.rafiq.app

import android.app.Activity
import android.app.LocaleManager
import android.content.Context
import android.os.Build
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Acceptance A-0.2 (plan 28): the runtime language switch works. Run on API 26 (AppCompat storage path)
 * and on a 13+ image (system LocaleManager path) by CI. Persistence across process death is NOT tested here
 * (manual scenario S5, docs/EXECUTION_GUIDE 11-f).
 */
@RunWith(AndroidJUnit4::class)
class LanguageSwitchInstrumentedTest {
    private companion object {
        const val TAG = "RafiqLangTest"
        const val POLL_MS = 50L
        const val MAX_POLLS = 200 // 10 s upper bound for the system to apply the locale
    }

    @After
    fun resetToSystem() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.getEmptyLocaleList())
        }
    }

    private fun switchTo(tag: String) {
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            LanguageSwitcher.apply(com.rafiq.app.core.domain.LanguageChoice.fromTags(tag))
        }
        InstrumentationRegistry.getInstrumentation().waitForIdleSync()
        awaitSystemLocale(tag)
        Log.i(TAG, "after switchTo($tag): appCompat=${AppCompatDelegate.getApplicationLocales().toLanguageTags()} sdk=${Build.VERSION.SDK_INT}")
    }

    /**
     * From API 33 AppCompat hands the change to the system LocaleManager, which applies it asynchronously; an
     * activity launched before that finished can still get the previous locale. Waits for a condition (the
     * system reports the requested app locale), bounded, and logs how many polls it needed so the logcat
     * artifact shows whether the wait was ever necessary (0 polls = no race). Not a fixed sleep.
     */
    private fun awaitSystemLocale(tag: String) {
        if (Build.VERSION.SDK_INT < 33) return
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val manager = context.getSystemService(Context.LOCALE_SERVICE) as LocaleManager
        val start = System.nanoTime()
        var polls = 0
        while (manager.applicationLocales.toLanguageTags().substringBefore('-') != tag && polls < MAX_POLLS) {
            Thread.sleep(POLL_MS)
            polls++
        }
        val elapsedMs = (System.nanoTime() - start) / 1_000_000
        val actual = manager.applicationLocales.toLanguageTags()
        Log.i(TAG, "awaitSystemLocale($tag): polls=$polls elapsedMs=$elapsedMs systemLocales='$actual'")
        assertEquals("system app locale after switchTo($tag) polls=$polls elapsedMs=$elapsedMs", tag, actual.substringBefore('-'))
    }

    /** One line with every value the assertions use, so a failure shows actual state (logcat + assertion text). */
    private fun describe(step: String, activity: Activity): String {
        val c = activity.resources.configuration
        val line = "$step: sdk=${Build.VERSION.SDK_INT} locales=${c.locales.toLanguageTags()} " +
            "layoutDirection=${c.layoutDirection} appName='${activity.getString(R.string.app_name)}' " +
            "appCompat=${AppCompatDelegate.getApplicationLocales().toLanguageTags()}"
        Log.i(TAG, line)
        return line
    }

    @Test
    fun switchesToArabicWithRightToLeftLayoutAndBackToEnglish() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            switchTo("ar")
            // The activity is recreated by the switch; read the live one.
            ActivityScenario.launch(MainActivity::class.java).use { arabic ->
                arabic.onActivity { activity ->
                    val state = describe("arabic", activity)
                    assertEquals("language [$state]", "ar", activity.resources.configuration.locales[0].language)
                    assertEquals("layout direction [$state]", View.LAYOUT_DIRECTION_RTL, activity.resources.configuration.layoutDirection)
                    assertEquals("app name [$state]", "رفيق", activity.getString(R.string.app_name))
                }
            }
            switchTo("en")
            ActivityScenario.launch(MainActivity::class.java).use { english ->
                english.onActivity { activity ->
                    val state = describe("english", activity)
                    assertEquals("language [$state]", "en", activity.resources.configuration.locales[0].language)
                    assertEquals("layout direction [$state]", View.LAYOUT_DIRECTION_LTR, activity.resources.configuration.layoutDirection)
                    assertEquals("app name [$state]", "Rafiq", activity.getString(R.string.app_name))
                }
            }
            scenario.close()
        }
    }
}
