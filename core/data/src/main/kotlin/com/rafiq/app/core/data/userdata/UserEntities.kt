package com.rafiq.app.core.data.userdata

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

// One entity per table of UserSchema (core/domain), which stays the registry of names and retention classes.
// UserSchemaInstrumentedTest compares the columns and keys Room creates with the SQL declared there.

@Entity(tableName = "tasbeeh_counter", indices = [Index(value = ["dhikr_key"], unique = true)])
data class CounterEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "dhikr_key") val dhikrKey: String,
    val count: Long,
    val target: Int?,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "deleted_at") val deletedAt: Long?,
)

@Entity(tableName = "tasbeeh_selection")
data class SelectionEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "dhikr_key") val dhikrKey: String,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "deleted_at") val deletedAt: Long?,
)

@Entity(tableName = "tasbeeh_session")
data class SessionEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "dhikr_key") val dhikrKey: String,
    @ColumnInfo(name = "started_at") val startedAt: Long,
    @ColumnInfo(name = "last_tap_at") val lastTapAt: Long,
    @ColumnInfo(name = "ended_at") val endedAt: Long?,
    val taps: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "deleted_at") val deletedAt: Long?,
)

@Entity(tableName = "notification_log", indices = [Index(value = ["schedule_id", "planned_at"], unique = true)])
data class ReminderLogEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "schedule_id") val scheduleId: String,
    val priority: String,
    @ColumnInfo(name = "planned_date") val plannedDate: String,
    @ColumnInfo(name = "planned_at") val plannedAt: Long,
    @ColumnInfo(name = "shown_at") val shownAt: Long?,
    val outcome: String?,
    @ColumnInfo(name = "suppression_reason") val suppressionReason: String?,
    val snoozes: Int,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "deleted_at") val deletedAt: Long?,
    @ColumnInfo(name = "snoozed_until") val snoozedUntil: Long?,
)

@Entity(tableName = "completion")
data class CompletionEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "dhikr_key") val dhikrKey: String,
    @ColumnInfo(name = "session_id") val sessionId: String,
    val target: Int,
    @ColumnInfo(name = "reached_at") val reachedAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "deleted_at") val deletedAt: Long?,
)

@Entity(tableName = "schedule")
data class ScheduleEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "collection_key") val collectionKey: String,
    @ColumnInfo(name = "occasion_key") val occasionKey: String,
    @ColumnInfo(name = "fixed_minute") val fixedMinute: Int?,
    val prayer: String?,
    @ColumnInfo(name = "offset_seconds") val offsetSeconds: Long?,
    val priority: String,
    val days: Int,
    val enabled: Boolean,
    @ColumnInfo(name = "catch_up") val catchUp: Boolean,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "deleted_at") val deletedAt: Long?,
)

@Entity(tableName = "schedule_override", indices = [Index(value = ["schedule_id", "date"], unique = true)])
data class ScheduleOverrideEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "schedule_id") val scheduleId: String,
    val date: String,
    @ColumnInfo(name = "moved_to") val movedTo: String?,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "deleted_at") val deletedAt: Long?,
)

@Entity(tableName = "prayer_settings")
data class PrayerSettingsEntity(
    @PrimaryKey val id: String,

    val latitude: Double,
    val longitude: Double,
    val method: String,
    val asr: String,
    @ColumnInfo(name = "high_latitude") val highLatitude: String?,
    val adjustments: String,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "deleted_at") val deletedAt: Long?,
)

@Entity(tableName = "quiet_hours")
data class QuietHoursEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "start_minute") val startMinute: Int,
    @ColumnInfo(name = "end_minute") val endMinute: Int,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "deleted_at") val deletedAt: Long?,
)

@Entity(tableName = "cadence")
data class CadenceEntity(
    @PrimaryKey val id: String,
    val level: Int,
    val since: String,
    val eased: Boolean,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "deleted_at") val deletedAt: Long?,
)

@Entity(tableName = "prayer_times")
data class PrayerDayEntity(
    @PrimaryKey val id: String,
    val basis: String,
    val fajr: Long?,
    val dhuhr: Long?,
    val asr: Long?,
    val maghrib: Long?,
    val isha: Long?,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "deleted_at") val deletedAt: Long?,
)

@Entity(tableName = "reminder_history")
data class ReminderHistoryEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "schedule_id") val scheduleId: String,
    val priority: String,
    val weekday: Int,
    @ColumnInfo(name = "half_hour") val halfHour: Int,
    val ramadan: Boolean,
    val result: String,
    val times: Long,
    val snoozes: Long,
    @ColumnInfo(name = "last_date") val lastDate: String,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "deleted_at") val deletedAt: Long?,
)

/** The id is the dhikr key. */
@Entity(tableName = "tasbeeh_total")
data class TasbeehTotalEntity(
    @PrimaryKey val id: String,
    val sessions: Long,
    val taps: Long,
    @ColumnInfo(name = "last_tap_at") val lastTapAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "deleted_at") val deletedAt: Long?,
)
