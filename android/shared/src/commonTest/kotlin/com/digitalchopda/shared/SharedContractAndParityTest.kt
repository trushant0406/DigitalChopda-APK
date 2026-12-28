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
import com.digitalchopda.shared.data.local.entity.PaymentEntity
import com.digitalchopda.shared.data.local.entity.QuotationEntity
import com.digitalchopda.shared.data.repository.preTaxDiscountAmount
import com.digitalchopda.shared.network.ApiAppVersionResponse
import com.digitalchopda.shared.network.ApiBusinessDto
import com.digitalchopda.shared.network.ApiBusinessSettingsDto
import com.digitalchopda.shared.network.ApiCreateOrderRequest
import com.digitalchopda.shared.network.ApiDeleteAccountRequest
import com.digitalchopda.shared.network.ApiDeleteAccountResponse
import com.digitalchopda.shared.network.ApiOrderItemRequest
import com.digitalchopda.shared.network.ApiPaymentImpactResponse
import com.digitalchopda.shared.network.ApiSubscriptionPlanDto
import com.digitalchopda.shared.network.ApiUpdateBusinessProfileRequest
import com.digitalchopda.shared.network.ChopdaHttpClient
import com.digitalchopda.shared.core.network.GstUtils
import com.digitalchopda.shared.presentation.billing.DeletePaymentActionType
import com.digitalchopda.shared.presentation.billing.resolveDefaultDeletePaymentAction
import com.digitalchopda.shared.presentation.billing.resolveHasLinkedDocuments
import com.digitalchopda.shared.presentation.billing.resolvePaymentTargetIds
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

        val offlinePrefix = com.digitalchopda.shared.domain.model.buildOfflineSubseriesPrefix("INV-", "M1", 4)
        assertEquals("INV-M1-", offlinePrefix)
        val longOfflinePrefix = com.digitalchopda.shared.domain.model.buildOfflineSubseriesPrefix("VERYLONGPREFIX-", "M12", 4)
        assertTrue(longOfflinePrefix.length + 4 <= 16, "Rule 46 max 16 chars violated: $longOfflinePrefix")
        val subLease = SequenceLease(
            companyId = 1L,
            prefix = offlinePrefix,
            financialYear = "26-27",
            rangeStart = 1L,
            rangeEnd = 200L,
            currentCursor = 1L,
            padding = 4,
            formatStyle = "direct",
            seriesMode = "device_subseries",
            deviceTag = "M1"
        )
        val subAlloc = AllocateLeaseUseCase().allocateNextInvoiceNumber(subLease)
        assertEquals("INV-M1-0001", subAlloc.allocatedNumber)
        assertEquals(2L, subAlloc.updatedLease.currentCursor)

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

    @Test
    fun paymentImpactParsingAndDashboardActionParityRules() {
        val json = ChopdaHttpClient.jsonConfig

        val multiInvoiceRaw = """
            {
              "success": true,
              "payment": {
                "id": 131,
                "receipt_number": "REC-0131",
                "amount": 13000.0,
                "unallocated_amount": 0.0,
                "payment_mode": "upi",
                "paid_at": "2026-12-15T10:00:00.000Z",
                "direction": "in"
              },
              "party": {
                "id": 12,
                "name": "Ravi Ramani",
                "current_balance": 2000.0,
                "projected_balance": 15000.0,
                "balance_change": 13000.0
              },
              "summary_type": "multiple_invoices",
              "affected_invoices": [
                {"order_id": 101, "invoice_number": "INV-94630", "invoice_date": "2026-12-15", "total_settled_amount": 8000.0, "projected_balance_due": 8000.0},
                {"order_id": 100, "invoice_number": "INV-94629", "invoice_date": "2026-12-15", "total_settled_amount": 5000.0, "projected_balance_due": 5000.0}
              ],
              "affected_purchases": [],
              "total_settled_amount": 13000.0,
              "unallocated_advance": 0.0
            }
        """.trimIndent()
        val multiInvImpact = json.decodeFromString(ApiPaymentImpactResponse.serializer(), multiInvoiceRaw)
        assertEquals(2, multiInvImpact.affectedInvoices.size)
        assertEquals("INV-94630", multiInvImpact.affectedInvoices.first().invoiceNumber)
        assertTrue(resolveHasLinkedDocuments(multiInvImpact))
        assertEquals(DeletePaymentActionType.SETTLE_LEDGER, resolveDefaultDeletePaymentAction(multiInvImpact))

        val purchaseOutRaw = """
            {
              "success": true,
              "summary_type": "single_purchase",
              "affected_invoices": [],
              "affected_purchases": [
                {"purchase_id": 55, "bill_number": "PUR-0055", "total_settled_amount": 4200.0, "projected_balance_due": 4200.0}
              ]
            }
        """.trimIndent()
        val purchaseImpact = json.decodeFromString(ApiPaymentImpactResponse.serializer(), purchaseOutRaw)
        assertEquals(1, purchaseImpact.affectedPurchases.size)
        assertTrue(resolveHasLinkedDocuments(purchaseImpact))
        assertEquals(DeletePaymentActionType.SETTLE_LEDGER, resolveDefaultDeletePaymentAction(purchaseImpact))

        val advanceRaw = """
            {
              "success": true,
              "summary_type": "general_advance",
              "affected_invoices": [],
              "affected_purchases": [],
              "unallocated_advance": 5000.0
            }
        """.trimIndent()
        val advanceImpact = json.decodeFromString(ApiPaymentImpactResponse.serializer(), advanceRaw)
        assertFalse(resolveHasLinkedDocuments(advanceImpact))
        assertEquals(DeletePaymentActionType.VOID, resolveDefaultDeletePaymentAction(advanceImpact))

        // Disambiguating local ID vs server ID
        val syncedLocal = PaymentEntity(id = 5L, companyId = 1L, amount = 500.0, isJama = true, serverPaymentId = 99L)
        val (l1, s1) = resolvePaymentTargetIds(syncedLocal, fallbackId = 99L, preferServerId = true)
        assertEquals(5L, l1)
        assertEquals(99L, s1)

        val (l2, s2) = resolvePaymentTargetIds(localPayment = null, fallbackId = 77L, preferServerId = true)
        assertEquals(null, l2)
        assertEquals(77L, s2)
    }

    @Test
    fun taxInclusiveLineItemDiscountStripsGstForParityWithBackend() {
        val inclFlat = LineItem(
            itemId = 1L,
            productId = 42L,
            title = "Tax Incl Item",
            unitPrice = 118.0,
            quantity = 2.0,
            gstRatePercent = 18.0,
            isTaxIncluded = true,
            discountAmount = 23.60
        )
        assertEquals(100.0, inclFlat.baseUnitPrice, 0.001)
        assertEquals(20.0, inclFlat.discountValue, 0.001)
        assertEquals(20.0, inclFlat.preTaxDiscountAmount(), 0.001)
        assertEquals(180.0, inclFlat.subtotal, 0.001)
        assertEquals(32.40, inclFlat.gstAmount, 0.001)
        assertEquals(212.40, inclFlat.total, 0.001)

        val inclPct = LineItem(
            itemId = 2L,
            title = "Tax Incl Pct Item",
            unitPrice = 118.0,
            quantity = 1.0,
            gstRatePercent = 18.0,
            isTaxIncluded = true,
            discountPercent = 10.0
        )
        assertEquals(10.0, inclPct.discountValue, 0.001)
        assertEquals(90.0, inclPct.subtotal, 0.001)
        assertEquals(16.20, inclPct.gstAmount, 0.001)
        assertEquals(106.20, inclPct.total, 0.001)
    }

    @Test
    fun orderItemRequestAndQuotationEntityPreserveProductAndDiscountContract() {
        val json = kotlinx.serialization.json.Json { encodeDefaults = true }
        val req = ApiOrderItemRequest(
            productId = 42L,
            productName = "Steel Bar",
            quantity = 3.0,
            unitPrice = 100.0,
            gstRate = 18.0,
            hsnCode = "7214",
            batchId = 9L,
            discountAmount = 20.0
        )
        val encoded = json.encodeToString(ApiOrderItemRequest.serializer(), req)
        assertTrue(encoded.contains("\"product_id\":42"), "Expected product_id in $encoded")
        assertTrue(encoded.contains("\"hsn_code\":\"7214\""), "Expected hsn_code in $encoded")
        assertTrue(encoded.contains("\"batch_id\":9"), "Expected batch_id in $encoded")
        assertTrue(encoded.contains("\"discount_amount\":20.0"), "Expected discount_amount in $encoded")

        val quote = QuotationEntity(
            id = 5L,
            companyId = 1L,
            quotationNumber = "EST-0005",
            customerName = "Test Party",
            customerPhone = "9876543210",
            itemsSummary = "Item x1",
            subtotal = 1000.0,
            taxAmount = 180.0,
            grandTotal = 1130.0,
            discountType = "entity_level",
            discountMode = "percent",
            discountValue = 5.0,
            discountAmount = 50.0,
            isDiscountBeforeTax = false
        )
        assertEquals("entity_level", quote.discountType)
        assertEquals("percent", quote.discountMode)
        assertEquals(5.0, quote.discountValue, 0.001)
        assertEquals(50.0, quote.discountAmount, 0.001)
        assertFalse(quote.isDiscountBeforeTax)

        val itemDiscInv = CreateInvoiceUseCase().buildInvoice(
            company = Company(id = 1L, firmName = "Test", ownerName = "Owner", gstin = "24AAAAA0000A1Z5", phone = "9876543210", address = "GJ"),
            invoiceNumber = "INV-9001",
            customerName = "Party",
            customerPhone = "9876543210",
            items = listOf(
                LineItem(
                    itemId = 1L,
                    productId = 320L,
                    sku = "8481",
                    title = "Alloy Valve",
                    unitPrice = 1440.0,
                    quantity = 1.0,
                    gstRatePercent = 18.0,
                    discountAmount = 240.0
                )
            ),
            discountType = "none"
        )
        assertEquals("item_level", itemDiscInv.discountType)
        assertEquals(1200.0, itemDiscInv.subtotal, 0.001)
        assertEquals(1416.0, itemDiscInv.grandTotal, 0.001)
    }

    @Test
    fun p0EwayAndEinvoiceContractsMatchDeployedBackend() {
        val json = ChopdaHttpClient.jsonConfig

        val genReq = com.digitalchopda.shared.network.ApiEwayBillGenerateRequest(
            vehicleNo = "GJ01AB1234",
            transporterName = "Fast Cargo",
            distanceKm = 120,
            transMode = "1"
        )
        val genJson = json.encodeToString(com.digitalchopda.shared.network.ApiEwayBillGenerateRequest.serializer(), genReq)
        assertTrue(genJson.contains("\"vehicleNo\":\"GJ01AB1234\""), genJson)
        assertTrue(genJson.contains("\"transMode\":\"1\""), genJson)

        val vehReq = com.digitalchopda.shared.network.ApiEwayBillUpdateVehicleRequest(vehicleNo = "GJ05XY9999")
        val vehJson = json.encodeToString(com.digitalchopda.shared.network.ApiEwayBillUpdateVehicleRequest.serializer(), vehReq)
        assertTrue(vehJson.contains("\"vehicleNo\":\"GJ05XY9999\""), vehJson)
        assertFalse(vehJson.contains("vehicle_no"), vehJson)

        val cancelReq = com.digitalchopda.shared.network.ApiEwayBillCancelRequest(cancelReason = "Wrong entry")
        val cancelJson = json.encodeToString(com.digitalchopda.shared.network.ApiEwayBillCancelRequest.serializer(), cancelReq)
        assertTrue(cancelJson.contains("\"cancelReason\":\"Wrong entry\""), cancelJson)

        val ewbRespRaw = """{"success":true,"ewayBillNo":"181000012345","validUntil":"2026-12-20T18:00:00Z","isLiveGovernment":false}"""
        val ewbResp = json.decodeFromString(com.digitalchopda.shared.network.ApiEwayBillResponse.serializer(), ewbRespRaw)
        assertTrue(ewbResp.success)
        assertEquals("181000012345", ewbResp.ewayBillNo)
        assertEquals("2026-12-20T18:00:00Z", ewbResp.validUntil)

        val qrRaw = """{"success":true,"qr_payload":"eyJpcnAiOiJhYmMifQ==","irn":"irn123","ack_no":"ack9"}"""
        val qrResp = json.decodeFromString(com.digitalchopda.shared.network.ApiEInvoiceQrResponse.serializer(), qrRaw)
        assertEquals("eyJpcnAiOiJhYmMifQ==", qrResp.qrString)
        assertEquals("irn123", qrResp.irn)
    }

    @Test
    fun p0WrappedResponsesAndFieldRenamesDecodeCleanly() {
        val json = ChopdaHttpClient.jsonConfig

        val shiftRaw = """
            {
              "hasOpenShift": true,
              "shift": {
                "id": 7,
                "cashier_name": "Ramesh",
                "status": "open",
                "opening_cash_float": 2500.0,
                "live_stats": {
                  "opening_cash_float": 2500.0,
                  "cash_payments_in": 1200.0,
                  "cash_expenses_paid": 200.0,
                  "system_expected_cash": 3500.0
                }
              }
            }
        """.trimIndent()
        val shiftEnv = json.decodeFromString(com.digitalchopda.shared.network.ApiPosShiftEnvelopeResponse.serializer(), shiftRaw)
        assertEquals(true, shiftEnv.hasOpenShift)
        assertEquals("open", shiftEnv.shift?.status)
        assertEquals(2500.0, shiftEnv.shift?.openingCash ?: 0.0, 0.001)
        assertEquals(3500.0, shiftEnv.shift?.effectiveExpectedCash ?: 0.0, 0.001)

        val poEnvRaw = """{"ok":true,"success":true,"order":{"id":19,"contact_id":4,"po_number":"PO-0019","status":"open"},"items":[]}"""
        val poEnv = json.decodeFromString(com.digitalchopda.shared.network.ApiPurchaseOrderEnvelopeResponse.serializer(), poEnvRaw)
        assertEquals(19L, poEnv.order?.id)
        assertEquals("PO-0019", poEnv.order?.orderNumber)

        val dnEnvRaw = """{"ok":true,"success":true,"debit_note":{"id":33,"contact_id":4,"debit_note_number":"DN-0033"}}"""
        val dnEnv = json.decodeFromString(com.digitalchopda.shared.network.ApiDebitNoteEnvelopeResponse.serializer(), dnEnvRaw)
        assertEquals(33L, dnEnv.debitNote?.id)
        assertEquals("DN-0033", dnEnv.debitNote?.debitNoteNumber)

        val subRaw = """{"id":11,"contact_id":8,"contact_name":"Patel Traders","amount":500.0,"status":"pending_verification"}"""
        val sub = json.decodeFromString(com.digitalchopda.shared.network.ApiPortalPaymentSubmissionDto.serializer(), subRaw)
        assertEquals("Patel Traders", sub.customerName)
        assertEquals("pending_verification", sub.status)

        val serialRaw = """{"id":2,"product_id":9,"serial_number":"SN001","imei_1":"351234","imei_2":"359999","status":"in_stock"}"""
        val serial = json.decodeFromString(com.digitalchopda.shared.network.ApiProductSerialDto.serializer(), serialRaw)
        assertEquals("351234", serial.imeiNumber)
        assertEquals("359999", serial.imei2)
    }

    @Test
    fun p1WritePayloadsPreserveOmittedNullsAndFullParityFields() {
        val json = ChopdaHttpClient.jsonConfig

        val orderReq = ApiCreateOrderRequest(
            phone = "9876543210",
            name = "Apex Buyer",
            items = listOf(
                ApiOrderItemRequest(
                    productName = "Widget",
                    quantity = 2.0,
                    unitPrice = 100.0,
                    gstRate = 18.0,
                    discountMode = "amount",
                    discountAmount = 10.0
                )
            ),
            paymentStatus = "pending",
            invoiceDate = "2026-12-15",
            billingAddress = "Ring Road",
            shippingAddress = null
        )
        val encodedOrder = json.encodeToString(ApiCreateOrderRequest.serializer(), orderReq)
        assertTrue(encodedOrder.contains("\"discount_mode\":\"amount\""), encodedOrder)
        assertTrue(encodedOrder.contains("\"invoice_date\":\"2026-12-15\""), encodedOrder)
        assertTrue(encodedOrder.contains("\"billing_address\":\"Ring Road\""), encodedOrder)
        assertFalse(encodedOrder.contains("\"shipping_address\""), "Null shipping_address must be omitted so server preserves existing value: $encodedOrder")

        val challanReq = com.digitalchopda.shared.network.ApiCreateChallanRequest(
            customerName = "Apex Buyer",
            ewayBillNumber = "141000889900",
            billingAddress = "Ring Road",
            shippingAddress = "GIDC Sachin",
            items = listOf(com.digitalchopda.shared.network.ApiCreateChallanItemRequest(productName = "Box", quantity = 1.0))
        )
        val encodedChallan = json.encodeToString(com.digitalchopda.shared.network.ApiCreateChallanRequest.serializer(), challanReq)
        assertTrue(encodedChallan.contains("\"eway_bill_no\":\"141000889900\""), encodedChallan)
        assertFalse(encodedChallan.contains("eway_bill_number"), encodedChallan)
        assertTrue(encodedChallan.contains("\"shipping_address\":\"GIDC Sachin\""), encodedChallan)
    }

    @Test
    fun backendSuitesParityAutoRoundOffPurchaseLeaseAndFastSyncContracts() {
        val useCase = CreateInvoiceUseCase()
        val json = ChopdaHttpClient.jsonConfig

        // 1. Auto Round-Off OFF vs ON & Credit Note unrounded parity (test_fixes_regression_suite / test_batch2)
        val unroundedItems = listOf(LineItem(title = "Bolt", quantity = 1.0, unitPrice = 100.30, gstRatePercent = 18.0))
        val calcOff = useCase.calculateTaxes(unroundedItems, isInterState = false, autoRoundOff = false)
        assertEquals(0.0, calcOff.roundOff, 0.001)
        assertEquals(118.35, calcOff.grandTotal, 0.001)

        val calcOn = useCase.calculateTaxes(unroundedItems, isInterState = false, autoRoundOff = true)
        assertEquals(-0.35, calcOn.roundOff, 0.001)
        assertEquals(118.0, calcOn.grandTotal, 0.001)

        // 2. Edit Invoice UNPAID clears paidAmount in domain invoice (test_edit_invoice_uncheck_payment)
        val companyRoundOffOff = Company(id = 1L, firmName = "Co", ownerName = "Own", autoRoundOff = false)
        val unpaidEditInv = useCase.buildInvoice(
            company = companyRoundOffOff,
            invoiceNumber = "INV-101",
            customerName = "Party",
            customerPhone = "9876543210",
            items = unroundedItems,
            status = InvoiceStatus.UNPAID,
            paidAmount = 50.0
        )
        assertEquals(0.0, unpaidEditInv.paidAmount, 0.001)
        assertEquals(118.35, unpaidEditInv.balanceDue, 0.001)

        // 3. Rule 46 Lease exhaustion & 20% renewal threshold (test_invoice_sequence_edge_cases)
        val almostDone = SequenceLease(companyId = 1L, prefix = "DC", financialYear = "26-27", rangeStart = 1L, rangeEnd = 10L, currentCursor = 9L)
        assertFalse(almostDone.isExhausted)
        assertTrue(almostDone.needsRenewal)
        val allocLast = AllocateLeaseUseCase().allocateNextInvoiceNumber(almostDone.copy(currentCursor = 10L))
        assertEquals("DC/26-27/00010", allocLast.allocatedNumber)
        assertTrue(allocLast.updatedLease.isExhausted)

        // 4. Purchase partial payment & HSN contract (test_purchases_and_supplier_sync / test_purchases_partial_payment)
        val purReq = com.digitalchopda.shared.network.ApiCreatePurchaseRequest(
            contactId = 8L,
            purchaseNumber = "PUR-001",
            supplierInvoiceNo = "VEND/99",
            paymentStatus = "partially_paid",
            paymentMethod = "upi",
            paidAmount = 250.0,
            items = listOf(com.digitalchopda.shared.network.ApiPurchaseItemRequest(productName = "Rod", quantity = 2.0, unitPrice = 500.0, gstRate = 18.0, hsnCode = "7214"))
        )
        val encodedPur = json.encodeToString(com.digitalchopda.shared.network.ApiCreatePurchaseRequest.serializer(), purReq)
        assertTrue(encodedPur.contains("\"payment_status\":\"partially_paid\""), encodedPur)
        assertTrue(encodedPur.contains("\"hsn_code\":\"7214\""), encodedPur)
        assertTrue(encodedPur.contains("\"paid_amount\":250.0"), encodedPur)

        // 5. Apply available credits + FastSync item-level discount decode (test_master_party_ledger / test_three_way_sync)
        val creditOrderReq = ApiCreateOrderRequest(
            phone = "9876543210",
            name = "Ledger Buyer",
            items = listOf(ApiOrderItemRequest(productName = "Item", quantity = 1.0, unitPrice = 100.0, gstRate = 18.0)),
            paymentStatus = "pending",
            applyAvailableCredits = true,
            idempotencyKey = "idem-uuid-123"
        )
        val encodedCreditOrder = ChopdaHttpClient.jsonConfig.let {
            kotlinx.serialization.json.Json { encodeDefaults = true }.encodeToString(ApiCreateOrderRequest.serializer(), creditOrderReq)
        }
        assertTrue(encodedCreditOrder.contains("\"apply_available_credits\":true"), encodedCreditOrder)
        assertTrue(encodedCreditOrder.contains("\"idempotency_key\":\"idem-uuid-123\""), encodedCreditOrder)

        val fastSyncRaw = """
            {
              "success": true,
              "data": {
                "orders": [
                  {
                    "id": 999,
                    "invoice_number": "INV-999",
                    "grand_total": 1416.0,
                    "discount_type": "item_level",
                    "discount_amount": 240.0,
                    "items": [
                      {"product_id": 320, "product_name": "Alloy Valve", "quantity": 1, "unit_price": 1440.0, "gst_rate": 18, "discount_amount": 240.0, "hsn_code": "8481"}
                    ]
                  }
                ]
              }
            }
        """.trimIndent()
        val syncDto = json.decodeFromString(com.digitalchopda.shared.network.ApiFastSyncResponse.serializer(), fastSyncRaw)
        val syncOrder = syncDto.data?.orders?.firstOrNull()
        assertEquals("item_level", syncOrder?.discountType)
        assertEquals(240.0, syncOrder?.discountAmount ?: 0.0, 0.001)
        assertEquals(240.0, syncOrder?.items?.firstOrNull()?.discountAmount ?: 0.0, 0.001)
        assertEquals("8481", syncOrder?.items?.firstOrNull()?.hsnCode)

        // 6. PUT /purchases/:id wrapped envelope vs flat DTO parity
        val putPurchaseEnvelopeRaw = """
            {
              "ok": true,
              "success": true,
              "purchase": {
                "id": 196,
                "business_id": 37,
                "contact_id": 2020,
                "purchase_number": "PUR-0001",
                "supplier_invoice_no": "VEND-GRN-01",
                "payment_status": "unpaid",
                "total_amount": "1000.00"
              },
              "items": [
                {"id": 51, "purchase_id": 196, "product_name": "QA Steel Rod", "quantity": "5.000", "unit_price": "200.00", "gst_rate": "0.00", "total_amount": "1000.00"}
              ]
            }
        """.trimIndent()
        val envPurchase = json.decodeFromString(com.digitalchopda.shared.network.ApiPurchaseEnvelopeResponse.serializer(), putPurchaseEnvelopeRaw).resolvePurchaseDto()
        assertTrue(envPurchase != null)
        assertEquals(196L, envPurchase!!.id)
        assertEquals("PUR-0001", envPurchase.purchaseNumber)
        assertEquals(1, envPurchase.items.size)
        assertEquals(5.0, envPurchase.items.first().quantity, 0.001)

        // 7. Edit-invoice voidPaymentIds preservation & purchaseDate/purchaseNumber parity
        val editOrderReq = ApiCreateOrderRequest(
            phone = "9876543210",
            name = "Edit Buyer",
            items = listOf(ApiOrderItemRequest(productName = "Item", quantity = 2.0, unitPrice = 100.0, gstRate = 18.0)),
            paymentStatus = "partially_paid",
            invoiceNumber = "INV-CUSTOM-09",
            invoiceDate = "2026-12-10",
            voidPaymentIds = emptyList()
        )
        val encodedEdit = json.encodeToString(ApiCreateOrderRequest.serializer(), editOrderReq)
        assertTrue(encodedEdit.contains("\"void_payment_ids\":[]"), encodedEdit)
        assertTrue(encodedEdit.contains("\"invoice_number\":\"INV-CUSTOM-09\""), encodedEdit)
        assertTrue(encodedEdit.contains("\"invoice_date\":\"2026-12-10\""), encodedEdit)

        val customPurReq = com.digitalchopda.shared.network.ApiCreatePurchaseRequest(
            contactId = 7L,
            purchaseNumber = "PUR-CUSTOM-42",
            purchaseDate = "2026-12-12",
            items = listOf(com.digitalchopda.shared.network.ApiPurchaseItemRequest(productName = "Bolt", quantity = 10.0, unitPrice = 15.0, gstRate = 18.0))
        )
        val encodedCustomPur = json.encodeToString(com.digitalchopda.shared.network.ApiCreatePurchaseRequest.serializer(), customPurReq)
        assertTrue(encodedCustomPur.contains("\"purchase_number\":\"PUR-CUSTOM-42\""), encodedCustomPur)
        assertTrue(encodedCustomPur.contains("\"purchase_date\":\"2026-12-12\""), encodedCustomPur)

        val inclItem = LineItem(title = "Incl Item", unitPrice = 118.0, quantity = 1.0, gstRatePercent = 18.0, isTaxIncluded = true)
        assertEquals(100.0, inclItem.subtotal, 0.01)
        assertEquals(18.0, inclItem.gstAmount, 0.01)
        assertEquals(118.0, inclItem.total, 0.01)

        // 8. Credit Note Impact DTO & Unlink allocation resolver parity
        val cnImpactRaw = """
            {
              "credit_note_id": 41,
              "credit_note_number": "CN-0041",
              "credit_note_date": "2026-12-18",
              "contact_id": 12,
              "contact_name": "Patel Traders",
              "order_id": 105,
              "original_invoice_no": "INV-0105",
              "is_applied": true,
              "total_amount": 1180.0,
              "applied_amount": 1180.0,
              "refunded_amount": 0.0,
              "remaining_credit": 0.0,
              "allocations": [
                {"allocation_id": 9, "credit_note_id": 41, "order_id": 105, "applied_amount": 1180.0, "invoice_number": "INV-0105"}
              ],
              "items": [
                {"id": 3, "product_id": 7, "product_name": "Copper Wire", "quantity": 2.0, "unit_price": 500.0, "gst_rate": 18.0, "total": 1180.0}
              ],
              "has_refunds": false,
              "requires_settlement_choice": false,
              "payments": []
            }
        """.trimIndent()
        val decodedImpact = json.decodeFromString(com.digitalchopda.shared.network.ApiCreditNoteImpactResponse.serializer(), cnImpactRaw)
        assertEquals("CN-0041", decodedImpact.creditNoteNumber)
        assertEquals(1, decodedImpact.allocations.size)
        assertEquals("INV-0105", decodedImpact.allocations.first().invoiceNumber)
        assertEquals(1, decodedImpact.items.size)
        val dummyCn = com.digitalchopda.shared.data.local.entity.CreditNoteEntity(
            companyId = 1L,
            creditNoteNumber = "CN-0041",
            customerName = "Patel Traders",
            customerPhone = "9876543210",
            isApplied = false
        )
        assertTrue(com.digitalchopda.shared.presentation.billing.resolveCreditNoteHasAllocations(dummyCn, decodedImpact, null))
        assertTrue(!com.digitalchopda.shared.presentation.billing.resolveCreditNoteHasAllocations(dummyCn, null, null))

        // 9. Party Address Book DTO parity (stringified BIGINT id from pg + Order/Quotation shipping GST snapshots)
        val rawAddrJson = """
            {
              "id": "1127",
              "contact_id": 521,
              "address_type": "both",
              "label": "Surat Depot",
              "attention_name": "Rameshbhai",
              "phone": "9825000001",
              "address": "Plot 44, Ring Road",
              "city": "Surat",
              "state": "Gujarat",
              "pincode": "395002",
              "gstin": "24AAAAA0000A1Z5",
              "legal_name": "Ramesh Logistics Pvt Ltd",
              "is_default_billing": false,
              "is_default_shipping": true
            }
        """.trimIndent()
        val decodedAddr = json.decodeFromString(com.digitalchopda.shared.network.ApiContactAddressDto.serializer(), rawAddrJson)
        assertEquals(1127L, decodedAddr.id)
        assertEquals(521L, decodedAddr.contactId)
        assertEquals("both", decodedAddr.addressType)
        assertEquals("Surat Depot", decodedAddr.label)
        assertEquals("Ramesh Logistics Pvt Ltd", decodedAddr.legalName)
        assertEquals(true, decodedAddr.isDefaultShipping)

        val upsertAddrReq = com.digitalchopda.shared.network.ApiUpsertContactAddressRequest(
            addressType = "both",
            label = "Depot 2",
            attentionName = "Mahesh",
            phone = "9825000002",
            address = "Plot 9",
            city = "Ahmedabad",
            state = "Gujarat",
            pincode = "380001",
            gstin = "24BBBBB0000B1Z6",
            legalName = "Mahesh Corp"
        )
        val encodedUpsertAddr = json.encodeToString(com.digitalchopda.shared.network.ApiUpsertContactAddressRequest.serializer(), upsertAddrReq)
        assertTrue(encodedUpsertAddr.contains("\"address_type\":\"both\""), encodedUpsertAddr)
        assertTrue(encodedUpsertAddr.contains("\"legal_name\":\"Mahesh Corp\""), encodedUpsertAddr)

        val orderWithShipGstRaw = """
            {
              "id": 901,
              "order_number": "ORD-901",
              "invoice_number": "INV-901",
              "grand_total": 1180.0,
              "payment_status": "pending",
              "billing_address_id": 1126,
              "shipping_address_id": 1127,
              "shipping_gstin": "24AAAAA0000A1Z5",
              "shipping_legal_name": "Ramesh Logistics Pvt Ltd"
            }
        """.trimIndent()
        val decodedOrderShip = json.decodeFromString(com.digitalchopda.shared.network.ApiOrderDto.serializer(), orderWithShipGstRaw)
        assertEquals(1126L, decodedOrderShip.billingAddressId)
        assertEquals(1127L, decodedOrderShip.shippingAddressId)
        assertEquals("24AAAAA0000A1Z5", decodedOrderShip.shippingGstin)
        assertEquals("Ramesh Logistics Pvt Ltd", decodedOrderShip.shippingLegalName)

        // 10. WhatsApp JID phone normalization for direct customer chat sharing
        assertEquals(
            "919876543210",
            com.digitalchopda.shared.presentation.billing.SmartWhatsAppDispatcher.normalizeWhatsAppPhone("09876543210")
        )
        assertEquals(
            "919876543210",
            com.digitalchopda.shared.presentation.billing.SmartWhatsAppDispatcher.normalizeWhatsAppPhone("+91 98765-43210")
        )
        assertEquals(
            "",
            com.digitalchopda.shared.presentation.billing.SmartWhatsAppDispatcher.normalizeWhatsAppPhone("9999999999")
        )

        // 11. Quotation edit & Purchase edit number/tax-exclusive parity
        val quoteEditReq = com.digitalchopda.shared.network.ApiQuotationRequest(
            contactId = 9L,
            phone = "9876543210",
            name = "Apex Builders",
            docType = "proforma",
            quotationNumber = "PI-0099",
            proformaNumber = "PI-0099",
            shippingGstin = "24CCCCC0000C1Z7",
            shippingLegalName = "Apex Site 2",
            items = listOf(com.digitalchopda.shared.network.ApiQuotationItemRequest(productName = "Cement", quantity = 5.0, rate = 320.0, gstRate = 28.0))
        )
        val encodedQuoteEdit = json.encodeToString(com.digitalchopda.shared.network.ApiQuotationRequest.serializer(), quoteEditReq)
        assertTrue(encodedQuoteEdit.contains("\"quotation_number\":\"PI-0099\""), encodedQuoteEdit)
        assertTrue(encodedQuoteEdit.contains("\"doc_type\":\"proforma\""), encodedQuoteEdit)

        val purEditReq = com.digitalchopda.shared.network.ApiCreatePurchaseRequest(
            contactId = 4L,
            purchaseNumber = "PUR-0088",
            supplierInvoiceNo = "SUP/88",
            purchaseDate = "2026-12-18",
            items = listOf(com.digitalchopda.shared.network.ApiPurchaseItemRequest(productName = "Steel Bar", quantity = 10.0, unitPrice = 500.0, gstRate = 18.0))
        )
        val encodedPurEdit = json.encodeToString(com.digitalchopda.shared.network.ApiCreatePurchaseRequest.serializer(), purEditReq)
        assertTrue(encodedPurEdit.contains("\"purchase_number\":\"PUR-0088\""), encodedPurEdit)
    }

    @Test
    fun syncCoordinator_deduplicatesContactsPullAfterRecentFastSync() {
        com.digitalchopda.shared.core.network.SyncCoordinator.reset()
        val companyId = 42L
        val t0 = 1_700_000_000_000L

        assertEquals(
            false,
            com.digitalchopda.shared.core.network.SyncCoordinator.wasRecentlyFastSynced(companyId, windowMs = 5_000L, nowMs = t0)
        )

        com.digitalchopda.shared.core.network.SyncCoordinator.markFastSynced(companyId, timestampMs = t0)

        // Inside 5s window: skip redundant HTTP contact pull
        assertEquals(
            true,
            com.digitalchopda.shared.core.network.SyncCoordinator.wasRecentlyFastSynced(companyId, windowMs = 5_000L, nowMs = t0 + 2L)
        )
        assertEquals(
            true,
            com.digitalchopda.shared.core.network.SyncCoordinator.wasRecentlyFastSynced(companyId, windowMs = 5_000L, nowMs = t0 + 4_999L)
        )

        // Different company is NOT suppressed
        assertEquals(
            false,
            com.digitalchopda.shared.core.network.SyncCoordinator.wasRecentlyFastSynced(companyId + 1L, windowMs = 5_000L, nowMs = t0 + 500L)
        )

        // After 5s window expires: HTTP contact pull is allowed again
        assertEquals(
            false,
            com.digitalchopda.shared.core.network.SyncCoordinator.wasRecentlyFastSynced(companyId, windowMs = 5_000L, nowMs = t0 + 5_000L)
        )
        com.digitalchopda.shared.core.network.SyncCoordinator.reset()
    }
}
