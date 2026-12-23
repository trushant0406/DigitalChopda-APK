package com.digitalchopda.shared.presentation.products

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalchopda.shared.core.designsystem.BorderStrokeDark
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
import com.digitalchopda.shared.core.designsystem.SubscriptionPlansDialog
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextSubtle
import com.digitalchopda.shared.core.designsystem.TextWhite
import com.digitalchopda.shared.core.designsystem.WhatsAppGreen
import com.digitalchopda.shared.core.designsystem.bouncyClick
import com.digitalchopda.shared.LocalChopdaContainer
import com.digitalchopda.shared.data.repository.CompanyRepository
import com.digitalchopda.shared.data.repository.ProductRepository
import com.digitalchopda.shared.domain.model.Company
import com.digitalchopda.shared.domain.model.Product
import com.digitalchopda.shared.domain.model.ProductCustomerPurchase
import com.digitalchopda.shared.domain.model.ProductSupplierReceipt
import com.digitalchopda.shared.domain.model.StockAdjustment
import com.digitalchopda.shared.util.CurrencyFormatter
import kotlinx.coroutines.launch

/**
 * 📦 360° Unified Product Detail Hub
 *
 * Provides complete inventory transparency:
 * 1. Live Stock Vault & Dual Valuation (Cost vs Retail & Margin)
 * 2. Instant Tactile Action Bar (Adjust Stock, New Invoice, Inward Purchase, WhatsApp Share)
 * 3. 4 Organized Perspectives:
 *    - 📜 Stock Movement Timeline (Passbook with running balance)
 *    - 👥 Customer Breakdown ("Who Purchased How Much")
 *    - 🏭 Supplier Inward Receipts
 *    - 📋 Specs & Online Store Configuration
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    productId: Long,
    productRepository: ProductRepository,
    companyRepository: CompanyRepository,
    onNavigateBack: () -> Unit,
    onNavigateToCreateInvoice: (productId: Long, productName: String) -> Unit = { _, _ -> },
    onNavigateToDocumentDetail: (docType: String, docId: Long) -> Unit = { _, _ -> }
) {
    val container = LocalChopdaContainer.current
    val scope = rememberCoroutineScope()

    val activeCompanyFlowVal by remember { companyRepository.getActiveCompanyFlow() }.collectAsStateWithLifecycle(initialValue = companyRepository.cachedActiveCompany)
    val activeCompany = activeCompanyFlowVal ?: remember {
        Company(id = 0L, firmName = "My Business", ownerName = "Admin User", isActive = true)
    }

    val product by remember(productId) { productRepository.observeProductById(productId) }.collectAsStateWithLifecycle(initialValue = null)

    var selectedTab by remember { mutableIntStateOf(0) }
    var showAdjustStockDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showSubscriptionDialog by remember { mutableStateOf(false) }

    val stockHistory by remember(activeCompany.id, productId) {
        productRepository.getStockHistory(activeCompany.id, productId)
    }.collectAsStateWithLifecycle(initialValue = emptyList())

    var stockTimeline by remember { mutableStateOf<com.digitalchopda.shared.network.ApiProductStockTimelineResponse?>(null) }
    var godownSplit by remember { mutableStateOf<List<com.digitalchopda.shared.network.ApiProductGodownStockDto>>(emptyList()) }
    var timelineRefreshTick by remember { mutableIntStateOf(0) }
    androidx.compose.runtime.LaunchedEffect(productId, timelineRefreshTick, activeCompany.multiGodownEnabled) {
        productRepository.fetchProductStockTimeline(productId).getOrNull()?.let {
            stockTimeline = it
        }
        if (activeCompany.multiGodownEnabled) {
            godownSplit = productRepository.fetchProductGodownStock(productId).getOrNull() ?: emptyList()
        } else {
            godownSplit = emptyList()
        }
    }

    val customerPurchases by remember(activeCompany.id, product?.name) {
        productRepository.getProductCustomerPurchases(activeCompany.id, product?.name ?: "")
    }.collectAsStateWithLifecycle(initialValue = emptyList())

    val supplierReceipts by remember(activeCompany.id, product?.name) {
        productRepository.getProductSupplierReceipts(activeCompany.id, product?.name ?: "")
    }.collectAsStateWithLifecycle(initialValue = emptyList())

    fun shareProductWhatsApp(p: Product) {
        val isServiceItem = p.itemType.equals("service", ignoreCase = true)
        val stockTxt = when {
            isServiceItem -> "\nType: Service"
            p.stockQuantity > 0.0 -> "\nStock: ${com.digitalchopda.shared.domain.model.formatQuantity(p.stockQuantity)} ${p.unit.lowercase()}"
            else -> "\nStock: Out of Stock"
        }
        val hsnTxt = if (!p.hsnCode.isNullOrBlank()) "\nHSN: ${p.hsnCode}" else ""
        val gstTxt = "\nGST: ${p.gstRate.toInt()}%"
        val priceFormatted = CurrencyFormatter.format(p.defaultPrice)
        val shareText = "📦 *${p.name}*\nPrice: $priceFormatted$hsnTxt$gstTxt$stockTxt\n\nShared via DigitalChopda"
        container.shareLauncher.shareText(shareText, "Share Product via")
    }

    Scaffold(
        containerColor = DeepObsidianCanvas,
        topBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = product?.name ?: "Product Details",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = DarkNavy,
                                fontSize = 16.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${activeCompany.firmName} • Item #${productId}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = TextSubtle,
                                fontSize = 11.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = DarkNavy
                        )
                    }
                },
                actions = {
                    product?.let { p ->
                        var showOverflowMenu by remember { mutableStateOf(false) }
                        IconButton(onClick = {
                            if (activeCompany.isExpired) {
                                showSubscriptionDialog = true
                            } else {
                                showEditDialog = true
                            }
                        }) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit",
                                tint = DarkNavy
                            )
                        }
                        var showBatchSerialModal by remember { mutableStateOf(false) }
                        var isLoadingBatchSerials by remember { mutableStateOf(false) }
                        var batchSerialError by remember { mutableStateOf<String?>(null) }
                        var productBatches by remember { mutableStateOf<List<com.digitalchopda.shared.network.ApiProductBatchDto>>(emptyList()) }
                        var productSerials by remember { mutableStateOf<List<com.digitalchopda.shared.network.ApiProductSerialDto>>(emptyList()) }
                        IconButton(onClick = {
                            showBatchSerialModal = true
                            batchSerialError = null
                            isLoadingBatchSerials = true
                            scope.launch {
                                try {
                                    val api = container.apiService
                                    val srvId = p.serverProductId ?: 0L
                                    if (srvId > 0L) {
                                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                                            val bRes = api.getProductBatches(srvId)
                                            val sRes = api.getProductSerials(srvId)
                                            if (bRes.isSuccessful) productBatches = bRes.body().orEmpty()
                                            if (sRes.isSuccessful) productSerials = sRes.body().orEmpty()
                                            if (!bRes.isSuccessful && !sRes.isSuccessful) {
                                                batchSerialError = "Unable to load batches or serials (HTTP ${bRes.code()})."
                                            }
                                        }
                                    }
                                } catch (e: kotlinx.coroutines.CancellationException) {
                                    throw e
                                } catch (e: Exception) {
                                    batchSerialError = e.message ?: "Unable to load batches or serials."
                                } finally {
                                    isLoadingBatchSerials = false
                                }
                            }
                        }) {
                            Icon(
                                imageVector = Icons.Default.Inventory2,
                                contentDescription = "Batches & Serials",
                                tint = BrandPrimaryBlue
                            )
                        }
                        if (showBatchSerialModal) {
                            ChopdaModalDialog(
                                onDismissRequest = { showBatchSerialModal = false },
                                title = "Batches & Serials / IMEI",
                                subtitle = p.name
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (isLoadingBatchSerials) {
                                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = BrandPrimaryBlue, strokeWidth = 2.dp)
                                    } else if (batchSerialError != null) {
                                        Text(batchSerialError!!, color = DangerRed, fontSize = 12.sp)
                                    }
                                    Text("Batches (${productBatches.size})", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp)
                                    if (productBatches.isEmpty()) {
                                        Text("No batches recorded for this product.", color = TextMuted, fontSize = 12.sp)
                                    } else {
                                        productBatches.take(10).forEach { b ->
                                            Text("• ${b.batchNumber} — Qty ${b.currentQuantity}${b.expiryDate?.let { " (Exp: ${it.take(10)})" } ?: ""}", color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp)
                                        }
                                    }
                                    HorizontalDivider(color = BorderStrokeDark)
                                    Text("Serials / IMEI (${productSerials.size})", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp)
                                    if (productSerials.isEmpty()) {
                                        Text("No serial/IMEI numbers tracked.", color = TextMuted, fontSize = 12.sp)
                                    } else {
                                        productSerials.take(15).forEach { s ->
                                            val imeiText = listOfNotNull(
                                                s.imeiNumber?.takeIf { it.isNotBlank() },
                                                s.imei2?.takeIf { it.isNotBlank() }
                                            ).joinToString(" / ")
                                            Text("• ${s.serialNumber}${if (imeiText.isNotEmpty()) " / $imeiText" else ""} [${s.status}]", color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }
                        Box {
                            IconButton(onClick = { showOverflowMenu = true }) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "More actions",
                                    tint = DarkNavy
                                )
                            }
                            DropdownMenu(
                                expanded = showOverflowMenu,
                                onDismissRequest = { showOverflowMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Share Product") },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Share,
                                            contentDescription = null,
                                            tint = BrandPrimaryBlue
                                        )
                                    },
                                    onClick = {
                                        showOverflowMenu = false
                                        shareProductWhatsApp(p)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Delete Product", color = DangerRed) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = null,
                                            tint = DangerRed
                                        )
                                    },
                                    onClick = {
                                        showOverflowMenu = false
                                        if (activeCompany.isExpired) {
                                            showSubscriptionDialog = true
                                        } else {
                                            showDeleteDialog = true
                                        }
                                    }
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MidnightCardSurface
                )
            )
            HorizontalDivider(color = BorderStrokeDark, thickness = 0.8.dp)
            }
        }
    ) { paddingValues ->
        if (product == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = BrandPrimaryBlue)
            }
        } else {
            val p = product!!
            val hasPurchaseCost = p.purchasePrice > 0.0
            val costPrice = p.purchasePrice
            val unitMargin = if (hasPurchaseCost) p.defaultPrice - costPrice else 0.0
            val marginPercent = if (hasPurchaseCost && p.defaultPrice > 0.0) (unitMargin / p.defaultPrice) * 100.0 else 0.0
            val totalRetailVal = p.stockQuantity * p.defaultPrice
            val totalCostVal = p.stockQuantity * costPrice

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // ─── 1. CLEAN HERO STOCK & PRICING SUMMARY CARD ───
                item {
                    val isServiceItem = p.itemType.equals("service", ignoreCase = true)
                    val isOutOfStock = !isServiceItem && p.stockQuantity <= 0.0
                    val isLowStock = !isServiceItem && !isOutOfStock && p.minStockAlert > 0.0 && p.stockQuantity <= p.minStockAlert
                    val metaParts = buildList {
                        p.categoryName?.takeIf { it.isNotBlank() }?.let { add(it) }
                        p.hsnCode?.takeIf { it.isNotBlank() }?.let { add("HSN $it") }
                        add("${p.gstRate.toInt()}% GST")
                        p.sku?.takeIf { it.isNotBlank() }?.let { add("SKU $it") }
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MidnightCardSurface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderStrokeDark)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(BrandAccentSoft),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = p.name.trim().take(2).uppercase().ifBlank { "PR" },
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.Black,
                                                color = BrandPrimaryBlue,
                                                fontSize = 13.sp
                                            )
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.Bottom) {
                                            Text(
                                                text = if (isServiceItem) "Service" else if (p.stockQuantity % 1.0 == 0.0) "${p.stockQuantity.toInt()}" else com.digitalchopda.shared.platformFormatDecimal(p.stockQuantity, 1),
                                                style = MaterialTheme.typography.headlineSmall.copy(
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = when {
                                                        isServiceItem -> BrandPrimaryBlue
                                                        isOutOfStock -> RubyUdhar
                                                        isLowStock -> Color(0xFFB45309)
                                                        else -> DarkNavy
                                                    },
                                                    fontSize = if (isServiceItem) 18.sp else 22.sp,
                                                    fontFeatureSettings = "tnum"
                                                )
                                            )
                                            if (!isServiceItem) {
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = p.unit.lowercase(),
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        color = TextMuted,
                                                        fontWeight = FontWeight.SemiBold,
                                                        fontSize = 12.sp
                                                    ),
                                                    modifier = Modifier.padding(bottom = 2.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = metaParts.joinToString(" · "),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = TextSubtle,
                                                fontSize = 10.5.sp
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                when {
                                    isServiceItem -> StatusPill(
                                        text = "Service",
                                        textColor = BrandPrimaryBlue,
                                        backgroundColor = BrandAccentSoft
                                    )
                                    isOutOfStock -> StatusPill(
                                        text = "Out of Stock",
                                        textColor = RubyUdhar,
                                        backgroundColor = RubyUdhar.copy(alpha = 0.12f)
                                    )
                                    isLowStock -> StatusPill(
                                        text = "Low Stock",
                                        textColor = com.digitalchopda.shared.core.designsystem.WarningAmberInk,
                                        backgroundColor = com.digitalchopda.shared.core.designsystem.WarningAmberBg
                                    )
                                    else -> StatusPill(
                                        text = "In Stock",
                                        textColor = EmeraldJama,
                                        backgroundColor = EmeraldJamaBg
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(11.dp))
                            HorizontalDivider(color = Color(0xFFE9EEF5), thickness = 1.dp)
                            Spacer(modifier = Modifier.height(10.dp))

                            // Clean 3-Column Valuation & Pricing Strip
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "SELLING PRICE",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = TextSubtle,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.sp,
                                            letterSpacing = 0.4.sp
                                        )
                                    )
                                    Text(
                                        text = if (p.defaultPrice > 0.0) CurrencyFormatter.formatCurrencyExact(p.defaultPrice) else "Not Set",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            color = DarkNavy,
                                            fontSize = 13.5.sp,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        maxLines = 1
                                    )
                                    Text(
                                        text = if (p.isTaxIncluded) "Incl. GST" else "Excl. GST",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = if (p.isTaxIncluded) EmeraldJama else TextMuted,
                                            fontSize = 9.5.sp
                                        )
                                    )
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isServiceItem) "TOTAL VALUE" else "COST PRICE",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = TextSubtle,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.sp,
                                            letterSpacing = 0.4.sp
                                        )
                                    )
                                    Text(
                                        text = when {
                                            isServiceItem -> "Non-stock"
                                            hasPurchaseCost -> CurrencyFormatter.formatCurrencyExact(costPrice)
                                            else -> "Not Set"
                                        },
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = if (!isServiceItem && hasPurchaseCost) DarkNavy else TextSubtle,
                                            fontSize = 13.5.sp,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        maxLines = 1
                                    )
                                    if (!isServiceItem) {
                                        Text(
                                            text = "Stock ${CurrencyFormatter.formatCompactINR(totalRetailVal)}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = BrandPrimaryBlue,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 9.5.sp
                                            )
                                        )
                                    }
                                }

                                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "UNIT MARGIN",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = TextSubtle,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.sp,
                                            letterSpacing = 0.4.sp
                                        )
                                    )
                                    val marginPrefix = if (unitMargin > 0.0) "+" else ""
                                    Text(
                                        text = if (!isServiceItem && hasPurchaseCost) {
                                            "$marginPrefix${CurrencyFormatter.formatCompactINR(unitMargin)}"
                                        } else "—",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            color = when {
                                                isServiceItem || !hasPurchaseCost -> TextSubtle
                                                unitMargin >= 0.0 -> EmeraldJama
                                                else -> DangerRed
                                            },
                                            fontSize = 13.5.sp,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        maxLines = 1
                                    )
                                    if (!isServiceItem && hasPurchaseCost && p.defaultPrice > 0.0) {
                                        Text(
                                            text = "${com.digitalchopda.shared.platformFormatDecimal(marginPercent, 1)}% margin",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = if (unitMargin >= 0.0) EmeraldJama else DangerRed,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 9.5.sp
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // ─── 2. TACTILE QUICK ACTION ROW ───
                if (activeCompany.multiGodownEnabled && godownSplit.isNotEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = MidnightCardSurface,
                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderStrokeDark)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    "GODOWN STOCK SPLIT",
                                    style = MaterialTheme.typography.labelSmall.copy(color = TextSubtle, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                )
                                godownSplit.forEach { gs ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (gs.isDefault) "${gs.godownName} ★" else gs.godownName,
                                            color = DarkNavy,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "${com.digitalchopda.shared.domain.model.formatQuantity(gs.quantity)} ${p.unit}",
                                            color = if (gs.quantity > 0) EmeraldJama else DangerRed,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val isServiceItem = p.itemType.equals("service", ignoreCase = true)
                        if (!isServiceItem) {
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .bouncyClick {
                                        if (activeCompany.isExpired) {
                                            showSubscriptionDialog = true
                                        } else {
                                            showAdjustStockDialog = true
                                        }
                                    },
                                shape = RoundedCornerShape(11.dp),
                                color = MidnightCardSurface,
                                border = androidx.compose.foundation.BorderStroke(1.dp, BorderStrokeDark)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Inventory2,
                                        contentDescription = "Adjust Stock",
                                        tint = EmeraldJama,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Adjust",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = DarkNavy,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        ),
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .bouncyClick {
                                    if (activeCompany.isExpired) {
                                        showSubscriptionDialog = true
                                    } else {
                                        onNavigateToCreateInvoice(p.id, p.name)
                                    }
                                },
                            shape = RoundedCornerShape(11.dp),
                            color = BrandPrimaryBlue
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Receipt,
                                    contentDescription = "New Bill",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "New Bill",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    ),
                                    maxLines = 1
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .bouncyClick { shareProductWhatsApp(p) },
                            shape = RoundedCornerShape(11.dp),
                            color = MidnightCardSurface,
                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderStrokeDark)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Chat,
                                    contentDescription = "Share",
                                    tint = WhatsAppGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Share",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = DarkNavy,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    ),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // ─── 3. CRISP SEGMENTED TABS ───
                item {
                    val tabs = listOf(
                        "Timeline",
                        "Sales (${customerPurchases.size})",
                        "Inward (${supplierReceipts.size})",
                        "Specs"
                    )

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = MidnightCardSurface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderStrokeDark)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            tabs.forEachIndexed { index, title ->
                                val isSelected = selectedTab == index
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(34.dp)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(if (isSelected) BrandPrimaryBlue else Color.Transparent)
                                        .bouncyClick { selectedTab = index }
                                        .padding(horizontal = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = if (isSelected) Color.White else TextMuted,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 11.sp
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                // ─── 4. TAB CONTENTS ───
                when (selectedTab) {
                    0 -> {
                        // ─── TAB 0: UNIFIED STOCK MOVEMENT TIMELINE (PASSBOOK) ───
                        val cloudEntries = stockTimeline?.timeline ?: emptyList()
                        if (cloudEntries.isNotEmpty()) {
                            item {
                                val stats = stockTimeline!!.stats
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(MidnightCardSurface)
                                        .border(1.dp, BorderStrokeDark, RoundedCornerShape(14.dp))
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text("TOTAL INFLOW", style = MaterialTheme.typography.labelSmall.copy(color = TextSubtle, fontSize = 9.5.sp, fontWeight = FontWeight.Bold))
                                        Text("+${stats.totalInflow.toInt()} ${p.unit}", style = MaterialTheme.typography.titleSmall.copy(color = EmeraldJama, fontWeight = FontWeight.ExtraBold))
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("TOTAL OUTFLOW", style = MaterialTheme.typography.labelSmall.copy(color = TextSubtle, fontSize = 9.5.sp, fontWeight = FontWeight.Bold))
                                        Text("-${stats.totalOutflow.toInt()} ${p.unit}", style = MaterialTheme.typography.titleSmall.copy(color = DangerRed, fontWeight = FontWeight.ExtraBold))
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("ENTRIES", style = MaterialTheme.typography.labelSmall.copy(color = TextSubtle, fontSize = 9.5.sp, fontWeight = FontWeight.Bold))
                                        Text("${stats.transactionsCount}", style = MaterialTheme.typography.titleSmall.copy(color = DarkNavy, fontWeight = FontWeight.ExtraBold))
                                    }
                                }
                            }
                            itemsIndexed(
                                items = cloudEntries,
                                key = { idx, it -> "cld_${it.voucherType}_${it.voucherId}_${it.itemId}_$idx" }
                            ) { _, entry ->
                                val isPositive = entry.qtyChange >= 0.0
                                val typeLabel = when (entry.voucherType.lowercase()) {
                                    "sale" -> "SALE"
                                    "purchase" -> "PURCHASE"
                                    "credit_note" -> "RETURN"
                                    "opening" -> "OPENING"
                                    else -> "ADJUST"
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(MidnightCardSurface)
                                        .border(1.dp, BorderStrokeDark, RoundedCornerShape(14.dp))
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(if (isPositive) EmeraldJamaBg else DangerRed.copy(alpha = 0.12f))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = typeLabel,
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontSize = 9.5.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = if (isPositive) EmeraldJama else DangerRed
                                                    )
                                                )
                                            }
                                            if (activeCompany.multiGodownEnabled && !entry.godownName.isNullOrBlank()) {
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(BrandAccentSoft)
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text(
                                                        text = entry.godownName,
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontSize = 9.5.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = BrandPrimaryBlue
                                                        )
                                                    )
                                                }
                                            }
                                            Text(
                                                text = entry.voucherNumber?.takeIf { it.isNotBlank() } ?: entry.description.orEmpty(),
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = DarkNavy),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = listOfNotNull(entry.partyName?.takeIf { it.isNotBlank() }, entry.txDate?.take(10)).joinToString(" • "),
                                            style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 11.sp),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        val sign = if (isPositive) "+" else ""
                                        Text(
                                            text = "$sign${if (entry.qtyChange % 1.0 == 0.0) entry.qtyChange.toInt() else entry.qtyChange} ${p.unit}",
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (isPositive) EmeraldJama else DangerRed
                                            )
                                        )
                                        Text(
                                            text = "Bal: ${if (entry.runningBalance % 1.0 == 0.0) entry.runningBalance.toInt() else entry.runningBalance}",
                                            style = MaterialTheme.typography.labelSmall.copy(color = TextSubtle, fontSize = 10.5.sp)
                                        )
                                    }
                                }
                            }
                        } else if (stockHistory.isEmpty()) {
                            item {
                                EmptyTabState(
                                    icon = Icons.Default.History,
                                    message = "No stock movement recorded yet for this item.\nSales, purchases, or 'Adjust Stock' audits will appear here."
                                )
                            }
                        } else {
                            items(
                                items = stockHistory,
                                key = { it.id }
                            ) { adj ->
                                StockMovementCard(adj = adj, unit = p.unit)
                            }
                        }
                    }

                    1 -> {
                        // ─── TAB 1: WHO PURCHASED (CUSTOMER BREAKDOWN) ───
                        if (customerPurchases.isEmpty()) {
                            item {
                                EmptyTabState(
                                    icon = Icons.Default.People,
                                    message = "No customer purchases recorded for \"${p.name}\" yet.\nInvoices containing this item will appear here automatically."
                                )
                            }
                        } else {
                            itemsIndexed(
                                items = customerPurchases,
                                key = { idx, it -> "sale_${it.invoiceId}_${it.invoiceNumber}_$idx" }
                            ) { _, purchase ->
                                CustomerPurchaseCard(
                                    purchase = purchase,
                                    unit = p.unit,
                                    onCall = { phone ->
                                        if (phone.isNotBlank()) {
                                            container.shareLauncher.openDialer(phone)
                                        }
                                    },
                                    onWhatsApp = { phone, name ->
                                        if (phone.isNotBlank()) {
                                            val msg = "Hello $name, regarding your purchase of ${p.name} from ${activeCompany.firmName}..."
                                            if (!container.shareLauncher.openWhatsApp(phone, msg)) {
                                                container.shareLauncher.shareText(msg, "Share via WhatsApp")
                                            }
                                        }
                                    },
                                    onClick = {
                                        onNavigateToDocumentDetail("invoice", purchase.invoiceId)
                                    }
                                )
                            }
                        }
                    }

                    2 -> {
                        // ─── TAB 2: SUPPLIER INWARD RECEIPTS ───
                        if (supplierReceipts.isEmpty()) {
                            item {
                                EmptyTabState(
                                    icon = Icons.Default.LocalShipping,
                                    message = "No inward supplier receipts found for \"${p.name}\".\nInward purchase bills from vendors will appear here."
                                )
                            }
                        } else {
                            itemsIndexed(
                                items = supplierReceipts,
                                key = { idx, it -> "inward_${it.purchaseId}_$idx" }
                            ) { _, receipt ->
                                SupplierReceiptCard(receipt = receipt, unit = p.unit)
                            }
                        }
                    }

                    3 -> {
                        // ─── TAB 3: SPECIFICATIONS & ONLINE STORE ───
                        item {
                            ProductSpecificationsCard(product = p, costPrice = costPrice)
                        }
                    }
                }
            }
        }
    }

    SubscriptionPlansDialog(
        isOpen = showSubscriptionDialog,
        currentPlanTier = activeCompany.plan,
        firmName = activeCompany.firmName,
        onDismissRequest = { showSubscriptionDialog = false }
    )

    // ─── ADJUST STOCK DIALOG ───
    if (showAdjustStockDialog && product != null) {
        AdjustStockDialog(
            product = product!!,
            productRepository = productRepository,
            onDismiss = { showAdjustStockDialog = false },
            onAdjusted = {
                showAdjustStockDialog = false
                timelineRefreshTick++
            }
        )
    }

    // ─── EDIT PRODUCT DIALOG ───
    if (showEditDialog && product != null) {
        AddEditProductDialog(
            companyId = activeCompany.id,
            product = product,
            onDismiss = { showEditDialog = false },
            onSave = { updatedProd ->
                scope.launch {
                    val res = productRepository.updateProduct(updatedProd)
                    res.fold(
                        onSuccess = {
                            container.feedbackDriver.showToast("Product updated")
                            showEditDialog = false
                        },
                        onFailure = { err ->
                            container.feedbackDriver.showToast(
                                com.digitalchopda.shared.util.humanizeUserError(err.message, "Could not update product."),
                                isError = true
                            )
                        }
                    )
                }
            }
        )
    }

    // ─── DELETE CONFIRMATION DIALOG ───
    if (showDeleteDialog && product != null) {
        val prod = product!!
        ChopdaModalDialog(
            onDismissRequest = { showDeleteDialog = false },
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
                        onClick = { showDeleteDialog = false },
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
                                val res = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                                    productRepository.deleteProduct(prod.id)
                                }
                                showDeleteDialog = false
                                res.onSuccess {
                                    container.feedbackDriver.showToast("Product deleted")
                                    onNavigateBack()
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
}

/**
 * 👤 Customer Purchase Row Card ("Who Purchased How Much")
 */
