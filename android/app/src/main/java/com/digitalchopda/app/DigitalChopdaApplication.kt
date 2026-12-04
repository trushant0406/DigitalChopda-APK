package com.digitalchopda.app

import android.app.Application
import com.digitalchopda.app.core.document.InvoicePdfGenerator
import com.digitalchopda.app.core.network.DigitalChopdaApiService
import com.digitalchopda.app.core.network.NetworkClient
import com.digitalchopda.app.core.printer.BluetoothPrinterManager
import com.digitalchopda.app.core.security.TokenStorage
import com.digitalchopda.app.data.local.database.ChopdaDatabase
import com.digitalchopda.app.data.repository.AuthRepository
import com.digitalchopda.app.data.repository.BillingRepository
import com.digitalchopda.app.data.repository.CompanyRepository
import com.digitalchopda.app.data.repository.CustomerRepository
import com.digitalchopda.app.data.repository.InventoryRepository
import com.digitalchopda.app.data.repository.LeadRepository

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class DigitalChopdaApplication : Application() {

    val database: ChopdaDatabase by lazy { ChopdaDatabase.getInstance(this) }

    val tokenStorage: TokenStorage by lazy { TokenStorage(this) }

    val apiService: DigitalChopdaApiService by lazy { NetworkClient.getApiService(tokenStorage, this) }

    val pdfGenerator: InvoicePdfGenerator by lazy { InvoicePdfGenerator(this) }

    val printerManager: BluetoothPrinterManager by lazy { BluetoothPrinterManager(this) }

    val companyRepository: CompanyRepository by lazy { CompanyRepository(database, tokenStorage, apiService) }

    val billingRepository: BillingRepository by lazy { BillingRepository(database, apiService) }

    val inventoryRepository: InventoryRepository by lazy { InventoryRepository(database, apiService) }

    val leadRepository: LeadRepository by lazy { LeadRepository(database) }

    val customerRepository: CustomerRepository by lazy { CustomerRepository(database, apiService) }

    val quotationRepository: com.digitalchopda.app.data.repository.QuotationRepository by lazy {
        com.digitalchopda.app.data.repository.QuotationRepository(database, apiService)
    }

    val creditNoteRepository: com.digitalchopda.app.data.repository.CreditNoteRepository by lazy {
        com.digitalchopda.app.data.repository.CreditNoteRepository(database, apiService)
    }

    val productRepository: com.digitalchopda.app.data.repository.ProductRepository by lazy {
        com.digitalchopda.app.data.repository.ProductRepository(database, apiService)
    }

    val purchaseRepository: com.digitalchopda.app.data.repository.PurchaseRepository by lazy {
        com.digitalchopda.app.data.repository.PurchaseRepository(database, apiService)
    }

    val treasuryRepository: com.digitalchopda.app.data.repository.TreasuryRepository by lazy {
        com.digitalchopda.app.data.repository.TreasuryRepository(database, apiService)
    }

    val authRepository: AuthRepository by lazy {
        AuthRepository(
            tokenStorage = tokenStorage,
            apiService = apiService,
            db = database,
            billingRepository = billingRepository,
            quotationRepository = quotationRepository,
            customerRepository = customerRepository,
            productRepository = productRepository,
            purchaseRepository = purchaseRepository,
            creditNoteRepository = creditNoteRepository,
            companyRepository = companyRepository
        )
    }

    val languageManager: com.digitalchopda.app.core.localization.LanguageManager by lazy {
        com.digitalchopda.app.core.localization.LanguageManager(this)
    }

    val biometricAuthManager: com.digitalchopda.app.core.security.BiometricAuthManager by lazy {
        com.digitalchopda.app.core.security.BiometricAuthManager(this)
    }

    val sharedContainer: com.digitalchopda.shared.ChopdaAppContainer by lazy {
        createAndroidSharedContainer(this)
    }

    companion object {
        lateinit var instance: DigitalChopdaApplication
            private set
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
        com.digitalchopda.shared.AndroidContextHolder.applicationContext = this.applicationContext
        com.digitalchopda.app.core.designsystem.ThemeManager.init(this)

        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            android.util.Log.e("DigitalChopda", "CRITICAL UNCAUGHT EXCEPTION on ${thread.name}: ${throwable.message}", throwable)
            com.digitalchopda.app.core.telemetry.ClientTelemetryLogger.recordError(
                context = this@DigitalChopdaApplication,
                level = "fatal",
                errorCode = "ANDROID_UNCAUGHT_EXCEPTION",
                message = "Uncaught on ${thread.name}: ${throwable.message ?: throwable.javaClass.simpleName}",
                throwable = throwable,
                businessId = tokenStorage.getActiveCompanyId().takeIf { it > 0 }
            )
            defaultHandler?.uncaughtException(thread, throwable)
        }

        // Warm shared Room KMP, WorkManager, SSE, and soundbox off the UI main thread
        CoroutineScope(Dispatchers.Default).launch {
            try {
                sharedContainer.companyRepository.getActiveCompany()
                com.digitalchopda.app.core.sound.SoundEffectsManager.init(this@DigitalChopdaApplication)
                com.digitalchopda.app.data.work.InvoiceSyncWorker.schedulePeriodicSync(this@DigitalChopdaApplication)
                com.digitalchopda.app.core.network.InstantNetworkSyncMonitor.start(this@DigitalChopdaApplication)
                com.digitalchopda.app.core.network.RealtimeEventSubscriber.start(this@DigitalChopdaApplication)
                com.digitalchopda.shared.core.telemetry.ClientTelemetryLogger.flushPendingErrors(
                    sharedContainer.keyValueStore,
                    sharedContainer.apiService
                )
            } catch (e: Exception) {
                android.util.Log.w("DigitalChopda", "Background service initialization warning", e)
            }
        }
    }
}
