package com.digitalchopda.shared.presentation.billing

import com.digitalchopda.shared.LocalChopdaContainer
import com.digitalchopda.shared.PlatformBackHandler
import com.digitalchopda.shared.PdfScratchStorage
import com.digitalchopda.shared.platformFormatDate
import com.digitalchopda.shared.platformLog
import kotlinx.serialization.json.JsonPrimitive
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import com.digitalchopda.shared.network.InstantNetworkSyncMonitor
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.AssignmentReturn
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.LocalShipping
import com.digitalchopda.shared.core.designsystem.ChopdaConfirmDialog
import com.digitalchopda.shared.core.designsystem.ChopdaModalDialog
import com.digitalchopda.shared.core.designsystem.EmptyStateCard
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalchopda.shared.core.designsystem.BorderStrokeDark
import com.digitalchopda.shared.core.designsystem.BrandAccentSoft
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk
import com.digitalchopda.shared.core.designsystem.ChopdaOfflineBanner
import com.digitalchopda.shared.core.designsystem.ChopdaStatusChip
import com.digitalchopda.shared.core.designsystem.ChopdaTone
import com.digitalchopda.shared.core.designsystem.DeepObsidianCanvas
import com.digitalchopda.shared.core.designsystem.ElevatedSlate
import com.digitalchopda.shared.core.designsystem.EmeraldJama
import com.digitalchopda.shared.core.designsystem.EmeraldJamaBg
import com.digitalchopda.shared.core.designsystem.MidnightCardSurface
import com.digitalchopda.shared.core.designsystem.RubyUdhar
import com.digitalchopda.shared.core.designsystem.RubyUdharBg
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextPrimary
import com.digitalchopda.shared.core.designsystem.TextSubtle
import com.digitalchopda.shared.core.designsystem.TextWhite
import com.digitalchopda.shared.core.designsystem.WarningAmber
import com.digitalchopda.shared.core.designsystem.bouncyClick
import com.digitalchopda.shared.core.designsystem.getAvatarColors
import com.digitalchopda.shared.data.local.entity.CreditNoteEntity
import com.digitalchopda.shared.data.local.entity.InvoiceEntity
import com.digitalchopda.shared.data.local.entity.QuotationEntity
import com.digitalchopda.shared.data.repository.BillingRepository
import com.digitalchopda.shared.data.repository.CompanyRepository
import com.digitalchopda.shared.data.repository.CreditNoteRepository
import com.digitalchopda.shared.data.repository.CustomerRepository
import com.digitalchopda.shared.data.repository.PurchaseRepository
import com.digitalchopda.shared.data.repository.QuotationRepository
import com.digitalchopda.shared.domain.model.Company
import com.digitalchopda.shared.domain.model.Purchase
import com.digitalchopda.shared.presentation.party.RecordPurchaseDialog
import com.digitalchopda.shared.util.CurrencyFormatter
import kotlinx.coroutines.flow.debounce

