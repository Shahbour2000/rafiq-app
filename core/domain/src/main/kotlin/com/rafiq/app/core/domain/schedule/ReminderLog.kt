package com.rafiq.app.core.domain.schedule

import java.time.Instant
import java.time.LocalDate

/**
 * OPENED is a tap on the notification: an interaction, so not ignored, and no answer either (plan 19.2). CLEARED is
 * one a restart took off the status bar before any of that: it says nothing about the user.
 */
enum class ReminderOutcome { DONE, DISMISSED, IGNORED, OPENED, CLEARED }

/**
 * One row of the notification log (plan 8, 19): one reminder of one schedule. [date] and [plannedAt] are the
 * schedule's own day and time, also when the notification was moved or merged. [priority] is stored because the
 * schedule can change later. Shown or [suppressed], never both. [snoozedUntil] is set only while a snoozed one is
 * still to come back.
 */
data class ReminderEntry(
    val id: String,
    val scheduleId: String,
    val priority: PriorityClass,
    val date: LocalDate,
    val plannedAt: Instant,
    val shownAt: Instant?,
    val outcome: ReminderOutcome?,
    val suppressed: DropReason?,
    val snoozes: Int,
    val snoozedUntil: Instant? = null,
) {
    init {
        require(shownAt == null || suppressed == null) { "shown and suppressed: $id" }
        require(shownAt != null || outcome == null) { "an outcome without being shown: $id" }
        require(snoozedUntil == null || (shownAt != null && outcome == null)) { "snoozed, but not waiting: $id" }
    }
}

/** Blocking calls; the caller keeps them off the main thread. */
interface ReminderLog {
    fun find(scheduleId: String, plannedAt: Instant): ReminderEntry?

    /** Replaces the row of the same schedule and planned time. */
    fun save(entry: ReminderEntry)

    fun since(date: LocalDate): List<ReminderEntry>
}

/** The log as the cadence rule reads it. One never shown, or cleared by a restart, is no evidence. */
fun reminderEvents(entries: List<ReminderEntry>): List<ReminderEvent> = entries.flatMap { entry ->
    if (entry.shownAt == null || entry.outcome == ReminderOutcome.CLEARED) return@flatMap emptyList()
    val outcome = when (entry.outcome) {
        ReminderOutcome.DONE -> ReminderAction.DONE
        ReminderOutcome.DISMISSED -> ReminderAction.DISMISSED
        ReminderOutcome.IGNORED -> ReminderAction.IGNORED
        ReminderOutcome.OPENED, ReminderOutcome.CLEARED, null -> null
    }
    (listOf(ReminderAction.SHOWN) + List(entry.snoozes) { ReminderAction.SNOOZED } + listOfNotNull(outcome))
        .map { ReminderEvent(entry.date, it, entry.priority) }
}
