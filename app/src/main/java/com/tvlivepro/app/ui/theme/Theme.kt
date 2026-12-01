package com.tvlivepro.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BgCanvas = Color(0xFF0B0F17)
val SurfaceCard = Color(0xFF121826)
val SurfaceElevated = Color(0xFF1A2234)
val SkyAccent = Color(0xFF0EA5E9)
val TextPrimary = Color(0xFFF8FAFC)
val TextMuted = Color(0xFF94A3B8)

private val DarkPalette = darkColorScheme(
    primary = SkyAccent,
    background = BgCanvas,
    surface = SurfaceCard,
    onPrimary = Color(0xFF020617),
    onBackground = TextPrimary,
    onSurface = TextPrimary
)

@Composable
fun TVLiveProTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = DarkPalette, content = content)
}
