package com.rafiq.app.core.domain.schedule

import java.time.Duration
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class SnoozeTest {

    private val now = Instant.parse("2026-12-28T05:00:00Z")

    @Test
    fun theChoicesAreTenThirtyAndSixtyMinutes() {
        assertEquals(listOf(10L, 30L, 60L), SNOOZE_CHOICES.map { it.toMinutes() })
        assertEquals(Instant.parse("2026-12-28T05:30:00Z"), snoozedUntil(now, Duration.ofMinutes(30), snoozesSoFar = 0))
    }

    @Test
    fun aNotificationIsSnoozedTwiceAtMost() {
        assertEquals(now.plusSeconds(600), snoozedUntil(now, Duration.ofMinutes(10), snoozesSoFar = 1))
        assertNull(snoozedUntil(now, Duration.ofMinutes(10), snoozesSoFar = 2))
    }

    @Test
    fun anyOtherLengthIsRefused() {
        assertThrows(IllegalArgumentException::class.java) { snoozedUntil(now, Duration.ofMinutes(5), 0) }
    }
}
