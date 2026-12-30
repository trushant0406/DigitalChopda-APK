package com.digitalchopda.shared.core.payment

import com.digitalchopda.shared.ShareLauncher
import com.digitalchopda.shared.core.localization.AppLanguage
import com.digitalchopda.shared.currentEpochMillis
import com.digitalchopda.shared.platformFormatDate
import com.digitalchopda.shared.platformFormatDecimal
import com.digitalchopda.shared.platformUrlEncode
import com.digitalchopda.shared.util.CurrencyFormatter

object UpiPaymentUtils {

    fun urlEncode(s: String): String = platformUrlEncode(s)

    fun buildUpiUri(
        vpa: String,
        firmName: String,
        amount: Double,
        note: String
    ): String {
        val cleanVpa = vpa.trim().ifBlank { "merchant@upi" }
        val encodedFirm = urlEncode(firmName.trim())
        val formattedAmount = platformFormatDecimal(kotlin.math.abs(amount), 2)
        val encodedNote = urlEncode(note.trim())
        return "upi://pay?pa=$cleanVpa&pn=$encodedFirm&am=$formattedAmount&cu=INR&tn=$encodedNote"
    }

    fun buildWhatsAppReminderMessage(
        customerName: String,
        firmName: String,
        amount: Double,
        upiVpa: String,
        invoiceNumber: String? = null,
        language: AppLanguage = AppLanguage.GUJARATI
    ): String {
        val formattedAmount = CurrencyFormatter.format(kotlin.math.abs(amount), includeDecimals = true).removePrefix("₹ ")
        val dateStr = platformFormatDate(currentEpochMillis(), "dd/MM/yyyy")
        val note = if (!invoiceNumber.isNullOrBlank()) "Bill $invoiceNumber" else "Payment to $firmName"
        val trimmedVpa = upiVpa.trim()
        val hasUpi = trimmedVpa.isNotBlank()
        val upiUri = if (hasUpi) buildUpiUri(trimmedVpa, firmName, amount, note) else ""

        return when (language) {
            AppLanguage.GUJARATI -> {
                val billLine = if (!invoiceNumber.isNullOrBlank()) "🧾 બિલ નં: *$invoiceNumber*\n" else ""
                val upiBlock = if (hasUpi) {
                    "\n📲 *સીધું UPI થી ચૂકવવા નીચેની લિંક પર ક્લિક કરો:*\n$upiUri\n\n💳 *UPI ID:* `$trimmedVpa`\n🏦 Google Pay, PhonePe, Paytm, BHIM દ્વારા સ્વીકાર્ય.\n"
                } else ""
                """
                |🙏 *નમસ્તે $customerName*,
                |
                |*$firmName* તરફથી ચુકવણીનું નમ્ર રીમાઇન્ડર:
                |${billLine}📌 બાકી રકમ: *₹$formattedAmount*
                |📅 તારીખ: $dateStr
                |$upiBlock
                |આભાર,
                |*$firmName*
                |_DigitalChopda Sovereign Ledger_
                """.trimMargin()
            }
            AppLanguage.HINDI -> {
                val billLine = if (!invoiceNumber.isNullOrBlank()) "🧾 बिल संख्या: *$invoiceNumber*\n" else ""
                val upiBlock = if (hasUpi) {
                    "\n📲 *सीधे UPI द्वारा भुगतान करने के लिए इस लिंक पर क्लिक करें:*\n$upiUri\n\n💳 *UPI ID:* `$trimmedVpa`\n🏦 Google Pay, PhonePe, Paytm, BHIM सभी UPI ऐप स्वीकार्य हैं।\n"
                } else ""
                """
                |🙏 *नमस्ते $customerName*,
                |
                |*$firmName* की ओर से भुगतान रिमाइंडर:
                |${billLine}📌 बकाया राशि: *₹$formattedAmount*
                |📅 दिनांक: $dateStr
                |$upiBlock
                |धन्यवाद,
                |*$firmName*
                |_DigitalChopda Sovereign Ledger_
                """.trimMargin()
            }
            AppLanguage.MARATHI -> {
                val billLine = if (!invoiceNumber.isNullOrBlank()) "🧾 बिल क्रमांक: *$invoiceNumber*\n" else ""
                val upiBlock = if (hasUpi) {
                    "\n📲 *थेट UPI द्वारे पैसे भरण्यासाठी खालील लिंकवर क्लिक करा:*\n$upiUri\n\n💳 *UPI ID:* `$trimmedVpa`\n🏦 Google Pay, PhonePe, Paytm, BHIM वर स्वीकारार्ह.\n"
                } else ""
                """
                |🙏 *नमस्कार $customerName*,
                |
                |*$firmName* कडून पेमेंट रिमाइंडर:
                |${billLine}📌 थकीत रक्कम: *₹$formattedAmount*
                |📅 दिनांक: $dateStr
                |$upiBlock
                |धन्यवाद,
                |*$firmName*
                |_DigitalChopda Sovereign Ledger_
                """.trimMargin()
            }
            AppLanguage.ENGLISH -> {
                val billLine = if (!invoiceNumber.isNullOrBlank()) "🧾 Invoice: *$invoiceNumber*\n" else ""
                val upiBlock = if (hasUpi) {
                    "\n📲 *Tap to Pay directly via UPI:*\n$upiUri\n\n💳 *UPI ID:* `$trimmedVpa`\n🏦 Accepted on Google Pay, PhonePe, Paytm, BHIM & all UPI apps.\n"
                } else ""
                """
                |🙏 *Hello $customerName*,
                |
                |Payment reminder from *$firmName*:
                |${billLine}📌 Outstanding Balance: *₹$formattedAmount*
                |📅 Date: $dateStr
                |$upiBlock
                |Thank you,
                |*$firmName*
                |_Powered by DigitalChopda_
                """.trimMargin()
            }
        }
    }

    fun launchWhatsApp(
        shareLauncher: ShareLauncher,
        phoneNumber: String,
        message: String
    ): Boolean = shareLauncher.openWhatsApp(phoneNumber, message)
}
