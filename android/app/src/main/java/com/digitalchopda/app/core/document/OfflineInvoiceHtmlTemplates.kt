package com.digitalchopda.app.core.document

import com.digitalchopda.shared.domain.model.Company
import com.digitalchopda.shared.domain.model.Invoice
import com.digitalchopda.shared.domain.model.InvoiceStatus
import com.digitalchopda.shared.domain.model.LineItem
import com.digitalchopda.shared.domain.model.PaymentMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.round
import kotlin.math.roundToLong

/**
 * Self-contained Kotlin port of backend/src/pdf/invoiceHtml.js so offline APK
 * Invoice & Purchase PDFs match the Web Dashboard / Puppeteer layouts pixel-for-pixel.
 */
object OfflineInvoiceHtmlTemplates {

    private const val STANDARD_ACCENT = "#2952e3"
    private const val MODERN_ACCENT = "#2563eb"
    private const val DOC_FONT_FAMILY =
        """"Plus Jakarta Sans", "Inter", "Noto Sans", "DejaVu Sans", -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif"""

    private val GST_STATE_CODES: Map<String, String> = mapOf(
        "01" to "Jammu and Kashmir",
        "02" to "Himachal Pradesh",
        "03" to "Punjab",
        "04" to "Chandigarh",
        "05" to "Uttarakhand",
        "06" to "Haryana",
        "07" to "Delhi",
        "08" to "Rajasthan",
        "09" to "Uttar Pradesh",
        "10" to "Bihar",
        "11" to "Sikkim",
        "12" to "Arunachal Pradesh",
        "13" to "Nagaland",
        "14" to "Manipur",
        "15" to "Mizoram",
        "16" to "Tripura",
        "17" to "Meghalaya",
        "18" to "Assam",
        "19" to "West Bengal",
        "20" to "Jharkhand",
        "21" to "Odisha",
        "22" to "Chhattisgarh",
        "23" to "Madhya Pradesh",
        "24" to "Gujarat",
        "25" to "Daman and Diu",
        "26" to "Dadra and Nagar Haveli",
        "27" to "Maharashtra",
        "28" to "Andhra Pradesh (Old)",
        "29" to "Karnataka",
        "30" to "Goa",
        "31" to "Lakshadweep",
        "32" to "Kerala",
        "33" to "Tamil Nadu",
        "34" to "Puducherry",
        "35" to "Andaman and Nicobar Islands",
        "36" to "Telangana",
        "37" to "Andhra Pradesh",
        "38" to "Ladakh",
        "97" to "Other Territory"
    )

    private val STATE_ALIASES: Map<String, String> = mapOf(
        "gj" to "24", "gujarat" to "24", "guj" to "24",
        "mh" to "27", "maharashtra" to "27", "maha" to "27",
        "dl" to "07", "delhi" to "07", "nct" to "07", "new delhi" to "07",
        "rj" to "08", "rajasthan" to "08", "raj" to "08",
        "mp" to "23", "madhya pradesh" to "23",
        "up" to "09", "uttar pradesh" to "09",
        "ka" to "29", "karnataka" to "29",
        "tn" to "33", "tamil nadu" to "33", "tamilnadu" to "33",
        "ts" to "36", "tg" to "36", "telangana" to "36",
        "ap" to "37", "andhra pradesh" to "37", "andhra" to "37",
        "kl" to "32", "kerala" to "32",
        "wb" to "19", "west bengal" to "19", "bengal" to "19",
        "pb" to "03", "punjab" to "03",
        "hr" to "06", "haryana" to "06",
        "br" to "10", "bihar" to "10",
        "ch" to "04", "chandigarh" to "04",
        "ga" to "30", "goa" to "30",
        "jh" to "20", "jharkhand" to "20",
        "or" to "21", "od" to "21", "odisha" to "21", "orissa" to "21",
        "cg" to "22", "chhattisgarh" to "22",
        "uk" to "05", "uttarakhand" to "05",
        "hp" to "02", "himachal pradesh" to "02",
        "jk" to "01", "jammu and kashmir" to "01", "jammu & kashmir" to "01",
        "as" to "18", "assam" to "18"
    )

    private val ONES = arrayOf(
        "", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine",
        "Ten", "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen", "Seventeen", "Eighteen", "Nineteen"
    )
    private val TENS = arrayOf(
        "", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety"
    )

    private val GSTIN_PREFIX_REGEX = Regex("^\\d{2}[A-Z0-9]{8,}")
    private val CODE_PREFIX_REGEX = Regex("^(\\d{2})(?:\\s*[-:]|\\s|$)")
    private val TWO_DIGIT_REGEX = Regex("^\\d{2}$")

    fun buildInvoiceHtml(
        company: Company,
        invoice: Invoice,
        documentTitle: String = "TAX INVOICE",
        partyLabel: String = "BILL TO:",
        template: String = company.invoiceTemplate
    ): String {
        val t = template.trim().lowercase(Locale.US).ifBlank { "spreadsheet" }
        return when (t) {
            "spreadsheet", "zoho" -> buildZohoSpreadsheetInvoiceHtml(
                company = company,
                invoice = invoice,
                documentTitle = documentTitle,
                partyLabel = partyLabel
            )
            "payments" -> buildStandardInvoiceHtml(
                company = company,
                invoice = invoice,
                documentTitle = documentTitle,
                partyLabel = partyLabel,
                showPaymentDetails = true
            )
            "modern" -> buildModernAccentInvoiceHtml(
                company = company,
                invoice = invoice,
                documentTitle = documentTitle,
                partyLabel = partyLabel
            )
            else -> buildStandardInvoiceHtml(
                company = company,
                invoice = invoice,
                documentTitle = documentTitle,
                partyLabel = partyLabel,
                showPaymentDetails = false
            )
        }
    }

    // -------------------------------------------------------------------------
    // Shared Context & Formatting Helpers
    // -------------------------------------------------------------------------

    private data class ComputedLine(
        val item: LineItem,
        val qty: Double,
        val rate: Double,
        val gstRate: Double,
        val grossTaxable: Double,
        val lineDiscount: Double,
        val lineNet: Double,
        val effectiveTaxable: Double,
        val lineTax: Double,
        val cgstAmount: Double,
        val sgstAmount: Double,
        val igstAmount: Double,
        val lineDisplayTotal: Double
    )

    private data class RateBucket(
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
        var tax: Double = 0.0,
        var cgst: Double = 0.0,
        var sgst: Double = 0.0,
        var igst: Double = 0.0
    )

    private data class BillToDisplay(
        val customerName: String,
        val attention: String,
        val addrText: String,
        val loc: String,
        val phone: String,
        val gstin: String
    )

    private data class ShipToDisplay(
        val name: String,
        val attention: String,
        val phone: String,
        val gstin: String,
        val addrText: String,
        val loc: String
    )

    private data class InvoiceContext(
        val company: Company,
        val invoice: Invoice,
        val documentTitle: String,
        val partyLabel: String,
        val currency: String,
        val isSplit: Boolean,
        val lines: List<ComputedLine>,
        val totalQty: Double,
        val itemsSubtotal: Double,
        val itemDiscountsTotal: Double,
        val discountType: String,
        val discountBeforeTax: Boolean,
        val hasItemDiscountColumn: Boolean,
        val hasOrderDiscountRow: Boolean,
        val orderDiscountLabel: String,
        val orderDiscountAmount: Double,
        val taxableAmount: Double,
        val taxAmount: Double,
        val totalCgst: Double,
        val totalSgst: Double,
        val totalIgst: Double,
        val roundOff: Double,
        val finalGrandTotal: Double,
        val paidAmount: Double,
        val balanceDue: Double,
        val sortedRates: List<RateBucket>,
        val hsnRows: List<HsnBucket>,
        val formattedDate: String,
        val formattedDueDate: String,
        val formattedTime: String,
        val placeOfSupply: String,
        val zohoPlaceOfSupply: String,
        val effectiveTermsLabel: String,
        val invoiceNum: String,
        val upiPayUrl: String?,
        val cleanVpa: String,
        val upiDueAmount: Double,
        val billTo: BillToDisplay,
        val shipTo: ShipToDisplay,
        val sellerLoc: String
    )

    private fun r2(v: Double): Double {
        val scaled = v * 100.0
        val rounded = if (scaled >= 0.0) floor(scaled + 0.5 + 1e-9) else kotlin.math.ceil(scaled - 0.5 - 1e-9)
        return rounded / 100.0
    }

    private fun formatInr(amount: Double): String {
        val safe = if (amount.isFinite()) abs(amount) else 0.0
        val sign = if (amount < -0.004) "-" else ""
        val symbols = DecimalFormatSymbols(Locale.US).apply {
            decimalSeparator = '.'
            groupingSeparator = ','
        }
        val intPart = floor(safe + 1e-9).toLong()
        val fracPart = round((safe - intPart) * 100.0).toInt().coerceIn(0, 99)
        val intFormatted = formatIndianInteger(intPart, symbols.groupingSeparator)
        val fracStr = if (fracPart < 10) "0$fracPart" else "$fracPart"
        return "$sign$intFormatted.$fracStr"
    }

    private fun formatIndianInteger(n: Long, sep: Char): String {
        val s = abs(n).toString()
        if (s.length <= 3) return s
        val last3 = s.substring(s.length - 3)
        var rest = s.substring(0, s.length - 3)
        val groups = ArrayList<String>()
        while (rest.length > 2) {
            groups.add(0, rest.substring(rest.length - 2))
            rest = rest.substring(0, rest.length - 2)
        }
        if (rest.isNotEmpty()) groups.add(0, rest)
        return groups.joinToString(sep.toString()) + sep + last3
    }

    private fun formatQty(value: Double): String {
        val rounded = round(value * 100.0) / 100.0
        return if (abs(rounded - floor(rounded)) < 0.0001) {
            DecimalFormat("#0", DecimalFormatSymbols(Locale.US)).format(rounded)
        } else {
            DecimalFormat("#0.##", DecimalFormatSymbols(Locale.US)).format(rounded)
        }
    }

    private fun formatRateLabel(rate: Double): String {
        val clean = if (rate.isFinite()) rate else 0.0
        return if (abs(clean - round(clean)) < 0.001) {
            clean.roundToLong().toString()
        } else {
            String.format(Locale.US, "%.1f", clean)
        }
    }

