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
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.concurrent.Volatile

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
    val voiceRecorderDriver: VoiceRecorderDriver = NoOpVoiceRecorderDriver,
    val database: ChopdaDatabase = ChopdaDatabase.getInstance(),
    defaultBaseUrl: String = ChopdaHttpClient.DEFAULT_PROD_BASE_URL,
    val appVersionNameValue: String = appVersionName(),
    val appVersionCodeValue: Int = appVersionCode(),
    val isDebug: Boolean = isDebugBuild(),
    val distributionChannel: String = "play"
) {
    val tokenStorage: TokenStorage = TokenStorage(keyValueStore, defaultBaseUrl)

    @Volatile
    private var cachedHttpClientUrl: String? = null
    @Volatile
    private var cachedHttpClient: io.ktor.client.HttpClient? = null

    init {
        com.digitalchopda.shared.core.telemetry.ClientTelemetryLogger.appVersionLabel =
            "$appVersionNameValue ($appVersionCodeValue)"
        tokenStorage.onBaseUrlChanged = {
            // Clear volatile reference without closing mid-flight requests; GC releases idle sockets safely.
            cachedHttpClient = null
            cachedHttpClientUrl = null
        }
    }

    private val refreshMutex = kotlinx.coroutines.sync.Mutex()
    @Volatile
    private var lastRefreshSuccessAtMs: Long = 0L

    /**
     * Unified single-flight 401 handler for OkHttp/SSE so SSE never runs an independent
     * refresh client or clears tokens out from under Ktor.
     */
    suspend fun handleUnauthorizedFromSse(failedToken: String): Boolean {
        if (failedToken.isBlank()) return false
        return refreshMutex.withLock {
            val currentToken = tokenStorage.getAccessToken()
            if (currentToken.isNotBlank() && currentToken != failedToken) {
                true
            } else {
                val refreshed = authRepository.forceRefreshSession()
                if (refreshed) {
                    lastRefreshSuccessAtMs = currentEpochMillis()
                }
                refreshed
            }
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
        },
        onUnauthorizedRefresh = {
            val enteredAtMs = currentEpochMillis()
            refreshMutex.withLock {
                // Coalesce concurrent 401s: if another caller refreshed within the last 3s, reuse that token
                if (lastRefreshSuccessAtMs > 0L && (enteredAtMs - lastRefreshSuccessAtMs) <= 3_000L && tokenStorage.getAccessToken().isNotBlank()) {
                    true
                } else {
                    val refreshed = authRepository.forceRefreshSession()
                    if (refreshed) {
                        lastRefreshSuccessAtMs = currentEpochMillis()
                    }
                    refreshed
                }
            }
        }
    )

    @Volatile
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
        CustomerRepository(database, apiService, keyValueStore)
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

    private suspend inline fun <T> safeSyncStep(crossinline block: suspend () -> T): Result<T> {
        return try {
            Result.success(block())
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Throwable) {
            Result.failure(e)
        }
    }

    /** Shared single-flight mutex so UI pull-to-refresh, SSE bursts, and WorkManager never run overlapping fast-syncs. */
    val refreshAllDomainMutex: Mutex = Mutex()

    /**
     * Pushes pending local outbox changes in dependency order and pulls authoritative
     * state via fastSyncGet (falling back to parallel individual endpoints including payments & godowns).
     * Guarded by a single-flight Mutex so concurrent callers join the active sync instead of duplicating HTTP calls.
     */
    suspend fun refreshAllDomainData(companyId: Long, force: Boolean = true): Boolean {
        if (companyId <= 0L) return false
        if (!refreshAllDomainMutex.tryLock()) {
            // Another full refresh is already in-flight; wait for it instead of duplicating network calls.
            refreshAllDomainMutex.withLock { }
            return true
        }
        return try {
            if (!force && com.digitalchopda.shared.core.network.SyncCoordinator.wasRecentlyFastSynced(companyId, windowMs = 4_000L)) {
                return true
            }
            // Phase 1: Single SQL check across all 8 outbox tables — skip empty push waves instantaneously
            val pendingOutboxCount = safeSyncStep { database.outboxDao().getTotalPendingSyncCount(companyId) }.getOrDefault(1)
            if (pendingOutboxCount > 0) {
                // Strict topological outbox order:
                // Contacts -> Products -> Invoices -> Purchases -> Payments -> Credit Notes -> Quotations -> Stock Adjustments
                safeSyncStep { customerRepository.syncPendingContacts(companyId) }
                safeSyncStep { productRepository.syncPendingProducts(companyId) }
                safeSyncStep { billingRepository.syncPendingInvoices() }
                safeSyncStep { purchaseRepository.syncPendingPurchases() }
                safeSyncStep { billingRepository.syncPendingPayments() }
                safeSyncStep { creditNoteRepository.syncPendingCreditNotes() }
                safeSyncStep { quotationRepository.syncPendingQuotations() }
                safeSyncStep { productRepository.syncPendingStockAdjustments() }
                safeSyncStep { billingRepository.ensureOfflineSubseriesLease(companyId) }
            } else {
                safeSyncStep { billingRepository.ensureOfflineSubseriesLease(companyId) }
            }

            // Phase 2: Single authoritative fast-sync delta/snapshot (uses saved server_time watermark when available)
            val sinceWatermark = tokenStorage.getLastFastSyncTime(companyId)
            val fsRes = safeSyncStep { apiService.fastSyncGet(since = sinceWatermark) }.getOrNull()
            val fsBody = fsRes?.takeIf { it.isSuccessful }?.body()
            val data = fsBody?.data
            if (data != null) {
                val isDelta = !sinceWatermark.isNullOrBlank()
                val results = listOf(
                    safeSyncStep { customerRepository.syncContactsWithServer(companyId, data.contacts, pruneMissing = !isDelta && !data.contactsTruncated) },
                    safeSyncStep { productRepository.syncProductsWithServer(companyId, data.products, pruneMissing = !isDelta && !data.productsTruncated) },
                    safeSyncStep { billingRepository.syncInvoicesWithServer(companyId, data.orders, pruneMissing = !isDelta && !data.ordersTruncated) },
                    safeSyncStep { billingRepository.syncPaymentsWithServer(companyId, data.payments, pruneMissing = !isDelta && !data.paymentsTruncated) },
                    safeSyncStep { purchaseRepository.syncPurchasesWithServer(companyId, data.purchases, pruneMissing = !isDelta && !data.purchasesTruncated) },
                    safeSyncStep { quotationRepository.syncQuotationsWithServer(companyId, data.quotations, pruneMissing = !isDelta && !data.quotationsTruncated) },
                    safeSyncStep { creditNoteRepository.syncCreditNotesWithServer(companyId, data.creditNotes, pruneMissing = !isDelta && !data.creditNotesTruncated) },
                    safeSyncStep {
                        productRepository.syncGodownsFromFastSync(companyId, data.godowns, data.godownStocks, data.stockTransfers)
                    }
                )
                // Apply server delta tombstones (archived contacts, cancelled orders, voided payments/credit notes)
                data.tombstones?.let { tombs ->
                    safeSyncStep {
                        if (tombs.contacts.isNotEmpty()) {
                            database.customerDao().deleteCustomersByServerIds(companyId, tombs.contacts)
                        }
                        if (tombs.orders.isNotEmpty()) {
                            database.invoiceDao().deleteInvoicesByServerIds(companyId, tombs.orders)
                        }
                        if (tombs.payments.isNotEmpty()) {
                            database.paymentDao().deletePaymentsByServerIds(companyId, tombs.payments)
                        }
                        if (tombs.creditNotes.isNotEmpty()) {
                            database.creditNoteDao().deleteCreditNotesByServerIds(companyId, tombs.creditNotes)
                        }
                    }
                }
                val allAppliedCleanly = results.all { res ->
                    if (res.isFailure) return@all false
                    val inner = res.getOrNull()
                    inner !is Result<*> || inner.isSuccess
                }
                if (allAppliedCleanly) {
                    tokenStorage.setLastFastSyncTime(companyId, fsBody.serverTime)
                    com.digitalchopda.shared.core.network.SyncCoordinator.markFastSynced(companyId)
                }
                safeSyncStep { companyRepository.syncCompaniesWithServer() }
                com.digitalchopda.shared.core.network.SyncCoordinator.emitEvent("fast_sync", "sync", businessId = companyId)
                return allAppliedCleanly
            }

            // Phase 3: Parallel fallback with full domain parity (no redundant second fastSyncGet call!)
            coroutineScope {
                listOf(
                    async { safeSyncStep { customerRepository.syncContactsWithServer(companyId) } },
                    async { safeSyncStep { productRepository.syncProductsWithServer(companyId) } }
                ).awaitAll()
                listOf(
                    async { safeSyncStep { billingRepository.syncInvoicesWithServer(companyId) } },
                    async { safeSyncStep { billingRepository.syncPaymentsFromFastSync(companyId) } },
                    async { safeSyncStep { quotationRepository.syncQuotationsWithServer(companyId) } },
                    async { safeSyncStep { creditNoteRepository.syncCreditNotesWithServer(companyId) } },
                    async { safeSyncStep { purchaseRepository.syncPurchasesWithServer(companyId) } },
                    async { safeSyncStep { productRepository.fetchGodowns(companyId) } },
                    async { safeSyncStep { companyRepository.syncCompaniesWithServer() } }
                ).awaitAll()
            }
            com.digitalchopda.shared.core.network.SyncCoordinator.emitEvent("fast_sync", "sync", businessId = companyId)
            false
        } finally {
            refreshAllDomainMutex.unlock()
        }
    }
}

val LocalChopdaContainer = staticCompositionLocalOf<ChopdaAppContainer> {
    error("LocalChopdaContainer must be provided at root")
}
