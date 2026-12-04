package com.digitalchopda.shared.network

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.readRawBytes
import io.ktor.http.HttpHeaders
import io.ktor.http.isSuccess

/**
 * Shared KMP API client for Android & iOS targeting https://app.digitalchopda.in/api/
 */
class ChopdaApiClient(
    private val httpClient: HttpClient
) {
    suspend fun healthCheck(): Result<ApiHealthResponse> = runCatching {
        val res = httpClient.get("health")
        if (!res.status.isSuccess()) error("Health check failed (${res.status.value})")
        res.body()
    }

    suspend fun loginWithPassword(username: String, password: String): Result<ApiLoginResponse> = runCatching {
        val res = httpClient.post("auth/login") {
            setBody(ApiLoginRequest(username = username.trim(), password = password))
        }
        val body: ApiLoginResponse = res.body()
        if (!res.status.isSuccess() || body.token.isNullOrBlank()) {
            error(body.error ?: "Login failed (${res.status.value})")
        }
        body
    }

    suspend fun sendOtp(phone: String): Result<ApiSendOtpResponse> = runCatching {
        val res = httpClient.post("auth/send-otp") {
            setBody(ApiSendOtpRequest(phone = phone.trim()))
        }
        if (!res.status.isSuccess()) error("Failed to send OTP (${res.status.value})")
        res.body()
    }

    suspend fun verifyOtp(phone: String, otp: String): Result<ApiLoginResponse> = runCatching {
        val res = httpClient.post("auth/verify-otp") {
            setBody(ApiVerifyOtpRequest(phone = phone.trim(), otp = otp.trim()))
        }
        val body: ApiLoginResponse = res.body()
        if (!res.status.isSuccess() || body.token.isNullOrBlank()) {
            error(body.error ?: "Invalid OTP (${res.status.value})")
        }
        body
    }

    suspend fun getBusinesses(): Result<List<ApiBusinessDto>> = runCatching {
        val res = httpClient.get("businesses")
        if (!res.status.isSuccess()) error("Failed to load businesses (${res.status.value})")
        res.body()
    }

    suspend fun getBusinessProfile(): Result<ApiBusinessProfileDto> = runCatching {
        val res = httpClient.get("business-profile")
        if (!res.status.isSuccess()) error("Failed to fetch business profile (${res.status.value})")
        res.body()
    }

    suspend fun updateBusinessProfile(request: ApiUpdateBusinessProfileRequest): Result<ApiBusinessProfileDto> = runCatching {
        val res = httpClient.put("business-profile") {
            setBody(request)
        }
        if (!res.status.isSuccess()) error("Failed to save invoice settings (${res.status.value})")
        res.body()
    }

    suspend fun getDashboardOverview(): Result<ApiDashboardOverviewResponse> = runCatching {
        val res = httpClient.get("dashboard/overview")
        if (!res.status.isSuccess()) error("Failed to fetch overview (${res.status.value})")
        res.body()
    }

    suspend fun getContacts(query: String? = null): Result<List<ApiContactDto>> = runCatching {
        val res = httpClient.get("contacts") {
            if (!query.isNullOrBlank()) parameter("q", query)
        }
        if (!res.status.isSuccess()) error("Failed to fetch parties (${res.status.value})")
        res.body()
    }

    suspend fun getProducts(): Result<List<ApiProductDto>> = runCatching {
        val res = httpClient.get("products")
        if (!res.status.isSuccess()) error("Failed to fetch products (${res.status.value})")
        res.body()
    }

    suspend fun getOrders(): Result<List<ApiOrderDto>> = runCatching {
        val res = httpClient.get("orders")
        if (!res.status.isSuccess()) error("Failed to fetch invoices (${res.status.value})")
        res.body()
    }

    suspend fun getQuotations(): Result<List<ApiQuotationDto>> = runCatching {
        val res = httpClient.get("quotations")
        if (!res.status.isSuccess()) error("Failed to fetch quotations (${res.status.value})")
        res.body()
    }

    suspend fun createOrder(request: ApiCreateOrderRequest): Result<ApiOrderDto> = runCatching {
        val res = httpClient.post("orders") {
            setBody(request)
        }
        if (!res.status.isSuccess()) error("Failed to create invoice (${res.status.value})")
        res.body()
    }

    /**
     * Streams fresh on-the-spot PDF bytes from the server with explicit no-cache headers.
     */
    suspend fun fetchOrderPdfBytes(orderId: Long, template: String? = null): Result<ByteArray> = runCatching {
        val res = httpClient.get("orders/$orderId/pdf") {
            header(HttpHeaders.Accept, "application/pdf")
            header(HttpHeaders.CacheControl, "no-store, no-cache")
            if (!template.isNullOrBlank()) parameter("template", template)
        }
        if (!res.status.isSuccess()) error("Failed to generate PDF (${res.status.value})")
        res.readRawBytes()
    }

    suspend fun fetchQuotationPdfBytes(quotationId: Long, template: String? = null): Result<ByteArray> = runCatching {
        val res = httpClient.get("quotations/$quotationId/pdf") {
            header(HttpHeaders.Accept, "application/pdf")
            header(HttpHeaders.CacheControl, "no-store, no-cache")
            if (!template.isNullOrBlank()) parameter("template", template)
        }
        if (!res.status.isSuccess()) error("Failed to generate Quotation PDF (${res.status.value})")
        res.readRawBytes()
    }
}
