package com.digitalchopda.shared.presentation.expenses

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalchopda.shared.ChopdaAppContainer
import com.digitalchopda.shared.LocalChopdaContainer
import com.digitalchopda.shared.core.designsystem.BentoAmberCircle
import com.digitalchopda.shared.core.designsystem.BentoAmberInk
import com.digitalchopda.shared.core.designsystem.BentoAmberTint
import com.digitalchopda.shared.core.designsystem.BentoBlueTint
import com.digitalchopda.shared.core.designsystem.BentoEmeraldTint
import com.digitalchopda.shared.core.designsystem.BentoRoseTint
import com.digitalchopda.shared.core.designsystem.BrandAccentSoft
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueBorder
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk
import com.digitalchopda.shared.core.designsystem.ChopdaAmountPrivacyToggle
import com.digitalchopda.shared.core.designsystem.ChopdaBorder
import com.digitalchopda.shared.core.designsystem.ChopdaBorderSubtle
import com.digitalchopda.shared.core.designsystem.ChopdaCanvas
import com.digitalchopda.shared.core.designsystem.ChopdaCircleBackButton
import com.digitalchopda.shared.core.designsystem.ChopdaConfirmDialog
import com.digitalchopda.shared.core.designsystem.ChopdaShimmerSkeleton
import com.digitalchopda.shared.core.designsystem.ChopdaSurface
import com.digitalchopda.shared.core.designsystem.ChopdaSurfaceVariant
import com.digitalchopda.shared.core.designsystem.ChopdaUnifiedSearchFilterBar
import com.digitalchopda.shared.core.designsystem.EmeraldJama
import com.digitalchopda.shared.core.designsystem.EmeraldJamaBg
import com.digitalchopda.shared.core.designsystem.EmeraldJamaBorder
import com.digitalchopda.shared.core.designsystem.EmeraldJamaInk
import com.digitalchopda.shared.core.designsystem.HeroRoyalBorder
import com.digitalchopda.shared.core.designsystem.HeroRoyalEnd
import com.digitalchopda.shared.core.designsystem.HeroRoyalMid
import com.digitalchopda.shared.core.designsystem.HeroRoyalStart
import com.digitalchopda.shared.core.designsystem.RubyUdhar
import com.digitalchopda.shared.core.designsystem.RubyUdharBg
import com.digitalchopda.shared.core.designsystem.RubyUdharBorder
import com.digitalchopda.shared.core.designsystem.RubyUdharInk
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextPrimary
import com.digitalchopda.shared.core.designsystem.TextSubtle
import com.digitalchopda.shared.core.designsystem.WarningAmberBg
import com.digitalchopda.shared.core.designsystem.WarningAmberBorder
import com.digitalchopda.shared.core.designsystem.WarningAmberInk
import com.digitalchopda.shared.core.designsystem.bouncyClick
import com.digitalchopda.shared.network.ApiExpenseCategoryDto
import com.digitalchopda.shared.network.ApiExpenseCategoryRequest
import com.digitalchopda.shared.network.ApiExpenseDto
import com.digitalchopda.shared.network.ApiExpenseRequest
import com.digitalchopda.shared.network.ApiExpenseSummaryDto
import com.digitalchopda.shared.network.extractApiError
import com.digitalchopda.shared.util.CurrencyFormatter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val PAYMENT_MODES = listOf("cash", "upi", "bank", "card")
private val GST_SLABS = listOf(0.0, 5.0, 12.0, 18.0, 28.0)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpensesScreen(
    container: ChopdaAppContainer = LocalChopdaContainer.current,
    onNavigateBack: () -> Unit,
    onScanExpenseReceipt: () -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    val api = container.apiService

    var expenses by remember { mutableStateOf<List<ApiExpenseDto>>(emptyList()) }
    var categories by remember { mutableStateOf<List<ApiExpenseCategoryDto>>(emptyList()) }
    var summary by remember { mutableStateOf(ApiExpenseSummaryDto()) }
    var isLoading by remember { mutableStateOf(true) }
    var isRefreshing by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf<Long?>(null) }
    var selectedPaymentFilter by remember { mutableStateOf("ALL") }
    var selectedItcFilter by remember { mutableStateOf("ALL") }
    var hideAmounts by remember { mutableStateOf(false) }

    var showFilterSheet by remember { mutableStateOf(false) }
    var showEditorSheet by remember { mutableStateOf(false) }
    var editingExpense by remember { mutableStateOf<ApiExpenseDto?>(null) }
    var expenseToDelete by remember { mutableStateOf<ApiExpenseDto?>(null) }

    fun loadAll(pull: Boolean = false) {
        scope.launch {
            if (pull) isRefreshing = true else if (expenses.isEmpty()) isLoading = true
            errorMessage = null
            try {
                withContext(Dispatchers.Default) {
                    val expDef = async { api.getExpenses() }
                    val sumDef = async { api.getExpenseSummary() }
                    val catDef = async { api.getExpenseCategories() }

                    val expRes = expDef.await()
                    val sumRes = sumDef.await()
                    val catRes = catDef.await()

                    val expBody = expRes.body()
                    if (expRes.isSuccessful && expBody != null) {
                        expenses = expBody
                    } else if (!expRes.isSuccessful) {
                        errorMessage = extractApiError(expRes.errorText, "Unable to load expenses")
                    }
                    val sumBody = sumRes.body()
                    if (sumRes.isSuccessful && sumBody != null) {
                        summary = sumBody
                    }
                    val catBody = catRes.body()
                    if (catRes.isSuccessful && catBody != null) {
                        categories = catBody
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorMessage = e.message ?: "Network error while loading expenses"
            } finally {
                isLoading = false
                isRefreshing = false
            }
        }
    }

    LaunchedEffect(Unit) {
        loadAll()
        val voiceExp = com.digitalchopda.shared.presentation.voice.VoiceShortcutHandoff.consume("log_expense")
        if (voiceExp != null) {
            editingExpense = ApiExpenseDto(
                id = 0L,
                amount = voiceExp.amount ?: 0.0,
                paymentMode = voiceExp.paymentMethod ?: "cash",
                vendorName = voiceExp.categoryHint,
                notes = voiceExp.notes
            )
            showEditorSheet = true
        }
    }

    val activeFilterCount = remember(selectedPaymentFilter, selectedItcFilter) {
        var count = 0
        if (selectedPaymentFilter != "ALL") count++
        if (selectedItcFilter != "ALL") count++
        count
    }

    val filteredExpenses = remember(expenses, searchQuery, selectedCategoryId, selectedPaymentFilter, selectedItcFilter) {
        val q = searchQuery.trim().lowercase()
        expenses.filter { exp ->
            val matchCat = selectedCategoryId == null || exp.categoryId == selectedCategoryId
            val matchMode = selectedPaymentFilter == "ALL" || exp.paymentMode.equals(selectedPaymentFilter, ignoreCase = true)
            val isEligible = !exp.itcEligibility.equals("ineligible_17_5", ignoreCase = true) &&
                !exp.itcEligibility.equals("ineligible", ignoreCase = true)
            val matchItc = when (selectedItcFilter) {
                "ELIGIBLE" -> isEligible && exp.taxRate > 0.0
                "BLOCKED" -> !isEligible
                else -> true
            }
            val matchQ = q.isEmpty() ||
                exp.vendorName.orEmpty().lowercase().contains(q) ||
                exp.categoryName.orEmpty().lowercase().contains(q) ||
                exp.notes.orEmpty().lowercase().contains(q) ||
                exp.hsnCode.orEmpty().lowercase().contains(q)
            matchCat && matchMode && matchItc && matchQ
        }
    }

    val maskedOrAmount: (Double) -> String = { value ->
        if (hideAmounts) "₹ •••••" else CurrencyFormatter.formatINR(value)
    }

    Scaffold(
        containerColor = ChopdaCanvas,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ChopdaSurface)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ChopdaCircleBackButton(onClick = onNavigateBack)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Expenses",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1
                    )
                    Text(
                        text = "Track spend, GST & Sec 17(5) ITC",
                        fontSize = 12.sp,
                        color = TextSubtle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(BentoBlueTint)
                        .border(1.dp, BrandPrimaryBlueBorder, RoundedCornerShape(12.dp))
                        .bouncyClick(onClick = onScanExpenseReceipt)
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DocumentScanner,
                        contentDescription = "Scan receipt",
                        tint = BrandPrimaryBlue,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Scan",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandPrimaryBlueInk
                    )
                }
                IconButton(
                    onClick = { loadAll(pull = true) },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh",
                        tint = TextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    editingExpense = null
                    showEditorSheet = true
                },
                containerColor = BrandPrimaryBlue,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                icon = {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp)
                    )
                },
                text = {
                    Text(
                        text = "Add Expense",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp
                    )
                }
            )
        }
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = { loadAll(pull = true) },
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 12.dp,
                    bottom = 104.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // ── Royal Blue Bento Summary Hero ──
                item(key = "expense_hero") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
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
                                .padding(18.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = "TOTAL EXPENSES",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.8.sp,
                                            color = Color.White.copy(alpha = 0.78f)
                                        )
                                        Text(
                                            text = maskedOrAmount(
                                                if (summary.totalExpense > 0 || expenses.isEmpty()) summary.totalExpense
                                                else expenses.sumOf { it.amount }
                                            ),
                                            fontSize = 28.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White,
                                            letterSpacing = (-0.6).sp
                                        )
                                    }
                                    ChopdaAmountPrivacyToggle(
                                        hidden = hideAmounts,
                                        onToggle = { hideAmounts = !hideAmounts }
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    HeroMetricPill(
                                        modifier = Modifier.weight(1f),
                                        label = "Operating",
                                        value = maskedOrAmount(summary.operatingExpense)
                                    )
                                    HeroMetricPill(
                                        modifier = Modifier.weight(1f),
                                        label = "GST Paid",
                                        value = maskedOrAmount(summary.totalGstPaid)
                                    )
                                    HeroMetricPill(
                                        modifier = Modifier.weight(0.75f),
                                        label = "Vouchers",
                                        value = "${if (summary.voucherCount > 0) summary.voucherCount else expenses.size}"
                                    )
                                }
                            }
                        }
                    }
                }

                // ── AI Receipt Scan Shortcut Strip ──
                item(key = "scan_receipt_banner") {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .bouncyClick(onClick = onScanExpenseReceipt),
                        shape = RoundedCornerShape(16.dp),
                        color = BentoBlueTint,
                        border = BorderStroke(1.dp, BrandPrimaryBlueBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(BrandPrimaryBlue),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DocumentScanner,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Scan Receipt with AI",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(BrandPrimaryBlue)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "OCR",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White
                                        )
                                    }
                                }
                                Text(
                                    text = "Auto-reads vendor, GST, category & Sec 17(5) ITC",
                                    fontSize = 12.sp,
                                    color = TextSubtle,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // ── Unified Search & Filter Bar ──
                item(key = "expense_search") {
                    ChopdaUnifiedSearchFilterBar(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        placeholder = "Search vendor, category, HSN or note...",
                        onFilterClick = { showFilterSheet = true },
                        activeFilterCount = activeFilterCount
                    )
                }

                // ── Category Filter Chips ──
                item(key = "category_chips") {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        item(key = "cat_all") {
                            ExpenseFilterPill(
                                label = "All (${expenses.size})",
                                selected = selectedCategoryId == null,
                                onClick = { selectedCategoryId = null }
                            )
                        }
                        items(categories, key = { it.id }) { cat ->
                            ExpenseFilterPill(
                                label = cat.name,
                                selected = selectedCategoryId == cat.id,
                                onClick = {
                                    selectedCategoryId = if (selectedCategoryId == cat.id) null else cat.id
                                }
                            )
                        }
                    }
                }

                // ── Error Notice ──
                if (!errorMessage.isNullOrBlank()) {
                    item(key = "expense_error") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = RubyUdharBg,
                            border = BorderStroke(1.dp, RubyUdharBorder)
                        ) {
                            Text(
                                text = errorMessage.orEmpty(),
                                color = RubyUdharInk,
                                fontSize = 12.5.sp,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }

                // ── Shimmer Loading / Empty / List ──
                if (isLoading) {
                    items(4) {
                        ChopdaShimmerSkeleton(height = 84.dp, cornerRadius = 16.dp)
                    }
                } else if (filteredExpenses.isEmpty()) {
                    item(key = "expense_empty") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            color = ChopdaSurface,
                            border = BorderStroke(1.dp, ChopdaBorder)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 36.dp, horizontal = 24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .background(BrandAccentSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Receipt,
                                        contentDescription = null,
                                        tint = BrandPrimaryBlue,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                                Text(
                                    text = if (expenses.isEmpty()) "No expenses recorded yet" else "No matching expenses",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = if (expenses.isEmpty())
                                        "Add fuel, rent, electricity or tea bills manually or scan a paper receipt."
                                    else
                                        "Try clearing your search or payment filter.",
                                    fontSize = 13.sp,
                                    color = TextSubtle
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedButton(
                                        onClick = onScanExpenseReceipt,
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, BrandPrimaryBlueBorder)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DocumentScanner,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                            tint = BrandPrimaryBlue
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Scan Receipt", color = BrandPrimaryBlueInk, fontWeight = FontWeight.Bold)
                                    }
                                    Button(
                                        onClick = {
                                            editingExpense = null
                                            showEditorSheet = true
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue)
                                    ) {
                                        Text("Add Expense", color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    items(filteredExpenses, key = { it.id }, contentType = { "expense_row" }) { exp ->
                        ExpenseRowCard(
                            expense = exp,
                            amountText = maskedOrAmount(exp.amount),
                            gstText = if (exp.gstAmount > 0) maskedOrAmount(exp.gstAmount) else null,
                            onEdit = {
                                editingExpense = exp
                                showEditorSheet = true
                            },
                            onDelete = { expenseToDelete = exp }
                        )
                    }
                }
            }
        }
    }

    // ── Filter Bottom Sheet ──
    if (showFilterSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = ChopdaSurface,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Filter Expenses", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text(
                        text = "Reset",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BrandPrimaryBlue,
                        modifier = Modifier.clickable {
                            selectedPaymentFilter = "ALL"
                            selectedItcFilter = "ALL"
                            selectedCategoryId = null
                        }
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Payment Mode", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = TextMuted)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        (listOf("ALL") + PAYMENT_MODES).forEach { mode ->
                            ExpenseFilterPill(
                                label = mode.uppercase(),
                                selected = selectedPaymentFilter.equals(mode, ignoreCase = true),
                                onClick = { selectedPaymentFilter = mode }
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("GST ITC Eligibility", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = TextMuted)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            "ALL" to "All",
                            "ELIGIBLE" to "ITC Eligible",
                            "BLOCKED" to "Sec 17(5) Blocked"
                        ).forEach { (key, label) ->
                            ExpenseFilterPill(
                                label = label,
                                selected = selectedItcFilter == key,
                                onClick = { selectedItcFilter = key }
                            )
                        }
                    }
                }

                Button(
                    onClick = { showFilterSheet = false },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue)
                ) {
                    Text("Apply Filters", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }

    // ── Add / Edit Expense Sheet ──
    if (showEditorSheet) {
        ExpenseEditorSheet(
            initial = editingExpense,
            categories = categories,
            onDismiss = { showEditorSheet = false },
            onAddCategory = { name ->
                val res = withContext(Dispatchers.Default) {
                    api.createExpenseCategory(ApiExpenseCategoryRequest(name = name))
                }
                val created = res.body()
                if (res.isSuccessful && created != null) {
                    categories = (categories + created).distinctBy { it.id }.sortedBy { it.name.lowercase() }
                    created
                } else {
                    container.feedbackDriver.showToast(extractApiError(res.errorText, "Could not add category"), isError = true)
                    null
                }
            },
            onSave = { req ->
                val target = editingExpense?.takeIf { it.id > 0L }
                val res = withContext(Dispatchers.Default) {
                    if (target == null) api.createExpense(req) else api.updateExpense(target.id, req)
                }
                if (res.isSuccessful) {
                    container.feedbackDriver.showToast(if (target == null) "Expense added" else "Expense updated")
                    showEditorSheet = false
                    loadAll(pull = true)
                    true
                } else {
                    container.feedbackDriver.showToast(extractApiError(res.errorText, "Failed to save expense"), isError = true)
                    false
                }
            }
        )
    }

    // ── Delete Confirmation ──
    expenseToDelete?.let { exp ->
        ChopdaConfirmDialog(
            onDismissRequest = { expenseToDelete = null },
            title = "Delete Expense?",
            message = "Remove ${exp.vendorName?.ifBlank { null } ?: exp.categoryName ?: "this expense"} of ${CurrencyFormatter.formatINR(exp.amount)}? This updates your P&L and cash ledger.",
            confirmText = "Delete",
            isDanger = true,
            onConfirm = {
                val id = exp.id
                expenseToDelete = null
                scope.launch {
                    val res = withContext(Dispatchers.Default) { api.deleteExpense(id) }
                    if (res.isSuccessful) {
                        container.feedbackDriver.showToast("Expense deleted")
                        loadAll(pull = true)
                    } else {
                        container.feedbackDriver.showToast(extractApiError(res.errorText, "Could not delete expense"), isError = true)
                    }
                }
            }
        )
    }
}

