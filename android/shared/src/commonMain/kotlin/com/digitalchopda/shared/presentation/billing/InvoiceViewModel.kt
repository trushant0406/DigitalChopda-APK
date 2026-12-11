package com.digitalchopda.shared.presentation.billing

import androidx.lifecycle.ViewModel
import com.digitalchopda.shared.BackgroundSyncTrigger
import com.digitalchopda.shared.PdfScratchStorage
import com.digitalchopda.shared.currentEpochMillis
import com.digitalchopda.shared.platformLog
import androidx.lifecycle.viewModelScope
import com.digitalchopda.shared.data.local.entity.CustomerEntity
import com.digitalchopda.shared.data.repository.BillingRepository
import com.digitalchopda.shared.data.repository.CompanyRepository
import com.digitalchopda.shared.data.repository.CustomerRepository
import com.digitalchopda.shared.data.repository.InventoryRepository
import com.digitalchopda.shared.domain.model.Company
import com.digitalchopda.shared.domain.model.InventoryItem
import com.digitalchopda.shared.domain.model.Invoice
import com.digitalchopda.shared.domain.model.InvoiceStatus
import com.digitalchopda.shared.domain.model.LineItem
import com.digitalchopda.shared.domain.model.PaymentMode
import com.digitalchopda.shared.domain.model.SyncStatus
import com.digitalchopda.shared.domain.usecase.CreateInvoiceUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

import com.digitalchopda.shared.core.document.DocumentItemParser
import com.digitalchopda.shared.data.local.entity.CreditNoteEntity
import com.digitalchopda.shared.data.local.entity.InvoiceEntity
import com.digitalchopda.shared.data.local.entity.QuotationEntity
import com.digitalchopda.shared.data.repository.CreditNoteRepository
import com.digitalchopda.shared.data.repository.ProductRepository
import com.digitalchopda.shared.data.repository.PurchaseRepository
import com.digitalchopda.shared.data.repository.QuotationRepository
import com.digitalchopda.shared.domain.model.Product
import com.digitalchopda.shared.domain.model.PurchaseItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.withContext

