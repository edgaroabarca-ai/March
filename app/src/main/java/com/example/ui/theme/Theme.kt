package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

@Immutable
data class TacticalColors(
    val isDark: Boolean,
    val border: Color,
    val borderSubtle: Color,
    val textMuted: Color,
    val surfaceElevated: Color,
    val surfaceHighest: Color,
    val success: Color,
    val successContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val critical: Color,
    val criticalContainer: Color,
    val mColor: Color,
    val mContainer: Color,
    val aColor: Color,
    val aContainer: Color,
    val rColor: Color,
    val rContainer: Color,
    val cColor: Color,
    val cContainer: Color,
    val hColor: Color,
    val hContainer: Color,
)

private val DarkTacticalColors = TacticalColors(
    isDark = true,
    border = TacticalBorder,
    borderSubtle = TacticalBorderSubtle,
    textMuted = TacticalTextMuted,
    surfaceElevated = TacticalSurfaceElevated,
    surfaceHighest = TacticalSurfaceHighest,
    success = StatusSuccess,
    successContainer = StatusSuccessContainerDark,
    warning = StatusWarning,
    warningContainer = StatusWarningContainerDark,
    critical = StatusCritical,
    criticalContainer = StatusCriticalContainerDark,
    mColor = MarchMColor,
    mContainer = MarchMContainerDark,
    aColor = MarchAColor,
    aContainer = MarchAContainerDark,
    rColor = MarchRColor,
    rContainer = MarchRContainerDark,
    cColor = MarchCColor,
    cContainer = MarchCContainerDark,
    hColor = MarchHColor,
    hContainer = MarchHContainerDark,
)

private val LightTacticalColors = TacticalColors(
    isDark = false,
    border = DaylightBorder,
    borderSubtle = DaylightBorderSubtle,
    textMuted = DaylightTextMuted,
    surfaceElevated = DaylightSurfaceElevated,
    surfaceHighest = DaylightSurfaceHighest,
    success = Color(0xFF059669),
    successContainer = StatusSuccessContainerLight,
    warning = Color(0xFFEA580C),
    warningContainer = StatusWarningContainerLight,
    critical = Color(0xFFDC2626),
    criticalContainer = StatusCriticalContainerLight,
    mColor = Color(0xFFDC2626),
    mContainer = MarchMContainerLight,
    aColor = Color(0xFF0891B2),
    aContainer = MarchAContainerLight,
    rColor = Color(0xFF2563EB),
    rContainer = MarchRContainerLight,
    cColor = Color(0xFFD97706),
    cContainer = MarchCContainerLight,
    hColor = Color(0xFF7C3AED),
    hContainer = MarchHContainerLight,
)

val LocalTacticalColors = staticCompositionLocalOf { DarkTacticalColors }

private val DarkColorScheme = darkColorScheme(
    primary = AmberPrimary,
    onPrimary = OnAmber,
    primaryContainer = AmberContainerDark,
    onPrimaryContainer = AmberPrimary,
    secondary = MarchAColor,
    onSecondary = Color(0xFF00242B),
    secondaryContainer = MarchAContainerDark,
    onSecondaryContainer = MarchAColor,
    tertiary = MarchHColor,
    onTertiary = Color.White,
    tertiaryContainer = MarchHContainerDark,
    onTertiaryContainer = MarchHColor,
    background = TacticalBackground,
    onBackground = TacticalTextPrimary,
    surface = TacticalSurface,
    onSurface = TacticalTextPrimary,
    surfaceVariant = TacticalSurfaceElevated,
    onSurfaceVariant = TacticalTextSecondary,
    outline = TacticalBorder,
    outlineVariant = TacticalBorderSubtle,
    error = StatusCritical,
    onError = Color.White,
    errorContainer = StatusCriticalContainerDark,
    onErrorContainer = StatusCritical
)

private val LightColorScheme = lightColorScheme(
    primary = AmberPrimaryDark,
    onPrimary = Color.White,
    primaryContainer = AmberContainerLight,
    onPrimaryContainer = Color(0xFF78350F),
    secondary = Color(0xFF0891B2),
    onSecondary = Color.White,
    secondaryContainer = MarchAContainerLight,
    onSecondaryContainer = Color(0xFF155E75),
    tertiary = Color(0xFF7C3AED),
    onTertiary = Color.White,
    tertiaryContainer = MarchHContainerLight,
    onTertiaryContainer = Color(0xFF4C1D95),
    background = DaylightBackground,
    onBackground = DaylightTextPrimary,
    surface = DaylightSurface,
    onSurface = DaylightTextPrimary,
    surfaceVariant = DaylightSurfaceElevated,
    onSurfaceVariant = DaylightTextSecondary,
    outline = DaylightBorder,
    outlineVariant = DaylightBorderSubtle,
    error = Color(0xFFDC2626),
    onError = Color.White,
    errorContainer = StatusCriticalContainerLight,
    onErrorContainer = Color(0xFF991B1B)
)

val TacticalShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(22.dp)
)

@Composable
fun MarchTacticoTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val tacticalColors = if (darkTheme) DarkTacticalColors else LightTacticalColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
        }
    }

    CompositionLocalProvider(LocalTacticalColors provides tacticalColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = TacticalTypography,
            shapes = TacticalShapes,
            content = content
        )
    }
}

object MarchTheme {
    val colors: TacticalColors
        @Composable get() = LocalTacticalColors.current
}
