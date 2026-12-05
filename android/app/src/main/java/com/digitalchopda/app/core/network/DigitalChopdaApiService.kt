package com.digitalchopda.app.core.network

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.HTTP
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Streaming

/**
 * Retrofit REST Interface for DigitalChopda Central Depot (Backend API).
 */
interface DigitalChopdaApiService {

    // --- Authentication ---
    @POST("auth/login")
    suspend fun login(@Body request: ApiLoginRequest): Response<ApiLoginResponse>

    @POST("auth/send-otp")
    suspend fun sendOtp(@Body request: ApiSendOtpRequest): Response<ApiSendOtpResponse>

    @POST("auth/verify-otp")
    suspend fun verifyOtp(@Body request: ApiVerifyOtpRequest): Response<ApiLoginResponse>

    @POST("auth/send-email-otp")
    suspend fun sendEmailOtp(@Body request: ApiSendEmailOtpRequest): Response<ApiSendEmailOtpResponse>

    @POST("auth/verify-email-otp")
    suspend fun verifyEmailOtp(@Body request: ApiVerifyEmailOtpRequest): Response<ApiLoginResponse>

    @POST("auth/register")
    suspend fun register(@Body request: ApiRegisterRequest): Response<ApiLoginResponse>

    @POST("auth/reset-password")
    suspend fun resetPassword(@Body request: ApiResetPasswordRequest): Response<ApiGenericSuccessResponse>

    @GET("auth/me")
    suspend fun getMe(): Response<ApiLoginResponse>

    @GET("auth/gstin-lookup/{gstin}")
    suspend fun lookupPublicGstin(@Path("gstin") gstin: String): Response<ApiGstinLookupResponse>

    // --- Catalog / Products ---
    @GET("products")
    suspend fun getProducts(): Response<List<ApiProductDto>>

    @POST("products")
    suspend fun createProduct(@Body request: ApiCreateProductRequest): Response<ApiProductDto>

    @PATCH("products/{id}")
    suspend fun updateProduct(@Path("id") id: Long, @Body request: ApiCreateProductRequest): Response<ApiProductDto>

    @DELETE("products/{id}")
    suspend fun deleteProduct(@Path("id") id: Long): Response<Map<String, Any>>

    // --- Parties / Contacts ---
    @GET("contacts")
    suspend fun getContacts(@Query("q") query: String? = null): Response<List<ApiContactDto>>

    @POST("contacts")
    suspend fun createContact(@Body request: ApiCreateContactRequest): Response<ApiContactDto>

    @PATCH("contacts/{id}")
    suspend fun updateContact(@Path("id") id: Long, @Body request: ApiCreateContactRequest): Response<ApiContactDto>

    @DELETE("contacts/{id}")
    suspend fun deleteContact(
        @Path("id") id: Long,
        @Query("archive") archive: Boolean? = null
    ): Response<Map<String, Any>>

    @GET("contacts/gstin-lookup/{gstin}")
    suspend fun lookupGstin(@Path("gstin") gstin: String): Response<ApiGstinLookupResponse>

    // --- Orders & Invoicing ---
    @GET("orders")
    suspend fun getOrders(@Query("status") status: String? = null): Response<List<ApiOrderDto>>

    @POST("orders")
    suspend fun createOrder(@Body request: ApiCreateOrderRequest): Response<ApiOrderDto>

    @PUT("orders/{id}")
    suspend fun updateOrder(@Path("id") id: Long, @Body request: ApiCreateOrderRequest): Response<ApiOrderDto>

    @PATCH("orders/{id}")
    suspend fun updateOrderStatus(
        @Path("id") id: Long,
        @Body request: Map<String, String>
    ): Response<ApiOrderDto>

    @DELETE("orders/{id}")
    suspend fun deleteOrder(@Path("id") id: Long): Response<Map<String, Any>>

    @GET("orders/{id}/impact")
    suspend fun getOrderImpact(@Path("id") id: Long): Response<ApiOrderImpactResponse>

    @GET("orders/next-number")
    suspend fun getNextInvoiceNumber(): Response<ApiNextNumberResponse>

    @GET("orders/summary")
    suspend fun getOrdersSummary(): Response<ApiOrdersSummaryResponse>

    @GET("dashboard/summary")
    suspend fun getDashboardSummary(): Response<ApiDashboardSummaryResponse>

    @GET("dashboard/analytics")
    suspend fun getDashboardAnalytics(@retrofit2.http.Query("period") period: String = "30d"): Response<ApiDashboardAnalyticsResponse>

    @GET("settings/status")
    suspend fun getSettingsStatus(): Response<ApiSettingsStatusResponse>

