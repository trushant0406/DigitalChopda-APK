package com.digitalchopda.app.core.network

import android.content.Context
import android.util.Log
import com.digitalchopda.app.DigitalChopdaApplication
import com.digitalchopda.app.data.work.InvoiceSyncWorker
import com.digitalchopda.shared.core.network.SyncCoordinator
import com.digitalchopda.shared.core.security.TokenStorage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.withLock
import okhttp3.HttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object RealtimeEventSubscriber {
    private const val TAG = "RealtimeSync"
    private val DEV_CANDIDATE_HOSTS = listOf(
        "10.0.2.2",
        "127.0.0.1",
        "localhost"
    )
    private var job: Job? = null
    private var switchListenerJob: Job? = null
    private var burstJob: Job? = null
    private val burstLock = Any()
    private var pendingBurstCompanyId: Long = -1L
    private val pendingBurstEvents = mutableListOf<Triple<String, String, String?>>()
    private val scope = CoroutineScope(Dispatchers.IO)

    private fun enqueueBurstEvent(
        app: DigitalChopdaApplication,
        companyId: Long,
        entity: String,
        action: String,
        idStr: String?
    ) {
        if (entity.isBlank()) return
        synchronized(burstLock) {
            if (pendingBurstCompanyId != companyId) {
                pendingBurstEvents.clear()
                pendingBurstCompanyId = companyId
            }
            pendingBurstEvents.add(Triple(entity, action, idStr))
            burstJob?.cancel()
            burstJob = scope.launch {
                delay(250L)
                val batch: List<Triple<String, String, String?>> = synchronized(burstLock) {
                    if (pendingBurstCompanyId != companyId) return@synchronized emptyList()
                    val copy = pendingBurstEvents.toList()
                    pendingBurstEvents.clear()
                    copy
                }
                if (batch.isEmpty()) return@launch
                if (app.sharedContainer.tokenStorage.getActiveCompanyId() != companyId) return@launch
                processCoalescedBurst(app, companyId, batch)
            }
        }
    }

    private suspend fun processCoalescedBurst(
        app: DigitalChopdaApplication,
        companyId: Long,
        batch: List<Triple<String, String, String?>>
    ) {
        val c = app.sharedContainer
        val entities = batch.map { it.first }.toSet()
        val lastEvent = batch.last()
        try {
            // Only wake up WorkManager outbox worker if local pending mutations actually exist
            val hasPendingOutbox = runCatching { c.billingRepository.observePendingSyncCount().first() > 0 }.getOrDefault(false)
            if (hasPendingOutbox) {
                InvoiceSyncWorker.enqueueImmediateSync(app)
            }

            val needsFastSync = entities.any {
                it in setOf(
                    "orders", "invoices", "storefront_orders", "payments", "credit",
                    "purchases", "purchase_orders", "debit_notes", "delivery_challans",
                    "quotations", "credit_notes"
                )
            }

            if (needsFastSync) {
                // Share single-flight mutex with ChopdaAppContainer so SSE never overlaps UI pull-to-refresh or WorkManager
                c.refreshAllDomainMutex.withLock {
                    if ("payments" in entities || "credit" in entities) {
                        runCatching { c.billingRepository.syncPendingPayments() }
                    }
                    if (!SyncCoordinator.wasRecentlyFastSynced(companyId, windowMs = 2_000L)) {
                        val sinceWatermark = c.tokenStorage.getLastFastSyncTime(companyId)
                        val fsRes = try { c.apiService.fastSyncGet(since = sinceWatermark) } catch (_: Exception) { null }
                        val fsBody = fsRes?.takeIf { it.isSuccessful }?.body()
                        val fsData = fsBody?.data
                        if (fsData != null) {
                            val isDelta = !sinceWatermark.isNullOrBlank()
                            runCatching { c.customerRepository.syncContactsWithServer(companyId, fsData.contacts, pruneMissing = !isDelta) }
                            runCatching { c.productRepository.syncProductsWithServer(companyId, fsData.products, pruneMissing = !isDelta) }
                            runCatching { c.billingRepository.syncInvoicesWithServer(companyId, fsData.orders, pruneMissing = !isDelta) }
                            runCatching { c.billingRepository.syncPaymentsWithServer(companyId, fsData.payments, pruneMissing = !isDelta && !fsData.paymentsTruncated) }
                            runCatching { c.purchaseRepository.syncPurchasesWithServer(companyId, fsData.purchases, pruneMissing = !isDelta) }
                            runCatching { c.quotationRepository.syncQuotationsWithServer(companyId, fsData.quotations, pruneMissing = !isDelta) }
                            runCatching { c.creditNoteRepository.syncCreditNotesWithServer(companyId, fsData.creditNotes, pruneMissing = !isDelta) }
                            runCatching {
                                c.productRepository.syncGodownsFromFastSync(companyId, fsData.godowns, fsData.godownStocks, fsData.stockTransfers)
                            }
                            c.tokenStorage.setLastFastSyncTime(companyId, fsBody.serverTime)
                            SyncCoordinator.markFastSynced(companyId)
                        } else {
                            coroutineScope {
                                listOf(
                                    async { runCatching { c.customerRepository.syncContactsWithServer(companyId, force = true) } },
                                    async { runCatching { c.productRepository.syncProductsWithServer(companyId) } }
                                ).awaitAll()
                                listOf(
                                    async {
                                        if ("orders" in entities || "invoices" in entities || "delivery_challans" in entities || "storefront_orders" in entities) {
                                            runCatching { c.billingRepository.syncInvoicesWithServer(companyId) }
                                        }
                                    },
                                    async {
                                        if ("payments" in entities || "credit" in entities) {
                                            runCatching { c.billingRepository.syncPaymentsFromFastSync(companyId) }
                                        }
                                    },
                                    async {
                                        if ("purchases" in entities || "purchase_orders" in entities || "debit_notes" in entities) {
                                            runCatching { c.purchaseRepository.syncPurchasesWithServer(companyId) }
                                        }
                                    },
                                    async {
                                        if ("quotations" in entities) {
                                            runCatching { c.quotationRepository.syncQuotationsWithServer(companyId) }
                                        }
                                    },
                                    async {
                                        if ("credit_notes" in entities) {
                                            runCatching { c.creditNoteRepository.syncCreditNotesWithServer(companyId) }
                                        }
                                    }
                                ).awaitAll()
                            }
                        }
                    }
                }
                if ("businesses" in entities || "business" in entities || "settings" in entities || "subscription" in entities || "whatsapp" in entities) {
                    runCatching { c.companyRepository.syncCompaniesWithServer() }
                }
                SyncCoordinator.emitEvent(
                    entity = "fast_sync",
                    action = lastEvent.second,
                    id = lastEvent.third,
                    businessId = companyId
                )
            } else {
                when {
                    "contacts" in entities || "parties" in entities -> {
                        runCatching { c.customerRepository.syncContactsWithServer(companyId, force = true) }
                    }
                    entities.any { it in setOf("products", "inventory", "batches", "serial_numbers", "godowns", "stock_transfers") } -> {
                        runCatching { c.productRepository.syncProductsWithServer(companyId) }
                        runCatching { c.inventoryRepository.syncProductsWithServer(companyId) }
                        runCatching { c.productRepository.fetchGodowns(companyId) }
                    }
                    entities.any { it in setOf("businesses", "business", "settings", "subscription", "whatsapp") } -> {
                        runCatching { c.companyRepository.syncCompaniesWithServer() }
                    }
                }
                SyncCoordinator.emitEvent(
                    entity = lastEvent.first,
                    action = lastEvent.second,
                    id = lastEvent.third,
                    businessId = companyId
                )
            }
        } catch (e: Exception) {
            Log.w(TAG, "Error processing coalesced sync burst: ${e.message}")
        }
    }
    private val refreshLock = Any()
    private val refreshClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(6, TimeUnit.SECONDS)
            .readTimeout(6, TimeUnit.SECONDS)
            .writeTimeout(6, TimeUnit.SECONDS)
            .build()
    }

    private fun tryRefreshOrClearOnReject(
        tokenStorage: TokenStorage,
        sampleUrl: HttpUrl,
        failedToken: String
    ) {
        if (failedToken.isBlank()) return
        synchronized(refreshLock) {
            val currentToken = tokenStorage.getAccessToken()
            if (currentToken.isNotBlank() && currentToken != failedToken) return
            val refreshPath = if (sampleUrl.encodedPath.contains("/v1/")) "/v1/auth/refresh" else "/api/auth/refresh"
            val refreshUrl = sampleUrl.newBuilder().encodedPath(refreshPath).query(null).fragment(null).build()
            val refreshTok = tokenStorage.getRefreshToken().ifBlank { failedToken }
            val payload = JSONObject().apply {
                put("refreshToken", refreshTok)
                put("token", failedToken)
            }.toString()
            try {
                val req = Request.Builder()
                    .url(refreshUrl)
                    .post(payload.toRequestBody("application/json; charset=utf-8".toMediaType()))
                    .header("Accept", "application/json")
                    .build()
                refreshClient.newCall(req).execute().use { r ->
                    if (r.isSuccessful) {
                        val json = JSONObject(r.body?.string().orEmpty())
                        val newTok = json.optString("token", "")
                        val newRef = json.optString("refreshToken", "").ifBlank { newTok }
                        if (newTok.isNotBlank()) {
                            tokenStorage.saveTokens(newTok, newRef)
                            Log.i(TAG, "JWT access token rotated silently via /auth/refresh")
                        }
                    } else if (r.code == 401 || r.code == 403 || r.code == 400) {
                        Log.w(TAG, "Refresh token rejected (${r.code}). Clearing session tokens.")
                        tokenStorage.clearTokens()
                    }
                }
            } catch (e: Exception) {
                Log.d(TAG, "Token refresh deferred due to network/parse issue: ${e.message}")
            }
        }
    }

    fun start(context: Context) {
        val appContext = context.applicationContext
        if (switchListenerJob?.isActive != true) {
            switchListenerJob = scope.launch {
                SyncCoordinator.events.collect { ev ->
                    if (ev.entity == "businesses" && ev.action == "switch" && ev.businessId > 0L) {
                        restartForCompany(appContext, ev.businessId)
                    }
                }
            }
        }
        if (job?.isActive == true) return

        job = scope.launch {
            val app = context.applicationContext as? DigitalChopdaApplication ?: return@launch
            val c = app.sharedContainer

            val sseClient = OkHttpClient.Builder()
                .readTimeout(0, TimeUnit.MILLISECONDS)
                .connectTimeout(5, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .build()

            val candidateHosts = DEV_CANDIDATE_HOSTS

            while (isActive) {
                var connected = false
                val storedCompanyId = c.tokenStorage.getActiveCompanyId()
                val activeCompany = try { c.companyRepository.getActiveCompany() } catch (_: Exception) { null }
                val companyId = if (storedCompanyId > 0) storedCompanyId else (activeCompany?.id ?: 0L)
                val token = c.tokenStorage.getAccessToken()

                if (companyId <= 0L || token.isBlank()) {
                    delay(2000)
                    continue
                }

                val baseUrl = c.tokenStorage.getBaseUrl().let { if (it.endsWith("/")) it else "$it/" }
                val primarySyncUrl = "${baseUrl}sync/events?business_id=$companyId"
                val isLocalDev = DEV_CANDIDATE_HOSTS.any { baseUrl.contains(it) }
                val syncUrls = if (isLocalDev) {
                    listOf(primarySyncUrl) + candidateHosts.map { "http://$it:4000/api/sync/events?business_id=$companyId" }.distinct()
                } else {
                    listOf(primarySyncUrl)
                }

                for (syncUrl in syncUrls) {
                    if (!isActive) break
                    val host = try { java.net.URI(syncUrl).host ?: "" } catch (_: Exception) { "" }
                    try {
                        Log.d(TAG, "Attempting SSE connection to $syncUrl ...")
                        val reqBuilder = Request.Builder()
                            .url(syncUrl)
                            .header("Accept", "text/event-stream")
                            .header("Cache-Control", "no-cache")
                            .header("Connection", "keep-alive")
                            .header("X-Business-Id", companyId.toString())

                        if (token.isNotBlank()) {
                            reqBuilder.header("Authorization", "Bearer $token")
                        }

                        val call = sseClient.newCall(reqBuilder.build())
                        val response = call.execute()

                        if (response.isSuccessful && response.body != null) {
                            Log.i(TAG, "🟢 SSE Connected successfully to $syncUrl")
                            connected = true
                            SyncCoordinator.setSseConnected(true)
                            if (isLocalDev && host.isNotBlank()) {
                                Log.d(TAG, "Connected to local SSE host $host")
                            }
                            val reader = response.body!!.byteStream().bufferedReader()
                            var currentEvent: String? = null
                            var line: String? = null

                            while (isActive && reader.readLine().also { line = it } != null) {
                            val l = line?.trim() ?: continue
                            if (l.startsWith("event:")) {
                                currentEvent = l.substringAfter("event:").trim()
                            } else if (l.startsWith("data:")) {
                                val dataStr = l.substringAfter("data:").trim()
                                if (currentEvent == "sync") {
                                    Log.d(TAG, "Real-time sync event received: $dataStr")
                                    try {
                                        val json = JSONObject(dataStr)
                                        val entity = json.optString("entity").trim().lowercase()
                                        val action = json.optString("action", "mutate").ifBlank { "mutate" }.lowercase()
                                        val idStr = json.opt("id")?.toString()
                                        enqueueBurstEvent(app, companyId, entity, action, idStr)
                                    } catch (e: Exception) {
                                        Log.w(TAG, "Error handling sync event: ${e.message}")
                                    }
                                }
                            }
                        }
                    } else {
                        Log.w(TAG, "SSE connection to $host failed with code: ${response.code}")
                        if (response.code == 401 && token.isNotBlank()) {
                            tryRefreshOrClearOnReject(c.tokenStorage, response.request.url, token)
                        }
                    }
                } catch (e: Exception) {
                    Log.d(TAG, "SSE host $host dropped/unreachable: ${e.message}")
                } finally {
                    SyncCoordinator.setSseConnected(false)
                }
                if (connected) break
            }
            if (!connected) {
                SyncCoordinator.setSseConnected(false)
                delay(5000)
            }
        }
    }
}

    fun stop() {
        SyncCoordinator.setSseConnected(false)
        synchronized(burstLock) {
            burstJob?.cancel()
            burstJob = null
            pendingBurstEvents.clear()
        }
        job?.cancel()
        job = null
    }

    fun restartForCompany(context: Context, companyId: Long) {
        Log.i(TAG, "Re-tuning SSE radio subscriber for company #$companyId")
        stop()
        start(context)
    }
}
