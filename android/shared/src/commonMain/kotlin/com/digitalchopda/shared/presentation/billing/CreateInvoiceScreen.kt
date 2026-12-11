package com.digitalchopda.shared.presentation.billing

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import com.digitalchopda.shared.LocalChopdaContainer
import com.digitalchopda.shared.PdfScratchStorage
import com.digitalchopda.shared.PlatformBackHandler
import com.digitalchopda.shared.rememberBluetoothPermissionRequester
import com.digitalchopda.shared.rememberPlatformContactPicker
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material3.CircularProgressIndicator
import com.digitalchopda.shared.network.ApiGstinLookupResponse
import com.digitalchopda.shared.core.network.GstUtils
import com.digitalchopda.shared.core.designsystem.ChopdaDocumentProgressOverlay
import com.digitalchopda.shared.core.designsystem.ChopdaModalDialog
import com.digitalchopda.shared.core.designsystem.ChopdaPrimaryButton
import com.digitalchopda.shared.core.designsystem.SubscriptionPlansDialog
import com.digitalchopda.shared.core.designsystem.UniversalShareSheet
import com.digitalchopda.shared.core.document.ReportExportHelper
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.digitalchopda.shared.core.designsystem.ChopdaPdfLoadingOverlay
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalchopda.shared.core.designsystem.BorderStrokeDark
import com.digitalchopda.shared.core.designsystem.BorderStrokeLight
import com.digitalchopda.shared.core.designsystem.BrandAccentSoft
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueDeep
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueLight
import com.digitalchopda.shared.core.designsystem.getAvatarColors
import com.digitalchopda.shared.core.designsystem.DarkNavy
import com.digitalchopda.shared.core.designsystem.ChopdaCard
import com.digitalchopda.shared.core.designsystem.ChopdaClothGradient
import com.digitalchopda.shared.core.designsystem.CoralGradientButton
import com.digitalchopda.shared.core.designsystem.CoralPrimary
import com.digitalchopda.shared.core.designsystem.DangerRed
import com.digitalchopda.shared.core.designsystem.DeepObsidianCanvas
import com.digitalchopda.shared.core.designsystem.ElectricBrandCyan
import com.digitalchopda.shared.core.designsystem.BrandAccentSoft
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueLight
import com.digitalchopda.shared.core.designsystem.EmeraldJamaBg
import com.digitalchopda.shared.core.designsystem.RubyUdharBg
import com.digitalchopda.shared.core.designsystem.getAvatarColors
import com.digitalchopda.shared.core.designsystem.ElevatedSlate
import com.digitalchopda.shared.core.designsystem.EmeraldJama
import com.digitalchopda.shared.core.designsystem.GoldFoilGradient
import com.digitalchopda.shared.core.designsystem.ImperialGold
import com.digitalchopda.shared.core.designsystem.ImperialGoldLight
import com.digitalchopda.shared.core.designsystem.MidnightCardSurface
import com.digitalchopda.shared.core.designsystem.QuantityStepper
import com.digitalchopda.shared.core.designsystem.RubyUdhar
import com.digitalchopda.shared.core.designsystem.StatusPill
import com.digitalchopda.shared.core.designsystem.SuccessGreen
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextSubtle
import com.digitalchopda.shared.core.designsystem.TextWhite
import com.digitalchopda.shared.core.designsystem.WarningAmber
import com.digitalchopda.shared.core.designsystem.bouncyClick
import com.digitalchopda.shared.data.local.entity.CreditNoteEntity
import com.digitalchopda.shared.data.local.entity.CustomerEntity
import com.digitalchopda.shared.data.repository.BillingRepository
import com.digitalchopda.shared.data.repository.CompanyRepository
import com.digitalchopda.shared.data.repository.CreditNoteRepository
import com.digitalchopda.shared.data.repository.PurchaseRepository
import com.digitalchopda.shared.data.repository.CustomerRepository
import com.digitalchopda.shared.data.repository.toDomain
import com.digitalchopda.shared.data.repository.InventoryRepository
import com.digitalchopda.shared.domain.model.Company
import com.digitalchopda.shared.domain.model.InventoryItem
import com.digitalchopda.shared.domain.model.InvoiceStatus
import com.digitalchopda.shared.domain.model.LineItem
import com.digitalchopda.shared.domain.model.PaymentMode
import com.digitalchopda.shared.domain.model.Product
import com.digitalchopda.shared.presentation.products.AddEditProductDialog
import com.digitalchopda.shared.presentation.products.GodownSelectorStrip
import androidx.compose.ui.text.style.TextOverflow
import com.digitalchopda.shared.core.localization.LocalAppStrings
import com.digitalchopda.shared.domain.usecase.CreateInvoiceUseCase
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.digitalchopda.shared.util.CurrencyFormatter
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateInvoiceScreen(
    billingRepository: BillingRepository,
    companyRepository: CompanyRepository,
    inventoryRepository: InventoryRepository,
    customerRepository: CustomerRepository,
    pdfStorage: PdfScratchStorage? = null,
    productRepository: com.digitalchopda.shared.data.repository.ProductRepository? = null,
    quotationRepository: com.digitalchopda.shared.data.repository.QuotationRepository? = null,
    purchaseRepository: com.digitalchopda.shared.data.repository.PurchaseRepository? = null,
    creditNoteRepository: com.digitalchopda.shared.data.repository.CreditNoteRepository? = null,
    initialMode: String = "invoice",
    editId: Long = 0L,
    initialPartyId: Long = 0L,
    initialPartyName: String = "",
    initialPartyPhone: String = "",
    initialProductId: Long = 0L,
    initialProductName: String = "",
    initialInvoiceId: Long = 0L,
    initialStorefrontOrderId: Long = 0L,
    onNavigateBack: () -> Unit,
    onNavigateToDocumentDetail: (docType: String, docId: Long) -> Unit = { _, _ -> },
    onNavigateToPdfViewer: (filePath: String, invoiceId: Long, customerName: String, customerPhone: String, invoiceNumber: String, docType: String, serverOrderId: Long) -> Unit = { _, _, _, _, _, _, _ -> },
    onPurchaseRecorded: () -> Unit = {},
    onCreditNoteCreated: (CreditNoteEntity, String) -> Unit = { _, _ -> },
    viewModel: InvoiceViewModel = androidx.lifecycle.viewmodel.compose.viewModel {
        InvoiceViewModel(
            billingRepository,
            companyRepository,
            inventoryRepository,
            customerRepository,
            productRepository,
            quotationRepository,
            purchaseRepository,
            creditNoteRepository
        )
    }
) {
    val container = LocalChopdaContainer.current
    val resolvedPdfStorage = pdfStorage ?: container.pdfStorage
    val scope = rememberCoroutineScope()
    val strings = LocalAppStrings.current

    var autoAddedProductForQuantity by remember { mutableStateOf<Product?>(null) }
    var hasAutoAddedInitialProduct by remember { mutableStateOf(false) }
    var editingLineItemIndex by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(initialMode, editId, initialPartyId, initialPartyName, initialPartyPhone, initialInvoiceId) {
        val skipNext = editId > 0L
        when {
            initialMode.equals("quotation", ignoreCase = true) -> {
                viewModel.setDocumentMode(InvoiceViewModel.DocumentMode.QUOTATION, skipNextNumberFetch = skipNext)
            }
            initialMode.equals("proforma", ignoreCase = true) -> {
                viewModel.setQuotationDocType("proforma")
                viewModel.setDocumentMode(InvoiceViewModel.DocumentMode.QUOTATION, skipNextNumberFetch = skipNext)
            }
            initialMode.equals("purchase", ignoreCase = true) -> {
                viewModel.setDocumentMode(InvoiceViewModel.DocumentMode.PURCHASE, skipNextNumberFetch = skipNext)
            }
            initialMode.equals("credit_note", ignoreCase = true) ||
            initialMode.equals("sales_return", ignoreCase = true) ||
            initialMode.equals("return", ignoreCase = true) -> {
                viewModel.setDocumentMode(InvoiceViewModel.DocumentMode.SALES_RETURN, skipNextNumberFetch = skipNext)
            }
            else -> {
                viewModel.setDocumentMode(InvoiceViewModel.DocumentMode.INVOICE, skipNextNumberFetch = skipNext)
            }
        }
        if (editId > 0L) {
            viewModel.loadDocumentForEdit(initialMode, editId)
        } else if (initialPartyId > 0L || initialPartyName.isNotBlank()) {
            viewModel.preselectParty(
                partyName = initialPartyName,
                partyPhone = initialPartyPhone,
                partyId = initialPartyId
            )
        }
        if (editId <= 0L && initialStorefrontOrderId > 0L) {
            viewModel.loadFromStorefrontOrder(initialStorefrontOrderId)
        }
        if (initialInvoiceId > 0L) {
            val pastInvs = viewModel.pastInvoices.value
            val matchInv = pastInvs.firstOrNull { it.id == initialInvoiceId || it.serverOrderId == initialInvoiceId }
            if (matchInv != null) {
                viewModel.selectInvoiceForReturn(matchInv)
            }
        }
    }

    val activeCompany by viewModel.activeCompany.collectAsState()
    var showSubscriptionDialog by remember { mutableStateOf(false) }
    val invoiceNumber by viewModel.invoiceNumber.collectAsState()
    val customerName by viewModel.customerName.collectAsState()
    val customerPhone by viewModel.customerPhone.collectAsState()
    val customerGstin by viewModel.customerGstin.collectAsState()
    val isInterstate by viewModel.isInterstate.collectAsState()
    val selectedStatus by viewModel.selectedStatus.collectAsState()
    val paidAmount by viewModel.paidAmount.collectAsState()
    val selectedPaymentMode by viewModel.selectedPaymentMode.collectAsState()
    val lineItems by viewModel.lineItems.collectAsState()
    val taxCalc by viewModel.taxCalculation.collectAsState()
    val stockItems by viewModel.stockItems.collectAsState()
    val catalogProducts by viewModel.catalogProducts.collectAsState()
    val existingCustomers by viewModel.matchingCustomers.collectAsState()
    val isSaving by viewModel.isSaving.collectAsState()
    val documentMode by viewModel.documentMode.collectAsState()
    val selectedGodownId by viewModel.selectedGodownId.collectAsState()
    val quotationDocType by viewModel.quotationDocType.collectAsState()
    val supplierInvoiceNo by viewModel.supplierInvoiceNo.collectAsState()
    val originalInvoiceNumber by viewModel.originalInvoiceNumber.collectAsState()
    val returnReason by viewModel.returnReason.collectAsState()
    val pastInvoices by viewModel.pastInvoices.collectAsState()
    val remarks by viewModel.remarks.collectAsState()
    val availableCreditsForParty by viewModel.availableCreditsForParty.collectAsState()
    val applyAvailableCredits by viewModel.applyAvailableCredits.collectAsState()
    val discountState by viewModel.discountState.collectAsState()
    var showEntityDiscountEditor by remember { mutableStateOf(false) }
    var showReturnReasonDropdown by remember { mutableStateOf(false) }
    var showPastInvoicesDropdown by remember { mutableStateOf(false) }

    LaunchedEffect(pastInvoices, initialInvoiceId) {
        if (initialInvoiceId > 0L && pastInvoices.isNotEmpty()) {
            val matchInv = pastInvoices.firstOrNull { it.id == initialInvoiceId || it.serverOrderId == initialInvoiceId }
            if (matchInv != null && viewModel.originalInvoiceId.value == null) {
                viewModel.selectInvoiceForReturn(matchInv)
            }
        }
    }

    LaunchedEffect(catalogProducts, initialProductId, initialProductName) {
        if (!hasAutoAddedInitialProduct && (initialProductId > 0L || initialProductName.isNotBlank())) {
            val prod = catalogProducts.firstOrNull {
                (initialProductId > 0L && it.id == initialProductId) ||
                (initialProductName.isNotBlank() && it.name.equals(initialProductName, ignoreCase = true))
            } ?: if (initialProductId > 0L) {
                productRepository?.getProductById(initialProductId)
            } else null

            if (prod != null) {
                hasAutoAddedInitialProduct = true
                viewModel.addProductFromCatalog(prod, quantity = 1)
                autoAddedProductForQuantity = prod
            } else if (catalogProducts.isNotEmpty() && initialProductName.isNotBlank()) {
                hasAutoAddedInitialProduct = true
                val fallbackProd = Product(
                    id = if (initialProductId > 0L) initialProductId else com.digitalchopda.shared.currentEpochMillis(),
                    companyId = activeCompany.id,
                    name = initialProductName,
                    defaultPrice = 0.0,
                    stockQuantity = 0.0,
                    unit = "pcs"
                )
                viewModel.addProductFromCatalog(fallbackProd, quantity = 1)
                autoAddedProductForQuantity = fallbackProd
            }
        }
    }

    var showAddItemDialog by remember { mutableStateOf(false) }
    var showDirectAddProductPrompt by remember { mutableStateOf(false) }
    var productQuickFilter by remember { mutableStateOf("") }
    val filteredCatalogProducts = remember(catalogProducts, productQuickFilter) {
        if (productQuickFilter.isBlank()) catalogProducts
        else catalogProducts.filter {
            it.name.contains(productQuickFilter, ignoreCase = true) ||
                    it.hsnCode.orEmpty().contains(productQuickFilter, ignoreCase = true)
        }
    }
    var showCustomerModal by remember { mutableStateOf(false) }
    var partyDropdownExpanded by remember { mutableStateOf(false) }
    var partySearchQuery by remember { mutableStateOf("") }
    var showThermalPreview by remember { mutableStateOf(false) }
    var showUpiQrDialog by remember { mutableStateOf(false) }
    var showBarcodeScanner by remember { mutableStateOf(false) }
    var showDiscardConfirmDialog by remember { mutableStateOf(false) }
    val thermalSheetState = rememberModalBottomSheetState()
    var billSuccessData by remember { mutableStateOf<BillSuccessData?>(null) }
    var showCreatedWhatsAppDialog by remember { mutableStateOf(false) }
    var showUniversalShareSheet by remember { mutableStateOf(false) }

    val hasUnsavedDraft = lineItems.isNotEmpty() || remarks.isNotBlank() ||
        (customerName.isNotBlank() && customerName != "Walk-in Customer")
    val attemptNavigateBack: () -> Unit = {
        if (hasUnsavedDraft && billSuccessData == null && !isSaving) {
            showDiscardConfirmDialog = true
        } else {
            onNavigateBack()
        }
    }

    PlatformBackHandler(enabled = hasUnsavedDraft && billSuccessData == null && !isSaving) {
        showDiscardConfirmDialog = true
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.then(if (isSaving) Modifier.blur(14.dp) else Modifier),
            containerColor = DeepObsidianCanvas,
            topBar = {
                Column(modifier = Modifier.fillMaxWidth()) {
                TopAppBar(
                navigationIcon = {
                    IconButton(onClick = attemptNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = DarkNavy
                        )
                    }
                },
                title = {
                    Column {
                        val titleText = when (documentMode) {
                            InvoiceViewModel.DocumentMode.QUOTATION ->
                                if (quotationDocType == "proforma") "Pro-Forma Invoice" else "Quotation Estimate"
                            InvoiceViewModel.DocumentMode.PURCHASE -> "Inward Purchase"
                            InvoiceViewModel.DocumentMode.SALES_RETURN -> "Sales Return"
                            else -> "Quick Billing"
                        }
                        Text(
                            text = titleText,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                color = DarkNavy,
                                letterSpacing = 0.3.sp,
                                fontSize = 16.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val (badgeBg, badgeBorder, badgeText, badgeColor) = when (documentMode) {
                                InvoiceViewModel.DocumentMode.QUOTATION ->
                                    if (quotationDocType == "proforma") {
                                        listOf(BrandAccentSoft, com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueBorder, "PI", com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk)
                                    } else {
                                        listOf(com.digitalchopda.shared.core.designsystem.WarningAmberBg, com.digitalchopda.shared.core.designsystem.WarningAmberBorder, "QUOTE", com.digitalchopda.shared.core.designsystem.WarningAmberInk)
                                    }
                                InvoiceViewModel.DocumentMode.PURCHASE -> listOf(EmeraldJamaBg, com.digitalchopda.shared.core.designsystem.EmeraldJamaBorder, "INWARD", com.digitalchopda.shared.core.designsystem.EmeraldJamaInk)
                                InvoiceViewModel.DocumentMode.SALES_RETURN -> listOf(RubyUdharBg, com.digitalchopda.shared.core.designsystem.RubyUdharBorder, "RETURN", com.digitalchopda.shared.core.designsystem.RubyUdharInk)
                                else -> listOf(BrandAccentSoft, com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueBorder, "POS", com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(badgeBg as Color)
                                    .border(1.dp, badgeBorder as Color, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = badgeText as String,
                                    color = badgeColor as Color,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(5.dp))
                            val modeSubtitle = when (documentMode) {
                                InvoiceViewModel.DocumentMode.QUOTATION ->
                                    if (quotationDocType == "proforma") "Pro-Forma Invoice" else "Quotation / Estimate"
                                InvoiceViewModel.DocumentMode.PURCHASE -> "Inward Purchase Bill"
                                InvoiceViewModel.DocumentMode.SALES_RETURN -> "Credit Note / Return"
                                else -> "Tax Invoice"
                            }
                            Text(
                                text = "${activeCompany.firmName.ifBlank { "ABC TRADERS" }} • $modeSubtitle",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 11.sp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                },
                actions = {},
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MidnightCardSurface
                )
            )
            HorizontalDivider(color = BorderStrokeDark, thickness = 0.8.dp)
                }
        },
        bottomBar = {
            // Sleek Floating Action Bar cleanly positioned above Dock and soft keyboard
            Surface(
                color = Color.Transparent,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                val isQuotationMode = documentMode == InvoiceViewModel.DocumentMode.QUOTATION
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Draft Pill
                    Box(
                        modifier = Modifier
                            .height(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MidnightCardSurface)
                            .border(1.dp, BorderStrokeDark, RoundedCornerShape(12.dp))
                            .shadow(2.dp, RoundedCornerShape(12.dp), spotColor = Color(0x0F0F172A))
                            .bouncyClick {
                                container.feedbackDriver.showToast("Draft Saved")
                                onNavigateBack()
                            }
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("📄", fontSize = 12.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Draft",
                                color = DarkNavy,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            )
                        }
                    }

                    // 🖨️ Quick Thermal Print Trigger
                    Box(
                        modifier = Modifier
                            .height(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MidnightCardSurface)
                            .border(1.dp, BorderStrokeDark, RoundedCornerShape(12.dp))
                            .shadow(2.dp, RoundedCornerShape(12.dp), spotColor = Color(0x0F0F172A))
                            .bouncyClick { showThermalPreview = true }
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🖨️", fontSize = 12.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Print",
                                color = DarkNavy,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            )
                        }
                    }

                    // Full-width Primary CTA: SAVE & SEND
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(BrandPrimaryBlue, BrandPrimaryBlueLight)
                                )
                            )
                            .shadow(4.dp, RoundedCornerShape(12.dp), spotColor = BrandPrimaryBlue.copy(alpha = 0.35f))
                            .bouncyClick {
                                if (isSaving) return@bouncyClick
                                if (activeCompany.isExpired) {
                                    showSubscriptionDialog = true
                                    return@bouncyClick
                                }
                                if (lineItems.isEmpty()) {
                                    container.feedbackDriver.showToast("Please add at least 1 product to the bill")
                                    showAddItemDialog = true
                                    return@bouncyClick
                                }
                                val isQuote = documentMode == InvoiceViewModel.DocumentMode.QUOTATION
                                val isPurchase = documentMode == InvoiceViewModel.DocumentMode.PURCHASE
                                val isReturn = documentMode == InvoiceViewModel.DocumentMode.SALES_RETURN
                                viewModel.saveInvoice(
                                    pdfStorage = resolvedPdfStorage,
                                    syncTrigger = container.syncTrigger,
                                    isQuotation = isQuote,
                                    onSuccess = { invoice, pdfPath ->
                                        if (isPurchase) {
                                            container.feedbackDriver.showToast("✓ Inward purchase recorded! Stock added.")
                                            onPurchaseRecorded()
                                            onNavigateBack()
                                        } else if (isReturn) {
                                            container.feedbackDriver.showToast("✓ Credit Note ${invoice.invoiceNumber} Issued")
                                            val dummyEntity = CreditNoteEntity(
                                                id = invoice.id,
                                                companyId = activeCompany.id,
                                                creditNoteNumber = invoice.invoiceNumber,
                                                customerName = invoice.customerName,
                                                customerPhone = invoice.customerPhone,
                                                totalAmount = invoice.grandTotal
                                            )
                                            onCreditNoteCreated(dummyEntity, pdfPath)
                                            onNavigateToPdfViewer(
                                                pdfPath,
                                                invoice.id,
                                                invoice.customerName,
                                                invoice.customerPhone,
                                                invoice.invoiceNumber,
                                                "credit_note",
                                                invoice.serverOrderId ?: 0L
                                            )
                                        } else {
                                            container.soundEffectsDriver.announceInvoiceCreated(invoice.invoiceNumber, invoice.grandTotal)
                                            val docType = if (isQuote) "quotation" else "invoice"
                                            val docTypeTitle = when {
                                                isQuote && quotationDocType == "proforma" -> "Pro-Forma Invoice"
                                                isQuote -> "Quotation"
                                                else -> "Tax Invoice"
                                            }
                                            billSuccessData = BillSuccessData(
                                                docType = docType,
                                                docTypeTitle = docTypeTitle,
                                                invoiceId = invoice.id,
                                                invoiceNumber = invoice.invoiceNumber,
                                                customerName = invoice.customerName,
                                                customerPhone = invoice.customerPhone,
                                                grandTotal = invoice.grandTotal,
                                                pdfPath = pdfPath,
                                                serverOrderId = invoice.serverOrderId
                                            )
                                        }
                                    },
                                    onError = { err ->
                                        container.feedbackDriver.showToast("Error: ${err.message}", isError = true)
                                    }
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val ctaText = when (documentMode) {
                                InvoiceViewModel.DocumentMode.PURCHASE -> "➤ RECORD PURCHASE (${CurrencyFormatter.formatCurrency(taxCalc.grandTotal)})"
                                InvoiceViewModel.DocumentMode.SALES_RETURN -> "➤ ISSUE RETURN (${CurrencyFormatter.formatCurrency(taxCalc.grandTotal)})"
                                InvoiceViewModel.DocumentMode.QUOTATION ->
                                    if (quotationDocType == "proforma") {
                                        "➤ SEND PRO-FORMA (${CurrencyFormatter.formatCurrency(taxCalc.grandTotal)})"
                                    } else {
                                        "➤ SEND QUOTE (${CurrencyFormatter.formatCurrency(taxCalc.grandTotal)})"
                                    }
                                else -> "➤ SAVE & SEND (${CurrencyFormatter.formatCurrency(taxCalc.grandTotal)})"
                            }
                            Text(
                                text = ctaText,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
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
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 10.dp, bottom = 90.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 📑 Document Mode Selector: Tax Invoice vs Quotation / Estimate (only shown for sales/estimate)
            if (documentMode == InvoiceViewModel.DocumentMode.INVOICE || documentMode == InvoiceViewModel.DocumentMode.QUOTATION) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(MidnightCardSurface)
                            .border(1.dp, BorderStrokeDark, RoundedCornerShape(10.dp))
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val isInvoice = documentMode == InvoiceViewModel.DocumentMode.INVOICE
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isInvoice) BrandPrimaryBlue else Color.Transparent)
                                .clickable { viewModel.setDocumentMode(InvoiceViewModel.DocumentMode.INVOICE) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Tax Invoice (GST)",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (isInvoice) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isInvoice) Color.White else TextMuted,
                                    fontSize = 12.sp
                                )
                            )
                        }

                        val isQuotation = documentMode == InvoiceViewModel.DocumentMode.QUOTATION
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isQuotation) BrandPrimaryBlue else Color.Transparent)
                                .clickable { viewModel.setDocumentMode(InvoiceViewModel.DocumentMode.QUOTATION) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Quotation / Pro-Forma",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (isQuotation) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isQuotation) Color.White else TextMuted,
                                    fontSize = 12.sp
                                )
                            )
                        }
                    }

                    if (documentMode == InvoiceViewModel.DocumentMode.QUOTATION) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("quotation" to "Estimate / Quote", "proforma" to "Pro-Forma Invoice (PI)").forEach { (typeKey, label) ->
                                val selected = quotationDocType == typeKey
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { viewModel.setQuotationDocType(typeKey) },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (selected) BrandPrimaryBlue.copy(alpha = 0.14f) else ElevatedSlate,
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp,
                                        if (selected) BrandPrimaryBlue else BorderStrokeDark
                                    )
                                ) {
                                    Text(
                                        text = label,
                                        modifier = Modifier.padding(vertical = 7.dp, horizontal = 10.dp),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) BrandPrimaryBlue else TextMuted
                                        ),
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ─── 2. MERGED CUSTOMER & INVOICE META CARD ───
            item {
                ChopdaCard {
                    // Top row: DC/26-27/01009 | 15-Oct-2026
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = invoiceNumber.ifBlank { "DC/26-27/01009" },
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = DarkNavy,
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp
                            )
                        )

                        val dateStr = remember { com.digitalchopda.shared.util.DateTimeUtils.formatDashDate() }
                        Text(
                            text = dateStr,
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = TextMuted,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(color = BorderStrokeDark, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(8.dp))

                    if (activeCompany.multiGodownEnabled) {
                        val godownLabel = when (documentMode) {
                            InvoiceViewModel.DocumentMode.PURCHASE -> "Receive Into Godown"
                            InvoiceViewModel.DocumentMode.SALES_RETURN -> "Restock To Godown"
                            else -> "Dispatch From Godown"
                        }
                        GodownSelectorStrip(
                            company = activeCompany,
                            productRepository = container.productRepository,
                            label = godownLabel,
                            selectedGodownId = selectedGodownId,
                            onSelectGodown = { viewModel.setSelectedGodownId(it) },
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        HorizontalDivider(color = BorderStrokeDark, thickness = 1.dp)
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    // Bottom section: Choose Party (Customer / Prospect) with interactive Dropdown
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = documentMode.partyLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextSubtle,
                                letterSpacing = 0.5.sp,
                                fontSize = 11.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "⚡ Edit / Custom",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = BrandPrimaryBlue,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                ),
                                maxLines = 1,
                                modifier = Modifier.clickable { showCustomerModal = true }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Box(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(ElevatedSlate)
                                .border(
                                    1.dp,
                                    if (partyDropdownExpanded) BrandPrimaryBlue else BorderStrokeDark,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { partyDropdownExpanded = !partyDropdownExpanded }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val (custAvatarBg, custAvatarText) = getAvatarColors(customerName)
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(custAvatarBg),
                                contentAlignment = Alignment.Center
                            ) {
                                if (customerName.isNotBlank()) {
                                    Text(
                                        text = customerName.take(2).uppercase(),
                                        color = custAvatarText,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = null,
                                        tint = custAvatarText,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = customerName.ifBlank {
                                        when (documentMode) {
                                            InvoiceViewModel.DocumentMode.PURCHASE -> "Choose Supplier / Vendor..."
                                            InvoiceViewModel.DocumentMode.SALES_RETURN -> "Choose Customer / Party..."
                                            InvoiceViewModel.DocumentMode.QUOTATION -> "Choose Party / Prospect..."
                                            else -> "Choose Party / Customer..."
                                        }
                                    },
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = if (customerName.isNotBlank()) DarkNavy else TextMuted,
                                        fontSize = 14.sp
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                val partySubtitle = buildString {
                                    if (customerPhone.isNotBlank()) append(customerPhone)
                                    if (customerGstin.isNotBlank()) {
                                        if (isNotEmpty()) append(" • ")
                                        append("GST: $customerGstin")
                                    }
                                    if (isEmpty()) append("Tap to choose party from ledger")
                                }
                                Text(
                                    text = partySubtitle,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = TextMuted,
                                        fontSize = 11.sp
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Spacer(modifier = Modifier.width(6.dp))

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(ElevatedSlate)
                                    .padding(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (partyDropdownExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                    contentDescription = "Toggle party dropdown",
                                    tint = BrandPrimaryBlue,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        // Dropdown Menu
                        DropdownMenu(
                            expanded = partyDropdownExpanded,
                            onDismissRequest = {
                                partyDropdownExpanded = false
                                partySearchQuery = ""
                            },
                            modifier = Modifier
                                .background(MidnightCardSurface)
                                .border(1.dp, BorderStrokeDark, RoundedCornerShape(12.dp))
                                .widthIn(min = 290.dp, max = 350.dp)
                                .heightIn(max = 420.dp)
                        ) {
                            // Search field
                            OutlinedTextField(
                                value = partySearchQuery,
                                onValueChange = { partySearchQuery = it },
                                placeholder = { Text("Search party by name or phone...", color = TextMuted, fontSize = 12.sp) },
                                leadingIcon = {
                                    Icon(Icons.Default.Search, contentDescription = null, tint = BrandPrimaryBlue, modifier = Modifier.size(18.dp))
                                },
                                trailingIcon = {
                                    if (partySearchQuery.isNotBlank()) {
                                        IconButton(onClick = { partySearchQuery = "" }, modifier = Modifier.size(20.dp)) {
                                            Icon(Icons.Default.Delete, contentDescription = "Clear", tint = TextMuted, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(8.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = ElevatedSlate,
                                    unfocusedContainerColor = ElevatedSlate,
                                    focusedTextColor = TextWhite,
                                    unfocusedTextColor = TextWhite,
                                    focusedBorderColor = BrandPrimaryBlue,
                                    unfocusedBorderColor = BorderStrokeDark
                                )
                            )

                            // Quick Item: Walk-in Customer (Cash Sale)
                            DropdownMenuItem(
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(ElevatedSlate),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.PersonOutline,
                                                contentDescription = null,
                                                tint = EmeraldJama,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = "Walk-in Customer (Cash Sale)",
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    color = TextWhite,
                                                    fontSize = 12.sp
                                                )
                                            )
                                            Text(
                                                text = "Direct billing without khata record",
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    color = TextMuted,
                                                    fontSize = 10.sp
                                                )
                                            )
                                        }
                                    }
                                },
                                onClick = {
                                    viewModel.setCustomer("Walk-in Customer", "", "")
                                    partyDropdownExpanded = false
                                    partySearchQuery = ""
                                }
                            )

                            // Quick Item: + Add New Party / Custom Details
                            DropdownMenuItem(
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(BrandPrimaryBlue.copy(alpha = 0.2f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Add,
                                                contentDescription = null,
                                                tint = BrandPrimaryBlue,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = "+ Add New Party / Custom Details…",
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    color = BrandPrimaryBlue,
                                                    fontSize = 12.sp
                                                )
                                            )
                                            Text(
                                                text = "Manual entry, GSTIN, or phonebook contacts",
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    color = TextMuted,
                                                    fontSize = 10.sp
                                                )
                                            )
                                        }
                                    }
                                },
                                onClick = {
                                    partyDropdownExpanded = false
                                    partySearchQuery = ""
                                    showCustomerModal = true
                                }
                            )

                            HorizontalDivider(color = BorderStrokeDark, thickness = 1.dp)

                            val filteredParties = if (partySearchQuery.isBlank()) {
                                existingCustomers
                            } else {
                                existingCustomers.filter {
                                    it.name.contains(partySearchQuery, ignoreCase = true) ||
                                    it.phone.contains(partySearchQuery) ||
                                    it.gstin.contains(partySearchQuery, ignoreCase = true)
                                }
                            }

                            if (filteredParties.isEmpty()) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "No parties found matching \"$partySearchQuery\"",
                                            style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 12.sp)
                                        )
                                    },
                                    onClick = {}
                                )
                            } else {
                                filteredParties.forEach { cust ->
                                    val isSelected = customerName.equals(cust.name, ignoreCase = true) &&
                                            (customerPhone.isBlank() || cust.phone.isBlank() || customerPhone == cust.phone)
                                    val (cAvatarBg, cAvatarText) = getAvatarColors(cust.name)

                                    DropdownMenuItem(
                                        text = {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(28.dp)
                                                        .clip(CircleShape)
                                                        .background(cAvatarBg),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = cust.name.take(2).uppercase().ifBlank { "P" },
                                                        color = cAvatarText,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 11.sp
                                                    )
                                                }

                                                Spacer(modifier = Modifier.width(10.dp))

                                                Column(modifier = Modifier.weight(1f)) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Text(
                                                            text = cust.name,
                                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                                                color = if (isSelected) ImperialGoldLight else TextWhite,
                                                                fontSize = 13.sp
                                                            ),
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        if (cust.partyTag.isNotBlank() && cust.partyTag != "Active Party") {
                                                            Spacer(modifier = Modifier.width(6.dp))
                                                            Text(
                                                                text = cust.partyTag,
                                                                style = MaterialTheme.typography.labelSmall.copy(
                                                                    fontSize = 9.sp,
                                                                    color = TextMuted,
                                                                    fontWeight = FontWeight.Medium
                                                                ),
                                                                modifier = Modifier
                                                                    .clip(RoundedCornerShape(4.dp))
                                                                    .background(ElevatedSlate)
                                                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                                                            )
                                                        }
                                                    }

                                                    val line2 = buildString {
                                                        if (cust.phone.isNotBlank()) append(cust.phone)
                                                        if (cust.gstin.isNotBlank()) {
                                                            if (isNotEmpty()) append(" • ")
                                                            append("GST: ${cust.gstin}")
                                                        }
                                                    }
                                                    if (line2.isNotBlank()) {
                                                        Text(
                                                            text = line2,
                                                            style = MaterialTheme.typography.bodySmall.copy(
                                                                color = TextMuted,
                                                                fontSize = 10.sp
                                                            ),
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }

                                                if (isSelected) {
                                                    Icon(
                                                        imageVector = Icons.Default.Check,
                                                        contentDescription = "Selected",
                                                        tint = ImperialGoldLight,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        },
                                        onClick = {
                                            viewModel.setCustomer(cust.name, cust.phone, cust.gstin, cust.state, cust.id)
                                            partyDropdownExpanded = false
                                            partySearchQuery = ""
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // ─── POLYMORPHIC METADATA ROW ("The Other Field for Input") ───
                    if (documentMode == InvoiceViewModel.DocumentMode.PURCHASE) {
                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = BorderStrokeDark.copy(alpha = 0.5f), thickness = 1.dp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = supplierInvoiceNo,
                                onValueChange = { viewModel.setSupplierInvoiceNo(it) },
                                label = { Text("Vendor Bill # / Inv No", fontSize = 11.sp) },
                                placeholder = { Text("e.g. VEND/2026/089", fontSize = 11.sp, color = TextMuted) },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                textStyle = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, color = DarkNavy),
                                shape = RoundedCornerShape(8.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = ElevatedSlate,
                                    unfocusedContainerColor = ElevatedSlate,
                                    focusedBorderColor = BrandPrimaryBlue,
                                    unfocusedBorderColor = BorderStrokeDark
                                )
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ElevatedSlate)
                                    .border(1.dp, BorderStrokeDark, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp, vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Receipt,
                                        contentDescription = null,
                                        tint = WarningAmber,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Inward Cargo",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = WarningAmber,
                                            fontSize = 11.sp
                                        )
                                    )
                                }
                            }
                        }
                    }

                    if (documentMode == InvoiceViewModel.DocumentMode.SALES_RETURN) {
                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = BorderStrokeDark.copy(alpha = 0.5f), thickness = 1.dp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Return Reason Dropdown
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ElevatedSlate)
                                    .border(1.dp, if (showReturnReasonDropdown) RubyUdhar else BorderStrokeDark, RoundedCornerShape(8.dp))
                                    .clickable { showReturnReasonDropdown = !showReturnReasonDropdown }
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Column {
                                    Text(
                                        text = "RETURN REASON",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextMuted
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = returnReason.ifBlank { "Select Reason" },
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontWeight = FontWeight.SemiBold,
                                                color = RubyUdhar,
                                                fontSize = 11.sp
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        Icon(
                                            imageVector = Icons.Default.ArrowDropDown,
                                            contentDescription = null,
                                            tint = RubyUdhar,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                DropdownMenu(
                                    expanded = showReturnReasonDropdown,
                                    onDismissRequest = { showReturnReasonDropdown = false },
                                    modifier = Modifier
                                        .background(MidnightCardSurface)
                                        .border(1.dp, BorderStrokeDark, RoundedCornerShape(10.dp))
                                ) {
                                    viewModel.availableReturnReasons.forEach { reason ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = reason,
                                                    color = if (reason == returnReason) RubyUdhar else TextWhite,
                                                    fontWeight = if (reason == returnReason) FontWeight.Bold else FontWeight.Normal,
                                                    fontSize = 12.sp
                                                )
                                            },
                                            onClick = {
                                                viewModel.setReturnReason(reason)
                                                showReturnReasonDropdown = false
                                            }
                                        )
                                    }
                                }
                            }

                            // Original Bill Reference Dropdown
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ElevatedSlate)
                                    .border(1.dp, if (showPastInvoicesDropdown) BrandPrimaryBlue else BorderStrokeDark, RoundedCornerShape(8.dp))
                                    .clickable { showPastInvoicesDropdown = !showPastInvoicesDropdown }
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Column {
                                    Text(
                                        text = "ORIGINAL BILL REF",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextMuted
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = originalInvoiceNumber.ifBlank { "Select Invoice" },
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (originalInvoiceNumber.isNotBlank()) BrandPrimaryBlue else TextMuted,
                                                fontSize = 11.sp
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        Icon(
                                            imageVector = Icons.Default.ArrowDropDown,
                                            contentDescription = null,
                                            tint = BrandPrimaryBlue,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                DropdownMenu(
                                    expanded = showPastInvoicesDropdown,
                                    onDismissRequest = { showPastInvoicesDropdown = false },
                                    modifier = Modifier
                                        .background(MidnightCardSurface)
                                        .border(1.dp, BorderStrokeDark, RoundedCornerShape(10.dp))
                                        .heightIn(max = 280.dp)
                                ) {
                                    if (pastInvoices.isEmpty()) {
                                        DropdownMenuItem(
                                            text = { Text("No past invoices found", color = TextMuted, fontSize = 12.sp) },
                                            onClick = { showPastInvoicesDropdown = false }
                                        )
                                    } else {
                                        pastInvoices.forEach { inv ->
                                            DropdownMenuItem(
                                                text = {
                                                    Column {
                                                        Text(
                                                            text = "${inv.invoiceNumber} • ₹${com.digitalchopda.shared.platformFormatDecimal(inv.grandTotal, 2)}",
                                                            color = TextWhite,
                                                            fontWeight = FontWeight.SemiBold,
                                                            fontSize = 12.sp
                                                        )
                                                        val formattedDate = com.digitalchopda.shared.util.DateTimeUtils.formatDate(inv.createdAt)
                                                        Text(
                                                            text = "${inv.customerName.ifBlank { "Cash" }} • $formattedDate",
                                                            color = TextMuted,
                                                            fontSize = 10.sp
                                                        )
                                                    }
                                                },
                                                onClick = {
                                                    viewModel.selectInvoiceForReturn(inv)
                                                    showPastInvoicesDropdown = false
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

            // ─── 3. ACTION BAR & PRESETS ───
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MidnightCardSurface)
                            .border(1.dp, BrandPrimaryBlue, RoundedCornerShape(10.dp))
                            .bouncyClick { showAddItemDialog = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.ShoppingBag,
                                contentDescription = null,
                                tint = BrandPrimaryBlue,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "+ ADD ITEM FROM CATALOG",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = BrandPrimaryBlue,
                                    fontSize = 12.sp
                                )
                            )
                        }
                    }
                }
            }

            // Quick Filter Bar for POS catalog products
            if (catalogProducts.isNotEmpty()) {
                item {
                    OutlinedTextField(
                        value = productQuickFilter,
                        onValueChange = { productQuickFilter = it },
                        placeholder = {
                            Text(
                                "Quick filter products (name or HSN)...",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextSubtle, fontSize = 12.sp)
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = TextSubtle,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        trailingIcon = {
                            if (productQuickFilter.isNotEmpty()) {
                                IconButton(
                                    onClick = { productQuickFilter = "" },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Clear search",
                                        tint = TextSubtle,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = ElevatedSlate,
                            unfocusedContainerColor = ElevatedSlate,
                            focusedBorderColor = BrandPrimaryBlue,
                            unfocusedBorderColor = BorderStrokeDark,
                            focusedTextColor = DarkNavy,
                            unfocusedTextColor = DarkNavy
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        textStyle = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp)
                    )
                }
            }

            // Horizontal 1-tap POS Presets chips from real catalogProducts + "+ Add Product" shortcut
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Shortcut 1: ✨ + Create New Item (Bypasses directly to Add Product prompt)
                    item(key = "add_new_shortcut") {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(BrandPrimaryBlue.copy(alpha = 0.12f))
                                .border(1.dp, BrandPrimaryBlue, RoundedCornerShape(16.dp))
                                .bouncyClick { showDirectAddProductPrompt = true }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    tint = BrandPrimaryBlue,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "Create New Item",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = BrandPrimaryBlue,
                                        fontSize = 11.sp
                                    )
                                )
                            }
                        }
                    }

                    // Catalog products as quick 1-tap chips
                    items(filteredCatalogProducts, key = { it.id }) { product ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(ElevatedSlate)
                                .border(1.dp, BorderStrokeDark, RoundedCornerShape(16.dp))
                                .bouncyClick {
                                    val effectiveProduct = if (documentMode == InvoiceViewModel.DocumentMode.PURCHASE && product.purchasePrice > 0.0) {
                                        product.copy(defaultPrice = product.purchasePrice)
                                    } else {
                                        product
                                    }
                                    val updated = viewModel.addProductFromCatalog(effectiveProduct, quantity = 1.0, incrementIfPresent = true)
                                    container.feedbackDriver.showToast("✓ ${product.name} (×${com.digitalchopda.shared.domain.model.formatQuantity(updated.quantity)})")
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            val chipName = if (product.name.length > 18) "${product.name.take(18)}…" else product.name
                            Text(
                                text = "+ $chipName ${CurrencyFormatter.formatCurrency(product.defaultPrice)}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = DarkNavy,
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }
                }
            }

            // ─── 4. ITEM LIST OR INNOVATIVE EMPTY STATE ───
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ITEMS / SERVICES (${lineItems.size})",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextMuted,
                            letterSpacing = 1.sp,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        )
                    )
                    if (lineItems.isNotEmpty()) {
                        Text(
                            text = "+ Add More",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = BrandPrimaryBlue,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp
                            ),
                            modifier = Modifier
                                .clickable { showAddItemDialog = true }
                                .padding(4.dp)
                        )
                    }
                }
            }

            if (lineItems.isEmpty()) {
                item {
                    ChopdaCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 14.dp,
                        borderColor = BorderStrokeDark,
                        backgroundColor = MidnightCardSurface
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(BrandAccentSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ShoppingBag,
                                    contentDescription = null,
                                    tint = BrandPrimaryBlue,
                                    modifier = Modifier.size(26.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "Your Bill Cart is Clean & Empty",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = DarkNavy,
                                    fontSize = 14.sp
                                )
                            )

                            Spacer(modifier = Modifier.height(3.dp))

                            Text(
                                text = "Pick products from store catalog chips or scan barcode to add",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = TextSubtle,
                                    fontSize = 11.5.sp
                                ),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            // Dual Action Buttons
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(38.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(ElevatedSlate)
                                        .border(1.dp, BorderStrokeDark, RoundedCornerShape(8.dp))
                                        .clickable { showBarcodeScanner = true },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("📷", fontSize = 13.sp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Scan Barcode",
                                            color = DarkNavy,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(38.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(BrandAccentSoft)
                                        .border(1.dp, BrandPrimaryBlue.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                        .clickable { showAddItemDialog = true },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = null,
                                            tint = BrandPrimaryBlue,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Add Item",
                                            color = BrandPrimaryBlue,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                itemsIndexed(
                    items = lineItems,
                    key = { index, item ->
                        if (item.itemId > 0L) "line_${item.itemId}_$index" else "line_${item.title.hashCode()}_$index"
                    },
                    contentType = { _, _ -> "line_item" }
                ) { index, item ->
                    ChopdaCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { editingLineItemIndex = index },
                        cornerRadius = 12.dp,
                        borderColor = BorderStrokeDark,
                        backgroundColor = MidnightCardSurface
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            // ─── TIER 1: Title (flex) + GST Tag (fixed) + Line Total (right) ───
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f, fill = false),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = DarkNavy,
                                            fontSize = 13.5.sp
                                        ),
                                        maxLines = 1,
                                        modifier = Modifier
                                            .weight(1f, fill = false)
                                            .basicMarquee(iterations = Int.MAX_VALUE)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    StatusPill(
                                        text = "GST ${item.gstRatePercent.toInt()}%${if (item.isTaxIncluded) " Incl." else ""}",
                                        textColor = BrandPrimaryBlue,
                                        backgroundColor = BrandAccentSoft
                                    )
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Text(
                                    text = CurrencyFormatter.formatCurrencyExact(item.total),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        color = DarkNavy,
                                        fontSize = 14.5.sp
                                    )
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            HorizontalDivider(color = BorderStrokeDark.copy(alpha = 0.5f), thickness = 0.6.dp)
                            Spacer(modifier = Modifier.height(6.dp))

                            // ─── TIER 2: Unit details (left) + Stepper & Remove (right) ───
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "${com.digitalchopda.shared.domain.model.formatQuantity(item.quantity)} ${item.unit} × ${CurrencyFormatter.formatCurrencyExact(item.baseUnitPrice)}${if (item.isTaxIncluded) " (Base)" else ""}",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = TextMuted,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 11.5.sp
                                        )
                                    )
                                    if (item.discountValue > 0.01) {
                                        Text(
                                            text = "(-${CurrencyFormatter.formatCurrencyExact(item.discountValue)})",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = EmeraldJama,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 10.sp
                                            )
                                        )
                                    }
                                    if (item.sku.isNotBlank()) {
                                        Text("•", color = TextSubtle, fontSize = 11.sp)
                                        Text(
                                            text = "HSN: ${item.sku}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = TextSubtle,
                                                fontSize = 11.sp
                                            )
                                        )
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    QuantityStepper(
                                        quantity = item.quantity,
                                        onQuantityChange = { newQty ->
                                            viewModel.updateItemQuantity(index, newQty)
                                        },
                                        min = 0.01
                                    )

                                    IconButton(
                                        onClick = { viewModel.removeLineItem(index) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Remove",
                                            tint = DangerRed.copy(alpha = 0.8f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ─── 5. 2-COLUMN BILLING & PAYMENT SUMMARY CARD ───
            item {
                val showPaymentControls =
                    documentMode == InvoiceViewModel.DocumentMode.INVOICE ||
                        documentMode == InvoiceViewModel.DocumentMode.PURCHASE
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MidnightCardSurface)
                        .border(1.dp, BorderStrokeDark, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Left Column: Billing Summary (Full width when Quotation / Credit Note)
                    Column(modifier = if (showPaymentControls) Modifier.weight(1.15f) else Modifier.fillMaxWidth()) {
                        Text(
                            text = when (documentMode) {
                                InvoiceViewModel.DocumentMode.QUOTATION -> "QUOTATION SUMMARY"
                                InvoiceViewModel.DocumentMode.SALES_RETURN -> "CREDIT NOTE SUMMARY"
                                InvoiceViewModel.DocumentMode.PURCHASE -> "PURCHASE SUMMARY"
                                else -> "BILLING SUMMARY"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TextMuted,
                                letterSpacing = 0.8.sp,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        val showPreTaxDisc = taxCalc.discountType == "entity_level" && taxCalc.orderDiscountAmount > 0.01 && taxCalc.isDiscountBeforeTax
                        val showPostTaxDisc = taxCalc.discountType == "entity_level" && taxCalc.orderDiscountAmount > 0.01 && !taxCalc.isDiscountBeforeTax
                        val displaySubtotal = if (showPreTaxDisc) taxCalc.itemsSubtotal else taxCalc.subtotal

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(if (showPreTaxDisc) "Items Subtotal" else "Subtotal", color = TextMuted, fontSize = 11.sp)
                            Text(CurrencyFormatter.formatCurrencyExact(displaySubtotal), color = DarkNavy, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                        }
                        if (taxCalc.itemDiscountsTotal > 0.01) {
                            Spacer(modifier = Modifier.height(3.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Item Discounts", color = EmeraldJama, fontSize = 11.sp)
                                Text("-${CurrencyFormatter.formatCurrencyExact(taxCalc.itemDiscountsTotal)}", color = EmeraldJama, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                            }
                        }
                        if (showPreTaxDisc) {
                            Spacer(modifier = Modifier.height(3.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Discount", color = EmeraldJama, fontSize = 11.sp)
                                Text("-${CurrencyFormatter.formatCurrencyExact(taxCalc.orderDiscountAmount)}", color = EmeraldJama, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                            }
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            val taxLabel = when (documentMode) {
                                InvoiceViewModel.DocumentMode.PURCHASE -> "ITC (Inward GST)"
                                InvoiceViewModel.DocumentMode.SALES_RETURN -> "Reversed GST"
                                else -> if (isInterstate) "IGST" else "CGST+SGST"
                            }
                            Text(taxLabel, color = TextMuted, fontSize = 11.sp)
                            Text(CurrencyFormatter.formatCurrencyExact(taxCalc.totalTax), color = DarkNavy, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                        }
                        if (showPostTaxDisc) {
                            Spacer(modifier = Modifier.height(3.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Discount (After Tax)", color = EmeraldJama, fontSize = 11.sp)
                                Text("-${CurrencyFormatter.formatCurrencyExact(taxCalc.orderDiscountAmount)}", color = EmeraldJama, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                            }
                        }

                        if (documentMode == InvoiceViewModel.DocumentMode.INVOICE) {
                            val isEntityEditorVisible = showEntityDiscountEditor || discountState.discountType == "entity_level"
                            Spacer(modifier = Modifier.height(6.dp))
                            if (!isEntityEditorVisible) {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(BrandPrimaryBlue.copy(alpha = 0.08f))
                                        .clickable {
                                            showEntityDiscountEditor = true
                                            viewModel.updateInvoiceDiscount(discountType = "entity_level")
                                        }
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "+ Add Invoice Discount",
                                        color = BrandPrimaryBlue,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    )
                                }
                            } else {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(BrandPrimaryBlue.copy(alpha = 0.05f))
                                        .border(1.dp, BorderStrokeDark, RoundedCornerShape(8.dp))
                                        .padding(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            "Invoice Discount",
                                            color = DarkNavy,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp
                                        )
                                        Text(
                                            "Remove",
                                            color = RubyUdhar,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp,
                                            modifier = Modifier.clickable {
                                                showEntityDiscountEditor = false
                                                viewModel.clearInvoiceDiscount()
                                            }
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .border(1.dp, BorderStrokeDark, RoundedCornerShape(6.dp))
                                                .padding(2.dp),
                                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            listOf("%" to "percent", "₹" to "amount").forEach { (sym, mode) ->
                                                val active = discountState.discountMode == mode
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(4.dp))
                                                        .background(if (active) BrandPrimaryBlue else Color.Transparent)
                                                        .clickable {
                                                            viewModel.updateInvoiceDiscount(
                                                                discountType = "entity_level",
                                                                discountMode = mode,
                                                                discountValueText = ""
                                                            )
                                                        }
                                                        .padding(horizontal = 6.dp, vertical = 3.dp)
                                                ) {
                                                    Text(sym, color = if (active) Color.White else TextMuted, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                                }
                                            }
                                        }
                                        androidx.compose.foundation.text.BasicTextField(
                                            value = discountState.discountValueText,
                                            onValueChange = { txt ->
                                                viewModel.updateInvoiceDiscount(
                                                    discountType = "entity_level",
                                                    discountValueText = txt.filter { ch -> ch.isDigit() || ch == '.' }
                                                )
                                            },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            textStyle = MaterialTheme.typography.bodySmall.copy(
                                                color = DarkNavy,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(MidnightCardSurface)
                                                .border(1.dp, BorderStrokeDark, RoundedCornerShape(6.dp))
                                                .padding(horizontal = 6.dp, vertical = 5.dp),
                                            decorationBox = { inner ->
                                                if (discountState.discountValueText.isEmpty()) {
                                                    Text("0", color = TextSubtle, fontSize = 11.sp)
                                                }
                                                inner()
                                            }
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        listOf("Before Tax" to true, "After Tax" to false).forEach { (lbl, bef) ->
                                            val active = discountState.isBeforeTax == bef
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(5.dp))
                                                    .background(if (active) BrandPrimaryBlue.copy(alpha = 0.14f) else Color.Transparent)
                                                    .border(1.dp, if (active) BrandPrimaryBlue else BorderStrokeDark, RoundedCornerShape(5.dp))
                                                    .clickable {
                                                        viewModel.updateInvoiceDiscount(
                                                            discountType = "entity_level",
                                                            isBeforeTax = bef
                                                        )
                                                    }
                                                    .padding(vertical = 3.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(lbl, color = if (active) BrandPrimaryBlue else TextMuted, fontWeight = FontWeight.SemiBold, fontSize = 9.5.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (taxCalc.roundOff != 0.0) {
                            Spacer(modifier = Modifier.height(3.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Round-Off", color = TextSubtle, fontSize = 11.sp)
                                Text(CurrencyFormatter.formatCurrencyExact(taxCalc.roundOff), color = TextSubtle, fontSize = 11.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        HorizontalDivider(color = BorderStrokeDark)
                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val grandTotalLabel = when (documentMode) {
                                InvoiceViewModel.DocumentMode.PURCHASE -> "Total Inward Amount"
                                InvoiceViewModel.DocumentMode.SALES_RETURN -> "Total Refund Amount"
                                InvoiceViewModel.DocumentMode.QUOTATION -> "Estimated Total"
                                else -> "Grand Total"
                            }
                            val grandTotalColor = if (documentMode == InvoiceViewModel.DocumentMode.SALES_RETURN) RubyUdhar else EmeraldJama
                            Text(
                                text = grandTotalLabel,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DarkNavy,
                                    fontSize = 12.sp
                                )
                            )
                            Text(
                                text = CurrencyFormatter.formatCurrencyExact(taxCalc.grandTotal),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = grandTotalColor,
                                    fontSize = 15.sp
                                )
                            )
                        }
                        if (documentMode == InvoiceViewModel.DocumentMode.INVOICE &&
                            availableCreditsForParty > 0.01 &&
                            selectedStatus != InvoiceStatus.PAID
                        ) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(BrandPrimaryBlue.copy(alpha = 0.08f))
                                    .clickable { viewModel.setApplyAvailableCredits(!applyAvailableCredits) }
                                    .padding(horizontal = 8.dp, vertical = 5.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Use Credit (${CurrencyFormatter.formatINR(availableCreditsForParty)})",
                                    color = BrandPrimaryBlue,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.5.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                androidx.compose.material3.Checkbox(
                                    checked = applyAvailableCredits,
                                    onCheckedChange = { viewModel.setApplyAvailableCredits(it) },
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        if (!showPaymentControls) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (documentMode == InvoiceViewModel.DocumentMode.SALES_RETURN) {
                                    "Open Customer Credit • Adds credit balance to party Khata; apply to unpaid invoices anytime."
                                } else {
                                    "Non-accounting Estimate / Quote • Convert to Tax Invoice when accepted."
                                },
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = BrandPrimaryBlue,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }

                    if (showPaymentControls) {
                    // Divider between columns
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(95.dp)
                            .background(BorderStrokeDark)
                    )

                    // Right Column: Payment & Method
                    Column(
                        modifier = Modifier.weight(0.85f),
                        verticalArrangement = Arrangement.Center
                    ) {
                        val paymentTitle = when (documentMode) {
                            InvoiceViewModel.DocumentMode.PURCHASE -> "SUPPLIER PAYMENT"
                            else -> "PAYMENT & METHOD"
                        }
                        Text(
                            text = paymentTitle,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TextMuted,
                                letterSpacing = 0.8.sp,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        // 3-Way Segmented Control: [PAID] / [PARTIAL] / [UNPAID]
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text("Status:", fontSize = 11.sp, color = com.digitalchopda.shared.core.designsystem.TextPrimary, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ElevatedSlate)
                                    .border(0.8.dp, BorderStrokeDark, RoundedCornerShape(8.dp))
                                    .padding(2.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                // PAID
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (selectedStatus == InvoiceStatus.PAID) EmeraldJamaBg else Color.Transparent)
                                        .border(1.dp, if (selectedStatus == InvoiceStatus.PAID) com.digitalchopda.shared.core.designsystem.EmeraldJamaBorder else Color.Transparent, RoundedCornerShape(6.dp))
                                        .clickable { viewModel.setStatus(InvoiceStatus.PAID) }
                                        .padding(vertical = 5.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (documentMode == InvoiceViewModel.DocumentMode.SALES_RETURN) "REFUND" else "PAID",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selectedStatus == InvoiceStatus.PAID) com.digitalchopda.shared.core.designsystem.EmeraldJamaInk else TextMuted
                                    )
                                }
                                // PARTIAL
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (selectedStatus == InvoiceStatus.PARTIAL) BrandAccentSoft else Color.Transparent)
                                        .border(1.dp, if (selectedStatus == InvoiceStatus.PARTIAL) com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueBorder else Color.Transparent, RoundedCornerShape(6.dp))
                                        .clickable {
                                            viewModel.setStatus(InvoiceStatus.PARTIAL)
                                            if (paidAmount.isBlank() || (paidAmount.toDoubleOrNull() ?: 0.0) <= 0.0) {
                                                val half = (taxCalc.grandTotal / 2.0).toInt()
                                                if (half > 0) viewModel.setPaidAmount(half.toString())
                                            }
                                        }
                                        .padding(vertical = 5.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "PARTIAL",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selectedStatus == InvoiceStatus.PARTIAL) com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk else TextMuted
                                    )
                                }
                                // UNPAID
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (selectedStatus == InvoiceStatus.UNPAID) RubyUdharBg else Color.Transparent)
                                        .border(1.dp, if (selectedStatus == InvoiceStatus.UNPAID) com.digitalchopda.shared.core.designsystem.RubyUdharBorder else Color.Transparent, RoundedCornerShape(6.dp))
                                        .clickable { viewModel.setStatus(InvoiceStatus.UNPAID) }
                                        .padding(vertical = 5.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (documentMode == InvoiceViewModel.DocumentMode.SALES_RETURN) "CREDIT" else "UNPAID",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selectedStatus == InvoiceStatus.UNPAID) com.digitalchopda.shared.core.designsystem.RubyUdharInk else TextMuted
                                    )
                                }
                            }
                        }

                        // When PARTIAL: Show upfront advance input and live balance breakdown
                        if (selectedStatus == InvoiceStatus.PARTIAL) {
                            Spacer(modifier = Modifier.height(6.dp))
                            val parsedPaid = paidAmount.toDoubleOrNull() ?: 0.0
                            val balDue = maxOf(0.0, taxCalc.grandTotal - parsedPaid)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(BrandAccentSoft)
                                    .border(1.dp, com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueBorder, RoundedCornerShape(8.dp))
                                    .padding(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Paid Advance:", fontSize = 10.sp, color = com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk, fontWeight = FontWeight.SemiBold)
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        listOf(0.25, 0.5, 0.75).forEach { ratio ->
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(MidnightCardSurface)
                                                    .border(0.8.dp, com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueBorder, RoundedCornerShape(4.dp))
                                                    .clickable {
                                                        val amt = kotlin.math.round(taxCalc.grandTotal * ratio).toInt()
                                                        viewModel.setPaidAmount(amt.toString())
                                                    }
                                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                                            ) {
                                                Text("${(ratio * 100).toInt()}%", fontSize = 8.sp, color = com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                BasicTextField(
                                    value = paidAmount,
                                    onValueChange = { viewModel.setPaidAmount(it) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(MidnightCardSurface)
                                        .border(1.dp, com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueBorder, RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 4.dp),
                                    textStyle = androidx.compose.ui.text.TextStyle(
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = com.digitalchopda.shared.core.designsystem.TextPrimary
                                    ),
                                    decorationBox = { innerTextField ->
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text("₹ ", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk)
                                            Box(modifier = Modifier.weight(1f)) {
                                                if (paidAmount.isBlank()) {
                                                    Text("Enter advance amount", fontSize = 10.sp, color = TextSubtle)
                                                }
                                                innerTextField()
                                            }
                                        }
                                    }
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Received: ₹${com.digitalchopda.shared.platformFormatDecimal(parsedPaid, 2)}", fontSize = 9.sp, color = com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk)
                                    Text("Bal Due: ₹${com.digitalchopda.shared.platformFormatDecimal(balDue, 2)}", fontSize = 9.sp, color = com.digitalchopda.shared.core.designsystem.WarningAmberInk, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Toggle for Method: [UPI] / [CASH] / [CREDIT]
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Method:", fontSize = 11.sp, color = com.digitalchopda.shared.core.designsystem.TextPrimary, fontWeight = FontWeight.SemiBold)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(BrandAccentSoft)
                                    .border(1.dp, com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueBorder, RoundedCornerShape(8.dp))
                                    .clickable {
                                        val nextMode = when (selectedPaymentMode) {
                                            PaymentMode.UPI -> PaymentMode.CASH
                                            PaymentMode.CASH -> PaymentMode.BANK
                                            PaymentMode.BANK -> PaymentMode.UPI
                                        }
                                        viewModel.setPaymentMode(nextMode)
                                        if (nextMode == PaymentMode.UPI) showUpiQrDialog = true
                                    }
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = selectedPaymentMode.name,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk
                                )
                            }
                        }
                    }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = remarks,
                    onValueChange = { viewModel.setRemarks(it) },
                    placeholder = {
                        Text(
                            text = when (documentMode) {
                                InvoiceViewModel.DocumentMode.PURCHASE -> "Add notes / remarks for inward purchase..."
                                InvoiceViewModel.DocumentMode.SALES_RETURN -> "Add notes / return inspection remarks..."
                                InvoiceViewModel.DocumentMode.QUOTATION -> "Add quotation terms, validity notes..."
                                else -> "Add invoice notes, terms & conditions..."
                            },
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, color = DarkNavy),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = ElevatedSlate,
                        unfocusedContainerColor = ElevatedSlate,
                        focusedBorderColor = BrandPrimaryBlue,
                        unfocusedBorderColor = BorderStrokeDark
                    ),
                    maxLines = 2
                )
            }
        }
    }

    ChopdaDocumentProgressOverlay(
        visible = isSaving,
        docBadge = when (documentMode) {
            InvoiceViewModel.DocumentMode.PURCHASE -> "PURCHASE BILL"
            InvoiceViewModel.DocumentMode.SALES_RETURN -> "CREDIT NOTE"
            InvoiceViewModel.DocumentMode.QUOTATION -> "QUOTATION"
            else -> "TAX INVOICE"
        },
        title = when (documentMode) {
            InvoiceViewModel.DocumentMode.PURCHASE -> "Saving Purchase Entry..."
            InvoiceViewModel.DocumentMode.SALES_RETURN -> "Issuing Credit Note..."
            InvoiceViewModel.DocumentMode.QUOTATION -> "Creating Quotation PDF..."
            else -> "Creating Tax Invoice PDF..."
        },
        subtitle = "Saving ledger entries and building instant PDF"
    )
}

    if (showAddItemDialog) {
        AddLineItemDialog(
            stockItems = stockItems,
            catalogProducts = catalogProducts,
            companyId = activeCompany.id,
            isPurchaseMode = documentMode == InvoiceViewModel.DocumentMode.PURCHASE,
            onSaveNewProductToCatalog = { newProd ->
                scope.launch { productRepository?.addProduct(newProd) }
            },
            onDismiss = { showAddItemDialog = false },
            onAdd = { newItem ->
                viewModel.addLineItem(newItem)
                showAddItemDialog = false
            }
        )
    }

    val editIdx = editingLineItemIndex
    if (editIdx != null && editIdx in lineItems.indices) {
        AddLineItemDialog(
            stockItems = stockItems,
            catalogProducts = catalogProducts,
            companyId = activeCompany.id,
            initialItem = lineItems[editIdx],
            isPurchaseMode = documentMode == InvoiceViewModel.DocumentMode.PURCHASE,
            onSaveNewProductToCatalog = { newProd ->
                scope.launch { productRepository?.addProduct(newProd) }
            },
            onDismiss = { editingLineItemIndex = null },
            onAdd = { updatedItem ->
                viewModel.updateLineItem(editIdx, updatedItem)
                editingLineItemIndex = null
            }
        )
    }

    if (autoAddedProductForQuantity != null) {
        ProductQuantityPromptDialog(
            product = autoAddedProductForQuantity!!,
            onDismiss = { autoAddedProductForQuantity = null },
            onConfirmQuantity = { confirmedQty ->
                val prod = autoAddedProductForQuantity!!
                viewModel.addProductFromCatalog(prod, quantity = confirmedQty)
                autoAddedProductForQuantity = null
                container.feedbackDriver.showToast("Added ${com.digitalchopda.shared.domain.model.formatQuantity(confirmedQty)} × ${prod.name} to bill")
            }
        )
    }

    if (showDirectAddProductPrompt) {
        AddEditProductDialog(
            companyId = activeCompany.id,
            product = null,
            onDismiss = { showDirectAddProductPrompt = false },
            onSave = { newProd ->
                scope.launch {
                    productRepository?.addProduct(newProd)
                    viewModel.addLineItem(
                        LineItem(
                            itemId = com.digitalchopda.shared.currentEpochMillis(),
                            sku = newProd.hsnCode.orEmpty(),
                            title = newProd.name,
                            unitPrice = newProd.defaultPrice,
                            quantity = 1.0,
                            gstRatePercent = newProd.gstRate,
                            isTaxIncluded = newProd.isTaxIncluded,
                            unit = newProd.unit.ifBlank { "PCS" }
                        )
                    )
                }
                showDirectAddProductPrompt = false
                container.feedbackDriver.showToast("${newProd.name} added")
            }
        )
    }

    if (showCustomerModal) {
        ChangeCustomerDialog(
            currentName = customerName,
            currentPhone = customerPhone,
            currentGstin = customerGstin,
            existingCustomers = existingCustomers,
            onLookupGstin = { gstin -> customerRepository.lookupGstin(gstin) },
            onDismiss = { showCustomerModal = false },
            onSelect = { name, phone, gstin, state ->
                val matchedId = existingCustomers.firstOrNull {
                    (phone.isNotBlank() && it.phone == phone) || it.name.equals(name, ignoreCase = true)
                }?.id
                viewModel.setCustomer(name, phone, gstin, state, matchedId)
                showCustomerModal = false
            }
        )
    }

    if (showUpiQrDialog) {
        UpiQrDialog(
            upiVpa = activeCompany.upiVpa,
            firmName = activeCompany.firmName,
            amount = taxCalc.grandTotal,
            invoiceNumber = invoiceNumber,
            onDismiss = { showUpiQrDialog = false },
            onPaymentConfirmed = {
                viewModel.setStatus(InvoiceStatus.PAID)
                viewModel.setPaymentMode(PaymentMode.UPI)
                showUpiQrDialog = false
                container.feedbackDriver.showToast("Payment Received (Paid via UPI)")
            }
        )
    }

    if (billSuccessData != null) {
        val bill = billSuccessData!!
        ChopdaModalDialog(
            onDismissRequest = {
                billSuccessData = null
                onNavigateBack()
            },
            title = "${bill.docTypeTitle} Saved!",
            subtitle = "${bill.invoiceNumber} • ${bill.customerName}",
            icon = Icons.Default.CheckCircle,
            iconTint = EmeraldJama,
            isBottomSheet = true,
            showCloseButton = true
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Grand Total Display
                Text(
                    text = CurrencyFormatter.formatINR(bill.grandTotal),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Black,
                        color = DarkNavy
                    )
                )
                Spacer(modifier = Modifier.height(18.dp))

                // Action 1: WhatsApp Bill
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF25D366))
                        .bouncyClick {
                            showCreatedWhatsAppDialog = true
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Chat,
                            contentDescription = "WhatsApp",
                            tint = Color.White,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "WhatsApp Bill to Customer",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 13.5.sp
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Action 2 & 3: Print Slip & Share PDF in Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Print Thermal Slip
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(ElevatedSlate)
                            .border(1.dp, BorderStrokeDark, RoundedCornerShape(12.dp))
                            .bouncyClick {
                                showThermalPreview = true
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Print,
                                contentDescription = "Print",
                                tint = ImperialGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Print Slip",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextWhite
                                )
                            )
                        }
                    }

                    // Share PDF
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(ElevatedSlate)
                            .border(1.dp, BorderStrokeDark, RoundedCornerShape(12.dp))
                            .bouncyClick {
                                val currentBill = bill
                                if (currentBill.pdfPath.isNullOrBlank()) {
                                    scope.launch {
                                        try {
                                            val inv = billingRepository.getInvoiceById(currentBill.invoiceId)
                                            val company = activeCompany ?: billingRepository.getActiveCompany()
                                            if (inv != null && company != null) {
                                                val cleanNum = com.digitalchopda.shared.core.document.PdfCacheUtils.sanitizeFilename(inv.invoiceNumber)
                                                val backendPdf = inv.serverOrderId?.takeIf { srvId -> srvId > 0L }?.let { srvId ->
                                                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                                                        billingRepository.downloadBackendInvoicePdf(
                                                            backendOrderId = srvId,
                                                            filename = "Invoice_$cleanNum.pdf"
                                                        )
                                                    }
                                                }
                                                val genPath = backendPdf ?: kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                                                    resolvedPdfStorage.generateOfflineInvoicePdf(company, inv.toDomain())
                                                }
                                                billSuccessData = currentBill.copy(pdfPath = genPath)
                                            }
                                        } catch (_: Exception) {}
                                        showUniversalShareSheet = true
                                    }
                                } else {
                                    showUniversalShareSheet = true
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Share",
                                tint = BrandPrimaryBlue,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Share PDF",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextWhite
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Action 4: View Complete Details
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Transparent)
                        .border(1.dp, BrandPrimaryBlue.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                        .bouncyClick {
                            val currentBill = bill
                            billSuccessData = null
                            onNavigateToDocumentDetail(currentBill.docType, currentBill.invoiceId)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = "Details",
                            tint = BrandPrimaryBlue,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "View Bill Details",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = BrandPrimaryBlue
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Action 5 & 6: New Bill or Done
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            billSuccessData = null
                            onNavigateBack()
                        },
                        modifier = Modifier.weight(1f).height(44.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Done", color = TextMuted)
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(BrandPrimaryBlue)
                            .bouncyClick {
                                billSuccessData = null
                                viewModel.resetForNewBill()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "+ New Bill",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }

    if (showCreatedWhatsAppDialog && billSuccessData != null) {
        val bill = billSuccessData!!
        WhatsAppDispatchDialog(
            docType = bill.docType,
            docId = bill.invoiceId,
            serverOrderId = bill.serverOrderId,
            docNumber = bill.invoiceNumber,
            partyName = bill.customerName,
            partyPhone = bill.customerPhone,
            amount = bill.grandTotal,
            upiVpa = activeCompany.upiVpa ?: "",
            firmName = activeCompany.firmName,
            companyId = activeCompany.id,
            billingRepository = billingRepository,
            quotationRepository = quotationRepository,
            pdfFilePath = bill.pdfPath,
            onDismiss = { showCreatedWhatsAppDialog = false }
        )
    }

    // 🛸 Enterprise Universal Share Bottom Sheet
    if (showUniversalShareSheet && billSuccessData != null) {
        val bill = billSuccessData!!
        val captionMsg = "Hello ${bill.customerName},\nPlease find your ${bill.docTypeTitle} ${bill.invoiceNumber} for ₹ ${com.digitalchopda.shared.util.CurrencyFormatter.formatINR(bill.grandTotal)} from ${activeCompany.firmName}.\nThank you for your business!"
        UniversalShareSheet(
            title = "Share ${bill.docTypeTitle}",
            subtitle = "${bill.invoiceNumber} • ${bill.customerName}",
            documentPath = bill.pdfPath,
            captionMessage = captionMsg,
            recipientPhone = bill.customerPhone,
            onPrintClick = {
                showThermalPreview = true
            },
            onDismiss = { showUniversalShareSheet = false }
        )
    }

    // Thermal Slip Receipt Preview Modal
    if (showThermalPreview) {
        ModalBottomSheet(
            onDismissRequest = { showThermalPreview = false },
            sheetState = thermalSheetState,
            containerColor = MidnightCardSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Sacred Header
                Text(
                    text = "|| 卐 ${strings.thermalReceiptPreviewTitle} 卐 ||",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = ImperialGoldLight,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                )

                // Parchment Paper Receipt
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFFAF8F0))
                        .border(1.dp, Color(0xFFE2DEC9), RoundedCornerShape(10.dp))
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "|| શ્રી ગણેશાય નમઃ ||",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = FontFamily.Monospace,
                                color = Color(0xFF666666),
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = activeCompany.firmName.uppercase(),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF1A1A1A)
                            )
                        )
                        Text(
                            text = activeCompany.address,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = FontFamily.Monospace,
                                color = Color(0xFF444444)
                            )
                        )
                        Text(
                            text = "GSTIN: ${activeCompany.gstin}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF222222)
                            )
                        )
                        Text(
                            text = "--------------------------------",
                            fontFamily = FontFamily.Monospace,
                            color = Color(0xFF888888)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("BILL: $invoiceNumber", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = Color(0xFF222222))
                            Text("MODE: ${selectedPaymentMode.name}", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = Color(0xFF222222))
                        }
                        Text(
                            text = "CUSTOMER: $customerName",
                            modifier = Modifier.fillMaxWidth(),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF222222)
                        )
                        Text(
                            text = "--------------------------------",
                            fontFamily = FontFamily.Monospace,
                            color = Color(0xFF888888)
                        )

                        // Line items in receipt
                        lineItems.forEach { item ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${com.digitalchopda.shared.domain.model.formatQuantity(item.quantity)}x ${item.title.take(16)}",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    color = Color(0xFF111111)
                                )
                                Text(
                                    text = CurrencyFormatter.formatCurrency(item.total),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF111111)
                                )
                            }
                        }

                        Text(
                            text = "--------------------------------",
                            fontFamily = FontFamily.Monospace,
                            color = Color(0xFF888888)
                        )

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("SUBTOTAL:", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = Color(0xFF444444))
                            Text("₹ ${com.digitalchopda.shared.platformFormatDecimal(taxCalc.subtotal, 2)}", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = Color(0xFF111111))
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            val thermalTaxLabel = if (isInterstate || taxCalc.igst > 0.0) "IGST:" else "CGST+SGST:"
                            val thermalTaxAmt = if (isInterstate || taxCalc.igst > 0.0) taxCalc.igst else (taxCalc.cgst + taxCalc.sgst)
                            Text(thermalTaxLabel, fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = Color(0xFF444444))
                            Text("₹ ${com.digitalchopda.shared.platformFormatDecimal(thermalTaxAmt, 2)}", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = Color(0xFF111111))
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("TOTAL AMOUNT:", fontFamily = FontFamily.Monospace, fontSize = 13.sp, fontWeight = FontWeight.Black, color = Color(0xFF000000))
                            Text("₹ ${com.digitalchopda.shared.platformFormatDecimal(taxCalc.grandTotal, 2)}", fontFamily = FontFamily.Monospace, fontSize = 14.sp, fontWeight = FontWeight.Black, color = Color(0xFF000000))
                        }

                        Text(
                            text = "--------------------------------",
                            fontFamily = FontFamily.Monospace,
                            color = Color(0xFF888888)
                        )
                        Text(
                            text = "|||||| | |||| ||||||| ||| ||||",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp,
                            letterSpacing = 2.sp,
                            color = Color(0xFF222222)
                        )
                        Text(
                            text = "|| શુભ લાભ • આભાર પધારો ||",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF444444)
                            )
                        )
                    }
                }

                val paperWidthMm = if (activeCompany.printerPaper.contains("80")) 80 else 58
                val requestBtPrintPermission = rememberBluetoothPermissionRequester { granted ->
                    if (granted) {
                        scope.launch {
                            val res = container.thermalPrinterDriver.printInvoiceReceipt(
                                deviceAddress = null,
                                company = activeCompany,
                                invoice = viewModel.buildCurrentInvoice(),
                                widthMm = paperWidthMm
                            )
                            if (res.isSuccess) {
                                container.feedbackDriver.showToast("🖨️ ESC/POS Thermal Print Sent!")
                                showThermalPreview = false
                            } else {
                                val err = res.exceptionOrNull()?.message ?: "Printer not found"
                                container.feedbackDriver.showToast("❌ Printer error: $err", isError = true)
                            }
                        }
                    } else {
                        container.feedbackDriver.showToast("Bluetooth permission required to print", isError = true)
                    }
                }

                // Print Button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(GoldFoilGradient)
                        .bouncyClick {
                            if (!container.thermalPrinterDriver.hasPermission()) {
                                requestBtPrintPermission()
                                return@bouncyClick
                            }
                            scope.launch {
                                val res = container.thermalPrinterDriver.printInvoiceReceipt(
                                    deviceAddress = null,
                                    company = activeCompany,
                                    invoice = viewModel.buildCurrentInvoice(),
                                    widthMm = paperWidthMm
                                )
                                if (res.isSuccess) {
                                    container.feedbackDriver.showToast("🖨️ ESC/POS Thermal Print Sent!")
                                    showThermalPreview = false
                                } else {
                                    val err = res.exceptionOrNull()?.message ?: "Printer not found"
                                    container.feedbackDriver.showToast("❌ Printer error: $err", isError = true)
                                }
                            }
                        }
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Print,
                            contentDescription = null,
                            tint = Color(0xFF1E1005),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.printReceiptBtn,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF1E1005)
                            )
                        )
                    }
                }
            }
        }
    }

    if (showBarcodeScanner) {
        BarcodeScannerDialog(
            onDismiss = { showBarcodeScanner = false },
            onBarcodeScanned = { code ->
                val matched = viewModel.addFromBarcode(code)
                container.feedbackDriver.showToast(
                    if (matched) "📦 Scanned item added: $code" else "Tag scanned: $code"
                )
                showBarcodeScanner = false
            }
        )
    }

    if (showDiscardConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardConfirmDialog = false },
            containerColor = MidnightCardSurface,
            title = {
                Text(
                    "Discard Unsaved Draft?",
                    fontWeight = FontWeight.Bold,
                    color = DarkNavy
                )
            },
            text = {
                Text(
                    "You have ${lineItems.size} item(s) in this document. Going back will discard unsaved changes.",
                    color = TextMuted
                )
            },
            confirmButton = {
                ChopdaPrimaryButton(
                    text = "Discard & Exit",
                    onClick = {
                        showDiscardConfirmDialog = false
                        onNavigateBack()
                    }
                )
            },
            dismissButton = {
                OutlinedButton(onClick = { showDiscardConfirmDialog = false }) {
                    Text("Keep Editing", color = BrandPrimaryBlue)
                }
            }
        )
    }

    SubscriptionPlansDialog(
        isOpen = showSubscriptionDialog,
        currentPlanTier = activeCompany.plan,
        firmName = activeCompany.firmName,
        onDismissRequest = { showSubscriptionDialog = false }
    )
}

