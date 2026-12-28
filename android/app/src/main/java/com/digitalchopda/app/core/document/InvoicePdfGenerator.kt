package com.digitalchopda.app.core.document

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.util.Base64
import androidx.core.content.FileProvider
import com.digitalchopda.shared.data.local.entity.CreditNoteEntity
import com.digitalchopda.shared.data.local.entity.QuotationEntity
import com.digitalchopda.shared.domain.model.Company
import com.digitalchopda.shared.domain.model.Invoice
import com.digitalchopda.shared.domain.model.LineItem
import com.digitalchopda.shared.domain.model.formatQuantity
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import java.io.File
import java.io.FileOutputStream
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * High-Performance Native Android PdfDocument Generator for GST Tax Invoices
 */
class InvoicePdfGenerator(val context: Context) {

    private fun indianAmountInWords(amount: Double): String {
        val ones = arrayOf(
            "", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine", "Ten",
            "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen", "Seventeen", "Eighteen", "Nineteen"
        )
        val tens = arrayOf("", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety")
        fun convertBelowThousand(n: Int): String = when {
            n == 0 -> ""
            n < 20 -> ones[n]
            n < 100 -> "${tens[n / 10]}${if (n % 10 != 0) " ${ones[n % 10]}" else ""}"
            else -> "${ones[n / 100]} Hundred${if (n % 100 != 0) " ${convertBelowThousand(n % 100)}" else ""}"
        }
        val roundedPaise = kotlin.math.round(amount * 100.0).toLong().coerceAtLeast(0L)
        val rupees = roundedPaise / 100L
        val paise = (roundedPaise % 100L).toInt()
        if (rupees == 0L && paise == 0) return "Zero Rupees Only"
        val sb = StringBuilder()
        var rem = rupees
        val crore = (rem / 10_000_000L).toInt(); rem %= 10_000_000L
        val lakh = (rem / 100_000L).toInt(); rem %= 100_000L
        val thousand = (rem / 1000L).toInt(); rem %= 1000L
        val rest = rem.toInt()
        if (crore > 0) sb.append(convertBelowThousand(crore)).append(" Crore ")
        if (lakh > 0) sb.append(convertBelowThousand(lakh)).append(" Lakh ")
        if (thousand > 0) sb.append(convertBelowThousand(thousand)).append(" Thousand ")
        if (rest > 0) sb.append(convertBelowThousand(rest)).append(" ")
        val words = sb.toString().trim().ifBlank { "Zero" }
        return if (paise > 0) {
            "$words Rupees and ${convertBelowThousand(paise)} Paise Only"
        } else {
            "$words Rupees Only"
        }
    }

    private fun safePartyTag(name: String): String =
        PdfCacheUtils.sanitizeFilename(name.trim().ifBlank { "Party" })
            .replace(Regex("_+"), "_")
            .trim('_')
            .take(30)
            .ifBlank { "Party" }

    private fun formatSellerGstinPhoneLine(company: Company, includeState: Boolean = false): String {
        val gstinPart = "GSTIN: ${company.gstin.ifEmpty { "URP" }}"
        val statePart = if (includeState) " | State Code: ${company.stateCode}" else ""
        val phonePart = if (company.showMobileOnInvoice && company.phone.isNotBlank()) " | Phone: ${company.phone}" else ""
        return "$gstinPart$statePart$phonePart"
    }

    private fun formatItemTitleWithHsn(item: LineItem, showHsn: Boolean): String {
        val hsnTag = if (showHsn && item.sku.isNotBlank() && !item.title.contains(item.sku)) {
            " [${item.sku}]"
        } else {
            ""
        }
        return (item.title + hsnTag).take(30)
    }

    private fun drawA4TableHeader(
        canvas: Canvas,
        paint: Paint,
        topY: Float,
        bgHex: String,
        textHex: String,
        itemLabel: String,
        totalLabel: String
    ) {
        paint.color = Color.parseColor(bgHex)
        canvas.drawRect(36f, topY, 559f, topY + 20f, paint)

        paint.color = Color.parseColor(textHex)
        paint.textSize = 9.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("#", 44f, topY + 14f, paint)
        canvas.drawText(itemLabel, 72f, topY + 14f, paint)
        canvas.drawText("Qty", 290f, topY + 14f, paint)
        canvas.drawText("Rate (₹)", 340f, topY + 14f, paint)
        canvas.drawText("GST %", 410f, topY + 14f, paint)
        canvas.drawText(totalLabel, 480f, topY + 14f, paint)
    }

    private fun startContinuationPage(
        document: PdfDocument,
        currentPage: PdfDocument.Page,
        pageNumber: Int,
        accentHex: String,
        headerColorHex: String,
        titleText: String,
        docNumber: String,
        firmName: String,
        paint: Paint,
        withTableHeader: Boolean = false,
        tableBgHex: String = "#F1F5F9",
        tableTextHex: String = "#1E293B",
        itemLabel: String = "Item / Description",
        totalLabel: String = "Total (₹)"
    ): Triple<PdfDocument.Page, Canvas, Float> {
        paint.typeface = Typeface.DEFAULT
        paint.textSize = 8.5f
        paint.color = Color.parseColor("#94A3B8")
        currentPage.canvas.drawText("Continued on page $pageNumber...", 460f, 815f, paint)
        document.finishPage(currentPage)

        val nextInfo = PdfDocument.PageInfo.Builder(595, 842, pageNumber).create()
        val nextPage = document.startPage(nextInfo)
        val nextCanvas = nextPage.canvas
        nextCanvas.drawColor(Color.WHITE)

        paint.color = Color.parseColor(accentHex)
        nextCanvas.drawRect(0f, 0f, 595f, 12f, paint)

        paint.color = Color.parseColor(headerColorHex)
        paint.textSize = 10f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        nextCanvas.drawText("$firmName — $titleText ($docNumber) • Page $pageNumber", 36f, 34f, paint)

        paint.color = Color.parseColor("#E2E8F0")
        paint.strokeWidth = 1f
        nextCanvas.drawLine(36f, 44f, 559f, 44f, paint)

        val startY = if (withTableHeader) {
            drawA4TableHeader(nextCanvas, paint, 54f, tableBgHex, tableTextHex, itemLabel, totalLabel)
            90f
        } else {
            66f
        }

        paint.typeface = Typeface.DEFAULT
        paint.textSize = 9.5f
        paint.color = Color.parseColor("#0F172A")
        return Triple(nextPage, nextCanvas, startY)
    }

    private fun resolveTemplatePalette(template: String?): TemplatePalette {
        return when (template?.lowercase()) {
            "standard" -> TemplatePalette(
                id = "standard",
                accentHex = "#2563EB",
                headerHex = "#1D4ED8",
                tableBgHex = "#EFF6FF",
                tableTextHex = "#1E3A8A",
                drawGrid = false,
                zebraRows = false,
                showPaymentSummary = false
            )
            "modern" -> TemplatePalette(
                id = "modern",
                accentHex = "#0284C7",
                headerHex = "#0369A1",
                tableBgHex = "#E0F2FE",
                tableTextHex = "#0C4A6E",
                drawGrid = false,
                zebraRows = true,
                showPaymentSummary = false
            )
            "payments" -> TemplatePalette(
                id = "payments",
                accentHex = "#6D28D9",
                headerHex = "#5B21B6",
                tableBgHex = "#F3E8FF",
                tableTextHex = "#4C1D95",
                drawGrid = true,
                zebraRows = false,
                showPaymentSummary = true
            )
            else -> TemplatePalette(
                id = "spreadsheet",
                accentHex = "#1E293B",
                headerHex = "#0F172A",
                tableBgHex = "#F1F5F9",
                tableTextHex = "#0F172A",
                drawGrid = true,
                zebraRows = false,
                showPaymentSummary = false
            )
        }
    }

    private data class TemplatePalette(
        val id: String,
        val accentHex: String,
        val headerHex: String,
        val tableBgHex: String,
        val tableTextHex: String,
        val drawGrid: Boolean,
        val zebraRows: Boolean,
        val showPaymentSummary: Boolean
    )

    private fun decodeBase64Bitmap(raw: String?): Bitmap? {
        val clean = raw?.trim()?.takeIf { it.isNotBlank() } ?: return null
        return runCatching {
            val b64 = if (clean.contains(",")) clean.substringAfter(",") else clean
            val bytes = Base64.decode(b64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        }.getOrNull()
    }

    private fun generateQrBitmap(content: String, sizePx: Int = 180): Bitmap? {
        if (content.isBlank()) return null
        return runCatching {
            val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx)
            val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
            for (x in 0 until sizePx) {
                for (y in 0 until sizePx) {
                    bmp.setPixel(x, y, if (matrix.get(x, y)) Color.BLACK else Color.WHITE)
                }
            }
            bmp
        }.getOrNull()
    }

    private fun drawTextRight(canvas: Canvas, text: String, rightX: Float, y: Float, paint: Paint) {
        val w = paint.measureText(text)
        canvas.drawText(text, rightX - w, y, paint)
    }

    private fun drawInvoiceSpreadsheetHeader(
        canvas: Canvas,
        paint: Paint,
        topY: Float,
        bgHex: String,
        textHex: String,
        showHsn: Boolean,
        isInterState: Boolean
    ) {
        paint.style = Paint.Style.FILL
        paint.color = Color.parseColor(bgHex)
        canvas.drawRect(36f, topY, 559f, topY + 22f, paint)
        paint.style = Paint.Style.STROKE
        paint.color = Color.parseColor("#64748B")
        paint.strokeWidth = 0.8f
        canvas.drawRect(36f, topY, 559f, topY + 22f, paint)

        paint.style = Paint.Style.FILL
        paint.color = Color.parseColor(textHex)
        paint.textSize = 8.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("#", 42f, topY + 14f, paint)
        canvas.drawText("Item & Description", 62f, topY + 14f, paint)
        if (showHsn) canvas.drawText("HSN", 224f, topY + 14f, paint)
        drawTextRight(canvas, "Qty", 292f, topY + 14f, paint)
        drawTextRight(canvas, "Rate", 346f, topY + 14f, paint)
        if (isInterState) {
            drawTextRight(canvas, "IGST", 442f, topY + 14f, paint)
        } else {
            drawTextRight(canvas, "CGST", 408f, topY + 14f, paint)
            drawTextRight(canvas, "SGST", 468f, topY + 14f, paint)
        }
        drawTextRight(canvas, "Amount", 553f, topY + 14f, paint)
    }

    fun generateInvoicePdf(
        company: Company,
        invoice: Invoice,
        templateOverride: String? = null,
        documentTitle: String = "TAX INVOICE",
        numberLabel: String = "Invoice #",
        partyLabel: String = "BILL TO:"
    ): File {
        val resolvedTemplate = templateOverride?.takeIf { it.isNotBlank() }
            ?: company.invoiceTemplate.ifBlank { "spreadsheet" }
        val scratchSubDir = if (documentTitle.contains("PURCHASE", ignoreCase = true)) "purchases" else "invoices"
        val docPrefix = documentTitle.replace(Regex("[^A-Za-z0-9]+"), "_").trim('_').ifBlank { "DOC" }
        val htmlInvFile = File(
            PdfCacheUtils.getScratchDir(context, scratchSubDir),
            "${docPrefix}_${invoice.invoiceNumber.replace(Regex("[^A-Za-z0-9_-]"), "_")}_${resolvedTemplate}.pdf"
        )
        if (HtmlToPdfRenderer.renderHtmlToPdf(
                context,
                OfflinePdfTemplates.buildInvoiceHtml(
                    company = company,
                    invoice = invoice,
                    documentTitle = documentTitle,
                    partyLabel = partyLabel,
                    template = resolvedTemplate
                ),
                htmlInvFile
            )
        ) {
            return htmlInvFile
        }
        val palette = resolveTemplatePalette(resolvedTemplate)
        val isInterState = invoice.igst > 0.0
        val document = PdfDocument()
        var pageNumber = 1
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, pageNumber).create()
        var page = document.startPage(pageInfo)
        var canvas: Canvas = page.canvas
        canvas.drawColor(Color.WHITE)

        val paint = Paint().apply { isAntiAlias = true }

        // Top Header Accent Bar
        paint.color = Color.parseColor(palette.accentHex)
        canvas.drawRect(0f, 0f, 595f, 8f, paint)

        // Seller Logo (optional) + Firm Details
        val logoBitmap = decodeBase64Bitmap(company.logoImage)
        var textStartX = 36f
        if (logoBitmap != null) {
            val logoRect = RectF(36f, 24f, 86f, 74f)
            canvas.drawBitmap(logoBitmap, null, logoRect, paint)
            textStartX = 96f
        }

        paint.color = Color.parseColor("#0F172A")
        paint.textSize = 17f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText(company.firmName.take(30), textStartX, 40f, paint)

        paint.textSize = 9f
        paint.typeface = Typeface.DEFAULT
        paint.color = Color.parseColor("#475569")
        if (company.address.isNotBlank()) {
            canvas.drawText(company.address.take(56), textStartX, 54f, paint)
        }
        canvas.drawText(formatSellerGstinPhoneLine(company, includeState = true), textStartX, 68f, paint)

        // Right-aligned Document Header
        paint.color = Color.parseColor(palette.headerHex)
        paint.textSize = 16f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        drawTextRight(canvas, documentTitle, 559f, 40f, paint)

        paint.color = Color.parseColor("#334155")
        paint.textSize = 9.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        drawTextRight(canvas, "$numberLabel: ${invoice.invoiceNumber}", 559f, 56f, paint)
        paint.typeface = Typeface.DEFAULT
        val dateStr = invoice.invoiceDate?.takeIf { it.isNotBlank() }
            ?: SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(invoice.createdAt))
        drawTextRight(canvas, "Date: $dateStr", 559f, 70f, paint)

