package com.digitalchopda.shared.core.document

import com.digitalchopda.shared.domain.model.LineItem
import com.digitalchopda.shared.domain.model.Product
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull

object DocumentItemParser {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        isLenient = true
    }

    private val QTY_REGEX = Regex(
        """\((?:x\s*(\d+(?:\.\d+)?)|(\d+(?:\.\d+)?)\s*(?:pcs|units?|items?)?)(?:\s*@\s*₹?\s*([0-9.,]+))?(?:\s*\|\s*([0-9.]+)%?)?\)""",
        RegexOption.IGNORE_CASE
    )
    private val TRAILING_PARENS_REGEX = Regex("""\(.*?\)""")
    private val INLINE_QTY_REGEX = Regex("""\s*[×x]\s*(\d+(?:\.\d+)?)\s*$""", RegexOption.IGNORE_CASE)

    fun toJson(items: List<LineItem>): String {
        return try {
            json.encodeToString(items)
        } catch (_: Exception) {
            ""
        }
    }

    private fun JsonObject.str(vararg keys: String): String? =
        keys.firstNotNullOfOrNull { k ->
            this[k]?.let { el ->
                runCatching { el.jsonPrimitive.content }.getOrNull()?.takeIf { it != "null" }
            }
        }

    private fun JsonObject.dbl(vararg keys: String): Double? =
        keys.firstNotNullOfOrNull { k ->
            this[k]?.let { el -> runCatching { el.jsonPrimitive.doubleOrNull }.getOrNull() }
        }

    private fun JsonObject.lng(vararg keys: String): Long? =
        keys.firstNotNullOfOrNull { k ->
            this[k]?.let { el -> runCatching { el.jsonPrimitive.longOrNull }.getOrNull() }
        }

    private fun JsonObject.bool(vararg keys: String): Boolean? =
        keys.firstNotNullOfOrNull { k ->
            this[k]?.let { el -> runCatching { el.jsonPrimitive.booleanOrNull }.getOrNull() }
        }

    fun parseLineItems(
        itemsJson: String?,
        itemsSummary: String? = null,
        defaultSubtotal: Double = 0.0,
        catalogProducts: List<Product> = emptyList(),
        allowCatalogFallback: Boolean = true
    ): List<LineItem> {
        if (!itemsJson.isNullOrBlank()) {
            runCatching {
                val parsed = json.decodeFromString<List<LineItem>>(itemsJson)
                if (parsed.isNotEmpty() && parsed.any { it.title.isNotBlank() }) {
                    return parsed.filter { it.title.isNotBlank() || it.quantity > 0 }.mapIndexed { index, item ->
                        val safeTitle = if (item.title.isBlank()) "Item ${index + 1}" else item.title
                        item.copy(
                            itemId = if (item.itemId > 0L) item.itemId else (index + 1).toLong(),
                            title = safeTitle
                        )
                    }
                }
            }

            runCatching {
                val element = json.parseToJsonElement(itemsJson)
                if (element is JsonArray) {
                    val itemsList = mutableListOf<LineItem>()
                    element.forEachIndexed { i, child ->
                        val obj = child as? JsonObject ?: return@forEachIndexed
                        val name = obj.str("title", "product_name", "name") ?: "Item ${i + 1}"
                        val price = obj.dbl("unitPrice", "unit_price", "price") ?: 0.0
                        val qty = (obj.dbl("quantity", "qty") ?: 1.0).coerceAtLeast(0.001)
                        val gst = obj.dbl("gstRatePercent", "gst_rate", "gstRate") ?: 0.0
                        val isTaxInc = obj.bool("isTaxIncluded", "is_tax_included") ?: false
                        val discPct = obj.dbl("discountPercent", "discount_percent") ?: 0.0
                        val discAmt = obj.dbl("discountAmount", "discount_amount") ?: 0.0
                        val unitStr = obj.str("unit")?.ifBlank { "PCS" } ?: "PCS"
                        val skuStr = obj.str("hsnCode", "hsn_code", "sku").orEmpty()
                        val itemIdVal = obj.lng("itemId", "item_id", "id") ?: (i + 1).toLong()
                        val prodIdVal = obj.lng("productId", "product_id")
                        val batchIdVal = obj.lng("batchId", "batch_id")
                        itemsList.add(
                            LineItem(
                                itemId = if (itemIdVal > 0L) itemIdVal else (i + 1).toLong(),
                                sku = skuStr,
                                title = name,
                                unitPrice = price,
                                quantity = qty,
                                gstRatePercent = gst,
                                isTaxIncluded = isTaxInc,
                                discountPercent = discPct,
                                discountAmount = discAmt,
                                unit = unitStr,
                                productId = prodIdVal,
                                batchId = batchIdVal
                            )
                        )
                    }
                    if (itemsList.isNotEmpty()) return itemsList
                }
            }
        }

        if (itemsSummary.isNullOrBlank()) {
            return if (defaultSubtotal > 0.0) {
                listOf(
                    LineItem(
                        title = "Invoice Goods / Services",
                        unitPrice = defaultSubtotal,
                        quantity = 1.0,
                        gstRatePercent = 18.0
                    )
                )
            } else {
                emptyList()
            }
        }

        val tokens = itemsSummary.split(",").map { it.trim() }.filter { it.isNotBlank() }
        if (tokens.isEmpty()) return emptyList()

        val rawItems = tokens.mapIndexed { index, token ->
            var title = token
            var quantity = 1.0
            var unitPrice = 0.0
            var gstRate = 0.0

            val match = QTY_REGEX.find(token)
            if (match != null) {
                title = token.substring(0, match.range.first).trim()
                val q1 = match.groupValues[1]
                val q2 = match.groupValues[2]
                quantity = ((q1.ifBlank { q2 }).toDoubleOrNull() ?: 1.0).coerceAtLeast(0.001)
                val priceStr = match.groupValues[3].replace(",", "")
                if (priceStr.isNotBlank()) {
                    unitPrice = priceStr.toDoubleOrNull() ?: 0.0
                }
                val gstStr = match.groupValues[4]
                if (gstStr.isNotBlank()) {
                    gstRate = gstStr.toDoubleOrNull() ?: 0.0
                }
            } else {
                val inlineMatch = INLINE_QTY_REGEX.find(token)
                if (inlineMatch != null) {
                    title = token.substring(0, inlineMatch.range.first).trim()
                    quantity = (inlineMatch.groupValues[1].toDoubleOrNull() ?: 1.0).coerceAtLeast(0.001)
                } else {
                    title = token.replace(TRAILING_PARENS_REGEX, "").trim()
                }
            }

            if (allowCatalogFallback && unitPrice == 0.0 && catalogProducts.isNotEmpty()) {
                val matchedProduct = catalogProducts.firstOrNull {
                    it.name.equals(title, ignoreCase = true) || title.contains(it.name, ignoreCase = true)
                }
                if (matchedProduct != null) {
                    unitPrice = matchedProduct.defaultPrice
                    gstRate = matchedProduct.gstRate
                }
            }

            LineItem(
                itemId = (index + 1).toLong(),
                sku = "",
                title = title.ifBlank { "Item ${index + 1}" },
                unitPrice = unitPrice,
                quantity = quantity,
                gstRatePercent = gstRate
            )
        }

        val totalExplicitSubtotal = rawItems.sumOf { it.unitPrice * it.quantity }
        if (totalExplicitSubtotal == 0.0 && defaultSubtotal > 0.0) {
            val totalQty = rawItems.sumOf { it.quantity }.coerceAtLeast(1.0)
            val avgPrice = defaultSubtotal / totalQty
            return rawItems.map { it.copy(unitPrice = avgPrice) }
        }

        return rawItems
    }
}

object PdfCacheUtils {
    private val INVALID_FILENAME_REGEX = Regex("[^a-zA-Z0-9._-]")
    fun sanitizeFilename(raw: String): String =
        raw.replace(INVALID_FILENAME_REGEX, "_").ifBlank { "doc" }
}
