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
    val jsonConfig = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
        explicitNulls = false
    }

    fun create(
        baseUrlProvider: () -> String,
        tokenProvider: () -> String?,
        companyIdProvider: () -> Long?,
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
                url(baseUrlProvider())
                contentType(ContentType.Application.Json)
                tokenProvider()?.takeIf { it.isNotBlank() }?.let { token ->
                    header("Authorization", "Bearer $token")
                }
                companyIdProvider()?.takeIf { it > 0L }?.let { companyId ->
                    header("X-Company-Id", companyId.toString())
                }
            }
        }
    }
}
