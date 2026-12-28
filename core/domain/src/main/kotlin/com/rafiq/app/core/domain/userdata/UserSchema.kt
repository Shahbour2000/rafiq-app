package com.rafiq.app.core.domain.userdata

/** Retention classes of plan 13.2. */
enum class RetentionClass {
    /** Routine detail: 90 days, then folded. */
    A1,

    /** Long-term learned summaries. */
    A2,

    /** The user's own state, settings and consent: kept until he changes or deletes it. */
    B,

    /** Working data. */
    W,
}

data class UserTable(val name: String, val retention: RetentionClass, val createSql: String)

/**
 * The single registry of user.db tables (plan 13.2). A table cannot be declared without a class, and the store
 * creates exactly these tables. A later retention job may act only on A1 and W entries.
 */
object UserSchema {
    const val VERSION = 2

    val counter = UserTable(
        "tasbeeh_counter",
        RetentionClass.B,
        """
        CREATE TABLE tasbeeh_counter (
            id TEXT NOT NULL PRIMARY KEY,
            dhikr_key TEXT NOT NULL UNIQUE,
            count INTEGER NOT NULL,
            target INTEGER,
            updated_at INTEGER NOT NULL,
            deleted_at INTEGER
        )
        """.trimIndent(),
    )

    val selection = UserTable(
        "tasbeeh_selection",
        RetentionClass.B,
        """
        CREATE TABLE tasbeeh_selection (
            id TEXT NOT NULL PRIMARY KEY,
            dhikr_key TEXT NOT NULL,
            updated_at INTEGER NOT NULL,
            deleted_at INTEGER
        )
        """.trimIndent(),
    )

    val session = UserTable(
        "tasbeeh_session",
        RetentionClass.A1,
        """
        CREATE TABLE tasbeeh_session (
            id TEXT NOT NULL PRIMARY KEY,
            dhikr_key TEXT NOT NULL,
            started_at INTEGER NOT NULL,
            last_tap_at INTEGER NOT NULL,
            ended_at INTEGER,
            taps INTEGER NOT NULL,
            updated_at INTEGER NOT NULL,
            deleted_at INTEGER
        )
        """.trimIndent(),
    )

    val completion = UserTable(
        "completion",
        RetentionClass.A1,
        """
        CREATE TABLE completion (
            id TEXT NOT NULL PRIMARY KEY,
            dhikr_key TEXT NOT NULL,
            session_id TEXT NOT NULL,
            target INTEGER NOT NULL,
            reached_at INTEGER NOT NULL,
            updated_at INTEGER NOT NULL,
            deleted_at INTEGER
        )
        """.trimIndent(),
    )

    val notificationLog = UserTable(
        "notification_log",
        RetentionClass.A1,
        """
        CREATE TABLE notification_log (
            id TEXT NOT NULL PRIMARY KEY,
            schedule_id TEXT NOT NULL,
            priority TEXT NOT NULL,
            planned_date TEXT NOT NULL,
            planned_at INTEGER NOT NULL,
            shown_at INTEGER,
            outcome TEXT,
            suppression_reason TEXT,
            snoozes INTEGER NOT NULL,
            updated_at INTEGER NOT NULL,
            deleted_at INTEGER,
            UNIQUE (schedule_id, planned_at)
        )
        """.trimIndent(),
    )

    val tables = listOf(counter, selection, session, completion, notificationLog)
}