        // Structured Bill-To / Invoice Meta Grid Box (matching Dashboard spreadsheet header)
        paint.style = Paint.Style.STROKE
        paint.color = Color.parseColor("#64748B")
        paint.strokeWidth = 0.8f
        canvas.drawRect(36f, 84f, 559f, 152f, paint)
        canvas.drawLine(340f, 84f, 340f, 152f, paint)
        paint.style = Paint.Style.FILL

        paint.color = Color.parseColor("#0F172A")
        paint.textSize = 8.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText(partyLabel, 44f, 98f, paint)
        paint.textSize = 10f
        val defaultParty = if (partyLabel.contains("SUPPLIER", ignoreCase = true)) "Supplier" else "Walk-in Customer"
        canvas.drawText(invoice.customerName.ifBlank { defaultParty }.take(40), 44f, 113f, paint)

        paint.typeface = Typeface.DEFAULT
        paint.textSize = 8.5f
        paint.color = Color.parseColor("#334155")
        if (invoice.customerPhone.isNotBlank()) {
            canvas.drawText("Ph: ${invoice.customerPhone}", 44f, 126f, paint)
        }
        val billAddrLine = listOfNotNull(
            invoice.billingAddress?.takeIf { it.isNotBlank() },
            invoice.billingCity?.takeIf { it.isNotBlank() },
            invoice.billingState?.takeIf { it.isNotBlank() }
        ).joinToString(", ").ifBlank {
            if (invoice.customerGstin.isNotBlank()) "GSTIN: ${invoice.customerGstin}" else ""
        }
        if (billAddrLine.isNotBlank()) {
            canvas.drawText(billAddrLine.take(52), 44f, 139f, paint)
        }