/**
 * 🧾 Dedicated Billing & Documents Hub (Tab 2)
 *
 * Provides dedicated separated sections for:
 * 1. Invoices (Tax Invoices) -> with "+ New Invoice" button
 * 2. Quotations (Estimates) -> with "+ New Quotation" button
 * 3. Sales Returns (Credit Notes) -> with "+ New Sales Return" button
 * 4. Purchases (Inward Cargo / Bills) -> with "+ Record Purchase Bill" button
 *
 * Tapping any document row opens the dedicated DocumentDetailScreen with line items, tax breakdown,
 * Edit action, and See as PDF action.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillingHubScreen(
    companyRepository: CompanyRepository,
    billingRepository: BillingRepository,
    quotationRepository: QuotationRepository,
    creditNoteRepository: CreditNoteRepository,
    customerRepository: CustomerRepository,
    purchaseRepository: PurchaseRepository? = null,
    pdfStorage: PdfScratchStorage? = null,
    onNavigateToCreateInvoice: () -> Unit,
    onNavigateToCreateQuotation: () -> Unit,
    onConvertStorefrontOrderToInvoice: (storefrontOrderId: Long, partyId: Long, partyName: String, partyPhone: String) -> Unit = { _, _, _, _ -> },
    onNavigateToCreateCreditNote: () -> Unit = {},
    onNavigateToRecordPurchase: () -> Unit = {},
    onNavigateToEditPurchase: (Long) -> Unit = {},
    onNavigateToClonePurchase: (Long) -> Unit = {},
    onOpenSubscriptionModal: () -> Unit = {},
    onNavigateToDocumentDetail: (docType: String, docId: Long) -> Unit,
    onNavigateToPdfViewer: (filePath: String, invoiceId: Long, customerName: String, customerPhone: String, invoiceNumber: String) -> Unit,
    onNavigateToPaymentDetail: (paymentId: Long) -> Unit = {}
) {
    val container = LocalChopdaContainer.current
    val resolvedPdfStorage = pdfStorage ?: container.pdfStorage
    val activeCompanyFlowVal by remember { companyRepository.getActiveCompanyFlow() }.collectAsState(initial = companyRepository.cachedActiveCompany)
    val activeCompanyId = activeCompanyFlowVal?.id ?: 0L
    val activeCompany = activeCompanyFlowVal ?: remember {
        Company(
            id = 0L,
            firmName = "Loading...",
            ownerName = "Owner",
            isActive = true
        )
    }
    val coroutineScope = rememberCoroutineScope()
    var isSyncing by remember { mutableStateOf(false) }

    var selectedSection by rememberSaveable { mutableIntStateOf(-1) } // -1: Hub Menu, 0: Invoices, 1: Quotations, 2: Sales Returns, 3: Purchases, 4: Payments In
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var invoiceFilter by rememberSaveable { mutableStateOf("ALL") } // ALL, PAID, UNPAID, CHALLANS
    var paymentModeFilter by rememberSaveable { mutableStateOf("ALL") } // ALL, CASH, UPI, BANK
    var paymentsSubTab by rememberSaveable { mutableStateOf("IN") } // IN, OUT
    var quotationSubFilter by rememberSaveable { mutableStateOf("ALL") } // ALL, QUOTATION, PROFORMA, PORTAL
    var returnsSubTab by rememberSaveable { mutableStateOf("CN") } // CN, DN
    var purchasesSubTab by rememberSaveable { mutableStateOf("BILLS") } // BILLS, PO

    var showCreateCreditNoteDialog by remember { mutableStateOf(false) }
    var showRecordPurchaseDialog by remember { mutableStateOf(false) }
    var selectedPurchaseForDetail by remember { mutableStateOf<Purchase?>(null) }
    var supplierForQuickPaymentOut by remember { mutableStateOf<com.digitalchopda.shared.data.local.entity.CustomerEntity?>(null) }
    var showPickSupplierForPayoutDialog by remember { mutableStateOf(false) }
    var serverChallans by remember { mutableStateOf<List<com.digitalchopda.shared.network.ApiDeliveryChallanDto>>(emptyList()) }
    var serverPurchaseOrders by remember { mutableStateOf<List<com.digitalchopda.shared.network.ApiPurchaseOrderDto>>(emptyList()) }
    var serverDebitNotes by remember { mutableStateOf<List<com.digitalchopda.shared.network.ApiDebitNoteDto>>(emptyList()) }
    var challanToConvert by remember { mutableStateOf<com.digitalchopda.shared.network.ApiDeliveryChallanDto?>(null) }
    var poToReceiveGrn by remember { mutableStateOf<com.digitalchopda.shared.network.ApiPurchaseOrderDto?>(null) }
    var showCreatePoDialog by remember { mutableStateOf(false) }
    var showCreateDebitNoteDialog by remember { mutableStateOf(false) }
    var selectedDebitNoteForDetail by remember { mutableStateOf<com.digitalchopda.shared.network.ApiDebitNoteDto?>(null) }
    var debitNoteToDelete by remember { mutableStateOf<com.digitalchopda.shared.network.ApiDebitNoteDto?>(null) }
    var purchaseToPay by remember { mutableStateOf<Purchase?>(null) }
    var showCreateChallanDialog by remember { mutableStateOf(false) }
    var challanToEdit by remember { mutableStateOf<com.digitalchopda.shared.network.ApiDeliveryChallanDto?>(null) }
    var purchaseToDelete by remember { mutableStateOf<Purchase?>(null) }
    var challanToDelete by remember { mutableStateOf<com.digitalchopda.shared.network.ApiDeliveryChallanDto?>(null) }
    var portalSubmissions by remember { mutableStateOf<List<com.digitalchopda.shared.network.ApiPortalPaymentSubmissionDto>>(emptyList()) }
    var currentPosShift by remember { mutableStateOf<com.digitalchopda.shared.network.ApiPosShiftDto?>(null) }
    var showPosShiftModal by remember { mutableStateOf(false) }
    var lockedFeatureTitle by remember { mutableStateOf<String?>(null) }
    var lockedFeatureDesc by remember { mutableStateOf("") }
    var purchaseDeleteImpact by remember { mutableStateOf<com.digitalchopda.shared.network.ApiPurchaseImpactResponse?>(null) }
    var showPurchaseDeleteBlockedDialog by remember { mutableStateOf(false) }
    var showPurchaseDeleteSettlementDialog by remember { mutableStateOf(false) }
    var showPurchaseDeleteConfirmDialog by remember { mutableStateOf(false) }

    var storefrontOrders by remember { mutableStateOf<List<com.digitalchopda.shared.network.ApiStorefrontOrderDto>>(emptyList()) }
    var storefrontSummary by remember { mutableStateOf(com.digitalchopda.shared.network.ApiStorefrontOrdersSummaryDto()) }
    var storefrontFilter by rememberSaveable { mutableStateOf("ALL") }
    var selectedStorefrontOrder by remember { mutableStateOf<com.digitalchopda.shared.network.ApiStorefrontOrderDto?>(null) }
    var storefrontOrderForPartyAssign by remember { mutableStateOf<com.digitalchopda.shared.network.ApiStorefrontOrderDto?>(null) }
    var isLoadingStorefront by remember { mutableStateOf(false) }
    var isStorefrontActionBusy by remember { mutableStateOf(false) }

    fun reloadStorefrontOrders() {
        if (activeCompanyId <= 0L) return
        coroutineScope.launch(kotlinx.coroutines.Dispatchers.Default) {
            isLoadingStorefront = true
            billingRepository.fetchStorefrontOrders().getOrNull()?.let { resp ->
                storefrontOrders = resp.orders
                storefrontSummary = resp.summary
            }
            isLoadingStorefront = false
        }
    }

    fun reloadCloudLogistics() {
        if (purchaseRepository == null) return
        coroutineScope.launch(kotlinx.coroutines.Dispatchers.Default) {
            purchaseRepository.syncPurchasesWithServer(activeCompanyId)
            purchaseRepository.fetchDeliveryChallans().getOrNull()?.let { serverChallans = it }
            purchaseRepository.syncPurchaseOrders(activeCompanyId).getOrNull()?.let { serverPurchaseOrders = it }
            purchaseRepository.syncDebitNotes(activeCompanyId).getOrNull()?.let { serverDebitNotes = it }
            customerRepository.fetchPortalPaymentSubmissions("pending_verification").getOrNull()?.let { portalSubmissions = it }
            try {
                val sRes = container.apiService.getCurrentPosShift()
                if (sRes.isSuccessful) {
                    val env = sRes.body()
                    currentPosShift = if (env?.hasOpenShift == false) null else env?.shift
                }
            } catch (_: Exception) {}
        }
    }

    LaunchedEffect(activeCompanyId) {
        if (activeCompanyId > 0L) {
            coroutineScope.launch(kotlinx.coroutines.Dispatchers.Default) {
                try {
                    if (com.digitalchopda.shared.core.network.SyncCoordinator.shouldSyncScreenEntry("invoices:$activeCompanyId")) {
                        billingRepository.syncInvoicesWithServer(activeCompanyId)
                    }
                    if (com.digitalchopda.shared.core.network.SyncCoordinator.shouldSyncScreenEntry("quotations:$activeCompanyId")) {
                        quotationRepository.syncQuotationsWithServer(activeCompanyId)
                    }
                    if (com.digitalchopda.shared.core.network.SyncCoordinator.shouldSyncScreenEntry("creditNotes:$activeCompanyId")) {
                        creditNoteRepository.syncCreditNotesWithServer(activeCompanyId)
                    }
                    if (purchaseRepository != null && com.digitalchopda.shared.core.network.SyncCoordinator.shouldSyncScreenEntry("purchases:$activeCompanyId")) {
                        purchaseRepository.syncPurchasesWithServer(activeCompanyId)
                    }
                    if (purchaseRepository != null && com.digitalchopda.shared.core.network.SyncCoordinator.shouldSyncScreenEntry("logistics:$activeCompanyId")) {
                        purchaseRepository.fetchDeliveryChallans().getOrNull()?.let { serverChallans = it }
                        purchaseRepository.syncPurchaseOrders(activeCompanyId).getOrNull()?.let { serverPurchaseOrders = it }
                        purchaseRepository.syncDebitNotes(activeCompanyId).getOrNull()?.let { serverDebitNotes = it }
                    }
                    if (com.digitalchopda.shared.core.network.SyncCoordinator.shouldSyncScreenEntry("storefront:$activeCompanyId")) {
                        billingRepository.fetchStorefrontOrders().getOrNull()?.let { resp ->
                            storefrontOrders = resp.orders
                            storefrontSummary = resp.summary
                        }
                    }
                } catch (e: Exception) {
                    platformLog("w", "BillingHubScreen", "Screen-entry delta sync note: ${e.message}")
                }
            }
        }
    }

    @OptIn(kotlinx.coroutines.FlowPreview::class)
    LaunchedEffect(purchaseRepository, activeCompanyId) {
        if (purchaseRepository == null || activeCompanyId <= 0L) return@LaunchedEffect
        com.digitalchopda.shared.core.network.SyncCoordinator.events
            .debounce(300L)
            .collect { event ->
                when (event.entity) {
                    "delivery_challans", "purchase_orders", "debit_notes", "purchases", "orders", "businesses", "fast_sync" -> {
                        reloadCloudLogistics()
                    }
                    "storefront_orders" -> {
                        reloadStorefrontOrders()
                    }
                }
            }
    }

    val invoices by remember(activeCompanyId) { billingRepository.getInvoicesForCompany(activeCompanyId) }.collectAsState(initial = emptyList())
    val quotations by remember(activeCompanyId) { quotationRepository.getQuotationsForCompany(activeCompanyId) }.collectAsState(initial = emptyList())
    val creditNotes by remember(activeCompanyId) { creditNoteRepository.getCreditNotesForCompany(activeCompanyId) }.collectAsState(initial = emptyList())
    val purchases by remember(activeCompanyId) { purchaseRepository?.getPurchasesForCompany(activeCompanyId) ?: kotlinx.coroutines.flow.flowOf(emptyList()) }.collectAsState(initial = emptyList())
    val customers by remember(activeCompanyId) { customerRepository.getCustomers(activeCompanyId) }.collectAsState(initial = emptyList())
    val pendingSyncCount by remember { billingRepository.observePendingSyncCount() }.collectAsState(initial = 0)
    val isOnline by InstantNetworkSyncMonitor.isOnline.collectAsState()
    val isSyncingOutbox by InstantNetworkSyncMonitor.isSyncing.collectAsState()
    var isPullRefreshing by remember { mutableStateOf(false) }

    fun triggerBillingRefresh() {
        if (activeCompanyId <= 0L || isPullRefreshing) return
        container.syncTrigger.triggerImmediateSync()
        isPullRefreshing = true
        coroutineScope.launch(kotlinx.coroutines.Dispatchers.Default) {
            try {
                runCatching { billingRepository.syncInvoicesWithServer(activeCompanyId) }
                runCatching { quotationRepository.syncQuotationsWithServer(activeCompanyId) }
                runCatching { creditNoteRepository.syncCreditNotesWithServer(activeCompanyId) }
                runCatching { purchaseRepository?.syncPurchasesWithServer(activeCompanyId) }
                if (purchaseRepository != null) {
                    runCatching { purchaseRepository.fetchDeliveryChallans().getOrNull()?.let { serverChallans = it } }
                    runCatching { purchaseRepository.syncPurchaseOrders().getOrNull()?.let { serverPurchaseOrders = it } }
                    runCatching { purchaseRepository.syncDebitNotes().getOrNull()?.let { serverDebitNotes = it } }
                }
                runCatching {
                    billingRepository.fetchStorefrontOrders().getOrNull()?.let { resp ->
                        storefrontOrders = resp.orders
                        storefrontSummary = resp.summary
                    }
                }
                runCatching {
                    customerRepository.fetchPortalPaymentSubmissions("pending_verification").getOrNull()?.let { portalSubmissions = it }
                }
            } finally {
                isPullRefreshing = false
            }
        }
    }

    val invoiceListState = rememberLazyListState()
    val focusManager = LocalFocusManager.current
    LaunchedEffect(invoiceListState.isScrollInProgress) {
        if (invoiceListState.isScrollInProgress) {
            focusManager.clearFocus()
        }
    }

    val allPayments by remember(activeCompanyId) {
        billingRepository.getPaymentsForCompany(activeCompanyId)
    }.collectAsState(initial = emptyList())
    val receivedPayments = remember(allPayments) {
        allPayments.filter { it.isJama }
    }
    val paymentsOut = remember(allPayments) {
        allPayments.filter { !it.isJama }
    }
    val activePaymentsSource = if (paymentsSubTab == "OUT") paymentsOut else receivedPayments
    val filteredPayments = remember(activePaymentsSource, searchQuery, paymentModeFilter) {
        activePaymentsSource.filter { p ->
            val matchesQuery = searchQuery.isBlank() ||
                p.receiptNumber.contains(searchQuery, ignoreCase = true) ||
                p.customerName.contains(searchQuery, ignoreCase = true) ||
                p.customerPhone.contains(searchQuery) ||
                p.invoiceNumber.contains(searchQuery, ignoreCase = true)
            val mode = p.paymentMode.uppercase()
            val matchesMode = when (paymentModeFilter) {
                "CASH" -> mode == "CASH"
                "UPI" -> mode == "UPI"
                "BANK" -> mode == "BANK" || mode == "BANK_TRANSFER" || mode == "CHEQUE"
                else -> true
            }
            matchesQuery && matchesMode
        }
    }

    // Aggregate statistics
    val totalInvoiced = remember(invoices) { invoices.sumOf { it.grandTotal } }
    val totalPaid = remember(invoices) { invoices.sumOf { (it.grandTotal - it.balanceDue).coerceAtLeast(0.0) } }
    val totalPending = remember(invoices) { invoices.filter { !it.status.equals("PAID", ignoreCase = true) }.sumOf { it.balanceDue } }
    val totalReturns = remember(creditNotes) {
        creditNotes.filter {
            !it.status.equals("CANCELLED", ignoreCase = true) &&
                !it.status.equals("VOID", ignoreCase = true)
        }.sumOf { it.totalAmount }
    }
    val totalPurchases = remember(purchases) { purchases.sumOf { it.grandTotal } }

    val filteredInvoices = remember(invoices, searchQuery, invoiceFilter) {
        invoices.filter { inv ->
            val matchesQuery = searchQuery.isBlank() ||
                inv.invoiceNumber.contains(searchQuery, ignoreCase = true) ||
                inv.customerName.contains(searchQuery, ignoreCase = true) ||
                inv.customerPhone.contains(searchQuery) ||
                inv.itemsSummary.contains(searchQuery, ignoreCase = true)
            val matchesFilter = when (invoiceFilter) {
                "PAID" -> inv.status.equals("PAID", ignoreCase = true)
                "UNPAID" -> !inv.status.equals("PAID", ignoreCase = true)
                else -> true
            }
            matchesQuery && matchesFilter
        }
    }

    val filteredQuotations = remember(quotations, searchQuery) {
        quotations.filter { quote ->
            searchQuery.isBlank() ||
                quote.quotationNumber.contains(searchQuery, ignoreCase = true) ||
                quote.customerName.contains(searchQuery, ignoreCase = true) ||
                quote.customerPhone.contains(searchQuery) ||
                quote.itemsSummary.contains(searchQuery, ignoreCase = true)
        }
    }

    val filteredCreditNotes = remember(creditNotes, searchQuery) {
        creditNotes.filter { cn ->
            searchQuery.isBlank() ||
                cn.creditNoteNumber.contains(searchQuery, ignoreCase = true) ||
                cn.customerName.contains(searchQuery, ignoreCase = true) ||
                cn.customerPhone.contains(searchQuery) ||
                cn.originalInvoiceNumber.contains(searchQuery, ignoreCase = true) ||
                cn.reason.contains(searchQuery, ignoreCase = true)
        }
    }

    val customerNameLookup = remember(customers) {
        customers.associateBy { it.id } + customers.filter { it.serverContactId != null }.associateBy { it.serverContactId!! }
    }

    val filteredPurchases = remember(purchases, searchQuery, customerNameLookup) {
        purchases.filter { p ->
            val suppName = customerNameLookup[p.supplierId]?.name.orEmpty()
            searchQuery.isBlank() ||
                p.purchaseNumber.contains(searchQuery, ignoreCase = true) ||
                p.vendorBillNumber.contains(searchQuery, ignoreCase = true) ||
                p.supplierInvoiceNo.contains(searchQuery, ignoreCase = true) ||
                suppName.contains(searchQuery, ignoreCase = true) ||
                p.notes.contains(searchQuery, ignoreCase = true)
        }
    }

    PlatformBackHandler(enabled = selectedSection >= 0) {
        selectedSection = -1
        searchQuery = ""
    }

    Scaffold(
        containerColor = DeepObsidianCanvas,
        contentWindowInsets = com.digitalchopda.shared.core.designsystem.ChopdaLayoutTokens.nestedTabScaffoldInsets(),
        topBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
            val sectionTitle = when (selectedSection) {
                0 -> if (invoiceFilter == "CHALLANS") "Delivery Challans" else "Tax Invoices"
                1 -> "Quotations & Estimates"
                2 -> if (returnsSubTab == "DN") "Debit Notes (Returns)" else "Sales Returns (CN)"
                3 -> if (purchasesSubTab == "PO") "Purchase Orders (PO)" else "Purchase Bills"
                4 -> if (paymentsSubTab == "OUT") "Payments Out" else "Payments In"
                5 -> "Storefront Orders"
                else -> "Billing & Documents"
            }
            val sectionSubtitle = if (selectedSection >= 0) {
                "${activeCompany.firmName.ifBlank { "DigitalChopda" }} • Tap ← for All Categories"
            } else {
                "${activeCompany.firmName.ifBlank { "DigitalChopda" }} • Sales & Purchases Hub"
            }
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = sectionTitle,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        )
                        Text(
                            text = sectionSubtitle,
                            style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                        )
                    }
                },
                navigationIcon = {
                    if (selectedSection >= 0) {
                        IconButton(onClick = {
                            selectedSection = -1
                            searchQuery = ""
                        }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back to Billing Hub",
                                tint = TextPrimary
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MidnightCardSurface)
            )
            HorizontalDivider(color = BorderStrokeDark, thickness = 0.8.dp)
            }
        },
        floatingActionButton = {
            when (selectedSection) {
                0 -> {
                    val isChallanMode = invoiceFilter == "CHALLANS"
                    val fabLabel = if (isChallanMode) "New Challan" else "New Tax Invoice"
                    ExtendedFloatingActionButton(
                        onClick = {
                            when {
                                activeCompany.isExpired -> onOpenSubscriptionModal()
                                isChallanMode && com.digitalchopda.shared.core.designsystem.PlanFeatureGate.isStarterPlan(activeCompany.plan, activeCompany.isExpired) -> {
                                    lockedFeatureTitle = "Delivery Challans & Transit Logistics"
                                    lockedFeatureDesc = "Create delivery challans and convert pending dispatches to GST invoices cleanly with Growth Pro."
                                }
                                isChallanMode -> showCreateChallanDialog = true
                                else -> onNavigateToCreateInvoice()
                            }
                        },
                        containerColor = BrandPrimaryBlue,
                        contentColor = Color.White,
                        icon = {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = fabLabel,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        text = {
                            Text(
                                text = fabLabel,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 13.5.sp
                                )
                            )
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .semantics(mergeDescendants = true) { contentDescription = fabLabel }
                    )
                }
                1 -> {
                    ExtendedFloatingActionButton(
                        onClick = {
                            if (activeCompany.isExpired) {
                                onOpenSubscriptionModal()
                            } else {
                                onNavigateToCreateQuotation()
                            }
                        },
                        containerColor = BrandPrimaryBlue,
                        contentColor = Color.White,
                        icon = {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "New Quotation / Estimate",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        text = {
                            Text(
                                text = "New Quotation / Estimate",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 13.5.sp
                                )
                            )
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .semantics(mergeDescendants = true) { contentDescription = "New Quotation / Estimate" }
                    )
                }
                2 -> {
                    ExtendedFloatingActionButton(
                        onClick = {
                            if (activeCompany.isExpired) {
                                onOpenSubscriptionModal()
                            } else {
                                onNavigateToCreateCreditNote()
                            }
                        },
                        containerColor = RubyUdhar,
                        contentColor = Color.White,
                        icon = {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "New Sales Return / Credit Note",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        text = {
                            Text(
                                text = "New Sales Return / Credit Note",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 13.5.sp
                                )
                            )
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .semantics(mergeDescendants = true) { contentDescription = "New Sales Return / Credit Note" }
                    )
                }
                3 -> {
                    if (purchaseRepository != null) {
                        ExtendedFloatingActionButton(
                            onClick = {
                                if (activeCompany.isExpired) {
                                    onOpenSubscriptionModal()
                                } else {
                                    onNavigateToRecordPurchase()
                                }
                            },
                            containerColor = EmeraldJama,
                            contentColor = Color.White,
                            icon = {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Record Inward Purchase Bill",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            text = {
                                Text(
                                    text = "Record Purchase Bill",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        fontSize = 13.5.sp
                                    )
                                )
                            },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .semantics(mergeDescendants = true) { contentDescription = "Record Inward Purchase Bill" }
                        )
                    }
                }
                4 -> {
                    if (paymentsSubTab == "OUT") {
                        ExtendedFloatingActionButton(
                            onClick = {
                                if (activeCompany.isExpired) onOpenSubscriptionModal()
                                else showPickSupplierForPayoutDialog = true
                            },
                            containerColor = RubyUdhar,
                            contentColor = Color.White,
                            icon = {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Record Payment Out",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            text = {
                                Text(
                                    text = "Record Payment Out",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        fontSize = 13.5.sp
                                    )
                                )
                            },
                            shape = RoundedCornerShape(16.dp)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(DeepObsidianCanvas)
        ) {
            if (!isOnline) {
                ChopdaOfflineBanner(
                    visible = true,
                    pendingCount = pendingSyncCount,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp)
                )
            }
            // Summary Metrics Bar (Shown inside focused category screens; Hub Bento tiles already display live metrics)
            if (selectedSection >= 0) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 4.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = MidnightCardSurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderStrokeDark)
                ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Total Billed", style = MaterialTheme.typography.labelSmall.copy(color = TextSubtle))
                        Text(
                            text = CurrencyFormatter.formatINR(totalInvoiced),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                color = TextWhite
                            )
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Udhar / Due", style = MaterialTheme.typography.labelSmall.copy(color = RubyUdhar))
                        Text(
                            text = CurrencyFormatter.formatINR(totalPending),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                color = RubyUdhar
                            )
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Sales Returns", style = MaterialTheme.typography.labelSmall.copy(color = WarningAmber))
                        Text(
                            text = CurrencyFormatter.formatINR(totalReturns),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                color = WarningAmber
                            )
                        )
                    }
                }
            }
            }

            if (selectedSection >= 0) {
                // Quick Search Box (Only shown inside a focused category screen)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 4.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search by bill #, party, phone, or item...") },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = "Search", tint = TextSubtle)
                        },
                        trailingIcon = {
                            if (searchQuery.isNotBlank()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear", tint = TextMuted)
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MidnightCardSurface,
                            unfocusedContainerColor = MidnightCardSurface,
                            focusedBorderColor = BrandPrimaryBlue,
                            unfocusedBorderColor = BorderStrokeDark,
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite
                        )
                    )
                }
            }

            // Main Content: Hub Launcher (-1) or Focused Document List (0..4) with Pull-to-Refresh (manual user gesture only)
            PullToRefreshBox(
                isRefreshing = isPullRefreshing,
                onRefresh = { triggerBillingRefresh() },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                when (selectedSection) {
                    -1 -> {
                        val totalCollected = remember(receivedPayments) { receivedPayments.sumOf { it.amount } }
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(
                                    start = 16.dp,
                                    end = 16.dp,
                                    top = 12.dp,
                                    bottom = com.digitalchopda.shared.core.designsystem.ChopdaLayoutTokens.TabListBottomPadding
                                ),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "SALES & RECEIVABLES",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = BrandPrimaryBlue,
                                        letterSpacing = 0.8.sp
                                    )
                                )
                                val shiftOpen = currentPosShift?.status.equals("open", ignoreCase = true)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (shiftOpen) com.digitalchopda.shared.core.designsystem.EmeraldJamaBg else ElevatedSlate)
                                        .border(1.dp, if (shiftOpen) EmeraldJama else BorderStrokeDark, RoundedCornerShape(14.dp))
                                        .clickable {
                                            when {
                                                activeCompany.isExpired -> onOpenSubscriptionModal()
                                                com.digitalchopda.shared.core.designsystem.PlanFeatureGate.isStarterPlan(activeCompany.plan, activeCompany.isExpired) -> {
                                                    lockedFeatureTitle = "POS Counter Cashier Shifts"
                                                    lockedFeatureDesc = "Track daily drawer float, shift cash variance, and express counter receipts with Growth Pro."
                                                }
                                                else -> showPosShiftModal = true
                                            }
                                        }
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = if (shiftOpen) "POS Shift: OPEN" else "POS Shift: Closed",
                                        color = if (shiftOpen) EmeraldJama else TextMuted,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                BillingBentoTile(
                                    modifier = Modifier.weight(1f),
                                    emoji = "🧾",
                                    title = "Tax Invoices",
                                    metric = CurrencyFormatter.formatINR(totalInvoiced),
                                    subtitle = "${invoices.size} bills • Due ${CurrencyFormatter.formatINR(totalPending)}",
                                    accentColor = BrandPrimaryBlue,
                                    quickActionLabel = "+ New",
                                    onQuickAction = {
                                        if (activeCompany.isExpired) onOpenSubscriptionModal() else onNavigateToCreateInvoice()
                                    },
                                    onClick = {
                                        invoiceFilter = "ALL"
                                        selectedSection = 0
                                    }
                                )
                                BillingBentoTile(
                                    modifier = Modifier.weight(1f),
                                    emoji = "💵",
                                    title = "Payments In",
                                    metric = CurrencyFormatter.formatINR(totalCollected),
                                    subtitle = "${receivedPayments.size} receipts collected",
                                    accentColor = EmeraldJama,
                                    onClick = {
                                        paymentsSubTab = "IN"
                                        selectedSection = 4
                                    }
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                BillingBentoTile(
                                    modifier = Modifier.weight(1f),
                                    emoji = "📋",
                                    title = "Quotations",
                                    metric = CurrencyFormatter.formatINR(quotations.sumOf { it.grandTotal }),
                                    subtitle = "${quotations.size} estimates & proformas",
                                    accentColor = BrandPrimaryBlue,
                                    quickActionLabel = "+ New",
                                    onQuickAction = {
                                        if (activeCompany.isExpired) onOpenSubscriptionModal() else onNavigateToCreateQuotation()
                                    },
                                    onClick = { selectedSection = 1 }
                                )
                                BillingBentoTile(
                                    modifier = Modifier.weight(1f),
                                    emoji = "↩️",
                                    title = "Sales Returns",
                                    metric = CurrencyFormatter.formatINR(totalReturns),
                                    subtitle = "${creditNotes.size} credit notes",
                                    accentColor = WarningAmber,
                                    quickActionLabel = "+ New",
                                    onQuickAction = {
                                        if (activeCompany.isExpired) onOpenSubscriptionModal() else onNavigateToCreateCreditNote()
                                    },
                                    onClick = {
                                        returnsSubTab = "CN"
                                        selectedSection = 2
                                    }
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                BillingBentoTile(
                                    modifier = Modifier.weight(1f),
                                    emoji = "🚚",
                                    title = "Delivery Challans",
                                    metric = "${serverChallans.size} Challans",
                                    subtitle = "Dispatch & Transit",
                                    accentColor = BrandPrimaryBlue,
                                    onClick = {
                                        invoiceFilter = "CHALLANS"
                                        reloadCloudLogistics()
                                        selectedSection = 0
                                    }
                                )
                                BillingBentoTile(
                                    modifier = Modifier.weight(1f),
                                    emoji = "⚡",
                                    title = "Create Bill",
                                    metric = "+ Tax Invoice",
                                    subtitle = "Fast GST Checkout",
                                    accentColor = BrandPrimaryBlue,
                                    isHighlightedAction = true,
                                    onClick = {
                                        if (activeCompany.isExpired) onOpenSubscriptionModal() else onNavigateToCreateInvoice()
                                    }
                                )
                            }

                            BillingBentoTile(
                                modifier = Modifier.fillMaxWidth(),
                                emoji = "🛍️",
                                title = "Storefront Orders",
                                metric = if (storefrontSummary.pendingCount > 0) "${storefrontSummary.pendingCount} Pending" else "${storefrontSummary.totalCount} Inquiries",
                                subtitle = "Online Store • ${CurrencyFormatter.formatINR(storefrontSummary.totalValue)} • Convert to GST Invoice",
                                accentColor = BrandPrimaryBlue,
                                onClick = {
                                    reloadStorefrontOrders()
                                    selectedSection = 5
                                }
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "PURCHASES & PAYABLES",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = WarningAmber,
                                    letterSpacing = 0.8.sp
                                )
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                BillingBentoTile(
                                    modifier = Modifier.weight(1f),
                                    emoji = "📥",
                                    title = "Purchase Bills",
                                    metric = CurrencyFormatter.formatINR(totalPurchases),
                                    subtitle = "${purchases.size} supplier bills",
                                    accentColor = RubyUdhar,
                                    quickActionLabel = "+ Add",
                                    onQuickAction = {
                                        if (activeCompany.isExpired) onOpenSubscriptionModal() else onNavigateToRecordPurchase()
                                    },
                                    onClick = {
                                        purchasesSubTab = "BILLS"
                                        selectedSection = 3
                                    }
                                )
                                BillingBentoTile(
                                    modifier = Modifier.weight(1f),
                                    emoji = "📦",
                                    title = "Purchase Orders",
                                    metric = "${serverPurchaseOrders.size} Orders",
                                    subtitle = "GRN & Inward POs",
                                    accentColor = WarningAmber,
                                    onClick = {
                                        purchasesSubTab = "PO"
                                        reloadCloudLogistics()
                                        selectedSection = 3
                                    }
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                BillingBentoTile(
                                    modifier = Modifier.weight(1f),
                                    emoji = "📄",
                                    title = "Debit Notes",
                                    metric = "${serverDebitNotes.size} Notes",
                                    subtitle = "Purchase Returns",
                                    accentColor = RubyUdhar,
                                    onClick = {
                                        returnsSubTab = "DN"
                                        reloadCloudLogistics()
                                        selectedSection = 2
                                    }
                                )
                                BillingBentoTile(
                                    modifier = Modifier.weight(1f),
                                    emoji = "💸",
                                    title = "Payments Out",
                                    metric = CurrencyFormatter.formatINR(paymentsOut.sumOf { it.amount }),
                                    subtitle = "${paymentsOut.size} supplier payments",
                                    accentColor = RubyUdhar,
                                    onClick = {
                                        paymentsSubTab = "OUT"
                                        selectedSection = 4
                                    }
                                )
                            }

                            BillingBentoTile(
                                modifier = Modifier.fillMaxWidth(),
                                emoji = "🧾",
                                title = "Record Purchase",
                                metric = "+ Vendor Bill",
                                subtitle = "Stock & ITC Inward",
                                accentColor = EmeraldJama,
                                isHighlightedAction = true,
                                onClick = {
                                    if (activeCompany.isExpired) onOpenSubscriptionModal() else onNavigateToRecordPurchase()
                                }
                            )
                        }
                    }
                    0 -> {
                        // ─── TAB 0: INVOICES & DELIVERY CHALLANS ───
                        Column(modifier = Modifier.fillMaxSize()) {
                            androidx.compose.foundation.lazy.LazyRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 2.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val billChips = listOf(
                                    "ALL" to "All Bills",
                                    "PAID" to "Paid ✓",
                                    "UNPAID" to "Unpaid / Due",
                                    "CHALLANS" to "Challans (${serverChallans.size})"
                                )
                                items(billChips, key = { it.first }) { (key, label) ->
                                    val isSelected = invoiceFilter == key
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(if (isSelected) BrandAccentSoft else ElevatedSlate)
                                            .border(1.dp, if (isSelected) BrandPrimaryBlue else BorderStrokeDark, RoundedCornerShape(16.dp))
                                            .clickable {
                                                invoiceFilter = key
                                                if (key == "CHALLANS") reloadCloudLogistics()
                                            }
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isSelected) BrandPrimaryBlue else TextMuted
                                            )
                                        )
                                    }
                                }
                            }

                            if (invoiceFilter == "CHALLANS") {
                                val filteredChallans = remember(serverChallans, searchQuery) {
                                    if (searchQuery.isBlank()) serverChallans
                                    else serverChallans.filter {
                                        it.challanNumber.contains(searchQuery, ignoreCase = true) ||
                                            (it.customerName?.contains(searchQuery, ignoreCase = true) == true)
                                    }
                                }
                                if (purchaseRepository != null) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        Text(
                                            text = "+ New Challan",
                                            color = BrandPrimaryBlue,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            modifier = Modifier.clickable {
                                                when {
                                                    activeCompany.isExpired -> onOpenSubscriptionModal()
                                                    com.digitalchopda.shared.core.designsystem.PlanFeatureGate.isStarterPlan(activeCompany.plan, activeCompany.isExpired) -> {
                                                        lockedFeatureTitle = "Delivery Challans & Transit Logistics"
                                                        lockedFeatureDesc = "Create delivery challans and convert pending dispatches to GST invoices cleanly with Growth Pro."
                                                    }
                                                    else -> showCreateChallanDialog = true
                                                }
                                            }
                                        )
                                    }
                                }
                                if (filteredChallans.isEmpty()) {
                                    Box(
                                        modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 16.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        EmptyStateCard(
                                            title = "No delivery challans",
                                            subtitle = "Create a delivery challan and convert pending items into GST tax invoices",
                                            icon = Icons.Default.LocalShipping,
                                            actionText = if (purchaseRepository != null) "+ New Challan" else null,
                                            onActionClick = if (purchaseRepository != null) {
                                                {
                                                    when {
                                                        activeCompany.isExpired -> onOpenSubscriptionModal()
                                                        com.digitalchopda.shared.core.designsystem.PlanFeatureGate.isStarterPlan(activeCompany.plan, activeCompany.isExpired) -> {
                                                            lockedFeatureTitle = "Delivery Challans & Transit Logistics"
                                                            lockedFeatureDesc = "Create delivery challans and convert pending dispatches to GST invoices cleanly with Growth Pro."
                                                        }
                                                        else -> showCreateChallanDialog = true
                                                    }
                                                }
                                            } else null
                                        )
                                    }
                                } else {
                                    LazyColumn(
                                        modifier = Modifier.fillMaxWidth().weight(1f),
                                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = com.digitalchopda.shared.core.designsystem.ChopdaLayoutTokens.FabListBottomPadding),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        items(filteredChallans, key = { it.id }) { challan ->
                                            DeliveryChallanCard(
                                                challan = challan,
                                                onConvertClick = {
                                                    if (activeCompany.isExpired) onOpenSubscriptionModal() else challanToConvert = challan
                                                },
                                                onEditClick = {
                                                    if (activeCompany.isExpired) onOpenSubscriptionModal() else challanToEdit = challan
                                                },
                                                onPdfClick = {
                                                    coroutineScope.launch {
                                                        val filePath = purchaseRepository?.downloadChallanPdf(
                                                            challanId = challan.id,
                                                            filename = "Challan_${challan.challanNumber}.pdf"
                                                        )
                                                        if (filePath != null) {
                                                            container.shareLauncher.shareFile(
                                                                filePath = filePath,
                                                                mimeType = "application/pdf",
                                                                title = "Challan ${challan.challanNumber}",
                                                                preferWhatsApp = false
                                                            )
                                                        } else {
                                                            container.feedbackDriver.showToast("Could not download Challan PDF.", isError = true)
                                                        }
                                                    }
                                                },
                                                onStatusClick = { nextStatus ->
                                                    if (activeCompany.isExpired) {
                                                        onOpenSubscriptionModal()
                                                    } else {
                                                        coroutineScope.launch {
                                                            val res = purchaseRepository?.updateDeliveryChallanStatus(challan.id, nextStatus)
                                                            if (res?.isSuccess == true) {
                                                                reloadCloudLogistics()
                                                                container.feedbackDriver.showToast("Challan marked $nextStatus")
                                                            } else {
                                                                val rawMsg = res?.exceptionOrNull()?.message
                                                                val msg = com.digitalchopda.shared.util.humanizeUserError(rawMsg, "Could not update challan status.")
                                                                container.feedbackDriver.showToast(msg, isError = true)
                                                                if (rawMsg?.contains("Starter", ignoreCase = true) == true || rawMsg?.contains("Growth Pro", ignoreCase = true) == true || rawMsg?.contains("upgrade", ignoreCase = true) == true || rawMsg?.contains("expired", ignoreCase = true) == true) {
                                                                    onOpenSubscriptionModal()
                                                                }
                                                            }
                                                        }
                                                    }
                                                },
                                                onDeleteClick = {
                                                    if (activeCompany.isExpired) {
                                                        onOpenSubscriptionModal()
                                                    } else {
                                                        challanToDelete = challan
                                                    }
                                                }
                                            )
                                        }
                                    }
                                }
                            } else if (filteredInvoices.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                        .padding(horizontal = 16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    EmptyStateCard(
                                        title = if (searchQuery.isNotBlank()) "No invoices matching '$searchQuery'" else "No invoices created yet",
                                        subtitle = if (searchQuery.isNotBlank()) "Try searching by party name or invoice number" else "Generate GST-compliant tax invoices with automatic numbering and QR codes",
                                        icon = Icons.Default.Receipt,
                                        actionText = if (searchQuery.isBlank()) "+ Create First Invoice" else null,
                                        onActionClick = if (searchQuery.isBlank()) { { if (activeCompany.isExpired) onOpenSubscriptionModal() else onNavigateToCreateInvoice() } } else null
                                    )
                                }
                            } else {
                                LazyColumn(
                                    state = invoiceListState,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = com.digitalchopda.shared.core.designsystem.ChopdaLayoutTokens.FabListBottomPadding),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(filteredInvoices, key = { it.id }) { inv ->
                                        InvoiceItemCard(
                                            invoice = inv,
                                            onClick = { onNavigateToDocumentDetail("invoice", inv.id) },
                                            onAdvanceFulfillment = { targetInv ->
                                                if (activeCompany.isExpired) {
                                                    onOpenSubscriptionModal()
                                                } else {
                                                    coroutineScope.launch {
                                                        val nextStatus = when (targetInv.fulfillmentStatus.lowercase()) {
                                                            "not_ready" -> "ready"
                                                            "ready" -> "dispatched"
                                                            "dispatched" -> "delivered"
                                                            else -> "delivered"
                                                        }
                                                        billingRepository.updateFulfillmentStatus(targetInv.id, targetInv.serverOrderId, nextStatus)
                                                        container.feedbackDriver.showToast("Order marked as ${nextStatus.replace('_', ' ').uppercase()}")
                                                    }
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        // ─── TAB 1: QUOTATIONS, PRO-FORMA & PORTAL WORKFLOW ───
                        Column(modifier = Modifier.fillMaxSize()) {
                            androidx.compose.foundation.lazy.LazyRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 2.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val quoteChips = listOf(
                                    "ALL" to "All",
                                    "QUOTATION" to "Estimates (EST)",
                                    "PROFORMA" to "Pro-Forma (PI)",
                                    "PORTAL" to "Portal Status"
                                )
                                items(quoteChips, key = { it.first }) { (key, label) ->
                                    val isSel = quotationSubFilter == key
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(if (isSel) BrandAccentSoft else ElevatedSlate)
                                            .border(1.dp, if (isSel) BrandPrimaryBlue else BorderStrokeDark, RoundedCornerShape(16.dp))
                                            .clickable { quotationSubFilter = key }
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isSel) BrandPrimaryBlue else TextMuted
                                            )
                                        )
                                    }
                                }
                            }

                            val displayedQuotes = remember(filteredQuotations, quotationSubFilter) {
                                when (quotationSubFilter) {
                                    "PROFORMA" -> filteredQuotations.filter { it.docType.equals("proforma", ignoreCase = true) }
                                    "QUOTATION" -> filteredQuotations.filter { !it.docType.equals("proforma", ignoreCase = true) }
                                    "PORTAL" -> filteredQuotations.filter {
                                        val s = it.status.uppercase()
                                        s == "ACCEPTED" || s == "DECLINED" || s == "REJECTED" || s == "SENT" || s == "CONVERTED"
                                    }
                                    else -> filteredQuotations
                                }
                            }

                            if (displayedQuotes.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                        .padding(horizontal = 16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    EmptyStateCard(
                                        title = if (searchQuery.isNotBlank()) "No quotations matching '$searchQuery'" else "No matching quotations",
                                        subtitle = if (searchQuery.isNotBlank()) "Try searching by party or quotation number" else "Send Estimates or Pro-Forma Invoices & convert to GST bills with 1 tap",
                                        icon = Icons.Default.Description,
                                        actionText = if (searchQuery.isBlank()) "+ Create Quotation / PI" else null,
                                        onActionClick = if (searchQuery.isBlank()) { { if (activeCompany.isExpired) onOpenSubscriptionModal() else onNavigateToCreateQuotation() } } else null
                                    )
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = com.digitalchopda.shared.core.designsystem.ChopdaLayoutTokens.FabListBottomPadding),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(displayedQuotes, key = { it.id }) { quote ->
                                        QuotationItemCard(
                                            quotation = quote,
                                            onClick = { onNavigateToDocumentDetail("quotation", quote.id) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    2 -> {
                        // ─── TAB 2: SALES RETURNS (CN) & DEBIT NOTES (DN) ───
                        Column(modifier = Modifier.fillMaxSize()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("CN" to "Sales Returns (${creditNotes.size})", "DN" to "Debit Notes (${serverDebitNotes.size})").forEach { (key, label) ->
                                        val isSel = returnsSubTab == key
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(if (isSel) BrandAccentSoft else ElevatedSlate)
                                                .border(1.dp, if (isSel) BrandPrimaryBlue else BorderStrokeDark, RoundedCornerShape(16.dp))
                                                .clickable {
                                                    returnsSubTab = key
                                                    if (key == "DN") reloadCloudLogistics()
                                                }
                                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isSel) BrandPrimaryBlue else TextMuted
                                                )
                                            )
                                        }
                                    }
                                }
                                if (returnsSubTab == "DN" && purchaseRepository != null) {
                                    Text(
                                        text = "+ Issue DN",
                                        color = WarningAmber,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        modifier = Modifier.clickable {
                                            if (activeCompany.isExpired) onOpenSubscriptionModal() else showCreateDebitNoteDialog = true
                                        }
                                    )
                                }
                            }

                            if (returnsSubTab == "DN") {
                                val filteredDns = remember(serverDebitNotes, searchQuery) {
                                    if (searchQuery.isBlank()) serverDebitNotes
                                    else serverDebitNotes.filter {
                                        it.debitNoteNumber.contains(searchQuery, ignoreCase = true) ||
                                            (it.supplierName?.contains(searchQuery, ignoreCase = true) == true)
                                    }
                                }
                                if (filteredDns.isEmpty()) {
                                    Box(
                                        modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 16.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        EmptyStateCard(
                                            title = "No debit notes issued",
                                            subtitle = "Issue supplier Debit Notes for damaged cargo or purchase returns",
                                            icon = Icons.AutoMirrored.Filled.AssignmentReturn,
                                            actionText = if (purchaseRepository != null) "+ Issue Debit Note" else null,
                                            onActionClick = if (purchaseRepository != null) { { if (activeCompany.isExpired) onOpenSubscriptionModal() else showCreateDebitNoteDialog = true } } else null
                                        )
                                    }
                                } else {
                                    LazyColumn(
                                        modifier = Modifier.fillMaxWidth().weight(1f),
                                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = com.digitalchopda.shared.core.designsystem.ChopdaLayoutTokens.FabListBottomPadding),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        items(filteredDns, key = { it.id }) { dn ->
                                            DebitNoteCard(
                                                dn = dn,
                                                onClick = { selectedDebitNoteForDetail = dn },
                                                onViewPdfClick = if (purchaseRepository != null) {
                                                    {
                                                        coroutineScope.launch {
                                                            val cleanNum = com.digitalchopda.shared.core.document.PdfCacheUtils.sanitizeFilename(dn.debitNoteNumber)
                                                            val pdfPath = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                                                                purchaseRepository.downloadDebitNotePdf(dn.id, "DebitNote_${cleanNum}.pdf")
                                                            }
                                                            if (!pdfPath.isNullOrBlank()) {
                                                                onNavigateToPdfViewer(
                                                                    pdfPath,
                                                                    dn.id,
                                                                    dn.supplierName ?: "Supplier",
                                                                    "",
                                                                    dn.debitNoteNumber
                                                                )
                                                            } else {
                                                                container.feedbackDriver.showToast("Could not load Debit Note PDF", isError = true)
                                                            }
                                                        }
                                                    }
                                                } else null,
                                                onDeleteClick = if (purchaseRepository != null) {
                                                    {
                                                        if (activeCompany.isExpired) onOpenSubscriptionModal()
                                                        else debitNoteToDelete = dn
                                                    }
                                                } else null
                                            )
                                        }
                                    }
                                }
                            } else if (filteredCreditNotes.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                        .padding(horizontal = 16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    EmptyStateCard(
                                        title = if (searchQuery.isNotBlank()) "No sales returns matching '$searchQuery'" else "No sales returns recorded yet",
                                        subtitle = if (searchQuery.isNotBlank()) "Try checking the party name or reason" else "Record returned goods and issue GST credit notes with automatic ledger adjustments",
                                        icon = Icons.AutoMirrored.Filled.AssignmentReturn,
                                        actionText = if (searchQuery.isBlank()) "+ New Sales Return" else null,
                                        onActionClick = if (searchQuery.isBlank()) { { if (activeCompany.isExpired) onOpenSubscriptionModal() else onNavigateToCreateCreditNote() } } else null
                                    )
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = com.digitalchopda.shared.core.designsystem.ChopdaLayoutTokens.FabListBottomPadding),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(filteredCreditNotes, key = { it.id }) { cn ->
                                        CreditNoteItemCard(
                                            creditNote = cn,
                                            onClick = { onNavigateToDocumentDetail("credit_note", cn.id) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    3 -> {
                        // ─── TAB 3: INWARD PURCHASES & PURCHASE ORDERS (PO + GRN) ───
                        Column(modifier = Modifier.fillMaxSize()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("BILLS" to "Purchase Bills (${purchases.size})", "PO" to "Orders (${serverPurchaseOrders.size})").forEach { (key, label) ->
                                        val isSel = purchasesSubTab == key
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(if (isSel) BrandAccentSoft else ElevatedSlate)
                                                .border(1.dp, if (isSel) BrandPrimaryBlue else BorderStrokeDark, RoundedCornerShape(16.dp))
                                                .clickable {
                                                    purchasesSubTab = key
                                                    if (key == "PO") {
                                                        reloadCloudLogistics()
                                                    } else if (purchaseRepository != null) {
                                                        coroutineScope.launch(kotlinx.coroutines.Dispatchers.Default) {
                                                            purchaseRepository.syncPurchasesWithServer(activeCompanyId)
                                                        }
                                                    }
                                                }
                                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isSel) BrandPrimaryBlue else TextMuted
                                                )
                                            )
                                        }
                                    }
                                }
                                if (purchasesSubTab == "PO" && purchaseRepository != null) {
                                    Text(
                                        text = "+ New PO",
                                        color = EmeraldJama,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        modifier = Modifier.clickable {
                                            if (activeCompany.isExpired) onOpenSubscriptionModal() else showCreatePoDialog = true
                                        }
                                    )
                                }
                            }

                            if (purchasesSubTab == "PO") {
                                val filteredPos = remember(serverPurchaseOrders, searchQuery) {
                                    if (searchQuery.isBlank()) serverPurchaseOrders
                                    else serverPurchaseOrders.filter {
                                        it.orderNumber.contains(searchQuery, ignoreCase = true) ||
                                            (it.supplierName?.contains(searchQuery, ignoreCase = true) == true)
                                    }
                                }
                                if (filteredPos.isEmpty()) {
                                    Box(
                                        modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 16.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        EmptyStateCard(
                                            title = "No purchase orders",
                                            subtitle = "Create POs and receive partial or full GRN shipments directly into stock",
                                            icon = Icons.Default.ShoppingBag,
                                            actionText = if (purchaseRepository != null) "+ Create Purchase Order" else null,
                                            onActionClick = if (purchaseRepository != null) { { if (activeCompany.isExpired) onOpenSubscriptionModal() else showCreatePoDialog = true } } else null
                                        )
                                    }
                                } else {
                                    LazyColumn(
                                        modifier = Modifier.fillMaxWidth().weight(1f),
                                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = com.digitalchopda.shared.core.designsystem.ChopdaLayoutTokens.FabListBottomPadding),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        items(filteredPos, key = { it.id }) { po ->
                                            PurchaseOrderCard(
                                                po = po,
                                                onReceiveGrnClick = { poToReceiveGrn = po },
                                                onUpdateStatusClick = { nextStatus ->
                                                    coroutineScope.launch {
                                                        val res = purchaseRepository?.updatePurchaseOrderStatus(po.id, nextStatus)
                                                        if (res?.isSuccess == true) {
                                                            reloadCloudLogistics()
                                                            container.feedbackDriver.showToast("PO ${po.orderNumber} marked $nextStatus")
                                                        } else {
                                                            container.feedbackDriver.showToast(
                                                                com.digitalchopda.shared.util.humanizeUserError(res?.exceptionOrNull()?.message, "Could not update order."),
                                                                isError = true
                                                            )
                                                        }
                                                    }
                                                },
                                                onDeleteClick = {
                                                    coroutineScope.launch {
                                                        val res = purchaseRepository?.deletePurchaseOrder(po.id)
                                                        if (res?.isSuccess == true) {
                                                            reloadCloudLogistics()
                                                            container.feedbackDriver.showToast("PO ${po.orderNumber} deleted")
                                                        } else {
                                                            container.feedbackDriver.showToast(
                                                                com.digitalchopda.shared.util.humanizeUserError(res?.exceptionOrNull()?.message, "Cannot delete purchase order."),
                                                                isError = true
                                                            )
                                                        }
                                                    }
                                                },
                                                onViewPdfClick = if (purchaseRepository != null) {
                                                    {
                                                        coroutineScope.launch {
                                                            val cleanNum = com.digitalchopda.shared.core.document.PdfCacheUtils.sanitizeFilename(po.orderNumber)
                                                            val pdfPath = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                                                                purchaseRepository.downloadPurchaseOrderPdf(po.id, "PO_${cleanNum}.pdf")
                                                            }
                                                            if (!pdfPath.isNullOrBlank()) {
                                                                onNavigateToPdfViewer(
                                                                    pdfPath,
                                                                    po.id,
                                                                    po.supplierName ?: "Supplier",
                                                                    "",
                                                                    po.orderNumber
                                                                )
                                                            } else {
                                                                container.feedbackDriver.showToast("Could not load PO PDF", isError = true)
                                                            }
                                                        }
                                                    }
                                                } else null
                                            )
                                        }
                                    }
                                }
                            } else if (filteredPurchases.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                        .padding(horizontal = 16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    EmptyStateCard(
                                        title = if (searchQuery.isNotBlank()) "No purchases matching '$searchQuery'" else "No purchase bills recorded yet",
                                        subtitle = if (searchQuery.isNotBlank()) "Try checking the bill number or notes" else "Record inward cargo and vendor bills with automatic inventory stock addition",
                                        icon = Icons.Default.ShoppingBag,
                                        actionText = if (searchQuery.isBlank() && purchaseRepository != null) "+ Record Purchase Bill" else null,
                                        onActionClick = if (searchQuery.isBlank() && purchaseRepository != null) { { if (activeCompany.isExpired) onOpenSubscriptionModal() else onNavigateToRecordPurchase() } } else null
                                    )
                                }
                            } else {
                                val customerMap = remember(customers) { customers.associateBy { it.id } }
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = com.digitalchopda.shared.core.designsystem.ChopdaLayoutTokens.FabListBottomPadding),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(filteredPurchases, key = { it.id }) { purchase ->
                                        val supplier = customerMap[purchase.supplierId]
                                        val supplierDisplayName = supplier?.name ?: if (purchase.supplierId > 0) "Supplier #${purchase.supplierId}" else "Cash / Direct Supplier"
                                        PurchaseItemCard(
                                            purchase = purchase,
                                            supplierName = supplierDisplayName,
                                            onClick = {
                                                onNavigateToDocumentDetail("purchase", purchase.id)
                                            },
                                            onPayClick = if (!purchase.paymentStatus.equals("paid", ignoreCase = true) && purchaseRepository != null) {
                                                { purchaseToPay = purchase }
                                            } else null,
                                            onEditClick = if (purchaseRepository != null) {
                                                {
                                                    if (activeCompany.isExpired) onOpenSubscriptionModal()
                                                    else onNavigateToEditPurchase(purchase.id)
                                                }
                                            } else null,
                                            onDeleteClick = if (purchaseRepository != null) {
                                                {
                                                    if (activeCompany.isExpired) {
                                                        onOpenSubscriptionModal()
                                                    } else {
                                                        purchaseToDelete = purchase
                                                        coroutineScope.launch {
                                                            val targetId = purchaseRepository.getServerPurchaseId(purchase.id)
                                                            val impact = purchaseRepository.getPurchaseImpact(targetId).getOrNull()
                                                            purchaseDeleteImpact = impact
                                                            when {
                                                                impact != null && (impact.hasDebitNotes || !impact.canDelete) -> showPurchaseDeleteBlockedDialog = true
                                                                impact != null && impact.hasPayments -> showPurchaseDeleteSettlementDialog = true
                                                                else -> showPurchaseDeleteConfirmDialog = true
                                                            }
                                                        }
                                                    }
                                                }
                                            } else null
                                        )
                                    }
                                }
                            }
                        }
                    }
                    4 -> {
                        // ─── TAB 4: PAYMENTS IN & PAYMENTS OUT ───
                        Column(modifier = Modifier.fillMaxSize()) {
                            val isOutTab = paymentsSubTab == "OUT"
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    "IN" to "Payments In (${receivedPayments.size})",
                                    "OUT" to "Payments Out (${paymentsOut.size})"
                                ).forEach { (key, label) ->
                                    val isSel = paymentsSubTab == key
                                    val accent = if (key == "OUT") RubyUdhar else EmeraldJama
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (isSel) accent.copy(alpha = 0.14f) else ElevatedSlate)
                                            .border(1.dp, if (isSel) accent else BorderStrokeDark, RoundedCornerShape(10.dp))
                                            .clickable { paymentsSubTab = key }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            color = if (isSel) accent else TextMuted,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }

                            val totalCollected = remember(activePaymentsSource) { activePaymentsSource.sumOf { it.amount } }
                            val cashCount = remember(activePaymentsSource) { activePaymentsSource.count { it.paymentMode.equals("cash", ignoreCase = true) } }
                            val upiCount = remember(activePaymentsSource) { activePaymentsSource.count { it.paymentMode.equals("upi", ignoreCase = true) } }
                            val bankCount = remember(activePaymentsSource) { activePaymentsSource.count { it.paymentMode.lowercase() in listOf("bank", "bank_transfer", "cheque") } }

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(12.dp),
                                color = MidnightCardSurface,
                                border = androidx.compose.foundation.BorderStroke(1.dp, BorderStrokeDark)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(if (isOutTab) "TOTAL PAID OUT" else "TOTAL COLLECTED", style = MaterialTheme.typography.labelSmall.copy(color = TextSubtle, fontSize = 10.sp, fontWeight = FontWeight.Bold))
                                        Text(CurrencyFormatter.formatINR(totalCollected), style = MaterialTheme.typography.titleMedium.copy(color = if (isOutTab) RubyUdhar else EmeraldJama, fontWeight = FontWeight.Black))
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Text("Cash $cashCount", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                        Text("UPI $upiCount", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                        Text("Bank $bankCount", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }

                            if (!isOutTab && portalSubmissions.isNotEmpty()) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    color = BrandAccentSoft,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, BrandPrimaryBlue.copy(alpha = 0.4f))
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            text = "⏳ ${portalSubmissions.size} Pending Portal Payment Claim(s)",
                                            fontWeight = FontWeight.Bold,
                                            color = BrandPrimaryBlue,
                                            fontSize = 12.sp
                                        )
                                        portalSubmissions.take(3).forEach { sub ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(sub.customerName ?: "Customer #${sub.contactId}", fontWeight = FontWeight.SemiBold, color = TextPrimary, fontSize = 12.sp)
                                                    Text("${CurrencyFormatter.formatINR(sub.amount)} • ${sub.utrNumber ?: sub.paymentMode ?: "UPI"}", color = TextMuted, fontSize = 11.sp)
                                                }
                                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    OutlinedButton(
                                                        onClick = {
                                                            coroutineScope.launch {
                                                                val res = customerRepository.reviewPortalPaymentSubmission(sub.id, approve = false)
                                                                if (res.isSuccess) {
                                                                    portalSubmissions = portalSubmissions.filterNot { it.id == sub.id }
                                                                    container.feedbackDriver.showToast("Submission rejected")
                                                                }
                                                            }
                                                        },
                                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                                        modifier = Modifier.height(30.dp)
                                                    ) { Text("Reject", color = com.digitalchopda.shared.core.designsystem.DangerRed, fontSize = 10.5.sp) }
                                                    Button(
                                                        onClick = {
                                                            coroutineScope.launch {
                                                                val res = customerRepository.reviewPortalPaymentSubmission(sub.id, approve = true)
                                                                if (res.isSuccess) {
                                                                    portalSubmissions = portalSubmissions.filterNot { it.id == sub.id }
                                                                    billingRepository.syncInvoicesWithServer(activeCompanyId)
                                                                    container.feedbackDriver.showToast("Payment approved & synced!")
                                                                }
                                                            }
                                                        },
                                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldJama),
                                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                                        modifier = Modifier.height(30.dp)
                                                    ) { Text("Approve", color = Color.White, fontSize = 10.5.sp) }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            androidx.compose.foundation.lazy.LazyRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val modeChips = listOf(
                                    "ALL" to "All (${activePaymentsSource.size})",
                                    "CASH" to "Cash ($cashCount)",
                                    "UPI" to "UPI ($upiCount)",
                                    "BANK" to "Bank ($bankCount)"
                                )
                                items(modeChips, key = { it.first }) { (key, label) ->
                                    val isSel = paymentModeFilter == key
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(if (isSel) BrandAccentSoft else ElevatedSlate)
                                            .border(1.dp, if (isSel) BrandPrimaryBlue else BorderStrokeDark, RoundedCornerShape(16.dp))
                                            .clickable { paymentModeFilter = key }
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isSel) BrandPrimaryBlue else TextMuted
                                            )
                                        )
                                    }
                                }
                            }

                            if (filteredPayments.isEmpty()) {
                                Box(
                                    modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (searchQuery.isBlank()) {
                                            if (isOutTab) "No Payments Out recorded yet." else "No Payments Received yet."
                                        } else "No matching receipts found.",
                                        style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted)
                                    )
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = com.digitalchopda.shared.core.designsystem.ChopdaLayoutTokens.FabListBottomPadding),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(filteredPayments, key = { it.id }) { pmt ->
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    val navPaymentId = pmt.serverPaymentId?.takeIf { it > 0L } ?: -pmt.id
                                                    onNavigateToPaymentDetail(navPaymentId)
                                                },
                                            shape = RoundedCornerShape(14.dp),
                                            color = MidnightCardSurface,
                                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderStrokeDark)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(14.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        Text(
                                                            text = pmt.receiptNumber.ifBlank { "REC-${pmt.id}" },
                                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = TextWhite)
                                                        )
                                                        ChopdaStatusChip(
                                                            text = pmt.paymentMode.uppercase(),
                                                            tone = ChopdaTone.INFO
                                                        )
                                                    }
                                                    Text(
                                                        text = pmt.customerName.ifBlank { if (isOutTab) "Supplier" else "Customer" },
                                                        style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary, fontWeight = FontWeight.Medium)
                                                    )
                                                    Text(
                                                        text = "${platformFormatDate(pmt.createdAt, "dd MMM yyyy")}${if (pmt.invoiceNumber.isNotBlank()) " • ${pmt.invoiceNumber}" else " • Advance"}",
                                                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                                                    )
                                                }
                                                Text(
                                                    text = CurrencyFormatter.formatINR(pmt.amount),
                                                    style = MaterialTheme.typography.titleMedium.copy(
                                                        fontWeight = FontWeight.Black,
                                                        color = if (isOutTab) RubyUdhar else EmeraldJama
                                                    )
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    5 -> {
                        // ─── TAB 5: STOREFRONT ORDERS (ONLINE STORE -> TAX INVOICE) ───
                        Column(modifier = Modifier.fillMaxSize()) {
                            androidx.compose.foundation.lazy.LazyRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 2.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val sfChips = listOf(
                                    "ALL" to "All (${storefrontSummary.totalCount})",
                                    "pending" to "Pending (${storefrontSummary.pendingCount})",
                                    "confirmed" to "Processing (${storefrontSummary.processingCount})",
                                    "delivered" to "Delivered (${storefrontSummary.deliveredCount})",
                                    "cancelled" to "Cancelled (${storefrontSummary.cancelledCount})"
                                )
                                items(sfChips, key = { it.first }) { (key, label) ->
                                    val isSel = storefrontFilter == key
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(if (isSel) BrandAccentSoft else ElevatedSlate)
                                            .border(1.dp, if (isSel) BrandPrimaryBlue else BorderStrokeDark, RoundedCornerShape(16.dp))
                                            .clickable { storefrontFilter = key }
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isSel) BrandPrimaryBlue else TextMuted
                                            )
                                        )
                                    }
                                }
                            }

                            val filteredSfOrders = remember(storefrontOrders, storefrontFilter, searchQuery) {
                                storefrontOrders.filter { o ->
                                    val matchesStatus = when (storefrontFilter) {
                                        "ALL" -> true
                                        "confirmed" -> o.status.lowercase() in listOf("confirmed", "packed", "dispatched")
                                        else -> o.status.equals(storefrontFilter, ignoreCase = true)
                                    }
                                    val matchesQ = searchQuery.isBlank() ||
                                        o.inquiryNumber.contains(searchQuery, ignoreCase = true) ||
                                        o.customerName.contains(searchQuery, ignoreCase = true) ||
                                        o.customerPhone.contains(searchQuery, ignoreCase = true) ||
                                        o.items.any { it.productName.contains(searchQuery, ignoreCase = true) }
                                    matchesStatus && matchesQ
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            if (isLoadingStorefront && storefrontOrders.isEmpty()) {
                                Box(
                                    modifier = Modifier.fillMaxWidth().weight(1f),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(color = BrandPrimaryBlue)
                                }
                            } else if (filteredSfOrders.isEmpty()) {
                                Box(
                                    modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (searchQuery.isBlank()) "No Storefront Orders yet." else "No matching storefront orders.",
                                        style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted)
                                    )
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier.fillMaxWidth().weight(1f),
                                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = com.digitalchopda.shared.core.designsystem.ChopdaLayoutTokens.FabListBottomPadding),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(filteredSfOrders, key = { it.id }) { sf ->
                                        val isConverted = sf.convertedOrderId != null && sf.convertedOrderId > 0L
                                        val statusTone = when (sf.status.lowercase()) {
                                            "delivered" -> com.digitalchopda.shared.core.designsystem.ChopdaTone.SUCCESS
                                            "cancelled" -> com.digitalchopda.shared.core.designsystem.ChopdaTone.DANGER
                                            "pending" -> com.digitalchopda.shared.core.designsystem.ChopdaTone.WARNING
                                            else -> com.digitalchopda.shared.core.designsystem.ChopdaTone.INFO
                                        }
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(14.dp))
                                                .clickable {
                                                    selectedStorefrontOrder = sf
                                                    coroutineScope.launch(kotlinx.coroutines.Dispatchers.Default) {
                                                        billingRepository.fetchStorefrontOrderDetail(sf.id).getOrNull()?.let { detailed ->
                                                            selectedStorefrontOrder = detailed
                                                        }
                                                    }
                                                },
                                            shape = RoundedCornerShape(14.dp),
                                            color = MidnightCardSurface,
                                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderStrokeDark)
                                        ) {
                                            Column(modifier = Modifier.padding(14.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = sf.inquiryNumber.ifBlank { "SF-${sf.id}" },
                                                        style = MaterialTheme.typography.labelMedium.copy(
                                                            fontWeight = FontWeight.Bold,
                                                            color = BrandPrimaryBlue
                                                        )
                                                    )
                                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                        if (isConverted) {
                                                            ChopdaStatusChip(
                                                                text = sf.convertedInvoiceNumber ?: "BILLED",
                                                                tone = com.digitalchopda.shared.core.designsystem.ChopdaTone.SUCCESS
                                                            )
                                                        }
                                                        ChopdaStatusChip(
                                                            text = sf.status.uppercase(),
                                                            tone = statusTone
                                                        )
                                                    }
                                                }
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = sf.customerName.ifBlank { "Online Customer" },
                                                            style = MaterialTheme.typography.titleSmall.copy(
                                                                fontWeight = FontWeight.Bold,
                                                                color = TextWhite
                                                            ),
                                                            maxLines = 1,
                                                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                                        )
                                                        Text(
                                                            text = "${sf.customerPhone} • ${sf.itemsCount.coerceAtLeast(sf.items.size)} item(s)",
                                                            style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                                                        )
                                                    }
                                                    Text(
                                                        text = CurrencyFormatter.formatINR(sf.totalAmount),
                                                        style = MaterialTheme.typography.titleMedium.copy(
                                                            fontWeight = FontWeight.ExtraBold,
                                                            color = TextWhite
                                                        )
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (selectedStorefrontOrder != null) {
        val sf = selectedStorefrontOrder!!
        val isConverted = sf.convertedOrderId != null && sf.convertedOrderId > 0L
        com.digitalchopda.shared.core.designsystem.ChopdaModalDialog(
            onDismissRequest = { if (!isStorefrontActionBusy) selectedStorefrontOrder = null },
            title = sf.inquiryNumber.ifBlank { "Storefront Order #${sf.id}" },
            subtitle = "${sf.customerName} • ${sf.customerPhone}",
            icon = Icons.Default.ShoppingBag,
            iconTint = BrandPrimaryBlue,
            isBottomSheet = true,
            buttons = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    androidx.compose.material3.OutlinedButton(
                        onClick = { selectedStorefrontOrder = null },
                        enabled = !isStorefrontActionBusy,
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Close", fontWeight = FontWeight.Bold)
                    }
                    if (!sf.status.equals("cancelled", ignoreCase = true)) {
                        if (!isConverted) {
                            OutlinedButton(
                                onClick = {
                                    if (activeCompany.isExpired) {
                                        selectedStorefrontOrder = null
                                        onOpenSubscriptionModal()
                                        return@OutlinedButton
                                    }
                                    isStorefrontActionBusy = true
                                    coroutineScope.launch {
                                        val res = billingRepository.convertStorefrontOrderToInvoice(sf.id, activeCompanyId)
                                        isStorefrontActionBusy = false
                                        if (res.isSuccess) {
                                            val newInvId = res.getOrNull() ?: 0L
                                            selectedStorefrontOrder = null
                                            reloadStorefrontOrders()
                                            container.feedbackDriver.showToast("✓ Storefront Order converted to Tax Invoice")
                                            if (newInvId > 0L) onNavigateToDocumentDetail("invoice", newInvId)
                                        } else {
                                            container.feedbackDriver.showToast(
                                                com.digitalchopda.shared.util.humanizeUserError(res.exceptionOrNull()?.message, "Could not convert order."),
                                                isError = true
                                            )
                                        }
                                    }
                                },
                                enabled = !isStorefrontActionBusy,
                                modifier = Modifier.weight(1.2f).height(46.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Quick Convert", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                        androidx.compose.material3.Button(
                            onClick = {
                                if (activeCompany.isExpired) {
                                    selectedStorefrontOrder = null
                                    onOpenSubscriptionModal()
                                    return@Button
                                }
                                if (isConverted) {
                                    val targetId = sf.convertedOrderId ?: 0L
                                    selectedStorefrontOrder = null
                                    if (targetId > 0L) onNavigateToDocumentDetail("invoice", targetId)
                                } else {
                                    val sfDigits = sf.customerPhone.filter { it.isDigit() }.takeLast(10)
                                    val matchedParty = if (sfDigits.length >= 10) {
                                        customers.firstOrNull {
                                            it.phone.filter { ch -> ch.isDigit() }.takeLast(10) == sfDigits
                                        }
                                    } else null

                                    selectedStorefrontOrder = null
                                    if (matchedParty != null) {
                                        onConvertStorefrontOrderToInvoice(
                                            sf.id,
                                            matchedParty.id,
                                            matchedParty.name,
                                            matchedParty.phone
                                        )
                                    } else {
                                        storefrontOrderForPartyAssign = sf
                                    }
                                }
                            },
                            enabled = !isStorefrontActionBusy,
                            modifier = Modifier.weight(1.5f).height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                containerColor = if (isConverted) EmeraldJama else BrandPrimaryBlue,
                                contentColor = Color.White
                            )
                        ) {
                            Text(
                                text = if (isStorefrontActionBusy) "Converting..." else if (isConverted) "View Tax Invoice" else "Review & Bill",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (!sf.deliveryAddress.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ElevatedSlate,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Delivery Address", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontWeight = FontWeight.Bold))
                            Text(sf.deliveryAddress, style = MaterialTheme.typography.bodySmall.copy(color = TextWhite))
                        }
                    }
                }
                val resolvedSfNote = sf.notes?.takeIf { it.isNotBlank() } ?: sf.customerNotes?.takeIf { it.isNotBlank() }
                if (!resolvedSfNote.isNullOrBlank()) {
                    Text("Notes: $resolvedSfNote", style = MaterialTheme.typography.bodySmall.copy(color = TextMuted))
                }
                Text("Order Status", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontWeight = FontWeight.Bold))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("pending", "confirmed", "packed", "dispatched", "delivered", "cancelled").forEach { st ->
                        val isCur = sf.status.equals(st, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isCur) BrandPrimaryBlue else ElevatedSlate)
                                .border(1.dp, if (isCur) BrandPrimaryBlue else BorderStrokeDark, RoundedCornerShape(10.dp))
                                .clickable(enabled = !isStorefrontActionBusy && !isCur) {
                                    isStorefrontActionBusy = true
                                    coroutineScope.launch {
                                        val res = billingRepository.updateStorefrontOrderStatus(sf.id, st)
                                        isStorefrontActionBusy = false
                                        if (res.isSuccess) {
                                            selectedStorefrontOrder = res.getOrNull() ?: sf.copy(status = st)
                                            reloadStorefrontOrders()
                                        } else {
                                            container.feedbackDriver.showToast(
                                                com.digitalchopda.shared.util.humanizeUserError(res.exceptionOrNull()?.message, "Could not update status."),
                                                isError = true
                                            )
                                        }
                                    }
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = st.replaceFirstChar { it.uppercase() },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (isCur) Color.White else TextWhite,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
                HorizontalDivider(color = BorderStrokeDark)
                Text("Line Items (${sf.items.size})", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontWeight = FontWeight.Bold))
                sf.items.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.productName, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold, color = TextWhite))
                            Text(
                                "${item.quantity} ${item.unit} × ${CurrencyFormatter.formatINR(item.unitPrice)} (${item.gstRate.toInt()}% GST)",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                            )
                        }
                        Text(CurrencyFormatter.formatINR(item.lineTotal), style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = TextWhite))
                    }
                }
                HorizontalDivider(color = BorderStrokeDark)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total Inquiry Value", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = TextWhite))
                    Text(CurrencyFormatter.formatINR(sf.totalAmount), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold, color = BrandPrimaryBlue))
                }
            }
        }
    }

    if (challanToConvert != null && purchaseRepository != null) {
        ChallanConvertDialog(
            challan = challanToConvert!!,
            purchaseRepository = purchaseRepository,
            onDismiss = { challanToConvert = null },
            onConverted = { msg ->
                challanToConvert = null
                reloadCloudLogistics()
                coroutineScope.launch(kotlinx.coroutines.Dispatchers.Default) {
                    billingRepository.syncInvoicesWithServer(activeCompanyId)
                }
                container.feedbackDriver.showToast("✓ $msg")
            }
        )
    }

    if (poToReceiveGrn != null && purchaseRepository != null) {
        PoReceiveGrnDialog(
            companyId = activeCompanyId,
            po = poToReceiveGrn!!,
            purchaseRepository = purchaseRepository,
            onDismiss = { poToReceiveGrn = null },
            onReceived = { msg ->
                poToReceiveGrn = null
                reloadCloudLogistics()
                container.feedbackDriver.showToast("✓ $msg")
            }
        )
    }

    if (showCreatePoDialog && purchaseRepository != null) {
        val supplierList = remember(customers) {
            customers.filter { it.partyType.equals("supplier", ignoreCase = true) || it.partyType.equals("both", ignoreCase = true) }.ifEmpty { customers }
        }
        QuickCreateLogisticsDocDialog(
            isPurchaseOrder = true,
            companyId = activeCompanyId,
            suppliers = supplierList,
            purchaseRepository = purchaseRepository,
            onDismiss = {
                showCreatePoDialog = false
            },
            onCreated = { msg ->
                showCreatePoDialog = false
                reloadCloudLogistics()
                container.feedbackDriver.showToast("✓ $msg")
            }
        )
    }

    if (showCreateDebitNoteDialog && purchaseRepository != null) {
        val supplierList = remember(customers) {
            customers.filter { it.partyType.equals("supplier", ignoreCase = true) || it.partyType.equals("both", ignoreCase = true) }.ifEmpty { customers }
        }
        CreateDebitNoteDialog(
            companyId = activeCompanyId,
            suppliers = supplierList,
            purchases = purchases,
            purchaseRepository = purchaseRepository,
            onDismiss = { showCreateDebitNoteDialog = false },
            onCreated = { msg ->
                showCreateDebitNoteDialog = false
                reloadCloudLogistics()
                container.feedbackDriver.showToast("✓ $msg")
            }
        )
    }

    if (selectedDebitNoteForDetail != null && purchaseRepository != null) {
        val dn = selectedDebitNoteForDetail!!
        com.digitalchopda.shared.core.designsystem.ChopdaModalDialog(
            onDismissRequest = { selectedDebitNoteForDetail = null },
            title = dn.debitNoteNumber,
            subtitle = "${dn.supplierName ?: "Supplier"} • ${dn.debitNoteDate?.take(10) ?: ""}",
            buttons = {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    com.digitalchopda.shared.core.designsystem.ChopdaModalSecondaryButton(
                        text = "Close",
                        onClick = { selectedDebitNoteForDetail = null },
                        modifier = Modifier.weight(1f)
                    )
                    com.digitalchopda.shared.core.designsystem.ChopdaModalPrimaryButton(
                        text = "View PDF",
                        onClick = {
                            selectedDebitNoteForDetail = null
                            coroutineScope.launch {
                                val cleanNum = com.digitalchopda.shared.core.document.PdfCacheUtils.sanitizeFilename(dn.debitNoteNumber)
                                val pdfPath = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                                    purchaseRepository.downloadDebitNotePdf(dn.id, "DebitNote_${cleanNum}.pdf")
                                }
                                if (!pdfPath.isNullOrBlank()) {
                                    onNavigateToPdfViewer(pdfPath, dn.id, dn.supplierName ?: "Supplier", "", dn.debitNoteNumber)
                                } else {
                                    container.feedbackDriver.showToast("Could not load Debit Note PDF", isError = true)
                                }
                            }
                        },
                        modifier = Modifier.weight(1.2f)
                    )
                }
            }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Reason: ${dn.reason ?: "Purchase Return"}", fontSize = 12.sp, color = TextMuted)
                if (!dn.originalPurchaseNumber.isNullOrBlank()) {
                    Text("Original Bill: ${dn.originalPurchaseNumber}", fontSize = 12.sp, color = BrandPrimaryBlue, fontWeight = FontWeight.SemiBold)
                }
                if (!dn.items.isNullOrEmpty()) {
                    HorizontalDivider(color = BorderStrokeDark)
                    dn.items!!.forEach { item ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${item.description} × ${item.quantity}", fontSize = 12.5.sp, color = TextPrimary, modifier = Modifier.weight(1f))
                            Text(CurrencyFormatter.formatINR(item.totalAmount), fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        }
                    }
                } else if (!dn.itemsSummary.isNullOrBlank()) {
                    Text(dn.itemsSummary, fontSize = 12.sp, color = TextPrimary)
                }
                HorizontalDivider(color = BorderStrokeDark)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Subtotal: ${CurrencyFormatter.formatINR(dn.subtotal)}", fontSize = 11.5.sp, color = TextMuted)
                    Text("Tax: ${CurrencyFormatter.formatINR(dn.taxAmount)}", fontSize = 11.5.sp, color = TextMuted)
                    Text("Total: ${CurrencyFormatter.formatINR(dn.totalAmount)}", fontSize = 13.sp, fontWeight = FontWeight.Black, color = WarningAmber)
                }
            }
        }
    }

    if (debitNoteToDelete != null && purchaseRepository != null) {
        val dn = debitNoteToDelete!!
        com.digitalchopda.shared.core.designsystem.ChopdaConfirmDialog(
            onDismissRequest = { debitNoteToDelete = null },
            title = "Delete Debit Note ${dn.debitNoteNumber}?",
            message = "This will reverse supplier credit and any returned inventory impact for this debit note.",
            confirmText = "Delete",
            isDanger = true,
            onConfirm = {
                debitNoteToDelete = null
                coroutineScope.launch {
                    val res = purchaseRepository.deleteDebitNoteRemote(activeCompanyId, dn.id)
                    if (res.isSuccess) {
                        reloadCloudLogistics()
                        container.feedbackDriver.showToast("Debit Note ${dn.debitNoteNumber} deleted")
                    } else {
                        container.feedbackDriver.showToast(
                            com.digitalchopda.shared.util.humanizeUserError(res.exceptionOrNull()?.message, "Could not delete debit note."),
                            isError = true
                        )
                    }
                }
            }
        )
    }

    if (storefrontOrderForPartyAssign != null) {
        val sfAssign = storefrontOrderForPartyAssign!!
        StorefrontPartyAssignDialog(
            storefrontOrder = sfAssign,
            existingParties = customers,
            companyId = activeCompanyId,
            customerRepository = customerRepository,
            onDismiss = { storefrontOrderForPartyAssign = null },
            onPartyAssigned = { pId, pName, pPhone ->
                storefrontOrderForPartyAssign = null
                onConvertStorefrontOrderToInvoice(sfAssign.id, pId, pName, pPhone)
            }
        )
    }

    if (purchaseToPay != null && purchaseRepository != null) {
        QuickPayPurchaseDialog(
            purchase = purchaseToPay!!,
            purchaseRepository = purchaseRepository,
            onDismiss = { purchaseToPay = null },
            onPaid = {
                purchaseToPay = null
                container.feedbackDriver.showToast("✓ Purchase payout recorded")
            }
        )
    }

    if (selectedPurchaseForDetail != null) {
        val pur = selectedPurchaseForDetail!!
        val suppName = customers.firstOrNull { it.id == pur.supplierId || it.serverContactId == pur.supplierId }?.name
            ?: "Supplier #${pur.supplierId}"
        com.digitalchopda.shared.core.designsystem.ChopdaModalDialog(
            onDismissRequest = { selectedPurchaseForDetail = null },
            title = pur.purchaseNumber,
            subtitle = "$suppName • ${platformFormatDate(pur.purchaseDate, "dd MMM yyyy")}",
            buttons = {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (purchaseRepository != null) {
                        com.digitalchopda.shared.core.designsystem.ChopdaModalSecondaryButton(
                            text = "Edit",
                            onClick = {
                                selectedPurchaseForDetail = null
                                if (activeCompany.isExpired) onOpenSubscriptionModal() else onNavigateToEditPurchase(pur.id)
                            },
                            contentColor = BrandPrimaryBlue,
                            modifier = Modifier.weight(1f)
                        )
                        com.digitalchopda.shared.core.designsystem.ChopdaModalSecondaryButton(
                            text = "Clone",
                            onClick = {
                                selectedPurchaseForDetail = null
                                if (activeCompany.isExpired) onOpenSubscriptionModal() else onNavigateToClonePurchase(pur.id)
                            },
                            contentColor = BrandPrimaryBlue,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (!pur.paymentStatus.equals("paid", ignoreCase = true) && purchaseRepository != null) {
                        com.digitalchopda.shared.core.designsystem.ChopdaModalPrimaryButton(
                            text = "Pay Bill",
                            containerColor = EmeraldJama,
                            onClick = {
                                selectedPurchaseForDetail = null
                                purchaseToPay = pur
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val billRef = pur.supplierInvoiceNo.ifBlank { pur.vendorBillNumber }
                if (billRef.isNotBlank()) {
                    Text("Vendor Bill #: $billRef", fontSize = 12.sp, color = TextMuted, fontWeight = FontWeight.SemiBold)
                }
                Text("Status: ${pur.paymentStatus.uppercase()}", fontSize = 12.sp, color = TextSubtle)
                HorizontalDivider(color = BorderStrokeDark)
                pur.items.forEach { item ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${item.productName} × ${item.quantity}", fontSize = 12.5.sp, color = TextPrimary, modifier = Modifier.weight(1f))
                        Text(CurrencyFormatter.formatINR(item.totalAmount), fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    }
                }
                HorizontalDivider(color = BorderStrokeDark)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Taxable: ${CurrencyFormatter.formatINR(pur.subtotal)}", fontSize = 11.5.sp, color = TextMuted)
                    Text("GST: ${CurrencyFormatter.formatINR(pur.taxAmount)}", fontSize = 11.5.sp, color = TextMuted)
                    Text("Total: ${CurrencyFormatter.formatINR(pur.grandTotal)}", fontSize = 13.sp, fontWeight = FontWeight.Black, color = EmeraldJama)
                }
                if (pur.notes.isNotBlank()) {
                    Text("Notes: ${pur.notes}", fontSize = 11.5.sp, color = TextSubtle)
                }
            }
        }
    }

    if (showPickSupplierForPayoutDialog) {
        val supplierChoices = remember(customers) {
            customers.filter {
                it.partyType.equals("supplier", ignoreCase = true) ||
                    it.partyType.equals("both", ignoreCase = true) ||
                    it.balance < 0.0
            }.ifEmpty { customers }
        }
        com.digitalchopda.shared.core.designsystem.ChopdaModalDialog(
            onDismissRequest = { showPickSupplierForPayoutDialog = false },
            title = "Select Supplier for Payment Out",
            subtitle = "Choose party to record payout"
        ) {
            if (supplierChoices.isEmpty()) {
                Text("No suppliers found. Add a supplier in Parties tab first.", color = TextMuted, fontSize = 12.5.sp)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    supplierChoices.take(25).forEach { supp ->
                        Surface(
                            modifier = Modifier.fillMaxWidth().clickable {
                                showPickSupplierForPayoutDialog = false
                                supplierForQuickPaymentOut = supp
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = ElevatedSlate,
                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderStrokeDark)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(supp.name, fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 13.5.sp)
                                    if (supp.phone.isNotBlank()) Text(supp.phone, color = TextSubtle, fontSize = 11.sp)
                                }
                                Text(CurrencyFormatter.formatINR(kotlin.math.abs(supp.balance)), fontWeight = FontWeight.Bold, color = RubyUdhar, fontSize = 12.5.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    if (supplierForQuickPaymentOut != null) {
        val supp = supplierForQuickPaymentOut!!
        val suppUnpaidPurchases = remember(purchases, supp.id, supp.serverContactId) {
            purchases.filter { p ->
                (p.supplierId == supp.id || (supp.serverContactId != null && p.supplierId == supp.serverContactId)) &&
                    !p.paymentStatus.equals("paid", ignoreCase = true)
            }
        }
        com.digitalchopda.shared.presentation.party.RecordPaymentOutDialog(
            companyId = activeCompany.id,
            partyId = supp.id,
            partyName = supp.name,
            currentBalanceDue = kotlin.math.abs(supp.balance),
            unpaidPurchases = suppUnpaidPurchases,
            customerRepository = customerRepository,
            onDismiss = { supplierForQuickPaymentOut = null },
            onPaymentRecorded = { supplierForQuickPaymentOut = null }
        )
    }

    if ((showCreateChallanDialog || challanToEdit != null) && purchaseRepository != null) {
        CreateEditChallanDialog(
            existingChallan = challanToEdit,
            customers = customers,
            purchaseRepository = purchaseRepository,
            onDismiss = {
                showCreateChallanDialog = false
                challanToEdit = null
            },
            onSaved = {
                showCreateChallanDialog = false
                challanToEdit = null
                reloadCloudLogistics()
            }
        )
    }

    if (lockedFeatureTitle != null) {
        com.digitalchopda.shared.core.designsystem.PlanFeatureLockedDialog(
            onDismissRequest = { lockedFeatureTitle = null },
            featureName = lockedFeatureTitle!!,
            requiredPlan = "GROWTH PRO",
            description = lockedFeatureDesc,
            onUpgradeClick = {
                lockedFeatureTitle = null
                onOpenSubscriptionModal()
            }
        )
    }

    if (showPosShiftModal) {
        val isShiftOpen = currentPosShift?.status.equals("open", ignoreCase = true)
        var cashierNameStr by remember { mutableStateOf(currentPosShift?.cashierName ?: "Counter Cashier") }
        var cashFloatStr by remember { mutableStateOf("") }
        var shiftNotes by remember { mutableStateOf("") }
        var isWorking by remember { mutableStateOf(false) }
        val liveStats = currentPosShift?.liveStats

        ChopdaModalDialog(
            onDismissRequest = { if (!isWorking) showPosShiftModal = false },
            title = if (isShiftOpen) "Close POS Cashier Shift" else "Open POS Cashier Shift",
            subtitle = if (isShiftOpen) "Expected Cash: ${CurrencyFormatter.formatINR(currentPosShift?.effectiveExpectedCash ?: 0.0)}" else "Start daily counter drawer float"
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (isShiftOpen) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ElevatedSlate,
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderStrokeDark),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Opening Float", color = TextMuted, fontSize = 11.5.sp)
                                Text(CurrencyFormatter.formatINR(liveStats?.openingCashFloat ?: currentPosShift?.openingCash ?: 0.0), fontWeight = FontWeight.SemiBold, color = TextPrimary, fontSize = 11.5.sp)
                            }
                            if (liveStats != null) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("+ Cash Sales In", color = TextMuted, fontSize = 11.5.sp)
                                    Text("+${CurrencyFormatter.formatINR(liveStats.cashPaymentsIn)}", fontWeight = FontWeight.SemiBold, color = EmeraldJama, fontSize = 11.5.sp)
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("- Cash Expenses", color = TextMuted, fontSize = 11.5.sp)
                                    Text("-${CurrencyFormatter.formatINR(liveStats.cashExpensesPaid)}", fontWeight = FontWeight.SemiBold, color = com.digitalchopda.shared.core.designsystem.DangerRed, fontSize = 11.5.sp)
                                }
                                HorizontalDivider(color = BorderStrokeDark)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("System Expected Cash", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 12.sp)
                                    Text(CurrencyFormatter.formatINR(liveStats.systemExpectedCash), fontWeight = FontWeight.ExtraBold, color = BrandPrimaryBlue, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                } else {
                    androidx.compose.material3.OutlinedTextField(
                        value = cashierNameStr,
                        onValueChange = { cashierNameStr = it },
                        label = { Text("Cashier Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                androidx.compose.material3.OutlinedTextField(
                    value = cashFloatStr,
                    onValueChange = { cashFloatStr = it },
                    label = { Text(if (isShiftOpen) "Counted Closing Cash (₹) *" else "Opening Cash Float (₹) *") },
                    singleLine = true,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                androidx.compose.material3.OutlinedTextField(
                    value = shiftNotes,
                    onValueChange = { shiftNotes = it },
                    label = { Text("Shift Notes (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    com.digitalchopda.shared.core.designsystem.ChopdaModalSecondaryButton(
                        text = "Cancel",
                        onClick = { showPosShiftModal = false },
                        enabled = !isWorking,
                        modifier = Modifier.weight(1f)
                    )
                    com.digitalchopda.shared.core.designsystem.ChopdaModalPrimaryButton(
                        text = if (isWorking) "Updating..." else if (isShiftOpen) "Close Shift" else "Open Shift",
                        containerColor = if (isShiftOpen) com.digitalchopda.shared.core.designsystem.DangerRed else EmeraldJama,
                        enabled = !isWorking,
                        isLoading = isWorking,
                        modifier = Modifier.weight(1.3f),
                        onClick = {
                            val amt = cashFloatStr.toDoubleOrNull() ?: 0.0
                            isWorking = true
                            coroutineScope.launch {
                                val res = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                                    if (isShiftOpen) {
                                        container.apiService.closePosShift(
                                            com.digitalchopda.shared.network.ApiClosePosShiftRequest(
                                                shiftId = currentPosShift?.id?.takeIf { it > 0L },
                                                closingCashPhysical = amt,
                                                notes = shiftNotes.trim().ifBlank { null }
                                            )
                                        )
                                    } else {
                                        container.apiService.openPosShift(
                                            com.digitalchopda.shared.network.ApiOpenPosShiftRequest(
                                                cashierName = cashierNameStr.trim().ifBlank { null },
                                                openingCashFloat = amt,
                                                notes = shiftNotes.trim().ifBlank { null }
                                            )
                                        )
                                    }
                                }
                                isWorking = false
                                if (res.isSuccessful) {
                                    val env = res.body()
                                    currentPosShift = if (isShiftOpen) null else env?.shift
                                    showPosShiftModal = false
                                    val auditMsg = env?.audit?.let { a ->
                                        if (a.isBalanced) "POS Shift closed (Exact match)"
                                        else "POS Shift closed (Diff: ${CurrencyFormatter.formatINR(a.discrepancyAmount)})"
                                    }
                                    container.feedbackDriver.showToast(auditMsg ?: if (isShiftOpen) "POS Shift closed" else "POS Shift opened")
                                } else {
                                    container.feedbackDriver.showToast("Could not update POS shift. Please try again.", isError = true)
                                }
                            }
                        }
                    )
                }
            }
        }
    }

    if (challanToDelete != null && purchaseRepository != null) {
        val ch = challanToDelete!!
        ChopdaConfirmDialog(
            onDismissRequest = { challanToDelete = null },
            title = "Delete ${ch.challanNumber}?",
            message = "Delete delivery challan for ${ch.customerName ?: "customer"}? Dispatched stock will be restored.",
            confirmText = "Delete",
            isDanger = true,
            onConfirm = {
                challanToDelete = null
                coroutineScope.launch {
                    val res = purchaseRepository.deleteDeliveryChallan(ch.id)
                    if (res.isSuccess) {
                        serverChallans = serverChallans.filterNot { it.id == ch.id }
                        reloadCloudLogistics()
                        container.feedbackDriver.showToast("Challan deleted")
                    } else {
                        val rawMsg = res.exceptionOrNull()?.message
                        val msg = com.digitalchopda.shared.util.humanizeUserError(rawMsg, "Cannot delete challan.")
                        container.feedbackDriver.showToast(msg, isError = true)
                        if (rawMsg?.contains("Starter", ignoreCase = true) == true || rawMsg?.contains("Growth Pro", ignoreCase = true) == true || rawMsg?.contains("upgrade", ignoreCase = true) == true || rawMsg?.contains("expired", ignoreCase = true) == true) {
                            onOpenSubscriptionModal()
                        }
                    }
                }
            }
        )
    }

    if (showPurchaseDeleteBlockedDialog && purchaseToDelete != null) {
        val pur = purchaseToDelete!!
        val dnCount = purchaseDeleteImpact?.debitNotes?.size ?: 0
        ChopdaConfirmDialog(
            onDismissRequest = {
                showPurchaseDeleteBlockedDialog = false
                purchaseToDelete = null
            },
            title = "Cannot Delete ${pur.purchaseNumber}",
            message = "This purchase bill has $dnCount linked Debit Note(s). Void or remove the Debit Note(s) first before deleting this purchase.",
            confirmText = "OK",
            isDanger = false,
            onConfirm = {
                showPurchaseDeleteBlockedDialog = false
                purchaseToDelete = null
            }
        )
    }

    if (showPurchaseDeleteSettlementDialog && purchaseToDelete != null && purchaseRepository != null) {
        val pur = purchaseToDelete!!
        val payCount = purchaseDeleteImpact?.payments?.size ?: 0
        ChopdaModalDialog(
            onDismissRequest = {
                showPurchaseDeleteSettlementDialog = false
                purchaseToDelete = null
            },
            title = "Delete Purchase & Linked Payouts?",
            subtitle = pur.purchaseNumber
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "This purchase has $payCount linked supplier payout(s). Choose how to handle them:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )
                Button(
                    onClick = {
                        showPurchaseDeleteSettlementDialog = false
                        purchaseToDelete = null
                        coroutineScope.launch {
                            val targetId = purchaseRepository.getServerPurchaseId(pur.id)
                            val res = purchaseRepository.deletePurchaseWithAction(targetId, "keep_advance")
                            if (res.isSuccess) {
                                purchaseRepository.syncPurchasesWithServer(activeCompanyId)
                                container.feedbackDriver.showToast("Purchase deleted & payout kept as advance")
                            } else {
                                container.feedbackDriver.showToast(
                                    com.digitalchopda.shared.util.humanizeUserError(res.exceptionOrNull()?.message, "Could not delete purchase."),
                                    isError = true
                                )
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue)
                ) {
                    Text("Delete & Keep Payout as Advance", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(
                    onClick = {
                        showPurchaseDeleteSettlementDialog = false
                        purchaseToDelete = null
                        coroutineScope.launch {
                            val targetId = purchaseRepository.getServerPurchaseId(pur.id)
                            val res = purchaseRepository.deletePurchaseWithAction(targetId, "void_payments")
                            if (res.isSuccess) {
                                purchaseRepository.syncPurchasesWithServer(activeCompanyId)
                                container.feedbackDriver.showToast("Purchase & linked payouts deleted")
                            } else {
                                container.feedbackDriver.showToast(
                                    com.digitalchopda.shared.util.humanizeUserError(res.exceptionOrNull()?.message, "Could not delete purchase."),
                                    isError = true
                                )
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = com.digitalchopda.shared.core.designsystem.DangerRed)
                ) {
                    Text("Delete Purchase & Linked Payouts", fontWeight = FontWeight.SemiBold)
                }
                TextButton(
                    onClick = {
                        showPurchaseDeleteSettlementDialog = false
                        purchaseToDelete = null
                    },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Cancel", color = TextMuted)
                }
            }
        }
    }

    if (showPurchaseDeleteConfirmDialog && purchaseToDelete != null && purchaseRepository != null) {
        val pur = purchaseToDelete!!
        ChopdaConfirmDialog(
            onDismissRequest = {
                showPurchaseDeleteConfirmDialog = false
                purchaseToDelete = null
            },
            title = "Delete ${pur.purchaseNumber}?",
            message = "This will permanently remove this purchase bill and reverse its inward stock. This cannot be undone.",
            confirmText = "Delete",
            isDanger = true,
            onConfirm = {
                showPurchaseDeleteConfirmDialog = false
                purchaseToDelete = null
                coroutineScope.launch {
                    val targetId = purchaseRepository.getServerPurchaseId(pur.id)
                    val res = purchaseRepository.deletePurchaseWithAction(targetId, null)
                    if (res.isSuccess) {
                        purchaseRepository.syncPurchasesWithServer(activeCompanyId)
                        container.feedbackDriver.showToast("Purchase deleted")
                    } else {
                        container.feedbackDriver.showToast(
                            com.digitalchopda.shared.util.humanizeUserError(res.exceptionOrNull()?.message, "Could not delete purchase."),
                            isError = true
                        )
                    }
                }
            }
        )
    }

    // Modal Sheet: Create Credit Note Dialog
    if (showCreateCreditNoteDialog) {
        CreateCreditNoteDialog(
            companyRepository = companyRepository,
            customerRepository = customerRepository,
            billingRepository = billingRepository,
            creditNoteRepository = creditNoteRepository,
            pdfStorage = resolvedPdfStorage,
            onDismiss = { showCreateCreditNoteDialog = false },
            onCreditNoteCreated = { savedEntity, pdfFilePath ->
                showCreateCreditNoteDialog = false
                onNavigateToPdfViewer(
                    pdfFilePath,
                    savedEntity.id,
                    savedEntity.customerName,
                    savedEntity.customerPhone,
                    savedEntity.creditNoteNumber
                )
            }
        )
    }

    // Modal Sheet: Record Inward Purchase Dialog
    if (showRecordPurchaseDialog && purchaseRepository != null) {
        RecordPurchaseDialog(
            companyId = activeCompany.id,
            supplierId = 0L,
            supplierName = "",
            purchaseRepository = purchaseRepository,
            customerRepository = customerRepository,
            onDismiss = { showRecordPurchaseDialog = false },
            onPurchaseRecorded = {
                coroutineScope.launch {
                    purchaseRepository.syncPurchasesWithServer(activeCompany.id)
                }
            },
            onNavigateToPdfViewer = { filePath, invoiceId, customerName, customerPhone, invoiceNumber, _, _ ->
                onNavigateToPdfViewer(filePath, invoiceId, customerName, customerPhone, invoiceNumber)
            },
            onNavigateToDocumentDetail = onNavigateToDocumentDetail
        )
    }
}

/**
 * Invoice Item Card
 */
