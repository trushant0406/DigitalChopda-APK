package com.digitalchopda.app.core.network

import com.google.gson.annotations.SerializedName

// --- Authentication DTOs ---
data class ApiLoginRequest(
    val username: String,
    val password: String?
)

data class ApiUserDto(
    val id: Long,
    val username: String,
    val name: String?,
    val role: String?
)

data class ApiBusinessSettingsDto(
    @SerializedName("auto_round_off") val autoRoundOff: Boolean? = true,
    @SerializedName("invoice_template") val invoiceTemplate: String? = "spreadsheet",
    @SerializedName("quotation_template") val quotationTemplate: String? = null,
    @SerializedName("credit_note_template") val creditNoteTemplate: String? = null,
    @SerializedName("show_hsn_on_invoice") val showHsnOnInvoice: Boolean? = true,
    @SerializedName("show_desc_on_invoice") val showDescOnInvoice: Boolean? = true,
    @SerializedName("show_discount_on_invoice") val showDiscountOnInvoice: Boolean? = true,
    @SerializedName("show_previous_balance") val showPreviousBalance: Boolean? = false,
    @SerializedName("show_mobile_on_invoice") val showMobileOnInvoice: Boolean? = true,
    @SerializedName("show_upi_qr_on_invoice") val showUpiQrOnInvoice: Boolean? = true,
    @SerializedName("default_due_days") val defaultDueDays: Int? = 15,
    @SerializedName("negative_stock_policy") val negativeStockPolicy: String? = "warn",
    @SerializedName("receipt_prefix") val receiptPrefix: String? = "",
    @SerializedName("receipt_next_number") val receiptNextNumber: Long? = null,
    @SerializedName("invoice_notes") val invoiceNotes: String? = null,
    @SerializedName("printer_paper") val printerPaper: String? = "58mm",
    @SerializedName("thermal_layout") val thermalLayout: String? = "compact"
)

data class ApiBusinessDto(
    val id: Long,
    val name: String,
    @SerializedName("trade_name") val tradeName: String?,
    @SerializedName("invoice_prefix") val invoicePrefix: String?,
    @SerializedName("invoice_next_number") val invoiceNextNumber: Long? = null,
    @SerializedName("invoice_padding") val invoicePadding: Int? = null,
    val gstin: String? = null,
    val pan: String? = null,
    val mobile: String? = null,
    val phone: String? = null,
    val email: String? = null,
    val address: String? = null,
    val state: String? = null,
    val status: String?,
    @SerializedName("user_role") val userRole: String?,
    @SerializedName("bank_name") val bankName: String? = null,
    @SerializedName("bank_account_no") val bankAccountNo: String? = null,
    @SerializedName("bank_ifsc") val bankIfsc: String? = null,
    @SerializedName("bank_branch") val bankBranch: String? = null,
    @SerializedName("whatsapp_bot_enabled") val whatsappBotEnabled: Boolean = false,
    @SerializedName(value = "plan", alternate = ["plan_tier"]) val plan: String? = "STARTER",
    @SerializedName("subscription_status") val subscriptionStatus: String? = null,
    @SerializedName("subscription_expires_at") val subscriptionExpiresAt: String? = null,
    @SerializedName("is_expired") val isExpired: Boolean? = null,
    val vpa: String? = null,
    @SerializedName("terms_and_conditions") val termsAndConditions: String? = null,
    @SerializedName("signature_image") val signatureImage: String? = null,
    @SerializedName("logo_image") val logoImage: String? = null,
    @SerializedName("default_credit_period_days") val defaultCreditPeriodDays: Int? = null,
    val settings: ApiBusinessSettingsDto? = null
)

data class ApiCreateBusinessRequest(
    val name: String,
    @SerializedName("trade_name") val tradeName: String? = null,
    val gstin: String? = null,
    val phone: String? = null,
    val address: String? = null,
    @SerializedName("invoice_prefix") val invoicePrefix: String? = "INV-"
)

data class ApiUpdateBusinessRequest(
    val name: String? = null,
    @SerializedName("trade_name") val tradeName: String? = null,
    val gstin: String? = null,
    val mobile: String? = null,
    val address: String? = null,
    @SerializedName("bank_name") val bankName: String? = null,
    @SerializedName("bank_account_no") val bankAccountNo: String? = null,
    @SerializedName("bank_ifsc") val bankIfsc: String? = null,
    @SerializedName("bank_branch") val bankBranch: String? = null,
    @SerializedName("whatsapp_bot_enabled") val whatsappBotEnabled: Boolean? = null,
    val vpa: String? = null,
    @SerializedName("invoice_prefix") val invoicePrefix: String? = null,
    @SerializedName("auto_round_off") val autoRoundOff: Boolean? = null,
    val settings: ApiBusinessSettingsDto? = null
)

data class ApiLoginResponse(
    val token: String?,
    @SerializedName(value = "refreshToken", alternate = ["refresh_token"]) val refreshToken: String? = null,
    val user: ApiUserDto?,
    val businesses: List<ApiBusinessDto>?,
    val activeBusiness: ApiBusinessDto?,
    val error: String?
)

data class ApiSendOtpRequest(
    val phone: String
)

data class ApiSendOtpResponse(
    val success: Boolean?,
    val message: String?,
    @SerializedName("dev_otp") val devOtp: String? = null
)

data class ApiVerifyOtpRequest(
    val phone: String,
    val otp: String
)

data class ApiSendEmailOtpRequest(
    val email: String,
    val purpose: String = "register",
    val phone: String? = null
)

data class ApiSendEmailOtpResponse(
    val success: Boolean = true,
    val message: String? = null,
    val error: String? = null,
    @SerializedName("remainingSeconds") val remainingSeconds: Int? = null,
    @SerializedName("debugOtp") val debugOtp: String? = null
)

data class ApiVerifyEmailOtpRequest(
    val email: String,
    val otp: String
)

data class ApiRegisterRequest(
    val name: String,
    @SerializedName("businessName") val businessName: String,
    val email: String,
    val phone: String,
    val otp: String,
    val password: String,
    val gstin: String? = null,
    val state: String? = null,
    val address: String? = null
)

data class ApiResetPasswordRequest(
    val email: String,
    val otp: String,
    val newPassword: String
)

// --- Product / Catalog DTOs ---
data class ApiProductDto(
    val id: Long,
    val name: String,
    @SerializedName("default_price") val defaultPrice: Double,
    @SerializedName("hsn_code") val hsnCode: String?,
    @SerializedName("gst_rate") val gstRate: Double?,
    @SerializedName("business_id") val businessId: Long?,
    val barcode: String? = null,
    val sku: String? = null,
    val version: Int = 1,
    @SerializedName(value = "is_tax_included", alternate = ["is_tax_inclusive", "isTaxIncluded", "isTaxInclusive"]) val isTaxInclusive: Boolean = false,
    @SerializedName(value = "stock_quantity", alternate = ["stockQuantity"]) val stockQuantity: Double = 0.0,
    @SerializedName(value = "min_stock_alert", alternate = ["minStockAlert"]) val minStockAlert: Double? = 5.0,
    @SerializedName(value = "purchase_price", alternate = ["purchasePrice"]) val purchasePrice: Double? = 0.0,
    @SerializedName(value = "primary_image_url", alternate = ["primaryImageUrl"]) val primaryImageUrl: String? = null,
    @SerializedName(value = "wholesale_price", alternate = ["wholesalePrice"]) val wholesalePrice: Double? = null,
    @SerializedName(value = "wholesale_quantity", alternate = ["wholesaleQuantity"]) val wholesaleQuantity: Double? = 0.0,
    @SerializedName(value = "batch_number", alternate = ["batchNumber"]) val batchNumber: String? = null,
    @SerializedName(value = "expiry_date", alternate = ["expiryDate"]) val expiryDate: String? = null,
    @SerializedName(value = "show_in_online_store", alternate = ["showInOnlineStore"]) val showInOnlineStore: Boolean? = true,
    @SerializedName(value = "online_price", alternate = ["onlinePrice"]) val onlinePrice: Double? = null,
    @SerializedName("unit") val unit: String? = null,
    @SerializedName(value = "category_id", alternate = ["categoryId"]) val categoryId: Long? = null,
    @SerializedName(value = "category_name", alternate = ["categoryName"]) val categoryName: String? = null
)

data class ApiCreateProductRequest(
    val name: String,
    @SerializedName("default_price") val defaultPrice: Double,
    @SerializedName("hsn_code") val hsnCode: String? = null,
    @SerializedName("gst_rate") val gstRate: Double = 18.0,
    val barcode: String? = null,
    val sku: String? = null,
    @SerializedName(value = "is_tax_included", alternate = ["is_tax_inclusive", "isTaxIncluded", "isTaxInclusive"]) val isTaxInclusive: Boolean = false,
    @SerializedName("stock_quantity") val stockQuantity: Double = 0.0,
    @SerializedName("min_stock_alert") val minStockAlert: Double = 5.0,
    @SerializedName("purchase_price") val purchasePrice: Double = 0.0,
    @SerializedName("primary_image_url") val primaryImageUrl: String? = null,
    @SerializedName("wholesale_price") val wholesalePrice: Double? = null,
    @SerializedName("wholesale_quantity") val wholesaleQuantity: Double? = null,
    @SerializedName("batch_number") val batchNumber: String? = null,
    @SerializedName("expiry_date") val expiryDate: String? = null,
    @SerializedName("show_in_online_store") val showInOnlineStore: Boolean = true,
    @SerializedName(value = "online_price", alternate = ["onlinePrice"]) val onlinePrice: Double? = null,
    @SerializedName("unit") val unit: String = "PCS",
    @SerializedName("category_id") val categoryId: Long? = null
)

// --- Sequence Lease DTOs (Offline Billing Engine) ---
data class ApiLeaseRequest(
    @SerializedName("device_id") val deviceId: String,
    @SerializedName("requested_block_size") val requestedBlockSize: Int = 200
)

data class ApiLeaseResponse(
    val ok: Boolean? = true,
    val success: Boolean? = true,
    val prefix: String? = "DC",
    @SerializedName("financial_year") val financialYear: String? = "26-27",
    @SerializedName("range_start") val rangeStart: Long? = 1001L,
    @SerializedName("range_end") val rangeEnd: Long? = 1200L,
    @SerializedName("lease_id") val leaseId: Long? = null
)

// --- Inventory Rebase & Delta Sync DTOs ---
data class ApiStockSyncDeltaRequest(
    @SerializedName("item_id") val itemId: Long,
    @SerializedName("delta_quantity") val deltaQuantity: Int,
    @SerializedName("base_version") val baseVersion: Int
)

data class ApiStockRebaseResponse(
    val ok: Boolean? = true,
    val success: Boolean? = true,
    @SerializedName("item_id") val itemId: Long? = null,
    @SerializedName("updated_quantity") val updatedQuantity: Int? = null,
    @SerializedName("updated_version") val updatedVersion: Int? = null,
    @SerializedName("rebased_cleanly") val rebasedCleanly: Boolean? = true
)

// --- Party / Customer / Contact DTOs ---
data class ApiContactDto(
    val id: Long,
    val name: String?,
    val phone: String? = null,
    val city: String? = null,
    val gstin: String? = null,
    val pan: String? = null,
    val state: String? = null,
    @SerializedName("billing_address") val billingAddress: String? = null,
    @SerializedName("shipping_address") val shippingAddress: String? = null,
    val balance: Double? = null,
    val outstanding: Double? = null,
    @SerializedName("party_type") val partyType: String? = "customer",
    @SerializedName("party_tag") val partyTag: String? = "Active Party",
    @SerializedName("credit_limit") val creditLimit: Double? = 0.0,
    @SerializedName("opening_balance") val openingBalance: Double? = 0.0,
    @SerializedName("opening_balance_type") val openingBalanceType: String? = "to_receive",
    @SerializedName("opening_balance_date") val openingBalanceDate: String? = null,
    val email: String? = null,
    @SerializedName("total_sales") val totalSales: Double? = null,
    @SerializedName("total_collected") val totalCollected: Double? = null
)

