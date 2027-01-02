package com.rafiq.app.core.data.userdata

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.rafiq.app.core.domain.userdata.UserSchema
import com.rafiq.app.core.domain.userdata.keepDamagedCopy

/**
 * user.db (plan 8). No destructive migration fallback is configured, on purpose: a version bump without a
 * tested migration must fail loudly rather than erase what the user recorded.
 */
@Database(
    entities = [
        CounterEntity::class,
        SelectionEntity::class,
        SessionEntity::class,
        CompletionEntity::class,
        ReminderLogEntity::class,
        ScheduleEntity::class,
        ScheduleOverrideEntity::class,
        PrayerSettingsEntity::class,
        QuietHoursEntity::class,
        CadenceEntity::class,
        PrayerDayEntity::class,
        ReminderHistoryEntity::class,
        TasbeehTotalEntity::class,
    ],
    version = UserSchema.VERSION,
)
abstract class UserDatabase : RoomDatabase() {
    abstract fun tasbeehDao(): TasbeehDao

    abstract fun reminderLogDao(): ReminderLogDao

    abstract fun scheduleDao(): ScheduleDao

    abstract fun reminderSettingsDao(): ReminderSettingsDao

    abstract fun prayerTimesDao(): PrayerTimesDao

    abstract fun retentionDao(): RetentionDao

    companion object {
        const val FILE_NAME = "user.db"

        /**
         * One instance per process; the application object holds it. It may copy the file, so it is not called on
         * the main thread. Another [name] is for tests.
         */
        fun open(context: Context, name: String = FILE_NAME): UserDatabase {
            // A damaged file is kept aside, and then neither replaces nor removes the copy of an earlier version.
            val file = context.getDatabasePath(name)
            if (isSound(file)) keepCopyBeforeMigration(context, name) else keepDamagedCopy(file)
            return Room.databaseBuilder(context.applicationContext, UserDatabase::class.java, name)
                .addMigrations(
                    MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7,
                )
                .build()
        }
    }
}

private var shared: UserDatabase? = null
private val sharedLock = Any()

/** The process's one instance, for the stores the app opens. Blocking on first use. */
internal fun sharedUserDatabase(context: Context): UserDatabase =
    synchronized(sharedLock) { shared ?: UserDatabase.open(context.applicationContext).also { shared = it } }
