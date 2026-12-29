package com.digitalchopda.shared

import com.digitalchopda.shared.network.ApiVoiceBillResponse
import com.digitalchopda.shared.network.ApiVoiceBillStatusResponse
import com.digitalchopda.shared.network.ApiVoiceDraftState
import com.digitalchopda.shared.network.ApiVoiceTextRequest
import com.digitalchopda.shared.network.ChopdaHttpClient
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class VoiceBillingContractTest {

    private val json = ChopdaHttpClient.jsonConfig

    @Test
    fun parsesStatusResponseFromBackend() {
        val raw = """
            {"enabled":true,"configured":true,"used_this_month":14,"max_duration_sec":28}
        """.trimIndent()
        val parsed = json.decodeFromString(ApiVoiceBillStatusResponse.serializer(), raw)
        assertTrue(parsed.enabled)
        assertTrue(parsed.configured)
        assertEquals(14, parsed.usedThisMonth)
        assertEquals(28, parsed.maxDurationSec)
    }

    @Test
    fun parsesFullVoiceBillResponseWithCombinedDiscountsAndWarnings() {
        val raw = """
            {
              "success": true,
              "transcript": "2 kg basmati rice 100 na bhav thi, 1 ltr oil 180, oil par 18% GST, bill pe 50 off",
              "detected_language": "gu-IN",
              "language_probability": 0.96,
              "latency_ms": 1420,
              "ops": [{"op":"ADD_ITEM","name":"basmati rice"}],
              "diff_summary": ["+ Basmati Rice (2 KG @ ₹100)", "+ Oil (1 LTR @ ₹180)"],
              "warnings": [
                {
                  "code": "AMBIGUOUS_PRICE_BASIS",
                  "message": "Is ₹100 per KG or total for 2 KG?",
                  "line_no": 1,
                  "spoken_price": 100,
                  "qty": 2,
                  "unit": "KG"
                }
              ],
              "requires_confirm_clear": false,
              "updated_draft": {
                "contact_id": 42,
                "customer_name": "Ramesh Patel",
                "phone": "9876543210",
                "is_walk_in": false,
                "tax_mode": "split",
                "discount_type": "both",
                "discount_mode": "amount",
                "discount_value": 50,
                "discount_amount": 50,
                "is_discount_before_tax": true,
                "payment_status": "paid",
                "payment_method": "upi",
                "paid_amount": 362,
                "auto_round_off": true,
                "items": [
                  {
                    "product_id": 101,
                    "product_name": "Basmati Rice",
                    "quantity": "2",
                    "unit": "KG",
                    "unit_price": "100",
                    "gst_rate": 0,
                    "discount_mode": "percent",
                    "discount_percent": 10,
                    "discount_amount": 20,
                    "price_source": "catalog"
                  },
                  {
                    "product_id": 102,
                    "product_name": "Groundnut Oil",
                    "quantity": "1",
                    "unit": "LTR",
                    "unit_price": "180",
                    "gst_rate": 18,
                    "discount_mode": "percent",
                    "discount_percent": 0,
                    "discount_amount": 0,
                    "price_source": "spoken"
                  }
                ],
                "financials": {
                  "items_subtotal": 380,
                  "item_discounts_total": 20,
                  "discount_amount": 50,
                  "total_discount": 70,
                  "subtotal": 310,
                  "tax_amount": 27.9,
                  "cgst_amount": 13.95,
                  "sgst_amount": 13.95,
                  "igst_amount": 0,
                  "round_off": 0.1,
                  "grand_total": 338
                }
              }
            }
        """.trimIndent()

        val resp = json.decodeFromString(ApiVoiceBillResponse.serializer(), raw)
        assertTrue(resp.success)
        assertEquals("gu-IN", resp.detectedLanguage)
        assertEquals(1420L, resp.latencyMs)
        assertFalse(resp.requiresConfirmClear)
        assertEquals(1, resp.warnings.size)
        assertEquals("AMBIGUOUS_PRICE_BASIS", resp.warnings.first().code)
        assertEquals(100.0, resp.warnings.first().spokenPrice)

        val draft = resp.updatedDraft
        assertNotNull(draft)
        assertEquals(42L, draft.contactId)
        assertEquals("Ramesh Patel", draft.customerName)
        assertEquals("both", draft.discountType)
        assertEquals(2, draft.items.size)
        assertEquals(18.0, draft.items[1].gstRate)
        assertEquals(338.0, draft.financials.grandTotal)
        assertEquals(13.95, draft.financials.cgstAmount)
    }

    @Test
    fun encodesVoiceTextRequestWithSnakeCaseKeys() {
        val req = ApiVoiceTextRequest(
            text = "2 kg sugar 45",
            languageCode = "hi-IN",
            outputScript = "english",
            sttMode = "translit",
            voiceSessionId = "sess-123",
            source = "android_apk",
            draftState = ApiVoiceDraftState(customerName = "Walk-in Customer")
        )
        val encoded = json.encodeToString(ApiVoiceTextRequest.serializer(), req)
        assertTrue(encoded.contains("\"language_code\":\"hi-IN\""))
        assertTrue(encoded.contains("\"output_script\":\"english\""))
        assertTrue(encoded.contains("\"stt_mode\":\"translit\""))
        assertTrue(encoded.contains("\"voice_session_id\":\"sess-123\""))
        assertTrue(encoded.contains("\"draft_state\":"))
    }
}
