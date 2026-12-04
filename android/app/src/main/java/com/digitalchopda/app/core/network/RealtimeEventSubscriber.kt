package com.digitalchopda.app.core.network

import android.content.Context
import android.util.Log
import com.digitalchopda.app.DigitalChopdaApplication
import com.digitalchopda.app.data.work.InvoiceSyncWorker
import com.digitalchopda.shared.core.network.SyncCoordinator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object RealtimeEventSubscriber {
    private const val TAG = "RealtimeSync"
    private var job: Job? = null
    private val scope = CoroutineScope(Dispatchers.IO)

    fun start(context: Context) {
        if (job?.isActive == true) return

        job = scope.launch {
            val app = context.applicationContext as? DigitalChopdaApplication ?: return@launch
            val c = app.sharedContainer
            val legacyTokenStorage = app.tokenStorage

            val sseClient = OkHttpClient.Builder()
                .readTimeout(0, TimeUnit.MILLISECONDS)
                .connectTimeout(5, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .build()

            val candidateHosts = listOf("100.99.250.0", "192.168.1.118", "127.0.0.1", "10.74.4.212", "10.0.2.2")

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
                val isLocalDev = AuthHeaderInterceptor.DEV_CANDIDATE_HOSTS.any { baseUrl.contains(it) }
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
                                AuthHeaderInterceptor.activeHostOverride = host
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

                                        // 1. Immediately trigger Outbox topological sync via WorkManager
                                        InvoiceSyncWorker.enqueueImmediateSync(app)

                                        // 2. Proactively delta-fetch affected domain repositories in background
                                        when (entity) {
                                            "products", "inventory", "batches", "serial_numbers", "godowns" -> {
                                                c.productRepository.syncProductsWithServer(companyId)
                                                c.inventoryRepository.syncProductsWithServer(companyId)
                                            }
                                            "orders", "invoices", "storefront_orders" -> {
                                                c.billingRepository.syncInvoicesWithServer(companyId)
                                                c.customerRepository.syncContactsWithServer(companyId)
                                                c.productRepository.syncProductsWithServer(companyId)
                                                if (entity == "storefront_orders") {
                                                    SyncCoordinator.emitEvent("orders", action, idStr, companyId)
                                                }
                                            }
                                            "contacts", "parties" -> {
                                                c.customerRepository.syncContactsWithServer(companyId)
                                            }
                                            "payments", "credit" -> {
                                                c.billingRepository.syncPendingPayments()
                                                val fsRes = try { c.apiService.fastSyncGet() } catch (_: Exception) { null }
                                                val fsData = fsRes?.takeIf { it.isSuccessful }?.body()?.data
                                                if (fsData != null) {
                                                    c.billingRepository.syncPaymentsWithServer(companyId, fsData.payments, pruneMissing = true)
                                                    c.billingRepository.syncInvoicesWithServer(companyId, fsData.orders)
                                                    c.customerRepository.syncContactsWithServer(companyId, fsData.contacts)
                                                } else {
                                                    c.billingRepository.syncInvoicesWithServer(companyId)
                                                    c.customerRepository.syncContactsWithServer(companyId)
                                                }
                                            }
                                            "purchases", "purchase_orders", "debit_notes" -> {
                                                c.purchaseRepository.syncPurchasesWithServer(companyId)
                                                c.customerRepository.syncContactsWithServer(companyId)
                                                c.productRepository.syncProductsWithServer(companyId)
                                            }
                                            "delivery_challans" -> {
                                                c.billingRepository.syncInvoicesWithServer(companyId)
                                            }
                                            "quotations" -> {
                                                c.quotationRepository.syncQuotationsWithServer(companyId)
                                            }
                                            "credit_notes" -> {
                                                c.creditNoteRepository.syncCreditNotesWithServer(companyId)
                                                c.customerRepository.syncContactsWithServer(companyId)
                                                c.billingRepository.syncInvoicesWithServer(companyId)
                                                c.productRepository.syncProductsWithServer(companyId)
                                            }
                                            "businesses", "business", "settings", "subscription", "whatsapp" -> {
                                                c.companyRepository.syncCompaniesWithServer()
                                            }
                                        }
                                        if (entity.isNotBlank()) {
                                            SyncCoordinator.emitEvent(
                                                entity = entity,
                                                action = action,
                                                id = idStr,
                                                businessId = companyId
                                            )
                                        }
                                    } catch (e: Exception) {
                                        Log.w(TAG, "Error handling sync event: ${e.message}")
                                    }
                                }
                            }
                        }
                    } else {
                        Log.w(TAG, "SSE connection to $host failed with code: ${response.code}")
                        if (response.code == 401 && token.isNotBlank()) {
                            AuthHeaderInterceptor.tryRefreshOrClearOnReject(legacyTokenStorage, response.request.url, token)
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
        job?.cancel()
        job = null
    }

    fun restartForCompany(context: Context, companyId: Long) {
        Log.i(TAG, "Re-tuning SSE radio subscriber for company #$companyId")
        stop()
        start(context)
    }
}
