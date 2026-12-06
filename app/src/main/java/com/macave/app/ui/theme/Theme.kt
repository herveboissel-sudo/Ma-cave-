package com.macave.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = WineRed,
    onPrimary = Cream,
    primaryContainer = Color(0xFFF2DFF7),
    onPrimaryContainer = WineRedDark,
    secondary = Gold,
    background = Cream,
    surface = Cream,
    onBackground = Charcoal,
    onSurface = Charcoal
)

private val DarkColors = darkColorScheme(
    primary = WineRed,
    onPrimary = Cream,
    secondary = Gold
)

@Composable
fun MaCaveTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
