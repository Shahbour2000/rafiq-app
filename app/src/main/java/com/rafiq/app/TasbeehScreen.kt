package com.rafiq.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.rafiq.app.core.designsystem.RafiqShapes
import com.rafiq.app.core.designsystem.RafiqSpacing
import com.rafiq.app.core.domain.localizeDigits
import com.rafiq.app.core.domain.tasbeeh.TasbeehController

const val TASBEEH_COUNT_TAG = "tasbeeh_count"
const val TASBEEH_BUTTON_TAG = "tasbeeh_button"

/** One number and one button, nothing else (owner, 2026-12-25; calm principle, docs/DECISIONS/0012). */
@Composable
fun TasbeehScreen(controller: TasbeehController) {
    var count by remember(controller) { mutableStateOf(controller.count) }
    DisposableEffect(controller) {
        controller.observe { count = it }
        onDispose {
            controller.observe(null)
            controller.flush()
        }
    }
    val locales = LocalConfiguration.current.locales
    val language = if (locales.isEmpty) "" else locales[0].language

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .safeDrawingPadding()
                .padding(RafiqSpacing.gutter),
            verticalArrangement = Arrangement.spacedBy(RafiqSpacing.medium),
        ) {
            // Number and button share the height equally, so the button is easy to hit without looking.
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                // Blank while the stored count is being read; a zero there would look like a lost count.
                Text(
                    text = count?.let { localizeDigits(it.toString(), language) }.orEmpty(),
                    style = MaterialTheme.typography.displayLarge,
                    modifier = Modifier
                        .testTag(TASBEEH_COUNT_TAG)
                        .semantics { liveRegion = LiveRegionMode.Polite },
                )
            }
            Button(
                onClick = controller::tap,
                enabled = count != null,
                shape = RafiqShapes.interactive,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag(TASBEEH_BUTTON_TAG),
            ) {
                Text(text = stringResource(R.string.tasbeeh_tap), style = MaterialTheme.typography.titleLarge)
            }
        }
    }
}
