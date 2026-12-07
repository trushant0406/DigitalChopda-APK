package com.digitalchopda.app

import com.digitalchopda.app.core.document.PdfCacheUtils
import com.digitalchopda.app.core.payment.UpiPaymentUtils
import com.digitalchopda.app.core.printer.EscPosFormatter
import com.digitalchopda.shared.core.designsystem.PLAY_STORE_APP_URL
import com.digitalchopda.shared.core.designsystem.checkCompanyCreationLimitMessage
import com.digitalchopda.shared.core.designsystem.resolveAppUpdateUrl
import com.digitalchopda.shared.core.localization.AppLanguage
import com.digitalchopda.shared.domain.model.Company
import com.digitalchopda.shared.domain.model.Invoice
import com.digitalchopda.shared.domain.model.InvoiceStatus
import com.digitalchopda.shared.domain.model.LineItem
import com.digitalchopda.shared.domain.model.PaymentMode
import com.digitalchopda.shared.domain.model.SyncStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Android-layer driver unit tests covering native ESC/POS thermal formatting,
 * ZXing QR bit-matrix generation, PDF filename sanitization, and flavor BuildConfig parity.
 * Cross-platform domain, Ktor, and Room KMP contract tests live in `:shared` (`commonTest` & `androidUnitTest`).
 */
class DigitalChopdaUnitTestSuite {

    @Test
    fun testUpiUriAndQrBitMatrixGeneration() {
        val uri = UpiPaymentUtils.buildUpiUri(
            vpa = "abcecommerce@oksbi",
            firmName = "ABC E-COMMERCE",
            amount = 1450.50,
            note = "Bill DC/26-27/01001"
        )
        assertTrue(uri.startsWith("upi://pay?"))
        assertTrue(uri.contains("pa=abcecommerce%40oksbi") || uri.contains("pa=abcecommerce@oksbi"))
        assertTrue(uri.contains("am=1450.50"))
        assertTrue(uri.contains("cu=INR"))

        val matrix = UpiPaymentUtils.generateQrBitMatrix(uri, 256)
        assertNotNull(matrix)
        assertEquals(256, matrix?.width)
        assertEquals(256, matrix?.height)
    }

    @Test
    fun testLocalizedWhatsAppReminderMessages() {
        val gjMsg = UpiPaymentUtils.buildWhatsAppReminderMessage(
            customerName = "Ramesh Patel",
            firmName = "Sharma Traders",
            amount = 2500.0,
            upiVpa = "sharma@icici",
            language = AppLanguage.GUJARATI
        )
        assertTrue(gjMsg.contains("નમસ્તે Ramesh Patel"))
        assertTrue(gjMsg.contains("2,500.00"))
        assertTrue(gjMsg.contains("upi://pay"))

        val hiMsg = UpiPaymentUtils.buildWhatsAppReminderMessage(
            customerName = "Suresh Gupta",
            firmName = "Sharma Traders",
            amount = 1200.0,
            upiVpa = "sharma@icici",
            language = AppLanguage.HINDI
        )
        assertTrue(hiMsg.contains("नमस्ते Suresh Gupta"))
        assertTrue(hiMsg.contains("1,200.00"))

        val enMsg = UpiPaymentUtils.buildWhatsAppReminderMessage(
            customerName = "John Doe",
            firmName = "Sharma Traders",
            amount = 800.0,
            upiVpa = "sharma@icici",
            language = AppLanguage.ENGLISH
        )
        assertTrue(enMsg.contains("Hello John Doe"))
        assertTrue(enMsg.contains("800.00"))
    }

