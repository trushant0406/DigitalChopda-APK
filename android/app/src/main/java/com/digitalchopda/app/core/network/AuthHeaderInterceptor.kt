package com.digitalchopda.app.core.network

import android.content.Context
import android.util.Log
import com.digitalchopda.app.core.security.TokenStorage
import com.digitalchopda.app.core.telemetry.ClientTelemetryLogger
import okhttp3.HttpUrl
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Injects Central Depot Security Badge (Bearer JWT) and
 * Multi-Tenancy Stamp (X-Business-Id) into every outgoing request.
 *
 * Provides Intelligent Multi-Host Auto-Failover:
 * If the active local/dev server host is unreachable, it automatically cycles
 * through candidate hosts (Tailscale, Office Wi-Fi, Emulator loopback, and local host)
 * without failing user operations.
 */
class AuthHeaderInterceptor(
    private val tokenStorage: TokenStorage,
    private val context: Context? = null
) : Interceptor {

    companion object {
        private const val TAG = "AuthHeaderInterceptor"

        /**
         * Candidate local/development Depot hosts ordered by priority.
         */
        val DEV_CANDIDATE_HOSTS = listOf(
            "100.99.250.0", // 1. Tailscale Dev Mesh (Primary)
            "192.168.1.118", // 2. Local Wi-Fi LAN
            "127.0.0.1",    // 3. Local loopback (with adb reverse - zero latency)
            "10.74.4.212",  // 4. Secondary Office LAN
            "10.0.2.2",     // 5. Android Emulator host loopback
            "localhost"
        )

        @Volatile
        var activeHostOverride: String? = null

        private val refreshClient: OkHttpClient by lazy {
            OkHttpClient.Builder()
                .connectTimeout(6, TimeUnit.SECONDS)
                .readTimeout(6, TimeUnit.SECONDS)
                .writeTimeout(6, TimeUnit.SECONDS)
                .build()
        }

        private val refreshLock = Any()

        fun tryRefreshOrClearOnReject(
            tokenStorage: TokenStorage,
            sampleUrl: HttpUrl,
            failedToken: String
        ): String? {
            if (failedToken.isBlank()) return null
            synchronized(refreshLock) {
                val currentToken = tokenStorage.getAccessToken()
                if (currentToken.isNotBlank() && currentToken != failedToken) {
                    return currentToken
                }
                val refreshPath = if (sampleUrl.encodedPath.contains("/v1/")) {
                    "/v1/auth/refresh"
                } else {
                    "/api/auth/refresh"
                }
                val refreshUrl = sampleUrl.newBuilder()
                    .encodedPath(refreshPath)
                    .query(null)
                    .fragment(null)
                    .build()
                val refreshTok = tokenStorage.getRefreshToken().ifBlank { failedToken }
                val payload = JSONObject().apply {
                    put("refreshToken", refreshTok)
                    put("token", failedToken)
                }.toString()

                return try {
                    val req = Request.Builder()
                        .url(refreshUrl)
                        .post(payload.toRequestBody("application/json; charset=utf-8".toMediaType()))
                        .header("Accept", "application/json")
                        .build()
                    val res = refreshClient.newCall(req).execute()
                    res.use { r ->
                        if (r.isSuccessful) {
                            val bodyStr = r.body?.string().orEmpty()
                            val json = JSONObject(bodyStr)
                            val newTok = json.optString("token", "")
                            val newRef = json.optString("refreshToken", "").ifBlank { newTok }
                            if (newTok.isNotBlank()) {
                                tokenStorage.saveTokens(newTok, newRef)
                                Log.i(TAG, "JWT access token rotated silently via /auth/refresh")
                                return newTok
                            }
                        } else if (r.code == 401 || r.code == 403 || r.code == 400) {
                            Log.w(TAG, "Refresh token rejected (${r.code}). Clearing session tokens.")
                            tokenStorage.clearTokens()
                        }
                        null
                    }
                } catch (e: Exception) {
                    Log.d(TAG, "Token refresh deferred due to network/parse issue: ${e.message}")
                    null
                }
            }
        }
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val builder = original.newBuilder()

        // 1. Bearer Token Authorization
        val token = tokenStorage.getAccessToken()
        if (token.isNotBlank()) {
            builder.header("Authorization", "Bearer $token")
        }

        // 2. Multi-Tenant Business Context Isolation
        val businessId = tokenStorage.getActiveCompanyId()
        if (businessId > 0) {
            builder.header("X-Business-Id", businessId.toString())
        }

        // 3. Accept Header (Respect custom Accept like application/pdf if already specified)
        if (original.header("Accept") == null) {
            builder.header("Accept", "application/json")
        }

        // 4. Enterprise Traceability Headers (Web/APK -> Backend -> PDF Worker)
        if (original.header("X-Request-Id") == null) {
            builder.header("X-Request-Id", ClientTelemetryLogger.newRequestId())
        }
        builder.header("X-Client-Source", "ANDROID_APK")
        builder.header("X-App-Version", ClientTelemetryLogger.getAppVersionLabel())
        builder.header("X-Screen-Name", ClientTelemetryLogger.currentScreenName)
        builder.header("X-Device-Id", ClientTelemetryLogger.getDeviceId(context))

        var requestToExecute = builder.build()
        val originalHost = requestToExecute.url.host

        // If the original host is part of the local dev candidates, apply any known working override
        val isDevHost = DEV_CANDIDATE_HOSTS.contains(originalHost)
        val currentOverride = activeHostOverride
        if (isDevHost && currentOverride != null && currentOverride != originalHost) {
            val rewrittenUrl = requestToExecute.url.newBuilder().host(currentOverride).build()
            requestToExecute = requestToExecute.newBuilder().url(rewrittenUrl).build()
        }

        return try {
            var response = chain.proceed(requestToExecute)
            val reqPath = requestToExecute.url.encodedPath
            val isAuthRoute = reqPath.contains("/auth/login") ||
                reqPath.contains("/auth/refresh") ||
                reqPath.contains("/auth/register") ||
                reqPath.contains("/auth/verify")
            if (response.code == 401 && token.isNotBlank() && !isAuthRoute) {
                val refreshed = tryRefreshOrClearOnReject(tokenStorage, requestToExecute.url, token)
                if (!refreshed.isNullOrBlank()) {
                    response.close()
                    val retriedReq = requestToExecute.newBuilder()
                        .header("Authorization", "Bearer $refreshed")
                        .build()
                    response = chain.proceed(retriedReq)
                }
            }
            if (isDevHost && response.isSuccessful) {
                activeHostOverride = requestToExecute.url.host
            }
            response
        } catch (e: Exception) {
            if (!isDevHost) {
                throw e
            }

            Log.w(TAG, "Request to ${requestToExecute.url.host} failed (${e.message}). Attempting multi-host failover...")

            val failedHost = requestToExecute.url.host
            val remainingCandidates = DEV_CANDIDATE_HOSTS.filter { it != failedHost && it != "localhost" }

            var lastException: Exception = e
            for (candidateHost in remainingCandidates) {
                try {
                    val failoverUrl = requestToExecute.url.newBuilder().host(candidateHost).build()
                    val failoverReq = requestToExecute.newBuilder().url(failoverUrl).build()
                    Log.i(TAG, "Trying failover host: $candidateHost ...")
                    val response = chain.proceed(failoverReq)
                    if (response.isSuccessful || response.code < 500) {
                        Log.i(TAG, "🟢 Failover successful! Connected to Depot on $candidateHost")
                        activeHostOverride = candidateHost
                        return response
                    }
                } catch (candidateEx: Exception) {
                    lastException = candidateEx
                    Log.d(TAG, "Candidate host $candidateHost failed: ${candidateEx.message}")
                }
            }

            throw lastException
        }
    }
}
