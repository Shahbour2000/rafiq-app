package com.rafiq.app

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.runner.RunWith

/** The screen holds one action, and a tap moves the number by one. */
@RunWith(AndroidJUnit4::class)
class TasbeehScreenTest {

    @get:Rule(order = 0)
    val reset: ExternalResource = ResetAppLocaleRule()

    @get:Rule(order = 1)
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun oneButtonAndATapAddsOne() {
        compose.openTasbeeh()
        compose.onAllNodes(hasClickAction()).assertCountEquals(1)
        val before = compose.shownCount().toLong()
        compose.onNode(hasTestTag(TASBEEH_BUTTON_TAG)).performClick()
        compose.waitForIdle()
        assertEquals((before + 1).toString(), compose.shownCount())
    }
}
