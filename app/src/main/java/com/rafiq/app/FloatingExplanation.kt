package com.rafiq.app

import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.rafiq.app.core.designsystem.RafiqTheme

/**
 * Shown once per tap on the floating counter while the overlay is not allowed, before Android's settings open.
 * The buttons are Android's own OK and Cancel.
 */
@Composable
fun FloatingExplanation(onAccept: () -> Unit, onDecline: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDecline,
        confirmButton = {
            TextButton(onClick = onAccept, modifier = Modifier.heightIn(min = RafiqTheme.spacing.minTouchTarget)) {
                Text(stringResource(android.R.string.ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDecline, modifier = Modifier.heightIn(min = RafiqTheme.spacing.minTouchTarget)) {
                Text(stringResource(android.R.string.cancel))
            }
        },
        title = {
            Text(text = stringResource(R.string.floating_counter), style = RafiqTheme.typography.titleLarge)
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(RafiqTheme.spacing.medium),
            ) {
                Text(text = stringResource(R.string.floating_explain), style = RafiqTheme.typography.bodyLarge)
                // Android 15 can block the switch for an app installed from a file. No API says whether it did.
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
                    Text(
                        text = stringResource(R.string.floating_explain_restricted),
                        style = RafiqTheme.typography.bodyMedium,
                    )
                }
            }
        },
        shape = RafiqTheme.shapes.interactive,
        containerColor = RafiqTheme.colors.surface,
        titleContentColor = RafiqTheme.colors.onSurface,
        textContentColor = RafiqTheme.colors.onSurface,
    )
}
