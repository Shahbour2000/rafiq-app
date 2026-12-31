package com.rafiq.app.core.data.userdata

import com.rafiq.app.core.domain.schedule.DayOverride
import com.rafiq.app.core.domain.schedule.Prayer
import com.rafiq.app.core.domain.schedule.PriorityClass
import com.rafiq.app.core.domain.schedule.Schedule
import com.rafiq.app.core.domain.schedule.ScheduleStore
import com.rafiq.app.core.domain.schedule.TimeRule
import java.time.DayOfWeek
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/**
 * Enums are stored by name: renaming one needs a migration. A fixed time is kept to the minute; days are bits,
 * Monday the lowest.
 */
class RoomScheduleStore(database: UserDatabase, private val clock: () -> Long) : ScheduleStore {
    private val dao = database.scheduleDao()

    override fun schedules(): List<Schedule> = dao.schedules().map { it.toSchedule() }

    override fun changedAt(): Map<String, Instant> =
        dao.schedules().associate { it.id to Instant.ofEpochMilli(it.updatedAt) }

    override fun save(schedule: Schedule) {
        val fixed = schedule.rule as? TimeRule.Fixed
        val anchored = schedule.rule as? TimeRule.AtPrayer
        dao.putSchedule(
            ScheduleEntity(
                id = schedule.id,
                collectionKey = schedule.collectionKey,
                occasionKey = schedule.occasionKey,
                fixedMinute = fixed?.let { it.time.toSecondOfDay() / 60 },
                prayer = anchored?.prayer?.name,
                offsetSeconds = anchored?.offset?.seconds,
                priority = schedule.priority.name,
                days = schedule.days.sumOf { 1 shl it.ordinal },
                enabled = schedule.enabled,
                catchUp = schedule.catchUpAfterQuiet,
                updatedAt = clock(),
                deletedAt = null,
            ),
        )
    }

    override fun delete(scheduleId: String) = dao.delete(scheduleId, clock())

    override fun overridesSince(date: LocalDate): List<DayOverride> = dao.overridesSince(date.toString()).map {
        DayOverride(it.scheduleId, LocalDate.parse(it.date), it.movedTo?.let(LocalDateTime::parse))
    }

    override fun save(change: DayOverride) = dao.putOverride(
        ScheduleOverrideEntity(
            id = "${change.scheduleId}@${change.date}",
            scheduleId = change.scheduleId,
            date = change.date.toString(),
            movedTo = change.movedTo?.toString(),
            updatedAt = clock(),
            deletedAt = null,
        ),
    )

    override fun removeOverride(scheduleId: String, date: LocalDate) =
        dao.markOverrideDeleted(scheduleId, date.toString(), clock())

    private fun ScheduleEntity.toSchedule() = Schedule(
        id = id,
        collectionKey = collectionKey,
        rule = if (fixedMinute != null) {
            TimeRule.Fixed(LocalTime.ofSecondOfDay(fixedMinute * 60L))
        } else {
            TimeRule.AtPrayer(Prayer.valueOf(prayer!!), Duration.ofSeconds(offsetSeconds!!))
        },
        priority = PriorityClass.valueOf(priority),
        days = DayOfWeek.values().filterTo(mutableSetOf()) { days and (1 shl it.ordinal) != 0 },
        enabled = enabled,
        occasionKey = occasionKey,
        catchUpAfterQuiet = catchUp,
    )
}
