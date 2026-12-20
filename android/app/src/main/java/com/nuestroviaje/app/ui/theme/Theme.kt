package com.nuestroviaje.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val WarmColors = lightColorScheme(
    primary = Color(0xFF9E2A2B),
    onPrimary = Color.White,
    secondary = Color(0xFFE09F3E),
    background = Color(0xFFFFF4E6),
    surface = Color(0xFFFFFBF5),
    onBackground = Color(0xFF3D2314),
    onSurface = Color(0xFF3D2314),
)

@Composable
fun NuestroViajeTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = WarmColors, content = content)
}
