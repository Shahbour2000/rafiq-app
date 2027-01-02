package com.rafiq.app

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Intent
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.rafiq.app.core.data.userdata.ReminderStores
import com.rafiq.app.core.data.userdata.RoomPrayerTimesStore
import com.rafiq.app.core.data.userdata.RoomReminderLog
import com.rafiq.app.core.data.userdata.RoomReminderSettingsStore
import com.rafiq.app.core.data.userdata.RoomRetention
import com.rafiq.app.core.data.userdata.RoomScheduleStore
import com.rafiq.app.core.data.userdata.UserDatabase
import com.rafiq.app.core.data.userdata.openReminderStores
import com.rafiq.app.core.domain.prayer.AdhanPrayerCalculator
import com.rafiq.app.core.domain.prayer.AsrConvention
import com.rafiq.app.core.domain.prayer.CalculationMethod
import com.rafiq.app.core.domain.prayer.PrayerSettings
import com.rafiq.app.core.domain.prayer.PrayerTimetable
import com.rafiq.app.core.domain.schedule.DropReason
import com.rafiq.app.core.domain.schedule.EVERY_DAY
import com.rafiq.app.core.domain.schedule.EssentialOccasion
import com.rafiq.app.core.domain.schedule.Notification
import com.rafiq.app.core.domain.schedule.Occurrence
import com.rafiq.app.core.domain.schedule.Prayer
import com.rafiq.app.core.domain.schedule.PriorityClass
import com.rafiq.app.core.domain.schedule.QuietChoice
import com.rafiq.app.core.domain.schedule.QuietHours
import com.rafiq.app.core.domain.schedule.ReminderChoice
import com.rafiq.app.core.domain.schedule.ReminderEntry
import com.rafiq.app.core.domain.schedule.ReminderOutcome
import com.rafiq.app.core.domain.schedule.Schedule
import com.rafiq.app.core.domain.schedule.TimeRule
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The scheduler between the domain's rules and Android: what it arms, and what it does with the intents it gets.
 * The database is in memory and the alarm is a fake, except in the last test.
 */
@RunWith(AndroidJUnit4::class)
class ReminderSchedulerTest {

    /** One event for each time the scheduler armed (a time) or cancelled (null). */
    private data class Armed(val at: Long?, val type: Int?, val wake: PendingIntent)

    private class FakeAlarms : Alarms {
        val events = LinkedBlockingQueue<Armed>()
        /** Off unless a test turns it on, so one alarm is armed at a time. */
        @Volatile var exact = false
        val exactEvents = LinkedBlockingQueue<Armed>()

        override fun exactAllowed() = exact

        override fun setExactAndAllowWhileIdle(type: Int, atMillis: Long, wake: PendingIntent) {

            exactEvents.add(Armed(atMillis, type, wake))
        }

        override fun cancelExact(wake: PendingIntent) {
            exactEvents.add(Armed(null, null, wake))
        }

        override fun setAndAllowWhileIdle(type: Int, atMillis: Long, wake: PendingIntent) {
            events.add(Armed(atMillis, type, wake))
        }

        override fun cancel(wake: PendingIntent) {
            events.add(Armed(null, null, wake))
        }
    }

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val database = Room.inMemoryDatabaseBuilder(context, UserDatabase::class.java).build()

    /** When the stores say a row was written; a test moves it back to make a schedule older. */
    private var writtenAt = System.currentTimeMillis()
    private val stores = ReminderStores(
        RoomScheduleStore(database) { writtenAt },
        RoomReminderLog(database) { writtenAt },
        RoomReminderSettingsStore(database) { writtenAt },
        RoomPrayerTimesStore(database) { writtenAt },
        RoomRetention(database) { writtenAt },
    )
    private val alarms = FakeAlarms()
    private val scheduler = ReminderScheduler(
        context, { stores }, alarms, { Instant.now().minus(Duration.ofDays(30)) },
    )

    @After
    fun close() {
        // Whatever is still running finishes before the database goes.
        handle(Intent(ReminderReceiver.WAKE))
        database.close()
    }

    private fun armed(): Armed = checkNotNull(alarms.events.poll(WAIT_SECONDS, TimeUnit.SECONDS)) { "nothing armed" }

