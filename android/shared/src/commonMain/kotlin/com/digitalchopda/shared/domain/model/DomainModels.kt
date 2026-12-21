package com.digitalchopda.shared.domain.model

import androidx.compose.runtime.Immutable
import com.digitalchopda.shared.currentEpochMillis
import com.digitalchopda.shared.generateUuid
import com.digitalchopda.shared.platformFormatDecimal
import kotlinx.serialization.Serializable

@Immutable
data class Company(
    val id: Long = 0,
    val firmName: String,
    val ownerName: String,
    val gstin: String = "",
    val phone: String = "",
    val address: String = "",
    val stateCode: String = "24", // Gujarat default
    val financialYear: String = "26-27",
    val invoicePrefix: String = "DC",
    val currencySymbol: String = "₹",
    val isActive: Boolean = false,
    val upiVpa: String = "",
    val bankName: String = "",
    val bankAccountNo: String = "",
    val bankIfsc: String = "",
    val bankBranch: String = "",
    val whatsappBotEnabled: Boolean = false,
    val autoRoundOff: Boolean = true,
    val plan: String = "STARTER",
    val isExpired: Boolean = false,
    val invoiceTemplate: String = "spreadsheet",
    val quotationTemplate: String = "",
    val creditNoteTemplate: String = "",
    val showHsnOnInvoice: Boolean = true,
    val showDescOnInvoice: Boolean = true,
    val showDiscountOnInvoice: Boolean = true,
    val showPreviousBalance: Boolean = false,
    val showMobileOnInvoice: Boolean = true,
    val showUpiQrOnInvoice: Boolean = true,
    val defaultDueDays: Int = 15,
    val negativeStockPolicy: String = "warn",
    val invoiceNextNumber: Long = 1L,
    val invoicePadding: Int = 0,
    val receiptPrefix: String = "",
    val receiptNextNumber: Long = 1L,
    val termsAndConditions: String = "",
    val invoiceNotes: String = "",
    val signatureImage: String = "",
    val logoImage: String = "",
    val printerPaper: String = "58mm",
    val thermalLayout: String = "compact",
    val multiGodownEnabled: Boolean = false,
    val createdAt: Long = currentEpochMillis()
) {
    val effectiveQuotationTemplate: String
        get() = quotationTemplate.ifBlank { invoiceTemplate }.ifBlank { "spreadsheet" }

    val effectiveCreditNoteTemplate: String
        get() = creditNoteTemplate.ifBlank { invoiceTemplate }.ifBlank { "spreadsheet" }
}

/**
 * Builds a GST Rule 46(b) compliant offline sub-series prefix (total invoice length <= 16 chars,
 * only [A-Za-z0-9/-]). Example: ("INV-", "M1", 4) -> "INV-M1-" (INV-M1-0001 = 11 chars).
 */
fun buildOfflineSubseriesPrefix(bizPrefix: String?, deviceTag: String = "M1", padding: Int = 4): String {
    val cleanTag = deviceTag.replace(Regex("[^a-zA-Z0-9]"), "").uppercase().ifBlank { "M1" }
    val safePad = padding.coerceIn(3, 6)
    val sanitizedBase = (bizPrefix ?: "INV-").trim().replace(Regex("[^a-zA-Z0-9/-]"), "").trimEnd('/')
    val maxBaseLen = (16 - safePad - cleanTag.length - 2).coerceAtLeast(0)
    var trimmedBase = sanitizedBase.take(maxBaseLen)
    if (trimmedBase.isNotEmpty() && !trimmedBase.endsWith("-") && !trimmedBase.endsWith("/")) {
        trimmedBase = "$trimmedBase-"
    }
    val combined = "$trimmedBase$cleanTag-"
    return if (combined.length + safePad <= 16) combined else "$cleanTag-".take((16 - safePad).coerceAtLeast(1))
}

