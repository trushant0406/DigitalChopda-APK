package com.digitalchopda.shared.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.digitalchopda.shared.currentEpochMillis
import com.digitalchopda.shared.generateUuid

@Entity(tableName = "companies")
data class CompanyEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val firmName: String,
    val ownerName: String,
    val gstin: String = "",
    val phone: String = "",
    val address: String = "",
    val stateCode: String = "24",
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
    val isSuspended: Boolean = false,
    val invoiceTemplate: String = "spreadsheet",
    val quotationTemplate: String = "",
    val creditNoteTemplate: String = "",
    val showHsnOnInvoice: Boolean = true,
    val showDescOnInvoice: Boolean = true,
    val showDiscountOnInvoice: Boolean = true,
    val showPreviousBalance: Boolean = false,
    val showMobileOnInvoice: Boolean = true,
    val showAttentionOnInvoice: Boolean = false,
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
)

@Entity(
    tableName = "sequence_leases",
    indices = [
        Index(value = ["companyId"])
    ]
)
data class LeaseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val companyId: Long,
    val prefix: String = "INV-M1-",
    val financialYear: String = "26-27",
    val rangeStart: Long = 1L,
    val rangeEnd: Long = 200L,
    val currentCursor: Long = 1L,
    val deviceId: String = "DEVICE-01",
    val lastRenewedAt: Long = currentEpochMillis(),
    val padding: Int = 4,
    val formatStyle: String = "direct",
    val seriesMode: String = "device_subseries",
    val deviceTag: String = "M1"
)

@Entity(
    tableName = "invoices",
    indices = [
        Index(value = ["companyId"]),
        Index(value = ["customerPhone"]),
        Index(value = ["invoiceNumber"]),
        Index(value = ["syncStatus"])
    ]
)
data class InvoiceEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val companyId: Long,
    val invoiceNumber: String,
    val customerName: String,
    val customerPhone: String,
    val itemsSummary: String, // e.g. "Cotton Fabric (x2), Silk Thread (x1)"
    val itemsJson: String = "",
    val subtotal: Double,
    val cgst: Double,
    val sgst: Double,
    val igst: Double,
    val roundOff: Double,
    val grandTotal: Double,
    val paidAmount: Double = 0.0,
    val status: String, // PAID, UNPAID, PARTIAL
    val paymentMode: String, // CASH, UPI, BANK
    val syncStatus: String, // PENDING_SYNC, SYNCED
    val idempotencyKey: String,
    val serverOrderId: Long? = null,
    val clientReferenceId: String = generateUuid(),
    val syncAttempts: Int = 0,
    val syncError: String? = null,
    val fulfillmentStatus: String = "not_ready", // not_ready, ready, dispatched, delivered
    val whatsappSentCount: Int = 0,
    val lastWhatsappSentAt: Long? = null,
    val irn: String? = null,
    val ackNo: String? = null,
    val signedQrCode: String? = null,
    val ewayBillNo: String? = null,
    val invoiceTemplate: String = "spreadsheet",
    val discountType: String = "none",
    val discountMode: String = "percent",
    val discountValue: Double = 0.0,
    val discountAmount: Double = 0.0,
    val isDiscountBeforeTax: Boolean = true,
    val godownId: Long? = null,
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
    val createdAt: Long = currentEpochMillis()
) {
    val balanceDue: Double
        get() = if (status.equals("PAID", ignoreCase = true)) 0.0 else maxOf(0.0, grandTotal - paidAmount)
}

@Entity(
    tableName = "payments",
    indices = [
        Index(value = ["companyId"]),
        Index(value = ["customerPhone"]),
        Index(value = ["syncStatus"]),
        Index(value = ["invoiceId"]),
        Index(value = ["orderId"]),
        Index(value = ["purchaseId"])
    ]
)
data class PaymentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val companyId: Long,
    val customerId: Long? = null,
    val customerPhone: String = "",
    val customerName: String = "",
    val invoiceId: Long? = null,
    val orderId: Long? = null,
    val purchaseId: Long? = null,
    val invoiceNumber: String = "",
    val amount: Double,
    val isJama: Boolean, // true = You Got (Credit), false = You Gave (Debit)
    val paymentMode: String = "cash", // CASH, UPI, BANK
    val receiptNumber: String = "",
    val notes: String = "",
    val syncStatus: String = "PENDING_SYNC",
    val serverPaymentId: Long? = null,
    val clientReferenceId: String = generateUuid(),
    val serverContactId: Long? = null,
    val isSettlement: Boolean = false,
    val isVoid: Boolean = false,
    val voidReason: String? = null,
    val voidedAt: Long? = null,
    val createdAt: Long = currentEpochMillis(),
    val allocationsJson: String? = null,
    val referenceNo: String? = null,
    val treasuryAccountId: Long? = null,
    val tdsAmount: Double = 0.0,
    val paidAtEpochMs: Long? = null,
    val unallocatedAmount: Double = 0.0
)

