package com.digitalchopda.shared

import com.digitalchopda.shared.network.ApiAiScanResponse
import com.digitalchopda.shared.network.ChopdaHttpClient
import com.digitalchopda.shared.presentation.scan.ScanDocMode
import com.digitalchopda.shared.presentation.voice.VoiceDraftHandoff
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AiScanContractTest {
    private val json = ChopdaHttpClient.jsonConfig

    @Test
    fun parsesSalesBillWithMathAuditAndVoiceDraft() {
        val raw = """
            {
              "success": true,
              "mode": "sales_bill",
              "pages_scanned": 2,
              "model_used": "gemini-3.1-flash-lite",
              "latency_ms": 2150,
              "overall_confidence": 92,
              "party": { "matched_contact_id": 41, "name": "Patel Kirana", "phone": "9825012345", "gstin": "24AABCU9603R1ZM", "gstin_valid": true, "match_type": "phone" },
              "items": [
                { "line_no": 1, "product_id": 7, "product_name": "Basmati Rice 5kg", "scanned_name": "Basmati 5kg", "quantity": 2, "unit": "BAG", "unit_price": 450, "gst_rate": 5, "confidence": 94, "price_hint": "+8% vs catalog ₹415" }
              ],
              "financials": { "subtotal": 900, "tax_amount": 45, "cgst_amount": 22.5, "sgst_amount": 22.5, "igst_amount": 0, "grand_total": 945 },
              "math_audit": { "computed_total": 945, "printed_total": 945, "delta": 0, "is_balanced": true },
              "voice_draft": { "customer_name": "Patel Kirana", "phone": "9825012345", "items": [{ "product_name": "Basmati Rice 5kg", "quantity": "2", "unit": "BAG", "unit_price": "450", "gst_rate": 5 }] }
            }
        """.trimIndent()

        val parsed = json.decodeFromString(ApiAiScanResponse.serializer(), raw)
        assertTrue(parsed.success)
        assertEquals(2, parsed.pagesScanned)
        assertEquals(41L, parsed.party?.matchedContactId)
        assertEquals(1, parsed.items.size)
        assertEquals("+8% vs catalog ₹415", parsed.items.first().priceHint)
        assertTrue(parsed.mathAudit?.isBalanced == true)
        assertNotNull(parsed.voiceDraft)

        VoiceDraftHandoff.put(parsed.voiceDraft!!, "from test")
        val consumed = VoiceDraftHandoff.consume()
        assertNotNull(consumed)
        assertEquals("Patel Kirana", consumed.first.customerName)
        assertNull(VoiceDraftHandoff.consume())
    }

    @Test
    fun parsesExpenseReceiptWithItcAndCategories() {
        val raw = """
            {
              "success": true,
              "mode": "expense",
              "overall_confidence": 89,
              "expense": {
                "vendor_name": "Indian Oil Pump",
                "amount": 1850,
                "payment_mode": "upi",
                "suggested_category_id": 5,
                "suggested_category_name": "Fuel & Transport",
                "itc_eligibility": "ineligible_17_5"
              },
              "categories": [{ "id": 5, "name": "Fuel & Transport", "type": "indirect" }]
            }
        """.trimIndent()

        val parsed = json.decodeFromString(ApiAiScanResponse.serializer(), raw)
        assertEquals(ScanDocMode.EXPENSE, ScanDocMode.fromApiMode(parsed.mode))
        assertEquals(1850.0, parsed.expense?.amount)
        assertEquals("ineligible_17_5", parsed.expense?.itcEligibility)
        assertEquals(5L, parsed.categories.first().id)
    }

    @Test
    fun parsesCatalogPriceDiffFlags() {
        val raw = """
            {
              "success": true,
              "mode": "catalog",
              "new_count": 1,
              "existing_count": 1,
              "catalog_items": [
                { "line_no": 1, "name": "Fortune Besan 500g", "default_price": 65, "purchase_price": 52, "gst_rate": 5, "already_exists": false, "confidence": 91 },
                { "line_no": 2, "name": "Tata Salt 1kg", "default_price": 28, "existing_default_price": 25, "price_diff_pct": 12.0, "already_exists": true, "confidence": 88 }
              ]
            }
        """.trimIndent()

        val parsed = json.decodeFromString(ApiAiScanResponse.serializer(), raw)
        assertEquals(1, parsed.newCount)
        assertEquals(1, parsed.existingCount)
        assertFalse(parsed.catalogItems[0].alreadyExists)
        assertEquals(12.0, parsed.catalogItems[1].priceDiffPct)
    }
}
