package com.digitalchopda.shared.presentation.scan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.digitalchopda.shared.ChopdaAppContainer
import com.digitalchopda.shared.ScanPickedFile
import com.digitalchopda.shared.currentEpochMillis
import com.digitalchopda.shared.generateUuid
import com.digitalchopda.shared.getDevicePlatformKey
import com.digitalchopda.shared.data.local.entity.SupplierEntity
import com.digitalchopda.shared.domain.model.Invoice
import com.digitalchopda.shared.domain.model.InvoiceStatus
import com.digitalchopda.shared.domain.model.LineItem
import com.digitalchopda.shared.domain.model.PaymentMode
import com.digitalchopda.shared.domain.model.Product
import com.digitalchopda.shared.domain.model.PurchaseItem
import com.digitalchopda.shared.domain.model.SyncStatus
import com.digitalchopda.shared.network.ApiAiCreditsDto
import com.digitalchopda.shared.network.ApiAiScanResponse
import com.digitalchopda.shared.network.ApiExpenseRequest
import com.digitalchopda.shared.network.ApiScanCatalogItemDto
import com.digitalchopda.shared.network.ApiScanExpenseCategoryOption
import com.digitalchopda.shared.network.ApiScanExpenseDto
import com.digitalchopda.shared.network.ApiScanItemDto
import com.digitalchopda.shared.network.ApiVoiceDraftItem
import com.digitalchopda.shared.network.ApiVoiceDraftState
import com.digitalchopda.shared.network.ApiVoiceWarning
import com.digitalchopda.shared.network.ApiVoiceWarningCandidate
import com.digitalchopda.shared.network.InstantNetworkSyncMonitor
import com.digitalchopda.shared.network.extractApiError
import com.digitalchopda.shared.presentation.voice.VoiceDraftHandoff
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.round

enum class ScanDocMode(
    val apiMode: String,
    val label: String,
    val shortLabel: String,
    val hint: String
) {
    SALES_BILL(
        apiMode = "sales_bill",
        label = "Sales Parchi",
        shortLabel = "Sales",
        hint = "Handwritten slip or printed bill → Invoice or Edit with Voice"
    ),
    PURCHASE(
        apiMode = "purchase",
        label = "Purchase Bill",
        shortLabel = "Purchase",
        hint = "Supplier GST invoice → Inward stock, GSTIN & ITC check"
    ),
    EXPENSE(
        apiMode = "expense",
        label = "Expense",
        shortLabel = "Expense",
        hint = "Fuel, utility or kirana receipt → Auto category & Sec 17(5)"
    ),
    CATALOG(
        apiMode = "catalog",
        label = "Catalog PDF",
        shortLabel = "Catalog",
        hint = "Rate card or price list → Bulk items with price-diff radar"
    );

    companion object {
        fun fromApiMode(raw: String?): ScanDocMode =
            entries.firstOrNull { it.apiMode.equals(raw, ignoreCase = true) } ?: SALES_BILL
    }
}

data class ScanSaveOutcome(
    val title: String,
    val subtitle: String,
    val mode: ScanDocMode
)

data class ScanSlipUiState(
    val mode: ScanDocMode = ScanDocMode.SALES_BILL,
    val scanSessionId: String = generateUuid(),
    val attachedFiles: List<ScanPickedFile> = emptyList(),
    val isScanning: Boolean = false,
    val isSaving: Boolean = false,
    val isOffline: Boolean = false,
    val maxPages: Int = 4,
    val aiCredits: ApiAiCreditsDto? = null,
    val lastCreditsUsed: Int? = null,
    val isOutOfCredits: Boolean = false,
    val isDailyAiLimitHit: Boolean = false,
    val result: ApiAiScanResponse? = null,
    // Editable copies derived from result for instant review edits
    val partyName: String = "",
    val partyPhone: String = "",
    val partyGstin: String = "",
    val matchedContactId: Long? = null,
    val docNumber: String = "",
    val docDate: String = "",
    val taxMode: String = "split",
    val paymentStatus: String = "pending",
    val paymentMethod: String = "cash",
    val items: List<ApiScanItemDto> = emptyList(),
    val expenseDraft: ApiScanExpenseDto? = null,
    val expenseCategories: List<ApiScanExpenseCategoryOption> = emptyList(),
    val selectedCategoryId: Long? = null,
    val catalogItems: List<ApiScanCatalogItemDto> = emptyList(),
    val selectedCatalogIndices: Set<Int> = emptySet(),
    val warnings: List<ApiVoiceWarning> = emptyList(),
    val error: String? = null,
    val saveOutcome: ScanSaveOutcome? = null
)

