package com.digitalchopda.shared

import com.digitalchopda.shared.domain.model.LineItem
import com.digitalchopda.shared.network.ApiBusinessDto
import com.digitalchopda.shared.network.ApiCreditNoteDto
import com.digitalchopda.shared.network.ApiPaymentAllocationDto
import com.digitalchopda.shared.network.ApiPaymentDto
import com.digitalchopda.shared.network.ChopdaHttpClient
import kotlinx.serialization.builtins.ListSerializer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Contract & serialization tests matching live backend FastSync/backfill JSON shapes.
 * Guards against regressions of BUG-P1-01, BUG-P1-06, BUG-P1-07, and BUG-P1-08.
 */
class SyncDtoContractAndSerializationTest {
    private val json = ChopdaHttpClient.jsonConfig

    @Test
    fun lineItem_itemsJsonRoundTrip_preservesAllTaxAndDiscountFields() {
        val original = listOf(
            LineItem(
                itemId = 10L,
                sku = "SKU-100",
                title = "Cotton Saree",
                unitPrice = 1180.0,
                quantity = 2.5,
                gstRatePercent = 18.0,
                isTaxIncluded = true,
                discountPercent = 5.0,
                discountAmount = 0.0,
                discountMode = "percent",
                unit = "PCS",
                productId = 42L,
                description = "Premium weave"
            )
        )
        val encoded = json.encodeToString(ListSerializer(LineItem.serializer()), original)
        val decoded = json.decodeFromString(ListSerializer(LineItem.serializer()), encoded)
        assertEquals(original, decoded)
    }

    @Test
    fun apiPaymentDto_decodesBackfillAndFastSyncAllocations() {
        val raw = """
            {
              "id": 68921,
              "business_id": 1,
              "amount": 1500.0,
              "direction": "in",
              "payment_mode": "upi",
              "receipt_number": "REC-0099",
              "allocations": [
                {
                  "id": 11,
                  "payment_id": 68921,
                  "document_type": "order",
                  "order_id": 501,
                  "invoice_number": "INV-2026-001",
                  "allocated_amount": 1500.0,
                  "discount_amount": 0.0,
                  "tds_amount": 0.0,
                  "total_settled_amount": 1500.0,
                  "allocated_at": "2026-12-23T10:00:00.000Z"
                }
              ]
            }
        """.trimIndent()
        val dto = json.decodeFromString(ApiPaymentDto.serializer(), raw)
        val allocs = dto.allocations
        assertNotNull(allocs)
        assertEquals(1, allocs.size)
        assertEquals("INV-2026-001", allocs[0].invoiceNumber)
        assertEquals(1500.0, allocs[0].allocatedAmount ?: 0.0, 0.001)

        // Round-trip serialized JSON stored in Room allocationsJson
        val serialized = json.encodeToString(ListSerializer(ApiPaymentAllocationDto.serializer()), allocs)
        assertTrue(serialized.contains("INV-2026-001"))
    }

    @Test
    fun apiPaymentDto_distinguishesEmptyAllocationsArrayFromOmittedField() {
        val omitted = json.decodeFromString(ApiPaymentDto.serializer(), """{"id":1,"amount":100.0}""")
        val empty = json.decodeFromString(ApiPaymentDto.serializer(), """{"id":2,"amount":100.0,"allocations":[]}""")
        assertNull(omitted.allocations)
        assertNotNull(empty.allocations)
        assertTrue(empty.allocations!!.isEmpty())
    }

    @Test
    fun apiCreditNoteDto_decodesMigration094DiscountFields() {
        val raw = """
            {
              "id": 77,
              "credit_note_number": "CN-0077",
              "subtotal": 1000.0,
              "tax_amount": 162.0,
              "total_amount": 1062.0,
              "discount_type": "bill",
              "discount_mode": "percent",
              "discount_value": 10.0,
              "discount_amount": 100.0,
              "is_discount_before_tax": true
            }
        """.trimIndent()
        val dto = json.decodeFromString(ApiCreditNoteDto.serializer(), raw)
        assertEquals("bill", dto.discountType)
        assertEquals("percent", dto.discountMode)
        assertEquals(10.0, dto.discountValue ?: 0.0, 0.001)
        assertEquals(100.0, dto.discountAmount ?: 0.0, 0.001)
        assertEquals(true, dto.isDiscountBeforeTax)
    }

    @Test
    fun apiBusinessDto_decodesIsSuspendedFlag() {
        val active = json.decodeFromString(ApiBusinessDto.serializer(), """{"id":1,"name":"Shop A","is_suspended":false}""")
        val suspended = json.decodeFromString(ApiBusinessDto.serializer(), """{"id":2,"name":"Shop B","is_suspended":true}""")
        assertEquals(false, active.isSuspended)
        assertEquals(true, suspended.isSuspended)
    }
}