data class ApiCreateContactRequest(
    val name: String,
    val phone: String,
    @SerializedName("party_type") val partyType: String = "customer",
    @SerializedName("party_tag") val partyTag: String = "Active Party",
    @SerializedName("opening_balance") val openingBalance: Double = 0.0,
    @SerializedName("opening_balance_type") val openingBalanceType: String = "to_receive",
    @SerializedName("opening_balance_date") val openingBalanceDate: String? = null,
    @SerializedName("credit_limit") val creditLimit: Double = 0.0,
    val gstin: String? = null,
    val pan: String? = null,
    @SerializedName("billing_address") val billingAddress: String? = null,
    val city: String? = null,
    val state: String? = null,
    val email: String? = null,
    @SerializedName("client_reference_id") val clientReferenceId: String? = null
)

// --- Order / Invoicing DTOs ---
data class ApiOrderItemDto(
    val id: Long? = null,
    @SerializedName("order_id") val orderId: Long? = null,
    @SerializedName("product_name") val productName: String,
    val quantity: Double,
    @SerializedName("unit_price") val unitPrice: Double,
    @SerializedName("gst_rate") val gstRate: Double? = 0.0,
    @SerializedName("hsn_code") val hsnCode: String? = null,
    val unit: String? = "PCS",
    @SerializedName("discount_amount") val discountAmount: Double? = 0.0,
    @SerializedName("discount_percent") val discountPercent: Double? = 0.0
)

data class ApiOrderItemRequest(
    @SerializedName("product_name") val productName: String,
    val quantity: Double,
    @SerializedName("unit_price") val unitPrice: Double,
    @SerializedName("gst_rate") val gstRate: Double,
    val rate: Double = unitPrice,
    val unit: String = "PCS",
    val barcode: String? = null,
    val sku: String? = null,
    @SerializedName("is_tax_inclusive") val isTaxInclusive: Boolean = false,
    @SerializedName("discount_percent") val discountPercent: Double = 0.0,
    @SerializedName("discount_amount") val discountAmount: Double = 0.0
)

// --- Quotation DTOs ---
data class ApiQuotationItemRequest(
    @SerializedName("product_name") val productName: String,
    val quantity: Double,
    val rate: Double,
    @SerializedName("gst_rate") val gstRate: Double = 18.0,
    val unit: String = "PCS",
    @SerializedName("hsn_code") val hsnCode: String? = null
)

data class ApiQuotationRequest(
    @SerializedName("contact_id") val contactId: Long? = null,
    val phone: String,
    val name: String,
    val city: String? = null,
    val gstin: String? = null,
    val pan: String? = null,
    @SerializedName("billing_address") val billingAddress: String? = null,
    @SerializedName("shipping_address") val shippingAddress: String? = null,
    val state: String? = null,
    val items: List<ApiQuotationItemRequest>,
    @SerializedName("terms_and_conditions") val termsAndConditions: String? = null,
    @SerializedName("doc_type") val docType: String = "quotation",
    @SerializedName("proforma_number") val proformaNumber: String? = null
)

data class ApiQuotationDto(
    val id: Long,
    @SerializedName("business_id") val businessId: Long? = null,
    @SerializedName("quotation_number") val quotationNumber: String? = null,
    @SerializedName("doc_type") val docType: String? = "quotation",
    @SerializedName("proforma_number") val proformaNumber: String? = null,
    @SerializedName("bill_to_name") val billToName: String? = null,
    @SerializedName("bill_to_phone") val billToPhone: String? = null,
    @SerializedName("bill_to_mobile") val billToMobile: String? = null,
    @SerializedName("subtotal") val subtotal: Double? = null,
    @SerializedName("tax_amount") val taxAmount: Double? = null,
    @SerializedName("total_amount") val totalAmount: Double? = null,
    val status: String? = null,
    @SerializedName("accepted_at") val acceptedAt: String? = null,
    @SerializedName("declined_at") val declinedAt: String? = null,
    @SerializedName("declined_reason") val declinedReason: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("items") val items: List<ApiQuotationItemRequest>? = emptyList()
)

data class ApiCreateOrderRequest(
    val phone: String,
    val name: String,
    val city: String? = null,
    val items: List<ApiOrderItemRequest>,
    @SerializedName("payment_status") val paymentStatus: String, // "paid" or "pending"
    @SerializedName("payment_method") val paymentMethod: String? = null, // "cash", "upi", "bank"
    @SerializedName("paid_amount") val paidAmount: Double? = null,
    @SerializedName("create_invoice") val createInvoice: Boolean = true,
    @SerializedName("invoice_number") val invoiceNumber: String? = null,
    val notes: String? = null,
    val gstin: String? = null,
    val state: String? = null,
    @SerializedName("place_of_supply") val placeOfSupply: String? = null,
    @SerializedName("tax_mode") val taxMode: String? = null, // "split" or "igst"
    @SerializedName("round_off") val roundOff: Double? = null,
    @SerializedName("billing_address") val billingAddress: String? = null,
    @SerializedName("client_uuid") val clientUuid: String? = null,
    @SerializedName("idempotency_key") val idempotencyKey: String? = null,
    @SerializedName("discount_percent") val discountPercent: Double? = 0.0,
    @SerializedName("discount_amount") val discountAmount: Double? = 0.0,
    @SerializedName("delivery_address") val deliveryAddress: String? = null,
    @SerializedName("invoice_template") val invoiceTemplate: String? = "spreadsheet",
    @SerializedName("contact_id") val contactId: Long? = null,
    @SerializedName("apply_available_credits") val applyAvailableCredits: Boolean = false,
    @SerializedName("client_reference_id") val clientReferenceId: String? = null
)

data class ApiOrderDto(
    val id: Long,
    @SerializedName("order_number") val orderNumber: String?,
    @SerializedName("invoice_number") val invoiceNumber: String?,
    @SerializedName("grand_total") val grandTotal: Double?,
    @SerializedName("total_amount") val totalAmount: Double? = null,
    @SerializedName("tax_amount") val taxAmount: Double? = null,
    @SerializedName("tax_mode") val taxMode: String? = null,
    @SerializedName("round_off") val roundOff: Double? = null,
    @SerializedName("payment_status") val paymentStatus: String?,
    @SerializedName("payment_method") val paymentMethod: String? = null,
    @SerializedName("customer_name") val customerName: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("customer_phone") val customerPhone: String? = null,
    @SerializedName("phone") val phone: String? = null,
    @SerializedName("items_summary") val itemsSummary: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("invoice_date") val invoiceDate: String? = null,
    @SerializedName("business_id") val businessId: Long? = null,
    @SerializedName("received_amount") val receivedAmount: Double? = null,
    @SerializedName("credited_amount") val creditedAmount: Double? = null,
    @SerializedName("balance_due") val balanceDue: Double? = null,
    @SerializedName("fulfillment_status") val fulfillmentStatus: String? = "not_ready",
    @SerializedName("delivery_address") val deliveryAddress: String? = null,
    @SerializedName("invoice_template") val invoiceTemplate: String? = "spreadsheet",
    @SerializedName("items") val items: List<ApiOrderItemDto>? = emptyList()
)

data class ApiConvertQuotationResponse(
    val success: Boolean = false,
    val message: String? = null,
    val order: ApiOrderDto? = null,
    val quotation: ApiQuotationDto? = null
)

data class ApiNextNumberResponse(
    val prefix: String?,
    val nextNumber: Long,
    val padding: Int,
    val suggestedNumber: String
)

data class ApiCreditSummaryResponse(
    @SerializedName("total_outstanding") val totalOutstanding: Double?,
    @SerializedName("total_customers") val totalCustomers: Int?
)

// --- Payment-In / Credit Ledger DTOs ---
data class ApiPaymentAllocationItemDto(
    @SerializedName("order_id") val orderId: Long,
    val amount: Double,
    @SerializedName("discount_amount") val discountAmount: Double? = 0.0,
    @SerializedName("tds_amount") val tdsAmount: Double? = 0.0,
    val notes: String? = null
)

data class ApiPaymentInRequest(
    @SerializedName("contact_id") val contactId: Long? = null,
    val phone: String? = null,
    val name: String? = null,
    val amount: Double,
    @SerializedName("payment_mode") val paymentMode: String = "cash", // "cash", "upi", "bank"
    @SerializedName("order_id") val orderId: Long? = null,
    val notes: String? = null,
    @SerializedName("paid_at") val paidAt: String? = null,
    @SerializedName("reference_no") val referenceNo: String? = null,
    @SerializedName("discount_amount") val discountAmount: Double? = null,
    @SerializedName("tds_amount") val tdsAmount: Double? = null,
    @SerializedName("client_reference_id") val clientReferenceId: String? = null,
    @SerializedName("allocations") val allocations: List<ApiPaymentAllocationItemDto>? = null
)

// --- Order Impact / Deletion Interlock DTOs ---
data class ApiOrderImpactPaymentDto(
    @SerializedName("allocation_id") val allocationId: Long? = null,
    @SerializedName("payment_id") val paymentId: Long,
    @SerializedName("receipt_number") val receiptNumber: String? = null,
    @SerializedName("allocated_amount") val allocatedAmount: Double = 0.0,
    @SerializedName("discount_amount") val discountAmount: Double = 0.0,
    @SerializedName("tds_amount") val tdsAmount: Double = 0.0,
    @SerializedName("total_settled_amount") val totalSettledAmount: Double = 0.0,
    @SerializedName("total_payment_amount") val totalPaymentAmount: Double = 0.0,
    @SerializedName("unallocated_amount") val unallocatedAmount: Double = 0.0,
    @SerializedName("payment_mode") val paymentMode: String? = null,
    @SerializedName("paid_at") val paidAt: String? = null,
    @SerializedName("reference_no") val referenceNo: String? = null,
    val notes: String? = null
)

data class ApiOrderImpactCreditNoteDto(
    val id: Long,
    @SerializedName("credit_note_number") val creditNoteNumber: String? = null,
    val amount: Double = 0.0,
    @SerializedName("total_amount") val totalAmount: Double = 0.0,
    @SerializedName("credit_note_date") val creditNoteDate: String? = null,
    val reason: String? = null,
    val notes: String? = null
)

data class ApiOrderImpactResponse(
    @SerializedName("order_id") val orderId: Long? = null,
    @SerializedName("invoice_number") val invoiceNumber: String? = null,
    @SerializedName("can_delete") val canDelete: Boolean = true,
    @SerializedName("has_credit_notes") val hasCreditNotes: Boolean = false,
    @SerializedName("has_payments") val hasPayments: Boolean = false,
    val payments: List<ApiOrderImpactPaymentDto> = emptyList(),
    @SerializedName("credit_notes") val creditNotes: List<ApiOrderImpactCreditNoteDto> = emptyList()
)