        // Meta box on right side
        paint.color = Color.parseColor("#334155")
        canvas.drawText("Place of Supply: ${invoice.billingState?.ifBlank { null } ?: invoice.customerState.ifBlank { "Same State" }}", 348f, 102f, paint)
        canvas.drawText("Payment Status: ${invoice.status.name}", 348f, 118f, paint)
        canvas.drawText("Payment Mode: ${invoice.paymentMode.name}", 348f, 134f, paint)

        // Line Items Table Header
        val tableTop = 162f
        drawInvoiceSpreadsheetHeader(
            canvas = canvas,
            paint = paint,
            topY = tableTop,
            bgHex = palette.tableBgHex,
            textHex = palette.tableTextHex,
            showHsn = company.showHsnOnInvoice,
            isInterState = isInterState
        )

        // Items Rows
        var y = tableTop + 36f
        paint.typeface = Typeface.DEFAULT
        paint.textSize = 8.5f
        paint.color = Color.parseColor("#0F172A")

        invoice.items.forEachIndexed { index, item ->
            if (y > 730f) {
                pageNumber++
                val (nextPage, nextCanvas, nextY) = startContinuationPage(
                    document = document,
                    currentPage = page,
                    pageNumber = pageNumber,
                    accentHex = palette.accentHex,
                    headerColorHex = palette.headerHex,
                    titleText = documentTitle,
                    docNumber = invoice.invoiceNumber,
                    firmName = company.firmName,
                    paint = paint,
                    withTableHeader = false
                )
                page = nextPage
                canvas = nextCanvas
                drawInvoiceSpreadsheetHeader(
                    canvas = canvas,
                    paint = paint,
                    topY = nextY - 12f,
                    bgHex = palette.tableBgHex,
                    textHex = palette.tableTextHex,
                    showHsn = company.showHsnOnInvoice,
                    isInterState = isInterState
                )
                y = nextY + 24f
            }
            if (palette.zebraRows && index % 2 == 1) {
                paint.style = Paint.Style.FILL
                paint.color = Color.parseColor("#F8FAFC")
                canvas.drawRect(36f, y - 12f, 559f, y + 6f, paint)
            }
            if (palette.drawGrid) {
                paint.style = Paint.Style.STROKE
                paint.color = Color.parseColor("#CBD5E1")
                paint.strokeWidth = 0.6f
                canvas.drawRect(36f, y - 12f, 559f, y + 6f, paint)
            }
            paint.style = Paint.Style.FILL
            paint.color = Color.parseColor("#0F172A")
            canvas.drawText((index + 1).toString(), 42f, y, paint)
            canvas.drawText(item.title.take(26), 62f, y, paint)
            if (company.showHsnOnInvoice) {
                canvas.drawText(item.sku.ifBlank { "—" }.take(8), 224f, y, paint)
            }
            drawTextRight(canvas, formatQuantity(item.quantity), 292f, y, paint)
            drawTextRight(canvas, "%.2f".format(item.baseUnitPrice), 346f, y, paint)
            val lineTax = item.gstAmount
            if (isInterState) {
                drawTextRight(canvas, "%.2f".format(lineTax), 442f, y, paint)
            } else {
                val halfTax = kotlin.math.round((lineTax / 2.0) * 100.0) / 100.0
                drawTextRight(canvas, "%.2f".format(halfTax), 408f, y, paint)
                drawTextRight(canvas, "%.2f".format(lineTax - halfTax), 468f, y, paint)
            }
            val displayLineTotal = if (invoice.discountType.equals("entity_level", ignoreCase = true)) item.subtotal else item.total
            drawTextRight(canvas, "%.2f".format(displayLineTotal), 553f, y, paint)
            val showItemDisc = company.showDiscountOnInvoice &&
                !invoice.discountType.equals("entity_level", ignoreCase = true) &&
                item.discountValue > 0.005
            if (showItemDisc) {
                y += 11f
                paint.textSize = 7.5f
                paint.color = Color.parseColor("#DC2626")
                val discText = if (item.discountPercent > 0.0 && item.discountAmount <= 0.0) {
                    "Disc: ${"%.1f".format(item.discountPercent).trimEnd('0').trimEnd('.')}% (-₹${"%.2f".format(item.discountValue)})"
                } else {
                    "Disc: -₹${"%.2f".format(item.discountValue)}"
                }
                canvas.drawText(discText, 62f, y, paint)
                paint.textSize = 8.5f
                paint.color = Color.parseColor("#0F172A")
            }
            y += 18f
        }

        if (y > 610f) {
            pageNumber++
            val (nextPage, nextCanvas, nextY) = startContinuationPage(
                document = document,
                currentPage = page,
                pageNumber = pageNumber,
                accentHex = palette.accentHex,
                headerColorHex = palette.headerHex,
                titleText = documentTitle,
                docNumber = invoice.invoiceNumber,
                firmName = company.firmName,
                paint = paint,
                withTableHeader = false
            )
            page = nextPage
            canvas = nextCanvas
            y = nextY
        }

        // Divider
        y += 8f
        paint.color = Color.parseColor("#94A3B8")
        canvas.drawLine(36f, y, 559f, y, paint)
        y += 18f

        // Tax & Totals Breakdown (Right side)
        val startTotalsY = y
        paint.textSize = 9.5f
        paint.color = Color.parseColor("#334155")
        val hasEntityDisc = company.showDiscountOnInvoice &&
            invoice.discountType.equals("entity_level", ignoreCase = true) &&
            invoice.discountAmount > 0.005
        val displaySub = if (hasEntityDisc && invoice.isDiscountBeforeTax) {
            invoice.subtotal + invoice.discountAmount
        } else {
            invoice.subtotal
        }
        canvas.drawText(if (hasEntityDisc && invoice.isDiscountBeforeTax) "Sub Total:" else "Taxable Subtotal:", 345f, y, paint)
        drawTextRight(canvas, "₹ %.2f".format(displaySub), 553f, y, paint)
        y += 16f

        if (hasEntityDisc && invoice.isDiscountBeforeTax) {
            val discLabel = if (invoice.discountMode.equals("percent", ignoreCase = true) && invoice.discountValue > 0.0) {
                "Discount (${"%.1f".format(invoice.discountValue).trimEnd('0').trimEnd('.')}%):"
            } else {
                "Discount:"
            }
            paint.color = Color.parseColor("#DC2626")
            canvas.drawText(discLabel, 345f, y, paint)
            drawTextRight(canvas, "- ₹ %.2f".format(invoice.discountAmount), 553f, y, paint)
            y += 16f
            paint.color = Color.parseColor("#334155")
        }