@Immutable
data class SequenceLease(
    val id: Long = 0,
    val companyId: Long,
    val prefix: String = "DC",
    val financialYear: String = "26-27",
    val rangeStart: Long = 1001L,
    val rangeEnd: Long = 1200L,
    val currentCursor: Long = 1001L,
    val deviceId: String = "DEVICE-01",
    val lastRenewedAt: Long = currentEpochMillis(),
    val padding: Int = 5,
    val formatStyle: String = "fy_slash",
    val seriesMode: String = "shared_range",
    val deviceTag: String = ""
) {
    val totalCapacity: Long get() = rangeEnd - rangeStart + 1
    val remainingCapacity: Long get() = (rangeEnd - currentCursor + 1).coerceAtLeast(0)
    val isExhausted: Boolean get() = currentCursor > rangeEnd
    val remainingPercentage: Float get() = if (totalCapacity > 0) (remainingCapacity.toFloat() / totalCapacity.toFloat()) * 100f else 0f
    val needsRenewal: Boolean get() = isExhausted || remainingPercentage <= 20f

    /**
     * Formats invoice numbers as direct sub-series (e.g. INV-M1-0001) or legacy FY/seq (DC/26-27/00004).
     */
    fun formatInvoiceNumber(sequence: Long): String {
        val safePad = padding.coerceIn(1, 6)
        val seqStr = sequence.toString().padStart(safePad, '0')
        return if (formatStyle == "direct") {
            "$prefix$seqStr"
        } else {
            "$prefix/$financialYear/$seqStr"
        }
    }

    fun currentFormattedNumber(): String = formatInvoiceNumber(currentCursor)
}

enum class StockStatus {
    IN_STOCK,
    LOW_STOCK,
    OUT_OF_STOCK
}

@Immutable
data class InventoryItem(
    val id: Long = 0,
    val companyId: Long,
    val sku: String,
    val barcode: String = "",
    val itemName: String,
    val packSize: String = "1 Unit",
    val quantity: Int = 0,
    val sellingPrice: Double = 0.0,
    val costPrice: Double = 0.0,
    val gstRatePercent: Double = 18.0,
    val minStockThreshold: Int = 5,
    val version: Int = 1, // Monotonic version for delta rebasing
    val lastUpdated: Long = currentEpochMillis()
) {
    val status: StockStatus
        get() = when {
            quantity <= 0 -> StockStatus.OUT_OF_STOCK
            quantity <= minStockThreshold -> StockStatus.LOW_STOCK
            else -> StockStatus.IN_STOCK
        }
}

@Immutable
data class Product(
    val id: Long = 0,
    val companyId: Long,
    val name: String,
    val defaultPrice: Double,
    val hsnCode: String? = null,
    val gstRate: Double = 18.0,
    val unit: String = "PCS",
    val stockQuantity: Double = 0.0,
    val minStockAlert: Double = 5.0,
    val purchasePrice: Double = 0.0,
    val sku: String? = null,
    val barcode: String? = null,
    val primaryImageUrl: String? = null,
    val wholesalePrice: Double? = null,
    val wholesaleQuantity: Double = 0.0,
    val batchNumber: String? = null,
    val expiryDate: String? = null,
    val showInOnlineStore: Boolean = true,
    val isTaxIncluded: Boolean = false,
    val onlinePrice: Double? = null,
    val categoryId: Long? = null,
    val categoryName: String? = null,
    val itemType: String = "product",
    val mrp: Double? = null,
    val description: String? = null,
    val alternateUnit: String? = null,
    val unitConversionRate: Double? = null,
    val serverProductId: Long? = null,
    val createdAt: Long = currentEpochMillis()
)

@Immutable
data class ProductCustomerPurchase(
    val invoiceId: Long,
    val invoiceNumber: String,
    val customerName: String,
    val customerPhone: String,
    val quantity: Double,
    val unitPrice: Double,
    val totalAmount: Double,
    val invoiceDate: Long,
    val status: String
)

@Immutable
data class ProductSupplierReceipt(
    val purchaseId: Long,
    val purchaseNumber: String,
    val supplierName: String,
    val supplierPhone: String = "",
    val quantity: Double,
    val unitPrice: Double,
    val totalAmount: Double,
    val purchaseDate: Long
)

fun formatQuantity(qty: Double): String {
    if (kotlin.math.abs(qty - qty.toLong()) < 0.0001) return qty.toLong().toString()
    return platformFormatDecimal(qty, 2).trimEnd('0').trimEnd('.')
}

private fun roundQuantity3(qty: Double): Double {
    val rounded = kotlin.math.round(qty * 1000.0) / 1000.0
    return if (kotlin.math.abs(rounded) < 0.0001) 0.0 else rounded
}

/**
 * Steps quantity down cleanly: any value <= 1 drops straight to [min] (e.g., 1 -> 0),
 * never getting stuck on residual decimals like 0.01.
 */
fun stepQuantityDown(current: Double, min: Double = 0.0): Double {
    val safeMin = min.coerceAtLeast(0.0)
    if (current <= safeMin + 1e-6) return safeMin
    val next = if (current > 1.0 + 1e-6) {
        roundQuantity3(current - 1.0).coerceAtLeast(safeMin)
    } else {
        safeMin
    }
    return roundQuantity3(next).coerceAtLeast(safeMin)
}

