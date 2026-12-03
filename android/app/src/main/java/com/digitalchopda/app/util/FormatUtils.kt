package com.digitalchopda.app.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CurrencyFormatter {
    private fun formatIndianNumber(absAmount: Double, withDecimals: Boolean): String {
        val raw = if (withDecimals) {
            String.format(Locale.US, "%.2f", absAmount)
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
            String.format(Locale.US, "%.2f", rounded)
        } else {
            kotlin.math.round(rounded).toLong().toString()
        }
    }

    fun format(amount: Int, includeDecimals: Boolean = false): String =
        format(amount.toDouble(), includeDecimals)

    fun format(amount: Long, includeDecimals: Boolean = false): String =
        format(amount.toDouble(), includeDecimals)

    fun formatBalance(balance: Double): String {
        val absAmount = kotlin.math.abs(balance)
        return format(absAmount, includeDecimals = false)
    }

    fun formatCurrency(amount: Double, includeDecimals: Boolean = false): String =
        format(amount, includeDecimals)

    fun formatCurrency(amount: Int): String =
        format(amount.toDouble(), includeDecimals = false)

    fun formatCurrencyExact(amount: Double): String =
        format(amount, includeDecimals = true)

    fun formatINR(amount: Double): String = format(amount, includeDecimals = false)
    fun formatINR(amount: Long): String = format(amount.toDouble(), includeDecimals = false)
    fun formatINR(amount: Int): String = format(amount.toDouble(), includeDecimals = false)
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
    private val inLocale = Locale("en", "IN")

    private val dateFormatter = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue() = SimpleDateFormat("dd MMM yyyy", inLocale)
    }
    private val dashDateFormatter = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue() = SimpleDateFormat("dd-MMM-yyyy", Locale.getDefault())
    }
    private val fullDateFormatter = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue() = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.getDefault())
    }
    private val timeFormatter = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue() = SimpleDateFormat("hh:mm a", inLocale)
    }
    private val dateTimeFormatter = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue() = SimpleDateFormat("dd MMM, hh:mm a", inLocale)
    }
    private val fullDateTimeFormatter = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue() = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    }
    private val dayMonthFormatter = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue() = SimpleDateFormat("dd MMM", Locale.getDefault())
    }
    private val monthShortFormatter = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue() = SimpleDateFormat("MMM", Locale.getDefault())
    }
    private val monthYearFormatter = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue() = SimpleDateFormat("MMM yyyy", Locale.getDefault())
    }
    private val isoDateFormatter = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue() = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    }
    private val isoMonthFormatter = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue() = SimpleDateFormat("yyyy-MM", Locale.getDefault())
    }
    private val isoUtcParser = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue() = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply {
            timeZone = java.util.TimeZone.getTimeZone("UTC")
        }
    }

    fun formatDate(timestamp: Long): String = dateFormatter.get()!!.format(Date(timestamp))
    fun formatDashDate(timestamp: Long = System.currentTimeMillis()): String = dashDateFormatter.get()!!.format(Date(timestamp))
    fun formatFullDate(timestamp: Long = System.currentTimeMillis()): String = fullDateFormatter.get()!!.format(Date(timestamp))
    fun formatTime(timestamp: Long): String = timeFormatter.get()!!.format(Date(timestamp))
    fun formatDateTime(timestamp: Long): String = dateTimeFormatter.get()!!.format(Date(timestamp))
    fun formatFullDateTime(timestamp: Long): String = fullDateTimeFormatter.get()!!.format(Date(timestamp))
    fun formatDayMonth(timestamp: Long): String = dayMonthFormatter.get()!!.format(Date(timestamp))
    fun formatMonthShort(timestamp: Long): String = monthShortFormatter.get()!!.format(Date(timestamp))
    fun formatMonthYear(timestamp: Long): String = monthYearFormatter.get()!!.format(Date(timestamp))
    fun formatIsoDate(timestamp: Long): String = isoDateFormatter.get()!!.format(Date(timestamp))
    fun formatIsoMonth(timestamp: Long): String = isoMonthFormatter.get()!!.format(Date(timestamp))

    private val sqlLocalParser = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue() = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
    }
    private val dateOnlyLocalParser = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue() = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    }

    fun parseIsoDateToMillis(dateStr: String?): Long {
        if (dateStr.isNullOrBlank()) return System.currentTimeMillis()
        val trimmed = dateStr.trim()
        // 1. Try java.time (API 26+) for full ISO-8601 with Z or +/-HH:mm offset
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            try {
                return java.time.OffsetDateTime.parse(trimmed).toInstant().toEpochMilli()
            } catch (_: Exception) {}
            try {
                return java.time.Instant.parse(trimmed).toEpochMilli()
            } catch (_: Exception) {}
        }
        // 2. Date-only string "yyyy-MM-dd" -> parse in local timezone (avoid UTC shift or currentTimeMillis fallback)
        if (trimmed.length == 10 && trimmed[4] == '-' && trimmed[7] == '-') {
            try {
                dateOnlyLocalParser.get()!!.parse(trimmed)?.time?.let { return it }
            } catch (_: Exception) {}
        }
        // 3. Space-separated SQL timestamp "yyyy-MM-dd HH:mm:ss"
        if (trimmed.length >= 19 && trimmed[10] == ' ') {
            try {
                sqlLocalParser.get()!!.parse(trimmed.substring(0, 19))?.time?.let { return it }
            } catch (_: Exception) {}
        }
        // 4. Fallback UTC parser for "yyyy-MM-dd'T'HH:mm:ss"
        return try {
            val clean = if (trimmed.length >= 19) trimmed.substring(0, 19) else trimmed
            isoUtcParser.get()!!.parse(clean)?.time ?: System.currentTimeMillis()
        } catch (_: Exception) {
            System.currentTimeMillis()
        }
    }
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
