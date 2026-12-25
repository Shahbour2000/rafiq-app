package com.rafiq.app.core.domain.tasbeeh

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** The copied domain code, including what the one-button screen does not expose yet. */
class TasbeehCounterTest {

    private var now = 1_000L
    private var ids = 0

    private fun counter(stored: TasbeehSnapshot = TasbeehSnapshot("a")) =
        TasbeehCounter(stored, { now }, { "id-${++ids}" })

    @Test
    fun aPauseLongerThanTheIdleTimeStartsANewSession() {
        val counter = counter()
        counter.tap()
        val first = counter.pending()!!.sessions.single().id
        now += TasbeehCounter.SESSION_IDLE_MILLIS + 1
        counter.tap()
        val sessions = counter.pending()!!.sessions
        assertEquals(2, sessions.size)
        assertNotEquals(sessions.first { it.id == first }.endedAt, null)
        assertNull(sessions.first { it.id != first }.endedAt)
    }

    @Test
    fun reachingTheTargetRecordsOneCompletion() {
        val counter = counter()
        counter.setTarget(2)
        repeat(3) { counter.tap() }
        assertEquals(1, counter.pending()!!.completions.size)
    }

    @Test
    fun markSavedKeepsWhatChangedAfterTheBatchWasTaken() {
        val counter = counter()
        counter.tap()
        val batch = counter.pending()!!
        counter.tap()
        counter.markSaved(batch)
        assertEquals(2L, counter.pending()!!.counters.single().count)
    }

    @Test
    fun selectAndResetKeepTheOtherCounter() {
        val counter = counter()
        counter.tap()
        counter.select("b")
        counter.tap()
        counter.reset()
        assertEquals(0L, counter.count)
        counter.select("a")
        assertEquals(1L, counter.count)
    }

    @Test
    fun targetInputAcceptsArabicDigitsAndRejectsOutOfRange() {
        assertEquals(TargetInput.Value(33), TargetInput.parse("\u0663\u0663"))
        assertEquals(TargetInput.Value(null), TargetInput.parse("  "))
        assertEquals(TargetInput.Invalid, TargetInput.parse("0"))
        assertEquals(TargetInput.Invalid, TargetInput.parse("100001"))
    }

    @Test
    fun everyTableDeclaresARetentionClassAndItsOwnName() {
        val tables = com.rafiq.app.core.domain.userdata.UserSchema.tables
        assertEquals(tables.size, tables.map { it.name }.distinct().size)
        tables.forEach { assert(it.createSql.startsWith("CREATE TABLE ${it.name} (")) }
    }
}
