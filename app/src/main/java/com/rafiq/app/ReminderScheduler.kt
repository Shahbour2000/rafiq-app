package com.rafiq.app


import android.app.AlarmManager
import android.app.PendingIntent
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import com.rafiq.app.core.data.userdata.ReminderStores
import com.rafiq.app.core.data.userdata.openReminderStores
import com.rafiq.app.core.domain.prayer.AdhanPrayerCalculator
import com.rafiq.app.core.domain.prayer.AsrConvention
import com.rafiq.app.core.domain.prayer.CachedPrayerTimes
import com.rafiq.app.core.domain.prayer.CalculationMethod
import com.rafiq.app.core.domain.prayer.PrayerSettings
import com.rafiq.app.core.domain.prayer.PrayerSetup
import com.rafiq.app.core.domain.prayer.dayTimes
import com.rafiq.app.core.domain.schedule.EssentialReminders
import com.rafiq.app.core.domain.schedule.Limits
import com.rafiq.app.core.domain.schedule.MissedReminder
import com.rafiq.app.core.domain.schedule.Prayer
import com.rafiq.app.core.domain.schedule.PrayerTimes
import com.rafiq.app.core.domain.schedule.QuietChoice
import com.rafiq.app.core.domain.schedule.QuietHoursSetting
import com.rafiq.app.core.domain.schedule.ReminderChoice
import com.rafiq.app.core.domain.schedule.ReminderRunner
import com.rafiq.app.core.domain.schedule.deliveryLines
import com.rafiq.app.core.domain.schedule.deliverySince
import com.rafiq.app.core.domain.schedule.essentialOccasions
import com.rafiq.app.core.domain.schedule.occasionWindow
import com.rafiq.app.core.domain.schedule.runCadence
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.util.concurrent.Executors

/** How long after its time a fixed-time reminder may still be shown, until T13 gives a measured number (0039). */
private val FIXED_TIME_WINDOW = Duration.ofHours(1)

/** Two alarms for one wake, told apart by their request codes. */
private const val INEXACT_WAKE = 0
private const val EXACT_WAKE = 1

/** What the reminders screen shows. */
internal data class ReminderView(
    val choices: List<ReminderChoice>,
    val quiet: QuietChoice,
    val missed: List<MissedReminder>,
)

/** What the prayer-time screen shows. [times] is empty until a place is stored. */
internal data class PrayerView(val settings: PrayerSettings?, val times: Map<Prayer, LocalTime?>)

/** The part of AlarmManager the reminders use (0039). A test gives its own and reads what was armed. */
internal interface Alarms {
    /** False when the user has not given, or has taken back, "Alarms & reminders". */
    fun exactAllowed(): Boolean

    fun setAndAllowWhileIdle(type: Int, atMillis: Long, wake: PendingIntent)

    fun setExactAndAllowWhileIdle(type: Int, atMillis: Long, wake: PendingIntent)

    fun cancel(wake: PendingIntent)

    fun cancelExact(wake: PendingIntent)
}

private class SystemAlarms(private val context: Context) : Alarms {
    private val manager get() = context.getSystemService(AlarmManager::class.java)

    // Before Android 12 an exact alarm needs no permission.
    override fun exactAllowed() = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || manager.canScheduleExactAlarms()

    override fun setAndAllowWhileIdle(type: Int, atMillis: Long, wake: PendingIntent) =
        manager.setAndAllowWhileIdle(type, atMillis, wake)

    override fun setExactAndAllowWhileIdle(type: Int, atMillis: Long, wake: PendingIntent) {
        try {
            manager.setExactAndAllowWhileIdle(type, atMillis, wake)
        } catch (e: SecurityException) {
            // Taken back since it was asked about. The inexact alarm is already armed.
            Log.w("RafiqReminder", "no exact alarm", e)
        }
    }

    override fun cancel(wake: PendingIntent) = manager.cancel(wake)

    override fun cancelExact(wake: PendingIntent) = manager.cancel(wake)
}