    private fun handle(intent: Intent) {
        val done = CountDownLatch(1)
        scheduler.handle(intent) { done.countDown() }
        assertTrue("the intent was not handled", done.await(WAIT_SECONDS, TimeUnit.SECONDS))
    }

    private fun wakeIntent() = PendingIntent.getBroadcast(
        context, 0, Intent(context, ReminderReceiver::class.java).setAction(ReminderReceiver.WAKE),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_NO_CREATE,
    )

    private fun aMinute(offset: Duration): ZonedDateTime =
        ZonedDateTime.now().plus(offset).truncatedTo(ChronoUnit.MINUTES)

    private fun schedule(time: LocalTime, priority: PriorityClass) =
        Schedule("glue", "glue", TimeRule.Fixed(time), priority, EVERY_DAY, true, "glue")

    /** A reminder shown a moment ago, saved with a schedule that was already there. */
    private fun shown(): ReminderEntry {
        writtenAt = System.currentTimeMillis() - Duration.ofHours(1).toMillis()
        val planned = aMinute(Duration.ofMinutes(-2))
        stores.schedules.save(schedule(planned.toLocalTime(), PriorityClass.P1))
        val row = ReminderEntry(
            "glue-row", "glue", PriorityClass.P1, planned.toLocalDate(), planned.toInstant(),
            Instant.ofEpochMilli(System.currentTimeMillis()), null, null, snoozes = 0,
        )
        stores.log.save(row)
        return row
    }

    private fun answer(action: String, row: ReminderEntry) = Intent(action)
        .putExtra(ReminderReceiver.TAG, "glue@tag")
        .putExtra(ReminderReceiver.IDS, arrayOf(row.scheduleId))
        .putExtra(ReminderReceiver.TIMES, longArrayOf(row.plannedAt.toEpochMilli()))

    private fun stored(row: ReminderEntry) = checkNotNull(stores.log.find(row.scheduleId, row.plannedAt))

    @Test
    fun withNothingToRemindOfTheAlarmIsCancelled() {
        scheduler.refresh()

        assertNull(armed().at)
    }

    @Test
    fun aReminderTurnedOnArmsItsTimeAndTurnedOffCancelsIt() {
        val at = aMinute(Duration.ofHours(2))

        scheduler.set(ReminderChoice(EssentialOccasion.MORNING, at.toLocalTime(), true)) {}

        val on = armed()
        assertEquals(at.toInstant().toEpochMilli(), on.at)
        assertEquals(AlarmManager.RTC_WAKEUP, on.type)
        assertEquals(wakeIntent(), on.wake)

        scheduler.set(ReminderChoice(EssentialOccasion.MORNING, at.toLocalTime(), false)) {}

        val off = armed()
        assertNull(off.at)
        assertEquals(wakeIntent(), off.wake)
    }
    @Test
    fun whereExactAlarmsAreAllowedOneIsArmedBesideTheInexactOne() {
        alarms.exact = true
        val at = aMinute(Duration.ofHours(2))

        scheduler.set(ReminderChoice(EssentialOccasion.MORNING, at.toLocalTime(), true)) {}

        val inexact = armed()
        val exact = checkNotNull(alarms.exactEvents.poll(WAIT_SECONDS, TimeUnit.SECONDS)) { "no exact alarm" }
        assertEquals(at.toInstant().toEpochMilli(), exact.at)
        assertEquals(inexact.at, exact.at)
        // Two alarms, not one that replaces the other.
        assertNotEquals(inexact.wake, exact.wake)
    }

    @Test
    fun withoutThePermissionOnlyTheInexactAlarmIsArmed() {
        val at = aMinute(Duration.ofHours(2))

        scheduler.set(ReminderChoice(EssentialOccasion.MORNING, at.toLocalTime(), true)) {}

        assertEquals(at.toInstant().toEpochMilli(), armed().at)

        assertNull(alarms.exactEvents.poll())
    }

