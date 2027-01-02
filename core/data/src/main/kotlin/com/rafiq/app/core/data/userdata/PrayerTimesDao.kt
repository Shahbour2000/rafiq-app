package com.rafiq.app.core.data.userdata

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

/** The kept days are working data: replaced as a whole, and deleted outright. */
@Dao
abstract class PrayerTimesDao {
    @Query("SELECT * FROM prayer_times WHERE basis = :basis ORDER BY id")
    abstract fun days(basis: String): List<PrayerDayEntity>

    @Transaction
    open fun replace(rows: List<PrayerDayEntity>) {
        clear()
        put(rows)
    }

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract fun put(rows: List<PrayerDayEntity>)

    @Query("DELETE FROM prayer_times")
    abstract fun clear()
}
