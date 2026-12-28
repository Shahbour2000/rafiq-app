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
