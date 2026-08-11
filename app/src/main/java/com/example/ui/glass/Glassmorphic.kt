package com.example.ui.glass

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.*

enum class WallpaperTheme(val title: String) {
    NATURAL_TONES("Natural Tones"),
    COSMIC_NIGHT("Cosmic Slate"),
    AURORA_TEAL("Sage & Mint"),
    FROST_LIGHT("Lavender Frost")
}

fun getGlassColorTint(colorIndex: Int, isDark: Boolean): Color {
    return when (colorIndex) {
        1 -> if (isDark) Color(0x33D3E3FD) else Color(0x66D3E3FD) // Sky Blue
        2 -> if (isDark) Color(0x33C2E7DA) else Color(0x66C2E7DA) // Sage Mint
        3 -> if (isDark) Color(0x33FFE088) else Color(0x66FFE088) // Warm Amber
        4 -> if (isDark) Color(0x33EADDFF) else Color(0x66EADDFF) // Lavender
        5 -> if (isDark) Color(0x33E8DEF8) else Color(0x66E8DEF8) // Soft Lilac
        else -> if (isDark) Color(0x22FFFFFF) else Color(0xEDF3EDF7) // Natural Container
    }
}

fun getGlassColorGlow(colorIndex: Int): Color {
    return when (colorIndex) {
        1 -> Color(0xFF0061A4)
        2 -> Color(0xFF006B5D)
        3 -> Color(0xFF7A5900)
        4 -> Color(0xFF6750A4)
        5 -> Color(0xFF825500)
        else -> Color(0xFF49454F)
    }
}

@Composable
fun GlassBackgroundCanvas(
    wallpaperTheme: WallpaperTheme = WallpaperTheme.NATURAL_TONES,
    isDark: Boolean = isSystemInDarkTheme(),
    content: @Composable BoxScope.() -> Unit
) {
    val backgroundBrush = when (wallpaperTheme) {
        WallpaperTheme.NATURAL_TONES -> if (isDark) {
            Brush.linearGradient(
                colors = listOf(
                    GlassDarkCanvasStart,
                    GlassDarkCanvasMid,
                    GlassDarkCanvasEnd
                )
            )
        } else {
            Brush.linearGradient(
                colors = listOf(
                    Color(0xFFFBF8FD),
                    Color(0xFFF3EDF7),
                    Color(0xFFE8DEF8)
                )
            )
        }
        WallpaperTheme.COSMIC_NIGHT -> Brush.linearGradient(
            colors = listOf(
                GlassDarkCanvasStart,
                GlassDarkCanvasMid,
                GlassDarkCanvasEnd
            ),
            start = Offset(0f, 0f),
            end = Offset(1000f, 1500f)
        )
        WallpaperTheme.AURORA_TEAL -> Brush.radialGradient(
            colors = listOf(
                Color(0xFF142422),
                Color(0xFF1E3834),
                Color(0xFF0F1E1B)
            )
        )
        WallpaperTheme.FROST_LIGHT -> Brush.linearGradient(
            colors = listOf(
                GlassLightCanvasStart,
                GlassLightCanvasMid,
                GlassLightCanvasEnd
            )
        )
    }

    Box(
        modifier = Modifier
            .background(backgroundBrush)
            .drawBehind {
                // Draw specular glass ambient orbs in background
                if (wallpaperTheme == WallpaperTheme.NATURAL_TONES || wallpaperTheme == WallpaperTheme.COSMIC_NIGHT) {
                    drawCircle(
                        color = Color(0x2238BDF8),
                        radius = size.width * 0.45f,
                        center = Offset(size.width * 0.2f, size.height * 0.15f)
                    )
                    drawCircle(
                        color = Color(0x1EA855F7),
                        radius = size.width * 0.55f,
                        center = Offset(size.width * 0.85f, size.height * 0.7f)
                    )
                }
            }
    ) {
        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    colorIndex: Int = 0,
    glassAlpha: Float = 0.22f,
    borderAlpha: Float = 0.4f,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val shape = RoundedCornerShape(cornerRadius)
    val baseTint = getGlassColorTint(colorIndex, isDark)
    val glowColor = getGlassColorGlow(colorIndex)

    val borderBrush = Brush.linearGradient(
        colors = listOf(
            glowColor.copy(alpha = borderAlpha),
            Color.White.copy(alpha = if (isDark) 0.15f else 0.5f),
            Color.Transparent
        ),
        start = Offset(0f, 0f),
        end = Offset(300f, 600f)
    )

    val cardModifier = modifier
        .shadow(
            elevation = 8.dp,
            shape = shape,
            clip = false,
            ambientColor = glowColor.copy(alpha = 0.2f),
            spotColor = Color.Black.copy(alpha = 0.4f)
        )
        .clip(shape)
        .background(baseTint)
        .border(
            border = BorderStroke(1.2.dp, borderBrush),
            shape = shape
        )
        .drawBehind {
            // Top highlight reflection line
            drawLine(
                color = Color.White.copy(alpha = if (isDark) 0.25f else 0.6f),
                start = Offset(cornerRadius.toPx(), 2f),
                end = Offset(size.width - cornerRadius.toPx(), 2f),
                strokeWidth = 2.5f
            )
        }
        .then(
            if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
        )

    Box(
        modifier = cardModifier,
        content = content
    )
}
