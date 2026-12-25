package com.rafiq.app.core.data.userdata

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

/**
 * Writes use REPLACE, not @Upsert: @Upsert answers a clash on the unique dhikr_key with an update by primary
 * key, which matches no row and drops the write without an error.
 */
@Dao
interface TasbeehDao {
    @Query("SELECT * FROM tasbeeh_counter WHERE deleted_at IS NULL")
    fun counters(): List<CounterEntity>

    @Query("SELECT * FROM tasbeeh_selection WHERE deleted_at IS NULL LIMIT 1")
    fun selection(): SelectionEntity?

    @Query(
        "SELECT * FROM tasbeeh_session WHERE dhikr_key = :dhikrKey AND ended_at IS NULL AND deleted_at IS NULL " +
            "ORDER BY last_tap_at DESC LIMIT 1",
    )
    fun openSession(dhikrKey: String): SessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun putCounters(rows: List<CounterEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun putSelection(row: SelectionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun putSessions(rows: List<SessionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun putCompletions(rows: List<CompletionEntity>)
}