    private fun formatPercentClean(value: Double): String {
        val clean = if (value.isFinite()) value else 0.0
        return if (abs(clean - round(clean)) < 0.001) {
            clean.roundToLong().toString()
        } else {
            String.format(Locale.US, "%.2f", clean).trimEnd('0').trimEnd('.')
        }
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

    private fun isSafeImageSrc(raw: String?): Boolean {
        val trimmed = raw?.trim() ?: return false
        return trimmed.startsWith("data:image", ignoreCase = true) ||
            trimmed.startsWith("http://", ignoreCase = true) ||
            trimmed.startsWith("https://", ignoreCase = true)
    }

    private fun normalizeTaxId(value: String?): String = value?.trim()?.uppercase(Locale.US) ?: ""

    private fun resolveStateCode(gstin: String?, stateOrPos: String?): String? {
        val candidates = listOfNotNull(gstin?.trim(), stateOrPos?.trim()).filter { it.isNotEmpty() }
        if (candidates.isEmpty()) return null

        for (c in candidates) {
            val upper = c.uppercase(Locale.US)
            if (GSTIN_PREFIX_REGEX.containsMatchIn(upper)) {
                val code = upper.take(2)
                if (GST_STATE_CODES.containsKey(code)) return code
            }
        }
        for (c in candidates) {
            val match = CODE_PREFIX_REGEX.find(c)
            val code = match?.groupValues?.getOrNull(1)
            if (code != null && GST_STATE_CODES.containsKey(code)) return code
        }
        for (c in candidates) {
            if (TWO_DIGIT_REGEX.matches(c) && GST_STATE_CODES.containsKey(c)) return c
        }
        for (c in candidates) {
            val alias = STATE_ALIASES[c.lowercase(Locale.US)]
            if (alias != null) return alias
        }
        for (c in candidates) {
            val lower = c.lowercase(Locale.US)
            for ((code, name) in GST_STATE_CODES) {
                val nLower = name.lowercase(Locale.US)
                if (nLower == lower || lower.contains(nLower) || nLower.contains(lower)) {
                    return code
                }
            }
        }
        return null
    }

    private fun formatPlaceOfSupply(stateOrGstin: String?, fallbackState: String? = null): String {
        val code = resolveStateCode(null, stateOrGstin) ?: resolveStateCode(null, fallbackState)
        if (code != null && GST_STATE_CODES.containsKey(code)) {
            return "$code - ${GST_STATE_CODES[code]}"
        }
        return stateOrGstin?.trim().orEmpty().ifBlank { fallbackState?.trim().orEmpty() }
    }

    private fun formatZohoPlaceOfSupply(stateOrGstin: String?, fallbackState: String?): String {
        val code = resolveStateCode(null, stateOrGstin) ?: resolveStateCode(null, fallbackState)
        if (code != null && GST_STATE_CODES.containsKey(code)) {
            return "${GST_STATE_CODES[code]} ($code)"
        }
        if (!stateOrGstin.isNullOrBlank()) return stateOrGstin.trim()
        if (!fallbackState.isNullOrBlank()) return fallbackState.trim()
        return "Gujarat (24)"
    }

    private fun hasAddressToken(haystack: String, token: String?, isPin: Boolean = false): Boolean {
        val clean = token?.trim().orEmpty()
        if (clean.isEmpty() || haystack.isEmpty()) return false
        val escaped = Regex.escape(clean)
        val regex = if (isPin) {
            Regex("(?:^|\\D)$escaped(?:$|\\D)", RegexOption.IGNORE_CASE)
        } else {
            Regex("(?:^|[^a-z0-9])$escaped(?:$|[^a-z0-9])", RegexOption.IGNORE_CASE)
        }
        return regex.containsMatchIn(haystack)
    }

    private fun formatLocalityLine(city: String?, state: String?, pincode: String?, existingText: String?): String {
        val existing = existingText.orEmpty()
        val cleanCity = if (hasAddressToken(existing, city)) "" else city?.trim().orEmpty()
        val cleanState = if (hasAddressToken(existing, state)) "" else state?.trim().orEmpty()
        val cleanPin = if (hasAddressToken(existing, pincode, isPin = true)) "" else pincode?.trim().orEmpty()
        val main = listOf(cleanCity, cleanState).filter { it.isNotEmpty() }.joinToString(", ")
        return when {
            main.isNotEmpty() && cleanPin.isNotEmpty() -> "$main - $cleanPin"
            main.isNotEmpty() -> main
            cleanPin.isNotEmpty() -> "PIN: $cleanPin"
            else -> ""
        }
    }

    private fun twoDigits(n: Int): String =
        if (n < 20) ONES[n] else "${TENS[n / 10]}${if (n % 10 != 0) " ${ONES[n % 10]}" else ""}"

    private fun threeDigits(n: Int): String {
        val hundreds = n / 100
        val rest = n % 100
        return listOf(
            if (hundreds > 0) "${ONES[hundreds]} Hundred" else "",
            if (rest > 0) twoDigits(rest) else ""
        ).filter { it.isNotEmpty() }.joinToString(" ")
    }

    private fun integerToWords(n: Long): String {
        if (n == 0L) return "Zero"
        val crore = n / 10_000_000L
        val lakh = (n % 10_000_000L) / 100_000L
        val thousand = (n % 100_000L) / 1_000L
        val hundred = (n % 1_000L).toInt()
        return listOf(
            if (crore > 0) "${integerToWords(crore)} Crore" else "",
            if (lakh > 0) "${twoDigits(lakh.toInt())} Lakh" else "",
            if (thousand > 0) "${twoDigits(thousand.toInt())} Thousand" else "",
            if (hundred > 0) threeDigits(hundred) else ""
        ).filter { it.isNotEmpty() }.joinToString(" ")
    }

    private fun amountToWordsInr(amount: Double): String {
        val safe = if (amount.isFinite()) abs(amount) else 0.0
        val rupees = floor(safe + 1e-9).toLong()
        val paise = round((safe - rupees) * 100.0).toInt().coerceIn(0, 99)
        val rupeeWords = "${integerToWords(rupees)} Rupees"
        return if (paise == 0) rupeeWords else "$rupeeWords and ${twoDigits(paise)} Paise"
    }

    private fun formatDateGb(isoOrNull: String?, fallbackMillis: Long): String {
        val raw = isoOrNull?.trim()?.take(10)
        if (raw != null && raw.length == 10 && raw[4] == '-' && raw[7] == '-') {
            val parts = raw.split("-")
            if (parts.size == 3) return "${parts[2]}/${parts[1]}/${parts[0]}"
        }
        return SimpleDateFormat("dd/MM/yyyy", Locale.US).format(Date(fallbackMillis))
    }

    private fun addDaysFormattedGb(baseIso: String?, fallbackMillis: Long, days: Int): String {
        val cal = Calendar.getInstance()
        val raw = baseIso?.trim()?.take(10)
        if (raw != null && raw.length == 10 && raw[4] == '-' && raw[7] == '-') {
            val parts = raw.split("-")
            if (parts.size == 3) {
                val y = parts[0].toIntOrNull()
                val m = parts[1].toIntOrNull()
                val d = parts[2].toIntOrNull()
                if (y != null && m != null && d != null) {
                    cal.set(y, m - 1, d, 0, 0, 0)
                } else {
                    cal.timeInMillis = fallbackMillis
                }
            } else {
                cal.timeInMillis = fallbackMillis
            }
        } else {
            cal.timeInMillis = fallbackMillis
        }
        cal.add(Calendar.DAY_OF_MONTH, days)
        return SimpleDateFormat("dd/MM/yyyy", Locale.US).format(cal.time)
    }

    private fun formatMode(mode: PaymentMode): String = when (mode) {
        PaymentMode.UPI -> "UPI"
        PaymentMode.CASH -> "Cash"
        PaymentMode.BANK -> "Bank Transfer"
    }

    private fun buildQrSvg(content: String, sizePx: Int): String {
        if (content.isBlank()) return ""
        val matrix = runCatching {
            com.digitalchopda.app.core.payment.UpiPaymentUtils.generateQrBitMatrix(content, 0)
        }.getOrNull() ?: return ""
        val count = matrix.width
        val height = matrix.height
        if (count <= 0 || height <= 0) return ""
        val sb = StringBuilder(count * height * 4)
        sb.append("""<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 $count $height" width="$sizePx" height="$sizePx" shape-rendering="crispEdges">""")
        sb.append("""<rect width="$count" height="$height" fill="#ffffff"/>""")
        sb.append("""<path fill="#000000" d="""")
        for (r in 0 until height) {
            for (c in 0 until count) {
                if (matrix.get(c, r)) {
                    sb.append("M").append(c).append(",").append(r).append("h1v1h-1z ")
                }
            }
        }
        sb.append(""""/>""")
        sb.append("</svg>")
        return sb.toString()
    }

    private fun formatLineDiscountBadge(
        item: LineItem,
        lineDiscount: Double,
        currency: String,
        subClass: String = "",
        subStyle: String = "font-size: 9px; color: #64748b;"
    ): String {
        val mode = item.discountMode.trim().lowercase(Locale.US)
        val pct = item.discountPercent
        if (lineDiscount <= 0.0 && pct <= 0.0) return "—"
        if (mode != "amount" && pct > 0.0) {
            val clean = formatPercentClean(pct)
            return if (lineDiscount > 0.0) {
                val subEl = if (subClass.isNotEmpty()) {
                    """<div class="$subClass">($clean%)</div>"""
                } else {
                    """<div style="$subStyle">($clean%)</div>"""
                }
                "<div>$currency${formatInr(lineDiscount)}</div>$subEl"
            } else {
                "$clean%"
            }
        }
        return if (lineDiscount > 0.0) "$currency${formatInr(lineDiscount)}" else "—"
    }

    private fun buildSignatureBlockHtml(
        company: Company,
        imgClass: String,
        imgStyle: String,
        placeholderHtml: String
    ): String {
        val src = company.signatureImage.trim()
        if (!isSafeImageSrc(src)) return placeholderHtml
        val classAttr = if (imgClass.isNotEmpty()) """ class="$imgClass"""" else ""
        val styleAttr = if (imgStyle.isNotEmpty()) """ style="$imgStyle"""" else ""
        return """<img$classAttr$styleAttr src="${esc(src)}" alt="Signature" />"""
    }

    private fun buildLogoHtml(company: Company, className: String = "", style: String = ""): String {
        val src = company.logoImage.trim()
        if (!isSafeImageSrc(src)) return ""
        val classAttr = if (className.isNotEmpty()) """ class="$className"""" else ""
        val styleAttr = if (style.isNotEmpty()) """ style="$style"""" else ""
        return """<img$classAttr$styleAttr src="${esc(src)}" alt="Logo" />"""
    }

    private fun buildPreviousBalanceRowsHtml(
        showPreviousBalance: Boolean,
        previousBalance: Double?,
        currentDue: Double,
        currency: String,
        variant: String
    ): String {
        if (!showPreviousBalance || previousBalance == null || !previousBalance.isFinite() || abs(previousBalance) < 0.01) {
            return ""
        }
        val totalPayable = currentDue + previousBalance
        val prevLabel = if (previousBalance >= 0) "Previous Balance (Due)" else "Previous Advance (Cr)"
        val prevFormatted = "${if (previousBalance >= 0) "" else "-"}$currency ${formatInr(abs(previousBalance))}"
        val totalLabel = if (totalPayable >= 0) "Total Closing Balance" else "Net Advance Balance"
        val totalFormatted = "${if (totalPayable >= 0) "" else "-"}$currency ${formatInr(abs(totalPayable))}"
        return when (variant) {
            "zoho" -> """
                <tr>
                  <td style="padding: 5px 12px; color: #475569; border-bottom: 1px solid #e5e7eb;">$prevLabel</td>
                  <td style="padding: 5px 12px; text-align: right; color: ${if (previousBalance >= 0) "#b91c1c" else "#15803d"}; font-weight: 600; border-bottom: 1px solid #e5e7eb;">$prevFormatted</td>
                </tr>
                <tr style="background: #f8fafc; font-weight: 700;">
                  <td style="padding: 6px 12px; font-size: 11px; border-bottom: 1px solid #555555;">$totalLabel</td>
                  <td style="padding: 6px 12px; font-size: 11px; text-align: right; color: ${if (totalPayable > 0.01) "#b91c1c" else "#15803d"}; border-bottom: 1px solid #555555;">$totalFormatted</td>
                </tr>
            """.trimIndent()
            "modern" -> """
                <tr>
                  <td style="color: #64748b; padding-top: 4px;">$prevLabel</td>
                  <td style="text-align: right; padding-top: 4px; color: ${if (previousBalance >= 0) "#dc2626" else "#15803d"}; font-weight: 600;">$prevFormatted</td>
                </tr>
                <tr style="font-weight: 700;">
                  <td style="color: #0f172a; padding-top: 3px;">$totalLabel</td>
                  <td style="text-align: right; padding-top: 3px; color: ${if (totalPayable > 0.01) "#dc2626" else "#15803d"};">$totalFormatted</td>
                </tr>
            """.trimIndent()
            else -> """
                <tr>
                  <td style="color: #475569;">$prevLabel</td>
                  <td class="right" style="color: ${if (previousBalance >= 0) "#dc2626" else "#16a34a"}; font-weight: 600;">$prevFormatted</td>
                </tr>
                <tr style="font-weight: 700;">
                  <td>$totalLabel</td>
                  <td class="right" style="color: ${if (totalPayable > 0.01) "#dc2626" else "#16a34a"};">$totalFormatted</td>
                </tr>
            """.trimIndent()
        }
    }

    private fun prepareContext(
        company: Company,
        invoice: Invoice,
        documentTitle: String,
        partyLabel: String
    ): InvoiceContext {
        val currency = company.currencySymbol.trim().ifBlank { "₹" }
        val sellerStateName = GST_STATE_CODES[company.stateCode] ?: company.stateCode
        val isSplit = if (invoice.igst > 0.005) {
            false
        } else if (invoice.cgst > 0.005 || invoice.sgst > 0.005) {
            true
        } else {
            val sellerCode = resolveStateCode(company.gstin, company.stateCode)
            val buyerCode = resolveStateCode(invoice.customerGstin, invoice.customerState.ifBlank { invoice.billingState })
            if (sellerCode != null && buyerCode != null) sellerCode == buyerCode else true
        }

        val itemDiscountsTotal = r2(invoice.items.sumOf { it.discountValue })
        val discountType = when {
            invoice.discountType.equals("entity_level", ignoreCase = true) && invoice.discountAmount > 0.0 -> "entity_level"
            invoice.discountType.equals("item_level", ignoreCase = true) || itemDiscountsTotal > 0.0 -> "item_level"
            else -> "none"
        }
        val discountBeforeTax = invoice.isDiscountBeforeTax
        val rawItemsSubtotal = r2(invoice.items.sumOf { it.subtotal })
        val orderDiscountAmount = if (discountType == "entity_level") r2(invoice.discountAmount.coerceAtLeast(0.0)) else 0.0
        val hasItemDiscountColumn = company.showDiscountOnInvoice && discountType == "item_level" && itemDiscountsTotal > 0.0
        val hasOrderDiscountRow = company.showDiscountOnInvoice && discountType == "entity_level" && orderDiscountAmount > 0.0

        val orderDiscountLabel = if (hasOrderDiscountRow &&
            invoice.discountMode.equals("percent", ignoreCase = true) &&
            invoice.discountValue > 0.0
        ) {
            "Discount (${formatPercentClean(invoice.discountValue)}%)"
        } else {
            "Discount"
        }

        val discountRatio = if (hasOrderDiscountRow && discountBeforeTax && rawItemsSubtotal > 0.0) {
            (orderDiscountAmount / rawItemsSubtotal).coerceIn(0.0, 1.0)
        } else {
            0.0
        }

        val computedLines = invoice.items.map { item ->
            val rate = item.baseUnitPrice
            val qty = item.quantity
            val gstRate = item.gstRatePercent
            val grossTaxable = r2(rate * qty)
            val lineDiscount = item.discountValue
            val lineNet = item.subtotal
            val effectiveTaxable = r2((lineNet * (1.0 - discountRatio)).coerceAtLeast(0.0))
            val lineTax = r2(effectiveTaxable * (gstRate / 100.0))
            val cgst = if (isSplit) r2(lineTax / 2.0) else 0.0
            val sgst = if (isSplit) r2(lineTax - cgst) else 0.0
            val igst = if (!isSplit) lineTax else 0.0
            val displayTotal = if (discountType == "entity_level") lineNet else r2(lineNet + lineTax)
            ComputedLine(
                item = item,
                qty = qty,
                rate = rate,
                gstRate = gstRate,
                grossTaxable = grossTaxable,
                lineDiscount = lineDiscount,
                lineNet = lineNet,
                effectiveTaxable = effectiveTaxable,
                lineTax = lineTax,
                cgstAmount = cgst,
                sgstAmount = sgst,
                igstAmount = igst,
                lineDisplayTotal = displayTotal
            )
        }

        val rateMap = LinkedHashMap<Double, RateBucket>()
        val hsnMap = LinkedHashMap<String, HsnBucket>()
        for (line in computedLines) {
            val rateBucket = rateMap.getOrPut(line.gstRate) { RateBucket(line.gstRate) }
            rateBucket.taxable += line.effectiveTaxable
            rateBucket.tax += line.lineTax
            rateBucket.cgst += line.cgstAmount
            rateBucket.sgst += line.sgstAmount
            rateBucket.igst += line.igstAmount

            val hsn = line.item.sku.trim().ifBlank { "—" }
            val hKey = "${hsn}_${line.gstRate}"
            val hsnBucket = hsnMap.getOrPut(hKey) { HsnBucket(hsn, line.gstRate) }
            hsnBucket.taxable += line.effectiveTaxable
            hsnBucket.tax += line.lineTax
            hsnBucket.cgst += line.cgstAmount
            hsnBucket.sgst += line.sgstAmount
            hsnBucket.igst += line.igstAmount
        }

        val itemsSubtotal = if (rawItemsSubtotal > 0.0) rawItemsSubtotal else r2(invoice.subtotal)
        val totalCgst = if (invoice.cgst > 0.0 || !isSplit) r2(invoice.cgst) else r2(computedLines.sumOf { it.cgstAmount })
        val totalSgst = if (invoice.sgst > 0.0 || !isSplit) r2(invoice.sgst) else r2(computedLines.sumOf { it.sgstAmount })
        val totalIgst = if (invoice.igst > 0.0 || isSplit) r2(invoice.igst) else r2(computedLines.sumOf { it.igstAmount })
        val taxAmount = if (isSplit) r2(totalCgst + totalSgst) else r2(totalIgst)
        val taxableAmount = if (discountBeforeTax && hasOrderDiscountRow) {
            r2((itemsSubtotal - orderDiscountAmount).coerceAtLeast(0.0))
        } else {
            itemsSubtotal
        }
        val finalGrandTotal = if (invoice.grandTotal > 0.0) invoice.grandTotal else r2(taxableAmount + taxAmount + invoice.roundOff)
        val paidAmount = when {
            invoice.paidAmount > 0.0 -> invoice.paidAmount
            invoice.status == InvoiceStatus.PAID -> finalGrandTotal
            else -> 0.0
        }
        val balanceDue = if (invoice.status == InvoiceStatus.PAID && paidAmount >= finalGrandTotal - 0.01) {
            0.0
        } else {
            invoice.balanceDue.coerceAtLeast(0.0)
        }

        val formattedDate = formatDateGb(invoice.invoiceDate, invoice.createdAt)
        val formattedDueDate = when {
            !invoice.dueDate.isNullOrBlank() -> formatDateGb(invoice.dueDate, invoice.createdAt)
            company.defaultDueDays > 0 && invoice.status != InvoiceStatus.PAID ->
                addDaysFormattedGb(invoice.invoiceDate, invoice.createdAt, company.defaultDueDays)
            else -> formattedDate
        }
        val formattedTime = SimpleDateFormat("hh:mm a", Locale.US).format(Date(invoice.createdAt)).uppercase(Locale.US)
        val buyerStateRaw = invoice.customerState.ifBlank { invoice.billingState.orEmpty() }.ifBlank { sellerStateName }
        val placeOfSupply = formatPlaceOfSupply(buyerStateRaw, sellerStateName)
        val zohoPlaceOfSupply = formatZohoPlaceOfSupply(buyerStateRaw, sellerStateName)
        val effectiveTermsLabel = if (company.defaultDueDays > 0 && invoice.status != InvoiceStatus.PAID) {
            "Net ${company.defaultDueDays} Days"
        } else {
            "Due on Receipt"
        }
        val invoiceNum = invoice.invoiceNumber.ifBlank { "INV-${invoice.id}" }

        val cleanVpa = company.upiVpa.trim()
        val upiDueAmount = if (balanceDue > 0.01) balanceDue else finalGrandTotal
        val upiPayUrl = if (cleanVpa.isNotEmpty() && company.showUpiQrOnInvoice && upiDueAmount > 0.0) {
            com.digitalchopda.shared.core.payment.UpiPaymentUtils.buildUpiUri(
                vpa = cleanVpa,
                firmName = company.firmName.ifBlank { "Merchant" },
                amount = upiDueAmount,
                note = "Invoice $invoiceNum"
            )
        } else {
            null
        }

        val customerName = invoice.customerName.trim().ifBlank { "Walk-in Customer" }
        val rawBillingName = invoice.billingName?.trim().orEmpty()
        val billAttention = if (rawBillingName.isNotEmpty() && !rawBillingName.equals(customerName, ignoreCase = true)) {
            rawBillingName
        } else ""
        val billAddrText = invoice.billingAddress?.trim().orEmpty().ifBlank { invoice.billingCity?.trim().orEmpty() }
        val billLoc = formatLocalityLine(invoice.billingCity, invoice.billingState ?: invoice.customerState, invoice.billingPincode, billAddrText)
        val billPhone = invoice.billingPhone?.trim().orEmpty().ifBlank { invoice.customerPhone.trim() }
        val billGstin = normalizeTaxId(invoice.customerGstin)

        val rawShipName = invoice.shippingName?.trim().orEmpty()
        val shipLegalName = invoice.shippingLegalName?.trim().orEmpty()
        val shipAddr = invoice.shippingAddress?.trim().orEmpty()
        val isCustomShipAttention = rawShipName.isNotEmpty() && !rawShipName.equals(customerName, ignoreCase = true)
        val shipName: String
        val shipAttention: String
        if (company.showAttentionOnInvoice) {
            shipName = shipLegalName.ifBlank { customerName }.ifBlank { rawShipName }
            shipAttention = if (isCustomShipAttention && !rawShipName.equals(shipName, ignoreCase = true)) rawShipName else ""
        } else {
            shipName = shipLegalName.ifBlank { if (!isCustomShipAttention) rawShipName else "" }
            shipAttention = ""
        }
        val shipAddrText = shipAddr.ifBlank { billAddrText }.ifBlank { "Same as Billing Address" }
        val useBillFallback = shipAddr.isEmpty() || shipAddr == billAddrText
        val shipLoc = if (useBillFallback) {
            formatLocalityLine(
                invoice.shippingCity ?: invoice.billingCity,
                invoice.shippingState ?: invoice.billingState ?: invoice.customerState,
                invoice.shippingPincode ?: invoice.billingPincode,
                shipAddrText
            )
        } else {
            formatLocalityLine(invoice.shippingCity, invoice.shippingState, invoice.shippingPincode, shipAddrText)
        }
        val shipTo = ShipToDisplay(
            name = shipName,
            attention = shipAttention,
            phone = invoice.shippingPhone?.trim().orEmpty(),
            gstin = normalizeTaxId(invoice.shippingGstin),
            addrText = shipAddrText,
            loc = shipLoc
        )

        val sellerLoc = formatLocalityLine(null, sellerStateName, null, company.address)

        return InvoiceContext(
            company = company,
            invoice = invoice,
            documentTitle = documentTitle,
            partyLabel = partyLabel,
            currency = currency,
            isSplit = isSplit,
            lines = computedLines,
            totalQty = computedLines.sumOf { it.qty },
            itemsSubtotal = itemsSubtotal,
            itemDiscountsTotal = itemDiscountsTotal,
            discountType = discountType,
            discountBeforeTax = discountBeforeTax,
            hasItemDiscountColumn = hasItemDiscountColumn,
            hasOrderDiscountRow = hasOrderDiscountRow,
            orderDiscountLabel = orderDiscountLabel,
            orderDiscountAmount = orderDiscountAmount,
            taxableAmount = taxableAmount,
            taxAmount = taxAmount,
            totalCgst = totalCgst,
            totalSgst = totalSgst,
            totalIgst = totalIgst,
            roundOff = invoice.roundOff,
            finalGrandTotal = finalGrandTotal,
            paidAmount = paidAmount,
            balanceDue = balanceDue,
            sortedRates = rateMap.values.sortedByDescending { it.gstRate },
            hsnRows = hsnMap.values.toList(),
            formattedDate = formattedDate,
            formattedDueDate = formattedDueDate,
            formattedTime = formattedTime,
            placeOfSupply = placeOfSupply,
            zohoPlaceOfSupply = zohoPlaceOfSupply,
            effectiveTermsLabel = effectiveTermsLabel,
            invoiceNum = invoiceNum,
            upiPayUrl = upiPayUrl,
            cleanVpa = cleanVpa,
            upiDueAmount = upiDueAmount,
            billTo = BillToDisplay(
                customerName = customerName,
                attention = billAttention,
                addrText = billAddrText,
                loc = billLoc,
                phone = billPhone,
                gstin = billGstin
            ),
            shipTo = shipTo,
            sellerLoc = sellerLoc
        )
    }

    // -------------------------------------------------------------------------
    // 1. Zoho / Spreadsheet Template (matches buildZohoSpreadsheetInvoiceHtml)
    // -------------------------------------------------------------------------

    private fun buildZohoSpreadsheetInvoiceHtml(
        company: Company,
        invoice: Invoice,
        documentTitle: String,
        partyLabel: String
    ): String {
        val ctx = prepareContext(company, invoice, documentTitle, partyLabel)
        val c = ctx.currency
        val showHsn = company.showHsnOnInvoice
        val showMobile = company.showMobileOnInvoice
        val showAttention = company.showAttentionOnInvoice

        val taxRowsHtml = buildString {
            if (ctx.sortedRates.isEmpty() || ctx.sortedRates.all { it.tax <= 0.001 }) {
                if (ctx.isSplit) {
                    append("""<tr><td style="padding: 4px 10px; color: #333; border-bottom: 1px solid #e5e7eb;">CGST0 (0%)</td><td style="padding: 4px 10px; text-align: right; border-bottom: 1px solid #e5e7eb;">0.00</td></tr>""")
                    append("""<tr><td style="padding: 4px 10px; color: #333; border-bottom: 1px solid #e5e7eb;">SGST0 (0%)</td><td style="padding: 4px 10px; text-align: right; border-bottom: 1px solid #e5e7eb;">0.00</td></tr>""")
                } else {
                    append("""<tr><td style="padding: 4px 10px; color: #333; border-bottom: 1px solid #e5e7eb;">IGST0 (0%)</td><td style="padding: 4px 10px; text-align: right; border-bottom: 1px solid #e5e7eb;">0.00</td></tr>""")
                }
            } else {
                for (r in ctx.sortedRates.filter { it.tax > 0.001 }) {
                    if (ctx.isSplit) {
                        val halfLabel = formatRateLabel(r.gstRate / 2.0)
                        append("""<tr><td style="padding: 4px 10px; color: #333; border-bottom: 1px solid #e5e7eb;">CGST$halfLabel ($halfLabel%)</td><td style="padding: 4px 10px; text-align: right; border-bottom: 1px solid #e5e7eb;">${formatInr(r.cgst)}</td></tr>""")
                        append("""<tr><td style="padding: 4px 10px; color: #333; border-bottom: 1px solid #e5e7eb;">SGST$halfLabel ($halfLabel%)</td><td style="padding: 4px 10px; text-align: right; border-bottom: 1px solid #e5e7eb;">${formatInr(r.sgst)}</td></tr>""")
                    } else {
                        val fullLabel = formatRateLabel(r.gstRate)
                        append("""<tr><td style="padding: 4px 10px; color: #333; border-bottom: 1px solid #e5e7eb;">IGST$fullLabel ($fullLabel%)</td><td style="padding: 4px 10px; text-align: right; border-bottom: 1px solid #e5e7eb;">${formatInr(r.igst)}</td></tr>""")
                    }
                }
            }
        }

        val zohoDiscountRow = if (ctx.hasOrderDiscountRow) {
            """<tr><td style="padding: 5px 12px; color: #333; border-bottom: 1px solid #e5e7eb;">${esc(ctx.orderDiscountLabel)}</td><td style="padding: 5px 12px; text-align: right; color: #b91c1c; border-bottom: 1px solid #e5e7eb;">(-) ${formatInr(ctx.orderDiscountAmount)}</td></tr>"""
        } else ""

        val emptyColSpan = (if (ctx.isSplit) 10 else 8) - (if (showHsn) 0 else 1) + (if (ctx.hasItemDiscountColumn) 1 else 0)
        val itemRowsHtml = if (ctx.lines.isEmpty()) {
            """<tr><td colspan="$emptyColSpan" style="border: 1px solid #555555; text-align: center; padding: 14px; color: #555555;">No items recorded</td></tr>"""
        } else {
            ctx.lines.mapIndexed { index, line ->
                val discCell = if (ctx.hasItemDiscountColumn) {
                    """<td style="border-right: 1px solid #555555; border-bottom: 1px solid #555555; padding: 7px 6px; text-align: right; vertical-align: top; color: #b91c1c;">${formatLineDiscountBadge(line.item, line.lineDiscount, "", subStyle = "font-size: 8.5px; color: #555555;")}</td>"""
                } else ""
                val hsnCell = if (showHsn) {
                    """<td style="border-right: 1px solid #555555; border-bottom: 1px solid #555555; padding: 7px 4px; text-align: center; vertical-align: top; font-family: monospace;">${esc(line.item.sku.ifBlank { "—" })}</td>"""
                } else ""
                if (ctx.isSplit) {
                    val halfRate = formatRateLabel(line.gstRate / 2.0)
                    """
                    <tr>
                      <td style="border-left: 1px solid #555555; border-right: 1px solid #555555; border-bottom: 1px solid #555555; padding: 7px 4px; text-align: center; vertical-align: top;">${index + 1}</td>
                      <td style="border-right: 1px solid #555555; border-bottom: 1px solid #555555; padding: 7px 8px; vertical-align: top;">
                        <div style="font-weight: 700; color: #000000;">${esc(line.item.title)}</div>
                        ${if (ctx.company.showDescOnInvoice && line.item.description.isNotBlank()) """<div style="font-size: 9px; color: #555555; margin-top: 2px;">${esc(line.item.description)}</div>""" else ""}
                      </td>
                      $hsnCell
                      <td style="border-right: 1px solid #555555; border-bottom: 1px solid #555555; padding: 7px 6px; text-align: right; vertical-align: top;">
                        <div>${formatInr(line.qty)}</div>
                        <div style="font-size: 9px; color: #555555; text-transform: lowercase;">${esc(line.item.unit.ifBlank { "pcs" })}</div>
                      </td>
                      <td style="border-right: 1px solid #555555; border-bottom: 1px solid #555555; padding: 7px 6px; text-align: right; vertical-align: top;">${formatInr(line.rate)}</td>
                      $discCell
                      <td style="border-right: 1px solid #555555; border-bottom: 1px solid #555555; padding: 7px 4px; text-align: right; vertical-align: top;">$halfRate%</td>
                      <td style="border-right: 1px solid #555555; border-bottom: 1px solid #555555; padding: 7px 4px; text-align: right; vertical-align: top;">${formatInr(line.cgstAmount)}</td>
                      <td style="border-right: 1px solid #555555; border-bottom: 1px solid #555555; padding: 7px 4px; text-align: right; vertical-align: top;">$halfRate%</td>
                      <td style="border-right: 1px solid #555555; border-bottom: 1px solid #555555; padding: 7px 4px; text-align: right; vertical-align: top;">${formatInr(line.sgstAmount)}</td>
                      <td style="border-right: 1px solid #555555; border-bottom: 1px solid #555555; padding: 7px 8px; text-align: right; vertical-align: top;">${formatInr(line.lineNet)}</td>
                    </tr>
                    """.trimIndent()
                } else {
                    val fullRate = formatRateLabel(line.gstRate)
                    """
                    <tr>
                      <td style="border-left: 1px solid #555555; border-right: 1px solid #555555; border-bottom: 1px solid #555555; padding: 7px 4px; text-align: center; vertical-align: top;">${index + 1}</td>
                      <td style="border-right: 1px solid #555555; border-bottom: 1px solid #555555; padding: 7px 8px; vertical-align: top;">
                        <div style="font-weight: 700; color: #000000;">${esc(line.item.title)}</div>
                        ${if (ctx.company.showDescOnInvoice && line.item.description.isNotBlank()) """<div style="font-size: 9px; color: #555555; margin-top: 2px;">${esc(line.item.description)}</div>""" else ""}
                      </td>
                      $hsnCell
                      <td style="border-right: 1px solid #555555; border-bottom: 1px solid #555555; padding: 7px 6px; text-align: right; vertical-align: top;">
                        <div>${formatInr(line.qty)}</div>
                        <div style="font-size: 9px; color: #555555; text-transform: lowercase;">${esc(line.item.unit.ifBlank { "pcs" })}</div>
                      </td>
                      <td style="border-right: 1px solid #555555; border-bottom: 1px solid #555555; padding: 7px 6px; text-align: right; vertical-align: top;">${formatInr(line.rate)}</td>
                      $discCell
                      <td style="border-right: 1px solid #555555; border-bottom: 1px solid #555555; padding: 7px 6px; text-align: right; vertical-align: top;">$fullRate%</td>
                      <td style="border-right: 1px solid #555555; border-bottom: 1px solid #555555; padding: 7px 6px; text-align: right; vertical-align: top;">${formatInr(line.igstAmount)}</td>
                      <td style="border-right: 1px solid #555555; border-bottom: 1px solid #555555; padding: 7px 8px; text-align: right; vertical-align: top;">${formatInr(line.lineNet)}</td>
                    </tr>
                    """.trimIndent()
                }
            }.joinToString("\n")
        }

        val hsnSummaryHtml = if (showHsn && ctx.hsnRows.isNotEmpty()) {
            val hsnBody = ctx.hsnRows.joinToString("\n") { r ->
                val halfRate = formatRateLabel(r.gstRate / 2.0)
                val fullRate = formatRateLabel(r.gstRate)
                val taxCols = if (ctx.isSplit) {
                    """<td style="padding:3px 5px;text-align:right;border:1px solid #cbd5e1;">$halfRate% ($c${formatInr(r.cgst)})</td><td style="padding:3px 5px;text-align:right;border:1px solid #cbd5e1;">$halfRate% ($c${formatInr(r.sgst)})</td>"""
                } else {
                    """<td style="padding:3px 5px;text-align:right;border:1px solid #cbd5e1;">$fullRate% ($c${formatInr(r.igst)})</td>"""
                }
                """<tr><td style="padding:3px 5px;border:1px solid #cbd5e1;font-family:monospace;">${esc(r.hsn)}</td><td style="padding:3px 5px;text-align:right;border:1px solid #cbd5e1;">$c${formatInr(r.taxable)}</td>$taxCols<td style="padding:3px 5px;text-align:right;border:1px solid #cbd5e1;font-weight:700;">$c${formatInr(r.tax)}</td></tr>"""
            }
            val totalTaxCols = if (ctx.isSplit) {
                """<td style="padding:3px 5px;text-align:right;border:1px solid #94a3b8;">$c${formatInr(ctx.totalCgst)}</td><td style="padding:3px 5px;text-align:right;border:1px solid #94a3b8;">$c${formatInr(ctx.totalSgst)}</td>"""
            } else {
                """<td style="padding:3px 5px;text-align:right;border:1px solid #94a3b8;">$c${formatInr(ctx.totalIgst)}</td>"""
            }
            val headerTaxCols = if (ctx.isSplit) {
                """<th style="padding:3px 5px;text-align:right;border:1px solid #94a3b8;">CGST</th><th style="padding:3px 5px;text-align:right;border:1px solid #94a3b8;">SGST</th>"""
            } else {
                """<th style="padding:3px 5px;text-align:right;border:1px solid #94a3b8;">IGST</th>"""
            }
            """
            <div style="margin-top: 10px;">
              <div style="font-size: 9px; font-weight: 700; color: #334155; text-transform: uppercase; margin-bottom: 3px;">HSN / GST Tax Summary</div>
              <table style="width: 100%; border-collapse: collapse; font-size: 8.5px;">
                <thead>
                  <tr style="background: #f3f4f6;">
                    <th style="padding:3px 5px;text-align:left;border:1px solid #94a3b8;">HSN/SAC</th>
                    <th style="padding:3px 5px;text-align:right;border:1px solid #94a3b8;">Taxable Val</th>
                    $headerTaxCols
                    <th style="padding:3px 5px;text-align:right;border:1px solid #94a3b8;">Total Tax</th>
                  </tr>
                </thead>
                <tbody>
                  $hsnBody
                  <tr style="background: #f8fafc; font-weight: 700;">
                    <td style="padding:3px 5px;border:1px solid #94a3b8;">Total</td>
                    <td style="padding:3px 5px;text-align:right;border:1px solid #94a3b8;">$c${formatInr(ctx.taxableAmount)}</td>
                    $totalTaxCols
                    <td style="padding:3px 5px;text-align:right;border:1px solid #94a3b8;">$c${formatInr(ctx.taxAmount)}</td>
                  </tr>
                </tbody>
              </table>
            </div>
            """.trimIndent()
        } else ""

        val bankHtml = if (company.bankName.isNotBlank()) {
            """
            <div style="margin-top: 10px; font-size: 9.5px; color: #444444; margin-bottom: 2px;">Bank Details</div>
            <table style="font-size: 9.5px; color: #222222; border-collapse: collapse;">
              <tr><td style="padding: 1px 6px 1px 0; color: #666666;">Bank Name:</td><td><strong>${esc(company.bankName)}</strong></td></tr>
              <tr><td style="padding: 1px 6px 1px 0; color: #666666;">A/C No:</td><td><strong>${esc(company.bankAccountNo.ifBlank { "—" })}</strong></td></tr>
              <tr><td style="padding: 1px 6px 1px 0; color: #666666;">IFSC Code:</td><td><strong>${esc(company.bankIfsc.ifBlank { "—" })}</strong></td></tr>
              ${if (company.bankBranch.isNotBlank()) """<tr><td style="padding: 1px 6px 1px 0; color: #666666;">Branch:</td><td>${esc(company.bankBranch)}</td></tr>""" else ""}
            </table>
            """.trimIndent()
        } else ""

        val upiHtml = if (ctx.upiPayUrl != null) {
            val qrSvg = buildQrSvg(ctx.upiPayUrl, 60)
            """
            <div style="margin-top: 10px; display: inline-flex; align-items: center; gap: 8px; border: 1px dashed #059669; padding: 6px 8px; border-radius: 6px; background: #f0fdf4;">
              $qrSvg
              <div style="font-size: 9px; line-height: 1.35;">
                <div style="font-weight: 700; color: #065f46; text-transform: uppercase;">Scan &amp; Pay via UPI</div>
                <div style="color: #374151;">UPI ID: <strong>${esc(ctx.cleanVpa)}</strong></div>
                <div style="color: #4b5563;">GPay • PhonePe • Paytm • BHIM</div>
              </div>
            </div>
            """.trimIndent()
        } else ""

        val termsHtml = if (company.termsAndConditions.isNotBlank()) {
            """
            <div style="margin-top: 10px; font-size: 9.5px; color: #444444; margin-bottom: 2px;">Terms &amp; Conditions</div>
            <div style="font-size: 9px; color: #666666; line-height: 1.35;">${multiline(company.termsAndConditions)}</div>
            """.trimIndent()
        } else ""

        val sigHtml = buildSignatureBlockHtml(
            company = company,
            imgClass = "",
            imgStyle = "max-height: 44px; max-width: 140px; margin-bottom: 4px; display: block;",
            placeholderHtml = """<div style="height: 40px;"></div>"""
        )

        val billLabelClean = ctx.partyLabel.trim().trimEnd(':').ifBlank { "Bill To" }
        val totalsHeaderRows = if (ctx.hasItemDiscountColumn) {
            """
            <tr>
              <td style="padding: 5px 12px; color: #444444; border-bottom: 1px solid #e5e7eb;">Gross Amount</td>
              <td style="padding: 5px 12px; text-align: right; border-bottom: 1px solid #e5e7eb;">${formatInr(ctx.itemsSubtotal + ctx.itemDiscountsTotal)}</td>
            </tr>
            <tr>
              <td style="padding: 5px 12px; color: #b91c1c; border-bottom: 1px solid #e5e7eb;">Item Discounts</td>
              <td style="padding: 5px 12px; text-align: right; color: #b91c1c; border-bottom: 1px solid #e5e7eb;">(-) ${formatInr(ctx.itemDiscountsTotal)}</td>
            </tr>
            <tr>
              <td style="padding: 6px 12px; color: #222222; font-weight: 600; border-bottom: 1px solid #e5e7eb;">Taxable Amount</td>
              <td style="padding: 6px 12px; text-align: right; font-weight: 600; border-bottom: 1px solid #e5e7eb;">${formatInr(ctx.itemsSubtotal)}</td>
            </tr>
            """.trimIndent()
        } else {
            """
            <tr>
              <td style="padding: 6px 12px; color: #222222; border-bottom: 1px solid #e5e7eb;">Sub Total</td>
              <td style="padding: 6px 12px; text-align: right; border-bottom: 1px solid #e5e7eb;">${formatInr(ctx.itemsSubtotal)}</td>
            </tr>
            """.trimIndent()
        }

        val itemTableHead = if (ctx.isSplit) {
            """
            <tr>
              <th rowspan="2" style="width: 28px; border-left: 1px solid #555555; border-right: 1px solid #555555; border-bottom: 1px solid #555555; padding: 5px 3px; text-align: center; font-weight: 700; background: #f3f4f6;">#</th>
              <th rowspan="2" style="border-right: 1px solid #555555; border-bottom: 1px solid #555555; padding: 5px 8px; text-align: left; font-weight: 700; background: #f3f4f6;">Item &amp; Description</th>
              ${if (showHsn) """<th rowspan="2" style="width: 65px; border-right: 1px solid #555555; border-bottom: 1px solid #555555; padding: 5px 4px; text-align: center; font-weight: 700; background: #f3f4f6;">HSN/SAC</th>""" else ""}
              <th rowspan="2" style="width: 55px; border-right: 1px solid #555555; border-bottom: 1px solid #555555; padding: 5px 4px; text-align: right; font-weight: 700; background: #f3f4f6;">Qty</th>
              <th rowspan="2" style="width: 65px; border-right: 1px solid #555555; border-bottom: 1px solid #555555; padding: 5px 4px; text-align: right; font-weight: 700; background: #f3f4f6;">Rate</th>
              ${if (ctx.hasItemDiscountColumn) """<th rowspan="2" style="width: 56px; border-right: 1px solid #555555; border-bottom: 1px solid #555555; padding: 5px 4px; text-align: right; font-weight: 700; background: #f3f4f6;">Discount</th>""" else ""}
              <th colspan="2" style="width: 95px; border-right: 1px solid #555555; border-bottom: 1px solid #555555; padding: 4px 4px; text-align: center; font-weight: 700; background: #f3f4f6;">CGST</th>
              <th colspan="2" style="width: 95px; border-right: 1px solid #555555; border-bottom: 1px solid #555555; padding: 4px 4px; text-align: center; font-weight: 700; background: #f3f4f6;">SGST</th>
              <th rowspan="2" style="width: 80px; border-right: 1px solid #555555; border-bottom: 1px solid #555555; padding: 5px 8px; text-align: right; font-weight: 700; background: #f3f4f6;">Amount</th>
            </tr>
            <tr>
              <th style="border-right: 1px solid #555555; border-bottom: 1px solid #555555; padding: 3px 4px; text-align: right; font-weight: 700; background: #f3f4f6;">%</th>
              <th style="border-right: 1px solid #555555; border-bottom: 1px solid #555555; padding: 3px 4px; text-align: right; font-weight: 700; background: #f3f4f6;">Amt</th>
              <th style="border-right: 1px solid #555555; border-bottom: 1px solid #555555; padding: 3px 4px; text-align: right; font-weight: 700; background: #f3f4f6;">%</th>
              <th style="border-right: 1px solid #555555; border-bottom: 1px solid #555555; padding: 3px 4px; text-align: right; font-weight: 700; background: #f3f4f6;">Amt</th>
            </tr>
            """.trimIndent()
        } else {
            """
            <tr>
              <th rowspan="2" style="width: 30px; border-left: 1px solid #555555; border-right: 1px solid #555555; border-bottom: 1px solid #555555; padding: 5px 4px; text-align: center; font-weight: 700; background: #f3f4f6;">#</th>
              <th rowspan="2" style="border-right: 1px solid #555555; border-bottom: 1px solid #555555; padding: 5px 8px; text-align: left; font-weight: 700; background: #f3f4f6;">Item &amp; Description</th>
              ${if (showHsn) """<th rowspan="2" style="width: 75px; border-right: 1px solid #555555; border-bottom: 1px solid #555555; padding: 5px 6px; text-align: center; font-weight: 700; background: #f3f4f6;">HSN/SAC</th>""" else ""}
              <th rowspan="2" style="width: 65px; border-right: 1px solid #555555; border-bottom: 1px solid #555555; padding: 5px 6px; text-align: right; font-weight: 700; background: #f3f4f6;">Qty</th>
              <th rowspan="2" style="width: 75px; border-right: 1px solid #555555; border-bottom: 1px solid #555555; padding: 5px 6px; text-align: right; font-weight: 700; background: #f3f4f6;">Rate</th>
              ${if (ctx.hasItemDiscountColumn) """<th rowspan="2" style="width: 62px; border-right: 1px solid #555555; border-bottom: 1px solid #555555; padding: 5px 6px; text-align: right; font-weight: 700; background: #f3f4f6;">Discount</th>""" else ""}
              <th colspan="2" style="width: 120px; border-right: 1px solid #555555; border-bottom: 1px solid #555555; padding: 4px 6px; text-align: center; font-weight: 700; background: #f3f4f6;">IGST</th>
              <th rowspan="2" style="width: 90px; border-right: 1px solid #555555; border-bottom: 1px solid #555555; padding: 5px 8px; text-align: right; font-weight: 700; background: #f3f4f6;">Amount</th>
            </tr>
            <tr>
              <th style="border-right: 1px solid #555555; border-bottom: 1px solid #555555; padding: 3px 6px; text-align: right; font-weight: 700; background: #f3f4f6;">%</th>
              <th style="border-right: 1px solid #555555; border-bottom: 1px solid #555555; padding: 3px 6px; text-align: right; font-weight: 700; background: #f3f4f6;">Amt</th>
            </tr>
            """.trimIndent()
        }

        return """<!doctype html>
<html>
<head>
<meta charset="utf-8" />
<meta name="viewport" content="width=device-width, initial-scale=1.0" />
<title>${esc(ctx.documentTitle)}</title>
<style>
  @page { size: A4 portrait; margin: 10mm 10mm 10mm 10mm; }
  * { box-sizing: border-box; }
  html, body {
    font-family: $DOC_FONT_FAMILY;
    color: #000000;
    font-size: 10.5px;
    margin: 0;
    padding: 0;
    line-height: 1.45;
    background: #ffffff;
    font-variant-numeric: tabular-nums;
  }
  .invoice-sheet {
    width: 100%;
    max-width: 794px;
    margin: 0 auto;
    background: #ffffff;
    padding: 12px 14px;
  }
  .zoho-frame {
    border: 1px solid #555555;
  }
  thead { display: table-header-group; }
  tr { page-break-inside: avoid; break-inside: avoid; }
</style>
</head>
<body>
  <div class="invoice-sheet">
    <div class="zoho-frame">
      <!-- 1. Header Row -->
      <table style="width: 100%; border-collapse: collapse; background: #f3f4f6; border-bottom: 1px solid #555555;">
        <tr>
          <td style="vertical-align: top; width: 62%; padding: 10px 14px;">
            ${buildLogoHtml(company, style = "max-height: 48px; max-width: 140px; margin-bottom: 5px; display: block;")}
            <div style="font-size: 13.5px; font-weight: 700; color: #000000; text-transform: uppercase; letter-spacing: 0.2px;">
              ${esc(company.firmName.ifBlank { "Your Business" })}
            </div>
            <div style="font-size: 10px; color: #222222; margin-top: 3px; line-height: 1.4; max-width: 440px;">
              ${if (company.address.isNotBlank()) "<div>${multiline(company.address)}</div>" else ""}
              ${if (ctx.sellerLoc.isNotBlank()) "<div>${esc(ctx.sellerLoc)}</div>" else ""}
              <div>India</div>
              ${if (company.gstin.isNotBlank()) "<div>GSTIN ${esc(normalizeTaxId(company.gstin))}</div>" else ""}
              ${if (showMobile && company.phone.isNotBlank()) "<div>Mobile: ${esc(company.phone)}</div>" else ""}
            </div>
          </td>
          <td style="vertical-align: middle; width: 38%; text-align: right; padding: 10px 14px;">
            <div style="font-size: 21px; font-weight: 700; color: #000000; letter-spacing: 0.5px; text-transform: uppercase;">
              ${esc(ctx.documentTitle)}
            </div>
          </td>
        </tr>
      </table>

      <!-- 2. Invoice Metadata Box -->
      <table style="width: 100%; border-collapse: collapse; font-size: 10.5px; border-bottom: 1px solid #555555;">
        <tr>
          <td style="width: 55%; vertical-align: top; padding: 6px 14px; border-right: 1px solid #555555;">
            <table style="width: 100%; border-collapse: collapse; font-size: 10.5px;">
              <tr><td style="width: 90px; color: #222222; padding: 2px 0;">#</td><td style="padding: 2px 0;">: <strong>${esc(ctx.invoiceNum)}</strong></td></tr>
              <tr><td style="color: #222222; padding: 2px 0;">Invoice Date</td><td style="padding: 2px 0;">: <strong>${ctx.formattedDate}</strong></td></tr>
              <tr><td style="color: #222222; padding: 2px 0;">Terms</td><td style="padding: 2px 0;">: <strong>${esc(ctx.effectiveTermsLabel)}</strong></td></tr>
              <tr><td style="color: #222222; padding: 2px 0;">Due Date</td><td style="padding: 2px 0;">: <strong>${ctx.formattedDueDate}</strong></td></tr>
            </table>
          </td>
          <td style="width: 45%; vertical-align: top; padding: 6px 14px;">
            <table style="width: 100%; border-collapse: collapse; font-size: 10.5px;">
              <tr><td style="width: 105px; color: #222222; padding: 2px 0;">Place Of Supply</td><td style="padding: 2px 0;">: <strong>${esc(ctx.zohoPlaceOfSupply)}</strong></td></tr>
              ${if (!invoice.orderRef.isNullOrBlank()) """<tr><td style="color: #222222; padding: 2px 0;">Order / PO Ref</td><td style="padding: 2px 0;">: <strong>${esc(invoice.orderRef)}</strong></td></tr>""" else ""}
            </table>
          </td>
        </tr>
      </table>

      <!-- 3. Bill To / Ship To Box -->
      <table style="width: 100%; border-collapse: collapse; font-size: 10.5px;">
        <tr>
          <td style="width: 55%; vertical-align: top; border-right: 1px solid #555555; padding: 6px 12px; line-height: 1.45;">
            <div style="font-weight: 700; font-size: 10px; color: #111111; margin-bottom: 2px;">${esc(billLabelClean)}</div>
            <div style="font-weight: 700; font-size: 11px; color: #000000; text-transform: uppercase;">${esc(ctx.billTo.customerName)}</div>
            ${if (showAttention && ctx.billTo.attention.isNotBlank()) """<div style="font-weight: 600; color: #222222;">Attn: ${esc(ctx.billTo.attention)}</div>""" else ""}
            ${if (ctx.billTo.addrText.isNotBlank()) "<div>${multiline(ctx.billTo.addrText)}</div>" else ""}
            ${if (ctx.billTo.loc.isNotBlank()) "<div>${esc(ctx.billTo.loc)}</div>" else ""}
            ${if (ctx.billTo.gstin.isNotBlank()) "<div>GSTIN ${esc(ctx.billTo.gstin)}</div>" else ""}
            ${if (ctx.billTo.phone.isNotBlank()) "<div>Mobile: ${esc(ctx.billTo.phone)}</div>" else ""}
          </td>
          <td style="width: 45%; vertical-align: top; padding: 6px 12px; line-height: 1.45;">
            <div style="font-weight: 700; font-size: 10px; color: #111111; margin-bottom: 2px;">Ship To</div>
            ${if (ctx.shipTo.name.isNotBlank()) """<div style="font-weight: 700; font-size: 11px; color: #000000; text-transform: uppercase;">${esc(ctx.shipTo.name)}</div>""" else ""}
            ${if (ctx.shipTo.attention.isNotBlank()) """<div style="font-weight: 600; color: #222222;">Attn: ${esc(ctx.shipTo.attention)}</div>""" else ""}
            <div>${multiline(ctx.shipTo.addrText)}</div>
            ${if (ctx.shipTo.loc.isNotBlank()) "<div>${esc(ctx.shipTo.loc)}</div>" else ""}
            ${if (ctx.shipTo.gstin.isNotBlank()) "<div>GSTIN ${esc(ctx.shipTo.gstin)}</div>" else ""}
            ${if (ctx.shipTo.phone.isNotBlank()) "<div>Mobile: ${esc(ctx.shipTo.phone)}</div>" else ""}
          </td>
        </tr>
      </table>

      <!-- 4. Items Table -->
      <table style="width: 100%; border-collapse: collapse; border-top: 1px solid #555555; font-size: 10px;">
        <thead>
          $itemTableHead
        </thead>
        <tbody>
          $itemRowsHtml
        </tbody>
      </table>

      <!-- 5. Bottom Section -->
      <table style="width: 100%; border-collapse: collapse; font-size: 10.5px; page-break-inside: avoid; break-inside: avoid;">
        <tr>
          <td style="width: 58%; vertical-align: top; border-right: 1px solid #555555; padding: 10px 14px;">
            <div style="font-size: 9.5px; color: #444444; margin-bottom: 2px;">Total In Words</div>
            <div style="font-weight: 700; font-style: italic; font-size: 10.5px; color: #000000; line-height: 1.4;">
              ${esc(amountToWordsInr(ctx.finalGrandTotal))}
            </div>
            $hsnSummaryHtml
            <div style="margin-top: 10px; font-size: 9.5px; color: #444444; margin-bottom: 2px;">Notes</div>
            <div style="font-size: 10px; color: #222222; line-height: 1.4;">
              ${multiline(company.invoiceNotes.ifBlank { "Thanks for your business." })}
            </div>
            $bankHtml
            $upiHtml
            $termsHtml
          </td>
          <td style="width: 42%; vertical-align: top; padding: 0;">
            <table style="width: 100%; border-collapse: collapse; font-size: 10.5px;">
              $totalsHeaderRows
              ${if (ctx.discountBeforeTax) zohoDiscountRow else ""}
              ${if (ctx.discountBeforeTax && ctx.hasOrderDiscountRow) """<tr><td style="padding: 6px 12px; color: #222222; font-weight: 600; border-bottom: 1px solid #e5e7eb;">Taxable Amount</td><td style="padding: 6px 12px; text-align: right; font-weight: 600; border-bottom: 1px solid #e5e7eb;">${formatInr(ctx.taxableAmount)}</td></tr>""" else ""}
              $taxRowsHtml
              ${if (!ctx.discountBeforeTax) zohoDiscountRow else ""}
              ${if (abs(ctx.roundOff) >= 0.005) """<tr><td style="padding: 5px 12px; color: #222222; border-bottom: 1px solid #e5e7eb;">Round Off</td><td style="padding: 5px 12px; text-align: right; border-bottom: 1px solid #e5e7eb;">${if (ctx.roundOff >= 0) "+" else ""}${formatInr(ctx.roundOff)}</td></tr>""" else ""}
              <tr style="background: #fafafa; font-weight: 700;">
                <td style="padding: 6px 12px; font-size: 11.5px; border-bottom: 1px solid #555555;">Total</td>
                <td style="padding: 6px 12px; font-size: 11.5px; text-align: right; border-bottom: 1px solid #555555;">$c${formatInr(ctx.finalGrandTotal)}</td>
              </tr>
              ${if (ctx.paidAmount > 0.0) """<tr><td style="padding: 5px 12px; color: #166534; border-bottom: 1px solid #e5e7eb;">Payment Made</td><td style="padding: 5px 12px; text-align: right; color: #166534; font-weight: 600; border-bottom: 1px solid #e5e7eb;">(-) $c${formatInr(ctx.paidAmount)}</td></tr>""" else ""}
              <tr style="font-weight: 700; background: #ffffff;">
                <td style="padding: 6px 12px; font-size: 11.5px; border-bottom: 1px solid #555555;">Balance Due</td>
                <td style="padding: 6px 12px; font-size: 11.5px; text-align: right; border-bottom: 1px solid #555555;">$c${formatInr(ctx.balanceDue)}</td>
              </tr>
              ${buildPreviousBalanceRowsHtml(company.showPreviousBalance, null, ctx.balanceDue, c, "zoho")}
            </table>
            <div style="min-height: 85px; display: flex; flex-direction: column; justify-content: flex-end; align-items: center; padding: 10px 10px 8px;">
              <div style="font-size: 10px; font-weight: 700; color: #000000; text-align: center; margin-bottom: 4px;">
                For ${esc(company.firmName)}
              </div>
              $sigHtml
              <div style="border-top: 1px solid #555555; width: 140px; margin: 4px auto 0; padding-top: 2px; font-size: 9.5px; color: #222222; text-align: center;">
                Authorized Signatory
              </div>
            </div>
          </td>
        </tr>
      </table>
    </div>
  </div>
</body>
</html>""".trimIndent()
    }

    // -------------------------------------------------------------------------
    // 2. Standard / Payments Template (matches buildStandardInvoiceHtml)
    // -------------------------------------------------------------------------

    private fun buildStandardInvoiceHtml(
        company: Company,
        invoice: Invoice,
        documentTitle: String,
        partyLabel: String,
        showPaymentDetails: Boolean
    ): String {
        val ctx = prepareContext(company, invoice, documentTitle, partyLabel)
        val c = ctx.currency
        val showHsn = company.showHsnOnInvoice
        val showMobile = company.showMobileOnInvoice
        val showAttention = company.showAttentionOnInvoice
        val totalBeforeRound = r2(ctx.itemsSubtotal + ctx.taxAmount)

        val itemRowsHtml = ctx.lines.mapIndexed { index, line ->
            val hsnCell = if (showHsn) """<td class="center muted">${esc(line.item.sku.ifBlank { "—" })}</td>""" else ""
            val discCell = if (ctx.hasItemDiscountColumn) {
                """<td class="right muted">${formatLineDiscountBadge(line.item, line.lineDiscount, c, subClass = "tax-pct")}</td>"""
            } else ""
            """
            <tr>
              <td class="center muted">${index + 1}</td>
              <td><strong>${esc(line.item.title)}</strong>${if (ctx.company.showDescOnInvoice && line.item.description.isNotBlank()) """<div class="tax-pct">${esc(line.item.description)}</div>""" else ""}</td>
              $hsnCell
              <td class="right">${formatQty(line.qty)} <span class="muted">${esc(line.item.unit.ifBlank { "PCS" })}</span></td>
              <td class="right">${formatInr(line.rate)}</td>
              $discCell
              <td class="right">${formatInr(line.lineTax)}<div class="tax-pct">(${formatRateLabel(line.gstRate)}%)</div></td>
              <td class="right strong">${formatInr(line.lineDisplayTotal)}</td>
            </tr>
            """.trimIndent()
        }.joinToString("\n")

        val taxRowsHtml = buildString {
            if (ctx.sortedRates.isEmpty() || ctx.sortedRates.all { it.tax <= 0.001 }) {
                if (ctx.isSplit) {
                    append("""<tr><td>CGST (0%)</td><td class="right">$c 0.00</td></tr>""")
                    append("""<tr><td>SGST (0%)</td><td class="right">$c 0.00</td></tr>""")
                } else {
                    append("""<tr><td>IGST (0%)</td><td class="right">$c 0.00</td></tr>""")
                }
            } else {
                for (r in ctx.sortedRates.filter { it.tax > 0.001 }) {
                    if (ctx.isSplit) {
                        val half = formatRateLabel(r.gstRate / 2.0)
                        append("""<tr><td>CGST @$half%</td><td class="right">$c ${formatInr(r.cgst)}</td></tr>""")
                        append("""<tr><td>SGST @$half%</td><td class="right">$c ${formatInr(r.sgst)}</td></tr>""")
                    } else {
                        val full = formatRateLabel(r.gstRate)
                        append("""<tr><td>IGST @$full%</td><td class="right">$c ${formatInr(r.igst)}</td></tr>""")
                    }
                }
            }
        }

        val standardDiscountRow = if (ctx.hasOrderDiscountRow) {
            """<tr><td style="color: #dc2626;">${esc(ctx.orderDiscountLabel)}</td><td class="right" style="color: #dc2626;">(-) $c ${formatInr(ctx.orderDiscountAmount)}</td></tr>"""
        } else ""

        val statusBadgeHtml = if (showPaymentDetails) {
            val isPaid = invoice.status == InvoiceStatus.PAID || ctx.balanceDue <= 0.01
            val isPartial = !isPaid && invoice.status == InvoiceStatus.PARTIAL
            val badgeClass = when {
                isPaid -> "status-paid"
                isPartial -> "status-partial"
                else -> "status-pending"
            }
            val badgeText = when {
                isPaid -> "PAID ✓"
                isPartial -> "PARTIALLY PAID"
                else -> "PAYMENT PENDING"
            }
            """<div style="text-align: right; margin-bottom: 6px;"><span class="status-badge $badgeClass">$badgeText</span></div>"""
        } else ""

        val hsnSummaryHtml = if (showHsn && ctx.hsnRows.isNotEmpty()) {
            val bodyRows = ctx.hsnRows.joinToString("\n") { r ->
                val half = formatRateLabel(r.gstRate / 2.0)
                val full = formatRateLabel(r.gstRate)
                val cols = if (ctx.isSplit) {
                    """<td class="right">$half% ($c${formatInr(r.cgst)})</td><td class="right">$half% ($c${formatInr(r.sgst)})</td>"""
                } else {
                    """<td class="right">$full% ($c${formatInr(r.igst)})</td>"""
                }
                """<tr><td>${esc(r.hsn)}</td><td class="right">$c ${formatInr(r.taxable)}</td>$cols<td class="right strong">$c ${formatInr(r.tax)}</td></tr>"""
            }
            """
            <div style="margin-bottom: 14px;">
              <div class="section-title">HSN / GST Tax Summary</div>
              <table class="tax-summary-table">
                <thead>
                  <tr>
                    <th>HSN/SAC</th>
                    <th class="right">Taxable Val</th>
                    ${if (ctx.isSplit) """<th class="right">CGST</th><th class="right">SGST</th>""" else """<th class="right">IGST</th>"""}
                    <th class="right">Total Tax</th>
                  </tr>
                </thead>
                <tbody>
                  $bodyRows
                  <tr class="summary-total-row">
                    <td><strong>Total</strong></td>
                    <td class="right strong">$c ${formatInr(ctx.taxableAmount)}</td>
                    ${if (ctx.isSplit) """<td class="right strong">$c ${formatInr(ctx.totalCgst)}</td><td class="right strong">$c ${formatInr(ctx.totalSgst)}</td>""" else """<td class="right strong">$c ${formatInr(ctx.totalIgst)}</td>"""}
                    <td class="right strong">$c ${formatInr(ctx.taxAmount)}</td>
                  </tr>
                </tbody>
              </table>
            </div>
            """.trimIndent()
        } else ""

        val bankHtml = if (company.bankName.isNotBlank()) {
            """
            <div class="bank-details">
              <div class="section-title">Bank Details</div>
              <table>
                <tr><td>Bank Name:</td><td>${esc(company.bankName)}</td></tr>
                <tr><td>A/C No:</td><td>${esc(company.bankAccountNo)}</td></tr>
                <tr><td>IFSC Code:</td><td>${esc(company.bankIfsc)}</td></tr>
                ${if (company.bankBranch.isNotBlank()) "<tr><td>Branch:</td><td>${esc(company.bankBranch)}</td></tr>" else ""}
              </table>
            </div>
            """.trimIndent()
        } else ""

        val upiHtml = if (ctx.upiPayUrl != null) {
            val qrSvg = buildQrSvg(ctx.upiPayUrl, 80)
            """
            <div class="upi-standee">
              <div style="background: #ffffff; padding: 4px; border-radius: 6px; border: 1px solid #d1fae5; flex-shrink: 0;">$qrSvg</div>
              <div>
                <div style="font-size: 11px; font-weight: bold; color: #065f46; text-transform: uppercase; letter-spacing: 0.5px;">Scan &amp; Pay via UPI</div>
                <div style="font-size: 9px; color: #374151; margin-top: 2px;">GPay • PhonePe • Paytm • BHIM</div>
                <div style="font-size: 9px; font-weight: 600; color: #111827; margin-top: 3px;">UPI ID: <span style="color: #059669;">${esc(ctx.cleanVpa)}</span></div>
                <div style="font-size: 9px; color: #4b5563; margin-top: 2px;">Amount: <strong>$c ${formatInr(ctx.upiDueAmount)}</strong></div>
              </div>
            </div>
            """.trimIndent()
        } else ""

        val paymentHistoryHtml = if (showPaymentDetails) {
            val summaryBox = if (ctx.paidAmount > 0.0) {
                """
                <table class="payments-history-table">
                  <thead>
                    <tr>
                      <th>Date</th>
                      <th>Mode</th>
                      <th>Status</th>
                      <th class="right">Amount</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr>
                      <td>${ctx.formattedDate}</td>
                      <td>${formatMode(invoice.paymentMode)}</td>
                      <td>${if (ctx.balanceDue <= 0.01) "Paid in Full" else "Partial Payment"}</td>
                      <td class="right strong" style="color: #166534;">$c ${formatInr(ctx.paidAmount)}</td>
                    </tr>
                    <tr class="payments-total-row">
                      <td colspan="3"><strong>Total Received</strong></td>
                      <td class="right strong" style="color: #166534;">$c ${formatInr(ctx.paidAmount)}</td>
                    </tr>
                  </tbody>
                </table>
                """.trimIndent()
            } else {
                """
                <div style="background: #f8fafc; border: 1px dashed #cbd5e1; border-radius: 4px; padding: 6px 10px; color: #64748b; font-size: 10.5px; margin-top: 4px;">
                  ${if (invoice.status == InvoiceStatus.PAID) "Marked as Paid in Full ✓" else "No payment receipts recorded yet."}
                </div>
                """.trimIndent()
            }
            """
            <div class="payments-history">
              <div class="section-title" style="margin-top: 14px;">Payment / Receipt History</div>
              $summaryBox
            </div>
            """.trimIndent()
        } else ""

        val sigHtml = buildSignatureBlockHtml(
            company = company,
            imgClass = "sig-image",
            imgStyle = "",
            placeholderHtml = """<div class="sig-placeholder">Sign here</div>"""
        )

        val billTag = ctx.partyLabel.trim().trimEnd(':').ifBlank { "BILL TO" }
        val totalsTopRows = if (ctx.hasItemDiscountColumn) {
            """
            <tr><td style="color: #475569;">Gross Amount</td><td class="right">$c ${formatInr(ctx.itemsSubtotal + ctx.itemDiscountsTotal)}</td></tr>
            <tr><td style="color: #dc2626;">Item Discounts</td><td class="right" style="color: #dc2626;">(-) $c ${formatInr(ctx.itemDiscountsTotal)}</td></tr>
            <tr><td style="font-weight: 600;">Taxable Amount</td><td class="right" style="font-weight: 600;">$c ${formatInr(ctx.itemsSubtotal)}</td></tr>
            """.trimIndent()
        } else {
            """<tr><td>${if (ctx.hasOrderDiscountRow) "Sub Total" else "Taxable Amount"}</td><td class="right">$c ${formatInr(ctx.itemsSubtotal)}</td></tr>"""
        }

        val paymentTotalsRows = if (showPaymentDetails) {
            """
            ${if (ctx.paidAmount > 0.0) """<tr><td style="color: #16a34a; font-weight: 600;">Received Amount (Paid)</td><td class="right" style="color: #16a34a; font-weight: 600;">$c ${formatInr(ctx.paidAmount)}</td></tr>""" else ""}
            <tr style="border-top: 1.5px solid #cbd5e1; font-weight: 700;">
              <td>Balance Due</td>
              <td class="right" style="color: ${if (ctx.balanceDue > 0.01) "#dc2626" else "#16a34a"};">$c ${formatInr(ctx.balanceDue)}</td>
            </tr>
            """.trimIndent()
        } else ""

        return """<!doctype html>
<html>
<head>
<meta charset="utf-8" />
<meta name="viewport" content="width=device-width, initial-scale=1.0" />
<title>${esc(ctx.documentTitle)}</title>
<style>
  @page { size: A4 portrait; margin: 10mm 11mm 10mm 11mm; }
  * { box-sizing: border-box; }
  body {
    font-family: $DOC_FONT_FAMILY;
    color: #000000; font-size: 11.5px; margin: 0; padding: 0; background: #ffffff;
    font-variant-numeric: tabular-nums;
  }
  .doc-sheet { width: 100%; max-width: 794px; margin: 0 auto; padding: 14px 16px; background: #ffffff; }
  .topbar { height: 6px; background: $STANDARD_ACCENT; border-radius: 3px; margin-bottom: 18px; }
  .header { display: flex; justify-content: space-between; margin-bottom: 18px; }
  .seller-logo { max-height: 48px; max-width: 150px; object-fit: contain; display: block; margin-bottom: 6px; }
  .seller h1 { font-size: 19px; margin: 0 0 6px; letter-spacing: -0.2px; }
  .seller div { margin-bottom: 3px; max-width: 380px; color: #000000; }
  .quo-title { font-size: 22px; font-weight: 800; text-align: right; margin-bottom: 6px; color: $STANDARD_ACCENT; letter-spacing: 1px; }
  .status-badge { display: inline-block; padding: 3px 10px; border-radius: 4px; font-weight: 700; font-size: 10px; letter-spacing: 0.4px; text-transform: uppercase; margin-bottom: 6px; }
  .status-paid { background: #dcfce7; color: #166534; border: 1px solid #86efac; }
  .status-partial { background: #ffedd5; color: #9a3412; border: 1px solid #fdba74; }
  .status-pending { background: #fef3c7; color: #92400e; border: 1px solid #fcd34d; }
  .quo-meta { text-align: right; }
  .quo-meta table { margin-left: auto; border-collapse: collapse; }
  .quo-meta td { padding: 2px 0 2px 16px; font-size: 11.5px; }
  .quo-meta td:last-child { font-weight: 700; }
  .parties { display: flex; gap: 22px; margin-bottom: 16px; }
  .party { flex: 1; border-top: 2px solid $STANDARD_ACCENT; padding-top: 8px; }
  .tag { display: inline-block; background: $STANDARD_ACCENT; color: #ffffff; padding: 3px 10px; border-radius: 3px; font-weight: 700; font-size: 10px; letter-spacing: 0.5px; margin-bottom: 6px; }
  .party h2 { font-size: 13.5px; margin: 0 0 4px; }
  .party div { margin-bottom: 2px; color: #000000; }
  table.items { width: 100%; border-collapse: collapse; margin-bottom: 0; }
  table.items th { background: #1f2430; color: #ffffff; padding: 8px 7px; font-size: 10px; text-align: left; letter-spacing: 0.4px; white-space: nowrap; }
  table.items td { padding: 8px 7px; border-bottom: 1px solid #e2e8f0; vertical-align: top; }
  .center { text-align: center; }
  .right { text-align: right; }
  .muted { color: #334155; }
  .strong { font-weight: 700; }
  .tax-pct { color: #475569; font-size: 9.5px; }
  .subtotal-row td { background: #f3f5fb; font-weight: 700; padding: 8px 7px; border-top: 2px solid $STANDARD_ACCENT; }
  .bottom { display: flex; justify-content: space-between; margin-top: 22px; gap: 24px; page-break-inside: avoid; break-inside: avoid; }
  .bottom-left { flex: 1; }
  .bottom-right { flex: 1; }
  .section-title { font-weight: 700; margin-bottom: 5px; color: $STANDARD_ACCENT; font-size: 10.5px; text-transform: uppercase; letter-spacing: 0.4px; }
  .bank-details { margin-top: 14px; }
  .bank-details table td { padding: 2px 0; vertical-align: top; }
  .bank-details table td:first-child { padding-right: 10px; color: #334155; }
  .upi-standee { margin-top: 10px; display: flex; align-items: center; gap: 12px; background: #f0fdf4; border: 1.5px dashed #059669; padding: 10px 12px; border-radius: 8px; }
  .payments-history { margin-top: 14px; }
  .payments-history-table { width: 100%; border-collapse: collapse; margin-top: 6px; }
  .payments-history-table th { background: #f8fafc; color: #000000; font-size: 9px; font-weight: 700; padding: 5px 6px; border-bottom: 1.5px solid #cbd5e1; text-align: left; text-transform: uppercase; }
  .payments-history-table td { padding: 5px 6px; border-bottom: 1px solid #cbd5e1; font-size: 10px; }
  .payments-history-table .payments-total-row td { background: #f0fdf4; border-top: 1.5px solid #86efac; font-weight: 700; }
  .tax-summary-table { width: 100%; border-collapse: collapse; margin-top: 5px; font-size: 9.5px; }
  .tax-summary-table th { background: #f8fafc; color: #000000; font-size: 8.5px; font-weight: 700; padding: 4px 6px; border-bottom: 1.5px solid #cbd5e1; text-align: left; text-transform: uppercase; }
  .tax-summary-table td { padding: 4px 6px; border-bottom: 1px solid #cbd5e1; }
  .tax-summary-table .summary-total-row td { background: #f1f5f9; border-top: 1.5px solid #94a3b8; font-weight: 700; }
  .totals-box table { width: 100%; border-collapse: collapse; }
  .totals-box td { padding: 4px 0; }
  .totals-box .total-row td { border-top: 2px solid #1f2430; font-weight: 800; font-size: 13.5px; padding-top: 8px; color: $STANDARD_ACCENT; }
  .words { margin-top: 16px; text-align: right; }
  .words .label { font-weight: 700; font-size: 10px; text-transform: uppercase; letter-spacing: 0.4px; }
  .signature { margin-top: 32px; text-align: right; font-weight: 700; }
  .sig-image { max-height: 58px; max-width: 170px; display: block; margin: 0 0 6px auto; object-fit: contain; }
  .sig-placeholder { height: 54px; width: 170px; margin: 0 0 6px auto; border: 1px dashed #94a3b8; border-radius: 4px; display: flex; align-items: center; justify-content: center; color: #64748b; font-size: 10px; font-style: italic; }
  .footer-note { margin-top: 26px; text-align: center; color: #475569; font-size: 9.5px; }
  thead { display: table-header-group; }
  tr { page-break-inside: avoid; break-inside: avoid; }
</style>
</head>
<body>
  <div class="doc-sheet">
    <div class="topbar"></div>
    <div class="header">
      <div class="seller">
        ${buildLogoHtml(company, className = "seller-logo")}
        <h1>${esc(company.firmName.ifBlank { "Your Business" })}</h1>
        ${if (company.address.isNotBlank()) "<div>${multiline(company.address)}</div>" else ""}
        ${if (ctx.sellerLoc.isNotBlank()) "<div>${esc(ctx.sellerLoc)}</div>" else ""}
        ${if (company.gstin.isNotBlank()) "<div><strong>GSTIN:</strong> ${esc(normalizeTaxId(company.gstin))}</div>" else ""}
        ${if (showMobile && company.phone.isNotBlank()) "<div><strong>Mobile:</strong> ${esc(company.phone)}</div>" else ""}
      </div>
      <div>
        <div class="quo-title">${esc(ctx.documentTitle)}</div>
        $statusBadgeHtml
        <div class="quo-meta">
          <table>
            <tr><td>Invoice No.</td><td>${esc(ctx.invoiceNum)}</td></tr>
            <tr><td>Date</td><td>${ctx.formattedDate}</td></tr>
            <tr><td>Time</td><td>${ctx.formattedTime}</td></tr>
            ${if (ctx.placeOfSupply.isNotBlank()) "<tr><td>Place of Supply</td><td>${esc(ctx.placeOfSupply)}</td></tr>" else ""}
            ${if (!invoice.orderRef.isNullOrBlank()) "<tr><td>Order / PO Ref</td><td>${esc(invoice.orderRef)}</td></tr>" else ""}
          </table>
        </div>
      </div>
    </div>

    <div class="parties">
      <div class="party">
        <span class="tag">${esc(billTag)}</span>
        <h2>${esc(ctx.billTo.customerName)}</h2>
        ${if (showAttention && ctx.billTo.attention.isNotBlank()) """<div style="font-size: 11px; color: #334155; font-weight: 600;">Attn: ${esc(ctx.billTo.attention)}</div>""" else ""}
        ${if (ctx.billTo.addrText.isNotBlank()) "<div>${multiline(ctx.billTo.addrText)}</div>" else ""}
        ${if (ctx.billTo.loc.isNotBlank()) "<div>${esc(ctx.billTo.loc)}</div>" else ""}
        ${if (ctx.billTo.phone.isNotBlank()) "<div>Mobile: ${esc(ctx.billTo.phone)}</div>" else ""}
        ${if (ctx.billTo.gstin.isNotBlank()) "<div>GSTIN: ${esc(ctx.billTo.gstin)}</div>" else ""}
        ${if (ctx.placeOfSupply.isNotBlank()) "<div><strong>Place of Supply:</strong> ${esc(ctx.placeOfSupply)}</div>" else ""}
      </div>
      <div class="party">
        <span class="tag">SHIP TO</span>
        ${if (ctx.shipTo.name.isNotBlank()) "<h2>${esc(ctx.shipTo.name)}</h2>" else ""}
        ${if (ctx.shipTo.attention.isNotBlank()) """<div style="font-size: 11px; color: #334155; font-weight: 600;">Attn: ${esc(ctx.shipTo.attention)}</div>""" else ""}
        <div>${multiline(ctx.shipTo.addrText)}</div>
        ${if (ctx.shipTo.loc.isNotBlank()) "<div>${esc(ctx.shipTo.loc)}</div>" else ""}
        ${if (ctx.shipTo.phone.isNotBlank()) "<div>Mobile: ${esc(ctx.shipTo.phone)}</div>" else ""}
        ${if (ctx.shipTo.gstin.isNotBlank()) "<div>GSTIN: ${esc(ctx.shipTo.gstin)}</div>" else ""}
      </div>
    </div>

    <table class="items">
      <thead>
        <tr>
          <th class="center">S.NO.</th>
          <th>ITEM</th>
          ${if (showHsn) """<th class="center">HSN</th>""" else ""}
          <th class="right">QTY</th>
          <th class="right">RATE</th>
          ${if (ctx.hasItemDiscountColumn) """<th class="right">DISC</th>""" else ""}
          <th class="right">TAX</th>
          <th class="right">AMOUNT</th>
        </tr>
      </thead>
      <tbody>
        $itemRowsHtml
        <tr class="subtotal-row">
          <td colspan="${if (showHsn) 3 else 2}">SUBTOTAL</td>
          <td class="right">${formatQty(ctx.totalQty)}</td>
          <td class="right muted">—</td>
          ${if (ctx.hasItemDiscountColumn) """<td class="right" style="color: #dc2626; font-weight: 700;">-$c ${formatInr(ctx.itemDiscountsTotal)}</td>""" else ""}
          <td class="right">$c ${formatInr(ctx.taxAmount)}</td>
          <td class="right">$c ${formatInr(totalBeforeRound)}</td>
        </tr>
      </tbody>
    </table>

    <div class="bottom">
      <div class="bottom-left">
        $hsnSummaryHtml
        ${if (company.invoiceNotes.isNotBlank()) """<div class="section-title">Notes</div><div style="margin-bottom: 8px;">${multiline(company.invoiceNotes)}</div>""" else ""}
        ${if (company.termsAndConditions.isNotBlank()) """<div class="section-title">Terms &amp; Conditions</div><div>${multiline(company.termsAndConditions)}</div>""" else ""}
        $bankHtml
        $upiHtml
        $paymentHistoryHtml
      </div>
      <div class="bottom-right">
        <div class="totals-box">
          <table>
            $totalsTopRows
            ${if (ctx.discountBeforeTax) standardDiscountRow else ""}
            ${if (ctx.discountBeforeTax && ctx.hasOrderDiscountRow) """<tr><td style="font-weight: 600;">Taxable Amount</td><td class="right" style="font-weight: 600;">$c ${formatInr(ctx.taxableAmount)}</td></tr>""" else ""}
            $taxRowsHtml
            ${if (!ctx.discountBeforeTax) standardDiscountRow else ""}
            ${if (abs(ctx.roundOff) >= 0.005) """<tr><td>Round Off</td><td class="right">${if (ctx.roundOff >= 0) "+" else ""}$c ${formatInr(ctx.roundOff)}</td></tr>""" else ""}
            <tr class="total-row"><td>Total Amount</td><td class="right">$c ${formatInr(ctx.finalGrandTotal)}</td></tr>
            $paymentTotalsRows
            ${buildPreviousBalanceRowsHtml(company.showPreviousBalance, null, ctx.balanceDue, c, "standard")}
          </table>
        </div>
        <div class="words">
          <div class="label">Total Amount (in words)</div>
          <div>${esc(amountToWordsInr(ctx.finalGrandTotal))}</div>
        </div>
        <div class="signature">
          $sigHtml
          Authorised Signature for<br/>${esc(company.firmName)}
        </div>
      </div>
    </div>

    <div class="footer-note">This is a computer-generated tax invoice.</div>
  </div>
</body>
</html>""".trimIndent()
    }

    // -------------------------------------------------------------------------
    // 3. Modern Accent Template (matches buildModernAccentInvoiceHtml)
    // -------------------------------------------------------------------------

    private fun buildModernAccentInvoiceHtml(
        company: Company,
        invoice: Invoice,
        documentTitle: String,
        partyLabel: String
    ): String {
        val ctx = prepareContext(company, invoice, documentTitle, partyLabel)
        val c = ctx.currency
        val showHsn = company.showHsnOnInvoice
        val showMobile = company.showMobileOnInvoice
        val showAttention = company.showAttentionOnInvoice
        val isPaid = invoice.status == InvoiceStatus.PAID || ctx.balanceDue <= 0.01
        val isPartial = !isPaid && invoice.status == InvoiceStatus.PARTIAL

        val itemRowsHtml = ctx.lines.mapIndexed { index, line ->
            val hsnCell = if (showHsn) {
                """<td style="text-align: center; color: #64748b; font-family: monospace; white-space: nowrap;">${esc(line.item.sku.ifBlank { "—" })}</td>"""
            } else ""
            val discCell = if (ctx.hasItemDiscountColumn) {
                """<td style="text-align: right; color: #b91c1c;">${formatLineDiscountBadge(line.item, line.lineDiscount, c, subStyle = "font-size: 9.5px; color: #64748b;")}</td>"""
            } else ""
            """
            <tr>
              <td style="text-align: center; color: #64748b; font-weight: 600;">${index + 1}</td>
              <td><div style="font-weight: 700; color: #0f172a;">${esc(line.item.title)}</div>${if (ctx.company.showDescOnInvoice && line.item.description.isNotBlank()) """<div style="font-size: 9.5px; color: #64748b; margin-top: 2px;">${esc(line.item.description)}</div>""" else ""}</td>
              $hsnCell
              <td style="text-align: right; white-space: nowrap;">${formatQty(line.qty)} <span style="color: #64748b; font-size: 10px;">${esc(line.item.unit.ifBlank { "PCS" })}</span></td>
              <td style="text-align: right; white-space: nowrap;">$c ${formatInr(line.rate)}</td>
              $discCell
              <td style="text-align: right;">$c ${formatInr(line.lineTax)}<div style="font-size: 9.5px; color: #64748b;">(${formatRateLabel(line.gstRate)}%)</div></td>
              <td style="text-align: right; font-weight: 700; color: #0f172a;">$c ${formatInr(line.lineDisplayTotal)}</td>
            </tr>
            """.trimIndent()
        }.joinToString("\n")

        val taxRowsHtml = ctx.sortedRates.sortedBy { it.gstRate }.joinToString("\n") { r ->
            if (ctx.isSplit) {
                val half = formatRateLabel(r.gstRate / 2.0)
                """
                <tr><td style="color: #475569;">CGST ($half%)</td><td style="text-align: right;">$c ${formatInr(r.cgst)}</td></tr>
                <tr><td style="color: #475569;">SGST ($half%)</td><td style="text-align: right;">$c ${formatInr(r.sgst)}</td></tr>
                """.trimIndent()
            } else {
                val full = formatRateLabel(r.gstRate)
                """<tr><td style="color: #475569;">IGST ($full%)</td><td style="text-align: right;">$c ${formatInr(r.igst)}</td></tr>"""
            }
        }

        val bankHtml = if (company.bankName.isNotBlank()) {
            """
            <div style="background: #f8fafc; border: 1px solid #e2e8f0; border-radius: 8px; padding: 10px 12px; font-size: 10.5px;">
              <div style="font-weight: 800; font-size: 10px; color: $MODERN_ACCENT; text-transform: uppercase; margin-bottom: 4px;">Bank Account Details</div>
              <div><strong>Bank:</strong> ${esc(company.bankName)}</div>
              <div><strong>A/C No:</strong> ${esc(company.bankAccountNo.ifBlank { "—" })}</div>
              <div><strong>IFSC:</strong> ${esc(company.bankIfsc.ifBlank { "—" })}</div>
              ${if (company.bankBranch.isNotBlank()) "<div><strong>Branch:</strong> ${esc(company.bankBranch)}</div>" else ""}
            </div>
            """.trimIndent()
        } else ""

        val upiHtml = if (ctx.upiPayUrl != null) {
            val qrSvg = buildQrSvg(ctx.upiPayUrl, 68)
            """
            <div style="display: flex; align-items: center; gap: 12px; background: #f8fafc; border: 1px solid #e2e8f0; border-radius: 8px; padding: 10px 12px;">
              $qrSvg
              <div style="font-size: 10.5px;">
                <div style="font-weight: 800; color: #078768; text-transform: uppercase;">Scan &amp; Pay via UPI</div>
                <div style="color: #64748b; font-size: 9.5px; margin-top: 1px;">Amount: $c ${formatInr(ctx.upiDueAmount)}</div>
                <div style="font-family: monospace; font-size: 10px; font-weight: 600; color: #0f172a; margin-top: 2px;">${esc(ctx.cleanVpa)}</div>
              </div>
            </div>
            """.trimIndent()
        } else ""

        val sigHtml = buildSignatureBlockHtml(
            company = company,
            imgClass = "",
            imgStyle = "max-height: 52px; max-width: 160px; object-fit: contain; display: block; margin: 0 0 6px auto;",
            placeholderHtml = """<div style="height: 52px; width: 160px; margin: 0 0 6px auto; border: 1px dashed #94a3b8; border-radius: 6px; display: flex; align-items: center; justify-content: center; color: #94a3b8; font-size: 10px; font-style: italic;">Sign here</div>"""
        )

        val billedToTitle = ctx.partyLabel.trim().trimEnd(':').ifBlank { "Billed To" }
        val totalsTopRows = if (ctx.hasItemDiscountColumn) {
            """
            <tr><td style="color: #64748b;">Gross Amount</td><td style="text-align: right;">$c ${formatInr(ctx.itemsSubtotal + ctx.itemDiscountsTotal)}</td></tr>
            <tr><td style="color: #b91c1c;">Item Discounts</td><td style="text-align: right; color: #b91c1c; font-weight: 600;">(-) $c ${formatInr(ctx.itemDiscountsTotal)}</td></tr>
            <tr><td style="color: #0f172a; font-weight: 600;">Taxable Subtotal</td><td style="text-align: right; font-weight: 600;">$c ${formatInr(ctx.itemsSubtotal)}</td></tr>
            """.trimIndent()
        } else {
            """<tr><td style="color: #475569;">${if (ctx.hasOrderDiscountRow) "Sub Total" else "Taxable Subtotal"}</td><td style="text-align: right; font-weight: 600;">$c ${formatInr(ctx.itemsSubtotal)}</td></tr>"""
        }

        return """<!doctype html>
<html>
<head>
<meta charset="utf-8" />
<meta name="viewport" content="width=device-width, initial-scale=1.0" />
<title>${esc(ctx.documentTitle)}</title>
<style>
  @page { size: A4 portrait; margin: 10mm 11mm 10mm 11mm; }
  * { box-sizing: border-box; }
  html, body {
    font-family: $DOC_FONT_FAMILY;
    color: #1e293b; font-size: 11px; margin: 0; padding: 0; line-height: 1.5; background: #ffffff;
    font-variant-numeric: tabular-nums;
  }
  .doc-sheet { width: 100%; max-width: 794px; margin: 0 auto; padding: 14px 16px; background: #ffffff; }
  .modern-seller-logo { max-height: 46px; max-width: 150px; object-fit: contain; display: block; margin-bottom: 6px; }
  .modern-header { display: flex; justify-content: space-between; align-items: flex-start; padding-bottom: 16px; border-bottom: 2.5px solid $MODERN_ACCENT; margin-bottom: 16px; }
  .modern-brand-name { font-size: 20px; font-weight: 800; color: #0f172a; margin: 0 0 4px; letter-spacing: -0.3px; }
  .modern-seller-info { font-size: 10.5px; color: #475569; max-width: 400px; line-height: 1.45; }
  .modern-title-block { text-align: right; }
  .modern-doc-title { font-size: 22px; font-weight: 900; color: $MODERN_ACCENT; letter-spacing: 0.5px; margin: 0 0 4px; }
  .modern-status-badge { display: inline-block; padding: 3px 10px; border-radius: 9999px; font-weight: 700; font-size: 10px; letter-spacing: 0.4px; text-transform: uppercase; margin-bottom: 6px; }
  .status-paid { background: #dcfce7; color: #15803d; border: 1px solid #86efac; }
  .status-partial { background: #eff6ff; color: #1d4ed8; border: 1px solid #bfdbfe; }
  .status-pending { background: #fffbeb; color: #b45309; border: 1px solid #fde68a; }
  .modern-cards { display: flex; gap: 14px; margin-bottom: 16px; }
  .modern-card { flex: 1; background: #f8fafc; border: 1px solid #e2e8f0; border-radius: 8px; padding: 11px 13px; }
  .modern-card-title { font-size: 10px; font-weight: 800; text-transform: uppercase; color: #64748b; letter-spacing: 0.6px; margin-bottom: 5px; }
  table.modern-table { width: 100%; border-collapse: collapse; margin-bottom: 16px; }
  table.modern-table th { background: #0f172a; color: #ffffff; padding: 8px 9px; font-size: 10px; font-weight: 700; text-align: left; letter-spacing: 0.3px; white-space: nowrap; }
  table.modern-table th:first-child { border-radius: 6px 0 0 0; }
  table.modern-table th:last-child { border-radius: 0 6px 0 0; }
  table.modern-table td { padding: 8px 9px; border-bottom: 1px solid #e2e8f0; vertical-align: top; font-size: 10.5px; }
  table.modern-table tbody tr:nth-child(even) td { background: #f8fafc; }
  .modern-split-bottom { display: flex; justify-content: space-between; gap: 22px; margin-top: 8px; page-break-inside: avoid; break-inside: avoid; }
  .modern-left { flex: 1.1; display: flex; flex-direction: column; gap: 10px; }
  .modern-right { flex: 1; }
  .totals-card { background: #f8fafc; border: 1px solid #e2e8f0; border-radius: 8px; padding: 13px; }
  .totals-card table { width: 100%; border-collapse: collapse; }
  .totals-card td { padding: 4px 0; font-size: 11px; }
  .totals-card .grand-total-row td { border-top: 2px solid #0f172a; font-size: 14px; font-weight: 800; color: $MODERN_ACCENT; padding-top: 8px; }
  thead { display: table-header-group; }
  tr { page-break-inside: avoid; break-inside: avoid; }
</style>
</head>
<body>
  <div class="doc-sheet">
    <div class="modern-header">
      <div>
        ${buildLogoHtml(company, className = "modern-seller-logo")}
        <h1 class="modern-brand-name">${esc(company.firmName.ifBlank { "Your Business" })}</h1>
        <div class="modern-seller-info">
          ${if (company.address.isNotBlank()) "<div>${multiline(company.address)}</div>" else ""}
          ${if (ctx.sellerLoc.isNotBlank()) "<div>${esc(ctx.sellerLoc)}</div>" else ""}
          ${if (company.gstin.isNotBlank()) "<div><strong>GSTIN:</strong> ${esc(normalizeTaxId(company.gstin))}</div>" else ""}
          ${if (showMobile && company.phone.isNotBlank()) "<div><strong>Mobile:</strong> ${esc(company.phone)}</div>" else ""}
        </div>
      </div>
      <div class="modern-title-block">
        <div class="modern-doc-title">${esc(ctx.documentTitle)}</div>
        <div>
          <span class="modern-status-badge ${if (isPaid) "status-paid" else if (isPartial) "status-partial" else "status-pending"}">
            ${if (isPaid) "Paid in Full" else if (isPartial) "Partially Paid" else "Payment Due"}
          </span>
        </div>
        <div style="font-size: 11px; color: #475569;">
          <div><strong>Invoice #:</strong> ${esc(ctx.invoiceNum)}</div>
          <div><strong>Date:</strong> ${ctx.formattedDate}</div>
          <div><strong>Place of Supply:</strong> ${esc(ctx.placeOfSupply)}</div>
        </div>
      </div>
    </div>

    <div class="modern-cards">
      <div class="modern-card">
        <div class="modern-card-title">${esc(billedToTitle)}</div>
        <div style="font-weight: 700; color: #0f172a; font-size: 12px;">${esc(ctx.billTo.customerName)}</div>
        ${if (showAttention && ctx.billTo.attention.isNotBlank()) """<div style="color: #334155; font-size: 11px; font-weight: 600; margin-top: 1px;">Attn: ${esc(ctx.billTo.attention)}</div>""" else ""}
        ${if (ctx.billTo.addrText.isNotBlank()) """<div style="color: #475569; font-size: 11px; margin-top: 2px;">${multiline(ctx.billTo.addrText)}</div>""" else ""}
        ${if (ctx.billTo.loc.isNotBlank()) """<div style="color: #475569; font-size: 11px;">${esc(ctx.billTo.loc)}</div>""" else ""}
        ${if (ctx.billTo.phone.isNotBlank()) """<div style="color: #475569; font-size: 11px; margin-top: 2px;"><strong>Phone:</strong> ${esc(ctx.billTo.phone)}</div>""" else ""}
        ${if (ctx.billTo.gstin.isNotBlank()) """<div style="color: #475569; font-size: 11px;"><strong>GSTIN:</strong> ${esc(ctx.billTo.gstin)}</div>""" else ""}
      </div>
      <div class="modern-card">
        <div class="modern-card-title">Shipped To</div>
        ${if (ctx.shipTo.name.isNotBlank()) """<div style="font-weight: 700; color: #0f172a; font-size: 12px; margin-bottom: 2px;">${esc(ctx.shipTo.name)}</div>""" else ""}
        ${if (ctx.shipTo.attention.isNotBlank()) """<div style="color: #334155; font-size: 11px; font-weight: 600; margin-bottom: 2px;">Attn: ${esc(ctx.shipTo.attention)}</div>""" else ""}
        <div style="color: #475569; font-size: 11px; line-height: 1.45;">${multiline(ctx.shipTo.addrText)}</div>
        ${if (ctx.shipTo.loc.isNotBlank()) """<div style="color: #475569; font-size: 11px;">${esc(ctx.shipTo.loc)}</div>""" else ""}
        ${if (ctx.shipTo.phone.isNotBlank()) """<div style="color: #475569; font-size: 11px; margin-top: 2px;"><strong>Phone:</strong> ${esc(ctx.shipTo.phone)}</div>""" else ""}
        ${if (ctx.shipTo.gstin.isNotBlank()) """<div style="color: #475569; font-size: 11px;"><strong>GSTIN:</strong> ${esc(ctx.shipTo.gstin)}</div>""" else ""}
      </div>
      <div class="modern-card">
        <div class="modern-card-title">Payment &amp; Terms</div>
        <div style="color: #475569; font-size: 11px;">
          <div><strong>Payment Mode:</strong> ${formatMode(invoice.paymentMode)}</div>
          ${if (company.invoiceNotes.isNotBlank()) """<div style="margin-top: 4px;"><strong>Notes:</strong> ${multiline(company.invoiceNotes)}</div>""" else ""}
          ${if (company.termsAndConditions.isNotBlank()) """<div style="margin-top: 4px;"><strong>Terms:</strong> ${multiline(company.termsAndConditions)}</div>""" else if (company.invoiceNotes.isBlank()) "<div><strong>Terms:</strong> Due on receipt</div>" else ""}
        </div>
      </div>
    </div>

    <table class="modern-table">
      <thead>
        <tr>
          <th style="width: 34px; text-align: center;">#</th>
          <th>Item &amp; Description</th>
          ${if (showHsn) """<th style="width: 78px; text-align: center;">HSN/SAC</th>""" else ""}
          <th style="width: 68px; text-align: right;">Qty</th>
          <th style="width: 82px; text-align: right;">Rate</th>
          ${if (ctx.hasItemDiscountColumn) """<th style="width: 70px; text-align: right;">Discount</th>""" else ""}
          <th style="width: 88px; text-align: right;">Tax</th>
          <th style="width: 96px; text-align: right;">Amount</th>
        </tr>
      </thead>
      <tbody>
        $itemRowsHtml
      </tbody>
    </table>

    <div class="modern-split-bottom">
      <div class="modern-left">
        $bankHtml
        $upiHtml
        <div style="font-size: 10.5px; color: #64748b; margin-top: 4px;">
          <strong>Amount in words:</strong> ${esc(amountToWordsInr(ctx.finalGrandTotal))}
        </div>
      </div>
      <div class="modern-right">
        <div class="totals-card">
          <table>
            $totalsTopRows
            ${if (ctx.discountBeforeTax && ctx.hasOrderDiscountRow) """<tr><td style="color: #b91c1c;">${esc(ctx.orderDiscountLabel)}</td><td style="text-align: right; color: #b91c1c; font-weight: 600;">(-) $c ${formatInr(ctx.orderDiscountAmount)}</td></tr><tr><td style="color: #0f172a; font-weight: 600;">Taxable Amount</td><td style="text-align: right; font-weight: 600;">$c ${formatInr(ctx.taxableAmount)}</td></tr>""" else ""}
            $taxRowsHtml
            ${if (!ctx.discountBeforeTax && ctx.hasOrderDiscountRow) """<tr><td style="color: #b91c1c;">${esc(ctx.orderDiscountLabel)}</td><td style="text-align: right; color: #b91c1c; font-weight: 600;">(-) $c ${formatInr(ctx.orderDiscountAmount)}</td></tr>""" else ""}
            ${if (abs(ctx.roundOff) >= 0.005) """<tr><td style="color: #64748b;">Round Off</td><td style="text-align: right; color: #64748b;">${if (ctx.roundOff >= 0) "+" else ""}$c ${formatInr(ctx.roundOff)}</td></tr>""" else ""}
            <tr class="grand-total-row"><td>Total Payable</td><td style="text-align: right;">$c ${formatInr(ctx.finalGrandTotal)}</td></tr>
            ${if (ctx.paidAmount > 0.0) """<tr><td style="color: #15803d; font-weight: 600;">(-) Payment Received</td><td style="text-align: right; color: #15803d; font-weight: 600;">$c ${formatInr(ctx.paidAmount)}</td></tr>""" else ""}
            <tr style="border-top: 1.5px solid #cbd5e1; font-weight: 800; font-size: 13px;">
              <td style="padding-top: 6px;">Balance Due</td>
              <td style="text-align: right; padding-top: 6px; color: ${if (ctx.balanceDue > 0.01) "#dc2626" else "#15803d"};">$c ${formatInr(ctx.balanceDue)}</td>
            </tr>
            ${buildPreviousBalanceRowsHtml(company.showPreviousBalance, null, ctx.balanceDue, c, "modern")}
          </table>
        </div>
        <div style="margin-top: 22px; text-align: right; display: flex; flex-direction: column; align-items: flex-end;">
          <div style="min-width: 170px; text-align: right;">
            $sigHtml
            <div style="border-top: 1px solid #cbd5e1; padding-top: 5px; margin-top: 2px;">
              <div style="font-weight: 700; font-size: 11px; color: #0f172a;">Authorised Signature for</div>
              <div style="font-size: 11px; color: #475569;">${esc(company.firmName)}</div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div style="margin-top: 22px; text-align: center; color: #94a3b8; font-size: 9.5px; border-top: 1px solid #f1f5f9; padding-top: 8px;">
      This is a computer-generated tax invoice.
    </div>
  </div>
</body>
</html>""".trimIndent()
    }
}
