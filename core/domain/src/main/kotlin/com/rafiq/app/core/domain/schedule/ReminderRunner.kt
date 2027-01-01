package com.rafiq.app.core.domain.schedule

import java.time.Duration
import java.time.Instant
import java.time.ZoneId

/** Puts a notification in front of the user; false when the system would not take it. */
fun interface ReminderNotifier {
    fun post(notification: Notification): Boolean
}

/**
 * The life of a reminder over the stored schedules and the log: shown, then done, dismissed or ignored
 * (plan 19, 19.2). Blocking calls; keep them off the main thread, one at a time.
 */
class ReminderRunner(

    private val store: ScheduleStore,
    private val log: ReminderLog,
    private val prayers: PrayerTimes,
    private val notifier: ReminderNotifier,
    private val window: (Occurrence) -> Duration,
) {
    /**
     * One wake, saved. Returns when to wake again. [restartedAt] is when the phone last started; the other
     * arguments are those of [wakeReminders].
     */
    fun wake(
        now: Instant,
        notBefore: Instant,
        zone: ZoneId,
        limits: Limits,
        quiet: QuietHours?,
        restartedAt: Instant = Instant.MIN,
    ): Instant? {
        val since = logNeededFrom(now, zone)
        val schedules = store.schedules()
        val logged = log.since(since)
        unanswered(now, restartedAt, logged, schedules).forEach(log::save)

        val wake = wakeReminders(now, notBefore, schedules, store.overridesSince(since), prayers, zone, limits,
            quiet, logged, store.changedAt(), window)
        // Posted before saved: stopped in between, a reminder comes twice rather than never.

        val refused = wake.show.filterNot(notifier::post)
            .flatMap { it.items }
            .mapTo(mutableSetOf()) { it.schedule.id to it.date }
        wake.record.forEach { row ->
            // One back from a snooze was delivered once already.
            val notDelivered = row.shownAt != null && row.snoozes == 0 && (row.scheduleId to row.date) in refused
            log.save(if (notDelivered) row.copy(shownAt = null, suppressed = DropReason.NOT_DELIVERED) else row)
        }
        return wake.next
    }

    fun done(scheduleId: String, plannedAt: Instant) = answer(scheduleId, plannedAt, ReminderOutcome.DONE)

    fun dismissed(scheduleId: String, plannedAt: Instant) = answer(scheduleId, plannedAt, ReminderOutcome.DISMISSED)

    /** A tap on the notification. It answers nothing, so it never replaces an answer. */
    fun opened(scheduleId: String, plannedAt: Instant) {
        val row = log.find(scheduleId, plannedAt) ?: return
        if (row.shownAt == null || row.snoozedUntil != null) return
        if (row.outcome == null || row.outcome == ReminderOutcome.IGNORED) {
            log.save(row.copy(outcome = ReminderOutcome.OPENED))
        }
    }

    /** Brings it back after [choice] (plan 19). The schedule itself never changes. */
    fun snooze(scheduleId: String, plannedAt: Instant, choice: Duration, now: Instant) {
        val row = log.find(scheduleId, plannedAt) ?: return
        // Already waiting: the same notification tapped twice.
        if (row.shownAt == null || row.outcome == ReminderOutcome.DONE || row.snoozedUntil != null) return
        val until = snoozedUntil(now, choice, row.snoozes) ?: return
        log.save(row.copy(outcome = null, snoozes = row.snoozes + 1, snoozedUntil = until))
    }

    /** Done stays done. A later tap on one counted as ignored replaces that. */
    private fun answer(scheduleId: String, plannedAt: Instant, outcome: ReminderOutcome) {

        val row = log.find(scheduleId, plannedAt) ?: return
        if (row.shownAt == null || row.outcome == ReminderOutcome.DONE) return
        log.save(row.copy(outcome = outcome, snoozedUntil = null))
    }

    /**
     * The rows nothing more can happen to: cleared by a restart (plan 19.2, phone off), or left alone until the
     * window ended, which is ignored. A snooze is an interaction.
     */
    private fun unanswered(
        now: Instant,
        restartedAt: Instant,
        logged: List<ReminderEntry>,
        schedules: List<Schedule>,
    ): List<ReminderEntry> {
        val byId = schedules.associateBy { it.id }
        return logged.mapNotNull { row ->
            val shownAt = row.shownAt ?: return@mapNotNull null
            if (row.outcome != null || row.snoozes > 0) return@mapNotNull null
            if (shownAt < restartedAt) return@mapNotNull row.copy(outcome = ReminderOutcome.CLEARED)
            // A schedule that is gone has no window to judge by.
            val schedule = byId[row.scheduleId] ?: return@mapNotNull null
            val ends = shownAt + window(Occurrence(schedule, row.date, shownAt))
            row.takeIf { ends < now }?.copy(outcome = ReminderOutcome.IGNORED)
        }
    }
}