/**
 * Steps quantity up cleanly: incrementing from 0 goes straight to 1 (capped at [max]),
 * avoiding 1.01 / 2.01 drift.
 */
fun stepQuantityUp(current: Double, max: Double = 99999.0): Double {
    val safeMax = max.coerceAtLeast(0.0)
    if (current >= safeMax - 1e-6) return safeMax
    val rawNext = if (current <= 0.0001) 1.0 else roundQuantity3(current + 1.0)
    return roundQuantity3(rawNext).coerceAtMost(safeMax)
}

@Immutable
@Serializable
data class LineItem(
    val itemId: Long = 0,
    val sku: String = "",
    val title: String = "",
    val unitPrice: Double = 0.0,
    val quantity: Double = 1.0,
    val gstRatePercent: Double = 18.0,
    val isTaxIncluded: Boolean = false,
    val discountPercent: Double = 0.0,
    val discountAmount: Double = 0.0,
    val discountMode: String = if (discountAmount > 0.0 && discountPercent <= 0.0) "amount" else "percent",
    val unit: String = "PCS",
    val productId: Long? = null,
    val batchId: Long? = null
) {
    private fun r2(v: Double): Double {
        val scaled = v * 100.0
        val rounded = if (scaled >= 0.0) kotlin.math.floor(scaled + 0.5 + 1e-9) else kotlin.math.ceil(scaled - 0.5 - 1e-9)
        return rounded / 100.0
    }

    /** Unit rate excluding GST (expected by backend order/quotation/challan APIs) */
    val baseUnitPrice: Double get() = if (isTaxIncluded && gstRatePercent > 0.0) {
        val raw = unitPrice / (1.0 + (gstRatePercent / 100.0))
        kotlin.math.round(raw * 10000.0) / 10000.0
    } else {
        unitPrice
    }
    private val grossTaxable: Double get() = r2(
        if (isTaxIncluded && gstRatePercent > 0.0) {
            (unitPrice * quantity) / (1.0 + (gstRatePercent / 100.0))
        } else {
            unitPrice * quantity
        }
    )
    private val netInclusiveTotal: Double get() {
        val grossInc = r2(unitPrice * quantity)
        return when {
            discountAmount > 0.0 -> r2((grossInc - discountAmount.coerceAtMost(grossInc)).coerceAtLeast(0.0))
            discountPercent > 0.0 -> r2((grossInc * (1.0 - (discountPercent.coerceIn(0.0, 100.0) / 100.0))).coerceAtLeast(0.0))
            else -> grossInc
        }
    }
    /** Computed line-level pre-tax discount deducted before GST calculation */
    val discountValue: Double get() = when {
        discountAmount > 0.0 -> {
            val preTaxAmt = if (isTaxIncluded && gstRatePercent > 0.0) {
                discountAmount / (1.0 + (gstRatePercent / 100.0))
            } else {
                discountAmount
            }
            r2(preTaxAmt).coerceAtMost(grossTaxable)
        }
        discountPercent > 0.0 -> r2(grossTaxable * (discountPercent.coerceIn(0.0, 100.0) / 100.0)).coerceAtMost(grossTaxable)
        else -> 0.0
    }
    val subtotal: Double get() = if (isTaxIncluded && gstRatePercent > 0.0) {
        r2((netInclusiveTotal / (1.0 + (gstRatePercent / 100.0))).coerceAtLeast(0.0))
    } else {
        r2((grossTaxable - discountValue).coerceAtLeast(0.0))
    }
    val gstAmount: Double get() = if (isTaxIncluded && gstRatePercent > 0.0) {
        r2((netInclusiveTotal - subtotal).coerceAtLeast(0.0))
    } else {
        r2(subtotal * (gstRatePercent / 100.0))
    }
    val total: Double get() = if (isTaxIncluded && gstRatePercent > 0.0) {
        netInclusiveTotal
    } else {
        r2(subtotal + gstAmount)
    }
}

enum class InvoiceStatus {
    UNPAID,
    PAID,
    PARTIAL
}

enum class PaymentMode {
    CASH,
    UPI,
    BANK
}

enum class SyncStatus {
    PENDING_SYNC,
    SYNCED,
    FAILED
}

