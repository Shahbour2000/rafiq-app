package com.rafiq.app


import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * The alarm, a restart, a changed clock or time zone, an update of the app, and the user's answer to a
 * notification. Not exported: only the system and Rafiq itself reach it.
 */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val scheduler = (context.applicationContext as RafiqApplication).reminders
        val pending = goAsync()
        scheduler.handle(intent) { pending.finish() }
    }

    internal companion object {
        const val WAKE = "com.rafiq.app.reminder.WAKE"
        const val DONE = "com.rafiq.app.reminder.DONE"
        const val DISMISSED = "com.rafiq.app.reminder.DISMISSED"
        const val LATER = "com.rafiq.app.reminder.LATER"
        const val SNOOZE = "com.rafiq.app.reminder.SNOOZE"
        const val OPENED = "com.rafiq.app.reminder.OPENED"
        const val MINUTES = "minutes"
        const val OCCASIONS = "occasions"
        const val TAG = "tag"
        const val IDS = "ids"
        const val TIMES = "times"
    }
}
