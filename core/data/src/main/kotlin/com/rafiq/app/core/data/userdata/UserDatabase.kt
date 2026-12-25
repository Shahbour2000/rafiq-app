package com.rafiq.app.core.data.userdata

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.rafiq.app.core.domain.userdata.UserSchema

/**
 * user.db (plan 8). No destructive migration fallback is configured, on purpose: a version bump without a
 * tested migration must fail loudly rather than erase what the user recorded.
 */
@Database(
    entities = [CounterEntity::class, SelectionEntity::class, SessionEntity::class, CompletionEntity::class],
    version = UserSchema.VERSION,
)
abstract class UserDatabase : RoomDatabase() {
    abstract fun tasbeehDao(): TasbeehDao

    companion object {
        const val FILE_NAME = "user.db"

        /** One instance per process; the application object holds it. */
        fun open(context: Context): UserDatabase =
            Room.databaseBuilder(context.applicationContext, UserDatabase::class.java, FILE_NAME).build()
    }
}