// --- Payment Detail & Two-Tier Delete Impact DTOs ---
data class ApiPaymentAllocationDetailDto(
    @SerializedName("allocation_id") val allocationId: Long? = null,
    @SerializedName("order_id") val orderId: Long,
    @SerializedName("invoice_number") val invoiceNumber: String? = null,
    @SerializedName("invoice_date") val invoiceDate: String? = null,
    @SerializedName("invoice_payment_status") val invoicePaymentStatus: String? = null,
    @SerializedName("grand_total") val grandTotal: Double = 0.0,
    @SerializedName("allocated_amount") val allocatedAmount: Double = 0.0,
    @SerializedName("discount_amount") val discountAmount: Double = 0.0,
    @SerializedName("tds_amount") val tdsAmount: Double = 0.0,
    @SerializedName("total_settled_amount") val totalSettledAmount: Double = 0.0,
    @SerializedName("allocated_at") val allocatedAt: String? = null
)

data class ApiPaymentDetailResponse(
    val payment: ApiPaymentDto,
    val allocations: List<ApiPaymentAllocationDetailDto> = emptyList(),
    val closingBalance: Double? = null
)

data class ApiPaymentImpactPaymentDto(
    val id: Long,
    @SerializedName("receipt_number") val receiptNumber: String? = null,
    val amount: Double = 0.0,
    @SerializedName("unallocated_amount") val unallocatedAmount: Double = 0.0,
    @SerializedName("payment_mode") val paymentMode: String? = null,
    @SerializedName("reference_no") val referenceNo: String? = null,
    @SerializedName("paid_at") val paidAt: String? = null,
    val notes: String? = null,
    val direction: String? = null,
    @SerializedName("payment_type") val paymentType: String? = null
)

data class ApiPaymentImpactPartyDto(
    val id: Long? = null,
    val name: String? = null,
    val phone: String? = null,
    @SerializedName("party_type") val partyType: String? = null,
    @SerializedName("current_balance") val currentBalance: Double = 0.0,
    @SerializedName("projected_balance") val projectedBalance: Double = 0.0,
    @SerializedName("balance_change") val balanceChange: Double = 0.0
)

data class ApiPaymentImpactInvoiceDto(
    @SerializedName("order_id") val orderId: Long,
    @SerializedName("invoice_number") val invoiceNumber: String? = null,
    @SerializedName("invoice_date") val invoiceDate: String? = null,
    @SerializedName("grand_total") val grandTotal: Double = 0.0,
    @SerializedName("allocated_amount") val allocatedAmount: Double = 0.0,
    @SerializedName("discount_amount") val discountAmount: Double = 0.0,
    @SerializedName("tds_amount") val tdsAmount: Double = 0.0,
    @SerializedName("total_settled_amount") val totalSettledAmount: Double = 0.0,
    @SerializedName("current_balance_due") val currentBalanceDue: Double = 0.0,
    @SerializedName("projected_balance_due") val projectedBalanceDue: Double = 0.0,
    @SerializedName("current_payment_status") val currentPaymentStatus: String? = null,
    @SerializedName("projected_payment_status") val projectedPaymentStatus: String? = null
)

data class ApiPaymentImpactResponse(
    val success: Boolean = true,
    val payment: ApiPaymentImpactPaymentDto? = null,
    val party: ApiPaymentImpactPartyDto? = null,
    @SerializedName("summary_type") val summaryType: String? = null,
    @SerializedName("affected_invoices") val affectedInvoices: List<ApiPaymentImpactInvoiceDto> = emptyList(),
    @SerializedName("total_settled_amount") val totalSettledAmount: Double = 0.0,
    @SerializedName("unallocated_advance") val unallocatedAdvance: Double = 0.0
)

data class ApiPaymentInResponse(
    val id: Long?,
    val amount: Double?,
    @SerializedName("receipt_number") val receiptNumber: String?,
    @SerializedName("contact_id") val contactId: Long?,
    @SerializedName("order_id") val orderId: Long?,
    @SerializedName("payment_mode") val paymentMode: String?,
    @SerializedName("paid_at") val paidAt: String?,
    val notes: String?
)

data class ApiPaymentDto(
    val id: Long,
    @SerializedName("business_id") val businessId: Long? = null,
    @SerializedName("contact_id") val contactId: Long? = null,
    @SerializedName("customer_name") val customerName: String? = null,
    @SerializedName("customer_phone") val customerPhone: String? = null,
    @SerializedName("order_id") val orderId: Long? = null,
    @SerializedName("purchase_id") val purchaseId: Long? = null,
    @SerializedName("unallocated_amount") val unallocatedAmount: Double? = null,
    @SerializedName("invoice_number") val invoiceNumber: String? = null,
    val amount: Double = 0.0,
    val direction: String = "in",
    @SerializedName("payment_mode") val paymentMode: String? = "cash",
    @SerializedName("receipt_number") val receiptNumber: String? = null,
    val notes: String? = null,
    @SerializedName("paid_at") val paidAt: String? = null,
    @SerializedName("client_reference_id") val clientReferenceId: String? = null,
    @SerializedName("is_settlement") val isSettlement: Boolean? = false,
    @SerializedName("is_void") val isVoid: Boolean? = false
)

data class ApiLedgerEntryDto(
    val id: String?,
    val type: String?, // "order", "payment", "credit_note", "opening_balance"
    val date: String?,
    val reference: String?,
    @SerializedName("sr_no") val srNo: String? = null,
    val description: String?,
    @SerializedName("particulars") val particulars: String? = null,
    @SerializedName("voucher") val voucher: String? = null,
    @SerializedName("payment_mode") val paymentMode: String? = null,
    val debit: Double?, // You Gave
    val credit: Double?, // You Got
    val balance: Double?,
    @SerializedName("running_balance") val runningBalance: Double? = null,
    val status: String? = null
)

data class ApiCustomerLedgerResponse(
    val customer: ApiContactDto?,
    val entries: List<ApiLedgerEntryDto>?,
    @SerializedName("total_debit") val totalDebit: Double?,
    @SerializedName("total_credit") val totalCredit: Double?,
    @SerializedName("net_balance") val netBalance: Double?
)

// --- WhatsApp Dispatch Response ---
data class ApiSendWhatsAppResponse(
    val ok: Boolean?,
    val message: String?,
    val status: String?,
    val error: String?
)

// --- Credit Note / Sales Return DTOs ---
data class ApiCreditNoteItemDto(
    val id: Long? = null,
    @SerializedName("product_name") val productName: String,
    val quantity: Double,
    @SerializedName("unit_price") val unitPrice: Double,
    @SerializedName("gst_rate") val gstRate: Double? = 0.0,
    @SerializedName("hsn_code") val hsnCode: String? = null
)

data class ApiReturnableItemsResponse(
    @SerializedName("is_fully_returned") val isFullyReturned: Boolean = false,
    @SerializedName("total_billed_qty") val totalBilledQty: Double = 0.0,
    @SerializedName("total_returned_qty") val totalReturnedQty: Double = 0.0,
    val items: List<ApiCreditNoteItemDto> = emptyList()
)

data class ApiCreditNoteDto(
    val id: Long,
    @SerializedName("business_id") val businessId: Long? = null,
    @SerializedName("credit_note_number") val creditNoteNumber: String,
    @SerializedName("order_id") val orderId: Long? = null,
    @SerializedName("contact_id") val contactId: Long? = null,
    @SerializedName("contact_name") val contactName: String? = null,
    @SerializedName("contact_phone") val contactPhone: String? = null,
    @SerializedName("credit_note_date") val creditNoteDate: String? = null,
    @SerializedName("original_invoice_no") val originalInvoiceNo: String? = null,
    val reason: String? = null,
    val notes: String? = null,
    val subtotal: Double? = 0.0,
    @SerializedName("tax_amount") val taxAmount: Double? = 0.0,
    @SerializedName("total_amount") val totalAmount: Double? = 0.0,
    @SerializedName("items_summary") val itemsSummary: String? = null,
    @SerializedName("is_applied") val isApplied: Boolean? = true,
    @SerializedName("status") val status: String? = null,
    @SerializedName("applied_amount") val appliedAmount: Double? = null,
    @SerializedName("refunded_amount") val refundedAmount: Double? = null,
    @SerializedName("remaining_credit") val remainingCredit: Double? = null,
    @SerializedName("created_at") val createdAt: String? = null
)

data class ApiCreateCreditNoteRequest(
    @SerializedName("contact_id") val contactId: Long,
    @SerializedName("order_id") val orderId: Long? = null,
    @SerializedName("credit_note_number") val creditNoteNumber: String? = null,
    @SerializedName("credit_note_date") val creditNoteDate: String? = null,
    val reason: String = "Sales Return",
    val notes: String? = null,
    val items: List<ApiCreditNoteItemDto>,
    @SerializedName("client_reference_id") val clientReferenceId: String? = null
)

// --- Direct Khata Transaction DTOs ---
data class ApiCreateKhataTransactionRequest(
    @SerializedName("contact_id") val contactId: Long,
    @SerializedName("entry_type") val entryType: String, // "debit" or "credit"
    val amount: Double,
    @SerializedName("transaction_date") val transactionDate: String? = null,
    val particulars: String? = null,
    @SerializedName("payment_mode") val paymentMode: String? = "cash",
    @SerializedName("reference_no") val referenceNo: String? = null,
    val notes: String? = null,
    @SerializedName("client_reference_id") val clientReferenceId: String? = null
)

data class ApiKhataTransactionDto(
    val id: Long,
    @SerializedName("business_id") val businessId: Long?,
    @SerializedName("contact_id") val contactId: Long,
    @SerializedName("entry_type") val entryType: String,
    val amount: Double,
    @SerializedName("transaction_date") val transactionDate: String?,
    val particulars: String?,
    @SerializedName("payment_mode") val paymentMode: String?,
    @SerializedName("reference_no") val referenceNo: String?,
    val notes: String?,
    @SerializedName("client_reference_id") val clientReferenceId: String?
)

// --- Dashboard & Product Diagnostic DTOs ---
data class ApiDashboardSummaryResponse(
    @SerializedName("totalParties") val totalParties: Int = 0,
    @SerializedName("customersCount") val customersCount: Int = 0,
    @SerializedName("suppliersCount") val suppliersCount: Int = 0,
    @SerializedName("totalReceivable") val totalReceivable: Double = 0.0,
    @SerializedName("totalPayable") val totalPayable: Double = 0.0,
    @SerializedName("receivablePartiesCount") val receivablePartiesCount: Int? = 0,
    @SerializedName("payablePartiesCount") val payablePartiesCount: Int? = 0,
    @SerializedName("netOutstanding") val netOutstanding: Double = 0.0,
    @SerializedName("dueToday") val dueToday: Int = 0,
    @SerializedName("overdue") val overdue: Int = 0
)

data class ApiDashboardAnalyticsResponse(
    @SerializedName("period") val period: String? = "30d",
    @SerializedName("series") val series: List<ApiAnalyticsSeriesPoint>? = emptyList(),
    @SerializedName("totals") val totals: ApiAnalyticsTotals? = null,
    @SerializedName("topCustomer") val topCustomer: ApiTopCustomerDto? = null,
    @SerializedName("topCustomers") val topCustomers: List<ApiTopCustomerDto>? = emptyList(),
    @SerializedName("topDebtor") val topDebtor: ApiTopDebtorDto? = null,
    @SerializedName("topDebtors") val topDebtors: List<ApiTopDebtorDto>? = emptyList(),
    @SerializedName("topProduct") val topProduct: ApiTopProductDto? = null,
    @SerializedName("topProducts") val topProducts: List<ApiTopProductDto>? = emptyList(),
    @SerializedName("lowStockItems") val lowStockItems: List<ApiLowStockItemDto>? = emptyList(),
    @SerializedName("recentUrgentFollowups") val recentUrgentFollowups: List<ApiUrgentFollowupDto>? = emptyList()
)

