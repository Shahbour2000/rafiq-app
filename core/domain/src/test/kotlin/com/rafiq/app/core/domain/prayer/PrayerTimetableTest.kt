package com.rafiq.app.core.domain.prayer

import com.rafiq.app.core.domain.schedule.EVERY_DAY
import com.rafiq.app.core.domain.schedule.Prayer
import com.rafiq.app.core.domain.schedule.PriorityClass
import com.rafiq.app.core.domain.schedule.Schedule
import com.rafiq.app.core.domain.schedule.TimeRule
import com.rafiq.app.core.domain.schedule.nextOccurrence
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PrayerTimetableTest {

    private val date = LocalDate.parse("2026-12-29")
    private val cairo = ZoneId.of("Africa/Cairo")
    private val settings = PrayerSettings(30.0, 31.0, CalculationMethod.EGYPTIAN, AsrConvention.STANDARD)

    /** Stands in for the calculation: made-up wall-clock times, no Isha, in the zone it is given. */
    private val calculator = PrayerCalculator { day, zone, _ ->
        mapOf(Prayer.FAJR to 5, Prayer.DHUHR to 12, Prayer.ASR to 15, Prayer.MAGHRIB to 17)
            .mapValues { (_, hour) -> ZonedDateTime.of(day, LocalTime.of(hour, 0), zone).toInstant() }
    }

    private fun times(adjustments: Map<Prayer, Duration> = emptyMap(), zone: ZoneId = cairo) =
        PrayerTimetable(settings.copy(adjustments = adjustments), zone, calculator)

    private fun at(hour: Int, minute: Int, zone: ZoneId = cairo): Instant =
        ZonedDateTime.of(date, LocalTime.of(hour, minute), zone).toInstant()

    @Test
    fun withoutACorrectionTheCalculatedTimeStands() {
        assertEquals(at(5, 0), times().timeOf(date, Prayer.FAJR))
    }

    @Test
    fun aCorrectionMovesOnlyItsOwnPrayer() {
        val corrected = times(mapOf(Prayer.FAJR to Duration.ofMinutes(-30), Prayer.ASR to Duration.ofMinutes(30)))
        assertEquals(at(4, 30), corrected.timeOf(date, Prayer.FAJR))
        assertEquals(at(12, 0), corrected.timeOf(date, Prayer.DHUHR))
        assertEquals(at(15, 30), corrected.timeOf(date, Prayer.ASR))
    }

    @Test(expected = IllegalArgumentException::class)
    fun aCorrectionOfMoreThanHalfAnHourIsRefused() {
        times(mapOf(Prayer.FAJR to Duration.ofMinutes(31)))
    }

    @Test(expected = IllegalArgumentException::class)
    fun aPlaceThatDoesNotExistIsRefused() {
        settings.copy(latitude = 90.1)
    }

    @Test
    fun aPrayerTheCalculationCannotGiveHasNoTime() {
        assertNull(times(mapOf(Prayer.ISHA to Duration.ofMinutes(5))).timeOf(date, Prayer.ISHA))
    }

    @Test
    fun theTimesAreThoseOfTheTimeZone() {
        val riyadh = ZoneId.of("Asia/Riyadh")
        assertEquals(at(12, 0, riyadh), times(zone = riyadh).timeOf(date, Prayer.DHUHR))
    }

    @Test
    fun anAnchoredReminderFollowsTheCorrectedTime() {
        val schedule = Schedule(
            "s", "collection", TimeRule.AtPrayer(Prayer.FAJR, Duration.ofMinutes(10)), PriorityClass.P2,
            EVERY_DAY, true, "occasion",
        )
        val next = nextOccurrence(schedule, at(0, 0), cairo, times(mapOf(Prayer.FAJR to Duration.ofMinutes(2))))
        assertEquals(at(5, 12), next?.at)
    }
}
