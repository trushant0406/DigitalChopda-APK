package com.digitalchopda.shared

import com.digitalchopda.shared.domain.model.LineItem
import com.digitalchopda.shared.domain.usecase.CreateInvoiceUseCase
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
}
