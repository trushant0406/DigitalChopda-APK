package com.digitalchopda.shared.core.designsystem

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.digitalchopda.shared.SecureKeyValueStore

enum class AppThemeMode(val key: String, val label: String) {
    LIGHT("light", "Light"),
    DARK("dark", "Dark"),
    SYSTEM("system", "Auto")
}

object ThemeManager {
    private const val KEY_THEME_MODE = "theme_mode"

    private var store: SecureKeyValueStore? = null

    var themeMode by mutableStateOf(AppThemeMode.LIGHT)
        private set

    var isDarkActive by mutableStateOf(false)
        internal set

    var activeRoute by mutableStateOf<String?>(null)
        internal set

    var activeMainTab by mutableIntStateOf(0)
        internal set

    /**
     * Authoritative dark-hero check derived from the active route and main tab
     * so overlapping NavHost / AnimatedContent exit transitions can never clobber
     * light vs dark status bar icon contrast.
     */
    val hasDarkHeroHeader: Boolean
        get() = when (activeRoute) {
            "auth" -> true
            "dashboard", "party", "billing", "products", "settings" -> activeMainTab == 0
            else -> false
        }

    fun init(keyValueStore: SecureKeyValueStore) {
        store = keyValueStore
        val stored = keyValueStore.getString(KEY_THEME_MODE) ?: AppThemeMode.LIGHT.key
        themeMode = AppThemeMode.entries.firstOrNull { it.key == stored } ?: AppThemeMode.LIGHT
    }

    fun updateThemeMode(mode: AppThemeMode) {
        themeMode = mode
        store?.putString(KEY_THEME_MODE, mode.key)
    }

    fun toggleLightDark(currentlyDark: Boolean) {
        updateThemeMode(if (currentlyDark) AppThemeMode.LIGHT else AppThemeMode.DARK)
    }

    fun shouldUseDarkTheme(systemInDark: Boolean): Boolean {
        return when (themeMode) {
            AppThemeMode.LIGHT -> false
            AppThemeMode.DARK -> true
            AppThemeMode.SYSTEM -> systemInDark
        }
    }
}
