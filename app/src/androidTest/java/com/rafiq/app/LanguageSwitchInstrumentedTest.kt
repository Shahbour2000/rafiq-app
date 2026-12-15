package com.rafiq.app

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
    }

    @Test
    fun switchesToArabicWithRightToLeftLayoutAndBackToEnglish() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            switchTo("ar")
            // The activity is recreated by the switch; read the live one.
            ActivityScenario.launch(MainActivity::class.java).use { arabic ->
                arabic.onActivity { activity ->
                    assertEquals("ar", activity.resources.configuration.locales[0].language)
                    assertEquals(View.LAYOUT_DIRECTION_RTL, activity.resources.configuration.layoutDirection)
                    assertEquals("رفيق", activity.getString(R.string.app_name))
                }
            }
            switchTo("en")
            ActivityScenario.launch(MainActivity::class.java).use { english ->
                english.onActivity { activity ->
                    assertEquals("en", activity.resources.configuration.locales[0].language)
                    assertEquals(View.LAYOUT_DIRECTION_LTR, activity.resources.configuration.layoutDirection)
                    assertEquals("Rafiq", activity.getString(R.string.app_name))
                }
            }
            scenario.close()
        }
    }
}
