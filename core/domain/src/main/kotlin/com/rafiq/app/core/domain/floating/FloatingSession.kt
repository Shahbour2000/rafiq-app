package com.rafiq.app.core.domain.floating

enum class SessionCommand { SHOW, STOP }

/**
 * What the service does with a start command. Anything but the app's own show request stops it, so a restart
 * the system makes on its own can never bring a window back.
 */
object FloatingSession {
    fun command(isShowRequest: Boolean, overlayGranted: Boolean): SessionCommand =
        if (isShowRequest && overlayGranted) SessionCommand.SHOW else SessionCommand.STOP
}
