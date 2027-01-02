package com.digitalchopda.shared.presentation.party

import com.digitalchopda.shared.LocalChopdaContainer
import com.digitalchopda.shared.currentEpochMillis
import com.digitalchopda.shared.platformDayWindow
import com.digitalchopda.shared.platformFormatDate
import com.digitalchopda.shared.platformFyStartMillis
import com.digitalchopda.shared.platformLog
import com.digitalchopda.shared.platformMonthWindow
import com.digitalchopda.shared.platformParseIsoMillis
import kotlin.math.abs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Transform
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import com.digitalchopda.shared.core.designsystem.ChopdaDocumentProgressOverlay
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalchopda.shared.core.designsystem.BentoBlueCircle
import com.digitalchopda.shared.core.designsystem.BentoBlueInk
import com.digitalchopda.shared.core.designsystem.BentoBlueTint
import com.digitalchopda.shared.core.designsystem.BentoEmeraldCircle
import com.digitalchopda.shared.core.designsystem.BentoEmeraldInk
import com.digitalchopda.shared.core.designsystem.BentoEmeraldTint
import com.digitalchopda.shared.core.designsystem.BentoRoseTint
import com.digitalchopda.shared.core.designsystem.BorderStrokeDark
import com.digitalchopda.shared.core.designsystem.BorderStrokeLight
import com.digitalchopda.shared.core.designsystem.BrandAccentSoft
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueBorder
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk
import com.digitalchopda.shared.core.designsystem.ChopdaAmountPrivacyToggle
import com.digitalchopda.shared.core.designsystem.ChopdaBorder
import com.digitalchopda.shared.core.designsystem.ChopdaBorderSubtle
import com.digitalchopda.shared.core.designsystem.ChopdaCanvas
import com.digitalchopda.shared.core.designsystem.ChopdaCard
import com.digitalchopda.shared.core.designsystem.ChopdaCircleBackButton
import com.digitalchopda.shared.core.designsystem.ChopdaModalDialog
import com.digitalchopda.shared.core.designsystem.ChopdaSurface
import com.digitalchopda.shared.core.designsystem.ChopdaSurfaceVariant
import com.digitalchopda.shared.core.designsystem.DarkNavy
import com.digitalchopda.shared.core.designsystem.DeepObsidianCanvas
import com.digitalchopda.shared.core.designsystem.SubscriptionPlansDialog
import com.digitalchopda.shared.core.designsystem.ElevatedSlate
import com.digitalchopda.shared.core.designsystem.EmeraldJama
import com.digitalchopda.shared.core.designsystem.EmeraldJamaBorder
import com.digitalchopda.shared.core.designsystem.EmeraldJamaInk
import com.digitalchopda.shared.core.designsystem.FONT_FEATURE_TABULAR_NUMBERS
import com.digitalchopda.shared.core.designsystem.HeroRoyalBorder
import com.digitalchopda.shared.core.designsystem.HeroRoyalEnd
import com.digitalchopda.shared.core.designsystem.HeroRoyalMid
import com.digitalchopda.shared.core.designsystem.HeroRoyalStart
import com.digitalchopda.shared.core.designsystem.MidnightCardSurface
import com.digitalchopda.shared.core.designsystem.RubyUdhar
import com.digitalchopda.shared.core.designsystem.RubyUdharInk
import com.digitalchopda.shared.core.designsystem.StatusPill
import com.digitalchopda.shared.core.designsystem.StickyFooterBorder
import com.digitalchopda.shared.core.designsystem.StickyFooterTint
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextPrimary
import com.digitalchopda.shared.core.designsystem.TextSubtle
import com.digitalchopda.shared.core.designsystem.TextWhite
import com.digitalchopda.shared.core.designsystem.bouncyClick
import com.digitalchopda.shared.core.localization.LanguageManager
import com.digitalchopda.shared.data.repository.toDomain
import com.digitalchopda.shared.core.localization.LocalAppStrings
import com.digitalchopda.shared.data.local.entity.InvoiceEntity
import com.digitalchopda.shared.data.local.entity.PaymentEntity
import com.digitalchopda.shared.data.local.entity.QuotationEntity
import com.digitalchopda.shared.presentation.billing.DeletePaymentModal
import com.digitalchopda.shared.data.repository.BillingRepository
import com.digitalchopda.shared.data.repository.CompanyRepository
import com.digitalchopda.shared.data.repository.CustomerRepository
import com.digitalchopda.shared.data.repository.QuotationRepository
import com.digitalchopda.shared.domain.model.Company
import com.digitalchopda.shared.domain.model.Party360Detail
import com.digitalchopda.shared.domain.model.PartyLedgerEntry
import com.digitalchopda.shared.core.designsystem.getAvatarColors
import com.digitalchopda.shared.util.CurrencyFormatter
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PartyDetailScreen(
    partyId: Long,
    initialTab: Int = 0,
    companyRepository: CompanyRepository,
    customerRepository: CustomerRepository,
    billingRepository: BillingRepository,
    quotationRepository: QuotationRepository,
    purchaseRepository: com.digitalchopda.shared.data.repository.PurchaseRepository? = null,
    languageManager: LanguageManager? = null,
    onNavigateBack: () -> Unit,
    onNavigateToCreateInvoice: (customerName: String, customerPhone: String, partyId: Long) -> Unit = { _, _, _ -> },
    onNavigateToDocumentDetail: (docType: String, docId: Long) -> Unit = { _, _ -> },
    onNavigateToPaymentDetail: (paymentId: Long) -> Unit = {},
    onNavigateToPdfViewer: (filePath: String, invoiceId: Long, customerName: String, customerPhone: String, invoiceNumber: String, docType: String, serverOrderId: Long) -> Unit = { _, _, _, _, _, _, _ -> }
) {
    val container = LocalChopdaContainer.current
    val scope = rememberCoroutineScope()
    val strings = LocalAppStrings.current

    val localPartyDetail by remember(partyId) { customerRepository.getParty360Stream(partyId) }
        .collectAsStateWithLifecycle(initialValue = null)

    var serverLedger by remember { mutableStateOf<Party360Detail?>(null) }
    var serverTxCounts by remember(partyId) { mutableStateOf<com.digitalchopda.shared.network.ApiContactTransactionCountsDto?>(null) }
    var remoteInvoices by remember(partyId) { mutableStateOf<List<com.digitalchopda.shared.network.ApiContactTransactionItemDto>>(emptyList()) }
    var remoteInvoicesPage by remember(partyId) { mutableIntStateOf(0) }
    var remoteInvoicesHasMore by remember(partyId) { mutableStateOf(false) }
    var isLoadingRemoteInvoices by remember(partyId) { mutableStateOf(false) }
    var remoteInvoicesLoadedOnce by remember(partyId) { mutableStateOf(false) }
    var remoteQuotations by remember(partyId) { mutableStateOf<List<com.digitalchopda.shared.network.ApiContactTransactionItemDto>>(emptyList()) }
    var remoteQuotationsPage by remember(partyId) { mutableIntStateOf(0) }
    var remoteQuotationsHasMore by remember(partyId) { mutableStateOf(false) }
    var isLoadingRemoteQuotations by remember(partyId) { mutableStateOf(false) }
    var remoteQuotationsLoadedOnce by remember(partyId) { mutableStateOf(false) }
    var isFetchingServerLedger by remember { mutableStateOf(false) }
    var isLoadingMoreLedger by remember { mutableStateOf(false) }
    var isPullRefreshing by remember { mutableStateOf(false) }
    var isFullSyncRunning by remember { mutableStateOf(false) }
    var lastLocalRefreshAtMs by remember { mutableStateOf(0L) }
    val ledgerPageSize = 50

    suspend fun loadRemoteInvoicesPage(reset: Boolean = false) {
        if (isLoadingRemoteInvoices) return
        val localCust = localPartyDetail?.customer
        val targetServerId = serverLedger?.customer?.serverContactId?.takeIf { it > 0L }
            ?: localCust?.serverContactId?.takeIf { it > 0L }
            ?: partyId.takeIf { localCust == null && it > 0L }
            ?: return
        val nextPage = if (reset) 1 else remoteInvoicesPage + 1
        if (!reset && remoteInvoicesLoadedOnce && !remoteInvoicesHasMore) return
        isLoadingRemoteInvoices = true
        try {
            val res = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                container.apiService.getContactTransactions(
                    contactId = targetServerId,
                    section = "invoices",
                    page = nextPage,
                    limit = 25
                )
            }
            if (res.isSuccessful && res.body() != null) {
                val body = res.body()!!
                remoteInvoices = if (reset) {
                    body.items
                } else {
                    val seen = remoteInvoices.mapTo(HashSet()) { it.id }
                    remoteInvoices + body.items.filter { seen.add(it.id) }
                }
                remoteInvoicesPage = body.page
                remoteInvoicesHasMore = body.page < body.totalPages && body.items.isNotEmpty()
                remoteInvoicesLoadedOnce = true
            }
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            platformLog("W", "PartyDetailScreen", "Remote invoices load error: ${e.message}")
        } finally {
            isLoadingRemoteInvoices = false
        }
    }

    suspend fun loadRemoteQuotationsPage(reset: Boolean = false) {
        if (isLoadingRemoteQuotations) return
        val localCust = localPartyDetail?.customer
        val targetServerId = serverLedger?.customer?.serverContactId?.takeIf { it > 0L }
            ?: localCust?.serverContactId?.takeIf { it > 0L }
            ?: partyId.takeIf { localCust == null && it > 0L }
            ?: return
        val nextPage = if (reset) 1 else remoteQuotationsPage + 1
        if (!reset && remoteQuotationsLoadedOnce && !remoteQuotationsHasMore) return
        isLoadingRemoteQuotations = true
        try {
            val res = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                container.apiService.getContactTransactions(
                    contactId = targetServerId,
                    section = "quotations",
                    page = nextPage,
                    limit = 25
                )
            }
            if (res.isSuccessful && res.body() != null) {
                val body = res.body()!!
                remoteQuotations = if (reset) {
                    body.items
                } else {
                    val seen = remoteQuotations.mapTo(HashSet()) { it.id }
                    remoteQuotations + body.items.filter { seen.add(it.id) }
                }
                remoteQuotationsPage = body.page
                remoteQuotationsHasMore = body.page < body.totalPages && body.items.isNotEmpty()
                remoteQuotationsLoadedOnce = true
            }
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            platformLog("W", "PartyDetailScreen", "Remote quotations load error: ${e.message}")
        } finally {
            isLoadingRemoteQuotations = false
        }
    }

    suspend fun loadMoreLedgerPage() {
        val current = serverLedger ?: return
        if (!current.hasMoreLedgerEntries || isLoadingMoreLedger || isFetchingServerLedger) return
        val targetServerId = current.customer.serverContactId?.takeIf { it > 0L }
            ?: partyId.takeIf { localPartyDetail == null && it > 0L }
            ?: return
        isLoadingMoreLedger = true
        try {
            val nextOffset = current.ledgerEntries.size
            val res = customerRepository.fetchCustomerLedger(
                contactId = targetServerId,
                limit = ledgerPageSize,
                offset = nextOffset,
                order = "desc"
            )
            val page = res.getOrNull()
            if (res.isSuccess && page != null) {
                val existingIds = current.ledgerEntries.mapTo(HashSet()) { it.id }
                val mergedEntries = current.ledgerEntries + page.ledgerEntries.filter { existingIds.add(it.id) }
                serverLedger = page.copy(
                    ledgerEntries = mergedEntries,
                    totalLedgerCount = page.totalLedgerCount ?: current.totalLedgerCount ?: mergedEntries.size,
                    hasMoreLedgerEntries = page.hasMoreLedgerEntries && page.ledgerEntries.isNotEmpty()
                )
            }
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            platformLog("W", "PartyDetailScreen", "Load more ledger page error: ${e.message}")
        } finally {
            isLoadingMoreLedger = false
        }
    }

    suspend fun refreshCloudLedgerNow(fullSync: Boolean = false) {
        if (!fullSync && isFullSyncRunning) return
        if (fullSync) isFullSyncRunning = true
        isFetchingServerLedger = true
        try {
            val resolvedCompanyId = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                val c = customerRepository.getCustomerByIdOrServerId(partyId)
                c?.companyId ?: companyRepository.getActiveCompany().id
            }
            val localCustomer = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                customerRepository.getCustomerByIdOrServerId(partyId)
            }
            val targetServerId = localCustomer?.serverContactId?.takeIf { it > 0L }
                ?: partyId.takeIf { localCustomer == null && it > 0L }
            // Fetch the authoritative party ledger FIRST so detailed breakdowns & timestamps appear immediately
            // without waiting behind a full multi-module domain sync.
            if (targetServerId != null) {
                val res = customerRepository.fetchCustomerLedger(targetServerId)
                if (res.isSuccess && res.getOrNull() != null) {
                    serverLedger = res.getOrNull()
                } else if (fullSync) {
                    container.feedbackDriver.showToast(
                        com.digitalchopda.shared.util.humanizeUserError(
                            res.exceptionOrNull()?.message,
                            "Could not refresh party ledger from server."
                        ),
                        isError = true
                    )
                }
                runCatching {
                    val sumRes = container.apiService.getContactTransactionSummary(targetServerId)
                    if (sumRes.isSuccessful && sumRes.body() != null) {
                        serverTxCounts = sumRes.body()!!.counts
                    }
                }
                if (fullSync) {
                    if (remoteInvoicesLoadedOnce) loadRemoteInvoicesPage(reset = true)
                    if (remoteQuotationsLoadedOnce) loadRemoteQuotationsPage(reset = true)
                }
            }
            var domainSynced = true
            if (fullSync) {
                domainSynced = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                    container.refreshAllDomainData(resolvedCompanyId)
                }
                if (targetServerId == null) {
                    val refreshedCustomer = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                        customerRepository.getCustomerByIdOrServerId(partyId)
                    }
                    val retryServerId = refreshedCustomer?.serverContactId?.takeIf { it > 0L }
                    if (retryServerId != null) {
                        customerRepository.fetchCustomerLedger(retryServerId).getOrNull()?.let { serverLedger = it }
                    } else if (!domainSynced) {
                        container.feedbackDriver.showToast("Could not connect to server to refresh party.", isError = true)
                    }
                }
            }
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            platformLog("W", "PartyDetailScreen", "Cloud ledger fetch note: ${e.message}")
            if (fullSync) {
                container.feedbackDriver.showToast(
                    com.digitalchopda.shared.util.humanizeUserError(e.message, "Could not refresh party ledger."),
                    isError = true
                )
            }
        } finally {
            if (fullSync) {
                lastLocalRefreshAtMs = com.digitalchopda.shared.currentEpochMillis()
                isFullSyncRunning = false
            }
            isFetchingServerLedger = false
        }
    }

    LaunchedEffect(partyId) {
        refreshCloudLedgerNow(fullSync = false)
    }

    @OptIn(kotlinx.coroutines.FlowPreview::class)
    LaunchedEffect(partyId) {
        com.digitalchopda.shared.core.network.SyncCoordinator.events
            .debounce(300L)
            .collect { event ->
                // Skip redundant fast_sync echo immediately after our own pull-to-refresh already fetched the ledger
                if (event.entity == "fast_sync" && (com.digitalchopda.shared.currentEpochMillis() - lastLocalRefreshAtMs) < 2_500L) {
                    return@collect
                }
                when (event.entity) {
                    "orders", "invoices", "payments", "credit", "contacts", "parties", "credit_notes", "purchases", "businesses", "fast_sync" -> {
                        refreshCloudLedgerNow(fullSync = false)
                    }
                }
            }
    }

    val partyDetail = remember(serverLedger, localPartyDetail) {
        val s = serverLedger
        val l = localPartyDetail
        if (s != null && l != null) {
            l.copy(
                customer = s.customer,
                ledgerEntries = s.ledgerEntries,
                totalBilled = s.totalBilled,
                totalCollected = s.totalCollected,
                netOutstanding = s.netOutstanding,
                totalLedgerCount = s.totalLedgerCount,
                hasMoreLedgerEntries = s.hasMoreLedgerEntries,
                invoices = l.invoices,
                quotations = l.quotations,
                payments = l.payments
            )
        } else {
            s ?: l
        }
    }

    val activeCompanyFlowVal by remember { companyRepository.getActiveCompanyFlow() }.collectAsStateWithLifecycle(initialValue = companyRepository.cachedActiveCompany)
    val activeCompany = activeCompanyFlowVal ?: remember(partyDetail) {
        val cid = partyDetail?.customer?.companyId ?: 1L
        Company(
            id = cid,
            firmName = "",
            ownerName = "",
            gstin = "",
            phone = "",
            address = "",
            isActive = true
        )
    }
    var showSubscriptionDialog by remember { mutableStateOf(false) }

    val allPurchases by remember(activeCompany.id, purchaseRepository) {
        purchaseRepository?.getPurchasesForCompany(activeCompany.id) ?: kotlinx.coroutines.flow.flowOf(emptyList())
    }.collectAsStateWithLifecycle(initialValue = emptyList())

    val allPurchaseOrders by remember(activeCompany.id, purchaseRepository) {
        purchaseRepository?.getPurchaseOrders(activeCompany.id) ?: kotlinx.coroutines.flow.flowOf(emptyList())
    }.collectAsStateWithLifecycle(initialValue = emptyList())

    LaunchedEffect(partyId, activeCompany.id) {
        if (purchaseRepository != null) {
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                try { purchaseRepository.syncPurchasesWithServer(activeCompany.id) } catch (_: Exception) {}
                try { purchaseRepository.syncPurchaseOrders(activeCompany.id) } catch (_: Exception) {}
                try { purchaseRepository.syncDebitNotes(activeCompany.id) } catch (_: Exception) {}
            }
        }
    }

    var selectedTab by remember { mutableIntStateOf(initialTab) }
    LaunchedEffect(selectedTab, partyId, serverLedger?.customer?.serverContactId, localPartyDetail?.customer?.serverContactId) {
        val isSupplierCust = (partyDetail?.customer?.partyType ?: "").let {
            it.equals("supplier", ignoreCase = true) || it.equals("vendor", ignoreCase = true)
        }
        if (!isSupplierCust) {
            if (selectedTab == 1 && !remoteInvoicesLoadedOnce && !isLoadingRemoteInvoices) {
                loadRemoteInvoicesPage(reset = true)
            } else if (selectedTab == 2 && !remoteQuotationsLoadedOnce && !isLoadingRemoteQuotations) {
                loadRemoteQuotationsPage(reset = true)
            }
        }
    }
    var ledgerFilter by remember { mutableStateOf("ALL") } // ALL, INVOICES, PAYMENTS
    var statementPeriod by remember { mutableStateOf("ALL") } // ALL, THIS_MONTH, 30D, THIS_FY, CUSTOM
    var customFromDate by remember { mutableStateOf<String?>(null) }
    var customToDate by remember { mutableStateOf<String?>(null) }
    var showCustomDateModal by remember { mutableStateOf(false) }
    var showOverflowMenu by remember { mutableStateOf(false) }
    var showDeletePartyDialog by remember { mutableStateOf(false) }
    var archivePromptMessage by remember { mutableStateOf<String?>(null) }

    val periodBounds = remember(statementPeriod, customFromDate, customToDate) {
        val nowMs = currentEpochMillis()
        val toStr = platformFormatDate(nowMs, "yyyy-MM-dd")
        when (statementPeriod) {
            "THIS_MONTH" -> {
                val (mStart, _) = platformMonthWindow(0)
                StatementPeriodBounds(platformFormatDate(mStart, "yyyy-MM-dd"), toStr, mStart, null)
            }
            "30D" -> {
                val (dStart, _) = platformDayWindow(30)
                StatementPeriodBounds(platformFormatDate(dStart, "yyyy-MM-dd"), toStr, dStart, null)
            }
            "THIS_FY" -> {
                val fyStart = platformFyStartMillis()
                StatementPeriodBounds(platformFormatDate(fyStart, "yyyy-MM-dd"), toStr, fyStart, null)
            }
            "CUSTOM" -> {
                val minTs = customFromDate?.let { d -> platformParseIsoMillis(d).takeIf { it > 0L } }
                val maxTs = customToDate?.let { d ->
                    platformParseIsoMillis(d).takeIf { it > 0L }?.let { it + 86_400_000L - 1L }
                }
                StatementPeriodBounds(customFromDate, customToDate, minTs, maxTs)
            }
            else -> StatementPeriodBounds(null, null, null, null)
        }
    }

    var showPaymentInDialog by remember { mutableStateOf(false) }
    var showPaymentOutDialog by remember { mutableStateOf(false) }
    var showCustomerGiveDialog by remember { mutableStateOf(false) }
    var isSavingParty by remember { mutableStateOf(false) }
    var showRecordPurchaseDialog by remember { mutableStateOf(false) }
    var isGeneratingStatementPdf by remember { mutableStateOf(false) }
    var statementPdfJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }

    val triggerStatementPdfDownload: (com.digitalchopda.shared.data.local.entity.CustomerEntity) -> Unit = { targetCustomer ->
        statementPdfJob?.cancel()
        isGeneratingStatementPdf = true
        statementPdfJob = scope.launch {
            try {
                val pdfPath = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                    val safeName = targetCustomer.name.replace(com.digitalchopda.shared.util.PhoneSanitizer.SANITIZE_FILENAME_REGEX, "_")
                    val sContactId = if (targetCustomer.serverContactId != null && targetCustomer.serverContactId > 0L) {
                        targetCustomer.serverContactId
                    } else {
                        kotlinx.coroutines.withTimeoutOrNull(3500L) {
                            customerRepository.syncContactsWithServer(activeCompany.id)
                        }
                        customerRepository.getCustomerById(targetCustomer.id)?.serverContactId
                    }

                    if (sContactId != null && sContactId > 0L) {
                        val periodTag = if (statementPeriod == "CUSTOM") {
                            "${periodBounds.fromStr ?: "start"}_to_${periodBounds.toStr ?: "end"}"
                        } else {
                            statementPeriod
                        }
                        billingRepository.downloadBackendStatementPdf(
                            customerId = sContactId,
                            filename = "Statement_${safeName}_${periodTag}.pdf",
                            from = periodBounds.fromStr,
                            to = periodBounds.toStr
                        )
                    } else null
                }
                if (!pdfPath.isNullOrBlank()) {
                    onNavigateToPdfViewer(
                        pdfPath,
                        targetCustomer.id,
                        targetCustomer.name,
                        targetCustomer.phone,
                        "Statement-${targetCustomer.name}",
                        "statement",
                        targetCustomer.serverContactId ?: 0L
                    )
                } else {
                    container.feedbackDriver.showToast("Connect to internet once to sync this party's statement.")
                }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                container.feedbackDriver.showToast("Could not open statement PDF.")
            } finally {
                isGeneratingStatementPdf = false
            }
        }
    }

    val triggerInvoicePdfView: (com.digitalchopda.shared.data.local.entity.InvoiceEntity) -> Unit = { inv ->
        statementPdfJob?.cancel()
        isGeneratingStatementPdf = true
        statementPdfJob = scope.launch {
            try {
                val pdfPath = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                    val cleanNum = com.digitalchopda.shared.core.document.PdfCacheUtils.sanitizeFilename(inv.invoiceNumber)
                    val backendPdf = inv.serverOrderId?.takeIf { it > 0L }?.let { srvId ->
                        billingRepository.downloadBackendInvoicePdf(
                            backendOrderId = srvId,
                            filename = "Invoice_$cleanNum.pdf"
                        )
                    }
                    backendPdf ?: run {
                        val parsedItems = com.digitalchopda.shared.core.document.DocumentItemParser.parseLineItems(inv.itemsJson, inv.itemsSummary)
                        container.pdfStorage.generateOfflineInvoicePdf(activeCompany, inv.toDomain(parsedItems))
                    }
                }
                if (!pdfPath.isNullOrBlank()) {
                    onNavigateToPdfViewer(
                        pdfPath,
                        inv.id,
                        inv.customerName,
                        inv.customerPhone,
                        inv.invoiceNumber,
                        "invoice",
                        inv.serverOrderId ?: 0L
                    )
                } else {
                    container.feedbackDriver.showToast("Could not open invoice PDF.")
                }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                container.feedbackDriver.showToast("Could not open invoice PDF.")
            } finally {
                isGeneratingStatementPdf = false
            }
        }
    }
    var invoiceForPayment by remember { mutableStateOf<com.digitalchopda.shared.data.local.entity.InvoiceEntity?>(null) }
    var showPaymentReminderDialog by remember { mutableStateOf(false) }
    var showEditPartyDialog by remember { mutableStateOf(false) }
    var showPartyDetailsModal by remember { mutableStateOf(false) }
    var showPartyActivityDialog by remember { mutableStateOf(false) }
    var hideAmounts by remember { mutableStateOf(false) }
    var deletePaymentTarget by remember { mutableStateOf<PartyDeletePaymentTarget?>(null) }
    var deletePaymentImpact by remember { mutableStateOf<com.digitalchopda.shared.network.ApiPaymentImpactResponse?>(null) }
    var isAnalyzingPaymentDelete by remember { mutableStateOf(false) }
    var isSubmittingPaymentDelete by remember { mutableStateOf(false) }
    var deletePaymentError by remember { mutableStateOf<String?>(null) }
    var khataTxToDelete by remember { mutableStateOf<Pair<Long, PartyLedgerEntry>?>(null) }

    Scaffold(
        containerColor = ChopdaCanvas,
        topBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = partyDetail?.customer?.companyName?.ifBlank { partyDetail?.customer?.name } ?: "Party Profile",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                fontSize = 16.5.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = partyDetail?.customer?.phone ?: "",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TextSubtle,
                                fontSize = 11.5.sp
                            )
                        )
                    }
                },
                navigationIcon = {
                    Box(modifier = Modifier.padding(start = 12.dp, end = 8.dp)) {
                        ChopdaCircleBackButton(
                            size = 36.dp,
                            contentDescription = "Back",
                            onClick = onNavigateBack
                        )
                    }
                },
                actions = {
                    partyDetail?.customer?.let { customer ->
                        // Primary Quick Action: Call
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(BentoEmeraldTint)
                                .border(1.dp, BentoEmeraldCircle, CircleShape)
                                .bouncyClick {
                                    if (customer.phone.isNotBlank()) {
                                        container.shareLauncher.openDialer(customer.phone)
                                    } else {
                                        container.feedbackDriver.showToast("No phone number saved for this party")
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Call,
                                contentDescription = "Call",
                                tint = BentoEmeraldInk,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        // Clean Overflow Menu (replaces 4 extra TopAppBar icons)
                        Box {
                            IconButton(onClick = { showOverflowMenu = true }) {
                                Icon(
                                    imageVector = androidx.compose.material.icons.Icons.Default.MoreVert,
                                    contentDescription = "More Party Actions",
                                    tint = TextPrimary
                                )
                            }
                            androidx.compose.material3.DropdownMenu(
                                expanded = showOverflowMenu,
                                onDismissRequest = { showOverflowMenu = false },
                                containerColor = ChopdaSurface
                            ) {
                                val isSupplierMenu = customer.partyType.equals("supplier", ignoreCase = true) ||
                                    customer.partyType.equals("vendor", ignoreCase = true)
                                val isBothMenu = customer.partyType.equals("both", ignoreCase = true)

                                if (!isSupplierMenu || isBothMenu) {
                                    androidx.compose.material3.DropdownMenuItem(
                                        text = { Text("Payment Reminder (WhatsApp)", color = DarkNavy) },
                                        leadingIcon = { Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, tint = EmeraldJama) },
                                        onClick = {
                                            showOverflowMenu = false
                                            showPaymentReminderDialog = true
                                        }
                                    )
                                    androidx.compose.material3.DropdownMenuItem(
                                        text = { Text("Share Customer Portal (CPP)", color = DarkNavy) },
                                        leadingIcon = { Icon(Icons.Default.Language, contentDescription = null, tint = BrandPrimaryBlue) },
                                        onClick = {
                                            showOverflowMenu = false
                                            scope.launch {
                                                val api = container.apiService
                                                val srvContactId = customer.serverContactId?.takeIf { it > 0L }
                                                    ?: partyId.takeIf { localPartyDetail == null && it > 0L }
                                                val fetchedUrl = if (srvContactId != null) {
                                                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                                                        try {
                                                            val res = api.getContactPortalLink(srvContactId)
                                                            if (res.isSuccessful) {
                                                                val body = res.body()
                                                                body?.portalUrl?.takeIf { it.isNotBlank() }
                                                                    ?: body?.url?.takeIf { it.isNotBlank() }
                                                                    ?: body?.token?.takeIf { it.isNotBlank() }?.let { "https://app.digitalchopda.in/portal/khata/$it" }
                                                            } else null
                                                        } catch (_: Exception) { null }
                                                    }
                                                } else null
                                                if (fetchedUrl != null) {
                                                    val waStatus = kotlinx.coroutines.withTimeoutOrNull(3000L) {
                                                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                                                            runCatching { container.companyRepository.getSettingsStatus().getOrNull() }.getOrNull()
                                                        }
                                                    }
                                                    val webState = waStatus?.whatsappWebStatus
                                                    val isCompanyWaConnected = waStatus != null && (
                                                        webState.equals("CONNECTED", ignoreCase = true) ||
                                                            (waStatus.whatsappConfigured &&
                                                                !webState.equals("DISCONNECTED", ignoreCase = true) &&
                                                                !webState.equals("LOGGED_OUT", ignoreCase = true) &&
                                                                !webState.equals("ERROR", ignoreCase = true))
                                                        )
                                                    if (isCompanyWaConnected && srvContactId != null) {
                                                        val sendRes = customerRepository.sendStatementViaCompanyWhatsApp(srvContactId)
                                                        container.feedbackDriver.showToast(
                                                            sendRes.getOrNull() ?: com.digitalchopda.shared.util.humanizeUserError(
                                                                sendRes.exceptionOrNull()?.message,
                                                                "Could not send WhatsApp statement."
                                                            ),
                                                            isError = sendRes.isFailure
                                                        )
                                                    } else {
                                                        val shareText = "Dear ${customer.name},\nView your real-time ledger statement and unpaid bills online:\n$fetchedUrl\n\nThank you,\n${activeCompany.firmName}"
                                                        container.shareLauncher.shareText(shareText, "Share Customer Portal (CPP)")
                                                    }
                                                } else {
                                                    container.feedbackDriver.showToast(
                                                        "Connect to internet once to generate this party's secure portal link.",
                                                        isError = true
                                                    )
                                                }
                                            }
                                        }
                                    )
                                }

                                if (isSupplierMenu || isBothMenu) {
                                    if (purchaseRepository != null) {
                                        androidx.compose.material3.DropdownMenuItem(
                                            text = { Text("Record Purchase Bill", color = DarkNavy) },
                                            leadingIcon = { Icon(Icons.Default.Inventory2, contentDescription = null, tint = BrandPrimaryBlue) },
                                            onClick = {
                                                showOverflowMenu = false
                                                if (activeCompany.isExpired) {
                                                    showSubscriptionDialog = true
                                                } else {
                                                    showRecordPurchaseDialog = true
                                                }
                                            }
                                        )
                                    }
                                    androidx.compose.material3.DropdownMenuItem(
                                        text = { Text("Pay Supplier", color = DarkNavy) },
                                        leadingIcon = { Icon(Icons.Default.ArrowUpward, contentDescription = null, tint = RubyUdhar) },
                                        onClick = {
                                            showOverflowMenu = false
                                            if (activeCompany.isExpired) showSubscriptionDialog = true else showPaymentOutDialog = true
                                        }
                                    )
                                }

                                androidx.compose.material3.DropdownMenuItem(
                                    text = { Text("Passbook Statement PDF", color = DarkNavy) },
                                    leadingIcon = { Icon(Icons.Default.Description, contentDescription = null, tint = BrandPrimaryBlue) },
                                    onClick = {
                                        showOverflowMenu = false
                                        triggerStatementPdfDownload(customer)
                                    }
                                )
                                androidx.compose.material3.DropdownMenuItem(
                                    text = { Text("Activity History", color = DarkNavy) },
                                    leadingIcon = { Icon(Icons.Default.History, contentDescription = null, tint = BrandPrimaryBlue) },
                                    onClick = {
                                        showOverflowMenu = false
                                        showPartyActivityDialog = true
                                    }
                                )
                                androidx.compose.material3.DropdownMenuItem(
                                    text = { Text("Edit Party Profile", color = DarkNavy) },
                                    leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null, tint = DarkNavy) },
                                    onClick = {
                                        showOverflowMenu = false
                                        if (activeCompany.isExpired) showSubscriptionDialog = true else showEditPartyDialog = true
                                    }
                                )
                                HorizontalDivider(color = BorderStrokeDark)
                                androidx.compose.material3.DropdownMenuItem(
                                    text = { Text("Delete / Archive Party", color = RubyUdhar, fontWeight = FontWeight.SemiBold) },
                                    leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = RubyUdhar) },
                                    onClick = {
                                        showOverflowMenu = false
                                        if (activeCompany.isExpired) showSubscriptionDialog = true else showDeletePartyDialog = true
                                    }
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ChopdaSurface)
            )
            HorizontalDivider(color = ChopdaBorderSubtle, thickness = 1.dp)
            }
        },
        bottomBar = {
            // Role-Adaptive Fixed Bottom Action Dock
            val isSupplierParty = partyDetail?.customer?.let {
                it.partyType.equals("supplier", ignoreCase = true) || it.partyType.equals("vendor", ignoreCase = true)
            } == true
            Surface(
                color = StickyFooterTint,
                shadowElevation = 0.dp,
                border = BorderStroke(1.dp, StickyFooterBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isSupplierParty) {
                        // - Pay Supplier (Primary Debit)
                        Button(
                            onClick = {
                                if (activeCompany.isExpired) showSubscriptionDialog = true else showPaymentOutDialog = true
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = RubyUdhar)
                        ) {
                            Icon(Icons.Default.ArrowUpward, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Pay", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color.White, maxLines = 1, softWrap = false)
                        }

                        // + Record Inward Purchase Bill
                        Button(
                            onClick = {
                                if (activeCompany.isExpired) showSubscriptionDialog = true else showRecordPurchaseDialog = true
                            },
                            modifier = Modifier
                                .weight(1.25f)
                                .height(46.dp),
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue)
                        ) {
                            Icon(Icons.Default.Inventory2, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Purchase", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color.White, maxLines = 1, softWrap = false)
                        }

                        // + Receive Refund / Credit
                        Button(
                            onClick = {
                                if (activeCompany.isExpired) showSubscriptionDialog = true else showPaymentInDialog = true
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldJama)
                        ) {
                            Icon(Icons.Default.ArrowDownward, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Receive", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color.White, maxLines = 1, softWrap = false)
                        }
                    } else {
                        // + Receive Payment (Credit)
                        Button(
                            onClick = {
                                if (activeCompany.isExpired) showSubscriptionDialog = true else showPaymentInDialog = true
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldJama)
                        ) {
                            Icon(Icons.Default.ArrowDownward, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Receive", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color.White, maxLines = 1, softWrap = false)
                        }

                        // - Give Credit (Debit) -> Customer Khata Debit
                        Button(
                            onClick = {
                                if (activeCompany.isExpired) showSubscriptionDialog = true else showCustomerGiveDialog = true
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = RubyUdhar)
                        ) {
                            Icon(Icons.Default.ArrowUpward, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Give", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color.White, maxLines = 1, softWrap = false)
                        }

                        // + Create Sales Bill
                        Button(
                            onClick = {
                                if (activeCompany.isExpired) {
                                    showSubscriptionDialog = true
                                } else {
                                    scope.launch {
                                        val c = partyDetail?.customer ?: customerRepository.getCustomerById(partyId)
                                        if (c != null) {
                                            onNavigateToCreateInvoice(c.name, c.phone, c.id)
                                        }
                                    }
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue)
                        ) {
                            Icon(Icons.Default.PointOfSale, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("New Bill", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color.White, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        if (partyDetail == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    androidx.compose.material3.CircularProgressIndicator(
                        color = BrandPrimaryBlue,
                        modifier = Modifier.size(36.dp),
                        strokeWidth = 3.dp
                    )
                    Text("Loading Party 360° Data...", color = TextMuted, fontSize = 13.5.sp)
                }
            }
        } else {
            val detail = partyDetail!!
            val customer = detail.customer
            val isSupplier = customer.partyType.equals("supplier", ignoreCase = true) ||
                customer.partyType.equals("vendor", ignoreCase = true)

            val partyPurchases = remember(allPurchases, customer.id, customer.serverContactId) {
                allPurchases.filter { p ->
                    p.supplierId == customer.id ||
                        (customer.serverContactId != null && p.supplierId == customer.serverContactId)
                }
            }
            val supplierPurchaseLedgerFallback = remember(detail.ledgerEntries, isSupplier, partyPurchases) {
                if (isSupplier && partyPurchases.isEmpty()) {
                    detail.ledgerEntries.filter { it.voucherType.equals("Purchase Bill", ignoreCase = true) }
                } else emptyList()
            }
            val supplierBillsCount = if (partyPurchases.isNotEmpty()) partyPurchases.size else supplierPurchaseLedgerFallback.size

            val partyPurchaseOrders = remember(allPurchaseOrders, customer.id, customer.serverContactId, customer.name) {
                allPurchaseOrders.filter { po ->
                    po.supplierId == customer.id ||
                        (customer.serverContactId != null && po.supplierId == customer.serverContactId) ||
                        po.supplierName.equals(customer.name, ignoreCase = true)
                }
            }

            val paymentsByServerId = remember(detail.payments) {
                detail.payments.mapNotNull { p -> p.serverPaymentId?.takeIf { it > 0L }?.let { it to p } }.toMap()
            }
            val paymentsByLocalId = remember(detail.payments) {
                detail.payments.associateBy { "pay-${it.id}" }
            }
            val paymentsByReceipt = remember(detail.payments) {
                detail.payments.filter { it.receiptNumber.isNotBlank() }.associateBy { it.receiptNumber }
            }
            val invoicesByNumber = remember(detail.invoices) {
                detail.invoices.filter { it.invoiceNumber.isNotBlank() }.associateBy { it.invoiceNumber }
            }
            val invoicesByLocalId = remember(detail.invoices) {
                detail.invoices.associateBy { "inv-${it.id}" }
            }
            val invoicesByServerOrderId = remember(detail.invoices) {
                detail.invoices.mapNotNull { inv -> inv.serverOrderId?.let { "inv-$it" to inv } }.toMap()
            }

            val filteredEntries = remember(detail.ledgerEntries, serverLedger, ledgerFilter, periodBounds) {
                val minTs = periodBounds.minTs
                val maxTs = periodBounds.maxTs
                val ordered = if (serverLedger != null) {
                    // Server paginated ledger is already returned newest-first (order = desc)
                    detail.ledgerEntries
                } else {
                    detail.ledgerEntries.sortedByDescending { it.date }
                }
                ordered.filter { entry ->
                    val matchesType = when (ledgerFilter) {
                        "INVOICES" -> entry.voucherType == "Sales Invoices" || entry.voucherType == "Purchase Bill"
                        "PAYMENTS" -> entry.voucherType.startsWith("Payment", ignoreCase = true) ||
                            entry.voucherType.equals("Credit Notes Refund", ignoreCase = true)
                        else -> true
                    }
                    val matchesPeriod = (minTs == null || entry.date >= minTs) && (maxTs == null || entry.date <= maxTs)
                    matchesType && matchesPeriod
                }
            }
            val displayInvoices = remember(detail.invoices, remoteInvoices, customer, activeCompany.id) {
                val localByServerId = detail.invoices.mapNotNull { inv ->
                    inv.serverOrderId?.takeIf { it > 0L }?.let { it to inv }
                }.toMap()
                val merged = ArrayList<InvoiceEntity>(detail.invoices.size + remoteInvoices.size)
                val seenServerIds = HashSet<Long>()
                detail.invoices.forEach { inv ->
                    inv.serverOrderId?.takeIf { it > 0L }?.let { seenServerIds.add(it) }
                    merged.add(inv)
                }
                remoteInvoices.forEach { r ->
                    if (r.id > 0L && seenServerIds.add(r.id)) {
                        merged.add(
                            localByServerId[r.id] ?: InvoiceEntity(
                                id = 0L,
                                companyId = activeCompany.id,
                                invoiceNumber = r.docNumber?.ifBlank { null } ?: r.orderNumber?.ifBlank { null } ?: "INV-${r.id}",
                                customerName = customer.name,
                                customerPhone = customer.phone,
                                itemsSummary = r.date?.let { "Issued $it" } ?: "Tax Invoice",
                                subtotal = r.amount,
                                cgst = 0.0,
                                sgst = 0.0,
                                igst = 0.0,
                                roundOff = 0.0,
                                grandTotal = r.amount,
                                paidAmount = (r.amount - r.balanceDue).coerceAtLeast(0.0),
                                status = when (r.status?.lowercase()) {
                                    "paid" -> "PAID"
                                    "partially_paid", "partial" -> "PARTIAL"
                                    "overdue" -> "OVERDUE"
                                    "cancelled" -> "CANCELLED"
                                    else -> "UNPAID"
                                },
                                paymentMode = "—",
                                syncStatus = "SYNCED",
                                idempotencyKey = "srv-${r.id}",
                                serverOrderId = r.id,
                                createdAt = com.digitalchopda.shared.util.DateTimeUtils.parseIsoDateToMillis(r.date)
                            )
                        )
                    }
                }
                merged
            }
            val displayQuotations = remember(detail.quotations, remoteQuotations, customer, activeCompany.id) {
                val localByServerId = detail.quotations.mapNotNull { q ->
                    q.serverQuotationId?.takeIf { it > 0L }?.let { it to q }
                }.toMap()
                val merged = ArrayList<QuotationEntity>(detail.quotations.size + remoteQuotations.size)
                val seenServerIds = HashSet<Long>()
                detail.quotations.forEach { q ->
                    q.serverQuotationId?.takeIf { it > 0L }?.let { seenServerIds.add(it) }
                    merged.add(q)
                }
                remoteQuotations.forEach { r ->
                    if (r.id > 0L && seenServerIds.add(r.id)) {
                        merged.add(
                            localByServerId[r.id] ?: QuotationEntity(
                                id = 0L,
                                companyId = activeCompany.id,
                                quotationNumber = r.docNumber?.ifBlank { null } ?: "QT-${r.id}",
                                docType = r.docType ?: "quotation",
                                customerName = customer.name,
                                customerPhone = customer.phone,
                                itemsSummary = r.date?.let { "Issued $it" } ?: "Quotation",
                                subtotal = r.amount,
                                taxAmount = 0.0,
                                grandTotal = r.amount,
                                status = (r.status ?: "PENDING").uppercase(),
                                syncStatus = "SYNCED",
                                serverQuotationId = r.id,
                                quotationDate = r.date
                            )
                        )
                    }
                }
                merged
            }

            PullToRefreshBox(
                isRefreshing = isPullRefreshing,
                onRefresh = {
                    scope.launch {
                        isPullRefreshing = true
                        try {
                            container.syncTrigger.triggerImmediateSync()
                            refreshCloudLedgerNow(fullSync = true)
                        } finally {
                            isPullRefreshing = false
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Sleek Royal Blue Balance Hero Card (Tap for full details)
                item {
                    val netBal = if (serverLedger != null) detail.netOutstanding else customer.balance
                    val balStatusText = when {
                        netBal > 0 -> "TO RECEIVE"
                        netBal < 0 -> "TO PAY"
                        else -> "SETTLED"
                    }
                    val balDotColor = when {
                        netBal > 0 -> Color(0xFF4ADE80)
                        netBal < 0 -> Color(0xFFFCA5A5)
                        else -> Color.White.copy(alpha = 0.72f)
                    }
                    val displayNet = if (hideAmounts) "₹ ••••" else CurrencyFormatter.formatCurrency(kotlin.math.abs(netBal))
                    val displayBilled = if (hideAmounts) "₹ ••••" else CurrencyFormatter.formatCurrency(detail.totalBilled)
                    val displayCollected = if (hideAmounts) "₹ ••••" else CurrencyFormatter.formatCurrency(detail.totalCollected)
                    val partyTypeLabel = when (customer.partyType.trim().lowercase()) {
                        "supplier", "vendor" -> "Supplier"
                        "both" -> "Both"
                        else -> "Customer"
                    }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .clickable { showPartyDetailsModal = true },
                        shape = RoundedCornerShape(22.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.dp, HeroRoyalBorder)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(HeroRoyalStart, HeroRoyalMid, HeroRoyalEnd)
                                    )
                                )
                                .padding(16.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                // Top Identity Row + Privacy Toggle
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(42.dp)
                                                .clip(CircleShape)
                                                .background(Color.White.copy(alpha = 0.16f))
                                                .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = customer.name.take(2).uppercase(),
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = Color.White,
                                                    fontSize = 15.sp
                                                )
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = customer.name,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    style = MaterialTheme.typography.titleMedium.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White,
                                                        fontSize = 15.5.sp
                                                    ),
                                                    modifier = Modifier.weight(1f, fill = false)
                                                )
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(Color.White.copy(alpha = 0.18f))
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text(
                                                        text = partyTypeLabel.uppercase(),
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        letterSpacing = 0.5.sp,
                                                        color = Color.White,
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                            val subMeta = buildList {
                                                if (customer.companyName.isNotBlank() && customer.companyName != customer.name) {
                                                    add(customer.companyName)
                                                }
                                                if (customer.gstin.isNotBlank()) {
                                                    add("GSTIN: ${customer.gstin}")
                                                } else if (customer.phone.isNotBlank()) {
                                                    add(customer.phone)
                                                }
                                            }.joinToString(" • ")
                                            if (subMeta.isNotBlank()) {
                                                Text(
                                                    text = subMeta,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        color = Color.White.copy(alpha = 0.78f),
                                                        fontSize = 11.sp
                                                    )
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))
                                    ChopdaAmountPrivacyToggle(
                                        hidden = hideAmounts,
                                        onToggle = { hideAmounts = !hideAmounts }
                                    )
                                }

                                // Balance Display Row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(7.dp)
                                                    .clip(CircleShape)
                                                    .background(balDotColor)
                                            )
                                            Text(
                                                text = balStatusText,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White.copy(alpha = 0.82f),
                                                    letterSpacing = 0.9.sp,
                                                    fontSize = 10.5.sp
                                                )
                                            )
                                        }
                                        Text(
                                            text = displayNet,
                                            style = MaterialTheme.typography.headlineMedium.copy(
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color.White,
                                                fontSize = 26.sp,
                                                lineHeight = 30.sp,
                                                letterSpacing = (-0.6).sp,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color.White.copy(alpha = 0.14f))
                                            .padding(horizontal = 10.dp, vertical = 5.dp)
                                    ) {
                                        Text(
                                            text = "Details ›",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = Color.White,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 11.sp
                                            )
                                        )
                                    }
                                }

                                // Compact Glassmorphic Metric Pills
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color.White.copy(alpha = 0.12f))
                                            .padding(horizontal = 10.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = if (isSupplier) "PURCHASED" else "TOTAL BILLED",
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.5.sp,
                                            color = Color.White.copy(alpha = 0.72f)
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = displayBilled,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color.White.copy(alpha = 0.12f))
                                            .padding(horizontal = 10.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = if (isSupplier) "TOTAL PAID" else "COLLECTED",
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.5.sp,
                                            color = Color.White.copy(alpha = 0.72f)
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = displayCollected,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (customer.creditLimit > 0) {
                                        Column(
                                            modifier = Modifier
                                                .weight(0.85f)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(Color.White.copy(alpha = 0.12f))
                                                .padding(horizontal = 10.dp, vertical = 8.dp)
                                        ) {
                                            Text(
                                                text = "LIMIT",
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 0.5.sp,
                                                color = Color.White.copy(alpha = 0.72f)
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = if (hideAmounts) "₹ ••••" else CurrencyFormatter.formatCompactINR(customer.creditLimit),
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 4-Tab Capsule Swiper (Role-Adaptive: Customer vs Supplier)
                item {
                    val ledgerBadgeCount = detail.totalLedgerCount ?: detail.ledgerEntries.size
                    val invoicesBadgeCount = maxOf(detail.invoices.size, serverTxCounts?.invoices ?: 0)
                    val quotationsBadgeCount = maxOf(detail.quotations.size, serverTxCounts?.quotations ?: 0)
                    val purchasesBadgeCount = maxOf(supplierBillsCount, serverTxCounts?.purchases ?: 0)
                    val purchaseOrdersBadgeCount = maxOf(partyPurchaseOrders.size, serverTxCounts?.purchaseOrders ?: 0)
                    val tabs = if (isSupplier) {
                        listOf(
                            "Passbook ($ledgerBadgeCount)",
                            "Purchases ($purchasesBadgeCount)",
                            "Orders ($purchaseOrdersBadgeCount)",
                            "Profile"
                        )
                    } else {
                        listOf(
                            "Passbook ($ledgerBadgeCount)",
                            "Invoices ($invoicesBadgeCount)",
                            "Quotes ($quotationsBadgeCount)",
                            "Profile"
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(ChopdaSurfaceVariant)
                            .border(1.dp, ChopdaBorder, RoundedCornerShape(14.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        tabs.forEachIndexed { index, tabTitle ->
                            val isSelected = selectedTab == index
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) BrandPrimaryBlue else Color.Transparent)
                                    .clickable { selectedTab = index }
                                    .padding(horizontal = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = tabTitle,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) Color.White else TextMuted,
                                        fontSize = 11.sp
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // TAB 0: KHATA LEDGER
                if (selectedTab == 0) {
                    item {
                        // Filter Pills: All, Bills Only, Payments Only
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "TRANSACTION LEDGER",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextSubtle,
                                    letterSpacing = 0.8.sp,
                                    fontSize = 11.sp
                                )
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(
                                    "ALL" to "All",
                                    "INVOICES" to if (isSupplier) "Purchases" else "Invoices",
                                    "PAYMENTS" to "Payments"
                                ).forEach { (key, label) ->
                                    val isSel = ledgerFilter == key
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(if (isSel) BrandAccentSoft else ElevatedSlate)
                                            .clickable { ledgerFilter = key }
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = if (isSel) BrandPrimaryBlue else TextSubtle,
                                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                                fontSize = 10.5.sp
                                            )
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        // Statement Period Filter Chips (syncs with Statement PDF ?from=&to=)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            androidx.compose.foundation.lazy.LazyRow(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val customLabel = if (statementPeriod == "CUSTOM" && (!customFromDate.isNullOrBlank() || !customToDate.isNullOrBlank())) {
                                    "${customFromDate ?: "..."} → ${customToDate ?: "..."}"
                                } else {
                                    "Custom"
                                }
                                val periods = listOf(
                                    "ALL" to "All",
                                    "THIS_MONTH" to "Month",
                                    "30D" to "30D",
                                    "THIS_FY" to "FY",
                                    "CUSTOM" to customLabel
                                )
                                items(periods, key = { it.first }) { (key, label) ->
                                    val isSel = statementPeriod == key
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(if (isSel) BrandPrimaryBlue else ElevatedSlate)
                                            .clickable {
                                                if (key == "CUSTOM") {
                                                    showCustomDateModal = true
                                                } else {
                                                    statementPeriod = key
                                                }
                                            }
                                            .padding(horizontal = 11.dp, vertical = 5.dp)
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = if (isSel) Color.White else TextMuted,
                                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                                fontSize = 11.sp
                                            )
                                        )
                                    }
                                }
                            }

                            Surface(
                                shape = CircleShape,
                                color = BentoBlueTint,
                                border = BorderStroke(1.dp, BrandPrimaryBlueBorder),
                                modifier = Modifier.clickable { triggerStatementPdfDownload(customer) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Download,
                                        contentDescription = "Download Statement PDF",
                                        tint = BrandPrimaryBlueInk,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "PDF",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = BrandPrimaryBlueInk,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                    )
                                }
                            }
                        }
                    }

                    if (filteredEntries.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("No transactions recorded yet", color = TextMuted)
                            }
                        }
                    } else {
                        if (isFetchingServerLedger) {
                            item(key = "ledger_loading_bar", contentType = "ledger_loading") {
                                LinearProgressIndicator(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(2.dp),
                                    color = BrandPrimaryBlue,
                                    trackColor = BrandPrimaryBlue.copy(alpha = 0.12f)
                                )
                            }
                        }
                        // Fully virtualized LazyColumn items — only ~10 visible rows are composed at a time
                        // (prevents ANR & 512MB OOM GC thrashing on large parties with 10,000+ ledger rows).
                        itemsIndexed(
                            items = filteredEntries,
                            key = { index, entry -> "${entry.id}_$index" },
                            contentType = { _, _ -> "ledger_row" }
                        ) { index, entry ->
                            val isFirst = index == 0
                            val isLast = index == filteredEntries.lastIndex
                            val rowShape = when {
                                isFirst && isLast -> RoundedCornerShape(16.dp)
                                isFirst -> RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
                                isLast -> RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp)
                                else -> RoundedCornerShape(0.dp)
                            }
                            val isPaymentVoucher = entry.voucherType.startsWith("Payment", ignoreCase = true) ||
                                entry.voucherType.equals("Credit Notes Refund", ignoreCase = true)
                            val entryServerPaymentId = if (entry.id.startsWith("pay-")) {
                                entry.id.removePrefix("pay-").toLongOrNull()?.takeIf { it > 0L }
                            } else null
                            val matchingPayment = if (isPaymentVoucher) {
                                (entryServerPaymentId?.let { paymentsByServerId[it] })
                                    ?: paymentsByLocalId[entry.id]
                                    ?: (entry.refNumber.takeIf { it.isNotBlank() }?.let { paymentsByReceipt[it] })
                            } else null
                            val matchingInvoice = if (
                                entry.voucherType.contains("Invoice", ignoreCase = true) ||
                                entry.voucherType.contains("Sales", ignoreCase = true)
                            ) {
                                (entry.refNumber.takeIf { it.isNotBlank() }?.let { invoicesByNumber[it] })
                                    ?: invoicesByLocalId[entry.id]
                                    ?: invoicesByServerOrderId[entry.id]
                            } else null
                            val entryServerOrderId = if (entry.id.startsWith("inv-")) {
                                entry.id.removePrefix("inv-").toLongOrNull()?.takeIf { it > 0L }
                            } else null
                            val entryServerCreditNoteId = if (entry.id.startsWith("cn-")) {
                                entry.id.removePrefix("cn-").toLongOrNull()?.takeIf { it > 0L }
                            } else null
                            val entryServerPurchaseId = if (entry.id.startsWith("pur-")) {
                                entry.id.removePrefix("pur-").toLongOrNull()?.takeIf { it > 0L }
                            } else null
                            val matchingPurchase = if (entryServerPurchaseId != null || entry.voucherType.equals("Purchase Bill", ignoreCase = true)) {
                                (entryServerPurchaseId?.let { sId ->
                                    partyPurchases.firstOrNull { it.serverPurchaseId == sId || it.id == sId }
                                }) ?: (entry.refNumber.takeIf { it.isNotBlank() }?.let { ref ->
                                    partyPurchases.firstOrNull {
                                        it.vendorBillNumber.equals(ref, ignoreCase = true) ||
                                            it.purchaseNumber.equals(ref, ignoreCase = true)
                                    }
                                })
                            } else null
                            val resolvedServerPaymentId = matchingPayment?.serverPaymentId?.takeIf { it > 0L }
                                ?: entryServerPaymentId
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = rowShape,
                                color = MidnightCardSurface,
                                border = BorderStroke(0.5.dp, BorderStrokeDark)
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    LedgerRowCard(
                                        entry = entry,
                                        onClick = when {
                                            matchingInvoice != null -> {
                                                { onNavigateToDocumentDetail("invoice", matchingInvoice.id) }
                                            }
                                            entryServerOrderId != null && (
                                                entry.voucherType.contains("Invoice", ignoreCase = true) ||
                                                    entry.voucherType.contains("Sales", ignoreCase = true)
                                            ) -> {
                                                {
                                                    triggerInvoicePdfView(
                                                        InvoiceEntity(
                                                            id = 0L,
                                                            companyId = activeCompany.id,
                                                            invoiceNumber = entry.refNumber.ifBlank { "INV-$entryServerOrderId" },
                                                            customerName = customer.name,
                                                            customerPhone = customer.phone,
                                                            itemsSummary = entry.particulars,
                                                            subtotal = entry.debit,
                                                            cgst = 0.0,
                                                            sgst = 0.0,
                                                            igst = 0.0,
                                                            roundOff = 0.0,
                                                            grandTotal = entry.debit,
                                                            paidAmount = 0.0,
                                                            status = "SYNCED",
                                                            paymentMode = entry.paymentMode,
                                                            syncStatus = "SYNCED",
                                                            idempotencyKey = "srv-$entryServerOrderId",
                                                            serverOrderId = entryServerOrderId,
                                                            createdAt = entry.date
                                                        )
                                                    )
                                                }
                                            }
                                            matchingPurchase != null -> {
                                                { onNavigateToDocumentDetail("purchase", matchingPurchase.id) }
                                            }
                                            entryServerCreditNoteId != null -> {
                                                { onNavigateToDocumentDetail("credit_note", -entryServerCreditNoteId) }
                                            }
                                            matchingPayment != null -> {
                                                {
                                                    val targetPayId = matchingPayment.serverPaymentId?.takeIf { it > 0L }
                                                        ?: -matchingPayment.id
                                                    onNavigateToPaymentDetail(targetPayId)
                                                }
                                            }
                                            isPaymentVoucher && entryServerPaymentId != null -> {
                                                { onNavigateToPaymentDetail(entryServerPaymentId) }
                                            }
                                            else -> null
                                        },
                                        onVoidPaymentClick = if (matchingPayment != null || (isPaymentVoucher && resolvedServerPaymentId != null)) {
                                            {
                                                val amt = matchingPayment?.amount ?: maxOf(entry.credit, entry.debit)
                                                val recNo = matchingPayment?.receiptNumber?.ifBlank { entry.refNumber }
                                                    ?: entry.refNumber.ifBlank { "REC-${resolvedServerPaymentId ?: matchingPayment?.id ?: 0}" }
                                                deletePaymentTarget = PartyDeletePaymentTarget(
                                                    localPayment = matchingPayment,
                                                    serverPaymentId = resolvedServerPaymentId,
                                                    receiptNumber = recNo,
                                                    amount = amt,
                                                    paymentMode = matchingPayment?.paymentMode ?: entry.paymentMode,
                                                    paidAtMillis = matchingPayment?.createdAt ?: entry.date,
                                                    partyName = detail.customer.companyName.ifBlank { detail.customer.name }
                                                )
                                                deletePaymentImpact = null
                                                deletePaymentError = null
                                                isSubmittingPaymentDelete = false
                                                if (resolvedServerPaymentId != null) {
                                                    isAnalyzingPaymentDelete = true
                                                    scope.launch {
                                                        val res = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                                                            billingRepository.fetchPaymentImpact(resolvedServerPaymentId)
                                                        }
                                                        deletePaymentImpact = res.getOrNull()
                                                        if (res.isFailure) {
                                                            deletePaymentError = com.digitalchopda.shared.util.humanizeUserError(
                                                                res.exceptionOrNull()?.message,
                                                                "Could not analyze payment impact."
                                                            )
                                                        }
                                                        isAnalyzingPaymentDelete = false
                                                    }
                                                } else {
                                                    isAnalyzingPaymentDelete = false
                                                }
                                            }
                                        } else if (
                                            entry.id.startsWith("kt-") &&
                                            !entry.voucherType.contains("Debit Note", ignoreCase = true) &&
                                            !entry.voucherType.contains("Purchase Return", ignoreCase = true)
                                        ) {
                                            entry.id.removePrefix("kt-").toLongOrNull()?.let { ktId ->
                                                { khataTxToDelete = ktId to entry }
                                            }
                                        } else null,
                                        voidActionLabel = if (entry.id.startsWith("kt-")) "Edit / Delete" else "Void Receipt"
                                    )
                                }
                            }
                        }

                        if (serverLedger?.hasMoreLedgerEntries == true) {
                            item(key = "ledger_load_more_${serverLedger?.ledgerEntries?.size ?: 0}", contentType = "ledger_loader") {
                                LaunchedEffect(serverLedger?.ledgerEntries?.size) {
                                    loadMoreLedgerPage()
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 14.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isLoadingMoreLedger) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(16.dp),
                                                strokeWidth = 2.dp,
                                                color = BrandPrimaryBlue
                                            )
                                            Text(
                                                text = "Loading more transactions...",
                                                style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                                            )
                                        }
                                    } else {
                                        Text(
                                            text = "Scroll down to load more (${detail.ledgerEntries.size} of ${detail.totalLedgerCount ?: detail.ledgerEntries.size})",
                                            style = MaterialTheme.typography.labelSmall.copy(color = BrandPrimaryBlue),
                                            modifier = Modifier.clickable {
                                                scope.launch { loadMoreLedgerPage() }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // TAB 1: INVOICES (Customer) OR PURCHASE BILLS (Supplier)
                if (selectedTab == 1) {
                    if (isSupplier) {
                        if (partyPurchases.isEmpty() && supplierPurchaseLedgerFallback.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 40.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("No purchase bills recorded yet", fontWeight = FontWeight.Bold, color = DarkNavy)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("Tap + Purchase below to record an inward bill", color = TextMuted, fontSize = 12.sp)
                                    }
                                }
                            }
                        } else if (partyPurchases.isNotEmpty()) {
                            items(
                                items = partyPurchases,
                                key = { "pur_${it.id}" }
                            ) { purchase ->
                                PartyPurchaseBillCard(
                                    billNumber = purchase.vendorBillNumber.ifBlank { purchase.supplierInvoiceNo.ifBlank { purchase.purchaseNumber } },
                                    purchaseRef = purchase.purchaseNumber,
                                    summary = purchase.notes.ifBlank {
                                        purchase.items.takeIf { it.isNotEmpty() }?.joinToString(", ") { "${it.productName} ×${it.quantity.toInt()}" }
                                            ?: "Inward Purchase Bill"
                                    },
                                    amount = purchase.grandTotal,
                                    status = purchase.paymentStatus.uppercase().ifBlank { "UNPAID" },
                                    dateText = platformFormatDate(purchase.purchaseDate, "dd MMM yyyy"),
                                    onClick = { onNavigateToDocumentDetail("purchase", purchase.id) },
                                    onPayClick = if (!purchase.paymentStatus.equals("paid", ignoreCase = true)) {
                                        {
                                            if (activeCompany.isExpired) showSubscriptionDialog = true else showPaymentOutDialog = true
                                        }
                                    } else null
                                )
                            }
                        } else {
                            items(
                                items = supplierPurchaseLedgerFallback,
                                key = { "pur_led_${it.id}" }
                            ) { entry ->
                                PartyPurchaseBillCard(
                                    billNumber = entry.refNumber.ifBlank { "Purchase Bill" },
                                    purchaseRef = entry.voucherType,
                                    summary = entry.particulars.ifBlank { "Inward Purchase Bill" },
                                    amount = if (entry.credit > 0) entry.credit else entry.debit,
                                    status = if (kotlin.math.abs(detail.netOutstanding) <= 0.01) "PAID" else "UNPAID",
                                    dateText = platformFormatDate(entry.date, "dd MMM yyyy"),
                                    onPayClick = if (kotlin.math.abs(detail.netOutstanding) > 0.01) {
                                        {
                                            if (activeCompany.isExpired) showSubscriptionDialog = true else showPaymentOutDialog = true
                                        }
                                    } else null
                                )
                            }
                        }
                    } else {
                        if (displayInvoices.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 40.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isLoadingRemoteInvoices) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(18.dp),
                                                strokeWidth = 2.dp,
                                                color = BrandPrimaryBlue
                                            )
                                            Text("Loading invoices...", color = TextMuted, fontSize = 13.sp)
                                        }
                                    } else {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 24.dp)) {
                                            val srvInvCount = serverTxCounts?.invoices ?: 0
                                            if (srvInvCount > 0) {
                                                Text(
                                                    "$srvInvCount ${if (srvInvCount == 1) "invoice" else "invoices"} on server",
                                                    fontWeight = FontWeight.Bold,
                                                    color = DarkNavy
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text("Connect online to load this party's invoices", color = TextMuted, fontSize = 12.sp, textAlign = TextAlign.Center)
                                            } else {
                                                Text("No bills generated yet", fontWeight = FontWeight.Bold, color = DarkNavy)
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text("No bills generated for this party yet", color = TextMuted, fontSize = 12.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            val grossInvDue = displayInvoices.filter {
                                it.status.uppercase() !in setOf("VOID", "VOIDED", "CANCELLED", "CANCELED", "DRAFT", "PAID")
                            }.sumOf { it.balanceDue }
                            val netPartyDue = (if (serverLedger != null) detail.netOutstanding else customer.balance).coerceAtLeast(0.0)
                            val unallocatedCredit = (grossInvDue - netPartyDue).coerceAtLeast(0.0)
                            if (unallocatedCredit > 1.0 && !remoteInvoicesHasMore) {
                                item(key = "unallocated_credit_banner") {
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        color = BentoEmeraldTint,
                                        border = BorderStroke(1.dp, BentoEmeraldCircle)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Unallocated Advance / Credit Notes: ${CurrencyFormatter.formatCurrency(unallocatedCredit)}",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = BentoEmeraldInk,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 11.5.sp
                                                ),
                                                modifier = Modifier.weight(1f)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "Net Due: ${CurrencyFormatter.formatCurrency(netPartyDue)}",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = TextPrimary,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.5.sp
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                            items(
                                items = displayInvoices,
                                key = { inv -> inv.serverOrderId?.takeIf { it > 0L }?.let { "s_inv_$it" } ?: "l_inv_${inv.id}" }
                            ) { inv ->
                                PartyInvoiceCard(
                                    invoice = inv,
                                    onClick = {
                                        if (inv.id > 0L) onNavigateToDocumentDetail("invoice", inv.id)
                                        else triggerInvoicePdfView(inv)
                                    },
                                    onPreviewClick = {
                                        triggerInvoicePdfView(inv)
                                    },
                                    onPrintClick = {
                                        if (inv.id <= 0L) {
                                            container.feedbackDriver.showToast("Open View PDF to print this server invoice")
                                            return@PartyInvoiceCard
                                        }
                                        scope.launch {
                                            val paperWidthMm = if (activeCompany.printerPaper.contains("80")) 80 else 58
                                            val parsedItems = com.digitalchopda.shared.core.document.DocumentItemParser.parseLineItems(inv.itemsJson, inv.itemsSummary)
                                            val res = container.thermalPrinterDriver.printInvoiceReceipt(
                                                deviceAddress = null,
                                                company = activeCompany,
                                                invoice = inv.toDomain(parsedItems),
                                                widthMm = paperWidthMm
                                            )
                                            if (res.isSuccess) {
                                                container.feedbackDriver.showToast("Receipt sent to printer")
                                            } else {
                                                container.feedbackDriver.showToast(
                                                    com.digitalchopda.shared.util.humanizeUserError(
                                                        res.exceptionOrNull()?.message,
                                                        "No Bluetooth printer found"
                                                    ),
                                                    isError = true
                                                )
                                            }
                                        }
                                    },
                                    onReceivePaymentClick = if (inv.balanceDue > 0.01 && !inv.status.equals("PAID", ignoreCase = true) && !inv.status.equals("CANCELLED", ignoreCase = true)) {
                                        {
                                            invoiceForPayment = inv
                                            showPaymentInDialog = true
                                        }
                                    } else null
                                )
                            }
                            if (remoteInvoicesHasMore) {
                                item(key = "inv_load_more_${remoteInvoices.size}", contentType = "inv_loader") {
                                    LaunchedEffect(remoteInvoices.size) {
                                        loadRemoteInvoicesPage(reset = false)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 14.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isLoadingRemoteInvoices) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(16.dp),
                                                    strokeWidth = 2.dp,
                                                    color = BrandPrimaryBlue
                                                )
                                                Text(
                                                    text = "Loading more invoices...",
                                                    style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                                                )
                                            }
                                        } else {
                                            Text(
                                                text = "Load more (${displayInvoices.size} of ${serverTxCounts?.invoices ?: displayInvoices.size})",
                                                style = MaterialTheme.typography.labelSmall.copy(color = BrandPrimaryBlue),
                                                modifier = Modifier.clickable {
                                                    scope.launch { loadRemoteInvoicesPage(reset = false) }
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // TAB 2: QUOTATIONS (Customer) OR PURCHASE ORDERS (Supplier)
                if (selectedTab == 2) {
                    if (isSupplier) {
                        if (partyPurchaseOrders.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 40.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("No purchase orders yet", fontWeight = FontWeight.Bold, color = DarkNavy)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("Purchase orders for this supplier will appear here", color = TextMuted, fontSize = 12.sp)
                                    }
                                }
                            }
                        } else {
                            items(
                                items = partyPurchaseOrders,
                                key = { "po_${it.id}" }
                            ) { po ->
                                PartyPurchaseOrderCard(
                                    po = po,
                                    dateText = platformFormatDate(po.orderDate, "dd MMM yyyy")
                                )
                            }
                        }
                    } else {
                        if (displayQuotations.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 40.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isLoadingRemoteQuotations) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(18.dp),
                                                strokeWidth = 2.dp,
                                                color = BrandPrimaryBlue
                                            )
                                            Text("Loading quotations...", color = TextMuted, fontSize = 13.sp)
                                        }
                                    } else {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 24.dp)) {
                                            val srvQCount = serverTxCounts?.quotations ?: 0
                                            if (srvQCount > 0) {
                                                Text(
                                                    "$srvQCount ${if (srvQCount == 1) "quotation" else "quotations"} on server",
                                                    fontWeight = FontWeight.Bold,
                                                    color = DarkNavy
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text("Connect online to load this party's quotations", color = TextMuted, fontSize = 12.sp, textAlign = TextAlign.Center)
                                            } else {
                                                Text("No quotations issued yet", fontWeight = FontWeight.Bold, color = DarkNavy)
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text("No quotations issued for this party yet", color = TextMuted, fontSize = 12.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            items(
                                items = displayQuotations,
                                key = { q -> q.serverQuotationId?.takeIf { it > 0L }?.let { "s_qt_$it" } ?: "l_qt_${q.id}" }
                            ) { quote ->
                                PartyQuotationCard(
                                    quotation = quote,
                                    onConvertClick = {
                                        onNavigateToCreateInvoice(quote.customerName, quote.customerPhone, partyId)
                                    },
                                    onClick = {
                                        if (quote.id > 0L) {
                                            onNavigateToDocumentDetail("quotation", quote.id)
                                        } else {
                                            container.feedbackDriver.showToast("Open Billing → Quotations to view details for ${quote.quotationNumber}")
                                        }
                                    }
                                )
                            }
                            if (remoteQuotationsHasMore) {
                                item(key = "qt_load_more_${remoteQuotations.size}", contentType = "qt_loader") {
                                    LaunchedEffect(remoteQuotations.size) {
                                        loadRemoteQuotationsPage(reset = false)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 14.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isLoadingRemoteQuotations) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(16.dp),
                                                    strokeWidth = 2.dp,
                                                    color = BrandPrimaryBlue
                                                )
                                                Text(
                                                    text = "Loading more quotations...",
                                                    style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                                                )
                                            }
                                        } else {
                                            Text(
                                                text = "Load more (${displayQuotations.size} of ${serverTxCounts?.quotations ?: displayQuotations.size})",
                                                style = MaterialTheme.typography.labelSmall.copy(color = BrandPrimaryBlue),
                                                modifier = Modifier.clickable {
                                                    scope.launch { loadRemoteQuotationsPage(reset = false) }
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // TAB 3: MERCHANT BUSINESS PROFILE & KYC
                if (selectedTab == 3) {
                    item {
                        ChopdaCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 14.dp,
                            borderColor = BorderStrokeDark,
                            backgroundColor = MidnightCardSurface
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "BUSINESS PROFILE & KYC",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f).padding(end = 8.dp),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = BrandPrimaryBlue,
                                            letterSpacing = 0.8.sp,
                                            fontSize = 11.sp
                                        )
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(BrandAccentSoft)
                                                .clickable {
                                                    if (activeCompany.isExpired) showSubscriptionDialog = true else showEditPartyDialog = true
                                                }
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = "✎ Edit",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = BrandPrimaryBlue,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp
                                                )
                                            )
                                        }
                                        PartyTypeBadge(partyType = customer.partyType)
                                    }
                                }

                                HorizontalDivider(color = BorderStrokeDark, thickness = 0.8.dp)

                                PartyFullDetailsContent(
                                    customer = customer,
                                    netOutstanding = detail.netOutstanding,
                                    totalBilled = detail.totalBilled,
                                    totalCollected = detail.totalCollected
                                )
                            }
                        }
                    }
                }
            }
            }
        }
    }

    // Modal Dialog: Record Payment In (જમા)
    if (showPaymentInDialog) {
        val targetCust = partyDetail?.customer
        val unpaidInvoices = partyDetail?.invoices?.filter {
            !it.status.equals("PAID", ignoreCase = true) && it.balanceDue > 0.01
        } ?: emptyList()
        RecordPaymentDialog(
            isJama = true,
            partyName = targetCust?.name ?: "Customer",
            partyPhone = targetCust?.phone ?: "",
            unpaidInvoices = unpaidInvoices,
            initialInvoiceId = invoiceForPayment?.id,
            onDismiss = {
                showPaymentInDialog = false
                invoiceForPayment = null
            },
            onConfirm = { _, _, _, _ -> },
            onConfirmPayment = { draft ->
                scope.launch {
                    val savedPaymentId = try {
                        customerRepository.recordPayment(
                            companyId = activeCompany.id,
                            customerId = partyId,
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
                    } catch (e: kotlinx.coroutines.CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        container.feedbackDriver.showToast(
                            com.digitalchopda.shared.util.humanizeUserError(e.message, "Could not record payment"),
                            isError = true
                        )
                        return@launch
                    }
                    showPaymentInDialog = false
                    invoiceForPayment = null
                    val savedStatus = if (savedPaymentId > 0L) {
                        container.database.paymentDao().getPaymentById(savedPaymentId)?.syncStatus
                    } else null
                    val againstText = when {
                        !draft.allocations.isNullOrEmpty() && draft.allocations.size > 1 ->
                            " (${draft.allocations.size} bills)"
                        draft.selectedInvoice != null -> " against ${draft.selectedInvoice.invoiceNumber}"
                        else -> ""
                    }
                    if (savedStatus == "SYNCED") {
                        container.feedbackDriver.showToast("Recorded + ${CurrencyFormatter.formatCurrency(draft.amount)}$againstText")
                        val targetServerId = targetCust?.serverContactId?.takeIf { it > 0L }
                        if (targetServerId != null) {
                            customerRepository.fetchCustomerLedger(targetServerId).getOrNull()?.let { serverLedger = it }
                            runCatching { container.apiService.getContactTransactionSummary(targetServerId) }.getOrNull()?.takeIf { it.isSuccessful }?.body()?.counts?.let { serverTxCounts = it }
                        }
                    } else if (savedPaymentId > 0L) {
                        container.feedbackDriver.showToast("Saved offline — pending sync (${CurrencyFormatter.formatCurrency(draft.amount)}$againstText)")
                    } else {
                        container.feedbackDriver.showToast("Could not record payment", isError = true)
                    }
                }
            }
        )
    }

    // Modal Dialog: Record Payment Out (Supplier Payment / Debt Settlement)
    if (showPaymentOutDialog) {
        val targetCust = partyDetail?.customer
        val supplierUnpaidPurchases = remember(allPurchases, partyId, targetCust?.serverContactId) {
            allPurchases.filter { p ->
                (p.supplierId == partyId ||
                    (targetCust?.serverContactId != null && p.supplierId == targetCust.serverContactId)) &&
                    !p.paymentStatus.equals("paid", ignoreCase = true)
            }
        }
        RecordPaymentOutDialog(
            companyId = activeCompany.id,
            partyId = partyId,
            partyName = targetCust?.companyName?.ifBlank { targetCust.name } ?: targetCust?.name ?: "Supplier",
            currentBalanceDue = (-(partyDetail?.netOutstanding ?: 0.0)).coerceAtLeast(0.0),
            unpaidPurchases = supplierUnpaidPurchases,
            customerRepository = customerRepository,
            onDismiss = { showPaymentOutDialog = false },
            onPaymentRecorded = {
                showPaymentOutDialog = false
                val targetServerId = targetCust?.serverContactId?.takeIf { it > 0L }
                if (targetServerId != null) {
                    scope.launch {
                        customerRepository.fetchCustomerLedger(targetServerId).getOrNull()?.let { serverLedger = it }
                    }
                }
            }
        )
    }

    // Modal Dialog: Customer Khata Credit Given (- Give)
    if (showCustomerGiveDialog) {
        val targetCust = partyDetail?.customer
        RecordPaymentDialog(
            isJama = false,
            partyName = targetCust?.name ?: "Customer",
            onDismiss = { showCustomerGiveDialog = false },
            onConfirm = { amount, mode, notes, _ ->
                scope.launch {
                    val res = customerRepository.recordKhataGive(
                        companyId = activeCompany.id,
                        partyId = partyId,
                        amount = amount,
                        paymentMode = mode,
                        particulars = "Credit Given (- Give)",
                        notes = notes
                    )
                    showCustomerGiveDialog = false
                    if (res.isSuccess) {
                        val targetServerId = targetCust?.serverContactId?.takeIf { it > 0L }
                        if (targetServerId != null) {
                            customerRepository.fetchCustomerLedger(targetServerId).getOrNull()?.let { serverLedger = it }
                            runCatching { container.apiService.getContactTransactionSummary(targetServerId) }.getOrNull()?.takeIf { it.isSuccessful }?.body()?.counts?.let { serverTxCounts = it }
                        }
                        container.feedbackDriver.showToast("✓ Recorded - ${CurrencyFormatter.formatCurrency(amount)} Khata Debit")
                    } else {
                        container.feedbackDriver.showToast(res.exceptionOrNull()?.message ?: "Failed to record khata entry", isError = true)
                    }
                }
            }
        )
    }

    // Modal Dialog: Record Inward Purchase (Vendor Stock Purchase)
    if (showRecordPurchaseDialog && purchaseRepository != null) {
        RecordPurchaseDialog(
            companyId = activeCompany.id,
            supplierId = partyId,
            supplierName = partyDetail?.customer?.companyName?.ifBlank { partyDetail?.customer?.name ?: "" } ?: partyDetail?.customer?.name ?: "Supplier",
            purchaseRepository = purchaseRepository,
            onDismiss = { showRecordPurchaseDialog = false },
            onPurchaseRecorded = {
                scope.launch {
                    try { purchaseRepository.syncPurchasesWithServer(activeCompany.id) } catch (_: Exception) {}
                    try { refreshCloudLedgerNow(fullSync = true) } catch (_: Exception) {}
                }
            },
            onNavigateToPdfViewer = { filePath, invoiceId, customerName, customerPhone, invoiceNumber, dType, srvId ->
                onNavigateToPdfViewer(filePath, invoiceId, customerName, customerPhone, invoiceNumber, dType, srvId)
            },
            onNavigateToDocumentDetail = onNavigateToDocumentDetail
        )
    }

    // Modal Dialog: Full Party Details (Backend & Dashboard Parity)
    if (showPartyDetailsModal && partyDetail != null) {
        val currentDetail = partyDetail!!
        PartyFullDetailsModal(
            customer = currentDetail.customer,
            netOutstanding = currentDetail.netOutstanding,
            totalBilled = currentDetail.totalBilled,
            totalCollected = currentDetail.totalCollected,
            onDismiss = { showPartyDetailsModal = false },
            onEditClick = {
                showPartyDetailsModal = false
                if (activeCompany.isExpired) showSubscriptionDialog = true else showEditPartyDialog = true
            }
        )
    }

    // Modal Dialog: Custom Statement Date Range & PDF Download
    if (showCustomDateModal) {
        val currentCustomer = partyDetail?.customer
        CustomStatementDateDialog(
            initialFrom = customFromDate,
            initialTo = customToDate,
            onDismiss = { showCustomDateModal = false },
            onApply = { from, to ->
                customFromDate = from
                customToDate = to
                statementPeriod = if (from == null && to == null) "ALL" else "CUSTOM"
                showCustomDateModal = false
            },
            onDownloadPdf = { from, to ->
                customFromDate = from
                customToDate = to
                statementPeriod = if (from == null && to == null) "ALL" else "CUSTOM"
                showCustomDateModal = false
                if (currentCustomer != null) {
                    triggerStatementPdfDownload(currentCustomer)
                }
            }
        )
    }

    if (showPartyActivityDialog && partyDetail?.customer != null) {
        val cust = partyDetail.customer
        com.digitalchopda.shared.core.designsystem.UserActivityLogsDialog(
            isOpen = true,
            title = "Activity History — ${cust.name}",
            subtitle = "Bills, payments, notes, and profile changes",
            contactServerId = cust.serverContactId?.takeIf { it > 0L }
                ?: partyId.takeIf { localPartyDetail == null && it > 0L },
            onDismissRequest = { showPartyActivityDialog = false }
        )
    }

    // Modal Dialog: WhatsApp Payment Reminder with Direct NPCI UPI Link
    if (showPaymentReminderDialog) {
        val cust = partyDetail?.customer
        val netBal = partyDetail?.netOutstanding ?: 0.0
        PaymentReminderDialog(
            partyName = cust?.companyName?.ifBlank { cust.name } ?: cust?.name ?: "Customer",
            partyPhone = cust?.phone ?: "",
            outstandingAmount = netBal,
            activeCompany = activeCompany,
            onSendBotStatement = {
                val targetServerId = cust?.serverContactId?.takeIf { it > 0L }
                    ?: partyId.takeIf { localPartyDetail == null && it > 0L }
                if (targetServerId == null) {
                    container.feedbackDriver.showToast("Connect to internet once to sync this party first.", isError = true)
                    return@PaymentReminderDialog
                }
                scope.launch {
                    val res = customerRepository.sendStatementViaCompanyWhatsApp(targetServerId)
                    container.feedbackDriver.showToast(
                        res.getOrNull() ?: com.digitalchopda.shared.util.humanizeUserError(
                            res.exceptionOrNull()?.message,
                            "Could not send WhatsApp statement."
                        ),
                        isError = res.isFailure
                    )
                }
            },
            onDismiss = { showPaymentReminderDialog = false }
        )
    }

    if (deletePaymentTarget != null) {
        val target = deletePaymentTarget!!
        DeletePaymentModal(
            receiptNumber = target.receiptNumber,
            amount = target.amount,
            paymentMode = target.paymentMode,
            paidAtMillis = target.paidAtMillis,
            partyName = target.partyName,
            isAnalyzing = isAnalyzingPaymentDelete,
            impact = deletePaymentImpact,
            isSubmitting = isSubmittingPaymentDelete,
            errorMessage = deletePaymentError,
            onDismiss = {
                if (!isSubmittingPaymentDelete) {
                    deletePaymentTarget = null
                    deletePaymentError = null
                }
            },
            onConfirm = { keepInLedger, reason ->
                isSubmittingPaymentDelete = true
                deletePaymentError = null
                scope.launch {
                    val res = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                        billingRepository.voidOrUnlinkPaymentByTarget(
                            localPaymentId = target.localPayment?.id,
                            serverPaymentId = target.serverPaymentId,
                            keepInLedger = keepInLedger,
                            reason = reason,
                            companyIdHint = activeCompany.id
                        )
                    }
                    if (res.isSuccess) {
                        deletePaymentTarget = null
                        isSubmittingPaymentDelete = false
                        val targetServerId = partyDetail?.customer?.serverContactId?.takeIf { it > 0L }
                        if (targetServerId != null) {
                            customerRepository.fetchCustomerLedger(targetServerId).getOrNull()?.let { serverLedger = it }
                            runCatching { container.apiService.getContactTransactionSummary(targetServerId) }.getOrNull()?.takeIf { it.isSuccessful }?.body()?.counts?.let { serverTxCounts = it }
                        }
                        if (purchaseRepository != null && target.localPayment?.purchaseId != null) {
                            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                                runCatching { purchaseRepository.syncPurchasesWithServer(activeCompany.id) }
                            }
                        }
                        container.feedbackDriver.showToast(
                            if (keepInLedger) "Payment unlinked & saved as advance credit"
                            else "Payment deleted & khata updated"
                        )
                    } else {
                        isSubmittingPaymentDelete = false
                        deletePaymentError = com.digitalchopda.shared.util.humanizeUserError(
                            res.exceptionOrNull()?.message,
                            "Could not process payment action."
                        )
                    }
                }
            }
        )
    }

    if (khataTxToDelete != null) {
        val (ktId, ktEntry) = khataTxToDelete!!
        val isDebitEntry = ktEntry.debit > 0.0
        val origAmt = maxOf(ktEntry.debit, ktEntry.credit)
        var editAmtStr by remember(ktId) { mutableStateOf(origAmt.toString()) }
        var editParticulars by remember(ktId) { mutableStateOf(ktEntry.particulars) }
        var isWorking by remember { mutableStateOf(false) }
        var confirmDelete by remember { mutableStateOf(false) }

        com.digitalchopda.shared.core.designsystem.ChopdaModalDialog(
            onDismissRequest = { if (!isWorking) khataTxToDelete = null },
            title = "Edit or Delete Khata Entry",
            subtitle = if (isDebitEntry) "Credit Given (Debit)" else "Payment Received (Credit)"
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = editAmtStr,
                    onValueChange = { editAmtStr = it },
                    label = { Text("Amount (₹) *") },
                    singleLine = true,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = editParticulars,
                    onValueChange = { editParticulars = it },
                    label = { Text("Particulars / Notes") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = {
                            if (!confirmDelete) {
                                confirmDelete = true
                                return@OutlinedButton
                            }
                            isWorking = true
                            scope.launch {
                                try {
                                    val res = customerRepository.deleteKhataTransaction(ktId)
                                    if (res.isSuccess) {
                                        khataTxToDelete = null
                                        val targetServerId = partyDetail?.customer?.serverContactId?.takeIf { it > 0L }
                                            ?: partyId.takeIf { localPartyDetail == null && it > 0L }
                                        if (targetServerId != null) {
                                            customerRepository.fetchCustomerLedger(targetServerId).getOrNull()?.let { serverLedger = it }
                                        }
                                        container.feedbackDriver.showToast("Khata entry deleted")
                                    } else {
                                        container.feedbackDriver.showToast(
                                            com.digitalchopda.shared.util.humanizeUserError(res.exceptionOrNull()?.message, "Could not delete entry."),
                                            isError = true
                                        )
                                    }
                                } finally {
                                    isWorking = false
                                }
                            }
                        },
                        enabled = !isWorking,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = com.digitalchopda.shared.core.designsystem.DangerRed),
                        modifier = Modifier.weight(1f)
                    ) { Text(if (confirmDelete) "Confirm Delete" else "Delete", fontWeight = FontWeight.Bold) }
                    Button(
                        onClick = {
                            val newAmt = editAmtStr.toDoubleOrNull() ?: 0.0
                            if (newAmt <= 0.0) {
                                container.feedbackDriver.showToast("Enter valid amount")
                                return@Button
                            }
                            isWorking = true
                            scope.launch {
                                try {
                                    val res = customerRepository.updateKhataTransaction(
                                        transactionId = ktId,
                                        amount = newAmt,
                                        entryType = if (isDebitEntry) "debit" else "credit",
                                        particulars = editParticulars.trim().ifBlank { null },
                                        paymentMode = ktEntry.paymentMode.lowercase().ifBlank { "cash" },
                                        notes = null
                                    )
                                    if (res.isSuccess) {
                                        khataTxToDelete = null
                                        val targetServerId = partyDetail?.customer?.serverContactId?.takeIf { it > 0L }
                                            ?: partyId.takeIf { localPartyDetail == null && it > 0L }
                                        if (targetServerId != null) {
                                            customerRepository.fetchCustomerLedger(targetServerId).getOrNull()?.let { serverLedger = it }
                                        }
                                        container.feedbackDriver.showToast("Khata entry updated")
                                    } else {
                                        container.feedbackDriver.showToast(
                                            com.digitalchopda.shared.util.humanizeUserError(res.exceptionOrNull()?.message, "Could not update entry."),
                                            isError = true
                                        )
                                    }
                                } finally {
                                    isWorking = false
                                }
                            }
                        },
                        enabled = !isWorking,
                        colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue),
                        modifier = Modifier.weight(1.3f)
                    ) { Text(if (isWorking) "Saving..." else "Save Changes", color = Color.White, fontWeight = FontWeight.Bold) }
                }
            }
        }
    }

    if (showDeletePartyDialog && partyDetail?.customer != null) {
        val cust = partyDetail.customer
        com.digitalchopda.shared.core.designsystem.ChopdaConfirmDialog(
            onDismissRequest = { showDeletePartyDialog = false },
            title = "Delete ${cust.name}?",
            message = "If this party has existing invoices, payments, or challans, permanent deletion is blocked for accounting integrity.",
            confirmText = "Delete Party",
            isDanger = true,
            onConfirm = {
                showDeletePartyDialog = false
                scope.launch {
                    val res = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                        customerRepository.deleteOrArchiveCustomer(cust.id, archive = false)
                    }
                    if (res.isSuccess) {
                        container.feedbackDriver.showToast(res.getOrNull() ?: "Party deleted")
                        onNavigateBack()
                    } else {
                        val msg = res.exceptionOrNull()?.message ?: "Cannot delete party."
                        if (msg.contains("archive", ignoreCase = true) || msg.contains("transactions", ignoreCase = true)) {
                            archivePromptMessage = msg
                        } else {
                            container.feedbackDriver.showToast(
                                com.digitalchopda.shared.util.humanizeUserError(msg, "Cannot delete party."),
                                isError = true
                            )
                        }
                    }
                }
            }
        )
    }

    if (archivePromptMessage != null && partyDetail?.customer != null) {
        val cust = partyDetail.customer
        com.digitalchopda.shared.core.designsystem.ChopdaConfirmDialog(
            onDismissRequest = { archivePromptMessage = null },
            title = "Cannot Permanently Delete",
            message = archivePromptMessage!!,
            confirmText = "Archive Party",
            isDanger = false,
            onConfirm = {
                archivePromptMessage = null
                scope.launch {
                    val res = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                        customerRepository.deleteOrArchiveCustomer(cust.id, archive = true)
                    }
                    if (res.isSuccess) {
                        container.feedbackDriver.showToast("Party archived")
                        onNavigateBack()
                    } else {
                        container.feedbackDriver.showToast(
                            com.digitalchopda.shared.util.humanizeUserError(res.exceptionOrNull()?.message, "Could not archive party."),
                            isError = true
                        )
                    }
                }
            }
        )
    }

    SubscriptionPlansDialog(
        isOpen = showSubscriptionDialog,
        currentPlanTier = activeCompany.plan,
        firmName = activeCompany.firmName,
        onDismissRequest = { showSubscriptionDialog = false }
    )

    if (showEditPartyDialog && partyDetail?.customer != null) {
        val cust = partyDetail.customer
        AddEditPartyDialog(
            companyId = activeCompany.id,
            party = cust,
            onLookupGstin = { gstin -> customerRepository.lookupGstin(gstin) },
            externalIsSaving = isSavingParty,
            onDismiss = { if (!isSavingParty) showEditPartyDialog = false },
            onSave = { edited ->
                isSavingParty = true
                scope.launch {
                    try {
                        val res = customerRepository.updatePartyDetails(
                            customerId = cust.id,
                            name = edited.name,
                            phone = edited.phone,
                            partyType = edited.partyType,
                            partyTag = edited.partyTag,
                            creditLimit = edited.creditLimit,
                            gstin = edited.gstin,
                            pan = edited.pan,
                            address = edited.address,
                            city = edited.city,
                            state = edited.state,
                            email = edited.email,
                            pincode = edited.pincode,
                            shippingName = edited.shippingName,
                            shippingPhone = edited.shippingPhone,
                            shippingAddress = edited.shippingAddress,
                            shippingCity = edited.shippingCity,
                            shippingState = edited.shippingState,
                            shippingPincode = edited.shippingPincode,
                            creditPeriodDays = edited.creditPeriodDays,
                            overdueInterestRate = edited.overdueInterestRate,
                            openingBalance = edited.openingBalance,
                            openingBalanceType = edited.openingBalanceType
                        )
                        if (res.isSuccess) {
                            showEditPartyDialog = false
                            val targetServerId = cust.serverContactId?.takeIf { it > 0L }
                            if (targetServerId != null) {
                                customerRepository.fetchCustomerLedger(targetServerId).getOrNull()?.let { serverLedger = it }
                            }
                            container.feedbackDriver.showToast("✓ Party details updated")
                        } else {
                            container.feedbackDriver.showToast(
                                com.digitalchopda.shared.util.humanizeUserError(res.exceptionOrNull()?.message, "Could not update party."),
                                isError = true
                            )
                        }
                    } finally {
                        isSavingParty = false
                    }
                }
            }
        )
    }

    ChopdaDocumentProgressOverlay(
        visible = isGeneratingStatementPdf,
        docBadge = "STATEMENT",
        title = "Preparing Account Statement...",
        subtitle = "Loading ledger entries and tax summary",
        onCancel = {
            statementPdfJob?.cancel()
            statementPdfJob = null
            isGeneratingStatementPdf = false
        }
    )
}

