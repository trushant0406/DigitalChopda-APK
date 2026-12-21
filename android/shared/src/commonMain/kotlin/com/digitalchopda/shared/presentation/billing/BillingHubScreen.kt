package com.digitalchopda.shared.presentation.billing

import com.digitalchopda.shared.LocalChopdaContainer
import com.digitalchopda.shared.PlatformBackHandler
import com.digitalchopda.shared.PdfScratchStorage
import com.digitalchopda.shared.platformFormatDate
import com.digitalchopda.shared.platformLog
import kotlinx.serialization.json.JsonPrimitive
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Storefront
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import com.digitalchopda.shared.network.ApiBillingHubSummaryResponse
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
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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

    val summaryJson = remember { Json { ignoreUnknownKeys = true; encodeDefaults = true } }
    var hubSummary by remember(activeCompanyId) {
        mutableStateOf<ApiBillingHubSummaryResponse?>(
            if (activeCompanyId > 0L) {
                val raw = container.tokenStorage.getPref("billing_hub_summary_$activeCompanyId")
                if (raw.isNotBlank()) runCatching { summaryJson.decodeFromString<ApiBillingHubSummaryResponse>(raw) }.getOrNull() else null
            } else null
        )
    }

    // Paginated server-backed list state for 50k+ scale (zero OOM, instant scroll & search)
    var remoteInvoicesPage by remember { mutableStateOf<List<InvoiceEntity>?>(null) }
    var invoicesPageNum by remember { mutableIntStateOf(1) }
    var invoicesHasMore by remember { mutableStateOf(true) }
    var isLoadingInvoicesPage by remember { mutableStateOf(false) }

    var remotePaymentsPage by remember { mutableStateOf<List<com.digitalchopda.shared.data.local.entity.PaymentEntity>?>(null) }
    var paymentsPageNum by remember { mutableIntStateOf(1) }
    var paymentsHasMore by remember { mutableStateOf(true) }
    var isLoadingPaymentsPage by remember { mutableStateOf(false) }

    var remoteQuotationsPage by remember { mutableStateOf<List<QuotationEntity>?>(null) }
    var quotationsPageNum by remember { mutableIntStateOf(1) }
    var quotationsHasMore by remember { mutableStateOf(true) }
    var isLoadingQuotationsPage by remember { mutableStateOf(false) }

    var remoteCreditNotesPage by remember { mutableStateOf<List<CreditNoteEntity>?>(null) }
    var creditNotesPageNum by remember { mutableIntStateOf(1) }
    var creditNotesHasMore by remember { mutableStateOf(true) }
    var isLoadingCreditNotesPage by remember { mutableStateOf(false) }

    var remotePurchasesPage by remember { mutableStateOf<List<Purchase>?>(null) }
    var purchasesPageNum by remember { mutableIntStateOf(1) }
    var purchasesHasMore by remember { mutableStateOf(true) }
    var isLoadingPurchasesPage by remember { mutableStateOf(false) }

    var challansPageNum by remember { mutableIntStateOf(1) }
    var challansHasMore by remember { mutableStateOf(true) }
    var isLoadingChallansPage by remember { mutableStateOf(false) }

    var poPageNum by remember { mutableIntStateOf(1) }
    var poHasMore by remember { mutableStateOf(true) }
    var isLoadingPoPage by remember { mutableStateOf(false) }

    var dnPageNum by remember { mutableIntStateOf(1) }
    var dnHasMore by remember { mutableStateOf(true) }
    var isLoadingDnPage by remember { mutableStateOf(false) }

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

    suspend fun refreshHubSummaryOnly() {
        if (activeCompanyId <= 0L) return
        billingRepository.fetchBillingHubSummary().getOrNull()?.let { fresh ->
            hubSummary = fresh
            runCatching {
                container.tokenStorage.putPref("billing_hub_summary_$activeCompanyId", summaryJson.encodeToString(fresh))
            }
        }
    }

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
        if (purchaseRepository == null || activeCompanyId <= 0L) return
        coroutineScope.launch(kotlinx.coroutines.Dispatchers.Default) {
            val q = searchQuery.trim().ifBlank { null }
            when {
                selectedSection == 0 && invoiceFilter == "CHALLANS" -> {
                    purchaseRepository.fetchDeliveryChallans(query = q, page = 1, limit = 50).getOrNull()?.let {
                        serverChallans = it
                        challansPageNum = 1
                        challansHasMore = it.size >= 50
                    }
                }
                selectedSection == 3 && purchasesSubTab == "PO" -> {
                    purchaseRepository.syncPurchaseOrders(activeCompanyId, query = q, page = 1, limit = 50).getOrNull()?.let {
                        serverPurchaseOrders = it
                        poPageNum = 1
                        poHasMore = it.size >= 50
                    }
                }
                selectedSection == 2 && returnsSubTab == "DN" -> {
                    purchaseRepository.syncDebitNotes(activeCompanyId, query = q, page = 1, limit = 50, lite = true).getOrNull()?.let {
                        serverDebitNotes = it
                        dnPageNum = 1
                        dnHasMore = it.size >= 50
                    }
                }
                selectedSection == 4 && paymentsSubTab == "IN" -> {
                    customerRepository.fetchPortalPaymentSubmissions("pending_verification").getOrNull()?.let { portalSubmissions = it }
                }
            }
            refreshHubSummaryOnly()
        }
    }

    LaunchedEffect(activeCompanyId) {
        if (activeCompanyId > 0L) {
            coroutineScope.launch(kotlinx.coroutines.Dispatchers.Default) {
                refreshHubSummaryOnly()
            }
        }
    }

    @OptIn(kotlinx.coroutines.FlowPreview::class)
    LaunchedEffect(activeCompanyId) {
        if (activeCompanyId <= 0L) return@LaunchedEffect
        com.digitalchopda.shared.core.network.SyncCoordinator.events
            .debounce(400L)
            .collect { event ->
                when (event.entity) {
                    "delivery_challans", "purchase_orders", "debit_notes", "purchases", "orders", "payments", "quotations", "credit_notes", "businesses", "fast_sync" -> {
                        refreshHubSummaryOnly()
                        if (selectedSection >= 0) reloadCloudLogistics()
                    }
                    "storefront_orders" -> {
                        refreshHubSummaryOnly()
                        if (selectedSection == 5) reloadStorefrontOrders()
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

    suspend fun loadSectionPage(reset: Boolean) {
        if (activeCompanyId <= 0L || selectedSection < 0) return
        val q = searchQuery.trim().ifBlank { null }
        when (selectedSection) {
            0 -> {
                if (invoiceFilter == "CHALLANS") {
                    if (purchaseRepository == null) return
                    val nextPage = if (reset) 1 else challansPageNum + 1
                    if (!reset && (!challansHasMore || isLoadingChallansPage)) return
                    isLoadingChallansPage = true
                    purchaseRepository.fetchDeliveryChallans(query = q, page = nextPage, limit = 50).getOrNull()?.let { rows ->
                        serverChallans = if (reset) rows else (serverChallans + rows).distinctBy { it.id }
                        challansPageNum = nextPage
                        challansHasMore = rows.size >= 50
                    }
                    isLoadingChallansPage = false
                } else {
                    val nextPage = if (reset) 1 else invoicesPageNum + 1
                    if (!reset && (!invoicesHasMore || isLoadingInvoicesPage)) return
                    isLoadingInvoicesPage = true
                    val statusParam = when (invoiceFilter) {
                        "PAID" -> "paid"
                        "UNPAID" -> "unpaid"
                        else -> null
                    }
                    billingRepository.fetchOrdersPage(activeCompanyId, status = statusParam, query = q, page = nextPage, limit = 50)
                        .onSuccess { rows ->
                            val base = if (reset) emptyList() else remoteInvoicesPage.orEmpty()
                            remoteInvoicesPage = (base + rows).distinctBy { it.serverOrderId ?: it.id }
                            invoicesPageNum = nextPage
                            invoicesHasMore = rows.size >= 50
                        }
                        .onFailure {
                            if (reset) remoteInvoicesPage = null
                        }
                    isLoadingInvoicesPage = false
                }
            }
            1 -> {
                val nextPage = if (reset) 1 else quotationsPageNum + 1
                if (!reset && (!quotationsHasMore || isLoadingQuotationsPage)) return
                isLoadingQuotationsPage = true
                val docTypeParam = when (quotationSubFilter) {
                    "PROFORMA" -> "proforma"
                    "QUOTATION" -> "quotation"
                    else -> null
                }
                quotationRepository.fetchQuotationsPage(activeCompanyId, docType = docTypeParam, query = q, page = nextPage, limit = 50)
                    .onSuccess { rows ->
                        val base = if (reset) emptyList() else remoteQuotationsPage.orEmpty()
                        remoteQuotationsPage = (base + rows).distinctBy { it.serverQuotationId ?: it.id }
                        quotationsPageNum = nextPage
                        quotationsHasMore = rows.size >= 50
                    }
                    .onFailure {
                        if (reset) remoteQuotationsPage = null
                    }
                isLoadingQuotationsPage = false
            }
            2 -> {
                if (returnsSubTab == "DN") {
                    if (purchaseRepository == null) return
                    val nextPage = if (reset) 1 else dnPageNum + 1
                    if (!reset && (!dnHasMore || isLoadingDnPage)) return
                    isLoadingDnPage = true
                    purchaseRepository.syncDebitNotes(activeCompanyId, query = q, page = nextPage, limit = 50, lite = true).getOrNull()?.let { rows ->
                        serverDebitNotes = if (reset) rows else (serverDebitNotes + rows).distinctBy { it.id }
                        dnPageNum = nextPage
                        dnHasMore = rows.size >= 50
                    }
                    isLoadingDnPage = false
                } else {
                    val nextPage = if (reset) 1 else creditNotesPageNum + 1
                    if (!reset && (!creditNotesHasMore || isLoadingCreditNotesPage)) return
                    isLoadingCreditNotesPage = true
                    creditNoteRepository.fetchCreditNotesPage(activeCompanyId, query = q, page = nextPage, limit = 50)
                        .onSuccess { rows ->
                            val base = if (reset) emptyList() else remoteCreditNotesPage.orEmpty()
                            remoteCreditNotesPage = (base + rows).distinctBy { it.serverCreditNoteId ?: it.id }
                            creditNotesPageNum = nextPage
                            creditNotesHasMore = rows.size >= 50
                        }
                        .onFailure {
                            if (reset) remoteCreditNotesPage = null
                        }
                    isLoadingCreditNotesPage = false
                }
            }
            3 -> {
                if (purchaseRepository == null) return
                if (purchasesSubTab == "PO") {
                    val nextPage = if (reset) 1 else poPageNum + 1
                    if (!reset && (!poHasMore || isLoadingPoPage)) return
                    isLoadingPoPage = true
                    purchaseRepository.syncPurchaseOrders(activeCompanyId, query = q, page = nextPage, limit = 50).getOrNull()?.let { rows ->
                        serverPurchaseOrders = if (reset) rows else (serverPurchaseOrders + rows).distinctBy { it.id }
                        poPageNum = nextPage
                        poHasMore = rows.size >= 50
                    }
                    isLoadingPoPage = false
                } else {
                    val nextPage = if (reset) 1 else purchasesPageNum + 1
                    if (!reset && (!purchasesHasMore || isLoadingPurchasesPage)) return
                    isLoadingPurchasesPage = true
                    purchaseRepository.fetchPurchasesPage(activeCompanyId, query = q, page = nextPage, limit = 50)
                        .onSuccess { rows ->
                            val base = if (reset) emptyList() else remotePurchasesPage.orEmpty()
                            remotePurchasesPage = (base + rows).distinctBy { it.serverPurchaseId ?: it.id }
                            purchasesPageNum = nextPage
                            purchasesHasMore = rows.size >= 50
                        }
                        .onFailure {
                            if (reset) remotePurchasesPage = null
                        }
                    isLoadingPurchasesPage = false
                }
            }
            4 -> {
                val isOut = paymentsSubTab == "OUT"
                val nextPage = if (reset) 1 else paymentsPageNum + 1
                if (!reset && (!paymentsHasMore || isLoadingPaymentsPage)) return
                isLoadingPaymentsPage = true
                val modeParam = when (paymentModeFilter) {
                    "CASH" -> "cash"
                    "UPI" -> "upi"
                    "BANK" -> "bank"
                    else -> null
                }
                val offset = (nextPage - 1) * 50
                billingRepository.fetchPaymentsPage(activeCompanyId, isOut = isOut, paymentMode = modeParam, query = q, limit = 50, offset = offset)
                    .onSuccess { rows ->
                        val base = if (reset) emptyList() else remotePaymentsPage.orEmpty()
                        remotePaymentsPage = (base + rows).distinctBy { it.serverPaymentId ?: it.id }
                        paymentsPageNum = nextPage
                        paymentsHasMore = rows.size >= 50
                    }
                    .onFailure {
                        if (reset) remotePaymentsPage = null
                    }
                if (reset && !isOut) {
                    customerRepository.fetchPortalPaymentSubmissions("pending_verification").getOrNull()?.let { portalSubmissions = it }
                }
                isLoadingPaymentsPage = false
            }
            5 -> {
                if (reset) reloadStorefrontOrders()
            }
        }
    }

    LaunchedEffect(
        activeCompanyId,
        selectedSection,
        searchQuery,
        invoiceFilter,
        quotationSubFilter,
        returnsSubTab,
        purchasesSubTab,
        paymentsSubTab,
        paymentModeFilter
    ) {
        if (activeCompanyId <= 0L || selectedSection < 0) return@LaunchedEffect
        if (searchQuery.isNotBlank()) kotlinx.coroutines.delay(280L)
        loadSectionPage(reset = true)
    }

    fun triggerBillingRefresh() {
        if (activeCompanyId <= 0L || isPullRefreshing) return
        isPullRefreshing = true
        coroutineScope.launch(kotlinx.coroutines.Dispatchers.Default) {
            try {
                refreshHubSummaryOnly()
                if (selectedSection >= 0) {
                    loadSectionPage(reset = true)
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
    val filteredPayments = remember(remotePaymentsPage, activePaymentsSource, searchQuery, paymentModeFilter) {
        remotePaymentsPage ?: activePaymentsSource.filter { p ->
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

    // Aggregate statistics (prefer exact server hub summary; fallback to Room cache when offline)
    val localTotalInvoiced = remember(invoices) { invoices.sumOf { it.grandTotal } }
    val localTotalPending = remember(invoices) { invoices.filter { !it.status.equals("PAID", ignoreCase = true) }.sumOf { it.balanceDue } }
    val localTotalReturns = remember(creditNotes) {
        creditNotes.filter {
            !it.status.equals("CANCELLED", ignoreCase = true) &&
                !it.status.equals("VOID", ignoreCase = true)
        }.sumOf { it.totalAmount }
    }
    val localTotalPurchases = remember(purchases) { purchases.sumOf { it.grandTotal } }

    val totalInvoiced = hubSummary?.invoices?.totalAmount ?: localTotalInvoiced
    val totalPending = hubSummary?.invoices?.dueAmount ?: localTotalPending
    val totalReturns = hubSummary?.creditNotes?.totalAmount ?: localTotalReturns
    val totalPurchases = hubSummary?.purchases?.totalAmount ?: localTotalPurchases

    val filteredInvoices = remember(remoteInvoicesPage, invoices, searchQuery, invoiceFilter) {
        remoteInvoicesPage ?: invoices.filter { inv ->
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
        }.sortedWith(
            compareByDescending<InvoiceEntity> { it.createdAt }
                .thenByDescending { it.serverOrderId ?: Long.MAX_VALUE }
                .thenByDescending { it.id }
        )
    }

    val filteredQuotations = remember(remoteQuotationsPage, quotations, searchQuery) {
        remoteQuotationsPage ?: quotations.filter { quote ->
            searchQuery.isBlank() ||
                quote.quotationNumber.contains(searchQuery, ignoreCase = true) ||
                quote.customerName.contains(searchQuery, ignoreCase = true) ||
                quote.customerPhone.contains(searchQuery) ||
                quote.itemsSummary.contains(searchQuery, ignoreCase = true)
        }.sortedWith(
            compareByDescending<QuotationEntity> { it.createdAt }
                .thenByDescending { it.serverQuotationId ?: Long.MAX_VALUE }
                .thenByDescending { it.id }
        )
    }

    val filteredCreditNotes = remember(remoteCreditNotesPage, creditNotes, searchQuery) {
        remoteCreditNotesPage ?: creditNotes.filter { cn ->
            searchQuery.isBlank() ||
                cn.creditNoteNumber.contains(searchQuery, ignoreCase = true) ||
                cn.customerName.contains(searchQuery, ignoreCase = true) ||
                cn.customerPhone.contains(searchQuery) ||
                cn.originalInvoiceNumber.contains(searchQuery, ignoreCase = true) ||
                cn.reason.contains(searchQuery, ignoreCase = true)
        }.sortedWith(
            compareByDescending<CreditNoteEntity> { it.createdAt }
                .thenByDescending { it.serverCreditNoteId ?: Long.MAX_VALUE }
                .thenByDescending { it.id }
        )
    }

    val customerNameLookup = remember(customers) {
        customers.associateBy { it.id } + customers.filter { it.serverContactId != null }.associateBy { it.serverContactId!! }
    }

    val filteredPurchases = remember(remotePurchasesPage, purchases, searchQuery, customerNameLookup) {
        remotePurchasesPage ?: purchases.filter { p ->
            val suppName = customerNameLookup[p.supplierId]?.name.orEmpty()
            searchQuery.isBlank() ||
                p.purchaseNumber.contains(searchQuery, ignoreCase = true) ||
                p.vendorBillNumber.contains(searchQuery, ignoreCase = true) ||
                p.supplierInvoiceNo.contains(searchQuery, ignoreCase = true) ||
                suppName.contains(searchQuery, ignoreCase = true) ||
                p.notes.contains(searchQuery, ignoreCase = true)
        }.sortedWith(
            compareByDescending<Purchase> { it.createdAt }
                .thenByDescending { it.serverPurchaseId ?: Long.MAX_VALUE }
                .thenByDescending { it.id }
        )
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

    val filteredChallans = remember(serverChallans, searchQuery) {
        if (searchQuery.isBlank()) serverChallans
        else serverChallans.filter {
            it.challanNumber.contains(searchQuery, ignoreCase = true) ||
                (it.customerName?.contains(searchQuery, ignoreCase = true) == true)
        }
    }

    val filteredDns = remember(serverDebitNotes, searchQuery) {
        if (searchQuery.isBlank()) serverDebitNotes
        else serverDebitNotes.filter {
            it.debitNoteNumber.contains(searchQuery, ignoreCase = true) ||
                (it.supplierName?.contains(searchQuery, ignoreCase = true) == true)
        }
    }

    val filteredPos = remember(serverPurchaseOrders, searchQuery) {
        if (searchQuery.isBlank()) serverPurchaseOrders
        else serverPurchaseOrders.filter {
            it.orderNumber.contains(searchQuery, ignoreCase = true) ||
                (it.supplierName?.contains(searchQuery, ignoreCase = true) == true)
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
            if (selectedSection < 0) {
                Surface(color = MidnightCardSurface, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "Billing & Documents",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp,
                                lineHeight = 29.sp,
                                letterSpacing = (-0.6).sp,
                                color = Color(0xFF0F172A)
                            ),
                            maxLines = 1
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Business,
                                contentDescription = null,
                                tint = Color(0xFF475569),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = activeCompany.firmName.ifBlank { "DigitalChopda" },
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp,
                                    color = Color(0xFF475569)
                                ),
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            } else {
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
                    val sectionSubtitle = "${activeCompany.firmName.ifBlank { "DigitalChopda" }} • Tap ← for All Categories"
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
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = MidnightCardSurface)
                    )
                    HorizontalDivider(color = BorderStrokeDark, thickness = 0.8.dp)
                }
            }
        },
        floatingActionButton = {
            when (selectedSection) {
                0 -> {
                    val isChallanMode = invoiceFilter == "CHALLANS"
                    val hasItems = if (isChallanMode) filteredChallans.isNotEmpty() else filteredInvoices.isNotEmpty()
                    if (hasItems && (!isChallanMode || purchaseRepository != null)) {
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
                }
                1 -> {
                    if (displayedQuotes.isNotEmpty()) {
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
                }
                2 -> {
                    val isDnMode = returnsSubTab == "DN"
                    val hasItems = if (isDnMode) filteredDns.isNotEmpty() else filteredCreditNotes.isNotEmpty()
                    if (hasItems && (!isDnMode || purchaseRepository != null)) {
                        val fabLabel = if (isDnMode) "Issue Debit Note" else "New Sales Return / Credit Note"
                        ExtendedFloatingActionButton(
                            onClick = {
                                when {
                                    activeCompany.isExpired -> onOpenSubscriptionModal()
                                    isDnMode -> showCreateDebitNoteDialog = true
                                    else -> onNavigateToCreateCreditNote()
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
                }
                3 -> {
                    val isPoMode = purchasesSubTab == "PO"
                    val hasItems = if (isPoMode) filteredPos.isNotEmpty() else filteredPurchases.isNotEmpty()
                    if (purchaseRepository != null && hasItems) {
                        val fabLabel = if (isPoMode) "Create Purchase Order" else "Record Purchase Bill"
                        ExtendedFloatingActionButton(
                            onClick = {
                                if (activeCompany.isExpired) {
                                    onOpenSubscriptionModal()
                                } else if (isPoMode) {
                                    showCreatePoDialog = true
                                } else {
                                    onNavigateToRecordPurchase()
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
                }
                4 -> {
                    if (paymentsSubTab == "OUT" && filteredPayments.isNotEmpty()) {
                        ExtendedFloatingActionButton(
                            onClick = {
                                if (activeCompany.isExpired) onOpenSubscriptionModal()
                                else showPickSupplierForPayoutDialog = true
                            },
                            containerColor = BrandPrimaryBlue,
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
                            text = CurrencyFormatter.formatCompactINR(totalInvoiced),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                color = TextWhite
                            )
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Udhar / Due", style = MaterialTheme.typography.labelSmall.copy(color = RubyUdhar))
                        Text(
                            text = CurrencyFormatter.formatCompactINR(totalPending),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                color = RubyUdhar
                            )
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Sales Returns", style = MaterialTheme.typography.labelSmall.copy(color = WarningAmber))
                        Text(
                            text = CurrencyFormatter.formatCompactINR(totalReturns),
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
                        val invCount = hubSummary?.invoices?.count ?: invoices.size
                        val invAmount = hubSummary?.invoices?.totalAmount ?: totalInvoiced
                        val invDue = hubSummary?.invoices?.dueAmount ?: totalPending
                        val payInCount = hubSummary?.paymentsIn?.count ?: receivedPayments.size
                        val payInAmount = hubSummary?.paymentsIn?.totalAmount ?: remember(receivedPayments) { receivedPayments.sumOf { it.amount } }
                        val quoCount = hubSummary?.quotations?.count ?: quotations.size
                        val quoAmount = hubSummary?.quotations?.totalAmount ?: remember(quotations) { quotations.sumOf { it.grandTotal } }
                        val cnCount = hubSummary?.creditNotes?.count ?: creditNotes.size
                        val cnAmount = hubSummary?.creditNotes?.totalAmount ?: totalReturns
                        val dcCount = hubSummary?.deliveryChallans?.count ?: serverChallans.size
                        val sfTotalCount = hubSummary?.storefrontOrders?.totalCount ?: storefrontSummary.totalCount
                        val sfPendingCount = hubSummary?.storefrontOrders?.pendingCount ?: storefrontSummary.pendingCount
                        val sfValue = hubSummary?.storefrontOrders?.totalValue ?: storefrontSummary.totalValue
                        val purCount = hubSummary?.purchases?.count ?: purchases.size
                        val purAmount = hubSummary?.purchases?.totalAmount ?: totalPurchases
                        val poCount = hubSummary?.purchaseOrders?.count ?: serverPurchaseOrders.size
                        val dnCount = hubSummary?.debitNotes?.count ?: serverDebitNotes.size
                        val payOutCount = hubSummary?.paymentsOut?.count ?: paymentsOut.size
                        val payOutAmount = hubSummary?.paymentsOut?.totalAmount ?: remember(paymentsOut) { paymentsOut.sumOf { it.amount } }

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFFF5F7FB))
                                .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Top Dual Quick Actions
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                BillingQuickActionButton(
                                    modifier = Modifier.weight(1f),
                                    title = "Tax Invoice",
                                    subtitle = "Fast GST Checkout",
                                    isPrimary = true,
                                    onClick = {
                                        if (activeCompany.isExpired) onOpenSubscriptionModal() else onNavigateToCreateInvoice()
                                    }
                                )
                                BillingQuickActionButton(
                                    modifier = Modifier.weight(1f),
                                    title = "Vendor Bill",
                                    subtitle = "Record Purchase / ITC Inward",
                                    isPrimary = false,
                                    onClick = {
                                        if (activeCompany.isExpired) onOpenSubscriptionModal() else onNavigateToRecordPurchase()
                                    }
                                )
                            }

                            // Section 1: Sales & receivables (6 categories)
                            BillingLedgerSectionHeader(
                                title = "Sales & receivables",
                                countLabel = "6 categories"
                            )
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(6f),
                                shape = RoundedCornerShape(11.dp),
                                color = Color.White,
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
                            ) {
                                Column(modifier = Modifier.fillMaxSize()) {
                                    BillingLedgerRow(
                                        modifier = Modifier.weight(1f),
                                        icon = Icons.Default.Receipt,
                                        iconBg = Color(0xFFEDF3FF),
                                        iconTint = Color(0xFF1D4ED8),
                                        title = "Tax Invoices",
                                        subtitlePrimary = "${CurrencyFormatter.formatIndianCount(invCount)} bills",
                                        subtitleAccent = "Due ${CurrencyFormatter.formatCompactINR(invDue)}",
                                        subtitleAccentColor = Color(0xFF92400E),
                                        valueText = CurrencyFormatter.formatCompactINR(invAmount),
                                        valueColor = Color(0xFF0F172A),
                                        actionPillLabel = "New",
                                        onActionPillClick = {
                                            if (activeCompany.isExpired) onOpenSubscriptionModal() else onNavigateToCreateInvoice()
                                        },
                                        onClick = {
                                            invoiceFilter = "ALL"
                                            selectedSection = 0
                                        }
                                    )
                                    HorizontalDivider(color = Color(0xFFE9EEF5), thickness = 1.dp)
                                    BillingLedgerRow(
                                        modifier = Modifier.weight(1f),
                                        icon = Icons.Default.ArrowDownward,
                                        iconBg = Color(0xFFE7F7EF),
                                        iconTint = Color(0xFF047857),
                                        title = "Payments In",
                                        subtitlePrimary = "${CurrencyFormatter.formatIndianCount(payInCount)} receipts",
                                        valueText = CurrencyFormatter.formatCompactINR(payInAmount),
                                        valueColor = Color(0xFF047857),
                                        onClick = {
                                            paymentsSubTab = "IN"
                                            selectedSection = 4
                                        }
                                    )
                                    HorizontalDivider(color = Color(0xFFE9EEF5), thickness = 1.dp)
                                    BillingLedgerRow(
                                        modifier = Modifier.weight(1f),
                                        icon = Icons.Default.Description,
                                        iconBg = Color(0xFFEDF3FF),
                                        iconTint = Color(0xFF1D4ED8),
                                        title = "Quotations / Proformas",
                                        subtitlePrimary = "${CurrencyFormatter.formatIndianCount(quoCount)} estimates",
                                        valueText = CurrencyFormatter.formatCompactINR(quoAmount),
                                        valueColor = Color(0xFF0F172A),
                                        actionPillLabel = "New",
                                        onActionPillClick = {
                                            if (activeCompany.isExpired) onOpenSubscriptionModal() else onNavigateToCreateQuotation()
                                        },
                                        onClick = { selectedSection = 1 }
                                    )
                                    HorizontalDivider(color = Color(0xFFE9EEF5), thickness = 1.dp)
                                    BillingLedgerRow(
                                        modifier = Modifier.weight(1f),
                                        icon = Icons.AutoMirrored.Filled.AssignmentReturn,
                                        iconBg = Color(0xFFFFF1EA),
                                        iconTint = Color(0xFF9F351D),
                                        title = "Sales Returns",
                                        subtitlePrimary = "${CurrencyFormatter.formatIndianCount(cnCount)} credit notes",
                                        valueText = CurrencyFormatter.formatCompactINR(cnAmount),
                                        valueColor = Color(0xFF9F351D),
                                        actionPillLabel = "New",
                                        onActionPillClick = {
                                            if (activeCompany.isExpired) onOpenSubscriptionModal() else onNavigateToCreateCreditNote()
                                        },
                                        onClick = {
                                            returnsSubTab = "CN"
                                            selectedSection = 2
                                        }
                                    )
                                    HorizontalDivider(color = Color(0xFFE9EEF5), thickness = 1.dp)
                                    BillingLedgerRow(
                                        modifier = Modifier.weight(1f),
                                        icon = Icons.Default.LocalShipping,
                                        iconBg = Color(0xFFEDF3FF),
                                        iconTint = Color(0xFF1D4ED8),
                                        title = "Delivery Challans",
                                        subtitlePrimary = "Dispatch & transit",
                                        valueText = CurrencyFormatter.formatIndianCount(dcCount),
                                        valueColor = Color(0xFF0F172A),
                                        onClick = {
                                            invoiceFilter = "CHALLANS"
                                            selectedSection = 0
                                        }
                                    )
                                    HorizontalDivider(color = Color(0xFFE9EEF5), thickness = 1.dp)
                                    BillingLedgerRow(
                                        modifier = Modifier.weight(1f),
                                        icon = Icons.Default.Storefront,
                                        iconBg = Color(0xFFEDF3FF),
                                        iconTint = Color(0xFF1D4ED8),
                                        title = "Storefront Orders",
                                        subtitlePrimary = if (sfPendingCount > 0) "${CurrencyFormatter.formatIndianCount(sfPendingCount)} pending" else "${CurrencyFormatter.formatIndianCount(sfTotalCount)} inquiries",
                                        valueText = CurrencyFormatter.formatCompactINR(sfValue),
                                        valueColor = Color(0xFF0F172A),
                                        onClick = {
                                            reloadStorefrontOrders()
                                            selectedSection = 5
                                        }
                                    )
                                }
                            }

                            // Section 2: Purchases & payables (4 categories)
                            BillingLedgerSectionHeader(
                                title = "Purchases & payables",
                                countLabel = "4 categories"
                            )
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(4f),
                                shape = RoundedCornerShape(11.dp),
                                color = Color.White,
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
                            ) {
                                Column(modifier = Modifier.fillMaxSize()) {
                                    BillingLedgerRow(
                                        modifier = Modifier.weight(1f),
                                        icon = Icons.Default.ShoppingBag,
                                        iconBg = Color(0xFFEDF3FF),
                                        iconTint = Color(0xFF1D4ED8),
                                        title = "Purchase Bills",
                                        subtitlePrimary = "${CurrencyFormatter.formatIndianCount(purCount)} supplier bills",
                                        valueText = CurrencyFormatter.formatCompactINR(purAmount),
                                        valueColor = Color(0xFF0F172A),
                                        actionPillLabel = "Add",
                                        onActionPillClick = {
                                            if (activeCompany.isExpired) onOpenSubscriptionModal() else onNavigateToRecordPurchase()
                                        },
                                        onClick = {
                                            purchasesSubTab = "BILLS"
                                            selectedSection = 3
                                        }
                                    )
                                    HorizontalDivider(color = Color(0xFFE9EEF5), thickness = 1.dp)
                                    BillingLedgerRow(
                                        modifier = Modifier.weight(1f),
                                        icon = Icons.Default.Inventory2,
                                        iconBg = Color(0xFFEDF3FF),
                                        iconTint = Color(0xFF1D4ED8),
                                        title = "Purchase Orders",
                                        subtitlePrimary = "GRN & inward POs",
                                        valueText = "${CurrencyFormatter.formatIndianCount(poCount)} orders",
                                        valueColor = Color(0xFF0F172A),
                                        onClick = {
                                            purchasesSubTab = "PO"
                                            selectedSection = 3
                                        }
                                    )
                                    HorizontalDivider(color = Color(0xFFE9EEF5), thickness = 1.dp)
                                    BillingLedgerRow(
                                        modifier = Modifier.weight(1f),
                                        icon = Icons.Default.Description,
                                        iconBg = Color(0xFFFFF1EA),
                                        iconTint = Color(0xFF9F351D),
                                        title = "Debit Notes",
                                        subtitlePrimary = "Purchase returns",
                                        valueText = "${CurrencyFormatter.formatIndianCount(dnCount)} notes",
                                        valueColor = Color(0xFF0F172A),
                                        onClick = {
                                            returnsSubTab = "DN"
                                            selectedSection = 2
                                        }
                                    )
                                    HorizontalDivider(color = Color(0xFFE9EEF5), thickness = 1.dp)
                                    BillingLedgerRow(
                                        modifier = Modifier.weight(1f),
                                        icon = Icons.Default.ArrowUpward,
                                        iconBg = Color(0xFFEDF3FF),
                                        iconTint = Color(0xFF1D4ED8),
                                        title = "Payments Out",
                                        subtitlePrimary = "${CurrencyFormatter.formatIndianCount(payOutCount)} supplier payments",
                                        valueText = CurrencyFormatter.formatCompactINR(payOutAmount),
                                        valueColor = Color(0xFF0F172A),
                                        onClick = {
                                            paymentsSubTab = "OUT"
                                            selectedSection = 4
                                        }
                                    )
                                }
                            }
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
                                val challanCountLabel = CurrencyFormatter.formatIndianCount(hubSummary?.deliveryChallans?.count ?: serverChallans.size)
                                val billChips = listOf(
                                    "ALL" to "All Bills",
                                    "PAID" to "Paid ✓",
                                    "UNPAID" to "Unpaid / Due",
                                    "CHALLANS" to "Challans ($challanCountLabel)"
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
                                    val challanListState = rememberLazyListState()
                                    val lastVisibleChallan = challanListState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                                    LaunchedEffect(lastVisibleChallan, filteredChallans.size, challansHasMore) {
                                        if (challansHasMore && !isLoadingChallansPage && filteredChallans.isNotEmpty() && lastVisibleChallan >= filteredChallans.size - 6) {
                                            loadSectionPage(reset = false)
                                        }
                                    }
                                    LazyColumn(
                                        state = challanListState,
                                        modifier = Modifier.fillMaxWidth().weight(1f),
                                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = com.digitalchopda.shared.core.designsystem.ChopdaLayoutTokens.FabListBottomPadding),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        items(filteredChallans, key = { it.id }, contentType = { "challan" }) { challan ->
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
                                                        SmartWhatsAppDispatcher.dispatch(
                                                            container = container,
                                                            docType = "delivery_challan",
                                                            localId = challan.id,
                                                            serverId = challan.id,
                                                            docNumber = challan.challanNumber,
                                                            partyName = challan.customerName ?: "Customer",
                                                            partyPhone = challan.customerPhone.orEmpty(),
                                                            amount = challan.totalAmount ?: 0.0,
                                                            firmName = activeCompany.firmName,
                                                            companyId = activeCompany.id,
                                                            pdfFilePath = filePath
                                                        )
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
                                        if (isLoadingChallansPage) {
                                            item(key = "challan_loader") { BillingLoadMoreFooter() }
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
                                    if (isLoadingInvoicesPage) {
                                        CircularProgressIndicator(color = BrandPrimaryBlue)
                                    } else {
                                        EmptyStateCard(
                                            title = if (searchQuery.isNotBlank()) "No invoices matching '$searchQuery'" else "No invoices created yet",
                                            subtitle = if (searchQuery.isNotBlank()) "Try searching by party name or invoice number" else "Generate GST-compliant tax invoices with automatic numbering and QR codes",
                                            icon = Icons.Default.Receipt,
                                            actionText = if (searchQuery.isBlank()) "+ Create First Invoice" else null,
                                            onActionClick = if (searchQuery.isBlank()) { { if (activeCompany.isExpired) onOpenSubscriptionModal() else onNavigateToCreateInvoice() } } else null
                                        )
                                    }
                                }
                            } else {
                                val lastVisibleInv = invoiceListState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                                LaunchedEffect(lastVisibleInv, filteredInvoices.size, invoicesHasMore) {
                                    if (invoicesHasMore && !isLoadingInvoicesPage && filteredInvoices.isNotEmpty() && lastVisibleInv >= filteredInvoices.size - 8) {
                                        loadSectionPage(reset = false)
                                    }
                                }
                                LazyColumn(
                                    state = invoiceListState,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = com.digitalchopda.shared.core.designsystem.ChopdaLayoutTokens.FabListBottomPadding),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(filteredInvoices, key = { inv -> inv.serverOrderId?.let { "s_$it" } ?: "l_${inv.id}" }, contentType = { "invoice" }) { inv ->
                                        InvoiceItemCard(
                                            invoice = inv,
                                            onClick = {
                                                coroutineScope.launch {
                                                    val targetId = billingRepository.ensureOrderCachedInRoom(activeCompanyId, inv)
                                                    onNavigateToDocumentDetail("invoice", targetId)
                                                }
                                            },
                                            onAdvanceFulfillment = { targetInv ->
                                                if (activeCompany.isExpired) {
                                                    onOpenSubscriptionModal()
                                                } else {
                                                    coroutineScope.launch {
                                                        val targetId = billingRepository.ensureOrderCachedInRoom(activeCompanyId, targetInv)
                                                        val nextStatus = when (targetInv.fulfillmentStatus.lowercase()) {
                                                            "not_ready" -> "ready"
                                                            "ready" -> "dispatched"
                                                            "dispatched" -> "delivered"
                                                            else -> "delivered"
                                                        }
                                                        billingRepository.updateFulfillmentStatus(targetId, targetInv.serverOrderId, nextStatus)
                                                    }
                                                }
                                            }
                                        )
                                    }
                                    if (isLoadingInvoicesPage) {
                                        item(key = "inv_loader") { BillingLoadMoreFooter() }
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

                            if (displayedQuotes.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                        .padding(horizontal = 16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isLoadingQuotationsPage) {
                                        CircularProgressIndicator(color = BrandPrimaryBlue)
                                    } else {
                                        EmptyStateCard(
                                            title = if (searchQuery.isNotBlank()) "No quotations matching '$searchQuery'" else "No matching quotations",
                                            subtitle = if (searchQuery.isNotBlank()) "Try searching by party or quotation number" else "Send Estimates or Pro-Forma Invoices & convert to GST bills with 1 tap",
                                            icon = Icons.Default.Description,
                                            actionText = if (searchQuery.isBlank()) "+ Create Quotation / PI" else null,
                                            onActionClick = if (searchQuery.isBlank()) { { if (activeCompany.isExpired) onOpenSubscriptionModal() else onNavigateToCreateQuotation() } } else null
                                        )
                                    }
                                }
                            } else {
                                val quoListState = rememberLazyListState()
                                val lastVisibleQuo = quoListState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                                LaunchedEffect(lastVisibleQuo, displayedQuotes.size, quotationsHasMore) {
                                    if (quotationsHasMore && !isLoadingQuotationsPage && displayedQuotes.isNotEmpty() && lastVisibleQuo >= displayedQuotes.size - 8) {
                                        loadSectionPage(reset = false)
                                    }
                                }
                                LazyColumn(
                                    state = quoListState,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = com.digitalchopda.shared.core.designsystem.ChopdaLayoutTokens.FabListBottomPadding),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(displayedQuotes, key = { q -> q.serverQuotationId?.let { "s_$it" } ?: "l_${q.id}" }, contentType = { "quotation" }) { quote ->
                                        QuotationItemCard(
                                            quotation = quote,
                                            onClick = {
                                                coroutineScope.launch {
                                                    val targetId = quotationRepository.ensureQuotationCachedInRoom(activeCompanyId, quote)
                                                    onNavigateToDocumentDetail("quotation", targetId)
                                                }
                                            }
                                        )
                                    }
                                    if (isLoadingQuotationsPage) {
                                        item(key = "quo_loader") { BillingLoadMoreFooter() }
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
                                    val cnLabelCount = CurrencyFormatter.formatIndianCount(hubSummary?.creditNotes?.count ?: creditNotes.size)
                                    val dnLabelCount = CurrencyFormatter.formatIndianCount(hubSummary?.debitNotes?.count ?: serverDebitNotes.size)
                                    listOf("CN" to "Sales Returns ($cnLabelCount)", "DN" to "Debit Notes ($dnLabelCount)").forEach { (key, label) ->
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
                            }
                            if (returnsSubTab == "DN") {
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
                                    val dnListState = rememberLazyListState()
                                    val lastVisibleDn = dnListState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                                    LaunchedEffect(lastVisibleDn, filteredDns.size, dnHasMore) {
                                        if (dnHasMore && !isLoadingDnPage && filteredDns.isNotEmpty() && lastVisibleDn >= filteredDns.size - 8) {
                                            loadSectionPage(reset = false)
                                        }
                                    }
                                    LazyColumn(
                                        state = dnListState,
                                        modifier = Modifier.fillMaxWidth().weight(1f),
                                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = com.digitalchopda.shared.core.designsystem.ChopdaLayoutTokens.FabListBottomPadding),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        items(filteredDns, key = { it.id }, contentType = { "debit_note" }) { dn ->
                                            DebitNoteCard(
                                                dn = dn,
                                                onClick = {
                                                    selectedDebitNoteForDetail = dn
                                                    if (dn.items.isNullOrEmpty()) {
                                                        coroutineScope.launch {
                                                            purchaseRepository?.apiService?.getDebitNoteById(dn.id)?.body()?.let { fullDn ->
                                                                selectedDebitNoteForDetail = fullDn
                                                            }
                                                        }
                                                    }
                                                },
                                                onViewPdfClick = if (purchaseRepository != null) {
                                                    {
                                                        coroutineScope.launch {
                                                            val cleanNum = com.digitalchopda.shared.core.document.PdfCacheUtils.sanitizeFilename(dn.debitNoteNumber)
                                                            val pdfPath = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                                                                purchaseRepository.downloadDebitNotePdf(dn.id, "DebitNote_${cleanNum}.pdf")
                                                            }
                                                            if (!pdfPath.isNullOrBlank()) {
                                                                val dnSupPhone = customerNameLookup[dn.supplierId]?.phone.orEmpty()
                                                                onNavigateToPdfViewer(
                                                                    pdfPath,
                                                                    dn.id,
                                                                    dn.supplierName ?: "Supplier",
                                                                    dnSupPhone,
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
                                        if (isLoadingDnPage) {
                                            item(key = "dn_loader") { BillingLoadMoreFooter() }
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
                                    if (isLoadingCreditNotesPage) {
                                        CircularProgressIndicator(color = BrandPrimaryBlue)
                                    } else {
                                        EmptyStateCard(
                                            title = if (searchQuery.isNotBlank()) "No sales returns matching '$searchQuery'" else "No sales returns recorded yet",
                                            subtitle = if (searchQuery.isNotBlank()) "Try checking the party name or reason" else "Record returned goods and issue GST credit notes with automatic ledger adjustments",
                                            icon = Icons.AutoMirrored.Filled.AssignmentReturn,
                                            actionText = if (searchQuery.isBlank()) "+ New Sales Return" else null,
                                            onActionClick = if (searchQuery.isBlank()) { { if (activeCompany.isExpired) onOpenSubscriptionModal() else onNavigateToCreateCreditNote() } } else null
                                        )
                                    }
                                }
                            } else {
                                val cnListState = rememberLazyListState()
                                val lastVisibleCn = cnListState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                                LaunchedEffect(lastVisibleCn, filteredCreditNotes.size, creditNotesHasMore) {
                                    if (creditNotesHasMore && !isLoadingCreditNotesPage && filteredCreditNotes.isNotEmpty() && lastVisibleCn >= filteredCreditNotes.size - 8) {
                                        loadSectionPage(reset = false)
                                    }
                                }
                                LazyColumn(
                                    state = cnListState,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = com.digitalchopda.shared.core.designsystem.ChopdaLayoutTokens.FabListBottomPadding),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(filteredCreditNotes, key = { cn -> cn.serverCreditNoteId?.let { "s_$it" } ?: "l_${cn.id}" }, contentType = { "credit_note" }) { cn ->
                                        CreditNoteItemCard(
                                            creditNote = cn,
                                            onClick = {
                                                coroutineScope.launch {
                                                    val targetId = creditNoteRepository.ensureCreditNoteCachedInRoom(activeCompanyId, cn)
                                                    onNavigateToDocumentDetail("credit_note", targetId)
                                                }
                                            }
                                        )
                                    }
                                    if (isLoadingCreditNotesPage) {
                                        item(key = "cn_loader") { BillingLoadMoreFooter() }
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
                                    val purLabelCount = CurrencyFormatter.formatIndianCount(hubSummary?.purchases?.count ?: purchases.size)
                                    val poLabelCount = CurrencyFormatter.formatIndianCount(hubSummary?.purchaseOrders?.count ?: serverPurchaseOrders.size)
                                    listOf("BILLS" to "Purchase Bills ($purLabelCount)", "PO" to "Orders ($poLabelCount)").forEach { (key, label) ->
                                        val isSel = purchasesSubTab == key
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(if (isSel) BrandAccentSoft else ElevatedSlate)
                                                .border(1.dp, if (isSel) BrandPrimaryBlue else BorderStrokeDark, RoundedCornerShape(16.dp))
                                                .clickable {
                                                    purchasesSubTab = key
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
                            }
                            if (purchasesSubTab == "PO") {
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
                                        items(filteredPos, key = { it.id }, contentType = { "purchase_order" }) { po ->
                                            PurchaseOrderCard(
                                                po = po,
                                                onReceiveGrnClick = { poToReceiveGrn = po },
                                                onUpdateStatusClick = { nextStatus ->
                                                    coroutineScope.launch {
                                                        val res = purchaseRepository?.updatePurchaseOrderStatus(po.id, nextStatus)
                                                        if (res?.isSuccess == true) {
                                                            reloadCloudLogistics()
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
                                                                val poSupPhone = customerNameLookup[po.supplierId]?.phone.orEmpty()
                                                                onNavigateToPdfViewer(
                                                                    pdfPath,
                                                                    po.id,
                                                                    po.supplierName ?: "Supplier",
                                                                    poSupPhone,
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
                                val purListState = rememberLazyListState()
                                val lastVisiblePur = purListState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                                LaunchedEffect(lastVisiblePur, filteredPurchases.size, purchasesHasMore) {
                                    if (purchasesHasMore && !isLoadingPurchasesPage && filteredPurchases.isNotEmpty() && lastVisiblePur >= filteredPurchases.size - 8) {
                                        loadSectionPage(reset = false)
                                    }
                                }
                                LazyColumn(
                                    state = purListState,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = com.digitalchopda.shared.core.designsystem.ChopdaLayoutTokens.FabListBottomPadding),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(filteredPurchases, key = { p -> p.serverPurchaseId?.let { "s_$it" } ?: "l_${p.id}" }, contentType = { "purchase" }) { purchase ->
                                        val supplier = customerMap[purchase.supplierId]
                                        val supplierDisplayName = supplier?.name ?: if (purchase.supplierId > 0) "Supplier #${purchase.supplierId}" else "Cash / Direct Supplier"
                                        PurchaseItemCard(
                                            purchase = purchase,
                                            supplierName = supplierDisplayName,
                                            onClick = {
                                                coroutineScope.launch {
                                                    val targetId = purchaseRepository?.ensurePurchaseCachedInRoom(activeCompanyId, purchase) ?: purchase.id
                                                    onNavigateToDocumentDetail("purchase", targetId)
                                                }
                                            },
                                            onPayClick = if (!purchase.paymentStatus.equals("paid", ignoreCase = true) && purchaseRepository != null) {
                                                {
                                                    coroutineScope.launch {
                                                        val targetId = purchaseRepository.ensurePurchaseCachedInRoom(activeCompanyId, purchase)
                                                        purchaseToPay = purchase.copy(id = targetId)
                                                    }
                                                }
                                            } else null,
                                            onEditClick = if (purchaseRepository != null) {
                                                {
                                                    if (activeCompany.isExpired) onOpenSubscriptionModal()
                                                    else coroutineScope.launch {
                                                        val targetId = purchaseRepository.ensurePurchaseCachedInRoom(activeCompanyId, purchase)
                                                        onNavigateToEditPurchase(targetId)
                                                    }
                                                }
                                            } else null,
                                            onDeleteClick = if (purchaseRepository != null) {
                                                {
                                                    if (activeCompany.isExpired) {
                                                        onOpenSubscriptionModal()
                                                    } else {
                                                        coroutineScope.launch {
                                                            val targetLocalId = purchaseRepository.ensurePurchaseCachedInRoom(activeCompanyId, purchase)
                                                            val localPur = purchase.copy(id = targetLocalId)
                                                            purchaseToDelete = localPur
                                                            val targetId = purchase.serverPurchaseId?.takeIf { it > 0L } ?: purchaseRepository.getServerPurchaseId(targetLocalId)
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
                                    if (isLoadingPurchasesPage) {
                                        item(key = "pur_loader") { BillingLoadMoreFooter() }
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
                                val payInTabCount = CurrencyFormatter.formatIndianCount(hubSummary?.paymentsIn?.count ?: receivedPayments.size)
                                val payOutTabCount = CurrencyFormatter.formatIndianCount(hubSummary?.paymentsOut?.count ?: paymentsOut.size)
                                listOf(
                                    "IN" to "Payments In ($payInTabCount)",
                                    "OUT" to "Payments Out ($payOutTabCount)"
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

                            val summaryMetric = if (isOutTab) hubSummary?.paymentsOut else hubSummary?.paymentsIn
                            val totalCollected = summaryMetric?.totalAmount ?: remember(activePaymentsSource) { activePaymentsSource.sumOf { it.amount } }
                            val totalPayCount = summaryMetric?.count ?: activePaymentsSource.size
                            val cashCount = summaryMetric?.cashCount ?: remember(activePaymentsSource) { activePaymentsSource.count { it.paymentMode.equals("cash", ignoreCase = true) } }
                            val upiCount = summaryMetric?.upiCount ?: remember(activePaymentsSource) { activePaymentsSource.count { it.paymentMode.equals("upi", ignoreCase = true) } }
                            val bankCount = summaryMetric?.bankCount ?: remember(activePaymentsSource) { activePaymentsSource.count { it.paymentMode.lowercase() in listOf("bank", "bank_transfer", "cheque") } }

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
                                        Text(CurrencyFormatter.formatCompactINR(totalCollected), style = MaterialTheme.typography.titleMedium.copy(color = if (isOutTab) RubyUdhar else EmeraldJama, fontWeight = FontWeight.Black))
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Text("Cash ${CurrencyFormatter.formatIndianCount(cashCount)}", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                        Text("UPI ${CurrencyFormatter.formatIndianCount(upiCount)}", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                        Text("Bank ${CurrencyFormatter.formatIndianCount(bankCount)}", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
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
                                    "ALL" to "All (${CurrencyFormatter.formatIndianCount(totalPayCount)})",
                                    "CASH" to "Cash (${CurrencyFormatter.formatIndianCount(cashCount)})",
                                    "UPI" to "UPI (${CurrencyFormatter.formatIndianCount(upiCount)})",
                                    "BANK" to "Bank (${CurrencyFormatter.formatIndianCount(bankCount)})"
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
                                    if (isLoadingPaymentsPage) {
                                        CircularProgressIndicator(color = BrandPrimaryBlue)
                                    } else {
                                        Text(
                                            text = if (searchQuery.isBlank()) {
                                                if (isOutTab) "No Payments Out recorded yet." else "No Payments Received yet."
                                            } else "No matching receipts found.",
                                            style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted)
                                        )
                                    }
                                }
                            } else {
                                val payListState = rememberLazyListState()
                                val lastVisiblePay = payListState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                                LaunchedEffect(lastVisiblePay, filteredPayments.size, paymentsHasMore) {
                                    if (paymentsHasMore && !isLoadingPaymentsPage && filteredPayments.isNotEmpty() && lastVisiblePay >= filteredPayments.size - 8) {
                                        loadSectionPage(reset = false)
                                    }
                                }
                                LazyColumn(
                                    state = payListState,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = com.digitalchopda.shared.core.designsystem.ChopdaLayoutTokens.FabListBottomPadding),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(filteredPayments, key = { p -> p.serverPaymentId?.let { "s_$it" } ?: "l_${p.id}" }, contentType = { "payment" }) { pmt ->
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
                                    if (isLoadingPaymentsPage) {
                                        item(key = "pay_loader") { BillingLoadMoreFooter() }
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
                                    items(filteredSfOrders, key = { it.id }, contentType = { "storefront_order" }) { sf ->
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
                                val dnSupPhone = customerNameLookup[dn.supplierId]?.phone.orEmpty()
                                if (!pdfPath.isNullOrBlank()) {
                                    onNavigateToPdfViewer(pdfPath, dn.id, dn.supplierName ?: "Supplier", dnSupPhone, dn.debitNoteNumber)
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
        var supplierSearch by remember { mutableStateOf("") }
        var remoteSuppliers by remember { mutableStateOf<List<com.digitalchopda.shared.data.local.entity.CustomerEntity>>(emptyList()) }
        LaunchedEffect(supplierSearch, activeCompanyId) {
            val q = supplierSearch.trim()
            if (q.length < 2) {
                remoteSuppliers = emptyList()
            } else {
                kotlinx.coroutines.delay(250L)
                remoteSuppliers = customerRepository.searchContactsRemote(activeCompanyId, q)
                    .filter { it.partyType.equals("supplier", ignoreCase = true) || it.partyType.equals("both", ignoreCase = true) }
            }
        }
        val supplierChoices = remember(customers, remoteSuppliers, supplierSearch) {
            val local = customers.filter {
                it.partyType.equals("supplier", ignoreCase = true) ||
                    it.partyType.equals("both", ignoreCase = true) ||
                    it.balance < 0.0
            }.ifEmpty { customers }
            val q = supplierSearch.trim()
            if (q.isBlank()) local.take(30)
            else (local.filter { it.name.contains(q, ignoreCase = true) || it.phone.contains(q) } + remoteSuppliers)
                .distinctBy { it.serverContactId ?: "${it.name.lowercase()}|${it.phone}" }
                .take(30)
        }
        com.digitalchopda.shared.core.designsystem.ChopdaModalDialog(
            onDismissRequest = { showPickSupplierForPayoutDialog = false },
            title = "Select Supplier for Payment Out",
            subtitle = "Choose party to record payout"
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = supplierSearch,
                    onValueChange = { supplierSearch = it },
                    placeholder = { Text("Search supplier name or phone...", fontSize = 12.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextSubtle, modifier = Modifier.size(18.dp)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )
                if (supplierChoices.isEmpty()) {
                    Text("No suppliers matching '$supplierSearch'.", color = TextMuted, fontSize = 12.5.sp)
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth().height(260.dp).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        supplierChoices.forEach { supp ->
                            Surface(
                                modifier = Modifier.fillMaxWidth().clickable {
                                    showPickSupplierForPayoutDialog = false
                                    if (supp.id > 0L) {
                                        supplierForQuickPaymentOut = supp
                                    } else {
                                        coroutineScope.launch {
                                            supplierForQuickPaymentOut = customerRepository.ensureCustomerCachedInRoom(activeCompanyId, supp)
                                        }
                                    }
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
                        overflow = TextOverflow.Ellipsis
                    )
                    if (invoice.itemsSummary.isNotBlank()) {
                        Text(
                            text = invoice.itemsSummary,
                            style = MaterialTheme.typography.bodySmall.copy(color = TextMuted),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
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
                                color = BrandPrimaryBlue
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
private fun BillingQuickActionButton(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    isPrimary: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(56.dp)
            .bouncyClick(onClick = onClick),
        shape = RoundedCornerShape(11.dp),
        color = if (isPrimary) Color(0xFF1D4ED8) else Color.White,
        border = if (isPrimary) null else androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC9D8FB))
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(if (isPrimary) Color(0xFF3663E3) else Color(0xFFEAF1FF)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = title,
                    tint = if (isPrimary) Color.White else Color(0xFF1D4ED8),
                    modifier = Modifier.size(15.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp,
                        lineHeight = 16.sp,
                        color = if (isPrimary) Color.White else Color(0xFF1D4ED8)
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 9.5.sp,
                        lineHeight = 12.sp,
                        color = if (isPrimary) Color(0xFFF0F5FF) else Color(0xFF475569)
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun BillingLedgerSectionHeader(
    title: String,
    countLabel: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 14.5.sp,
                letterSpacing = (-0.2).sp,
                color = Color(0xFF0F172A)
            )
        )
        Text(
            text = countLabel,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                color = Color(0xFF475569)
            )
        )
    }
}

@Composable
private fun BillingLedgerRow(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    subtitlePrimary: String,
    subtitleAccent: String? = null,
    subtitleAccentColor: Color = Color(0xFF92400E),
    valueText: String,
    valueColor: Color = Color(0xFF0F172A),
    actionPillLabel: String? = null,
    onActionPillClick: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(15.dp)
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.5.sp,
                    lineHeight = 15.sp,
                    color = Color(0xFF0F172A)
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = subtitlePrimary,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 10.5.sp,
                        lineHeight = 13.sp,
                        color = Color(0xFF475569)
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitleAccent.isNullOrBlank()) {
                    Text(
                        text = "·",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = Color(0xFF64748B)
                        )
                    )
                    Text(
                        text = subtitleAccent,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.5.sp,
                            lineHeight = 13.sp,
                            color = subtitleAccentColor
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        Text(
            text = valueText,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                letterSpacing = (-0.3).sp,
                color = valueColor,
                fontFeatureSettings = "tnum"
            ),
            textAlign = TextAlign.End,
            maxLines = 1
        )
        Box(
            modifier = Modifier.width(50.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            if (!actionPillLabel.isNullOrBlank() && onActionPillClick != null) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFFEEF4FF))
                        .clickable(onClick = onActionPillClick)
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = actionPillLabel,
                        tint = Color(0xFF1D4ED8),
                        modifier = Modifier.size(11.dp)
                    )
                    Text(
                        text = actionPillLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.5.sp,
                            color = Color(0xFF1D4ED8)
                        ),
                        maxLines = 1
                    )
                }
            } else {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Open",
                    tint = Color(0xFF64748B),
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

@Composable
private fun BillingLoadMoreFooter() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            color = BrandPrimaryBlue,
            modifier = Modifier.size(22.dp),
            strokeWidth = 2.dp
        )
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
