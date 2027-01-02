package com.digitalchopda.shared.network

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.timeout
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.client.statement.readRawBytes
import io.ktor.http.HttpHeaders
import io.ktor.http.isSuccess
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

data class ApiResultResponse<T>(
    val statusCode: Int,
    val data: T? = null,
    val errorText: String? = null,
    val bytesData: ByteArray? = null,
    val responseHeaders: Map<String, String> = emptyMap()
) {
    val isSuccessful: Boolean get() = statusCode in 200..299
    fun code(): Int = statusCode
    fun body(): T? = data
    fun errorBodyText(): String? = errorText
    fun header(name: String): String? =
        responseHeaders.entries.firstOrNull { it.key.equals(name, ignoreCase = true) }?.value
}

fun Any?.toJsonElement(): JsonElement = when (this) {
    null -> JsonNull
    is JsonElement -> this
    is Boolean -> JsonPrimitive(this)
    is Number -> JsonPrimitive(this)
    is String -> JsonPrimitive(this)
    is Map<*, *> -> JsonObject(entries.associate { (k, v) -> k.toString() to v.toJsonElement() })
    is Iterable<*> -> JsonArray(map { it.toJsonElement() })
    else -> JsonPrimitive(toString())
}

fun Map<String, Any?>.toJsonElementMap(): Map<String, JsonElement> =
    entries.associate { (k, v) -> k to v.toJsonElement() }

fun extractApiError(raw: String?, fallback: String): String {
    if (raw.isNullOrBlank()) return fallback
    return runCatching {
        val obj = ChopdaHttpClient.jsonConfig.parseToJsonElement(raw).jsonObject
        val msg = obj["error"]?.jsonPrimitive?.content ?: obj["message"]?.jsonPrimitive?.content
        msg?.takeIf { it.isNotBlank() && it != "null" }
    }.getOrNull() ?: fallback
}

fun extractExistingPartyIdFromConflict(raw: String?): Long? {
    if (raw.isNullOrBlank()) return null
    return runCatching {
        val obj = ChopdaHttpClient.jsonConfig.parseToJsonElement(raw).jsonObject
        val existingObj = obj["existingParty"]?.jsonObject ?: obj["existing_party"]?.jsonObject ?: return@runCatching null
        existingObj["id"]?.jsonPrimitive?.content?.toLongOrNull()?.takeIf { it > 0L }
    }.getOrNull()
}

/**
 * Full 120+ endpoint Ktor KMP API service with 100% parity to Android Retrofit `DigitalChopdaApiService`.
 */