@Composable
fun CustomerPurchaseCard(
    purchase: ProductCustomerPurchase,
    unit: String,
    onCall: (String) -> Unit,
    onWhatsApp: (String, String) -> Unit,
    onClick: () -> Unit
) {
    val dateStr = remember(purchase.invoiceDate) {
        com.digitalchopda.shared.util.DateTimeUtils.formatFullDateTime(purchase.invoiceDate)
    }

    ChopdaCard(
        modifier = Modifier
            .fillMaxWidth()
            .bouncyClick { onClick() },
        cornerRadius = 14.dp,
        borderColor = BorderStrokeDark,
        backgroundColor = MidnightCardSurface,
        contentPadding = PaddingValues(12.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // Customer Name & Contact
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = purchase.customerName,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = DarkNavy,
                            fontSize = 14.5.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (purchase.customerPhone.isNotBlank()) "${purchase.customerPhone} • ${purchase.invoiceNumber}" else purchase.invoiceNumber,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextSubtle,
                            fontSize = 11.5.sp
                        ),
                        maxLines = 1
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Amount Billed & Status
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = CurrencyFormatter.formatCurrencyExact(purchase.totalAmount),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            color = DarkNavy,
                            fontSize = 15.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    val normStatus = purchase.status.trim().uppercase()
                    val (badgeLabel, badgeTextColor, badgeBgColor) = when (normStatus) {
                        "PAID" -> Triple("PAID", EmeraldJama, EmeraldJamaBg)
                        "PARTIAL", "PARTIALLY_PAID" -> Triple("PARTIAL", Color(0xFFB45309), Color(0xFFFEF3C7))
                        else -> Triple("UNPAID", RubyUdhar, RubyUdhar.copy(alpha = 0.12f))
                    }
                    StatusPill(
                        text = badgeLabel,
                        textColor = badgeTextColor,
                        backgroundColor = badgeBgColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = ElevatedSlate, thickness = 0.8.dp)
            Spacer(modifier = Modifier.height(6.dp))

            // Line Item Details: Quantity, Unit Price & Quick Call/WhatsApp Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Purchased: ${com.digitalchopda.shared.domain.model.formatQuantity(purchase.quantity)} ${unit.lowercase()} @ ${CurrencyFormatter.formatINR(purchase.unitPrice)}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = BrandPrimaryBlue,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.5.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (purchase.customerPhone.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(WhatsAppGreen.copy(alpha = 0.12f))
                                .clickable { onWhatsApp(purchase.customerPhone, purchase.customerName) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Chat,
                                contentDescription = "WhatsApp",
                                tint = WhatsAppGreen,
                                modifier = Modifier.size(14.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(BrandAccentSoft)
                                .clickable { onCall(purchase.customerPhone) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Call,
                                contentDescription = "Call",
                                tint = BrandPrimaryBlue,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * 📜 Stock Movement Item Card
 */
@Composable
fun StockMovementCard(
    adj: StockAdjustment,
    unit: String
) {
    val dateStr = remember(adj.createdAt) {
        com.digitalchopda.shared.util.DateTimeUtils.formatFullDateTime(adj.createdAt)
    }

    val isAddition = adj.adjustmentType.equals("add", ignoreCase = true)
    val isReduction = adj.adjustmentType.equals("reduce", ignoreCase = true)

    ChopdaCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 14.dp,
        borderColor = BorderStrokeDark,
        backgroundColor = MidnightCardSurface,
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isAddition) EmeraldJamaBg else if (isReduction) RubyUdhar.copy(alpha = 0.12f) else BrandAccentSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isAddition) Icons.Default.Add else Icons.Default.Inventory2,
                        contentDescription = null,
                        tint = if (isAddition) EmeraldJama else if (isReduction) RubyUdhar else BrandPrimaryBlue,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = adj.reason.ifBlank { "Physical Stock Audit" },
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = DarkNavy,
                            fontSize = 13.5.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(1.dp))
                    Text(
                        text = "$dateStr • Prior: ${adj.previousStock.toInt()}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextSubtle,
                            fontSize = 11.sp
                        ),
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                val sign = if (isAddition) "+" else if (isReduction) "-" else "="
                Text(
                    text = "$sign${com.digitalchopda.shared.domain.model.formatQuantity(adj.quantity)} ${unit.lowercase()}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Black,
                        color = if (isAddition) EmeraldJama else if (isReduction) RubyUdhar else BrandPrimaryBlue,
                        fontSize = 14.sp
                    )
                )
                Text(
                    text = "Bal: ${com.digitalchopda.shared.domain.model.formatQuantity(adj.newStock)}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = TextMuted,
                        fontSize = 10.5.sp
                    )
                )
            }
        }
    }
}