private fun firstInstalled(context: Context): Instant =
    Instant.ofEpochMilli(context.packageManager.getPackageInfo(context.packageName, 0).firstInstallTime)

/**
 * Runs the domain's reminder rules on the phone and keeps one alarm armed for the next of them (plan 19).
 * Everything happens on one background thread, one call at a time.
 */
internal class ReminderScheduler(
    private val context: Context,
    // The app takes the three defaults; a test replaces them.
    openStores: () -> ReminderStores = { openReminderStores(context) },
    private val alarms: Alarms = SystemAlarms(context),
    private val installedAt: () -> Instant = { firstInstalled(context) },
) {
    private val io = Executors.newSingleThreadExecutor()
    private val notifications = ReminderNotifications(context)
    private val stores by lazy(openStores)
    private val main = Handler(Looper.getMainLooper())

    private val calculator = AdhanPrayerCalculator()

    fun exactAllowed() = alarms.exactAllowed()

    fun refresh() = run(null) {}

    /** [onResult] is called on the main thread. */
    fun view(onResult: (ReminderView) -> Unit) {
        // A wake first, so what has just been found too late is already in the list.
        refresh()
        run(null) { deliver(onResult) }
    }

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
        val reminders = EssentialReminders(stores.schedules)
        val zone = ZoneId.systemDefault()
        val view = ReminderView(
            reminders.choices(),
            QuietHoursSetting(stores.settings).choice(),
            reminders.missed(stores.log, LocalDate.now(zone), zone),
        )
        main.post { onResult(view) }
    }

    fun prayerView(onResult: (PrayerView) -> Unit) = run(null) { deliverPrayers(onResult) }

    /** Saves and arms for the new times. The flag is false when a coordinate could not be read. */
    fun savePrayers(
        latitude: String,
        longitude: String,
        method: CalculationMethod,
        asr: AsrConvention,
        onResult: (PrayerView, Boolean) -> Unit,
    ) = run(null) {
        val saved = prayerSetup().save(latitude, longitude, method, asr)
        deliverPrayers { onResult(it, saved) }
    }

    fun forgetPlace(onResult: (PrayerView) -> Unit) = run(null) {
        prayerSetup().forget()
        deliverPrayers(onResult)
    }

    private fun deliverPrayers(onResult: (PrayerView) -> Unit) {
        val settings = prayerSetup().settings()
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        val times = cachedTimes(zone)?.let { dayTimes(it, today, zone) } ?: emptyMap()
        val view = PrayerView(settings, times)
        main.post { onResult(view) }
    }

    private fun prayerSetup() = PrayerSetup(stores.settings, stores.prayerTimes)

    /** Null without a stored place. Built for each question, so it goes by the settings and the zone of now. */
    private fun cachedTimes(zone: ZoneId): CachedPrayerTimes? = stores.settings.prayerSettings()?.let {
        CachedPrayerTimes(it, zone, LocalDate.now(zone), stores.prayerTimes, calculator)
    }

    fun handle(intent: Intent, onDone: () -> Unit) = run(onDone) { runner ->
        val ids = intent.getStringArrayExtra(ReminderReceiver.IDS)
        val times = intent.getLongArrayExtra(ReminderReceiver.TIMES)
        val tag = intent.getStringExtra(ReminderReceiver.TAG)
        if (ids != null && times != null && tag != null) {
            if (intent.action == ReminderReceiver.LATER) {
                // Nothing is answered yet.
                // A notification from before an update has none, and keeps the general title.
                val occasions = intent.getStringArrayExtra(ReminderReceiver.OCCASIONS) ?: emptyArray()
                notifications.offerSnooze(tag, ids, times, occasions)
            } else {
                val minutes = intent.getIntExtra(ReminderReceiver.MINUTES, 0).toLong()
                ids.zip(times.toList()).forEach { (id, time) ->
                    val plannedAt = Instant.ofEpochMilli(time)
                    when (intent.action) {
                        ReminderReceiver.DONE -> runner.done(id, plannedAt)
                        ReminderReceiver.OPENED -> runner.opened(id, plannedAt)
                        ReminderReceiver.DISMISSED -> runner.dismissed(id, plannedAt)
                        ReminderReceiver.SNOOZE ->
                            runner.snooze(id, plannedAt, Duration.ofMinutes(minutes), Instant.now())
                    }
                }
                // A tap only opens the app; the notification stays to be answered.
                if (intent.action != ReminderReceiver.OPENED) notifications.cancel(tag)
            }
        }
    }

    private fun run(onDone: (() -> Unit)?, first: (ReminderRunner) -> Unit) {
        io.execute {
            try {
                val zone = ZoneId.systemDefault()
                // Read at the first question, so a wake after a save goes by the new place. Without a stored
                // place, reminders anchored to a prayer have no time.
                val timetable by lazy { cachedTimes(zone) }
                val prayers = PrayerTimes { date, prayer -> timetable?.timeOf(date, prayer) }
                val runner = ReminderRunner(
                    stores.schedules, stores.log, prayers, notifications,
                    occasionWindow(prayers, FIXED_TIME_WINDOW),
                )
                first(runner)
                // The level the cadence rule last stored; a move made below counts from the next wake (0059).
                val now = Instant.now()
                val next = runner.wake(
                    now, installedAt(), zone,
                    Limits.defaults(essentialOccasions(stores.settings.cadence()?.level ?: 0)),
                    stores.settings.quietHours(),
                    // The time since the phone started, sleep included.
                    now.minusMillis(SystemClock.elapsedRealtime()),
                )
                arm(next)
                // After the wake, which records what was ignored.
                runCadence(
                    now.atZone(zone).toLocalDate(), installedAt().atZone(zone).toLocalDate(),
                    stores.settings, stores.log,
                )
                // The days ahead are written at app start and on a new day, asked for or not (plan 18).
                timetable?.refresh()
                // Routine detail past its 90 days is folded, then deleted (plan 13.3).
                stores.retention.prune(now, zone)
                if (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0) logDelivery(now, zone)
            } catch (e: RuntimeException) {
                Log.e("RafiqReminder", "reminders were not refreshed", e)
            } finally {
                onDone?.invoke()

            }
        }
    }

    /**
     * The owner's figures for T13 (plan 19.1), in a debug build only: counts and delays, no content, read with
     * `adb logcat -d -s RafiqDelivery` (0049).
     */
    private fun logDelivery(now: Instant, zone: ZoneId) {
        val today = now.atZone(zone).toLocalDate()
        deliveryLines(stores.log.since(deliverySince(today)), today, stores.settings.quietHours(), zone)
            .forEach { Log.i("RafiqDelivery", it) }
        Log.i("RafiqDelivery", "exact alarms ${if (alarms.exactAllowed()) "allowed" else "not allowed"}")
        // 10 active, 20 working set, 30 frequent, 40 rare, 45 restricted.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val bucket = context.getSystemService(UsageStatsManager::class.java).appStandbyBucket
            Log.i("RafiqDelivery", "standby bucket $bucket")
        }
    }

    /**
     * An inexact alarm always, and an exact one beside it when the user allows it (0069). Taking the permission
     * back makes the system cancel exact alarms only, so the reminder is then late rather than lost.
     */
    private fun arm(next: Instant?) {
        if (next == null) {
            alarms.cancel(wake(INEXACT_WAKE))
            alarms.cancelExact(wake(EXACT_WAKE))
            return
        }
        alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.toEpochMilli(), wake(INEXACT_WAKE))
        // Every reminder registered today is P1 (plan 19.1); P3 to P5 may stay inexact when they arrive.
        if (alarms.exactAllowed()) {
            alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.toEpochMilli(), wake(EXACT_WAKE))
        }
    }

    private fun wake(requestCode: Int) = PendingIntent.getBroadcast(
        context, requestCode, Intent(context, ReminderReceiver::class.java).setAction(ReminderReceiver.WAKE),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )
}
