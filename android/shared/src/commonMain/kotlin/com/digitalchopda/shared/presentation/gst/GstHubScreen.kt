package com.digitalchopda.shared.presentation.gst

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FindInPage
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalchopda.shared.LocalChopdaContainer
import com.digitalchopda.shared.core.designsystem.BorderStrokeDark
import com.digitalchopda.shared.core.designsystem.BorderStrokeLight
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.ChopdaCard
import com.digitalchopda.shared.core.designsystem.ChopdaModalDialog
import com.digitalchopda.shared.core.designsystem.ChopdaPrimaryButton
import com.digitalchopda.shared.core.designsystem.DarkNavy
import com.digitalchopda.shared.core.designsystem.DeepObsidianCanvas
import com.digitalchopda.shared.core.designsystem.ElevatedSlate
import com.digitalchopda.shared.core.designsystem.EmeraldJama
import com.digitalchopda.shared.core.designsystem.EmeraldJamaBg
import com.digitalchopda.shared.core.designsystem.EmeraldJamaBorder
import com.digitalchopda.shared.core.designsystem.MidnightCardSurface
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextSubtle
import com.digitalchopda.shared.core.designsystem.TextWhite
import com.digitalchopda.shared.core.designsystem.WarningAmber
import com.digitalchopda.shared.core.document.ReportExportHelper
import com.digitalchopda.shared.core.localization.AppStrings
import com.digitalchopda.shared.core.localization.LocalAppStrings
import com.digitalchopda.shared.core.network.SyncCoordinator
import com.digitalchopda.shared.currentEpochMillis
import com.digitalchopda.shared.network.ApiHsnSearchItemDto
import com.digitalchopda.shared.network.ApiPreFilingAnomalyDto
import com.digitalchopda.shared.network.ApiShareCaReportRequest
import com.digitalchopda.shared.network.extractApiError
import com.digitalchopda.shared.platformFormatDate
import com.digitalchopda.shared.platformFormatDecimal
import com.digitalchopda.shared.platformMonthWindow
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch

internal enum class ReportSectionGroup(val title: String) {
    FINANCIAL("Financial Reports"),
    GST("GST & Compliance"),
    SALES("Sales"),
    PARTIES("Receivables & Parties"),
    PURCHASES_INVENTORY("Purchases & Inventory")
}

internal fun ReportSectionGroup.localizedTitle(strings: AppStrings): String = when (this) {
    ReportSectionGroup.FINANCIAL -> strings.reportGroupFinancial
    ReportSectionGroup.GST -> strings.reportGroupGst
    ReportSectionGroup.SALES -> strings.reportGroupSales
    ReportSectionGroup.PARTIES -> strings.reportGroupParties
    ReportSectionGroup.PURCHASES_INVENTORY -> strings.reportGroupPurchasesInventory
}

internal enum class ReportDateMode {
    PERIOD,         // FY + Q1/Q2/Q3/Q4 + Month + Custom range
    AS_OF_DATE,     // Point-in-time aging / receivables / payables as-of date
    LIVE_SNAPSHOT   // Current real-time stock snapshot
}

internal enum class PartyFilterMode {
    NONE,
    CUSTOMER,
    SUPPLIER,
    PARTY_TYPE_TOGGLE
}

internal enum class ReportPeriodPreset(val label: String) {
    CURRENT_MONTH("Current Month"),
    LAST_MONTH("Last Month"),
    Q1("Q1"),
    Q2("Q2"),
    Q3("Q3"),
    Q4("Q4"),
    FULL_FY("Full FY"),
    CUSTOM("Custom")
}

internal data class ReportSortFieldOption(
    val key: String,
    val label: String
)

internal data class ReportCatalogEntry(
    val id: String,
    val title: String,
    val subtitle: String,
    val group: ReportSectionGroup,
    val supportsPdf: Boolean,
    val exportFormat: String,
    val exportMime: String,
    val exportExtension: String,
    val dateMode: ReportDateMode = ReportDateMode.PERIOD,
    val partyFilterMode: PartyFilterMode = PartyFilterMode.NONE,
    val supportsNoteTypeFilter: Boolean = false,
    val supportsQuoteStatusFilter: Boolean = false,
    val supportsStockStatusFilter: Boolean = false,
    val sortOptions: List<ReportSortFieldOption> = emptyList()
)

internal data class ActiveReportFilterConfig(
    val fromDate: String = "",
    val toDate: String = "",
    val asOfDate: String = "",
    val periodLabel: String = "",
    val fy: String = AVAILABLE_FINANCIAL_YEARS.first(),
    val preset: ReportPeriodPreset = ReportPeriodPreset.CURRENT_MONTH,
    val contactId: Long? = null,
    val contactName: String = "",
    val partyTypeOverride: String? = null,
    val nonZeroOnly: Boolean = false,
    val noteType: String = "all",
    val status: String = "all",
    val stockStatus: String = "ALL",
    val sortBy: String = "",
    val sortDir: String = "desc"
)

internal object ReportFilterSessionStore {
    private val map = mutableMapOf<Pair<Long, String>, ActiveReportFilterConfig>()
    var activeCompanyId: Long = 0L

    fun put(reportId: String, config: ActiveReportFilterConfig, companyId: Long = activeCompanyId) {
        map[companyId to reportId] = config
    }

    fun get(reportId: String, companyId: Long = activeCompanyId): ActiveReportFilterConfig? =
        map[companyId to reportId]

    fun clear() {
        map.clear()
    }
}

