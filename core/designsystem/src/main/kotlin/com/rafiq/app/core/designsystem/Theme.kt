package com.rafiq.app.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.TextStyle

private val LightColors = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    secondary = LightSecondary,
    background = LightBackground,
    onBackground = LightText,
    surface = LightSurface,
    onSurface = LightText,
    onSurfaceVariant = LightTextMuted,
    outlineVariant = LightOutlineVariant,
    error = LightError,
)

private val DarkColors = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    secondary = DarkSecondary,
    background = DarkBackground,
    onBackground = DarkText,
    surface = DarkSurface,
    onSurface = DarkText,
    onSurfaceVariant = DarkTextMuted,
    outlineVariant = DarkOutlineVariant,
    error = DarkError,
)

private fun materialTypography(script: ScriptTypography): Typography = Typography(
    displayLarge = counterStyle(Typography().displayLarge, script),
    titleLarge = script.title,
    titleMedium = script.titleSecondary,
    bodyLarge = script.body,
    bodyMedium = script.bodySecondary,
    labelLarge = script.label,
)

private val LocalSpacing = staticCompositionLocalOf { Spacing }
private val LocalShapes = staticCompositionLocalOf { Shapes }

/**
 * What a screen asks instead of writing a value: `RafiqTheme.colors`, `.typography`, `.spacing`, `.shapes`.
 * Valid inside the [RafiqTheme] composable of the same name.
 */
object RafiqTheme {
    val colors: ColorScheme
        @Composable @ReadOnlyComposable
        get() = MaterialTheme.colorScheme

    val typography: Typography
        @Composable @ReadOnlyComposable
        get() = MaterialTheme.typography

    val spacing: RafiqSpacing
        @Composable @ReadOnlyComposable
        get() = LocalSpacing.current

    val shapes: RafiqShapes
        @Composable @ReadOnlyComposable
        get() = LocalShapes.current

    /** A religious text in Arabic: Amiri, right to left, whatever the app language is (plan 5 and 9). */
    val arabicText: TextStyle
        get() = Specimen.arabicDhikr

    /** Both scripts at once, for the font specimen only. */
    val specimen: SpecimenTypography
        get() = Specimen
}

@Composable
fun RafiqTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    // Keyed on the language string, not on the Configuration: any configuration change (rotation, keyboard,
    // dark mode) recreates LocalConfiguration, and rebuilding the whole Typography for each of them is waste.
    // The list is checked for empty before it is indexed.
    val locales = LocalConfiguration.current.locales
    val language = if (locales.isEmpty) "" else locales[0].language
    val typography = remember(language) {
        materialTypography(if (language == "ar") ArabicTypography else LatinTypography)
    }
    CompositionLocalProvider(LocalSpacing provides Spacing, LocalShapes provides Shapes) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = typography,
            content = content,
        )
    }
}
