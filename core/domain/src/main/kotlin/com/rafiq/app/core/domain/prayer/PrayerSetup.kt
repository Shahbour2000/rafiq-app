package com.rafiq.app.core.domain.prayer

import com.rafiq.app.core.domain.localizeDigits
import com.rafiq.app.core.domain.schedule.Prayer
import com.rafiq.app.core.domain.schedule.PrayerTimes
import com.rafiq.app.core.domain.schedule.ReminderSettingsStore
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

private val DEGREES = Regex("""-?\d{1,3}(\.\d+)?""")

/** A coordinate as a person types it, in either digits; null when it is not one within [limit] degrees. */
private fun degrees(text: String, limit: Double): Double? {
    val plain = localizeDigits(text, "en")
        // Direction marks come along when a number is pasted into right-to-left text.
        .filterNot { it == '\u200E' || it == '\u200F' || it == '\u061C' }
        .trim()
        .replace('\u066B', '.')
        .replace(',', '.')
        .replace('\u2212', '-')
    if (!DEGREES.matches(plain)) return null
    return plain.toDouble().takeIf { it in -limit..limit }
}

/** The prayer-time screen's view of the stored settings (plan 18). Blocking calls; keep them off the main thread. */
class PrayerSetup(private val store: ReminderSettingsStore, private val kept: PrayerTimesStore) {
    fun settings(): PrayerSettings? = store.prayerSettings()

    /** False, with nothing written, when either coordinate cannot be read. */
    fun save(latitude: String, longitude: String, method: CalculationMethod, asr: AsrConvention): Boolean {
        val north = degrees(latitude, 90.0) ?: return false
        val east = degrees(longitude, 180.0) ?: return false
        val old = store.prayerSettings()
        store.savePrayerSettings(
            PrayerSettings(north, east, method, asr, old?.highLatitude, old?.adjustments ?: emptyMap()),
        )
        kept.clear()
        return true
    }

    fun forget() {
        store.savePrayerSettings(null)
        // They were computed from the place, so they go with it.
        kept.clear()
    }
}

/** The five times of [date] on the clock of [zone], in their order; null for one that cannot be given. */
fun dayTimes(prayers: PrayerTimes, date: LocalDate, zone: ZoneId): Map<Prayer, LocalTime?> =
    Prayer.values().associateWith { prayers.timeOf(date, it)?.atZone(zone)?.toLocalTime() }
