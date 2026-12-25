package com.rafiq.app

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.rafiq.app.core.data.userdata.RoomTasbeehStore
import com.rafiq.app.core.data.userdata.UserDatabase
import com.rafiq.app.core.domain.tasbeeh.TasbeehBatch
import com.rafiq.app.core.domain.tasbeeh.TasbeehCounter
import com.rafiq.app.core.domain.tasbeeh.TasbeehSnapshot
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoomTasbeehStoreInstrumentedTest {

    private val database = Room.inMemoryDatabaseBuilder(
        InstrumentationRegistry.getInstrumentation().targetContext,
        UserDatabase::class.java,
    ).build()
    private val store = RoomTasbeehStore(database)
    private var ids = 0

    @After
    fun close() = database.close()

    private fun batch(configure: TasbeehCounter.() -> Unit): TasbeehBatch =
        TasbeehCounter(TasbeehSnapshot("a"), { 1_000L }, { "id-${++ids}" }).apply(configure).pending()!!

    private fun rows(table: String): Int =
        database.openHelper.readableDatabase.query("SELECT COUNT(*) FROM $table").use {
            it.moveToFirst()
            it.getInt(0)
        }

    @Test
    fun anEmptyStoreSelectsTheDefaultKey() {
        val snapshot = store.load("a")
        assertEquals("a", snapshot.selectedKey)
        assertTrue(snapshot.counters.isEmpty())
        assertNull(snapshot.openSession)
    }

    @Test
    fun aSavedBatchIsReadBackAndWritingItTwiceChangesNothing() {
        val batch = batch {
            setTarget(2)
            tap()
            tap()
        }
        store.save(batch)
        store.save(batch)

        val snapshot = store.load("a")
        assertEquals(2L, snapshot.counters.getValue("a").count)
        assertEquals(2, snapshot.counters.getValue("a").target)
        assertEquals(2L, snapshot.openSession!!.taps)
        assertEquals(1, rows("tasbeeh_counter"))
        assertEquals(1, rows("tasbeeh_session"))
        assertEquals(1, rows("completion"))
    }

    @Test
    fun theSelectionIsOneRowThatFollowsTheChoice() {
        store.save(batch { select("b") })
        store.save(batch { select("c") })
        assertEquals("c", store.load("a").selectedKey)
        assertEquals(1, rows("tasbeeh_selection"))
    }

    @Test
    fun aBatchThatFailsPartWayWritesNothing() {
        val batch = batch {
            setTarget(1)
            tap()
        }
        // The completion is written after the counter and the session, so losing its table fails mid-batch.
        database.openHelper.writableDatabase.execSQL("DROP TABLE completion")
        assertTrue(runCatching { store.save(batch) }.isFailure)
        assertEquals(0, rows("tasbeeh_counter"))
        assertEquals(0, rows("tasbeeh_session"))
    }
}
