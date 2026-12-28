package com.rafiq.app.core.domain.schedule

import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

/** Yesterday, for an offset that passes midnight, then a full week ahead. */
private val SEARCH_DAYS = -1L..8L

/**
 * The first time [schedule] is due strictly after [after], or null if it never is. A fixed time the clock skips
 * moves forward by the gap; one the clock repeats is due at the first of the two only.
 */
fun nextOccurrence(schedule: Schedule, after: Instant, zone: ZoneId, prayers: PrayerTimes): Occurrence? {
    if (!schedule.enabled) return null
    val today = after.atZone(zone).toLocalDate()
    return SEARCH_DAYS.asSequence()
        .map { today.plusDays(it) }
        .filter { it.dayOfWeek in schedule.days }
        .mapNotNull { date ->
            val at = when (val rule = schedule.rule) {
                is TimeRule.Fixed -> ZonedDateTime.of(date, rule.time, zone).toInstant()
                is TimeRule.AtPrayer -> prayers.timeOf(date, rule.prayer)?.plus(rule.offset)
            }
            at?.let { Occurrence(schedule, date, it) }
        }
        .firstOrNull { it.at > after }
}

/** Everything due at the earliest coming instant: what the one armed alarm stands for (plan 19). */
fun soonestOccurrences(
    schedules: List<Schedule>,
    after: Instant,
    zone: ZoneId,
    prayers: PrayerTimes,
): List<Occurrence> {
    val coming = schedules.mapNotNull { nextOccurrence(it, after, zone, prayers) }
    val soonest = coming.minOfOrNull { it.at } ?: return emptyList()
    return coming.filter { it.at == soonest }
}

/** Every occurrence after [after] up to and including [until], in time order: what [planNotifications] is given. */
fun occurrencesBetween(
    schedules: List<Schedule>,
    after: Instant,
    until: Instant,
    zone: ZoneId,
    prayers: PrayerTimes,
): List<Occurrence> =
    schedules.flatMap { schedule ->
        generateSequence(nextOccurrence(schedule, after, zone, prayers)) {
            nextOccurrence(schedule, it.at, zone, prayers)
        }.takeWhile { it.at <= until }.toList()
    }.sortedBy { it.at }
