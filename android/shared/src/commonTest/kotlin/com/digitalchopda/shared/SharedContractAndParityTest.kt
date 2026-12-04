package com.digitalchopda.shared

import com.digitalchopda.shared.domain.model.Company
import com.digitalchopda.shared.network.ApiBusinessDto
import com.digitalchopda.shared.network.ApiBusinessSettingsDto
import com.digitalchopda.shared.network.ApiUpdateBusinessProfileRequest
import com.digitalchopda.shared.network.ChopdaHttpClient
import com.digitalchopda.shared.network.GstUtils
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
}
