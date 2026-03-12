package com.antigravity.contactqrhub.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF005F73),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFB7EDF4),
    onPrimaryContainer = Color(0xFF001F26),
    secondary = Color(0xFF0A9396),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFB6F1F2),
    onSecondaryContainer = Color(0xFF001F20),
    background = Color(0xFFF7F7F2),
    onBackground = Color(0xFF161715),
    surface = Color(0xFFFFFCF4),
    onSurface = Color(0xFF161715),
    surfaceVariant = Color(0xFFE1E7E2),
    onSurfaceVariant = Color(0xFF434844)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF7ADBE8),
    onPrimary = Color(0xFF003640),
    primaryContainer = Color(0xFF004C5C),
    onPrimaryContainer = Color(0xFFB7EDF4),
    secondary = Color(0xFF7AD4D6),
    onSecondary = Color(0xFF003738),
    secondaryContainer = Color(0xFF005153),
    onSecondaryContainer = Color(0xFFB6F1F2),
    background = Color(0xFF111413),
    onBackground = Color(0xFFE2E3DE),
    surface = Color(0xFF181C1A),
    onSurface = Color(0xFFE2E3DE),
    surfaceVariant = Color(0xFF434844),
    onSurfaceVariant = Color(0xFFC3C8C3)
)

@Composable
fun ContactQRHubTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        content = content
    )
}
