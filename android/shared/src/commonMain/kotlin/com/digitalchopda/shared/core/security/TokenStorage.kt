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
        private const val KEY_PRINTER_ROLL_WIDTH = "printer_roll_width"
        private const val KEY_HAS_SEEN_ONBOARDING = "has_seen_onboarding"
        private const val KEY_LAST_FAST_SYNC_PREFIX = "last_fast_sync_iso_"
        private const val KEY_BACKFILL_CURSOR_PREFIX = "backfill_cursor_"
        private const val KEY_BACKFILL_DONE_PREFIX = "backfill_done_"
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

    fun getPrinterRollWidth(): Int = store.getString(KEY_PRINTER_ROLL_WIDTH)?.toIntOrNull() ?: 58

    fun savePrinterRollWidth(widthMm: Int) {
        store.putString(KEY_PRINTER_ROLL_WIDTH, widthMm.toString())
    }

    fun hasSeenOnboarding(): Boolean = store.getString(KEY_HAS_SEEN_ONBOARDING) == "true"

    fun setHasSeenOnboarding(value: Boolean) {
        store.putString(KEY_HAS_SEEN_ONBOARDING, value.toString())
    }

    fun getPref(key: String, default: String = ""): String = store.getString(key) ?: default

    fun putPref(key: String, value: String) {
        store.putString(key, value)
    }

    var onBaseUrlChanged: (() -> Unit)? = null

    fun getBaseUrl(): String {
        val saved = store.getString(KEY_SERVER_URL)
        if (saved.isNullOrBlank()) return ChopdaHttpClient.normalizeBaseUrl(defaultBaseUrl)
        if ((saved.contains("app.digitalchopda.in") || saved.contains("api.digitalchopda.in")) &&
            !defaultBaseUrl.contains("digitalchopda.in")
        ) {
            return ChopdaHttpClient.normalizeBaseUrl(defaultBaseUrl)
        }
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
        val prevBizId = getActiveCompanyId()
        store.remove(KEY_ACCESS_TOKEN)
        store.remove(KEY_REFRESH_TOKEN)
        if (prevBizId > 0L) store.remove("$KEY_LAST_FAST_SYNC_PREFIX$prevBizId")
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

    private fun trackKnownCompanyId(companyId: Long) {
        if (companyId <= 0L) return
        val existing = store.getString("known_sync_company_ids")
            ?.split(',')
            ?.mapNotNull { it.trim().toLongOrNull() }
            ?.toMutableSet()
            ?: mutableSetOf()
        if (existing.add(companyId)) {
            store.putString("known_sync_company_ids", existing.joinToString(","))
        }
    }

    fun setActiveCompanyId(companyId: Long) {
        trackKnownCompanyId(companyId)
        store.putString(KEY_ACTIVE_COMPANY, companyId.toString())
    }

    fun getLastFastSyncTime(companyId: Long): String? =
        if (companyId > 0L) store.getString("$KEY_LAST_FAST_SYNC_PREFIX$companyId")?.takeIf { it.isNotBlank() } else null

    fun setLastFastSyncTime(companyId: Long, serverTimeIso: String?) {
        if (companyId <= 0L) return
        trackKnownCompanyId(companyId)
        val clean = serverTimeIso?.trim().orEmpty()
        if (clean.isNotBlank()) {
            store.putString("$KEY_LAST_FAST_SYNC_PREFIX$companyId", clean)
        }
    }

    fun clearLastFastSyncTime(companyId: Long) {
        if (companyId > 0L) store.remove("$KEY_LAST_FAST_SYNC_PREFIX$companyId")
    }

    fun getBackfillCursor(companyId: Long, entity: String): Long? =
        if (companyId > 0L) store.getString("$KEY_BACKFILL_CURSOR_PREFIX${companyId}_$entity")?.toLongOrNull() else null

    fun setBackfillCursor(companyId: Long, entity: String, beforeId: Long?) {
        if (companyId <= 0L) return
        val key = "$KEY_BACKFILL_CURSOR_PREFIX${companyId}_$entity"
        if (beforeId != null && beforeId > 0L) store.putString(key, beforeId.toString()) else store.remove(key)
    }

    fun isBackfillDone(companyId: Long, entity: String): Boolean =
        companyId > 0L && store.getString("$KEY_BACKFILL_DONE_PREFIX${companyId}_$entity") == "true"

    fun setBackfillDone(companyId: Long, entity: String, done: Boolean) {
        if (companyId <= 0L) return
        store.putString("$KEY_BACKFILL_DONE_PREFIX${companyId}_$entity", done.toString())
    }

    fun isTokenExpired(): Boolean {
        val token = getAccessToken()
        if (token.isBlank()) return true
        val parts = token.split(":")
        val exp = when (parts.size) {
            6 -> parts[4].toLongOrNull()
            5 -> parts[3].toLongOrNull()
            4 -> parts[2].toLongOrNull()
            else -> null
        } ?: return false
        return currentEpochMillis() > exp
    }

    fun isLoggedIn(): Boolean =
        getAccessToken().isNotEmpty() && !isTokenExpired()

    fun clear() {
        val knownIds = buildSet {
            val prevBizId = getActiveCompanyId()
            if (prevBizId > 0L) add(prevBizId)
            store.getString("known_sync_company_ids")
                ?.split(',')
                ?.mapNotNull { it.trim().toLongOrNull() }
                ?.filter { it > 0L }
                ?.let { addAll(it) }
        }
        knownIds.forEach { bizId ->
            store.remove("$KEY_LAST_FAST_SYNC_PREFIX$bizId")
            listOf("contacts", "orders", "payments", "purchases", "credit_notes", "quotations").forEach { entity ->
                store.remove("$KEY_BACKFILL_CURSOR_PREFIX${bizId}_$entity")
                store.remove("$KEY_BACKFILL_DONE_PREFIX${bizId}_$entity")
            }
        }
        store.remove("known_sync_company_ids")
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
