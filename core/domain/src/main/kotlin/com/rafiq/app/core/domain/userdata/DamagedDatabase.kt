package com.rafiq.app.core.domain.userdata

import java.io.File

/** The database file itself comes last: once its copy exists, the logs beside it are complete. */
private val PARTS = listOf("-wal", "-journal", "")

/**
 * Copies a damaged [database], with the logs SQLite keeps beside it, before anything else may touch it. Nothing is
 * moved or deleted from the original. The first copy, "<name>.damaged", is never written over; any later damage
 * goes to "<name>.damaged-latest", so the copies stay at two.
 */
fun keepDamagedCopy(database: File) {
    if (!database.exists()) return
    val first = database.path + ".damaged"
    val target = if (File(first).exists()) "$first-latest" else first
    PARTS.forEach { part ->
        val source = File(database.path + part)
        val copy = File(target + part)
        if (source.exists()) source.copyTo(copy, overwrite = true) else copy.delete()
    }
}
