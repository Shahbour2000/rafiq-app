package com.rafiq.app

import android.database.sqlite.SQLiteDatabase
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.rafiq.app.core.data.userdata.RoomPrayerTimesStore
import com.rafiq.app.core.data.userdata.RoomReminderLog
import com.rafiq.app.core.data.userdata.RoomReminderSettingsStore
import com.rafiq.app.core.data.userdata.RoomRetention
import com.rafiq.app.core.data.userdata.RoomScheduleStore
import com.rafiq.app.core.data.userdata.RoomTasbeehStore
import com.rafiq.app.core.data.userdata.UserDatabase
import com.rafiq.app.core.domain.prayer.AsrConvention
import com.rafiq.app.core.domain.prayer.CalculationMethod
import com.rafiq.app.core.domain.prayer.HighLatitudeRule
import com.rafiq.app.core.domain.prayer.PrayerDay
import com.rafiq.app.core.domain.prayer.PrayerSettings
import com.rafiq.app.core.domain.schedule.Cadence
import com.rafiq.app.core.domain.schedule.DayOverride
import com.rafiq.app.core.domain.schedule.EVERY_DAY
import com.rafiq.app.core.domain.schedule.Prayer
import com.rafiq.app.core.domain.schedule.PriorityClass
import com.rafiq.app.core.domain.schedule.QuietHours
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
import java.time.ZoneOffset
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** user.db files of versions 1 to 6, as earlier builds created them, opened by the current one. */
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

    private val version3 = listOf(
        "CREATE TABLE `schedule` (`id` TEXT NOT NULL, `collection_key` TEXT NOT NULL, " +
            "`occasion_key` TEXT NOT NULL, `fixed_minute` INTEGER, `prayer` TEXT, `offset_seconds` INTEGER, " +
            "`priority` TEXT NOT NULL, `days` INTEGER NOT NULL, `enabled` INTEGER NOT NULL, " +
            "`catch_up` INTEGER NOT NULL, `updated_at` INTEGER NOT NULL, `deleted_at` INTEGER, PRIMARY KEY(`id`))",
        "CREATE TABLE `schedule_override` (`id` TEXT NOT NULL, `schedule_id` TEXT NOT NULL, " +
            "`date` TEXT NOT NULL, `moved_to` TEXT, `updated_at` INTEGER NOT NULL, `deleted_at` INTEGER, " +
            "PRIMARY KEY(`id`))",
        "CREATE UNIQUE INDEX `index_schedule_override_schedule_id_date` " +
            "ON `schedule_override` (`schedule_id`, `date`)",
        "INSERT INTO schedule VALUES ('a', 'morning', 'morning', 450, NULL, NULL, 'P1', 127, 1, 0, 1, NULL)",
    )

    private val version4 = listOf(
        "CREATE TABLE `prayer_settings` (`id` TEXT NOT NULL, `latitude` REAL NOT NULL, `longitude` REAL NOT NULL, " +
            "`method` TEXT NOT NULL, `asr` TEXT NOT NULL, `high_latitude` TEXT, `adjustments` TEXT NOT NULL, " +
            "`updated_at` INTEGER NOT NULL, `deleted_at` INTEGER, PRIMARY KEY(`id`))",
        "CREATE TABLE `quiet_hours` (`id` TEXT NOT NULL, `start_minute` INTEGER NOT NULL, " +
            "`end_minute` INTEGER NOT NULL, `updated_at` INTEGER NOT NULL, `deleted_at` INTEGER, PRIMARY KEY(`id`))",
        "CREATE TABLE `cadence` (`id` TEXT NOT NULL, `level` INTEGER NOT NULL, `since` TEXT NOT NULL, " +
            "`eased` INTEGER NOT NULL, `updated_at` INTEGER NOT NULL, `deleted_at` INTEGER, PRIMARY KEY(`id`))",
        "INSERT INTO quiet_hours VALUES ('q', 1380, 360, 1, NULL)",
    )

    private val version5 = listOf("ALTER TABLE `notification_log` ADD COLUMN `snoozed_until` INTEGER")

    private val version6 = listOf(
        "CREATE TABLE `prayer_times` (`id` TEXT NOT NULL, `basis` TEXT NOT NULL, `fajr` INTEGER, " +
            "`dhuhr` INTEGER, `asr` INTEGER, `maghrib` INTEGER, `isha` INTEGER, `updated_at` INTEGER NOT NULL, " +
            "`deleted_at` INTEGER, PRIMARY KEY(`id`))",
        // One ended session, and one still open.
        "INSERT INTO tasbeeh_session VALUES ('e', 'free', 1, 2, 2, 33, 2, NULL)",
        "INSERT INTO tasbeeh_session VALUES ('o', 'free', 3, 4, NULL, 5, 4, NULL)",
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
    fun aVersion3FileKeepsItsDataAndGainsTheSettingsTables() {
        context.deleteDatabase(name)
        SQLiteDatabase.openOrCreateDatabase(context.getDatabasePath(name), null).use { database ->
            (version1 + version2 + version3).forEach(database::execSQL)
            database.version = 3
        }

        withDatabase { database ->
            assertEquals(41L, count(database))
            assertEquals(1, RoomReminderLog(database) { 1L }.since(LocalDate.parse("2026-12-27")).size)
            assertEquals(listOf("a"), RoomScheduleStore(database) { 1L }.schedules().map { it.id })
            val settings = RoomReminderSettingsStore(database) { 1L }
            assertNull(settings.prayerSettings())
            assertNull(settings.quietHours())
            assertNull(settings.cadence())
        }
        SQLiteDatabase.openDatabase(copy.path, null, SQLiteDatabase.OPEN_READONLY).use {
            assertEquals(3, it.version)
        }
    }

    @Test
    fun aVersion4FileKeepsItsLogAndCanHoldASnooze() {
        context.deleteDatabase(name)
        SQLiteDatabase.openOrCreateDatabase(context.getDatabasePath(name), null).use { database ->
            (version1 + version2 + version3 + version4).forEach(database::execSQL)
            database.version = 4
        }

        withDatabase { database ->
            assertEquals(41L, count(database))
            assertEquals(
                QuietHours(LocalTime.parse("23:00"), LocalTime.parse("06:00")),
                RoomReminderSettingsStore(database) { 1L }.quietHours(),
            )
            val log = RoomReminderLog(database) { 1L }
            val row = log.since(LocalDate.parse("2026-12-27")).single()
            assertNull(row.snoozedUntil)
            val snoozed = row.copy(snoozes = 1, snoozedUntil = Instant.ofEpochMilli(600_000))
            log.save(snoozed)
            assertEquals(listOf(snoozed), log.since(LocalDate.parse("2026-12-27")))
        }
        SQLiteDatabase.openDatabase(copy.path, null, SQLiteDatabase.OPEN_READONLY).use {
            assertEquals(4, it.version)
        }
    }

    @Test
    fun aVersion5FileKeepsItsPlaceAndCanKeepTheDaysAhead() {
        context.deleteDatabase(name)
        SQLiteDatabase.openOrCreateDatabase(context.getDatabasePath(name), null).use { database ->
            (version1 + version2 + version3 + version4 + version5).forEach(database::execSQL)
            database.execSQL(
                "INSERT INTO prayer_settings VALUES ('current', 30.0, 31.0, 'EGYPTIAN', 'STANDARD', NULL, '', 1, NULL)",
            )
            database.version = 5
        }
        val day = PrayerDay(
            LocalDate.parse("2027-01-02"),
            mapOf(Prayer.FAJR to Instant.ofEpochMilli(1_000), Prayer.ISHA to Instant.ofEpochMilli(5_000)),
        )
        val next = PrayerDay(day.date.plusDays(1), emptyMap())

        withDatabase { database ->
            assertEquals(41L, count(database))
            assertEquals(
                PrayerSettings(30.0, 31.0, CalculationMethod.EGYPTIAN, AsrConvention.STANDARD),
                RoomReminderSettingsStore(database) { 1L }.prayerSettings(),
            )
            val kept = RoomPrayerTimesStore(database) { 1L }
            assertEquals(emptyList<PrayerDay>(), kept.days("a"))

            kept.replace("a", listOf(day, next))
            assertEquals(listOf(day, next), kept.days("a"))
            assertEquals(emptyList<PrayerDay>(), kept.days("b"))

            kept.replace("b", listOf(next))
            assertEquals(emptyList<PrayerDay>(), kept.days("a"))
            kept.clear()
            assertEquals(emptyList<PrayerDay>(), kept.days("b"))
        }
        SQLiteDatabase.openDatabase(copy.path, null, SQLiteDatabase.OPEN_READONLY).use {
            assertEquals(5, it.version)
        }
    }

    @Test
    fun aVersion6FileFoldsWhatIsOldOnceAndKeepsTheRest() {
        context.deleteDatabase(name)
        SQLiteDatabase.openOrCreateDatabase(context.getDatabasePath(name), null).use { database ->
            (version1 + version2 + version3 + version4 + version5 + version6).forEach(database::execSQL)
            database.version = 6
        }
        val now = Instant.parse("2027-06-01T00:00:00Z")

        withDatabase { database ->
            val retention = RoomRetention(database) { 1L }
            retention.prune(now, ZoneOffset.UTC)
            // A second run finds nothing and counts nothing twice.
            retention.prune(now, ZoneOffset.UTC)

            assertEquals(
                emptyList<ReminderEntry>(),
                RoomReminderLog(database) { 1L }.since(LocalDate.parse("2026-01-01")),
            )
            assertEquals(listOf(1L), database.retentionDao().history().map { it.times })
            assertEquals(listOf(33L), database.retentionDao().totals().map { it.taps })
            assertEquals("o", database.tasbeehDao().openSession("free")?.id)
            assertEquals(41L, count(database))
            assertEquals(listOf("a"), RoomScheduleStore(database) { 1L }.schedules().map { it.id })
        }
        SQLiteDatabase.openDatabase(copy.path, null, SQLiteDatabase.OPEN_READONLY).use {
            assertEquals(6, it.version)
        }
    }

    @Test
    fun theSettingsReadBackAndCanBeCleared() {
        val place = PrayerSettings(
            30.0444, 31.2357, CalculationMethod.EGYPTIAN, AsrConvention.STANDARD, HighLatitudeRule.TWILIGHT_ANGLE,
            mapOf(Prayer.FAJR to Duration.ofMinutes(2), Prayer.ISHA to Duration.ofMinutes(-1)),
        )
        val quiet = QuietHours(LocalTime.parse("23:00"), LocalTime.parse("06:30"))
        val cadence = Cadence(1, LocalDate.parse("2026-12-31"), eased = true)
        withDatabase { database ->
            val settings = RoomReminderSettingsStore(database) { 1L }

            settings.savePrayerSettings(place)
            settings.saveQuietHours(quiet)
            settings.saveCadence(cadence)

            assertEquals(place, settings.prayerSettings())
            assertEquals(quiet, settings.quietHours())
            assertEquals(cadence, settings.cadence())

            settings.savePrayerSettings(null)
            settings.saveQuietHours(null)

            assertNull(settings.prayerSettings())
            assertNull(settings.quietHours())
            assertEquals(quiet, settings.lastQuietHours())

            val plain = place.copy(highLatitude = null, adjustments = emptyMap())
            settings.savePrayerSettings(plain)
            assertEquals(plain, settings.prayerSettings())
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
