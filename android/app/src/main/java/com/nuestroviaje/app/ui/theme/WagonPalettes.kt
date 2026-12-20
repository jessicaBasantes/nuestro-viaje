package com.nuestroviaje.app.ui.theme

import androidx.compose.ui.graphics.Color

/** Colors for one wagon. Keys match the backend's Theme choices. */
data class WagonPalette(
    val key: String,
    val label: String,
    val background: Color,
    val body: Color,
    val accent: Color,
    val text: Color,
)

object WagonPalettes {
    val all = listOf(
        WagonPalette("pastel", "Pastel suave", Color(0xFFFFF1F5), Color(0xFFF8C8DC), Color(0xFFB5838D), Color(0xFF4A3B40)),
        WagonPalette("night_sky", "Cielo nocturno", Color(0xFF141A33), Color(0xFF2C3E73), Color(0xFFF4D35E), Color(0xFFF5F3FF)),
        WagonPalette("autumn", "Otoño", Color(0xFFFFF4E6), Color(0xFFE09F3E), Color(0xFF9E2A2B), Color(0xFF3D2314)),
        WagonPalette("ocean", "Océano", Color(0xFFE8F6F8), Color(0xFF7EC8D3), Color(0xFF1D5C7A), Color(0xFF0E2F3F)),
        WagonPalette("forest", "Bosque", Color(0xFFEFF5EC), Color(0xFF8DB580), Color(0xFF3A5A40), Color(0xFF1F2E22)),
        WagonPalette("sunset", "Atardecer", Color(0xFFFFEDE1), Color(0xFFFF9F80), Color(0xFF8E3B6B), Color(0xFF3B1F2B)),
        WagonPalette("bunny", "Conejito", Color(0xFFFDF8F0), Color(0xFFE8D5C4), Color(0xFFF4A6B7), Color(0xFF4B3A33)),
    )

    fun forKey(key: String): WagonPalette = all.firstOrNull { it.key == key } ?: all.first()
}
