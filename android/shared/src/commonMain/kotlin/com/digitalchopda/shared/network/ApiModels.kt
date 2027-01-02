package com.digitalchopda.shared.network

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNames

// --- Authentication DTOs ---
@Serializable
data class ApiLoginRequest(
    val username: String,
    val password: String?
)

@Serializable
data class ApiUserDto(
    val id: Long,
    val username: String,
    val name: String?,
    val role: String?
)

@Serializable
data class ApiBusinessSettingsDto(
    @SerialName("auto_round_off") val autoRoundOff: Boolean? = true,
    @SerialName("invoice_template") val invoiceTemplate: String? = "spreadsheet",
    @SerialName("quotation_template") val quotationTemplate: String? = null,
    @SerialName("credit_note_template") val creditNoteTemplate: String? = null,
    @SerialName("show_hsn_on_invoice") val showHsnOnInvoice: Boolean? = true,
    @SerialName("show_desc_on_invoice") val showDescOnInvoice: Boolean? = true,
    @SerialName("show_discount_on_invoice") val showDiscountOnInvoice: Boolean? = true,
    @SerialName("show_previous_balance") val showPreviousBalance: Boolean? = false,
    @SerialName("show_mobile_on_invoice") val showMobileOnInvoice: Boolean? = true,
    @SerialName("show_attention_on_invoice") val showAttentionOnInvoice: Boolean? = false,
    @SerialName("show_upi_qr_on_invoice") val showUpiQrOnInvoice: Boolean? = true,
    @SerialName("default_due_days") val defaultDueDays: Int? = 15,
    @SerialName("negative_stock_policy") val negativeStockPolicy: String? = "warn",
    @SerialName("receipt_prefix") val receiptPrefix: String? = "",
    @SerialName("receipt_next_number") val receiptNextNumber: Long? = null,
    @SerialName("invoice_notes") val invoiceNotes: String? = null,
    @SerialName("printer_paper") val printerPaper: String? = "58mm",
    @SerialName("thermal_layout") val thermalLayout: String? = "compact",
    @SerialName("multi_godown_enabled") val multiGodownEnabled: Boolean? = null
)

@Serializable
data class ApiBusinessDto(
    val id: Long,
    val name: String,
    @SerialName("trade_name") val tradeName: String? = null,
    @SerialName("invoice_prefix") val invoicePrefix: String? = null,
    @SerialName("invoice_next_number") val invoiceNextNumber: Long? = null,
    @SerialName("invoice_padding") val invoicePadding: Int? = null,
    val gstin: String? = null,
    val pan: String? = null,
    val mobile: String? = null,
    val phone: String? = null,
    val email: String? = null,
    val address: String? = null,
    @SerialName("city") val city: String? = null,
    @SerialName("pincode") val pincode: String? = null,
    val state: String? = null,
    val status: String? = null,
    @SerialName("user_role") val userRole: String? = null,
    @SerialName("bank_name") val bankName: String? = null,
    @SerialName("bank_account_no") val bankAccountNo: String? = null,
    @SerialName("bank_ifsc") val bankIfsc: String? = null,
    @SerialName("bank_branch") val bankBranch: String? = null,
    @SerialName("whatsapp_bot_enabled") val whatsappBotEnabled: Boolean = false,
    @OptIn(ExperimentalSerializationApi::class) @SerialName("plan") @JsonNames("plan", "plan_tier") val plan: String? = "STARTER",
    @SerialName("subscription_status") val subscriptionStatus: String? = null,
    @SerialName("subscription_expires_at") val subscriptionExpiresAt: String? = null,
    @SerialName("is_expired") val isExpired: Boolean? = null,
    @SerialName("is_suspended") val isSuspended: Boolean? = null,
    val vpa: String? = null,
    @SerialName("terms_and_conditions") val termsAndConditions: String? = null,
    @SerialName("signature_image") val signatureImage: String? = null,
    @SerialName("logo_image") val logoImage: String? = null,
    @SerialName("default_credit_period_days") val defaultCreditPeriodDays: Int? = null,
    val settings: ApiBusinessSettingsDto? = null
)

@Serializable
data class ApiCreateBusinessRequest(
    val name: String,
    @SerialName("trade_name") val tradeName: String? = null,
    val gstin: String? = null,
    val phone: String? = null,
    val mobile: String? = null,
    val address: String? = null,
    @SerialName("invoice_prefix") val invoicePrefix: String? = "INV-"
)

@Serializable
data class ApiUpdateBusinessRequest(
    val name: String? = null,
    @SerialName("trade_name") val tradeName: String? = null,
    val gstin: String? = null,
    val mobile: String? = null,
    val address: String? = null,
    @SerialName("bank_name") val bankName: String? = null,
    @SerialName("bank_account_no") val bankAccountNo: String? = null,
    @SerialName("bank_ifsc") val bankIfsc: String? = null,
    @SerialName("bank_branch") val bankBranch: String? = null,
    @SerialName("whatsapp_bot_enabled") val whatsappBotEnabled: Boolean? = null,
    val vpa: String? = null,
    @SerialName("invoice_prefix") val invoicePrefix: String? = null,
    @SerialName("auto_round_off") val autoRoundOff: Boolean? = null,
    val settings: ApiBusinessSettingsDto? = null
)

@Serializable
data class ApiLoginResponse(
    val token: String?,
    @OptIn(ExperimentalSerializationApi::class) @SerialName("refreshToken") @JsonNames("refreshToken", "refresh_token") val refreshToken: String? = null,
    val user: ApiUserDto?,
    val businesses: List<ApiBusinessDto>?,
    val activeBusiness: ApiBusinessDto?,
    val error: String?
)

@Serializable
data class ApiSendOtpRequest(
    val phone: String
)

@Serializable
data class ApiSendOtpResponse(
    val success: Boolean?,
    val message: String?,
    @SerialName("dev_otp") val devOtp: String? = null
)

@Serializable
data class ApiVerifyOtpRequest(
    val phone: String,
    val otp: String
)

@Serializable
data class ApiSendEmailOtpRequest(
    val email: String,
    val purpose: String = "register",
    val phone: String? = null
)

@Serializable
data class ApiSendEmailOtpResponse(
    val success: Boolean = true,
    val message: String? = null,
    val error: String? = null,
    @SerialName("remainingSeconds") val remainingSeconds: Int? = null,
    @SerialName("debugOtp") val debugOtp: String? = null
)

@Serializable
data class ApiVerifyEmailOtpRequest(
    val email: String,
    val otp: String
)

@Serializable
data class ApiRegisterRequest(
    val name: String,
    @SerialName("businessName") val businessName: String,
    val email: String,
    val phone: String,
    val otp: String,
    val password: String,
    val gstin: String? = null,
    val state: String? = null,
    val address: String? = null
)

@Serializable
data class ApiResetPasswordRequest(
    val email: String,
    val otp: String,
    val newPassword: String
)

// --- Product / Catalog DTOs ---
@Serializable
data class ApiProductDto(
    val id: Long,
    val name: String,
    @SerialName("default_price") val defaultPrice: Double,
    @SerialName("hsn_code") val hsnCode: String?,
    @SerialName("gst_rate") val gstRate: Double?,
    @SerialName("business_id") val businessId: Long?,
    val barcode: String? = null,
    val sku: String? = null,
    val version: Int = 1,
    @OptIn(ExperimentalSerializationApi::class) @SerialName("is_tax_included") @JsonNames("is_tax_included", "is_tax_inclusive", "isTaxIncluded", "isTaxInclusive") val isTaxInclusive: Boolean = false,
    @OptIn(ExperimentalSerializationApi::class) @SerialName("stock_quantity") @JsonNames("stock_quantity", "stockQuantity") val stockQuantity: Double = 0.0,
    @OptIn(ExperimentalSerializationApi::class) @SerialName("min_stock_alert") @JsonNames("min_stock_alert", "minStockAlert") val minStockAlert: Double? = 5.0,
    @OptIn(ExperimentalSerializationApi::class) @SerialName("purchase_price") @JsonNames("purchase_price", "purchasePrice") val purchasePrice: Double? = 0.0,
    @OptIn(ExperimentalSerializationApi::class) @SerialName("primary_image_url") @JsonNames("primary_image_url", "primaryImageUrl") val primaryImageUrl: String? = null,
    @OptIn(ExperimentalSerializationApi::class) @SerialName("wholesale_price") @JsonNames("wholesale_price", "wholesalePrice") val wholesalePrice: Double? = null,
    @OptIn(ExperimentalSerializationApi::class) @SerialName("wholesale_quantity") @JsonNames("wholesale_quantity", "wholesaleQuantity") val wholesaleQuantity: Double? = 0.0,
    @OptIn(ExperimentalSerializationApi::class) @SerialName("batch_number") @JsonNames("batch_number", "batchNumber") val batchNumber: String? = null,
    @OptIn(ExperimentalSerializationApi::class) @SerialName("expiry_date") @JsonNames("expiry_date", "expiryDate") val expiryDate: String? = null,
    @OptIn(ExperimentalSerializationApi::class) @SerialName("show_in_online_store") @JsonNames("show_in_online_store", "showInOnlineStore") val showInOnlineStore: Boolean? = true,
    @OptIn(ExperimentalSerializationApi::class) @SerialName("online_price") @JsonNames("online_price", "onlinePrice") val onlinePrice: Double? = null,
    @SerialName("unit") val unit: String? = null,
    @OptIn(ExperimentalSerializationApi::class) @SerialName("category_id") @JsonNames("category_id", "categoryId") val categoryId: Long? = null,
    @OptIn(ExperimentalSerializationApi::class) @SerialName("category_name") @JsonNames("category_name", "categoryName") val categoryName: String? = null,
    @OptIn(ExperimentalSerializationApi::class) @SerialName("item_type") @JsonNames("item_type", "itemType") val itemType: String? = "product",
    @SerialName("mrp") val mrp: Double? = null,
    @SerialName("description") val description: String? = null,
    @OptIn(ExperimentalSerializationApi::class) @SerialName("alternate_unit") @JsonNames("alternate_unit", "alternateUnit") val alternateUnit: String? = null,
    @OptIn(ExperimentalSerializationApi::class) @SerialName("unit_conversion_rate") @JsonNames("unit_conversion_rate", "unitConversionRate") val unitConversionRate: Double? = null
)

@Serializable
data class ApiCreateProductRequest(
    val name: String,
    @SerialName("default_price") val defaultPrice: Double,
    @SerialName("hsn_code") val hsnCode: String? = null,
    @SerialName("gst_rate") val gstRate: Double = 18.0,
    val barcode: String? = null,
    val sku: String? = null,
    @OptIn(ExperimentalSerializationApi::class) @SerialName("is_tax_included") @JsonNames("is_tax_included", "is_tax_inclusive", "isTaxIncluded", "isTaxInclusive") val isTaxInclusive: Boolean = false,
    @SerialName("stock_quantity") val stockQuantity: Double = 0.0,
    @SerialName("min_stock_alert") val minStockAlert: Double = 5.0,
    @SerialName("purchase_price") val purchasePrice: Double = 0.0,
    @SerialName("primary_image_url") val primaryImageUrl: String? = null,
    @SerialName("wholesale_price") val wholesalePrice: Double? = null,
    @SerialName("wholesale_quantity") val wholesaleQuantity: Double? = null,
    @SerialName("batch_number") val batchNumber: String? = null,
    @SerialName("expiry_date") val expiryDate: String? = null,
    @SerialName("show_in_online_store") val showInOnlineStore: Boolean = true,
    @OptIn(ExperimentalSerializationApi::class) @SerialName("online_price") @JsonNames("online_price", "onlinePrice") val onlinePrice: Double? = null,
    @SerialName("unit") val unit: String = "PCS",
    @SerialName("category_id") val categoryId: Long? = null,
    @SerialName("godown_id") val godownId: Long? = null,
    @SerialName("item_type") val itemType: String = "product",
    @SerialName("mrp") val mrp: Double? = null,
    @SerialName("description") val description: String? = null,
    @SerialName("alternate_unit") val alternateUnit: String? = null,
    @SerialName("unit_conversion_rate") val unitConversionRate: Double? = null
)

// --- Sequence Lease DTOs (Offline Billing Engine) ---
@Serializable
data class ApiLeaseRequest(
    @SerialName("device_id") val deviceId: String,
    @SerialName("requested_block_size") val requestedBlockSize: Int = 200,
    @SerialName("series_mode") val seriesMode: String = "device_subseries"
)

@Serializable
data class ApiLeaseResponse(
    val ok: Boolean? = true,
    val success: Boolean? = true,
    val prefix: String? = "INV-M1-",
    @SerialName("financial_year") val financialYear: String? = "26-27",
    @SerialName("range_start") val rangeStart: Long? = 1L,
    @SerialName("range_end") val rangeEnd: Long? = 200L,
    @SerialName("lease_id") val leaseId: Long? = null,
    @SerialName("series_mode") val seriesMode: String? = "device_subseries",
    @SerialName("device_tag") val deviceTag: String? = "M1",
    val padding: Int? = 4,
    @SerialName("format_style") val formatStyle: String? = "direct"
)

// --- Inventory Rebase & Delta Sync DTOs ---
@Serializable
data class ApiStockSyncDeltaRequest(
    @SerialName("item_id") val itemId: Long,
    @SerialName("delta_quantity") val deltaQuantity: Double,
    @SerialName("base_version") val baseVersion: Int
)

@Serializable
data class ApiStockRebaseResponse(
    val ok: Boolean? = true,
    val success: Boolean? = true,
    @SerialName("item_id") val itemId: Long? = null,
    @SerialName("updated_quantity") val updatedQuantity: Double? = null,
    @SerialName("updated_version") val updatedVersion: Int? = null,
    @SerialName("rebased_cleanly") val rebasedCleanly: Boolean? = true
)

// --- Party / Customer / Contact DTOs ---
@Serializable
data class ApiContactDto(
    val id: Long,
    val name: String?,
    val phone: String? = null,
    val city: String? = null,
    val gstin: String? = null,
    val pan: String? = null,
    val state: String? = null,
    val pincode: String? = null,
    @SerialName("billing_address") val billingAddress: String? = null,
    @SerialName("shipping_name") val shippingName: String? = null,
    @SerialName("shipping_phone") val shippingPhone: String? = null,
    @SerialName("shipping_address") val shippingAddress: String? = null,
    @SerialName("shipping_city") val shippingCity: String? = null,
    @SerialName("shipping_state") val shippingState: String? = null,
    @SerialName("shipping_pincode") val shippingPincode: String? = null,
    @SerialName("gst_treatment") val gstTreatment: String? = null,
    val balance: Double? = null,
    val outstanding: Double? = null,
    @SerialName("party_type") val partyType: String? = "customer",
    @SerialName("party_tag") val partyTag: String? = "Active Party",
    @SerialName("credit_limit") val creditLimit: Double? = 0.0,
    @SerialName("credit_period_days") val creditPeriodDays: Int? = 30,
    @SerialName("overdue_interest_rate") val overdueInterestRate: Double? = 0.0,
    @SerialName("opening_balance") val openingBalance: Double? = 0.0,
    @SerialName("opening_balance_type") val openingBalanceType: String? = "to_receive",
    @SerialName("opening_balance_date") val openingBalanceDate: String? = null,
    val email: String? = null,
    @SerialName("total_sales") val totalSales: Double? = null,
    @SerialName("total_collected") val totalCollected: Double? = null
)

@Serializable
data class ApiCreateContactRequest(
    val name: String,
    val phone: String,
    @SerialName("party_type") val partyType: String = "customer",
    @SerialName("party_tag") val partyTag: String = "Active Party",
    @SerialName("opening_balance") val openingBalance: Double = 0.0,
    @SerialName("opening_balance_type") val openingBalanceType: String = "to_receive",
    @SerialName("opening_balance_date") val openingBalanceDate: String? = null,
    @SerialName("credit_limit") val creditLimit: Double = 0.0,
    @SerialName("credit_period_days") val creditPeriodDays: Int? = null,
    @SerialName("overdue_interest_rate") val overdueInterestRate: Double? = null,
    val gstin: String? = null,
    val pan: String? = null,
    @SerialName("billing_address") val billingAddress: String? = null,
    val city: String? = null,
    val state: String? = null,
    val pincode: String? = null,
    @SerialName("shipping_name") val shippingName: String? = null,
    @SerialName("shipping_phone") val shippingPhone: String? = null,
    @SerialName("shipping_address") val shippingAddress: String? = null,
    @SerialName("shipping_city") val shippingCity: String? = null,
    @SerialName("shipping_state") val shippingState: String? = null,
    @SerialName("shipping_pincode") val shippingPincode: String? = null,
    @SerialName("gst_treatment") val gstTreatment: String? = null,
    @SerialName("email") val email: String? = null,
    @SerialName("client_reference_id") val clientReferenceId: String? = null
)

@Serializable
data class ApiContactAddressDto(
    val id: Long = 0L,
    @SerialName("contact_id") val contactId: Long = 0L,
    @SerialName("address_type") val addressType: String? = "both", // billing | shipping | both
    val label: String? = null,
    @SerialName("attention_name") val attentionName: String? = null,
    val phone: String? = null,
    val address: String? = null,
    val city: String? = null,
    val state: String? = null,
    val pincode: String? = null,
    val gstin: String? = null,
    @SerialName("legal_name") val legalName: String? = null,
    @SerialName("is_default_billing") val isDefaultBilling: Boolean = false,
    @SerialName("is_default_shipping") val isDefaultShipping: Boolean = false
)

@Serializable
data class ApiUpsertContactAddressRequest(
    @SerialName("address_type") val addressType: String = "both",
    val label: String? = null,
    @SerialName("attention_name") val attentionName: String? = null,
    val phone: String? = null,
    val address: String? = null,
    val city: String? = null,
    val state: String? = null,
    val pincode: String? = null,
    val gstin: String? = null,
    @SerialName("legal_name") val legalName: String? = null,
    @SerialName("is_default_billing") val isDefaultBilling: Boolean = false,
    @SerialName("is_default_shipping") val isDefaultShipping: Boolean = false
)

// --- Order / Invoicing DTOs ---
@Serializable
data class ApiOrderItemDto(
    val id: Long? = null,
    @SerialName("order_id") val orderId: Long? = null,
    @SerialName("product_id") val productId: Long? = null,
    @SerialName("product_name") val productName: String,
    val quantity: Double,
    @SerialName("unit_price") val unitPrice: Double,
    @SerialName("gst_rate") val gstRate: Double? = 0.0,
    @SerialName("hsn_code") val hsnCode: String? = null,
    val unit: String? = "PCS",
    @SerialName("batch_id") val batchId: Long? = null,
    @SerialName("discount_mode") val discountMode: String? = null,
    @SerialName("discount_amount") val discountAmount: Double? = 0.0,
    @SerialName("discount_percent") val discountPercent: Double? = 0.0
)

@Serializable
data class ApiOrderItemRequest(
    @SerialName("product_id") val productId: Long? = null,
    @SerialName("product_name") val productName: String,
    val quantity: Double,
    @SerialName("unit_price") val unitPrice: Double,
    @SerialName("gst_rate") val gstRate: Double,
    val rate: Double = unitPrice,
    val unit: String = "PCS",
    @SerialName("hsn_code") val hsnCode: String? = null,
    @SerialName("batch_id") val batchId: Long? = null,
    val barcode: String? = null,
    val sku: String? = null,
    @SerialName("is_tax_included") val isTaxInclusive: Boolean = false,
    @SerialName("discount_mode") val discountMode: String = "percent",
    @SerialName("discount_percent") val discountPercent: Double = 0.0,
    @SerialName("discount_amount") val discountAmount: Double = 0.0
)

// --- Quotation DTOs ---
@Serializable
data class ApiQuotationItemRequest(
    @SerialName("product_id") val productId: Long? = null,
    @SerialName("product_name") val productName: String,
    val quantity: Double,
    val rate: Double,
    @SerialName("gst_rate") val gstRate: Double = 18.0,
    val unit: String = "PCS",
    @SerialName("hsn_code") val hsnCode: String? = null,
    @SerialName("is_tax_included") val isTaxIncluded: Boolean = false,
    @SerialName("discount_mode") val discountMode: String = "percent",
    @SerialName("discount_percent") val discountPercent: Double = 0.0,
    @SerialName("discount_amount") val discountAmount: Double = 0.0
)