        if (isInterState) {
            canvas.drawText("IGST:", 345f, y, paint)
            drawTextRight(canvas, "₹ %.2f".format(invoice.igst), 553f, y, paint)
            y += 16f
        } else {
            canvas.drawText("CGST:", 345f, y, paint)
            drawTextRight(canvas, "₹ %.2f".format(invoice.cgst), 553f, y, paint)
            y += 16f

            canvas.drawText("SGST:", 345f, y, paint)
            drawTextRight(canvas, "₹ %.2f".format(invoice.sgst), 553f, y, paint)
            y += 16f
        }

        if (hasEntityDisc && !invoice.isDiscountBeforeTax) {
            val discLabel = if (invoice.discountMode.equals("percent", ignoreCase = true) && invoice.discountValue > 0.0) {
                "Discount (${"%.1f".format(invoice.discountValue).trimEnd('0').trimEnd('.')}%):"
            } else {
                "Discount (After Tax):"
            }
            paint.color = Color.parseColor("#DC2626")
            canvas.drawText(discLabel, 345f, y, paint)
            drawTextRight(canvas, "- ₹ %.2f".format(invoice.discountAmount), 553f, y, paint)
            y += 16f
            paint.color = Color.parseColor("#334155")
        }

        if (invoice.roundOff != 0.0) {
            canvas.drawText("Round Off:", 345f, y, paint)
            drawTextRight(canvas, "₹ %.2f".format(invoice.roundOff), 553f, y, paint)
            y += 16f
        }

        paint.color = Color.parseColor(palette.accentHex)
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 11.5f
        canvas.drawText("GRAND TOTAL:", 345f, y, paint)
        drawTextRight(canvas, "₹ %.2f".format(invoice.grandTotal), 553f, y, paint)

        if (palette.showPaymentSummary || invoice.paidAmount > 0.0 || invoice.balanceDue > 0.01) {
            y += 16f
            paint.textSize = 9f
            paint.typeface = Typeface.DEFAULT
            paint.color = Color.parseColor("#047857")
            canvas.drawText("Paid / Settled:", 345f, y, paint)
            drawTextRight(canvas, "₹ %.2f".format(invoice.paidAmount), 553f, y, paint)
            y += 14f
            val balance = maxOf(0.0, invoice.grandTotal - invoice.paidAmount)
            paint.color = if (balance > 0.01) Color.parseColor("#B91C1C") else Color.parseColor("#047857")
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText("Balance Due:", 345f, y, paint)
            drawTextRight(canvas, "₹ %.2f".format(balance), 553f, y, paint)
        }

        // Amount in Words
        y += 16f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 8f
        paint.color = Color.parseColor("#334155")
        val wordsLine = "Amount in Words: ${indianAmountInWords(invoice.grandTotal)}"
        canvas.drawText(wordsLine.take(40), 345f, y, paint)
        if (wordsLine.length > 40) {
            y += 11f
            canvas.drawText(wordsLine.drop(40).take(40), 345f, y, paint)
        }

        // Bank Details & Scannable UPI QR Code (Left side)
        var leftY = startTotalsY
        if (company.bankName.isNotBlank() || company.bankAccountNo.isNotBlank() || (company.showUpiQrOnInvoice && company.upiVpa.isNotBlank())) {
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 9f
            paint.color = Color.parseColor("#0F172A")
            canvas.drawText("BANK & PAYMENT DETAILS", 36f, leftY, paint)
            leftY += 14f

            val hasUpiQr = company.showUpiQrOnInvoice && company.upiVpa.isNotBlank() && invoice.grandTotal > 0.0
            val qrBitmap = if (hasUpiQr) {
                val payee = runCatching { URLEncoder.encode(company.firmName, "UTF-8") }.getOrDefault("Merchant")
                val note = runCatching { URLEncoder.encode("Invoice_${invoice.invoiceNumber}", "UTF-8") }.getOrDefault("Invoice")
                val amtStr = "%.2f".format(Locale.US, invoice.grandTotal)
                generateQrBitmap("upi://pay?pa=${company.upiVpa}&pn=$payee&am=$amtStr&cu=INR&tn=$note", 140)
            } else null

            val textX = if (qrBitmap != null) {
                canvas.drawBitmap(qrBitmap, null, RectF(36f, leftY - 4f, 106f, leftY + 66f), paint)
                114f
            } else {
                36f
            }

            paint.typeface = Typeface.DEFAULT
            paint.textSize = 8.5f
            paint.color = Color.parseColor("#475569")

            if (company.bankName.isNotBlank()) {
                canvas.drawText("Bank: ${company.bankName.take(28)}", textX, leftY + 6f, paint)
                leftY += 13f
            }
            if (company.bankAccountNo.isNotBlank()) {
                canvas.drawText("A/C: ${company.bankAccountNo}", textX, leftY + 6f, paint)
                leftY += 13f
            }
            if (company.bankIfsc.isNotBlank()) {
                canvas.drawText("IFSC: ${company.bankIfsc}", textX, leftY + 6f, paint)
                leftY += 13f
            }
            if (company.bankBranch.isNotBlank()) {
                canvas.drawText("Branch: ${company.bankBranch.take(24)}", textX, leftY + 6f, paint)
                leftY += 13f
            }
            if (company.showUpiQrOnInvoice && company.upiVpa.isNotBlank()) {
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                paint.color = Color.parseColor("#059669")
                canvas.drawText("UPI: ${company.upiVpa}", textX, leftY + 6f, paint)
                leftY += 13f
            }
            if (qrBitmap != null) {
                leftY = maxOf(leftY, startTotalsY + 84f)
            }
        }

        // Terms & Authorized Signatory
        val termsY = maxOf(leftY, y + 16f) + 8f
        if (company.termsAndConditions.isNotBlank() && termsY < 755f) {
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 8.5f
            paint.color = Color.parseColor("#334155")
            canvas.drawText("TERMS & CONDITIONS", 36f, termsY, paint)
            paint.typeface = Typeface.DEFAULT
            paint.color = Color.parseColor("#64748B")
            var tLineY = termsY + 12f
            company.termsAndConditions.lines().take(3).forEach { line ->
                if (tLineY < 785f && line.isNotBlank()) {
                    canvas.drawText(line.take(62), 36f, tLineY, paint)
                    tLineY += 11f
                }
            }
        }

        // Seller Signature Bitmap + Authorized Signatory
        val sigBitmap = decodeBase64Bitmap(company.signatureImage)
        if (sigBitmap != null) {
            canvas.drawBitmap(sigBitmap, null, RectF(440f, 738f, 550f, 774f), paint)
        }

        // Footer
        paint.typeface = Typeface.DEFAULT
        paint.textSize = 8f
        paint.color = Color.parseColor("#64748B")
        val footerText = company.invoiceNotes.ifBlank {
            "This is an authorized computer-generated tax invoice verified via DIGITALCHOPDA.IN"
        }
        canvas.drawText(footerText.take(78), 36f, 804f, paint)
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        drawTextRight(canvas, "For ${company.firmName.take(26)}", 559f, 788f, paint)

