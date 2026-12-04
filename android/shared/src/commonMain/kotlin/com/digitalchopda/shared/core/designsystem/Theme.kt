package com.digitalchopda.shared.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

const val FONT_FEATURE_TABULAR_NUMBERS = "tnum"

val DigitalChopdaTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.5).sp,
        color = Color.Unspecified,
        fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
    ),
    displayMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.4).sp,
        color = Color.Unspecified,
        fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.3).sp,
        color = Color.Unspecified,
        fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.2).sp,
        color = Color.Unspecified,
        fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.15).sp,
        color = Color.Unspecified,
        fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.1).sp,
        color = Color.Unspecified,
        fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        color = Color.Unspecified,
        fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        color = Color.Unspecified,
        fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.1.sp,
        color = Color.Unspecified,
        fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp,
        color = Color.Unspecified,
        fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.3.sp,
        color = Color.Unspecified,
        fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
    )
)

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
    onSystemBarAppearance: ((isDark: Boolean) -> Unit)? = null,
    content: @Composable () -> Unit
) {
    ThemeManager.isDarkActive = darkTheme
    SideEffect {
        onSystemBarAppearance?.invoke(darkTheme)
    }
    val colorScheme = if (darkTheme) DarkOledColorScheme else LightSaaSColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = DigitalChopdaTypography,
        content = content
    )
}
