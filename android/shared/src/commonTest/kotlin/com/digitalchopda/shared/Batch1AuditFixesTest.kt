package com.digitalchopda.shared

import com.digitalchopda.shared.core.localization.AppLanguage
import com.digitalchopda.shared.core.payment.UpiPaymentUtils
import com.digitalchopda.shared.network.ApiPaymentDto
import com.digitalchopda.shared.network.ChopdaHttpClient
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class Batch1AuditFixesTest {

    @Test
    fun whatsappReminderOmitsUpiLinkWhenVpaIsBlank() {
        for (lang in AppLanguage.entries) {
            val msgBlank = UpiPaymentUtils.buildWhatsAppReminderMessage(
                customerName = "Ramesh Traders",
                firmName = "Shree Ganesh",
                amount = 1500.50,
                upiVpa = "   ",
                invoiceNumber = "INV-101",
                language = lang
            )
            assertFalse(msgBlank.contains("merchant@upi", ignoreCase = true), "Blank VPA leaked merchant@upi for $lang")
            assertFalse(msgBlank.contains("upi://pay", ignoreCase = true), "Blank VPA emitted upi://pay for $lang")
            assertTrue(msgBlank.contains("INV-101"))
        }
    }

    @Test
    fun whatsappReminderIncludesUpiLinkWhenVpaIsConfigured() {
        val msg = UpiPaymentUtils.buildWhatsAppReminderMessage(
            customerName = "Ramesh Traders",
            firmName = "Shree Ganesh",
            amount = 1500.50,
            upiVpa = "ganesh@okaxis",
            invoiceNumber = "INV-101",
            language = AppLanguage.ENGLISH
        )
        assertTrue(msg.contains("upi://pay?pa=ganesh@okaxis"))
        assertTrue(msg.contains("ganesh@okaxis"))
    }

    @Test
    fun apiPaymentDtoDeserializesMigration35_36Fields() {
        val raw = """
            {
              "id": 99,
              "amount": 2500.0,
              "direction": "in",
              "payment_mode": "upi",
              "reference_no": "UTR123456",
              "treasury_account_id": 7,
              "tds_amount": 25.0,
              "unallocated_amount": 500.0,
              "paid_at": "2026-12-26T10:00:00Z"
            }
        """.trimIndent()
        val dto = ChopdaHttpClient.jsonConfig.decodeFromString(ApiPaymentDto.serializer(), raw)
        assertEquals(99L, dto.id)
        assertEquals("UTR123456", dto.referenceNo)
        assertEquals(7L, dto.treasuryAccountId)
        assertEquals(25.0, dto.tdsAmount)
        assertEquals(500.0, dto.unallocatedAmount)
        assertEquals("2026-12-26T10:00:00Z", dto.paidAt)
    }
}