internal fun computeAvailableFinancialYears(nowMs: Long = currentEpochMillis()): List<String> {
    val iso = platformFormatDate(nowMs, "yyyy-MM-dd")
    val year = iso.substringBefore("-").toIntOrNull() ?: 2026
    val month = iso.substringAfter("-").substringBefore("-").toIntOrNull() ?: 4
    val startYear = if (month >= 4) year else year - 1
    return (0..2).map { offset ->
        val sy = startYear - offset
        val eyShort = (sy + 1) % 100
        "$sy-${eyShort.toString().padStart(2, '0')}"
    }
}

internal val AVAILABLE_FINANCIAL_YEARS: List<String>
    get() = computeAvailableFinancialYears()

private val SALES_SORT_OPTIONS = listOf(
    ReportSortFieldOption("invoiceDate", "Date"),
    ReportSortFieldOption("grandTotal", "Amount"),
    ReportSortFieldOption("customerName", "Customer")
)

private val PURCHASE_SORT_OPTIONS = listOf(
    ReportSortFieldOption("purchaseDate", "Date"),
    ReportSortFieldOption("totalAmount", "Amount"),
    ReportSortFieldOption("supplierName", "Supplier")
)

private val PARTY_BALANCE_SORT_OPTIONS = listOf(
    ReportSortFieldOption("netBalance", "Net Balance"),
    ReportSortFieldOption("name", "Party Name"),
    ReportSortFieldOption("bucket90Plus", "90+ Overdue")
)

