package com.rafiq.app

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo

/** Steps shared by the counter's UI tests. The CI emulators run in English. */
internal fun AndroidComposeTestRule<*, *>.openTasbeeh() {
    val open = hasText("Tasbeeh") and hasClickAction()
    waitUntil(LanguageTestSupport.TIMEOUT_MS) { onAllNodes(open).fetchSemanticsNodes().isNotEmpty() }
    onNode(open).performScrollTo().performClick()
    // The button is enabled once the stored count has been read.
    val ready = hasTestTag(TASBEEH_BUTTON_TAG) and isEnabled()
    waitUntil(LanguageTestSupport.TIMEOUT_MS) { onAllNodes(ready).fetchSemanticsNodes().isNotEmpty() }
}

internal fun AndroidComposeTestRule<*, *>.shownCount(): String =
    onNode(hasTestTag(TASBEEH_COUNT_TAG)).fetchSemanticsNode()
        .config[SemanticsProperties.Text].joinToString("") { it.text }
