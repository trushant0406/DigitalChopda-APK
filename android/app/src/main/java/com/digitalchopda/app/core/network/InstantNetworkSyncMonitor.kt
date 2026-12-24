package com.digitalchopda.app.core.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.digitalchopda.app.data.work.InvoiceSyncWorker
import com.digitalchopda.shared.core.network.SyncCoordinator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Enterprise Zero-Latency Multi-Trigger Network Reconnect Sync Monitor (Pillar 1)
 *
 * Automatically monitors device internet connectivity via ConnectivityManager.NetworkCallback:
 * 1. The instant internet connection is restored (WiFi, Cellular, Ethernet), this monitor
 *    debounces (1.2s) and triggers [InvoiceSyncWorker.enqueueImmediateSync] ASAP.
 * 2. Hooks into Application.ActivityLifecycleCallbacks to flush outbox immediately upon app foregrounding.
 * 3. Maintains a lightweight 45-second coroutine heartbeat pulse while the app is active in foreground,
 *    pulling remote depot updates (invoices, payments, contacts) silently in the background.
 * 4. Exposes [isOnline], [isSyncing], and [lastSyncTimestamp] StateFlows for real-time UI observability.
 */
object InstantNetworkSyncMonitor {

    private const val TAG = "NetworkSyncMonitor"
    private const val DEBOUNCE_MILLIS = 1200L
    private const val FOREGROUND_PULSE_NO_SSE_MS = 60_000L
    private const val FOREGROUND_PULSE_SSE_FALLBACK_MS = 180_000L

    private val mainHandler = Handler(Looper.getMainLooper())
    private var pendingSyncRunnable: Runnable? = null
    private var isRegistered = false

    private val monitorScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var pulseJob: Job? = null

    private val _isOnline = MutableStateFlow(true)
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _lastSyncTimestamp = MutableStateFlow(System.currentTimeMillis())
    val lastSyncTimestamp: StateFlow<Long> = _lastSyncTimestamp.asStateFlow()

    fun start(context: Context) {
        if (isRegistered) return
        val appContext = context.applicationContext

        try {
            val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            if (cm != null) {
                // Check initial network state against the app's active default network
                _isOnline.value = isCurrentlyOnline(cm)

                // Use registerDefaultNetworkCallback so secondary networks (e.g., LTE handoff,
                // split-tunnel VPN reconnect) dropping cannot falsely flip the app to offline mode.
                cm.registerDefaultNetworkCallback(object : ConnectivityManager.NetworkCallback() {
                    override fun onAvailable(network: Network) {
                        val online = isNetworkValidated(cm, network) || isCurrentlyOnline(cm)
                        val wasOffline = !_isOnline.value
                        _isOnline.value = online
                        if (online) {
                            Log.i(TAG, "🟢 Default network available (wasOffline=$wasOffline). Scheduling immediate outbox sync.")
                            scheduleDebouncedSync(appContext)
                        }
                    }

                    override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
                        val online = isCapabilitiesValidated(capabilities) || isCurrentlyOnline(cm)
                        val wasOffline = !_isOnline.value
                        _isOnline.value = online
                        if (online && wasOffline) {
                            Log.d(TAG, "📶 Default network validated after offline transition. Scheduling sync.")
                            scheduleDebouncedSync(appContext)
                        }
                    }

                    override fun onLost(network: Network) {
                        val active = cm.activeNetwork
                        val stillOnline = active != null && active != network && isNetworkValidated(cm, active)
                        _isOnline.value = stillOnline
                        if (stillOnline) {
                            Log.d(TAG, "🔄 Previous default network lost, but active network $active is still online.")
                        } else {
                            Log.w(TAG, "🔴 Internet connection lost. Transactions will queue offline safely.")
                        }
                    }
                })

                isRegistered = true
                Log.i(TAG, "InstantNetworkSyncMonitor registered successfully with ConnectivityManager (online=${_isOnline.value}).")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to register network callback: ${e.message}", e)
        }

        // Hook into Application.ActivityLifecycleCallbacks to flush outbox and start/stop 45s pulse
        if (appContext is android.app.Application) {
            appContext.registerActivityLifecycleCallbacks(object : android.app.Application.ActivityLifecycleCallbacks {
                private var resumedActivities = 0

                override fun onActivityResumed(activity: android.app.Activity) {
                    resumedActivities++
                    if (resumedActivities == 1) {
                        refreshOnlineState(appContext)
                        Log.d(TAG, "📱 App entered foreground (online=${_isOnline.value}). Checking and flushing outbox sync.")
                        scheduleDebouncedSync(appContext)
                        startForegroundPulse(appContext)
                    }
                }

                override fun onActivityPaused(activity: android.app.Activity) {
                    resumedActivities = (resumedActivities - 1).coerceAtLeast(0)
                    if (resumedActivities == 0) {
                        Log.d(TAG, "📱 App entered background. Pausing foreground sync pulse.")
                        stopForegroundPulse()
                    }
                }

                override fun onActivityCreated(activity: android.app.Activity, savedInstanceState: android.os.Bundle?) {}
                override fun onActivityStarted(activity: android.app.Activity) {}
                override fun onActivityStopped(activity: android.app.Activity) {}
                override fun onActivitySaveInstanceState(activity: android.app.Activity, outState: android.os.Bundle) {}
                override fun onActivityDestroyed(activity: android.app.Activity) {}
            })
        }
    }

