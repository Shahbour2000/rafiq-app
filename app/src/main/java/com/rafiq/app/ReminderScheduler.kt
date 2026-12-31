package com.rafiq.app


import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.rafiq.app.core.data.userdata.openReminderStores
import com.rafiq.app.core.domain.prayer.AdhanPrayerCalculator
import com.rafiq.app.core.domain.prayer.PrayerTimetable
import com.rafiq.app.core.domain.schedule.EssentialReminders
import com.rafiq.app.core.domain.schedule.Limits
import com.rafiq.app.core.domain.schedule.PrayerTimes
import com.rafiq.app.core.domain.schedule.QuietChoice
import com.rafiq.app.core.domain.schedule.QuietHoursSetting
import com.rafiq.app.core.domain.schedule.ReminderChoice
import com.rafiq.app.core.domain.schedule.ReminderRunner
import com.rafiq.app.core.domain.schedule.essentialOccasions
import com.rafiq.app.core.domain.schedule.occasionWindow
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.util.concurrent.Executors

/** How long after its time a fixed-time reminder may still be shown, until T13 gives a measured number (0039). */
private val FIXED_TIME_WINDOW = Duration.ofHours(1)

/** What the reminders screen shows. */
internal data class ReminderView(val choices: List<ReminderChoice>, val quiet: QuietChoice)

/**
 * Runs the domain's reminder rules on the phone and keeps one alarm armed for the next of them (plan 19).
 * Everything happens on one background thread, one call at a time.
 */
internal class ReminderScheduler(private val context: Context) {
    private val io = Executors.newSingleThreadExecutor()
    private val notifications = ReminderNotifications(context)
    private val stores by lazy { openReminderStores(context) }
    private val main = Handler(Looper.getMainLooper())

    private val calculator = AdhanPrayerCalculator()

    fun refresh() = run(null) {}

    /** [onResult] is called on the main thread. */
    fun view(onResult: (ReminderView) -> Unit) = run(null) { deliver(onResult) }

    /** Saves the choice, arms for it, and returns all of them on the main thread. */
    fun set(choice: ReminderChoice, onResult: (ReminderView) -> Unit) = run(null) {
        EssentialReminders(stores.schedules).set(choice)
        deliver(onResult)
    }

    fun setQuiet(choice: QuietChoice, onResult: (ReminderView) -> Unit) {
        // A wake under the old hours first: what they silenced is logged, and does not show late when they go.
        refresh()
        run(null) {
            QuietHoursSetting(stores.settings).set(choice)
            deliver(onResult)
        }
    }

    private fun deliver(onResult: (ReminderView) -> Unit) {
        val view = ReminderView(
            EssentialReminders(stores.schedules).choices(),
            QuietHoursSetting(stores.settings).choice(),
        )
        main.post { onResult(view) }
    }

    fun handle(intent: Intent, onDone: () -> Unit) = run(onDone) { runner ->
        val ids = intent.getStringArrayExtra(ReminderReceiver.IDS)
        val times = intent.getLongArrayExtra(ReminderReceiver.TIMES)
        if (ids != null && times != null) {
            val done = intent.action == ReminderReceiver.DONE
            ids.zip(times.toList()).forEach { (id, time) ->
                val plannedAt = Instant.ofEpochMilli(time)
                if (done) runner.done(id, plannedAt) else runner.dismissed(id, plannedAt)
            }
            intent.getStringExtra(ReminderReceiver.TAG)?.let(notifications::cancel)
        }
    }

    private fun run(onDone: (() -> Unit)?, first: (ReminderRunner) -> Unit) {
        io.execute {
            try {
                val zone = ZoneId.systemDefault()
                // Without a stored place, reminders anchored to a prayer have no time.
                val prayers = stores.settings.prayerSettings()
                    ?.let { PrayerTimetable(it, zone, calculator) }
                    ?: PrayerTimes { _, _ -> null }
                val runner = ReminderRunner(
                    stores.schedules, stores.log, prayers, notifications,
                    occasionWindow(prayers, FIXED_TIME_WINDOW),
                )
                first(runner)
                // The stored level only; the cadence rule that moves it is not run yet (0041).
                val next = runner.wake(
                    Instant.now(), installedAt(), zone,
                    Limits.defaults(essentialOccasions(stores.settings.cadence()?.level ?: 0)),
                    stores.settings.quietHours(),
                )
                arm(next)
            } catch (e: RuntimeException) {
                Log.e("RafiqReminder", "reminders were not refreshed", e)
            } finally {
                onDone?.invoke()

            }
        }
    }

    private fun installedAt(): Instant =
        Instant.ofEpochMilli(context.packageManager.getPackageInfo(context.packageName, 0).firstInstallTime)

    /** Inexact on purpose: it needs no permission (0039). */
    private fun arm(next: Instant?) {
        val alarms = context.getSystemService(AlarmManager::class.java)
        val wake = PendingIntent.getBroadcast(
            context, 0, Intent(context, ReminderReceiver::class.java).setAction(ReminderReceiver.WAKE),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        if (next == null) {
            alarms.cancel(wake)
        } else {
            alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.toEpochMilli(), wake)
        }
    }
}