@Composable
private fun LedgerRowCard(
    entry: PartyLedgerEntry,
    onClick: (() -> Unit)? = null,
    onVoidPaymentClick: (() -> Unit)? = null,
    voidActionLabel: String = "Void Receipt"
) {
    val isCredit = entry.credit > 0
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
            Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = entry.voucherType.let {
                            if (it.equals("Sales Invoices", ignoreCase = true)) "Sales Invoice"
                            else if (it.equals("Purchase Bills", ignoreCase = true)) "Purchase Bill"
                            else it
                        },
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (isCredit) EmeraldJama else if (entry.debit > 0) RubyUdhar else DarkNavy,
                            fontSize = 13.5.sp
                        )
                    )
                    if (entry.refNumber.isNotBlank()) {
                        Text(
                            text = "• ${entry.refNumber}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TextSubtle,
                                fontSize = 11.sp
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))

                if (entry.allocationsBreakdown.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        entry.allocationsBreakdown.forEach { line ->
                            val isHighlightCredit = line.type == "excess" || line.type == "remaining"
                            val invNo = line.invoiceNumber
                            if (!isHighlightCredit && !invNo.isNullOrBlank() && line.label.contains(invNo)) {
                                val parts = line.label.split(invNo)
                                val annotated = buildAnnotatedString {
                                    append(parts.first())
                                    withStyle(
                                        SpanStyle(
                                            color = BrandPrimaryBlue,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    ) {
                                        append(invNo)
                                    }
                                    if (parts.size > 1) {
                                        append(parts.drop(1).joinToString(invNo))
                                    }
                                }
                                Text(
                                    text = annotated,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = DarkNavy,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 11.5.sp,
                                        lineHeight = 15.5.sp
                                    )
                                )
                            } else {
                                Text(
                                    text = line.label,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = if (isHighlightCredit) EmeraldJama else DarkNavy,
                                        fontWeight = if (isHighlightCredit) FontWeight.SemiBold else FontWeight.Medium,
                                        fontSize = 11.5.sp,
                                        lineHeight = 15.5.sp
                                    )
                                )
                            }
                        }
                    }
                } else {
                    if (!entry.dueDateLabel.isNullOrBlank()) {
                        Text(
                            text = entry.dueDateLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = com.digitalchopda.shared.core.designsystem.WarningAmberInk,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.5.sp
                            ),
                            modifier = Modifier.padding(bottom = 1.dp)
                        )
                    }
                    val isItemizedVoucher = entry.voucherType.contains("Invoice", ignoreCase = true) ||
                        entry.voucherType.contains("Credit Note", ignoreCase = true)
                    val itemLines = if (isItemizedVoucher && entry.particulars.contains("×") && entry.particulars.contains(", ")) {
                        entry.particulars.split(", ").map { it.trim() }.filter { it.isNotEmpty() }
                    } else {
                        emptyList()
                    }
                    if (itemLines.size > 1) {
                        Column(verticalArrangement = Arrangement.spacedBy(1.5.dp)) {
                            itemLines.forEach { itemLine ->
                                Text(
                                    text = itemLine,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = DarkNavy,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 11.5.sp,
                                        lineHeight = 15.sp
                                    )
                                )
                            }
                        }
                    } else {
                        Text(
                            text = entry.particulars,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = DarkNavy,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
                        )
                    }
                }

                if (entry.paymentMode.isNotBlank() && entry.paymentMode != "—") {
                    val prettyMode = entry.paymentMode
                        .trim()
                        .replace('_', ' ')
                        .split(' ')
                        .filter { it.isNotBlank() }
                        .joinToString(" ") { w ->
                            when (w.lowercase()) {
                                "upi", "neft", "rtgs", "imps", "pos", "cod" -> w.uppercase()
                                else -> w.lowercase().replaceFirstChar { it.uppercase() }
                            }
                        }
                    Text(
                        text = "Mode: $prettyMode",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextMuted,
                            fontSize = 10.5.sp
                        ),
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                val dateText = platformFormatDate(entry.date, "dd/MM/yyyy")
                val timeText = if (entry.voucherType.equals("Opening Balance", ignoreCase = true)) {
                    ""
                } else {
                    platformFormatDate(entry.date, "hh:mm a").uppercase()
                }
                val dateTimeLabel = if (timeText.isNotEmpty()) "$dateText • $timeText" else dateText
                Text(
                    text = dateTimeLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TextMuted,
                        fontSize = 10.5.sp
                    ),
                    modifier = Modifier.padding(top = 1.dp)
                )
                    if (onVoidPaymentClick != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = RubyUdhar.copy(alpha = 0.08f),
                            border = androidx.compose.foundation.BorderStroke(0.8.dp, RubyUdhar.copy(alpha = 0.28f)),
                            modifier = Modifier.clickable { onVoidPaymentClick() }
                        ) {
                            Text(
                                text = voidActionLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = RubyUdhar,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 10.sp
                                ),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

            Column(horizontalAlignment = Alignment.End) {
                if (entry.debit > 0) {
                    Text(
                        text = "- ${CurrencyFormatter.formatCurrency(entry.debit)}",
                        textAlign = TextAlign.End,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = RubyUdhar,
                            fontSize = 14.sp,
                            fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                        )
                    )
                }
                if (entry.credit > 0) {
                    Text(
                        text = "+ ${CurrencyFormatter.formatCurrency(entry.credit)}",
                        textAlign = TextAlign.End,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = EmeraldJama,
                            fontSize = 14.sp,
                            fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                        )
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                val formattedBal = when {
                    entry.runningBalance < -0.005 -> "Bal: ${CurrencyFormatter.formatBalance(entry.runningBalance)} Cr"
                    entry.runningBalance > 0.005 -> "Bal: ${CurrencyFormatter.formatBalance(entry.runningBalance)} Dr"
                    else -> "Bal: ₹ 0"
                }
                Text(
                    text = formattedBal,
                    textAlign = TextAlign.End,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TextSubtle,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                    )
                )
            }
        }
    }

