package com.digitalchopda.app.core.document

import com.digitalchopda.shared.core.network.GstUtils
import com.digitalchopda.shared.data.local.entity.CreditNoteEntity
import com.digitalchopda.shared.data.local.entity.PaymentEntity
import com.digitalchopda.shared.data.local.entity.QuotationEntity
import com.digitalchopda.shared.domain.model.Company
import com.digitalchopda.shared.domain.model.Invoice
import com.digitalchopda.shared.domain.model.InvoiceStatus
import com.digitalchopda.shared.domain.model.LineItem
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToLong

/**
 * High-fidelity offline HTML/CSS templates ported 1:1 from backend/src/pdf/:
 * - quotationHtml.js (spreadsheet / zoho, standard, modern)
 * - creditNoteHtml.js (spreadsheet / zoho, standard, modern)
 * - paymentReceiptHtml.js (payment in emerald receipt / payment out amber voucher)
 * - shippingLabelHtml.js (thermal/A4 courier parcel label with dashed cut border)
 */
object OfflineSecondaryDocHtmlTemplates {

    private const val DOC_FONT_FAMILY =
        """-apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif"""
    private const val QUOTATION_ACCENT = "#2952e3"
    private const val CREDIT_NOTE_ACCENT = "#7c3aed"
    private const val PAYMENT_IN_ACCENT = "#059669"
    private const val PAYMENT_OUT_ACCENT = "#b45309"

