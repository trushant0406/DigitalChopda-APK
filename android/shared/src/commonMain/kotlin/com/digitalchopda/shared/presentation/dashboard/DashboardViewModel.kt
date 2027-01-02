package com.digitalchopda.shared.presentation.dashboard

import androidx.lifecycle.ViewModel
import com.digitalchopda.shared.currentEpochMillis
import com.digitalchopda.shared.platformDayWindow
import com.digitalchopda.shared.platformLog
import com.digitalchopda.shared.platformMonthWindow
import com.digitalchopda.shared.util.DateTimeUtils
import androidx.lifecycle.viewModelScope
import com.digitalchopda.shared.core.security.TokenStorage
import com.digitalchopda.shared.network.ApiDashboardAnalyticsResponse
import com.digitalchopda.shared.network.ApiDashboardSummaryResponse
import com.digitalchopda.shared.network.ApiOrdersSummaryResponse
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import com.digitalchopda.shared.data.local.entity.CustomerEntity
import com.digitalchopda.shared.data.local.entity.InvoiceEntity
import com.digitalchopda.shared.data.local.entity.PaymentEntity
import com.digitalchopda.shared.data.repository.BillingRepository
import com.digitalchopda.shared.data.repository.CompanyRepository
import com.digitalchopda.shared.data.repository.CustomerRepository
import com.digitalchopda.shared.data.repository.ProductRepository
import com.digitalchopda.shared.domain.model.Company
import com.digitalchopda.shared.domain.model.Product
import com.digitalchopda.shared.domain.model.Purchase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

data class RevenueChartPoint(
    val date: String,
    val label: String,
    val billed: Double,
    val collected: Double = 0.0,
    val invoicesCount: Int
)

data class RevenueChartData(
    val period: String,
    val totalBilled: Double,
    val totalCollected: Double = 0.0,
    val netCashFlow: Double = 0.0,
    val totalInvoices: Int,
    val averageTicket: Double,
    val points: List<RevenueChartPoint>
)

data class AgingBucket(
    val label: String,
    val amount: Double,
    val percentage: Float
)

data class AgingReport(
    val total: Double,
    val current: Double,
    val overdue: Double,
    val currentPercentage: Float,
    val overduePercentage: Float,
    val buckets: List<AgingBucket>
)

data class TopCustomerInfo(
    val id: Long,
    val name: String,
    val city: String,
    val totalPaid: Double
)

data class TopDebtorInfo(
    val id: Long,
    val name: String,
    val phone: String,
    val city: String,
    val balanceDue: Double,
    val daysPending: Int
)

data class TopProductInfo(
    val id: Long,
    val name: String,
    val sku: String,
    val unitsSold: Double,
    val unit: String
)

