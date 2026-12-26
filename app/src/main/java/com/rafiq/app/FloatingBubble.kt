package com.rafiq.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.rafiq.app.core.designsystem.RafiqTheme
import com.rafiq.app.core.domain.localizeDigits
import com.rafiq.app.core.domain.tasbeeh.TasbeehController

/** What floats: the number, which counts when tapped, and a way to close it. Nothing else (calm principle). */
@Composable
fun FloatingBubble(controller: TasbeehController, onClose: () -> Unit) {
    var count by remember(controller) { mutableStateOf(controller.count) }
    DisposableEffect(controller) {
        val stopObserving = controller.observe { count = it }
        onDispose { stopObserving() }
    }
    val locales = LocalConfiguration.current.locales
    val language = if (locales.isEmpty) "" else locales[0].language
    val closeLabel = stringResource(R.string.floating_close)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(RafiqTheme.spacing.small),
    ) {
        Surface(
            onClick = controller::tap,
            enabled = count != null,
            shape = RafiqTheme.shapes.interactive,
            color = RafiqTheme.colors.primary,
            contentColor = RafiqTheme.colors.onPrimary,
        ) {
            Box(
                modifier = Modifier
                    .defaultMinSize(RafiqTheme.spacing.floatingCounter, RafiqTheme.spacing.floatingCounter)
                    .padding(RafiqTheme.spacing.small),
                contentAlignment = Alignment.Center,
            ) {
                // Blank until read, as on the counter screen: a zero would look like a lost count.
                Text(
                    text = count?.let { localizeDigits(it.toString(), language) }.orEmpty(),
                    style = RafiqTheme.typography.titleLarge,
                )
            }
        }
        Surface(
            onClick = onClose,
            shape = RafiqTheme.shapes.interactive,
            color = RafiqTheme.colors.surface,
            contentColor = RafiqTheme.colors.onSurface,
            modifier = Modifier.semantics { contentDescription = closeLabel },
        ) {
            Box(
                modifier = Modifier.defaultMinSize(
                    RafiqTheme.spacing.minTouchTarget,
                    RafiqTheme.spacing.minTouchTarget,
                ),
                contentAlignment = Alignment.Center,
            ) {
                Text(text = "✕", style = RafiqTheme.typography.titleMedium)
            }
        }
    }
}