@Composable
fun AddLineItemDialog(
    stockItems: List<InventoryItem> = emptyList(),
    catalogProducts: List<Product> = emptyList(),
    companyId: Long = 0L,
    initialItem: LineItem? = null,
    isPurchaseMode: Boolean = false,
    onSaveNewProductToCatalog: (Product) -> Unit = {},
    onDismiss: () -> Unit,
    onAdd: (LineItem) -> Unit
) {
    val isEdit = initialItem != null
    var title by remember(initialItem) { mutableStateOf(initialItem?.title.orEmpty()) }
    var priceStr by remember(initialItem) {
        mutableStateOf(
            initialItem?.let {
                if (it.unitPrice % 1.0 == 0.0) it.unitPrice.toInt().toString() else it.unitPrice.toString()
            }.orEmpty()
        )
    }
    var qtyStr by remember(initialItem) {
        mutableStateOf(
            initialItem?.let { com.digitalchopda.shared.domain.model.formatQuantity(it.quantity) } ?: "1"
        )
    }
    var gstRate by remember(initialItem) { mutableStateOf(initialItem?.gstRatePercent ?: 18.0) }
    var hsnCode by remember(initialItem) { mutableStateOf(initialItem?.sku.orEmpty()) }
    var unitLabel by remember(initialItem) { mutableStateOf(initialItem?.unit ?: "PCS") }
    var isTaxIncluded by remember(initialItem) { mutableStateOf(initialItem?.isTaxIncluded ?: false) }
    var discountInRupees by remember(initialItem) {
        mutableStateOf((initialItem?.discountAmount ?: 0.0) > 0.0 && (initialItem?.discountPercent ?: 0.0) <= 0.0)
    }
    var discountStr by remember(initialItem) {
        val v = if ((initialItem?.discountAmount ?: 0.0) > 0.0) initialItem!!.discountAmount else (initialItem?.discountPercent ?: 0.0)
        mutableStateOf(if (v > 0.0) com.digitalchopda.shared.domain.model.formatQuantity(v) else "")
    }
    var dropdownExpanded by remember { mutableStateOf(false) }
    var productPickerSearch by remember { mutableStateOf("") }
    var selectedProduct by remember { mutableStateOf<Product?>(null) }
    var showDirectProductPrompt by remember { mutableStateOf(false) }

    // If user triggered "+ Add new product…", open AddEditProductDialog prompt
    if (showDirectProductPrompt) {
        AddEditProductDialog(
            companyId = companyId,
            product = null,
            onDismiss = { showDirectProductPrompt = false },
            onSave = { newProd ->
                onSaveNewProductToCatalog(newProd)
                selectedProduct = newProd
                title = newProd.name
                priceStr = if (newProd.defaultPrice % 1.0 == 0.0) newProd.defaultPrice.toInt().toString() else newProd.defaultPrice.toString()
                gstRate = newProd.gstRate
                hsnCode = newProd.hsnCode.orEmpty()
                unitLabel = newProd.unit.ifBlank { "PCS" }
                isTaxIncluded = newProd.isTaxIncluded
                showDirectProductPrompt = false
            }
        )
    }

    ChopdaModalDialog(
        onDismissRequest = onDismiss,
        title = if (isEdit) "Edit Product / Line Item" else "Add Product / Line Item",
        subtitle = if (isEdit) "Adjust price, quantity, discount or GST rate" else "Itemized bill charge",
        icon = Icons.Default.ShoppingBag,
        iconTint = BrandPrimaryBlue,
        widthFraction = 0.94f,
        maxHeightFraction = 0.88f,
        scrollable = true,
        isBottomSheet = true,
        buttons = {
            ChopdaPrimaryButton(
                text = if (isEdit) "UPDATE ITEM" else "ADD ITEM",
                enabled = title.isNotBlank() && (priceStr.toDoubleOrNull() ?: 0.0) >= 0.0 && (qtyStr.toDoubleOrNull() ?: 0.0) > 0.0,
                onClick = {
                    val discVal = (discountStr.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
                    onAdd(
                        LineItem(
                            itemId = initialItem?.itemId ?: selectedProduct?.id ?: com.digitalchopda.shared.currentEpochMillis(),
                            sku = hsnCode,
                            title = title.trim(),
                            unitPrice = priceStr.toDoubleOrNull() ?: 0.0,
                            quantity = (qtyStr.toDoubleOrNull() ?: 1.0).coerceAtLeast(0.001),
                            gstRatePercent = gstRate,
                            isTaxIncluded = isTaxIncluded,
                            discountPercent = if (!discountInRupees) discVal.coerceAtMost(100.0) else 0.0,
                            discountAmount = if (discountInRupees) discVal else 0.0,
                            unit = unitLabel.ifBlank { "PCS" }
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
                // Product Dropdown Selector (Matching Web frontend dropdown behavior)
                Text(
                    text = "Select Product",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = BrandPrimaryBlueLight,
                        fontWeight = FontWeight.Bold
                    )
                )

                Box(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(ElevatedSlate)
                            .border(
                                width = 1.dp,
                                color = if (dropdownExpanded) BrandPrimaryBlue else BorderStrokeLight,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { dropdownExpanded = true }
                            .padding(horizontal = 12.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f, fill = false),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ShoppingBag,
                                    contentDescription = null,
                                    tint = if (selectedProduct != null) BrandPrimaryBlue else TextMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (selectedProduct != null) {
                                        "${selectedProduct!!.name} (${CurrencyFormatter.formatCurrency(selectedProduct!!.defaultPrice)})"
                                    } else if (title.isNotBlank()) {
                                        title
                                    } else {
                                        "Select product from catalog…"
                                    },
                                    color = if (selectedProduct != null || title.isNotBlank()) TextWhite else TextMuted,
                                    fontSize = 13.sp,
                                    fontWeight = if (selectedProduct != null) FontWeight.SemiBold else FontWeight.Normal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = if (dropdownExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                contentDescription = "Toggle dropdown",
                                tint = BrandPrimaryBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Dropdown menu showing all products + "+ Add new product…" option
                    DropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false },
                        modifier = Modifier
                            .background(MidnightCardSurface)
                            .border(1.dp, BorderStrokeDark, RoundedCornerShape(8.dp))
                            .widthIn(min = 280.dp, max = 340.dp)
                            .heightIn(max = 360.dp)
                    ) {
                        // Option 1: + Add new product… (Bypasses to AddEditProductDialog prompt)
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = null,
                                        tint = BrandPrimaryBlue,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "+ Add new product…",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = BrandPrimaryBlue,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            },
                            onClick = {
                                dropdownExpanded = false
                                showDirectProductPrompt = true
                            }
                        )

                        HorizontalDivider(color = BorderStrokeDark, thickness = 1.dp)

                        // Option 2..N: Searchable list of all products from catalog
                        if (catalogProducts.isEmpty()) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "No products yet. Tap above to add one.",
                                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                                    )
                                },
                                onClick = {
                                    dropdownExpanded = false
                                    showDirectProductPrompt = true
                                }
                            )
                        } else {
                            OutlinedTextField(
                                value = productPickerSearch,
                                onValueChange = { productPickerSearch = it },
                                placeholder = { Text("Search product / HSN / barcode...", fontSize = 11.5.sp, color = TextMuted) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(8.dp)
                            )
                            val filteredPickerProducts = catalogProducts.filter { prod ->
                                val q = productPickerSearch.trim()
                                q.isBlank() ||
                                    prod.name.contains(q, ignoreCase = true) ||
                                    prod.hsnCode.orEmpty().contains(q, ignoreCase = true) ||
                                    prod.barcode.orEmpty().contains(q, ignoreCase = true)
                            }.take(30)
                            filteredPickerProducts.forEach { prod ->
                                val isSelected = selectedProduct?.id == prod.id || title == prod.name
                                DropdownMenuItem(
                                    text = {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 2.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = prod.name,
                                                    style = MaterialTheme.typography.bodyMedium.copy(
                                                        color = if (isSelected) BrandPrimaryBlue else TextWhite,
                                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                                    ),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f, fill = false)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = CurrencyFormatter.formatCurrency(prod.defaultPrice),
                                                    style = MaterialTheme.typography.bodyMedium.copy(
                                                        color = ImperialGoldLight,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "GST ${prod.gstRate.toInt()}% • ${prod.unit}${prod.hsnCode?.let { " • HSN $it" } ?: ""}",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = TextMuted,
                                                    fontSize = 10.sp
                                                )
                                            )
                                        }
                                    },
                                    onClick = {
                                        selectedProduct = prod
                                        title = prod.name
                                        val pickedPrice = if (isPurchaseMode && prod.purchasePrice > 0.0) prod.purchasePrice else prod.defaultPrice
                                        priceStr = if (pickedPrice % 1.0 == 0.0) pickedPrice.toInt().toString() else pickedPrice.toString()
                                        gstRate = prod.gstRate
                                        hsnCode = prod.hsnCode.orEmpty()
                                        isTaxIncluded = prod.isTaxIncluded
                                        dropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Item description / Title field
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Product / Description", color = TextMuted) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = ElevatedSlate,
                        unfocusedContainerColor = ElevatedSlate,
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite
                    ),
                    shape = RoundedCornerShape(10.dp)
                )

                // Rate & Qty row
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = priceStr,
                        onValueChange = { priceStr = it },
                        label = { Text("Rate (₹)", color = TextMuted) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = ElevatedSlate,
                            unfocusedContainerColor = ElevatedSlate,
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )

                    OutlinedTextField(
                        value = qtyStr,
                        onValueChange = { qtyStr = it },
                        label = { Text("Qty (${unitLabel})", color = TextMuted) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = ElevatedSlate,
                            unfocusedContainerColor = ElevatedSlate,
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )
                }

                // Discount row (% or ₹) + HSN Code
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = discountStr,
                        onValueChange = { discountStr = it },
                        label = { Text(if (discountInRupees) "Discount (₹)" else "Discount (%)", color = TextMuted) },
                        placeholder = { Text("0", color = TextSubtle) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = ElevatedSlate,
                            unfocusedContainerColor = ElevatedSlate,
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(ElevatedSlate)
                            .border(1.dp, BorderStrokeDark, RoundedCornerShape(10.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf("%" to false, "₹" to true).forEach { (sym, isRs) ->
                            val active = discountInRupees == isRs
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (active) BrandPrimaryBlue else Color.Transparent)
                                    .clickable { discountInRupees = isRs }
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = sym,
                                    color = if (active) Color.White else TextMuted,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }

                // HSN Code
                OutlinedTextField(
                    value = hsnCode,
                    onValueChange = { hsnCode = it },
                    label = { Text("HSN / SAC Code (Optional)", color = TextMuted) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = ElevatedSlate,
                        unfocusedContainerColor = ElevatedSlate,
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite
                    ),
                    shape = RoundedCornerShape(10.dp)
                )

                // GST Rate selector chips
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "GST Rate (${gstRate.toInt()}%)",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(0.0, 5.0, 12.0, 18.0, 28.0).forEach { rate ->
                            val isSelected = gstRate == rate
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSelected) BrandPrimaryBlue else ElevatedSlate)
                                    .border(1.dp, if (isSelected) BrandPrimaryBlue else BorderStrokeDark, RoundedCornerShape(6.dp))
                                    .clickable { gstRate = rate }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "${rate.toInt()}%",
                                    fontSize = 11.sp,
                                    color = if (isSelected) Color.White else TextWhite,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    val previewDiscVal = (discountStr.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
                    val previewItem = LineItem(
                        title = title,
                        unitPrice = priceStr.toDoubleOrNull() ?: 0.0,
                        quantity = (qtyStr.toDoubleOrNull() ?: 1.0).coerceAtLeast(0.001),
                        gstRatePercent = gstRate,
                        isTaxIncluded = isTaxIncluded,
                        discountPercent = if (!discountInRupees) previewDiscVal.coerceAtMost(100.0) else 0.0,
                        discountAmount = if (discountInRupees) previewDiscVal else 0.0,
                        unit = unitLabel.ifBlank { "PCS" }
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(ElevatedSlate)
                            .clickable { isTaxIncluded = !isTaxIncluded }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Include GST in Rate",
                                color = TextWhite,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            )
                            Text(
                                text = "Base ${CurrencyFormatter.formatCurrencyExact(previewItem.subtotal)} + GST ${CurrencyFormatter.formatCurrencyExact(previewItem.gstAmount)} = ${CurrencyFormatter.formatCurrencyExact(previewItem.total)}",
                                color = EmeraldJama,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.5.sp
                            )
                        }
                        androidx.compose.material3.Switch(
                            checked = isTaxIncluded,
                            onCheckedChange = { isTaxIncluded = it }
                        )
                    }
                }
        }
    }
}

