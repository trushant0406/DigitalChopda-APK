package com.digitalchopda.shared

import com.digitalchopda.shared.core.security.TokenStorage
import com.digitalchopda.shared.domain.model.LineItem
import com.digitalchopda.shared.domain.model.SequenceLease
import com.digitalchopda.shared.domain.model.buildOfflineSubseriesPrefix
import com.digitalchopda.shared.domain.model.buildReturnItemQuotas
import com.digitalchopda.shared.domain.model.formatQuantity
import com.digitalchopda.shared.domain.model.stepQuantityDown
import com.digitalchopda.shared.domain.model.stepQuantityUp
import com.digitalchopda.shared.domain.usecase.AllocateLeaseUseCase
import com.digitalchopda.shared.network.ApiCreateOrderRequest
import com.digitalchopda.shared.network.ApiLeaseRequest
import com.digitalchopda.shared.network.ApiOrderItemRequest
import com.digitalchopda.shared.network.ChopdaApiService
import com.digitalchopda.shared.network.ChopdaHttpClient
import com.digitalchopda.shared.network.extractApiError
import kotlinx.coroutines.test.runTest
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.InetAddress
import java.net.ServerSocket
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference
import kotlin.concurrent.thread
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class OfflineInvoiceAndSyncParityTest {

    private fun newMemoryTokenStorage(baseUrl: String): TokenStorage {
        val backing = mutableMapOf<String, String>()
        val store = object : SecureKeyValueStore {
            override fun getString(key: String): String? = backing[key]
            override fun putString(key: String, value: String) { backing[key] = value }
            override fun remove(key: String) { backing.remove(key) }
            override fun clear() { backing.clear() }
        }
        return TokenStorage(store = store, defaultBaseUrl = baseUrl).apply {
            saveTokens("access-1", "refresh-1")
            saveUserSession("1", "9876543210", 1L, "owner")
        }
    }

    private class StubHttpServer(
        private val handler: (method: String, path: String, headers: Map<String, String>, body: String) -> Pair<Int, String>
    ) : AutoCloseable {
        private val server = ServerSocket(0, 10, InetAddress.getByName("127.0.0.1"))
        private val running = AtomicBoolean(true)
        val port: Int get() = server.localPort

        private val worker = thread(isDaemon = true) {
            while (running.get()) {
                val sock = try { server.accept() } catch (_: Exception) { break }
                try {
                    val reader = BufferedReader(InputStreamReader(sock.getInputStream()))
                    val requestLine = reader.readLine() ?: continue
                    val parts = requestLine.split(" ")
                    val method = parts.getOrElse(0) { "GET" }
                    val path = parts.getOrElse(1) { "/" }
                    val hdrs = mutableMapOf<String, String>()
                    var contentLength = 0
                    while (true) {
                        val line = reader.readLine() ?: break
                        if (line.isEmpty()) break
                        val idx = line.indexOf(':')
                        if (idx > 0) {
                            val k = line.substring(0, idx).trim().lowercase()
                            val v = line.substring(idx + 1).trim()
                            hdrs[k] = v
                            if (k == "content-length") contentLength = v.toIntOrNull() ?: 0
                        }
                    }
                    val body = if (contentLength > 0) {
                        val buf = CharArray(contentLength)
                        var read = 0
                        while (read < contentLength) {
                            val r = reader.read(buf, read, contentLength - read)
                            if (r <= 0) break
                            read += r
                        }
                        String(buf, 0, read)
                    } else ""

                    val (code, respBody) = handler(method, path, hdrs, body)
                    val bytes = respBody.toByteArray(Charsets.UTF_8)
                    val reason = when (code) {
                        200 -> "OK"
                        201 -> "Created"
                        400 -> "Bad Request"
                        401 -> "Unauthorized"
                        503 -> "Service Unavailable"
                        else -> "Error"
                    }
                    val headerStr = "HTTP/1.1 $code $reason\r\nContent-Type: application/json\r\nContent-Length: ${bytes.size}\r\nConnection: close\r\n\r\n"
                    sock.getOutputStream().apply {
                        write(headerStr.toByteArray(Charsets.US_ASCII))
                        write(bytes)
                        flush()
                    }
                } finally {
                    runCatching { sock.close() }
                }
            }
        }

        override fun close() {
            running.set(false)
            runCatching { server.close() }
            runCatching { worker.join(500) }
        }
    }

    @Test
    fun rule46SubseriesNamingRespects16CharLimitAndAllowedCharset() {
        val cases = listOf(
            Triple("INV-", "M1", 4) to "INV-M1-0001",
            Triple("HET", "M2", 4) to "HET-M2-0001",
            Triple("DC/26/", "M1", 4) to "DC/26-M1-0001",
            Triple("VERYLONGCOMPANYPREFIX-", "M12", 4) to "VERYLON-M12-0001"
        )
        val rule46Regex = Regex("^[A-Za-z0-9/-]{1,16}$")

        for ((input, expected) in cases) {
            val (bizPrefix, tag, pad) = input
            val prefix = buildOfflineSubseriesPrefix(bizPrefix, tag, pad)
            val lease = SequenceLease(
                companyId = 1L,
                prefix = prefix,
                financialYear = "26-27",
                rangeStart = 1L,
                rangeEnd = 200L,
                currentCursor = 1L,
                padding = pad,
                formatStyle = "direct",
                seriesMode = "device_subseries",
                deviceTag = tag
            )
            val alloc = AllocateLeaseUseCase().allocateNextInvoiceNumber(lease)
            assertEquals(expected, alloc.allocatedNumber)
            assertTrue(rule46Regex.matches(alloc.allocatedNumber), "Rule 46 failed for ${alloc.allocatedNumber}")
            assertFalse(alloc.allocatedNumber.contains("-/"), "No '-/' double separator allowed: ${alloc.allocatedNumber}")
            assertEquals(2L, alloc.updatedLease.currentCursor)
        }
    }

    @Test
    fun apiClientRefreshes401ScopesBusinessIdOverrideAndHandlesOfflineErrors() = runTest {
        val seenRequests = CopyOnWriteArrayList<Triple<String, String, String>>()
        val nextOrderId = AtomicInteger(800)
        val failNextWith = AtomicReference<Int?>(null)
        val requireAuthRefreshOnce = AtomicBoolean(true)

        val server = StubHttpServer { method, path, headers, body ->
            if (method == "POST" && path.endsWith("/auth/refresh")) {
                return@StubHttpServer 200 to """{"token":"access-refreshed","refreshToken":"refresh-2"}"""
            }
            if (method == "POST" && path.endsWith("/leases/acquire")) {
                assertTrue(body.contains("\"series_mode\":\"device_subseries\""), body)
                return@StubHttpServer 201 to """{"ok":true,"success":true,"lease_id":9,"prefix":"INV-M1-","financial_year":"26-27","range_start":1,"range_end":200,"series_mode":"device_subseries","device_tag":"M1","padding":4,"format_style":"direct"}"""
            }
            if (method == "GET" && path.contains("/credit-notes/orders/42/returnable-items")) {
                return@StubHttpServer 200 to """{"is_fully_returned":false,"total_billed_qty":5.0,"total_returned_qty":2.0,"items":[{"id":1,"product_name":"Widget A","quantity":3.0,"billed_quantity":5.0,"already_returned_quantity":2.0,"remaining_returnable_quantity":3.0,"unit_price":90.0,"gst_rate":18.0,"hsn_code":"8471"}]}"""
            }
            if (method == "POST" && path.endsWith("/orders")) {
                if (requireAuthRefreshOnce.compareAndSet(true, false)) {
                    return@StubHttpServer 401 to """{"error":"Token expired"}"""
                }
                val errCode = failNextWith.getAndSet(null)
                if (errCode == 503) return@StubHttpServer 503 to """{"error":"Backend restarting"}"""
                if (errCode == 400) return@StubHttpServer 400 to """{"error":"Insufficient stock"}"""
                val bizHdr = headers["x-business-id"] ?: ""
                val authHdr = headers["authorization"] ?: ""
                seenRequests.add(Triple(bizHdr, authHdr, body))
                val id = nextOrderId.incrementAndGet()
                return@StubHttpServer 201 to """{"id":$id,"order_number":"ORD-$id","invoice_number":"INV-M1-0001","payment_status":"paid","grand_total":118.0}"""
            }
            200 to "{}"
        }

        try {
            val tokenStorage = newMemoryTokenStorage("http://127.0.0.1:${server.port}/api/")
            lateinit var api: ChopdaApiService
            api = ChopdaApiService(
                httpClientProvider = {
                    ChopdaHttpClient.create(
                        baseUrlProvider = { "http://127.0.0.1:${server.port}/api/" },
                        tokenProvider = { tokenStorage.getAccessToken() },
                        companyIdProvider = { 1L }
                    )
                },
                onUnauthorizedRefresh = {
                    val res = api.refreshToken(tokenStorage.getRefreshToken())
                    val body = res.body()
                    if (res.isSuccessful && body?.token != null) {
                        tokenStorage.saveTokens(body.token, body.refreshToken ?: tokenStorage.getRefreshToken())
                        true
                    } else false
                }
            )

            // 1) Order for company 2 while active company is 1 triggers 401 refresh + retry with X-Business-Id: 2
            val orderReq = ApiCreateOrderRequest(
                phone = "9876543210",
                name = "Offline Buyer",
                items = listOf(ApiOrderItemRequest(productName = "Widget", quantity = 1.0, unitPrice = 100.0, gstRate = 18.0)),
                paymentStatus = "paid",
                invoiceNumber = "HET-M1-0001"
            )
            val res = api.createOrder(orderReq, businessIdOverride = 2L)
            assertTrue(res.isSuccessful)
            assertEquals("access-refreshed", tokenStorage.getAccessToken())
            assertEquals("2", seenRequests.first().first)
            assertEquals("Bearer access-refreshed", seenRequests.first().second)

            // 2) Device sub-series lease acquisition
            val leaseRes = api.acquireLease(ApiLeaseRequest(deviceId = "DEV-99", seriesMode = "device_subseries"))
            assertTrue(leaseRes.isSuccessful)
            assertEquals("INV-M1-", leaseRes.body()?.prefix)
            assertEquals("direct", leaseRes.body()?.formatStyle)
            assertEquals(4, leaseRes.body()?.padding)

            // 3) Transient 503 vs Permanent 400 parsing
            failNextWith.set(503)
            val res503 = api.createOrder(orderReq)
            assertFalse(res503.isSuccessful)
            assertEquals(503, res503.code())

            failNextWith.set(400)
            val res400 = api.createOrder(orderReq)
            assertFalse(res400.isSuccessful)
            assertEquals(400, res400.code())
            assertEquals("Insufficient stock", extractApiError(res400.errorBodyText(), "fallback"))

            // 4) Returnable credit note items contract
            val retRes = api.getReturnableOrderItems(42L)
            assertTrue(retRes.isSuccessful)
            val retBody = retRes.body()!!
            assertFalse(retBody.isFullyReturned)
            assertEquals(1, retBody.items.size)
            assertEquals(5.0, retBody.items[0].billedQuantity)
            assertEquals(2.0, retBody.items[0].alreadyReturnedQuantity)
            assertEquals(3.0, retBody.items[0].remainingReturnableQuantity)

            // 5) Unreachable host returns statusCode == 0 without crashing
            val offlineApi = ChopdaApiService(
                httpClientProvider = {
                    ChopdaHttpClient.create(baseUrlProvider = { "http://127.0.0.1:1/api/" })
                }
            )
            val offlineRes = offlineApi.createOrder(orderReq)
            assertEquals(0, offlineRes.code())
        } finally {
            server.close()
        }
    }

    @Test
    fun creditNoteReturnableQuotaComputesPartialAndFullReturnsAccurately() {
        val billed = listOf(
            LineItem(itemId = 1L, title = "Widget A", unitPrice = 100.0, quantity = 5.0, gstRatePercent = 18.0, discountPercent = 10.0),
            LineItem(itemId = 2L, title = "Cable B", unitPrice = 50.0, quantity = 2.0, gstRatePercent = 18.0)
        )
        val quotas = buildReturnItemQuotas(
            billedItems = billed,
            alreadyReturnedByName = mapOf("  widget a " to 3.0, "cable b" to 2.0)
        )
        assertEquals(2, quotas.size)
        // Widget A: 5 billed - 3 returned = 2 remaining, net discounted price 90.0
        assertEquals(5.0, quotas[0].billedQuantity)
        assertEquals(3.0, quotas[0].alreadyReturnedQuantity)
        assertEquals(2.0, quotas[0].remainingQuantity)
        assertEquals(90.0, quotas[0].unitPrice)
        assertFalse(quotas[0].isFullyReturned)

        // Cable B: 2 billed - 2 returned = 0 remaining
        assertEquals(2.0, quotas[1].billedQuantity)
        assertEquals(2.0, quotas[1].alreadyReturnedQuantity)
        assertEquals(0.0, quotas[1].remainingQuantity)
        assertTrue(quotas[1].isFullyReturned)
    }

    @Test
    fun quantityStepperMovesCleanlyToZeroAndBackToWholeNumbers() {
        // Decrease from 2 -> 1 -> 0 (never 0.01)
        val afterOneDec = stepQuantityDown(2.0, min = 0.0)
        assertEquals(1.0, afterOneDec)
        val afterZeroDec = stepQuantityDown(afterOneDec, min = 0.0)
        assertEquals(0.0, afterZeroDec)
        assertEquals("0", formatQuantity(afterZeroDec))

        // Increase from 0 -> 1 -> 2 (never 1.01 -> 2.01)
        val up1 = stepQuantityUp(afterZeroDec, max = 5.0)
        assertEquals(1.0, up1)
        val up2 = stepQuantityUp(up1, max = 5.0)
        assertEquals(2.0, up2)
        assertEquals("2", formatQuantity(up2))

        // Fractional remaining cap edge case: 0 -> 0.5 max, and 2.5 -> 1.5 -> 0.5 -> 0.0
        assertEquals(0.5, stepQuantityUp(0.0, max = 0.5))
        assertEquals(1.5, stepQuantityDown(2.5, min = 0.0))
        assertEquals(0.5, stepQuantityDown(1.5, min = 0.0))
        assertEquals(0.0, stepQuantityDown(0.5, min = 0.0))

        // Integer stepper floor min = 1 stays at 1
        assertEquals(1.0, stepQuantityDown(1.0, min = 1.0))
    }

    @Test
    fun purchaseContractsHandlePartialNextNumberReturnableItemsAndPoStatus() = runTest {
        val capturedPatchBody = AtomicReference<String?>()
        StubHttpServer { method, path, _, body ->
            when {
                method == "GET" && path.endsWith("/purchases/next-number") ->
                    200 to """{"suggestedNumber":"PUR-0042"}"""
                method == "PATCH" && path.endsWith("/purchases/orders/77/status") -> {
                    capturedPatchBody.set(body)
                    200 to """{"ok":true,"success":true,"order":{"id":77,"contact_id":9,"po_number":"PO-0077","status":"approved","total_amount":5000.0},"items":[]}"""
                }
                method == "GET" && path.endsWith("/purchases/55/returnable-items") ->
                    200 to """{"purchase":{"id":55,"business_id":1,"contact_id":9,"purchase_number":"PUR-0055","supplier_invoice_no":"SUP-88","total_amount":1180.0},"prior_debited_amount":236.0,"max_returnable_amount":944.0,"items":[{"id":1,"product_id":10,"product_name":"Sugar Bag","quantity":10.0,"purchased_quantity":10.0,"returned_quantity":2.0,"remaining_returnable_quantity":8.0,"unit_price":100.0,"gst_rate":18.0}]}"""
                else -> 404 to """{"error":"not found"}"""
            }
        }.use { server ->
            val baseUrl = "http://127.0.0.1:${server.port}/api/"
            val tokenStorage = newMemoryTokenStorage(baseUrl)
            val httpClient = ChopdaHttpClient.create(
                baseUrlProvider = { baseUrl },
                tokenProvider = { tokenStorage.getAccessToken() },
                companyIdProvider = { 1L }
            )
            val api = ChopdaApiService(httpClientProvider = { httpClient })

            val nextNumRes = api.getNextPurchaseNumber()
            assertTrue(nextNumRes.isSuccessful)
            assertEquals("PUR-0042", nextNumRes.body()?.suggestedNumber)

            val poRes = api.updatePurchaseOrderStatus(77L, "approved")
            assertTrue(poRes.isSuccessful)
            assertEquals("approved", poRes.body()?.order?.status)
            assertTrue(capturedPatchBody.get().orEmpty().contains("approved"))

            val retRes = api.getPurchaseReturnableItems(55L)
            assertTrue(retRes.isSuccessful)
            val retBody = retRes.body()!!
            assertEquals(944.0, retBody.maxReturnableAmount)
            assertEquals(8.0, retBody.items.first().remainingReturnableQuantity)
            assertEquals("SUP-88", retBody.purchase?.supplierInvoiceNo)
            httpClient.close()
        }
    }
}
