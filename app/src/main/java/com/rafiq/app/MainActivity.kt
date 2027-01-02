package com.rafiq.app

import android.app.NotificationManager
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.rafiq.app.core.designsystem.RafiqTheme
import com.rafiq.app.core.domain.floating.FloatingCounterFlow
import com.rafiq.app.core.domain.floating.FloatingEffect
import com.rafiq.app.core.domain.floating.FloatingStep
import com.rafiq.app.core.domain.floating.FloatingTransition

/** AppCompatActivity is required for the runtime language switch on Android 8 to 12 (0005 R11). */
class MainActivity : AppCompatActivity() {
    private var floatingStep by mutableStateOf(FloatingStep.IDLE)
    private var notificationsAllowed by mutableStateOf(true)
    private var exactAlarmsAllowed by mutableStateOf(true)

    override fun onCreate(savedInstanceState: Bundle?) {
        // Android 15 (API 35) draws every app edge to edge whether or not it asks. Calling this keeps the same
        // behaviour on older versions and lets the screens pad for the system bars themselves.
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        // A force stop clears alarms; opening the app arms them again.
        (application as RafiqApplication).reminders.refresh()
        // Opened by a tap on a reminder. A recreated activity carries the same intent, already recorded.
        if (savedInstanceState == null && intent.action == ReminderReceiver.OPENED) {
            (application as RafiqApplication).reminders.handle(intent) {}
        }
        // The activity can be recreated while the user is in system settings.
        savedInstanceState?.getString(FLOATING_STEP)?.let { floatingStep = FloatingStep.valueOf(it) }
        setContent {
            RafiqTheme {
                Root(
                    notificationsAllowed = notificationsAllowed,
                    exactAlarmsAllowed = exactAlarmsAllowed,
                    onStartFloatingCounter = { apply(FloatingCounterFlow.request(overlayGranted())) },
                )
                if (floatingStep == FloatingStep.EXPLAINING) {
                    FloatingExplanation(
                        onAccept = { apply(FloatingCounterFlow.accept(floatingStep)) },
                        onDecline = { apply(FloatingCounterFlow.decline()) },
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Read again on every return: the user may have changed it in the system settings or in its dialog.
        notificationsAllowed = getSystemService(NotificationManager::class.java).areNotificationsEnabled()
        exactAlarmsAllowed = (application as RafiqApplication).reminders.exactAllowed()
        apply(FloatingCounterFlow.resume(floatingStep, overlayGranted()))
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString(FLOATING_STEP, floatingStep.name)
        super.onSaveInstanceState(outState)
    }

    private fun overlayGranted() = Settings.canDrawOverlays(this)

    private fun apply(transition: FloatingTransition) {
        floatingStep = transition.step
        when (transition.effect) {
            FloatingEffect.NONE -> Unit
            FloatingEffect.START_COUNTER -> FloatingCounterService.show(this)
            FloatingEffect.OPEN_OVERLAY_SETTINGS -> openOverlaySettings()
        }
    }

    /** From Android 11 this opens the list of all apps; the package address is honoured only below that. */
    private fun openOverlaySettings() {
        val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Log.e("RafiqFloating", "no overlay settings screen on this phone", e)
            floatingStep = FloatingStep.IDLE
        }
    }

    /** Leaving the foreground is the last moment the process is sure to be alive: write what is pending. */
    override fun onStop() {
        (application as RafiqApplication).flushTasbeeh()
        super.onStop()
    }
}

private const val FLOATING_STEP = "floating_step"

/** One case per screen: a new screen adds a case instead of another flag next to the existing one. */
private sealed interface Destination {
    data object Shell : Destination
    data object Specimen : Destination
    data object Tasbeeh : Destination
    data object Library : Destination
    data object Reminders : Destination
    data object Prayer : Destination
}

/** Survives activity recreation, which the language switch causes on every supported version. */
private val DestinationSaver: Saver<Destination, String> = Saver(
    save = { destination ->
        when (destination) {
            Destination.Shell -> "shell"
            Destination.Specimen -> "specimen"
            Destination.Tasbeeh -> "tasbeeh"
            Destination.Library -> "library"
            Destination.Reminders -> "reminders"
            Destination.Prayer -> "prayer"
        }
    },
    restore = { name ->
        when (name) {
            "specimen" -> Destination.Specimen
            "tasbeeh" -> Destination.Tasbeeh
            "library" -> Destination.Library
            "reminders" -> Destination.Reminders
            "prayer" -> Destination.Prayer
            else -> Destination.Shell
        }
    },
)

@Composable
private fun Root(notificationsAllowed: Boolean, exactAlarmsAllowed: Boolean, onStartFloatingCounter: () -> Unit) {
    var destination by rememberSaveable(stateSaver = DestinationSaver) {
        mutableStateOf<Destination>(Destination.Shell)
    }
    val library = (LocalContext.current.applicationContext as RafiqApplication).library
    when (destination) {
        Destination.Shell -> ShellScreen(
            // Read on every composition and never remembered: the switch recreates the activity, and the radios
            // must follow the locale the platform actually applied rather than the value of the first frame.
            selected = LanguageSwitcher.current(),
            onSelectLanguage = LanguageSwitcher::apply,
            onOpenSpecimen = { destination = Destination.Specimen },
            onOpenTasbeeh = { destination = Destination.Tasbeeh },
            onStartFloatingCounter = onStartFloatingCounter,
            onOpenReminders = { destination = Destination.Reminders },
            onOpenPrayer = { destination = Destination.Prayer },
            onOpenLibrary = library?.let { { destination = Destination.Library } },
        )

        Destination.Specimen -> {
            BackHandler { destination = Destination.Shell }
            SpecimenScreen(onBack = { destination = Destination.Shell })
        }

        // No back button on the screen: the system back gesture is the way out.
        Destination.Tasbeeh -> {
            BackHandler { destination = Destination.Shell }
            TasbeehScreen((LocalContext.current.applicationContext as RafiqApplication).tasbeeh)
        }

        Destination.Reminders -> {
            BackHandler { destination = Destination.Shell }
            val app = LocalContext.current.applicationContext as RafiqApplication
            RemindersRoute(app.reminders, notificationsAllowed, exactAlarmsAllowed)
        }

        Destination.Prayer -> {
            BackHandler { destination = Destination.Shell }
            PrayerRoute((LocalContext.current.applicationContext as RafiqApplication).reminders)
        }

        // As on the counter, the system back gesture is the way out. The screen handles back inside itself.
        Destination.Library -> {
            BackHandler { destination = Destination.Shell }
            // Null only if the process came back without the content it had; back still leads out.
            if (library != null) LibraryScreen(library)
        }
    }
}
