package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.data.model.AuraThemeOption

private val DarkAuraColorScheme = darkColorScheme(
    primary = DarkAuraPrimary,
    onPrimary = Color.Black,
    secondary = DarkAuraSecondary,
    onSecondary = Color.White,
    tertiary = DarkAuraTertiary,
    background = DarkAuraBackground,
    onBackground = Color.White,
    surface = DarkAuraSurface,
    onSurface = Color.White,
    surfaceVariant = DarkAuraSurfaceVariant,
    onSurfaceVariant = Color(0xFFB3B0D6),
    primaryContainer = DarkAuraPrimary.copy(alpha = 0.22f),
    onPrimaryContainer = DarkAuraPrimary,
    secondaryContainer = DarkAuraPrimary.copy(alpha = 0.22f),
    onSecondaryContainer = DarkAuraPrimary
)

private val NeonCyberColorScheme = darkColorScheme(
    primary = NeonCyberPrimary,
    onPrimary = Color.White,
    secondary = NeonCyberSecondary,
    onSecondary = Color.Black,
    tertiary = Color(0xFFE040FB),
    background = NeonCyberBackground,
    onBackground = Color.White,
    surface = NeonCyberSurface,
    onSurface = Color.White,
    surfaceVariant = Color(0xFF2C134A),
    onSurfaceVariant = Color(0xFFE1BEE7),
    primaryContainer = NeonCyberPrimary.copy(alpha = 0.22f),
    onPrimaryContainer = NeonCyberPrimary,
    secondaryContainer = NeonCyberPrimary.copy(alpha = 0.22f),
    onSecondaryContainer = NeonCyberPrimary
)

private val MidnightOledColorScheme = darkColorScheme(
    primary = MidnightOledPrimary,
    onPrimary = Color.Black,
    secondary = MidnightOledSecondary,
    onSecondary = Color.White,
    tertiary = Color(0xFF2979FF),
    background = MidnightOledBackground,
    onBackground = Color.White,
    surface = MidnightOledSurface,
    onSurface = Color.White,
    surfaceVariant = Color(0xFF222222),
    onSurfaceVariant = Color(0xFFCCCCCC),
    primaryContainer = MidnightOledPrimary.copy(alpha = 0.22f),
    onPrimaryContainer = MidnightOledPrimary,
    secondaryContainer = MidnightOledPrimary.copy(alpha = 0.22f),
    onSecondaryContainer = MidnightOledPrimary
)

private val SunsetGlowColorScheme = darkColorScheme(
    primary = SunsetGlowPrimary,
    onPrimary = Color.Black,
    secondary = SunsetGlowSecondary,
    onSecondary = Color.White,
    tertiary = Color(0xFFFFD740),
    background = SunsetGlowBackground,
    onBackground = Color.White,
    surface = SunsetGlowSurface,
    onSurface = Color.White,
    surfaceVariant = Color(0xFF331B3D),
    onSurfaceVariant = Color(0xFFFFCC80),
    primaryContainer = SunsetGlowPrimary.copy(alpha = 0.22f),
    onPrimaryContainer = SunsetGlowPrimary,
    secondaryContainer = SunsetGlowPrimary.copy(alpha = 0.22f),
    onSecondaryContainer = SunsetGlowPrimary
)

@Composable
fun AuraPlayerTheme(
    themeOption: AuraThemeOption = AuraThemeOption.DARK_AURA,
    content: @Composable () -> Unit
) {
    val colorScheme = when (themeOption) {
        AuraThemeOption.DARK_AURA -> DarkAuraColorScheme
        AuraThemeOption.NEON_CYBER -> NeonCyberColorScheme
        AuraThemeOption.MIDNIGHT_OLED -> MidnightOledColorScheme
        AuraThemeOption.SUNSET_GLOW -> SunsetGlowColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
