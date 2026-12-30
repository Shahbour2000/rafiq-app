package com.rafiq.app.core.domain.schedule

import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

/** Yesterday, for an offset that passes midnight, then a full week ahead. */
private val SEARCH_DAYS = -1L..8L

/**
 * The first time [schedule] is due strictly after [after], or null if it never is. A fixed time the clock skips
 * moves forward by the gap; one the clock repeats is due at the first of the two only. [overrides] are applied
 * on top of the rule, whoever wrote it; the last one for a day stands.
 */
fun nextOccurrence(
    schedule: Schedule,
    after: Instant,
    zone: ZoneId,
    prayers: PrayerTimes,
    overrides: List<DayOverride> = emptyList(),
): Occurrence? {
    if (!schedule.enabled) return null
    val today = after.atZone(zone).toLocalDate()
    val changed = overrides.filter { it.scheduleId == schedule.id }.associateBy { it.date }
    // A moved time is one the user edited by hand: plan 19 makes it P1.
    val own = schedule.copy(priority = PriorityClass.P1)
    return SEARCH_DAYS.asSequence()
        .map { today.plusDays(it) }
        .filter { it.dayOfWeek in schedule.days }
        .mapNotNull { date ->
            val change = changed[date]
            if (change != null) {
                change.movedTo?.let { Occurrence(own, date, it.atZone(zone).toInstant(), movedByHand = true) }
            } else {
                val at = when (val rule = schedule.rule) {
                    is TimeRule.Fixed -> ZonedDateTime.of(date, rule.time, zone).toInstant()
                    is TimeRule.AtPrayer -> prayers.timeOf(date, rule.prayer)?.plus(rule.offset)
                }
                at?.let { Occurrence(schedule, date, it) }
            }
        }
        // Not the first by date: a moved time can fall after the next day's own.
        .filter { it.at > after }
        .minByOrNull { it.at }
}

/** Everything due at the earliest coming instant: what the one armed alarm stands for (plan 19). */
fun soonestOccurrences(
    schedules: List<Schedule>,
    after: Instant,
    zone: ZoneId,
    prayers: PrayerTimes,
    overrides: List<DayOverride> = emptyList(),
): List<Occurrence> {
    val coming = schedules.mapNotNull { nextOccurrence(it, after, zone, prayers, overrides) }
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
    overrides: List<DayOverride> = emptyList(),
): List<Occurrence> =
    schedules.flatMap { schedule ->
        generateSequence(nextOccurrence(schedule, after, zone, prayers, overrides)) {
            nextOccurrence(schedule, it.at, zone, prayers, overrides)
        }.takeWhile { it.at <= until }.toList()
    }.sortedBy { it.at }
