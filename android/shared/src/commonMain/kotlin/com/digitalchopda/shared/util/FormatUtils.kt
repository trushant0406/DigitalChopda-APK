package com.digitalchopda.shared.util

import com.digitalchopda.shared.currentEpochMillis
import com.digitalchopda.shared.platformFormatDate
import com.digitalchopda.shared.platformFormatDecimal
import com.digitalchopda.shared.platformParseIsoMillis

object CurrencyFormatter {
    private fun formatIndianNumber(absAmount: Double, withDecimals: Boolean): String {
        val raw = if (withDecimals) {
            platformFormatDecimal(absAmount, 2)
        } else {
            kotlin.math.round(absAmount).toLong().toString()
        }
        val dotIdx = raw.indexOf('.')
        val intPart = if (dotIdx >= 0) raw.substring(0, dotIdx) else raw
        val fracPart = if (dotIdx >= 0) raw.substring(dotIdx) else ""
        if (intPart.length <= 3) return "$intPart$fracPart"
        val lastThree = intPart.substring(intPart.length - 3)
        val remaining = intPart.substring(0, intPart.length - 3)
        val grouped = StringBuilder()
        var idx = remaining.length
        while (idx > 0) {
            val start = (idx - 2).coerceAtLeast(0)
            if (grouped.isNotEmpty()) grouped.insert(0, ',')
            grouped.insert(0, remaining.substring(start, idx))
            idx = start
        }
        return "$grouped,$lastThree$fracPart"
    }

    fun format(amount: Double, includeDecimals: Boolean = false): String {
        val roundedTwoDecimals = kotlin.math.round(amount * 100.0) / 100.0
        val isNegative = roundedTwoDecimals < -0.0001
        val absAmount = kotlin.math.abs(roundedTwoDecimals)
        val hasNonZeroPaise = (kotlin.math.round(absAmount * 100.0).toLong() % 100L) != 0L
        val formatted = formatIndianNumber(absAmount, withDecimals = includeDecimals || hasNonZeroPaise)
        return if (isNegative) "- ₹ $formatted" else "₹ $formatted"
    }

    fun formatEditableAmount(amount: Double): String {
        if (amount <= 0.0) return ""
        val rounded = kotlin.math.round(amount * 100.0) / 100.0
        return if ((kotlin.math.round(rounded * 100.0).toLong() % 100L) != 0L) {
            platformFormatDecimal(rounded, 2)
        } else {
            kotlin.math.round(rounded).toLong().toString()
        }
    }

    fun format(amount: Int, includeDecimals: Boolean = false): String =
        format(amount.toDouble(), includeDecimals)

    fun format(amount: Long, includeDecimals: Boolean = false): String =
        format(amount.toDouble(), includeDecimals)

    fun formatBalance(balance: Double): String =
        format(kotlin.math.abs(balance), includeDecimals = false)

    fun formatCurrency(amount: Double, includeDecimals: Boolean = false): String =
        format(amount, includeDecimals)

    fun formatCurrency(amount: Int): String =
        format(amount.toDouble(), includeDecimals = false)

    fun formatCurrencyExact(amount: Double): String =
        format(amount, includeDecimals = true)

    fun formatINR(amount: Double): String = format(amount, includeDecimals = false)
    fun formatINR(amount: Long): String = format(amount.toDouble(), includeDecimals = false)
    fun formatINR(amount: Int): String = format(amount.toDouble(), includeDecimals = false)

    fun formatCompactINR(amount: Double): String {
        val isNeg = amount < -0.0001
        val abs = kotlin.math.abs(amount)
        val body = when {
            abs >= 1_00_00_000.0 -> {
                val cr = abs / 1_00_00_000.0
                val rounded = kotlin.math.round(cr * 100.0) / 100.0
                "${formatIndianNumber(rounded, withDecimals = (kotlin.math.round(rounded * 100.0).toLong() % 100L) != 0L)} Cr"
            }
            abs >= 1_00_000.0 -> {
                val l = abs / 1_00_000.0
                val rounded = kotlin.math.round(l * 100.0) / 100.0
                "${formatIndianNumber(rounded, withDecimals = (kotlin.math.round(rounded * 100.0).toLong() % 100L) != 0L)} L"
            }
            else -> formatIndianNumber(kotlin.math.round(abs), withDecimals = false)
        }
        return if (isNeg) "-₹$body" else "₹$body"
    }

