package com.rafiq.app

import android.os.Bundle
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

/** AppCompatActivity is required for the runtime language switch on Android 8 to 12 (0005 R11). */
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Android 15 (API 35) draws every app edge to edge whether or not it asks. Calling this keeps the same
        // behaviour on older versions and lets the screens pad for the system bars themselves.
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            RafiqTheme {
                Root()
            }
        }
    }

    /** Leaving the foreground is the last moment the process is sure to be alive: write what is pending. */
    override fun onStop() {
        (application as RafiqApplication).flushTasbeeh()
        super.onStop()
    }
}

/** One case per screen: a new screen adds a case instead of another flag next to the existing one. */
private sealed interface Destination {
    data object Shell : Destination
    data object Specimen : Destination
    data object Tasbeeh : Destination
}

/** Survives activity recreation, which the language switch causes on every supported version. */
private val DestinationSaver: Saver<Destination, String> = Saver(
    save = { destination ->
        when (destination) {
            Destination.Shell -> "shell"
            Destination.Specimen -> "specimen"
            Destination.Tasbeeh -> "tasbeeh"
        }
    },
    restore = { name ->
        when (name) {
            "specimen" -> Destination.Specimen
            "tasbeeh" -> Destination.Tasbeeh
            else -> Destination.Shell
        }
    },
)

@Composable
private fun Root() {
    var destination by rememberSaveable(stateSaver = DestinationSaver) {
        mutableStateOf<Destination>(Destination.Shell)
    }
    when (destination) {
        Destination.Shell -> ShellScreen(
            // Read on every composition and never remembered: the switch recreates the activity, and the radios
            // must follow the locale the platform actually applied rather than the value of the first frame.
            selected = LanguageSwitcher.current(),
            onSelectLanguage = LanguageSwitcher::apply,
            onOpenSpecimen = { destination = Destination.Specimen },
            onOpenTasbeeh = { destination = Destination.Tasbeeh },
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
    }
}
