package com.digitalchopda.shared.util

import com.digitalchopda.shared.data.local.entity.InvoiceEntity
import kotlin.math.max
import kotlin.math.min
import kotlin.math.round

/**
 * Water Bucket FIFO Allocation & Settlement Engine.
 * 1:1 Kotlin port of frontend/src/utils/paymentFifo.js so APK and Web Dashboard
 * compute identical multi-invoice allocations down to the paisa.
 */
object PaymentFifoUtils {

    data class FifoResult(
        val selectedInvoiceIds: Set<Long>,
        val allocations: Map<Long, Double>
    )

    private fun round2(value: Double): Double = round(value * 100.0) / 100.0

    /**
     * Sorts open invoices oldest-first (FIFO order: createdAt ASC, id ASC).
     */
    fun sortInvoicesForFifo(invoices: List<InvoiceEntity>): List<InvoiceEntity> =
        invoices
            .filter {
                val st = it.status.uppercase()
                st !in setOf("PAID", "VOID", "VOIDED", "CANCELLED", "CANCELED", "DRAFT") && it.balanceDue > 0.01
            }
            .sortedWith(
                compareBy<InvoiceEntity> {
                    DateTimeUtils.parseIsoDateToMillis(it.invoiceDate).takeIf { ms -> ms > 0L } ?: it.createdAt
                }.thenBy { it.id }
            )

    /**
     * Automatically selects invoices from oldest to newest based on total payment cash
     * and calculates chronological FIFO allocations.
     */
    fun autoSelectAndAllocateFifo(
        totalCash: Double,
        invoices: List<InvoiceEntity>,
        requireServerOrderId: Boolean = false
    ): FifoResult {
        var remaining = max(0.0, round2(totalCash))
        val selected = linkedSetOf<Long>()
        val allocs = linkedMapOf<Long, Double>()

        for (inv in invoices) {
            val due = max(0.0, round2(inv.balanceDue))
            val eligible = !requireServerOrderId || (inv.serverOrderId ?: 0L) > 0L
            if (remaining > 0.0 && due > 0.0 && eligible) {
                val take = round2(min(remaining, due))
                if (take > 0.0) {
                    allocs[inv.id] = take
                    selected.add(inv.id)
                    remaining = max(0.0, round2(remaining - take))
                } else {
                    allocs[inv.id] = 0.0
                }
            } else {
                allocs[inv.id] = 0.0
            }
        }
        return FifoResult(selectedInvoiceIds = selected, allocations = allocs)
    }

    /**
     * Calculates FIFO allocations across a user-selected subset of invoices.
     */
    fun calculateFifoAllocations(
        totalCash: Double,
        checkedIds: Set<Long>,
        invoices: List<InvoiceEntity>,
        requireServerOrderId: Boolean = false
    ): Map<Long, Double> {
        var remaining = max(0.0, round2(totalCash))
        val allocs = linkedMapOf<Long, Double>()

        for (inv in invoices) {
            val eligible = !requireServerOrderId || (inv.serverOrderId ?: 0L) > 0L
            if (checkedIds.contains(inv.id) && eligible) {
                val due = max(0.0, round2(inv.balanceDue))
                val take = round2(min(remaining, due))
                allocs[inv.id] = take
                remaining = max(0.0, round2(remaining - take))
            } else {
                allocs[inv.id] = 0.0
            }
        }
        return allocs
    }

    /**
     * Caps single-bill applied cash+tds against grandTotal so local Room state never
     * marks an invoice overpaid. Returns Pair(newPaidAmount, excessAdvance).
     */
    fun computeCappedSingleBillPayment(
        grandTotal: Double,
        currentPaidAmount: Double,
        paymentCash: Double,
        tdsAmount: Double = 0.0
    ): Pair<Double, Double> {
        val remainingDue = max(0.0, round2(grandTotal - currentPaidAmount))
        val effectiveTds = max(0.0, round2(tdsAmount))
        val effectiveCash = max(0.0, round2(paymentCash))
        val cashNeeded = max(0.0, round2(remainingDue - effectiveTds))
        val cashApplied = min(effectiveCash, cashNeeded)
        val totalApplied = min(remainingDue, round2(cashApplied + effectiveTds))
        val newPaid = round2(currentPaidAmount + totalApplied)
        val excessAdvance = max(0.0, round2(effectiveCash - cashApplied))
        return newPaid to excessAdvance
    }

    /**
     * Filters treasury accounts matching the selected payment mode (matches Web treasuryAccounts.js).
     */
    fun filterTreasuryAccountsForMode(
        accounts: List<com.digitalchopda.shared.network.ApiTreasuryAccountDto>,
        paymentMode: String
    ): List<com.digitalchopda.shared.network.ApiTreasuryAccountDto> {
        if (accounts.isEmpty()) return emptyList()
        val mode = paymentMode.lowercase()
        val isCash = mode == "cash"
        val filtered = accounts.filter { acc ->
            val type = acc.accountType.lowercase()
            if (isCash) type == "cash" else type != "cash"
        }
        return if (filtered.isNotEmpty()) filtered else accounts
    }
}
