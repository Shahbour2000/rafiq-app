package com.rafiq.app

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.rafiq.app.core.data.content.openContentStore
import com.rafiq.app.core.domain.LanguageChoice
import com.rafiq.app.core.domain.content.Library
import org.junit.Assume.assumeFalse
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.runner.RunWith

private const val DATABASE = "content-test.db"
private const val WAIT_MS = 10_000L

/**
 * Gives the app the synthetic content.db before the activity starts. The asset is built by
 * `tools/build_content.py content/schema/fixtures/valid/library.json` into src/androidTest/assets.
 */
private class FixtureLibraryRule : ExternalResource() {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val app get() = instrumentation.targetContext.applicationContext as RafiqApplication

    override fun before() {
        app.deleteDatabase(DATABASE)
        app.testLibrary = Library(
            openContentStore(app, DATABASE) { instrumentation.context.assets.open("content-fixture.db") },
        )
    }

    override fun after() {
        app.testLibrary = null
        app.deleteDatabase(DATABASE)
    }
}

/** The Library in both languages, over Room and a real database file. No religious text is involved. */
@RunWith(AndroidJUnit4::class)
class LibraryScreenTest {

    @get:Rule(order = 0)
    val reset: ExternalResource = ResetAppLocaleRule()

    @get:Rule(order = 1)
    val content: ExternalResource = FixtureLibraryRule()

    @get:Rule(order = 2)
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun aCollectionInArabicShowsNoTranslation() {
        openLibrary(LanguageChoice.ARABIC)
        open(LIBRARY_COLLECTION_TAG + "fixture_collection")
        scrollTo("عينة اختبار ثانية")
        compose.onNodeWithText("×٣").assertIsDisplayed()
        compose.onNodeWithText("Synthetic citation B").assertExists()
        compose.onAllNodesWithText("Test sample two").assertCountEquals(0)
        compose.onAllNodesWithText("Fixture translator").assertCountEquals(0)
    }

    @Test
    fun aCollectionInEnglishShowsTheArabicAndTheTranslationWithItsSource() {
        openLibrary(LanguageChoice.ENGLISH)
        open(LIBRARY_COLLECTION_TAG + "fixture_collection")
        scrollTo("عينة اختبار ثانية")
        compose.onNodeWithText("Test sample two").assertExists()
        compose.onNodeWithText("Synthetic citation B").assertExists()
        compose.onNodeWithText("Fixture translator").assertExists()
        compose.onNodeWithText("×3").assertExists()
        compose.onAllNodesWithText("عينة اختبار لم تراجع").assertCountEquals(0)
    }

    @Test
    fun aContextShowsPrescribedAndGeneralUnderTheirOwnHeadings() {
        openLibrary(LanguageChoice.ENGLISH)
        open(LIBRARY_CONTEXT_TAG + "fixture_parent")
        scrollTo(compose.activity.getString(R.string.library_prescribed_heading))
        scrollTo(compose.activity.getString(R.string.library_prescribed_line, "Fixture child"))
        scrollTo(compose.activity.getString(R.string.library_general_heading))
        scrollTo(compose.activity.getString(R.string.library_general_line, "Fixture parent"))
        compose.onAllNodesWithText("عينة اختبار لم تراجع").assertCountEquals(0)
    }

    @Test
    fun theLibraryShowsTheAttributionInArabic() = theAttributionIsShown(LanguageChoice.ARABIC)

    @Test
    fun theLibraryShowsTheAttributionInEnglish() = theAttributionIsShown(LanguageChoice.ENGLISH)

    private fun theAttributionIsShown(language: LanguageChoice) {
        openLibrary(language)
        compose.waitUntil(WAIT_MS) {
            compose.onAllNodesWithTag(LIBRARY_LIST_TAG).fetchSemanticsNodes().isNotEmpty()
        }
        scrollTo(compose.activity.getString(R.string.library_sources_heading))
        scrollTo("Fixture attribution (https://example.invalid)")
    }

    @Test
    fun backReturnsFromAListToTheLibrary() {
        openLibrary(LanguageChoice.ENGLISH)
        open(LIBRARY_COLLECTION_TAG + "fixture_collection")
        scrollTo("عينة اختبار ثانية")
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        await(LIBRARY_COLLECTION_TAG + "fixture_collection")
    }

    @Test
    fun withoutContentThereIsNoWayIn() {
        val app = compose.activity.application as RafiqApplication
        // Once a reviewed text exists the APK carries content.db, and this case no longer exists in it.
        assumeFalse("the APK bundles content", "content.db" in app.assets.list("").orEmpty())
        app.testLibrary = null
        compose.activityRule.scenario.recreate()
        compose.waitForIdle()
        compose.onAllNodesWithTag(LIBRARY_OPEN_TAG).assertCountEquals(0)
    }

    private fun openLibrary(language: LanguageChoice) {
        InstrumentationRegistry.getInstrumentation().runOnMainSync { LanguageSwitcher.apply(language) }
        LanguageTestSupport.awaitObserved("library", language.tag)
        compose.waitForIdle()
        compose.onNodeWithTag(LIBRARY_OPEN_TAG).performScrollTo().performClick()
    }

    /** content.db is read off the main thread, which the compose clock does not wait for. */
    private fun await(tag: String) {
        compose.waitUntil(WAIT_MS) { compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty() }
    }

    private fun open(tag: String) {
        compose.waitUntil(WAIT_MS) {
            compose.onAllNodesWithTag(LIBRARY_LIST_TAG).fetchSemanticsNodes().isNotEmpty()
        }
        compose.waitUntil(WAIT_MS) {
            runCatching { compose.onNodeWithTag(LIBRARY_LIST_TAG).performScrollToNode(hasTestTag(tag)) }.isSuccess
        }
        compose.onNodeWithTag(tag).performClick()
    }

    private fun scrollTo(text: String) {
        compose.waitUntil(WAIT_MS) {
            runCatching { compose.onNodeWithTag(LIBRARY_LIST_TAG).performScrollToNode(hasText(text)) }.isSuccess
        }
    }
}