@Composable
private fun PartyInvoiceCard(
    invoice: InvoiceEntity,
    onClick: () -> Unit = {},
    onPreviewClick: () -> Unit,
    onPrintClick: () -> Unit,
    onReceivePaymentClick: (() -> Unit)? = null
) {
    val isFullyPaid = invoice.status.equals("PAID", ignoreCase = true) || invoice.balanceDue <= 0.01
    val effectiveStatus = when {
        invoice.balanceDue <= 0.01 || invoice.status.equals("PAID", ignoreCase = true) -> "PAID"
        invoice.paidAmount > 0.0 || invoice.status.equals("PARTIAL", ignoreCase = true) -> "PARTIAL"
        else -> invoice.status.ifBlank { "UNPAID" }
    }
    ChopdaCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        cornerRadius = 16.dp,
        borderColor = ChopdaBorder,
        backgroundColor = ChopdaSurface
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
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = DarkNavy,
                            fontSize = 15.sp
                        )
                    )
                    Text(
                        text = invoice.itemsSummary,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextSubtle,
                            fontSize = 12.sp
                        ),
                        maxLines = 1
                    )
                }

                StatusPill(
                    text = effectiveStatus,
                    textColor = when (effectiveStatus) {
                        "PAID" -> EmeraldJama
                        "PARTIAL" -> BrandPrimaryBlue
                        else -> RubyUdhar
                    },
                    backgroundColor = when (effectiveStatus) {
                        "PAID" -> EmeraldJama.copy(alpha = 0.12f)
                        "PARTIAL" -> BrandPrimaryBlue.copy(alpha = 0.12f)
                        else -> RubyUdhar.copy(alpha = 0.12f)
                    }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = BorderStrokeDark, thickness = 0.8.dp)
            Spacer(modifier = Modifier.height(10.dp))

            // Row 1: Grand Total & Due / Paid Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = CurrencyFormatter.formatCurrency(invoice.grandTotal),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Black,
                        color = DarkNavy,
                        fontSize = 16.sp,
                        fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                    )
                )
                if (!isFullyPaid && invoice.balanceDue > 0.01) {
                    Text(
                        text = "Due: ${CurrencyFormatter.formatCurrency(invoice.balanceDue)}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = RubyUdhar,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                        )
                    )
                } else {
                    Text(
                        text = "✓ Paid in Full",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = EmeraldJama,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Row 2: Equal-width Action Strip (Zero Overlap / Zero Clipping)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!isFullyPaid && invoice.balanceDue > 0.01 && onReceivePaymentClick != null) {
                    Button(
                        onClick = onReceivePaymentClick,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldJama),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowDownward,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Receive", fontSize = 11.5.sp, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                }

                OutlinedButton(
                    onClick = onPreviewClick,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Visibility,
                        contentDescription = null,
                        tint = BrandPrimaryBlue,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("View PDF", fontSize = 11.5.sp, color = BrandPrimaryBlue, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                }

                OutlinedButton(
                    onClick = onPrintClick,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                    modifier = Modifier
                        .weight(0.85f)
                        .height(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Print,
                        contentDescription = null,
                        tint = DarkNavy,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Print", fontSize = 11.5.sp, color = DarkNavy, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                }
            }
        }
    }
}

@Composable
private fun PartyQuotationCard(
    quotation: QuotationEntity,
    onConvertClick: () -> Unit,
    onClick: () -> Unit = {}
) {
    ChopdaCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        cornerRadius = 16.dp,
        borderColor = ChopdaBorder,
        backgroundColor = ChopdaSurface
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = quotation.quotationNumber,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = DarkNavy,
                            fontSize = 15.sp
                        )
                    )
                    Text(
                        text = quotation.itemsSummary,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextSubtle,
                            fontSize = 12.sp
                        ),
                        maxLines = 1
                    )
                }

                StatusPill(
                    text = quotation.status,
                    textColor = BrandPrimaryBlue,
                    backgroundColor = BrandPrimaryBlue.copy(alpha = 0.12f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = BorderStrokeDark, thickness = 0.8.dp)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = CurrencyFormatter.formatINR(quotation.grandTotal),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Black,
                        color = DarkNavy,
                        fontSize = 16.sp
                    )
                )

                Button(
                    onClick = onConvertClick,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue),
                    modifier = Modifier.height(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Transform,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New Bill", fontSize = 11.5.sp, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun PartyDetailField(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = TextSubtle,
                fontSize = 12.sp
            )
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = value,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f, fill = false),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.SemiBold,
                color = DarkNavy,
                fontSize = 13.sp
            )
        )
    }
}