data class ApiAnalyticsSeriesPoint(
    @SerializedName("date") val date: String? = null,
    @SerializedName("label") val label: String? = null,
    @SerializedName("billed") val billed: Double = 0.0,
    @SerializedName("collected") val collected: Double = 0.0,
    @SerializedName("invoicesCount") val invoicesCount: Int = 0
)

data class ApiAnalyticsTotals(
    @SerializedName("totalBilled") val totalBilled: Double = 0.0,
    @SerializedName("totalCollected") val totalCollected: Double = 0.0,
    @SerializedName("totalInvoices") val totalInvoices: Int = 0,
    @SerializedName("averageOrderValue") val averageOrderValue: Double = 0.0,
    @SerializedName("collectionEfficiency") val collectionEfficiency: Double = 86.4
)

data class ApiTopCustomerDto(
    @SerializedName("contactId") val contactId: Long? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("phone") val phone: String? = null,
    @SerializedName("city") val city: String? = null,
    @SerializedName("totalPaid") val totalPaid: Double = 0.0,
    @SerializedName("paymentsCount") val paymentsCount: Int = 0,
    @SerializedName("revenueShare") val revenueShare: Double = 0.0
)

data class ApiTopDebtorDto(
    @SerializedName("contactId") val contactId: Long? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("phone") val phone: String? = null,
    @SerializedName("city") val city: String? = null,
    @SerializedName("balanceDue") val balanceDue: Double = 0.0,
    @SerializedName("daysPending") val daysPending: Int = 0
)

data class ApiTopProductDto(
    @SerializedName("productName") val productName: String? = null,
    @SerializedName("unitsSold") val unitsSold: Int = 0,
    @SerializedName("totalRevenue") val totalRevenue: Double = 0.0,
    @SerializedName("currentStock") val currentStock: Double = 0.0,
    @SerializedName("minStockAlert") val minStockAlert: Double = 0.0,
    @SerializedName("stockStatus") val stockStatus: String? = null
)

data class ApiLowStockItemDto(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("sku") val sku: String? = null,
    @SerializedName("stockQuantity") val stockQuantity: Double = 0.0,
    @SerializedName("minStockAlert") val minStockAlert: Double = 0.0,
    @SerializedName("defaultPrice") val defaultPrice: Double = 0.0
)

data class ApiUrgentFollowupDto(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("invoiceNumber") val invoiceNumber: String? = null,
    @SerializedName("customerName") val customerName: String? = null,
    @SerializedName("customerPhone") val customerPhone: String? = null,
    @SerializedName("balanceDue") val balanceDue: Double = 0.0,
    @SerializedName("daysPending") val daysPending: Int = 0
)

data class ApiOrdersSummaryResponse(
    @SerializedName("paymentPending") val paymentPending: Int = 0,
    @SerializedName("readyToDispatch") val readyToDispatch: Int = 0,
    @SerializedName("notDispatched") val notDispatched: Int = 0,
    @SerializedName("dispatched") val dispatched: Int = 0,
    @SerializedName("delivered") val delivered: Int = 0,
    @SerializedName("totalOrders") val totalOrders: Int = 0,
    @SerializedName("pendingAmount") val pendingAmount: Double = 0.0
)

data class ApiSettingsStatusResponse(
    @SerializedName("pushConfigured") val pushConfigured: Boolean = false,
    @SerializedName("whatsappConfigured") val whatsappConfigured: Boolean = false,
    @SerializedName("whatsappWebStatus") val whatsappWebStatus: String? = null,
    @SerializedName("whatsappWebQr") val whatsappWebQr: String? = null,
    @SerializedName("whatsappBotEnabled") val whatsappBotEnabled: Boolean? = null,
    @SerializedName("whatsappBotAllowed") val whatsappBotAllowed: Boolean? = null,
    @SerializedName("businessId") val businessId: Long? = null
)

data class ApiWhatsappBotToggleResponse(
    val success: Boolean = false,
    @SerializedName("whatsappBotEnabled") val whatsappBotEnabled: Boolean = false,
    val error: String? = null
)

// --- GST & Statutory Reporting DTOs ---
data class ApiGstPeriodDto(
    @SerializedName("fp") val fp: String? = null,
    @SerializedName("label") val label: String? = null,
    @SerializedName("fromDate") val fromDate: String? = null,
    @SerializedName("toDate") val toDate: String? = null
)

data class ApiGstOutwardClassificationDto(
    @SerializedName("b2bCount") val b2bCount: Int = 0,
    @SerializedName("b2bTaxable") val b2bTaxable: Double = 0.0,
    @SerializedName("b2clCount") val b2clCount: Int = 0,
    @SerializedName("b2csCount") val b2csCount: Int = 0,
    @SerializedName("cdnrCount") val cdnrCount: Int = 0,
    @SerializedName("cdnurCount") val cdnurCount: Int = 0
)

data class ApiGstOutwardSuppliesDto(
    @SerializedName("invoicesCount") val invoicesCount: Int = 0,
    @SerializedName("taxableTurnover") val taxableTurnover: Double = 0.0,
    @SerializedName("totalInvoiceValue") val totalInvoiceValue: Double = 0.0,
    @SerializedName("totalOutwardTax") val totalOutwardTax: Double = 0.0,
    @SerializedName("classification") val classification: ApiGstOutwardClassificationDto? = null
)

data class ApiGstEligibleItcDto(
    @SerializedName("total") val total: Double = 0.0,
    @SerializedName("igst") val igst: Double = 0.0,
    @SerializedName("cgst") val cgst: Double = 0.0,
    @SerializedName("sgst") val sgst: Double = 0.0
)

data class ApiGstInwardSuppliesDto(
    @SerializedName("purchasesCount") val purchasesCount: Int = 0,
    @SerializedName("taxableValue") val taxableValue: Double = 0.0,
    @SerializedName("eligibleItc") val eligibleItc: ApiGstEligibleItcDto? = null
)

data class ApiGstCashPayableDto(
    @SerializedName("total") val total: Double = 0.0,
    @SerializedName("igst") val igst: Double = 0.0,
    @SerializedName("cgst") val cgst: Double = 0.0,
    @SerializedName("sgst") val sgst: Double = 0.0
)

data class ApiGstRule88aSetoffDto(
    @SerializedName("cashPayable") val cashPayable: ApiGstCashPayableDto? = null
)

data class ApiGstSummaryResponse(
    @SerializedName("period") val period: ApiGstPeriodDto? = null,
    @SerializedName("outwardSupplies") val outwardSupplies: ApiGstOutwardSuppliesDto? = null,
    @SerializedName("inwardSupplies") val inwardSupplies: ApiGstInwardSuppliesDto? = null,
    @SerializedName("rule88aSetoff") val rule88aSetoff: ApiGstRule88aSetoffDto? = null,
    @SerializedName(value = "totalInwardTaxLiability", alternate = ["total_inward_tax_liability", "totalInwardTax"]) val totalInwardTaxLiability: Double = 0.0,
    @SerializedName(value = "totalOutwardTaxLiability", alternate = ["total_outward_tax_liability", "totalOutwardTax"]) val totalOutwardTaxLiability: Double = 0.0,
    @SerializedName(value = "inputTaxCredit", alternate = ["input_tax_credit", "itc"]) val inputTaxCredit: Double = 0.0,
    @SerializedName(value = "netGstPayable", alternate = ["net_gst_payable", "netPayable"]) val netGstPayable: Double = 0.0,
    @SerializedName(value = "gstr1Status", alternate = ["gstr1_status"]) val gstr1Status: String? = null,
    @SerializedName(value = "gstr3bStatus", alternate = ["gstr3b_status"]) val gstr3bStatus: String? = null,
    @SerializedName(value = "gstr2bStatus", alternate = ["gstr2b_status"]) val gstr2bStatus: String? = null,
    @SerializedName(value = "b2bCount", alternate = ["b2b_count"]) val b2bCount: Int = 0,
    @SerializedName(value = "b2cCount", alternate = ["b2c_count"]) val b2cCount: Int = 0,
    @SerializedName(value = "totalInvoices", alternate = ["total_invoices", "invoiceCount"]) val totalInvoices: Int = 0
) {
    val displayPeriod: String
        get() = period?.label ?: period?.fp ?: "Current Period"

    val effectiveOutwardTax: Double
        get() = if ((outwardSupplies?.totalOutwardTax ?: 0.0) > 0.0) outwardSupplies?.totalOutwardTax ?: 0.0 else totalOutwardTaxLiability

    val effectiveItc: Double
        get() = if ((inwardSupplies?.eligibleItc?.total ?: 0.0) > 0.0) inwardSupplies?.eligibleItc?.total ?: 0.0 else inputTaxCredit

    val effectiveNetPayable: Double
        get() = if ((rule88aSetoff?.cashPayable?.total ?: 0.0) > 0.0) rule88aSetoff?.cashPayable?.total ?: 0.0 else netGstPayable
}

// --- Purchases (Inward Supplier Bills) DTOs ---
data class ApiPurchaseItemRequest(
    @SerializedName("product_name") val productName: String,
    @SerializedName("quantity") val quantity: Double,
    @SerializedName("unit_price") val unitPrice: Double,
    @SerializedName("gst_rate") val gstRate: Double = 0.0,
    @SerializedName("hsn_code") val hsnCode: String? = null
)

data class ApiCreatePurchaseRequest(
    @SerializedName("contact_id") val contactId: Long,
    @SerializedName("purchase_number") val purchaseNumber: String? = null,
    @SerializedName("supplier_invoice_no") val supplierInvoiceNo: String? = null,
    @SerializedName("purchase_date") val purchaseDate: String? = null,
    @SerializedName("payment_status") val paymentStatus: String = "unpaid",
    @SerializedName("payment_method") val paymentMethod: String = "cash",
    @SerializedName("paid_amount") val paidAmount: Double? = 0.0,
    @SerializedName("items") val items: List<ApiPurchaseItemRequest>,
    @SerializedName("notes") val notes: String = "",
    @SerializedName(value = "client_reference_id", alternate = ["idempotency_key"]) val clientReferenceId: String? = null
)

data class ApiPurchaseItemDto(
    @SerializedName("id") val id: Long = 0L,
    @SerializedName("purchase_id") val purchaseId: Long = 0L,
    @SerializedName("product_name") val productName: String,
    @SerializedName("quantity") val quantity: Double,
    @SerializedName("unit_price") val unitPrice: Double,
    @SerializedName("gst_rate") val gstRate: Double = 0.0,
    @SerializedName("hsn_code") val hsnCode: String? = null,
    @SerializedName("total_amount") val totalAmount: Double = 0.0
)

data class ApiPurchaseDto(
    @SerializedName("id") val id: Long,
    @SerializedName("business_id") val businessId: Long = 1L,
    @SerializedName("contact_id") val contactId: Long,
    @SerializedName("purchase_number") val purchaseNumber: String,
    @SerializedName("supplier_invoice_no") val supplierInvoiceNo: String? = null,
    @SerializedName("purchase_date") val purchaseDate: String? = null,
    @SerializedName("payment_status") val paymentStatus: String = "unpaid",
    @SerializedName("payment_method") val paymentMethod: String? = "cash",
    @SerializedName("paid_amount") val paidAmount: Double? = 0.0,
    @SerializedName("subtotal") val subtotal: Double = 0.0,
    @SerializedName("tax_amount") val taxAmount: Double = 0.0,
    @SerializedName("total_amount") val totalAmount: Double = 0.0,
    @SerializedName("notes") val notes: String? = null,
    @SerializedName("items") val items: List<ApiPurchaseItemDto> = emptyList()
)

