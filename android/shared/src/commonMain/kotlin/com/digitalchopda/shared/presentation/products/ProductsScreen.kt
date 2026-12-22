package com.digitalchopda.shared.presentation.products

import com.digitalchopda.shared.LocalChopdaContainer
import com.digitalchopda.shared.platformLog
import com.digitalchopda.shared.network.InstantNetworkSyncMonitor
import kotlinx.serialization.json.JsonElement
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Warning
import com.digitalchopda.shared.core.designsystem.WarningAmber
import com.digitalchopda.shared.core.designsystem.WhatsAppGreen
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.distinctUntilChanged
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalchopda.shared.core.designsystem.BorderStrokeDark
import com.digitalchopda.shared.core.designsystem.BorderStrokeLight
import com.digitalchopda.shared.core.designsystem.BrandAccentSoft
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.ChopdaCard
import com.digitalchopda.shared.core.designsystem.ChopdaModalDialog
import com.digitalchopda.shared.core.designsystem.DangerRed
import com.digitalchopda.shared.core.designsystem.DarkNavy
import com.digitalchopda.shared.core.designsystem.DeepObsidianCanvas
import com.digitalchopda.shared.core.designsystem.ElevatedSlate
import com.digitalchopda.shared.core.designsystem.EmeraldJama
import com.digitalchopda.shared.core.designsystem.EmeraldJamaBg
import com.digitalchopda.shared.core.designsystem.ImperialGold
import com.digitalchopda.shared.core.designsystem.MidnightCardSurface
import com.digitalchopda.shared.core.designsystem.RubyUdhar
import com.digitalchopda.shared.core.designsystem.StatusPill
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextSubtle
import com.digitalchopda.shared.core.designsystem.TextWhite
import com.digitalchopda.shared.core.designsystem.bouncyClick
import com.digitalchopda.shared.core.localization.LocalAppStrings
import com.digitalchopda.shared.data.repository.CompanyRepository
import com.digitalchopda.shared.data.repository.ProductRepository
import com.digitalchopda.shared.domain.model.Company
import com.digitalchopda.shared.domain.model.Product
import com.digitalchopda.shared.util.CurrencyFormatter
import kotlinx.coroutines.launch

