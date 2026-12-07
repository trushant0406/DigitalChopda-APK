package com.digitalchopda.shared

import com.digitalchopda.shared.core.designsystem.PLAY_STORE_APP_URL
import com.digitalchopda.shared.core.designsystem.PlanFeatureGate
import com.digitalchopda.shared.core.designsystem.checkCompanyCreationLimitMessage
import com.digitalchopda.shared.core.designsystem.resolveAppUpdateUrl
import com.digitalchopda.shared.core.document.DocumentItemParser
import com.digitalchopda.shared.core.localization.EnglishStrings
import com.digitalchopda.shared.core.payment.UpiPaymentUtils
import com.digitalchopda.shared.core.printer.EscPosFormatter
import com.digitalchopda.shared.core.security.TokenStorage
import com.digitalchopda.shared.domain.model.Company
import com.digitalchopda.shared.domain.model.InvoiceStatus
import com.digitalchopda.shared.domain.model.LineItem
import com.digitalchopda.shared.domain.model.PaymentMode
import com.digitalchopda.shared.domain.model.SequenceLease
import com.digitalchopda.shared.domain.usecase.AllocateLeaseUseCase
import com.digitalchopda.shared.domain.usecase.CreateInvoiceUseCase
import com.digitalchopda.shared.network.ApiAppVersionResponse
import com.digitalchopda.shared.network.ApiBusinessDto
import com.digitalchopda.shared.network.ApiBusinessSettingsDto
import com.digitalchopda.shared.network.ApiCreateOrderRequest
import com.digitalchopda.shared.network.ApiDeleteAccountRequest
import com.digitalchopda.shared.network.ApiDeleteAccountResponse
import com.digitalchopda.shared.network.ApiOrderItemRequest
import com.digitalchopda.shared.network.ApiSubscriptionPlanDto
import com.digitalchopda.shared.network.ApiUpdateBusinessProfileRequest
import com.digitalchopda.shared.network.ChopdaHttpClient
import com.digitalchopda.shared.network.GstUtils
import com.digitalchopda.shared.presentation.navigation.Screen
import com.digitalchopda.shared.util.CurrencyFormatter
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SharedContractAndParityTest {
    @Test
    fun baseUrlNormalizationAndTenantHeaderConstantsMatchBackend() {
        assertEquals("https://app.digitalchopda.in/api/", ChopdaHttpClient.DEFAULT_PROD_BASE_URL)
        assertEquals("X-Business-Id", ChopdaHttpClient.HEADER_TENANT_BUSINESS_ID)
        assertEquals("https://app.digitalchopda.in/api/", ChopdaHttpClient.normalizeBaseUrl("https://app.digitalchopda.in/api"))
        assertEquals("https://app.digitalchopda.in/api/", ChopdaHttpClient.normalizeBaseUrl("  "))
    }

    @Test
    fun companyAndSettingsDefaultToSpreadsheetTemplate() {
        val company = Company(firmName = "Test Firm", ownerName = "Owner")
        assertEquals("spreadsheet", company.invoiceTemplate)
        assertTrue(company.showHsnOnInvoice)
        assertTrue(company.showMobileOnInvoice)
        assertTrue(company.showUpiQrOnInvoice)
        assertFalse(company.showPreviousBalance)
    }

    @Test
    fun businessSettingsRoundTripSerializationMatchesDashboardSchema() {
        val json = ChopdaHttpClient.jsonConfig
        val req = ApiUpdateBusinessProfileRequest(
            invoicePrefix = "DC/26-27/",
            invoiceNextNumber = 42L,
            invoicePadding = 4,
            termsAndConditions = "Goods once sold will not be taken back.",
            autoRoundOff = false,
            negativeStockPolicy = "block",
            settings = ApiBusinessSettingsDto(
                autoRoundOff = false,
                invoiceTemplate = "modern",
                showHsnOnInvoice = false,
                showUpiQrOnInvoice = true,
                defaultDueDays = 30
            )
        )
        val encoded = json.encodeToString(ApiUpdateBusinessProfileRequest.serializer(), req)
        val decoded = json.decodeFromString(ApiUpdateBusinessProfileRequest.serializer(), encoded)
        assertEquals("DC/26-27/", decoded.invoicePrefix)
        assertEquals(42L, decoded.invoiceNextNumber)
        assertEquals("modern", decoded.settings?.invoiceTemplate)
        assertEquals(false, decoded.settings?.showHsnOnInvoice)
        assertEquals(30, decoded.settings?.defaultDueDays)

        val rawBiz = """
            {"id":1,"name":"My Business","trade_name":"Het","invoice_prefix":"INV-","plan_tier":"ENTERPRISE","settings":{"invoice_template":"spreadsheet","auto_round_off":true}}
        """.trimIndent()
        val bizDto = json.decodeFromString(ApiBusinessDto.serializer(), rawBiz)
        assertEquals("ENTERPRISE", bizDto.plan)
        assertEquals("spreadsheet", bizDto.settings?.invoiceTemplate)
    }

    @Test
    fun gstinAndStateValidationParityHoldsOnAllPlatforms() {
        assertEquals("Gujarat", GstUtils.getStateByCode("24"))
        assertEquals("Gujarat", GstUtils.getStateFromGstin("24AAACH7409R1Z2"))
        assertEquals("AAACH7409R", GstUtils.extractPanFromGstin("24AAACH7409R1Z2"))
        assertTrue(GstUtils.isValidGstin("24AAACH7409R1Z2"))
        assertFalse(GstUtils.isValidGstin("INVALID123"))
    }

    @Test
    fun rule46SequenceLeaseAndGstTaxCalculationsMatchAndroidParity() {
        val lease = SequenceLease(
            companyId = 1L,
            prefix = "DC",
            financialYear = "26-27",
            rangeStart = 1L,
            rangeEnd = 5L,
            currentCursor = 4L
        )
        val leaseAlloc = AllocateLeaseUseCase().allocateNextInvoiceNumber(lease)
        assertEquals("DC/26-27/00004", leaseAlloc.allocatedNumber)
        assertEquals(5L, leaseAlloc.updatedLease.currentCursor)

        val items = listOf(
            LineItem(title = "Steel Widget", quantity = 2.0, unitPrice = 100.0, gstRatePercent = 18.0)
        )
        val intra = CreateInvoiceUseCase().calculateTaxes(items, isInterState = false, autoRoundOff = true)
        assertEquals(200.0, intra.subtotal)
        assertEquals(18.0, intra.cgst)
        assertEquals(18.0, intra.sgst)
        assertEquals(0.0, intra.igst)
        assertEquals(236.0, intra.grandTotal)

        val inter = CreateInvoiceUseCase().calculateTaxes(items, isInterState = true, autoRoundOff = true)
        assertEquals(0.0, inter.cgst)
        assertEquals(0.0, inter.sgst)
        assertEquals(36.0, inter.igst)
        assertEquals(236.0, inter.grandTotal)
    }

    @Test
    fun currencyFormattingAndUpiDeepLinkAndNavigationRoutesWorkCrossPlatform() {
        assertEquals("₹ 1,25,000", CurrencyFormatter.format(125000.0, includeDecimals = false))
        assertEquals("- ₹ 500.50", CurrencyFormatter.format(-500.5, includeDecimals = true))

        val upiUri = UpiPaymentUtils.buildUpiUri(
            vpa = "merchant@okicici",
            firmName = "Digital Chopda",
            amount = 1500.0,
            note = "Bill DC-001"
        )
        assertTrue(upiUri.startsWith("upi://pay?pa=merchant@okicici"))
        assertTrue(upiUri.contains("am=1500.00"))
        assertTrue(upiUri.contains("cu=INR"))

        val parsed = DocumentItemParser.parseLineItems(
            itemsJson = """[{"title":"Bolt","unitPrice":50.0,"quantity":3.0,"gstRatePercent":12.0}]""",
            itemsSummary = "Fallback"
        )
        assertEquals(1, parsed.size)
        assertEquals("Bolt", parsed.first().title)
        assertEquals(150.0, parsed.first().subtotal)

        val route = Screen.CreateInvoice.createRoute(
            mode = "invoice",
            partyId = 12L,
            partyName = "Savan Enterprise",
            partyPhone = "9876543210"
        )
        assertTrue(route.startsWith("create_invoice?mode=invoice"))
        assertTrue(route.contains("partyId=12"))
    }

    @Test
    fun tokenStorageManagesSessionPreferencesAndSoundboxFlagsCleanly() {
        val backing = mutableMapOf<String, String>()
        val store = object : SecureKeyValueStore {
            override fun getString(key: String): String? = backing[key]
            override fun putString(key: String, value: String) { backing[key] = value }
            override fun remove(key: String) { backing.remove(key) }
            override fun clear() { backing.clear() }
        }
        val ts = TokenStorage(store)
        ts.saveTokens("tok-1", "ref-1")
        ts.saveUserSession("u-1", "9876543210", 7L)
        assertEquals(7L, ts.getActiveCompanyId())
        assertTrue(ts.isSoundboxEnabled())
        ts.setSoundboxEnabled(false)
        assertFalse(ts.isSoundboxEnabled())
        assertEquals(58, ts.getPrinterRollWidth())
        ts.savePrinterRollWidth(80)
        assertEquals(80, ts.getPrinterRollWidth())
    }

    @Test
    fun adminRoleGuardAndEffectiveDocumentTemplateFallbacksHold() {
        assertTrue(TokenStorage.isAdminRole("admin"))
        assertTrue(TokenStorage.isAdminRole(" ADMIN "))
        assertFalse(TokenStorage.isAdminRole("owner"))
        assertFalse(TokenStorage.isAdminRole("merchant"))
        assertFalse(TokenStorage.isAdminRole(null))

        val comp = Company(
            firmName = "Template Co",
            ownerName = "Owner",
            invoiceTemplate = "modern",
            quotationTemplate = "payments",
            creditNoteTemplate = ""
        )
        assertEquals("payments", comp.effectiveQuotationTemplate)
        assertEquals("modern", comp.effectiveCreditNoteTemplate)
    }

    @Test
    fun b2cInterStateDetectionCarriesStateAndEscPos80mmAlignsTo48Cols() {
        val sellerCode = com.digitalchopda.shared.core.network.GstUtils.resolveStateCode("24AABCU9603R1ZM", "Gujarat")
        val buyerB2cCode = com.digitalchopda.shared.core.network.GstUtils.resolveStateCode("", "Maharashtra")
        assertEquals("24", sellerCode)
        assertEquals("27", buyerB2cCode)
        assertTrue(sellerCode != buyerB2cCode)

        val company = Company(
            firmName = "Patel Traders",
            ownerName = "Savan",
            gstin = "24AABCU9603R1ZM",
            stateCode = "24"
        )
        val items = listOf(
            LineItem(title = "Pure Silk Saree Gold Border", quantity = 1.25, unitPrice = 100.0, gstRatePercent = 5.0)
        )
        val invoice = CreateInvoiceUseCase().buildInvoice(
            company = company,
            invoiceNumber = "INV-TEST-01",
            customerName = "Pune B2C",
            customerPhone = "9898000001",
            items = items,
            isInterState = true,
            status = InvoiceStatus.PARTIAL,
            paymentMode = PaymentMode.UPI,
            paidAmount = 50.0,
            customerGstin = "",
            customerState = "Maharashtra"
        )
        assertEquals("Maharashtra", invoice.customerState)
        assertEquals("", invoice.customerGstin)
        assertTrue(invoice.igst > 0.0)
        assertEquals(0.0, invoice.cgst)

        val receiptText = EscPosFormatter(widthMm = 80).formatInvoiceReceipt(company, invoice).decodeToString()
        val header = receiptText.lineSequence().first { it.startsWith("Item Description") }
        assertEquals(48, header.length)
        val itemLine = receiptText.lineSequence().first { it.startsWith("Pure Silk Saree") }
        assertEquals(48, itemLine.length)
        assertTrue(receiptText.contains("IGST:"))
    }

    @Test
    fun playStoreConsumptionOnlyStringsAndDtoDefaultsAreNeutral() {
        val starterMsg = checkCompanyCreationLimitMessage("STARTER", "ACTIVE", 1)
        assertTrue(starterMsg != null && !starterMsg.contains("Upgrade", ignoreCase = true))
        assertTrue(starterMsg!!.contains("DigitalChopda web account"))

        val proMsg = checkCompanyCreationLimitMessage("PRO", "ACTIVE", 5)
        assertTrue(proMsg != null && !proMsg.contains("Upgrade", ignoreCase = true))

        val planDto = ApiSubscriptionPlanDto()
        assertEquals(0, planDto.monthlyPrice)
        assertEquals(0, planDto.annualPrice)

        assertTrue(PlanFeatureGate.isStarterPlan("STARTER"))
        assertTrue(PlanFeatureGate.isEnterprisePlan("ENTERPRISE"))
        assertTrue(EnglishStrings.dpdpConsentLabel.contains("Privacy Policy"))
    }

    @Test
    fun playChannelUpdateUrlResolutionAlwaysUsesPlayStoreForPlayFlavor() {
        val versionDto = ApiAppVersionResponse()
        assertFalse(versionDto.updateUrl.contains(".apk", ignoreCase = true))

        assertEquals(
            PLAY_STORE_APP_URL,
            resolveAppUpdateUrl(
                distributionChannel = "play",
                serverUpdateUrl = "/apk/DigitalChopda-release.apk",
                baseServerOrigin = "https://app.digitalchopda.in"
            )
        )
        assertEquals(
            PLAY_STORE_APP_URL,
            resolveAppUpdateUrl(
                distributionChannel = "play",
                serverUpdateUrl = "https://example.com/custom.apk",
                baseServerOrigin = "https://app.digitalchopda.in"
            )
        )
        assertEquals(
            "https://app.digitalchopda.in/apk/DigitalChopda-release.apk",
            resolveAppUpdateUrl(
                distributionChannel = "direct",
                serverUpdateUrl = "/apk/DigitalChopda-release.apk",
                baseServerOrigin = "https://app.digitalchopda.in"
            )
        )
        assertEquals(
            PLAY_STORE_APP_URL,
            resolveAppUpdateUrl(
                distributionChannel = "direct",
                serverUpdateUrl = "",
                baseServerOrigin = "https://app.digitalchopda.in"
            )
        )
    }

    @Test
    fun deleteAccountDtosAndTokenStorageClearAllWipeSessionCleanly() {
        val json = ChopdaHttpClient.jsonConfig
        val req = ApiDeleteAccountRequest(
            password = "secret",
            confirmPhrase = "DELETE",
            confirmDeleteOwnedWorkspacesAndStaff = true
        )
        val encoded = json.encodeToString(ApiDeleteAccountRequest.serializer(), req)
        assertTrue(encoded.contains("\"confirmPhrase\":\"DELETE\""))
        assertTrue(encoded.contains("\"confirmDeleteOwnedWorkspacesAndStaff\":true"))

        val errJson = """{"error":"Staff confirmation required","code":"STAFF_WORKSPACE_CONFIRMATION_REQUIRED","staffCount":2}"""
        val decodedErr = json.decodeFromString(ApiDeleteAccountResponse.serializer(), errJson)
        assertEquals("STAFF_WORKSPACE_CONFIRMATION_REQUIRED", decodedErr.code)
        assertEquals(2, decodedErr.staffCount)

        val backing = mutableMapOf<String, String>()
        val store = object : SecureKeyValueStore {
            override fun getString(key: String): String? = backing[key]
            override fun putString(key: String, value: String) { backing[key] = value }
            override fun remove(key: String) { backing.remove(key) }
            override fun clear() { backing.clear() }
        }
        val ts = TokenStorage(store)
        ts.saveTokens("acc-1", "ref-1")
        ts.saveUserSession("u-1", "9876543210", 5L, "owner")
        assertTrue(ts.isLoggedIn())
        ts.clearAll()
        assertFalse(ts.isLoggedIn())
        assertTrue(backing.isEmpty())
    }

    @Test
    fun invoiceWiseBeforeAfterTaxDiscountsAndPerLineGstSplitMatchBackendParity() {
        val useCase = CreateInvoiceUseCase()
        val multiRateItems = listOf(
            LineItem(title = "Disc Valve", quantity = 1.0, unitPrice = 1000.0, gstRatePercent = 18.0),
            LineItem(title = "Disc Pipe", quantity = 1.0, unitPrice = 500.0, gstRatePercent = 12.0)
        )

        // 1. Entity-level 10% Before Tax (proportional GST parity)
        val beforeRes = useCase.calculateTaxes(
            items = multiRateItems,
            isInterState = false,
            autoRoundOff = false,
            discountType = "entity_level",
            discountMode = "percent",
            discountValue = 10.0,
            isDiscountBeforeTax = true
        )
        assertEquals(1500.0, beforeRes.itemsSubtotal, 0.001)
        assertEquals(150.0, beforeRes.orderDiscountAmount, 0.001)
        assertEquals(1350.0, beforeRes.subtotal, 0.001)
        assertEquals(216.0, beforeRes.totalTax, 0.001)
        assertEquals(108.0, beforeRes.cgst, 0.001)
        assertEquals(108.0, beforeRes.sgst, 0.001)
        assertEquals(1566.0, beforeRes.grandTotal, 0.001)

        // 2. Entity-level 10% After Tax (Zoho parity)
        val afterRes = useCase.calculateTaxes(
            items = listOf(LineItem(title = "Valve", quantity = 1.0, unitPrice = 1000.0, gstRatePercent = 18.0)),
            isInterState = false,
            autoRoundOff = false,
            discountType = "entity_level",
            discountMode = "percent",
            discountValue = 10.0,
            isDiscountBeforeTax = false
        )
        assertEquals(1000.0, afterRes.subtotal, 0.001)
        assertEquals(180.0, afterRes.totalTax, 0.001)
        assertEquals(118.0, afterRes.orderDiscountAmount, 0.001)
        assertEquals(1062.0, afterRes.grandTotal, 0.001)

        // 3. Odd-paise per-line CGST/SGST split parity
        val oddRes = useCase.calculateTaxes(
            items = listOf(LineItem(title = "Odd", quantity = 1.0, unitPrice = 100.50, gstRatePercent = 18.0)),
            isInterState = false,
            autoRoundOff = true
        )
        assertEquals(18.09, oddRes.totalTax, 0.001)
        assertEquals(9.05, oddRes.cgst, 0.001)
        assertEquals(9.04, oddRes.sgst, 0.001)
        assertEquals(119.0, oddRes.grandTotal, 0.001)

        // 4. Request DTO JSON serialization carries invoice-wise discount fields
        val req = ApiCreateOrderRequest(
            phone = "9876543210",
            name = "Test Buyer",
            items = listOf(ApiOrderItemRequest(productName = "Valve", quantity = 1.0, unitPrice = 1000.0, gstRate = 18.0)),
            paymentStatus = "pending",
            discountType = "entity_level",
            discountMode = "amount",
            discountValue = 150.0,
            discountAmount = 150.0,
            isDiscountBeforeTax = false
        )
        val encodedReq = ChopdaHttpClient.jsonConfig.encodeToString(ApiCreateOrderRequest.serializer(), req)
        assertTrue(encodedReq.contains("\"discount_type\":\"entity_level\""))
        assertTrue(encodedReq.contains("\"discount_mode\":\"amount\""))
        assertTrue(encodedReq.contains("\"is_discount_before_tax\":false"))
    }
}
