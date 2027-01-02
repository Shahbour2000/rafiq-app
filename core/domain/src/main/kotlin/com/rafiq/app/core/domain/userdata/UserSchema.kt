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
    const val VERSION = 7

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
            snoozed_until INTEGER,
            UNIQUE (schedule_id, planned_at)
        )
        """.trimIndent(),
    )

    val schedule = UserTable(
        "schedule",
        RetentionClass.B,
        """
        CREATE TABLE schedule (
            id TEXT NOT NULL PRIMARY KEY,
            collection_key TEXT NOT NULL,
            occasion_key TEXT NOT NULL,
            fixed_minute INTEGER,
            prayer TEXT,
            offset_seconds INTEGER,
            priority TEXT NOT NULL,
            days INTEGER NOT NULL,
            enabled INTEGER NOT NULL,
            catch_up INTEGER NOT NULL,
            updated_at INTEGER NOT NULL,
            deleted_at INTEGER
        )
        """.trimIndent(),
    )

    /** One day's skip or move by hand: a temporary exception, so routine detail (plan 13.1). */
    val scheduleOverride = UserTable(
        "schedule_override",
        RetentionClass.A1,
        """
        CREATE TABLE schedule_override (
            id TEXT NOT NULL PRIMARY KEY,
            schedule_id TEXT NOT NULL,
            date TEXT NOT NULL,
            moved_to TEXT,
            updated_at INTEGER NOT NULL,
            deleted_at INTEGER,
            UNIQUE (schedule_id, date)
        )
        """.trimIndent(),
    )

    /** One row. The place and how its prayer times are computed; it never leaves the phone. */
    val prayerSettings = UserTable(
        "prayer_settings",
        RetentionClass.B,
        """
        CREATE TABLE prayer_settings (
            id TEXT NOT NULL PRIMARY KEY,
            latitude REAL NOT NULL,
            longitude REAL NOT NULL,
            method TEXT NOT NULL,
            asr TEXT NOT NULL,
            high_latitude TEXT,
            adjustments TEXT NOT NULL,
            updated_at INTEGER NOT NULL,
            deleted_at INTEGER
        )
        """.trimIndent(),
    )

    /** One row. */
    val quietHours = UserTable(
        "quiet_hours",
        RetentionClass.B,
        """
        CREATE TABLE quiet_hours (
            id TEXT NOT NULL PRIMARY KEY,
            start_minute INTEGER NOT NULL,
            end_minute INTEGER NOT NULL,
            updated_at INTEGER NOT NULL,
            deleted_at INTEGER
        )

        """.trimIndent(),
    )

    /** One row: the level of the cadence rule (0013), never shown to the user. */
    val cadence = UserTable(
        "cadence",
        RetentionClass.B,
        """
        CREATE TABLE cadence (
            id TEXT NOT NULL PRIMARY KEY,
            level INTEGER NOT NULL,
            since TEXT NOT NULL,
            eased INTEGER NOT NULL,
            updated_at INTEGER NOT NULL,
            deleted_at INTEGER
        )
        """.trimIndent(),
    )

    /**
     * The prayer times computed ahead, one row a day (plan 18). `basis` names what they came from, the place
     * included, so the rows are deleted outright, never only marked.
     */
    val prayerTimes = UserTable(
        "prayer_times",
        RetentionClass.W,
        """
        CREATE TABLE prayer_times (
            id TEXT NOT NULL PRIMARY KEY,
            basis TEXT NOT NULL,
            fajr INTEGER,
            dhuhr INTEGER,
            asr INTEGER,
            maghrib INTEGER,
            isha INTEGER,
            updated_at INTEGER NOT NULL,
            deleted_at INTEGER
        )
        """.trimIndent(),
    )

    /** Reminders older than 90 days, counted without their dates (plan 13.3). */
    val reminderHistory = UserTable(
        "reminder_history",
        RetentionClass.A2,
        """
        CREATE TABLE reminder_history (
            id TEXT NOT NULL PRIMARY KEY,
            schedule_id TEXT NOT NULL,
            priority TEXT NOT NULL,
            weekday INTEGER NOT NULL,
            half_hour INTEGER NOT NULL,
            ramadan INTEGER NOT NULL,
            result TEXT NOT NULL,
            times INTEGER NOT NULL,
            snoozes INTEGER NOT NULL,
            last_date TEXT NOT NULL,
            updated_at INTEGER NOT NULL,
            deleted_at INTEGER
        )
        """.trimIndent(),
    )

    /** One row a dhikr: its sessions older than 90 days, added up (plan 13.2). */
    val tasbeehTotal = UserTable(
        "tasbeeh_total",
        RetentionClass.A2,
        """
        CREATE TABLE tasbeeh_total (
            id TEXT NOT NULL PRIMARY KEY,
            sessions INTEGER NOT NULL,
            taps INTEGER NOT NULL,
            last_tap_at INTEGER NOT NULL,
            updated_at INTEGER NOT NULL,
            deleted_at INTEGER
        )
        """.trimIndent(),
    )

    val tables = listOf(
        counter, selection, session, completion, notificationLog, schedule, scheduleOverride,
        prayerSettings, quietHours, cadence, prayerTimes, reminderHistory, tasbeehTotal,
    )
}
