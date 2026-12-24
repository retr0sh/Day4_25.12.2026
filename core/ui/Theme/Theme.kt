package com.finpulse.core.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColors = lightColorScheme(
    primary = BrandGreen,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD5F5EA),
    onPrimaryContainer = Color(0xFF065F46),
    secondary = BrandBlue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0E9FF),
    onSecondaryContainer = Color(0xFF1E3A8A),
    tertiary = BrandBlue,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutline,
    error = ExpenseRed,
    onError = Color.White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF7F1D1D),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF2BD4A4),
    onPrimary = Color(0xFF00382A),
    primaryContainer = Color(0xFF0B4F3D),
    onPrimaryContainer = Color(0xFFB7F5E1),
    secondary = Color(0xFF7C9BFF),
    onSecondary = Color(0xFF0B1F5C),
    secondaryContainer = Color(0xFF1D2F66),
    onSecondaryContainer = Color(0xFFD6E0FF),
    tertiary = Color(0xFF7C9BFF),
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutline,
    error = Color(0xFFFF6B6F),
    onError = Color(0xFF3B0A0C),
    errorContainer = Color(0xFF5C1A1D),
    onErrorContainer = Color(0xFFFFDAD9),
)

@Composable
fun FinPulseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = FinPulseTypography,
        content = content,
    )
}
