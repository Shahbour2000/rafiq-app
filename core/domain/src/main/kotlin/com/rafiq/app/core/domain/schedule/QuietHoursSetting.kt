package com.rafiq.app.core.domain.schedule

import java.time.LocalTime

private val SUGGESTED = QuietHours(LocalTime.of(23, 0), LocalTime.of(6, 0))

/** Quiet hours as the screen shows them. Off keeps the times, so turning them on again finds them. */
data class QuietChoice(val start: LocalTime, val end: LocalTime, val on: Boolean) {
    /** A reminder of the user's own at [time] is not shown: the plan drops it (plan 19). */
    fun silences(time: LocalTime): Boolean = on && time in QuietHours(start, end)
}

/** The reminder screen's view of the stored quiet hours. Blocking calls; keep them off the main thread. */
class QuietHoursSetting(private val store: ReminderSettingsStore) {
    fun choice(): QuietChoice {
        val active = store.quietHours()
        val hours = active ?: store.lastQuietHours() ?: SUGGESTED
        return QuietChoice(hours.start, hours.end, active != null)
    }

    /** A start equal to the end would be quiet for no time at all, so it is never saved as on. */
    fun set(choice: QuietChoice) {
        if (!choice.on) {
            // Turning them off always takes effect, whatever the times say. Saved before it is cleared, so that
            // the times are kept.
            store.saveQuietHours(QuietHours(choice.start, choice.end))
            store.saveQuietHours(null)
            return
        }
        if (choice.start == choice.end) return
        store.saveQuietHours(QuietHours(choice.start, choice.end))
    }
}
