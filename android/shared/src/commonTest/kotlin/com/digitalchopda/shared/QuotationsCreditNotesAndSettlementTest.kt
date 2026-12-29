package com.digitalchopda.shared

import com.digitalchopda.shared.core.document.DocumentItemParser
import com.digitalchopda.shared.domain.model.LineItem
import com.digitalchopda.shared.domain.model.Product
import com.digitalchopda.shared.domain.model.buildReturnItemQuotas
import com.digitalchopda.shared.domain.usecase.CreateInvoiceUseCase
import com.digitalchopda.shared.network.ApiOrderDto
import com.digitalchopda.shared.network.ApiReturnableItemsResponse
import com.digitalchopda.shared.network.ChopdaHttpClient
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * End-to-end tax engine tests covering intra-state CGST+SGST vs inter-state IGST,
 * bill-level pre-tax discounts, tax-inclusive parity, and auto round-off.
 */
class QuotationsCreditNotesAndSettlementTest {
    private val useCase = CreateInvoiceUseCase()

    @Test
    fun intraState_splitsGstEquallyBetweenCgstAndSgst() {
        val items = listOf(
            LineItem(title = "Item A", unitPrice = 500.0, quantity = 1.0, gstRatePercent = 18.0),
            LineItem(title = "Item B", unitPrice = 10.0, quantity = 3.0, gstRatePercent = 18.0)
        )
        val res = useCase.calculateTaxes(items = items, isInterState = false, autoRoundOff = true)
        // Exact live QA-25 proof from Pixel 8 Pro screenshot 08_invoice_detail.png!
        assertEquals(530.00, res.subtotal, 0.001)
        assertEquals(47.70, res.cgst, 0.001)
        assertEquals(47.70, res.sgst, 0.001)
        assertEquals(0.00, res.igst, 0.001)
        assertEquals(-0.40, res.roundOff, 0.001)
        assertEquals(625.00, res.grandTotal, 0.001)
    }

    @Test
    fun interState_assignsFullTaxToIgstWithZeroCgstSgst() {
        val items = listOf(
            LineItem(title = "Steel Sheet", unitPrice = 1000.0, quantity = 2.0, gstRatePercent = 18.0)
        )
        val res = useCase.calculateTaxes(items = items, isInterState = true, autoRoundOff = false)
        assertEquals(2000.00, res.subtotal, 0.001)
        assertEquals(0.00, res.cgst, 0.001)
        assertEquals(0.00, res.sgst, 0.001)
        assertEquals(360.00, res.igst, 0.001)
        assertEquals(0.00, res.roundOff, 0.001)
        assertEquals(2360.00, res.grandTotal, 0.001)
    }

    @Test
    fun billLevelPreTaxPercentDiscount_reducesTaxableBaseAndGstProportionally() {
        val items = listOf(
            LineItem(title = "Product", unitPrice = 1000.0, quantity = 1.0, gstRatePercent = 18.0)
        )
        val res = useCase.calculateTaxes(
            items = items,
            isInterState = false,
            autoRoundOff = false,
            discountType = "entity_level",
            discountMode = "percent",
            discountValue = 10.0,
            isDiscountBeforeTax = true
        )
        assertEquals(100.00, res.orderDiscountAmount, 0.001)
        assertEquals(900.00, res.subtotal, 0.001)
        assertEquals(81.00, res.cgst, 0.001)
        assertEquals(81.00, res.sgst, 0.001)
        assertEquals(1062.00, res.grandTotal, 0.001)
    }

    @Test
    fun taxInclusiveBulkLine_matchesLineItemForwardMathWithZeroDrift() {
        val line = LineItem(
            title = "MRP Item",
            unitPrice = 100.0,
            quantity = 500.0,
            gstRatePercent = 18.0,
            isTaxIncluded = true
        )
        val res = useCase.calculateTaxes(items = listOf(line), isInterState = true, autoRoundOff = false)
        assertEquals(line.subtotal, res.subtotal, 0.001)
        assertEquals(line.gstAmount, res.igst, 0.001)
        assertEquals(line.total, res.grandTotal, 0.001)
    }

    @Test
    fun liteOrderSummary_doesNotPullCatalogGstWhenCatalogFallbackDisabled() {
        val catalog = listOf(
            Product(
                id = 2999L,
                companyId = 422L,
                name = "CHAOSQA_Item",
                defaultPrice = 500.0,
                gstRate = 18.0
            )
        )
        val items = DocumentItemParser.parseLineItems(
            itemsJson = "",
            itemsSummary = "CHAOSQA_Item ×2",
            defaultSubtotal = 800.0,
            catalogProducts = catalog,
            allowCatalogFallback = false
        )
        assertEquals(1, items.size)
        assertEquals("CHAOSQA_Item", items[0].title)
        assertEquals(2.0, items[0].quantity, 0.001)
        assertEquals(400.0, items[0].unitPrice, 0.001)
        assertEquals(0.0, items[0].gstRatePercent, 0.001)
    }

    @Test
    fun jsonOrderItemWithZeroOrNullGst_preservesZeroGst() {
        val raw = """[{"product_name":"CHAOSQA_Item","quantity":2,"unit_price":400,"gst_rate":0},{"product_name":"Exempt Item","quantity":1,"unit_price":200,"gst_rate":null}]"""
        val items = DocumentItemParser.parseLineItems(
            itemsJson = raw,
            allowCatalogFallback = false
        )
        assertEquals(2, items.size)
        assertEquals(0.0, items[0].gstRatePercent, 0.001)
        assertEquals(0.0, items[1].gstRatePercent, 0.001)
    }

    @Test
    fun qo4ReturnableItemsAndFastSync_preserveInvoiceZeroGst() {
        val returnableJson = """{"is_fully_returned":false,"total_billed_qty":2,"total_returned_qty":1,"items":[{"id":131592,"order_id":69091,"product_name":"CHAOSQA_Item","quantity":1,"unit_price":400,"gst_rate":0,"billed_quantity":2,"already_returned_quantity":1,"remaining_returnable_quantity":1}]}"""
        val returnable = ChopdaHttpClient.jsonConfig.decodeFromString<ApiReturnableItemsResponse>(returnableJson)
        assertEquals(1, returnable.items.size)
        assertEquals(0.0, returnable.items[0].gstRate ?: -1.0, 0.001)
        assertEquals(400.0, returnable.items[0].unitPrice, 0.001)
        assertEquals(1.0, returnable.items[0].remainingReturnableQuantity ?: -1.0, 0.001)

        val fastSyncOrderJson = """{"id":69091,"business_id":422,"order_number":"ORD-69091","invoice_number":"QO-4","payment_status":"paid","grand_total":"800.00","items":[{"id":131592,"order_id":69091,"product_name":"CHAOSQA_Item","quantity":"2","unit_price":"400","gst_rate":"0"}]}"""
        val orderDto = ChopdaHttpClient.jsonConfig.decodeFromString<ApiOrderDto>(fastSyncOrderJson)
        assertEquals(1, orderDto.items?.size)
        assertEquals(0.0, orderDto.items?.first()?.gstRate ?: -1.0, 0.001)

        val quotas = buildReturnItemQuotas(
            billedItems = listOf(LineItem(title = "CHAOSQA_Item", unitPrice = 400.0, quantity = 2.0, gstRatePercent = 0.0)),
            alreadyReturnedByName = mapOf("chaosqa_item" to 1.0)
        )
        assertEquals(0.0, quotas[0].gstRatePercent, 0.001)
        assertEquals(1.0, quotas[0].remainingQuantity, 0.001)
    }
}
