package com.rafiq.app.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration

private val LightColors = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    secondary = LightSecondary,
    background = LightBackground,
    onBackground = LightText,
    surface = LightSurface,
    onSurface = LightText,
    onSurfaceVariant = LightTextMuted,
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
    error = DarkError,
)

/** Typography of the script of the current app language; read it with [LocalScriptTypography]. */
val LocalScriptTypography = staticCompositionLocalOf { RafiqTypography.latin }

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
    val script = remember(language) {
        if (language == "ar") RafiqTypography.arabic else RafiqTypography.latin
    }
    CompositionLocalProvider(LocalScriptTypography provides script) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = RafiqTypography.materialTypography(script),
            content = content,
        )
    }
}
