package com.digitalchopda.shared.core.network

/**
 * Sovereign GST & PAN statutory parsing utilities (KMP).
 */
object GstUtils {
    val GST_STATE_CODES: Map<String, String> = mapOf(
        "01" to "Jammu and Kashmir", "02" to "Himachal Pradesh", "03" to "Punjab", "04" to "Chandigarh",
        "05" to "Uttarakhand", "06" to "Haryana", "07" to "Delhi", "08" to "Rajasthan",
        "09" to "Uttar Pradesh", "10" to "Bihar", "11" to "Sikkim", "12" to "Arunachal Pradesh",
        "13" to "Nagaland", "14" to "Manipur", "15" to "Mizoram", "16" to "Tripura",
        "17" to "Meghalaya", "18" to "Assam", "19" to "West Bengal", "20" to "Jharkhand",
        "21" to "Odisha", "22" to "Chhattisgarh", "23" to "Madhya Pradesh", "24" to "Gujarat",
        "25" to "Daman and Diu", "26" to "Dadra and Nagar Haveli", "27" to "Maharashtra",
        "28" to "Andhra Pradesh (Old)", "29" to "Karnataka", "30" to "Goa", "31" to "Lakshadweep",
        "32" to "Kerala", "33" to "Tamil Nadu", "34" to "Puducherry",
        "35" to "Andaman and Nicobar Islands", "36" to "Telangana", "37" to "Andhra Pradesh",
        "38" to "Ladakh", "97" to "Other Territory"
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

    fun getStateByCode(code: String): String? = GST_STATE_CODES[code.trim()]

    fun getStateFromGstin(gstin: String): String? {
        val clean = gstin.trim().uppercase()
        if (clean.length >= 2) {
            return GST_STATE_CODES[clean.take(2)]
        }
        return null
    }

    fun resolveStateCode(gstin: String?, stateName: String?): String? {
        val cleanGstin = gstin?.trim()?.uppercase()
        if (!cleanGstin.isNullOrBlank() && cleanGstin.length >= 2) {
            val prefix = cleanGstin.take(2)
            if (GST_STATE_CODES.containsKey(prefix)) return prefix
        }
        val cleanState = stateName?.trim()
        if (!cleanState.isNullOrBlank()) {
            val numericPrefix = cleanState.take(2)
            if (numericPrefix.all { it.isDigit() } && GST_STATE_CODES.containsKey(numericPrefix)) {
                return numericPrefix
            }
            STATE_ALIASES[cleanState.lowercase()]?.let { return it }
            GST_STATE_CODES.entries.firstOrNull { (_, name) ->
                name.equals(cleanState, ignoreCase = true) ||
                    cleanState.contains(name, ignoreCase = true)
            }?.let { return it.key }
        }
        return null
    }

    private val PAN_REGEX = Regex("^[A-Z]{5}[0-9]{4}[A-Z]{1}$")
    private val GSTIN_REGEX = Regex("^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z]{1}[1-9A-Z]{1}Z[0-9A-Z]{1}$")

    fun extractPanFromGstin(gstin: String): String? {
        val clean = gstin.trim().uppercase()
        if (clean.length >= 12) {
            val panCandidate = clean.substring(2, 12)
            if (panCandidate.matches(PAN_REGEX)) {
                return panCandidate
            }
        }
        return null
    }

    private const val GSTIN_CHARSET = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ"

    fun computeGstinCheckDigit(first14: String): Char {
        var factor = 2
        var sum = 0
        for (i in first14.length - 1 downTo 0) {
            val codePoint = GSTIN_CHARSET.indexOf(first14[i])
            if (codePoint < 0) return ' '
            var addend = factor * codePoint
            factor = if (factor == 2) 1 else 2
            addend = (addend / 36) + (addend % 36)
            sum += addend
        }
        val checkCodePoint = (36 - (sum % 36)) % 36
        return GSTIN_CHARSET[checkCodePoint]
    }

    fun isValidGstin(gstin: String): Boolean {
        val clean = gstin.trim().uppercase()
        if (clean.length != 15 || !clean.matches(GSTIN_REGEX)) return false
        return GST_STATE_CODES.containsKey(clean.take(2))
    }

    fun hasValidGstinChecksum(gstin: String): Boolean {
        val clean = gstin.trim().uppercase()
        if (!isValidGstin(clean)) return false
        return computeGstinCheckDigit(clean.substring(0, 14)) == clean[14]
    }
}
