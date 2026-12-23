package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val NovaDarkColorScheme = darkColorScheme(
    primary = NovaElectricBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF172C5F),
    onPrimaryContainer = Color(0xFFD6E4FF),
    secondary = NovaCyan,
    onSecondary = NovaVoid,
    secondaryContainer = Color(0xFF0A2E44),
    onSecondaryContainer = Color(0xFF9BEFFF),
    tertiary = NovaViolet,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFF28194E),
    onTertiaryContainer = Color(0xFFE0D4FF),
    background = NovaVoid,
    onBackground = NovaTextPrimary,
    surface = NovaDeepNavy,
    onSurface = NovaTextPrimary,
    surfaceVariant = NovaSurface,
    onSurfaceVariant = NovaTextSecondary,
    surfaceContainerLowest = NovaVoid,
    surfaceContainerLow = NovaDeepNavy,
    surfaceContainer = NovaSurface,
    surfaceContainerHigh = NovaSurfaceElevated,
    surfaceContainerHighest = NovaSurfaceHigh,
    outline = NovaBorderSubtle,
    outlineVariant = Color(0xFF192442),
    error = NovaRose,
    onError = Color.White
)

private val NovaLightColorScheme = lightColorScheme(
    primary = NovaLightPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Color(0xFF1E3A8A),
    secondary = NovaLightCyan,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F2FE),
    onSecondaryContainer = Color(0xFF0C4A6E),
    tertiary = NovaLightViolet,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFEDE9FE),
    onTertiaryContainer = Color(0xFF4C1D95),
    background = NovaLightBg,
    onBackground = NovaLightTextPrimary,
    surface = NovaLightSurface,
    onSurface = NovaLightTextPrimary,
    surfaceVariant = NovaLightSurfaceVariant,
    onSurfaceVariant = NovaLightTextSecondary,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF8FAFF),
    surfaceContainer = Color(0xFFF1F5FD),
    surfaceContainerHigh = Color(0xFFE7EEF9),
    surfaceContainerHighest = Color(0xFFDDE7F5),
    outline = Color(0xFFC5D2EB),
    outlineVariant = Color(0xFFE1E8F5),
    error = Color(0xFFE11D48),
    onError = Color.White
)

val NovaShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun NovaTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) NovaDarkColorScheme else NovaLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = NovaTypography,
        shapes = NovaShapes,
        content = content
    )
}
