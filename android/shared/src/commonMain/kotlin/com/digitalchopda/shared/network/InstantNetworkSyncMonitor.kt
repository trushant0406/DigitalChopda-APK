package com.digitalchopda.shared.network

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object InstantNetworkSyncMonitor {
    private val _isOnline = MutableStateFlow(true)
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    var onManualSyncRequested: (() -> Unit)? = null

    fun setOnline(online: Boolean) {
        _isOnline.value = online
    }

    fun setSyncing(syncing: Boolean) {
        _isSyncing.value = syncing
    }

    fun triggerManualSync(unused: Any? = null) {
        onManualSyncRequested?.invoke()
    }
}