    private val inrFormat: NumberFormat
        get() = NumberFormat.getNumberInstance(Locale("en", "IN")).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }

    private fun fmtInr(value: Double): String = inrFormat.format(if (value.isFinite()) value else 0.0)

    private fun fmtQty(qty: Double): String {
        val safe = if (qty.isFinite()) qty else 0.0
        return if (safe % 1.0 == 0.0) safe.toLong().toString()
        else String.format(Locale.US, "%.2f", safe).trimEnd('0').trimEnd('.')
    }

    private fun formatRateLabel(rate: Double): String {
        val safe = if (rate.isFinite()) rate else 0.0
        return if (safe % 1.0 == 0.0) safe.toInt().toString()
        else String.format(Locale.US, "%.1f", safe)
    }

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

    private fun multiline(raw: String?): String = esc(raw).replace("\n", "<br/>")

    private fun formatDateDmy(isoOrNull: String?, fallbackMillis: Long): String {
        val raw = isoOrNull?.trim()?.take(10)
        if (raw != null && raw.length == 10 && raw[4] == '-' && raw[7] == '-') {
            val parts = raw.split("-")
            if (parts.size == 3) return "${parts[2]}/${parts[1]}/${parts[0]}"
        }
        return SimpleDateFormat("dd/MM/yyyy", Locale("en", "IN")).format(Date(fallbackMillis))
    }

    private fun formatDateLong(millis: Long): String =
        SimpleDateFormat("dd MMM yyyy", Locale("en", "IN")).format(Date(millis))

    private fun formatTime12h(millis: Long): String =
        SimpleDateFormat("hh:mm a", Locale("en", "IN")).format(Date(millis))

    private fun isSafeImageSrc(raw: String?): Boolean {
        val trimmed = raw?.trim() ?: return false
        return trimmed.startsWith("data:image", ignoreCase = true) ||
            trimmed.startsWith("http://", ignoreCase = true) ||
            trimmed.startsWith("https://", ignoreCase = true)
    }

    private fun logoHtml(company: Company, maxHeightPx: Int = 50, maxWidthPx: Int = 140, marginBottomPx: Int = 6): String {
        val src = company.logoImage.trim()
        if (!isSafeImageSrc(src)) return ""
        return """<img src="${esc(src)}" alt="Logo" style="max-height:${maxHeightPx}px;max-width:${maxWidthPx}px;object-fit:contain;margin-bottom:${marginBottomPx}px;display:block;"/>"""
    }

    private fun signatureImgHtml(company: Company, maxHeightPx: Int = 44, maxWidthPx: Int = 140, alignCenter: Boolean = true): String {
        val src = company.signatureImage.trim()
        if (!isSafeImageSrc(src)) return ""
        val margin = if (alignCenter) "0 auto 4px" else "0 0 6px auto"
        return """<img src="${esc(src)}" alt="Signature" style="max-height:${maxHeightPx}px;max-width:${maxWidthPx}px;object-fit:contain;display:block;margin:$margin;"/>"""
    }

    private fun normalizeTemplate(template: String?): String = when (template?.trim()?.lowercase()) {
        "modern" -> "modern"
        "standard" -> "standard"
        "spreadsheet", "zoho" -> "spreadsheet"
        else -> "spreadsheet"
    }

    private fun formatLocalityLine(city: String?, state: String?, pincode: String?, address: String? = null): String {
        val addrLower = address?.lowercase().orEmpty()
        val parts = mutableListOf<String>()
        val c = city?.trim().orEmpty()
        val s = state?.trim().orEmpty()
        val p = pincode?.trim().orEmpty()
        if (c.isNotEmpty() && !addrLower.contains(c.lowercase())) parts.add(c)
        if (s.isNotEmpty() && !addrLower.contains(s.lowercase())) parts.add(s)
        val joined = parts.joinToString(", ")
        return when {
            joined.isNotEmpty() && p.isNotEmpty() && !addrLower.contains(p.lowercase()) -> "$joined - $p"
            joined.isNotEmpty() -> joined
            p.isNotEmpty() && !addrLower.contains(p.lowercase()) -> p
            else -> ""
        }
    }

    private fun formatPlaceOfSupply(stateOrGstin: String?, fallbackStateCode: String): String {
        val code = GstUtils.resolveStateCode(null, stateOrGstin)
            ?: GstUtils.resolveStateCode(null, fallbackStateCode)
        if (code != null && GstUtils.GST_STATE_CODES.containsKey(code)) {
            return "${GstUtils.GST_STATE_CODES[code]} ($code)"
        }
        val clean = stateOrGstin?.trim().orEmpty()
        if (clean.isNotEmpty()) return clean
        return GstUtils.GST_STATE_CODES[fallbackStateCode.trim()]?.let { "$it ($fallbackStateCode)" } ?: "India"
    }

    private fun isIntraState(company: Company, partyState: String?, partyGstin: String? = null): Boolean {
        val sellerCode = GstUtils.resolveStateCode(company.gstin.ifBlank { null }, company.stateCode)
        val buyerCode = GstUtils.resolveStateCode(partyGstin?.ifBlank { null }, partyState?.ifBlank { null })
        if (sellerCode.isNullOrBlank() || buyerCode.isNullOrBlank()) return true
        return sellerCode == buyerCode
    }

    private fun formatLineDiscountBadge(item: LineItem, currency: String = "₹"): String {
        val mode = item.discountMode.trim().lowercase()
        val amt = item.discountAmount
        val pct = item.discountPercent
        if (amt <= 0.004 && pct <= 0.004) return "—"
        if (mode != "amount" && pct > 0.004) {
            val clean = if (pct % 1.0 == 0.0) pct.toInt().toString()
            else String.format(Locale.US, "%.2f", pct).trimEnd('0').trimEnd('.')
            return if (amt > 0.004) {
                """<div>$currency${fmtInr(amt)}</div><div style="font-size:8.5px;color:#555555;">($clean%)</div>"""
            } else {
                "$clean%"
            }
        }
        if (amt > 0.004) return "$currency${fmtInr(amt)}"
        return "—"
    }

    private fun amountToWordsInr(amount: Double): String {
        val safe = if (amount.isFinite()) abs(amount) else 0.0
        val rupees = floor(safe).toLong()
        val paise = ((safe - rupees) * 100.0).roundToLong().toInt()
        if (rupees == 0L && paise == 0) return "Indian Rupee Zero Only"

        val ones = arrayOf(
            "", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine",
            "Ten", "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen",
            "Seventeen", "Eighteen", "Nineteen"
        )
        val tens = arrayOf(
            "", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety"
        )

        fun twoDigits(n: Int): String = when {
            n == 0 -> ""
            n < 20 -> ones[n]
            else -> tens[n / 10] + if (n % 10 != 0) " ${ones[n % 10]}" else ""
        }

        fun threeDigits(n: Int): String {
            val h = n / 100
            val r = n % 100
            return buildString {
                if (h > 0) {
                    append("${ones[h]} Hundred")
                    if (r > 0) append(" ")
                }
                if (r > 0) append(twoDigits(r))
            }
        }

        fun convertWhole(n: Long): String {
            var rem = n
            val parts = mutableListOf<String>()
            val crore = rem / 10_000_000L
            if (crore > 0) {
                parts.add("${convertWhole(crore)} Crore")
                rem %= 10_000_000L
            }
            val lakh = rem / 100_000L
            if (lakh > 0) {
                parts.add("${twoDigits(lakh.toInt())} Lakh")
                rem %= 100_000L
            }
            val thousand = rem / 1_000L
            if (thousand > 0) {
                parts.add("${twoDigits(thousand.toInt())} Thousand")
                rem %= 1_000L
            }
            if (rem > 0) parts.add(threeDigits(rem.toInt()))
            return parts.joinToString(" ").trim()
        }

        val prefix = if (amount < 0) "Minus " else ""
        val rupeeWords = if (rupees > 0) "${convertWhole(rupees)} Rupees" else ""
        val paiseWords = if (paise > 0) "${twoDigits(paise)} Paise" else ""
        val combined = when {
            rupeeWords.isNotEmpty() && paiseWords.isNotEmpty() -> "$rupeeWords and $paiseWords"
            rupeeWords.isNotEmpty() -> rupeeWords
            else -> paiseWords
        }
        return "Indian Rupee $prefix$combined Only"
    }

    private data class TaxBucket(
        val gstRate: Double,
        var taxable: Double = 0.0,
        var tax: Double = 0.0,
        var cgst: Double = 0.0,
        var sgst: Double = 0.0,
        var igst: Double = 0.0
    )

    private data class HsnBucket(
        val hsn: String,
        val gstRate: Double,
        var taxable: Double = 0.0,
        var tax: Double = 0.0
    )

    private fun aggregateTaxes(items: List<LineItem>, isSplit: Boolean): Pair<List<TaxBucket>, List<HsnBucket>> {
        val rateMap = linkedMapOf<Double, TaxBucket>()
        val hsnMap = linkedMapOf<String, HsnBucket>()
        for (it in items) {
            val rate = it.gstRatePercent
            val taxable = it.subtotal
            val tax = it.gstAmount
            val r = rateMap.getOrPut(rate) { TaxBucket(rate) }
            r.taxable += taxable
            r.tax += tax
            if (isSplit) {
                r.cgst += tax / 2.0
                r.sgst += tax / 2.0
            } else {
                r.igst += tax
            }
            val hsn = it.sku.ifBlank { "—" }.trim()
            val hKey = "${hsn}_$rate"
            val h = hsnMap.getOrPut(hKey) { HsnBucket(hsn, rate) }
            h.taxable += taxable
            h.tax += tax
        }
        return rateMap.values.sortedByDescending { it.gstRate } to hsnMap.values.toList()
    }

    private fun bankDetailsAvailable(company: Company): Boolean =
        company.bankName.isNotBlank() || company.bankAccountNo.isNotBlank() || company.bankIfsc.isNotBlank()

    // =========================================================================
    // 1. QUOTATION / PRO-FORMA INVOICE (mirrors backend/src/pdf/quotationHtml.js)
    // =========================================================================

    fun buildQuotationHtml(
        company: Company,
        quotation: QuotationEntity,
        items: List<LineItem>,
        template: String = company.invoiceTemplate
    ): String {
        val isProforma = quotation.docType.equals("proforma", ignoreCase = true)
        val docTitle = if (isProforma) "PRO-FORMA INVOICE" else "QUOTATION"
        val docNumLabel = if (isProforma) "Pro-Forma No." else "Quotation No."
        val docNumber = quotation.proformaNumber?.takeIf { it.isNotBlank() }
            ?: quotation.quotationNumber.ifBlank { if (isProforma) "PI-${quotation.id}" else "QT-${quotation.id}" }
        val formattedDate = formatDateDmy(quotation.quotationDate, quotation.createdAt)
        val formattedExpiry = if (quotation.validUntil > 0L) formatDateDmy(null, quotation.validUntil) else ""
        val partyState = quotation.shippingState?.takeIf { it.isNotBlank() }
            ?: quotation.billingState?.takeIf { it.isNotBlank() }
        val placeOfSupply = formatPlaceOfSupply(partyState, company.stateCode)
        val isSplit = isIntraState(company, partyState)
        val resolvedTpl = normalizeTemplate(template.ifBlank { company.effectiveQuotationTemplate })
        val (sortedRates, hsnRows) = aggregateTaxes(items, isSplit)

        val billAddr = quotation.billingAddress?.trim().orEmpty()
        val billLoc = formatLocalityLine(quotation.billingCity, quotation.billingState, quotation.billingPincode, billAddr)
        val rawShipAddr = quotation.shippingAddress?.trim().orEmpty()
        val shipAddr = rawShipAddr.ifBlank { billAddr }.ifBlank { "Same as Billing Address" }
        val shipLoc = if (rawShipAddr.isBlank() || rawShipAddr == billAddr) {
            formatLocalityLine(
                quotation.shippingCity ?: quotation.billingCity,
                quotation.shippingState ?: quotation.billingState,
                quotation.shippingPincode ?: quotation.billingPincode,
                shipAddr
            )
        } else {
            formatLocalityLine(quotation.shippingCity, quotation.shippingState, quotation.shippingPincode, shipAddr)
        }
        val showHsn = company.showHsnOnInvoice
        val showMobile = company.showMobileOnInvoice
        val hasItemDiscount = company.showDiscountOnInvoice && items.any { it.discountValue > 0.004 }
        val itemDiscountsTotal = items.sumOf { it.discountValue }
        val hasEntityDisc = company.showDiscountOnInvoice &&
            quotation.discountType.equals("entity_level", ignoreCase = true) &&
            quotation.discountAmount > 0.004
        val quoteDiscLabel = if (quotation.discountMode.equals("percent", ignoreCase = true) && quotation.discountValue > 0.0) {
            "Discount (${formatRateLabel(quotation.discountValue)}%)"
        } else "Discount"
        val effectiveTerms = company.termsAndConditions.trim()
        val notesText = company.invoiceNotes.trim().ifBlank { quotation.itemsSummary.trim() }
        val sellerName = company.firmName.ifBlank { "Your Business" }
        val rawSum = if (items.isNotEmpty()) {
            val base = items.sumOf { it.subtotal } + items.sumOf { it.gstAmount }
            if (hasEntityDisc) (base - quotation.discountAmount).coerceAtLeast(0.0) else base
        } else {
            quotation.subtotal + quotation.taxAmount - (if (hasEntityDisc) quotation.discountAmount else 0.0)
        }
        val roundOff = quotation.grandTotal - rawSum

        return when (resolvedTpl) {
            "modern" -> buildModernQuotationHtml(
                company, quotation, items, isProforma, docTitle, docNumber, formattedDate, formattedExpiry,
                placeOfSupply, isSplit, sortedRates, sellerName, billAddr, billLoc, shipAddr, shipLoc,
                showHsn, showMobile, hasItemDiscount, itemDiscountsTotal, hasEntityDisc, quoteDiscLabel,
                effectiveTerms, notesText, roundOff
            )
            "standard" -> buildStandardQuotationHtml(
                company, quotation, items, isProforma, docTitle, docNumLabel, docNumber, formattedDate,
                formattedExpiry, placeOfSupply, isSplit, sortedRates, hsnRows, sellerName, billAddr, billLoc,
                shipAddr, shipLoc, showHsn, showMobile, hasItemDiscount, itemDiscountsTotal, hasEntityDisc,
                quoteDiscLabel, effectiveTerms, roundOff
            )
            else -> buildSpreadsheetQuotationHtml(
                company, quotation, items, isProforma, docTitle, docNumber, formattedDate, formattedExpiry,
                placeOfSupply, isSplit, sortedRates, sellerName, billAddr, billLoc, shipAddr, shipLoc,
                showHsn, showMobile, hasItemDiscount, itemDiscountsTotal, hasEntityDisc, quoteDiscLabel,
                effectiveTerms, notesText, roundOff
            )
        }
    }

    private fun buildSpreadsheetQuotationHtml(
        company: Company,
        quotation: QuotationEntity,
        items: List<LineItem>,
        isProforma: Boolean,
        docTitle: String,
        docNumber: String,
        formattedDate: String,
        formattedExpiry: String,
        placeOfSupply: String,
        isSplit: Boolean,
        sortedRates: List<TaxBucket>,
        sellerName: String,
        billAddr: String,
        billLoc: String,
        shipAddr: String,
        shipLoc: String,
        showHsn: Boolean,
        showMobile: Boolean,
        hasItemDiscount: Boolean,
        itemDiscountsTotal: Double,
        hasEntityDisc: Boolean,
        quoteDiscLabel: String,
        effectiveTerms: String,
        notesText: String,
        roundOff: Double
    ): String {
        val taxRowsHtml = if (sortedRates.isEmpty() || sortedRates.all { it.tax <= 0.004 }) {
            if (isSplit) {
                if (quotation.taxAmount > 0.004) {
                    val half = quotation.taxAmount / 2.0
                    """<tr><td style="padding:4px 10px;color:#333;border-bottom:1px solid #e5e7eb;">CGST</td><td style="padding:4px 10px;text-align:right;border-bottom:1px solid #e5e7eb;">${fmtInr(half)}</td></tr>
                       <tr><td style="padding:4px 10px;color:#333;border-bottom:1px solid #e5e7eb;">SGST</td><td style="padding:4px 10px;text-align:right;border-bottom:1px solid #e5e7eb;">${fmtInr(half)}</td></tr>"""
                } else {
                    """<tr><td style="padding:4px 10px;color:#333;border-bottom:1px solid #e5e7eb;">CGST0 (0%)</td><td style="padding:4px 10px;text-align:right;border-bottom:1px solid #e5e7eb;">0.00</td></tr>
                       <tr><td style="padding:4px 10px;color:#333;border-bottom:1px solid #e5e7eb;">SGST0 (0%)</td><td style="padding:4px 10px;text-align:right;border-bottom:1px solid #e5e7eb;">0.00</td></tr>"""
                }
            } else {
                """<tr><td style="padding:4px 10px;color:#333;border-bottom:1px solid #e5e7eb;">IGST</td><td style="padding:4px 10px;text-align:right;border-bottom:1px solid #e5e7eb;">${fmtInr(quotation.taxAmount)}</td></tr>"""
            }
        } else {
            sortedRates.filter { it.tax > 0.004 }.joinToString("\n") { r ->
                if (isSplit) {
                    val halfLbl = formatRateLabel(r.gstRate / 2.0)
                    """<tr><td style="padding:4px 10px;color:#333;border-bottom:1px solid #e5e7eb;">CGST$halfLbl ($halfLbl%)</td><td style="padding:4px 10px;text-align:right;border-bottom:1px solid #e5e7eb;">${fmtInr(r.cgst)}</td></tr>
                       <tr><td style="padding:4px 10px;color:#333;border-bottom:1px solid #e5e7eb;">SGST$halfLbl ($halfLbl%)</td><td style="padding:4px 10px;text-align:right;border-bottom:1px solid #e5e7eb;">${fmtInr(r.sgst)}</td></tr>"""
                } else {
                    val fullLbl = formatRateLabel(r.gstRate)
                    """<tr><td style="padding:4px 10px;color:#333;border-bottom:1px solid #e5e7eb;">IGST$fullLbl ($fullLbl%)</td><td style="padding:4px 10px;text-align:right;border-bottom:1px solid #e5e7eb;">${fmtInr(r.igst)}</td></tr>"""
                }
            }
        }

        val colCount = (if (isSplit) 10 else 8) - (if (showHsn) 0 else 1) + (if (hasItemDiscount) 1 else 0)
        val itemRowsHtml = if (items.isNotEmpty()) {
            items.mapIndexed { idx, it ->
                val taxable = it.subtotal
                val tax = it.gstAmount
                if (isSplit) {
                    val halfLbl = formatRateLabel(it.gstRatePercent / 2.0)
                    """<tr>
                        <td style="border-left:1px solid #555555;border-right:1px solid #555555;border-bottom:1px solid #555555;padding:7px 4px;text-align:center;vertical-align:top;">${idx + 1}</td>
                        <td style="border-right:1px solid #555555;border-bottom:1px solid #555555;padding:7px 8px;vertical-align:top;"><div style="font-weight:700;color:#000000;">${esc(it.title)}</div></td>
                        ${if (showHsn) """<td style="border-right:1px solid #555555;border-bottom:1px solid #555555;padding:7px 4px;text-align:center;vertical-align:top;font-family:monospace;">${esc(it.sku.ifBlank { "—" })}</td>""" else ""}
                        <td style="border-right:1px solid #555555;border-bottom:1px solid #555555;padding:7px 6px;text-align:right;vertical-align:top;"><div>${fmtQty(it.quantity)}</div><div style="font-size:9px;color:#555555;text-transform:lowercase;">${esc(it.unit.ifBlank { "pcs" })}</div></td>
                        <td style="border-right:1px solid #555555;border-bottom:1px solid #555555;padding:7px 6px;text-align:right;vertical-align:top;">${fmtInr(it.baseUnitPrice)}</td>
                        ${if (hasItemDiscount) """<td style="border-right:1px solid #555555;border-bottom:1px solid #555555;padding:7px 6px;text-align:right;vertical-align:top;color:#b91c1c;">${formatLineDiscountBadge(it, "")}</td>""" else ""}
                        <td style="border-right:1px solid #555555;border-bottom:1px solid #555555;padding:7px 4px;text-align:right;vertical-align:top;">$halfLbl%</td>
                        <td style="border-right:1px solid #555555;border-bottom:1px solid #555555;padding:7px 4px;text-align:right;vertical-align:top;">${fmtInr(tax / 2.0)}</td>
                        <td style="border-right:1px solid #555555;border-bottom:1px solid #555555;padding:7px 4px;text-align:right;vertical-align:top;">$halfLbl%</td>
                        <td style="border-right:1px solid #555555;border-bottom:1px solid #555555;padding:7px 4px;text-align:right;vertical-align:top;">${fmtInr(tax / 2.0)}</td>
                        <td style="border-right:1px solid #555555;border-bottom:1px solid #555555;padding:7px 8px;text-align:right;vertical-align:top;">${fmtInr(taxable)}</td>
                    </tr>"""
                } else {
                    val fullLbl = formatRateLabel(it.gstRatePercent)
                    """<tr>
                        <td style="border-left:1px solid #555555;border-right:1px solid #555555;border-bottom:1px solid #555555;padding:7px 4px;text-align:center;vertical-align:top;">${idx + 1}</td>
                        <td style="border-right:1px solid #555555;border-bottom:1px solid #555555;padding:7px 8px;vertical-align:top;"><div style="font-weight:700;color:#000000;">${esc(it.title)}</div></td>
                        ${if (showHsn) """<td style="border-right:1px solid #555555;border-bottom:1px solid #555555;padding:7px 6px;text-align:center;vertical-align:top;font-family:monospace;">${esc(it.sku.ifBlank { "—" })}</td>""" else ""}
                        <td style="border-right:1px solid #555555;border-bottom:1px solid #555555;padding:7px 6px;text-align:right;vertical-align:top;"><div>${fmtQty(it.quantity)}</div><div style="font-size:9px;color:#555555;text-transform:lowercase;">${esc(it.unit.ifBlank { "pcs" })}</div></td>
                        <td style="border-right:1px solid #555555;border-bottom:1px solid #555555;padding:7px 6px;text-align:right;vertical-align:top;">${fmtInr(it.baseUnitPrice)}</td>
                        ${if (hasItemDiscount) """<td style="border-right:1px solid #555555;border-bottom:1px solid #555555;padding:7px 6px;text-align:right;vertical-align:top;color:#b91c1c;">${formatLineDiscountBadge(it, "")}</td>""" else ""}
                        <td style="border-right:1px solid #555555;border-bottom:1px solid #555555;padding:7px 6px;text-align:right;vertical-align:top;">$fullLbl%</td>
                        <td style="border-right:1px solid #555555;border-bottom:1px solid #555555;padding:7px 6px;text-align:right;vertical-align:top;">${fmtInr(tax)}</td>
                        <td style="border-right:1px solid #555555;border-bottom:1px solid #555555;padding:7px 8px;text-align:right;vertical-align:top;">${fmtInr(taxable)}</td>
                    </tr>"""
                }
            }.joinToString("\n")
        } else {
            """<tr><td colspan="$colCount" style="border:1px solid #555555;text-align:center;padding:14px;color:#555555;">${esc(quotation.itemsSummary.ifBlank { "No items recorded" })}</td></tr>"""
        }

        val custName = quotation.customerName.ifBlank { "Customer" }
        val sigImg = signatureImgHtml(company, 44, 140, alignCenter = true)
        val discRow = if (hasEntityDisc) {
            """<tr><td style="padding:5px 12px;color:#dc2626;border-bottom:1px solid #e5e7eb;">${esc(quoteDiscLabel)}</td><td style="padding:5px 12px;text-align:right;color:#dc2626;border-bottom:1px solid #e5e7eb;">(-) ₹${fmtInr(quotation.discountAmount)}</td></tr>"""
        } else ""

        return """<!doctype html><html><head><meta charset="utf-8"/>
<style>
  @page { size: A4; margin: 10mm; }
  * { box-sizing: border-box; }
  body { font-family: $DOC_FONT_FAMILY; color: #000000; font-size: 10.5px; margin: 0; padding: 0; line-height: 1.45; background: #ffffff; }
  .invoice-sheet { width: 100%; margin: 0 auto; background: #ffffff; padding: 6px 4px; }
</style></head><body>
<div class="invoice-sheet">
  <table style="width:100%;border-collapse:collapse;margin-bottom:6px;">
    <tr>
      <td style="vertical-align:top;width:60%;">
        ${logoHtml(company, 52, 140, 6)}
        <div style="font-size:13.5px;font-weight:700;color:#000000;text-transform:uppercase;letter-spacing:0.2px;">${esc(sellerName)}</div>
        <div style="font-size:10px;color:#222222;margin-top:3px;line-height:1.4;max-width:440px;">
          ${if (company.address.isNotBlank()) "<div>${multiline(company.address)}</div>" else ""}
          <div>India</div>
          ${if (company.gstin.isNotBlank()) "<div>GSTIN ${esc(company.gstin.trim().uppercase())}</div>" else ""}
          ${if (showMobile && company.phone.isNotBlank()) "<div>Mobile: ${esc(company.phone)}</div>" else ""}
        </div>
      </td>
      <td style="vertical-align:top;width:40%;text-align:right;">
        <div style="font-size:22px;font-weight:700;color:#000000;letter-spacing:0.5px;text-transform:uppercase;">$docTitle</div>
      </td>
    </tr>
  </table>

  <table style="width:100%;border-collapse:collapse;margin-top:10px;font-size:10.5px;">
    <tr>
      <td style="width:55%;vertical-align:top;padding:6px 14px;border:1px solid #555555;">
        <table style="width:100%;border-collapse:collapse;font-size:10.5px;">
          <tr><td style="width:90px;color:#222222;padding:2px 0;">#</td><td style="padding:2px 0;">: <strong>${esc(docNumber)}</strong></td></tr>
          <tr><td style="color:#222222;padding:2px 0;">Date</td><td style="padding:2px 0;">: <strong>$formattedDate</strong></td></tr>
          ${if (formattedExpiry.isNotBlank()) """<tr><td style="color:#222222;padding:2px 0;">Valid Until</td><td style="padding:2px 0;">: <strong>$formattedExpiry</strong></td></tr>""" else ""}
        </table>
      </td>
      <td style="width:45%;vertical-align:top;padding:6px 14px;border-top:1px solid #555555;border-bottom:1px solid #555555;border-right:1px solid #555555;">
        <table style="width:100%;border-collapse:collapse;font-size:10.5px;">
          <tr><td style="width:105px;color:#222222;padding:2px 0;">Place Of Supply</td><td style="padding:2px 0;">: <strong>${esc(placeOfSupply)}</strong></td></tr>
          <tr><td style="color:#222222;padding:2px 0;">Status</td><td style="padding:2px 0;">: <strong>${esc(quotation.status)}</strong></td></tr>
        </table>
      </td>
    </tr>
  </table>

  <table style="width:100%;border-collapse:collapse;margin-top:-1px;font-size:10.5px;">
    <tr>
      <td style="width:55%;vertical-align:top;border:1px solid #555555;border-top:none;padding:6px 10px;line-height:1.45;">
        <div style="font-weight:700;font-size:10.5px;color:#111111;margin-bottom:2px;">Bill To</div>
        <div style="font-weight:700;font-size:11px;color:#000000;text-transform:uppercase;">${esc(custName)}</div>
        ${if (billAddr.isNotBlank()) "<div>${multiline(billAddr)}</div>" else ""}
        ${if (billLoc.isNotBlank()) "<div>${esc(billLoc)}</div>" else ""}
        ${if (quotation.customerPhone.isNotBlank()) "<div>Mobile: ${esc(quotation.customerPhone)}</div>" else ""}
      </td>
      <td style="width:45%;vertical-align:top;border:1px solid #555555;border-top:none;padding:6px 10px;line-height:1.45;">
        <div style="font-weight:700;font-size:10.5px;color:#111111;margin-bottom:2px;">Ship To</div>
        <div style="font-weight:700;font-size:11px;color:#000000;text-transform:uppercase;">${esc(custName)}</div>
        <div>${multiline(shipAddr)}</div>
        ${if (shipLoc.isNotBlank()) "<div>${esc(shipLoc)}</div>" else ""}
        ${if (quotation.customerPhone.isNotBlank()) "<div>Mobile: ${esc(quotation.customerPhone)}</div>" else ""}
      </td>
    </tr>
  </table>

  <table style="width:100%;border-collapse:collapse;border:1px solid #555555;margin-top:-1px;font-size:10px;">
    <thead>
      ${if (isSplit) """
      <tr>
        <th rowspan="2" style="width:28px;border:1px solid #555555;padding:5px 3px;text-align:center;background:#ffffff;">#</th>
        <th rowspan="2" style="border:1px solid #555555;padding:5px 8px;text-align:left;background:#ffffff;">Item &amp; Description</th>
        ${if (showHsn) """<th rowspan="2" style="width:65px;border:1px solid #555555;padding:5px 4px;text-align:center;background:#ffffff;">HSN/SAC</th>""" else ""}
        <th rowspan="2" style="width:55px;border:1px solid #555555;padding:5px 4px;text-align:right;background:#ffffff;">Qty</th>
        <th rowspan="2" style="width:65px;border:1px solid #555555;padding:5px 4px;text-align:right;background:#ffffff;">Rate</th>
        ${if (hasItemDiscount) """<th rowspan="2" style="width:58px;border:1px solid #555555;padding:5px 4px;text-align:right;background:#ffffff;">Discount</th>""" else ""}
        <th colspan="2" style="width:95px;border:1px solid #555555;padding:4px;text-align:center;background:#ffffff;">CGST</th>
        <th colspan="2" style="width:95px;border:1px solid #555555;padding:4px;text-align:center;background:#ffffff;">SGST</th>
        <th rowspan="2" style="width:80px;border:1px solid #555555;padding:5px 8px;text-align:right;background:#ffffff;">Amount</th>
      </tr>
      <tr>
        <th style="border:1px solid #555555;padding:3px 4px;text-align:right;background:#ffffff;">%</th>
        <th style="border:1px solid #555555;padding:3px 4px;text-align:right;background:#ffffff;">Amt</th>
        <th style="border:1px solid #555555;padding:3px 4px;text-align:right;background:#ffffff;">%</th>
        <th style="border:1px solid #555555;padding:3px 4px;text-align:right;background:#ffffff;">Amt</th>
      </tr>""" else """
      <tr>
        <th rowspan="2" style="width:30px;border:1px solid #555555;padding:5px 4px;text-align:center;background:#ffffff;">#</th>
        <th rowspan="2" style="border:1px solid #555555;padding:5px 8px;text-align:left;background:#ffffff;">Item &amp; Description</th>
        ${if (showHsn) """<th rowspan="2" style="width:75px;border:1px solid #555555;padding:5px 6px;text-align:center;background:#ffffff;">HSN/SAC</th>""" else ""}
        <th rowspan="2" style="width:65px;border:1px solid #555555;padding:5px 6px;text-align:right;background:#ffffff;">Qty</th>
        <th rowspan="2" style="width:75px;border:1px solid #555555;padding:5px 6px;text-align:right;background:#ffffff;">Rate</th>
        ${if (hasItemDiscount) """<th rowspan="2" style="width:64px;border:1px solid #555555;padding:5px 6px;text-align:right;background:#ffffff;">Discount</th>""" else ""}
        <th colspan="2" style="width:120px;border:1px solid #555555;padding:4px 6px;text-align:center;background:#ffffff;">IGST</th>
        <th rowspan="2" style="width:90px;border:1px solid #555555;padding:5px 8px;text-align:right;background:#ffffff;">Amount</th>
      </tr>
      <tr>
        <th style="border:1px solid #555555;padding:3px 6px;text-align:right;background:#ffffff;">%</th>
        <th style="border:1px solid #555555;padding:3px 6px;text-align:right;background:#ffffff;">Amt</th>
      </tr>"""}
    </thead>
    <tbody>$itemRowsHtml</tbody>
  </table>

  <table style="width:100%;border-collapse:collapse;border:1px solid #555555;margin-top:-1px;font-size:10.5px;">
    <tr>
      <td style="width:58%;vertical-align:top;border-left:1px solid #555555;border-right:1px solid #555555;border-bottom:1px solid #555555;padding:10px 14px;">
        <div style="font-size:9.5px;color:#444444;margin-bottom:2px;">Total In Words</div>
        <div style="font-weight:700;font-style:italic;font-size:10.5px;color:#000000;line-height:1.4;">${esc(amountToWordsInr(quotation.grandTotal))}</div>
        <div style="margin-top:12px;font-size:9.5px;color:#444444;margin-bottom:2px;">Notes</div>
        <div style="font-size:10px;color:#222222;line-height:1.4;">${esc(notesText.ifBlank { "Thanks for your business!" })}</div>
        ${if (isProforma) """<div style="margin-top:10px;padding:6px 8px;background:#f8fafc;border:1px dashed #94a3b8;border-radius:4px;font-size:9px;color:#334155;line-height:1.35;"><strong>Statutory Notice:</strong> Pro-Forma Invoice issued strictly for advance payment / requisition purposes. Not a Tax Invoice under Section 31 of the CGST Act, 2017.</div>""" else ""}
        ${if (bankDetailsAvailable(company)) """
        <div style="margin-top:12px;font-size:9.5px;color:#444444;margin-bottom:2px;">Bank Details</div>
        <table style="font-size:9.5px;color:#222222;border-collapse:collapse;">
          ${if (company.bankName.isNotBlank()) """<tr><td style="padding:1px 6px 1px 0;color:#666666;">Bank Name:</td><td><strong>${esc(company.bankName)}</strong></td></tr>""" else ""}
          ${if (company.bankAccountNo.isNotBlank()) """<tr><td style="padding:1px 6px 1px 0;color:#666666;">A/C No:</td><td><strong>${esc(company.bankAccountNo)}</strong></td></tr>""" else ""}
          ${if (company.bankIfsc.isNotBlank()) """<tr><td style="padding:1px 6px 1px 0;color:#666666;">IFSC Code:</td><td><strong>${esc(company.bankIfsc)}</strong></td></tr>""" else ""}
          ${if (company.bankBranch.isNotBlank()) """<tr><td style="padding:1px 6px 1px 0;color:#666666;">Branch:</td><td>${esc(company.bankBranch)}</td></tr>""" else ""}
        </table>""" else ""}
        ${if (effectiveTerms.isNotBlank()) """<div style="margin-top:12px;font-size:9.5px;color:#444444;margin-bottom:2px;">Terms &amp; Conditions</div><div style="font-size:9px;color:#666666;line-height:1.35;">${multiline(effectiveTerms)}</div>""" else ""}
      </td>
      <td style="width:42%;vertical-align:top;border-right:1px solid #555555;border-bottom:1px solid #555555;padding:0;">
        <table style="width:100%;border-collapse:collapse;font-size:10.5px;">
          ${if (hasItemDiscount) """
          <tr><td style="padding:5px 12px;color:#444444;border-bottom:1px solid #e5e7eb;">Gross Amount</td><td style="padding:5px 12px;text-align:right;border-bottom:1px solid #e5e7eb;">${fmtInr(quotation.subtotal + itemDiscountsTotal)}</td></tr>
          <tr><td style="padding:5px 12px;color:#b91c1c;border-bottom:1px solid #e5e7eb;">Item Discounts</td><td style="padding:5px 12px;text-align:right;color:#b91c1c;border-bottom:1px solid #e5e7eb;">(-) ${fmtInr(itemDiscountsTotal)}</td></tr>
          <tr><td style="padding:6px 12px;color:#222222;font-weight:600;border-bottom:1px solid #e5e7eb;">Taxable Amount</td><td style="padding:6px 12px;text-align:right;font-weight:600;border-bottom:1px solid #e5e7eb;">${fmtInr(quotation.subtotal)}</td></tr>"""
          else """<tr><td style="padding:6px 12px;color:#222222;border-bottom:1px solid #e5e7eb;">Taxable Subtotal</td><td style="padding:6px 12px;text-align:right;border-bottom:1px solid #e5e7eb;">${fmtInr(quotation.subtotal)}</td></tr>"""}
          ${if (quotation.isDiscountBeforeTax) discRow else ""}
          $taxRowsHtml
          ${if (!quotation.isDiscountBeforeTax) discRow else ""}
          ${if (abs(roundOff) >= 0.005) """<tr><td style="padding:5px 12px;color:#222222;border-bottom:1px solid #e5e7eb;">Round Off</td><td style="padding:5px 12px;text-align:right;border-bottom:1px solid #e5e7eb;">${if (roundOff >= 0) "+" else ""}${fmtInr(roundOff)}</td></tr>""" else ""}
          <tr style="background:#fafafa;font-weight:700;">
            <td style="padding:6px 12px;font-size:11.5px;border-bottom:1px solid #555555;">Total</td>
            <td style="padding:6px 12px;font-size:11.5px;text-align:right;border-bottom:1px solid #555555;">₹${fmtInr(quotation.grandTotal)}</td>
          </tr>
        </table>
        <div style="min-height:85px;display:flex;flex-direction:column;justify-content:flex-end;align-items:center;padding:10px 10px 8px;">
          <div style="font-size:10px;font-weight:700;color:#000000;text-align:center;margin-bottom:4px;">For ${esc(sellerName)}</div>
          ${sigImg.ifBlank { """<div style="height:36px;"></div>""" }}
          <div style="border-top:1px solid #555555;width:140px;margin:4px auto 0;padding-top:2px;font-size:9.5px;color:#222222;text-align:center;">Authorized Signatory</div>
        </div>
      </td>
    </tr>
  </table>
</div>
</body></html>"""
    }

    private fun buildModernQuotationHtml(
        company: Company,
        quotation: QuotationEntity,
        items: List<LineItem>,
        isProforma: Boolean,
        docTitle: String,
        docNumber: String,
        formattedDate: String,
        formattedExpiry: String,
        placeOfSupply: String,
        isSplit: Boolean,
        sortedRates: List<TaxBucket>,
        sellerName: String,
        billAddr: String,
        billLoc: String,
        shipAddr: String,
        shipLoc: String,
        showHsn: Boolean,
        showMobile: Boolean,
        hasItemDiscount: Boolean,
        itemDiscountsTotal: Double,
        hasEntityDisc: Boolean,
        quoteDiscLabel: String,
        effectiveTerms: String,
        notesText: String,
        roundOff: Double
    ): String {
        val statusVal = quotation.status.trim().lowercase()
        val badgeClass = when (statusVal) {
            "converted", "accepted" -> "status-paid"
            "sent" -> "status-partial"
            else -> "status-pending"
        }
        val badgeLabel = when (statusVal) {
            "converted" -> "Converted"
            "accepted" -> "Accepted"
            "sent" -> "Sent"
            else -> if (isProforma) "Pro-Forma" else "Open Quote"
        }
        val rowsHtml = if (items.isNotEmpty()) {
            items.mapIndexed { idx, it ->
                """<tr>
                    <td style="text-align:center;color:#64748b;font-weight:600;">${idx + 1}</td>
                    <td><div style="font-weight:700;color:#0f172a;">${esc(it.title)}</div></td>
                    ${if (showHsn) """<td style="text-align:center;color:#64748b;font-family:monospace;white-space:nowrap;">${esc(it.sku.ifBlank { "—" })}</td>""" else ""}
                    <td style="text-align:right;white-space:nowrap;">${fmtQty(it.quantity)} <span style="color:#64748b;font-size:10px;">${esc(it.unit.ifBlank { "PCS" })}</span></td>
                    <td style="text-align:right;white-space:nowrap;">₹ ${fmtInr(it.baseUnitPrice)}</td>
                    ${if (hasItemDiscount) """<td style="text-align:right;color:#b91c1c;">${formatLineDiscountBadge(it, "₹")}</td>""" else ""}
                    <td style="text-align:right;">₹ ${fmtInr(it.gstAmount)}<div style="font-size:9.5px;color:#64748b;">(${formatRateLabel(it.gstRatePercent)}%)</div></td>
                    <td style="text-align:right;font-weight:700;color:#0f172a;">₹ ${fmtInr(it.total)}</td>
                </tr>"""
            }.joinToString("\n")
        } else {
            """<tr><td colspan="7" style="text-align:center;color:#64748b;padding:16px;">${esc(quotation.itemsSummary.ifBlank { "No items recorded" })}</td></tr>"""
        }

        val taxRowsHtml = if (sortedRates.isEmpty()) {
            if (isSplit) {
                val half = quotation.taxAmount / 2.0
                """<tr><td style="color:#475569;">CGST</td><td style="text-align:right;">₹ ${fmtInr(half)}</td></tr>
                   <tr><td style="color:#475569;">SGST</td><td style="text-align:right;">₹ ${fmtInr(half)}</td></tr>"""
            } else {
                """<tr><td style="color:#475569;">IGST</td><td style="text-align:right;">₹ ${fmtInr(quotation.taxAmount)}</td></tr>"""
            }
        } else {
            sortedRates.sortedBy { it.gstRate }.joinToString("\n") { r ->
                if (isSplit) {
                    val halfLbl = formatRateLabel(r.gstRate / 2.0)
                    """<tr><td style="color:#475569;">CGST ($halfLbl%)</td><td style="text-align:right;">₹ ${fmtInr(r.cgst)}</td></tr>
                       <tr><td style="color:#475569;">SGST ($halfLbl%)</td><td style="text-align:right;">₹ ${fmtInr(r.sgst)}</td></tr>"""
                } else {
                    """<tr><td style="color:#475569;">IGST (${formatRateLabel(r.gstRate)}%)</td><td style="text-align:right;">₹ ${fmtInr(r.igst)}</td></tr>"""
                }
            }
        }

        val discRow = if (hasEntityDisc) {
            """<tr><td style="color:#dc2626;">${esc(quoteDiscLabel)}</td><td style="text-align:right;color:#dc2626;font-weight:600;">(-) ₹ ${fmtInr(quotation.discountAmount)}</td></tr>"""
        } else ""
        val custName = quotation.customerName.ifBlank { "Customer" }
        val sigImg = signatureImgHtml(company, 52, 160, alignCenter = false)

        return """<!doctype html><html><head><meta charset="utf-8"/>
<style>
  @page { size: A4; margin: 10mm; }
  * { box-sizing: border-box; }
  body { font-family: $DOC_FONT_FAMILY; color: #1e293b; font-size: 11px; margin: 0; padding: 0; line-height: 1.5; background: #ffffff; }
  .doc-sheet { width: 100%; padding: 8px 6px; }
  .modern-header { display: flex; justify-content: space-between; align-items: flex-start; padding-bottom: 16px; border-bottom: 2.5px solid #2563eb; margin-bottom: 16px; }
  .modern-brand-name { font-size: 20px; font-weight: 800; color: #0f172a; margin: 0 0 4px; letter-spacing: -0.3px; }
  .modern-seller-info { font-size: 10.5px; color: #475569; max-width: 380px; line-height: 1.45; }
  .modern-title-block { text-align: right; }
  .modern-doc-title { font-size: 22px; font-weight: 900; color: #2563eb; letter-spacing: 0.5px; margin: 0 0 4px; }
  .modern-status-badge { display: inline-block; padding: 3px 10px; border-radius: 9999px; font-weight: 700; font-size: 10px; letter-spacing: 0.4px; text-transform: uppercase; margin-bottom: 6px; }
  .status-paid { background: #dcfce7; color: #15803d; border: 1px solid #86efac; }
  .status-partial { background: #eff6ff; color: #1d4ed8; border: 1px solid #bfdbfe; }
  .status-pending { background: #fffbeb; color: #b45309; border: 1px solid #fde68a; }
  .modern-cards { display: flex; gap: 14px; margin-bottom: 16px; }
  .modern-card { flex: 1; background: #f8fafc; border: 1px solid #e2e8f0; border-radius: 8px; padding: 10px 12px; }
  .modern-card-title { font-size: 10px; font-weight: 800; text-transform: uppercase; color: #64748b; letter-spacing: 0.6px; margin-bottom: 5px; }
  table.modern-table { width: 100%; border-collapse: collapse; margin-bottom: 16px; }
  table.modern-table th { background: #0f172a; color: #ffffff; padding: 8px 10px; font-size: 10.5px; font-weight: 700; text-align: left; }
  table.modern-table th:first-child { border-radius: 6px 0 0 6px; }
  table.modern-table th:last-child { border-radius: 0 6px 6px 0; }
  table.modern-table td { padding: 8px 10px; border-bottom: 1px solid #e2e8f0; vertical-align: top; font-size: 10.5px; }
  table.modern-table tbody tr:nth-child(even) td { background: #f8fafc; }
  .modern-split-bottom { display: flex; justify-content: space-between; gap: 22px; margin-top: 10px; }
  .modern-left { flex: 1.1; }
  .modern-right { flex: 1; }
  .totals-card { background: #f8fafc; border: 1px solid #e2e8f0; border-radius: 8px; padding: 12px 14px; }
  .totals-card table { width: 100%; border-collapse: collapse; }
  .totals-card td { padding: 4px 0; font-size: 11px; }
  .totals-card .grand-total-row td { border-top: 2px solid #0f172a; font-size: 14px; font-weight: 800; color: #2563eb; padding-top: 8px; }
</style></head><body>
<div class="doc-sheet">
  <div class="modern-header">
    <div>
      ${logoHtml(company, 46, 150, 6)}
      <h1 class="modern-brand-name">${esc(sellerName)}</h1>
      <div class="modern-seller-info">
        ${if (company.address.isNotBlank()) "<div>${multiline(company.address)}</div>" else ""}
        ${if (company.gstin.isNotBlank()) "<div><strong>GSTIN:</strong> ${esc(company.gstin.trim().uppercase())}</div>" else ""}
        ${if (showMobile && company.phone.isNotBlank()) "<div><strong>Mobile:</strong> ${esc(company.phone)}</div>" else ""}
      </div>
    </div>
    <div class="modern-title-block">
      <div class="modern-doc-title">$docTitle</div>
      <div><span class="modern-status-badge $badgeClass">$badgeLabel</span></div>
      <div style="font-size:11px;color:#475569;">
        <div><strong>${if (isProforma) "Pro-Forma #:" else "Quotation #:"}</strong> ${esc(docNumber)}</div>
        <div><strong>Date:</strong> $formattedDate</div>
        ${if (formattedExpiry.isNotBlank()) "<div><strong>Valid Until:</strong> $formattedExpiry</div>" else ""}
        <div><strong>Place of Supply:</strong> ${esc(placeOfSupply)}</div>
      </div>
    </div>
  </div>

  <div class="modern-cards">
    <div class="modern-card">
      <div class="modern-card-title">Billed To</div>
      <div style="font-weight:700;color:#0f172a;font-size:12px;">${esc(custName)}</div>
      ${if (billAddr.isNotBlank()) """<div style="color:#475569;font-size:11px;margin-top:2px;">${multiline(billAddr)}</div>""" else ""}
      ${if (billLoc.isNotBlank()) """<div style="color:#475569;font-size:11px;">${esc(billLoc)}</div>""" else ""}
      ${if (quotation.customerPhone.isNotBlank()) """<div style="color:#475569;font-size:11px;margin-top:2px;"><strong>Phone:</strong> ${esc(quotation.customerPhone)}</div>""" else ""}
    </div>
    <div class="modern-card">
      <div class="modern-card-title">Shipped To</div>
      <div style="font-weight:700;color:#0f172a;font-size:12px;margin-bottom:2px;">${esc(custName)}</div>
      <div style="color:#475569;font-size:11px;line-height:1.45;">${multiline(shipAddr)}</div>
      ${if (shipLoc.isNotBlank()) """<div style="color:#475569;font-size:11px;">${esc(shipLoc)}</div>""" else ""}
    </div>
    <div class="modern-card">
      <div class="modern-card-title">Validity &amp; Terms</div>
      <div style="color:#475569;font-size:11px;">
        ${if (formattedExpiry.isNotBlank()) "<div><strong>Valid Until:</strong> $formattedExpiry</div>" else ""}
        ${if (notesText.isNotBlank()) """<div style="margin-top:4px;"><strong>Notes:</strong> ${esc(notesText)}</div>""" else ""}
        ${if (effectiveTerms.isNotBlank()) """<div style="margin-top:4px;"><strong>Terms:</strong> ${multiline(effectiveTerms)}</div>""" else if (formattedExpiry.isBlank() && notesText.isBlank()) "<div>Subject to standard terms</div>" else ""}
      </div>
    </div>
  </div>

  <table class="modern-table">
    <thead>
      <tr>
        <th style="width:34px;text-align:center;">#</th>
        <th>Item &amp; Description</th>
        ${if (showHsn) """<th style="width:80px;text-align:center;">HSN/SAC</th>""" else ""}
        <th style="width:70px;text-align:right;">Qty</th>
        <th style="width:85px;text-align:right;">Rate</th>
        ${if (hasItemDiscount) """<th style="width:74px;text-align:right;">Discount</th>""" else ""}
        <th style="width:90px;text-align:right;">Tax</th>
        <th style="width:96px;text-align:right;">Amount</th>
      </tr>
    </thead>
    <tbody>$rowsHtml</tbody>
  </table>

  <div class="modern-split-bottom">
    <div class="modern-left">
      ${if (bankDetailsAvailable(company)) """
      <div style="background:#f8fafc;border:1px solid #e2e8f0;border-radius:8px;padding:10px 12px;font-size:10.5px;margin-bottom:10px;">
        <div style="font-weight:800;font-size:10px;color:#2563eb;text-transform:uppercase;margin-bottom:4px;">Bank Account Details</div>
        ${if (company.bankName.isNotBlank()) "<div><strong>Bank:</strong> ${esc(company.bankName)}</div>" else ""}
        ${if (company.bankAccountNo.isNotBlank()) "<div><strong>A/C No:</strong> ${esc(company.bankAccountNo)}</div>" else ""}
        ${if (company.bankIfsc.isNotBlank()) "<div><strong>IFSC:</strong> ${esc(company.bankIfsc)}</div>" else ""}
        ${if (company.bankBranch.isNotBlank()) "<div><strong>Branch:</strong> ${esc(company.bankBranch)}</div>" else ""}
      </div>""" else ""}
      ${if (isProforma) """<div style="padding:8px 10px;background:#f8fafc;border:1px dashed #94a3b8;border-radius:6px;font-size:9.5px;color:#334155;line-height:1.4;margin-bottom:10px;"><strong>Statutory Notice:</strong> This document is a Pro-Forma Invoice issued strictly for advance payment / requisition purposes. It does not constitute a GST Tax Invoice.</div>""" else ""}
      <div style="font-size:10.5px;color:#64748b;"><strong>Amount in words:</strong> ${esc(amountToWordsInr(quotation.grandTotal))}</div>
    </div>
    <div class="modern-right">
      <div class="totals-card">
        <table>
          ${if (hasItemDiscount) """
          <tr><td style="color:#64748b;">Gross Amount</td><td style="text-align:right;">₹ ${fmtInr(quotation.subtotal + itemDiscountsTotal)}</td></tr>
          <tr><td style="color:#b91c1c;">Item Discounts</td><td style="text-align:right;color:#b91c1c;font-weight:600;">(-) ₹ ${fmtInr(itemDiscountsTotal)}</td></tr>""" else ""}
          <tr><td style="color:#475569;">Taxable Subtotal</td><td style="text-align:right;font-weight:600;">₹ ${fmtInr(quotation.subtotal)}</td></tr>
          ${if (quotation.isDiscountBeforeTax) discRow else ""}
          $taxRowsHtml
          ${if (!quotation.isDiscountBeforeTax) discRow else ""}
          ${if (abs(roundOff) >= 0.005) """<tr><td style="color:#64748b;">Round Off</td><td style="text-align:right;color:#64748b;">${if (roundOff >= 0) "+" else ""}₹ ${fmtInr(roundOff)}</td></tr>""" else ""}
          <tr class="grand-total-row"><td>Total Quote Value</td><td style="text-align:right;">₹ ${fmtInr(quotation.grandTotal)}</td></tr>
        </table>
      </div>
      <div style="margin-top:22px;text-align:right;display:flex;flex-direction:column;align-items:flex-end;">
        <div style="min-width:170px;text-align:right;">
          ${sigImg.ifBlank { """<div style="height:48px;width:160px;margin:0 0 6px auto;border:1px dashed #94a3b8;border-radius:6px;display:flex;align-items:center;justify-content:center;color:#94a3b8;font-size:10px;font-style:italic;">Sign here</div>""" }}
          <div style="border-top:1px solid #cbd5e1;padding-top:5px;">
            <div style="font-weight:700;font-size:11px;color:#0f172a;">Authorised Signature for</div>
            <div style="font-size:11px;color:#475569;">${esc(sellerName)}</div>
          </div>
        </div>
      </div>
    </div>
  </div>
  <div style="margin-top:22px;text-align:center;color:#94a3b8;font-size:9.5px;border-top:1px solid #f1f5f9;padding-top:8px;">This is a computer-generated quotation.</div>
</div>
</body></html>"""
    }

    private fun buildStandardQuotationHtml(
        company: Company,
        quotation: QuotationEntity,
        items: List<LineItem>,
        isProforma: Boolean,
        docTitle: String,
        docNumLabel: String,
        docNumber: String,
        formattedDate: String,
        formattedExpiry: String,
        placeOfSupply: String,
        isSplit: Boolean,
        sortedRates: List<TaxBucket>,
        hsnRows: List<HsnBucket>,
        sellerName: String,
        billAddr: String,
        billLoc: String,
        shipAddr: String,
        shipLoc: String,
        showHsn: Boolean,
        showMobile: Boolean,
        hasItemDiscount: Boolean,
        itemDiscountsTotal: Double,
        hasEntityDisc: Boolean,
        quoteDiscLabel: String,
        effectiveTerms: String,
        roundOff: Double
    ): String {
        val totalQty = items.sumOf { it.quantity }
        val rowsHtml = if (items.isNotEmpty()) {
            items.mapIndexed { idx, it ->
                """<tr>
                    <td class="center muted">${idx + 1}</td>
                    <td>${esc(it.title)}</td>
                    ${if (showHsn) """<td class="center muted">${esc(it.sku.ifBlank { "—" })}</td>""" else ""}
                    <td class="right">${fmtQty(it.quantity)} <span class="muted">${esc(it.unit.ifBlank { "PCS" })}</span></td>
                    <td class="right">${fmtInr(it.baseUnitPrice)}</td>
                    ${if (hasItemDiscount) """<td class="right" style="color:#dc2626;">${formatLineDiscountBadge(it, "₹")}</td>""" else ""}
                    <td class="right">${fmtInr(it.gstAmount)}<div class="tax-pct">(${formatRateLabel(it.gstRatePercent)}%)</div></td>
                    <td class="right strong">${fmtInr(it.total)}</td>
                </tr>"""
            }.joinToString("\n")
        } else {
            """<tr><td colspan="7" class="center muted" style="padding:14px;">${esc(quotation.itemsSummary.ifBlank { "No items recorded" })}</td></tr>"""
        }

        val taxRowsHtml = if (sortedRates.isEmpty()) {
            if (isSplit) {
                val half = quotation.taxAmount / 2.0
                """<tr><td>CGST</td><td class="right">₹ ${fmtInr(half)}</td></tr>
                   <tr><td>SGST</td><td class="right">₹ ${fmtInr(half)}</td></tr>"""
            } else {
                """<tr><td>IGST</td><td class="right">₹ ${fmtInr(quotation.taxAmount)}</td></tr>"""
            }
        } else {
            sortedRates.filter { it.tax > 0.004 }.joinToString("\n") { r ->
                if (isSplit) {
                    val halfLbl = formatRateLabel(r.gstRate / 2.0)
                    """<tr><td>CGST @$halfLbl%</td><td class="right">₹ ${fmtInr(r.cgst)}</td></tr>
                       <tr><td>SGST @$halfLbl%</td><td class="right">₹ ${fmtInr(r.sgst)}</td></tr>"""
                } else {
                    """<tr><td>IGST @${formatRateLabel(r.gstRate)}%</td><td class="right">₹ ${fmtInr(r.igst)}</td></tr>"""
                }
            }
        }
        val discRow = if (hasEntityDisc) {
            """<tr><td style="color:#dc2626;">${esc(quoteDiscLabel)}</td><td class="right" style="color:#dc2626;">(-) ₹ ${fmtInr(quotation.discountAmount)}</td></tr>"""
        } else ""
        val custName = quotation.customerName.ifBlank { "Customer" }
        val sigImg = signatureImgHtml(company, 56, 175, alignCenter = false)

        val hsnSummaryHtml = if (hsnRows.isNotEmpty()) {
            val bodyRows = hsnRows.joinToString("\n") { r ->
                val halfTax = r.tax / 2.0
                val halfLbl = formatRateLabel(r.gstRate / 2.0)
                val fullLbl = formatRateLabel(r.gstRate)
                """<tr>
                    <td>${esc(r.hsn)}</td>
                    <td class="right">₹ ${fmtInr(r.taxable)}</td>
                    ${if (isSplit) """<td class="right">$halfLbl% (₹${fmtInr(halfTax)})</td><td class="right">$halfLbl% (₹${fmtInr(halfTax)})</td>""" else """<td class="right">$fullLbl% (₹${fmtInr(r.tax)})</td>"""}
                    <td class="right strong">₹ ${fmtInr(r.tax)}</td>
                </tr>"""
            }
            """<div style="margin-bottom:14px;">
                <div class="section-title">HSN / GST Tax Summary</div>
                <table class="tax-summary-table">
                  <thead><tr>
                    <th>HSN/SAC</th><th class="right">Taxable Val</th>
                    ${if (isSplit) """<th class="right">CGST</th><th class="right">SGST</th>""" else """<th class="right">IGST</th>"""}
                    <th class="right">Total Tax</th>
                  </tr></thead>
                  <tbody>
                    $bodyRows
                    <tr class="summary-total-row">
                      <td><strong>Total</strong></td>
                      <td class="right strong">₹ ${fmtInr(quotation.subtotal)}</td>
                      ${if (isSplit) """<td class="right strong">₹ ${fmtInr(quotation.taxAmount / 2.0)}</td><td class="right strong">₹ ${fmtInr(quotation.taxAmount / 2.0)}</td>""" else """<td class="right strong">₹ ${fmtInr(quotation.taxAmount)}</td>"""}
                      <td class="right strong">₹ ${fmtInr(quotation.taxAmount)}</td>
                    </tr>
                  </tbody>
                </table>
              </div>"""
        } else ""

        return """<!doctype html><html><head><meta charset="utf-8"/>
<style>
  @page { size: A4; margin: 10mm; }
  * { box-sizing: border-box; }
  body { font-family: $DOC_FONT_FAMILY; color: #000000; font-size: 11.5px; margin: 0; padding: 0; background: #ffffff; }
  .doc-sheet { width: 100%; padding: 6px 4px; }
  .topbar { height: 6px; background: $QUOTATION_ACCENT; border-radius: 3px; margin-bottom: 18px; }
  .header { display: flex; justify-content: space-between; margin-bottom: 18px; }
  .seller h1 { font-size: 19px; margin: 0 0 5px; }
  .seller div { margin-bottom: 2px; max-width: 380px; }
  .quo-title { font-size: 22px; font-weight: 800; text-align: right; margin-bottom: 6px; color: $QUOTATION_ACCENT; letter-spacing: 1px; }
  .quo-meta table { margin-left: auto; border-collapse: collapse; }
  .quo-meta td { padding: 3px 0 3px 16px; font-size: 11.5px; }
  .quo-meta td:last-child { font-weight: 700; text-align: right; }
  .parties { display: flex; gap: 22px; margin-bottom: 16px; }
  .party { flex: 1; border-top: 2px solid $QUOTATION_ACCENT; padding-top: 8px; }
  .tag { display: inline-block; background: $QUOTATION_ACCENT; color: #fff; padding: 3px 11px; border-radius: 3px; font-weight: 700; font-size: 10px; letter-spacing: 0.5px; margin-bottom: 6px; }
  .party h2 { font-size: 14px; margin: 0 0 4px; }
  .party div { margin-bottom: 2px; }
  table.items { width: 100%; border-collapse: collapse; }
  table.items th { background: #1f2430; color: #fff; padding: 8px; font-size: 10.5px; text-align: left; }
  table.items td { padding: 8px; border-bottom: 1px solid #e2e8f0; vertical-align: top; }
  .center { text-align: center !important; }
  .right { text-align: right !important; white-space: nowrap; }
  .strong { font-weight: 700; }
  .muted { color: #334155; }
  .tax-pct { font-size: 9.5px; color: #475569; }
  .subtotal-row td { background: #f3f5fb; font-weight: 700; padding: 8px; border-top: 2px solid $QUOTATION_ACCENT; }
  .bottom { display: flex; justify-content: space-between; margin-top: 22px; gap: 24px; }
  .bottom-left, .bottom-right { flex: 1; }
  .section-title { font-weight: 700; margin-bottom: 5px; color: $QUOTATION_ACCENT; font-size: 11px; text-transform: uppercase; letter-spacing: 0.4px; }
  .tax-summary-table { width: 100%; border-collapse: collapse; margin-top: 4px; font-size: 9.5px; }
  .tax-summary-table th { background: #f8fafc; font-size: 8.5px; font-weight: 700; padding: 4px 6px; border-bottom: 1.5px solid #cbd5e1; text-align: left; text-transform: uppercase; }
  .tax-summary-table td { padding: 4px 6px; border-bottom: 1px solid #cbd5e1; }
  .summary-total-row td { background: #f1f5f9; border-top: 1.5px solid #94a3b8; font-weight: 700; }
  .totals-box table { width: 100%; border-collapse: collapse; }
  .totals-box td { padding: 4px 0; }
  .totals-box .total-row td { border-top: 2px solid #1f2430; font-weight: 800; font-size: 13.5px; padding-top: 8px; color: $QUOTATION_ACCENT; }
  .words { margin-top: 16px; text-align: right; }
  .words .label { font-weight: 700; font-size: 10px; text-transform: uppercase; letter-spacing: 0.4px; }
  .signature { margin-top: 30px; text-align: right; font-weight: 700; }
  .footer-note { margin-top: 24px; text-align: center; font-size: 9.5px; color: #475569; }
</style></head><body>
<div class="doc-sheet">
  <div class="topbar"></div>
  <div class="header">
    <div class="seller">
      ${logoHtml(company, 48, 150, 6)}
      <h1>${esc(sellerName)}</h1>
      ${if (company.address.isNotBlank()) "<div>${multiline(company.address)}</div>" else ""}
      ${if (company.gstin.isNotBlank()) "<div><strong>GSTIN:</strong> ${esc(company.gstin.trim().uppercase())}</div>" else ""}
      ${if (showMobile && company.phone.isNotBlank()) "<div><strong>Mobile:</strong> ${esc(company.phone)}</div>" else ""}
    </div>
    <div>
      <div class="quo-title">$docTitle</div>
      <div class="quo-meta"><table>
        <tr><td>$docNumLabel</td><td>${esc(docNumber)}</td></tr>
        <tr><td>Date</td><td>$formattedDate</td></tr>
        ${if (formattedExpiry.isNotBlank()) "<tr><td>Valid Until</td><td>$formattedExpiry</td></tr>" else ""}
        <tr><td>Place of Supply</td><td>${esc(placeOfSupply)}</td></tr>
      </table></div>
    </div>
  </div>
  <div class="parties">
    <div class="party">
      <span class="tag">BILL TO</span>
      <h2>${esc(custName)}</h2>
      ${if (billAddr.isNotBlank()) "<div>${multiline(billAddr)}</div>" else ""}
      ${if (billLoc.isNotBlank()) "<div>${esc(billLoc)}</div>" else ""}
      ${if (quotation.customerPhone.isNotBlank()) "<div>Mobile: ${esc(quotation.customerPhone)}</div>" else ""}
      <div><strong>Place of Supply:</strong> ${esc(placeOfSupply)}</div>
    </div>
    <div class="party">
      <span class="tag">SHIP TO</span>
      <h2>${esc(custName)}</h2>
      <div>${multiline(shipAddr)}</div>
      ${if (shipLoc.isNotBlank()) "<div>${esc(shipLoc)}</div>" else ""}
      ${if (quotation.customerPhone.isNotBlank()) "<div>Mobile: ${esc(quotation.customerPhone)}</div>" else ""}
    </div>
  </div>
  <table class="items">
    <thead><tr>
      <th class="center">S.NO.</th><th>ITEM</th>
      ${if (showHsn) """<th class="center">HSN</th>""" else ""}
      <th class="right">QTY</th><th class="right">RATE</th>
      ${if (hasItemDiscount) """<th class="right">DISC</th>""" else ""}
      <th class="right">TAX</th><th class="right">AMOUNT</th>
    </tr></thead>
    <tbody>
      $rowsHtml
      <tr class="subtotal-row">
        <td colspan="${if (showHsn) 3 else 2}">SUBTOTAL</td>
        <td class="right">${fmtQty(totalQty)}</td>
        <td class="right muted">—</td>
        ${if (hasItemDiscount) """<td class="right" style="color:#dc2626;">-₹ ${fmtInr(itemDiscountsTotal)}</td>""" else ""}
        <td class="right">₹ ${fmtInr(quotation.taxAmount)}</td>
        <td class="right">₹ ${fmtInr(quotation.grandTotal)}</td>
      </tr>
    </tbody>
  </table>
  <div class="bottom">
    <div class="bottom-left">
      $hsnSummaryHtml
      ${if (effectiveTerms.isNotBlank()) """<div class="section-title">Terms &amp; Conditions</div><div>${multiline(effectiveTerms)}</div>""" else ""}
      ${if (isProforma) """<div style="margin-top:10px;padding:7px 10px;background:#f8fafc;border:1px dashed #94a3b8;border-radius:4px;font-size:9.5px;color:#334155;"><strong>Statutory Notice:</strong> Pro-Forma Invoice issued strictly for advance payment / requisition purposes. Not a Tax Invoice under Section 31 of the CGST Act, 2017.</div>""" else ""}
      ${if (bankDetailsAvailable(company)) """
      <div style="margin-top:14px;">
        <div class="section-title">Bank Details</div>
        <table style="font-size:10.5px;">
          ${if (company.bankName.isNotBlank()) """<tr><td style="padding-right:10px;">Bank Name:</td><td>${esc(company.bankName)}</td></tr>""" else ""}
          ${if (company.bankAccountNo.isNotBlank()) """<tr><td style="padding-right:10px;">A/C No:</td><td>${esc(company.bankAccountNo)}</td></tr>""" else ""}
          ${if (company.bankIfsc.isNotBlank()) """<tr><td style="padding-right:10px;">IFSC Code:</td><td>${esc(company.bankIfsc)}</td></tr>""" else ""}
          ${if (company.bankBranch.isNotBlank()) """<tr><td style="padding-right:10px;">Branch:</td><td>${esc(company.bankBranch)}</td></tr>""" else ""}
        </table>
      </div>""" else ""}
    </div>
    <div class="bottom-right">
      <div class="totals-box"><table>
        <tr><td>Taxable Amount</td><td class="right">₹ ${fmtInr(quotation.subtotal)}</td></tr>
        ${if (quotation.isDiscountBeforeTax) discRow else ""}
        $taxRowsHtml
        ${if (!quotation.isDiscountBeforeTax) discRow else ""}
        ${if (abs(roundOff) >= 0.005) """<tr><td>Round Off</td><td class="right">${if (roundOff >= 0) "+" else ""}₹ ${fmtInr(roundOff)}</td></tr>""" else ""}
        <tr class="total-row"><td>Total Amount</td><td class="right">₹ ${fmtInr(quotation.grandTotal)}</td></tr>
      </table></div>
      <div class="words"><div class="label">Total Amount (in words)</div><div>${esc(amountToWordsInr(quotation.grandTotal))}</div></div>
      <div class="signature">
        ${sigImg.ifBlank { """<div style="height:48px;width:170px;margin:0 0 6px auto;border:1px dashed #000;border-radius:4px;display:flex;align-items:center;justify-content:center;font-size:10px;font-style:italic;">Sign here</div>""" }}
        Authorised Signature for<br/>${esc(sellerName)}
      </div>
    </div>
  </div>
  <div class="footer-note">This is a computer-generated quotation.</div>
</div>
</body></html>"""
    }

    // =========================================================================
    // 2. CREDIT NOTE (mirrors backend/src/pdf/creditNoteHtml.js)
    // =========================================================================

    fun buildCreditNoteHtml(
        company: Company,
        creditNote: CreditNoteEntity,
        items: List<LineItem>,
        template: String = company.invoiceTemplate
    ): String {
        val resolvedTpl = normalizeTemplate(template.ifBlank { company.effectiveCreditNoteTemplate })
        val cnNo = creditNote.creditNoteNumber.ifBlank { "CN-${creditNote.id}" }
        val formattedDate = formatDateDmy(null, creditNote.createdAt)
        val sellerName = company.firmName.ifBlank { "Your Business" }
        val partyName = creditNote.customerName.ifBlank { "Customer" }
        val isSplit = isIntraState(company, null)
        val (sortedRates, _) = aggregateTaxes(items, isSplit)
        val taxRatePct = if (creditNote.subtotal > 0.0 && creditNote.taxAmount > 0.0) {
            (creditNote.taxAmount / creditNote.subtotal) * 100.0
        } else 0.0

        return when (resolvedTpl) {
            "modern" -> buildModernCreditNoteHtml(company, creditNote, items, cnNo, formattedDate, sellerName, partyName, isSplit, taxRatePct)
            "standard" -> buildStandardCreditNoteHtml(company, creditNote, items, cnNo, formattedDate, sellerName, partyName, isSplit, taxRatePct)
            else -> buildSpreadsheetCreditNoteHtml(company, creditNote, items, cnNo, formattedDate, sellerName, partyName, isSplit, sortedRates)
        }
    }

    private fun buildSpreadsheetCreditNoteHtml(
        company: Company,
        cn: CreditNoteEntity,
        items: List<LineItem>,
        cnNo: String,
        formattedDate: String,
        sellerName: String,
        partyName: String,
        isSplit: Boolean,
        sortedRates: List<TaxBucket>
    ): String {
        val taxRowsHtml = if (sortedRates.isEmpty() || sortedRates.all { it.tax <= 0.004 }) {
            if (isSplit) {
                val half = cn.taxAmount / 2.0
                """<tr><td style="padding:4px 10px;border-bottom:1px solid #e5e7eb;">CGST</td><td style="padding:4px 10px;text-align:right;border-bottom:1px solid #e5e7eb;">${fmtInr(half)}</td></tr>
                   <tr><td style="padding:4px 10px;border-bottom:1px solid #e5e7eb;">SGST</td><td style="padding:4px 10px;text-align:right;border-bottom:1px solid #e5e7eb;">${fmtInr(half)}</td></tr>"""
            } else {
                """<tr><td style="padding:4px 10px;border-bottom:1px solid #e5e7eb;">IGST</td><td style="padding:4px 10px;text-align:right;border-bottom:1px solid #e5e7eb;">${fmtInr(cn.taxAmount)}</td></tr>"""
            }
        } else {
            sortedRates.filter { it.tax > 0.004 }.joinToString("\n") { r ->
                if (isSplit) {
                    val halfLbl = formatRateLabel(r.gstRate / 2.0)
                    """<tr><td style="padding:4px 10px;border-bottom:1px solid #e5e7eb;">CGST ($halfLbl%)</td><td style="padding:4px 10px;text-align:right;border-bottom:1px solid #e5e7eb;">${fmtInr(r.tax / 2.0)}</td></tr>
                       <tr><td style="padding:4px 10px;border-bottom:1px solid #e5e7eb;">SGST ($halfLbl%)</td><td style="padding:4px 10px;text-align:right;border-bottom:1px solid #e5e7eb;">${fmtInr(r.tax / 2.0)}</td></tr>"""
                } else {
                    """<tr><td style="padding:4px 10px;border-bottom:1px solid #e5e7eb;">IGST (${formatRateLabel(r.gstRate)}%)</td><td style="padding:4px 10px;text-align:right;border-bottom:1px solid #e5e7eb;">${fmtInr(r.tax)}</td></tr>"""
                }
            }
        }

        val itemRowsHtml = if (items.isNotEmpty()) {
            items.mapIndexed { idx, it ->
                val taxable = it.subtotal
                val tax = it.gstAmount
                if (isSplit) {
                    val halfLbl = formatRateLabel(it.gstRatePercent / 2.0)
                    """<tr>
                        <td style="border:1px solid #555555;padding:6px 4px;text-align:center;">${idx + 1}</td>
                        <td style="border:1px solid #555555;padding:6px 8px;font-weight:700;">${esc(it.title)}</td>
                        <td style="border:1px solid #555555;padding:6px 4px;text-align:center;font-family:monospace;">${esc(it.sku.ifBlank { "—" })}</td>
                        <td style="border:1px solid #555555;padding:6px 6px;text-align:right;">${fmtQty(it.quantity)} <span style="font-size:9px;color:#555">${esc(it.unit.ifBlank { "pcs" })}</span></td>
                        <td style="border:1px solid #555555;padding:6px 6px;text-align:right;">${fmtInr(it.baseUnitPrice)}</td>
                        <td style="border:1px solid #555555;padding:6px 4px;text-align:right;">$halfLbl%</td>
                        <td style="border:1px solid #555555;padding:6px 4px;text-align:right;">${fmtInr(tax / 2.0)}</td>
                        <td style="border:1px solid #555555;padding:6px 4px;text-align:right;">$halfLbl%</td>
                        <td style="border:1px solid #555555;padding:6px 4px;text-align:right;">${fmtInr(tax / 2.0)}</td>
                        <td style="border:1px solid #555555;padding:6px 8px;text-align:right;font-weight:600;">${fmtInr(taxable)}</td>
                    </tr>"""
                } else {
                    val fullLbl = formatRateLabel(it.gstRatePercent)
                    """<tr>
                        <td style="border:1px solid #555555;padding:6px 4px;text-align:center;">${idx + 1}</td>
                        <td style="border:1px solid #555555;padding:6px 8px;font-weight:700;">${esc(it.title)}</td>
                        <td style="border:1px solid #555555;padding:6px 6px;text-align:center;font-family:monospace;">${esc(it.sku.ifBlank { "—" })}</td>
                        <td style="border:1px solid #555555;padding:6px 6px;text-align:right;">${fmtQty(it.quantity)} <span style="font-size:9px;color:#555">${esc(it.unit.ifBlank { "pcs" })}</span></td>
                        <td style="border:1px solid #555555;padding:6px 6px;text-align:right;">${fmtInr(it.baseUnitPrice)}</td>
                        <td style="border:1px solid #555555;padding:6px 6px;text-align:right;">$fullLbl%</td>
                        <td style="border:1px solid #555555;padding:6px 6px;text-align:right;">${fmtInr(tax)}</td>
                        <td style="border:1px solid #555555;padding:6px 8px;text-align:right;font-weight:600;">${fmtInr(taxable)}</td>
                    </tr>"""
                }
            }.joinToString("\n")
        } else {
            """<tr><td colspan="${if (isSplit) 10 else 8}" style="border:1px solid #555555;text-align:center;padding:12px;">${esc(cn.itemsSummary.ifBlank { "Sales Return" })} — <strong>₹ ${fmtInr(cn.totalAmount)}</strong></td></tr>"""
        }

        val sigImg = signatureImgHtml(company, 44, 140, alignCenter = true)
        val notesOrTerms = cn.notes.ifBlank { company.termsAndConditions }.trim()
        return """<!doctype html><html><head><meta charset="utf-8"/>
<style>
  @page { size: A4; margin: 10mm; }
  * { box-sizing: border-box; }
  body { font-family: $DOC_FONT_FAMILY; color: #000000; font-size: 10.5px; margin: 0; padding: 0; line-height: 1.45; background: #ffffff; }
  .cn-sheet { width: 100%; padding: 6px 4px; }
</style></head><body>
<div class="cn-sheet">
  <table style="width:100%;border-collapse:collapse;margin-bottom:8px;">
    <tr>
      <td style="vertical-align:top;width:60%;">
        ${logoHtml(company, 50, 140, 6)}
        <div style="font-size:14px;font-weight:700;text-transform:uppercase;">${esc(sellerName)}</div>
        <div style="font-size:10px;color:#222;margin-top:3px;line-height:1.4;max-width:420px;">
          ${if (company.address.isNotBlank()) "<div>${multiline(company.address)}</div>" else ""}
          ${if (company.gstin.isNotBlank()) "<div>GSTIN ${esc(company.gstin.trim().uppercase())}</div>" else ""}
          ${if (company.phone.isNotBlank()) "<div>Mobile: ${esc(company.phone)}</div>" else ""}
        </div>
      </td>
      <td style="vertical-align:top;width:40%;text-align:right;">
        <div style="font-size:21px;font-weight:700;color:#000;letter-spacing:0.5px;text-transform:uppercase;">CREDIT NOTE</div>
        <div style="font-size:10px;font-weight:600;color:#475569;margin-top:2px;">Section 34 GST Sales Return</div>
      </td>
    </tr>
  </table>

  <table style="width:100%;border-collapse:collapse;border:1px solid #555555;">
    <tr>
      <td style="width:50%;border-right:1px solid #555555;padding:8px 10px;vertical-align:top;">
        <table style="width:100%;font-size:10px;">
          <tr><td style="color:#475569;padding:2px 0;width:44%;">Credit Note #</td><td style="font-weight:700;font-family:monospace;">${esc(cnNo)}</td></tr>
          <tr><td style="color:#475569;padding:2px 0;">Credit Note Date</td><td style="font-weight:700;">$formattedDate</td></tr>
          ${if (cn.originalInvoiceNumber.isNotBlank()) """<tr><td style="color:#475569;padding:2px 0;">Original Invoice #</td><td style="font-weight:700;font-family:monospace;">${esc(cn.originalInvoiceNumber)}</td></tr>""" else ""}
        </table>
      </td>
      <td style="width:50%;padding:8px 10px;vertical-align:top;">
        <table style="width:100%;font-size:10px;">
          <tr><td style="color:#475569;padding:2px 0;width:38%;">Reason</td><td style="font-weight:700;">${esc(cn.reason.ifBlank { "Sales Return" })}</td></tr>
          <tr><td style="color:#475569;padding:2px 0;">Place of Supply</td><td style="font-weight:600;">${esc(formatPlaceOfSupply(null, company.stateCode))}</td></tr>
        </table>
      </td>
    </tr>
    <tr><td colspan="2" style="border-top:1px solid #555555;background:#f8fafc;padding:5px 10px;font-weight:700;font-size:10px;text-transform:uppercase;">Credited To (Party)</td></tr>
    <tr><td colspan="2" style="border-top:1px solid #555555;padding:8px 10px;font-size:10.5px;">
      <div style="font-weight:700;font-size:11.5px;">${esc(partyName)}</div>
      ${if (cn.customerPhone.isNotBlank()) "<div>Mobile: ${esc(cn.customerPhone)}</div>" else ""}
    </td></tr>
  </table>

  <table style="width:100%;border-collapse:collapse;margin-top:8px;font-size:10px;">
    <thead>
      ${if (isSplit) """
      <tr style="background:#f1f5f9;">
        <th rowspan="2" style="border:1px solid #555555;padding:5px 4px;width:30px;">#</th>
        <th rowspan="2" style="border:1px solid #555555;padding:5px 8px;text-align:left;">Item &amp; Description</th>
        <th rowspan="2" style="border:1px solid #555555;padding:5px 4px;width:64px;">HSN/SAC</th>
        <th rowspan="2" style="border:1px solid #555555;padding:5px 6px;width:68px;text-align:right;">Qty</th>
        <th rowspan="2" style="border:1px solid #555555;padding:5px 6px;width:70px;text-align:right;">Rate</th>
        <th colspan="2" style="border:1px solid #555555;padding:4px;">CGST</th>
        <th colspan="2" style="border:1px solid #555555;padding:4px;">SGST</th>
        <th rowspan="2" style="border:1px solid #555555;padding:5px 8px;width:82px;text-align:right;">Amount</th>
      </tr>
      <tr style="background:#f1f5f9;">
        <th style="border:1px solid #555555;padding:3px 4px;width:42px;text-align:right;">%</th>
        <th style="border:1px solid #555555;padding:3px 4px;width:58px;text-align:right;">Amt</th>
        <th style="border:1px solid #555555;padding:3px 4px;width:42px;text-align:right;">%</th>
        <th style="border:1px solid #555555;padding:3px 4px;width:58px;text-align:right;">Amt</th>
      </tr>""" else """
      <tr style="background:#f1f5f9;">
        <th style="border:1px solid #555555;padding:5px 4px;width:30px;">#</th>
        <th style="border:1px solid #555555;padding:5px 8px;text-align:left;">Item &amp; Description</th>
        <th style="border:1px solid #555555;padding:5px 6px;width:70px;">HSN/SAC</th>
        <th style="border:1px solid #555555;padding:5px 6px;width:74px;text-align:right;">Qty</th>
        <th style="border:1px solid #555555;padding:5px 6px;width:78px;text-align:right;">Rate</th>
        <th style="border:1px solid #555555;padding:5px 6px;width:56px;text-align:right;">IGST %</th>
        <th style="border:1px solid #555555;padding:5px 6px;width:74px;text-align:right;">IGST Amt</th>
        <th style="border:1px solid #555555;padding:5px 8px;width:88px;text-align:right;">Amount</th>
      </tr>"""}
    </thead>
    <tbody>$itemRowsHtml</tbody>
  </table>

  <table style="width:100%;border-collapse:collapse;border:1px solid #555555;border-top:none;">
    <tr>
      <td style="width:55%;border-right:1px solid #555555;padding:10px;vertical-align:top;">
        <div style="font-size:9.5px;color:#475569;">Total Credit Amount (in words)</div>
        <div style="font-weight:700;margin-top:2px;">${esc(amountToWordsInr(cn.totalAmount))}</div>
        ${if (notesOrTerms.isNotBlank()) """<div style="margin-top:12px;font-size:9.5px;font-weight:700;text-transform:uppercase;">Notes / Terms</div><div style="font-size:9.5px;color:#334155;margin-top:2px;">${multiline(notesOrTerms)}</div>""" else ""}
      </td>
      <td style="width:45%;padding:0;vertical-align:top;">
        <table style="width:100%;border-collapse:collapse;font-size:10px;">
          <tr><td style="padding:5px 10px;border-bottom:1px solid #e5e7eb;">Taxable Subtotal</td><td style="padding:5px 10px;text-align:right;border-bottom:1px solid #e5e7eb;">${fmtInr(cn.subtotal)}</td></tr>
          $taxRowsHtml
          <tr style="background:#f8fafc;font-weight:800;font-size:12px;">
            <td style="padding:7px 10px;border-top:1px solid #555555;border-bottom:1px solid #555555;">TOTAL CREDIT</td>
            <td style="padding:7px 10px;text-align:right;border-top:1px solid #555555;border-bottom:1px solid #555555;">₹ ${fmtInr(cn.totalAmount)}</td>
          </tr>
        </table>
        <div style="padding:10px;text-align:center;">
          <div style="font-size:10px;font-weight:700;margin-bottom:4px;">For ${esc(sellerName)}</div>
          ${sigImg.ifBlank { """<div style="height:36px;"></div>""" }}
          <div style="border-top:1px solid #555555;width:140px;margin:4px auto 0;padding-top:2px;font-size:9.5px;">Authorized Signatory</div>
        </div>
      </td>
    </tr>
  </table>
  <div style="margin-top:14px;text-align:center;font-size:9.5px;color:#475569;">This is a Computer Generated GST Credit Note issued in accordance with Section 34 of the CGST Act.</div>
</div>
</body></html>"""
    }

    private fun buildModernCreditNoteHtml(
        company: Company,
        cn: CreditNoteEntity,
        items: List<LineItem>,
        cnNo: String,
        formattedDate: String,
        sellerName: String,
        partyName: String,
        isSplit: Boolean,
        taxRatePct: Double
    ): String {
        val rowsHtml = if (items.isNotEmpty()) {
            items.mapIndexed { idx, it ->
                """<tr>
                    <td style="padding:9px 10px;border-bottom:1px solid #e2e8f0;text-align:center;color:#64748b;">${idx + 1}</td>
                    <td style="padding:9px 10px;border-bottom:1px solid #e2e8f0;font-weight:600;">${esc(it.title)}</td>
                    <td style="padding:9px 10px;border-bottom:1px solid #e2e8f0;text-align:center;font-family:monospace;">${esc(it.sku.ifBlank { "—" })}</td>
                    <td style="padding:9px 10px;border-bottom:1px solid #e2e8f0;text-align:right;">${fmtQty(it.quantity)} ${esc(it.unit.ifBlank { "PCS" })}</td>
                    <td style="padding:9px 10px;border-bottom:1px solid #e2e8f0;text-align:right;">₹ ${fmtInr(it.baseUnitPrice)}</td>
                    <td style="padding:9px 10px;border-bottom:1px solid #e2e8f0;text-align:right;">${formatRateLabel(it.gstRatePercent)}%</td>
                    <td style="padding:9px 10px;border-bottom:1px solid #e2e8f0;text-align:right;font-weight:700;">₹ ${fmtInr(it.total)}</td>
                </tr>"""
            }.joinToString("\n")
        } else {
            """<tr><td colspan="7" style="padding:14px;text-align:center;border-bottom:1px solid #e2e8f0;">${esc(cn.itemsSummary.ifBlank { "Sales Return" })} — <strong>₹ ${fmtInr(cn.totalAmount)}</strong></td></tr>"""
        }
        val sigImg = signatureImgHtml(company, 52, 160, alignCenter = false)
        return """<!doctype html><html><head><meta charset="utf-8"/>
<style>
  @page { size: A4; margin: 10mm; }
  * { box-sizing: border-box; }
  body { font-family: $DOC_FONT_FAMILY; color: #0f172a; font-size: 11px; margin: 0; padding: 0; line-height: 1.5; background: #ffffff; }
  .doc-sheet { width: 100%; padding: 8px 6px; }
</style></head><body>
<div class="doc-sheet">
  <div style="height:6px;background:linear-gradient(90deg,#4f46e5,#7c3aed);border-radius:4px;margin-bottom:18px;"></div>
  <div style="display:flex;justify-content:space-between;align-items:flex-start;gap:20px;margin-bottom:18px;">
    <div>
      ${logoHtml(company, 46, 140, 6)}
      <h1 style="margin:0 0 4px;font-size:18px;color:#0f172a;">${esc(sellerName)}</h1>
      ${if (company.address.isNotBlank()) """<div style="color:#475569;max-width:340px;">${multiline(company.address)}</div>""" else ""}
      ${if (company.gstin.isNotBlank()) """<div style="margin-top:3px;font-weight:600;">GSTIN: ${esc(company.gstin.trim().uppercase())}</div>""" else ""}
      ${if (company.phone.isNotBlank()) "<div>Mobile: ${esc(company.phone)}</div>" else ""}
    </div>
    <div style="text-align:right;">
      <div style="font-size:22px;font-weight:800;color:#6d28d9;letter-spacing:0.5px;">CREDIT NOTE</div>
      <div style="margin-top:6px;font-family:monospace;font-size:13px;font-weight:700;">${esc(cnNo)}</div>
      <div style="color:#475569;">Date: <strong>$formattedDate</strong></div>
      ${if (cn.originalInvoiceNumber.isNotBlank()) """<div style="color:#475569;">Against: <strong>${esc(cn.originalInvoiceNumber)}</strong></div>""" else ""}
    </div>
  </div>
  <div style="background:#f8fafc;border:1px solid #e2e8f0;border-radius:8px;padding:12px 14px;margin-bottom:16px;display:flex;justify-content:space-between;gap:16px;">
    <div>
      <div style="font-size:9.5px;font-weight:700;text-transform:uppercase;color:#6d28d9;letter-spacing:0.5px;">Credited To</div>
      <div style="font-size:13px;font-weight:700;margin-top:2px;">${esc(partyName)}</div>
      ${if (cn.customerPhone.isNotBlank()) """<div style="color:#475569;">Mobile: ${esc(cn.customerPhone)}</div>""" else ""}
    </div>
    <div style="text-align:right;">
      <div style="font-size:9.5px;font-weight:700;text-transform:uppercase;color:#64748b;">Reason</div>
      <div style="font-weight:700;color:#0f172a;margin-top:2px;">${esc(cn.reason.ifBlank { "Sales Return" })}</div>
    </div>
  </div>
  <table style="width:100%;border-collapse:collapse;border:1px solid #e2e8f0;">
    <thead><tr style="background:#1e293b;color:#ffffff;text-align:left;font-size:10px;text-transform:uppercase;">
      <th style="padding:8px 10px;text-align:center;">#</th>
      <th style="padding:8px 10px;">Item</th>
      <th style="padding:8px 10px;text-align:center;">HSN</th>
      <th style="padding:8px 10px;text-align:right;">Qty</th>
      <th style="padding:8px 10px;text-align:right;">Rate</th>
      <th style="padding:8px 10px;text-align:right;">Tax</th>
      <th style="padding:8px 10px;text-align:right;">Total</th>
    </tr></thead>
    <tbody>$rowsHtml</tbody>
  </table>
  <div style="display:flex;justify-content:space-between;margin-top:18px;gap:22px;">
    <div style="flex:1;">
      <div style="background:#faf5ff;border:1px solid #e9d5ff;border-radius:6px;padding:8px 12px;">
        <div style="font-size:9.5px;font-weight:700;text-transform:uppercase;color:#6d28d9;">Total Credit (in words)</div>
        <div style="font-weight:600;color:#4c1d95;margin-top:2px;">${esc(amountToWordsInr(cn.totalAmount))}</div>
      </div>
      ${if (cn.notes.isNotBlank()) """<div style="margin-top:10px;font-size:10px;color:#475569;"><strong>Notes:</strong> ${multiline(cn.notes)}</div>""" else ""}
      ${if (company.termsAndConditions.isNotBlank()) """<div style="margin-top:8px;font-size:10px;color:#475569;"><strong>Terms:</strong> ${multiline(company.termsAndConditions)}</div>""" else ""}
    </div>
    <div style="width:260px;">
      <table style="width:100%;border-collapse:collapse;">
        <tr><td style="padding:4px 0;color:#475569;">Taxable Subtotal</td><td style="padding:4px 0;text-align:right;">₹ ${fmtInr(cn.subtotal)}</td></tr>
        ${if (isSplit) """
        <tr><td style="padding:4px 0;color:#475569;">CGST @${formatRateLabel(taxRatePct / 2.0)}%</td><td style="padding:4px 0;text-align:right;">₹ ${fmtInr(cn.taxAmount / 2.0)}</td></tr>
        <tr><td style="padding:4px 0;color:#475569;">SGST @${formatRateLabel(taxRatePct / 2.0)}%</td><td style="padding:4px 0;text-align:right;">₹ ${fmtInr(cn.taxAmount / 2.0)}</td></tr>"""
        else """<tr><td style="padding:4px 0;color:#475569;">IGST @${formatRateLabel(taxRatePct)}%</td><td style="padding:4px 0;text-align:right;">₹ ${fmtInr(cn.taxAmount)}</td></tr>"""}
        <tr style="border-top:2px solid #0f172a;font-size:14px;font-weight:800;color:#6d28d9;">
          <td style="padding:8px 0;">TOTAL CREDIT</td>
          <td style="padding:8px 0;text-align:right;">₹ ${fmtInr(cn.totalAmount)}</td>
        </tr>
      </table>
      <div style="margin-top:18px;text-align:right;display:flex;flex-direction:column;align-items:flex-end;">
        <div style="min-width:170px;text-align:right;">
          ${sigImg.ifBlank { """<div style="height:44px;width:160px;margin:0 0 6px auto;border:1px dashed #94a3b8;border-radius:6px;display:flex;align-items:center;justify-content:center;color:#94a3b8;font-size:10px;">Authorized Signatory</div>""" }}
          <div style="border-top:1px solid #cbd5e1;padding-top:5px;">
            <div style="font-weight:700;font-size:10.5px;">For ${esc(sellerName)}</div>
            <div style="font-size:9.5px;color:#64748b;">Authorized Signatory</div>
          </div>
        </div>
      </div>
    </div>
  </div>
  <div style="margin-top:22px;padding-top:8px;border-top:1px solid #e2e8f0;text-align:center;font-size:9.5px;color:#64748b;">This is a Computer Generated GST Credit Note issued in accordance with Section 34 of the CGST Act.</div>
</div>
</body></html>"""
    }

    private fun buildStandardCreditNoteHtml(
        company: Company,
        cn: CreditNoteEntity,
        items: List<LineItem>,
        cnNo: String,
        formattedDate: String,
        sellerName: String,
        partyName: String,
        isSplit: Boolean,
        taxRatePct: Double
    ): String {
        val totalQty = items.sumOf { it.quantity }
        val rowsHtml = if (items.isNotEmpty()) {
            items.mapIndexed { idx, it ->
                """<tr>
                    <td class="center">${idx + 1}</td>
                    <td><strong>${esc(it.title)}</strong></td>
                    <td class="center">${esc(it.sku.ifBlank { "—" })}</td>
                    <td class="right">${fmtQty(it.quantity)} ${esc(it.unit.ifBlank { "PCS" })}</td>
                    <td class="right">₹ ${fmtInr(it.baseUnitPrice)}</td>
                    <td class="right">₹ ${fmtInr(it.gstAmount)}<div class="tax-pct">(${formatRateLabel(it.gstRatePercent)}%)</div></td>
                    <td class="right strong">₹ ${fmtInr(it.total)}</td>
                </tr>"""
            }.joinToString("\n")
        } else {
            """<tr><td colspan="7" class="center" style="padding:14px;">${esc(cn.itemsSummary.ifBlank { "Sales Return" })} — <strong>₹ ${fmtInr(cn.totalAmount)}</strong></td></tr>"""
        }
        val sigImg = signatureImgHtml(company, 54, 170, alignCenter = false)
        return """<!doctype html><html><head><meta charset="utf-8"/>
<style>
  @page { size: A4; margin: 10mm; }
  * { box-sizing: border-box; }
  body { font-family: $DOC_FONT_FAMILY; color: #000000; font-size: 11.5px; margin: 0; padding: 0; background: #ffffff; }
  .doc-sheet { width: 100%; padding: 6px 4px; }
  .topbar { height: 6px; background: $CREDIT_NOTE_ACCENT; border-radius: 3px; margin-bottom: 18px; }
  .header { display: flex; justify-content: space-between; margin-bottom: 18px; }
  .seller h1 { font-size: 19px; margin: 0 0 5px; }
  .seller div { margin-bottom: 2px; max-width: 380px; }
  .cn-title { font-size: 22px; font-weight: 800; text-align: right; margin-bottom: 4px; color: $CREDIT_NOTE_ACCENT; letter-spacing: 1px; }
  .cn-subtitle { font-size: 10.5px; font-weight: 700; text-align: right; margin-bottom: 6px; text-transform: uppercase; letter-spacing: 0.4px; }
  .cn-badge { display: inline-block; padding: 4px 12px; border-radius: 4px; font-weight: 700; font-size: 10px; letter-spacing: 0.5px; text-transform: uppercase; margin-bottom: 8px; background: #f5f3ff; color: #6d28d9; border: 1px solid #ddd6fe; }
  .meta-table { margin-left: auto; border-collapse: collapse; }
  .meta-table td { padding: 3px 0 3px 16px; font-size: 11.5px; text-align: right; }
  .meta-table td:last-child { font-weight: 700; }
  .parties { display: flex; gap: 22px; margin-bottom: 16px; }
  .party { flex: 1; border-top: 2px solid $CREDIT_NOTE_ACCENT; padding-top: 8px; }
  .tag { display: inline-block; background: $CREDIT_NOTE_ACCENT; color: #fff; padding: 3px 11px; border-radius: 3px; font-weight: 700; font-size: 10px; letter-spacing: 0.5px; margin-bottom: 6px; }
  .party h2 { font-size: 14px; margin: 0 0 4px; }
  table.items { width: 100%; border-collapse: collapse; }
  table.items th { background: #1f2430; color: #fff; padding: 8px; font-size: 10.5px; text-align: left; }
  table.items td { padding: 8px; border-bottom: 1px solid #000000; vertical-align: top; }
  .center { text-align: center !important; }
  .right { text-align: right !important; white-space: nowrap; }
  .strong { font-weight: 700; }
  .tax-pct { font-size: 9.5px; }
  .subtotal-row td { background: #faf5ff; font-weight: 700; padding: 8px; border-top: 2px solid $CREDIT_NOTE_ACCENT; }
  .bottom { display: flex; justify-content: space-between; margin-top: 22px; gap: 24px; }
  .bottom-left, .bottom-right { flex: 1; }
  .words-block { background: #faf5ff; border: 1px solid #e9d5ff; border-radius: 4px; padding: 8px 12px; font-size: 11px; color: #4c1d95; }
  .section-title { font-weight: 700; margin-bottom: 5px; color: $CREDIT_NOTE_ACCENT; font-size: 11px; text-transform: uppercase; letter-spacing: 0.4px; }
  .totals { width: 100%; border-collapse: collapse; }
  .totals td { padding: 5px 0; }
  .totals tr.grand td { font-size: 13.5px; font-weight: 800; border-top: 2px solid #1f2430; border-bottom: 2px solid #1f2430; padding: 8px 0; color: $CREDIT_NOTE_ACCENT; }
  .signature-area { margin-top: 22px; text-align: right; }
  .footer { margin-top: 24px; padding-top: 10px; border-top: 1px solid #000000; font-size: 9.5px; text-align: center; }
</style></head><body>
<div class="doc-sheet">
  <div class="topbar"></div>
  <div class="header">
    <div class="seller">
      ${logoHtml(company, 46, 140, 6)}
      <h1>${esc(sellerName)}</h1>
      ${if (company.address.isNotBlank()) "<div>${multiline(company.address)}</div>" else ""}
      ${if (company.gstin.isNotBlank()) "<div><strong>GSTIN:</strong> ${esc(company.gstin.trim().uppercase())}</div>" else ""}
      ${if (company.phone.isNotBlank()) "<div><strong>Mobile:</strong> ${esc(company.phone)}</div>" else ""}
    </div>
    <div style="text-align:right;">
      <div class="cn-title">CREDIT NOTE</div>
      <div class="cn-subtitle">GST Sec. 34 Sales Return / Price Adjustment</div>
      <div class="cn-badge">CREDITED TO PARTY ACCOUNT</div>
      <table class="meta-table">
        <tr><td>Credit Note No.</td><td>${esc(cnNo)}</td></tr>
        <tr><td>Credit Note Date</td><td>$formattedDate</td></tr>
        ${if (cn.originalInvoiceNumber.isNotBlank()) "<tr><td>Original Invoice No.</td><td>${esc(cn.originalInvoiceNumber)}</td></tr>" else ""}
        <tr><td>Reason</td><td>${esc(cn.reason.ifBlank { "Sales Return" })}</td></tr>
      </table>
    </div>
  </div>
  <div class="parties">
    <div class="party">
      <span class="tag">CREDITED TO (PARTY)</span>
      <h2>${esc(partyName)}</h2>
      ${if (cn.customerPhone.isNotBlank()) "<div>Mobile: ${esc(cn.customerPhone)}</div>" else ""}
      <div>Place of Supply: ${esc(formatPlaceOfSupply(null, company.stateCode))}</div>
    </div>
    <div class="party">
      <span class="tag">RETURN REFERENCE &amp; REASON</span>
      <div style="font-size:12px;font-weight:700;color:#4c1d95;margin-bottom:5px;">${esc(cn.reason.ifBlank { "Sales Return" })}</div>
      <div>${if (cn.notes.isNotBlank()) multiline(cn.notes) else "Issued against returned goods / credit settlement."}</div>
    </div>
  </div>
  <table class="items">
    <thead><tr>
      <th style="width:34px;" class="center">#</th>
      <th>Returned Item &amp; Description</th>
      <th style="width:76px;" class="center">HSN/SAC</th>
      <th style="width:74px;" class="right">Qty</th>
      <th style="width:88px;" class="right">Rate</th>
      <th style="width:84px;" class="right">GST</th>
      <th style="width:98px;" class="right">Credit Value</th>
    </tr></thead>
    <tbody>
      $rowsHtml
      <tr class="subtotal-row">
        <td colspan="3" class="right">Return Summary</td>
        <td class="right">${fmtQty(totalQty)} Qty</td>
        <td></td>
        <td class="right">₹ ${fmtInr(cn.taxAmount)}</td>
        <td class="right">₹ ${fmtInr(cn.totalAmount)}</td>
      </tr>
    </tbody>
  </table>
  <div class="bottom">
    <div class="bottom-left">
      <div class="words-block"><strong>Credit Amount in Words:</strong><br/>${esc(amountToWordsInr(cn.totalAmount))}</div>
      ${if (company.termsAndConditions.isNotBlank()) """<div style="margin-top:14px;"><div class="section-title">Terms &amp; Conditions</div><div style="font-size:10.5px;">${multiline(company.termsAndConditions)}</div></div>""" else ""}
    </div>
    <div class="bottom-right">
      <table class="totals">
        <tr><td>Return Taxable Subtotal</td><td class="right">₹ ${fmtInr(cn.subtotal)}</td></tr>
        ${if (isSplit) """
        <tr><td>CGST @${formatRateLabel(taxRatePct / 2.0)}%</td><td class="right">₹ ${fmtInr(cn.taxAmount / 2.0)}</td></tr>
        <tr><td>SGST @${formatRateLabel(taxRatePct / 2.0)}%</td><td class="right">₹ ${fmtInr(cn.taxAmount / 2.0)}</td></tr>"""
        else """<tr><td>IGST @${formatRateLabel(taxRatePct)}%</td><td class="right">₹ ${fmtInr(cn.taxAmount)}</td></tr>"""}
        <tr class="grand"><td>TOTAL CREDIT AMOUNT</td><td class="right">₹ ${fmtInr(cn.totalAmount)}</td></tr>
      </table>
      <div class="signature-area">
        <div>For <strong>${esc(sellerName)}</strong></div>
        ${sigImg.ifBlank { """<div style="height:44px;border-bottom:1px dashed #000;display:inline-block;width:160px;margin:4px 0;line-height:44px;text-align:center;font-size:10px;">Authorized Signatory</div>""" }}
        <div style="font-size:10px;">Authorized Signatory</div>
      </div>
    </div>
  </div>
  <div class="footer">This is a Computer Generated GST Credit Note issued in accordance with Section 34 of the CGST Act.</div>
</div>
</body></html>"""
    }

    // =========================================================================
    // 3. PAYMENT RECEIPT / VOUCHER (mirrors backend/src/pdf/paymentReceiptHtml.js)
    // =========================================================================

    fun buildPaymentReceiptHtml(
        company: Company,
        payment: PaymentEntity,
        customerName: String,
        customerPhone: String
    ): String {
        val isOut = !payment.isJama
        val receiptNo = payment.receiptNumber.ifBlank {
            val prefix = if (isOut) "OUT" else "REC"
            "$prefix-${payment.id.toString().padStart(4, '0')}"
        }
        val mode = payment.paymentMode.ifBlank { "CASH" }.uppercase()
        val formattedDate = formatDateLong(payment.createdAt)
        val formattedTime = formatTime12h(payment.createdAt)
        val bannerGrad = if (isOut) "linear-gradient(135deg,#92400e 0%,#d97706 100%)" else "linear-gradient(135deg,#065f46 0%,#059669 100%)"
        val accent = if (isOut) PAYMENT_OUT_ACCENT else PAYMENT_IN_ACCENT
        val darkAccent = if (isOut) "#92400e" else "#065f46"
        val highlightBg = if (isOut) "#fffbeb" else "#ecfdf5"
        val highlightBorder = if (isOut) "#fde68a" else "#a7f3d0"
        val wordsColor = if (isOut) "#92400e" else "#047857"
        val displayName = customerName.ifBlank { payment.customerName }.ifBlank { if (isOut) "Supplier" else "Customer" }
        val displayPhone = customerPhone.ifBlank { payment.customerPhone }
        val sellerName = company.firmName.ifBlank { "Company" }
        val hasBank = bankDetailsAvailable(company) || company.upiVpa.isNotBlank()
        val sigImg = signatureImgHtml(company, 52, 165, alignCenter = false)
        val refNo = payment.clientReferenceId.takeIf { it.isNotBlank() }?.take(18).orEmpty()

        return """<!DOCTYPE html><html lang="en"><head><meta charset="UTF-8"/>
<style>
  @page { size: A4; margin: 12mm; }
  * { box-sizing: border-box; }
  body { font-family: $DOC_FONT_FAMILY; color: #000000; background: #ffffff; margin: 0; padding: 0; font-size: 12.5px; line-height: 1.5; }
  .receipt-container { width: 100%; border: 1px solid #e2e8f0; border-radius: 8px; overflow: hidden; }
  .top-banner { background: $bannerGrad; color: #ffffff; padding: 18px 22px; display: flex; justify-content: space-between; align-items: center; }
  .top-left { display: flex; align-items: center; gap: 12px; }
  .badge-pill { display: inline-block; background: rgba(255,255,255,0.2); border: 1px solid rgba(255,255,255,0.4); border-radius: 4px; padding: 2px 8px; font-size: 10px; font-weight: 800; letter-spacing: 0.7px; text-transform: uppercase; margin-bottom: 4px; }
  .title { font-size: 20px; font-weight: 800; letter-spacing: 0.4px; text-transform: uppercase; }
  .subtitle { font-size: 11px; color: #d1fae5; margin-top: 2px; }
  .receipt-tag { background: rgba(255,255,255,0.18); border: 1px solid rgba(255,255,255,0.35); border-radius: 6px; padding: 8px 14px; text-align: right; }
  .receipt-tag .number { font-size: 16px; font-weight: 800; letter-spacing: 0.4px; font-family: monospace; }
  .receipt-tag .date { font-size: 10.5px; color: #f1f5f9; margin-top: 2px; }
  .parties-grid { display: flex; border-bottom: 1px solid #e2e8f0; }
  .party-card { flex: 1; padding: 16px 20px; }
  .party-card.left { border-right: 1px solid #e2e8f0; }
  .party-card .label { font-size: 10.5px; font-weight: 700; text-transform: uppercase; letter-spacing: 0.5px; color: $accent; margin-bottom: 5px; }
  .party-card .name { font-size: 14.5px; font-weight: 700; color: #000000; margin-bottom: 3px; }
  .party-card .detail { font-size: 11.5px; color: #0f172a; margin: 2px 0; }
  .party-card .badge { display: inline-block; font-size: 10px; font-weight: 600; background: #f1f5f9; color: #0f172a; padding: 2px 6px; border-radius: 4px; margin-top: 4px; }
  .amount-highlight-box { background: $highlightBg; border-top: 2px solid $accent; border-bottom: 1px solid $highlightBorder; padding: 18px 22px; display: flex; justify-content: space-between; align-items: center; gap: 14px; }
  .amount-highlight-box .label { font-size: 11px; text-transform: uppercase; letter-spacing: 0.5px; font-weight: 700; color: $darkAccent; }
  .amount-highlight-box .words { font-size: 12px; font-weight: 600; color: $wordsColor; margin-top: 4px; max-width: 420px; }
  .amount-highlight-box .val { font-size: 25px; font-weight: 800; color: $darkAccent; white-space: nowrap; }
  .amount-highlight-box .mode-pill { display: inline-block; font-size: 10.5px; font-weight: 700; background: $accent; color: #ffffff; padding: 2px 9px; border-radius: 12px; margin-top: 4px; text-transform: uppercase; }
  table.details-table { width: 100%; border-collapse: collapse; }
  table.details-table td { padding: 10px 18px; border-bottom: 1px solid #e2e8f0; font-size: 12px; }
  table.details-table .key { width: 210px; font-weight: 600; color: #334155; background: #f8fafc; }
  .bottom-section { display: flex; justify-content: space-between; align-items: flex-end; padding: 18px 22px; gap: 20px; }
  .bank-box { background: #f8fafc; border: 1px solid #e2e8f0; border-radius: 6px; padding: 10px 14px; min-width: 240px; }
  .bank-title { font-size: 10.5px; font-weight: 700; text-transform: uppercase; color: $accent; margin-bottom: 4px; }
  .bank-item { font-size: 11px; color: #0f172a; margin: 2px 0; }
  .sign-box { text-align: right; min-width: 180px; }
  .sign-company { font-size: 11.5px; font-weight: 700; margin-bottom: 6px; }
  .sign-line { width: 170px; margin-left: auto; border-top: 1px solid #000000; padding-top: 4px; font-size: 10.5px; font-weight: 600; text-align: center; }
  .closing-note { text-align: center; padding: 10px 16px; font-size: 10.5px; color: #334155; background: #f8fafc; border-top: 1px solid #e2e8f0; }
</style></head><body>
<div class="receipt-container">
  <div class="top-banner">
    <div class="top-left">
      ${logoHtml(company, 44, 100, 0)}
      <div>
        <span class="badge-pill">${if (isOut) "PAYMENT VOUCHER" else "PAYMENT RECEIPT"}${if (payment.isVoid) " · VOIDED" else ""}</span>
        <div class="title">${if (isOut) "Official Payment Voucher" else "Official Payment Receipt"}</div>
        <div class="subtitle">${if (isOut) "Supplier Payout Confirmation &amp; Settlement Voucher" else "Valid GST Payment Voucher &amp; Acknowledgment"}</div>
      </div>
    </div>
    <div class="receipt-tag">
      <div class="number">${esc(receiptNo)}</div>
      <div class="date">$formattedDate at $formattedTime</div>
    </div>
  </div>

  <div class="parties-grid">
    <div class="party-card left">
      <div class="label">${if (isOut) "Paid To (Supplier / Vendor)" else "Received With Thanks From"}</div>
      <div class="name">${esc(displayName)}</div>
      ${if (displayPhone.isNotBlank()) """<div class="detail"><strong>Phone:</strong> ${esc(displayPhone)}</div>""" else ""}
    </div>
    <div class="party-card">
      <div class="label">Issued By</div>
      <div class="name">${esc(sellerName)}</div>
      ${if (company.phone.isNotBlank()) """<div class="detail"><strong>Phone:</strong> ${esc(company.phone)}</div>""" else ""}
      ${if (company.address.isNotBlank()) """<div class="detail">${multiline(company.address)}</div>""" else ""}
      ${if (company.gstin.isNotBlank()) """<div class="badge">GSTIN: ${esc(company.gstin.trim().uppercase())}</div>""" else ""}
    </div>
  </div>

  <div class="amount-highlight-box">
    <div>
      <div class="label">${if (isOut) "Total Paid Out Amount" else "Total Received Amount"}</div>
      <div class="words">${esc(amountToWordsInr(payment.amount))}</div>
    </div>
    <div style="text-align:right;">
      <div class="val">₹ ${fmtInr(payment.amount)}</div>
      <div class="mode-pill">Paid via ${esc(mode)}</div>
    </div>
  </div>

  <table class="details-table"><tbody>
    <tr><td class="key">${if (isOut) "Voucher Number" else "Receipt Number"}</td><td><strong>${esc(receiptNo)}</strong></td></tr>
    <tr><td class="key">Payment Date &amp; Time</td><td>$formattedDate at $formattedTime</td></tr>
    <tr><td class="key">Payment Mode</td><td><strong>${esc(mode)}</strong></td></tr>
    ${if (refNo.isNotBlank()) """<tr><td class="key">Reference #</td><td style="font-family:monospace;"><strong>${esc(refNo)}</strong></td></tr>""" else ""}
    ${if (payment.invoiceNumber.isNotBlank()) """<tr><td class="key">Against Invoice #</td><td><strong>${esc(payment.invoiceNumber)}</strong></td></tr>""" else ""}
    ${if (payment.notes.isNotBlank()) """<tr><td class="key">Notes / Purpose</td><td>${multiline(payment.notes)}</td></tr>""" else ""}
    ${if (payment.isVoid) """<tr><td class="key" style="color:#b91c1c;">Status</td><td style="color:#b91c1c;font-weight:700;">VOIDED${if (!payment.voidReason.isNullOrBlank()) " — ${esc(payment.voidReason)}" else ""}</td></tr>""" else ""}
  </tbody></table>

  <div class="bottom-section">
    <div>
      ${if (hasBank) """
      <div class="bank-box">
        <div class="bank-title">Bank / UPI Transfer Details</div>
        ${if (company.bankName.isNotBlank()) """<div class="bank-item"><strong>Bank:</strong> ${esc(company.bankName)}</div>""" else ""}
        ${if (company.bankAccountNo.isNotBlank()) """<div class="bank-item"><strong>Account No:</strong> ${esc(company.bankAccountNo)}</div>""" else ""}
        ${if (company.bankIfsc.isNotBlank()) """<div class="bank-item"><strong>IFSC Code:</strong> ${esc(company.bankIfsc)}</div>""" else ""}
        ${if (company.upiVpa.isNotBlank()) """<div class="bank-item"><strong>UPI ID:</strong> ${esc(company.upiVpa)}</div>""" else ""}
      </div>""" else ""}
    </div>
    <div class="sign-box">
      <div class="sign-company">For <strong>${esc(sellerName)}</strong></div>
      ${sigImg.ifBlank { """<div style="height:40px;"></div>""" }}
      <div class="sign-line">Authorized Signatory</div>
    </div>
  </div>

  <div class="closing-note">This is a computer generated ${if (isOut) "payment voucher" else "payment receipt"}. Thank you for your business!</div>
</div>
</body></html>"""
    }

    // =========================================================================
    // 4. SHIPPING LABEL (mirrors backend/src/pdf/shippingLabelHtml.js)
    // =========================================================================

    fun buildShippingLabelHtml(company: Company, invoice: Invoice): String {
        val partyName = invoice.shippingName?.takeIf { it.isNotBlank() }
            ?: invoice.billingName?.takeIf { it.isNotBlank() }
            ?: invoice.customerName.ifBlank { "Customer" }
        val partyPhone = invoice.shippingPhone?.takeIf { it.isNotBlank() }
            ?: invoice.billingPhone?.takeIf { it.isNotBlank() }
            ?: invoice.customerPhone
        val partyGstin = (invoice.shippingGstin?.takeIf { it.isNotBlank() } ?: invoice.customerGstin).trim().uppercase()
        val partyAddress = invoice.shippingAddress?.takeIf { it.isNotBlank() }
            ?: invoice.billingAddress.orEmpty()
        val shipPin = (invoice.shippingPincode?.takeIf { it.isNotBlank() } ?: invoice.billingPincode).orEmpty().trim()
        val rawCity = (invoice.shippingCity?.takeIf { it.isNotBlank() } ?: invoice.billingCity).orEmpty().trim()
        val partyCity = when {
            shipPin.isNotEmpty() && rawCity.isNotEmpty() -> "$rawCity - $shipPin"
            rawCity.isNotEmpty() -> rawCity
            else -> shipPin
        }
        val rawState = invoice.shippingState?.takeIf { it.isNotBlank() }
            ?: invoice.billingState?.takeIf { it.isNotBlank() }
            ?: invoice.customerState
        val partyState = rawState.trim().uppercase()
        val dateStr = formatDateDmy(invoice.invoiceDate, invoice.createdAt)
        val totalQty = invoice.items.sumOf { it.quantity }
        val isPrepaid = invoice.status == InvoiceStatus.PAID || invoice.balanceDue <= 0.01
        val badgeText = if (isPrepaid) "PREPAID" else "COD / DUE"
        val badgeBg = if (isPrepaid) "#059669" else "#0f172a"
        val displayItems = invoice.items.take(4)

        val itemsHtml = if (displayItems.isNotEmpty()) {
            displayItems.joinToString("\n") { it ->
                """<div class="item-line">
                    <span class="col-item-val">${esc(it.title)}</span>
                    <span class="col-pcs-val">${fmtQty(it.quantity)} ${esc(it.unit.ifBlank { "PCS" })}</span>
                </div>"""
            }
        } else {
            """<div class="item-line"><span class="col-item-val fill-dots"></span><span class="col-pcs-val fill-dots"></span></div>"""
        }

        return """<!DOCTYPE html><html lang="en"><head><meta charset="utf-8"/>
<style>
  @page { size: A4 portrait; margin: 4mm; }
  * { box-sizing: border-box; margin: 0; padding: 0; }
  html, body { background: #ffffff; font-family: $DOC_FONT_FAMILY; color: #000000; -webkit-print-color-adjust: exact; print-color-adjust: exact; }
  .cut-frame { width: 100%; border: 1.5px dashed #64748b; padding: 4mm; background: #ffffff; }
  .shipping-box { width: 100%; border: 2px solid #000000; background: #ffffff; overflow: hidden; }
  .meta-bar { display: flex; justify-content: space-between; align-items: center; padding: 2mm 3mm; border-bottom: 1.5px solid #000000; background: #f8fafc; font-size: 8.5pt; }
  .meta-bar strong { font-family: monospace; font-size: 9.5pt; }
  .pay-badge { background: $badgeBg; color: #ffffff; font-weight: 900; font-size: 8pt; letter-spacing: 0.6px; padding: 1mm 2.5mm; border-radius: 2px; text-transform: uppercase; }
  .header-grid { display: flex; border-bottom: 1.5px solid #000000; min-height: 28mm; }
  .header-col { padding: 2.2mm 2.8mm; }
  .party-col { flex: 1.4; border-right: 1.5px solid #000000; }
  .state-col { flex: 0.85; border-right: 1.5px solid #000000; display: flex; flex-direction: column; justify-content: center; align-items: center; text-align: center; }
  .transport-col { flex: 1; padding: 1.8mm 2.2mm; }
  .field-tag { font-size: 6.8pt; font-weight: 800; text-transform: uppercase; letter-spacing: 0.5px; margin-bottom: 1mm; color: #0f172a; }
  .party-name-val { font-size: 11.5pt; font-weight: 900; line-height: 1.2; margin-bottom: 1mm; }
  .party-info-row { font-size: 8pt; line-height: 1.3; margin-bottom: 0.6mm; }
  .party-addr-val { font-size: 7.8pt; line-height: 1.3; margin-top: 0.5mm; }
  .state-title { font-size: 7pt; font-weight: 800; text-transform: uppercase; letter-spacing: 0.6px; margin-bottom: 1mm; }
  .state-name-val { font-size: 12pt; font-weight: 900; letter-spacing: 0.5px; margin-bottom: 0.8mm; }
  .city-name-val { font-size: 8.2pt; font-weight: 700; }
  .transport-box { border: 1px solid #000000; padding: 1.4mm 2mm; height: 100%; display: flex; flex-direction: column; justify-content: space-between; }
  .transport-title { font-size: 7pt; font-weight: 900; text-transform: uppercase; letter-spacing: 0.5px; border-bottom: 1px solid #cbd5e1; padding-bottom: 0.8mm; margin-bottom: 1mm; text-align: center; }
  .fill-line { display: flex; align-items: flex-end; font-size: 7pt; margin-bottom: 1mm; }
  .fill-lbl { font-weight: 700; min-width: 48px; }
  .fill-dots { flex: 1; border-bottom: 1px dotted #000000; height: 8px; margin-left: 2px; }
  .items-section { padding: 2.2mm 3mm; border-bottom: 1.5px solid #000000; min-height: 18mm; }
  .items-header-row { display: flex; gap: 8mm; margin-bottom: 1.2mm; }
  .col-item-header { width: 65%; font-size: 7.8pt; font-weight: 900; text-transform: uppercase; letter-spacing: 0.5px; }
  .col-pcs-header { width: 30%; font-size: 7.8pt; font-weight: 900; text-transform: uppercase; letter-spacing: 0.5px; }
  .item-line { display: flex; gap: 8mm; align-items: center; font-size: 8pt; line-height: 1.3; margin-bottom: 0.8mm; }
  .col-item-val { width: 65%; font-weight: 700; }
  .col-pcs-val { width: 30%; font-weight: 800; }
  .bottom-grid { display: flex; border-bottom: 1.5px solid #000000; min-height: 16mm; }
  .remark-section { flex: 1.35; border-right: 1.5px solid #000000; padding: 2mm 2.8mm; }
  .remark-header { font-size: 7.5pt; font-weight: 900; text-transform: uppercase; margin-bottom: 1mm; }
  .remark-line { border-bottom: 1px dotted #000000; height: 10px; width: 100%; }
  .payment-section { flex: 1; padding: 2mm 2.8mm; }
  .payment-header { font-size: 7.5pt; font-weight: 900; text-transform: uppercase; margin-bottom: 2mm; }
  .payment-options { display: flex; align-items: center; gap: 6mm; }
  .pay-chk { display: inline-flex; align-items: center; gap: 5px; font-size: 8pt; font-weight: 800; }
  .chk-box { width: 13px; height: 13px; border: 1.5px solid #000000; border-radius: 2px; display: inline-flex; align-items: center; justify-content: center; font-size: 9pt; font-weight: 900; }
  .from-bar { padding: 2mm 3mm; font-size: 7.8pt; line-height: 1.35; background: #ffffff; }
</style></head><body>
<div class="cut-frame">
  <div class="shipping-box">
    <div class="meta-bar">
      <div>INVOICE #: <strong>${esc(invoice.invoiceNumber)}</strong> &nbsp;|&nbsp; DATE: <strong>$dateStr</strong> &nbsp;|&nbsp; ITEMS/QTY: <strong>${fmtQty(totalQty)} (${invoice.items.size})</strong></div>
      <span class="pay-badge">$badgeText</span>
    </div>

    <div class="header-grid">
      <div class="header-col party-col">
        <div class="field-tag">SHIP TO</div>
        <div class="party-name-val">${esc(partyName)}</div>
        ${if (partyPhone.isNotBlank()) """<div class="party-info-row">Number: <strong>${esc(partyPhone)}</strong></div>""" else """<div class="fill-line"><span class="fill-lbl" style="min-width:45px;">Number:</span><span class="fill-dots"></span></div>"""}
        ${if (partyGstin.isNotBlank()) """<div class="party-info-row">GSTIN: <strong>${esc(partyGstin)}</strong></div>""" else ""}
        ${if (partyAddress.isNotBlank()) """<div class="party-addr-val">${multiline(partyAddress)}<br/><strong>${esc(partyCity)}${if (partyState.isNotBlank()) ", ${esc(partyState)}" else ""}</strong></div>""" else """<div class="fill-line"><span class="fill-lbl" style="min-width:28px;">Add:</span><span class="fill-dots"></span></div>"""}
      </div>

      <div class="header-col state-col">
        <div class="state-title">STATE.</div>
        ${if (partyState.isNotBlank()) """<div class="state-name-val">${esc(partyState)}</div><div class="city-name-val">${esc(partyCity)}</div>"""
        else """<div style="width:100%;"><div class="fill-line"><span class="fill-lbl" style="min-width:36px;">State:</span><span class="fill-dots"></span></div><div class="fill-line"><span class="fill-lbl" style="min-width:36px;">City:</span><span class="fill-dots"></span></div></div>"""}
      </div>

      <div class="header-col transport-col">
        <div class="transport-box">
          <div class="transport-title">TRANSPORT</div>
          <div class="fill-line"><span class="fill-lbl">Transport:</span><span class="fill-dots"></span></div>
          <div class="fill-line"><span class="fill-lbl">LR / Bilti:</span><span class="fill-dots"></span></div>
          <div class="fill-line"><span class="fill-lbl">Parcels:</span><span class="fill-dots"></span></div>
        </div>
      </div>
    </div>

    <div class="items-section">
      <div class="items-header-row">
        <span class="col-item-header">ITEM</span>
        <span class="col-pcs-header">PCS</span>
      </div>
      $itemsHtml
      ${if (invoice.items.size > 4) """<div style="font-size:7pt;color:#475569;margin-top:1mm;">+ ${invoice.items.size - 4} more item(s)</div>""" else ""}
    </div>

    <div class="bottom-grid">
      <div class="remark-section">
        <div class="remark-header">Remark:</div>
        <div class="remark-line"></div>
        <div class="remark-line"></div>
      </div>
      <div class="payment-section">
        <div class="payment-header">Payment</div>
        <div class="payment-options">
          <span class="pay-chk"><span class="chk-box">${if (isPrepaid) "✓" else ""}</span>Paid</span>
          <span class="pay-chk"><span class="chk-box">${if (!isPrepaid) "✓" else ""}</span>Pending</span>
        </div>
      </div>
    </div>

    <div class="from-bar">
      <strong>FROM:</strong> ${esc(company.firmName)}${if (company.address.isNotBlank()) " — ${esc(company.address.replace("\n", ", "))}" else ""}${if (company.phone.isNotBlank()) " | Ph: <strong>${esc(company.phone)}</strong>" else ""}${if (company.gstin.isNotBlank()) " | GSTIN: ${esc(company.gstin.trim().uppercase())}" else ""}
    </div>
  </div>
</div>
</body></html>"""
    }
}