    fun formatIndianCount(count: Long): String = formatIndianNumber(count.toDouble(), withDecimals = false)
    fun formatIndianCount(count: Int): String = formatIndianNumber(count.toDouble(), withDecimals = false)
}

fun formatCurrency(amount: Double, includeDecimals: Boolean = false): String =
    CurrencyFormatter.format(amount, includeDecimals)

fun formatCurrency(amount: Int): String =
    CurrencyFormatter.format(amount.toDouble(), includeDecimals = false)

fun formatCurrencyExact(amount: Double): String =
    CurrencyFormatter.format(amount, includeDecimals = true)

fun formatINR(amount: Double): String = CurrencyFormatter.formatINR(amount)
fun formatINR(amount: Long): String = CurrencyFormatter.formatINR(amount)
fun formatINR(amount: Int): String = CurrencyFormatter.formatINR(amount)

object DateTimeUtils {
    fun formatDate(timestamp: Long): String = platformFormatDate(timestamp, "dd MMM yyyy")
    fun formatDashDate(timestamp: Long = currentEpochMillis()): String = platformFormatDate(timestamp, "dd-MMM-yyyy")
    fun formatFullDate(timestamp: Long = currentEpochMillis()): String = platformFormatDate(timestamp, "EEEE, dd MMMM yyyy")
    fun formatTime(timestamp: Long): String = platformFormatDate(timestamp, "hh:mm a")
    fun formatDateTime(timestamp: Long): String = platformFormatDate(timestamp, "dd MMM, hh:mm a")
    fun formatFullDateTime(timestamp: Long): String = platformFormatDate(timestamp, "dd MMM yyyy, hh:mm a")
    fun formatDayMonth(timestamp: Long): String = platformFormatDate(timestamp, "dd MMM")
    fun formatMonthShort(timestamp: Long): String = platformFormatDate(timestamp, "MMM")
    fun formatMonthYear(timestamp: Long): String = platformFormatDate(timestamp, "MMM yyyy")
    fun formatIsoDate(timestamp: Long): String = platformFormatDate(timestamp, "yyyy-MM-dd")
    fun formatIsoMonth(timestamp: Long): String = platformFormatDate(timestamp, "yyyy-MM")
    fun formatIsoUtc(timestamp: Long = currentEpochMillis()): String = platformFormatDate(timestamp, "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", utc = true)
    fun parseIsoDateToMillis(dateStr: String?): Long = platformParseIsoMillis(dateStr)
}

object PhoneSanitizer {
    val NON_DIGIT_REGEX = Regex("[^0-9]")
    val NON_PHONE_PLUS_REGEX = Regex("[^0-9+]")
    val SANITIZE_FILENAME_REGEX = Regex("[^a-zA-Z0-9_-]")
    val WHITESPACE_REGEX = Regex("\\s+")

    fun normalize(phone: String?): String {
        if (phone.isNullOrBlank()) return ""
        val digitsOnly = phone.filter { it.isDigit() }
        return if (digitsOnly.length > 10) digitsOnly.takeLast(10) else digitsOnly
    }
}

private val TECHNICAL_ERROR_MARKERS = listOf(
    "exception",
    "unable to resolve host",
    "failed to connect",
    "connection refused",
    "connectexception",
    "sockettimeout",
    "timeout",
    "unknownhost",
    "kotlinx.",
    "java.",
    "io.ktor",
    "retrofit",
    "okhttp",
    "json",
    "serialization",
    "unexpected token",
    "end of input",
    "nullpointer",
    "illegalstate",
    "sqlite",
    "http 4",
    "http 5",
    "status code",
    "eof",
    "ssl"
)

private val HTTP_CODE_SUFFIX_REGEX = Regex("\\s*\\((?:HTTP\\s*|Code\\s*)?\\d{3}\\)", RegexOption.IGNORE_CASE)
private val SERVER_5XX_REGEX = Regex("(?:HTTP\\s*|Code\\s*|returned\\s+|\\()5\\d{2}\\b", RegexOption.IGNORE_CASE)

fun humanizeUserError(rawMessage: String?, fallback: String): String {
    val cleaned = rawMessage?.trim().orEmpty()
    if (cleaned.isEmpty()) return fallback
    val lower = cleaned.lowercase()
    if (cleaned.length > 140 ||
        SERVER_5XX_REGEX.containsMatchIn(cleaned) ||
        TECHNICAL_ERROR_MARKERS.any { lower.contains(it) }
    ) {
        return fallback
    }
    return HTTP_CODE_SUFFIX_REGEX.replace(cleaned, "").trim().ifEmpty { fallback }
}
