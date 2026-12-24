package com.digitalchopda.shared.presentation.party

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
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import com.digitalchopda.shared.core.designsystem.EmptyStateCard
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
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
import com.digitalchopda.shared.core.designsystem.getAvatarColors
import com.digitalchopda.shared.core.designsystem.ChopdaCard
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
import com.digitalchopda.shared.core.designsystem.bouncyClick
import com.digitalchopda.shared.core.localization.LocalAppStrings
import com.digitalchopda.shared.network.InstantNetworkSyncMonitor
import com.digitalchopda.shared.data.local.entity.CustomerEntity
import com.digitalchopda.shared.data.repository.CompanyRepository
import com.digitalchopda.shared.data.repository.CustomerRepository
import com.digitalchopda.shared.domain.model.Company
import com.digitalchopda.shared.util.CurrencyFormatter
import kotlinx.coroutines.launch
import kotlin.math.abs


private fun formatCompactSummaryInr(amount: Double): String =
    if (abs(amount) >= 1_00_00_000.0) CurrencyFormatter.formatCompactINR(amount)
    else CurrencyFormatter.formatCurrency(amount)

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

    val allParties by remember(activeCompanyId) { customerRepository.getRecentCustomersForCompany(activeCompanyId) }.collectAsStateWithLifecycle(initialValue = emptyList())
    var nextPartyPage by remember(activeCompanyId) { mutableIntStateOf(1) }
    var hasMorePartyPages by remember(activeCompanyId) { mutableStateOf(true) }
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
    var selectedFilter by remember { mutableStateOf("ALL") } // ALL, CUSTOMERS, SUPPLIERS, TO_RECEIVE, TO_PAY
    var isSyncing by remember { mutableStateOf(false) }
    var showAddPartyDialog by remember { mutableStateOf(false) }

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
    LaunchedEffect(searchQuery, activeCompanyId) {
        kotlinx.coroutines.delay(220L)
        debouncedQuery = searchQuery
        val q = searchQuery.trim()
        if (activeCompanyId > 0L && q.length >= 2) {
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

    fun launchWhatsAppReminder(party: CustomerEntity) {
        val text = "Namaste ${party.name}, gentle reminder regarding your outstanding ledger balance of ${CurrencyFormatter.formatCurrency(party.balance)} with ${activeCompany.firmName}. Kindly clear at your earliest convenience. Thank you!"
        if (!container.shareLauncher.openWhatsApp(party.phone, text)) {
            container.shareLauncher.shareText(text, "Share Ledger Reminder with ${party.name}")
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
                    party.city.lowercase().contains(q)

            if (!matchesQuery) return@filter false

            // Type filter
            when (selectedFilter) {
                "CUSTOMERS" -> party.partyType.equals("customer", ignoreCase = true) || party.partyType.equals("both", ignoreCase = true)
                "SUPPLIERS" -> party.partyType.equals("supplier", ignoreCase = true)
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
                ExtendedFloatingActionButton(
                    onClick = {
                        if (activeCompany.isExpired) {
                            onOpenSubscriptionModal()
                        } else {
                            showAddPartyDialog = true
                        }
                    },
                    containerColor = BrandPrimaryBlue,
                    contentColor = Color.White,
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = strings.addPartyBtn,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    text = {
                        Text(
                            text = strings.addPartyBtn,
                            style = androidx.compose.material3.MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 13.5.sp
                            )
                        )
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .semantics(mergeDescendants = true) { contentDescription = strings.addPartyBtn }
                )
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
                        .clip(RoundedCornerShape(14.dp))
                        .background(MidnightCardSurface)
                        .border(
                            width = if (isReceivableSelected) 1.8.dp else 1.dp,
                            color = if (isReceivableSelected) EmeraldJama else BorderStrokeDark,
                            shape = RoundedCornerShape(14.dp)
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
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(EmeraldJamaBg)
                                    .border(0.8.dp, EmeraldJama.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 6.dp, vertical = 1.5.dp)
                            ) {
                                Text(
                                    text = "$debtorCount ${strings.dueBadgeLabel}",
                                    color = EmeraldJama,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = formatCompactSummaryInr(totalReceivable),
                            style = androidx.compose.material3.MaterialTheme.typography.titleMedium.copy(
                                color = EmeraldJama,
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp
                            ),
                            maxLines = 1,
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
                        .clip(RoundedCornerShape(14.dp))
                        .background(MidnightCardSurface)
                        .border(
                            width = if (isPayableSelected) 1.8.dp else 1.dp,
                            color = if (isPayableSelected) RubyUdhar else BorderStrokeDark,
                            shape = RoundedCornerShape(14.dp)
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
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(RubyUdharBg)
                                    .border(0.8.dp, RubyUdhar.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 6.dp, vertical = 1.5.dp)
                            ) {
                                Text(
                                    text = "$creditorCount ${strings.dueBadgeLabel}",
                                    color = RubyUdhar,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = formatCompactSummaryInr(totalPayable),
                            style = androidx.compose.material3.MaterialTheme.typography.titleMedium.copy(
                                color = RubyUdhar,
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp
                            ),
                            maxLines = 1,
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

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(strings.searchPlaceholder, fontSize = 13.sp, color = TextSubtle) },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = "Search", tint = BrandPrimaryBlue, modifier = Modifier.size(18.dp))
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedContainerColor = MidnightCardSurface,
                    unfocusedContainerColor = MidnightCardSurface,
                    focusedBorderColor = BrandPrimaryBlue,
                    unfocusedBorderColor = BorderStrokeDark
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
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
                    val activeBorderColor = activeBgColor
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) activeBgColor else ElevatedSlate)
                            .border(1.dp, if (isSelected) activeBorderColor else BorderStrokeDark, RoundedCornerShape(10.dp))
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
                            actionText = if (searchQuery.isBlank()) strings.addFirstPartyBtn else null,
                            onActionClick = if (searchQuery.isBlank()) { { if (activeCompany.isExpired) onOpenSubscriptionModal() else showAddPartyDialog = true } } else null
                        )
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = com.digitalchopda.shared.core.designsystem.ChopdaLayoutTokens.FabListBottomPadding)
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
                                }
                            )
                        }
                        if (hasMorePartyPages && searchQuery.isBlank() && selectedFilter == "ALL") {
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

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, BorderStrokeDark, RoundedCornerShape(16.dp))
            .bouncyClick { onClick() },
        color = MidnightCardSurface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar Circle with dynamic color & initials
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(avatarBg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initials,
                    color = avatarText,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            // Details Column with generous typography & metadata spacing
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = party.name,
                    color = TextWhite,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (party.phone.isNotBlank()) {
                        Text(
                            text = party.phone,
                            color = TextMuted,
                            fontSize = 12.sp,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    val cleanCity = party.city.trim().trimEnd(',', ' ')
                    if (cleanCity.isNotBlank()) {
                        if (party.phone.isNotBlank()) {
                            Text(
                                text = "•",
                                color = TextSubtle,
                                fontSize = 11.sp,
                                softWrap = false
                            )
                        }
                        Text(
                            text = cleanCity,
                            color = TextMuted,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }

                    val isSupplier = party.partyType.equals("supplier", ignoreCase = true)
                    val tagText = party.partyTag.ifBlank { if (isSupplier) "Supplier" else "Customer" }
                    if (tagText.isNotBlank()) {
                        if (party.phone.isNotBlank() || cleanCity.isNotBlank()) {
                            Text(
                                text = "•",
                                color = TextSubtle,
                                fontSize = 11.sp,
                                softWrap = false
                            )
                        }
                        ChopdaStatusChip(
                            text = tagText,
                            tone = if (isSupplier) ChopdaTone.WARNING else ChopdaTone.INFO,
                            compact = true
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Pure Balance Hero: Red for Payable, Green for Receivable, Slate for Settled
            val bal = party.balance
            val balColor = when {
                bal > 0.01 -> EmeraldJama
                bal < -0.01 -> RubyUdhar
                else -> TextSubtle
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = CurrencyFormatter.formatCurrency(abs(bal)),
                    color = balColor,
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Icon(
                    Icons.AutoMirrored.Filled.ArrowForwardIos,
                    contentDescription = "View Party",
                    tint = TextSubtle.copy(alpha = 0.6f),
                    modifier = Modifier.size(12.dp)
                )
            }
        }
    }
}
