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
import com.rafiq.app.core.domain.schedule.Notification as Reminder

private const val CHANNEL = "reminders"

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
        val open = PendingIntent.getActivity(
            context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE,
        )
        val done = Notification.Action.Builder(
            null, text.getString(R.string.reminder_done), answer(ReminderReceiver.DONE, tag, ids, times),
        ).build()
        val builder = Notification.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_counter)
            .setContentTitle(text.getString(R.string.reminder_title))
            .setCategory(Notification.CATEGORY_REMINDER)
            .setContentIntent(open)

            .setDeleteIntent(answer(ReminderReceiver.DISMISSED, tag, ids, times))
            .addAction(done)
        if (notification.items.any { it.heldForQuiet }) {
            builder.setContentText(text.getString(R.string.reminder_moved_for_quiet))
        }
        manager.notify(tag, 0, builder.build())
        return true
    }

    fun cancel(tag: String) = manager.cancel(tag, 0)

    private fun answer(action: String, tag: String, ids: Array<String>, times: LongArray): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java)
            .setAction(action)
            // The data tells one notification's intents from another's.
            .setData(Uri.fromParts("reminder", tag, null))
            .putExtra(ReminderReceiver.TAG, tag)
            .putExtra(ReminderReceiver.IDS, ids)
            .putExtra(ReminderReceiver.TIMES, times)
        return PendingIntent.getBroadcast(
            context, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }
}
