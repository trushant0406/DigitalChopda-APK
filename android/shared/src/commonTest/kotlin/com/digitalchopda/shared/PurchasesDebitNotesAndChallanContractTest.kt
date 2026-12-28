package com.digitalchopda.shared

import com.digitalchopda.shared.network.ApiDebitNoteDto
import com.digitalchopda.shared.network.ApiDeliveryChallanDto
import com.digitalchopda.shared.network.ApiPurchaseDto
import com.digitalchopda.shared.network.ApiPurchaseItemDto
import com.digitalchopda.shared.network.ChopdaHttpClient
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

/**
 * Contract & JSON alias tests for Purchases, Debit Notes, and Delivery Challans.
 */
class PurchasesDebitNotesAndChallanContractTest {
    private val json = ChopdaHttpClient.jsonConfig

    @Test
    fun apiPurchaseDto_decodesPurchaseWithProductIdAndSupplierMeta() {
        val raw = """
            {
              "id": 401,
              "business_id": 37,
              "contact_id": 12,
              "supplier_name": "Shree Traders",
              "purchase_number": "PUR-2026-001",
              "payment_status": "partially_paid",
              "paid_amount": 500.0,
              "subtotal": 1000.0,
              "tax_amount": 180.0,
              "total_amount": 1180.0,
              "godown_id": 3,
              "items": [
                {
                  "id": 1,
                  "purchase_id": 401,
                  "product_id": 99,
                  "product_name": "Cotton Yarn",
                  "quantity": 10.0,
                  "unit_price": 100.0,
                  "gst_rate": 18.0,
                  "hsn_code": "5205",
                  "total_amount": 1180.0
                }
              ]
            }
        """.trimIndent()
        val dto = json.decodeFromString(ApiPurchaseDto.serializer(), raw)
        assertEquals("PUR-2026-001", dto.purchaseNumber)
        assertEquals(3L, dto.godownId)
        assertEquals(1, dto.items.size)
        assertEquals(99L, dto.items[0].productId)
        assertEquals("5205", dto.items[0].hsnCode)

        val itemRoundTrip = json.decodeFromString(
            ApiPurchaseItemDto.serializer(),
            json.encodeToString(ApiPurchaseItemDto.serializer(), dto.items[0])
        )
        assertEquals(dto.items[0], itemRoundTrip)
    }

    @Test
    fun apiDebitNoteDto_decodesLegacyAndCanonicalAliases() {
        val raw = """
            {
              "id": 55,
              "supplier_id": 19,
              "original_purchase_number": "PUR-0012",
              "debit_note_number": "DN-0055",
              "subtotal": 500.0,
              "tax_amount": 90.0,
              "total_amount": 590.0,
              "balance_remaining": 200.0,
              "status": "issued"
            }
        """.trimIndent()
        val dto = json.decodeFromString(ApiDebitNoteDto.serializer(), raw)
        assertEquals(19L, dto.supplierId)
        assertEquals("PUR-0012", dto.originalPurchaseNumber)
        assertEquals("DN-0055", dto.debitNoteNumber)
        assertEquals(200.0, dto.balanceRemaining, 0.001)
    }

    @Test
    fun apiDeliveryChallanDto_decodesRecipientAndEwayAliases() {
        val raw = """
            {
              "id": 88,
              "challan_number": "DC-0088",
              "recipient_name": "Gujarat Logistics",
              "recipient_phone": "9876543210",
              "eway_bill_number": "EWB123456789012",
              "vehicle_number": "GJ01AB1234",
              "total_quantity": 25.5,
              "status": "dispatched"
            }
        """.trimIndent()
        val dto = json.decodeFromString(ApiDeliveryChallanDto.serializer(), raw)
        assertEquals("DC-0088", dto.challanNumber)
        assertEquals("Gujarat Logistics", dto.customerName)
        assertEquals("9876543210", dto.customerPhone)
        assertEquals("EWB123456789012", dto.ewayBillNo)
        assertNotNull(dto.vehicleNumber)
        assertEquals(25.5, dto.totalQuantity ?: 0.0, 0.001)
    }
}
