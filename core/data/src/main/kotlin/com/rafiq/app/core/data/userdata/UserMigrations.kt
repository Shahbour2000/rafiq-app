package com.rafiq.app.core.data.userdata

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.rafiq.app.core.domain.userdata.UserSchema
import java.io.File

/** Version 2 adds the notification log. Nothing that version 1 holds is touched. */
internal val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `notification_log` (`id` TEXT NOT NULL, `schedule_id` TEXT NOT NULL, " +
                "`priority` TEXT NOT NULL, `planned_date` TEXT NOT NULL, `planned_at` INTEGER NOT NULL, " +
                "`shown_at` INTEGER, `outcome` TEXT, `suppression_reason` TEXT, `snoozes` INTEGER NOT NULL, " +
                "`updated_at` INTEGER NOT NULL, `deleted_at` INTEGER, PRIMARY KEY(`id`))",
        )
        db.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS `index_notification_log_schedule_id_planned_at` " +
                "ON `notification_log` (`schedule_id`, `planned_at`)",
        )
    }
}

/** Version 3 adds the schedules and the changes to single days. Nothing older is touched. */
internal val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `schedule` (`id` TEXT NOT NULL, `collection_key` TEXT NOT NULL, " +
                "`occasion_key` TEXT NOT NULL, `fixed_minute` INTEGER, `prayer` TEXT, `offset_seconds` INTEGER, " +
                "`priority` TEXT NOT NULL, `days` INTEGER NOT NULL, `enabled` INTEGER NOT NULL, " +
                "`catch_up` INTEGER NOT NULL, `updated_at` INTEGER NOT NULL, `deleted_at` INTEGER, " +
                "PRIMARY KEY(`id`))",
        )
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `schedule_override` (`id` TEXT NOT NULL, `schedule_id` TEXT NOT NULL, " +
                "`date` TEXT NOT NULL, `moved_to` TEXT, `updated_at` INTEGER NOT NULL, `deleted_at` INTEGER, " +
                "PRIMARY KEY(`id`))",
        )
        db.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS `index_schedule_override_schedule_id_date` " +
                "ON `schedule_override` (`schedule_id`, `date`)",
        )
    }
}

/** Version 4 adds the place, the quiet hours and the cadence level. Nothing older is touched. */
internal val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `prayer_settings` (`id` TEXT NOT NULL, `latitude` REAL NOT NULL, " +
                "`longitude` REAL NOT NULL, `method` TEXT NOT NULL, `asr` TEXT NOT NULL, `high_latitude` TEXT, " +
                "`adjustments` TEXT NOT NULL, `updated_at` INTEGER NOT NULL, `deleted_at` INTEGER, " +
                "PRIMARY KEY(`id`))",
        )
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `quiet_hours` (`id` TEXT NOT NULL, `start_minute` INTEGER NOT NULL, " +
                "`end_minute` INTEGER NOT NULL, `updated_at` INTEGER NOT NULL, `deleted_at` INTEGER, " +
                "PRIMARY KEY(`id`))",
        )
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `cadence` (`id` TEXT NOT NULL, `level` INTEGER NOT NULL, " +
                "`since` TEXT NOT NULL, `eased` INTEGER NOT NULL, `updated_at` INTEGER NOT NULL, " +
                "`deleted_at` INTEGER, PRIMARY KEY(`id`))",
        )
    }
}

/** Version 5 adds when a snoozed reminder comes back. Nothing older is touched. */
internal val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `notification_log` ADD COLUMN `snoozed_until` INTEGER")
    }
}

/** Version 6 adds the prayer times computed ahead. Nothing older is touched. */
internal val MIGRATION_5_6 = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `prayer_times` (`id` TEXT NOT NULL, `basis` TEXT NOT NULL, " +
                "`fajr` INTEGER, `dhuhr` INTEGER, `asr` INTEGER, `maghrib` INTEGER, `isha` INTEGER, " +
                "`updated_at` INTEGER NOT NULL, `deleted_at` INTEGER, PRIMARY KEY(`id`))",
        )
    }
}

/** Version 7 adds what old routine detail is folded into. Nothing older is touched. */
internal val MIGRATION_6_7 = object : Migration(6, 7) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `reminder_history` (`id` TEXT NOT NULL, `schedule_id` TEXT NOT NULL, " +
                "`priority` TEXT NOT NULL, `weekday` INTEGER NOT NULL, `half_hour` INTEGER NOT NULL, " +
                "`ramadan` INTEGER NOT NULL, `result` TEXT NOT NULL, `times` INTEGER NOT NULL, " +
                "`snoozes` INTEGER NOT NULL, `last_date` TEXT NOT NULL, `updated_at` INTEGER NOT NULL, " +
                "`deleted_at` INTEGER, PRIMARY KEY(`id`))",
        )
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `tasbeeh_total` (`id` TEXT NOT NULL, `sessions` INTEGER NOT NULL, " +
                "`taps` INTEGER NOT NULL, `last_tap_at` INTEGER NOT NULL, `updated_at` INTEGER NOT NULL, " +
                "`deleted_at` INTEGER, PRIMARY KEY(`id`))",
        )
    }
}

/**
 * The pre-migration copy of plan 22: before an older file is opened it is copied to "<name>.before-migration",
 * and the copy is deleted by the first launch that finds the migration done. Restoring from it is not automatic.
 */
internal fun keepCopyBeforeMigration(context: Context, name: String) {
    val file = context.getDatabasePath(name)
    if (!file.exists()) return
    // Opening and closing also folds a leftover write-ahead log into the file.
    val version = SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READWRITE).use { it.version }
    val copy = File(file.path + ".before-migration")
    if (version < UserSchema.VERSION) file.copyTo(copy, overwrite = true)
    if (version == UserSchema.VERSION) copy.delete()
}
