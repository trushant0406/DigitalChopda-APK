package com.digitalchopda.shared

import com.digitalchopda.shared.domain.model.LineItem
import com.digitalchopda.shared.util.CurrencyFormatter
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Exhaustive unit tests for LineItem GST pricing, tax-inclusive/exclusive math,
 * discountMode precedence, boundary values, and compact INR formatting.
 * Guards against regressions of BUG-P1-04 and BUG-P2-11.
 */
class GstLineItemMathAndPricingTest {

    @Test
    fun taxInclusive_100At18PctQty500_usesForward4DecBaseUnitPrice() {
        val item = LineItem(
            title = "Tax Inclusive Bulk Item",
            unitPrice = 100.0,
            quantity = 500.0,
            gstRatePercent = 18.0,
            isTaxIncluded = true
        )
        // baseUnitPrice = round4(100 / 1.18) = 84.7458
        // grossTaxable  = r2(84.7458 * 500) = 42372.90 (matches backend taxEngine.js & CreateInvoiceUseCase)
        assertEquals(84.7458, item.baseUnitPrice, 0.0001)
        assertEquals(42372.90, item.subtotal, 0.001)
        assertEquals(7627.12, item.gstAmount, 0.001)
        assertEquals(50000.02, item.total, 0.001)
    }

    @Test
    fun taxExclusive_standard18PctGst_computesExactSubtotalTaxAndTotal() {
        val item = LineItem(
            title = "Steel Rod",
            unitPrice = 500.0,
            quantity = 2.0,
            gstRatePercent = 18.0,
            isTaxIncluded = false
        )
        assertEquals(500.0, item.baseUnitPrice, 0.0001)
        assertEquals(1000.0, item.subtotal, 0.001)
        assertEquals(180.0, item.gstAmount, 0.001)
        assertEquals(1180.0, item.total, 0.001)
    }

    @Test
    fun discountMode_percent_ignoresStaleNonZeroDiscountAmount() {
        val item = LineItem(
            title = "Mode Switch Item",
            unitPrice = 1000.0,
            quantity = 1.0,
            gstRatePercent = 18.0,
            isTaxIncluded = false,
            discountPercent = 10.0,
            discountAmount = 250.0, // stale amount left over from switching mode
            discountMode = "percent"
        )
        // Must apply 10% (₹100), NOT stale ₹250
        assertEquals(100.0, item.discountValue, 0.001)
        assertEquals(900.0, item.subtotal, 0.001)
        assertEquals(162.0, item.gstAmount, 0.001)
        assertEquals(1062.0, item.total, 0.001)
    }

    @Test
    fun discountMode_amount_appliesRupeeDiscountPreTaxForInclusiveItem() {
        val item = LineItem(
            title = "Inclusive Discount Item",
            unitPrice = 118.0,
            quantity = 1.0,
            gstRatePercent = 18.0,
            isTaxIncluded = true,
            discountPercent = 50.0, // ignored because explicit mode is "amount"
            discountAmount = 11.80, // ₹11.80 incl. GST = ₹10.00 pre-tax
            discountMode = "amount"
        )
        assertEquals(100.0, item.baseUnitPrice, 0.0001)
        assertEquals(10.0, item.discountValue, 0.001)
        assertEquals(90.0, item.subtotal, 0.001)
        assertEquals(16.20, item.gstAmount, 0.001)
        assertEquals(106.20, item.total, 0.001)
    }

    @Test
    fun boundary_100PercentDiscount_producesZeroSubtotalTaxAndTotal() {
        val item = LineItem(
            title = "Free Sample",
            unitPrice = 500.0,
            quantity = 3.0,
            gstRatePercent = 18.0,
            discountPercent = 100.0,
            discountMode = "percent"
        )
        assertEquals(1500.0, item.discountValue, 0.001)
        assertEquals(0.0, item.subtotal, 0.001)
        assertEquals(0.0, item.gstAmount, 0.001)
        assertEquals(0.0, item.total, 0.001)
    }

    @Test
    fun boundary_zeroPriceInvoiceLine_producesZeroesWithoutNaN() {
        val item = LineItem(
            title = "Complimentary",
            unitPrice = 0.0,
            quantity = 5.0,
            gstRatePercent = 18.0,
            isTaxIncluded = true
        )
        assertEquals(0.0, item.baseUnitPrice, 0.0001)
        assertEquals(0.0, item.subtotal, 0.001)
        assertEquals(0.0, item.gstAmount, 0.001)
        assertEquals(0.0, item.total, 0.001)
    }

    @Test
    fun boundary_decimalQuantity_roundsConsistentlyAt2Decimals() {
        val item = LineItem(
            title = "Fabric Meters",
            unitPrice = 249.50,
            quantity = 1.375,
            gstRatePercent = 5.0,
            isTaxIncluded = false
        )
        // 249.50 * 1.375 = 343.0625 -> r2 = 343.06; gst = r2(343.06 * 0.05) = 17.15
        assertEquals(343.06, item.subtotal, 0.001)
        assertEquals(17.15, item.gstAmount, 0.001)
        assertEquals(360.21, item.total, 0.001)
    }

    @Test
    fun compactInrFormatting_handlesMultiCroreValuesWithoutTruncation() {
        val recv = CurrencyFormatter.formatCompactINR(384856273.0)
        val pay = CurrencyFormatter.formatCompactINR(28603080000.0)
        assertEquals("₹ 38,48,56,273", recv)
        assertEquals("₹ 28,60,30,80,000", pay)
    }
}