class InvoiceViewModel(
    private val billingRepository: BillingRepository,
    private val companyRepository: CompanyRepository,
    private val inventoryRepository: InventoryRepository,
    private val customerRepository: CustomerRepository,
    private val productRepository: ProductRepository? = null,
    private val quotationRepository: QuotationRepository? = null,
    private val purchaseRepository: PurchaseRepository? = null,
    private val creditNoteRepository: CreditNoteRepository? = null
) : ViewModel() {

    private val createInvoiceUseCase = CreateInvoiceUseCase()

    private val _activeCompany = MutableStateFlow(
        Company(
            id = 1L,
            firmName = "",
            ownerName = "",
            gstin = "",
            phone = "",
            address = "",
            stateCode = "24",
            isActive = true
        )
    )
    val activeCompany: StateFlow<Company> = _activeCompany.asStateFlow()

    private val _invoiceNumber = MutableStateFlow("DC/26-27/01001")
    val invoiceNumber: StateFlow<String> = _invoiceNumber.asStateFlow()

    private val _customerName = MutableStateFlow("Walk-in Customer")
    val customerName: StateFlow<String> = _customerName.asStateFlow()

    private val _customerPhone = MutableStateFlow("")
    val customerPhone: StateFlow<String> = _customerPhone.asStateFlow()

    private val _customerGstin = MutableStateFlow("")
    val customerGstin: StateFlow<String> = _customerGstin.asStateFlow()

    private val _customerState = MutableStateFlow("")
    val customerState: StateFlow<String> = _customerState.asStateFlow()

    private val _selectedStatus = MutableStateFlow(InvoiceStatus.PAID)
    val selectedStatus: StateFlow<InvoiceStatus> = _selectedStatus.asStateFlow()

    private val _paidAmount = MutableStateFlow("")
    val paidAmount: StateFlow<String> = _paidAmount.asStateFlow()

    private val _selectedPaymentMode = MutableStateFlow(PaymentMode.UPI)
    val selectedPaymentMode: StateFlow<PaymentMode> = _selectedPaymentMode.asStateFlow()

    private val _availableCreditsForParty = MutableStateFlow(0.0)
    val availableCreditsForParty: StateFlow<Double> = _availableCreditsForParty.asStateFlow()

    private val _applyAvailableCredits = MutableStateFlow(false)
    val applyAvailableCredits: StateFlow<Boolean> = _applyAvailableCredits.asStateFlow()

    private val _selectedGodownId = MutableStateFlow<Long?>(null)
    val selectedGodownId: StateFlow<Long?> = _selectedGodownId.asStateFlow()

    fun setSelectedGodownId(id: Long?) {
        _selectedGodownId.value = id
    }

    data class InvoiceDiscountState(
        val discountType: String = "none", // "none" | "item_level" | "entity_level"
        val discountMode: String = "percent", // "percent" | "amount"
        val discountValueText: String = "",
        val isBeforeTax: Boolean = true
    ) {
        val discountValue: Double
            get() = (discountValueText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
    }

    private val _discountState = MutableStateFlow(InvoiceDiscountState())
    val discountState: StateFlow<InvoiceDiscountState> = _discountState.asStateFlow()

    fun updateInvoiceDiscount(
        discountType: String = _discountState.value.discountType,
        discountMode: String = _discountState.value.discountMode,
        discountValueText: String = _discountState.value.discountValueText,
        isBeforeTax: Boolean = _discountState.value.isBeforeTax
    ) {
        _discountState.value = InvoiceDiscountState(
            discountType = discountType,
            discountMode = discountMode,
            discountValueText = discountValueText,
            isBeforeTax = isBeforeTax
        )
    }

    fun clearInvoiceDiscount() {
        _discountState.value = InvoiceDiscountState()
    }

    private val _lineItems = MutableStateFlow<List<LineItem>>(emptyList())
    val lineItems: StateFlow<List<LineItem>> = _lineItems.asStateFlow()

    private var editingInvoiceId: Long = 0L
    private var editingIdempotencyKey: String? = null
    private var editingQuotationId: Long = 0L
    private var editingQuotationOriginal: QuotationEntity? = null
    private var editingPurchaseId: Long = 0L
    private var editingPurchaseOriginal: com.digitalchopda.shared.domain.model.Purchase? = null

    fun isInterstateSupply(
        sellerGstin: String,
        sellerStateCode: String,
        buyerGstin: String,
        buyerState: String?
    ): Boolean {
        if (buyerGstin.length >= 2) {
            val buyerStateCode = buyerGstin.substring(0, 2)
            return buyerStateCode != sellerStateCode
        }
        if (!buyerState.isNullOrBlank()) {
            return !buyerState.equals(sellerStateCode, ignoreCase = true) &&
                   !buyerState.equals("Gujarat", ignoreCase = true)
        }
        return false
    }

    // Auto-detect interstate commerce (IGST vs CGST+SGST) based on customer GSTIN or State
    val isInterstate: StateFlow<Boolean> = combine(_activeCompany, _customerGstin, _customerState) { company, gstin, custState ->
        val sellerCode = company.stateCode.ifBlank {
            com.digitalchopda.shared.core.network.GstUtils.resolveStateCode(company.gstin, null) ?: "24"
        }
        val buyerCode = com.digitalchopda.shared.core.network.GstUtils.resolveStateCode(gstin, custState)
        buyerCode != null && buyerCode != sellerCode
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    enum class DocumentMode(
        val title: String,
        val badgeText: String,
        val partyLabel: String,
        val actionText: String
    ) {
        INVOICE("Quick Billing", "POS", "BILL TO PARTY", "Generate Tax Invoice"),
        QUOTATION("Quotation Estimate", "QUOTE", "BILL TO PARTY (PROSPECT)", "Save & Send Quotation"),
        PURCHASE("Inward Purchase", "INWARD", "SUPPLIER / VENDOR", "Record Inward Purchase"),
        SALES_RETURN("Sales Return", "RETURN", "RETURN FROM CUSTOMER", "Issue Credit Note")
    }

    private val _documentMode = MutableStateFlow(DocumentMode.INVOICE)
    val documentMode: StateFlow<DocumentMode> = _documentMode.asStateFlow()

    // Reactive Tax Breakdown
    val taxCalculation: StateFlow<CreateInvoiceUseCase.CalculationResult> = combine(
        _lineItems,
        isInterstate,
        _activeCompany,
        _documentMode,
        _discountState
    ) { items, interstate, company, mode, disc ->
        val applyRoundOff = when (mode) {
            DocumentMode.SALES_RETURN, DocumentMode.PURCHASE -> false
            else -> company.autoRoundOff
        }
        val activeDisc = mode == DocumentMode.INVOICE || mode == DocumentMode.QUOTATION
        createInvoiceUseCase.calculateTaxes(
            items = items,
            isInterState = interstate,
            autoRoundOff = applyRoundOff,
            discountType = if (activeDisc) disc.discountType else "none",
            discountMode = if (activeDisc) disc.discountMode else "percent",
            discountValue = if (activeDisc) disc.discountValue else 0.0,
            isDiscountBeforeTax = if (activeDisc) disc.isBeforeTax else true
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        createInvoiceUseCase.calculateTaxes(_lineItems.value, autoRoundOff = _activeCompany.value.autoRoundOff)
    )

    // Stock items from local Room for instant search-as-you-type autocomplete
    @OptIn(ExperimentalCoroutinesApi::class)
    val stockItems: StateFlow<List<InventoryItem>> = _activeCompany
        .flatMapLatest { company ->
            inventoryRepository.getItemsForCompany(company.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Products from catalog for instant search-as-you-type autocomplete
    @OptIn(ExperimentalCoroutinesApi::class)
    val catalogProducts: StateFlow<List<Product>> = _activeCompany
        .flatMapLatest { company ->
            productRepository?.getProducts(company.id) ?: flowOf<List<Product>>(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Customer search for customer autofill
    @OptIn(ExperimentalCoroutinesApi::class)
    val matchingCustomers: StateFlow<List<CustomerEntity>> = _activeCompany
        .flatMapLatest { company ->
            customerRepository.getCustomersForCompany(company.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            val company = companyRepository.getActiveCompany()
            _activeCompany.value = company
        }
    }

    fun setCustomer(name: String, phone: String, gstin: String = "", state: String = "", partyId: Long? = null) {
        _customerName.value = name
        _customerPhone.value = phone
        _customerGstin.value = gstin
        _customerState.value = state
        if (partyId != null && partyId > 0L) {
            _selectedPartyId.value = partyId
        } else if (name.equals("Walk-in Customer", ignoreCase = true) || (name.isBlank() && phone.isBlank())) {
            _selectedPartyId.value = 0L
        } else {
            viewModelScope.launch {
                val company = companyRepository.getActiveCompany()
                val cust = customerRepository.resolveCustomer(company.id, name, phone)
                _selectedPartyId.value = cust?.id ?: 0L
            }
        }
    }

    fun preselectParty(partyName: String, partyPhone: String = "", partyId: Long = 0L) {
        viewModelScope.launch {
            if (partyId > 0L) {
                _selectedPartyId.value = partyId
                val customer = customerRepository.getCustomerById(partyId)
                if (customer != null) {
                    _customerName.value = customer.name
                    _customerPhone.value = customer.phone
                    _customerGstin.value = customer.gstin
                    _customerState.value = customer.state
                    return@launch
                }
            }
            if (partyPhone.isNotBlank()) {
                val company = companyRepository.getActiveCompany()
                val customer = customerRepository.resolveCustomer(company.id, partyName, partyPhone)
                if (customer != null) {
                    _selectedPartyId.value = customer.id
                    _customerName.value = customer.name
                    _customerPhone.value = customer.phone
                    _customerGstin.value = customer.gstin
                    _customerState.value = customer.state
                    refreshAvailableCreditsForParty()
                    return@launch
                }
            }
            if (partyName.isNotBlank()) {
                _customerName.value = partyName
                _customerPhone.value = partyPhone
                refreshAvailableCreditsForParty()
            }
        }
    }

    fun setApplyAvailableCredits(enabled: Boolean) {
        _applyAvailableCredits.value = enabled
    }

    fun refreshAvailableCreditsForParty() {
        viewModelScope.launch {
            if (_documentMode.value != DocumentMode.INVOICE || editingInvoiceId > 0L) {
                _availableCreditsForParty.value = 0.0
                return@launch
            }
            val name = _customerName.value.trim()
            val phone = _customerPhone.value.trim()
            if (phone.isBlank()) {
                _availableCreditsForParty.value = 0.0
                return@launch
            }
            val company = _activeCompany.value
            val cust = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                customerRepository.resolveCustomer(company.id, name, phone)
            }
            val srvId = cust?.serverContactId?.takeIf { it > 0L }
            if (srvId == null) {
                _availableCreditsForParty.value = 0.0
                return@launch
            }
            val avail = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                customerRepository.fetchCustomerAvailableCredits(srvId).getOrNull()?.totalAvailableCredit ?: 0.0
            }
            _availableCreditsForParty.value = avail
            if (avail <= 0.01) _applyAvailableCredits.value = false
        }
    }

    fun setCustomerName(name: String) {
        _customerName.value = name
        refreshAvailableCreditsForParty()
    }

    fun setCustomerPhone(phone: String) {
        _customerPhone.value = phone
        refreshAvailableCreditsForParty()
    }

    fun setCustomerGstin(gstin: String) {
        _customerGstin.value = gstin
    }

    fun setStatus(status: InvoiceStatus) {
        _selectedStatus.value = status
    }

    fun setPaidAmount(amount: String) {
        _paidAmount.value = amount
    }

    fun setPaymentMode(mode: PaymentMode) {
        _selectedPaymentMode.value = mode
    }

    fun addLineItem(item: LineItem) {
        _lineItems.value = _lineItems.value + item
    }

    fun updateItemQuantity(index: Int, qty: Double) {
        val current = _lineItems.value.toMutableList()
        if (index in current.indices) {
            current[index] = current[index].copy(quantity = qty.coerceAtLeast(0.001))
            _lineItems.value = current
        }
    }

    fun updateItemQuantity(index: Int, qty: Int) = updateItemQuantity(index, qty.toDouble())

    fun updateLineItem(index: Int, updated: LineItem) {
        val current = _lineItems.value.toMutableList()
        if (index in current.indices) {
            current[index] = updated
            _lineItems.value = current
        }
    }

    fun removeLineItem(index: Int) {
        val current = _lineItems.value.toMutableList()
        if (index in current.indices) {
            current.removeAt(index)
            _lineItems.value = current
        }
    }

    // Optimization 3: 1-Tap Stock Item Autocomplete
    fun selectStockItem(item: InventoryItem) {
        val lineItem = LineItem(
            itemId = item.id,
            sku = item.sku,
            title = item.itemName,
            unitPrice = item.sellingPrice,
            quantity = 1.0,
            gstRatePercent = item.gstRatePercent
        )
        addLineItem(lineItem)
    }

    fun addProductFromCatalog(product: Product, quantity: Double = 1.0, incrementIfPresent: Boolean = false): LineItem {
        val existingIndex = _lineItems.value.indexOfFirst {
            (product.id > 0L && it.itemId == product.id) || it.title.equals(product.name, ignoreCase = true)
        }
        return if (existingIndex >= 0) {
            val existing = _lineItems.value[existingIndex]
            val targetQty = if (incrementIfPresent) existing.quantity + quantity else quantity
            val updated = existing.copy(quantity = targetQty.coerceAtLeast(0.001))
            val current = _lineItems.value.toMutableList()
            current[existingIndex] = updated
            _lineItems.value = current
            updated
        } else {
            val lineItem = LineItem(
                itemId = if (product.id > 0) product.id else currentEpochMillis(),
                sku = product.hsnCode.orEmpty(),
                title = product.name,
                unitPrice = product.defaultPrice,
                quantity = quantity.coerceAtLeast(0.001),
                gstRatePercent = product.gstRate,
                isTaxIncluded = product.isTaxIncluded,
                unit = product.unit.ifBlank { "PCS" }
            )
            addLineItem(lineItem)
            lineItem
        }
    }

    fun addProductFromCatalog(product: Product, quantity: Int): LineItem =
        addProductFromCatalog(product, quantity.toDouble())

    // Optimization 4: Barcode / QR Scan Hook
    fun addFromBarcode(scannedCode: String): Boolean {
        val trimmed = scannedCode.trim()
        val matchedStock = stockItems.value.firstOrNull {
            it.barcode.equals(trimmed, ignoreCase = true) ||
            it.sku.equals(trimmed, ignoreCase = true) ||
            it.itemName.contains(trimmed, ignoreCase = true)
        }
        if (matchedStock != null) {
            selectStockItem(matchedStock)
            return true
        }
        // Fallback: Add as new scanned item
        addLineItem(
            LineItem(
                itemId = currentEpochMillis(),
                sku = trimmed,
                title = "Scanned Item ($trimmed)",
                unitPrice = 100.0,
                quantity = 1.0,
                gstRatePercent = 5.0
            )
        )
        return true
    }

    fun resetForNewBill() {
        _customerName.value = "Walk-in Customer"
        _customerPhone.value = ""
        _customerGstin.value = ""
        _selectedStatus.value = InvoiceStatus.PAID
        _paidAmount.value = ""
        _selectedPaymentMode.value = PaymentMode.UPI
        _lineItems.value = emptyList()
        _discountState.value = InvoiceDiscountState()
    }

    fun buildCurrentInvoice(): Invoice {
        val parsedPaid = _paidAmount.value.toDoubleOrNull() ?: 0.0
        val disc = _discountState.value
        return createInvoiceUseCase.buildInvoice(
            company = _activeCompany.value,
            invoiceNumber = _invoiceNumber.value,
            customerName = _customerName.value,
            customerPhone = _customerPhone.value,
            items = _lineItems.value,
            isInterState = isInterstate.value,
            status = _selectedStatus.value,
            paymentMode = _selectedPaymentMode.value,
            paidAmount = parsedPaid,
            customerGstin = _customerGstin.value,
            customerState = _customerState.value,
            discountType = disc.discountType,
            discountMode = disc.discountMode,
            discountValue = disc.discountValue,
            isDiscountBeforeTax = disc.isBeforeTax,
            godownId = if (_activeCompany.value.multiGodownEnabled) _selectedGodownId.value else null
        )
    }

    private val _quotationDocType = MutableStateFlow("quotation") // "quotation" | "proforma"
    val quotationDocType: StateFlow<String> = _quotationDocType.asStateFlow()

    private val _selectedPartyId = MutableStateFlow(0L)
    val selectedPartyId: StateFlow<Long> = _selectedPartyId.asStateFlow()

    private val _supplierInvoiceNo = MutableStateFlow("")
    val supplierInvoiceNo: StateFlow<String> = _supplierInvoiceNo.asStateFlow()

    private val _originalInvoiceId = MutableStateFlow<Long?>(null)
    val originalInvoiceId: StateFlow<Long?> = _originalInvoiceId.asStateFlow()

    private val _originalInvoiceNumber = MutableStateFlow("")
    val originalInvoiceNumber: StateFlow<String> = _originalInvoiceNumber.asStateFlow()

    private val _returnReason = MutableStateFlow("Defective / Damaged")
    val returnReason: StateFlow<String> = _returnReason.asStateFlow()

    private val _remarks = MutableStateFlow("")
    val remarks: StateFlow<String> = _remarks.asStateFlow()

    val availableReturnReasons = listOf(
        "Defective / Damaged",
        "Wrong Item Sent",
        "Customer Dissatisfied",
        "Order Cancelled / Returned",
        "Rate Difference / Pricing Error",
        "Other"
    )

    @OptIn(ExperimentalCoroutinesApi::class)
    val pastInvoices: StateFlow<List<InvoiceEntity>> = _activeCompany
        .flatMapLatest { company ->
            billingRepository.getInvoicesForCompany(company.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setSupplierInvoiceNo(no: String) {
        _supplierInvoiceNo.value = no
    }

    fun setReturnReason(reason: String) {
        _returnReason.value = reason
    }

    fun setRemarks(rem: String) {
        _remarks.value = rem
    }

    fun selectInvoiceForReturn(invoice: InvoiceEntity) {
        _originalInvoiceId.value = invoice.id
        _originalInvoiceNumber.value = invoice.invoiceNumber
        _customerName.value = invoice.customerName
        _customerPhone.value = invoice.customerPhone
        viewModelScope.launch {
            val cust = customerRepository.resolveCustomer(_activeCompany.value.id, invoice.customerName, invoice.customerPhone)
            if (cust != null) {
                _customerGstin.value = cust.gstin
                _customerState.value = cust.state
            }
        }
        val items = DocumentItemParser.parseLineItems(
            itemsJson = invoice.itemsJson,
            itemsSummary = invoice.itemsSummary,
            defaultSubtotal = invoice.subtotal,
            catalogProducts = catalogProducts.value
        )
        if (items.isNotEmpty()) {
            _lineItems.value = items
        }
    }

    fun setQuotationDocType(type: String) {
        val normalized = if (type == "proforma") "proforma" else "quotation"
        _quotationDocType.value = normalized
        if (_documentMode.value == DocumentMode.QUOTATION) {
            viewModelScope.launch {
                val company = _activeCompany.value
                _invoiceNumber.value = quotationRepository?.getNextQuotationNumber(company.id, normalized)
                    ?: "${if (normalized == "proforma") "PI" else "EST"}-0001"
            }
        }
    }

    fun setDocumentMode(mode: DocumentMode, skipNextNumberFetch: Boolean = false) {
        _documentMode.value = mode
        if (skipNextNumberFetch) return
        viewModelScope.launch {
            val company = companyRepository.getActiveCompany()
            _activeCompany.value = company
            when (mode) {
                DocumentMode.INVOICE -> {
                    _invoiceNumber.value = billingRepository.getNextInvoiceNumber(company.id)
                }
                DocumentMode.QUOTATION -> {
                    val docType = _quotationDocType.value
                    _invoiceNumber.value = quotationRepository?.getNextQuotationNumber(company.id, docType)
                        ?: "${if (docType == "proforma") "PI" else "EST"}-0001"
                }
                DocumentMode.PURCHASE -> {
                    _invoiceNumber.value = purchaseRepository?.getNextPurchaseNumber(company.id)
                        ?: "PUR-${(currentEpochMillis() % 10000).toString().padStart(4, '0')}"
                    if (_customerName.value == "Walk-in Customer") {
                        _customerName.value = ""
                    }
                }
                DocumentMode.SALES_RETURN -> {
                    _invoiceNumber.value = creditNoteRepository?.getNextCreditNoteNumber(company.id)
                        ?: "CN-${(currentEpochMillis() % 10000).toString().padStart(4, '0')}"
                    if (_customerName.value == "Walk-in Customer") {
                        _customerName.value = ""
                    }
                }
            }
        }
    }

    private var pendingStorefrontOrderId: Long = 0L

    fun loadFromStorefrontOrder(storefrontOrderId: Long) {
        if (storefrontOrderId <= 0L) return
        pendingStorefrontOrderId = storefrontOrderId
        viewModelScope.launch {
            val detail = billingRepository.fetchStorefrontOrderDetail(storefrontOrderId).getOrNull() ?: return@launch
            if (_customerName.value.isBlank() || _customerName.value == "Walk-in Customer") {
                if (detail.customerName.isNotBlank()) _customerName.value = detail.customerName
            }
            if (_customerPhone.value.isBlank() && detail.customerPhone.isNotBlank()) {
                _customerPhone.value = detail.customerPhone
            }
            val notePrefix = "Storefront Order ${detail.inquiryNumber.ifBlank { "#${detail.id}" }}"
            val extraNote = detail.notes?.takeIf { it.isNotBlank() } ?: detail.customerNotes?.takeIf { it.isNotBlank() }
            _remarks.value = listOfNotNull(notePrefix, extraNote).joinToString(" • ")

            val catalog = catalogProducts.value
            val mappedItems = detail.items.mapIndexed { idx, sfItem ->
                val matchedProd = catalog.firstOrNull {
                    (sfItem.productId != null && sfItem.productId > 0L && it.id == sfItem.productId) ||
                    it.name.equals(sfItem.productName, ignoreCase = true)
                }
                val qty = sfItem.quantity.coerceAtLeast(0.001)
                LineItem(
                    itemId = matchedProd?.id ?: sfItem.productId ?: (currentEpochMillis() + idx),
                    sku = matchedProd?.hsnCode.orEmpty(),
                    title = sfItem.productName.ifBlank { matchedProd?.name ?: "Item" },
                    unitPrice = if (sfItem.unitPrice > 0.0) sfItem.unitPrice else (matchedProd?.defaultPrice ?: 0.0),
                    quantity = qty,
                    gstRatePercent = matchedProd?.gstRate ?: 0.0,
                    isTaxIncluded = matchedProd?.isTaxIncluded ?: false,
                    unit = matchedProd?.unit?.ifBlank { "PCS" } ?: "PCS"
                )
            }
            if (mappedItems.isNotEmpty()) {
                _lineItems.value = mappedItems
            }
        }
    }

    fun loadDocumentForEdit(docType: String, docId: Long) {
        viewModelScope.launch {
            if (docType.equals("quotation", ignoreCase = true)) {
                _documentMode.value = DocumentMode.QUOTATION
                val quote = quotationRepository?.getQuotationById(docId)
                if (quote != null) {
                    editingQuotationId = quote.id
                    editingQuotationOriginal = quote
                    _quotationDocType.value = quote.docType
                    _invoiceNumber.value = quote.quotationNumber
                    _customerName.value = quote.customerName
                    _customerPhone.value = quote.customerPhone
                    val items = DocumentItemParser.parseLineItems(
                        itemsJson = quote.itemsJson,
                        itemsSummary = quote.itemsSummary,
                        defaultSubtotal = quote.subtotal,
                        catalogProducts = catalogProducts.value
                    )
                    if (items.isNotEmpty()) {
                        _lineItems.value = items
                    }
                    _discountState.value = InvoiceDiscountState()
                    val cust = customerRepository.resolveCustomer(_activeCompany.value.id, quote.customerName, quote.customerPhone)
                    if (cust != null) {
                        _customerGstin.value = cust.gstin
                        _customerState.value = cust.state
                    }
                }
            } else if (docType.equals("purchase", ignoreCase = true)) {
                _documentMode.value = DocumentMode.PURCHASE
                val pur = purchaseRepository?.getPurchaseById(docId)
                if (pur != null) {
                    editingPurchaseId = pur.id
                    editingPurchaseOriginal = pur
                    _invoiceNumber.value = pur.supplierInvoiceNo.ifBlank { pur.purchaseNumber }
                    _supplierInvoiceNo.value = pur.supplierInvoiceNo
                    _remarks.value = pur.notes
                    val supplier = customerRepository.getSupplierById(pur.supplierId)
                    _customerName.value = supplier?.name ?: "Supplier"
                    _selectedPartyId.value = pur.supplierId
                    _lineItems.value = pur.items.map { pItem ->
                        LineItem(
                            title = pItem.productName,
                            quantity = pItem.quantity.coerceAtLeast(0.001),
                            unitPrice = pItem.unitPrice,
                            gstRatePercent = pItem.gstRate
                        )
                    }
                }
            } else if (docType.equals("credit_note", ignoreCase = true) || docType.equals("sales_return", ignoreCase = true)) {
                _documentMode.value = DocumentMode.SALES_RETURN
                val cn = creditNoteRepository?.getCreditNoteById(docId)
                if (cn != null) {
                    _invoiceNumber.value = cn.creditNoteNumber
                    _customerName.value = cn.customerName
                    _customerPhone.value = cn.customerPhone
                    _originalInvoiceNumber.value = cn.originalInvoiceNumber
                    _returnReason.value = cn.reason
                    val items = DocumentItemParser.parseLineItems(
                        itemsJson = cn.itemsJson,
                        itemsSummary = cn.itemsSummary,
                        defaultSubtotal = cn.subtotal,
                        catalogProducts = catalogProducts.value
                    )
                    if (items.isNotEmpty()) {
                        _lineItems.value = items
                    }
                    _discountState.value = InvoiceDiscountState()
                }
            } else {
                _documentMode.value = DocumentMode.INVOICE
                val inv = billingRepository.getInvoiceById(docId)
                if (inv != null) {
                    editingInvoiceId = inv.id
                    editingIdempotencyKey = inv.idempotencyKey
                    _invoiceNumber.value = inv.invoiceNumber
                    _customerName.value = inv.customerName
                    _customerPhone.value = inv.customerPhone
                    try {
                        _selectedStatus.value = InvoiceStatus.valueOf(inv.status)
                    } catch (_: Exception) {}
                    if (inv.paidAmount > 0.0) {
                        _paidAmount.value = inv.paidAmount.toString()
                    }
                    try {
                        _selectedPaymentMode.value = PaymentMode.valueOf(inv.paymentMode)
                    } catch (_: Exception) {}
                    val items = DocumentItemParser.parseLineItems(
                        itemsJson = inv.itemsJson,
                        itemsSummary = inv.itemsSummary,
                        defaultSubtotal = inv.subtotal,
                        catalogProducts = catalogProducts.value
                    )
                    if (items.isNotEmpty()) {
                        _lineItems.value = items
                    }
                    _discountState.value = InvoiceDiscountState(
                        discountType = inv.discountType,
                        discountMode = inv.discountMode,
                        discountValueText = if (inv.discountValue > 0.0) inv.discountValue.toString().removeSuffix(".0") else "",
                        isBeforeTax = inv.isDiscountBeforeTax
                    )
                    val cust = customerRepository.resolveCustomer(_activeCompany.value.id, inv.customerName, inv.customerPhone)
                    if (cust != null) {
                        _customerGstin.value = cust.gstin
                        _customerState.value = cust.state
                    }
                }
            }
        }
    }

    fun saveInvoice(
        pdfStorage: PdfScratchStorage,
        syncTrigger: BackgroundSyncTrigger? = null,
        isQuotation: Boolean = (_documentMode.value == DocumentMode.QUOTATION),
        onSuccess: (Invoice, String) -> Unit,
        onError: (Throwable) -> Unit
    ) {
        if (_isSaving.value) return
        if (_lineItems.value.isEmpty()) {
            onError(IllegalStateException("Please add at least one product to the document"))
            return
        }
        _isSaving.value = true
        viewModelScope.launch {
            try {
                val company = _activeCompany.value
                val parsedPaid = _paidAmount.value.toDoubleOrNull() ?: 0.0
                val currentMode = _documentMode.value

                when (currentMode) {
                    DocumentMode.PURCHASE -> {
                        val purchaseRepo = purchaseRepository
                            ?: throw IllegalStateException("PurchaseRepository is not provided")

                        val domainItems = _lineItems.value.map { item ->
                            PurchaseItem(
                                productName = item.title,
                                quantity = item.quantity.toDouble(),
                                unitPrice = item.baseUnitPrice,
                                gstRate = item.gstRatePercent
                            )
                        }

                        val payStatus = when (_selectedStatus.value) {
                            InvoiceStatus.PAID -> "paid"
                            InvoiceStatus.PARTIAL -> "partially_paid"
                            else -> "unpaid"
                        }
                        val payMethod = com.digitalchopda.shared.network.normalizeServerPaymentMode(_selectedPaymentMode.value.name)

                        val suppInv = _supplierInvoiceNo.value.trim().ifBlank { _invoiceNumber.value }
                        val isPurchaseEdit = editingPurchaseId > 0L
                        val origPurchase = editingPurchaseOriginal
                        val serverPurId = origPurchase?.let { purchaseRepo.getServerPurchaseId(it.id) }
                        val purchaseId: Long = if (isPurchaseEdit && serverPurId != null && serverPurId > 0L) {
                            val contactServerId = customerRepository.resolveContactServerId(_selectedPartyId.value)
                            val req = com.digitalchopda.shared.network.ApiCreatePurchaseRequest(
                                contactId = contactServerId,
                                supplierInvoiceNo = suppInv,
                                paymentStatus = payStatus,
                                paymentMethod = payMethod,
                                paidAmount = parsedPaid,
                                items = domainItems.map { item ->
                                    com.digitalchopda.shared.network.ApiPurchaseItemRequest(
                                        productName = item.productName,
                                        quantity = item.quantity,
                                        unitPrice = item.unitPrice,
                                        gstRate = item.gstRate
                                    )
                                },
                                notes = _remarks.value,
                                godownId = if (company.multiGodownEnabled) _selectedGodownId.value else origPurchase.godownId
                            )
                            val updateRes = purchaseRepo.updatePurchaseRemote(serverPurId, req)
                            if (updateRes.isFailure) {
                                throw updateRes.exceptionOrNull() ?: RuntimeException("Failed to update purchase")
                            }
                            try { purchaseRepo.syncPurchasesWithServer(company.id) } catch (_: Exception) {}
                            editingPurchaseId
                        } else {
                            val recordRes = purchaseRepo.recordPurchase(
                                companyId = company.id,
                                supplierId = _selectedPartyId.value,
                                supplierInvoiceNo = suppInv,
                                items = domainItems,
                                paymentStatus = payStatus,
                                paymentMethod = payMethod,
                                notes = _remarks.value,
                                paidAmount = parsedPaid,
                                godownId = if (company.multiGodownEnabled) _selectedGodownId.value else null
                            )
                            if (recordRes.isFailure) {
                                throw recordRes.exceptionOrNull() ?: RuntimeException("Failed to record purchase")
                            }
                            recordRes.getOrNull() ?: 0L
                        }
                        editingPurchaseId = 0L
                        editingPurchaseOriginal = null
                        val purchaseInvoice = createInvoiceUseCase.buildInvoice(
                            company = company,
                            invoiceNumber = suppInv,
                            customerName = _customerName.value.ifBlank { "Supplier" },
                            customerPhone = _customerPhone.value,
                            items = _lineItems.value,
                            isInterState = isInterstate.value,
                            status = _selectedStatus.value,
                            paymentMode = _selectedPaymentMode.value,
                            paidAmount = parsedPaid,
                            godownId = if (company.multiGodownEnabled) _selectedGodownId.value else null
                        ).copy(id = purchaseId)

                        val pdfPath = withContext(Dispatchers.Default) {
                            pdfStorage.generateOfflineInvoicePdf(company, purchaseInvoice) ?: ""
                        }
                        _isSaving.value = false
                        onSuccess(purchaseInvoice, pdfPath)
                    }

                    DocumentMode.SALES_RETURN -> {
                        val creditNoteRepo = creditNoteRepository
                            ?: throw IllegalStateException("CreditNoteRepository is not provided")

                        val calc = createInvoiceUseCase.calculateTaxes(_lineItems.value, isInterState = isInterstate.value, autoRoundOff = false)
                        val subtotal = calc.subtotal
                        val totalTax = calc.totalTax
                        val grandRefundTotal = calc.grandTotal
                        val summary = _lineItems.value.joinToString(", ") { "${it.title} (x${com.digitalchopda.shared.domain.model.formatQuantity(it.quantity)})" }
                        val itemsJson = DocumentItemParser.toJson(_lineItems.value)

                        val entity = CreditNoteEntity(
                            companyId = company.id,
                            creditNoteNumber = _invoiceNumber.value.trim().ifBlank { "CN-0001" },
                            customerName = _customerName.value.ifBlank { "Customer" },
                            customerPhone = _customerPhone.value,
                            orderId = _originalInvoiceId.value,
                            originalInvoiceNumber = _originalInvoiceNumber.value,
                            reason = _returnReason.value,
                            itemsSummary = summary,
                            itemsJson = itemsJson,
                            subtotal = subtotal,
                            taxAmount = totalTax,
                            totalAmount = grandRefundTotal,
                            notes = _remarks.value.trim(),
                            godownId = if (company.multiGodownEnabled) _selectedGodownId.value else null,
                            status = "ACTIVE"
                        )

                        val newId = creditNoteRepo.createCreditNote(entity)
                        val savedEntity = entity.copy(id = newId)

                        var resolvedServerCnId = savedEntity.serverCreditNoteId
                        val pdfFile = withContext(Dispatchers.Default) {
                            val syncedEntity = try {
                                kotlinx.coroutines.withTimeoutOrNull(5000L) {
                                    creditNoteRepo.syncCreditNoteById(newId).getOrNull()
                                }
                            } catch (_: Exception) { null }
                            val serverCnId = syncedEntity?.serverCreditNoteId
                            resolvedServerCnId = serverCnId ?: savedEntity.serverCreditNoteId
                            val backendPdf = if (serverCnId != null && serverCnId > 0L) {
                                try {
                                    creditNoteRepo.downloadBackendCreditNotePdf(
                                        creditNoteId = serverCnId,
                                        filename = "CreditNote_${syncedEntity.creditNoteNumber.replace('/', '_')}.pdf"
                                    )
                                } catch (_: Exception) { null }
                            } else null
                            backendPdf ?: pdfStorage.generateOfflineCreditNotePdf(company, savedEntity, _lineItems.value) ?: ""
                        }

                        val returnInvoice = createInvoiceUseCase.buildInvoice(
                            company = company,
                            invoiceNumber = savedEntity.creditNoteNumber,
                            customerName = savedEntity.customerName,
                            customerPhone = savedEntity.customerPhone,
                            items = _lineItems.value,
                            isInterState = isInterstate.value,
                            status = InvoiceStatus.UNPAID,
                            paymentMode = PaymentMode.CASH,
                            paidAmount = 0.0
                        ).copy(id = newId, serverOrderId = resolvedServerCnId)
                        _isSaving.value = false
                        onSuccess(returnInvoice, pdfFile)
                    }

                    DocumentMode.QUOTATION -> {
                        val disc = _discountState.value
                        val invoice = createInvoiceUseCase.buildInvoice(
                            company = company,
                            invoiceNumber = _invoiceNumber.value,
                            customerName = _customerName.value,
                            customerPhone = _customerPhone.value,
                            items = _lineItems.value,
                            isInterState = isInterstate.value,
                            status = _selectedStatus.value,
                            paymentMode = _selectedPaymentMode.value,
                            paidAmount = parsedPaid,
                            customerGstin = _customerGstin.value,
                            customerState = _customerState.value,
                            discountType = disc.discountType,
                            discountMode = disc.discountMode,
                            discountValue = disc.discountValue,
                            isDiscountBeforeTax = disc.isBeforeTax,
                            godownId = if (company.multiGodownEnabled) _selectedGodownId.value else null
                        )
                        val cleanNumber = invoice.invoiceNumber.replace(com.digitalchopda.shared.util.PhoneSanitizer.SANITIZE_FILENAME_REGEX, "_")
                        val summary = invoice.items.joinToString(", ") { "${it.title} (x${com.digitalchopda.shared.domain.model.formatQuantity(it.quantity)})" }
                        val itemsJson = DocumentItemParser.toJson(invoice.items)
                        val qDocType = _quotationDocType.value
                        val proformaNum = if (qDocType == "proforma") invoice.invoiceNumber else null
                        val isQuotationEdit = editingQuotationId > 0L
                        val existingQuote = editingQuotationOriginal
                        val serverQId = existingQuote?.serverQuotationId
                        val quotationRes = if (isQuotationEdit && serverQId != null && serverQId > 0L) {
                            billingRepository.updateAndDispatchQuotation(
                                serverQuotationId = serverQId,
                                invoice = invoice,
                                docType = qDocType,
                                proformaNumber = proformaNum
                            )
                        } else {
                            billingRepository.saveAndDispatchQuotation(
                                company = company,
                                invoice = invoice,
                                docType = qDocType,
                                proformaNumber = proformaNum
                            )
                        }
                        val qId = quotationRes.getOrNull() ?: serverQId
                        val quotationEntity = QuotationEntity(
                            id = if (isQuotationEdit) editingQuotationId else 0L,
                            companyId = company.id,
                            quotationNumber = invoice.invoiceNumber,
                            docType = qDocType,
                            proformaNumber = proformaNum,
                            customerName = invoice.customerName,
                            customerPhone = invoice.customerPhone,
                            itemsSummary = summary,
                            itemsJson = itemsJson,
                            subtotal = invoice.subtotal,
                            taxAmount = invoice.cgst + invoice.sgst + invoice.igst,
                            grandTotal = invoice.grandTotal,
                            status = existingQuote?.status ?: "PENDING",
                            syncStatus = if (qId != null && qId > 0) "SYNCED" else "PENDING_SYNC",
                            serverQuotationId = qId
                        )
                        val localQuotationId = if (isQuotationEdit) {
                            quotationRepository?.updateQuotation(quotationEntity)
                            editingQuotationId
                        } else {
                            quotationRepository?.createQuotation(quotationEntity) ?: 0L
                        }
                        editingQuotationId = 0L
                        editingQuotationOriginal = null

                        val pdfFile = withContext(Dispatchers.Default) {
                            val backendPdf = if (qId != null && qId > 0L) {
                                try {
                                    billingRepository.downloadBackendQuotationPdf(
                                        quotationId = qId,
                                        filename = "Quotation_${cleanNumber}.pdf"
                                    )
                                } catch (_: Exception) { null }
                            } else null
                            backendPdf ?: pdfStorage.generateOfflineQuotationPdf(
                                company = company,
                                quotation = quotationEntity.copy(id = localQuotationId),
                                items = _lineItems.value
                            ) ?: ""
                        }

                        val syncedInvoice = invoice.copy(
                            id = localQuotationId,
                            serverOrderId = qId,
                            syncStatus = if (qId != null && qId > 0) SyncStatus.SYNCED else SyncStatus.PENDING_SYNC
                        )
                        _isSaving.value = false
                        if (qId == null) {
                            try {
                                syncTrigger?.triggerImmediateSync()
                            } catch (_: Exception) {}
                        }
                        onSuccess(syncedInvoice, pdfFile)
                    }

                    DocumentMode.INVOICE -> {
                        if (editingInvoiceId > 0L && _invoiceNumber.value.isBlank()) {
                            throw IllegalStateException("Invoice number cannot be empty")
                        }
                        val disc = _discountState.value
                        val builtInvoice = createInvoiceUseCase.buildInvoice(
                            company = company,
                            invoiceNumber = _invoiceNumber.value,
                            customerName = _customerName.value,
                            customerPhone = _customerPhone.value,
                            items = _lineItems.value,
                            isInterState = isInterstate.value,
                            status = _selectedStatus.value,
                            paymentMode = _selectedPaymentMode.value,
                            paidAmount = parsedPaid,
                            customerGstin = _customerGstin.value,
                            customerState = _customerState.value,
                            discountType = disc.discountType,
                            discountMode = disc.discountMode,
                            discountValue = disc.discountValue,
                            isDiscountBeforeTax = disc.isBeforeTax,
                            godownId = if (company.multiGodownEnabled) _selectedGodownId.value else null
                        )
                        val isEditFlow = editingInvoiceId > 0L
                        val invoice = if (isEditFlow) {
                            builtInvoice.copy(
                                id = editingInvoiceId,
                                idempotencyKey = editingIdempotencyKey ?: builtInvoice.idempotencyKey
                            )
                        } else {
                            builtInvoice
                        }
                        val cleanNumber = invoice.invoiceNumber.replace(com.digitalchopda.shared.util.PhoneSanitizer.SANITIZE_FILENAME_REGEX, "_")
                        val saveResult = billingRepository.saveAndDispatchInvoice(
                            company = company,
                            invoice = invoice,
                            applyAvailableCredits = _applyAvailableCredits.value
                        )
                        if (saveResult.isFailure) {
                            throw (saveResult.exceptionOrNull() ?: IllegalStateException("Failed to save invoice"))
                        }
                        val savedEntity = saveResult.getOrNull()
                        editingInvoiceId = 0L
                        editingIdempotencyKey = null

                        val pdfFile = withContext(Dispatchers.Default) {
                            val srvOrderId = savedEntity?.serverOrderId
                            val backendPdf = if (srvOrderId != null && srvOrderId > 0L) {
                                try {
                                    billingRepository.downloadBackendInvoicePdf(
                                        backendOrderId = srvOrderId,
                                        filename = "Invoice_$cleanNumber.pdf"
                                    )
                                } catch (_: Exception) { null }
                            } else null
                            backendPdf ?: pdfStorage.generateOfflineInvoicePdf(company, invoice) ?: ""
                        }

                        // Refresh next invoice number for subsequent bills
                        _invoiceNumber.value = billingRepository.getNextInvoiceNumber(company.id)

                        val syncedInvoice = invoice.copy(
                            id = savedEntity?.id ?: 0L,
                            serverOrderId = savedEntity?.serverOrderId,
                            syncStatus = if (savedEntity?.serverOrderId != null) SyncStatus.SYNCED else SyncStatus.PENDING_SYNC
                        )

                        val linkedSfId = pendingStorefrontOrderId
                        val srvIdForLink = savedEntity?.serverOrderId ?: 0L
                        if (linkedSfId > 0L && srvIdForLink > 0L) {
                            pendingStorefrontOrderId = 0L
                            viewModelScope.launch(Dispatchers.Default) {
                                try {
                                    billingRepository.markStorefrontOrderConverted(linkedSfId, srvIdForLink)
                                } catch (_: Exception) {}
                            }
                        }

                        if (syncedInvoice.serverOrderId == null) {
                            try {
                                syncTrigger?.triggerImmediateSync()
                            } catch (_: Exception) {}
                        }

                        // Proactively pull latest authoritative state in background
                        viewModelScope.launch(Dispatchers.Default) {
                            try {
                                billingRepository.syncInvoicesWithServer(company.id)
                                customerRepository.syncContactsWithServer(company.id)
                                productRepository?.syncProductsWithServer(company.id)
                            } catch (e: Exception) {
                                platformLog("w", "InvoiceViewModel", "Post-invoice background refresh issue: ${e.message}")
                            }
                        }
                        _isSaving.value = false
                        onSuccess(syncedInvoice, pdfFile)
                    }
                }
            } catch (e: Throwable) {
                _isSaving.value = false
                onError(e)
            }
        }
    }
}