package com.rafiq.app.core.domain.schedule

import com.rafiq.app.core.domain.userdata.RetentionClass
import com.rafiq.app.core.domain.userdata.UserSchema
import java.time.Instant
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReminderLogTest {

    private val day = LocalDate.parse("2026-12-27")
    private val at = Instant.parse("2026-12-27T05:00:00Z")

    private fun entry(
        shownAt: Instant? = at,
        outcome: ReminderOutcome? = null,
        suppressed: DropReason? = null,
        snoozes: Int = 0,
    ) = ReminderEntry("id", "schedule", PriorityClass.P3, day, at, shownAt, outcome, suppressed, snoozes)

    private fun actions(vararg entries: ReminderEntry) = reminderEvents(entries.toList()).map { it.action }

    @Test
    fun aShownReminderIsOneShownEventWithItsDayAndClass() {
        assertEquals(listOf(ReminderEvent(day, ReminderAction.SHOWN, PriorityClass.P3)),
            reminderEvents(listOf(entry())))
    }

    @Test
    fun whatBecameOfItIsASecondEvent() {
        assertEquals(listOf(ReminderAction.SHOWN, ReminderAction.DONE), actions(entry(outcome = ReminderOutcome.DONE)))
        assertEquals(listOf(ReminderAction.SHOWN, ReminderAction.DISMISSED),
            actions(entry(outcome = ReminderOutcome.DISMISSED)))
        assertEquals(listOf(ReminderAction.SHOWN, ReminderAction.IGNORED),
            actions(entry(outcome = ReminderOutcome.IGNORED)))
    }

    @Test
    fun eachSnoozeIsAnEvent() {
        assertEquals(listOf(ReminderAction.SHOWN, ReminderAction.SNOOZED, ReminderAction.SNOOZED),
            actions(entry(snoozes = 2)))
    }

    @Test
    fun oneARestartClearedIsNoEvidence() {
        assertTrue(actions(entry(outcome = ReminderOutcome.CLEARED)).isEmpty())
    }

    @Test
    fun aSuppressedReminderIsNoEvidence() {
        assertTrue(actions(entry(shownAt = null, suppressed = DropReason.QUIET_HOURS)).isEmpty())
    }

    @Test(expected = IllegalArgumentException::class)
    fun aReminderCannotBeBothShownAndSuppressed() {
        entry(suppressed = DropReason.DAY_LIMIT)
    }

    @Test(expected = IllegalArgumentException::class)
    fun aReminderThatWasNotShownHasNoOutcome() {
        entry(shownAt = null, outcome = ReminderOutcome.DONE)
    }

    @Test
    fun theLogIsRoutineDetailKeptNinetyDays() {
        assertEquals(RetentionClass.A1, UserSchema.tables.single { it.name == "notification_log" }.retention)
    }
}
