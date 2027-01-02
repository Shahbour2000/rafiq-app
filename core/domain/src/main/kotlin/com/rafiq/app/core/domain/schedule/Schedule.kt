package com.rafiq.app.core.domain.schedule

import java.time.DayOfWeek
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

enum class Prayer { FAJR, DHUHR, ASR, MAGHRIB, ISHA }

/**
 * Plan 19: P1 the user's own, P2 prayer-anchored, P3 time-anchored, P4 contextual, P5 suggested. The essential
 * reminders are P1; the smart ones, which the AI will propose, are P2 and P3 (0066).
 */
enum class PriorityClass { P1, P2, P3, P4, P5 }

sealed interface TimeRule {
    data class Fixed(val time: LocalTime) : TimeRule

    /** [offset] from the prayer, before it when negative; less than a day either way. */
    data class AtPrayer(val prayer: Prayer, val offset: Duration) : TimeRule {
        init {
            require(offset.abs() < Duration.ofDays(1)) { "offset must be less than a day: $offset" }
        }
    }
}

val EVERY_DAY: Set<DayOfWeek> = DayOfWeek.values().toSet()

/** A schedule is data (plan 19). [days] are the days of the rule's own date: an anchored rule's prayer day. */
data class Schedule(
    val id: String,
    val collectionKey: String,
    val rule: TimeRule,
    val priority: PriorityClass,
    val days: Set<DayOfWeek>,
    val enabled: Boolean,
    val occasionKey: String,
    /** Plan 19: show it when quiet hours end, instead of dropping it. */
    val catchUpAfterQuiet: Boolean = false,
)

/** Prayer times come from the prayer-time engine (plan 18). Null when they are not known for that date. */
fun interface PrayerTimes {
    fun timeOf(date: LocalDate, prayer: Prayer): Instant?
}

data class Occurrence(
    val schedule: Schedule,
    val date: LocalDate,
    val at: Instant,
    /** The user chose this day's time himself (plan 19, rule 4). */
    val movedByHand: Boolean = false,
    /** A time he chose fell in quiet hours, so [at] is their end; the notification says so (0034). */
    val heldForQuiet: Boolean = false,
) {
    /** Quiet hours delay it instead of dropping it. */
    val waitsForQuiet: Boolean get() = movedByHand || schedule.catchUpAfterQuiet
}

/**
 * The user's own change to one day of a schedule (plan 19, rule 4). [date] is the day of the rule's own time.
 * A null [movedTo] skips that day; otherwise it is the local time chosen instead, that day or the next.
 */
data class DayOverride(val scheduleId: String, val date: LocalDate, val movedTo: LocalDateTime?) {
    init {
        require(movedTo == null || movedTo.toLocalDate() in date..date.plusDays(1)) {
            "a time is moved within its day or into the next: $date to $movedTo"
        }
    }
}
