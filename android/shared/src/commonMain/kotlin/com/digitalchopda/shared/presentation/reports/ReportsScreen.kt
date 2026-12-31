package com.digitalchopda.shared.presentation.reports

import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import com.digitalchopda.shared.core.designsystem.BentoEmeraldCircle
import com.digitalchopda.shared.core.designsystem.BentoRoseCircle
import com.digitalchopda.shared.resources.Res
import com.digitalchopda.shared.resources.illus_kpi_sales
import org.jetbrains.compose.resources.painterResource

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.digitalchopda.shared.ChopdaAppContainer
import com.digitalchopda.shared.LocalChopdaContainer
import com.digitalchopda.shared.core.designsystem.BentoAmberInk
import com.digitalchopda.shared.core.designsystem.BentoAmberTint
import com.digitalchopda.shared.core.designsystem.BentoEmeraldInk
import com.digitalchopda.shared.core.designsystem.BentoEmeraldTint
import com.digitalchopda.shared.core.designsystem.BentoRoseInk
import com.digitalchopda.shared.core.designsystem.BentoRoseTint
import com.digitalchopda.shared.core.designsystem.BrandAccentSoft
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueBorder
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk
import com.digitalchopda.shared.core.designsystem.ChopdaBorder
import com.digitalchopda.shared.core.designsystem.ChopdaCanvas
import com.digitalchopda.shared.core.designsystem.ChopdaCircleBackButton
import com.digitalchopda.shared.core.designsystem.ChopdaLayoutTokens
import com.digitalchopda.shared.core.designsystem.ChopdaPillBadge
import com.digitalchopda.shared.core.designsystem.ChopdaSegmentedControl
import com.digitalchopda.shared.core.designsystem.ChopdaSurface
import com.digitalchopda.shared.core.designsystem.ChopdaSurfaceVariant
import com.digitalchopda.shared.core.designsystem.ChopdaTabOption
import com.digitalchopda.shared.core.designsystem.EmeraldJamaInk
import com.digitalchopda.shared.core.designsystem.FONT_FEATURE_TABULAR_NUMBERS
import com.digitalchopda.shared.core.designsystem.HeroRoyalBorder
import com.digitalchopda.shared.core.designsystem.HeroRoyalEnd
import com.digitalchopda.shared.core.designsystem.HeroRoyalMid
import com.digitalchopda.shared.core.designsystem.HeroRoyalStart
import com.digitalchopda.shared.core.designsystem.IconRoseBg
import com.digitalchopda.shared.core.designsystem.IconRoseInk
import com.digitalchopda.shared.core.designsystem.IconTealBg
import com.digitalchopda.shared.core.designsystem.IconTealInk
import com.digitalchopda.shared.core.designsystem.RubyUdharInk
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextPrimary
import com.digitalchopda.shared.core.designsystem.TextSubtle
import com.digitalchopda.shared.core.designsystem.ThemeManager
import com.digitalchopda.shared.core.designsystem.WarningAmberBg
import com.digitalchopda.shared.core.designsystem.WarningAmberInk
import com.digitalchopda.shared.network.ApiItemSalesRowDto
import com.digitalchopda.shared.network.ApiProfitLossExpenseRowDto
import com.digitalchopda.shared.network.ApiPurchaseRegisterRowDto
import com.digitalchopda.shared.platformFormatDate
import com.digitalchopda.shared.platformFormatDecimal
import com.digitalchopda.shared.util.CurrencyFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    container: ChopdaAppContainer = LocalChopdaContainer.current,
    onNavigateBack: () -> Unit = {},
    onOpenGstExports: () -> Unit = {},
    onViewInvoices: () -> Unit = {},
    onOpenPurchases: () -> Unit = {},
    onOpenExpenses: () -> Unit = {}
) {
    val vm: ReportsViewModel = viewModel { ReportsViewModel(container) }
    val state by vm.uiState.collectAsStateWithLifecycle()
    var showDateRangePicker by remember { mutableStateOf(false) }

    val filteredPurchases = remember(state.purchasesRows, state.searchQuery) {
        val q = state.searchQuery.trim().lowercase()
        if (q.isBlank()) state.purchasesRows
        else state.purchasesRows.filter {
            (it.supplierName?.lowercase()?.contains(q) == true) ||
                (it.purchaseNumber?.lowercase()?.contains(q) == true) ||
                (it.itemsSummary?.lowercase()?.contains(q) == true)
        }
    }
    val filteredExpenses = remember(state.expenseRows, state.searchQuery) {
        val q = state.searchQuery.trim().lowercase()
        if (q.isBlank()) state.expenseRows
        else state.expenseRows.filter {
            it.categoryName.lowercase().contains(q) || it.categoryType.lowercase().contains(q)
        }
    }
    val filteredItems = remember(state.itemRows, state.searchQuery) {
        val q = state.searchQuery.trim().lowercase()
        if (q.isBlank()) state.itemRows
        else state.itemRows.filter {
            it.productName.lowercase().contains(q) ||
                (it.sku?.lowercase()?.contains(q) == true) ||
                (it.hsnCode?.lowercase()?.contains(q) == true)
        }
    }

    val footerBg = if (ThemeManager.isDarkActive) Color(0xFF1E293B) else Color(0xFF0F172A)
    val footerBorder = if (ThemeManager.isDarkActive) ChopdaBorder else Color(0xFF1E293B)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ChopdaCanvas)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 1. Top Header Bar
            Surface(color = ChopdaSurface, shadowElevation = 0.dp) {
                Column(modifier = Modifier.fillMaxWidth().statusBarsPadding()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = ChopdaLayoutTokens.ScreenPadding, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ChopdaCircleBackButton(size = 38.dp, onClick = onNavigateBack)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Reports",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                maxLines = 1
                            )
                            if (state.startDate.isNotBlank()) {
                                Text(
                                    text = if (state.startDate == state.endDate) state.startDate
                                    else "${state.startDate} → ${state.endDate}",
                                    fontSize = 11.sp,
                                    color = TextSubtle,
                                    style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                                )
                            }
                        }
                        Surface(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .clickable { vm.loadReports() },
                            shape = RoundedCornerShape(11.dp),
                            color = ChopdaSurface,
                            border = BorderStroke(1.dp, ChopdaBorder)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (state.isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = BrandPrimaryBlue
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = "Refresh reports",
                                        tint = TextPrimary,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                        }
                        Surface(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .clickable { onOpenGstExports() },
                            shape = RoundedCornerShape(11.dp),
                            color = BrandAccentSoft,
                            border = BorderStroke(1.dp, BrandPrimaryBlueBorder)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Download,
                                    contentDescription = "GST & PDF Exports",
                                    tint = BrandPrimaryBlueInk,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }

                    // 2. Timeframe Segmented Control + Calendar Range Button
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = ChopdaLayoutTokens.ScreenPadding)
                            .padding(bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ChopdaSegmentedControl(
                            options = listOf(
                                ChopdaTabOption(ReportsPeriodPreset.TODAY.name, "Today"),
                                ChopdaTabOption(ReportsPeriodPreset.WEEK.name, "Week"),
                                ChopdaTabOption(ReportsPeriodPreset.MONTH.name, "Month"),
                                ChopdaTabOption(ReportsPeriodPreset.YEAR.name, "Year")
                            ),
                            selectedKey = if (state.selectedPreset == ReportsPeriodPreset.CUSTOM) "" else state.selectedPreset.name,
                            onSelect = { key ->
                                ReportsPeriodPreset.entries.firstOrNull { it.name == key }?.let { vm.selectPreset(it) }
                            },
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showDateRangePicker = true },
                            shape = RoundedCornerShape(12.dp),
                            color = if (state.selectedPreset == ReportsPeriodPreset.CUSTOM) BrandAccentSoft else ChopdaSurface,
                            border = BorderStroke(
                                1.dp,
                                if (state.selectedPreset == ReportsPeriodPreset.CUSTOM) BrandPrimaryBlue else ChopdaBorder
                            )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.CalendarToday,
                                    contentDescription = "Custom date range",
                                    tint = if (state.selectedPreset == ReportsPeriodPreset.CUSTOM) BrandPrimaryBlueInk else TextPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = ChopdaBorder, thickness = 0.8.dp)
                }
            }

            // 3. Scrollable Content Body
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(
                    start = ChopdaLayoutTokens.ScreenPadding,
                    end = ChopdaLayoutTokens.ScreenPadding,
                    top = 14.dp,
                    bottom = 104.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (!state.errorMessage.isNullOrBlank()) {
                    item(key = "error_banner") {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (state.isPlanLocked) WarningAmberBg else BentoRoseTint,
                            border = BorderStroke(1.dp, (if (state.isPlanLocked) WarningAmberInk else RubyUdharInk).copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WarningAmber,
                                    contentDescription = null,
                                    tint = if (state.isPlanLocked) WarningAmberInk else BentoRoseInk,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = state.errorMessage.orEmpty(),
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (state.isPlanLocked) WarningAmberInk else BentoRoseInk,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // Total Sales Royal Blue Hero Card + 3D-ish Stepped Bar Canvas
                item(key = "hero_sales") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(ChopdaLayoutTokens.HeroCardRadius),
                        color = HeroRoyalStart,
                        border = BorderStroke(1.dp, HeroRoyalBorder)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        listOf(HeroRoyalStart, HeroRoyalMid, HeroRoyalEnd)
                                    )
                                )
                                .padding(horizontal = 18.dp, vertical = 18.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier.weight(0.62f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Image(
                                            painter = painterResource(Res.drawable.illus_kpi_sales),
                                            contentDescription = null,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = "TOTAL SALES",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            letterSpacing = 0.8.sp,
                                            color = Color.White.copy(alpha = 0.80f)
                                        )
                                    }
                                    Text(
                                        text = CurrencyFormatter.formatCurrencyExact(state.totalSales),
                                        fontSize = 26.sp,
                                        lineHeight = 31.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.16f))
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "${CurrencyFormatter.formatCurrencyExact(state.totalCollected)} collected • ${state.invoiceCount} inv",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = Color.White.copy(alpha = 0.94f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                                        )
                                    }
                                }

                                RevenueBarsGraphic(
                                    animKey = "${state.startDate}_${state.endDate}_${state.totalSales}",
                                    modifier = Modifier
                                        .weight(0.38f)
                                        .height(78.dp)
                                )
                            }
                        }
                    }
                }

                // Stacked Purchases / Operating Expenses / Net Profit Summary Card
                item(key = "stacked_pnl") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(ChopdaLayoutTokens.CardRadius),
                        color = ChopdaSurface,
                        border = BorderStroke(1.dp, ChopdaBorder)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            SummaryMetricRow(
                                title = "Purchases",
                                subtitle = "${state.purchaseBillsCount} ${if (state.purchaseBillsCount == 1) "bill" else "bills"} • ${CurrencyFormatter.formatCurrencyExact(state.purchasePayable)} payable",
                                value = CurrencyFormatter.formatCurrencyExact(state.totalPurchases),
                                valueColor = TextPrimary,
                                dotColor = IconTealInk,
                                onClick = onOpenPurchases
                            )
                            HorizontalDivider(
                                color = ChopdaBorder.copy(alpha = 0.7f),
                                thickness = 0.8.dp,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                            SummaryMetricRow(
                                title = "Operating Expenses",
                                subtitle = "${state.expenseVoucherCount} ${if (state.expenseVoucherCount == 1) "record" else "records"}",
                                value = CurrencyFormatter.formatCurrencyExact(state.totalOperatingExpenses),
                                valueColor = TextPrimary,
                                dotColor = IconRoseInk,
                                onClick = onOpenExpenses
                            )
                            val isProfitPositive = state.netProfit >= 0.0
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(if (isProfitPositive) BentoEmeraldTint else BentoRoseTint)
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(
                                        text = "Net Profit",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    ChopdaPillBadge(
                                        text = "${platformFormatDecimal(state.netMarginPercentage, 1)}% margin",
                                        containerColor = if (isProfitPositive) BentoEmeraldCircle else BentoRoseCircle,
                                        contentColor = if (isProfitPositive) BentoEmeraldInk else BentoRoseInk
                                    )
                                }
                                Text(
                                    text = CurrencyFormatter.formatCurrencyExact(state.netProfit),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isProfitPositive) BentoEmeraldInk else BentoRoseInk,
                                    style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                                )
                            }
                        }
                    }
                }

                // Underline Tab Bar: Sales Staff | Purchases | Expenses | Items
                item(key = "tabs_bar") {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            ReportsBreakdownTab.entries.forEach { tab ->
                                val selected = state.selectedTab == tab
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { vm.selectTab(tab) }
                                        .padding(top = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = tab.label,
                                        fontSize = 12.5.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) BrandPrimaryBlueInk else TextMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(0.75f)
                                            .height(2.5.dp)
                                            .clip(CircleShape)
                                            .background(if (selected) BrandPrimaryBlue else Color.Transparent)
                                    )
                                }
                            }
                        }
                        HorizontalDivider(color = ChopdaBorder, thickness = 0.8.dp)
                    }
                }

                // Tab Header + Search
                item(key = "tab_header_search") {
                    val (heading, sub, placeholder) = when (state.selectedTab) {
                        ReportsBreakdownTab.SALES_STAFF -> Triple(
                            "Sales Staff Performance",
                            "Generated revenue, invoice count, and collected receipts.",
                            "Search staff by name..."
                        )
                        ReportsBreakdownTab.PURCHASES -> Triple(
                            "Purchase Register",
                            "Supplier bills and payable balance for this period.",
                            "Search supplier or bill #..."
                        )
                        ReportsBreakdownTab.EXPENSES -> Triple(
                            "Expense Breakdown",
                            "Direct & indirect expenses including payment discounts.",
                            "Search expense category..."
                        )
                        ReportsBreakdownTab.ITEMS -> Triple(
                            "Item-Wise Sales & Margin",
                            "Units sold, taxable revenue, and estimated gross profit.",
                            "Search item, SKU or HSN..."
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = heading,
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = sub,
                            fontSize = 12.sp,
                            color = TextSubtle
                        )
                        ReportsSearchField(
                            query = state.searchQuery,
                            onQueryChange = { vm.updateSearchQuery(it) },
                            placeholder = placeholder
                        )
                    }
                }

                // Tab Body Rows
                when (state.selectedTab) {
                    ReportsBreakdownTab.SALES_STAFF -> {
                        item(key = "direct_unassigned_card") {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(ChopdaLayoutTokens.CardRadius),
                                color = ChopdaSurface,
                                border = BorderStroke(1.dp, ChopdaBorder)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Direct / Unassigned",
                                                fontSize = 15.sp,
                                                fontStyle = FontStyle.Italic,
                                                fontWeight = FontWeight.SemiBold,
                                                color = TextPrimary
                                            )
                                            Text(
                                                text = "Sales made without a salesperson",
                                                fontSize = 12.sp,
                                                color = TextSubtle
                                            )
                                        }
                                        ChopdaPillBadge(
                                            text = "100.0% share",
                                            containerColor = BentoEmeraldTint,
                                            contentColor = BentoEmeraldInk
                                        )
                                    }

                                    // 4-column metric strip
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        color = ChopdaSurfaceVariant
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 10.dp, horizontal = 6.dp),
                                            horizontalArrangement = Arrangement.SpaceEvenly
                                        ) {
                                            StaffMetricCell("INVOICES", "${state.invoiceCount}", TextPrimary, Modifier.weight(0.75f))
                                            StaffMetricCell("TOTAL SALES", CurrencyFormatter.formatCompactINR(state.totalSales), TextPrimary, Modifier.weight(1.1f))
                                            StaffMetricCell("COLLECTED", CurrencyFormatter.formatCompactINR(state.totalCollected), EmeraldJamaInk, Modifier.weight(1.1f))
                                            StaffMetricCell("OUTSTANDING", CurrencyFormatter.formatCompactINR(state.totalOutstanding), RubyUdharInk, Modifier.weight(1.1f))
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Avg Ticket: ${CurrencyFormatter.formatCurrencyExact(state.avgTicket)}",
                                            fontSize = 12.5.sp,
                                            color = TextMuted,
                                            fontWeight = FontWeight.Medium,
                                            style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                                        )
                                        Row(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .clickable { onViewInvoices() }
                                                .padding(horizontal = 6.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "View Invoices",
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = BrandPrimaryBlueInk
                                            )
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                                contentDescription = null,
                                                tint = BrandPrimaryBlueInk,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    ReportsBreakdownTab.PURCHASES -> {
                        if (filteredPurchases.isEmpty()) {
                            item(key = "purchases_empty") {
                                ReportsEmptyCard(
                                    icon = Icons.Default.ShoppingBag,
                                    title = "No purchases in this period",
                                    subtitle = "Inward supplier bills recorded for these dates will appear here.",
                                    ctaLabel = "Open Purchases",
                                    onCta = onOpenPurchases
                                )
                            }
                        } else {
                            itemsIndexed(
                                items = filteredPurchases,
                                key = { _, p -> "pur_${p.id}_${p.purchaseNumber}" }
                            ) { _, pur ->
                                PurchaseReportRowCard(pur)
                            }
                        }
                    }

                    ReportsBreakdownTab.EXPENSES -> {
                        if (filteredExpenses.isEmpty()) {
                            item(key = "expenses_empty") {
                                ReportsEmptyCard(
                                    icon = Icons.Default.Download,
                                    title = "No expenses in this period",
                                    subtitle = "Direct expenses, indirect overheads & payment discounts appear here.",
                                    ctaLabel = "Open Expenses",
                                    onCta = onOpenExpenses
                                )
                            }
                        } else {
                            itemsIndexed(
                                items = filteredExpenses,
                                key = { idx, e -> "exp_${idx}_${e.categoryName}" }
                            ) { _, exp ->
                                ExpenseReportRowCard(exp)
                            }
                        }
                    }

                    ReportsBreakdownTab.ITEMS -> {
                        if (filteredItems.isEmpty()) {
                            item(key = "items_empty") {
                                ReportsEmptyCard(
                                    icon = Icons.Default.Inventory2,
                                    title = "No item sales in this period",
                                    subtitle = "Try switching to Month or Year to view product performance.",
                                    ctaLabel = null,
                                    onCta = {}
                                )
                            }
                        } else {
                            itemsIndexed(
                                items = filteredItems,
                                key = { idx, item -> "item_${item.productId}_$idx" }
                            ) { _, item ->
                                ItemSalesReportRowCard(item, totalTaxable = state.totalItemsTaxable)
                            }
                        }
                    }
                }
            }
        }

        // 4. High-Contrast Sticky Dark Slate #0F172A Grand Total Footer
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            color = footerBg,
            border = BorderStroke(1.dp, footerBorder),
            shadowElevation = 0.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "GRAND TOTAL",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        color = Color(0xFF94A3B8)
                    )
                    Text(
                        text = "${state.invoiceCount} Invoices",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF93C5FD),
                        style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                    )
                }
                Text(
                    text = CurrencyFormatter.formatCurrencyExact(state.totalSales),
                    fontSize = 21.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                )
            }
        }
    }

    if (showDateRangePicker) {
        val pickerState = rememberDateRangePickerState()
        DatePickerDialog(
            onDismissRequest = { showDateRangePicker = false },
            confirmButton = {
                Button(
                    onClick = {
                        val sMs = pickerState.selectedStartDateMillis
                        val eMs = pickerState.selectedEndDateMillis ?: sMs
                        if (sMs != null && eMs != null) {
                            vm.applyCustomRange(
                                platformFormatDate(sMs, "yyyy-MM-dd", utc = true),
                                platformFormatDate(eMs, "yyyy-MM-dd", utc = true)
                            )
                        }
                        showDateRangePicker = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue)
                ) {
                    Text("Apply", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDateRangePicker = false }) {
                    Text("Cancel", color = TextMuted)
                }
            }
        ) {
            DateRangePicker(
                state = pickerState,
                modifier = Modifier.fillMaxWidth().height(460.dp)
            )
        }
    }
}

