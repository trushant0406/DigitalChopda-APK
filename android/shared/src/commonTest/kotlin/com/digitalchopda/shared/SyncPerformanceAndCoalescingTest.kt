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
}
