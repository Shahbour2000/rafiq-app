package com.rafiq.app.core.domain.prayer

import com.rafiq.app.core.domain.schedule.Prayer
import java.time.Duration
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** The 30 days of prayer times kept ahead (plan 18). */
class PrayerCacheTest {

    private class Store : PrayerTimesStore {
        var basis = ""
        var stored = emptyList<PrayerDay>()
        var writes = 0

        override fun days(basis: String) = if (basis == this.basis) stored else emptyList()

        override fun replace(basis: String, days: List<PrayerDay>) {
            this.basis = basis
            stored = days
            writes++
        }

        override fun clear() {
            basis = ""
            stored = emptyList()
        }
    }

    private val store = Store()
    private val asked = mutableListOf<LocalDate>()
    private val calculator = PrayerCalculator { date, _, _ ->
        asked += date
        mapOf(Prayer.FAJR to date.atTime(3, 0).toInstant(ZoneOffset.UTC))
    }
    private val settings = PrayerSettings(30.0, 31.0, CalculationMethod.EGYPTIAN, AsrConvention.STANDARD)
    private val cairo = ZoneId.of("Africa/Cairo")
    private val today = LocalDate.parse("2027-01-02")

    private fun times(
        day: LocalDate = today,
        with: PrayerSettings = settings,
        zone: ZoneId = cairo,
    ) = CachedPrayerTimes(with, zone, day, store, calculator)

    private fun at(date: LocalDate, hour: Int, minute: Int = 0) = date.atTime(hour, minute).toInstant(ZoneOffset.UTC)

    @Test
    fun theFirstQuestionKeepsTheNext30DaysAndTheFewJustPast() {
        assertEquals(at(today, 3), times().timeOf(today, Prayer.FAJR))

        assertEquals(1, store.writes)
        assertEquals((-4L..29L).map { today.plusDays(it) }, store.stored.map { it.date })
        assertEquals(34, asked.size)
    }

    @Test
    fun whatIsKeptIsNotComputedAgain() {
        times().timeOf(today, Prayer.FAJR)
        asked.clear()

        val later = times()
        (-4L..29L).forEach { later.timeOf(today.plusDays(it), Prayer.FAJR) }

        assertEquals(emptyList<LocalDate>(), asked)
        assertEquals(1, store.writes)
    }

    @Test
    fun aNewDayWritesTheDaysAgain() {
        times().refresh()

        times(today.plusDays(1)).refresh()

        assertEquals(2, store.writes)
        assertEquals(today.plusDays(30), store.stored.last().date)
    }

    @Test
    fun anotherPlaceMethodCorrectionOrZoneIsNotAnsweredFromTheOld() {
        times().refresh()

        listOf(
            times(with = settings.copy(latitude = 31.0)),
            times(with = settings.copy(longitude = 30.0)),
            times(with = settings.copy(method = CalculationMethod.DUBAI)),
            times(with = settings.copy(asr = AsrConvention.HANAFI)),
            times(with = settings.copy(highLatitude = HighLatitudeRule.TWILIGHT_ANGLE)),
            times(with = settings.copy(adjustments = mapOf(Prayer.FAJR to Duration.ofMinutes(2)))),
            times(zone = ZoneId.of("Asia/Riyadh")),
        ).forEachIndexed { index, cached ->
            cached.refresh()
            assertEquals(index + 2, store.writes)
        }
    }

    @Test
    fun theCorrectionsAreInWhatIsKept() {
        val corrected = settings.copy(adjustments = mapOf(Prayer.FAJR to Duration.ofMinutes(5)))

        times(with = corrected).refresh()

        assertEquals(at(today, 3, 5), times(with = corrected).timeOf(today, Prayer.FAJR))
    }

    @Test
    fun aPrayerThatCannotBeGivenStaysAbsent() {
        times().refresh()

        assertNull(times().timeOf(today, Prayer.ISHA))
    }

    @Test
    fun aDayOutsideThemIsComputedOnceAndNotKept() {
        val cached = times()
        cached.refresh()
        asked.clear()
        val far = today.plusDays(40)

        assertEquals(at(far, 3), cached.timeOf(far, Prayer.FAJR))
        cached.timeOf(far, Prayer.DHUHR)

        assertEquals(listOf(far), asked)
        assertEquals(1, store.writes)
    }

    @Test
    fun theKeptTimesAreTheCalculationsOwn() {
        val real = AdhanPrayerCalculator()
        val cached = CachedPrayerTimes(settings, cairo, today, store, real)
        cached.refresh()
        val computed = PrayerTimetable(settings, cairo, real)
        val reread = CachedPrayerTimes(settings, cairo, today, store, real)

        (0L..29L).map { today.plusDays(it) }.forEach { date ->
            Prayer.values().forEach {
                assertEquals("$date $it", computed.timeOf(date, it), reread.timeOf(date, it))
            }
        }
    }
}
