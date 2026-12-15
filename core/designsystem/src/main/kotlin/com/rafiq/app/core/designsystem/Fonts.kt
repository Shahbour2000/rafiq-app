package com.rafiq.app.core.designsystem

import androidx.compose.ui.text.font.FontFamily

/**
 * The only place that names font families (plan sections 5 and 16).
 * Phase 0 uses platform families: the candidate fonts (IBM Plex Sans Arabic, IBM Plex Sans, Amiri,
 * Amiri Quran, Noto fallbacks) are bundled after their licence files are confirmed, see
 * docs/FONT_SPECIMEN.md. Replacing a family is an edit in this file only.
 */
object RafiqFonts {
    val interfaceArabic: FontFamily = FontFamily.SansSerif
    val interfaceLatin: FontFamily = FontFamily.SansSerif
    val dhikrArabic: FontFamily = FontFamily.Serif
}