    @POST("settings/whatsapp-web/reconnect")
    suspend fun reconnectWhatsAppWeb(): Response<ApiSettingsStatusResponse>

    @POST("settings/whatsapp-bot/toggle")
    suspend fun toggleWhatsappBot(@Body request: Map<String, Boolean>): Response<ApiWhatsappBotToggleResponse>

    // --- Official PDF Generation Engine (Backend) ---
    @Headers("Accept: application/pdf", "Cache-Control: no-store, no-cache")
    @GET("orders/{id}/pdf")
    @Streaming
    suspend fun getOrderPdf(
        @Path("id") id: Long,
        @Query("template") template: String? = null
    ): Response<ResponseBody>

    @Headers("Accept: application/pdf", "Cache-Control: no-store, no-cache")
    @GET("orders/{id}/shipping-label/pdf")
    @Streaming
    suspend fun getOrderShippingLabelPdf(@Path("id") id: Long): Response<ResponseBody>

    @GET("quotations")
    suspend fun getQuotations(@Query("q") query: String? = null): Response<List<ApiQuotationDto>>

    @GET("quotations/next-number")
    suspend fun getNextQuotationNumber(@Query("type") type: String = "quotation"): Response<ApiNextNumberResponse>

    @POST("quotations")
    suspend fun createQuotation(@Body request: ApiQuotationRequest): Response<ApiQuotationDto>

    @PUT("quotations/{id}")
    suspend fun updateQuotation(
        @Path("id") id: Long,
        @Body request: ApiQuotationRequest
    ): Response<ApiQuotationDto>

    @Headers("Accept: application/pdf", "Cache-Control: no-store, no-cache")
    @GET("quotations/{id}/pdf")
    @Streaming
    suspend fun getQuotationPdf(
        @Path("id") id: Long,
        @Query("template") template: String? = null
    ): Response<ResponseBody>

    @Headers("Accept: application/pdf", "Cache-Control: no-store, no-cache")
    @GET("quotations/{id}/shipping-label/pdf")
    @Streaming
    suspend fun getQuotationShippingLabelPdf(@Path("id") id: Long): Response<ResponseBody>

    @POST("quotations/{id}/convert-to-invoice")
    suspend fun convertQuotationToInvoice(
        @Path("id") id: Long,
        @Body request: Map<String, String> = emptyMap()
    ): Response<ApiConvertQuotationResponse>

    @DELETE("quotations/{id}")
    suspend fun deleteQuotation(@Path("id") id: Long): Response<Map<String, Any>>

    @Headers("Accept: application/pdf", "Cache-Control: no-store, no-cache")
    @GET("credit/customers/{id}/statement/pdf")
    @Streaming
    suspend fun getCustomerStatementPdf(
        @Path("id") id: Long,
        @Query("from") from: String? = null,
        @Query("to") to: String? = null
    ): Response<ResponseBody>

    @Headers("Accept: application/pdf", "Cache-Control: no-store, no-cache")
    @GET("credit/payments/{id}/receipt/pdf")
    @Streaming
    suspend fun getPaymentReceiptPdf(@Path("id") id: Long): Response<ResponseBody>

    // --- WhatsApp Dispatch (Company WhatsApp Server) ---
    @POST("orders/{id}/send-whatsapp")
    suspend fun sendOrderViaCompanyWhatsApp(@Path("id") id: Long): Response<ApiSendWhatsAppResponse>

    @POST("quotations/{id}/send-whatsapp")
    suspend fun sendQuotationViaCompanyWhatsApp(@Path("id") id: Long): Response<ApiSendWhatsAppResponse>

    @POST("credit-notes/{id}/whatsapp")
    suspend fun sendCreditNoteViaCompanyWhatsApp(@Path("id") id: Long): Response<ApiSendWhatsAppResponse>

    @POST("credit/customers/{id}/statement/whatsapp")
    suspend fun sendStatementViaCompanyWhatsApp(@Path("id") id: Long): Response<ApiSendWhatsAppResponse>

    // --- Credit / Khata & Payment In ---
    @GET("credit/summary")
    suspend fun getCreditSummary(): Response<ApiCreditSummaryResponse>

    @POST("credit/payment-in")
    suspend fun createPaymentIn(@Body request: ApiPaymentInRequest): Response<ApiPaymentInResponse>

    @POST("credit/transactions")
    suspend fun createKhataTransaction(@Body request: ApiCreateKhataTransactionRequest): Response<ApiKhataTransactionDto>

    @GET("credit/customers/{id}/ledger")
    suspend fun getCustomerLedger(@Path("id") id: Long): Response<ApiCustomerLedgerResponse>

