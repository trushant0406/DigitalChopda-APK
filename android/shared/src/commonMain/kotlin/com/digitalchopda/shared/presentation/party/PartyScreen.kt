package com.digitalchopda.shared.presentation.party

import com.digitalchopda.shared.resources.Res
import com.digitalchopda.shared.resources.illus_empty_parties
import com.digitalchopda.shared.resources.illus_empty_search
import com.digitalchopda.shared.LocalChopdaContainer
import com.digitalchopda.shared.platformLog

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import com.digitalchopda.shared.core.designsystem.EmptyStateCard
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalchopda.shared.core.designsystem.BorderStrokeDark
import kotlinx.coroutines.flow.debounce
import com.digitalchopda.shared.core.designsystem.BrandAccentSoft
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueBorder
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk
import com.digitalchopda.shared.core.designsystem.ChopdaBorder
import com.digitalchopda.shared.core.designsystem.ChopdaBorderSubtle
import com.digitalchopda.shared.core.designsystem.ChopdaLayoutTokens
import com.digitalchopda.shared.core.designsystem.ChopdaPillBadge
import com.digitalchopda.shared.core.designsystem.ChopdaSurface
import com.digitalchopda.shared.core.designsystem.ChopdaSurfaceVariant
import com.digitalchopda.shared.core.designsystem.FONT_FEATURE_TABULAR_NUMBERS
import com.digitalchopda.shared.core.designsystem.getAvatarColors
import com.digitalchopda.shared.core.designsystem.BentoEmeraldTint
import com.digitalchopda.shared.core.designsystem.BentoRoseTint
import com.digitalchopda.shared.core.designsystem.ChopdaUnifiedSearchFilterBar
import com.digitalchopda.shared.core.designsystem.ChopdaCard
import com.digitalchopda.shared.core.designsystem.ChopdaOfflineBanner
import com.digitalchopda.shared.core.designsystem.ChopdaStatusChip
import com.digitalchopda.shared.core.designsystem.ChopdaTone
import com.digitalchopda.shared.core.designsystem.DeepObsidianCanvas
import com.digitalchopda.shared.core.designsystem.ElevatedSlate
import com.digitalchopda.shared.core.designsystem.EmeraldJama
import com.digitalchopda.shared.core.designsystem.EmeraldJamaBg
import com.digitalchopda.shared.core.designsystem.EmeraldJamaInk
import com.digitalchopda.shared.core.designsystem.IconBlueBg
import com.digitalchopda.shared.core.designsystem.IconBlueInk
import com.digitalchopda.shared.core.designsystem.IconEmeraldBg
import com.digitalchopda.shared.core.designsystem.IconEmeraldInk
import com.digitalchopda.shared.core.designsystem.MidnightCardSurface
import com.digitalchopda.shared.core.designsystem.RubyUdhar
import com.digitalchopda.shared.core.designsystem.RubyUdharBg
import com.digitalchopda.shared.core.designsystem.RubyUdharInk
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextPrimary
import com.digitalchopda.shared.core.designsystem.TextSubtle
import com.digitalchopda.shared.core.designsystem.TextWhite
import com.digitalchopda.shared.core.designsystem.bouncyClick
import com.digitalchopda.shared.core.localization.LocalAppStrings
import com.digitalchopda.shared.network.InstantNetworkSyncMonitor
import com.digitalchopda.shared.core.payment.UpiPaymentUtils
import com.digitalchopda.shared.data.local.entity.CustomerEntity
import com.digitalchopda.shared.data.repository.CompanyRepository
import com.digitalchopda.shared.data.repository.CustomerRepository
import com.digitalchopda.shared.domain.model.Company
import com.digitalchopda.shared.util.CurrencyFormatter
import kotlinx.coroutines.launch
import kotlin.math.abs


private fun formatCompactSummaryInr(amount: Double): String =
    CurrencyFormatter.formatCurrency(amount)

