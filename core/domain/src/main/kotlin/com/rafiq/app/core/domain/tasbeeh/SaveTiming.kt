package com.rafiq.app.core.domain.tasbeeh

/**
 * When to write (plan section 4: after a short pause or when the screen closes). The upper bound exists because
 * steady tapping faster than the pause would otherwise never be written. Both numbers are proposed defaults.
 */
object SaveTiming {
    const val PAUSE_MILLIS = 600L
    const val MAX_WAIT_MILLIS = 3_000L

    /** How long to wait before writing, given when the oldest unsaved change was made. */
    fun delayMillis(dirtySince: Long, now: Long): Long =
        minOf(PAUSE_MILLIS, dirtySince + MAX_WAIT_MILLIS - now).coerceAtLeast(0)
}