@Composable
private fun HeroMetricPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.13f))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            fontSize = 10.5.sp,
            color = Color.White.copy(alpha = 0.78f),
            maxLines = 1
        )
        Text(
            text = value,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ExpenseFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) BrandPrimaryBlue else ChopdaSurface)
            .border(1.dp, if (selected) BrandPrimaryBlue else ChopdaBorder, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) Color.White else TextMuted,
            maxLines = 1
        )
    }
}

@Composable
private fun ExpenseRowCard(
    expense: ApiExpenseDto,
    amountText: String,
    gstText: String?,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val isBlocked = expense.itcEligibility.equals("ineligible_17_5", ignoreCase = true) ||
        expense.itcEligibility.equals("ineligible", ignoreCase = true)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = ChopdaSurface,
        border = BorderStroke(1.dp, ChopdaBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isBlocked) BentoAmberTint else BentoRoseTint),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Receipt,
                        contentDescription = null,
                        tint = if (isBlocked) BentoAmberInk else RubyUdharInk,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = expense.vendorName?.takeIf { it.isNotBlank() }
                            ?: expense.categoryName?.takeIf { it.isNotBlank() }
                            ?: "Business Expense",
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = listOfNotNull(
                            expense.categoryName?.takeIf { it.isNotBlank() },
                            expense.expenseDate?.take(10)?.takeIf { it.isNotBlank() }
                        ).joinToString(" • ").ifBlank { "General Expense" },
                        fontSize = 12.sp,
                        color = TextSubtle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = amountText,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = RubyUdharInk
                    )
                    if (gstText != null) {
                        Text(
                            text = "GST $gstText (${expense.taxRate.toInt()}%)",
                            fontSize = 10.5.sp,
                            color = TextSubtle
                        )
                    }
                }
            }

            if (!expense.notes.isNullOrBlank()) {
                Text(
                    text = expense.notes,
                    fontSize = 12.sp,
                    color = TextMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            HorizontalDivider(color = ChopdaBorderSubtle, thickness = 1.dp)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(ChopdaSurfaceVariant)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = expense.paymentMode.uppercase(),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMuted
                        )
                    }
                    if (isBlocked) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(WarningAmberBg)
                                .border(0.8.dp, WarningAmberBorder, RoundedCornerShape(6.dp))
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "Sec 17(5) Blocked",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = WarningAmberInk
                            )
                        }
                    } else if (expense.taxRate > 0.0) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(EmeraldJamaBg)
                                .border(0.8.dp, EmeraldJamaBorder, RoundedCornerShape(6.dp))
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "ITC Eligible",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldJamaInk
                            )
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(BrandAccentSoft)
                            .clickable(onClick = onEdit),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit expense",
                            tint = BrandPrimaryBlue,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(RubyUdharBg)
                            .clickable(onClick = onDelete),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete expense",
                            tint = RubyUdharInk,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExpenseEditorSheet(
    initial: ApiExpenseDto?,
    categories: List<ApiExpenseCategoryDto>,
    onDismiss: () -> Unit,
    onAddCategory: suspend (String) -> ApiExpenseCategoryDto?,
    onSave: suspend (ApiExpenseRequest) -> Boolean
) {
    val scope = rememberCoroutineScope()
    var amountText by remember { mutableStateOf(initial?.amount?.takeIf { it > 0 }?.let { CurrencyFormatter.formatEditableAmount(it) }.orEmpty()) }
    var vendorName by remember { mutableStateOf(initial?.vendorName.orEmpty()) }
    var selectedCatId by remember { mutableStateOf(initial?.categoryId ?: categories.firstOrNull()?.id) }
    var paymentMode by remember { mutableStateOf(initial?.paymentMode?.lowercase()?.ifBlank { "cash" } ?: "cash") }
    var taxRate by remember { mutableStateOf(initial?.taxRate ?: 0.0) }
    var hsnCode by remember { mutableStateOf(initial?.hsnCode.orEmpty()) }
    var notes by remember { mutableStateOf(initial?.notes.orEmpty()) }
    var isItcEligible by remember {
        val raw = initial?.itcEligibility.orEmpty()
        mutableStateOf(!raw.equals("ineligible_17_5", ignoreCase = true) && !raw.equals("ineligible", ignoreCase = true))
    }
    var showNewCatRow by remember { mutableStateOf(false) }
    var newCatName by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = { if (!isSaving) onDismiss() },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = ChopdaSurface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (initial == null || initial.id <= 0L) "Add Expense" else "Edit Expense",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                IconButton(onClick = { if (!isSaving) onDismiss() }, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = TextMuted)
                }
            }

            if (!validationError.isNullOrBlank()) {
                Text(validationError.orEmpty(), color = RubyUdharInk, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }

            val fieldColors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = BrandPrimaryBlue,
                unfocusedBorderColor = ChopdaBorder,
                focusedLabelColor = BrandPrimaryBlue,
                unfocusedLabelColor = TextSubtle,
                cursorColor = BrandPrimaryBlue,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                focusedContainerColor = ChopdaCanvas,
                unfocusedContainerColor = ChopdaCanvas
            )

            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                label = { Text("Amount (₹) *") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = vendorName,
                onValueChange = { vendorName = it },
                label = { Text("Vendor / Payee Name") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            // Category picker
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Category", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = TextMuted)
                    Text(
                        text = if (showNewCatRow) "Cancel" else "+ New Category",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandPrimaryBlue,
                        modifier = Modifier.clickable { showNewCatRow = !showNewCatRow }
                    )
                }
                AnimatedVisibility(visible = showNewCatRow) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = newCatName,
                            onValueChange = { newCatName = it },
                            placeholder = { Text("e.g. Fuel, Rent") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = fieldColors,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                val trimmed = newCatName.trim()
                                if (trimmed.isNotEmpty()) {
                                    scope.launch {
                                        val created = onAddCategory(trimmed)
                                        if (created != null) {
                                            selectedCatId = created.id
                                            newCatName = ""
                                            showNewCatRow = false
                                        }
                                    }
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue)
                        ) {
                            Text("Add", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                if (categories.isNotEmpty()) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        categories.forEach { cat ->
                            ExpenseFilterPill(
                                label = cat.name,
                                selected = selectedCatId == cat.id,
                                onClick = { selectedCatId = cat.id }
                            )
                        }
                    }
                }
            }

            // Payment mode
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Payment Mode", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = TextMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PAYMENT_MODES.forEach { mode ->
                        ExpenseFilterPill(
                            label = mode.uppercase(),
                            selected = paymentMode == mode,
                            onClick = { paymentMode = mode }
                        )
                    }
                }
            }

            // GST slab
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("GST Rate", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = TextMuted)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GST_SLABS.forEach { slab ->
                        ExpenseFilterPill(
                            label = "${slab.toInt()}%",
                            selected = kotlin.math.abs(taxRate - slab) < 0.01,
                            onClick = { taxRate = slab }
                        )
                    }
                }
            }

            // Sec 17(5) ITC Eligibility Toggle
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = if (isItcEligible) BentoEmeraldTint else BentoAmberTint,
                border = BorderStroke(1.dp, if (isItcEligible) EmeraldJamaBorder else WarningAmberBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = if (isItcEligible) EmeraldJamaInk else BentoAmberInk,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isItcEligible) "ITC Eligible (GSTR-3B)" else "Blocked under Sec 17(5)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = if (isItcEligible) "Claim GST input credit on this expense" else "Personal, food, vehicle or blocked credit",
                            fontSize = 11.sp,
                            color = TextMuted
                        )
                    }
                    Switch(
                        checked = isItcEligible,
                        onCheckedChange = { isItcEligible = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = EmeraldJama,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = BentoAmberCircle
                        )
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = hsnCode,
                    onValueChange = { hsnCode = it },
                    label = { Text("HSN / SAC") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.weight(0.45f)
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes / Bill #") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.weight(0.55f)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    val amount = amountText.toDoubleOrNull() ?: 0.0
                    if (amount <= 0.0) {
                        validationError = "Please enter an amount greater than 0."
                        return@Button
                    }
                    validationError = null
                    isSaving = true
                    scope.launch {
                        val req = ApiExpenseRequest(
                            categoryId = selectedCatId,
                            amount = amount,
                            paymentMode = paymentMode,
                            vendorName = vendorName.trim(),
                            taxRate = taxRate,
                            hsnCode = hsnCode.trim(),
                            itcEligibility = if (isItcEligible) "eligible" else "ineligible_17_5",
                            notes = notes.trim()
                        )
                        val ok = onSave(req)
                        if (!ok) isSaving = false
                    }
                },
                enabled = !isSaving,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue)
            ) {
                if (isSaving) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                } else {
                    Text(
                        text = if (initial == null || initial.id <= 0L) "Save Expense" else "Update Expense",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color.White
                    )
                }
            }
        }
    }
}
