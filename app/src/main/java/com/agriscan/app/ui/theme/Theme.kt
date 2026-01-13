package com.agriscan.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// AgriScan Color Palette
private val Primary = Color(0xFF22C55E)
private val PrimaryDark = Color(0xFF16A34A)
private val PrimaryLight = Color(0xFF4ADE80)
private val Secondary = Color(0xFF84CC16)
private val Background = Color(0xFFFAFAFA)
private val Surface = Color(0xFFFFFFFF)
private val Error = Color(0xFFEF4444)
private val OnPrimary = Color(0xFFFFFFFF)
private val OnSecondary = Color(0xFF1A1A1A)
private val OnBackground = Color(0xFF1A1A1A)
private val OnSurface = Color(0xFF1A1A1A)
private val OnError = Color(0xFFFFFFFF)

private val AgriScanLightColorScheme = lightColorScheme(
    primary = Primary,
    onPrimary = OnPrimary,
    primaryContainer = PrimaryLight,
    secondary = Secondary,
    onSecondary = OnSecondary,
    background = Background,
    onBackground = OnBackground,
    surface = Surface,
    onSurface = OnSurface,
    error = Error,
    onError = OnError
)

@Composable
fun AgriScanTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AgriScanLightColorScheme,
        typography = Typography,
        content = content
    )
}