    // --- Multi-Tenancy Businesses ---
    @GET("businesses")
    suspend fun getBusinesses(): Response<List<ApiBusinessDto>>

    @POST("businesses")
    suspend fun createBusiness(@Body request: ApiCreateBusinessRequest): Response<ApiBusinessDto>

    @PUT("businesses/{id}")
    suspend fun updateBusiness(
        @Path("id") id: Long,
        @Body request: ApiUpdateBusinessRequest
    ): Response<ApiBusinessDto>

    // --- Sequence Leases (Offline Billing Engine) ---
    @POST("leases/acquire")
    suspend fun acquireLease(@Body request: ApiLeaseRequest): Response<ApiLeaseResponse>

    @GET("leases/current")
    suspend fun getCurrentLease(@Query("device_id") deviceId: String): Response<ApiLeaseResponse>

    // --- Inventory Rebase & Delta Sync ---
    @POST("inventory/rebase-delta")
    suspend fun rebaseStockDelta(@Body request: ApiStockSyncDeltaRequest): Response<ApiStockRebaseResponse>

    @GET("products/barcode/{barcode}")
    suspend fun getProductByBarcode(@Path("barcode") barcode: String): Response<ApiProductDto>

    // --- Credit Notes / Sales Returns ---
    @GET("credit-notes")
    suspend fun getCreditNotes(@Query("q") query: String? = null): Response<List<ApiCreditNoteDto>>

    @GET("credit-notes/{id}")
    suspend fun getCreditNoteById(@Path("id") id: Long): Response<ApiCreditNoteDto>

    @Headers("Accept: application/pdf", "Cache-Control: no-store, no-cache")
    @GET("credit-notes/{id}/pdf")
    @Streaming
    suspend fun getCreditNotePdf(
        @Path("id") id: Long,
        @Query("template") template: String? = null
    ): Response<ResponseBody>

    @POST("credit-notes")
    suspend fun createCreditNote(@Body request: ApiCreateCreditNoteRequest): Response<ApiCreditNoteDto>

    @DELETE("credit-notes/{id}")
    suspend fun voidCreditNote(
        @Path("id") id: Long,
        @Query("payment_action") paymentAction: String = "keep_advance"
    ): Response<Map<String, Any>>

    @POST("credit-notes/{id}/unlink")
    suspend fun unlinkCreditNote(@Path("id") id: Long): Response<Map<String, Any>>

    @GET("credit-notes/orders/{orderId}/returnable-items")
    suspend fun getReturnableOrderItems(@Path("orderId") orderId: Long): Response<ApiReturnableItemsResponse>

    // --- Purchases (Inward Supplier Bills) ---
    @GET("purchases")
    suspend fun getPurchases(): Response<List<ApiPurchaseDto>>

    @POST("purchases")
    suspend fun createPurchase(@Body request: ApiCreatePurchaseRequest): Response<ApiPurchaseDto>

    @PUT("purchases/{id}")
    suspend fun updatePurchase(
        @Path("id") id: Long,
        @Body request: ApiCreatePurchaseRequest
    ): Response<ApiPurchaseDto>

    @GET("purchases/{id}/impact")
    suspend fun getPurchaseImpact(@Path("id") id: Long): Response<ApiPurchaseImpactResponse>

    @DELETE("purchases/{id}")
    suspend fun deletePurchase(@Path("id") id: Long): Response<Map<String, Any>>

    @HTTP(method = "DELETE", path = "purchases/{id}", hasBody = true)
    suspend fun deletePurchaseWithAction(
        @Path("id") id: Long,
        @Body request: Map<String, @JvmSuppressWildcards Any> = emptyMap()
    ): Response<Map<String, Any>>

    @GET("purchases/next-number")
    suspend fun getNextPurchaseNumber(): Response<ApiNextNumberResponse>

    @POST("purchases/{id}/pay")
    suspend fun payPurchase(
        @Path("id") id: Long,
        @Body request: ApiPayPurchaseRequest
    ): Response<ApiGenericSuccessResponse>

    // --- Purchase Orders (PO) (Migration 057) ---
    @GET("purchases/orders")
    suspend fun getPurchaseOrders(): Response<List<ApiPurchaseOrderDto>>

    @POST("purchases/orders")
    suspend fun createPurchaseOrder(@Body request: ApiCreatePurchaseOrderRequest): Response<ApiPurchaseOrderDto>

    @GET("purchases/orders/{id}")
    suspend fun getPurchaseOrderById(@Path("id") id: Long): Response<ApiPurchaseOrderDto>