@Immutable
data class Invoice(
    val id: Long = 0,
    val companyId: Long,
    val invoiceNumber: String,
    val customerName: String,
    val customerPhone: String,
    val items: List<LineItem> = emptyList(),
    val subtotal: Double,
    val cgst: Double,
    val sgst: Double,
    val igst: Double,
    val roundOff: Double,
    val grandTotal: Double,
    val paidAmount: Double = 0.0,
    val balanceDue: Double = 0.0,
    val status: InvoiceStatus = InvoiceStatus.PAID,
    val paymentMode: PaymentMode = PaymentMode.UPI,
    val syncStatus: SyncStatus = SyncStatus.PENDING_SYNC,
    val serverOrderId: Long? = null,
    val idempotencyKey: String = generateUuid(),
    val createdAt: Long = currentEpochMillis(),
    val customerGstin: String = "",
    val customerState: String = "",
    val invoiceDate: String? = null,
    val dueDate: String? = null,
    val orderRef: String? = null,
    val billingAddressId: Long? = null,
    val billingName: String? = null,
    val billingPhone: String? = null,
    val billingAddress: String? = null,
    val billingCity: String? = null,
    val billingState: String? = null,
    val billingPincode: String? = null,
    val shippingAddressId: Long? = null,
    val shippingName: String? = null,
    val shippingPhone: String? = null,
    val shippingAddress: String? = null,
    val shippingCity: String? = null,
    val shippingState: String? = null,
    val shippingPincode: String? = null,
    val shippingGstin: String? = null,
    val shippingLegalName: String? = null,
    val discountType: String = "none",
    val discountMode: String = "percent",
    val discountValue: Double = 0.0,
    val discountAmount: Double = 0.0,
    val isDiscountBeforeTax: Boolean = true,
    val godownId: Long? = null
)

enum class LeadPriority {
    HOT,
    WARM,
    COLD,
    CONVERTED
}

@Immutable
data class Lead(
    val id: Long = 0,
    val companyId: Long,
    val customerName: String,
    val businessName: String,
    val phone: String,
    val priority: LeadPriority = LeadPriority.HOT,
    val requirementDetails: String,
    val expectedDealValue: Double,
    val followUpTimestamp: Long = currentEpochMillis() + 86400000L, // +1 day
    val isClosed: Boolean = false
)

@Immutable
data class Customer(
    val id: Long = 0,
    val companyId: Long,
    val name: String,
    val phone: String,
    val gstin: String = "",
    val balance: Double = 0.0,
    val address: String = ""
)

@Immutable
data class UserSession(
    val userId: String,
    val mobileNumber: String,
    val ownerName: String,
    val activeCompanyId: Long,
    val accessToken: String,
    val refreshToken: String,
    val isLoggedIn: Boolean = true
)

@Immutable
data class PartyLedgerAllocationLine(
    val type: String = "allocation", // "allocation", "excess", "remaining"
    val orderId: Long? = null,
    val purchaseId: Long? = null,
    val invoiceNumber: String? = null,
    val amount: Double = 0.0,
    val label: String = ""
)

@Immutable
data class PartyLedgerEntry(
    val id: String,
    val date: Long,
    val voucherType: String, // Opening Balance, Sales Invoice, Payment In, Payment Out, Credit Note
    val refNumber: String,
    val particulars: String,
    val debit: Double, // You Gave / Udhar (ઉધાર)
    val credit: Double, // You Got / Jama (જમા)
    val runningBalance: Double,
    val paymentMode: String = "—",
    val dueDateLabel: String? = null,
    val allocationsBreakdown: List<PartyLedgerAllocationLine> = emptyList()
)

@Immutable
data class Party360Detail(
    val customer: com.digitalchopda.shared.data.local.entity.CustomerEntity,
    val invoices: List<com.digitalchopda.shared.data.local.entity.InvoiceEntity> = emptyList(),
    val quotations: List<com.digitalchopda.shared.data.local.entity.QuotationEntity> = emptyList(),
    val payments: List<com.digitalchopda.shared.data.local.entity.PaymentEntity> = emptyList(),
    val ledgerEntries: List<PartyLedgerEntry> = emptyList(),
    val totalBilled: Double = 0.0,
    val totalCollected: Double = 0.0,
    val netOutstanding: Double = 0.0,
    val totalLedgerCount: Int? = null,
    val hasMoreLedgerEntries: Boolean = false
)

@Immutable
data class PurchaseItem(
    val id: Long = 0,
    val purchaseId: Long = 0,
    val productName: String,
    val quantity: Double,
    val unitPrice: Double,
    val gstRate: Double = 0.0,
    val hsnCode: String? = null
) {
    val subtotal: Double get() = quantity * unitPrice
    val taxAmount: Double get() = subtotal * (gstRate / 100.0)
    val totalAmount: Double get() = subtotal + taxAmount
}

