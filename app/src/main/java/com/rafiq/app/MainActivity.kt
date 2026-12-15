package com.rafiq.app

import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.rafiq.app.core.designsystem.RafiqTheme

/** AppCompatActivity is required for the runtime language switch on Android 8 to 12 (0005 R11). */
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RafiqTheme {
                Root()
            }
        }
    }
}

@Composable
private fun Root() {
    var showSpecimen by rememberSaveable { mutableStateOf(false) }
    if (showSpecimen) {
        BackHandler { showSpecimen = false }
        SpecimenScreen(onBack = { showSpecimen = false })
    } else {
        ShellScreen(onOpenSpecimen = { showSpecimen = true })
    }
}
