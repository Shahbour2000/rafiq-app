package com.rafiq.app.core.domain.schedule

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReminderRunnerTest {

    private val cairo = ZoneId.of("Africa/Cairo")
    private val roomy = Limits(perDay = 20, perHour = 20, contextualPerDay = 20, contextualPerHour = 20)


    private fun at(text: String): Instant = LocalDateTime.parse(text).atZone(cairo).toInstant()

    private val seven = at("2026-12-28T07:00")

    private class Store(private val list: List<Schedule>) : ScheduleStore {
        override fun schedules() = list
        override fun save(schedule: Schedule) = error("not used")
        override fun delete(scheduleId: String) = error("not used")
        override fun overridesSince(date: LocalDate) = emptyList<DayOverride>()
        override fun save(change: DayOverride) = error("not used")
        override fun removeOverride(scheduleId: String, date: LocalDate) = error("not used")
    }

    private class Log : ReminderLog {
        val rows = linkedMapOf<Pair<String, Instant>, ReminderEntry>()

        override fun find(scheduleId: String, plannedAt: Instant) = rows[scheduleId to plannedAt]
        override fun save(entry: ReminderEntry) {
            rows[entry.scheduleId to entry.plannedAt] = entry
        }
        override fun since(date: LocalDate) = rows.values.filter { it.date >= date }
    }

    private val log = Log()
    private val posted = mutableListOf<Notification>()
    private var accepts = true

    private val runner = ReminderRunner(
        Store(listOf(Schedule("morning", "morning", TimeRule.Fixed(LocalTime.parse("07:00")), PriorityClass.P3,
            EVERY_DAY, true, "morning"))),
        log,
        { _, _ -> null },

        { posted.add(it) && accepts },
    ) { Duration.ofHours(1) }

    private fun wake(now: Instant) = runner.wake(now, at("2026-12-28T00:00"), cairo, roomy, null)

    private fun row() = log.rows.getValue("morning" to seven)

    @Test
    fun aWakePostsSavesAndSaysWhenToComeBack() {
        assertEquals(at("2026-12-29T07:00"), wake(seven))
        assertEquals(1, posted.size)
        assertEquals(seven, row().shownAt)
        wake(seven + Duration.ofMinutes(1))
        assertEquals(1, posted.size)
    }


    @Test
    fun aRefusedNotificationIsNotCountedAsShown() {
        accepts = false
        wake(seven)
        assertNull(row().shownAt)
        assertEquals(DropReason.NOT_DELIVERED, row().suppressed)
    }

    @Test
    fun leftAloneUntilItsWindowEndsItIsIgnored() {
        wake(seven)
        wake(seven + Duration.ofHours(1))
        assertNull(row().outcome)
        wake(seven + Duration.ofMinutes(61))
        assertEquals(ReminderOutcome.IGNORED, row().outcome)
    }


    @Test
    fun aSnoozedOneIsNotIgnored() {
        wake(seven)
        log.save(row().copy(snoozes = 1))
        wake(seven + Duration.ofHours(2))
        assertNull(row().outcome)
    }

    @Test
    fun aLateTapReplacesIgnored() {
        wake(seven)
        wake(seven + Duration.ofHours(2))
        runner.done("morning", seven)
        assertEquals(ReminderOutcome.DONE, row().outcome)
    }


    @Test
    fun doneStaysDone() {
        wake(seven)
        runner.done("morning", seven)
        runner.dismissed("morning", seven)
        assertEquals(ReminderOutcome.DONE, row().outcome)
    }

    @Test
    fun aDismissalIsRecorded() {
        wake(seven)
        runner.dismissed("morning", seven)
        assertEquals(ReminderOutcome.DISMISSED, row().outcome)
    }


    @Test
    fun whatQuietHoursHeldIsAnsweredThroughTheTimeItWasPostedWith() {
        val quiet = QuietHours(LocalTime.parse("06:00"), LocalTime.parse("08:00"))
        val held = Schedule("held", "held", TimeRule.Fixed(LocalTime.parse("07:00")), PriorityClass.P3,
            EVERY_DAY, true, "held", catchUpAfterQuiet = true)
        val runner = ReminderRunner(Store(listOf(held)), log, { _, _ -> null }, { posted.add(it) }) {
            Duration.ofHours(1)
        }

        runner.wake(at("2026-12-28T08:00"), at("2026-12-28T00:00"), cairo, roomy, quiet)
        val item = posted.single().items.single()
        runner.done(item.schedule.id, item.at)

        assertEquals(ReminderOutcome.DONE, log.rows.getValue("held" to seven).outcome)
    }

    @Test
    fun whatWasNeverShownTakesNoAnswer() {
        accepts = false
        wake(seven)
        runner.done("morning", seven)
        runner.done("morning", seven + Duration.ofDays(1))
        assertNull(row().outcome)
        assertEquals(1, log.rows.size)
    }

    private val tenMinutes = Duration.ofMinutes(10)

    @Test
    fun aSnoozedOneComesBackWhenAskedWithoutANewRow() {
        wake(seven)
        runner.snooze("morning", seven, tenMinutes, seven)

        assertEquals(seven + tenMinutes, wake(seven + Duration.ofMinutes(1)))
        assertEquals(1, posted.size)

        assertEquals(at("2026-12-29T07:00"), wake(seven + tenMinutes))
        assertEquals(2, posted.size)
        assertEquals(seven, posted.last().items.single().at)
        assertEquals(seven, row().shownAt)
        assertNull(row().snoozedUntil)
        assertEquals(1, log.rows.size)
    }

    @Test
    fun theSecondReturnOffersNoThirdSnooze() {
        wake(seven)
        assertEquals(true, posted.last().canSnooze)
        runner.snooze("morning", seven, tenMinutes, seven)
        wake(seven + tenMinutes)
        assertEquals(true, posted.last().canSnooze)
        runner.snooze("morning", seven, tenMinutes, seven + tenMinutes)
        wake(seven + Duration.ofMinutes(20))
        assertEquals(false, posted.last().canSnooze)
        runner.snooze("morning", seven, tenMinutes, seven + Duration.ofMinutes(20))

        assertEquals(2, row().snoozes)
        assertNull(row().snoozedUntil)
    }

    @Test
    fun aSecondTapOnTheSameNotificationCountsOnce() {
        wake(seven)
        runner.snooze("morning", seven, tenMinutes, seven)
        runner.snooze("morning", seven, tenMinutes, seven)
        assertEquals(1, row().snoozes)
    }

    @Test
    fun aSnoozeReplacesIgnored() {
        wake(seven)
        wake(seven + Duration.ofHours(2))
        runner.snooze("morning", seven, tenMinutes, seven + Duration.ofHours(2))
        assertNull(row().outcome)
    }

    @Test
    fun doneEndsAPendingSnooze() {
        wake(seven)
        runner.snooze("morning", seven, tenMinutes, seven)
        runner.done("morning", seven)
        wake(seven + tenMinutes)
        assertNull(row().snoozedUntil)
        assertEquals(1, posted.size)
    }

    @Test
    fun aReturnMissedPastItsWindowIsLetGo() {
        wake(seven)
        runner.snooze("morning", seven, tenMinutes, seven)
        wake(seven + Duration.ofMinutes(71))
        assertEquals(1, posted.size)
        assertNull(row().snoozedUntil)
    }

    @Test
    fun aReturnInsideQuietHoursIsNotShown() {
        val quiet = QuietHours(LocalTime.parse("07:05"), LocalTime.parse("08:00"))
        wake(seven)
        runner.snooze("morning", seven, tenMinutes, seven)
        runner.wake(seven + tenMinutes, at("2026-12-28T00:00"), cairo, roomy, quiet)
        assertEquals(1, posted.size)
        assertNull(row().snoozedUntil)
    }

    @Test
    fun whatWaitsForQuietHoursComesBackAtTheirEnd() {
        val quiet = QuietHours(LocalTime.parse("07:05"), LocalTime.parse("10:00"))
        val waiting = Schedule("morning", "morning", TimeRule.Fixed(LocalTime.parse("07:00")), PriorityClass.P3,
            EVERY_DAY, true, "morning", catchUpAfterQuiet = true)
        val runner = ReminderRunner(Store(listOf(waiting)), log, { _, _ -> null }, { posted.add(it) }) {
            Duration.ofHours(1)
        }
        fun wake(now: Instant) = runner.wake(now, at("2026-12-28T00:00"), cairo, roomy, quiet)

        wake(seven)
        runner.snooze("morning", seven, tenMinutes, seven)
        assertEquals(at("2026-12-28T10:00"), wake(seven + tenMinutes))
        wake(at("2026-12-28T10:00"))
        assertEquals(2, posted.size)
    }

    @Test
    fun aReminderTurnedOffDoesNotComeBack() {
        wake(seven)
        runner.snooze("morning", seven, tenMinutes, seven)
        val off = ReminderRunner(Store(emptyList()), log, { _, _ -> null }, { posted.add(it) }) {
            Duration.ofHours(1)
        }
        off.wake(seven + tenMinutes, at("2026-12-28T00:00"), cairo, roomy, null)
        assertEquals(1, posted.size)
        assertNull(row().snoozedUntil)
    }

    @Test
    fun aRefusedReturnKeepsThatItWasShown() {
        wake(seven)
        runner.snooze("morning", seven, tenMinutes, seven)
        accepts = false
        wake(seven + tenMinutes)
        assertEquals(seven, row().shownAt)
    }

    private fun schedule(id: String, priority: PriorityClass, time: String) =
        Schedule(id, id, TimeRule.Fixed(LocalTime.parse(time)), priority, EVERY_DAY, true, id)

    @Test
    fun whatComesBackFromASnoozeIsNamedByClassAsItWasShown() {
        val runner = ReminderRunner(
            Store(listOf(schedule("evening", PriorityClass.P3, "07:00"), schedule("own", PriorityClass.P1, "07:05"))),
            log, { _, _ -> null }, { posted.add(it) },
        ) { Duration.ofHours(1) }
        fun wake(now: Instant) = runner.wake(now, at("2026-12-28T00:00"), cairo, roomy, null)
        val later = seven + Duration.ofMinutes(5)

        wake(later)
        assertEquals(listOf("own", "evening"), posted.last().occasions())
        posted.last().items.forEach { runner.snooze(it.schedule.id, it.at, tenMinutes, later) }
        wake(later + tenMinutes)

        assertEquals(listOf("own", "evening"), posted.last().occasions())
    }

    @Test
    fun anOccasionIsNamedOnce() {
        val day = LocalDate.parse("2026-12-28")
        val item = Occurrence(schedule("morning", PriorityClass.P1, "07:00"), day, seven)
        val again = item.copy(date = day.minusDays(1))
        assertEquals(listOf("morning"), Notification(seven, listOf(item, again)).occasions())
    }

    @Test
    fun aTappedOneIsNeverCountedAsIgnored() {
        wake(seven)
        runner.opened("morning", seven)
        wake(seven + Duration.ofHours(2))

        assertEquals(ReminderOutcome.OPENED, row().outcome)
        assertEquals(listOf(ReminderAction.SHOWN), reminderEvents(listOf(row())).map { it.action })
    }

    @Test
    fun aTapAfterTheWindowReplacesIgnored() {
        wake(seven)
        wake(seven + Duration.ofHours(2))
        runner.opened("morning", seven)
        assertEquals(ReminderOutcome.OPENED, row().outcome)
    }

    @Test
    fun aTapNeverReplacesAnAnswer() {
        wake(seven)
        runner.done("morning", seven)
        runner.opened("morning", seven)
        assertEquals(ReminderOutcome.DONE, row().outcome)
    }

    @Test
    fun whatWasTappedCanStillBeAnswered() {
        wake(seven)
        runner.opened("morning", seven)
        runner.dismissed("morning", seven)
        assertEquals(ReminderOutcome.DISMISSED, row().outcome)
    }

    @Test
    fun aTapLeavesAPendingSnooze() {
        wake(seven)
        runner.snooze("morning", seven, tenMinutes, seven)
        runner.opened("morning", seven)
        assertNull(row().outcome)
        assertEquals(seven + tenMinutes, row().snoozedUntil)
    }

    /** A wake after the phone restarted at [restart]: the restart emptied the status bar. */
    private fun wakeAfterRestart(now: Instant, restart: Instant) =
        runner.wake(now, at("2026-12-28T00:00"), cairo, roomy, null, restartedAt = restart)

    @Test
    fun oneClearedByARestartIsNotIgnored() {
        wake(seven)
        wakeAfterRestart(seven + Duration.ofMinutes(30), seven + Duration.ofMinutes(29))
        assertEquals(ReminderOutcome.CLEARED, row().outcome)
        assertEquals(1, posted.size)

        wakeAfterRestart(seven + Duration.ofHours(3), seven + Duration.ofMinutes(29))
        assertEquals(ReminderOutcome.CLEARED, row().outcome)
    }

    @Test
    fun oneShownSinceTheRestartIsIgnoredAsBefore() {
        val restart = seven - Duration.ofHours(1)
        wakeAfterRestart(seven, restart)
        wakeAfterRestart(seven + Duration.ofHours(2), restart)
        assertEquals(ReminderOutcome.IGNORED, row().outcome)
    }

    @Test
    fun aRestartTakesNoAnswerBack() {
        wake(seven)
        runner.dismissed("morning", seven)
        wakeAfterRestart(seven + Duration.ofHours(2), seven + Duration.ofHours(1))
        assertEquals(ReminderOutcome.DISMISSED, row().outcome)
    }

    @Test
    fun aRestartKeepsASnoozedOneComingBack() {
        wake(seven)
        runner.snooze("morning", seven, tenMinutes, seven)
        wakeAfterRestart(seven + tenMinutes, seven + Duration.ofMinutes(5))
        assertEquals(2, posted.size)
        assertNull(row().outcome)
    }
}
