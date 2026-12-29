package com.digitalchopda.shared.presentation.dashboard

import com.digitalchopda.shared.LocalChopdaContainer
import com.digitalchopda.shared.platformCurrentHourOfDay
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowOutward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import com.digitalchopda.shared.core.designsystem.BentoAmberCircle
import com.digitalchopda.shared.core.designsystem.BentoAmberInk
import com.digitalchopda.shared.core.designsystem.BentoAmberTint
import com.digitalchopda.shared.core.designsystem.BentoBlueCircle
import com.digitalchopda.shared.core.designsystem.BentoBlueInk
import com.digitalchopda.shared.core.designsystem.BentoBlueTint
import com.digitalchopda.shared.core.designsystem.BentoEmeraldCircle
import com.digitalchopda.shared.core.designsystem.BentoEmeraldInk
import com.digitalchopda.shared.core.designsystem.BentoEmeraldTint
import com.digitalchopda.shared.core.designsystem.BentoRoseCircle
import com.digitalchopda.shared.core.designsystem.BentoRoseInk
import com.digitalchopda.shared.core.designsystem.BentoRoseTint
import com.digitalchopda.shared.core.designsystem.BorderStrokeDark
import com.digitalchopda.shared.core.designsystem.BrandAccentSoft
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueBorder
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk
import com.digitalchopda.shared.core.designsystem.ChopdaAmountPrivacyToggle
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
import com.digitalchopda.shared.core.designsystem.HeroRoyalBorder
import com.digitalchopda.shared.core.designsystem.HeroRoyalEnd
import com.digitalchopda.shared.core.designsystem.HeroRoyalMid
import com.digitalchopda.shared.core.designsystem.HeroRoyalStart
import com.digitalchopda.shared.resources.Res
import com.digitalchopda.shared.resources.illus_kpi_collected
import com.digitalchopda.shared.resources.illus_kpi_payables
import com.digitalchopda.shared.resources.illus_kpi_pending
import org.jetbrains.compose.resources.painterResource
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
    onNavigateToProductDetail: (productId: Long) -> Unit = {},
    onNavigateToDocumentDetail: (docType: String, docId: Long) -> Unit = { _, _ -> },
    onNavigateToCashAndBank: () -> Unit = {},
    onNavigateToExpenses: () -> Unit = {},
    onNavigateToGst: () -> Unit = {},
    onNavigateToCreateCreditNote: () -> Unit = {},
    onNavigateToInvoiceSettings: () -> Unit = {},
    onNavigateToVoiceBilling: () -> Unit = {},
    onNavigateToScanSlip: (mode: String) -> Unit = {},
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
    var showAllOptionsSheet by remember { mutableStateOf(false) }
    var showCashierShiftSheet by remember { mutableStateOf(false) }
    var hideAmounts by remember { mutableStateOf(false) }
    var showPeriodMenu by remember { mutableStateOf(false) }
    var activeAgingSheet by remember { mutableStateOf<String?>(null) } // "receivables" or "payables"
    var showQuickVoucherSheet by remember { mutableStateOf(false) }
    var showRemindDuesModal by remember { mutableStateOf(false) }
    var voucherPreFillParty by remember { mutableStateOf("") }
    var voucherPreFillAmount by remember { mutableStateOf("") }
    var voucherPreFillIsJama by remember { mutableStateOf(true) }

    val isDark = ThemeManager.isDarkActive
    val pageBg = if (isDark) DeepObsidianCanvas else Color(0xFFF5F7FB)
    val surfaceBg = if (isDark) MidnightCardSurface else Color.White
    val borderCol = if (isDark) BorderStrokeDark else Color(0xFFE2E8F0)
    val inkPrimary = if (isDark) TextWhite else Color(0xFF121C2E)
    val inkMuted = if (isDark) TextMuted else Color(0xFF526179)
    val brandBlue = if (isDark) Color(0xFF5A96F8) else Color(0xFF1D4ED8)
    val brandBlueFill = if (isDark) Color(0xFF3B82F6) else Color(0xFF2563EB)
    val brandBlueSoft = if (isDark) Color(0xFF1E293B) else Color(0xFFEBF2FF)
    val heroCardBg = if (isDark) Color(0xFF161F30) else Color(0xFF0B1220)
    val heroCardBorder = if (isDark) Color(0xFF2A3A57) else Color.Transparent
    val emeraldInk = if (isDark) Color(0xFF34D399) else Color(0xFF047857)
    val emeraldSoft = if (isDark) Color(0xFF0B2A20) else Color(0xFFE8F8F1)
    val rubyInk = if (isDark) Color(0xFFF87171) else Color(0xFFB91C1C)
    val rubySoft = if (isDark) Color(0xFF2F1414) else Color(0xFFFEEFEF)
    val amberInk = if (isDark) Color(0xFFFBBF24) else Color(0xFF92400E)
    val amberSoft = if (isDark) Color(0xFF2C220D) else Color(0xFFFFF5E3)
    val periodLabels = remember {
        listOf(
            "5d" to "Last 5 days",
            "30d" to "Last 30 days",
            "3m" to "Last 3 months",
            "6m" to "Last 6 months",
            "1y" to "Last 1 year"
        )
    }
    val currentPeriodLabel = periodLabels.firstOrNull { it.first.equals(selectedPeriod, ignoreCase = true) }?.second ?: "Last 30 days"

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
            .background(pageBg)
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
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            // 1. Clean Compact Workspace Header (Brand Initials + Firm Pill + Quick Settings)
            item {
                val firmLabel = activeCompany.firmName.ifBlank { "DigitalChopda" }
                val initials = remember(firmLabel) {
                    firmLabel.trim().split(Regex("\\s+"))
                        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
                        .take(2).joinToString("").ifBlank { "DC" }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(pageBg)
                        .statusBarsPadding()
                        .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(BentoBlueCircle)
                            .border(1.dp, BrandPrimaryBlueBorder, RoundedCornerShape(13.dp))
                            .clickable { showCompanySheet = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initials,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = BentoBlueInk,
                            letterSpacing = (-0.3).sp
                        )
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .clip(RoundedCornerShape(12.dp))
                            .background(surfaceBg)
                            .border(1.dp, borderCol, RoundedCornerShape(12.dp))
                            .clickable { showCompanySheet = true }
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = firmLabel,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = inkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = "Switch business",
                            tint = inkMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(surfaceBg)
                            .border(1.dp, borderCol, RoundedCornerShape(13.dp))
                            .bouncyClick { onNavigateToSettings() }
                            .semantics { contentDescription = "Open settings" },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = null,
                            tint = inkPrimary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }

            // 1.2 Offline Connectivity Banner (only visible when disconnected)
            if (!isOnline) {
                item {
                    Box(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp)) {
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
                            .padding(start = 20.dp, end = 20.dp, top = 12.dp)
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

            // 2. Royal Blue Nested Bento Hero Card (3D clay micro-illustrations + privacy toggle)
            item {
                val totalBilledVal = revenueChartData.totalBilled
                val totalCollectedVal = revenueChartData.totalCollected
                val collectedFraction = if (totalBilledVal > 0.0) {
                    (totalCollectedVal / totalBilledVal).toFloat().coerceIn(0f, 1f)
                } else 0f
                val collectedPercentInt = kotlin.math.round(collectedFraction * 100f).toInt()
                val invoiceWord = if (revenueChartData.totalInvoices == 1) "bill" else "bills"
                val displayHeroTotal = if (hideAmounts) "₹ ••••••" else CurrencyFormatter.formatCurrency(totalBilledVal)
                val displayCollected = if (hideAmounts) "••••" else CurrencyFormatter.formatCurrency(totalCollectedVal)
                val displayReceivable = if (hideAmounts) "••••" else if (kotlin.math.abs(receivablesAging.total) >= 1_00_00_000.0) {
                    CurrencyFormatter.formatCompactINR(receivablesAging.total)
                } else {
                    CurrencyFormatter.formatCurrency(receivablesAging.total)
                }
                val displayPayable = if (hideAmounts) "••••" else if (kotlin.math.abs(payablesAging.total) >= 1_00_00_000.0) {
                    CurrencyFormatter.formatCompactINR(payablesAging.total)
                } else {
                    CurrencyFormatter.formatCurrency(payablesAging.total)
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 10.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(HeroRoyalStart, HeroRoyalMid, HeroRoyalEnd)
                            )
                        )
                        .then(
                            if (isDark) Modifier.border(1.dp, HeroRoyalBorder, RoundedCornerShape(24.dp))
                            else Modifier
                        )
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Header row: Performance + Period pill
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Performance",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White.copy(alpha = 0.88f)
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Color.White.copy(alpha = 0.14f))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "${CurrencyFormatter.formatIndianCount(revenueChartData.totalInvoices)} $invoiceWord",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White.copy(alpha = 0.92f)
                                )
                            }
                        }
                        Box {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Color.White.copy(alpha = 0.14f))
                                    .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(20.dp))
                                    .clickable { showPeriodMenu = true }
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = currentPeriodLabel.replace("Last ", "").uppercase(),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.4.sp,
                                    color = Color.White,
                                    maxLines = 1
                                )
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = "Choose period",
                                    tint = Color.White.copy(alpha = 0.9f),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            DropdownMenu(
                                expanded = showPeriodMenu,
                                onDismissRequest = { showPeriodMenu = false },
                                modifier = Modifier.background(surfaceBg)
                            ) {
                                periodLabels.forEach { (code, label) ->
                                    val isSel = selectedPeriod.equals(code, ignoreCase = true)
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = label,
                                                fontSize = 13.sp,
                                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isSel) brandBlue else inkPrimary
                                            )
                                        },
                                        onClick = {
                                            viewModel.setPeriod(code)
                                            showPeriodMenu = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Big primary KPI + Privacy eye + Remind pill
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = displayHeroTotal,
                            fontSize = 34.sp,
                            lineHeight = 40.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-1.1).sp,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        ChopdaAmountPrivacyToggle(
                            hidden = hideAmounts,
                            onToggle = { hideAmounts = !hideAmounts }
                        )
                    }

                    // Subtle organic wave progress divider + Remind Dues pill
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Canvas(
                            modifier = Modifier
                                .weight(1f)
                                .height(10.dp)
                        ) {
                            val cy = size.height / 2f
                            val wavePath = Path().apply {
                                moveTo(0f, cy)
                                val seg = 22f
                                var x = 0f
                                var up = true
                                while (x < size.width) {
                                    val nx = (x + seg).coerceAtMost(size.width)
                                    quadraticTo((x + nx) / 2f, if (up) cy - 4f else cy + 4f, nx, cy)
                                    x = nx
                                    up = !up
                                }
                            }
                            drawPath(
                                path = wavePath,
                                color = Color.White.copy(alpha = 0.28f),
                                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                            )
                            val progEnd = size.width * collectedFraction.coerceAtLeast(0.06f)
                            val progPath = Path().apply {
                                moveTo(0f, cy)
                                val seg = 22f
                                var x = 0f
                                var up = true
                                while (x < progEnd) {
                                    val nx = (x + seg).coerceAtMost(progEnd)
                                    quadraticTo((x + nx) / 2f, if (up) cy - 4f else cy + 4f, nx, cy)
                                    x = nx
                                    up = !up
                                }
                            }
                            drawPath(
                                path = progPath,
                                color = Color(0xFF6EE7B7),
                                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White)
                                .bouncyClick { sendAllReminders() }
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Phone,
                                contentDescription = null,
                                tint = Color(0xFF1D4ED8),
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "Remind Dues",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E3A8A),
                                maxLines = 1
                            )
                        }
                    }

                    // Asymmetric Nested 3-Tile Pastel Bento Grid (SpeakBill rhythm, DigitalChopda data + 3D WebPs)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(216.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Tall Left Card: Collected Volume + 3D Blue Wallet
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(18.dp))
                                .background(BentoBlueTint)
                                .bouncyClick { onNavigateToCashAndBank() }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(138.dp)
                                    .align(Alignment.BottomEnd)
                                    .offset(x = 24.dp, y = 26.dp)
                                    .clip(CircleShape)
                                    .background(BentoBlueCircle)
                            )
                            Image(
                                painter = painterResource(Res.drawable.illus_kpi_collected),
                                contentDescription = null,
                                modifier = Modifier
                                    .size(92.dp)
                                    .align(Alignment.BottomEnd)
                                    .padding(end = 6.dp, bottom = 4.dp)
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(20.dp))
                                            .background(surfaceBg.copy(alpha = 0.92f))
                                            .padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(BrandPrimaryBlue)
                                        )
                                        Text(
                                            text = "Collected",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isDark) Color(0xFFE2E8F0) else Color(0xFF0F172A),
                                            maxLines = 1
                                        )
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = displayCollected,
                                            fontSize = 20.sp,
                                            lineHeight = 24.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = (-0.5).sp,
                                            color = BentoBlueInk,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "$collectedPercentInt% of billed",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = inkMuted,
                                            maxLines = 1
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .border(1.2.dp, BentoBlueInk.copy(alpha = 0.6f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ArrowOutward,
                                        contentDescription = "Open Cash & Bank",
                                        tint = BentoBlueInk,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }

                        // Right Column: 2 Stacked Pastel Cards (Pending Due + Payables)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Top Right: Pending Due (Receivables) + 3D Amber Hourglass
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(BentoAmberTint)
                                    .bouncyClick { activeAgingSheet = "receivables" }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(86.dp)
                                        .align(Alignment.BottomEnd)
                                        .offset(x = 18.dp, y = 18.dp)
                                        .clip(CircleShape)
                                        .background(BentoAmberCircle)
                                )
                                Image(
                                    painter = painterResource(Res.drawable.illus_kpi_pending),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(56.dp)
                                        .align(Alignment.BottomEnd)
                                        .padding(end = 4.dp, bottom = 3.dp)
                                )
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(20.dp))
                                            .background(surfaceBg.copy(alpha = 0.92f))
                                            .padding(horizontal = 7.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.5.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFFD97706))
                                        )
                                        Text(
                                            text = "Pending Due",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isDark) Color(0xFFE2E8F0) else Color(0xFF0F172A),
                                            maxLines = 1
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = displayReceivable,
                                            fontSize = 16.5.sp,
                                            lineHeight = 20.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = (-0.4).sp,
                                            color = BentoAmberInk,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "$overdueInvoicesCount overdue",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (overdueInvoicesCount > 0) rubyInk else inkMuted,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }

                            // Bottom Right: Payables + 3D Coral Receipt
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(BentoRoseTint)
                                    .bouncyClick { activeAgingSheet = "payables" }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(86.dp)
                                        .align(Alignment.BottomEnd)
                                        .offset(x = 18.dp, y = 18.dp)
                                        .clip(CircleShape)
                                        .background(BentoRoseCircle)
                                )
                                Image(
                                    painter = painterResource(Res.drawable.illus_kpi_payables),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(56.dp)
                                        .align(Alignment.BottomEnd)
                                        .padding(end = 4.dp, bottom = 3.dp)
                                )
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(20.dp))
                                            .background(surfaceBg.copy(alpha = 0.92f))
                                            .padding(horizontal = 7.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.5.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFFDC2626))
                                        )
                                        Text(
                                            text = "Payables",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isDark) Color(0xFFE2E8F0) else Color(0xFF0F172A),
                                            maxLines = 1
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = displayPayable,
                                            fontSize = 16.5.sp,
                                            lineHeight = 20.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = (-0.4).sp,
                                            color = BentoRoseInk,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "$overdueBillsCount ${if (overdueBillsCount == 1) "party" else "parties"}",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = inkMuted,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. Clean 4-Tile Quick Actions Strip + All Options Chevron (SpeakBill rhythm)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Quick Actions",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = inkPrimary
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(BrandPrimaryBlue)
                                .bouncyClick { showAllOptionsSheet = true }
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                .semantics { contentDescription = "View all options" },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val quickItems = listOf(
                            Triple("New Invoice", Icons.Default.Description) {
                                if (activeCompany.isExpired) onOpenSubscriptionModal() else onNavigateToCreateInvoice("invoice", 0L)
                            },
                            Triple("Parties", Icons.Default.People) { onNavigateToParty() },
                            Triple("Cash & Bank", Icons.Default.PointOfSale) { onNavigateToCashAndBank() },
                            Triple("Inventory", Icons.Default.Inventory2) { onNavigateToStock() }
                        )
                        quickItems.forEach { (label, icon, onClick) ->
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(surfaceBg)
                                    .border(1.dp, borderCol, RoundedCornerShape(16.dp))
                                    .bouncyClick { onClick() }
                                    .padding(vertical = 12.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(BentoBlueTint),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = label,
                                        tint = BrandPrimaryBlue,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    lineHeight = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = inkPrimary,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // 4. Sales Performance (exact parity with Web Dashboard SalesAnalyticsChart)
            item {
                Box(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 24.dp)) {
                    SalesAndBillingDynamicsCard(
                        chartData = revenueChartData,
                        periodLabel = currentPeriodLabel
                    )
                }
            }

            // 5. Collections Queue (KHATA · COLLECTIONS)
            item {
                Box(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 24.dp)) {
                    val filteredFollowups = remember(urgentFollowups) {
                        urgentFollowups.filter { it.balanceDue > 0.01 }
                    }
                    UrgentFollowupsSection(
                        followups = filteredFollowups,
                        onInvoiceClick = { item ->
                            scope.launch {
                                val remoteId = item.id
                                val invNum = item.invoiceNumber?.trim().orEmpty()
                                val resolved = (if (remoteId != null && remoteId > 0L) {
                                    billingRepository.getInvoiceByServerOrderId(remoteId)
                                } else null)
                                    ?: (if (invNum.isNotBlank()) {
                                        billingRepository.getInvoiceByNumber(activeCompany.id, invNum)
                                    } else null)
                                    ?: (if (remoteId != null && remoteId > 0L) {
                                        billingRepository.getInvoiceById(remoteId)
                                    } else null)
                                if (resolved != null && resolved.id > 0L) {
                                    onNavigateToDocumentDetail("invoice", resolved.id)
                                } else {
                                    onNavigateToBilling()
                                }
                            }
                        },
                        onOpenCollections = { sendAllReminders() }
                    )
                }
            }

            // 6. Inventory Exceptions (INVENTORY)
            if (lowStockList.isNotEmpty()) {
                item {
                    Box(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 24.dp)) {
                        LowStockRadarSection(
                            items = lowStockList,
                            onItemClick = { item ->
                                scope.launch {
                                    val repo = productRepository
                                    val remoteId = item.id
                                    val prodName = item.name?.trim().orEmpty()
                                    val resolved = if (repo != null) {
                                        (if (remoteId != null && remoteId > 0L) {
                                            repo.getProductByServerId(activeCompany.id, remoteId)
                                        } else null)
                                            ?: (if (remoteId != null && remoteId > 0L) {
                                                repo.getProductById(remoteId)
                                            } else null)
                                            ?: (if (prodName.isNotBlank()) {
                                                repo.getProductByName(activeCompany.id, prodName)
                                            } else null)
                                    } else null
                                    if (resolved != null && resolved.id > 0L) {
                                        onNavigateToProductDetail(resolved.id)
                                    } else {
                                        onNavigateToStock()
                                    }
                                }
                            },
                            onReviewStock = { onNavigateToStock() }
                        )
                    }
                }
            }

            // 7. Business Snapshot (PARTIES & PRODUCTS)
            item {
                Box(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 20.dp)) {
                    SpotlightIntelligenceSection(
                        topCustomer = topCustomers.firstOrNull(),
                        topDebtor = topDebtors.firstOrNull(),
                        topProduct = topProducts.firstOrNull(),
                        onPartyClick = { partyId ->
                            if (partyId > 0L) onNavigateToPartyDetail(partyId, 0)
                            else onNavigateToParty()
                        },
                        onProductClick = { onNavigateToStock() }
                    )
                }
            }
        }
        }

        // Light status bar backdrop matching the crisp white workspace header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .background(surfaceBg)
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

    if (showAllOptionsSheet) {
        AllOptionsSheet(
            onDismiss = { showAllOptionsSheet = false },
            onCreateInvoice = {
                if (activeCompany.isExpired) onOpenSubscriptionModal()
                else onNavigateToCreateInvoice("invoice", 0L)
            },
            onCreateQuotation = {
                if (activeCompany.isExpired) onOpenSubscriptionModal()
                else onNavigateToCreateInvoice("quotation", 0L)
            },
            onCreateCreditNote = { onNavigateToCreateCreditNote() },
            onOpenBillingHub = { onNavigateToBilling() },
            onOpenParties = { onNavigateToParty() },
            onRecordPurchase = {
                if (activeCompany.isExpired) onOpenSubscriptionModal()
                else onNavigateToRecordPurchase()
            },
            onOpenProducts = { onNavigateToStock() },
            onOpenCashAndBank = { onNavigateToCashAndBank() },
            onOpenExpenses = {
                if (activeCompany.isExpired) onOpenSubscriptionModal()
                else onNavigateToExpenses()
            },
            onOpenCashierShift = {
                if (activeCompany.isExpired) onOpenSubscriptionModal()
                else showCashierShiftSheet = true
            },
            onOpenGstReports = { onNavigateToGst() },
            onOpenSettings = { onNavigateToSettings() },
            onOpenInvoiceSettings = { onNavigateToInvoiceSettings() },
            onOpenVoiceBilling = {
                if (activeCompany.isExpired) onOpenSubscriptionModal()
                else onNavigateToVoiceBilling()
            },
            onOpenAiScan = { mode ->
                if (activeCompany.isExpired) onOpenSubscriptionModal()
                else onNavigateToScanSlip(mode)
            }
        )
    }

    if (showCashierShiftSheet) {
        com.digitalchopda.shared.presentation.treasury.CashierShiftSheet(
            onDismiss = { showCashierShiftSheet = false },
            container = container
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
        val pendingDebtors = remember(topDebtors) { topDebtors.filter { it.balanceDue > 0.01 } }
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

@Composable
private fun SalesAndBillingDynamicsCard(
    chartData: RevenueChartData,
    periodLabel: String,
    modifier: Modifier = Modifier
) {
    val isDark = ThemeManager.isDarkActive
    val primaryLineColor = if (isDark) Color(0xFF5A96F8) else Color(0xFF2563EB)
    val surfaceBg = if (isDark) MidnightCardSurface else Color.White
    val trackBg = if (isDark) ElevatedSlate else Color(0xFFF5F7FB)
    val borderCol = if (isDark) BorderStrokeDark else Color(0xFFE2E8F0)
    val inkPrimary = if (isDark) TextWhite else Color(0xFF121C2E)
    val inkMuted = if (isDark) TextMuted else Color(0xFF526179)
    val gridColor = borderCol
    val peakGuideColor = if (isDark) Color(0xFF3B5A8C) else Color(0xFFCADAFE)
    val points = chartData.points

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        // External Section Heading (matching Figma editorial hierarchy)
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "REVENUE INTELLIGENCE",
                fontSize = 10.sp,
                lineHeight = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.9.sp,
                color = inkMuted
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Sales performance",
                    fontSize = 23.sp,
                    lineHeight = 29.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.65).sp,
                    color = inkPrimary
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = trackBg,
                    border = androidx.compose.foundation.BorderStroke(1.dp, borderCol)
                ) {
                    Text(
                        text = periodLabel,
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = inkMuted,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(17.dp),
            color = surfaceBg,
            border = androidx.compose.foundation.BorderStroke(1.dp, borderCol)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 3 Executive Inline Metrics (SALES BILLED | INVOICES | AVERAGE TICKET)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "SALES BILLED",
                            fontSize = 9.sp,
                            lineHeight = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.4.sp,
                            color = inkMuted,
                            maxLines = 1
                        )
                        Text(
                            text = if (kotlin.math.abs(chartData.totalBilled) >= 1_00_00_000.0) {
                                CurrencyFormatter.formatCompactINR(chartData.totalBilled)
                            } else {
                                CurrencyFormatter.formatCurrency(chartData.totalBilled)
                            },
                            fontSize = 15.sp,
                            lineHeight = 19.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.25).sp,
                            color = inkPrimary,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Column(
                        modifier = Modifier.weight(0.75f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "INVOICES",
                            fontSize = 9.sp,
                            lineHeight = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.4.sp,
                            color = inkMuted,
                            maxLines = 1
                        )
                        Text(
                            text = CurrencyFormatter.formatIndianCount(chartData.totalInvoices),
                            fontSize = 15.sp,
                            lineHeight = 19.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.25).sp,
                            color = inkPrimary,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1.1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "AVERAGE TICKET",
                            fontSize = 9.sp,
                            lineHeight = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.4.sp,
                            color = inkMuted,
                            maxLines = 1
                        )
                        Text(
                            text = CurrencyFormatter.formatCurrencyExact(chartData.averageTicket),
                            fontSize = 15.sp,
                            lineHeight = 19.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.25).sp,
                            color = inkPrimary,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                HorizontalDivider(color = borderCol, thickness = 1.dp)

                if (points.isNotEmpty()) {
                    val maxVal = (points.maxOfOrNull { it.billed } ?: 100.0).coerceAtLeast(100.0)
                    val midVal = maxVal / 2.0
                    val peakIdx = points.indices.maxByOrNull { points[it].billed } ?: points.lastIndex

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(133.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier
                                    .width(50.dp)
                                    .fillMaxHeight()
                                    .padding(end = 6.dp),
                                verticalArrangement = Arrangement.SpaceBetween,
                                horizontalAlignment = Alignment.Start
                            ) {
                                Text(
                                    text = CurrencyFormatter.formatCompactINR(maxVal),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = inkMuted,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Text(
                                    text = CurrencyFormatter.formatCompactINR(midVal),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = inkMuted,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Text(
                                    text = "₹0",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = inkMuted,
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

                                listOf(0.06f, 0.50f, 0.94f).forEach { frac ->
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
                                    val y = (h * 0.94f) - (norm * (h * 0.88f))
                                    Offset(x, y)
                                }

                                val peakCoord = coords.getOrNull(peakIdx)
                                if (peakCoord != null && points[peakIdx].billed > 0.0) {
                                    drawLine(
                                        color = peakGuideColor,
                                        start = Offset(peakCoord.x, h * 0.06f),
                                        end = Offset(peakCoord.x, h * 0.94f),
                                        strokeWidth = 1.dp.toPx(),
                                        pathEffect = dashEffect
                                    )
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
                                    lineTo(coords.last().x, h * 0.94f)
                                    lineTo(coords.first().x, h * 0.94f)
                                    close()
                                }
                                drawPath(
                                    path = fillPath,
                                    brush = Brush.verticalGradient(
                                        listOf(
                                            primaryLineColor.copy(alpha = 0.23f),
                                            primaryLineColor.copy(alpha = 0.025f)
                                        )
                                    )
                                )
                                drawPath(
                                    path = strokePath,
                                    color = primaryLineColor,
                                    style = Stroke(width = 2.7.dp.toPx(), cap = StrokeCap.Round)
                                )
                                if (peakCoord != null && points[peakIdx].billed > 0.0) {
                                    drawCircle(color = Color.White, radius = 4.5.dp.toPx(), center = peakCoord)
                                    drawCircle(
                                        color = primaryLineColor,
                                        radius = 4.5.dp.toPx(),
                                        center = peakCoord,
                                        style = Stroke(width = 2.dp.toPx())
                                    )
                                }
                            }
                        }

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
                                .padding(start = 50.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            xAxisPoints.forEach { pt ->
                                Text(
                                    text = pt.label,
                                    fontSize = 9.sp,
                                    lineHeight = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = inkMuted,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    // Minimal Chart Legend
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(primaryLineColor, RoundedCornerShape(1.5.dp))
                        )
                        Text(
                            text = "Sales billed",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = inkMuted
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
    onInvoiceClick: (com.digitalchopda.shared.network.ApiUrgentFollowupDto) -> Unit,
    onOpenCollections: () -> Unit
) {
    val isDark = ThemeManager.isDarkActive
    val surfaceBg = if (isDark) MidnightCardSurface else Color.White
    val headerBandBg = if (isDark) ElevatedSlate else Color(0xFFF8FAFD)
    val borderCol = if (isDark) BorderStrokeDark else Color(0xFFE2E8F0)
    val hairlineCol = if (isDark) BorderStrokeDark.copy(alpha = 0.7f) else Color(0xFFE9EEF5)
    val inkPrimary = if (isDark) TextWhite else Color(0xFF121C2E)
    val inkMuted = if (isDark) TextMuted else Color(0xFF526179)
    val rubyInk = if (isDark) Color(0xFFF87171) else Color(0xFFB91C1C)
    val rubySoft = if (isDark) Color(0xFF2F1414) else Color(0xFFFFF1F1)
    val emeraldInk = if (isDark) Color(0xFF34D399) else Color(0xFF047857)
    val emeraldSoft = if (isDark) Color(0xFF0B2A20) else Color(0xFFE8F8F1)
    val blueInk = if (isDark) Color(0xFF5A96F8) else Color(0xFF1D4ED8)

    val visibleFollowups = remember(followups) { followups.take(5) }
    val listedTotal = remember(visibleFollowups) { visibleFollowups.sumOf { it.balanceDue } }
    val maxDaysOverdue = remember(visibleFollowups) { visibleFollowups.maxOfOrNull { it.daysPending } ?: 0 }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Section heading
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "KHATA · COLLECTIONS",
                fontSize = 10.sp,
                lineHeight = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp,
                color = inkMuted
            )
            Text(
                text = "Collections queue",
                fontSize = 23.sp,
                lineHeight = 29.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.65).sp,
                color = inkPrimary
            )
        }

        // Enterprise Ledger Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(17.dp))
                .background(surfaceBg)
                .border(1.dp, borderCol, RoundedCornerShape(17.dp))
        ) {
            if (visibleFollowups.isEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(emeraldSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = emeraldInk,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "All invoices settled",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = inkPrimary
                        )
                        Text(
                            text = "No overdue receivables in queue.",
                            fontSize = 11.5.sp,
                            color = inkMuted
                        )
                    }
                }
            } else {
                // Summary header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 13.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "LISTED INVOICE BALANCE",
                            fontSize = 10.sp,
                            lineHeight = 13.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp,
                            color = inkMuted
                        )
                        Text(
                            text = CurrencyFormatter.formatCurrency(listedTotal),
                            fontSize = 31.sp,
                            lineHeight = 38.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-1.05).sp,
                            color = inkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (maxDaysOverdue > 0) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(rubySoft)
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = rubyInk,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "$maxDaysOverdue ${if (maxDaysOverdue == 1) "day" else "days"} overdue",
                                fontSize = 11.sp,
                                lineHeight = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = rubyInk,
                                maxLines = 1
                            )
                        }
                    }
                }

                HorizontalDivider(thickness = 1.dp, color = hairlineCol)

                // Sub-header strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(headerBandBg)
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${followups.size} OVERDUE ${if (followups.size == 1) "INVOICE" else "INVOICES"}",
                        fontSize = 10.sp,
                        lineHeight = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                        color = inkMuted,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "BALANCE DUE",
                        fontSize = 10.sp,
                        lineHeight = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                        color = inkMuted
                    )
                    Spacer(modifier = Modifier.width(22.dp))
                }

                HorizontalDivider(thickness = 1.dp, color = hairlineCol)

                // Invoice rows
                visibleFollowups.forEachIndexed { idx, item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onInvoiceClick(item) }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = item.invoiceNumber?.takeIf { it.isNotBlank() } ?: "Invoice",
                                fontSize = 13.sp,
                                lineHeight = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = inkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = item.customerName?.takeIf { it.isNotBlank() } ?: "Customer",
                                fontSize = 11.sp,
                                lineHeight = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = inkMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = CurrencyFormatter.formatCurrency(item.balanceDue),
                            fontSize = 14.sp,
                            lineHeight = 18.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.2).sp,
                            color = inkPrimary,
                            maxLines = 1
                        )
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Open invoice",
                            tint = inkMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    HorizontalDivider(thickness = 1.dp, color = hairlineCol)
                }

                // Footer action
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .clickable { onOpenCollections() }
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Open collections",
                        fontSize = 12.sp,
                        lineHeight = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = blueInk
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = blueInk,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 7. INVENTORY EXCEPTIONS (Replenishment worklist table)
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun LowStockRadarSection(
    items: List<com.digitalchopda.shared.network.ApiLowStockItemDto>,
    onItemClick: (com.digitalchopda.shared.network.ApiLowStockItemDto) -> Unit,
    onReviewStock: () -> Unit
) {
    val isDark = ThemeManager.isDarkActive
    val surfaceBg = if (isDark) MidnightCardSurface else Color.White
    val headerBandBg = if (isDark) ElevatedSlate else Color(0xFFF8FAFD)
    val borderCol = if (isDark) BorderStrokeDark else Color(0xFFE2E8F0)
    val hairlineCol = if (isDark) BorderStrokeDark.copy(alpha = 0.7f) else Color(0xFFE9EEF5)
    val inkPrimary = if (isDark) TextWhite else Color(0xFF121C2E)
    val inkMuted = if (isDark) TextMuted else Color(0xFF526179)
    val rubyInk = if (isDark) Color(0xFFF87171) else Color(0xFFB91C1C)
    val amberInk = if (isDark) Color(0xFFFBBF24) else Color(0xFF92400E)
    val amberSoft = if (isDark) Color(0xFF2C220D) else Color(0xFFFFF4E1)
    val blueInk = if (isDark) Color(0xFF5A96F8) else Color(0xFF1D4ED8)

    val belowZeroCount = items.count { it.stockQuantity <= 0.0 }
    val summaryTitle = when {
        belowZeroCount == items.size -> "$belowZeroCount ${if (belowZeroCount == 1) "item" else "items"} below zero"
        belowZeroCount > 0 -> "$belowZeroCount below zero · ${items.size} total alerts"
        else -> "${items.size} ${if (items.size == 1) "item" else "items"} below minimum"
    }
    val visibleItems = remember(items) { items.sortedBy { it.stockQuantity }.take(5) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Section heading
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "INVENTORY",
                fontSize = 10.sp,
                lineHeight = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp,
                color = inkMuted
            )
            Text(
                text = "Inventory exceptions",
                fontSize = 23.sp,
                lineHeight = 29.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.65).sp,
                color = inkPrimary
            )
        }

        // Enterprise Replenishment Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(17.dp))
                .background(surfaceBg)
                .border(1.dp, borderCol, RoundedCornerShape(17.dp))
        ) {
            // Summary header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(amberSoft)
                        .then(
                            if (isDark) Modifier.border(1.dp, Color(0xFF523C14), RoundedCornerShape(10.dp))
                            else Modifier
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Inventory2,
                        contentDescription = null,
                        tint = amberInk,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = summaryTitle,
                        fontSize = 14.sp,
                        lineHeight = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = inkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Units needed to reach minimum stock",
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = inkMuted,
                        maxLines = 1
                    )
                }
            }

            HorizontalDivider(thickness = 1.dp, color = hairlineCol)

            // Table header row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(headerBandBg)
                    .padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Text(
                    text = "ITEM / SKU",
                    fontSize = 10.sp,
                    lineHeight = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp,
                    color = inkMuted,
                    modifier = Modifier.weight(1f)
                )
                Box(modifier = Modifier.width(61.dp), contentAlignment = Alignment.CenterEnd) {
                    Text(
                        text = "ON HAND",
                        fontSize = 10.sp,
                        lineHeight = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                        color = inkMuted,
                        maxLines = 1
                    )
                }
                Box(modifier = Modifier.width(35.dp), contentAlignment = Alignment.CenterEnd) {
                    Text(
                        text = "MIN",
                        fontSize = 10.sp,
                        lineHeight = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                        color = inkMuted,
                        maxLines = 1
                    )
                }
                Box(modifier = Modifier.width(56.dp), contentAlignment = Alignment.CenterEnd) {
                    Text(
                        text = "NEEDED",
                        fontSize = 10.sp,
                        lineHeight = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                        color = inkMuted,
                        maxLines = 1
                    )
                }
            }

            HorizontalDivider(thickness = 1.dp, color = hairlineCol)

            // SKU rows
            visibleItems.forEach { p ->
                val neededUnits = kotlin.math.ceil((p.minStockAlert - p.stockQuantity).coerceAtLeast(0.0)).toInt()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onItemClick(p) }
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = p.name ?: "Product",
                            fontSize = 13.sp,
                            lineHeight = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = inkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = p.sku?.ifBlank { "SKU" } ?: "SKU",
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = inkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Box(modifier = Modifier.width(61.dp), contentAlignment = Alignment.CenterEnd) {
                        Text(
                            text = formatQuantity(p.stockQuantity),
                            fontSize = 14.sp,
                            lineHeight = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (p.stockQuantity <= 0.0) rubyInk else amberInk,
                            maxLines = 1
                        )
                    }
                    Box(modifier = Modifier.width(35.dp), contentAlignment = Alignment.CenterEnd) {
                        Text(
                            text = formatQuantity(p.minStockAlert),
                            fontSize = 13.sp,
                            lineHeight = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = inkMuted,
                            maxLines = 1
                        )
                    }
                    Box(modifier = Modifier.width(56.dp), contentAlignment = Alignment.CenterEnd) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(amberSoft)
                                .padding(horizontal = 7.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "+$neededUnits",
                                fontSize = 11.sp,
                                lineHeight = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = amberInk,
                                maxLines = 1
                            )
                        }
                    }
                }
                HorizontalDivider(thickness = 1.dp, color = hairlineCol)
            }

            // Footer action
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .clickable { onReviewStock() }
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Review stock",
                    fontSize = 12.sp,
                    lineHeight = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = blueInk
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = blueInk,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 8. BUSINESS SNAPSHOT (Unified Parties & Products card)
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun SpotlightIntelligenceSection(
    topCustomer: TopCustomerInfo?,
    topDebtor: TopDebtorInfo?,
    topProduct: TopProductInfo?,
    onPartyClick: (Long) -> Unit = {},
    onProductClick: () -> Unit = {}
) {
    val isDark = ThemeManager.isDarkActive
    val surfaceBg = if (isDark) MidnightCardSurface else Color.White
    val borderCol = if (isDark) BorderStrokeDark else Color(0xFFE2E8F0)
    val hairlineCol = if (isDark) BorderStrokeDark.copy(alpha = 0.7f) else Color(0xFFE9EEF5)
    val inkPrimary = if (isDark) TextWhite else Color(0xFF121C2E)
    val inkMuted = if (isDark) TextMuted else Color(0xFF526179)
    val emeraldInk = if (isDark) Color(0xFF34D399) else Color(0xFF047857)
    val rubyInk = if (isDark) Color(0xFFF87171) else Color(0xFFB91C1C)
    val blueInk = if (isDark) Color(0xFF5A96F8) else Color(0xFF1D4ED8)
    val blueSoft = if (isDark) Color(0xFF1E293B) else Color(0xFFEEF4FF)
    val skuStripBg = if (isDark) Color(0xFF152036) else Color(0xFFF2F6FF)
    val skuIconBg = if (isDark) Color(0xFF1E3256) else Color(0xFFE3EDFF)

    val focusPartyId = topDebtor?.id?.takeIf { it > 0L } ?: topCustomer?.id ?: 0L
    val focusPartyName = topDebtor?.name ?: topCustomer?.name ?: "No party data yet"
    val sameParty = topCustomer != null && topDebtor != null && topCustomer.id == topDebtor.id

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Section heading
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "PARTIES & PRODUCTS",
                fontSize = 10.sp,
                lineHeight = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp,
                color = inkMuted
            )
            Text(
                text = "Business snapshot",
                fontSize = 23.sp,
                lineHeight = 29.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.65).sp,
                color = inkPrimary
            )
        }

        // Single Unified Snapshot Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(17.dp))
                .background(surfaceBg)
                .border(1.dp, borderCol, RoundedCornerShape(17.dp))
        ) {
            // Party in focus header row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onPartyClick(focusPartyId) }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(blueSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.People,
                        contentDescription = null,
                        tint = blueInk,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "PARTY IN FOCUS",
                        fontSize = 10.sp,
                        lineHeight = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                        color = blueInk
                    )
                    Text(
                        text = focusPartyName,
                        fontSize = 15.sp,
                        lineHeight = 19.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.25).sp,
                        color = inkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Open party",
                    tint = inkMuted,
                    modifier = Modifier.size(16.dp)
                )
            }

            HorizontalDivider(thickness = 1.dp, color = hairlineCol)

            // Collected vs Outstanding Split Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onPartyClick(topCustomer?.id ?: 0L) }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "COLLECTED",
                        fontSize = 10.sp,
                        lineHeight = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                        color = inkMuted
                    )
                    Text(
                        text = CurrencyFormatter.formatCurrency(topCustomer?.totalPaid ?: 0.0),
                        fontSize = 23.sp,
                        lineHeight = 29.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.55).sp,
                        color = emeraldInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (sameParty || topCustomer == null) "Top customer" else topCustomer.name,
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = inkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .fillMaxHeight()
                        .background(hairlineCol)
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onPartyClick(topDebtor?.id ?: 0L) }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "OUTSTANDING",
                        fontSize = 10.sp,
                        lineHeight = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                        color = inkMuted
                    )
                    Text(
                        text = CurrencyFormatter.formatCurrency(topDebtor?.balanceDue ?: 0.0),
                        fontSize = 23.sp,
                        lineHeight = 29.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.55).sp,
                        color = rubyInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (sameParty || topDebtor == null) "Top debtor" else topDebtor.name,
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = inkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Fastest-Moving SKU Tinted Bottom Strip
            if (topProduct != null) {
                HorizontalDivider(thickness = 1.dp, color = hairlineCol)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(skuStripBg)
                        .clickable { onProductClick() }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(skuIconBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Assessment,
                            contentDescription = null,
                            tint = blueInk,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "FASTEST-MOVING SKU",
                            fontSize = 10.sp,
                            lineHeight = 13.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp,
                            color = blueInk
                        )
                        Text(
                            text = topProduct.name,
                            fontSize = 14.sp,
                            lineHeight = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = inkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = com.digitalchopda.shared.domain.model.formatQuantity(topProduct.unitsSold),
                            fontSize = 20.sp,
                            lineHeight = 25.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.45).sp,
                            color = inkPrimary
                        )
                        Text(
                            text = if (kotlin.math.abs(topProduct.unitsSold - 1.0) < 0.0001) "unit sold" else "units sold",
                            fontSize = 10.sp,
                            lineHeight = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = inkMuted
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

    val hasUnsavedChanges = partyName != initialPartyName ||
        amount != initialAmount ||
        isJama != initialIsJama ||
        note.isNotBlank()

    ChopdaModalDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        title = "Quick Khata Voucher",
        subtitle = "Record immediate You Got or You Gave transaction",
        icon = Icons.Default.Bolt,
        iconTint = if (isJama) EmeraldJama else RubyUdhar,
        widthFraction = 1f,
        maxHeightFraction = 0.90f,
        scrollable = true,
        isBottomSheet = true,
        hasUnsavedChanges = hasUnsavedChanges,
        buttons = {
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
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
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

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 11. 4-TAB + ELEVATED CENTER QUICK/VOICE ORB DOCK (SpeakBill Ergonomics, Royal Blue Edition)
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun FloatingCapsuleDock(
    currentTab: Int,
    onTabSelect: (Int) -> Unit,
    onCenterActionClick: (() -> Unit)? = null
) {
    val strings = LocalAppStrings.current
    val isDark = ThemeManager.isDarkActive
    val leftItems = remember(strings) {
        listOf(
            Triple(0, strings.navChopda, Icons.AutoMirrored.Filled.MenuBook),
            Triple(1, strings.navParty, Icons.Default.People)
        )
    }
    val rightItems = remember(strings) {
        listOf(
            Triple(2, strings.navBilling, Icons.Default.PointOfSale),
            Triple(3, strings.navProducts, Icons.Default.ShoppingBag)
        )
    }

    val barBg = if (isDark) MidnightCardSurface else Color.White
    val barBorder = if (isDark) BorderStrokeDark else Color(0xFFE2E8F0)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Transparent)
    ) {
        // Dock surface bar (leaves room at top for protruding center Voice/Create orb)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(top = 18.dp),
            color = barBg,
            shadowElevation = 0.dp,
            tonalElevation = 0.dp,
            border = androidx.compose.foundation.BorderStroke(1.dp, barBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .height(64.dp)
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                leftItems.forEach { (idx, label, icon) ->
                    val selected = currentTab == idx
                    DockNavItem(
                        label = label,
                        icon = icon,
                        selected = selected,
                        onClick = { onTabSelect(idx) },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Center spacer underneath the protruding circular orb
                Column(
                    modifier = Modifier
                        .width(74.dp)
                        .fillMaxHeight()
                        .bouncyClick { onCenterActionClick?.invoke() ?: onTabSelect(2) }
                        .padding(bottom = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Text(
                        text = "Voice",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandPrimaryBlue,
                        maxLines = 1
                    )
                }

                rightItems.forEach { (idx, label, icon) ->
                    val selected = currentTab == idx
                    DockNavItem(
                        label = label,
                        icon = icon,
                        selected = selected,
                        onClick = { onTabSelect(idx) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Protruding Elevated Center Royal Blue Voice / Quick-Create Orb
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .size(62.dp)
                .clip(CircleShape)
                .background(if (isDark) DeepObsidianCanvas else Color(0xFFF5F7FB))
                .padding(4.dp)
                .clip(CircleShape)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF2563EB), Color(0xFF1E40AF))
                    )
                )
                .bouncyClick { onCenterActionClick?.invoke() ?: onTabSelect(2) }
                .semantics { contentDescription = "Voice billing and quick create" },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Mic,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(27.dp)
            )
        }
    }
}

@Composable
private fun DockNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeTint = BrandPrimaryBlue
    val inactiveTint = TextMuted
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(14.dp))
            .bouncyClick(onClick = onClick)
            .padding(vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (selected) BentoBlueTint else Color.Transparent)
                    .padding(horizontal = 12.dp, vertical = 3.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (selected) activeTint else inactiveTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) activeTint else inactiveTint,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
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
