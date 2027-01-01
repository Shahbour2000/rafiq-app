package com.rafiq.app.core.domain.schedule

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/** How far back a wake accounts for what it missed. Older than this is let go without a row. */
private val LOOK_BACK = Duration.ofDays(2)

/** Far enough to find the next time of a schedule that runs one day a week. */
private val LOOK_AHEAD = Duration.ofDays(8)

/** What one wake does: what to show now, the rows to save, and when to wake again (null: nothing is coming). */
data class ReminderWake(val show: List<Notification>, val record: List<ReminderEntry>, val next: Instant?)

/**
 * The first day of the log that [wakeReminders] needs: the look-back, one day for a time moved past midnight and
 * one for a change of time zone.
 */
fun logNeededFrom(now: Instant, zone: ZoneId): LocalDate = now.minus(LOOK_BACK).atZone(zone).toLocalDate().minusDays(2)

/**
 * Decides everything again from the schedules and the log, so an alarm, a restart and a change of clock or time
 * zone are one case (plan 19). Nothing is kept between calls but the log: save [ReminderWake.record] after
 * showing [ReminderWake.show].
 *
 * [notBefore] is when these schedules took effect: nothing due earlier counts as missed. [window] is how long
 * after its time a reminder may still be shown; the plan sets no number until T13 is measured (19.1). One of the
 * user's own (P1) is not held to it: it gives way only to a later one of the same schedule.
 */
fun wakeReminders(
    now: Instant,
    notBefore: Instant,
    schedules: List<Schedule>,
    overrides: List<DayOverride>,
    prayers: PrayerTimes,
    zone: ZoneId,
    limits: Limits,
    quiet: QuietHours?,
    logged: List<ReminderEntry>,
    changedAt: Map<String, Instant> = emptyMap(),
    window: (Occurrence) -> Duration,
): ReminderWake {
    val decided = logged.mapTo(mutableSetOf()) { it.scheduleId to it.plannedAt }
    // A day already shown stays shown when its time changes, by hand or with the time zone.
    val shownDays = logged.filter { it.shownAt != null }.mapTo(mutableSetOf()) { it.scheduleId to it.date }
    val due = occurrencesBetween(schedules, maxOf(notBefore, now - LOOK_BACK), now + LOOK_AHEAD, zone, prayers,
        overrides)
        .filter { (it.schedule.id to it.at) !in decided && (it.schedule.id to it.date) !in shownDays }
        // A schedule turned on or edited today does not owe what was due before that.
        .filter { item -> changedAt[item.schedule.id].let { it == null || item.at >= it } }

    // The last day of each schedule that has come, whether decided before or due now.
    val reached = (logged.map { it.scheduleId to it.date } +
        due.filter { it.at <= now }.map { it.schedule.id to it.date })
        .groupBy({ it.first }, { it.second })
        .mapValues { (_, days) -> days.maxOf { it } }
    fun gaveWay(item: Occurrence) = reached[item.schedule.id].let { it != null && it > item.date }
    fun tooLate(item: Occurrence) = deadline(item, window(item), quiet, zone) < now

    // Too late ones leave before the plan, so they take no place under a limit.
    val (expired, live) = due.partition { tooLate(it) && (it.schedule.priority != PriorityClass.P1 || gaveWay(it)) }
    val plan = planNotifications(live, limits, quiet, zone, shownBefore(logged, schedules))

    // The plan moves a waiting item to the end of quiet hours; its row keeps its own time.
    val planned = live.associate { (it.schedule.id to it.date) to it.at }
    fun own(item: Occurrence) = planned.getValue(item.schedule.id to item.date)

    val record = expired.map { suppressedRow(it, it.at, DropReason.LATE) }.toMutableList()
    record += plan.dropped
        .map { it to own(it.occurrence) }
        .filter { (_, at) -> at <= now }
        .map { (dropped, at) -> suppressedRow(dropped.occurrence, at, dropped.reason) }

    val (ready, coming) = plan.notifications.partition { it.at <= now }
    val quietNow = quiet != null && now.atZone(zone).toLocalTime() in quiet
    // Only the user's own are still here past their time. Several of them are one notification, not a burst.
    val (late, onTime) = ready.partition { n -> n.items.all { tooLate(it.copy(at = own(it))) } }
    val caughtUp = late.flatMap { it.items }.sortedWith(byClass)
    val show = mutableListOf<Notification>()
    var heldUntil: Instant? = null
    for (notification in onTime + listOfNotNull(caughtUp.ifEmpty { null }?.let { Notification(now, it) })) {
        if (!quietNow) {
            // Each item with its own time, as its row has it, so an answer finds the row.
            show += Notification(now, notification.items.map { it.copy(at = own(it)) })
            record += notification.items.map { shownRow(it, own(it), now) }
            continue
        }
        // Delivered late, into quiet hours: nothing is shown now (plan 19).
        val (held, dropped) = notification.items.partition {
            it.waitsForQuiet || it.schedule.priority == PriorityClass.P1
        }
        if (held.isNotEmpty()) heldUntil = quiet!!.endsAfter(now, zone)
        record += dropped.map { suppressedRow(it, own(it), DropReason.QUIET_HOURS) }
    }

    val snoozed = snoozedReturns(now, logged + record, schedules, zone, quiet, window)
    snoozed.show?.let { show += it }
    record += snoozed.record

    val next = listOfNotNull(coming.minOfOrNull { it.at }, heldUntil, snoozed.next).minOrNull()
    return ReminderWake(show, record, next)
}

/** The last instant [item] may still be shown. For one that waits for quiet hours, its window starts over. */
internal fun deadline(item: Occurrence, window: Duration, quiet: QuietHours?, zone: ZoneId): Instant {
    val end = item.at + window
    if (quiet == null || !item.waitsForQuiet) return end
    fun isQuiet(instant: Instant) = instant.atZone(zone).toLocalTime() in quiet
    return when {
        isQuiet(item.at) -> quiet.endsAfter(item.at, zone) + window
        isQuiet(end) -> quiet.endsAfter(end, zone) + window
        else -> end
    }
}

/** The log as the plan counts it: rows shown at one instant were one notification. */
private fun shownBefore(logged: List<ReminderEntry>, schedules: List<Schedule>): List<Notification> {
    val byId = schedules.associateBy { it.id }
    return logged.filter { it.shownAt != null }
        .groupBy { it.shownAt!! }
        .map { (shownAt, rows) ->
            Notification(shownAt, rows.map { row ->
                // A schedule that is gone still counts toward the limits.
                val schedule = byId[row.scheduleId] ?: Schedule(row.scheduleId, row.scheduleId,
                    TimeRule.Fixed(LocalTime.MIDNIGHT), row.priority, EVERY_DAY, false, row.scheduleId)
                Occurrence(schedule.copy(priority = row.priority), row.date, shownAt)
            })
        }
}

private fun row(item: Occurrence, plannedAt: Instant, shownAt: Instant?, reason: DropReason?) = ReminderEntry(
    id = "${item.schedule.id}@${plannedAt.toEpochMilli()}",
    scheduleId = item.schedule.id,
    priority = item.schedule.priority,
    date = item.date,
    plannedAt = plannedAt,
    shownAt = shownAt,
    outcome = null,
    suppressed = reason,
    snoozes = 0,
)

private fun shownRow(item: Occurrence, plannedAt: Instant, shownAt: Instant) = row(item, plannedAt, shownAt, null)

private fun suppressedRow(item: Occurrence, plannedAt: Instant, reason: DropReason) =
    row(item, plannedAt, null, reason)