    @PATCH("purchases/orders/{id}/status")
    suspend fun updatePurchaseOrderStatus(
        @Path("id") id: Long,
        @Body request: Map<String, String>
    ): Response<ApiPurchaseOrderDto>

    @POST("purchases/orders/{id}/convert")
    suspend fun receivePurchaseOrder(
        @Path("id") id: Long,
        @Body request: Map<String, @JvmSuppressWildcards Any> = emptyMap()
    ): Response<Map<String, Any>>

    @DELETE("purchases/orders/{id}")
    suspend fun deletePurchaseOrder(@Path("id") id: Long): Response<Map<String, Any>>

    @GET("delivery-challans")
    suspend fun getDeliveryChallans(
        @Query("status") status: String? = null
    ): Response<List<ApiDeliveryChallanDto>>

    @GET("delivery-challans/{id}")
    suspend fun getDeliveryChallanById(@Path("id") id: Long): Response<ApiDeliveryChallanDto>

    @Headers("Accept: application/pdf", "Cache-Control: no-store, no-cache")
    @GET("delivery-challans/{id}/pdf")
    @Streaming
    suspend fun getDeliveryChallanPdf(@Path("id") id: Long): Response<ResponseBody>

    @POST("delivery-challans")
    suspend fun createDeliveryChallan(@Body request: ApiCreateChallanRequest): Response<ApiDeliveryChallanDto>

    @PUT("delivery-challans/{id}")
    suspend fun updateDeliveryChallan(
        @Path("id") id: Long,
        @Body request: ApiCreateChallanRequest
    ): Response<ApiDeliveryChallanDto>

    @PATCH("delivery-challans/{id}/status")
    suspend fun updateDeliveryChallanStatus(
        @Path("id") id: Long,
        @Body request: Map<String, String>
    ): Response<ApiDeliveryChallanDto>

    @DELETE("delivery-challans/{id}")
    suspend fun deleteDeliveryChallan(@Path("id") id: Long): Response<Map<String, Any>>

    @POST("delivery-challans/{id}/convert-to-invoice")
    suspend fun convertDeliveryChallanToInvoice(
        @Path("id") id: Long,
        @Body request: ApiConvertChallanRequest = ApiConvertChallanRequest()
    ): Response<ApiConvertChallanResponse>

    // --- Debit Notes (Purchase Returns) (Migration 057) ---
    @GET("purchases/debit-notes")
    suspend fun getDebitNotes(): Response<List<ApiDebitNoteDto>>

    @POST("purchases/debit-notes")
    suspend fun createDebitNote(@Body request: ApiCreateDebitNoteRequest): Response<ApiDebitNoteDto>

    @GET("purchases/debit-notes/{id}")
    suspend fun getDebitNoteById(@Path("id") id: Long): Response<ApiDebitNoteDto>

    // --- Subscription & Plan Gating ---
    @GET("subscription/status")
    suspend fun getSubscriptionStatus(): Response<ApiSubscriptionStatusResponse>

    // --- Stock Adjustments & Inventory Audit ---
    @POST("inventory/adjust")
    suspend fun adjustStock(@Body request: ApiStockAdjustmentRequest): Response<ApiStockAdjustmentResponse>

    @GET("inventory/history/{productId}")
    suspend fun getStockHistory(@Path("productId") productId: Long): Response<List<ApiStockAdjustmentDto>>

    // --- Payment Void & Ledger Safeguards ---
    @GET("credit/payments/{id}")
    suspend fun getPaymentDetail(@Path("id") id: Long): Response<ApiPaymentDetailResponse>

    @HTTP(method = "DELETE", path = "credit/payments/{id}", hasBody = true)
    suspend fun deletePayment(
        @Path("id") id: Long,
        @Body request: Map<String, @JvmSuppressWildcards Any> = emptyMap()
    ): Response<Map<String, Any>>

    @GET("credit/payments/{id}/impact")
    suspend fun getPaymentImpact(@Path("id") id: Long): Response<ApiPaymentImpactResponse>

    @PUT("credit/payments/{id}")
    suspend fun updatePayment(
        @Path("id") id: Long,
        @Body request: ApiUpdatePaymentRequest
    ): Response<ApiPaymentDetailResponse>

    @DELETE("credit/transactions/{id}")
    suspend fun deleteKhataTransaction(@Path("id") id: Long): Response<Map<String, Any>>

    // --- Business, GST & Audit Reports ---
    @GET("reports/gst/summary")
    suspend fun getGstSummary(
        @Query("from") from: String? = null,
        @Query("to") to: String? = null,
        @Query("period") period: String? = null
    ): Response<ApiGstSummaryResponse>

