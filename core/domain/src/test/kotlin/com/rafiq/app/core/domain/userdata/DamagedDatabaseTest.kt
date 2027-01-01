package com.rafiq.app.core.domain.userdata

import java.io.File
import kotlin.io.path.createTempDirectory
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class DamagedDatabaseTest {

    private val folder = createTempDirectory("damaged").toFile()
    private val database = File(folder, "user.db")

    private fun file(name: String) = File(folder, name)

    @After
    fun delete() {
        folder.deleteRecursively()
    }

    private fun names() = folder.list().orEmpty().sorted()

    @Test
    fun theFileAndItsLogsAreCopiedAndLeftInPlace() {
        database.writeText("main")
        file("user.db-wal").writeText("wal")
        file("user.db-journal").writeText("journal")

        keepDamagedCopy(database)

        assertEquals("main", file("user.db.damaged").readText())
        assertEquals("wal", file("user.db.damaged-wal").readText())
        assertEquals("journal", file("user.db.damaged-journal").readText())
        assertEquals("main", database.readText())
        assertEquals("wal", file("user.db-wal").readText())
    }

    @Test
    fun theFirstCopyIsNeverWrittenOver() {
        database.writeText("first")
        keepDamagedCopy(database)
        database.writeText("second")
        keepDamagedCopy(database)

        assertEquals("first", file("user.db.damaged").readText())
        assertEquals("second", file("user.db.damaged-latest").readText())
    }

    @Test
    fun theLatestCopyIsReplacedWithoutTheLogsOfAnEarlierOne() {
        database.writeText("first")
        keepDamagedCopy(database)
        database.writeText("second")
        file("user.db-wal").writeText("wal of the second")
        keepDamagedCopy(database)
        database.writeText("third")
        file("user.db-wal").delete()
        keepDamagedCopy(database)

        assertEquals("third", file("user.db.damaged-latest").readText())
        assertFalse(file("user.db.damaged-latest-wal").exists())
    }

    @Test
    fun withoutADatabaseNothingIsWritten() {
        keepDamagedCopy(database)

        assertEquals(emptyList<String>(), names())
    }
}
