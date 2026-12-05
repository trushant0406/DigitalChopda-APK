package com.digitalchopda.shared.domain.usecase

import com.digitalchopda.shared.currentEpochMillis
import com.digitalchopda.shared.domain.model.Company
import com.digitalchopda.shared.domain.model.Invoice
import com.digitalchopda.shared.domain.model.InvoiceStatus
import com.digitalchopda.shared.domain.model.LineItem
import com.digitalchopda.shared.domain.model.PaymentMode
import com.digitalchopda.shared.domain.model.SequenceLease
import com.digitalchopda.shared.domain.model.SyncStatus
import com.digitalchopda.shared.generateUuid
import kotlin.math.round

/**
 * GST Rule 46 Sequence Lease Engine (KMP)
 */
class AllocateLeaseUseCase {

    data class AllocationResult(
        val allocatedNumber: String,
        val updatedLease: SequenceLease,
        val shouldRequestReplenishment: Boolean
    )

    fun allocateNextInvoiceNumber(currentLease: SequenceLease): AllocationResult {
        val nextSeq = currentLease.currentCursor
        val formattedNumber = currentLease.formatInvoiceNumber(nextSeq)

        val updatedLease = currentLease.copy(
            currentCursor = currentLease.currentCursor + 1
        )

        return AllocationResult(
            allocatedNumber = formattedNumber,
            updatedLease = updatedLease,
            shouldRequestReplenishment = updatedLease.needsRenewal
        )
    }
}

/**
 * Creates invoice with GST tax calculation, round-off and idempotency key (KMP)
 */
class CreateInvoiceUseCase {

    data class CalculationResult(
        val subtotal: Double,
        val cgst: Double,
        val sgst: Double,
        val igst: Double,
        val totalTax: Double,
        val roundOff: Double,
        val grandTotal: Double,
        val totalDiscount: Double = 0.0
    )

    fun calculateTaxes(
        items: List<LineItem>,
        isInterState: Boolean = false,
        autoRoundOff: Boolean = true
    ): CalculationResult {
        var subtotal = 0.0
        var totalTax = 0.0
        var totalDiscount = 0.0

        items.forEach { item ->
            val lineBase = round(item.subtotal * 100.0) / 100.0
            val lineTax = round(item.gstAmount * 100.0) / 100.0
            val lineDisc = round(item.discountValue * 100.0) / 100.0
            subtotal += lineBase
            totalTax += lineTax
            totalDiscount += lineDisc
        }

        subtotal = round(subtotal * 100.0) / 100.0
        totalTax = round(totalTax * 100.0) / 100.0
        totalDiscount = round(totalDiscount * 100.0) / 100.0

        val cgst: Double
        val sgst: Double
        val igst: Double

        if (isInterState) {
            cgst = 0.0
            sgst = 0.0
            igst = totalTax
        } else {
            cgst = round((totalTax / 2.0) * 100.0) / 100.0
            sgst = round((totalTax - cgst) * 100.0) / 100.0
            igst = 0.0
        }

        val rawTotal = round((subtotal + totalTax) * 100.0) / 100.0
        val roundedGrandTotal: Double
        val roundOff: Double

        if (autoRoundOff) {
            roundedGrandTotal = round(rawTotal)
            roundOff = round((roundedGrandTotal - rawTotal) * 100.0) / 100.0
        } else {
            roundedGrandTotal = rawTotal
            roundOff = 0.0
        }

        return CalculationResult(
            subtotal = subtotal,
            cgst = cgst,
            sgst = sgst,
            igst = igst,
            totalTax = totalTax,
            roundOff = roundOff,
            grandTotal = roundedGrandTotal,
            totalDiscount = totalDiscount
        )
    }

    fun buildInvoice(
        company: Company,
        invoiceNumber: String,
        customerName: String,
        customerPhone: String,
        items: List<LineItem>,
        isInterState: Boolean = false,
        status: InvoiceStatus = InvoiceStatus.PAID,
        paymentMode: PaymentMode = PaymentMode.UPI,
        paidAmount: Double = 0.0,
        customerGstin: String = "",
        customerState: String = ""
    ): Invoice {
        val calc = calculateTaxes(items, isInterState, autoRoundOff = company.autoRoundOff)
        val finalPaidAmount = when (status) {
            InvoiceStatus.PAID -> calc.grandTotal
            InvoiceStatus.PARTIAL -> paidAmount.coerceIn(0.0, calc.grandTotal)
            InvoiceStatus.UNPAID -> 0.0
        }
        val finalBalanceDue = (calc.grandTotal - finalPaidAmount).coerceAtLeast(0.0)
        return Invoice(
            companyId = company.id,
            invoiceNumber = invoiceNumber,
            customerName = customerName,
            customerPhone = customerPhone,
            items = items,
            subtotal = calc.subtotal,
            cgst = calc.cgst,
            sgst = calc.sgst,
            igst = calc.igst,
            roundOff = calc.roundOff,
            grandTotal = calc.grandTotal,
            paidAmount = finalPaidAmount,
            balanceDue = finalBalanceDue,
            status = status,
            paymentMode = paymentMode,
            syncStatus = SyncStatus.PENDING_SYNC,
            idempotencyKey = generateUuid(),
            createdAt = currentEpochMillis(),
            customerGstin = customerGstin,
            customerState = customerState
        )
    }
}

/**
 * Optimistic Multi-Device Stock Sync with Delta Rebasing (KMP)
 */
class RebaseStockUseCase {

    data class DeltaEvent(
        val itemId: Long,
        val deltaQuantity: Int,
        val baseVersion: Int
    )

    data class RebaseResult(
        val newQuantity: Int,
        val newVersion: Int,
        val committedCleanly: Boolean
    )

    fun applyDelta(
        currentServerQuantity: Int,
        currentServerVersion: Int,
        delta: DeltaEvent
    ): RebaseResult {
        val committedCleanly = (currentServerVersion == delta.baseVersion)
        val rebasedQuantity = (currentServerQuantity + delta.deltaQuantity).coerceAtLeast(0)
        val newVersion = currentServerVersion + 1

        return RebaseResult(
            newQuantity = rebasedQuantity,
            newVersion = newVersion,
            committedCleanly = committedCleanly
        )
    }
}
