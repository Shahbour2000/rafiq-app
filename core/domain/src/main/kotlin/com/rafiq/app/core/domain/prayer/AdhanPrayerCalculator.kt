package com.rafiq.app.core.domain.prayer

import com.batoulapps.adhan2.CalculationMethod as LibraryMethod
import com.batoulapps.adhan2.CalculationParameters
import com.batoulapps.adhan2.Coordinates
import com.batoulapps.adhan2.HighLatitudeRule as LibraryRule
import com.batoulapps.adhan2.Madhab
import com.batoulapps.adhan2.PrayerTimes as LibraryTimes
import com.batoulapps.adhan2.data.DateComponents
import com.rafiq.app.core.domain.schedule.Prayer
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.abs

/** The library's own limit for its default night rule, applied on both sides of the equator. */
private const val SEVENTH_OF_THE_NIGHT_ABOVE = 48.0

private const val DUBAI_ASR_MINUTES = 1

/**
 * Plan 18's calculator, on the Adhan library (docs/DECISIONS/0031). Nothing here leaves the device.
 *
 * Gives no times at all, rather than some, where the sun does not give the day its five prayers. The
 * three corrections to the released library that 0031 lists are made here and nowhere else.
 */
class AdhanPrayerCalculator : PrayerCalculator {
    override fun timesOn(date: LocalDate, zone: ZoneId, settings: PrayerSettings): Map<Prayer, Instant> {
        val times = calculate(date, settings)
        // The library takes the date for that of the longitude's own half of the world. A few places beside
        // the date line keep the other half's clock, and would be given the neighbouring day.
        val noon = times[Prayer.DHUHR] ?: return times
        val shift = date.toEpochDay() - noon.atZone(zone).toLocalDate().toEpochDay()
        return if (shift == 0L) times else calculate(date.plusDays(shift), settings)
    }

    private fun calculate(date: LocalDate, settings: PrayerSettings): Map<Prayer, Instant> {
        val times = try {
            LibraryTimes(
                Coordinates(settings.latitude, settings.longitude),
                DateComponents(date.year, date.monthValue, date.dayOfMonth),
                parameters(settings),
            )
        } catch (_: IllegalStateException) {
            return emptyMap() // no sunrise or sunset: inside the polar circle
        }
        val all = mapOf(
            Prayer.FAJR to times.fajr,
            Prayer.DHUHR to times.dhuhr,
            Prayer.ASR to times.asr,
            Prayer.MAGHRIB to times.maghrib,
            Prayer.ISHA to times.isha,
        ).mapValues { (_, time) -> Instant.ofEpochMilli(time.toEpochMilliseconds()) }
        val inOrder = all.values.zipWithNext().all { (earlier, later) -> earlier < later }
        return if (inOrder) all else emptyMap()
    }

    private fun parameters(settings: PrayerSettings): CalculationParameters {
        val base = settings.method.inLibrary().parameters
        // The 2026 UAE timetable has Asr two minutes before the released library's.
        val method = if (settings.method == CalculationMethod.DUBAI) {
            base.methodAdjustments.copy(asr = DUBAI_ASR_MINUTES)
        } else {
            base.methodAdjustments
        }
        return base.copy(
            madhab = if (settings.asr == AsrConvention.HANAFI) Madhab.HANAFI else Madhab.SHAFI,
            highLatitudeRule = LibraryRule.valueOf((settings.highLatitude ?: defaultRule(settings.latitude)).name),
            methodAdjustments = method,
        )
    }

    private fun defaultRule(latitude: Double): HighLatitudeRule =
        if (abs(latitude) > SEVENTH_OF_THE_NIGHT_ABOVE) {
            HighLatitudeRule.SEVENTH_OF_THE_NIGHT
        } else {
            HighLatitudeRule.MIDDLE_OF_THE_NIGHT
        }

    private fun CalculationMethod.inLibrary(): LibraryMethod = when (this) {
        CalculationMethod.MUSLIM_WORLD_LEAGUE -> LibraryMethod.MUSLIM_WORLD_LEAGUE
        CalculationMethod.EGYPTIAN -> LibraryMethod.EGYPTIAN
        CalculationMethod.KARACHI -> LibraryMethod.KARACHI
        CalculationMethod.UMM_AL_QURA -> LibraryMethod.UMM_AL_QURA
        CalculationMethod.DUBAI -> LibraryMethod.DUBAI
        CalculationMethod.QATAR -> LibraryMethod.QATAR
        CalculationMethod.KUWAIT -> LibraryMethod.KUWAIT
        CalculationMethod.MOONSIGHTING_COMMITTEE -> LibraryMethod.MOON_SIGHTING_COMMITTEE
        CalculationMethod.SINGAPORE -> LibraryMethod.SINGAPORE
        CalculationMethod.TURKEY -> LibraryMethod.TURKEY
        CalculationMethod.NORTH_AMERICA -> LibraryMethod.NORTH_AMERICA
    }
}