private fun getInitials(name: String): String {
    val parts = name.trim().split(com.digitalchopda.shared.util.PhoneSanitizer.WHITESPACE_REGEX)
    return when {
        parts.isEmpty() || parts[0].isEmpty() -> "P"
        parts.size == 1 -> parts[0].take(2).uppercase()
        else -> "${parts[0].first()}${parts[1].first()}".uppercase()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PartyScreen(
    customerRepository: CustomerRepository,
    companyRepository: CompanyRepository,
    billingRepository: com.digitalchopda.shared.data.repository.BillingRepository? = null,
    onNavigateBack: () -> Unit = {},
    onNavigateToPartyDetail: (partyId: Long, initialTab: Int) -> Unit,
    onOpenSubscriptionModal: () -> Unit = {}
) {
    val container = LocalChopdaContainer.current
    val strings = LocalAppStrings.current
    val scope = rememberCoroutineScope()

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

    val allParties by remember(activeCompanyId) { customerRepository.getCustomersForCompany(activeCompanyId) }.collectAsStateWithLifecycle(initialValue = emptyList())
    var nextPartyPage by remember(activeCompanyId) { mutableIntStateOf(1) }
    var hasMorePartyPages by remember(activeCompanyId) { mutableStateOf(allParties.size >= 50) }
    var isLoadingMoreParties by remember(activeCompanyId) { mutableStateOf(false) }
    var dashboardSummary by remember(activeCompanyId) {
        mutableStateOf<com.digitalchopda.shared.network.ApiDashboardSummaryResponse?>(null)
    }

    LaunchedEffect(activeCompanyId) {
        if (activeCompanyId > 0L) {
            dashboardSummary = runCatching {
                (billingRepository ?: container.billingRepository).fetchDashboardSummary()
            }.getOrNull()
        }
    }

    LaunchedEffect(activeCompanyId) {
        if (activeCompanyId > 0L && (allParties.isEmpty() || com.digitalchopda.shared.core.network.SyncCoordinator.shouldSyncScreenEntry("contacts:$activeCompanyId"))) {
            scope.launch(kotlinx.coroutines.Dispatchers.Default) {
                try {
                    val res = customerRepository.syncContactsPage(activeCompanyId, page = 1, limit = 50)
                    if (res.isSuccess) {
                        val (_, hasMore) = res.getOrDefault(0 to false)
                        hasMorePartyPages = hasMore
                        nextPartyPage = 2
                    } else {
                        platformLog("E", "PartyScreen", "Screen-entry contact page 1 sync failed: ${res.exceptionOrNull()?.message}")
                    }
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (e: Exception) {
                    platformLog("E", "PartyScreen", "Screen-entry contact sync error: ${e.message}")
                }
            }
        }
    }

    @OptIn(kotlinx.coroutines.FlowPreview::class)
    LaunchedEffect(activeCompanyId) {
        if (activeCompanyId <= 0L) return@LaunchedEffect
        com.digitalchopda.shared.core.network.SyncCoordinator.events
            .debounce(300L)
            .collect { event ->
                when (event.entity) {
                    "contacts", "parties", "orders", "invoices", "payments", "credit", "credit_notes", "purchases", "businesses" -> {
                        if (com.digitalchopda.shared.core.network.SyncCoordinator.shouldSyncScreenEntry("contacts:$activeCompanyId", minFreshMs = 4_000L)) {
                            try {
                                customerRepository.syncContactsWithServer(activeCompanyId)
                                dashboardSummary = runCatching {
                                    (billingRepository ?: container.billingRepository).fetchDashboardSummary()
                                }.getOrNull() ?: dashboardSummary
                            } catch (e: kotlinx.coroutines.CancellationException) {
                                throw e
                            } catch (_: Exception) {}
                        }
                    }
                }
            }
    }

    var searchQuery by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        val payHint = com.digitalchopda.shared.presentation.voice.VoiceShortcutHandoff.consume("khata_payment_in")
        if (payHint != null) {
            if (!payHint.partyName.isNullOrBlank()) searchQuery = payHint.partyName
            container.feedbackDriver.showToast(
                "Payment In: ${CurrencyFormatter.formatCurrency(payHint.amount ?: 0.0)} ${(payHint.paymentMethod ?: "cash").uppercase()} from ${payHint.partyName ?: "party"}"
            )
        }
    }
    var selectedFilter by remember { mutableStateOf("ALL") } // ALL, CUSTOMERS, SUPPLIERS, TO_RECEIVE, TO_PAY
    var isSyncing by remember { mutableStateOf(false) }
    var showAddPartyDialog by remember { mutableStateOf(false) }
    var reminderTargetParty by remember { mutableStateOf<CustomerEntity?>(null) }

    val listState = rememberLazyListState()
    val focusManager = LocalFocusManager.current
    LaunchedEffect(listState.isScrollInProgress) {
        if (listState.isScrollInProgress) {
            focusManager.clearFocus()
        }
    }

    val isOnline by InstantNetworkSyncMonitor.isOnline.collectAsStateWithLifecycle()
    val isSyncingOutbox by InstantNetworkSyncMonitor.isSyncing.collectAsStateWithLifecycle()
    val pendingSyncCount by remember(activeCompanyId) {
        container.billingRepository.observePendingSyncCount(activeCompanyId)
    }.collectAsStateWithLifecycle(initialValue = 0)

    fun triggerSync() {
        if (isSyncing) return
        scope.launch {
            isSyncing = true
            try {
                // refreshAllDomainData pushes pending outbox mutations and pulls fresh state in one lock-guarded pass
                // (with its own parallel fallback including syncContactsWithServer).
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                    container.refreshAllDomainData(activeCompany.id)
                }
                dashboardSummary = runCatching {
                    (billingRepository ?: container.billingRepository).fetchDashboardSummary()
                }.getOrNull() ?: dashboardSummary
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                container.feedbackDriver.showToast(
                    com.digitalchopda.shared.util.humanizeUserError(e.message, "Cannot reach server to refresh parties."),
                    isError = true
                )
            } finally {
                isSyncing = false
            }
        }
    }

    var debouncedQuery by remember { mutableStateOf("") }
    var remoteSearchedParties by remember(activeCompanyId) { mutableStateOf<List<CustomerEntity>>(emptyList()) }
    var isSearchingRemoteParties by remember(activeCompanyId) { mutableStateOf(false) }
    LaunchedEffect(searchQuery, activeCompanyId, allParties) {
        kotlinx.coroutines.delay(120L)
        debouncedQuery = searchQuery
        val q = searchQuery.trim()
        val hasLocalMatch = q.isNotEmpty() && allParties.any {
            it.name.contains(q, ignoreCase = true) ||
                it.phone.contains(q) ||
                it.city.contains(q, ignoreCase = true) ||
                it.gstin.contains(q, ignoreCase = true)
        }
        // Offline-first: only hit server search when local Room DB has 0 matches
        if (activeCompanyId > 0L && q.length >= 2 && !hasLocalMatch) {
            isSearchingRemoteParties = true
            try {
                remoteSearchedParties = customerRepository.searchContactsRemote(activeCompanyId, q)
            } finally {
                isSearchingRemoteParties = false
            }
        } else {
            remoteSearchedParties = emptyList()
            isSearchingRemoteParties = false
        }
    }

    // Filter parties (merges local Room cache with live server search results for 100k+ scale)
    val filteredParties = remember(allParties, remoteSearchedParties, debouncedQuery, selectedFilter) {
        val q = debouncedQuery.trim().lowercase()
        val baseList = if (q.length >= 2 && remoteSearchedParties.isNotEmpty()) {
            val localByServerId = allParties.filter { it.serverContactId != null }.associateBy { it.serverContactId!! }
            val seenServerIds = HashSet<Long>()
            val merged = ArrayList<CustomerEntity>()
            allParties.forEach { p ->
                val srvId = p.serverContactId
                if (srvId != null) seenServerIds.add(srvId)
                merged.add(p)
            }
            remoteSearchedParties.forEach { rp ->
                val srvId = rp.serverContactId
                if (srvId != null && seenServerIds.add(srvId)) {
                    merged.add(localByServerId[srvId] ?: rp)
                } else if (srvId == null) {
                    merged.add(rp)
                }
            }
            merged
        } else {
            allParties
        }
        baseList.filter { party ->
            // Search query filter
            val matchesQuery = q.isEmpty() ||
                    party.name.lowercase().contains(q) ||
                    party.phone.contains(q) ||
                    party.city.lowercase().contains(q) ||
                    party.gstin.lowercase().contains(q)

            if (!matchesQuery) return@filter false

            // Type filter
            when (selectedFilter) {
                "CUSTOMERS" -> party.partyType.equals("customer", ignoreCase = true) || party.partyType.equals("both", ignoreCase = true)
                "SUPPLIERS" -> party.partyType.equals("supplier", ignoreCase = true) || party.partyType.equals("vendor", ignoreCase = true) || party.partyType.equals("both", ignoreCase = true)
                "TO_RECEIVE" -> party.balance > 0.01
                "TO_PAY" -> party.balance < -0.01
                else -> true
            }
        }
    }

    // Totals calculations (prefer authoritative server totals when available, with clean local fallback)
    val localReceivable = remember(allParties) {
        allParties.filter { it.balance > 0.01 }.sumOf { it.balance }
    }
    val localPayable = remember(allParties) {
        allParties.filter { it.balance < -0.01 }.sumOf { abs(it.balance) }
    }
    val localDebtorCount = remember(allParties) {
        allParties.count { it.balance > 0.01 }
    }
    val localCreditorCount = remember(allParties) {
        allParties.count { it.balance < -0.01 }
    }
    val totalReceivable = dashboardSummary?.totalReceivable ?: localReceivable
    val totalPayable = dashboardSummary?.totalPayable ?: localPayable
    val debtorCount = dashboardSummary?.receivablePartiesCount ?: localDebtorCount
    val creditorCount = dashboardSummary?.payablePartiesCount ?: localCreditorCount
    val totalPartyCount = dashboardSummary?.totalParties?.takeIf { it > 0 } ?: allParties.size

    Scaffold(
        containerColor = DeepObsidianCanvas,
        contentWindowInsets = com.digitalchopda.shared.core.designsystem.ChopdaLayoutTokens.nestedTabScaffoldInsets(),
        topBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
            TopAppBar(
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = strings.tabParties,
                                style = androidx.compose.material3.MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    fontSize = 17.sp
                                )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            ChopdaStatusChip(
                                text = "$totalPartyCount",
                                tone = ChopdaTone.INFO,
                                compact = true
                            )
                        }
                        Text(
                            text = "${activeCompany.firmName.ifBlank { "DigitalChopda" }} • ${strings.ledgerManagementSubtitle}",
                            style = androidx.compose.material3.MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 11.5.sp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MidnightCardSurface
                )
            )
            HorizontalDivider(color = BorderStrokeDark, thickness = 0.8.dp)
            }
        },
        floatingActionButton = {
            if (filteredParties.isNotEmpty()) {
                FloatingActionButton(
                    onClick = {
                        if (activeCompany.isExpired) {
                            onOpenSubscriptionModal()
                        } else {
                            showAddPartyDialog = true
                        }
                    },
                    containerColor = BrandPrimaryBlue,
                    contentColor = Color.White,
                    shape = CircleShape,
                    elevation = FloatingActionButtonDefaults.elevation(
                        defaultElevation = 4.dp,
                        pressedElevation = 6.dp
                    ),
                    modifier = Modifier
                        .size(56.dp)
                        .semantics { contentDescription = strings.addPartyBtn }
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = strings.addPartyBtn,
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(start = 16.dp, end = 16.dp, top = 8.dp)
        ) {
            if (!isOnline) {
                ChopdaOfflineBanner(
                    visible = true,
                    pendingCount = pendingSyncCount,
                    modifier = Modifier.padding(bottom = 10.dp)
                )
            }
            // 🔱 DUAL VAULT BENTO COCKPIT: YOU'LL GET & YOU'LL GIVE (MERGED CHOPDA LEDGER)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Card 1: You'll Get (Receivable)
                val isReceivableSelected = selectedFilter == "TO_RECEIVE"
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(BentoEmeraldTint)
                        .border(
                            width = if (isReceivableSelected) 1.8.dp else 1.dp,
                            color = if (isReceivableSelected) EmeraldJama else EmeraldJama.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable {
                            selectedFilter = if (selectedFilter == "TO_RECEIVE") "ALL" else "TO_RECEIVE"
                        }
                        .padding(horizontal = 12.dp, vertical = 11.dp)
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = strings.youWillGet,
                                style = androidx.compose.material3.MaterialTheme.typography.labelSmall.copy(
                                    color = TextMuted,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.5.sp,
                                    letterSpacing = 0.5.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(EmeraldJamaBg)
                                    .border(0.8.dp, EmeraldJamaInk.copy(alpha = 0.30f), CircleShape)
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "$debtorCount ${strings.dueBadgeLabel}",
                                    color = EmeraldJamaInk,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = formatCompactSummaryInr(totalReceivable),
                            style = androidx.compose.material3.MaterialTheme.typography.titleMedium.copy(
                                color = EmeraldJamaInk,
                                fontWeight = FontWeight.Black,
                                fontSize = 17.sp,
                                lineHeight = 20.sp,
                                fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                            ),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = strings.customerBalancesUdhar,
                            style = androidx.compose.material3.MaterialTheme.typography.bodySmall.copy(
                                color = TextSubtle,
                                fontSize = 10.5.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Card 2: You'll Give (Payable)
                val isPayableSelected = selectedFilter == "TO_PAY"
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(BentoRoseTint)
                        .border(
                            width = if (isPayableSelected) 1.8.dp else 1.dp,
                            color = if (isPayableSelected) RubyUdhar else RubyUdhar.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable {
                            selectedFilter = if (selectedFilter == "TO_PAY") "ALL" else "TO_PAY"
                        }
                        .padding(horizontal = 12.dp, vertical = 11.dp)
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = strings.youWillGive,
                                style = androidx.compose.material3.MaterialTheme.typography.labelSmall.copy(
                                    color = TextMuted,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.5.sp,
                                    letterSpacing = 0.5.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(RubyUdharBg)
                                    .border(0.8.dp, RubyUdharInk.copy(alpha = 0.30f), CircleShape)
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "$creditorCount ${strings.dueBadgeLabel}",
                                    color = RubyUdharInk,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = formatCompactSummaryInr(totalPayable),
                            style = androidx.compose.material3.MaterialTheme.typography.titleMedium.copy(
                                color = RubyUdharInk,
                                fontWeight = FontWeight.Black,
                                fontSize = 17.sp,
                                lineHeight = 20.sp,
                                fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                            ),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = strings.supplierBalancesJama,
                            style = androidx.compose.material3.MaterialTheme.typography.bodySmall.copy(
                                color = TextSubtle,
                                fontSize = 10.5.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Unified Search & Filter Bar
            ChopdaUnifiedSearchFilterBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = strings.searchPlaceholder,
                activeFilterCount = if (selectedFilter != "ALL") 1 else 0,
                onFilterClick = {
                    val order = listOf("ALL", "TO_RECEIVE", "TO_PAY", "CUSTOMERS", "SUPPLIERS")
                    val nextIdx = (order.indexOf(selectedFilter) + 1) % order.size
                    selectedFilter = order[nextIdx]
                }
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Filter Chips (LazyRow supporting All, To Receive, To Pay, Customers, Suppliers)
            val filters = listOf(
                "ALL" to "${strings.filterAll} ($totalPartyCount)",
                "TO_RECEIVE" to "${strings.filterJama} ($debtorCount)",
                "TO_PAY" to "${strings.filterUdhar} ($creditorCount)",
                "CUSTOMERS" to strings.filterCustomers,
                "SUPPLIERS" to strings.filterSuppliers
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(
                    items = filters,
                    key = { it.first }
                ) { (key, label) ->
                        val isSelected = selectedFilter == key
                        val activeBgColor = when (key) {
                            "TO_RECEIVE" -> EmeraldJama
                            "TO_PAY" -> RubyUdhar
                            else -> BrandPrimaryBlue
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (isSelected) activeBgColor else ChopdaSurfaceVariant)
                                .border(1.dp, if (isSelected) activeBgColor else ChopdaBorder, CircleShape)
                                .clickable { selectedFilter = key }
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                        Text(
                            text = label,
                            color = if (isSelected) Color.White else TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Party List with Pull-to-Refresh (manual user gesture only)
            PullToRefreshBox(
                isRefreshing = isSyncing,
                onRefresh = { triggerSync() },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                if (filteredParties.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        contentAlignment = Alignment.Center
                    ) {
                        EmptyStateCard(
                            title = if (searchQuery.isNotBlank()) "${strings.noPartyMatchingTitle} '$searchQuery'" else strings.noPartiesYetTitle,
                            subtitle = if (searchQuery.isNotBlank()) strings.tryCheckingSpellingSubtitle else strings.noPartiesYetSubtitle,
                            icon = Icons.Default.People,
                            illustration = if (searchQuery.isNotBlank()) Res.drawable.illus_empty_search else Res.drawable.illus_empty_parties,
                            actionText = if (searchQuery.isBlank()) strings.addFirstPartyBtn else null,
                            onActionClick = if (searchQuery.isBlank()) { { if (activeCompany.isExpired) onOpenSubscriptionModal() else showAddPartyDialog = true } } else null
                        )
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 104.dp)
                    ) {
                        items(filteredParties, key = { p -> p.serverContactId?.let { "s_$it" } ?: "l_${p.id}" }, contentType = { "party" }) { party ->
                            PartyCardItem(
                                party = party,
                                onClick = {
                                    if (party.id > 0L) {
                                        onNavigateToPartyDetail(party.id, 0)
                                    } else {
                                        scope.launch {
                                            val cached = customerRepository.ensureCustomerCachedInRoom(activeCompanyId, party)
                                            onNavigateToPartyDetail(cached.id, 0)
                                        }
                                    }
                                },
                                onWhatsAppClick = if (party.balance > 0.01) {
                                    { reminderTargetParty = party }
                                } else null
                            )
                        }
                        if (hasMorePartyPages && searchQuery.isBlank()) {
                            item(key = "parties_load_more", contentType = "footer") {
                                LaunchedEffect(nextPartyPage, activeCompanyId) {
                                    if (!isLoadingMoreParties && activeCompanyId > 0L) {
                                        isLoadingMoreParties = true
                                        try {
                                            val pageToLoad = if (nextPartyPage == 1 && allParties.size >= 50) 2 else nextPartyPage
                                            val res = customerRepository.syncContactsPage(activeCompanyId, page = pageToLoad, limit = 50)
                                            if (res.isSuccess) {
                                                val (count, hasMore) = res.getOrDefault(0 to false)
                                                hasMorePartyPages = hasMore && count > 0
                                                if (count > 0) nextPartyPage = pageToLoad + 1
                                            }
                                        } finally {
                                            isLoadingMoreParties = false
                                        }
                                    }
                                }
                                if (isLoadingMoreParties) {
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
                            }
                        }
                    }
                }
            }
        }
    }

    // Quick Reminder Dialog triggered from a Party card's Remind pill
    reminderTargetParty?.let { target ->
        PaymentReminderDialog(
            partyName = target.companyName.ifBlank { target.name },
            partyPhone = target.phone,
            outstandingAmount = target.balance.coerceAtLeast(0.0),
            activeCompany = activeCompany,
            onDismiss = { reminderTargetParty = null }
        )
    }

    // Add Party Dialog
    if (showAddPartyDialog) {
        var isSavingParty by remember { mutableStateOf(false) }
        AddEditPartyDialog(
            companyId = activeCompany.id,
            onLookupGstin = { gstin -> customerRepository.lookupGstin(gstin) },
            externalIsSaving = isSavingParty,
            onDismiss = { if (!isSavingParty) showAddPartyDialog = false },
            onSave = { newParty ->
                if (activeCompany.isExpired) {
                    showAddPartyDialog = false
                    onOpenSubscriptionModal()
                } else {
                    isSavingParty = true
                    scope.launch {
                        try {
                            val res = customerRepository.createParty(newParty)
                            if (res.isSuccess) {
                                showAddPartyDialog = false
                                container.feedbackDriver.showToast("✓ Party '${newParty.name}' added")
                                customerRepository.syncContactsWithServer(activeCompany.id)
                                dashboardSummary = runCatching {
                                    (billingRepository ?: container.billingRepository).fetchDashboardSummary()
                                }.getOrNull() ?: dashboardSummary
                            } else {
                                container.feedbackDriver.showToast(
                                    com.digitalchopda.shared.util.humanizeUserError(res.exceptionOrNull()?.message, "Could not save party. Please try again."),
                                    isError = true
                                )
                            }
                        } finally {
                            isSavingParty = false
                        }
                    }
                }
            }
        )
    }
}

@Composable
fun PartyCardItem(
    party: CustomerEntity,
    onClick: () -> Unit,
    onWhatsAppClick: (() -> Unit)? = null,
    onPaymentClick: (() -> Unit)? = null
) {
    val (avatarBg, avatarText) = remember(party.name) { getAvatarColors(party.name) }
    val initials = remember(party.name) { getInitials(party.name) }
    val cleanCity = remember(party.city) { party.city.trim().trimEnd(',', ' ') }
    val metaLine = remember(party.phone, cleanCity) {
        listOf(party.phone.trim(), cleanCity)
            .filter { it.isNotBlank() }
            .joinToString(" • ")
    }
    val isSupplier = party.partyType.equals("supplier", ignoreCase = true) ||
        party.partyType.equals("vendor", ignoreCase = true)
    val isBoth = party.partyType.equals("both", ignoreCase = true)
    val typeLabel = when {
        isBoth -> "Customer & Supplier"
        isSupplier -> "Supplier"
        else -> "Customer"
    }
    val rawTag = party.partyTag.trim()
    val hasCustomTag = rawTag.isNotBlank() &&
        !rawTag.equals("active party", ignoreCase = true) &&
        !rawTag.equals("active", ignoreCase = true) &&
        !rawTag.equals(typeLabel, ignoreCase = true)

    val bal = party.balance
    val balColor = when {
        bal > 0.01 -> EmeraldJamaInk
        bal < -0.01 -> RubyUdharInk
        else -> TextSubtle
    }
    val balStatusLabel = when {
        bal > 0.01 -> "To Receive"
        bal < -0.01 -> "To Pay"
        else -> "No Dues"
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, ChopdaBorder, RoundedCornerShape(16.dp))
            .bouncyClick { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = ChopdaSurface,
        tonalElevation = 0.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Row 1: Rounded-square avatar, name + phone/city, bold tabular ₹ balance & status
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(avatarBg),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        color = avatarText,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = party.name,
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (metaLine.isNotBlank()) {
                        Text(
                            text = metaLine,
                            color = TextSubtle,
                            fontSize = 11.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = if (abs(bal) <= 0.01) "₹ 0" else CurrencyFormatter.formatCurrency(abs(bal)),
                        color = balColor,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.End,
                        maxLines = 2,
                        style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                    )
                    Text(
                        text = balStatusLabel,
                        color = balColor,
                        fontSize = 11.sp,
                        fontWeight = if (abs(bal) > 0.01) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1
                    )
                }
            }

            HorizontalDivider(
                color = ChopdaBorderSubtle,
                thickness = 1.dp,
                modifier = Modifier.padding(horizontal = 14.dp)
            )

            // Row 2: Compact metadata micro-badges + Remind / Passbook action pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isSupplier || isBoth || hasCustomTag) {
                        ChopdaPillBadge(
                            text = if (hasCustomTag) rawTag else typeLabel,
                            containerColor = if (isSupplier) RubyUdharBg else IconBlueBg,
                            contentColor = if (isSupplier) RubyUdharInk else IconBlueInk
                        )
                    } else {
                        ChopdaPillBadge(
                            text = typeLabel,
                            containerColor = ChopdaSurfaceVariant,
                            contentColor = TextMuted
                        )
                    }
                    if (party.gstin.isNotBlank()) {
                        ChopdaPillBadge(
                            text = "GST",
                            containerColor = IconBlueBg,
                            contentColor = IconBlueInk
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                if (bal > 0.01 && onWhatsAppClick != null) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(IconEmeraldBg)
                            .clickable(onClick = onWhatsAppClick)
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Chat,
                            contentDescription = "Remind on WhatsApp",
                            tint = IconEmeraldInk,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "Remind",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = IconEmeraldInk,
                            maxLines = 1
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(ChopdaSurfaceVariant)
                            .clickable(onClick = onClick)
                            .padding(start = 10.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Passbook",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextMuted,
                            maxLines = 1
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = TextSubtle,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}
