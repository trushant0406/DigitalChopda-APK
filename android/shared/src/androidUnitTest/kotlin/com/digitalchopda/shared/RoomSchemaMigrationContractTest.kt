package com.digitalchopda.shared

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Pure-JVM Room schema migration contract test (no emulator required).
 * Reads exported Room schema JSONs (36.json, 37.json, 38.json) and verifies exact
 * table/column deltas — would have immediately caught BUG-P0-01 (delivery_challans mismatch).
 */
class RoomSchemaMigrationContractTest {

    private fun loadTableColumns(version: Int): Map<String, Set<String>> {
        val candidates = listOf(
            File("schemas/com.digitalchopda.shared.data.local.database.ChopdaDatabase/$version.json"),
            File("shared/schemas/com.digitalchopda.shared.data.local.database.ChopdaDatabase/$version.json")
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("Room schema JSON for v$version not found in: ${candidates.map { it.absolutePath }}")
        val root = Json.parseToJsonElement(file.readText()).jsonObject
        val db = root["database"]!!.jsonObject
        assertEquals(version, db["version"]!!.jsonPrimitive.content.toInt())
        return db["entities"]!!.jsonArray.associate { entity ->
            val obj = entity.jsonObject
            val tableName = obj["tableName"]!!.jsonPrimitive.content
            val cols = obj["fields"]!!.jsonArray.map { it.jsonObject["columnName"]!!.jsonPrimitive.content }.toSet()
            tableName to cols
        }
    }

    @Test
    fun migration36To37_keepsDeliveryChallansUnchangedAndAltersPurchasesOnly() {
        val v36 = loadTableColumns(36)
        val v37 = loadTableColumns(37)

        assertEquals(v36["delivery_challans"], v37["delivery_challans"])
        assertEquals(17, v37["delivery_challans"]!!.size)

        val purchasesAdded = v37["purchases"]!! - v36["purchases"]!!
        assertEquals(setOf("supplierState", "supplierGstin", "treasuryAccountId"), purchasesAdded)

        val purchaseItemsAdded = v37["purchase_items"]!! - v36["purchase_items"]!!
        assertEquals(setOf("productId"), purchaseItemsAdded)
    }

    @Test
    fun migration37To38_addsCompanySuspendedAndCreditNoteDiscountColumns() {
        val v37 = loadTableColumns(37)
        val v38 = loadTableColumns(38)

        val companiesAdded = v38["companies"]!! - v37["companies"]!!
        assertEquals(setOf("isSuspended"), companiesAdded)

        val creditNotesAdded = v38["credit_notes"]!! - v37["credit_notes"]!!
        assertEquals(
            setOf("discountType", "discountMode", "discountValue", "discountAmount", "isDiscountBeforeTax"),
            creditNotesAdded
        )
        assertTrue(v38["credit_notes"]!!.size == 26)
    }

    @Test
    fun exportedSchemasExistContiguouslyFor36Through38() {
        assertEquals(27, loadTableColumns(36).size)
        assertEquals(27, loadTableColumns(37).size)
        assertEquals(27, loadTableColumns(38).size)
    }
}
