package com.digitalchopda.app.presentation.products

import android.widget.Toast
import com.digitalchopda.app.core.network.InstantNetworkSyncMonitor
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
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
import com.digitalchopda.app.core.designsystem.WarningAmber
import com.digitalchopda.app.core.designsystem.WhatsAppGreen
import com.digitalchopda.app.core.document.UniversalShareEngine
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
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalchopda.app.core.designsystem.BorderStrokeDark
import com.digitalchopda.app.core.designsystem.BorderStrokeLight
import com.digitalchopda.app.core.designsystem.BrandAccentSoft
import com.digitalchopda.app.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.app.core.designsystem.ChopdaCard
import com.digitalchopda.app.core.designsystem.ChopdaModalDialog
import com.digitalchopda.app.core.designsystem.DangerRed
import com.digitalchopda.app.core.designsystem.DarkNavy
import com.digitalchopda.app.core.designsystem.DeepObsidianCanvas
import com.digitalchopda.app.core.designsystem.ElevatedSlate
import com.digitalchopda.app.core.designsystem.EmeraldJama
import com.digitalchopda.app.core.designsystem.EmeraldJamaBg
import com.digitalchopda.app.core.designsystem.ImperialGold
import com.digitalchopda.app.core.designsystem.MidnightCardSurface
import com.digitalchopda.app.core.designsystem.RubyUdhar
import com.digitalchopda.app.core.designsystem.StatusPill
import com.digitalchopda.app.core.designsystem.TextMuted
import com.digitalchopda.app.core.designsystem.TextSubtle
import com.digitalchopda.app.core.designsystem.TextWhite
import com.digitalchopda.app.core.designsystem.bouncyClick
import com.digitalchopda.app.core.localization.LocalAppStrings
import com.digitalchopda.app.data.repository.CompanyRepository
import com.digitalchopda.app.data.repository.ProductRepository
import com.digitalchopda.app.domain.model.Company
import com.digitalchopda.app.domain.model.Product
import com.digitalchopda.app.util.CurrencyFormatter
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
    val context = LocalContext.current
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
        if (activeCompanyId > 0L && com.digitalchopda.app.core.network.SyncCoordinator.shouldSyncScreenEntry("products:$activeCompanyId")) {
            scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                try {
                    productRepository.syncProductsWithServer(activeCompanyId)
                } catch (e: Exception) {
                    android.util.Log.w("ProductsScreen", "Screen-entry product sync note: ${e.message}")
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

    fun triggerSync() {
        InstantNetworkSyncMonitor.triggerManualSync(context)
        scope.launch {
            isSyncing = true
            val res = productRepository.syncProductsWithServer(activeCompany.id)
            isSyncing = false
            if (res.isSuccess) {
                Toast.makeText(context, "✓ Products synced with server (${res.getOrNull()} items)", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val products by remember(activeCompanyId) { productRepository.getProducts(activeCompanyId) }.collectAsStateWithLifecycle(initialValue = emptyList())
    var searchQuery by remember { mutableStateOf("") }
    var debouncedQuery by remember { mutableStateOf("") }
    LaunchedEffect(searchQuery) {
        kotlinx.coroutines.delay(150L)
        debouncedQuery = searchQuery
    }
    var selectedGstFilter by remember { mutableStateOf<Double?>(null) } // null = All
    var stockFilter by remember { mutableStateOf("ALL") } // "ALL", "LOW_STOCK", "OUT_OF_STOCK"
    var categories by remember { mutableStateOf<List<com.digitalchopda.app.core.network.ApiProductCategoryDto>>(emptyList()) }
    var selectedCategoryId by remember { mutableStateOf<Long?>(null) }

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
    var nearExpiryBatches by remember { mutableStateOf<List<com.digitalchopda.app.core.network.ApiProductBatchDto>>(emptyList()) }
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

    val displayProducts = filteredProducts

    // Dual Valuation Metrics (Retail / Cost Parity — exclude unpriced ₹0 items from margin distortion)
    val pricedProducts = remember(products) { products.filter { it.defaultPrice > 0.0 } }
    val totalRetailValuation = remember(products) { products.sumOf { it.stockQuantity * it.defaultPrice } }
    val totalCostValuation = remember(products) { products.sumOf { it.stockQuantity * it.purchasePrice } }
    val pricedCostValuation = remember(pricedProducts) { pricedProducts.sumOf { it.stockQuantity * it.purchasePrice } }
    val totalStockUnits = remember(products) { products.sumOf { it.stockQuantity } }
    val hasPricedStock = pricedProducts.isNotEmpty()
    val potentialMargin = if (hasPricedStock) (totalRetailValuation - pricedCostValuation) else 0.0
    var showQuickAddCategory by remember { mutableStateOf(false) }
    var quickCategoryName by remember { mutableStateOf("") }

    Scaffold(
        containerColor = DeepObsidianCanvas,
        contentWindowInsets = com.digitalchopda.app.core.designsystem.ChopdaLayoutTokens.nestedTabScaffoldInsets(),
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
                                    Toast.makeText(context, "Generating Catalog PDF...", Toast.LENGTH_SHORT).show()
                                    val cacheDir = java.io.File(context.cacheDir, "pdfs").apply { mkdirs() }
                                    val res = productRepository.downloadCatalogPdf(cacheDir)
                                    res.fold(
                                        onSuccess = { file ->
                                            onNavigateToPdfViewer(
                                                file.absolutePath,
                                                0L,
                                                activeCompany.firmName.ifBlank { "Product Catalog" },
                                                activeCompany.phone,
                                                "${activeCompany.firmName.ifBlank { "DigitalChopda" }} Product Catalog"
                                            )
                                        },
                                        onFailure = { err ->
                                            Toast.makeText(context, err.message ?: "Failed to generate catalog PDF", Toast.LENGTH_LONG).show()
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
    ) { paddingValues ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(
                start = 12.dp,
                end = 12.dp,
                top = 6.dp,
                bottom = com.digitalchopda.app.core.designsystem.ChopdaLayoutTokens.FabListBottomPadding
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
                                            !hasPricedStock -> com.digitalchopda.app.core.designsystem.WarningAmberBg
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
                                            !hasPricedStock -> com.digitalchopda.app.core.designsystem.WarningAmber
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
                                        color = ImperialGold,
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
                                        com.digitalchopda.app.core.designsystem.PlanFeatureGate.isStarterPlan(activeCompany.plan, activeCompany.isExpired) -> showGodownPlanLock = true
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
                                        val api = (context.applicationContext as? com.digitalchopda.app.DigitalChopdaApplication)?.apiService
                                        nearExpiryBatches = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                            try {
                                                api?.getNearExpiryBatches()?.let { if (it.isSuccessful) it.body().orEmpty() else emptyList() } ?: emptyList()
                                            } catch (_: Exception) { emptyList() }
                                        }
                                        isLoadingNearExpiry = false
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
            if (displayProducts.isEmpty()) {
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
                key = { it.id }
            ) { product ->
                ChopdaCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .bouncyClick { onNavigateToProductDetail(product.id) },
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
                            0 -> Pair(BrandAccentSoft, com.digitalchopda.app.core.designsystem.BrandPrimaryBlueInk)
                            1 -> Pair(EmeraldJamaBg, com.digitalchopda.app.core.designsystem.EmeraldJamaInk)
                            2 -> Pair(com.digitalchopda.app.core.designsystem.WarningAmberBg, com.digitalchopda.app.core.designsystem.WarningAmberInk)
                            else -> Pair(com.digitalchopda.app.core.designsystem.AccentPurpleBg, com.digitalchopda.app.core.designsystem.AccentPurpleInk)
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
                                            color = if (product.defaultPrice > 0.0) DarkNavy else com.digitalchopda.app.core.designsystem.WarningAmber,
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
                                    text = "Item Code: #${product.id} • per ${product.unit.lowercase()}",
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
                                Toast.makeText(context, "Product added to catalog", Toast.LENGTH_SHORT).show()
                                showAddDialog = false
                            },
                            onFailure = { err ->
                                Toast.makeText(context, err.message ?: "Failed to add product", Toast.LENGTH_LONG).show()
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
                                Toast.makeText(context, "Product updated", Toast.LENGTH_SHORT).show()
                                productToEdit = null
                            },
                            onFailure = { err ->
                                Toast.makeText(context, err.message ?: "Failed to update product", Toast.LENGTH_LONG).show()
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
                                Toast.makeText(context, "Product deleted", Toast.LENGTH_SHORT).show()
                                productToDelete = null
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
        com.digitalchopda.app.presentation.billing.BarcodeScannerDialog(
            onDismiss = { showBarcodeScanner = false },
            onBarcodeScanned = { scannedCode ->
                showBarcodeScanner = false
                scope.launch {
                    val res = productRepository.fetchProductByBarcode(activeCompanyId, scannedCode)
                    if (res.isSuccess && res.getOrNull() != null) {
                        val found = res.getOrNull()!!
                        searchQuery = found.name
                        Toast.makeText(context, "✓ Found ${found.name} (${found.stockQuantity} ${found.unit})", Toast.LENGTH_SHORT).show()
                    } else {
                        searchQuery = scannedCode
                        Toast.makeText(context, res.exceptionOrNull()?.message ?: "No product found for $scannedCode", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )
    }

    if (showNearExpiryDialog) {
        com.digitalchopda.app.core.designsystem.ChopdaModalDialog(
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
                                    Text(b.batchNumber, fontWeight = FontWeight.Bold, color = DarkNavy, fontSize = 13.sp)
                                    Text("Qty: ${b.currentQuantity}", color = TextMuted, fontSize = 11.5.sp)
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
        com.digitalchopda.app.core.designsystem.PlanFeatureLockedDialog(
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
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var godowns by remember { mutableStateOf<List<com.digitalchopda.app.core.network.ApiGodownDto>>(emptyList()) }
    var transferHistory by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }
    var selectedGodown by remember { mutableStateOf<com.digitalchopda.app.core.network.ApiGodownDto?>(null) }
    var godownStock by remember { mutableStateOf<List<com.digitalchopda.app.core.network.ApiGodownStockItemDto>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var showCreateForm by remember { mutableStateOf(false) }
    var showTransferForm by remember { mutableStateOf(false) }

    var newName by remember { mutableStateOf("") }
    var newCity by remember { mutableStateOf("") }

    var srcId by remember { mutableStateOf<Long?>(null) }
    var dstId by remember { mutableStateOf<Long?>(null) }
    var transferProdId by remember { mutableStateOf<Long?>(null) }
    var transferQty by remember { mutableStateOf("") }
    var isBusy by remember { mutableStateOf(false) }

    fun reload() {
        scope.launch {
            isLoading = true
            productRepository.fetchGodowns().getOrNull()?.let { list ->
                godowns = list
                if (srcId == null && list.isNotEmpty()) srcId = list.first().id
                if (dstId == null && list.size > 1) dstId = list[1].id
            }
            val api = (context.applicationContext as? com.digitalchopda.app.DigitalChopdaApplication)?.apiService
            transferHistory = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                try {
                    api?.getGodownTransferHistory()?.let { if (it.isSuccessful) it.body().orEmpty() else emptyList() } ?: emptyList()
                } catch (_: Exception) { emptyList() }
            }
            isLoading = false
        }
    }

    LaunchedEffect(Unit) { reload() }

    com.digitalchopda.app.core.designsystem.ChopdaModalDialog(
        onDismissRequest = onDismiss,
        title = selectedGodown?.name ?: "Multi-Godown & Transfers",
        subtitle = if (selectedGodown != null) "Stock breakdown in ${selectedGodown!!.name}" else "Warehouses, branches & inter-godown transfers",
        icon = Icons.Default.Inventory2,
        iconTint = BrandPrimaryBlue,
        isBottomSheet = true,
        buttons = {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (selectedGodown != null) {
                    OutlinedButton(
                        onClick = { selectedGodown = null },
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("All Godowns", fontWeight = FontWeight.Bold) }
                } else {
                    OutlinedButton(
                        onClick = {
                            showTransferForm = false
                            showCreateForm = !showCreateForm
                        },
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text(if (showCreateForm) "Cancel" else "+ Godown", fontWeight = FontWeight.Bold) }
                    if (godowns.size >= 2) {
                        Button(
                            onClick = {
                                showCreateForm = false
                                showTransferForm = !showTransferForm
                            },
                            modifier = Modifier.weight(1f).height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue, contentColor = Color.White)
                        ) { Text(if (showTransferForm) "Close" else "Transfer Stock", fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (isLoading) {
                Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = BrandPrimaryBlue)
                }
            } else if (selectedGodown != null) {
                if (godownStock.isEmpty()) {
                    Text("No stock recorded in this godown yet.", color = TextMuted, fontSize = 13.sp)
                } else {
                    godownStock.forEach { st ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(ElevatedSlate)
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(st.productName, fontWeight = FontWeight.Bold, color = DarkNavy, fontSize = 13.5.sp)
                                Text(st.sku?.let { "SKU: $it" } ?: "Unit: ${st.unit}", color = TextMuted, fontSize = 11.sp)
                            }
                            Text("${st.quantity.toInt()} ${st.unit}", fontWeight = FontWeight.ExtraBold, color = BrandPrimaryBlue, fontSize = 14.sp)
                        }
                    }

                }
            } else {
                if (showCreateForm) {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("Godown Name *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = newCity,
                        onValueChange = { newCity = it },
                        label = { Text("City / Location") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Button(
                        onClick = {
                            if (isExpired) {
                                onOpenSubscriptionModal()
                                return@Button
                            }
                            if (newName.isBlank()) return@Button
                            isBusy = true
                            scope.launch {
                                val res = productRepository.createGodown(newName, newCity)
                                isBusy = false
                                if (res.isSuccess) {
                                    newName = ""
                                    newCity = ""
                                    showCreateForm = false
                                    reload()
                                } else {
                                    val msg = res.exceptionOrNull()?.message ?: "Failed"
                                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                    if (msg.contains("Starter", ignoreCase = true) || msg.contains("Growth Pro", ignoreCase = true) || msg.contains("upgrade", ignoreCase = true) || msg.contains("expired", ignoreCase = true)) {
                                        onOpenSubscriptionModal()
                                    }
                                }
                            }
                        },
                        enabled = !isBusy && newName.isNotBlank(),
                        modifier = Modifier.fillMaxWidth().height(44.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text(if (isBusy) "Saving..." else "Save Godown", fontWeight = FontWeight.Bold) }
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
                    Text("Product", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontWeight = FontWeight.Bold))
                    androidx.compose.foundation.lazy.LazyRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(products, key = { "prd-${it.id}" }) { prod ->
                            val sel = transferProdId == prod.id
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (sel) BrandPrimaryBlue else ElevatedSlate)
                                    .clickable { transferProdId = prod.id }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) { Text(prod.name, color = if (sel) Color.White else DarkNavy, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                        }
                    }
                    OutlinedTextField(
                        value = transferQty,
                        onValueChange = { transferQty = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Transfer Quantity *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Button(
                        onClick = {
                            if (isExpired) {
                                onOpenSubscriptionModal()
                                return@Button
                            }
                            val q = transferQty.toDoubleOrNull() ?: 0.0
                            val pId = transferProdId ?: return@Button
                            val sId = srcId ?: return@Button
                            val dId = dstId ?: return@Button
                            if (q <= 0.0) return@Button
                            isBusy = true
                            scope.launch {
                                val res = productRepository.transferGodownStock(sId, dId, pId, q)
                                isBusy = false
                                if (res.isSuccess) {
                                    transferQty = ""
                                    showTransferForm = false
                                    Toast.makeText(context, "✓ Stock transferred", Toast.LENGTH_SHORT).show()
                                    reload()
                                } else {
                                    val msg = res.exceptionOrNull()?.message ?: "Transfer failed"
                                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                    if (msg.contains("Starter", ignoreCase = true) || msg.contains("Growth Pro", ignoreCase = true) || msg.contains("upgrade", ignoreCase = true) || msg.contains("expired", ignoreCase = true)) {
                                        onOpenSubscriptionModal()
                                    }
                                }
                            }
                        },
                        enabled = !isBusy && (transferQty.toDoubleOrNull() ?: 0.0) > 0.0 && transferProdId != null && srcId != dstId,
                        modifier = Modifier.fillMaxWidth().height(44.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text(if (isBusy) "Transferring..." else "Confirm Transfer", fontWeight = FontWeight.Bold) }
                }

                if (godowns.isEmpty()) {
                    Text("No godowns created yet. Tap '+ Godown' to add your main warehouse or branch.", color = TextMuted, fontSize = 13.sp)
                } else {
                    godowns.forEach { g ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    selectedGodown = g
                                    scope.launch {
                                        godownStock = productRepository.fetchGodownStock(g.id).getOrNull() ?: emptyList()
                                    }
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = ElevatedSlate,
                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderStrokeDark)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (g.isDefault) "${g.name} (Default)" else g.name,
                                        fontWeight = FontWeight.Bold,
                                        color = DarkNavy,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = listOfNotNull(g.city, "${g.distinctProducts} items • ${g.totalStockQuantity.toInt()} units").joinToString(" • "),
                                        color = TextMuted,
                                        fontSize = 11.5.sp
                                    )
                                }
                                Text("›", color = TextSubtle, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (transferHistory.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Recent Stock Transfers (${transferHistory.size})", fontWeight = FontWeight.Bold, color = DarkNavy, fontSize = 13.sp)
                        transferHistory.take(8).forEach { tx ->
                            val qty = tx["quantity"]?.toString() ?: "0"
                            val prod = tx["product_name"]?.toString() ?: tx["productName"]?.toString() ?: "Product"
                            val fromG = tx["from_godown_name"]?.toString() ?: tx["fromGodownName"]?.toString() ?: "Src"
                            val toG = tx["to_godown_name"]?.toString() ?: tx["toGodownName"]?.toString() ?: "Dst"
                            Text("• $prod: $qty ($fromG → $toG)", color = TextMuted, fontSize = 11.5.sp)
                        }
                    }

                }
            }
        }
    }
}
