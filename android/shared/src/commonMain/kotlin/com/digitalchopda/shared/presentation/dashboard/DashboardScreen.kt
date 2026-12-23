package com.digitalchopda.shared.presentation.dashboard

import com.digitalchopda.shared.LocalChopdaContainer
import com.digitalchopda.shared.platformCurrentHourOfDay
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.digitalchopda.shared.core.designsystem.ThemeManager
import com.digitalchopda.shared.core.designsystem.ChopdaModalDialog
import com.digitalchopda.shared.core.designsystem.EnterpriseHeroHeaderBand
import com.digitalchopda.shared.core.designsystem.EnterpriseMetricQuadrantCard
import com.digitalchopda.shared.core.designsystem.EnterpriseMetricCell
import com.digitalchopda.shared.core.designsystem.EnterprisePillActionStrip
import com.digitalchopda.shared.core.designsystem.EnterprisePillAction
import com.digitalchopda.shared.core.designsystem.EnterpriseChartPoint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalchopda.shared.core.designsystem.AccentIndigo
import com.digitalchopda.shared.core.designsystem.BorderStrokeDark
import com.digitalchopda.shared.core.designsystem.BrandAccentSoft
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueBorder
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk
import com.digitalchopda.shared.core.designsystem.ChopdaOfflineBanner
import com.digitalchopda.shared.core.designsystem.ChopdaSecondaryTonalButton
import com.digitalchopda.shared.core.designsystem.ChopdaTone
import com.digitalchopda.shared.core.designsystem.DangerRed
import com.digitalchopda.shared.core.designsystem.DarkNavy
import com.digitalchopda.shared.core.designsystem.DeepObsidianCanvas
import com.digitalchopda.shared.core.designsystem.ElectricBrandCyan
import com.digitalchopda.shared.core.designsystem.ElevatedSlate
import com.digitalchopda.shared.core.designsystem.EmeraldJama
import com.digitalchopda.shared.core.designsystem.EmeraldJamaBg
import com.digitalchopda.shared.core.designsystem.MidnightCardSurface
import com.digitalchopda.shared.core.designsystem.ModalScrimColor
import com.digitalchopda.shared.core.designsystem.RubyUdhar
import com.digitalchopda.shared.core.designsystem.RubyUdharBg
import com.digitalchopda.shared.core.designsystem.RubyUdharBorder
import com.digitalchopda.shared.core.designsystem.RubyUdharInk
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextPrimary
import com.digitalchopda.shared.core.designsystem.TextSubtle
import com.digitalchopda.shared.core.designsystem.TextWhite
import com.digitalchopda.shared.core.designsystem.WarningAmber
import com.digitalchopda.shared.core.designsystem.WarningAmberBg
import com.digitalchopda.shared.core.designsystem.WhatsAppGreen
import com.digitalchopda.shared.core.designsystem.bouncyClick
import com.digitalchopda.shared.core.localization.LocalAppStrings
import com.digitalchopda.shared.network.InstantNetworkSyncMonitor
import com.digitalchopda.shared.data.repository.BillingRepository
import com.digitalchopda.shared.data.repository.CompanyRepository
import com.digitalchopda.shared.data.repository.CustomerRepository
import com.digitalchopda.shared.data.repository.ProductRepository
import com.digitalchopda.shared.domain.model.formatQuantity
import com.digitalchopda.shared.presentation.settings.CompanySwitchSheet
import com.digitalchopda.shared.util.CurrencyFormatter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * 🏛️ CHOPDA COMMAND CENTER (Executive Dashboard)
 *
 * Fuses Zoho Books mobile ergonomics (Aging drilldown sheets, overdue cards,
 * horizontal quick create bar) with Web Dashboard intelligence (Business brand hero,
 * Bezier cash flow chart, Urgent follow-ups hub with WhatsApp/Call/Settle, and Spotlight cards).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    companyRepository: CompanyRepository,
    billingRepository: BillingRepository,
    customerRepository: CustomerRepository,
    productRepository: ProductRepository? = null,
    onNavigateToParty: () -> Unit = {},
    onNavigateToBilling: () -> Unit = {},
    onNavigateToStock: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {},
    onNavigateToCreateInvoice: (mode: String, editId: Long) -> Unit = { _, _ -> },
    onNavigateToRecordPurchase: () -> Unit = {},
    onNavigateToPartyDetail: (partyId: Long, initialTab: Int) -> Unit = { _, _ -> },
    onNavigateToDocumentDetail: (docType: String, docId: Long) -> Unit = { _, _ -> },
    onNavigateToCashAndBank: () -> Unit = {},
    onNavigateToGst: () -> Unit = {},
    onOpenSubscriptionModal: () -> Unit = {},
    showBottomDock: Boolean = false,
    container: com.digitalchopda.shared.ChopdaAppContainer = LocalChopdaContainer.current,
    viewModel: DashboardViewModel = androidx.lifecycle.viewmodel.compose.viewModel {
        DashboardViewModel(companyRepository, billingRepository, customerRepository, productRepository, container.tokenStorage)
    }
) {
    val scope = rememberCoroutineScope()
    LaunchedEffect(viewModel, container) {
        viewModel.onFullSyncRequested = { companyId ->
            container.refreshAllDomainData(companyId, force = true)
        }
    }
    val strings = LocalAppStrings.current
    val clipboardManager = LocalClipboardManager.current
    val haptic = LocalHapticFeedback.current

    val activeCompany by viewModel.activeCompany.collectAsStateWithLifecycle()
    val receivablesAging by viewModel.receivablesAging.collectAsStateWithLifecycle()
    val payablesAging by viewModel.payablesAging.collectAsStateWithLifecycle()
    val overdueInvoicesCount by viewModel.overdueInvoicesCount.collectAsStateWithLifecycle()
    val overdueBillsCount by viewModel.overdueBillsCount.collectAsStateWithLifecycle()
    val selectedPeriod by viewModel.selectedPeriod.collectAsStateWithLifecycle()
    val revenueChartData by viewModel.revenueChartData.collectAsStateWithLifecycle()
    val urgentFollowups by viewModel.urgentFollowups.collectAsStateWithLifecycle()
    val lowStockList by viewModel.lowStockList.collectAsStateWithLifecycle()
    val topCustomers by viewModel.topCustomers.collectAsStateWithLifecycle()
    val topDebtors by viewModel.topDebtors.collectAsStateWithLifecycle()
    val topProducts by viewModel.topProducts.collectAsStateWithLifecycle()

    val pendingSyncCount by remember(activeCompany.id) {
        billingRepository.observePendingSyncCount(activeCompany.id)
    }.collectAsStateWithLifecycle(initialValue = 0)
    val isOnline by InstantNetworkSyncMonitor.isOnline.collectAsStateWithLifecycle()
    val isSyncingOutbox by InstantNetworkSyncMonitor.isSyncing.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isSyncing.collectAsStateWithLifecycle()

    // Sheet States
    var showCompanySheet by remember { mutableStateOf(false) }
    var activeAgingSheet by remember { mutableStateOf<String?>(null) } // "receivables" or "payables"
    var showQuickVoucherSheet by remember { mutableStateOf(false) }
    var showRemindDuesModal by remember { mutableStateOf(false) }
    var voucherPreFillParty by remember { mutableStateOf("") }
    var voucherPreFillAmount by remember { mutableStateOf("") }
    var voucherPreFillIsJama by remember { mutableStateOf(true) }

    fun sendWhatsAppReminder(customerName: String, phone: String, amount: Double) {
        val message = com.digitalchopda.shared.core.payment.UpiPaymentUtils.buildWhatsAppReminderMessage(
            customerName = customerName,
            firmName = activeCompany.firmName,
            amount = amount,
            upiVpa = activeCompany.upiVpa
        )
        com.digitalchopda.shared.core.payment.UpiPaymentUtils.launchWhatsApp(
            shareLauncher = container.shareLauncher,
            phoneNumber = phone,
            message = message
        )
    }

    fun callParty(phone: String) {
        if (!container.shareLauncher.openDialer(phone)) {
            container.feedbackDriver.showToast("Could not open dialer for $phone")
        }
    }

    fun sendAllReminders() {
        showRemindDuesModal = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepObsidianCanvas)
    ) {
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = { viewModel.syncData() },
            modifier = Modifier.fillMaxSize()
        ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                bottom = if (showBottomDock) 92.dp else com.digitalchopda.shared.core.designsystem.ChopdaLayoutTokens.TabListBottomPadding
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Matte Navy Enterprise Hero Header Band (Full-Bleed)
            item {
                EnterpriseHeroHeaderBand(
                    firmName = activeCompany.firmName.ifBlank { "DigitalChopda" },
                    heroLabel = "Billed Volume",
                    heroValue = CurrencyFormatter.formatCurrency(revenueChartData.totalBilled),
                    heroBadgeText = "${CurrencyFormatter.formatCurrency(revenueChartData.totalCollected)} collected",
                    primaryActionLabel = "+ Fast Bill",
                    secondaryActionLabel = "Remind Dues",
                    onCompanyClick = { showCompanySheet = true },
                    onPrimaryAction = {
                        if (activeCompany.isExpired) onOpenSubscriptionModal()
                        else onNavigateToCreateInvoice("invoice", 0L)
                    },
                    onSecondaryAction = { sendAllReminders() }
                )
            }

            // 1.2 Offline Connectivity Banner (only visible when disconnected)
            if (!isOnline) {
                item {
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        ChopdaOfflineBanner(
                            visible = true,
                            pendingCount = pendingSyncCount
                        )
                    }
                }
            }

            // 1.5 Fuel Gauge: Expired Trial Alert Banner
            if (activeCompany.isExpired) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(RubyUdharBg)
                            .border(1.dp, RubyUdharBorder, RoundedCornerShape(12.dp))
                            .clickable { onOpenSubscriptionModal() }
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "Workspace plan inactive. Manage your plan on your DigitalChopda web account.",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = RubyUdharInk
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "View Plan",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = RubyUdharInk
                            )
                        }
                    }
                }
            }

            // 2. Unified Enterprise 2x2 Financial Quadrant Card
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    EnterpriseMetricQuadrantCard(
                        topLeft = EnterpriseMetricCell(
                            label = "Receivables",
                            value = CurrencyFormatter.formatCurrency(receivablesAging.total),
                            valueColor = EmeraldJama,
                            onClick = { activeAgingSheet = "receivables" }
                        ),
                        topRight = EnterpriseMetricCell(
                            label = "Payables",
                            value = CurrencyFormatter.formatCurrency(payablesAging.total),
                            valueColor = RubyUdhar,
                            onClick = { activeAgingSheet = "payables" }
                        ),
                        bottomLeft = EnterpriseMetricCell(
                            label = "Overdue Invoices",
                            value = "$overdueInvoicesCount",
                            onClick = onNavigateToBilling
                        ),
                        bottomRight = EnterpriseMetricCell(
                            label = "Overdue Bills",
                            value = "$overdueBillsCount",
                            onClick = { activeAgingSheet = "payables" }
                        )
                    )
                }
            }

            // 3. Sleek Pill Quick-Action Strip
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    EnterprisePillActionStrip(
                        actions = listOf(
                            EnterprisePillAction("+ Party") { onNavigateToParty() },
                            EnterprisePillAction("+ Invoice") {
                                if (activeCompany.isExpired) onOpenSubscriptionModal() else onNavigateToCreateInvoice("invoice", 0L)
                            },
                            EnterprisePillAction("Reports") { onNavigateToGst() },
                            EnterprisePillAction("Cash & Bank") { onNavigateToCashAndBank() },
                            EnterprisePillAction("+ Bill") {
                                if (activeCompany.isExpired) onOpenSubscriptionModal() else onNavigateToRecordPurchase()
                            },
                            EnterprisePillAction("+ Voucher") {
                                if (activeCompany.isExpired) {
                                    onOpenSubscriptionModal()
                                } else {
                                    voucherPreFillParty = ""
                                    voucherPreFillAmount = ""
                                    voucherPreFillIsJama = true
                                    showQuickVoucherSheet = true
                                }
                            }
                        )
                    )
                }
            }

            // 4. Sales & Billing Dynamics (exact parity with Web Dashboard SalesAnalyticsChart)
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    SalesAndBillingDynamicsCard(
                        chartData = revenueChartData,
                        periods = listOf("5d", "30d", "3m", "6m", "1y"),
                        selectedPeriod = selectedPeriod,
                        onPeriodSelect = { viewModel.setPeriod(it) }
                    )
                }
            }

            // 5. Operational Action Hub: Urgent Follow-ups
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    UrgentFollowupsSection(
                        followups = urgentFollowups.filter { it.balanceDue > 0.01 },
                        onWhatsApp = { item ->
                            sendWhatsAppReminder(item.customerName ?: "Customer", item.customerPhone ?: "", item.balanceDue)
                        },
                        onCall = { item ->
                            callParty(item.customerPhone ?: "")
                        },
                        onSettle = { item ->
                            if (activeCompany.isExpired) {
                                onOpenSubscriptionModal()
                            } else {
                                voucherPreFillParty = item.customerName ?: ""
                                voucherPreFillAmount = item.balanceDue.toString()
                                voucherPreFillIsJama = true
                                showQuickVoucherSheet = true
                            }
                        }
                    )
                }
            }

            // 6. Low Stock Radar
            if (lowStockList.isNotEmpty()) {
                item {
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        LowStockRadarSection(
                            items = lowStockList,
                            onRestock = {
                                if (activeCompany.isExpired) onOpenSubscriptionModal() else onNavigateToRecordPurchase()
                            }
                        )
                    }
                }
            }

            // 7. Spotlight Intelligence Cards (Trio)
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    SpotlightIntelligenceSection(
                        topCustomer = topCustomers.firstOrNull(),
                        topDebtor = topDebtors.firstOrNull(),
                        topProduct = topProducts.firstOrNull(),
                        onDebtorReminder = { debtor ->
                            sendWhatsAppReminder(debtor.name, debtor.phone, debtor.balanceDue)
                        },
                        onDebtorSettle = { debtor ->
                            if (activeCompany.isExpired) {
                                onOpenSubscriptionModal()
                            } else {
                                voucherPreFillParty = debtor.name
                                voucherPreFillAmount = debtor.balanceDue.toString()
                                voucherPreFillIsJama = true
                                showQuickVoucherSheet = true
                            }
                        }
                    )
                }
            }
        }
        }

        // Keep system status bar icons readable when Dashboard content scrolls past the dark hero header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .background(if (ThemeManager.isDarkActive) Color(0xFF131A26) else Color(0xFF0F172A))
                .statusBarsPadding()
        )

        // Standalone bottom dock if requested
        if (showBottomDock) {
            Box(
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                FloatingCapsuleDock(
                    currentTab = 0,
                    onTabSelect = { tabIndex ->
                        when (tabIndex) {
                            0 -> {} // Chopda
                            1 -> onNavigateToParty()
                            2 -> onNavigateToBilling()
                            3 -> onNavigateToStock()
                            4 -> onNavigateToSettings()
                        }
                    }
                )
            }
        }
    }

    // Modal Sheet 1: Company Switcher
    if (showCompanySheet) {
        CompanySwitchSheet(
            companyRepository = companyRepository,
            currentActiveCompanyId = activeCompany.id,
            sheetState = rememberModalBottomSheetState(),
            onDismiss = { showCompanySheet = false },
            onCompanySelected = { _ ->
                viewModel.refresh()
                showCompanySheet = false
            }
        )
    }

    // Modal Sheet 2: Zoho-Style Aging Drilldown Bottom Sheet
    if (activeAgingSheet != null) {
        val isReceivables = activeAgingSheet == "receivables"
        val agingReport = if (isReceivables) receivablesAging else payablesAging
        ReceivablesPayablesAgingSheet(
            isReceivables = isReceivables,
            agingReport = agingReport,
            onDismiss = { activeAgingSheet = null },
            onViewParties = {
                activeAgingSheet = null
                onNavigateToParty()
            }
        )
    }

    // Modal Sheet 3: Quick Voucher Entry
    if (showQuickVoucherSheet) {
        QuickVoucherBottomSheet(
            initialPartyName = voucherPreFillParty,
            initialAmount = voucherPreFillAmount,
            initialIsJama = voucherPreFillIsJama,
            onDismiss = { showQuickVoucherSheet = false },
            onSubmit = { party, amount, isJama, note ->
                viewModel.addQuickVoucher(party, amount, isJama, note)
                showQuickVoucherSheet = false
                container.feedbackDriver.showToast("Voucher recorded successfully")
            }
        )
    }

    // Modal Sheet 3.5: Remind Dues Modal (List all pending debtors with WhatsApp / Call / Copy)
    if (showRemindDuesModal) {
        val pendingDebtors = topDebtors.filter { it.balanceDue > 0.01 }
        ChopdaModalDialog(
            onDismissRequest = { showRemindDuesModal = false },
            title = "Remind Pending Dues",
            subtitle = if (pendingDebtors.isEmpty()) "All customer balances are settled" else "${pendingDebtors.size} customer(s) with pending receivables",
            isBottomSheet = true,
            buttons = {
                OutlinedButton(
                    onClick = { showRemindDuesModal = false },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Close", color = TextMuted, fontWeight = FontWeight.SemiBold)
                }
            }
        ) {
            if (pendingDebtors.isEmpty()) {
                Text(
                    text = "No pending customer receivables right now.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = EmeraldJama
                )
            } else {
                Column(modifier = Modifier.fillMaxWidth()) {
                    pendingDebtors.forEachIndexed { idx, debtor ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = debtor.name,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            color = TextWhite,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = debtor.phone.ifBlank { "No phone number saved" },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSubtle
                                    )
                                }
                                Text(
                                    text = CurrencyFormatter.formatCurrency(debtor.balanceDue),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = RubyUdhar,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = EmeraldJama.copy(alpha = 0.12f),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldJama.copy(alpha = 0.30f)),
                                    modifier = Modifier
                                        .weight(1.2f)
                                        .height(34.dp)
                                        .clickable {
                                            if (debtor.phone.isBlank()) {
                                                container.feedbackDriver.showToast("Add phone number for ${debtor.name} first")
                                            } else {
                                                showRemindDuesModal = false
                                                sendWhatsAppReminder(debtor.name, debtor.phone, debtor.balanceDue)
                                            }
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text("WhatsApp", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = EmeraldJama)
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MidnightCardSurface,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderStrokeDark),
                                    modifier = Modifier
                                        .weight(0.9f)
                                        .height(34.dp)
                                        .clickable {
                                            if (debtor.phone.isBlank()) {
                                                container.feedbackDriver.showToast("No phone number saved")
                                            } else {
                                                showRemindDuesModal = false
                                                callParty(debtor.phone)
                                            }
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text("Call", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = TextWhite)
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = BrandAccentSoft,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, BrandPrimaryBlue.copy(alpha = 0.30f)),
                                    modifier = Modifier
                                        .weight(0.9f)
                                        .height(34.dp)
                                        .clickable {
                                            val msg = com.digitalchopda.shared.core.payment.UpiPaymentUtils.buildWhatsAppReminderMessage(
                                                customerName = debtor.name,
                                                firmName = activeCompany.firmName,
                                                amount = debtor.balanceDue,
                                                upiVpa = activeCompany.upiVpa
                                            )
                                            clipboardManager.setText(AnnotatedString(msg))
                                            container.feedbackDriver.showToast("Reminder copied to clipboard")
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text("Copy", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = BrandPrimaryBlue)
                                    }
                                }
                            }
                        }
                        if (idx < pendingDebtors.lastIndex) {
                            HorizontalDivider(thickness = 1.dp, color = BorderStrokeDark)
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 1. BUSINESS HERO BANNER (Web Dashboard Feature)
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun BusinessHeroBanner(
    totalBilled: Double,
    totalCollected: Double,
    totalInvoices: Int,
    gstin: String,
    onCopyGstin: () -> Unit,
    onAddGstin: () -> Unit = {},
    onPosClick: () -> Unit,
    onRemindersClick: () -> Unit
) {
    val greeting = remember {
        val hour = platformCurrentHourOfDay()
        when (hour) {
            in 5..11 -> "GOOD MORNING"
            in 12..16 -> "GOOD AFTERNOON"
            in 17..21 -> "GOOD EVENING"
            else -> "GOOD NIGHT"
        }
    }
    val dateStr = remember {
        com.digitalchopda.shared.util.DateTimeUtils.formatFullDate()
    }
    val heroGradient = if (ThemeManager.isDarkActive) {
        Brush.linearGradient(colors = listOf(Color(0xFF1A2234), Color(0xFF202A40)))
    } else {
        Brush.linearGradient(colors = listOf(Color(0xFF0F172A), Color(0xFF1E3A8A)))
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(heroGradient)
            .border(
                width = 1.dp,
                color = if (ThemeManager.isDarkActive) BrandPrimaryBlueBorder else Color.White.copy(alpha = 0.12f),
                shape = RoundedCornerShape(22.dp)
            )
            .padding(18.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top Meta Row: Greeting + Date | GSTIN Copy Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$greeting • $dateStr",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color.White.copy(alpha = 0.72f),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.sp,
                        letterSpacing = 0.6.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                if (gstin.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.White.copy(alpha = 0.12f))
                            .clickable { onCopyGstin() }
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = gstin,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.White.copy(alpha = 0.92f),
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.5.sp
                            )
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy GSTIN",
                            tint = Color(0xFF93C5FD),
                            modifier = Modifier.size(11.dp)
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.White.copy(alpha = 0.14f))
                            .clickable { onAddGstin() }
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Add GSTIN →",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color(0xFF93C5FD),
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.5.sp
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Hero Metric Centerpiece
            Text(
                text = "BILLED VOLUME",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = Color(0xFF93C5FD),
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    letterSpacing = 0.8.sp
                )
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = CurrencyFormatter.formatCurrency(totalBilled),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 28.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF10B981).copy(alpha = 0.22f))
                        .border(1.dp, Color(0xFF34D399).copy(alpha = 0.35f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${CurrencyFormatter.formatCurrency(totalCollected)} collected • $totalInvoices bills",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Color(0xFF6EE7B7),
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        ),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Sleek Dual Action Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF3B82F6))
                        .clickable { onPosClick() }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "⚡  Fast Bill",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.12f))
                        .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(12.dp))
                        .clickable { onRemindersClick() }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "📣  Remind Dues",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 2. UNIFIED 2x2 RECEIVABLES, OVERDUE & PAYABLES COCKPIT
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun ReceivablesPayablesAndOverdueGrid(
    receivablesAging: AgingReport,
    payablesAging: AgingReport,
    overdueInvoicesCount: Int,
    overdueInvoicesAmount: Double,
    overdueBillsCount: Int,
    overdueBillsAmount: Double,
    onOpenReceivables: () -> Unit,
    onOpenPayables: () -> Unit,
    onInvoicesClick: () -> Unit,
    onBillsClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MidnightCardSurface)
            .border(1.dp, BorderStrokeDark, RoundedCornerShape(16.dp))
    ) {
        // Row 1: Receivables (Top-Left) | Overdue Invoices (Top-Right)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max)
        ) {
            // Top-Left: Receivables
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable { onOpenReceivables() }
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.ArrowDownward,
                            contentDescription = null,
                            tint = EmeraldJama,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "RECEIVABLES",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = EmeraldJama,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp,
                                letterSpacing = 0.5.sp
                            )
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Aging Details",
                        tint = TextSubtle,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = CurrencyFormatter.formatCurrency(receivablesAging.total),
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = TextWhite,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(ElevatedSlate)
                ) {
                    val curWeight = (receivablesAging.currentPercentage / 100f).coerceIn(0.05f, 0.95f)
                    val overWeight = (1f - curWeight).coerceIn(0.05f, 0.95f)
                    Box(
                        modifier = Modifier
                            .weight(curWeight)
                            .fillMaxSize()
                            .background(EmeraldJama)
                    )
                    Box(
                        modifier = Modifier
                            .weight(overWeight)
                            .fillMaxSize()
                            .background(RubyUdhar)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Cur: ${CurrencyFormatter.formatCurrency(receivablesAging.current)}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextMuted,
                            fontSize = 9.5.sp
                        ),
                        maxLines = 1
                    )
                    Text(
                        text = "Due: ${CurrencyFormatter.formatCurrency(receivablesAging.overdue)}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = RubyUdhar,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(1.dp)
                    .background(BorderStrokeDark)
            )

            // Top-Right: Overdue Invoices
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable { onInvoicesClick() }
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "OVERDUE INVOICES",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextMuted,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.5.sp,
                            letterSpacing = 0.5.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(RubyUdharBg)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "$overdueInvoicesCount",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = DangerRed,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp
                            )
                        )
                    }
                }

                Text(
                    text = CurrencyFormatter.formatCurrency(overdueInvoicesAmount),
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = DangerRed,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "Tap to view unpaid bills",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TextSubtle,
                        fontSize = 9.5.sp
                    ),
                    maxLines = 1
                )
            }
        }

        HorizontalDivider(color = BorderStrokeDark, thickness = 1.dp)

        // Row 2: Overdue Bills (Bottom-Left) | Payables (Bottom-Right)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max)
        ) {
            // Bottom-Left: Overdue Bills
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable { onBillsClick() }
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "OVERDUE BILLS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextMuted,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.5.sp,
                            letterSpacing = 0.5.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(WarningAmberBg)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "$overdueBillsCount",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = WarningAmber,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp
                            )
                        )
                    }
                }

                Text(
                    text = CurrencyFormatter.formatCurrency(overdueBillsAmount),
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = WarningAmber,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "Tap to view vendor dues",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TextSubtle,
                        fontSize = 9.5.sp
                    ),
                    maxLines = 1
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(1.dp)
                    .background(BorderStrokeDark)
            )

            // Bottom-Right: Payables
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable { onOpenPayables() }
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.ArrowUpward,
                            contentDescription = null,
                            tint = RubyUdhar,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "PAYABLES",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = RubyUdhar,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp,
                                letterSpacing = 0.5.sp
                            )
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Aging Details",
                        tint = TextSubtle,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = CurrencyFormatter.formatCurrency(payablesAging.total),
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = TextWhite,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(ElevatedSlate)
                ) {
                    val curWeight = (payablesAging.currentPercentage / 100f).coerceIn(0.05f, 0.95f)
                    val overWeight = (1f - curWeight).coerceIn(0.05f, 0.95f)
                    Box(
                        modifier = Modifier
                            .weight(curWeight)
                            .fillMaxSize()
                            .background(BrandPrimaryBlue)
                    )
                    Box(
                        modifier = Modifier
                            .weight(overWeight)
                            .fillMaxSize()
                            .background(RubyUdhar)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (payablesAging.overdue > 0.0) {
                            "Cur: ${CurrencyFormatter.formatCurrency(payablesAging.current)}"
                        } else {
                            "$overdueBillsCount ${if (overdueBillsCount == 1) "Supplier" else "Suppliers"}"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextMuted,
                            fontSize = 9.5.sp
                        ),
                        maxLines = 1
                    )
                    Text(
                        text = if (payablesAging.overdue > 0.0) {
                            "Due: ${CurrencyFormatter.formatCurrency(payablesAging.overdue)}"
                        } else {
                            "Net Payable"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (payablesAging.overdue > 0.0) RubyUdhar else WarningAmber,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 4. HORIZONTAL QUICK ACTIONS BAR (Zoho Books Pattern)
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun QuickActionsBar(
    onAddParty: () -> Unit,
    onAddInvoice: () -> Unit,
    onAddBill: () -> Unit,
    onQuickVoucher: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        QuickActionButton(
            label = "Party",
            icon = Icons.Default.PersonAdd,
            accentColor = BrandPrimaryBlue,
            onClick = onAddParty,
            modifier = Modifier.weight(1f)
        )
        QuickActionButton(
            label = "Invoice",
            icon = Icons.Default.Receipt,
            accentColor = EmeraldJama,
            onClick = onAddInvoice,
            modifier = Modifier.weight(1f)
        )
        QuickActionButton(
            label = "Bill",
            icon = Icons.Default.ShoppingBag,
            accentColor = WarningAmber,
            onClick = onAddBill,
            modifier = Modifier.weight(1f)
        )
        QuickActionButton(
            label = "Voucher",
            icon = Icons.Default.Calculate,
            accentColor = ElectricBrandCyan,
            onClick = onQuickVoucher,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun QuickActionButton(
    label: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MidnightCardSurface)
            .border(1.dp, BorderStrokeDark, RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(vertical = 12.dp, horizontal = 6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(accentColor.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accentColor,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "+ $label",
            style = MaterialTheme.typography.labelSmall.copy(
                color = TextWhite,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp
            ),
            maxLines = 1
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 5. REVENUE DYNAMICS & CASH FLOW BEZIER CHART
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun RevenueDynamicsCashFlowCard(
    chartData: RevenueChartData,
    selectedPeriod: String,
    onPeriodSelect: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MidnightCardSurface)
            .border(1.dp, BorderStrokeDark, RoundedCornerShape(18.dp))
            .padding(16.dp)
    ) {
        // Header with Period Filter Chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "REVENUE & CASH FLOW",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TextMuted,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.5.sp,
                        letterSpacing = 0.8.sp
                    )
                )
                Text(
                    text = "Billed vs Collected",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = TextSubtle,
                        fontSize = 11.sp
                    )
                )
            }

            // Period Pills
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf("5d", "30d", "3m", "6m", "1y").forEach { p ->
                    val isSelected = selectedPeriod == p
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) BrandPrimaryBlue else ElevatedSlate)
                            .then(
                                if (!isSelected) Modifier.border(1.dp, BorderStrokeDark, RoundedCornerShape(8.dp))
                                else Modifier
                            )
                            .clickable { onPeriodSelect(p) }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = p.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (isSelected) Color.White else TextMuted,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                fontSize = 10.sp
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Financial KPI Summary Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(ElevatedSlate)
                .border(1.dp, BorderStrokeDark, RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = "Billed", style = MaterialTheme.typography.labelSmall.copy(color = TextSubtle, fontSize = 10.sp))
                Text(
                    text = CurrencyFormatter.formatCurrency(chartData.totalBilled),
                    style = MaterialTheme.typography.labelMedium.copy(color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                )
            }
            Column {
                Text(text = "Collected", style = MaterialTheme.typography.labelSmall.copy(color = TextSubtle, fontSize = 10.sp))
                Text(
                    text = CurrencyFormatter.formatCurrency(chartData.totalCollected),
                    style = MaterialTheme.typography.labelMedium.copy(color = EmeraldJama, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                )
            }
            Column {
                Text(text = "Invoices", style = MaterialTheme.typography.labelSmall.copy(color = TextSubtle, fontSize = 10.sp))
                Text(
                    text = "${chartData.totalInvoices} Bills",
                    style = MaterialTheme.typography.labelMedium.copy(color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                )
            }
            Column {
                Text(text = "Net Flow", style = MaterialTheme.typography.labelSmall.copy(color = TextSubtle, fontSize = 10.sp))
                Text(
                    text = CurrencyFormatter.formatCurrency(chartData.netCashFlow),
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = if (chartData.netCashFlow >= 0) EmeraldJama else RubyUdhar,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Bezier Graph Canvas
        val points = chartData.points
        if (points.isNotEmpty()) {
            val maxVal = (points.maxOfOrNull { maxOf(it.billed, it.collected) } ?: 100.0).coerceAtLeast(100.0)
            val midVal = maxVal / 2.0
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(end = 8.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = CurrencyFormatter.formatCompactINR(maxVal),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSubtle,
                        fontSize = 10.sp,
                        maxLines = 1,
                        softWrap = false
                    )
                    Text(
                        text = CurrencyFormatter.formatCompactINR(midVal),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSubtle,
                        fontSize = 10.sp,
                        maxLines = 1,
                        softWrap = false
                    )
                    Text(
                        text = "₹0",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSubtle,
                        fontSize = 10.sp,
                        maxLines = 1,
                        softWrap = false
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val maxValF = maxVal.toFloat()
                        val w = size.width
                        val h = size.height
                        val n = points.size
                        val spacing = if (n > 1) w / (n - 1) else w

                        val billedCoords = points.mapIndexed { i, pt ->
                            val x = i * spacing
                            val y = h - ((pt.billed.toFloat() / maxValF) * (h * 0.75f) + h * 0.10f)
                            Offset(x, y)
                        }

                        // Build smooth Bezier path
                        val path = Path().apply {
                            moveTo(billedCoords.first().x, billedCoords.first().y)
                            for (i in 0 until billedCoords.size - 1) {
                                val c = billedCoords[i]
                                val next = billedCoords[i + 1]
                                val cp1 = Offset(c.x + (next.x - c.x) / 2f, c.y)
                                val cp2 = Offset(c.x + (next.x - c.x) / 2f, next.y)
                                cubicTo(cp1.x, cp1.y, cp2.x, cp2.y, next.x, next.y)
                            }
                        }

                        // Fill Gradient
                        val fillPath = Path().apply {
                            addPath(path)
                            lineTo(billedCoords.last().x, h)
                            lineTo(billedCoords.first().x, h)
                            close()
                        }
                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    BrandPrimaryBlue.copy(alpha = 0.28f),
                                    EmeraldJama.copy(alpha = 0.08f),
                                    Color.Transparent
                                )
                            )
                        )

                        // Stroke
                        drawPath(
                            path = path,
                            brush = Brush.horizontalGradient(listOf(BrandPrimaryBlue, EmeraldJama)),
                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                        )

                        // Draw Data Dots
                        billedCoords.forEach { pt ->
                            drawCircle(color = BrandPrimaryBlue, radius = 3.5.dp.toPx(), center = pt)
                            drawCircle(color = Color.White, radius = 1.5.dp.toPx(), center = pt)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // X-Axis Labels (evenly sampled across the full date span)
            val xAxisPoints = if (points.size <= 5) {
                points
            } else {
                listOf(
                    0,
                    (points.size - 1) / 4,
                    (points.size - 1) / 2,
                    ((points.size - 1) * 3) / 4,
                    points.size - 1
                ).distinct().map { points[it] }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 44.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                xAxisPoints.forEach { pt ->
                    Text(
                        text = pt.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextSubtle,
                            fontSize = 9.sp
                        ),
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
private fun SalesAndBillingDynamicsCard(
    chartData: RevenueChartData,
    periods: List<String>,
    selectedPeriod: String,
    onPeriodSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = ThemeManager.isDarkActive
    val primaryLineColor = if (isDark) Color(0xFF5A96F8) else Color(0xFF2563EB)
    val gridColor = BorderStrokeDark.copy(alpha = 0.7f)
    val points = chartData.points

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MidnightCardSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderStrokeDark)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row: Eyebrow + Title
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "REVENUE INTELLIGENCE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TextMuted,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 1.1.sp
                    )
                )
                Text(
                    text = "Sales & billing dynamics",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = DarkNavy,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.5.sp
                    )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Period Switcher Pills (matches Web Dashboard pill bar)
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(ElevatedSlate)
                    .border(1.dp, BorderStrokeDark, RoundedCornerShape(10.dp))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                periods.forEach { p ->
                    val isSel = selectedPeriod.equals(p, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(7.dp))
                            .background(if (isSel) primaryLineColor else Color.Transparent)
                            .clickable { onPeriodSelect(p) }
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = p.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (isSel) Color.White else TextMuted,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 11.sp
                            ),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = BorderStrokeDark.copy(alpha = 0.6f), thickness = 0.8.dp)

            // 3 Executive Metrics Strip (SALES BILLED | INVOICES | AVERAGE TICKET)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1.15f)) {
                    Text(
                        text = "SALES BILLED",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextMuted,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 9.5.sp,
                            letterSpacing = 0.5.sp
                        ),
                        maxLines = 1
                    )
                    Text(
                        text = if (kotlin.math.abs(chartData.totalBilled) >= 1_00_00_000.0) {
                            CurrencyFormatter.formatCompactINR(chartData.totalBilled)
                        } else {
                            CurrencyFormatter.formatCurrency(chartData.totalBilled)
                        },
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = DarkNavy,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp
                        ),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Column(modifier = Modifier.weight(0.75f)) {
                    Text(
                        text = "INVOICES",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextMuted,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 9.5.sp,
                            letterSpacing = 0.5.sp
                        ),
                        maxLines = 1
                    )
                    Text(
                        text = CurrencyFormatter.formatIndianCount(chartData.totalInvoices),
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = DarkNavy,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp
                        ),
                        maxLines = 1,
                        softWrap = false
                    )
                }
                Column(modifier = Modifier.weight(1.1f), horizontalAlignment = Alignment.End) {
                    Text(
                        text = "AVERAGE TICKET",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextMuted,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 9.5.sp,
                            letterSpacing = 0.5.sp
                        ),
                        maxLines = 1
                    )
                    Text(
                        text = CurrencyFormatter.formatCurrencyExact(chartData.averageTicket),
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = DarkNavy,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp
                        ),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            HorizontalDivider(color = BorderStrokeDark.copy(alpha = 0.6f), thickness = 0.8.dp)
            Spacer(modifier = Modifier.height(12.dp))

            if (points.isNotEmpty()) {
                val maxVal = (points.maxOfOrNull { it.billed } ?: 100.0).coerceAtLeast(100.0)
                val midVal = maxVal / 2.0

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(155.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(end = 8.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = CurrencyFormatter.formatCompactINR(maxVal),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSubtle,
                            fontSize = 10.sp,
                            maxLines = 1,
                            softWrap = false
                        )
                        Text(
                            text = CurrencyFormatter.formatCompactINR(midVal),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSubtle,
                            fontSize = 10.sp,
                            maxLines = 1,
                            softWrap = false
                        )
                        Text(
                            text = "₹0",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSubtle,
                            fontSize = 10.sp,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    Canvas(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        val w = size.width
                        val h = size.height
                        val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)

                        listOf(0.05f, 0.50f, 0.95f).forEach { frac ->
                            drawLine(
                                color = gridColor,
                                start = Offset(0f, h * frac),
                                end = Offset(w, h * frac),
                                strokeWidth = 1.dp.toPx(),
                                pathEffect = if (frac < 0.9f) dashEffect else null
                            )
                        }

                        val n = points.size
                        val spacing = if (n > 1) w / (n - 1) else w
                        val coords = points.mapIndexed { i, pt ->
                            val x = if (n > 1) i * spacing else w / 2f
                            val norm = (pt.billed / maxVal).toFloat().coerceIn(0f, 1f)
                            val y = (h * 0.95f) - (norm * (h * 0.86f))
                            Offset(x, y)
                        }

                        val strokePath = Path().apply {
                            moveTo(coords.first().x, coords.first().y)
                            for (i in 0 until coords.size - 1) {
                                val c = coords[i]
                                val next = coords[i + 1]
                                val midX = c.x + (next.x - c.x) / 2f
                                cubicTo(midX, c.y, midX, next.y, next.x, next.y)
                            }
                        }
                        val fillPath = Path().apply {
                            addPath(strokePath)
                            lineTo(coords.last().x, h * 0.95f)
                            lineTo(coords.first().x, h * 0.95f)
                            close()
                        }
                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                listOf(primaryLineColor.copy(alpha = 0.18f), Color.Transparent)
                            )
                        )
                        drawPath(
                            path = strokePath,
                            color = primaryLineColor,
                            style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                        )
                        // Subtle white-filled blue-ring markers matching Web ECharts style
                        val markerStep = if (coords.size > 14) 2 else 1
                        coords.forEachIndexed { idx, pt ->
                            if (idx % markerStep == 0 || idx == coords.lastIndex) {
                                drawCircle(color = Color.White, radius = 3.5.dp.toPx(), center = pt)
                                drawCircle(
                                    color = primaryLineColor,
                                    radius = 3.5.dp.toPx(),
                                    center = pt,
                                    style = Stroke(width = 1.8.dp.toPx())
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                val xAxisPoints = if (points.size <= 5) points else listOf(
                    0,
                    (points.size - 1) / 4,
                    (points.size - 1) / 2,
                    ((points.size - 1) * 3) / 4,
                    points.size - 1
                ).distinct().map { points[it] }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 48.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    xAxisPoints.forEach { pt ->
                        Text(
                            text = pt.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSubtle,
                            fontSize = 10.sp,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 6. OPERATIONAL ACTION HUB: URGENT FOLLOW-UPS
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun UrgentFollowupsSection(
    followups: List<com.digitalchopda.shared.network.ApiUrgentFollowupDto>,
    onWhatsApp: (com.digitalchopda.shared.network.ApiUrgentFollowupDto) -> Unit,
    onCall: (com.digitalchopda.shared.network.ApiUrgentFollowupDto) -> Unit,
    onSettle: (com.digitalchopda.shared.network.ApiUrgentFollowupDto) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MidnightCardSurface)
            .border(1.dp, BorderStrokeDark, RoundedCornerShape(18.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "OVERDUE RECEIVABLES",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TextMuted,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.5.sp,
                        letterSpacing = 0.8.sp
                    )
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(RubyUdharBg)
                    .border(1.dp, DangerRed.copy(alpha = 0.25f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "${followups.size} Pending",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = DangerRed,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (followups.isEmpty()) {
            Text(
                text = "All customer payments are up to date.",
                style = MaterialTheme.typography.bodySmall.copy(color = EmeraldJama, fontSize = 12.sp)
            )
        } else {
            val visibleFollowups = followups.take(4)
            Column(modifier = Modifier.fillMaxWidth()) {
                visibleFollowups.forEachIndexed { idx, item ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.customerName ?: "Customer",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = TextWhite,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${item.invoiceNumber ?: "INV"} • ${item.customerPhone ?: ""}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = TextSubtle,
                                        fontSize = 11.sp
                                    )
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = CurrencyFormatter.formatCurrency(item.balanceDue),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = DangerRed,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp
                                    )
                                )
                                Text(
                                    text = "${item.daysPending}d overdue",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = DangerRed.copy(alpha = 0.8f),
                                        fontSize = 10.sp
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = EmeraldJama.copy(alpha = 0.10f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldJama.copy(alpha = 0.28f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(32.dp)
                                    .clickable { onWhatsApp(item) }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("WhatsApp", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmeraldJama)
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MidnightCardSurface,
                                border = androidx.compose.foundation.BorderStroke(1.dp, BorderStrokeDark),
                                modifier = Modifier
                                    .weight(0.85f)
                                    .height(32.dp)
                                    .clickable { onCall(item) }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("Call", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TextWhite)
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = BrandAccentSoft,
                                border = androidx.compose.foundation.BorderStroke(1.dp, BrandPrimaryBlue.copy(alpha = 0.3f)),
                                modifier = Modifier
                                    .weight(0.9f)
                                    .height(32.dp)
                                    .clickable { onSettle(item) }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("Settle", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BrandPrimaryBlue)
                                }
                            }
                        }
                    }
                    if (idx < visibleFollowups.lastIndex) {
                        HorizontalDivider(thickness = 1.dp, color = BorderStrokeDark)
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 7. LOW STOCK RADAR
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun LowStockRadarSection(
    items: List<com.digitalchopda.shared.network.ApiLowStockItemDto>,
    onRestock: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MidnightCardSurface)
            .border(1.dp, BorderStrokeDark, RoundedCornerShape(18.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "LOW STOCK RADAR",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = TextMuted,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.5.sp,
                    letterSpacing = 0.8.sp
                )
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(WarningAmberBg)
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "${items.size} Alert Items",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = WarningAmber,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(
                items = items,
                key = { "${it.id ?: 0L}-${it.name ?: it.hashCode()}" }
            ) { p ->
                Box(
                    modifier = Modifier
                        .width(180.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ElevatedSlate)
                        .border(1.dp, BorderStrokeDark, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Column {
                        Text(
                            text = p.name ?: "Product",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = TextWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = p.sku ?: "SKU",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = TextSubtle,
                                fontSize = 10.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Stock: ${formatQuantity(p.stockQuantity)}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = DangerRed,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            )
                            Text(
                                text = "Min: ${formatQuantity(p.minStockAlert)}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = TextSubtle,
                                    fontSize = 10.sp
                                )
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(MidnightCardSurface)
                                .border(1.dp, WarningAmber.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
                                .clickable { onRestock() }
                                .padding(vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "+ Restock",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = WarningAmber,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.5.sp
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 8. SPOTLIGHT INTELLIGENCE SECTION (Trio Cards)
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun SpotlightIntelligenceSection(
    topCustomer: TopCustomerInfo?,
    topDebtor: TopDebtorInfo?,
    topProduct: TopProductInfo?,
    onDebtorReminder: (TopDebtorInfo) -> Unit,
    onDebtorSettle: (TopDebtorInfo) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "SPOTLIGHT INTELLIGENCE",
            style = MaterialTheme.typography.labelSmall.copy(
                color = TextMuted,
                fontWeight = FontWeight.Bold,
                fontSize = 10.5.sp,
                letterSpacing = 0.8.sp
            )
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // VIP Customer Card
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MidnightCardSurface)
                    .border(1.dp, BorderStrokeDark, RoundedCornerShape(14.dp))
                    .padding(12.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("👑", fontSize = 12.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "TOP CUSTOMER",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = AccentIndigo,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.5.sp
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = topCustomer?.name ?: "Top Merchant",
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = TextWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = CurrencyFormatter.formatCurrency(topCustomer?.totalPaid ?: 0.0),
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = EmeraldJama,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp
                        )
                    )
                }
            }

            // Top Debtor Card
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MidnightCardSurface)
                    .border(1.dp, BorderStrokeDark, RoundedCornerShape(14.dp))
                    .padding(12.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("⚠️", fontSize = 12.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "TOP DEBTOR",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = RubyUdhar,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.5.sp
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = topDebtor?.name ?: "No Debtors",
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = TextWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = CurrencyFormatter.formatCurrency(topDebtor?.balanceDue ?: 0.0),
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = RubyUdhar,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp
                        )
                    )
                    if (topDebtor != null && topDebtor.balanceDue > 0.01) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(BrandAccentSoft)
                                    .border(1.dp, BrandPrimaryBlueBorder, RoundedCornerShape(6.dp))
                                    .clickable { onDebtorReminder(topDebtor) }
                                    .padding(vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Remind",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = BrandPrimaryBlueInk,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    ),
                                    maxLines = 1
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(EmeraldJamaBg)
                                    .border(1.dp, EmeraldJama.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
                                    .clickable { onDebtorSettle(topDebtor) }
                                    .padding(vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Settle",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = EmeraldJama,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    ),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // Top Velocity Product
        if (topProduct != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MidnightCardSurface)
                    .border(1.dp, BorderStrokeDark, RoundedCornerShape(14.dp))
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🚀", fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "FASTEST MOVING SKU",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = BrandPrimaryBlue,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.5.sp
                                )
                            )
                            Text(
                                text = topProduct.name,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = TextWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(BrandAccentSoft)
                            .border(1.dp, BrandPrimaryBlue.copy(alpha = 0.20f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${topProduct.unitsSold} Units Sold",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = BrandPrimaryBlue,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        )
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 9. ZOHO BOOKS AGING DRILLDOWN MODAL BOTTOM SHEET
// ─────────────────────────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReceivablesPayablesAgingSheet(
    isReceivables: Boolean,
    agingReport: AgingReport,
    onDismiss: () -> Unit,
    onViewParties: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MidnightCardSurface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(20.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (isReceivables) "Total Receivables Aging" else "Total Payables Aging",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = TextWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    )
                    Text(
                        text = if (isReceivables) "Customer Dues Breakdown" else "Supplier Dues Breakdown",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextSubtle,
                            fontSize = 11.sp
                        )
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isReceivables) EmeraldJamaBg else RubyUdharBg)
                        .border(1.dp, (if (isReceivables) EmeraldJama else RubyUdhar).copy(alpha = 0.25f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (isReceivables) "Active Khata" else "Active Bills",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (isReceivables) EmeraldJama else RubyUdhar,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Total Amount Display
            Text(
                text = CurrencyFormatter.formatCurrency(agingReport.total),
                style = MaterialTheme.typography.headlineMedium.copy(
                    color = if (isReceivables) EmeraldJama else RubyUdhar,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 26.sp
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Current vs Overdue Summary Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(ElevatedSlate)
                    .border(1.dp, BorderStrokeDark, RoundedCornerShape(12.dp))
                    .padding(14.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = "CURRENT", style = MaterialTheme.typography.labelSmall.copy(color = TextSubtle, fontSize = 10.sp))
                            Text(
                                text = CurrencyFormatter.formatCurrency(agingReport.current),
                                style = MaterialTheme.typography.titleSmall.copy(color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(text = "OVERDUE", style = MaterialTheme.typography.labelSmall.copy(color = DangerRed, fontSize = 10.sp))
                            Text(
                                text = CurrencyFormatter.formatCurrency(agingReport.overdue),
                                style = MaterialTheme.typography.titleSmall.copy(color = DangerRed, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Progress Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(BorderStrokeDark)
                    ) {
                        val cWeight = (agingReport.currentPercentage / 100f).coerceIn(0.05f, 0.95f)
                        val oWeight = (1f - cWeight).coerceIn(0.05f, 0.95f)
                        Box(modifier = Modifier.weight(cWeight).fillMaxSize().background(BrandPrimaryBlue))
                        Box(modifier = Modifier.weight(oWeight).fillMaxSize().background(RubyUdhar))
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "OVERDUE AGING BREAKDOWN",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = TextMuted,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 0.5.sp
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            // 4 Aging Buckets (1-15, 16-30, 31-45, >45)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                agingReport.buckets.forEach { bucket ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(ElevatedSlate)
                            .border(1.dp, BorderStrokeDark, RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = bucket.label,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = TextWhite,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp
                                    )
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = CurrencyFormatter.formatCurrency(bucket.amount),
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            color = if (bucket.amount > 0) DangerRed else TextMuted,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.5.sp
                                        )
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "(${com.digitalchopda.shared.platformFormatDecimal(bucket.percentage.toDouble(), 0)}%)",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = TextSubtle,
                                            fontSize = 10.5.sp
                                        )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            // Mini Bar
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(BorderStrokeDark)
                            ) {
                                val pWeight = (bucket.percentage / 100f).coerceIn(0f, 1f)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(pWeight)
                                        .height(3.dp)
                                        .background(if (pWeight > 0.3f) DangerRed else WarningAmber)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Action Button
            Button(
                onClick = onViewParties,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue)
            ) {
                Text(
                    text = if (isReceivables) "View All Debtors" else "View All Suppliers",
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp
                    )
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 10. QUICK VOUCHER BOTTOM SHEET
// ─────────────────────────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuickVoucherBottomSheet(
    initialPartyName: String,
    initialAmount: String,
    initialIsJama: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (party: String, amount: Double, isJama: Boolean, note: String) -> Unit
) {
    var partyName by remember { mutableStateOf(initialPartyName) }
    var amount by remember { mutableStateOf(initialAmount) }
    var isJama by remember { mutableStateOf(initialIsJama) }
    var note by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MidnightCardSurface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(20.dp)
        ) {
            Text(
                text = "⚡ Quick Khata Voucher",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = TextWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
            )
            Text(
                text = "Record immediate You Got or You Gave transaction",
                style = MaterialTheme.typography.bodySmall.copy(color = TextSubtle, fontSize = 11.5.sp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Type Toggle: You Got (Jama) vs You Gave (Udhar)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(ElevatedSlate)
                    .border(1.dp, BorderStrokeDark, RoundedCornerShape(10.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isJama) EmeraldJama else Color.Transparent)
                        .clickable { isJama = true }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "You Got (Jama)",
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = if (isJama) Color.White else TextMuted,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (!isJama) RubyUdhar else Color.Transparent)
                        .clickable { isJama = false }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "You Gave (Udhar)",
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = if (!isJama) Color.White else TextMuted,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Party Name Input
            OutlinedTextField(
                value = partyName,
                onValueChange = { partyName = it },
                label = { Text("Party / Customer Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BrandPrimaryBlue,
                    unfocusedBorderColor = BorderStrokeDark,
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Amount Input
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text("Amount (₹)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = if (isJama) EmeraldJama else RubyUdhar,
                    unfocusedBorderColor = BorderStrokeDark,
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Note Input
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note / Remarks (Optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BrandPrimaryBlue,
                    unfocusedBorderColor = BorderStrokeDark,
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite
                )
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Submit Button
            Button(
                onClick = {
                    if (!isSaving) {
                        val amtVal = amount.toDoubleOrNull() ?: 0.0
                        if (partyName.isNotBlank() && amtVal > 0) {
                            isSaving = true
                            onSubmit(partyName, amtVal, isJama, note)
                        }
                    }
                },
                enabled = !isSaving && partyName.isNotBlank() && (amount.toDoubleOrNull() ?: 0.0) > 0,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isJama) EmeraldJama else RubyUdhar
                )
            ) {
                Text(
                    text = if (isSaving) "Recording..." else "Record Voucher Entry",
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 11. 5-TAB FLOATING CAPSULE DOCK WITH MECHANICAL SPRING RATCHET (NO SHADOW)
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun FloatingCapsuleDock(
    currentTab: Int,
    onTabSelect: (Int) -> Unit
) {
    val strings = LocalAppStrings.current
    val items = remember(strings) {
        listOf(
            Triple(strings.navChopda, Icons.AutoMirrored.Filled.MenuBook, "Chopda"),
            Triple(strings.navParty, Icons.Default.People, "Party"),
            Triple(strings.navBilling, Icons.Default.PointOfSale, "Billing"),
            Triple(strings.navProducts, Icons.Default.ShoppingBag, "Product"),
            Triple(strings.navSettings, Icons.Default.Tune, "Settings")
        )
    }

    val safeTab = currentTab.coerceIn(0, items.size - 1)
    val selectedItem = items[safeTab]

    val leftTabs = remember(safeTab, items) {
        items.mapIndexed { idx, item -> idx to item }.filter { it.first < safeTab }
    }
    val rightTabs = remember(safeTab, items) {
        items.mapIndexed { idx, item -> idx to item }.filter { it.first > safeTab }
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = DeepObsidianCanvas,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 10.dp, end = 10.dp, top = 6.dp, bottom = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(
                        animationSpec = spring(
                            dampingRatio = 0.82f,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    ),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 1. Left Island Pod (border kept, zero shadow)
                if (leftTabs.isNotEmpty()) {
                    Surface(
                        modifier = Modifier
                            .weight(leftTabs.size.toFloat())
                            .height(60.dp),
                        shape = RoundedCornerShape(22.dp),
                        color = MidnightCardSurface,
                        shadowElevation = 0.dp,
                        tonalElevation = 0.dp,
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderStrokeDark)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            leftTabs.forEach { (index, item) ->
                                UnselectedTabItem(
                                    label = item.first,
                                    icon = item.second,
                                    onClick = { onTabSelect(index) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                )
                            }
                        }
                    }
                }

                // 2. Selected Standalone Island Pod (gradient border kept, zero shadow)
                Surface(
                    modifier = Modifier
                        .weight(1.30f)
                        .height(60.dp),
                    shape = RoundedCornerShape(22.dp),
                    color = MidnightCardSurface,
                    shadowElevation = 0.dp,
                    tonalElevation = 0.dp,
                    border = androidx.compose.foundation.BorderStroke(
                        width = 1.6.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                ElectricBrandCyan,
                                BrandPrimaryBlue
                            )
                        )
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(4.dp)
                    ) {
                        SelectedTabItem(
                            label = selectedItem.first,
                            icon = selectedItem.second,
                            onClick = { onTabSelect(safeTab) },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                // 3. Right Island Pod (border kept, zero shadow)
                if (rightTabs.isNotEmpty()) {
                    Surface(
                        modifier = Modifier
                            .weight(rightTabs.size.toFloat())
                            .height(60.dp),
                        shape = RoundedCornerShape(22.dp),
                        color = MidnightCardSurface,
                        shadowElevation = 0.dp,
                        tonalElevation = 0.dp,
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderStrokeDark)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            rightTabs.forEach { (index, item) ->
                                UnselectedTabItem(
                                    label = item.first,
                                    icon = item.second,
                                    onClick = { onTabSelect(index) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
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
private fun UnselectedTabItem(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .bouncyClick(onClick)
            .padding(horizontal = 2.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = TextMuted,
                modifier = Modifier.size(19.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextMuted
                ),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Composable
private fun SelectedTabItem(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    var spinTrigger by remember { mutableIntStateOf(0) }

    val iconAnim = remember { Animatable(0f) }

    LaunchedEffect(label, spinTrigger) {
        try {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        } catch (_: Exception) {}

        iconAnim.snapTo(0f)
        iconAnim.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = 0.54f,
                stiffness = 240f
            )
        )
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .bouncyClick {
                onClick()
                spinTrigger++
            }
            .padding(horizontal = 4.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .clipToBounds()
        ) {
            val cameraDist = 16f * density.density
            val iconProgress = iconAnim.value
            val iconScale = 0.94f + (iconProgress * 0.14f)
            val iconAlpha = iconProgress.coerceIn(0f, 1f)

            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = BrandPrimaryBlue,
                modifier = Modifier
                    .size(19.dp)
                    .graphicsLayer {
                        cameraDistance = cameraDist
                        translationY = (1f - iconProgress) * -18.dp.toPx()
                        rotationX = (1f - iconProgress) * -80f
                        scaleX = iconScale
                        scaleY = iconScale
                        alpha = iconAlpha
                    }
            )

            Spacer(modifier = Modifier.height(2.dp))

            StaggeredReelText(
                text = label,
                trigger = spinTrigger
            )
        }
    }
}

@Composable
private fun StaggeredReelText(
    text: String,
    trigger: Int,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val clusters = remember(text) {
        val list = mutableListOf<String>()
        var i = 0
        while (i < text.length) {
            val c = text[i]
            if (c.isHighSurrogate() && i + 1 < text.length && text[i + 1].isLowSurrogate()) {
                list.add(text.substring(i, i + 2))
                i += 2
            } else {
                list.add(c.toString())
                i++
            }
        }
        list
    }

    val charAnims = remember(clusters) {
        List(clusters.size) { Animatable(1f) }
    }

    LaunchedEffect(text, trigger) {
        charAnims.forEach { it.snapTo(0f) }
        charAnims.forEachIndexed { index, anim ->
            launch {
                delay(index * 55L)
                anim.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = 0.62f,
                        stiffness = 200f
                    )
                )
            }
        }
    }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val cameraDist = 16f * density.density
        clusters.forEachIndexed { index, cluster ->
            val progress = charAnims.getOrNull(index)?.value ?: 1f
            val alphaVal = progress.coerceIn(0f, 1f)

            Text(
                text = cluster,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = BrandPrimaryBlue
                ),
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.graphicsLayer {
                    cameraDistance = cameraDist
                    translationY = (1f - progress) * 14.dp.toPx()
                    rotationX = (1f - progress) * 65f
                    alpha = alphaVal
                }
            )
        }
    }
}
