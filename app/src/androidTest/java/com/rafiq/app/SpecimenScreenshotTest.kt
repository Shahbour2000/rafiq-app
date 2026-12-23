package com.rafiq.app

import android.graphics.Bitmap
import android.util.Log
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.runner.RunWith

/**
 * Opens the specimen screen through the real UI, in Arabic and in English, and saves what Android rendered
 * as PNG pages (specimen-<language>-<page>.png) in the app's private files folder.
 *
 * It is evidence for a person to look at, not a pixel comparison: there is no reference image to compare with.
 * Gradle excludes it; tools/ci_emulator_test.sh runs it with `am instrument -e specimenCapture true` and
 * copies the files out before the app is uninstalled.
 */
@RunWith(AndroidJUnit4::class)
class SpecimenScreenshotTest {

    @get:Rule(order = 0)
    val reset: ExternalResource = ResetAppLocaleRule()

    @get:Rule(order = 1)
    val compose = createAndroidComposeRule<MainActivity>()

    private val outputDir: File
        get() = File(InstrumentationRegistry.getInstrumentation().targetContext.filesDir, "specimen")

    @Before
    fun onlyWhenAskedFor() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("specimenCapture") == "true")
    }

    @Test
    fun captureSpecimenInBothLanguages() {
        outputDir.deleteRecursively()
        assertTrue("cannot create $outputDir", outputDir.mkdirs())

        capture(language = "ar", option = "العربية", openButton = "عيّنة الخطوط", back = "رجوع")
        capture(language = "en", option = "English", openButton = "Font specimen", back = "Back")
    }

    private fun capture(language: String, option: String, openButton: String, back: String) {
        val languageOption = hasText(option) and isSelectable()
        awaitNode(languageOption)
        compose.onNode(languageOption).performScrollTo().performClick()
        LanguageTestSupport.awaitObserved("select $language", language)

        val open = hasText(openButton) and hasClickAction()
        awaitNode(open)
        compose.onNode(open).performScrollTo().performClick()

        val screen = hasTestTag(SPECIMEN_TEST_TAG)
        awaitNode(screen)
        var page = 1
        while (true) {
            compose.waitForIdle()
            save(compose.onRoot().captureToImage().asAndroidBitmap(), "specimen-$language-$page.png")
            val node = compose.onNode(screen).fetchSemanticsNode()
            val range = node.config[SemanticsProperties.VerticalScrollAxisRange]
            if (range.value() >= range.maxValue()) break
            assertTrue("the specimen did not reach its end after $MAX_PAGES pages", page < MAX_PAGES)
            // A little less than one screen, so that no line is lost between two pages.
            val step = node.size.height * 0.85f
            compose.onNode(screen).performSemanticsAction(SemanticsActions.ScrollBy) { scrollBy -> scrollBy(0f, step) }
            page++
        }
        Log.i(LanguageTestSupport.TAG, "captured $page specimen page(s) in '$language'")

        compose.onNode(hasText(back) and hasClickAction()).performScrollTo().performClick()
    }

    private fun awaitNode(matcher: SemanticsMatcher) {
        compose.waitUntil(LanguageTestSupport.TIMEOUT_MS) {
            runCatching { compose.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty() }.getOrDefault(false)
        }
    }

    private fun save(bitmap: Bitmap, name: String) {
        File(outputDir, name).outputStream().use { stream ->
            assertTrue("could not write $name", bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream))
        }
    }

    private companion object {
        const val MAX_PAGES = 20
    }
}
