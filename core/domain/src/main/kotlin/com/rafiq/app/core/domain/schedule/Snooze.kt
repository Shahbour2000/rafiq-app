package com.rafiq.app.core.domain.schedule

import java.time.Duration
import java.time.Instant

private const val MAX_SNOOZES = 2

val SNOOZE_CHOICES: List<Duration> = listOf(10L, 30L, 60L).map(Duration::ofMinutes)

/**
 * When a snoozed notification comes back, or null when it has had its two snoozes and is let go for this
 * occasion, without comment (plan 19). The schedule itself never changes.
 */
fun snoozedUntil(now: Instant, choice: Duration, snoozesSoFar: Int): Instant? {
    require(choice in SNOOZE_CHOICES) { "not a snooze choice: $choice" }
    return if (snoozesSoFar < MAX_SNOOZES) now.plus(choice) else null
}