@Serializable
data class ApiQuotationRequest(
    @SerialName("contact_id") val contactId: Long? = null,
    val phone: String,
    val name: String,
    val city: String? = null,
    val pincode: String? = null,
    val gstin: String? = null,
    val pan: String? = null,
    @SerialName("billing_address_id") val billingAddressId: Long? = null,
    @SerialName("billing_name") val billingName: String? = null,
    @SerialName("billing_phone") val billingPhone: String? = null,
    @SerialName("billing_address") val billingAddress: String? = null,
    @SerialName("billing_city") val billingCity: String? = null,
    @SerialName("billing_state") val billingState: String? = null,
    @SerialName("billing_pincode") val billingPincode: String? = null,
    @SerialName("billing_gstin") val billingGstin: String? = null,
    @SerialName("shipping_address_id") val shippingAddressId: Long? = null,
    @SerialName("shipping_name") val shippingName: String? = null,
    @SerialName("shipping_phone") val shippingPhone: String? = null,
    @SerialName("shipping_address") val shippingAddress: String? = null,
    @SerialName("shipping_city") val shippingCity: String? = null,
    @SerialName("shipping_state") val shippingState: String? = null,
    @SerialName("shipping_pincode") val shippingPincode: String? = null,
    @SerialName("shipping_gstin") val shippingGstin: String? = null,
    @SerialName("shipping_legal_name") val shippingLegalName: String? = null,
    val state: String? = null,
    @SerialName("place_of_supply") val placeOfSupply: String? = null,
    @SerialName("quotation_date") val quotationDate: String? = null,
    @SerialName("expiry_date") val expiryDate: String? = null,
    val items: List<ApiQuotationItemRequest>,
    @SerialName("terms_and_conditions") val termsAndConditions: String? = null,
    val notes: String? = null,
    @SerialName("doc_type") val docType: String = "quotation",
    @SerialName("quotation_number") val quotationNumber: String? = null,
    @SerialName("proforma_number") val proformaNumber: String? = null,
    @SerialName("godown_id") val godownId: Long? = null,
    @SerialName("discount_type") val discountType: String? = "none",
    @SerialName("discount_mode") val discountMode: String? = "percent",
    @SerialName("discount_value") val discountValue: Double? = 0.0,
    @SerialName("discount_amount") val discountAmount: Double? = 0.0,
    @SerialName("is_discount_before_tax") val isDiscountBeforeTax: Boolean? = true,
    @SerialName("client_reference_id") val clientReferenceId: String? = null
)

@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class ApiQuotationDto(
    val id: Long,
    @SerialName("business_id") val businessId: Long? = null,
    @SerialName("contact_id") val contactId: Long? = null,
    @SerialName("quotation_number") val quotationNumber: String? = null,
    @SerialName("doc_type") val docType: String? = "quotation",
    @SerialName("proforma_number") val proformaNumber: String? = null,
    @SerialName("bill_to_name") val billToName: String? = null,
    @SerialName("bill_to_phone") val billToPhone: String? = null,
    @SerialName("bill_to_mobile") val billToMobile: String? = null,
    @SerialName("bill_to_address") @JsonNames("bill_to_address", "billing_address") val billingAddress: String? = null,
    @SerialName("bill_to_city") @JsonNames("bill_to_city", "billing_city") val billingCity: String? = null,
    @SerialName("bill_to_state") @JsonNames("bill_to_state", "billing_state") val billingState: String? = null,
    @SerialName("bill_to_pincode") @JsonNames("bill_to_pincode", "billing_pincode") val billingPincode: String? = null,
    @SerialName("bill_to_gstin") @JsonNames("bill_to_gstin", "billing_gstin", "gstin") val billingGstin: String? = null,
    @SerialName("billing_address_id") val billingAddressId: Long? = null,
    @SerialName("ship_to_name") @JsonNames("ship_to_name", "shipping_name") val shippingName: String? = null,
    @SerialName("ship_to_phone") @JsonNames("ship_to_phone", "shipping_phone") val shippingPhone: String? = null,
    @SerialName("ship_to_address") @JsonNames("ship_to_address", "shipping_address") val shippingAddress: String? = null,
    @SerialName("ship_to_city") @JsonNames("ship_to_city", "shipping_city") val shippingCity: String? = null,
    @SerialName("ship_to_state") @JsonNames("ship_to_state", "shipping_state") val shippingState: String? = null,
    @SerialName("ship_to_pincode") @JsonNames("ship_to_pincode", "shipping_pincode") val shippingPincode: String? = null,
    @SerialName("ship_to_gstin") @JsonNames("ship_to_gstin", "shipping_gstin") val shippingGstin: String? = null,
    @SerialName("ship_to_legal_name") @JsonNames("ship_to_legal_name", "shipping_legal_name") val shippingLegalName: String? = null,
    @SerialName("shipping_address_id") val shippingAddressId: Long? = null,
    @SerialName("quotation_date") val quotationDate: String? = null,
    @SerialName("expiry_date") @JsonNames("expiry_date", "valid_until") val expiryDate: String? = null,
    @SerialName("subtotal") val subtotal: Double? = null,
    @SerialName("tax_amount") val taxAmount: Double? = null,
    @SerialName("total_amount") val totalAmount: Double? = null,
    val status: String? = null,
    @SerialName("accepted_at") val acceptedAt: String? = null,
    @SerialName("declined_at") val declinedAt: String? = null,
    @SerialName("declined_reason") val declinedReason: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("godown_id") val godownId: Long? = null,
    @SerialName("godown_name") val godownName: String? = null,
    @SerialName("discount_type") val discountType: String? = null,
    @SerialName("discount_mode") val discountMode: String? = null,
    @SerialName("discount_value") val discountValue: Double? = null,
    @SerialName("discount_amount") val discountAmount: Double? = null,
    @SerialName("is_discount_before_tax") val isDiscountBeforeTax: Boolean? = null,
    @SerialName("effective_status") val effectiveStatus: String? = null,
    @SerialName("is_expired") val isExpired: Boolean? = null,
    @SerialName("is_suspended") val isSuspended: Boolean? = null,
    @SerialName("converted_order_id") val convertedOrderId: Long? = null,
    @SerialName("converted_order_number") val convertedOrderNumber: String? = null,
    @SerialName("converted_order_invoice_number") val convertedOrderInvoiceNumber: String? = null,
    @SerialName("converted_order_invoice_date") val convertedOrderInvoiceDate: String? = null,
    @SerialName("converted_order_payment_status") val convertedOrderPaymentStatus: String? = null,
    @SerialName("tax_mode") val taxMode: String? = null,
    @SerialName("place_of_supply") val placeOfSupply: String? = null,
    @SerialName("sent_at") val sentAt: String? = null,
    @SerialName("items") val items: List<ApiQuotationItemRequest>? = emptyList()
)

@Serializable
data class ApiQuotationMutationResponse(
    val ok: Boolean? = null,
    val success: Boolean? = null,
    val quotation: ApiQuotationDto? = null
)

@Serializable
data class ApiCreateOrderRequest(
    val phone: String,
    val name: String,
    val city: String? = null,
    val pincode: String? = null,
    val items: List<ApiOrderItemRequest>,
    @SerialName("payment_status") val paymentStatus: String, // "paid" or "pending"
    @SerialName("payment_method") val paymentMethod: String? = null, // "cash", "upi", "bank"
    @SerialName("paid_amount") val paidAmount: Double? = null,
    @SerialName("create_invoice") val createInvoice: Boolean = true,
    @SerialName("invoice_number") val invoiceNumber: String? = null,
    @SerialName("invoice_date") val invoiceDate: String? = null,
    @SerialName("due_date") val dueDate: String? = null,
    @SerialName("order_ref") val orderRef: String? = null,
    val notes: String? = null,
    val gstin: String? = null,
    val state: String? = null,
    @SerialName("place_of_supply") val placeOfSupply: String? = null,
    @SerialName("tax_mode") val taxMode: String? = null, // "split" or "igst"
    @SerialName("round_off") val roundOff: Double? = null,
    @SerialName("billing_address_id") val billingAddressId: Long? = null,
    @SerialName("billing_name") val billingName: String? = null,
    @SerialName("billing_phone") val billingPhone: String? = null,
    @SerialName("billing_address") val billingAddress: String? = null,
    @SerialName("billing_city") val billingCity: String? = null,
    @SerialName("billing_state") val billingState: String? = null,
    @SerialName("billing_pincode") val billingPincode: String? = null,
    @SerialName("shipping_address_id") val shippingAddressId: Long? = null,
    @SerialName("shipping_name") val shippingName: String? = null,
    @SerialName("shipping_phone") val shippingPhone: String? = null,
    @SerialName("shipping_address") val shippingAddress: String? = null,
    @SerialName("shipping_city") val shippingCity: String? = null,
    @SerialName("shipping_state") val shippingState: String? = null,
    @SerialName("shipping_pincode") val shippingPincode: String? = null,
    @SerialName("shipping_gstin") val shippingGstin: String? = null,
    @SerialName("shipping_legal_name") val shippingLegalName: String? = null,
    @SerialName("client_uuid") val clientUuid: String? = null,
    @SerialName("idempotency_key") val idempotencyKey: String? = null,
    @SerialName("discount_percent") val discountPercent: Double? = 0.0,
    @SerialName("discount_amount") val discountAmount: Double? = 0.0,
    @SerialName("discount_type") val discountType: String? = "none",
    @SerialName("discount_mode") val discountMode: String? = "percent",
    @SerialName("discount_value") val discountValue: Double? = 0.0,
    @SerialName("is_discount_before_tax") val isDiscountBeforeTax: Boolean? = true,
    @SerialName("delivery_address") val deliveryAddress: String? = null,
    @SerialName("invoice_template") val invoiceTemplate: String? = "spreadsheet",
    @SerialName("contact_id") val contactId: Long? = null,
    @SerialName("apply_available_credits") val applyAvailableCredits: Boolean = false,
    @SerialName("client_reference_id") val clientReferenceId: String? = null,
    @SerialName("godown_id") val godownId: Long? = null,
    @SerialName("void_payment_ids") val voidPaymentIds: List<Long>? = null,
    @SerialName("voice_session_id") val voiceSessionId: String? = null
)

@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class ApiOrderDto(
    val id: Long,
    @SerialName("contact_id") val contactId: Long? = null,
    @SerialName("order_number") val orderNumber: String?,
    @SerialName("invoice_number") val invoiceNumber: String?,
    @SerialName("grand_total") val grandTotal: Double?,
    @SerialName("total_amount") val totalAmount: Double? = null,
    @SerialName("tax_amount") val taxAmount: Double? = null,
    @SerialName("tax_mode") val taxMode: String? = null,
    @SerialName("round_off") val roundOff: Double? = null,
    @SerialName("payment_status") val paymentStatus: String?,
    @SerialName("payment_method") val paymentMethod: String? = null,
    @SerialName("customer_name") val customerName: String? = null,
    @SerialName("name") val name: String? = null,
    @SerialName("customer_phone") val customerPhone: String? = null,
    @SerialName("phone") val phone: String? = null,
    val gstin: String? = null,
    val state: String? = null,
    val city: String? = null,
    val pincode: String? = null,
    @SerialName("items_summary") val itemsSummary: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("invoice_date") val invoiceDate: String? = null,
    @SerialName("due_date") val dueDate: String? = null,
    @SerialName("order_ref") val orderRef: String? = null,
    @SerialName("business_id") val businessId: Long? = null,
    @SerialName("received_amount") val receivedAmount: Double? = null,
    @SerialName("credited_amount") val creditedAmount: Double? = null,
    @SerialName("balance_due") val balanceDue: Double? = null,
    @SerialName("fulfillment_status") val fulfillmentStatus: String? = "not_ready",
    @SerialName("billing_address_id") val billingAddressId: Long? = null,
    @SerialName("billing_name") val billingName: String? = null,
    @SerialName("billing_phone") val billingPhone: String? = null,
    @SerialName("billing_address") val billingAddress: String? = null,
    @SerialName("billing_city") val billingCity: String? = null,
    @SerialName("billing_state") val billingState: String? = null,
    @SerialName("billing_pincode") val billingPincode: String? = null,
    @SerialName("shipping_address_id") val shippingAddressId: Long? = null,
    @SerialName("shipping_name") val shippingName: String? = null,
    @SerialName("shipping_phone") val shippingPhone: String? = null,
    @SerialName("shipping_address") @JsonNames("shipping_address", "delivery_address") val deliveryAddress: String? = null,
    @SerialName("shipping_city") val shippingCity: String? = null,
    @SerialName("shipping_state") val shippingState: String? = null,
    @SerialName("shipping_pincode") val shippingPincode: String? = null,
    @SerialName("shipping_gstin") val shippingGstin: String? = null,
    @SerialName("shipping_legal_name") val shippingLegalName: String? = null,
    @SerialName("eway_bill_no") val ewayBillNo: String? = null,
    @SerialName("eway_status") val ewayStatus: String? = null,
    @SerialName("invoice_template") val invoiceTemplate: String? = "spreadsheet",
    @SerialName("discount_type") val discountType: String? = null,
    @SerialName("discount_mode") val discountMode: String? = null,
    @SerialName("discount_value") val discountValue: Double? = null,
    @SerialName("discount_amount") val discountAmount: Double? = null,
    @SerialName("is_discount_before_tax") val isDiscountBeforeTax: Boolean? = null,
    @SerialName("items_subtotal") val itemsSubtotal: Double? = null,
    @SerialName("godown_id") val godownId: Long? = null,
    @SerialName("godown_name") val godownName: String? = null,
    @SerialName("items") val items: List<ApiOrderItemDto>? = emptyList()
)

@Serializable
data class ApiConvertQuotationRequest(
    @SerialName("payment_status") val paymentStatus: String? = null,
    @SerialName("payment_method") val paymentMethod: String? = null,
    @SerialName("invoice_number") val invoiceNumber: String? = null,
    @SerialName("notes") val notes: String? = null,
    @SerialName("billing_state") val billingState: String? = null,
    @SerialName("billing_gstin") val billingGstin: String? = null,
    @SerialName("place_of_supply") val placeOfSupply: String? = null
)

@Serializable
data class ApiConvertQuotationResponse(
    val success: Boolean = false,
    val message: String? = null,
    val order: ApiOrderDto? = null,
    val quotation: ApiQuotationDto? = null
)

@Serializable
data class ApiNextNumberResponse(
    val prefix: String? = null,
    val nextNumber: Long = 1L,
    val padding: Int = 4,
    val suggestedNumber: String = ""
)

@Serializable
data class ApiCreditSummaryResponse(
    @SerialName("total_outstanding") val totalOutstanding: Double?,
    @SerialName("total_customers") val totalCustomers: Int?
)

fun normalizeServerPaymentMode(mode: String?): String = when (mode?.trim()?.lowercase()) {
    "bank", "bank_transfer", "neft", "rtgs", "imps", "bank transfer", "net banking" -> "bank_transfer"
    "upi" -> "upi"
    "cheque" -> "cheque"
    "card" -> "card"
    else -> "cash"
}

// --- Payment-In / Credit Ledger DTOs ---
@Serializable
data class ApiPaymentAllocationItemDto(
    @SerialName("order_id") val orderId: Long,
    val amount: Double,
    @SerialName("discount_amount") val discountAmount: Double? = 0.0,
    @SerialName("tds_amount") val tdsAmount: Double? = 0.0,
    val notes: String? = null
)

@Serializable
data class ApiPurchaseAllocationItemDto(
    @SerialName("purchase_id") val purchaseId: Long,
    val amount: Double,
    @SerialName("discount_amount") val discountAmount: Double? = 0.0,
    @SerialName("tds_amount") val tdsAmount: Double? = 0.0,
    val notes: String? = null
)

@Serializable
data class ApiPaymentOutRequest(
    @SerialName("contact_id") val contactId: Long? = null,
    val phone: String? = null,
    val name: String? = null,
    val amount: Double,
    @SerialName("payment_mode") val paymentMode: String = "bank_transfer",
    @SerialName("purchase_id") val purchaseId: Long? = null,
    @SerialName("treasury_account_id") val treasuryAccountId: Long? = null,
    @SerialName("reference_no") val referenceNo: String? = null,
    val notes: String? = null,
    @SerialName("paid_at") val paidAt: String? = null,
    @SerialName("client_reference_id") val clientReferenceId: String? = null,
    @SerialName("allocations") val allocations: List<ApiPurchaseAllocationItemDto>? = null
)

@Serializable
data class ApiPaymentOutResponse(
    val id: Long? = null,
    val amount: Double? = null,
    @SerialName("receipt_number") val receiptNumber: String? = null,
    @SerialName("voucher_number") val voucherNumber: String? = null,
    @SerialName("contact_id") val contactId: Long? = null,
    @SerialName("purchase_id") val purchaseId: Long? = null,
    @SerialName("payment_mode") val paymentMode: String? = null,
    @SerialName("paid_at") val paidAt: String? = null,
    val notes: String? = null
)

@Serializable
data class ApiPaymentInRequest(
    @SerialName("contact_id") val contactId: Long? = null,
    val phone: String? = null,
    val name: String? = null,
    val amount: Double,
    @SerialName("payment_mode") val paymentMode: String = "cash", // "cash", "upi", "bank"
    @SerialName("order_id") val orderId: Long? = null,
    val notes: String? = null,
    @SerialName("paid_at") val paidAt: String? = null,
    @SerialName("reference_no") val referenceNo: String? = null,
    @SerialName("discount_amount") val discountAmount: Double? = null,
    @SerialName("tds_amount") val tdsAmount: Double? = null,
    @SerialName("client_reference_id") val clientReferenceId: String? = null,
    @SerialName("allocations") val allocations: List<ApiPaymentAllocationItemDto>? = null,
    @SerialName("receipt_number") val receiptNumber: String? = null,
    @SerialName("treasury_account_id") val treasuryAccountId: Long? = null,
    @SerialName("send_whatsapp") val sendWhatsApp: Boolean? = null
)

@Serializable
data class ApiNextReceiptNumberResponse(
    @SerialName("receiptNumber") val receiptNumber: String? = null,
    @SerialName("receipt_number") val receiptNumberSnake: String? = null
) {
    val resolvedNumber: String
        get() = receiptNumber?.takeIf { it.isNotBlank() }
            ?: receiptNumberSnake?.takeIf { it.isNotBlank() }
            ?: ""
}

// --- Order Impact / Deletion Interlock DTOs ---
@Serializable
data class ApiOrderImpactPaymentDto(
    @SerialName("allocation_id") val allocationId: Long? = null,
    @SerialName("payment_id") val paymentId: Long,
    @SerialName("receipt_number") val receiptNumber: String? = null,
    @SerialName("allocated_amount") val allocatedAmount: Double = 0.0,
    @SerialName("discount_amount") val discountAmount: Double = 0.0,
    @SerialName("tds_amount") val tdsAmount: Double = 0.0,
    @SerialName("total_settled_amount") val totalSettledAmount: Double = 0.0,
    @SerialName("total_payment_amount") val totalPaymentAmount: Double = 0.0,
    @SerialName("unallocated_amount") val unallocatedAmount: Double = 0.0,
    @SerialName("payment_mode") val paymentMode: String? = null,
    @SerialName("paid_at") val paidAt: String? = null,
    @SerialName("reference_no") val referenceNo: String? = null,
    val notes: String? = null
)

@Serializable
data class ApiOrderImpactCreditNoteDto(
    val id: Long,
    @SerialName("credit_note_number") val creditNoteNumber: String? = null,
    val amount: Double = 0.0,
    @SerialName("total_amount") val totalAmount: Double = 0.0,
    @SerialName("credit_note_date") val creditNoteDate: String? = null,
    val reason: String? = null,
    val notes: String? = null
)

@Serializable
data class ApiOrderImpactResponse(
    @SerialName("order_id") val orderId: Long? = null,
    @SerialName("invoice_number") val invoiceNumber: String? = null,
    @SerialName("can_delete") val canDelete: Boolean = true,
    @SerialName("has_credit_notes") val hasCreditNotes: Boolean = false,
    @SerialName("has_payments") val hasPayments: Boolean = false,
    val payments: List<ApiOrderImpactPaymentDto> = emptyList(),
    @SerialName("credit_notes") val creditNotes: List<ApiOrderImpactCreditNoteDto> = emptyList()
)

// --- Payment Detail & Two-Tier Delete Impact DTOs ---
@Serializable
data class ApiPaymentAllocationDetailDto(
    @SerialName("allocation_id") val allocationId: Long? = null,
    @SerialName("order_id") val orderId: Long,
    @SerialName("invoice_number") val invoiceNumber: String? = null,
    @SerialName("invoice_date") val invoiceDate: String? = null,
    @SerialName("invoice_payment_status") val invoicePaymentStatus: String? = null,
    @SerialName("grand_total") val grandTotal: Double = 0.0,
    @SerialName("allocated_amount") val allocatedAmount: Double = 0.0,
    @SerialName("discount_amount") val discountAmount: Double = 0.0,
    @SerialName("tds_amount") val tdsAmount: Double = 0.0,
    @SerialName("total_settled_amount") val totalSettledAmount: Double = 0.0,
    @SerialName("allocated_at") val allocatedAt: String? = null
)

@Serializable
data class ApiPaymentDetailResponse(
    val payment: ApiPaymentDto,
    val allocations: List<ApiPaymentAllocationDetailDto> = emptyList(),
    val closingBalance: Double? = null
)

@Serializable
data class ApiPaymentImpactPaymentDto(
    val id: Long,
    @SerialName("receipt_number") val receiptNumber: String? = null,
    val amount: Double = 0.0,
    @SerialName("unallocated_amount") val unallocatedAmount: Double = 0.0,
    @SerialName("payment_mode") val paymentMode: String? = null,
    @SerialName("reference_no") val referenceNo: String? = null,
    @SerialName("paid_at") val paidAt: String? = null,
    val notes: String? = null,
    val direction: String? = null,
    @SerialName("payment_type") val paymentType: String? = null
)

