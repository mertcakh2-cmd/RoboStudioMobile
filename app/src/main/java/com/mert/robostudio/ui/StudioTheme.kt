package com.mert.robostudio.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val StudioColors = darkColorScheme(
    primary = Color(0xFFA78BFA),
    onPrimary = Color(0xFF160B2E),
    secondary = Color(0xFF67E8F9),
    background = Color(0xFF0A0D16),
    surface = Color(0xFF151A29),
    surfaceVariant = Color(0xFF20283A),
    onBackground = Color(0xFFE7EAF3),
    onSurface = Color(0xFFE7EAF3),
    onSurfaceVariant = Color(0xFFA3AEC4),
    outline = Color(0xFF34415A)
)

@Composable
fun StudioTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = StudioColors,
        content = content
    )
}
