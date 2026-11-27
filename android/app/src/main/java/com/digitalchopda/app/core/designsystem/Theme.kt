package com.digitalchopda.app.core.designsystem

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightSaaSColorScheme = lightColorScheme(
    primary = Color(0xFF1D4ED8),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEFF6FF),
    onPrimaryContainer = Color(0xFF1D4ED8),
    secondary = Color(0xFF2563EB),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEFF6FF),
    onSecondaryContainer = Color(0xFF1D4ED8),
    tertiary = Color(0xFFD97706),
    onTertiary = Color.White,
    background = Color(0xFFF8FAFC),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = Color(0xFF64748B),
    outline = Color(0xFFE2E8F0),
    error = Color(0xFFDC2626),
    onError = Color.White
)

private val DarkOledColorScheme = darkColorScheme(
    primary = Color(0xFF5A96F8),
    onPrimary = Color(0xFF0F1115),
    primaryContainer = Color(0xFF232B3A),
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = Color(0xFF7CB0FA),
    onSecondary = Color(0xFF0F1115),
    secondaryContainer = Color(0xFF242832),
    onSecondaryContainer = Color(0xFFE2E8F0),
    tertiary = Color(0xFFF59E0B),
    onTertiary = Color(0xFF0F1115),
    background = Color(0xFF111318),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF1A1D24),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF242832),
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0xFF2F3542),
    error = Color(0xFFF87171),
    onError = Color(0xFF0F1115)
)

@Composable
fun DigitalChopdaTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    ThemeManager.isDarkActive = darkTheme
    val colorScheme = if (darkTheme) DarkOledColorScheme else LightSaaSColorScheme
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
        typography = DigitalChopdaTypography,
        content = content
    )
}