/**
 * 🛍️ Products Catalog Screen (Replaces legacy Stock feature)
 * Direct parity with Web Platform's /api/products and ProductsPage.jsx
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductsScreen(
    productRepository: ProductRepository,
    companyRepository: CompanyRepository,
    onNavigateBack: () -> Unit,
    onNavigateToProductDetail: (Long) -> Unit = {},
    onNavigateToPdfViewer: (filePath: String, invoiceId: Long, customerName: String, customerPhone: String, invoiceNumber: String) -> Unit = { _, _, _, _, _ -> },
    onOpenSubscriptionModal: () -> Unit = {}
) {
    val container = LocalChopdaContainer.current
    val scope = rememberCoroutineScope()
    val strings = LocalAppStrings.current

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

    LaunchedEffect(activeCompanyId) {
        if (activeCompanyId > 0L && com.digitalchopda.shared.core.network.SyncCoordinator.shouldSyncScreenEntry("products:$activeCompanyId")) {
            scope.launch(kotlinx.coroutines.Dispatchers.Default) {
                try {
                    productRepository.syncProductsWithServer(activeCompanyId)
                } catch (e: Exception) {
                    platformLog("W", "ProductsScreen", "Screen-entry product sync note: ${e.message}")
                }
            }
        }
    }

    var isSyncing by remember { mutableStateOf(false) }
    val isSyncingOutbox by InstantNetworkSyncMonitor.isSyncing.collectAsStateWithLifecycle()

    val listState = rememberLazyListState()
    val focusManager = LocalFocusManager.current
    LaunchedEffect(listState.isScrollInProgress) {
        if (listState.isScrollInProgress) {
            focusManager.clearFocus()
        }
    }

    val products by remember(activeCompanyId) { productRepository.getRecentProducts(activeCompanyId) }.collectAsStateWithLifecycle(initialValue = emptyList())
    var searchQuery by remember { mutableStateOf("") }
    var debouncedQuery by remember { mutableStateOf("") }
    LaunchedEffect(searchQuery) {
        kotlinx.coroutines.delay(150L)
        debouncedQuery = searchQuery
    }
    var selectedGstFilter by remember { mutableStateOf<Double?>(null) } // null = All
    var stockFilter by remember { mutableStateOf("ALL") } // "ALL", "LOW_STOCK", "OUT_OF_STOCK"
    var categories by remember { mutableStateOf<List<com.digitalchopda.shared.network.ApiProductCategoryDto>>(emptyList()) }
    var selectedCategoryId by remember { mutableStateOf<Long?>(null) }

    var remoteProductsPage by remember(activeCompanyId) { mutableStateOf<List<Product>>(emptyList()) }
    var productsPageNum by remember(activeCompanyId) { mutableIntStateOf(1) }
    var productsHasMore by remember(activeCompanyId) { mutableStateOf(true) }
    var isLoadingProductsPage by remember(activeCompanyId) { mutableStateOf(false) }
    var productsResetToken by remember(activeCompanyId) { mutableIntStateOf(0) }
    var hasRemoteLoadedOnce by remember(activeCompanyId) { mutableStateOf(false) }
    var productsRefreshTick by remember(activeCompanyId) { mutableIntStateOf(0) }
    var serverProductsSummary by remember(activeCompanyId) { mutableStateOf<com.digitalchopda.shared.network.ApiProductsSummaryResponse?>(null) }

    LaunchedEffect(activeCompanyId, productsRefreshTick) {
        if (activeCompanyId <= 0L) return@LaunchedEffect
        productRepository.fetchProductsSummary().onSuccess { sum ->
            serverProductsSummary = sum
        }
    }

    fun currentStockFilterParam(): String? = when (stockFilter) {
        "LOW_STOCK" -> "low"
        "OUT_OF_STOCK" -> "out"
        else -> null
    }

    LaunchedEffect(activeCompanyId, debouncedQuery, selectedCategoryId, selectedGstFilter, stockFilter, productsRefreshTick) {
        if (activeCompanyId <= 0L) return@LaunchedEffect
        productsPageNum = 1
        productsHasMore = true
        productsResetToken++
        isLoadingProductsPage = true
        try {
            val res = productRepository.fetchProductsPage(
                companyId = activeCompanyId,
                categoryId = selectedCategoryId,
                query = debouncedQuery.ifBlank { null },
                gstRate = selectedGstFilter,
                stockFilter = currentStockFilterParam(),
                page = 1,
                limit = 50
            )
            res.onSuccess { pageItems ->
                remoteProductsPage = pageItems
                productsPageNum = 2
                productsHasMore = pageItems.size >= 50
                hasRemoteLoadedOnce = true
            }.onFailure {
                hasRemoteLoadedOnce = false
                productsHasMore = false
            }
        } finally {
            isLoadingProductsPage = false
        }
    }

    fun loadMoreProductsPage() {
        if (activeCompanyId <= 0L || isLoadingProductsPage || !productsHasMore) return
        val nextPage = productsPageNum
        scope.launch {
            isLoadingProductsPage = true
            try {
                val res = productRepository.fetchProductsPage(
                    companyId = activeCompanyId,
                    categoryId = selectedCategoryId,
                    query = debouncedQuery.ifBlank { null },
                    gstRate = selectedGstFilter,
                    stockFilter = currentStockFilterParam(),
                    page = nextPage,
                    limit = 50
                )
                res.onSuccess { pageItems ->
                    val seenKeys = remoteProductsPage.mapTo(HashSet()) { p ->
                        p.serverProductId?.takeIf { it > 0L } ?: p.id
                    }
                    val uniqueNew = pageItems.filter { p ->
                        seenKeys.add(p.serverProductId?.takeIf { it > 0L } ?: p.id)
                    }
                    remoteProductsPage = remoteProductsPage + uniqueNew
                    productsPageNum = nextPage + 1
                    productsHasMore = pageItems.size >= 50
                    hasRemoteLoadedOnce = true
                }.onFailure {
                    productsHasMore = false
                }
            } finally {
                isLoadingProductsPage = false
            }
        }
    }

    fun triggerSync() {
        container.syncTrigger.triggerImmediateSync()
        scope.launch {
            isSyncing = true
            try {
                productRepository.syncProductsWithServer(activeCompany.id)
                productsRefreshTick++
            } finally {
                isSyncing = false
            }
        }
    }

    LaunchedEffect(activeCompanyId) {
        if (activeCompanyId > 0L) {
            productRepository.fetchCategories().getOrNull()?.let { categories = it }
        }
    }

    var showAddDialog by remember { mutableStateOf(false) }
    var productToEdit by remember { mutableStateOf<Product?>(null) }
    var productToDelete by remember { mutableStateOf<Product?>(null) }
    var productToAdjustStock by remember { mutableStateOf<Product?>(null) }
    var showBarcodeScanner by remember { mutableStateOf(false) }
    var showGodownsDialog by remember { mutableStateOf(false) }
    var showGodownPlanLock by remember { mutableStateOf(false) }
    var showNearExpiryDialog by remember { mutableStateOf(false) }
    var nearExpiryBatches by remember { mutableStateOf<List<com.digitalchopda.shared.network.ApiProductBatchDto>>(emptyList()) }
    var isLoadingNearExpiry by remember { mutableStateOf(false) }

    val filteredProducts = remember(products, debouncedQuery, selectedGstFilter, stockFilter, selectedCategoryId) {
        products.filter { p ->
            val matchesSearch = debouncedQuery.isBlank() ||
                    p.name.contains(debouncedQuery, ignoreCase = true) ||
                    (p.hsnCode?.contains(debouncedQuery, ignoreCase = true) == true) ||
                    (p.categoryName?.contains(debouncedQuery, ignoreCase = true) == true)
            val matchesGst = selectedGstFilter == null || p.gstRate == selectedGstFilter
            val matchesCategory = selectedCategoryId == null || p.categoryId == selectedCategoryId
            val matchesStock = when (stockFilter) {
                "LOW_STOCK" -> p.stockQuantity <= p.minStockAlert && p.stockQuantity > 0.0
                "OUT_OF_STOCK" -> p.stockQuantity <= 0.0
                else -> true
            }
            matchesSearch && matchesGst && matchesCategory && matchesStock
        }
    }

    val displayProducts = if (hasRemoteLoadedOnce) remoteProductsPage else filteredProducts

    val currentOnLoadMoreProducts by rememberUpdatedState { loadMoreProductsPage() }
    val currentProductsHasMore by rememberUpdatedState(productsHasMore)
    val currentIsLoadingProductsPage by rememberUpdatedState(isLoadingProductsPage)
    val currentProductsCount by rememberUpdatedState(displayProducts.size)
    LaunchedEffect(listState, productsResetToken) {
        var lastTriggeredCount = -1
        snapshotFlow {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
            val total = currentProductsCount
            val nearEnd = currentProductsHasMore && !currentIsLoadingProductsPage && total > 0 && lastVisible >= total - 8
            if (nearEnd) total else -1
        }
            .distinctUntilChanged()
            .collect { triggerCount ->
                if (triggerCount > 0 && triggerCount != lastTriggeredCount) {
                    lastTriggeredCount = triggerCount
                    currentOnLoadMoreProducts()
                }
            }
    }

    // Dual Valuation Metrics (prefer exact tenant-wide server summary; local cache is offline fallback)
    val pricedProducts = remember(products) { products.filter { it.defaultPrice > 0.0 } }
    val localRetailValuation = remember(products) { products.sumOf { it.stockQuantity * it.defaultPrice } }
    val localCostValuation = remember(products) { products.sumOf { it.stockQuantity * it.purchasePrice } }
    val localPricedCostValuation = remember(pricedProducts) { pricedProducts.sumOf { it.stockQuantity * it.purchasePrice } }
    val localStockUnits = remember(products) { products.sumOf { it.stockQuantity } }
    val totalRetailValuation = serverProductsSummary?.totalRetailValuation ?: localRetailValuation
    val totalCostValuation = serverProductsSummary?.totalCostValuation ?: localCostValuation
    val pricedCostValuation = serverProductsSummary?.pricedCostValuation ?: localPricedCostValuation
    val totalStockUnits = serverProductsSummary?.totalStockUnits ?: localStockUnits
    val hasPricedStock = serverProductsSummary?.hasPricedStock ?: pricedProducts.isNotEmpty()
    val potentialMargin = serverProductsSummary?.potentialMargin ?: if (hasPricedStock) (totalRetailValuation - pricedCostValuation) else 0.0
    var showQuickAddCategory by remember { mutableStateOf(false) }
    var quickCategoryName by remember { mutableStateOf("") }

    Scaffold(
        containerColor = DeepObsidianCanvas,
        contentWindowInsets = com.digitalchopda.shared.core.designsystem.ChopdaLayoutTokens.nestedTabScaffoldInsets(),
        topBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = strings.productsTitle,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                color = DarkNavy,
                                letterSpacing = 0.5.sp,
                                fontSize = 16.sp
                            )
                        )
                        Text(
                            text = "${activeCompany.firmName.ifBlank { "ABC E-COMMERCE" }} • Catalog",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 11.sp)
                        )
                    }
                },
                actions = {
                    // Export Digital Catalog PDF
                    Row(
                        modifier = Modifier
                            .padding(end = 6.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(BrandAccentSoft)
                            .border(1.dp, BrandPrimaryBlue.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                            .clickable {
                                scope.launch {
                                    val res = productRepository.downloadCatalogPdf()
                                    res.fold(
                                        onSuccess = { pdfPath ->
                                            onNavigateToPdfViewer(
                                                pdfPath,
                                                0L,
                                                activeCompany.firmName.ifBlank { "Product Catalog" },
                                                activeCompany.phone,
                                                "${activeCompany.firmName.ifBlank { "DigitalChopda" }} Product Catalog"
                                            )
                                        },
                                        onFailure = { err ->
                                            container.feedbackDriver.showToast(
                                                com.digitalchopda.shared.util.humanizeUserError(err.message, "Could not generate catalog PDF. Please try again."),
                                                isError = true
                                            )
                                        }
                                    )
                                }
                            }
                            .padding(horizontal = 9.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Catalog PDF",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = BrandPrimaryBlue,
                                fontSize = 11.sp
                            )
                        )
                    }

                    // Total Products Count Badge
                    Row(
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MidnightCardSurface)
                            .border(1.dp, BorderStrokeDark, RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShoppingBag,
                            contentDescription = null,
                            tint = BrandPrimaryBlue,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${displayProducts.size} ${if (displayProducts.size == 1) "Item" else "Items"}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = DarkNavy,
                                fontSize = 11.sp
                            )
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MidnightCardSurface)
            )
            HorizontalDivider(color = BorderStrokeDark, thickness = 0.8.dp)
            }
        },
        floatingActionButton = {
            if (displayProducts.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = {
                        if (activeCompany.isExpired) {
                            onOpenSubscriptionModal()
                        } else {
                            showAddDialog = true
                        }
                    },
                    containerColor = BrandPrimaryBlue,
                    contentColor = Color.White,
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add Product",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    text = {
                        Text(
                            text = "Add Product",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 13.5.sp
                            )
                        )
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .semantics(mergeDescendants = true) { contentDescription = "Add Product" }
                )
            }
        }
    ) { paddingValues ->
        PullToRefreshBox(
            isRefreshing = isSyncing,
            onRefresh = { triggerSync() },
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 12.dp,
                end = 12.dp,
                top = 6.dp,
                bottom = com.digitalchopda.shared.core.designsystem.ChopdaLayoutTokens.FabListBottomPadding
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // ─── DUAL VALUATION BENTO CARD ───
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 2.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = MidnightCardSurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderStrokeDark)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(BrandPrimaryBlue.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ShoppingBag,
                                        contentDescription = null,
                                        tint = BrandPrimaryBlue,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "STOCK VALUATION PARITY",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Black,
                                            color = TextSubtle,
                                            letterSpacing = 0.8.sp,
                                            fontSize = 10.5.sp
                                        )
                                    )
                                    Text(
                                        text = "${totalStockUnits.toInt()} ${if (totalStockUnits.toInt() == 1) "Unit" else "Units"} • ${products.size} Catalog ${if (products.size == 1) "Item" else "Items"}",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = TextMuted,
                                            fontSize = 11.sp
                                        )
                                    )
                                }
                            }

                            val isMarginPositive = potentialMargin >= 0.0
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        when {
                                            !hasPricedStock -> com.digitalchopda.shared.core.designsystem.WarningAmberBg
                                            isMarginPositive -> EmeraldJamaBg
                                            else -> DangerRed.copy(alpha = 0.14f)
                                        }
                                    )
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (!hasPricedStock) "Set Selling Price" else "Margin: ${CurrencyFormatter.formatINR(potentialMargin)}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = when {
                                            !hasPricedStock -> com.digitalchopda.shared.core.designsystem.WarningAmber
                                            isMarginPositive -> EmeraldJama
                                            else -> DangerRed
                                        },
                                        fontSize = 10.5.sp
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = ElevatedSlate, thickness = 0.8.dp)
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Retail Valuation
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Retail / Selling Value",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = TextSubtle,
                                        fontSize = 11.sp
                                    )
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = CurrencyFormatter.formatINR(totalRetailValuation),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Black,
                                        color = BrandPrimaryBlue,
                                        fontSize = 16.sp
                                    )
                                )
                            }

                            // Divider
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(36.dp)
                                    .background(BorderStrokeDark)
                            )

                            // Cost Valuation
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 14.dp)
                            ) {
                                Text(
                                    text = "Asset / Cost Value",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = TextSubtle,
                                        fontSize = 11.sp
                                    )
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = CurrencyFormatter.formatINR(totalCostValuation),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Black,
                                        color = BrandPrimaryBlue,
                                        fontSize = 16.sp
                                    )
                                )
                            }
                        }
                    }

                }
            }

            // Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(strings.searchProductsPlaceholder, color = TextSubtle, fontSize = 13.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = TextSubtle,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    trailingIcon = {
                        IconButton(onClick = { showBarcodeScanner = true }) {
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.Default.QrCodeScanner,
                                contentDescription = "Scan Product Barcode",
                                tint = BrandPrimaryBlue,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandPrimaryBlue,
                        unfocusedBorderColor = BorderStrokeDark,
                        focusedContainerColor = MidnightCardSurface,
                        unfocusedContainerColor = MidnightCardSurface,
                        focusedTextColor = DarkNavy,
                        unfocusedTextColor = DarkNavy
                    ),
                    shape = RoundedCornerShape(14.dp)
                )
            }

            // Stock Availability Filter Chips
            item {
                val stockChips = listOf(
                    Pair("All Items", "ALL"),
                    Pair("⚠️ Low Stock", "LOW_STOCK"),
                    Pair("❌ Out of Stock", "OUT_OF_STOCK")
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    items(
                        items = stockChips,
                        key = { it.second }
                    ) { (label, key) ->
                        val isSelected = stockFilter == key
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) BrandPrimaryBlue else MidnightCardSurface)
                                .border(
                                    1.dp,
                                    if (isSelected) BrandPrimaryBlue else BorderStrokeDark,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { stockFilter = key }
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (isSelected) Color.White else DarkNavy,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 12.sp
                                )
                            )
                        }
                    }

                    item(key = "godowns_chip") {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(BrandAccentSoft)
                                .border(1.dp, BrandPrimaryBlue.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                .clickable {
                                    when {
                                        activeCompany.isExpired -> onOpenSubscriptionModal()
                                        com.digitalchopda.shared.core.designsystem.PlanFeatureGate.isStarterPlan(activeCompany.plan, activeCompany.isExpired) -> showGodownPlanLock = true
                                        else -> showGodownsDialog = true
                                    }
                                }
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = "🏭 Godowns",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = BrandPrimaryBlue,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            )
                        }
                    }

                    item(key = "near_expiry_chip") {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(WarningAmber.copy(alpha = 0.14f))
                                .border(1.dp, WarningAmber.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                                .clickable {
                                    showNearExpiryDialog = true
                                    isLoadingNearExpiry = true
                                    scope.launch {
                                        try {
                                            val api = container.apiService
                                            nearExpiryBatches = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                                                try {
                                                    api.getNearExpiryBatches().let { if (it.isSuccessful) it.body()?.batches.orEmpty() else emptyList() }
                                                } catch (_: Exception) { emptyList() }
                                            }
                                        } finally {
                                            isLoadingNearExpiry = false
                                        }
                                    }
                                }
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = "⏳ Near Expiry",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = WarningAmber,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            )
                        }
                    }
                }
            }

            // GST Rate Filter Chips
            item {
                val gstChips = listOf(
                    Pair("All Slabs", null),
                    Pair("0% GST", 0.0),
                    Pair("5% GST", 5.0),
                    Pair("12% GST", 12.0),
                    Pair("18% GST", 18.0),
                    Pair("28% GST", 28.0)
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    items(
                        items = gstChips,
                        key = { it.first }
                    ) { (label, rate) ->
                        val isSelected = selectedGstFilter == rate
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) BrandPrimaryBlue else MidnightCardSurface)
                                .border(
                                    1.dp,
                                    if (isSelected) BrandPrimaryBlue else BorderStrokeDark,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { selectedGstFilter = rate }
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (isSelected) Color.White else DarkNavy,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 12.sp
                                )
                            )
                        }
                    }

                }
            }

            // Category Filter Chips + Quick Add Category
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    if (categories.isNotEmpty()) {
                        item(key = "cat_all") {
                            val isAll = selectedCategoryId == null
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isAll) BrandPrimaryBlue else MidnightCardSurface)
                                    .border(1.dp, if (isAll) BrandPrimaryBlue else BorderStrokeDark, RoundedCornerShape(12.dp))
                                    .clickable { selectedCategoryId = null }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "All Categories",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (isAll) Color.White else DarkNavy,
                                        fontWeight = if (isAll) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 11.5.sp
                                    )
                                )
                            }
                        }
                        items(categories, key = { "cat_${it.id}" }) { cat ->
                            val isSel = selectedCategoryId == cat.id
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSel) BrandPrimaryBlue else MidnightCardSurface)
                                    .border(1.dp, if (isSel) BrandPrimaryBlue else BorderStrokeDark, RoundedCornerShape(12.dp))
                                    .clickable { selectedCategoryId = cat.id }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "${cat.name} (${cat.productCount})",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (isSel) Color.White else DarkNavy,
                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 11.5.sp
                                    )
                                )
                            }
                        }
                    }
                    item(key = "cat_add") {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(BrandAccentSoft)
                                .border(1.dp, BrandPrimaryBlue.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                .clickable { showQuickAddCategory = true }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "+ Category",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = BrandPrimaryBlue,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp
                                )
                            )
                        }
                    }
                }
            }

            if (showQuickAddCategory) {
                item(key = "quick_add_cat_inline") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MidnightCardSurface)
                            .border(1.dp, BorderStrokeDark, RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        androidx.compose.material3.OutlinedTextField(
                            value = quickCategoryName,
                            onValueChange = { quickCategoryName = it },
                            placeholder = { Text("Category name...", fontSize = 12.sp) },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        androidx.compose.material3.Button(
                            onClick = {
                                val trimmed = quickCategoryName.trim()
                                if (trimmed.isNotEmpty()) {
                                    scope.launch {
                                        val res = productRepository.createCategory(trimmed)
                                        res.getOrNull()?.let { created ->
                                            categories = (categories + created).distinctBy { it.id }
                                            selectedCategoryId = created.id
                                        }
                                        quickCategoryName = ""
                                        showQuickAddCategory = false
                                    }
                                }
                            },
                            shape = RoundedCornerShape(8.dp),
                            colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue)
                        ) {
                            Text("Add", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Empty state
            if (displayProducts.isEmpty() && !isLoadingProductsPage) {
                item {
                    ChopdaCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        cornerRadius = 16.dp,
                        borderColor = BorderStrokeDark,
                        backgroundColor = MidnightCardSurface
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.ShoppingBag,
                                contentDescription = null,
                                tint = TextSubtle,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = strings.noProductsText,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = TextMuted,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 13.sp
                                ),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = {
                                    if (activeCompany.isExpired) {
                                        onOpenSubscriptionModal()
                                    } else {
                                        showAddDialog = true
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BrandPrimaryBlue,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(strings.addProductBtn, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                }
            }

            // Products Catalog List
            items(
                items = displayProducts,
                key = { p -> p.serverProductId?.takeIf { it > 0L }?.let { "s_$it" } ?: "l_${p.id}" }
            ) { product ->
                ChopdaCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .bouncyClick {
                            scope.launch {
                                val targetId = productRepository.ensureProductCachedInRoom(activeCompanyId, product)
                                onNavigateToProductDetail(targetId)
                            }
                        },
                    cornerRadius = 14.dp,
                    borderColor = BorderStrokeDark,
                    backgroundColor = MidnightCardSurface,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Product Icon / Initial Avatar
                        val avatarColors = remember(product.name) {
                            val hash = kotlin.math.abs(product.name.hashCode()) % 4
                            Pair(hash, hash)
                        }
                        val (avatarBg, avatarInk) = when (avatarColors.first) {
                            0 -> Pair(BrandAccentSoft, com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk)
                            1 -> Pair(EmeraldJamaBg, com.digitalchopda.shared.core.designsystem.EmeraldJamaInk)
                            2 -> Pair(com.digitalchopda.shared.core.designsystem.WarningAmberBg, com.digitalchopda.shared.core.designsystem.WarningAmberInk)
                            else -> Pair(com.digitalchopda.shared.core.designsystem.AccentPurpleBg, com.digitalchopda.shared.core.designsystem.AccentPurpleInk)
                        }
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(avatarBg)
                                .border(1.dp, avatarInk.copy(alpha = 0.25f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = product.name.trim().take(2).uppercase().ifBlank { "PR" },
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    color = avatarInk,
                                    fontSize = 13.5.sp
                                )
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        // Product Title, Price & Responsive Metadata
                        Column(modifier = Modifier.weight(1f)) {
                            // Row 1: Product Name & Formatted Price
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = product.name,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = DarkNavy,
                                        fontSize = 15.sp
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = if (product.defaultPrice > 0.0) {
                                            CurrencyFormatter.formatCurrencyExact(product.defaultPrice)
                                        } else {
                                            "Set Price"
                                        },
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Black,
                                            color = if (product.defaultPrice > 0.0) DarkNavy else com.digitalchopda.shared.core.designsystem.WarningAmber,
                                            fontSize = if (product.defaultPrice > 0.0) 15.sp else 12.5.sp
                                        ),
                                        maxLines = 1
                                    )
                                    if (product.defaultPrice > 0.0) {
                                        Text(
                                            text = if (product.isTaxIncluded) "Incl. ${product.gstRate.toInt()}% GST" else "+${product.gstRate.toInt()}% GST (Excl.)",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = if (product.isTaxIncluded) EmeraldJama else TextSubtle,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 10.sp
                                            ),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            // Row 2: Item Code & Unit + Navigation Indicator
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Item Code: #${product.serverProductId ?: product.id} • per ${product.unit.lowercase()}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = TextSubtle,
                                        fontSize = 12.sp
                                    ),
                                    maxLines = 1
                                )

                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                                    contentDescription = "View Details",
                                    tint = TextSubtle.copy(alpha = 0.45f),
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }

                }
            }

            if (isLoadingProductsPage) {
                item(key = "prod_loader", contentType = "footer") {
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

    // Add Product Modal
    if (showAddDialog) {
        AddEditProductDialog(
            companyId = activeCompany.id,
            categories = categories,
            onCreateCategory = { catName ->
                val res = productRepository.createCategory(catName)
                res.getOrNull()?.let { created -> categories = (categories + created).distinctBy { it.id } }
                res
            },
            onDismiss = { showAddDialog = false },
            onSave = { newProd ->
                if (activeCompany.isExpired) {
                    showAddDialog = false
                    onOpenSubscriptionModal()
                } else {
                    scope.launch {
                        val result = productRepository.addProduct(newProd)
                        result.fold(
                            onSuccess = {
                                container.feedbackDriver.showToast("Product added to catalog")
                                showAddDialog = false
                                productsRefreshTick++
                            },
                            onFailure = { err ->
                                container.feedbackDriver.showToast(err.message ?: "Failed to add product", isError = true)
                            }
                        )
                    }
                }
            }
        )
    }

    // Edit Product Modal
    if (productToEdit != null) {
        AddEditProductDialog(
            companyId = activeCompany.id,
            product = productToEdit,
            categories = categories,
            onCreateCategory = { catName ->
                val res = productRepository.createCategory(catName)
                res.getOrNull()?.let { created -> categories = (categories + created).distinctBy { it.id } }
                res
            },
            onDismiss = { productToEdit = null },
            onSave = { updatedProd ->
                if (activeCompany.isExpired) {
                    productToEdit = null
                    onOpenSubscriptionModal()
                } else {
                    scope.launch {
                        val result = productRepository.updateProduct(updatedProd)
                        result.fold(
                            onSuccess = {
                                container.feedbackDriver.showToast("Product updated")
                                productToEdit = null
                                productsRefreshTick++
                            },
                            onFailure = { err ->
                                container.feedbackDriver.showToast(err.message ?: "Failed to update product", isError = true)
                            }
                        )
                    }
                }
            }
        )
    }

    // Delete Confirmation Dialog
    if (productToDelete != null) {
        val prod = productToDelete!!
        ChopdaModalDialog(
            onDismissRequest = { productToDelete = null },
            title = "Delete Product?",
            subtitle = "Permanent catalog removal",
            icon = Icons.Default.Delete,
            iconTint = DangerRed,
            widthFraction = 0.92f,
            maxHeightFraction = 0.40f,
            scrollable = false,
            buttons = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { productToDelete = null },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderStrokeDark)
                    ) {
                        Text("CANCEL", color = TextMuted, fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick = {
                            scope.launch {
                                productRepository.deleteProduct(prod.id)
                                container.feedbackDriver.showToast("Product deleted")
                                productToDelete = null
                                productsRefreshTick++
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                    ) {
                        Text("DELETE", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        ) {
            Text(
                text = "Are you sure you want to remove \"${prod.name}\" from the catalog? Past tax invoices and quotations will keep their own records.",
                color = TextMuted,
                fontSize = 13.5.sp,
                lineHeight = 20.sp
            )
        }
    }

    if (productToAdjustStock != null) {
        AdjustStockDialog(
            product = productToAdjustStock!!,
            productRepository = productRepository,
            onDismiss = { productToAdjustStock = null },
            onAdjusted = { productToAdjustStock = null }
        )
    }

    if (showBarcodeScanner) {
        com.digitalchopda.shared.presentation.billing.BarcodeScannerDialog(
            onDismiss = { showBarcodeScanner = false },
            onBarcodeScanned = { scannedCode ->
                showBarcodeScanner = false
                scope.launch {
                    val res = productRepository.fetchProductByBarcode(activeCompanyId, scannedCode)
                    if (res.isSuccess && res.getOrNull() != null) {
                        val found = res.getOrNull()!!
                        searchQuery = found.name
                    } else {
                        searchQuery = scannedCode
                        container.feedbackDriver.showToast(
                            com.digitalchopda.shared.util.humanizeUserError(res.exceptionOrNull()?.message, "No product found for $scannedCode")
                        )
                    }
                }
            }
        )
    }

    if (showNearExpiryDialog) {
        com.digitalchopda.shared.core.designsystem.ChopdaModalDialog(
            onDismissRequest = { showNearExpiryDialog = false },
            title = "Near-Expiry Batches",
            subtitle = "Batches expiring soon across inventory",
            icon = Icons.Default.Warning,
            iconTint = WarningAmber,
            isBottomSheet = true
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (isLoadingNearExpiry) {
                    Text("Checking batch expiry dates...", color = TextMuted, fontSize = 13.sp)
                } else if (nearExpiryBatches.isEmpty()) {
                    Text("No near-expiry batches found.", color = TextMuted, fontSize = 13.sp)
                } else {
                    nearExpiryBatches.take(25).forEach { b ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = ElevatedSlate,
                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderStrokeDark)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    val titleTxt = listOfNotNull(b.productName?.takeIf { it.isNotBlank() }, b.batchNumber.takeIf { it.isNotBlank() }).joinToString(" • ").ifBlank { b.batchNumber }
                                    Text(titleTxt, fontWeight = FontWeight.Bold, color = DarkNavy, fontSize = 13.sp)
                                    Text("Qty: ${com.digitalchopda.shared.domain.model.formatQuantity(b.currentQuantity)}${b.unit?.let { " $it" } ?: ""}${b.riskLevel?.let { " • ${it.uppercase()}" } ?: ""}", color = TextMuted, fontSize = 11.5.sp)
                                }
                                Text(
                                    text = b.expiryDate?.take(10) ?: "—",
                                    color = WarningAmber,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showGodownPlanLock) {
        com.digitalchopda.shared.core.designsystem.PlanFeatureLockedDialog(
            onDismissRequest = { showGodownPlanLock = false },
            featureName = "Multi-Godown Warehouses & Stock Transfers",
            requiredPlan = "GROWTH PRO",
            description = "Manage multiple warehouses, branches, and inter-godown transfers with Growth Pro.",
            onUpgradeClick = {
                showGodownPlanLock = false
                onOpenSubscriptionModal()
            }
        )
    }

    if (showGodownsDialog) {
        GodownsManagerDialog(
            products = products,
            productRepository = productRepository,
            isExpired = activeCompany.isExpired,
            onOpenSubscriptionModal = {
                showGodownsDialog = false
                onOpenSubscriptionModal()
            },
            onDismiss = { showGodownsDialog = false }
        )
    }
}

@Composable
private fun GodownsManagerDialog(
    products: List<Product>,
    productRepository: ProductRepository,
    isExpired: Boolean = false,
    onOpenSubscriptionModal: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val container = LocalChopdaContainer.current
    val scope = rememberCoroutineScope()
    val activeCompany by remember { container.companyRepository.getActiveCompanyFlow() }
        .collectAsStateWithLifecycle(initialValue = container.companyRepository.cachedActiveCompany)
    val isMultiGodownEnabled = activeCompany?.multiGodownEnabled == true

    var godowns by remember { mutableStateOf<List<com.digitalchopda.shared.network.ApiGodownDto>>(emptyList()) }
    var transferHistory by remember { mutableStateOf<List<com.digitalchopda.shared.network.ApiGodownTransferHistoryDto>>(emptyList()) }
    var selectedGodown by remember { mutableStateOf<com.digitalchopda.shared.network.ApiGodownDto?>(null) }
    var godownStock by remember { mutableStateOf<List<com.digitalchopda.shared.network.ApiGodownStockItemDto>>(emptyList()) }
    var stockSearch by remember { mutableStateOf("") }
    var editingStockItem by remember { mutableStateOf<com.digitalchopda.shared.network.ApiGodownStockItemDto?>(null) }
    var editStockQtyStr by remember { mutableStateOf("") }

    var isLoading by remember { mutableStateOf(true) }
    var showCreateForm by remember { mutableStateOf(false) }
    var editingGodownId by remember { mutableStateOf<Long?>(null) }
    var showTransferForm by remember { mutableStateOf(false) }

    var newName by remember { mutableStateOf("") }
    var newCode by remember { mutableStateOf("") }
    var newCity by remember { mutableStateOf("") }
    var newAddress by remember { mutableStateOf("") }
    var newPincode by remember { mutableStateOf("") }
    var transferProductSearch by remember { mutableStateOf("") }
    var newManager by remember { mutableStateOf("") }
    var newPhone by remember { mutableStateOf("") }
    var newIsDefault by remember { mutableStateOf(false) }

    var srcId by remember { mutableStateOf<Long?>(null) }
    var dstId by remember { mutableStateOf<Long?>(null) }
    var sourceGodownStock by remember { mutableStateOf<List<com.digitalchopda.shared.network.ApiGodownStockItemDto>>(emptyList()) }
    var transferItems by remember { mutableStateOf(listOf<Pair<Long?, String>>(null to "")) }
    var transferVehicle by remember { mutableStateOf("") }
    var transferNotes by remember { mutableStateOf("") }
    var isBusy by remember { mutableStateOf(false) }

    fun reload() {
        scope.launch {
            isLoading = true
            try {
                productRepository.fetchGodowns(activeCompany?.id).getOrNull()?.let { list ->
                    godowns = list
                    if (srcId == null && list.isNotEmpty()) {
                        srcId = (list.firstOrNull { it.isDefault } ?: list.first()).id
                    }
                    if (dstId == null && list.size > 1) {
                        dstId = list.firstOrNull { it.id != srcId }?.id
                    }
                }
                transferHistory = productRepository.fetchGodownTransferHistory(activeCompany?.id).getOrNull().orEmpty()
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(Unit) { reload() }

    LaunchedEffect(showTransferForm, srcId) {
        val currentSrc = srcId
        if (showTransferForm && currentSrc != null) {
            sourceGodownStock = productRepository.fetchGodownStock(currentSrc, activeCompany?.id).getOrNull().orEmpty()
        } else {
            sourceGodownStock = emptyList()
        }
    }

    com.digitalchopda.shared.core.designsystem.ChopdaModalDialog(
        onDismissRequest = onDismiss,
        title = selectedGodown?.name ?: "Multi-Godown & Transfers",
        subtitle = if (selectedGodown != null) "Stock breakdown in ${selectedGodown!!.name}" else "Warehouses, branches & inter-godown transfers",
        icon = Icons.Default.Inventory2,
        iconTint = BrandPrimaryBlue,
        isBottomSheet = true,
        buttons = {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (selectedGodown != null) {
                    com.digitalchopda.shared.core.designsystem.ChopdaModalSecondaryButton(
                        text = "All Godowns",
                        onClick = {
                            selectedGodown = null
                            editingStockItem = null
                            stockSearch = ""
                        },
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    com.digitalchopda.shared.core.designsystem.ChopdaModalSecondaryButton(
                        text = if (showCreateForm) "Cancel" else "+ Godown",
                        onClick = {
                            showTransferForm = false
                            if (!showCreateForm) {
                                editingGodownId = null
                                newName = ""; newCode = ""; newCity = ""; newPincode = ""
                                newManager = ""; newPhone = ""; newIsDefault = false
                            }
                            showCreateForm = !showCreateForm
                        },
                        modifier = Modifier.weight(1f)
                    )
                    if (godowns.size >= 2) {
                        com.digitalchopda.shared.core.designsystem.ChopdaModalPrimaryButton(
                            text = if (showTransferForm) "Close" else "Transfer",
                            onClick = {
                                showCreateForm = false
                                showTransferForm = !showTransferForm
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (!isMultiGodownEnabled) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BrandAccentSoft.copy(alpha = 0.45f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BrandPrimaryBlue.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Multi-Godown per-bill selection is OFF in Settings. Bills silently route stock through your Primary Depot. Turn it on in Settings → Invoice Settings.",
                        color = DarkNavy,
                        fontSize = 11.5.sp,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            if (isLoading) {
                Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = BrandPrimaryBlue)
                }
            } else if (selectedGodown != null) {
                OutlinedTextField(
                    value = stockSearch,
                    onValueChange = { stockSearch = it },
                    label = { Text("Filter SKU / Product") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                editingStockItem?.let { editRow ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = BrandAccentSoft.copy(alpha = 0.4f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BrandPrimaryBlue.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Set Stock: ${editRow.productName}", fontWeight = FontWeight.Bold, color = DarkNavy, fontSize = 12.5.sp)
                            OutlinedTextField(
                                value = editStockQtyStr,
                                onValueChange = { editStockQtyStr = it.filter { ch -> ch.isDigit() || ch == '.' || ch == '-' } },
                                label = { Text("Exact Quantity (${editRow.unit})") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                com.digitalchopda.shared.core.designsystem.ChopdaModalSecondaryButton(
                                    text = "Cancel",
                                    onClick = { editingStockItem = null },
                                    modifier = Modifier.weight(1f)
                                )
                                com.digitalchopda.shared.core.designsystem.ChopdaModalPrimaryButton(
                                    text = "Apply",
                                    enabled = !isBusy && editStockQtyStr.toDoubleOrNull() != null,
                                    isLoading = isBusy,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        val q = editStockQtyStr.toDoubleOrNull() ?: return@ChopdaModalPrimaryButton
                                        isBusy = true
                                        scope.launch {
                                            try {
                                                val r = productRepository.setGodownStock(
                                                    godownId = selectedGodown!!.id,
                                                    productId = editRow.productId,
                                                    quantity = q,
                                                    batchId = editRow.batchId,
                                                    reason = "Mobile godown physical count"
                                                )
                                                if (r.isSuccess) {
                                                    editingStockItem = null
                                                    godownStock = productRepository.fetchGodownStock(selectedGodown!!.id, activeCompany?.id).getOrNull().orEmpty()
                                                } else {
                                                    container.feedbackDriver.showToast(
                                                        com.digitalchopda.shared.util.humanizeUserError(r.exceptionOrNull()?.message, "Could not update stock. Please try again."),
                                                        isError = true
                                                    )
                                                }
                                            } finally {
                                                isBusy = false
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
                val visibleStock = godownStock.filter {
                    val q = stockSearch.trim()
                    q.isBlank() || it.productName.contains(q, ignoreCase = true) || (it.sku ?: "").contains(q, ignoreCase = true)
                }
                if (visibleStock.isEmpty()) {
                    Text("No stock recorded in this godown yet.", color = TextMuted, fontSize = 13.sp)
                } else {
                    visibleStock.forEach { st ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(ElevatedSlate)
                                .clickable {
                                    editingStockItem = st
                                    editStockQtyStr = if (st.quantity % 1.0 == 0.0) st.quantity.toInt().toString() else st.quantity.toString()
                                }
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(st.productName, fontWeight = FontWeight.Bold, color = DarkNavy, fontSize = 13.5.sp)
                                Text(
                                    listOfNotNull(st.sku?.let { "SKU: $it" }, st.batchNumber?.let { "Batch: $it" }, "Tap to set qty").joinToString(" • "),
                                    color = TextMuted,
                                    fontSize = 11.sp
                                )
                            }
                            Text("${com.digitalchopda.shared.domain.model.formatQuantity(st.quantity)} ${st.unit}", fontWeight = FontWeight.ExtraBold, color = BrandPrimaryBlue, fontSize = 14.sp)
                        }
                    }
                }
            } else {
                if (showCreateForm) {
                    Text(
                        if (editingGodownId != null) "Edit Godown" else "Add New Godown",
                        fontWeight = FontWeight.Bold,
                        color = DarkNavy,
                        fontSize = 13.5.sp
                    )
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("Godown Name *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = newCode,
                            onValueChange = { newCode = it },
                            label = { Text("Code") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        OutlinedTextField(
                            value = newCity,
                            onValueChange = { newCity = it },
                            label = { Text("City") },
                            singleLine = true,
                            modifier = Modifier.weight(1.3f),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = newManager,
                            onValueChange = { newManager = it },
                            label = { Text("Manager") },
                            singleLine = true,
                            modifier = Modifier.weight(1.2f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        OutlinedTextField(
                            value = newPhone,
                            onValueChange = { newPhone = it },
                            label = { Text("Phone") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = newPincode,
                            onValueChange = { newPincode = it.filter { ch -> ch.isDigit() }.take(6) },
                            label = { Text("Pincode") },
                            singleLine = true,
                            modifier = Modifier.weight(0.9f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        OutlinedTextField(
                            value = newAddress,
                            onValueChange = { newAddress = it },
                            label = { Text("Address") },
                            singleLine = true,
                            modifier = Modifier.weight(1.6f),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { newIsDefault = !newIsDefault }.padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Set as Primary Default Godown", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = DarkNavy)
                        Switch(checked = newIsDefault, onCheckedChange = { newIsDefault = it })
                    }
                    Button(
                        onClick = {
                            if (isExpired) {
                                onOpenSubscriptionModal()
                                return@Button
                            }
                            if (newName.isBlank()) return@Button
                            isBusy = true
                            scope.launch {
                                try {
                                    val res = if (editingGodownId != null) {
                                        productRepository.updateGodown(
                                            godownId = editingGodownId!!,
                                            name = newName,
                                            city = newCity,
                                            isDefault = newIsDefault,
                                            code = newCode,
                                            address = newAddress,
                                            pincode = newPincode,
                                            managerName = newManager,
                                            phone = newPhone
                                        )
                                    } else {
                                        productRepository.createGodown(
                                            name = newName,
                                            city = newCity,
                                            isDefault = newIsDefault,
                                            code = newCode,
                                            address = newAddress,
                                            pincode = newPincode,
                                            managerName = newManager,
                                            phone = newPhone
                                        )
                                    }
                                    if (res.isSuccess) {
                                        editingGodownId = null
                                        newName = ""; newCode = ""; newCity = ""; newAddress = ""; newPincode = ""
                                        newManager = ""; newPhone = ""; newIsDefault = false
                                        showCreateForm = false
                                        reload()
                                    } else {
                                        val msg = res.exceptionOrNull()?.message ?: "Failed"
                                        container.feedbackDriver.showToast(msg, isError = true)
                                        if (msg.contains("Starter", ignoreCase = true) || msg.contains("Growth Pro", ignoreCase = true) || msg.contains("upgrade", ignoreCase = true) || msg.contains("expired", ignoreCase = true)) {
                                            onOpenSubscriptionModal()
                                        }
                                    }
                                } finally {
                                    isBusy = false
                                }
                            }
                        },
                        enabled = !isBusy && newName.isNotBlank(),
                        modifier = Modifier.fillMaxWidth().height(44.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text(if (isBusy) "Saving..." else if (editingGodownId != null) "Update Godown" else "Save Godown", fontWeight = FontWeight.Bold) }
                }

                if (showTransferForm && godowns.size >= 2) {
                    Text("From Godown", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontWeight = FontWeight.Bold))
                    androidx.compose.foundation.lazy.LazyRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(godowns, key = { "src-${it.id}" }) { g ->
                            val sel = srcId == g.id
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (sel) BrandPrimaryBlue else ElevatedSlate)
                                    .clickable { srcId = g.id }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) { Text(g.name, color = if (sel) Color.White else DarkNavy, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                        }
                    }
                    Text("To Godown", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontWeight = FontWeight.Bold))
                    androidx.compose.foundation.lazy.LazyRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(godowns, key = { "dst-${it.id}" }) { g ->
                            val sel = dstId == g.id
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (sel) EmeraldJama else ElevatedSlate)
                                    .clickable { dstId = g.id }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) { Text(g.name, color = if (sel) Color.White else DarkNavy, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                        }
                    }
                    OutlinedTextField(
                        value = transferProductSearch,
                        onValueChange = { transferProductSearch = it },
                        placeholder = { Text("Search SKU / product to transfer...", fontSize = 12.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    val filteredTransferProducts = remember(products, transferProductSearch) {
                        val q = transferProductSearch.trim()
                        if (q.isBlank()) products
                        else products.filter {
                            it.name.contains(q, ignoreCase = true) ||
                                it.hsnCode.orEmpty().contains(q, ignoreCase = true) ||
                                it.barcode.orEmpty().contains(q, ignoreCase = true)
                        }
                    }
                    val productsByIdMap = remember(products) { products.associateBy { it.id } }
                    val stockTotalsByProductId = remember(sourceGodownStock) {
                        sourceGodownStock.groupBy { it.productId }.mapValues { (_, list) -> list.sumOf { it.quantity } }
                    }
                    transferItems.forEachIndexed { idx, (rowProdId, rowQty) ->
                        val availInSrc = rowProdId?.let { localPId ->
                            val targetSrv = productsByIdMap[localPId]?.serverProductId
                            val byLocal = stockTotalsByProductId[localPId] ?: 0.0
                            val bySrv = if (targetSrv != null && targetSrv != localPId) (stockTotalsByProductId[targetSrv] ?: 0.0) else 0.0
                            byLocal + bySrv
                        }
                        Text("Item #${idx + 1}${if (availInSrc != null) " (Src Avail: ${com.digitalchopda.shared.domain.model.formatQuantity(availInSrc)})" else ""}", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontWeight = FontWeight.Bold))
                        androidx.compose.foundation.lazy.LazyRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(filteredTransferProducts, key = { "prd-$idx-${it.id}" }) { prod ->
                                val sel = rowProdId == prod.id
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (sel) BrandPrimaryBlue else ElevatedSlate)
                                        .clickable {
                                            transferItems = transferItems.toMutableList().also { it[idx] = prod.id to rowQty }
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) { Text(prod.name, color = if (sel) Color.White else DarkNavy, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                            }
                        }
                        OutlinedTextField(
                            value = rowQty,
                            onValueChange = { v ->
                                val clean = v.filter { ch -> ch.isDigit() || ch == '.' }
                                transferItems = transferItems.toMutableList().also { it[idx] = rowProdId to clean }
                            },
                            label = { Text("Quantity #${idx + 1} *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                    Text(
                        text = "+ Add Another SKU to Transfer",
                        color = BrandPrimaryBlue,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.clickable { transferItems = transferItems + (null to "") }.padding(vertical = 2.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = transferVehicle,
                            onValueChange = { transferVehicle = it },
                            label = { Text("Vehicle #") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        OutlinedTextField(
                            value = transferNotes,
                            onValueChange = { transferNotes = it },
                            label = { Text("Notes") },
                            singleLine = true,
                            modifier = Modifier.weight(1.3f),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                    val validRows = transferItems.mapNotNull { (pId, qStr) ->
                        val q = qStr.toDoubleOrNull()
                        if (pId != null && q != null && q > 0.0) pId to q else null
                    }
                    Button(
                        onClick = {
                            if (isExpired) {
                                onOpenSubscriptionModal()
                                return@Button
                            }
                            val sId = srcId ?: return@Button
                            val dId = dstId ?: return@Button
                            isBusy = true
                            scope.launch {
                                try {
                                    val res = productRepository.transferGodownItems(
                                        sourceGodownId = sId,
                                        destinationGodownId = dId,
                                        items = validRows,
                                        notes = transferNotes,
                                        vehicleNumber = transferVehicle
                                    )
                                    if (res.isSuccess) {
                                        transferItems = listOf(null to "")
                                        transferVehicle = ""
                                        transferNotes = ""
                                        showTransferForm = false
                                        container.feedbackDriver.showToast("✓ Stock transferred")
                                        reload()
                                    } else {
                                        val rawMsg = res.exceptionOrNull()?.message
                                        val msg = com.digitalchopda.shared.util.humanizeUserError(rawMsg, "Could not transfer stock. Please try again.")
                                        container.feedbackDriver.showToast(msg, isError = true)
                                        if (rawMsg?.contains("Starter", ignoreCase = true) == true || rawMsg?.contains("Growth Pro", ignoreCase = true) == true || rawMsg?.contains("upgrade", ignoreCase = true) == true || rawMsg?.contains("expired", ignoreCase = true) == true) {
                                            onOpenSubscriptionModal()
                                        }
                                    }
                                } finally {
                                    isBusy = false
                                }
                            }
                        },
                        enabled = !isBusy && validRows.isNotEmpty() && validRows.size == transferItems.size && srcId != dstId,
                        modifier = Modifier.fillMaxWidth().height(44.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text(if (isBusy) "Transferring..." else "Confirm Transfer (${validRows.size})", fontWeight = FontWeight.Bold) }
                }

                if (godowns.isEmpty()) {
                    Text("No godowns created yet. Tap '+ Godown' to add your main warehouse or branch.", color = TextMuted, fontSize = 13.sp)
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Warehouses (${godowns.size})", fontWeight = FontWeight.Bold, color = DarkNavy, fontSize = 13.sp)
                        Text(
                            text = "↻ Reconcile Stock",
                            color = BrandPrimaryBlue,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            modifier = Modifier.clickable(enabled = !isBusy) {
                                isBusy = true
                                scope.launch {
                                    try {
                                        val r = productRepository.reconcileGodownDrift()
                                        container.feedbackDriver.showToast(
                                            if (r.isSuccess) "✓ Stock reconciled"
                                            else com.digitalchopda.shared.util.humanizeUserError(r.exceptionOrNull()?.message, "Could not reconcile stock. Please try again."),
                                            isError = r.isFailure
                                        )
                                        reload()
                                    } finally {
                                        isBusy = false
                                    }
                                }
                            }
                        )
                    }
                    godowns.forEach { g ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    selectedGodown = g
                                    scope.launch {
                                        godownStock = productRepository.fetchGodownStock(g.id, activeCompany?.id).getOrNull() ?: emptyList()
                                    }
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = ElevatedSlate,
                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderStrokeDark)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (g.isDefault) "${g.name} ★ Primary" else g.name,
                                            fontWeight = FontWeight.Bold,
                                            color = DarkNavy,
                                            fontSize = 14.sp
                                        )
                                        Text(
                                            text = listOfNotNull(
                                                g.city,
                                                "${g.distinctProducts} SKUs • ${g.totalStockQuantity.toInt()} units",
                                                if (g.costValuation > 0.0) "₹${g.costValuation.toInt()}" else null
                                            ).joinToString(" • "),
                                            color = TextMuted,
                                            fontSize = 11.5.sp
                                        )
                                    }
                                    Text("Inspect ›", color = BrandPrimaryBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                    Text(
                                        text = "Edit",
                                        color = BrandPrimaryBlue,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.clickable {
                                            editingGodownId = g.id
                                            newName = g.name
                                            newCode = g.code.orEmpty()
                                            newCity = g.city.orEmpty()
                                            newAddress = g.address.orEmpty()
                                            newPincode = g.pincode.orEmpty()
                                            newManager = g.managerName.orEmpty()
                                            newPhone = g.phone.orEmpty()
                                            newIsDefault = g.isDefault
                                            showTransferForm = false
                                            showCreateForm = true
                                        }
                                    )
                                    if (!g.isDefault) {
                                        Text(
                                            text = "Set Primary",
                                            color = EmeraldJama,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.clickable {
                                                scope.launch {
                                                    val r = productRepository.updateGodown(g.id, g.name, g.city, isDefault = true, code = g.code)
                                                    if (r.isSuccess) reload()
                                                    else container.feedbackDriver.showToast(
                                                        com.digitalchopda.shared.util.humanizeUserError(r.exceptionOrNull()?.message, "Could not update warehouse."),
                                                        isError = true
                                                    )
                                                }
                                            }
                                        )
                                        Text(
                                            text = "Delete",
                                            color = RubyUdhar,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.clickable {
                                                scope.launch {
                                                    val r = productRepository.deleteGodown(g.id)
                                                    if (r.isSuccess) reload()
                                                    else container.feedbackDriver.showToast(
                                                        com.digitalchopda.shared.util.humanizeUserError(r.exceptionOrNull()?.message, "Cannot delete warehouse."),
                                                        isError = true
                                                    )
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (transferHistory.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Recent Stock Transfers (${transferHistory.size})", fontWeight = FontWeight.Bold, color = DarkNavy, fontSize = 13.sp)
                        transferHistory.take(8).forEach { tx ->
                            val fromG = tx.sourceGodownName ?: "Src"
                            val toG = tx.destinationGodownName ?: "Dst"
                            val isCancelled = tx.status.equals("cancelled", ignoreCase = true)
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "${tx.transferNumber}: $fromG → $toG",
                                        color = if (isCancelled) TextSubtle else DarkNavy,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.5.sp
                                    )
                                    Text(
                                        "${tx.itemCount} SKU(s) • ${tx.totalQuantity.toInt()} qty • ${tx.status}",
                                        color = TextMuted,
                                        fontSize = 10.5.sp
                                    )
                                }
                                if (!isCancelled) {
                                    Text(
                                        text = "Reverse",
                                        color = RubyUdhar,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.clickable {
                                            scope.launch {
                                                val r = productRepository.cancelGodownTransfer(tx.id)
                                                if (r.isSuccess) {
                                                    container.feedbackDriver.showToast("✓ Transfer reversed")
                                                    reload()
                                                } else {
                                                    container.feedbackDriver.showToast(
                                                        com.digitalchopda.shared.util.humanizeUserError(r.exceptionOrNull()?.message, "Could not reverse transfer."),
                                                        isError = true
                                                    )
                                                }
                                            }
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
}
