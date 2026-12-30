package com.rafiq.app.core.data.userdata

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

/** Deletes mark the row (plan 8: every table has deleted_at); saving the same id again brings it back. */
@Dao
abstract class ScheduleDao {
    @Query("SELECT * FROM schedule WHERE deleted_at IS NULL ORDER BY id")
    abstract fun schedules(): List<ScheduleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract fun putSchedule(row: ScheduleEntity)

    @Query("UPDATE schedule SET deleted_at = :now, updated_at = :now WHERE id = :id AND deleted_at IS NULL")
    abstract fun markDeleted(id: String, now: Long)

    @Query("SELECT * FROM schedule_override WHERE date >= :date AND deleted_at IS NULL ORDER BY date, schedule_id")
    abstract fun overridesSince(date: String): List<ScheduleOverrideEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract fun putOverride(row: ScheduleOverrideEntity)

    @Query("UPDATE schedule_override SET deleted_at = :now, updated_at = :now " +
        "WHERE schedule_id = :scheduleId AND date = :date AND deleted_at IS NULL")
    abstract fun markOverrideDeleted(scheduleId: String, date: String, now: Long)

    @Query("UPDATE schedule_override SET deleted_at = :now, updated_at = :now " +
        "WHERE schedule_id = :scheduleId AND deleted_at IS NULL")
    abstract fun markOverridesDeleted(scheduleId: String, now: Long)

    @Transaction
    open fun delete(scheduleId: String, now: Long) {
        markDeleted(scheduleId, now)
        markOverridesDeleted(scheduleId, now)
    }
}
