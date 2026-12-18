package com.rafiq.app

import android.os.Process
import android.util.Log
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.rafiq.app.LanguageTestSupport.assertShows
import com.rafiq.app.LanguageTestSupport.awaitObserved
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * A-0.2 persistence across PROCESS DEATH (acceptance S5 on an emulator; 0009 gap G2). One JVM cannot survive its own
 * force-stop, so this class has two phases that tools/ci_emulator_test.sh runs as SEPARATE instrumentation runs with
 * `adb shell am force-stop com.rafiq.app` in between:
 *   phase 1: tap the Arabic option on a clean install and let the platform persist it;
 *   phase 2: a brand-new process starts the app; with no tap at all it must already be Arabic/RTL with Arabic selected.
 * On API 26-32 this exercises AppCompat's own storage (AppLocalesMetadataHolderService, autoStoreLocales); on API
 * 33+ the system LocaleManager. It does NOT replace the manual S5/S6 on a physical device (device reboot, MagicOS).
 *
 * Phases run only when the runner argument `persistencePhase` is 1 or 2; a plain Gradle run skips them (the script
 * also excludes this class there). Each phase logs a marker under tag RafiqPersist that the script requires, so a
 * skipped phase can never be mistaken for a pass. There is deliberately no cleanup here: the script uninstalls.
 */
@RunWith(AndroidJUnit4::class)
class LanguagePersistenceInstrumentedTest {

    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private val phase: String? get() = InstrumentationRegistry.getArguments().getString("persistencePhase")

    private fun option(label: String): SemanticsMatcher = hasText(label) and isSelectable()

    private fun awaitNode(matcher: SemanticsMatcher) {
        compose.waitUntil(LanguageTestSupport.TIMEOUT_MS) {
            runCatching { compose.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty() }.getOrDefault(false)
        }
    }

    @Test
    fun phase1SelectArabicThroughUi() {
        assumeTrue("run by tools/ci_emulator_test.sh with -e persistencePhase 1", phase == "1")
        // Clean install: no override, so the system language (English on the CI emulators). Otherwise the next
        // phase could not tell persistence from the default.
        awaitNode(hasText("Language"))
        assertShows("phase 1 clean start", awaitObserved("phase 1 start", "en"), "en", rtl = false, appName = "Rafiq", storedOverride = "")

        awaitNode(option("العربية"))
        compose.onNode(option("العربية")).performClick()
        awaitNode(hasText("اللغة"))
        assertShows("phase 1 after tap", awaitObserved("phase 1 tap Arabic", "ar"), "ar", rtl = true, appName = "رفيق", storedOverride = "ar")
        compose.onNode(option("العربية")).assertIsSelected()

        // AppCompat (API 26-32) writes its store on a background executor and exposes no flush or callback; give it
        // a bounded moment before the script kills the process. API 33+ hands the value to the system synchronously.
        Thread.sleep(FLUSH_MS)
        Log.i(MARKER, "PHASE1_DONE pid=${Process.myPid()}")
    }

    @Test
    fun phase2ArabicSurvivesProcessDeath() {
        assumeTrue("run by tools/ci_emulator_test.sh with -e persistencePhase 2", phase == "2")
        // No reset and no tap: whatever the new process starts with is what was persisted.
        awaitNode(hasText("اللغة"))
        assertShows("phase 2 restarted", awaitObserved("phase 2 start", "ar"), "ar", rtl = true, appName = "رفيق", storedOverride = "ar")
        compose.onNode(option("العربية")).assertIsSelected()
        Log.i(MARKER, "PHASE2_OK pid=${Process.myPid()}")
    }

    private companion object {
        const val MARKER = "RafiqPersist"
        const val FLUSH_MS = 3_000L
    }
}