class ScanSlipViewModel(
    private val container: ChopdaAppContainer,
    initialMode: String = "sales_bill"
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        ScanSlipUiState(
            mode = ScanDocMode.fromApiMode(initialMode),
            isOffline = !InstantNetworkSyncMonitor.isOnline.value
        )
    )
    val uiState: StateFlow<ScanSlipUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            InstantNetworkSyncMonitor.isOnline.collect { online ->
                _uiState.update { it.copy(isOffline = !online) }
            }
        }
        viewModelScope.launch {
            runCatching { container.apiService.getAiScanStatus() }.getOrNull()?.body()?.let { st ->
                _uiState.update {
                    it.copy(
                        maxPages = st.maxPages.coerceIn(1, 6),
                        aiCredits = st.aiCredits ?: it.aiCredits,
                        isOutOfCredits = st.aiCredits?.isExhausted == true
                    )
                }
            }
        }
    }

    fun selectMode(mode: ScanDocMode) {
        if (_uiState.value.isScanning || _uiState.value.isSaving) return
        _uiState.update {
            it.copy(
                mode = mode,
                result = null,
                items = emptyList(),
                expenseDraft = null,
                catalogItems = emptyList(),
                selectedCatalogIndices = emptySet(),
                warnings = emptyList(),
                error = null,
                saveOutcome = null
            )
        }
    }

    fun addFile(file: ScanPickedFile) {
        val current = _uiState.value
        if (current.attachedFiles.size >= current.maxPages) {
            _uiState.update { it.copy(error = "Maximum ${current.maxPages} pages per scan.") }
            return
        }
        _uiState.update {
            it.copy(
                attachedFiles = it.attachedFiles + file,
                error = null
            )
        }
    }

    fun removeFile(index: Int) {
        _uiState.update { cur ->
            if (index !in cur.attachedFiles.indices) cur
            else cur.copy(attachedFiles = cur.attachedFiles.toMutableList().apply { removeAt(index) })
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun reportError(message: String) {
        _uiState.update { it.copy(error = message) }
    }

    fun startNewScan() {
        _uiState.update {
            ScanSlipUiState(
                mode = it.mode,
                isOffline = it.isOffline,
                maxPages = it.maxPages
            )
        }
    }

    fun runScan() {
        val cur = _uiState.value
        if (cur.isScanning) return
        if (cur.isOffline) {
            _uiState.update { it.copy(error = "AI bill scanning needs an internet connection.") }
            return
        }
        if (cur.attachedFiles.isEmpty()) {
            _uiState.update { it.copy(error = "Capture a bill photo or pick a PDF first.") }
            return
        }

        _uiState.update { it.copy(isScanning = true, error = null, saveOutcome = null) }
        viewModelScope.launch {
            val source = if (getDevicePlatformKey() == "ios") "ios_app" else "android_apk"
            val res = runCatching {
                container.apiService.scanDocument(
                    mode = cur.mode.apiMode,
                    files = cur.attachedFiles,
                    voiceSessionId = cur.scanSessionId,
                    source = source
                )
            }
            res.onSuccess { envelope ->
                val data = envelope.body()
                if (envelope.isSuccessful && data != null && data.success) {
                    applyScanResult(data)
                } else {
                    val isDailyLimit = envelope.statusCode == 429 &&
                        (data?.code == "AI_DAILY_LIMIT_REACHED" || envelope.errorText?.contains("AI_DAILY_LIMIT_REACHED") == true)
                    val isQuotaHit = (envelope.statusCode == 402 &&
                        (data?.code == "AI_CREDITS_EXHAUSTED" || envelope.errorText?.contains("AI_CREDITS_EXHAUSTED") == true)) ||
                        isDailyLimit
                    val msg = if (isDailyLimit) {
                        "Daily AI limit reached. Manual entry remains unlimited. Resets at midnight IST."
                    } else if (isQuotaHit) {
                        "AI usage limit reached. Manual entry remains unlimited."
                    } else {
                        data?.error ?: extractApiError(
                            envelope.errorText,
                            when (envelope.statusCode) {
                                402 -> "AI usage limit reached. Manual entry remains unlimited."
                                429 -> "Daily AI limit reached. Manual entry remains unlimited. Resets at midnight IST."
                                else -> "Could not extract data from this image. Try a clearer photo."
                            }
                        )
                    }
                    _uiState.update {
                        it.copy(
                            isScanning = false,
                            error = msg,
                            aiCredits = data?.aiCredits ?: it.aiCredits,
                            isOutOfCredits = isQuotaHit || data?.aiCredits?.isExhausted == true,
                            isDailyAiLimitHit = isDailyLimit || data?.aiCredits?.isDailyLimitReached == true
                        )
                    }
                    if (isQuotaHit) {
                        runCatching { container.apiService.getAiScanStatus() }.getOrNull()?.body()?.aiCredits?.let { cr ->
                            _uiState.update { it.copy(aiCredits = cr, isOutOfCredits = cr.isExhausted) }
                        }
                    }
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isScanning = false,
                        error = err.message ?: "Scan failed. Please try again."
                    )
                }
            }
        }
    }

    private fun applyScanResult(data: ApiAiScanResponse) {
        val p = if (data.mode == "purchase") data.supplier else data.party
        val defaultCatalogSelection = data.catalogItems.mapIndexedNotNull { idx, item ->
            if (!item.alreadyExists) idx else null
        }.toSet()
        _uiState.update { cur ->
            cur.copy(
                isScanning = false,
                result = data,
                aiCredits = data.aiCredits ?: cur.aiCredits,
                lastCreditsUsed = data.aiCredits?.used,
                isOutOfCredits = data.aiCredits?.isExhausted == true,
                partyName = p?.name.orEmpty(),
                partyPhone = p?.phone.orEmpty(),
                partyGstin = p?.gstin.orEmpty(),
                matchedContactId = p?.matchedContactId,
                docNumber = data.docNumber.orEmpty(),
                docDate = data.docDate.orEmpty(),
                taxMode = data.taxMode,
                paymentStatus = data.paymentStatus,
                paymentMethod = data.paymentMethod,
                items = data.items,
                expenseDraft = data.expense,
                expenseCategories = data.categories,
                selectedCategoryId = data.expense?.suggestedCategoryId,
                catalogItems = data.catalogItems,
                selectedCatalogIndices = defaultCatalogSelection,
                warnings = data.warnings,
                error = null
            )
        }
        container.soundEffectsDriver.playSuccess()
    }

    fun adjustItemQty(index: Int, delta: Double) {
        _uiState.update { cur ->
            val list = cur.items.toMutableList()
            val item = list.getOrNull(index) ?: return@update cur
            val next = (round((item.quantity + delta) * 100.0) / 100.0).coerceAtLeast(0.5)
            list[index] = item.copy(quantity = next)
            cur.copy(items = list)
        }
    }

    fun updateItem(index: Int, updated: ApiScanItemDto) {
        _uiState.update { cur ->
            val list = cur.items.toMutableList()
            if (index !in list.indices) return@update cur
            list[index] = updated
            cur.copy(items = list)
        }
    }

    fun removeItem(index: Int) {
        _uiState.update { cur ->
            if (index !in cur.items.indices) return@update cur
            cur.copy(items = cur.items.toMutableList().apply { removeAt(index) })
        }
    }

    fun resolveAmbiguousProduct(warning: ApiVoiceWarning, candidate: ApiVoiceWarningCandidate) {
        val targetLine = warning.lineNo ?: return
        _uiState.update { cur ->
            val updatedItems = cur.items.map { item ->
                if (item.lineNo == targetLine) {
                    item.copy(
                        productId = candidate.id,
                        productName = candidate.name,
                        unitPrice = candidate.defaultPrice ?: item.unitPrice,
                        gstRate = candidate.gstRate ?: item.gstRate,
                        matchSource = "catalog"
                    )
                } else item
            }
            cur.copy(
                items = updatedItems,
                warnings = cur.warnings.filterNot { it === warning }
            )
        }
    }

    fun resolveAmbiguousParty(warning: ApiVoiceWarning, candidate: ApiVoiceWarningCandidate) {
        _uiState.update { cur ->
            cur.copy(
                matchedContactId = candidate.id,
                partyName = candidate.name,
                partyPhone = candidate.phone ?: cur.partyPhone,
                warnings = cur.warnings.filterNot { it === warning }
            )
        }
    }

    fun updateExpenseField(transform: (ApiScanExpenseDto) -> ApiScanExpenseDto) {
        _uiState.update { cur ->
            val exp = cur.expenseDraft ?: ApiScanExpenseDto()
            cur.copy(expenseDraft = transform(exp))
        }
    }

    fun selectExpenseCategory(catId: Long?, catName: String) {
        _uiState.update { cur ->
            cur.copy(
                selectedCategoryId = catId,
                expenseDraft = (cur.expenseDraft ?: ApiScanExpenseDto()).copy(
                    suggestedCategoryId = catId,
                    suggestedCategoryName = catName
                )
            )
        }
    }

    fun toggleCatalogItem(index: Int) {
        _uiState.update { cur ->
            val next = cur.selectedCatalogIndices.toMutableSet()
            if (index in next) next.remove(index) else next.add(index)
            cur.copy(selectedCatalogIndices = next)
        }
    }

    fun toggleAllCatalogItems(selectAll: Boolean) {
        _uiState.update { cur ->
            cur.copy(
                selectedCatalogIndices = if (selectAll) cur.catalogItems.indices.toSet() else emptySet()
            )
        }
    }

    fun computedItemsGrandTotal(): Double {
        val cur = _uiState.value
        val sum = cur.items.sumOf { item ->
            val gross = item.quantity * item.unitPrice
            val disc = if (item.discountPercent > 0) gross * (item.discountPercent / 100.0) else item.discountAmount
            val net = (gross - disc).coerceAtLeast(0.0)
            net + net * (item.gstRate / 100.0)
        } + (cur.result?.freightCharges ?: 0.0)
        return round(sum * 100.0) / 100.0
    }

    /**
     * Killer Innovation: Push scanned sales parchi straight into Voice Billing for hands-free tweaks.
     */
    fun handOffToVoiceBilling(): Boolean {
        val cur = _uiState.value
        if (cur.items.isEmpty()) {
            _uiState.update { it.copy(error = "No scanned items to send to Voice Billing.") }
            return false
        }
        val draft = (cur.result?.voiceDraft ?: ApiVoiceDraftState()).copy(
            contactId = cur.matchedContactId,
            customerName = cur.partyName.ifBlank { "Walk-in Customer" },
            phone = cur.partyPhone,
            gstin = cur.partyGstin,
            isWalkIn = cur.matchedContactId == null && cur.partyName.isBlank(),
            taxMode = cur.taxMode,
            paymentStatus = cur.paymentStatus,
            paymentMethod = cur.paymentMethod,
            items = cur.items.map { item ->
                ApiVoiceDraftItem(
                    productId = item.productId,
                    productName = item.productName,
                    quantity = item.quantity.toString().removeSuffix(".0"),
                    unit = item.unit,
                    unitPrice = item.unitPrice.toString(),
                    gstRate = item.gstRate,
                    hsnCode = item.hsnCode,
                    discountPercent = item.discountPercent,
                    discountAmount = item.discountAmount,
                    priceSource = item.matchSource
                )
            }
        )
        VoiceDraftHandoff.put(
            draft = draft,
            note = "Loaded ${draft.items.size} item(s) from AI Scan — speak any edits!",
            sessionId = cur.scanSessionId
        )
        return true
    }

    fun saveReviewedDocument() {
        val cur = _uiState.value
        if (cur.isSaving) return
        when (cur.mode) {
            ScanDocMode.SALES_BILL -> saveSalesInvoice(cur)
            ScanDocMode.PURCHASE -> savePurchaseBill(cur)
            ScanDocMode.EXPENSE -> saveExpenseVoucher(cur)
            ScanDocMode.CATALOG -> importSelectedCatalogItems(cur)
        }
    }

    private fun saveSalesInvoice(cur: ScanSlipUiState) {
        if (cur.items.isEmpty()) {
            _uiState.update { it.copy(error = "Add at least one item to save invoice.") }
            return
        }
        _uiState.update { it.copy(isSaving = true, error = null) }
        viewModelScope.launch {
            val company = runCatching { container.companyRepository.getActiveCompany() }.getOrNull()
            if (company == null) {
                _uiState.update { it.copy(isSaving = false, error = "No active business selected.") }
                return@launch
            }
            val invoiceNumber = cur.docNumber.ifBlank {
                container.billingRepository.getNextInvoiceNumber(company.id)
            }
            val lineItems = cur.items.mapIndexed { idx, item ->
                LineItem(
                    itemId = idx.toLong() + 1L,
                    sku = item.hsnCode,
                    title = item.productName.ifBlank { item.scannedName },
                    quantity = item.quantity,
                    unitPrice = item.unitPrice,
                    gstRatePercent = item.gstRate,
                    isTaxIncluded = item.isTaxInclusive,
                    unit = item.unit.ifBlank { "PCS" },
                    productId = item.productId,
                    discountPercent = item.discountPercent,
                    discountAmount = item.discountAmount
                )
            }
            val subtotal = lineItems.sumOf { item ->
                val gross = item.quantity * item.unitPrice
                val disc = if (item.discountPercent > 0) gross * (item.discountPercent / 100.0) else item.discountAmount
                (gross - disc).coerceAtLeast(0.0)
            }
            val taxAmt = lineItems.sumOf { item ->
                val gross = item.quantity * item.unitPrice
                val disc = if (item.discountPercent > 0) gross * (item.discountPercent / 100.0) else item.discountAmount
                val net = (gross - disc).coerceAtLeast(0.0)
                net * (item.gstRatePercent / 100.0)
            }
            val computed = computedItemsGrandTotal()
            val rounded = round(computed)
            val roundOff = round((rounded - computed) * 100.0) / 100.0
            val isIgst = cur.taxMode.equals("igst", ignoreCase = true)
            val cgst = if (isIgst) 0.0 else round((taxAmt / 2.0) * 100.0) / 100.0
            val sgst = if (isIgst) 0.0 else round((taxAmt - cgst) * 100.0) / 100.0
            val igst = if (isIgst) round(taxAmt * 100.0) / 100.0 else 0.0
            val payMode = when (cur.paymentMethod.lowercase()) {
                "upi", "gpay", "phonepe", "paytm" -> PaymentMode.UPI
                "bank", "bank_transfer", "neft", "rtgs", "imps", "card", "cheque" -> PaymentMode.BANK
                else -> PaymentMode.CASH
            }
            val invStatus = when (cur.paymentStatus.lowercase()) {
                "paid" -> InvoiceStatus.PAID
                "partially_paid", "partial" -> InvoiceStatus.PARTIAL
                else -> InvoiceStatus.UNPAID
            }
            val paidAmt = if (invStatus == InvoiceStatus.PAID) rounded else 0.0
            val invoice = Invoice(
                companyId = company.id,
                invoiceNumber = invoiceNumber,
                customerName = cur.partyName.ifBlank { "Walk-in Customer" },
                customerPhone = cur.partyPhone,
                customerGstin = cur.partyGstin,
                items = lineItems,
                subtotal = round(subtotal * 100.0) / 100.0,
                cgst = cgst,
                sgst = sgst,
                igst = igst,
                roundOff = roundOff,
                grandTotal = rounded,
                paidAmount = paidAmt,
                balanceDue = (rounded - paidAmt).coerceAtLeast(0.0),
                paymentMode = payMode,
                status = invStatus,
                invoiceDate = cur.docDate.ifBlank { null },
                syncStatus = SyncStatus.PENDING_SYNC,
                voiceSessionId = cur.scanSessionId
            )
            container.billingRepository.saveAndDispatchInvoice(company, invoice)
                .onSuccess { entity ->
                    container.soundEffectsDriver.playSuccess()
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            saveOutcome = ScanSaveOutcome(
                                title = "Sales Invoice Saved",
                                subtitle = "${entity.invoiceNumber} · ${invoice.customerName} · ₹${rounded.toInt()}",
                                mode = ScanDocMode.SALES_BILL
                            )
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSaving = false, error = err.message ?: "Failed to save invoice.") }
                }
        }
    }

    private fun savePurchaseBill(cur: ScanSlipUiState) {
        if (cur.items.isEmpty()) {
            _uiState.update { it.copy(error = "No line items found to save purchase.") }
            return
        }
        _uiState.update { it.copy(isSaving = true, error = null) }
        viewModelScope.launch {
            val company = runCatching { container.companyRepository.getActiveCompany() }.getOrNull()
            if (company == null) {
                _uiState.update { it.copy(isSaving = false, error = "No active business selected.") }
                return@launch
            }
            val supplierId = cur.matchedContactId ?: runCatching {
                container.purchaseRepository.addSupplier(
                    SupplierEntity(
                        companyId = company.id,
                        name = cur.partyName.ifBlank { "Supplier" },
                        phone = cur.partyPhone,
                        gstin = cur.partyGstin
                    )
                )
            }.getOrDefault(0L)

            if (supplierId <= 0L) {
                _uiState.update { it.copy(isSaving = false, error = "Could not resolve supplier record.") }
                return@launch
            }

            val pItems = cur.items.map { item ->
                PurchaseItem(
                    productName = item.productName.ifBlank { item.scannedName },
                    quantity = item.quantity,
                    unitPrice = item.unitPrice,
                    gstRate = item.gstRate,
                    hsnCode = item.hsnCode.ifBlank { null },
                    productId = item.productId
                )
            }
            val total = computedItemsGrandTotal()
            container.purchaseRepository.recordPurchase(
                companyId = company.id,
                supplierId = supplierId,
                supplierInvoiceNo = cur.docNumber.ifBlank { "OCR-${currentEpochMillis() % 100000}" },
                items = pItems,
                paymentStatus = if (cur.paymentStatus == "paid") "paid" else "unpaid",
                paymentMethod = cur.paymentMethod.ifBlank { "bank_transfer" },
                notes = cur.result?.notes?.ifBlank { "Scanned via AI Purchase OCR" } ?: "Scanned via AI Purchase OCR",
                paidAmount = if (cur.paymentStatus == "paid") total else 0.0,
                purchaseDate = cur.docDate.ifBlank { null }
            ).onSuccess {
                container.soundEffectsDriver.playSuccess()
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        saveOutcome = ScanSaveOutcome(
                            title = "Purchase Recorded",
                            subtitle = "${cur.partyName.ifBlank { "Supplier" }} · ${pItems.size} item(s) · ₹${round(total).toInt()}",
                            mode = ScanDocMode.PURCHASE
                        )
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(isSaving = false, error = err.message ?: "Failed to record purchase.") }
            }
        }
    }

    private fun saveExpenseVoucher(cur: ScanSlipUiState) {
        val exp = cur.expenseDraft
        if (exp == null || exp.amount <= 0.0) {
            _uiState.update { it.copy(error = "Enter a valid positive expense amount.") }
            return
        }
        _uiState.update { it.copy(isSaving = true, error = null) }
        viewModelScope.launch {
            val req = ApiExpenseRequest(
                categoryId = cur.selectedCategoryId ?: exp.suggestedCategoryId,
                amount = exp.amount,
                paymentMode = exp.paymentMode.ifBlank { "cash" },
                vendorName = exp.vendorName.ifBlank { "Vendor" },
                taxRate = exp.taxRate,
                hsnCode = exp.hsnCode,
                itcEligibility = exp.itcEligibility.ifBlank { "ineligible_17_5" },
                notes = listOfNotNull(
                    exp.receiptNumber.takeIf { it.isNotBlank() }?.let { "Receipt #$it" },
                    exp.notes.takeIf { it.isNotBlank() }
                ).joinToString(" · ").ifBlank { "Scanned via AI Receipt OCR" }
            )
            runCatching { container.apiService.createExpense(req) }
                .onSuccess { env ->
                    if (env.isSuccessful) {
                        container.soundEffectsDriver.playSuccess()
                        _uiState.update {
                            it.copy(
                                isSaving = false,
                                saveOutcome = ScanSaveOutcome(
                                    title = "Expense Saved",
                                    subtitle = "${req.vendorName} · ₹${req.amount.toInt()} (${exp.suggestedCategoryName})",
                                    mode = ScanDocMode.EXPENSE
                                )
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                isSaving = false,
                                error = extractApiError(env.errorText, "Failed to save expense.")
                            )
                        }
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSaving = false, error = err.message ?: "Failed to save expense.") }
                }
        }
    }

    private fun importSelectedCatalogItems(cur: ScanSlipUiState) {
        val selected = cur.selectedCatalogIndices.sorted().mapNotNull { cur.catalogItems.getOrNull(it) }
        if (selected.isEmpty()) {
            _uiState.update { it.copy(error = "Select at least one product to import.") }
            return
        }
        _uiState.update { it.copy(isSaving = true, error = null) }
        viewModelScope.launch {
            val company = runCatching { container.companyRepository.getActiveCompany() }.getOrNull()
            if (company == null) {
                _uiState.update { it.copy(isSaving = false, error = "No active business selected.") }
                return@launch
            }
            var added = 0
            selected.forEach { item ->
                val prod = Product(
                    companyId = company.id,
                    name = item.name,
                    defaultPrice = if (item.defaultPrice > 0) item.defaultPrice else (item.mrp ?: 0.0),
                    purchasePrice = item.purchasePrice ?: 0.0,
                    mrp = item.mrp,
                    hsnCode = item.hsnCode.ifBlank { null },
                    gstRate = item.gstRate,
                    unit = item.unit.ifBlank { "PCS" },
                    sku = item.sku,
                    barcode = item.barcode,
                    isTaxIncluded = item.isTaxIncluded
                )
                if (container.productRepository.addProduct(prod).isSuccess) added++
            }
            container.soundEffectsDriver.playSuccess()
            _uiState.update {
                it.copy(
                    isSaving = false,
                    saveOutcome = ScanSaveOutcome(
                        title = "Catalog Imported",
                        subtitle = "$added of ${selected.size} product(s) added to Inventory",
                        mode = ScanDocMode.CATALOG
                    )
                )
            }
        }
    }
}
