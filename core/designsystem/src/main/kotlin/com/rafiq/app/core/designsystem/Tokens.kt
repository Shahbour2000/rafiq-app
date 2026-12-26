@file:OptIn(ExperimentalTextApi::class)

package com.rafiq.app.core.designsystem

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/*
 * The single source of design values (plan section 16, docs/DECISIONS/0016): every colour, every font size with
 * its line height and weight, the spacing scale, the shape and the two faces. A value that changes here changes
 * everywhere; a value that is missing is added here, never written in a screen. tools/check_design_tokens.py
 * fails the build otherwise, and also fails if a literal appears in this module outside this file.
 *
 * Raw tokens are internal: screens ask RafiqTheme (Theme.kt), they cannot import these.
 */

// ---- Colours ---------------------------------------------------------------------------------------------
// One line per colour: tools/check_contrast.py reads them.
// LightSecondary is darkened from #8A6D3B (4.42:1, fails for small text) to #826633 (4.91:1 on background);
// provisional until the mockup review (A-0.3), recorded in docs/DECISIONS/0006.

internal val LightBackground = Color(0xFFF7F4EE)
internal val LightSurface = Color(0xFFFFFFFF)
internal val LightPrimary = Color(0xFF2F5D50)
internal val LightSecondary = Color(0xFF826633)
internal val LightText = Color(0xFF1F2A27)
internal val LightTextMuted = Color(0xFF5B6862)
internal val LightError = Color(0xFFA23B3B)

internal val DarkBackground = Color(0xFF121917)
internal val DarkSurface = Color(0xFF1B2421)
internal val DarkPrimary = Color(0xFF7FB5A3)
internal val DarkSecondary = Color(0xFFC9A96A)
internal val DarkText = Color(0xFFE8EEEB)
internal val DarkTextMuted = Color(0xFFA3B0AA)
internal val DarkError = Color(0xFFE08A8A)

// Text colour on a filled primary surface (white on light primary, 7.49:1; dark background on dark primary).
internal val LightOnPrimary = Color(0xFFFFFFFF)
internal val DarkOnPrimary = Color(0xFF121917)

// Divider lines. These are the Material baseline values the dividers already rendered with; named here so no
// colour on screen comes from outside this file. Decorative only, so no contrast rule applies.
internal val LightOutlineVariant = Color(0xFFCAC4D0)
internal val DarkOutlineVariant = Color(0xFF49454F)

// ---- Faces -----------------------------------------------------------------------------------------------
// Decision B3 is signed off (docs/DECISIONS/0010, 2026-12-23): Amiri (Naskh) for all Arabic, body, titles,
// adhkar and the small Arabic labels, and Source Serif 4 for Latin.

