package com.eliudsystems.saboresdelbarrio.negocios.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Misma identidad de marca del prototipo UI/UX Sabores del Barrio,
// usando naranja (#FF5A1F) como acento protagonista para Negocios.
val BrandGreen = Color(0xFF073B2A)
val BrandGreen2 = Color(0xFF0A5C3F)
val BrandOrange = Color(0xFFFF5A1F)
val BrandOrange2 = Color(0xFFFF7A3D)
val WhatsAppGreen = Color(0xFF22C55E)
val WhatsAppDark = Color(0xFF128C4A)

val AppBackground = Color(0xFFFFFDF9)
val CardWhite = Color(0xFFFFFFFF)
val InkDark = Color(0xFF17211B)
val BodyInk = Color(0xFF4C574F)
val MutedInk = Color(0xFF6B766E)
val SubtleInk = Color(0xFF8A938C)
val LineSand = Color(0xFFECE5DA)
val SoftSand = Color(0xFFF4EFE6)
val SoftGreen = Color(0xFFE7F4EC)
val SoftGreenBorder = Color(0xFFC6E6D2)
val MintText = Color(0xFFCFE8D8)
val DangerRed = Color(0xFFB3261E)
val DangerBg = Color(0xFFFDECEA)
val SoftOrangeBg = Color(0xFFFFE9DF)
val SoftOrangeInk = Color(0xFFC2410C)
val SoftBlueBg = Color(0xFFE3ECFD)
val SoftBlueInk = Color(0xFF1D4ED8)
val SoftAmberBg = Color(0xFFFFF3D6)
val SoftAmberInk = Color(0xFF8A5A00)

private val NegociosColorScheme = lightColorScheme(
    primary = BrandOrange,
    onPrimary = CardWhite,
    secondary = BrandGreen2,
    onSecondary = CardWhite,
    background = AppBackground,
    onBackground = InkDark,
    surface = CardWhite,
    onSurface = InkDark,
    surfaceVariant = SoftSand,
    onSurfaceVariant = MutedInk,
    outline = LineSand,
)

@Composable
fun SaboresNegociosTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NegociosColorScheme,
        content = content,
    )
}