@Entity(
    tableName = "inventory_items",
    indices = [
        Index(value = ["companyId"]),
        Index(value = ["sku"]),
        Index(value = ["barcode"]),
        Index(value = ["companyId", "itemName"])
    ]
)
data class ItemEntity(
    @PrimaryKey(autoGenerate = true)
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
    val version: Int = 1, // Monotonic integer for delta rebasing
    val lastUpdated: Long = currentEpochMillis()
)

@Entity(
    tableName = "products",
    indices = [
        Index(value = ["companyId"]),
        Index(value = ["companyId", "name"], unique = true)
    ]
)
data class ProductEntity(
    @PrimaryKey(autoGenerate = true)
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
    val version: Int = 1,
    val syncStatus: String = "SYNCED",
    val serverProductId: Long? = null,
    val primaryImageUrl: String? = null,
    val wholesalePrice: Double? = null,
    val wholesaleQuantity: Double = 0.0,
    val batchNumber: String? = null,
    val expiryDate: String? = null,
    val hasBatches: Boolean = false,
    val hasSerials: Boolean = false,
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
    val createdAt: Long = currentEpochMillis()
)

@Entity(
    tableName = "leads",
    indices = [
        Index(value = ["companyId"]),
        Index(value = ["phone"])
    ]
)
data class LeadEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val companyId: Long,
    val customerName: String,
    val businessName: String,
    val phone: String,
    val priority: String, // HOT, WARM, COLD, CONVERTED
    val requirementDetails: String,
    val expectedDealValue: Double,
    val followUpTimestamp: Long,
    val isClosed: Boolean = false
)

@Entity(
    tableName = "customers",
    indices = [
        Index(value = ["companyId"]),
        Index(value = ["phone"])
    ]
)
data class CustomerEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val companyId: Long,
    val name: String,
    val phone: String,
    val gstin: String = "",
    val balance: Double = 0.0,
    val address: String = "",
    val companyName: String = "",
    val city: String = "",
    val state: String = "",
    val pan: String = "",
    val creditLimit: Double = 0.0,
    val openingBalance: Double = 0.0,
    val openingBalanceType: String = "to_receive", // to_receive (Debit), to_pay (Credit)
    val openingBalanceDate: Long? = null,
    val leadPriority: String = "WARM", // HOT, WARM, COLD, CONVERTED
    val expectedDealValue: Double = 0.0,
    val leadNotes: String = "",
    val nextFollowUpDate: Long? = null,
    val partyType: String = "customer", // customer / supplier
    val partyTag: String = "Active Party",
    val email: String = "",
    val pincode: String = "",
    val shippingName: String = "",
    val shippingPhone: String = "",
    val shippingAddress: String = "",
    val shippingCity: String = "",
    val shippingState: String = "",
    val shippingPincode: String = "",
    val creditPeriodDays: Int = 30,
    val overdueInterestRate: Double = 0.0,
    val serverContactId: Long? = null,
    val clientReferenceId: String = generateUuid(),
    val serverOutstanding: Double = 0.0
)