@Composable
fun InvoiceItemCard(
    invoice: InvoiceEntity,
    onClick: () -> Unit,
    onAdvanceFulfillment: ((InvoiceEntity) -> Unit)? = null
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .bouncyClick(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = MidnightCardSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderStrokeDark)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = invoice.invoiceNumber,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Black,
                            color = BrandPrimaryBlue
                        )
                    )
                    Text(
                        text = platformFormatDate(invoice.createdAt, "dd MMM yyyy"),
                        style = MaterialTheme.typography.labelSmall.copy(color = TextSubtle)
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val fulfillment = invoice.fulfillmentStatus.lowercase()
                    val showFulfillmentBadge = fulfillment in listOf("ready", "dispatched", "delivered")
                    if (showFulfillmentBadge) {
                        val (fText, fTone) = when (fulfillment) {
                            "ready" -> "READY" to ChopdaTone.INFO
                            "dispatched" -> "DISPATCHED" to ChopdaTone.PURPLE
                            "delivered" -> "DELIVERED" to ChopdaTone.SUCCESS
                            else -> "NOT READY" to ChopdaTone.WARNING
                        }
                        ChopdaStatusChip(text = fText, tone = fTone, compact = true)
                    }

                    val (badgeText, badgeTone) = when (invoice.status.uppercase()) {
                        "PAID" -> "PAID" to ChopdaTone.SUCCESS
                        "PARTIAL" -> "PARTIAL" to ChopdaTone.WARNING
                        else -> "UNPAID" to ChopdaTone.DANGER
                    }

                    ChopdaStatusChip(text = badgeText, tone = badgeTone, compact = true)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = ElevatedSlate)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = invoice.customerName.ifBlank { "Walk-in Customer" },
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextWhite
                        ),
                        maxLines = 1,
                        modifier = Modifier.basicMarquee(iterations = Int.MAX_VALUE)
                    )
                    if (invoice.itemsSummary.isNotBlank()) {
                        Text(
                            text = invoice.itemsSummary,
                            style = MaterialTheme.typography.bodySmall.copy(color = TextMuted),
                            maxLines = 1,
                            modifier = Modifier.basicMarquee(iterations = Int.MAX_VALUE)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = CurrencyFormatter.formatINR(invoice.grandTotal),
                        textAlign = TextAlign.End,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            color = TextWhite
                        )
                    )
                    if (!invoice.status.equals("PAID", ignoreCase = true)) {
                        Text(
                            text = "Due: ${CurrencyFormatter.formatINR(invoice.balanceDue)}",
                            textAlign = TextAlign.End,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = RubyUdhar,
                                fontSize = 11.sp
                            )
                        )
                    } else {
                        Text(
                            text = "Mode: ${invoice.paymentMode}",
                            textAlign = TextAlign.End,
                            style = MaterialTheme.typography.labelSmall.copy(color = TextSubtle, fontSize = 10.sp)
                        )
                    }
                }
            }

            val advanceFn = onAdvanceFulfillment
            if (advanceFn != null && invoice.fulfillmentStatus.lowercase() in listOf("ready", "dispatched")) {
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = ElevatedSlate.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Fulfillment Action:",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextSubtle, fontSize = 11.sp)
                    )
                    val actionData = when (invoice.fulfillmentStatus.lowercase()) {
                        "not_ready" -> "Mark Ready" to ChopdaTone.INFO
                        "ready" -> "Mark Dispatched" to ChopdaTone.PURPLE
                        "dispatched" -> "Mark Delivered" to ChopdaTone.SUCCESS
                        else -> null
                    }
                    if (actionData != null) {
                        ChopdaStatusChip(
                            text = actionData.first,
                            tone = actionData.second,
                            modifier = Modifier.bouncyClick { onAdvanceFulfillment(invoice) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BillingHubMenuRow(
    emoji: String,
    title: String,
    subtitle: String,
    badge: String? = null,
    badgeColor: Color = TextWhite,
    quickActionText: String? = null,
    onQuickAction: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = MidnightCardSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderStrokeDark)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(ElevatedSlate),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = emoji, fontSize = 18.sp)
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextWhite
                        )
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!badge.isNullOrBlank()) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = badgeColor
                        )
                    )
                }
                if (!quickActionText.isNullOrBlank() && onQuickAction != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(BrandAccentSoft)
                            .border(1.dp, BrandPrimaryBlue.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                            .clickable(onClick = onQuickAction)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = quickActionText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = BrandPrimaryBlue
                            )
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Open",
                    tint = TextSubtle,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}


