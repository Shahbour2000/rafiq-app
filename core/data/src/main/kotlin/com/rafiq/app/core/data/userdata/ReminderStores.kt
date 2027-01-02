package com.rafiq.app.core.data.userdata

import android.content.Context
import com.rafiq.app.core.domain.prayer.PrayerTimesStore
import com.rafiq.app.core.domain.schedule.ReminderLog
import com.rafiq.app.core.domain.schedule.ReminderSettingsStore
import com.rafiq.app.core.domain.schedule.ScheduleStore
import com.rafiq.app.core.domain.userdata.Retention

/** What reminders read and write. */
class ReminderStores(
    val schedules: ScheduleStore,
    val log: ReminderLog,
    val settings: ReminderSettingsStore,
    val prayerTimes: PrayerTimesStore,
    val retention: Retention,
)

/** Opens them on user.db. Blocking: call it off the main thread. */
fun openReminderStores(context: Context): ReminderStores {
    val database = sharedUserDatabase(context)
    return ReminderStores(
        RoomScheduleStore(database, System::currentTimeMillis),
        RoomReminderLog(database, System::currentTimeMillis),
        RoomReminderSettingsStore(database, System::currentTimeMillis),
        RoomPrayerTimesStore(database, System::currentTimeMillis),
        RoomRetention(database, System::currentTimeMillis),
    )
}
