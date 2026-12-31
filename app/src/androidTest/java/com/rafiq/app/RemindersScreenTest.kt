package com.rafiq.app

import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.runner.RunWith

/** Opens the screen only: turning a reminder on raises the system's permission dialog on Android 13 and later. */
@RunWith(AndroidJUnit4::class)
class RemindersScreenTest {

    @get:Rule(order = 0)
    val reset: ExternalResource = ResetAppLocaleRule()

    @get:Rule(order = 1)
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun theThreeOccasionsStartSwitchedOff() {
        val open = hasText("Reminders") and hasClickAction()
        compose.waitUntil(LanguageTestSupport.TIMEOUT_MS) {
            compose.onAllNodes(open).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNode(open).performScrollTo().performClick()
        listOf("morning", "evening", "before_sleep").forEach { key ->
            val row = hasTestTag(REMINDER_SWITCH_TAG + key)
            compose.waitUntil(LanguageTestSupport.TIMEOUT_MS) {
                compose.onAllNodes(row).fetchSemanticsNodes().isNotEmpty()
            }
            compose.onNode(row).performScrollTo().assertIsOff()
        }

        // Quiet hours raise no dialog. They are turned off again, so the next run starts the same.
        val quiet = hasTestTag(REMINDER_SWITCH_TAG + REMINDER_QUIET_KEY)
        val from = hasText("From: 23:00")
        compose.onNode(quiet).performScrollTo().assertIsOff().performClick()

        compose.waitUntil(LanguageTestSupport.TIMEOUT_MS) {
            compose.onAllNodes(from).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNode(quiet).performScrollTo().assertIsOn().performClick()
        compose.waitUntil(LanguageTestSupport.TIMEOUT_MS) {
            compose.onAllNodes(from).fetchSemanticsNodes().isEmpty()
        }
    }
}
