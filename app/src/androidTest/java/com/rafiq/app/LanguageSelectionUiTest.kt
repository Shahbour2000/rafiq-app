package com.rafiq.app

import android.util.Log
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.rafiq.app.LanguageTestSupport.assertShows
import com.rafiq.app.LanguageTestSupport.awaitObserved
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.runner.RunWith

/**
 * A-0.2 through the REAL user flow (0009 gap G1): the test taps the radio options rendered by ShellScreen inside the
 * real MainActivity, so a wrong option-to-language mapping, a missing click handler, a stale selected state or a lost
 * selection after recreation fails here. LanguageSwitchInstrumentedTest calls LanguageSwitcher.apply directly and
 * cannot detect any of those.
 *
 * Observable results checked after every tap: the localized title in the new composition, the selected option, and
 * the resumed activity's resource locale, app label, configuration direction and window direction.
 *
 * Assumes the CI emulators' system language is English (the first step asserts it with a clear message).
 * Persistence across process death is in LanguagePersistenceInstrumentedTest.
 */
@RunWith(AndroidJUnit4::class)
class LanguageSelectionUiTest {

    // Outer rule: the locale is reset BEFORE the activity launches (a reset with a live activity would recreate it).
    @get:Rule(order = 0)
    val reset: ExternalResource = ResetAppLocaleRule()

    @get:Rule(order = 1)
    val compose = createAndroidComposeRule<MainActivity>()

    // Expectations are written out, not read from resources: the target context's resources follow the app locale
    // on API 33+. The native names are translatable="false", so they read the same in both languages.
    private val arabicOption = option("العربية")
    private val englishOption = option("English")
    private val systemOptionInEnglish = option("System default")
    private val systemOptionInArabic = option("لغة النظام")

    private fun option(label: String): SemanticsMatcher = hasText(label) and isSelectable()

    /** Waits until a node matches; tolerates the moments with no Compose root while the activity is recreated. */
    private fun awaitNode(matcher: SemanticsMatcher) {
        compose.waitUntil(LanguageTestSupport.TIMEOUT_MS) {
            runCatching { compose.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty() }.getOrDefault(false)
        }
    }

    private fun tap(matcher: SemanticsMatcher) {
        awaitNode(matcher)
        compose.onNode(matcher).performClick()
    }

    @Test
    fun tappingEachLanguageOptionAppliesThatLanguageAndDirection() {
        // 0. Start: no app override, so the system language, which must be English for the rest to be meaningful.
        awaitNode(hasText("Language"))
        val initial = awaitObserved("initial", "en")
        assertShows("initial", initial, "en", rtl = false, appName = "Rafiq", storedOverride = "")
        compose.onNode(systemOptionInEnglish).assertIsSelected()

        // 1. Arabic option -> Arabic UI, RTL, Arabic selected.
        tap(arabicOption)
        awaitNode(hasText("اللغة"))
        assertShows("tap Arabic", awaitObserved("tap Arabic", "ar"), "ar", rtl = true, appName = "رفيق", storedOverride = "ar")
        compose.onNode(arabicOption).assertIsSelected()

        // 2. English option -> English UI, LTR, English selected (an explicit choice, not "system").
        tap(englishOption)
        awaitNode(hasText("Language"))
        assertShows("tap English", awaitObserved("tap English", "en"), "en", rtl = false, appName = "Rafiq", storedOverride = "en")
        compose.onNode(englishOption).assertIsSelected()

        // 3. Arabic again, then the system option, tapped in Arabic: back to the system language, no override.
        tap(arabicOption)
        awaitNode(hasText("اللغة"))
        assertShows("tap Arabic again", awaitObserved("tap Arabic again", "ar"), "ar", rtl = true, appName = "رفيق", storedOverride = "ar")
        tap(systemOptionInArabic)
        awaitNode(hasText("Language"))
        assertShows("tap System", awaitObserved("tap System", "en"), "en", rtl = false, appName = "Rafiq", storedOverride = "")
        compose.onNode(systemOptionInEnglish).assertIsSelected()
        Log.i(LanguageTestSupport.TAG, "all three options verified through the UI")
    }
}
