package com.rafiq.app

import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.rafiq.app.core.domain.prayer.CalculationMethod
import com.rafiq.app.core.domain.schedule.Prayer
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.runner.RunWith

/** A typed place gives the day's times on the phone. It is removed at the end, so the next run starts the same. */
@RunWith(AndroidJUnit4::class)
class PrayerScreenTest {

    @get:Rule(order = 0)
    val reset: ExternalResource = ResetAppLocaleRule()

    @get:Rule(order = 1)
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun aTypedPlaceShowsTheDaysTimes() {
        val open = hasText("Prayer times") and hasClickAction()
        await(open)
        compose.onNode(open).performScrollTo().performClick()

        await(hasTestTag(PRAYER_LATITUDE_TAG))
        compose.onNode(hasTestTag(PRAYER_LATITUDE_TAG)).performScrollTo().performTextReplacement("30.0444")
        compose.onNode(hasTestTag(PRAYER_LONGITUDE_TAG)).performScrollTo().performTextReplacement("31.2357")
        compose.onNode(hasTestTag(PRAYER_METHOD_TAG + CalculationMethod.EGYPTIAN.name))
            .performScrollTo().performClick()
        compose.onNode(hasTestTag(PRAYER_SAVE_TAG)).performScrollTo().performClick()

        Prayer.values().forEach {
            await(hasTestTag(PRAYER_TIME_TAG + it.name))
        }
        compose.onNode(hasTestTag(PRAYER_REMOVE_TAG)).performScrollTo().performClick()
        compose.waitUntil(LanguageTestSupport.TIMEOUT_MS) {
            compose.onAllNodes(hasTestTag(PRAYER_REMOVE_TAG)).fetchSemanticsNodes().isEmpty()
        }
    }

    private fun await(matcher: SemanticsMatcher) {
        compose.waitUntil(LanguageTestSupport.TIMEOUT_MS) {
            compose.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty()
        }
    }
}