    @Test
    fun testEscPosFormatter58mmAnd80mmWithQrRaster() {
        val company = Company(
            id = 1L,
            firmName = "Sharma Traders",
            ownerName = "Raj Sharma",
            gstin = "24AAACH7409R1Z2",
            phone = "9876543210",
            upiVpa = "sharma@upi"
        )
        val invoice = Invoice(
            id = 1L,
            companyId = 1L,
            invoiceNumber = "DC/26-27/00001",
            customerName = "Patel Enterprise",
            customerPhone = "9898989898",
            items = listOf(
                LineItem(title = "Steel Widget", quantity = 2.0, unitPrice = 100.0, gstRatePercent = 18.0)
            ),
            subtotal = 200.0,
            cgst = 18.0,
            sgst = 18.0,
            igst = 0.0,
            roundOff = 0.0,
            grandTotal = 236.0,
            status = InvoiceStatus.PAID,
            paymentMode = PaymentMode.UPI,
            syncStatus = SyncStatus.SYNCED
        )

        val bytes58 = EscPosFormatter(58).formatInvoiceReceipt(company, invoice)
        val text58 = bytes58.toString(Charsets.UTF_8)
        assertTrue(text58.contains("Sharma Traders"))
        assertTrue(text58.contains("DC/26-27/00001"))
        assertTrue(text58.contains("GRAND TOTAL: Rs.236"))

        val bytes80 = EscPosFormatter(80).formatInvoiceReceipt(company, invoice)
        assertTrue(bytes80.toString(Charsets.UTF_8).contains("Item Description"))

        val matrix = UpiPaymentUtils.generateQrBitMatrix("upi://pay?pa=test@upi&pn=Test&am=500.00&cu=INR", 256)
        assertNotNull(matrix)
        val rasterBytes = EscPosFormatter(58).formatQrRasterBitImage(matrix!!, 58)
        assertTrue(rasterBytes.isNotEmpty())
        assertEquals(0x1D.toByte(), rasterBytes[0])
        assertEquals(0x76.toByte(), rasterBytes[1])
        assertEquals(0x30.toByte(), rasterBytes[2])
        assertEquals(0x00.toByte(), rasterBytes[3])
    }

    @Test
    fun testPdfFilenameSanitizationAndChannelConfig() {
        val sanitized = PdfCacheUtils.sanitizeFilename("Tax Invoice #DC/26-27/0001?.pdf")
        assertFalse(sanitized.contains("/"))
        assertFalse(sanitized.contains("?"))
        assertTrue(sanitized.endsWith(".pdf"))

        val starterMsg = checkCompanyCreationLimitMessage("STARTER", "ACTIVE", 1)
        assertNotNull(starterMsg)
        assertFalse(starterMsg!!.contains("upgrade", ignoreCase = true))

        assertEquals(
            PLAY_STORE_APP_URL,
            resolveAppUpdateUrl(
                distributionChannel = "play",
                serverUpdateUrl = "/apk/DigitalChopda-release.apk",
                baseServerOrigin = "https://app.digitalchopda.in"
            )
        )
        if (BuildConfig.DISTRIBUTION_CHANNEL == "play") {
            assertEquals(PLAY_STORE_APP_URL, BuildConfig.PLAY_STORE_URL)
        }
    }

    @Test
    fun testDiscountedInvoiceModelAndThermalReceiptFormatting() {
        val company = Company(
            id = 1L,
            firmName = "Sharma Traders",
            ownerName = "Raj Sharma",
            gstin = "24AAACH7409R1Z2",
            phone = "9876543210",
            showDiscountOnInvoice = true
        )
        val built = com.digitalchopda.shared.domain.usecase.CreateInvoiceUseCase().buildInvoice(
            company = company.copy(autoRoundOff = false),
            invoiceNumber = "INV-DISC-01",
            customerName = "Zoho Parity Buyer",
            customerPhone = "9898989898",
            items = listOf(
                LineItem(title = "Disc Valve", quantity = 1.0, unitPrice = 1000.0, gstRatePercent = 18.0),
                LineItem(title = "Disc Pipe", quantity = 1.0, unitPrice = 500.0, gstRatePercent = 12.0)
            ),
            isInterState = false,
            status = InvoiceStatus.PAID,
            paymentMode = PaymentMode.UPI,
            discountType = "entity_level",
            discountMode = "percent",
            discountValue = 10.0,
            isDiscountBeforeTax = true
        )
        assertEquals("entity_level", built.discountType)
        assertEquals(150.0, built.discountAmount, 0.001)
        assertEquals(1350.0, built.subtotal, 0.001)
        assertEquals(1566.0, built.grandTotal, 0.001)

        val receipt = EscPosFormatter(58).formatInvoiceReceipt(company, built).toString(Charsets.UTF_8)
        assertTrue(receipt.contains("INV-DISC-01"))
        assertTrue(receipt.contains("Discount: -Rs.150"))
        assertTrue(receipt.contains("GRAND TOTAL: Rs.1566"))
    }
}
