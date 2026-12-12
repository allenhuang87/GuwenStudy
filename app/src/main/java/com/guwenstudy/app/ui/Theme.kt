package com.guwenstudy.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Light, airy blue palette shared by the whole app.
private val LightColors = lightColorScheme(
    primary = Color(0xFF1565A0),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD9ECFA),
    onPrimaryContainer = Color(0xFF0D3B5C),
    secondary = Color(0xFF4A90C2),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE4F2FC),
    onSecondaryContainer = Color(0xFF17456A),
    tertiary = Color(0xFF2E7D8F),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD9F0F1),
    onTertiaryContainer = Color(0xFF0D454E),
    background = Color(0xFFF4FAFF),
    onBackground = Color(0xFF17232E),
    surface = Color(0xFFF7FBFF),
    onSurface = Color(0xFF17212B),
    surfaceVariant = Color(0xFFE8F2F9),
    onSurfaceVariant = Color(0xFF49637A),
    outline = Color(0xFF9FB7CA),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8CC6F0),
    onPrimary = Color(0xFF0B2B42),
    primaryContainer = Color(0xFF1E4A6B),
    onPrimaryContainer = Color(0xFFD6EBFA),
    secondary = Color(0xFF8FC3E0),
    secondaryContainer = Color(0x1A3E5E),
    onSecondaryContainer = Color(0xFFD7ECFA),
    tertiary = Color(0xFF7FC8D3),
    surface = Color(0xFF101C26),
    surfaceVariant = Color(0xFF1B2A35),
    background = Color(0xFF0C1720),
    onBackground = Color(0xFFE6F1F8),
    onSurface = Color(0xFFE6F1F8),
    onSurfaceVariant = Color(0xFFB7C9D6),
)

@Composable
fun GuwenTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content,
    )
}
