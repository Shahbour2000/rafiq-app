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
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import com.rafiq.app.core.designsystem.RafiqFonts
import com.rafiq.app.core.designsystem.RafiqSpacing
import com.rafiq.app.core.domain.localizeDigits

/** Lets the screenshot test find the scrolling column. */
internal const val SPECIMEN_TEST_TAG = "specimen"

private val SpecimenSizes = listOf(14, 18, 22, 28, 36)

// Built once at class load. A TextStyle created inside the composition is allocated again on every recomposition.
private val ArabicDhikrStyle = TextStyle(
    fontFamily = RafiqFonts.dhikrArabic,
    fontSize = 28.sp,
    lineHeight = 52.sp,
    textDirection = TextDirection.Rtl,
)

private val ArabicBodyStyle = TextStyle(
    fontFamily = RafiqFonts.interfaceArabic,
    fontSize = 18.sp,
    lineHeight = 30.sp,
    textDirection = TextDirection.Rtl,
)

private val ArabicLabelStyle = TextStyle(
    fontFamily = RafiqFonts.labelArabic,
    fontSize = 16.sp,
    lineHeight = 26.sp,
    textDirection = TextDirection.Rtl,
)

private val ArabicLabelInAmiriStyle = ArabicLabelStyle.copy(fontFamily = RafiqFonts.interfaceArabic)

private val LatinStyle = TextStyle(
    fontFamily = RafiqFonts.interfaceLatin,
    fontSize = 16.sp,
    lineHeight = 24.sp,
    textDirection = TextDirection.Ltr,
)

// No forced text direction: these follow the layout direction around them.
private val MixedArabicFaceStyle = TextStyle(fontFamily = RafiqFonts.interfaceArabic, fontSize = 18.sp, lineHeight = 30.sp)

private val MixedLatinFaceStyle = TextStyle(fontFamily = RafiqFonts.interfaceLatin, fontSize = 16.sp, lineHeight = 26.sp)

private val ArabicSizeStyles: List<TextStyle> = SpecimenSizes.map { size ->
    ArabicDhikrStyle.copy(fontSize = size.sp, lineHeight = (size * 1.8f).sp)
}

private val LatinSizeStyles: List<TextStyle> = SpecimenSizes.map { size ->
    LatinStyle.copy(fontSize = size.sp, lineHeight = (size * 1.5f).sp)
}

/**
 * Font specimen (plan 30.4 step 6, decision B3): the owner judges the faces on a real phone.
 * The frame (theme, colours, spacing) is provisional: design, layout and colours are not decided.
 */
@Composable
fun SpecimenScreen(onBack: () -> Unit) {
    // The app language, read from the resources in use, not from the platform default locale.
    val locales = LocalConfiguration.current.locales
    val language = if (locales.isEmpty) "" else locales[0].language

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .safeDrawingPadding()
                .testTag(SPECIMEN_TEST_TAG)
                .verticalScroll(rememberScrollState())
                .padding(RafiqSpacing.gutter),
            verticalArrangement = Arrangement.spacedBy(RafiqSpacing.medium),
        ) {
            TextButton(onClick = onBack, modifier = Modifier.heightIn(min = RafiqSpacing.minTouchTarget)) {
                Text(text = stringResource(R.string.back))
            }
            Text(text = stringResource(R.string.specimen_title), style = MaterialTheme.typography.titleLarge)
            Text(
                text = stringResource(R.string.specimen_note),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Section(stringResource(R.string.specimen_section_arabic_plain)) {
                Sample(stringResource(R.string.sample_arabic_plain), ArabicDhikrStyle)
                Sample(stringResource(R.string.sample_arabic_plain), ArabicBodyStyle)
            }
            Section(stringResource(R.string.specimen_section_arabic_diacritics)) {
                Sample(stringResource(R.string.sample_arabic_diacritics), ArabicDhikrStyle)
                Sample(stringResource(R.string.sample_arabic_diacritics), ArabicBodyStyle)
            }
            Section(stringResource(R.string.specimen_section_labels)) {
                Face(R.string.specimen_face_plex)
                Sample(stringResource(R.string.sample_arabic_diacritics), ArabicLabelStyle)
                Face(R.string.specimen_face_amiri)
                Sample(stringResource(R.string.sample_arabic_diacritics), ArabicLabelInAmiriStyle)
            }
            Section(stringResource(R.string.specimen_section_latin)) {
                Sample(stringResource(R.string.sample_latin), LatinStyle)
            }
            Section(stringResource(R.string.specimen_section_mixed)) {
                val mixed = localizeDigits(stringResource(R.string.sample_mixed), language)
                Face(R.string.specimen_face_amiri)
                Sample(mixed, MixedArabicFaceStyle)
                Face(R.string.specimen_face_source_serif)
                Sample(mixed, MixedLatinFaceStyle)
            }
            Section(stringResource(R.string.specimen_section_digits)) {
                val digits = stringResource(R.string.sample_digits)
                Face(R.string.specimen_digits_arabic)
                Sample(localizeDigits(digits, "ar"), ArabicDhikrStyle)
                Face(R.string.specimen_digits_english)
                Sample(localizeDigits(digits, "en"), LatinStyle)
                Face(R.string.specimen_digits_current)
                Sample(localizeDigits(digits, language), MaterialTheme.typography.bodyLarge)
            }
            Section(stringResource(R.string.specimen_section_sizes)) {
                SpecimenSizes.forEachIndexed { index, size ->
                    Text(
                        text = localizeDigits(size.toString(), language),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Sample(stringResource(R.string.sample_arabic_diacritics), ArabicSizeStyles[index])
                    Sample(stringResource(R.string.sample_latin), LatinSizeStyles[index])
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
    Column(verticalArrangement = Arrangement.spacedBy(RafiqSpacing.small)) {
        Text(text = title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
        content()
    }
}

@Composable
private fun Face(name: Int) {
    Text(
        text = stringResource(name),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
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
        Column(verticalArrangement = Arrangement.spacedBy(RafiqSpacing.small)) {
            Face(name)
            // Start and end swap sides with the direction.
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = localizeDigits("1", language), style = MaterialTheme.typography.bodyLarge)
                Text(text = localizeDigits("2", language), style = MaterialTheme.typography.bodyLarge)
                Text(text = localizeDigits("3", language), style = MaterialTheme.typography.bodyLarge)
            }
            Sample(localizeDigits(stringResource(R.string.sample_mixed), language), MixedArabicFaceStyle)
        }
    }
}
