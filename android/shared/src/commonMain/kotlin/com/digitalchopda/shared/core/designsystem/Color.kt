package com.digitalchopda.shared.core.designsystem

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// ════════════════════════════════════════════════════════════════════════════
// 🌐 DESIGN SYSTEM TOKENS: ENTERPRISE WHITE & BLUE SAAS + TRUE OLED DARK
// ════════════════════════════════════════════════════════════════════════════

// Canvas & Elevated Card Surfaces (Crisp Surface White #F8FAFC / #FFFFFF, or Eye-Friendly Charcoal Dark)
val ChopdaCanvas: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF111318) else Color(0xFFF8FAFC)
val ChopdaSurface: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF1A1D24) else Color(0xFFFFFFFF)
val ChopdaSurfaceVariant: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF242832) else Color(0xFFF1F5F9)
val ChopdaBorder: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF2F3542) else Color(0xFFE2E8F0)
val ChopdaBorderSubtle: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF232732) else Color(0xFFF1F5F9)

val DeepObsidianCanvas: Color
    get() = ChopdaCanvas
val MidnightCardSurface: Color
    get() = ChopdaSurface
val ElevatedSlate: Color
    get() = ChopdaSurfaceVariant
val BorderStrokeDark: Color
    get() = ChopdaBorder
val BorderStrokeLight: Color
    get() = ChopdaBorderSubtle
val ModalScrimColor: Color
    get() = Color.Black.copy(alpha = if (ThemeManager.isDarkActive) 0.72f else 0.40f)

// ⚡ Primary Brand Accent: Royal FinTech Blue (Light) / Eye-Friendly Soft Periwinkle-Sky (Dark)
val BrandPrimaryBlue: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF5A96F8) else Color(0xFF1D4ED8)
val BrandPrimaryBlueLight: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF7CB0FA) else Color(0xFF2563EB)
val BrandPrimaryBlueDeep: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF3B76E1) else Color(0xFF1E40AF)
val BrandAccentSoft: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF232B3A) else Color(0xFFEFF6FF)
val BrandPrimaryBlueBorder: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF364561) else Color(0xFFBFDBFE)
val BrandPrimaryBlueInk: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF93C5FD) else Color(0xFF1D4ED8)

// Indigo & Purple Supporting Enterprise Accents
val AccentIndigo = Color(0xFF4F46E5)
val AccentIndigoBg: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF1E1B4B) else Color(0xFFEEF2FF)
val AccentIndigoBorder: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF312E81) else Color(0xFFC7D2FE)
val AccentIndigoInk: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF818CF8) else Color(0xFF4F46E5)

val AccentPurpleBg: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF2E1065) else Color(0xFFF5F3FF)
val AccentPurpleBorder: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF581C87) else Color(0xFFDDD6FE)
val AccentPurpleInk: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFFC084FC) else Color(0xFF6D28D9)

// Aliases kept temporarily for incremental migration — do not use for new UI
val CoralPrimary: Color get() = BrandPrimaryBlue
val ImperialGold: Color get() = BrandPrimaryBlue
val ImperialGoldLight: Color get() = BrandPrimaryBlueLight
val ElectricBrandCyan = Color(0xFF0284C7)          // Electric Cyan/Blue #0284C7

// 💰 Semantic Financial Ledger Tokens (Adaptive Light + True Dark OLED)
val EmeraldJama = Color(0xFF16A34A)
val EmeraldJamaBg: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF052E16) else Color(0xFFECFDF5)
val EmeraldJamaBorder: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF166534) else Color(0xFFA7F3D0)
val EmeraldJamaInk: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF4ADE80) else Color(0xFF047857)

val RubyUdhar = Color(0xFFDC2626)
val RubyUdharBg: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF450A0A) else Color(0xFFFEF2F2)
val RubyUdharBorder: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF7F1D1D) else Color(0xFFFECACA)
val RubyUdharInk: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFFF87171) else Color(0xFFDC2626)

val SuccessGreen = EmeraldJama
val WarningAmber = Color(0xFFD97706)
val WarningAmberBg: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF451A03) else Color(0xFFFFFBEB)
val WarningAmberBorder: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF92400E) else Color(0xFFFDE68A)
val WarningAmberInk: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFFFCD34D) else Color(0xFFB45309)

