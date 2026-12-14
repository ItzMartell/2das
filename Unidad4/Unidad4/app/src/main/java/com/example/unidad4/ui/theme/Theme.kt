package com.example.unidad4.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Colores fijos (morado) para que se vea igual que las figuras de la práctica
private val Colores = lightColorScheme(
    primary = Color(0xFF6750A4),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEADDFF),
    onPrimaryContainer = Color(0xFF21005D),
    background = Color(0xFFF7F2FA),
    surface = Color(0xFFF7F2FA),
    error = Color(0xFFC62828)
)

@Composable
fun Unidad4Theme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colores, typography = Typography, content = content)
}
