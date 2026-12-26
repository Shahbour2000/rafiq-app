package com.rafiq.app.core.domain.floating

/** The words on the Quick Settings tile. A second line exists only from Android 10 (API 29). */
data class TileText(val label: String, val subtitle: String?) {
    companion object {
        /** [count] is null until it has been read; the tile then shows its name, never a zero. */
        fun of(name: String, count: String?, hasSubtitle: Boolean): TileText = when {
            count == null -> TileText(name, null)
            hasSubtitle -> TileText(name, count)
            else -> TileText(count, null)
        }
    }
}
