package com.rafiq.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.sp
import com.rafiq.app.core.designsystem.RafiqFonts
import com.rafiq.app.core.designsystem.RafiqSpacing

// Built once at class load. A TextStyle created inside the composition is allocated again on every recomposition,
// and this screen has eleven of them.
private val ArabicDhikrStyle = TextStyle(
    fontFamily = RafiqFonts.dhikrArabic,
    fontSize = 28.sp,
    lineHeight = 52.sp,
    textDirection = TextDirection.Rtl,
)

private val ArabicInterfaceStyle = TextStyle(
    fontFamily = RafiqFonts.interfaceArabic,
    fontSize = 18.sp,
    lineHeight = 30.sp,
    textDirection = TextDirection.Rtl,
)

private val ArabicSizeStyles: List<TextStyle> = listOf(14, 18, 22, 28, 36).map { size ->
    TextStyle(
        fontFamily = RafiqFonts.dhikrArabic,
        fontSize = size.sp,
        lineHeight = (size * 1.8f).sp,
        textDirection = TextDirection.Rtl,
    )
}

/** Font specimen (plan 30.4 step 6, decision B3): the owner judges Arabic rendering on a real phone. */
@Composable
fun SpecimenScreen(onBack: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .safeDrawingPadding()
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
                Text(stringResource(R.string.sample_arabic_plain), style = ArabicDhikrStyle, modifier = Modifier.fillMaxWidth())
                Text(stringResource(R.string.sample_arabic_plain), style = ArabicInterfaceStyle, modifier = Modifier.fillMaxWidth())
            }
            Section(stringResource(R.string.specimen_section_arabic_diacritics)) {
                Text(stringResource(R.string.sample_arabic_diacritics), style = ArabicDhikrStyle, modifier = Modifier.fillMaxWidth())
                Text(stringResource(R.string.sample_arabic_diacritics), style = ArabicInterfaceStyle, modifier = Modifier.fillMaxWidth())
            }
            Section(stringResource(R.string.specimen_section_mixed)) {
                Text(stringResource(R.string.sample_mixed), style = MaterialTheme.typography.bodyLarge)
            }
            Section(stringResource(R.string.specimen_section_digits)) {
                Text(stringResource(R.string.sample_digits), style = MaterialTheme.typography.bodyLarge)
            }
            Section(stringResource(R.string.specimen_section_latin)) {
                Text(stringResource(R.string.sample_latin), style = MaterialTheme.typography.bodyLarge)
            }
            Section(stringResource(R.string.specimen_section_sizes)) {
                for (style in ArabicSizeStyles) {
                    Text(
                        text = stringResource(R.string.sample_arabic_diacritics),
                        style = style,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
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
