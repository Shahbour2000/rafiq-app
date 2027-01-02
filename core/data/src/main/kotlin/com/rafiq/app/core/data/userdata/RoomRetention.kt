package com.rafiq.app.core.data.userdata

import com.rafiq.app.core.domain.schedule.PriorityClass
import com.rafiq.app.core.domain.tasbeeh.TasbeehSession
import com.rafiq.app.core.domain.userdata.DhikrTotal
import com.rafiq.app.core.domain.userdata.ReminderKind
import com.rafiq.app.core.domain.userdata.ReminderTally
import com.rafiq.app.core.domain.userdata.Retention
import com.rafiq.app.core.domain.userdata.foldReminders
import com.rafiq.app.core.domain.userdata.foldSessions
import com.rafiq.app.core.domain.userdata.retentionCutoff
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * Plan 13.3: in one transaction a table, the totals are written and checked, and only then do the rows go. A
 * failed check throws, which undoes all of it.
 */
class RoomRetention(private val database: UserDatabase, private val clock: () -> Long) : Retention {
    private val dao = database.retentionDao()

    override fun prune(now: Instant, zone: ZoneId) {
        val cutoff = retentionCutoff(now, zone)
        database.runInTransaction { pruneReminders(cutoff.date.toString(), zone) }
        database.runInTransaction { pruneSessions(cutoff.instant.toEpochMilli()) }
    }

    private fun pruneReminders(before: String, zone: ZoneId) {
        val rows = dao.oldReminders(before)
        if (rows.isEmpty()) return
        // A row marked deleted goes without being counted.
        val old = rows.filter { it.deletedAt == null }.map { it.toEntry() }
        val stored = dao.history()
        dao.putHistory(foldReminders(stored.map { it.toTally() }, old, zone).map { it.toEntity() })
        check(dao.history().sumOf { it.times } == stored.sumOf { it.times } + old.size) { "reminders miscounted" }
        check(dao.deleteReminders(before) == rows.size) { "reminders changed while they were folded" }
    }

    private fun pruneSessions(before: Long) {
        val rows = dao.oldSessions(before)
        if (rows.isEmpty()) return
        val old = rows.filter { it.deletedAt == null }
            .map { TasbeehSession(it.id, it.dhikrKey, it.startedAt, it.lastTapAt, it.endedAt, it.taps) }
        val stored = dao.totals()
        val now = clock()
        dao.putTotals(
            foldSessions(stored.map { DhikrTotal(it.id, it.sessions, it.taps, it.lastTapAt) }, old)
                .map { TasbeehTotalEntity(it.dhikrKey, it.sessions, it.taps, it.lastTapAt, now, null) },
        )
        check(dao.totals().sumOf { it.taps } == stored.sumOf { it.taps } + old.sumOf { it.taps }) {
            "taps miscounted"
        }
        check(dao.deleteSessions(before) == rows.size) { "sessions changed while they were folded" }
    }

    private fun ReminderHistoryEntity.toTally() = ReminderTally(
        ReminderKind(
            scheduleId, PriorityClass.valueOf(priority), DayOfWeek.of(weekday), halfHour, ramadan, result,
        ),
        times, snoozes, LocalDate.parse(lastDate),
    )

    private fun ReminderTally.toEntity() = ReminderHistoryEntity(
        id = with(kind) { "$scheduleId|$priority|${weekday.value}|$halfHour|$ramadan|$result" },
        scheduleId = kind.scheduleId,
        priority = kind.priority.name,
        weekday = kind.weekday.value,
        halfHour = kind.halfHour,
        ramadan = kind.ramadan,
        result = kind.result,
        times = times,
        snoozes = snoozes,
        lastDate = lastDate.toString(),
        updatedAt = clock(),
        deletedAt = null,
    )
}
