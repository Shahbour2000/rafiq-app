package com.rafiq.app.core.domain.schedule

import java.time.LocalDate

/** The user's schedules and his changes to single days. Blocking calls; keep them off the main thread. */
interface ScheduleStore {
    fun schedules(): List<Schedule>

    /** Adds the schedule, or replaces the one with its id. */
    fun save(schedule: Schedule)

    /** Its day changes go with it. */
    fun delete(scheduleId: String)

    fun overridesSince(date: LocalDate): List<DayOverride>

    /** Replaces the change of the same schedule and day. */
    fun save(change: DayOverride)

    fun removeOverride(scheduleId: String, date: LocalDate)
}