// --- Inventory & Stock Adjustments DTOs ---
data class ApiStockAdjustmentRequest(
    @SerializedName("product_id") val productId: Long,
    @SerializedName("adjustment_type") val adjustmentType: String,
    @SerializedName("quantity") val quantity: Double,
    @SerializedName("reason") val reason: String = "Manual Adjustment",
    @SerializedName("notes") val notes: String? = null
)

data class ApiStockAdjustmentDto(
    @SerializedName("id") val id: Long,
    @SerializedName("business_id") val businessId: Long = 1L,
    @SerializedName("product_id") val productId: Long,
    @SerializedName("adjustment_type") val adjustmentType: String,
    @SerializedName("quantity") val quantity: Double,
    @SerializedName("previous_stock") val previousStock: Double = 0.0,
    @SerializedName("new_stock") val newStock: Double = 0.0,
    @SerializedName("reason") val reason: String = "Manual Adjustment",
    @SerializedName("notes") val notes: String? = null,
    @SerializedName("created_at") val createdAt: String? = null
)

data class ApiStockAdjustmentResponse(
    @SerializedName("ok") val ok: Boolean = true,
    @SerializedName("success") val success: Boolean = true,
    @SerializedName("product") val product: ApiProductDto? = null,
    @SerializedName("adjustment") val adjustment: ApiStockAdjustmentDto? = null
)

// --- Pre-Filing Tax Anomalies DTOs ---
data class ApiPreFilingAnomalyDto(
    @SerializedName("id") val id: String,
    @SerializedName("category") val category: String,
    @SerializedName("severity") val severity: String, // CRITICAL, WARNING, INFO
    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String,
    @SerializedName("entityType") val entityType: String? = null,
    @SerializedName("entityId") val entityId: Long? = null,
    @SerializedName("refNumber") val refNumber: String? = null,
    @SerializedName("suggestion") val suggestion: String? = null
)

// --- Purchase Orders (PO) DTOs (Migration 057) ---
data class ApiPurchaseOrderDto(
    @SerializedName("id") val id: Long,
    @SerializedName("business_id") val businessId: Long? = null,
    @SerializedName("supplier_id") val supplierId: Long,
    @SerializedName("supplier_name") val supplierName: String? = null,
    @SerializedName("order_number") val orderNumber: String,
    @SerializedName("order_date") val orderDate: String? = null,
    @SerializedName("expected_date") val expectedDate: String? = null,
    @SerializedName("subtotal") val subtotal: Double = 0.0,
    @SerializedName("tax_amount") val taxAmount: Double = 0.0,
    @SerializedName("total_amount") val totalAmount: Double = 0.0,
    @SerializedName("status") val status: String = "draft",
    @SerializedName("notes") val notes: String? = null,
    @SerializedName("items") val items: List<ApiPurchaseOrderItemDto>? = null,
    @SerializedName("created_at") val createdAt: String? = null
)

data class ApiPurchaseOrderItemDto(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("product_id") val productId: Long? = null,
    @SerializedName("description") val description: String,
    @SerializedName("quantity") val quantity: Double,
    @SerializedName("unit_price") val unitPrice: Double,
    @SerializedName("gst_rate") val gstRate: Double = 0.0,
    @SerializedName("tax_amount") val taxAmount: Double = 0.0,
    @SerializedName("total_amount") val totalAmount: Double = 0.0,
    @SerializedName("received_quantity") val receivedQuantity: Double? = 0.0,
    @SerializedName("remaining_quantity") val remainingQuantity: Double? = null,
    @SerializedName("hsn_code") val hsnCode: String? = null
)

// --- Debit Notes (Purchase Returns) DTOs (Migration 057) ---
data class ApiDebitNoteDto(
    @SerializedName("id") val id: Long,
    @SerializedName("business_id") val businessId: Long? = null,
    @SerializedName("supplier_id") val supplierId: Long,
    @SerializedName("supplier_name") val supplierName: String? = null,
    @SerializedName("purchase_id") val purchaseId: Long? = null,
    @SerializedName("original_purchase_number") val originalPurchaseNumber: String? = null,
    @SerializedName("debit_note_number") val debitNoteNumber: String,
    @SerializedName("debit_note_date") val debitNoteDate: String? = null,
    @SerializedName("subtotal") val subtotal: Double = 0.0,
    @SerializedName("tax_amount") val taxAmount: Double = 0.0,
    @SerializedName("total_amount") val totalAmount: Double = 0.0,
    @SerializedName("balance_remaining") val balanceRemaining: Double = 0.0,
    @SerializedName("reason") val reason: String? = null,
    @SerializedName("status") val status: String = "issued",
    @SerializedName("items") val items: List<ApiDebitNoteItemDto>? = null,
    @SerializedName("created_at") val createdAt: String? = null
)

data class ApiDebitNoteItemDto(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("product_id") val productId: Long? = null,
    @SerializedName("description") val description: String,
    @SerializedName("quantity") val quantity: Double,
    @SerializedName("unit_price") val unitPrice: Double,
    @SerializedName("gst_rate") val gstRate: Double = 0.0,
    @SerializedName("tax_amount") val taxAmount: Double = 0.0,
    @SerializedName("total_amount") val totalAmount: Double = 0.0,
    @SerializedName("received_quantity") val receivedQuantity: Double? = 0.0,
    @SerializedName("remaining_quantity") val remainingQuantity: Double? = null,
    @SerializedName("hsn_code") val hsnCode: String? = null
)

// --- Subscription & Plan Gating Status ---
data class ApiSubscriptionPlanDto(
    @SerializedName("key") val key: String = "STARTER",
    @SerializedName("name") val name: String = "Starter Pro",
    @SerializedName("tagline") val tagline: String? = null,
    @SerializedName("monthlyPrice") val monthlyPrice: Int = 0,
    @SerializedName("annualPrice") val annualPrice: Int = 0,
    @SerializedName("popular") val popular: Boolean = false,
    @SerializedName("features") val features: List<String> = emptyList()
)

data class ApiSubscriptionStatusResponse(
    @SerializedName("plan") val plan: String? = null,
    @SerializedName("plan_tier") val planTierSnake: String? = null,
    @SerializedName("planTier") val planTierCamel: String? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("subscription_status") val subscriptionStatusSnake: String? = null,
    @SerializedName("subscriptionStatus") val subscriptionStatusCamel: String? = null,
    @SerializedName("is_expired") val isExpiredSnake: Boolean? = null,
    @SerializedName("isExpired") val isExpiredCamel: Boolean? = null,
    @SerializedName("trial_ends_at") val trialEndsAt: String? = null,
    @SerializedName("subscription_expires_at") val subscriptionExpiresAt: String? = null,
    @SerializedName("days_remaining") val daysRemaining: Int? = null,
    @SerializedName("days_left") val daysLeftSnake: Int? = null,
    @SerializedName("daysLeft") val daysLeftCamel: Int? = null,
    @SerializedName("plans") val plans: List<ApiSubscriptionPlanDto> = emptyList()
) {
    val effectivePlanTier: String
        get() = (planTierSnake ?: planTierCamel ?: plan ?: "PRO").uppercase()

    val effectiveStatus: String
        get() = (subscriptionStatusSnake ?: subscriptionStatusCamel ?: status ?: "TRIAL").uppercase()

    val effectiveDaysLeft: Int
        get() = daysLeftSnake ?: daysLeftCamel ?: daysRemaining ?: 30

    val isExpired: Boolean
        get() = isExpiredSnake ?: isExpiredCamel ?: (effectiveDaysLeft <= 0 && effectiveStatus != "LIFETIME")
}

// --- Request DTOs (Zero-Wildcard Retrofit Safety) ---
data class ApiCreatePurchaseOrderItemRequest(
    @SerializedName("product_id") val productId: Long? = null,
    @SerializedName("product_name") val productName: String,
    @SerializedName("hsn_code") val hsnCode: String? = null,
    @SerializedName("quantity") val quantity: Double,
    @SerializedName("unit_price") val unitPrice: Double,
    @SerializedName("gst_rate") val gstRate: Double = 0.0
)

data class ApiCreatePurchaseOrderRequest(
    @SerializedName("contact_id") val contactId: Long,
    @SerializedName("po_number") val poNumber: String? = null,
    @SerializedName("po_date") val poDate: String? = null,
    @SerializedName("due_date") val dueDate: String? = null,
    @SerializedName("notes") val notes: String? = null,
    @SerializedName("items") val items: List<ApiCreatePurchaseOrderItemRequest> = emptyList(),
    @SerializedName("client_reference_id") val clientReferenceId: String? = null
)

data class ApiCreateDebitNoteItemRequest(
    @SerializedName("product_id") val productId: Long? = null,
    @SerializedName("product_name") val productName: String,
    @SerializedName("hsn_code") val hsnCode: String? = null,
    @SerializedName("quantity") val quantity: Double,
    @SerializedName("unit_price") val unitPrice: Double,
    @SerializedName("gst_rate") val gstRate: Double = 0.0
)

data class ApiCreateDebitNoteRequest(
    @SerializedName("contact_id") val contactId: Long,
    @SerializedName("purchase_id") val purchaseId: Long? = null,
    @SerializedName("debit_note_number") val debitNoteNumber: String? = null,
    @SerializedName("debit_note_date") val debitNoteDate: String? = null,
    @SerializedName("original_bill_no") val originalBillNo: String? = null,
    @SerializedName("original_bill_date") val originalBillDate: String? = null,
    @SerializedName("type") val type: String = "debit_note",
    @SerializedName("reason") val reason: String = "goods_returned",
    @SerializedName("notes") val notes: String? = null,
    @SerializedName("items") val items: List<ApiCreateDebitNoteItemRequest> = emptyList(),
    @SerializedName("client_reference_id") val clientReferenceId: String? = null
)

data class ApiPayPurchaseRequest(
    @SerializedName("amount") val amount: Double,
    @SerializedName("payment_mode") val paymentMode: String = "CASH",
    @SerializedName("reference_number") val referenceNumber: String? = null,
    @SerializedName("notes") val notes: String? = null
)

data class ApiGenericSuccessResponse(
    @SerializedName("success") val success: Boolean = true,
    @SerializedName("message") val message: String? = null
)

// --- Delivery Challans & Partial Conversion / PO GRN DTOs ---
data class ApiDeliveryChallanItemDto(
    val id: Long? = null,
    @SerializedName("product_id") val productId: Long? = null,
    @SerializedName("product_name") val productName: String = "",
    val quantity: Double = 0.0,
    @SerializedName("invoiced_quantity") val invoicedQuantity: Double = 0.0,
    @SerializedName("remaining_quantity") val remainingQuantity: Double = 0.0,
    @SerializedName("unit_price") val unitPrice: Double = 0.0,
    @SerializedName("gst_rate") val gstRate: Double = 0.0,
    @SerializedName("hsn_code") val hsnCode: String? = null,
    val unit: String? = "PCS"
)

data class ApiDeliveryChallanDto(
    val id: Long,
    @SerializedName("business_id") val businessId: Long? = null,
    @SerializedName("challan_number") val challanNumber: String = "",
    @SerializedName("challan_date") val challanDate: String? = null,
    @SerializedName("contact_id") val contactId: Long? = null,
    @SerializedName(value = "customer_name", alternate = ["recipient_name"]) val customerName: String? = null,
    @SerializedName(value = "customer_phone", alternate = ["recipient_phone"]) val customerPhone: String? = null,
    val status: String? = "dispatched",
    @SerializedName("transport_mode") val transportMode: String? = "Road",
    @SerializedName("vehicle_number") val vehicleNumber: String? = null,
    @SerializedName("total_quantity") val totalQuantity: Double? = 0.0,
    @SerializedName("total_amount") val totalAmount: Double? = 0.0,
    @SerializedName("item_count") val itemCount: Int? = 0,
    val notes: String? = null,
    val items: List<ApiDeliveryChallanItemDto>? = null
)

