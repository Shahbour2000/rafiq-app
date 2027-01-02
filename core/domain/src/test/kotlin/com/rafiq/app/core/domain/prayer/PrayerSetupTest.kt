package com.rafiq.app.core.domain.prayer

import com.rafiq.app.core.domain.schedule.Cadence
import com.rafiq.app.core.domain.schedule.Prayer
import com.rafiq.app.core.domain.schedule.QuietHours
import com.rafiq.app.core.domain.schedule.ReminderSettingsStore
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** What the prayer-time screen stores and shows (plan 18). */
class PrayerSetupTest {

    private class Store(var stored: PrayerSettings? = null) : ReminderSettingsStore {
        override fun prayerSettings() = stored
        override fun savePrayerSettings(settings: PrayerSettings?) {
            stored = settings
        }
        override fun quietHours(): QuietHours? = null
        override fun lastQuietHours(): QuietHours? = null
        override fun saveQuietHours(quiet: QuietHours?) = Unit
        override fun cadence(): Cadence? = null
        override fun saveCadence(cadence: Cadence) = Unit
    }

    private class Cache(var cleared: Int = 0) : PrayerTimesStore {
        override fun days(basis: String) = emptyList<PrayerDay>()
        override fun replace(basis: String, days: List<PrayerDay>) = Unit
        override fun clear() {
            cleared++
        }
    }

    private val store = Store()
    private val cache = Cache()
    private val setup = PrayerSetup(store, cache)

    private fun save(latitude: String, longitude: String) =
        setup.save(latitude, longitude, CalculationMethod.EGYPTIAN, AsrConvention.STANDARD)

    @Test
    fun aTypedPlaceIsStoredWithItsMethod() {
        assertTrue(save(" 30.0444 ", "31.2357"))

        assertEquals(
            PrayerSettings(30.0444, 31.2357, CalculationMethod.EGYPTIAN, AsrConvention.STANDARD),
            store.stored,
        )
    }

    @Test
    fun arabicDigitsAndSeparatorsAreRead() {
        assertTrue(save("\u200F٣٠٫٥", "−٣١,٢٥"))

        assertEquals(30.5, store.stored!!.latitude, 0.0)
        assertEquals(-31.25, store.stored!!.longitude, 0.0)
    }

    @Test
    fun whatIsNotACoordinateIsRefusedAndNothingIsWritten() {
        listOf("" to "31", "abc" to "31", "NaN" to "31", "1e1" to "31", "90.1" to "31", "30" to "180.5",
            "30.0.1" to "31").forEach { (latitude, longitude) ->
            assertFalse("$latitude, $longitude", save(latitude, longitude))
        }
        assertNull(store.stored)
    }

    @Test
    fun whatTheScreenDoesNotEditIsKept() {
        val corrections = mapOf(Prayer.FAJR to Duration.ofMinutes(2))
        store.stored = PrayerSettings(1.0, 2.0, CalculationMethod.DUBAI, AsrConvention.HANAFI,
            HighLatitudeRule.TWILIGHT_ANGLE, corrections)

        save("30", "31")

        assertEquals(HighLatitudeRule.TWILIGHT_ANGLE, store.stored!!.highLatitude)
        assertEquals(corrections, store.stored!!.adjustments)
    }

    @Test
    fun thePlaceCanBeForgotten() {
        save("30", "31")

        setup.forget()

        assertNull(setup.settings())
    }

    @Test
    fun whatWasKeptAheadGoesWithTheSettingsItCameFrom() {
        save("30", "31")
        assertEquals(1, cache.cleared)

        save("abc", "31")
        assertEquals(1, cache.cleared)

        setup.forget()
        assertEquals(2, cache.cleared)
    }

    @Test
    fun theDaysTimesAreInTheZoneAndOneThatCannotBeGivenIsNull() {
        val settings = PrayerSettings(30.0, 31.0, CalculationMethod.EGYPTIAN, AsrConvention.STANDARD,
            adjustments = mapOf(Prayer.FAJR to Duration.ofMinutes(5)))
        val date = LocalDate.parse("2027-01-02")
        val calculator = PrayerCalculator { day, _, _ ->
            mapOf(Prayer.FAJR to day.atTime(3, 0).toInstant(ZoneOffset.UTC))
        }

        val cairo = ZoneId.of("Africa/Cairo")
        val times = dayTimes(PrayerTimetable(settings, cairo, calculator), date, cairo)

        assertEquals(LocalTime.of(5, 5), times[Prayer.FAJR])
        assertEquals(Prayer.values().toList(), times.keys.toList())
        assertNull(times[Prayer.ISHA])
    }
}
