package com.digitalchopda.shared.core.security

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.digitalchopda.shared.SecureKeyValueStore
import com.digitalchopda.shared.currentEpochMillis
import com.digitalchopda.shared.network.ChopdaHttpClient

class TokenStorage(
    private val store: SecureKeyValueStore,
    private val defaultBaseUrl: String = ChopdaHttpClient.DEFAULT_PROD_BASE_URL
) {
    companion object {
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_ROLE = "user_role"
        private const val KEY_MOBILE = "mobile"
        private const val KEY_ACTIVE_COMPANY = "active_business_id"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_SERVER_URL = "server_base_url"
        private const val KEY_BIOMETRIC_ENABLED = "biometric_enabled"
        private const val KEY_SOUNDBOX_ENABLED = "soundbox_enabled"
        private const val KEY_SOUNDBOX_VOICE_ENABLED = "soundbox_voice_enabled"
        private const val KEY_PRINTER_ROLL_WIDTH = "printer_roll_width"
        const val URL_CLOUD_PROD = "https://app.digitalchopda.in/api/"

        fun isAdminRole(role: String?): Boolean =
            role?.trim()?.equals("admin", ignoreCase = true) == true
    }

    private val _biometricEnabledFlow = MutableStateFlow(store.getString(KEY_BIOMETRIC_ENABLED) == "true")
    val biometricEnabledFlow: StateFlow<Boolean> = _biometricEnabledFlow.asStateFlow()

    fun isBiometricEnabled(): Boolean = _biometricEnabledFlow.value

    fun setBiometricEnabled(enabled: Boolean) {
        store.putString(KEY_BIOMETRIC_ENABLED, enabled.toString())
        _biometricEnabledFlow.value = enabled
    }

    fun isSoundboxEnabled(): Boolean = store.getString(KEY_SOUNDBOX_ENABLED) != "false"

    fun setSoundboxEnabled(enabled: Boolean) {
        store.putString(KEY_SOUNDBOX_ENABLED, enabled.toString())
    }

    fun isSoundboxVoiceEnabled(): Boolean = store.getString(KEY_SOUNDBOX_VOICE_ENABLED) != "false"

    fun setSoundboxVoiceEnabled(enabled: Boolean) {
        store.putString(KEY_SOUNDBOX_VOICE_ENABLED, enabled.toString())
    }

    fun getPrinterRollWidth(): Int = store.getString(KEY_PRINTER_ROLL_WIDTH)?.toIntOrNull() ?: 58

    fun savePrinterRollWidth(widthMm: Int) {
        store.putString(KEY_PRINTER_ROLL_WIDTH, widthMm.toString())
    }

    fun getPref(key: String, default: String = ""): String = store.getString(key) ?: default

    fun putPref(key: String, value: String) {
        store.putString(key, value)
    }

    var onBaseUrlChanged: (() -> Unit)? = null

    fun getBaseUrl(): String {
        val saved = store.getString(KEY_SERVER_URL)
        if (saved.isNullOrBlank()) return ChopdaHttpClient.normalizeBaseUrl(defaultBaseUrl)
        return ChopdaHttpClient.normalizeBaseUrl(saved)
    }

    fun setBaseUrl(url: String) {
        store.putString(KEY_SERVER_URL, ChopdaHttpClient.normalizeBaseUrl(url))
        onBaseUrlChanged?.invoke()
    }

    fun saveTokens(accessToken: String, refreshToken: String) {
        store.putString(KEY_ACCESS_TOKEN, accessToken)
        if (refreshToken.isNotBlank()) store.putString(KEY_REFRESH_TOKEN, refreshToken)
    }

    fun clearTokens() {
        store.remove(KEY_ACCESS_TOKEN)
        store.remove(KEY_REFRESH_TOKEN)
        store.putString(KEY_IS_LOGGED_IN, "false")
    }

    fun getAccessToken(): String = store.getString(KEY_ACCESS_TOKEN).orEmpty()

    fun getRefreshToken(): String = store.getString(KEY_REFRESH_TOKEN).orEmpty()

    fun saveUserSession(userId: String, mobile: String, activeCompanyId: Long, userRole: String = "") {
        store.putString(KEY_USER_ID, userId)
        store.putString(KEY_MOBILE, mobile)
        store.putString(KEY_USER_ROLE, userRole.trim().lowercase())
        store.putString(KEY_ACTIVE_COMPANY, activeCompanyId.toString())
        store.putString(KEY_IS_LOGGED_IN, "true")
    }

    fun updateUserRole(userRole: String) {
        store.putString(KEY_USER_ROLE, userRole.trim().lowercase())
    }

    fun getUserRole(): String = store.getString(KEY_USER_ROLE).orEmpty()

    fun isAdminUser(): Boolean = isAdminRole(getUserRole())

    fun getActiveCompanyId(): Long =
        store.getString(KEY_ACTIVE_COMPANY)?.toLongOrNull() ?: 0L

    fun getUserId(): String = store.getString(KEY_USER_ID).orEmpty()

    fun getMobile(): String = store.getString(KEY_MOBILE).orEmpty()

    fun setActiveCompanyId(companyId: Long) {
        store.putString(KEY_ACTIVE_COMPANY, companyId.toString())
    }

    fun isTokenExpired(): Boolean {
        val token = getAccessToken()
        if (token.isBlank()) return true
        val parts = token.split(":")
        val exp = when (parts.size) {
            5 -> parts[3].toLongOrNull()
            4 -> parts[2].toLongOrNull()
            else -> null
        } ?: return false
        return currentEpochMillis() > exp
    }

    fun isLoggedIn(): Boolean =
        getAccessToken().isNotEmpty() && !isTokenExpired()

    fun clear() {
        store.remove(KEY_ACCESS_TOKEN)
        store.remove(KEY_REFRESH_TOKEN)
        store.remove(KEY_USER_ID)
        store.remove(KEY_MOBILE)
        store.remove(KEY_USER_ROLE)
        store.remove(KEY_ACTIVE_COMPANY)
        store.putString(KEY_IS_LOGGED_IN, "false")
    }

    fun clearAll() {
        store.clear()
    }
}
