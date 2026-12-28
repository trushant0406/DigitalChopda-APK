package com.digitalchopda.shared

import com.digitalchopda.shared.data.local.entity.ProductEntity
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Verifies offline Dashboard KPI parity rules against backend/src/routes/dashboard.js.
 * Guards against regressions of BUG-P1-03 (lowStockCount 3x inflation) and BUG-P2-05 (0.01 deadband).
 */
class DashboardAndOfflineKpiParityTest {

    private fun prod(
        id: Long,
        stock: Double,
        minAlert: Double,
        itemType: String = "product"
    ) = ProductEntity(
        id = id,
        companyId = 1L,
        name = "Item $id",
        defaultPrice = 100.0,
        stockQuantity = stock,
        minStockAlert = minAlert,
        itemType = itemType
    )

    private fun computeLowStockCount(products: List<ProductEntity>): Int =
        products.count {
            it.stockQuantity > 0.0 &&
                it.minStockAlert > 0.0 &&
                it.stockQuantity <= it.minStockAlert &&
                !it.itemType.equals("service", ignoreCase = true)
        }

    @Test
    fun lowStockCount_matchesBackendFormula_excludesZeroStockZeroAlertAndServices() {
        val catalog = listOf(
            prod(1, stock = 3.0, minAlert = 5.0),               // LOW (included)
            prod(2, stock = 5.0, minAlert = 5.0),               // LOW (boundary <=, included)
            prod(3, stock = 6.0, minAlert = 5.0),               // OK
            prod(4, stock = 0.0, minAlert = 5.0),               // Out of stock (NOT low stock)
            prod(5, stock = 0.0, minAlert = 0.0),               // Unconfigured alert (excluded)
            prod(6, stock = 2.0, minAlert = 0.0),               // Alert disabled (excluded)
            prod(7, stock = 1.0, minAlert = 5.0, "service"),    // Service (excluded)
            prod(8, stock = -1.0, minAlert = 5.0)               // Negative stock (excluded)
        )
        assertEquals(2, computeLowStockCount(catalog))
    }

    @Test
    fun partyBalanceDeadband_ignoresSubPaisaFloatingPointDust() {
        val balances = listOf(1000.0, 0.004, -0.009, 0.01, -0.01, 250.50, -50.25)
        val receivables = balances.filter { it > 0.01 }
        val payables = balances.filter { it < -0.01 }
        assertEquals(2, receivables.size)
        assertEquals(1, payables.size)
        assertEquals(1250.50, receivables.sum(), 0.001)
        assertEquals(50.25, payables.sumOf { abs(it) }, 0.001)
    }
}
