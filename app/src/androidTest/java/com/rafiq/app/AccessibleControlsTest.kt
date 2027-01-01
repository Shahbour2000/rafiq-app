package com.rafiq.app

import android.os.ParcelFileDescriptor
import android.provider.Settings
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.rafiq.app.core.domain.LanguageChoice
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.runner.RunWith

private fun setFontScale(scale: Float) {
    val output = InstrumentationRegistry.getInstrumentation().uiAutomation
        .executeShellCommand("settings put system font_scale $scale")
    // Reading to the end is what waits for the command.
    ParcelFileDescriptor.AutoCloseInputStream(output).use { it.readBytes() }
}

/** The emulator is shared by the other tests, so the size goes back whatever happens. */
private class NormalFontRule : ExternalResource() {
    override fun before() = setFontScale(1f)
    override fun after() = setFontScale(1f)
}

/**
 * Every control has words for TalkBack and is at least 48 dp each way, in both languages (plan 16, 25). Walks the
 * screens that need no content: the shell, the explanation dialog, the counter, reminders and the specimen.
 * The layout size is measured, not the touch bounds, which Compose widens by itself and so would always pass.
 * Problems are collected over the whole walk, so that one run names them all.
 *
 * The same walk at twice the font size also looks for text cut off at the bottom of its space.
 */
@RunWith(AndroidJUnit4::class)
class AccessibleControlsTest {

    @get:Rule(order = 0)
    val reset: ExternalResource = ResetAppLocaleRule()

    @get:Rule(order = 1)
    val font: ExternalResource = NormalFontRule()

    @get:Rule(order = 2)
    val compose = createAndroidComposeRule<MainActivity>()

    private val problems = mutableListOf<String>()

    @Test
    fun everyControlIsNamedAndBigEnoughInArabic() = walk(LanguageChoice.ARABIC)

    @Test
    fun everyControlIsNamedAndBigEnoughInEnglish() = walk(LanguageChoice.ENGLISH)

    @Test
    fun nothingIsCutAtTwiceTheFontSizeInArabic() = walkAtTwiceTheFontSize(LanguageChoice.ARABIC)

    @Test
    fun nothingIsCutAtTwiceTheFontSizeInEnglish() = walkAtTwiceTheFontSize(LanguageChoice.ENGLISH)

    private fun walkAtTwiceTheFontSize(language: LanguageChoice) {
        setFontScale(2f)
        // The activity is recreated with the new size.
        compose.waitUntil(LanguageTestSupport.TIMEOUT_MS) {
            runCatching { compose.activity.resources.configuration.fontScale == 2f }.getOrDefault(false)
        }
        walk(language)
    }

    private fun walk(language: LanguageChoice) {
        InstrumentationRegistry.getInstrumentation().runOnMainSync { LanguageSwitcher.apply(language) }
        LanguageTestSupport.awaitObserved("controls", language.tag)
        compose.waitForIdle()

        await(button(R.string.reminder_channel))
        // Three languages, the counter, the floating counter, reminders and the specimen.
        check("shell", atLeast = 7)
        explanationDialog()

        open(R.string.tasbeeh_title)
        await(hasTestTag(TASBEEH_BUTTON_TAG))
        // This screen does not scroll, so both have to be on it at any size.
        compose.onNode(hasTestTag(TASBEEH_COUNT_TAG)).assertIsDisplayed()
        compose.onNode(hasTestTag(TASBEEH_BUTTON_TAG)).assertIsDisplayed()
        check("tasbeeh", atLeast = 1)
        back()

        reminders()

        open(R.string.open_specimen)
        await(hasTestTag(SPECIMEN_TEST_TAG))
        check("specimen", atLeast = 1)
        back()

        assertEquals("controls without a name or under 48 dp, and cut text", emptyList<String>(), problems)
    }

    /** The dialog is shown only while the overlay is not allowed, as on a fresh emulator. */
    private fun explanationDialog() {
        var allowed = false
        compose.activityRule.scenario.onActivity { allowed = Settings.canDrawOverlays(it) }
        if (allowed) return
        open(R.string.floating_counter)
        val cancel = button(android.R.string.cancel)
        await(cancel)
        check("floating explanation", atLeast = 2)
        compose.onNode(cancel).performClick()
        compose.waitForIdle()
    }

    /** With quiet hours on, for their two times, and off again so the next test starts the same. */
    private fun reminders() {
        open(R.string.reminder_channel)
        val quiet = hasTestTag(REMINDER_SWITCH_TAG + REMINDER_QUIET_KEY)
        await(quiet)
        compose.onNode(quiet).performScrollTo().performClick()
        // Three switches with a time each, the quiet switch and its two times.
        compose.waitUntil(LanguageTestSupport.TIMEOUT_MS) { controls() >= 9 }
        check("reminders", atLeast = 9)
        compose.onNode(quiet).performScrollTo().performClick()
        compose.waitUntil(LanguageTestSupport.TIMEOUT_MS) { controls() < 9 }
        back()
    }

    /** A text given less height than its lines need. */
    private fun cutText(screen: String) {
        val texts = compose.onAllNodes(
            SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult),
            useUnmergedTree = true,
        ).fetchSemanticsNodes()
        texts.forEach { node ->
            val layouts = mutableListOf<TextLayoutResult>()
            compose.runOnUiThread { node.config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts) }
            if (layouts.firstOrNull()?.didOverflowHeight == true) {
                problems += "$screen: cut text '${layouts.first().layoutInput.text.text}'"
            }
        }
    }

    private fun check(screen: String, atLeast: Int) {
        cutText(screen)
        val smallest = with(compose.density) { 48.dp.roundToPx() }
        val nodes = compose.onAllNodes(hasClickAction()).fetchSemanticsNodes()
        if (nodes.size < atLeast) problems += "$screen: ${nodes.size} controls, expected at least $atLeast"
        nodes.forEach { node ->
            val words = node.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } +
                node.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty()
            val name = words.joinToString(" ").trim()
            if (name.isEmpty() || node.size.width < smallest || node.size.height < smallest) {
                problems += "$screen: '$name' is ${node.size.width}x${node.size.height} px, least $smallest"
            }
        }
    }

    private fun controls() = compose.onAllNodes(hasClickAction()).fetchSemanticsNodes().size

    private fun button(label: Int): SemanticsMatcher = hasText(compose.activity.getString(label)) and hasClickAction()

    private fun open(label: Int) {
        val target = button(label)
        await(target)
        compose.onNode(target).performScrollTo().performClick()
        compose.waitForIdle()
    }

    private fun back() {
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()
    }

    private fun await(matcher: SemanticsMatcher) {
        compose.waitUntil(LanguageTestSupport.TIMEOUT_MS) {
            runCatching { compose.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty() }.getOrDefault(false)
        }
    }
}