    @Headers("Accept: application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    @GET("reports/gst/gstr1-excel")
    @Streaming
    suspend fun downloadGstr1Excel(
        @Query("from") from: String? = null,
        @Query("to") to: String? = null
    ): Response<ResponseBody>

    @Headers("Accept: application/json")
    @GET("reports/gst/gstr1-json")
    @Streaming
    suspend fun downloadGstr1Json(
        @Query("from") from: String? = null,
        @Query("to") to: String? = null
    ): Response<ResponseBody>

    @Headers("Accept: application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    @GET("reports/gst/gstr2-excel")
    @Streaming
    suspend fun downloadGstr2Excel(
        @Query("from") from: String? = null,
        @Query("to") to: String? = null
    ): Response<ResponseBody>

    @Headers("Accept: application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    @GET("reports/gst/gstr3b-excel")
    @Streaming
    suspend fun downloadGstr3bExcel(
        @Query("from") from: String? = null,
        @Query("to") to: String? = null
    ): Response<ResponseBody>

    @Headers("Accept: application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    @GET("reports/gst/hsn-excel")
    @Streaming
    suspend fun downloadHsnExcel(
        @Query("from") from: String? = null,
        @Query("to") to: String? = null
    ): Response<ResponseBody>

    @Headers("Accept: application/zip")
    @GET("reports/ca-bundle.zip")
    @Streaming
    suspend fun downloadCaBundleZip(
        @Query("from") from: String? = null,
        @Query("to") to: String? = null
    ): Response<ResponseBody>

    @Headers("Accept: application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    @GET("reports/sales/excel")
    @Streaming
    suspend fun downloadSalesRegister(
        @Query("from") from: String? = null,
        @Query("to") to: String? = null
    ): Response<ResponseBody>

    @Headers("Accept: application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    @GET("reports/purchases/excel")
    @Streaming
    suspend fun downloadPurchaseRegister(
        @Query("from") from: String? = null,
        @Query("to") to: String? = null
    ): Response<ResponseBody>

    @Headers("Accept: application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    @GET("reports/stock/excel")
    @Streaming
    suspend fun downloadStockReport(
        @Query("from") from: String? = null,
        @Query("to") to: String? = null
    ): Response<ResponseBody>

    @Headers("Accept: application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    @GET("reports/parties/excel")
    @Streaming
    suspend fun downloadPartyBalances(
        @Query("from") from: String? = null,
        @Query("to") to: String? = null
    ): Response<ResponseBody>

    @Headers("Accept: application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    @GET("reports/daybook/excel")
    @Streaming
    suspend fun downloadDayBook(
        @Query("from") from: String? = null,
        @Query("to") to: String? = null
    ): Response<ResponseBody>

    @Headers("Accept: application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    @GET("reports/profit-loss/excel")
    @Streaming
    suspend fun downloadProfitLoss(
        @Query("from") from: String? = null,
        @Query("to") to: String? = null
    ): Response<ResponseBody>

    @GET("reports/anomalies")
    suspend fun getPreFilingAnomalies(): Response<List<ApiPreFilingAnomalyDto>>

    // --- Unified Fast Sync ---
    @POST("sync/fast-sync")
    suspend fun fastSync(@Body request: ApiFastSyncRequest): Response<ApiFastSyncResponse>

    @GET("sync/fast-sync")
    suspend fun fastSyncGet(@Query("since") since: String? = null): Response<ApiFastSyncResponse>

    // --- Tri-Platform App Version & Force Update ---
    @GET("app/version-check")
    suspend fun checkAppVersion(
        @Query("platform") platform: String = "android",
        @Query("version") version: String? = null,
        @Query("build") build: Int? = null,
        @Query("channel") channel: String? = null
    ): Response<ApiAppVersionResponse>

    // --- Storefront Orders (Online Digital Store Inquiries -> GST Invoice) ---
    @GET("storefront-orders")
    suspend fun getStorefrontOrders(
        @Query("status") status: String? = null,
        @Query("q") q: String? = null
    ): Response<ApiStorefrontOrdersResponse>

    @GET("storefront-orders/{id}")
    suspend fun getStorefrontOrder(@Path("id") id: Long): Response<ApiStorefrontOrderDto>

    @PATCH("storefront-orders/{id}/status")
    suspend fun updateStorefrontOrderStatus(
        @Path("id") id: Long,
        @Body request: ApiUpdateStorefrontStatusRequest
    ): Response<ApiStorefrontOrderDto>

    @POST("storefront-orders/{id}/convert-to-invoice")
    suspend fun convertStorefrontOrderToInvoice(
        @Path("id") id: Long,
        @Body body: Map<String, String> = emptyMap()
    ): Response<ApiConvertStorefrontOrderResponse>

    // --- Unified Product Stock Timeline & Catalog PDF ---
    @GET("inventory/product/{id}/timeline")
    suspend fun getProductStockTimeline(@Path("id") productId: Long): Response<ApiProductStockTimelineResponse>

    @Headers("Accept: application/pdf", "Cache-Control: no-store, no-cache")
    @GET("products/catalog.pdf")
    @Streaming
    suspend fun downloadProductCatalogPdf(): Response<ResponseBody>

    // --- Product Categories & Multi-Godown Stock ---
    @GET("products/categories")
    suspend fun getProductCategories(): Response<List<ApiProductCategoryDto>>

    @POST("products/categories")
    suspend fun createProductCategory(@Body request: ApiCreateCategoryRequest): Response<ApiProductCategoryDto>

    @GET("godowns")
    suspend fun getGodowns(): Response<List<ApiGodownDto>>

    @POST("godowns")
    suspend fun createGodown(@Body request: ApiCreateGodownRequest): Response<ApiGodownDto>

    @GET("godowns/{id}/stock")
    suspend fun getGodownStock(@Path("id") godownId: Long): Response<List<ApiGodownStockItemDto>>

    @POST("godowns/transfers")
    suspend fun transferGodownStock(@Body request: ApiGodownTransferRequest): Response<Map<String, Any>>

    // --- Credit Note Impact ---
    @GET("credit-notes/{id}/impact")
    suspend fun getCreditNoteImpact(@Path("id") id: Long): Response<ApiCreditNoteImpactResponse>

    // --- E-Way Bill Generate / Part-B / Cancel / Hub / Slip ---
    @GET("orders/ewaybill/hub")
    suspend fun getEwayBillHub(): Response<ApiEwayHubResponse>

    @POST("orders/{id}/ewaybill/generate")
    suspend fun generateEwayBill(
        @Path("id") orderId: Long,
        @Body request: ApiEwayBillGenerateRequest
    ): Response<ApiEwayBillResponse>

    @POST("orders/{id}/ewaybill/update-vehicle")
    suspend fun updateEwayVehicle(
        @Path("id") orderId: Long,
        @Body request: ApiEwayBillUpdateVehicleRequest
    ): Response<ApiEwayBillResponse>

    @POST("orders/{id}/ewaybill/cancel")
    suspend fun cancelEwayBill(
        @Path("id") orderId: Long,
        @Body request: ApiEwayBillCancelRequest
    ): Response<ApiEwayBillResponse>

    @Headers("Accept: application/pdf", "Cache-Control: no-store, no-cache")
    @GET("orders/{id}/ewaybill/slip/pdf")
    @Streaming
    suspend fun downloadEwayBillSlipPdf(@Path("id") orderId: Long): Response<ResponseBody>

    // --- Wave 2: Treasury (Cash & Bank) & Expenses ---
    @GET("treasury/liquidity")
    suspend fun getTreasuryLiquidity(): Response<ApiTreasuryLiquidityDto>

    @GET("treasury/accounts")
    suspend fun getTreasuryAccounts(): Response<List<ApiTreasuryAccountDto>>

    @POST("treasury/accounts")
    suspend fun createTreasuryAccount(@Body request: ApiTreasuryAccountRequest): Response<ApiTreasuryAccountDto>

    @PUT("treasury/accounts/{id}")
    suspend fun updateTreasuryAccount(
        @Path("id") id: Long,
        @Body request: ApiTreasuryAccountRequest
    ): Response<ApiTreasuryAccountDto>

    @DELETE("treasury/accounts/{id}")
    suspend fun deleteTreasuryAccount(@Path("id") id: Long): Response<Map<String, Any>>

    @GET("treasury/accounts/{id}/transactions")
    suspend fun getTreasuryAccountTransactions(@Path("id") id: Long): Response<ApiTreasuryTransactionsResponse>

    @POST("treasury/accounts/{id}/adjust")
    suspend fun adjustTreasuryAccount(
        @Path("id") id: Long,
        @Body request: ApiTreasuryAdjustRequest
    ): Response<Map<String, Any>>

    @GET("treasury/transfers")
    suspend fun getTreasuryTransfers(): Response<List<ApiTreasuryTransferDto>>

    @POST("treasury/transfers")
    suspend fun createTreasuryTransfer(@Body request: ApiTreasuryTransferRequest): Response<ApiTreasuryTransferDto>

    @DELETE("treasury/transfers/{id}")
    suspend fun deleteTreasuryTransfer(@Path("id") id: Long): Response<Map<String, Any>>

    @GET("expenses/categories")
    suspend fun getExpenseCategories(): Response<List<ApiExpenseCategoryDto>>

    @POST("expenses/categories")
    suspend fun createExpenseCategory(@Body request: ApiExpenseCategoryRequest): Response<ApiExpenseCategoryDto>

    @GET("expenses")
    suspend fun getExpenses(): Response<List<ApiExpenseDto>>

    @GET("expenses/summary")
    suspend fun getExpenseSummary(): Response<ApiExpenseSummaryDto>

    @POST("expenses")
    suspend fun createExpense(@Body request: ApiExpenseRequest): Response<ApiExpenseDto>

    @PUT("expenses/{id}")
    suspend fun updateExpense(
        @Path("id") id: Long,
        @Body request: ApiExpenseRequest
    ): Response<ApiExpenseDto>

    @DELETE("expenses/{id}")
    suspend fun deleteExpense(@Path("id") id: Long): Response<Map<String, Any>>

    // --- Phase A: Accounting, Portal Submissions, E-Invoice QR & Status ---
    @GET("credit/customers/{id}/unpaid-invoices")
    suspend fun getCustomerUnpaidInvoices(@Path("id") customerId: Long): Response<List<ApiUnpaidInvoiceDto>>

    @POST("credit/invoices/{id}/apply-credits")
    suspend fun applyCreditsToInvoice(
        @Path("id") orderId: Long,
        @Body request: Map<String, @JvmSuppressWildcards Any>
    ): Response<Map<String, Any>>

    @GET("credit/payment-submissions")
    suspend fun getPortalPaymentSubmissions(@Query("status") status: String? = "pending"): Response<List<ApiPortalPaymentSubmissionDto>>

    @POST("credit/payment-submissions/{id}/review")
    suspend fun reviewPortalPaymentSubmission(
        @Path("id") submissionId: Long,
        @Body request: Map<String, String>
    ): Response<Map<String, Any>>

    @PUT("credit/transactions/{id}")
    suspend fun updateKhataTransaction(
        @Path("id") transactionId: Long,
        @Body request: ApiUpdateKhataTxRequest
    ): Response<ApiKhataTransactionDto>

    @PATCH("quotations/{id}/status")
    suspend fun updateQuotationStatus(
        @Path("id") id: Long,
        @Body request: Map<String, String>
    ): Response<ApiQuotationDto>

    @GET("delivery-challans/{id}/whatsapp")
    suspend fun getDeliveryChallanWhatsApp(@Path("id") id: Long): Response<ApiChallanWhatsAppResponse>

    @GET("credit-notes/next-number")
    suspend fun getNextCreditNoteNumber(): Response<ApiNextNumberResponse>

    @GET("credit-notes/{id}")
    suspend fun getCreditNoteDetail(@Path("id") id: Long): Response<ApiCreditNoteDto>

    @GET("purchases/orders/next-number")
    suspend fun getNextPoNumber(): Response<ApiNextNumberResponse>

    @GET("purchases/debit-notes/next-number")
    suspend fun getNextDebitNoteNumber(): Response<ApiNextNumberResponse>

    @GET("orders/{id}/einvoice/qr")
    suspend fun getOrderEInvoiceQr(@Path("id") orderId: Long): Response<ApiEInvoiceQrResponse>

    @GET("orders/{id}/einvoice/payload")
    suspend fun getOrderEInvoicePayload(@Path("id") orderId: Long): Response<Map<String, Any>>

    // --- Phase B: Business Profile, Storefront, WhatsApp Engine, E-Way Config & Change Password ---
    @GET("business-profile")
    suspend fun getBusinessProfile(): Response<ApiBusinessProfileDto>

    @PUT("business-profile")
    suspend fun updateBusinessProfile(@Body request: ApiBusinessProfileDto): Response<ApiBusinessProfileDto>

    @PUT("business-profile")
    suspend fun updateBusinessProfileFull(@Body request: ApiUpdateBusinessProfileRequest): Response<ApiBusinessProfileDto>

    @GET("settings/store")
    suspend fun getStoreSettings(): Response<ApiStoreSettingsDto>

    @PUT("settings/store")
    suspend fun updateStoreSettings(@Body request: ApiStoreSettingsDto): Response<ApiStoreSettingsDto>

    @GET("settings/whatsapp-engine")
    suspend fun getWhatsAppEngine(): Response<Map<String, Any>>

    @POST("settings/whatsapp-engine")
    suspend fun setWhatsAppEngine(@Body request: Map<String, String>): Response<Map<String, Any>>

    @POST("settings/whatsapp-web/connect")
    suspend fun connectWhatsAppWeb(): Response<Map<String, Any>>

    @GET("settings/ewaybill-config")
    suspend fun getEwayBillConfig(): Response<ApiEwayConfigDto>

    @POST("settings/ewaybill-config")
    suspend fun saveEwayBillConfig(@Body request: Map<String, @JvmSuppressWildcards Any>): Response<Map<String, Any>>

    @POST("settings/ewaybill-config/test")
    suspend fun testEwayBillConfig(): Response<Map<String, Any>>

    @POST("auth/change-password")
    suspend fun changePassword(@Body request: ApiChangePasswordRequest): Response<Map<String, Any>>

    @POST("account/delete")
    suspend fun deleteAccount(@Body request: ApiDeleteAccountRequest): Response<ApiDeleteAccountResponse>

    // --- Phase C & D: Batches, Serials/IMEI, POS Shifts, Tally XML & Portal Link ---
    @GET("products/{id}/batches")
    suspend fun getProductBatches(@Path("id") productId: Long): Response<List<ApiProductBatchDto>>

    @POST("products/{id}/batches")
    suspend fun createProductBatch(
        @Path("id") productId: Long,
        @Body request: Map<String, @JvmSuppressWildcards Any>
    ): Response<ApiProductBatchDto>

    @GET("inventory/near-expiry")
    suspend fun getNearExpiryBatches(): Response<List<ApiProductBatchDto>>

    @GET("serials/product/{productId}")
    suspend fun getProductSerials(@Path("productId") productId: Long): Response<List<ApiProductSerialDto>>

    @GET("serials/lookup/{query}")
    suspend fun lookupSerial(@Path("query") query: String): Response<List<ApiProductSerialDto>>

    @POST("serials/bulk-inward")
    suspend fun bulkInwardSerials(@Body request: Map<String, @JvmSuppressWildcards Any>): Response<Map<String, Any>>

    @GET("godowns/transfers/history")
    suspend fun getGodownTransferHistory(): Response<List<Map<String, Any>>>

    @GET("pos/shifts/current")
    suspend fun getCurrentPosShift(): Response<ApiPosShiftDto>

    @POST("pos/shifts/open")
    suspend fun openPosShift(@Body request: Map<String, @JvmSuppressWildcards Any>): Response<ApiPosShiftDto>

    @POST("pos/shifts/close")
    suspend fun closePosShift(@Body request: Map<String, @JvmSuppressWildcards Any>): Response<ApiPosShiftDto>

    @GET("pos/shifts/history")
    suspend fun getPosShiftHistory(): Response<List<ApiPosShiftDto>>

    @Headers("Accept: application/xml")
    @GET("reports/tally-xml")
    @Streaming
    suspend fun downloadTallyXml(
        @Query("from") from: String? = null,
        @Query("to") to: String? = null
    ): Response<ResponseBody>

    @GET("contacts/{id}/portal-link")
    suspend fun getContactPortalLink(@Path("id") contactId: Long): Response<ApiPortalLinkResponse>

    @GET("orders/{id}")
    suspend fun getOrderDetail(@Path("id") orderId: Long): Response<ApiOrderDto>

    @GET("credit/customers/{id}/available-credits")
    suspend fun getCustomerAvailableCredits(@Path("id") customerId: Long): Response<ApiAvailableCreditsResponse>

    @POST("credit-notes/{id}/apply-invoices")
    suspend fun applyCreditNoteToInvoices(
        @Path("id") creditNoteId: Long,
        @Body request: Map<String, @JvmSuppressWildcards Any>
    ): Response<Map<String, Any>>

    // --- Enterprise Telemetry & User-Level Activity Logs ---
    @POST("audit-logs/client-error-batch")
    suspend fun uploadClientErrorBatch(@Body request: ApiClientErrorBatchRequest): Response<Map<String, Any>>

    @GET("audit-logs")
    suspend fun getBusinessAuditLogs(
        @Query("module") module: String? = null,
        @Query("search") search: String? = null,
        @Query("limit") limit: Int = 40,
        @Query("offset") offset: Int = 0
    ): Response<ApiUserAuditLogsResponse>

    @GET("contacts/{id}/activities")
    suspend fun getContactActivities(
        @Path("id") contactId: Long,
        @Query("limit") limit: Int = 50
    ): Response<ApiContactActivitiesResponse>

    @GET("orders/{id}/activities")
    suspend fun getOrderActivities(
        @Path("id") orderId: Long,
        @Query("limit") limit: Int = 50
    ): Response<ApiContactActivitiesResponse>
}

