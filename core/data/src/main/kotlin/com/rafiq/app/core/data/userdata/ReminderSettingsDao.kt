package com.rafiq.app.core.data.userdata

import androidx.room.Dao

import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

/** Each table holds one row. Clearing marks it (plan 8); saving again brings it back. */
@Dao
abstract class ReminderSettingsDao {
    @Query("SELECT * FROM prayer_settings WHERE deleted_at IS NULL LIMIT 1")
    abstract fun prayerSettings(): PrayerSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract fun putPrayerSettings(row: PrayerSettingsEntity)

    @Query("UPDATE prayer_settings SET deleted_at = :now, updated_at = :now WHERE deleted_at IS NULL")
    abstract fun clearPrayerSettings(now: Long)

    @Query("SELECT * FROM quiet_hours WHERE deleted_at IS NULL LIMIT 1")
    abstract fun quietHours(): QuietHoursEntity?

    @Query("SELECT * FROM quiet_hours LIMIT 1")
    abstract fun lastQuietHours(): QuietHoursEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract fun putQuietHours(row: QuietHoursEntity)

    @Query("UPDATE quiet_hours SET deleted_at = :now, updated_at = :now WHERE deleted_at IS NULL")
    abstract fun clearQuietHours(now: Long)

    @Query("SELECT * FROM cadence WHERE deleted_at IS NULL LIMIT 1")
    abstract fun cadence(): CadenceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract fun putCadence(row: CadenceEntity)
}