data class ApiConvertChallanItemRequest(
    val id: Long? = null,
    @SerializedName("product_id") val productId: Long? = null,
    val quantity: Double
)

data class ApiConvertChallanRequest(
    val items: List<ApiConvertChallanItemRequest>? = null
)

data class ApiConvertChallanResponse(
    val success: Boolean? = true,
    val message: String? = null,
    val order: ApiOrderDto? = null,
    @SerializedName("challan_id") val challanId: Long? = null,
    @SerializedName("challan_status") val challanStatus: String? = null,
    @SerializedName("is_fully_invoiced") val isFullyInvoiced: Boolean? = null
)

data class ApiUpdatePoStatusRequest(
    val status: String
)

data class ApiReceivePoItemRequest(
    val id: Long? = null,
    @SerializedName("product_id") val productId: Long? = null,
    @SerializedName("received_quantity") val receivedQuantity: Double
)

data class ApiReceivePoRequest(
    @SerializedName("purchase_date") val purchaseDate: String? = null,
    @SerializedName("supplier_invoice_no") val supplierInvoiceNo: String? = null,
    val items: List<ApiReceivePoItemRequest>? = null
)

// --- Unified Fast Sync DTOs ---
data class ApiFastSyncRequest(
    val since: String? = null,
    @SerializedName("device_id") val deviceId: String = "android-client",
    val mutations: List<Map<String, Any>> = emptyList()
)

data class ApiFastSyncData(
    val contacts: List<ApiContactDto> = emptyList(),
    val products: List<ApiProductDto> = emptyList(),
    val orders: List<ApiOrderDto> = emptyList(),
    val purchases: List<ApiPurchaseDto> = emptyList(),
    val quotations: List<ApiQuotationDto> = emptyList(),
    @SerializedName("credit_notes") val creditNotes: List<ApiCreditNoteDto> = emptyList(),
    val payments: List<ApiPaymentDto> = emptyList()
)

data class ApiFastSyncResponse(
    val success: Boolean = true,
    @SerializedName("server_time") val serverTime: String? = null,
    val data: ApiFastSyncData? = null,
    val acks: List<Map<String, Any>>? = null,
    val error: String? = null
)

// --- App Version & Force Update DTOs ---
data class ApiAppVersionResponse(
    val success: Boolean = true,
    val platform: String = "android",
    @SerializedName("client_version") val clientVersion: String? = null,
    @SerializedName("client_build") val clientBuild: Int? = null,
    @SerializedName("current_version") val currentVersion: String = "1.0.2",
    @SerializedName("current_build") val currentBuild: Int = 3,
    @SerializedName("min_supported_version") val minSupportedVersion: String = "1.0.1",
    @SerializedName("min_supported_build") val minSupportedBuild: Int = 2,
    @SerializedName("force_update") val forceUpdate: Boolean = false,
    @SerializedName("soft_update") val softUpdate: Boolean = false,
    @SerializedName("update_url") val updateUrl: String = "",
    @SerializedName("release_notes") val releaseNotes: String? = null,
    @SerializedName("web_version") val webVersion: String? = null,
    @SerializedName("contract_version") val contractVersion: String? = null,
    @SerializedName("server_time") val serverTime: String? = null
)

// --- GSTIN Taxpayer Lookup DTO ---
data class ApiGstinLookupResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("gstin") val gstin: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("trade_name") val tradeName: String? = null,
    @SerializedName("legal_name") val legalName: String? = null,
    @SerializedName("pan") val pan: String? = null,
    @SerializedName("billing_address") val billingAddress: String? = null,
    @SerializedName("city") val city: String? = null,
    @SerializedName("state") val state: String? = null,
    @SerializedName("pincode") val pincode: String? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("taxpayer_type") val taxpayerType: String? = null,
    @SerializedName("entity_type") val entityType: String? = null,
    @SerializedName("is_live_fetch") val isLiveFetch: Boolean = false,
    @SerializedName("message") val message: String? = null,
    @SerializedName("source") val source: String? = null
)

// --- Storefront Orders DTOs ---
data class ApiStorefrontOrderItemDto(
    @SerializedName("id") val id: Long = 0L,
    @SerializedName("product_id") val productId: Long? = null,
    @SerializedName("product_name") val productName: String = "",
    @SerializedName("sku") val sku: String? = null,
    @SerializedName("hsn_code") val hsnCode: String? = null,
    @SerializedName("unit") val unit: String = "PCS",
    @SerializedName("quantity") val quantity: Double = 1.0,
    @SerializedName("unit_price") val unitPrice: Double = 0.0,
    @SerializedName("gst_rate") val gstRate: Double = 0.0,
    @SerializedName("line_total") val lineTotal: Double = 0.0,
    @SerializedName("current_stock") val currentStock: Double? = null,
    @SerializedName("item_type") val itemType: String? = null
)

data class ApiStorefrontOrderDto(
    @SerializedName("id") val id: Long = 0L,
    @SerializedName("business_id") val businessId: Long = 1L,
    @SerializedName("inquiry_number") val inquiryNumber: String = "",
    @SerializedName("customer_name") val customerName: String = "",
    @SerializedName("customer_phone") val customerPhone: String = "",
    @SerializedName("delivery_address") val deliveryAddress: String? = null,
    @SerializedName("notes") val notes: String? = null,
    @SerializedName("status") val status: String = "pending",
    @SerializedName("subtotal") val subtotal: Double = 0.0,
    @SerializedName("tax_total") val taxTotal: Double = 0.0,
    @SerializedName("total_amount") val totalAmount: Double = 0.0,
    @SerializedName("converted_order_id") val convertedOrderId: Long? = null,
    @SerializedName("converted_invoice_number") val convertedInvoiceNumber: String? = null,
    @SerializedName("converted_order_number") val convertedOrderNumber: String? = null,
    @SerializedName("converted_payment_status") val convertedPaymentStatus: String? = null,
    @SerializedName("items_count") val itemsCount: Int = 0,
    @SerializedName("total_qty") val totalQty: Double = 0.0,
    @SerializedName("items") val items: List<ApiStorefrontOrderItemDto> = emptyList(),
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("is_redacted") val isRedacted: Boolean = false,
    @SerializedName("redacted_reason") val redactedReason: String? = null
)

data class ApiStorefrontOrdersSummaryDto(
    @SerializedName("totalCount") val totalCount: Int = 0,
    @SerializedName("pendingCount") val pendingCount: Int = 0,
    @SerializedName("processingCount") val processingCount: Int = 0,
    @SerializedName("deliveredCount") val deliveredCount: Int = 0,
    @SerializedName("cancelledCount") val cancelledCount: Int = 0,
    @SerializedName("convertedCount") val convertedCount: Int = 0,
    @SerializedName("expiryQueuedCount") val expiryQueuedCount: Int = 0,
    @SerializedName("lockedCount") val lockedCount: Int = 0,
    @SerializedName("totalValue") val totalValue: Double = 0.0
)

data class ApiStorefrontOrdersResponse(
    @SerializedName("orders") val orders: List<ApiStorefrontOrderDto> = emptyList(),
    @SerializedName("summary") val summary: ApiStorefrontOrdersSummaryDto = ApiStorefrontOrdersSummaryDto()
)

data class ApiUpdateStorefrontStatusRequest(
    @SerializedName("status") val status: String,
    @SerializedName("converted_order_id") val convertedOrderId: Long? = null
)

data class ApiConvertStorefrontOrderResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("message") val message: String? = null,
    @SerializedName("alreadyConverted") val alreadyConverted: Boolean = false,
    @SerializedName("order") val order: ApiOrderDto? = null,
    @SerializedName("storefrontOrder") val storefrontOrder: ApiStorefrontOrderDto? = null
)

// --- Unified Product Stock Timeline Passbook DTOs ---
data class ApiStockTimelineEntryDto(
    @SerializedName("item_id") val itemId: Long? = null,
    @SerializedName("voucher_id") val voucherId: Long? = null,
    @SerializedName("voucher_number") val voucherNumber: String? = null,
    @SerializedName("voucher_type") val voucherType: String = "adjustment",
    @SerializedName("party_name") val partyName: String? = null,
    @SerializedName("qty_change") val qtyChange: Double = 0.0,
    @SerializedName("rate") val rate: Double = 0.0,
    @SerializedName("running_balance") val runningBalance: Double = 0.0,
    @SerializedName("description") val description: String? = null,
    @SerializedName("tx_date") val txDate: String? = null,
    @SerializedName("created_at") val createdAt: String? = null
)

data class ApiStockTimelineStatsDto(
    @SerializedName("total_inflow") val totalInflow: Double = 0.0,
    @SerializedName("total_outflow") val totalOutflow: Double = 0.0,
    @SerializedName("transactions_count") val transactionsCount: Int = 0
)

data class ApiProductStockTimelineResponse(
    @SerializedName("stats") val stats: ApiStockTimelineStatsDto = ApiStockTimelineStatsDto(),
    @SerializedName("timeline") val timeline: List<ApiStockTimelineEntryDto> = emptyList()
)

// --- Product Categories & Multi-Godown DTOs ---
data class ApiProductCategoryDto(
    @SerializedName("id") val id: Long = 0L,
    @SerializedName("name") val name: String = "",
    @SerializedName("description") val description: String? = null,
    @SerializedName("product_count") val productCount: Int = 0
)

data class ApiCreateCategoryRequest(
    @SerializedName("name") val name: String,
    @SerializedName("description") val description: String? = null
)

data class ApiGodownDto(
    @SerializedName("id") val id: Long = 0L,
    @SerializedName("name") val name: String = "",
    @SerializedName("code") val code: String? = null,
    @SerializedName("address") val address: String? = null,
    @SerializedName("city") val city: String? = null,
    @SerializedName("manager_name") val managerName: String? = null,
    @SerializedName("phone") val phone: String? = null,
    @SerializedName("is_default") val isDefault: Boolean = false,
    @SerializedName("distinct_products") val distinctProducts: Int = 0,
    @SerializedName("total_stock_quantity") val totalStockQuantity: Double = 0.0
)

data class ApiCreateGodownRequest(
    @SerializedName("name") val name: String,
    @SerializedName("code") val code: String? = null,
    @SerializedName("city") val city: String? = null,
    @SerializedName("manager_name") val managerName: String? = null,
    @SerializedName("phone") val phone: String? = null,
    @SerializedName("is_default") val isDefault: Boolean = false
)

data class ApiGodownStockItemDto(
    @SerializedName("id") val id: Long = 0L,
    @SerializedName("godown_id") val godownId: Long = 0L,
    @SerializedName("product_id") val productId: Long = 0L,
    @SerializedName("product_name") val productName: String = "",
    @SerializedName("sku") val sku: String? = null,
    @SerializedName("unit") val unit: String = "PCS",
    @SerializedName("default_price") val defaultPrice: Double = 0.0,
    @SerializedName("quantity") val quantity: Double = 0.0,
    @SerializedName("batch_number") val batchNumber: String? = null
)

data class ApiGodownTransferItemRequest(
    @SerializedName("product_id") val productId: Long,
    @SerializedName("quantity") val quantity: Double
)

data class ApiGodownTransferRequest(
    @SerializedName("source_godown_id") val sourceGodownId: Long,
    @SerializedName("destination_godown_id") val destinationGodownId: Long,
    @SerializedName("vehicle_number") val vehicleNumber: String? = null,
    @SerializedName("notes") val notes: String? = null,
    @SerializedName("items") val items: List<ApiGodownTransferItemRequest>
)

