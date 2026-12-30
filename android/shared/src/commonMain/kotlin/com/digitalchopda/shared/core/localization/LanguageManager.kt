package com.digitalchopda.shared.core.localization

import com.digitalchopda.shared.SecureKeyValueStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class LanguageManager(
    private val store: SecureKeyValueStore? = null
) {
    private val _currentLanguage = MutableStateFlow(loadInitialLanguage())
    val currentLanguage: StateFlow<AppLanguage> = _currentLanguage.asStateFlow()

    private val _strings = MutableStateFlow(_currentLanguage.value.getStrings())
    val strings: StateFlow<AppStrings> = _strings.asStateFlow()

    private fun loadInitialLanguage(): AppLanguage {
        val savedCode = store?.getString(KEY_LANGUAGE_CODE) ?: AppLanguage.ENGLISH.code
        return AppLanguage.entries.find { it.code == savedCode } ?: AppLanguage.ENGLISH
    }

    fun setLanguage(language: AppLanguage) {
        store?.putString(KEY_LANGUAGE_CODE, language.code)
        _currentLanguage.value = language
        _strings.value = language.getStrings()
    }

    fun cycleNextLanguage(): AppLanguage {
        val next = when (_currentLanguage.value) {
            AppLanguage.GUJARATI -> AppLanguage.HINDI
            AppLanguage.HINDI -> AppLanguage.MARATHI
            AppLanguage.MARATHI -> AppLanguage.ENGLISH
            AppLanguage.ENGLISH -> AppLanguage.GUJARATI
        }
        setLanguage(next)
        return next
    }

    companion object {
        const val KEY_LANGUAGE_CODE = "selected_app_language_code"
    }
}
