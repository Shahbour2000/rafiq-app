package com.rafiq.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.rafiq.app.core.designsystem.RafiqShapes
import com.rafiq.app.core.designsystem.RafiqSpacing
import com.rafiq.app.core.domain.LanguageChoice

/** The themed empty shell of Phase 0: name, status, language switch and the way to the font specimen. */
@Composable
fun ShellScreen(onOpenSpecimen: () -> Unit) {
    val selected = remember { LanguageSwitcher.current() }
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(RafiqSpacing.gutter),
            verticalArrangement = Arrangement.spacedBy(RafiqSpacing.medium),
        ) {
            Text(text = stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge)
            Text(text = stringResource(R.string.shell_tagline), style = MaterialTheme.typography.bodyLarge)
            Text(
                text = stringResource(R.string.shell_status),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Text(text = stringResource(R.string.language_title), style = MaterialTheme.typography.titleMedium)
            LanguageOption(
                label = stringResource(R.string.language_system),
                selected = selected == LanguageChoice.SYSTEM,
                onSelect = { LanguageSwitcher.apply(LanguageChoice.SYSTEM) },
            )
            LanguageOption(
                label = stringResource(R.string.language_arabic_name),
                selected = selected == LanguageChoice.ARABIC,
                onSelect = { LanguageSwitcher.apply(LanguageChoice.ARABIC) },
            )
            LanguageOption(
                label = stringResource(R.string.language_english_name),
                selected = selected == LanguageChoice.ENGLISH,
                onSelect = { LanguageSwitcher.apply(LanguageChoice.ENGLISH) },
            )

            Button(
                onClick = onOpenSpecimen,
                shape = RafiqShapes.interactive,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = RafiqSpacing.minTouchTarget),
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
            .heightIn(min = RafiqSpacing.minTouchTarget)
            .selectable(selected = selected, onClick = onSelect, role = Role.RadioButton),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RafiqSpacing.small),
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(text = label, style = MaterialTheme.typography.bodyLarge)
    }
}
