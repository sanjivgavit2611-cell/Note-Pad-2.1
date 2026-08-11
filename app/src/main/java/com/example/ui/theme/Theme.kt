package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val GlassDarkColorScheme = darkColorScheme(
    primary = Color(0xFFD3E3FD),
    secondary = Color(0xFFEADDFF),
    tertiary = Color(0xFFF8D7DA),
    background = GlassDarkCanvasStart,
    surface = Color(0x22FFFFFF),
    onPrimary = Color(0xFF00325A),
    onBackground = TextPrimaryDark,
    onSurface = TextPrimaryDark
)

private val GlassLightColorScheme = lightColorScheme(
    primary = Color(0xFF0061A4),
    secondary = Color(0xFF6750A4),
    tertiary = Color(0xFF984061),
    background = GlassLightCanvasStart,
    surface = Color(0xFFF3EDF7),
    onPrimary = Color.White,
    onBackground = TextPrimaryLight,
    onSurface = TextPrimaryLight
)

@Composable
fun GlassNotepadTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) GlassDarkColorScheme else GlassLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