@Composable
private fun RevenueBarsGraphic(
    animKey: String,
    modifier: Modifier = Modifier
) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(animKey) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(550, easing = FastOutSlowInEasing))
    }
    Canvas(modifier = modifier) {
        val p = progress.value
        val w = size.width
        val h = size.height
        val barHeights = floatArrayOf(0.36f, 0.56f, 0.78f, 0.96f)
        val count = barHeights.size
        val gap = w * 0.08f
        val barW = ((w - gap * (count + 1)) / count).coerceAtLeast(8f)

        barHeights.forEachIndexed { idx, frac ->
            val bh = (h * 0.85f * frac * p).coerceAtLeast(6f)
            val x = gap + idx * (barW + gap)
            val y = h - bh - 4f
            // Extruded side bevel (subtle 3D depth)
            drawRoundRect(
                color = Color.White.copy(alpha = 0.14f),
                topLeft = Offset(x + 3.5f, y + 3f),
                size = Size(barW, bh),
                cornerRadius = CornerRadius(6f, 6f)
            )
            // Front bar face
            val frontColor = if (idx == count - 1) Color(0xFF6EE7B7)
            else Color.White.copy(alpha = 0.24f + idx * 0.10f)
            drawRoundRect(
                color = frontColor,
                topLeft = Offset(x, y),
                size = Size(barW, bh),
                cornerRadius = CornerRadius(6f, 6f)
            )
        }

        // Subtle upward trend line
        if (p > 0.2f) {
            val path = Path().apply {
                moveTo(gap + barW * 0.5f, h - h * 0.85f * barHeights[0] * p - 12f)
                for (i in 1 until count) {
                    lineTo(gap + i * (barW + gap) + barW * 0.5f, h - h * 0.85f * barHeights[i] * p - 12f)
                }
            }
            drawPath(
                path = path,
                color = Color.White.copy(alpha = 0.92f),
                style = Stroke(width = 3f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}

@Composable
private fun SummaryMetricRow(
    title: String,
    subtitle: String,
    value: String,
    valueColor: Color,
    dotColor: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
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
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Column {
                Text(
                    text = title,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
                Text(
                    text = subtitle,
                    fontSize = 11.5.sp,
                    color = TextSubtle,
                    style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            fontSize = 15.5.sp,
            fontWeight = FontWeight.Bold,
            color = valueColor,
            style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
        )
    }
}

@Composable
private fun StaffMetricCell(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.4.sp,
            color = TextSubtle,
            maxLines = 1
        )
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
        )
    }
}

@Composable
private fun PurchaseReportRowCard(row: ApiPurchaseRegisterRowDto) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = ChopdaSurface,
        border = BorderStroke(1.dp, ChopdaBorder)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(IconTealBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.ShoppingBag, contentDescription = null, tint = IconTealInk, modifier = Modifier.size(18.dp))
                }
                Column {
                    Text(
                        text = row.supplierName?.ifBlank { "Supplier" } ?: "Supplier",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = listOfNotNull(row.purchaseNumber, row.purchaseDate?.take(10), "${row.itemCount} items").joinToString(" • "),
                        fontSize = 11.5.sp,
                        color = TextSubtle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = CurrencyFormatter.formatCurrencyExact(row.totalAmount),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                )
                if (row.balanceDue > 0.01) {
                    Text(
                        text = "Due ${CurrencyFormatter.formatCompactINR(row.balanceDue)}",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = RubyUdharInk,
                        style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                    )
                }
            }
        }
    }
}