// --- Credit Note Impact DTOs ---
data class ApiCreditNoteImpactResponse(
    @SerializedName("credit_note_id") val creditNoteId: Long = 0L,
    @SerializedName("credit_note_number") val creditNoteNumber: String = "",
    @SerializedName("has_refunds") val hasRefunds: Boolean = false,
    @SerializedName("requires_settlement_choice") val requiresSettlementChoice: Boolean = false,
    @SerializedName("payments") val payments: List<ApiOrderImpactPaymentDto> = emptyList()
)

// --- E-Way Bill DTOs ---
data class ApiEwayBillGenerateRequest(
    @SerializedName("vehicle_no") val vehicleNo: String = "",
    @SerializedName("transporter_id") val transporterId: String = "",
    @SerializedName("transporter_name") val transporterName: String = "",
    @SerializedName("doc_no") val docNo: String = "",
    @SerializedName("distance_km") val distanceKm: Int = 50,
    @SerializedName("trans_mode") val transMode: String = "1"
)

data class ApiEwayBillUpdateVehicleRequest(
    @SerializedName("vehicle_no") val vehicleNo: String,
    @SerializedName("reason_code") val reasonCode: String = "1",
    @SerializedName("reason_rem") val reasonRem: String = "Vehicle updated"
)

data class ApiEwayBillCancelRequest(
    @SerializedName("cancel_rsn_code") val cancelRsnCode: Int = 2,
    @SerializedName("cancel_rmrk") val cancelRmrk: String = "Cancelled by user"
)

data class ApiEwayBillResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("eway_bill_no") val ewayBillNo: String? = null,
    @SerializedName("eway_bill_valid_until") val validUntil: String? = null,
    @SerializedName("message") val message: String? = null
)

data class ApiEwayHubOrderDto(
    @SerializedName("id") val id: Long = 0L,
    @SerializedName("invoice_number") val invoiceNumber: String = "",
    @SerializedName("customer_name") val customerName: String = "",
    @SerializedName("grand_total") val grandTotal: Double = 0.0,
    @SerializedName("eway_bill_no") val ewayBillNo: String? = null,
    @SerializedName("eway_vehicle_no") val ewayVehicleNo: String? = null,
    @SerializedName("eway_bill_status") val ewayBillStatus: String? = null
)

data class ApiEwayHubResponse(
    @SerializedName("orders") val orders: List<ApiEwayHubOrderDto> = emptyList(),
    @SerializedName("readyOrders") val readyOrders: List<ApiEwayHubOrderDto> = emptyList()
)

// --- Wave 1 Document CRUD & Impact DTOs ---
data class ApiCreateChallanItemRequest(
    @SerializedName("product_id") val productId: Long? = null,
    @SerializedName("product_name") val productName: String,
    @SerializedName("hsn_code") val hsnCode: String? = null,
    @SerializedName("quantity") val quantity: Double,
    @SerializedName("unit_price") val unitPrice: Double = 0.0,
    @SerializedName("gst_rate") val gstRate: Double = 0.0
)

data class ApiCreateChallanRequest(
    @SerializedName("contact_id") val contactId: Long? = null,
    @SerializedName("customer_name") val customerName: String,
    @SerializedName("customer_phone") val customerPhone: String? = null,
    @SerializedName("challan_date") val challanDate: String? = null,
    @SerializedName("billing_address") val billingAddress: String? = null,
    @SerializedName("shipping_address") val shippingAddress: String? = null,
    @SerializedName("transport_mode") val transportMode: String = "Road",
    @SerializedName("vehicle_number") val vehicleNumber: String? = null,
    @SerializedName("lr_number") val lrNumber: String? = null,
    @SerializedName("eway_bill_number") val ewayBillNumber: String? = null,
    @SerializedName("notes") val notes: String? = null,
    @SerializedName("items") val items: List<ApiCreateChallanItemRequest>
)

data class ApiPurchaseImpactDebitNoteDto(
    @SerializedName("id") val id: Long = 0L,
    @SerializedName("debit_note_number") val debitNoteNumber: String = "",
    @SerializedName("amount") val amount: Double = 0.0
)

data class ApiPurchaseImpactResponse(
    @SerializedName("can_delete") val canDelete: Boolean = true,
    @SerializedName("has_debit_notes") val hasDebitNotes: Boolean = false,
    @SerializedName("has_payments") val hasPayments: Boolean = false,
    @SerializedName("debit_notes") val debitNotes: List<ApiPurchaseImpactDebitNoteDto> = emptyList(),
    @SerializedName("payments") val payments: List<ApiOrderImpactPaymentDto> = emptyList()
)

data class ApiUpdatePaymentRequest(
    @SerializedName("amount") val amount: Double,
    @SerializedName("payment_mode") val paymentMode: String,
    @SerializedName("reference_no") val referenceNo: String? = null,
    @SerializedName("paid_at") val paidAt: String? = null,
    @SerializedName("notes") val notes: String? = null
)

// --- Wave 2: Treasury (Cash & Bank) & Expenses DTOs ---
@androidx.compose.runtime.Immutable
data class ApiTreasuryLiquidityDto(
    @SerializedName("cashInHand") val cashInHand: Double = 0.0,
    @SerializedName("bankBalances") val bankBalances: Double = 0.0,
    @SerializedName("pettyCash") val pettyCash: Double = 0.0,
    @SerializedName("walletBalances") val walletBalances: Double = 0.0,
    @SerializedName("activeAccountsCount") val activeAccountsCount: Int = 0,
    @SerializedName("totalLiquidity") val totalLiquidity: Double = 0.0,
    @SerializedName("todayInflow") val todayInflow: Double = 0.0,
    @SerializedName("todayOutflow") val todayOutflow: Double = 0.0,
    @SerializedName("todayNet") val todayNet: Double = 0.0
)

@androidx.compose.runtime.Immutable
data class ApiTreasuryAccountDto(
    @SerializedName("id") val id: Long = 0L,
    @SerializedName("account_name") val accountName: String = "",
    @SerializedName("account_type") val accountType: String = "bank",
    @SerializedName("account_number") val accountNumber: String? = null,
    @SerializedName("bank_ifsc") val bankIfsc: String? = null,
    @SerializedName("bank_name") val bankName: String? = null,
    @SerializedName("branch_name") val branchName: String? = null,
    @SerializedName("upi_id") val upiId: String? = null,
    @SerializedName("opening_balance") val openingBalance: Double = 0.0,
    @SerializedName("current_balance") val currentBalance: Double = 0.0,
    @SerializedName("is_default") val isDefault: Boolean = false
)

data class ApiTreasuryAccountRequest(
    @SerializedName("account_name") val accountName: String,
    @SerializedName("account_type") val accountType: String = "bank",
    @SerializedName("account_number") val accountNumber: String? = null,
    @SerializedName("bank_ifsc") val bankIfsc: String? = null,
    @SerializedName("bank_name") val bankName: String? = null,
    @SerializedName("upi_id") val upiId: String? = null,
    @SerializedName("opening_balance") val openingBalance: Double = 0.0
)

data class ApiTreasuryAdjustRequest(
    @SerializedName("adjustment_type") val adjustmentType: String, // "add" or "reduce"
    @SerializedName("amount") val amount: Double,
    @SerializedName("notes") val notes: String? = null
)

data class ApiTreasuryPassbookEntryDto(
    @SerializedName("id") val id: String = "",
    @SerializedName("date") val date: String? = null,
    @SerializedName("type") val type: String = "",
    @SerializedName("particulars") val particulars: String = "",
    @SerializedName("credit") val credit: Double = 0.0,
    @SerializedName("debit") val debit: Double = 0.0,
    @SerializedName("balance") val balance: Double = 0.0
)

data class ApiTreasuryTransactionsResponse(
    @SerializedName("account") val account: ApiTreasuryAccountDto? = null,
    @SerializedName("entries") val entries: List<ApiTreasuryPassbookEntryDto> = emptyList()
)

@androidx.compose.runtime.Immutable
data class ApiTreasuryTransferDto(
    @SerializedName("id") val id: Long = 0L,
    @SerializedName("from_account_id") val fromAccountId: Long = 0L,
    @SerializedName("to_account_id") val toAccountId: Long = 0L,
    @SerializedName("from_account_name") val fromAccountName: String? = null,
    @SerializedName("to_account_name") val toAccountName: String? = null,
    @SerializedName("amount") val amount: Double = 0.0,
    @SerializedName("transfer_type") val transferType: String = "internal_transfer",
    @SerializedName("transfer_date") val transferDate: String? = null,
    @SerializedName("reference_no") val referenceNo: String? = null,
    @SerializedName("notes") val notes: String? = null
)

data class ApiTreasuryTransferRequest(
    @SerializedName("from_account_id") val fromAccountId: Long,
    @SerializedName("to_account_id") val toAccountId: Long,
    @SerializedName("amount") val amount: Double,
    @SerializedName("transfer_type") val transferType: String = "internal_transfer",
    @SerializedName("reference_no") val referenceNo: String = "",
    @SerializedName("notes") val notes: String = ""
)

data class ApiExpenseCategoryDto(
    @SerializedName("id") val id: Long = 0L,
    @SerializedName("name") val name: String = "",
    @SerializedName("type") val type: String = "indirect",
    @SerializedName("is_tax_deductible") val isTaxDeductible: Boolean = true
)

data class ApiExpenseCategoryRequest(
    @SerializedName("name") val name: String,
    @SerializedName("type") val type: String = "indirect",
    @SerializedName("is_tax_deductible") val isTaxDeductible: Boolean = true
)

@androidx.compose.runtime.Immutable
data class ApiExpenseDto(
    @SerializedName("id") val id: Long = 0L,
    @SerializedName("category_id") val categoryId: Long? = null,
    @SerializedName("category_name") val categoryName: String? = null,
    @SerializedName("amount") val amount: Double = 0.0,
    @SerializedName("payment_mode") val paymentMode: String = "cash",
    @SerializedName("treasury_account_id") val treasuryAccountId: Long? = null,
    @SerializedName("vendor_name") val vendorName: String? = null,
    @SerializedName("tax_rate") val taxRate: Double = 0.0,
    @SerializedName("gst_amount") val gstAmount: Double = 0.0,
    @SerializedName("hsn_code") val hsnCode: String? = null,
    @SerializedName("notes") val notes: String? = null,
    @SerializedName("expense_date") val expenseDate: String? = null
)

data class ApiExpenseRequest(
    @SerializedName("category_id") val categoryId: Long? = null,
    @SerializedName("amount") val amount: Double,
    @SerializedName("payment_mode") val paymentMode: String = "cash",
    @SerializedName("treasury_account_id") val treasuryAccountId: Long? = null,
    @SerializedName("vendor_name") val vendorName: String = "",
    @SerializedName("tax_rate") val taxRate: Double = 0.0,
    @SerializedName("hsn_code") val hsnCode: String = "",
    @SerializedName("notes") val notes: String = ""
)

data class ApiExpenseSummaryDto(
    @SerializedName("total_expense") val totalExpense: Double = 0.0,
    @SerializedName("operating_expense") val operatingExpense: Double = 0.0,
    @SerializedName("total_gst_paid") val totalGstPaid: Double = 0.0,
    @SerializedName("voucher_count") val voucherCount: Int = 0
)

// --- Phase A: Accounting, Portal Submissions, E-Invoice QR & Status DTOs ---
@androidx.compose.runtime.Immutable
data class ApiUnpaidInvoiceDto(
    @SerializedName("id") val id: Long = 0L,
    @SerializedName("order_number") val orderNumber: String = "",
    @SerializedName("invoice_number") val invoiceNumber: String? = null,
    @SerializedName("invoice_date") val invoiceDate: String? = null,
    @SerializedName("grand_total") val grandTotal: Double = 0.0,
    @SerializedName("total_paid") val totalPaid: Double = 0.0,
    @SerializedName("balance_due") val balanceDue: Double = 0.0
)

