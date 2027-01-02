package com.digitalchopda.shared.presentation.reports

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.digitalchopda.shared.ChopdaAppContainer
import com.digitalchopda.shared.currentEpochMillis
import com.digitalchopda.shared.network.ApiFinancialSummaryResponse
import com.digitalchopda.shared.network.ApiItemSalesRowDto
import com.digitalchopda.shared.network.ApiProfitLossExpenseRowDto
import com.digitalchopda.shared.network.ApiProfitLossResponse
import com.digitalchopda.shared.network.ApiPurchaseRegisterRowDto
import com.digitalchopda.shared.platformFormatDate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ReportsPeriodPreset(val label: String) {
    TODAY("Today"),
    WEEK("Week"),
    MONTH("Month"),
    YEAR("FY"),
    CUSTOM("Custom")
}

enum class ReportsBreakdownTab(val label: String) {
    SALES_STAFF("Sales Staff"),
    PURCHASES("Purchases"),
    EXPENSES("Expenses"),
    ITEMS("Items")
}

@Immutable
data class ReportsUiState(
    val selectedPreset: ReportsPeriodPreset = ReportsPeriodPreset.YEAR,
    val selectedTab: ReportsBreakdownTab = ReportsBreakdownTab.SALES_STAFF,
    val startDate: String = "",
    val endDate: String = "",
    val searchQuery: String = "",
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val isPlanLocked: Boolean = false,
    val totalSales: Double = 0.0,
    val totalCollected: Double = 0.0,
    val totalOutstanding: Double = 0.0,
    val invoiceCount: Int = 0,
    val avgTicket: Double = 0.0,
    val totalPurchases: Double = 0.0,
    val purchaseBillsCount: Int = 0,
    val purchasePayable: Double = 0.0,
    val totalOperatingExpenses: Double = 0.0,
    val expenseVoucherCount: Int = 0,
    val netProfit: Double = 0.0,
    val netMarginPercentage: Double = 0.0,
    val purchasesRows: List<ApiPurchaseRegisterRowDto> = emptyList(),
    val expenseRows: List<ApiProfitLossExpenseRowDto> = emptyList(),
    val itemRows: List<ApiItemSalesRowDto> = emptyList(),
    val totalItemsTaxable: Double = 0.0
)

private const val IST_OFFSET_MS = 19_800_000L // UTC+05:30
private const val ONE_DAY_MS = 86_400_000L

private fun formatIstIsoDate(epochMs: Long): String =
    platformFormatDate(epochMs + IST_OFFSET_MS, "yyyy-MM-dd", utc = true)

