package com.rafiq.app.core.designsystem

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

/**
 * Typography tokens per script so both languages look equally considered (plan section 16):
 * body starts at 18sp in Arabic and 16sp in English, with script-specific line heights.
 */
data class ScriptTypography(
    val body: TextStyle,
    val title: TextStyle,
    val label: TextStyle,
)

object RafiqTypography {
    val arabicBodySize: TextUnit = 18.sp
    val arabicBodyLineHeight: TextUnit = 30.sp
    val latinBodySize: TextUnit = 16.sp
    val latinBodyLineHeight: TextUnit = 24.sp

    val arabic = ScriptTypography(
        body = TextStyle(fontFamily = RafiqFonts.interfaceArabic, fontSize = arabicBodySize, lineHeight = arabicBodyLineHeight),
        title = TextStyle(fontFamily = RafiqFonts.interfaceArabic, fontSize = 24.sp, lineHeight = 36.sp, fontWeight = FontWeight.Medium),
        label = TextStyle(fontFamily = RafiqFonts.interfaceArabic, fontSize = 16.sp, lineHeight = 26.sp, fontWeight = FontWeight.Medium),
    )

    val latin = ScriptTypography(
        body = TextStyle(fontFamily = RafiqFonts.interfaceLatin, fontSize = latinBodySize, lineHeight = latinBodyLineHeight),
        title = TextStyle(fontFamily = RafiqFonts.interfaceLatin, fontSize = 22.sp, lineHeight = 30.sp, fontWeight = FontWeight.Medium),
        label = TextStyle(fontFamily = RafiqFonts.interfaceLatin, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
    )

    fun materialTypography(script: ScriptTypography): Typography = Typography(
        bodyLarge = script.body,
        bodyMedium = script.body,
        titleLarge = script.title,
        titleMedium = script.title,
        labelLarge = script.label,
    )
}
