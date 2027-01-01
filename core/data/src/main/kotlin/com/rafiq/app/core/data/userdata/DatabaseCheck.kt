package com.rafiq.app.core.data.userdata

import android.database.DatabaseErrorHandler
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteDatabaseCorruptException
import java.io.File

/**
 * Whether SQLite can read the file and finds it consistent; a file that is not there yet is sound. Android's own
 * answer to a corrupt file is to delete it. The handler here does nothing, so that a copy can be taken first.
 */
internal fun isSound(file: File): Boolean {
    if (!file.exists()) return true
    val keep = DatabaseErrorHandler { }
    return try {
        SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READWRITE, keep).use { database ->
            database.rawQuery("PRAGMA quick_check", null).use { it.moveToFirst() && it.getString(0) == "ok" }
        }
    } catch (e: SQLiteDatabaseCorruptException) {
        false
    }
}
