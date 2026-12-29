package com.digitalchopda.shared

import com.digitalchopda.shared.domain.gst.GstAnomalyGuard
import com.digitalchopda.shared.domain.gst.GstAnomalySeverity
import com.digitalchopda.shared.domain.gst.GstGuardLineInput
import com.digitalchopda.shared.network.ApiPartyItemPriceDto
import com.digitalchopda.shared.network.ApiVoiceBillResponse
import com.digitalchopda.shared.network.ApiVoiceDraftItem
import com.digitalchopda.shared.network.ApiVoiceDraftState
import com.digitalchopda.shared.network.ApiVoiceShortcutIntent
import com.digitalchopda.shared.network.ChopdaHttpClient
import com.digitalchopda.shared.presentation.voice.VoiceAppendResultHandoff
import com.digitalchopda.shared.presentation.voice.VoiceDraftHandoff
import com.digitalchopda.shared.presentation.voice.VoiceShortcutHandoff
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class Term5InnovationsContractTest {

    private val json = ChopdaHttpClient.jsonConfig

    @Test
    fun gstGuardDetectsInterStateSplitMismatch() {
        val issues = GstAnomalyGuard.evaluateInvoice(
            companyGstin = "24DDPPK6180J1Z3",
            companyState = "Gujarat",
            partyGstin = "18AADFJ6460G1ZB",
            partyState = "Assam",
            taxMode = "split",
            items = listOf(GstGuardLineInput(name = "Plastic Corner", gstRate = 18.0, hsnCode = "9403", unitPrice = 1.7))
        )
        val igstIssue = issues.firstOrNull { it.id == "tax_mode_igst" }
        assertNotNull(igstIssue)
        assertEquals(GstAnomalySeverity.CRITICAL, igstIssue.severity)
        assertEquals("switch_to_igst", igstIssue.fixType)
    }

    @Test
    fun gstGuardDetectsIntraStateIgstMismatch() {
        val issues = GstAnomalyGuard.evaluateInvoice(
            companyGstin = "24DDPPK6180J1Z3",
            companyState = "Gujarat",
            partyGstin = "24AABCU9603R1ZM",
            partyState = "Gujarat",
            taxMode = "igst",
            items = listOf(GstGuardLineInput(name = "Sheet", gstRate = 18.0, hsnCode = "3920", unitPrice = 100.0))
        )
        val splitIssue = issues.firstOrNull { it.id == "tax_mode_split" }
        assertNotNull(splitIssue)
        assertEquals("switch_to_split", splitIssue.fixType)
    }

    @Test
    fun gstGuardFlagsMissingHsnAndUnusualSlab() {
        val issues = GstAnomalyGuard.evaluateInvoice(
            companyGstin = "24DDPPK6180J1Z3",
            companyState = "Gujarat",
            partyGstin = "24AABCU9603R1ZM",
            partyState = "Gujarat",
            taxMode = "split",
            items = listOf(GstGuardLineInput(name = "Widget", gstRate = 15.0, hsnCode = "", unitPrice = 50.0))
        )
        assertTrue(issues.any { it.id == "non_standard_slab" })
        assertTrue(issues.any { it.id == "missing_hsn_b2b" })
    }

    @Test
    fun gstGuardDetectsSec175BlockedItcHint() {
        val petrolHint = GstAnomalyGuard.checkExpenseItcHint("Petrol refuel highway", 18.0)
        assertNotNull(petrolHint)
        assertEquals("sec_17_5_hint", petrolHint.id)

        val zeroTax = GstAnomalyGuard.checkExpenseItcHint("Petrol refuel", 0.0)
        assertNull(zeroTax)

        val cleanOffice = GstAnomalyGuard.checkExpenseItcHint("Printer paper bundle", 12.0)
        assertNull(cleanOffice)
    }

    @Test
    fun decodesShortcutIntentAndPartyPriceFields() {
        val raw = """
            {
              "success": true,
              "transcript": "Petrol kharch 350 cash",
              "latency_ms": 2,
              "shortcut_intent": {
                "intent": "log_expense",
                "amount": 350,
                "category_hint": "Petrol",
                "payment_method": "cash",
                "notes": "Petrol kharch 350 cash"
              },
              "updated_draft": {
                "items": [
                  {
                    "product_id": 10,
                    "product_name": "Oil",
                    "quantity": "2",
                    "unit": "LTR",
                    "unit_price": "170",
                    "gst_rate": 5,
                    "price_source": "spoken",
                    "party_last_price": 185,
                    "party_last_date": "12-Dec-26",
                    "catalog_price": 180
                  }
                ]
              },
              "warnings": [
                {
                  "code": "PRICE_DRIFT",
                  "message": "Last rate was 185",
                  "line_no": 1,
                  "spoken_price": 170,
                  "party_last_price": 185
                }
              ]
            }
        """.trimIndent()

        val resp = json.decodeFromString(ApiVoiceBillResponse.serializer(), raw)
        assertTrue(resp.success)
        assertEquals("log_expense", resp.shortcutIntent?.intent)
        assertEquals(350.0, resp.shortcutIntent?.amount)
        assertEquals(185.0, resp.updatedDraft?.items?.first()?.partyLastPrice)
        assertEquals("12-Dec-26", resp.updatedDraft?.items?.first()?.partyLastDate)
        assertEquals(185.0, resp.warnings.first().partyLastPrice)

        val ppJson = """{"product_id":241,"product_name":"PLASTIC CORNER","last_price":1.7,"last_date":"29-Dec-26","default_price":1.7,"unit":"PCS"}"""
        val pp = json.decodeFromString(ApiPartyItemPriceDto.serializer(), ppJson)
        assertEquals(241L, pp.productId)
        assertEquals(1.7, pp.lastPrice)
    }

    @Test
    fun handoffsAreSingleShot() {
        val draft = ApiVoiceDraftState(items = listOf(ApiVoiceDraftItem(productName = "Sugar", quantity = "2", unitPrice = "45")))
        VoiceDraftHandoff.put(draft, note = "Append", appendMode = true)
        val got = VoiceDraftHandoff.consume()
        assertNotNull(got)
        assertTrue(got.third)
        assertNull(VoiceDraftHandoff.consume())

        VoiceAppendResultHandoff.put(draft)
        assertNotNull(VoiceAppendResultHandoff.consume())
        assertNull(VoiceAppendResultHandoff.consume())

        VoiceShortcutHandoff.put(ApiVoiceShortcutIntent(intent = "log_expense", amount = 250.0))
        assertNull(VoiceShortcutHandoff.consume("khata_payment_in"))
        assertEquals(250.0, VoiceShortcutHandoff.consume("log_expense")?.amount)
        assertNull(VoiceShortcutHandoff.consume("log_expense"))
    }
}