@Entity(
    tableName = "quotations",
    indices = [
        Index(value = ["companyId"]),
        Index(value = ["customerPhone"]),
        Index(value = ["syncStatus"]),
        Index(value = ["serverQuotationId"]),
        Index(value = ["docType"])
    ]
)
data class QuotationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val companyId: Long,
    val quotationNumber: String,
    val docType: String = "quotation", // quotation | proforma
    val proformaNumber: String? = null,
    val customerName: String,
    val customerPhone: String,
    val itemsSummary: String,
    val itemsJson: String = "",
    val subtotal: Double,
    val taxAmount: Double,
    val grandTotal: Double,
    val validUntil: Long = currentEpochMillis() + 15L * 24 * 60 * 60 * 1000,
    val status: String = "PENDING", // PENDING, SENT, ACCEPTED, DECLINED, CONVERTED, EXPIRED
    val acceptedAt: Long? = null,
    val declinedAt: Long? = null,
    val declinedReason: String? = null,
    val syncStatus: String = "PENDING_SYNC", // PENDING_SYNC, SYNCED
    val serverQuotationId: Long? = null,
    val clientReferenceId: String = generateUuid(),
    val discountType: String = "none",
    val discountMode: String = "percent",
    val discountValue: Double = 0.0,
    val discountAmount: Double = 0.0,
    val isDiscountBeforeTax: Boolean = true,
    val quotationDate: String? = null,
    val billingAddress: String? = null,
    val billingCity: String? = null,
    val billingState: String? = null,
    val billingPincode: String? = null,
    val shippingAddress: String? = null,
    val shippingCity: String? = null,
    val shippingState: String? = null,
    val shippingPincode: String? = null,
    val createdAt: Long = currentEpochMillis()
)


@Entity(
    tableName = "suppliers",
    indices = [
        Index(value = ["companyId"]),
        Index(value = ["phone"])
    ]
)
data class SupplierEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val companyId: Long,
    val name: String,
    val phone: String,
    val gstin: String = "",
    val openingBalance: Double = 0.0,
    val balanceToPay: Double = 0.0
)

@Entity(
    tableName = "purchases",
    indices = [
        Index(value = ["companyId"]),
        Index(value = ["supplierId"]),
        Index(value = ["purchaseNumber"])
    ]
)
data class PurchaseEntity(
    @PrimaryKey(autoGenerate = true)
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
    val paymentStatus: String = "unpaid", // unpaid, paid, partially_paid
    val paymentMethod: String = "cash",
    val notes: String = "",
    val godownId: Long? = null,
    val supplierState: String = "",
    val supplierGstin: String = "",
    val treasuryAccountId: Long? = null,
    val syncStatus: String = "PENDING_SYNC",
    val serverPurchaseId: Long? = null,
    val clientReferenceId: String = generateUuid(),
    val purchaseDate: Long = currentEpochMillis(),
    val createdAt: Long = currentEpochMillis()
)

@Entity(
    tableName = "purchase_items",
    indices = [
        Index(value = ["purchaseId"])
    ]
)
data class PurchaseItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val purchaseId: Long,
    val productName: String,
    val quantity: Double,
    val unitPrice: Double,
    val gstRate: Double = 0.0,
    val totalAmount: Double = 0.0,
    val hsnCode: String? = null,
    val productId: Long? = null
)

@Entity(
    tableName = "stock_adjustments",
    indices = [
        Index(value = ["companyId", "productId"]),
        Index(value = ["companyId", "createdAt"])
    ]
)
data class StockAdjustmentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val companyId: Long,
    val productId: Long,
    val adjustmentType: String, // 'add', 'reduce', 'set'
    val quantity: Double,
    val previousStock: Double,
    val newStock: Double,
    val reason: String = "Manual Adjustment",
    val notes: String? = null,
    val godownId: Long? = null,
    val clientReferenceId: String = generateUuid(),
    val syncStatus: String = "PENDING_SYNC",
    val createdAt: Long = currentEpochMillis()
)

@Entity(
    tableName = "order_revisions",
    indices = [
        Index(value = ["companyId", "orderId"]),
        Index(value = ["orderId", "revisionNumber"], unique = true)
    ]
)
data class OrderRevisionEntity(
    @PrimaryKey(autoGenerate = true)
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

@Entity(
    tableName = "credit_notes",
    indices = [
        Index(value = ["companyId"]),
        Index(value = ["customerPhone"]),
        Index(value = ["creditNoteNumber"])
    ]
)
data class CreditNoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val companyId: Long,
    val creditNoteNumber: String,
    val customerName: String,
    val customerPhone: String,
    val orderId: Long? = null,
    val originalInvoiceNumber: String = "",
    val reason: String = "Sales Return", // Sales Return, Damaged / Defective Goods, etc.
    val itemsSummary: String = "",
    val itemsJson: String = "",
    val subtotal: Double = 0.0,
    val taxAmount: Double = 0.0,
    val totalAmount: Double = 0.0,
    val notes: String = "",
    val status: String = "ACTIVE", // ACTIVE, VOIDED
    val isApplied: Boolean = true,
    val godownId: Long? = null,
    val serverCreditNoteId: Long? = null,
    val clientReferenceId: String = generateUuid(),
    val syncStatus: String = "PENDING_SYNC",
    val discountType: String? = null,
    val discountMode: String? = null,
    val discountValue: Double = 0.0,
    val discountAmount: Double = 0.0,
    val isDiscountBeforeTax: Boolean = true,
    val createdAt: Long = currentEpochMillis()
)