@Serializable
data class ApiPaymentImpactPartyDto(
    val id: Long? = null,
    val name: String? = null,
    val phone: String? = null,
    @SerialName("party_type") val partyType: String? = null,
    @SerialName("current_balance") val currentBalance: Double = 0.0,
    @SerialName("projected_balance") val projectedBalance: Double = 0.0,
    @SerialName("balance_change") val balanceChange: Double = 0.0
)

@Serializable
data class ApiPaymentImpactInvoiceDto(
    @SerialName("order_id") val orderId: Long,
    @SerialName("invoice_number") val invoiceNumber: String? = null,
    @SerialName("invoice_date") val invoiceDate: String? = null,
    @SerialName("grand_total") val grandTotal: Double = 0.0,
    @SerialName("allocated_amount") val allocatedAmount: Double = 0.0,
    @SerialName("discount_amount") val discountAmount: Double = 0.0,
    @SerialName("tds_amount") val tdsAmount: Double = 0.0,
    @SerialName("total_settled_amount") val totalSettledAmount: Double = 0.0,
    @SerialName("current_balance_due") val currentBalanceDue: Double = 0.0,
    @SerialName("projected_balance_due") val projectedBalanceDue: Double = 0.0,
    @SerialName("current_payment_status") val currentPaymentStatus: String? = null,
    @SerialName("projected_payment_status") val projectedPaymentStatus: String? = null
)

@Serializable
data class ApiPaymentImpactPurchaseDto(
    @SerialName("purchase_id") val purchaseId: Long,
    @SerialName("bill_number") val billNumber: String? = null,
    @SerialName("bill_date") val billDate: String? = null,
    @SerialName("total_amount") val totalAmount: Double = 0.0,
    @SerialName("allocated_amount") val allocatedAmount: Double = 0.0,
    @SerialName("total_settled_amount") val totalSettledAmount: Double = 0.0,
    @SerialName("current_paid_amount") val currentPaidAmount: Double = 0.0,
    @SerialName("projected_paid_amount") val projectedPaidAmount: Double = 0.0,
    @SerialName("current_balance_due") val currentBalanceDue: Double = 0.0,
    @SerialName("projected_balance_due") val projectedBalanceDue: Double = 0.0,
    @SerialName("current_payment_status") val currentPaymentStatus: String? = null,
    @SerialName("projected_payment_status") val projectedPaymentStatus: String? = null
)

@Serializable
data class ApiPaymentImpactResponse(
    val success: Boolean = true,
    val payment: ApiPaymentImpactPaymentDto? = null,
    val party: ApiPaymentImpactPartyDto? = null,
    @SerialName("summary_type") val summaryType: String? = null,
    @SerialName("affected_invoices") val affectedInvoices: List<ApiPaymentImpactInvoiceDto> = emptyList(),
    @SerialName("affected_purchases") val affectedPurchases: List<ApiPaymentImpactPurchaseDto> = emptyList(),
    @SerialName("total_settled_amount") val totalSettledAmount: Double = 0.0,
    @SerialName("unallocated_advance") val unallocatedAdvance: Double = 0.0
)

@Serializable
data class ApiPaymentInResponse(
    val id: Long?,
    val amount: Double?,
    @SerialName("receipt_number") val receiptNumber: String?,
    @SerialName("contact_id") val contactId: Long?,
    @SerialName("order_id") val orderId: Long?,
    @SerialName("payment_mode") val paymentMode: String?,
    @SerialName("paid_at") val paidAt: String?,
    val notes: String?
)

@Serializable
data class ApiPaymentAllocationDto(
    val id: Long? = null,
    @SerialName("payment_id") val paymentId: Long? = null,
    @SerialName("document_type") val documentType: String? = null,
    @SerialName("order_id") val orderId: Long? = null,
    @SerialName("purchase_id") val purchaseId: Long? = null,
    @SerialName("invoice_number") val invoiceNumber: String? = null,
    @SerialName("purchase_number") val purchaseNumber: String? = null,
    @SerialName("allocated_amount") val allocatedAmount: Double? = null,
    @SerialName("discount_amount") val discountAmount: Double? = null,
    @SerialName("tds_amount") val tdsAmount: Double? = null,
    @SerialName("total_settled_amount") val totalSettledAmount: Double? = null,
    @SerialName("allocated_at") val allocatedAt: String? = null,
    val notes: String? = null
)

@Serializable
data class ApiPaymentDto(
    val id: Long,
    @SerialName("business_id") val businessId: Long? = null,
    @SerialName("contact_id") val contactId: Long? = null,
    @SerialName("customer_name") val customerName: String? = null,
    @SerialName("customer_phone") val customerPhone: String? = null,
    @SerialName("order_id") val orderId: Long? = null,
    @SerialName("purchase_id") val purchaseId: Long? = null,
    @SerialName("unallocated_amount") val unallocatedAmount: Double? = null,
    @SerialName("invoice_number") val invoiceNumber: String? = null,
    val amount: Double = 0.0,
    val direction: String = "in",
    @SerialName("payment_mode") val paymentMode: String? = "cash",
    @SerialName("receipt_number") val receiptNumber: String? = null,
    val notes: String? = null,
    @SerialName("paid_at") val paidAt: String? = null,
    @SerialName("client_reference_id") val clientReferenceId: String? = null,
    @SerialName("is_settlement") val isSettlement: Boolean? = false,
    @SerialName("is_void") val isVoid: Boolean? = false,
    @SerialName("supplier_name") val supplierName: String? = null,
    @SerialName("supplier_phone") val supplierPhone: String? = null,
    @SerialName("purchase_number") val purchaseNumber: String? = null,
    @SerialName("allocated_invoices") val allocatedInvoices: String? = null,
    @SerialName("allocated_bills") val allocatedBills: String? = null,
    @SerialName("reference_no") val referenceNo: String? = null,
    @SerialName("treasury_account_id") val treasuryAccountId: Long? = null,
    @SerialName("tds_amount") val tdsAmount: Double? = null,
    val allocations: List<ApiPaymentAllocationDto>? = null
)

@Serializable
data class ApiLedgerAllocationBreakdownDto(
    val type: String? = null, // "allocation", "excess", "remaining"
    @SerialName("allocation_id") val allocationId: Long? = null,
    @SerialName("order_id") val orderId: Long? = null,
    @SerialName("purchase_id") val purchaseId: Long? = null,
    @SerialName("invoice_number") val invoiceNumber: String? = null,
    val amount: Double? = null,
    @SerialName("applied_date") val appliedDate: String? = null,
    val label: String? = null
)

@Serializable
data class ApiLedgerEntryDto(
    val id: String?,
    val type: String?, // "order", "payment", "credit_note", "opening_balance"
    val date: String?,
    val reference: String?,
    @SerialName("sr_no") val srNo: String? = null,
    val description: String?,
    @SerialName("particulars") val particulars: String? = null,
    @SerialName("voucher") val voucher: String? = null,
    @SerialName("payment_mode") val paymentMode: String? = null,
    @SerialName("due_date_label") val dueDateLabel: String? = null,
    @SerialName("allocations_breakdown") val allocationsBreakdown: List<ApiLedgerAllocationBreakdownDto>? = null,
    val debit: Double?, // You Gave
    val credit: Double?, // You Got
    val balance: Double?,
    @SerialName("running_balance") val runningBalance: Double? = null,
    val status: String? = null
)

@Serializable
data class ApiCustomerLedgerResponse(
    val customer: ApiContactDto?,
    val entries: List<ApiLedgerEntryDto>?,
    @SerialName("total_debit") val totalDebit: Double?,
    @SerialName("total_credit") val totalCredit: Double?,
    @SerialName("net_balance") val netBalance: Double?,
    @SerialName("total_count") val totalCount: Int? = null,
    @SerialName("has_more") val hasMore: Boolean? = null,
    val limit: Int? = null,
    val offset: Int? = null
)

// --- WhatsApp Dispatch Response ---
@Serializable
data class ApiSendWhatsAppResponse(
    val ok: Boolean? = null,
    val sentViaWeb: Boolean? = null,
    val queued: Boolean? = null,
    val notConnected: Boolean? = null,
    val whatsappUrl: String? = null,
    val webError: String? = null,
    val jobId: String? = null,
    val message: String? = null,
    val status: String? = null,
    val error: String? = null
)

// --- Credit Note / Sales Return DTOs ---
@Serializable
data class ApiCreditNoteItemDto(
    val id: Long? = null,
    @SerialName("product_id") val productId: Long? = null,
    @SerialName("product_name") val productName: String,
    val quantity: Double,
    @SerialName("remaining_returnable_quantity") val remainingReturnableQuantity: Double? = null,
    @SerialName("billed_quantity") val billedQuantity: Double? = null,
    @SerialName("already_returned_quantity") val alreadyReturnedQuantity: Double? = null,
    @SerialName("unit_price") val unitPrice: Double,
    @SerialName("gst_rate") val gstRate: Double? = 0.0,
    @SerialName("hsn_code") val hsnCode: String? = null
)

@Serializable
data class ApiReturnableItemsResponse(
    @SerialName("is_fully_returned") val isFullyReturned: Boolean = false,
    @SerialName("total_billed_qty") val totalBilledQty: Double = 0.0,
    @SerialName("total_returned_qty") val totalReturnedQty: Double = 0.0,
    val items: List<ApiCreditNoteItemDto> = emptyList()
)

@Serializable
data class ApiCreditNoteAllocationDto(
    @SerialName("allocation_id") val allocationId: Long = 0L,
    @SerialName("credit_note_id") val creditNoteId: Long = 0L,
    @SerialName("order_id") val orderId: Long = 0L,
    @SerialName("applied_amount") val appliedAmount: Double = 0.0,
    @SerialName("applied_date") val appliedDate: String? = null,
    val notes: String? = null,
    @SerialName("invoice_number") val invoiceNumber: String? = null,
    @SerialName("order_number") val orderNumber: String? = null,
    @SerialName("invoice_date") val invoiceDate: String? = null
)

@Serializable
data class ApiCreditNoteImpactItemDto(
    val id: Long = 0L,
    @SerialName("product_id") val productId: Long? = null,
    @SerialName("product_name") val productName: String = "",
    val quantity: Double = 0.0,
    @SerialName("unit_price") val unitPrice: Double = 0.0,
    @SerialName("gst_rate") val gstRate: Double = 0.0,
    val total: Double = 0.0
)

