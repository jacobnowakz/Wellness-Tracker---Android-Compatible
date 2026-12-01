package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.local.AppTheme

@Immutable
data class WellnessExtendedColors(
    val border: Color,
    val borderLight: Color,
    val success: Color = WellnessGreen,
    val warning: Color = WellnessOrange,
    val danger: Color = WellnessRed,
    val info: Color = WellnessIndigo,
    val accentBlue: Color = WellnessBlue,
    val accentPink: Color = WellnessPink,
    val heatmapEmpty: Color,
    val isDark: Boolean
)

val LocalWellnessColors = staticCompositionLocalOf {
    WellnessExtendedColors(
        border = SageBorder,
        borderLight = SageSurfaceVariant,
        heatmapEmpty = SageSurfaceVariant,
        isDark = false
    )
}

val WellnessShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

private fun colorSchemeFor(appTheme: AppTheme): Pair<ColorScheme, WellnessExtendedColors> {
    return when (appTheme) {
        AppTheme.SAGE -> lightColorScheme(
            primary = SagePrimary,
            onPrimary = Color.White,
            primaryContainer = SagePrimary.copy(alpha = 0.14f),
            onPrimaryContainer = SageTextPrimary,
            secondary = WellnessIndigo,
            onSecondary = Color.White,
            background = SageBg,
            onBackground = SageTextPrimary,
            surface = SageSurface,
            onSurface = SageTextPrimary,
            surfaceVariant = SageSurfaceVariant,
            onSurfaceVariant = SageTextSecondary,
            outline = SageBorder,
            outlineVariant = SageSurfaceVariant,
            error = WellnessRed,
            onError = Color.White
        ) to WellnessExtendedColors(
            border = SageBorder,
            borderLight = SageSurfaceVariant,
            heatmapEmpty = SageSurfaceVariant,
            isDark = false
        )

        AppTheme.AMBER -> lightColorScheme(
            primary = AmberPrimary,
            onPrimary = Color.White,
            primaryContainer = AmberPrimary.copy(alpha = 0.14f),
            onPrimaryContainer = AmberTextPrimary,
            secondary = WellnessOrange,
            onSecondary = Color.White,
            background = AmberBg,
            onBackground = AmberTextPrimary,
            surface = AmberSurface,
            onSurface = AmberTextPrimary,
            surfaceVariant = AmberSurfaceVariant,
            onSurfaceVariant = AmberTextSecondary,
            outline = AmberBorder,
            outlineVariant = AmberSurfaceVariant,
            error = WellnessRed,
            onError = Color.White
        ) to WellnessExtendedColors(
            border = AmberBorder,
            borderLight = AmberSurfaceVariant,
            heatmapEmpty = AmberSurfaceVariant,
            isDark = false
        )

        AppTheme.OCEAN -> lightColorScheme(
            primary = OceanPrimary,
            onPrimary = Color.White,
            primaryContainer = OceanPrimary.copy(alpha = 0.14f),
            onPrimaryContainer = OceanTextPrimary,
            secondary = WellnessBlue,
            onSecondary = Color.White,
            background = OceanBg,
            onBackground = OceanTextPrimary,
            surface = OceanSurface,
            onSurface = OceanTextPrimary,
            surfaceVariant = OceanSurfaceVariant,
            onSurfaceVariant = OceanTextSecondary,
            outline = OceanBorder,
            outlineVariant = OceanSurfaceVariant,
            error = WellnessRed,
            onError = Color.White
        ) to WellnessExtendedColors(
            border = OceanBorder,
            borderLight = OceanSurfaceVariant,
            heatmapEmpty = OceanSurfaceVariant,
            isDark = false
        )

        AppTheme.CHARCOAL -> darkColorScheme(
            primary = CharcoalPrimary,
            onPrimary = Color(0xFF0E2422),
            primaryContainer = CharcoalPrimary.copy(alpha = 0.18f),
            onPrimaryContainer = CharcoalTextPrimary,
            secondary = WellnessBlue,
            onSecondary = Color.White,
            background = CharcoalBg,
            onBackground = CharcoalTextPrimary,
            surface = CharcoalSurface,
            onSurface = CharcoalTextPrimary,
            surfaceVariant = CharcoalSurfaceVariant,
            onSurfaceVariant = CharcoalTextSecondary,
            outline = CharcoalBorder,
            outlineVariant = CharcoalSurfaceVariant,
            error = WellnessRed,
            onError = Color.White
        ) to WellnessExtendedColors(
            border = CharcoalBorder,
            borderLight = CharcoalSurfaceVariant,
            heatmapEmpty = CharcoalSurfaceVariant,
            isDark = true
        )

        AppTheme.MIDNIGHT -> darkColorScheme(
            primary = MidnightPrimary,
            onPrimary = Color.White,
            primaryContainer = MidnightPrimary.copy(alpha = 0.22f),
            onPrimaryContainer = MidnightTextPrimary,
            secondary = WellnessIndigo,
            onSecondary = Color.White,
            background = MidnightBg,
            onBackground = MidnightTextPrimary,
            surface = MidnightSurface,
            onSurface = MidnightTextPrimary,
            surfaceVariant = MidnightSurfaceVariant,
            onSurfaceVariant = MidnightTextSecondary,
            outline = MidnightBorder,
            outlineVariant = MidnightSurfaceVariant,
            error = WellnessRed,
            onError = Color.White
        ) to WellnessExtendedColors(
            border = MidnightBorder,
            borderLight = MidnightSurfaceVariant,
            heatmapEmpty = MidnightSurfaceVariant,
            isDark = true
        )

        AppTheme.EMBER -> darkColorScheme(
            primary = EmberPrimary,
            onPrimary = Color.White,
            primaryContainer = EmberPrimary.copy(alpha = 0.22f),
            onPrimaryContainer = EmberTextPrimary,
            secondary = WellnessOrange,
            onSecondary = Color.White,
            background = EmberBg,
            onBackground = EmberTextPrimary,
            surface = EmberSurface,
            onSurface = EmberTextPrimary,
            surfaceVariant = EmberSurfaceVariant,
            onSurfaceVariant = EmberTextSecondary,
            outline = EmberBorder,
            outlineVariant = EmberSurfaceVariant,
            error = WellnessRed,
            onError = Color.White
        ) to WellnessExtendedColors(
            border = EmberBorder,
            borderLight = EmberSurfaceVariant,
            heatmapEmpty = EmberSurfaceVariant,
            isDark = true
        )
    }
}

@Composable
fun WellnessTrackerTheme(
    appTheme: AppTheme = AppTheme.SAGE,
    content: @Composable () -> Unit
) {
    val (colorScheme, extendedColors) = colorSchemeFor(appTheme)
    CompositionLocalProvider(LocalWellnessColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = WellnessTypography,
            shapes = WellnessShapes,
            content = content
        )
    }
}
