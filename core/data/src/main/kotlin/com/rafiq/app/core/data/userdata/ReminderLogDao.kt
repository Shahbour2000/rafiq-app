package com.rafiq.app.core.data.userdata

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface ReminderLogDao {
    @Query("SELECT * FROM notification_log WHERE schedule_id = :scheduleId AND planned_at = :plannedAt " +
        "AND deleted_at IS NULL")
    fun find(scheduleId: String, plannedAt: Long): ReminderLogEntity?

    @Query("SELECT * FROM notification_log WHERE planned_date >= :date AND deleted_at IS NULL ORDER BY planned_at")
    fun since(date: String): List<ReminderLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun put(row: ReminderLogEntity)
}
