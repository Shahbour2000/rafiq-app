package com.rafiq.app.core.designsystem

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

/**
 * Typography tokens per script so both languages look equally considered (plan section 16):
 * body starts at 18sp in Arabic and 16sp in English, with script-specific line heights.
 *
 * Each role has a secondary step below it. Material maps bodyLarge/bodyMedium and titleLarge/titleMedium to
 * different roles, so handing both members of a pair the same style flattened the hierarchy: the app name and
 * the "Language" heading used to render at exactly the same size.
 */
data class ScriptTypography(
    val body: TextStyle,
    val bodySecondary: TextStyle,
    val title: TextStyle,
    val titleSecondary: TextStyle,
    val label: TextStyle,
)

object RafiqTypography {
    val arabicBodySize: TextUnit = 18.sp
    val arabicBodyLineHeight: TextUnit = 30.sp
    val latinBodySize: TextUnit = 16.sp
    val latinBodyLineHeight: TextUnit = 24.sp

    val arabic = ScriptTypography(
        body = TextStyle(fontFamily = RafiqFonts.interfaceArabic, fontSize = arabicBodySize, lineHeight = arabicBodyLineHeight),
        bodySecondary = TextStyle(fontFamily = RafiqFonts.interfaceArabic, fontSize = 16.sp, lineHeight = 26.sp),
        title = TextStyle(fontFamily = RafiqFonts.interfaceArabic, fontSize = 24.sp, lineHeight = 36.sp, fontWeight = FontWeight.Medium),
        titleSecondary = TextStyle(fontFamily = RafiqFonts.interfaceArabic, fontSize = 20.sp, lineHeight = 30.sp, fontWeight = FontWeight.Medium),
        label = TextStyle(fontFamily = RafiqFonts.interfaceArabic, fontSize = 16.sp, lineHeight = 26.sp, fontWeight = FontWeight.Medium),
    )

    val latin = ScriptTypography(
        body = TextStyle(fontFamily = RafiqFonts.interfaceLatin, fontSize = latinBodySize, lineHeight = latinBodyLineHeight),
        bodySecondary = TextStyle(fontFamily = RafiqFonts.interfaceLatin, fontSize = 14.sp, lineHeight = 21.sp),
        title = TextStyle(fontFamily = RafiqFonts.interfaceLatin, fontSize = 22.sp, lineHeight = 30.sp, fontWeight = FontWeight.Medium),
        titleSecondary = TextStyle(fontFamily = RafiqFonts.interfaceLatin, fontSize = 18.sp, lineHeight = 26.sp, fontWeight = FontWeight.Medium),
        label = TextStyle(fontFamily = RafiqFonts.interfaceLatin, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
    )

    fun materialTypography(script: ScriptTypography): Typography = Typography(
        // The counter's number. Material's own display size, so no size is invented here; only the face changes,
        // and the line height is left to the font because Amiri is taller than the platform face.
        displayLarge = Typography().displayLarge.copy(
            fontFamily = script.body.fontFamily,
            lineHeight = TextUnit.Unspecified,
        ),
        titleLarge = script.title,
        titleMedium = script.titleSecondary,
        bodyLarge = script.body,
        bodyMedium = script.bodySecondary,
        labelLarge = script.label,
    )
}
