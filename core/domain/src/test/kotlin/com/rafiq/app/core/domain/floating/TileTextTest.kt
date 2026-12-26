package com.rafiq.app.core.domain.floating

import org.junit.Assert.assertEquals
import org.junit.Test

class TileTextTest {

    @Test
    fun fromApi29TheCountSitsUnderTheName() {
        assertEquals(TileText(label = "Tasbeeh", subtitle = "7"), TileText.of("Tasbeeh", "7", hasSubtitle = true))
    }

    @Test
    fun beforeApi29TheCountIsTheLabel() {
        assertEquals(TileText(label = "7", subtitle = null), TileText.of("Tasbeeh", "7", hasSubtitle = false))
    }

    @Test
    fun aCountNotYetReadShowsTheNameNeverAZero() {
        assertEquals(TileText("Tasbeeh", null), TileText.of("Tasbeeh", null, hasSubtitle = true))
        assertEquals(TileText("Tasbeeh", null), TileText.of("Tasbeeh", null, hasSubtitle = false))
    }
}
