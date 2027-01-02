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
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import com.digitalchopda.shared.resources.Res
import com.digitalchopda.shared.resources.illus_empty_invoices
import com.digitalchopda.shared.resources.illus_empty_search
import com.digitalchopda.shared.resources.illus_billing_invoices
import com.digitalchopda.shared.resources.illus_kpi_collected
import com.digitalchopda.shared.resources.illus_kpi_payables
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import com.digitalchopda.shared.presentation.gst.computeAvailableFinancialYears
import com.digitalchopda.shared.network.ApiBillingHubSummaryResponse
import com.digitalchopda.shared.network.InstantNetworkSyncMonitor
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.AssignmentReturn
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RequestQuote
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import com.digitalchopda.shared.core.designsystem.ChopdaConfirmDialog
import com.digitalchopda.shared.core.designsystem.ChopdaFilterOption
import com.digitalchopda.shared.core.designsystem.ChopdaFilterSection
import com.digitalchopda.shared.core.designsystem.ChopdaFilterSheet
import com.digitalchopda.shared.core.designsystem.ChopdaFilterTriggerButton
import com.digitalchopda.shared.core.designsystem.ChopdaModalDialog
import com.digitalchopda.shared.core.designsystem.EmptyStateCard
import com.digitalchopda.shared.currentEpochMillis
import com.digitalchopda.shared.network.ApiOrdersStatsResponse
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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalchopda.shared.core.designsystem.AccentPurpleInk
import com.digitalchopda.shared.core.designsystem.BorderStrokeDark
import com.digitalchopda.shared.core.designsystem.BrandAccentSoft
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueBorder
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk
import com.digitalchopda.shared.core.designsystem.ChopdaActionHubCard
import com.digitalchopda.shared.core.designsystem.ChopdaBorder
import com.digitalchopda.shared.core.designsystem.ChopdaBorderSubtle
import com.digitalchopda.shared.core.designsystem.ChopdaCanvas
import com.digitalchopda.shared.core.designsystem.ChopdaHubActionItem
import com.digitalchopda.shared.core.designsystem.ChopdaIconAccent
import com.digitalchopda.shared.core.designsystem.ChopdaLayoutTokens
import com.digitalchopda.shared.core.designsystem.ChopdaOfflineBanner
import com.digitalchopda.shared.core.designsystem.ChopdaPillBadge
import com.digitalchopda.shared.core.designsystem.FONT_FEATURE_TABULAR_NUMBERS
import com.digitalchopda.shared.core.designsystem.IconAmberBg
import com.digitalchopda.shared.core.designsystem.IconAmberInk
import com.digitalchopda.shared.core.designsystem.IconBlueBg
import com.digitalchopda.shared.core.designsystem.IconEmeraldBg
import com.digitalchopda.shared.core.designsystem.IconEmeraldInk
import com.digitalchopda.shared.core.designsystem.IconRoseBg
import com.digitalchopda.shared.core.designsystem.IconRoseInk
import com.digitalchopda.shared.core.designsystem.IconVioletBg
import com.digitalchopda.shared.core.designsystem.IconVioletInk
import com.digitalchopda.shared.core.designsystem.resolveChopdaIconTone
import com.digitalchopda.shared.core.designsystem.ChopdaCircleBackButton
import com.digitalchopda.shared.core.designsystem.ChopdaUnifiedSearchFilterBar
import com.digitalchopda.shared.core.designsystem.BentoBlueTint
import com.digitalchopda.shared.core.designsystem.BentoEmeraldCircle
import com.digitalchopda.shared.core.designsystem.BentoEmeraldTint
import com.digitalchopda.shared.core.designsystem.BentoRoseCircle
import com.digitalchopda.shared.core.designsystem.BentoRoseTint
import com.digitalchopda.shared.core.designsystem.ChopdaSurfaceVariant
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Mic
import com.digitalchopda.shared.core.designsystem.ChopdaStatusChip
import com.digitalchopda.shared.core.designsystem.ChopdaSurface
import com.digitalchopda.shared.core.designsystem.ChopdaTone
import com.digitalchopda.shared.core.designsystem.DeepObsidianCanvas
import com.digitalchopda.shared.core.designsystem.ElevatedSlate
import com.digitalchopda.shared.core.designsystem.EmeraldJama
import com.digitalchopda.shared.core.designsystem.EmeraldJamaBg
import com.digitalchopda.shared.core.designsystem.EmeraldJamaInk
import com.digitalchopda.shared.core.designsystem.MidnightCardSurface
import com.digitalchopda.shared.core.designsystem.RubyUdhar
import com.digitalchopda.shared.core.designsystem.RubyUdharBg
import com.digitalchopda.shared.core.designsystem.RubyUdharInk
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextPrimary
import com.digitalchopda.shared.core.designsystem.TextSubtle
import com.digitalchopda.shared.core.designsystem.TextWhite
import com.digitalchopda.shared.core.designsystem.ThemeManager
import com.digitalchopda.shared.core.localization.LocalAppStrings
import com.digitalchopda.shared.core.designsystem.WarningAmber
import com.digitalchopda.shared.core.designsystem.WarningAmberInk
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
    onNavigateToPdfViewer: (filePath: String, invoiceId: Long, customerName: String, customerPhone: String, invoiceNumber: String, docType: String, serverOrderId: Long) -> Unit,
    onNavigateToPaymentDetail: (paymentId: Long) -> Unit = {},
    onNavigateToVoiceBilling: () -> Unit = {},
    onNavigateToScanSlip: (mode: String) -> Unit = {},
    onNavigateToCashAndBank: () -> Unit = {},
    onNavigateToGstHub: () -> Unit = {},
    onNavigateToReports: () -> Unit = {},
    onNavigateToProducts: (filter: String?, openAdd: Boolean) -> Unit = { _, _ -> },
    onNavigateToExpenses: () -> Unit = {},
    onNavigateToParties: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {}
) {
    val container = LocalChopdaContainer.current
    val strings = LocalAppStrings.current
    val resolvedPdfStorage = pdfStorage ?: container.pdfStorage
    val activeCompanyFlowVal by remember { companyRepository.getActiveCompanyFlow() }.collectAsStateWithLifecycle(initialValue = companyRepository.cachedActiveCompany)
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

    val availableFys = remember { computeAvailableFinancialYears() }
    val defaultFy = availableFys.first()
    val fyFilterOptions = remember(availableFys) {
        availableFys.map { fy -> ChopdaFilterOption(fy, "FY $fy") }
    }

    var selectedSection by rememberSaveable { mutableIntStateOf(-1) } // -1: Hub Menu, 0: Invoices, 1: Quotations, 2: Sales Returns, 3: Purchases, 4: Payments In
    var lastFilterSection by rememberSaveable { mutableIntStateOf(selectedSection) }
    var comingSoonFeature by remember { mutableStateOf<Pair<String, String>?>(null) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var invoiceFilter by rememberSaveable { mutableStateOf("ALL") } // ALL, PENDING, PARTIAL, UNPAID, PAID, CHALLANS
    var invoiceFy by rememberSaveable { mutableStateOf(defaultFy) }
    var invoicePeriodPreset by rememberSaveable { mutableStateOf("ALL") } // ALL, THIS_MONTH, LAST_MONTH, Q1, Q2, Q3, Q4, FULL_FY
    var invoiceFulfillmentFilter by rememberSaveable { mutableStateOf("") } // "", not_ready, ready, dispatched, delivered
    var invoiceChannelFilter by rememberSaveable { mutableStateOf("") } // "", manual, pos, storefront
    var invoicePartyFilterId by rememberSaveable { mutableStateOf<Long?>(null) }
    var showInvoiceFilterSheet by remember { mutableStateOf(false) }
    var showQuotationFilterSheet by remember { mutableStateOf(false) }
    var showPurchaseFilterSheet by remember { mutableStateOf(false) }
    var showPaymentFilterSheet by remember { mutableStateOf(false) }
    var quotationStatusFilter by rememberSaveable { mutableStateOf("") } // "", open, draft, sent, accepted, expired, converted
    var purchasePaymentFilter by rememberSaveable { mutableStateOf("") } // "", unpaid, partially_paid, paid
    var draftQuotationFilter by remember { mutableStateOf("ALL") }
    var draftQuotationStatusFilter by remember { mutableStateOf("") }
    var draftPurchaseSubTab by remember { mutableStateOf("BILLS") }
    var draftPurchasePaymentFilter by remember { mutableStateOf("") }
    var draftPaymentSubTab by remember { mutableStateOf("IN") }
    var draftPaymentModeFilter by remember { mutableStateOf("ALL") }
    var draftInvoiceFy by remember { mutableStateOf(defaultFy) }
    var draftInvoicePeriodPreset by remember { mutableStateOf("ALL") }
    var draftInvoicePaymentFilter by remember { mutableStateOf("ALL") }
    var draftInvoiceFulfillmentFilter by remember { mutableStateOf("") }
    var draftInvoiceChannelFilter by remember { mutableStateOf("") }
    var draftInvoicePartyFilterId by remember { mutableStateOf<Long?>(null) }
    var draftPartySearchQuery by remember { mutableStateOf("") }
    var ordersStats by remember(activeCompanyId) { mutableStateOf<ApiOrdersStatsResponse?>(null) }
    var ordersStatsJob by remember { mutableStateOf<Job?>(null) }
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
    var paginationResetToken by remember { mutableIntStateOf(0) }

    var showCreateCreditNoteDialog by remember { mutableStateOf(false) }
    var showRecordPurchaseDialog by remember { mutableStateOf(false) }
    var selectedPurchaseForDetail by remember { mutableStateOf<Purchase?>(null) }
    var supplierForQuickPaymentOut by remember { mutableStateOf<com.digitalchopda.shared.data.local.entity.CustomerEntity?>(null) }
    var showPickSupplierForPayoutDialog by remember { mutableStateOf(false) }
    var customerForQuickPaymentIn by remember { mutableStateOf<com.digitalchopda.shared.data.local.entity.CustomerEntity?>(null) }
    var showPickCustomerForPaymentInDialog by remember { mutableStateOf(false) }
    var serverChallans by remember(activeCompanyId) { mutableStateOf<List<com.digitalchopda.shared.network.ApiDeliveryChallanDto>>(emptyList()) }
    var serverPurchaseOrders by remember(activeCompanyId) { mutableStateOf<List<com.digitalchopda.shared.network.ApiPurchaseOrderDto>>(emptyList()) }
    var serverDebitNotes by remember(activeCompanyId) { mutableStateOf<List<com.digitalchopda.shared.network.ApiDebitNoteDto>>(emptyList()) }
    var challanToConvert by remember { mutableStateOf<com.digitalchopda.shared.network.ApiDeliveryChallanDto?>(null) }
    var poToReceiveGrn by remember { mutableStateOf<com.digitalchopda.shared.network.ApiPurchaseOrderDto?>(null) }
    var poToDelete by remember { mutableStateOf<com.digitalchopda.shared.network.ApiPurchaseOrderDto?>(null) }
    var showCreatePoDialog by remember { mutableStateOf(false) }
    var showCreateDebitNoteDialog by remember { mutableStateOf(false) }
    var selectedDebitNoteForDetail by remember { mutableStateOf<com.digitalchopda.shared.network.ApiDebitNoteDto?>(null) }
    var debitNoteToDelete by remember { mutableStateOf<com.digitalchopda.shared.network.ApiDebitNoteDto?>(null) }
    var purchaseToPay by remember { mutableStateOf<Purchase?>(null) }
    var showCreateChallanDialog by remember { mutableStateOf(false) }
    var challanToEdit by remember { mutableStateOf<com.digitalchopda.shared.network.ApiDeliveryChallanDto?>(null) }
    var purchaseToDelete by remember { mutableStateOf<Purchase?>(null) }
    var challanToDelete by remember { mutableStateOf<com.digitalchopda.shared.network.ApiDeliveryChallanDto?>(null) }
    var portalSubmissions by remember(activeCompanyId) { mutableStateOf<List<com.digitalchopda.shared.network.ApiPortalPaymentSubmissionDto>>(emptyList()) }
    var lockedFeatureTitle by remember { mutableStateOf<String?>(null) }
    var lockedFeatureDesc by remember { mutableStateOf("") }
    var purchaseDeleteImpact by remember { mutableStateOf<com.digitalchopda.shared.network.ApiPurchaseImpactResponse?>(null) }
    var showPurchaseDeleteBlockedDialog by remember { mutableStateOf(false) }
    var showPurchaseDeleteSettlementDialog by remember { mutableStateOf(false) }
    var showPurchaseDeleteConfirmDialog by remember { mutableStateOf(false) }

    var storefrontOrders by remember(activeCompanyId) { mutableStateOf<List<com.digitalchopda.shared.network.ApiStorefrontOrderDto>>(emptyList()) }
    var storefrontSummary by remember(activeCompanyId) { mutableStateOf(com.digitalchopda.shared.network.ApiStorefrontOrdersSummaryDto()) }
    var storefrontFilter by rememberSaveable { mutableStateOf("ALL") }
    var storefrontHasMore by remember { mutableStateOf(false) }
    var storefrontFilteredCount by remember { mutableStateOf<Int?>(null) }
    var selectedStorefrontOrder by remember { mutableStateOf<com.digitalchopda.shared.network.ApiStorefrontOrderDto?>(null) }
    var storefrontOrderForPartyAssign by remember { mutableStateOf<com.digitalchopda.shared.network.ApiStorefrontOrderDto?>(null) }
    var isLoadingStorefront by remember { mutableStateOf(false) }
    var isStorefrontActionBusy by remember { mutableStateOf(false) }

    val invoiceListState = rememberLazyListState()
    val challanListState = rememberLazyListState()
    val quoListState = rememberLazyListState()
    val cnListState = rememberLazyListState()
    val dnListState = rememberLazyListState()
    val purListState = rememberLazyListState()
    val poListState = rememberLazyListState()
    val payListState = rememberLazyListState()
    val sfListState = rememberLazyListState()

    var hasSettledSectionLoad by remember { mutableStateOf(false) }
    var isSearchDebouncing by remember { mutableStateOf(false) }
    var sectionResetJob by remember { mutableStateOf<Job?>(null) }
    var sectionLoadMoreJob by remember { mutableStateOf<Job?>(null) }
    var storefrontLoadJob by remember { mutableStateOf<Job?>(null) }
    val sectionFetchMutex = remember { Mutex() }

    fun activeSectionListState(): LazyListState? = when (selectedSection) {
        0 -> if (invoiceFilter == "CHALLANS") challanListState else invoiceListState
        1 -> quoListState
        2 -> if (returnsSubTab == "DN") dnListState else cnListState
        3 -> if (purchasesSubTab == "PO") poListState else purListState
        4 -> payListState
        5 -> sfListState
        else -> null
    }

    fun isActiveSectionLoading(): Boolean = when (selectedSection) {
        0 -> if (invoiceFilter == "CHALLANS") isLoadingChallansPage else isLoadingInvoicesPage
        1 -> isLoadingQuotationsPage
        2 -> if (returnsSubTab == "DN") isLoadingDnPage else isLoadingCreditNotesPage
        3 -> if (purchasesSubTab == "PO") isLoadingPoPage else isLoadingPurchasesPage
        4 -> isLoadingPaymentsPage
        5 -> isLoadingStorefront
        else -> false
    }

    fun setActiveSectionLoading(loading: Boolean) {
        when (selectedSection) {
            0 -> if (invoiceFilter == "CHALLANS") isLoadingChallansPage = loading else isLoadingInvoicesPage = loading
            1 -> isLoadingQuotationsPage = loading
            2 -> if (returnsSubTab == "DN") isLoadingDnPage = loading else isLoadingCreditNotesPage = loading
            3 -> if (purchasesSubTab == "PO") isLoadingPoPage = loading else isLoadingPurchasesPage = loading
            4 -> isLoadingPaymentsPage = loading
            5 -> isLoadingStorefront = loading
        }
    }

    fun isAnySectionLoading(): Boolean =
        isLoadingInvoicesPage || isLoadingPaymentsPage || isLoadingQuotationsPage ||
            isLoadingCreditNotesPage || isLoadingPurchasesPage || isLoadingChallansPage ||
            isLoadingPoPage || isLoadingDnPage || isLoadingStorefront

    suspend fun refreshHubSummaryOnly() {
        if (activeCompanyId <= 0L) return
        billingRepository.fetchBillingHubSummary().getOrNull()?.let { fresh ->
            hubSummary = fresh
            runCatching {
                container.tokenStorage.putPref("billing_hub_summary_$activeCompanyId", summaryJson.encodeToString(fresh))
            }
        }
    }

    fun resolveInvoicePaymentStatusParam(filterKey: String): String? = when (filterKey) {
        "PAID" -> "paid"
        "UNPAID" -> "unpaid"
        "PENDING" -> "pending"
        "PARTIAL" -> "partially_paid"
        else -> null
    }

    fun refreshInvoiceStats() {
        if (activeCompanyId <= 0L || selectedSection != 0 || invoiceFilter == "CHALLANS") return
        ordersStatsJob?.cancel()
        val q = searchQuery.trim().ifBlank { null }
        val (dateFrom, dateTo) = resolveInvoiceDateRange(invoiceFy, invoicePeriodPreset)
        val fulfillmentParam = invoiceFulfillmentFilter.ifBlank { null }
        val channelParam = invoiceChannelFilter.ifBlank { null }
        val partyId = invoicePartyFilterId
        ordersStatsJob = coroutineScope.launch(kotlinx.coroutines.Dispatchers.Default) {
            // Parity with Web Dashboard (InvoicesPage.jsx): do NOT pass payment_status to /orders/stats
            // so all 5 KPI cards retain the full breakdown when filtering by payment status.
            billingRepository.fetchOrdersStats(
                paymentStatus = null,
                fulfillmentStatus = fulfillmentParam,
                source = channelParam,
                dateFrom = dateFrom,
                dateTo = dateTo,
                contactId = partyId,
                isInvoice = true,
                query = q
            ).getOrNull()?.let { stats ->
                ordersStats = stats
            }
        }
    }

    fun mapStorefrontStatusParam(filter: String): String? = when (filter) {
        "ALL" -> null
        "confirmed" -> "processing"
        else -> filter.lowercase()
    }

    fun reloadStorefrontOrders(query: String? = searchQuery) {
        if (activeCompanyId <= 0L) return
        storefrontLoadJob?.cancel()
        isLoadingStorefront = true
        storefrontLoadJob = coroutineScope.launch(kotlinx.coroutines.Dispatchers.Default) {
            try {
                val q = query?.trim()?.ifBlank { null }
                val st = mapStorefrontStatusParam(storefrontFilter)
                billingRepository.fetchStorefrontOrders(status = st, q = q, limit = 50, offset = 0).getOrNull()?.let { resp ->
                    storefrontOrders = resp.orders
                    storefrontSummary = resp.summary
                    storefrontHasMore = resp.hasMore
                    storefrontFilteredCount = resp.filteredCount
                }
            } finally {
                isLoadingStorefront = false
            }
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

    val invoices by remember(activeCompanyId) { billingRepository.getRecentInvoicesFlow(activeCompanyId) }.collectAsStateWithLifecycle(initialValue = emptyList())
    val quotations by remember(activeCompanyId) { quotationRepository.getRecentQuotationsForCompany(activeCompanyId) }.collectAsStateWithLifecycle(initialValue = emptyList())
    val creditNotes by remember(activeCompanyId) { creditNoteRepository.getRecentCreditNotesForCompany(activeCompanyId) }.collectAsStateWithLifecycle(initialValue = emptyList())
    val purchases by remember(activeCompanyId) { purchaseRepository?.getRecentPurchasesForCompany(activeCompanyId) ?: kotlinx.coroutines.flow.flowOf(emptyList()) }.collectAsStateWithLifecycle(initialValue = emptyList())
    val customers by remember(activeCompanyId) { customerRepository.getCustomersForCompany(activeCompanyId) }.collectAsStateWithLifecycle(initialValue = emptyList())
    val pendingSyncCount by remember(activeCompanyId) { billingRepository.observePendingSyncCount(activeCompanyId) }.collectAsStateWithLifecycle(initialValue = 0)
    val isOnline by InstantNetworkSyncMonitor.isOnline.collectAsStateWithLifecycle()
    val isSyncingOutbox by InstantNetworkSyncMonitor.isSyncing.collectAsStateWithLifecycle()
    var isPullRefreshing by remember { mutableStateOf(false) }

    suspend fun loadSectionPage(reset: Boolean) {
        if (activeCompanyId <= 0L || selectedSection < 0) return
        if (reset) {
            sectionLoadMoreJob?.cancel()
        } else {
            if (!hasSettledSectionLoad || isSearchDebouncing || isActiveSectionLoading()) return
        }
        sectionFetchMutex.withLock {
            if (activeCompanyId <= 0L || selectedSection < 0) return
            if (!reset && (!hasSettledSectionLoad || isSearchDebouncing || isActiveSectionLoading())) return
            val q = searchQuery.trim().ifBlank { null }
            var completedReset = false
            when (selectedSection) {
                0 -> {
                    if (invoiceFilter == "CHALLANS") {
                        if (purchaseRepository == null) {
                            isLoadingChallansPage = false
                            if (reset) hasSettledSectionLoad = true
                            return
                        }
                        val nextPage = if (reset) 1 else challansPageNum + 1
                        if (!reset && (!challansHasMore || isLoadingChallansPage)) return
                        isLoadingChallansPage = true
                        try {
                            purchaseRepository.fetchDeliveryChallans(query = q, page = nextPage, limit = 50).getOrNull()?.let { rows ->
                                serverChallans = if (reset) rows else (serverChallans + rows).distinctBy { it.id }
                                challansPageNum = nextPage
                                challansHasMore = rows.size >= 50
                            }
                            if (reset) completedReset = true
                        } finally {
                            if (completedReset) {
                                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main.immediate) {
                                    if (challanListState.firstVisibleItemIndex > 0 || challanListState.firstVisibleItemScrollOffset > 0) {
                                        challanListState.scrollToItem(0)
                                    }
                                }
                                paginationResetToken++
                                hasSettledSectionLoad = true
                            }
                            isLoadingChallansPage = false
                        }
                    } else {
                        val nextPage = if (reset) 1 else invoicesPageNum + 1
                        if (!reset && (!invoicesHasMore || isLoadingInvoicesPage)) return
                        isLoadingInvoicesPage = true
                        try {
                            val paymentStatusParam = resolveInvoicePaymentStatusParam(invoiceFilter)
                            val (dateFrom, dateTo) = resolveInvoiceDateRange(invoiceFy, invoicePeriodPreset)
                            billingRepository.fetchOrdersPage(
                                companyId = activeCompanyId,
                                paymentStatus = paymentStatusParam,
                                fulfillmentStatus = invoiceFulfillmentFilter.ifBlank { null },
                                source = invoiceChannelFilter.ifBlank { null },
                                dateFrom = dateFrom,
                                dateTo = dateTo,
                                contactId = invoicePartyFilterId,
                                isInvoice = true,
                                query = q,
                                page = nextPage,
                                limit = 50,
                                lite = true
                            )
                                .onSuccess { rows ->
                                    val base = if (reset) emptyList() else remoteInvoicesPage.orEmpty()
                                    remoteInvoicesPage = (base + rows).distinctBy { it.serverOrderId ?: it.id }
                                    invoicesPageNum = nextPage
                                    invoicesHasMore = billingRepository.lastOrdersPageHasMore ?: (rows.size >= 50)
                                }
                                .onFailure { err ->
                                    if (reset && err !is CancellationException) remoteInvoicesPage = null
                                }
                            if (reset) completedReset = true
                        } finally {
                            if (completedReset) {
                                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main.immediate) {
                                    if (invoiceListState.firstVisibleItemIndex > 0 || invoiceListState.firstVisibleItemScrollOffset > 0) {
                                        invoiceListState.scrollToItem(0)
                                    }
                                }
                                paginationResetToken++
                                hasSettledSectionLoad = true
                            }
                            isLoadingInvoicesPage = false
                        }
                    }
                }
                1 -> {
                    val nextPage = if (reset) 1 else quotationsPageNum + 1
                    if (!reset && (!quotationsHasMore || isLoadingQuotationsPage)) return
                    isLoadingQuotationsPage = true
                    try {
                        val docTypeParam = when (quotationSubFilter) {
                            "PROFORMA" -> "proforma"
                            "QUOTATION" -> "quotation"
                            else -> null
                        }
                        val (dateFrom, dateTo) = resolveInvoiceDateRange(invoiceFy, invoicePeriodPreset)
                        quotationRepository.fetchQuotationsPage(
                            companyId = activeCompanyId,
                            docType = docTypeParam,
                            status = quotationStatusFilter.ifBlank { null },
                            contactId = invoicePartyFilterId,
                            dateFrom = dateFrom,
                            dateTo = dateTo,
                            query = q,
                            page = nextPage,
                            limit = 50
                        )
                            .onSuccess { rows ->
                                val base = if (reset) emptyList() else remoteQuotationsPage.orEmpty()
                                remoteQuotationsPage = (base + rows).distinctBy { it.serverQuotationId ?: it.id }
                                quotationsPageNum = nextPage
                                quotationsHasMore = quotationRepository.lastQuotationsPageHasMore ?: (rows.size >= 50)
                            }
                            .onFailure { err ->
                                if (reset && err !is CancellationException) remoteQuotationsPage = null
                            }
                        if (reset) completedReset = true
                        } finally {
                            if (reset) {
                                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main.immediate) {
                                    if (completedReset && (quoListState.firstVisibleItemIndex > 0 || quoListState.firstVisibleItemScrollOffset > 0)) {
                                        quoListState.scrollToItem(0)
                                    }
                                }
                                if (completedReset) paginationResetToken++
                                hasSettledSectionLoad = true
                            }
                            isLoadingQuotationsPage = false
                        }
                }
                2 -> {
                    if (returnsSubTab == "DN") {
                        if (purchaseRepository == null) {
                            isLoadingDnPage = false
                            if (reset) hasSettledSectionLoad = true
                            return
                        }
                        val nextPage = if (reset) 1 else dnPageNum + 1
                        if (!reset && (!dnHasMore || isLoadingDnPage)) return
                        isLoadingDnPage = true
                        try {
                            purchaseRepository.syncDebitNotes(activeCompanyId, query = q, page = nextPage, limit = 50, lite = true).getOrNull()?.let { rows ->
                                serverDebitNotes = if (reset) rows else (serverDebitNotes + rows).distinctBy { it.id }
                                dnPageNum = nextPage
                                dnHasMore = rows.size >= 50
                            }
                            if (reset) completedReset = true
                        } finally {
                            if (completedReset) {
                                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main.immediate) {
                                    if (dnListState.firstVisibleItemIndex > 0 || dnListState.firstVisibleItemScrollOffset > 0) {
                                        dnListState.scrollToItem(0)
                                    }
                                }
                                paginationResetToken++
                                hasSettledSectionLoad = true
                            }
                            isLoadingDnPage = false
                        }
                    } else {
                        val nextPage = if (reset) 1 else creditNotesPageNum + 1
                        if (!reset && (!creditNotesHasMore || isLoadingCreditNotesPage)) return
                        isLoadingCreditNotesPage = true
                        try {
                            creditNoteRepository.fetchCreditNotesPage(activeCompanyId, query = q, page = nextPage, limit = 50)
                                .onSuccess { rows ->
                                    val base = if (reset) emptyList() else remoteCreditNotesPage.orEmpty()
                                    remoteCreditNotesPage = (base + rows).distinctBy { it.serverCreditNoteId ?: it.id }
                                    creditNotesPageNum = nextPage
                                    creditNotesHasMore = creditNoteRepository.lastCreditNotesPageHasMore ?: (rows.size >= 50)
                                }
                                .onFailure { err ->
                                    if (reset && err !is CancellationException) remoteCreditNotesPage = null
                                }
                            if (reset) completedReset = true
                        } finally {
                            if (completedReset) {
                                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main.immediate) {
                                    if (cnListState.firstVisibleItemIndex > 0 || cnListState.firstVisibleItemScrollOffset > 0) {
                                        cnListState.scrollToItem(0)
                                    }
                                }
                                paginationResetToken++
                                hasSettledSectionLoad = true
                            }
                            isLoadingCreditNotesPage = false
                        }
                    }
                }
                3 -> {
                    if (purchaseRepository == null) {
                        isLoadingPoPage = false
                        isLoadingPurchasesPage = false
                        if (reset) hasSettledSectionLoad = true
                        return
                    }
                    if (purchasesSubTab == "PO") {
                        val nextPage = if (reset) 1 else poPageNum + 1
                        if (!reset && (!poHasMore || isLoadingPoPage)) return
                        isLoadingPoPage = true
                        try {
                            purchaseRepository.syncPurchaseOrders(activeCompanyId, query = q, page = nextPage, limit = 50).getOrNull()?.let { rows ->
                                serverPurchaseOrders = if (reset) rows else (serverPurchaseOrders + rows).distinctBy { it.id }
                                poPageNum = nextPage
                                poHasMore = rows.size >= 50
                            }
                            if (reset) completedReset = true
                        } finally {
                            if (completedReset) {
                                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main.immediate) {
                                    if (poListState.firstVisibleItemIndex > 0 || poListState.firstVisibleItemScrollOffset > 0) {
                                        poListState.scrollToItem(0)
                                    }
                                }
                                paginationResetToken++
                                hasSettledSectionLoad = true
                            }
                            isLoadingPoPage = false
                        }
                    } else {
                        val nextPage = if (reset) 1 else purchasesPageNum + 1
                        if (!reset && (!purchasesHasMore || isLoadingPurchasesPage)) return
                        isLoadingPurchasesPage = true
                        try {
                            val (dateFrom, dateTo) = resolveInvoiceDateRange(invoiceFy, invoicePeriodPreset)
                            purchaseRepository.fetchPurchasesPage(
                                companyId = activeCompanyId,
                                paymentStatus = purchasePaymentFilter.ifBlank { null },
                                contactId = invoicePartyFilterId,
                                dateFrom = dateFrom,
                                dateTo = dateTo,
                                query = q,
                                page = nextPage,
                                limit = 50
                            )
                                .onSuccess { rows ->
                                    val base = if (reset) emptyList() else remotePurchasesPage.orEmpty()
                                    remotePurchasesPage = (base + rows).distinctBy { it.serverPurchaseId ?: it.id }
                                    purchasesPageNum = nextPage
                                    purchasesHasMore = purchaseRepository.lastPurchasesPageHasMore ?: (rows.size >= 50)
                                }
                                .onFailure { err ->
                                    if (reset && err !is CancellationException) remotePurchasesPage = null
                                }
                            if (reset) completedReset = true
                        } finally {
                            if (completedReset) {
                                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main.immediate) {
                                    if (purListState.firstVisibleItemIndex > 0 || purListState.firstVisibleItemScrollOffset > 0) {
                                        purListState.scrollToItem(0)
                                    }
                                }
                                paginationResetToken++
                                hasSettledSectionLoad = true
                            }
                            isLoadingPurchasesPage = false
                        }
                    }
                }
                4 -> {
                    val isOut = paymentsSubTab == "OUT"
                    val nextPage = if (reset) 1 else paymentsPageNum + 1
                    if (!reset && (!paymentsHasMore || isLoadingPaymentsPage)) return
                    isLoadingPaymentsPage = true
                    try {
                        val modeParam = when (paymentModeFilter) {
                            "CASH" -> "cash"
                            "UPI" -> "upi"
                            "BANK" -> "bank"
                            "CHEQUE" -> "cheque"
                            else -> null
                        }
                        val (dateFrom, dateTo) = resolveInvoiceDateRange(invoiceFy, invoicePeriodPreset)
                        val offset = (nextPage - 1) * 50
                        billingRepository.fetchPaymentsPage(
                            companyId = activeCompanyId,
                            isOut = isOut,
                            paymentMode = modeParam,
                            contactId = invoicePartyFilterId,
                            dateFrom = dateFrom,
                            dateTo = dateTo,
                            query = q,
                            limit = 50,
                            offset = offset
                        )
                            .onSuccess { rows ->
                                val base = if (reset) emptyList() else remotePaymentsPage.orEmpty()
                                remotePaymentsPage = (base + rows).distinctBy { it.serverPaymentId ?: it.id }
                                paymentsPageNum = nextPage
                                paymentsHasMore = rows.size >= 50
                            }
                            .onFailure { err ->
                                if (reset && err !is CancellationException) remotePaymentsPage = null
                            }
                        if (reset && !isOut) {
                            customerRepository.fetchPortalPaymentSubmissions("pending_verification").getOrNull()?.let { portalSubmissions = it }
                        }
                        if (reset) completedReset = true
                    } finally {
                        if (completedReset) {
                            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main.immediate) {
                                if (payListState.firstVisibleItemIndex > 0 || payListState.firstVisibleItemScrollOffset > 0) {
                                    payListState.scrollToItem(0)
                                }
                            }
                            paginationResetToken++
                            hasSettledSectionLoad = true
                        }
                        isLoadingPaymentsPage = false
                    }
                }
                5 -> {
                    val st = mapStorefrontStatusParam(storefrontFilter)
                    if (reset) {
                        storefrontLoadJob?.cancel()
                        isLoadingStorefront = true
                        try {
                            billingRepository.fetchStorefrontOrders(status = st, q = q, limit = 50, offset = 0).getOrNull()?.let { resp ->
                                storefrontOrders = resp.orders
                                storefrontSummary = resp.summary
                                storefrontHasMore = resp.hasMore
                                storefrontFilteredCount = resp.filteredCount
                            }
                            completedReset = true
                        } finally {
                            if (completedReset) {
                                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main.immediate) {
                                    if (sfListState.firstVisibleItemIndex > 0 || sfListState.firstVisibleItemScrollOffset > 0) {
                                        sfListState.scrollToItem(0)
                                    }
                                }
                                paginationResetToken++
                                hasSettledSectionLoad = true
                            }
                            isLoadingStorefront = false
                        }
                    } else if (storefrontHasMore && !isLoadingStorefront) {
                        isLoadingStorefront = true
                        try {
                            val offset = storefrontOrders.size
                            billingRepository.fetchStorefrontOrders(status = st, q = q, limit = 50, offset = offset).getOrNull()?.let { resp ->
                                val existingIds = storefrontOrders.mapTo(HashSet()) { it.id }
                                val appended = resp.orders.filter { it.id !in existingIds }
                                storefrontOrders = storefrontOrders + appended
                                storefrontSummary = resp.summary
                                storefrontHasMore = resp.hasMore && appended.isNotEmpty()
                                storefrontFilteredCount = resp.filteredCount
                            }
                        } finally {
                            isLoadingStorefront = false
                        }
                    }
                }
            }
        }
    }

    @OptIn(kotlinx.coroutines.FlowPreview::class)
    LaunchedEffect(activeCompanyId) {
        if (activeCompanyId <= 0L) return@LaunchedEffect
        com.digitalchopda.shared.core.network.SyncCoordinator.events
            .debounce(400L)
            .collect { event ->
                if (event.businessId > 0L && event.businessId != activeCompanyId) return@collect
                when (event.entity) {
                    "delivery_challans", "purchase_orders", "debit_notes", "purchases", "orders", "invoices", "payments", "quotations", "credit_notes", "businesses", "fast_sync" -> {
                        coroutineScope.launch(kotlinx.coroutines.Dispatchers.Default) { refreshHubSummaryOnly() }
                        if (selectedSection == 0 && invoiceFilter != "CHALLANS") {
                            refreshInvoiceStats()
                        }
                        if (selectedSection >= 0 && !isSearchDebouncing && !isAnySectionLoading() && !isPullRefreshing) {
                            loadSectionPage(reset = true)
                        }
                    }
                    "storefront_orders" -> {
                        coroutineScope.launch(kotlinx.coroutines.Dispatchers.Default) { refreshHubSummaryOnly() }
                        if (selectedSection == 5 && !isSearchDebouncing && !isLoadingStorefront && !isPullRefreshing) {
                            loadSectionPage(reset = true)
                        }
                    }
                }
            }
    }

    LaunchedEffect(selectedSection) {
        if (lastFilterSection != selectedSection) {
            lastFilterSection = selectedSection
            invoiceFy = defaultFy
            invoicePeriodPreset = "ALL"
            invoicePartyFilterId = null
            draftInvoiceFy = defaultFy
            draftInvoicePeriodPreset = "ALL"
            draftInvoicePartyFilterId = null
            draftPartySearchQuery = ""
        }
    }

    LaunchedEffect(
        activeCompanyId,
        selectedSection,
        searchQuery,
        invoiceFilter,
        invoiceFy,
        invoicePeriodPreset,
        invoiceFulfillmentFilter,
        invoiceChannelFilter,
        invoicePartyFilterId,
        quotationSubFilter,
        quotationStatusFilter,
        returnsSubTab,
        purchasesSubTab,
        purchasePaymentFilter,
        paymentsSubTab,
        paymentModeFilter,
        storefrontFilter
    ) {
        sectionLoadMoreJob?.cancel()
        if (activeCompanyId <= 0L || selectedSection < 0) {
            sectionResetJob?.cancel()
            ordersStatsJob?.cancel()
            isSearchDebouncing = false
            hasSettledSectionLoad = false
            isLoadingInvoicesPage = false
            isLoadingQuotationsPage = false
            isLoadingCreditNotesPage = false
            isLoadingPurchasesPage = false
            isLoadingPaymentsPage = false
            isLoadingChallansPage = false
            isLoadingPoPage = false
            isLoadingDnPage = false
            isLoadingStorefront = false
            return@LaunchedEffect
        }
        // Only blank out with a full-screen spinner on the very first unsettled load;
        // once a section settles or has cached Room data, refresh non-blockingly!
        val hadLocalCache = when (selectedSection) {
            0 -> if (invoiceFilter == "CHALLANS") serverChallans.isNotEmpty() else (remoteInvoicesPage?.isNotEmpty() == true)
            1 -> remoteQuotationsPage?.isNotEmpty() == true
            2 -> if (returnsSubTab == "DN") serverDebitNotes.isNotEmpty() else (remoteCreditNotesPage?.isNotEmpty() == true)
            3 -> if (purchasesSubTab == "PO") serverPurchaseOrders.isNotEmpty() else (remotePurchasesPage?.isNotEmpty() == true)
            4 -> remotePaymentsPage?.isNotEmpty() == true
            else -> false
        }
        if (!hadLocalCache && !hasSettledSectionLoad) {
            hasSettledSectionLoad = false
        } else if (hadLocalCache) {
            hasSettledSectionLoad = true
        }
        setActiveSectionLoading(true)
        sectionResetJob?.cancel()
        val job = launch {
            try {
                if (searchQuery.isNotBlank()) {
                    isSearchDebouncing = true
                    kotlinx.coroutines.delay(220L)
                }
                isSearchDebouncing = false
                if (selectedSection == 0 && invoiceFilter != "CHALLANS") {
                    refreshInvoiceStats()
                }
                loadSectionPage(reset = true)
            } catch (e: CancellationException) {
                throw e
            } finally {
                isSearchDebouncing = false
                hasSettledSectionLoad = true
            }
        }
        sectionResetJob = job
        job.join()
    }

    fun triggerBillingRefresh() {
        if (activeCompanyId <= 0L || isPullRefreshing) return
        isPullRefreshing = true
        coroutineScope.launch(kotlinx.coroutines.Dispatchers.Default) {
            try {
                if (selectedSection < 0) {
                    refreshHubSummaryOnly()
                }
                if (selectedSection == 0 && invoiceFilter != "CHALLANS") {
                    refreshInvoiceStats()
                }
                if (selectedSection >= 0) {
                    loadSectionPage(reset = true)
                }
            } finally {
                isPullRefreshing = false
            }
        }
    }

    val focusManager = LocalFocusManager.current
    LaunchedEffect(invoiceListState.isScrollInProgress) {
        if (invoiceListState.isScrollInProgress) {
            focusManager.clearFocus()
        }
    }

    val (localCustomerById, customerByServerContactId) = remember(customers) {
        val byLocal = HashMap<Long, com.digitalchopda.shared.data.local.entity.CustomerEntity>(customers.size)
        val byServer = HashMap<Long, com.digitalchopda.shared.data.local.entity.CustomerEntity>(customers.size)
        for (c in customers) {
            byLocal[c.id] = c
            c.serverContactId?.let { byServer[it] = c }
        }
        byLocal to byServer
    }
    fun resolveCustomerById(id: Long?): com.digitalchopda.shared.data.local.entity.CustomerEntity? =
        id?.let { localCustomerById[it] ?: customerByServerContactId[it] }

    val activeDateRange = remember(invoiceFy, invoicePeriodPreset) {
        resolveInvoiceDateRange(invoiceFy, invoicePeriodPreset)
    }
    val selectedFilterParty = remember(invoicePartyFilterId, localCustomerById, customerByServerContactId) {
        resolveCustomerById(invoicePartyFilterId)
    }

    val allPayments by remember(activeCompanyId) {
        billingRepository.getRecentPaymentsForCompany(activeCompanyId)
    }.collectAsStateWithLifecycle(initialValue = emptyList())
    val receivedPayments = remember(allPayments) {
        allPayments.filter { it.isJama }
    }
    val paymentsOut = remember(allPayments) {
        allPayments.filter { !it.isJama }
    }
    val activePaymentsSource = if (paymentsSubTab == "OUT") paymentsOut else receivedPayments
    val filteredPayments = remember(
        remotePaymentsPage,
        activePaymentsSource,
        searchQuery,
        paymentModeFilter,
        activeDateRange,
        invoicePartyFilterId,
        selectedFilterParty
    ) {
        val (dateFrom, dateTo) = activeDateRange
        val matches: (com.digitalchopda.shared.data.local.entity.PaymentEntity) -> Boolean = { p ->
            val matchesQuery = searchQuery.isBlank() ||
                p.receiptNumber.contains(searchQuery, ignoreCase = true) ||
                p.customerName.contains(searchQuery, ignoreCase = true) ||
                p.customerPhone.contains(searchQuery) ||
                p.invoiceNumber.contains(searchQuery, ignoreCase = true)
            val mode = p.paymentMode.uppercase()
            val matchesMode = when (paymentModeFilter) {
                "CASH" -> mode == "CASH"
                "UPI" -> mode == "UPI"
                "BANK" -> mode in BANK_PAYMENT_MODES
                "CHEQUE" -> mode == "CHEQUE" || mode == "CHECK"
                else -> true
            }
            val matchesDate = matchesOfflineDateRange(
                rawDate = null,
                fallbackEpochMs = p.paidAtEpochMs ?: p.createdAt,
                dateFrom = dateFrom,
                dateTo = dateTo
            )
            val matchesParty = matchesOfflineParty(
                entityPartyId = p.serverContactId ?: p.customerId,
                entityAltPartyId = p.customerId,
                selectedPartyId = invoicePartyFilterId,
                selectedParty = selectedFilterParty,
                entityName = p.customerName,
                entityPhone = p.customerPhone
            )
            matchesQuery && matchesMode && matchesDate && matchesParty
        }
        val remotePage = remotePaymentsPage
        if (remotePage != null) {
            val remoteServerIds = remotePage.mapNotNull { it.serverPaymentId }.toSet()
            val localOnly = activePaymentsSource.filter { local ->
                (local.serverPaymentId == null || local.serverPaymentId <= 0L) &&
                    !local.syncStatus.equals("SYNCED", ignoreCase = true) &&
                    local.serverPaymentId !in remoteServerIds &&
                    matches(local)
            }
            localOnly + remotePage
        } else {
            activePaymentsSource.filter(matches)
        }
    }

    // Aggregate statistics (prefer exact server hub summary + any unsynced local-only rows created offline)
    val unsyncedNewInvoices = remember(invoices) {
        invoices.filter {
            (it.serverOrderId == null || it.serverOrderId <= 0L) &&
                !it.syncStatus.equals("SYNCED", ignoreCase = true) &&
                !it.status.equals("VOID", ignoreCase = true) &&
                !it.status.equals("VOIDED", ignoreCase = true) &&
                !it.status.equals("CANCELLED", ignoreCase = true) &&
                !it.status.equals("CANCELED", ignoreCase = true) &&
                !it.status.equals("DRAFT", ignoreCase = true)
        }
    }
    val unsyncedNewCreditNotes = remember(creditNotes) {
        creditNotes.filter {
            (it.serverCreditNoteId == null || it.serverCreditNoteId <= 0L) &&
                !it.syncStatus.equals("SYNCED", ignoreCase = true) &&
                !it.status.equals("VOID", ignoreCase = true) &&
                !it.status.equals("VOIDED", ignoreCase = true) &&
                !it.status.equals("CANCELLED", ignoreCase = true) &&
                !it.status.equals("CANCELED", ignoreCase = true) &&
                !it.status.equals("DRAFT", ignoreCase = true)
        }
    }
    val unsyncedNewQuotations = remember(quotations) {
        quotations.filter {
            (it.serverQuotationId == null || it.serverQuotationId <= 0L) &&
                !it.syncStatus.equals("SYNCED", ignoreCase = true)
        }
    }
    val unsyncedNewPurchases = remember(purchases) {
        purchases.filter {
            (it.serverPurchaseId == null || it.serverPurchaseId <= 0L) &&
                !it.syncStatus.equals("SYNCED", ignoreCase = true)
        }
    }
    val unsyncedNewPaymentsIn = remember(receivedPayments) {
        receivedPayments.filter {
            (it.serverPaymentId == null || it.serverPaymentId <= 0L) &&
                !it.syncStatus.equals("SYNCED", ignoreCase = true)
        }
    }
    val unsyncedNewPaymentsOut = remember(paymentsOut) {
        paymentsOut.filter {
            (it.serverPaymentId == null || it.serverPaymentId <= 0L) &&
                !it.syncStatus.equals("SYNCED", ignoreCase = true)
        }
    }

    val localTotalInvoiced = remember(invoices) {
        invoices.filter {
            it.status.uppercase() !in setOf("VOID", "VOIDED", "CANCELLED", "CANCELED")
        }.sumOf { it.grandTotal }
    }
    val localTotalPending = remember(invoices) {
        invoices.filter {
            it.status.uppercase() !in setOf("PAID", "VOID", "VOIDED", "CANCELLED", "CANCELED")
        }.sumOf { it.balanceDue }
    }
    val localActiveCnCount = remember(creditNotes) {
        creditNotes.count {
            it.status.uppercase() !in setOf("CANCELLED", "CANCELED", "VOID", "VOIDED")
        }
    }
    val localTotalReturns = remember(creditNotes) {
        creditNotes.filter {
            it.status.uppercase() !in setOf("CANCELLED", "CANCELED", "VOID", "VOIDED")
        }.sumOf { it.totalAmount }
    }
    val localTotalPurchases = remember(purchases) {
        purchases.filter {
            it.paymentStatus.uppercase() !in setOf("VOID", "VOIDED", "CANCELLED", "CANCELED")
        }.sumOf { it.grandTotal }
    }

    val totalInvoiced = hubSummary?.invoices?.totalAmount?.plus(unsyncedNewInvoices.sumOf { it.grandTotal }) ?: localTotalInvoiced
    val totalPending = hubSummary?.invoices?.dueAmount?.plus(unsyncedNewInvoices.filter { !it.status.equals("PAID", ignoreCase = true) }.sumOf { it.balanceDue }) ?: localTotalPending
    val totalReturns = hubSummary?.creditNotes?.totalAmount?.plus(unsyncedNewCreditNotes.sumOf { it.totalAmount }) ?: localTotalReturns
    val totalPurchases = hubSummary?.purchases?.totalAmount?.plus(unsyncedNewPurchases.sumOf { it.grandTotal }) ?: localTotalPurchases
    val effectiveCnCount = hubSummary?.creditNotes?.count?.plus(unsyncedNewCreditNotes.size) ?: localActiveCnCount

    val filteredInvoices = remember(
        remoteInvoicesPage,
        invoices,
        unsyncedNewInvoices,
        searchQuery,
        invoiceFilter,
        activeDateRange,
        invoiceFulfillmentFilter,
        invoicePartyFilterId,
        selectedFilterParty
    ) {
        val (dateFrom, dateTo) = activeDateRange
        val matches: (InvoiceEntity) -> Boolean = { inv ->
            val matchesQuery = searchQuery.isBlank() ||
                inv.invoiceNumber.contains(searchQuery, ignoreCase = true) ||
                inv.customerName.contains(searchQuery, ignoreCase = true) ||
                inv.customerPhone.contains(searchQuery) ||
                inv.itemsSummary.contains(searchQuery, ignoreCase = true)
            val matchesFilter = when (invoiceFilter) {
                "PAID" -> inv.status.equals("PAID", ignoreCase = true)
                "PENDING" -> inv.status.equals("PENDING", ignoreCase = true) || inv.status.equals("UNPAID", ignoreCase = true)
                "PARTIAL" -> inv.status.contains("PART", ignoreCase = true)
                "UNPAID" -> inv.status.uppercase() !in NON_OUTSTANDING_INVOICE_STATUSES
                else -> true
            }
            val matchesDate = matchesOfflineDateRange(
                rawDate = inv.invoiceDate,
                fallbackEpochMs = inv.createdAt,
                dateFrom = dateFrom,
                dateTo = dateTo
            )
            val matchesFulfillment = invoiceFulfillmentFilter.isBlank() ||
                inv.fulfillmentStatus.equals(invoiceFulfillmentFilter, ignoreCase = true)
            val matchesParty = matchesOfflineParty(
                entityPartyId = null,
                entityAltPartyId = null,
                selectedPartyId = invoicePartyFilterId,
                selectedParty = selectedFilterParty,
                entityName = inv.customerName,
                entityPhone = inv.customerPhone
            )
            matchesQuery && matchesFilter && matchesDate && matchesFulfillment && matchesParty
        }
        val remotePage = remoteInvoicesPage
        val combined = if (remotePage != null) {
            val remoteServerIds = remotePage.mapNotNull { it.serverOrderId }.toSet()
            val remoteNumbers = remotePage.map { it.invoiceNumber.trim().lowercase() }.toSet()
            val localOnly = unsyncedNewInvoices.filter { local ->
                (local.serverOrderId == null || local.serverOrderId !in remoteServerIds) &&
                    local.invoiceNumber.trim().lowercase() !in remoteNumbers &&
                    matches(local)
            }
            localOnly + remotePage
        } else {
            invoices.filter(matches)
        }
        combined.sortedWith(
            compareByDescending<InvoiceEntity> { it.createdAt }
                .thenByDescending { it.serverOrderId ?: Long.MAX_VALUE }
                .thenByDescending { it.id }
        )
    }

    val filteredQuotations = remember(
        remoteQuotationsPage,
        quotations,
        unsyncedNewQuotations,
        searchQuery,
        quotationStatusFilter,
        activeDateRange,
        invoicePartyFilterId,
        selectedFilterParty
    ) {
        val (dateFrom, dateTo) = activeDateRange
        val matches: (QuotationEntity) -> Boolean = { quote ->
            val matchesQuery = searchQuery.isBlank() ||
                quote.quotationNumber.contains(searchQuery, ignoreCase = true) ||
                quote.customerName.contains(searchQuery, ignoreCase = true) ||
                quote.customerPhone.contains(searchQuery) ||
                quote.itemsSummary.contains(searchQuery, ignoreCase = true)
            val qStatus = quote.status.uppercase()
            val matchesStatus = when {
                quotationStatusFilter.isBlank() -> true
                quotationStatusFilter.equals("open", ignoreCase = true) ->
                    qStatus !in setOf("CONVERTED", "DECLINED", "EXPIRED")
                else -> quote.status.equals(quotationStatusFilter, ignoreCase = true)
            }
            val matchesDate = matchesOfflineDateRange(
                rawDate = quote.quotationDate,
                fallbackEpochMs = quote.createdAt,
                dateFrom = dateFrom,
                dateTo = dateTo
            )
            val matchesParty = matchesOfflineParty(
                entityPartyId = null,
                entityAltPartyId = null,
                selectedPartyId = invoicePartyFilterId,
                selectedParty = selectedFilterParty,
                entityName = quote.customerName,
                entityPhone = quote.customerPhone
            )
            matchesQuery && matchesStatus && matchesDate && matchesParty
        }
        val remotePage = remoteQuotationsPage
        val combined = if (remotePage != null) {
            val remoteServerIds = remotePage.mapNotNull { it.serverQuotationId }.toSet()
            val remoteNumbers = remotePage.map { it.quotationNumber.trim().lowercase() }.toSet()
            val localOnly = unsyncedNewQuotations.filter { local ->
                (local.serverQuotationId == null || local.serverQuotationId !in remoteServerIds) &&
                    local.quotationNumber.trim().lowercase() !in remoteNumbers &&
                    matches(local)
            }
            localOnly + remotePage
        } else {
            quotations.filter(matches)
        }
        combined.sortedWith(
            compareByDescending<QuotationEntity> { it.createdAt }
                .thenByDescending { it.serverQuotationId ?: Long.MAX_VALUE }
                .thenByDescending { it.id }
        )
    }

    val filteredCreditNotes = remember(remoteCreditNotesPage, creditNotes, unsyncedNewCreditNotes, searchQuery) {
        val matchesQuery: (CreditNoteEntity) -> Boolean = { cn ->
            searchQuery.isBlank() ||
                cn.creditNoteNumber.contains(searchQuery, ignoreCase = true) ||
                cn.customerName.contains(searchQuery, ignoreCase = true) ||
                cn.customerPhone.contains(searchQuery) ||
                cn.originalInvoiceNumber.contains(searchQuery, ignoreCase = true) ||
                cn.reason.contains(searchQuery, ignoreCase = true)
        }
        val remotePage = remoteCreditNotesPage
        val combined = if (remotePage != null) {
            val remoteServerIds = remotePage.mapNotNull { it.serverCreditNoteId }.toSet()
            val remoteNumbers = remotePage.map { it.creditNoteNumber.trim().lowercase() }.toSet()
            val localOnly = unsyncedNewCreditNotes.filter { local ->
                (local.serverCreditNoteId == null || local.serverCreditNoteId !in remoteServerIds) &&
                    local.creditNoteNumber.trim().lowercase() !in remoteNumbers &&
                    matchesQuery(local)
            }
            (localOnly + remotePage)
        } else {
            creditNotes.filter(matchesQuery)
        }
        combined.sortedWith(
            compareByDescending<CreditNoteEntity> { it.createdAt }
                .thenByDescending { it.serverCreditNoteId ?: Long.MAX_VALUE }
                .thenByDescending { it.id }
        )
    }

    val filteredPurchases = remember(
        remotePurchasesPage,
        purchases,
        unsyncedNewPurchases,
        searchQuery,
        purchasePaymentFilter,
        activeDateRange,
        invoicePartyFilterId,
        selectedFilterParty,
        localCustomerById,
        customerByServerContactId
    ) {
        val (dateFrom, dateTo) = activeDateRange
        val matches: (Purchase) -> Boolean = { p ->
            val supp = resolveCustomerById(p.supplierId)
            val suppName = supp?.name.orEmpty()
            val matchesQuery = searchQuery.isBlank() ||
                p.purchaseNumber.contains(searchQuery, ignoreCase = true) ||
                p.vendorBillNumber.contains(searchQuery, ignoreCase = true) ||
                p.supplierInvoiceNo.contains(searchQuery, ignoreCase = true) ||
                suppName.contains(searchQuery, ignoreCase = true) ||
                p.notes.contains(searchQuery, ignoreCase = true)
            val matchesPayment = purchasePaymentFilter.isBlank() ||
                p.paymentStatus.equals(purchasePaymentFilter, ignoreCase = true)
            val matchesDate = matchesOfflineDateRange(
                rawDate = null,
                fallbackEpochMs = if (p.purchaseDate > 0L) p.purchaseDate else p.createdAt,
                dateFrom = dateFrom,
                dateTo = dateTo
            )
            val matchesParty = matchesOfflineParty(
                entityPartyId = p.supplierId,
                entityAltPartyId = supp?.serverContactId,
                selectedPartyId = invoicePartyFilterId,
                selectedParty = selectedFilterParty,
                entityName = suppName,
                entityPhone = supp?.phone.orEmpty()
            )
            matchesQuery && matchesPayment && matchesDate && matchesParty
        }
        val remotePage = remotePurchasesPage
        val combined = if (remotePage != null) {
            val remoteServerIds = remotePage.mapNotNull { it.serverPurchaseId }.toSet()
            val remoteNumbers = remotePage.map { it.purchaseNumber.trim().lowercase() }.toSet()
            val localOnly = unsyncedNewPurchases.filter { local ->
                (local.serverPurchaseId == null || local.serverPurchaseId !in remoteServerIds) &&
                    local.purchaseNumber.trim().lowercase() !in remoteNumbers &&
                    matches(local)
            }
            localOnly + remotePage
        } else {
            purchases.filter(matches)
        }
        combined.sortedWith(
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
                it.acceptedAt != null || it.declinedAt != null || s == "ACCEPTED" || s == "DECLINED" || s == "REQUESTED"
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
                Surface(color = ChopdaSurface, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(
                                start = ChopdaLayoutTokens.ScreenPadding,
                                end = ChopdaLayoutTokens.ScreenPadding,
                                top = 8.dp,
                                bottom = 10.dp
                            ),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "Billing Hub",
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 22.sp,
                                        lineHeight = 27.sp,
                                        letterSpacing = (-0.5).sp,
                                        color = TextPrimary
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Business,
                                        contentDescription = null,
                                        tint = TextMuted,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = activeCompany.firmName.ifBlank { "DigitalChopda" },
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 12.sp,
                                            color = TextMuted
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(BentoBlueTint)
                                        .border(1.dp, BrandPrimaryBlueBorder, CircleShape)
                                        .bouncyClick {
                                            if (activeCompany.isExpired) onOpenSubscriptionModal()
                                            else onNavigateToVoiceBilling()
                                        }
                                        .padding(horizontal = 11.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Mic,
                                        contentDescription = "Voice Bill",
                                        tint = BrandPrimaryBlue,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "Voice",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = BrandPrimaryBlueInk,
                                        maxLines = 1
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(BrandPrimaryBlue)
                                        .bouncyClick {
                                            if (activeCompany.isExpired) onOpenSubscriptionModal()
                                            else onNavigateToScanSlip("sales_bill")
                                        }
                                        .padding(horizontal = 11.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DocumentScanner,
                                        contentDescription = "AI Scan Bill",
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "Scan",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 1
                                    )
                                }
                            }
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
                        else -> strings.billingTitle
                    }
                    val sectionSubtitle = when (selectedSection) {
                        0 -> {
                            val totalBills = ordersStats?.totalCount ?: hubSummary?.invoices?.count ?: invoices.size
                            "${activeCompany.firmName.ifBlank { "DigitalChopda" }} • ${CurrencyFormatter.formatIndianCount(totalBills)} ${if (totalBills == 1) "bill" else "bills"}"
                        }
                        1 -> "${activeCompany.firmName.ifBlank { "DigitalChopda" }} • Estimates & Pro-Forma"
                        2 -> "${activeCompany.firmName.ifBlank { "DigitalChopda" }} • Credit & Debit Notes"
                        3 -> "${activeCompany.firmName.ifBlank { "DigitalChopda" }} • Inward Purchases"
                        4 -> "${activeCompany.firmName.ifBlank { "DigitalChopda" }} • Payment Vouchers"
                        5 -> "${activeCompany.firmName.ifBlank { "DigitalChopda" }} • Online Orders"
                        else -> activeCompany.firmName.ifBlank { "DigitalChopda" }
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
                            Box(modifier = Modifier.padding(start = 12.dp, end = 6.dp)) {
                                ChopdaCircleBackButton(
                                    size = 36.dp,
                                    contentDescription = "Back to Billing Hub",
                                    onClick = {
                                        selectedSection = -1
                                        searchQuery = ""
                                    }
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
            val activeListState = when (selectedSection) {
                0 -> if (invoiceFilter == "CHALLANS") challanListState else invoiceListState
                1 -> quoListState
                2 -> if (returnsSubTab == "DN") dnListState else cnListState
                3 -> if (purchasesSubTab == "PO") poListState else purListState
                4 -> payListState
                else -> invoiceListState
            }
            val isFabVisible by remember(activeListState) {
                var prevIndex = activeListState.firstVisibleItemIndex
                var prevOffset = activeListState.firstVisibleItemScrollOffset
                var scrollingUp = true
                derivedStateOf {
                    val idx = activeListState.firstVisibleItemIndex
                    val off = activeListState.firstVisibleItemScrollOffset
                    if (idx == 0 && off < 12) {
                        scrollingUp = true
                    } else if (idx != prevIndex) {
                        scrollingUp = idx < prevIndex
                    } else if (kotlin.math.abs(off - prevOffset) > 10) {
                        scrollingUp = off < prevOffset
                    }
                    prevIndex = idx
                    prevOffset = off
                    scrollingUp
                }
            }
            AnimatedVisibility(
                visible = isFabVisible,
                enter = fadeIn() + scaleIn(initialScale = 0.8f),
                exit = fadeOut() + scaleOut(targetScale = 0.8f)
            ) {
            when (selectedSection) {
                0 -> {
                    val isChallanMode = invoiceFilter == "CHALLANS"
                    val hasItems = if (isChallanMode) filteredChallans.isNotEmpty() else filteredInvoices.isNotEmpty()
                    if (hasItems && (!isChallanMode || purchaseRepository != null)) {
                        if (isChallanMode) {
                            FloatingActionButton(
                                onClick = {
                                    when {
                                        activeCompany.isExpired -> onOpenSubscriptionModal()
                                        com.digitalchopda.shared.core.designsystem.PlanFeatureGate.isStarterPlan(activeCompany.plan, activeCompany.isExpired) -> {
                                            lockedFeatureTitle = "Delivery Challans & Transit Logistics"
                                            lockedFeatureDesc = "Create delivery challans and convert pending dispatches to GST invoices cleanly with Growth Pro."
                                        }
                                        else -> showCreateChallanDialog = true
                                    }
                                },
                                containerColor = BrandPrimaryBlue,
                                contentColor = Color.White,
                                shape = CircleShape,
                                modifier = Modifier
                                    .size(56.dp)
                                    .semantics { contentDescription = "New Challan" }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        } else {
                            FloatingActionButton(
                                onClick = {
                                    if (activeCompany.isExpired) onOpenSubscriptionModal()
                                    else onNavigateToCreateInvoice()
                                },
                                containerColor = BrandPrimaryBlue,
                                contentColor = Color.White,
                                shape = CircleShape,
                                modifier = Modifier
                                    .size(56.dp)
                                    .semantics { contentDescription = "Create Sales Invoice" }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    }
                }
                1 -> {
                    if (displayedQuotes.isNotEmpty()) {
                        FloatingActionButton(
                            onClick = {
                                if (activeCompany.isExpired) {
                                    onOpenSubscriptionModal()
                                } else {
                                    onNavigateToCreateQuotation()
                                }
                            },
                            containerColor = BrandPrimaryBlue,
                            contentColor = Color.White,
                            shape = CircleShape,
                            modifier = Modifier
                                .size(56.dp)
                                .semantics { contentDescription = "New Quotation / Estimate" }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
                2 -> {
                    val isDnMode = returnsSubTab == "DN"
                    val hasItems = if (isDnMode) filteredDns.isNotEmpty() else filteredCreditNotes.isNotEmpty()
                    if (hasItems && (!isDnMode || purchaseRepository != null)) {
                        val fabLabel = if (isDnMode) "Issue Debit Note" else "New Sales Return / Credit Note"
                        FloatingActionButton(
                            onClick = {
                                when {
                                    activeCompany.isExpired -> onOpenSubscriptionModal()
                                    isDnMode -> showCreateDebitNoteDialog = true
                                    else -> onNavigateToCreateCreditNote()
                                }
                            },
                            containerColor = BrandPrimaryBlue,
                            contentColor = Color.White,
                            shape = CircleShape,
                            modifier = Modifier
                                .size(56.dp)
                                .semantics { contentDescription = fabLabel }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
                3 -> {
                    val isPoMode = purchasesSubTab == "PO"
                    val hasItems = if (isPoMode) filteredPos.isNotEmpty() else filteredPurchases.isNotEmpty()
                    if (purchaseRepository != null && hasItems) {
                        val fabLabel = if (isPoMode) "Create Purchase Order" else "Record Purchase Bill"
                        FloatingActionButton(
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
                            shape = CircleShape,
                            modifier = Modifier
                                .size(56.dp)
                                .semantics { contentDescription = fabLabel }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
                4 -> {
                    val isOutTab = paymentsSubTab == "OUT"
                    val fabText = if (isOutTab) "Record Payment Out" else "Record Payment In"
                    FloatingActionButton(
                        onClick = {
                            if (activeCompany.isExpired) onOpenSubscriptionModal()
                            else if (isOutTab) showPickSupplierForPayoutDialog = true
                            else showPickCustomerForPaymentInDialog = true
                        },
                        containerColor = BrandPrimaryBlue,
                        contentColor = Color.White,
                        shape = CircleShape,
                        modifier = Modifier
                            .size(56.dp)
                            .semantics { contentDescription = fabText }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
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
            if (selectedSection >= 0) {
                // Unified Search & Filter Bar (Only shown inside a focused category screen)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 4.dp)
                ) {
                    ChopdaUnifiedSearchFilterBar(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        placeholder = strings.searchPlaceholder,
                        onFilterClick = {
                            when (selectedSection) {
                                0 -> showInvoiceFilterSheet = true
                                1 -> showQuotationFilterSheet = true
                                3 -> showPurchaseFilterSheet = true
                                4 -> showPaymentFilterSheet = true
                                else -> triggerBillingRefresh()
                            }
                        }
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
                        val invCount = hubSummary?.invoices?.count?.plus(unsyncedNewInvoices.size) ?: invoices.size
                        val invAmount = totalInvoiced
                        val sfPendingCount = hubSummary?.storefrontOrders?.pendingCount ?: storefrontSummary.pendingCount
                        val purCount = hubSummary?.purchases?.count?.plus(unsyncedNewPurchases.size) ?: purchases.size
                        val purAmount = totalPurchases

                        val blueTone = resolveChopdaIconTone(ChopdaIconAccent.BLUE)
                        val indigoTone = resolveChopdaIconTone(ChopdaIconAccent.INDIGO)
                        val tealTone = resolveChopdaIconTone(ChopdaIconAccent.TEAL)
                        val emeraldTone = resolveChopdaIconTone(ChopdaIconAccent.EMERALD)
                        val amberTone = resolveChopdaIconTone(ChopdaIconAccent.AMBER)
                        val violetTone = resolveChopdaIconTone(ChopdaIconAccent.VIOLET)
                        val cyanTone = resolveChopdaIconTone(ChopdaIconAccent.CYAN)
                        val roseTone = resolveChopdaIconTone(ChopdaIconAccent.ROSE)

                        val salesSubtitle = "${CurrencyFormatter.formatIndianCount(invCount)} ${if (invCount == 1) "bill" else "bills"} • ${CurrencyFormatter.formatCompactINR(invAmount)}"
                        val purchaseSubtitle = "${CurrencyFormatter.formatIndianCount(purCount)} ${if (purCount == 1) "bill" else "bills"} • ${CurrencyFormatter.formatCompactINR(purAmount)}"
                        val salesActions = remember(
                            blueTone, indigoTone, emeraldTone, amberTone, cyanTone, violetTone,
                            activeCompany.isExpired,
                            onOpenSubscriptionModal, onNavigateToCreateInvoice, onNavigateToCreateCreditNote
                        ) {
                            listOf(
                                ChopdaHubActionItem("quick_billing", "Quick Billing", Icons.Default.Bolt, blueTone.content, blueTone.background) {
                                    if (activeCompany.isExpired) onOpenSubscriptionModal() else onNavigateToCreateInvoice()
                                },
                                ChopdaHubActionItem("sales_invoices", "Sales Invoices", Icons.Default.Receipt, blueTone.content, blueTone.background) {
                                    invoiceFilter = "ALL"
                                    selectedSection = 0
                                },
                                ChopdaHubActionItem("quotation", "Quotation", Icons.Default.RequestQuote, indigoTone.content, indigoTone.background) {
                                    selectedSection = 1
                                },
                                ChopdaHubActionItem("payment_in", "Payment In", Icons.Default.ArrowDownward, emeraldTone.content, emeraldTone.background) {
                                    paymentsSubTab = "IN"
                                    selectedSection = 4
                                },
                                ChopdaHubActionItem("sales_return", "Sales Return", Icons.AutoMirrored.Filled.AssignmentReturn, amberTone.content, amberTone.background) {
                                    returnsSubTab = "CN"
                                    selectedSection = 2
                                },
                                ChopdaHubActionItem("credit_note", "Credit Note", Icons.AutoMirrored.Filled.ReceiptLong, amberTone.content, amberTone.background) {
                                    if (activeCompany.isExpired) onOpenSubscriptionModal() else onNavigateToCreateCreditNote()
                                },
                                ChopdaHubActionItem("delivery_challan", "Delivery Challan", Icons.Default.LocalShipping, cyanTone.content, cyanTone.background) {
                                    invoiceFilter = "CHALLANS"
                                    selectedSection = 0
                                },
                                ChopdaHubActionItem(
                                    id = "recurring_invoices",
                                    label = "Recurring Invoices",
                                    icon = Icons.Default.Repeat,
                                    iconTint = violetTone.content,
                                    iconBg = violetTone.background,
                                    badge = "Soon",
                                    badgeBg = IconVioletBg,
                                    badgeTint = IconVioletInk
                                ) {
                                    comingSoonFeature = "Recurring Invoices" to
                                        "Automated recurring invoice schedules, auto-numbering, and scheduled WhatsApp reminders are coming soon."
                                }
                            )
                        }

                        val purchaseActions = remember(
                            tealTone, roseTone, amberTone, indigoTone,
                            onNavigateToParties
                        ) {
                            listOf(
                                ChopdaHubActionItem("purchase_invoices", "Purchase Invoices", Icons.Default.ShoppingBag, tealTone.content, tealTone.background) {
                                    purchasesSubTab = "BILLS"
                                    selectedSection = 3
                                },
                                ChopdaHubActionItem("purchase_orders", "Purchase Orders", Icons.Default.Inventory2, tealTone.content, tealTone.background) {
                                    purchasesSubTab = "PO"
                                    selectedSection = 3
                                },
                                ChopdaHubActionItem("payment_out", "Payment Out", Icons.Default.ArrowUpward, roseTone.content, roseTone.background) {
                                    paymentsSubTab = "OUT"
                                    selectedSection = 4
                                },
                                ChopdaHubActionItem("purchase_return", "Purchase Return", Icons.AutoMirrored.Filled.Undo, amberTone.content, amberTone.background) {
                                    returnsSubTab = "DN"
                                    selectedSection = 2
                                },
                                ChopdaHubActionItem("debit_note", "Debit Note", Icons.Default.Description, amberTone.content, amberTone.background) {
                                    returnsSubTab = "DN"
                                    selectedSection = 2
                                },
                                ChopdaHubActionItem("vendors", "Vendors", Icons.Default.People, indigoTone.content, indigoTone.background) {
                                    onNavigateToParties()
                                }
                            )
                        }

                        val productsActions = remember(
                            tealTone, blueTone, amberTone, roseTone,
                            activeCompany.isExpired,
                            onOpenSubscriptionModal, onNavigateToProducts
                        ) {
                            listOf(
                                ChopdaHubActionItem("all_products", "All Products", Icons.Default.Inventory2, tealTone.content, tealTone.background) {
                                    onNavigateToProducts("ALL", false)
                                },
                                ChopdaHubActionItem("add_product", "Add Product", Icons.Default.AddBox, blueTone.content, blueTone.background) {
                                    if (activeCompany.isExpired) onOpenSubscriptionModal() else onNavigateToProducts("ALL", true)
                                },
                                ChopdaHubActionItem("low_stock", "Low Stock", Icons.Default.Warning, amberTone.content, amberTone.background) {
                                    onNavigateToProducts("LOW", false)
                                },
                                ChopdaHubActionItem("out_of_stock", "Out of Stock", Icons.Default.ShoppingBag, roseTone.content, roseTone.background) {
                                    onNavigateToProducts("OUT", false)
                                }
                            )
                        }

                        val growthActions = remember(
                            violetTone, blueTone, emeraldTone, amberTone,
                            onNavigateToReports, onNavigateToGstHub, onNavigateToCashAndBank, onNavigateToExpenses
                        ) {
                            listOf(
                                ChopdaHubActionItem("reports", "Reports", Icons.Default.BarChart, violetTone.content, violetTone.background) {
                                    onNavigateToReports()
                                },
                                ChopdaHubActionItem("gst_reports", "GST & Exports", Icons.Default.Assessment, blueTone.content, blueTone.background) {
                                    onNavigateToGstHub()
                                },
                                ChopdaHubActionItem("cash_and_bank", "Cash & Bank", Icons.Default.AccountBalance, emeraldTone.content, emeraldTone.background) {
                                    onNavigateToCashAndBank()
                                },
                                ChopdaHubActionItem("expenses", "Expenses", Icons.Default.Payments, amberTone.content, amberTone.background) {
                                    onNavigateToExpenses()
                                }
                            )
                        }

                        val moreToolsActions = remember(
                            blueTone, indigoTone, emeraldTone, violetTone,
                            activeCompany.isExpired,
                            onOpenSubscriptionModal, onNavigateToScanSlip, onNavigateToSettings
                        ) {
                            listOf(
                                ChopdaHubActionItem("storefront", "Storefront", Icons.Default.Storefront, blueTone.content, blueTone.background) {
                                    selectedSection = 5
                                },
                                ChopdaHubActionItem("ai_bill_scan", "AI Bill Scan", Icons.Default.DocumentScanner, indigoTone.content, indigoTone.background) {
                                    if (activeCompany.isExpired) onOpenSubscriptionModal() else onNavigateToScanSlip("sales_bill")
                                },
                                ChopdaHubActionItem("whatsapp_auto", "WhatsApp Auto", Icons.AutoMirrored.Filled.Chat, emeraldTone.content, emeraldTone.background) {
                                    onNavigateToSettings()
                                },
                                ChopdaHubActionItem(
                                    id = "campaigns",
                                    label = "Campaigns",
                                    icon = Icons.Default.Campaign,
                                    iconTint = violetTone.content,
                                    iconBg = violetTone.background,
                                    badge = "Soon",
                                    badgeBg = IconVioletBg,
                                    badgeTint = IconVioletInk
                                ) {
                                    comingSoonFeature = "Campaigns" to
                                        "Targeted WhatsApp broadcast offers, festival greeting templates, and follow-up campaigns are coming soon."
                                }
                            )
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(ChopdaCanvas)
                                .verticalScroll(rememberScrollState())
                                .padding(
                                    start = ChopdaLayoutTokens.ScreenPadding,
                                    end = ChopdaLayoutTokens.ScreenPadding,
                                    top = 12.dp,
                                    bottom = ChopdaLayoutTokens.FabListBottomPadding
                                ),
                            verticalArrangement = Arrangement.spacedBy(ChopdaLayoutTokens.CardGap)
                        ) {
                            ChopdaActionHubCard(
                                title = "Sales",
                                subtitle = salesSubtitle,
                                actions = salesActions
                            )

                            ChopdaActionHubCard(
                                title = "Purchase",
                                subtitle = purchaseSubtitle,
                                actions = purchaseActions
                            )

                            ChopdaActionHubCard(
                                title = "Products",
                                subtitle = "${productsActions.size} ${if (productsActions.size == 1) "action" else "actions"}",
                                actions = productsActions
                            )

                            ChopdaActionHubCard(
                                title = "Growth & Finance",
                                subtitle = "${growthActions.size} ${if (growthActions.size == 1) "tool" else "tools"}",
                                actions = growthActions
                            )

                            ChopdaActionHubCard(
                                title = "More Tools",
                                subtitle = if (sfPendingCount > 0) {
                                    "${CurrencyFormatter.formatIndianCount(sfPendingCount)} pending ${if (sfPendingCount == 1) "order" else "orders"}"
                                } else {
                                    "${moreToolsActions.size} ${if (moreToolsActions.size == 1) "tool" else "tools"}"
                                },
                                actions = moreToolsActions
                            )
                        }
                    }
                    0 -> {
                        // ─── TAB 0: INVOICES & DELIVERY CHALLANS ───
                        val activeInvoiceFilterCount = remember(
                            invoicePeriodPreset,
                            invoiceFy,
                            invoiceFilter,
                            invoiceFulfillmentFilter,
                            invoiceChannelFilter,
                            invoicePartyFilterId
                        ) {
                            var count = 0
                            if (invoicePeriodPreset != "ALL") count++
                            if (invoiceFy != defaultFy) count++
                            if (invoiceFilter != "ALL" && invoiceFilter != "CHALLANS") count++
                            if (invoiceFulfillmentFilter.isNotBlank()) count++
                            if (invoiceChannelFilter.isNotBlank()) count++
                            if (invoicePartyFilterId != null) count++
                            count
                        }
                        val selectedPartyLabel = remember(invoicePartyFilterId, localCustomerById, customerByServerContactId) {
                            resolveCustomerById(invoicePartyFilterId)?.name
                        }
                        Column(modifier = Modifier.fillMaxSize()) {
                            if (invoiceFilter != "CHALLANS") {
                                val stats = ordersStats
                                val activeLocalInvoices = remember(invoices) {
                                    invoices.filter {
                                        it.status.uppercase() !in setOf("VOID", "VOIDED", "CANCELLED", "CANCELED")
                                    }
                                }
                                val localPartialInvoices = remember(activeLocalInvoices) {
                                    activeLocalInvoices.filter {
                                        it.status.uppercase() in setOf("PARTIAL", "PARTIALLY_PAID")
                                    }
                                }
                                val localPendingInvoices = remember(activeLocalInvoices) {
                                    activeLocalInvoices.filter { it.status.uppercase() != "PAID" }
                                }
                                val totalCountVal = stats?.totalCount ?: hubSummary?.invoices?.count ?: activeLocalInvoices.size
                                val totalRevVal = stats?.totalRevenue ?: totalInvoiced
                                // Parity with Web Dashboard (InvoicesPage.jsx): pendingCount = payment_status != 'paid'
                                // and pendingAmount already includes unpaid + partial balances (never add partiallyPaidAmount).
                                val unpaidCountVal = stats?.pendingCount ?: localPendingInvoices.size
                                val unpaidAmtVal = stats?.pendingAmount ?: totalPending
                                val partialAmtVal = stats?.partiallyPaidAmount ?: localPartialInvoices.sumOf { it.balanceDue }
                                SalesInvoicesHeroBanner(
                                    totalSales = totalRevVal,
                                    totalInvoicesCount = totalCountVal,
                                    pendingAmount = unpaidAmtVal,
                                    partialAmount = partialAmtVal,
                                    unpaidCount = unpaidCountVal,
                                    onSelectPending = { invoiceFilter = "UNPAID" },
                                    onSelectPartial = { invoiceFilter = "PARTIAL" },
                                    modifier = Modifier.padding(
                                        start = ChopdaLayoutTokens.ScreenPadding,
                                        end = ChopdaLayoutTokens.ScreenPadding,
                                        top = 6.dp,
                                        bottom = 10.dp
                                    )
                                )
                            } else {
                                val chTone = resolveChopdaIconTone(ChopdaIconAccent.CYAN)
                                val chCount = hubSummary?.deliveryChallans?.count ?: serverChallans.size
                                val chTotal = hubSummary?.deliveryChallans?.totalAmount ?: 0.0
                                DocumentSectionHeroBanner(
                                    title = "Delivery Challans",
                                    totalAmount = chTotal,
                                    docCode = "CHALLAN",
                                    gradientStart = chTone.background,
                                    gradientEnd = BrandAccentSoft,
                                    borderColor = chTone.content.copy(alpha = 0.25f),
                                    accentInk = chTone.content,
                                    badgeColor = chTone.content,
                                    badgeIcon = Icons.Default.LocalShipping,
                                    pills = listOf(
                                        HeroBannerPill(
                                            text = "${CurrencyFormatter.formatIndianCount(chCount)} ${if (chCount == 1) "Challan" else "Challans"}",
                                            dotColor = chTone.content,
                                            bgColor = ChopdaSurface.copy(alpha = 0.94f),
                                            textColor = chTone.content
                                        )
                                    ),
                                    modifier = Modifier.padding(
                                        start = ChopdaLayoutTokens.ScreenPadding,
                                        end = ChopdaLayoutTokens.ScreenPadding,
                                        top = 6.dp,
                                        bottom = 10.dp
                                    )
                                )
                            }

                            // Compact Quick Filter Row + Global Filter Trigger Button (hide sales payment status pills in Challans view)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = ChopdaLayoutTokens.ScreenPadding, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                androidx.compose.foundation.lazy.LazyRow(
                                    modifier = Modifier.weight(1f),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    val challanCount = hubSummary?.deliveryChallans?.count ?: serverChallans.size
                                    val challanChipLabel = if (challanCount > 0) {
                                        "Challans (${CurrencyFormatter.formatIndianCount(challanCount)})"
                                    } else {
                                        "Challans"
                                    }
                                    val billChips = if (invoiceFilter == "CHALLANS") {
                                        listOf(
                                            "ALL" to "← All Bills",
                                            "CHALLANS" to challanChipLabel
                                        )
                                    } else {
                                        listOf(
                                            "ALL" to "All Bills",
                                            "PAID" to "Paid",
                                            "PARTIAL" to "Partial",
                                            "UNPAID" to "Unpaid",
                                            "CHALLANS" to challanChipLabel
                                        )
                                    }
                                    items(billChips, key = { it.first }) { (key, label) ->
                                        val isSelected = when (key) {
                                            "UNPAID" -> invoiceFilter == "UNPAID" || invoiceFilter == "PENDING"
                                            else -> invoiceFilter == key
                                        }
                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(if (isSelected) BrandAccentSoft else ChopdaSurface)
                                                .border(
                                                    1.dp,
                                                    if (isSelected) BrandPrimaryBlue else ChopdaBorder,
                                                    CircleShape
                                                )
                                                .clickable {
                                                    invoiceFilter = key
                                                }
                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isSelected) BrandPrimaryBlueInk else TextMuted,
                                                    fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                                                ),
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }
                                ChopdaFilterTriggerButton(
                                    activeCount = activeInvoiceFilterCount,
                                    onClick = {
                                        draftInvoiceFy = invoiceFy
                                        draftInvoicePeriodPreset = invoicePeriodPreset
                                        draftInvoicePaymentFilter = invoiceFilter
                                        draftInvoiceFulfillmentFilter = invoiceFulfillmentFilter
                                        draftInvoiceChannelFilter = invoiceChannelFilter
                                        draftInvoicePartyFilterId = invoicePartyFilterId
                                        draftPartySearchQuery = ""
                                        showInvoiceFilterSheet = true
                                    }
                                )
                            }

                            if (!selectedPartyLabel.isNullOrBlank() || invoicePeriodPreset != "ALL" || invoiceFulfillmentFilter.isNotBlank() || invoiceChannelFilter.isNotBlank()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState())
                                        .padding(horizontal = 16.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (invoicePeriodPreset != "ALL") {
                                        val pLabel = when (invoicePeriodPreset) {
                                            "THIS_MONTH" -> "Current Month"
                                            "LAST_MONTH" -> "Last Month"
                                            "FULL_FY" -> "FY $invoiceFy"
                                            else -> "$invoicePeriodPreset • FY $invoiceFy"
                                        }
                                        ActiveFilterTagPill(label = pLabel, onClear = { invoicePeriodPreset = "ALL" })
                                    }
                                    if (invoiceFulfillmentFilter.isNotBlank()) {
                                        ActiveFilterTagPill(
                                            label = invoiceFulfillmentFilter.replace("_", " ").replaceFirstChar { it.uppercase() },
                                            onClear = { invoiceFulfillmentFilter = "" }
                                        )
                                    }
                                    if (invoiceChannelFilter.isNotBlank()) {
                                        ActiveFilterTagPill(
                                            label = "Channel: ${invoiceChannelFilter.replaceFirstChar { it.uppercase() }}",
                                            onClear = { invoiceChannelFilter = "" }
                                        )
                                    }
                                    if (!selectedPartyLabel.isNullOrBlank()) {
                                        ActiveFilterTagPill(
                                            label = selectedPartyLabel,
                                            onClear = { invoicePartyFilterId = null }
                                        )
                                    }
                                }
                            }

                            if (showInvoiceFilterSheet) {
                                val sections = listOf(
                                    ChopdaFilterSection(
                                        id = "fy",
                                        title = "Financial Year",
                                        options = fyFilterOptions,
                                        selectedKey = draftInvoiceFy,
                                        onSelect = { draftInvoiceFy = it }
                                    ),
                                    ChopdaFilterSection(
                                        id = "period",
                                        title = "Period",
                                        options = listOf(
                                            ChopdaFilterOption("ALL", "All Time"),
                                            ChopdaFilterOption("THIS_MONTH", "Current Month"),
                                            ChopdaFilterOption("LAST_MONTH", "Last Month"),
                                            ChopdaFilterOption("Q1", "Q1 (Apr-Jun)"),
                                            ChopdaFilterOption("Q2", "Q2 (Jul-Sep)"),
                                            ChopdaFilterOption("Q3", "Q3 (Oct-Dec)"),
                                            ChopdaFilterOption("Q4", "Q4 (Jan-Mar)"),
                                            ChopdaFilterOption("FULL_FY", "Full FY")
                                        ),
                                        selectedKey = draftInvoicePeriodPreset,
                                        onSelect = { draftInvoicePeriodPreset = it }
                                    ),
                                    ChopdaFilterSection(
                                        id = "payment",
                                        title = "Payment Status",
                                        options = listOf(
                                            ChopdaFilterOption("ALL", "All Bills"),
                                            ChopdaFilterOption("PENDING", "Pending", ordersStats?.unpaidCount?.let { CurrencyFormatter.formatIndianCount(it) }),
                                            ChopdaFilterOption("PARTIAL", "Partial", ordersStats?.partiallyPaidCount?.let { CurrencyFormatter.formatIndianCount(it) }),
                                            ChopdaFilterOption("UNPAID", "Unpaid / Due", ordersStats?.pendingCount?.let { CurrencyFormatter.formatIndianCount(it) }),
                                            ChopdaFilterOption("PAID", "Paid in Full", ordersStats?.paidCount?.let { CurrencyFormatter.formatIndianCount(it) }),
                                            ChopdaFilterOption("CHALLANS", "Challans")
                                        ),
                                        selectedKey = draftInvoicePaymentFilter,
                                        onSelect = { draftInvoicePaymentFilter = it }
                                    ),
                                    ChopdaFilterSection(
                                        id = "fulfillment",
                                        title = "Fulfillment Status",
                                        options = listOf(
                                            ChopdaFilterOption("", strings.filterAll),
                                            ChopdaFilterOption("not_ready", "Not Ready"),
                                            ChopdaFilterOption("ready", "Ready"),
                                            ChopdaFilterOption("dispatched", "Dispatched"),
                                            ChopdaFilterOption("delivered", "Delivered")
                                        ),
                                        selectedKey = draftInvoiceFulfillmentFilter,
                                        onSelect = { draftInvoiceFulfillmentFilter = it }
                                    ),
                                    ChopdaFilterSection(
                                        id = "channel",
                                        title = "Channel / Source",
                                        options = listOf(
                                            ChopdaFilterOption("", "All Channels"),
                                            ChopdaFilterOption("manual", "Manual / Web"),
                                            ChopdaFilterOption("pos", "POS"),
                                            ChopdaFilterOption("storefront", "Storefront")
                                        ),
                                        selectedKey = draftInvoiceChannelFilter,
                                        onSelect = { draftInvoiceChannelFilter = it }
                                    )
                                )
                                ChopdaFilterSheet(
                                    title = "Filter Invoices",
                                    activeSummaryCount = listOf(
                                        draftInvoiceFy != defaultFy,
                                        draftInvoicePeriodPreset != "ALL",
                                        draftInvoicePaymentFilter != "ALL" && draftInvoicePaymentFilter != "CHALLANS",
                                        draftInvoiceFulfillmentFilter.isNotBlank(),
                                        draftInvoiceChannelFilter.isNotBlank(),
                                        draftInvoicePartyFilterId != null
                                    ).count { it },
                                    sections = sections,
                                    onResetAll = {
                                        draftInvoiceFy = defaultFy
                                        draftInvoicePeriodPreset = "ALL"
                                        draftInvoicePaymentFilter = "ALL"
                                        draftInvoiceFulfillmentFilter = ""
                                        draftInvoiceChannelFilter = ""
                                        draftInvoicePartyFilterId = null
                                        draftPartySearchQuery = ""
                                    },
                                    onApply = {
                                        invoiceFy = draftInvoiceFy
                                        invoicePeriodPreset = draftInvoicePeriodPreset
                                        invoiceFilter = draftInvoicePaymentFilter
                                        invoiceFulfillmentFilter = draftInvoiceFulfillmentFilter
                                        invoiceChannelFilter = draftInvoiceChannelFilter
                                        invoicePartyFilterId = draftInvoicePartyFilterId
                                        showInvoiceFilterSheet = false
                                    },
                                    onDismiss = { showInvoiceFilterSheet = false },
                                    extraContent = {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "PARTY / CUSTOMER",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        color = TextMuted,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 10.5.sp,
                                                        letterSpacing = 0.6.sp
                                                    )
                                                )
                                                if (draftInvoicePartyFilterId != null) {
                                                    Text(
                                                        text = "Clear",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            color = BrandPrimaryBlue,
                                                            fontWeight = FontWeight.Bold
                                                        ),
                                                        modifier = Modifier.clickable { draftInvoicePartyFilterId = null }
                                                    )
                                                }
                                            }
                                            OutlinedTextField(
                                                value = draftPartySearchQuery,
                                                onValueChange = { draftPartySearchQuery = it },
                                                placeholder = { Text("Search party, mobile or bill #...", fontSize = 12.5.sp) },
                                                singleLine = true,
                                                modifier = Modifier.fillMaxWidth(),
                                                shape = RoundedCornerShape(10.dp),
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedContainerColor = ElevatedSlate,
                                                    unfocusedContainerColor = ElevatedSlate,
                                                    focusedBorderColor = BrandPrimaryBlue,
                                                    unfocusedBorderColor = BorderStrokeDark,
                                                    focusedTextColor = TextPrimary,
                                                    unfocusedTextColor = TextPrimary
                                                )
                                            )
                                            val matchingParties = remember(customers, draftPartySearchQuery) {
                                                val pq = draftPartySearchQuery.trim()
                                                val synced = customers.filter { (it.serverContactId ?: 0L) > 0L }
                                                if (pq.isBlank()) synced.take(8)
                                                else synced.filter {
                                                    it.name.contains(pq, ignoreCase = true) || it.phone.contains(pq)
                                                }.take(8)
                                            }
                                            matchingParties.forEach { party ->
                                                val targetId = party.serverContactId?.takeIf { it > 0L } ?: return@forEach
                                                val isSel = draftInvoicePartyFilterId == targetId
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(9.dp))
                                                        .background(if (isSel) BrandAccentSoft else ElevatedSlate)
                                                        .border(
                                                            1.dp,
                                                            if (isSel) BrandPrimaryBlue else BorderStrokeDark,
                                                            RoundedCornerShape(9.dp)
                                                        )
                                                        .clickable {
                                                            draftInvoicePartyFilterId = if (isSel) null else targetId
                                                        }
                                                        .padding(horizontal = 10.dp, vertical = 7.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = party.name,
                                                        style = MaterialTheme.typography.bodySmall.copy(
                                                            color = if (isSel) BrandPrimaryBlue else TextPrimary,
                                                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium
                                                        ),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    if (isSel) {
                                                        Text("Selected", color = BrandPrimaryBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                    } else if (party.phone.isNotBlank()) {
                                                        Text(party.phone, color = TextMuted, fontSize = 11.sp)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                )
                            }

                            if (invoiceFilter == "CHALLANS") {
                                if (filteredChallans.isEmpty()) {
                                    Box(
                                        modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 16.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isLoadingChallansPage || !hasSettledSectionLoad || isSearchDebouncing) {
                                            CircularProgressIndicator(color = BrandPrimaryBlue)
                                        } else {
                                            BillingIllustratedEmptyCard(
                                                illustration = Res.drawable.illus_billing_invoices,
                                                title = "No delivery challans",
                                                subtitle = "Create a delivery challan and convert pending items into GST tax invoices",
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
                                    }
                                } else {
                                    BillingPaginationEffect(
                                        listState = challanListState,
                                        itemCount = filteredChallans.size,
                                        hasMore = challansHasMore,
                                        isLoading = isLoadingChallansPage || !hasSettledSectionLoad || isSearchDebouncing,
                                        resetKey = paginationResetToken,
                                        threshold = 6,
                                        onLoadMore = { sectionLoadMoreJob = coroutineScope.launch { loadSectionPage(reset = false) } }
                                    )
                                    LazyColumn(
                                        state = challanListState,
                                        modifier = Modifier.fillMaxWidth().weight(1f),
                                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 116.dp),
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
                                    if (isLoadingInvoicesPage || !hasSettledSectionLoad || isSearchDebouncing) {
                                        CircularProgressIndicator(color = BrandPrimaryBlue)
                                    } else {
                                        EmptyStateCard(
                                            title = if (searchQuery.isNotBlank()) "No invoices matching '$searchQuery'" else "No invoices created yet",
                                            subtitle = if (searchQuery.isNotBlank()) "Try searching by party name or invoice number" else "Generate GST-compliant tax invoices with automatic numbering and QR codes",
                                            icon = Icons.Default.Receipt,
                                            illustration = if (searchQuery.isNotBlank()) Res.drawable.illus_empty_search else Res.drawable.illus_empty_invoices,
                                            actionText = if (searchQuery.isBlank()) "+ Create First Invoice" else null,
                                            onActionClick = if (searchQuery.isBlank()) {
                                                {
                                                    if (activeCompany.isExpired) onOpenSubscriptionModal()
                                                    else onNavigateToCreateInvoice()
                                                }
                                            } else null
                                        )
                                    }
                                }
                            } else {
                                BillingPaginationEffect(
                                    listState = invoiceListState,
                                    itemCount = filteredInvoices.size,
                                    hasMore = invoicesHasMore,
                                    isLoading = isLoadingInvoicesPage || !hasSettledSectionLoad || isSearchDebouncing,
                                    resetKey = paginationResetToken,
                                    onLoadMore = { sectionLoadMoreJob = coroutineScope.launch { loadSectionPage(reset = false) } }
                                )
                                LazyColumn(
                                    state = invoiceListState,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    contentPadding = PaddingValues(
                                        start = ChopdaLayoutTokens.ScreenPadding,
                                        end = ChopdaLayoutTokens.ScreenPadding,
                                        top = 8.dp,
                                        bottom = 108.dp
                                    ),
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
                                            onViewPdf = {
                                                coroutineScope.launch {
                                                    val targetId = billingRepository.ensureOrderCachedInRoom(activeCompanyId, inv)
                                                    val srvId = inv.serverOrderId
                                                    if (srvId != null && srvId > 0L) {
                                                        val cleanNum = com.digitalchopda.shared.core.document.PdfCacheUtils.sanitizeFilename(inv.invoiceNumber)
                                                        val pdfPath = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                                                            billingRepository.downloadBackendInvoicePdf(srvId, "Invoice_${cleanNum}.pdf")
                                                        }
                                                        if (!pdfPath.isNullOrBlank()) {
                                                            onNavigateToPdfViewer(
                                                                pdfPath,
                                                                targetId,
                                                                inv.customerName.ifBlank { "Walk-in Customer" },
                                                                inv.customerPhone,
                                                                inv.invoiceNumber,
                                                                "invoice",
                                                                srvId
                                                            )
                                                        } else {
                                                            onNavigateToDocumentDetail("invoice", targetId)
                                                        }
                                                    } else {
                                                        onNavigateToDocumentDetail("invoice", targetId)
                                                    }
                                                }
                                            },
                                            onSharePdf = {
                                                coroutineScope.launch {
                                                    val targetId = billingRepository.ensureOrderCachedInRoom(activeCompanyId, inv)
                                                    val srvId = inv.serverOrderId
                                                    val pdfPath = if (srvId != null && srvId > 0L) {
                                                        val cleanNum = com.digitalchopda.shared.core.document.PdfCacheUtils.sanitizeFilename(inv.invoiceNumber)
                                                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                                                            billingRepository.downloadBackendInvoicePdf(srvId, "Invoice_${cleanNum}.pdf")
                                                        }
                                                    } else null
                                                    SmartWhatsAppDispatcher.dispatch(
                                                        container = container,
                                                        docType = "invoice",
                                                        localId = targetId,
                                                        serverId = srvId,
                                                        docNumber = inv.invoiceNumber,
                                                        partyName = inv.customerName.ifBlank { "Walk-in Customer" },
                                                        partyPhone = inv.customerPhone,
                                                        amount = inv.grandTotal,
                                                        firmName = activeCompany.firmName,
                                                        companyId = activeCompany.id,
                                                        pdfFilePath = pdfPath
                                                    )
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
                        val activeQuoteFilterCount = listOf(
                            quotationSubFilter != "ALL",
                            quotationStatusFilter.isNotBlank(),
                            invoicePeriodPreset != "ALL",
                            invoiceFy != defaultFy,
                            invoicePartyFilterId != null
                        ).count { it }
                        val quotePartyLabel = resolveCustomerById(invoicePartyFilterId)?.name
                        Column(modifier = Modifier.fillMaxSize()) {
                            val qTone = resolveChopdaIconTone(ChopdaIconAccent.INDIGO)
                            val qCount = hubSummary?.quotations?.count ?: quotations.size
                            val qTotal = hubSummary?.quotations?.totalAmount ?: quotations.sumOf { it.grandTotal }
                            val qOpenCount = quotations.count { it.status.uppercase() in setOf("OPEN", "DRAFT", "SENT", "PENDING") }
                            val qConvertedCount = quotations.count { it.status.uppercase() == "CONVERTED" }
                            DocumentSectionHeroBanner(
                                title = "Total Estimates",
                                totalAmount = qTotal,
                                docCode = "QUOTE",
                                gradientStart = qTone.background,
                                gradientEnd = BrandAccentSoft,
                                borderColor = qTone.content.copy(alpha = 0.25f),
                                accentInk = qTone.content,
                                badgeColor = qTone.content,
                                pills = buildList {
                                    add(
                                        HeroBannerPill(
                                            text = "${CurrencyFormatter.formatIndianCount(qCount)} ${if (qCount == 1) "Quote" else "Quotes"}",
                                            dotColor = qTone.content,
                                            bgColor = ChopdaSurface.copy(alpha = 0.94f),
                                            textColor = qTone.content
                                        )
                                    )
                                    if (qOpenCount > 0) {
                                        add(
                                            HeroBannerPill(
                                                text = "Open ${CurrencyFormatter.formatIndianCount(qOpenCount)}",
                                                bgColor = IconAmberBg.copy(alpha = 0.95f),
                                                textColor = IconAmberInk,
                                                onClick = { quotationStatusFilter = "open" }
                                            )
                                        )
                                    }
                                    if (qConvertedCount > 0) {
                                        add(
                                            HeroBannerPill(
                                                text = "Converted ${CurrencyFormatter.formatIndianCount(qConvertedCount)}",
                                                bgColor = IconEmeraldBg.copy(alpha = 0.95f),
                                                textColor = IconEmeraldInk,
                                                onClick = { quotationStatusFilter = "converted" }
                                            )
                                        )
                                    }
                                },
                                modifier = Modifier.padding(
                                    start = ChopdaLayoutTokens.ScreenPadding,
                                    end = ChopdaLayoutTokens.ScreenPadding,
                                    top = 6.dp,
                                    bottom = 10.dp
                                )
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                androidx.compose.foundation.lazy.LazyRow(
                                    modifier = Modifier.weight(1f),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    val quoteChips = listOf(
                                        "ALL" to strings.filterAll,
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
                                                .padding(horizontal = 11.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isSel) BrandPrimaryBlue else TextMuted
                                                ),
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }
                                ChopdaFilterTriggerButton(
                                    activeCount = activeQuoteFilterCount,
                                    onClick = {
                                        draftQuotationFilter = quotationSubFilter
                                        draftQuotationStatusFilter = quotationStatusFilter
                                        draftInvoiceFy = invoiceFy
                                        draftInvoicePeriodPreset = invoicePeriodPreset
                                        draftInvoicePartyFilterId = invoicePartyFilterId
                                        draftPartySearchQuery = ""
                                        showQuotationFilterSheet = true
                                    }
                                )
                            }

                            if (quotationStatusFilter.isNotBlank() || invoicePeriodPreset != "ALL" || !quotePartyLabel.isNullOrBlank()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState())
                                        .padding(horizontal = 16.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (invoicePeriodPreset != "ALL") {
                                        ActiveFilterTagPill(label = "$invoicePeriodPreset • FY $invoiceFy", onClear = { invoicePeriodPreset = "ALL" })
                                    }
                                    if (quotationStatusFilter.isNotBlank()) {
                                        ActiveFilterTagPill(label = quotationStatusFilter.replaceFirstChar { it.uppercase() }, onClear = { quotationStatusFilter = "" })
                                    }
                                    if (!quotePartyLabel.isNullOrBlank()) {
                                        ActiveFilterTagPill(label = quotePartyLabel, onClear = { invoicePartyFilterId = null })
                                    }
                                }
                            }

                            if (showQuotationFilterSheet) {
                                val draftCount = listOf(
                                    draftQuotationFilter != "ALL",
                                    draftQuotationStatusFilter.isNotBlank(),
                                    draftInvoicePeriodPreset != "ALL",
                                    draftInvoiceFy != defaultFy,
                                    draftInvoicePartyFilterId != null
                                ).count { it }
                                ChopdaFilterSheet(
                                    title = "Filter Quotations",
                                    activeSummaryCount = draftCount,
                                    sections = listOf(
                                        ChopdaFilterSection(
                                            id = "fy",
                                            title = "Financial Year",
                                            options = fyFilterOptions,
                                            selectedKey = draftInvoiceFy,
                                            onSelect = { draftInvoiceFy = it }
                                        ),
                                        ChopdaFilterSection(
                                            id = "period",
                                            title = "Period",
                                            options = listOf(
                                                ChopdaFilterOption("ALL", "All Time"),
                                                ChopdaFilterOption("THIS_MONTH", "Current Month"),
                                                ChopdaFilterOption("LAST_MONTH", "Last Month"),
                                                ChopdaFilterOption("Q1", "Q1 (Apr-Jun)"),
                                                ChopdaFilterOption("Q2", "Q2 (Jul-Sep)"),
                                                ChopdaFilterOption("Q3", "Q3 (Oct-Dec)"),
                                                ChopdaFilterOption("Q4", "Q4 (Jan-Mar)"),
                                                ChopdaFilterOption("FULL_FY", "Full FY")
                                            ),
                                            selectedKey = draftInvoicePeriodPreset,
                                            onSelect = { draftInvoicePeriodPreset = it }
                                        ),
                                        ChopdaFilterSection(
                                            id = "docType",
                                            title = "Document Type",
                                            options = listOf(
                                                ChopdaFilterOption("ALL", "All Documents"),
                                                ChopdaFilterOption("QUOTATION", "Estimates (EST)"),
                                                ChopdaFilterOption("PROFORMA", "Pro-Forma (PI)"),
                                                ChopdaFilterOption("PORTAL", "Portal Status")
                                            ),
                                            selectedKey = draftQuotationFilter,
                                            onSelect = { draftQuotationFilter = it }
                                        ),
                                        ChopdaFilterSection(
                                            id = "status",
                                            title = "Status",
                                            options = listOf(
                                                ChopdaFilterOption("", strings.filterAll),
                                                ChopdaFilterOption("open", "Open"),
                                                ChopdaFilterOption("draft", "Draft"),
                                                ChopdaFilterOption("sent", "Sent"),
                                                ChopdaFilterOption("accepted", "Accepted"),
                                                ChopdaFilterOption("expired", "Expired"),
                                                ChopdaFilterOption("converted", "Converted")
                                            ),
                                            selectedKey = draftQuotationStatusFilter,
                                            onSelect = { draftQuotationStatusFilter = it }
                                        )
                                    ),
                                    onResetAll = {
                                        draftQuotationFilter = "ALL"
                                        draftQuotationStatusFilter = ""
                                        draftInvoiceFy = defaultFy
                                        draftInvoicePeriodPreset = "ALL"
                                        draftInvoicePartyFilterId = null
                                        draftPartySearchQuery = ""
                                    },
                                    onApply = {
                                        quotationSubFilter = draftQuotationFilter
                                        quotationStatusFilter = draftQuotationStatusFilter
                                        invoiceFy = draftInvoiceFy
                                        invoicePeriodPreset = draftInvoicePeriodPreset
                                        invoicePartyFilterId = draftInvoicePartyFilterId
                                        showQuotationFilterSheet = false
                                    },
                                    onDismiss = { showQuotationFilterSheet = false },
                                    extraContent = {
                                        PartyFilterSectionContent(
                                            title = "PARTY / CUSTOMER",
                                            customers = customers,
                                            selectedPartyId = draftInvoicePartyFilterId,
                                            searchQuery = draftPartySearchQuery,
                                            onSearchChange = { draftPartySearchQuery = it },
                                            onSelectParty = { draftInvoicePartyFilterId = it }
                                        )
                                    }
                                )
                            }

                            if (displayedQuotes.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                        .padding(horizontal = 16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isLoadingQuotationsPage || !hasSettledSectionLoad || isSearchDebouncing) {
                                        CircularProgressIndicator(color = BrandPrimaryBlue)
                                    } else {
                                        EmptyStateCard(
                                            title = if (searchQuery.isNotBlank()) "No quotations matching '$searchQuery'" else if (quotationSubFilter != "ALL" || quotationStatusFilter.isNotBlank() || invoicePartyFilterId != null) "No matching quotations" else "No quotations yet",
                                            subtitle = if (searchQuery.isNotBlank()) "Try searching by party or quotation number" else "Send Estimates or Pro-Forma Invoices & convert to GST bills with 1 tap",
                                            icon = Icons.Default.Description,
                                            illustration = if (searchQuery.isNotBlank()) Res.drawable.illus_empty_search else Res.drawable.illus_billing_invoices,
                                            actionText = if (searchQuery.isBlank()) "+ Create Quotation / PI" else null,
                                            onActionClick = if (searchQuery.isBlank()) { { if (activeCompany.isExpired) onOpenSubscriptionModal() else onNavigateToCreateQuotation() } } else null
                                        )
                                    }
                                }
                            } else {
                                BillingPaginationEffect(
                                    listState = quoListState,
                                    itemCount = displayedQuotes.size,
                                    hasMore = quotationsHasMore,
                                    isLoading = isLoadingQuotationsPage || !hasSettledSectionLoad || isSearchDebouncing,
                                    resetKey = paginationResetToken,
                                    onLoadMore = { sectionLoadMoreJob = coroutineScope.launch { loadSectionPage(reset = false) } }
                                )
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
                            val isDnHero = returnsSubTab == "DN"
                            val retTone = resolveChopdaIconTone(if (isDnHero) ChopdaIconAccent.AMBER else ChopdaIconAccent.ROSE)
                            val cnHeroCount = effectiveCnCount
                            val cnHeroTotal = hubSummary?.creditNotes?.totalAmount ?: creditNotes.sumOf { it.totalAmount }
                            val dnHeroCount = hubSummary?.debitNotes?.count ?: serverDebitNotes.size
                            val dnHeroTotal = hubSummary?.debitNotes?.totalAmount ?: serverDebitNotes.sumOf { it.totalAmount }
                            DocumentSectionHeroBanner(
                                title = if (isDnHero) "Total Debit Notes" else "Total Sales Returns",
                                totalAmount = if (isDnHero) dnHeroTotal else cnHeroTotal,
                                docCode = if (isDnHero) "DEBIT" else "CREDIT",
                                gradientStart = retTone.background,
                                gradientEnd = if (ThemeManager.isDarkActive) Color(0xFF1E293B) else ChopdaSurface,
                                borderColor = retTone.content.copy(alpha = 0.25f),
                                accentInk = retTone.content,
                                badgeColor = retTone.content,
                                badgeIcon = Icons.AutoMirrored.Filled.AssignmentReturn,
                                pills = listOf(
                                    HeroBannerPill(
                                        text = if (isDnHero) {
                                            "${CurrencyFormatter.formatIndianCount(dnHeroCount)} ${if (dnHeroCount == 1) "Note" else "Notes"}"
                                        } else {
                                            "${CurrencyFormatter.formatIndianCount(cnHeroCount)} ${if (cnHeroCount == 1) "Return" else "Returns"}"
                                        },
                                        dotColor = retTone.content,
                                        bgColor = ChopdaSurface.copy(alpha = 0.94f),
                                        textColor = retTone.content
                                    )
                                ),
                                modifier = Modifier.padding(
                                    start = ChopdaLayoutTokens.ScreenPadding,
                                    end = ChopdaLayoutTokens.ScreenPadding,
                                    top = 6.dp,
                                    bottom = 10.dp
                                )
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    val cnLabelCount = CurrencyFormatter.formatIndianCount(effectiveCnCount)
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
                                        if (isLoadingDnPage || !hasSettledSectionLoad || isSearchDebouncing) {
                                            CircularProgressIndicator(color = BrandPrimaryBlue)
                                        } else {
                                            EmptyStateCard(
                                                title = "No debit notes issued",
                                                subtitle = "Issue supplier Debit Notes for damaged cargo or purchase returns",
                                                icon = Icons.AutoMirrored.Filled.AssignmentReturn,
                                                illustration = Res.drawable.illus_kpi_payables,
                                                actionText = if (purchaseRepository != null) "+ Issue Debit Note" else null,
                                                onActionClick = if (purchaseRepository != null) { { if (activeCompany.isExpired) onOpenSubscriptionModal() else showCreateDebitNoteDialog = true } } else null
                                            )
                                        }
                                    }
                                } else {
                                    BillingPaginationEffect(
                                        listState = dnListState,
                                        itemCount = filteredDns.size,
                                        hasMore = dnHasMore,
                                        isLoading = isLoadingDnPage || !hasSettledSectionLoad || isSearchDebouncing,
                                        resetKey = paginationResetToken,
                                        onLoadMore = { sectionLoadMoreJob = coroutineScope.launch { loadSectionPage(reset = false) } }
                                    )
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
                                                                val dnSupPhone = resolveCustomerById(dn.supplierId)?.phone.orEmpty()
                                                                onNavigateToPdfViewer(
                                                                    pdfPath,
                                                                    dn.id,
                                                                    dn.supplierName ?: "Supplier",
                                                                    dnSupPhone,
                                                                    dn.debitNoteNumber,
                                                                    "debit_note",
                                                                    dn.id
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
                                    if (isLoadingCreditNotesPage || !hasSettledSectionLoad || isSearchDebouncing) {
                                        CircularProgressIndicator(color = BrandPrimaryBlue)
                                    } else {
                                        BillingIllustratedEmptyCard(
                                            illustration = Res.drawable.illus_billing_invoices,
                                            title = if (searchQuery.isNotBlank()) "No sales returns matching '$searchQuery'" else "No sales returns recorded yet",
                                            subtitle = if (searchQuery.isNotBlank()) "Try checking the party name or reason" else "Record returned goods and issue GST credit notes with automatic ledger adjustments",
                                            actionText = if (searchQuery.isBlank()) "+ New Sales Return" else null,
                                            onActionClick = if (searchQuery.isBlank()) { { if (activeCompany.isExpired) onOpenSubscriptionModal() else onNavigateToCreateCreditNote() } } else null
                                        )
                                    }
                                }
                            } else {
                                BillingPaginationEffect(
                                    listState = cnListState,
                                    itemCount = filteredCreditNotes.size,
                                    hasMore = creditNotesHasMore,
                                    isLoading = isLoadingCreditNotesPage || !hasSettledSectionLoad || isSearchDebouncing,
                                    resetKey = paginationResetToken,
                                    onLoadMore = { sectionLoadMoreJob = coroutineScope.launch { loadSectionPage(reset = false) } }
                                )
                                LazyColumn(
                                    state = cnListState,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 116.dp),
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
                        val activePurchaseFilterCount = listOf(
                            purchasesSubTab != "BILLS",
                            purchasePaymentFilter.isNotBlank(),
                            invoicePeriodPreset != "ALL",
                            invoiceFy != defaultFy,
                            invoicePartyFilterId != null
                        ).count { it }
                        val purPartyLabel = resolveCustomerById(invoicePartyFilterId)?.name
                        Column(modifier = Modifier.fillMaxSize()) {
                            val isPoHero = purchasesSubTab == "PO"
                            val purTone = resolveChopdaIconTone(ChopdaIconAccent.TEAL)
                            val purHeroCount = hubSummary?.purchases?.count ?: purchases.size
                            val purHeroTotal = hubSummary?.purchases?.totalAmount ?: purchases.sumOf { it.grandTotal }
                            val purHeroDue = hubSummary?.purchases?.dueAmount ?: purchases.filter { !it.paymentStatus.equals("paid", ignoreCase = true) }.sumOf { it.grandTotal }
                            val poHeroCount = hubSummary?.purchaseOrders?.count ?: serverPurchaseOrders.size
                            val poHeroTotal = hubSummary?.purchaseOrders?.totalAmount ?: serverPurchaseOrders.sumOf { it.totalAmount }
                            DocumentSectionHeroBanner(
                                title = if (isPoHero) "Purchase Orders" else "Total Purchases",
                                totalAmount = if (isPoHero) poHeroTotal else purHeroTotal,
                                docCode = if (isPoHero) "ORDER" else "PURCHASE",
                                gradientStart = purTone.background,
                                gradientEnd = BrandAccentSoft,
                                borderColor = purTone.content.copy(alpha = 0.25f),
                                accentInk = purTone.content,
                                badgeColor = if (isPoHero) purTone.content else EmeraldJama,
                                badgeIcon = if (isPoHero) Icons.Default.Inventory2 else Icons.Default.Check,
                                pills = buildList {
                                    add(
                                        HeroBannerPill(
                                            text = if (isPoHero) {
                                                "${CurrencyFormatter.formatIndianCount(poHeroCount)} ${if (poHeroCount == 1) "Order" else "Orders"}"
                                            } else {
                                                "${CurrencyFormatter.formatIndianCount(purHeroCount)} ${if (purHeroCount == 1) "Bill" else "Bills"}"
                                            },
                                            dotColor = purTone.content,
                                            bgColor = ChopdaSurface.copy(alpha = 0.94f),
                                            textColor = purTone.content
                                        )
                                    )
                                    if (!isPoHero && purHeroDue > 0.0) {
                                        add(
                                            HeroBannerPill(
                                                text = "Unpaid ${CurrencyFormatter.formatCompactINR(purHeroDue)}",
                                                bgColor = IconRoseBg.copy(alpha = 0.95f),
                                                textColor = IconRoseInk,
                                                onClick = { purchasePaymentFilter = "unpaid" }
                                            )
                                        )
                                    }
                                },
                                modifier = Modifier.padding(
                                    start = ChopdaLayoutTokens.ScreenPadding,
                                    end = ChopdaLayoutTokens.ScreenPadding,
                                    top = 6.dp,
                                    bottom = 10.dp
                                )
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    val purLabelCount = CurrencyFormatter.formatIndianCount(hubSummary?.purchases?.count ?: purchases.size)
                                    val poLabelCount = CurrencyFormatter.formatIndianCount(hubSummary?.purchaseOrders?.count ?: serverPurchaseOrders.size)
                                    listOf("BILLS" to "Bills ($purLabelCount)", "PO" to "Orders ($poLabelCount)").forEach { (key, label) ->
                                        val isSel = purchasesSubTab == key
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(if (isSel) BrandAccentSoft else ElevatedSlate)
                                                .border(1.dp, if (isSel) BrandPrimaryBlue else BorderStrokeDark, RoundedCornerShape(16.dp))
                                                .clickable {
                                                    purchasesSubTab = key
                                                }
                                                .padding(horizontal = 11.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isSel) BrandPrimaryBlue else TextMuted
                                                ),
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }
                                ChopdaFilterTriggerButton(
                                    activeCount = activePurchaseFilterCount,
                                    onClick = {
                                        draftPurchaseSubTab = purchasesSubTab
                                        draftPurchasePaymentFilter = purchasePaymentFilter
                                        draftInvoiceFy = invoiceFy
                                        draftInvoicePeriodPreset = invoicePeriodPreset
                                        draftInvoicePartyFilterId = invoicePartyFilterId
                                        draftPartySearchQuery = ""
                                        showPurchaseFilterSheet = true
                                    }
                                )
                            }

                            if (purchasePaymentFilter.isNotBlank() || invoicePeriodPreset != "ALL" || !purPartyLabel.isNullOrBlank()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState())
                                        .padding(horizontal = 16.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (invoicePeriodPreset != "ALL") {
                                        ActiveFilterTagPill(label = "$invoicePeriodPreset • FY $invoiceFy", onClear = { invoicePeriodPreset = "ALL" })
                                    }
                                    if (purchasePaymentFilter.isNotBlank()) {
                                        ActiveFilterTagPill(label = purchasePaymentFilter.replace("_", " ").replaceFirstChar { it.uppercase() }, onClear = { purchasePaymentFilter = "" })
                                    }
                                    if (!purPartyLabel.isNullOrBlank()) {
                                        ActiveFilterTagPill(label = purPartyLabel, onClear = { invoicePartyFilterId = null })
                                    }
                                }
                            }

                            if (showPurchaseFilterSheet) {
                                val purLabelCount = CurrencyFormatter.formatIndianCount(hubSummary?.purchases?.count ?: purchases.size)
                                val poLabelCount = CurrencyFormatter.formatIndianCount(hubSummary?.purchaseOrders?.count ?: serverPurchaseOrders.size)
                                val draftCount = listOf(
                                    draftPurchaseSubTab != "BILLS",
                                    draftPurchasePaymentFilter.isNotBlank(),
                                    draftInvoicePeriodPreset != "ALL",
                                    draftInvoiceFy != defaultFy,
                                    draftInvoicePartyFilterId != null
                                ).count { it }
                                ChopdaFilterSheet(
                                    title = "Filter Purchases",
                                    activeSummaryCount = draftCount,
                                    sections = listOf(
                                        ChopdaFilterSection(
                                            id = "fy",
                                            title = "Financial Year",
                                            options = fyFilterOptions,
                                            selectedKey = draftInvoiceFy,
                                            onSelect = { draftInvoiceFy = it }
                                        ),
                                        ChopdaFilterSection(
                                            id = "period",
                                            title = "Period",
                                            options = listOf(
                                                ChopdaFilterOption("ALL", "All Time"),
                                                ChopdaFilterOption("THIS_MONTH", "Current Month"),
                                                ChopdaFilterOption("LAST_MONTH", "Last Month"),
                                                ChopdaFilterOption("Q1", "Q1 (Apr-Jun)"),
                                                ChopdaFilterOption("Q2", "Q2 (Jul-Sep)"),
                                                ChopdaFilterOption("Q3", "Q3 (Oct-Dec)"),
                                                ChopdaFilterOption("Q4", "Q4 (Jan-Mar)"),
                                                ChopdaFilterOption("FULL_FY", "Full FY")
                                            ),
                                            selectedKey = draftInvoicePeriodPreset,
                                            onSelect = { draftInvoicePeriodPreset = it }
                                        ),
                                        ChopdaFilterSection(
                                            id = "purchaseType",
                                            title = "Document Type",
                                            options = listOf(
                                                ChopdaFilterOption("BILLS", "Purchase Bills", purLabelCount),
                                                ChopdaFilterOption("PO", "Purchase Orders (PO)", poLabelCount)
                                            ),
                                            selectedKey = draftPurchaseSubTab,
                                            onSelect = { draftPurchaseSubTab = it }
                                        ),
                                        ChopdaFilterSection(
                                            id = "paymentStatus",
                                            title = "Payment Status",
                                            options = listOf(
                                                ChopdaFilterOption("", strings.filterAll),
                                                ChopdaFilterOption("unpaid", "Unpaid"),
                                                ChopdaFilterOption("partially_paid", "Partial"),
                                                ChopdaFilterOption("paid", "Paid")
                                            ),
                                            selectedKey = draftPurchasePaymentFilter,
                                            onSelect = { draftPurchasePaymentFilter = it }
                                        )
                                    ),
                                    onResetAll = {
                                        draftPurchaseSubTab = "BILLS"
                                        draftPurchasePaymentFilter = ""
                                        draftInvoiceFy = defaultFy
                                        draftInvoicePeriodPreset = "ALL"
                                        draftInvoicePartyFilterId = null
                                        draftPartySearchQuery = ""
                                    },
                                    onApply = {
                                        purchasesSubTab = draftPurchaseSubTab
                                        purchasePaymentFilter = draftPurchasePaymentFilter
                                        invoiceFy = draftInvoiceFy
                                        invoicePeriodPreset = draftInvoicePeriodPreset
                                        invoicePartyFilterId = draftInvoicePartyFilterId
                                        showPurchaseFilterSheet = false
                                    },
                                    onDismiss = { showPurchaseFilterSheet = false },
                                    extraContent = {
                                        PartyFilterSectionContent(
                                            title = "SUPPLIER / VENDOR",
                                            customers = customers,
                                            selectedPartyId = draftInvoicePartyFilterId,
                                            searchQuery = draftPartySearchQuery,
                                            onSearchChange = { draftPartySearchQuery = it },
                                            onSelectParty = { draftInvoicePartyFilterId = it }
                                        )
                                    }
                                )
                            }
                            if (purchasesSubTab == "PO") {
                                if (filteredPos.isEmpty()) {
                                    Box(
                                        modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 16.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isLoadingPoPage || !hasSettledSectionLoad || isSearchDebouncing) {
                                            CircularProgressIndicator(color = BrandPrimaryBlue)
                                        } else {
                                            BillingIllustratedEmptyCard(
                                                illustration = Res.drawable.illus_billing_invoices,
                                                title = "No purchase orders",
                                                subtitle = "Create POs and receive partial or full GRN shipments directly into stock",
                                                actionText = if (purchaseRepository != null) "+ Create Purchase Order" else null,
                                                onActionClick = if (purchaseRepository != null) { { if (activeCompany.isExpired) onOpenSubscriptionModal() else showCreatePoDialog = true } } else null
                                            )
                                        }
                                    }
                                } else {
                                    BillingPaginationEffect(
                                        listState = poListState,
                                        itemCount = filteredPos.size,
                                        hasMore = poHasMore,
                                        isLoading = isLoadingPoPage || !hasSettledSectionLoad || isSearchDebouncing,
                                        resetKey = paginationResetToken,
                                        onLoadMore = { sectionLoadMoreJob = coroutineScope.launch { loadSectionPage(reset = false) } }
                                    )
                                    LazyColumn(
                                        state = poListState,
                                        modifier = Modifier.fillMaxWidth().weight(1f),
                                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 116.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        items(filteredPos, key = { it.id }, contentType = { "purchase_order" }) { po ->
                                            PurchaseOrderCard(
                                                po = po,
                                                onReceiveGrnClick = {
                                                    if (activeCompany.isExpired) onOpenSubscriptionModal() else poToReceiveGrn = po
                                                },
                                                onUpdateStatusClick = { nextStatus ->
                                                    if (activeCompany.isExpired) {
                                                        onOpenSubscriptionModal()
                                                    } else {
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
                                                    }
                                                },
                                                onDeleteClick = {
                                                    if (activeCompany.isExpired) onOpenSubscriptionModal() else poToDelete = po
                                                },
                                                onViewPdfClick = if (purchaseRepository != null) {
                                                    {
                                                        coroutineScope.launch {
                                                            val cleanNum = com.digitalchopda.shared.core.document.PdfCacheUtils.sanitizeFilename(po.orderNumber)
                                                            val pdfPath = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                                                                purchaseRepository.downloadPurchaseOrderPdf(po.id, "PO_${cleanNum}.pdf")
                                                            }
                                                            if (!pdfPath.isNullOrBlank()) {
                                                                val poSupPhone = resolveCustomerById(po.supplierId)?.phone.orEmpty()
                                                                onNavigateToPdfViewer(
                                                                    pdfPath,
                                                                    po.id,
                                                                    po.supplierName ?: "Supplier",
                                                                    poSupPhone,
                                                                    po.orderNumber,
                                                                    "purchase_order",
                                                                    po.id
                                                                )
                                                            } else {
                                                                container.feedbackDriver.showToast("Could not load PO PDF", isError = true)
                                                            }
                                                        }
                                                    }
                                                } else null
                                            )
                                        }
                                        if (isLoadingPoPage) {
                                            item(key = "po_loader") { BillingLoadMoreFooter() }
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
                                    if (isLoadingPurchasesPage || !hasSettledSectionLoad || isSearchDebouncing) {
                                        CircularProgressIndicator(color = BrandPrimaryBlue)
                                    } else {
                                        EmptyStateCard(
                                            title = if (searchQuery.isNotBlank()) "No purchases matching '$searchQuery'" else "No purchase bills recorded yet",
                                            subtitle = if (searchQuery.isNotBlank()) "Try checking the bill number or notes" else "Record inward cargo and vendor bills with automatic inventory stock addition",
                                            icon = Icons.Default.ShoppingBag,
                                            illustration = if (searchQuery.isNotBlank()) Res.drawable.illus_empty_search else Res.drawable.illus_kpi_payables,
                                            actionText = if (searchQuery.isBlank() && purchaseRepository != null) "+ Record Purchase Bill" else null,
                                            onActionClick = if (searchQuery.isBlank() && purchaseRepository != null) { { if (activeCompany.isExpired) onOpenSubscriptionModal() else onNavigateToRecordPurchase() } } else null
                                        )
                                    }
                                }
                            } else {
                                val customerMap = remember(customers) { customers.associateBy { it.id } }
                                BillingPaginationEffect(
                                    listState = purListState,
                                    itemCount = filteredPurchases.size,
                                    hasMore = purchasesHasMore,
                                    isLoading = isLoadingPurchasesPage || !hasSettledSectionLoad || isSearchDebouncing,
                                    resetKey = paginationResetToken,
                                    onLoadMore = { sectionLoadMoreJob = coroutineScope.launch { loadSectionPage(reset = false) } }
                                )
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
                                                    if (activeCompany.isExpired) onOpenSubscriptionModal()
                                                    else coroutineScope.launch {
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
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                                shape = CircleShape,
                                color = ChopdaSurfaceVariant,
                                border = androidx.compose.foundation.BorderStroke(1.dp, ChopdaBorderSubtle)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    val payInTabCount = CurrencyFormatter.formatIndianCount(hubSummary?.paymentsIn?.count ?: receivedPayments.size)
                                    val payOutTabCount = CurrencyFormatter.formatIndianCount(hubSummary?.paymentsOut?.count ?: paymentsOut.size)
                                    listOf(
                                        "IN" to "Payments In ($payInTabCount)",
                                        "OUT" to "Payments Out ($payOutTabCount)"
                                    ).forEach { (key, label) ->
                                        val isSel = paymentsSubTab == key
                                        val selBg = if (key == "OUT") BentoRoseTint else BentoEmeraldTint
                                        val selBorder = if (key == "OUT") BentoRoseCircle else BentoEmeraldCircle
                                        val selInk = if (key == "OUT") RubyUdharInk else EmeraldJamaInk
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(CircleShape)
                                                .background(if (isSel) selBg else Color.Transparent)
                                                .then(if (isSel) Modifier.border(1.dp, selBorder, CircleShape) else Modifier)
                                                .clickable { paymentsSubTab = key }
                                                .padding(vertical = 9.dp, horizontal = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = label,
                                                color = if (isSel) selInk else TextMuted,
                                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                                fontSize = 12.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                style = androidx.compose.ui.text.TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                                            )
                                        }
                                    }
                                }
                            }

                            val summaryMetric = if (isOutTab) hubSummary?.paymentsOut else hubSummary?.paymentsIn
                            val totalCollected = summaryMetric?.totalAmount ?: remember(activePaymentsSource) { activePaymentsSource.sumOf { it.amount } }
                            val totalPayCount = summaryMetric?.count ?: activePaymentsSource.size
                            val cashCount = summaryMetric?.cashCount ?: remember(activePaymentsSource) { activePaymentsSource.count { it.paymentMode.equals("cash", ignoreCase = true) } }
                            val upiCount = summaryMetric?.upiCount ?: remember(activePaymentsSource) { activePaymentsSource.count { it.paymentMode.equals("upi", ignoreCase = true) } }
                            val bankCount = summaryMetric?.bankCount ?: remember(activePaymentsSource) { activePaymentsSource.count { it.paymentMode.uppercase() in BANK_PAYMENT_MODES } }
                            val chequeCount = remember(activePaymentsSource) { activePaymentsSource.count { it.paymentMode.uppercase() in setOf("CHEQUE", "CHECK") } }

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(16.dp),
                                color = ChopdaSurface,
                                border = androidx.compose.foundation.BorderStroke(1.dp, ChopdaBorder)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = if (isOutTab) "TOTAL PAID OUT" else "TOTAL COLLECTED",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = TextSubtle,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    letterSpacing = 0.5.sp
                                                )
                                            )
                                            Text(
                                                text = CurrencyFormatter.formatCompactINR(totalCollected),
                                                style = MaterialTheme.typography.headlineSmall.copy(
                                                    color = if (isOutTab) RubyUdharInk else EmeraldJamaInk,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 22.sp,
                                                    fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                                                )
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(if (isOutTab) BentoRoseTint else BentoEmeraldTint),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = if (isOutTab) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                                                contentDescription = null,
                                                tint = if (isOutTab) RubyUdharInk else EmeraldJamaInk,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        listOf(
                                            Triple("Cash", cashCount, BentoEmeraldTint to EmeraldJamaInk),
                                            Triple("UPI", upiCount, BentoBlueTint to BrandPrimaryBlueInk),
                                            Triple("Bank", bankCount, ChopdaSurfaceVariant to TextMuted)
                                        ).forEach { (modeLabel, modeCount, colors) ->
                                            val (bg, ink) = colors
                                            Box(
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .background(bg)
                                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                                            ) {
                                                Text(
                                                    text = "$modeLabel ${CurrencyFormatter.formatIndianCount(modeCount)}",
                                                    color = ink,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    style = androidx.compose.ui.text.TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                                                )
                                            }
                                        }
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
                                            text = "⏳ ${portalSubmissions.size} Pending Portal Payment ${if (portalSubmissions.size == 1) "Claim" else "Claims"}",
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
                                                                    loadSectionPage(reset = true)
                                                                    container.feedbackDriver.showToast("Submission rejected")
                                                                } else {
                                                                    container.feedbackDriver.showToast(
                                                                        com.digitalchopda.shared.util.humanizeUserError(
                                                                            res.exceptionOrNull()?.message,
                                                                            "Could not reject submission. Please try again."
                                                                        ),
                                                                        isError = true
                                                                    )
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
                                                                    loadSectionPage(reset = true)
                                                                    container.feedbackDriver.showToast("Payment approved & synced!")
                                                                } else {
                                                                    container.feedbackDriver.showToast(
                                                                        com.digitalchopda.shared.util.humanizeUserError(
                                                                            res.exceptionOrNull()?.message,
                                                                            "Could not approve payment. Please try again."
                                                                        ),
                                                                        isError = true
                                                                    )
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

                            val activePaymentFilterCount = listOf(
                                paymentModeFilter != "ALL",
                                invoicePeriodPreset != "ALL",
                                invoiceFy != defaultFy,
                                invoicePartyFilterId != null
                            ).count { it }
                            val payPartyLabel = resolveCustomerById(invoicePartyFilterId)?.name
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                androidx.compose.foundation.lazy.LazyRow(
                                    modifier = Modifier.weight(1f),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    val modeChips = listOf(
                                        "ALL" to strings.filterAll,
                                        "CASH" to "Cash",
                                        "UPI" to "UPI",
                                        "BANK" to "Bank",
                                        "CHEQUE" to "Cheque"
                                    )
                                    items(modeChips, key = { it.first }) { (key, label) ->
                                        val isSel = paymentModeFilter == key
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(if (isSel) BrandAccentSoft else ElevatedSlate)
                                                .border(1.dp, if (isSel) BrandPrimaryBlue else BorderStrokeDark, RoundedCornerShape(16.dp))
                                                .clickable { paymentModeFilter = key }
                                                .padding(horizontal = 11.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isSel) BrandPrimaryBlue else TextMuted
                                                ),
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }
                                ChopdaFilterTriggerButton(
                                    activeCount = activePaymentFilterCount,
                                    onClick = {
                                        draftPaymentSubTab = paymentsSubTab
                                        draftPaymentModeFilter = paymentModeFilter
                                        draftInvoiceFy = invoiceFy
                                        draftInvoicePeriodPreset = invoicePeriodPreset
                                        draftInvoicePartyFilterId = invoicePartyFilterId
                                        draftPartySearchQuery = ""
                                        showPaymentFilterSheet = true
                                    }
                                )
                            }

                            if (invoicePeriodPreset != "ALL" || !payPartyLabel.isNullOrBlank()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState())
                                        .padding(horizontal = 16.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (invoicePeriodPreset != "ALL") {
                                        ActiveFilterTagPill(label = "$invoicePeriodPreset • FY $invoiceFy", onClear = { invoicePeriodPreset = "ALL" })
                                    }
                                    if (!payPartyLabel.isNullOrBlank()) {
                                        ActiveFilterTagPill(label = payPartyLabel, onClear = { invoicePartyFilterId = null })
                                    }
                                }
                            }

                            if (showPaymentFilterSheet) {
                                val draftCount = listOf(
                                    draftPaymentModeFilter != "ALL",
                                    draftInvoicePeriodPreset != "ALL",
                                    draftInvoiceFy != defaultFy,
                                    draftInvoicePartyFilterId != null
                                ).count { it }
                                ChopdaFilterSheet(
                                    title = "Filter Payments",
                                    activeSummaryCount = draftCount,
                                    sections = listOf(
                                        ChopdaFilterSection(
                                            id = "fy",
                                            title = "Financial Year",
                                            options = fyFilterOptions,
                                            selectedKey = draftInvoiceFy,
                                            onSelect = { draftInvoiceFy = it }
                                        ),
                                        ChopdaFilterSection(
                                            id = "period",
                                            title = "Period",
                                            options = listOf(
                                                ChopdaFilterOption("ALL", "All Time"),
                                                ChopdaFilterOption("THIS_MONTH", "Current Month"),
                                                ChopdaFilterOption("LAST_MONTH", "Last Month"),
                                                ChopdaFilterOption("Q1", "Q1 (Apr-Jun)"),
                                                ChopdaFilterOption("Q2", "Q2 (Jul-Sep)"),
                                                ChopdaFilterOption("Q3", "Q3 (Oct-Dec)"),
                                                ChopdaFilterOption("Q4", "Q4 (Jan-Mar)"),
                                                ChopdaFilterOption("FULL_FY", "Full FY")
                                            ),
                                            selectedKey = draftInvoicePeriodPreset,
                                            onSelect = { draftInvoicePeriodPreset = it }
                                        ),
                                        ChopdaFilterSection(
                                            id = "direction",
                                            title = "Direction",
                                            options = listOf(
                                                ChopdaFilterOption("IN", "Payments In"),
                                                ChopdaFilterOption("OUT", "Payments Out")
                                            ),
                                            selectedKey = draftPaymentSubTab,
                                            onSelect = { draftPaymentSubTab = it }
                                        ),
                                        ChopdaFilterSection(
                                            id = "mode",
                                            title = "Payment Mode",
                                            options = listOf(
                                                ChopdaFilterOption("ALL", "All Modes", CurrencyFormatter.formatIndianCount(totalPayCount)),
                                                ChopdaFilterOption("CASH", "Cash", CurrencyFormatter.formatIndianCount(cashCount)),
                                                ChopdaFilterOption("UPI", "UPI", CurrencyFormatter.formatIndianCount(upiCount)),
                                                ChopdaFilterOption("BANK", "Bank Transfer", CurrencyFormatter.formatIndianCount(bankCount)),
                                                ChopdaFilterOption("CHEQUE", "Cheque", CurrencyFormatter.formatIndianCount(chequeCount))
                                            ),
                                            selectedKey = draftPaymentModeFilter,
                                            onSelect = { draftPaymentModeFilter = it }
                                        )
                                    ),
                                    onResetAll = {
                                        draftPaymentSubTab = paymentsSubTab
                                        draftPaymentModeFilter = "ALL"
                                        draftInvoiceFy = defaultFy
                                        draftInvoicePeriodPreset = "ALL"
                                        draftInvoicePartyFilterId = null
                                        draftPartySearchQuery = ""
                                    },
                                    onApply = {
                                        paymentsSubTab = draftPaymentSubTab
                                        paymentModeFilter = draftPaymentModeFilter
                                        invoiceFy = draftInvoiceFy
                                        invoicePeriodPreset = draftInvoicePeriodPreset
                                        invoicePartyFilterId = draftInvoicePartyFilterId
                                        showPaymentFilterSheet = false
                                    },
                                    onDismiss = { showPaymentFilterSheet = false },
                                    extraContent = {
                                        PartyFilterSectionContent(
                                            title = if (draftPaymentSubTab == "OUT") "SUPPLIER / VENDOR" else "PARTY / CUSTOMER",
                                            customers = customers,
                                            selectedPartyId = draftInvoicePartyFilterId,
                                            searchQuery = draftPartySearchQuery,
                                            onSearchChange = { draftPartySearchQuery = it },
                                            onSelectParty = { draftInvoicePartyFilterId = it }
                                        )
                                    }
                                )
                            }

                            if (filteredPayments.isEmpty()) {
                                Box(
                                    modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isLoadingPaymentsPage || !hasSettledSectionLoad || isSearchDebouncing) {
                                        CircularProgressIndicator(color = BrandPrimaryBlue)
                                    } else {
                                        val hasPaymentFilter = searchQuery.isNotBlank() ||
                                            paymentModeFilter != "ALL" ||
                                            invoicePeriodPreset != "ALL" ||
                                            invoicePartyFilterId != null
                                        BillingIllustratedEmptyCard(
                                            illustration = if (isOutTab) Res.drawable.illus_kpi_payables else Res.drawable.illus_kpi_collected,
                                            title = when {
                                                hasPaymentFilter -> "No matching receipts found"
                                                isOutTab -> "No payments out yet"
                                                else -> "No payments received yet"
                                            },
                                            subtitle = when {
                                                hasPaymentFilter -> "Try clearing search or changing the payment mode filter."
                                                isOutTab -> "Record supplier payouts to track settled bills and khata balance."
                                                else -> "Record incoming cash, UPI, or bank collections against invoices."
                                            },
                                            actionText = if (!hasPaymentFilter) {
                                                if (isOutTab) "+ Record Payment Out" else "+ Record Payment In"
                                            } else null,
                                            onActionClick = if (!hasPaymentFilter) {
                                                {
                                                    when {
                                                        activeCompany.isExpired -> onOpenSubscriptionModal()
                                                        isOutTab -> showPickSupplierForPayoutDialog = true
                                                        else -> showPickCustomerForPaymentInDialog = true
                                                    }
                                                }
                                            } else null
                                        )
                                    }
                                }
                            } else {
                                BillingPaginationEffect(
                                    listState = payListState,
                                    itemCount = filteredPayments.size,
                                    hasMore = paymentsHasMore,
                                    isLoading = isLoadingPaymentsPage || !hasSettledSectionLoad || isSearchDebouncing,
                                    resetKey = paginationResetToken,
                                    onLoadMore = { sectionLoadMoreJob = coroutineScope.launch { loadSectionPage(reset = false) } }
                                )
                                LazyColumn(
                                    state = payListState,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 116.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(filteredPayments, key = { p -> p.serverPaymentId?.let { "s_$it" } ?: "l_${p.id}" }, contentType = { "payment" }) { pmt ->
                                        val dirBg = if (isOutTab) BentoRoseTint else BentoEmeraldTint
                                        val dirInk = if (isOutTab) RubyUdharInk else EmeraldJamaInk
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    val navPaymentId = pmt.serverPaymentId?.takeIf { it > 0L } ?: -pmt.id
                                                    onNavigateToPaymentDetail(navPaymentId)
                                                },
                                            shape = RoundedCornerShape(16.dp),
                                            color = ChopdaSurface,
                                            border = androidx.compose.foundation.BorderStroke(1.dp, ChopdaBorder)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(14.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(40.dp)
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(dirBg),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = if (isOutTab) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                                                        contentDescription = null,
                                                        tint = dirInk,
                                                        modifier = Modifier.size(19.dp)
                                                    )
                                                }
                                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        Text(
                                                            text = pmt.receiptNumber.ifBlank { "REC-${pmt.id}" },
                                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                                fontWeight = FontWeight.Bold,
                                                                color = TextPrimary,
                                                                fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                                                            ),
                                                            maxLines = 1
                                                        )
                                                        ChopdaStatusChip(
                                                            text = pmt.paymentMode.trim().replace('_', ' ').split(' ').filter { it.isNotBlank() }.joinToString(" ") { w -> if (w.lowercase() in setOf("upi", "neft", "rtgs", "imps", "pos", "cod")) w.uppercase() else w.lowercase().replaceFirstChar { it.uppercase() } },
                                                            tone = ChopdaTone.INFO,
                                                            compact = true
                                                        )
                                                    }
                                                    Text(
                                                        text = pmt.customerName.ifBlank { if (isOutTab) "Supplier" else "Customer" },
                                                        style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary, fontWeight = FontWeight.Medium),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = "${platformFormatDate(pmt.createdAt, "dd MMM yyyy")}${if (pmt.invoiceNumber.isNotBlank()) " • ${pmt.invoiceNumber}" else " • Advance"}",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            color = TextSubtle,
                                                            fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                                                        ),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                Text(
                                                    text = "${if (isOutTab) "-" else "+"}${CurrencyFormatter.formatINR(pmt.amount)}",
                                                    style = MaterialTheme.typography.titleMedium.copy(
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = dirInk,
                                                        fontSize = 15.sp,
                                                        fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                                                    ),
                                                    maxLines = 1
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

                            val sfTotalForChip = storefrontFilteredCount ?: when (storefrontFilter) {
                                "ALL" -> storefrontSummary.totalCount
                                "pending" -> storefrontSummary.pendingCount
                                "confirmed" -> storefrontSummary.processingCount
                                "delivered" -> storefrontSummary.deliveredCount
                                "cancelled" -> storefrontSummary.cancelledCount
                                else -> storefrontSummary.totalCount
                            }
                            if (storefrontOrders.isNotEmpty() && (storefrontHasMore || filteredSfOrders.size < sfTotalForChip)) {
                                Text(
                                    text = "Showing ${CurrencyFormatter.formatIndianCount(filteredSfOrders.size)} of ${CurrencyFormatter.formatIndianCount(sfTotalForChip.coerceAtLeast(filteredSfOrders.size))} orders",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = TextMuted,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
                                )
                            }

                            if ((isLoadingStorefront && storefrontOrders.isEmpty()) || (filteredSfOrders.isEmpty() && (isLoadingStorefront || !hasSettledSectionLoad || isSearchDebouncing))) {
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
                                    state = sfListState,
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
                                                        val sfItemCount = sf.itemsCount.coerceAtLeast(sf.items.size)
                                                        Text(
                                                            text = "${sf.customerPhone} • $sfItemCount ${if (sfItemCount == 1) "item" else "items"}",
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
                                    if (isLoadingStorefront && storefrontOrders.isNotEmpty()) {
                                        item(key = "sf_loader") { BillingLoadMoreFooter() }
                                    } else if (storefrontHasMore) {
                                        item(key = "sf_load_more") {
                                            androidx.compose.material3.OutlinedButton(
                                                onClick = {
                                                    sectionLoadMoreJob?.cancel()
                                                    sectionLoadMoreJob = coroutineScope.launch(kotlinx.coroutines.Dispatchers.Default) {
                                                        loadSectionPage(reset = false)
                                                    }
                                                },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 8.dp),
                                                shape = RoundedCornerShape(12.dp)
                                            ) {
                                                Text(
                                                    text = "Load More Orders (${CurrencyFormatter.formatIndianCount(storefrontOrders.size)} of ${CurrencyFormatter.formatIndianCount(sfTotalForChip.coerceAtLeast(storefrontOrders.size))})",
                                                    fontWeight = FontWeight.SemiBold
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
                                    if (activeCompany.isExpired) {
                                        onOpenSubscriptionModal()
                                        return@clickable
                                    }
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

    comingSoonFeature?.let { (featureTitle, featureDesc) ->
        ChopdaModalDialog(
            onDismissRequest = { comingSoonFeature = null },
            title = featureTitle,
            subtitle = "Coming Soon",
            icon = Icons.Default.Schedule,
            iconTint = IconVioletInk,
            buttons = {
                Button(
                    onClick = { comingSoonFeature = null },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue)
                ) {
                    Text(
                        text = "Got it",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        ) {
            Text(
                text = featureDesc,
                fontSize = 13.5.sp,
                lineHeight = 20.sp,
                color = TextMuted
            )
        }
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
                                val dnSupPhone = resolveCustomerById(dn.supplierId)?.phone.orEmpty()
                                if (!pdfPath.isNullOrBlank()) {
                                    onNavigateToPdfViewer(pdfPath, dn.id, dn.supplierName ?: "Supplier", dnSupPhone, dn.debitNoteNumber, "debit_note", dn.id)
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
                val prettyPurStatus = pur.paymentStatus.trim().replace('_', ' ').split(' ').filter { it.isNotBlank() }.joinToString(" ") { it.lowercase().replaceFirstChar { c -> c.uppercase() } }
                Text("Status: $prettyPurStatus", fontSize = 12.sp, color = TextSubtle)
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

    if (showPickCustomerForPaymentInDialog) {
        var partySearch by remember { mutableStateOf("") }
        var remoteParties by remember { mutableStateOf<List<com.digitalchopda.shared.data.local.entity.CustomerEntity>>(emptyList()) }
        LaunchedEffect(partySearch, activeCompanyId, customers) {
            val q = partySearch.trim()
            val hasLocalMatch = q.isNotEmpty() && customers.any {
                it.name.contains(q, ignoreCase = true) ||
                    it.phone.contains(q) ||
                    it.gstin.contains(q, ignoreCase = true)
            }
            if (q.length < 2 || hasLocalMatch) {
                remoteParties = emptyList()
            } else {
                kotlinx.coroutines.delay(250L)
                remoteParties = customerRepository.searchContactsRemote(activeCompanyId, q)
            }
        }
        val partyChoices = remember(customers, remoteParties, partySearch) {
            val local = customers.filter {
                it.partyType.equals("customer", ignoreCase = true) ||
                    it.partyType.equals("both", ignoreCase = true) ||
                    it.partyType.isBlank() ||
                    it.balance > 0.0
            }.ifEmpty { customers }
            val q = partySearch.trim()
            if (q.isBlank()) local.take(150)
            else (local.filter { it.name.contains(q, ignoreCase = true) || it.phone.contains(q) } + remoteParties)
                .distinctBy { it.serverContactId ?: "${it.name.lowercase()}|${it.phone}" }
                .take(30)
        }
        com.digitalchopda.shared.core.designsystem.ChopdaModalDialog(
            onDismissRequest = { showPickCustomerForPaymentInDialog = false },
            title = "Select Party for Payment In",
            subtitle = "Choose customer to record receipt",
            isBottomSheet = true,
            scrollable = false
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().weight(1f, fill = false)) {
                OutlinedTextField(
                    value = partySearch,
                    onValueChange = { partySearch = it },
                    placeholder = { Text("Search customer name or phone...", fontSize = 12.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextSubtle, modifier = Modifier.size(18.dp)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )
                if (partyChoices.isEmpty()) {
                    Text("No parties matching '$partySearch'.", color = TextMuted, fontSize = 12.5.sp)
                } else {
                    androidx.compose.foundation.lazy.LazyColumn(
                        modifier = Modifier.fillMaxWidth().weight(1f, fill = false).heightIn(max = 300.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            items = partyChoices,
                            key = { p -> p.serverContactId?.takeIf { it > 0L } ?: -p.id.coerceAtLeast(1L) }
                        ) { party ->
                            Surface(
                                modifier = Modifier.fillMaxWidth().clickable {
                                    showPickCustomerForPaymentInDialog = false
                                    if (party.id > 0L) {
                                        customerForQuickPaymentIn = party
                                    } else {
                                        coroutineScope.launch {
                                            customerForQuickPaymentIn = customerRepository.ensureCustomerCachedInRoom(activeCompanyId, party)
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
                                        Text(party.name, fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 13.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        if (party.phone.isNotBlank()) Text(party.phone, color = TextSubtle, fontSize = 11.sp)
                                    }
                                    Text(
                                        text = CurrencyFormatter.formatINR(kotlin.math.abs(party.balance)),
                                        fontWeight = FontWeight.Bold,
                                        color = if (party.balance >= 0.0) EmeraldJama else RubyUdhar,
                                        fontSize = 12.5.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    customerForQuickPaymentIn?.let { cust ->
        val custUnpaidInvoices = remember(invoices, cust.id, cust.name, cust.phone) {
            invoices.filter { inv ->
                (inv.customerName.equals(cust.name, ignoreCase = true) || (cust.phone.isNotBlank() && inv.customerPhone == cust.phone)) &&
                    !inv.status.equals("PAID", ignoreCase = true) &&
                    inv.balanceDue > 0.01
            }
        }
        com.digitalchopda.shared.presentation.party.RecordPaymentDialog(
            isJama = true,
            partyName = cust.name,
            partyPhone = cust.phone,
            unpaidInvoices = custUnpaidInvoices,
            onDismiss = { customerForQuickPaymentIn = null },
            onConfirm = { _, _, _, _ -> },
            onConfirmPayment = { draft ->
                coroutineScope.launch {
                    try {
                        val savedPaymentId = customerRepository.recordPayment(
                            companyId = activeCompany.id,
                            customerId = cust.id,
                            amount = draft.amount,
                            isJama = true,
                            paymentMode = draft.paymentMode,
                            notes = draft.notes,
                            invoiceId = draft.selectedInvoice?.id,
                            orderId = draft.selectedInvoice?.serverOrderId,
                            invoiceNumber = draft.selectedInvoice?.invoiceNumber,
                            allocations = draft.allocations,
                            receiptNumber = draft.receiptNumber,
                            referenceNo = draft.referenceNo,
                            treasuryAccountId = draft.treasuryAccountId,
                            tdsAmount = draft.tdsAmount,
                            paidAtIso = draft.paidAtIso,
                            paidAtEpochMs = draft.paidAtEpochMs,
                            sendWhatsApp = draft.sendWhatsApp
                        )
                        customerForQuickPaymentIn = null
                        val againstText = when {
                            !draft.allocations.isNullOrEmpty() && draft.allocations.size > 1 ->
                                " (${draft.allocations.size} bills)"
                            draft.selectedInvoice != null -> " against ${draft.selectedInvoice.invoiceNumber}"
                            else -> ""
                        }
                        val savedStatus = if (savedPaymentId > 0L) {
                            container.database.paymentDao().getPaymentById(savedPaymentId)?.syncStatus
                        } else null
                        if (savedStatus == "SYNCED") {
                            container.feedbackDriver.showToast("Recorded + ${CurrencyFormatter.formatINR(draft.amount)}$againstText Payment In")
                        } else {
                            container.feedbackDriver.showToast(
                                "Saved offline — pending sync (${CurrencyFormatter.formatINR(draft.amount)}$againstText)",
                                isError = true
                            )
                        }
                        loadSectionPage(reset = true)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        customerForQuickPaymentIn = null
                        container.feedbackDriver.showToast(
                            com.digitalchopda.shared.util.humanizeUserError(e.message, "Could not record payment."),
                            isError = true
                        )
                    }
                }
            }
        )
    }

    if (showPickSupplierForPayoutDialog) {
        var supplierSearch by remember { mutableStateOf("") }
        var remoteSuppliers by remember { mutableStateOf<List<com.digitalchopda.shared.data.local.entity.CustomerEntity>>(emptyList()) }
        LaunchedEffect(supplierSearch, activeCompanyId, customers) {
            val q = supplierSearch.trim()
            val hasLocalMatch = q.isNotEmpty() && customers.any {
                (it.partyType.equals("supplier", ignoreCase = true) || it.partyType.equals("both", ignoreCase = true) || it.balance < 0.0) &&
                    (it.name.contains(q, ignoreCase = true) || it.phone.contains(q) || it.gstin.contains(q, ignoreCase = true))
            }
            if (q.length < 2 || hasLocalMatch) {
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
            if (q.isBlank()) local.take(150)
            else (local.filter { it.name.contains(q, ignoreCase = true) || it.phone.contains(q) } + remoteSuppliers)
                .distinctBy { it.serverContactId ?: "${it.name.lowercase()}|${it.phone}" }
                .take(150)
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

    if (poToDelete != null && purchaseRepository != null) {
        val po = poToDelete!!
        com.digitalchopda.shared.core.designsystem.ChopdaConfirmDialog(
            onDismissRequest = { poToDelete = null },
            title = "Delete Purchase Order?",
            message = "Delete ${po.orderNumber}? This cannot be undone.",
            confirmText = "Delete",
            isDanger = true,
            onConfirm = {
                poToDelete = null
                coroutineScope.launch {
                    val res = purchaseRepository.deletePurchaseOrder(po.id)
                    if (res.isSuccess) {
                        reloadCloudLogistics()
                        container.feedbackDriver.showToast("PO ${po.orderNumber} deleted")
                    } else {
                        container.feedbackDriver.showToast(
                            com.digitalchopda.shared.util.humanizeUserError(res.exceptionOrNull()?.message, "Cannot delete purchase order."),
                            isError = true
                        )
                    }
                }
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
            message = "This purchase bill has $dnCount linked ${if (dnCount == 1) "Debit Note" else "Debit Notes"}. Void or remove ${if (dnCount == 1) "it" else "them"} first before deleting this purchase.",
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
                    text = "This purchase has $payCount linked supplier ${if (payCount == 1) "payout" else "payouts"}. Choose how to handle ${if (payCount == 1) "it" else "them"}:",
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
                    savedEntity.creditNoteNumber,
                    "credit_note",
                    savedEntity.serverCreditNoteId ?: 0L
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
            onNavigateToPdfViewer = { filePath, invoiceId, customerName, customerPhone, invoiceNumber, docType, serverOrderId ->
                onNavigateToPdfViewer(filePath, invoiceId, customerName, customerPhone, invoiceNumber, docType, serverOrderId)
            },
            onNavigateToDocumentDetail = onNavigateToDocumentDetail
        )
    }
}

/**
 * Soft Royal Blue Total Sales hero banner with layered vector INVOICE icon badge
 * and compact Pending / Partial interactive sub-pills.
 */
private data class HeroBannerPill(
    val text: String,
    val bgColor: Color,
    val textColor: Color,
    val dotColor: Color? = null,
    val onClick: (() -> Unit)? = null
)

/**
 * Reusable soft-tinted document hero banner (Sales Invoices, Quotations, Challans,
 * Credit/Debit Notes, Purchase Bills & POs) with layered vector document badge and pills.
 */
@Composable
private fun DocumentSectionHeroBanner(
    title: String,
    totalAmount: Double,
    docCode: String,
    gradientStart: Color,
    gradientEnd: Color,
    borderColor: Color,
    accentInk: Color,
    badgeColor: Color = EmeraldJama,
    badgeIcon: ImageVector = Icons.Default.Check,
    pills: List<HeroBannerPill> = emptyList(),
    modifier: Modifier = Modifier
) {
    val isDark = ThemeManager.isDarkActive
    val bannerBrush = Brush.linearGradient(colors = listOf(gradientStart, gradientEnd))
    val heroTextColor = if (isDark) Color.White else Color(0xFF0F172A)
    val displayTotal = remember(totalAmount) {
        CurrencyFormatter.formatCurrency(totalAmount)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(ChopdaLayoutTokens.HeroCardRadius),
        color = Color.Transparent,
        border = androidx.compose.foundation.BorderStroke(1.dp, borderColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(bannerBrush)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(104.dp)
                    .align(Alignment.TopEnd)
                    .graphicsLayer {
                        translationX = 20.dp.toPx()
                        translationY = (-16).dp.toPx()
                    }
                    .clip(CircleShape)
                    .background(accentInk.copy(alpha = if (isDark) 0.16f else 0.10f))
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = title,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = accentInk.copy(alpha = 0.85f),
                            maxLines = 1
                        )
                        Text(
                            text = displayTotal,
                            fontSize = when {
                                displayTotal.length > 15 -> 20.sp
                                displayTotal.length > 12 -> 23.sp
                                else -> 27.sp
                            },
                            lineHeight = when {
                                displayTotal.length > 15 -> 24.sp
                                displayTotal.length > 12 -> 28.sp
                                else -> 32.sp
                            },
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.8).sp,
                            color = heroTextColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Box(
                        modifier = Modifier.size(width = 72.dp, height = 66.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            modifier = Modifier
                                .size(width = 46.dp, height = 56.dp)
                                .graphicsLayer {
                                    rotationZ = 10f
                                    translationX = 4.dp.toPx()
                                },
                            shape = RoundedCornerShape(9.dp),
                            color = ChopdaSurface.copy(alpha = 0.65f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, borderColor)
                        ) {}
                        Surface(
                            modifier = Modifier
                                .size(width = 48.dp, height = 58.dp)
                                .graphicsLayer { rotationZ = -4f },
                            shape = RoundedCornerShape(9.dp),
                            color = ChopdaSurface,
                            border = androidx.compose.foundation.BorderStroke(1.dp, borderColor),
                            shadowElevation = 2.dp
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 5.dp, vertical = 7.dp),
                                verticalArrangement = Arrangement.spacedBy(4.5.dp)
                            ) {
                                Text(
                                    text = docCode,
                                    fontSize = 6.2.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.3.sp,
                                    color = accentInk,
                                    maxLines = 1
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.9f)
                                        .height(3.dp)
                                        .clip(CircleShape)
                                        .background(borderColor)
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.7f)
                                        .height(3.dp)
                                        .clip(CircleShape)
                                        .background(ChopdaBorder)
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.85f)
                                        .height(3.dp)
                                        .clip(CircleShape)
                                        .background(ChopdaBorder)
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.55f)
                                        .height(3.dp)
                                        .clip(CircleShape)
                                        .background(accentInk.copy(alpha = 0.35f))
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(badgeColor)
                                .border(2.dp, ChopdaSurface, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = badgeIcon,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }

                if (pills.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        pills.forEach { pill ->
                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(pill.bgColor)
                                    .then(if (pill.onClick != null) Modifier.clickable(onClick = pill.onClick) else Modifier)
                                    .padding(horizontal = 9.dp, vertical = 3.5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                if (pill.dotColor != null) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(pill.dotColor)
                                    )
                                }
                                Text(
                                    text = pill.text,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = pill.textColor,
                                    maxLines = 1,
                                    style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SalesInvoicesHeroBanner(
    totalSales: Double,
    totalInvoicesCount: Int,
    pendingAmount: Double,
    partialAmount: Double,
    unpaidCount: Int,
    onSelectPending: () -> Unit,
    onSelectPartial: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = ThemeManager.isDarkActive
    val invoiceWord = if (totalInvoicesCount == 1) "Invoice" else "Invoices"
    DocumentSectionHeroBanner(
        title = "Total Sales",
        totalAmount = totalSales,
        docCode = "INVOICE",
        gradientStart = if (isDark) Color(0xFF172540) else BrandAccentSoft,
        gradientEnd = if (isDark) Color(0xFF1E3A5F) else Color(0xFFDBEAFE),
        borderColor = BrandPrimaryBlueBorder,
        accentInk = BrandPrimaryBlueInk,
        badgeColor = EmeraldJama,
        pills = buildList {
            add(
                HeroBannerPill(
                    text = "${CurrencyFormatter.formatIndianCount(totalInvoicesCount)} $invoiceWord",
                    dotColor = BrandPrimaryBlue,
                    bgColor = ChopdaSurface.copy(alpha = 0.94f),
                    textColor = BrandPrimaryBlueInk
                )
            )
            if (pendingAmount > 0.0 || unpaidCount > 0) {
                add(
                    HeroBannerPill(
                        text = "Pending ${CurrencyFormatter.formatCompactINR(pendingAmount)}",
                        bgColor = IconRoseBg.copy(alpha = 0.95f),
                        textColor = IconRoseInk,
                        onClick = onSelectPending
                    )
                )
            }
            if (partialAmount > 0.0) {
                add(
                    HeroBannerPill(
                        text = "Partial ${CurrencyFormatter.formatCompactINR(partialAmount)}",
                        bgColor = IconAmberBg.copy(alpha = 0.95f),
                        textColor = IconAmberInk,
                        onClick = onSelectPartial
                    )
                )
            }
        },
        modifier = modifier
    )
}

/**
 * Invoice Item Card — Royal Blue & White hierarchy matching Phase 2 layout.
 * Note: hides salesperson attribution unless supplied (backend/Room v38 have no staff field).
 */
@Composable
fun InvoiceItemCard(
    invoice: InvoiceEntity,
    onClick: () -> Unit,
    onAdvanceFulfillment: ((InvoiceEntity) -> Unit)? = null,
    onViewPdf: (() -> Unit)? = null,
    onSharePdf: (() -> Unit)? = null
) {
    var showOverflowMenu by remember { mutableStateOf(false) }
    val statusUpper = invoice.status.uppercase()
    val isPaid = statusUpper == "PAID"
    val isPartial = statusUpper == "PARTIAL" || statusUpper == "PARTIALLY_PAID"

    val (docIconBg, docIconTint) = when {
        isPaid -> IconEmeraldBg to IconEmeraldInk
        isPartial -> IconAmberBg to IconAmberInk
        else -> IconRoseBg to IconRoseInk
    }
    val (badgeText, badgeTone) = when {
        isPaid -> "PAID" to ChopdaTone.SUCCESS
        isPartial -> "PARTIAL" to ChopdaTone.WARNING
        else -> "UNPAID" to ChopdaTone.DANGER
    }
    val displayNumber = if (invoice.invoiceNumber.startsWith("#")) {
        invoice.invoiceNumber
    } else {
        "#${invoice.invoiceNumber}"
    }
    val invDateMs = remember(invoice.invoiceDate, invoice.createdAt) {
        val parsed = com.digitalchopda.shared.util.DateTimeUtils.parseIsoDateToMillis(invoice.invoiceDate?.take(10))
        if (parsed > 0L) parsed else invoice.createdAt
    }
    val formattedDate = remember(invDateMs) {
        platformFormatDate(invDateMs, "dd/MM/yyyy")
    }
    val modeLabel = remember(invoice.paymentMode, statusUpper, invoice.paidAmount) {
        val rawMode = invoice.paymentMode.trim().uppercase()
        if (!isPaid && !isPartial && invoice.paidAmount <= 0.0) {
            when (rawMode) {
                "", "CASH", "CREDIT" -> "Credit"
                "UPI" -> "UPI"
                "CARD" -> "Card"
                "BANK", "BANK_TRANSFER" -> "Bank"
                "OTHER" -> "Other"
                else -> "Credit"
            }
        } else {
            when (rawMode) {
                "CASH" -> "Cash"
                "UPI" -> "UPI"
                "CARD" -> "Card"
                "BANK", "BANK_TRANSFER" -> "Bank"
                "CREDIT" -> "Credit"
                "OTHER" -> "Other"
                else -> if (isPaid) "Cash" else ""
            }
        }
    }
    val (modeBg, modeInk) = when {
        modeLabel == "Credit" || (!isPaid && !isPartial && modeLabel.isNotBlank()) -> IconAmberBg to IconAmberInk
        isPartial -> IconAmberBg to IconAmberInk
        else -> IconEmeraldBg to IconEmeraldInk
    }
    val fulfillment = invoice.fulfillmentStatus.lowercase()
    val advanceFn = onAdvanceFulfillment

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(ChopdaLayoutTokens.CardRadius))
            .bouncyClick(onClick = onClick),
        shape = RoundedCornerShape(ChopdaLayoutTokens.CardRadius),
        color = ChopdaSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, ChopdaBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Row 1: Doc icon + #LB510 + fulfillment/status chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(docIconBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Receipt,
                            contentDescription = null,
                            tint = docIconTint,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = displayNumber,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = BrandPrimaryBlueInk,
                            fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (fulfillment in listOf("ready", "dispatched", "delivered")) {
                        val (fText, fTone) = when (fulfillment) {
                            "ready" -> "READY" to ChopdaTone.INFO
                            "dispatched" -> "DISPATCHED" to ChopdaTone.PURPLE
                            "delivered" -> "DELIVERED" to ChopdaTone.SUCCESS
                            else -> "NOT READY" to ChopdaTone.WARNING
                        }
                        ChopdaStatusChip(text = fText, tone = fTone, compact = true)
                    }
                    ChopdaStatusChip(text = badgeText, tone = badgeTone, compact = true)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Row 2: Customer name + items summary + bold tabular ₹ amount
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = invoice.customerName.ifBlank { "Walk-in Customer" },
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            color = TextPrimary
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (invoice.itemsSummary.isNotBlank()) {
                        Text(
                            text = invoice.itemsSummary,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 12.sp,
                                color = TextMuted
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = CurrencyFormatter.formatINR(invoice.grandTotal),
                        textAlign = TextAlign.End,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp,
                            color = TextPrimary,
                            fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                        ),
                        maxLines = 1
                    )
                    if (!isPaid && invoice.balanceDue > 0.0) {
                        Text(
                            text = "Due ${CurrencyFormatter.formatINR(invoice.balanceDue)}",
                            textAlign = TextAlign.End,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = IconRoseInk,
                                fontSize = 11.sp,
                                fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                            ),
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = ChopdaBorderSubtle, thickness = 1.dp)
            Spacer(modifier = Modifier.height(6.dp))

            // Row 3: Date + Payment mode pill + overflow menu
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = null,
                            tint = TextSubtle,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = formattedDate,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.5.sp,
                                color = TextSubtle,
                                fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                            ),
                            maxLines = 1
                        )
                    }
                    if (modeLabel.isNotBlank()) {
                        ChopdaPillBadge(
                            text = modeLabel,
                            containerColor = modeBg,
                            contentColor = modeInk
                        )
                    }
                }

                Box {
                    IconButton(
                        onClick = { showOverflowMenu = true },
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, ChopdaBorderSubtle, RoundedCornerShape(8.dp))
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Invoice actions",
                            tint = TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    DropdownMenu(
                        expanded = showOverflowMenu,
                        onDismissRequest = { showOverflowMenu = false },
                        modifier = Modifier.background(ChopdaSurface)
                    ) {
                        DropdownMenuItem(
                            text = { Text("View Details", color = TextPrimary, fontSize = 13.5.sp) },
                            leadingIcon = {
                                Icon(Icons.Default.Visibility, contentDescription = null, tint = BrandPrimaryBlueInk, modifier = Modifier.size(18.dp))
                            },
                            onClick = {
                                showOverflowMenu = false
                                onClick()
                            }
                        )
                        if (onViewPdf != null) {
                            DropdownMenuItem(
                                text = { Text("View PDF", color = TextPrimary, fontSize = 13.5.sp) },
                                leadingIcon = {
                                    Icon(Icons.Default.Description, contentDescription = null, tint = BrandPrimaryBlueInk, modifier = Modifier.size(18.dp))
                                },
                                onClick = {
                                    showOverflowMenu = false
                                    onViewPdf()
                                }
                            )
                        }
                        if (onSharePdf != null) {
                            DropdownMenuItem(
                                text = { Text("Share on WhatsApp", color = TextPrimary, fontSize = 13.5.sp) },
                                leadingIcon = {
                                    Icon(Icons.Default.Share, contentDescription = null, tint = EmeraldJamaInk, modifier = Modifier.size(18.dp))
                                },
                                onClick = {
                                    showOverflowMenu = false
                                    onSharePdf()
                                }
                            )
                        }
                        if (advanceFn != null && fulfillment in listOf("ready", "dispatched")) {
                            val nextLabel = if (fulfillment == "ready") "Mark Dispatched" else "Mark Delivered"
                            DropdownMenuItem(
                                text = { Text(nextLabel, color = TextPrimary, fontSize = 13.5.sp) },
                                leadingIcon = {
                                    Icon(Icons.Default.LocalShipping, contentDescription = null, tint = BrandPrimaryBlueInk, modifier = Modifier.size(18.dp))
                                },
                                onClick = {
                                    showOverflowMenu = false
                                    advanceFn(invoice)
                                }
                            )
                        }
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
    val isProforma = quotation.docType.equals("proforma", ignoreCase = true)
    val qTone = resolveChopdaIconTone(if (isProforma) ChopdaIconAccent.VIOLET else ChopdaIconAccent.INDIGO)
    val rawDocNo = quotation.proformaNumber?.takeIf { it.isNotBlank() } ?: quotation.quotationNumber
    val displayNumber = if (rawDocNo.startsWith("#")) rawDocNo else "#$rawDocNo"
    val (badgeText, badgeTone) = when (quotation.status.uppercase()) {
        "CONVERTED" -> "CONVERTED" to ChopdaTone.SUCCESS
        "ACCEPTED" -> "ACCEPTED" to ChopdaTone.SUCCESS
        "DECLINED", "REJECTED" -> "DECLINED" to ChopdaTone.DANGER
        "SENT" -> "SENT" to ChopdaTone.INFO
        "EXPIRED" -> "EXPIRED" to ChopdaTone.NEUTRAL
        else -> "PENDING" to ChopdaTone.WARNING
    }
    val quoteDateMs = com.digitalchopda.shared.util.DateTimeUtils.parseIsoDateToMillis(quotation.quotationDate?.take(10))
    val formattedDate = platformFormatDate(if (quoteDateMs > 0L) quoteDateMs else quotation.createdAt, "dd/MM/yyyy")

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(ChopdaLayoutTokens.CardRadius))
            .bouncyClick(onClick = onClick),
        shape = RoundedCornerShape(ChopdaLayoutTokens.CardRadius),
        color = ChopdaSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, ChopdaBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(qTone.background),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.RequestQuote,
                            contentDescription = null,
                            tint = qTone.content,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = displayNumber,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = BrandPrimaryBlueInk,
                            fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                ChopdaStatusChip(text = badgeText, tone = badgeTone, compact = true)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = quotation.customerName.ifBlank { "Prospect" },
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            color = TextPrimary
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (quotation.itemsSummary.isNotBlank()) {
                        Text(
                            text = quotation.itemsSummary,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, color = TextMuted),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = CurrencyFormatter.formatINR(quotation.grandTotal),
                        textAlign = TextAlign.End,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp,
                            color = TextPrimary,
                            fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                        ),
                        maxLines = 1
                    )
                    Text(
                        text = "Estimate",
                        textAlign = TextAlign.End,
                        style = MaterialTheme.typography.labelSmall.copy(color = TextSubtle, fontSize = 10.5.sp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = ChopdaBorderSubtle, thickness = 1.dp)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarToday,
                        contentDescription = null,
                        tint = TextSubtle,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = formattedDate,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.5.sp,
                            color = TextSubtle,
                            fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                        ),
                        maxLines = 1
                    )
                }
                ChopdaPillBadge(
                    text = if (isProforma) "Pro-Forma" else "Estimate",
                    containerColor = qTone.background,
                    contentColor = qTone.content
                )
            }
        }
    }
}

/**
 * Credit Note Item Card (Sales Return) — unified Phase 2 card anatomy.
 */

@Composable
fun CreditNoteItemCard(
    creditNote: CreditNoteEntity,
    onClick: () -> Unit
) {
    val displayNumber = if (creditNote.creditNoteNumber.startsWith("#")) creditNote.creditNoteNumber else "#${creditNote.creditNoteNumber}"
    val formattedDate = platformFormatDate(creditNote.createdAt, "dd/MM/yyyy")

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(ChopdaLayoutTokens.CardRadius))
            .bouncyClick(onClick = onClick),
        shape = RoundedCornerShape(ChopdaLayoutTokens.CardRadius),
        color = ChopdaSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, ChopdaBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(IconRoseBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.AssignmentReturn,
                            contentDescription = null,
                            tint = IconRoseInk,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = displayNumber,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = IconRoseInk,
                            fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                ChopdaStatusChip(text = "RETURN", tone = ChopdaTone.DANGER, compact = true)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = creditNote.customerName.ifBlank { "Customer" },
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            color = TextPrimary
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val sub = if (creditNote.originalInvoiceNumber.isNotBlank()) {
                        "Bill: ${creditNote.originalInvoiceNumber}"
                    } else {
                        creditNote.itemsSummary
                    }
                    if (sub.isNotBlank()) {
                        Text(
                            text = sub,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, color = TextMuted),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = CurrencyFormatter.formatINR(creditNote.totalAmount),
                        textAlign = TextAlign.End,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp,
                            color = TextPrimary,
                            fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                        ),
                        maxLines = 1
                    )
                    Text(
                        text = "Credit Refund",
                        textAlign = TextAlign.End,
                        style = MaterialTheme.typography.labelSmall.copy(color = IconRoseInk, fontSize = 10.5.sp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = ChopdaBorderSubtle, thickness = 1.dp)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarToday,
                        contentDescription = null,
                        tint = TextSubtle,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = formattedDate,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.5.sp,
                            color = TextSubtle,
                            fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                        ),
                        maxLines = 1
                    )
                }
                if (creditNote.reason.isNotBlank()) {
                    ChopdaPillBadge(
                        text = creditNote.reason.take(22),
                        containerColor = IconRoseBg,
                        contentColor = IconRoseInk
                    )
                }
            }
        }
    }
}

/**
 * Inward Purchase Bill Item Card — unified Phase 2 card anatomy with overflow menu.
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
    var showOverflowMenu by remember { mutableStateOf(false) }
    val pTone = resolveChopdaIconTone(ChopdaIconAccent.TEAL)
    val displayNumber = if (purchase.purchaseNumber.startsWith("#")) purchase.purchaseNumber else "#${purchase.purchaseNumber}"
    val (badgeText, badgeTone) = when (purchase.paymentStatus.lowercase()) {
        "paid" -> "PAID" to ChopdaTone.SUCCESS
        "partially_paid" -> "PARTIAL" to ChopdaTone.WARNING
        else -> "UNPAID" to ChopdaTone.DANGER
    }
    val billRef = purchase.supplierInvoiceNo.ifBlank { purchase.vendorBillNumber }
    val formattedDate = platformFormatDate(purchase.purchaseDate, "dd/MM/yyyy")

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(ChopdaLayoutTokens.CardRadius))
            .bouncyClick(onClick = onClick),
        shape = RoundedCornerShape(ChopdaLayoutTokens.CardRadius),
        color = ChopdaSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, ChopdaBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(pTone.background),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShoppingBag,
                            contentDescription = null,
                            tint = pTone.content,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = displayNumber,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = pTone.content,
                            fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                ChopdaStatusChip(text = badgeText, tone = badgeTone, compact = true)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = supplierName,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            color = TextPrimary
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val subtitle = when {
                        billRef.isNotBlank() -> "Ref: $billRef"
                        purchase.notes.isNotBlank() -> purchase.notes
                        else -> ""
                    }
                    if (subtitle.isNotBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, color = TextMuted),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = CurrencyFormatter.formatINR(purchase.grandTotal),
                        textAlign = TextAlign.End,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp,
                            color = TextPrimary,
                            fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                        ),
                        maxLines = 1
                    )
                    if (purchase.taxAmount > 0.0) {
                        Text(
                            text = "Tax ${CurrencyFormatter.formatINR(purchase.taxAmount)}",
                            textAlign = TextAlign.End,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TextSubtle,
                                fontSize = 10.5.sp,
                                fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = ChopdaBorderSubtle, thickness = 1.dp)
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = null,
                            tint = TextSubtle,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = formattedDate,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.5.sp,
                                color = TextSubtle,
                                fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                            ),
                            maxLines = 1
                        )
                    }
                    if (onPayClick != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(EmeraldJama)
                                .bouncyClick { onPayClick() }
                                .padding(horizontal = 9.dp, vertical = 3.5.dp)
                        ) {
                            Text("Pay ₹", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    } else {
                        ChopdaPillBadge(
                            text = "Purchase",
                            containerColor = pTone.background,
                            contentColor = pTone.content
                        )
                    }
                }

                if (onEditClick != null || onDeleteClick != null) {
                    Box {
                        IconButton(
                            onClick = { showOverflowMenu = true },
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(1.dp, ChopdaBorderSubtle, RoundedCornerShape(8.dp))
                        ) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "Purchase actions",
                                tint = TextMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        DropdownMenu(
                            expanded = showOverflowMenu,
                            onDismissRequest = { showOverflowMenu = false },
                            modifier = Modifier.background(ChopdaSurface)
                        ) {
                            if (onEditClick != null) {
                                DropdownMenuItem(
                                    text = { Text("Edit", color = TextPrimary, fontSize = 13.5.sp) },
                                    onClick = {
                                        showOverflowMenu = false
                                        onEditClick()
                                    }
                                )
                            }
                            if (onDeleteClick != null) {
                                DropdownMenuItem(
                                    text = { Text("Delete", color = com.digitalchopda.shared.core.designsystem.DangerRed, fontSize = 13.5.sp) },
                                    onClick = {
                                        showOverflowMenu = false
                                        onDeleteClick()
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Triggers next-page loading from LazyList scroll state via snapshotFlow so scroll updates
 * never cancel an in-flight loadMore coroutine, and suppresses repeat triggers until itemCount grows or resets.
 */
@Composable
private fun BillingPaginationEffect(
    listState: LazyListState,
    itemCount: Int,
    hasMore: Boolean,
    isLoading: Boolean,
    resetKey: Int,
    threshold: Int = 8,
    onLoadMore: () -> Unit
) {
    val currentOnLoadMore by rememberUpdatedState(onLoadMore)
    val currentHasMore by rememberUpdatedState(hasMore)
    val currentIsLoading by rememberUpdatedState(isLoading)
    val currentItemCount by rememberUpdatedState(itemCount)
    LaunchedEffect(listState, resetKey) {
        var lastTriggeredCount = -1
        snapshotFlow {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
            val total = currentItemCount
            val nearEnd = currentHasMore && !currentIsLoading && total > 0 && lastVisible >= total - threshold
            if (nearEnd) total else -1
        }
            .distinctUntilChanged()
            .collect { triggerCount ->
                if (triggerCount > 0 && triggerCount != lastTriggeredCount) {
                    lastTriggeredCount = triggerCount
                    currentOnLoadMore()
                }
            }
    }
}

@Composable
private fun BillingIllustratedEmptyCard(
    illustration: DrawableResource,
    title: String,
    subtitle: String,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = ChopdaSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, ChopdaBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(BentoBlueTint),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(illustration),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(72.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    fontSize = 15.5.sp
                ),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = TextSubtle,
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp
                ),
                textAlign = TextAlign.Center
            )
            if (!actionText.isNullOrBlank() && onActionClick != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .height(42.dp)
                        .clip(CircleShape)
                        .background(BrandPrimaryBlue)
                        .bouncyClick(onClick = onActionClick)
                        .padding(horizontal = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = actionText,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        maxLines = 1
                    )
                }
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
    val strings = LocalAppStrings.current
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
                                try {
                                    val entity = com.digitalchopda.shared.data.local.entity.CustomerEntity(
                                        companyId = companyId,
                                        name = cleanName,
                                        phone = partyPhone.trim(),
                                        address = partyAddress.trim(),
                                        partyType = "customer"
                                    )
                                    val res = customerRepository.createParty(entity)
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
                                } finally {
                                    isSaving = false
                                }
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

@Composable
private fun PartyFilterSectionContent(
    title: String,
    customers: List<com.digitalchopda.shared.data.local.entity.CustomerEntity>,
    selectedPartyId: Long?,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onSelectParty: (Long?) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    color = TextMuted,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 0.7.sp
                )
            )
            if (selectedPartyId != null) {
                Text(
                    text = "Clear",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = BrandPrimaryBlue,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp
                    ),
                    modifier = Modifier.clickable { onSelectParty(null) }
                )
            }
        }
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("Search name or phone...", fontSize = 13.sp) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = ElevatedSlate.copy(alpha = 0.65f),
                unfocusedContainerColor = ElevatedSlate.copy(alpha = 0.65f),
                focusedBorderColor = BrandPrimaryBlue,
                unfocusedBorderColor = BorderStrokeDark,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            )
        )
        val matchingParties = remember(customers, searchQuery) {
            val pq = searchQuery.trim()
            val synced = customers.filter { (it.serverContactId ?: 0L) > 0L }
            if (pq.isBlank()) synced.take(6)
            else synced.filter {
                it.name.contains(pq, ignoreCase = true) || it.phone.contains(pq)
            }.take(6)
        }
        matchingParties.forEach { party ->
            val targetId = party.serverContactId?.takeIf { it > 0L } ?: return@forEach
            val isSel = selectedPartyId == targetId
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(11.dp))
                    .background(if (isSel) BrandAccentSoft else ElevatedSlate.copy(alpha = 0.5f))
                    .border(
                        width = if (isSel) 1.5.dp else 1.dp,
                        color = if (isSel) BrandPrimaryBlue else BorderStrokeDark,
                        shape = RoundedCornerShape(11.dp)
                    )
                    .clickable { onSelectParty(if (isSel) null else targetId) }
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = party.name,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = if (isSel) BrandPrimaryBlue else TextPrimary,
                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 12.5.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (isSel) {
                    Text("Selected", color = BrandPrimaryBlue, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                } else if (party.phone.isNotBlank()) {
                    Text(party.phone, color = TextMuted, fontSize = 11.5.sp)
                }
            }
        }
    }
}

@Composable
private fun ActiveFilterTagPill(
    label: String,
    onClear: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(BrandAccentSoft)
            .border(1.dp, BrandPrimaryBlue.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
            .clickable { onClear() }
            .padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = BrandPrimaryBlue,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp
            ),
            maxLines = 1,
            softWrap = false
        )
        Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "Clear filter",
            tint = BrandPrimaryBlue,
            modifier = Modifier.size(12.dp)
        )
    }
}

private val BANK_PAYMENT_MODES = setOf(
    "BANK",
    "BANK_TRANSFER",
    "NEFT",
    "RTGS",
    "IMPS",
    "NET BANKING",
    "ONLINE"
)

private val NON_OUTSTANDING_INVOICE_STATUSES = setOf(
    "PAID",
    "VOID",
    "VOIDED",
    "CANCELLED",
    "CANCELED"
)

private fun matchesOfflineDateRange(
    rawDate: String?,
    fallbackEpochMs: Long,
    dateFrom: String?,
    dateTo: String?
): Boolean {
    if (dateFrom.isNullOrBlank() && dateTo.isNullOrBlank()) return true
    val dateKey = rawDate
        ?.trim()
        ?.take(10)
        ?.takeIf { it.length == 10 && it[4] == '-' && it[7] == '-' }
        ?: platformFormatDate(fallbackEpochMs, "yyyy-MM-dd")
    if (!dateFrom.isNullOrBlank() && dateKey < dateFrom) return false
    if (!dateTo.isNullOrBlank() && dateKey > dateTo) return false
    return true
}

private fun matchesOfflineParty(
    entityPartyId: Long?,
    entityAltPartyId: Long?,
    selectedPartyId: Long?,
    selectedParty: com.digitalchopda.shared.data.local.entity.CustomerEntity?,
    entityName: String,
    entityPhone: String
): Boolean {
    if (selectedPartyId == null || selectedPartyId <= 0L) return true
    if (entityPartyId == selectedPartyId || entityAltPartyId == selectedPartyId) return true
    val party = selectedParty ?: return false
    if (entityPartyId == party.id || entityAltPartyId == party.id) return true
    if (party.serverContactId != null && (entityPartyId == party.serverContactId || entityAltPartyId == party.serverContactId)) return true
    val targetPhone = party.phone.filter { it.isDigit() }.takeLast(10)
    val rowPhone = entityPhone.filter { it.isDigit() }.takeLast(10)
    if (targetPhone.isNotBlank() && rowPhone == targetPhone) return true
    val targetName = party.name.trim()
    return targetName.isNotBlank() && entityName.trim().equals(targetName, ignoreCase = true)
}

private fun resolveInvoiceDateRange(fy: String, periodPreset: String): Pair<String?, String?> {
    if (periodPreset == "ALL") return null to null
    val startYear = fy.substringBefore("-").toIntOrNull() ?: 2026
    val endYear = startYear + 1
    fun lastDayOfMonth(year: Int, month: Int): Int = when (month) {
        1, 3, 5, 7, 8, 10, 12 -> 31
        4, 6, 9, 11 -> 30
        2 -> if ((year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)) 29 else 28
        else -> 30
    }
    fun pad2(n: Int): String = n.toString().padStart(2, '0')
    return when (periodPreset) {
        "FULL_FY" -> "$startYear-04-01" to "$endYear-03-31"
        "Q1" -> "$startYear-04-01" to "$startYear-06-30"
        "Q2" -> "$startYear-07-01" to "$startYear-09-30"
        "Q3" -> "$startYear-10-01" to "$startYear-12-31"
        "Q4" -> "$endYear-01-01" to "$endYear-03-31"
        "THIS_MONTH" -> {
            val ym = platformFormatDate(currentEpochMillis(), "yyyy-MM")
            val y = ym.substringBefore("-").toIntOrNull() ?: startYear
            val m = ym.substringAfter("-").toIntOrNull() ?: 1
            val ld = lastDayOfMonth(y, m)
            "$y-${pad2(m)}-01" to "$y-${pad2(m)}-${pad2(ld)}"
        }
        "LAST_MONTH" -> {
            val ym = platformFormatDate(currentEpochMillis(), "yyyy-MM")
            var y = ym.substringBefore("-").toIntOrNull() ?: startYear
            var m = (ym.substringAfter("-").toIntOrNull() ?: 1) - 1
            if (m < 1) {
                m = 12
                y -= 1
            }
            val ld = lastDayOfMonth(y, m)
            "$y-${pad2(m)}-01" to "$y-${pad2(m)}-${pad2(ld)}"
        }
        else -> null to null
    }
}
