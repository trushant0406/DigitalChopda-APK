package com.digitalchopda.shared.core.printer

import com.digitalchopda.shared.domain.model.Company
import com.digitalchopda.shared.domain.model.Invoice
import com.digitalchopda.shared.domain.model.formatQuantity
import com.digitalchopda.shared.platformFormatDecimal

object EscPos {
    const val ESC: Byte = 0x1B
    const val GS: Byte = 0x1D
    const val LF: Byte = 0x0A

    val INIT = byteArrayOf(ESC, '@'.code.toByte())
    val ALIGN_LEFT = byteArrayOf(ESC, 'a'.code.toByte(), 0x00)
    val ALIGN_CENTER = byteArrayOf(ESC, 'a'.code.toByte(), 0x01)
    val ALIGN_RIGHT = byteArrayOf(ESC, 'a'.code.toByte(), 0x02)
    val BOLD_ON = byteArrayOf(ESC, 'E'.code.toByte(), 0x01)
    val BOLD_OFF = byteArrayOf(ESC, 'E'.code.toByte(), 0x00)
    val FEED_LINE = byteArrayOf(LF)
    val CUT_PAPER = byteArrayOf(GS, 'V'.code.toByte(), 0x42, 0x00)
}

/**
 * Pure-Kotlin ESC/POS byte stream formatter for 58mm (32 cols) and 80mm (48 cols) thermal printers.
 */
class EscPosFormatter(private val widthMm: Int = 58) {
    private val lineWidth: Int = if (widthMm == 80) 48 else 32

    private fun formatAmt(value: Double): String {
        return if (kotlin.math.abs(value - value.toLong()) < 0.005) {
            value.toLong().toString()
        } else {
            platformFormatDecimal(value, 2)
        }
    }

    fun formatInvoiceReceipt(company: Company, invoice: Invoice): ByteArray {
        val out = ArrayList<Byte>(1024)
        fun appendBytes(b: ByteArray) = b.forEach { out.add(it) }
        fun appendLine(s: String) = s.encodeToByteArray().forEach { out.add(it) }

        appendBytes(EscPos.INIT)
        appendBytes(EscPos.ALIGN_CENTER)
        appendBytes(EscPos.BOLD_ON)
        appendLine("${company.firmName}\n")
        appendBytes(EscPos.BOLD_OFF)

        if (company.gstin.isNotEmpty()) appendLine("GSTIN: ${company.gstin}\n")
        if (company.phone.isNotEmpty()) appendLine("Phone: ${company.phone}\n")

        appendBytes(divider())
        appendBytes(EscPos.ALIGN_LEFT)
        appendLine("Invoice: ${invoice.invoiceNumber}\n")
        appendLine("Customer: ${invoice.customerName} (${invoice.customerPhone})\n")
        appendBytes(divider())

        val isEntityDisc = invoice.discountType.equals("entity_level", ignoreCase = true) && invoice.discountAmount > 0.005
        if (lineWidth == 32) {
            appendLine("Item       Qty    Rate    Amount\n")
            appendBytes(divider())
            invoice.items.forEach { item ->
                val name = item.title.take(10).padEnd(10)
                val qty = formatQuantity(item.quantity).take(4).padStart(4)
                val rate = formatAmt(item.baseUnitPrice).take(7).padStart(7)
                val dispTot = if (isEntityDisc) item.subtotal else item.total
                val tot = formatAmt(dispTot).take(8).padStart(8)
                appendLine("$name $qty $rate $tot\n")
                if (!invoice.discountType.equals("entity_level", ignoreCase = true) && item.discountValue > 0.005) {
                    appendLine("  Disc: -Rs.${formatAmt(item.discountValue)}\n")
                }
            }
        } else {
            appendLine("Item Description      Qty    Rate   GST   Amount\n")
            appendBytes(divider())
            invoice.items.forEach { item ->
                val name = item.title.take(19).padEnd(19)
                val qty = formatQuantity(item.quantity).take(5).padStart(5)
                val rate = formatAmt(item.baseUnitPrice).take(7).padStart(7)
                val gst = "${item.gstRatePercent.toInt()}%".padStart(5)
                val dispTot = if (isEntityDisc) item.subtotal else item.total
                val tot = formatAmt(dispTot).take(8).padStart(8)
                appendLine("$name $qty $rate $gst $tot\n")
                if (!invoice.discountType.equals("entity_level", ignoreCase = true) && item.discountValue > 0.005) {
                    appendLine("  Disc: -Rs.${formatAmt(item.discountValue)}\n")
                }
            }
        }

        appendBytes(divider())
        appendBytes(EscPos.ALIGN_RIGHT)
        val displaySub = if (isEntityDisc && invoice.isDiscountBeforeTax) invoice.subtotal + invoice.discountAmount else invoice.subtotal
        appendLine("${if (isEntityDisc && invoice.isDiscountBeforeTax) "SubTotal:" else "Subtotal:"}  Rs.${formatAmt(displaySub)}\n")
        if (isEntityDisc && invoice.isDiscountBeforeTax) {
            appendLine("Discount: -Rs.${formatAmt(invoice.discountAmount)}\n")
        }
        if (invoice.igst > 0.0) {
            appendLine("IGST:      Rs.${formatAmt(invoice.igst)}\n")
        } else {
            appendLine("CGST:      Rs.${formatAmt(invoice.cgst)}\n")
            appendLine("SGST:      Rs.${formatAmt(invoice.sgst)}\n")
        }
        if (isEntityDisc && !invoice.isDiscountBeforeTax) {
            appendLine("Discount: -Rs.${formatAmt(invoice.discountAmount)}\n")
        }
        if (invoice.roundOff != 0.0) {
            appendLine("Round Off: Rs.${formatAmt(invoice.roundOff)}\n")
        }
        appendBytes(EscPos.BOLD_ON)
        appendLine("GRAND TOTAL: Rs.${formatAmt(invoice.grandTotal)}\n")
        appendBytes(EscPos.BOLD_OFF)

        val upiVpa = company.upiVpa.trim()
        if (upiVpa.isNotEmpty() && invoice.grandTotal > 0) {
            appendBytes(divider())
            appendBytes(EscPos.ALIGN_CENTER)
            appendLine("Google Pay | PhonePe | Paytm | BHIM\n")
            appendLine("UPI ID: $upiVpa\n")
        }

        appendBytes(divider())
        appendBytes(EscPos.ALIGN_CENTER)
        appendLine("Thank you for your business!\n")
        appendLine("Powered by DIGITALCHOPDA.IN\n")
        appendBytes(EscPos.FEED_LINE)
        appendBytes(EscPos.FEED_LINE)
        appendBytes(EscPos.CUT_PAPER)
        return out.toByteArray()
    }

    private fun divider(): ByteArray = ("-".repeat(lineWidth) + "\n").encodeToByteArray()
}
