package com.rafiq.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.rafiq.app.core.designsystem.RafiqTheme
import com.rafiq.app.core.domain.LanguageChoice

/**
 * The themed empty shell of Phase 0: name, status, language switch and the way to the font specimen.
 * The selected language arrives as a parameter, so this screen never reads the global store itself (0005 R11).
 */
@Composable
fun ShellScreen(
    selected: LanguageChoice,
    onSelectLanguage: (LanguageChoice) -> Unit,
    onOpenSpecimen: () -> Unit,
    onOpenTasbeeh: () -> Unit,
    onStartFloatingCounter: () -> Unit,
    onOpenReminders: () -> Unit,
    onOpenPrayer: () -> Unit,
    onOpenLibrary: (() -> Unit)?,
) {
    Surface(modifier = Modifier.fillMaxSize(), color = RafiqTheme.colors.background) {
        Column(
            modifier = Modifier
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(RafiqTheme.spacing.gutter),
            verticalArrangement = Arrangement.spacedBy(RafiqTheme.spacing.medium),
        ) {
            Text(text = stringResource(R.string.app_name), style = RafiqTheme.typography.titleLarge)
            Text(text = stringResource(R.string.shell_tagline), style = RafiqTheme.typography.bodyLarge)
            Text(
                text = stringResource(R.string.shell_status),
                style = RafiqTheme.typography.bodyMedium,
                color = RafiqTheme.colors.onSurfaceVariant,
            )

            Text(text = stringResource(R.string.language_title), style = RafiqTheme.typography.titleMedium)
            // selectableGroup is what makes TalkBack announce "1 of 3" for the three radio buttons.
            Column(
                modifier = Modifier.selectableGroup(),
                verticalArrangement = Arrangement.spacedBy(RafiqTheme.spacing.medium),
            ) {
                LanguageOption(
                    label = stringResource(R.string.language_system),
                    selected = selected == LanguageChoice.SYSTEM,
                    onSelect = { onSelectLanguage(LanguageChoice.SYSTEM) },
                )
                LanguageOption(
                    label = stringResource(R.string.language_arabic_name),
                    selected = selected == LanguageChoice.ARABIC,
                    onSelect = { onSelectLanguage(LanguageChoice.ARABIC) },
                )
                LanguageOption(
                    label = stringResource(R.string.language_english_name),
                    selected = selected == LanguageChoice.ENGLISH,
                    onSelect = { onSelectLanguage(LanguageChoice.ENGLISH) },
                )
            }

            Button(
                onClick = onOpenTasbeeh,
                shape = RafiqTheme.shapes.interactive,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = RafiqTheme.spacing.minTouchTarget),
            ) {
                Text(text = stringResource(R.string.tasbeeh_title))
            }

            // Shown only when there is content to open: an empty library would be a dead end.
            if (onOpenLibrary != null) {
                Button(
                    onClick = onOpenLibrary,
                    shape = RafiqTheme.shapes.interactive,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = RafiqTheme.spacing.minTouchTarget)
                        .testTag(LIBRARY_OPEN_TAG),
                ) {
                    Text(text = stringResource(R.string.library_title))
                }
            }

            // Here and not on the counter screen, which stays one number and one button.
            Button(
                onClick = onStartFloatingCounter,
                shape = RafiqTheme.shapes.interactive,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = RafiqTheme.spacing.minTouchTarget),
            ) {
                Text(text = stringResource(R.string.floating_counter))
            }

            Button(
                onClick = onOpenReminders,
                shape = RafiqTheme.shapes.interactive,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = RafiqTheme.spacing.minTouchTarget),
            ) {
                Text(text = stringResource(R.string.reminder_channel))
            }

            Button(
                onClick = onOpenPrayer,
                shape = RafiqTheme.shapes.interactive,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = RafiqTheme.spacing.minTouchTarget),
            ) {
                Text(text = stringResource(R.string.prayer_title))
            }

            Button(
                onClick = onOpenSpecimen,
                shape = RafiqTheme.shapes.interactive,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = RafiqTheme.spacing.minTouchTarget),
            ) {
                Text(text = stringResource(R.string.open_specimen))
            }
        }
    }
}

@Composable
private fun LanguageOption(label: String, selected: Boolean, onSelect: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = RafiqTheme.spacing.minTouchTarget)
            .selectable(selected = selected, onClick = onSelect, role = Role.RadioButton),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RafiqTheme.spacing.small),
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(text = label, style = RafiqTheme.typography.bodyLarge)
    }
}
