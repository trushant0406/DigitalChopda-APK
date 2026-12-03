package com.digitalchopda.app.core.document

import com.digitalchopda.app.domain.model.LineItem
import com.digitalchopda.app.domain.model.Product
import com.google.gson.Gson

object DocumentItemParser {

    private val gson = Gson()
    private val QTY_REGEX = Regex("""\((?:x\s*(\d+(?:\.\d+)?)|(\d+(?:\.\d+)?)\s*(?:pcs|units?|items?)?)(?:\s*@\s*₹?\s*([0-9.,]+))?(?:\s*\|\s*([0-9.]+)%?)?\)""", RegexOption.IGNORE_CASE)
    private val TRAILING_PARENS_REGEX = Regex("""\(.*?\)""")

    fun toJson(items: List<LineItem>): String {
        return try {
            gson.toJson(items)
        } catch (e: Exception) {
            ""
        }
    }

    fun parseLineItems(
        itemsJson: String?,
        itemsSummary: String? = null,
        defaultSubtotal: Double = 0.0,
        catalogProducts: List<Product> = emptyList()
    ): List<LineItem> {
        // 1. Try structured JSON first
        if (!itemsJson.isNullOrBlank()) {
            try {
                val parsed: Array<LineItem>? = gson.fromJson(itemsJson, Array<LineItem>::class.java)
                if (!parsed.isNullOrEmpty() && parsed.any { it.title.isNotBlank() }) {
                    return parsed.filter { it.title.isNotBlank() || it.quantity > 0 }.mapIndexed { index, item ->
                        val safeTitle = if (item.title.isBlank()) "Item ${index + 1}" else item.title
                        item.copy(
                            itemId = if (item.itemId > 0L) item.itemId else (index + 1).toLong(),
                            title = safeTitle
                        )
                    }
                }
            } catch (_: Exception) {}

            try {
                val jsonArray = com.google.gson.JsonParser.parseString(itemsJson).asJsonArray
                val itemsList = mutableListOf<LineItem>()
                for (i in 0 until jsonArray.size()) {
                    val obj = jsonArray.get(i).asJsonObject
                    val name = when {
                        obj.has("title") && !obj.get("title").isJsonNull -> obj.get("title").asString
                        obj.has("product_name") && !obj.get("product_name").isJsonNull -> obj.get("product_name").asString
                        obj.has("name") && !obj.get("name").isJsonNull -> obj.get("name").asString
                        else -> "Item ${i + 1}"
                    }
                    val price = when {
                        obj.has("unitPrice") && !obj.get("unitPrice").isJsonNull -> obj.get("unitPrice").asDouble
                        obj.has("unit_price") && !obj.get("unit_price").isJsonNull -> obj.get("unit_price").asDouble
                        obj.has("price") && !obj.get("price").isJsonNull -> obj.get("price").asDouble
                        else -> 0.0
                    }
                    val qty = when {
                        obj.has("quantity") && !obj.get("quantity").isJsonNull -> obj.get("quantity").asDouble.coerceAtLeast(0.001)
                        obj.has("qty") && !obj.get("qty").isJsonNull -> obj.get("qty").asDouble.coerceAtLeast(0.001)
                        else -> 1.0
                    }
                    val gst = when {
                        obj.has("gstRatePercent") && !obj.get("gstRatePercent").isJsonNull -> obj.get("gstRatePercent").asDouble
                        obj.has("gst_rate") && !obj.get("gst_rate").isJsonNull -> obj.get("gst_rate").asDouble
                        obj.has("gstRate") && !obj.get("gstRate").isJsonNull -> obj.get("gstRate").asDouble
                        else -> 18.0
                    }
                    val isTaxInc = when {
                        obj.has("isTaxIncluded") && !obj.get("isTaxIncluded").isJsonNull -> obj.get("isTaxIncluded").asBoolean
                        obj.has("is_tax_included") && !obj.get("is_tax_included").isJsonNull -> obj.get("is_tax_included").asBoolean
                        else -> false
                    }
                    val discPct = when {
                        obj.has("discountPercent") && !obj.get("discountPercent").isJsonNull -> obj.get("discountPercent").asDouble
                        obj.has("discount_percent") && !obj.get("discount_percent").isJsonNull -> obj.get("discount_percent").asDouble
                        else -> 0.0
                    }
                    val discAmt = when {
                        obj.has("discountAmount") && !obj.get("discountAmount").isJsonNull -> obj.get("discountAmount").asDouble
                        obj.has("discount_amount") && !obj.get("discount_amount").isJsonNull -> obj.get("discount_amount").asDouble
                        else -> 0.0
                    }
                    val unitStr = when {
                        obj.has("unit") && !obj.get("unit").isJsonNull -> obj.get("unit").asString.ifBlank { "PCS" }
                        else -> "PCS"
                    }
                    val itemIdVal = when {
                        obj.has("itemId") && !obj.get("itemId").isJsonNull -> obj.get("itemId").asLong
                        obj.has("item_id") && !obj.get("item_id").isJsonNull -> obj.get("item_id").asLong
                        obj.has("id") && !obj.get("id").isJsonNull -> obj.get("id").asLong
                        else -> (i + 1).toLong()
                    }
                    itemsList.add(
                        LineItem(
                            itemId = if (itemIdVal > 0L) itemIdVal else (i + 1).toLong(),
                            title = name,
                            unitPrice = price,
                            quantity = qty,
                            gstRatePercent = gst,
                            isTaxIncluded = isTaxInc,
                            discountPercent = discPct,
                            discountAmount = discAmt,
                            unit = unitStr
                        )
                    )
                }
                if (itemsList.isNotEmpty()) {
                    return itemsList
                }
            } catch (_: Exception) {}
        }

        // 2. Fallback to parsing legacy human-readable itemsSummary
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
        if (tokens.isEmpty()) {
            return emptyList()
        }

        // Regex patterns to match: "Item Title (x2)", "Item Title (x1.25 @ ₹1,850)", "Item Title (2 PCS)"
        val matchRegex = QTY_REGEX

        val rawItems = tokens.mapIndexed { index, token ->
            var title = token
            var quantity = 1.0
            var unitPrice = 0.0
            var gstRate = 18.0

            val match = matchRegex.find(token)
            if (match != null) {
                title = token.substring(0, match.range.first).trim()
                val q1 = match.groupValues[1]
                val q2 = match.groupValues[2]
                val q = (q1.ifBlank { q2 }).toDoubleOrNull() ?: 1.0
                quantity = q.coerceAtLeast(0.001)

                val priceStr = match.groupValues[3].replace(",", "")
                if (priceStr.isNotBlank()) {
                    unitPrice = priceStr.toDoubleOrNull() ?: 0.0
                }

                val gstStr = match.groupValues[4]
                if (gstStr.isNotBlank()) {
                    gstRate = gstStr.toDoubleOrNull() ?: 18.0
                }
            } else {
                // If parentheses without standard match, remove trailing parens for clean title
                title = token.replace(TRAILING_PARENS_REGEX, "").trim()
            }

            // If unit price not in string, attempt catalog lookup
            if (unitPrice == 0.0 && catalogProducts.isNotEmpty()) {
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

        // 3. If unit prices could not be resolved from catalog, derive from defaultSubtotal
        val totalExplicitSubtotal = rawItems.sumOf { it.unitPrice * it.quantity }
        if (totalExplicitSubtotal == 0.0 && defaultSubtotal > 0.0) {
            val totalQty = rawItems.sumOf { it.quantity }.coerceAtLeast(1.0)
            val avgPrice = defaultSubtotal / totalQty
            return rawItems.map { it.copy(unitPrice = avgPrice) }
        }

        return rawItems
    }
}