@Composable
private fun ExpenseReportRowCard(row: ApiProfitLossExpenseRowDto) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = ChopdaSurface,
        border = BorderStroke(1.dp, ChopdaBorder)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(IconRoseBg),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = row.categoryName.take(2).uppercase().ifBlank { "EX" },
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = IconRoseInk
                    )
                }
                Column {
                    Text(
                        text = row.categoryName.ifBlank { "Expense" },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${row.categoryType.replaceFirstChar { it.uppercase() }} • ${row.voucherCount} voucher${if (row.voucherCount == 1) "" else "s"}",
                        fontSize = 11.5.sp,
                        color = TextSubtle,
                        style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = CurrencyFormatter.formatCurrencyExact(row.amount),
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold,
                color = RubyUdharInk,
                style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
            )
        }
    }
}

@Composable
private fun ItemSalesReportRowCard(row: ApiItemSalesRowDto, totalTaxable: Double) {
    val share = if (totalTaxable > 0.0) (row.taxableSales / totalTaxable).toFloat().coerceIn(0f, 1f) else 0f
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = ChopdaSurface,
        border = BorderStroke(1.dp, ChopdaBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = row.productName,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${platformFormatDecimal(row.qtySold, if (row.qtySold % 1.0 == 0.0) 0 else 2)} ${row.unit} • Avg ${CurrencyFormatter.formatCompactINR(row.avgSellingRate)} • ${row.invoiceCount} inv",
                        fontSize = 11.5.sp,
                        color = TextSubtle,
                        style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = CurrencyFormatter.formatCurrencyExact(row.taxableSales),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                    )
                    row.marginPercentage?.let { mPct ->
                        ChopdaPillBadge(
                            text = "${platformFormatDecimal(mPct, 1)}% margin",
                            containerColor = if (mPct >= 0.0) BentoEmeraldTint else BentoAmberTint,
                            contentColor = if (mPct >= 0.0) BentoEmeraldInk else BentoAmberInk
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(ChopdaSurfaceVariant)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(share.coerceAtLeast(0.03f))
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(BrandPrimaryBlue)
                )
            }
        }
    }
}

