package com.digitalchopda.app.core.network

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.ConcurrentHashMap

data class SyncEvent(
    val entity: String,
    val action: String = "mutate",
    val id: String? = null,
    val businessId: Long = 0L,
    val timestampMs: Long = System.currentTimeMillis()
)

/**
 * Coordinates SSE connectivity and per-entity sync freshness so screen transitions
 * and background heartbeats avoid redundant REST pulls when Room is already up to date.
 */
object SyncCoordinator {

    private val _isSseConnected = MutableStateFlow(false)
    val isSseConnected: StateFlow<Boolean> = _isSseConnected.asStateFlow()

    private val _events = MutableSharedFlow<SyncEvent>(extraBufferCapacity = 64)
    val events: SharedFlow<SyncEvent> = _events.asSharedFlow()

    private val lastSyncByKey = ConcurrentHashMap<String, Long>()

    fun setSseConnected(connected: Boolean) {
        _isSseConnected.value = connected
    }

    fun emitEvent(
        entity: String,
        action: String = "mutate",
        id: String? = null,
        businessId: Long = 0L
    ) {
        _events.tryEmit(SyncEvent(entity = entity.lowercase(), action = action.lowercase(), id = id, businessId = businessId))
    }

    fun markSynced(key: String, timestampMs: Long = System.currentTimeMillis()) {
        lastSyncByKey[key] = timestampMs
    }

    fun markFastSynced(companyId: Long, timestampMs: Long = System.currentTimeMillis()) {
        lastSyncByKey["fastSync:$companyId"] = timestampMs
        lastSyncByKey["contacts:$companyId"] = timestampMs
        lastSyncByKey["products:$companyId"] = timestampMs
        lastSyncByKey["invoices:$companyId"] = timestampMs
        lastSyncByKey["quotations:$companyId"] = timestampMs
        lastSyncByKey["creditNotes:$companyId"] = timestampMs
        lastSyncByKey["purchases:$companyId"] = timestampMs
        lastSyncByKey["payments:$companyId"] = timestampMs
    }

    fun shouldSyncScreenEntry(key: String, minFreshMs: Long = 25_000L): Boolean {
        val last = lastSyncByKey[key] ?: return true
        val elapsed = System.currentTimeMillis() - last
        val effectiveWindowMs = if (_isSseConnected.value) maxOf(minFreshMs, 45_000L) else minFreshMs
        return elapsed >= effectiveWindowMs
    }

    fun reset() {
        lastSyncByKey.clear()
        _isSseConnected.value = false
    }
}
