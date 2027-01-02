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
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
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
 * screens: the shell, the explanation dialog, the counter, reminders, the specimen and, over the synthetic content,
 * the Library.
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
    val content: ExternalResource = FixtureLibraryRule()

    @get:Rule(order = 3)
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
        // Three languages, the counter, the Library, the floating counter, reminders, prayer times and the specimen.
        check("shell", atLeast = 9)
        explanationDialog()
        library()

        open(R.string.tasbeeh_title)
        await(hasTestTag(TASBEEH_BUTTON_TAG))
        // This screen does not scroll, so both have to be on it at any size.
        compose.onNode(hasTestTag(TASBEEH_COUNT_TAG)).assertIsDisplayed()
        compose.onNode(hasTestTag(TASBEEH_BUTTON_TAG)).assertIsDisplayed()
        check("tasbeeh", atLeast = 1)
        back()

        reminders()

        open(R.string.prayer_title)
        await(hasTestTag(PRAYER_LATITUDE_TAG))
        // Two fields, eleven methods, two for Asr and the button.
        check("prayer times", atLeast = 16)
        back()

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

    /** The list of collections, then one of them opened. */
    private fun library() {
        compose.onNodeWithTag(LIBRARY_OPEN_TAG).performScrollTo().performClick()
        val collection = hasTestTag(LIBRARY_COLLECTION_TAG + "fixture_collection")
        scrollInLibrary(collection)
        // Only the tagged rows are controls here: a link inside an attribution is a run of text.
        check("library", atLeast = 1, hasClickAction() and SemanticsMatcher.keyIsDefined(SemanticsProperties.TestTag))
        compose.onNode(collection).performClick()
        scrollInLibrary(hasText("عينة اختبار ثانية"))
        cutText("library collection")
        back()
        scrollInLibrary(collection)
        back()
    }

    /** content.db is read off the main thread, and the list composes only what is near the screen. */
    private fun scrollInLibrary(matcher: SemanticsMatcher) {
        compose.waitUntil(LanguageTestSupport.TIMEOUT_MS) {
            runCatching { compose.onNodeWithTag(LIBRARY_LIST_TAG).performScrollToNode(matcher) }.isSuccess
        }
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

    private fun check(screen: String, atLeast: Int, controls: SemanticsMatcher = hasClickAction()) {
        cutText(screen)
        val smallest = with(compose.density) { 48.dp.roundToPx() }
        val nodes = compose.onAllNodes(controls).fetchSemanticsNodes()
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
