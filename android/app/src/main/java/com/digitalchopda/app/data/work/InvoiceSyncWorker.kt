package com.digitalchopda.app.data.work

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.digitalchopda.app.DigitalChopdaApplication
import com.digitalchopda.app.core.network.InstantNetworkSyncMonitor
import com.digitalchopda.shared.core.network.SyncCoordinator
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.TimeUnit

/**
 * Enterprise Topological Outbox Synchronization Worker (Pillars 1 & 2)
 *
 * Delegates directly to [DigitalChopdaApplication.sharedContainer] so both Android background sync
 * and cross-platform Compose UI share the single KMP Room SQLite instance and SyncCoordinator.
 */
class InvoiceSyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? DigitalChopdaApplication ?: return Result.failure()
        val c = app.sharedContainer
        if (!c.authRepository.isUserLoggedIn() || c.tokenStorage.getAccessToken().isBlank()) {
            return Result.success()
        }
        InstantNetworkSyncMonitor.setSyncing(true)
        return try {
            setProgress(workDataOf("is_syncing" to true))
            val activeCompany = c.companyRepository.getActiveCompany()
            var hasTransientErrors = false
            try {
                com.digitalchopda.shared.core.telemetry.ClientTelemetryLogger.flushPendingErrors(
                    c.keyValueStore,
                    c.apiService
                )
            } catch (_: Exception) {}

            // 1. Flush pending local outbox + FastSync under the single-flight mutex so
            //    InvoiceSyncWorker never races ChopdaAppContainer.refreshAllDomainData().
            var fastSyncSucceeded = false
            c.refreshAllDomainMutex.withLock {
                val pendingOutboxCount = runCatching {
                    c.database.outboxDao().getTotalPendingSyncCount(activeCompany.id)
                }.getOrDefault(0)
                val hadPendingOutbox = pendingOutboxCount > 0 ||
                    runCatching { c.billingRepository.observePendingSyncCount().first() > 0 }.getOrDefault(false)

                if (hadPendingOutbox) {
                    // Strict topological outbox order (aligned with ChopdaAppContainer.refreshAllDomainData):
                    // Contacts -> Products -> Invoices -> Purchases -> Payments -> Credit Notes -> Quotations -> Stock Adjustments
                    try {
                        c.customerRepository.syncPendingContacts(activeCompany.id)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        hasTransientErrors = true
                        android.util.Log.w("InvoiceSyncWorker", "Contact outbox sync issue: ${e.message}")
                    }
                    try {
                        c.productRepository.syncPendingProducts(activeCompany.id)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        hasTransientErrors = true
                        android.util.Log.w("InvoiceSyncWorker", "Product outbox sync issue: ${e.message}")
                    }
                    try {
                        c.billingRepository.syncPendingInvoices()
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        hasTransientErrors = true
                        android.util.Log.w("InvoiceSyncWorker", "Invoice outbox sync issue: ${e.message}")
                    }
                    try {
                        c.purchaseRepository.syncPendingPurchases()
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        hasTransientErrors = true
                        android.util.Log.w("InvoiceSyncWorker", "Purchase outbox sync issue: ${e.message}")
                    }
                    try {
                        c.billingRepository.syncPendingPayments()
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        hasTransientErrors = true
                        android.util.Log.w("InvoiceSyncWorker", "Payment outbox sync issue: ${e.message}")
                    }
                    try {
                        c.creditNoteRepository.syncPendingCreditNotes()
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        hasTransientErrors = true
                        android.util.Log.w("InvoiceSyncWorker", "Credit note outbox sync issue: ${e.message}")
                    }
                    try {
                        c.quotationRepository.syncPendingQuotations()
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        hasTransientErrors = true
                        android.util.Log.w("InvoiceSyncWorker", "Quotation outbox sync issue: ${e.message}")
                    }
                    try {
                        c.productRepository.syncPendingStockAdjustments()
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        hasTransientErrors = true
                        android.util.Log.w("InvoiceSyncWorker", "Stock adjustment outbox sync issue: ${e.message}")
                    }
                }

                // 2. High-speed Fast Sync coordinated on shared single-flight mutex (skip if SSE/UI just synced < 4s ago)
                val needsFastSyncPull = hadPendingOutbox ||
                    SyncCoordinator.shouldSyncScreenEntry("fastSync:${activeCompany.id}", minFreshMs = 4_000L)
                if (!needsFastSyncPull) {
                    fastSyncSucceeded = true
                } else {
                    try {
                        val sinceWatermark = c.tokenStorage.getLastFastSyncTime(activeCompany.id)
                        val fastSyncRes = c.apiService.fastSyncGet(since = sinceWatermark)
                        val fsBody = fastSyncRes.takeIf { it.isSuccessful }?.body()
                        val data = fsBody?.data
                        if (data != null) {
                            val isDelta = !sinceWatermark.isNullOrBlank()
                            android.util.Log.i(
                                "InvoiceSyncWorker",
                                "⚡ FastSync (${if (isDelta) "delta" else "full"}) received batch: ${data.contacts.size} contacts, ${data.products.size} products, ${data.orders.size} orders, ${data.purchases.size} purchases, ${data.quotations.size} quotes, ${data.creditNotes.size} credit notes, ${data.payments.size} payments"
                            )
                            var allApplied = true
                            try { if (c.customerRepository.syncContactsWithServer(activeCompany.id, data.contacts, pruneMissing = !isDelta).isFailure) allApplied = false } catch (e: Exception) { allApplied = false; android.util.Log.w("InvoiceSyncWorker", "FastSync contacts error", e) }
                            try { if (c.productRepository.syncProductsWithServer(activeCompany.id, data.products, pruneMissing = !isDelta).isFailure) allApplied = false } catch (e: Exception) { allApplied = false; android.util.Log.w("InvoiceSyncWorker", "FastSync products error", e) }
                            try { if (c.billingRepository.syncInvoicesWithServer(activeCompany.id, data.orders, pruneMissing = !isDelta).isFailure) allApplied = false } catch (e: Exception) { allApplied = false; android.util.Log.w("InvoiceSyncWorker", "FastSync orders error", e) }
                            try { if (c.billingRepository.syncPaymentsWithServer(activeCompany.id, data.payments, pruneMissing = !isDelta && !data.paymentsTruncated).isFailure) allApplied = false } catch (e: Exception) { allApplied = false; android.util.Log.w("InvoiceSyncWorker", "FastSync payments error", e) }
                            try { if (c.purchaseRepository.syncPurchasesWithServer(activeCompany.id, data.purchases, pruneMissing = !isDelta).isFailure) allApplied = false } catch (e: Exception) { allApplied = false; android.util.Log.w("InvoiceSyncWorker", "FastSync purchases error", e) }
                            try { if (c.quotationRepository.syncQuotationsWithServer(activeCompany.id, data.quotations, pruneMissing = !isDelta).isFailure) allApplied = false } catch (e: Exception) { allApplied = false; android.util.Log.w("InvoiceSyncWorker", "FastSync quotes error", e) }
                            try { if (c.creditNoteRepository.syncCreditNotesWithServer(activeCompany.id, data.creditNotes, pruneMissing = !isDelta).isFailure) allApplied = false } catch (e: Exception) { allApplied = false; android.util.Log.w("InvoiceSyncWorker", "FastSync credit notes error", e) }
                            try {
                                c.productRepository.syncGodownsFromFastSync(activeCompany.id, data.godowns, data.godownStocks, data.stockTransfers)
                            } catch (e: Exception) { allApplied = false; android.util.Log.w("InvoiceSyncWorker", "FastSync godowns error", e) }
                            if (allApplied) {
                                c.tokenStorage.setLastFastSyncTime(activeCompany.id, fsBody.serverTime)
                                SyncCoordinator.markFastSynced(activeCompany.id)
                            }
                            try { c.companyRepository.syncCompaniesWithServer() } catch (_: Exception) {}
                            try { c.billingRepository.ensureOfflineSubseriesLease(activeCompany.id) } catch (_: Exception) {}
                            SyncCoordinator.emitEvent("fast_sync", "sync", businessId = activeCompany.id)
                            fastSyncSucceeded = allApplied
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        android.util.Log.w("InvoiceSyncWorker", "FastSync roundtrip attempt failed, falling back to individual endpoints: ${e.message}")
                        com.digitalchopda.shared.core.telemetry.ClientTelemetryLogger.recordError(
                            store = c.keyValueStore,
                            level = "warn",
                            errorCode = "ANDROID_FASTSYNC_FALLBACK",
                            message = "FastSync failed: ${e.message ?: "Unknown"}",
                            throwable = e,
                            originScreen = "InvoiceSyncWorker",
                            businessId = activeCompany.id
                        )
                    }
                }
            }

            // 3. Fallback to parallelized individual endpoints if FastSync was not available
            if (!fastSyncSucceeded) {
                val transientFlag = java.util.concurrent.atomic.AtomicBoolean(false)
                coroutineScope {
                    listOf(
                        async {
                            try { c.customerRepository.syncContactsWithServer(activeCompany.id, force = true) }
                            catch (e: Exception) { transientFlag.set(true); android.util.Log.w("InvoiceSyncWorker", "Fallback contact sync error: ${e.message}") }
                        },
                        async {
                            try { c.productRepository.syncProductsWithServer(activeCompany.id) }
                            catch (e: Exception) { transientFlag.set(true); android.util.Log.w("InvoiceSyncWorker", "Fallback product sync error: ${e.message}") }
                        }
                    ).awaitAll()

                    listOf(
                        async {
                            try { c.billingRepository.syncInvoicesWithServer(activeCompany.id) }
                            catch (e: Exception) { transientFlag.set(true); android.util.Log.w("InvoiceSyncWorker", "Fallback invoice sync error: ${e.message}") }
                        },
                        async {
                            try { c.billingRepository.syncPaymentsFromFastSync(activeCompany.id) }
                            catch (e: Exception) { transientFlag.set(true); android.util.Log.w("InvoiceSyncWorker", "Fallback payment sync error: ${e.message}") }
                        },
                        async {
                            try { c.purchaseRepository.syncPurchasesWithServer(activeCompany.id) }
                            catch (e: Exception) { transientFlag.set(true); android.util.Log.w("InvoiceSyncWorker", "Fallback purchase sync error: ${e.message}") }
                        },
                        async {
                            try { c.quotationRepository.syncQuotationsWithServer(activeCompany.id) }
                            catch (e: Exception) { transientFlag.set(true); android.util.Log.w("InvoiceSyncWorker", "Fallback quotation sync error: ${e.message}") }
                        },
                        async {
                            try { c.creditNoteRepository.syncCreditNotesWithServer(activeCompany.id) }
                            catch (e: Exception) { transientFlag.set(true); android.util.Log.w("InvoiceSyncWorker", "Fallback credit note sync error: ${e.message}") }
                        }
                    ).awaitAll()
                    try { c.productRepository.fetchGodowns(activeCompany.id) } catch (_: Exception) {}
                    try { c.companyRepository.syncCompaniesWithServer() } catch (_: Exception) {}
                    try { c.billingRepository.ensureOfflineSubseriesLease(activeCompany.id) } catch (_: Exception) {}
                    SyncCoordinator.emitEvent("fast_sync", "sync", businessId = activeCompany.id)
                }
                if (transientFlag.get()) hasTransientErrors = true
            }

            if (hasTransientErrors && runAttemptCount < 3) {
                Result.retry()
            } else {
                Result.success()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            Result.retry()
        } finally {
            InstantNetworkSyncMonitor.setSyncing(false)
            try {
                setProgress(workDataOf("is_syncing" to false, "last_sync" to System.currentTimeMillis()))
            } catch (_: Exception) {}
        }
    }

    companion object {
        private const val UNIQUE_WORK_NAME = "digital_chopda_outbox_sync"

        fun enqueueImmediateSync(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val syncRequest = OneTimeWorkRequestBuilder<InvoiceSyncWorker>()
                .setConstraints(constraints)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.SECONDS)
                .build()

            WorkManager.getInstance(context).enqueueUniqueWork(
                "${UNIQUE_WORK_NAME}_immediate",
                ExistingWorkPolicy.KEEP,
                syncRequest
            )
        }

        fun schedulePeriodicSync(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val periodicRequest = PeriodicWorkRequestBuilder<InvoiceSyncWorker>(
                15, TimeUnit.MINUTES
            )
                .setConstraints(constraints)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                UNIQUE_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                periodicRequest
            )
        }
    }
}