@Serializable
data class ApiCreditNoteDto(
    val id: Long,
    @SerialName("business_id") val businessId: Long? = null,
    @SerialName("credit_note_number") val creditNoteNumber: String,
    @SerialName("order_id") val orderId: Long? = null,
    @SerialName("contact_id") val contactId: Long? = null,
    @SerialName("contact_name") val contactName: String? = null,
    @SerialName("contact_phone") val contactPhone: String? = null,
    @SerialName("credit_note_date") val creditNoteDate: String? = null,
    @SerialName("original_invoice_no") val originalInvoiceNo: String? = null,
    val reason: String? = null,
    val notes: String? = null,
    val subtotal: Double? = 0.0,
    @SerialName("tax_amount") val taxAmount: Double? = 0.0,
    @SerialName("total_amount") val totalAmount: Double? = 0.0,
    @SerialName("items_summary") val itemsSummary: String? = null,
    @SerialName("is_applied") val isApplied: Boolean? = true,
    @SerialName("status") val status: String? = null,
    @SerialName("applied_amount") val appliedAmount: Double? = null,
    @SerialName("refunded_amount") val refundedAmount: Double? = null,
    @SerialName("remaining_credit") val remainingCredit: Double? = null,
    @SerialName("godown_id") val godownId: Long? = null,
    @SerialName("godown_name") val godownName: String? = null,
    @SerialName("allocations") val allocations: List<ApiCreditNoteAllocationDto> = emptyList(),
    @SerialName("items") val items: List<ApiCreditNoteImpactItemDto> = emptyList(),
    @SerialName("refund_payments") val refundPayments: List<ApiOrderImpactPaymentDto> = emptyList(),
    @SerialName("discount_type") val discountType: String? = null,
    @SerialName("discount_mode") val discountMode: String? = null,
    @SerialName("discount_value") val discountValue: Double? = null,
    @SerialName("discount_amount") val discountAmount: Double? = null,
    @SerialName("is_discount_before_tax") val isDiscountBeforeTax: Boolean? = null,
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class ApiCreateCreditNoteRequest(
    @SerialName("contact_id") val contactId: Long,
    @SerialName("order_id") val orderId: Long? = null,
    @SerialName("credit_note_number") val creditNoteNumber: String? = null,
    @SerialName("credit_note_date") val creditNoteDate: String? = null,
    val reason: String = "Sales Return",
    val notes: String? = null,
    val items: List<ApiCreditNoteItemDto>,
    @SerialName("client_reference_id") val clientReferenceId: String? = null,
    @SerialName("godown_id") val godownId: Long? = null
)

// --- Direct Khata Transaction DTOs ---
@Serializable
data class ApiCreateKhataTransactionRequest(
    @SerialName("contact_id") val contactId: Long,
    @SerialName("entry_type") val entryType: String, // "debit" or "credit"
    val amount: Double,
    @SerialName("transaction_date") val transactionDate: String? = null,
    val particulars: String? = null,
    @SerialName("payment_mode") val paymentMode: String? = "cash",
    @SerialName("reference_no") val referenceNo: String? = null,
    val notes: String? = null,
    @SerialName("client_reference_id") val clientReferenceId: String? = null
)

@Serializable
data class ApiKhataTransactionDto(
    val id: Long,
    @SerialName("business_id") val businessId: Long?,
    @SerialName("contact_id") val contactId: Long,
    @SerialName("entry_type") val entryType: String,
    val amount: Double,
    @SerialName("transaction_date") val transactionDate: String?,
    val particulars: String?,
    @SerialName("payment_mode") val paymentMode: String?,
    @SerialName("reference_no") val referenceNo: String?,
    val notes: String?,
    @SerialName("client_reference_id") val clientReferenceId: String?
)

// --- Dashboard & Product Diagnostic DTOs ---
@Serializable
data class ApiDashboardSummaryResponse(
    @SerialName("totalParties") val totalParties: Int = 0,
    @SerialName("customersCount") val customersCount: Int = 0,
    @SerialName("suppliersCount") val suppliersCount: Int = 0,
    @SerialName("totalReceivable") val totalReceivable: Double = 0.0,
    @SerialName("totalPayable") val totalPayable: Double = 0.0,
    @SerialName("receivablePartiesCount") val receivablePartiesCount: Int? = 0,
    @SerialName("payablePartiesCount") val payablePartiesCount: Int? = 0,
    @SerialName("netOutstanding") val netOutstanding: Double = 0.0,
    @SerialName("dueToday") val dueToday: Int = 0,
    @SerialName("overdue") val overdue: Int = 0,
    @SerialName("totalCollected") val totalCollected: Double? = null,
    @SerialName("todaySales") val todaySales: Double? = null,
    @SerialName("totalInvoices") val totalInvoices: Int? = null,
    @SerialName("lowStockCount") val lowStockCount: Int? = null,
    @SerialName("multiGodownEnabled") val multiGodownEnabled: Boolean? = null,
    @SerialName("branchHiddenLowStockCount") val branchHiddenLowStockCount: Int? = null,
    @SerialName("stockDriftCount") val stockDriftCount: Int? = null
)

@Serializable
data class ApiDashboardAnalyticsResponse(
    @SerialName("period") val period: String? = "30d",
    @SerialName("series") val series: List<ApiAnalyticsSeriesPoint>? = emptyList(),
    @SerialName("totals") val totals: ApiAnalyticsTotals? = null,
    @SerialName("topCustomer") val topCustomer: ApiTopCustomerDto? = null,
    @SerialName("topCustomers") val topCustomers: List<ApiTopCustomerDto>? = emptyList(),
    @SerialName("topDebtor") val topDebtor: ApiTopDebtorDto? = null,
    @SerialName("topDebtors") val topDebtors: List<ApiTopDebtorDto>? = emptyList(),
    @SerialName("topProduct") val topProduct: ApiTopProductDto? = null,
    @SerialName("topProducts") val topProducts: List<ApiTopProductDto>? = emptyList(),
    @SerialName("lowStockItems") val lowStockItems: List<ApiLowStockItemDto>? = emptyList(),
    @SerialName("lowStockCount") val lowStockCount: Int? = null,
    @SerialName("overdueCount") val overdueCount: Int? = null,
    @SerialName("recentUrgentFollowups") val recentUrgentFollowups: List<ApiUrgentFollowupDto>? = emptyList()
)

@Serializable
data class ApiAnalyticsSeriesPoint(
    @SerialName("date") val date: String? = null,
    @SerialName("label") val label: String? = null,
    @SerialName("billed") val billed: Double = 0.0,
    @SerialName("collected") val collected: Double = 0.0,
    @SerialName("invoicesCount") val invoicesCount: Int = 0
)

@Serializable
data class ApiAnalyticsTotals(
    @SerialName("totalBilled") val totalBilled: Double = 0.0,
    @SerialName("totalCollected") val totalCollected: Double = 0.0,
    @SerialName("totalInvoices") val totalInvoices: Int = 0,
    @SerialName("averageOrderValue") val averageOrderValue: Double = 0.0,
    @SerialName("collectionEfficiency") val collectionEfficiency: Double = 86.4
)

@Serializable
data class ApiTopCustomerDto(
    @SerialName("contactId") val contactId: Long? = null,
    @SerialName("name") val name: String? = null,
    @SerialName("phone") val phone: String? = null,
    @SerialName("city") val city: String? = null,
    @SerialName("totalPaid") val totalPaid: Double = 0.0,
    @SerialName("paymentsCount") val paymentsCount: Int = 0,
    @SerialName("revenueShare") val revenueShare: Double = 0.0
)

@Serializable
data class ApiTopDebtorDto(
    @SerialName("contactId") val contactId: Long? = null,
    @SerialName("name") val name: String? = null,
    @SerialName("phone") val phone: String? = null,
    @SerialName("city") val city: String? = null,
    @SerialName("balanceDue") val balanceDue: Double = 0.0,
    @SerialName("daysPending") val daysPending: Int = 0,
    @SerialName("daysPastDue") val daysPastDue: Int? = null
)

@Serializable
data class ApiTopProductDto(
    @SerialName("productId") val productId: Long? = null,
    @SerialName("productName") val productName: String? = null,
    @SerialName("sku") val sku: String? = null,
    @SerialName("unit") val unit: String? = null,
    @SerialName("unitsSold") val unitsSold: Double = 0.0,
    @SerialName("totalRevenue") val totalRevenue: Double = 0.0,
    @SerialName("currentStock") val currentStock: Double = 0.0,
    @SerialName("minStockAlert") val minStockAlert: Double = 0.0,
    @SerialName("stockStatus") val stockStatus: String? = null
)

@Serializable
data class ApiLowStockItemDto(
    @SerialName("id") val id: Long? = null,
    @SerialName("name") val name: String? = null,
    @SerialName("sku") val sku: String? = null,
    @SerialName("stockQuantity") val stockQuantity: Double = 0.0,
    @SerialName("minStockAlert") val minStockAlert: Double = 0.0,
    @SerialName("defaultPrice") val defaultPrice: Double = 0.0
)

@Serializable
data class ApiUrgentFollowupDto(
    @SerialName("id") val id: Long? = null,
    @SerialName("invoiceNumber") val invoiceNumber: String? = null,
    @SerialName("customerName") val customerName: String? = null,
    @SerialName("customerPhone") val customerPhone: String? = null,
    @SerialName("balanceDue") val balanceDue: Double = 0.0,
    @SerialName("daysPending") val daysPending: Int = 0
)

@Serializable
data class ApiOrdersSummaryResponse(
    @SerialName("paymentPending") val paymentPending: Int = 0,
    @SerialName("readyToDispatch") val readyToDispatch: Int = 0,
    @SerialName("notDispatched") val notDispatched: Int = 0,
    @SerialName("dispatched") val dispatched: Int = 0,
    @SerialName("delivered") val delivered: Int = 0,
    @SerialName("totalOrders") val totalOrders: Int = 0,
    @SerialName("pendingAmount") val pendingAmount: Double = 0.0
)

@Serializable
data class ApiOrdersStatsResponse(
    @SerialName("totalCount") val totalCount: Int = 0,
    @SerialName("pendingCount") val pendingCount: Int = 0,
    @SerialName("unpaidCount") val unpaidCount: Int = 0,
    @SerialName("partiallyPaidCount") val partiallyPaidCount: Int = 0,
    @SerialName("paidCount") val paidCount: Int = 0,
    @SerialName("totalRevenue") val totalRevenue: Double = 0.0,
    @SerialName("totalTax") val totalTax: Double = 0.0,
    @SerialName("paidAmount") val paidAmount: Double = 0.0,
    @SerialName("pendingAmount") val pendingAmount: Double = 0.0,
    @SerialName("partiallyPaidAmount") val partiallyPaidAmount: Double = 0.0
)

@Serializable
data class ApiProductsSummaryResponse(
    @SerialName("total_products") val totalProducts: Int = 0,
    @SerialName("product_count") val productCount: Int = 0,
    @SerialName("service_count") val serviceCount: Int = 0,
    @SerialName("total_stock_units") val totalStockUnits: Double = 0.0,
    @SerialName("total_retail_valuation") val totalRetailValuation: Double = 0.0,
    @SerialName("total_cost_valuation") val totalCostValuation: Double = 0.0,
    @SerialName("priced_cost_valuation") val pricedCostValuation: Double = 0.0,
    @SerialName("potential_margin") val potentialMargin: Double = 0.0,
    @SerialName("has_priced_stock") val hasPricedStock: Boolean = false,
    @SerialName("low_stock_count") val lowStockCount: Int = 0,
    @SerialName("out_of_stock_count") val outOfStockCount: Int = 0
)

@Serializable
data class ApiBillingCountAmountDto(
    val count: Int = 0,
    @SerialName("total_amount") val totalAmount: Double = 0.0,
    @SerialName("due_amount") val dueAmount: Double = 0.0,
    @SerialName("cash_count") val cashCount: Int = 0,
    @SerialName("upi_count") val upiCount: Int = 0,
    @SerialName("bank_count") val bankCount: Int = 0
)

@Serializable
data class ApiBillingStorefrontMetricDto(
    @SerialName("total_count") val totalCount: Int = 0,
    @SerialName("pending_count") val pendingCount: Int = 0,
    @SerialName("total_value") val totalValue: Double = 0.0
)

@Serializable
data class ApiBillingHubSummaryResponse(
    val invoices: ApiBillingCountAmountDto = ApiBillingCountAmountDto(),
    @SerialName("payments_in") val paymentsIn: ApiBillingCountAmountDto = ApiBillingCountAmountDto(),
    @SerialName("payments_out") val paymentsOut: ApiBillingCountAmountDto = ApiBillingCountAmountDto(),
    val quotations: ApiBillingCountAmountDto = ApiBillingCountAmountDto(),
    @SerialName("credit_notes") val creditNotes: ApiBillingCountAmountDto = ApiBillingCountAmountDto(),
    @SerialName("delivery_challans") val deliveryChallans: ApiBillingCountAmountDto = ApiBillingCountAmountDto(),
    @SerialName("storefront_orders") val storefrontOrders: ApiBillingStorefrontMetricDto = ApiBillingStorefrontMetricDto(),
    val purchases: ApiBillingCountAmountDto = ApiBillingCountAmountDto(),
    @SerialName("purchase_orders") val purchaseOrders: ApiBillingCountAmountDto = ApiBillingCountAmountDto(),
    @SerialName("debit_notes") val debitNotes: ApiBillingCountAmountDto = ApiBillingCountAmountDto()
)

@Serializable
data class ApiSettingsStatusResponse(
    @SerialName("pushConfigured") val pushConfigured: Boolean = false,
    @SerialName("whatsappConfigured") val whatsappConfigured: Boolean = false,
    @SerialName("whatsappWebStatus") val whatsappWebStatus: String? = null,
    @SerialName("whatsappWebQr") val whatsappWebQr: String? = null,
    @SerialName("whatsappLastError") val whatsappLastError: String? = null,
    @SerialName("whatsappBotEnabled") val whatsappBotEnabled: Boolean? = null,
    @SerialName("whatsappBotAllowed") val whatsappBotAllowed: Boolean? = null,
    @SerialName("businessId") val businessId: Long? = null
)

@Serializable
data class ApiWhatsappBotToggleResponse(
    val success: Boolean = false,
    @SerialName("whatsappBotEnabled") val whatsappBotEnabled: Boolean = false,
    val error: String? = null
)

// --- GST & Statutory Reporting DTOs ---
@Serializable
data class ApiGstPeriodDto(
    @SerialName("fp") val fp: String? = null,
    @SerialName("label") val label: String? = null,
    @SerialName("fromDate") val fromDate: String? = null,
    @SerialName("toDate") val toDate: String? = null
)

@Serializable
data class ApiGstOutwardClassificationDto(
    @SerialName("b2bCount") val b2bCount: Int = 0,
    @SerialName("b2bTaxable") val b2bTaxable: Double = 0.0,
    @SerialName("b2clCount") val b2clCount: Int = 0,
    @SerialName("b2csCount") val b2csCount: Int = 0,
    @SerialName("cdnrCount") val cdnrCount: Int = 0,
    @SerialName("cdnurCount") val cdnurCount: Int = 0
)

@Serializable
data class ApiGstOutwardSuppliesDto(
    @SerialName("invoicesCount") val invoicesCount: Int = 0,
    @SerialName("taxableTurnover") val taxableTurnover: Double = 0.0,
    @SerialName("totalInvoiceValue") val totalInvoiceValue: Double = 0.0,
    @SerialName("totalOutwardTax") val totalOutwardTax: Double = 0.0,
    @SerialName("classification") val classification: ApiGstOutwardClassificationDto? = null
)

@Serializable
data class ApiGstEligibleItcDto(
    @SerialName("total") val total: Double = 0.0,
    @SerialName("igst") val igst: Double = 0.0,
    @SerialName("cgst") val cgst: Double = 0.0,
    @SerialName("sgst") val sgst: Double = 0.0
)

@Serializable
data class ApiGstInwardSuppliesDto(
    @SerialName("purchasesCount") val purchasesCount: Int = 0,
    @SerialName("taxableValue") val taxableValue: Double = 0.0,
    @SerialName("eligibleItc") val eligibleItc: ApiGstEligibleItcDto? = null
)

@Serializable
data class ApiGstCashPayableDto(
    @SerialName("total") val total: Double = 0.0,
    @SerialName("igst") val igst: Double = 0.0,
    @SerialName("cgst") val cgst: Double = 0.0,
    @SerialName("sgst") val sgst: Double = 0.0
)

@Serializable
data class ApiGstRule88aSetoffDto(
    @SerialName("cashPayable") val cashPayable: ApiGstCashPayableDto? = null
)

@Serializable
data class ApiGstSummaryResponse(
    @SerialName("period") val period: ApiGstPeriodDto? = null,
    @SerialName("outwardSupplies") val outwardSupplies: ApiGstOutwardSuppliesDto? = null,
    @SerialName("inwardSupplies") val inwardSupplies: ApiGstInwardSuppliesDto? = null,
    @SerialName("rule88aSetoff") val rule88aSetoff: ApiGstRule88aSetoffDto? = null,
    @OptIn(ExperimentalSerializationApi::class) @SerialName("totalInwardTaxLiability") @JsonNames("totalInwardTaxLiability", "total_inward_tax_liability", "totalInwardTax") val totalInwardTaxLiability: Double = 0.0,
    @OptIn(ExperimentalSerializationApi::class) @SerialName("totalOutwardTaxLiability") @JsonNames("totalOutwardTaxLiability", "total_outward_tax_liability", "totalOutwardTax") val totalOutwardTaxLiability: Double = 0.0,
    @OptIn(ExperimentalSerializationApi::class) @SerialName("inputTaxCredit") @JsonNames("inputTaxCredit", "input_tax_credit", "itc") val inputTaxCredit: Double = 0.0,
    @OptIn(ExperimentalSerializationApi::class) @SerialName("netGstPayable") @JsonNames("netGstPayable", "net_gst_payable", "netPayable") val netGstPayable: Double = 0.0,
    @OptIn(ExperimentalSerializationApi::class) @SerialName("gstr1Status") @JsonNames("gstr1Status", "gstr1_status") val gstr1Status: String? = null,
    @OptIn(ExperimentalSerializationApi::class) @SerialName("gstr3bStatus") @JsonNames("gstr3bStatus", "gstr3b_status") val gstr3bStatus: String? = null,
    @OptIn(ExperimentalSerializationApi::class) @SerialName("gstr2bStatus") @JsonNames("gstr2bStatus", "gstr2b_status") val gstr2bStatus: String? = null,
    @OptIn(ExperimentalSerializationApi::class) @SerialName("b2bCount") @JsonNames("b2bCount", "b2b_count") val b2bCount: Int = 0,
    @OptIn(ExperimentalSerializationApi::class) @SerialName("b2cCount") @JsonNames("b2cCount", "b2c_count") val b2cCount: Int = 0,
    @OptIn(ExperimentalSerializationApi::class) @SerialName("totalInvoices") @JsonNames("totalInvoices", "total_invoices", "invoiceCount") val totalInvoices: Int = 0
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
@Serializable
data class ApiPurchaseItemRequest(
    @SerialName("product_id") val productId: Long? = null,
    @SerialName("product_name") val productName: String,
    @SerialName("quantity") val quantity: Double,
    @SerialName("unit_price") val unitPrice: Double,
    @SerialName("gst_rate") val gstRate: Double = 0.0,
    @SerialName("hsn_code") val hsnCode: String? = null,
    @SerialName("batch_id") val batchId: Long? = null,
    @SerialName("batch_number") val batchNumber: String? = null,
    @SerialName("expiry_date") val expiryDate: String? = null
)

@Serializable
data class ApiCreatePurchaseRequest(
    @SerialName("contact_id") val contactId: Long,
    @SerialName("purchase_number") val purchaseNumber: String? = null,
    @SerialName("supplier_invoice_no") val supplierInvoiceNo: String? = null,
    @SerialName("purchase_date") val purchaseDate: String? = null,
    @SerialName("payment_status") val paymentStatus: String = "unpaid",
    @SerialName("payment_method") val paymentMethod: String = "cash",
    @SerialName("paid_amount") val paidAmount: Double? = 0.0,
    @SerialName("treasury_account_id") val treasuryAccountId: Long? = null,
    @SerialName("items") val items: List<ApiPurchaseItemRequest>,
    @SerialName("notes") val notes: String = "",
    @SerialName("godown_id") val godownId: Long? = null,
    @OptIn(ExperimentalSerializationApi::class) @SerialName("client_reference_id") @JsonNames("client_reference_id", "idempotency_key") val clientReferenceId: String? = null
)

@Serializable
data class ApiPurchaseItemDto(
    @SerialName("id") val id: Long = 0L,
    @SerialName("purchase_id") val purchaseId: Long = 0L,
    @SerialName("product_id") val productId: Long? = null,
    @SerialName("product_name") val productName: String,
    @SerialName("quantity") val quantity: Double,
    @SerialName("unit_price") val unitPrice: Double,
    @SerialName("gst_rate") val gstRate: Double = 0.0,
    @SerialName("hsn_code") val hsnCode: String? = null,
    @SerialName("total_amount") val totalAmount: Double = 0.0
)

@Serializable
data class ApiPurchaseDto(
    @SerialName("id") val id: Long,
    @SerialName("business_id") val businessId: Long = 0L,
    @SerialName("contact_id") val contactId: Long,
    @SerialName("supplier_name") val supplierName: String? = null,
    @SerialName("supplier_phone") val supplierPhone: String? = null,
    @SerialName("purchase_number") val purchaseNumber: String,
    @SerialName("supplier_invoice_no") val supplierInvoiceNo: String? = null,
    @SerialName("purchase_date") val purchaseDate: String? = null,
    @SerialName("payment_status") val paymentStatus: String = "unpaid",
    @SerialName("payment_method") val paymentMethod: String? = "cash",
    @SerialName("paid_amount") val paidAmount: Double? = 0.0,
    @SerialName("subtotal") val subtotal: Double = 0.0,
    @SerialName("tax_amount") val taxAmount: Double = 0.0,
    @SerialName("total_amount") val totalAmount: Double = 0.0,
    @SerialName("notes") val notes: String? = null,
    @SerialName("godown_id") val godownId: Long? = null,
    @SerialName("godown_name") val godownName: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("items") val items: List<ApiPurchaseItemDto> = emptyList()
)

@Serializable
data class ApiPurchaseEnvelopeResponse(
    @SerialName("ok") val ok: Boolean = true,
    @SerialName("success") val success: Boolean = true,
    @SerialName("purchase") val purchase: ApiPurchaseDto? = null,
    @SerialName("items") val items: List<ApiPurchaseItemDto> = emptyList(),
    @SerialName("id") val id: Long? = null,
    @SerialName("business_id") val businessId: Long = 0L,
    @SerialName("contact_id") val contactId: Long? = null,
    @SerialName("supplier_name") val supplierName: String? = null,
    @SerialName("supplier_phone") val supplierPhone: String? = null,
    @SerialName("purchase_number") val purchaseNumber: String? = null,
    @SerialName("supplier_invoice_no") val supplierInvoiceNo: String? = null,
    @SerialName("purchase_date") val purchaseDate: String? = null,
    @SerialName("payment_status") val paymentStatus: String? = null,
    @SerialName("payment_method") val paymentMethod: String? = null,
    @SerialName("paid_amount") val paidAmount: Double? = null,
    @SerialName("subtotal") val subtotal: Double? = null,
    @SerialName("tax_amount") val taxAmount: Double? = null,
    @SerialName("total_amount") val totalAmount: Double? = null,
    @SerialName("notes") val notes: String? = null,
    @SerialName("godown_id") val godownId: Long? = null,
    @SerialName("godown_name") val godownName: String? = null
) {
    fun resolvePurchaseDto(request: ApiCreatePurchaseRequest? = null): ApiPurchaseDto? {
        val nested = purchase
        if (nested != null) {
            return if (nested.items.isEmpty() && items.isNotEmpty()) nested.copy(items = items) else nested
        }
        val flatId = id ?: return null
        return ApiPurchaseDto(
            id = flatId,
            businessId = businessId,
            contactId = contactId ?: request?.contactId ?: 0L,
            supplierName = supplierName,
            supplierPhone = supplierPhone,
            purchaseNumber = purchaseNumber ?: "PUR-$flatId",
            supplierInvoiceNo = supplierInvoiceNo ?: request?.supplierInvoiceNo,
            purchaseDate = purchaseDate ?: request?.purchaseDate,
            paymentStatus = paymentStatus ?: request?.paymentStatus ?: "unpaid",
            paymentMethod = paymentMethod ?: request?.paymentMethod,
            paidAmount = paidAmount ?: request?.paidAmount ?: 0.0,
            subtotal = subtotal ?: 0.0,
            taxAmount = taxAmount ?: 0.0,
            totalAmount = totalAmount ?: 0.0,
            notes = notes ?: request?.notes,
            godownId = godownId ?: request?.godownId,
            godownName = godownName,
            items = items
        )
    }
}

// --- Inventory & Stock Adjustments DTOs ---
@Serializable
data class ApiStockAdjustmentRequest(
    @SerialName("product_id") val productId: Long,
    @SerialName("adjustment_type") val adjustmentType: String,
    @SerialName("quantity") val quantity: Double,
    @SerialName("reason") val reason: String = "Manual Adjustment",
    @SerialName("notes") val notes: String? = null,
    @SerialName("godown_id") val godownId: Long? = null,
    @SerialName("client_reference_id") val clientReferenceId: String? = null
)

@Serializable
data class ApiStockAdjustmentDto(
    @SerialName("id") val id: Long,
    @SerialName("business_id") val businessId: Long = 0L,
    @SerialName("product_id") val productId: Long,
    @SerialName("adjustment_type") val adjustmentType: String,
    @SerialName("quantity") val quantity: Double,
    @SerialName("previous_stock") val previousStock: Double = 0.0,
    @SerialName("new_stock") val newStock: Double = 0.0,
    @SerialName("reason") val reason: String = "Manual Adjustment",
    @SerialName("notes") val notes: String? = null,
    @SerialName("godown_id") val godownId: Long? = null,
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class ApiStockAdjustmentResponse(
    @SerialName("ok") val ok: Boolean = true,
    @SerialName("success") val success: Boolean = true,
    @SerialName("product") val product: ApiProductDto? = null,
    @SerialName("adjustment") val adjustment: ApiStockAdjustmentDto? = null
)

// --- Pre-Filing Tax Anomalies DTOs ---
@Serializable
data class ApiPreFilingAnomalyDto(
    @SerialName("id") val id: String,
    @SerialName("category") val category: String,
    @SerialName("severity") val severity: String, // CRITICAL, WARNING, INFO
    @SerialName("title") val title: String,
    @SerialName("description") val description: String,
    @SerialName("entityType") val entityType: String? = null,
    @SerialName("entityId") val entityId: Long? = null,
    @SerialName("refNumber") val refNumber: String? = null,
    @SerialName("suggestion") val suggestion: String? = null
)

// --- Purchase Orders (PO) DTOs (Migration 057) ---
@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class ApiPurchaseOrderDto(
    @SerialName("id") val id: Long,
    @SerialName("business_id") val businessId: Long? = null,
    @SerialName("contact_id") @JsonNames("contact_id", "supplier_id") val supplierId: Long = 0L,
    @SerialName("supplier_name") val supplierName: String? = null,
    @SerialName("po_number") @JsonNames("po_number", "order_number") val orderNumber: String = "",
    @SerialName("po_date") @JsonNames("po_date", "order_date") val orderDate: String? = null,
    @SerialName("due_date") @JsonNames("due_date", "expected_date") val expectedDate: String? = null,
    @SerialName("subtotal") val subtotal: Double = 0.0,
    @SerialName("tax_amount") val taxAmount: Double = 0.0,
    @SerialName("total_amount") val totalAmount: Double = 0.0,
    @SerialName("status") val status: String = "open",
    @SerialName("notes") val notes: String? = null,
    @SerialName("items_summary") val itemsSummary: String? = null,
    @SerialName("godown_id") val godownId: Long? = null,
    @SerialName("godown_name") val godownName: String? = null,
    @SerialName("items") val items: List<ApiPurchaseOrderItemDto>? = null,
    @SerialName("created_at") val createdAt: String? = null
)

@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class ApiPurchaseOrderItemDto(
    @SerialName("id") val id: Long? = null,
    @SerialName("product_id") val productId: Long? = null,
    @SerialName("product_name") @JsonNames("product_name", "description") val description: String = "",
    @SerialName("quantity") val quantity: Double = 0.0,
    @SerialName("unit_price") val unitPrice: Double = 0.0,
    @SerialName("gst_rate") val gstRate: Double = 0.0,
    @SerialName("tax_amount") val taxAmount: Double = 0.0,
    @SerialName("total_amount") val totalAmount: Double = 0.0,
    @SerialName("received_quantity") val receivedQuantity: Double? = 0.0,
    @SerialName("remaining_quantity") val remainingQuantity: Double? = null,
    @SerialName("hsn_code") val hsnCode: String? = null
)

// --- Debit Notes (Purchase Returns) DTOs (Migration 057) ---
@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class ApiDebitNoteDto(
    @SerialName("id") val id: Long,
    @SerialName("business_id") val businessId: Long? = null,
    @SerialName("contact_id") @JsonNames("contact_id", "supplier_id") val supplierId: Long = 0L,
    @SerialName("supplier_name") val supplierName: String? = null,
    @SerialName("purchase_id") val purchaseId: Long? = null,
    @SerialName("original_bill_no") @JsonNames("original_bill_no", "original_purchase_number") val originalPurchaseNumber: String? = null,
    @SerialName("debit_note_number") val debitNoteNumber: String,
    @SerialName("debit_note_date") val debitNoteDate: String? = null,
    @SerialName("type") val type: String? = null,
    @SerialName("subtotal") val subtotal: Double = 0.0,
    @SerialName("tax_amount") val taxAmount: Double = 0.0,
    @SerialName("total_amount") val totalAmount: Double = 0.0,
    @SerialName("balance_remaining") val balanceRemaining: Double = 0.0,
    @SerialName("reason") val reason: String? = null,
    @SerialName("status") val status: String = "issued",
    @SerialName("items_summary") val itemsSummary: String? = null,
    @SerialName("godown_id") val godownId: Long? = null,
    @SerialName("godown_name") val godownName: String? = null,
    @SerialName("items") val items: List<ApiDebitNoteItemDto>? = null,
    @SerialName("created_at") val createdAt: String? = null
)

@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class ApiDebitNoteItemDto(
    @SerialName("id") val id: Long? = null,
    @SerialName("product_id") val productId: Long? = null,
    @SerialName("product_name") @JsonNames("product_name", "description") val description: String = "",
    @SerialName("quantity") val quantity: Double = 0.0,
    @SerialName("unit_price") val unitPrice: Double = 0.0,
    @SerialName("gst_rate") val gstRate: Double = 0.0,
    @SerialName("tax_amount") val taxAmount: Double = 0.0,
    @SerialName("total_amount") val totalAmount: Double = 0.0,
    @SerialName("received_quantity") val receivedQuantity: Double? = 0.0,
    @SerialName("remaining_quantity") val remainingQuantity: Double? = null,
    @SerialName("hsn_code") val hsnCode: String? = null
)

@Serializable
data class ApiPurchaseOrderEnvelopeResponse(
    @SerialName("ok") val ok: Boolean = true,
    @SerialName("success") val success: Boolean = true,
    @SerialName("order") val order: ApiPurchaseOrderDto? = null,
    @SerialName("items") val items: List<ApiPurchaseOrderItemDto> = emptyList()
)

@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class ApiDebitNoteEnvelopeResponse(
    @SerialName("ok") val ok: Boolean = true,
    @SerialName("success") val success: Boolean = true,
    @SerialName("debitNote") @JsonNames("debitNote", "debit_note") val debitNote: ApiDebitNoteDto? = null,
    @SerialName("items") val items: List<ApiDebitNoteItemDto> = emptyList()
)

// --- Subscription & Plan Gating Status ---
@Serializable
data class ApiSubscriptionPlanDto(
    @SerialName("key") val key: String = "STARTER",
    @SerialName("name") val name: String = "Starter Pro",
    @SerialName("tagline") val tagline: String? = null,
    @SerialName("monthlyPrice") val monthlyPrice: Int = 0,
    @SerialName("annualPrice") val annualPrice: Int = 0,
    @SerialName("popular") val popular: Boolean = false,
    @SerialName("features") val features: List<String> = emptyList()
)

@Serializable
data class ApiSubscriptionStatusResponse(
    @SerialName("plan") val plan: String? = null,
    @SerialName("plan_tier") val planTierSnake: String? = null,
    @SerialName("planTier") val planTierCamel: String? = null,
    @SerialName("status") val status: String? = null,
    @SerialName("subscription_status") val subscriptionStatusSnake: String? = null,
    @SerialName("subscriptionStatus") val subscriptionStatusCamel: String? = null,
    @SerialName("is_expired") val isExpiredSnake: Boolean? = null,
    @SerialName("isExpired") val isExpiredCamel: Boolean? = null,
    @SerialName("trial_ends_at") val trialEndsAt: String? = null,
    @SerialName("subscription_expires_at") val subscriptionExpiresAt: String? = null,
    @SerialName("days_remaining") val daysRemaining: Int? = null,
    @SerialName("days_left") val daysLeftSnake: Int? = null,
    @SerialName("daysLeft") val daysLeftCamel: Int? = null,
    @SerialName("plans") val plans: List<ApiSubscriptionPlanDto> = emptyList()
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
@Serializable
data class ApiCreatePurchaseOrderItemRequest(
    @SerialName("product_id") val productId: Long? = null,
    @SerialName("product_name") val productName: String,
    @SerialName("hsn_code") val hsnCode: String? = null,
    @SerialName("quantity") val quantity: Double,
    @SerialName("unit_price") val unitPrice: Double,
    @SerialName("gst_rate") val gstRate: Double = 0.0
)

@Serializable
data class ApiPurchaseReturnableItemDto(
    @SerialName("id") val id: Long = 0L,
    @SerialName("product_id") val productId: Long? = null,
    @SerialName("product_name") val productName: String = "",
    @SerialName("hsn_code") val hsnCode: String? = null,
    @SerialName("unit_price") val unitPrice: Double = 0.0,
    @SerialName("gst_rate") val gstRate: Double = 0.0,
    @SerialName("quantity") val quantity: Double = 0.0,
    @SerialName("purchased_quantity") val purchasedQuantity: Double = 0.0,
    @SerialName("returned_quantity") val returnedQuantity: Double = 0.0,
    @SerialName("remaining_returnable_quantity") val remainingReturnableQuantity: Double = 0.0
)

@Serializable
data class ApiPurchaseReturnableResponse(
    @SerialName("purchase") val purchase: ApiPurchaseDto? = null,
    @SerialName("prior_debited_amount") val priorDebitedAmount: Double = 0.0,
    @SerialName("max_returnable_amount") val maxReturnableAmount: Double = 0.0,
    @SerialName("items") val items: List<ApiPurchaseReturnableItemDto> = emptyList()
)

@Serializable
data class ApiUpdatePurchaseOrderStatusRequest(
    @SerialName("status") val status: String
)

@Serializable
data class ApiCreatePurchaseOrderRequest(
    @SerialName("contact_id") val contactId: Long,
    @SerialName("po_number") val poNumber: String? = null,
    @SerialName("po_date") val poDate: String? = null,
    @SerialName("due_date") val dueDate: String? = null,
    @SerialName("notes") val notes: String? = null,
    @SerialName("status") val status: String? = null,
    @SerialName("items") val items: List<ApiCreatePurchaseOrderItemRequest> = emptyList(),
    @SerialName("godown_id") val godownId: Long? = null,
    @SerialName("client_reference_id") val clientReferenceId: String? = null
)

@Serializable
data class ApiCreateDebitNoteItemRequest(
    @SerialName("product_id") val productId: Long? = null,
    @SerialName("product_name") val productName: String,
    @SerialName("hsn_code") val hsnCode: String? = null,
    @SerialName("quantity") val quantity: Double,
    @SerialName("unit_price") val unitPrice: Double,
    @SerialName("gst_rate") val gstRate: Double = 0.0
)

@Serializable
data class ApiCreateDebitNoteRequest(
    @SerialName("contact_id") val contactId: Long,
    @SerialName("purchase_id") val purchaseId: Long? = null,
    @SerialName("debit_note_number") val debitNoteNumber: String? = null,
    @SerialName("debit_note_date") val debitNoteDate: String? = null,
    @SerialName("original_bill_no") val originalBillNo: String? = null,
    @SerialName("original_bill_date") val originalBillDate: String? = null,
    @SerialName("type") val type: String = "debit_note",
    @SerialName("reason") val reason: String = "goods_returned",
    @SerialName("notes") val notes: String? = null,
    @SerialName("items") val items: List<ApiCreateDebitNoteItemRequest> = emptyList(),
    @SerialName("godown_id") val godownId: Long? = null,
    @SerialName("client_reference_id") val clientReferenceId: String? = null
)

@Serializable
data class ApiPayPurchaseRequest(
    @SerialName("amount") val amount: Double,
    @SerialName("payment_mode") val paymentMode: String = "CASH",
    @SerialName("reference_number") val referenceNumber: String? = null,
    @SerialName("notes") val notes: String? = null
)

@Serializable
data class ApiGenericSuccessResponse(
    @SerialName("success") val success: Boolean = true,
    @SerialName("message") val message: String? = null
)

// --- Delivery Challans & Partial Conversion / PO GRN DTOs ---
@Serializable
data class ApiDeliveryChallanItemDto(
    val id: Long? = null,
    @SerialName("product_id") val productId: Long? = null,
    @SerialName("product_name") val productName: String = "",
    val quantity: Double = 0.0,
    @SerialName("invoiced_quantity") val invoicedQuantity: Double = 0.0,
    @SerialName("remaining_quantity") val remainingQuantity: Double = 0.0,
    @SerialName("unit_price") val unitPrice: Double = 0.0,
    @SerialName("gst_rate") val gstRate: Double = 0.0,
    @SerialName("hsn_code") val hsnCode: String? = null,
    val unit: String? = "PCS"
)

@Serializable
data class ApiDeliveryChallanDto(
    val id: Long,
    @SerialName("business_id") val businessId: Long? = null,
    @SerialName("challan_number") val challanNumber: String = "",
    @SerialName("challan_date") val challanDate: String? = null,
    @SerialName("contact_id") val contactId: Long? = null,
    @OptIn(ExperimentalSerializationApi::class) @SerialName("customer_name") @JsonNames("customer_name", "recipient_name") val customerName: String? = null,
    @OptIn(ExperimentalSerializationApi::class) @SerialName("customer_phone") @JsonNames("customer_phone", "recipient_phone") val customerPhone: String? = null,
    val status: String? = "dispatched",
    @SerialName("transport_mode") val transportMode: String? = "Road",
    @SerialName("vehicle_number") val vehicleNumber: String? = null,
    @SerialName("lr_number") val lrNumber: String? = null,
    @OptIn(ExperimentalSerializationApi::class) @SerialName("eway_bill_no") @JsonNames("eway_bill_no", "eway_bill_number") val ewayBillNo: String? = null,
    @SerialName("billing_address_id") val billingAddressId: Long? = null,
    @SerialName("billing_address") val billingAddress: String? = null,
    @SerialName("shipping_address_id") val shippingAddressId: Long? = null,
    @SerialName("shipping_address") val shippingAddress: String? = null,
    @SerialName("total_quantity") val totalQuantity: Double? = 0.0,
    @SerialName("total_amount") val totalAmount: Double? = 0.0,
    @SerialName("item_count") val itemCount: Int? = 0,
    @SerialName("godown_id") val godownId: Long? = null,
    @SerialName("godown_name") val godownName: String? = null,
    val notes: String? = null,
    val items: List<ApiDeliveryChallanItemDto>? = null
)

@Serializable
data class ApiConvertChallanItemRequest(
    val id: Long? = null,
    @SerialName("product_id") val productId: Long? = null,
    val quantity: Double
)

@Serializable
data class ApiConvertChallanRequest(
    val items: List<ApiConvertChallanItemRequest>? = null
)

@Serializable
data class ApiConvertChallanResponse(
    val success: Boolean? = true,
    val message: String? = null,
    val order: ApiOrderDto? = null,
    @SerialName("challan_id") val challanId: Long? = null,
    @SerialName("challan_status") val challanStatus: String? = null,
    @SerialName("is_fully_invoiced") val isFullyInvoiced: Boolean? = null
)

@Serializable
data class ApiUpdatePoStatusRequest(
    val status: String
)

@Serializable
data class ApiReceivePoItemRequest(
    val id: Long? = null,
    @SerialName("product_id") val productId: Long? = null,
    @SerialName("received_quantity") val receivedQuantity: Double
)

@Serializable
data class ApiReceivePoRequest(
    @SerialName("purchase_date") val purchaseDate: String? = null,
    @SerialName("supplier_invoice_no") val supplierInvoiceNo: String? = null,
    @SerialName("godown_id") val godownId: Long? = null,
    val items: List<ApiReceivePoItemRequest>? = null
)

// --- Unified Fast Sync DTOs ---
@Serializable
data class ApiFastSyncRequest(
    val since: String? = null,
    @SerialName("device_id") val deviceId: String = "android-client",
    val mutations: List<Map<String, JsonElement>> = emptyList()
)

@Serializable
data class ApiSyncTombstonesDto(
    val contacts: List<Long> = emptyList(),
    val orders: List<Long> = emptyList(),
    val payments: List<Long> = emptyList(),
    @SerialName("credit_notes") val creditNotes: List<Long> = emptyList()
)

@Serializable
data class ApiFastSyncData(
    val contacts: List<ApiContactDto> = emptyList(),
    @SerialName("contacts_truncated") val contactsTruncated: Boolean = false,
    val products: List<ApiProductDto> = emptyList(),
    @SerialName("products_truncated") val productsTruncated: Boolean = false,
    val orders: List<ApiOrderDto> = emptyList(),
    @SerialName("orders_truncated") val ordersTruncated: Boolean = false,
    val purchases: List<ApiPurchaseDto> = emptyList(),
    @SerialName("purchases_truncated") val purchasesTruncated: Boolean = false,
    val quotations: List<ApiQuotationDto> = emptyList(),
    @SerialName("quotations_truncated") val quotationsTruncated: Boolean = false,
    @SerialName("credit_notes") val creditNotes: List<ApiCreditNoteDto> = emptyList(),
    @SerialName("credit_notes_truncated") val creditNotesTruncated: Boolean = false,
    val payments: List<ApiPaymentDto> = emptyList(),
    @SerialName("payments_truncated") val paymentsTruncated: Boolean = false,
    val godowns: List<ApiGodownDto> = emptyList(),
    @SerialName("godown_stocks") val godownStocks: List<ApiGodownStockItemDto> = emptyList(),
    @SerialName("stock_transfers") val stockTransfers: List<ApiGodownTransferHistoryDto> = emptyList(),
    @SerialName("stock_transfers_truncated") val stockTransfersTruncated: Boolean = false,
    val tombstones: ApiSyncTombstonesDto? = null
)

@Serializable
data class ApiFastSyncResponse(
    val success: Boolean = true,
    @SerialName("server_time") val serverTime: String? = null,
    val data: ApiFastSyncData? = null,
    val acks: List<Map<String, JsonElement>>? = null,
    val error: String? = null
)

@Serializable
data class ApiDashboardQuickStatsDto(
    val totalInvoices: Int = 0,
    val paymentPending: Int = 0,
    val readyToDispatch: Int = 0,
    val notDispatched: Int = 0,
    val dispatched: Int = 0,
    val delivered: Int = 0,
    val totalParties: Int = 0,
    val customersCount: Int = 0,
    val suppliersCount: Int = 0,
    val totalCollected: Double = 0.0,
    val totalPaidOut: Double = 0.0,
    val lowStockCount: Int = 0
)

@Serializable
data class ApiDashboardBootstrapResponse(
    val success: Boolean = true,
    val period: String = "30d",
    @SerialName("server_time") val serverTime: String? = null,
    val cached: Boolean = false,
    @SerialName("quick_stats") val quickStats: ApiDashboardQuickStatsDto = ApiDashboardQuickStatsDto()
)

@Serializable
data class ApiBackfillResponse<T>(
    val success: Boolean = true,
    val entity: String = "",
    val items: List<T> = emptyList(),
    @SerialName("has_more") val hasMore: Boolean = false,
    @SerialName("next_before_id") val nextBeforeId: Long? = null,
    val limit: Int = 100,
    @SerialName("server_time") val serverTime: String? = null
)

// --- App Version & Force Update DTOs ---
@Serializable
data class ApiAppVersionResponse(
    val success: Boolean = true,
    val platform: String = "android",
    @SerialName("client_version") val clientVersion: String? = null,
    @SerialName("client_build") val clientBuild: Int? = null,
    @SerialName("current_version") val currentVersion: String = "1.0.2",
    @SerialName("current_build") val currentBuild: Int = 3,
    @SerialName("min_supported_version") val minSupportedVersion: String = "1.0.1",
    @SerialName("min_supported_build") val minSupportedBuild: Int = 2,
    @SerialName("force_update") val forceUpdate: Boolean = false,
    @SerialName("soft_update") val softUpdate: Boolean = false,
    @SerialName("update_url") val updateUrl: String = "",
    @SerialName("release_notes") val releaseNotes: String? = null,
    @SerialName("web_version") val webVersion: String? = null,
    @SerialName("contract_version") val contractVersion: String? = null,
    @SerialName("server_time") val serverTime: String? = null
)

// --- GSTIN Taxpayer Lookup DTO ---
@Serializable
data class ApiGstinLookupResponse(
    @SerialName("success") val success: Boolean = false,
    @SerialName("gstin") val gstin: String? = null,
    @SerialName("name") val name: String? = null,
    @SerialName("trade_name") val tradeName: String? = null,
    @SerialName("legal_name") val legalName: String? = null,
    @SerialName("pan") val pan: String? = null,
    @SerialName("billing_address") val billingAddress: String? = null,
    @SerialName("city") val city: String? = null,
    @SerialName("state") val state: String? = null,
    @SerialName("pincode") val pincode: String? = null,
    @SerialName("status") val status: String? = null,
    @SerialName("taxpayer_type") val taxpayerType: String? = null,
    @SerialName("entity_type") val entityType: String? = null,
    @SerialName("is_live_fetch") val isLiveFetch: Boolean = false,
    @SerialName("message") val message: String? = null,
    @SerialName("source") val source: String? = null
)

// --- Storefront Orders DTOs ---
@Serializable
data class ApiStorefrontOrderItemDto(
    @SerialName("id") val id: Long = 0L,
    @SerialName("product_id") val productId: Long? = null,
    @SerialName("product_name") val productName: String = "",
    @SerialName("sku") val sku: String? = null,
    @SerialName("hsn_code") val hsnCode: String? = null,
    @SerialName("unit") val unit: String = "PCS",
    @SerialName("quantity") val quantity: Double = 1.0,
    @SerialName("unit_price") val unitPrice: Double = 0.0,
    @SerialName("gst_rate") val gstRate: Double = 0.0,
    @SerialName("line_total") val lineTotal: Double = 0.0,
    @SerialName("current_stock") val currentStock: Double? = null,
    @SerialName("item_type") val itemType: String? = null
)

@Serializable
data class ApiStorefrontOrderDto(
    @SerialName("id") val id: Long = 0L,
    @SerialName("business_id") val businessId: Long = 0L,
    @SerialName("inquiry_number") val inquiryNumber: String = "",
    @SerialName("customer_name") val customerName: String = "",
    @SerialName("customer_phone") val customerPhone: String = "",
    @SerialName("delivery_address") val deliveryAddress: String? = null,
    @SerialName("notes") val notes: String? = null,
    @SerialName("customer_notes") val customerNotes: String? = null,
    @SerialName("status") val status: String = "pending",
    @SerialName("subtotal") val subtotal: Double = 0.0,
    @SerialName("tax_total") val taxTotal: Double = 0.0,
    @SerialName("total_amount") val totalAmount: Double = 0.0,
    @SerialName("converted_order_id") val convertedOrderId: Long? = null,
    @SerialName("converted_invoice_number") val convertedInvoiceNumber: String? = null,
    @SerialName("converted_order_number") val convertedOrderNumber: String? = null,
    @SerialName("converted_payment_status") val convertedPaymentStatus: String? = null,
    @SerialName("items_count") val itemsCount: Int = 0,
    @SerialName("total_qty") val totalQty: Double = 0.0,
    @SerialName("items") val items: List<ApiStorefrontOrderItemDto> = emptyList(),
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("is_redacted") val isRedacted: Boolean = false,
    @SerialName("redacted_reason") val redactedReason: String? = null
)

@Serializable
data class ApiStorefrontOrdersSummaryDto(
    @SerialName("totalCount") val totalCount: Int = 0,
    @SerialName("pendingCount") val pendingCount: Int = 0,
    @SerialName("processingCount") val processingCount: Int = 0,
    @SerialName("deliveredCount") val deliveredCount: Int = 0,
    @SerialName("cancelledCount") val cancelledCount: Int = 0,
    @SerialName("convertedCount") val convertedCount: Int = 0,
    @SerialName("expiryQueuedCount") val expiryQueuedCount: Int = 0,
    @SerialName("lockedCount") val lockedCount: Int = 0,
    @SerialName("totalValue") val totalValue: Double = 0.0
)

@Serializable
data class ApiStorefrontOrdersResponse(
    @SerialName("orders") val orders: List<ApiStorefrontOrderDto> = emptyList(),
    @SerialName("summary") val summary: ApiStorefrontOrdersSummaryDto = ApiStorefrontOrdersSummaryDto(),
    @SerialName("hasMore") val hasMore: Boolean = false,
    @SerialName("filteredCount") val filteredCount: Int? = null
)

@Serializable
data class ApiUpdateStorefrontStatusRequest(
    @SerialName("status") val status: String,
    @SerialName("converted_order_id") val convertedOrderId: Long? = null
)

@Serializable
data class ApiConvertStorefrontOrderResponse(
    @SerialName("success") val success: Boolean = false,
    @SerialName("message") val message: String? = null,
    @SerialName("alreadyConverted") val alreadyConverted: Boolean = false,
    @SerialName("order") val order: ApiOrderDto? = null,
    @SerialName("storefrontOrder") val storefrontOrder: ApiStorefrontOrderDto? = null
)

// --- Unified Product Stock Timeline Passbook DTOs ---
@Serializable
data class ApiStockTimelineEntryDto(
    @SerialName("item_id") val itemId: Long? = null,
    @SerialName("voucher_id") val voucherId: Long? = null,
    @SerialName("voucher_number") val voucherNumber: String? = null,
    @SerialName("voucher_type") val voucherType: String = "adjustment",
    @SerialName("party_name") val partyName: String? = null,
    @SerialName("qty_change") val qtyChange: Double = 0.0,
    @SerialName("rate") val rate: Double = 0.0,
    @SerialName("running_balance") val runningBalance: Double = 0.0,
    @SerialName("description") val description: String? = null,
    @SerialName("godown_name") val godownName: String? = null,
    @SerialName("tx_date") val txDate: String? = null,
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class ApiStockTimelineStatsDto(
    @SerialName("total_inflow") val totalInflow: Double = 0.0,
    @SerialName("total_outflow") val totalOutflow: Double = 0.0,
    @SerialName("transactions_count") val transactionsCount: Int = 0
)

@Serializable
data class ApiProductStockTimelineResponse(
    @SerialName("stats") val stats: ApiStockTimelineStatsDto = ApiStockTimelineStatsDto(),
    @SerialName("timeline") val timeline: List<ApiStockTimelineEntryDto> = emptyList()
)

// --- Product Categories & Multi-Godown DTOs ---
@Serializable
data class ApiProductCategoryDto(
    @SerialName("id") val id: Long = 0L,
    @SerialName("name") val name: String = "",
    @SerialName("description") val description: String? = null,
    @SerialName("product_count") val productCount: Int = 0
)

@Serializable
data class ApiCreateCategoryRequest(
    @SerialName("name") val name: String,
    @SerialName("description") val description: String? = null
)

@Serializable
data class ApiGodownDto(
    @SerialName("id") val id: Long = 0L,
    @SerialName("name") val name: String = "",
    @SerialName("code") val code: String? = null,
    @SerialName("address") val address: String? = null,
    @SerialName("city") val city: String? = null,
    @SerialName("pincode") val pincode: String? = null,
    @SerialName("manager_name") val managerName: String? = null,
    @SerialName("phone") val phone: String? = null,
    @SerialName("is_default") val isDefault: Boolean = false,
    @SerialName("is_active") val isActive: Boolean = true,
    @SerialName("distinct_products") val distinctProducts: Int = 0,
    @SerialName("total_stock_quantity") val totalStockQuantity: Double = 0.0,
    @SerialName("cost_valuation") val costValuation: Double = 0.0,
    @SerialName("retail_valuation") val retailValuation: Double = 0.0
)

@Serializable
data class ApiCreateGodownRequest(
    @SerialName("name") val name: String,
    @SerialName("code") val code: String? = null,
    @SerialName("address") val address: String? = null,
    @SerialName("city") val city: String? = null,
    @SerialName("pincode") val pincode: String? = null,
    @SerialName("manager_name") val managerName: String? = null,
    @SerialName("phone") val phone: String? = null,
    @SerialName("is_default") val isDefault: Boolean = false
)

@Serializable
data class ApiGodownStockItemDto(
    @SerialName("id") val id: Long = 0L,
    @SerialName("godown_id") val godownId: Long = 0L,
    @SerialName("product_id") val productId: Long = 0L,
    @SerialName("batch_id") val batchId: Long? = null,
    @SerialName("product_name") val productName: String = "",
    @SerialName("sku") val sku: String? = null,
    @SerialName("unit") val unit: String = "PCS",
    @SerialName("default_price") val defaultPrice: Double = 0.0,
    @SerialName("purchase_price") val purchasePrice: Double = 0.0,
    @SerialName("quantity") val quantity: Double = 0.0,
    @SerialName("cost_valuation") val costValuation: Double = 0.0,
    @SerialName("batch_number") val batchNumber: String? = null,
    @SerialName("expiry_date") val expiryDate: String? = null
)

@Serializable
data class ApiGodownTransferItemRequest(
    @SerialName("product_id") val productId: Long,
    @SerialName("quantity") val quantity: Double,
    @SerialName("batch_id") val batchId: Long? = null
)

@Serializable
data class ApiGodownTransferRequest(
    @SerialName("source_godown_id") val sourceGodownId: Long,
    @SerialName("destination_godown_id") val destinationGodownId: Long,
    @SerialName("vehicle_number") val vehicleNumber: String? = null,
    @SerialName("notes") val notes: String? = null,
    @SerialName("items") val items: List<ApiGodownTransferItemRequest>
)

@Serializable
data class ApiSetGodownStockRequest(
    @SerialName("product_id") val productId: Long,
    @SerialName("batch_id") val batchId: Long? = null,
    @SerialName("quantity") val quantity: Double,
    @SerialName("reason") val reason: String? = null
)

@Serializable
data class ApiGodownTransferHistoryDto(
    @SerialName("id") val id: Long = 0L,
    @SerialName("transfer_number") val transferNumber: String = "",
    @SerialName("transfer_date") val transferDate: String? = null,
    @SerialName("source_godown_id") val sourceGodownId: Long = 0L,
    @SerialName("destination_godown_id") val destinationGodownId: Long = 0L,
    @OptIn(ExperimentalSerializationApi::class) @SerialName("source_godown_name") @JsonNames("source_godown_name", "from_godown_name", "fromGodownName") val sourceGodownName: String? = null,
    @OptIn(ExperimentalSerializationApi::class) @SerialName("destination_godown_name") @JsonNames("destination_godown_name", "to_godown_name", "toGodownName") val destinationGodownName: String? = null,
    @SerialName("status") val status: String = "completed",
    @SerialName("vehicle_number") val vehicleNumber: String? = null,
    @SerialName("notes") val notes: String? = null,
    @SerialName("item_count") val itemCount: Int = 0,
    @SerialName("total_quantity") val totalQuantity: Double = 0.0
)

@Serializable
data class ApiGodownTransferItemDto(
    @SerialName("id") val id: Long = 0L,
    @SerialName("product_id") val productId: Long = 0L,
    @SerialName("product_name") val productName: String? = null,
    @SerialName("batch_number") val batchNumber: String? = null,
    @SerialName("unit") val unit: String? = "PCS",
    @SerialName("quantity") val quantity: Double = 0.0
)

@Serializable
data class ApiGodownTransferDetailDto(
    @SerialName("id") val id: Long = 0L,
    @SerialName("transfer_number") val transferNumber: String = "",
    @SerialName("transfer_date") val transferDate: String? = null,
    @SerialName("source_godown_name") val sourceGodownName: String? = null,
    @SerialName("destination_godown_name") val destinationGodownName: String? = null,
    @SerialName("status") val status: String = "completed",
    @SerialName("vehicle_number") val vehicleNumber: String? = null,
    @SerialName("notes") val notes: String? = null,
    @SerialName("items") val items: List<ApiGodownTransferItemDto> = emptyList()
)

@Serializable
data class ApiProductGodownStockDto(
    @SerialName("godown_id") val godownId: Long = 0L,
    @SerialName("godown_name") val godownName: String = "",
    @SerialName("godown_code") val godownCode: String? = null,
    @SerialName("is_default") val isDefault: Boolean = false,
    @SerialName("batch_id") val batchId: Long? = null,
    @SerialName("batch_number") val batchNumber: String? = null,
    @SerialName("expiry_date") val expiryDate: String? = null,
    @SerialName("quantity") val quantity: Double = 0.0
)

@Serializable
data class ApiProductGodownBreakdownResponse(
    @SerialName("global_stock") val globalStock: Double = 0.0,
    @SerialName("total_godown_stock") val totalGodownStock: Double = 0.0,
    @SerialName("drift") val drift: Double = 0.0,
    @SerialName("breakdown") val breakdown: List<ApiProductGodownStockDto> = emptyList()
)

// --- Credit Note Impact DTOs ---
@Serializable
data class ApiCreditNoteImpactResponse(
    @SerialName("credit_note_id") val creditNoteId: Long = 0L,
    @SerialName("credit_note_number") val creditNoteNumber: String = "",
    @SerialName("credit_note_date") val creditNoteDate: String? = null,
    @SerialName("contact_id") val contactId: Long? = null,
    @SerialName("contact_name") val contactName: String? = null,
    @SerialName("order_id") val orderId: Long? = null,
    @SerialName("original_invoice_no") val originalInvoiceNo: String? = null,
    @SerialName("is_applied") val isApplied: Boolean? = null,
    @SerialName("total_amount") val totalAmount: Double? = null,
    @SerialName("applied_amount") val appliedAmount: Double? = null,
    @SerialName("refunded_amount") val refundedAmount: Double? = null,
    @SerialName("remaining_credit") val remainingCredit: Double? = null,
    @SerialName("allocations") val allocations: List<ApiCreditNoteAllocationDto> = emptyList(),
    @SerialName("items") val items: List<ApiCreditNoteImpactItemDto> = emptyList(),
    @SerialName("has_refunds") val hasRefunds: Boolean = false,
    @SerialName("requires_settlement_choice") val requiresSettlementChoice: Boolean = false,
    @SerialName("payments") val payments: List<ApiOrderImpactPaymentDto> = emptyList()
)

// --- E-Way Bill DTOs ---
@Serializable
data class ApiEwayBillGenerateRequest(
    @SerialName("vehicleNo") val vehicleNo: String = "",
    @SerialName("transporterId") val transporterId: String = "",
    @SerialName("transporterName") val transporterName: String = "",
    @SerialName("docNo") val docNo: String = "",
    @SerialName("docDate") val docDate: String? = null,
    @SerialName("distanceKm") val distanceKm: Int = 50,
    @SerialName("transMode") val transMode: String = "1"
)

@Serializable
data class ApiEwayBillUpdateVehicleRequest(
    @SerialName("vehicleNo") val vehicleNo: String,
    @SerialName("transMode") val transMode: String = "1",
    @SerialName("reason") val reason: String = "2 - Due to transhipment",
    @SerialName("fromPlace") val fromPlace: String? = null,
    @SerialName("remarks") val remarks: String? = null
)

@Serializable
data class ApiEwayBillCancelRequest(
    @SerialName("cancelReason") val cancelReason: String = "Order Cancelled / Data Entry Correction"
)

@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class ApiEwayBillResponse(
    @SerialName("success") val success: Boolean = false,
    @SerialName("ewayBillNo") @JsonNames("ewayBillNo", "eway_bill_no") val ewayBillNo: String? = null,
    @SerialName("validUntil") @JsonNames("validUntil", "eway_bill_valid_until") val validUntil: String? = null,
    @SerialName("qrCode") @JsonNames("qrCode", "qr_code") val qrCode: String? = null,
    @SerialName("isLiveGovernment") val isLiveGovernment: Boolean? = null,
    @SerialName("order") val order: ApiOrderDto? = null,
    @SerialName("message") val message: String? = null
)

@Serializable
data class ApiEwayHubOrderDto(
    @SerialName("id") val id: Long = 0L,
    @SerialName("invoice_number") val invoiceNumber: String = "",
    @SerialName("customer_name") val customerName: String = "",
    @SerialName("grand_total") val grandTotal: Double = 0.0,
    @SerialName("eway_bill_no") val ewayBillNo: String? = null,
    @SerialName("eway_vehicle_no") val ewayVehicleNo: String? = null,
    @SerialName("eway_bill_status") val ewayBillStatus: String? = null
)

@Serializable
data class ApiEwayHubResponse(
    @SerialName("orders") val orders: List<ApiEwayHubOrderDto> = emptyList(),
    @SerialName("readyOrders") val readyOrders: List<ApiEwayHubOrderDto> = emptyList()
)

// --- Wave 1 Document CRUD & Impact DTOs ---
@Serializable
data class ApiCreateChallanItemRequest(
    @SerialName("product_id") val productId: Long? = null,
    @SerialName("product_name") val productName: String,
    @SerialName("hsn_code") val hsnCode: String? = null,
    @SerialName("quantity") val quantity: Double,
    @SerialName("unit_price") val unitPrice: Double = 0.0,
    @SerialName("gst_rate") val gstRate: Double = 0.0
)

@Serializable
data class ApiCreateChallanRequest(
    @SerialName("contact_id") val contactId: Long? = null,
    @SerialName("customer_name") val customerName: String,
    @SerialName("customer_phone") val customerPhone: String? = null,
    @SerialName("challan_date") val challanDate: String? = null,
    @SerialName("billing_address_id") val billingAddressId: Long? = null,
    @SerialName("billing_address") val billingAddress: String? = null,
    @SerialName("shipping_address_id") val shippingAddressId: Long? = null,
    @SerialName("shipping_address") val shippingAddress: String? = null,
    @SerialName("transport_mode") val transportMode: String = "Road",
    @SerialName("vehicle_number") val vehicleNumber: String? = null,
    @SerialName("lr_number") val lrNumber: String? = null,
    @SerialName("eway_bill_no") val ewayBillNumber: String? = null,
    @SerialName("notes") val notes: String? = null,
    @SerialName("godown_id") val godownId: Long? = null,
    @SerialName("items") val items: List<ApiCreateChallanItemRequest>
)

@Serializable
data class ApiPurchaseImpactDebitNoteDto(
    @SerialName("id") val id: Long = 0L,
    @SerialName("debit_note_number") val debitNoteNumber: String = "",
    @SerialName("amount") val amount: Double = 0.0
)

@Serializable
data class ApiPurchaseImpactResponse(
    @SerialName("can_delete") val canDelete: Boolean = true,
    @SerialName("has_debit_notes") val hasDebitNotes: Boolean = false,
    @SerialName("has_payments") val hasPayments: Boolean = false,
    @SerialName("debit_notes") val debitNotes: List<ApiPurchaseImpactDebitNoteDto> = emptyList(),
    @SerialName("payments") val payments: List<ApiOrderImpactPaymentDto> = emptyList()
)

@Serializable
data class ApiUpdatePaymentRequest(
    @SerialName("amount") val amount: Double,
    @SerialName("payment_mode") val paymentMode: String,
    @SerialName("reference_no") val referenceNo: String? = null,
    @SerialName("paid_at") val paidAt: String? = null,
    @SerialName("notes") val notes: String? = null
)

// --- Wave 2: Treasury (Cash & Bank) & Expenses DTOs ---
@androidx.compose.runtime.Immutable
@Serializable
data class ApiTreasuryLiquidityDto(
    @SerialName("cashInHand") val cashInHand: Double = 0.0,
    @SerialName("bankBalances") val bankBalances: Double = 0.0,
    @SerialName("pettyCash") val pettyCash: Double = 0.0,
    @SerialName("walletBalances") val walletBalances: Double = 0.0,
    @SerialName("activeAccountsCount") val activeAccountsCount: Int = 0,
    @SerialName("totalLiquidity") val totalLiquidity: Double = 0.0,
    @SerialName("todayInflow") val todayInflow: Double = 0.0,
    @SerialName("todayOutflow") val todayOutflow: Double = 0.0,
    @SerialName("todayNet") val todayNet: Double = 0.0
)

@androidx.compose.runtime.Immutable
@Serializable
data class ApiTreasuryAccountDto(
    @SerialName("id") val id: Long = 0L,
    @SerialName("account_name") val accountName: String = "",
    @SerialName("account_type") val accountType: String = "bank",
    @SerialName("account_number") val accountNumber: String? = null,
    @SerialName("bank_ifsc") val bankIfsc: String? = null,
    @SerialName("bank_name") val bankName: String? = null,
    @SerialName("branch_name") val branchName: String? = null,
    @SerialName("upi_id") val upiId: String? = null,
    @SerialName("opening_balance") val openingBalance: Double = 0.0,
    @SerialName("current_balance") val currentBalance: Double = 0.0,
    @SerialName("is_default") val isDefault: Boolean = false
)

@Serializable
data class ApiTreasuryAccountRequest(
    @SerialName("account_name") val accountName: String,
    @SerialName("account_type") val accountType: String = "bank",
    @SerialName("account_number") val accountNumber: String? = null,
    @SerialName("bank_ifsc") val bankIfsc: String? = null,
    @SerialName("bank_name") val bankName: String? = null,
    @SerialName("upi_id") val upiId: String? = null,
    @SerialName("opening_balance") val openingBalance: Double = 0.0
)

@Serializable
data class ApiTreasuryAdjustRequest(
    @SerialName("adjustment_type") val adjustmentType: String, // "add" or "reduce"
    @SerialName("amount") val amount: Double = 0.0,
    @SerialName("notes") val notes: String? = null,
    @SerialName("target_balance") val targetBalance: Double? = null,
    @SerialName("reason") val reason: String? = null
)

@Serializable
data class ApiTreasuryPassbookEntryDto(
    @SerialName("id") val id: String = "",
    @SerialName("uid") val uid: String = "",
    @SerialName("date") val date: String? = null,
    @SerialName("type") val type: String = "",
    @SerialName("voucher_type") val voucherType: String = "",
    @SerialName("category_tag") val categoryTag: String = "",
    @SerialName("particulars") val particulars: String = "",
    @SerialName("credit") val credit: Double = 0.0,
    @SerialName("debit") val debit: Double = 0.0,
    @SerialName("running_balance") val runningBalance: Double = 0.0,
    @SerialName("balance") val balance: Double = 0.0
) {
    val effectiveBalance: Double
        get() = if (runningBalance != 0.0 || balance == 0.0) runningBalance else balance
    val effectiveType: String
        get() = voucherType.ifBlank { type }
}

@Serializable
data class ApiTreasuryTransactionsResponse(
    @SerialName("account") val account: ApiTreasuryAccountDto? = null,
    @SerialName("entries") val entries: List<ApiTreasuryPassbookEntryDto> = emptyList()
)

@androidx.compose.runtime.Immutable
@Serializable
data class ApiTreasuryTransferDto(
    @SerialName("id") val id: Long = 0L,
    @SerialName("from_account_id") val fromAccountId: Long = 0L,
    @SerialName("to_account_id") val toAccountId: Long = 0L,
    @SerialName("from_account_name") val fromAccountName: String? = null,
    @SerialName("to_account_name") val toAccountName: String? = null,
    @SerialName("amount") val amount: Double = 0.0,
    @SerialName("transfer_type") val transferType: String = "internal_transfer",
    @SerialName("transfer_date") val transferDate: String? = null,
    @SerialName("reference_no") val referenceNo: String? = null,
    @SerialName("notes") val notes: String? = null
)

@Serializable
data class ApiTreasuryTransferRequest(
    @SerialName("from_account_id") val fromAccountId: Long,
    @SerialName("to_account_id") val toAccountId: Long,
    @SerialName("amount") val amount: Double,
    @SerialName("transfer_type") val transferType: String = "internal_transfer",
    @SerialName("reference_no") val referenceNo: String = "",
    @SerialName("notes") val notes: String = ""
)

@Serializable
data class ApiExpenseCategoryDto(
    @SerialName("id") val id: Long = 0L,
    @SerialName("name") val name: String = "",
    @SerialName("type") val type: String = "indirect",
    @SerialName("is_tax_deductible") val isTaxDeductible: Boolean = true
)

@Serializable
data class ApiExpenseCategoryRequest(
    @SerialName("name") val name: String,
    @SerialName("type") val type: String = "indirect",
    @SerialName("is_tax_deductible") val isTaxDeductible: Boolean = true
)

@androidx.compose.runtime.Immutable
@Serializable
data class ApiExpenseDto(
    @SerialName("id") val id: Long = 0L,
    @SerialName("category_id") val categoryId: Long? = null,
    @SerialName("category_name") val categoryName: String? = null,
    @SerialName("amount") val amount: Double = 0.0,
    @SerialName("payment_mode") val paymentMode: String = "cash",
    @SerialName("treasury_account_id") val treasuryAccountId: Long? = null,
    @SerialName("vendor_name") val vendorName: String? = null,
    @SerialName("tax_rate") val taxRate: Double = 0.0,
    @SerialName("gst_amount") val gstAmount: Double = 0.0,
    @SerialName("hsn_code") val hsnCode: String? = null,
    @SerialName("itc_eligibility") val itcEligibility: String? = "eligible",
    @SerialName("notes") val notes: String? = null,
    @SerialName("expense_date") val expenseDate: String? = null
)

@Serializable
data class ApiExpenseRequest(
    @SerialName("category_id") val categoryId: Long? = null,
    @SerialName("amount") val amount: Double,
    @SerialName("payment_mode") val paymentMode: String = "cash",
    @SerialName("treasury_account_id") val treasuryAccountId: Long? = null,
    @SerialName("vendor_name") val vendorName: String = "",
    @SerialName("tax_rate") val taxRate: Double = 0.0,
    @SerialName("hsn_code") val hsnCode: String = "",
    @SerialName("itc_eligibility") val itcEligibility: String = "eligible",
    @SerialName("notes") val notes: String = ""
)

@Serializable
data class ApiExpenseSummaryDto(
    @SerialName("total_expense") val totalExpense: Double = 0.0,
    @SerialName("operating_expense") val operatingExpense: Double = 0.0,
    @SerialName("total_gst_paid") val totalGstPaid: Double = 0.0,
    @SerialName("voucher_count") val voucherCount: Int = 0
)

// --- Phase A: Accounting, Portal Submissions, E-Invoice QR & Status DTOs ---
@androidx.compose.runtime.Immutable
@Serializable
data class ApiUnpaidInvoiceDto(
    @SerialName("id") val id: Long = 0L,
    @SerialName("order_number") val orderNumber: String = "",
    @SerialName("invoice_number") val invoiceNumber: String? = null,
    @SerialName("invoice_date") val invoiceDate: String? = null,
    @SerialName("grand_total") val grandTotal: Double = 0.0,
    @SerialName("total_paid") val totalPaid: Double = 0.0,
    @SerialName("balance_due") val balanceDue: Double = 0.0
)

@Serializable
data class ApiUpdateKhataTxRequest(
    @SerialName("amount") val amount: Double,
    @SerialName("entry_type") val entryType: String, // "debit" or "credit"
    @SerialName("particulars") val particulars: String? = null,
    @SerialName("payment_mode") val paymentMode: String? = null,
    @SerialName("notes") val notes: String? = null
)

@OptIn(ExperimentalSerializationApi::class)
@androidx.compose.runtime.Immutable
@Serializable
data class ApiPortalPaymentSubmissionDto(
    @SerialName("id") val id: Long = 0L,
    @SerialName("contact_id") val contactId: Long = 0L,
    @SerialName("contact_name") @JsonNames("contact_name", "customer_name") val customerName: String? = null,
    @SerialName("amount") val amount: Double = 0.0,
    @SerialName("payment_mode") val paymentMode: String? = "upi",
    @SerialName("utr_number") val utrNumber: String? = null,
    @SerialName("status") val status: String = "pending_verification",
    @SerialName("notes") val notes: String? = null,
    @SerialName("godown_id") val godownId: Long? = null,
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class ApiChallanWhatsAppResponse(
    @SerialName("whatsapp_text") val whatsappText: String = "",
    @SerialName("customer_phone") val customerPhone: String? = null
)

@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class ApiEInvoiceQrResponse(
    @SerialName("qr_payload") @JsonNames("qr_payload", "qr_string", "qrString") val qrString: String? = null,
    @SerialName("qrString") val qrStringAlt: String? = null,
    @SerialName("irn") val irn: String? = null,
    @SerialName("ack_no") val ackNo: String? = null
)

// --- Phase B: Business Profile, Storefront, WhatsApp Engine, E-Way Config & Auth DTOs ---
@Serializable
data class ApiBusinessProfileDto(
    @SerialName("id") val id: Long = 0L,
    @SerialName("name") val name: String = "",
    @SerialName("trade_name") val tradeName: String? = null,
    @SerialName("gstin") val gstin: String? = null,
    @SerialName("pan") val pan: String? = null,
    @SerialName("mobile") val mobile: String? = null,
    @SerialName("email") val email: String? = null,
    @SerialName("address") val address: String? = null,
    @SerialName("state") val state: String? = null,
    @SerialName("bank_name") val bankName: String? = null,
    @SerialName("bank_account_no") val bankAccountNo: String? = null,
    @SerialName("bank_ifsc") val bankIfsc: String? = null,
    @SerialName("bank_branch") val bankBranch: String? = null,
    @SerialName("vpa") val vpa: String? = null,
    @SerialName("invoice_prefix") val invoicePrefix: String? = null,
    @SerialName("invoice_next_number") val invoiceNextNumber: Long? = null,
    @SerialName("invoice_padding") val invoicePadding: Int? = null,
    @SerialName("terms_and_conditions") val termsAndConditions: String? = null,
    @SerialName("invoice_notes") val invoiceNotes: String? = null,
    @SerialName("signature_image") val signatureImage: String? = null,
    @SerialName("logo_image") val logoImage: String? = null,
    @SerialName("default_credit_period_days") val defaultCreditPeriodDays: Int? = null,
    @SerialName("settings") val settings: ApiBusinessSettingsDto? = null
)

@Serializable
data class ApiUpdateBusinessProfileRequest(
    @SerialName("name") val name: String? = null,
    @SerialName("trade_name") val tradeName: String? = null,
    @SerialName("gstin") val gstin: String? = null,
    @SerialName("mobile") val mobile: String? = null,
    @SerialName("email") val email: String? = null,
    @SerialName("address") val address: String? = null,
    @SerialName("city") val city: String? = null,
    @SerialName("pincode") val pincode: String? = null,
    @SerialName("state") val state: String? = null,
    @SerialName("pan") val pan: String? = null,
    @SerialName("bank_name") val bankName: String? = null,
    @SerialName("bank_account_no") val bankAccountNo: String? = null,
    @SerialName("bank_ifsc") val bankIfsc: String? = null,
    @SerialName("bank_branch") val bankBranch: String? = null,
    @SerialName("vpa") val vpa: String? = null,
    @SerialName("invoice_prefix") val invoicePrefix: String? = null,
    @SerialName("invoice_next_number") val invoiceNextNumber: Long? = null,
    @SerialName("invoice_padding") val invoicePadding: Int? = null,
    @SerialName("terms_and_conditions") val termsAndConditions: String? = null,
    @SerialName("invoice_notes") val invoiceNotes: String? = null,
    @SerialName("signature_image") val signatureImage: String? = null,
    @SerialName("logo_image") val logoImage: String? = null,
    @SerialName("auto_round_off") val autoRoundOff: Boolean? = null,
    @SerialName("negative_stock_policy") val negativeStockPolicy: String? = null,
    @SerialName("settings") val settings: ApiBusinessSettingsDto? = null
)

@Serializable
data class ApiStoreSettingsDto(
    @SerialName("store_slug") val storeSlug: String? = null,
    @SerialName("store_enabled") val storeEnabled: Boolean = false,
    @SerialName("store_banner_url") val storeBannerUrl: String? = null,
    @SerialName("store_description") val storeDescription: String? = null,
    @SerialName("store_min_order") val storeMinOrder: Double? = null,
    @SerialName("store_delivery_terms") val storeDeliveryTerms: String? = null
)

@Serializable
data class ApiEwayConfigDto(
    @SerialName("enabled") val enabled: Boolean = false,
    @SerialName("provider") val provider: String = "sandbox",
    @SerialName("gstin") val gstin: String? = null,
    @SerialName("username") val username: String? = null,
    @SerialName("hasPassword") val hasPassword: Boolean = false,
    @SerialName("clientId") val clientId: String? = null,
    @SerialName("hasClientSecret") val hasClientSecret: Boolean = false,
    @SerialName("environment") val environment: String = "production",
    @SerialName("status") val status: String = "unconfigured",
    @SerialName("lastTestedAt") val lastTestedAt: String? = null,
    @SerialName("isPlatformGspActive") val isPlatformGspActive: Boolean = false,
    @SerialName("sandbox") val sandbox: Boolean = false
) {
    val isSandboxMode: Boolean
        get() = if (environment.isNotBlank()) environment.equals("sandbox", ignoreCase = true) else sandbox
}

@Serializable
data class ApiSaveEwayConfigRequest(
    @SerialName("enabled") val enabled: Boolean,
    @SerialName("provider") val provider: String = "sandbox",
    @SerialName("username") val username: String,
    @SerialName("password") val password: String? = null,
    @SerialName("clientId") val clientId: String? = null,
    @SerialName("clientSecret") val clientSecret: String? = null,
    @SerialName("environment") val environment: String = "production"
)

@Serializable
data class ApiTestEwayConfigRequest(
    @SerialName("username") val username: String,
    @SerialName("password") val password: String? = null,
    @SerialName("provider") val provider: String = "sandbox",
    @SerialName("clientId") val clientId: String? = null,
    @SerialName("clientSecret") val clientSecret: String? = null,
    @SerialName("environment") val environment: String = "production"
)

@Serializable
data class ApiEwayConfigTestResultDto(
    @SerialName("success") val success: Boolean = false,
    @SerialName("status") val status: String? = null,
    @SerialName("mode") val mode: String? = null,
    @SerialName("message") val message: String? = null,
    @SerialName("error") val error: String? = null
)

@Serializable
data class ApiEwayConfigSaveResponse(
    @SerialName("success") val success: Boolean = false,
    @SerialName("message") val message: String? = null,
    @SerialName("testResult") val testResult: ApiEwayConfigTestResultDto? = null,
    @SerialName("config") val config: ApiEwayConfigDto? = null
)

@Serializable
data class ApiChangePasswordRequest(
    @SerialName("currentPassword") val currentPassword: String,
    @SerialName("newPassword") val newPassword: String
)

// --- Phase C & D: Batches, Serials/IMEI, POS Shifts & Portal Link DTOs ---
@androidx.compose.runtime.Immutable
@Serializable
data class ApiProductBatchDto(
    @SerialName("id") val id: Long = 0L,
    @SerialName("product_id") val productId: Long = 0L,
    @SerialName("product_name") val productName: String? = null,
    @SerialName("batch_number") val batchNumber: String = "",
    @SerialName("expiry_date") val expiryDate: String? = null,
    @SerialName("current_quantity") val currentQuantity: Double = 0.0,
    @SerialName("purchase_price") val purchasePrice: Double = 0.0,
    @SerialName("sale_price") val salePrice: Double = 0.0,
    @SerialName("unit") val unit: String? = null,
    @SerialName("days_until_expiry") val daysUntilExpiry: Int? = null,
    @SerialName("risk_level") val riskLevel: String? = null
)

@Serializable
data class ApiNearExpiryBatchesResponse(
    @SerialName("success") val success: Boolean = true,
    @SerialName("count") val count: Int = 0,
    @SerialName("batches") val batches: List<ApiProductBatchDto> = emptyList()
)

@OptIn(ExperimentalSerializationApi::class)
@androidx.compose.runtime.Immutable
@Serializable
data class ApiProductSerialDto(
    @SerialName("id") val id: Long = 0L,
    @SerialName("product_id") val productId: Long = 0L,
    @SerialName("serial_number") val serialNumber: String = "",
    @SerialName("imei_1") @JsonNames("imei_1", "imei_number") val imeiNumber: String? = null,
    @SerialName("imei_2") val imei2: String? = null,
    @SerialName("status") val status: String = "in_stock"
)

@androidx.compose.runtime.Immutable
@Serializable
data class ApiPosShiftLiveStatsDto(
    @SerialName("opening_cash_float") val openingCashFloat: Double = 0.0,
    @SerialName("cash_payments_in") val cashPaymentsIn: Double = 0.0,
    @SerialName("cash_payments_out") val cashPaymentsOut: Double = 0.0,
    @SerialName("cash_expenses_paid") val cashExpensesPaid: Double = 0.0,
    @SerialName("system_expected_cash") val systemExpectedCash: Double = 0.0
)

@androidx.compose.runtime.Immutable
@Serializable
data class ApiPosShiftAuditDto(
    @SerialName("opening_cash_float") val openingCashFloat: Double = 0.0,
    @SerialName("cash_received") val cashReceived: Double = 0.0,
    @SerialName("cash_paid_out") val cashPaidOut: Double = 0.0,
    @SerialName("cash_expenses") val cashExpenses: Double = 0.0,
    @SerialName("cash_drops") val cashDrops: Double = 0.0,
    @SerialName("system_expected_cash") val systemExpectedCash: Double = 0.0,
    @SerialName("physical_counted_cash") val physicalCountedCash: Double = 0.0,
    @SerialName("discrepancy_amount") val discrepancyAmount: Double = 0.0,
    @SerialName("is_balanced") val isBalanced: Boolean = true
)

@OptIn(ExperimentalSerializationApi::class)
@androidx.compose.runtime.Immutable
@Serializable
data class ApiPosShiftDto(
    @SerialName("id") val id: Long = 0L,
    @SerialName("cashier_name") val cashierName: String? = null,
    @SerialName("status") val status: String = "closed",
    @SerialName("opening_cash_float") @JsonNames("opening_cash_float", "opening_cash") val openingCash: Double = 0.0,
    @SerialName("closing_cash_physical") @JsonNames("closing_cash_physical", "closing_cash") val closingCash: Double? = null,
    @SerialName("system_expected_cash") @JsonNames("system_expected_cash", "closing_cash_system", "expected_cash") val expectedCash: Double? = null,
    @SerialName("discrepancy_amount") val discrepancyAmount: Double? = null,
    @SerialName("notes") val notes: String? = null,
    @SerialName("opened_at") val openedAt: String? = null,
    @SerialName("closed_at") val closedAt: String? = null,
    @SerialName("live_stats") val liveStats: ApiPosShiftLiveStatsDto? = null
) {
    val effectiveExpectedCash: Double
        get() = liveStats?.systemExpectedCash ?: expectedCash ?: openingCash
}

@Serializable
data class ApiPosShiftEnvelopeResponse(
    @SerialName("hasOpenShift") val hasOpenShift: Boolean? = null,
    @SerialName("success") val success: Boolean? = null,
    @SerialName("shift") val shift: ApiPosShiftDto? = null,
    @SerialName("audit") val audit: ApiPosShiftAuditDto? = null
)

@Serializable
data class ApiOpenPosShiftRequest(
    @SerialName("cashier_name") val cashierName: String? = null,
    @SerialName("opening_cash_float") val openingCashFloat: Double = 0.0,
    @SerialName("notes") val notes: String? = null
)

@Serializable
data class ApiClosePosShiftRequest(
    @SerialName("shift_id") val shiftId: Long? = null,
    @SerialName("closing_cash_physical") val closingCashPhysical: Double = 0.0,
    @SerialName("notes") val notes: String? = null
)

@Serializable
data class ApiPortalLinkResponse(
    @SerialName("portal_url") val portalUrl: String? = null,
    @SerialName("url") val url: String? = null,
    @SerialName("token") val token: String? = null
)

@Serializable
data class ApiContactTransactionCountsDto(
    @SerialName("invoices") val invoices: Int = 0,
    @SerialName("quotations") val quotations: Int = 0,
    @SerialName("purchases") val purchases: Int = 0,
    @SerialName("purchase_orders") val purchaseOrders: Int = 0,
    @SerialName("payments_in") val paymentsIn: Int = 0,
    @SerialName("payments_out") val paymentsOut: Int = 0,
    @SerialName("credit_notes") val creditNotes: Int = 0,
    @SerialName("debit_notes") val debitNotes: Int = 0,
    @SerialName("khata_transactions") val khataTransactions: Int = 0
)

@Serializable
data class ApiContactTransactionSummaryResponse(
    @SerialName("contact_id") val contactId: Long = 0L,
    @SerialName("party_type") val partyType: String? = null,
    @SerialName("counts") val counts: ApiContactTransactionCountsDto = ApiContactTransactionCountsDto()
)

@Serializable
data class ApiContactTransactionItemDto(
    @SerialName("id") val id: Long = 0L,
    @SerialName("date") val date: String? = null,
    @SerialName("doc_number") val docNumber: String? = null,
    @SerialName("order_number") val orderNumber: String? = null,
    @SerialName("doc_type") val docType: String? = null,
    @SerialName("due_date") val dueDate: String? = null,
    @SerialName("expiry_date") val expiryDate: String? = null,
    @SerialName("amount") val amount: Double = 0.0,
    @SerialName("balance_due") val balanceDue: Double = 0.0,
    @SerialName("status") val status: String? = null,
    @SerialName("payment_status") val paymentStatus: String? = null,
    @SerialName("source") val source: String? = null,
    @SerialName("converted_order_id") val convertedOrderId: Long? = null,
    @SerialName("converted_invoice_number") val convertedInvoiceNumber: String? = null
)

@Serializable
data class ApiContactTransactionsPageResponse(
    @SerialName("items") val items: List<ApiContactTransactionItemDto> = emptyList(),
    @SerialName("total") val total: Int = 0,
    @SerialName("page") val page: Int = 1,
    @SerialName("limit") val limit: Int = 25,
    @SerialName("totalPages") val totalPages: Int = 1
)

@Serializable
data class ApiAvailableCreditItemDto(
    @SerialName("id") val id: Long = 0L,
    @SerialName("source_type") val sourceType: String = "payment",
    @SerialName("receipt_number") val receiptNumber: String? = null,
    @SerialName("credit_note_number") val creditNoteNumber: String? = null,
    @SerialName("date") val date: String? = null,
    @SerialName("original_amount") val originalAmount: Double = 0.0,
    @SerialName("available_amount") val availableAmount: Double = 0.0,
    @SerialName("reason") val reason: String? = null,
    @SerialName("payment_mode") val paymentMode: String? = null
)

@Serializable
data class ApiAvailableCreditsResponse(
    @SerialName("contact_id") val contactId: Long = 0L,
    @SerialName("unallocated_advance") val unallocatedAdvance: Double = 0.0,
    @SerialName("open_credit_notes_total") val openCreditNotesTotal: Double = 0.0,
    @SerialName("total_available_credit") val totalAvailableCredit: Double = 0.0,
    @SerialName("excess_payments") val excessPayments: List<ApiAvailableCreditItemDto> = emptyList(),
    @SerialName("open_credit_notes") val openCreditNotes: List<ApiAvailableCreditItemDto> = emptyList()
)

// --- Enterprise Dual-Tier Telemetry & User Activity DTOs ---
@Serializable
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
    val deviceInfo: Map<String, JsonElement>? = null,
    val context: Map<String, JsonElement>? = null
)

@Serializable
data class ApiClientErrorBatchRequest(
    val events: List<ApiClientErrorEventDto>
)

@Serializable
data class ApiContactActivityDto(
    val id: Long = 0L,
    @SerialName("entity_type") val entityType: String? = null,
    @SerialName("entity_id") val entityId: Long? = null,
    @SerialName("entity_identifier") val entityIdentifier: String? = null,
    @SerialName("operation_type") val operationType: String? = null,
    val description: String = "",
    val amount: Double = 0.0,
    @SerialName("user_name") val userName: String? = null,
    @SerialName("operator_name") val operatorName: String? = null,
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class ApiContactActivitiesResponse(
    val success: Boolean = true,
    val activities: List<ApiContactActivityDto> = emptyList()
)

@Serializable
data class ApiUserAuditChangeDto(
    val field: String = "",
    val label: String = "",
    val before: String = "",
    val after: String = ""
)

@Serializable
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

@Serializable
data class ApiUserAuditLogsResponse(
    val success: Boolean = true,
    val total: Int = 0,
    val logs: List<ApiUserAuditLogDto> = emptyList()
)

@Serializable
data class ApiHealthResponse(
    val status: String? = null,
    val ok: Boolean = false,
    val env: String? = null,
    val db: String? = null
)

@Serializable
data class ApiDashboardOverviewResponse(
    val todaySales: Double = 0.0,
    val totalInvoices: Int = 0,
    val pendingPayment: Double = 0.0,
    val toPayTotal: Double = 0.0,
    val lowStockCount: Int = 0,
    val multiGodownEnabled: Boolean = false,
    val branchHiddenLowStockCount: Int = 0,
    val stockDriftCount: Int = 0
)

// --- Account Deletion DTOs ---
@Serializable
data class ApiDeleteAccountRequest(
    val password: String? = null,
    val otp: String? = null,
    @SerialName("otpChannel") val otpChannel: String? = null,
    @SerialName("confirmPhrase") val confirmPhrase: String = "DELETE",
    @SerialName("confirmDeleteOwnedWorkspacesAndStaff") val confirmDeleteOwnedWorkspacesAndStaff: Boolean = false
)

@Serializable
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

// --- Single-Business Deletion DTO ---
@Serializable
data class ApiDeleteBusinessRequest(
    @SerialName("confirmPhrase") val confirmPhrase: String = "DELETE"
)

// --- Public HSN/SAC Catalog Search DTOs ---
@Serializable
data class ApiHsnSearchItemDto(
    val type: String = "HSN",
    val code: String = "",
    val shortCode: String = "",
    val heading4: String = "",
    val chapter: String = "",
    val name: String = "",
    val category: String = "",
    val gst: Double = 18.0,
    val cgst: Double = 9.0,
    val sgst: Double = 9.0,
    val igst: Double = 18.0,
    val cess: Double = 0.0,
    val notificationRef: String? = null
)

@Serializable
data class ApiHsnSearchResponse(
    val totalMatching: Int = 0,
    val totalCatalog: Int = 0,
    val hsnCount: Int = 0,
    val sacCount: Int = 0,
    val notificationRef: String? = null,
    val lastUpdated: String? = null,
    val items: List<ApiHsnSearchItemDto> = emptyList()
)

// --- Share Report with CA via WhatsApp DTOs ---
@Serializable
data class ApiShareCaReportRequest(
    val phone: String,
    val caName: String = "Tax Consultant / CA",
    val reportType: String = "gstr1",
    val reportTitle: String = "GST & Tax Report",
    val format: String = "pdf",
    val startDate: String? = null,
    val endDate: String? = null,
    val fy: String = "2026-27",
    val periodLabel: String = "Current Period",
    val customNote: String = "",
    val partyTypeOverride: String? = null,
    val contactId: Long? = null,
    val asOfDate: String? = null,
    val noteType: String? = null,
    val status: String? = null,
    val stockStatus: String? = null,
    val nonZeroOnly: Boolean? = null,
    val sortBy: String? = null,
    val sortDir: String? = null
)

@Serializable
data class ApiShareCaReportResponse(
    val ok: Boolean = false,
    val success: Boolean = false,
    val sentViaWeb: Boolean = false,
    val queued: Boolean = false,
    val notConnected: Boolean = false,
    val whatsappUrl: String? = null,
    val filename: String? = null,
    val error: String? = null,
    val webError: String? = null
)

// ==========================================
// AI VOICE BILLING (Sarvam STT + Gemini Ops)
// ==========================================

@Serializable
data class ApiAiCreditsDto(
    val used: Int? = null,
    val remaining: Int? = null,
    @SerialName("total_remaining") val totalRemaining: Int? = null,
    @SerialName("monthly_allowance") val monthlyAllowance: Int = 1000,
    @SerialName("monthly_remaining") val monthlyRemaining: Int = 0,
    @SerialName("topup_remaining") val topupRemaining: Int = 0,
    @SerialName("daily_cap") val dailyCap: Int = 200,
    @SerialName("daily_used") val dailyUsed: Int = 0,
    @SerialName("daily_remaining") val dailyRemaining: Int = 0,
    @SerialName("cycle_end") val cycleEnd: String? = null,
    @SerialName("is_low") val isLow: Boolean = false,
    @SerialName("is_exhausted") val isExhausted: Boolean = false,
    @SerialName("is_daily_limit_reached") val isDailyLimitReached: Boolean = false
) {
    fun effectiveRemaining(): Int = totalRemaining ?: remaining ?: (monthlyRemaining + topupRemaining)
}

@Serializable
data class ApiVoiceBillStatusResponse(
    val enabled: Boolean = true,
    val configured: Boolean = false,
    @SerialName("used_this_month") val usedThisMonth: Int = 0,
    @SerialName("max_duration_sec") val maxDurationSec: Int = 30,
    @SerialName("ai_credits") val aiCredits: ApiAiCreditsDto? = null
)

@Serializable
data class ApiVoiceDraftItem(
    @SerialName("product_id") val productId: Long? = null,
    @SerialName("product_name") val productName: String = "",
    val quantity: String = "1",
    val unit: String = "PCS",
    @SerialName("unit_price") val unitPrice: String = "",
    @SerialName("gst_rate") val gstRate: Double = 0.0,
    @SerialName("hsn_code") val hsnCode: String = "",
    @SerialName("discount_mode") val discountMode: String = "percent",
    @SerialName("discount_percent") val discountPercent: Double = 0.0,
    @SerialName("discount_amount") val discountAmount: Double = 0.0,
    @SerialName("price_source") val priceSource: String = "custom",
    @SerialName("price_basis") val priceBasis: String = "per_unit",
    @SerialName("party_last_price") val partyLastPrice: Double? = null,
    @SerialName("party_last_date") val partyLastDate: String? = null,
    @SerialName("catalog_price") val catalogPrice: Double? = null
)

@Serializable
data class ApiVoiceFinancials(
    @SerialName("items_subtotal") val itemsSubtotal: Double = 0.0,
    @SerialName("item_discounts_total") val itemDiscountsTotal: Double = 0.0,
    @SerialName("discount_amount") val discountAmount: Double = 0.0,
    @SerialName("total_discount") val totalDiscount: Double = 0.0,
    val subtotal: Double = 0.0,
    @SerialName("tax_amount") val taxAmount: Double = 0.0,
    @SerialName("cgst_amount") val cgstAmount: Double = 0.0,
    @SerialName("sgst_amount") val sgstAmount: Double = 0.0,
    @SerialName("igst_amount") val igstAmount: Double = 0.0,
    @SerialName("round_off") val roundOff: Double = 0.0,
    @SerialName("grand_total") val grandTotal: Double = 0.0
)

@Serializable
data class ApiVoiceDraftState(
    @SerialName("contact_id") val contactId: Long? = null,
    @SerialName("customer_name") val customerName: String = "Walk-in Customer",
    val phone: String = "",
    val gstin: String = "",
    val city: String = "",
    val state: String = "",
    @SerialName("is_walk_in") val isWalkIn: Boolean = true,
    @SerialName("invoice_date") val invoiceDate: String = "",
    @SerialName("due_date") val dueDate: String = "",
    @SerialName("order_ref") val orderRef: String = "",
    val notes: String = "",
    @SerialName("invoice_number") val invoiceNumber: String = "",
    @SerialName("tax_mode") val taxMode: String = "split",
    @SerialName("place_of_supply") val placeOfSupply: String = "",
    @SerialName("discount_type") val discountType: String = "none",
    @SerialName("discount_mode") val discountMode: String = "percent",
    @SerialName("discount_value") val discountValue: Double = 0.0,
    @SerialName("discount_amount") val discountAmount: Double = 0.0,
    @SerialName("is_discount_before_tax") val isDiscountBeforeTax: Boolean = true,
    @SerialName("payment_status") val paymentStatus: String = "pending",
    @SerialName("payment_method") val paymentMethod: String = "cash",
    @SerialName("paid_amount") val paidAmount: Double? = null,
    @SerialName("auto_round_off") val autoRoundOff: Boolean = true,
    @SerialName("custom_round_off") val customRoundOff: Double? = null,
    @SerialName("last_edited_line_no") val lastEditedLineNo: Int? = null,
    val items: List<ApiVoiceDraftItem> = emptyList(),
    val financials: ApiVoiceFinancials = ApiVoiceFinancials()
)

@Serializable
data class ApiVoiceWarningCandidate(
    val id: Long? = null,
    val name: String = "",
    val phone: String? = null,
    val sublabel: String? = null,
    val unit: String? = null,
    @SerialName("hsn_code") val hsnCode: String? = null,
    @SerialName("default_price") val defaultPrice: Double? = null,
    @SerialName("gst_rate") val gstRate: Double? = null,
    @SerialName("line_no") val lineNo: Int? = null
)

@Serializable
data class ApiVoiceWarning(
    val code: String = "",
    val message: String = "",
    @SerialName("line_no") val lineNo: Int? = null,
    @SerialName("spoken_price") val spokenPrice: Double? = null,
    @SerialName("party_last_price") val partyLastPrice: Double? = null,
    val qty: Double? = null,
    val unit: String? = null,
    val candidates: List<ApiVoiceWarningCandidate> = emptyList(),
    val options: List<ApiVoiceWarningCandidate> = emptyList()
)

@Serializable
data class ApiVoiceSplitPaymentInfo(
    @SerialName("primary_method") val primaryMethod: String = "",
    @SerialName("primary_amount") val primaryAmount: Double? = null,
    @SerialName("remainder_method") val remainderMethod: String = ""
)

@Serializable
data class ApiVoiceShortcutIntent(
    val intent: String = "", // "khata_payment_in" | "log_expense" | "adjust_stock"
    val amount: Double? = null,
    @SerialName("party_name") val partyName: String? = null,
    @SerialName("category_hint") val categoryHint: String? = null,
    @SerialName("payment_method") val paymentMethod: String? = null,
    @SerialName("item_name") val itemName: String? = null,
    @SerialName("quantity_delta") val quantityDelta: Double? = null,
    val unit: String? = null,
    val notes: String? = null
)

@Serializable
data class ApiPartyItemPriceDto(
    @SerialName("product_id") val productId: Long = 0L,
    @SerialName("product_name") val productName: String = "",
    @SerialName("last_price") val lastPrice: Double? = null,
    @SerialName("last_sold_price") val lastSoldPrice: Double? = null,
    @SerialName("custom_price") val customPrice: Double? = null,
    @SerialName("last_date") val lastDate: String? = null,
    @SerialName("default_price") val defaultPrice: Double = 0.0,
    val unit: String? = null
)

@Serializable
data class ApiVoiceBillResponse(
    val success: Boolean = false,
    val transcript: String = "",
    @SerialName("detected_language") val detectedLanguage: String? = null,
    @SerialName("language_probability") val languageProbability: Double? = null,
    @SerialName("latency_ms") val latencyMs: Long = 0L,
    val ops: List<JsonElement> = emptyList(),
    @SerialName("updated_draft") val updatedDraft: ApiVoiceDraftState? = null,
    @SerialName("diff_summary") val diffSummary: List<String> = emptyList(),
    val warnings: List<ApiVoiceWarning> = emptyList(),
    @SerialName("pending_action") val pendingAction: String? = null,
    @SerialName("requires_confirm_clear") val requiresConfirmClear: Boolean = false,
    @SerialName("split_payment_info") val splitPaymentInfo: ApiVoiceSplitPaymentInfo? = null,
    @SerialName("shortcut_intent") val shortcutIntent: ApiVoiceShortcutIntent? = null,
    @SerialName("ai_credits") val aiCredits: ApiAiCreditsDto? = null,
    val error: String? = null,
    val code: String? = null
)

@Serializable
data class ApiVoiceTextRequest(
    val text: String,
    @SerialName("language_code") val languageCode: String = "unknown",
    @SerialName("output_script") val outputScript: String = "english",
    @SerialName("stt_mode") val sttMode: String = "translit",
    @SerialName("voice_session_id") val voiceSessionId: String? = null,
    val source: String = "android_apk",
    @SerialName("draft_state") val draftState: ApiVoiceDraftState = ApiVoiceDraftState()
)

// ==========================================
// AI DOCUMENT SCAN / OCR DTOs
// ==========================================

@Serializable
data class ApiAiScanStatusResponse(
    val enabled: Boolean = true,
    val configured: Boolean = true,
    val modes: List<String> = emptyList(),
    @SerialName("max_pages") val maxPages: Int = 4,
    @SerialName("max_file_mb") val maxFileMb: Int = 8,
    @SerialName("ai_credits") val aiCredits: ApiAiCreditsDto? = null
)

@Serializable
data class ApiScanMathAudit(
    @SerialName("computed_total") val computedTotal: Double = 0.0,
    @SerialName("printed_total") val printedTotal: Double? = null,
    val delta: Double = 0.0,
    @SerialName("is_balanced") val isBalanced: Boolean = true
)

@Serializable
data class ApiScanPartyDto(
    @SerialName("matched_contact_id") val matchedContactId: Long? = null,
    val name: String = "",
    val phone: String = "",
    val gstin: String = "",
    @SerialName("gstin_valid") val gstinValid: Boolean = false,
    val state: String = "",
    @SerialName("match_type") val matchType: String = "none"
)

@Serializable
data class ApiScanItemDto(
    @SerialName("line_no") val lineNo: Int = 0,
    @SerialName("product_id") val productId: Long? = null,
    @SerialName("product_name") val productName: String = "",
    @SerialName("scanned_name") val scannedName: String = "",
    @SerialName("match_score") val matchScore: Double = 0.0,
    @SerialName("match_source") val matchSource: String = "ocr",
    val quantity: Double = 1.0,
    val unit: String = "PCS",
    @SerialName("unit_price") val unitPrice: Double = 0.0,
    val mrp: Double? = null,
    @SerialName("gst_rate") val gstRate: Double = 0.0,
    @SerialName("hsn_code") val hsnCode: String = "",
    @SerialName("batch_number") val batchNumber: String? = null,
    @SerialName("expiry_date") val expiryDate: String? = null,
    @SerialName("discount_percent") val discountPercent: Double = 0.0,
    @SerialName("discount_amount") val discountAmount: Double = 0.0,
    @SerialName("is_tax_inclusive") val isTaxInclusive: Boolean = false,
    val confidence: Int = 80,
    @SerialName("price_hint") val priceHint: String? = null,
    val candidates: List<ApiVoiceWarningCandidate> = emptyList()
)

@Serializable
data class ApiScanExpenseDto(
    @SerialName("vendor_name") val vendorName: String = "",
    @SerialName("vendor_gstin") val vendorGstin: String = "",
    @SerialName("gstin_valid") val gstinValid: Boolean = false,
    @SerialName("receipt_number") val receiptNumber: String = "",
    @SerialName("expense_date") val expenseDate: String? = null,
    val amount: Double = 0.0,
    @SerialName("tax_rate") val taxRate: Double = 0.0,
    @SerialName("gst_amount") val gstAmount: Double = 0.0,
    @SerialName("hsn_code") val hsnCode: String = "",
    @SerialName("payment_mode") val paymentMode: String = "cash",
    @SerialName("suggested_category_id") val suggestedCategoryId: Long? = null,
    @SerialName("suggested_category_name") val suggestedCategoryName: String = "Misc Expense",
    @SerialName("itc_eligibility") val itcEligibility: String = "ineligible_17_5",
    @SerialName("expense_nature") val expenseNature: String = "indirect",
    val notes: String = ""
)

@Serializable
data class ApiScanExpenseCategoryOption(
    val id: Long = 0L,
    val name: String = "",
    val type: String = "indirect"
)

@Serializable
data class ApiScanCatalogItemDto(
    @SerialName("line_no") val lineNo: Int = 0,
    val name: String = "",
    val sku: String? = null,
    val barcode: String? = null,
    @SerialName("hsn_code") val hsnCode: String = "",
    val unit: String = "PCS",
    val mrp: Double? = null,
    @SerialName("purchase_price") val purchasePrice: Double? = null,
    @SerialName("default_price") val defaultPrice: Double = 0.0,
    @SerialName("gst_rate") val gstRate: Double = 0.0,
    @SerialName("is_tax_included") val isTaxIncluded: Boolean = false,
    @SerialName("category_hint") val categoryHint: String? = null,
    @SerialName("already_exists") val alreadyExists: Boolean = false,
    @SerialName("matched_product_id") val matchedProductId: Long? = null,
    @SerialName("existing_default_price") val existingDefaultPrice: Double? = null,
    @SerialName("price_diff_pct") val priceDiffPct: Double? = null,
    val confidence: Int = 80
)

@Serializable
data class ApiAiScanResponse(
    val success: Boolean = false,
    val mode: String = "sales_bill",
    @SerialName("pages_scanned") val pagesScanned: Int = 1,
    @SerialName("model_used") val modelUsed: String? = null,
    @SerialName("latency_ms") val latencyMs: Long = 0L,
    @SerialName("overall_confidence") val overallConfidence: Int = 0,
    @SerialName("doc_number") val docNumber: String? = null,
    @SerialName("doc_date") val docDate: String? = null,
    @SerialName("tax_mode") val taxMode: String = "split",
    @SerialName("payment_status") val paymentStatus: String = "pending",
    @SerialName("payment_method") val paymentMethod: String = "cash",
    @SerialName("paid_amount") val paidAmount: Double = 0.0,
    @SerialName("freight_charges") val freightCharges: Double = 0.0,
    val party: ApiScanPartyDto? = null,
    val supplier: ApiScanPartyDto? = null,
    val items: List<ApiScanItemDto> = emptyList(),
    val financials: ApiVoiceFinancials? = null,
    @SerialName("math_audit") val mathAudit: ApiScanMathAudit? = null,
    @SerialName("voice_draft") val voiceDraft: ApiVoiceDraftState? = null,
    val expense: ApiScanExpenseDto? = null,
    val categories: List<ApiScanExpenseCategoryOption> = emptyList(),
    @SerialName("supplier_name") val supplierName: String? = null,
    @SerialName("effective_date") val effectiveDate: String? = null,
    @SerialName("catalog_items") val catalogItems: List<ApiScanCatalogItemDto> = emptyList(),
    @SerialName("existing_count") val existingCount: Int = 0,
    @SerialName("new_count") val newCount: Int = 0,
    val warnings: List<ApiVoiceWarning> = emptyList(),
    val notes: String = "",
    @SerialName("ai_credits") val aiCredits: ApiAiCreditsDto? = null,
    val error: String? = null,
    val code: String? = null
)

// ── Phase 3: Live Reports & Revenue Intelligence JSON DTOs ─────────────────
@Serializable
data class ApiReportPeriodDto(
    val startDate: String? = null,
    val endDate: String? = null
)

@Serializable
data class ApiFinancialSummaryCustomerDto(
    val totalSales: Double = 0.0,
    val periodSales: Double = 0.0,
    val periodTaxable: Double = 0.0,
    val totalTaxable: Double = 0.0,
    val totalTax: Double = 0.0,
    val invoicesCount: Int = 0,
    val periodInvoicesCount: Int = 0,
    val totalPaymentsIn: Double = 0.0,
    val periodPaymentsIn: Double = 0.0,
    val totalCreditNotes: Double = 0.0,
    val periodCreditNotes: Double = 0.0,
    val netReceivable: Double = 0.0,
    val allTimeReceivable: Double = 0.0,
    val asOfReceivable: Double = 0.0
)

@Serializable
data class ApiFinancialSummarySupplierDto(
    val totalPurchases: Double = 0.0,
    val periodPurchases: Double = 0.0,
    val totalTaxable: Double = 0.0,
    val periodTaxable: Double = 0.0,
    val totalItc: Double = 0.0,
    val periodItc: Double = 0.0,
    val billsCount: Int = 0,
    val periodBillsCount: Int = 0,
    val totalPaymentsOut: Double = 0.0,
    val periodPaymentsOut: Double = 0.0,
    val totalDebitNotes: Double = 0.0,
    val periodDebitNotes: Double = 0.0,
    val netPayable: Double = 0.0,
    val allTimePayable: Double = 0.0,
    val asOfPayable: Double = 0.0
)

@Serializable
data class ApiFinancialSummaryInventoryDto(
    val costValuation: Double = 0.0,
    val retailValuation: Double = 0.0,
    val unrealizedMargin: Double = 0.0,
    val marginPercentage: Double = 0.0,
    val totalProducts: Int = 0,
    val lowStockCount: Int = 0,
    val outOfStockCount: Int = 0,
    val negativeStockCount: Int = 0
)

@Serializable
data class ApiFinancialSummaryCountsDto(
    val customers: Int = 0,
    val suppliers: Int = 0,
    val activePeriodParties: Int = 0,
    val totalParties: Int = 0
)

@Serializable
data class ApiFinancialSummaryResponse(
    val businessId: Long = 0L,
    val customerReceivable: ApiFinancialSummaryCustomerDto = ApiFinancialSummaryCustomerDto(),
    val supplierPayable: ApiFinancialSummarySupplierDto = ApiFinancialSummarySupplierDto(),
    val netKhataPosition: Double = 0.0,
    val inventory: ApiFinancialSummaryInventoryDto = ApiFinancialSummaryInventoryDto(),
    val counts: ApiFinancialSummaryCountsDto = ApiFinancialSummaryCountsDto()
)

@Serializable
data class ApiProfitLossSummaryDto(
    val grossSalesRevenue: Double = 0.0,
    val grossInvoiceValue: Double = 0.0,
    val totalSalesTax: Double = 0.0,
    val totalRoundOff: Double = 0.0,
    val salesReturns: Double = 0.0,
    val netSalesRevenue: Double = 0.0,
    val totalInwardPurchases: Double = 0.0,
    val purchasesGross: Double = 0.0,
    val netInwardPurchases: Double = 0.0,
    val costOfGoodsSold: Double = 0.0,
    val directExpenses: Double = 0.0,
    val indirectExpenses: Double = 0.0,
    val totalOperatingExpenses: Double = 0.0,
    val grossProfit: Double = 0.0,
    val grossMarginPercentage: Double = 0.0,
    val netProfit: Double = 0.0,
    val netMarginPercentage: Double = 0.0,
    val estimatedItemCogs: Double = 0.0,
    val estimatedItemMargin: Double = 0.0,
    val estimatedItemMarginPct: Double = 0.0
)

@Serializable
data class ApiProfitLossExpenseRowDto(
    val categoryName: String = "",
    val categoryType: String = "indirect",
    val voucherCount: Int = 0,
    val amount: Double = 0.0
)

@Serializable
data class ApiProfitLossResponse(
    val businessId: Long = 0L,
    val period: ApiReportPeriodDto? = null,
    val summary: ApiProfitLossSummaryDto = ApiProfitLossSummaryDto(),
    val expenseBreakdown: List<ApiProfitLossExpenseRowDto> = emptyList()
)

@Serializable
data class ApiItemSalesRowDto(
    val productId: Long = 0L,
    val productName: String = "",
    val sku: String? = null,
    val hsnCode: String? = null,
    val unit: String = "PCS",
    val currentStock: Double = 0.0,
    val invoiceCount: Int = 0,
    val qtySold: Double = 0.0,
    val avgSellingRate: Double = 0.0,
    val taxableSales: Double = 0.0,
    val taxAmount: Double = 0.0,
    val totalRevenue: Double = 0.0,
    val estimatedCost: Double? = null,
    val grossProfit: Double? = null,
    val marginPercentage: Double? = null
)

@Serializable
data class ApiItemSalesSummaryDto(
    val totalItemsSold: Int = 0,
    val totalUnitsSold: Double = 0.0,
    val totalTaxableSales: Double = 0.0,
    val totalTaxAmount: Double = 0.0,
    val totalCost: Double? = null,
    val totalGrossProfit: Double? = null,
    val avgMarginPercentage: Double? = null
)

@Serializable
data class ApiItemSalesResponse(
    val businessId: Long = 0L,
    val period: ApiReportPeriodDto? = null,
    val summary: ApiItemSalesSummaryDto = ApiItemSalesSummaryDto(),
    val rows: List<ApiItemSalesRowDto> = emptyList()
)

@Serializable
data class ApiPurchaseRegisterRowDto(
    val id: Long = 0L,
    val purchaseNumber: String? = null,
    val supplierInvoiceNo: String? = null,
    val purchaseDate: String? = null,
    val contactId: Long? = null,
    val supplierName: String? = null,
    val supplierPhone: String? = null,
    val taxableAmount: Double = 0.0,
    val taxAmount: Double = 0.0,
    val totalAmount: Double = 0.0,
    val paidAmount: Double = 0.0,
    val balanceDue: Double = 0.0,
    val paymentStatus: String? = null,
    val paymentMethod: String? = null,
    val itemCount: Int = 0,
    val itemsSummary: String? = null
)

@Serializable
data class ApiPurchaseRegisterSummaryDto(
    val totalBills: Int = 0,
    val totalTaxableAmount: Double = 0.0,
    val totalTaxAmount: Double = 0.0,
    val totalGrandAmount: Double = 0.0,
    val totalPaidAmount: Double = 0.0,
    val totalUnpaidAmount: Double = 0.0
)

@Serializable
data class ApiPurchaseRegisterResponse(
    val businessId: Long = 0L,
    val period: ApiReportPeriodDto? = null,
    val summary: ApiPurchaseRegisterSummaryDto = ApiPurchaseRegisterSummaryDto(),
    val purchases: List<ApiPurchaseRegisterRowDto> = emptyList()
)
