package com.rafiq.app

import android.app.NotificationManager
import android.content.ComponentName
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.rafiq.app.core.domain.schedule.EVERY_DAY
import com.rafiq.app.core.domain.schedule.Notification
import com.rafiq.app.core.domain.schedule.Occurrence

import com.rafiq.app.core.domain.schedule.PriorityClass
import com.rafiq.app.core.domain.schedule.Schedule
import com.rafiq.app.core.domain.schedule.TimeRule
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ReminderNotificationTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun theReceiverIsNotExported() {
        val receiver = ComponentName(context, ReminderReceiver::class.java)
        assertFalse(context.packageManager.getReceiverInfo(receiver, 0).exported)
    }

    @Test
    fun theFirstOccasionIsTheTitleAndTheOthersAreListed() {
        val (title, others) = reminderText(context, listOf("evening", "before_sleep"))
        assertEquals(context.getString(R.string.reminders_evening), title)
        assertEquals(context.getString(R.string.reminders_sleep), others)
        assertEquals(context.getString(R.string.reminder_title) to "", reminderText(context, listOf("own")))
    }

    @Test
    fun aReminderShowsTheTimeItWasDueNotTheTimeItArrives() {
        val due = Instant.ofEpochMilli(1_000_000)
        val schedule = Schedule("test", "test", TimeRule.Fixed(LocalTime.NOON), PriorityClass.P3, EVERY_DAY,
            true, "test")
        val item = Occurrence(schedule, LocalDate.parse("2027-01-01"), due)

        val built = ReminderNotifications(context).build(Notification(Instant.now(), listOf(item)))

        assertEquals(due.toEpochMilli(), built.`when`)
        assertTrue(built.extras.getBoolean(android.app.Notification.EXTRA_SHOW_WHEN))
    }

    /** Android 13 and later refuse until the permission is given, and the log must hear of it. */
    @Test
    fun postingSaysWhetherTheSystemTookIt() {
        val allowed = context.getSystemService(NotificationManager::class.java).areNotificationsEnabled()
        val schedule = Schedule("test", "test", TimeRule.Fixed(LocalTime.NOON), PriorityClass.P3, EVERY_DAY,
            true, "test")
        val item = Occurrence(schedule, LocalDate.parse("2027-01-01"), Instant.EPOCH)
        val notifications = ReminderNotifications(context)
        try {
            assertEquals(allowed, notifications.post(Notification(Instant.EPOCH, listOf(item))))

        } finally {
            notifications.cancel("test@0")
        }
    }
}
