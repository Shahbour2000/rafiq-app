package com.rafiq.app.core.domain.schedule

import java.time.Duration

/**
 * How long after its time a reminder may still be shown (plan 19.1). One anchored to a prayer lasts until the
 * next prayer starts; the others, and one whose next prayer is not known, get [otherwise] (0037).
 */
fun occasionWindow(prayers: PrayerTimes, otherwise: Duration): (Occurrence) -> Duration = { item ->
    val next = if (item.schedule.rule is TimeRule.AtPrayer) {
        // A time moved by hand can be on the next day, and Isha can be followed only by tomorrow's Fajr.
        (-1L..2L)
            .flatMap { days -> Prayer.values().mapNotNull { prayers.timeOf(item.date.plusDays(days), it) } }
            .filter { it > item.at }
            .minOrNull()
    } else {
        null
    }
    next?.let { Duration.between(item.at, it) } ?: otherwise
}
