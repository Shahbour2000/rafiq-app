package com.rafiq.app

import android.util.Log
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.rafiq.app.core.data.userdata.RoomTasbeehStore
import com.rafiq.app.core.data.userdata.UserDatabase
import org.junit.Assert.assertEquals
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The count survives a killed process. Two phases, run by tools/ci_emulator_test.sh as separate instrumentation
 * runs on a clean install with `adb shell am force-stop` in between; a plain Gradle run skips both.
 */
@RunWith(AndroidJUnit4::class)
class TasbeehPersistenceInstrumentedTest {

    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private val phase: String? get() = InstrumentationRegistry.getArguments().getString("tasbeehPhase")

    @Test
    fun phase1CountOnScreen() {
        assumeTrue("run by tools/ci_emulator_test.sh with -e tasbeehPhase 1", phase == "1")
        compose.openTasbeeh()
        repeat(TAPS) { compose.onNode(hasTestTag(TASBEEH_BUTTON_TAG)).performClick() }
        compose.waitForIdle()
        assertEquals(TAPS.toString(), compose.shownCount())

        // Wait for the row while the screen is still up, so the pause timer wrote it and not the closing activity.
        val database = UserDatabase.open(InstrumentationRegistry.getInstrumentation().targetContext)
        try {
            val store = RoomTasbeehStore(database)
            compose.waitUntil(LanguageTestSupport.TIMEOUT_MS) {
                store.load("free").counters["free"]?.count == TAPS.toLong()
            }
        } finally {
            database.close()
        }
        Log.i(MARKER, "COUNT_PHASE1_DONE")
    }

    @Test
    fun phase2CountSurvivesProcessDeath() {
        assumeTrue("run by tools/ci_emulator_test.sh with -e tasbeehPhase 2", phase == "2")
        compose.openTasbeeh()
        assertEquals(TAPS.toString(), compose.shownCount())
        Log.i(MARKER, "COUNT_PHASE2_OK")
    }

    private companion object {
        const val MARKER = "RafiqCount"
        const val TAPS = 5
    }
}
