package com.digitalchopda.app.core.telemetry

import android.content.Context
import android.os.Build
import android.util.Log
import com.digitalchopda.app.BuildConfig
import com.digitalchopda.app.core.network.ApiClientErrorBatchRequest
import com.digitalchopda.app.core.network.ApiClientErrorEventDto
import com.digitalchopda.app.core.network.DigitalChopdaApiService
import com.google.gson.Gson
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

/**
 * Offline-resilient telemetry & correlation tracker for Android APK.
 * Persists uncaught crashes, sync failures, and printer/PDF errors to a bounded local JSONL queue
 * and flushes them in batches to `/v1/audit-logs/client-error-batch` once connectivity returns.
 */
object ClientTelemetryLogger {
    private const val TAG = "ClientTelemetryLogger"
    private const val QUEUE_FILE = "client_error_queue.jsonl"
    private const val PREFS_NAME = "dc_telemetry_prefs"
    private const val KEY_DEVICE_ID = "device_id"
    private const val MAX_QUEUED_EVENTS = 50

    private val lock = Any()
    private val gson = Gson()

    @Volatile
    var currentScreenName: String = "SplashScreen"

    @Volatile
    private var cachedDeviceId: String? = null

    fun newRequestId(): String {
        return "apk_${UUID.randomUUID().toString().replace("-", "").take(16)}"
    }

    fun getAppVersionLabel(): String {
        return "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})"
    }

    fun getDeviceId(context: Context?): String {
        cachedDeviceId?.let { return it }
        if (context == null) return "android-client"
        return synchronized(lock) {
            cachedDeviceId?.let { return@synchronized it }
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val existing = prefs.getString(KEY_DEVICE_ID, null)
            if (!existing.isNullOrBlank()) {
                cachedDeviceId = existing
                existing
            } else {
                val created = "apk_${UUID.randomUUID().toString().replace("-", "").take(16)}"
                prefs.edit().putString(KEY_DEVICE_ID, created).apply()
                cachedDeviceId = created
                created
            }
        }
    }

    private fun nowIsoUtc(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Date())
    }

    fun recordError(
        context: Context?,
        level: String = "error",
        errorCode: String,
        message: String,
        throwable: Throwable? = null,
        originScreen: String? = null,
        businessId: Long? = null,
        extra: Map<String, Any?> = emptyMap()
    ) {
        if (context == null) return
        try {
            val event = ApiClientErrorEventDto(
                requestId = newRequestId(),
                businessId = businessId,
                level = level,
                errorCode = errorCode,
                message = message.take(2000),
                stack = throwable?.stackTraceToString()?.take(8000),
                clientSource = "ANDROID_APK",
                appVersion = getAppVersionLabel(),
                originScreen = originScreen ?: currentScreenName,
                occurredAt = nowIsoUtc(),
                deviceInfo = mapOf(
                    "deviceId" to getDeviceId(context),
                    "manufacturer" to Build.MANUFACTURER,
                    "model" to Build.MODEL,
                    "sdkInt" to Build.VERSION.SDK_INT,
                    "release" to (Build.VERSION.RELEASE ?: "")
                ),
                context = extra
            )

            synchronized(lock) {
                val file = File(context.filesDir, QUEUE_FILE)
                val existingLines = if (file.exists()) {
                    file.readLines().filter { it.isNotBlank() }.takeLast(MAX_QUEUED_EVENTS - 1)
                } else {
                    emptyList()
                }
                val updated = existingLines + gson.toJson(event)
                file.writeText(updated.joinToString("\n") + "\n")
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to queue client error locally: ${e.message}")
        }
    }

    suspend fun flushPendingErrors(context: Context?, apiService: DigitalChopdaApiService?) {
        if (context == null || apiService == null) return
        val pending: List<ApiClientErrorEventDto> = synchronized(lock) {
            val file = File(context.filesDir, QUEUE_FILE)
            if (!file.exists()) return
            file.readLines()
                .filter { it.isNotBlank() }
                .mapNotNull { line ->
                    try {
                        gson.fromJson(line, ApiClientErrorEventDto::class.java)
                    } catch (_: Exception) {
                        null
                    }
                }
        }

        if (pending.isEmpty()) return

        try {
            val batch = pending.take(MAX_QUEUED_EVENTS)
            val res = apiService.uploadClientErrorBatch(ApiClientErrorBatchRequest(events = batch))
            if (res.isSuccessful) {
                synchronized(lock) {
                    val file = File(context.filesDir, QUEUE_FILE)
                    if (file.exists()) {
                        val remaining = file.readLines().filter { it.isNotBlank() }.drop(batch.size)
                        if (remaining.isEmpty()) {
                            file.delete()
                        } else {
                            file.writeText(remaining.joinToString("\n") + "\n")
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.d(TAG, "Deferred client error flush (offline/server unavailable): ${e.message}")
        }
    }
}
