package com.rafiq.app.core.designsystem

import androidx.compose.ui.graphics.Color

// Colors from plan section 16, one line per color (tools/check_contrast.py reads this file).
// LightSecondary is darkened from #8A6D3B (4.42:1, fails for small text) to #826633 (4.91:1 on background);
// provisional until the mockup review (A-0.3), recorded in docs/DECISIONS/0006.

val LightBackground = Color(0xFFF7F4EE)
val LightSurface = Color(0xFFFFFFFF)
val LightPrimary = Color(0xFF2F5D50)
val LightSecondary = Color(0xFF826633)
val LightText = Color(0xFF1F2A27)
val LightTextMuted = Color(0xFF5B6862)
val LightError = Color(0xFFA23B3B)

val DarkBackground = Color(0xFF121917)
val DarkSurface = Color(0xFF1B2421)
val DarkPrimary = Color(0xFF7FB5A3)
val DarkSecondary = Color(0xFFC9A96A)
val DarkText = Color(0xFFE8EEEB)
val DarkTextMuted = Color(0xFFA3B0AA)
val DarkError = Color(0xFFE08A8A)

// Text color on a filled primary surface (white on light primary, 7.49:1; dark background on dark primary).
val LightOnPrimary = Color(0xFFFFFFFF)
val DarkOnPrimary = Color(0xFF121917)
