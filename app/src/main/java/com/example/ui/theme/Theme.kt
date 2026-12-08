package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val HadirQuLightColorScheme = lightColorScheme(
    primary = BrandViolet,
    onPrimary = Color.White,
    primaryContainer = BrandLavenderPill,
    onPrimaryContainer = BrandViolet,
    secondary = BrandBlue,
    onSecondary = Color.White,
    secondaryContainer = KpiBlueBg,
    onSecondaryContainer = KpiBlueFg,
    tertiary = KpiGreenFg,
    onTertiary = Color.White,
    tertiaryContainer = KpiGreenBg,
    onTertiaryContainer = KpiGreenFg,
    background = CanvasLight,
    onBackground = InkPrimary,
    surface = SurfaceWhite,
    onSurface = InkPrimary,
    surfaceVariant = SurfaceSubtle,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = SurfaceWhite,
    surfaceContainerLow = Color(0xFFFAFBFD),
    surfaceContainer = SurfaceWhite,
    surfaceContainerHigh = Color(0xFFF1F5F9),
    outline = Color(0xFFCBD5E1),
    outlineVariant = BorderSoft,
    error = StatusDangerFg,
    onError = Color.White,
    errorContainer = StatusDangerBg,
    onErrorContainer = StatusDangerFg
)

private val HadirQuDarkColorScheme = darkColorScheme(
    primary = BrandVioletLight,
    onPrimary = Color(0xFF1A0F4D),
    primaryContainer = Color(0xFF2E2268),
    onPrimaryContainer = BrandLavenderSoft,
    secondary = BrandBlueLight,
    onSecondary = Color(0xFF0A244D),
    secondaryContainer = Color(0xFF172D54),
    onSecondaryContainer = Color(0xFFDBEAFE),
    tertiary = Color(0xFF34D399),
    onTertiary = Color(0xFF022C22),
    background = CanvasDark,
    onBackground = Color(0xFFF1F5F9),
    surface = SurfaceDark,
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = SurfaceDarkVariant,
    onSurfaceVariant = Color(0xFF94A3B8),
    surfaceContainer = SurfaceDark,
    surfaceContainerHigh = SurfaceDarkVariant,
    outline = Color(0xFF475569),
    outlineVariant = BorderDark,
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF451A1A),
    onErrorContainer = Color(0xFFFECACA)
)

val HadirQuShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun HadirQuTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) HadirQuDarkColorScheme else HadirQuLightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = HadirQuShapes,
        content = content
    )
}
