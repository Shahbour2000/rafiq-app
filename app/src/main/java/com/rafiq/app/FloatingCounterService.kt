package com.rafiq.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.graphics.drawable.Icon
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.util.Log
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.ui.platform.ComposeView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.rafiq.app.core.designsystem.RafiqTheme
import com.rafiq.app.core.domain.floating.FloatingSession
import com.rafiq.app.core.domain.floating.SessionCommand
import com.rafiq.app.core.domain.floating.WindowPlacement

/**
 * Keeps the floating counter alive for one session (docs/DECISIONS/0017). It lives exactly as long as the window:
 * started from Rafiq's own button, ended by the close button or the notification, never started again by itself.
 */
class FloatingCounterService : Service() {
    private var root: DragToMoveLayout? = null
    private var owner: WindowOwner? = null
    private var params: WindowManager.LayoutParams? = null

    private val windows get() = getSystemService(Context.WINDOW_SERVICE) as WindowManager

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val isShowRequest = intent?.action == ACTION_SHOW
        // A start made with startForegroundService must reach startForeground even when it ends at once below,
        // or the system crashes the app.
        if (isShowRequest) enterForeground()
        when (FloatingSession.command(isShowRequest, Settings.canDrawOverlays(this))) {
            SessionCommand.SHOW -> show()
            SessionCommand.STOP -> stopSelf()
        }
        // Not sticky: a counter the system ended stays ended until the user asks for it again.
        return START_NOT_STICKY
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        // After a rotation the old position can be off screen.
        params?.let { move(it.x, it.y) }
    }

    override fun onDestroy() {
        root?.let { windows.removeView(it) }
        root = null
        owner?.destroy()
        owner = null
        (application as RafiqApplication).flushTasbeeh()
        super.onDestroy()
    }

    private fun enterForeground() {
        val localized = ContextCompat.getContextForLanguage(this)
        val name = localized.getString(R.string.floating_counter)
        // Low importance: no sound and no pop-up.
        getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel(CHANNEL_ID, name, NotificationManager.IMPORTANCE_LOW),
        )
        val stop = PendingIntent.getService(
            this,
            0,
            Intent(this, FloatingCounterService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_IMMUTABLE,
        )
        val icon = Icon.createWithResource(this, R.drawable.ic_counter)
        val notification = Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(icon)
            .setContentTitle(name)
            .setOngoing(true)
            .addAction(Notification.Action.Builder(icon, localized.getString(R.string.floating_close), stop).build())
            .build()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun show() {
        if (root != null) return
        // A service context carries the system language; this one carries the language chosen in Rafiq.
        val localized = ContextCompat.getContextForLanguage(this)
        val controller = (application as RafiqApplication).tasbeeh
        val windowOwner = WindowOwner()
        var startX = 0
        var startY = 0
        val layout = DragToMoveLayout(
            context = localized,
            onDragStart = {
                startX = params?.x ?: 0
                startY = params?.y ?: 0
            },
            onDrag = { dx, dy -> move(startX + dx, startY + dy) },
        )
        layout.setViewTreeLifecycleOwner(windowOwner)
        layout.setViewTreeSavedStateRegistryOwner(windowOwner)
        layout.addView(
            ComposeView(localized).apply {
                setContent {
                    RafiqTheme {
                        FloatingBubble(controller = controller, onClose = ::stopSelf)
                    }
                }
            },
        )
        val windowParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            // Not focusable: the keyboard, the back gesture and every touch outside stay with the app underneath.
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT,
        ).apply {
            // Absolute left, not start: drag distances are screen pixels and do not mirror in Arabic.
            gravity = Gravity.TOP or Gravity.LEFT
            y = resources.displayMetrics.heightPixels / 3
        }
        windowOwner.resume()
        try {
            windows.addView(layout, windowParams)
        } catch (e: RuntimeException) {
            // A phone can refuse the window even with the permission shown as granted. Better gone than a
            // notification for a counter nobody can see.
            Log.e("RafiqFloating", "the window was refused", e)
            windowOwner.destroy()
            stopSelf()
            return
        }
        root = layout
        owner = windowOwner
        params = windowParams
    }

    private fun move(x: Int, y: Int) {
        val layout = root ?: return
        val current = params ?: return
        val screen = resources.displayMetrics
        current.x = WindowPlacement.clamp(x, layout.width, screen.widthPixels)
        current.y = WindowPlacement.clamp(y, layout.height, screen.heightPixels)
        windows.updateViewLayout(layout, current)
    }

    /** Compose needs a lifecycle and a saved-state registry, which an activity provides and a window does not. */
    private class WindowOwner : SavedStateRegistryOwner {
        private val registry = LifecycleRegistry(this)
        private val savedState = SavedStateRegistryController.create(this)

        override val lifecycle: Lifecycle get() = registry
        override val savedStateRegistry: SavedStateRegistry get() = savedState.savedStateRegistry

        fun resume() {
            savedState.performRestore(null)
            registry.currentState = Lifecycle.State.RESUMED
        }

        fun destroy() {
            registry.currentState = Lifecycle.State.DESTROYED
        }
    }

    companion object {
        private const val ACTION_SHOW = "com.rafiq.app.action.SHOW_FLOATING_COUNTER"
        private const val ACTION_STOP = "com.rafiq.app.action.STOP_FLOATING_COUNTER"
        private const val CHANNEL_ID = "floating_counter"
        private const val NOTIFICATION_ID = 1

        /** Call only while Rafiq is in front, from the user's own tap. */
        fun show(context: Context) {
            context.startForegroundService(Intent(context, FloatingCounterService::class.java).setAction(ACTION_SHOW))
        }
    }
}
