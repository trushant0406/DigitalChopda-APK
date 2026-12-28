package com.digitalchopda.shared.util

import com.digitalchopda.shared.data.local.entity.InvoiceEntity
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Verifies PaymentFifoUtils sorts by effective invoiceDate (matching backend credit.js:1277,1490),
 * falling back to createdAt when invoiceDate is null/blank, with deterministic id ASC tie-breaking.
 * Guards against regression of BUG-P2-02.
 */
class PaymentFifoBackdatedAndEdgeCasesTest {

    private fun inv(
        id: Long,
        invoiceNo: String,
        grandTotal: Double,
        createdAt: Long,
        invoiceDate: String? = null,
        status: String = "PENDING"
    ) = InvoiceEntity(
        id = id,
        companyId = 1L,
        serverOrderId = id + 1000L,
        invoiceNumber = invoiceNo,
        customerName = "QA Party",
        customerPhone = "9876543210",
        itemsSummary = "Item",
        subtotal = grandTotal,
        cgst = 0.0,
        sgst = 0.0,
        igst = 0.0,
        roundOff = 0.0,
        grandTotal = grandTotal,
        paidAmount = 0.0,
        paymentMode = "upi",
        status = status,
        syncStatus = "SYNCED",
        idempotencyKey = "fifo-key-$id",
        invoiceDate = invoiceDate,
        createdAt = createdAt
    )

    @Test
    fun sortInvoicesForFifo_prioritizesBackdatedInvoiceDateOverCreatedAt() {
        val list = listOf(
            inv(1, "INV-NEW-DATE", 500.0, createdAt = 1000L, invoiceDate = "2026-12-20"),
            inv(2, "INV-BACKDATED", 500.0, createdAt = 9000L, invoiceDate = "2026-12-01"),
            inv(3, "INV-MID-DATE", 500.0, createdAt = 5000L, invoiceDate = "2026-12-10")
        )
        val sorted = PaymentFifoUtils.sortInvoicesForFifo(list)
        assertEquals(listOf("INV-BACKDATED", "INV-MID-DATE", "INV-NEW-DATE"), sorted.map { it.invoiceNumber })
    }

    @Test
    fun sortInvoicesForFifo_excludesDraftVoidAndCancelledStatuses() {
        val list = listOf(
            inv(1, "INV-VALID", 100.0, createdAt = 1000L, status = "PENDING"),
            inv(2, "INV-VOID", 100.0, createdAt = 500L, status = "VOID"),
            inv(3, "INV-CANCELLED", 100.0, createdAt = 600L, status = "CANCELLED"),
            inv(4, "INV-DRAFT", 100.0, createdAt = 700L, status = "DRAFT"),
            inv(5, "INV-PAID", 100.0, createdAt = 800L, status = "PAID")
        )
        val sorted = PaymentFifoUtils.sortInvoicesForFifo(list)
        assertEquals(listOf("INV-VALID"), sorted.map { it.invoiceNumber })
    }

    @Test
    fun sortInvoicesForFifo_tieBreaksSameInvoiceDateByIdAsc() {
        val list = listOf(
            inv(30, "INV-30", 500.0, createdAt = 1000L, invoiceDate = "2026-12-15"),
            inv(10, "INV-10", 500.0, createdAt = 2000L, invoiceDate = "2026-12-15"),
            inv(20, "INV-20", 500.0, createdAt = 1500L, invoiceDate = "2026-12-15")
        )
        val sorted = PaymentFifoUtils.sortInvoicesForFifo(list)
        assertEquals(listOf("INV-10", "INV-20", "INV-30"), sorted.map { it.invoiceNumber })
    }
}