val DangerRed = RubyUdhar
val WhatsAppGreen = Color(0xFF16A34A)

// 📝 Typography & Contrast Scale (Crisp Slate #0F172A Light / #F8FAFC OLED Dark)
val TextPrimary: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFFF8FAFC) else Color(0xFF0F172A)
val TextWhite: Color
    get() = TextPrimary
val TextMuted: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF94A3B8) else Color(0xFF475569)
val TextSubtle: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF94A3B8) else Color(0xFF64748B)
val DarkNavy: Color
    get() = TextPrimary

// 🌟 Modern Enterprise Brand Gradients
val BrandPrimaryGradient: Brush
    get() = if (ThemeManager.isDarkActive) {
        Brush.horizontalGradient(colors = listOf(Color(0xFF4C8DF6), Color(0xFF6BA5FA)))
    } else {
        Brush.horizontalGradient(colors = listOf(BrandPrimaryBlue, BrandPrimaryBlueLight))
    }

val ChopdaClothGradient: Brush
    get() = Brush.linearGradient(
        colors = listOf(BrandPrimaryBlue, BrandPrimaryBlueDeep)
    )

val MeshGridColor: Color
    get() = if (ThemeManager.isDarkActive) Color(0x0FFFFFFF) else Color(0x060F172A)

// ── Term 0 Refresh Tokens: Royal Bento Hero, Pastel Wash Cards & Sticky Checkout Footer ──
val HeroRoyalStart: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF0F1B33) else Color(0xFF1E3A8A)
val HeroRoyalMid: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF162849) else Color(0xFF1D4ED8)
val HeroRoyalEnd: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF1D355F) else Color(0xFF2563EB)
val HeroRoyalBorder: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF2A4168) else Color(0xFF1E40AF)

val BentoBlueTint: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF172540) else Color(0xFFEFF6FF)
val BentoBlueCircle: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF21365C) else Color(0xFFDBEAFE)
val BentoBlueInk: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF93C5FD) else Color(0xFF1D4ED8)

val BentoEmeraldTint: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF0C2A20) else Color(0xFFECFDF5)
val BentoEmeraldCircle: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF124030) else Color(0xFFD1FAE5)
val BentoEmeraldInk: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF6EE7B7) else Color(0xFF047857)

val BentoAmberTint: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF2D210B) else Color(0xFFFFFBEB)
val BentoAmberCircle: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF45310E) else Color(0xFFFEF3C7)
val BentoAmberInk: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFFFCD34D) else Color(0xFFB45309)

val BentoRoseTint: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF2E1418) else Color(0xFFFEF2F2)
val BentoRoseCircle: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF4A1D24) else Color(0xFFFEE2E2)
val BentoRoseInk: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFFFDA4AF) else Color(0xFFB91C1C)

val StickyFooterTint: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF161D2B) else Color(0xFFF0F6FF)
val StickyFooterBorder: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF2A354A) else Color(0xFFDBEAFE)

// Semantic Icon Container Pairs (Adaptive Light + True Dark OLED for Hub & Settings)
@Immutable
data class ChopdaIconTone(
    val background: Color,
    val content: Color
)

enum class ChopdaIconAccent {
    BLUE,
    INDIGO,
    TEAL,
    EMERALD,
    AMBER,
    VIOLET,
    CYAN,
    ROSE
}

val IconBlueBg: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF1E3A8A).copy(alpha = 0.38f) else Color(0xFFEFF6FF)
val IconBlueInk: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF93C5FD) else Color(0xFF1D4ED8)

val IconIndigoBg: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF312E81).copy(alpha = 0.42f) else Color(0xFFEEF2FF)
val IconIndigoInk: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFFA5B4FC) else Color(0xFF4338CA)

val IconTealBg: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF134E4A).copy(alpha = 0.42f) else Color(0xFFF0FDFA)
val IconTealInk: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF5EEAD4) else Color(0xFF0F766E)