private fun isLeapYear(year: Int): Boolean =
    (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

private fun daysInMonth(year: Int, month: Int): Int = when (month) {
    1, 3, 5, 7, 8, 10, 12 -> 31
    4, 6, 9, 11 -> 30
    2 -> if (isLeapYear(year)) 29 else 28
    else -> 30
}

fun computeIstDateRange(preset: ReportsPeriodPreset, nowMs: Long = currentEpochMillis()): Pair<String, String> {
    val today = formatIstIsoDate(nowMs)
    val parts = today.split("-")
    val year = parts.getOrNull(0)?.toIntOrNull() ?: 2026
    val month = parts.getOrNull(1)?.toIntOrNull() ?: 1
    return when (preset) {
        ReportsPeriodPreset.TODAY -> today to today
        ReportsPeriodPreset.WEEK -> formatIstIsoDate(nowMs - 6L * ONE_DAY_MS) to today
        ReportsPeriodPreset.MONTH -> {
            val start = "$year-${month.toString().padStart(2, '0')}-01"
            val end = "$year-${month.toString().padStart(2, '0')}-${daysInMonth(year, month).toString().padStart(2, '0')}"
            start to end
        }
        ReportsPeriodPreset.YEAR -> {
            // Indian Financial Year: Apr 1 → Mar 31
            val fyStartYear = if (month >= 4) year else year - 1
            "$fyStartYear-04-01" to "${fyStartYear + 1}-03-31"
        }
        ReportsPeriodPreset.CUSTOM -> today to today
    }
}

class ReportsViewModel(
    private val container: ChopdaAppContainer
) : ViewModel() {

    private val initialRange = computeIstDateRange(ReportsPeriodPreset.YEAR)
    private val _uiState = MutableStateFlow(
        ReportsUiState(
            selectedPreset = ReportsPeriodPreset.YEAR,
            startDate = initialRange.first,
            endDate = initialRange.second
        )
    )
    val uiState: StateFlow<ReportsUiState> = _uiState.asStateFlow()

    init {
        loadReports()
    }

    fun selectPreset(preset: ReportsPeriodPreset) {
        if (preset == ReportsPeriodPreset.CUSTOM) return
        val range = computeIstDateRange(preset)
        _uiState.update {
            it.copy(
                selectedPreset = preset,
                startDate = range.first,
                endDate = range.second,
                errorMessage = null
            )
        }
        loadReports()
    }

    fun applyCustomRange(startDateIso: String, endDateIso: String) {
        if (startDateIso.isBlank() || endDateIso.isBlank()) return
        val (s, e) = if (startDateIso <= endDateIso) startDateIso to endDateIso else endDateIso to startDateIso
        _uiState.update {
            it.copy(
                selectedPreset = ReportsPeriodPreset.CUSTOM,
                startDate = s,
                endDate = e,
                errorMessage = null
            )
        }
        loadReports()
    }

    fun selectTab(tab: ReportsBreakdownTab) {
        _uiState.update { it.copy(selectedTab = tab, searchQuery = "") }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun loadReports() {
        val start = _uiState.value.startDate
        val end = _uiState.value.endDate
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, isPlanLocked = false) }
            try {
                coroutineScope {
                    val finDef = async { runCatching { container.apiService.getFinancialSummary(start, end) }.getOrNull() }
                    val pnlDef = async { runCatching { container.apiService.getProfitLoss(start, end) }.getOrNull() }
                    val itemsDef = async { runCatching { container.apiService.getItemSales(start, end) }.getOrNull() }
                    val purDef = async { runCatching { container.apiService.getPurchaseRegister(start, end) }.getOrNull() }

                    val finRes = finDef.await()
                    val pnlRes = pnlDef.await()
                    val itemsRes = itemsDef.await()
                    val purRes = purDef.await()

                    val any403 = listOfNotNull(finRes, pnlRes, itemsRes, purRes).any { it.code() == 403 || it.code() == 402 }
                    val finBody: ApiFinancialSummaryResponse? = finRes?.takeIf { it.isSuccessful }?.body()
                    val pnlBody: ApiProfitLossResponse? = pnlRes?.takeIf { it.isSuccessful }?.body()
                    val itemsBody = itemsRes?.takeIf { it.isSuccessful }?.body()
                    val purBody = purRes?.takeIf { it.isSuccessful }?.body()

                    if (finBody == null && pnlBody == null && itemsBody == null && purBody == null) {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                isPlanLocked = any403,
                                errorMessage = if (any403) {
                                    "Live analytics require an active Growth Pro or Enterprise plan."
                                } else {
                                    "Could not reach reports server. Check connection and tap refresh."
                                }
                            )
                        }
                        return@coroutineScope
                    }

                    val cust = finBody?.customerReceivable
                    val supp = finBody?.supplierPayable
                    val pnlSum = pnlBody?.summary
                    val expRows = pnlBody?.expenseBreakdown.orEmpty()
                    val itemList = itemsBody?.rows.orEmpty()
                    val purList = purBody?.purchases.orEmpty()

                    val periodSales = cust?.periodSales ?: pnlSum?.grossInvoiceValue ?: 0.0
                    val periodCollected = cust?.periodPaymentsIn ?: 0.0
                    val periodInvCount = cust?.periodInvoicesCount ?: 0
                    val netOutstanding = (periodSales - periodCollected).coerceAtLeast(0.0)
                    val avgTicket = if (periodInvCount > 0) periodSales / periodInvCount else 0.0
                    val totalExpVouchers = expRows.sumOf { it.voucherCount }

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isPlanLocked = false,
                            errorMessage = null,
                            totalSales = periodSales,
                            totalCollected = periodCollected,
                            totalOutstanding = netOutstanding,
                            invoiceCount = periodInvCount,
                            avgTicket = avgTicket,
                            totalPurchases = supp?.periodPurchases ?: purBody?.summary?.totalGrandAmount ?: 0.0,
                            purchaseBillsCount = supp?.periodBillsCount ?: purBody?.summary?.totalBills ?: 0,
                            purchasePayable = supp?.netPayable ?: purBody?.summary?.totalUnpaidAmount ?: 0.0,
                            totalOperatingExpenses = pnlSum?.totalOperatingExpenses ?: expRows.sumOf { r -> r.amount },
                            expenseVoucherCount = totalExpVouchers,
                            netProfit = pnlSum?.netProfit ?: 0.0,
                            netMarginPercentage = pnlSum?.netMarginPercentage ?: 0.0,
                            purchasesRows = purList,
                            expenseRows = expRows,
                            itemRows = itemList,
                            totalItemsTaxable = itemsBody?.summary?.totalTaxableSales ?: itemList.sumOf { r -> r.taxableSales }
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Could not load reports. Please try again."
                    )
                }
            }
        }
    }
}
