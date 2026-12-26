package com.rafiq.app.core.domain.floating

import org.junit.Assert.assertEquals
import org.junit.Test

class WindowPlacementTest {

    @Test
    fun aPositionOnScreenIsKept() {
        assertEquals(40, WindowPlacement.clamp(position = 40, windowSize = 100, screenSize = 1000))
    }

    @Test
    fun aDragPastAnEdgeStopsAtTheEdge() {
        assertEquals(0, WindowPlacement.clamp(-30, 100, 1000))
        assertEquals(900, WindowPlacement.clamp(2000, 100, 1000))
    }

    @Test
    fun aWindowLargerThanTheScreenStaysAtTheStart() {
        assertEquals(0, WindowPlacement.clamp(50, 1200, 1000))
    }
}