private data class StatementPeriodBounds(
    val fromStr: String?,
    val toStr: String?,
    val minTs: Long?,
    val maxTs: Long?
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomStatementDateDialog(
    initialFrom: String?,
    initialTo: String?,
    onDismiss: () -> Unit,
    onApply: (String?, String?) -> Unit,
    onDownloadPdf: (String?, String?) -> Unit
) {
    val todayStr = remember { platformFormatDate(currentEpochMillis(), "yyyy-MM-dd") }
    var fromDate by remember { mutableStateOf(initialFrom ?: todayStr) }
    var toDate by remember { mutableStateOf(initialTo ?: todayStr) }
    var pickerInitialMs by remember { mutableStateOf<Long?>(null) }
    var pickerMinMs by remember { mutableStateOf<Long?>(null) }
    var pickerMaxMs by remember { mutableStateOf<Long?>(null) }
    var pickerOnPicked by remember { mutableStateOf<((String) -> Unit)?>(null) }

    val parseDayStart: (String) -> Long? = { iso -> platformParseIsoMillis(iso).takeIf { it > 0L } }
    val parseDayEnd: (String) -> Long? = { iso -> platformParseIsoMillis(iso).takeIf { it > 0L }?.let { it + 86_400_000L - 1L } }

    val openDatePicker: (String, Long?, Long?, (String) -> Unit) -> Unit = { currentIso, minMillis, maxMillis, onPicked ->
        val initialMs = platformParseIsoMillis(currentIso).takeIf { it > 0L } ?: currentEpochMillis()
        pickerInitialMs = initialMs
        pickerMinMs = minMillis
        pickerMaxMs = maxMillis
        pickerOnPicked = onPicked
    }

    val formatDisplay: (String) -> String = { iso ->
        val ms = platformParseIsoMillis(iso)
        if (ms > 0L) platformFormatDate(ms, "dd MMM yyyy") else iso
    }

    if (pickerOnPicked != null) {
        val onPicked = pickerOnPicked!!
        val minBound = pickerMinMs
        val maxBound = pickerMaxMs
        val clampedInit = (pickerInitialMs ?: currentEpochMillis())
            .let { if (minBound != null && it < minBound) minBound else it }
            .let { if (maxBound != null && it > maxBound) maxBound else it }
        val pickerState = androidx.compose.material3.rememberDatePickerState(
            initialSelectedDateMillis = clampedInit,
            selectableDates = object : androidx.compose.material3.SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    if (minBound != null && utcTimeMillis < minBound) return false
                    if (maxBound != null && utcTimeMillis > maxBound) return false
                    return true
                }
            }
        )
        androidx.compose.material3.DatePickerDialog(
            onDismissRequest = { pickerOnPicked = null },
            confirmButton = {
                androidx.compose.material3.TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { ms ->
                            onPicked(platformFormatDate(ms, "yyyy-MM-dd"))
                        }
                        pickerOnPicked = null
                    }
                ) { Text("OK", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { pickerOnPicked = null }) {
                    Text("Cancel")
                }
            }
        ) {
            androidx.compose.material3.DatePicker(state = pickerState)
        }
    }

    ChopdaModalDialog(
        onDismissRequest = onDismiss,
        title = "Custom Statement Period",
        subtitle = "Filter transactions & download PDF for any date range",
        icon = Icons.Default.DateRange,
        isBottomSheet = true,
        buttons = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { onApply(null, null) },
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderStrokeDark),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextMuted),
                    modifier = Modifier.weight(0.8f).height(46.dp)
                ) {
                    Text("Reset", color = TextMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(
                    onClick = { onApply(fromDate, toDate) },
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BrandPrimaryBlue.copy(alpha = 0.55f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = BrandPrimaryBlue),
                    modifier = Modifier.weight(1f).height(46.dp)
                ) {
                    Text("Apply Filter", color = BrandPrimaryBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = { onDownloadPdf(fromDate, toDate) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue, contentColor = Color.White),
                    modifier = Modifier.weight(1.1f).height(46.dp)
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("PDF", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    ) {
        Text(
            text = "QUICK PRESETS",
            style = MaterialTheme.typography.labelSmall.copy(
                color = TextSubtle,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            )
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val presets = listOf("Today" to 0, "Yesterday" to -1, "Last 7D" to -7, "Last 90D" to -90)
            presets.forEach { (label, daysOffset) ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ElevatedSlate,
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            val daysBack = if (daysOffset < 0) -daysOffset else 0
                            val (sMs, _) = platformDayWindow(daysBack)
                            val (eMs, _) = platformDayWindow(if (daysOffset == -1) 1 else 0)
                            fromDate = platformFormatDate(sMs, "yyyy-MM-dd")
                            toDate = platformFormatDate(eMs, "yyyy-MM-dd")
                        }
                ) {
                    Text(
                        text = label,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = DarkNavy,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp
                        ),
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = ElevatedSlate,
                border = BorderStroke(1.dp, BorderStrokeDark),
                modifier = Modifier
                    .weight(1f)
                    .clickable {
                        val maxForFrom = parseDayEnd(toDate)
                        openDatePicker(fromDate, null, maxForFrom) { picked ->
                            fromDate = picked
                            if ((parseDayStart(picked) ?: 0L) > (parseDayStart(toDate) ?: Long.MAX_VALUE)) {
                                toDate = picked
                            }
                        }
                    }
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("From Date", style = MaterialTheme.typography.labelSmall, color = TextSubtle)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formatDisplay(fromDate),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = DarkNavy
                        )
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = ElevatedSlate,
                border = BorderStroke(1.dp, BorderStrokeDark),
                modifier = Modifier
                    .weight(1f)
                    .clickable {
                        val minForTo = parseDayStart(fromDate)
                        openDatePicker(toDate, minForTo, null) { picked ->
                            toDate = picked
                            if ((parseDayStart(picked) ?: Long.MAX_VALUE) < (parseDayStart(fromDate) ?: 0L)) {
                                fromDate = picked
                            }
                        }
                    }
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("To Date", style = MaterialTheme.typography.labelSmall, color = TextSubtle)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formatDisplay(toDate),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = DarkNavy
                        )
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun PartyTypeBadge(partyType: String) {
    val normalized = partyType.trim().lowercase()
    val (label, accent) = when (normalized) {
        "supplier", "vendor" -> "Supplier" to BrandPrimaryBlueInk
        "both" -> "Both" to EmeraldJama
        else -> "Customer" to BrandPrimaryBlue
    }
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = accent.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(accent)
            )
            Text(
                text = label,
                maxLines = 1,
                softWrap = false,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = accent,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            )
        }
    }
}

@Composable
private fun PartyFullDetailsContent(
    customer: com.digitalchopda.shared.data.local.entity.CustomerEntity,
    netOutstanding: Double,
    totalBilled: Double,
    totalCollected: Double
) {
    val typeLabel = when (customer.partyType.trim().lowercase()) {
        "supplier", "vendor" -> "Supplier"
        "both" -> "Customer & Supplier"
        else -> "Customer"
    }
    val cityState = listOf(customer.city.trim(), customer.state.trim())
        .filter { it.isNotBlank() }
        .joinToString(", ")
        .ifBlank { "—" }
    val openingText = if (customer.openingBalance != 0.0) {
        val dir = if (customer.openingBalanceType.equals("to_pay", ignoreCase = true)) "To Pay (Cr)" else "To Receive (Dr)"
        "${CurrencyFormatter.formatCurrency(kotlin.math.abs(customer.openingBalance))} ($dir)"
    } else "₹ 0"
    val netBal = netOutstanding
    val netLabel = when {
        netBal > 0 -> "${CurrencyFormatter.formatCurrency(netBal)} (To Receive)"
        netBal < 0 -> "${CurrencyFormatter.formatCurrency(kotlin.math.abs(netBal))} (To Pay)"
        else -> "₹ 0 (Settled)"
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        PartyDetailField(label = "Contact Name", value = customer.name.ifBlank { "—" })
        PartyDetailField(label = "Firm / Company", value = customer.companyName.ifBlank { "—" })
        PartyDetailField(label = "Party Type", value = typeLabel)
        if (customer.partyTag.isNotBlank()) {
            PartyDetailField(label = "Party Tag", value = customer.partyTag)
        }
        PartyDetailField(label = "Phone Number", value = customer.phone.ifBlank { "—" })
        PartyDetailField(label = "GSTIN", value = customer.gstin.ifBlank { "Unregistered" })
        PartyDetailField(label = "PAN", value = customer.pan.ifBlank { "—" })
        PartyDetailField(label = "City / State", value = cityState)
        PartyDetailField(label = "Billing Address", value = customer.address.ifBlank { "—" })
        HorizontalDivider(color = BorderStrokeDark, thickness = 0.8.dp)
        PartyDetailField(label = "Net Outstanding", value = netLabel)
        PartyDetailField(label = "Total Billed", value = CurrencyFormatter.formatCurrency(totalBilled))
        PartyDetailField(label = "Total Collected", value = CurrencyFormatter.formatCurrency(totalCollected))
        PartyDetailField(label = "Opening Balance", value = openingText)
        PartyDetailField(
            label = "Credit Limit",
            value = if (customer.creditLimit > 0) CurrencyFormatter.formatCurrency(customer.creditLimit) else "No Limit"
        )
        PartyDetailField(
            label = "Sync Status",
            value = customer.serverContactId?.takeIf { it > 0L }?.let { "Synced (#$it)" } ?: "Pending Sync"
        )
        if (customer.leadNotes.isNotBlank()) {
            PartyDetailField(label = "Khata Notes", value = customer.leadNotes)
        }
    }
}

@Composable
private fun PartyFullDetailsModal(
    customer: com.digitalchopda.shared.data.local.entity.CustomerEntity,
    netOutstanding: Double,
    totalBilled: Double,
    totalCollected: Double,
    onDismiss: () -> Unit,
    onEditClick: () -> Unit
) {
    ChopdaModalDialog(
        onDismissRequest = onDismiss,
        title = customer.name.ifBlank { "Party Details" },
        subtitle = customer.companyName.takeIf { it.isNotBlank() && it != customer.name } ?: customer.phone,
        icon = Icons.Default.Person,
        isBottomSheet = true,
        buttons = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Close", color = TextMuted, fontWeight = FontWeight.SemiBold)
                }
                Button(
                    onClick = onEditClick,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue),
                    modifier = Modifier.weight(1.2f)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Edit Party", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "COMPLETE PARTY PROFILE",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = BrandPrimaryBlue,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
            )
            PartyTypeBadge(partyType = customer.partyType)
        }
        Spacer(modifier = Modifier.height(12.dp))
        PartyFullDetailsContent(
            customer = customer,
            netOutstanding = netOutstanding,
            totalBilled = totalBilled,
            totalCollected = totalCollected
        )
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun PartyPurchaseBillCard(
    billNumber: String,
    purchaseRef: String,
    summary: String,
    amount: Double,
    status: String,
    dateText: String,
    onClick: (() -> Unit)? = null,
    onPayClick: (() -> Unit)? = null
) {
    val isPaid = status.equals("PAID", ignoreCase = true)
    ChopdaCard(
        modifier = Modifier
            .fillMaxWidth()
            .let { if (onClick != null) it.clickable { onClick() } else it },
        cornerRadius = 16.dp,
        borderColor = ChopdaBorder,
        backgroundColor = ChopdaSurface
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = billNumber,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = DarkNavy,
                            fontSize = 15.sp
                        )
                    )
                    Text(
                        text = "$purchaseRef • $dateText",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextSubtle,
                            fontSize = 11.sp
                        )
                    )
                }

                StatusPill(
                    text = status,
                    textColor = if (isPaid) EmeraldJama else RubyUdhar,
                    backgroundColor = (if (isPaid) EmeraldJama else RubyUdhar).copy(alpha = 0.12f)
                )
            }

            if (summary.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = summary,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = TextMuted,
                        fontSize = 12.sp
                    ),
                    maxLines = 2
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = BorderStrokeDark, thickness = 0.8.dp)
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = CurrencyFormatter.formatCurrency(amount),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Black,
                        color = DarkNavy,
                        fontSize = 16.sp
                    )
                )

                if (onPayClick != null) {
                    Button(
                        onClick = onPayClick,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RubyUdhar),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowUpward,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Pay Supplier", fontSize = 11.5.sp, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                } else {
                    Text(
                        text = "✓ Settled",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = EmeraldJama,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun PartyPurchaseOrderCard(
    po: com.digitalchopda.shared.data.local.entity.PurchaseOrderEntity,
    dateText: String
) {
    val isConverted = po.status.equals("converted", ignoreCase = true) || po.status.equals("approved", ignoreCase = true)
    ChopdaCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 16.dp,
        borderColor = ChopdaBorder,
        backgroundColor = ChopdaSurface
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = po.orderNumber,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = DarkNavy,
                            fontSize = 15.sp
                        )
                    )
                    Text(
                        text = dateText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextSubtle,
                            fontSize = 11.sp
                        )
                    )
                }
                StatusPill(
                    text = po.status.uppercase(),
                    textColor = if (isConverted) EmeraldJama else BrandPrimaryBlue,
                    backgroundColor = (if (isConverted) EmeraldJama else BrandPrimaryBlue).copy(alpha = 0.12f)
                )
            }
            if (!po.notes.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(po.notes, style = MaterialTheme.typography.bodySmall, color = TextMuted, maxLines = 1)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = CurrencyFormatter.formatCurrency(po.totalAmount),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Black,
                    color = DarkNavy,
                    fontSize = 15.sp
                )
            )
        }
    }
}

private data class PartyDeletePaymentTarget(
    val localPayment: PaymentEntity?,
    val serverPaymentId: Long?,
    val receiptNumber: String,
    val amount: Double,
    val paymentMode: String,
    val paidAtMillis: Long?,
    val partyName: String
)
