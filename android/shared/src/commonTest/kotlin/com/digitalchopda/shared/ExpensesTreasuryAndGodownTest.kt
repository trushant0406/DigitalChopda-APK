package com.digitalchopda.shared

import com.digitalchopda.shared.network.ApiExpenseDto
import com.digitalchopda.shared.network.ApiGodownDto
import com.digitalchopda.shared.network.ApiTreasuryAccountDto
import com.digitalchopda.shared.network.ChopdaHttpClient
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Contract & round-trip serialization tests for Expenses, Treasury, and Godowns.
 */
class ExpensesTreasuryAndGodownTest {
    private val json = ChopdaHttpClient.jsonConfig

    @Test
    fun apiExpenseDto_roundTripsGstAndItcEligibility() {
        val raw = """
            {
              "id": 7,
              "category_id": 2,
              "category_name": "Office Rent",
              "amount": 15000.0,
              "payment_mode": "bank",
              "treasury_account_id": 4,
              "tax_rate": 18.0,
              "gst_amount": 2700.0,
              "hsn_code": "997212",
              "itc_eligibility": "eligible",
              "expense_date": "2026-12-20"
            }
        """.trimIndent()
        val dto = json.decodeFromString(ApiExpenseDto.serializer(), raw)
        assertEquals("Office Rent", dto.categoryName)
        assertEquals(2700.0, dto.gstAmount, 0.001)
        assertEquals("eligible", dto.itcEligibility)
        assertEquals(4L, dto.treasuryAccountId)

        val roundTrip = json.decodeFromString(
            ApiExpenseDto.serializer(),
            json.encodeToString(ApiExpenseDto.serializer(), dto)
        )
        assertEquals(dto, roundTrip)
    }

    @Test
    fun apiTreasuryAccountDto_decodesOpeningAndCurrentBalance() {
        val raw = """
            {
              "id": 4,
              "account_name": "HDFC Current",
              "account_type": "bank",
              "bank_ifsc": "HDFC0001234",
              "opening_balance": 50000.0,
              "current_balance": 125430.50,
              "is_default": true
            }
        """.trimIndent()
        val dto = json.decodeFromString(ApiTreasuryAccountDto.serializer(), raw)
        assertEquals("HDFC Current", dto.accountName)
        assertEquals(125430.50, dto.currentBalance, 0.001)
        assertTrue(dto.isDefault)
    }

    @Test
    fun apiGodownDto_decodesStockValuationMetrics() {
        val raw = """
            {
              "id": 1,
              "name": "Main Warehouse",
              "code": "WH-01",
              "city": "Ahmedabad",
              "is_default": true,
              "is_active": true,
              "distinct_products": 42,
              "total_stock_quantity": 1500.5,
              "cost_valuation": 450000.0,
              "retail_valuation": 620000.0
            }
        """.trimIndent()
        val dto = json.decodeFromString(ApiGodownDto.serializer(), raw)
        assertEquals("Main Warehouse", dto.name)
        assertEquals(42, dto.distinctProducts)
        assertEquals(1500.5, dto.totalStockQuantity, 0.001)
        assertEquals(620000.0, dto.retailValuation, 0.001)
    }
}
