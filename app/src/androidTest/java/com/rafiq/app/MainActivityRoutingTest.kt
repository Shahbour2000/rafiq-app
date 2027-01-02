package com.rafiq.app

import android.content.Intent
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.rafiq.app.core.data.userdata.openReminderStores
import com.rafiq.app.core.domain.schedule.PriorityClass
import com.rafiq.app.core.domain.schedule.ReminderEntry
import com.rafiq.app.core.domain.schedule.ReminderOutcome
import java.time.Instant
import java.time.LocalDate
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.runner.RunWith

/** Which screen each way into the activity gives. */
@RunWith(AndroidJUnit4::class)
class MainActivityRoutingTest {

    @get:Rule(order = 0)
    val reset: ExternalResource = ResetAppLocaleRule()

    @get:Rule(order = 1)
    val content: ExternalResource = FixtureLibraryRule()

    @get:Rule(order = 2)
    val compose = createEmptyComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val home = button("Font specimen")

    private fun button(text: String) = hasText(text) and hasClickAction()

    private fun await(matcher: SemanticsMatcher) {
        compose.waitUntil(LanguageTestSupport.TIMEOUT_MS) {
            compose.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun ActivityScenario<MainActivity>.back() {
        onActivity { it.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()
    }

    @Test
    fun eachButtonOfTheShellOpensItsScreenWhichOutlivesRecreationAndBackReturns() {
        val screens = listOf(
            button("Tasbeeh") to hasTestTag(TASBEEH_BUTTON_TAG),
            hasTestTag(LIBRARY_OPEN_TAG) to hasTestTag(LIBRARY_LIST_TAG),
            button("Reminders") to hasTestTag(REMINDER_SWITCH_TAG + "morning"),
            button("Prayer times") to hasTestTag(PRAYER_LATITUDE_TAG),
            button("Font specimen") to hasTestTag(SPECIMEN_TEST_TAG),
        )
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            screens.forEach { (open, screen) ->
                await(open)
                compose.onNode(open).performScrollTo().performClick()
                await(screen)

                // A language switch and a rotation recreate the activity.
                scenario.recreate()
                await(screen)

                scenario.back()
                await(home)
            }
        }
    }

    @Test
    fun aTapOnAReminderOpensTheShellAndIsRecordedOnce() {
        val log = openReminderStores(context).log
        val id = "glue-${UUID.randomUUID()}"
        val planned = Instant.ofEpochMilli(System.currentTimeMillis())
        val row = ReminderEntry(
            id, id, PriorityClass.P3, LocalDate.now(), planned, planned, null, null, snoozes = 0,
        )
        log.save(row)
        val tap = Intent(context, MainActivity::class.java)
            .setAction(ReminderReceiver.OPENED)
            .putExtra(ReminderReceiver.TAG, id)
            .putExtra(ReminderReceiver.IDS, arrayOf(id))
            .putExtra(ReminderReceiver.TIMES, longArrayOf(planned.toEpochMilli()))

        ActivityScenario.launch<MainActivity>(tap).use { scenario ->
            await(home)
            awaitThat("the tap in the log") { log.find(id, planned)?.outcome == ReminderOutcome.OPENED }

            // The recreated activity carries the same intent and must not record it again.
            log.save(row)
            scenario.recreate()
            // The scheduler works in turn: once this is answered, anything the recreation asked of it is done.
            val settled = CountDownLatch(1)
            (context.applicationContext as RafiqApplication).reminders.view { settled.countDown() }
            assertTrue(settled.await(LanguageTestSupport.TIMEOUT_MS, TimeUnit.MILLISECONDS))
            assertNull(log.find(id, planned)?.outcome)
            assertEquals(planned, log.find(id, planned)?.shownAt)
        }
    }
}
