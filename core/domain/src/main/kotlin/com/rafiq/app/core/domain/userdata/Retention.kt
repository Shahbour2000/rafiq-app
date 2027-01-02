package com.rafiq.app.core.domain.userdata

import com.rafiq.app.core.domain.schedule.PriorityClass
import com.rafiq.app.core.domain.schedule.ReminderEntry
import com.rafiq.app.core.domain.tasbeeh.TasbeehSession
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField

/** Plan 13: routine detail is kept this long, then folded into totals and deleted. Not a user setting. */
private const val KEPT_DAYS = 90L

private const val RAMADAN = 9

/** Folds and deletes what is old, all or nothing for each table. Blocking; keep it off the main thread. */
fun interface Retention {
    fun prune(now: Instant, zone: ZoneId)
}

/** Reminders planned before [date] and ended sessions last tapped before [instant] are old. */
data class RetentionCutoff(val date: LocalDate, val instant: Instant)

fun retentionCutoff(now: Instant, zone: ZoneId): RetentionCutoff {
    val date = now.atZone(zone).toLocalDate().minusDays(KEPT_DAYS)
    return RetentionCutoff(date, date.atStartOfDay(zone).toInstant())
}

/**
 * What is still told apart once a reminder's date is gone. [halfHour] counts from midnight; [result] is the name
 * of its outcome or of why it was not shown, UNANSWERED when it has neither.
 */
data class ReminderKind(
    val scheduleId: String,
    val priority: PriorityClass,
    val weekday: DayOfWeek,
    val halfHour: Int,
    val ramadan: Boolean,
    val result: String,
)

data class ReminderTally(val kind: ReminderKind, val times: Long, val snoozes: Long, val lastDate: LocalDate)

data class DhikrTotal(val dhikrKey: String, val sessions: Long, val taps: Long, val lastTapAt: Long)

/** The tallies that [old] changes, each with what [stored] already held. */
fun foldReminders(stored: List<ReminderTally>, old: List<ReminderEntry>, zone: ZoneId): List<ReminderTally> {
    val held = stored.associateBy { it.kind }
    return old.groupBy { kindOf(it, zone) }.map { (kind, rows) ->
        val before = held[kind]
        val last = rows.maxOf { it.date }
        ReminderTally(
            kind,
            times = (before?.times ?: 0) + rows.size,
            snoozes = (before?.snoozes ?: 0) + rows.sumOf { it.snoozes.toLong() },
            lastDate = before?.lastDate?.takeIf { it > last } ?: last,
        )
    }
}

/** The totals that [old] changes. An open session may still be counted into, so none is taken. */
fun foldSessions(stored: List<DhikrTotal>, old: List<TasbeehSession>): List<DhikrTotal> {
    require(old.all { it.endedAt != null }) { "an open session" }
    val held = stored.associateBy { it.dhikrKey }
    return old.groupBy { it.dhikrKey }.map { (key, sessions) ->
        val before = held[key]
        DhikrTotal(
            key,
            sessions = (before?.sessions ?: 0) + sessions.size,
            taps = (before?.taps ?: 0) + sessions.sumOf { it.taps },
            lastTapAt = maxOf(before?.lastTapAt ?: 0, sessions.maxOf { it.lastTapAt }),
        )
    }
}

private fun kindOf(row: ReminderEntry, zone: ZoneId): ReminderKind {
    val planned = row.plannedAt.atZone(zone).toLocalTime()
    return ReminderKind(
        row.scheduleId,
        row.priority,
        row.date.dayOfWeek,
        planned.hour * 2 + planned.minute / 30,
        HijrahDate.from(row.date).get(ChronoField.MONTH_OF_YEAR) == RAMADAN,
        row.outcome?.name ?: row.suppressed?.name ?: "UNANSWERED",
    )
}