class DashboardViewModel(
    private val companyRepository: CompanyRepository,
    private val billingRepository: BillingRepository,
    private val customerRepository: CustomerRepository,
    private val productRepository: ProductRepository? = null,
    private val tokenStorage: TokenStorage? = null,
    private val purchaseRepository: com.digitalchopda.shared.data.repository.PurchaseRepository? = null
) : ViewModel() {

    private val snapshotJson = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    private val _activeCompany = MutableStateFlow(
        companyRepository.cachedActiveCompany ?: Company(
            id = 0L,
            firmName = "Loading...",
            ownerName = "Owner",
            isActive = true
        )
    )
    val activeCompany: StateFlow<Company> = _activeCompany.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _partyFilter = MutableStateFlow("ALL") // "ALL", "JAMA", "UDHAR"
    val partyFilter: StateFlow<String> = _partyFilter.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _selectedPeriod = MutableStateFlow("30d")
    val selectedPeriod: StateFlow<String> = _selectedPeriod.asStateFlow()

    private val _recentInvoices = MutableStateFlow<List<InvoiceEntity>>(emptyList())
    val recentInvoices: StateFlow<List<InvoiceEntity>> = _recentInvoices.asStateFlow()

    private val _totalSales = MutableStateFlow(0.0)
    val totalSales: StateFlow<Double> = _totalSales.asStateFlow()

    private val _invoiceCount = MutableStateFlow(0)
    val invoiceCount: StateFlow<Int> = _invoiceCount.asStateFlow()

    private val _dashboardSummary = MutableStateFlow<ApiDashboardSummaryResponse?>(null)
    val dashboardSummary: StateFlow<ApiDashboardSummaryResponse?> = _dashboardSummary.asStateFlow()

    private val _dashboardAnalytics = MutableStateFlow<ApiDashboardAnalyticsResponse?>(null)
    val dashboardAnalytics: StateFlow<ApiDashboardAnalyticsResponse?> = _dashboardAnalytics.asStateFlow()

    private val _ordersSummary = MutableStateFlow<ApiOrdersSummaryResponse?>(null)
    val ordersSummary: StateFlow<ApiOrdersSummaryResponse?> = _ordersSummary.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val payments: StateFlow<List<PaymentEntity>> = _activeCompany
        .flatMapLatest { company ->
            billingRepository.getRecentPaymentsForCompany(company.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalCashInflow: StateFlow<Double> = payments.combine(_activeCompany) { list, _ ->
        list.filter { it.isJama }.sumOf { it.amount }
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalCashOutflow: StateFlow<Double> = payments.combine(_activeCompany) { list, _ ->
        list.filter { !it.isJama }.sumOf { it.amount }
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    @OptIn(ExperimentalCoroutinesApi::class)
    val rawCustomers: StateFlow<List<CustomerEntity>> = _activeCompany
        .flatMapLatest { company ->
            customerRepository.getCustomersForCompany(company.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val rawInvoices: StateFlow<List<InvoiceEntity>> = _activeCompany
        .flatMapLatest { company ->
            billingRepository.getRecentInvoicesFlow(company.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val rawProducts: StateFlow<List<Product>> = _activeCompany
        .flatMapLatest { company ->
            productRepository?.getRecentProducts(company.id) ?: flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val rawPurchases: StateFlow<List<Purchase>> = _activeCompany
        .flatMapLatest { company ->
            purchaseRepository?.getPurchasesForCompany(company.id) ?: flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredCustomers: StateFlow<List<CustomerEntity>> = combine(
        rawCustomers,
        _searchQuery,
        _partyFilter
    ) { list, query, filter ->
        list.filter { item ->
            val matchesSearch = query.isBlank() ||
                    item.name.contains(query, ignoreCase = true) ||
                    item.phone.contains(query)
            val matchesFilter = when (filter) {
                "JAMA" -> item.balance > 0
                "UDHAR" -> item.balance < 0
                else -> true
            }
            matchesSearch && matchesFilter
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private fun isActiveInvoice(status: String): Boolean =
        status.uppercase() !in setOf("VOID", "VOIDED", "CANCELLED", "CANCELED", "DRAFT")

    val totalReceivable: StateFlow<Double> = combine(rawCustomers, _dashboardSummary) { list, summary ->
        val localReceivable = list.filter { it.balance > 0.01 }.sumOf { it.balance }
        val unsyncedRecDelta = list
            .filter { (it.serverContactId == null || it.serverContactId <= 0L) && it.balance > 0.01 }
            .sumOf { it.balance }
        summary?.totalReceivable?.plus(unsyncedRecDelta) ?: localReceivable
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalPayable: StateFlow<Double> = combine(rawCustomers, _dashboardSummary) { list, summary ->
        val localPayable = list.filter { it.balance < -0.01 }.sumOf { kotlin.math.abs(it.balance) }
        val unsyncedPayDelta = list
            .filter { (it.serverContactId == null || it.serverContactId <= 0L) && it.balance < -0.01 }
            .sumOf { kotlin.math.abs(it.balance) }
        summary?.totalPayable?.plus(unsyncedPayDelta) ?: localPayable
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val receivableCount: StateFlow<Int> = combine(rawCustomers, _dashboardSummary) { list, summary ->
        val localCount = list.count { it.balance > 0.01 }
        val unsyncedCount = list.count { (it.serverContactId == null || it.serverContactId <= 0L) && it.balance > 0.01 }
        summary?.receivablePartiesCount?.plus(unsyncedCount) ?: localCount
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val payableCount: StateFlow<Int> = combine(rawCustomers, _dashboardSummary) { list, summary ->
        val localCount = list.count { it.balance < -0.01 }
        val unsyncedCount = list.count { (it.serverContactId == null || it.serverContactId <= 0L) && it.balance < -0.01 }
        summary?.payablePartiesCount?.plus(unsyncedCount) ?: localCount
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalJama: StateFlow<Double> = totalReceivable
    val totalUdhar: StateFlow<Double> = totalPayable

    // ── REVENUE DYNAMICS & CHART STATE (Offline-first + Cloud Enrichment) ──
    val revenueChartData: StateFlow<RevenueChartData> = combine(
        _selectedPeriod,
        rawInvoices,
        _dashboardAnalytics
    ) { period, invoices, serverAnalytics ->
        // 1. If server analytics matches current period, use official server numbers
        if (serverAnalytics != null && serverAnalytics.period == period && !serverAnalytics.series.isNullOrEmpty()) {
            val sPoints = serverAnalytics.series.map {
                RevenueChartPoint(
                    date = it.date ?: "",
                    label = it.label ?: "",
                    billed = it.billed,
                    collected = it.collected,
                    invoicesCount = it.invoicesCount
                )
            }
            val tot = serverAnalytics.totals
            val b = tot?.totalBilled ?: sPoints.sumOf { it.billed }
            val col = tot?.totalCollected ?: sPoints.sumOf { it.collected }
            val c = tot?.totalInvoices ?: sPoints.sumOf { it.invoicesCount }
            val avg = if (c > 0) b / c else (tot?.averageOrderValue ?: 0.0)
            return@combine RevenueChartData(
                period = period,
                totalBilled = b,
                totalCollected = col,
                netCashFlow = col - b,
                totalInvoices = c,
                averageTicket = avg,
                points = sPoints
            )
        }

        // 2. Offline-First Dynamic Local Calculation from SQLite
        computeOfflineRevenueChart(period, invoices)
    }.flowOn(Dispatchers.Default).stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        RevenueChartData("30d", 0.0, 0.0, 0.0, 0, 0.0, emptyList())
    )

    // ── SPOTLIGHT INTELLIGENCE ──
    val topCustomers: StateFlow<List<TopCustomerInfo>> = combine(
        _selectedPeriod,
        rawCustomers,
        rawInvoices,
        _dashboardAnalytics
    ) { period, customers, invoices, analytics ->
        val serverList = analytics?.takeIf { it.period == period }?.topCustomers
        if (!serverList.isNullOrEmpty()) {
            return@combine serverList.map {
                TopCustomerInfo(
                    id = it.contactId ?: 0L,
                    name = it.name ?: "Customer",
                    city = it.city ?: "",
                    totalPaid = it.totalPaid
                )
            }
        }

        // Offline calculation: top parties by completed billing/payments (disambiguate same-name parties by phone)
        fun partyKey(name: String, phone: String): String {
            val digits = phone.filter { it.isDigit() }.takeLast(10)
            return if (digits.length >= 6) "${name.trim().lowercase()}|$digits" else name.trim().lowercase()
        }
        val customersByKey = customers.associateBy { partyKey(it.name, it.phone) }
        val customersByNameLower = customers.associateBy { it.name.trim().lowercase() }
        val grouped = invoices.filter { isActiveInvoice(it.status) }.groupBy { partyKey(it.customerName, it.customerPhone) }
            .map { (key, invList) ->
                val sample = invList.first()
                val paid = invList.sumOf { it.paidAmount }
                val match = customersByKey[key] ?: customersByNameLower[sample.customerName.trim().lowercase()]
                TopCustomerInfo(
                    id = match?.id ?: 0L,
                    name = match?.name ?: sample.customerName,
                    city = match?.city.orEmpty(),
                    totalPaid = if (paid > 0) paid else invList.sumOf { it.grandTotal }
                )
            }
            .sortedByDescending { it.totalPaid }
            .take(4)

        if (grouped.isNotEmpty()) grouped else
            customers.take(4).map {
                TopCustomerInfo(
                    id = it.id,
                    name = it.name,
                    city = it.city,
                    totalPaid = kotlin.math.abs(it.balance)
                )
            }
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val topDebtors: StateFlow<List<TopDebtorInfo>> = combine(
        _selectedPeriod,
        rawCustomers,
        rawInvoices,
        _dashboardAnalytics
    ) { period, customers, invoices, analytics ->
        val serverList = analytics?.takeIf { it.period == period }?.topDebtors
        if (!serverList.isNullOrEmpty()) {
            return@combine serverList.map {
                TopDebtorInfo(
                    id = it.contactId ?: 0L,
                    name = it.name ?: "Party",
                    phone = it.phone ?: "",
                    city = it.city ?: "",
                    balanceDue = it.balanceDue,
                    daysPending = it.daysPastDue ?: it.daysPending
                )
            }
        }

        // Offline calculation: parties with largest positive balance (Udhar) — disambiguate same-name parties by phone
        fun debtorKey(name: String, phone: String): String {
            val digits = phone.filter { it.isDigit() }.takeLast(10)
            return if (digits.length >= 6) "${name.trim().lowercase()}|$digits" else name.trim().lowercase()
        }
        val dueByKey = invoices
            .filter { isActiveInvoice(it.status) && !it.status.equals("PAID", ignoreCase = true) && it.balanceDue > 0 }
            .groupBy { debtorKey(it.customerName, it.customerPhone) }
        val dueByName = invoices
            .filter { isActiveInvoice(it.status) && !it.status.equals("PAID", ignoreCase = true) && it.balanceDue > 0 }
            .groupBy { it.customerName.trim().lowercase() }
        customers
            .filter { it.balance > 0 }
            .sortedByDescending { it.balance }
            .take(4)
            .map { c ->
                val dueInvoices = dueByKey[debtorKey(c.name, c.phone)] ?: dueByName[c.name.trim().lowercase()].orEmpty()
                val oldestDays = dueInvoices.minOfOrNull {
                    val days = (currentEpochMillis() - it.createdAt) / (1000 * 60 * 60 * 24)
                    days.toInt().coerceAtLeast(1)
                } ?: 0
                TopDebtorInfo(
                    id = c.id,
                    name = c.name,
                    phone = c.phone,
                    city = c.city,
                    balanceDue = c.balance,
                    daysPending = oldestDays
                )
            }
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val topProducts: StateFlow<List<TopProductInfo>> = combine(
        _selectedPeriod,
        rawProducts,
        _dashboardAnalytics
    ) { period, products, analytics ->
        val serverList = analytics?.takeIf { it.period == period }?.topProducts
        if (!serverList.isNullOrEmpty()) {
            val byServerId = products.filter { it.serverProductId != null }.associateBy { it.serverProductId }
            val byNameLower = products.associateBy { it.name.lowercase() }
            return@combine serverList.map {
                val localMatch = (it.productId?.let { pid -> byServerId[pid] })
                    ?: it.productName?.lowercase()?.let { nm -> byNameLower[nm] }
                TopProductInfo(
                    id = it.productId ?: localMatch?.id ?: 0L,
                    name = it.productName ?: "Product",
                    sku = it.sku?.ifBlank { null } ?: localMatch?.sku?.ifBlank { null } ?: "",
                    unitsSold = it.unitsSold,
                    unit = it.unit?.ifBlank { null } ?: localMatch?.unit?.ifBlank { null } ?: "pcs"
                )
            }
        }

        products.take(4).mapIndexed { idx, p ->
            TopProductInfo(
                id = p.id,
                name = p.name,
                sku = p.sku ?: "SKU-${idx + 1}",
                unitsSold = 0.0,
                unit = p.unit
            )
        }
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ── OPERATIONAL ACTION QUEUE ──
    val lowStockCount: StateFlow<Int> = combine(
        rawProducts,
        _dashboardAnalytics
    ) { products, analytics ->
        val explicitCount = analytics?.lowStockCount
        if (explicitCount != null) return@combine explicitCount
        products.count {
            it.stockQuantity > 0.0 &&
                it.minStockAlert > 0.0 &&
                it.stockQuantity <= it.minStockAlert &&
                !it.itemType.equals("service", ignoreCase = true)
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    val overdueCount: StateFlow<Int> = combine(
        rawInvoices,
        _dashboardSummary,
        _dashboardAnalytics
    ) { invoices, summary, analytics ->
        if (analytics?.overdueCount != null) {
            return@combine analytics.overdueCount
        }
        if (summary?.overdue != null && summary.overdue > 0) {
            return@combine summary.overdue
        }
        invoices.count { isActiveInvoice(it.status) && !it.status.equals("PAID", ignoreCase = true) && it.balanceDue > 0 }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    val collectionHealth: StateFlow<Double> = combine(
        rawInvoices,
        _dashboardAnalytics
    ) { invoices, analytics ->
        val eff = analytics?.totals?.collectionEfficiency
        if (eff != null && eff > 0.0) return@combine eff
        val activeInvoices = invoices.filter { isActiveInvoice(it.status) }
        val totalBilled = activeInvoices.sumOf { it.grandTotal }
        if (totalBilled > 0.0) {
            val totalPaid = activeInvoices.sumOf { if (it.status.equals("PAID", ignoreCase = true)) it.grandTotal else it.paidAmount.coerceAtLeast(0.0) }
            ((totalPaid / totalBilled) * 100.0).coerceIn(0.0, 100.0)
        } else {
            100.0
        }
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.Eagerly, 100.0)

    // ── ZOHO-STYLE AGING & COCKPIT DRILLDOWN ──
    val receivablesAging: StateFlow<AgingReport> = combine(
        totalReceivable,
        rawInvoices,
        rawCustomers
    ) { total, invoices, customers ->
        calculateReceivablesAging(total, invoices, customers)
    }.flowOn(Dispatchers.Default).stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        AgingReport(0.0, 0.0, 0.0, 0f, 0f, defaultAgingBuckets())
    )

    val payablesAging: StateFlow<AgingReport> = combine(
        totalPayable,
        rawCustomers,
        rawPurchases
    ) { total, customers, purchases ->
        calculatePayablesAging(total, customers, purchases)
    }.flowOn(Dispatchers.Default).stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        AgingReport(0.0, 0.0, 0.0, 0f, 0f, defaultAgingBuckets())
    )

    val overdueInvoicesCount: StateFlow<Int> = overdueCount

    val overdueInvoicesAmount: StateFlow<Double> = combine(
        rawInvoices,
        totalReceivable
    ) { invoices, netRec ->
        val rawDue = invoices.filter { isActiveInvoice(it.status) && !it.status.equals("PAID", ignoreCase = true) && it.balanceDue > 0 }
            .sumOf { it.balanceDue }
        if (netRec > 0.0) rawDue.coerceAtMost(netRec) else 0.0
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.Eagerly, 0.0)

    /** Count of parties with negative net balance (payable parties), matching the Dashboard Payables card label. */
    val overdueBillsCount: StateFlow<Int> = payableCount

    val overdueBillsAmount: StateFlow<Double> = totalPayable

    val urgentFollowups: StateFlow<List<com.digitalchopda.shared.network.ApiUrgentFollowupDto>> = combine(
        rawInvoices,
        rawCustomers,
        _dashboardAnalytics
    ) { invoices, customers, analytics ->
        val serverList = analytics?.recentUrgentFollowups
        if (!serverList.isNullOrEmpty()) {
            return@combine serverList
        }
        val dueInvoices = invoices.filter { isActiveInvoice(it.status) && !it.status.equals("PAID", ignoreCase = true) && it.balanceDue > 0 }
            .sortedByDescending { it.balanceDue }
            .take(5)

        if (dueInvoices.isNotEmpty()) {
            val customersByNameLower = customers.associateBy { it.name.lowercase() }
            dueInvoices.map { inv ->
                val party = customersByNameLower[inv.customerName.lowercase()]
                val age = ((currentEpochMillis() - inv.createdAt) / 86400000L).toInt().coerceAtLeast(1)
                com.digitalchopda.shared.network.ApiUrgentFollowupDto(
                    id = inv.id,
                    invoiceNumber = inv.invoiceNumber,
                    customerName = inv.customerName,
                    customerPhone = party?.phone ?: "",
                    balanceDue = inv.balanceDue,
                    daysPending = age
                )
            }
        } else {
            customers.filter { it.balance > 0 }
                .sortedByDescending { it.balance }
                .take(4)
                .map { c ->
                    com.digitalchopda.shared.network.ApiUrgentFollowupDto(
                        id = c.id,
                        invoiceNumber = "Ledger Balance",
                        customerName = c.name,
                        customerPhone = c.phone,
                        balanceDue = c.balance,
                        daysPending = 0
                    )
                }
        }
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val lowStockList: StateFlow<List<com.digitalchopda.shared.network.ApiLowStockItemDto>> = combine(
        rawProducts,
        _dashboardAnalytics
    ) { products, analytics ->
        val serverList = analytics?.lowStockItems
        if (!serverList.isNullOrEmpty()) {
            return@combine serverList
        }
        products.filter { it.stockQuantity <= it.minStockAlert }
            .take(5)
            .map { p ->
                com.digitalchopda.shared.network.ApiLowStockItemDto(
                    id = p.id,
                    name = p.name,
                    sku = p.sku ?: "SKU-${p.id}",
                    stockQuantity = p.stockQuantity,
                    minStockAlert = p.minStockAlert,
                    defaultPrice = p.defaultPrice
                )
            }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var lastSelfFastSyncAtMs: Long = 0L

    @OptIn(kotlinx.coroutines.FlowPreview::class)
    private fun observeRealtimeEvents() {
        viewModelScope.launch {
            com.digitalchopda.shared.core.network.SyncCoordinator.events
                .debounce(350L)
                .collect { event ->
                    val currentId = _activeCompany.value.id
                    if (currentId <= 0L) return@collect
                    if (event.businessId != null && event.businessId > 0L && event.businessId != currentId) {
                        return@collect
                    }
                    // Ignore self-emitted fast_sync echo to prevent double-fetching dashboard data
                    if (event.entity == "fast_sync" && (currentEpochMillis() - lastSelfFastSyncAtMs) < 2_500L) {
                        return@collect
                    }
                    val relevant = event.entity in listOf(
                        "orders", "invoices", "payments", "credit", "contacts", "parties",
                        "products", "purchases", "credit_notes", "debit_notes",
                        "businesses", "business", "settings", "subscription", "fast_sync"
                    )
                    if (!relevant) return@collect
                    if (event.entity in listOf("businesses", "business", "settings", "subscription", "fast_sync")) {
                        try {
                            _activeCompany.value = companyRepository.getActiveCompany()
                        } catch (e: kotlinx.coroutines.CancellationException) {
                            throw e
                        } catch (_: Exception) {}
                    }
                    loadInvoiceStats(currentId)
                    coroutineScope {
                        launch { loadSummaries() }
                        launch { loadAnalytics(_selectedPeriod.value) }
                    }
                }
        }
    }

    private fun hydrateDashboardSnapshots(companyId: Long, period: String) {
        val ts = tokenStorage ?: return
        if (companyId <= 0L) return
        try {
            ts.getPref("dash_summary_$companyId").takeIf { it.isNotBlank() }?.let { raw ->
                _dashboardSummary.value = snapshotJson.decodeFromString<ApiDashboardSummaryResponse>(raw)
            }
        } catch (_: Exception) {}
        try {
            ts.getPref("dash_orders_summary_$companyId").takeIf { it.isNotBlank() }?.let { raw ->
                _ordersSummary.value = snapshotJson.decodeFromString<ApiOrdersSummaryResponse>(raw)
            }
        } catch (_: Exception) {}
        try {
            ts.getPref("dash_analytics_${companyId}_$period").takeIf { it.isNotBlank() }?.let { raw ->
                _dashboardAnalytics.value = snapshotJson.decodeFromString<ApiDashboardAnalyticsResponse>(raw)
            }
        } catch (_: Exception) {}
    }

    init {
        val initialId = _activeCompany.value.id
        if (initialId > 0L) {
            hydrateDashboardSnapshots(initialId, _selectedPeriod.value)
        }
        viewModelScope.launch {
            companyRepository.getActiveCompanyFlow().collect { company ->
                if (company != null) {
                    val prevId = _activeCompany.value.id
                    _activeCompany.value = company
                    if (prevId != company.id) {
                        _dashboardSummary.value = null
                        _ordersSummary.value = null
                        _dashboardAnalytics.value = null
                        hydrateDashboardSnapshots(company.id, _selectedPeriod.value)
                    }
                    loadInvoiceStats(company.id)
                    if (prevId != company.id) {
                        coroutineScope {
                            launch { loadSummaries() }
                            launch { loadAnalytics(_selectedPeriod.value) }
                        }
                    }
                }
            }
        }
        observeRealtimeEvents()
    }

    fun setPeriod(period: String) {
        _selectedPeriod.value = period
        val companyId = _activeCompany.value.id
        val ts = tokenStorage
        var hydrated = false
        if (companyId > 0L && ts != null) {
            try {
                ts.getPref("dash_analytics_${companyId}_$period").takeIf { it.isNotBlank() }?.let { raw ->
                    val decoded = snapshotJson.decodeFromString<ApiDashboardAnalyticsResponse>(raw)
                    if (decoded.period == period) {
                        _dashboardAnalytics.value = decoded
                        hydrated = true
                    }
                }
            } catch (_: Exception) {}
        }
        if (!hydrated && _dashboardAnalytics.value?.period != period) {
            _dashboardAnalytics.value = null
        }
        viewModelScope.launch {
            loadAnalytics(period)
        }
    }

    var onFullSyncRequested: (suspend (Long) -> Unit)? = null

    fun refresh() {
        viewModelScope.launch {
            try {
                val company = companyRepository.getActiveCompany()
                _activeCompany.value = company
                loadInvoiceStats(company.id)
                coroutineScope {
                    launch { loadSummaries() }
                    launch { loadAnalytics(_selectedPeriod.value) }
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                platformLog("e", "DashboardViewModel", "Error in refresh()" + ": " + (e.message ?: ""))
            }
        }
    }

    private suspend fun loadSummaries() {
        try {
            coroutineScope {
                // Fast cached bootstrap (3ms-55ms) paints counts/low-stock immediately; fall back to fetchOrdersSummary only if bootstrap is unavailable
                launch {
                    val boot = billingRepository.fetchDashboardBootstrap(_selectedPeriod.value)
                    val qs = boot?.quickStats
                    val ord = if (qs != null) {
                        ApiOrdersSummaryResponse(
                            paymentPending = qs.paymentPending,
                            readyToDispatch = qs.readyToDispatch,
                            notDispatched = qs.notDispatched,
                            dispatched = qs.dispatched,
                            delivered = qs.delivered,
                            totalOrders = qs.totalInvoices
                        )
                    } else {
                        billingRepository.fetchOrdersSummary()
                    }
                    if (ord != null) {
                        _ordersSummary.value = ord
                        val cid = _activeCompany.value.id
                        if (cid > 0L) {
                            runCatching { tokenStorage?.putPref("dash_orders_summary_$cid", snapshotJson.encodeToString(ord)) }
                        }
                    }
                }
                launch {
                    val sum = billingRepository.fetchDashboardSummary()
                    if (sum != null) {
                        _dashboardSummary.value = sum
                        val cid = _activeCompany.value.id
                        if (cid > 0L) {
                            runCatching { tokenStorage?.putPref("dash_summary_$cid", snapshotJson.encodeToString(sum)) }
                        }
                    }
                }
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            platformLog("e", "DashboardViewModel", "Error in loadSummaries()" + ": " + (e.message ?: ""))
        }
    }

    private suspend fun loadAnalytics(period: String) {
        try {
            val res = billingRepository.fetchDashboardAnalytics(period)
            if (res != null) {
                _dashboardAnalytics.value = res
                val cid = _activeCompany.value.id
                if (cid > 0L) {
                    runCatching { tokenStorage?.putPref("dash_analytics_${cid}_$period", snapshotJson.encodeToString(res)) }
                }
            }
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            platformLog("e", "DashboardViewModel", "Error in loadAnalytics()" + ": " + (e.message ?: ""))
        }
    }

    private suspend fun loadInvoiceStats(companyId: Long) {
        try {
            val invoices = billingRepository.getRecentInvoices(companyId, limit = 10)
            _recentInvoices.value = invoices
            _totalSales.value = billingRepository.getTotalSales(companyId)
            _invoiceCount.value = billingRepository.getInvoiceCount(companyId)
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            platformLog("e", "DashboardViewModel", "Error in loadInvoiceStats()" + ": " + (e.message ?: ""))
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setPartyFilter(filter: String) {
        _partyFilter.value = filter
    }

    fun addQuickVoucher(
        partyName: String,
        amount: Double,
        isJama: Boolean,
        note: String
    ) {
        viewModelScope.launch {
            try {
                val companyId = _activeCompany.value.id
                val cleanName = partyName.trim()
                val currentList = rawCustomers.value
                val existing = currentList.firstOrNull { it.name.equals(cleanName, ignoreCase = true) }
                val targetCustomerId = if (existing != null) {
                    existing.id
                } else {
                    customerRepository.addCustomer(
                        CustomerEntity(
                            companyId = companyId,
                            name = cleanName,
                            phone = "",
                            balance = 0.0,
                            address = note
                        )
                    )
                }

                customerRepository.recordPayment(
                    companyId = companyId,
                    customerId = targetCustomerId,
                    amount = amount,
                    isJama = isJama,
                    paymentMode = "cash",
                    notes = note.ifBlank { if (isJama) "Quick Entry (You Got)" else "Quick Entry (You Gave)" }
                )
                runCatching { billingRepository.syncPaymentsFromFastSync(companyId) }
                runCatching { customerRepository.syncContactsWithServer(companyId) }
                refresh()
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                platformLog("e", "DashboardViewModel", "Error in addQuickVoucher()" + ": " + (e.message ?: ""))
            }
        }
    }

    fun syncData() {
        if (_isSyncing.value) return
        viewModelScope.launch {
            _isSyncing.value = true
            try {
                val companyId = _activeCompany.value.id
                val unifiedSync = onFullSyncRequested
                if (unifiedSync != null) {
                    // Single-flight unified /fast-sync (replaces redundant 4x parallel /fast-sync + /orders + /contacts + /products bomb)
                    unifiedSync.invoke(companyId)
                } else {
                    customerRepository.syncPendingContacts(companyId)
                    billingRepository.syncPendingInvoices()
                    billingRepository.syncPendingPayments()
                    runCatching { billingRepository.syncPaymentsFromFastSync(companyId) }
                }
                lastSelfFastSyncAtMs = currentEpochMillis()
                com.digitalchopda.shared.core.network.SyncCoordinator.markFastSynced(companyId)
                refresh()
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (_: Exception) {
            } finally {
                _isSyncing.value = false
            }
        }
    }

    companion object {
        fun computeOfflineRevenueChart(period: String, invoices: List<InvoiceEntity>): RevenueChartData {
            val nowMs = currentEpochMillis()
            val points = mutableListOf<RevenueChartPoint>()
            var runningBilled = 0.0
            var runningCollected = 0.0
            var runningInvoices = 0

            fun paidForInvoice(inv: InvoiceEntity): Double =
                if (inv.status.equals("PAID", ignoreCase = true)) inv.grandTotal else inv.paidAmount.coerceAtLeast(0.0)

            when (period) {
                "5d" -> {
                    for (i in 4 downTo 0) {
                        val (dayStart, dayEnd) = platformDayWindow(i)

                        val bucketInvoices = invoices.filter { it.createdAt in dayStart..dayEnd }
                        val billed = bucketInvoices.sumOf { it.grandTotal }
                        val collected = bucketInvoices.sumOf(::paidForInvoice)
                        val count = bucketInvoices.size
                        runningBilled += billed
                        runningCollected += collected
                        runningInvoices += count

                        points.add(
                            RevenueChartPoint(
                                date = com.digitalchopda.shared.util.DateTimeUtils.formatIsoDate(dayStart),
                                label = com.digitalchopda.shared.util.DateTimeUtils.formatDayMonth(dayStart),
                                billed = billed,
                                collected = collected,
                                invoicesCount = count
                            )
                        )
                    }
                }
                "30d" -> {
                    for (i in 5 downTo 0) {
                        val startDaysAgo = (i + 1) * 5
                        val endDaysAgo = i * 5
                        val endMillis = nowMs - (endDaysAgo * 86400000L)
                        val startMillis = nowMs - (startDaysAgo * 86400000L)

                        val bucketInvoices = invoices.filter { it.createdAt in startMillis..endMillis }
                        val billed = bucketInvoices.sumOf { it.grandTotal }
                        val collected = bucketInvoices.sumOf(::paidForInvoice)
                        val count = bucketInvoices.size
                        runningBilled += billed
                        runningCollected += collected
                        runningInvoices += count

                        points.add(
                            RevenueChartPoint(
                                date = com.digitalchopda.shared.util.DateTimeUtils.formatIsoDate(endMillis),
                                label = com.digitalchopda.shared.util.DateTimeUtils.formatDayMonth(endMillis),
                                billed = billed,
                                collected = collected,
                                invoicesCount = count
                            )
                        )
                    }
                }
                "3m" -> {
                    for (i in 5 downTo 0) {
                        val endMillis = nowMs - (i * 15L * 86400000L)
                        val startMillis = endMillis - (15L * 86400000L)

                        val bucketInvoices = invoices.filter { it.createdAt in startMillis..endMillis }
                        val billed = bucketInvoices.sumOf { it.grandTotal }
                        val collected = bucketInvoices.sumOf(::paidForInvoice)
                        val count = bucketInvoices.size
                        runningBilled += billed
                        runningCollected += collected
                        runningInvoices += count

                        points.add(
                            RevenueChartPoint(
                                date = com.digitalchopda.shared.util.DateTimeUtils.formatIsoDate(endMillis),
                                label = com.digitalchopda.shared.util.DateTimeUtils.formatDayMonth(endMillis),
                                billed = billed,
                                collected = collected,
                                invoicesCount = count
                            )
                        )
                    }
                }
                "1y" -> {
                    for (i in 11 downTo 0) {
                        val (monthStart, monthEnd) = platformMonthWindow(i)

                        val bucketInvoices = invoices.filter { it.createdAt in monthStart..monthEnd }
                        val billed = bucketInvoices.sumOf { it.grandTotal }
                        val collected = bucketInvoices.sumOf(::paidForInvoice)
                        val count = bucketInvoices.size
                        runningBilled += billed
                        runningCollected += collected
                        runningInvoices += count

                        points.add(
                            RevenueChartPoint(
                                date = com.digitalchopda.shared.util.DateTimeUtils.formatIsoMonth(monthStart),
                                label = com.digitalchopda.shared.util.DateTimeUtils.formatMonthShort(monthStart),
                                billed = billed,
                                collected = collected,
                                invoicesCount = count
                            )
                        )
                    }
                }
                "6m" -> {
                    for (i in 5 downTo 0) {
                        val (monthStart, monthEnd) = platformMonthWindow(i)
                        val bucketInvoices = invoices.filter { it.createdAt in monthStart..monthEnd }
                        val billed = bucketInvoices.sumOf { it.grandTotal }
                        val collected = bucketInvoices.sumOf(::paidForInvoice)
                        val count = bucketInvoices.size
                        runningBilled += billed
                        runningCollected += collected
                        runningInvoices += count

                        points.add(
                            RevenueChartPoint(
                                date = com.digitalchopda.shared.util.DateTimeUtils.formatIsoMonth(monthStart),
                                label = com.digitalchopda.shared.util.DateTimeUtils.formatMonthShort(monthStart),
                                billed = billed,
                                collected = collected,
                                invoicesCount = count
                            )
                        )
                    }
                }
                else -> {
                    val nowMs = com.digitalchopda.shared.currentEpochMillis()
                    val (mStart, _) = platformMonthWindow(0)
                    points.addAll(
                        listOf(
                            RevenueChartPoint(
                                date = com.digitalchopda.shared.util.DateTimeUtils.formatIsoMonth(mStart),
                                label = com.digitalchopda.shared.util.DateTimeUtils.formatMonthShort(mStart),
                                billed = 0.0,
                                collected = 0.0,
                                invoicesCount = 0
                            ),
                            RevenueChartPoint(
                                date = com.digitalchopda.shared.util.DateTimeUtils.formatIsoMonth(nowMs),
                                label = "Now",
                                billed = 0.0,
                                collected = 0.0,
                                invoicesCount = 0
                            )
                        )
                    )
                }
            }

            val activeOnlyInvoices = invoices.filter { it.status.uppercase() !in setOf("VOID", "VOIDED", "CANCELLED", "CANCELED", "DRAFT") }
            val totalB = if (runningBilled > 0) runningBilled else activeOnlyInvoices.sumOf { it.grandTotal }
            val totalCol = if (runningBilled > 0 || runningCollected > 0) runningCollected else activeOnlyInvoices.sumOf(::paidForInvoice)
            val totalC = if (runningInvoices > 0) runningInvoices else activeOnlyInvoices.size
            val avg = if (totalC > 0) totalB / totalC else 0.0

            return RevenueChartData(
                period = period,
                totalBilled = totalB,
                totalCollected = totalCol,
                netCashFlow = totalCol - totalB,
                totalInvoices = totalC,
                averageTicket = avg,
                points = points
            )
        }

        fun calculateReceivablesAging(
            total: Double,
            invoices: List<InvoiceEntity>,
            customers: List<CustomerEntity>
        ): AgingReport {
            if (total <= 0.0) {
                return AgingReport(0.0, 0.0, 0.0, 0f, 0f, defaultAgingBuckets())
            }

            val dueInvoices = invoices.filter {
                val st = it.status.uppercase()
                st !in setOf("PAID", "VOID", "VOIDED", "CANCELLED", "CANCELED", "DRAFT") && it.balanceDue > 0
            }
            var b1to15 = 0.0
            var b16to30 = 0.0
            var b31to45 = 0.0
            var bAbove45 = 0.0
            var current = 0.0

            if (dueInvoices.isNotEmpty()) {
                val now = currentEpochMillis()
                for (inv in dueInvoices) {
                    val ageDays = ((now - inv.createdAt) / 86400000L).toInt()
                    when {
                        ageDays <= 0 -> current += inv.balanceDue
                        ageDays in 1..15 -> b1to15 += inv.balanceDue
                        ageDays in 16..30 -> b16to30 += inv.balanceDue
                        ageDays in 31..45 -> b31to45 += inv.balanceDue
                        else -> bAbove45 += inv.balanceDue
                    }
                }
            } else {
                // No unpaid dated invoices in Room (e.g. opening credit balances): treat as current without synthetic percentages
                current = total
            }

            val rawOverdue = b1to15 + b16to30 + b31to45 + bAbove45
            val rawTotal = current + rawOverdue
            val scale = if (rawTotal > total && rawTotal > 0.0) total / rawTotal else 1.0
            val adjCurrent = current * scale
            val adjB1to15 = b1to15 * scale
            val adjB16to30 = b16to30 * scale
            val adjB31to45 = b31to45 * scale
            val adjBAbove45 = bAbove45 * scale
            val adjB45Plus = adjBAbove45
            val overdue = adjB1to15 + adjB16to30 + adjB31to45 + adjB45Plus
            val uninvoicedCurrentGap = if (total > adjCurrent + overdue) (total - (adjCurrent + overdue)) else 0.0
            val reconciledCurrent = adjCurrent + uninvoicedCurrentGap
            val displayTotal = if (total > 0.0) total else (reconciledCurrent + overdue)
            val safeTotal = displayTotal.coerceAtLeast(1.0)
            val curPct = ((reconciledCurrent / safeTotal) * 100).toFloat().coerceIn(0f, 100f)
            val overPct = ((overdue / safeTotal) * 100).toFloat().coerceIn(0f, 100f)

            val buckets = listOf(
                AgingBucket("1 - 15 Days", adjB1to15, if (overdue > 0) ((adjB1to15 / overdue) * 100).toFloat().coerceIn(0f, 100f) else 0f),
                AgingBucket("16 - 30 Days", adjB16to30, if (overdue > 0) ((adjB16to30 / overdue) * 100).toFloat().coerceIn(0f, 100f) else 0f),
                AgingBucket("31 - 45 Days", adjB31to45, if (overdue > 0) ((adjB31to45 / overdue) * 100).toFloat().coerceIn(0f, 100f) else 0f),
                AgingBucket("> 45 Days", adjB45Plus, if (overdue > 0) ((adjB45Plus / overdue) * 100).toFloat().coerceIn(0f, 100f) else 0f)
            )

            return AgingReport(
                total = displayTotal,
                current = reconciledCurrent,
                overdue = overdue,
                currentPercentage = curPct,
                overduePercentage = overPct,
                buckets = buckets
            )
        }

        fun calculatePayablesAging(
            total: Double,
            customers: List<CustomerEntity>,
            purchases: List<Purchase> = emptyList()
        ): AgingReport {
            if (total <= 0.0) {
                return AgingReport(0.0, 0.0, 0.0, 0f, 0f, defaultAgingBuckets())
            }

            val duePurchases = purchases.filter {
                val st = it.paymentStatus.uppercase()
                val due = (it.grandTotal - it.paidAmount).coerceAtLeast(0.0)
                st !in setOf("PAID", "VOID", "VOIDED", "CANCELLED", "CANCELED", "DRAFT") && due > 0.01
            }

            var current = 0.0
            var b1to15 = 0.0
            var b16to30 = 0.0
            var b31to45 = 0.0
            var bAbove45 = 0.0

            if (duePurchases.isNotEmpty()) {
                val now = currentEpochMillis()
                for (p in duePurchases) {
                    val due = (p.grandTotal - p.paidAmount).coerceAtLeast(0.0)
                    val refDate = if (p.purchaseDate > 0L) p.purchaseDate else p.createdAt
                    val ageDays = ((now - refDate) / 86400000L).toInt()
                    when {
                        ageDays <= 0 -> current += due
                        ageDays in 1..15 -> b1to15 += due
                        ageDays in 16..30 -> b16to30 += due
                        ageDays in 31..45 -> b31to45 += due
                        else -> bAbove45 += due
                    }
                }
            } else {
                // No unpaid dated purchase bills in Room (e.g. opening payable balance)
                current = total
            }

            val rawOverdue = b1to15 + b16to30 + b31to45 + bAbove45
            val rawTotal = current + rawOverdue
            val scale = if (rawTotal > total && rawTotal > 0.0) total / rawTotal else 1.0
            val adjCurrent = current * scale
            val adjB1to15 = b1to15 * scale
            val adjB16to30 = b16to30 * scale
            val adjB31to45 = b31to45 * scale
            val adjBAbove45 = bAbove45 * scale
            val adjB45Plus = adjBAbove45
            val overdue = adjB1to15 + adjB16to30 + adjB31to45 + adjB45Plus
            val uninvoicedCurrentGap = if (total > adjCurrent + overdue) (total - (adjCurrent + overdue)) else 0.0
            val reconciledCurrent = adjCurrent + uninvoicedCurrentGap
            val displayTotal = if (total > 0.0) total else (reconciledCurrent + overdue)
            val safeTotal = displayTotal.coerceAtLeast(1.0)
            val curPct = ((reconciledCurrent / safeTotal) * 100).toFloat().coerceIn(0f, 100f)
            val overPct = ((overdue / safeTotal) * 100).toFloat().coerceIn(0f, 100f)

            val buckets = listOf(
                AgingBucket("1 - 15 Days", adjB1to15, if (overdue > 0) ((adjB1to15 / overdue) * 100).toFloat().coerceIn(0f, 100f) else 0f),
                AgingBucket("16 - 30 Days", adjB16to30, if (overdue > 0) ((adjB16to30 / overdue) * 100).toFloat().coerceIn(0f, 100f) else 0f),
                AgingBucket("31 - 45 Days", adjB31to45, if (overdue > 0) ((adjB31to45 / overdue) * 100).toFloat().coerceIn(0f, 100f) else 0f),
                AgingBucket("> 45 Days", adjB45Plus, if (overdue > 0) ((adjB45Plus / overdue) * 100).toFloat().coerceIn(0f, 100f) else 0f)
            )

            return AgingReport(
                total = displayTotal,
                current = reconciledCurrent,
                overdue = overdue,
                currentPercentage = curPct,
                overduePercentage = overPct,
                buckets = buckets
            )
        }

        fun defaultAgingBuckets(): List<AgingBucket> = listOf(
            AgingBucket("1 - 15 Days", 0.0, 0f),
            AgingBucket("16 - 30 Days", 0.0, 0f),
            AgingBucket("31 - 45 Days", 0.0, 0f),
            AgingBucket("> 45 Days", 0.0, 0f)
        )
    }
}