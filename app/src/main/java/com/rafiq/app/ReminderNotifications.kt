package com.rafiq.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.ContextCompat

import com.rafiq.app.core.domain.schedule.ReminderNotifier
import com.rafiq.app.core.domain.schedule.SNOOZE_CHOICES
import com.rafiq.app.core.domain.schedule.Notification as Reminder

private const val CHANNEL = "reminders"

/** One label for each of [SNOOZE_CHOICES], in their order. */
private val SNOOZE_LABELS =
    listOf(R.string.reminder_snooze_ten, R.string.reminder_snooze_thirty, R.string.reminder_snooze_hour)

/** Shows a reminder in the status bar, quietly: the channel has no sound unless the user gives it one (0039). */
internal class ReminderNotifications(private val context: Context) : ReminderNotifier {
    private val manager = context.getSystemService(NotificationManager::class.java)

    override fun post(notification: Reminder): Boolean {
        if (!manager.areNotificationsEnabled()) return false
        val text = ContextCompat.getContextForLanguage(context)
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL, text.getString(R.string.reminder_channel), NotificationManager.IMPORTANCE_LOW),
        )
        if (manager.getNotificationChannel(CHANNEL)?.importance == NotificationManager.IMPORTANCE_NONE) return false

        // What was shown together is answered together.
        val ids = notification.items.map { it.schedule.id }.toTypedArray()
        val times = notification.items.map { it.at.toEpochMilli() }.toLongArray()
        val tag = "${ids.first()}@${times.first()}"
        val builder = reminder(tag, ids, times).addAction(
            action(R.string.reminder_done, answer(ReminderReceiver.DONE, tag, ids, times)),
        )
        if (notification.canSnooze) {
            builder.addAction(action(R.string.reminder_later, answer(ReminderReceiver.LATER, tag, ids, times)))
        }
        if (notification.items.any { it.heldForQuiet }) {
            builder.setContentText(text.getString(R.string.reminder_moved_for_quiet))
        }
        manager.notify(tag, 0, builder.build())
        return true
    }

    /** "Later" was tapped: the same notification, silently, with the times to choose from. */
    fun offerSnooze(tag: String, ids: Array<String>, times: LongArray) {
        val builder = reminder(tag, ids, times).setOnlyAlertOnce(true)
        SNOOZE_CHOICES.zip(SNOOZE_LABELS).forEach { (choice, label) ->
            val minutes = choice.toMinutes().toInt()
            val snooze = answer(ReminderReceiver.SNOOZE, tag, ids, times, minutes)
            builder.addAction(action(label, snooze, minutes))
        }
        manager.notify(tag, 0, builder.build())
    }

    private fun reminder(tag: String, ids: Array<String>, times: LongArray): Notification.Builder {
        val open = PendingIntent.getActivity(
            context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE,
        )
        return Notification.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_counter)
            .setContentTitle(ContextCompat.getContextForLanguage(context).getString(R.string.reminder_title))
            .setCategory(Notification.CATEGORY_REMINDER)
            .setContentIntent(open)
            .setDeleteIntent(answer(ReminderReceiver.DISMISSED, tag, ids, times))
    }

    private fun action(label: Int, intent: PendingIntent, number: Int = 0): Notification.Action =
        Notification.Action.Builder(
            null, ContextCompat.getContextForLanguage(context).getString(label, number), intent,
        ).build()

    fun cancel(tag: String) = manager.cancel(tag, 0)

    private fun answer(
        action: String,
        tag: String,
        ids: Array<String>,
        times: LongArray,
        minutes: Int = 0,
    ): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java)
            .setAction(action)
            // The data tells one notification's intents from another's.
            .setData(Uri.fromParts("reminder", tag, minutes.toString()))
            .putExtra(ReminderReceiver.TAG, tag)
            .putExtra(ReminderReceiver.IDS, ids)
            .putExtra(ReminderReceiver.TIMES, times)
            .putExtra(ReminderReceiver.MINUTES, minutes)
        return PendingIntent.getBroadcast(
            context, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }
}
