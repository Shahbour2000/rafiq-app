package com.rafiq.app.core.domain.schedule

import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * This wall-clock time as an instant (plan 19). One the clock skips is the first minute after the gap; one it
 * repeats is the first of the two.
 */
internal fun LocalDateTime.instantIn(zone: ZoneId): Instant =
    zone.rules.getTransition(this)?.takeIf { it.isGap }?.instant ?: atZone(zone).toInstant()
