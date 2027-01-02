package com.digitalchopda.shared

import com.digitalchopda.shared.core.network.SyncCoordinator
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SyncPerformanceAndCoalescingTest {

    @Test
    fun markFastSynced_suppressesDuplicateSyncsWithinWindow() {
        SyncCoordinator.reset()
        val companyId = 42L
        val t0 = 1_000_000L

        assertFalse(SyncCoordinator.wasRecentlyFastSynced(companyId, windowMs = 4_000L, nowMs = t0))
        SyncCoordinator.markFastSynced(companyId, timestampMs = t0)

        assertTrue(SyncCoordinator.wasRecentlyFastSynced(companyId, windowMs = 4_000L, nowMs = t0 + 1_500L))
        assertFalse(SyncCoordinator.wasRecentlyFastSynced(companyId, windowMs = 4_000L, nowMs = t0 + 4_001L))
        SyncCoordinator.reset()
    }

    @Test
    fun leaseVerifyWindow_skipsNetworkCheckWithin24Hours() {
        SyncCoordinator.reset()
        val key = "lease-verify:42:DEVICE-01"
        val now = currentEpochMillis()
        SyncCoordinator.markSynced(key, timestampMs = now)

        assertFalse(SyncCoordinator.shouldSyncScreenEntry(key, minFreshMs = 86_400_000L))
        SyncCoordinator.markSynced(key, timestampMs = now - 86_400_001L)
        assertTrue(SyncCoordinator.shouldSyncScreenEntry(key, minFreshMs = 86_400_000L))
        SyncCoordinator.reset()
    }

    @Test
    fun singleFlightMutex_coalescesConcurrentRefreshCallersToOneExecution() = runTest {
        val mutex = Mutex()
        var networkCalls = 0

        suspend fun simulatedRefresh(): Boolean {
            if (!mutex.tryLock()) {
                mutex.lock()
                mutex.unlock()
                return true
            }
            return try {
                networkCalls += 1
                delay(50)
                true
            } finally {
                mutex.unlock()
            }
        }

        val results = (1..5).map { async { simulatedRefresh() } }.awaitAll()
        assertTrue(results.all { it })
        assertEquals(1, networkCalls, "Expected 5 overlapping callers to coalesce into 1 network call")
    }

    @Test
    fun compactInrFormatting_preventsPartySummaryOverflowForCroresAndLakhs() {
        assertEquals("₹ 27,59,87,40,678", com.digitalchopda.shared.util.CurrencyFormatter.formatCompactINR(27_598_740_678.0))
        assertEquals("-₹ 38,54,50,085.53", com.digitalchopda.shared.util.CurrencyFormatter.formatCompactINR(-385_450_085.53))
        assertEquals("₹ 12,50,000", com.digitalchopda.shared.util.CurrencyFormatter.formatCompactINR(1_250_000.0))
    }

    @Test
    fun syncCoordinator_isolatesSyncWindowsPerCompany() {
        SyncCoordinator.reset()
        val now = 2_000_000L
        SyncCoordinator.markFastSynced(companyId = 10L, timestampMs = now)

        assertTrue(SyncCoordinator.wasRecentlyFastSynced(10L, windowMs = 4_000L, nowMs = now + 500L))
        assertFalse(SyncCoordinator.wasRecentlyFastSynced(20L, windowMs = 4_000L, nowMs = now + 500L))
        SyncCoordinator.reset()
    }
}
