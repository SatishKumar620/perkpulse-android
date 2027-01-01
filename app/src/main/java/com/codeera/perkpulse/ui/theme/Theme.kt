package com.codeera.perkpulse.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val PpBackground = Color(0xFF0B1020)
val PpSurface = Color(0xFF141B30)
val PpSurfaceVariant = Color(0xFF1E2846)
val PpPrimary = Color(0xFF6C63FF)
val PpPrimaryLight = Color(0xFF918AFF)
val PpSecondary = Color(0xFF22C55E)
val PpAccentAmber = Color(0xFFF59E0B)
val PpAccentCyan = Color(0xFF38BDF8)
val PpDanger = Color(0xFFEF4444)
val PpTextPrimary = Color(0xFFF8FAFC)
val PpTextSecondary = Color(0xFF94A3B8)
val PpOutline = Color(0xFF2A3556)

private fun buildColorScheme(primaryOverride: Color) = darkColorScheme(
    primary = primaryOverride,
    onPrimary = Color.White,
    secondary = PpSecondary,
    onSecondary = Color(0xFF052E16),
    tertiary = PpAccentAmber,
    background = PpBackground,
    onBackground = PpTextPrimary,
    surface = PpSurface,
    onSurface = PpTextPrimary,
    surfaceVariant = PpSurfaceVariant,
    onSurfaceVariant = PpTextSecondary,
    outline = PpOutline,
    error = PpDanger,
    onError = Color.White
)

@Composable
fun PerkPulseTheme(
    emeraldThemeUnlockedAndEquipped: Boolean = false,
    content: @Composable () -> Unit
) {
    val primary = if (emeraldThemeUnlockedAndEquipped) PpSecondary else PpPrimary
    MaterialTheme(
        colorScheme = buildColorScheme(primary),
        content = content
    )
}
