package com.digitalchopda.app.core.document

import com.digitalchopda.shared.data.local.entity.CreditNoteEntity
import com.digitalchopda.shared.data.local.entity.QuotationEntity
import com.digitalchopda.shared.domain.model.Company
import com.digitalchopda.shared.domain.model.Invoice
import com.digitalchopda.shared.domain.model.LineItem
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Self-contained HTML/CSS templates mirroring backend/src/pdf/ so offline
 * APK PDFs match the Web Dashboard & online Puppeteer PDFs across ALL document types.
 */
object OfflinePdfTemplates {

    private val inrFormat: NumberFormat
        get() = NumberFormat.getNumberInstance(Locale("en", "IN")).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }

    private fun fmtInr(value: Double): String = inrFormat.format(value)

    private fun esc(raw: String?): String {
        if (raw.isNullOrEmpty()) return ""
        return buildString(raw.length) {
            for (ch in raw) {
                when (ch) {
                    '&' -> append("&amp;")
                    '<' -> append("&lt;")
                    '>' -> append("&gt;")
                    '"' -> append("&quot;")
                    '\'' -> append("&#39;")
                    else -> append(ch)
                }
            }
        }
    }

    private fun formatDateGb(isoOrNull: String?, fallbackMillis: Long): String {
        val raw = isoOrNull?.trim()?.take(10)
        if (raw != null && raw.length == 10 && raw[4] == '-' && raw[7] == '-') {
            val parts = raw.split("-")
            if (parts.size == 3) return "${parts[2]}/${parts[1]}/${parts[0]}"
        }
        return SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(fallbackMillis))
    }

    private fun isSafeImageSrc(raw: String?): Boolean {
        val trimmed = raw?.trim() ?: return false
        return trimmed.startsWith("data:image", ignoreCase = true) ||
            trimmed.startsWith("http://", ignoreCase = true) ||
            trimmed.startsWith("https://", ignoreCase = true)
    }

    private fun buildInlineQrSvg(upiUri: String, sizePx: Int = 88): String {
        val matrix = runCatching {
            com.digitalchopda.app.core.payment.UpiPaymentUtils.generateQrBitMatrix(upiUri, 0)
        }.getOrNull() ?: return ""
        val w = matrix.width
        val h = matrix.height
        if (w <= 0 || h <= 0) return ""
        val sb = StringBuilder()
        sb.append("""<svg xmlns="http://www.w3.org/2000/svg" width="$sizePx" height="$sizePx" viewBox="0 0 $w $h" shape-rendering="crispEdges">""")
        sb.append("""<rect width="$w" height="$h" fill="#ffffff"/>""")
        for (y in 0 until h) {
            for (x in 0 until w) {
                if (matrix.get(x, y)) {
                    sb.append("""<rect x="$x" y="$y" width="1" height="1" fill="#0f172a"/>""")
                }
            }
        }
        sb.append("</svg>")
        return sb.toString()
    }

    private fun buildUpiQrBlockHtml(company: Company, amount: Double, note: String): String {
        val vpa = company.upiVpa.trim()
        if (!company.showUpiQrOnInvoice || vpa.isBlank()) return ""
        val qrAmount = if (amount > 0.01) amount else 0.0
        val upiUri = com.digitalchopda.shared.core.payment.UpiPaymentUtils.buildUpiUri(
            vpa = vpa,
            firmName = company.firmName,
            amount = qrAmount,
            note = note
        )
        val svg = buildInlineQrSvg(upiUri, 84)
        return """
            <div style="display:flex;align-items:center;gap:10px;margin-top:8px;padding:6px;border:1px solid #e2e8f0;border-radius:6px;background:#ffffff;width:fit-content;">
                ${if (svg.isNotBlank()) """<div style="line-height:0;border:1px solid #cbd5e1;padding:3px;background:#fff;">$svg</div>""" else ""}
                <div style="font-size:9.5px;color:#334155;line-height:1.4;">
                    <div style="font-weight:700;color:#0f172a;">Scan &amp; Pay via UPI</div>
                    <div><strong>UPI ID:</strong> ${esc(vpa)}</div>
                    ${if (qrAmount > 0.01) """<div>Amount: <strong>₹ ${fmtInr(qrAmount)}</strong></div>""" else ""}
                </div>
            </div>
        """.trimIndent()
    }

    private fun logoHtml(company: Company): String {
        val src = company.logoImage.trim()
        if (!isSafeImageSrc(src)) return ""
        return """<img src="${esc(src)}" alt="Logo" style="max-height:48px;max-width:120px;object-fit:contain;margin-bottom:4px;display:block;"/>"""
    }

    private fun signatureBlockHtml(company: Company, label: String): String {
        val src = company.signatureImage.trim()
        val img = if (isSafeImageSrc(src)) {
            """<img src="${esc(src)}" alt="Signature" style="max-height:40px;max-width:140px;object-fit:contain;display:inline-block;"/>"""
        } else ""
        val lineStyle = if (img.isNotEmpty()) """ style="margin-top:4px;"""" else ""
        return """<div class="sig">$img<div class="line"$lineStyle>${esc(label)}</div></div>"""
    }

    private fun normalizeTemplate(template: String?): String = when (template?.trim()?.lowercase()) {
        "modern" -> "modern"
        "standard" -> "standard"
        "payments" -> "payments"
        else -> "spreadsheet"
    }

    private fun baseCss(accent: String, pageRule: String = "size: A4; margin: 12mm;", template: String = "standard"): String {
        val variantCss = when (normalizeTemplate(template)) {
            "spreadsheet" -> """
                .sheet { border: 1.5px solid #334155; border-radius: 0; }
                .header { background: #ffffff; border-bottom: 1.5px solid #334155; }
                .grid-2 { border-bottom: 1.5px solid #334155; }
                .grid-2 > div + div { border-left: 1.5px solid #334155; }
                table.items th { background: #e2e8f0; color: #0f172a; border: 1px solid #64748b; }
                table.items td { border: 1px solid #94a3b8; }
                .summary-wrap { border-top: 1.5px solid #334155; }
                .totals .grand { border-top: 2px solid #0f172a; color: #0f172a; }
            """.trimIndent()
            "modern" -> """
                .sheet { border: 1px solid #ccfbf1; border-radius: 10px; }
                .header { border-top: 8px solid #0f766e; background: #f0fdfa; border-bottom: 1px solid #99f6e4; }
                table.items th { background: #0f766e; color: #ffffff; border-bottom: none; }
                table.items tbody tr:nth-child(even) td { background: #f0fdfa; }
                table.items td { border-bottom: 1px solid #e2e8f0; }
                .totals .grand { border-top: 2px solid #0f766e; color: #0f766e; }
            """.trimIndent()
            "payments" -> """
                .sheet { border: 1.5px solid #bfdbfe; border-radius: 8px; }
                .header { border-top: 6px solid #1d4ed8; background: #eff6ff; border-bottom: 2px solid #1d4ed8; }
                table.items th { background: #dbeafe; color: #1e3a8a; border-bottom: 1.5px solid #93c5fd; }
                .payment-callout { background: #eff6ff; border: 1px solid #93c5fd; border-left: 4px solid #1d4ed8; border-radius: 6px; padding: 8px 12px; }
                .totals .grand { border-top: 2px solid #1d4ed8; color: #1d4ed8; }
            """.trimIndent()
            else -> """
                .sheet { border: 2px solid #475569; border-radius: 2px; }
                .header { background: #f8fafc; border-bottom: 2px solid #334155; }
                table.items th { background: #f1f5f9; color: #1e293b; border-top: 1px solid #94a3b8; border-bottom: 1.5px solid #475569; }
                table.items td { border-bottom: 1px solid #cbd5e1; }
                .totals .grand { border-top: 1.5px solid #1e293b; border-bottom: 3px double #1e293b; color: #0f172a; }
            """.trimIndent()
        }
        return """
        @page { $pageRule }
        * { box-sizing: border-box; }
        body {
            font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Helvetica, Arial, sans-serif;
            color: #0f172a; background: #ffffff; margin: 0; padding: 0; font-size: 11.5px; line-height: 1.45;
        }
        .sheet { width: 100%; border: 1px solid #cbd5e1; border-radius: 8px; overflow: hidden; }
        .header { display: flex; justify-content: space-between; align-items: flex-start; padding: 14px 18px; border-bottom: 2px solid $accent; background: #f8fafc; }
        .brand h1 { margin: 0 0 3px 0; font-size: 18px; font-weight: 800; color: #0f172a; }
        .brand .meta { font-size: 10.5px; color: #475569; }
        .doc-title { text-align: right; }
        .doc-title .pill { display: inline-block; background: $accent; color: #fff; font-weight: 800; font-size: 11px; letter-spacing: 0.6px; padding: 4px 10px; border-radius: 4px; text-transform: uppercase; }
        .doc-title .num { margin-top: 5px; font-size: 13px; font-weight: 800; font-family: monospace; color: #0f172a; }
        .doc-title .dt { font-size: 10.5px; color: #475569; }
        .grid-2 { display: flex; border-bottom: 1px solid #e2e8f0; }
        .grid-2 > div { flex: 1; padding: 10px 18px; }
        .grid-2 > div + div { border-left: 1px solid #e2e8f0; }
        .label { font-size: 9.5px; font-weight: 700; text-transform: uppercase; letter-spacing: 0.4px; color: #64748b; margin-bottom: 3px; }
        .party-name { font-size: 13px; font-weight: 700; color: #0f172a; }
        table.items { width: 100%; border-collapse: collapse; font-size: 10.8px; }
        table.items th { background: #f1f5f9; color: #334155; font-weight: 700; padding: 7px 8px; border-bottom: 1px solid #cbd5e1; text-align: left; }
        table.items td { padding: 7px 8px; border-bottom: 1px solid #e2e8f0; vertical-align: top; }
        .num-col { text-align: right; font-variant-numeric: tabular-nums; white-space: nowrap; }
        .summary-wrap { display: flex; justify-content: space-between; padding: 12px 18px; gap: 16px; border-top: 1px solid #cbd5e1; }
        .notes { flex: 1; font-size: 10.5px; color: #475569; }
        .totals { width: 250px; font-size: 11px; }
        .totals .row { display: flex; justify-content: space-between; padding: 3px 0; }
        .totals .grand { border-top: 1.5px solid $accent; margin-top: 4px; padding-top: 6px; font-size: 13.5px; font-weight: 800; color: $accent; }
        .footer { display: flex; justify-content: space-between; align-items: flex-end; padding: 10px 18px 14px 18px; border-top: 1px solid #e2e8f0; font-size: 10px; color: #64748b; }
        .sig { text-align: right; }
        .sig .line { margin-top: 28px; border-top: 1px solid #94a3b8; padding-top: 3px; font-weight: 700; color: #334155; min-width: 140px; }
        .badge { display: inline-block; padding: 2px 7px; border-radius: 4px; font-size: 9.5px; font-weight: 700; background: #e2e8f0; color: #334155; }
        $variantCss
        """.trimIndent()
    }

    private fun buildItemsRows(items: List<LineItem>, isInterState: Boolean): String {
        if (items.isEmpty()) {
            return """<tr><td colspan="6" style="text-align:center;color:#64748b;padding:16px;">No line items</td></tr>"""
        }
        return items.mapIndexed { idx, it ->
            val base = it.quantity * it.unitPrice
            val disc = when {
                it.discountAmount > 0.0 -> it.discountAmount
                it.discountPercent > 0.0 -> base * (it.discountPercent / 100.0)
                else -> 0.0
            }
            val taxable = (base - disc).coerceAtLeast(0.0)
            val tax = taxable * (it.gstRatePercent / 100.0)
            val lineTotal = taxable + tax
            val gstLabel = if (isInterState) "IGST ${it.gstRatePercent.toInt()}%" else "${it.gstRatePercent.toInt()}% GST"
            """
            <tr>
                <td>${idx + 1}</td>
                <td><strong>${esc(it.title)}</strong>${if (it.sku.isNotBlank()) """<div style="font-size:9.5px;color:#64748b;">SKU/HSN: ${esc(it.sku)}</div>""" else ""}</td>
                <td class="num-col">${if (it.quantity % 1.0 == 0.0) it.quantity.toInt() else it.quantity} ${esc(it.unit)}</td>
                <td class="num-col">₹ ${fmtInr(it.unitPrice)}</td>
                <td class="num-col">${esc(gstLabel)}</td>
                <td class="num-col"><strong>₹ ${fmtInr(lineTotal)}</strong></td>
            </tr>
            """.trimIndent()
        }.joinToString("\n")
    }

    fun buildInvoiceHtml(
        company: Company,
        invoice: Invoice,
        documentTitle: String = "TAX INVOICE",
        partyLabel: String = "BILL TO:",
        template: String = company.invoiceTemplate
    ): String = OfflineInvoiceHtmlTemplates.buildInvoiceHtml(
        company = company,
        invoice = invoice,
        documentTitle = documentTitle,
        partyLabel = partyLabel,
        template = template
    )

    private fun buildInvoiceHtmlLegacy(
        company: Company,
        invoice: Invoice,
        documentTitle: String = "TAX INVOICE",
        partyLabel: String = "BILL TO:",
        template: String = company.invoiceTemplate
    ): String {
        val dateStr = formatDateGb(invoice.invoiceDate, invoice.createdAt)
        val isInter = invoice.igst > 0.0
        val due = (invoice.grandTotal - invoice.paidAmount).coerceAtLeast(0.0)
        val normalizedTemplate = normalizeTemplate(template)
        val accentHex = when (normalizedTemplate) {
            "modern" -> "#0f766e"
            "standard" -> "#1e293b"
            "payments" -> "#1d4ed8"
            else -> if (documentTitle.contains("PURCHASE", ignoreCase = true)) "#0369a1" else "#1e293b"
        }
        val cleanPartyLabel = partyLabel.trim().removeSuffix(":").ifBlank { "Bill To" }
        val taxRows = if (isInter) {
            """<div class="row"><span>IGST</span><span>₹ ${fmtInr(invoice.igst)}</span></div>"""
        } else {
            """<div class="row"><span>CGST</span><span>₹ ${fmtInr(invoice.cgst)}</span></div>
               <div class="row"><span>SGST</span><span>₹ ${fmtInr(invoice.sgst)}</span></div>"""
        }
        val showHsn = company.showHsnOnInvoice
        val showDisc = company.showDiscountOnInvoice
        val hasBank = company.bankName.isNotBlank() || company.bankAccountNo.isNotBlank() || company.bankIfsc.isNotBlank()
        val notesText = company.invoiceNotes.ifBlank { company.termsAndConditions }.trim()
        val itemsRowsHtml = invoice.items.mapIndexed { idx, it ->
            val taxPct = if (it.gstRatePercent % 1.0 == 0.0) "${it.gstRatePercent.toInt()}%" else "${it.gstRatePercent}%"
            val hsnCell = if (showHsn && it.sku.isNotBlank()) """<div style="font-size:9px;color:#64748b;">HSN/SKU: ${esc(it.sku)}</div>""" else ""
            val discCell = if (showDisc && it.discountValue > 0.005) """<div style="font-size:9px;color:#15803d;">Disc: ₹${fmtInr(it.discountValue)}</div>""" else ""
            val taxInfo = if (isInter) "IGST $taxPct" else "$taxPct"
            """
            <tr>
                <td style="text-align:center;color:#64748b;">${idx + 1}</td>
                <td><strong>${esc(it.title)}</strong>$hsnCell$discCell</td>
                <td class="num-col">${fmtInr(it.quantity).removeSuffix(".00")} ${esc(it.unit)}</td>
                <td class="num-col">₹ ${fmtInr(it.baseUnitPrice)}</td>
                <td class="num-col">$taxInfo</td>
                <td class="num-col"><strong>₹ ${fmtInr(it.total)}</strong></td>
            </tr>
            """.trimIndent()
        }.joinToString("\n")
        val prevBalanceRows = if (company.showPreviousBalance && due > 0.01) {
            """<div class="row" style="color:#475569;"><span>This Bill Due</span><span>₹ ${fmtInr(due)}</span></div>"""
        } else ""
        val paymentSummaryBlock = if (normalizedTemplate == "payments") {
            """<div class="payment-callout">
                    <div class="label" style="color:#1e40af;">Payment Summary</div>
                    <div>Status: <span class="badge" style="background:#dbeafe;color:#1e3a8a;">${esc(invoice.status.name)}</span> &nbsp; Mode: <strong>${esc(invoice.paymentMode.name)}</strong></div>
                    <div style="margin-top:2px;">Paid: <strong>₹ ${fmtInr(invoice.paidAmount)}</strong></div>
                    <div style="font-size:12.5px;margin-top:2px;">Balance Due: <strong style="color:${if (due > 0.01) "#dc2626" else "#059669"};">₹ ${fmtInr(due)}</strong></div>
                </div>"""
        } else {
            """<div>
                    <div class="label">Payment Summary</div>
                    <div>Status: <span class="badge">${esc(invoice.status.name)}</span></div>
                    <div>Paid: <strong>₹ ${fmtInr(invoice.paidAmount)}</strong></div>
                    <div>Balance Due: <strong style="color:${if (due > 0.01) "#dc2626" else "#059669"};">₹ ${fmtInr(due)}</strong></div>
                </div>"""
        }
        return """<!DOCTYPE html><html><head><meta charset="UTF-8"/><style>${baseCss(accentHex, template = normalizedTemplate)}</style></head><body>
        <div class="sheet">
            <div class="header">
                <div class="brand">
                    ${logoHtml(company)}
                    <h1>${esc(company.firmName)}</h1>
                    <div class="meta">${esc(company.address)}<br/>
                        ${if (company.gstin.isNotBlank()) "GSTIN: <strong>${esc(company.gstin)}</strong>" else ""}${if (company.showMobileOnInvoice && company.phone.isNotBlank()) "${if (company.gstin.isNotBlank()) " &nbsp;|&nbsp; " else ""}Phone: ${esc(company.phone)}" else ""}
                    </div>
                </div>
                <div class="doc-title">
                    <span class="pill">${esc(documentTitle)}</span>
                    <div class="num">${esc(invoice.invoiceNumber)}</div>
                    <div class="dt">Date: $dateStr</div>
                </div>
            </div>
            <div class="grid-2">
                <div>
                    <div class="label">${esc(cleanPartyLabel)}</div>
                    <div class="party-name">${esc(invoice.customerName.ifBlank { "Walk-in Customer" })}</div>
                    ${if (invoice.customerPhone.isNotBlank()) """<div>Phone: ${esc(invoice.customerPhone)}</div>""" else ""}
                    ${if (!invoice.billingAddress.isNullOrBlank()) """<div>${esc(invoice.billingAddress)}</div>""" else ""}
                    ${if (invoice.customerGstin.isNotBlank()) """<div>GSTIN: ${esc(invoice.customerGstin)}</div>""" else ""}
                </div>
                $paymentSummaryBlock
            </div>
            <table class="items">
                <thead><tr><th style="width:28px;">#</th><th>Item / Description</th><th class="num-col">Qty</th><th class="num-col">Rate</th><th class="num-col">Tax</th><th class="num-col">Amount</th></tr></thead>
                <tbody>$itemsRowsHtml</tbody>
            </table>
            <div class="summary-wrap">
                <div class="notes">
                    ${if (hasBank) """<div style="font-size:10px;color:#334155;margin-bottom:6px;"><strong>Bank Details:</strong> ${esc(company.bankName)}${if (company.bankAccountNo.isNotBlank()) " · A/C ${esc(company.bankAccountNo)}" else ""}${if (company.bankIfsc.isNotBlank()) " · IFSC ${esc(company.bankIfsc)}" else ""}</div>""" else ""}
                    ${buildUpiQrBlockHtml(company, if (due > 0.01) due else invoice.grandTotal, "Bill ${invoice.invoiceNumber}")}
                    ${if (notesText.isNotBlank()) """<div style="margin-top:6px;font-size:9.5px;color:#475569;"><strong>Terms / Notes:</strong> ${esc(notesText)}</div>""" else ""}
                </div>
                <div class="totals">
                    <div class="row"><span>Taxable Subtotal</span><span>₹ ${fmtInr(invoice.subtotal)}</span></div>
                    $taxRows
                    ${if (showDisc && invoice.discountAmount > 0.005) """<div class="row" style="color:#15803d;"><span>Discount</span><span>-₹ ${fmtInr(invoice.discountAmount)}</span></div>""" else ""}
                    ${if (invoice.roundOff != 0.0) """<div class="row"><span>Round Off</span><span>₹ ${fmtInr(invoice.roundOff)}</span></div>""" else ""}
                    <div class="row grand"><span>Grand Total</span><span>₹ ${fmtInr(invoice.grandTotal)}</span></div>
                    $prevBalanceRows
                </div>
            </div>
            <div class="footer">
                <div>Generated offline by DigitalChopda</div>
                ${signatureBlockHtml(company, "For ${company.firmName}")}
            </div>
        </div></body></html>"""
    }

    fun buildQuotationHtml(
        company: Company,
        quotation: QuotationEntity,
        items: List<LineItem>,
        template: String = company.invoiceTemplate
    ): String = OfflineSecondaryDocHtmlTemplates.buildQuotationHtml(
        company = company,
        quotation = quotation,
        items = items,
        template = template
    )

    private fun buildQuotationHtmlLegacy(
        company: Company,
        quotation: QuotationEntity,
        items: List<LineItem>,
        template: String = company.invoiceTemplate
    ): String {
        val dateStr = formatDateGb(quotation.quotationDate, quotation.createdAt)
        val isProforma = quotation.docType.equals("proforma", ignoreCase = true)
        val title = if (isProforma) "Pro-Forma Invoice" else "Quotation Estimate"
        val normalizedTemplate = normalizeTemplate(template)
        val accent = when (normalizedTemplate) {
            "modern" -> "#0f766e"
            "payments" -> "#1d4ed8"
            else -> if (isProforma) "#4338ca" else "#1d4ed8"
        }
        val isInter = false
        val halfTax = quotation.taxAmount / 2.0
        val shipState = quotation.shippingState?.takeIf { it.isNotBlank() } ?: quotation.billingState?.takeIf { it.isNotBlank() } ?: company.stateCode
        return """<!DOCTYPE html><html><head><meta charset="UTF-8"/><style>${baseCss(accent, template = normalizedTemplate)}</style></head><body>
        <div class="sheet">
            <div class="header">
                <div class="brand">
                    ${logoHtml(company)}
                    <h1>${esc(company.firmName)}</h1>
                    <div class="meta">${esc(company.address)}<br/>
                        ${if (company.gstin.isNotBlank()) "GSTIN: <strong>${esc(company.gstin)}</strong> &nbsp;|&nbsp; " else ""}Phone: ${esc(company.phone)}
                    </div>
                </div>
                <div class="doc-title">
                    <span class="pill">$title</span>
                    <div class="num">${esc(quotation.quotationNumber)}</div>
                    <div class="dt">Date: $dateStr</div>
                </div>
            </div>
            <div class="grid-2">
                <div>
                    <div class="label">Prepared For</div>
                    <div class="party-name">${esc(quotation.customerName.ifBlank { "Prospect" })}</div>
                    ${if (quotation.customerPhone.isNotBlank()) """<div>Phone: ${esc(quotation.customerPhone)}</div>""" else ""}
                    ${if (!quotation.billingAddress.isNullOrBlank()) """<div>${esc(quotation.billingAddress)}</div>""" else ""}
                </div>
                <div>
                    <div class="label">Estimate Details</div>
                    <div>Status: <span class="badge">${esc(quotation.status)}</span></div>
                    <div>State: ${esc(shipState)}</div>
                </div>
            </div>
            <table class="items">
                <thead><tr><th style="width:28px;">#</th><th>Item / Description</th><th class="num-col">Qty</th><th class="num-col">Rate</th><th class="num-col">Tax</th><th class="num-col">Amount</th></tr></thead>
                <tbody>${buildItemsRows(items, isInter)}</tbody>
            </table>
            <div class="summary-wrap">
                <div class="notes">${if (quotation.itemsSummary.isNotBlank()) """<div class="label">Summary</div><div>${esc(quotation.itemsSummary)}</div>""" else ""}</div>
                <div class="totals">
                    <div class="row"><span>Subtotal</span><span>₹ ${fmtInr(quotation.subtotal)}</span></div>
                    <div class="row"><span>CGST</span><span>₹ ${fmtInr(halfTax)}</span></div>
                    <div class="row"><span>SGST</span><span>₹ ${fmtInr(halfTax)}</span></div>
                    <div class="row grand"><span>Estimated Total</span><span>₹ ${fmtInr(quotation.grandTotal)}</span></div>
                </div>
            </div>
            <div class="footer">
                <div>This is a quotation estimate and not a tax invoice.</div>
                ${signatureBlockHtml(company, "For ${company.firmName}")}
            </div>
        </div></body></html>"""
    }

    fun buildCreditNoteHtml(
        company: Company,
        cn: CreditNoteEntity,
        items: List<LineItem>,
        template: String = company.invoiceTemplate
    ): String = OfflineSecondaryDocHtmlTemplates.buildCreditNoteHtml(
        company = company,
        creditNote = cn,
        items = items,
        template = template
    )

    private fun buildCreditNoteHtmlLegacy(
        company: Company,
        cn: CreditNoteEntity,
        items: List<LineItem>,
        template: String = company.invoiceTemplate
    ): String {
        val dateStr = formatDateGb(null, cn.createdAt)
        val normalizedTemplate = normalizeTemplate(template)
        val accent = when (normalizedTemplate) {
            "modern" -> "#0f766e"
            "payments" -> "#1d4ed8"
            else -> "#7c3aed"
        }
        val rows = if (items.isNotEmpty()) buildItemsRows(items, false)
        else """<tr><td>1</td><td><strong>${esc(cn.itemsSummary.ifBlank { "Sales Return" })}</strong></td><td class="num-col">—</td><td class="num-col">—</td><td class="num-col">—</td><td class="num-col"><strong>₹ ${fmtInr(cn.totalAmount)}</strong></td></tr>"""
        return """<!DOCTYPE html><html><head><meta charset="UTF-8"/><style>${baseCss(accent, template = normalizedTemplate)}</style></head><body>
        <div class="sheet">
            <div class="header">
                <div class="brand">
                    ${logoHtml(company)}
                    <h1>${esc(company.firmName)}</h1>
                    <div class="meta">${esc(company.address)}<br/>
                        ${if (company.gstin.isNotBlank()) "GSTIN: <strong>${esc(company.gstin)}</strong> &nbsp;|&nbsp; " else ""}Phone: ${esc(company.phone)}
                    </div>
                </div>
                <div class="doc-title">
                    <span class="pill">Credit Note / Sales Return</span>
                    <div class="num">${esc(cn.creditNoteNumber)}</div>
                    <div class="dt">Date: $dateStr</div>
                </div>
            </div>
            <div class="grid-2">
                <div>
                    <div class="label">Return From Customer</div>
                    <div class="party-name">${esc(cn.customerName.ifBlank { "Customer" })}</div>
                    ${if (cn.customerPhone.isNotBlank()) """<div>Phone: ${esc(cn.customerPhone)}</div>""" else ""}
                </div>
                <div>
                    <div class="label">Credit Note Details</div>
                    <div>Reason: <strong>${esc(cn.reason)}</strong></div>
                    ${if (cn.originalInvoiceNumber.isNotBlank()) """<div>Original Invoice: <strong>${esc(cn.originalInvoiceNumber)}</strong></div>""" else ""}
                </div>
            </div>
            <table class="items">
                <thead><tr><th style="width:28px;">#</th><th>Item Returned</th><th class="num-col">Qty</th><th class="num-col">Rate</th><th class="num-col">Tax</th><th class="num-col">Amount</th></tr></thead>
                <tbody>$rows</tbody>
            </table>
            <div class="summary-wrap">
                <div class="notes">${if (cn.notes.isNotBlank()) """<div class="label">Remarks</div><div>${esc(cn.notes)}</div>""" else "This credit note amount is credited to the customer ledger account."}</div>
                <div class="totals">
                    <div class="row"><span>Taxable Subtotal</span><span>₹ ${fmtInr(cn.subtotal)}</span></div>
                    <div class="row"><span>Reversed GST</span><span>₹ ${fmtInr(cn.taxAmount)}</span></div>
                    <div class="row grand"><span>Credit Total</span><span>₹ ${fmtInr(cn.totalAmount)}</span></div>
                </div>
            </div>
            <div class="footer">
                <div>Official GST Credit Note Voucher</div>
                ${signatureBlockHtml(company, "For ${company.firmName}")}
            </div>
        </div></body></html>"""
    }

    fun buildPaymentReceiptHtml(
        company: Company,
        receiptNumber: String,
        customerName: String,
        customerPhone: String,
        amount: Double,
        paymentMode: String,
        invoiceNumber: String,
        notes: String,
        dateMillis: Long,
        closingBalance: Double? = null
    ): String = OfflineSecondaryDocHtmlTemplates.buildPaymentReceiptHtml(
        company = company,
        payment = com.digitalchopda.shared.data.local.entity.PaymentEntity(
            companyId = company.id,
            customerId = 0L,
            receiptNumber = receiptNumber,
            amount = amount,
            paymentMode = paymentMode,
            invoiceNumber = invoiceNumber,
            notes = notes,
            isJama = true,
            createdAt = dateMillis
        ),
        customerName = customerName,
        customerPhone = customerPhone
    )

    private fun buildPaymentReceiptHtmlLegacy(
        company: Company,
        receiptNumber: String,
        customerName: String,
        customerPhone: String,
        amount: Double,
        paymentMode: String,
        invoiceNumber: String,
        notes: String,
        dateMillis: Long,
        closingBalance: Double? = null
    ): String {
        val dateStr = formatDateGb(null, dateMillis)
        return """<!DOCTYPE html><html><head><meta charset="UTF-8"/><style>${baseCss("#059669", template = "standard")}</style></head><body>
        <div class="sheet">
            <div class="header" style="background:#059669;color:#fff;border-bottom:none;">
                <div class="brand">
                    ${logoHtml(company)}
                    <h1 style="color:#fff;">${esc(company.firmName)}</h1>
                    <div class="meta" style="color:#d1fae5;">${esc(company.phone)} ${if (company.gstin.isNotBlank()) "| GSTIN: ${esc(company.gstin)}" else ""}</div>
                </div>
                <div class="doc-title">
                    <span class="pill" style="background:#065f46;">Payment Receipt</span>
                    <div class="num" style="color:#fff;">${esc(receiptNumber)}</div>
                    <div class="dt" style="color:#d1fae5;">Date: $dateStr</div>
                </div>
            </div>
            <div class="grid-2">
                <div>
                    <div class="label">Received From</div>
                    <div class="party-name">${esc(customerName.ifBlank { "Customer" })}</div>
                    ${if (customerPhone.isNotBlank()) """<div>Phone: ${esc(customerPhone)}</div>""" else ""}
                </div>
                <div>
                    <div class="label">Payment Mode</div>
                    <div class="party-name">${esc(paymentMode.uppercase())}</div>
                    ${if (invoiceNumber.isNotBlank()) """<div>Against Invoice: <strong>${esc(invoiceNumber)}</strong></div>""" else ""}
                </div>
            </div>
            <div style="padding:20px 18px;text-align:center;background:#ecfdf5;border-bottom:1px solid #a7f3d0;">
                <div class="label" style="color:#065f46;">Amount Received</div>
                <div style="font-size:28px;font-weight:900;color:#059669;font-variant-numeric:tabular-nums;">₹ ${fmtInr(amount)}</div>
                ${if (closingBalance != null) """<div style="margin-top:6px;font-size:11px;color:#065f46;">Closing Balance: <strong>₹ ${fmtInr(closingBalance)}</strong></div>""" else ""}
            </div>
            ${if (notes.isNotBlank()) """<div style="padding:12px 18px;font-size:11px;color:#475569;"><strong>Notes:</strong> ${esc(notes)}</div>""" else ""}
            <div class="footer">
                <div>Thank you for your payment!</div>
                ${signatureBlockHtml(company, "Authorized Signatory")}
            </div>
        </div></body></html>"""
    }

    fun buildShippingLabelHtml(company: Company, invoice: Invoice): String =
        OfflineSecondaryDocHtmlTemplates.buildShippingLabelHtml(company, invoice)

    private fun buildShippingLabelHtmlLegacy(company: Company, invoice: Invoice): String {
        val dateStr = formatDateGb(invoice.invoiceDate, invoice.createdAt)
        val shipAddr = invoice.shippingAddress?.takeIf { it.isNotBlank() } ?: invoice.billingAddress.orEmpty()
        return """<!DOCTYPE html><html><head><meta charset="UTF-8"/><style>${baseCss("#0f172a", "size: 4in 6in; margin: 4mm;")}</style></head><body>
        <div class="sheet" style="border:2px solid #0f172a;">
            <div style="padding:10px 12px;border-bottom:2px solid #0f172a;display:flex;justify-content:space-between;align-items:center;">
                <strong style="font-size:14px;">SHIPPING LABEL</strong>
                <span style="font-family:monospace;font-weight:800;">${esc(invoice.invoiceNumber)}</span>
            </div>
            <div style="padding:10px 12px;border-bottom:1.5px solid #0f172a;">
                <div class="label">Deliver To</div>
                <div style="font-size:15px;font-weight:800;">${esc(invoice.shippingName?.takeIf { it.isNotBlank() } ?: invoice.customerName)}</div>
                ${if (shipAddr.isNotBlank()) """<div style="margin-top:3px;font-size:11px;">${esc(shipAddr)}</div>""" else ""}
                ${if (invoice.customerPhone.isNotBlank()) """<div style="margin-top:4px;font-weight:700;">Ph: ${esc(invoice.customerPhone)}</div>""" else ""}
            </div>
            <div style="padding:10px 12px;border-bottom:1.5px solid #0f172a;font-size:11px;">
                <div><strong>Items:</strong> ${invoice.items.sumOf { it.quantity }.let { if (it % 1.0 == 0.0) it.toInt() else it }} units (${invoice.items.size} lines)</div>
                <div><strong>Invoice Date:</strong> $dateStr</div>
                <div><strong>Order Value:</strong> ₹ ${fmtInr(invoice.grandTotal)}</div>
            </div>
            <div style="padding:10px 12px;font-size:10.5px;">
                <div class="label">From (Sender)</div>
                <strong>${esc(company.firmName)}</strong><br/>
                ${esc(company.address)}<br/>
                Ph: ${esc(company.phone)}
            </div>
        </div></body></html>"""
    }
}