    private fun startForegroundPulse(context: Context) {
        pulseJob?.cancel()
        pulseJob = monitorScope.launch {
            while (isActive) {
                val intervalMs = if (SyncCoordinator.isSseConnected.value) {
                    FOREGROUND_PULSE_SSE_FALLBACK_MS
                } else {
                    FOREGROUND_PULSE_NO_SSE_MS
                }
                delay(intervalMs)
                refreshOnlineState(context)
                if (_isOnline.value) {
                    Log.d(TAG, "💓 Foreground fallback pulse (${intervalMs / 1000}s) triggering outbox & delta sync.")
                    mainHandler.post {
                        InvoiceSyncWorker.enqueueImmediateSync(context)
                    }
                }
            }
        }
    }

    private fun stopForegroundPulse() {
        pulseJob?.cancel()
        pulseJob = null
    }

    fun triggerManualSync(context: Context) {
        refreshOnlineState(context)
        Log.i(TAG, "⚡ Manual outbox flush & sync requested (online=${_isOnline.value}).")
        mainHandler.post {
            InvoiceSyncWorker.enqueueImmediateSync(context)
        }
    }

    fun refreshOnlineState(context: Context): Boolean {
        val cm = context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return _isOnline.value
        val online = isCurrentlyOnline(cm)
        _isOnline.value = online
        return online
    }

    private fun isCurrentlyOnline(cm: ConnectivityManager): Boolean {
        val activeNetwork = cm.activeNetwork ?: return false
        return isNetworkValidated(cm, activeNetwork)
    }

    private fun isNetworkValidated(cm: ConnectivityManager, network: Network): Boolean {
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return isCapabilitiesValidated(caps)
    }

    private fun isCapabilitiesValidated(caps: NetworkCapabilities): Boolean {
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    fun setSyncing(syncing: Boolean) {
        _isSyncing.value = syncing
        if (!syncing) {
            _lastSyncTimestamp.value = System.currentTimeMillis()
        }
    }

    private fun scheduleDebouncedSync(context: Context) {
        val appCtx = context.applicationContext
        pendingSyncRunnable?.let { mainHandler.removeCallbacks(it) }
        val runnable = Runnable {
            pendingSyncRunnable = null
            if (_isOnline.value) {
                InvoiceSyncWorker.enqueueImmediateSync(appCtx)
            }
        }
        pendingSyncRunnable = runnable
        mainHandler.postDelayed(runnable, DEBOUNCE_MILLIS)
    }
}
