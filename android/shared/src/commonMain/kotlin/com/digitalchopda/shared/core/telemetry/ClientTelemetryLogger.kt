package com.digitalchopda.shared.core.telemetry

import com.digitalchopda.shared.SecureKeyValueStore
import com.digitalchopda.shared.currentEpochMillis
import com.digitalchopda.shared.generateUuid
import com.digitalchopda.shared.getDevicePlatformKey
import com.digitalchopda.shared.getPlatformName
import com.digitalchopda.shared.network.ApiClientErrorBatchRequest
import com.digitalchopda.shared.network.ApiClientErrorEventDto
import com.digitalchopda.shared.network.ChopdaApiService
import com.digitalchopda.shared.platformFormatDate
import com.digitalchopda.shared.platformLog
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive

object ClientTelemetryLogger {
    private const val TAG = "ClientTelemetryLogger"
    private const val KEY_DEVICE_ID = "dc_telemetry_device_id"
    private const val KEY_ERROR_QUEUE = "dc_telemetry_error_queue"
    private const val MAX_QUEUED_EVENTS = 50

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    var currentScreenName: String = "SplashScreen"
    var appVersionLabel: String = "1.0.5 (5)"
    private var cachedDeviceId: String? = null

    fun newRequestId(): String =
        "${getDevicePlatformKey()}_${generateUuid().replace("-", "").take(16)}"

    fun getDeviceId(store: SecureKeyValueStore?): String {
        cachedDeviceId?.let { return it }
        val existing = store?.getString(KEY_DEVICE_ID)
        if (!existing.isNullOrBlank()) {
            cachedDeviceId = existing
            return existing
        }
        val created = "${getDevicePlatformKey()}_${generateUuid().replace("-", "").take(16)}"
        store?.putString(KEY_DEVICE_ID, created)
        cachedDeviceId = created
        return created
    }

    fun recordError(
        store: SecureKeyValueStore?,
        level: String = "error",
        errorCode: String,
        message: String,
        throwable: Throwable? = null,
        originScreen: String? = null,
        businessId: Long? = null
    ) {
        if (store == null) return
        runCatching {
            val event = ApiClientErrorEventDto(
                requestId = newRequestId(),
                businessId = businessId,
                level = level,
                errorCode = errorCode,
                message = message.take(2000),
                stack = throwable?.stackTraceToString()?.take(8000),
                clientSource = if (getDevicePlatformKey() == "ios") "IOS_APP" else "ANDROID_APK",
                appVersion = appVersionLabel,
                originScreen = originScreen ?: currentScreenName,
                occurredAt = platformFormatDate(currentEpochMillis(), "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", utc = true),
                deviceInfo = mapOf(
                    "deviceId" to JsonPrimitive(getDeviceId(store)),
                    "platform" to JsonPrimitive(getPlatformName())
                )
            )
            val existing = loadQueue(store).takeLast(MAX_QUEUED_EVENTS - 1)
            store.putString(KEY_ERROR_QUEUE, json.encodeToString(existing + event))
        }.onFailure {
            platformLog("warn", TAG, "Failed to queue error: ${it.message}")
        }
    }

    private fun loadQueue(store: SecureKeyValueStore): List<ApiClientErrorEventDto> {
        val raw = store.getString(KEY_ERROR_QUEUE).orEmpty()
        if (raw.isBlank()) return emptyList()
        return runCatching { json.decodeFromString<List<ApiClientErrorEventDto>>(raw) }.getOrDefault(emptyList())
    }

    suspend fun flushPendingErrors(store: SecureKeyValueStore?, apiService: ChopdaApiService?) {
        if (store == null || apiService == null) return
        val pending = loadQueue(store)
        if (pending.isEmpty()) return
        runCatching {
            val batch = pending.take(MAX_QUEUED_EVENTS)
            val res = apiService.uploadClientErrorBatch(ApiClientErrorBatchRequest(events = batch))
            if (res.isSuccessful) {
                val remaining = pending.drop(batch.size)
                if (remaining.isEmpty()) store.remove(KEY_ERROR_QUEUE)
                else store.putString(KEY_ERROR_QUEUE, json.encodeToString(remaining))
            }
        }
    }
}