data class ApiUpdateKhataTxRequest(
    @SerializedName("amount") val amount: Double,
    @SerializedName("entry_type") val entryType: String, // "debit" or "credit"
    @SerializedName("particulars") val particulars: String? = null,
    @SerializedName("payment_mode") val paymentMode: String? = null,
    @SerializedName("notes") val notes: String? = null
)

@androidx.compose.runtime.Immutable
data class ApiPortalPaymentSubmissionDto(
    @SerializedName("id") val id: Long = 0L,
    @SerializedName("contact_id") val contactId: Long = 0L,
    @SerializedName("customer_name") val customerName: String? = null,
    @SerializedName("amount") val amount: Double = 0.0,
    @SerializedName("payment_mode") val paymentMode: String? = "upi",
    @SerializedName("utr_number") val utrNumber: String? = null,
    @SerializedName("status") val status: String = "pending",
    @SerializedName("notes") val notes: String? = null,
    @SerializedName("created_at") val createdAt: String? = null
)

data class ApiChallanWhatsAppResponse(
    @SerializedName("whatsapp_text") val whatsappText: String = "",
    @SerializedName("customer_phone") val customerPhone: String? = null
)

data class ApiEInvoiceQrResponse(
    @SerializedName("qr_string") val qrString: String? = null,
    @SerializedName("qrString") val qrStringAlt: String? = null,
    @SerializedName("irn") val irn: String? = null,
    @SerializedName("ack_no") val ackNo: String? = null
)

// --- Phase B: Business Profile, Storefront, WhatsApp Engine, E-Way Config & Auth DTOs ---
data class ApiBusinessProfileDto(
    @SerializedName("id") val id: Long = 0L,
    @SerializedName("name") val name: String = "",
    @SerializedName("trade_name") val tradeName: String? = null,
    @SerializedName("gstin") val gstin: String? = null,
    @SerializedName("pan") val pan: String? = null,
    @SerializedName("mobile") val mobile: String? = null,
    @SerializedName("email") val email: String? = null,
    @SerializedName("address") val address: String? = null,
    @SerializedName("state") val state: String? = null,
    @SerializedName("bank_name") val bankName: String? = null,
    @SerializedName("bank_account_no") val bankAccountNo: String? = null,
    @SerializedName("bank_ifsc") val bankIfsc: String? = null,
    @SerializedName("bank_branch") val bankBranch: String? = null,
    @SerializedName("vpa") val vpa: String? = null,
    @SerializedName("invoice_prefix") val invoicePrefix: String? = null,
    @SerializedName("invoice_next_number") val invoiceNextNumber: Long? = null,
    @SerializedName("invoice_padding") val invoicePadding: Int? = null,
    @SerializedName("terms_and_conditions") val termsAndConditions: String? = null,
    @SerializedName("invoice_notes") val invoiceNotes: String? = null,
    @SerializedName("signature_image") val signatureImage: String? = null,
    @SerializedName("logo_image") val logoImage: String? = null,
    @SerializedName("default_credit_period_days") val defaultCreditPeriodDays: Int? = null,
    @SerializedName("settings") val settings: ApiBusinessSettingsDto? = null
)

data class ApiUpdateBusinessProfileRequest(
    @SerializedName("name") val name: String? = null,
    @SerializedName("trade_name") val tradeName: String? = null,
    @SerializedName("gstin") val gstin: String? = null,
    @SerializedName("mobile") val mobile: String? = null,
    @SerializedName("address") val address: String? = null,
    @SerializedName("bank_name") val bankName: String? = null,
    @SerializedName("bank_account_no") val bankAccountNo: String? = null,
    @SerializedName("bank_ifsc") val bankIfsc: String? = null,
    @SerializedName("bank_branch") val bankBranch: String? = null,
    @SerializedName("vpa") val vpa: String? = null,
    @SerializedName("invoice_prefix") val invoicePrefix: String? = null,
    @SerializedName("invoice_next_number") val invoiceNextNumber: Long? = null,
    @SerializedName("invoice_padding") val invoicePadding: Int? = null,
    @SerializedName("terms_and_conditions") val termsAndConditions: String? = null,
    @SerializedName("invoice_notes") val invoiceNotes: String? = null,
    @SerializedName("signature_image") val signatureImage: String? = null,
    @SerializedName("logo_image") val logoImage: String? = null,
    @SerializedName("auto_round_off") val autoRoundOff: Boolean? = null,
    @SerializedName("negative_stock_policy") val negativeStockPolicy: String? = null,
    @SerializedName("settings") val settings: ApiBusinessSettingsDto? = null
)

data class ApiStoreSettingsDto(
    @SerializedName("store_slug") val storeSlug: String? = null,
    @SerializedName("store_enabled") val storeEnabled: Boolean = false,
    @SerializedName("store_banner_url") val storeBannerUrl: String? = null,
    @SerializedName("store_description") val storeDescription: String? = null,
    @SerializedName("store_min_order") val storeMinOrder: Double? = null,
    @SerializedName("store_delivery_terms") val storeDeliveryTerms: String? = null
)

data class ApiEwayConfigDto(
    @SerializedName("enabled") val enabled: Boolean = false,
    @SerializedName("gstin") val gstin: String? = null,
    @SerializedName("username") val username: String? = null,
    @SerializedName("sandbox") val sandbox: Boolean = true
)

data class ApiChangePasswordRequest(
    @SerializedName("currentPassword") val currentPassword: String,
    @SerializedName("newPassword") val newPassword: String
)

// --- Phase C & D: Batches, Serials/IMEI, POS Shifts & Portal Link DTOs ---
@androidx.compose.runtime.Immutable
data class ApiProductBatchDto(
    @SerializedName("id") val id: Long = 0L,
    @SerializedName("product_id") val productId: Long = 0L,
    @SerializedName("batch_number") val batchNumber: String = "",
    @SerializedName("expiry_date") val expiryDate: String? = null,
    @SerializedName("current_quantity") val currentQuantity: Double = 0.0,
    @SerializedName("purchase_price") val purchasePrice: Double = 0.0,
    @SerializedName("sale_price") val salePrice: Double = 0.0
)

@androidx.compose.runtime.Immutable
data class ApiProductSerialDto(
    @SerializedName("id") val id: Long = 0L,
    @SerializedName("product_id") val productId: Long = 0L,
    @SerializedName("serial_number") val serialNumber: String = "",
    @SerializedName("imei_number") val imeiNumber: String? = null,
    @SerializedName("status") val status: String = "in_stock"
)

@androidx.compose.runtime.Immutable
data class ApiPosShiftDto(
    @SerializedName("id") val id: Long = 0L,
    @SerializedName("status") val status: String = "closed",
    @SerializedName("opening_cash") val openingCash: Double = 0.0,
    @SerializedName("closing_cash") val closingCash: Double? = null,
    @SerializedName("expected_cash") val expectedCash: Double? = null,
    @SerializedName("opened_at") val openedAt: String? = null,
    @SerializedName("closed_at") val closedAt: String? = null
)

data class ApiPortalLinkResponse(
    @SerializedName("portal_url") val portalUrl: String? = null,
    @SerializedName("url") val url: String? = null,
    @SerializedName("token") val token: String? = null
)

data class ApiAvailableCreditItemDto(
    @SerializedName("id") val id: Long = 0L,
    @SerializedName("source_type") val sourceType: String = "payment",
    @SerializedName("receipt_number") val receiptNumber: String? = null,
    @SerializedName("credit_note_number") val creditNoteNumber: String? = null,
    @SerializedName("date") val date: String? = null,
    @SerializedName("original_amount") val originalAmount: Double = 0.0,
    @SerializedName("available_amount") val availableAmount: Double = 0.0,
    @SerializedName("reason") val reason: String? = null,
    @SerializedName("payment_mode") val paymentMode: String? = null
)

data class ApiAvailableCreditsResponse(
    @SerializedName("contact_id") val contactId: Long = 0L,
    @SerializedName("unallocated_advance") val unallocatedAdvance: Double = 0.0,
    @SerializedName("open_credit_notes_total") val openCreditNotesTotal: Double = 0.0,
    @SerializedName("total_available_credit") val totalAvailableCredit: Double = 0.0,
    @SerializedName("excess_payments") val excessPayments: List<ApiAvailableCreditItemDto> = emptyList(),
    @SerializedName("open_credit_notes") val openCreditNotes: List<ApiAvailableCreditItemDto> = emptyList()
)

// --- Enterprise Dual-Tier Telemetry & User Activity DTOs ---
data class ApiClientErrorEventDto(
    val requestId: String? = null,
    val businessId: Long? = null,
    val level: String = "error",
    val errorCode: String = "ANDROID_ERROR",
    val message: String,
    val stack: String? = null,
    val clientSource: String = "ANDROID_APK",
    val appVersion: String? = null,
    val originScreen: String? = null,
    val occurredAt: String? = null,
    val deviceInfo: Map<String, Any?>? = null,
    val context: Map<String, Any?>? = null
)

data class ApiClientErrorBatchRequest(
    val events: List<ApiClientErrorEventDto>
)

data class ApiContactActivityDto(
    val id: Long = 0L,
    @SerializedName("entity_type") val entityType: String? = null,
    @SerializedName("entity_id") val entityId: Long? = null,
    @SerializedName("entity_identifier") val entityIdentifier: String? = null,
    @SerializedName("operation_type") val operationType: String? = null,
    val description: String = "",
    val amount: Double = 0.0,
    @SerializedName("user_name") val userName: String? = null,
    @SerializedName("operator_name") val operatorName: String? = null,
    @SerializedName("created_at") val createdAt: String? = null
)

data class ApiContactActivitiesResponse(
    val success: Boolean = true,
    val activities: List<ApiContactActivityDto> = emptyList()
)

data class ApiUserAuditChangeDto(
    val field: String = "",
    val label: String = "",
    val before: String = "",
    val after: String = ""
)

data class ApiUserAuditLogDto(
    val id: Long = 0L,
    val timestamp: String? = null,
    val relativeTime: String? = null,
    val actorName: String = "System",
    val actorRole: String = "staff",
    val module: String = "",
    val moduleLabel: String = "",
    val action: String = "",
    val actionLabel: String = "",
    val entityRef: String? = null,
    val summaryText: String = "",
    val sourceLabel: String = "Web",
    val ipAddress: String? = null,
    val changes: List<ApiUserAuditChangeDto> = emptyList()
)

data class ApiUserAuditLogsResponse(
    val success: Boolean = true,
    val total: Int = 0,
    val logs: List<ApiUserAuditLogDto> = emptyList()
)

// --- Account Deletion DTOs ---
data class ApiDeleteAccountRequest(
    val password: String? = null,
    val otp: String? = null,
    @SerializedName("otpChannel") val otpChannel: String? = null,
    @SerializedName("confirmPhrase") val confirmPhrase: String = "DELETE",
    @SerializedName("confirmDeleteOwnedWorkspacesAndStaff") val confirmDeleteOwnedWorkspacesAndStaff: Boolean = false
)

data class ApiDeleteAccountResponse(
    val success: Boolean = false,
    val deleted: Boolean = false,
    val message: String? = null,
    val error: String? = null,
    val code: String? = null,
    val staffCount: Int? = null,
    val retentionNote: String? = null,
    val ownedWorkspacesDeleted: Int? = null,
    val sharedMembershipsRemoved: Int? = null,
    val gstRecordsArchived: Int? = null
)



