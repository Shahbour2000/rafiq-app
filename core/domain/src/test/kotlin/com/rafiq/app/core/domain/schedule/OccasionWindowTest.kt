package com.rafiq.app.core.domain.schedule

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

class OccasionWindowTest {

    private val cairo = ZoneId.of("Africa/Cairo")
    private val day = LocalDate.parse("2026-12-28")

    private val otherwise = Duration.ofMinutes(45)

    private fun at(text: String): Instant = LocalDateTime.parse(text).atZone(cairo).toInstant()

    private val prayers = PrayerTimes { date, prayer ->
        val time = when (prayer) {
            Prayer.FAJR -> "05:20"
            Prayer.DHUHR -> "12:00"
            Prayer.ASR -> "14:45"
            Prayer.MAGHRIB -> "17:05"
            Prayer.ISHA -> "18:30"
        }
        LocalDateTime.of(date, LocalTime.parse(time)).atZone(cairo).toInstant()
    }

    private fun item(at: Instant, rule: TimeRule = TimeRule.AtPrayer(Prayer.DHUHR, Duration.ZERO)) =
        Occurrence(Schedule("s", "s", rule, PriorityClass.P2, EVERY_DAY, true, "s"), day, at)

    private fun window(item: Occurrence, times: PrayerTimes = prayers) = occasionWindow(times, otherwise)(item)

    @Test
    fun lastsUntilTheNextPrayerStarts() {
        assertEquals(Duration.ofMinutes(165), window(item(at("2026-12-28T12:00"))))
    }

    @Test
    fun setBeforeAPrayerItEndsAtThatPrayer() {
        assertEquals(Duration.ofMinutes(10), window(item(at("2026-12-28T16:55"))))
    }

    @Test
    fun afterIshaItLastsUntilTomorrowsFajr() {

        assertEquals(Duration.ofMinutes(650), window(item(at("2026-12-28T18:30"))))
    }

    @Test
    fun aFixedTimeGetsTheGivenLength() {
        val fixed = TimeRule.Fixed(LocalTime.parse("12:00"))
        assertEquals(otherwise, window(item(at("2026-12-28T12:00"), fixed)))
    }

    @Test
    fun unknownPrayerTimesGiveTheGivenLength() {
        assertEquals(otherwise, window(item(at("2026-12-28T12:00"))) { _, _ -> null })
    }

    @Test
    fun aWakeShowsItJustBeforeTheNextPrayerAndNotAfter() {
        val schedule = item(at("2026-12-28T12:00")).schedule
        fun wake(now: Instant) = wakeReminders(now, at("2026-12-28T00:00"), listOf(schedule), emptyList(), prayers,
            cairo, Limits(20, 20, 20, 20), null, emptyList(), window = occasionWindow(prayers, otherwise))

        assertEquals(1, wake(at("2026-12-28T14:44")).show.size)
        val after = wake(at("2026-12-28T14:46"))
        assertEquals(0, after.show.size)
        assertEquals(DropReason.LATE, after.record.single().suppressed)
    }
}