val IconEmeraldBg: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF064E3B).copy(alpha = 0.42f) else Color(0xFFECFDF5)
val IconEmeraldInk: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF6EE7B7) else Color(0xFF047857)

val IconAmberBg: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF78350F).copy(alpha = 0.38f) else Color(0xFFFFFBEB)
val IconAmberInk: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFFFCD34D) else Color(0xFFB45309)

val IconVioletBg: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF4C1D95).copy(alpha = 0.42f) else Color(0xFFF5F3FF)
val IconVioletInk: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFFC4B5FD) else Color(0xFF6D28D9)

val IconCyanBg: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF164E63).copy(alpha = 0.42f) else Color(0xFFECFEFF)
val IconCyanInk: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF67E8F9) else Color(0xFF0E7490)

val IconRoseBg: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFF881337).copy(alpha = 0.38f) else Color(0xFFFFF1F2)
val IconRoseInk: Color
    get() = if (ThemeManager.isDarkActive) Color(0xFFFDA4AF) else Color(0xFFBE123C)

fun resolveChopdaIconTone(accent: ChopdaIconAccent): ChopdaIconTone = when (accent) {
    ChopdaIconAccent.BLUE -> ChopdaIconTone(IconBlueBg, IconBlueInk)
    ChopdaIconAccent.INDIGO -> ChopdaIconTone(IconIndigoBg, IconIndigoInk)
    ChopdaIconAccent.TEAL -> ChopdaIconTone(IconTealBg, IconTealInk)
    ChopdaIconAccent.EMERALD -> ChopdaIconTone(IconEmeraldBg, IconEmeraldInk)
    ChopdaIconAccent.AMBER -> ChopdaIconTone(IconAmberBg, IconAmberInk)
    ChopdaIconAccent.VIOLET -> ChopdaIconTone(IconVioletBg, IconVioletInk)
    ChopdaIconAccent.CYAN -> ChopdaIconTone(IconCyanBg, IconCyanInk)
    ChopdaIconAccent.ROSE -> ChopdaIconTone(IconRoseBg, IconRoseInk)
}

// 🎨 Harmonious Deterministic Pastel Avatar Palette (Theme-Aware for Light & True Dark)
val AVATAR_PALETTE = listOf(
    Pair(Color(0xFFEFF6FF), Color(0xFF2563EB)), // Soft Blue
    Pair(Color(0xFFECFDF5), Color(0xFF059669)), // Soft Emerald
    Pair(Color(0xFFFEF3C7), Color(0xFFD97706)), // Soft Amber
    Pair(Color(0xFFF3E8FF), Color(0xFF7C3AED)), // Soft Purple
    Pair(Color(0xFFFEE2E2), Color(0xFFDC2626)), // Soft Rose
    Pair(Color(0xFFE0E7FF), Color(0xFF4F46E5)), // Soft Indigo
    Pair(Color(0xFFCCFBF1), Color(0xFF0D9488))  // Soft Teal
)

private val AVATAR_PALETTE_DARK = listOf(
    Pair(Color(0xFF1E3A5F), Color(0xFF93C5FD)), // Deep Blue + Sky Text
    Pair(Color(0xFF064E3B), Color(0xFF6EE7B7)), // Deep Emerald + Mint Text
    Pair(Color(0xFF451A03), Color(0xFFFCD34D)), // Deep Amber + Gold Text
    Pair(Color(0xFF3B0764), Color(0xFFD8B4FE)), // Deep Purple + Lavender Text
    Pair(Color(0xFF4C0519), Color(0xFFFDA4AF)), // Deep Rose + Coral Text
    Pair(Color(0xFF1E1B4B), Color(0xFFA5B4FC)), // Deep Indigo + Periwinkle Text
    Pair(Color(0xFF134E4A), Color(0xFF5EEAD4))  // Deep Teal + Aqua Text
)

fun getAvatarColors(name: String): Pair<Color, Color> {
    val palette = if (ThemeManager.isDarkActive) AVATAR_PALETTE_DARK else AVATAR_PALETTE
    if (name.isBlank()) return palette[0]
    val hash = kotlin.math.abs(name.hashCode())
    return palette[hash % palette.size]
}
