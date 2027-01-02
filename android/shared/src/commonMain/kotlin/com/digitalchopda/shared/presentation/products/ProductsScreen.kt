package com.digitalchopda.shared.presentation.products

import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import com.digitalchopda.shared.resources.Res
import com.digitalchopda.shared.resources.illus_empty_products
import com.digitalchopda.shared.resources.illus_empty_search
import org.jetbrains.compose.resources.painterResource
import com.digitalchopda.shared.LocalChopdaContainer
import com.digitalchopda.shared.PlatformBackHandler
import com.digitalchopda.shared.platformLog
import com.digitalchopda.shared.network.InstantNetworkSyncMonitor
import kotlinx.serialization.json.JsonElement
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Warehouse
import androidx.compose.material.icons.filled.Warning
import com.digitalchopda.shared.core.designsystem.WarningAmber
import com.digitalchopda.shared.core.designsystem.WhatsAppGreen
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.distinctUntilChanged
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.digitalchopda.shared.core.designsystem.BorderStrokeLight
import com.digitalchopda.shared.core.designsystem.BrandAccentSoft
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueBorder
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk
import com.digitalchopda.shared.core.designsystem.ChopdaBorder
import com.digitalchopda.shared.core.designsystem.ChopdaBorderSubtle
import com.digitalchopda.shared.core.designsystem.ChopdaCanvas
import com.digitalchopda.shared.core.designsystem.ChopdaCard
import com.digitalchopda.shared.core.designsystem.ChopdaCircleBackButton
import com.digitalchopda.shared.core.designsystem.ChopdaFilterOption
import com.digitalchopda.shared.core.designsystem.ChopdaFilterSection
import com.digitalchopda.shared.core.designsystem.ChopdaFilterSheet
import com.digitalchopda.shared.core.designsystem.ChopdaFilterTriggerButton
import com.digitalchopda.shared.core.designsystem.ChopdaModalDialog
import com.digitalchopda.shared.core.designsystem.ChopdaSurface
import com.digitalchopda.shared.core.designsystem.ChopdaSurfaceVariant
import com.digitalchopda.shared.core.designsystem.ChopdaUnifiedSearchFilterBar
import com.digitalchopda.shared.core.designsystem.FONT_FEATURE_TABULAR_NUMBERS
import androidx.compose.material.icons.filled.DocumentScanner
import com.digitalchopda.shared.core.designsystem.DangerRed
import com.digitalchopda.shared.core.designsystem.DarkNavy
import com.digitalchopda.shared.core.designsystem.DeepObsidianCanvas
import com.digitalchopda.shared.core.designsystem.ElevatedSlate
import com.digitalchopda.shared.core.designsystem.EmeraldJama
import com.digitalchopda.shared.core.designsystem.EmeraldJamaBg
import com.digitalchopda.shared.core.designsystem.EmeraldJamaInk
import com.digitalchopda.shared.core.designsystem.ImperialGold
import com.digitalchopda.shared.core.designsystem.MidnightCardSurface
import com.digitalchopda.shared.core.designsystem.RubyUdhar
import com.digitalchopda.shared.core.designsystem.RubyUdharBg
import com.digitalchopda.shared.core.designsystem.RubyUdharInk
import com.digitalchopda.shared.core.designsystem.StatusPill
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextSubtle
import com.digitalchopda.shared.core.designsystem.TextWhite
import com.digitalchopda.shared.core.designsystem.WarningAmberBg
import com.digitalchopda.shared.core.designsystem.WarningAmberInk
import com.digitalchopda.shared.core.designsystem.bouncyClick
import com.digitalchopda.shared.core.localization.LocalAppStrings
import com.digitalchopda.shared.data.repository.CompanyRepository
import com.digitalchopda.shared.data.repository.ProductRepository
import com.digitalchopda.shared.domain.model.Company
import com.digitalchopda.shared.domain.model.Product
import com.digitalchopda.shared.util.CurrencyFormatter
import kotlinx.coroutines.launch

/**
 * One-shot navigation handoff so Billing Hub / Dashboard deep-links can jump
 * straight into a filtered Products list view or open the Add Product modal.
 */
