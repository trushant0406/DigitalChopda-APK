package com.digitalchopda.shared.core.localization

enum class AppLanguage(val code: String, val displayName: String, val badgeText: String) {
    ENGLISH("en", "English", "EN"),
    GUJARATI("gu", "ગુજરાતી", "ગુ"),
    HINDI("hi", "हिन्दी", "हि");

    val nativeName: String get() = displayName
}