class ChopdaApiService(
    private val httpClientProvider: () -> HttpClient,
    private val onUnauthorizedRefresh: (suspend () -> Boolean)? = null
) {
    constructor(httpClient: HttpClient) : this({ httpClient }, null)

    private val http: HttpClient get() = httpClientProvider()

    private suspend inline fun <reified T> executeJson(
        allowRefresh: Boolean = true,
        crossinline call: suspend () -> HttpResponse
    ): ApiResultResponse<T> {
        return try {
            var res = call()
            val refreshFn = onUnauthorizedRefresh
            if (res.status.value == 401 && allowRefresh && refreshFn != null) {
                val refreshed = runCatching { refreshFn.invoke() }.getOrDefault(false)
                if (refreshed) {
                    res = call()
                }
            }
            if (res.status.isSuccess()) {
                val parsedRes = runCatching { res.body<T>() }
                if (parsedRes.isFailure) {
                    val err = parsedRes.exceptionOrNull()
                    com.digitalchopda.shared.platformLog("E", "ChopdaApi", "JSON parse error (${res.status.value}): ${err?.message}")
                    ApiResultResponse(statusCode = res.status.value, data = null, errorText = err?.message ?: "JSON parse error")
                } else {
                    ApiResultResponse(
                        statusCode = res.status.value,
                        data = parsedRes.getOrNull(),
                        responseHeaders = res.headers.entries().associate { (k, v) -> k to v.joinToString(",") }
                    )
                }
            } else {
                val err = runCatching { res.bodyAsText() }.getOrNull()
                ApiResultResponse(statusCode = res.status.value, errorText = err)
            }
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            com.digitalchopda.shared.platformLog("E", "ChopdaApi", "Network error: ${e.message}")
            ApiResultResponse(statusCode = 0, errorText = e.message ?: "Network error")
        }
    }

    private suspend inline fun executeBytes(
        allowRefresh: Boolean = true,
        crossinline call: suspend () -> HttpResponse
    ): ApiResultResponse<ByteArray> {
        return try {
            var res = call()
            val refreshFn = onUnauthorizedRefresh
            if (res.status.value == 401 && allowRefresh && refreshFn != null) {
                val refreshed = runCatching { refreshFn.invoke() }.getOrDefault(false)
                if (refreshed) {
                    res = call()
                }
            }
            if (res.status.isSuccess()) {
                val bytes = res.readRawBytes()
                ApiResultResponse(statusCode = res.status.value, data = bytes, bytesData = bytes)
            } else {
                val err = runCatching { res.bodyAsText() }.getOrNull()
                ApiResultResponse(statusCode = res.status.value, errorText = err)
            }
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            ApiResultResponse(statusCode = 0, errorText = e.message)
        }
    }

    private fun io.ktor.client.request.HttpRequestBuilder.applyBusinessIdOverride(businessIdOverride: Long?) {
        if (businessIdOverride != null && businessIdOverride > 0L) {
            headers.remove(ChopdaHttpClient.HEADER_TENANT_BUSINESS_ID)
            headers.append(ChopdaHttpClient.HEADER_TENANT_BUSINESS_ID, businessIdOverride.toString())
        }
    }

    // --- Authentication ---
    suspend fun login(request: ApiLoginRequest): ApiResultResponse<ApiLoginResponse> =
        executeJson(allowRefresh = false) { http.post("auth/login") { setBody(request) } }

    suspend fun sendOtp(request: ApiSendOtpRequest): ApiResultResponse<ApiSendOtpResponse> =
        executeJson { http.post("auth/send-otp") { setBody(request) } }

    suspend fun verifyOtp(request: ApiVerifyOtpRequest): ApiResultResponse<ApiLoginResponse> =
        executeJson { http.post("auth/verify-otp") { setBody(request) } }

    suspend fun sendEmailOtp(request: ApiSendEmailOtpRequest): ApiResultResponse<ApiSendEmailOtpResponse> =
        executeJson { http.post("auth/send-email-otp") { setBody(request) } }

    suspend fun verifyEmailOtp(request: ApiVerifyEmailOtpRequest): ApiResultResponse<ApiLoginResponse> =
        executeJson { http.post("auth/verify-email-otp") { setBody(request) } }

    suspend fun register(request: ApiRegisterRequest): ApiResultResponse<ApiLoginResponse> =
        executeJson { http.post("auth/register") { setBody(request) } }

    suspend fun resetPassword(request: ApiResetPasswordRequest): ApiResultResponse<ApiGenericSuccessResponse> =
        executeJson { http.post("auth/reset-password") { setBody(request) } }

    suspend fun getMe(): ApiResultResponse<ApiLoginResponse> =
        executeJson { http.get("auth/me") }

    suspend fun refreshToken(refreshToken: String): ApiResultResponse<ApiLoginResponse> =
        executeJson(allowRefresh = false) { http.post("auth/refresh") { setBody(mapOf("refreshToken" to refreshToken)) } }

    suspend fun lookupPublicGstin(gstin: String, refresh: Boolean = false): ApiResultResponse<ApiGstinLookupResponse> =
        executeJson { http.get("auth/gstin-lookup/$gstin") { if (refresh) parameter("refresh", true) } }

    suspend fun changePassword(request: ApiChangePasswordRequest): ApiResultResponse<Map<String, JsonElement>> =
        executeJson { http.post("auth/change-password") { setBody(request) } }

    suspend fun requestAccountDeletionOtp(): ApiResultResponse<ApiGenericSuccessResponse> =
        executeJson { http.post("account/deletion-otp") }

    suspend fun downloadAccountBackupZip(): ApiResultResponse<ByteArray> =
        executeBytes {
            http.get("account/export-all.zip") {
                header(HttpHeaders.Accept, "application/zip")
            }
        }

    suspend fun deleteAccount(request: ApiDeleteAccountRequest): ApiResultResponse<ApiDeleteAccountResponse> =
        executeJson { http.post("account/delete") { setBody(request) } }

    // --- Catalog / Products ---
    suspend fun getProducts(
        categoryId: Long? = null,
        itemType: String? = null,
        query: String? = null,
        gstRate: Double? = null,
        stockFilter: String? = null,
        page: Int? = null,
        limit: Int? = null
    ): ApiResultResponse<List<ApiProductDto>> =
        executeJson {
            http.get("products") {
                if (categoryId != null && categoryId > 0L) parameter("category_id", categoryId)
                if (!itemType.isNullOrBlank()) parameter("item_type", itemType)
                if (!query.isNullOrBlank()) parameter("q", query)
                if (gstRate != null) parameter("gst_rate", gstRate)
                if (!stockFilter.isNullOrBlank()) parameter("stock_filter", stockFilter)
                if (page != null && page > 0) parameter("page", page)
                if (limit != null && limit > 0) parameter("limit", limit)
            }
        }

    suspend fun getProductsSummary(): ApiResultResponse<ApiProductsSummaryResponse> =
        executeJson { http.get("products/summary") }

    suspend fun searchProducts(query: String): ApiResultResponse<List<ApiProductDto>> =
        executeJson { http.get("products/search") { parameter("q", query) } }

    suspend fun createProduct(
        request: ApiCreateProductRequest,
        businessIdOverride: Long? = null
    ): ApiResultResponse<ApiProductDto> =
        executeJson {
            http.post("products") {
                applyBusinessIdOverride(businessIdOverride)
                setBody(request)
            }
        }

    suspend fun updateProduct(
        id: Long,
        request: ApiCreateProductRequest,
        businessIdOverride: Long? = null
    ): ApiResultResponse<ApiProductDto> =
        executeJson {
            http.patch("products/$id") {
                applyBusinessIdOverride(businessIdOverride)
                setBody(request)
            }
        }

    suspend fun deleteProduct(id: Long): ApiResultResponse<Map<String, JsonElement>> =
        executeJson { http.delete("products/$id") }

    suspend fun getProductByBarcode(barcode: String): ApiResultResponse<ApiProductDto> =
        executeJson { http.get("products/barcode/$barcode") }

    suspend fun getProductCategories(): ApiResultResponse<List<ApiProductCategoryDto>> =
        executeJson { http.get("products/categories") }

    suspend fun createProductCategory(request: ApiCreateCategoryRequest): ApiResultResponse<ApiProductCategoryDto> =
        executeJson { http.post("products/categories") { setBody(request) } }

    suspend fun downloadProductCatalogPdf(
        q: String? = null,
        categoryId: Long? = null,
        gstRate: Double? = null,
        itemType: String? = null,
        stockStatus: String? = null
    ): ApiResultResponse<ByteArray> =
        executeBytes {
            http.get("products/catalog.pdf") {
                header(HttpHeaders.Accept, "application/pdf")
                header(HttpHeaders.CacheControl, "no-store, no-cache")
                if (!q.isNullOrBlank()) parameter("q", q)
                if (categoryId != null && categoryId > 0L) parameter("category_id", categoryId)
                if (gstRate != null) parameter("gst_rate", gstRate)
                if (!itemType.isNullOrBlank()) parameter("item_type", itemType)
                if (!stockStatus.isNullOrBlank()) parameter("stock_status", stockStatus)
            }
        }

    // --- Parties / Contacts ---
    suspend fun getContacts(
        query: String? = null,
        page: Int? = null,
        limit: Int? = null
    ): ApiResultResponse<List<ApiContactDto>> =
        executeJson {
            http.get("contacts") {
                if (!query.isNullOrBlank()) parameter("q", query)
                if (page != null && page > 0) parameter("page", page)
                if (limit != null && limit > 0) parameter("limit", limit)
            }
        }

    suspend fun createContact(
        request: ApiCreateContactRequest,
        businessIdOverride: Long? = null
    ): ApiResultResponse<ApiContactDto> =
        executeJson {
            http.post("contacts") {
                applyBusinessIdOverride(businessIdOverride)
                setBody(request)
            }
        }

    suspend fun updateContact(id: Long, request: ApiCreateContactRequest): ApiResultResponse<ApiContactDto> =
        executeJson { http.patch("contacts/$id") { setBody(request) } }

    suspend fun deleteContact(id: Long, archive: Boolean? = null): ApiResultResponse<Map<String, JsonElement>> =
        executeJson { http.delete("contacts/$id") { if (archive != null) parameter("archive", archive) } }

    suspend fun lookupGstin(gstin: String, refresh: Boolean = false): ApiResultResponse<ApiGstinLookupResponse> =
        executeJson { http.get("contacts/gstin-lookup/$gstin") { if (refresh) parameter("refresh", true) } }

    suspend fun getContactPortalLink(contactId: Long): ApiResultResponse<ApiPortalLinkResponse> =
        executeJson { http.get("contacts/$contactId/portal-link") }

    suspend fun getContactTransactionSummary(contactId: Long): ApiResultResponse<ApiContactTransactionSummaryResponse> =
        executeJson { http.get("contacts/$contactId/transactions/summary") }

    suspend fun getContactTransactions(
        contactId: Long,
        section: String,
        page: Int = 1,
        limit: Int = 25
    ): ApiResultResponse<ApiContactTransactionsPageResponse> =
        executeJson {
            http.get("contacts/$contactId/transactions/$section") {
                parameter("page", page)
                parameter("limit", limit)
            }
        }

    suspend fun getContactActivities(contactId: Long, limit: Int = 50): ApiResultResponse<ApiContactActivitiesResponse> =
        executeJson { http.get("contacts/$contactId/activities") { parameter("limit", limit) } }

    suspend fun getContactAddresses(contactId: Long): ApiResultResponse<List<ApiContactAddressDto>> =
        executeJson { http.get("contacts/$contactId/addresses") }

    suspend fun createContactAddress(contactId: Long, request: ApiUpsertContactAddressRequest): ApiResultResponse<ApiContactAddressDto> =
        executeJson { http.post("contacts/$contactId/addresses") { setBody(request) } }

    suspend fun updateContactAddress(contactId: Long, addrId: Long, request: ApiUpsertContactAddressRequest): ApiResultResponse<ApiContactAddressDto> =
        executeJson { http.patch("contacts/$contactId/addresses/$addrId") { setBody(request) } }

    suspend fun deleteContactAddress(contactId: Long, addrId: Long): ApiResultResponse<Map<String, JsonElement>> =
        executeJson { http.delete("contacts/$contactId/addresses/$addrId") }

    // --- Orders & Invoicing ---
    suspend fun getOrders(
        status: String? = null,
        paymentStatus: String? = null,
        fulfillmentStatus: String? = null,
        source: String? = null,
        dateFrom: String? = null,
        dateTo: String? = null,
        contactId: Long? = null,
        isInvoice: Boolean? = null,
        query: String? = null,
        page: Int? = null,
        limit: Int? = null,
        lite: Boolean = false
    ): ApiResultResponse<List<ApiOrderDto>> =
        executeJson {
            http.get("orders") {
                if (!status.isNullOrBlank()) parameter("status", status)
                if (!paymentStatus.isNullOrBlank()) parameter("payment_status", paymentStatus)
                if (!fulfillmentStatus.isNullOrBlank()) parameter("fulfillment_status", fulfillmentStatus)
                if (!source.isNullOrBlank()) parameter("source", source)
                if (!dateFrom.isNullOrBlank()) parameter("date_from", dateFrom)
                if (!dateTo.isNullOrBlank()) parameter("date_to", dateTo)
                if (contactId != null && contactId > 0L) parameter("contact_id", contactId)
                if (isInvoice != null) parameter("is_invoice", isInvoice.toString())
                if (!query.isNullOrBlank()) parameter("q", query)
                if (page != null) parameter("page", page)
                if (limit != null) parameter("limit", limit)
                if (lite) parameter("lite", "1")
            }
        }

    suspend fun getOrdersStats(
        paymentStatus: String? = null,
        fulfillmentStatus: String? = null,
        source: String? = null,
        dateFrom: String? = null,
        dateTo: String? = null,
        contactId: Long? = null,
        isInvoice: Boolean? = true,
        query: String? = null
    ): ApiResultResponse<ApiOrdersStatsResponse> =
        executeJson {
            http.get("orders/stats") {
                if (!paymentStatus.isNullOrBlank()) parameter("payment_status", paymentStatus)
                if (!fulfillmentStatus.isNullOrBlank()) parameter("fulfillment_status", fulfillmentStatus)
                if (!source.isNullOrBlank()) parameter("source", source)
                if (!dateFrom.isNullOrBlank()) parameter("date_from", dateFrom)
                if (!dateTo.isNullOrBlank()) parameter("date_to", dateTo)
                if (contactId != null && contactId > 0L) parameter("contact_id", contactId)
                if (isInvoice != null) parameter("is_invoice", isInvoice.toString())
                if (!query.isNullOrBlank()) parameter("q", query)
            }
        }

    suspend fun getBillingHubSummary(): ApiResultResponse<ApiBillingHubSummaryResponse> =
        executeJson { http.get("billing/hub-summary") }

    suspend fun getOrderDetail(orderId: Long): ApiResultResponse<ApiOrderDto> =
        executeJson { http.get("orders/$orderId") }

    suspend fun createOrder(
        request: ApiCreateOrderRequest,
        businessIdOverride: Long? = null
    ): ApiResultResponse<ApiOrderDto> =
        executeJson {
            http.post("orders") {
                applyBusinessIdOverride(businessIdOverride)
                setBody(request)
            }
        }

    suspend fun updateOrder(
        id: Long,
        request: ApiCreateOrderRequest,
        businessIdOverride: Long? = null
    ): ApiResultResponse<ApiOrderDto> =
        executeJson {
            http.put("orders/$id") {
                applyBusinessIdOverride(businessIdOverride)
                setBody(request)
            }
        }

    suspend fun updateOrderStatus(id: Long, request: Map<String, String>): ApiResultResponse<ApiOrderDto> =
        executeJson { http.patch("orders/$id") { setBody(request) } }

    suspend fun deleteOrder(id: Long): ApiResultResponse<Map<String, JsonElement>> =
        executeJson { http.delete("orders/$id") }

    suspend fun getOrderImpact(id: Long): ApiResultResponse<ApiOrderImpactResponse> =
        executeJson { http.get("orders/$id/impact") }

    suspend fun getNextInvoiceNumber(): ApiResultResponse<ApiNextNumberResponse> =
        executeJson { http.get("orders/next-number") }

    suspend fun getOrdersSummary(): ApiResultResponse<ApiOrdersSummaryResponse> =
        executeJson { http.get("orders/summary") }

    suspend fun getOrderActivities(orderId: Long, limit: Int = 50): ApiResultResponse<ApiContactActivitiesResponse> =
        executeJson { http.get("orders/$orderId/activities") { parameter("limit", limit) } }

    suspend fun getOrderPdf(id: Long, template: String? = null): ApiResultResponse<ByteArray> =
        executeBytes {
            http.get("orders/$id/pdf") {
                header(HttpHeaders.Accept, "application/pdf")
                header(HttpHeaders.CacheControl, "no-store, no-cache")
                if (!template.isNullOrBlank()) parameter("template", template)
            }
        }

    suspend fun getOrderShippingLabelPdf(id: Long): ApiResultResponse<ByteArray> =
        executeBytes {
            http.get("orders/$id/shipping-label/pdf") {
                header(HttpHeaders.Accept, "application/pdf")
                header(HttpHeaders.CacheControl, "no-store, no-cache")
            }
        }

    suspend fun getOrderEInvoiceQr(orderId: Long): ApiResultResponse<ApiEInvoiceQrResponse> =
        executeJson { http.get("orders/$orderId/einvoice/qr") }

    suspend fun getOrderEInvoicePayload(orderId: Long): ApiResultResponse<Map<String, JsonElement>> =
        executeJson { http.get("orders/$orderId/einvoice/payload") }

    // --- Dashboard & Settings Status ---
    suspend fun getDashboardOverview(): ApiResultResponse<ApiDashboardOverviewResponse> =
        executeJson { http.get("dashboard/overview") }

    suspend fun getDashboardSummary(): ApiResultResponse<ApiDashboardSummaryResponse> =
        executeJson { http.get("dashboard/summary") }

    suspend fun getDashboardBootstrap(period: String = "30d", refresh: Boolean = false): ApiResultResponse<ApiDashboardBootstrapResponse> =
        executeJson {
            http.get("dashboard/bootstrap") {
                parameter("period", period)
                if (refresh) parameter("refresh", "true")
            }
        }

    suspend fun getDashboardAnalytics(period: String = "30d"): ApiResultResponse<ApiDashboardAnalyticsResponse> =
        executeJson { http.get("dashboard/analytics") { parameter("period", period) } }

    suspend fun getSettingsStatus(): ApiResultResponse<ApiSettingsStatusResponse> =
        executeJson { http.get("settings/status") }

    suspend fun reconnectWhatsAppWeb(forceReset: Boolean = false): ApiResultResponse<ApiSettingsStatusResponse> =
        executeJson {
            http.post("settings/whatsapp-web/reconnect") {
                setBody(mapOf("forceReset" to forceReset))
            }
        }

    suspend fun toggleWhatsappBot(request: Map<String, Boolean>): ApiResultResponse<ApiWhatsappBotToggleResponse> =
        executeJson { http.post("settings/whatsapp-bot/toggle") { setBody(request) } }

    // --- Quotations ---
    suspend fun getQuotations(
        query: String? = null,
        docType: String? = null,
        status: String? = null,
        contactId: Long? = null,
        dateFrom: String? = null,
        dateTo: String? = null,
        page: Int? = null,
        limit: Int? = null
    ): ApiResultResponse<List<ApiQuotationDto>> =
        executeJson {
            http.get("quotations") {
                if (!query.isNullOrBlank()) parameter("q", query)
                if (!docType.isNullOrBlank()) parameter("doc_type", docType)
                if (!status.isNullOrBlank()) parameter("status", status)
                if (contactId != null && contactId > 0L) parameter("contact_id", contactId)
                if (!dateFrom.isNullOrBlank()) parameter("date_from", dateFrom)
                if (!dateTo.isNullOrBlank()) parameter("date_to", dateTo)
                if (page != null) parameter("page", page)
                if (limit != null) parameter("limit", limit)
            }
        }

    suspend fun getNextQuotationNumber(type: String = "quotation"): ApiResultResponse<ApiNextNumberResponse> =
        executeJson { http.get("quotations/next-number") { parameter("type", type) } }

    suspend fun createQuotation(
        request: ApiQuotationRequest,
        businessIdOverride: Long? = null
    ): ApiResultResponse<ApiQuotationDto> =
        executeJson {
            http.post("quotations") {
                applyBusinessIdOverride(businessIdOverride)
                setBody(request)
            }
        }

    suspend fun updateQuotation(id: Long, request: ApiQuotationRequest): ApiResultResponse<ApiQuotationMutationResponse> =
        executeJson { http.put("quotations/$id") { setBody(request) } }

    suspend fun getQuotationPdf(id: Long, template: String? = null): ApiResultResponse<ByteArray> =
        executeBytes {
            http.get("quotations/$id/pdf") {
                header(HttpHeaders.Accept, "application/pdf")
                header(HttpHeaders.CacheControl, "no-store, no-cache")
                if (!template.isNullOrBlank()) parameter("template", template)
            }
        }

    suspend fun getQuotationShippingLabelPdf(id: Long): ApiResultResponse<ByteArray> =
        executeBytes {
            http.get("quotations/$id/shipping-label/pdf") {
                header(HttpHeaders.Accept, "application/pdf")
                header(HttpHeaders.CacheControl, "no-store, no-cache")
            }
        }

    suspend fun convertQuotationToInvoice(id: Long, request: ApiConvertQuotationRequest = ApiConvertQuotationRequest()): ApiResultResponse<ApiConvertQuotationResponse> =
        executeJson { http.post("quotations/$id/convert-to-invoice") { setBody(request) } }

    suspend fun updateQuotationStatus(id: Long, request: Map<String, String>): ApiResultResponse<ApiQuotationMutationResponse> =
        executeJson { http.patch("quotations/$id/status") { setBody(request) } }

    suspend fun deleteQuotation(id: Long): ApiResultResponse<Map<String, JsonElement>> =
        executeJson { http.delete("quotations/$id") }

    // --- Statements, Receipts & WhatsApp Dispatch ---
    suspend fun getCustomerStatementPdf(
        id: Long,
        from: String? = null,
        to: String? = null,
        periodLabel: String? = null
    ): ApiResultResponse<ByteArray> =
        executeBytes {
            http.get("credit/customers/$id/statement/pdf") {
                header(HttpHeaders.Accept, "application/pdf")
                header(HttpHeaders.CacheControl, "no-store, no-cache")
                if (!from.isNullOrBlank()) parameter("from_date", from)
                if (!to.isNullOrBlank()) parameter("to_date", to)
                if (!periodLabel.isNullOrBlank()) parameter("period_label", periodLabel)
            }
        }

    suspend fun getPaymentReceiptPdf(id: Long): ApiResultResponse<ByteArray> =
        executeBytes {
            http.get("credit/payments/$id/receipt/pdf") {
                header(HttpHeaders.Accept, "application/pdf")
                header(HttpHeaders.CacheControl, "no-store, no-cache")
            }
        }

    suspend fun sendOrderViaCompanyWhatsApp(id: Long): ApiResultResponse<ApiSendWhatsAppResponse> =
        executeJson { http.post("orders/$id/send-whatsapp") }

    suspend fun sendQuotationViaCompanyWhatsApp(id: Long): ApiResultResponse<ApiSendWhatsAppResponse> =
        executeJson { http.post("quotations/$id/send-whatsapp") }

    suspend fun sendCreditNoteViaCompanyWhatsApp(id: Long): ApiResultResponse<ApiSendWhatsAppResponse> =
        executeJson { http.post("credit-notes/$id/whatsapp") }

    suspend fun sendPurchaseViaCompanyWhatsApp(id: Long): ApiResultResponse<ApiSendWhatsAppResponse> =
        executeJson { http.post("purchases/$id/send-whatsapp") }

    suspend fun sendDeliveryChallanViaCompanyWhatsApp(id: Long): ApiResultResponse<ApiSendWhatsAppResponse> =
        executeJson { http.post("delivery-challans/$id/send-whatsapp") }

    suspend fun sendPaymentViaCompanyWhatsApp(id: Long): ApiResultResponse<ApiSendWhatsAppResponse> =
        executeJson { http.post("credit/payments/$id/whatsapp") }

    suspend fun sendStatementViaCompanyWhatsApp(
        id: Long,
        fromDate: String? = null,
        toDate: String? = null,
        periodLabel: String? = null,
        phone: String? = null,
        message: String? = null
    ): ApiResultResponse<ApiSendWhatsAppResponse> =
        executeJson {
            val body = buildMap<String, String> {
                if (!fromDate.isNullOrBlank()) put("from_date", fromDate)
                if (!toDate.isNullOrBlank()) put("to_date", toDate)
                if (!periodLabel.isNullOrBlank()) put("period_label", periodLabel)
                if (!phone.isNullOrBlank()) put("phone", phone)
                if (!message.isNullOrBlank()) put("message", message)
            }
            http.post("credit/customers/$id/statement/whatsapp") {
                if (body.isNotEmpty()) setBody(body)
            }
        }

    // --- Credit / Khata & Payment In ---
    suspend fun getCreditSummary(): ApiResultResponse<ApiCreditSummaryResponse> =
        executeJson { http.get("credit/summary") }

    suspend fun createPaymentIn(
        request: ApiPaymentInRequest,
        businessIdOverride: Long? = null
    ): ApiResultResponse<ApiPaymentInResponse> =
        executeJson {
            http.post("credit/payment-in") {
                applyBusinessIdOverride(businessIdOverride)
                setBody(request)
            }
        }

    suspend fun createPaymentOut(
        request: ApiPaymentOutRequest,
        businessIdOverride: Long? = null
    ): ApiResultResponse<ApiPaymentOutResponse> =
        executeJson {
            http.post("credit/payment-out") {
                applyBusinessIdOverride(businessIdOverride)
                setBody(request)
            }
        }

    suspend fun createKhataTransaction(request: ApiCreateKhataTransactionRequest): ApiResultResponse<ApiKhataTransactionDto> =
        executeJson { http.post("credit/transactions") { setBody(request) } }

    suspend fun updateKhataTransaction(transactionId: Long, request: ApiUpdateKhataTxRequest): ApiResultResponse<ApiKhataTransactionDto> =
        executeJson { http.put("credit/transactions/$transactionId") { setBody(request) } }

    suspend fun deleteKhataTransaction(id: Long): ApiResultResponse<Map<String, JsonElement>> =
        executeJson { http.delete("credit/transactions/$id") }

    suspend fun getCustomerLedger(
        id: Long,
        limit: Int? = null,
        offset: Int? = null,
        order: String? = null
    ): ApiResultResponse<ApiCustomerLedgerResponse> =
        executeJson {
            http.get("credit/customers/$id/ledger") {
                if (limit != null) parameter("limit", limit)
                if (offset != null) parameter("offset", offset)
                if (!order.isNullOrBlank()) parameter("order", order)
            }
        }

    suspend fun getCustomerUnpaidInvoices(customerId: Long): ApiResultResponse<List<ApiUnpaidInvoiceDto>> =
        executeJson { http.get("credit/customers/$customerId/unpaid-invoices") }

    suspend fun getNextReceiptNumber(): ApiResultResponse<ApiNextReceiptNumberResponse> =
        executeJson { http.get("credit/next-receipt-number") }

    suspend fun getCustomerAvailableCredits(customerId: Long): ApiResultResponse<ApiAvailableCreditsResponse> =
        executeJson { http.get("credit/customers/$customerId/available-credits") }

    suspend fun applyCreditsToInvoice(orderId: Long, request: Map<String, JsonElement>): ApiResultResponse<Map<String, JsonElement>> =
        executeJson { http.post("credit/invoices/$orderId/apply-credits") { setBody(request) } }

    suspend fun getPortalPaymentSubmissions(status: String? = "pending_verification"): ApiResultResponse<List<ApiPortalPaymentSubmissionDto>> =
        executeJson { http.get("credit/payment-submissions") { if (!status.isNullOrBlank()) parameter("status", status) } }

    suspend fun reviewPortalPaymentSubmission(submissionId: Long, request: Map<String, String>): ApiResultResponse<Map<String, JsonElement>> =
        executeJson { http.post("credit/payment-submissions/$submissionId/review") { setBody(request) } }

    suspend fun getPaymentsIn(
        query: String? = null,
        paymentMode: String? = null,
        contactId: Long? = null,
        dateFrom: String? = null,
        dateTo: String? = null,
        limit: Int = 50,
        offset: Int = 0
    ): ApiResultResponse<List<ApiPaymentDto>> =
        executeJson {
            http.get("credit/payments-in") {
                if (!query.isNullOrBlank()) parameter("q", query)
                if (!paymentMode.isNullOrBlank()) parameter("payment_mode", paymentMode)
                if (contactId != null && contactId > 0L) parameter("contact_id", contactId)
                if (!dateFrom.isNullOrBlank()) parameter("date_from", dateFrom)
                if (!dateTo.isNullOrBlank()) parameter("date_to", dateTo)
                parameter("limit", limit)
                parameter("offset", offset)
            }
        }

    suspend fun getPaymentsOut(
        query: String? = null,
        paymentMode: String? = null,
        contactId: Long? = null,
        dateFrom: String? = null,
        dateTo: String? = null,
        limit: Int = 50,
        offset: Int = 0
    ): ApiResultResponse<List<ApiPaymentDto>> =
        executeJson {
            http.get("purchases/payments-out") {
                if (!query.isNullOrBlank()) parameter("q", query)
                if (!paymentMode.isNullOrBlank()) parameter("payment_mode", paymentMode)
                if (contactId != null && contactId > 0L) parameter("contact_id", contactId)
                if (!dateFrom.isNullOrBlank()) parameter("date_from", dateFrom)
                if (!dateTo.isNullOrBlank()) parameter("date_to", dateTo)
                parameter("limit", limit)
                parameter("offset", offset)
            }
        }

    suspend fun getPaymentDetail(id: Long): ApiResultResponse<ApiPaymentDetailResponse> =
        executeJson { http.get("credit/payments/$id") }

    suspend fun deletePayment(id: Long, request: Map<String, JsonElement> = emptyMap()): ApiResultResponse<Map<String, JsonElement>> =
        executeJson { http.delete("credit/payments/$id") { setBody(request) } }

    suspend fun getPaymentImpact(id: Long): ApiResultResponse<ApiPaymentImpactResponse> =
        executeJson { http.get("credit/payments/$id/impact") }

    suspend fun updatePayment(id: Long, request: ApiUpdatePaymentRequest): ApiResultResponse<ApiPaymentDetailResponse> =
        executeJson { http.put("credit/payments/$id") { setBody(request) } }

    // --- Businesses & Leases ---
    suspend fun getBusinesses(): ApiResultResponse<List<ApiBusinessDto>> =
        executeJson { http.get("businesses") }

    suspend fun createBusiness(request: ApiCreateBusinessRequest): ApiResultResponse<ApiBusinessDto> =
        executeJson { http.post("businesses") { setBody(request) } }

    suspend fun updateBusiness(id: Long, request: ApiUpdateBusinessRequest): ApiResultResponse<ApiBusinessDto> =
        executeJson { http.put("businesses/$id") { setBody(request) } }

    suspend fun deleteBusiness(id: Long, request: ApiDeleteBusinessRequest): ApiResultResponse<Map<String, JsonElement>> =
        executeJson { http.delete("businesses/$id") { setBody(request) } }

    suspend fun acquireLease(
        request: ApiLeaseRequest,
        businessIdOverride: Long? = null
    ): ApiResultResponse<ApiLeaseResponse> =
        executeJson {
            http.post("leases/acquire") {
                applyBusinessIdOverride(businessIdOverride)
                setBody(request)
            }
        }

    suspend fun getCurrentLease(
        deviceId: String,
        businessIdOverride: Long? = null
    ): ApiResultResponse<ApiLeaseResponse> =
        executeJson {
            http.get("leases/current") {
                applyBusinessIdOverride(businessIdOverride)
                parameter("device_id", deviceId)
            }
        }

    // --- Inventory & Stock Adjustments ---
    suspend fun rebaseStockDelta(request: ApiStockSyncDeltaRequest): ApiResultResponse<ApiStockRebaseResponse> =
        executeJson { http.post("inventory/rebase-delta") { setBody(request) } }

    suspend fun adjustStock(
        request: ApiStockAdjustmentRequest,
        businessIdOverride: Long? = null
    ): ApiResultResponse<ApiStockAdjustmentResponse> =
        executeJson {
            http.post("inventory/adjust") {
                applyBusinessIdOverride(businessIdOverride)
                setBody(request)
            }
        }

    suspend fun getStockHistory(productId: Long): ApiResultResponse<List<ApiStockAdjustmentDto>> =
        executeJson { http.get("inventory/history/$productId") }

    suspend fun getProductStockTimeline(productId: Long): ApiResultResponse<ApiProductStockTimelineResponse> =
        executeJson { http.get("inventory/product/$productId/timeline") }

    // --- Credit Notes ---
    suspend fun getCreditNotes(
        query: String? = null,
        status: String? = null,
        page: Int? = null,
        limit: Int? = null
    ): ApiResultResponse<List<ApiCreditNoteDto>> =
        executeJson {
            http.get("credit-notes") {
                if (!query.isNullOrBlank()) parameter("q", query)
                if (!status.isNullOrBlank()) parameter("status", status)
                if (page != null) parameter("page", page)
                if (limit != null) parameter("limit", limit)
            }
        }

    suspend fun getCreditNoteById(id: Long): ApiResultResponse<ApiCreditNoteDto> =
        executeJson { http.get("credit-notes/$id") }

    suspend fun getCreditNoteDetail(id: Long): ApiResultResponse<ApiCreditNoteDto> =
        executeJson { http.get("credit-notes/$id") }

    suspend fun getNextCreditNoteNumber(): ApiResultResponse<ApiNextNumberResponse> =
        executeJson { http.get("credit-notes/next-number") }

    suspend fun getCreditNotePdf(id: Long, template: String? = null): ApiResultResponse<ByteArray> =
        executeBytes {
            http.get("credit-notes/$id/pdf") {
                header(HttpHeaders.Accept, "application/pdf")
                header(HttpHeaders.CacheControl, "no-store, no-cache")
                if (!template.isNullOrBlank()) parameter("template", template)
            }
        }

    suspend fun createCreditNote(
        request: ApiCreateCreditNoteRequest,
        businessIdOverride: Long? = null
    ): ApiResultResponse<ApiCreditNoteDto> =
        executeJson {
            http.post("credit-notes") {
                applyBusinessIdOverride(businessIdOverride)
                setBody(request)
            }
        }

    suspend fun voidCreditNote(id: Long, paymentAction: String = "keep_advance"): ApiResultResponse<Map<String, JsonElement>> =
        executeJson { http.delete("credit-notes/$id") { parameter("payment_action", paymentAction) } }

    suspend fun unlinkCreditNote(id: Long): ApiResultResponse<Map<String, JsonElement>> =
        executeJson { http.post("credit-notes/$id/unlink") }

    suspend fun getReturnableOrderItems(orderId: Long): ApiResultResponse<ApiReturnableItemsResponse> =
        executeJson { http.get("credit-notes/orders/$orderId/returnable-items") }

    suspend fun getCreditNoteImpact(id: Long): ApiResultResponse<ApiCreditNoteImpactResponse> =
        executeJson { http.get("credit-notes/$id/impact") }

    suspend fun applyCreditNoteToInvoices(creditNoteId: Long, request: Map<String, JsonElement>): ApiResultResponse<Map<String, JsonElement>> =
        executeJson { http.post("credit-notes/$creditNoteId/apply-invoices") { setBody(request) } }

    // --- Purchases, Purchase Orders, Debit Notes & Challans ---
    suspend fun getPurchases(
        query: String? = null,
        paymentStatus: String? = null,
        contactId: Long? = null,
        dateFrom: String? = null,
        dateTo: String? = null,
        page: Int? = null,
        limit: Int? = null,
        lite: Boolean = false
    ): ApiResultResponse<List<ApiPurchaseDto>> =
        executeJson {
            http.get("purchases") {
                if (!query.isNullOrBlank()) parameter("q", query)
                if (!paymentStatus.isNullOrBlank()) parameter("payment_status", paymentStatus)
                if (contactId != null && contactId > 0L) parameter("contact_id", contactId)
                if (!dateFrom.isNullOrBlank()) parameter("from_date", dateFrom)
                if (!dateTo.isNullOrBlank()) parameter("to_date", dateTo)
                if (page != null) parameter("page", page)
                if (limit != null) parameter("limit", limit)
                if (lite) parameter("lite", "1")
            }
        }

    suspend fun getPurchaseById(id: Long): ApiResultResponse<ApiPurchaseDto> =
        executeJson { http.get("purchases/$id") }

    suspend fun getPurchaseReturnableItems(id: Long): ApiResultResponse<ApiPurchaseReturnableResponse> =
        executeJson { http.get("purchases/$id/returnable-items") }

    suspend fun getPurchasePdf(id: Long): ApiResultResponse<ByteArray> =
        executeBytes {
            http.get("purchases/$id/pdf") {
                header(HttpHeaders.Accept, "application/pdf")
                header(HttpHeaders.CacheControl, "no-store, no-cache")
            }
        }

    suspend fun createPurchase(
        request: ApiCreatePurchaseRequest,
        businessIdOverride: Long? = null
    ): ApiResultResponse<ApiPurchaseDto> =
        executeJson {
            http.post("purchases") {
                applyBusinessIdOverride(businessIdOverride)
                setBody(request)
            }
        }

    suspend fun updatePurchase(id: Long, request: ApiCreatePurchaseRequest): ApiResultResponse<ApiPurchaseEnvelopeResponse> =
        executeJson { http.put("purchases/$id") { setBody(request) } }

    suspend fun getPurchaseImpact(id: Long): ApiResultResponse<ApiPurchaseImpactResponse> =
        executeJson { http.get("purchases/$id/impact") }

    suspend fun deletePurchase(id: Long): ApiResultResponse<Map<String, JsonElement>> =
        executeJson { http.delete("purchases/$id") }

    suspend fun deletePurchaseWithAction(id: Long, request: Map<String, JsonElement> = emptyMap()): ApiResultResponse<Map<String, JsonElement>> =
        executeJson { http.delete("purchases/$id") { setBody(request) } }

    suspend fun getNextPurchaseNumber(): ApiResultResponse<ApiNextNumberResponse> =
        executeJson { http.get("purchases/next-number") }

    suspend fun getPurchaseOrders(
        query: String? = null,
        status: String? = null,
        page: Int? = null,
        limit: Int? = null
    ): ApiResultResponse<List<ApiPurchaseOrderDto>> =
        executeJson {
            http.get("purchases/orders") {
                if (!query.isNullOrBlank()) parameter("q", query)
                if (!status.isNullOrBlank()) parameter("status", status)
                if (page != null) parameter("page", page)
                if (limit != null) parameter("limit", limit)
            }
        }

    suspend fun getNextPoNumber(): ApiResultResponse<ApiNextNumberResponse> =
        executeJson { http.get("purchases/orders/next-number") }

    suspend fun createPurchaseOrder(request: ApiCreatePurchaseOrderRequest): ApiResultResponse<ApiPurchaseOrderEnvelopeResponse> =
        executeJson { http.post("purchases/orders") { setBody(request) } }

    suspend fun getPurchaseOrderById(id: Long): ApiResultResponse<ApiPurchaseOrderDto> =
        executeJson { http.get("purchases/orders/$id") }

    suspend fun updatePurchaseOrder(id: Long, request: ApiCreatePurchaseOrderRequest): ApiResultResponse<ApiPurchaseOrderEnvelopeResponse> =
        executeJson { http.put("purchases/orders/$id") { setBody(request) } }

    suspend fun updatePurchaseOrderStatus(id: Long, status: String): ApiResultResponse<ApiPurchaseOrderEnvelopeResponse> =
        executeJson { http.patch("purchases/orders/$id/status") { setBody(ApiUpdatePurchaseOrderStatusRequest(status)) } }

    suspend fun getPurchaseOrderPdf(id: Long): ApiResultResponse<ByteArray> =
        executeBytes {
            http.get("purchases/orders/$id/pdf") {
                header(HttpHeaders.Accept, "application/pdf")
                header(HttpHeaders.CacheControl, "no-store, no-cache")
            }
        }

    suspend fun receivePurchaseOrder(id: Long, request: Map<String, JsonElement> = emptyMap()): ApiResultResponse<Map<String, JsonElement>> =
        executeJson { http.post("purchases/orders/$id/convert") { setBody(request) } }

    suspend fun deletePurchaseOrder(id: Long): ApiResultResponse<Map<String, JsonElement>> =
        executeJson { http.delete("purchases/orders/$id") }

    suspend fun getDeliveryChallans(
        status: String? = null,
        query: String? = null,
        page: Int? = null,
        limit: Int? = null
    ): ApiResultResponse<List<ApiDeliveryChallanDto>> =
        executeJson {
            http.get("delivery-challans") {
                if (!status.isNullOrBlank()) parameter("status", status)
                if (!query.isNullOrBlank()) parameter("q", query)
                if (page != null) parameter("page", page)
                if (limit != null) parameter("limit", limit)
            }
        }

    suspend fun getDeliveryChallanById(id: Long): ApiResultResponse<ApiDeliveryChallanDto> =
        executeJson { http.get("delivery-challans/$id") }

    suspend fun getDeliveryChallanPdf(id: Long): ApiResultResponse<ByteArray> =
        executeBytes {
            http.get("delivery-challans/$id/pdf") {
                header(HttpHeaders.Accept, "application/pdf")
                header(HttpHeaders.CacheControl, "no-store, no-cache")
            }
        }

    suspend fun createDeliveryChallan(request: ApiCreateChallanRequest): ApiResultResponse<ApiDeliveryChallanDto> =
        executeJson { http.post("delivery-challans") { setBody(request) } }

    suspend fun updateDeliveryChallan(id: Long, request: ApiCreateChallanRequest): ApiResultResponse<ApiDeliveryChallanDto> =
        executeJson { http.put("delivery-challans/$id") { setBody(request) } }

    suspend fun updateDeliveryChallanStatus(id: Long, request: Map<String, String>): ApiResultResponse<ApiDeliveryChallanDto> =
        executeJson { http.patch("delivery-challans/$id/status") { setBody(request) } }

    suspend fun deleteDeliveryChallan(id: Long): ApiResultResponse<Map<String, JsonElement>> =
        executeJson { http.delete("delivery-challans/$id") }

    suspend fun convertDeliveryChallanToInvoice(id: Long, request: ApiConvertChallanRequest = ApiConvertChallanRequest()): ApiResultResponse<ApiConvertChallanResponse> =
        executeJson { http.post("delivery-challans/$id/convert-to-invoice") { setBody(request) } }

    suspend fun getDeliveryChallanWhatsApp(id: Long): ApiResultResponse<ApiChallanWhatsAppResponse> =
        executeJson { http.get("delivery-challans/$id/whatsapp") }

    suspend fun getDebitNotes(
        query: String? = null,
        page: Int? = null,
        limit: Int? = null,
        lite: Boolean = false
    ): ApiResultResponse<List<ApiDebitNoteDto>> =
        executeJson {
            http.get("purchases/debit-notes") {
                if (!query.isNullOrBlank()) parameter("q", query)
                if (page != null) parameter("page", page)
                if (limit != null) parameter("limit", limit)
                if (lite) parameter("lite", "1")
            }
        }

    suspend fun getNextDebitNoteNumber(): ApiResultResponse<ApiNextNumberResponse> =
        executeJson { http.get("purchases/debit-notes/next-number") }

    suspend fun createDebitNote(request: ApiCreateDebitNoteRequest): ApiResultResponse<ApiDebitNoteEnvelopeResponse> =
        executeJson { http.post("purchases/debit-notes") { setBody(request) } }

    suspend fun getDebitNoteById(id: Long): ApiResultResponse<ApiDebitNoteDto> =
        executeJson { http.get("purchases/debit-notes/$id") }

    suspend fun getDebitNotePdf(id: Long): ApiResultResponse<ByteArray> =
        executeBytes {
            http.get("purchases/debit-notes/$id/pdf") {
                header(HttpHeaders.Accept, "application/pdf")
                header(HttpHeaders.CacheControl, "no-store, no-cache")
            }
        }

    suspend fun deleteDebitNote(id: Long): ApiResultResponse<Map<String, JsonElement>> =
        executeJson { http.delete("purchases/debit-notes/$id") }

    // --- Subscription ---
    suspend fun getSubscriptionStatus(): ApiResultResponse<ApiSubscriptionStatusResponse> =
        executeJson { http.get("subscription/status") }

    // --- Reports, GST & Exports ---
    suspend fun getGstSummary(from: String? = null, to: String? = null, period: String? = null): ApiResultResponse<ApiGstSummaryResponse> =
        executeJson {
            http.get("reports/gst/summary") {
                if (!from.isNullOrBlank()) parameter("from", from)
                if (!to.isNullOrBlank()) parameter("to", to)
                if (!period.isNullOrBlank()) parameter("period", period)
            }
        }

    suspend fun getPreFilingAnomalies(
        from: String? = null,
        to: String? = null
    ): ApiResultResponse<List<ApiPreFilingAnomalyDto>> =
        executeJson {
            http.get("reports/anomalies") {
                if (!from.isNullOrBlank()) parameter("from", from)
                if (!to.isNullOrBlank()) parameter("to", to)
            }
        }

    suspend fun downloadReportBytes(
        path: String,
        acceptMime: String,
        from: String? = null,
        to: String? = null,
        partyType: String? = null,
        contactId: Long? = null,
        asOfDate: String? = null,
        noteType: String? = null,
        status: String? = null,
        stockStatus: String? = null,
        nonZeroOnly: Boolean? = null,
        sortBy: String? = null,
        sortDir: String? = null
    ): ApiResultResponse<ByteArray> =
        executeBytes {
            http.get(path) {
                header(HttpHeaders.Accept, acceptMime)
                header(HttpHeaders.CacheControl, "no-store, no-cache")
                if (!from.isNullOrBlank()) parameter("from", from)
                if (!to.isNullOrBlank()) parameter("to", to)
                if (!asOfDate.isNullOrBlank()) parameter("asOfDate", asOfDate)
                if (!partyType.isNullOrBlank()) parameter("partyType", partyType)
                if (contactId != null && contactId > 0L) {
                    parameter("contactId", contactId)
                    parameter("contact_id", contactId)
                }
                if (!noteType.isNullOrBlank() && noteType != "all") parameter("noteType", noteType)
                if (!status.isNullOrBlank() && status != "all") parameter("status", status)
                if (!stockStatus.isNullOrBlank() && stockStatus != "ALL") parameter("stockStatus", stockStatus)
                if (nonZeroOnly == true) parameter("nonZeroOnly", "true")
                if (!sortBy.isNullOrBlank()) {
                    parameter("sortBy", sortBy)
                    if (!sortDir.isNullOrBlank()) parameter("sortDir", sortDir)
                }
            }
        }

    suspend fun searchHsnCatalog(
        query: String = "",
        type: String = "all",
        slab: String = "all",
        limit: Int = 30
    ): ApiResultResponse<ApiHsnSearchResponse> =
        executeJson {
            http.get("public/hsn/search") {
                if (query.isNotBlank()) parameter("q", query)
                if (type != "all") parameter("type", type)
                if (slab != "all") parameter("slab", slab)
                parameter("limit", limit)
            }
        }

    suspend fun shareReportToCaWhatsApp(request: ApiShareCaReportRequest): ApiResultResponse<ApiShareCaReportResponse> =
        executeJson { http.post("reports/share-ca/whatsapp") { setBody(request) } }

    suspend fun downloadGstr1Excel(from: String? = null, to: String? = null) =
        downloadReportBytes("reports/gst/gstr1-excel", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", from, to)

    suspend fun downloadGstr1Json(from: String? = null, to: String? = null) =
        downloadReportBytes("reports/gst/gstr1-json", "application/json", from, to)

    suspend fun downloadGstr2Excel(from: String? = null, to: String? = null) =
        downloadReportBytes("reports/gst/gstr2-excel", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", from, to)

    suspend fun downloadGstr3bExcel(from: String? = null, to: String? = null) =
        downloadReportBytes("reports/gst/gstr3b-excel", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", from, to)

    suspend fun downloadHsnExcel(from: String? = null, to: String? = null) =
        downloadReportBytes("reports/gst/hsn-excel", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", from, to)

    suspend fun downloadCaBundleZip(from: String? = null, to: String? = null) =
        downloadReportBytes("reports/ca-bundle.zip", "application/zip", from, to)

    suspend fun downloadSalesRegister(from: String? = null, to: String? = null) =
        downloadReportBytes("reports/sales/excel", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", from, to)

    suspend fun downloadPurchaseRegister(from: String? = null, to: String? = null) =
        downloadReportBytes("reports/purchases/excel", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", from, to)

    suspend fun downloadStockReport(from: String? = null, to: String? = null) =
        downloadReportBytes("reports/stock/excel", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", from, to)

    suspend fun downloadPartyBalances(from: String? = null, to: String? = null) =
        downloadReportBytes("reports/parties/excel", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", from, to)

    suspend fun downloadDayBook(from: String? = null, to: String? = null) =
        downloadReportBytes("reports/daybook/excel", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", from, to)

    suspend fun downloadProfitLoss(from: String? = null, to: String? = null) =
        downloadReportBytes("reports/profit-loss/excel", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", from, to)

    suspend fun downloadTallyXml(from: String? = null, to: String? = null) =
        downloadReportBytes("reports/tally-xml", "application/xml", from, to)

    suspend fun downloadCatalogReport(
        reportId: String,
        format: String,
        from: String? = null,
        to: String? = null,
        partyTypeOverride: String? = null,
        contactId: Long? = null,
        asOfDate: String? = null,
        noteType: String? = null,
        status: String? = null,
        stockStatus: String? = null,
        nonZeroOnly: Boolean? = null,
        sortBy: String? = null,
        sortDir: String? = null
    ): ApiResultResponse<ByteArray> {
        val normFormat = format.lowercase()
        val routeFormat = if (normFormat == "xlsx") "excel" else normFormat
        val isPdf = normFormat == "pdf"
        val excelMime = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
        val (path, mime, defaultPartyType) = when (reportId) {
            "ca_bundle" -> Triple("reports/ca-bundle.zip", "application/zip", null)
            "tally_xml" -> Triple("reports/tally-xml", "application/xml", null)
            "gstr1_json" -> Triple("reports/gst/gstr1-json", "application/json", null)
            "gstr1" -> Triple(if (isPdf) "reports/gst/gstr1-pdf" else "reports/gst/gstr1-excel", if (isPdf) "application/pdf" else excelMime, null)
            "gstr2" -> Triple(if (isPdf) "reports/gst/gstr2-pdf" else "reports/gst/gstr2-excel", if (isPdf) "application/pdf" else excelMime, null)
            "gstr3b" -> Triple(if (isPdf) "reports/gst/gstr3b-pdf" else "reports/gst/gstr3b-excel", if (isPdf) "application/pdf" else excelMime, null)
            "hsn" -> Triple(if (isPdf) "reports/gst/hsn-pdf" else "reports/gst/hsn-excel", if (isPdf) "application/pdf" else excelMime, null)
            "sales_register" -> Triple("reports/sales/$routeFormat", if (isPdf) "application/pdf" else excelMime, null)
            "purchase_register" -> Triple("reports/purchases/$routeFormat", if (isPdf) "application/pdf" else excelMime, null)
            "stock_valuation" -> Triple("reports/stock/$routeFormat", if (isPdf) "application/pdf" else excelMime, null)
            "party_balances", "aging_analysis" -> Triple("reports/parties/$routeFormat", if (isPdf) "application/pdf" else excelMime, null)
            "rokad_day_book" -> Triple("reports/daybook/$routeFormat", if (isPdf) "application/pdf" else excelMime, null)
            "profit_and_loss" -> Triple("reports/profit-loss/$routeFormat", if (isPdf) "application/pdf" else excelMime, null)
            "slab_summary" -> Triple("reports/gst-slabs/$routeFormat", if (isPdf) "application/pdf" else excelMime, null)
            "ca_sales_audit" -> Triple("reports/ca-sales-audit/$routeFormat", if (isPdf) "application/pdf" else excelMime, null)
            "customer_wise_sales" -> Triple("reports/customer-sales/$routeFormat", if (isPdf) "application/pdf" else excelMime, null)
            "item_wise_sales" -> Triple("reports/item-sales/$routeFormat", if (isPdf) "application/pdf" else excelMime, null)
            "product_monthly_sales" -> Triple("reports/product-monthly-sales/$routeFormat", if (isPdf) "application/pdf" else excelMime, null)
            "credit_notes_register" -> Triple("reports/credit-notes-register/$routeFormat", if (isPdf) "application/pdf" else excelMime, null)
            "quotations_pipeline" -> Triple("reports/quotations-pipeline/$routeFormat", if (isPdf) "application/pdf" else excelMime, null)
            "party_receivables" -> Triple("reports/party-receivables/$routeFormat", if (isPdf) "application/pdf" else excelMime, null)
            "party_payables" -> Triple("reports/party-payables/$routeFormat", if (isPdf) "application/pdf" else excelMime, null)
            "customer_passbook" -> Triple("reports/party-passbook/$routeFormat", if (isPdf) "application/pdf" else excelMime, "customer")
            "supplier_passbook" -> Triple("reports/party-passbook/$routeFormat", if (isPdf) "application/pdf" else excelMime, "supplier")
            "low_stock_audit" -> Triple("reports/stock-low-alerts/$routeFormat", if (isPdf) "application/pdf" else excelMime, null)
            "item_movement_velocity" -> Triple("reports/stock-movement/$routeFormat", if (isPdf) "application/pdf" else excelMime, null)
            "stock_adjustment_audit" -> Triple("reports/stock-adjustments/$routeFormat", if (isPdf) "application/pdf" else excelMime, null)
            "bill_wise_pnl" -> Triple("reports/bill-wise-pnl/$routeFormat", if (isPdf) "application/pdf" else excelMime, null)
            "cashflow" -> Triple("reports/cashflow/$routeFormat", if (isPdf) "application/pdf" else excelMime, null)
            else -> return ApiResultResponse(
                statusCode = 400,
                errorText = "Unknown reportId: $reportId"
            )
        }
        return downloadReportBytes(
            path = path,
            acceptMime = mime,
            from = from,
            to = to,
            partyType = partyTypeOverride?.takeIf { it.isNotBlank() } ?: defaultPartyType,
            contactId = contactId,
            asOfDate = asOfDate,
            noteType = noteType,
            status = status,
            stockStatus = stockStatus,
            nonZeroOnly = nonZeroOnly,
            sortBy = sortBy,
            sortDir = sortDir
        )
    }

    // --- Fast Sync & App Version ---
    suspend fun fastSync(request: ApiFastSyncRequest): ApiResultResponse<ApiFastSyncResponse> =
        executeJson { http.post("sync/fast-sync") { setBody(request) } }

    suspend fun fastSyncGet(since: String? = null): ApiResultResponse<ApiFastSyncResponse> =
        executeJson { http.get("sync/fast-sync") { if (!since.isNullOrBlank()) parameter("since", since) } }

    suspend fun backfillOrders(beforeId: Long? = null, limit: Int = 100): ApiResultResponse<ApiBackfillResponse<ApiOrderDto>> =
        executeJson {
            http.get("sync/backfill") {
                parameter("entity", "orders")
                if (beforeId != null && beforeId > 0L) parameter("before_id", beforeId)
                parameter("limit", limit.coerceIn(1, 500))
            }
        }

    suspend fun backfillPayments(beforeId: Long? = null, limit: Int = 100): ApiResultResponse<ApiBackfillResponse<ApiPaymentDto>> =
        executeJson {
            http.get("sync/backfill") {
                parameter("entity", "payments")
                if (beforeId != null && beforeId > 0L) parameter("before_id", beforeId)
                parameter("limit", limit.coerceIn(1, 500))
            }
        }

    suspend fun backfillPurchases(beforeId: Long? = null, limit: Int = 100): ApiResultResponse<ApiBackfillResponse<ApiPurchaseDto>> =
        executeJson {
            http.get("sync/backfill") {
                parameter("entity", "purchases")
                if (beforeId != null && beforeId > 0L) parameter("before_id", beforeId)
                parameter("limit", limit.coerceIn(1, 500))
            }
        }

    suspend fun backfillCreditNotes(beforeId: Long? = null, limit: Int = 100): ApiResultResponse<ApiBackfillResponse<ApiCreditNoteDto>> =
        executeJson {
            http.get("sync/backfill") {
                parameter("entity", "credit_notes")
                if (beforeId != null && beforeId > 0L) parameter("before_id", beforeId)
                parameter("limit", limit.coerceIn(1, 500))
            }
        }

    suspend fun backfillQuotations(beforeId: Long? = null, limit: Int = 100): ApiResultResponse<ApiBackfillResponse<ApiQuotationDto>> =
        executeJson {
            http.get("sync/backfill") {
                parameter("entity", "quotations")
                if (beforeId != null && beforeId > 0L) parameter("before_id", beforeId)
                parameter("limit", limit.coerceIn(1, 500))
            }
        }

    suspend fun backfillContacts(beforeId: Long? = null, limit: Int = 100): ApiResultResponse<ApiBackfillResponse<ApiContactDto>> =
        executeJson {
            http.get("sync/backfill") {
                parameter("entity", "contacts")
                if (beforeId != null && beforeId > 0L) parameter("before_id", beforeId)
                parameter("limit", limit.coerceIn(1, 500))
            }
        }

    suspend fun backfillProducts(beforeId: Long? = null, limit: Int = 100): ApiResultResponse<ApiBackfillResponse<ApiProductDto>> =
        executeJson {
            http.get("sync/backfill") {
                parameter("entity", "products")
                if (beforeId != null && beforeId > 0L) parameter("before_id", beforeId)
                parameter("limit", limit.coerceIn(1, 500))
            }
        }

    suspend fun checkAppVersion(
        platform: String,
        version: String? = null,
        build: Int? = null,
        channel: String? = null
    ): ApiResultResponse<ApiAppVersionResponse> =
        executeJson {
            http.get("app/version-check") {
                parameter("platform", platform)
                if (!version.isNullOrBlank()) parameter("version", version)
                if (build != null) parameter("build", build)
                if (!channel.isNullOrBlank()) parameter("channel", channel)
            }
        }

    // --- Storefront Orders ---
    suspend fun getStorefrontOrders(
        status: String? = null,
        q: String? = null,
        limit: Int? = null,
        offset: Int? = null
    ): ApiResultResponse<ApiStorefrontOrdersResponse> =
        executeJson {
            http.get("storefront-orders") {
                if (!status.isNullOrBlank()) parameter("status", status)
                if (!q.isNullOrBlank()) parameter("q", q)
                if (limit != null && limit > 0) parameter("limit", limit)
                if (offset != null && offset > 0) parameter("offset", offset)
            }
        }

    suspend fun getStorefrontOrder(id: Long): ApiResultResponse<ApiStorefrontOrderDto> =
        executeJson { http.get("storefront-orders/$id") }

    suspend fun updateStorefrontOrderStatus(id: Long, request: ApiUpdateStorefrontStatusRequest): ApiResultResponse<ApiStorefrontOrderDto> =
        executeJson { http.patch("storefront-orders/$id/status") { setBody(request) } }

    suspend fun convertStorefrontOrderToInvoice(id: Long, body: Map<String, String> = emptyMap()): ApiResultResponse<ApiConvertStorefrontOrderResponse> =
        executeJson { http.post("storefront-orders/$id/convert-to-invoice") { setBody(body) } }

    // --- Godowns & E-Way Bills ---
    suspend fun getGodowns(): ApiResultResponse<List<ApiGodownDto>> =
        executeJson { http.get("godowns") }

    suspend fun createGodown(request: ApiCreateGodownRequest): ApiResultResponse<ApiGodownDto> =
        executeJson { http.post("godowns") { setBody(request) } }

    suspend fun updateGodown(id: Long, request: ApiCreateGodownRequest): ApiResultResponse<ApiGodownDto> =
        executeJson { http.put("godowns/$id") { setBody(request) } }

    suspend fun deleteGodown(id: Long): ApiResultResponse<Map<String, JsonElement>> =
        executeJson { http.delete("godowns/$id") }

    suspend fun getGodownStock(godownId: Long): ApiResultResponse<List<ApiGodownStockItemDto>> =
        executeJson { http.get("godowns/$godownId/stock") }

    suspend fun setGodownStock(godownId: Long, request: ApiSetGodownStockRequest): ApiResultResponse<Map<String, JsonElement>> =
        executeJson { http.post("godowns/$godownId/stock") { setBody(request) } }

    suspend fun getProductGodownStock(productId: Long): ApiResultResponse<ApiProductGodownBreakdownResponse> =
        executeJson { http.get("godowns/product/$productId") }

    suspend fun reconcileGodownDrift(): ApiResultResponse<Map<String, JsonElement>> =
        executeJson { http.post("godowns/reconcile-drift") { setBody(emptyMap<String, String>()) } }

    suspend fun transferGodownStock(request: ApiGodownTransferRequest): ApiResultResponse<Map<String, JsonElement>> =
        executeJson { http.post("godowns/transfers") { setBody(request) } }

    suspend fun getGodownTransferHistory(): ApiResultResponse<List<ApiGodownTransferHistoryDto>> =
        executeJson { http.get("godowns/transfers/history") }

    suspend fun getGodownTransferDetail(id: Long): ApiResultResponse<ApiGodownTransferDetailDto> =
        executeJson { http.get("godowns/transfers/$id") }

    suspend fun cancelGodownTransfer(id: Long): ApiResultResponse<Map<String, JsonElement>> =
        executeJson { http.delete("godowns/transfers/$id") }

    suspend fun getEwayBillHub(): ApiResultResponse<ApiEwayHubResponse> =
        executeJson { http.get("orders/ewaybill/hub") }

    suspend fun generateEwayBill(orderId: Long, request: ApiEwayBillGenerateRequest): ApiResultResponse<ApiEwayBillResponse> =
        executeJson { http.post("orders/$orderId/ewaybill/generate") { setBody(request) } }

    suspend fun updateEwayVehicle(orderId: Long, request: ApiEwayBillUpdateVehicleRequest): ApiResultResponse<ApiEwayBillResponse> =
        executeJson { http.post("orders/$orderId/ewaybill/update-vehicle") { setBody(request) } }

    suspend fun cancelEwayBill(orderId: Long, request: ApiEwayBillCancelRequest): ApiResultResponse<ApiEwayBillResponse> =
        executeJson { http.post("orders/$orderId/ewaybill/cancel") { setBody(request) } }

    suspend fun downloadEwayBillSlipPdf(orderId: Long): ApiResultResponse<ByteArray> =
        executeBytes {
            http.get("orders/$orderId/ewaybill/slip/pdf") {
                header(HttpHeaders.Accept, "application/pdf")
                header(HttpHeaders.CacheControl, "no-store, no-cache")
            }
        }

    // --- Treasury & Expenses ---
    suspend fun getTreasuryLiquidity(): ApiResultResponse<ApiTreasuryLiquidityDto> =
        executeJson { http.get("treasury/liquidity") }

    suspend fun getTreasuryAccounts(): ApiResultResponse<List<ApiTreasuryAccountDto>> =
        executeJson { http.get("treasury/accounts") }

    suspend fun createTreasuryAccount(request: ApiTreasuryAccountRequest): ApiResultResponse<ApiTreasuryAccountDto> =
        executeJson { http.post("treasury/accounts") { setBody(request) } }

    suspend fun updateTreasuryAccount(id: Long, request: ApiTreasuryAccountRequest): ApiResultResponse<ApiTreasuryAccountDto> =
        executeJson { http.put("treasury/accounts/$id") { setBody(request) } }

    suspend fun deleteTreasuryAccount(id: Long): ApiResultResponse<Map<String, JsonElement>> =
        executeJson { http.delete("treasury/accounts/$id") }

    suspend fun getTreasuryAccountTransactions(id: Long): ApiResultResponse<ApiTreasuryTransactionsResponse> =
        executeJson { http.get("treasury/accounts/$id/transactions") }

    suspend fun adjustTreasuryAccount(id: Long, request: ApiTreasuryAdjustRequest): ApiResultResponse<Map<String, JsonElement>> =
        executeJson { http.post("treasury/accounts/$id/adjust") { setBody(request) } }

    suspend fun getTreasuryTransfers(): ApiResultResponse<List<ApiTreasuryTransferDto>> =
        executeJson { http.get("treasury/transfers") }

    suspend fun createTreasuryTransfer(request: ApiTreasuryTransferRequest): ApiResultResponse<ApiTreasuryTransferDto> =
        executeJson { http.post("treasury/transfers") { setBody(request) } }

    suspend fun deleteTreasuryTransfer(id: Long): ApiResultResponse<Map<String, JsonElement>> =
        executeJson { http.delete("treasury/transfers/$id") }

    suspend fun getExpenseCategories(): ApiResultResponse<List<ApiExpenseCategoryDto>> =
        executeJson { http.get("expenses/categories") }

    suspend fun createExpenseCategory(request: ApiExpenseCategoryRequest): ApiResultResponse<ApiExpenseCategoryDto> =
        executeJson { http.post("expenses/categories") { setBody(request) } }

    suspend fun getExpenses(): ApiResultResponse<List<ApiExpenseDto>> =
        executeJson { http.get("expenses") }

    suspend fun getExpenseSummary(): ApiResultResponse<ApiExpenseSummaryDto> =
        executeJson { http.get("expenses/summary") }

    suspend fun createExpense(request: ApiExpenseRequest): ApiResultResponse<ApiExpenseDto> =
        executeJson { http.post("expenses") { setBody(request) } }

    suspend fun updateExpense(id: Long, request: ApiExpenseRequest): ApiResultResponse<ApiExpenseDto> =
        executeJson { http.put("expenses/$id") { setBody(request) } }

    suspend fun deleteExpense(id: Long): ApiResultResponse<Map<String, JsonElement>> =
        executeJson { http.delete("expenses/$id") }

    // --- Business Profile, Store Settings, E-Way Config, Batches, Serials, POS Shifts & Audit Logs ---
    suspend fun getBusinessProfile(): ApiResultResponse<ApiBusinessProfileDto> =
        executeJson { http.get("business-profile") }

    suspend fun updateBusinessProfileFull(request: ApiUpdateBusinessProfileRequest): ApiResultResponse<ApiBusinessProfileDto> =
        executeJson { http.put("business-profile") { setBody(request) } }

    suspend fun getStoreSettings(): ApiResultResponse<ApiStoreSettingsDto> =
        executeJson { http.get("settings/store") }

    suspend fun updateStoreSettings(request: ApiStoreSettingsDto): ApiResultResponse<ApiStoreSettingsDto> =
        executeJson { http.put("settings/store") { setBody(request) } }

    suspend fun getWhatsAppEngine(): ApiResultResponse<Map<String, JsonElement>> =
        executeJson { http.get("settings/whatsapp-engine") }

    suspend fun setWhatsAppEngine(request: Map<String, String>): ApiResultResponse<Map<String, JsonElement>> =
        executeJson { http.post("settings/whatsapp-engine") { setBody(request) } }

    suspend fun connectWhatsAppWeb(): ApiResultResponse<ApiSettingsStatusResponse> =
        executeJson { http.post("settings/whatsapp-web/connect") }

    suspend fun getEwayBillConfig(): ApiResultResponse<ApiEwayConfigDto> =
        executeJson { http.get("settings/ewaybill-config") }

    suspend fun saveEwayBillConfig(request: ApiSaveEwayConfigRequest): ApiResultResponse<ApiEwayConfigSaveResponse> =
        executeJson { http.post("settings/ewaybill-config") { setBody(request) } }

    suspend fun testEwayBillConfig(request: ApiTestEwayConfigRequest): ApiResultResponse<ApiEwayConfigTestResultDto> =
        executeJson { http.post("settings/ewaybill-config/test") { setBody(request) } }

    suspend fun getProductBatches(productId: Long): ApiResultResponse<List<ApiProductBatchDto>> =
        executeJson { http.get("products/$productId/batches") }

    suspend fun createProductBatch(productId: Long, request: Map<String, JsonElement>): ApiResultResponse<ApiProductBatchDto> =
        executeJson { http.post("products/$productId/batches") { setBody(request) } }

    suspend fun getNearExpiryBatches(): ApiResultResponse<ApiNearExpiryBatchesResponse> =
        executeJson { http.get("inventory/near-expiry") }

    suspend fun getProductSerials(productId: Long): ApiResultResponse<List<ApiProductSerialDto>> =
        executeJson { http.get("serials/product/$productId") }

    suspend fun lookupSerial(query: String): ApiResultResponse<List<ApiProductSerialDto>> =
        executeJson { http.get("serials/lookup/$query") }

    suspend fun bulkInwardSerials(request: Map<String, JsonElement>): ApiResultResponse<Map<String, JsonElement>> =
        executeJson { http.post("serials/bulk-inward") { setBody(request) } }

    suspend fun getCurrentPosShift(): ApiResultResponse<ApiPosShiftEnvelopeResponse> =
        executeJson { http.get("pos/shifts/current") }

    suspend fun openPosShift(request: ApiOpenPosShiftRequest): ApiResultResponse<ApiPosShiftEnvelopeResponse> =
        executeJson { http.post("pos/shifts/open") { setBody(request) } }

    suspend fun closePosShift(request: ApiClosePosShiftRequest): ApiResultResponse<ApiPosShiftEnvelopeResponse> =
        executeJson { http.post("pos/shifts/close") { setBody(request) } }

    suspend fun getPosShiftHistory(): ApiResultResponse<List<ApiPosShiftDto>> =
        executeJson { http.get("pos/shifts/history") }

    suspend fun uploadClientErrorBatch(request: ApiClientErrorBatchRequest): ApiResultResponse<Map<String, JsonElement>> =
        executeJson { http.post("audit-logs/client-error-batch") { setBody(request) } }

    suspend fun getBusinessAuditLogs(module: String? = null, search: String? = null, limit: Int = 40, offset: Int = 0): ApiResultResponse<ApiUserAuditLogsResponse> =
        executeJson {
            http.get("audit-logs") {
                if (!module.isNullOrBlank()) parameter("module", module)
                if (!search.isNullOrBlank()) parameter("search", search)
                parameter("limit", limit)
                parameter("offset", offset)
            }
        }

    // --- Batch 2 & 3 Web-to-APK Parity Endpoints ---

    suspend fun getLowStockSuggestions(): ApiResultResponse<Map<String, JsonElement>> =
        executeJson { http.get("inventory/low-stock-suggestions") }

    suspend fun updateGodownTransferStatus(id: Long, status: String): ApiResultResponse<Map<String, JsonElement>> =
        executeJson { http.patch("godowns/transfers/$id/status") { setBody(mapOf("status" to status)) } }

    suspend fun uploadProductPhoto(imageDataUrl: String): ApiResultResponse<Map<String, JsonElement>> =
        executeJson { http.post("products/upload-photo") { setBody(mapOf("image" to imageDataUrl)) } }

    suspend fun getFastMovingProducts(
        month: String? = null,
        sortBy: String = "units",
        period: String? = null,
        startDate: String? = null,
        endDate: String? = null,
        limit: Int? = null
    ): ApiResultResponse<Map<String, JsonElement>> =
        executeJson {
            http.get("dashboard/fast-moving-products") {
                if (!month.isNullOrBlank()) parameter("month", month)
                if (sortBy.isNotBlank()) parameter("sortBy", sortBy)
                if (!period.isNullOrBlank()) parameter("period", period)
                if (!startDate.isNullOrBlank()) parameter("startDate", startDate)
                if (!endDate.isNullOrBlank()) parameter("endDate", endDate)
                if (limit != null && limit > 0) parameter("limit", limit)
            }
        }

    suspend fun getExpensesSummary(dateFrom: String? = null, dateTo: String? = null): ApiResultResponse<Map<String, JsonElement>> =
        executeJson {
            http.get("expenses/summary") {
                if (!dateFrom.isNullOrBlank()) parameter("date_from", dateFrom)
                if (!dateTo.isNullOrBlank()) parameter("date_to", dateTo)
            }
        }

    suspend fun sendPartyReminder(contactId: Long, message: String? = null): ApiResultResponse<Map<String, JsonElement>> =
        executeJson {
            http.post("credit/customers/$contactId/reminder") {
                setBody(if (!message.isNullOrBlank()) mapOf("message" to message) else emptyMap())
            }
        }

    suspend fun getPurchaseTabCounts(): ApiResultResponse<Map<String, JsonElement>> =
        executeJson { http.get("purchases/tab-counts") }

    suspend fun getEwayBillHub(status: String? = null, limit: Int = 50): ApiResultResponse<Map<String, JsonElement>> =
        executeJson {
            http.get("orders/ewaybill/hub") {
                if (!status.isNullOrBlank()) parameter("status", status)
                parameter("limit", limit)
            }
        }

    suspend fun addContactComment(contactId: Long, comment: String): ApiResultResponse<Map<String, JsonElement>> =
        executeJson { http.post("contacts/$contactId/comments") { setBody(mapOf("comment" to comment)) } }

    suspend fun getOrderActivities(orderId: Long): ApiResultResponse<Map<String, JsonElement>> =
        executeJson { http.get("orders/$orderId/activities") }

    suspend fun getQuotationActivities(quotationId: Long): ApiResultResponse<Map<String, JsonElement>> =
        executeJson { http.get("quotations/$quotationId/activities") }

    suspend fun getCreditNoteActivities(creditNoteId: Long): ApiResultResponse<Map<String, JsonElement>> =
        executeJson { http.get("credit-notes/$creditNoteId/activities") }

    suspend fun getPurchaseActivities(purchaseId: Long): ApiResultResponse<Map<String, JsonElement>> =
        executeJson { http.get("purchases/$purchaseId/activities") }

    suspend fun applyOrderCredits(orderId: Long, allocations: JsonElement): ApiResultResponse<Map<String, JsonElement>> =
        executeJson { http.post("orders/$orderId/apply-credits") { setBody(allocations) } }

    suspend fun unlinkOrderCreditAllocation(orderId: Long, allocationId: Long): ApiResultResponse<Map<String, JsonElement>> =
        executeJson { http.delete("orders/$orderId/credit-allocations/$allocationId/unlink") }

    suspend fun getSupplierAvailableCredits(supplierId: Long): ApiResultResponse<Map<String, JsonElement>> =
        executeJson { http.get("credit/suppliers/$supplierId/available-credits") }

    suspend fun applyPurchaseCredits(purchaseId: Long, allocations: JsonElement): ApiResultResponse<Map<String, JsonElement>> =
        executeJson { http.post("credit/purchases/$purchaseId/apply-credits") { setBody(allocations) } }

    suspend fun deleteTreasuryAdjustment(adjustmentId: Long): ApiResultResponse<Map<String, JsonElement>> =
        executeJson { http.delete("treasury/adjustments/$adjustmentId") }

    suspend fun getWhatsAppDispatchStatus(dispatchId: String): ApiResultResponse<Map<String, JsonElement>> =
        executeJson { http.get("settings/whatsapp-web/dispatch-status/$dispatchId") }

    // ==========================================
    // AI VOICE BILLING
    // ==========================================

    suspend fun getPartyItemPrices(contactId: Long): ApiResultResponse<List<ApiPartyItemPriceDto>> =
        executeJson { http.get("inventory/party-prices/$contactId") }

    suspend fun getVoiceBillStatus(): ApiResultResponse<ApiVoiceBillStatusResponse> =
        executeJson { http.get("ai/voice-bill/status") }

    suspend fun submitVoiceBillText(request: ApiVoiceTextRequest): ApiResultResponse<ApiVoiceBillResponse> =
        executeJson {
            http.post("ai/voice-bill") {
                setBody(request)
            }
        }

    suspend fun submitVoiceBillAudio(
        audioBytes: ByteArray,
        mimeType: String,
        fileName: String,
        draftStateJson: String,
        languageCode: String = "unknown",
        outputScript: String = "english",
        sttMode: String = "translit",
        durationSec: Double = 0.0,
        voiceSessionId: String? = null,
        source: String = "android_apk"
    ): ApiResultResponse<ApiVoiceBillResponse> =
        executeJson {
            http.post("ai/voice-bill") {
                headers.remove(HttpHeaders.ContentType)
                timeout {
                    requestTimeoutMillis = 45_000
                    socketTimeoutMillis = 45_000
                }
                setBody(
                    io.ktor.client.request.forms.MultiPartFormDataContent(
                        io.ktor.client.request.forms.formData {
                            append(
                                key = "audio",
                                value = audioBytes,
                                headers = io.ktor.http.Headers.build {
                                    append(HttpHeaders.ContentType, mimeType)
                                    append(HttpHeaders.ContentDisposition, "filename=\"$fileName\"")
                                }
                            )
                            append("language_code", languageCode)
                            append("output_script", outputScript)
                            append("stt_mode", sttMode)
                            append("source", source)
                            append("duration_sec", durationSec.toString())
                            append("draft_state", draftStateJson)
                            if (!voiceSessionId.isNullOrBlank()) {
                                append("voice_session_id", voiceSessionId)
                            }
                        }
                    )
                )
            }
        }

    // ==========================================
    // AI DOCUMENT SCAN / BILL OCR
    // ==========================================

    suspend fun getAiScanStatus(): ApiResultResponse<ApiAiScanStatusResponse> =
        executeJson { http.get("ai/scan/status") }

    suspend fun getAiCredits(): ApiResultResponse<ApiAiCreditsDto> =
        executeJson { http.get("ai/credits?ledger=false") }

    suspend fun scanDocument(
        mode: String,
        files: List<com.digitalchopda.shared.ScanPickedFile>,
        voiceSessionId: String? = null,
        source: String? = null
    ): ApiResultResponse<ApiAiScanResponse> {
        val endpoint = when (mode) {
            "purchase" -> "ai/scan-purchase"
            "expense" -> "ai/scan-expense"
            "catalog" -> "ai/parse-inventory-pdf"
            else -> "ai/scan-sales-bill"
        }
        return executeJson {
            http.post(endpoint) {
                headers.remove(HttpHeaders.ContentType)
                timeout {
                    requestTimeoutMillis = 45_000
                    socketTimeoutMillis = 45_000
                }
                setBody(
                    io.ktor.client.request.forms.MultiPartFormDataContent(
                        io.ktor.client.request.forms.formData {
                            if (!voiceSessionId.isNullOrBlank()) {
                                append("voice_session_id", voiceSessionId)
                            }
                            if (!source.isNullOrBlank()) {
                                append("source", source)
                            }
                            files.forEachIndexed { idx, file ->
                                append(
                                    key = "images",
                                    value = file.bytes,
                                    headers = io.ktor.http.Headers.build {
                                        append(HttpHeaders.ContentType, file.mimeType)
                                        append(HttpHeaders.ContentDisposition, "filename=\"${file.fileName.ifBlank { "page_$idx.jpg" }}\"")
                                    }
                                )
                            }
                        }
                    )
                )
            }
        }
    }

    // ── Phase 3: Live Reports & Revenue Intelligence JSON endpoints ──────────
    suspend fun getFinancialSummary(
        startDate: String? = null,
        endDate: String? = null
    ): ApiResultResponse<ApiFinancialSummaryResponse> =
        executeJson {
            http.get("reports/financial-summary") {
                if (!startDate.isNullOrBlank()) parameter("startDate", startDate)
                if (!endDate.isNullOrBlank()) parameter("endDate", endDate)
            }
        }

    suspend fun getProfitLoss(
        startDate: String? = null,
        endDate: String? = null
    ): ApiResultResponse<ApiProfitLossResponse> =
        executeJson {
            http.get("reports/profit-loss") {
                if (!startDate.isNullOrBlank()) parameter("startDate", startDate)
                if (!endDate.isNullOrBlank()) parameter("endDate", endDate)
            }
        }

    suspend fun getItemSales(
        startDate: String? = null,
        endDate: String? = null
    ): ApiResultResponse<ApiItemSalesResponse> =
        executeJson {
            http.get("reports/item-sales") {
                if (!startDate.isNullOrBlank()) parameter("startDate", startDate)
                if (!endDate.isNullOrBlank()) parameter("endDate", endDate)
            }
        }

    suspend fun getPurchaseRegister(
        startDate: String? = null,
        endDate: String? = null
    ): ApiResultResponse<ApiPurchaseRegisterResponse> =
        executeJson {
            http.get("reports/purchase-register") {
                if (!startDate.isNullOrBlank()) parameter("startDate", startDate)
                if (!endDate.isNullOrBlank()) parameter("endDate", endDate)
            }
        }
}
