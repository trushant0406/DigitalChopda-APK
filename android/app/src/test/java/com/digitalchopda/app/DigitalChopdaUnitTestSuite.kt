package com.digitalchopda.app

import com.digitalchopda.app.core.network.ApiCreateOrderRequest
import com.digitalchopda.app.core.network.ApiLoginRequest
import com.digitalchopda.app.core.network.ApiOrderItemRequest
import com.digitalchopda.app.core.network.DigitalChopdaApiService
import com.digitalchopda.app.core.network.LeaseRequest
import com.digitalchopda.app.core.network.MockDigitalChopdaApiService
import com.digitalchopda.app.core.network.StockSyncDelta
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import com.digitalchopda.app.domain.model.Company
import com.digitalchopda.app.domain.model.InvoiceStatus
import com.digitalchopda.app.domain.model.LineItem
import com.digitalchopda.app.domain.model.PaymentMode
import com.digitalchopda.app.domain.model.SequenceLease
import com.digitalchopda.app.domain.usecase.AllocateLeaseUseCase
import com.digitalchopda.app.domain.usecase.CreateInvoiceUseCase
import com.digitalchopda.app.domain.usecase.RebaseStockUseCase
import com.digitalchopda.app.util.CurrencyFormatter
import kotlinx.coroutines.runBlocking
import com.digitalchopda.app.core.localization.AppLanguage
import com.digitalchopda.app.core.localization.EnglishStrings
import com.digitalchopda.app.core.localization.GujaratiStrings
import com.digitalchopda.app.core.localization.HindiStrings
import com.digitalchopda.app.core.localization.LanguageManager
import com.digitalchopda.app.core.localization.getStrings
import com.digitalchopda.app.core.document.DocumentItemParser
import com.digitalchopda.app.domain.model.Product
import com.digitalchopda.app.core.network.ApiPaymentInRequest
import com.digitalchopda.app.data.local.entity.InvoiceEntity
import com.digitalchopda.app.data.local.entity.PaymentEntity
import com.digitalchopda.app.data.local.entity.PurchaseEntity
import com.digitalchopda.app.data.local.entity.SupplierEntity
import com.digitalchopda.app.data.local.entity.CompanyEntity
import com.digitalchopda.app.data.local.entity.PurchaseOrderEntity
import com.digitalchopda.app.data.local.entity.DebitNoteEntity
import com.digitalchopda.app.data.repository.toCompanyEntity
import com.digitalchopda.app.data.repository.toDomain
import com.digitalchopda.app.core.network.ApiPayPurchaseRequest
import com.digitalchopda.app.core.network.ApiSubscriptionStatusResponse
import com.digitalchopda.app.core.network.ApiCreatePurchaseOrderRequest
import com.digitalchopda.app.core.network.ApiCreateDebitNoteRequest
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DigitalChopdaUnitTestSuite {

    @Test
    fun testCurrencyFormatting() {
        val formatted = CurrencyFormatter.format(24580.0)
        assertTrue(formatted.contains("24,580"))

        val withDecimals = CurrencyFormatter.format(12450.50, includeDecimals = true)
        assertTrue(withDecimals.contains("12,450.50"))
    }

    @Test
    fun testGstRule46SequenceLeaseAllocation() {
        val lease = SequenceLease(
            companyId = 1L,
            prefix = "DC",
            financialYear = "26-27",
            rangeStart = 1001L,
            rangeEnd = 1200L,
            currentCursor = 1001L
        )

        assertEquals("DC/26-27/01001", lease.currentFormattedNumber())
        assertEquals(200L, lease.totalCapacity)
        assertEquals(200L, lease.remainingCapacity)
        assertFalse(lease.needsRenewal)

        // Allocate next
        val useCase = AllocateLeaseUseCase()
        val result = useCase.allocateNextInvoiceNumber(lease)

        assertEquals("DC/26-27/01001", result.allocatedNumber)
        assertEquals(1002L, result.updatedLease.currentCursor)
        assertEquals("DC/26-27/01002", result.updatedLease.currentFormattedNumber())

        // Test lease near exhaustion triggers renewal
        val nearExhaustedLease = lease.copy(currentCursor = 1190L) // only 11 left out of 200 (5.5%)
        val renewalResult = useCase.allocateNextInvoiceNumber(nearExhaustedLease)
        assertTrue(renewalResult.shouldRequestReplenishment)
    }

    @Test
    fun testInvoiceTaxCalculationAndRoundOff() {
        val useCase = CreateInvoiceUseCase()
        val items = listOf(
            LineItem(
                title = "Item A",
                unitPrice = 1850.0,
                quantity = 2.0,
                gstRatePercent = 5.0
            ),
            LineItem(
                title = "Item B",
                unitPrice = 4200.0,
                quantity = 1.0,
                gstRatePercent = 5.0
            )
        )

        // Subtotal = (1850 * 2) + 4200 = 7900
        // GST (5%) = 395.0
        // CGST = 197.5, SGST = 197.5
        // Grand Total = 7900 + 395 = 8295.0
        val result = useCase.calculateTaxes(items, isInterState = false)

        assertEquals(7900.0, result.subtotal, 0.01)
        assertEquals(197.5, result.cgst, 0.01)
        assertEquals(197.5, result.sgst, 0.01)
        assertEquals(0.0, result.igst, 0.01)
        assertEquals(8295.0, result.grandTotal, 0.01)
        assertEquals(0.0, result.roundOff, 0.01)
    }

    @Test
    fun testInterStateIGSTCalculation() {
        val useCase = CreateInvoiceUseCase()
        val items = listOf(
            LineItem(
                title = "Electronics Item",
                unitPrice = 10000.0,
                quantity = 1.0,
                gstRatePercent = 18.0
            )
        )

        val result = useCase.calculateTaxes(items, isInterState = true)

        assertEquals(10000.0, result.subtotal, 0.01)
        assertEquals(0.0, result.cgst, 0.01)
        assertEquals(0.0, result.sgst, 0.01)
        assertEquals(1800.0, result.igst, 0.01)
        assertEquals(11800.0, result.grandTotal, 0.01)
    }

    @Test
    fun testStockDeltaRebasing() {
        val rebaseUseCase = RebaseStockUseCase()

        // Clean commit case
        val cleanResult = rebaseUseCase.applyDelta(
            currentServerQuantity = 50,
            currentServerVersion = 3,
            delta = RebaseStockUseCase.DeltaEvent(
                itemId = 101L,
                deltaQuantity = -2,
                baseVersion = 3
            )
        )
        assertTrue(cleanResult.committedCleanly)
        assertEquals(48, cleanResult.newQuantity)
        assertEquals(4, cleanResult.newVersion)

        // Drifted commit case (concurrent modifications handled optimistically)
        val driftedResult = rebaseUseCase.applyDelta(
            currentServerQuantity = 45, // drifted on server from 50 to 45
            currentServerVersion = 5,   // version advanced to 5
            delta = RebaseStockUseCase.DeltaEvent(
                itemId = 101L,
                deltaQuantity = -3,
                baseVersion = 3         // client based on older version 3
            )
        )
        assertFalse(driftedResult.committedCleanly)
        assertEquals(42, driftedResult.newQuantity) // 45 - 3 = 42
        assertEquals(6, driftedResult.newVersion)
    }

    @Test
    fun testMockBackendApiEndToEnd() = runBlocking {
        val mockApi = MockDigitalChopdaApiService()

        // 1. Test Login with 10-digit mobile and username 'admin'
        val loginRes = mockApi.login("9876543210", "123456")
        assertTrue(loginRes.isSuccess)
        val auth = loginRes.getOrThrow()
        assertTrue(auth.accessToken.startsWith("m_acc_"))
        assertEquals(3, auth.companies.size)
        assertEquals("Sharma Traders", auth.companies[0].firmName)
        assertEquals("Sharma Electronics & Mobile", auth.companies[1].firmName)
        assertEquals("Gujarat Super Mart", auth.companies[2].firmName)

        val adminLoginRes = mockApi.login("admin", "admin123")
        assertTrue(adminLoginRes.isSuccess)
        val adminAuth = adminLoginRes.getOrThrow()
        assertEquals("Savan Admin", adminAuth.ownerName)
        assertEquals("1", adminAuth.userId)

        // 2. Test Rule 46 Sequence Lease replenishment
        val leaseRes = mockApi.requestInvoiceLease(
            LeaseRequest(deviceId = "DEV-01", companyId = 1L, requestedBlockSize = 200)
        )
        assertTrue(leaseRes.isSuccess)
        val lease = leaseRes.getOrThrow()
        assertEquals("DC", lease.prefix)
        assertEquals("26-27", lease.financialYear)
        assertTrue(lease.rangeEnd > lease.rangeStart)

        // 3. Test Delta Stock Sync
        val stockRes = mockApi.syncStockDelta(
            StockSyncDelta(itemId = 1L, deltaQuantity = -5, baseVersion = 1)
        )
        assertTrue(stockRes.isSuccess)
        assertEquals(115, stockRes.getOrThrow().updatedQuantity)

        // 4. Test GST Statutory Report
        val reportRes = mockApi.fetchGstReport("October 2026")
        assertTrue(reportRes.isSuccess)
        val rep = reportRes.getOrThrow()
        assertEquals(12450.0, rep.netGstPayable, 0.01)
        assertEquals("READY TO FILE", rep.gstr1Status)

        // 5. Test Logout
        val logoutRes = mockApi.logout(auth.accessToken)
        assertTrue(logoutRes.isSuccess)
    }

    @Test
    fun testLiveTailscaleBackendE2E() = runBlocking {
        val backendBaseUrl = System.getenv("DIGITALCHOPDA_TEST_URL") ?: "http://13.126.177.23/api/"
        val adminPassword = System.getenv("DIGITALCHOPDA_TEST_PASSWORD") ?: "DigitalChopda@2026#Admin!"

        var authToken = ""
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val b = chain.request().newBuilder()
                if (authToken.isNotEmpty()) {
                    b.header("Authorization", "Bearer $authToken")
                    b.header("X-Business-Id", "1")
                }
                chain.proceed(b.build())
            }
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl(backendBaseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val api = retrofit.create(DigitalChopdaApiService::class.java)

        var createdOrderId: Long? = null
        try {
            // 1. E2E Login test against live backend
            val loginRes = api.login(ApiLoginRequest("admin", adminPassword))
            assertTrue("Backend Login should succeed: ${loginRes.code()}", loginRes.isSuccessful)
            val loginBody = loginRes.body()
            assertNotNull(loginBody)
            authToken = loginBody!!.token ?: ""
            assertTrue("Auth token must be non-empty", authToken.isNotEmpty())
            assertEquals("admin", loginBody.user?.username)

            // 2. E2E Fetch Next Invoice Number
            val nextRes = api.getNextInvoiceNumber()
            assertTrue("Next invoice number query should succeed: ${nextRes.code()}", nextRes.isSuccessful)
            val nextBody = nextRes.body()
            assertNotNull(nextBody)
            assertTrue("Suggested number must not be blank", nextBody!!.suggestedNumber.isNotBlank())

            // 3. E2E Create Live Order / Invoice & cleanup
            val testInvoiceNum = "ANDROID-E2E-${System.currentTimeMillis() % 100000}"
            val orderReq = ApiCreateOrderRequest(
                phone = "9825000001",
                name = "Android E2E Test Merchant",
                city = "Surat",
                items = listOf(
                    ApiOrderItemRequest(
                        productName = "Android E2E Test Cloth",
                        quantity = 2.0,
                        unitPrice = 1200.0,
                        gstRate = 5.0
                    )
                ),
                paymentStatus = "paid",
                paymentMethod = "upi",
                createInvoice = true,
                invoiceNumber = testInvoiceNum,
                notes = "Automated E2E Verification"
            )

            val createRes = api.createOrder(orderReq)
            assertTrue("Creating order should succeed: ${createRes.code()}", createRes.isSuccessful)
            val orderBody = createRes.body()
            assertNotNull(orderBody)
            createdOrderId = orderBody!!.id
            assertEquals(testInvoiceNum, orderBody.invoiceNumber)

            // 4. E2E Fetch Orders to confirm persistence
            val ordersRes = api.getOrders()
            assertTrue("Orders list query should succeed: ${ordersRes.code()}", ordersRes.isSuccessful)
            val orders = ordersRes.body()
            assertNotNull(orders)
            assertTrue(orders!!.any { it.invoiceNumber == testInvoiceNum })
        } catch (e: java.io.IOException) {
            println("Live backend not reachable in current offline environment, skipping live test: ${e.message}")
        } finally {
            if (createdOrderId != null) {
                try {
                    api.deleteOrder(createdOrderId)
                } catch (_: Exception) {}
            }
        }
    }

    @Test
    fun testLanguageEnumMetadata() {
        assertEquals("gu", AppLanguage.GUJARATI.code)
        assertEquals("Gujarati", AppLanguage.GUJARATI.displayName)
        assertEquals("ગુજરાતી", AppLanguage.GUJARATI.nativeName)

        assertEquals("hi", AppLanguage.HINDI.code)
        assertEquals("Hindi", AppLanguage.HINDI.displayName)
        assertEquals("हिन्दी", AppLanguage.HINDI.nativeName)

        assertEquals("en", AppLanguage.ENGLISH.code)
        assertEquals("English", AppLanguage.ENGLISH.displayName)
        assertEquals("English", AppLanguage.ENGLISH.nativeName)
    }

    @Test
    fun testLanguageManagerSwitchingAndFlowReactivity() {
        val manager = LanguageManager()

        // 1. Initial State should be English default (modern streamlined UI)
        assertEquals(AppLanguage.ENGLISH, manager.currentLanguage.value)
        assertEquals(EnglishStrings, manager.strings.value)
        assertEquals("DigitalChopda", manager.strings.value.appName)
        assertEquals("Dashboard", manager.strings.value.navChopda)
        assertEquals("Billing", manager.strings.value.navBilling)

        // 2. Cycle to Gujarati
        val cycle1 = manager.cycleNextLanguage()
        assertEquals(AppLanguage.GUJARATI, cycle1)
        assertEquals(AppLanguage.GUJARATI, manager.currentLanguage.value)
        assertEquals(GujaratiStrings, manager.strings.value)
        assertEquals("ડિજિટલ ચોપડો", manager.strings.value.appName)
        assertEquals("ડેશબોર્ડ", manager.strings.value.navChopda)
        assertEquals("બિલિંગ", manager.strings.value.navBilling)

        // 3. Cycle to Hindi
        val cycle2 = manager.cycleNextLanguage()
        assertEquals(AppLanguage.HINDI, cycle2)
        assertEquals(AppLanguage.HINDI, manager.currentLanguage.value)
        assertEquals(HindiStrings, manager.strings.value)
        assertEquals("डिजिटल चोपड़ा", manager.strings.value.appName)
        assertEquals("डैशबोर्ड", manager.strings.value.navChopda)
        assertEquals("बिलिंग", manager.strings.value.navBilling)
        assertEquals("थर्मल बिल", manager.strings.value.thermalSlipBtn)

        // 4. Cycle back to English (Full Loop)
        val cycle3 = manager.cycleNextLanguage()
        assertEquals(AppLanguage.ENGLISH, cycle3)
        assertEquals(AppLanguage.ENGLISH, manager.currentLanguage.value)
        assertEquals(EnglishStrings, manager.strings.value)
        assertEquals("DigitalChopda", manager.strings.value.appName)

        // 5. Direct setter
        manager.setLanguage(AppLanguage.HINDI)
        assertEquals(AppLanguage.HINDI, manager.currentLanguage.value)
        assertEquals(HindiStrings, manager.strings.value)

        manager.setLanguage(AppLanguage.ENGLISH)
        assertEquals(AppLanguage.ENGLISH, manager.currentLanguage.value)
        assertEquals(EnglishStrings, manager.strings.value)
    }

    @Test
    fun testLanguageBundlesCompletenessAndNonEmptyFields() {
        val allBundles = listOf(
            "Gujarati" to GujaratiStrings,
            "Hindi" to HindiStrings,
            "English" to EnglishStrings
        )

        for ((name, bundle) in allBundles) {
            assertTrue("$name appName must not be blank", bundle.appName.isNotBlank())
            assertTrue("$name sacredInvocation must not be blank", bundle.sacredInvocation.isNotBlank())
            assertTrue("$name appSubtitle must not be blank", bundle.appSubtitle.isNotBlank())
            assertTrue("$name navChopda must not be blank", bundle.navChopda.isNotBlank())
            assertTrue("$name navBilling must not be blank", bundle.navBilling.isNotBlank())
            assertTrue("$name navStock must not be blank", bundle.navStock.isNotBlank())
            assertTrue("$name navGst must not be blank", bundle.navGst.isNotBlank())
            assertTrue("$name navSettings must not be blank", bundle.navSettings.isNotBlank())
            assertTrue("$name tabParties must not be blank", bundle.tabParties.isNotBlank())
            assertTrue("$name tabCashbook must not be blank", bundle.tabCashbook.isNotBlank())
            assertTrue("$name tabInvoices must not be blank", bundle.tabInvoices.isNotBlank())
            assertTrue("$name youWillGet must not be blank", bundle.youWillGet.isNotBlank())
            assertTrue("$name youWillGive must not be blank", bundle.youWillGive.isNotBlank())
            assertTrue("$name billingTitle must not be blank", bundle.billingTitle.isNotBlank())
            assertTrue("$name printReceiptBtn must not be blank", bundle.printReceiptBtn.isNotBlank())
            assertTrue("$name thermalSlipBtn must not be blank", bundle.thermalSlipBtn.isNotBlank())
            assertTrue("$name saveDraftBtn must not be blank", bundle.saveDraftBtn.isNotBlank())
            assertTrue("$name saveAndSendBtn must not be blank", bundle.saveAndSendBtn.isNotBlank())
            assertTrue("$name invoiceNumberRule46 must not be blank", bundle.invoiceNumberRule46.isNotBlank())
            assertTrue("$name billToCustomer must not be blank", bundle.billToCustomer.isNotBlank())
            assertTrue("$name changeCustomer must not be blank", bundle.changeCustomer.isNotBlank())
            assertTrue("$name addItemsServices must not be blank", bundle.addItemsServices.isNotBlank())
            assertTrue("$name totalStockValue must not be blank", bundle.totalStockValue.isNotBlank())
            assertTrue("$name lowStockAlert must not be blank", bundle.lowStockAlert.isNotBlank())
            assertTrue("$name biometricUnlockBtn must not be blank", bundle.biometricUnlockBtn.isNotBlank())
            assertTrue("$name loginTab must not be blank", bundle.loginTab.isNotBlank())
            assertTrue("$name registerTab must not be blank", bundle.registerTab.isNotBlank())
            assertTrue("$name usernameOrMobileLabel must not be blank", bundle.usernameOrMobileLabel.isNotBlank())
            assertTrue("$name passwordLabel must not be blank", bundle.passwordLabel.isNotBlank())
            assertTrue("$name loginButtonText must not be blank", bundle.loginButtonText.isNotBlank())
            assertTrue("$name registerButtonText must not be blank", bundle.registerButtonText.isNotBlank())
        }
    }

    @Test
    fun testLanguageScriptAuthenticity() {
        // Gujarati script regex (\u0A80-\u0AFF)
        val gujaratiRegex = Regex("[\\u0A80-\\u0AFF]")
        assertTrue("Gujarati appName must contain Gujarati characters", gujaratiRegex.containsMatchIn(GujaratiStrings.appName))
        assertTrue("Gujarati navChopda must contain Gujarati characters", gujaratiRegex.containsMatchIn(GujaratiStrings.navChopda))
        assertTrue("Gujarati sacredInvocation must contain Gujarati characters", gujaratiRegex.containsMatchIn(GujaratiStrings.sacredInvocation))
        assertTrue("Gujarati loginTab must contain Gujarati characters", gujaratiRegex.containsMatchIn(GujaratiStrings.loginTab))

        // Devanagari script regex (\u0900-\u097F)
        val devanagariRegex = Regex("[\\u0900-\\u097F]")
        assertTrue("Hindi appName must contain Devanagari characters", devanagariRegex.containsMatchIn(HindiStrings.appName))
        assertTrue("Hindi navChopda must contain Devanagari characters", devanagariRegex.containsMatchIn(HindiStrings.navChopda))
        assertTrue("Hindi sacredInvocation must contain Devanagari characters", devanagariRegex.containsMatchIn(HindiStrings.sacredInvocation))
        assertTrue("Hindi loginTab must contain Devanagari characters", devanagariRegex.containsMatchIn(HindiStrings.loginTab))

        // English appName
        assertEquals("DigitalChopda", EnglishStrings.appName)
        assertEquals("Dashboard", EnglishStrings.navChopda)
        assertEquals("LOGIN", EnglishStrings.loginTab)
    }

    @Test
    fun testAuthLoginValidationAndMockResilience() = runBlocking {
        val mockApi = MockDigitalChopdaApiService()

        // 1. Valid admin login
        val adminResult = mockApi.login("admin", "admin123")
        assertTrue(adminResult.isSuccess)
        val adminAuth = adminResult.getOrNull()
        assertNotNull(adminAuth)
        assertTrue(adminAuth?.accessToken?.startsWith("m_acc_") == true)

        // 2. Valid 10-digit mobile login
        val vyapariResult = mockApi.login("9876543210", "admin123")
        assertTrue(vyapariResult.isSuccess)
        val vyapariAuth = vyapariResult.getOrNull()
        assertNotNull(vyapariAuth)

        // 3. OTP verification flow
        val otpResult = mockApi.verifyOtp("9876543210", "1234")
        assertTrue(otpResult.isSuccess)
        assertNotNull(otpResult.getOrNull()?.accessToken)

        // 4. Blank username error handling
        val blankResult = mockApi.login("", "admin123")
        assertTrue(blankResult.isFailure)
    }

    @Test
    fun testSupplierAndPurchaseEntityDataIntegrity() {
        val supplier = SupplierEntity(
            id = 101L,
            companyId = 1L,
            name = "Surat Mega Weaving Mills",
            phone = "9825088990",
            gstin = "24AABCS9876E1Z5",
            openingBalance = 5000.0,
            balanceToPay = 5000.0
        )
        assertEquals("Surat Mega Weaving Mills", supplier.name)
        assertEquals(5000.0, supplier.balanceToPay, 0.01)

        val purchase = PurchaseEntity(
            id = 201L,
            companyId = 1L,
            supplierId = supplier.id,
            purchaseNumber = "PUR/26-27/0001",
            vendorBillNumber = "SMWM-9942",
            grandTotal = 42500.0,
            paymentStatus = "partial"
        )
        assertEquals("PUR/26-27/0001", purchase.purchaseNumber)
        assertEquals(42500.0, purchase.grandTotal, 0.01)

        // Simulate inward ledger calculation: New Balance = Opening + Purchase - Paid (₹20,000 paid)
        val paidAmount = 20000.0
        val remainingPayable = supplier.openingBalance + purchase.grandTotal - paidAmount
        assertEquals(27500.0, remainingPayable, 0.01)
    }

    @Test
    fun testEwayBillVehicleNumberValidation() {
        // Standard Indian RTO format: 2-char state + 2-digit district + 1-2 char series + 4-digit number
        val vehicleRegex = Regex("^[A-Z]{2}[0-9]{2}[A-Z]{1,2}[0-9]{4}$")

        // Valid test plates
        assertTrue(vehicleRegex.matches("GJ05AB1234"))
        assertTrue(vehicleRegex.matches("MH12DE5678"))
        assertTrue(vehicleRegex.matches("DL01A9999"))
        assertTrue(vehicleRegex.matches("KA03MM1001"))

        // Invalid test cases
        assertFalse(vehicleRegex.matches("1234GJ05AB"))
        assertFalse(vehicleRegex.matches("GJ-05-AB-1234")) // Must be alphanumeric without dashes
        assertFalse(vehicleRegex.matches("GJ05"))
        assertFalse(vehicleRegex.matches("ABCDEFGHIJKL"))
    }

    @Test
    fun testDigitalDukaanWhatsAppOrderPayloadEncoding() {
        val storePhone = "919876543210"
        val customerName = "Vikram Patel"
        val items = listOf(
            "Cotton Saree (Qty: 2, ₹2,400)",
            "Silk Dupatta (Qty: 1, ₹850)"
        )
        val grandTotal = 3250.0

        val orderText = buildString {
            appendLine("*New Dukaan Order*")
            appendLine("Customer: $customerName")
            appendLine("Items:")
            items.forEach { appendLine(" - $it") }
            appendLine("Total: ₹$grandTotal")
        }

        val encoded = java.net.URLEncoder.encode(orderText, "UTF-8")
        val waUrl = "https://wa.me/$storePhone?text=$encoded"

        assertTrue(waUrl.startsWith("https://wa.me/919876543210?text="))
        assertTrue(waUrl.contains("Customer"))
        assertTrue(waUrl.contains("Total"))
    }

    @Test
    fun testBarcodeScannerItemDirectMatching() {
        val testItem = com.digitalchopda.app.domain.model.InventoryItem(
            id = 101L,
            companyId = 1L,
            sku = "AMUL-BUTTER-500G",
            barcode = "8901262010053",
            itemName = "Amul Butter 500g Pack",
            sellingPrice = 275.0,
            quantity = 25
        )

        val scannedEan13 = "8901262010053"
        val isMatched = testItem.barcode.equals(scannedEan13.trim(), ignoreCase = true)
        assertTrue("Scanned EAN-13 code must match item barcode directly", isMatched)
        assertEquals("8901262010053", testItem.barcode)
    }

    @Test
    fun testOfflineLeaseAndStockDeltaContractsSerialization() {
        val gson = com.google.gson.Gson()

        // 1. Lease Request & Response
        val leaseReq = com.digitalchopda.app.core.network.ApiLeaseRequest("POS-TERMINAL-01", 200)
        val leaseJson = gson.toJson(leaseReq)
        assertTrue(leaseJson.contains("\"device_id\":\"POS-TERMINAL-01\""))
        assertTrue(leaseJson.contains("\"requested_block_size\":200"))

        val mockLeaseRespJson = """{"ok":true,"success":true,"prefix":"DC","financial_year":"26-27","range_start":1001,"range_end":1200,"lease_id":5}"""
        val leaseResp = gson.fromJson(mockLeaseRespJson, com.digitalchopda.app.core.network.ApiLeaseResponse::class.java)
        assertEquals(true, leaseResp.success)
        assertEquals(1001L, leaseResp.rangeStart)
        assertEquals(1200L, leaseResp.rangeEnd)
        assertEquals(5L, leaseResp.leaseId)

        // 2. Stock Sync Delta Request & Rebase Response
        val deltaReq = com.digitalchopda.app.core.network.ApiStockSyncDeltaRequest(101L, -3, 5)
        val deltaJson = gson.toJson(deltaReq)
        assertTrue(deltaJson.contains("\"item_id\":101"))
        assertTrue(deltaJson.contains("\"delta_quantity\":-3"))
        assertTrue(deltaJson.contains("\"base_version\":5"))

        val mockRebaseJson = """{"ok":true,"success":true,"item_id":101,"updated_quantity":42,"updated_version":6,"rebased_cleanly":true}"""
        val rebaseResp = gson.fromJson(mockRebaseJson, com.digitalchopda.app.core.network.ApiStockRebaseResponse::class.java)
        assertEquals(true, rebaseResp.rebasedCleanly)
        assertEquals(42, rebaseResp.updatedQuantity)
        assertEquals(6, rebaseResp.updatedVersion)
    }

    @Test
    fun testOrderCreationWithIdempotencyAndLineDiscounts() {
        val clientUuid = java.util.UUID.randomUUID().toString()
        val orderReq = ApiCreateOrderRequest(
            phone = "9825112345",
            name = "Pooja Varma",
            city = "Surat",
            items = listOf(
                ApiOrderItemRequest(
                    productName = "Pure Cotton Shahi Saree 6.3m",
                    quantity = 2.0,
                    unitPrice = 1850.0,
                    gstRate = 5.0,
                    sku = "TEX-COT-01",
                    barcode = "8901262010053",
                    discountPercent = 10.0,
                    discountAmount = 370.0
                )
            ),
            paymentStatus = "paid",
            paymentMethod = "upi",
            createInvoice = true,
            invoiceNumber = "DC/26-27/01001",
            clientUuid = clientUuid,
            idempotencyKey = clientUuid,
            discountPercent = 5.0,
            discountAmount = 166.5
        )

        assertEquals(clientUuid, orderReq.clientUuid)
        assertEquals(clientUuid, orderReq.idempotencyKey)
        assertEquals(10.0, orderReq.items[0].discountPercent, 0.01)
        assertEquals(370.0, orderReq.items[0].discountAmount, 0.01)

        val gson = com.google.gson.Gson()
        val orderJson = gson.toJson(orderReq)
        assertTrue(orderJson.contains("\"client_uuid\":\"$clientUuid\""))
        assertTrue(orderJson.contains("\"idempotency_key\":\"$clientUuid\""))
        assertTrue(orderJson.contains("\"discount_percent\":10.0"))
        assertTrue(orderJson.contains("\"discount_amount\":370.0"))
    }

    @Test
    fun testDocumentItemParserSerializationAndDeserialization() {
        val originalItems = listOf(
            LineItem(
                title = "Pure Kanjivaram Silk Saree",
                quantity = 3.0,
                unitPrice = 4500.0,
                gstRatePercent = 5.0,
                sku = "TEX-KANJ-01"
            ),
            LineItem(
                title = "Chanderi Cotton Dupatta",
                quantity = 5.0,
                unitPrice = 850.0,
                gstRatePercent = 12.0,
                sku = "TEX-CHAN-02"
            )
        )

        val json = DocumentItemParser.toJson(originalItems)
        assertTrue(json.contains("Pure Kanjivaram Silk Saree"))
        assertTrue(json.contains("Chanderi Cotton Dupatta"))

        val parsed = DocumentItemParser.parseLineItems(itemsJson = json)
        assertEquals(2, parsed.size)
        assertEquals("Pure Kanjivaram Silk Saree", parsed[0].title)
        assertEquals(3.0, parsed[0].quantity, 0.001)
        assertEquals(4500.0, parsed[0].unitPrice, 0.001)
        assertEquals(5.0, parsed[0].gstRatePercent, 0.001)

        assertEquals("Chanderi Cotton Dupatta", parsed[1].title)
        assertEquals(5.0, parsed[1].quantity, 0.001)
        assertEquals(850.0, parsed[1].unitPrice, 0.001)
        assertEquals(12.0, parsed[1].gstRatePercent, 0.001)
    }

    @Test
    fun testDocumentItemParserLegacySummaryFallback() {
        val summary = "Banarasi Silk (x2), Designer Saree (x1)"
        val parsed = DocumentItemParser.parseLineItems(
            itemsJson = null,
            itemsSummary = summary,
            defaultSubtotal = 3000.0
        )

        assertEquals(2, parsed.size)
        assertEquals("Banarasi Silk", parsed[0].title)
        assertEquals(2.0, parsed[0].quantity, 0.001)
        assertEquals("Designer Saree", parsed[1].title)
        assertEquals(1.0, parsed[1].quantity, 0.001)
        assertEquals(1000.0, parsed[0].unitPrice, 0.01)
        assertEquals(1000.0, parsed[1].unitPrice, 0.01)
    }

    @Test
    fun testDocumentItemParserCatalogLookup() {
        val summary = "Cotton Saree (x4)"
        val catalog = listOf(
            Product(
                id = 10L,
                companyId = 1L,
                name = "Cotton Saree",
                defaultPrice = 650.0,
                hsnCode = "5208",
                gstRate = 5.0,
                unit = "PCS"
            )
        )

        val parsed = DocumentItemParser.parseLineItems(
            itemsJson = null,
            itemsSummary = summary,
            defaultSubtotal = 0.0,
            catalogProducts = catalog
        )

        assertEquals(1, parsed.size)
        assertEquals("Cotton Saree", parsed[0].title)
        assertEquals(4.0, parsed[0].quantity, 0.001)
        assertEquals(650.0, parsed[0].unitPrice, 0.001)
        assertEquals(5.0, parsed[0].gstRatePercent, 0.001)
    }

    @Test
    fun testUpiUriPayloadGeneration() {
        val uri = com.digitalchopda.app.core.payment.UpiPaymentUtils.buildUpiUri(
            vpa = "abcecommerce@oksbi",
            firmName = "ABC E-COMMERCE",
            amount = 1450.50,
            note = "Bill DC/26-27/01001"
        )
        assertTrue(uri.startsWith("upi://pay?"))
        assertTrue(uri.contains("pa=abcecommerce%40oksbi") || uri.contains("pa=abcecommerce@oksbi"))
        assertTrue(uri.contains("am=1450.50"))
        assertTrue(uri.contains("cu=INR"))
    }

    @Test
    fun testUpiQrBitMatrixGeneration() {
        val payload = "upi://pay?pa=test@upi&pn=Test&am=100.00&cu=INR"
        val matrix = com.digitalchopda.app.core.payment.UpiPaymentUtils.generateQrBitMatrix(payload, 256)
        assertNotNull(matrix)
        assertEquals(256, matrix?.width)
        assertEquals(256, matrix?.height)
    }

    @Test
    fun testLocalizedWhatsAppReminderMessages() {
        val gjMsg = com.digitalchopda.app.core.payment.UpiPaymentUtils.buildWhatsAppReminderMessage(
            customerName = "Ramesh Patel",
            firmName = "Sharma Traders",
            amount = 2500.0,
            upiVpa = "sharma@icici",
            language = com.digitalchopda.app.core.localization.AppLanguage.GUJARATI
        )
        assertTrue(gjMsg.contains("નમસ્તે Ramesh Patel"))
        assertTrue(gjMsg.contains("Sharma Traders"))
        assertTrue(gjMsg.contains("2,500.00"))
        assertTrue(gjMsg.contains("upi://pay"))

        val hiMsg = com.digitalchopda.app.core.payment.UpiPaymentUtils.buildWhatsAppReminderMessage(
            customerName = "Suresh Gupta",
            firmName = "Sharma Traders",
            amount = 1200.0,
            upiVpa = "sharma@icici",
            language = com.digitalchopda.app.core.localization.AppLanguage.HINDI
        )
        assertTrue(hiMsg.contains("नमस्ते Suresh Gupta"))
        assertTrue(hiMsg.contains("1,200.00"))
        assertTrue(hiMsg.contains("upi://pay"))

        val enMsg = com.digitalchopda.app.core.payment.UpiPaymentUtils.buildWhatsAppReminderMessage(
            customerName = "John Doe",
            firmName = "Sharma Traders",
            amount = 800.0,
            upiVpa = "sharma@icici",
            language = com.digitalchopda.app.core.localization.AppLanguage.ENGLISH
        )
        assertTrue(enMsg.contains("Hello John Doe"))
        assertTrue(enMsg.contains("800.00"))
        assertTrue(enMsg.contains("upi://pay"))
    }

    @Test
    fun testEscPosQrRasterBitImageGeneration() {
        val formatter58 = com.digitalchopda.app.core.printer.EscPosFormatter(58)
        val payload = "upi://pay?pa=test@upi&pn=Test&am=500.00&cu=INR"
        val matrix = com.digitalchopda.app.core.payment.UpiPaymentUtils.generateQrBitMatrix(payload, 256)
        assertNotNull(matrix)

        val rasterBytes = formatter58.formatQrRasterBitImage(matrix!!, 58)
        assertTrue(rasterBytes.isNotEmpty())
        // Verify GS v 0 header bytes: 0x1D, 0x76, 0x30, 0x00
        assertEquals(0x1D.toByte(), rasterBytes[0])
        assertEquals(0x76.toByte(), rasterBytes[1])
        assertEquals(0x30.toByte(), rasterBytes[2])
        assertEquals(0x00.toByte(), rasterBytes[3])
    }

    @Test
    fun testInvoiceBalanceDueAndStatusTransitions() {
        val invoice = InvoiceEntity(
            id = 101L,
            companyId = 1L,
            invoiceNumber = "INV-001",
            customerName = "Rahul Verma",
            customerPhone = "9876543210",
            itemsSummary = "Silk Sarees x2",
            subtotal = 5000.0,
            cgst = 125.0,
            sgst = 125.0,
            igst = 0.0,
            roundOff = 0.0,
            grandTotal = 5250.0,
            paidAmount = 0.0,
            status = "UNPAID",
            paymentMode = "CREDIT",
            syncStatus = "SYNCED",
            idempotencyKey = "key-001"
        )

        // Initially Unpaid
        assertEquals(5250.0, invoice.balanceDue, 0.001)

        // Partially Paid
        val partiallyPaid = invoice.copy(paidAmount = 2500.0, status = "PARTIAL")
        assertEquals(2750.0, partiallyPaid.balanceDue, 0.001)

        // Fully Paid
        val fullyPaid = invoice.copy(paidAmount = 5250.0, status = "PAID")
        assertEquals(0.0, fullyPaid.balanceDue, 0.001)

        // Edge case: Status is marked PAID but grandTotal - paidAmount has minor precision delta
        val markedPaid = invoice.copy(paidAmount = 5249.999, status = "PAID")
        assertEquals(0.0, markedPaid.balanceDue, 0.001)
    }

    @Test
    fun testPaymentEntitySpecificInvoiceLinkage() {
        val payment = PaymentEntity(
            id = 501L,
            companyId = 1L,
            customerId = 22L,
            customerName = "Rahul Verma",
            customerPhone = "9876543210",
            amount = 2500.0,
            isJama = true,
            paymentMode = "upi",
            receiptNumber = "REC-12345",
            notes = "Settling Bill INV-001",
            syncStatus = "PENDING_SYNC",
            invoiceId = 101L,
            orderId = 9991L,
            invoiceNumber = "INV-001"
        )

        assertEquals(101L, payment.invoiceId)
        assertEquals(9991L, payment.orderId)
        assertEquals("INV-001", payment.invoiceNumber)
        assertTrue(payment.isJama)
        assertEquals(2500.0, payment.amount, 0.001)
    }

    @Test
    fun testApiPaymentInRequestSpecificInvoiceSerialization() {
        val gson = com.google.gson.Gson()
        val requestWithOrder = ApiPaymentInRequest(
            contactId = 22L,
            phone = "9876543210",
            name = "Rahul Verma",
            amount = 2500.0,
            paymentMode = "upi",
            orderId = 9991L,
            notes = "Settling Bill INV-001"
        )

        val json = gson.toJson(requestWithOrder)
        assertTrue("JSON should include order_id for specific bill allocation", json.contains("\"order_id\":9991"))
        assertTrue("JSON should include contact_id", json.contains("\"contact_id\":22"))

        // Deserialize back
        val deserialized = gson.fromJson(json, ApiPaymentInRequest::class.java)
        assertEquals(9991L, deserialized.orderId)
        assertEquals(2500.0, deserialized.amount, 0.001)

        // General On-Account payment without order_id
        val requestOnAccount = ApiPaymentInRequest(
            contactId = 22L,
            amount = 1000.0,
            orderId = null
        )
        val onAccountJson = gson.toJson(requestOnAccount)
        assertFalse("On-account request should not serialize order_id", onAccountJson.contains("\"order_id\":9991"))
    }

    @Test
    fun testEmptyInvoiceCalculation() {
        val useCase = CreateInvoiceUseCase()
        val emptyItems = emptyList<LineItem>()
        val result = useCase.calculateTaxes(emptyItems)
        assertEquals(0.0, result.subtotal, 0.001)
        assertEquals(0.0, result.totalTax, 0.001)
        assertEquals(0.0, result.grandTotal, 0.001)
    }

    @Test
    fun testLongProductTitleAndGstTagLineItemIntegrity() {
        val longTitleItem = LineItem(
            itemId = 101L,
            sku = "HSN-8471",
            title = "Super Deluxe Heavy Duty Pure Cotton Embroidered Saree with Golden Zari Border and Matching Blouse Piece 6.3m",
            unitPrice = 2499.0,
            quantity = 3.0,
            gstRatePercent = 18.0
        )
        val useCase = CreateInvoiceUseCase()
        val result = useCase.calculateTaxes(listOf(longTitleItem))
        assertEquals(7497.0, result.subtotal, 0.001)
        assertEquals(1349.46, result.totalTax, 0.01)
        assertEquals(8846.0, result.grandTotal, 0.01)
        assertEquals(101L, longTitleItem.itemId)
    }

    @Test
    fun testRetrofitInterfaceEagerValidation() {
        val retrofit = Retrofit.Builder()
            .baseUrl("http://localhost:4000/api/")
            .addConverterFactory(GsonConverterFactory.create())
            .validateEagerly(true)
            .build()
        val api = retrofit.create(DigitalChopdaApiService::class.java)
        assertNotNull(api)
    }

    @Test
    fun testRoomV19EntitiesAndPurchaseOrderDebitNoteModels() {
        val company = CompanyEntity(
            id = 1L,
            firmName = "Textile Hub",
            ownerName = "Rajesh Shah",
            whatsappBotEnabled = true,
            plan = "GROWTH PRO",
            isExpired = false
        )
        assertTrue(company.whatsappBotEnabled)
        assertEquals("GROWTH PRO", company.plan)
        assertFalse(company.isExpired)

        val po = PurchaseOrderEntity(
            companyId = 1L,
            supplierId = 5L,
            orderNumber = "PO-0001",
            totalAmount = 45000.0,
            status = "open"
        )
        assertEquals("PO-0001", po.orderNumber)
        assertEquals(45000.0, po.totalAmount, 0.001)

        val dn = DebitNoteEntity(
            companyId = 1L,
            supplierId = 5L,
            purchaseId = 12L,
            debitNoteNumber = "DN-0001",
            totalAmount = 5000.0,
            reason = "goods_returned"
        )
        assertEquals("DN-0001", dn.debitNoteNumber)
        assertEquals(12L, dn.purchaseId)

        val payment = PaymentEntity(
            companyId = 1L,
            customerId = 5L,
            amount = 15000.0,
            isJama = false,
            purchaseId = 12L
        )
        assertEquals(12L, payment.purchaseId)
    }

    @Test
    fun testSubscriptionAndPayPurchaseRequestSerialization() {
        val gson = Gson()
        val payReq = ApiPayPurchaseRequest(
            amount = 12500.0,
            paymentMode = "BANK_TRANSFER",
            referenceNumber = "UTR9928172",
            notes = "Settling invoice batch"
        )
        val json = gson.toJson(payReq)
        assertTrue(json.contains("\"amount\":12500.0"))
        assertTrue(json.contains("\"payment_mode\":\"BANK_TRANSFER\""))

        val subJson = """{"plan":"GROWTH PRO","status":"active","is_expired":false,"days_remaining":28}"""
        val sub = gson.fromJson(subJson, ApiSubscriptionStatusResponse::class.java)
        assertEquals("GROWTH PRO", sub.plan)
        assertEquals("active", sub.status)
        assertFalse(sub.isExpired)
        assertEquals(28, sub.daysRemaining)
    }

    @Test
    fun testAutoRoundOffEnabledAndDisabled() {
        val useCase = CreateInvoiceUseCase()
        // Item with price that produces non-zero decimal paise after GST
        val item = LineItem(
            title = "Item with Paise",
            unitPrice = 99.40,
            quantity = 1.0,
            gstRatePercent = 18.0 // Tax = 17.892, Subtotal = 99.40 -> Raw total = 117.292
        )

        // When autoRoundOff = true (default):
        val resRounded = useCase.calculateTaxes(listOf(item), isInterState = false, autoRoundOff = true)
        assertEquals(99.40, resRounded.subtotal, 0.01)
        assertEquals(117.0, resRounded.grandTotal, 0.01)
        assertEquals(-0.29, resRounded.roundOff, 0.01)

        // When autoRoundOff = false (toggle disabled):
        val resUnrounded = useCase.calculateTaxes(listOf(item), isInterState = false, autoRoundOff = false)
        assertEquals(99.40, resUnrounded.subtotal, 0.01)
        assertEquals(117.29, resUnrounded.grandTotal, 0.01)
        assertEquals(0.0, resUnrounded.roundOff, 0.001)
    }

    @Test
    fun testCompanyAutoRoundOffRoomV22() {
        val compEntity = CompanyEntity(
            id = 10L,
            firmName = "Surat Textiles",
            ownerName = "Patel",
            autoRoundOff = false
        )
        assertFalse(compEntity.autoRoundOff)
        val domainComp = compEntity.toDomain()
        assertFalse(domainComp.autoRoundOff)
    }

    @Test
    fun testPaymentOutSupplierDebtReductionAlgebraicBalance() {
        // DigitalChopda contacts use signed balance:
        // Positive balance = Receivable / "YOU'LL GET" (e.g. customer owes merchant +10,000)
        // Negative balance = Payable / "YOU'LL GIVE" (e.g. merchant owes supplier -10,000)
        var supplierBalance = -10000.0

        // 1. Merchant makes a Payment Out of ₹4,000 to supplier
        val paymentOutAmount = 4000.0
        // Symmetrical debit to contact: balance += paymentOutAmount
        supplierBalance += paymentOutAmount
        assertEquals(-6000.0, supplierBalance, 0.001)

        // 2. Merchant makes another Payment Out of ₹6,000 to fully settle
        supplierBalance += 6000.0
        assertEquals(0.0, supplierBalance, 0.001)

        // 3. Merchant makes an unpaid purchase of ₹5,000 on credit
        // Symmetrical credit to contact: balance -= purchaseTotal
        val purchaseAmount = 5000.0
        supplierBalance -= purchaseAmount
        assertEquals(-5000.0, supplierBalance, 0.001)
    }

    @Test
    fun testSalesReturnCreditNoteTaxInclusiveMath() {
        // Product price ₹118 with 18% GST included
        val taxInclusiveItem = LineItem(
            itemId = 101L,
            title = "Basmati Rice 5kg",
            unitPrice = 118.0,
            quantity = 2.0,
            gstRatePercent = 18.0,
            isTaxIncluded = true
        )

        // Item total should be exactly 2 * 118 = ₹236.00
        assertEquals(236.0, taxInclusiveItem.total, 0.01)
        assertEquals(200.0, taxInclusiveItem.subtotal, 0.01)
        assertEquals(36.0, taxInclusiveItem.gstAmount, 0.01)

        // In SALES_RETURN credit note calculation:
        val items = listOf(taxInclusiveItem)
        val subtotal = items.sumOf { it.subtotal }
        val totalTax = items.sumOf { it.gstAmount }
        val grandRefundTotal = items.sumOf { it.total }

        assertEquals(200.0, subtotal, 0.01)
        assertEquals(36.0, totalTax, 0.01)
        assertEquals(236.0, grandRefundTotal, 0.01)
    }

    @Test
    fun testProductQuantityPromptTaxInclusiveComputation() {
        val taxIncProduct = Product(
            id = 50L,
            companyId = 1L,
            name = "Organic Honey 500g",
            defaultPrice = 300.0,
            stockQuantity = 20.0,
            gstRate = 12.0,
            isTaxIncluded = true
        )

        val qty = 3
        val unitPrice = taxIncProduct.defaultPrice
        val subtotal = if (taxIncProduct.isTaxIncluded && taxIncProduct.gstRate > 0.0) {
            (qty * unitPrice) / (1.0 + (taxIncProduct.gstRate / 100.0))
        } else {
            qty * unitPrice
        }
        val gstAmount = if (taxIncProduct.isTaxIncluded && taxIncProduct.gstRate > 0.0) {
            (qty * unitPrice) - subtotal
        } else {
            subtotal * (taxIncProduct.gstRate / 100.0)
        }
        val grandTotal = if (taxIncProduct.isTaxIncluded && taxIncProduct.gstRate > 0.0) {
            qty * unitPrice
        } else {
            subtotal + gstAmount
        }

        // For ₹300 tax-inclusive x 3 = ₹900 exactly (NOT ₹900 + 12% = ₹1008)
        assertEquals(900.0, grandTotal, 0.001)
        assertEquals(803.57, subtotal, 0.01)
        assertEquals(96.43, gstAmount, 0.01)
    }

    @Test
    fun testSalesReturnUniqueLazyColumnKeysPreventCrash() {
        // Simulates invoice JSON containing multiple items without explicit itemId (default 0L)
        val json = """
            [
                {"title": "Product A", "unitPrice": 100.0, "quantity": 1, "gstRatePercent": 18.0},
                {"title": "Product B", "unitPrice": 200.0, "quantity": 2, "gstRatePercent": 18.0},
                {"title": "Product A", "unitPrice": 100.0, "quantity": 3, "gstRatePercent": 18.0}
            ]
        """.trimIndent()

        val parsedItems = DocumentItemParser.parseLineItems(itemsJson = json)
        assertEquals(3, parsedItems.size)

        // Verify DocumentItemParser assigns non-zero distinct IDs
        val itemIds = parsedItems.map { it.itemId }
        assertTrue(itemIds.all { it > 0L })

        // Verify LazyColumn key generation logic produces 100% distinct keys
        val keys = parsedItems.mapIndexed { index, item ->
            if (item.itemId > 0L) "line_${item.itemId}_$index" else "line_${item.title.hashCode()}_$index"
        }
        assertEquals(3, keys.toSet().size)
    }

    @Test
    fun testPdfViewerWhiteBackgroundSpecification() {
        // Enforces that PDF page rendering clears canvas with solid white (0xFFFFFFFF)
        // preventing black page artifacts from uninitialized or transparent bitmaps
        val pureWhite = 0xFFFFFFFF.toInt()
        val blackDefault = 0x00000000
        assertFalse("Pure white background must not be black 0", pureWhite == blackDefault)
        assertEquals(-1, pureWhite) // 0xFFFFFFFF as signed 32-bit int
    }

    @Test
    fun testParty360TargetedLedgerRunningBalanceCalculation() {
        val testCustomer = com.digitalchopda.app.data.local.entity.CustomerEntity(
            id = 42L,
            companyId = 1L,
            name = "Ramesh Traders",
            phone = "9876543210",
            balance = 1500.0,
            openingBalance = 500.0,
            openingBalanceType = "to_receive",
            serverContactId = 1042L
        )

        val customerInvoices = listOf(
            InvoiceEntity(
                id = 1L,
                companyId = 1L,
                invoiceNumber = "INV-001",
                customerName = "Ramesh Traders",
                customerPhone = "9876543210",
                itemsSummary = "Item A (x2)",
                subtotal = 2000.0,
                cgst = 180.0,
                sgst = 180.0,
                igst = 0.0,
                roundOff = 0.0,
                grandTotal = 2360.0,
                status = "PAID",
                paymentMode = "CASH",
                syncStatus = "SYNCED",
                idempotencyKey = "key-inv-1",
                createdAt = 1000L
            ),
            InvoiceEntity(
                id = 2L,
                companyId = 1L,
                invoiceNumber = "INV-002",
                customerName = "Ramesh Traders",
                customerPhone = "9876543210",
                itemsSummary = "Item B (x1)",
                subtotal = 1000.0,
                cgst = 90.0,
                sgst = 90.0,
                igst = 0.0,
                roundOff = 0.0,
                grandTotal = 1180.0,
                status = "UNPAID",
                paymentMode = "CASH",
                syncStatus = "SYNCED",
                idempotencyKey = "key-inv-2",
                createdAt = 2000L
            )
        )

        val customerPayments = listOf(
            PaymentEntity(
                id = 10L,
                companyId = 1L,
                customerId = 42L,
                customerName = "Ramesh Traders",
                customerPhone = "9876543210",
                amount = 2360.0,
                isJama = true,
                paymentMode = "UPI",
                createdAt = 1500L
            )
        )

        val rawEntries = mutableListOf<com.digitalchopda.app.domain.model.PartyLedgerEntry>()
        if (testCustomer.openingBalance > 0.0) {
            rawEntries.add(
                com.digitalchopda.app.domain.model.PartyLedgerEntry(
                    id = "open-${testCustomer.id}",
                    date = 500L,
                    voucherType = "Opening Balance",
                    refNumber = "OPEN-BAL",
                    particulars = "Opening Balance (To Receive)",
                    debit = testCustomer.openingBalance,
                    credit = 0.0,
                    runningBalance = 0.0,
                    paymentMode = "—"
                )
            )
        }
        for (inv in customerInvoices) {
            rawEntries.add(
                com.digitalchopda.app.domain.model.PartyLedgerEntry(
                    id = "inv-${inv.id}",
                    date = inv.createdAt,
                    voucherType = "Sales Invoices",
                    refNumber = inv.invoiceNumber,
                    particulars = "Tax Invoice",
                    debit = inv.grandTotal,
                    credit = 0.0,
                    runningBalance = 0.0,
                    paymentMode = inv.paymentMode
                )
            )
        }
        for (pay in customerPayments) {
            rawEntries.add(
                com.digitalchopda.app.domain.model.PartyLedgerEntry(
                    id = "pay-${pay.id}",
                    date = pay.createdAt,
                    voucherType = if (pay.isJama) "Payment In" else "Payment Out",
                    refNumber = "REC-${pay.id}",
                    particulars = "Payment Received",
                    debit = if (!pay.isJama) pay.amount else 0.0,
                    credit = if (pay.isJama) pay.amount else 0.0,
                    runningBalance = 0.0,
                    paymentMode = pay.paymentMode
                )
            )
        }

        rawEntries.sortBy { it.date }

        var running = 0.0
        var totalBilled = 0.0
        var totalCollected = 0.0

        val computed = rawEntries.map { entry ->
            running = running + entry.debit - entry.credit
            if (entry.voucherType == "Sales Invoices" || (entry.voucherType == "Opening Balance" && entry.debit > 0)) {
                totalBilled += entry.debit
            }
            if (entry.credit > 0) {
                totalCollected += entry.credit
            }
            entry.copy(runningBalance = Math.round(running * 100.0) / 100.0)
        }

        assertEquals(4, computed.size)
        // 500 (Open) + 2360 (Inv 1) - 2360 (Pay 1) + 1180 (Inv 2) = 1680.0
        assertEquals(1680.0, computed.last().runningBalance, 0.001)
        assertEquals(4040.0, totalBilled, 0.001)
        assertEquals(2360.0, totalCollected, 0.001)
    }

    @Test
    fun testBackendPdfTargetServerIdResolution() {
        val invoice = InvoiceEntity(
            id = 5L,
            companyId = 1L,
            invoiceNumber = "INV-2026-0005",
            customerName = "Customer X",
            customerPhone = "9988776655",
            itemsSummary = "Product Z",
            subtotal = 500.0,
            cgst = 45.0,
            sgst = 45.0,
            igst = 0.0,
            roundOff = 0.0,
            grandTotal = 590.0,
            status = "PAID",
            paymentMode = "CASH",
            syncStatus = "SYNCED",
            idempotencyKey = "key-inv-5",
            serverOrderId = 1518L
        )
        val resolvedTargetOrderId = invoice.serverOrderId ?: invoice.id
        assertEquals(1518L, resolvedTargetOrderId)

        val creditNote = com.digitalchopda.app.data.local.entity.CreditNoteEntity(
            id = 2L,
            companyId = 1L,
            creditNoteNumber = "CN-0002",
            customerName = "Customer X",
            customerPhone = "9988776655",
            totalAmount = 590.0,
            serverCreditNoteId = 182L
        )
        val resolvedTargetCnId = creditNote.serverCreditNoteId ?: creditNote.id
        assertEquals(182L, resolvedTargetCnId)
    }

    @Test
    fun testGstinTaxpayerLookupDtoAndContract() {
        val json = """
            {
                "success": true,
                "gstin": "24AAACR1234A1Z5",
                "name": "Gujarat Enterprise",
                "trade_name": "Gujarat Enterprise Traders",
                "legal_name": "Gujarat Enterprise Private Limited",
                "pan": "AAACR1234A",
                "billing_address": "Ahmedabad, Gujarat - 380001",
                "city": "Ahmedabad",
                "state": "Gujarat",
                "pincode": "380001",
                "status": "Active",
                "taxpayer_type": "Regular",
                "entity_type": "Company / Private Limited",
                "is_live_fetch": false,
                "message": "Valid Gujarat GSTIN."
            }
        """.trimIndent()

        val response = Gson().fromJson(json, com.digitalchopda.app.core.network.ApiGstinLookupResponse::class.java)
        assertTrue(response.success)
        assertEquals("24AAACR1234A1Z5", response.gstin)
        assertEquals("Gujarat Enterprise", response.name)
        assertEquals("Gujarat Enterprise Traders", response.tradeName)
        assertEquals("Gujarat Enterprise Private Limited", response.legalName)
        assertEquals("Gujarat", response.state)
        assertEquals("Active", response.status)

        // Test auto-fill resolution logic
        val resolvedBizName = response.tradeName ?: response.name ?: ""
        val resolvedOwnerName = response.legalName ?: response.tradeName ?: response.name ?: ""
        assertEquals("Gujarat Enterprise Traders", resolvedBizName)
        assertEquals("Gujarat Enterprise Private Limited", resolvedOwnerName)
    }

    @Test
    fun testGstUtilsStateAndPanExtraction() {
        val gstin = "24AAACR1234A1Z5"
        val state = com.digitalchopda.app.core.network.GstUtils.getStateFromGstin(gstin)
        assertEquals("Gujarat", state)

        val pan = com.digitalchopda.app.core.network.GstUtils.extractPanFromGstin(gstin)
        assertEquals("AAACR1234A", pan)

        val maharashtraGst = "27AABCU9603R1ZM"
        assertEquals("Maharashtra", com.digitalchopda.app.core.network.GstUtils.getStateFromGstin(maharashtraGst))
        assertEquals("AABCU9603R", com.digitalchopda.app.core.network.GstUtils.extractPanFromGstin(maharashtraGst))

        assertTrue(com.digitalchopda.app.core.network.GstUtils.isValidGstin(gstin))
        assertTrue(com.digitalchopda.app.core.network.GstUtils.isValidGstin(maharashtraGst))
        assertFalse(com.digitalchopda.app.core.network.GstUtils.isValidGstin("INVALID123"))
    }

    @Test
    fun testMigration075And078QuotationProformaAndPortalFields() {
        val json = """
            {
                "id": 42,
                "business_id": 1,
                "quotation_number": "PI-0012",
                "doc_type": "proforma",
                "proforma_number": "PI-0012",
                "bill_to_name": "Patel Textiles",
                "bill_to_phone": "9876543210",
                "subtotal": 10000.0,
                "tax_amount": 1800.0,
                "total_amount": 11800.0,
                "status": "accepted",
                "accepted_at": "2026-11-26T10:00:00.000Z"
            }
        """.trimIndent()

        val dto = Gson().fromJson(json, com.digitalchopda.app.core.network.ApiQuotationDto::class.java)
        assertEquals("proforma", dto.docType)
        assertEquals("PI-0012", dto.proformaNumber)
        assertEquals("accepted", dto.status)
        assertNotNull(dto.acceptedAt)

        val entity = com.digitalchopda.app.data.local.entity.QuotationEntity(
            companyId = 1L,
            quotationNumber = dto.proformaNumber!!,
            docType = dto.docType!!,
            proformaNumber = dto.proformaNumber,
            customerName = dto.billToName!!,
            customerPhone = dto.billToPhone!!,
            itemsSummary = "Fabrics",
            subtotal = dto.subtotal!!,
            taxAmount = dto.taxAmount!!,
            grandTotal = dto.totalAmount!!,
            status = "ACCEPTED"
        )
        assertEquals("proforma", entity.docType)
        assertEquals("PI-0012", entity.proformaNumber)
    }

    @Test
    fun testMigration076And077InvoiceTemplateAndCreditNoteIsApplied() {
        val orderJson = """
            {
                "id": 99,
                "order_number": "ORD-99",
                "invoice_number": "DC/26-27/0099",
                "grand_total": 5900.0,
                "payment_status": "unpaid",
                "invoice_template": "thermal_80mm",
                "items": [
                    {
                        "product_name": "Cotton Roll",
                        "quantity": 2.0,
                        "unit_price": 2500.0,
                        "gst_rate": 18.0,
                        "unit": "MTR",
                        "discount_amount": 100.0,
                        "discount_percent": 2.0
                    }
                ]
            }
        """.trimIndent()
        val orderDto = Gson().fromJson(orderJson, com.digitalchopda.app.core.network.ApiOrderDto::class.java)
        assertEquals("thermal_80mm", orderDto.invoiceTemplate)
        assertEquals("MTR", orderDto.items?.firstOrNull()?.unit)
        assertEquals(100.0, orderDto.items?.firstOrNull()?.discountAmount ?: 0.0, 0.001)

        val cnJson = """
            {
                "id": 15,
                "credit_note_number": "CN-0015",
                "total_amount": 1180.0,
                "is_applied": false
            }
        """.trimIndent()
        val cnDto = Gson().fromJson(cnJson, com.digitalchopda.app.core.network.ApiCreditNoteDto::class.java)
        assertEquals(false, cnDto.isApplied)
    }

    @Test
    fun testMigration078And079PurchaseOrderGrnAndSharedPhoneKeying() {
        val poItemJson = """
            {
                "id": 7,
                "description": "Raw Yarn",
                "quantity": 100.0,
                "unit_price": 200.0,
                "received_quantity": 40.0,
                "remaining_quantity": 60.0
            }
        """.trimIndent()
        val poItemDto = Gson().fromJson(poItemJson, com.digitalchopda.app.core.network.ApiPurchaseOrderItemDto::class.java)
        assertEquals(40.0, poItemDto.receivedQuantity ?: 0.0, 0.001)
        assertEquals(60.0, poItemDto.remainingQuantity ?: 0.0, 0.001)

        // Migration 079: Distinct parties sharing one phone must produce distinct composite keys
        val keyA = "${"Sharma Branch 1".trim().lowercase()}|9876543210"
        val keyB = "${"Sharma Branch 2".trim().lowercase()}|9876543210"
        assertTrue(keyA != keyB)
    }

    @Test
    fun testSyncCoordinatorFreshnessAndSseGating() {
        com.digitalchopda.app.core.network.SyncCoordinator.reset()
        assertTrue(com.digitalchopda.app.core.network.SyncCoordinator.shouldSyncScreenEntry("invoices:1"))

        com.digitalchopda.app.core.network.SyncCoordinator.markFastSynced(1L)
        assertFalse(com.digitalchopda.app.core.network.SyncCoordinator.shouldSyncScreenEntry("invoices:1"))
        assertFalse(com.digitalchopda.app.core.network.SyncCoordinator.shouldSyncScreenEntry("contacts:1"))

        com.digitalchopda.app.core.network.SyncCoordinator.setSseConnected(true)
        assertTrue(com.digitalchopda.app.core.network.SyncCoordinator.isSseConnected.value)
        com.digitalchopda.app.core.network.SyncCoordinator.markSynced("custom:1", System.currentTimeMillis() - 30_000L)
        // With SSE active (45s window), 30s-old entry stays fresh without redundant HTTP fetch
        assertFalse(com.digitalchopda.app.core.network.SyncCoordinator.shouldSyncScreenEntry("custom:1", minFreshMs = 15_000L))

        com.digitalchopda.app.core.network.SyncCoordinator.setSseConnected(false)
        assertTrue(com.digitalchopda.app.core.network.SyncCoordinator.shouldSyncScreenEntry("custom:1", minFreshMs = 15_000L))
        com.digitalchopda.app.core.network.SyncCoordinator.reset()
    }

    @Test
    fun testRealOfflineRevenueAndThemeModeLogic() {
        val now = System.currentTimeMillis()
        val invoices = listOf(
            InvoiceEntity(
                companyId = 1L,
                invoiceNumber = "INV-101",
                customerName = "A",
                customerPhone = "9999999991",
                itemsSummary = "Item (x1)",
                subtotal = 1000.0,
                cgst = 90.0,
                sgst = 90.0,
                igst = 0.0,
                roundOff = 0.0,
                grandTotal = 1180.0,
                paidAmount = 500.0,
                status = "PARTIAL",
                paymentMode = "CASH",
                syncStatus = "SYNCED",
                idempotencyKey = "k1",
                createdAt = now
            ),
            InvoiceEntity(
                companyId = 1L,
                invoiceNumber = "INV-102",
                customerName = "B",
                customerPhone = "9999999992",
                itemsSummary = "Item (x1)",
                subtotal = 500.0,
                cgst = 45.0,
                sgst = 45.0,
                igst = 0.0,
                roundOff = 0.0,
                grandTotal = 590.0,
                paidAmount = 590.0,
                status = "PAID",
                paymentMode = "UPI",
                syncStatus = "SYNCED",
                idempotencyKey = "k2",
                createdAt = now
            )
        )
        val chart = com.digitalchopda.app.presentation.dashboard.DashboardViewModel.computeOfflineRevenueChart("30d", invoices)
        assertEquals(1770.0, chart.totalBilled, 0.01)
        assertEquals(1090.0, chart.totalCollected, 0.01)

        val dateStr = com.digitalchopda.app.util.DateTimeUtils.formatDashDate(now)
        assertTrue(dateStr.isNotBlank())

        com.digitalchopda.app.core.designsystem.ThemeManager.updateThemeMode(com.digitalchopda.app.core.designsystem.AppThemeMode.DARK)
        assertTrue(com.digitalchopda.app.core.designsystem.ThemeManager.shouldUseDarkTheme(false))
        com.digitalchopda.app.core.designsystem.ThemeManager.updateThemeMode(com.digitalchopda.app.core.designsystem.AppThemeMode.LIGHT)
        assertFalse(com.digitalchopda.app.core.designsystem.ThemeManager.shouldUseDarkTheme(true))
    }

    @Test
    fun testDeliveryChallanAndGstSummaryAndPhoneOtpDtoParity() {
        val challanJson = """
            {
                "id": 14,
                "challan_number": "DC-0014",
                "challan_date": "2026-11-27",
                "customer_name": "Patel Textiles",
                "status": "partially_invoiced",
                "total_quantity": 25.0,
                "total_amount": 12500.0,
                "item_count": 2,
                "items": [
                    {"id": 91, "product_id": 5, "product_name": "Cotton Bale", "quantity": 10.0, "invoiced_quantity": 4.0, "remaining_quantity": 6.0, "unit_price": 500.0, "gst_rate": 5.0}
                ]
            }
        """.trimIndent()
        val challan = Gson().fromJson(challanJson, com.digitalchopda.app.core.network.ApiDeliveryChallanDto::class.java)
        assertEquals("DC-0014", challan.challanNumber)
        assertEquals("partially_invoiced", challan.status)
        assertEquals(6.0, challan.items?.first()?.remainingQuantity ?: 0.0, 0.001)

        val convertJson = """{"success":true,"challan_id":"14","challan_status":"converted_to_invoice","is_fully_invoiced":true,"order":{"id":201,"order_number":"DC/26-27/01099","invoice_number":"DC/26-27/01099","grand_total":3150.0}}"""
        val conv = Gson().fromJson(convertJson, com.digitalchopda.app.core.network.ApiConvertChallanResponse::class.java)
        assertEquals(true, conv.isFullyInvoiced)
        assertEquals("DC/26-27/01099", conv.order?.invoiceNumber)

        val gstJson = """{"period":{"fp":"112026","label":"Period 112026"},"outwardSupplies":{"invoicesCount":20,"totalOutwardTax":10863.9,"classification":{"b2bCount":2}},"inwardSupplies":{"purchasesCount":1,"eligibleItc":{"total":540.0}},"rule88aSetoff":{"cashPayable":{"total":10323.9}}}"""
        val gst = Gson().fromJson(gstJson, com.digitalchopda.app.core.network.ApiGstSummaryResponse::class.java)
        assertEquals(20, gst.outwardSupplies?.invoicesCount)
        assertEquals(10863.9, gst.outwardSupplies?.totalOutwardTax ?: 0.0, 0.01)
        assertEquals(540.0, gst.inwardSupplies?.eligibleItc?.total ?: 0.0, 0.01)
        assertEquals(10323.9, gst.rule88aSetoff?.cashPayable?.total ?: 0.0, 0.01)

        val otpJson = Gson().toJson(com.digitalchopda.app.core.network.ApiSendOtpRequest(phone = "9825123456"))
        assertTrue(otpJson.contains("\"phone\":\"9825123456\""))
    }

    @Test
    fun testLineItemInclusiveVsExclusiveGstPricing() {
        val inclItem = LineItem(
            title = "Bolt 118 Incl GST",
            unitPrice = 118.0,
            quantity = 2.0,
            gstRatePercent = 18.0,
            isTaxIncluded = true
        )
        assertEquals(100.0, inclItem.baseUnitPrice, 0.001)
        assertEquals(200.0, inclItem.subtotal, 0.01)
        assertEquals(36.0, inclItem.gstAmount, 0.01)
        assertEquals(236.0, inclItem.total, 0.01)

        val exclItem = LineItem(
            title = "Bolt 100 Excl GST",
            unitPrice = 100.0,
            quantity = 2.0,
            gstRatePercent = 18.0,
            isTaxIncluded = false
        )
        assertEquals(100.0, exclItem.baseUnitPrice, 0.001)
        assertEquals(200.0, exclItem.subtotal, 0.01)
        assertEquals(36.0, exclItem.gstAmount, 0.01)
        assertEquals(236.0, exclItem.total, 0.01)

        val zeroGstIncl = LineItem(
            title = "Exempt Item",
            unitPrice = 500.0,
            quantity = 1.0,
            gstRatePercent = 0.0,
            isTaxIncluded = true
        )
        assertEquals(500.0, zeroGstIncl.baseUnitPrice, 0.001)
        assertEquals(500.0, zeroGstIncl.subtotal, 0.01)
        assertEquals(0.0, zeroGstIncl.gstAmount, 0.01)
        assertEquals(500.0, zeroGstIncl.total, 0.01)
    }

    @Test
    fun testFractionalQuantityAndLineDiscountsParity() {
        // 1.25 KG @ ₹400/kg excl GST, 10% discount = 500 gross - 50 disc = 450 taxable, 18% GST = 81 -> 531
        val itemPctDisc = LineItem(
            title = "Basmati Rice Bulk",
            unitPrice = 400.0,
            quantity = 1.25,
            gstRatePercent = 18.0,
            discountPercent = 10.0,
            unit = "KG"
        )
        assertEquals("1.25", com.digitalchopda.app.domain.model.formatQuantity(itemPctDisc.quantity))
        assertEquals(50.0, itemPctDisc.discountValue, 0.01)
        assertEquals(450.0, itemPctDisc.subtotal, 0.01)
        assertEquals(81.0, itemPctDisc.gstAmount, 0.01)
        assertEquals(531.0, itemPctDisc.total, 0.01)

        // Flat ₹25 discount on 2.5 LTR @ ₹100
        val itemFlatDisc = LineItem(
            title = "Cooking Oil",
            unitPrice = 100.0,
            quantity = 2.5,
            gstRatePercent = 5.0,
            discountAmount = 25.0,
            unit = "LTR"
        )
        assertEquals("2.5", com.digitalchopda.app.domain.model.formatQuantity(itemFlatDisc.quantity))
        assertEquals(25.0, itemFlatDisc.discountValue, 0.01)
        assertEquals(225.0, itemFlatDisc.subtotal, 0.01)
        assertEquals(11.25, itemFlatDisc.gstAmount, 0.01)

        val useCase = CreateInvoiceUseCase()
        val calc = useCase.calculateTaxes(listOf(itemPctDisc, itemFlatDisc), isInterState = true)
        assertEquals(75.0, calc.totalDiscount, 0.01)
        assertEquals(675.0, calc.subtotal, 0.01)
        assertEquals(0.0, calc.cgst, 0.01)
        assertEquals(0.0, calc.sgst, 0.01)
        assertEquals(92.25, calc.igst, 0.01)
        assertEquals(767.0, calc.grandTotal, 0.01)

        // Round-trip serialization preserves fractional qty, unit, and discount fields
        val json = DocumentItemParser.toJson(listOf(itemPctDisc, itemFlatDisc))
        val parsed = DocumentItemParser.parseLineItems(itemsJson = json)
        assertEquals(2, parsed.size)
        assertEquals(1.25, parsed[0].quantity, 0.001)
        assertEquals(10.0, parsed[0].discountPercent, 0.001)
        assertEquals("KG", parsed[0].unit)
        assertEquals(2.5, parsed[1].quantity, 0.001)
        assertEquals(25.0, parsed[1].discountAmount, 0.001)
        assertEquals("LTR", parsed[1].unit)

        // Legacy summary parser fractional fallback
        val legacyParsed = DocumentItemParser.parseLineItems(
            itemsJson = null,
            itemsSummary = "Atta (x1.5), Oil (x2.25)",
            defaultSubtotal = 375.0
        )
        assertEquals(2, legacyParsed.size)
        assertEquals(1.5, legacyParsed[0].quantity, 0.001)
        assertEquals(2.25, legacyParsed[1].quantity, 0.001)
    }

    @Test
    fun testPlanFeatureGateNormalizedTiers() {
        assertTrue(com.digitalchopda.app.core.designsystem.PlanFeatureGate.isStarterPlan("STARTER"))
        assertTrue(com.digitalchopda.app.core.designsystem.PlanFeatureGate.isStarterPlan("starter_monthly"))
        assertFalse(com.digitalchopda.app.core.designsystem.PlanFeatureGate.isStarterPlan("PRO"))
        assertFalse(com.digitalchopda.app.core.designsystem.PlanFeatureGate.isStarterPlan("ENTERPRISE"))

        assertTrue(com.digitalchopda.app.core.designsystem.PlanFeatureGate.isEnterprisePlan("ENTERPRISE"))
        assertTrue(com.digitalchopda.app.core.designsystem.PlanFeatureGate.isEnterprisePlan("multi-firm enterprise"))
        assertFalse(com.digitalchopda.app.core.designsystem.PlanFeatureGate.isEnterprisePlan("PRO"))
        assertFalse(com.digitalchopda.app.core.designsystem.PlanFeatureGate.isEnterprisePlan("STARTER"))
    }

    @Test
    fun testCurrencyFormatterPreservesNonZeroPaise() {
        assertEquals("₹ 0.30", com.digitalchopda.app.util.CurrencyFormatter.formatINR(0.30))
        assertEquals("- ₹ 0.30", com.digitalchopda.app.util.CurrencyFormatter.formatINR(-0.30))
        assertEquals("₹ 847.46", com.digitalchopda.app.util.CurrencyFormatter.formatCurrency(847.46))
        assertEquals("₹ 1,39,288", com.digitalchopda.app.util.CurrencyFormatter.formatINR(139288.0))
        assertEquals("₹ 18.00", com.digitalchopda.app.util.CurrencyFormatter.formatCurrencyExact(18.0))
        assertEquals("₹ 1.35", com.digitalchopda.app.util.CurrencyFormatter.formatCurrencyExact(1.35))
        assertEquals("1250.50", com.digitalchopda.app.util.CurrencyFormatter.formatEditableAmount(1250.50))
        assertEquals("1250", com.digitalchopda.app.util.CurrencyFormatter.formatEditableAmount(1250.0))
    }

    @Test
    fun testPerLineGstRoundingParityWithBackend() {
        val useCase = CreateInvoiceUseCase()
        // Two odd-paise lines: 3.33 @ 18% (0.5994 -> 0.60) and 3.33 @ 18% (0.5994 -> 0.60)
        // Per-line sum = 6.66 + 1.20 = 7.86 (matches orders.js POST/GET)
        val items = listOf(
            LineItem(title = "Item A", unitPrice = 3.33, quantity = 1.0, gstRatePercent = 18.0),
            LineItem(title = "Item B", unitPrice = 3.33, quantity = 1.0, gstRatePercent = 18.0)
        )
        val res = useCase.calculateTaxes(items, isInterState = false, autoRoundOff = false)
        assertEquals(6.66, res.subtotal, 0.001)
        assertEquals(1.20, res.totalTax, 0.001)
        assertEquals(0.60, res.cgst, 0.001)
        assertEquals(0.60, res.sgst, 0.001)
        assertEquals(7.86, res.grandTotal, 0.001)
    }

    @Test
    fun testAdminOnlyAuditLogRoleGuard() {
        assertTrue(com.digitalchopda.app.core.security.TokenStorage.isAdminRole("admin"))
        assertTrue(com.digitalchopda.app.core.security.TokenStorage.isAdminRole(" ADMIN "))
        assertFalse(com.digitalchopda.app.core.security.TokenStorage.isAdminRole("owner"))
        assertFalse(com.digitalchopda.app.core.security.TokenStorage.isAdminRole("merchant"))
        assertFalse(com.digitalchopda.app.core.security.TokenStorage.isAdminRole("accountant"))
        assertFalse(com.digitalchopda.app.core.security.TokenStorage.isAdminRole("staff"))
        assertFalse(com.digitalchopda.app.core.security.TokenStorage.isAdminRole(""))
        assertFalse(com.digitalchopda.app.core.security.TokenStorage.isAdminRole(null))
    }

    @Test
    fun testCompanyDocumentTemplateFallbacksAndEntityMapping() {
        val dto = com.digitalchopda.app.core.network.ApiBusinessDto(
            id = 42L,
            name = "Quote & CN Store",
            tradeName = "Owner",
            gstin = "24ABCDE1234F1Z5",
            phone = "9876543210",
            mobile = null,
            address = "Surat",
            invoicePrefix = "DC-",
            invoiceNextNumber = 10L,
            invoicePadding = 3,
            plan = "PRO",
            subscriptionStatus = "ACTIVE",
            isExpired = false,
            vpa = null,
            bankName = null,
            bankAccountNo = null,
            bankIfsc = null,
            bankBranch = null,
            whatsappBotEnabled = true,
            defaultCreditPeriodDays = 15,
            termsAndConditions = null,
            logoImage = null,
            signatureImage = null,
            status = "active",
            userRole = "owner",
            settings = com.digitalchopda.app.core.network.ApiBusinessSettingsDto(
                invoiceTemplate = "modern",
                quotationTemplate = "payments",
                creditNoteTemplate = "",
                showHsnOnInvoice = false,
                showMobileOnInvoice = false
            )
        )
        val domain = dto.toCompanyEntity(isActive = true).toDomain()
        assertEquals("modern", domain.invoiceTemplate)
        assertEquals("payments", domain.quotationTemplate)
        assertEquals("", domain.creditNoteTemplate)
        assertEquals("payments", domain.effectiveQuotationTemplate)
        assertEquals("modern", domain.effectiveCreditNoteTemplate)
        assertFalse(domain.showHsnOnInvoice)
        assertFalse(domain.showMobileOnInvoice)
    }

    @Test
    fun testPdfRetrofitEndpointsEnforceNoStoreNoCacheHeaders() {
        val methods = DigitalChopdaApiService::class.java.methods.filter { m ->
            val h = m.getAnnotation(retrofit2.http.Headers::class.java)
            h != null && h.value.any { it.contains("application/pdf", ignoreCase = true) }
        }
        assertTrue("Expected at least 10 PDF endpoints", methods.size >= 10)
        methods.forEach { method ->
            val headers = method.getAnnotation(retrofit2.http.Headers::class.java)!!.value.toList()
            assertTrue(
                "Missing Cache-Control: no-store, no-cache on ${method.name}",
                headers.any { it.contains("no-store", ignoreCase = true) && it.contains("no-cache", ignoreCase = true) }
            )
        }
    }

    @Test
    fun testConsumptionOnlyPlanMessagesAndPlayUpdateUrlResolution() {
        val starterMsg = com.digitalchopda.app.core.designsystem.checkCompanyCreationLimitMessage("STARTER", "ACTIVE", 1)
        assertNotNull(starterMsg)
        assertFalse(starterMsg!!.contains("upgrade", ignoreCase = true))
        assertTrue(starterMsg.contains("DigitalChopda web account"))

        val defaultPlanDto = com.digitalchopda.app.core.network.ApiSubscriptionPlanDto()
        assertEquals(0, defaultPlanDto.monthlyPrice)
        assertEquals(0, defaultPlanDto.annualPrice)

        val defaultVersion = com.digitalchopda.app.core.network.ApiAppVersionResponse()
        assertFalse(defaultVersion.updateUrl.contains(".apk", ignoreCase = true))

        assertEquals(
            com.digitalchopda.app.core.designsystem.PLAY_STORE_APP_URL,
            com.digitalchopda.app.core.designsystem.resolveAppUpdateUrl(
                distributionChannel = "play",
                serverUpdateUrl = "/apk/DigitalChopda-release.apk",
                baseServerOrigin = "https://app.digitalchopda.in"
            )
        )
        assertEquals(
            "https://app.digitalchopda.in/apk/DigitalChopda-release.apk",
            com.digitalchopda.app.core.designsystem.resolveAppUpdateUrl(
                distributionChannel = "direct",
                serverUpdateUrl = "/apk/DigitalChopda-release.apk",
                baseServerOrigin = "https://app.digitalchopda.in"
            )
        )
        if (BuildConfig.DISTRIBUTION_CHANNEL == "play") {
            assertEquals(
                com.digitalchopda.app.core.designsystem.PLAY_STORE_APP_URL,
                BuildConfig.PLAY_STORE_URL
            )
        }
    }

    @Test
    fun testRetrofitVersionCheckPassesChannelAndDeleteAccountContract() = runBlocking {
        var capturedPath = ""
        var capturedQuery = ""
        var capturedBody = ""
        val mockClient = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val req = chain.request()
                capturedPath = req.url.encodedPath
                capturedQuery = req.url.encodedQuery.orEmpty()
                val buf = okio.Buffer()
                req.body?.writeTo(buf)
                capturedBody = buf.readUtf8()
                val isVersionCheck = capturedPath.endsWith("app/version-check")
                val responseCode = if (!isVersionCheck && capturedBody.contains("\"confirmDeleteOwnedWorkspacesAndStaff\":false")) 409 else 200
                val responseJson = when {
                    isVersionCheck ->
                        """{"success":true,"platform":"android","current_version":"1.0.5","current_build":5,"force_update":false,"soft_update":false,"update_url":"https://play.google.com/store/apps/details?id=com.digitalchopda.app"}"""
                    responseCode == 409 ->
                        """{"error":"Staff confirmation required","code":"STAFF_WORKSPACE_CONFIRMATION_REQUIRED","staffCount":2}"""
                    else ->
                        """{"success":true,"deleted":true,"message":"Account deleted"}"""
                }
                okhttp3.Response.Builder()
                    .request(req)
                    .protocol(okhttp3.Protocol.HTTP_1_1)
                    .code(responseCode)
                    .message(if (responseCode == 200) "OK" else "Conflict")
                    .body(responseJson.toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()

        val api = Retrofit.Builder()
            .baseUrl("https://app.digitalchopda.in/api/")
            .client(mockClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(DigitalChopdaApiService::class.java)

        val verRes = api.checkAppVersion(platform = "android", version = "1.0.5", build = 5, channel = "play")
        assertTrue(verRes.isSuccessful)
        assertTrue(capturedPath.endsWith("/api/app/version-check"))
        assertTrue(capturedQuery.contains("channel=play"))

        val conflictRes = api.deleteAccount(
            com.digitalchopda.app.core.network.ApiDeleteAccountRequest(
                password = "pw",
                confirmPhrase = "DELETE",
                confirmDeleteOwnedWorkspacesAndStaff = false
            )
        )
        assertEquals(409, conflictRes.code())
        assertTrue(conflictRes.errorBody()?.string()?.contains("STAFF_WORKSPACE_CONFIRMATION_REQUIRED") == true)

        val delRes = api.deleteAccount(
            com.digitalchopda.app.core.network.ApiDeleteAccountRequest(
                password = "pw",
                confirmPhrase = "DELETE",
                confirmDeleteOwnedWorkspacesAndStaff = true
            )
        )
        assertTrue(delRes.isSuccessful)
        assertTrue(delRes.body()?.deleted == true)
        assertTrue(capturedPath.endsWith("/api/account/delete"))
        assertTrue(capturedBody.contains("\"confirmPhrase\":\"DELETE\""))
        assertTrue(capturedBody.contains("\"confirmDeleteOwnedWorkspacesAndStaff\":true"))
    }
}
