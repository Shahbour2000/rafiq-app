package com.rafiq.app.core.domain.floating

/** Keeps a dragged window on screen. Without it the stored position runs past the edge and dragging back lags. */
object WindowPlacement {
    fun clamp(position: Int, windowSize: Int, screenSize: Int): Int =
        position.coerceIn(0, (screenSize - windowSize).coerceAtLeast(0))
}
