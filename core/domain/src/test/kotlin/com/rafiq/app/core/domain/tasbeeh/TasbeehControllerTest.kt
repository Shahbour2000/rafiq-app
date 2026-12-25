package com.rafiq.app.core.domain.tasbeeh

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TasbeehControllerTest {

    private val env = FakeEnvironment()

    private fun loaded() = env.controller().also { env.advance(0) }

    @Test
    fun startsFromTheStoredCount() {
        env.store.snapshot = TasbeehSnapshot("k", mapOf("k" to CounterState("c", "k", 41, null, 0)))
        val controller = loaded()
        assertEquals(41L, controller.count)
        controller.tap()
        assertEquals(42L, controller.count)
    }

    @Test
    fun writesAfterAPauseNotOnEveryTap() {
        val controller = loaded()
        repeat(3) {
            controller.tap()
            env.advance(100)
        }
        assertEquals(0, env.store.saved.size)
        env.advance(SaveTiming.PAUSE_MILLIS)
        assertEquals(1, env.store.saved.size)
        assertEquals(3L, env.store.lastCount)
    }

    @Test
    fun steadyTappingIsStillWrittenWithinTheUpperBound() {
        val controller = loaded()
        var elapsed = 0L
        while (elapsed <= SaveTiming.MAX_WAIT_MILLIS) {
            controller.tap()
            env.advance(200)
            elapsed += 200
        }
        assertEquals(1, env.store.saved.size)
    }

    @Test
    fun flushWritesAtOnceAndOnlyWhatIsNew() {
        val controller = loaded()
        controller.tap()
        controller.flush()
        assertEquals(1L, env.store.lastCount)
        env.advance(10_000)
        controller.flush()
        assertEquals(1, env.store.saved.size)
    }

    @Test
    fun aFailedSaveIsRetriedAndNothingIsLost() {
        val controller = loaded()
        env.store.failSaves = 2
        controller.tap()
        controller.tap()
        env.advance(SaveTiming.PAUSE_MILLIS + 2 * SaveTiming.MAX_WAIT_MILLIS)
        assertEquals(2, env.errors.size)
        assertEquals(2L, env.store.lastCount)
    }

    @Test
    fun aFailedLoadTakesNoTapsAndIsRetried() {
        env.store.snapshot = TasbeehSnapshot("k", mapOf("k" to CounterState("c", "k", 7, null, 0)))
        env.store.failLoads = 1
        val controller = loaded()
        controller.tap()
        controller.flush()
        assertNull(controller.count)
        assertEquals(0, env.store.saved.size)
        env.advance(SaveTiming.MAX_WAIT_MILLIS)
        assertEquals(7L, controller.count)
    }

    @Test
    fun anObserverHearsTheCurrentValueAndEveryTap() {
        val heard = mutableListOf<Long?>()
        val controller = env.controller()
        controller.observe { heard += it }
        env.advance(0)
        controller.tap()
        controller.observe(null)
        controller.tap()
        assertEquals(listOf(null, 0L, 1L), heard)
    }
}