@Composable
fun QuotationItemCard(
    quotation: QuotationEntity,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .bouncyClick(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = MidnightCardSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderStrokeDark)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = quotation.proformaNumber?.takeIf { it.isNotBlank() } ?: quotation.quotationNumber,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Black,
                                color = BrandPrimaryBlueInk
                            )
                        )
                        if (quotation.docType.equals("proforma", ignoreCase = true)) {
                            ChopdaStatusChip(
                                text = "PRO-FORMA",
                                tone = ChopdaTone.INDIGO,
                                compact = true
                            )
                        }
                    }
                    Text(
                        text = platformFormatDate(quotation.createdAt, "dd MMM yyyy"),
                        style = MaterialTheme.typography.labelSmall.copy(color = TextSubtle)
                    )
                }

                val (badgeText, badgeTone) = when (quotation.status.uppercase()) {
                    "CONVERTED" -> "CONVERTED" to ChopdaTone.SUCCESS
                    "ACCEPTED" -> "ACCEPTED" to ChopdaTone.SUCCESS
                    "DECLINED", "REJECTED" -> "DECLINED" to ChopdaTone.DANGER
                    "SENT" -> "SENT" to ChopdaTone.INFO
                    "EXPIRED" -> "EXPIRED" to ChopdaTone.NEUTRAL
                    else -> "PENDING" to ChopdaTone.WARNING
                }

                ChopdaStatusChip(text = badgeText, tone = badgeTone, compact = true)
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = ElevatedSlate)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = quotation.customerName.ifBlank { "Prospect" },
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextWhite
                        )
                    )
                    if (quotation.itemsSummary.isNotBlank()) {
                        Text(
                            text = quotation.itemsSummary,
                            style = MaterialTheme.typography.bodySmall.copy(color = TextMuted),
                            maxLines = 1
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = CurrencyFormatter.formatINR(quotation.grandTotal),
                        textAlign = TextAlign.End,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            color = BrandPrimaryBlueInk
                        )
                    )
                    Text(
                        text = "Estimate Total",
                        textAlign = TextAlign.End,
                        style = MaterialTheme.typography.labelSmall.copy(color = TextSubtle, fontSize = 10.sp)
                    )
                }
            }
        }
    }
}

