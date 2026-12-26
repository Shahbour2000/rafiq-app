package com.rafiq.app.core.domain.tasbeeh

import org.junit.Assert.assertEquals
import org.junit.Test

/** The screen, the floating window and the tile all read one controller. */
class TasbeehSharedSurfacesTest {

    private val env = FakeEnvironment()

    @Test
    fun everyObserverSeesATapAndOneLeavingDoesNotSilenceTheOthers() {
        val controller = env.controller().also { env.advance(0) }
        val screen = mutableListOf<Long?>()
        val window = mutableListOf<Long?>()
        val stopScreen = controller.observe { screen += it }
        controller.observe { window += it }
        controller.tap()
        stopScreen()
        controller.tap()
        assertEquals(listOf<Long?>(0L, 1L), screen)
        assertEquals(listOf<Long?>(0L, 1L, 2L), window)
    }

    @Test
    fun aTileTapIsWrittenAtOnce() {
        val controller = env.controller().also { env.advance(0) }
        controller.tapAndSave()
        assertEquals(1L, env.store.lastCount)
    }

    @Test
    fun tileTapsThatArriveBeforeTheCountIsReadAreKeptAndSaved() {
        env.store.snapshot = TasbeehSnapshot("k", mapOf("k" to CounterState("c", "k", 10, null, 0)))
        val controller = env.controller()
        controller.tapAndSave()
        controller.tapAndSave()
        env.advance(0)
        assertEquals(12L, controller.count)
        assertEquals(12L, env.store.lastCount)
    }

    @Test
    fun tileTapsSurviveAFailedFirstRead() {
        env.store.failLoads = 1
        val controller = env.controller()
        controller.tapAndSave()
        env.advance(SaveTiming.MAX_WAIT_MILLIS * 2)
        assertEquals(1L, controller.count)
        assertEquals(1L, env.store.lastCount)
    }
}
