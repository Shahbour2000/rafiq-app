package com.rafiq.app.core.domain.prayer

import com.rafiq.app.core.domain.schedule.EVERY_DAY
import com.rafiq.app.core.domain.schedule.Limits
import com.rafiq.app.core.domain.schedule.Prayer
import com.rafiq.app.core.domain.schedule.PriorityClass
import com.rafiq.app.core.domain.schedule.ReminderEntry
import com.rafiq.app.core.domain.schedule.Schedule
import com.rafiq.app.core.domain.schedule.TimeRule
import com.rafiq.app.core.domain.schedule.nextOccurrence
import com.rafiq.app.core.domain.schedule.occasionWindow
import com.rafiq.app.core.domain.schedule.wakeReminders
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Plan 18, acceptance 3: reminders anchored to prayers move with the date, the time zone and the place. */
class PrayerAnchoredReminderTest {

    private val cairo = ZoneId.of("Africa/Cairo")
    private val riyadh = ZoneId.of("Asia/Riyadh")
    private val home = PrayerSettings(30.05, 31.25, CalculationMethod.EGYPTIAN, AsrConvention.STANDARD)
    private val offset = Duration.ofMinutes(10)
    private val schedule = Schedule(
        "s", "collection", TimeRule.AtPrayer(Prayer.DHUHR, offset), PriorityClass.P2, EVERY_DAY, true, "occasion",
    )

    private fun times(zone: ZoneId = cairo, settings: PrayerSettings = home) =
        PrayerTimetable(settings, zone, AdhanPrayerCalculator())

    private fun start(date: String, zone: ZoneId = cairo): Instant =
        LocalDate.parse(date).atStartOfDay(zone).toInstant()

    private fun next(after: Instant, zone: ZoneId = cairo, settings: PrayerSettings = home): Instant =
        nextOccurrence(schedule, after, zone, times(zone, settings))!!.at


    private fun clock(instant: Instant): LocalTime = instant.atZone(cairo).toLocalTime()

    @Test
    fun eachDayItIsDueAtThatDaysPrayer() {
        for (date in listOf("2027-01-15", "2027-07-15")) {
            val prayer = times().timeOf(LocalDate.parse(date), Prayer.DHUHR)!!
            assertEquals(prayer + offset, next(start(date)))
        }
    }

    @Test
    fun theClockTimeFollowsDaylightSaving() {
        val before = next(start("2027-04-29"))
        val after = next(before)
        val shift = Duration.between(clock(before), clock(after)).toMinutes()
        assertTrue("moved by $shift minutes", shift in 58..62)
    }

    @Test
    fun aNewTimeZoneDoesNotMoveThePrayerOfTheSavedPlace() {
        assertEquals(next(start("2027-01-15")), next(start("2027-01-15", riyadh), riyadh))
    }

    @Test
    fun aNewPlaceMovesIt() {
        val east = home.copy(latitude = 24.69, longitude = 46.72)
        val moved = Duration.between(next(start("2027-01-15"), riyadh, east), next(start("2027-01-15")))
        assertTrue("moved by $moved", moved > Duration.ofMinutes(50))
    }

    @Test
    fun afterATimeZoneChangeTheSameDayIsNotShownAgain() {

        val due = next(start("2027-01-15"))
        fun wake(now: Instant, zone: ZoneId, logged: List<ReminderEntry>) =
            wakeReminders(now, start("2027-01-15"), listOf(schedule), emptyList(), times(zone), zone,
                Limits(20, 20, 20, 20), null, logged, window = occasionWindow(times(zone), Duration.ofHours(1)))

        val first = wake(due, cairo, emptyList())
        assertEquals(1, first.show.size)
        val again = wake(due + Duration.ofMinutes(1), riyadh, first.record)
        assertEquals(0, again.show.size)
        assertEquals(next(due), again.next)
    }
}
