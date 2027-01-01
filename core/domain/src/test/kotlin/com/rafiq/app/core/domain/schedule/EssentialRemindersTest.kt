package com.rafiq.app.core.domain.schedule

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EssentialRemindersTest {

    private val cairo = ZoneId.of("Africa/Cairo")

    private fun at(text: String): Instant = LocalDateTime.parse(text).atZone(cairo).toInstant()

    private class Store : ScheduleStore {
        val saved = linkedMapOf<String, Schedule>()
        val changed = mutableMapOf<String, Instant>()
        override fun schedules() = saved.values.toList()
        override fun save(schedule: Schedule) {
            saved[schedule.id] = schedule
        }
        override fun changedAt() = changed
        override fun delete(scheduleId: String) = error("not used")
        override fun overridesSince(date: LocalDate) = emptyList<DayOverride>()
        override fun save(change: DayOverride) = error("not used")

        override fun removeOverride(scheduleId: String, date: LocalDate) = error("not used")
    }

    private fun row(id: String, planned: String, reason: DropReason?): ReminderEntry {
        val at = LocalDateTime.parse(planned).atZone(ZoneOffset.UTC).toInstant()
        val shown = if (reason == null) at else null
        return ReminderEntry("$id@$planned", id, PriorityClass.P3, LocalDateTime.parse(planned).toLocalDate(), at,
            shown, null, reason, 0)
    }

    @Test
    fun whatNeverArrivedTodayAndYesterdayIsListedNewestFirst() {
        val log = Log()
        listOf(
            row("essential:morning", "2026-12-27T07:00", DropReason.LATE),
            row("essential:evening", "2026-12-29T17:00", DropReason.LATE),
            row("essential:morning", "2026-12-30T07:00", DropReason.NOT_DELIVERED),
            row("essential:before_sleep", "2026-12-29T22:00", DropReason.QUIET_HOURS),
            row("essential:evening", "2026-12-30T17:00", null),
            row("something:else", "2026-12-30T09:00", DropReason.LATE),
        ).forEach(log::save)

        val missed = EssentialReminders(Store()).missed(log, LocalDate.parse("2026-12-30"), ZoneOffset.UTC)

        assertEquals(
            listOf(
                MissedReminder(EssentialOccasion.MORNING, LocalTime.of(7, 0), yesterday = false),
                MissedReminder(EssentialOccasion.EVENING, LocalTime.of(17, 0), yesterday = true),
            ),
            missed,
        )
    }

    private class Log : ReminderLog {
        val rows = mutableListOf<ReminderEntry>()
        override fun find(scheduleId: String, plannedAt: Instant) = null
        override fun save(entry: ReminderEntry) {
            rows += entry
        }
        override fun since(date: LocalDate) = rows.toList()
    }

    private val store = Store()
    private val reminders = EssentialReminders(store)

    @Test
    fun nothingIsOnUntilTheUserTurnsItOn() {
        assertEquals(EssentialOccasion.values().map { ReminderChoice(it, it.suggested, false) }, reminders.choices())
        assertTrue(store.saved.isEmpty())
    }

    @Test
    fun aChosenTimeIsTheUsersOwnAndSurvivesTurningItOff() {
        val choice = ReminderChoice(EssentialOccasion.MORNING, LocalTime.of(6, 30), true)
        reminders.set(choice)
        assertEquals(PriorityClass.P1, store.saved.values.single().priority)
        assertEquals(choice, reminders.choices().first())

        reminders.set(choice.copy(on = false))
        assertEquals(choice.copy(on = false), reminders.choices().first())
        assertEquals(1, store.saved.size)
    }


    @Test
    fun turningOneOnAfterItsTimeDoesNotBringTodaysBack() {
        reminders.set(ReminderChoice(EssentialOccasion.MORNING, LocalTime.of(7, 0), true))
        store.changed["essential:morning"] = at("2026-12-28T07:20")
        val log = Log()
        val posted = mutableListOf<Notification>()
        val runner = ReminderRunner(store, log, { _, _ -> null }, { posted.add(it) }) { Duration.ofHours(1) }

        val next = runner.wake(at("2026-12-28T07:20"), at("2026-12-01T00:00"), cairo, Limits(9, 9, 9, 9), null)

        assertTrue(posted.isEmpty())
        assertTrue(log.rows.isEmpty())
        assertEquals(at("2026-12-29T07:00"), next)
    }
}
