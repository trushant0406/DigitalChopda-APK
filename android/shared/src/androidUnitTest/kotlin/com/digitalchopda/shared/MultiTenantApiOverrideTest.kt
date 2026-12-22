package com.digitalchopda.shared

import com.digitalchopda.shared.network.ApiCreateContactRequest
import com.digitalchopda.shared.network.ApiPaymentInRequest
import com.digitalchopda.shared.network.ChopdaApiService
import com.digitalchopda.shared.network.ChopdaHttpClient
import kotlinx.coroutines.runBlocking
import java.net.ServerSocket
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MultiTenantApiOverrideTest {
    @Test
    fun multiTenantBusinessIdOverrideAndPaginatedProductQuery() = runBlocking {
        val capturedRequests = mutableListOf<Pair<String, Map<String, String>>>()
        val server = ServerSocket(0)
        val port = server.localPort
        val serverThread = Thread {
            try {
                repeat(3) {
                    server.accept().use { socket ->
                        val reader = socket.getInputStream().bufferedReader()
                        val requestLine = reader.readLine().orEmpty()
                        val headers = linkedMapOf<String, String>()
                        var contentLength = 0
                        while (true) {
                            val h = reader.readLine() ?: break
                            if (h.isBlank()) break
                            val idx = h.indexOf(':')
                            if (idx > 0) {
                                val k = h.substring(0, idx).trim().lowercase()
                                val v = h.substring(idx + 1).trim()
                                headers[k] = v
                                if (k == "content-length") contentLength = v.toIntOrNull() ?: 0
                            }
                        }
                        if (contentLength > 0) {
                            val buf = CharArray(contentLength)
                            var read = 0
                            while (read < contentLength) {
                                val n = reader.read(buf, read, contentLength - read)
                                if (n <= 0) break
                                read += n
                            }
                        }
                        synchronized(capturedRequests) {
                            capturedRequests.add(requestLine to headers)
                        }
                        val body = if (requestLine.contains("/products")) "[]" else """{"id":777,"amount":500.0,"direction":"in"}"""
                        val out = socket.getOutputStream()
                        val resp = "HTTP/1.1 200 OK\r\nContent-Type: application/json\r\nContent-Length: ${body.toByteArray().size}\r\nConnection: close\r\n\r\n$body"
                        out.write(resp.toByteArray())
                        out.flush()
                    }
                }
            } catch (_: Exception) {
            }
        }.apply { isDaemon = true; start() }

        try {
            val client = ChopdaHttpClient.create(
                baseUrlProvider = { "http://127.0.0.1:$port/api/" },
                tokenProvider = { "tok_test" },
                companyIdProvider = { 99L }
            )
            val api = ChopdaApiService(client)

            val payRes = api.createPaymentIn(
                ApiPaymentInRequest(amount = 500.0, name = "Demo"),
                businessIdOverride = 37L
            )
            assertTrue(payRes.isSuccessful)

            val contactRes = api.createContact(
                ApiCreateContactRequest(name = "Party", phone = "9876543210"),
                businessIdOverride = 42L
            )
            assertTrue(contactRes.isSuccessful)

            val prodRes = api.getProducts(
                query = "valve",
                gstRate = 18.0,
                stockFilter = "low",
                page = 2,
                limit = 50
            )
            assertTrue(prodRes.isSuccessful)

            serverThread.join(3000)
            assertEquals(3, capturedRequests.size)
            assertEquals("37", capturedRequests[0].second["x-business-id"])
            assertEquals("42", capturedRequests[1].second["x-business-id"])
            val prodReqLine = capturedRequests[2].first
            assertEquals("99", capturedRequests[2].second["x-business-id"])
            assertTrue(prodReqLine.contains("q=valve"))
            assertTrue(prodReqLine.contains("gst_rate=18.0"))
            assertTrue(prodReqLine.contains("stock_filter=low"))
            assertTrue(prodReqLine.contains("page=2"))
            assertTrue(prodReqLine.contains("limit=50"))
            client.close()
        } finally {
            server.close()
        }
    }
}
