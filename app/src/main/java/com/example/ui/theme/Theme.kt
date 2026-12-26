package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = SignalCrimson,
    onPrimary = Color.White,
    primaryContainer = SignalCrimsonContainer,
    onPrimaryContainer = Color(0xFFFFB3BC),
    secondary = ShieldTeal,
    onSecondary = Color(0xFF042622),
    secondaryContainer = ShieldTealContainer,
    onSecondaryContainer = Color(0xFF9BF6E9),
    tertiary = RadarAmber,
    onTertiary = Color(0xFF281900),
    tertiaryContainer = RadarAmberContainer,
    onTertiaryContainer = Color(0xFFFFD89A),
    background = ObsidianBg,
    onBackground = ObsidianOnBg,
    surface = ObsidianSurface,
    onSurface = ObsidianOnBg,
    surfaceVariant = ObsidianSurfaceHigh,
    onSurfaceVariant = ObsidianOnSurfaceMuted,
    surfaceContainerLowest = Color(0xFF080C12),
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceHigh,
    surfaceContainerHigh = ObsidianSurfaceHighest,
    surfaceContainerHighest = Color(0xFF2A3B56),
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutlineSubtle,
)

private val LightColorScheme = lightColorScheme(
    primary = SignalCrimsonDark,
    onPrimary = Color.White,
    primaryContainer = SignalCrimsonSoftLight,
    onPrimaryContainer = Color(0xFF6B0B17),
    secondary = ShieldTealDeep,
    onSecondary = Color.White,
    secondaryContainer = ShieldTealSoftLight,
    onSecondaryContainer = Color(0xFF073B37),
    tertiary = RadarAmberDeep,
    onTertiary = Color.White,
    tertiaryContainer = RadarAmberSoftLight,
    onTertiaryContainer = Color(0xFF5C2800),
    background = PaperBg,
    onBackground = PaperOnBg,
    surface = PaperSurface,
    onSurface = PaperOnBg,
    surfaceVariant = PaperSurfaceHigh,
    onSurfaceVariant = PaperOnSurfaceMuted,
    surfaceContainerLowest = PaperSurface,
    surfaceContainerLow = PaperSurface,
    surfaceContainer = PaperSurfaceHigh,
    surfaceContainerHigh = PaperSurfaceHighest,
    surfaceContainerHighest = Color(0xFFD6DCE7),
    outline = PaperOutline,
    outlineVariant = PaperOutlineSubtle,
)

data class SemanticStatusColors(
    val safe: Color,
    val safeContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val alert: Color,
    val alertContainer: Color,
    val isDark: Boolean,
)

val LocalSemanticColors = staticCompositionLocalOf {
    SemanticStatusColors(
        safe = ShieldTeal,
        safeContainer = ShieldTealContainer,
        warning = RadarAmber,
        warningContainer = RadarAmberContainer,
        alert = SignalCrimson,
        alertContainer = SignalCrimsonContainer,
        isDark = true,
    )
}

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun PegasusReportTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val semanticColors = if (darkTheme) {
        SemanticStatusColors(
            safe = ShieldTeal,
            safeContainer = ShieldTealContainer,
            warning = RadarAmber,
            warningContainer = RadarAmberContainer,
            alert = SignalCrimson,
            alertContainer = SignalCrimsonContainer,
            isDark = true,
        )
    } else {
        SemanticStatusColors(
            safe = ShieldTealDeep,
            safeContainer = ShieldTealSoftLight,
            warning = RadarAmberDeep,
            warningContainer = RadarAmberSoftLight,
            alert = SignalCrimsonDark,
            alertContainer = SignalCrimsonSoftLight,
            isDark = false,
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !darkTheme
            insetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalSemanticColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}