/**
 * Credit Note Item Card (Sales Return)
 */

@Composable
fun CreditNoteItemCard(
    creditNote: CreditNoteEntity,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .bouncyClick(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = MidnightCardSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderStrokeDark)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = creditNote.creditNoteNumber,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Black,
                            color = RubyUdhar
                        )
                    )
                    Text(
                        text = platformFormatDate(creditNote.createdAt, "dd MMM yyyy"),
                        style = MaterialTheme.typography.labelSmall.copy(color = TextSubtle)
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(RubyUdharBg)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = creditNote.reason.take(20),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = RubyUdhar,
                            fontSize = 11.sp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = ElevatedSlate)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = creditNote.customerName,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextWhite
                        )
                    )
                    if (creditNote.originalInvoiceNumber.isNotBlank()) {
                        Text(
                            text = "Bill: ${creditNote.originalInvoiceNumber}",
                            style = MaterialTheme.typography.bodySmall.copy(color = BrandPrimaryBlue),
                            maxLines = 1
                        )
                    } else if (creditNote.itemsSummary.isNotBlank()) {
                        Text(
                            text = creditNote.itemsSummary,
                            style = MaterialTheme.typography.bodySmall.copy(color = TextMuted),
                            maxLines = 1
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = CurrencyFormatter.formatINR(creditNote.totalAmount),
                        textAlign = TextAlign.End,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            color = RubyUdhar
                        )
                    )
                    Text(
                        text = "Credit Refund",
                        textAlign = TextAlign.End,
                        style = MaterialTheme.typography.labelSmall.copy(color = TextSubtle, fontSize = 10.sp)
                    )
                }
            }
        }
    }
}

