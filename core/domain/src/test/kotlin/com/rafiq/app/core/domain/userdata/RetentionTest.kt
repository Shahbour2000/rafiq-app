package com.rafiq.app.core.domain.userdata

import com.rafiq.app.core.domain.schedule.DropReason
import com.rafiq.app.core.domain.schedule.PriorityClass
import com.rafiq.app.core.domain.schedule.ReminderEntry
import com.rafiq.app.core.domain.schedule.ReminderOutcome
import com.rafiq.app.core.domain.tasbeeh.TasbeehSession
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Test

class RetentionTest {

    private val zone = ZoneOffset.UTC

    private fun row(
        date: String,
        outcome: ReminderOutcome? = null,
        suppressed: DropReason? = null,
        snoozes: Int = 0,
        time: String = "07:10",
    ): ReminderEntry {
        val at = Instant.parse("${date}T$time:00Z")
        val shownAt = at.takeIf { suppressed == null }
        return ReminderEntry(
            date, "morning", PriorityClass.P1, LocalDate.parse(date), at, shownAt, outcome, suppressed, snoozes,
        )
    }

    private val sunday = ReminderKind("morning", PriorityClass.P1, DayOfWeek.SUNDAY, 14, false, "DONE")

    @Test
    fun whatIsOldIsNinetyDaysBeforeTheLocalDay() {
        // Already 2027-04-01 in Cairo.
        val cutoff = retentionCutoff(Instant.parse("2027-03-31T23:00:00Z"), ZoneId.of("Africa/Cairo"))

        assertEquals(LocalDate.parse("2027-01-01"), cutoff.date)
        assertEquals(Instant.parse("2026-12-31T22:00:00Z"), cutoff.instant)
    }

    @Test
    fun remindersOfOneKindAreCountedTogetherOnTopOfWhatWasStored() {
        val stored = listOf(ReminderTally(sunday, times = 3, snoozes = 1, lastDate = LocalDate.parse("2026-04-26")))
        val old = listOf(
            row("2026-05-03", ReminderOutcome.DONE, snoozes = 2),
            row("2026-05-10", ReminderOutcome.DONE),
        )

        assertEquals(
            listOf(ReminderTally(sunday, times = 5, snoozes = 3, lastDate = LocalDate.parse("2026-05-10"))),
            foldReminders(stored, old, zone),
        )
    }

    @Test
    fun aReminderKeepsWhatBecameOfIt() {
        val old = listOf(
            row("2026-05-03", ReminderOutcome.IGNORED),
            row("2026-05-03", suppressed = DropReason.LATE),
            row("2026-05-03"),
        )

        val results = foldReminders(emptyList(), old, zone).map { it.kind.result }

        assertEquals(listOf("IGNORED", "LATE", "UNANSWERED"), results)
    }

    @Test
    fun ramadanIsKeptApart() {
        val old = listOf(row("2026-03-01", ReminderOutcome.DONE), row("2026-05-03", ReminderOutcome.DONE))

        assertEquals(listOf(true, false), foldReminders(emptyList(), old, zone).map { it.kind.ramadan })
    }

    @Test
    fun theHalfHourIsTheLocalTimeItWasPlanned() {
        val kinds = foldReminders(emptyList(), listOf(row("2026-05-03", time = "07:45")), ZoneOffset.ofHours(3))

        assertEquals(21, kinds.single().kind.halfHour)
    }

    @Test
    fun sessionsAreAddedToTheTotalOfTheirDhikr() {
        val old = listOf(
            TasbeehSession("1", "a", 10, 20, 20, 33),
            TasbeehSession("2", "a", 30, 40, 40, 7),
            TasbeehSession("3", "b", 50, 60, 60, 1),
        )

        assertEquals(
            listOf(DhikrTotal("a", sessions = 3, taps = 140, lastTapAt = 40), DhikrTotal("b", 1, 1, 60)),
            foldSessions(listOf(DhikrTotal("a", sessions = 1, taps = 100, lastTapAt = 5)), old),
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun anOpenSessionIsNeverFolded() {
        foldSessions(emptyList(), listOf(TasbeehSession("1", "a", 10, 20, null, 33)))
    }
}
