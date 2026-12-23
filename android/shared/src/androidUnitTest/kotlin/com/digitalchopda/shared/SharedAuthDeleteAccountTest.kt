package com.digitalchopda.shared

import com.digitalchopda.shared.core.network.SyncCoordinator
import com.digitalchopda.shared.core.security.TokenStorage
import com.digitalchopda.shared.data.local.entity.CreditNoteEntity
import com.digitalchopda.shared.data.local.entity.QuotationEntity
import com.digitalchopda.shared.data.repository.AuthRepository
import com.digitalchopda.shared.data.repository.StaffWorkspaceConfirmationRequiredException
import com.digitalchopda.shared.domain.model.Company
import com.digitalchopda.shared.domain.model.Invoice
import com.digitalchopda.shared.domain.model.LineItem
import com.digitalchopda.shared.domain.model.Purchase
import com.digitalchopda.shared.network.ApiOrderDto
import com.digitalchopda.shared.network.ChopdaApiService
import com.digitalchopda.shared.network.ChopdaHttpClient
import kotlinx.coroutines.test.runTest
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.InetAddress
import java.net.ServerSocket
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference
import kotlin.concurrent.thread
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SharedAuthDeleteAccountTest {

    @Test
    fun deleteAccountHandles409ConfirmationWithoutWipingAndWipesAllLocalStateOn200() = runTest {
        val statusCode = AtomicInteger(409)
        val responseBody = AtomicReference(
            """{"error":"Staff confirmation required","code":"STAFF_WORKSPACE_CONFIRMATION_REQUIRED","staffCount":3}"""
        )
        val running = AtomicBoolean(true)
        val server = ServerSocket(0, 5, InetAddress.getByName("127.0.0.1"))
        val worker = thread(isDaemon = true) {
            while (running.get()) {
                val sock = try {
                    server.accept()
                } catch (_: Exception) {
                    break
                }
                try {
                    val reader = BufferedReader(InputStreamReader(sock.getInputStream()))
                    var contentLength = 0
                    while (true) {
                        val line = reader.readLine() ?: break
                        if (line.isEmpty()) break
                        if (line.startsWith("Content-Length:", ignoreCase = true)) {
                            contentLength = line.substringAfter(":").trim().toIntOrNull() ?: 0
                        }
                    }
                    if (contentLength > 0) {
                        val buf = CharArray(contentLength)
                        var read = 0
                        while (read < contentLength) {
                            val r = reader.read(buf, read, contentLength - read)
                            if (r <= 0) break
                            read += r
                        }
                    }
                    val bodyBytes = responseBody.get().toByteArray(Charsets.UTF_8)
                    val code = statusCode.get()
                    val reason = if (code == 200) "OK" else "Conflict"
                    val headers = "HTTP/1.1 $code $reason\r\nContent-Type: application/json\r\nContent-Length: ${bodyBytes.size}\r\nConnection: close\r\n\r\n"
                    val out = sock.getOutputStream()
                    out.write(headers.toByteArray(Charsets.US_ASCII))
                    out.write(bodyBytes)
                    out.flush()
                } finally {
                    runCatching { sock.close() }
                }
            }
        }

        try {
            val port = server.localPort
            val backing = mutableMapOf<String, String>()
            val kvStore = object : SecureKeyValueStore {
                override fun getString(key: String): String? = backing[key]
                override fun putString(key: String, value: String) { backing[key] = value }
                override fun remove(key: String) { backing.remove(key) }
                override fun clear() { backing.clear() }
            }
            val tokenStorage = TokenStorage(
                store = kvStore,
                defaultBaseUrl = "http://127.0.0.1:$port/api/"
            )
            tokenStorage.saveTokens("tok-live", "ref-live")
            tokenStorage.saveUserSession("42", "9876543210", 9L, "owner")
            SyncCoordinator.setSseConnected(true)
            SyncCoordinator.markSynced("invoices:9")

            var pdfsCleared = false
            val fakePdfStorage = object : PdfScratchStorage {
                override fun writeTempPdf(subDir: String, filename: String, bytes: ByteArray): String? = null
                override fun saveExportBytes(subDir: String, filename: String, mimeType: String, bytes: ByteArray, shareImmediately: Boolean): String? = null
                override fun generateOfflineInvoicePdf(company: Company, order: ApiOrderDto, template: String): String? = null
                override fun generateOfflineInvoicePdf(company: Company, invoice: Invoice, template: String): String? = null
                override fun generateOfflineQuotationPdf(company: Company, quotation: QuotationEntity, items: List<LineItem>, template: String): String? = null
                override fun generateOfflineCreditNotePdf(company: Company, creditNote: CreditNoteEntity, items: List<LineItem>, template: String): String? = null
                override fun generateOfflinePurchasePdf(company: Company, purchase: Purchase, supplierName: String, supplierPhone: String): String? = null
                override fun generateOfflineShippingLabelPdf(company: Company, invoice: Invoice): String? = null
                override fun invalidateCachedPdf(subDir: String, filename: String) {}
                override fun clearAllPdfs() { pdfsCleared = true }
            }

            val apiService = ChopdaApiService(
                httpClientProvider = {
                    ChopdaHttpClient.create(
                        baseUrlProvider = { "http://127.0.0.1:$port/api/" },
                        tokenProvider = { tokenStorage.getAccessToken() }
                    )
                }
            )
            val authRepo = AuthRepository(
                tokenStorage = tokenStorage,
                apiService = apiService,
                pdfStorage = fakePdfStorage
            )

            // 1) 409 STAFF_WORKSPACE_CONFIRMATION_REQUIRED leaves local session intact
            val step1Res = authRepo.deleteAccount(
                password = "secret",
                confirmPhrase = "DELETE",
                confirmDeleteOwnedWorkspacesAndStaff = false
            )
            assertTrue(step1Res.isFailure)
            val ex = step1Res.exceptionOrNull()
            assertTrue(ex is StaffWorkspaceConfirmationRequiredException)
            assertEquals(3, ex.staffCount)
            assertTrue(tokenStorage.isLoggedIn())
            assertFalse(pdfsCleared)

            // 2) 200 success wipes TokenStorage, SyncCoordinator, and cached PDFs
            statusCode.set(200)
            responseBody.set("""{"success":true,"deleted":true,"message":"Deleted"}""")
            val step2Res = authRepo.deleteAccount(
                password = "secret",
                confirmPhrase = "DELETE",
                confirmDeleteOwnedWorkspacesAndStaff = true
            )
            assertTrue(step2Res.isSuccess, "Expected deleteAccount success: ${step2Res.exceptionOrNull()}")
            assertFalse(tokenStorage.isLoggedIn())
            assertTrue(backing.isEmpty())
            assertFalse(SyncCoordinator.isSseConnected.value)
            assertTrue(SyncCoordinator.shouldSyncScreenEntry("invoices:9"))
            assertTrue(pdfsCleared)
        } finally {
            running.set(false)
            runCatching { server.close() }
            runCatching { worker.join(500) }
        }
    }

    @Test
    fun logoutClearsFastSyncWatermarksBackfillCursorsAndReportFilters() = runTest {
        val backing = mutableMapOf<String, String>()
        val kvStore = object : SecureKeyValueStore {
            override fun getString(key: String): String? = backing[key]
            override fun putString(key: String, value: String) { backing[key] = value }
            override fun remove(key: String) { backing.remove(key) }
            override fun clear() { backing.clear() }
        }
        val tokenStorage = TokenStorage(store = kvStore)
        tokenStorage.saveTokens("tok-live", "ref-live")
        tokenStorage.saveUserSession("7", "9999999999", 42L, "owner")
        tokenStorage.setLastFastSyncTime(42L, "2026-12-23T10:00:00.000Z")
        tokenStorage.setBackfillCursor(42L, "orders", 123L)
        tokenStorage.setBackfillDone(42L, "contacts", true)
        com.digitalchopda.shared.presentation.gst.ReportFilterSessionStore.activeCompanyId = 42L
        com.digitalchopda.shared.presentation.gst.ReportFilterSessionStore.put(
            "gstr1",
            com.digitalchopda.shared.presentation.gst.ActiveReportFilterConfig(fromDate = "2026-12-01", toDate = "2026-12-23"),
            companyId = 42L
        )

        val authRepo = AuthRepository(tokenStorage = tokenStorage, apiService = null)
        authRepo.logout()

        assertFalse(tokenStorage.isLoggedIn())
        assertEquals(0L, tokenStorage.getActiveCompanyId())
        assertEquals(null, tokenStorage.getLastFastSyncTime(42L))
        assertEquals(null, tokenStorage.getBackfillCursor(42L, "orders"))
        assertFalse(tokenStorage.isBackfillDone(42L, "contacts"))
        assertEquals(0L, com.digitalchopda.shared.presentation.gst.ReportFilterSessionStore.activeCompanyId)
        assertEquals(null, com.digitalchopda.shared.presentation.gst.ReportFilterSessionStore.get("gstr1", 42L))
    }
}
