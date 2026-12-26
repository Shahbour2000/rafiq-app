package com.rafiq.app.core.domain.floating

import org.junit.Assert.assertEquals
import org.junit.Test

class FloatingSessionTest {

    @Test
    fun showsOnlyForTheAppsOwnStartWithTheOverlayAllowed() {
        assertEquals(SessionCommand.SHOW, FloatingSession.command(isShowRequest = true, overlayGranted = true))
    }

    @Test
    fun stopsWhenTheOverlayIsNotAllowed() {
        assertEquals(SessionCommand.STOP, FloatingSession.command(isShowRequest = true, overlayGranted = false))
    }

    @Test
    fun stopsForTheStopActionOrARestartWithNoRequest() {
        assertEquals(SessionCommand.STOP, FloatingSession.command(isShowRequest = false, overlayGranted = true))
    }
}
