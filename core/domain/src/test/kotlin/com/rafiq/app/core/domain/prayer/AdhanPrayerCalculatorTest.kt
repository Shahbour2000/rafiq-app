package com.rafiq.app.core.domain.prayer

import com.rafiq.app.core.domain.schedule.Prayer
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AdhanPrayerCalculatorTest {

    private val calculator = AdhanPrayerCalculator()

    private fun settings(
        latitude: Double,
        longitude: Double,
        method: CalculationMethod = CalculationMethod.MUSLIM_WORLD_LEAGUE,
        asr: AsrConvention = AsrConvention.STANDARD,
        highLatitude: HighLatitudeRule? = null,
    ) = PrayerSettings(latitude, longitude, method, asr, highLatitude)

    private fun ordered(times: Map<Prayer, Instant>): List<Instant> = Prayer.values().map { times.getValue(it) }

    /**
     * The minutes by which each computed time differs from the published one, for every time more than a
     * minute away. The files and where they come from are described in prayer-reference/README.md.
     */
    private fun beyondOneMinute(name: String, method: CalculationMethod, rows: Int): List<String> {
        val lines = javaClass.getResource("/prayer-reference/$name.tsv")!!.readText().lines().filter { it.isNotBlank() }
        val header = lines.first().split('\t')
        val zone = ZoneId.of(header[2])
        val asr = if (header[4] == "Hanafi") AsrConvention.HANAFI else AsrConvention.STANDARD
        val at = settings(header[0].toDouble(), header[1].toDouble(), method, asr)
        assertEquals("rows in $name", rows, lines.size - 1)
        return lines.drop(1).flatMap { line ->
            val cells = line.split('\t')
            val date = LocalDate.parse(cells[0])
            val times = calculator.timesOn(date, zone, at)
            Prayer.values().mapNotNull { prayer ->
                val published = date.atTime(LocalTime.parse(cells[prayer.ordinal + 1])).atZone(zone).toInstant()
                val minutes = ChronoUnit.MINUTES.between(published, times.getValue(prayer))
                if (minutes in -1L..1L) null else "$date $prayer $minutes"
            }
        }
    }

    @Test
    fun `Dubai agrees with the official 2026 timetable within a minute`() {
        assertEquals(emptyList<String>(), beyondOneMinute("Dubai", CalculationMethod.DUBAI, rows = 150))
    }

    @Test
    fun `Makkah agrees with Umm al-Qura within a minute`() {
        assertEquals(emptyList<String>(), beyondOneMinute("Makkah", CalculationMethod.UMM_AL_QURA, rows = 12))
    }

    @Test
    fun `Doha agrees with the Qatar timetable within a minute`() {
        assertEquals(emptyList<String>(), beyondOneMinute("Doha", CalculationMethod.QATAR, rows = 12))
    }

    @Test
    fun `London agrees within a minute, through both clock changes and at a high latitude`() {
        val method = CalculationMethod.MOONSIGHTING_COMMITTEE
        assertEquals(emptyList<String>(), beyondOneMinute("London", method, rows = 12))
    }

    // The three below do not meet the plan's one minute everywhere. Each difference is written out, so that
    // a new one fails the test and so does one that a library upgrade removes.

    @Test
    fun `Singapore differs by more than a minute on one time of one day in a year`() {
        assertEquals(SINGAPORE_EXCEPTIONS, beyondOneMinute("Singapore", CalculationMethod.SINGAPORE, rows = 366))
    }

    @Test
    fun `Ankara differs by two minutes on a few Isha times of a newspaper's table`() {
        assertEquals(ANKARA_EXCEPTIONS, beyondOneMinute("Ankara", CalculationMethod.TURKEY, rows = 24))
    }

    @Test
    fun `Kuwait differs by two minutes on one Fajr of a phone app's table`() {
        assertEquals(KUWAIT_EXCEPTIONS, beyondOneMinute("KuwaitCity", CalculationMethod.KUWAIT, rows = 12))
    }

    @Test
    fun `every method gives the five prayers in order`() {
        val cairo = ZoneId.of("Africa/Cairo")
        CalculationMethod.values().forEach { method ->
            val times = ordered(calculator.timesOn(LocalDate.parse("2026-12-29"), cairo, settings(30.0, 31.2, method)))
            assertEquals("$method", times.sorted(), times)
        }
    }

    @Test
    fun `the Hanafi convention moves only Asr, and later`() {
        val cairo = ZoneId.of("Africa/Cairo")
        val date = LocalDate.parse("2026-12-29")
        val standard = calculator.timesOn(date, cairo, settings(30.0, 31.2))
        val hanafi = calculator.timesOn(date, cairo, settings(30.0, 31.2, asr = AsrConvention.HANAFI))
        assertTrue(hanafi.getValue(Prayer.ASR) > standard.getValue(Prayer.ASR))
        assertEquals(standard - Prayer.ASR, hanafi - Prayer.ASR)
    }

    @Test
    fun `far south gets the same default night rule as far north`() {
        val zone = ZoneId.of("America/Argentina/Ushuaia")
        val date = LocalDate.parse("2026-12-20")
        fun with(rule: HighLatitudeRule?) =
            calculator.timesOn(date, zone, settings(-54.8, -68.3, highLatitude = rule))
        assertEquals(with(HighLatitudeRule.SEVENTH_OF_THE_NIGHT), with(null))
        assertNotEquals(with(HighLatitudeRule.MIDDLE_OF_THE_NIGHT), with(null))
    }

    @Test
    fun `where the sun does not set there are no times rather than an error`() {
        val tromso = settings(69.65, 18.96)
        val times = calculator.timesOn(LocalDate.parse("2026-06-21"), ZoneId.of("Europe/Oslo"), tromso)
        assertEquals(emptyMap<Prayer, Instant>(), times)
    }

    @Test
    fun `no day of a year gives times out of order, up to the polar circle and beyond`() {
        val zone = ZoneId.of("UTC")
        for (latitude in listOf(-70.0, -66.0, -55.0, 48.5, 60.0, 65.5, 66.5, 68.0, 80.0)) {
            var date = LocalDate.parse("2026-01-01")
            while (date.year == 2026) {
                val times = calculator.timesOn(date, zone, settings(latitude, 10.0))
                if (abs(latitude) <= EVERY_DAY_HAS_TIMES_UP_TO) assertEquals("$latitude $date", 5, times.size)
                if (times.isNotEmpty()) {
                    assertEquals("$latitude $date", ordered(times).distinct().sorted(), ordered(times))
                }
                date = date.plusDays(1)
            }
        }
    }

    @Test
    fun `beside the date line the times are those of the day asked for`() {
        val apia = ZoneId.of("Pacific/Apia")
        val date = LocalDate.parse("2026-12-29")
        val times = calculator.timesOn(date, apia, settings(-13.83, -171.76))
        assertEquals(List(5) { date }, ordered(times).map { it.atZone(apia).toLocalDate() })
    }

    // The release in use lacks a fix for places beside the 180th meridian (docs/DECISIONS/0031). The days it
    // gets wrong at Taveuni, Fiji, are written out, so that a version that fixes them fails this test.
    @Test
    fun `beside the 180th meridian a few days of a year are known to be wrong`() {
        val fiji = ZoneId.of("Pacific/Fiji")
        val wrong = generateSequence(LocalDate.parse("2026-01-01")) { it.plusDays(1) }
            .takeWhile { it.year == 2026 }
            .filter { date ->
                val noon = calculator.timesOn(date, fiji, settings(-16.8, 179.9))[Prayer.DHUHR]
                noon?.atZone(fiji)?.toLocalDate() != date
            }
            .map { it.toString() }
            .toList()
        assertEquals(TAVEUNI_WRONG_DAYS, wrong)
    }

    private companion object {
        val TAVEUNI_WRONG_DAYS = listOf("2026-04-18", "2026-06-11", "2026-09-03", "2026-12-24")

        const val EVERY_DAY_HAS_TIMES_UP_TO = 65.5

        val SINGAPORE_EXCEPTIONS = listOf("2020-03-09 ASR 2")
        val ANKARA_EXCEPTIONS = listOf(
            "2019-05-01 ISHA 2",
            "2019-09-01 ISHA -2",
            "2019-09-15 ISHA -2",
            "2019-10-01 ISHA -2",
        )
        val KUWAIT_EXCEPTIONS = listOf("2016-03-01 FAJR -2")
    }
}
