package com.digitalchopda.app.data.work

import android.content.Context
import android.util.Log
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.digitalchopda.app.DigitalChopdaApplication
import com.digitalchopda.shared.network.ApiContactDto
import com.digitalchopda.shared.network.ApiCreditNoteDto
import com.digitalchopda.shared.network.ApiOrderDto
import com.digitalchopda.shared.network.ApiPaymentDto
import com.digitalchopda.shared.network.ApiPurchaseDto
import com.digitalchopda.shared.network.ApiQuotationDto
import kotlinx.coroutines.delay
import java.util.concurrent.TimeUnit

/**
 * Tier-3 background recursive backfill worker.
 *
 * Quietly mirrors historical records into Room in small cursor-paginated chunks
 * (100 rows/chunk, yielding 250ms between chunks) strictly when connected and battery is not low,
 * persisting per-(companyId, entity) cursors in TokenStorage so progress resumes across restarts.
 */
class HistoryBackfillWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? DigitalChopdaApplication ?: return Result.success()
        val c = app.sharedContainer
        if (!c.authRepository.isUserLoggedIn()) return Result.success()

        val companyId = c.tokenStorage.getActiveCompanyId()
        if (companyId <= 0L) return Result.success()

        return try {
            var fetchedAny = false
            for (entity in ENTITIES) {
                if (isStopped) return Result.retry()
                if (c.tokenStorage.isBackfillDone(companyId, entity)) continue

                var chunksThisRun = 0
                while (chunksThisRun < MAX_CHUNKS_PER_ENTITY_PER_RUN && !isStopped) {
                    val beforeId = c.tokenStorage.getBackfillCursor(companyId, entity)
                    val (count, hasMore, nextBeforeId) = fetchAndPersistChunk(c, companyId, entity, beforeId)
                        ?: break
                    fetchedAny = fetchedAny || count > 0
                    chunksThisRun++

                    if (!hasMore || nextBeforeId == null) {
                        c.tokenStorage.setBackfillDone(companyId, entity, true)
                        c.tokenStorage.setBackfillCursor(companyId, entity, null)
                        break
                    } else {
                        c.tokenStorage.setBackfillCursor(companyId, entity, nextBeforeId)
                    }
                    delay(CHUNK_YIELD_MS)
                }
            }
            if (fetchedAny) {
                Log.i(TAG, "Background backfill progress updated for company=$companyId")
            }
            Result.success()
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Backfill run paused: ${e.message}")
            if (runAttemptCount < 2) Result.retry() else Result.success()
        }
    }

    private suspend fun fetchAndPersistChunk(
        c: com.digitalchopda.shared.ChopdaAppContainer,
        companyId: Long,
        entity: String,
        beforeId: Long?
    ): Triple<Int, Boolean, Long?>? {
        return when (entity) {
            "contacts" -> {
                val res = c.apiService.backfillContacts(beforeId, CHUNK_SIZE)
                val body = res.takeIf { it.isSuccessful }?.body() ?: return null
                if (body.items.isNotEmpty()) {
                    c.customerRepository.syncContactsWithServer(companyId, body.items, force = true, pruneMissing = false)
                }
                Triple(body.items.size, body.hasMore, body.nextBeforeId)
            }
            "products" -> {
                val res = c.apiService.backfillProducts(beforeId, CHUNK_SIZE)
                val body = res.takeIf { it.isSuccessful }?.body() ?: return null
                if (body.items.isNotEmpty()) {
                    c.productRepository.syncProductsWithServer(companyId, body.items, pruneMissing = false)
                }
                Triple(body.items.size, body.hasMore, body.nextBeforeId)
            }
            "orders" -> {
                val res = c.apiService.backfillOrders(beforeId, CHUNK_SIZE)
                val body = res.takeIf { it.isSuccessful }?.body() ?: return null
                if (body.items.isNotEmpty()) {
                    c.billingRepository.syncInvoicesWithServer(companyId, body.items, pruneMissing = false)
                }
                Triple(body.items.size, body.hasMore, body.nextBeforeId)
            }
            "payments" -> {
                val res = c.apiService.backfillPayments(beforeId, CHUNK_SIZE)
                val body = res.takeIf { it.isSuccessful }?.body() ?: return null
                if (body.items.isNotEmpty()) {
                    c.billingRepository.syncPaymentsWithServer(companyId, body.items, pruneMissing = false)
                }
                Triple(body.items.size, body.hasMore, body.nextBeforeId)
            }
            "purchases" -> {
                val res = c.apiService.backfillPurchases(beforeId, CHUNK_SIZE)
                val body = res.takeIf { it.isSuccessful }?.body() ?: return null
                if (body.items.isNotEmpty()) {
                    c.purchaseRepository.syncPurchasesWithServer(companyId, body.items, pruneMissing = false)
                }
                Triple(body.items.size, body.hasMore, body.nextBeforeId)
            }
            "credit_notes" -> {
                val res = c.apiService.backfillCreditNotes(beforeId, CHUNK_SIZE)
                val body = res.takeIf { it.isSuccessful }?.body() ?: return null
                if (body.items.isNotEmpty()) {
                    c.creditNoteRepository.syncCreditNotesWithServer(companyId, body.items, pruneMissing = false)
                }
                Triple(body.items.size, body.hasMore, body.nextBeforeId)
            }
            "quotations" -> {
                val res = c.apiService.backfillQuotations(beforeId, CHUNK_SIZE)
                val body = res.takeIf { it.isSuccessful }?.body() ?: return null
                if (body.items.isNotEmpty()) {
                    c.quotationRepository.syncQuotationsWithServer(companyId, body.items, pruneMissing = false)
                }
                Triple(body.items.size, body.hasMore, body.nextBeforeId)
            }
            else -> null
        }
    }

    companion object {
        private const val TAG = "HistoryBackfillWorker"
        private const val UNIQUE_PERIODIC_NAME = "digital_chopda_history_backfill"
        private const val CHUNK_SIZE = 100
        private const val MAX_CHUNKS_PER_ENTITY_PER_RUN = 5
        private const val CHUNK_YIELD_MS = 250L
        private val ENTITIES = listOf("contacts", "products", "orders", "payments", "purchases", "credit_notes", "quotations")

        fun schedulePeriodicBackfill(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .setRequiresBatteryNotLow(true)
                .build()

            val request = PeriodicWorkRequestBuilder<HistoryBackfillWorker>(
                30, TimeUnit.MINUTES
            )
                .setConstraints(constraints)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                UNIQUE_PERIODIC_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
