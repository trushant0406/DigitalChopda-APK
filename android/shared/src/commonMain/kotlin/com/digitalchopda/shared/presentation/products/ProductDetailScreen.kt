package com.digitalchopda.shared.presentation.products

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.digitalchopda.shared.core.designsystem.BrandAccentSoft
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueBorder
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk
import com.digitalchopda.shared.core.designsystem.ChopdaBorder
import com.digitalchopda.shared.core.designsystem.ChopdaBorderSubtle
import com.digitalchopda.shared.core.designsystem.ChopdaCanvas
import com.digitalchopda.shared.core.designsystem.ChopdaCard
import com.digitalchopda.shared.core.designsystem.ChopdaCircleBackButton
import com.digitalchopda.shared.core.designsystem.ChopdaModalDialog
import com.digitalchopda.shared.core.designsystem.ChopdaSurface
import com.digitalchopda.shared.core.designsystem.ChopdaSurfaceVariant
import com.digitalchopda.shared.core.designsystem.EmeraldJamaBg
import com.digitalchopda.shared.core.designsystem.EmeraldJamaInk
import com.digitalchopda.shared.core.designsystem.FONT_FEATURE_TABULAR_NUMBERS
import com.digitalchopda.shared.core.designsystem.HeroRoyalEnd
import com.digitalchopda.shared.core.designsystem.HeroRoyalMid
import com.digitalchopda.shared.core.designsystem.HeroRoyalStart
import com.digitalchopda.shared.core.designsystem.RubyUdharBg
import com.digitalchopda.shared.core.designsystem.RubyUdharInk
import com.digitalchopda.shared.core.designsystem.StatusPill
import com.digitalchopda.shared.core.designsystem.SubscriptionPlansDialog
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextPrimary
import com.digitalchopda.shared.core.designsystem.TextSubtle
import com.digitalchopda.shared.core.designsystem.WarningAmberBg
import com.digitalchopda.shared.core.designsystem.WarningAmberInk
import com.digitalchopda.shared.core.designsystem.WhatsAppGreen
import com.digitalchopda.shared.core.designsystem.bouncyClick
import com.digitalchopda.shared.core.localization.LocalAppStrings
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
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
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
    val strings = LocalAppStrings.current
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
    var showBatchSerialModal by remember { mutableStateOf(false) }
    var isLoadingBatchSerials by remember { mutableStateOf(false) }
    var batchSerialError by remember { mutableStateOf<String?>(null) }
    var productBatches by remember { mutableStateOf<List<com.digitalchopda.shared.network.ApiProductBatchDto>>(emptyList()) }
    var productSerials by remember { mutableStateOf<List<com.digitalchopda.shared.network.ApiProductSerialDto>>(emptyList()) }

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

    fun openBatchSerialsModal(p: Product) {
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
    }

    Scaffold(
        containerColor = ChopdaCanvas,
        topBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                val subtitleText = product?.let { p ->
                    val parts = listOfNotNull(
                        p.sku?.trim()?.takeIf { it.isNotEmpty() && it != "-" && it != "—" }?.let { "SKU $it" },
                        p.categoryName?.trim()?.takeIf { it.isNotEmpty() && it != "-" && it != "—" }
                    )
                    if (parts.isNotEmpty()) parts.joinToString(" · ") else "Item #${productId}"
                } ?: "Item #${productId}"

                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = product?.name ?: strings.productDetailsTitle,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    fontSize = 17.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = subtitleText,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = TextSubtle,
                                    fontSize = 12.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    navigationIcon = {
                        Box(modifier = Modifier.padding(start = 12.dp, end = 8.dp)) {
                            ChopdaCircleBackButton(
                                size = 36.dp,
                                contentDescription = strings.backLabel,
                                onClick = onNavigateBack
                            )
                        }
                    },
                    actions = {
                        product?.let { p ->
                            var showOverflowMenu by remember { mutableStateOf(false) }
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(BentoBlueTint)
                                    .border(1.dp, BrandPrimaryBlueBorder, CircleShape)
                                    .bouncyClick {
                                        if (activeCompany.isExpired) {
                                            showSubscriptionDialog = true
                                        } else {
                                            showEditDialog = true
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit",
                                    tint = BrandPrimaryBlueInk,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                            Box {
                                IconButton(onClick = { showOverflowMenu = true }) {
                                    Icon(
                                        imageVector = Icons.Default.MoreVert,
                                        contentDescription = "More actions",
                                        tint = TextPrimary
                                    )
                                }
                                DropdownMenu(
                                    expanded = showOverflowMenu,
                                    onDismissRequest = { showOverflowMenu = false },
                                    containerColor = ChopdaSurface
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Batches & Serials / IMEI", color = TextPrimary) },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.Inventory2,
                                                contentDescription = null,
                                                tint = BrandPrimaryBlueInk
                                            )
                                        },
                                        onClick = {
                                            showOverflowMenu = false
                                            openBatchSerialsModal(p)
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(strings.shareProductBtn, color = TextPrimary) },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.Share,
                                                contentDescription = null,
                                                tint = BrandPrimaryBlueInk
                                            )
                                        },
                                        onClick = {
                                            showOverflowMenu = false
                                            shareProductWhatsApp(p)
                                        }
                                    )
                                    HorizontalDivider(color = ChopdaBorderSubtle, thickness = 1.dp)
                                    DropdownMenuItem(
                                        text = { Text(strings.deleteProductBtn, color = RubyUdharInk) },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = null,
                                                tint = RubyUdharInk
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
                        containerColor = ChopdaSurface
                    )
                )
                HorizontalDivider(color = ChopdaBorderSubtle, thickness = 1.dp)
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
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // ─── 1. ENTERPRISE HERO STOCK & 2×2 FINANCIAL SUMMARY CARD ───
                item {
                    val isServiceItem = p.itemType.equals("service", ignoreCase = true)
                    val isOutOfStock = !isServiceItem && p.stockQuantity <= 0.0
                    val isLowStock = !isServiceItem && !isOutOfStock && p.minStockAlert > 0.0 && p.stockQuantity <= p.minStockAlert
                    val stockFigure = if (isServiceItem) {
                        "Service"
                    } else if (p.stockQuantity % 1.0 == 0.0) {
                        "${p.stockQuantity.toInt()}"
                    } else {
                        com.digitalchopda.shared.platformFormatDecimal(p.stockQuantity, 1)
                    }
                    val metaChips = buildList {
                        add("GST ${p.gstRate.toInt()}%")
                        p.hsnCode?.trim()?.takeIf { it.isNotEmpty() && it != "-" && it != "—" }?.let { add("HSN $it") }
                        p.categoryName?.trim()?.takeIf { it.isNotEmpty() && it != "-" && it != "—" }?.let { add(it) }
                        if (!isServiceItem && p.minStockAlert > 0.0) {
                            add("Min Alert ${com.digitalchopda.shared.domain.model.formatQuantity(p.minStockAlert)}")
                        }
                    }

                    val heroBg = when {
                        isServiceItem -> BentoBlueTint
                        isOutOfStock -> BentoRoseTint
                        isLowStock -> BentoAmberTint
                        else -> BentoEmeraldTint
                    }
                    val heroBorder = when {
                        isServiceItem -> BrandPrimaryBlueBorder
                        isOutOfStock -> BentoRoseCircle
                        isLowStock -> BentoAmberCircle
                        else -> BentoEmeraldCircle
                    }
                    val heroInk = when {
                        isServiceItem -> BentoBlueInk
                        isOutOfStock -> BentoRoseInk
                        isLowStock -> BentoAmberInk
                        else -> BentoEmeraldInk
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = ChopdaSurface,
                        border = BorderStroke(1.dp, ChopdaBorder)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            // Semantic Tinted Compact Stock Header Band
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(heroBg)
                                    .padding(horizontal = 16.dp, vertical = 14.dp)
                            ) {
                                // Top Row: Large Stock Figure + Unit & Adaptive Status Pill
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isServiceItem) strings.itemTypeLabel else strings.availableStockLabel,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = heroInk.copy(alpha = 0.85f),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.5.sp,
                                                letterSpacing = 0.6.sp
                                            )
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Row(verticalAlignment = Alignment.Bottom) {
                                            Text(
                                                text = stockFigure,
                                                style = MaterialTheme.typography.headlineMedium.copy(
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = heroInk,
                                                    fontSize = if (isServiceItem) 24.sp else 30.sp,
                                                    lineHeight = if (isServiceItem) 28.sp else 34.sp,
                                                    fontFeatureSettings = "tnum"
                                                ),
                                                maxLines = 1
                                            )
                                            if (!isServiceItem) {
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = p.unit.lowercase(),
                                                    style = MaterialTheme.typography.titleSmall.copy(
                                                        color = heroInk.copy(alpha = 0.78f),
                                                        fontWeight = FontWeight.SemiBold,
                                                        fontSize = 14.sp
                                                    ),
                                                    modifier = Modifier.padding(bottom = 4.dp)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    when {
                                        isServiceItem -> StatusPill(
                                            text = strings.serviceLabel,
                                            textColor = BentoBlueInk,
                                            backgroundColor = BentoBlueCircle
                                        )
                                        isOutOfStock -> StatusPill(
                                            text = strings.outOfStockLabel,
                                            textColor = BentoRoseInk,
                                            backgroundColor = BentoRoseCircle
                                        )
                                        isLowStock -> StatusPill(
                                            text = strings.lowStockLabel,
                                            textColor = BentoAmberInk,
                                            backgroundColor = BentoAmberCircle
                                        )
                                        else -> StatusPill(
                                            text = strings.inStockStatus,
                                            textColor = BentoEmeraldInk,
                                            backgroundColor = BentoEmeraldCircle
                                        )
                                    }
                                }

                                // Second Row: Crisp Meta Chips
                                Spacer(modifier = Modifier.height(10.dp))
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    metaChips.forEach { label ->
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(ChopdaSurface)
                                                .border(0.8.dp, heroBorder, RoundedCornerShape(8.dp))
                                                .padding(horizontal = 9.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = TextPrimary,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 11.sp
                                                ),
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(color = heroBorder, thickness = 1.dp)

                            // 2×2 Financial Grid
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 4.dp)
                            ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min)
                            ) {
                                // Top-Left: SELLING PRICE
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(top = 12.dp, bottom = 12.dp, end = 12.dp)
                                ) {
                                    Text(
                                        text = strings.sellingPriceLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = TextSubtle,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.5.sp,
                                            letterSpacing = 0.5.sp
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (p.defaultPrice > 0.0) CurrencyFormatter.formatCurrencyExact(p.defaultPrice) else "Not Set",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = if (p.defaultPrice > 0.0) TextPrimary else TextSubtle,
                                            fontSize = 16.sp,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = if (p.isTaxIncluded) "Incl. GST" else "Excl. GST",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = if (p.isTaxIncluded) EmeraldJamaInk else TextMuted,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 11.sp
                                        )
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .fillMaxHeight()
                                        .background(ChopdaBorderSubtle)
                                )

                                // Top-Right: COST PRICE
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(top = 12.dp, bottom = 12.dp, start = 14.dp)
                                ) {
                                    Text(
                                        text = strings.costPriceLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = TextSubtle,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.5.sp,
                                            letterSpacing = 0.5.sp
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = when {
                                            isServiceItem -> "Non-stock"
                                            hasPurchaseCost -> CurrencyFormatter.formatCurrencyExact(costPrice)
                                            else -> "Not Set"
                                        },
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = if (!isServiceItem && hasPurchaseCost) TextPrimary else TextSubtle,
                                            fontSize = 16.sp,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = when {
                                            isServiceItem -> "Service item"
                                            hasPurchaseCost -> "Per ${p.unit.lowercase()}"
                                            else -> "Add in edit"
                                        },
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = TextMuted,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 11.sp
                                        )
                                    )
                                }
                            }

                            HorizontalDivider(color = ChopdaBorderSubtle, thickness = 1.dp)

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min)
                            ) {
                                // Bottom-Left: STOCK VALUE
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(top = 12.dp, bottom = 2.dp, end = 12.dp)
                                ) {
                                    Text(
                                        text = strings.stockValueLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = TextSubtle,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.5.sp,
                                            letterSpacing = 0.5.sp
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (isServiceItem) "—" else CurrencyFormatter.formatCompactINR(totalRetailVal),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = when {
                                                isServiceItem -> TextSubtle
                                                totalRetailVal < 0.0 -> RubyUdharInk
                                                else -> TextPrimary
                                            },
                                            fontSize = 16.sp,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = when {
                                            isServiceItem -> "Non-stock"
                                            hasPurchaseCost -> "Cost ${CurrencyFormatter.formatCompactINR(totalCostVal)}"
                                            else -> "At retail price"
                                        },
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = TextMuted,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 11.sp
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .fillMaxHeight()
                                        .background(ChopdaBorderSubtle)
                                )

                                // Bottom-Right: UNIT MARGIN
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(top = 12.dp, bottom = 2.dp, start = 14.dp)
                                ) {
                                    Text(
                                        text = strings.unitMarginLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = TextSubtle,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.5.sp,
                                            letterSpacing = 0.5.sp
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    val marginPrefix = if (unitMargin > 0.0) "+" else ""
                                    Text(
                                        text = if (!isServiceItem && hasPurchaseCost) {
                                            "$marginPrefix${CurrencyFormatter.formatCompactINR(unitMargin)}"
                                        } else "—",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = when {
                                                isServiceItem || !hasPurchaseCost -> TextSubtle
                                                unitMargin >= 0.0 -> EmeraldJamaInk
                                                else -> RubyUdharInk
                                            },
                                            fontSize = 16.sp,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = if (!isServiceItem && hasPurchaseCost && p.defaultPrice > 0.0) {
                                            "${com.digitalchopda.shared.platformFormatDecimal(marginPercent, 1)}% margin"
                                        } else {
                                            "Cost price required"
                                        },
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = when {
                                                !isServiceItem && hasPurchaseCost && p.defaultPrice > 0.0 ->
                                                    if (unitMargin >= 0.0) EmeraldJamaInk else RubyUdharInk
                                                else -> TextMuted
                                            },
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 11.sp
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            }
                        }
                    }
                }

                // ─── GODOWN SPLIT CARD ───
                if (activeCompany.multiGodownEnabled && godownSplit.isNotEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = ChopdaSurface,
                            border = BorderStroke(1.dp, ChopdaBorder)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(BentoBlueTint)
                                        .padding(horizontal = 16.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(BentoBlueCircle),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Storefront,
                                            contentDescription = null,
                                            tint = BentoBlueInk,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                    Text(
                                        strings.godownStockSplitLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = BentoBlueInk,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.5.sp,
                                            letterSpacing = 0.6.sp
                                        )
                                    )
                                }
                                HorizontalDivider(color = ChopdaBorderSubtle, thickness = 1.dp)
                                godownSplit.forEachIndexed { idx, gs ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 11.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (gs.isDefault) "${gs.godownName} ★" else gs.godownName,
                                            color = TextPrimary,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.weight(1f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (gs.quantity > 0) BentoEmeraldTint else BentoRoseTint)
                                                .padding(horizontal = 9.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = "${com.digitalchopda.shared.domain.model.formatQuantity(gs.quantity)} ${p.unit}",
                                                color = if (gs.quantity > 0) BentoEmeraldInk else BentoRoseInk,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum")
                                            )
                                        }
                                    }
                                    if (idx < godownSplit.lastIndex) {
                                        HorizontalDivider(
                                            color = ChopdaBorderSubtle,
                                            thickness = 1.dp,
                                            modifier = Modifier.padding(horizontal = 16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // ─── 2. SPACIOUS TACTILE ACTION ROW ───
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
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
                                shape = CircleShape,
                                color = ChopdaSurface,
                                border = BorderStroke(1.dp, ChopdaBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 8.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Inventory2,
                                        contentDescription = strings.adjustStockBtn,
                                        tint = EmeraldJamaInk,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = strings.adjustStockBtn,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            color = TextPrimary,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .clip(CircleShape)
                                .bouncyClick {
                                    if (activeCompany.isExpired) {
                                        showSubscriptionDialog = true
                                    } else {
                                        onNavigateToCreateInvoice(p.id, p.name)
                                    }
                                },
                            shape = CircleShape,
                            color = Color.Transparent
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Brush.horizontalGradient(listOf(HeroRoyalStart, HeroRoyalMid, HeroRoyalEnd)))
                                    .padding(horizontal = 8.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Receipt,
                                    contentDescription = strings.newBillBtn,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = strings.newBillBtn,
                                    style = MaterialTheme.typography.labelLarge.copy(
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
                            shape = CircleShape,
                            color = ChopdaSurface,
                            border = BorderStroke(1.dp, ChopdaBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 8.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Chat,
                                    contentDescription = strings.shareLabel,
                                    tint = WhatsAppGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = strings.shareLabel,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = TextPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp
                                    ),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // ─── 3. SPACIOUS SEGMENTED PILL TAB BAR ───
                item {
                    val serverSalesCount = stockTimeline?.timeline?.count { it.voucherType.equals("sale", ignoreCase = true) } ?: 0
                    val serverInwardCount = stockTimeline?.timeline?.count { it.voucherType.equals("purchase", ignoreCase = true) } ?: 0
                    val tabs = listOf(
                        strings.tabTimeline,
                        "${strings.tabSales} (${maxOf(customerPurchases.size, serverSalesCount)})",
                        "${strings.tabInward} (${maxOf(supplierReceipts.size, serverInwardCount)})",
                        strings.tabSpecs
                    )

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = ChopdaSurfaceVariant,
                        border = BorderStroke(1.dp, ChopdaBorderSubtle)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            tabs.forEachIndexed { index, title ->
                                val isSelected = selectedTab == index
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clip(CircleShape)
                                        .background(if (isSelected) BrandPrimaryBlue else Color.Transparent)
                                        .bouncyClick { selectedTab = index }
                                        .padding(horizontal = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = if (isSelected) Color.White else TextMuted,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 12.sp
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
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(BentoEmeraldTint)
                                            .border(1.dp, BentoEmeraldCircle, RoundedCornerShape(16.dp))
                                            .padding(horizontal = 10.dp, vertical = 10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            strings.inflowLabel,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = BentoEmeraldInk.copy(alpha = 0.85f),
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 0.5.sp
                                            )
                                        )
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            "+${stats.totalInflow.toInt()} ${p.unit}",
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                color = BentoEmeraldInk,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 14.5.sp,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            maxLines = 1
                                        )
                                    }
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(BentoRoseTint)
                                            .border(1.dp, BentoRoseCircle, RoundedCornerShape(16.dp))
                                            .padding(horizontal = 10.dp, vertical = 10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            strings.outflowLabel,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = BentoRoseInk.copy(alpha = 0.85f),
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 0.5.sp
                                            )
                                        )
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            "-${stats.totalOutflow.toInt()} ${p.unit}",
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                color = BentoRoseInk,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 14.5.sp,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            maxLines = 1
                                        )
                                    }
                                    Column(
                                        modifier = Modifier
                                            .weight(0.85f)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(BentoBlueTint)
                                            .border(1.dp, BrandPrimaryBlueBorder, RoundedCornerShape(16.dp))
                                            .padding(horizontal = 10.dp, vertical = 10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            strings.entriesLabel,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = BentoBlueInk.copy(alpha = 0.85f),
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 0.5.sp
                                            )
                                        )
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            "${stats.transactionsCount}",
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                color = BentoBlueInk,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 14.5.sp,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                            items(
                                items = cloudEntries,
                                key = { "cld_${it.voucherType}_${it.voucherId}_${it.itemId}_${it.txDate.orEmpty()}_${it.runningBalance}" }
                            ) { entry ->
                                val isPositive = entry.qtyChange >= 0.0
                                val (typeLabel, badgeBg, badgeInk) = when (entry.voucherType.lowercase()) {
                                    "sale" -> Triple("SALE", RubyUdharBg, RubyUdharInk)
                                    "purchase" -> Triple("PURCHASE", EmeraldJamaBg, EmeraldJamaInk)
                                    "credit_note" -> Triple("RETURN", WarningAmberBg, WarningAmberInk)
                                    "opening" -> Triple("OPENING", BrandAccentSoft, BrandPrimaryBlueInk)
                                    else -> Triple(
                                        "ADJUST",
                                        if (isPositive) EmeraldJamaBg else RubyUdharBg,
                                        if (isPositive) EmeraldJamaInk else RubyUdharInk
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(ChopdaSurface)
                                        .border(1.dp, ChopdaBorder, RoundedCornerShape(16.dp))
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(badgeBg)
                                                    .padding(horizontal = 7.dp, vertical = 2.5.dp)
                                            ) {
                                                Text(
                                                    text = typeLabel,
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = badgeInk
                                                    )
                                                )
                                            }
                                            if (activeCompany.multiGodownEnabled && !entry.godownName.isNullOrBlank()) {
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(BrandAccentSoft)
                                                        .padding(horizontal = 6.dp, vertical = 2.5.dp)
                                                ) {
                                                    Text(
                                                        text = entry.godownName,
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = BrandPrimaryBlueInk
                                                        )
                                                    )
                                                }
                                            }
                                            Text(
                                                text = entry.voucherNumber?.takeIf { it.isNotBlank() } ?: entry.description.orEmpty(),
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    color = TextPrimary,
                                                    fontSize = 13.sp
                                                ),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = listOfNotNull(entry.partyName?.takeIf { it.isNotBlank() }, entry.txDate?.take(10)).joinToString(" • "),
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = TextMuted,
                                                fontSize = 11.5.sp
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(horizontalAlignment = Alignment.End) {
                                        val sign = if (isPositive) "+" else ""
                                        Text(
                                            text = "$sign${if (entry.qtyChange % 1.0 == 0.0) entry.qtyChange.toInt() else entry.qtyChange} ${p.unit}",
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = if (isPositive) EmeraldJamaInk else RubyUdharInk,
                                                fontSize = 14.sp,
                                                fontFeatureSettings = "tnum"
                                            )
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "Bal: ${if (entry.runningBalance % 1.0 == 0.0) entry.runningBalance.toInt() else entry.runningBalance}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = TextSubtle,
                                                fontSize = 11.sp,
                                                fontFeatureSettings = "tnum"
                                            )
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
                            items(
                                items = customerPurchases,
                                key = { "sale_${it.invoiceId}_${it.invoiceNumber}_${it.invoiceDate}_${it.quantity}_${it.totalAmount}" }
                            ) { purchase ->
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
                                            container.shareLauncher.shareText(msg, "Share via WhatsApp")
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
                            items(
                                items = supplierReceipts,
                                key = { "inward_${it.purchaseId}_${it.purchaseNumber}_${it.purchaseDate}_${it.quantity}_${it.totalAmount}" }
                            ) { receipt ->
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
        var detailCategories by remember(activeCompany.id) { mutableStateOf<List<com.digitalchopda.shared.network.ApiProductCategoryDto>>(emptyList()) }
        androidx.compose.runtime.LaunchedEffect(activeCompany.id) {
            productRepository.fetchCategories().onSuccess { detailCategories = it }
        }
        AddEditProductDialog(
            companyId = activeCompany.id,
            product = product,
            categories = detailCategories,
            onCreateCategory = { name ->
                val res = productRepository.createCategory(name)
                res.onSuccess { created -> detailCategories = detailCategories + created }
                res
            },
            onDismiss = { showEditDialog = false },
            onSave = { updatedProd ->
                scope.launch {
                    val res = productRepository.updateProduct(updatedProd)
                    res.fold(
                        onSuccess = {
                            container.feedbackDriver.showToast("Product updated")
                            timelineRefreshTick++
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

    // ─── BATCHES & SERIALS / IMEI DIALOG ───
    if (showBatchSerialModal && product != null) {
        val prod = product!!
        ChopdaModalDialog(
            onDismissRequest = { showBatchSerialModal = false },
            title = "Batches & Serials / IMEI",
            subtitle = prod.name
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (isLoadingBatchSerials) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = BrandPrimaryBlue, strokeWidth = 2.dp)
                        Text("Loading batches & serials...", color = TextMuted, fontSize = 12.sp)
                    }
                } else if (batchSerialError != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(BentoRoseTint)
                            .border(1.dp, BentoRoseCircle, RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(batchSerialError!!, color = BentoRoseInk, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                }

                // Batches Grouped Section
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = ChopdaSurfaceVariant,
                    border = BorderStroke(1.dp, ChopdaBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Batches", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 13.sp)
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(BentoBlueCircle)
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "${productBatches.size}",
                                    color = BentoBlueInk,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                                )
                            }
                        }
                        if (productBatches.isEmpty()) {
                            Text("No batches recorded for this product.", color = TextMuted, fontSize = 12.sp)
                        } else {
                            if (productBatches.size > 10) {
                                Text(
                                    "Showing 10 of ${productBatches.size} batches",
                                    color = TextMuted,
                                    fontSize = 11.sp
                                )
                            }
                            productBatches.take(10).forEach { b ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(ChopdaSurface)
                                        .border(0.8.dp, ChopdaBorderSubtle, RoundedCornerShape(12.dp))
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(b.batchNumber, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp)
                                        b.expiryDate?.let {
                                            Text("Exp: ${it.take(10)}", color = BentoAmberInk, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(BentoBlueTint)
                                            .padding(horizontal = 9.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = "Qty ${b.currentQuantity}",
                                            color = BentoBlueInk,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Serials / IMEI Grouped Section
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = ChopdaSurfaceVariant,
                    border = BorderStroke(1.dp, ChopdaBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Serials / IMEI", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 13.sp)
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(BentoEmeraldCircle)
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "${productSerials.size}",
                                    color = BentoEmeraldInk,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                                )
                            }
                        }
                        if (productSerials.isEmpty()) {
                            Text("No serial/IMEI numbers tracked.", color = TextMuted, fontSize = 12.sp)
                        } else {
                            if (productSerials.size > 15) {
                                Text(
                                    "Showing 15 of ${productSerials.size} serials",
                                    color = TextMuted,
                                    fontSize = 11.sp
                                )
                            }
                            productSerials.take(15).forEach { s ->
                                val imeiText = listOfNotNull(
                                    s.imeiNumber?.takeIf { it.isNotBlank() },
                                    s.imei2?.takeIf { it.isNotBlank() }
                                ).joinToString(" / ")
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(ChopdaSurface)
                                        .border(0.8.dp, ChopdaBorderSubtle, RoundedCornerShape(12.dp))
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(s.serialNumber, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp)
                                        if (imeiText.isNotEmpty()) {
                                            Text(imeiText, color = TextMuted, fontSize = 11.sp)
                                        }
                                    }
                                    val isAvail = s.status.equals("available", ignoreCase = true) || s.status.equals("in_stock", ignoreCase = true)
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(if (isAvail) BentoEmeraldTint else ChopdaSurfaceVariant)
                                            .padding(horizontal = 9.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = s.status.trim().replace('_', ' ').uppercase(),
                                            color = if (isAvail) BentoEmeraldInk else TextMuted,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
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

    // ─── DELETE CONFIRMATION DIALOG ───
    if (showDeleteDialog && product != null) {
        val prod = product!!
        ChopdaModalDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = "Delete Product?",
            subtitle = "Permanent catalog removal",
            icon = Icons.Default.Delete,
            iconTint = RubyUdharInk,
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
                            .height(46.dp),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, ChopdaBorder)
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
                            .height(46.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = RubyUdharInk)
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
        cornerRadius = 16.dp,
        borderColor = ChopdaBorder,
        backgroundColor = ChopdaSurface,
        contentPadding = PaddingValues(14.dp)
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
                            color = TextPrimary,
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
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontFeatureSettings = "tnum"
                        )
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    val normStatus = purchase.status.trim().uppercase()
                    val (badgeLabel, badgeTextColor, badgeBgColor) = when (normStatus) {
                        "PAID" -> Triple("PAID", EmeraldJamaInk, EmeraldJamaBg)
                        "PARTIAL", "PARTIALLY_PAID" -> Triple("PARTIAL", WarningAmberInk, WarningAmberBg)
                        else -> Triple("UNPAID", RubyUdharInk, RubyUdharBg)
                    }
                    StatusPill(
                        text = badgeLabel,
                        textColor = badgeTextColor,
                        backgroundColor = badgeBgColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = ChopdaBorderSubtle, thickness = 1.dp)
            Spacer(modifier = Modifier.height(8.dp))

            // Line Item Details: Quantity, Unit Price & Quick Call/WhatsApp Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Purchased: ${com.digitalchopda.shared.domain.model.formatQuantity(purchase.quantity)} ${unit.lowercase()} @ ${CurrencyFormatter.formatINR(purchase.unitPrice)}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = BrandPrimaryBlueInk,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.5.sp,
                        fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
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
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(BentoEmeraldTint)
                                .border(0.8.dp, BentoEmeraldCircle, CircleShape)
                                .clickable { onWhatsApp(purchase.customerPhone, purchase.customerName) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Chat,
                                contentDescription = "WhatsApp",
                                tint = EmeraldJamaInk,
                                modifier = Modifier.size(14.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(BrandAccentSoft)
                                .border(0.8.dp, BrandPrimaryBlueBorder, CircleShape)
                                .clickable { onCall(purchase.customerPhone) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Call,
                                contentDescription = "Call",
                                tint = BrandPrimaryBlueInk,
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
        cornerRadius = 16.dp,
        borderColor = ChopdaBorder,
        backgroundColor = ChopdaSurface,
        contentPadding = PaddingValues(14.dp)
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
                        .size(36.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(if (isAddition) EmeraldJamaBg else if (isReduction) RubyUdharBg else BrandAccentSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isAddition) Icons.Default.Add else Icons.Default.Inventory2,
                        contentDescription = null,
                        tint = if (isAddition) EmeraldJamaInk else if (isReduction) RubyUdharInk else BrandPrimaryBlueInk,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = adj.reason.ifBlank { "Physical Stock Audit" },
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            fontSize = 13.5.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$dateStr • Prior: ${adj.previousStock.toInt()}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextSubtle,
                            fontSize = 11.5.sp
                        ),
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(horizontalAlignment = Alignment.End) {
                val sign = if (isAddition) "+" else if (isReduction) "-" else "="
                Text(
                    text = "$sign${com.digitalchopda.shared.domain.model.formatQuantity(adj.quantity)} ${unit.lowercase()}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (isAddition) EmeraldJamaInk else if (isReduction) RubyUdharInk else BrandPrimaryBlueInk,
                        fontSize = 14.sp,
                        fontFeatureSettings = "tnum"
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Bal: ${com.digitalchopda.shared.domain.model.formatQuantity(adj.newStock)}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = TextMuted,
                        fontSize = 11.sp,
                        fontFeatureSettings = "tnum"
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
        cornerRadius = 16.dp,
        borderColor = ChopdaBorder,
        backgroundColor = ChopdaSurface,
        contentPadding = PaddingValues(14.dp)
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
                            color = TextPrimary,
                            fontSize = 14.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Bill: ${receipt.purchaseNumber} • $dateStr",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextSubtle,
                            fontSize = 11.5.sp
                        ),
                        maxLines = 1
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "+${com.digitalchopda.shared.domain.model.formatQuantity(receipt.quantity)} ${unit.lowercase()}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = EmeraldJamaInk,
                            fontSize = 14.sp,
                            fontFeatureSettings = "tnum"
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = CurrencyFormatter.formatINR(receipt.totalAmount),
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = BrandPrimaryBlueInk,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.5.sp,
                            fontFeatureSettings = "tnum"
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
        borderColor = ChopdaBorder,
        backgroundColor = ChopdaSurface,
        contentPadding = PaddingValues(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "PRODUCT SPECIFICATIONS & STORE",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextSubtle,
                    letterSpacing = 0.6.sp,
                    fontSize = 10.5.sp
                )
            )

            SpecRow("Full Product Name", product.name)
            SpecRow("Measurement Unit", product.unit)
            SpecRow("HSN / SAC Code", product.hsnCode ?: "Not configured")
            SpecRow("GST Tax Slab", "${product.gstRate.toInt()}%")
            SpecRow("Retail Selling Price", CurrencyFormatter.formatCurrencyExact(product.defaultPrice))
            SpecRow(
                "Estimated Cost Price",
                if (costPrice > 0.0) CurrencyFormatter.formatCurrencyExact(costPrice) else "Not Set"
            )
            SpecRow("SKU / Item Identifier", product.sku ?: "Item Code #${product.id}")
            SpecRow("Barcode", product.barcode ?: "None")
            SpecRow("Min Stock Alert", "${com.digitalchopda.shared.domain.model.formatQuantity(product.minStockAlert)} ${product.unit.uppercase()}")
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
            modifier = Modifier.weight(0.42f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
                fontSize = 12.5.sp,
                fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
            ),
            textAlign = TextAlign.End,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(0.58f)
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
            .padding(vertical = 16.dp),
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
