package com.rafiq.app

import android.database.sqlite.SQLiteDatabase
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.rafiq.app.core.data.userdata.RoomReminderLog
import com.rafiq.app.core.data.userdata.RoomScheduleStore
import com.rafiq.app.core.data.userdata.RoomTasbeehStore
import com.rafiq.app.core.data.userdata.UserDatabase
import com.rafiq.app.core.domain.schedule.DayOverride
import com.rafiq.app.core.domain.schedule.EVERY_DAY
import com.rafiq.app.core.domain.schedule.Prayer
import com.rafiq.app.core.domain.schedule.PriorityClass
import com.rafiq.app.core.domain.schedule.ReminderEntry
import com.rafiq.app.core.domain.schedule.ReminderOutcome
import com.rafiq.app.core.domain.schedule.Schedule
import com.rafiq.app.core.domain.schedule.TimeRule
import java.io.File
import java.time.DayOfWeek
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** user.db files of versions 1 and 2, as earlier builds created them, opened by the current one. */
@RunWith(AndroidJUnit4::class)
class UserDatabaseMigrationInstrumentedTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val name = "migration-test.db"
    private val copy get() = File(context.getDatabasePath(name).path + ".before-migration")

    private val version1 = listOf(
        "CREATE TABLE `tasbeeh_counter` (`id` TEXT NOT NULL, `dhikr_key` TEXT NOT NULL, `count` INTEGER NOT NULL, " +
            "`target` INTEGER, `updated_at` INTEGER NOT NULL, `deleted_at` INTEGER, PRIMARY KEY(`id`))",
        "CREATE UNIQUE INDEX `index_tasbeeh_counter_dhikr_key` ON `tasbeeh_counter` (`dhikr_key`)",
        "CREATE TABLE `tasbeeh_selection` (`id` TEXT NOT NULL, `dhikr_key` TEXT NOT NULL, " +
            "`updated_at` INTEGER NOT NULL, `deleted_at` INTEGER, PRIMARY KEY(`id`))",
        "CREATE TABLE `tasbeeh_session` (`id` TEXT NOT NULL, `dhikr_key` TEXT NOT NULL, " +
            "`started_at` INTEGER NOT NULL, `last_tap_at` INTEGER NOT NULL, `ended_at` INTEGER, " +
            "`taps` INTEGER NOT NULL, `updated_at` INTEGER NOT NULL, `deleted_at` INTEGER, PRIMARY KEY(`id`))",
        "CREATE TABLE `completion` (`id` TEXT NOT NULL, `dhikr_key` TEXT NOT NULL, `session_id` TEXT NOT NULL, " +
            "`target` INTEGER NOT NULL, `reached_at` INTEGER NOT NULL, `updated_at` INTEGER NOT NULL, " +
            "`deleted_at` INTEGER, PRIMARY KEY(`id`))",
        "INSERT INTO tasbeeh_counter VALUES ('c', 'free', 41, NULL, 1, NULL)",
    )

    private val version2 = listOf(
        "CREATE TABLE `notification_log` (`id` TEXT NOT NULL, `schedule_id` TEXT NOT NULL, " +
            "`priority` TEXT NOT NULL, `planned_date` TEXT NOT NULL, `planned_at` INTEGER NOT NULL, " +
            "`shown_at` INTEGER, `outcome` TEXT, `suppression_reason` TEXT, `snoozes` INTEGER NOT NULL, " +
            "`updated_at` INTEGER NOT NULL, `deleted_at` INTEGER, PRIMARY KEY(`id`))",
        "CREATE UNIQUE INDEX `index_notification_log_schedule_id_planned_at` " +
            "ON `notification_log` (`schedule_id`, `planned_at`)",
        "INSERT INTO notification_log VALUES ('r', 's', 'P3', '2026-12-27', 1, 1, NULL, NULL, 0, 1, NULL)",
    )

    @Before
    fun createVersion1() {
        delete()
        context.getDatabasePath(name).parentFile!!.mkdirs()
        SQLiteDatabase.openOrCreateDatabase(context.getDatabasePath(name), null).use { database ->
            version1.forEach(database::execSQL)
            database.version = 1
        }
    }

    @After
    fun delete() {
        context.deleteDatabase(name)
        copy.delete()
    }

    private fun <T> withDatabase(block: (UserDatabase) -> T): T {
        val database = UserDatabase.open(context, name)
        return try {
            block(database)
        } finally {
            database.close()
        }
    }

    private fun count(database: UserDatabase) = RoomTasbeehStore(database).load("free").counters.getValue("free").count

    @Test
    fun theCountSurvivesAndTheCopyGoesAtTheNextLaunch() {
        assertEquals(41L, withDatabase(::count))
        SQLiteDatabase.openDatabase(copy.path, null, SQLiteDatabase.OPEN_READONLY).use {
            assertEquals(1, it.version)
        }

        assertEquals(41L, withDatabase(::count))
        assertFalse(copy.exists())
    }

    @Test
    fun aVersion2FileKeepsItsLogAndGainsTheScheduleTables() {
        context.deleteDatabase(name)
        SQLiteDatabase.openOrCreateDatabase(context.getDatabasePath(name), null).use { database ->
            (version1 + version2).forEach(database::execSQL)
            database.version = 2
        }

        withDatabase { database ->
            assertEquals(41L, count(database))
            val log = RoomReminderLog(database) { 1L }
            assertEquals(1, log.since(LocalDate.parse("2026-12-27")).size)
            assertEquals(emptyList<Schedule>(), RoomScheduleStore(database) { 1L }.schedules())
        }
    }

    @Test
    fun schedulesAndDayChangesReadBack() {
        val day = LocalDate.parse("2026-12-30")
        val fixed = Schedule(
            "a", "morning", TimeRule.Fixed(LocalTime.parse("07:30")), PriorityClass.P1,
            setOf(DayOfWeek.MONDAY, DayOfWeek.SUNDAY), enabled = true, occasionKey = "morning",
        )
        val anchored = Schedule(
            "b", "after_prayer", TimeRule.AtPrayer(Prayer.FAJR, Duration.ofMinutes(-10)), PriorityClass.P2,
            EVERY_DAY, enabled = false, occasionKey = "after_prayer", catchUpAfterQuiet = true,
        )
        val moved = DayOverride("a", day, LocalDateTime.parse("2026-12-31T00:15"))
        val skipped = DayOverride("b", day, null)
        withDatabase { database ->
            val store = RoomScheduleStore(database) { 1L }
            store.save(fixed)
            store.save(anchored)
            store.save(moved)
            store.save(skipped)

            assertEquals(listOf(fixed, anchored), store.schedules())
            assertEquals(mapOf("a" to Instant.ofEpochMilli(1), "b" to Instant.ofEpochMilli(1)), store.changedAt())
            assertEquals(listOf(moved, skipped), store.overridesSince(day))

            store.removeOverride("b", day)
            store.delete("a")

            assertEquals(listOf(anchored), store.schedules())
            assertEquals(emptyList<DayOverride>(), store.overridesSince(day))
        }
    }

    @Test
    fun theLogReadsBackAndKeepsOneRowAReminder() {
        val at = Instant.parse("2026-12-27T05:00:00Z")
        val shown = ReminderEntry(
            "r", "s", PriorityClass.P3, LocalDate.parse("2026-12-27"), at, at, null, null, snoozes = 0,
        )
        val done = shown.copy(outcome = ReminderOutcome.DONE, snoozes = 1)
        withDatabase { database ->
            val log = RoomReminderLog(database) { 1L }
            log.save(shown)
            log.save(done)

            assertEquals(done, log.find("s", at))
            assertEquals(listOf(done), log.since(LocalDate.parse("2026-12-27")))
            assertEquals(emptyList<ReminderEntry>(), log.since(LocalDate.parse("2026-12-28")))
        }
    }
}