object ProductsNavHandoff {
    private var pendingFilter: String? = null
    private var pendingOpenAdd: Boolean = false
    fun set(filter: String? = null, openAdd: Boolean = false) { pendingFilter = filter; pendingOpenAdd = openAdd }
    fun consume(): Pair<String?, Boolean> {
        val result = pendingFilter to pendingOpenAdd
        pendingFilter = null
        pendingOpenAdd = false
        return result
    }
}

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
    onNavigateToPdfViewer: (filePath: String, invoiceId: Long, customerName: String, customerPhone: String, invoiceNumber: String, docType: String, serverOrderId: Long) -> Unit = { _, _, _, _, _, _, _ -> },
    onOpenSubscriptionModal: () -> Unit = {},
    onNavigateToScanCatalog: () -> Unit = {}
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

    val products by remember(activeCompanyId) { productRepository.getProducts(activeCompanyId) }.collectAsStateWithLifecycle(initialValue = emptyList())
    // Direct list-first navigation: 0 = All Products (default), 1 = Low Stock, 2 = Out of Stock, 3 = Services, 4 = Categories, -1 = Catalog Hub & Valuation
    var selectedSection by rememberSaveable { mutableIntStateOf(0) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var debouncedQuery by remember { mutableStateOf("") }
    LaunchedEffect(searchQuery) {
        kotlinx.coroutines.delay(150L)
        debouncedQuery = searchQuery
    }
    var selectedGstFilter by remember { mutableStateOf<Double?>(null) } // null = All
    var stockFilter by rememberSaveable { mutableStateOf("ALL") } // "ALL", "LOW_STOCK", "OUT_OF_STOCK"
    var itemTypeFilter by rememberSaveable { mutableStateOf("ALL") } // "ALL", "product", "service"
    var categories by remember { mutableStateOf<List<com.digitalchopda.shared.network.ApiProductCategoryDto>>(emptyList()) }
    var selectedCategoryId by rememberSaveable { mutableStateOf<Long?>(null) }

    var showFilterSheet by remember { mutableStateOf(false) }
    var draftStockFilter by remember { mutableStateOf("ALL") }
    var draftItemTypeFilter by remember { mutableStateOf("ALL") }
    var draftGstFilter by remember { mutableStateOf("") }
    var draftCategoryFilter by remember { mutableStateOf("ALL") }
    var returnToCategories by rememberSaveable { mutableStateOf(false) }
    var categoriesFromHub by rememberSaveable { mutableStateOf(false) }
    var showOverflowMenu by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val (handoffFilter, handoffOpenAdd) = ProductsNavHandoff.consume()
        when (handoffFilter?.uppercase()) {
            "ALL" -> {
                selectedSection = 0
                stockFilter = "ALL"
                itemTypeFilter = "ALL"
                selectedCategoryId = null
                selectedGstFilter = null
                returnToCategories = false
            }
            "LOW" -> {
                selectedSection = 1
                stockFilter = "LOW_STOCK"
                itemTypeFilter = "product"
                selectedCategoryId = null
                selectedGstFilter = null
                returnToCategories = false
            }
            "OUT" -> {
                selectedSection = 2
                stockFilter = "OUT_OF_STOCK"
                itemTypeFilter = "product"
                selectedCategoryId = null
                selectedGstFilter = null
                returnToCategories = false
            }
            "SERVICES" -> {
                selectedSection = 3
                stockFilter = "ALL"
                itemTypeFilter = "service"
                selectedCategoryId = null
                selectedGstFilter = null
                returnToCategories = false
            }
        }
        if (handoffOpenAdd) {
            if (activeCompanyFlowVal?.isExpired == true) {
                onOpenSubscriptionModal()
            } else {
                showAddDialog = true
            }
        }

        val stkHint = com.digitalchopda.shared.presentation.voice.VoiceShortcutHandoff.consume("adjust_stock")
        if (stkHint != null) {
            if (!stkHint.itemName.isNullOrBlank()) searchQuery = stkHint.itemName
            val delta = stkHint.quantityDelta?.toInt() ?: 0
            container.feedbackDriver.showToast(
                "Adjust Stock: ${if (delta >= 0) "+" else ""}$delta ${stkHint.unit ?: "PCS"} ${stkHint.itemName ?: ""}"
            )
        }
    }

    PlatformBackHandler(enabled = selectedSection == -1 || selectedSection == 4 || (returnToCategories && selectedSection == 0)) {
        when {
            returnToCategories && selectedSection == 0 -> {
                returnToCategories = false
                selectedCategoryId = null
                searchQuery = ""
                selectedSection = 4
            }
            selectedSection == 4 -> {
                selectedSection = if (categoriesFromHub) -1 else 0
                categoriesFromHub = false
            }
            selectedSection == -1 -> {
                selectedSection = 0
            }
        }
    }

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

    fun currentItemTypeParam(): String? = when (itemTypeFilter) {
        "product" -> "product"
        "service" -> "service"
        else -> null
    }

    LaunchedEffect(activeCompanyId, debouncedQuery, selectedCategoryId, selectedGstFilter, stockFilter, itemTypeFilter, productsRefreshTick) {
        if (activeCompanyId <= 0L) return@LaunchedEffect
        productsPageNum = 1
        productsHasMore = true
        productsResetToken++
        isLoadingProductsPage = true
        try {
            val res = productRepository.fetchProductsPage(
                companyId = activeCompanyId,
                categoryId = selectedCategoryId,
                itemType = currentItemTypeParam(),
                query = debouncedQuery.ifBlank { null },
                gstRate = selectedGstFilter,
                stockFilter = currentStockFilterParam(),
                page = 1,
                limit = 50
            )
            res.onSuccess { pageItems ->
                remoteProductsPage = pageItems
                productsPageNum = 2
                productsHasMore = productRepository.lastProductsPageHasMore ?: (pageItems.size >= 50)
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
                    itemType = currentItemTypeParam(),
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
                    productsHasMore = productRepository.lastProductsPageHasMore ?: (pageItems.size >= 50)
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

    LaunchedEffect(activeCompanyId, productsRefreshTick) {
        if (activeCompanyId > 0L) {
            productRepository.fetchCategories().getOrNull()?.let { categories = it }
        }
    }

    var productToEdit by remember { mutableStateOf<Product?>(null) }
    var productToDelete by remember { mutableStateOf<Product?>(null) }
    var productToAdjustStock by remember { mutableStateOf<Product?>(null) }
    var showBarcodeScanner by remember { mutableStateOf(false) }
    var showGodownsDialog by remember { mutableStateOf(false) }
    var showGodownPlanLock by remember { mutableStateOf(false) }
    var showNearExpiryDialog by remember { mutableStateOf(false) }
    var nearExpiryBatches by remember { mutableStateOf<List<com.digitalchopda.shared.network.ApiProductBatchDto>>(emptyList()) }
    var isLoadingNearExpiry by remember { mutableStateOf(false) }
    var showReorderSheet by remember { mutableStateOf(false) }
    var reorderSuggestions by remember { mutableStateOf<List<kotlinx.serialization.json.JsonObject>>(emptyList()) }
    var isLoadingReorder by remember { mutableStateOf(false) }

    val filteredProducts = remember(products, debouncedQuery, selectedGstFilter, stockFilter, itemTypeFilter, selectedCategoryId) {
        products.filter { p ->
            val isService = p.itemType.equals("service", ignoreCase = true)
            val matchesSearch = debouncedQuery.isBlank() ||
                    p.name.contains(debouncedQuery, ignoreCase = true) ||
                    (p.hsnCode?.contains(debouncedQuery, ignoreCase = true) == true) ||
                    (p.sku?.contains(debouncedQuery, ignoreCase = true) == true) ||
                    (p.barcode?.contains(debouncedQuery, ignoreCase = true) == true) ||
                    (p.categoryName?.contains(debouncedQuery, ignoreCase = true) == true)
            val matchesGst = selectedGstFilter == null || p.gstRate == selectedGstFilter
            val matchesCategory = selectedCategoryId == null || p.categoryId == selectedCategoryId
            val matchesType = when (itemTypeFilter) {
                "product" -> !isService
                "service" -> isService
                else -> true
            }
            val matchesStock = when (stockFilter) {
                "LOW_STOCK" -> !isService && p.minStockAlert > 0.0 && p.stockQuantity > 0.0 && p.stockQuantity <= p.minStockAlert
                "OUT_OF_STOCK" -> !isService && p.stockQuantity <= 0.0
                else -> true
            }
            matchesSearch && matchesGst && matchesCategory && matchesType && matchesStock
        }
    }

    val displayProducts = remember(hasRemoteLoadedOnce, remoteProductsPage, filteredProducts) {
        if (hasRemoteLoadedOnce) {
            val remoteServerIds = remoteProductsPage.mapNotNull { it.serverProductId }.toSet()
            val remoteNames = remoteProductsPage.map { it.name.trim().lowercase() }.toSet()
            val localOnly = filteredProducts.filter { local ->
                (local.serverProductId == null || local.serverProductId <= 0L) &&
                    local.serverProductId !in remoteServerIds &&
                    local.name.trim().lowercase() !in remoteNames
            }
            localOnly + remoteProductsPage
        } else {
            filteredProducts
        }
    }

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

    // Dual Valuation & Exact Tenant-Wide KPI Counts (server summary first, local cache fallback offline)
    val stockProducts = remember(products) { products.filter { !it.itemType.equals("service", ignoreCase = true) } }
    val pricedProducts = remember(stockProducts) { stockProducts.filter { it.defaultPrice > 0.0 } }
    val localRetailValuation = remember(stockProducts) { stockProducts.sumOf { it.stockQuantity * it.defaultPrice } }
    val localCostValuation = remember(stockProducts) { stockProducts.sumOf { it.stockQuantity * it.purchasePrice } }
    val localPricedCostValuation = remember(pricedProducts) { pricedProducts.sumOf { it.stockQuantity * it.purchasePrice } }
    val localStockUnits = remember(stockProducts) { stockProducts.sumOf { it.stockQuantity } }
    val localLowStockCount = remember(stockProducts) { stockProducts.count { it.minStockAlert > 0.0 && it.stockQuantity > 0.0 && it.stockQuantity <= it.minStockAlert } }
    val localOutOfStockCount = remember(stockProducts) { stockProducts.count { it.stockQuantity <= 0.0 } }
    val localServiceCount = remember(products) { products.count { it.itemType.equals("service", ignoreCase = true) } }

    val totalCatalogCount = serverProductsSummary?.totalProducts ?: products.size
    val totalRetailValuation = serverProductsSummary?.totalRetailValuation ?: localRetailValuation
    val totalCostValuation = serverProductsSummary?.totalCostValuation ?: localCostValuation
    val pricedCostValuation = serverProductsSummary?.pricedCostValuation ?: localPricedCostValuation
    val totalStockUnits = serverProductsSummary?.totalStockUnits ?: localStockUnits
    val lowStockCount = serverProductsSummary?.lowStockCount ?: localLowStockCount
    val outOfStockCount = serverProductsSummary?.outOfStockCount ?: localOutOfStockCount
    val serviceCount = serverProductsSummary?.serviceCount ?: localServiceCount
    val hasPricedStock = serverProductsSummary?.hasPricedStock ?: pricedProducts.isNotEmpty()
    val potentialMargin = serverProductsSummary?.potentialMargin ?: if (hasPricedStock) (totalRetailValuation - pricedCostValuation) else 0.0
    var showQuickAddCategory by remember { mutableStateOf(false) }
    var quickCategoryName by remember { mutableStateOf("") }

    fun exportCatalogPdf() {
        scope.launch {
            val res = productRepository.downloadCatalogPdf(
                q = debouncedQuery.ifBlank { null },
                categoryId = selectedCategoryId,
                gstRate = selectedGstFilter,
                itemType = currentItemTypeParam(),
                stockStatus = currentStockFilterParam()
            )
            res.fold(
                onSuccess = { pdfPath ->
                    onNavigateToPdfViewer(
                        pdfPath,
                        0L,
                        activeCompany.firmName.ifBlank { "Product Catalog" },
                        activeCompany.phone,
                        "${activeCompany.firmName.ifBlank { "DigitalChopda" }} Product Catalog",
                        "catalog",
                        0L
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

    fun openNearExpirySheet() {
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

    val activeFilterCount = remember(stockFilter, itemTypeFilter, selectedGstFilter, selectedCategoryId) {
        listOf(
            stockFilter != "ALL",
            itemTypeFilter != "ALL",
            selectedGstFilter != null,
            selectedCategoryId != null
        ).count { it }
    }

    val selectedCategoryName = remember(categories, selectedCategoryId) {
        selectedCategoryId?.let { id -> categories.find { it.id == id }?.name }
    }

    fun openFilterSheet() {
        draftStockFilter = stockFilter
        draftItemTypeFilter = itemTypeFilter
        draftGstFilter = selectedGstFilter?.toInt()?.toString() ?: ""
        draftCategoryFilter = selectedCategoryId?.toString() ?: "ALL"
        showFilterSheet = true
    }

    fun openReorderSuggestions() {
        showReorderSheet = true
        isLoadingReorder = true
        scope.launch {
            try {
                val body = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                    runCatching { container.apiService.getLowStockSuggestions().body() }.getOrNull()
                }
                val arr = body?.get("suggestions") as? kotlinx.serialization.json.JsonArray
                reorderSuggestions = arr?.mapNotNull { it as? kotlinx.serialization.json.JsonObject }.orEmpty()
            } finally {
                isLoadingReorder = false
            }
        }
    }

    fun openGodownsManager() {
        when {
            activeCompany.isExpired -> onOpenSubscriptionModal()
            com.digitalchopda.shared.core.designsystem.PlanFeatureGate.isStarterPlan(activeCompany.plan, activeCompany.isExpired) -> showGodownPlanLock = true
            else -> showGodownsDialog = true
        }
    }

    Scaffold(
        containerColor = ChopdaCanvas,
        contentWindowInsets = com.digitalchopda.shared.core.designsystem.ChopdaLayoutTokens.nestedTabScaffoldInsets(),
        topBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (selectedSection < 0) {
                    TopAppBar(
                        navigationIcon = {
                            Box(modifier = Modifier.padding(start = 12.dp, end = 6.dp)) {
                                ChopdaCircleBackButton(
                                    size = 36.dp,
                                    contentDescription = "Back to Products List",
                                    onClick = { selectedSection = 0 }
                                )
                            }
                        },
                        title = {
                            Column {
                                Text(
                                    text = "Catalog Hub & Value",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = DarkNavy,
                                        fontSize = 17.sp
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${activeCompany.firmName.ifBlank { "DigitalChopda" }} • ${CurrencyFormatter.formatIndianCount(totalCatalogCount)} items",
                                    style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 11.5.sp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        },
                        actions = {
                            Row(
                                modifier = Modifier
                                    .padding(end = 4.dp)
                                    .clip(CircleShape)
                                    .background(BentoBlueTint)
                                    .border(1.dp, BrandPrimaryBlueBorder, CircleShape)
                                    .clickable {
                                        if (activeCompany.isExpired) onOpenSubscriptionModal()
                                        else onNavigateToScanCatalog()
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DocumentScanner,
                                    contentDescription = "Scan Catalog PDF",
                                    tint = BrandPrimaryBlue,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Scan PDF",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BrandPrimaryBlueInk
                                )
                            }
                            IconButton(onClick = { triggerSync() }) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Sync Products",
                                    tint = if (isSyncing || isSyncingOutbox) BrandPrimaryBlue else TextMuted,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(
                                onClick = { showBarcodeScanner = true },
                                modifier = Modifier
                                    .padding(end = 6.dp)
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(BrandAccentSoft)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.QrCodeScanner,
                                    contentDescription = "Scan Product Barcode",
                                    tint = BrandPrimaryBlue,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = ChopdaSurface)
                    )
                } else {
                    val sectionTitle = when {
                        selectedSection == 4 -> "Categories"
                        selectedCategoryName != null -> selectedCategoryName
                        stockFilter == "LOW_STOCK" -> "Low Stock Alerts"
                        stockFilter == "OUT_OF_STOCK" -> "Out of Stock"
                        itemTypeFilter == "service" -> "Services"
                        else -> "Products"
                    }
                    val isFilteredView = searchQuery.isNotBlank() ||
                        stockFilter != "ALL" ||
                        itemTypeFilter != "ALL" ||
                        selectedCategoryName != null ||
                        selectedGstFilter != null
                    val serverFilterTotal = when {
                        stockFilter == "LOW_STOCK" -> lowStockCount
                        stockFilter == "OUT_OF_STOCK" -> outOfStockCount
                        itemTypeFilter == "service" -> serviceCount
                        else -> totalCatalogCount
                    }
                    val visibleCount = if (isFilteredView) displayProducts.size else totalCatalogCount
                    val formattedVisibleCount = CurrencyFormatter.formatIndianCount(visibleCount)
                    val formattedServerFilterTotal = CurrencyFormatter.formatIndianCount(serverFilterTotal)
                    val sectionSubtitle = when (selectedSection) {
                        4 -> "${activeCompany.firmName.ifBlank { "DigitalChopda" }} • ${categories.size} ${if (categories.size == 1) "group" else "groups"}"
                        else -> {
                            val countText = if (isFilteredView && selectedCategoryName == null && selectedGstFilter == null && searchQuery.isBlank() && visibleCount < serverFilterTotal) {
                                "Showing $formattedVisibleCount of $formattedServerFilterTotal"
                            } else {
                                "$formattedVisibleCount ${if (visibleCount == 1) "item" else "items"}"
                            }
                            "${activeCompany.firmName.ifBlank { "DigitalChopda" }} • $countText"
                        }
                    }
                    TopAppBar(
                        title = {
                            Column {
                                Text(
                                    text = sectionTitle,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = DarkNavy,
                                        fontSize = 17.sp
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = sectionSubtitle,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = TextSubtle,
                                        fontSize = 11.5.sp,
                                        fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        },
                        navigationIcon = {
                            Box(modifier = Modifier.padding(start = 12.dp, end = 6.dp)) {
                                ChopdaCircleBackButton(
                                    size = 36.dp,
                                    contentDescription = if (selectedSection == 4) "Back to Products" else strings.backLabel,
                                    onClick = {
                                        when {
                                            returnToCategories && selectedSection == 0 -> {
                                                returnToCategories = false
                                                selectedCategoryId = null
                                                searchQuery = ""
                                                selectedSection = 4
                                            }
                                            selectedSection == 4 -> {
                                                selectedSection = if (categoriesFromHub) -1 else 0
                                                categoriesFromHub = false
                                            }
                                            else -> onNavigateBack()
                                        }
                                    }
                                )
                            }
                        },
                        actions = {
                            if (selectedSection == 4) {
                                Text(
                                    text = "+ New",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = BrandPrimaryBlueInk,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    ),
                                    modifier = Modifier
                                        .padding(end = 12.dp)
                                        .clip(CircleShape)
                                        .background(BrandAccentSoft)
                                        .border(1.dp, BrandPrimaryBlueBorder, CircleShape)
                                        .clickable { showQuickAddCategory = true }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            } else {
                                if (stockFilter == "LOW_STOCK") {
                                    Text(
                                        text = "Reorder",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = BrandPrimaryBlueInk,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.5.sp
                                        ),
                                        modifier = Modifier
                                            .padding(end = 6.dp)
                                            .clip(CircleShape)
                                            .background(BrandAccentSoft)
                                            .border(1.dp, BrandPrimaryBlueBorder, CircleShape)
                                            .clickable { openReorderSuggestions() }
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { showBarcodeScanner = true },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(BrandAccentSoft)
                                        .border(1.dp, BrandPrimaryBlueBorder, CircleShape)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.QrCodeScanner,
                                        contentDescription = "Scan Product Barcode",
                                        tint = BrandPrimaryBlueInk,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Box {
                                    IconButton(onClick = { showOverflowMenu = true }) {
                                        Icon(
                                            imageVector = Icons.Default.MoreVert,
                                            contentDescription = "More catalog tools",
                                            tint = DarkNavy
                                        )
                                    }
                                    DropdownMenu(
                                        expanded = showOverflowMenu,
                                        onDismissRequest = { showOverflowMenu = false },
                                        containerColor = ChopdaSurface
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text("Catalog Hub & Valuation", color = DarkNavy) },
                                            leadingIcon = {
                                                Icon(Icons.Default.Inventory2, contentDescription = null, tint = BrandPrimaryBlueInk)
                                            },
                                            onClick = {
                                                showOverflowMenu = false
                                                selectedSection = -1
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Categories (${categories.size})", color = DarkNavy) },
                                            leadingIcon = {
                                                Icon(Icons.Default.LocalOffer, contentDescription = null, tint = EmeraldJamaInk)
                                            },
                                            onClick = {
                                                showOverflowMenu = false
                                                categoriesFromHub = false
                                                selectedSection = 4
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Scan Catalog PDF", color = DarkNavy) },
                                            leadingIcon = {
                                                Icon(Icons.Default.DocumentScanner, contentDescription = null, tint = BrandPrimaryBlueInk)
                                            },
                                            onClick = {
                                                showOverflowMenu = false
                                                if (activeCompany.isExpired) onOpenSubscriptionModal()
                                                else onNavigateToScanCatalog()
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Godowns & Transfers", color = DarkNavy) },
                                            leadingIcon = {
                                                Icon(Icons.Default.Warehouse, contentDescription = null, tint = BrandPrimaryBlueInk)
                                            },
                                            onClick = {
                                                showOverflowMenu = false
                                                openGodownsManager()
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Near-Expiry Batches", color = DarkNavy) },
                                            leadingIcon = {
                                                Icon(Icons.Default.Schedule, contentDescription = null, tint = WarningAmberInk)
                                            },
                                            onClick = {
                                                showOverflowMenu = false
                                                openNearExpirySheet()
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Export Catalog PDF", color = DarkNavy) },
                                            leadingIcon = {
                                                Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = BrandPrimaryBlueInk)
                                            },
                                            onClick = {
                                                showOverflowMenu = false
                                                exportCatalogPdf()
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Reorder Suggestions", color = DarkNavy) },
                                            leadingIcon = {
                                                Icon(Icons.Default.Warning, contentDescription = null, tint = WarningAmberInk)
                                            },
                                            onClick = {
                                                showOverflowMenu = false
                                                openReorderSuggestions()
                                            }
                                        )
                                        HorizontalDivider(color = ChopdaBorderSubtle, thickness = 1.dp)
                                        DropdownMenuItem(
                                            text = { Text("Sync Now", color = DarkNavy) },
                                            leadingIcon = {
                                                Icon(Icons.Default.Refresh, contentDescription = null, tint = if (isSyncing || isSyncingOutbox) BrandPrimaryBlue else TextMuted)
                                            },
                                            onClick = {
                                                showOverflowMenu = false
                                                triggerSync()
                                            }
                                        )
                                    }
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = ChopdaSurface)
                    )
                }
                HorizontalDivider(color = ChopdaBorderSubtle, thickness = 0.8.dp)
            }
        },
        floatingActionButton = {
            if (selectedSection in 0..3 && displayProducts.isNotEmpty()) {
                FloatingActionButton(
                    onClick = {
                        if (activeCompany.isExpired) {
                            onOpenSubscriptionModal()
                        } else {
                            showAddDialog = true
                        }
                    },
                    containerColor = BrandPrimaryBlue,
                    contentColor = Color.White,
                    shape = CircleShape,
                    modifier = Modifier
                        .size(56.dp)
                        .semantics {
                            contentDescription = if (itemTypeFilter == "service") "Add Service" else "Add Product"
                        }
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
    ) { paddingValues ->
        PullToRefreshBox(
            isRefreshing = isSyncing,
            onRefresh = { triggerSync() },
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (selectedSection) {
                // ─── STYLE 2: BILLING-STYLE CATALOG HUB MENU ───
                -1 -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Compact 2-Column Valuation Summary Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        returnToCategories = false
                                        stockFilter = "ALL"
                                        itemTypeFilter = "ALL"
                                        selectedCategoryId = null
                                        selectedGstFilter = null
                                        selectedSection = 0
                                    },
                                shape = RoundedCornerShape(12.dp),
                                color = MidnightCardSurface,
                                border = androidx.compose.foundation.BorderStroke(1.dp, BorderStrokeDark)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "RETAIL VALUE",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.5.sp,
                                            letterSpacing = 0.5.sp,
                                            color = TextMuted
                                        )
                                    )
                                    Text(
                                        text = CurrencyFormatter.formatCompactINR(totalRetailValuation),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 18.sp,
                                            color = BrandPrimaryBlue
                                        ),
                                        maxLines = 1
                                    )
                                    Text(
                                        text = "${CurrencyFormatter.formatIndianCount(totalStockUnits.toInt())} units total",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.5.sp,
                                            color = TextSubtle
                                        ),
                                        maxLines = 1
                                    )
                                }
                            }

                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                color = MidnightCardSurface,
                                border = androidx.compose.foundation.BorderStroke(1.dp, BorderStrokeDark)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "COST VALUE",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.5.sp,
                                            letterSpacing = 0.5.sp,
                                            color = TextMuted
                                        )
                                    )
                                    Text(
                                        text = CurrencyFormatter.formatCompactINR(totalCostValuation),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 18.sp,
                                            color = DarkNavy
                                        ),
                                        maxLines = 1
                                    )
                                    val marginText = if (!hasPricedStock) {
                                        "Set Selling Price"
                                    } else {
                                        "Margin ${CurrencyFormatter.formatCompactINR(potentialMargin)}"
                                    }
                                    val marginColor = when {
                                        !hasPricedStock -> WarningAmber
                                        potentialMargin >= 0.0 -> EmeraldJama
                                        else -> DangerRed
                                    }
                                    Text(
                                        text = marginText,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = marginColor
                                        ),
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        // Group 1: Catalog & stock
                        CatalogHubSectionHeader(title = "Catalog & stock", countLabel = "5 views")
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = MidnightCardSurface,
                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderStrokeDark)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                CatalogHubRow(
                                    icon = Icons.Default.Inventory2,
                                    iconBg = BrandAccentSoft,
                                    iconTint = BrandPrimaryBlueInk,
                                    title = "All Products",
                                    subtitle = "${CurrencyFormatter.formatIndianCount(totalCatalogCount)} catalog items",
                                    valueText = "${CurrencyFormatter.formatIndianCount(totalStockUnits.toInt())} pcs",
                                    valueColor = DarkNavy,
                                    actionPillLabel = "Add",
                                    onActionPillClick = {
                                        if (activeCompany.isExpired) onOpenSubscriptionModal() else showAddDialog = true
                                    },
                                    onClick = {
                                        returnToCategories = false
                                        stockFilter = "ALL"
                                        itemTypeFilter = "ALL"
                                        selectedCategoryId = null
                                        selectedGstFilter = null
                                        selectedSection = 0
                                    }
                                )
                                HorizontalDivider(color = BorderStrokeLight, thickness = 1.dp)
                                CatalogHubRow(
                                    icon = Icons.Default.Warning,
                                    iconBg = WarningAmberBg,
                                    iconTint = WarningAmberInk,
                                    title = "Low Stock Alerts",
                                    subtitle = "Below minimum qty",
                                    valueText = "${CurrencyFormatter.formatIndianCount(lowStockCount)} items",
                                    valueColor = if (lowStockCount > 0) WarningAmberInk else TextMuted,
                                    onClick = {
                                        returnToCategories = false
                                        stockFilter = "LOW_STOCK"
                                        itemTypeFilter = "product"
                                        selectedCategoryId = null
                                        selectedGstFilter = null
                                        selectedSection = 1
                                    }
                                )
                                HorizontalDivider(color = BorderStrokeLight, thickness = 1.dp)
                                CatalogHubRow(
                                    icon = Icons.Default.ShoppingBag,
                                    iconBg = RubyUdharBg,
                                    iconTint = RubyUdharInk,
                                    title = "Out of Stock",
                                    subtitle = "Needs restock now",
                                    valueText = "${CurrencyFormatter.formatIndianCount(outOfStockCount)} items",
                                    valueColor = if (outOfStockCount > 0) RubyUdharInk else TextMuted,
                                    onClick = {
                                        returnToCategories = false
                                        stockFilter = "OUT_OF_STOCK"
                                        itemTypeFilter = "product"
                                        selectedCategoryId = null
                                        selectedGstFilter = null
                                        selectedSection = 2
                                    }
                                )
                                HorizontalDivider(color = BorderStrokeLight, thickness = 1.dp)
                                CatalogHubRow(
                                    icon = Icons.Default.Build,
                                    iconBg = BrandAccentSoft,
                                    iconTint = BrandPrimaryBlueInk,
                                    title = "Services",
                                    subtitle = "Non-stock billing items",
                                    valueText = "${CurrencyFormatter.formatIndianCount(serviceCount)} items",
                                    valueColor = DarkNavy,
                                    onClick = {
                                        returnToCategories = false
                                        stockFilter = "ALL"
                                        itemTypeFilter = "service"
                                        selectedCategoryId = null
                                        selectedGstFilter = null
                                        selectedSection = 3
                                    }
                                )
                                HorizontalDivider(color = BorderStrokeLight, thickness = 1.dp)
                                CatalogHubRow(
                                    icon = Icons.Default.LocalOffer,
                                    iconBg = EmeraldJamaBg,
                                    iconTint = EmeraldJamaInk,
                                    title = "Categories",
                                    subtitle = "Product groups",
                                    valueText = "${categories.size} groups",
                                    valueColor = DarkNavy,
                                    actionPillLabel = "New",
                                    onActionPillClick = { showQuickAddCategory = true },
                                    onClick = {
                                        returnToCategories = false
                                        categoriesFromHub = true
                                        selectedSection = 4
                                    }
                                )
                            }
                        }

                        // Group 2: Warehouse & tools
                        CatalogHubSectionHeader(title = "Warehouse & tools", countLabel = "3 tools")
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = MidnightCardSurface,
                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderStrokeDark)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                CatalogHubRow(
                                    icon = Icons.Default.Warehouse,
                                    iconBg = BrandAccentSoft,
                                    iconTint = BrandPrimaryBlueInk,
                                    title = "Godowns & Transfers",
                                    subtitle = "Multi-warehouse stock",
                                    valueText = "",
                                    valueColor = DarkNavy,
                                    onClick = { openGodownsManager() }
                                )
                                HorizontalDivider(color = BorderStrokeLight, thickness = 1.dp)
                                CatalogHubRow(
                                    icon = Icons.Default.Schedule,
                                    iconBg = WarningAmberBg,
                                    iconTint = WarningAmberInk,
                                    title = "Near-Expiry Batches",
                                    subtitle = "Track expiring stock",
                                    valueText = "",
                                    valueColor = WarningAmberInk,
                                    onClick = { openNearExpirySheet() }
                                )
                                HorizontalDivider(color = BorderStrokeLight, thickness = 1.dp)
                                CatalogHubRow(
                                    icon = Icons.Default.PictureAsPdf,
                                    iconBg = BrandAccentSoft,
                                    iconTint = BrandPrimaryBlueInk,
                                    title = "Catalog PDF",
                                    subtitle = "Export A4 price list",
                                    valueText = "",
                                    valueColor = DarkNavy,
                                    actionPillLabel = "Share",
                                    onActionPillClick = { exportCatalogPdf() },
                                    onClick = { exportCatalogPdf() }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }

                // ─── CATEGORIES DIRECTORY VIEW ───
                4 -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (categories.isEmpty()) {
                            ChopdaCard(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                                cornerRadius = 16.dp,
                                borderColor = BorderStrokeDark,
                                backgroundColor = MidnightCardSurface
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocalOffer,
                                        contentDescription = null,
                                        tint = TextSubtle,
                                        modifier = Modifier.size(42.dp)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "No categories yet",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = DarkNavy)
                                    )
                                    Text(
                                        text = "Group products to filter and find items faster.",
                                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted),
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Button(
                                        onClick = { showQuickAddCategory = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text("+ Create Category", color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        } else {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = MidnightCardSurface,
                                border = androidx.compose.foundation.BorderStroke(1.dp, BorderStrokeDark)
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    categories.forEachIndexed { idx, cat ->
                                        if (idx > 0) {
                                            HorizontalDivider(color = BorderStrokeLight, thickness = 1.dp)
                                        }
                                        CatalogHubRow(
                                            icon = Icons.Default.LocalOffer,
                                            iconBg = EmeraldJamaBg,
                                            iconTint = EmeraldJamaInk,
                                            title = cat.name,
                                            subtitle = "Tap to view items",
                                            valueText = "${cat.productCount} items",
                                            valueColor = DarkNavy,
                                            onClick = {
                                                selectedCategoryId = cat.id
                                                stockFilter = "ALL"
                                                itemTypeFilter = "ALL"
                                                selectedGstFilter = null
                                                returnToCategories = true
                                                selectedSection = 0
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // ─── CLEAN SPACIOUS PRODUCT LIST VIEW (DEFAULT) ───
                else -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 14.dp,
                            end = 14.dp,
                            top = 12.dp,
                            bottom = 104.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Top 3 Pastel KPI Stat Tiles (SpeakBill-inspired, DC Royal Blue & Semantic Tints)
                        item(key = "prod_kpi_strip") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ProductKpiStatTile(
                                    label = "Total Products",
                                    count = totalCatalogCount,
                                    icon = Icons.Default.Inventory2,
                                    tintBg = BentoBlueTint,
                                    accentCircle = BentoBlueCircle,
                                    accentInk = BentoBlueInk,
                                    borderColor = BrandPrimaryBlueBorder,
                                    selected = stockFilter == "ALL" && itemTypeFilter == "ALL",
                                    onClick = {
                                        returnToCategories = false
                                        selectedCategoryId = null
                                        selectedGstFilter = null
                                        stockFilter = "ALL"
                                        itemTypeFilter = "ALL"
                                        selectedSection = 0
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                ProductKpiStatTile(
                                    label = "Low Stock",
                                    count = lowStockCount,
                                    icon = Icons.Default.Warning,
                                    tintBg = BentoAmberTint,
                                    accentCircle = BentoAmberCircle,
                                    accentInk = BentoAmberInk,
                                    borderColor = BentoAmberCircle,
                                    selected = stockFilter == "LOW_STOCK",
                                    onClick = {
                                        returnToCategories = false
                                        stockFilter = "LOW_STOCK"
                                        itemTypeFilter = "product"
                                        selectedSection = 1
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                ProductKpiStatTile(
                                    label = "Out of Stock",
                                    count = outOfStockCount,
                                    icon = Icons.Default.ShoppingBag,
                                    tintBg = BentoRoseTint,
                                    accentCircle = BentoRoseCircle,
                                    accentInk = BentoRoseInk,
                                    borderColor = BentoRoseCircle,
                                    selected = stockFilter == "OUT_OF_STOCK",
                                    onClick = {
                                        returnToCategories = false
                                        stockFilter = "OUT_OF_STOCK"
                                        itemTypeFilter = "product"
                                        selectedSection = 2
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Unified Search & Filter Bar
                        item(key = "prod_search") {
                            ChopdaUnifiedSearchFilterBar(
                                query = searchQuery,
                                onQueryChange = { searchQuery = it },
                                placeholder = strings.searchProductsPlaceholder,
                                activeFilterCount = activeFilterCount,
                                onFilterClick = { openFilterSheet() }
                            )
                        }

                        // Single Compact Filter Row + Categories + ChopdaFilterTriggerButton
                        item(key = "prod_filter_bar") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                LazyRow(
                                    modifier = Modifier.weight(1f),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    val quickChips = listOf(
                                        "chip_all" to Triple("All", stockFilter == "ALL" && itemTypeFilter == "ALL" && selectedCategoryId == null) {
                                            stockFilter = "ALL"
                                            itemTypeFilter = "ALL"
                                            selectedCategoryId = null
                                            selectedSection = 0
                                        },
                                        "chip_low" to Triple("Low Stock", stockFilter == "LOW_STOCK") {
                                            stockFilter = "LOW_STOCK"
                                            itemTypeFilter = "product"
                                            selectedSection = 1
                                        },
                                        "chip_out" to Triple("Out", stockFilter == "OUT_OF_STOCK") {
                                            stockFilter = "OUT_OF_STOCK"
                                            itemTypeFilter = "product"
                                            selectedSection = 2
                                        },
                                        "chip_services" to Triple("Services", itemTypeFilter == "service") {
                                            stockFilter = "ALL"
                                            itemTypeFilter = "service"
                                            selectedSection = 3
                                        },
                                        "chip_categories" to Triple(selectedCategoryName ?: "Categories", selectedCategoryId != null) {
                                            categoriesFromHub = false
                                            selectedSection = 4
                                        }
                                    )
                                    items(quickChips, key = { it.first }) { (_, chip) ->
                                        val (label, isSelected, onTap) = chip
                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(if (isSelected) BrandAccentSoft else ChopdaSurface)
                                                .border(
                                                    1.dp,
                                                    if (isSelected) BrandPrimaryBlue else ChopdaBorder,
                                                    CircleShape
                                                )
                                                .clickable { onTap() }
                                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isSelected) BrandPrimaryBlueInk else TextMuted,
                                                    fontSize = 11.5.sp
                                                ),
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                                ChopdaFilterTriggerButton(
                                    activeCount = activeFilterCount,
                                    onClick = { openFilterSheet() }
                                )
                            }
                        }

                        // Active Filter Pills (shown only when secondary filters are applied)
                        if (selectedGstFilter != null || selectedCategoryId != null) {
                            item(key = "prod_active_filters") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    selectedGstFilter?.let { rate ->
                                        CatalogActiveFilterPill(
                                            label = "GST ${rate.toInt()}%",
                                            onClear = { selectedGstFilter = null }
                                        )
                                    }
                                    selectedCategoryName?.let { cName ->
                                        CatalogActiveFilterPill(
                                            label = cName,
                                            onClear = { selectedCategoryId = null }
                                        )
                                    }
                                }
                            }
                        }

                        // Empty state
                        if (displayProducts.isEmpty() && !isLoadingProductsPage) {
                            item(key = "prod_empty") {
                                ChopdaCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 24.dp),
                                    cornerRadius = 16.dp,
                                    borderColor = ChopdaBorder,
                                    backgroundColor = ChopdaSurface
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(28.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Image(
                                            painter = painterResource(
                                                if (activeFilterCount > 0 || searchQuery.isNotBlank()) Res.drawable.illus_empty_search
                                                else Res.drawable.illus_empty_products
                                            ),
                                            contentDescription = null,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.size(84.dp)
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(
                                            text = if (activeFilterCount > 0 || searchQuery.isNotBlank()) {
                                                "No items match your current filter."
                                            } else {
                                                strings.noProductsText
                                            },
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                color = TextMuted,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 13.sp
                                            ),
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(modifier = Modifier.height(14.dp))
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
                                            shape = CircleShape
                                        ) {
                                            Text(strings.addProductBtn, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }

                        // Spacious 2-Row Product Cards
                        items(
                            items = displayProducts,
                            key = { p -> p.serverProductId?.takeIf { it > 0L }?.let { "s_$it" } ?: "l_${p.id}" }
                        ) { product ->
                            ProductListCard(
                                product = product,
                                onCardClick = {
                                    scope.launch {
                                        val targetId = productRepository.ensureProductCachedInRoom(activeCompanyId, product)
                                        onNavigateToProductDetail(targetId)
                                    }
                                },
                                onAdjustStockClick = {
                                    if (activeCompany.isExpired) {
                                        onOpenSubscriptionModal()
                                    } else {
                                        scope.launch {
                                            val targetId = productRepository.ensureProductCachedInRoom(activeCompanyId, product)
                                            productToAdjustStock = product.copy(id = targetId)
                                        }
                                    }
                                }
                            )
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
        }
    }

    // Filter Sheet (reuses global ChopdaFilterSheet from BillingHubScreen)
    if (showFilterSheet) {
        val filterSections = buildList {
            add(
                ChopdaFilterSection(
                    id = "stock",
                    title = "Stock Status",
                    options = listOf(
                        ChopdaFilterOption("ALL", "All Items"),
                        ChopdaFilterOption("LOW_STOCK", "Low Stock", CurrencyFormatter.formatIndianCount(lowStockCount)),
                        ChopdaFilterOption("OUT_OF_STOCK", "Out of Stock", CurrencyFormatter.formatIndianCount(outOfStockCount))
                    ),
                    selectedKey = draftStockFilter,
                    onSelect = { draftStockFilter = it }
                )
            )
            add(
                ChopdaFilterSection(
                    id = "type",
                    title = "Item Type",
                    options = listOf(
                        ChopdaFilterOption("ALL", "All"),
                        ChopdaFilterOption("product", "Products"),
                        ChopdaFilterOption("service", "Services", CurrencyFormatter.formatIndianCount(serviceCount))
                    ),
                    selectedKey = draftItemTypeFilter,
                    onSelect = { draftItemTypeFilter = it }
                )
            )
            add(
                ChopdaFilterSection(
                    id = "gst",
                    title = "GST Rate Slab",
                    options = listOf(
                        ChopdaFilterOption("", "All Slabs"),
                        ChopdaFilterOption("0", "0% GST"),
                        ChopdaFilterOption("5", "5% GST"),
                        ChopdaFilterOption("12", "12% GST"),
                        ChopdaFilterOption("18", "18% GST"),
                        ChopdaFilterOption("28", "28% GST")
                    ),
                    selectedKey = draftGstFilter,
                    onSelect = { draftGstFilter = it }
                )
            )
            if (categories.isNotEmpty()) {
                add(
                    ChopdaFilterSection(
                        id = "category",
                        title = "Category",
                        options = listOf(ChopdaFilterOption("ALL", "All Categories")) + categories.map { c ->
                            ChopdaFilterOption(c.id.toString(), c.name, c.productCount.toString())
                        },
                        selectedKey = draftCategoryFilter,
                        onSelect = { draftCategoryFilter = it }
                    )
                )
            }
        }
        ChopdaFilterSheet(
            title = "Filter Catalog",
            activeSummaryCount = listOf(
                draftStockFilter != "ALL",
                draftItemTypeFilter != "ALL",
                draftGstFilter.isNotBlank(),
                draftCategoryFilter != "ALL"
            ).count { it },
            sections = filterSections,
            onResetAll = {
                draftStockFilter = "ALL"
                draftItemTypeFilter = "ALL"
                draftGstFilter = ""
                draftCategoryFilter = "ALL"
            },
            onApply = {
                stockFilter = draftStockFilter
                itemTypeFilter = draftItemTypeFilter
                selectedGstFilter = draftGstFilter.toDoubleOrNull()
                selectedCategoryId = draftCategoryFilter.takeIf { it != "ALL" }?.toLongOrNull()
                showFilterSheet = false
            },
            onDismiss = { showFilterSheet = false }
        )
    }

    // Quick Add Category Modal
    if (showQuickAddCategory) {
        ChopdaModalDialog(
            onDismissRequest = {
                showQuickAddCategory = false
                quickCategoryName = ""
            },
            title = "New Category",
            subtitle = "Organize products into groups",
            icon = Icons.Default.LocalOffer,
            iconTint = BrandPrimaryBlue,
            widthFraction = 0.92f,
            maxHeightFraction = 0.40f,
            scrollable = false,
            buttons = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            showQuickAddCategory = false
                            quickCategoryName = ""
                        },
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderStrokeDark)
                    ) {
                        Text("CANCEL", color = TextMuted, fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick = {
                            val trimmed = quickCategoryName.trim()
                            if (trimmed.isNotEmpty()) {
                                scope.launch {
                                    val res = productRepository.createCategory(trimmed)
                                    res.getOrNull()?.let { created ->
                                        categories = (categories + created).distinctBy { it.id }
                                        container.feedbackDriver.showToast("Category \"$trimmed\" created")
                                    } ?: container.feedbackDriver.showToast(
                                        res.exceptionOrNull()?.message ?: "Failed to create category",
                                        isError = true
                                    )
                                    quickCategoryName = ""
                                    showQuickAddCategory = false
                                }
                            }
                        },
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue)
                    ) {
                        Text("CREATE", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        ) {
            OutlinedTextField(
                value = quickCategoryName,
                onValueChange = { quickCategoryName = it },
                placeholder = { Text("e.g., Groceries, Electronics...", fontSize = 13.sp) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BrandPrimaryBlue,
                    unfocusedBorderColor = BorderStrokeDark
                )
            )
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
                                val res = productRepository.deleteProduct(prod.id)
                                res.onSuccess {
                                    container.feedbackDriver.showToast("Product deleted")
                                    productToDelete = null
                                    productsRefreshTick++
                                }.onFailure { err ->
                                    container.feedbackDriver.showToast(
                                        com.digitalchopda.shared.util.humanizeUserError(err.message, "Cannot delete product."),
                                        isError = true
                                    )
                                }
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
            onAdjusted = {
                productToAdjustStock = null
                productsRefreshTick++
            }
        )
    }

    if (showBarcodeScanner) {
        com.digitalchopda.shared.presentation.billing.BarcodeScannerDialog(
            onDismiss = { showBarcodeScanner = false },
            onBarcodeScanned = { scannedCode ->
                showBarcodeScanner = false
                scope.launch {
                    val res = productRepository.fetchProductByBarcode(activeCompanyId, scannedCode)
                    if (selectedSection !in 0..3) {
                        selectedSection = 0
                    }
                    if (res.isSuccess && res.getOrNull() != null) {
                        val found = res.getOrNull()!!
                        searchQuery = found.name
                    } else {
                        searchQuery = scannedCode
                        container.feedbackDriver.showToast(
                            com.digitalchopda.shared.util.humanizeUserError(res.exceptionOrNull()?.message, "No product found for $scannedCode"),
                            isError = true
                        )
                    }
                }
            }
        )
    }

    if (showReorderSheet) {
        ChopdaModalDialog(
            onDismissRequest = { showReorderSheet = false },
            title = "Reorder Suggestions",
            subtitle = "Recommended PO quantities for low-stock items",
            icon = Icons.Default.Inventory2,
            iconTint = BrandPrimaryBlue,
            isBottomSheet = true
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (isLoadingReorder) {
                    Text("Calculating reorder suggestions...", color = TextMuted, fontSize = 13.sp)
                } else if (reorderSuggestions.isEmpty()) {
                    Text("No reorder suggestions right now.", color = TextMuted, fontSize = 13.sp)
                } else {
                    if (reorderSuggestions.size > 30) {
                        Text(
                            text = "Showing top 30 of ${reorderSuggestions.size} suggestions",
                            color = TextMuted,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    reorderSuggestions.take(30).forEach { obj ->
                        val itemName = (obj["name"] as? kotlinx.serialization.json.JsonPrimitive)?.content ?: "Item"
                        val unitTxt = (obj["unit"] as? kotlinx.serialization.json.JsonPrimitive)?.content?.lowercase() ?: "pcs"
                        val curQty = (obj["stock_quantity"] as? kotlinx.serialization.json.JsonPrimitive)?.content ?: "0"
                        val reorderQty = (obj["reorder_quantity"] as? kotlinx.serialization.json.JsonPrimitive)?.content ?: "0"
                        val estCost = (obj["estimated_cost"] as? kotlinx.serialization.json.JsonPrimitive)?.content?.toDoubleOrNull() ?: 0.0
                        val suppObj = obj["preferred_supplier"] as? kotlinx.serialization.json.JsonObject
                        val suppName = (suppObj?.get("name") as? kotlinx.serialization.json.JsonPrimitive)?.content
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
                                    Text(itemName, fontWeight = FontWeight.Bold, color = DarkNavy, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    val sub = buildString {
                                        append("Stock: $curQty $unitTxt")
                                        if (!suppName.isNullOrBlank()) append(" • $suppName")
                                    }
                                    Text(sub, color = TextMuted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(horizontalAlignment = Alignment.End) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(BrandAccentSoft)
                                            .padding(horizontal = 7.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "Order $reorderQty $unitTxt",
                                            color = BrandPrimaryBlue,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp
                                        )
                                    }
                                    if (estCost > 0.0) {
                                        Text(
                                            text = CurrencyFormatter.formatCompactINR(estCost),
                                            color = DarkNavy,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 10.5.sp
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
                    if (nearExpiryBatches.size > 25) {
                        Text(
                            text = "Showing top 25 of ${nearExpiryBatches.size} near-expiry batches",
                            color = TextMuted,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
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
private fun ProductKpiStatTile(
    label: String,
    count: Int,
    icon: ImageVector,
    tintBg: Color,
    accentCircle: Color,
    accentInk: Color,
    borderColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(92.dp)
            .clip(RoundedCornerShape(16.dp))
            .bouncyClick(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = tintBg,
        border = androidx.compose.foundation.BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) accentInk.copy(alpha = 0.72f) else borderColor
        )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = accentCircle.copy(alpha = 0.65f),
                    radius = size.minDimension * 0.62f,
                    center = Offset(size.width * 0.96f, size.height * 1.06f)
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 11.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(accentCircle),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentInk,
                        modifier = Modifier.size(14.dp)
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = accentInk.copy(alpha = 0.9f)
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = CurrencyFormatter.formatIndianCount(count),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 20.sp,
                            lineHeight = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = accentInk,
                            fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

private fun cleanCatalogMeta(raw: String?): String? {
    val trimmed = raw?.trim() ?: return null
    return trimmed.takeIf { it.isNotEmpty() && it != "-" && it != "—" }
}

@Composable
private fun ProductListCard(
    product: Product,
    onCardClick: () -> Unit,
    onAdjustStockClick: () -> Unit
) {
    val isService = product.itemType.equals("service", ignoreCase = true)
    val isOutOfStock = !isService && product.stockQuantity <= 0.0
    val isLowStock = !isService && !isOutOfStock && product.minStockAlert > 0.0 && product.stockQuantity <= product.minStockAlert

    val (iconBg, iconTint) = when {
        isService -> BentoBlueTint to BrandPrimaryBlueInk
        isOutOfStock -> BentoRoseTint to BentoRoseInk
        isLowStock -> BentoAmberTint to BentoAmberInk
        else -> BentoEmeraldTint to BentoEmeraldInk
    }

    val metaLine = remember(product.sku, product.hsnCode, product.categoryName, product.unit, isService) {
        val parts = listOfNotNull(
            cleanCatalogMeta(product.sku)?.let { "SKU $it" },
            cleanCatalogMeta(product.hsnCode)?.let { "HSN $it" },
            cleanCatalogMeta(product.categoryName)
        )
        when {
            parts.isNotEmpty() -> parts.joinToString(" • ")
            isService -> "Non-stock service"
            else -> "per ${product.unit.lowercase()}"
        }
    }

    val qtyLabel = remember(product.stockQuantity, product.unit) {
        val qtyTxt = com.digitalchopda.shared.domain.model.formatQuantity(product.stockQuantity)
        val unitTxt = product.unit.lowercase()
        if (unitTxt.isNotBlank()) "$qtyTxt $unitTxt" else qtyTxt
    }

    val (stockPillText, stockPillBg, stockPillInk) = when {
        isService -> Triple("Service", BentoBlueTint, BrandPrimaryBlueInk)
        isOutOfStock -> Triple("Out of Stock", BentoRoseTint, RubyUdharInk)
        isLowStock -> Triple("Low: $qtyLabel", BentoAmberTint, WarningAmberInk)
        else -> Triple("In Stock: $qtyLabel", BentoEmeraldTint, EmeraldJamaInk)
    }

    ChopdaCard(
        modifier = Modifier
            .fillMaxWidth()
            .bouncyClick(onClick = onCardClick),
        cornerRadius = 16.dp,
        borderColor = ChopdaBorder,
        backgroundColor = ChopdaSurface,
        contentPadding = PaddingValues(14.dp)
    ) {
        // Row 1: 42.dp tinted squircle icon + Name & SKU/HSN/Category + Sale Price & GST
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isService) Icons.Default.Build else Icons.Default.Inventory2,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = DarkNavy,
                        fontSize = 14.5.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = metaLine,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = TextSubtle,
                        fontSize = 11.5.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = if (product.defaultPrice > 0.0) {
                        CurrencyFormatter.formatCurrencyExact(product.defaultPrice)
                    } else {
                        "Set Price"
                    },
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (product.defaultPrice > 0.0) DarkNavy else WarningAmberInk,
                        fontSize = if (product.defaultPrice > 0.0) 15.sp else 12.sp,
                        fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                    ),
                    maxLines = 1
                )
                if (product.defaultPrice > 0.0) {
                    Text(
                        text = "GST ${product.gstRate.toInt()}% ${if (product.isTaxIncluded) "(Incl.)" else "(Excl.)"}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (product.isTaxIncluded) EmeraldJamaInk else TextSubtle,
                            fontWeight = FontWeight.Medium,
                            fontSize = 10.5.sp,
                            fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                        ),
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = ChopdaBorderSubtle, thickness = 0.8.dp)
        Spacer(modifier = Modifier.height(9.dp))

        // Row 2: Semantic stock status pill + compact ± Adjust action pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .clip(CircleShape)
                    .background(stockPillBg)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = stockPillText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = stockPillInk,
                        fontSize = 11.sp,
                        fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (!isService) {
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .height(29.dp)
                        .clip(CircleShape)
                        .background(BrandAccentSoft)
                        .border(0.8.dp, BrandPrimaryBlueBorder, CircleShape)
                        .clickable(onClick = onAdjustStockClick)
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "± Adjust",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = BrandPrimaryBlueInk,
                            fontSize = 11.5.sp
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
private fun CatalogHubSectionHeader(
    title: String,
    countLabel: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp, vertical = 1.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 13.5.sp,
                letterSpacing = (-0.2).sp,
                color = DarkNavy
            )
        )
        Text(
            text = countLabel,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                color = TextMuted
            )
        )
    }
}

@Composable
private fun CatalogHubRow(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    valueText: String,
    valueColor: Color = DarkNavy,
    actionPillLabel: String? = null,
    onActionPillClick: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(16.dp)
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = DarkNavy
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Normal,
                    fontSize = 10.5.sp,
                    color = TextMuted
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (valueText.isNotBlank()) {
            Text(
                text = valueText,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.5.sp,
                    color = valueColor,
                    fontFeatureSettings = "tnum"
                ),
                textAlign = TextAlign.End,
                maxLines = 1
            )
        }
        if (!actionPillLabel.isNullOrBlank() && onActionPillClick != null) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(7.dp))
                    .background(BrandAccentSoft)
                    .clickable(onClick = onActionPillClick)
                    .padding(horizontal = 9.dp, vertical = 4.dp)
            ) {
                Text(
                    text = actionPillLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.5.sp,
                        color = BrandPrimaryBlue
                    )
                )
            }
        } else {
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = TextSubtle.copy(alpha = 0.65f),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun CatalogActiveFilterPill(
    label: String,
    onClear: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(BrandAccentSoft)
            .border(1.dp, BrandPrimaryBlue.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClear)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold,
                color = BrandPrimaryBlue,
                fontSize = 11.sp
            ),
            maxLines = 1
        )
        Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "Clear filter",
            tint = BrandPrimaryBlue,
            modifier = Modifier.size(12.dp)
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
                val visibleStock = remember(godownStock, stockSearch) {
                    val q = stockSearch.trim()
                    if (q.isBlank()) godownStock
                    else godownStock.filter {
                        it.productName.contains(q, ignoreCase = true) || (it.sku ?: "").contains(q, ignoreCase = true)
                    }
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
                                        var confirmDeleteThis by remember(g.id) { mutableStateOf(false) }
                                        Text(
                                            text = if (confirmDeleteThis) "Confirm?" else "Delete",
                                            color = RubyUdhar,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.clickable {
                                                if (isExpired) {
                                                    onOpenSubscriptionModal()
                                                    return@clickable
                                                }
                                                if (!confirmDeleteThis) {
                                                    confirmDeleteThis = true
                                                    return@clickable
                                                }
                                                scope.launch {
                                                    val r = productRepository.deleteGodown(g.id)
                                                    confirmDeleteThis = false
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
                                    val prettyTxStatus = tx.status.trim().replace('_', ' ').split(' ').filter { it.isNotBlank() }.joinToString(" ") { it.lowercase().replaceFirstChar { c -> c.uppercase() } }
                                    Text(
                                        "${tx.itemCount} ${if (tx.itemCount == 1) "SKU" else "SKUs"} • ${com.digitalchopda.shared.domain.model.formatQuantity(tx.totalQuantity)} qty • $prettyTxStatus",
                                        color = TextMuted,
                                        fontSize = 10.5.sp
                                    )
                                }
                                if (!isCancelled) {
                                    var confirmReverseThis by remember(tx.id) { mutableStateOf(false) }
                                    Text(
                                        text = if (confirmReverseThis) "Confirm?" else "Reverse",
                                        color = RubyUdhar,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.clickable {
                                            if (isExpired) {
                                                onOpenSubscriptionModal()
                                                return@clickable
                                            }
                                            if (!confirmReverseThis) {
                                                confirmReverseThis = true
                                                return@clickable
                                            }
                                            scope.launch {
                                                val r = productRepository.cancelGodownTransfer(tx.id)
                                                confirmReverseThis = false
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
