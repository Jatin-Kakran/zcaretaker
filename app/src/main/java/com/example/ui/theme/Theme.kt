package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = CalmTeal,
    onPrimary = Color.White,
    primaryContainer = SoftSageMist,
    onPrimaryContainer = DeepSageInk,
    secondary = WarmTerracotta,
    onSecondary = Color.White,
    secondaryContainer = WarmAmberMist,
    onSecondaryContainer = WarmAmberInk,
    tertiary = SlateTrust,
    onTertiary = Color.White,
    tertiaryContainer = SlateMist,
    onTertiaryContainer = SlateInk,
    background = IvoryBackground,
    onBackground = InkPrimary,
    surface = CrispSurface,
    onSurface = InkPrimary,
    surfaceVariant = WarmStoneSurface,
    onSurfaceVariant = InkSecondary,
    outline = WarmOutline,
    error = StatusUrgentFg,
    onError = Color.White,
    errorContainer = StatusUrgentBg,
    onErrorContainer = StatusUrgentFg
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkCalmTeal,
    onPrimary = DeepSageInk,
    primaryContainer = DarkSoftSage,
    onPrimaryContainer = Color(0xFFD8EDE9),
    secondary = Color(0xFFE9A863),
    onSecondary = Color(0xFF3A1F03),
    secondaryContainer = Color(0xFF4A2B0A),
    onSecondaryContainer = Color(0xFFFBEAD6),
    tertiary = Color(0xFF9CB8DC),
    onTertiary = Color(0xFF102540),
    tertiaryContainer = Color(0xFF233B59),
    onTertiaryContainer = Color(0xFFE0E9F5),
    background = DarkBg,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkInkSecondary,
    outline = Color(0xFF3D4B47),
    error = Color(0xFFFF8A80),
    onError = Color(0xFF4A0000),
    errorContainer = Color(0xFF5D1212),
    onErrorContainer = Color(0xFFFFDAD6)
)

val ZcShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ZcaretakerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Use calm intentional palette consistently (not dynamic wallpaper overrides)
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ZcTypography,
        shapes = ZcShapes,
        content = content
    )
}