@Composable
fun ChangeCustomerDialog(
    currentName: String,
    currentPhone: String,
    currentGstin: String = "",
    existingCustomers: List<CustomerEntity> = emptyList(),
    onLookupGstin: (suspend (String) -> Result<ApiGstinLookupResponse>)? = null,
    onDismiss: () -> Unit,
    onSelect: (String, String, String, String) -> Unit
) {
    val container = LocalChopdaContainer.current
    val haptic = LocalHapticFeedback.current
    var name by remember { mutableStateOf(currentName) }
    var phone by remember { mutableStateOf(currentPhone) }
    var gstin by remember { mutableStateOf(currentGstin) }
    var searchCustomerQuery by remember { mutableStateOf("") }

    var isFetchingGst by remember { mutableStateOf(false) }
    var gstVerifiedName by remember { mutableStateOf<String?>(null) }
    var detectedState by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    val handleAutoFetchGstin: (String) -> Unit = { targetGstin ->
        val cleanGst = targetGstin.trim().uppercase()
        if (cleanGst.length == 15 && onLookupGstin != null && !isFetchingGst) {
            isFetchingGst = true
            scope.launch {
                val res = onLookupGstin(cleanGst)
                isFetchingGst = false
                if (res.isSuccess) {
                    val data = res.getOrNull()
                    if (data != null && data.success) {
                        val officialName = data.name?.ifBlank { data.tradeName } ?: data.tradeName ?: ""
                        if (name.isBlank() || name.equals("Cash Sale", ignoreCase = true) || name.startsWith("Customer", ignoreCase = true)) {
                            name = officialName
                        }
                        if (!data.state.isNullOrBlank()) {
                            detectedState = data.state
                        }
                        gstVerifiedName = officialName
                        try {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        } catch (_: Exception) {}
                        container.feedbackDriver.showToast("✓ Customer Auto-Filled: $officialName")
                    }
                }
            }
        }
    }

    LaunchedEffect(gstin) {
        val cleanGst = gstin.trim().uppercase()
        if (cleanGst.length >= 2) {
            val st = GstUtils.getStateFromGstin(cleanGst)
            if (st != null) detectedState = st
        }
        if (cleanGst.length == 15 && gstVerifiedName == null && !isFetchingGst && onLookupGstin != null) {
            handleAutoFetchGstin(cleanGst)
        }
    }

    val matchingCustomers = remember(searchCustomerQuery, existingCustomers) {
        if (searchCustomerQuery.isBlank()) existingCustomers.take(4)
        else existingCustomers.filter {
            it.name.contains(searchCustomerQuery, ignoreCase = true) ||
            it.phone.contains(searchCustomerQuery)
        }
    }

    val launchContactPicker = rememberPlatformContactPicker { pickedName, pickedPhone ->
        if (pickedName.isNotBlank()) name = pickedName
        if (pickedPhone.isNotBlank()) {
            phone = pickedPhone.replace(com.digitalchopda.shared.util.PhoneSanitizer.NON_PHONE_PLUS_REGEX, "")
        }
    }

    ChopdaModalDialog(
        onDismissRequest = onDismiss,
        title = "Customer Details",
        subtitle = "Assign buyer & contact info",
        icon = Icons.Default.PersonOutline,
        widthFraction = 0.94f,
        maxHeightFraction = 0.88f,
        scrollable = true,
        isBottomSheet = true,
        buttons = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f).height(46.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderStrokeDark)
                ) {
                    Text("Cancel", color = TextMuted, fontWeight = FontWeight.SemiBold)
                }
                Box(modifier = Modifier.weight(1.5f)) {
                    ChopdaPrimaryButton(
                        text = "SET CUSTOMER",
                        enabled = name.isNotBlank(),
                        onClick = {
                            val resolvedState = detectedState
                                ?: existingCustomers.firstOrNull {
                                    (phone.isNotBlank() && it.phone == phone) || it.name.equals(name, ignoreCase = true)
                                }?.state
                                ?: ""
                            onSelect(name, phone, gstin, resolvedState)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (existingCustomers.isNotEmpty()) {
                var customerDropdownOpen by remember { mutableStateOf(false) }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "👥 Pick Saved Customer:",
                        style = MaterialTheme.typography.labelSmall.copy(color = ImperialGoldLight, fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = if (customerDropdownOpen) "Close list ▲" else "Choose from Dropdown ▼",
                        style = MaterialTheme.typography.labelSmall.copy(color = BrandPrimaryBlue, fontWeight = FontWeight.Bold, fontSize = 11.sp),
                        modifier = Modifier.clickable { customerDropdownOpen = !customerDropdownOpen }
                    )
                }

                if (customerDropdownOpen) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(MidnightCardSurface)
                                .border(1.dp, BorderStrokeDark, RoundedCornerShape(8.dp))
                                .padding(8.dp)
                        ) {
                            OutlinedTextField(
                                value = searchCustomerQuery,
                                onValueChange = { searchCustomerQuery = it },
                                placeholder = { Text("Filter saved customers...", fontSize = 11.sp, color = TextMuted) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = RoundedCornerShape(8.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = ElevatedSlate,
                                    unfocusedContainerColor = ElevatedSlate,
                                    focusedTextColor = TextWhite,
                                    unfocusedTextColor = TextWhite
                                )
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            val filtered = existingCustomers.filter {
                                searchCustomerQuery.isBlank() ||
                                it.name.contains(searchCustomerQuery, ignoreCase = true) ||
                                it.phone.contains(searchCustomerQuery)
                            }
                            filtered.take(6).forEach { c ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable {
                                            name = c.name
                                            phone = c.phone
                                            gstin = c.gstin
                                            detectedState = c.state
                                            customerDropdownOpen = false
                                            searchCustomerQuery = ""
                                        }
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(c.name, color = TextWhite, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                        if (c.phone.isNotBlank()) {
                                            Text(c.phone, color = TextMuted, fontSize = 10.sp)
                                        }
                                    }
                                    if (name.equals(c.name, ignoreCase = true)) {
                                        Icon(Icons.Default.Check, contentDescription = null, tint = EmeraldJama, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(matchingCustomers, key = { it.id }, contentType = { "customer_pick" }) { c ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ElevatedSlate)
                                    .border(1.dp, ImperialGold.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                    .clickable {
                                        name = c.name
                                        phone = c.phone
                                        gstin = c.gstin
                                        detectedState = c.state
                                    }
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = c.name,
                                    fontSize = 11.sp,
                                    color = TextWhite,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
                HorizontalDivider(color = BorderStrokeDark, thickness = 0.8.dp)
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Customer Name", color = TextMuted) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = ElevatedSlate,
                    unfocusedContainerColor = ElevatedSlate,
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite
                ),
                shape = RoundedCornerShape(10.dp)
            )

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Phone Number", color = TextMuted) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next),
                trailingIcon = {
                    IconButton(onClick = { launchContactPicker() }) {
                        Icon(
                            imageVector = Icons.Default.Contacts,
                            contentDescription = "Pick Contact from Phonebook",
                            tint = ImperialGoldLight
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = ElevatedSlate,
                    unfocusedContainerColor = ElevatedSlate,
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite
                ),
                shape = RoundedCornerShape(10.dp)
            )

            // Quick Import from Phone Contacts Chip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(ElevatedSlate)
                    .clickable { launchContactPicker() }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Contacts,
                    contentDescription = null,
                    tint = ImperialGoldLight,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Import Party from Phone Contacts 📱",
                    color = ImperialGoldLight,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "CUSTOMER GSTIN (Auto-Fill Available)",
                    color = TextMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                if (onLookupGstin != null && gstin.trim().length == 15 && !isFetchingGst) {
                    Text(
                        text = "⚡ Auto-Fill",
                        color = BrandPrimaryBlue,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable { handleAutoFetchGstin(gstin) }
                            .padding(vertical = 2.dp)
                    )
                }
            }

            OutlinedTextField(
                value = gstin,
                onValueChange = {
                    val up = it.uppercase()
                    gstin = up
                    if (up.length != 15) gstVerifiedName = null
                },
                label = { Text("Customer GSTIN (15-digit)", color = TextMuted) },
                singleLine = true,
                trailingIcon = {
                    if (isFetchingGst) {
                        CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(16.dp), color = BrandPrimaryBlue)
                    } else if (gstVerifiedName != null) {
                        Icon(Icons.Default.CheckCircle, contentDescription = "Verified", tint = EmeraldJama, modifier = Modifier.size(18.dp))
                    } else if (onLookupGstin != null && gstin.trim().length == 15) {
                        IconButton(onClick = { handleAutoFetchGstin(gstin) }) {
                            Icon(Icons.Default.Bolt, contentDescription = "Fetch GST Details", tint = BrandPrimaryBlue, modifier = Modifier.size(18.dp))
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters, imeAction = ImeAction.Done),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = ElevatedSlate,
                    unfocusedContainerColor = ElevatedSlate,
                    focusedBorderColor = if (gstVerifiedName != null) EmeraldJama else BrandPrimaryBlue,
                    unfocusedBorderColor = if (gstVerifiedName != null) EmeraldJama.copy(alpha = 0.7f) else BorderStrokeDark,
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite
                ),
                shape = RoundedCornerShape(10.dp)
            )

            if (gstVerifiedName != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(start = 2.dp)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldJama, modifier = Modifier.size(13.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "✓ Verified: $gstVerifiedName" + (if (detectedState != null) " ($detectedState)" else ""),
                        color = EmeraldJama,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

data class BillSuccessData(
    val docType: String,
    val docTypeTitle: String,
    val invoiceId: Long,
    val invoiceNumber: String,
    val customerName: String,
    val customerPhone: String,
    val grandTotal: Double,
    val pdfPath: String?,
    val serverOrderId: Long?
)

@Composable
fun ProductQuantityPromptDialog(
    product: Product,
    onDismiss: () -> Unit,
    onConfirmQuantity: (Double) -> Unit
) {
    var quantityText by remember { mutableStateOf("1") }
    val unitPrice = product.defaultPrice
    val qty = quantityText.toDoubleOrNull()?.coerceAtLeast(0.001) ?: 1.0
    val subtotal = if (product.isTaxIncluded && product.gstRate > 0.0) {
        (qty * unitPrice) / (1.0 + (product.gstRate / 100.0))
    } else {
        qty * unitPrice
    }
    val gstAmount = if (product.isTaxIncluded && product.gstRate > 0.0) {
        (qty * unitPrice) - subtotal
    } else {
        subtotal * (product.gstRate / 100.0)
    }
    val grandTotal = if (product.isTaxIncluded && product.gstRate > 0.0) {
        qty * unitPrice
    } else {
        subtotal + gstAmount
    }

    ChopdaModalDialog(
        onDismissRequest = onDismiss,
        title = "Enter Quantity",
        subtitle = product.name,
        icon = Icons.Default.ShoppingBag,
        iconTint = BrandPrimaryBlue,
        widthFraction = 0.94f,
        isBottomSheet = true,
        buttons = {
            ChopdaPrimaryButton(
                text = "CONFIRM & ADD TO BILL (₹ ${if (grandTotal % 1.0 == 0.0) grandTotal.toInt().toString() else com.digitalchopda.shared.platformFormatDecimal(grandTotal, 2)})",
                onClick = {
                    onConfirmQuantity(qty)
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Price & Tax Info Banner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(ElevatedSlate)
                    .border(1.dp, BorderStrokeDark, RoundedCornerShape(10.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Unit Selling Price",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSubtle, fontSize = 11.5.sp)
                    )
                    Text(
                        text = "₹ ${if (unitPrice % 1.0 == 0.0) unitPrice.toInt().toString() else com.digitalchopda.shared.platformFormatDecimal(unitPrice, 2)} / ${product.unit.ifBlank { "pcs" }}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = DarkNavy)
                    )
                }
                if (product.gstRate > 0) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(BrandAccentSoft)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${product.gstRate.toInt()}% GST",
                            fontWeight = FontWeight.Bold,
                            color = BrandPrimaryBlue,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            // Big Stepper & Numeric Input
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        val current = quantityText.toDoubleOrNull() ?: 1.0
                        if (current > 1.0) quantityText = com.digitalchopda.shared.domain.model.formatQuantity(current - 1.0)
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(ElevatedSlate)
                        .border(1.dp, BorderStrokeDark, CircleShape)
                ) {
                    Text("-", fontSize = 24.sp, fontWeight = FontWeight.Black, color = DarkNavy)
                }

                Spacer(modifier = Modifier.width(16.dp))

                OutlinedTextField(
                    value = quantityText,
                    onValueChange = { input ->
                        val filtered = input.filter { it.isDigit() || it == '.' }
                        if (filtered.count { it == '.' } <= 1 && filtered.length <= 8) {
                            quantityText = filtered
                        }
                    },
                    textStyle = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Black,
                        color = DarkNavy,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    ),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.width(120.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandPrimaryBlue,
                        unfocusedBorderColor = BorderStrokeDark
                    )
                )

                Spacer(modifier = Modifier.width(16.dp))

                IconButton(
                    onClick = {
                        val current = quantityText.toDoubleOrNull() ?: 1.0
                        quantityText = com.digitalchopda.shared.domain.model.formatQuantity(current + 1.0)
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(BrandPrimaryBlue)
                ) {
                    Text("+", fontSize = 24.sp, fontWeight = FontWeight.Black, color = Color.White)
                }
            }

            // Quick Adder Chips: +1, +5, +10, +25, +50
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(1, 5, 10, 25, 50).forEach { addVal ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(ElevatedSlate)
                            .border(1.dp, BorderStrokeDark, RoundedCornerShape(8.dp))
                            .clickable {
                                val current = quantityText.toIntOrNull() ?: 0
                                quantityText = (current + addVal).toString()
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "+$addVal",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandPrimaryBlue
                        )
                    }
                }
            }
        }
    }
}

