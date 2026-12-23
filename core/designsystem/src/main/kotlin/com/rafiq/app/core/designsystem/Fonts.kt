@file:OptIn(ExperimentalTextApi::class)

package com.rafiq.app.core.designsystem

import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight

private val Amiri = FontFamily(
    Font(R.font.amiri_regular, FontWeight.Normal),
    Font(R.font.amiri_bold, FontWeight.Bold),
)

private val PlexSansArabic = FontFamily(
    Font(R.font.plex_sans_arabic_regular, FontWeight.Normal),
    Font(R.font.plex_sans_arabic_bold, FontWeight.Bold),
)

/** One entry per weight used: a variable file only changes weight when the variation is set explicitly. */
private fun sourceSerif(weight: FontWeight) = Font(
    resId = R.font.source_serif_4,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
)

private val SourceSerif = FontFamily(
    sourceSerif(FontWeight.Normal),
    sourceSerif(FontWeight.Medium),
    sourceSerif(FontWeight.Bold),
)

/**
 * The only place that names font families (plan sections 5 and 16). Direction of decision B3
 * (docs/DECISIONS/0010), final sign-off pending on the owner's phone: Amiri (Naskh) for Arabic text,
 * Source Serif 4 for Latin. Small Arabic UI labels use IBM Plex Sans Arabic for legibility.
 *
 * Amiri and Plex Sans Arabic have no Medium file, so a Medium request renders their Regular.
 */
object RafiqFonts {
    val interfaceArabic: FontFamily = Amiri
    val labelArabic: FontFamily = PlexSansArabic
    val interfaceLatin: FontFamily = SourceSerif
    val dhikrArabic: FontFamily = Amiri
}