/**
 * Inward Purchase Bill Item Card
 */

@Composable
fun PurchaseItemCard(
    purchase: Purchase,
    supplierName: String,
    onClick: () -> Unit,
    onPayClick: (() -> Unit)? = null,
    onEditClick: (() -> Unit)? = null,
    onDeleteClick: (() -> Unit)? = null
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .bouncyClick(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = MidnightCardSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderStrokeDark)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = purchase.purchaseNumber,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Black,
                                color = EmeraldJama
                            )
                        )
                        val billRef = purchase.supplierInvoiceNo.ifBlank { purchase.vendorBillNumber }
                        if (billRef.isNotBlank()) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "• Ref: $billRef",
                                style = MaterialTheme.typography.labelSmall.copy(color = TextSubtle)
                            )
                        }
                    }
                    Text(
                        text = platformFormatDate(purchase.purchaseDate, "dd MMM yyyy"),
                        style = MaterialTheme.typography.labelSmall.copy(color = TextSubtle)
                    )
                }

                val (badgeText, badgeTone) = when (purchase.paymentStatus.lowercase()) {
                    "paid" -> "PAID" to ChopdaTone.SUCCESS
                    "partially_paid" -> "PARTIAL" to ChopdaTone.WARNING
                    else -> "UNPAID" to ChopdaTone.DANGER
                }

                ChopdaStatusChip(text = badgeText, tone = badgeTone, compact = true)
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = ElevatedSlate)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = supplierName,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextWhite
                        )
                    )
                    if (purchase.notes.isNotBlank()) {
                        Text(
                            text = purchase.notes,
                            style = MaterialTheme.typography.bodySmall.copy(color = TextMuted),
                            maxLines = 1
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = CurrencyFormatter.formatINR(purchase.grandTotal),
                        textAlign = TextAlign.End,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            color = TextWhite
                        )
                    )
                    if (purchase.taxAmount > 0.0) {
                        Text(
                            text = "Tax: ${CurrencyFormatter.formatINR(purchase.taxAmount)}",
                            textAlign = TextAlign.End,
                            style = MaterialTheme.typography.labelSmall.copy(color = TextSubtle, fontSize = 10.sp)
                        )
                    }
                    if (onPayClick != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(EmeraldJama)
                                .bouncyClick { onPayClick() }
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("Pay ₹", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
            }
            if (onEditClick != null || onDeleteClick != null) {
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = ElevatedSlate)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (onEditClick != null) {
                        OutlinedButton(
                            onClick = onEditClick,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f).height(34.dp)
                        ) {
                            Text("Edit", color = BrandPrimaryBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (onDeleteClick != null) {
                        OutlinedButton(
                            onClick = onDeleteClick,
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, com.digitalchopda.shared.core.designsystem.DangerRed.copy(alpha = 0.4f)),
                            modifier = Modifier.weight(1f).height(34.dp)
                        ) {
                            Text("Delete", color = com.digitalchopda.shared.core.designsystem.DangerRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BillingBentoTile(
    modifier: Modifier = Modifier,
    emoji: String,
    title: String,
    metric: String,
    subtitle: String,
    accentColor: Color,
    quickActionLabel: String? = null,
    isHighlightedAction: Boolean = false,
    onQuickAction: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .bouncyClick(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (isHighlightedAction) accentColor.copy(alpha = 0.08f) else MidnightCardSurface,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isHighlightedAction) accentColor.copy(alpha = 0.45f) else BorderStrokeDark
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = emoji, fontSize = 16.sp)
                }
                if (!quickActionLabel.isNullOrBlank() && onQuickAction != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(BrandAccentSoft)
                            .border(1.dp, BrandPrimaryBlue.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                            .clickable(onClick = onQuickAction)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = quickActionLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = BrandPrimaryBlue,
                                fontSize = 11.sp
                            )
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextWhite,
                        fontSize = 13.5.sp
                    ),
                    maxLines = 1
                )
                Text(
                    text = metric,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Black,
                        color = if (isHighlightedAction) accentColor else TextPrimary,
                        fontSize = 16.sp
                    ),
                    maxLines = 1
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TextMuted,
                        fontSize = 11.sp
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun StorefrontPartyAssignDialog(
    storefrontOrder: com.digitalchopda.shared.network.ApiStorefrontOrderDto,
    existingParties: List<com.digitalchopda.shared.data.local.entity.CustomerEntity>,
    companyId: Long,
    customerRepository: CustomerRepository,
    onDismiss: () -> Unit,
    onPartyAssigned: (partyId: Long, partyName: String, partyPhone: String) -> Unit
) {
    val container = LocalChopdaContainer.current
    val scope = rememberCoroutineScope()
    var mode by remember { mutableStateOf("CREATE") } // CREATE | LINK
    var partyName by remember { mutableStateOf(storefrontOrder.customerName) }
    var partyPhone by remember { mutableStateOf(storefrontOrder.customerPhone) }
    var partyAddress by remember { mutableStateOf(storefrontOrder.deliveryAddress.orEmpty()) }
    var searchQuery by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }

    val filteredParties = remember(existingParties, searchQuery) {
        val q = searchQuery.trim()
        if (q.isBlank()) existingParties
        else existingParties.filter {
            it.name.contains(q, ignoreCase = true) || it.phone.contains(q, ignoreCase = true)
        }
    }

    com.digitalchopda.shared.core.designsystem.ChopdaModalDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        title = "Assign Party for Order",
        subtitle = "No party found for ${storefrontOrder.customerPhone.ifBlank { storefrontOrder.customerName }}",
        icon = Icons.Default.Add,
        iconTint = BrandPrimaryBlue,
        isBottomSheet = true,
        buttons = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                com.digitalchopda.shared.core.designsystem.ChopdaModalSecondaryButton(
                    text = "Cancel",
                    onClick = onDismiss,
                    enabled = !isSaving,
                    modifier = Modifier.weight(1f)
                )
                if (mode == "CREATE") {
                    androidx.compose.material3.Button(
                        onClick = {
                            val cleanName = partyName.trim()
                            if (cleanName.isBlank()) {
                                container.feedbackDriver.showToast("Enter party name")
                                return@Button
                            }
                            isSaving = true
                            scope.launch {
                                val entity = com.digitalchopda.shared.data.local.entity.CustomerEntity(
                                    companyId = companyId,
                                    name = cleanName,
                                    phone = partyPhone.trim(),
                                    address = partyAddress.trim(),
                                    partyType = "customer"
                                )
                                val res = customerRepository.createParty(entity)
                                isSaving = false
                                res.fold(
                                    onSuccess = { newId ->
                                        onPartyAssigned(newId, cleanName, partyPhone.trim())
                                    },
                                    onFailure = { err ->
                                        container.feedbackDriver.showToast(
                                            com.digitalchopda.shared.util.humanizeUserError(err.message, "Could not create party."),
                                            isError = true
                                        )
                                    }
                                )
                            }
                        },
                        enabled = !isSaving && partyName.isNotBlank(),
                        modifier = Modifier.weight(1.5f).height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = BrandPrimaryBlue,
                            contentColor = Color.White
                        )
                    ) {
                        Text(if (isSaving) "Creating..." else "Create & Open Invoice", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("CREATE" to "Create New Party", "LINK" to "Link Existing Party").forEach { (key, label) ->
                    val isSel = mode == key
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSel) BrandPrimaryBlue else ElevatedSlate)
                            .border(1.dp, if (isSel) BrandPrimaryBlue else BorderStrokeDark, RoundedCornerShape(10.dp))
                            .clickable { mode = key }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = if (isSel) Color.White else TextWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            if (mode == "CREATE") {
                androidx.compose.material3.OutlinedTextField(
                    value = partyName,
                    onValueChange = { partyName = it },
                    label = { Text("Party / Customer Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                androidx.compose.material3.OutlinedTextField(
                    value = partyPhone,
                    onValueChange = { partyPhone = it },
                    label = { Text("Phone Number") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                androidx.compose.material3.OutlinedTextField(
                    value = partyAddress,
                    onValueChange = { partyAddress = it },
                    label = { Text("Address") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
            } else {
                androidx.compose.material3.OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search existing party by name or phone") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                if (filteredParties.isEmpty()) {
                    Text(
                        text = "No matching parties found. Switch to 'Create New Party'.",
                        color = TextMuted,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth().height(220.dp).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        filteredParties.take(30).forEach { party ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(ElevatedSlate)
                                    .border(1.dp, BorderStrokeDark, RoundedCornerShape(10.dp))
                                    .clickable {
                                        onPartyAssigned(party.id, party.name, party.phone)
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(party.name, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    if (party.phone.isNotBlank()) {
                                        Text(party.phone, color = TextMuted, fontSize = 11.5.sp)
                                    }
                                }
                                Text("Select ›", color = BrandPrimaryBlue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
