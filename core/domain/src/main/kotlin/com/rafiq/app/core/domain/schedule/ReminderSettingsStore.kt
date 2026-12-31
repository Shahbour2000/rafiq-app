package com.rafiq.app.core.domain.schedule


import com.rafiq.app.core.domain.prayer.PrayerSettings

/**
 * What reminders are computed from besides the schedules (0041). Null means never set, or cleared. It all stays
 * on the phone, the place included. Blocking calls; keep them off the main thread.
 */
interface ReminderSettingsStore {
    /** The stored place, with the method its prayer times are computed by. */
    fun prayerSettings(): PrayerSettings?

    fun savePrayerSettings(settings: PrayerSettings?)

    fun quietHours(): QuietHours?

    fun saveQuietHours(quiet: QuietHours?)

    /** The hours last saved, also after they were cleared. */
    fun lastQuietHours(): QuietHours?

    fun cadence(): Cadence?

    fun saveCadence(cadence: Cadence)
}
