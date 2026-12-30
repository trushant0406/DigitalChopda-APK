package com.digitalchopda.shared.presentation.treasury

import com.digitalchopda.shared.LocalChopdaContainer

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.Image
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.ui.graphics.Brush
import com.digitalchopda.shared.core.designsystem.BentoBlueTint
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueBorder
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk
import com.digitalchopda.shared.core.designsystem.ChopdaAmountPrivacyToggle
import com.digitalchopda.shared.core.designsystem.ChopdaBorder
import com.digitalchopda.shared.core.designsystem.ChopdaBorderSubtle
import com.digitalchopda.shared.core.designsystem.ChopdaCanvas
import com.digitalchopda.shared.core.designsystem.ChopdaCircleBackButton
import com.digitalchopda.shared.core.designsystem.ChopdaSurface
import com.digitalchopda.shared.core.designsystem.ChopdaSurfaceVariant
import com.digitalchopda.shared.core.designsystem.EmeraldJamaInk
import com.digitalchopda.shared.core.designsystem.FONT_FEATURE_TABULAR_NUMBERS
import com.digitalchopda.shared.core.designsystem.HeroRoyalBorder
import com.digitalchopda.shared.core.designsystem.HeroRoyalEnd
import com.digitalchopda.shared.core.designsystem.HeroRoyalMid
import com.digitalchopda.shared.core.designsystem.HeroRoyalStart
import com.digitalchopda.shared.core.designsystem.IconBlueBg
import com.digitalchopda.shared.core.designsystem.IconBlueInk
import com.digitalchopda.shared.core.designsystem.IconEmeraldBg
import com.digitalchopda.shared.core.designsystem.IconEmeraldInk
import com.digitalchopda.shared.core.designsystem.IconRoseBg
import com.digitalchopda.shared.core.designsystem.IconRoseInk
import com.digitalchopda.shared.core.designsystem.IconTealBg
import com.digitalchopda.shared.core.designsystem.IconTealInk
import com.digitalchopda.shared.core.designsystem.RubyUdharInk
import com.digitalchopda.shared.resources.Res
import com.digitalchopda.shared.resources.illus_kpi_collected
import com.digitalchopda.shared.resources.illus_kpi_payables
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.digitalchopda.shared.core.designsystem.BrandAccentSoft
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.ChopdaConfirmDialog
import com.digitalchopda.shared.core.designsystem.ChopdaModalDialog
import com.digitalchopda.shared.core.designsystem.DangerRed
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextPrimary
import com.digitalchopda.shared.core.designsystem.TextSubtle
import com.digitalchopda.shared.network.ApiExpenseCategoryDto
import com.digitalchopda.shared.network.ApiExpenseCategoryRequest
import com.digitalchopda.shared.network.ApiExpenseDto
import com.digitalchopda.shared.network.ApiExpenseRequest
import com.digitalchopda.shared.network.ApiExpenseSummaryDto
import com.digitalchopda.shared.network.ApiTreasuryAccountDto
import com.digitalchopda.shared.network.ApiTreasuryAccountRequest
import com.digitalchopda.shared.network.ApiTreasuryAdjustRequest
import com.digitalchopda.shared.network.ApiTreasuryLiquidityDto
import com.digitalchopda.shared.network.ApiTreasuryTransactionsResponse
import com.digitalchopda.shared.network.ApiTreasuryTransferDto
import com.digitalchopda.shared.network.ApiTreasuryTransferRequest
import com.digitalchopda.shared.data.repository.CompanyRepository
import com.digitalchopda.shared.data.repository.TreasuryRepository
import com.digitalchopda.shared.core.localization.LocalAppStrings
import com.digitalchopda.shared.domain.model.Company
import com.digitalchopda.shared.util.CurrencyFormatter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CashAndBankScreen(
    companyRepository: CompanyRepository,
    treasuryRepository: TreasuryRepository,
    onOpenSubscriptionModal: () -> Unit = {},
    onNavigateBack: () -> Unit,
    onOpenExpenses: () -> Unit = {}
) {
    val container = LocalChopdaContainer.current
    val strings = LocalAppStrings.current
    val scope = rememberCoroutineScope()
    val activeCompanyVal by remember { companyRepository.getActiveCompanyFlow() }
        .collectAsStateWithLifecycle(initialValue = companyRepository.cachedActiveCompany)
    val activeCompany = activeCompanyVal ?: remember { Company(id = 0L, firmName = "DigitalChopda", ownerName = "Owner") }

    var selectedTab by rememberSaveable { mutableIntStateOf(0) } // 0: Accounts, 1: Expenses, 2: Transfers
    var isLoading by remember { mutableStateOf(false) }
    var liquidity by remember { mutableStateOf(ApiTreasuryLiquidityDto()) }
    val cachedAccounts by remember(activeCompany.id) {
        treasuryRepository.observeCachedAccounts(activeCompany.id)
    }.collectAsStateWithLifecycle(initialValue = emptyList())
    val cachedExpenses by remember(activeCompany.id) {
        treasuryRepository.observeCachedExpenses(activeCompany.id)
    }.collectAsStateWithLifecycle(initialValue = emptyList())
    var accounts by remember { mutableStateOf<List<ApiTreasuryAccountDto>>(emptyList()) }
    var expenses by remember { mutableStateOf<List<ApiExpenseDto>>(emptyList()) }
    LaunchedEffect(cachedAccounts) { accounts = cachedAccounts }
    LaunchedEffect(cachedExpenses) { expenses = cachedExpenses }
    var expenseSummary by remember { mutableStateOf(ApiExpenseSummaryDto()) }
    var categories by remember { mutableStateOf<List<ApiExpenseCategoryDto>>(emptyList()) }
    var transfers by remember { mutableStateOf<List<ApiTreasuryTransferDto>>(emptyList()) }

    // Modals
    var showAccountModal by remember { mutableStateOf(false) }
    var accountToEdit by remember { mutableStateOf<ApiTreasuryAccountDto?>(null) }
    var accountForPassbook by remember { mutableStateOf<ApiTreasuryAccountDto?>(null) }
    var passbookData by remember { mutableStateOf<ApiTreasuryTransactionsResponse?>(null) }
    var accountToAdjust by remember { mutableStateOf<ApiTreasuryAccountDto?>(null) }
    var accountToDelete by remember { mutableStateOf<ApiTreasuryAccountDto?>(null) }

    var showExpenseModal by remember { mutableStateOf(false) }
    var expenseToEdit by remember { mutableStateOf<ApiExpenseDto?>(null) }
    var expenseToDelete by remember { mutableStateOf<ApiExpenseDto?>(null) }

    var showTransferModal by remember { mutableStateOf(false) }
    var transferToDelete by remember { mutableStateOf<ApiTreasuryTransferDto?>(null) }
    var showCashierShiftSheet by remember { mutableStateOf(false) }
    var hideLiquidityAmounts by remember { mutableStateOf(false) }
    var isRefreshing by remember { mutableStateOf(false) }

    fun reloadAll(isPullRefresh: Boolean = false) {
        if (activeCompany.id <= 0L) return
        scope.launch {
            if (isPullRefresh) {
                isRefreshing = true
            } else if (accounts.isEmpty() && expenses.isEmpty()) {
                isLoading = true
            }
            try {
                withContext(Dispatchers.Default) {
                    val liqDef = async { treasuryRepository.getLiquidity() }
                    val accDef = async { treasuryRepository.getAccounts(activeCompany.id) }
                    val expDef = async { treasuryRepository.getExpenses(activeCompany.id) }
                    val sumDef = async { treasuryRepository.getExpenseSummary() }
                    val catDef = async { treasuryRepository.getExpenseCategories() }
                    val trfDef = async { treasuryRepository.getTransfers() }

                    val liqRes = liqDef.await()
                    val accRes = accDef.await()
                    val expRes = expDef.await()
                    val sumRes = sumDef.await()
                    val catRes = catDef.await()
                    val trfRes = trfDef.await()

                    liqRes.getOrNull()?.let { liquidity = it }
                    accRes.getOrNull()?.let { accounts = it }
                    expRes.getOrNull()?.let { expenses = it }
                    sumRes.getOrNull()?.let { expenseSummary = it }
                    catRes.getOrNull()?.let { categories = it }
                    trfRes.getOrNull()?.let { transfers = it }

                    val firstErr = listOf(liqRes, accRes, expRes, sumRes, catRes, trfRes)
                        .firstOrNull { it.isFailure }?.exceptionOrNull()?.message
                    if (firstErr != null && accounts.isEmpty() && expenses.isEmpty()) {
                        container.feedbackDriver.showToast(firstErr, isError = true)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } finally {
                isLoading = false
                isRefreshing = false
            }
        }
    }

    LaunchedEffect(activeCompany.id) {
        liquidity = ApiTreasuryLiquidityDto()
        expenseSummary = ApiExpenseSummaryDto()
        categories = emptyList()
        transfers = emptyList()
        accounts = emptyList()
        expenses = emptyList()
        reloadAll()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = strings.cashAndBankTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextPrimary)
                        )
                        Text(
                            text = strings.cashAndBankSubtitle,
                            style = MaterialTheme.typography.labelSmall.copy(color = TextSubtle)
                        )
                    }
                },
                navigationIcon = {
                    Box(modifier = Modifier.padding(start = 12.dp, end = 6.dp)) {
                        ChopdaCircleBackButton(
                            size = 36.dp,
                            contentDescription = strings.backLabel,
                            onClick = onNavigateBack
                        )
                    }
                },
                actions = {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(BentoBlueTint)
                            .border(1.dp, BrandPrimaryBlueBorder, RoundedCornerShape(10.dp))
                            .clickable {
                                if (activeCompany.isExpired) onOpenSubscriptionModal()
                                else showCashierShiftSheet = true
                            }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PointOfSale,
                            contentDescription = "Cashier Shift",
                            tint = BrandPrimaryBlue,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Shift",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandPrimaryBlueInk
                        )
                    }
                    IconButton(onClick = { reloadAll() }) {
                        Icon(Icons.Default.Refresh, contentDescription = strings.refreshLabel, tint = BrandPrimaryBlue)
                    }
                    IconButton(
                        onClick = {
                            if (activeCompany.isExpired) {
                                onOpenSubscriptionModal()
                            } else {
                                when (selectedTab) {
                                    0 -> { accountToEdit = null; showAccountModal = true }
                                    1 -> { expenseToEdit = null; showExpenseModal = true }
                                    else -> {
                                        if (accounts.size < 2) {
                                            container.feedbackDriver.showToast("Add at least 2 accounts to record a transfer.", isError = true)
                                        } else {
                                            showTransferModal = true
                                        }
                                    }
                                }
                            }
                        }
                    ) {
                        Icon(Icons.Default.Add, contentDescription = strings.addLabel, tint = BrandPrimaryBlue)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ChopdaCanvas)
            )
        },
        containerColor = ChopdaCanvas
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Royal Blue Liquidity Bento Header
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                shape = RoundedCornerShape(20.dp),
                color = Color.Transparent,
                border = BorderStroke(1.dp, HeroRoyalBorder)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(listOf(HeroRoyalStart, HeroRoyalMid, HeroRoyalEnd))
                        )
                        .padding(16.dp)
                ) {
                    val fmtAmt: (Double) -> String = { v ->
                        if (hideLiquidityAmounts) "₹ •••••" else CurrencyFormatter.formatINR(v)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column {
                                Text(
                                    text = strings.totalLiquidityLabel.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.78f),
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.7.sp
                                )
                                Text(
                                    text = fmtAmt(liquidity.totalLiquidity),
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color.White.copy(alpha = 0.16f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "${accounts.size} ${strings.accountsCountBadge}",
                                        color = Color.White,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                ChopdaAmountPrivacyToggle(
                                    hidden = hideLiquidityAmounts,
                                    onToggle = { hideLiquidityAmounts = !hideLiquidityAmounts }
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White.copy(alpha = 0.13f))
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Text(strings.cashInHandLabel, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.76f))
                                Text(fmtAmt(liquidity.cashInHand + liquidity.pettyCash), fontWeight = FontWeight.Bold, color = Color.White, fontSize = 12.5.sp)
                            }
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White.copy(alpha = 0.13f))
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Text(strings.bankAndUpiLabel, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.76f))
                                Text(fmtAmt(liquidity.bankBalances + liquidity.walletBalances), fontWeight = FontWeight.Bold, color = Color.White, fontSize = 12.5.sp)
                            }
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White.copy(alpha = 0.13f))
                                    .clickable { onOpenExpenses() }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(strings.totalExpensesLabel, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.82f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    text = fmtAmt(expenseSummary.totalExpense),
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 12.5.sp,
                                    maxLines = 1,
                                    style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                                )
                            }
                        }
                    }
                }
            }

            // Tab Strip (999dp pill chips)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    0 to "${strings.tabAccounts} (${accounts.size})",
                    1 to "${strings.tabExpenses} (${expenses.size})",
                    2 to "${strings.tabTransfers} (${transfers.size})"
                ).forEach { (idx, label) ->
                    val sel = selectedTab == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .background(if (sel) BrandPrimaryBlue else ChopdaSurface)
                            .border(1.dp, if (sel) BrandPrimaryBlue else ChopdaBorder, CircleShape)
                            .clickable { selectedTab = idx }
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = if (sel) Color.White else TextMuted,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.5.sp,
                            maxLines = 1,
                            style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                        )
                    }
                }
            }

            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = { reloadAll(isPullRefresh = true) },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = BrandPrimaryBlue)
                }
            } else {
                when (selectedTab) {
                    0 -> {
                        if (accounts.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), contentAlignment = Alignment.Center) {
                                TreasuryIllustratedEmptyCard(
                                    illustration = Res.drawable.illus_kpi_collected,
                                    title = strings.noAccountsTitle,
                                    subtitle = strings.noAccountsSubtitle,
                                    actionText = strings.addAccountBtn,
                                    onActionClick = {
                                        if (activeCompany.isExpired) onOpenSubscriptionModal()
                                        else { accountToEdit = null; showAccountModal = true }
                                    }
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(accounts, key = { it.id }, contentType = { "treasury_account" }) { acc ->
                                    val isCash = acc.accountType.lowercase().contains("cash")
                                    val accIconBg = if (isCash) IconEmeraldBg else IconBlueBg
                                    val accIconTint = if (isCash) IconEmeraldInk else IconBlueInk
                                    val accIcon = if (isCash) Icons.Default.AccountBalanceWallet else Icons.Default.AccountBalance
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                accountForPassbook = acc
                                                passbookData = null
                                                scope.launch {
                                                    passbookData = withContext(Dispatchers.Default) {
                                                        treasuryRepository.getAccountTransactions(acc.id).getOrNull()
                                                    }
                                                }
                                            },
                                        shape = RoundedCornerShape(16.dp),
                                        color = ChopdaSurface,
                                        border = BorderStroke(1.dp, ChopdaBorder)
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(40.dp)
                                                        .clip(RoundedCornerShape(11.dp))
                                                        .background(accIconBg),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = accIcon,
                                                        contentDescription = null,
                                                        tint = accIconTint,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = acc.accountName,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = TextPrimary,
                                                        fontSize = 14.5.sp,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = listOfNotNull(
                                                            acc.accountType.uppercase(),
                                                            acc.bankName?.takeIf { it.isNotBlank() && !it.equals(acc.accountName, ignoreCase = true) },
                                                            acc.upiId?.takeIf { it.isNotBlank() }
                                                        ).joinToString(" • "),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = TextSubtle,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                Text(
                                                    text = CurrencyFormatter.formatINR(acc.currentBalance),
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (acc.currentBalance >= 0) EmeraldJamaInk else RubyUdharInk,
                                                    fontSize = 15.sp,
                                                    maxLines = 1,
                                                    style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(10.dp))
                                            HorizontalDivider(color = ChopdaBorder.copy(alpha = 0.6f), thickness = 0.7.dp)
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .clip(CircleShape)
                                                        .background(BrandAccentSoft)
                                                        .border(1.dp, BrandPrimaryBlueBorder, CircleShape)
                                                        .clickable {
                                                            if (activeCompany.isExpired) onOpenSubscriptionModal()
                                                            else accountToAdjust = acc
                                                        }
                                                        .padding(horizontal = 14.dp, vertical = 6.dp)
                                                ) {
                                                    Text(
                                                        text = strings.adjustBalanceBtn,
                                                        fontSize = 11.5.sp,
                                                        color = BrandPrimaryBlueInk,
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                }
                                                Row(
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(34.dp)
                                                            .clip(CircleShape)
                                                            .background(ChopdaSurfaceVariant)
                                                            .clickable {
                                                                if (activeCompany.isExpired) onOpenSubscriptionModal()
                                                                else { accountToEdit = acc; showAccountModal = true }
                                                            },
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.Edit,
                                                            contentDescription = strings.editLabel,
                                                            tint = TextMuted,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                    Box(
                                                        modifier = Modifier
                                                            .size(34.dp)
                                                            .clip(CircleShape)
                                                            .background(IconRoseBg)
                                                            .clickable {
                                                                if (activeCompany.isExpired) onOpenSubscriptionModal()
                                                                else accountToDelete = acc
                                                            },
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.DeleteOutline,
                                                            contentDescription = strings.deleteLabel,
                                                            tint = IconRoseInk,
                                                            modifier = Modifier.size(17.dp)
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
                    1 -> {
                        if (expenses.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                                TreasuryIllustratedEmptyCard(
                                    illustration = Res.drawable.illus_kpi_payables,
                                    title = strings.noExpensesTitle,
                                    subtitle = strings.noExpensesSubtitle,
                                    actionText = strings.recordExpenseBtn,
                                    onActionClick = {
                                        if (activeCompany.isExpired) onOpenSubscriptionModal()
                                        else { expenseToEdit = null; showExpenseModal = true }
                                    }
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(expenses, key = { it.id }, contentType = { "expense" }) { exp ->
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(16.dp),
                                        color = ChopdaSurface,
                                        border = BorderStroke(1.dp, ChopdaBorder)
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(40.dp)
                                                        .clip(RoundedCornerShape(11.dp))
                                                        .background(IconRoseBg),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(Icons.Default.Receipt, contentDescription = null, tint = IconRoseInk, modifier = Modifier.size(19.dp))
                                                }
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(exp.categoryName ?: "Business Expense", fontWeight = FontWeight.SemiBold, color = TextPrimary, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                    Text(
                                                        text = listOfNotNull(exp.expenseDate?.take(10), exp.paymentMode.uppercase(), exp.vendorName?.takeIf { it.isNotBlank() }).joinToString(" • "),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = TextSubtle,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                Text(
                                                    text = "-${CurrencyFormatter.formatINR(exp.amount)}",
                                                    fontWeight = FontWeight.Bold,
                                                    color = RubyUdharInk,
                                                    fontSize = 15.sp,
                                                    style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(32.dp)
                                                        .clip(CircleShape)
                                                        .background(ChopdaSurfaceVariant)
                                                        .clickable {
                                                            if (activeCompany.isExpired) onOpenSubscriptionModal()
                                                            else { expenseToEdit = exp; showExpenseModal = true }
                                                        },
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(Icons.Default.Edit, contentDescription = strings.editLabel, modifier = Modifier.size(15.dp), tint = BrandPrimaryBlue)
                                                }
                                                Spacer(Modifier.width(6.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .size(32.dp)
                                                        .clip(CircleShape)
                                                        .background(IconRoseBg)
                                                        .clickable {
                                                            if (activeCompany.isExpired) onOpenSubscriptionModal()
                                                            else expenseToDelete = exp
                                                        },
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(Icons.Default.DeleteOutline, contentDescription = strings.deleteLabel, modifier = Modifier.size(16.dp), tint = IconRoseInk)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    else -> {
                        if (transfers.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                                TreasuryIllustratedEmptyCard(
                                    illustration = Res.drawable.illus_kpi_collected,
                                    title = strings.noTransfersTitle,
                                    subtitle = strings.noTransfersSubtitle,
                                    actionText = strings.newTransferBtn,
                                    onActionClick = {
                                        if (activeCompany.isExpired) onOpenSubscriptionModal()
                                        else if (accounts.size < 2) {
                                            container.feedbackDriver.showToast("Add at least 2 accounts to record a transfer.", isError = true)
                                        } else showTransferModal = true
                                    }
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(transfers, key = { it.id }, contentType = { "transfer" }) { tr ->
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(16.dp),
                                        color = ChopdaSurface,
                                        border = BorderStroke(1.dp, ChopdaBorder)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .clip(RoundedCornerShape(11.dp))
                                                    .background(IconTealBg),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(Icons.Default.Refresh, contentDescription = null, tint = IconTealInk, modifier = Modifier.size(19.dp))
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "${tr.fromAccountName ?: "Acc #${tr.fromAccountId}"} → ${tr.toAccountName ?: "Acc #${tr.toAccountId}"}",
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = TextPrimary,
                                                    fontSize = 13.5.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "${tr.transferDate?.take(10) ?: ""} • ${tr.transferType.replace('_', ' ').uppercase()}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TextSubtle
                                                )
                                            }
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text(
                                                    text = CurrencyFormatter.formatINR(tr.amount),
                                                    fontWeight = FontWeight.Bold,
                                                    color = BrandPrimaryBlueInk,
                                                    fontSize = 14.sp,
                                                    style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                                                )
                                                TextButton(
                                                    onClick = {
                                                        if (activeCompany.isExpired) onOpenSubscriptionModal()
                                                        else transferToDelete = tr
                                                    },
                                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                                                ) {
                                                    Text(strings.reverseTransferBtn, color = DangerRed, fontSize = 11.sp)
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
    }

    // Account Create/Edit Modal
    if (showAccountModal) {
        val editing = accountToEdit
        var name by remember { mutableStateOf(editing?.accountName ?: "") }
        var type by remember { mutableStateOf(editing?.accountType ?: "bank") }
        var accNo by remember { mutableStateOf(editing?.accountNumber ?: "") }
        var ifsc by remember { mutableStateOf(editing?.bankIfsc ?: "") }
        var bankName by remember { mutableStateOf(editing?.bankName ?: "") }
        var upiId by remember { mutableStateOf(editing?.upiId ?: "") }
        var openBal by remember { mutableStateOf(editing?.openingBalance?.toString() ?: "0") }
        var isSaving by remember { mutableStateOf(false) }

        ChopdaModalDialog(
            onDismissRequest = { if (!isSaving) showAccountModal = false },
            title = if (editing != null) "Edit ${editing.accountName}" else "Add Cash / Bank Account"
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf("cash" to "Cash", "bank" to "Bank", "wallet" to "UPI", "petty_cash" to "Petty").forEach { (k, lbl) ->
                        val sel = type == k
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(if (sel) BrandAccentSoft else ChopdaSurfaceVariant)
                                .border(1.dp, if (sel) BrandPrimaryBlue else ChopdaBorder, CircleShape)
                                .clickable { type = k }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(lbl, color = if (sel) BrandPrimaryBlueInk else TextMuted, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Account Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                if (type == "bank") {
                    OutlinedTextField(value = bankName, onValueChange = { bankName = it }, label = { Text("Bank Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = accNo, onValueChange = { accNo = it }, label = { Text("Account No.") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = ifsc, onValueChange = { ifsc = it }, label = { Text("IFSC") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                }
                OutlinedTextField(value = upiId, onValueChange = { upiId = it }, label = { Text("UPI ID (Optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(
                    value = openBal,
                    onValueChange = { openBal = it },
                    label = { Text("Opening Balance (₹)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    com.digitalchopda.shared.core.designsystem.ChopdaModalSecondaryButton(
                        text = "Cancel",
                        onClick = { showAccountModal = false },
                        enabled = !isSaving,
                        modifier = Modifier.weight(1f)
                    )
                    com.digitalchopda.shared.core.designsystem.ChopdaModalPrimaryButton(
                        text = if (isSaving) "Saving..." else "Save Account",
                        enabled = !isSaving,
                        isLoading = isSaving,
                        modifier = Modifier.weight(1.3f),
                        onClick = {
                            if (name.isBlank()) {
                                container.feedbackDriver.showToast("Account name is required")
                                return@ChopdaModalPrimaryButton
                            }
                            scope.launch {
                                isSaving = true
                                try {
                                    val req = ApiTreasuryAccountRequest(
                                        accountName = name.trim(),
                                        accountType = type,
                                        accountNumber = accNo.trim().ifBlank { null },
                                        bankIfsc = ifsc.trim().ifBlank { null },
                                        bankName = bankName.trim().ifBlank { null },
                                        upiId = upiId.trim().ifBlank { null },
                                        openingBalance = if (editing != null && openBal.isBlank()) editing.openingBalance else (openBal.toDoubleOrNull() ?: 0.0)
                                    )
                                    val res = withContext(Dispatchers.Default) {
                                        if (editing != null) treasuryRepository.updateAccount(editing.id, req)
                                        else treasuryRepository.createAccount(req)
                                    }
                                    res.onSuccess {
                                        showAccountModal = false
                                        reloadAll()
                                    }.onFailure {
                                        container.feedbackDriver.showToast(
                                            com.digitalchopda.shared.util.humanizeUserError(it.message, "Could not save account."),
                                            isError = true
                                        )
                                    }
                                } catch (e: CancellationException) {
                                    throw e
                                } finally {
                                    isSaving = false
                                }
                            }
                        }
                    )
                }
            }
        }
    }

    // Balance Adjust / Reconcile Modal
    if (accountToAdjust != null) {
        val acc = accountToAdjust!!
        var adjType by remember { mutableStateOf("add") }
        var adjAmount by remember { mutableStateOf("") }
        var adjReason by remember { mutableStateOf("") }
        var adjNotes by remember { mutableStateOf("") }
        var isSaving by remember { mutableStateOf(false) }

        ChopdaModalDialog(
            onDismissRequest = { if (!isSaving) accountToAdjust = null },
            title = "Adjust / Reconcile Balance",
            subtitle = "${acc.accountName} (${CurrencyFormatter.formatINR(acc.currentBalance)})"
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf("add" to "+ Add", "reduce" to "- Reduce", "reconcile" to "Set Target").forEach { (k, lbl) ->
                        val sel = adjType == k
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(if (sel) BrandAccentSoft else ChopdaSurfaceVariant)
                                .border(1.dp, if (sel) BrandPrimaryBlue else ChopdaBorder, CircleShape)
                                .clickable { adjType = k }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(lbl, color = if (sel) BrandPrimaryBlueInk else TextMuted, fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                        }
                    }
                }
                OutlinedTextField(
                    value = adjAmount,
                    onValueChange = { adjAmount = it },
                    label = { Text(if (adjType == "reconcile") "Target Closing Balance (₹) *" else "Amount (₹) *") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(value = adjReason, onValueChange = { adjReason = it }, label = { Text("Reason (e.g. Cash Count / Bank Reconciliation)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = adjNotes, onValueChange = { adjNotes = it }, label = { Text("Notes (Optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    com.digitalchopda.shared.core.designsystem.ChopdaModalSecondaryButton(
                        text = "Cancel",
                        onClick = { accountToAdjust = null },
                        enabled = !isSaving,
                        modifier = Modifier.weight(1f)
                    )
                    com.digitalchopda.shared.core.designsystem.ChopdaModalPrimaryButton(
                        text = if (isSaving) "Applying..." else "Apply Adjustment",
                        enabled = !isSaving,
                        isLoading = isSaving,
                        modifier = Modifier.weight(1.3f),
                        onClick = {
                            val amt = adjAmount.toDoubleOrNull()
                            if (amt == null || (adjType != "reconcile" && amt <= 0.0)) {
                                container.feedbackDriver.showToast("Enter valid amount")
                                return@ChopdaModalPrimaryButton
                            }
                            scope.launch {
                                isSaving = true
                                try {
                                    val req = if (adjType == "reconcile") {
                                        ApiTreasuryAdjustRequest(
                                            adjustmentType = if (amt >= acc.currentBalance) "add" else "reduce",
                                            amount = kotlin.math.abs(amt - acc.currentBalance),
                                            notes = adjNotes.trim().ifBlank { null },
                                            targetBalance = amt,
                                            reason = adjReason.trim().ifBlank { "Balance Reconciliation" }
                                        )
                                    } else {
                                        ApiTreasuryAdjustRequest(
                                            adjustmentType = adjType,
                                            amount = amt,
                                            notes = adjNotes.trim().ifBlank { null },
                                            reason = adjReason.trim().ifBlank { null }
                                        )
                                    }
                                    val res = withContext(Dispatchers.Default) {
                                        treasuryRepository.adjustAccount(acc.id, req)
                                    }
                                    res.onSuccess {
                                        accountToAdjust = null
                                        reloadAll()
                                    }.onFailure {
                                        container.feedbackDriver.showToast(
                                            com.digitalchopda.shared.util.humanizeUserError(it.message, "Could not adjust balance."),
                                            isError = true
                                        )
                                    }
                                } catch (e: CancellationException) {
                                    throw e
                                } finally {
                                    isSaving = false
                                }
                            }
                        }
                    )
                }
            }
        }
    }

    // Account Passbook Modal
    if (accountForPassbook != null) {
        val acc = accountForPassbook!!
        ChopdaModalDialog(
            onDismissRequest = { accountForPassbook = null },
            title = "${acc.accountName} Passbook",
            subtitle = "Closing Balance: ${CurrencyFormatter.formatINR(passbookData?.account?.currentBalance ?: acc.currentBalance)}"
        ) {
            val entries = passbookData?.entries ?: emptyList()
            if (passbookData == null) {
                Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = BrandPrimaryBlue)
                }
            } else if (entries.isEmpty()) {
                Text("No transactions recorded yet.", color = TextMuted, modifier = Modifier.padding(12.dp))
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    entries.take(30).forEach { e ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(e.particulars, fontWeight = FontWeight.SemiBold, color = TextPrimary, fontSize = 12.5.sp)
                                Text(e.date?.take(10) ?: "", style = MaterialTheme.typography.labelSmall, color = TextSubtle)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                val isIn = e.credit > 0.0
                                val amt = if (isIn) e.credit else e.debit
                                if (amt > 0.0) {
                                    Text(
                                        text = "${if (isIn) "+" else "-"}${CurrencyFormatter.formatINR(amt)}",
                                        fontWeight = FontWeight.Bold,
                                        color = if (isIn) EmeraldJamaInk else RubyUdharInk,
                                        fontSize = 12.5.sp,
                                        style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                                    )
                                }
                                Text(
                                    text = "Bal: ${CurrencyFormatter.formatINR(e.effectiveBalance)}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS),
                                    color = TextSubtle
                                )
                            }
                        }
                        HorizontalDivider(color = ChopdaBorderSubtle)
                    }
                }
            }
        }
    }

    // Expense Create/Edit Modal
    if (showExpenseModal) {
        val editing = expenseToEdit
        var selectedCatId by remember { mutableStateOf(editing?.categoryId ?: categories.firstOrNull()?.id) }
        var amountStr by remember { mutableStateOf(editing?.amount?.toString() ?: "") }
        var payMode by remember { mutableStateOf(editing?.paymentMode ?: "cash") }
        var selectedAccId by remember { mutableStateOf(editing?.treasuryAccountId ?: accounts.firstOrNull()?.id) }
        var vendorName by remember { mutableStateOf(editing?.vendorName ?: "") }
        var taxRateStr by remember { mutableStateOf(if ((editing?.taxRate ?: 0.0) > 0.0) editing!!.taxRate.toString() else "0") }
        var hsnCode by remember { mutableStateOf(editing?.hsnCode ?: "") }
        var itcEligibility by remember { mutableStateOf(editing?.itcEligibility ?: "eligible") }
        var notes by remember { mutableStateOf(editing?.notes ?: "") }
        var newCatName by remember { mutableStateOf("") }
        var isSaving by remember { mutableStateOf(false) }

        ChopdaModalDialog(
            onDismissRequest = { if (!isSaving) showExpenseModal = false },
            title = if (editing != null) "Edit Expense" else "Record Business Expense"
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (categories.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(categories, key = { it.id }) { cat ->
                            val sel = selectedCatId == cat.id
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (sel) BrandAccentSoft else ChopdaSurfaceVariant)
                                    .border(1.dp, if (sel) BrandPrimaryBlue else ChopdaBorder, CircleShape)
                                    .clickable { selectedCatId = cat.id }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(cat.name, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = if (sel) BrandPrimaryBlueInk else TextMuted)
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = newCatName,
                        onValueChange = { newCatName = it },
                        label = { Text("Or new category") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = {
                            if (newCatName.isBlank()) return@OutlinedButton
                            scope.launch {
                                val res = withContext(Dispatchers.Default) {
                                    treasuryRepository.createExpenseCategory(ApiExpenseCategoryRequest(newCatName.trim()))
                                }
                                res.onSuccess { added ->
                                    categories = categories + added
                                    selectedCatId = added.id
                                    newCatName = ""
                                }
                            }
                        }
                    ) { Text("+ Add") }
                }
                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it },
                    label = { Text("Amount (₹) *") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf("cash" to "Cash", "upi" to "UPI", "bank" to "Bank").forEach { (k, lbl) ->
                        val sel = payMode == k
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(if (sel) BrandAccentSoft else ChopdaSurfaceVariant)
                                .border(1.dp, if (sel) BrandPrimaryBlue else ChopdaBorder, CircleShape)
                                .clickable { payMode = k }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(lbl, color = if (sel) BrandPrimaryBlueInk else TextMuted, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
                if (accounts.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(accounts, key = { it.id }) { acc ->
                            val sel = selectedAccId == acc.id
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (sel) BrandAccentSoft else ChopdaSurfaceVariant)
                                    .border(1.dp, if (sel) BrandPrimaryBlue else ChopdaBorder, CircleShape)
                                    .clickable { selectedAccId = acc.id }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(acc.accountName, fontSize = 11.sp, color = if (sel) BrandPrimaryBlueInk else TextMuted, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
                OutlinedTextField(value = vendorName, onValueChange = { vendorName = it }, label = { Text("Paid To / Vendor (Optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = taxRateStr,
                        onValueChange = { taxRateStr = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("GST Rate %") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = hsnCode,
                        onValueChange = { hsnCode = it },
                        label = { Text("HSN / SAC") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf("eligible" to "ITC Eligible", "ineligible" to "ITC Ineligible").forEach { (k, lbl) ->
                        val sel = itcEligibility == k
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(if (sel) BrandAccentSoft else ChopdaSurfaceVariant)
                                .border(1.dp, if (sel) BrandPrimaryBlue else ChopdaBorder, CircleShape)
                                .clickable { itcEligibility = k }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(lbl, color = if (sel) BrandPrimaryBlueInk else TextMuted, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes / Particulars") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    com.digitalchopda.shared.core.designsystem.ChopdaModalSecondaryButton(
                        text = "Cancel",
                        onClick = { showExpenseModal = false },
                        enabled = !isSaving,
                        modifier = Modifier.weight(1f)
                    )
                    com.digitalchopda.shared.core.designsystem.ChopdaModalPrimaryButton(
                        text = if (isSaving) "Saving..." else "Save Expense",
                        enabled = !isSaving,
                        isLoading = isSaving,
                        modifier = Modifier.weight(1.3f),
                        onClick = {
                            val amt = amountStr.toDoubleOrNull() ?: 0.0
                            if (amt <= 0.0) {
                                container.feedbackDriver.showToast("Enter valid expense amount")
                                return@ChopdaModalPrimaryButton
                            }
                            scope.launch {
                                isSaving = true
                                try {
                                    val req = ApiExpenseRequest(
                                        categoryId = selectedCatId,
                                        amount = amt,
                                        paymentMode = payMode,
                                        treasuryAccountId = selectedAccId,
                                        vendorName = vendorName.trim(),
                                        taxRate = taxRateStr.toDoubleOrNull() ?: 0.0,
                                        hsnCode = hsnCode.trim(),
                                        itcEligibility = itcEligibility,
                                        notes = notes.trim()
                                    )
                                    val res = withContext(Dispatchers.Default) {
                                        if (editing != null) treasuryRepository.updateExpense(editing.id, req)
                                        else treasuryRepository.createExpense(req)
                                    }
                                    res.onSuccess {
                                        showExpenseModal = false
                                        reloadAll()
                                    }.onFailure {
                                        container.feedbackDriver.showToast(
                                            com.digitalchopda.shared.util.humanizeUserError(it.message, "Could not save expense."),
                                            isError = true
                                        )
                                    }
                                } catch (e: CancellationException) {
                                    throw e
                                } finally {
                                    isSaving = false
                                }
                            }
                        }
                    )
                }
            }
        }
    }

    // Contra Transfer Modal
    if (showTransferModal) {
        var fromAccId by remember { mutableStateOf(accounts.firstOrNull()?.id ?: 0L) }
        var toAccId by remember { mutableStateOf(accounts.getOrNull(1)?.id ?: accounts.firstOrNull()?.id ?: 0L) }
        var amountStr by remember { mutableStateOf("") }
        var notes by remember { mutableStateOf("") }
        var isSaving by remember { mutableStateOf(false) }

        ChopdaModalDialog(
            onDismissRequest = { if (!isSaving) showTransferModal = false },
            title = "New Contra Transfer",
            subtitle = "Move funds between Cash & Bank"
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("From Account", style = MaterialTheme.typography.labelSmall, color = TextSubtle)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(accounts, key = { "from_${it.id}" }) { acc ->
                        val sel = fromAccId == acc.id
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (sel) BrandAccentSoft else ChopdaSurfaceVariant)
                                .border(1.dp, if (sel) BrandPrimaryBlue else ChopdaBorder, CircleShape)
                                .clickable { fromAccId = acc.id }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(acc.accountName, fontSize = 11.sp, color = if (sel) BrandPrimaryBlueInk else TextMuted, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                Text("To Account", style = MaterialTheme.typography.labelSmall, color = TextSubtle)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(accounts, key = { "to_${it.id}" }) { acc ->
                        val sel = toAccId == acc.id
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (sel) BrandAccentSoft else ChopdaSurfaceVariant)
                                .border(1.dp, if (sel) BrandPrimaryBlue else ChopdaBorder, CircleShape)
                                .clickable { toAccId = acc.id }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(acc.accountName, fontSize = 11.sp, color = if (sel) BrandPrimaryBlueInk else TextMuted, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it },
                    label = { Text("Transfer Amount (₹) *") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes / Reference") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    com.digitalchopda.shared.core.designsystem.ChopdaModalSecondaryButton(
                        text = "Cancel",
                        onClick = { showTransferModal = false },
                        enabled = !isSaving,
                        modifier = Modifier.weight(1f)
                    )
                    com.digitalchopda.shared.core.designsystem.ChopdaModalPrimaryButton(
                        text = if (isSaving) "Transferring..." else "Record Transfer",
                        enabled = !isSaving,
                        isLoading = isSaving,
                        modifier = Modifier.weight(1.3f),
                        onClick = {
                            val amt = amountStr.toDoubleOrNull() ?: 0.0
                            if (fromAccId <= 0L || toAccId <= 0L || fromAccId == toAccId || amt <= 0.0) {
                                container.feedbackDriver.showToast("Select two different accounts and valid amount")
                                return@ChopdaModalPrimaryButton
                            }
                            scope.launch {
                                isSaving = true
                                try {
                                    val res = withContext(Dispatchers.Default) {
                                        treasuryRepository.createTransfer(
                                            ApiTreasuryTransferRequest(fromAccId, toAccId, amt, notes = notes.trim())
                                        )
                                    }
                                    res.onSuccess {
                                        showTransferModal = false
                                        reloadAll()
                                    }.onFailure {
                                        container.feedbackDriver.showToast(
                                            com.digitalchopda.shared.util.humanizeUserError(it.message, "Could not record transfer."),
                                            isError = true
                                        )
                                    }
                                } catch (e: CancellationException) {
                                    throw e
                                } finally {
                                    isSaving = false
                                }
                            }
                        }
                    )
                }
            }
        }
    }

    if (accountToDelete != null) {
        val acc = accountToDelete!!
        ChopdaConfirmDialog(
            onDismissRequest = { accountToDelete = null },
            title = "Delete ${acc.accountName}?",
            message = "Remove treasury account '${acc.accountName}'? Accounts with linked transactions cannot be deleted if non-empty.",
            confirmText = "Delete",
            isDanger = true,
            onConfirm = {
                accountToDelete = null
                scope.launch {
                    val res = withContext(Dispatchers.Default) { treasuryRepository.deleteAccount(acc.id) }
                    if (res.isSuccess) reloadAll()
                    else container.feedbackDriver.showToast(
                        com.digitalchopda.shared.util.humanizeUserError(res.exceptionOrNull()?.message, "Cannot delete account."),
                        isError = true
                    )
                }
            }
        )
    }

    if (expenseToDelete != null) {
        val exp = expenseToDelete!!
        ChopdaConfirmDialog(
            onDismissRequest = { expenseToDelete = null },
            title = "Delete Expense?",
            message = "Delete ${CurrencyFormatter.formatINR(exp.amount)} (${exp.categoryName ?: "Expense"})? Linked Cash/Bank balance will be restored.",
            confirmText = "Delete",
            isDanger = true,
            onConfirm = {
                expenseToDelete = null
                scope.launch {
                    val res = withContext(Dispatchers.Default) { treasuryRepository.deleteExpense(exp.id) }
                    if (res.isSuccess) reloadAll()
                    else container.feedbackDriver.showToast(
                        com.digitalchopda.shared.util.humanizeUserError(res.exceptionOrNull()?.message, "Cannot delete expense."),
                        isError = true
                    )
                }
            }
        )
    }

    if (transferToDelete != null) {
        val tr = transferToDelete!!
        ChopdaConfirmDialog(
            onDismissRequest = { transferToDelete = null },
            title = "Reverse Transfer?",
            message = "Reverse contra transfer of ${CurrencyFormatter.formatINR(tr.amount)}?",
            confirmText = "Reverse",
            isDanger = true,
            onConfirm = {
                transferToDelete = null
                scope.launch {
                    val res = withContext(Dispatchers.Default) { treasuryRepository.deleteTransfer(tr.id) }
                    if (res.isSuccess) reloadAll()
                    else container.feedbackDriver.showToast(
                        com.digitalchopda.shared.util.humanizeUserError(res.exceptionOrNull()?.message, "Cannot reverse transfer."),
                        isError = true
                    )
                }
            }
        )
    }

    if (showCashierShiftSheet) {
        CashierShiftSheet(
            onDismiss = {
                showCashierShiftSheet = false
                reloadAll(isPullRefresh = true)
            },
            container = container
        )
    }
}

@Composable
private fun TreasuryIllustratedEmptyCard(
    illustration: DrawableResource,
    title: String,
    subtitle: String,
    actionText: String,
    onActionClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = ChopdaSurface,
        border = BorderStroke(1.dp, ChopdaBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 32.dp, horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(BrandAccentSoft),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(illustration),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(62.dp)
                )
            }
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                fontSize = 13.sp,
                color = TextSubtle,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = onActionClick,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Text(
                    text = actionText,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp
                )
            }
        }
    }
}