internal val MASTER_REPORT_CATALOG: List<ReportCatalogEntry> = listOf(
    // Financial Reports
    ReportCatalogEntry("profit_and_loss", "Profit and Loss", "Net revenue, COGS & operating expenses", ReportSectionGroup.FINANCIAL, true, "xlsx", ReportExportHelper.MIME_EXCEL, "xlsx"),
    ReportCatalogEntry("cashflow", "Cash Flow Statement", "Money in & out across Cash, UPI & Bank", ReportSectionGroup.FINANCIAL, true, "xlsx", ReportExportHelper.MIME_EXCEL, "xlsx"),
    ReportCatalogEntry("rokad_day_book", "Rokad / Day Book", "Daily chronological vouchers & closing balance", ReportSectionGroup.FINANCIAL, true, "xlsx", ReportExportHelper.MIME_EXCEL, "xlsx"),
    ReportCatalogEntry("bill_wise_pnl", "Bill-Wise Margin & P&L", "Gross profit & margin % on every bill", ReportSectionGroup.FINANCIAL, true, "xlsx", ReportExportHelper.MIME_EXCEL, "xlsx", sortOptions = listOf(ReportSortFieldOption("invoiceDate", "Date"), ReportSortFieldOption("grossProfit", "Profit"), ReportSortFieldOption("marginPercentage", "Margin %"))),

    // GST & Compliance
    ReportCatalogEntry("gstr1", "GSTR-1 Outward Supplies", "B2B, B2C, HSN & Credit Notes summary", ReportSectionGroup.GST, true, "xlsx", ReportExportHelper.MIME_EXCEL, "xlsx"),
    ReportCatalogEntry("gstr2", "GSTR-2 Inward ITC", "Eligible purchase tax credits", ReportSectionGroup.GST, true, "xlsx", ReportExportHelper.MIME_EXCEL, "xlsx"),
    ReportCatalogEntry("gstr3b", "GSTR-3B Monthly Summary", "Tax liability & ITC Rule 88A offset", ReportSectionGroup.GST, true, "xlsx", ReportExportHelper.MIME_EXCEL, "xlsx"),
    ReportCatalogEntry("hsn", "HSN / SAC Tax Summary", "Table 12 quantity & tax breakdown", ReportSectionGroup.GST, true, "xlsx", ReportExportHelper.MIME_EXCEL, "xlsx", sortOptions = listOf(ReportSortFieldOption("taxableValue", "Taxable"), ReportSortFieldOption("totalQty", "Qty"), ReportSortFieldOption("hsn", "HSN Code"))),
    ReportCatalogEntry("slab_summary", "GST Rate Slab Summary", "0%, 5%, 12%, 18%, 28% rate breakdown", ReportSectionGroup.GST, true, "xlsx", ReportExportHelper.MIME_EXCEL, "xlsx"),
    ReportCatalogEntry("ca_sales_audit", "CA Sales Audit Register", "Full invoice continuity & serial audit", ReportSectionGroup.GST, true, "xlsx", ReportExportHelper.MIME_EXCEL, "xlsx", sortOptions = SALES_SORT_OPTIONS),
    ReportCatalogEntry("gstr1_json", "GSTR-1 Portal JSON", "Direct GSTN portal offline upload schema", ReportSectionGroup.GST, false, "json", ReportExportHelper.MIME_JSON, "json"),
    ReportCatalogEntry("ca_bundle", "CA Monthly Filing Bundle", "All GSTR PDFs, Excels & JSON in ZIP", ReportSectionGroup.GST, false, "zip", ReportExportHelper.MIME_ZIP, "zip"),
    ReportCatalogEntry("tally_xml", "Tally XML Voucher Export", "TallyPrime import-ready vouchers", ReportSectionGroup.GST, false, "xml", ReportExportHelper.MIME_XML, "xml"),

    // Sales
    ReportCatalogEntry("sales_register", "Sales Invoice Register", "Invoices with taxes, receipts & balance due", ReportSectionGroup.SALES, true, "xlsx", ReportExportHelper.MIME_EXCEL, "xlsx", partyFilterMode = PartyFilterMode.CUSTOMER, sortOptions = SALES_SORT_OPTIONS),
    ReportCatalogEntry("customer_wise_sales", "Sales by Customer", "Revenue & collections per customer", ReportSectionGroup.SALES, true, "xlsx", ReportExportHelper.MIME_EXCEL, "xlsx", sortOptions = listOf(ReportSortFieldOption("totalRevenue", "Revenue"), ReportSortFieldOption("invoiceCount", "Invoices"), ReportSortFieldOption("customerName", "Name"))),
    ReportCatalogEntry("item_wise_sales", "Sales by Item", "Qty sold, selling rate & gross profit by SKU", ReportSectionGroup.SALES, true, "xlsx", ReportExportHelper.MIME_EXCEL, "xlsx", sortOptions = listOf(ReportSortFieldOption("taxableSales", "Revenue"), ReportSortFieldOption("qtySold", "Qty"), ReportSortFieldOption("grossProfit", "Profit"))),
    ReportCatalogEntry("product_monthly_sales", "Product Monthly Matrix", "Month-by-month SKU sales & revenue trend", ReportSectionGroup.SALES, true, "xlsx", ReportExportHelper.MIME_EXCEL, "xlsx"),
    ReportCatalogEntry("credit_notes_register", "Credit Notes / Returns", "Customer Credit Notes & Supplier Debit Notes", ReportSectionGroup.SALES, true, "xlsx", ReportExportHelper.MIME_EXCEL, "xlsx", supportsNoteTypeFilter = true, sortOptions = listOf(ReportSortFieldOption("noteDate", "Date"), ReportSortFieldOption("totalAmount", "Amount"))),
    ReportCatalogEntry("quotations_pipeline", "Quotations Pipeline", "Estimates & conversion status funnel", ReportSectionGroup.SALES, true, "xlsx", ReportExportHelper.MIME_EXCEL, "xlsx", supportsQuoteStatusFilter = true, sortOptions = listOf(ReportSortFieldOption("quotationDate", "Date"), ReportSortFieldOption("grandTotal", "Amount"))),

    // Receivables & Parties
    ReportCatalogEntry("party_balances", "All Party Balances", "Unified customer & supplier closing aging", ReportSectionGroup.PARTIES, true, "xlsx", ReportExportHelper.MIME_EXCEL, "xlsx", dateMode = ReportDateMode.AS_OF_DATE, partyFilterMode = PartyFilterMode.PARTY_TYPE_TOGGLE, sortOptions = PARTY_BALANCE_SORT_OPTIONS),
    ReportCatalogEntry("aging_analysis", "Payment Aging Analysis", "Overdue 0-30, 31-60, 61-90 & 90+ days buckets", ReportSectionGroup.PARTIES, true, "xlsx", ReportExportHelper.MIME_EXCEL, "xlsx", dateMode = ReportDateMode.AS_OF_DATE, partyFilterMode = PartyFilterMode.PARTY_TYPE_TOGGLE, sortOptions = PARTY_BALANCE_SORT_OPTIONS),
    ReportCatalogEntry("party_receivables", "Receivable Ageing (To Receive)", "Customer overdue buckets (0-90+ days)", ReportSectionGroup.PARTIES, true, "xlsx", ReportExportHelper.MIME_EXCEL, "xlsx", dateMode = ReportDateMode.AS_OF_DATE, sortOptions = PARTY_BALANCE_SORT_OPTIONS),
    ReportCatalogEntry("party_payables", "Payable Ageing (To Pay)", "Supplier dues & overdue aging buckets", ReportSectionGroup.PARTIES, true, "xlsx", ReportExportHelper.MIME_EXCEL, "xlsx", dateMode = ReportDateMode.AS_OF_DATE, sortOptions = PARTY_BALANCE_SORT_OPTIONS),
    ReportCatalogEntry("customer_passbook", "Customer Khata Passbook", "Running debit/credit ledger for customers", ReportSectionGroup.PARTIES, true, "xlsx", ReportExportHelper.MIME_EXCEL, "xlsx", partyFilterMode = PartyFilterMode.CUSTOMER),
    ReportCatalogEntry("supplier_passbook", "Supplier Khata Passbook", "Running vendor purchase & payout ledger", ReportSectionGroup.PARTIES, true, "xlsx", ReportExportHelper.MIME_EXCEL, "xlsx", partyFilterMode = PartyFilterMode.SUPPLIER),

    // Purchases & Inventory
    ReportCatalogEntry("purchase_register", "Purchase Bills Register", "Vendor purchase bills, ITC & balance", ReportSectionGroup.PURCHASES_INVENTORY, true, "xlsx", ReportExportHelper.MIME_EXCEL, "xlsx", sortOptions = PURCHASE_SORT_OPTIONS),
    ReportCatalogEntry("stock_valuation", "Current Stock Valuation", "Closing qty, cost & retail stock asset", ReportSectionGroup.PURCHASES_INVENTORY, true, "xlsx", ReportExportHelper.MIME_EXCEL, "xlsx", dateMode = ReportDateMode.LIVE_SNAPSHOT, supportsStockStatusFilter = true, sortOptions = listOf(ReportSortFieldOption("costValuation", "Stock Value"), ReportSortFieldOption("stockQuantity", "Qty"), ReportSortFieldOption("name", "Product Name"))),
    ReportCatalogEntry("low_stock_audit", "Low Stock Reorder Alerts", "Items below minimum reorder threshold", ReportSectionGroup.PURCHASES_INVENTORY, true, "xlsx", ReportExportHelper.MIME_EXCEL, "xlsx", dateMode = ReportDateMode.LIVE_SNAPSHOT, sortOptions = listOf(ReportSortFieldOption("suggestedReorderQty", "Deficit Qty"), ReportSortFieldOption("estimatedReorderCost", "Budget"), ReportSortFieldOption("name", "Product Name"))),
    ReportCatalogEntry("item_movement_velocity", "Item Movement Velocity", "Fast vs slow-moving & dead stock analysis", ReportSectionGroup.PURCHASES_INVENTORY, true, "xlsx", ReportExportHelper.MIME_EXCEL, "xlsx", sortOptions = listOf(ReportSortFieldOption("outwardQty", "Sold Qty"), ReportSortFieldOption("turnoverRatio", "Turnover"), ReportSortFieldOption("name", "Product Name"))),
    ReportCatalogEntry("stock_adjustment_audit", "Stock Adjustment Ledger", "Manual corrections, damages & physical audits", ReportSectionGroup.PURCHASES_INVENTORY, true, "xlsx", ReportExportHelper.MIME_EXCEL, "xlsx", sortOptions = listOf(ReportSortFieldOption("timestamp", "Date"), ReportSortFieldOption("costImpact", "Cost Impact")))
)