/**
 * 🏭 Supplier Inward Item Card
 */
@Composable
fun SupplierReceiptCard(
    receipt: ProductSupplierReceipt,
    unit: String
) {
    val dateStr = remember(receipt.purchaseDate) {
        com.digitalchopda.shared.util.DateTimeUtils.formatDate(receipt.purchaseDate)
    }

    ChopdaCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 14.dp,
        borderColor = BorderStrokeDark,
        backgroundColor = MidnightCardSurface,
        contentPadding = PaddingValues(12.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = receipt.supplierName,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = DarkNavy,
                            fontSize = 14.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Bill: ${receipt.purchaseNumber} • $dateStr",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextSubtle,
                            fontSize = 11.sp
                        ),
                        maxLines = 1
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "+${com.digitalchopda.shared.domain.model.formatQuantity(receipt.quantity)} ${unit.lowercase()}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            color = EmeraldJama,
                            fontSize = 14.sp
                        )
                    )
                    Text(
                        text = CurrencyFormatter.formatINR(receipt.totalAmount),
                        style = MaterialTheme.typography.bodySmall.copy(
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

/**
 * 📋 Product Specifications & E-Store Card
 */
@Composable
fun ProductSpecificationsCard(
    product: Product,
    costPrice: Double
) {
    ChopdaCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 16.dp,
        borderColor = BorderStrokeDark,
        backgroundColor = MidnightCardSurface,
        contentPadding = PaddingValues(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "PRODUCT SPECIFICATIONS & STORE",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextSubtle,
                    letterSpacing = 0.8.sp,
                    fontSize = 10.5.sp
                )
            )

            SpecRow("Full Product Name", product.name)
            SpecRow("Measurement Unit", product.unit)
            SpecRow("HSN / SAC Code", product.hsnCode ?: "Not configured")
            SpecRow("GST Tax Slab", "${product.gstRate.toInt()}%")
            SpecRow("Retail Selling Price", CurrencyFormatter.formatCurrencyExact(product.defaultPrice))
            SpecRow("Estimated Cost Price", CurrencyFormatter.formatCurrencyExact(costPrice))
            SpecRow("SKU / Item Identifier", product.sku ?: "Item Code #${product.id}")
            SpecRow("Barcode", product.barcode ?: "None")
            SpecRow("Min Stock Warning Threshold", "${product.minStockAlert.toInt()} ${product.unit.lowercase()}")
            SpecRow("Batch Number", product.batchNumber ?: "None")
            SpecRow("Expiry Date", product.expiryDate ?: "None")
            SpecRow("Online Store Visibility", if (product.showInOnlineStore) "Visible in E-Store" else "Hidden")
        }
    }
}

@Composable
fun SpecRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(
                color = TextSubtle,
                fontSize = 12.sp
            ),
            modifier = Modifier.weight(0.38f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.SemiBold,
                color = DarkNavy,
                fontSize = 12.5.sp
            ),
            textAlign = TextAlign.End,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(0.62f)
        )
    }
}

@Composable
fun EmptyTabState(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    message: String
) {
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
                imageVector = icon,
                contentDescription = null,
                tint = TextSubtle,
                modifier = Modifier.size(44.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = TextMuted,
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}