@Immutable
data class Purchase(
    val id: Long = 0,
    val companyId: Long,
    val supplierId: Long,
    val purchaseNumber: String,
    val vendorBillNumber: String = "",
    val supplierInvoiceNo: String = "",
    val subtotal: Double = 0.0,
    val taxAmount: Double = 0.0,
    val grandTotal: Double = 0.0,
    val paidAmount: Double = 0.0,
    val paymentStatus: String = "unpaid",
    val paymentMethod: String = "cash",
    val notes: String = "",
    val godownId: Long? = null,
    val purchaseDate: Long = currentEpochMillis(),
    val items: List<PurchaseItem> = emptyList(),
    val serverPurchaseId: Long? = null,
    val syncStatus: String = "PENDING_SYNC",
    val createdAt: Long = currentEpochMillis()
)

@Immutable
data class StockAdjustment(
    val id: Long = 0,
    val companyId: Long,
    val productId: Long,
    val adjustmentType: String, // 'add', 'reduce', 'set'
    val quantity: Double,
    val previousStock: Double,
    val newStock: Double,
    val reason: String = "Manual Adjustment",
    val notes: String? = null,
    val createdAt: Long = currentEpochMillis()
)

@Immutable
data class OrderRevision(
    val id: Long = 0,
    val companyId: Long,
    val orderId: Long,
    val revisionNumber: Int = 1,
    val revisionDate: Long = currentEpochMillis(),
    val previousTotal: Double,
    val newTotal: Double,
    val deltaAmount: Double = 0.0,
    val reason: String? = null,
    val itemsSnapshotJson: String = "[]",
    val newItemsSnapshotJson: String = "[]",
    val createdAt: Long = currentEpochMillis()
)

@Immutable
data class ReturnItemQuota(
    val productName: String,
    val billedQuantity: Double,
    val alreadyReturnedQuantity: Double,
    val remainingQuantity: Double,
    val unitPrice: Double,
    val gstRatePercent: Double,
    val isTaxIncluded: Boolean = false,
    val unit: String = "PCS",
    val sku: String = "",
    val itemId: Long = 0L,
    val productId: Long? = null
) {
    val isFullyReturned: Boolean get() = remainingQuantity <= 0.0001
}

/**
 * Computes per-item returnable quotas from original invoice line items and a map of
 * normalized (trimmed, lowercase) product names to already-returned quantities.
 */
fun buildReturnItemQuotas(
    billedItems: List<LineItem>,
    alreadyReturnedByName: Map<String, Double>
): List<ReturnItemQuota> {
    val remainingReturnedPool = mutableMapOf<String, Double>()
    alreadyReturnedByName.forEach { (rawKey, qty) ->
        val norm = rawKey.trim().lowercase()
        if (norm.isNotBlank() && qty > 0.0) {
            remainingReturnedPool[norm] = (remainingReturnedPool[norm] ?: 0.0) + qty
        }
    }
    return billedItems.map { item ->
        val key = item.title.trim().lowercase()
        val billed = item.quantity.coerceAtLeast(0.0)
        val pooledReturned = remainingReturnedPool[key] ?: 0.0
        val appliedReturned = minOf(billed, pooledReturned)
        remainingReturnedPool[key] = (pooledReturned - appliedReturned).coerceAtLeast(0.0)
        val rawRem = (billed - appliedReturned).coerceAtLeast(0.0)
        val remaining = if (rawRem <= 0.0001) 0.0 else kotlin.math.round(rawRem * 10000.0) / 10000.0
        val returned = if (appliedReturned <= 0.0001) 0.0 else kotlin.math.round(appliedReturned * 10000.0) / 10000.0
        val effectiveRate = if (item.quantity > 0.0 && item.discountAmount > 0.0) {
            kotlin.math.round((item.subtotal / item.quantity) * 10000.0) / 10000.0
        } else if (item.discountPercent > 0.0) {
            kotlin.math.round((item.baseUnitPrice * (1.0 - item.discountPercent / 100.0)) * 10000.0) / 10000.0
        } else {
            item.baseUnitPrice
        }
        ReturnItemQuota(
            productName = item.title,
            billedQuantity = billed,
            alreadyReturnedQuantity = returned,
            remainingQuantity = remaining,
            unitPrice = effectiveRate,
            gstRatePercent = item.gstRatePercent,
            isTaxIncluded = false,
            unit = item.unit,
            sku = item.sku,
            itemId = item.itemId,
            productId = item.productId
        )
    }
}



