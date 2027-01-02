package com.rafiq.app.core.data.userdata

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

/** Only the A1 tables the retention job folds, and what it folds them into. */
@Dao
interface RetentionDao {
    @Query("SELECT * FROM notification_log WHERE planned_date < :date")
    fun oldReminders(date: String): List<ReminderLogEntity>

    @Query("DELETE FROM notification_log WHERE planned_date < :date")
    fun deleteReminders(date: String): Int

    @Query("SELECT * FROM reminder_history")
    fun history(): List<ReminderHistoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun putHistory(rows: List<ReminderHistoryEntity>)

    @Query("SELECT * FROM tasbeeh_session WHERE ended_at IS NOT NULL AND last_tap_at < :before")
    fun oldSessions(before: Long): List<SessionEntity>

    @Query("DELETE FROM tasbeeh_session WHERE ended_at IS NOT NULL AND last_tap_at < :before")
    fun deleteSessions(before: Long): Int

    @Query("SELECT * FROM tasbeeh_total")
    fun totals(): List<TasbeehTotalEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun putTotals(rows: List<TasbeehTotalEntity>)
}
