package com.rafiq.app.core.data.userdata

import com.rafiq.app.core.domain.schedule.DropReason
import com.rafiq.app.core.domain.schedule.PriorityClass
import com.rafiq.app.core.domain.schedule.ReminderEntry
import com.rafiq.app.core.domain.schedule.ReminderLog
import com.rafiq.app.core.domain.schedule.ReminderOutcome
import java.time.Instant
import java.time.LocalDate

/** Enums are stored by name: renaming one needs a migration. */
class RoomReminderLog(database: UserDatabase, private val clock: () -> Long) : ReminderLog {
    private val dao = database.reminderLogDao()

    override fun find(scheduleId: String, plannedAt: Instant): ReminderEntry? =
        dao.find(scheduleId, plannedAt.toEpochMilli())?.toEntry()

    override fun save(entry: ReminderEntry) = dao.put(
        ReminderLogEntity(
            id = entry.id,
            scheduleId = entry.scheduleId,
            priority = entry.priority.name,
            plannedDate = entry.date.toString(),
            plannedAt = entry.plannedAt.toEpochMilli(),
            shownAt = entry.shownAt?.toEpochMilli(),
            outcome = entry.outcome?.name,
            suppressionReason = entry.suppressed?.name,
            snoozes = entry.snoozes,
            updatedAt = clock(),
            deletedAt = null,
            snoozedUntil = entry.snoozedUntil?.toEpochMilli(),
        ),
    )

    override fun since(date: LocalDate): List<ReminderEntry> = dao.since(date.toString()).map { it.toEntry() }

    private fun ReminderLogEntity.toEntry() = ReminderEntry(
        id = id,
        scheduleId = scheduleId,
        priority = PriorityClass.valueOf(priority),
        date = LocalDate.parse(plannedDate),
        plannedAt = Instant.ofEpochMilli(plannedAt),
        shownAt = shownAt?.let(Instant::ofEpochMilli),
        outcome = outcome?.let(ReminderOutcome::valueOf),
        suppressed = suppressionReason?.let(DropReason::valueOf),
        snoozes = snoozes,
        snoozedUntil = snoozedUntil?.let(Instant::ofEpochMilli),
    )
}
