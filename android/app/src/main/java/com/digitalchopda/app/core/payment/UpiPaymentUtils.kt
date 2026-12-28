package com.digitalchopda.app.core.payment

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.digitalchopda.shared.core.localization.AppLanguage
import com.digitalchopda.shared.core.payment.UpiPaymentUtils as CanonicalUpiPaymentUtils
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

/**
 * Android QR raster utility + compatibility delegate to canonical
 * [com.digitalchopda.shared.core.payment.UpiPaymentUtils].
 */
object UpiPaymentUtils {

    fun urlEncode(s: String): String = CanonicalUpiPaymentUtils.urlEncode(s)

    fun buildUpiUri(
        vpa: String,
        firmName: String,
        amount: Double,
        note: String
    ): String = CanonicalUpiPaymentUtils.buildUpiUri(vpa, firmName, amount, note)

    /**
     * Generates a 2D ZXing BitMatrix for thermal receipt printing.
     * Uses minimal margin (1) and Error Correction Level M for clear optical scanning on thermal paper.
     */
    fun generateQrBitMatrix(content: String, size: Int): BitMatrix? {
        return try {
            val hints = mapOf(
                EncodeHintType.MARGIN to 1,
                EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M
            )
            QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, size, size, hints)
        } catch (_: Exception) {
            null
        }
    }

    fun buildWhatsAppReminderMessage(
        customerName: String,
        firmName: String,
        amount: Double,
        upiVpa: String,
        invoiceNumber: String? = null,
        language: AppLanguage = AppLanguage.GUJARATI
    ): String = CanonicalUpiPaymentUtils.buildWhatsAppReminderMessage(
        customerName = customerName,
        firmName = firmName,
        amount = amount,
        upiVpa = upiVpa,
        invoiceNumber = invoiceNumber,
        language = language
    )

    private val NON_DIGIT_REGEX = Regex("[^0-9]")

    fun launchWhatsApp(
        context: Context,
        phoneNumber: String,
        message: String
    ) {
        val cleanDigits = phoneNumber.replace(NON_DIGIT_REGEX, "").trimStart('0')
        val formattedPhone = when {
            cleanDigits == "9999999999" -> ""
            cleanDigits.length == 10 -> "91$cleanDigits"
            cleanDigits.length > 10 -> cleanDigits
            else -> ""
        }
        val encodedMessage = urlEncode(message)
        val uri = Uri.parse(
            if (formattedPhone.isNotBlank()) "https://api.whatsapp.com/send?phone=$formattedPhone&text=$encodedMessage"
            else "https://api.whatsapp.com/send?text=$encodedMessage"
        )
        val packages = listOf("com.whatsapp", "com.whatsapp.w4b", null)
        for (pkg in packages) {
            try {
                val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    if (pkg != null) setPackage(pkg)
                }
                context.startActivity(intent)
                return
            } catch (_: Exception) {
            }
        }
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("DigitalChopda Payment Reminder", message))
        Toast.makeText(context, "WhatsApp not installed. Reminder copied to clipboard!", Toast.LENGTH_LONG).show()
    }
}