    @Test
    fun savingAPlaceArmsTheReminderAnchoredToItAndRemovingItCancels() {
        writtenAt = System.currentTimeMillis()
        stores.schedules.save(
            Schedule(
                "glue", "glue", TimeRule.AtPrayer(Prayer.FAJR, Duration.ZERO), PriorityClass.P1, EVERY_DAY, true,
                "glue",
            ),
        )
        val now = Instant.now()
        val place = PrayerSettings(30.0444, 31.2357, CalculationMethod.EGYPTIAN, AsrConvention.STANDARD)
        val times = PrayerTimetable(place, ZoneId.systemDefault(), AdhanPrayerCalculator())
        val next = (-1L..2L).mapNotNull { times.timeOf(LocalDate.now().plusDays(it), Prayer.FAJR) }
            .first { it > now }

        scheduler.savePrayers("30.0444", "31.2357", CalculationMethod.EGYPTIAN, AsrConvention.STANDARD) { _, _ -> }

        assertEquals(next.toEpochMilli(), armed().at)

        scheduler.forgetPlace {}

        assertNull(armed().at)
    }

    /** What the old hours silenced is logged before they go, and does not show late. */
    @Test
    fun changingTheQuietHoursWakesUnderTheOldOnesFirst() {
        writtenAt = System.currentTimeMillis() - Duration.ofHours(1).toMillis()
        val planned = aMinute(Duration.ofMinutes(-10))
        stores.schedules.save(schedule(planned.toLocalTime(), PriorityClass.P1))
        val quiet = QuietHours(LocalTime.now().minusHours(1), LocalTime.now().plusHours(1))
        stores.settings.saveQuietHours(quiet)

        scheduler.setQuiet(QuietChoice(quiet.start, quiet.end, false)) {}
        armed()
        armed()

        val row = checkNotNull(stores.log.find("glue", planned.toInstant()))
        assertEquals(DropReason.QUIET_HOURS, row.suppressed)
        assertNull(row.shownAt)
    }

    @Test
    fun doneDismissedAndOpenedAreRecordedAgainstTheReminder() {
        val row = shown()

        handle(answer(ReminderReceiver.OPENED, row))
        assertEquals(ReminderOutcome.OPENED, stored(row).outcome)

        handle(answer(ReminderReceiver.DISMISSED, row))
        assertEquals(ReminderOutcome.DISMISSED, stored(row).outcome)

        handle(answer(ReminderReceiver.DONE, row))
        assertEquals(ReminderOutcome.DONE, stored(row).outcome)
    }

    @Test
    fun aSnoozeArmsTheTimeItComesBack() {
        val row = shown()
        val before = Instant.now()

        handle(answer(ReminderReceiver.SNOOZE, row).putExtra(ReminderReceiver.MINUTES, 10))

        val until = checkNotNull(stored(row).snoozedUntil)
        assertTrue(until >= before.plus(Duration.ofMinutes(10)).truncatedTo(ChronoUnit.MILLIS))
        assertTrue(until <= Instant.now().plus(Duration.ofMinutes(10)))
        assertEquals(until.toEpochMilli(), armed().at)
    }

    /** A restart, a changed clock or time zone and an update arrive like this. */
    @Test
    fun anIntentThatAnswersNothingStillArms() {
        val at = aMinute(Duration.ofHours(2))
        writtenAt = System.currentTimeMillis()
        stores.schedules.save(schedule(at.toLocalTime(), PriorityClass.P1))

        handle(Intent(Intent.ACTION_BOOT_COMPLETED))

        assertEquals(at.toInstant().toEpochMilli(), armed().at)
    }

    /**
     * From the button of a built notification, through the receiver, to the log: the app's own scheduler and
     * database, so the names the two sides use are the same ones.
     */
    @Test
    fun theDoneButtonOfANotificationReachesTheLog() {
        val appLog = openReminderStores(context).log
        val id = "glue-${UUID.randomUUID()}"
        val planned = Instant.ofEpochMilli(System.currentTimeMillis())
        val today = LocalDate.now()
        appLog.save(
            ReminderEntry(id, id, PriorityClass.P3, today, planned, planned, null, null, snoozes = 0),
        )
        val item = Occurrence(
            Schedule(id, id, TimeRule.Fixed(LocalTime.NOON), PriorityClass.P3, EVERY_DAY, true, id), today, planned,
        )

        ReminderNotifications(context).build(Notification(planned, listOf(item))).actions[0].actionIntent.send()

        awaitThat("done in the log") { appLog.find(id, planned)?.outcome == ReminderOutcome.DONE }
        assertNotNull(appLog.find(id, planned))
    }

    private companion object {
        const val WAIT_SECONDS = 10L
    }
}
