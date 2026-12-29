package com.rafiq.app.core.domain.schedule

import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

/** Plan 19, rule 4: what the user changes by hand for one day beats the rule. */
class OverrideTest {

    private val cairo = ZoneId.of("Africa/Cairo")
    private val noPrayers = PrayerTimes { _, _ -> null }
    private val monday = LocalDate.parse("2026-12-28")

    private fun at(text: String) = LocalDateTime.parse(text).atZone(cairo).toInstant()

    private fun fixed(time: String, days: Set<DayOfWeek> = EVERY_DAY, enabled: Boolean = true) =
        Schedule("s", "fixture_collection", TimeRule.Fixed(LocalTime.parse(time)), PriorityClass.P3, days, enabled,
            "fixture_occasion")

    private fun skip(date: LocalDate = monday, id: String = "s") = DayOverride(id, date, movedTo = null)

    private fun move(to: String, date: LocalDate = monday) = DayOverride("s", date, LocalDateTime.parse(to))

    private fun next(
        schedule: Schedule,
        after: String,
        vararg overrides: DayOverride,
        prayers: PrayerTimes = noPrayers,
    ) = nextOccurrence(schedule, at(after), cairo, prayers, overrides.toList())

    @Test
    fun aSkippedDayIsPassedOver() {
        assertEquals(at("2026-12-29T07:00"), next(fixed("07:00"), "2026-12-28T06:00", skip())?.at)
    }

    @Test
    fun aSkipOfAnotherScheduleOrAnotherDayChangesNothing() {
        val others = arrayOf(skip(id = "other"), skip(monday.plusDays(1)))
        assertEquals(at("2026-12-28T07:00"), next(fixed("07:00"), "2026-12-28T06:00", *others)?.at)
    }

    @Test
    fun aMovedTimeReplacesTheRulesTimeForThatDayOnly() {
        val moved = move("2026-12-28T09:30")
        assertEquals(at("2026-12-28T09:30"), next(fixed("07:00"), "2026-12-28T06:00", moved)?.at)
        assertEquals(at("2026-12-28T09:30"), next(fixed("07:00"), "2026-12-28T08:00", moved)?.at)
        assertEquals(at("2026-12-29T07:00"), next(fixed("07:00"), "2026-12-28T09:30", moved)?.at)
    }

    @Test
    fun aMovedReminderIsTheUsersOwn() {
        val occurrence = next(fixed("07:00"), "2026-12-28T06:00", move("2026-12-28T09:30"))!!
        assertEquals(PriorityClass.P1, occurrence.schedule.priority)
        assertEquals(monday, occurrence.date)
    }

    @Test
    fun aTimeMovedPastTheNextDaysOneComesAfterIt() {
        val late = move("2026-12-29T23:00")
        assertEquals(at("2026-12-29T07:00"), next(fixed("07:00"), "2026-12-28T06:00", late)?.at)
        assertEquals(at("2026-12-29T23:00"), next(fixed("07:00"), "2026-12-29T07:00", late)?.at)
    }

    @Test
    fun aPrayerAnchoredReminderCanBeMovedPastMidnight() {
        val isha = Schedule("s", "fixture_collection", TimeRule.AtPrayer(Prayer.ISHA, Duration.ZERO), PriorityClass.P2,
            EVERY_DAY, true, "fixture_occasion")
        val invented = PrayerTimes { date, _ -> date.atTime(19, 0).atZone(cairo).toInstant() }
        val occurrence = next(isha, "2026-12-28T20:00", move("2026-12-29T00:30"), prayers = invented)!!
        assertEquals(at("2026-12-29T00:30"), occurrence.at)
        assertEquals(monday, occurrence.date)
    }

    @Test
    fun aMoveDoesNotBringBackWhatIsOffThatDay() {
        val moved = move("2026-12-28T09:30")
        assertNull(next(fixed("07:00", enabled = false), "2026-12-28T06:00", moved))
        val fridays = fixed("07:00", days = setOf(DayOfWeek.FRIDAY))
        assertEquals(at("2027-01-01T07:00"), next(fridays, "2026-12-28T06:00", moved)?.at)
    }

    @Test
    fun theLastChangeForADayStands() {
        val result = next(fixed("07:00"), "2026-12-28T06:00", skip(), move("2026-12-28T09:30"))
        assertEquals(at("2026-12-28T09:30"), result?.at)
    }

    @Test
    fun aTimeCanOnlyBeMovedToItsOwnDayOrTheNext() {
        assertThrows(IllegalArgumentException::class.java) { move("2026-12-27T23:00") }
        assertThrows(IllegalArgumentException::class.java) { move("2026-12-30T07:00") }
    }

    @Test
    fun theSoonestAndTheDaysListFollowTheChanges() {
        val schedules = listOf(fixed("07:00"))
        val changes = listOf(skip(), move("2026-12-29T09:00", monday.plusDays(1)))
        val now = at("2026-12-28T06:00")
        val soonest = soonestOccurrences(schedules, now, cairo, noPrayers, changes)
        assertEquals(listOf(at("2026-12-29T09:00")), soonest.map { it.at })
        val between = occurrencesBetween(schedules, now, at("2026-12-30T07:00"), cairo, noPrayers, changes)
        assertEquals(listOf(at("2026-12-29T09:00"), at("2026-12-30T07:00")), between.map { it.at })
    }
}