@Entity(
    tableName = "outbox_sync_queue",
    indices = [
        Index(value = ["companyId", "status"]),
        Index(value = ["idempotencyKey"], unique = true),
        Index(value = ["createdAt"])
    ]
)
data class OutboxEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val companyId: Long,
    val idempotencyKey: String = generateUuid(),
    val entityType: String, // 'contact', 'invoice', 'payment', 'stock_adjustment'
    val actionType: String, // 'INSERT', 'UPDATE', 'DELETE'
    val payloadJson: String,
    val status: String = "PENDING", // 'PENDING', 'SYNCING', 'SYNCED', 'FAILED'
    val retryCount: Int = 0,
    val lastError: String? = null,
    val createdAt: Long = currentEpochMillis(),
    val syncedAt: Long? = null
)

@Entity(
    tableName = "batches",
    indices = [
        Index(value = ["companyId", "productId"]),
        Index(value = ["batchNumber"])
    ]
)
data class BatchEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val companyId: Long,
    val productId: Long,
    val batchNumber: String,
    val expiryDate: Long? = null,
    val manufacturingDate: Long? = null,
    val mrp: Double = 0.0,
    val purchasePrice: Double = 0.0,
    val openingQuantity: Double = 0.0,
    val currentQuantity: Double = 0.0,
    val createdAt: Long = currentEpochMillis()
)

@Entity(
    tableName = "delivery_challans",
    indices = [
        Index(value = ["companyId"]),
        Index(value = ["challanNumber"])
    ]
)
data class DeliveryChallanEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val companyId: Long,
    val challanNumber: String,
    val recipientName: String,
    val recipientPhone: String? = null,
    val shippingAddress: String? = null,
    val dispatchDate: Long = currentEpochMillis(),
    val transportMode: String = "road",
    val vehicleNumber: String? = null,
    val ewayBillNo: String? = null,
    val totalQuantity: Double = 0.0,
    val status: String = "out_for_delivery", // out_for_delivery, delivered, converted_to_invoice, cancelled
    val orderId: Long? = null,
    val itemsJson: String = "[]",
    val godownId: Long? = null,
    val syncStatus: String = "PENDING_SYNC",
    val createdAt: Long = currentEpochMillis()
)

@Entity(
    tableName = "purchase_orders",
    indices = [
        Index(value = ["companyId"]),
        Index(value = ["supplierId"]),
        Index(value = ["orderNumber"])
    ]
)
data class PurchaseOrderEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val companyId: Long,
    val supplierId: Long,
    val supplierName: String = "",
    val orderNumber: String,
    val orderDate: Long = currentEpochMillis(),
    val expectedDate: Long? = null,
    val subtotal: Double = 0.0,
    val taxAmount: Double = 0.0,
    val totalAmount: Double = 0.0,
    val status: String = "draft", // draft, pending, approved, converted, cancelled
    val notes: String? = null,
    val godownId: Long? = null,
    val clientReferenceId: String = generateUuid(),
    val syncStatus: String = "PENDING_SYNC",
    val serverOrderId: Long? = null,
    val createdAt: Long = currentEpochMillis()
)

@Entity(
    tableName = "purchase_order_items",
    indices = [
        Index(value = ["purchaseOrderId"])
    ]
)
data class PurchaseOrderItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val purchaseOrderId: Long,
    val productName: String,
    val quantity: Double,
    val unitPrice: Double,
    val gstRate: Double = 0.0,
    val taxAmount: Double = 0.0,
    val totalAmount: Double = 0.0,
    val receivedQuantity: Double = 0.0,
    val hsnCode: String? = null
)

