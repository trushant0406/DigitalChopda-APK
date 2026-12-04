package com.digitalchopda.shared

import com.digitalchopda.shared.core.document.DocumentItemParser
import com.digitalchopda.shared.core.payment.UpiPaymentUtils
import com.digitalchopda.shared.core.security.TokenStorage
import com.digitalchopda.shared.domain.model.Company
import com.digitalchopda.shared.domain.model.LineItem
import com.digitalchopda.shared.domain.model.SequenceLease
import com.digitalchopda.shared.domain.usecase.AllocateLeaseUseCase
import com.digitalchopda.shared.domain.usecase.CreateInvoiceUseCase
import com.digitalchopda.shared.network.ApiBusinessDto
import com.digitalchopda.shared.network.ApiBusinessSettingsDto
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
}