@Composable
private fun ReportsEmptyCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    ctaLabel: String?,
    onCta: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(ChopdaLayoutTokens.CardRadius),
        color = ChopdaSurface,
        border = BorderStroke(1.dp, ChopdaBorder)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = null, tint = TextSubtle, modifier = Modifier.size(28.dp))
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
            Text(subtitle, fontSize = 12.sp, color = TextSubtle)
            if (!ctaLabel.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(BrandAccentSoft)
                        .clickable { onCta() }
                        .padding(horizontal = 16.dp, vertical = 7.dp)
                ) {
                    Text(ctaLabel, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BrandPrimaryBlueInk)
                }
            }
        }
    }
}

@Composable
private fun ReportsSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth().height(44.dp),
        shape = RoundedCornerShape(14.dp),
        color = ChopdaSurface,
        border = BorderStroke(1.dp, ChopdaBorder)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Default.Search, contentDescription = null, tint = TextSubtle, modifier = Modifier.size(18.dp))
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (query.isEmpty()) {
                    Text(placeholder, fontSize = 13.sp, color = TextSubtle, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = TextStyle(fontSize = 13.5.sp, fontWeight = FontWeight.Medium, color = TextPrimary),
                    cursorBrush = SolidColor(BrandPrimaryBlue),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (query.isNotEmpty()) {
                Box(
                    modifier = Modifier.size(28.dp).clip(CircleShape).clickable { onQueryChange("") },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Clear", tint = TextSubtle, modifier = Modifier.size(15.dp))
                }
            }
        }
    }
}
