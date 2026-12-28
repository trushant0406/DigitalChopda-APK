package com.digitalchopda.shared

import com.digitalchopda.shared.domain.model.SequenceLease
import com.digitalchopda.shared.generateUuid
import com.digitalchopda.shared.domain.usecase.AllocateLeaseUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/**
 * Rule 46 sequence lease allocation, boundary replenishment, and idempotency key tests.
 */
class InvoiceSequenceLeaseAndCollisionTest {
    private val allocator = AllocateLeaseUseCase()

    @Test
    fun allocateNextInvoiceNumber_incrementsCursorAndFormatsGstRule46Number() {
        val lease = SequenceLease(
            companyId = 37L,
            prefix = "DC",
            financialYear = "26-27",
            rangeStart = 1L,
            rangeEnd = 10L,
            currentCursor = 1L
        )
        val first = allocator.allocateNextInvoiceNumber(lease)
        val second = allocator.allocateNextInvoiceNumber(first.updatedLease)
        assertEquals("DC/26-27/00001", first.allocatedNumber)
        assertEquals("DC/26-27/00002", second.allocatedNumber)
        assertNotEquals(first.allocatedNumber, second.allocatedNumber)
        assertEquals(3L, second.updatedLease.currentCursor)
    }

    @Test
    fun allocateNextInvoiceNumber_flagsReplenishmentNearRangeEnd() {
        val lease = SequenceLease(
            companyId = 37L,
            prefix = "DC",
            financialYear = "26-27",
            rangeStart = 1L,
            rangeEnd = 10L,
            currentCursor = 9L
        )
        val result = allocator.allocateNextInvoiceNumber(lease)
        assertTrue(result.shouldRequestReplenishment)
    }

    @Test
    fun idempotencyKeys_areUniqueAcrossRapidDoubleTapAllocations() {
        val keys = (1..200).map { generateUuid() }.toSet()
        assertEquals(200, keys.size)
    }
}
