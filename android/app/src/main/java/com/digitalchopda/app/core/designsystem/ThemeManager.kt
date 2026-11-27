package com.digitalchopda.app.core.designsystem

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class AppThemeMode(val key: String, val label: String) {
    LIGHT("light", "Light"),
    DARK("dark", "Dark"),
    SYSTEM("system", "Auto")
}

object ThemeManager {
    private const val PREFS_NAME = "chopda_theme_prefs"
    private const val KEY_THEME_MODE = "theme_mode"

    private var prefs: SharedPreferences? = null

    var themeMode by mutableStateOf(AppThemeMode.LIGHT)
        private set

    var isDarkActive by mutableStateOf(false)
        internal set

    fun init(context: Context) {
        val sp = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = sp
        val stored = sp.getString(KEY_THEME_MODE, AppThemeMode.LIGHT.key)
        themeMode = AppThemeMode.entries.firstOrNull { it.key == stored } ?: AppThemeMode.LIGHT
    }

    fun updateThemeMode(mode: AppThemeMode) {
        themeMode = mode
        prefs?.edit()?.putString(KEY_THEME_MODE, mode.key)?.apply()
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