/** Amiri has no Medium file, so a Medium request renders its Regular. */
private val Amiri = FontFamily(
    Font(R.font.amiri_regular, FontWeight.Normal),
    Font(R.font.amiri_bold, FontWeight.Bold),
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

// ---- Type ------------------------------------------------------------------------------------------------

private fun arabic(size: TextUnit, lineHeight: TextUnit, weight: FontWeight = FontWeight.Normal) =
    TextStyle(fontFamily = Amiri, fontSize = size, lineHeight = lineHeight, fontWeight = weight)

private fun latin(size: TextUnit, lineHeight: TextUnit, weight: FontWeight = FontWeight.Normal) =
    TextStyle(fontFamily = SourceSerif, fontSize = size, lineHeight = lineHeight, fontWeight = weight)

/**
 * Typography tokens per script so both languages look equally considered (plan section 16):
 * body starts at 18sp in Arabic and 16sp in English, with script-specific line heights.
 *
 * Each role has a secondary step below it. Material maps bodyLarge/bodyMedium and titleLarge/titleMedium to
 * different roles, so handing both members of a pair the same style flattened the hierarchy: the app name and
 * the "Language" heading used to render at exactly the same size.
 */
internal data class ScriptTypography(
    val body: TextStyle,
    val bodySecondary: TextStyle,
    val title: TextStyle,
    val titleSecondary: TextStyle,
    val label: TextStyle,
)

internal val ArabicTypography = ScriptTypography(
    body = arabic(18.sp, 30.sp),
    bodySecondary = arabic(16.sp, 26.sp),
    title = arabic(24.sp, 36.sp, FontWeight.Medium),
    titleSecondary = arabic(20.sp, 30.sp, FontWeight.Medium),
    label = arabic(16.sp, 26.sp, FontWeight.Medium),
)

internal val LatinTypography = ScriptTypography(
    body = latin(16.sp, 24.sp),
    bodySecondary = latin(14.sp, 21.sp),
    title = latin(22.sp, 30.sp, FontWeight.Medium),
    titleSecondary = latin(18.sp, 26.sp, FontWeight.Medium),
    label = latin(14.sp, 20.sp, FontWeight.Medium),
)

/**
 * The counter's number: Material's displayLarge in the face of the current script. The size and weight are
 * Material's own. The line height is left to the font because Amiri is taller than the platform face.
 */
internal fun counterStyle(base: TextStyle, script: ScriptTypography) = base.copy(
    fontFamily = script.body.fontFamily,
    fontSize = 57.sp,
    lineHeight = TextUnit.Unspecified,
    fontWeight = FontWeight.Normal,
)

// ---- Font specimen ---------------------------------------------------------------------------------------
// The specimen screen compares faces side by side, so it needs both scripts at once, whatever the app
// language is, and fixed directions.

/** One row of the size ladder: the number shown to the reader and the two samples set at that size. */
@Immutable
class SpecimenSizeStep internal constructor(val size: Int, val arabic: TextStyle, val latin: TextStyle)

@Immutable
class SpecimenTypography internal constructor(
    val arabicDhikr: TextStyle,
    val arabicBody: TextStyle,
    val arabicLabel: TextStyle,
    val latin: TextStyle,
    /** No forced direction: the mixed styles follow the layout direction around them. */
    val mixedArabicFace: TextStyle,
    val mixedLatinFace: TextStyle,
    val sizeSteps: List<SpecimenSizeStep>,
)

private val SpecimenArabicDhikr = arabic(28.sp, 52.sp).copy(textDirection = TextDirection.Rtl)
private val SpecimenLatin = latin(16.sp, 24.sp).copy(textDirection = TextDirection.Ltr)

// Built once at class load. A TextStyle created inside the composition is allocated again on every recomposition.
internal val Specimen = SpecimenTypography(
    arabicDhikr = SpecimenArabicDhikr,
    arabicBody = arabic(18.sp, 30.sp).copy(textDirection = TextDirection.Rtl),
    arabicLabel = arabic(16.sp, 26.sp).copy(textDirection = TextDirection.Rtl),
    latin = SpecimenLatin,
    mixedArabicFace = arabic(18.sp, 30.sp),
    mixedLatinFace = latin(16.sp, 26.sp),
    sizeSteps = listOf(14, 18, 22, 28, 36).map { size ->
        SpecimenSizeStep(
            size = size,
            arabic = SpecimenArabicDhikr.copy(fontSize = size.sp, lineHeight = (size * 1.8f).sp),
            latin = SpecimenLatin.copy(fontSize = size.sp, lineHeight = (size * 1.5f).sp),
        )
    },
)

// ---- Spacing and shape -----------------------------------------------------------------------------------

/** 4dp grid, 16dp screen gutters (plan section 16). */
@Immutable
class RafiqSpacing internal constructor(
    val small: Dp,
    val medium: Dp,
    val large: Dp,
    val gutter: Dp,
    val minTouchTarget: Dp,
    /** The floating counter's tap area: large enough to hit without looking, small enough to leave the app under it. */
    val floatingCounter: Dp,
)

internal val Spacing = RafiqSpacing(
    small = 8.dp,
    medium = 16.dp,
    large = 24.dp,
    gutter = 16.dp,
    minTouchTarget = 48.dp,
    floatingCounter = 72.dp,
)

/** One corner radius for interactive surfaces (plan section 16). */
@Immutable
class RafiqShapes internal constructor(val interactive: Shape)

internal val Shapes = RafiqShapes(interactive = RoundedCornerShape(12.dp))
