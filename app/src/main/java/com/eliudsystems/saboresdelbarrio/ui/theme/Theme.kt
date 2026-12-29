package com.eliudsystems.saboresdelbarrio.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// Tema Material 3 basado en el prototipo claro cálido (#FFFDF9).
// Desactivamos dynamicColor para que la app SIEMPRE mantenga
// los colores de marca Sabores del Barrio en cualquier celular Android.
private val SaboresColorScheme = lightColorScheme(
    primary = BrandGreen2,
    onPrimary = CardWhite,
    secondary = BrandOrange,
    onSecondary = CardWhite,
    tertiary = WhatsAppGreen,
    onTertiary = CardWhite,
    background = AppBackground,
    onBackground = InkDark,
    surface = CardWhite,
    onSurface = InkDark,
    surfaceVariant = SoftSand,
    onSurfaceVariant = MutedInk,
    outline = LineSand,
)

@Composable
fun SaboresdelBarrioTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = SaboresColorScheme,
        typography = Typography,
        content = content,
    )
}