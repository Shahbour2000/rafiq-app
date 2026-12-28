package com.rafiq.app.core.domain.prayer

import com.rafiq.app.core.domain.schedule.Prayer
import com.rafiq.app.core.domain.schedule.PrayerTimes
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

private val MAX_ADJUSTMENT = Duration.ofMinutes(30)

/** The named methods of plan 18. Its "custom" option needs angle settings and is not here yet. */
enum class CalculationMethod {
    MUSLIM_WORLD_LEAGUE, EGYPTIAN, KARACHI, UMM_AL_QURA, DUBAI, QATAR, KUWAIT, MOONSIGHTING_COMMITTEE, SINGAPORE,
    TURKEY, NORTH_AMERICA,
}

enum class AsrConvention { STANDARD, HANAFI }

enum class HighLatitudeRule { MIDDLE_OF_THE_NIGHT, SEVENTH_OF_THE_NIGHT, TWILIGHT_ANGLE }

/**
 * What the user's prayer times are computed from. A null [highLatitude] leaves the choice to the calculation.
 * [adjustments] are the user's own corrections.
 */
data class PrayerSettings(
    val latitude: Double,
    val longitude: Double,
    val method: CalculationMethod,
    val asr: AsrConvention,
    val highLatitude: HighLatitudeRule? = null,
    val adjustments: Map<Prayer, Duration> = emptyMap(),
) {
    init {
        require(latitude in -90.0..90.0) { "no such latitude: $latitude" }
        require(longitude in -180.0..180.0) { "no such longitude: $longitude" }
        require(adjustments.values.all { it.abs() <= MAX_ADJUSTMENT }) { "a correction is 30 minutes at most" }
    }
}

/** The astronomy, without the user's corrections. A prayer it cannot give for that day is left out. */
fun interface PrayerCalculator {
    fun timesOn(date: LocalDate, zone: ZoneId, settings: PrayerSettings): Map<Prayer, Instant>
}

/** The prayer times schedules are anchored to. Built anew when the settings or the time zone change. */
class PrayerTimetable(
    private val settings: PrayerSettings,
    private val zone: ZoneId,
    private val calculator: PrayerCalculator,
) : PrayerTimes {
    override fun timeOf(date: LocalDate, prayer: Prayer): Instant? =
        calculator.timesOn(date, zone, settings)[prayer]?.plus(settings.adjustments[prayer] ?: Duration.ZERO)
}
