package com.rafiq.app

import android.database.sqlite.SQLiteDatabase
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.rafiq.app.core.data.userdata.RoomReminderLog
import com.rafiq.app.core.data.userdata.RoomTasbeehStore
import com.rafiq.app.core.data.userdata.UserDatabase
import com.rafiq.app.core.domain.schedule.PriorityClass
import com.rafiq.app.core.domain.schedule.ReminderEntry
import com.rafiq.app.core.domain.schedule.ReminderOutcome
import java.io.File
import java.time.Instant
import java.time.LocalDate
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** A version 1 user.db, as the app of 2026-12 created it, opened by the current one. */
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
