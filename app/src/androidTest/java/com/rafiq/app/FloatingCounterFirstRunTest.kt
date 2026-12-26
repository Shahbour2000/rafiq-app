package com.rafiq.app

import android.provider.Settings
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assume.assumeFalse
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.runner.RunWith

/**
 * Without the overlay permission, asking for the floating counter explains first, and cancelling leaves the app as
 * it was. Granting, the window itself and the tile are checked by hand on a phone.
 */
@RunWith(AndroidJUnit4::class)
class FloatingCounterFirstRunTest {

    @get:Rule(order = 0)
    val reset: ExternalResource = ResetAppLocaleRule()

    @get:Rule(order = 1)
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun cancellingTheExplanationLeavesTheAppAsItWas() {
        compose.activityRule.scenario.onActivity { assumeFalse(Settings.canDrawOverlays(it)) }
        val start = hasText("Floating counter") and hasClickAction()
        val cancel = hasText("Cancel") and hasClickAction()
        compose.waitUntil(LanguageTestSupport.TIMEOUT_MS) { compose.onAllNodes(start).fetchSemanticsNodes().isNotEmpty() }
        compose.onNode(start).performScrollTo().performClick()
        compose.onNode(cancel).performClick()
        compose.waitForIdle()
        compose.onNode(cancel).assertDoesNotExist()
        compose.onNode(start).assertExists()
    }
}
