package com.digitalchopda.shared.presentation.billing

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DocumentScanner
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
import com.digitalchopda.shared.core.document.ReportExportHelper
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalchopda.shared.core.designsystem.BentoAmberInk
import com.digitalchopda.shared.core.designsystem.BentoAmberTint
import com.digitalchopda.shared.core.designsystem.BentoEmeraldInk
import com.digitalchopda.shared.core.designsystem.BentoEmeraldTint
import com.digitalchopda.shared.core.designsystem.BorderStrokeDark
import com.digitalchopda.shared.core.designsystem.BorderStrokeLight
import com.digitalchopda.shared.core.designsystem.BrandAccentSoft
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueBorder
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueDeep
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueLight
import com.digitalchopda.shared.core.designsystem.ChopdaBorder
import com.digitalchopda.shared.core.designsystem.ChopdaCanvas
import com.digitalchopda.shared.core.designsystem.ChopdaLayoutTokens
import com.digitalchopda.shared.core.designsystem.ChopdaPillBadge
import com.digitalchopda.shared.core.designsystem.ChopdaSegmentedControl
import com.digitalchopda.shared.core.designsystem.ChopdaStickyTotalFooter
import com.digitalchopda.shared.core.designsystem.ChopdaSurface
import com.digitalchopda.shared.core.designsystem.ChopdaSurfaceVariant
import com.digitalchopda.shared.core.designsystem.ChopdaTabOption
import com.digitalchopda.shared.core.designsystem.EmeraldJamaInk
import com.digitalchopda.shared.core.designsystem.FONT_FEATURE_TABULAR_NUMBERS
import com.digitalchopda.shared.core.designsystem.TextPrimary
import com.digitalchopda.shared.core.designsystem.WarningAmberInk
import com.digitalchopda.shared.core.designsystem.getAvatarColors
import com.digitalchopda.shared.core.designsystem.DarkNavy
import com.digitalchopda.shared.core.designsystem.ChopdaCard
import com.digitalchopda.shared.core.designsystem.ChopdaCircleBackButton
import com.digitalchopda.shared.core.designsystem.StickyFooterBorder
import com.digitalchopda.shared.core.designsystem.StickyFooterTint
import com.digitalchopda.shared.core.designsystem.ChopdaClothGradient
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
import com.digitalchopda.shared.core.designsystem.BrandPrimaryGradient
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
    isClone: Boolean = false,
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
    onOpenVoiceAppend: () -> Unit = {},
    onOpenScanSlip: () -> Unit = {},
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

    LaunchedEffect(initialMode, editId, isClone, initialPartyId, initialPartyName, initialPartyPhone, initialInvoiceId, initialStorefrontOrderId) {
        val routeKey = "$initialMode:$editId:$isClone:$initialPartyId:$initialPartyName:$initialPartyPhone:$initialInvoiceId:$initialStorefrontOrderId"
        if (!viewModel.consumeInitialHydration(routeKey)) return@LaunchedEffect

        val skipNext = editId > 0L && !isClone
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
            viewModel.loadDocumentForEdit(initialMode, editId, isClone = isClone)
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

    val activeCompany by viewModel.activeCompany.collectAsStateWithLifecycle()
    var showSubscriptionDialog by remember { mutableStateOf(false) }
    val invoiceNumber by viewModel.invoiceNumber.collectAsStateWithLifecycle()
    val isManualInvoiceNumber by viewModel.isManualInvoiceNumber.collectAsStateWithLifecycle()
    val customRoundOffText by viewModel.customRoundOffText.collectAsStateWithLifecycle()
    val effectiveRoundOff by viewModel.effectiveRoundOff.collectAsStateWithLifecycle()
    val effectiveGrandTotal by viewModel.effectiveGrandTotal.collectAsStateWithLifecycle()
    val paymentMethodTag by viewModel.paymentMethodTag.collectAsStateWithLifecycle()
    val splitPaymentEnabled by viewModel.splitPaymentEnabled.collectAsStateWithLifecycle()
    val splitRows by viewModel.splitRows.collectAsStateWithLifecycle()
    val dueDate by viewModel.dueDate.collectAsStateWithLifecycle()
    val orderRef by viewModel.orderRef.collectAsStateWithLifecycle()
    val customerName by viewModel.customerName.collectAsStateWithLifecycle()
    val customerPhone by viewModel.customerPhone.collectAsStateWithLifecycle()
    val customerGstin by viewModel.customerGstin.collectAsStateWithLifecycle()
    val isInterstate by viewModel.isInterstate.collectAsStateWithLifecycle()
    val selectedStatus by viewModel.selectedStatus.collectAsStateWithLifecycle()
    val paidAmount by viewModel.paidAmount.collectAsStateWithLifecycle()
    val selectedPaymentMode by viewModel.selectedPaymentMode.collectAsStateWithLifecycle()
    val lineItems by viewModel.lineItems.collectAsStateWithLifecycle()
    val taxCalc by viewModel.taxCalculation.collectAsStateWithLifecycle()
    val stockItems by viewModel.stockItems.collectAsStateWithLifecycle()
    val catalogProducts by viewModel.catalogProducts.collectAsStateWithLifecycle()
    val existingCustomers by viewModel.matchingCustomers.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()
    val documentMode by viewModel.documentMode.collectAsStateWithLifecycle()
    val selectedGodownId by viewModel.selectedGodownId.collectAsStateWithLifecycle()
    val quotationDocType by viewModel.quotationDocType.collectAsStateWithLifecycle()
    val supplierInvoiceNo by viewModel.supplierInvoiceNo.collectAsStateWithLifecycle()
    val originalInvoiceNumber by viewModel.originalInvoiceNumber.collectAsStateWithLifecycle()
    val returnReason by viewModel.returnReason.collectAsStateWithLifecycle()
    val pastInvoices by viewModel.pastInvoices.collectAsStateWithLifecycle()
    val filteredReturnInvoices by viewModel.filteredPastInvoicesForReturn.collectAsStateWithLifecycle()
    val remarks by viewModel.remarks.collectAsStateWithLifecycle()
    val returnItemQuotas by viewModel.returnItemQuotas.collectAsStateWithLifecycle()
    val isLinkedInvoiceFullyReturned by viewModel.isLinkedInvoiceFullyReturned.collectAsStateWithLifecycle()
    val isLoadingReturnQuotas by viewModel.isLoadingReturnQuotas.collectAsStateWithLifecycle()
    val availableCreditsForParty by viewModel.availableCreditsForParty.collectAsStateWithLifecycle()
    val applyAvailableCredits by viewModel.applyAvailableCredits.collectAsStateWithLifecycle()
    val isEditingExistingInvoice by viewModel.isEditingExistingInvoice.collectAsStateWithLifecycle()
    val isEditingExistingQuotation by viewModel.isEditingExistingQuotation.collectAsStateWithLifecycle()
    val isEditingExistingPurchase by viewModel.isEditingExistingPurchase.collectAsStateWithLifecycle()
    val existingPaidAmount by viewModel.existingPaidAmount.collectAsStateWithLifecycle()
    val existingCreditedAmount by viewModel.existingCreditedAmount.collectAsStateWithLifecycle()
    val isEditPartyLocked by viewModel.isEditPartyLocked.collectAsStateWithLifecycle()
    val editValidationError by viewModel.editValidationError.collectAsStateWithLifecycle()
    val discountState by viewModel.discountState.collectAsStateWithLifecycle()
    val invoiceDate by viewModel.invoiceDate.collectAsStateWithLifecycle()
    val selectedPartyId by viewModel.selectedPartyId.collectAsStateWithLifecycle()
    val billingAddressId by viewModel.billingAddressId.collectAsStateWithLifecycle()
    val billingName by viewModel.billingName.collectAsStateWithLifecycle()
    val billingPhone by viewModel.billingPhone.collectAsStateWithLifecycle()
    val billingAddress by viewModel.billingAddress.collectAsStateWithLifecycle()
    val billingCity by viewModel.billingCity.collectAsStateWithLifecycle()

    // Term 5: Smart Party Price Memory + Mid-Invoice Voice Append + GST Guard
    var partyItemPrices by remember { mutableStateOf<Map<Long, com.digitalchopda.shared.network.ApiPartyItemPriceDto>>(emptyMap()) }
    LaunchedEffect(selectedPartyId, documentMode) {
        if (selectedPartyId > 0L && (documentMode == InvoiceViewModel.DocumentMode.INVOICE || documentMode == InvoiceViewModel.DocumentMode.QUOTATION)) {
            val res = runCatching { container.apiService.getPartyItemPrices(selectedPartyId) }.getOrNull()
            val list = res?.takeIf { it.isSuccessful }?.body().orEmpty()
            partyItemPrices = list.associateBy { it.productId }
        } else {
            partyItemPrices = emptyMap()
        }
    }
    val billingState by viewModel.billingState.collectAsStateWithLifecycle()
    val launchVoiceAppend: () -> Unit = {
        val disc = discountState
        val seededDraft = com.digitalchopda.shared.network.ApiVoiceDraftState(
            contactId = selectedPartyId.takeIf { it > 0L },
            customerName = customerName.ifBlank { "Walk-in Customer" },
            phone = customerPhone,
            gstin = customerGstin,
            state = billingState,
            isWalkIn = selectedPartyId <= 0L && customerName.isBlank(),
            invoiceDate = invoiceDate,
            dueDate = dueDate,
            orderRef = orderRef,
            notes = remarks,
            invoiceNumber = if (isEditingExistingInvoice || isManualInvoiceNumber) invoiceNumber else "",
            taxMode = if (isInterstate) "igst" else "split",
            discountType = disc.discountType,
            discountMode = disc.discountMode,
            discountValue = disc.discountValue,
            isDiscountBeforeTax = disc.isBeforeTax,
            items = lineItems.map { li ->
                com.digitalchopda.shared.network.ApiVoiceDraftItem(
                    productId = li.productId,
                    productName = li.title,
                    quantity = com.digitalchopda.shared.domain.model.formatQuantity(li.quantity),
                    unit = li.unit.ifBlank { "PCS" },
                    unitPrice = CurrencyFormatter.formatEditableAmount(li.baseUnitPrice),
                    gstRate = li.gstRatePercent,
                    hsnCode = li.sku,
                    discountMode = li.discountMode,
                    discountPercent = li.discountPercent,
                    discountAmount = li.discountAmount
                )
            }
        )
        val noteText = if (isEditingExistingInvoice && invoiceNumber.isNotBlank()) {
            "Editing $invoiceNumber — speak items or changes"
        } else {
            "Voice Append — speak items to add or edit"
        }
        com.digitalchopda.shared.presentation.voice.VoiceDraftHandoff.put(
            draft = seededDraft,
            note = noteText,
            appendMode = true
        )
        onOpenVoiceAppend()
    }
    LaunchedEffect(Unit) {
        val appended = com.digitalchopda.shared.presentation.voice.VoiceAppendResultHandoff.consume() ?: return@LaunchedEffect
        val mappedLines = appended.items.mapIndexed { idx, vItem ->
            val vQty = vItem.quantity.toDoubleOrNull() ?: 1.0
            val vRate = vItem.unitPrice.toDoubleOrNull() ?: 0.0
            LineItem(
                itemId = (idx + 1L),
                sku = vItem.hsnCode,
                title = vItem.productName,
                unitPrice = vRate,
                quantity = vQty,
                gstRatePercent = vItem.gstRate,
                isTaxIncluded = false,
                discountPercent = if (vItem.discountMode == "amount") 0.0 else vItem.discountPercent,
                discountAmount = if (vItem.discountMode == "amount") vItem.discountAmount else 0.0,
                discountMode = vItem.discountMode,
                unit = vItem.unit.ifBlank { "PCS" },
                productId = vItem.productId
            )
        }
        viewModel.replaceLineItems(mappedLines)
        if (!isEditPartyLocked && !appended.isWalkIn && appended.customerName.isNotBlank()) {
            val shouldUpdateCustomer = customerName.isBlank() ||
                !customerName.equals(appended.customerName, ignoreCase = true)
            if (shouldUpdateCustomer) {
                viewModel.setCustomer(
                    appended.customerName,
                    appended.phone,
                    appended.gstin,
                    appended.state,
                    appended.contactId
                )
            }
        }
        if (appended.discountValue > 0.0 || (discountState.discountValue > 0.0 && appended.discountValue == 0.0)) {
            viewModel.updateInvoiceDiscount(
                discountType = appended.discountType.ifBlank { "general" },
                discountMode = appended.discountMode.ifBlank { "percent" },
                discountValueText = if (appended.discountValue > 0.0) {
                    com.digitalchopda.shared.domain.model.formatQuantity(appended.discountValue)
                } else "",
                isBeforeTax = appended.isDiscountBeforeTax
            )
        }
        if (appended.notes != remarks && appended.notes.isNotBlank()) {
            viewModel.setRemarks(appended.notes)
        }
        val count = mappedLines.size
        val toastMsg = if (count == 0) {
            "Cleared items via Voice AI"
        } else {
            "Applied $count voice item${if (count == 1) "" else "s"} to invoice"
        }
        container.feedbackDriver.showToast(toastMsg)
    }
    val billingPincode by viewModel.billingPincode.collectAsStateWithLifecycle()
    val shippingSameAsBilling by viewModel.shippingSameAsBilling.collectAsStateWithLifecycle()
    val shippingAddressId by viewModel.shippingAddressId.collectAsStateWithLifecycle()
    val shippingName by viewModel.shippingName.collectAsStateWithLifecycle()
    val shippingPhone by viewModel.shippingPhone.collectAsStateWithLifecycle()
    val shippingAddress by viewModel.shippingAddress.collectAsStateWithLifecycle()
    val shippingCity by viewModel.shippingCity.collectAsStateWithLifecycle()
    val shippingState by viewModel.shippingState.collectAsStateWithLifecycle()
    val shippingPincode by viewModel.shippingPincode.collectAsStateWithLifecycle()
    val shippingGstin by viewModel.shippingGstin.collectAsStateWithLifecycle()
    val shippingLegalName by viewModel.shippingLegalName.collectAsStateWithLifecycle()
    val partyAddresses by viewModel.partyAddresses.collectAsStateWithLifecycle()
    val isLoadingPartyAddresses by viewModel.isLoadingPartyAddresses.collectAsStateWithLifecycle()
    var showBillShipPanel by remember { mutableStateOf(false) }
    var showEntityDiscountEditor by remember { mutableStateOf(false) }
    var showReturnReasonDropdown by remember { mutableStateOf(false) }
    var showPastInvoicesDropdown by remember { mutableStateOf(false) }

    LaunchedEffect(pastInvoices, initialInvoiceId) {
        if (!viewModel.isInitialAutoSelectBlocked() && initialInvoiceId > 0L && pastInvoices.isNotEmpty()) {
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
                    unit = "PCS"
                )
                viewModel.addProductFromCatalog(fallbackProd, quantity = 1)
                autoAddedProductForQuantity = fallbackProd
            }
        }
    }

    var showAddItemDialog by remember { mutableStateOf(false) }
    var showDirectAddProductPrompt by remember { mutableStateOf(false) }
    var showCustomerModal by remember { mutableStateOf(false) }
    var partyDropdownExpanded by remember { mutableStateOf(false) }
    var hasAutoOpenedPartyPicker by remember { mutableStateOf(false) }
    var showInvoiceDatePicker by remember { mutableStateOf(false) }
    var partySearchQuery by remember { mutableStateOf("") }
    var remoteSearchedParties by remember { mutableStateOf<List<CustomerEntity>>(emptyList()) }
    LaunchedEffect(partyDropdownExpanded, partySearchQuery, activeCompany.id) {
        val q = partySearchQuery.trim()
        if (!partyDropdownExpanded || q.length < 2) {
            remoteSearchedParties = emptyList()
        } else {
            kotlinx.coroutines.delay(250L)
            remoteSearchedParties = customerRepository.searchContactsRemote(activeCompany.id, q)
        }
    }
    var showPaymentMethodMenu by remember { mutableStateOf(false) }
    var showNumberingModal by remember { mutableStateOf(false) }
    var showDateTermsAccordion by remember { mutableStateOf(false) }
    var showNotesEditor by remember { mutableStateOf(false) }
    var showThermalPreview by remember { mutableStateOf(false) }
    var showUpiQrDialog by remember { mutableStateOf(false) }
    var showBarcodeScanner by remember { mutableStateOf(false) }
    var showDiscardConfirmDialog by remember { mutableStateOf(false) }
    val thermalSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var billSuccessData by remember { mutableStateOf<BillSuccessData?>(null) }
    var isDispatchingSuccessWhatsApp by remember { mutableStateOf(false) }

    // Auto-open party dropdown disabled so the full invoice form stays visible on launch.
    LaunchedEffect(Unit) {
        hasAutoOpenedPartyPicker = true
    }

    val hasUnsavedDraft = !viewModel.isInitialAutoSelectBlocked() && (
        lineItems.isNotEmpty() ||
            remarks.isNotBlank() ||
            (!isLinkedInvoiceFullyReturned && customerName.isNotBlank() && customerName != "Walk-in Customer")
        )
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
            containerColor = ChopdaCanvas,
            topBar = {
                Column(modifier = Modifier.fillMaxWidth()) {
                TopAppBar(
                navigationIcon = {
                    Box(modifier = Modifier.padding(start = 12.dp, end = 6.dp)) {
                        ChopdaCircleBackButton(
                            size = 36.dp,
                            contentDescription = "Back",
                            onClick = attemptNavigateBack
                        )
                    }
                },
                title = {
                    val titleText = when (documentMode) {
                        InvoiceViewModel.DocumentMode.QUOTATION ->
                            if (quotationDocType == "proforma") {
                                if (isEditingExistingQuotation) "Edit Pro-Forma Invoice" else "Pro-Forma Invoice"
                            } else {
                                if (isEditingExistingQuotation) "Edit Quotation" else "Quotation Estimate"
                            }
                        InvoiceViewModel.DocumentMode.PURCHASE ->
                            if (isEditingExistingPurchase) "Edit Purchase Bill" else "Inward Purchase"
                        InvoiceViewModel.DocumentMode.SALES_RETURN -> "Sales Return"
                        else -> if (isEditingExistingInvoice) "Edit Tax Invoice" else "New Sales Invoice"
                    }
                    Text(
                        text = titleText,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            fontSize = 17.5.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                actions = {
                    if (documentMode == InvoiceViewModel.DocumentMode.INVOICE || documentMode == InvoiceViewModel.DocumentMode.QUOTATION) {
                        IconButton(onClick = launchVoiceAppend) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = if (isEditingExistingInvoice) "Edit invoice with AI Voice" else "Dictate items with AI Voice",
                                tint = BrandPrimaryBlue,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                    IconButton(onClick = { showThermalPreview = true }) {
                        Icon(
                            imageVector = Icons.Default.Print,
                            contentDescription = "Preview thermal print",
                            tint = BrandPrimaryBlue,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ChopdaSurface
                )
            )
            HorizontalDivider(color = ChopdaBorder, thickness = 0.8.dp)
                }
        },
        bottomBar = {
            val isCtaBlocked = isSaving ||
                editValidationError != null ||
                (documentMode == InvoiceViewModel.DocumentMode.SALES_RETURN && isLoadingReturnQuotas)
            val footerLabel = when (documentMode) {
                InvoiceViewModel.DocumentMode.PURCHASE -> "TOTAL PURCHASE"
                InvoiceViewModel.DocumentMode.SALES_RETURN -> "TOTAL REFUND"
                InvoiceViewModel.DocumentMode.QUOTATION -> "ESTIMATED TOTAL"
                else -> "TOTAL TO PAY"
            }
            val footerModeBadge = when {
                documentMode == InvoiceViewModel.DocumentMode.QUOTATION || documentMode == InvoiceViewModel.DocumentMode.SALES_RETURN -> null
                isEditingExistingInvoice || isEditingExistingPurchase -> null
                splitPaymentEnabled -> "Split"
                paymentMethodTag == "net" -> "Net"
                paymentMethodTag == "upi" -> "UPI"
                paymentMethodTag == "card" -> "Card"
                paymentMethodTag == "bank_transfer" -> "Bank"
                else -> "Cash"
            }
            val footerCta = when (documentMode) {
                InvoiceViewModel.DocumentMode.PURCHASE -> if (isEditingExistingPurchase) "Update" else "Record"
                InvoiceViewModel.DocumentMode.SALES_RETURN -> "Issue"
                InvoiceViewModel.DocumentMode.QUOTATION -> if (isEditingExistingQuotation) "Update" else "Save"
                else -> if (isEditingExistingInvoice) "Update" else "Create"
            }
            ChopdaStickyTotalFooter(
                label = footerLabel,
                formattedAmount = CurrencyFormatter.formatCurrencyExact(effectiveGrandTotal),
                ctaText = if (isSaving) "Saving..." else footerCta,
                modeBadge = footerModeBadge,
                ctaEnabled = !isCtaBlocked,
                ctaIcon = Icons.AutoMirrored.Filled.Send,
                onCtaClick = {
                    if (isSaving) return@ChopdaStickyTotalFooter
                    if (documentMode == InvoiceViewModel.DocumentMode.SALES_RETURN && isLoadingReturnQuotas) {
                        return@ChopdaStickyTotalFooter
                    }
                    if (activeCompany.isExpired) {
                        showSubscriptionDialog = true
                        return@ChopdaStickyTotalFooter
                    }
                    if (lineItems.isEmpty()) {
                        if (documentMode == InvoiceViewModel.DocumentMode.SALES_RETURN && isLinkedInvoiceFullyReturned) {
                            container.feedbackDriver.showToast(
                                "All items on ${originalInvoiceNumber.ifBlank { "this invoice" }} have already been returned.",
                                isError = true
                            )
                        } else {
                            container.feedbackDriver.showToast("Please add at least 1 product to the bill")
                            showAddItemDialog = true
                        }
                        return@ChopdaStickyTotalFooter
                    }
                    if (lineItems.none { it.quantity > 0.0001 }) {
                        container.feedbackDriver.showToast(
                            "Please set quantity greater than 0 for at least 1 item",
                            isError = true
                        )
                        return@ChopdaStickyTotalFooter
                    }
                    if (editValidationError != null) {
                        return@ChopdaStickyTotalFooter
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
                                if (container.tokenStorage.isSoundboxEnabled()) {
                                    container.soundEffectsDriver.playSuccess()
                                }
                                container.feedbackDriver.showToast("Purchase recorded")
                                viewModel.markDocumentSaved()
                                onPurchaseRecorded()
                                billSuccessData = BillSuccessData(
                                    docType = "purchase",
                                    docTypeTitle = "Purchase Bill",
                                    invoiceId = invoice.id,
                                    invoiceNumber = invoice.invoiceNumber,
                                    customerName = invoice.customerName,
                                    customerPhone = invoice.customerPhone,
                                    grandTotal = invoice.grandTotal,
                                    pdfPath = pdfPath,
                                    serverOrderId = invoice.serverOrderId
                                )
                            } else if (isReturn) {
                                val dummyEntity = CreditNoteEntity(
                                    id = invoice.id,
                                    companyId = activeCompany.id,
                                    creditNoteNumber = invoice.invoiceNumber,
                                    customerName = invoice.customerName,
                                    customerPhone = invoice.customerPhone,
                                    totalAmount = invoice.grandTotal
                                )
                                viewModel.markDocumentSaved()
                                onCreditNoteCreated(dummyEntity, pdfPath)
                                viewModel.resetForNewBill()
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
                                if (container.tokenStorage.isSoundboxEnabled()) {
                                    container.soundEffectsDriver.playSuccess()
                                }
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
                            container.feedbackDriver.showToast(
                                com.digitalchopda.shared.util.humanizeUserError(err.message, "Could not save document. Please try again."),
                                isError = true
                            )
                        }
                    )
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = ChopdaLayoutTokens.ScreenPadding),
            contentPadding = PaddingValues(top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Document Mode Switcher (Tax Invoice vs Quotation / Pro-Forma; hidden when editing an existing document)
            if ((documentMode == InvoiceViewModel.DocumentMode.INVOICE || documentMode == InvoiceViewModel.DocumentMode.QUOTATION) &&
                !isEditingExistingInvoice && !isEditingExistingQuotation
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(BrandAccentSoft)
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val isInvoice = documentMode == InvoiceViewModel.DocumentMode.INVOICE
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(if (isInvoice) BrandPrimaryBlue else Color.Transparent)
                                    .clickable { viewModel.setDocumentMode(InvoiceViewModel.DocumentMode.INVOICE) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Tax Invoice (GST)",
                                    maxLines = 1,
                                    softWrap = false,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isInvoice) Color.White else TextMuted,
                                        fontSize = 12.sp
                                    )
                                )
                            }

                            val isQuotation = documentMode == InvoiceViewModel.DocumentMode.QUOTATION
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(if (isQuotation) BrandPrimaryBlue else Color.Transparent)
                                    .clickable { viewModel.setDocumentMode(InvoiceViewModel.DocumentMode.QUOTATION) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Quotation / Pro-Forma",
                                    maxLines = 1,
                                    softWrap = false,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isQuotation) Color.White else TextMuted,
                                        fontSize = 12.sp
                                    )
                                )
                            }
                        }

                        if (documentMode == InvoiceViewModel.DocumentMode.QUOTATION) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("quotation" to "Estimate / Quote", "proforma" to "Pro-Forma Invoice (PI)").forEach { (typeKey, label) ->
                                    val selected = quotationDocType == typeKey
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(9.dp))
                                            .clickable { viewModel.setQuotationDocType(typeKey) },
                                        shape = RoundedCornerShape(9.dp),
                                        color = if (selected) BrandAccentSoft else MidnightCardSurface,
                                        border = androidx.compose.foundation.BorderStroke(
                                            1.dp,
                                            if (selected) BrandPrimaryBlue else BorderStrokeDark
                                        )
                                    ) {
                                        Text(
                                            text = label,
                                            modifier = Modifier.padding(vertical = 7.dp, horizontal = 8.dp),
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis,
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
            }

            // 3. Items & Services Card (Unified single entry point — no duplicate buttons/search clutter)
            item {
                ChopdaCard(
                    cornerRadius = ChopdaLayoutTokens.CardRadius,
                    borderColor = ChopdaBorder,
                    backgroundColor = ChopdaSurface,
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Text(
                                text = "Added Items",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = DarkNavy,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(BrandAccentSoft)
                                    .padding(horizontal = 7.dp, vertical = 2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = lineItems.size.toString(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = BrandPrimaryBlue,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                )
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (documentMode == InvoiceViewModel.DocumentMode.INVOICE || documentMode == InvoiceViewModel.DocumentMode.QUOTATION) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(BrandAccentSoft)
                                        .border(0.8.dp, BrandPrimaryBlue.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                                        .clickable { launchVoiceAppend() }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Mic,
                                        contentDescription = if (isEditingExistingInvoice) "Edit with AI Voice" else "Dictate items",
                                        tint = BrandPrimaryBlue,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = if (isEditingExistingInvoice) "AI Voice" else "Dictate",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = BrandPrimaryBlue,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                    )
                                }
                            }
                            if (lineItems.isNotEmpty() && documentMode != InvoiceViewModel.DocumentMode.SALES_RETURN) {
                                Text(
                                    text = "+ Add item",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = BrandPrimaryBlue,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    ),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable { showAddItemDialog = true }
                                        .padding(horizontal = 6.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (documentMode == InvoiceViewModel.DocumentMode.SALES_RETURN && originalInvoiceNumber.isNotBlank()) {
                        val returnedHistory = returnItemQuotas.filter { it.alreadyReturnedQuantity > 0.0001 }
                        if (isLoadingReturnQuotas) {
                            Text(
                                text = "Checking returned items for $originalInvoiceNumber...",
                                style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 10.5.sp),
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        } else if (isLinkedInvoiceFullyReturned) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(DangerRed.copy(alpha = 0.09f))
                                    .border(1.dp, DangerRed.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = "100% Already Returned on $originalInvoiceNumber",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = DangerRed,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp
                                    )
                                )
                                returnItemQuotas.forEach { q ->
                                    Text(
                                        text = "• ${q.productName}: Returned ${com.digitalchopda.shared.domain.model.formatQuantity(q.alreadyReturnedQuantity)} / ${com.digitalchopda.shared.domain.model.formatQuantity(q.billedQuantity)} (0 remaining)",
                                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 10.5.sp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        } else if (returnedHistory.isNotEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(BrandAccentSoft)
                                    .border(1.dp, com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueBorder, RoundedCornerShape(10.dp))
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "Previously returned on $originalInvoiceNumber",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.5.sp
                                    )
                                )
                                returnedHistory.forEach { q ->
                                    val statusLabel = if (q.isFullyReturned) "100% returned" else "${com.digitalchopda.shared.domain.model.formatQuantity(q.remainingQuantity)} left"
                                    Text(
                                        text = "• ${q.productName}: Returned ${com.digitalchopda.shared.domain.model.formatQuantity(q.alreadyReturnedQuantity)} / ${com.digitalchopda.shared.domain.model.formatQuantity(q.billedQuantity)} ($statusLabel)",
                                        style = MaterialTheme.typography.bodySmall.copy(color = DarkNavy, fontSize = 10.5.sp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }

                    if (lineItems.isEmpty() && isLinkedInvoiceFullyReturned) {
                        Text(
                            text = "No returnable items left on $originalInvoiceNumber. Select another invoice above.",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 11.sp),
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    } else if (lineItems.isEmpty() && documentMode == InvoiceViewModel.DocumentMode.SALES_RETURN) {
                        val hasReturnCustomer = customerName.isNotBlank() &&
                            !customerName.equals("Walk-in Customer", ignoreCase = true)
                        Text(
                            text = when {
                                !hasReturnCustomer && customerPhone.isBlank() ->
                                    "Select a customer above, then choose their invoice under ORIGINAL BILL REF to populate returnable items."
                                originalInvoiceNumber.isBlank() ->
                                    "Choose an invoice under ORIGINAL BILL REF above to populate returnable items. Item rate & GST stay locked to the original bill."
                                isLoadingReturnQuotas ->
                                    "Loading items from $originalInvoiceNumber..."
                                else ->
                                    "No returnable items available for $originalInvoiceNumber."
                            },
                            style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 11.5.sp),
                            modifier = Modifier.padding(vertical = 6.dp)
                        )
                    } else if (lineItems.isEmpty()) {
                        // Barcode scanner soft-tinted box (SpeakBill airy rhythm in Royal Blue & White)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(86.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .bouncyClick { showBarcodeScanner = true },
                            shape = RoundedCornerShape(14.dp),
                            color = BrandAccentSoft,
                            border = BorderStroke(1.dp, BrandPrimaryBlueBorder)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.QrCodeScanner,
                                    contentDescription = "Scan barcode",
                                    tint = BrandPrimaryBlue,
                                    modifier = Modifier.size(30.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Tap to scan barcode",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = BrandPrimaryBlueInk
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Primary row: Royal Blue + Add Product / Item | Dark Slate Scan Slip
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1.45f)
                                    .height(46.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(BrandPrimaryBlue)
                                    .bouncyClick { showAddItemDialog = true },
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Add Product / Item",
                                        maxLines = 1,
                                        softWrap = false,
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(TextPrimary)
                                    .bouncyClick { onOpenScanSlip() },
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DocumentScanner,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Scan Slip",
                                        maxLines = 1,
                                        softWrap = false,
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.5.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Calm empty state container + quick create-new-item link
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = ChopdaSurfaceVariant
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp, horizontal = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "No products added yet.",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = TextMuted
                                )
                                Text(
                                    text = "+ Create new catalog item",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = BrandPrimaryBlueInk,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable { showDirectAddProductPrompt = true }
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    } else {
                        // Populated items list inside the Items & Services card
                        Column(modifier = Modifier.fillMaxWidth()) {
                            lineItems.forEachIndexed { index, item ->
                                if (index > 0) {
                                    HorizontalDivider(
                                        color = BorderStrokeDark.copy(alpha = 0.7f),
                                        thickness = 0.8.dp,
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    )
                                }
                                val isReturnLockedRow = documentMode == InvoiceViewModel.DocumentMode.SALES_RETURN
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .then(
                                            if (!isReturnLockedRow) Modifier.clickable { editingLineItemIndex = index }
                                            else Modifier
                                        )
                                ) {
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
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier
                                                    .weight(1f, fill = false)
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
                                                fontSize = 14.sp
                                            ),
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            val isZeroQty = item.quantity <= 0.0001
                                            Text(
                                                text = if (isZeroQty) {
                                                    "0 ${item.unit} (Excluded from save)"
                                                } else {
                                                    "${com.digitalchopda.shared.domain.model.formatQuantity(item.quantity)} ${item.unit} × ${CurrencyFormatter.formatCurrencyExact(item.baseUnitPrice)}${if (item.isTaxIncluded) " (Base)" else ""}"
                                                },
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    color = if (isZeroQty) RubyUdhar else TextMuted,
                                                    fontWeight = FontWeight.Medium,
                                                    fontSize = 11.5.sp
                                                ),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            val returnQuota = if (documentMode == InvoiceViewModel.DocumentMode.SALES_RETURN) {
                                                viewModel.quotaForItem(item.title)
                                            } else null
                                            if (returnQuota != null) {
                                                Text(
                                                    text = "Billed: ${com.digitalchopda.shared.domain.model.formatQuantity(returnQuota.billedQuantity)} • Returned: ${com.digitalchopda.shared.domain.model.formatQuantity(returnQuota.alreadyReturnedQuantity)} • Max: ${com.digitalchopda.shared.domain.model.formatQuantity(returnQuota.remainingQuantity)}",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        color = if (returnQuota.alreadyReturnedQuantity > 0.0001) RubyUdhar else BrandPrimaryBlue,
                                                        fontWeight = FontWeight.SemiBold,
                                                        fontSize = 10.sp
                                                    ),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            if (item.discountValue > 0.01 || item.sku.isNotBlank()) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    if (item.discountValue > 0.01) {
                                                        Text(
                                                            text = "Disc: -${CurrencyFormatter.formatCurrencyExact(item.discountValue)}",
                                                            style = MaterialTheme.typography.labelSmall.copy(
                                                                color = EmeraldJama,
                                                                fontWeight = FontWeight.SemiBold,
                                                                fontSize = 10.sp
                                                            )
                                                        )
                                                    }
                                                    if (item.sku.isNotBlank()) {
                                                        Text(
                                                            text = "HSN: ${item.sku}",
                                                            style = MaterialTheme.typography.labelSmall.copy(
                                                                color = TextSubtle,
                                                                fontSize = 10.sp
                                                            )
                                                        )
                                                    }
                                                }
                                            }
                                            val partyPriceInfo = item.productId?.let { partyItemPrices[it] }
                                            val memPrice = partyPriceInfo?.lastPrice ?: partyPriceInfo?.customPrice
                                            if (memPrice != null && memPrice > 0.0 && kotlin.math.abs(item.baseUnitPrice - memPrice) >= 0.01 && !isReturnLockedRow) {
                                                Spacer(modifier = Modifier.height(3.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(com.digitalchopda.shared.core.designsystem.BentoAmberTint)
                                                        .clickable {
                                                            viewModel.updateLineItem(index, item.copy(unitPrice = memPrice, isTaxIncluded = false))
                                                            container.feedbackDriver.showToast("Applied last rate ${CurrencyFormatter.formatCurrencyExact(memPrice)}")
                                                        }
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text(
                                                        text = "Last: ${CurrencyFormatter.formatCurrencyExact(memPrice)}${partyPriceInfo?.lastDate?.let { " ($it)" } ?: ""} · Tap to apply",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            color = com.digitalchopda.shared.core.designsystem.BentoAmberInk,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 9.5.sp
                                                        )
                                                    )
                                                }
                                            }
                                        }

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            val itemMaxQty = if (documentMode == InvoiceViewModel.DocumentMode.SALES_RETURN) {
                                                viewModel.maxReturnableForTitle(item.title)?.coerceAtLeast(0.0) ?: 99999.0
                                            } else {
                                                99999.0
                                            }
                                            QuantityStepper(
                                                quantity = item.quantity,
                                                onQuantityChange = { newQty ->
                                                    viewModel.updateItemQuantity(index, newQty)
                                                },
                                                min = 0.0,
                                                max = itemMaxQty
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

                            // Term 5: Real-Time GST Anomaly Guard Banner
                            if (documentMode == InvoiceViewModel.DocumentMode.INVOICE || documentMode == InvoiceViewModel.DocumentMode.QUOTATION) {
                                val gstAnomalies = remember(activeCompany.gstin, activeCompany.stateCode, customerGstin, billingState, isInterstate, lineItems) {
                                    com.digitalchopda.shared.domain.gst.GstAnomalyGuard.evaluateInvoice(
                                        companyGstin = activeCompany.gstin,
                                        companyState = activeCompany.stateCode,
                                        partyGstin = customerGstin,
                                        partyState = billingState,
                                        taxMode = if (isInterstate) "igst" else "split",
                                        items = lineItems.map {
                                            com.digitalchopda.shared.domain.gst.GstGuardLineInput(
                                                name = it.title,
                                                gstRate = it.gstRatePercent,
                                                hsnCode = it.sku,
                                                unitPrice = it.baseUnitPrice
                                            )
                                        }
                                    )
                                }
                                if (gstAnomalies.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    com.digitalchopda.shared.domain.gst.GstAnomalyInlineBanner(anomalies = gstAnomalies)
                                }
                            }

                            val hideManualItemButtons = documentMode == InvoiceViewModel.DocumentMode.SALES_RETURN
                            if (!hideManualItemButtons) {
                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = BorderStrokeDark.copy(alpha = 0.7f), thickness = 0.8.dp)
                            Spacer(modifier = Modifier.height(8.dp))

                            // Compact add/scan/create bar below existing items
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1.2f)
                                        .height(38.dp)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(BrandPrimaryBlue)
                                        .bouncyClick { showAddItemDialog = true },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                                        Text("Catalog", maxLines = 1, softWrap = false, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 11.5.sp)
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(38.dp)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(MidnightCardSurface)
                                        .border(1.dp, com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueBorder, RoundedCornerShape(9.dp))
                                        .bouncyClick { showBarcodeScanner = true },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = BrandPrimaryBlue, modifier = Modifier.size(15.dp))
                                        Text("Scan", maxLines = 1, softWrap = false, color = com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk, fontWeight = FontWeight.SemiBold, fontSize = 11.5.sp)
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(38.dp)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(MidnightCardSurface)
                                        .border(1.dp, com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueBorder, RoundedCornerShape(9.dp))
                                        .bouncyClick { showDirectAddProductPrompt = true },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null, tint = BrandPrimaryBlue, modifier = Modifier.size(15.dp))
                                        Text("New item", maxLines = 1, softWrap = false, color = com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk, fontWeight = FontWeight.SemiBold, fontSize = 11.5.sp)
                                    }
                                }
                            }
                            }
                        }
                    }
                }
            }

            // 2. Compact Customer, Invoice Number & Expandable Details Card
            item {
                ChopdaCard(
                    cornerRadius = ChopdaLayoutTokens.CardRadius,
                    borderColor = ChopdaBorder,
                    backgroundColor = ChopdaSurface,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    // Row 1: Editable Document Number (left) | Interactive Date Picker (right)
                    val formattedDisplayDate = remember(invoiceDate) {
                        val ms = com.digitalchopda.shared.platformParseIsoMillis(invoiceDate)
                        if (ms > 0L) com.digitalchopda.shared.platformFormatDate(ms, "dd-MMM-yyyy") else invoiceDate.ifBlank {
                            com.digitalchopda.shared.util.DateTimeUtils.formatDashDate()
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (documentMode == InvoiceViewModel.DocumentMode.INVOICE && !isEditingExistingInvoice) {
                            Row(
                                modifier = Modifier
                                    .weight(1.25f)
                                    .height(54.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ChopdaSurfaceVariant)
                                    .border(1.dp, ChopdaBorder, RoundedCornerShape(12.dp))
                                    .clickable { showNumberingModal = true }
                                    .padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Receipt,
                                    contentDescription = null,
                                    tint = BrandPrimaryBlue,
                                    modifier = Modifier.size(16.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isManualInvoiceNumber) "Invoice No • Manual" else "Invoice No",
                                        fontSize = 9.5.sp,
                                        color = TextMuted,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = if (isManualInvoiceNumber) invoiceNumber.ifBlank { "Manual" } else "Auto / ${invoiceNumber.ifBlank { "Seq" }}",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = BrandPrimaryBlueInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = "Invoice numbering",
                                    tint = BrandPrimaryBlue,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        } else {
                            OutlinedTextField(
                                value = invoiceNumber,
                                onValueChange = { viewModel.setInvoiceNumber(it) },
                                label = {
                                    Text(
                                        text = when (documentMode) {
                                            InvoiceViewModel.DocumentMode.QUOTATION ->
                                                if (quotationDocType == "proforma") "PI No." else "Quote No."
                                            InvoiceViewModel.DocumentMode.PURCHASE -> "Purchase No."
                                            InvoiceViewModel.DocumentMode.SALES_RETURN -> "Credit Note No."
                                            else -> "Invoice No."
                                        },
                                        fontSize = 10.5.sp
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Receipt,
                                        contentDescription = null,
                                        tint = BrandPrimaryBlue,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.titleSmall.copy(
                                    color = DarkNavy,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                                ),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = ChopdaSurfaceVariant,
                                    unfocusedContainerColor = ChopdaSurfaceVariant,
                                    focusedBorderColor = BrandPrimaryBlue,
                                    unfocusedBorderColor = ChopdaBorder
                                ),
                                modifier = Modifier.weight(1.25f)
                            )
                        }

                        Row(
                            modifier = Modifier
                                .weight(0.95f)
                                .height(54.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(ElevatedSlate)
                                .border(1.dp, BorderStrokeDark, RoundedCornerShape(9.dp))
                                .clickable { showInvoiceDatePicker = true }
                                .padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = "Pick Date",
                                tint = BrandPrimaryBlue,
                                modifier = Modifier.size(15.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Date",
                                    fontSize = 9.5.sp,
                                    color = TextMuted,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                                Text(
                                    text = formattedDisplayDate,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = DarkNavy,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    if (activeCompany.multiGodownEnabled) {
                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(color = BorderStrokeDark, thickness = 0.8.dp)
                        Spacer(modifier = Modifier.height(8.dp))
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
                            onSelectGodown = { viewModel.setSelectedGodownId(it) }
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = ChopdaBorder, thickness = 0.8.dp)

                    // Walk-in vs New / Saved segmented toggle for Sales Invoices & Quotations
                    if ((documentMode == InvoiceViewModel.DocumentMode.INVOICE || documentMode == InvoiceViewModel.DocumentMode.QUOTATION) && !isEditPartyLocked) {
                        val isWalkInSelected = customerName.isBlank() || customerName.equals("Walk-in Customer", ignoreCase = true)
                        Spacer(modifier = Modifier.height(10.dp))
                        ChopdaSegmentedControl(
                            options = listOf(
                                ChopdaTabOption("walkin", "Walk-in"),
                                ChopdaTabOption("party", "New / Saved")
                            ),
                            selectedKey = if (isWalkInSelected) "walkin" else "party",
                            onSelect = { key ->
                                if (key == "walkin") {
                                    viewModel.setWalkInCustomer()
                                } else {
                                    partyDropdownExpanded = true
                                }
                            }
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    // Row 2: Compact Bill-To Party Selector + Edit / Custom
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (isEditPartyLocked) {
                                        container.feedbackDriver.showToast(
                                            "Cannot change customer on an invoice with received payments or Credit Notes.",
                                            isError = true
                                        )
                                    } else {
                                        partyDropdownExpanded = !partyDropdownExpanded
                                    }
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val isWalkIn = customerName.isBlank() || customerName.equals("Walk-in Customer", ignoreCase = true)
                            val (custAvatarBg, custAvatarText) = if (isWalkIn) {
                                BrandAccentSoft to BrandPrimaryBlue
                            } else {
                                getAvatarColors(customerName)
                            }
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(custAvatarBg),
                                contentAlignment = Alignment.Center
                            ) {
                                if (!isWalkIn) {
                                    Text(
                                        text = customerName.take(2).uppercase(),
                                        color = custAvatarText,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.PersonOutline,
                                        contentDescription = null,
                                        tint = BrandPrimaryBlue,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = documentMode.partyLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = TextSubtle,
                                        letterSpacing = 0.8.sp,
                                        fontSize = 9.5.sp
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = customerName.ifBlank {
                                            when (documentMode) {
                                                InvoiceViewModel.DocumentMode.PURCHASE -> "Choose Supplier / Vendor"
                                                else -> "Walk-in Customer"
                                            }
                                        },
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            color = DarkNavy,
                                            fontSize = 13.5.sp
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Icon(
                                        imageVector = if (partyDropdownExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                        contentDescription = "Choose party",
                                        tint = BrandPrimaryBlue,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                val partyMeta = buildString {
                                    if (customerPhone.isNotBlank()) append(customerPhone)
                                    if (customerGstin.isNotBlank()) {
                                        if (isNotEmpty()) append(" • ")
                                        append("GST: $customerGstin")
                                    }
                                }
                                if (partyMeta.isNotBlank()) {
                                    Text(
                                        text = partyMeta,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = TextMuted,
                                            fontSize = 10.5.sp
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            if (isEditPartyLocked) {
                                Text(
                                    text = "Locked",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = TextMuted,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.sp
                                    ),
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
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
                                .widthIn(min = 290.dp, max = 360.dp)
                                .heightIn(max = 420.dp)
                        ) {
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

                            if (documentMode != InvoiceViewModel.DocumentMode.PURCHASE) {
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
                            }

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
                                                text = "+ Add New Party",
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    color = BrandPrimaryBlue,
                                                    fontSize = 12.sp
                                                )
                                            )
                                            Text(
                                                text = "Create party, lookup GSTIN, or import contact",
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

                            val baseParties = if (documentMode == InvoiceViewModel.DocumentMode.PURCHASE) {
                                existingCustomers.filter { cust ->
                                    cust.partyType.equals("supplier", ignoreCase = true) ||
                                        cust.partyType.equals("both", ignoreCase = true)
                                }.sortedBy { cust ->
                                    if (cust.partyType.equals("supplier", ignoreCase = true)) 0 else 1
                                }
                            } else {
                                existingCustomers.filter { cust ->
                                    !cust.partyType.equals("supplier", ignoreCase = true)
                                }
                            }
                            val filteredParties = if (partySearchQuery.isBlank()) {
                                baseParties.take(40)
                            } else {
                                val localMatches = baseParties.filter {
                                    it.name.contains(partySearchQuery, ignoreCase = true) ||
                                        it.phone.contains(partySearchQuery) ||
                                        it.gstin.contains(partySearchQuery, ignoreCase = true)
                                }
                                val remoteFiltered = remoteSearchedParties.filter { cust ->
                                    if (documentMode == InvoiceViewModel.DocumentMode.PURCHASE) {
                                        cust.partyType.equals("supplier", ignoreCase = true) ||
                                            cust.partyType.equals("both", ignoreCase = true)
                                    } else {
                                        !cust.partyType.equals("supplier", ignoreCase = true)
                                    }
                                }
                                (localMatches + remoteFiltered)
                                    .distinctBy { it.serverContactId ?: "${it.name.lowercase()}|${it.phone}" }
                                    .take(40)
                            }

                            if (filteredParties.isEmpty()) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "No parties found matching \"$partySearchQuery\"",
                                            style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 12.sp)
                                        )
                                    },
                                    enabled = false,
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
                                                                color = if (isSelected) BrandPrimaryBlue else TextWhite,
                                                                fontSize = 13.sp
                                                            ),
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                            modifier = Modifier.weight(1f, fill = false)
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
                                                                maxLines = 1,
                                                                softWrap = false,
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
                                                                                        tint = BrandPrimaryBlue,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        },
                                        onClick = {
                                            partyDropdownExpanded = false
                                            partySearchQuery = ""
                                            if (cust.id > 0L) {
                                                viewModel.setCustomer(cust.name, cust.phone, cust.gstin, cust.state, cust.id)
                                            } else {
                                                scope.launch {
                                                    val cached = customerRepository.ensureCustomerCachedInRoom(activeCompany.id, cust)
                                                    viewModel.setCustomer(cached.name, cached.phone, cached.gstin, cached.state, cached.id)
                                                }
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Polymorphic Purchase / Sales Return metadata inside Card 2
                    if (documentMode == InvoiceViewModel.DocumentMode.PURCHASE) {
                        HorizontalDivider(color = BorderStrokeDark.copy(alpha = 0.7f), thickness = 0.8.dp)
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
                        HorizontalDivider(color = BorderStrokeDark.copy(alpha = 0.7f), thickness = 0.8.dp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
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
                                    val hasSelectedReturnCustomer = customerName.isNotBlank() &&
                                        !customerName.equals("Walk-in Customer", ignoreCase = true)
                                    if (!hasSelectedReturnCustomer && customerPhone.isBlank()) {
                                        DropdownMenuItem(
                                            text = { Text("Select a customer first", color = TextMuted, fontSize = 12.sp) },
                                            onClick = { showPastInvoicesDropdown = false }
                                        )
                                    } else if (filteredReturnInvoices.isEmpty()) {
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = "No invoices found for ${customerName.ifBlank { customerPhone }}",
                                                    color = TextMuted,
                                                    fontSize = 12.sp
                                                )
                                            },
                                            onClick = { showPastInvoicesDropdown = false }
                                        )
                                    } else {
                                        if (originalInvoiceNumber.isNotBlank()) {
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = "Clear Linked Invoice",
                                                        color = BrandPrimaryBlue,
                                                        fontWeight = FontWeight.SemiBold,
                                                        fontSize = 12.sp
                                                    )
                                                },
                                                onClick = {
                                                    viewModel.clearLinkedInvoiceForReturn()
                                                    showPastInvoicesDropdown = false
                                                }
                                            )
                                            HorizontalDivider(color = BorderStrokeDark, thickness = 0.7.dp)
                                        }
                                        filteredReturnInvoices.forEach { inv ->
                                            DropdownMenuItem(
                                                text = {
                                                    Column {
                                                        Text(
                                                            text = "${inv.invoiceNumber} • ₹${com.digitalchopda.shared.platformFormatDecimal(inv.grandTotal, 2)}",
                                                            color = TextWhite,
                                                            fontWeight = FontWeight.SemiBold,
                                                            fontSize = 12.sp
                                                        )
                                                        val invMs = com.digitalchopda.shared.util.DateTimeUtils.parseIsoDateToMillis(inv.invoiceDate?.take(10))
                                                        val formattedDate = com.digitalchopda.shared.util.DateTimeUtils.formatDate(if (invMs > 0L) invMs else inv.createdAt)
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

                    // Row 3 (Inline inside Card 2): Web-Parity Billing & Shipping Details Accordion
                    if (documentMode == InvoiceViewModel.DocumentMode.INVOICE || documentMode == InvoiceViewModel.DocumentMode.QUOTATION) {
                        HorizontalDivider(color = BorderStrokeDark, thickness = 0.8.dp)
                        BillToShipToPanel(
                            expanded = showBillShipPanel,
                            onToggleExpanded = { showBillShipPanel = !showBillShipPanel },
                            partyId = selectedPartyId,
                            partyName = customerName,
                            partyPhone = customerPhone,
                            billingAddressId = billingAddressId,
                            billingName = billingName,
                            billingPhone = billingPhone,
                            billingAddress = billingAddress,
                            billingCity = billingCity,
                            billingState = billingState,
                            billingPincode = billingPincode,
                            billingGstin = customerGstin,
                            shippingAddressId = shippingAddressId,
                            shippingName = shippingName,
                            shippingPhone = shippingPhone,
                            shippingAddress = shippingAddress,
                            shippingCity = shippingCity,
                            shippingState = shippingState,
                            shippingPincode = shippingPincode,
                            shippingGstin = shippingGstin,
                            shippingLegalName = shippingLegalName,
                            savedAddresses = partyAddresses,
                            isLoadingAddresses = isLoadingPartyAddresses,
                            onCopyBillingToShipping = { viewModel.copyBillingToShipping() },
                            onSelectSavedAddress = { role, addr -> viewModel.applySavedAddressToRole(role, addr) },
                            onApplyOrSaveAddress = { role, att, ph, addr, cty, st, pin, gst, lgl, lbl, addrType, editId, saveBook, onDone ->
                                viewModel.applyOrSaveAddress(
                                    role = role,
                                    attentionName = att,
                                    phone = ph,
                                    address = addr,
                                    city = cty,
                                    state = st,
                                    pincode = pin,
                                    gstin = gst,
                                    legalName = lgl,
                                    label = lbl,
                                    addressType = addrType,
                                    editingAddrId = editId,
                                    saveToPartyBook = saveBook,
                                    onComplete = { err ->
                                        onDone(err)
                                    }
                                )
                            }
                        )
                    }
                }
            }

            // 5. Dedicated Full-Width Billing Summary Card
            item {
                ChopdaCard(
                    cornerRadius = ChopdaLayoutTokens.CardRadius,
                    borderColor = ChopdaBorder,
                    backgroundColor = ChopdaSurface,
                    contentPadding = PaddingValues(12.dp)
                ) {
                    val isQuoteOrInvoice = documentMode == InvoiceViewModel.DocumentMode.INVOICE || documentMode == InvoiceViewModel.DocumentMode.QUOTATION
                    val isQuoteMode = documentMode == InvoiceViewModel.DocumentMode.QUOTATION
                    val isEntityEditorVisible = showEntityDiscountEditor || discountState.discountType == "entity_level"

                    // Heading + Add Discount trigger
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = when (documentMode) {
                                InvoiceViewModel.DocumentMode.QUOTATION -> "Quotation summary"
                                InvoiceViewModel.DocumentMode.SALES_RETURN -> "Credit note summary"
                                InvoiceViewModel.DocumentMode.PURCHASE -> "Purchase summary"
                                else -> "Billing summary"
                            },
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = DarkNavy,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        )
                        if (isQuoteOrInvoice && !isEntityEditorVisible) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable {
                                        showEntityDiscountEditor = true
                                        viewModel.updateInvoiceDiscount(discountType = "entity_level")
                                    }
                                    .padding(horizontal = 4.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    tint = BrandPrimaryBlue,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (isQuoteMode) "Quote discount" else "Add discount",
                                    color = BrandPrimaryBlue,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.5.sp,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    val showPreTaxDisc = taxCalc.discountType == "entity_level" && taxCalc.orderDiscountAmount > 0.01 && taxCalc.isDiscountBeforeTax
                    val showPostTaxDisc = taxCalc.discountType == "entity_level" && taxCalc.orderDiscountAmount > 0.01 && !taxCalc.isDiscountBeforeTax
                    val displaySubtotal = if (showPreTaxDisc) taxCalc.itemsSubtotal else taxCalc.subtotal
                    val taxLabel = when (documentMode) {
                        InvoiceViewModel.DocumentMode.PURCHASE -> "ITC (Inward GST)"
                        InvoiceViewModel.DocumentMode.SALES_RETURN -> "Reversed GST"
                        else -> if (isInterstate) "IGST" else "CGST + SGST"
                    }

                    if (!showPreTaxDisc && !showPostTaxDisc && taxCalc.itemDiscountsTotal <= 0.01) {
                        // Crisp 2-column horizontal strip matching reference layout
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Subtotal", color = TextMuted, fontSize = 11.5.sp, fontWeight = FontWeight.Medium)
                                Text(
                                    text = CurrencyFormatter.formatCurrencyExact(displaySubtotal),
                                    color = DarkNavy,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                )
                            }
                            Row(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(taxLabel, color = TextMuted, fontSize = 11.5.sp, fontWeight = FontWeight.Medium)
                                Text(
                                    text = CurrencyFormatter.formatCurrencyExact(taxCalc.totalTax),
                                    color = DarkNavy,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(if (showPreTaxDisc) "Items Subtotal" else "Subtotal", color = TextMuted, fontSize = 12.sp)
                                Text(CurrencyFormatter.formatCurrencyExact(displaySubtotal), color = DarkNavy, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            }
                            if (taxCalc.itemDiscountsTotal > 0.01) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Item Discounts", color = EmeraldJama, fontSize = 12.sp)
                                    Text("-${CurrencyFormatter.formatCurrencyExact(taxCalc.itemDiscountsTotal)}", color = EmeraldJama, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                }
                            }
                            if (showPreTaxDisc) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Discount", color = EmeraldJama, fontSize = 12.sp)
                                    Text("-${CurrencyFormatter.formatCurrencyExact(taxCalc.orderDiscountAmount)}", color = EmeraldJama, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(taxLabel, color = TextMuted, fontSize = 12.sp)
                                Text(CurrencyFormatter.formatCurrencyExact(taxCalc.totalTax), color = DarkNavy, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            }
                            if (showPostTaxDisc) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Discount (After Tax)", color = EmeraldJama, fontSize = 12.sp)
                                    Text("-${CurrencyFormatter.formatCurrencyExact(taxCalc.orderDiscountAmount)}", color = EmeraldJama, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    if (isQuoteOrInvoice && isEntityEditorVisible) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(BrandAccentSoft)
                                .border(1.dp, com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueBorder, RoundedCornerShape(10.dp))
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isQuoteMode) "Quote Discount" else "Invoice Discount",
                                    color = DarkNavy,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp
                                )
                                Text(
                                    text = "Remove",
                                    color = RubyUdhar,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp,
                                    modifier = Modifier
                                        .clickable {
                                            showEntityDiscountEditor = false
                                            viewModel.clearInvoiceDiscount()
                                        }
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(MidnightCardSurface)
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
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(sym, color = if (active) Color.White else TextMuted, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                        }
                                    }
                                }
                                BasicTextField(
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
                                        fontSize = 12.sp
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(MidnightCardSurface)
                                        .border(1.dp, BorderStrokeDark, RoundedCornerShape(6.dp))
                                        .padding(horizontal = 8.dp, vertical = 7.dp),
                                    decorationBox = { inner ->
                                        if (discountState.discountValueText.isEmpty()) {
                                            Text("0", color = TextSubtle, fontSize = 12.sp)
                                        }
                                        inner()
                                    }
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf("Before Tax" to true, "After Tax" to false).forEach { (lbl, bef) ->
                                    val active = discountState.isBeforeTax == bef
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (active) MidnightCardSurface else Color.Transparent)
                                            .border(1.dp, if (active) BrandPrimaryBlue else BorderStrokeDark, RoundedCornerShape(6.dp))
                                            .clickable {
                                                viewModel.updateInvoiceDiscount(
                                                    discountType = "entity_level",
                                                    isBeforeTax = bef
                                                )
                                            }
                                            .padding(vertical = 5.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(lbl, color = if (active) BrandPrimaryBlue else TextMuted, fontWeight = FontWeight.SemiBold, fontSize = 10.5.sp)
                                    }
                                }
                            }
                        }
                    }

                    if (kotlin.math.abs(effectiveRoundOff) > 0.001) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (customRoundOffText.isNotBlank()) "Adjustment / Round-off" else "Round-Off",
                                color = TextSubtle,
                                fontSize = 11.5.sp
                            )
                            Text(
                                text = CurrencyFormatter.formatCurrencyExact(effectiveRoundOff),
                                color = TextSubtle,
                                fontSize = 11.5.sp,
                                style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = ChopdaSurfaceVariant
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val grandTotalLabel = when (documentMode) {
                                InvoiceViewModel.DocumentMode.PURCHASE -> "Total inward amount"
                                InvoiceViewModel.DocumentMode.SALES_RETURN -> "Total refund amount"
                                InvoiceViewModel.DocumentMode.QUOTATION -> "Estimated total"
                                else -> "Grand Total"
                            }
                            val grandTotalColor = if (documentMode == InvoiceViewModel.DocumentMode.SALES_RETURN) RubyUdhar else TextPrimary
                            Text(
                                text = grandTotalLabel,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    fontSize = 14.sp
                                )
                            )
                            Text(
                                text = CurrencyFormatter.formatCurrencyExact(effectiveGrandTotal),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = grandTotalColor,
                                    fontSize = 18.sp,
                                    fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                                ),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    if (documentMode == InvoiceViewModel.DocumentMode.INVOICE &&
                        !isEditingExistingInvoice &&
                        availableCreditsForParty > 0.01 &&
                        selectedStatus == InvoiceStatus.PARTIAL
                    ) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(BrandAccentSoft)
                                .clickable { viewModel.setApplyAvailableCredits(!applyAvailableCredits) }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Use available credit (${CurrencyFormatter.formatINR(availableCreditsForParty)})",
                                color = BrandPrimaryBlue,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                modifier = Modifier.weight(1f)
                            )
                            androidx.compose.material3.Checkbox(
                                checked = applyAvailableCredits,
                                onCheckedChange = { viewModel.setApplyAvailableCredits(it) },
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    if (!editValidationError.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(RubyUdharBg)
                                .border(1.dp, RubyUdhar.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = null,
                                tint = RubyUdhar,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = editValidationError!!,
                                color = RubyUdhar,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp
                            )
                        }
                    }
                }
            }

            // 4. Dedicated Full-Width Payment Card (Hidden paid/partial/unpaid selector on Invoice Edit — keeps old payments intact)
            if (documentMode == InvoiceViewModel.DocumentMode.INVOICE || documentMode == InvoiceViewModel.DocumentMode.PURCHASE) {
                item {
                    ChopdaCard(
                        cornerRadius = ChopdaLayoutTokens.CardRadius,
                        borderColor = ChopdaBorder,
                        backgroundColor = ChopdaSurface,
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CreditCard,
                                contentDescription = null,
                                tint = BrandPrimaryBlue,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (documentMode == InvoiceViewModel.DocumentMode.PURCHASE) "Supplier payment" else "Payment & Extra Details",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = DarkNavy,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        if ((isEditingExistingInvoice && documentMode == InvoiceViewModel.DocumentMode.INVOICE) ||
                            (isEditingExistingPurchase && documentMode == InvoiceViewModel.DocumentMode.PURCHASE)
                        ) {
                            val newBalanceDue = (taxCalc.grandTotal - existingPaidAmount).coerceAtLeast(0.0)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(ElevatedSlate)
                                    .border(1.dp, BorderStrokeDark, RoundedCornerShape(10.dp))
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Already Paid (Preserved)", fontSize = 12.sp, color = TextMuted, fontWeight = FontWeight.Medium)
                                    Text(
                                        text = CurrencyFormatter.formatCurrencyExact(existingPaidAmount),
                                        fontSize = 12.5.sp,
                                        color = EmeraldJama,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                if (existingCreditedAmount > 0.01) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Applied Credit Notes", fontSize = 12.sp, color = TextMuted, fontWeight = FontWeight.Medium)
                                        Text(
                                            text = CurrencyFormatter.formatCurrencyExact(existingCreditedAmount),
                                            fontSize = 12.sp,
                                            color = BrandPrimaryBlue,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("New Changes Balance (Unpaid)", fontSize = 12.sp, color = DarkNavy, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        text = CurrencyFormatter.formatCurrencyExact(newBalanceDue),
                                        fontSize = 12.5.sp,
                                        color = if (newBalanceDue > 0.01) RubyUdhar else EmeraldJama,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        } else {
                            // Top 2-col row: Discount (% | ₹) + Adjustment (₹ mapped to round_off)
                            if (documentMode == InvoiceViewModel.DocumentMode.INVOICE) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    // Discount (% | ₹)
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = if (discountState.discountMode == "amount") "Discount ₹" else "Discount %",
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = TextMuted
                                            )
                                            Row(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(7.dp))
                                                    .background(ChopdaSurfaceVariant)
                                                    .border(1.dp, ChopdaBorder, RoundedCornerShape(7.dp))
                                                    .padding(2.dp),
                                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                listOf("%" to "percent", "₹" to "amount").forEach { (sym, mode) ->
                                                    val active = discountState.discountMode == mode
                                                    Box(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(5.dp))
                                                            .background(if (active) BrandPrimaryBlue else Color.Transparent)
                                                            .clickable {
                                                                viewModel.updateInvoiceDiscount(
                                                                    discountType = if (discountState.discountValueText.isNotBlank()) "entity_level" else discountState.discountType,
                                                                    discountMode = mode
                                                                )
                                                            }
                                                            .padding(horizontal = 7.dp, vertical = 2.dp)
                                                    ) {
                                                        Text(sym, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = if (active) Color.White else TextMuted)
                                                    }
                                                }
                                            }
                                        }
                                        BasicTextField(
                                            value = discountState.discountValueText,
                                            onValueChange = { txt ->
                                                val clean = txt.filter { ch -> ch.isDigit() || ch == '.' }
                                                viewModel.updateInvoiceDiscount(
                                                    discountType = if ((clean.toDoubleOrNull() ?: 0.0) > 0.0) "entity_level" else "none",
                                                    discountValueText = clean
                                                )
                                            },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            textStyle = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary, fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(ChopdaSurfaceVariant)
                                                .border(1.dp, ChopdaBorder, RoundedCornerShape(10.dp))
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            decorationBox = { inner ->
                                                if (discountState.discountValueText.isEmpty()) Text("0", fontSize = 14.sp, color = TextSubtle)
                                                inner()
                                            }
                                        )
                                    }

                                    // Adjustment / Round-off (₹)
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Adjustment (₹)",
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = TextMuted
                                            )
                                            if (customRoundOffText.isNotBlank()) {
                                                Text(
                                                    text = "Auto",
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = BrandPrimaryBlueInk,
                                                    modifier = Modifier
                                                        .clip(CircleShape)
                                                        .background(BrandAccentSoft)
                                                        .clickable { viewModel.clearCustomRoundOff() }
                                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        BasicTextField(
                                            value = customRoundOffText,
                                            onValueChange = { viewModel.setCustomRoundOffText(it) },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            textStyle = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary, fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(ChopdaSurfaceVariant)
                                                .border(1.dp, ChopdaBorder, RoundedCornerShape(10.dp))
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            decorationBox = { inner ->
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text("₹", fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = TextSubtle)
                                                    Spacer(modifier = Modifier.width(3.dp))
                                                    Box(modifier = Modifier.weight(1f)) {
                                                        if (customRoundOffText.isEmpty()) Text("0", fontSize = 14.sp, color = TextSubtle)
                                                        inner()
                                                    }
                                                }
                                            }
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                            }

                            // Amount Received input + Mark as fully paid checkbox (hidden when Split active)
                            if (!splitPaymentEnabled) {
                                val displayedPaid = when (selectedStatus) {
                                    InvoiceStatus.PAID -> if (effectiveGrandTotal > 0.0) com.digitalchopda.shared.platformFormatDecimal(effectiveGrandTotal, 2).removeSuffix(".00") else "0"
                                    InvoiceStatus.UNPAID -> "0"
                                    InvoiceStatus.PARTIAL -> paidAmount
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = "Amount Received",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextMuted
                                    )
                                    BasicTextField(
                                        value = displayedPaid,
                                        onValueChange = { txt ->
                                            val clean = txt.filter { ch -> ch.isDigit() || ch == '.' }
                                            val num = clean.toDoubleOrNull() ?: 0.0
                                            when {
                                                num <= 0.0 -> {
                                                    viewModel.setPaidAmount("")
                                                    viewModel.setStatus(InvoiceStatus.UNPAID)
                                                }
                                                effectiveGrandTotal > 0.0 && num >= effectiveGrandTotal - 0.01 -> {
                                                    viewModel.setPaidAmount(clean)
                                                    viewModel.setStatus(InvoiceStatus.PAID)
                                                }
                                                else -> {
                                                    viewModel.setPaidAmount(clean)
                                                    viewModel.setStatus(InvoiceStatus.PARTIAL)
                                                }
                                            }
                                        },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        textStyle = TextStyle(fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = TextPrimary, fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(ChopdaSurfaceVariant)
                                            .border(1.dp, ChopdaBorder, RoundedCornerShape(10.dp))
                                            .padding(horizontal = 12.dp, vertical = 11.dp),
                                        decorationBox = { inner ->
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text("₹", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextSubtle)
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Box(modifier = Modifier.weight(1f)) {
                                                    if (displayedPaid.isEmpty()) Text("0", fontSize = 14.sp, color = TextSubtle)
                                                    inner()
                                                }
                                            }
                                        }
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 42.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable {
                                                viewModel.markAsFullyPaid(selectedStatus != InvoiceStatus.PAID)
                                            }
                                            .padding(horizontal = 4.dp),
                                        horizontalArrangement = Arrangement.End,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Checkbox(
                                            checked = selectedStatus == InvoiceStatus.PAID,
                                            onCheckedChange = null,
                                            colors = CheckboxDefaults.colors(checkedColor = BrandPrimaryBlue),
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Mark as fully paid",
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = TextPrimary
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                // Horizontal Payment Method Pills (Zero "cheque" on POST /orders!)
                                Text(
                                    text = "Payment Method",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextMuted
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    listOf(
                                        "cash" to "Cash",
                                        "upi" to "UPI",
                                        "card" to "Card",
                                        "bank_transfer" to "Bank Transfer",
                                        "net" to "Net"
                                    ).forEach { (tag, label) ->
                                        val isSelected = paymentMethodTag == tag
                                        Box(
                                            modifier = Modifier
                                                .height(36.dp)
                                                .clip(CircleShape)
                                                .background(if (isSelected) BrandPrimaryBlue else ChopdaSurface)
                                                .border(
                                                    width = if (isSelected) 1.dp else 1.dp,
                                                    color = if (isSelected) BrandPrimaryBlue else ChopdaBorder,
                                                    shape = CircleShape
                                                )
                                                .clickable { viewModel.selectPaymentPill(tag) }
                                                .padding(horizontal = 16.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = label,
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (isSelected) Color.White else TextPrimary,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                    if (paymentMethodTag == "upi" && selectedStatus != InvoiceStatus.UNPAID) {
                                        Box(
                                            modifier = Modifier
                                                .height(36.dp)
                                                .clip(CircleShape)
                                                .background(BrandAccentSoft)
                                                .border(1.dp, BrandPrimaryBlueBorder, CircleShape)
                                                .clickable { showUpiQrDialog = true }
                                                .padding(horizontal = 12.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("QR", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = BrandPrimaryBlueInk)
                                        }
                                    }
                                }
                            }

                            // + Split Payment Collapsible Editor (Invoice mode only; sends row 0 on POST /orders + follow-up recordPayment!)
                            if (documentMode == InvoiceViewModel.DocumentMode.INVOICE) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = if (splitPaymentEnabled) "− Remove split payment" else "+ Split payment",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BrandPrimaryBlueInk,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { viewModel.setSplitPaymentEnabled(!splitPaymentEnabled) }
                                        .padding(vertical = 4.dp, horizontal = 2.dp)
                                )
                                AnimatedVisibility(
                                    visible = splitPaymentEnabled,
                                    enter = expandVertically() + fadeIn(),
                                    exit = shrinkVertically() + fadeOut()
                                ) {
                                    val splitSum = splitRows.sumOf { it.parsedAmount }
                                    val diff = effectiveGrandTotal - splitSum
                                    val isBalanced = kotlin.math.abs(diff) <= 0.01 && effectiveGrandTotal > 0.0
                                    Surface(
                                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                                        shape = RoundedCornerShape(14.dp),
                                        color = ChopdaSurfaceVariant,
                                        border = BorderStroke(1.dp, ChopdaBorder)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            splitRows.forEach { row ->
                                                var rowMenuOpen by remember(row.id) { mutableStateOf(false) }
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Box(modifier = Modifier.weight(0.45f)) {
                                                        Row(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .height(40.dp)
                                                                .clip(RoundedCornerShape(10.dp))
                                                                .background(ChopdaSurface)
                                                                .border(1.dp, ChopdaBorder, RoundedCornerShape(10.dp))
                                                                .clickable { rowMenuOpen = true }
                                                                .padding(horizontal = 10.dp),
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Text(row.displayLabel, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary, maxLines = 1)
                                                            Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = TextMuted, modifier = Modifier.size(16.dp))
                                                        }
                                                        DropdownMenu(
                                                            expanded = rowMenuOpen,
                                                            onDismissRequest = { rowMenuOpen = false }
                                                        ) {
                                                            listOf("cash" to "Cash", "upi" to "UPI", "card" to "Card", "bank_transfer" to "Bank Transfer").forEach { (k, lbl) ->
                                                                DropdownMenuItem(
                                                                    text = { Text(lbl, fontSize = 12.5.sp) },
                                                                    onClick = {
                                                                        viewModel.updateSplitRow(row.id, method = k)
                                                                        rowMenuOpen = false
                                                                    }
                                                                )
                                                            }
                                                        }
                                                    }
                                                    BasicTextField(
                                                        value = row.amountText,
                                                        onValueChange = { viewModel.updateSplitRow(row.id, amountText = it) },
                                                        singleLine = true,
                                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                                        textStyle = TextStyle(fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = TextPrimary, fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS),
                                                        modifier = Modifier
                                                            .weight(0.55f)
                                                            .height(40.dp)
                                                            .clip(RoundedCornerShape(10.dp))
                                                            .background(ChopdaSurface)
                                                            .border(1.dp, ChopdaBorder, RoundedCornerShape(10.dp))
                                                            .padding(horizontal = 10.dp, vertical = 10.dp),
                                                        decorationBox = { inner ->
                                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                                Text("₹", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = TextSubtle)
                                                                Spacer(modifier = Modifier.width(3.dp))
                                                                Box(modifier = Modifier.weight(1f)) {
                                                                    if (row.amountText.isEmpty()) Text("0", fontSize = 13.sp, color = TextSubtle)
                                                                    inner()
                                                                }
                                                            }
                                                        }
                                                    )
                                                    Box(
                                                        modifier = Modifier
                                                            .size(32.dp)
                                                            .clip(CircleShape)
                                                            .clickable { viewModel.removeSplitRow(row.id) },
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(Icons.Default.Close, contentDescription = "Remove split", tint = TextMuted, modifier = Modifier.size(16.dp))
                                                    }
                                                }
                                            }
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "+ Add mode",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = BrandPrimaryBlueInk,
                                                    modifier = Modifier
                                                        .clip(CircleShape)
                                                        .clickable { viewModel.addSplitRow() }
                                                        .padding(horizontal = 6.dp, vertical = 3.dp)
                                                )
                                                ChopdaPillBadge(
                                                    text = if (isBalanced) "Balanced ✓" else "Remaining: ${CurrencyFormatter.formatCurrencyExact(diff)}",
                                                    containerColor = if (isBalanced) BentoEmeraldTint else BentoAmberTint,
                                                    contentColor = if (isBalanced) BentoEmeraldInk else WarningAmberInk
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

            // 5b. Collapsible Invoice Date & Payment Terms Accordion
            item {
                ChopdaCard(
                    cornerRadius = ChopdaLayoutTokens.CardRadius,
                    borderColor = ChopdaBorder,
                    backgroundColor = ChopdaSurface,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    val termsSubtitle = buildString {
                        append(invoiceDate.ifBlank { "Today" })
                        append(" | ")
                        append(if (dueDate.isNotBlank()) "Due $dueDate" else "Due on Receipt")
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showDateTermsAccordion = !showDateTermsAccordion },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = null,
                            tint = BrandPrimaryBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Invoice Date & Payment Terms",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                            Text(
                                text = termsSubtitle,
                                fontSize = 11.5.sp,
                                color = TextSubtle,
                                style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                            )
                        }
                        Icon(
                            imageVector = if (showDateTermsAccordion) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    AnimatedVisibility(
                        visible = showDateTermsAccordion,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column(
                            modifier = Modifier.padding(top = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            HorizontalDivider(color = ChopdaBorder, thickness = 0.7.dp)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(0 to "Receipt", 7 to "Net 7d", 15 to "Net 15d", 30 to "Net 30d").forEach { (days, label) ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(CircleShape)
                                            .background(ChopdaSurfaceVariant)
                                            .border(1.dp, ChopdaBorder, CircleShape)
                                            .clickable {
                                                if (days == 0) {
                                                    viewModel.setDueDate("")
                                                } else {
                                                    val baseMs = com.digitalchopda.shared.platformParseIsoMillis(invoiceDate)
                                                        .takeIf { it > 0L } ?: com.digitalchopda.shared.currentEpochMillis()
                                                    val dueMs = baseMs + days * 86_400_000L
                                                    viewModel.setDueDate(com.digitalchopda.shared.platformFormatDate(dueMs, "yyyy-MM-dd"))
                                                }
                                            }
                                            .padding(vertical = 7.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = TextPrimary,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                            OutlinedTextField(
                                value = dueDate,
                                onValueChange = { viewModel.setDueDate(it) },
                                label = { Text("Due Date (YYYY-MM-DD)", fontSize = 11.5.sp) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            )
                            OutlinedTextField(
                                value = orderRef,
                                onValueChange = { viewModel.setOrderRef(it) },
                                label = { Text("PO / Order Reference (Optional)", fontSize = 11.5.sp) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            )
                        }
                    }
                }
            }

            // 6. Collapsible Terms & Declarations Accordion Row
            item {
                ChopdaCard(
                    cornerRadius = ChopdaLayoutTokens.CardRadius,
                    borderColor = ChopdaBorder,
                    backgroundColor = ChopdaSurface,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    val isNotesOpen = showNotesEditor || remarks.isNotBlank()
                    val notesHint = when (documentMode) {
                        InvoiceViewModel.DocumentMode.PURCHASE -> "Add notes / remarks for inward purchase"
                        InvoiceViewModel.DocumentMode.SALES_RETURN -> "Add notes / return inspection remarks"
                        InvoiceViewModel.DocumentMode.QUOTATION -> "Add quotation terms & validity notes"
                        else -> "Terms & Declarations"
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showNotesEditor = !showNotesEditor },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (remarks.isNotBlank() && !showNotesEditor) remarks else notesHint,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = if (remarks.isNotBlank()) DarkNavy else TextMuted,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = if (isNotesOpen) Icons.Default.KeyboardArrowUp else Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = BrandPrimaryBlue,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    if (isNotesOpen) {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = remarks,
                            onValueChange = { viewModel.setRemarks(it) },
                            placeholder = {
                                Text(notesHint, color = TextMuted, fontSize = 12.sp)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, color = DarkNavy),
                            shape = RoundedCornerShape(9.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = ElevatedSlate,
                                unfocusedContainerColor = ElevatedSlate,
                                focusedBorderColor = BrandPrimaryBlue,
                                unfocusedBorderColor = BorderStrokeDark
                            ),
                            maxLines = 3
                        )
                    }
                }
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

    if (showAddItemDialog && documentMode != InvoiceViewModel.DocumentMode.SALES_RETURN) {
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
    if (editIdx != null && editIdx in lineItems.indices && documentMode != InvoiceViewModel.DocumentMode.SALES_RETURN) {
        val editingItem = lineItems[editIdx]
        val maxEditableQty = if (documentMode == InvoiceViewModel.DocumentMode.SALES_RETURN) {
            viewModel.maxReturnableForTitle(editingItem.title)
        } else null
        AddLineItemDialog(
            stockItems = stockItems,
            catalogProducts = catalogProducts,
            companyId = activeCompany.id,
            initialItem = editingItem,
            isPurchaseMode = documentMode == InvoiceViewModel.DocumentMode.PURCHASE,
            maxQuantity = maxEditableQty,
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
            }
        )
    }

    if (showDirectAddProductPrompt && documentMode != InvoiceViewModel.DocumentMode.SALES_RETURN) {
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
                            productId = newProd.serverProductId?.takeIf { it > 0L },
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
        val qrAmount = if (selectedStatus == InvoiceStatus.PARTIAL) {
            paidAmount.toDoubleOrNull()?.takeIf { it > 0.0 } ?: taxCalc.grandTotal
        } else {
            taxCalc.grandTotal
        }
        UpiQrDialog(
            upiVpa = activeCompany.upiVpa,
            firmName = activeCompany.firmName,
            amount = qrAmount,
            invoiceNumber = invoiceNumber,
            onDismiss = { showUpiQrDialog = false },
            onPaymentConfirmed = {
                if (selectedStatus != InvoiceStatus.PARTIAL) {
                    viewModel.setStatus(InvoiceStatus.PAID)
                }
                viewModel.setPaymentMode(PaymentMode.UPI)
                showUpiQrDialog = false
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

                val resolveSuccessPdf: suspend (BillSuccessData) -> String? = { currentBill ->
                    val existing = currentBill.pdfPath?.takeIf { it.isNotBlank() }
                    if (existing != null) {
                        existing
                    } else {
                        try {
                            val company = activeCompany ?: billingRepository.getActiveCompany()
                            val genPath = if (company != null) {
                                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                                    when (currentBill.docType) {
                                        "purchase" -> {
                                            val pur = purchaseRepository?.getPurchaseById(currentBill.invoiceId)
                                            if (pur != null) {
                                                val cleanNum = com.digitalchopda.shared.core.document.PdfCacheUtils.sanitizeFilename(pur.purchaseNumber)
                                                val srvId = pur.serverPurchaseId?.takeIf { it > 0L } ?: currentBill.serverOrderId?.takeIf { it > 0L }
                                                val backendPdf = if (srvId != null) {
                                                    purchaseRepository.downloadPurchasePdf(srvId, "Purchase_${cleanNum}.pdf")
                                                } else null
                                                backendPdf ?: resolvedPdfStorage.generateOfflinePurchasePdf(
                                                    company = company,
                                                    purchase = pur,
                                                    supplierName = currentBill.customerName,
                                                    supplierPhone = currentBill.customerPhone
                                                )
                                            } else null
                                        }
                                        "quotation" -> {
                                            val q = quotationRepository?.getQuotationById(currentBill.invoiceId)
                                            if (q != null) {
                                                val cleanNum = com.digitalchopda.shared.core.document.PdfCacheUtils.sanitizeFilename(q.quotationNumber)
                                                val backendPdf = q.serverQuotationId?.takeIf { srvId -> srvId > 0L }?.let { srvId ->
                                                    billingRepository.downloadBackendQuotationPdf(
                                                        quotationId = srvId,
                                                        filename = "Quotation_$cleanNum.pdf"
                                                    )
                                                }
                                                backendPdf ?: resolvedPdfStorage.generateOfflineQuotationPdf(
                                                    company = company,
                                                    quotation = q,
                                                    items = com.digitalchopda.shared.core.document.DocumentItemParser.parseLineItems(q.itemsJson, q.itemsSummary)
                                                )
                                            } else null
                                        }
                                        else -> {
                                            val inv = billingRepository.getInvoiceById(currentBill.invoiceId)
                                            if (inv != null) {
                                                val cleanNum = com.digitalchopda.shared.core.document.PdfCacheUtils.sanitizeFilename(inv.invoiceNumber)
                                                val backendPdf = inv.serverOrderId?.takeIf { srvId -> srvId > 0L }?.let { srvId ->
                                                    billingRepository.downloadBackendInvoicePdf(
                                                        backendOrderId = srvId,
                                                        filename = "Invoice_$cleanNum.pdf"
                                                    )
                                                }
                                                backendPdf ?: resolvedPdfStorage.generateOfflineInvoicePdf(company, inv.toDomain())
                                            } else null
                                        }
                                    }
                                }
                            } else null
                            if (!genPath.isNullOrBlank()) {
                                billSuccessData = currentBill.copy(pdfPath = genPath)
                            }
                            genPath
                        } catch (_: Exception) {
                            null
                        }
                    }
                }

                // Action 1 & 2: Print Slip & Unified Share (WhatsApp + PDF) in unified 48.dp White & Blue Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Print Thermal Slip (matches Create Screen Print button)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MidnightCardSurface)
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
                                tint = BrandPrimaryBlue,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Print Slip",
                                maxLines = 1,
                                softWrap = false,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextWhite,
                                    fontSize = 13.sp
                                )
                            )
                        }
                    }

                    // Direct Smart WhatsApp / System Share (zero popup when connected; system sheet with jid + PDF + backend message when disconnected)
                    Box(
                        modifier = Modifier
                            .weight(1.1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(com.digitalchopda.shared.core.designsystem.WhatsAppGreen)
                            .bouncyClick {
                                if (isDispatchingSuccessWhatsApp) return@bouncyClick
                                val currentBill = bill
                                isDispatchingSuccessWhatsApp = true
                                scope.launch {
                                    try {
                                        val resolvedPath = resolveSuccessPdf(currentBill)
                                        SmartWhatsAppDispatcher.dispatch(
                                            container = container,
                                            docType = currentBill.docType,
                                            localId = currentBill.invoiceId,
                                            serverId = currentBill.serverOrderId,
                                            docNumber = currentBill.invoiceNumber,
                                            partyName = currentBill.customerName,
                                            partyPhone = currentBill.customerPhone,
                                            amount = currentBill.grandTotal,
                                            firmName = activeCompany.firmName,
                                            companyId = activeCompany.id,
                                            pdfFilePath = resolvedPath
                                        )
                                    } finally {
                                        isDispatchingSuccessWhatsApp = false
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (isDispatchingSuccessWhatsApp) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(16.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "Send via WhatsApp",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isDispatchingSuccessWhatsApp) "Sending..." else "Send via WhatsApp",
                                maxLines = 1,
                                softWrap = false,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 12.5.sp
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Action 3 & 4: Direct View PDF & View Details
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(BrandAccentSoft)
                            .border(1.dp, com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueBorder, RoundedCornerShape(12.dp))
                            .bouncyClick {
                                val currentBill = bill
                                scope.launch {
                                    val resolvedPath = resolveSuccessPdf(currentBill)
                                    if (!resolvedPath.isNullOrBlank()) {
                                        billSuccessData = null
                                        viewModel.markDocumentSaved()
                                        viewModel.resetForNewBill()
                                        onNavigateToPdfViewer(
                                            resolvedPath,
                                            currentBill.invoiceId,
                                            currentBill.customerName,
                                            currentBill.customerPhone,
                                            currentBill.invoiceNumber,
                                            currentBill.docType,
                                            currentBill.serverOrderId ?: 0L
                                        )
                                    } else {
                                        container.feedbackDriver.showToast("Could not generate PDF preview", isError = true)
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Visibility,
                                contentDescription = "View PDF",
                                tint = BrandPrimaryBlue,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "View PDF",
                                maxLines = 1,
                                softWrap = false,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk,
                                    fontSize = 13.sp
                                )
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(ElevatedSlate)
                            .border(1.dp, BorderStrokeDark, RoundedCornerShape(12.dp))
                            .bouncyClick {
                                val currentBill = bill
                                billSuccessData = null
                                viewModel.markDocumentSaved()
                                viewModel.resetForNewBill()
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
                                text = "View Details",
                                maxLines = 1,
                                softWrap = false,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextWhite,
                                    fontSize = 13.sp
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Primary CTA: + New Bill (Done button removed; sheet has top-right close X & swipe dismiss)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(BrandPrimaryBlue.copy(alpha = 0.1f))
                        .border(1.dp, BrandPrimaryBlue.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                        .bouncyClick {
                            billSuccessData = null
                            viewModel.clearSavedLockForNewEntry()
                            viewModel.resetForNewBill()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "+ New Bill",
                        maxLines = 1,
                        softWrap = false,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = BrandPrimaryBlue,
                            fontSize = 13.sp
                        )
                    )
                }
            }
        }
    }

    // Upgraded Thermal Slip Receipt Preview Modal
    if (showThermalPreview) {
        val paperWidthMm = if (activeCompany.printerPaper.contains("80")) 80 else 58
        ModalBottomSheet(
            onDismissRequest = { showThermalPreview = false },
            sheetState = thermalSheetState,
            containerColor = MidnightCardSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 6.dp)
                    .padding(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Upgraded Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(BrandAccentSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Print,
                                contentDescription = null,
                                tint = BrandPrimaryBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Thermal Receipt Preview",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = DarkNavy,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.5.sp
                                )
                            )
                            Text(
                                text = "ESC/POS Roll • ${invoiceNumber.ifBlank { "Draft Bill" }}",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = TextMuted,
                                    fontSize = 11.5.sp
                                )
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(BrandAccentSoft)
                                .border(1.dp, com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueBorder, RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${paperWidthMm}mm",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk
                            )
                        }
                        IconButton(
                            onClick = { showThermalPreview = false },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = TextMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Crisp Clean POS Paper Slip Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFFFFFFF))
                        .border(1.dp, Color(0xFFD9E1F0), RoundedCornerShape(12.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Store Header
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = activeCompany.firmName.ifBlank { "ABC TRADERS" }.uppercase(),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp,
                                color = Color(0xFF14234C)
                            ),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        if (activeCompany.address.isNotBlank()) {
                            Text(
                                text = activeCompany.address,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.5.sp,
                                    color = Color(0xFF4E5E7A)
                                ),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                        if (activeCompany.gstin.isNotBlank()) {
                            Text(
                                text = "GSTIN: ${activeCompany.gstin}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = Color(0xFF14234C)
                                )
                            )
                        }
                    }

                    HorizontalDivider(color = Color(0xFFD9E1F0), thickness = 1.dp)

                    // Bill & Customer Metadata
                    val slipDate = invoiceDate.ifBlank { com.digitalchopda.shared.util.DateTimeUtils.formatDashDate() }
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Bill: ${invoiceNumber.ifBlank { "INV-NEW" }}",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF14234C)
                            )
                            Text(
                                text = slipDate,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                color = Color(0xFF4E5E7A)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Party: ${customerName.ifBlank { "Walk-in Customer" }}",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                color = Color(0xFF14234C),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${selectedStatus.name} • ${selectedPaymentMode.name}",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF293DB7)
                            )
                        }
                    }

                    HorizontalDivider(color = Color(0xFFD9E1F0), thickness = 1.dp)

                    // Items Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "ITEM",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF4E5E7A),
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "AMOUNT",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF4E5E7A)
                        )
                    }

                    if (lineItems.isEmpty()) {
                        Text(
                            text = "No items added yet",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = Color(0xFF7A869F),
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            lineItems.forEach { item ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.title,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF14234C),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        val qtyPriceLine = "${com.digitalchopda.shared.domain.model.formatQuantity(item.quantity)} ${item.unit} × ${CurrencyFormatter.formatCurrencyExact(item.baseUnitPrice)}" +
                                            if (item.discountValue > 0.01) " (Disc -₹${com.digitalchopda.shared.platformFormatDecimal(item.discountValue, 2)})" else ""
                                        Text(
                                            text = qtyPriceLine,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 10.sp,
                                            color = Color(0xFF4E5E7A)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = CurrencyFormatter.formatCurrencyExact(item.total),
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF14234C)
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = Color(0xFFD9E1F0), thickness = 1.dp)

                    // Totals
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Subtotal", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = Color(0xFF4E5E7A))
                            Text(CurrencyFormatter.formatCurrencyExact(taxCalc.subtotal), fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = Color(0xFF14234C))
                        }
                        if (taxCalc.totalDiscount > 0.005) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Discount", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = Color(0xFF17634C))
                                Text("-${CurrencyFormatter.formatCurrencyExact(taxCalc.totalDiscount)}", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = Color(0xFF17634C))
                            }
                        }
                        val thermalTaxLabel = if (isInterstate || taxCalc.igst > 0.0) "IGST" else "CGST + SGST"
                        val thermalTaxAmt = if (isInterstate || taxCalc.igst > 0.0) taxCalc.igst else (taxCalc.cgst + taxCalc.sgst)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(thermalTaxLabel, fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = Color(0xFF4E5E7A))
                            Text(CurrencyFormatter.formatCurrencyExact(thermalTaxAmt), fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = Color(0xFF14234C))
                        }
                        if (taxCalc.roundOff != 0.0) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Round-Off", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = Color(0xFF4E5E7A))
                                Text(CurrencyFormatter.formatCurrencyExact(taxCalc.roundOff), fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = Color(0xFF4E5E7A))
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFF3F6FC))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "TOTAL PAYABLE",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF14234C)
                        )
                        Text(
                            text = CurrencyFormatter.formatCurrencyExact(taxCalc.grandTotal),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF17634C)
                        )
                    }

                    // Clean Footer
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Thank you for your business!",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = Color(0xFF14234C)
                            )
                        )
                        Text(
                            text = "DigitalChopda Tax Receipt",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.5.sp,
                                color = Color(0xFF7A869F)
                            )
                        )
                    }
                }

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
                                container.feedbackDriver.showToast("Receipt sent to printer")
                                showThermalPreview = false
                            } else {
                                container.feedbackDriver.showToast(
                                    com.digitalchopda.shared.util.humanizeUserError(
                                        res.exceptionOrNull()?.message,
                                        "Could not print receipt. Check printer connection."
                                    ),
                                    isError = true
                                )
                            }
                        }
                    } else {
                        container.feedbackDriver.showToast("Bluetooth permission required to print", isError = true)
                    }
                }

                // Print Button (crisp White on BrandPrimaryGradient matching overall app buttons)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(BrandPrimaryGradient)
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
                                    container.feedbackDriver.showToast("Receipt sent to printer")
                                    showThermalPreview = false
                                } else {
                                    container.feedbackDriver.showToast(
                                        com.digitalchopda.shared.util.humanizeUserError(
                                            res.exceptionOrNull()?.message,
                                            "Could not print receipt. Check printer connection."
                                        ),
                                        isError = true
                                    )
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Print,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.printReceiptBtn,
                            maxLines = 1,
                            softWrap = false,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 13.5.sp
                            )
                        )
                    }
                }
            }
        }
    }

    if (showInvoiceDatePicker) {
        val initialDateMs = remember(invoiceDate) {
            val ms = com.digitalchopda.shared.platformParseIsoMillis(invoiceDate)
            if (ms > 0L) ms else com.digitalchopda.shared.currentEpochMillis()
        }
        val datePickerState = androidx.compose.material3.rememberDatePickerState(
            initialSelectedDateMillis = initialDateMs
        )
        androidx.compose.material3.DatePickerDialog(
            onDismissRequest = { showInvoiceDatePicker = false },
            confirmButton = {
                androidx.compose.material3.TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { ms ->
                            viewModel.setInvoiceDate(com.digitalchopda.shared.platformFormatDate(ms, "yyyy-MM-dd"))
                        }
                        showInvoiceDatePicker = false
                    }
                ) {
                    Text("OK", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { showInvoiceDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            androidx.compose.material3.DatePicker(state = datePickerState)
        }
    }

    if (showBarcodeScanner) {
        BarcodeScannerDialog(
            onDismiss = { showBarcodeScanner = false },
            onBarcodeScanned = { code ->
                scope.launch {
                    val matched = viewModel.lookupAndAddBarcode(code)
                    if (!matched) {
                        container.feedbackDriver.showToast("No product found for barcode: $code", isError = true)
                    } else {
                        container.feedbackDriver.showToast("Added item for barcode: $code")
                    }
                    showBarcodeScanner = false
                }
            }
        )
    }

    if (showDiscardConfirmDialog) {
        com.digitalchopda.shared.core.designsystem.ChopdaConfirmDialog(
            onDismissRequest = { showDiscardConfirmDialog = false },
            title = "Discard Unsaved Draft?",
            message = "You have ${lineItems.size} item(s) in this document. Going back will discard unsaved changes.",
            confirmText = "Discard & Exit",
            cancelText = "Keep Editing",
            isDanger = true,
            onConfirm = {
                showDiscardConfirmDialog = false
                onNavigateBack()
            }
        )
    }

    if (showNumberingModal) {
        InvoiceNumberingModal(
            initialPrefix = activeCompany.invoicePrefix.ifBlank { "INV-" },
            initialNextNumber = activeCompany.invoiceNextNumber.coerceAtLeast(1L).toInt(),
            initialPadding = activeCompany.invoicePadding.coerceAtLeast(0),
            currentManualNumber = if (isManualInvoiceNumber) invoiceNumber else "",
            initialIsManual = isManualInvoiceNumber,
            allowManualMode = true,
            documentLabel = "Sales Invoice",
            onDismiss = { showNumberingModal = false },
            onSaveAuto = { prefix, nextNumber, padding ->
                viewModel.saveInvoiceNumberingSeries(prefix, nextNumber, padding) { res ->
                    showNumberingModal = false
                    if (res.isSuccess) {
                        container.feedbackDriver.showToast("Invoice numbering updated")
                    } else {
                        container.feedbackDriver.showToast(
                            res.exceptionOrNull()?.message ?: "Could not save invoice numbering",
                            isError = true
                        )
                    }
                }
            },
            onApplyManual = { manual ->
                viewModel.setManualInvoiceNumber(manual)
                showNumberingModal = false
                container.feedbackDriver.showToast("Using manual invoice no: $manual")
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
    maxQuantity: Double? = null,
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
    var dropdownExpanded by remember(initialItem) { mutableStateOf(false) }
    var showManualEntry by remember(initialItem) { mutableStateOf(isEdit) }
    var productPickerSearch by remember { mutableStateOf("") }
    var selectedProduct by remember(initialItem, catalogProducts) {
        mutableStateOf(
            if (initialItem != null) {
                catalogProducts.firstOrNull { prod ->
                    (initialItem.productId != null && prod.serverProductId == initialItem.productId) ||
                        prod.id == initialItem.itemId ||
                        prod.name.equals(initialItem.title, ignoreCase = true)
                }
            } else null
        )
    }
    val showDetailsStep = isEdit || selectedProduct != null || showManualEntry
    val containerForSearch = com.digitalchopda.shared.LocalChopdaContainer.current
    var remotePickerProducts by remember { mutableStateOf<List<Product>>(emptyList()) }
    LaunchedEffect(dropdownExpanded, showDetailsStep, productPickerSearch, companyId) {
        val q = productPickerSearch.trim()
        val isCatalogVisible = !showDetailsStep || dropdownExpanded
        if (!isCatalogVisible || q.length < 2) {
            remotePickerProducts = emptyList()
        } else {
            kotlinx.coroutines.delay(250L)
            remotePickerProducts = containerForSearch.productRepository.searchProductsRemote(companyId, q)
        }
    }
    val isProductNameLocked = selectedProduct != null ||
        (isEdit && (initialItem?.productId != null || catalogProducts.any { it.id == initialItem?.itemId || it.name.equals(initialItem?.title, ignoreCase = true) }))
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
                val pickedPrice = if (isPurchaseMode && newProd.purchasePrice > 0.0) newProd.purchasePrice else newProd.defaultPrice
                priceStr = if (pickedPrice % 1.0 == 0.0) pickedPrice.toInt().toString() else pickedPrice.toString()
                gstRate = newProd.gstRate
                hsnCode = newProd.hsnCode.orEmpty()
                unitLabel = newProd.unit.ifBlank { "PCS" }
                isTaxIncluded = newProd.isTaxIncluded
                dropdownExpanded = false
                showDirectProductPrompt = false
            }
        )
    }

    val parsedQty = qtyStr.trim().toDoubleOrNull()
    val validQty = parsedQty != null && parsedQty > 0.0
    val exceedsMaxQty = parsedQty != null && maxQuantity != null && parsedQty > maxQuantity + 0.001
    val parsedPrice = if (priceStr.isBlank()) 0.0 else priceStr.trim().toDoubleOrNull()
    val validPrice = parsedPrice != null && parsedPrice >= 0.0
    val parsedDiscount = if (discountStr.isBlank()) 0.0 else discountStr.trim().toDoubleOrNull()
    val validDiscount = parsedDiscount != null && parsedDiscount >= 0.0 && (discountInRupees || parsedDiscount <= 100.0)

    ChopdaModalDialog(
        onDismissRequest = onDismiss,
        title = when {
            isEdit -> "Edit Item"
            !showDetailsStep -> "Select Product"
            else -> "Add Item Details"
        },
        subtitle = if (!showDetailsStep) "Choose a product from catalog to enter qty & price" else null,
        icon = Icons.Default.ShoppingBag,
        iconTint = BrandPrimaryBlue,
        widthFraction = 0.94f,
        maxHeightFraction = 0.88f,
        scrollable = true,
        isBottomSheet = true,
        buttons = if (showDetailsStep) {
            {
                ChopdaPrimaryButton(
                    text = if (isEdit) "UPDATE ITEM" else "ADD ITEM",
                    enabled = title.isNotBlank() && validPrice && validQty && validDiscount && !exceedsMaxQty,
                    onClick = {
                        val discVal = (parsedDiscount ?: 0.0).coerceAtLeast(0.0)
                        val rawQty = parsedQty ?: 1.0
                        val finalQty = rawQty.coerceAtLeast(0.001).let { q ->
                            if (maxQuantity != null && maxQuantity > 0.0) q.coerceAtMost(maxQuantity) else q
                        }
                        onAdd(
                            LineItem(
                                itemId = initialItem?.itemId ?: selectedProduct?.id ?: com.digitalchopda.shared.currentEpochMillis(),
                                productId = initialItem?.productId ?: selectedProduct?.serverProductId?.takeIf { it > 0L },
                                batchId = initialItem?.batchId,
                                sku = hsnCode,
                                title = title.trim(),
                                unitPrice = parsedPrice ?: 0.0,
                                quantity = finalQty,
                                gstRatePercent = gstRate,
                                isTaxIncluded = isTaxIncluded,
                                discountPercent = if (!discountInRupees) discVal.coerceAtMost(100.0) else 0.0,
                                discountAmount = if (discountInRupees) discVal else 0.0,
                                discountMode = if (discountInRupees) "amount" else "percent",
                                unit = unitLabel.ifBlank { "PCS" }
                            )
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else null
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!showDetailsStep) {
                // Step 1: Clean, uncluttered Product Catalog Picker ONLY
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = productPickerSearch,
                        onValueChange = { productPickerSearch = it },
                        placeholder = { Text("Search product / HSN / barcode...", fontSize = 12.5.sp, color = TextMuted) },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null, tint = BrandPrimaryBlue, modifier = Modifier.size(18.dp))
                        },
                        trailingIcon = if (productPickerSearch.isNotEmpty()) {
                            {
                                IconButton(onClick = { productPickerSearch = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear search", tint = TextMuted, modifier = Modifier.size(16.dp))
                                }
                            }
                        } else null,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = ElevatedSlate,
                            unfocusedContainerColor = ElevatedSlate,
                            focusedBorderColor = BrandPrimaryBlue,
                            unfocusedBorderColor = BorderStrokeDark
                        )
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(BrandAccentSoft)
                            .border(1.dp, BrandPrimaryBlue.copy(alpha = 0.18f), RoundedCornerShape(10.dp))
                            .clickable {
                                dropdownExpanded = false
                                showDirectProductPrompt = true
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = BrandPrimaryBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Add new product to catalog…",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = BrandPrimaryBlue,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        )
                    }

                    val q = productPickerSearch.trim()
                    val localMatches = catalogProducts.filter { prod ->
                        q.isBlank() ||
                            prod.name.contains(q, ignoreCase = true) ||
                            prod.hsnCode.orEmpty().contains(q, ignoreCase = true) ||
                            prod.barcode.orEmpty().contains(q, ignoreCase = true)
                    }
                    val filteredPickerProducts = (localMatches + remotePickerProducts)
                        .distinctBy { it.serverProductId ?: it.name.lowercase() }
                        .take(50)

                    if (filteredPickerProducts.isEmpty() && q.isBlank()) {
                        Text(
                            text = "No products yet. Search online or tap above to add one.",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextMuted),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 12.dp)
                        )
                    } else if (filteredPickerProducts.isEmpty()) {
                        Text(
                            text = "No products matching \"$productPickerSearch\"",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 12.sp),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 12.dp)
                        )
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 420.dp)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            filteredPickerProducts.forEach { prod ->
                                val displayPrice = if (isPurchaseMode && prod.purchasePrice > 0.0) prod.purchasePrice else prod.defaultPrice
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(ElevatedSlate)
                                        .border(1.dp, BorderStrokeLight, RoundedCornerShape(12.dp))
                                        .clickable {
                                            selectedProduct = prod
                                            title = prod.name
                                            priceStr = if (displayPrice % 1.0 == 0.0) displayPrice.toInt().toString() else displayPrice.toString()
                                            gstRate = prod.gstRate
                                            hsnCode = prod.hsnCode.orEmpty()
                                            unitLabel = prod.unit.ifBlank { "PCS" }
                                            isTaxIncluded = if (isPurchaseMode) false else prod.isTaxIncluded
                                            dropdownExpanded = false
                                        }
                                        .padding(horizontal = 12.dp, vertical = 11.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = prod.name,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                color = TextWhite,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 13.5.sp
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "GST ${prod.gstRate.toInt()}%${if (prod.isTaxIncluded) " Incl." else " Excl."} • ${prod.unit}${prod.hsnCode?.takeIf { it.isNotBlank() }?.let { " • HSN $it" } ?: ""}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = TextMuted,
                                                fontSize = 10.5.sp
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = CurrencyFormatter.formatCurrency(displayPrice),
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = BrandPrimaryBlue,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.5.sp,
                                            fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                                        )
                                    )
                                }
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                if (productPickerSearch.isNotBlank() && title.isBlank()) {
                                    title = productPickerSearch.trim()
                                }
                                showManualEntry = true
                                dropdownExpanded = false
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "Or enter custom item without catalog",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextMuted
                        )
                    }
                }
            } else {
                // Step 2: Product chosen (or Edit mode) — show Change Product selector + full existing form
                Column(modifier = Modifier.fillMaxWidth()) {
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
                            .clickable { dropdownExpanded = !dropdownExpanded }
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
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (!isEdit) {
                                    Text(
                                        text = "Change",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = BrandPrimaryBlue,
                                        modifier = Modifier.padding(end = 2.dp)
                                    )
                                }
                                Icon(
                                    imageVector = if (dropdownExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                    contentDescription = "Toggle product list",
                                    tint = BrandPrimaryBlue,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    if (dropdownExpanded) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(MidnightCardSurface)
                                .border(1.dp, BorderStrokeDark, RoundedCornerShape(10.dp))
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(BrandAccentSoft)
                                    .clickable {
                                        dropdownExpanded = false
                                        showDirectProductPrompt = true
                                    }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    tint = BrandPrimaryBlue,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "+ Add new product…",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = BrandPrimaryBlue,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp
                                    )
                                )
                            }

                            OutlinedTextField(
                                value = productPickerSearch,
                                onValueChange = { productPickerSearch = it },
                                placeholder = { Text("Search product / HSN / barcode...", fontSize = 11.5.sp, color = TextMuted) },
                                leadingIcon = {
                                    Icon(Icons.Default.Search, contentDescription = null, tint = BrandPrimaryBlue, modifier = Modifier.size(16.dp))
                                },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = ElevatedSlate,
                                    unfocusedContainerColor = ElevatedSlate,
                                    focusedBorderColor = BrandPrimaryBlue,
                                    unfocusedBorderColor = BorderStrokeDark
                                )
                            )
                            val q = productPickerSearch.trim()
                            val localMatches = catalogProducts.filter { prod ->
                                q.isBlank() ||
                                    prod.name.contains(q, ignoreCase = true) ||
                                    prod.hsnCode.orEmpty().contains(q, ignoreCase = true) ||
                                    prod.barcode.orEmpty().contains(q, ignoreCase = true)
                            }
                            val filteredPickerProducts = (localMatches + remotePickerProducts)
                                .distinctBy { it.serverProductId ?: it.name.lowercase() }
                                .take(30)

                            if (filteredPickerProducts.isEmpty() && q.isBlank()) {
                                Text(
                                    text = "No products yet. Search online or tap above to add one.",
                                    style = MaterialTheme.typography.bodySmall.copy(color = TextMuted),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                                )
                            } else {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(max = 220.dp)
                                        .verticalScroll(rememberScrollState()),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (filteredPickerProducts.isEmpty()) {
                                        Text(
                                            text = "No products matching \"$productPickerSearch\"",
                                            style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 11.5.sp),
                                            modifier = Modifier.padding(6.dp)
                                        )
                                    } else {
                                        filteredPickerProducts.forEach { prod ->
                                            val isSelected = selectedProduct?.id == prod.id || title == prod.name
                                            val displayPrice = if (isPurchaseMode && prod.purchasePrice > 0.0) prod.purchasePrice else prod.defaultPrice
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (isSelected) BrandAccentSoft else ElevatedSlate)
                                                    .border(
                                                        1.dp,
                                                        if (isSelected) BrandPrimaryBlue else Color.Transparent,
                                                        RoundedCornerShape(8.dp)
                                                    )
                                                    .clickable {
                                                        selectedProduct = prod
                                                        title = prod.name
                                                        priceStr = if (displayPrice % 1.0 == 0.0) displayPrice.toInt().toString() else displayPrice.toString()
                                                        gstRate = prod.gstRate
                                                        hsnCode = prod.hsnCode.orEmpty()
                                                        unitLabel = prod.unit.ifBlank { "PCS" }
                                                        isTaxIncluded = if (isPurchaseMode) false else prod.isTaxIncluded
                                                        dropdownExpanded = false
                                                    }
                                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = prod.name,
                                                        style = MaterialTheme.typography.bodyMedium.copy(
                                                            color = if (isSelected) BrandPrimaryBlue else TextWhite,
                                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                                            fontSize = 12.5.sp
                                                        ),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = "GST ${prod.gstRate.toInt()}%${if (prod.isTaxIncluded) " Incl." else " Excl."} • ${prod.unit}${prod.hsnCode?.let { " • HSN $it" } ?: ""}",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            color = TextMuted,
                                                            fontSize = 10.sp
                                                        ),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = CurrencyFormatter.formatCurrency(displayPrice),
                                                    style = MaterialTheme.typography.bodyMedium.copy(
                                                        color = BrandPrimaryBlue,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 12.5.sp
                                                    )
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Item description / Title field (locked once a catalog product is chosen)
                OutlinedTextField(
                    value = title,
                    onValueChange = { if (!isProductNameLocked) title = it },
                    readOnly = isProductNameLocked,
                    enabled = !isProductNameLocked,
                    label = {
                        Text(
                            text = if (isProductNameLocked) "Product Name" else "Product / Description",
                            color = TextMuted
                        )
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = ElevatedSlate,
                        unfocusedContainerColor = ElevatedSlate,
                        disabledContainerColor = ElevatedSlate,
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite,
                        disabledTextColor = TextWhite,
                        disabledBorderColor = BorderStrokeDark,
                        disabledLabelColor = TextMuted
                    ),
                    shape = RoundedCornerShape(10.dp)
                )

                // Rate & Qty row
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = priceStr,
                        onValueChange = { priceStr = it },
                        label = { Text("Rate (₹)", color = if (!validPrice) DangerRed else TextMuted) },
                        isError = !validPrice,
                        supportingText = if (!validPrice) {
                            { Text("Enter rate >= 0", color = DangerRed, fontSize = 10.sp) }
                        } else null,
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
                        label = {
                            Text(
                                text = if (maxQuantity != null) "Qty (Max ${com.digitalchopda.shared.domain.model.formatQuantity(maxQuantity)} $unitLabel)" else "Qty ($unitLabel)",
                                color = if (!validQty || exceedsMaxQty) DangerRed else TextMuted
                            )
                        },
                        isError = !validQty || exceedsMaxQty,
                        supportingText = if (exceedsMaxQty) {
                            {
                                Text(
                                    text = "Max returnable: ${com.digitalchopda.shared.domain.model.formatQuantity(maxQuantity!!)}",
                                    color = DangerRed,
                                    fontSize = 10.sp
                                )
                            }
                        } else if (!validQty) {
                            {
                                Text(
                                    text = "Enter qty > 0",
                                    color = DangerRed,
                                    fontSize = 10.sp
                                )
                            }
                        } else null,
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

                // Unit selector chips (parity with Web Dashboard & Voice Edit Sheet)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Unit",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                    )
                    val baseUnits = remember {
                        listOf("PCS", "KG", "GM", "LTR", "ML", "PKT", "BOX", "BAG", "DOZ", "BTL", "MTR", "SQF", "SET", "ROLL", "CAN", "TUB")
                    }
                    val currentUnitNorm = unitLabel.trim().uppercase().ifBlank { "PCS" }
                    val unitOptions = remember(currentUnitNorm) {
                        if (baseUnits.contains(currentUnitNorm)) baseUnits else listOf(currentUnitNorm) + baseUnits
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        unitOptions.forEach { u ->
                            val isSelected = currentUnitNorm == u
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSelected) BrandPrimaryBlue else ElevatedSlate)
                                    .border(1.dp, if (isSelected) BrandPrimaryBlue else BorderStrokeDark, RoundedCornerShape(6.dp))
                                    .clickable { unitLabel = u }
                                    .padding(horizontal = 9.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = u,
                                    fontSize = 11.sp,
                                    color = if (isSelected) Color.White else TextWhite,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                // Discount row (% or ₹) + HSN Code
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = discountStr,
                        onValueChange = { discountStr = it },
                        label = { Text(if (discountInRupees) "Discount (₹)" else "Discount (%)", color = if (!validDiscount) DangerRed else TextMuted) },
                        placeholder = { Text("0", color = TextSubtle) },
                        isError = !validDiscount,
                        supportingText = if (!validDiscount) {
                            {
                                Text(
                                    text = if (discountInRupees) "Discount >= 0" else "Discount 0–100%",
                                    color = DangerRed,
                                    fontSize = 10.sp
                                )
                            }
                        } else null,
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
                        discountMode = if (discountInRupees) "amount" else "percent",
                        unit = unitLabel.ifBlank { "PCS" }
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(ElevatedSlate)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isTaxIncluded) "Tax Included (from product)" else "Tax Excluded (from product)",
                            color = TextMuted,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp
                        )
                        Text(
                            text = "Base ${CurrencyFormatter.formatCurrencyExact(previewItem.subtotal)} + GST ${CurrencyFormatter.formatCurrencyExact(previewItem.gstAmount)} = ${CurrencyFormatter.formatCurrencyExact(previewItem.total)}",
                            color = EmeraldJama,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.5.sp
                        )
                    }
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
    var lastLookedUpGstin by remember { mutableStateOf(currentGstin.trim().uppercase()) }
    var detectedState by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    val handleAutoFetchGstin: (String) -> Unit = { targetGstin ->
        val cleanGst = targetGstin.trim().uppercase()
        if (cleanGst.length == 15 && onLookupGstin != null && !isFetchingGst) {
            lastLookedUpGstin = cleanGst
            isFetchingGst = true
            scope.launch {
                try {
                    val res = onLookupGstin(cleanGst)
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
                        }
                    }
                } finally {
                    isFetchingGst = false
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
        if (cleanGst.length == 15 && cleanGst != lastLookedUpGstin && gstVerifiedName == null && !isFetchingGst && onLookupGstin != null) {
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
                        style = MaterialTheme.typography.labelSmall.copy(color = BrandPrimaryBlue, fontWeight = FontWeight.Bold)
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
                                    .border(1.dp, BrandPrimaryBlue.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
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
                            tint = BrandPrimaryBlue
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
                    tint = BrandPrimaryBlue,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Import Party from Phone Contacts 📱",
                    color = BrandPrimaryBlue,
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
    val parsedInputQty = quantityText.trim().toDoubleOrNull()
    val isValidPositiveQty = parsedInputQty != null && parsedInputQty > 0.0
    val qty = (parsedInputQty ?: 0.0).coerceAtLeast(0.0)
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
                enabled = isValidPositiveQty,
                onClick = {
                    if (isValidPositiveQty) {
                        onConfirmQuantity(qty)
                    }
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
                        text = "₹ ${if (unitPrice % 1.0 == 0.0) unitPrice.toInt().toString() else com.digitalchopda.shared.platformFormatDecimal(unitPrice, 2)} / ${product.unit.ifBlank { "PCS" }}",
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
                        val current = quantityText.toDoubleOrNull() ?: 0.0
                        val next = com.digitalchopda.shared.domain.model.stepQuantityDown(current, min = 0.0)
                        quantityText = com.digitalchopda.shared.domain.model.formatQuantity(next)
                    },
                    enabled = (quantityText.toDoubleOrNull() ?: 0.0) > 0.0001,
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
                    isError = !isValidPositiveQty,
                    supportingText = if (!isValidPositiveQty) {
                        { Text("Enter qty > 0", color = DangerRed, fontSize = 10.sp) }
                    } else null,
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
                        val current = quantityText.toDoubleOrNull() ?: 0.0
                        val next = com.digitalchopda.shared.domain.model.stepQuantityUp(current)
                        quantityText = com.digitalchopda.shared.domain.model.formatQuantity(next)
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
                                val current = quantityText.toDoubleOrNull() ?: 0.0
                                quantityText = com.digitalchopda.shared.domain.model.formatQuantity(current + addVal.toDouble())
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

