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
        val totalDiscount: Double = 0.0,
        val itemsSubtotal: Double = subtotal,
        val itemDiscountsTotal: Double = 0.0,
        val orderDiscountAmount: Double = 0.0,
        val discountType: String = "none",
        val discountMode: String = "percent",
        val discountValue: Double = 0.0,
        val isDiscountBeforeTax: Boolean = true
    )

    private fun r2(v: Double): Double {
        val scaled = v * 100.0
        val rounded = if (scaled >= 0.0) kotlin.math.floor(scaled + 0.5 + 1e-9) else kotlin.math.ceil(scaled - 0.5 - 1e-9)
        return rounded / 100.0
    }

    fun calculateTaxes(
        items: List<LineItem>,
        isInterState: Boolean = false,
        autoRoundOff: Boolean = true,
        discountType: String = "none",
        discountMode: String = "percent",
        discountValue: Double = 0.0,
        isDiscountBeforeTax: Boolean = true
    ): CalculationResult {
        val rawType = discountType.lowercase()
        val hasLineDisc = items.any { it.discountValue > 0.0 }
        val safeMode = if (discountMode.equals("amount", ignoreCase = true)) "amount" else "percent"
        val safeVal = discountValue.coerceAtLeast(0.0)
        val normType = when {
            rawType == "entity_level" && safeVal > 0.0 -> "entity_level"
            rawType == "item_level" && hasLineDisc -> "item_level"
            hasLineDisc && (rawType != "entity_level" || safeVal <= 0.0) -> "item_level"
            safeVal > 0.0 && rawType != "none" -> "entity_level"
            else -> "none"
        }

        val lineData = items.map { item ->
            val gross = r2(item.baseUnitPrice * item.quantity)
            val lineDisc = if (normType == "entity_level") 0.0 else item.discountValue.coerceAtMost(gross)
            val lineNet = r2((gross - lineDisc).coerceAtLeast(0.0))
            Triple(item, lineNet, lineDisc)
        }

        val itemsSubtotal = r2(lineData.sumOf { it.second })
        val itemDiscountsTotal = r2(lineData.sumOf { it.third })

        var orderDiscountAmount = 0.0
        var discountRatio = 0.0
        if (normType == "entity_level" && isDiscountBeforeTax && safeVal > 0.0) {
            orderDiscountAmount = if (safeMode == "percent") {
                r2(itemsSubtotal * (safeVal.coerceAtMost(100.0) / 100.0)).coerceAtMost(itemsSubtotal)
            } else {
                r2(safeVal).coerceAtMost(itemsSubtotal)
            }
            discountRatio = if (itemsSubtotal > 0.0) (orderDiscountAmount / itemsSubtotal).coerceIn(0.0, 1.0) else 0.0
        }

        var totalTax = 0.0
        var cgst = 0.0
        var sgst = 0.0
        var igst = 0.0

        lineData.forEach { (item, lineNet, _) ->
            val effectiveTaxable = if (normType == "entity_level" && isDiscountBeforeTax && discountRatio > 0.0) {
                (lineNet * (1.0 - discountRatio)).coerceAtLeast(0.0)
            } else {
                lineNet
            }
            val lineTax = r2(effectiveTaxable * (item.gstRatePercent / 100.0))
            totalTax += lineTax
            if (isInterState) {
                igst += lineTax
            } else {
                val lineCgst = r2(lineTax / 2.0)
                val lineSgst = r2(lineTax - lineCgst)
                cgst += lineCgst
                sgst += lineSgst
            }
        }

        totalTax = r2(totalTax)
        cgst = r2(cgst)
        sgst = r2(sgst)
        igst = r2(igst)

        if (normType == "entity_level" && !isDiscountBeforeTax && safeVal > 0.0) {
            val preDiscGross = r2(itemsSubtotal + totalTax)
            orderDiscountAmount = if (safeMode == "percent") {
                r2(preDiscGross * (safeVal.coerceAtMost(100.0) / 100.0)).coerceAtMost(preDiscGross)
            } else {
                r2(safeVal).coerceAtMost(preDiscGross)
            }
        }

        val netTaxableSubtotal = if (normType == "entity_level" && isDiscountBeforeTax) {
            r2((itemsSubtotal - orderDiscountAmount).coerceAtLeast(0.0))
        } else {
            itemsSubtotal
        }

        val rawTotal = r2((itemsSubtotal + totalTax - orderDiscountAmount).coerceAtLeast(0.0))
        val roundedGrandTotal: Double
        val roundOff: Double

        if (autoRoundOff) {
            roundedGrandTotal = kotlin.math.floor(rawTotal + 0.5)
            roundOff = r2(roundedGrandTotal - rawTotal)
        } else {
            roundedGrandTotal = rawTotal
            roundOff = 0.0
        }

        return CalculationResult(
            subtotal = netTaxableSubtotal,
            cgst = cgst,
            sgst = sgst,
            igst = igst,
            totalTax = totalTax,
            roundOff = roundOff,
            grandTotal = roundedGrandTotal,
            totalDiscount = r2(itemDiscountsTotal + orderDiscountAmount),
            itemsSubtotal = itemsSubtotal,
            itemDiscountsTotal = itemDiscountsTotal,
            orderDiscountAmount = orderDiscountAmount,
            discountType = normType,
            discountMode = safeMode,
            discountValue = if (normType == "entity_level") safeVal else 0.0,
            isDiscountBeforeTax = isDiscountBeforeTax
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
        customerState: String = "",
        discountType: String = "none",
        discountMode: String = "percent",
        discountValue: Double = 0.0,
        isDiscountBeforeTax: Boolean = true,
        godownId: Long? = null,
        invoiceDate: String? = null,
        dueDate: String? = null,
        orderRef: String? = null,
        billingAddressId: Long? = null,
        billingName: String? = null,
        billingPhone: String? = null,
        billingAddress: String? = null,
        billingCity: String? = null,
        billingState: String? = null,
        billingPincode: String? = null,
        shippingAddressId: Long? = null,
        shippingName: String? = null,
        shippingPhone: String? = null,
        shippingAddress: String? = null,
        shippingCity: String? = null,
        shippingState: String? = null,
        shippingPincode: String? = null,
        shippingGstin: String? = null,
        shippingLegalName: String? = null
    ): Invoice {
        val calc = calculateTaxes(
            items = items,
            isInterState = isInterState,
            autoRoundOff = company.autoRoundOff,
            discountType = discountType,
            discountMode = discountMode,
            discountValue = discountValue,
            isDiscountBeforeTax = isDiscountBeforeTax
        )
        val normalizedItems = if (calc.discountType == "entity_level") {
            items.map { it.copy(discountPercent = 0.0, discountAmount = 0.0) }
        } else {
            items
        }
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
            items = normalizedItems,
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
            customerState = customerState,
            invoiceDate = invoiceDate,
            dueDate = dueDate,
            orderRef = orderRef,
            billingAddressId = billingAddressId,
            billingName = billingName,
            billingPhone = billingPhone,
            billingAddress = billingAddress,
            billingCity = billingCity,
            billingState = billingState,
            billingPincode = billingPincode,
            shippingAddressId = shippingAddressId,
            shippingName = shippingName,
            shippingPhone = shippingPhone,
            shippingAddress = shippingAddress,
            shippingCity = shippingCity,
            shippingState = shippingState,
            shippingPincode = shippingPincode,
            shippingGstin = shippingGstin,
            shippingLegalName = shippingLegalName,
            discountType = calc.discountType,
            discountMode = calc.discountMode,
            discountValue = calc.discountValue,
            discountAmount = calc.orderDiscountAmount,
            isDiscountBeforeTax = calc.isDiscountBeforeTax,
            godownId = godownId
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
