package com.storepos.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8AB8FF),
    onPrimary = Color(0xFF092544),
    primaryContainer = Color(0xFF132D4F),
    onPrimaryContainer = Color(0xFFD7E9FF),
    secondary = Color(0xFF67E8F9),
    onSecondary = Color(0xFF00363E),
    background = Color(0xFF0B1016),
    surface = Color(0xFF111820),
    surfaceVariant = Color(0xFF18222D),
    onBackground = Color(0xFFF4F7FA),
    onSurface = Color(0xFFF4F7FA),
    onSurfaceVariant = Color(0xFFC0CEDC),
    outline = Color(0xFF8494A4),
    outlineVariant = Color(0xFF344454),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFFFDAD6)
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF1769E0),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD9E8FF),
    onPrimaryContainer = Color(0xFF102D53),
    secondary = Color(0xFF006879),
    onSecondary = Color.White,
    background = Color(0xFFF6F8FB),
    surface = Color.White,
    surfaceVariant = Color(0xFFEDF1F5),
    onBackground = Color(0xFF101820),
    onSurface = Color(0xFF101820),
    onSurfaceVariant = Color(0xFF465564),
    outline = Color(0xFF788694),
    outlineVariant = Color(0xFFD2D9E1),
    error = Color(0xFFB42318),
    onError = Color.White,
    errorContainer = Color(0xFFFEE4E2),
    onErrorContainer = Color(0xFF7A271A)
)

@Composable
fun StorePosTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = MotoTypography,
        content = content
    )
}
