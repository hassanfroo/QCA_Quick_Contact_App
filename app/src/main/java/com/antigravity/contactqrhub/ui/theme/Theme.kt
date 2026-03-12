package com.antigravity.contactqrhub.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFFA51C30),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE7C5CB),
    onPrimaryContainer = Color(0xFF3B0710),
    secondary = Color(0xFF4B4F56),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD9DADD),
    onSecondaryContainer = Color(0xFF191C20),
    background = Color(0xFFF4F1F2),
    onBackground = Color(0xFF121214),
    surface = Color(0xFFFFFBFC),
    onSurface = Color(0xFF121214),
    surfaceVariant = Color(0xFFE2D7D9),
    onSurfaceVariant = Color(0xFF494548)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFE7A8B2),
    onPrimary = Color(0xFF650F1D),
    primaryContainer = Color(0xFFA51C30),
    onPrimaryContainer = Color(0xFFFFD9DE),
    secondary = Color(0xFFBEC2C8),
    onSecondary = Color(0xFF282C31),
    secondaryContainer = Color(0xFF3A3E44),
    onSecondaryContainer = Color(0xFFF1F0F4),
    background = Color(0xFF0C0C0E),
    onBackground = Color(0xFFF0ECEE),
    surface = Color(0xFF151517),
    onSurface = Color(0xFFF0ECEE),
    surfaceVariant = Color(0xFF474144),
    onSurfaceVariant = Color(0xFFD0C3C6)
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
