package com.rafiq.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.ContextCompat

import com.rafiq.app.core.domain.localizeDigits
import com.rafiq.app.core.domain.schedule.EssentialOccasion
import com.rafiq.app.core.domain.schedule.ReminderNotifier
import com.rafiq.app.core.domain.schedule.SNOOZE_CHOICES
import com.rafiq.app.core.domain.schedule.occasions
import com.rafiq.app.core.domain.schedule.Notification as Reminder

private const val CHANNEL = "reminders"

/** One label for each of [SNOOZE_CHOICES], in their order. */
private val SNOOZE_LABELS =
    listOf(R.string.reminder_snooze_ten, R.string.reminder_snooze_thirty, R.string.reminder_snooze_hour)

/**
 * The title and the list under it: the first occasion names the notification and the others follow, one a line
 * (plan 19). One without a name of its own gives the general title, or is left out of the list.
 */
internal fun reminderText(text: Context, occasions: List<String>): Pair<String, String> {
    val names = occasions.map { key ->
        EssentialOccasion.values().find { it.key == key }?.let { text.getString(occasionName(it)) }
    }
    return (names.firstOrNull() ?: text.getString(R.string.reminder_title)) to
        names.drop(1).filterNotNull().joinToString("\n")
}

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

        val (ids, times) = answered(notification)
        manager.notify(tagOf(ids, times), 0, build(notification))
        return true
    }

    /** What [post] hands to the system. */
    internal fun build(notification: Reminder): Notification {
        val text = ContextCompat.getContextForLanguage(context)
        val (ids, times) = answered(notification)
        val tag = tagOf(ids, times)
        val occasions = notification.occasions().toTypedArray()
        val moved = if (notification.items.any { it.heldForQuiet }) {
            text.getString(R.string.reminder_moved_for_quiet)
        } else {
            null
        }
        val builder = reminder(tag, ids, times, occasions, moved).addAction(
            action(R.string.reminder_done, answer(ReminderReceiver.DONE, tag, ids, times, occasions)),
        )
        if (notification.canSnooze) {
            val later = answer(ReminderReceiver.LATER, tag, ids, times, occasions)
            builder.addAction(action(R.string.reminder_later, later))
        }
        return builder.build()
    }

    // What was shown together is answered together.
    private fun answered(notification: Reminder): Pair<Array<String>, LongArray> =
        notification.items.map { it.schedule.id }.toTypedArray() to
            notification.items.map { it.at.toEpochMilli() }.toLongArray()

    private fun tagOf(ids: Array<String>, times: LongArray) = "${ids.first()}@${times.first()}"

    /** "Later" was tapped: the same notification, silently, with the times to choose from. */
    fun offerSnooze(tag: String, ids: Array<String>, times: LongArray, occasions: Array<String>) {
        val builder = reminder(tag, ids, times, occasions).setOnlyAlertOnce(true)
        SNOOZE_CHOICES.zip(SNOOZE_LABELS).forEach { (choice, label) ->
            val minutes = choice.toMinutes().toInt()
            val snooze = answer(ReminderReceiver.SNOOZE, tag, ids, times, occasions, minutes)
            builder.addAction(action(label, snooze, minutes))
        }
        manager.notify(tag, 0, builder.build())
    }

    private fun reminder(
        tag: String,
        ids: Array<String>,
        times: LongArray,
        occasions: Array<String>,
        note: String? = null,
    ): Notification.Builder {
        val (title, others) = reminderText(ContextCompat.getContextForLanguage(context), occasions.asList())
        val body = listOfNotNull(others.ifEmpty { null }, note).joinToString("\n")
        val builder = Notification.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_counter)
            .setContentTitle(title)
            .setCategory(Notification.CATEGORY_REMINDER)
            // The time it was due, however late it arrives (plan 19.1).
            .setWhen(times.first())
            .setShowWhen(true)
            .setContentIntent(open(tag, ids, times))
            .setDeleteIntent(answer(ReminderReceiver.DISMISSED, tag, ids, times, occasions))
        // The big style shows every line when the notification is opened out.
        if (body.isNotEmpty()) builder.setContentText(body).setStyle(Notification.BigTextStyle().bigText(body))
        return builder
    }

    /** The tap goes to the activity itself: a receiver may not start one from Android 12 on. */
    private fun open(tag: String, ids: Array<String>, times: LongArray): PendingIntent {
        val intent = Intent(context, MainActivity::class.java)
            .setAction(ReminderReceiver.OPENED)
            .setData(Uri.fromParts("reminder", tag, null))
            .putExtra(ReminderReceiver.TAG, tag)
            .putExtra(ReminderReceiver.IDS, ids)
            .putExtra(ReminderReceiver.TIMES, times)
        return PendingIntent.getActivity(
            context, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }

    private fun action(label: Int, intent: PendingIntent, number: Int = 0): Notification.Action {
        val text = ContextCompat.getContextForLanguage(context)
        val language = text.resources.configuration.locales[0].toLanguageTag()
        return Notification.Action.Builder(null, localizeDigits(text.getString(label, number), language), intent)
            .build()
    }

    fun cancel(tag: String) = manager.cancel(tag, 0)

    private fun answer(
        action: String,
        tag: String,
        ids: Array<String>,
        times: LongArray,
        occasions: Array<String>,
        minutes: Int = 0,
    ): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java)
            .setAction(action)
            // Request code 0 is enough: Android tells these apart by action and data. The tag is also what keys the
            // notification in notify(), so two that are shown together differ here, and the minutes split SNOOZE.
            .setData(Uri.fromParts("reminder", tag, minutes.toString()))
            .putExtra(ReminderReceiver.TAG, tag)
            .putExtra(ReminderReceiver.IDS, ids)
            .putExtra(ReminderReceiver.TIMES, times)
            .putExtra(ReminderReceiver.OCCASIONS, occasions)
            .putExtra(ReminderReceiver.MINUTES, minutes)
        return PendingIntent.getBroadcast(
            context, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }
}
