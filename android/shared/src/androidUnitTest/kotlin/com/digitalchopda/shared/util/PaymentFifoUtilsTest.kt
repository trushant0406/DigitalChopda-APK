package com.digitalchopda.shared.util

import com.digitalchopda.shared.data.local.entity.InvoiceEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PaymentFifoUtilsTest {

    private fun inv(
        id: Long,
        invoiceNo: String,
        grandTotal: Double,
        paidAmount: Double = 0.0,
        createdAt: Long,
        serverOrderId: Long? = id + 100
    ) = InvoiceEntity(
        id = id,
        companyId = 1L,
        serverOrderId = serverOrderId,
        invoiceNumber = invoiceNo,
        customerName = "TRUSHANT",
        customerPhone = "9876543210",
        itemsSummary = "Item",
        subtotal = grandTotal,
        cgst = 0.0,
        sgst = 0.0,
        igst = 0.0,
        roundOff = 0.0,
        grandTotal = grandTotal,
        paidAmount = paidAmount,
        paymentMode = "upi",
        status = if (paidAmount >= grandTotal) "PAID" else if (paidAmount > 0) "PARTIAL" else "PENDING",
        syncStatus = "SYNCED",
        idempotencyKey = "test-key-$id",
        createdAt = createdAt
    )

    @Test
    fun sortInvoicesForFifo_ordersOldestFirstAndExcludesPaid() {
        val list = listOf(
            inv(3, "INV-3", 5270.0, 0.0, createdAt = 3000),
            inv(4, "INV-4", 1000.0, 1000.0, createdAt = 500), // PAID
            inv(1, "INV-1", 27615.0, 0.0, createdAt = 1000),
            inv(2, "INV-2", 7110.0, 0.0, createdAt = 2000)
        )
        val sorted = PaymentFifoUtils.sortInvoicesForFifo(list)
        assertEquals(listOf("INV-1", "INV-2", "INV-3"), sorted.map { it.invoiceNumber })
    }

    @Test
    fun autoSelectAndAllocateFifo_fillsOldestFirstWithPartialSpillover() {
        val invoices = listOf(
            inv(1, "INV-1", 27615.0, createdAt = 1000),
            inv(2, "INV-2", 7110.0, createdAt = 2000),
            inv(3, "INV-3", 5270.0, createdAt = 3000)
        )
        val res = PaymentFifoUtils.autoSelectAndAllocateFifo(30000.0, invoices, requireServerOrderId = true)
        assertEquals(setOf(1L, 2L), res.selectedInvoiceIds)
        assertEquals(27615.0, res.allocations[1L] ?: 0.0, 0.001)
        assertEquals(2385.0, res.allocations[2L] ?: 0.0, 0.001)
        assertEquals(0.0, res.allocations[3L] ?: 0.0, 0.001)
    }

    @Test
    fun autoSelectAndAllocateFifo_skipsUnsyncedInvoicesWhenRequired() {
        val invoices = listOf(
            inv(1, "INV-1", 500.0, createdAt = 1000, serverOrderId = null),
            inv(2, "INV-2", 1000.0, createdAt = 2000, serverOrderId = 202L)
        )
        val res = PaymentFifoUtils.autoSelectAndAllocateFifo(800.0, invoices, requireServerOrderId = true)
        assertEquals(setOf(2L), res.selectedInvoiceIds)
        assertEquals(0.0, res.allocations[1L] ?: 0.0, 0.001)
        assertEquals(800.0, res.allocations[2L] ?: 0.0, 0.001)
    }

    @Test
    fun calculateFifoAllocations_onlyDistributesAcrossCheckedBills() {
        val invoices = listOf(
            inv(1, "INV-1", 1000.0, createdAt = 1000),
            inv(2, "INV-2", 2000.0, createdAt = 2000),
            inv(3, "INV-3", 3000.0, createdAt = 3000)
        )
        val allocs = PaymentFifoUtils.calculateFifoAllocations(2500.0, setOf(1L, 3L), invoices)
        assertEquals(1000.0, allocs[1L] ?: 0.0, 0.001)
        assertEquals(0.0, allocs[2L] ?: 0.0, 0.001)
        assertEquals(1500.0, allocs[3L] ?: 0.0, 0.001)
    }

    @Test
    fun computeCappedSingleBillPayment_capsAtGrandTotalAndReturnsExcessAdvance() {
        val (newPaid, excess) = PaymentFifoUtils.computeCappedSingleBillPayment(
            grandTotal = 500.0,
            currentPaidAmount = 100.0,
            paymentCash = 600.0,
            tdsAmount = 0.0
        )
        assertEquals(500.0, newPaid, 0.001)
        assertEquals(200.0, excess, 0.001)
    }

    @Test
    fun computeCappedSingleBillPayment_handlesTdsSettlementCorrectly() {
        val (newPaid, excess) = PaymentFifoUtils.computeCappedSingleBillPayment(
            grandTotal = 1000.0,
            currentPaidAmount = 0.0,
            paymentCash = 990.0,
            tdsAmount = 10.0
        )
        assertEquals(1000.0, newPaid, 0.001)
        assertTrue(excess < 0.001)
    }
}