internal fun computeDashboardPeriodRange(
    fy: String,
    preset: ReportPeriodPreset,
    customFrom: String,
    customTo: String
): Triple<String, String, String> {
    val startYear = fy.substringBefore("-").toIntOrNull() ?: 2026
    val nextYear = startYear + 1
    return when (preset) {
        ReportPeriodPreset.CURRENT_MONTH -> {
            val (s, e) = platformMonthWindow(0)
            Triple(
                platformFormatDate(s, "yyyy-MM-dd"),
                platformFormatDate(e, "yyyy-MM-dd"),
                "Current Month (${platformFormatDate(s, "MMM yyyy")})"
            )
        }
        ReportPeriodPreset.LAST_MONTH -> {
            val (s, e) = platformMonthWindow(1)
            Triple(
                platformFormatDate(s, "yyyy-MM-dd"),
                platformFormatDate(e, "yyyy-MM-dd"),
                "Last Month (${platformFormatDate(s, "MMM yyyy")})"
            )
        }
        ReportPeriodPreset.Q1 -> Triple("$startYear-04-01", "$startYear-06-30", "FY $fy Q1 (Apr-Jun)")
        ReportPeriodPreset.Q2 -> Triple("$startYear-07-01", "$startYear-09-30", "FY $fy Q2 (Jul-Sep)")
        ReportPeriodPreset.Q3 -> Triple("$startYear-10-01", "$startYear-12-31", "FY $fy Q3 (Oct-Dec)")
        ReportPeriodPreset.Q4 -> Triple("$nextYear-01-01", "$nextYear-03-31", "FY $fy Q4 (Jan-Mar)")
        ReportPeriodPreset.FULL_FY -> Triple("$startYear-04-01", "$nextYear-03-31", "FY $fy")
        ReportPeriodPreset.CUSTOM -> {
            val f = customFrom.ifBlank { "$startYear-04-01" }
            val t = customTo.ifBlank { platformFormatDate(currentEpochMillis(), "yyyy-MM-dd") }
            Triple(f, t, "$f to $t")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GstHubScreen(
    activeCompanyGstin: String = "",
    onNavigateBack: () -> Unit,
    onOpenReportConfig: (reportId: String) -> Unit = {}
) {
    val container = LocalChopdaContainer.current
    val strings = LocalAppStrings.current
    val scope = rememberCoroutineScope()

    var isSearchVisible by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    var showRateCalcDialog by remember { mutableStateOf(false) }
    var showHsnDirectoryDialog by remember { mutableStateOf(false) }
    var showAnomalySheet by remember { mutableStateOf(false) }
    var anomaliesList by remember { mutableStateOf<List<ApiPreFilingAnomalyDto>>(emptyList()) }
    var isCheckingAnomalies by remember { mutableStateOf(false) }

    suspend fun loadAnomalies() {
        try {
            val anomRes = container.apiService.getPreFilingAnomalies()
            if (anomRes.isSuccessful && anomRes.body() != null) {
                anomaliesList = anomRes.body()!!
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            com.digitalchopda.shared.platformLog("w", "GstHubScreen", "Failed to load pre-filing anomalies: ${e.message}")
        }
    }

    @OptIn(kotlinx.coroutines.FlowPreview::class)
    LaunchedEffect(Unit) {
        loadAnomalies()
        SyncCoordinator.events
            .debounce(350L)
            .collect { event ->
                if (event.entity in listOf("orders", "invoices", "purchases", "credit_notes", "debit_notes", "businesses")) {
                    loadAnomalies()
                }
            }
    }

    val groupedReports = remember(searchQuery) {
        val q = searchQuery.trim().lowercase()
        ReportSectionGroup.entries.mapNotNull { group ->
            val items = MASTER_REPORT_CATALOG.filter { item ->
                item.group == group && (
                    q.isBlank() ||
                        item.title.lowercase().contains(q) ||
                        item.subtitle.lowercase().contains(q) ||
                        item.id.lowercase().contains(q)
                )
            }
            if (items.isEmpty()) null else group to items
        }
    }

    Scaffold(
        containerColor = DeepObsidianCanvas,
        topBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = strings.gstTitle,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = DarkNavy,
                                    fontSize = 17.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = strings.gstReportsSubtitle,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = TextSubtle,
                                    fontSize = 11.5.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = strings.backLabel,
                                tint = DarkNavy
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = {
                            isSearchVisible = !isSearchVisible
                            if (!isSearchVisible) searchQuery = ""
                        }) {
                            Icon(
                                imageVector = if (isSearchVisible) Icons.Default.Close else Icons.Default.Search,
                                contentDescription = strings.searchReportsPlaceholder,
                                tint = DarkNavy
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MidnightCardSurface)
                )

                AnimatedVisibility(visible = isSearchVisible) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MidnightCardSurface)
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text(strings.searchReportsPlaceholder) },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandPrimaryBlue,
                                unfocusedBorderColor = BorderStrokeDark,
                                focusedContainerColor = DeepObsidianCanvas,
                                unfocusedContainerColor = DeepObsidianCanvas,
                                focusedTextColor = DarkNavy,
                                unfocusedTextColor = DarkNavy
                            )
                        )
                    }
                }
                HorizontalDivider(color = BorderStrokeLight, thickness = 0.6.dp)
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 96.dp)
        ) {
            groupedReports.forEachIndexed { index, (group, reports) ->
                item(key = "header_${group.name}") {
                    if (index > 0) {
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MidnightCardSurface)
                    ) {
                        Text(
                            text = group.localizedTitle(strings),
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = BrandPrimaryBlue,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp
                            ),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                        )
                    }
                }

                items(reports, key = { it.id }) { report ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MidnightCardSurface)
                            .clickable { onOpenReportConfig(report.id) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 15.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = report.title,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    color = DarkNavy,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 15.5.sp
                                ),
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (!report.supportsPdf) {
                                Text(
                                    text = report.exportExtension.uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = TextSubtle,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.sp
                                    )
                                )
                            }
                        }
                        HorizontalDivider(color = BorderStrokeLight, thickness = 0.6.dp)
                    }
                }

                if (group == ReportSectionGroup.GST && searchQuery.isBlank()) {
                    item(key = "gst_utilities_inline") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MidnightCardSurface)
                        ) {
                            ZohoUtilityListRow(
                                title = strings.gstHealthCheckLabel,
                                badge = if (isCheckingAnomalies) "..." else if (anomaliesList.isEmpty()) "" else "${anomaliesList.size} ${strings.warningsLabel}",
                                badgeColor = WarningAmber,
                                onClick = {
                                    scope.launch {
                                        isCheckingAnomalies = true
                                        try {
                                            val res = container.apiService.getPreFilingAnomalies()
                                            if (res.isSuccessful && res.body() != null) {
                                                anomaliesList = res.body()!!
                                            }
                                            showAnomalySheet = true
                                        } catch (e: CancellationException) {
                                            throw e
                                        } catch (_: Exception) {
                                            showAnomalySheet = true
                                        } finally {
                                            isCheckingAnomalies = false
                                        }
                                    }
                                }
                            )
                            ZohoUtilityListRow(
                                title = strings.gstRateCalculatorLabel,
                                badge = "",
                                badgeColor = BrandPrimaryBlue,
                                onClick = { showRateCalcDialog = true }
                            )
                            ZohoUtilityListRow(
                                title = strings.hsnSacFinderLabel,
                                badge = "",
                                badgeColor = BrandPrimaryBlue,
                                onClick = { showHsnDirectoryDialog = true }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showRateCalcDialog) {
        GstCalculatorDialog(onDismiss = { showRateCalcDialog = false })
    }

    if (showHsnDirectoryDialog) {
        HsnFinderDialog(
            onDismiss = { showHsnDirectoryDialog = false },
            searchRemote = { q, t, s -> container.apiService.searchHsnCatalog(q, t, s, 40) }
        )
    }

    if (showAnomalySheet) {
        PreFilingAnomalySheet(
            anomalies = anomaliesList,
            onDismiss = { showAnomalySheet = false }
        )
    }
}

