package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.model.ThemeMode

private val TiffinLightColorScheme = lightColorScheme(
    primary = SaffronPrimary,
    onPrimary = SaffronOnPrimary,
    primaryContainer = SaffronContainer,
    onPrimaryContainer = SaffronOnContainer,
    secondary = CardamomSecondary,
    onSecondary = CardamomOnSecondary,
    secondaryContainer = CardamomContainer,
    onSecondaryContainer = CardamomOnContainer,
    tertiary = TurmericTertiary,
    onTertiary = TurmericOnTertiary,
    tertiaryContainer = TurmericContainer,
    onTertiaryContainer = TurmericOnContainer,
    background = CreamBackground,
    onBackground = EspressoOnBackground,
    surface = CreamSurface,
    onSurface = EspressoOnBackground,
    surfaceVariant = WarmParchmentSurfaceVariant,
    onSurfaceVariant = UmberOnSurfaceVariant,
    outline = WarmOutline,
    outlineVariant = WarmOutlineVariant
)

private val TiffinDarkColorScheme = darkColorScheme(
    primary = DarkSaffronPrimary,
    onPrimary = DarkSaffronOnPrimary,
    primaryContainer = DarkSaffronContainer,
    onPrimaryContainer = DarkSaffronOnContainer,
    secondary = DarkCardamomSecondary,
    onSecondary = DarkCardamomOnSecondary,
    secondaryContainer = DarkCardamomContainer,
    onSecondaryContainer = DarkCardamomOnContainer,
    tertiary = DarkTurmericTertiary,
    onTertiary = DarkTurmericOnTertiary,
    tertiaryContainer = DarkTurmericContainer,
    onTertiaryContainer = DarkTurmericOnContainer,
    background = DarkEspressoBackground,
    onBackground = DarkCreamOnBackground,
    surface = DarkEspressoSurface,
    onSurface = DarkCreamOnBackground,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant
)

private val TiffinHighContrastLightScheme = TiffinLightColorScheme.copy(
    primary = Color(0xFFAA2E00),
    onPrimary = Color.White,
    background = Color.White,
    surface = Color.White,
    onBackground = Color.Black,
    onSurface = Color.Black,
    surfaceVariant = Color(0xFFEDE4DC),
    onSurfaceVariant = Color(0xFF1A110C),
    outline = Color(0xFF2B201A)
)

private val TiffinHighContrastDarkScheme = TiffinDarkColorScheme.copy(
    primary = Color(0xFFFFB293),
    onPrimary = Color.Black,
    background = Color.Black,
    surface = Color(0xFF0E0B09),
    onBackground = Color.White,
    onSurface = Color.White,
    surfaceVariant = Color(0xFF261E19),
    onSurfaceVariant = Color(0xFFF5ECE6),
    outline = Color(0xFFE0D1C7)
)

val TiffinShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

val LocalReduceMotion = staticCompositionLocalOf { false }

@Composable
fun TiffinDashTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    highContrast: Boolean = false,
    largeText: Boolean = false,
    reduceMotion: Boolean = false,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = when {
        isDark && highContrast -> TiffinHighContrastDarkScheme
        !isDark && highContrast -> TiffinHighContrastLightScheme
        isDark -> TiffinDarkColorScheme
        else -> TiffinLightColorScheme
    }

    val typography = buildTiffinTypography(scale = if (largeText) 1.18f else 1.0f)

    CompositionLocalProvider(LocalReduceMotion provides reduceMotion) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = TiffinShapes,
            content = content
        )
    }
}
