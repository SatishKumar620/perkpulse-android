package com.codeera.perkpulse.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.codeera.perkpulse.data.model.ThemeMode

@Immutable
data class PerkPulseColors(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val outline: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val primary: Color,
    val secondary: Color,
    val amber: Color,
    val cyan: Color,
    val danger: Color,
    val cardGradientStart: Color,
    val cardGradientEnd: Color,
    val voucherGradientStart: Color,
    val voucherGradientEnd: Color
)

private val LightPalette = PerkPulseColors(
    isDark = false,
    background = Color(0xFFFFFFFF),
    surface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFFEEF2F8),
    outline = Color(0xFFD8E0EE),
    textPrimary = Color(0xFF0F172A),
    textSecondary = Color(0xFF475569),
    primary = Color(0xFF4F46E5),
    secondary = Color(0xFF059669),
    amber = Color(0xFFD97706),
    cyan = Color(0xFF0284C7),
    danger = Color(0xFFDC2626),
    cardGradientStart = Color(0xFFEEF2FF),
    cardGradientEnd = Color(0xFFF8FAFC),
    voucherGradientStart = Color(0xFFECFDF5),
    voucherGradientEnd = Color(0xFFF8FAFC)
)

private val DarkPalette = PerkPulseColors(
    isDark = true,
    background = Color(0xFF0B1020),
    surface = Color(0xFF141B30),
    surfaceVariant = Color(0xFF1E2846),
    outline = Color(0xFF2A3556),
    textPrimary = Color(0xFFF8FAFC),
    textSecondary = Color(0xFF94A3B8),
    primary = Color(0xFF6C63FF),
    secondary = Color(0xFF22C55E),
    amber = Color(0xFFF59E0B),
    cyan = Color(0xFF38BDF8),
    danger = Color(0xFFEF4444),
    cardGradientStart = Color(0xFF231F42),
    cardGradientEnd = Color(0xFF141B30),
    voucherGradientStart = Color(0xFF122C26),
    voucherGradientEnd = Color(0xFF141B30)
)

private val LocalPerkPulseColors = staticCompositionLocalOf { LightPalette }

object PerkTheme {
    val colors: PerkPulseColors
        @Composable
        @ReadOnlyComposable
        get() = LocalPerkPulseColors.current
}

// Larger, crisp, professional typography scale for comfortable mobile reading
val PerkPulseTypography = Typography(
    headlineLarge = TextStyle(fontSize = 30.sp, lineHeight = 36.sp, fontWeight = FontWeight.ExtraBold),
    headlineMedium = TextStyle(fontSize = 26.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 21.sp, lineHeight = 27.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold),
    titleSmall = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Normal),
    bodyMedium = TextStyle(fontSize = 15.sp, lineHeight = 22.sp, fontWeight = FontWeight.Normal),
    bodySmall = TextStyle(fontSize = 13.5.sp, lineHeight = 19.sp, fontWeight = FontWeight.Normal),
    labelLarge = TextStyle(fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontSize = 13.5.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium),
    labelSmall = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium)
)

// Backwards-compatible aliases referencing semantic defaults where needed
val PpBackground = Color(0xFFFFFFFF)
val PpSurface = Color(0xFFF8FAFC)
val PpSurfaceVariant = Color(0xFFEEF2F8)
val PpPrimary = Color(0xFF4F46E5)
val PpSecondary = Color(0xFF059669)
val PpAccentAmber = Color(0xFFD97706)
val PpAccentCyan = Color(0xFF0284C7)
val PpDanger = Color(0xFFDC2626)
val PpTextSecondary = Color(0xFF475569)
val PpOutline = Color(0xFFD8E0EE)

@Composable
fun PerkPulseTheme(
    themeMode: ThemeMode = ThemeMode.LIGHT,
    emeraldThemeUnlockedAndEquipped: Boolean = false,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val base = if (useDark) DarkPalette else LightPalette
    val effectivePrimary = if (emeraldThemeUnlockedAndEquipped) base.secondary else base.primary
    val palette = base.copy(primary = effectivePrimary)

    val colorScheme = if (useDark) {
        darkColorScheme(
            primary = effectivePrimary,
            onPrimary = Color.White,
            secondary = palette.secondary,
            onSecondary = Color(0xFF052E16),
            tertiary = palette.amber,
            background = palette.background,
            onBackground = palette.textPrimary,
            surface = palette.surface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.surfaceVariant,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.outline,
            error = palette.danger,
            onError = Color.White
        )
    } else {
        lightColorScheme(
            primary = effectivePrimary,
            onPrimary = Color.White,
            secondary = palette.secondary,
            onSecondary = Color.White,
            tertiary = palette.amber,
            background = palette.background,
            onBackground = palette.textPrimary,
            surface = palette.surface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.surfaceVariant,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.outline,
            error = palette.danger,
            onError = Color.White
        )
    }

    CompositionLocalProvider(LocalPerkPulseColors provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PerkPulseTypography,
            content = content
        )
    }
}
