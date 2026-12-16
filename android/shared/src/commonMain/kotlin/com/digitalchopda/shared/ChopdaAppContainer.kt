package com.digitalchopda.shared

import androidx.compose.runtime.staticCompositionLocalOf
import com.digitalchopda.shared.core.localization.LanguageManager
import com.digitalchopda.shared.core.security.TokenStorage
import com.digitalchopda.shared.data.local.database.ChopdaDatabase
import com.digitalchopda.shared.data.repository.AuthRepository
import com.digitalchopda.shared.data.repository.BillingRepository
import com.digitalchopda.shared.data.repository.CompanyRepository
import com.digitalchopda.shared.data.repository.CreditNoteRepository
import com.digitalchopda.shared.data.repository.CustomerRepository
import com.digitalchopda.shared.data.repository.InventoryRepository
import com.digitalchopda.shared.data.repository.LeadRepository
import com.digitalchopda.shared.data.repository.ProductRepository
import com.digitalchopda.shared.data.repository.PurchaseRepository
import com.digitalchopda.shared.data.repository.QuotationRepository
import com.digitalchopda.shared.data.repository.TreasuryRepository
import com.digitalchopda.shared.network.ChopdaApiService
import com.digitalchopda.shared.network.ChopdaHttpClient

class ChopdaAppContainer(
    val keyValueStore: SecureKeyValueStore,
    val pdfStorage: PdfScratchStorage,
    val shareLauncher: ShareLauncher,
    val upiLauncher: UpiLauncher,
    val biometricAuthenticator: BiometricAuthenticator,
    val feedbackDriver: FeedbackDriver,
    val soundEffectsDriver: SoundEffectsDriver,
    val thermalPrinterDriver: ThermalPrinterDriver,
    val syncTrigger: BackgroundSyncTrigger,
    val database: ChopdaDatabase = ChopdaDatabase.getInstance(),
    defaultBaseUrl: String = ChopdaHttpClient.DEFAULT_PROD_BASE_URL,
    val appVersionNameValue: String = appVersionName(),
    val appVersionCodeValue: Int = appVersionCode(),
    val isDebug: Boolean = isDebugBuild(),
    val distributionChannel: String = "play"
) {
    val tokenStorage: TokenStorage = TokenStorage(keyValueStore, defaultBaseUrl)

    private var cachedHttpClientUrl: String? = null
    private var cachedHttpClient: io.ktor.client.HttpClient? = null

    init {
        com.digitalchopda.shared.core.telemetry.ClientTelemetryLogger.appVersionLabel =
            "$appVersionNameValue ($appVersionCodeValue)"
        tokenStorage.onBaseUrlChanged = {
            cachedHttpClient?.close()
            cachedHttpClient = null
            cachedHttpClientUrl = null
        }
    }

    val apiService: ChopdaApiService = ChopdaApiService(
        httpClientProvider = {
            val currentUrl = tokenStorage.getBaseUrl()
            val existing = cachedHttpClient
            if (existing != null && cachedHttpClientUrl == currentUrl) {
                existing
            } else {
                ChopdaHttpClient.create(
                    baseUrlProvider = { tokenStorage.getBaseUrl() },
                    tokenProvider = { tokenStorage.getAccessToken().takeIf { it.isNotBlank() } },
                    companyIdProvider = { tokenStorage.getActiveCompanyId() },
                    clientSourceProvider = { if (getDevicePlatformKey() == "ios") "IOS_APP" else "ANDROID_APK" },
                    appVersionProvider = { "$appVersionNameValue ($appVersionCodeValue)" },
                    screenNameProvider = { com.digitalchopda.shared.core.telemetry.ClientTelemetryLogger.currentScreenName },
                    deviceIdProvider = { com.digitalchopda.shared.core.telemetry.ClientTelemetryLogger.getDeviceId(keyValueStore) },
                    requestIdProvider = { com.digitalchopda.shared.core.telemetry.ClientTelemetryLogger.newRequestId() }
                ).also {
                    cachedHttpClient = it
                    cachedHttpClientUrl = currentUrl
                }
            }
        }
    )

    var isSessionAuthenticated: Boolean = false

    val languageManager: LanguageManager by lazy { LanguageManager(keyValueStore) }

    val companyRepository: CompanyRepository by lazy {
        CompanyRepository(database, tokenStorage, apiService, pdfStorage, syncTrigger)
    }
    val billingRepository: BillingRepository by lazy {
        BillingRepository(
            database,
            apiService,
            pdfStorage,
            deviceIdProvider = { com.digitalchopda.shared.core.telemetry.ClientTelemetryLogger.getDeviceId(keyValueStore) }
        )
    }
    val inventoryRepository: InventoryRepository by lazy {
        InventoryRepository(database, apiService)
    }
    val leadRepository: LeadRepository by lazy { LeadRepository(database) }
    val customerRepository: CustomerRepository by lazy {
        CustomerRepository(database, apiService)
    }
    val quotationRepository: QuotationRepository by lazy {
        QuotationRepository(database, apiService)
    }
    val creditNoteRepository: CreditNoteRepository by lazy {
        CreditNoteRepository(database, apiService, pdfStorage)
    }
    val productRepository: ProductRepository by lazy {
        ProductRepository(database, apiService, pdfStorage)
    }
    val purchaseRepository: PurchaseRepository by lazy {
        PurchaseRepository(database, apiService, pdfStorage)
    }
    val treasuryRepository: TreasuryRepository by lazy {
        TreasuryRepository(database, apiService)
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
            companyRepository = companyRepository,
            pdfStorage = pdfStorage,
            syncTrigger = syncTrigger
        )
    }

    /**
     * Pushes pending local outbox changes in dependency order and pulls authoritative
     * state via fastSyncGet (falling back to individual endpoints if needed).
     */
    suspend fun refreshAllDomainData(companyId: Long): Boolean {
        if (companyId <= 0L) return false
        runCatching { customerRepository.syncPendingContacts(companyId) }
        runCatching { billingRepository.syncPendingInvoices() }
        runCatching { purchaseRepository.syncPendingPurchases() }
        runCatching { billingRepository.syncPendingPayments() }
        runCatching { quotationRepository.syncPendingQuotations() }
        runCatching { creditNoteRepository.syncPendingCreditNotes() }
        runCatching { productRepository.syncPendingStockAdjustments() }

        val fsRes = runCatching { apiService.fastSyncGet() }.getOrNull()
        val data = fsRes?.takeIf { it.isSuccessful }?.body()?.data
        if (data != null) {
            runCatching { customerRepository.syncContactsWithServer(companyId, data.contacts) }
            runCatching { productRepository.syncProductsWithServer(companyId, data.products) }
            runCatching { billingRepository.syncInvoicesWithServer(companyId, data.orders) }
            runCatching { billingRepository.syncPaymentsWithServer(companyId, data.payments, pruneMissing = true) }
            runCatching { purchaseRepository.syncPurchasesWithServer(companyId, data.purchases) }
            runCatching { quotationRepository.syncQuotationsWithServer(companyId, data.quotations) }
            runCatching { creditNoteRepository.syncCreditNotesWithServer(companyId, data.creditNotes) }
            runCatching {
                productRepository.syncGodownsFromFastSync(companyId, data.godowns, data.godownStocks, data.stockTransfers)
            }
            com.digitalchopda.shared.core.network.SyncCoordinator.markFastSynced(companyId)
            com.digitalchopda.shared.core.network.SyncCoordinator.emitEvent("fast_sync", "sync", businessId = companyId)
            return true
        }

        runCatching { customerRepository.syncContactsWithServer(companyId) }
        runCatching { billingRepository.syncInvoicesWithServer(companyId) }
        runCatching { quotationRepository.syncQuotationsWithServer(companyId) }
        runCatching { creditNoteRepository.syncCreditNotesWithServer(companyId) }
        runCatching { productRepository.syncProductsWithServer(companyId) }
        runCatching { purchaseRepository.syncPurchasesWithServer(companyId) }
        com.digitalchopda.shared.core.network.SyncCoordinator.emitEvent("fast_sync", "sync", businessId = companyId)
        return false
    }
}

val LocalChopdaContainer = staticCompositionLocalOf<ChopdaAppContainer> {
    error("LocalChopdaContainer must be provided at root")
}
