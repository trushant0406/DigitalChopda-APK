package com.digitalchopda.shared.network

import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.header
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

object ChopdaHttpClient {
    const val DEFAULT_PROD_BASE_URL = "https://app.digitalchopda.in/api/"
    const val HEADER_TENANT_BUSINESS_ID = "X-Business-Id"

    val jsonConfig = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
        explicitNulls = false
    }

    fun normalizeBaseUrl(raw: String): String {
        val trimmed = raw.trim().ifBlank { DEFAULT_PROD_BASE_URL }
        return if (trimmed.endsWith("/")) trimmed else "$trimmed/"
    }

    fun create(
        baseUrlProvider: () -> String = { DEFAULT_PROD_BASE_URL },
        tokenProvider: () -> String? = { null },
        companyIdProvider: () -> Long? = { null },
        enableLogging: Boolean = false
    ): HttpClient {
        return HttpClient {
            install(ContentNegotiation) {
                json(jsonConfig)
            }
            install(HttpTimeout) {
                connectTimeoutMillis = 15_000
                requestTimeoutMillis = 25_000
                socketTimeoutMillis = 25_000
            }
            if (enableLogging) {
                install(Logging) {
                    level = LogLevel.HEADERS
                }
            }
            defaultRequest {
                url(normalizeBaseUrl(baseUrlProvider()))
                contentType(ContentType.Application.Json)
                tokenProvider()?.takeIf { it.isNotBlank() }?.let { token ->
                    header("Authorization", "Bearer $token")
                }
                companyIdProvider()?.takeIf { it > 0L }?.let { businessId ->
                    header(HEADER_TENANT_BUSINESS_ID, businessId.toString())
                }
            }
        }
    }
}
