package com.rafiq.app

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.rafiq.app.core.data.userdata.RoomReminderSettingsStore
import com.rafiq.app.core.data.userdata.RoomTasbeehStore
import com.rafiq.app.core.data.userdata.UserDatabase
import com.rafiq.app.core.domain.schedule.QuietHours
import java.io.File
import java.time.LocalTime
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Android deletes a database it finds corrupt. A copy of user.db has to be taken before that. */
@RunWith(AndroidJUnit4::class)
class DamagedUserDatabaseInstrumentedTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val name = "damaged-test.db"
    private val file get() = context.getDatabasePath(name)
    private val copy get() = File(file.path + ".damaged")

    @Before
    @After
    fun delete() {
        context.deleteDatabase(name)
        copy.delete()
        File(copy.path + "-latest").delete()
    }

    @Test
    fun aFileThatIsNotADatabaseIsKeptAndTheAppStartsAgain() {
        val damaged = ByteArray(8192) { (it % 251).toByte() }
        file.parentFile!!.mkdirs()
        file.writeBytes(damaged)

        val database = UserDatabase.open(context, name)
        try {
            assertTrue(RoomTasbeehStore(database).load("free").counters.isEmpty())
        } finally {
            database.close()
        }

        assertArrayEquals(damaged, copy.readBytes())
    }

    @Test
    fun aSoundFileIsNotCopied() {
        val quiet = QuietHours(LocalTime.parse("23:00"), LocalTime.parse("06:00"))
        val first = UserDatabase.open(context, name)
        try {
            RoomReminderSettingsStore(first) { 1L }.saveQuietHours(quiet)
        } finally {
            first.close()
        }

        val second = UserDatabase.open(context, name)
        try {
            assertEquals(quiet, RoomReminderSettingsStore(second) { 1L }.quietHours())
        } finally {
            second.close()
        }

        assertFalse(copy.exists())
    }
}