@Entity(
    tableName = "debit_notes",
    indices = [
        Index(value = ["companyId"]),
        Index(value = ["supplierId"]),
        Index(value = ["purchaseId"]),
        Index(value = ["debitNoteNumber"])
    ]
)
data class DebitNoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val companyId: Long,
    val supplierId: Long,
    val supplierName: String = "",
    val purchaseId: Long? = null,
    val originalPurchaseNumber: String = "",
    val debitNoteNumber: String,
    val debitNoteDate: Long = currentEpochMillis(),
    val subtotal: Double = 0.0,
    val taxAmount: Double = 0.0,
    val totalAmount: Double = 0.0,
    val balanceRemaining: Double = 0.0,
    val reason: String = "Purchase Return",
    val status: String = "issued", // draft, issued, settled, cancelled
    val itemsSummary: String = "",
    val notes: String? = null,
    val godownId: Long? = null,
    val clientReferenceId: String = generateUuid(),
    val syncStatus: String = "PENDING_SYNC",
    val serverDebitNoteId: Long? = null,
    val createdAt: Long = currentEpochMillis()
)

@Entity(
    tableName = "debit_note_items",
    indices = [
        Index(value = ["debitNoteId"])
    ]
)
data class DebitNoteItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val debitNoteId: Long,
    val productName: String,
    val quantity: Double,
    val unitPrice: Double,
    val gstRate: Double = 0.0,
    val taxAmount: Double = 0.0,
    val totalAmount: Double = 0.0,
    val hsnCode: String? = null
)

@Entity(
    tableName = "treasury_accounts",
    indices = [
        Index(value = ["companyId"])
    ]
)
data class TreasuryAccountEntity(
    @PrimaryKey
    val id: Long,
    val companyId: Long,
    val accountName: String,
    val accountType: String = "bank",
    val accountNumber: String? = null,
    val bankIfsc: String? = null,
    val bankName: String? = null,
    val branchName: String? = null,
    val upiId: String? = null,
    val openingBalance: Double = 0.0,
    val currentBalance: Double = 0.0,
    val isDefault: Boolean = false,
    val updatedAt: Long = currentEpochMillis()
)

@Entity(
    tableName = "expenses",
    indices = [
        Index(value = ["companyId"])
    ]
)
data class ExpenseEntity(
    @PrimaryKey
    val id: Long,
    val companyId: Long,
    val categoryId: Long? = null,
    val categoryName: String? = null,
    val amount: Double = 0.0,
    val paymentMode: String = "cash",
    val treasuryAccountId: Long? = null,
    val vendorName: String? = null,
    val taxRate: Double = 0.0,
    val gstAmount: Double = 0.0,
    val hsnCode: String? = null,
    val notes: String? = null,
    val expenseDate: String? = null,
    val updatedAt: Long = currentEpochMillis()
)

@Entity(
    tableName = "godowns",
    indices = [
        Index(value = ["companyId"])
    ]
)
data class GodownEntity(
    @PrimaryKey
    val id: Long,
    val companyId: Long,
    val name: String,
    val code: String? = null,
    val address: String? = null,
    val city: String? = null,
    val pincode: String? = null,
    val managerName: String? = null,
    val phone: String? = null,
    val isDefault: Boolean = false,
    val isActive: Boolean = true,
    val distinctProducts: Int = 0,
    val totalStockQuantity: Double = 0.0,
    val costValuation: Double = 0.0,
    val retailValuation: Double = 0.0,
    val updatedAt: Long = currentEpochMillis()
)

@Entity(
    tableName = "godown_stocks",
    indices = [
        Index(value = ["companyId"]),
        Index(value = ["companyId", "godownId", "productId"])
    ]
)
data class GodownStockEntity(
    @PrimaryKey
    val id: Long,
    val companyId: Long,
    val godownId: Long,
    val productId: Long,
    val batchId: Long? = null,
    val productName: String = "",
    val sku: String? = null,
    val unit: String = "PCS",
    val batchNumber: String? = null,
    val expiryDate: String? = null,
    val quantity: Double = 0.0,
    val purchasePrice: Double = 0.0,
    val defaultPrice: Double = 0.0,
    val costValuation: Double = 0.0,
    val updatedAt: Long = currentEpochMillis()
)

@Entity(
    tableName = "stock_transfers",
    indices = [
        Index(value = ["companyId"])
    ]
)
data class StockTransferEntity(
    @PrimaryKey
    val id: Long,
    val companyId: Long,
    val transferNumber: String = "",
    val transferDate: String? = null,
    val sourceGodownId: Long = 0L,
    val destinationGodownId: Long = 0L,
    val sourceGodownName: String = "",
    val destinationGodownName: String = "",
    val status: String = "completed",
    val vehicleNumber: String? = null,
    val notes: String? = null,
    val itemCount: Int = 0,
    val totalQuantity: Double = 0.0,
    val updatedAt: Long = currentEpochMillis()
)


