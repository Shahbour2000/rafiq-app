package com.rafiq.app

import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import androidx.core.content.ContextCompat
import com.rafiq.app.core.domain.floating.TileText
import com.rafiq.app.core.domain.localizeDigits

/**
 * Counting from Quick Settings: one tap on the tile is one count. It needs no permission and no foreground
 * service, so it works when the floating counter was refused. It shares the count with the screen and the window.
 */
class CounterTileService : TileService() {
    private var stopObserving: (() -> Unit)? = null

    private val controller get() = (application as RafiqApplication).tasbeeh

    override fun onStartListening() {
        super.onStartListening()
        stopObserving?.invoke()
        stopObserving = controller.observe(::render)
    }

    override fun onStopListening() {
        stopObserving?.invoke()
        stopObserving = null
        controller.flush()
        super.onStopListening()
    }

    override fun onClick() {
        super.onClick()
        controller.tapAndSave()
    }

    private fun render(count: Long?) {
        val tile = qsTile ?: return
        val localized = ContextCompat.getContextForLanguage(this)
        val language = localized.resources.configuration.locales[0].language
        val hasSubtitle = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
        val text = TileText.of(
            name = localized.getString(R.string.tasbeeh_title),
            count = count?.let { localizeDigits(it.toString(), language) },
            hasSubtitle = hasSubtitle,
        )
        tile.label = text.label
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) tile.subtitle = text.subtitle
        // Active, so the system does not grey it out as if it were switched off.
        tile.state = Tile.STATE_ACTIVE
        tile.updateTile()
    }
}
