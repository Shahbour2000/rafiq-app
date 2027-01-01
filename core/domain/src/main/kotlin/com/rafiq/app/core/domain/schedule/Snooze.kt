package com.rafiq.app.core.domain.schedule

import java.time.Duration
import java.time.Instant
import java.time.ZoneId

private const val MAX_SNOOZES = 2

val SNOOZE_CHOICES: List<Duration> = listOf(10L, 30L, 60L).map(Duration::ofMinutes)

/**
 * When a snoozed notification comes back, or null when it has had its two snoozes and is let go for this
 * occasion, without comment (plan 19). The schedule itself never changes.
 */
fun snoozedUntil(now: Instant, choice: Duration, snoozesSoFar: Int): Instant? {
    require(choice in SNOOZE_CHOICES) { "not a snooze choice: $choice" }
    return if (canSnooze(snoozesSoFar)) now.plus(choice) else null
}

private fun canSnooze(snoozesSoFar: Int) = snoozesSoFar < MAX_SNOOZES

/** What one wake does with the snoozed reminders; [next] is when the soonest one still waiting is due. */
internal data class Returns(val show: Notification?, val record: List<ReminderEntry>, val next: Instant?)

/**
 * The snoozed rows of [logged] at [now]. Those that are due come back as one notification; those that no longer
 * should, because the reminder is off, their window has passed or quiet hours dropped them, are let go. One of the
 * user's own waits out quiet hours instead, and passes only when a later one of its schedule has come.
 */
internal fun snoozedReturns(
    now: Instant,
    logged: List<ReminderEntry>,
    schedules: List<Schedule>,
    zone: ZoneId,
    quiet: QuietHours?,
    window: (Occurrence) -> Duration,
): Returns {
    val byId = schedules.associateBy { it.id }
    val back = mutableListOf<Occurrence>()
    val record = mutableListOf<ReminderEntry>()
    val waiting = mutableListOf<Instant>()
    var offerAgain = true
    for (row in logged) {
        val until = row.snoozedUntil ?: continue
        val cleared = row.copy(snoozedUntil = null)
        val schedule = byId[row.scheduleId]
        if (schedule == null || !schedule.enabled) {
            record += cleared
            continue
        }
        if (until > now) {
            waiting += until
            continue
        }
        val item = Occurrence(schedule.copy(priority = row.priority), row.date, until)
        val quietNow = quiet != null && now.atZone(zone).toLocalTime() in quiet
        val own = row.priority == PriorityClass.P1
        val gaveWay = logged.any { it.scheduleId == row.scheduleId && it.date > row.date }
        when {
            deadline(item, window(item), quiet, zone) < now && (!own || gaveWay) -> record += cleared
            quietNow && (item.waitsForQuiet || own) -> waiting += quiet!!.endsAfter(now, zone)
            quietNow -> record += cleared
            else -> {
                back += item.copy(at = row.plannedAt)
                record += cleared
                offerAgain = offerAgain && canSnooze(row.snoozes)
            }
        }
    }
    val show = if (back.isEmpty()) null else Notification(now, back.sortedWith(byClass), offerAgain)
    return Returns(show, record, waiting.minOrNull())
}