        document.finishPage(page)

        // Write to ephemeral cacheDir scratch directory
        val invoicesDir = PdfCacheUtils.getScratchDir(context, "invoices")
        val cleanNumber = PdfCacheUtils.sanitizeFilename(invoice.invoiceNumber.replace("/", "_"))
        val pdfFile = File(invoicesDir, "Invoice_${cleanNumber}_${safePartyTag(invoice.customerName)}.pdf")

        try {
            FileOutputStream(pdfFile).use { out ->
                document.writeTo(out)
            }
        } finally {
            document.close()
        }

        return pdfFile
    }

    fun generateQuotationPdf(
        company: Company,
        quotation: QuotationEntity,
        items: List<LineItem> = emptyList(),
        template: String = company.invoiceTemplate
    ): File {
        val htmlQFile = File(PdfCacheUtils.getScratchDir(context, "quotations"), "${quotation.quotationNumber.replace(Regex("[^A-Za-z0-9_-]"), "_")}.pdf")
        if (HtmlToPdfRenderer.renderHtmlToPdf(context, OfflinePdfTemplates.buildQuotationHtml(company, quotation, items, template), htmlQFile)) {
            return htmlQFile
        }
        val document = PdfDocument()
        var pageNumber = 1
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, pageNumber).create()
        var page = document.startPage(pageInfo)
        var canvas: Canvas = page.canvas
        canvas.drawColor(Color.WHITE) // Solid white paper background
        val paint = Paint().apply { isAntiAlias = true }

        // Top Header Accent Bar (Brand Indigo)
        paint.color = Color.parseColor("#4F46E5")
        canvas.drawRect(0f, 0f, 595f, 12f, paint)

        // Company Firm Name & Address
        paint.color = Color.parseColor("#0F172A")
        paint.textSize = 20f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText(company.firmName, 36f, 48f, paint)

        paint.textSize = 10f
        paint.typeface = Typeface.DEFAULT
        paint.color = Color.parseColor("#64748B")
        canvas.drawText(company.address, 36f, 64f, paint)
        canvas.drawText(formatSellerGstinPhoneLine(company, includeState = false), 36f, 78f, paint)

        // Quotation Header (Right aligned)
        paint.color = Color.parseColor("#4338CA")
        paint.textSize = 16f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("QUOTATION", 440f, 48f, paint)

        paint.color = Color.parseColor("#334155")
        paint.textSize = 10f
        paint.typeface = Typeface.DEFAULT
        canvas.drawText("Quote No: ${quotation.quotationNumber}", 420f, 64f, paint)
        val quoteDateRaw = quotation.quotationDate?.take(10)?.takeIf { it.length == 10 }
        val dateStr = quoteDateRaw?.let {
            runCatching {
                val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(it)
                if (parsed != null) SimpleDateFormat("dd-MMM-yyyy", Locale.getDefault()).format(parsed) else it
            }.getOrNull()
        } ?: SimpleDateFormat("dd-MMM-yyyy", Locale.getDefault()).format(Date(quotation.createdAt))
        canvas.drawText("Date: $dateStr", 420f, 78f, paint)
        val validDateStr = SimpleDateFormat("dd-MMM-yyyy", Locale.getDefault()).format(Date(quotation.validUntil))
        canvas.drawText("Valid Until: $validDateStr", 420f, 92f, paint)

        // Divider
        paint.color = Color.parseColor("#E2E8F0")
        paint.strokeWidth = 1f
        canvas.drawLine(36f, 104f, 559f, 104f, paint)

        // Customer Details
        paint.color = Color.parseColor("#0F172A")
        paint.textSize = 11f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("ESTIMATE FOR:", 36f, 124f, paint)

        paint.typeface = Typeface.DEFAULT
        paint.textSize = 10f
        canvas.drawText("Customer Name: ${quotation.customerName}", 36f, 140f, paint)
        canvas.drawText("Mobile: ${quotation.customerPhone}", 36f, 154f, paint)
        canvas.drawText("Status: ${quotation.status}", 36f, 168f, paint)

        // Line Items Table Header
        drawA4TableHeader(canvas, paint, 185f, "#EEF2FF", "#312E81", "Item / Particulars", "Total (₹)")

        var y = 225f
        paint.typeface = Typeface.DEFAULT
        paint.textSize = 9.5f
        paint.color = Color.parseColor("#0F172A")

        if (items.isNotEmpty()) {
            items.forEachIndexed { index, item ->
                if (y > 750f) {
                    pageNumber++
                    val (nextPage, nextCanvas, nextY) = startContinuationPage(
                        document = document,
                        currentPage = page,
                        pageNumber = pageNumber,
                        accentHex = "#4F46E5",
                        headerColorHex = "#4338CA",
                        titleText = "QUOTATION",
                        docNumber = quotation.quotationNumber,
                        firmName = company.firmName,
                        paint = paint,
                        withTableHeader = true,
                        tableBgHex = "#EEF2FF",
                        tableTextHex = "#312E81",
                        itemLabel = "Item / Particulars",
                        totalLabel = "Total (₹)"
                    )
                    page = nextPage
                    canvas = nextCanvas
                    y = nextY
                }
                canvas.drawText((index + 1).toString(), 44f, y, paint)
                canvas.drawText(formatItemTitleWithHsn(item, company.showHsnOnInvoice), 72f, y, paint)
                canvas.drawText(formatQuantity(item.quantity), 290f, y, paint)
                canvas.drawText("%.2f".format(item.baseUnitPrice), 340f, y, paint)
                canvas.drawText("${item.gstRatePercent.toInt()}%", 410f, y, paint)
                canvas.drawText("%.2f".format(item.total), 480f, y, paint)
                y += 20f
            }
        } else {
            // Summary row fallback
            canvas.drawText("1", 44f, y, paint)
            canvas.drawText(quotation.itemsSummary.ifBlank { "Quotation Estimate Items" }.take(35), 72f, y, paint)
            canvas.drawText("1", 290f, y, paint)
            canvas.drawText("%.2f".format(quotation.subtotal), 340f, y, paint)
            canvas.drawText("5%", 410f, y, paint)
            canvas.drawText("%.2f".format(quotation.grandTotal), 480f, y, paint)
            y += 20f
        }

        if (y > 700f) {
            pageNumber++
            val (nextPage, nextCanvas, nextY) = startContinuationPage(
                document = document,
                currentPage = page,
                pageNumber = pageNumber,
                accentHex = "#4F46E5",
                headerColorHex = "#4338CA",
                titleText = "QUOTATION",
                docNumber = quotation.quotationNumber,
                firmName = company.firmName,
                paint = paint,
                withTableHeader = false
            )
            page = nextPage
            canvas = nextCanvas
            y = nextY
        }

        y += 10f
        paint.color = Color.parseColor("#E2E8F0")
        canvas.drawLine(36f, y, 559f, y, paint)
        y += 20f

        paint.color = Color.parseColor("#334155")
        canvas.drawText("Taxable Subtotal:", 350f, y, paint)
        canvas.drawText("₹ %.2f".format(quotation.subtotal), 480f, y, paint)
        y += 18f

        canvas.drawText("Estimated GST Tax:", 350f, y, paint)
        canvas.drawText("₹ %.2f".format(quotation.taxAmount), 480f, y, paint)
        y += 18f

        paint.color = Color.parseColor("#4338CA")
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 12f
        canvas.drawText("ESTIMATED TOTAL:", 350f, y, paint)
        canvas.drawText("₹ %.2f".format(quotation.grandTotal), 480f, y, paint)

        // Footer
        paint.typeface = Typeface.DEFAULT
        paint.textSize = 8.5f
        paint.color = Color.parseColor("#94A3B8")
        canvas.drawText("This is an official estimate. Prices are subject to confirmation at order booking.", 36f, 800f, paint)

        document.finishPage(page)

        val quotesDir = PdfCacheUtils.getScratchDir(context, "quotations")
        val cleanNumber = PdfCacheUtils.sanitizeFilename(quotation.quotationNumber.replace("/", "_"))
        val pdfFile = File(quotesDir, "Quotation_${cleanNumber}_${safePartyTag(quotation.customerName)}.pdf")

        try {
            FileOutputStream(pdfFile).use { out ->
                document.writeTo(out)
            }
        } finally {
            document.close()
        }
        return pdfFile
    }

    fun generateCreditNotePdf(
        company: Company,
        creditNote: CreditNoteEntity,
        items: List<LineItem> = emptyList(),
        template: String = company.invoiceTemplate
    ): File {
        val htmlCnFile = File(PdfCacheUtils.getScratchDir(context, "credit_notes"), "${creditNote.creditNoteNumber.replace(Regex("[^A-Za-z0-9_-]"), "_")}.pdf")
        if (HtmlToPdfRenderer.renderHtmlToPdf(context, OfflinePdfTemplates.buildCreditNoteHtml(company, creditNote, items, template), htmlCnFile)) {
            return htmlCnFile
        }
        val document = PdfDocument()
        var pageNumber = 1
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, pageNumber).create()
        var page = document.startPage(pageInfo)
        var canvas: Canvas = page.canvas
        canvas.drawColor(Color.WHITE) // Solid white paper background
        val paint = Paint().apply { isAntiAlias = true }

        // Top Header Accent Bar (Ruby Udhar)
        paint.color = Color.parseColor("#EF4444")
        canvas.drawRect(0f, 0f, 595f, 12f, paint)

        // Company Firm Name & Address
        paint.color = Color.parseColor("#0F172A")
        paint.textSize = 20f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText(company.firmName, 36f, 48f, paint)

        paint.textSize = 10f
        paint.typeface = Typeface.DEFAULT
        paint.color = Color.parseColor("#64748B")
        canvas.drawText(company.address, 36f, 64f, paint)
        canvas.drawText(formatSellerGstinPhoneLine(company, includeState = false), 36f, 78f, paint)

        // Credit Note Header (Right aligned)
        paint.color = Color.parseColor("#DC2626")
        paint.textSize = 15f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("CREDIT NOTE", 440f, 48f, paint)

        paint.color = Color.parseColor("#334155")
        paint.textSize = 10f
        paint.typeface = Typeface.DEFAULT
        canvas.drawText("CN No: ${creditNote.creditNoteNumber}", 420f, 64f, paint)
        val dateStr = SimpleDateFormat("dd-MMM-yyyy", Locale.getDefault()).format(Date(creditNote.createdAt))
        canvas.drawText("Date: $dateStr", 420f, 78f, paint)
        if (creditNote.originalInvoiceNumber.isNotBlank()) {
            canvas.drawText("Original Bill: ${creditNote.originalInvoiceNumber}", 420f, 92f, paint)
        }

        // Divider
        paint.color = Color.parseColor("#E2E8F0")
        paint.strokeWidth = 1f
        canvas.drawLine(36f, 104f, 559f, 104f, paint)

        // Customer & Return Reason Details
        paint.color = Color.parseColor("#0F172A")
        paint.textSize = 11f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("CREDITED TO PARTY:", 36f, 124f, paint)

        paint.typeface = Typeface.DEFAULT
        paint.textSize = 10f
        canvas.drawText("Party Name: ${creditNote.customerName}", 36f, 140f, paint)
        canvas.drawText("Mobile: ${creditNote.customerPhone}", 36f, 154f, paint)
        canvas.drawText("Return Reason: ${creditNote.reason}", 36f, 168f, paint)
        if (creditNote.notes.isNotBlank()) {
            canvas.drawText("Remarks: ${creditNote.notes}", 36f, 182f, paint)
        }

        // Line Items Table Header
        val tableTop = if (creditNote.notes.isNotBlank()) 198f else 185f
        drawA4TableHeader(canvas, paint, tableTop, "#FEE2E2", "#991B1B", "Returned Goods / Items", "Credit (₹)")

        var y = tableTop + 38f
        paint.typeface = Typeface.DEFAULT
        paint.textSize = 9.5f
        paint.color = Color.parseColor("#0F172A")

        if (items.isNotEmpty()) {
            items.forEachIndexed { index, item ->
                if (y > 750f) {
                    pageNumber++
                    val (nextPage, nextCanvas, nextY) = startContinuationPage(
                        document = document,
                        currentPage = page,
                        pageNumber = pageNumber,
                        accentHex = "#EF4444",
                        headerColorHex = "#DC2626",
                        titleText = "CREDIT NOTE",
                        docNumber = creditNote.creditNoteNumber,
                        firmName = company.firmName,
                        paint = paint,
                        withTableHeader = true,
                        tableBgHex = "#FEE2E2",
                        tableTextHex = "#991B1B",
                        itemLabel = "Returned Goods / Items",
                        totalLabel = "Credit (₹)"
                    )
                    page = nextPage
                    canvas = nextCanvas
                    y = nextY
                }
                canvas.drawText((index + 1).toString(), 44f, y, paint)
                canvas.drawText(formatItemTitleWithHsn(item, company.showHsnOnInvoice), 72f, y, paint)
                canvas.drawText(formatQuantity(item.quantity), 290f, y, paint)
                canvas.drawText("%.2f".format(item.baseUnitPrice), 340f, y, paint)
                canvas.drawText("${item.gstRatePercent.toInt()}%", 410f, y, paint)
                canvas.drawText("%.2f".format(item.total), 480f, y, paint)
                y += 20f
            }
        } else {
            canvas.drawText("1", 44f, y, paint)
            canvas.drawText(creditNote.itemsSummary.ifBlank { "Returned Merchandise" }.take(35), 72f, y, paint)
            canvas.drawText("1", 290f, y, paint)
            canvas.drawText("%.2f".format(creditNote.subtotal), 340f, y, paint)
            canvas.drawText("5%", 410f, y, paint)
            canvas.drawText("%.2f".format(creditNote.totalAmount), 480f, y, paint)
            y += 20f
        }

        if (y > 700f) {
            pageNumber++
            val (nextPage, nextCanvas, nextY) = startContinuationPage(
                document = document,
                currentPage = page,
                pageNumber = pageNumber,
                accentHex = "#EF4444",
                headerColorHex = "#DC2626",
                titleText = "CREDIT NOTE",
                docNumber = creditNote.creditNoteNumber,
                firmName = company.firmName,
                paint = paint,
                withTableHeader = false
            )
            page = nextPage
            canvas = nextCanvas
            y = nextY
        }

        y += 10f
        paint.color = Color.parseColor("#E2E8F0")
        canvas.drawLine(36f, y, 559f, y, paint)
        y += 20f

        paint.color = Color.parseColor("#334155")
        canvas.drawText("Taxable Return Value:", 350f, y, paint)
        canvas.drawText("₹ %.2f".format(creditNote.subtotal), 480f, y, paint)
        y += 18f

        canvas.drawText("Reversed GST Tax:", 350f, y, paint)
        canvas.drawText("₹ %.2f".format(creditNote.taxAmount), 480f, y, paint)
        y += 18f

        paint.color = Color.parseColor("#DC2626")
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 12f
        canvas.drawText("TOTAL REFUND CREDIT:", 350f, y, paint)
        canvas.drawText("₹ %.2f".format(creditNote.totalAmount), 480f, y, paint)

        // Footer
        paint.typeface = Typeface.DEFAULT
        paint.textSize = 8.5f
        paint.color = Color.parseColor("#94A3B8")
        canvas.drawText("This credit note amount is credited directly to the customer ledger account.", 36f, 800f, paint)

        document.finishPage(page)

        val creditNotesDir = PdfCacheUtils.getScratchDir(context, "credit_notes")
        val cleanNumber = PdfCacheUtils.sanitizeFilename(creditNote.creditNoteNumber.replace("/", "_"))
        val pdfFile = File(creditNotesDir, "CreditNote_${cleanNumber}_${safePartyTag(creditNote.customerName)}.pdf")

        try {
            FileOutputStream(pdfFile).use { out ->
                document.writeTo(out)
            }
        } finally {
            document.close()
        }
        return pdfFile
    }

    fun generateShippingLabelPdf(company: Company, invoice: Invoice): File {
        val htmlLblFile = File(PdfCacheUtils.getScratchDir(context, "shipping_labels"), "label_${invoice.invoiceNumber.replace(Regex("[^A-Za-z0-9_-]"), "_")}.pdf")
        if (HtmlToPdfRenderer.renderHtmlToPdf(context, OfflinePdfTemplates.buildShippingLabelHtml(company, invoice), htmlLblFile, HtmlToPdfRenderer.PageSize.SHIPPING_LABEL_4X6)) {
            return htmlLblFile
        }
        val document = PdfDocument()
        // Standard 4" x 6" label (288 x 432 pt)
        val pageInfo = PdfDocument.PageInfo.Builder(288, 432, 1).create()
        val page = document.startPage(pageInfo)
        val canvas: Canvas = page.canvas
        canvas.drawColor(Color.WHITE) // Solid white label background
        val paint = Paint().apply { isAntiAlias = true }

        // Outer border
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1.5f
        paint.color = Color.parseColor("#0F172A")
        canvas.drawRect(8f, 8f, 280f, 424f, paint)
        paint.style = Paint.Style.FILL

        // 1. TOP HEADER: FROM (Merchant) & TO (Customer)
        paint.color = Color.parseColor("#0F172A")
        paint.textSize = 10.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("SHIP FROM: ${company.firmName.take(24)}", 14f, 26f, paint)

        paint.textSize = 7.5f
        paint.typeface = Typeface.DEFAULT
        paint.color = Color.parseColor("#475569")
        canvas.drawText(company.address.take(45), 14f, 38f, paint)
        canvas.drawText("Phone: ${company.phone} | GST: ${company.gstin.ifEmpty { "URP" }}", 14f, 49f, paint)

        // Horizontal separator
        paint.color = Color.parseColor("#0F172A")
        paint.strokeWidth = 1f
        canvas.drawLine(8f, 56f, 280f, 56f, paint)

        // 2. SHIP TO PARTY DETAILS (Prominent)
        paint.color = Color.parseColor("#64748B")
        paint.textSize = 7.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("SHIP TO / BUYER DETAILS", 14f, 70f, paint)

        paint.color = Color.parseColor("#0F172A")
        paint.textSize = 13f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText(invoice.customerName.take(24), 14f, 88f, paint)

        paint.textSize = 9.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Phone: ${invoice.customerPhone}", 14f, 102f, paint)

        paint.textSize = 8.5f
        paint.typeface = Typeface.DEFAULT
        paint.color = Color.parseColor("#334155")
        val addr = "Standard Delivery / Shipping Address"
        canvas.drawText(addr, 14f, 115f, paint)

        // Destination State & City Badge (Right side of Ship-To)
        paint.color = Color.parseColor("#F1F5F9")
        canvas.drawRect(190f, 64f, 274f, 120f, paint)
        paint.color = Color.parseColor("#0F172A")
        paint.textSize = 7f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("DESTINATION", 198f, 76f, paint)
        paint.textSize = 12f
        canvas.drawText(company.stateCode.ifEmpty { "IN" }, 198f, 96f, paint)
        paint.textSize = 8f
        paint.typeface = Typeface.DEFAULT
        canvas.drawText("STATE", 198f, 110f, paint)

        // Horizontal separator
        paint.color = Color.parseColor("#0F172A")
        paint.strokeWidth = 1f
        canvas.drawLine(8f, 126f, 280f, 126f, paint)

        // 3. PACKAGE / INVOICE METRICS
        paint.color = Color.parseColor("#64748B")
        paint.textSize = 7.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("PACKAGE CONTENTS & INVOICE REF", 14f, 140f, paint)

        paint.color = Color.parseColor("#0F172A")
        paint.textSize = 8.5f
        paint.typeface = Typeface.DEFAULT
        canvas.drawText("Invoice: ${invoice.invoiceNumber}", 14f, 154f, paint)
        val invDateRaw = invoice.invoiceDate?.take(10)?.takeIf { it.length == 10 }
        val dateStr = invDateRaw?.let {
            runCatching {
                val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(it)
                if (parsed != null) SimpleDateFormat("dd-MMM-yyyy", Locale.getDefault()).format(parsed) else it
            }.getOrNull()
        } ?: SimpleDateFormat("dd-MMM-yyyy", Locale.getDefault()).format(Date(invoice.createdAt))
        canvas.drawText("Date: $dateStr", 160f, 154f, paint)

        // Items list (up to 3 items)
        var itemY = 172f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 8f
        canvas.drawText("ITEM DESCRIPTION", 14f, itemY, paint)
        canvas.drawText("QTY", 230f, itemY, paint)
        itemY += 6f
        paint.color = Color.parseColor("#CBD5E1")
        canvas.drawLine(14f, itemY, 274f, itemY, paint)
        itemY += 12f

        paint.typeface = Typeface.DEFAULT
        paint.color = Color.parseColor("#0F172A")
        paint.textSize = 8f
        val displayItems = invoice.items.take(3)
        if (displayItems.isNotEmpty()) {
            displayItems.forEach { item ->
                canvas.drawText(item.title.take(30), 14f, itemY, paint)
                canvas.drawText("${formatQuantity(item.quantity)} ${item.unit.ifBlank { "PCS" }.uppercase()}", 230f, itemY, paint)
                itemY += 14f
            }
        } else {
            canvas.drawText("General Merchandise / Order Items", 14f, itemY, paint)
            canvas.drawText("1 PKG", 230f, itemY, paint)
            itemY += 14f
        }

        // Horizontal separator
        paint.color = Color.parseColor("#0F172A")
        paint.strokeWidth = 1f
        canvas.drawLine(8f, 240f, 280f, 240f, paint)

        // 4. TRANSPORT / LOGISTICS DETAILS (Dotted blanks for dispatch crew)
        paint.color = Color.parseColor("#64748B")
        paint.textSize = 7.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("DISPATCH & CARRIER DETAILS", 14f, 255f, paint)

        paint.typeface = Typeface.DEFAULT
        paint.color = Color.parseColor("#334155")
        paint.textSize = 8f
        canvas.drawText("Transport / Courier: ____________________________", 14f, 272f, paint)
        canvas.drawText("Tracking / LR No: ____________________________", 14f, 290f, paint)
        canvas.drawText("No. of Boxes / Bags: ______   Weight: _______ kg", 14f, 308f, paint)

        // Horizontal separator
        paint.color = Color.parseColor("#0F172A")
        paint.strokeWidth = 1f
        canvas.drawLine(8f, 322f, 280f, 322f, paint)

        // 5. PAYMENT STATUS BADGE (Large & Clear for delivery agents)
        val isPaid = invoice.status.name.equals("PAID", ignoreCase = true)
        if (isPaid) {
            paint.color = Color.parseColor("#DCFCE7") // Light green
            canvas.drawRect(14f, 332f, 274f, 372f, paint)
            paint.color = Color.parseColor("#166534") // Dark green
            paint.textSize = 14f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText("✔ PREPAID - DO NOT COLLECT CASH", 22f, 356f, paint)
        } else {
            paint.color = Color.parseColor("#FEE2E2") // Light red
            canvas.drawRect(14f, 332f, 274f, 372f, paint)
            paint.color = Color.parseColor("#991B1B") // Dark red
            paint.textSize = 12f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText("⚠ C.O.D. PENDING: ₹ %.2f".format(invoice.grandTotal), 22f, 356f, paint)
        }

        // Tracking Barcode visual representation
        paint.color = Color.parseColor("#0F172A")
        for (i in 0 until 40) {
            val barX = 24f + (i * 6f)
            val barW = if (i % 3 == 0) 3.5f else 1.8f
            canvas.drawRect(barX, 384f, barX + barW, 404f, paint)
        }
        paint.textSize = 7f
        paint.typeface = Typeface.DEFAULT
        canvas.drawText("*${invoice.invoiceNumber.replace("-", "")}*", 100f, 416f, paint)

        document.finishPage(page)

        val labelsDir = PdfCacheUtils.getScratchDir(context, "shipping_labels")
        val cleanNumber = invoice.invoiceNumber.replace("/", "_")
        val pdfFile = File(labelsDir, "ShippingLabel_$cleanNumber.pdf")

        try {
            FileOutputStream(pdfFile).use { out ->
                document.writeTo(out)
            }
        } finally {
            document.close()
        }
        return pdfFile
    }

    fun generatePaymentReceiptPdf(
        company: Company,
        receiptNumber: String,
        customerName: String,
        customerPhone: String,
        amount: Double,
        paymentMode: String,
        referenceNo: String = "",
        notes: String = "",
        createdAt: Long = System.currentTimeMillis()
    ): File {
        val htmlPayFile = File(PdfCacheUtils.getScratchDir(context, "receipts"), "${receiptNumber.replace(Regex("[^A-Za-z0-9_-]"), "_")}.pdf")
        val payHtml = OfflinePdfTemplates.buildPaymentReceiptHtml(
            company = company,
            receiptNumber = receiptNumber,
            customerName = customerName,
            customerPhone = customerPhone,
            amount = amount,
            paymentMode = paymentMode,
            invoiceNumber = referenceNo,
            notes = notes,
            dateMillis = createdAt
        )
        if (HtmlToPdfRenderer.renderHtmlToPdf(context, payHtml, htmlPayFile)) {
            return htmlPayFile
        }
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = document.startPage(pageInfo)
        val canvas: Canvas = page.canvas
        canvas.drawColor(Color.WHITE) // Solid white receipt background
        val paint = Paint().apply { isAntiAlias = true }

        // Top Header Accent Bar (Emerald Jama)
        paint.color = Color.parseColor("#10B981")
        canvas.drawRect(0f, 0f, 595f, 12f, paint)

        // Company Firm Name & Tagline
        paint.color = Color.parseColor("#0F172A")
        paint.textSize = 20f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText(company.firmName, 36f, 48f, paint)

        paint.textSize = 10f
        paint.typeface = Typeface.DEFAULT
        paint.color = Color.parseColor("#64748B")
        canvas.drawText(company.address, 36f, 64f, paint)
        canvas.drawText(formatSellerGstinPhoneLine(company, includeState = false), 36f, 78f, paint)

        // Receipt Header
        paint.color = Color.parseColor("#059669")
        paint.textSize = 16f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("PAYMENT RECEIPT", 400f, 48f, paint)

        paint.color = Color.parseColor("#334155")
        paint.textSize = 10f
        paint.typeface = Typeface.DEFAULT
        canvas.drawText("Receipt No: $receiptNumber", 400f, 64f, paint)
        val dateStr = SimpleDateFormat("dd-MMM-yyyy", Locale.getDefault()).format(Date(createdAt))
        canvas.drawText("Date: $dateStr", 400f, 78f, paint)

        // Divider
        paint.color = Color.parseColor("#E2E8F0")
        paint.strokeWidth = 1f
        canvas.drawLine(36f, 94f, 559f, 94f, paint)

        // Received From
        paint.color = Color.parseColor("#0F172A")
        paint.textSize = 11f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("RECEIVED WITH THANKS FROM:", 36f, 114f, paint)

        paint.typeface = Typeface.DEFAULT
        paint.textSize = 10f
        canvas.drawText("Party Name: $customerName", 36f, 130f, paint)
        canvas.drawText("Phone: $customerPhone", 36f, 144f, paint)

        // Amount Box
        paint.color = Color.parseColor("#ECFDF5")
        canvas.drawRect(36f, 170f, 559f, 230f, paint)
        paint.color = Color.parseColor("#065F46")
        paint.textSize = 14f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("AMOUNT RECEIVED: ₹ %.2f".format(amount), 50f, 204f, paint)

        // Payment details
        paint.color = Color.parseColor("#1E293B")
        paint.textSize = 10f
        paint.typeface = Typeface.DEFAULT
        canvas.drawText("Payment Mode: $paymentMode", 36f, 260f, paint)
        if (referenceNo.isNotBlank()) {
            canvas.drawText("Transaction Ref / Cheque No: $referenceNo", 36f, 280f, paint)
        }
        if (notes.isNotBlank()) {
            canvas.drawText("Notes: $notes", 36f, 300f, paint)
        }

        // Signature
        paint.color = Color.parseColor("#64748B")
        canvas.drawText("Authorized Signatory for ${company.firmName}", 380f, 360f, paint)

        document.finishPage(page)

        val receiptsDir = PdfCacheUtils.getScratchDir(context, "receipts")
        val cleanNumber = PdfCacheUtils.sanitizeFilename(receiptNumber.replace("/", "_"))
        val pdfFile = File(receiptsDir, "Receipt_${cleanNumber}_${safePartyTag(customerName)}.pdf")

        try {
            FileOutputStream(pdfFile).use { out ->
                document.writeTo(out)
            }
        } finally {
            document.close()
        }
        return pdfFile
    }

    fun getFileProviderUri(file: File) = FileProvider.getUriForFile(
        context,
        "${context.packageName}.provider",
        file
    )
}

