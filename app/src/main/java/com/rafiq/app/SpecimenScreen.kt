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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.LayoutDirection
import com.rafiq.app.core.designsystem.RafiqTheme
import com.rafiq.app.core.domain.localizeDigits

/** Lets the screenshot test find the scrolling column. */
internal const val SPECIMEN_TEST_TAG = "specimen"

/**
 * Font specimen (plan 30.4 step 6, decision B3): the owner judges the faces on a real phone.
 * The frame (theme, colours, spacing) is provisional: design, layout and colours are not decided.
 */
@Composable
fun SpecimenScreen(onBack: () -> Unit) {
    // The app language, read from the resources in use, not from the platform default locale.
    val locales = LocalConfiguration.current.locales
    val language = if (locales.isEmpty) "" else locales[0].language

    val specimen = RafiqTheme.specimen

    Surface(modifier = Modifier.fillMaxSize(), color = RafiqTheme.colors.background) {
        Column(
            modifier = Modifier
                .safeDrawingPadding()
                .testTag(SPECIMEN_TEST_TAG)
                .verticalScroll(rememberScrollState())
                .padding(RafiqTheme.spacing.gutter),
            verticalArrangement = Arrangement.spacedBy(RafiqTheme.spacing.medium),
        ) {
            TextButton(onClick = onBack, modifier = Modifier.heightIn(min = RafiqTheme.spacing.minTouchTarget)) {
                Text(text = stringResource(R.string.back))
            }
            Text(text = stringResource(R.string.specimen_title), style = RafiqTheme.typography.titleLarge)
            Text(
                text = stringResource(R.string.specimen_note),
                style = RafiqTheme.typography.bodyMedium,
                color = RafiqTheme.colors.onSurfaceVariant,
            )

            Section(stringResource(R.string.specimen_section_arabic_plain)) {
                Sample(stringResource(R.string.sample_arabic_plain), specimen.arabicDhikr)
                Sample(stringResource(R.string.sample_arabic_plain), specimen.arabicBody)
            }
            Section(stringResource(R.string.specimen_section_arabic_diacritics)) {
                Sample(stringResource(R.string.sample_arabic_diacritics), specimen.arabicDhikr)
                Sample(stringResource(R.string.sample_arabic_diacritics), specimen.arabicBody)
            }
            Section(stringResource(R.string.specimen_section_labels)) {
                Face(R.string.specimen_face_amiri)
                Sample(stringResource(R.string.sample_arabic_diacritics), specimen.arabicLabel)
            }
            Section(stringResource(R.string.specimen_section_latin)) {
                Sample(stringResource(R.string.sample_latin), specimen.latin)
            }
            Section(stringResource(R.string.specimen_section_mixed)) {
                val mixed = localizeDigits(stringResource(R.string.sample_mixed), language)
                Face(R.string.specimen_face_amiri)
                Sample(mixed, specimen.mixedArabicFace)
                Face(R.string.specimen_face_source_serif)
                Sample(mixed, specimen.mixedLatinFace)
            }
            Section(stringResource(R.string.specimen_section_digits)) {
                val digits = stringResource(R.string.sample_digits)
                Face(R.string.specimen_digits_arabic)
                Sample(localizeDigits(digits, "ar"), specimen.arabicDhikr)
                Face(R.string.specimen_digits_english)
                Sample(localizeDigits(digits, "en"), specimen.latin)
                Face(R.string.specimen_digits_current)
                Sample(localizeDigits(digits, language), RafiqTheme.typography.bodyLarge)
            }
            Section(stringResource(R.string.specimen_section_sizes)) {
                specimen.sizeSteps.forEach { step ->
                    Text(
                        text = localizeDigits(step.size.toString(), language),
                        style = RafiqTheme.typography.labelLarge,
                        color = RafiqTheme.colors.onSurfaceVariant,
                    )
                    Sample(stringResource(R.string.sample_arabic_diacritics), step.arabic)
                    Sample(stringResource(R.string.sample_latin), step.latin)
                }
            }
            Section(stringResource(R.string.specimen_section_directions)) {
                DirectionBlock(LayoutDirection.Rtl, R.string.specimen_direction_rtl, language)
                HorizontalDivider()
                DirectionBlock(LayoutDirection.Ltr, R.string.specimen_direction_ltr, language)
            }
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(RafiqTheme.spacing.small)) {
        Text(text = title, style = RafiqTheme.typography.labelLarge, color = RafiqTheme.colors.secondary)
        content()
    }
}

@Composable
private fun Face(name: Int) {
    Text(
        text = stringResource(name),
        style = RafiqTheme.typography.bodyMedium,
        color = RafiqTheme.colors.onSurfaceVariant,
    )
}

@Composable
private fun Sample(text: String, style: TextStyle) {
    Text(text = text, style = style, modifier = Modifier.fillMaxWidth())
}

/** The same content laid out in one direction, whatever the app language is. */
@Composable
private fun DirectionBlock(direction: LayoutDirection, name: Int, language: String) {
    CompositionLocalProvider(LocalLayoutDirection provides direction) {
        Column(verticalArrangement = Arrangement.spacedBy(RafiqTheme.spacing.small)) {
            Face(name)
            // Start and end swap sides with the direction.
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = localizeDigits("1", language), style = RafiqTheme.typography.bodyLarge)
                Text(text = localizeDigits("2", language), style = RafiqTheme.typography.bodyLarge)
                Text(text = localizeDigits("3", language), style = RafiqTheme.typography.bodyLarge)
            }
            Sample(localizeDigits(stringResource(R.string.sample_mixed), language), RafiqTheme.specimen.mixedArabicFace)
        }
    }
}