@Composable
private fun ZohoUtilityListRow(
    title: String,
    badge: String,
    badgeColor: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 15.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = DarkNavy,
                    fontWeight = FontWeight.Normal,
                    fontSize = 15.5.sp
                )
            )
            if (badge.isNotBlank()) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = badgeColor,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
        }
        HorizontalDivider(color = BorderStrokeLight, thickness = 0.6.dp)
    }
}

private val CA_WHATSAPP_SUPPORTED_REPORT_IDS = setOf(
    "ca_bundle",
    "gstr1",
    "gstr2",
    "gstr3b",
    "purchase_register",
    "sales_register",
    "hsn",
    "product_monthly_sales",
    "party_receivables",
    "party_payables",
    "profit_and_loss"
)

@Composable
internal fun ShareReportToCaDialog(
    report: ReportCatalogEntry,
    filterConfig: ActiveReportFilterConfig,
    onDismiss: () -> Unit,
    onShareSuccess: (String) -> Unit,
    onShareError: (String) -> Unit
) {
    val container = LocalChopdaContainer.current
    val strings = LocalAppStrings.current
    val scope = rememberCoroutineScope()

    val isCaWhatsAppSupported = remember(report.id) { report.id in CA_WHATSAPP_SUPPORTED_REPORT_IDS }
    var caPhone by remember { mutableStateOf("") }
    var caName by remember { mutableStateOf("Tax Consultant / CA") }
    var selectedFormat by remember {
        mutableStateOf(
            if (report.supportsPdf) "pdf" else if (report.exportFormat == "excel") "xlsx" else report.exportFormat
        )
    }
    var note by remember { mutableStateOf("") }
    var isSending by remember { mutableStateOf(false) }

    val availableFormats = remember(report.id) {
        buildList {
            if (report.supportsPdf) add("pdf" to "PDF")
            val normalizedKey = if (report.exportFormat == "excel") "xlsx" else report.exportFormat
            add(normalizedKey to report.exportExtension.uppercase())
        }
    }

    ChopdaModalDialog(
        onDismissRequest = { if (!isSending) onDismiss() },
        title = strings.sendToCaWhatsappTitle,
        subtitle = "${report.title} • ${filterConfig.periodLabel}",
        icon = Icons.AutoMirrored.Filled.Chat,
        iconTint = EmeraldJama,
        scrollable = true
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = caPhone,
                onValueChange = { caPhone = it.filter { ch -> ch.isDigit() || ch == '+' }.take(13) },
                label = { Text("CA / Accountant WhatsApp No. *") },
                placeholder = { Text("e.g. 9876543210") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = caName,
                onValueChange = { caName = it },
                label = { Text("CA Name (optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                availableFormats.forEach { (fmt, label) ->
                    val active = selectedFormat == fmt
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (active) BrandPrimaryBlue else ElevatedSlate)
                            .border(1.dp, if (active) BrandPrimaryBlue else BorderStrokeDark, RoundedCornerShape(8.dp))
                            .clickable { selectedFormat = fmt }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(label, style = MaterialTheme.typography.labelSmall.copy(color = if (active) Color.White else TextWhite, fontWeight = FontWeight.Bold))
                    }
                }
            }
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Message Note (optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            if (!isCaWhatsAppSupported) {
                Text(
                    text = "Direct Company WhatsApp bot dispatch is not available for ${report.title}. Tapping below will download the exact file and open your WhatsApp share sheet.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = WarningAmber,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
            ChopdaPrimaryButton(
                text = if (isSending) strings.sendingLabel else if (isCaWhatsAppSupported) strings.sendViaWhatsappLabel else strings.downloadAndShareWhatsappLabel,
                enabled = !isSending && caPhone.filter(Char::isDigit).length >= 10,
                onClick = {
                    scope.launch {
                        isSending = true
                        try {
                            val apiFormat = if (selectedFormat == "xlsx") "excel" else selectedFormat
                            val res = if (isCaWhatsAppSupported) {
                                container.apiService.shareReportToCaWhatsApp(
                                    ApiShareCaReportRequest(
                                        phone = caPhone.trim(),
                                        caName = caName.ifBlank { "Tax Consultant / CA" },
                                        reportType = report.id,
                                        reportTitle = report.title,
                                        format = apiFormat,
                                        startDate = filterConfig.fromDate.ifBlank { null },
                                        endDate = filterConfig.toDate.ifBlank { null },
                                        fy = filterConfig.fy,
                                        periodLabel = filterConfig.periodLabel,
                                        customNote = note.trim(),
                                        partyTypeOverride = filterConfig.partyTypeOverride,
                                        contactId = filterConfig.contactId,
                                        asOfDate = filterConfig.asOfDate.ifBlank { null },
                                        noteType = filterConfig.noteType,
                                        status = filterConfig.status,
                                        stockStatus = filterConfig.stockStatus,
                                        nonZeroOnly = filterConfig.nonZeroOnly,
                                        sortBy = filterConfig.sortBy.ifBlank { null },
                                        sortDir = filterConfig.sortDir
                                    )
                                )
                            } else {
                                null
                            }
                            val body = res?.body()
                            if (res != null && res.isSuccessful && body != null && (body.sentViaWeb || body.ok || body.success)) {
                                onShareSuccess("Dispatched ${report.title} to CA via WhatsApp ✓")
                            } else {
                                val dlRes = container.apiService.downloadCatalogReport(
                                    reportId = report.id,
                                    format = apiFormat,
                                    from = filterConfig.fromDate.ifBlank { null },
                                    to = filterConfig.toDate.ifBlank { null },
                                    partyTypeOverride = filterConfig.partyTypeOverride,
                                    contactId = filterConfig.contactId,
                                    asOfDate = filterConfig.asOfDate.ifBlank { null },
                                    noteType = filterConfig.noteType,
                                    status = filterConfig.status,
                                    stockStatus = filterConfig.stockStatus,
                                    nonZeroOnly = filterConfig.nonZeroOnly,
                                    sortBy = filterConfig.sortBy.ifBlank { null },
                                    sortDir = filterConfig.sortDir
                                )
                                val dlBytes = dlRes.body()
                                if (dlRes.isSuccessful && dlBytes != null && dlBytes.isNotEmpty()) {
                                    val ext = if (selectedFormat == "pdf") "pdf" else report.exportExtension
                                    val mime = if (selectedFormat == "pdf") ReportExportHelper.MIME_PDF else report.exportMime
                                    val path = container.pdfStorage.saveExportBytes(
                                        "exports",
                                        "${report.id}_${filterConfig.fromDate.ifBlank { "report" }}.$ext",
                                        mime,
                                        dlBytes,
                                        shareImmediately = false
                                    )
                                    if (!path.isNullOrBlank()) {
                                        container.shareLauncher.shareFile(
                                            filePath = path,
                                            mimeType = mime,
                                            title = "Send ${report.title} to CA",
                                            caption = "${report.title} (${filterConfig.periodLabel})${if (note.isNotBlank()) "\n$note" else ""}",
                                            recipientPhone = caPhone.trim(),
                                            preferWhatsApp = true
                                        )
                                        onShareSuccess("Opened WhatsApp share sheet with ${report.title} ✓")
                                    } else {
                                        onShareError(body?.error ?: "Company WhatsApp offline & local export failed.")
                                    }
                                } else {
                                    onShareError(
                                        body?.error
                                            ?: res?.let { extractApiError(it.errorBodyText(), "Failed to share report with CA") }
                                            ?: extractApiError(dlRes.errorBodyText(), "Failed to export ${report.title}")
                                    )
                                }
                            }
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            onShareError("Failed to send report: ${e.message ?: "Network error"}")
                        } finally {
                            isSending = false
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun GstCalculatorDialog(onDismiss: () -> Unit) {
    val strings = LocalAppStrings.current
    var baseAmountStr by remember { mutableStateOf("1000") }
    var selectedRate by remember { mutableDoubleStateOf(18.0) }
    var isInclusive by remember { mutableStateOf(false) }
    var isInterState by remember { mutableStateOf(false) }

    val amount = baseAmountStr.toDoubleOrNull() ?: 0.0
    val taxableValue = if (isInclusive) amount / (1.0 + selectedRate / 100.0) else amount
    val totalTax = if (isInclusive) amount - taxableValue else amount * (selectedRate / 100.0)
    val grandTotal = if (isInclusive) amount else taxableValue + totalTax
    val cgst = if (isInterState) 0.0 else totalTax / 2.0
    val sgst = if (isInterState) 0.0 else totalTax / 2.0
    val igst = if (isInterState) totalTax else 0.0

    ChopdaModalDialog(
        onDismissRequest = onDismiss,
        title = strings.gstRateCalculatorTitle,
        subtitle = strings.gstRateCalculatorSubtitle,
        icon = Icons.Default.Calculate,
        iconTint = BrandPrimaryBlue,
        scrollable = true
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = baseAmountStr,
                onValueChange = { baseAmountStr = it.filter { ch -> ch.isDigit() || ch == '.' } },
                label = { Text(if (isInclusive) "Total Amount (Incl. GST)" else "Taxable Value (Excl. GST)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(0.0, 5.0, 12.0, 18.0, 28.0).forEach { slab ->
                    val active = selectedRate == slab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (active) BrandPrimaryBlue else ElevatedSlate)
                            .border(1.dp, if (active) BrandPrimaryBlue else BorderStrokeDark, RoundedCornerShape(8.dp))
                            .clickable { selectedRate = slab }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("${slab.toInt()}%", style = MaterialTheme.typography.labelSmall.copy(color = if (active) Color.White else TextWhite, fontWeight = FontWeight.Bold))
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(false to "Exclusive", true to "Inclusive").forEach { (inc, label) ->
                    val active = isInclusive == inc
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (active) BrandPrimaryBlue else ElevatedSlate)
                            .clickable { isInclusive = inc }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(label, style = MaterialTheme.typography.labelSmall.copy(color = if (active) Color.White else TextWhite, fontWeight = FontWeight.SemiBold))
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(false to "Intra-State (CGST+SGST)", true to "Inter-State (IGST)").forEach { (inter, label) ->
                    val active = isInterState == inter
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (active) BrandPrimaryBlue else ElevatedSlate)
                            .clickable { isInterState = inter }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(label, style = MaterialTheme.typography.labelSmall.copy(color = if (active) Color.White else TextWhite, fontWeight = FontWeight.SemiBold, fontSize = 10.sp))
                    }
                }
            }

            ChopdaCard(contentPadding = PaddingValues(12.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    CalcRow("Taxable Value", "₹${platformFormatDecimal(taxableValue, 2)}")
                    if (!isInterState) {
                        CalcRow("CGST (${platformFormatDecimal(selectedRate / 2.0, 1)}%)", "₹${platformFormatDecimal(cgst, 2)}")
                        CalcRow("SGST (${platformFormatDecimal(selectedRate / 2.0, 1)}%)", "₹${platformFormatDecimal(sgst, 2)}")
                    } else {
                        CalcRow("IGST (${platformFormatDecimal(selectedRate, 1)}%)", "₹${platformFormatDecimal(igst, 2)}")
                    }
                    HorizontalDivider(color = BorderStrokeLight, thickness = 0.7.dp)
                    CalcRow("Grand Total", "₹${platformFormatDecimal(grandTotal, 2)}", bold = true, valueColor = BrandPrimaryBlue)
                }
            }
            ChopdaPrimaryButton(text = strings.doneLabel, onClick = onDismiss, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun CalcRow(label: String, value: String, bold: Boolean = false, valueColor: Color = TextWhite) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(
                color = if (bold) TextWhite else TextSubtle,
                fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal
            )
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(
                color = valueColor,
                fontWeight = if (bold) FontWeight.ExtraBold else FontWeight.SemiBold
            )
        )
    }
}

@Composable
fun HsnFinderDialog(
    onDismiss: () -> Unit,
    searchRemote: (suspend (query: String, type: String, slab: String) -> com.digitalchopda.shared.network.ApiResultResponse<com.digitalchopda.shared.network.ApiHsnSearchResponse>)? = null
) {
    val container = LocalChopdaContainer.current
    val strings = LocalAppStrings.current
    var query by remember { mutableStateOf("") }
    var typeFilter by remember { mutableStateOf("all") }
    var slabFilter by remember { mutableStateOf("all") }
    var isLoading by remember { mutableStateOf(false) }
    var totalCatalog by remember { mutableStateOf(0) }

    val fallbackItems = remember {
        listOf(
            ApiHsnSearchItemDto(type = "HSN", code = "1006", name = "Rice & Cereal Grains", category = "Food & Agriculture", gst = 5.0, cgst = 2.5, sgst = 2.5, igst = 5.0),
            ApiHsnSearchItemDto(type = "HSN", code = "5208", name = "Woven Cotton Fabrics", category = "Textiles", gst = 5.0, cgst = 2.5, sgst = 2.5, igst = 5.0),
            ApiHsnSearchItemDto(type = "HSN", code = "6203", name = "Apparel & Ready Garments", category = "Apparel", gst = 12.0, cgst = 6.0, sgst = 6.0, igst = 12.0),
            ApiHsnSearchItemDto(type = "HSN", code = "3004", name = "Pharmaceutical Medicaments", category = "Pharma", gst = 12.0, cgst = 6.0, sgst = 6.0, igst = 12.0),
            ApiHsnSearchItemDto(type = "HSN", code = "8517", name = "Mobile Phones & Telecom Equipment", category = "Electronics", gst = 18.0, cgst = 9.0, sgst = 9.0, igst = 18.0),
            ApiHsnSearchItemDto(type = "SAC", code = "998314", name = "IT Design & Software Services", category = "IT Services", gst = 18.0, cgst = 9.0, sgst = 9.0, igst = 18.0),
            ApiHsnSearchItemDto(type = "HSN", code = "8703", name = "Passenger Motor Vehicles", category = "Automobile", gst = 28.0, cgst = 14.0, sgst = 14.0, igst = 28.0)
        )
    }

    var results by remember { mutableStateOf(fallbackItems) }

    LaunchedEffect(query, typeFilter, slabFilter) {
        delay(250)
        isLoading = true
        try {
            val res = if (searchRemote != null) {
                searchRemote(query.trim(), typeFilter, slabFilter)
            } else {
                container.apiService.searchHsnCatalog(query.trim(), typeFilter, slabFilter, 40)
            }
            if (res.isSuccessful && res.body() != null) {
                totalCatalog = res.body()!!.totalCatalog
                results = res.body()!!.items
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            val q = query.trim().lowercase()
            results = fallbackItems.filter { item ->
                (typeFilter == "all" || item.type.equals(typeFilter, ignoreCase = true)) &&
                    (slabFilter == "all" || item.gst.toInt().toString() == slabFilter) &&
                    (q.isBlank() || item.code.contains(q) || item.name.lowercase().contains(q) || item.category.lowercase().contains(q))
            }
        } finally {
            isLoading = false
        }
    }

    ChopdaModalDialog(
        onDismissRequest = onDismiss,
        title = strings.hsnSacDirectoryTitle,
        subtitle = if (totalCatalog > 0) "$totalCatalog official CBIC GST codes indexed" else strings.hsnSearchPlaceholder,
        icon = Icons.Default.FindInPage,
        iconTint = EmeraldJama,
        widthFraction = 0.94f
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(strings.hsnSearchPlaceholder) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("all" to "All Types", "hsn" to "HSN (Goods)", "sac" to "SAC (Services)").forEach { (k, lbl) ->
                    val active = typeFilter == k
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (active) BrandPrimaryBlue else ElevatedSlate)
                            .clickable { typeFilter = k }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(lbl, style = MaterialTheme.typography.labelSmall.copy(color = if (active) Color.White else TextWhite, fontWeight = FontWeight.SemiBold))
                    }
                }
                listOf("all", "0", "5", "12", "18", "28").forEach { slab ->
                    val active = slabFilter == slab
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (active) EmeraldJama else ElevatedSlate)
                            .clickable { slabFilter = slab }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            if (slab == "all") "All Slabs" else "$slab% GST",
                            style = MaterialTheme.typography.labelSmall.copy(color = if (active) Color.White else TextWhite, fontWeight = FontWeight.SemiBold)
                        )
                    }
                }
            }

            if (isLoading) {
                Box(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp, color = BrandPrimaryBlue)
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 320.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!isLoading && results.isEmpty()) {
                    item {
                        Text(
                            text = "${strings.noMatchingHsnText} \"$query\"",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSubtle),
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    }
                } else {
                    items(results, key = { "${it.type}_${it.code}_${it.name}" }) { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(ElevatedSlate)
                                .border(0.6.dp, BorderStrokeLight, RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${item.type.uppercase()} ${item.code}",
                                        style = MaterialTheme.typography.labelMedium.copy(color = BrandPrimaryBlue, fontWeight = FontWeight.ExtraBold)
                                    )
                                    if (item.category.isNotBlank()) {
                                        Text(
                                            text = "• ${item.category}",
                                            style = MaterialTheme.typography.labelSmall.copy(color = TextSubtle),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = item.name,
                                    style = MaterialTheme.typography.bodySmall.copy(color = TextWhite, fontWeight = FontWeight.Medium)
                                )
                                Text(
                                    text = "CGST ${platformFormatDecimal(item.cgst, 1)}% + SGST ${platformFormatDecimal(item.sgst, 1)}% (IGST ${platformFormatDecimal(item.igst, 1)}%)",
                                    style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 10.sp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(EmeraldJamaBg)
                                    .border(0.6.dp, EmeraldJamaBorder, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 9.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = "${platformFormatDecimal(item.gst, 0)}%",
                                    style = MaterialTheme.typography.labelSmall.copy(color = EmeraldJama, fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }
            }

            ChopdaPrimaryButton(text = strings.closeLabel, onClick = onDismiss, modifier = Modifier.fillMaxWidth())
        }
    }
}
