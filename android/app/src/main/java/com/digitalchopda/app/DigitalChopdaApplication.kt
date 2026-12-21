package com.digitalchopda.app

import android.app.Activity
import android.app.Application
import android.os.Bundle
import java.util.concurrent.atomic.AtomicInteger
import com.digitalchopda.app.core.document.InvoicePdfGenerator
import com.digitalchopda.app.core.network.InstantNetworkSyncMonitor
import com.digitalchopda.app.core.network.RealtimeEventSubscriber
import com.digitalchopda.app.core.printer.BluetoothPrinterManager
import com.digitalchopda.app.core.security.BiometricAuthManager
import com.digitalchopda.app.core.security.TokenStorage
import com.digitalchopda.app.data.work.InvoiceSyncWorker
import com.digitalchopda.shared.AndroidContextHolder
import com.digitalchopda.shared.ChopdaAppContainer
import com.digitalchopda.shared.core.telemetry.ClientTelemetryLogger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

class DigitalChopdaApplication : Application() {

    private val _toastEvents = MutableSharedFlow<Pair<String, Boolean>>(
        extraBufferCapacity = 16,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val toastEvents: SharedFlow<Pair<String, Boolean>> = _toastEvents.asSharedFlow()

    internal fun emitToast(message: String, isError: Boolean): Boolean {
        if (_toastEvents.subscriptionCount.value <= 0) return false
        return _toastEvents.tryEmit(message to isError)
    }

    internal val tokenStorage: TokenStorage by lazy { TokenStorage(this) }

    val pdfGenerator: InvoicePdfGenerator by lazy { InvoicePdfGenerator(this) }

    val printerManager: BluetoothPrinterManager by lazy { BluetoothPrinterManager(this) }

    val biometricAuthManager: BiometricAuthManager by lazy { BiometricAuthManager(this) }

    val sharedContainer: ChopdaAppContainer by lazy {
        createAndroidSharedContainer(this)
    }

    companion object {
        lateinit var instance: DigitalChopdaApplication
            private set
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
        AndroidContextHolder.applicationContext = this.applicationContext

        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            android.util.Log.e("DigitalChopda", "CRITICAL UNCAUGHT EXCEPTION on ${thread.name}: ${throwable.message}", throwable)
            ClientTelemetryLogger.recordError(
                store = sharedContainer.keyValueStore,
                level = "fatal",
                errorCode = "ANDROID_UNCAUGHT_EXCEPTION",
                message = "Uncaught on ${thread.name}: ${throwable.message ?: throwable.javaClass.simpleName}",
                throwable = throwable,
                businessId = sharedContainer.tokenStorage.getActiveCompanyId().takeIf { it > 0 }
            )
            defaultHandler?.uncaughtException(thread, throwable)
        }

        // Pause SSE cleanly when app goes to background (0 started activities) to save battery & mobile data
        val startedActivities = AtomicInteger(0)
        registerActivityLifecycleCallbacks(object : ActivityLifecycleCallbacks {
            override fun onActivityStarted(activity: Activity) {
                if (startedActivities.incrementAndGet() == 1) {
                    RealtimeEventSubscriber.start(this@DigitalChopdaApplication)
                }
            }

            override fun onActivityStopped(activity: Activity) {
                if (startedActivities.decrementAndGet() <= 0) {
                    startedActivities.set(0)
                    RealtimeEventSubscriber.stop()
                }
            }

            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit
            override fun onActivityResumed(activity: Activity) = Unit
            override fun onActivityPaused(activity: Activity) = Unit
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
            override fun onActivityDestroyed(activity: Activity) = Unit
        })

        // Warm shared Room KMP, WorkManager, and SSE off the UI main thread
        CoroutineScope(Dispatchers.Default).launch {
            try {
                sharedContainer.companyRepository.getActiveCompany()
                InvoiceSyncWorker.schedulePeriodicSync(this@DigitalChopdaApplication)
                com.digitalchopda.app.data.work.HistoryBackfillWorker.schedulePeriodicBackfill(this@DigitalChopdaApplication)
                InstantNetworkSyncMonitor.start(this@DigitalChopdaApplication)
                ClientTelemetryLogger.flushPendingErrors(
                    sharedContainer.keyValueStore,
                    sharedContainer.apiService
                )
            } catch (e: Exception) {
                android.util.Log.w("DigitalChopda", "Background service initialization warning", e)
            }
        }
    }
}
