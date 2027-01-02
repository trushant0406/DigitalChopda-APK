package com.digitalchopda.shared.presentation.billing

import androidx.lifecycle.ViewModel
import com.digitalchopda.shared.BackgroundSyncTrigger
import com.digitalchopda.shared.PdfScratchStorage
import com.digitalchopda.shared.currentEpochMillis
import com.digitalchopda.shared.generateUuid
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

    private val _invoiceNumber = MutableStateFlow("")
    val invoiceNumber: StateFlow<String> = _invoiceNumber.asStateFlow()

    private val _isManualInvoiceNumber = MutableStateFlow(false)
    val isManualInvoiceNumber: StateFlow<Boolean> = _isManualInvoiceNumber.asStateFlow()

    fun setInvoiceNumber(value: String) {
        _invoiceNumber.value = value
    }

    fun setManualInvoiceNumber(manualNumber: String) {
        val clean = manualNumber.trim()
        _invoiceNumber.value = clean
        _isManualInvoiceNumber.value = clean.isNotBlank()
    }

    fun saveInvoiceNumberingSeries(
        prefix: String,
        nextNumber: Int,
        padding: Int,
        onComplete: (Result<Company>) -> Unit = {}
    ) {
        viewModelScope.launch {
            val company = _activeCompany.value
            val cleanPrefix = prefix.trim().ifEmpty { "INV-" }
            val safeNext = nextNumber.coerceAtLeast(1)
            val safePad = padding.coerceAtLeast(0)
            val updated = company.copy(
                invoicePrefix = cleanPrefix,
                invoiceNextNumber = safeNext.toLong(),
                invoicePadding = safePad
            )
            val res = companyRepository.saveInvoiceSettings(updated)
            res.onSuccess { savedCompany ->
                _activeCompany.value = savedCompany
                _isManualInvoiceNumber.value = false
                val preview = if (safePad > 0) {
                    "$cleanPrefix${safeNext.toString().padStart(safePad.coerceIn(1, 8), '0')}"
                } else {
                    "$cleanPrefix$safeNext"
                }
                _invoiceNumber.value = preview
            }
            onComplete(res)
        }
    }

    fun setWalkInCustomer() {
        setCustomer("Walk-in Customer", "0000000000", "", "", partyId = null)
    }

    private val _customerName = MutableStateFlow("Walk-in Customer")
    val customerName: StateFlow<String> = _customerName.asStateFlow()

    private val _customerPhone = MutableStateFlow("")
    val customerPhone: StateFlow<String> = _customerPhone.asStateFlow()

    private val _customerGstin = MutableStateFlow("")
    val customerGstin: StateFlow<String> = _customerGstin.asStateFlow()

    private val _customerState = MutableStateFlow("")
    val customerState: StateFlow<String> = _customerState.asStateFlow()

    private val _invoiceDate = MutableStateFlow(com.digitalchopda.shared.platformFormatDate(currentEpochMillis(), "yyyy-MM-dd"))
    val invoiceDate: StateFlow<String> = _invoiceDate.asStateFlow()

    private val _dueDate = MutableStateFlow("")
    val dueDate: StateFlow<String> = _dueDate.asStateFlow()

    private val _orderRef = MutableStateFlow("")
    val orderRef: StateFlow<String> = _orderRef.asStateFlow()

    private val _billingAddressId = MutableStateFlow<Long?>(null)
    val billingAddressId: StateFlow<Long?> = _billingAddressId.asStateFlow()

    private val _billingName = MutableStateFlow("")
    val billingName: StateFlow<String> = _billingName.asStateFlow()

    private val _billingPhone = MutableStateFlow("")
    val billingPhone: StateFlow<String> = _billingPhone.asStateFlow()

    private val _billingAddress = MutableStateFlow("")
    val billingAddress: StateFlow<String> = _billingAddress.asStateFlow()

    private val _billingCity = MutableStateFlow("")
    val billingCity: StateFlow<String> = _billingCity.asStateFlow()

    private val _billingState = MutableStateFlow("")
    val billingState: StateFlow<String> = _billingState.asStateFlow()

    private val _billingPincode = MutableStateFlow("")
    val billingPincode: StateFlow<String> = _billingPincode.asStateFlow()

    private val _shippingSameAsBilling = MutableStateFlow(true)
    val shippingSameAsBilling: StateFlow<Boolean> = _shippingSameAsBilling.asStateFlow()

    private val _shippingAddressId = MutableStateFlow<Long?>(null)
    val shippingAddressId: StateFlow<Long?> = _shippingAddressId.asStateFlow()

    private val _shippingName = MutableStateFlow("")
    val shippingName: StateFlow<String> = _shippingName.asStateFlow()

    private val _shippingPhone = MutableStateFlow("")
    val shippingPhone: StateFlow<String> = _shippingPhone.asStateFlow()

    private val _shippingAddress = MutableStateFlow("")
    val shippingAddress: StateFlow<String> = _shippingAddress.asStateFlow()

    private val _shippingCity = MutableStateFlow("")
    val shippingCity: StateFlow<String> = _shippingCity.asStateFlow()

    private val _shippingState = MutableStateFlow("")
    val shippingState: StateFlow<String> = _shippingState.asStateFlow()

    private val _shippingPincode = MutableStateFlow("")
    val shippingPincode: StateFlow<String> = _shippingPincode.asStateFlow()

    private val _shippingGstin = MutableStateFlow("")
    val shippingGstin: StateFlow<String> = _shippingGstin.asStateFlow()

    private val _shippingLegalName = MutableStateFlow("")
    val shippingLegalName: StateFlow<String> = _shippingLegalName.asStateFlow()

    private val _partyAddresses = MutableStateFlow<List<com.digitalchopda.shared.network.ApiContactAddressDto>>(emptyList())
    val partyAddresses: StateFlow<List<com.digitalchopda.shared.network.ApiContactAddressDto>> = _partyAddresses.asStateFlow()

    private val _isLoadingPartyAddresses = MutableStateFlow(false)
    val isLoadingPartyAddresses: StateFlow<Boolean> = _isLoadingPartyAddresses.asStateFlow()

    fun setInvoiceDate(value: String) { _invoiceDate.value = value }
    fun setDueDate(value: String) { _dueDate.value = value }
    fun setOrderRef(value: String) { _orderRef.value = value }
    fun setBillingAddress(value: String) {
        _billingAddress.value = value
        if (_shippingSameAsBilling.value) _shippingAddress.value = value
    }
    fun setBillingCity(value: String) {
        _billingCity.value = value
        if (_shippingSameAsBilling.value) _shippingCity.value = value
    }
    fun setBillingState(value: String) {
        _billingState.value = value
        _customerState.value = value
        if (_shippingSameAsBilling.value) _shippingState.value = value
    }
    fun setBillingPincode(value: String) {
        _billingPincode.value = value
        if (_shippingSameAsBilling.value) _shippingPincode.value = value
    }
    fun setShippingSameAsBilling(same: Boolean) {
        _shippingSameAsBilling.value = same
        if (same) {
            _shippingAddressId.value = _billingAddressId.value
            _shippingName.value = _billingName.value.ifBlank { _customerName.value }
            _shippingPhone.value = _billingPhone.value.ifBlank { _customerPhone.value }
            _shippingAddress.value = _billingAddress.value
            _shippingCity.value = _billingCity.value
            _shippingState.value = _billingState.value
            _shippingPincode.value = _billingPincode.value
        }
    }
    fun setShippingAddress(value: String) { _shippingAddress.value = value }
    fun setShippingCity(value: String) { _shippingCity.value = value }
    fun setShippingState(value: String) { _shippingState.value = value }
    fun setShippingPincode(value: String) { _shippingPincode.value = value }
    fun setShippingGstin(value: String) { _shippingGstin.value = value.trim().uppercase() }
    fun setShippingLegalName(value: String) { _shippingLegalName.value = value }

    fun copyBillingToShipping() {
        setShippingSameAsBilling(true)
    }

    fun applySavedAddressToRole(role: String, addr: com.digitalchopda.shared.network.ApiContactAddressDto) {
        if (role == "billing") {
            _billingAddressId.value = addr.id.takeIf { it != 0L }
            _billingName.value = addr.attentionName?.trim().orEmpty()
            _billingPhone.value = addr.phone?.trim().orEmpty().ifBlank { _customerPhone.value }
            _billingAddress.value = addr.address?.trim().orEmpty()
            _billingCity.value = addr.city?.trim().orEmpty()
            val st = addr.state?.trim().orEmpty()
            _billingState.value = st
            if (st.isNotBlank()) _customerState.value = st
            _billingPincode.value = addr.pincode?.trim().orEmpty()
            if (!addr.gstin.isNullOrBlank()) {
                _customerGstin.value = addr.gstin.trim().uppercase()
            }
            if (_shippingSameAsBilling.value) {
                setShippingSameAsBilling(true)
            }
        } else {
            _shippingAddressId.value = addr.id.takeIf { it != 0L }
            _shippingName.value = addr.attentionName?.trim().orEmpty()
            _shippingPhone.value = addr.phone?.trim().orEmpty().ifBlank { _billingPhone.value.ifBlank { _customerPhone.value } }
            _shippingAddress.value = addr.address?.trim().orEmpty()
            _shippingCity.value = addr.city?.trim().orEmpty()
            _shippingState.value = addr.state?.trim().orEmpty()
            _shippingPincode.value = addr.pincode?.trim().orEmpty()
            _shippingGstin.value = addr.gstin?.trim()?.uppercase().orEmpty()
            _shippingLegalName.value = addr.legalName?.trim().orEmpty()
            val sameAddr = _shippingAddress.value.equals(_billingAddress.value, ignoreCase = true) &&
                _shippingCity.value.equals(_billingCity.value, ignoreCase = true) &&
                _shippingState.value.equals(_billingState.value, ignoreCase = true) &&
                _shippingPincode.value.equals(_billingPincode.value, ignoreCase = true)
            _shippingSameAsBilling.value = sameAddr && _shippingGstin.value.isBlank() && _shippingLegalName.value.isBlank()
        }
    }

    private fun upsertLocalPartyAddressList(
        item: com.digitalchopda.shared.network.ApiContactAddressDto,
        replaceId: Long? = null
    ) {
        val cur = _partyAddresses.value.map { existing ->
            var next = existing
            if (item.isDefaultBilling && next.id != item.id && next.isDefaultBilling) {
                next = next.copy(
                    isDefaultBilling = false,
                    label = if (next.label == "Primary Billing") null else next.label
                )
            }
            if (item.isDefaultShipping && next.id != item.id && next.isDefaultShipping) {
                next = next.copy(
                    isDefaultShipping = false,
                    label = if (next.label == "Primary Shipping") null else next.label
                )
            }
            next
        }.toMutableList()
        val matchIdx = cur.indexOfFirst { existing ->
            (item.id != 0L && existing.id == item.id) ||
                (replaceId != null && replaceId != 0L && existing.id == replaceId)
        }
        if (matchIdx >= 0) {
            cur[matchIdx] = item
        } else {
            cur.add(item)
        }
        _partyAddresses.value = cur
    }

    fun applyOrSaveAddress(
        role: String,
        attentionName: String,
        phone: String,
        address: String,
        city: String,
        state: String,
        pincode: String,
        gstin: String,
        legalName: String,
        label: String,
        addressType: String = "both",
        editingAddrId: Long?,
        saveToPartyBook: Boolean,
        onComplete: (String?) -> Unit = {}
    ) {
        if (address.trim().isBlank() && city.trim().isBlank() && state.trim().isBlank()) {
            onComplete("Please enter address, city, or state.")
            return
        }
        val cleanType = if (addressType in listOf("billing", "shipping", "both")) addressType else "both"
        val partyId = _selectedPartyId.value
        val sessionId = editingAddrId?.takeIf { it != 0L }
            ?: -(com.digitalchopda.shared.currentEpochMillis() % 1_000_000_000L + 100L)
        val localDto = com.digitalchopda.shared.network.ApiContactAddressDto(
            id = sessionId,
            contactId = partyId,
            addressType = cleanType,
            label = label.trim().ifBlank { null },
            attentionName = attentionName.trim().ifBlank { null },
            phone = phone.trim().ifBlank { null },
            address = address.trim().ifBlank { null },
            city = city.trim().ifBlank { null },
            state = state.trim().ifBlank { null },
            pincode = pincode.trim().ifBlank { null },
            gstin = gstin.trim().uppercase().ifBlank { null },
            legalName = legalName.trim().ifBlank { null }
        )
        if (!saveToPartyBook || partyId <= 0L) {
            val matchingExisting = if (editingAddrId == null) {
                _partyAddresses.value.firstOrNull { existing ->
                    existing.address.orEmpty().trim().equals(localDto.address.orEmpty(), ignoreCase = true) &&
                        existing.city.orEmpty().trim().equals(localDto.city.orEmpty(), ignoreCase = true) &&
                        existing.state.orEmpty().trim().equals(localDto.state.orEmpty(), ignoreCase = true) &&
                        existing.pincode.orEmpty().trim().equals(localDto.pincode.orEmpty(), ignoreCase = true) &&
                        existing.attentionName.orEmpty().trim().equals(localDto.attentionName.orEmpty(), ignoreCase = true) &&
                        existing.gstin.orEmpty().trim().equals(localDto.gstin.orEmpty(), ignoreCase = true)
                }
            } else null
            val effectiveDto = matchingExisting ?: localDto
            upsertLocalPartyAddressList(effectiveDto, replaceId = editingAddrId)
            applySavedAddressToRole(role, effectiveDto)
            onComplete(null)
            return
        }
        viewModelScope.launch {
            val req = com.digitalchopda.shared.network.ApiUpsertContactAddressRequest(
                addressType = cleanType,
                label = label.trim().ifBlank { null },
                attentionName = attentionName.trim().ifBlank { null },
                phone = phone.trim().ifBlank { null },
                address = address.trim().ifBlank { null },
                city = city.trim().ifBlank { null },
                state = state.trim().ifBlank { null },
                pincode = pincode.trim().ifBlank { null },
                gstin = gstin.trim().uppercase().ifBlank { null },
                legalName = legalName.trim().ifBlank { null }
            )
            val res = customerRepository.upsertPartyAddress(partyId, editingAddrId?.takeIf { it > 0L }, req)
            if (res.isSuccess && res.getOrNull() != null) {
                val saved = res.getOrNull()!!
                upsertLocalPartyAddressList(saved, replaceId = editingAddrId)
                applySavedAddressToRole(role, saved)
                onComplete(null)
            } else {
                val errMsg = res.exceptionOrNull()?.message ?: "Failed to save address"
                val isValidationError = errMsg.contains("required", ignoreCase = true) ||
                    errMsg.contains("invalid", ignoreCase = true) ||
                    errMsg.contains("gstin", ignoreCase = true)
                if (isValidationError) {
                    onComplete(errMsg)
                } else {
                    upsertLocalPartyAddressList(localDto, replaceId = editingAddrId)
                    applySavedAddressToRole(role, localDto)
                    onComplete("DEFERRED:$errMsg")
                }
            }
        }
    }

    private fun applyPartyAddresses(cust: CustomerEntity?) {
        if (cust == null) {
            _billingAddressId.value = null
            _billingName.value = ""
            _billingPhone.value = ""
            _billingAddress.value = ""
            _billingCity.value = ""
            _billingState.value = _customerState.value
            _billingPincode.value = ""
            _shippingSameAsBilling.value = true
            _shippingAddressId.value = null
            _shippingName.value = ""
            _shippingPhone.value = ""
            _shippingAddress.value = ""
            _shippingCity.value = ""
            _shippingState.value = ""
            _shippingPincode.value = ""
            _shippingGstin.value = ""
            _shippingLegalName.value = ""
            _partyAddresses.value = emptyList()
            _isLoadingPartyAddresses.value = false
            return
        }
        _billingAddressId.value = null
        _billingName.value = ""
        _billingPhone.value = cust.phone
        _billingAddress.value = cust.address
        _billingCity.value = cust.city
        _billingState.value = cust.state
        _billingPincode.value = cust.pincode
        val shipAddr = cust.shippingAddress.ifBlank { cust.address }
        val shipCity = cust.shippingCity.ifBlank { cust.city }
        val shipState = cust.shippingState.ifBlank { cust.state }
        val shipPin = cust.shippingPincode.ifBlank { cust.pincode }
        val isDistinct = cust.shippingAddress.isNotBlank() && !cust.shippingAddress.equals(cust.address, ignoreCase = true)
        _shippingSameAsBilling.value = !isDistinct
        _shippingAddressId.value = null
        _shippingName.value = cust.shippingName
        _shippingPhone.value = cust.shippingPhone.ifBlank { cust.phone }
        _shippingAddress.value = shipAddr
        _shippingCity.value = shipCity
        _shippingState.value = shipState
        _shippingPincode.value = shipPin
        _shippingGstin.value = ""
        _shippingLegalName.value = ""

        val targetPartyId = cust.id
        _isLoadingPartyAddresses.value = true
        viewModelScope.launch {
            val loaded = withContext(Dispatchers.Default) {
                customerRepository.fetchPartyAddresses(targetPartyId).getOrNull().orEmpty()
            }
            if (_selectedPartyId.value == targetPartyId || _customerName.value.equals(cust.name, ignoreCase = true)) {
                val sessionCustom = _partyAddresses.value.filter { it.id < -10L }
                val merged = loaded.toMutableList()
                sessionCustom.forEach { custom ->
                    if (merged.none { it.id == custom.id }) merged.add(custom)
                }
                _partyAddresses.value = merged
                val defBill = merged.firstOrNull { it.isDefaultBilling }
                    ?: merged.firstOrNull { it.addressType == "billing" || it.addressType == "both" }
                if (defBill != null && _billingAddress.value.isBlank() && _billingCity.value.isBlank() && _billingState.value.isBlank() &&
                    (!defBill.address.isNullOrBlank() || !defBill.city.isNullOrBlank() || !defBill.state.isNullOrBlank())
                ) {
                    applySavedAddressToRole("billing", defBill)
                } else if (defBill != null && _billingAddressId.value == null) {
                    _billingAddressId.value = defBill.id.takeIf { it != 0L }
                    if (_billingName.value.isBlank()) _billingName.value = defBill.attentionName.orEmpty()
                }
                val defShip = merged.firstOrNull { it.isDefaultShipping }
                if (defShip != null) {
                    if (_shippingAddressId.value == null) _shippingAddressId.value = defShip.id.takeIf { it != 0L }
                    if (!defShip.gstin.isNullOrBlank() && _shippingGstin.value.isBlank()) {
                        _shippingGstin.value = defShip.gstin.trim().uppercase()
                    }
                    if (!defShip.legalName.isNullOrBlank() && _shippingLegalName.value.isBlank()) {
                        _shippingLegalName.value = defShip.legalName.trim()
                    }
                }
            }
            _isLoadingPartyAddresses.value = false
        }
    }

    private val _selectedStatus = MutableStateFlow(InvoiceStatus.UNPAID)
    val selectedStatus: StateFlow<InvoiceStatus> = _selectedStatus.asStateFlow()

    private val _isEditingExistingInvoice = MutableStateFlow(false)
    val isEditingExistingInvoice: StateFlow<Boolean> = _isEditingExistingInvoice.asStateFlow()

    private val _isEditingExistingQuotation = MutableStateFlow(false)
    val isEditingExistingQuotation: StateFlow<Boolean> = _isEditingExistingQuotation.asStateFlow()

    private val _isEditingExistingPurchase = MutableStateFlow(false)
    val isEditingExistingPurchase: StateFlow<Boolean> = _isEditingExistingPurchase.asStateFlow()

    private val _existingPaidAmount = MutableStateFlow(0.0)
    val existingPaidAmount: StateFlow<Double> = _existingPaidAmount.asStateFlow()

    private val _existingCreditedAmount = MutableStateFlow(0.0)
    val existingCreditedAmount: StateFlow<Double> = _existingCreditedAmount.asStateFlow()

    private val _existingReturnedAmount = MutableStateFlow(0.0)
    val existingReturnedAmount: StateFlow<Double> = _existingReturnedAmount.asStateFlow()

    private val _originalInvoiceGrandTotal = MutableStateFlow(0.0)
    val originalInvoiceGrandTotal: StateFlow<Double> = _originalInvoiceGrandTotal.asStateFlow()

    private val _earliestAppliedDate = MutableStateFlow<String?>(null)
    val earliestAppliedDate: StateFlow<String?> = _earliestAppliedDate.asStateFlow()

    private val _editReturnedQuotas = MutableStateFlow<List<com.digitalchopda.shared.domain.model.ReturnItemQuota>>(emptyList())
    val editReturnedQuotas: StateFlow<List<com.digitalchopda.shared.domain.model.ReturnItemQuota>> = _editReturnedQuotas.asStateFlow()

    private val _lockedOriginalCustomerName = MutableStateFlow<String?>(null)
    private val _lockedOriginalCustomerPhone = MutableStateFlow<String?>(null)

    val isEditPartyLocked: StateFlow<Boolean> = combine(
        _isEditingExistingInvoice,
        _existingPaidAmount,
        _existingCreditedAmount,
        _existingReturnedAmount
    ) { isEditInv, paid, credited, returned ->
        isEditInv && (paid > 0.01 || credited > 0.01 || returned > 0.01)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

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
        val sellerCode = com.digitalchopda.shared.core.network.GstUtils.resolveStateCode(sellerGstin, sellerStateCode)
            ?: return false
        val buyerCode = com.digitalchopda.shared.core.network.GstUtils.resolveStateCode(buyerGstin, buyerState)
            ?: return false
        return buyerCode != sellerCode
    }

    // Auto-detect interstate commerce (IGST vs CGST+SGST) based on customer GSTIN or State
    val isInterstate: StateFlow<Boolean> = combine(_activeCompany, _customerGstin, _customerState) { company, gstin, custState ->
        val sellerCode = company.stateCode.trim().takeIf { it.isNotBlank() }
            ?: com.digitalchopda.shared.core.network.GstUtils.resolveStateCode(company.gstin, null)
        val buyerCode = com.digitalchopda.shared.core.network.GstUtils.resolveStateCode(gstin, custState)
        !sellerCode.isNullOrBlank() && buyerCode != null && buyerCode != sellerCode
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

    private val _customRoundOffText = MutableStateFlow("")
    val customRoundOffText: StateFlow<String> = _customRoundOffText.asStateFlow()

    val effectiveRoundOff: StateFlow<Double> = combine(taxCalculation, _customRoundOffText) { calc, adjText ->
        adjText.trim().toDoubleOrNull()?.let { kotlin.math.floor(it * 100.0 + 0.5) / 100.0 } ?: calc.roundOff
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val effectiveGrandTotal: StateFlow<Double> = combine(taxCalculation, _customRoundOffText) { calc, adjText ->
        val customAdj = adjText.trim().toDoubleOrNull()
        if (customAdj != null) {
            val rawTotal = calc.grandTotal - calc.roundOff
            val next = (rawTotal + customAdj).coerceAtLeast(0.0)
            kotlin.math.floor(next * 100.0 + 0.5) / 100.0
        } else {
            calc.grandTotal
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    private fun computeEditValidationError(
        isEditInv: Boolean,
        grandTotal: Double,
        paid: Double,
        credited: Double,
        returned: Double,
        origGrandTotal: Double,
        items: List<LineItem>,
        retQuotas: List<com.digitalchopda.shared.domain.model.ReturnItemQuota>,
        custName: String,
        custPhone: String,
        invDate: String,
        earliestApplied: String?
    ): String? {
        if (!isEditInv) return null
        if (paid > 0.01 && grandTotal + 0.01 < paid) {
            return "New invoice total (${com.digitalchopda.shared.util.CurrencyFormatter.formatCurrencyExact(grandTotal)}) cannot be less than payment already received (${com.digitalchopda.shared.util.CurrencyFormatter.formatCurrencyExact(paid)}). Unlink or delete the payment first, or issue a Credit Note instead."
        }
        if (credited > 0.01 && grandTotal + 0.01 < credited) {
            return "New invoice total (${com.digitalchopda.shared.util.CurrencyFormatter.formatCurrencyExact(grandTotal)}) cannot be less than already credited Credit Note amount (${com.digitalchopda.shared.util.CurrencyFormatter.formatCurrencyExact(credited)})."
        }
        if (returned > 0.01 && grandTotal + 0.01 < returned) {
            return "New invoice total (${com.digitalchopda.shared.util.CurrencyFormatter.formatCurrencyExact(grandTotal)}) cannot be less than associated Sales Return / Credit Note amount (${com.digitalchopda.shared.util.CurrencyFormatter.formatCurrencyExact(returned)}). Void or delete the Credit Note first."
        }
        if (paid > 0.01 && credited > 0.01) {
            val combinedSettled = paid + credited
            val effectiveMinTotal = if (origGrandTotal > 0.01) minOf(origGrandTotal, combinedSettled) else combinedSettled
            if (grandTotal + 0.01 < effectiveMinTotal) {
                return "New invoice total (${com.digitalchopda.shared.util.CurrencyFormatter.formatCurrencyExact(grandTotal)}) cannot be less than settled payments + credit notes (${com.digitalchopda.shared.util.CurrencyFormatter.formatCurrencyExact(effectiveMinTotal)})."
            }
        }
        if (retQuotas.isNotEmpty()) {
            val qtyByName = linkedMapOf<String, Double>()
            for (it in items) {
                val key = it.title.trim().lowercase()
                if (key.isNotEmpty() && it.quantity > 0.0001) {
                    qtyByName[key] = (qtyByName[key] ?: 0.0) + it.quantity
                }
            }
            for (q in retQuotas) {
                if (q.alreadyReturnedQuantity <= 0.001) continue
                val editedQty = qtyByName[q.productName.trim().lowercase()] ?: 0.0
                if (editedQty <= 0.001) {
                    return "Cannot remove \"${q.productName}\" because ${com.digitalchopda.shared.domain.model.formatQuantity(q.alreadyReturnedQuantity)} unit(s) were returned on Credit Note."
                }
                if (editedQty + 0.001 < q.alreadyReturnedQuantity) {
                    return "Quantity for \"${q.productName}\" (${com.digitalchopda.shared.domain.model.formatQuantity(editedQty)}) cannot be less than returned quantity (${com.digitalchopda.shared.domain.model.formatQuantity(q.alreadyReturnedQuantity)})."
                }
            }
        }
        if (paid > 0.01 || credited > 0.01 || returned > 0.01) {
            val origName = _lockedOriginalCustomerName.value?.trim().orEmpty()
            val origPhone = _lockedOriginalCustomerPhone.value?.trim().orEmpty()
            val nameChanged = origName.isNotBlank() && !custName.trim().equals(origName, ignoreCase = true)
            val phoneChanged = origPhone.isNotBlank() && custPhone.trim().isNotBlank() && custPhone.trim() != origPhone
            if (nameChanged || phoneChanged) {
                return "Cannot change customer on an invoice that already has received payments or associated Credit Notes."
            }
        }
        if (!earliestApplied.isNullOrBlank() && invDate.trim().length >= 10) {
            val cleanInvDate = invDate.trim().take(10)
            if (cleanInvDate > earliestApplied) {
                return "Invoice date ($cleanInvDate) cannot be later than an applied payment or Credit Note date ($earliestApplied)."
            }
        }
        return null
    }

    val editValidationError: StateFlow<String?> = combine(
        _isEditingExistingInvoice,
        taxCalculation,
        _existingPaidAmount,
        _existingCreditedAmount,
        _existingReturnedAmount,
        _originalInvoiceGrandTotal,
        _lineItems,
        _editReturnedQuotas,
        _customerName,
        _customerPhone,
        _invoiceDate,
        _earliestAppliedDate
    ) { arr ->
        @Suppress("UNCHECKED_CAST")
        computeEditValidationError(
            isEditInv = arr[0] as Boolean,
            grandTotal = (arr[1] as CreateInvoiceUseCase.CalculationResult).grandTotal,
            paid = arr[2] as Double,
            credited = arr[3] as Double,
            returned = arr[4] as Double,
            origGrandTotal = arr[5] as Double,
            items = arr[6] as List<LineItem>,
            retQuotas = arr[7] as List<com.digitalchopda.shared.domain.model.ReturnItemQuota>,
            custName = arr[8] as String,
            custPhone = arr[9] as String,
            invDate = arr[10] as String,
            earliestApplied = arr[11] as String?
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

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
            productRepository?.getRecentProducts(company.id) ?: flowOf<List<Product>>(emptyList())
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
            companyRepository.getActiveCompanyFlow().collect { company ->
                if (company != null) {
                    _activeCompany.value = company
                }
            }
        }
    }

    private fun normalizePhoneForMatch(phone: String): String {
        val digits = phone.filter { it.isDigit() }
        return if (digits.length > 10) digits.takeLast(10) else digits
    }

    private fun invoiceMatchesCustomer(
        inv: InvoiceEntity,
        custName: String,
        custPhone: String
    ): Boolean {
        if (inv.status.equals("VOID", ignoreCase = true) || inv.status.equals("CANCELLED", ignoreCase = true)) {
            return false
        }
        val targetPhone = normalizePhoneForMatch(custPhone)
        val invPhone = normalizePhoneForMatch(inv.customerPhone)
        if (targetPhone.isNotBlank() && invPhone.isNotBlank()) {
            return targetPhone == invPhone
        }
        val trimmedTarget = custName.trim()
        if (trimmedTarget.isBlank() || trimmedTarget.equals("Walk-in Customer", ignoreCase = true)) {
            return false
        }
        return inv.customerName.trim().equals(trimmedTarget, ignoreCase = true)
    }

    fun setCustomer(name: String, phone: String, gstin: String = "", state: String = "", partyId: Long? = null) {
        _customerName.value = name
        _customerPhone.value = phone
        _customerGstin.value = gstin
        _customerState.value = state
        if (_documentMode.value == DocumentMode.SALES_RETURN && _originalInvoiceId.value != null) {
            val linkedInv = pastInvoices.value.firstOrNull { it.id == _originalInvoiceId.value }
            if (linkedInv != null && !invoiceMatchesCustomer(linkedInv, name, phone)) {
                clearLinkedInvoiceForReturn()
                _lineItems.value = emptyList()
            }
        }
        if (partyId != null && partyId > 0L) {
            _selectedPartyId.value = partyId
            viewModelScope.launch {
                applyPartyAddresses(customerRepository.getCustomerById(partyId))
            }
            refreshAvailableCreditsForParty()
        } else if (name.equals("Walk-in Customer", ignoreCase = true) || (name.isBlank() && phone.isBlank())) {
            _selectedPartyId.value = 0L
            _availableCreditsForParty.value = 0.0
            _applyAvailableCredits.value = false
            applyPartyAddresses(null)
        } else {
            viewModelScope.launch {
                val company = companyRepository.getActiveCompany()
                val cust = customerRepository.resolveCustomer(company.id, name, phone)
                _selectedPartyId.value = cust?.id ?: 0L
                applyPartyAddresses(cust)
                refreshAvailableCreditsForParty()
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
                    applyPartyAddresses(customer)
                    refreshAvailableCreditsForParty()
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
                    applyPartyAddresses(customer)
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
        _applyAvailableCredits.value = enabled && _selectedStatus.value == InvoiceStatus.PARTIAL
    }

    fun refreshAvailableCreditsForParty() {
        viewModelScope.launch {
            if (_documentMode.value != DocumentMode.INVOICE || editingInvoiceId > 0L) {
                _availableCreditsForParty.value = 0.0
                return@launch
            }
            val selectedId = _selectedPartyId.value
            val name = _customerName.value.trim()
            val phone = _customerPhone.value.trim()
            if (selectedId <= 0L && phone.isBlank()) {
                _availableCreditsForParty.value = 0.0
                return@launch
            }
            val company = companyRepository.getActiveCompany()
            val cust = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                (if (selectedId > 0L) customerRepository.getCustomerById(selectedId) else null)
                    ?: customerRepository.resolveCustomer(company.id, name, phone)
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

    data class SplitPaymentRow(
        val id: String = generateUuid(),
        val method: String = "cash", // "cash" | "upi" | "card" | "bank_transfer"
        val amountText: String = ""
    ) {
        val parsedAmount: Double
            get() = (amountText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
        val displayLabel: String
            get() = when (method) {
                "upi" -> "UPI"
                "card" -> "Card"
                "bank_transfer" -> "Bank Transfer"
                else -> "Cash"
            }
        fun toPaymentMode(): PaymentMode = when (method) {
            "upi" -> PaymentMode.UPI
            "card", "bank_transfer" -> PaymentMode.BANK
            else -> PaymentMode.CASH
        }
    }

    fun setCustomRoundOffText(value: String) {
        val filtered = buildString {
            value.forEachIndexed { idx, ch ->
                if (ch.isDigit() || ch == '.' || (ch == '-' && idx == 0)) append(ch)
            }
        }
        _customRoundOffText.value = filtered
    }

    fun clearCustomRoundOff() {
        _customRoundOffText.value = ""
    }

    private val _paymentMethodTag = MutableStateFlow("net") // "cash" | "upi" | "card" | "bank_transfer" | "net"
    val paymentMethodTag: StateFlow<String> = _paymentMethodTag.asStateFlow()

    fun selectPaymentPill(tag: String) {
        _paymentMethodTag.value = tag
        when (tag) {
            "net" -> {
                _selectedStatus.value = InvoiceStatus.UNPAID
                _applyAvailableCredits.value = false
                _paidAmount.value = ""
            }
            "upi" -> {
                _selectedPaymentMode.value = PaymentMode.UPI
                if (_selectedStatus.value == InvoiceStatus.UNPAID) _selectedStatus.value = InvoiceStatus.PAID
            }
            "card", "bank_transfer" -> {
                _selectedPaymentMode.value = PaymentMode.BANK
                if (_selectedStatus.value == InvoiceStatus.UNPAID) _selectedStatus.value = InvoiceStatus.PAID
            }
            else -> {
                _selectedPaymentMode.value = PaymentMode.CASH
                if (_selectedStatus.value == InvoiceStatus.UNPAID) _selectedStatus.value = InvoiceStatus.PAID
            }
        }
    }

    fun markAsFullyPaid(checked: Boolean) {
        if (checked) {
            if (_paymentMethodTag.value == "net") {
                _paymentMethodTag.value = when (_selectedPaymentMode.value) {
                    PaymentMode.UPI -> "upi"
                    PaymentMode.BANK -> "bank_transfer"
                    PaymentMode.CASH -> "cash"
                }
            }
            _selectedStatus.value = InvoiceStatus.PAID
            val total = effectiveGrandTotal.value
            _paidAmount.value = if (total > 0.0) total.toString().removeSuffix(".0") else ""
        } else {
            selectPaymentPill("net")
        }
    }

    private val _splitPaymentEnabled = MutableStateFlow(false)
    val splitPaymentEnabled: StateFlow<Boolean> = _splitPaymentEnabled.asStateFlow()

    private val _splitRows = MutableStateFlow(
        listOf(SplitPaymentRow(method = "cash"), SplitPaymentRow(method = "upi"))
    )
    val splitRows: StateFlow<List<SplitPaymentRow>> = _splitRows.asStateFlow()

    fun setSplitPaymentEnabled(enabled: Boolean) {
        _splitPaymentEnabled.value = enabled
        if (enabled && _splitRows.value.all { it.amountText.isBlank() }) {
            val total = effectiveGrandTotal.value
            val currentPaid = _paidAmount.value.toDoubleOrNull() ?: 0.0
            val firstVal = when {
                currentPaid > 0.0 && currentPaid < total -> currentPaid
                total > 0.0 -> kotlin.math.floor((total / 2.0) * 100.0) / 100.0
                else -> 0.0
            }
            val secondVal = (total - firstVal).coerceAtLeast(0.0)
            val rows = _splitRows.value.toMutableList()
            if (rows.size >= 2 && firstVal > 0.0) {
                rows[0] = rows[0].copy(
                    method = if (_paymentMethodTag.value == "net") "cash" else _paymentMethodTag.value,
                    amountText = firstVal.toString().removeSuffix(".0")
                )
                rows[1] = rows[1].copy(
                    method = if (rows[0].method == "upi") "cash" else "upi",
                    amountText = if (secondVal > 0.0) secondVal.toString().removeSuffix(".0") else ""
                )
                _splitRows.value = rows
            }
        }
    }

    fun addSplitRow() {
        val nextMethod = when (_splitRows.value.size % 4) {
            0 -> "cash"
            1 -> "upi"
            2 -> "card"
            else -> "bank_transfer"
        }
        _splitRows.value = _splitRows.value + SplitPaymentRow(method = nextMethod)
    }

    fun updateSplitRow(id: String, method: String? = null, amountText: String? = null) {
        _splitRows.value = _splitRows.value.map { row ->
            if (row.id != id) row
            else row.copy(
                method = method ?: row.method,
                amountText = amountText?.filter { it.isDigit() || it == '.' } ?: row.amountText
            )
        }
    }

    fun removeSplitRow(id: String) {
        val remaining = _splitRows.value.filterNot { it.id == id }
        if (remaining.size < 2) {
            _splitPaymentEnabled.value = false
            _splitRows.value = listOf(SplitPaymentRow(method = "cash"), SplitPaymentRow(method = "upi"))
        } else {
            _splitRows.value = remaining
        }
    }

    fun setStatus(status: InvoiceStatus) {
        _selectedStatus.value = status
        if (status == InvoiceStatus.UNPAID) {
            _paymentMethodTag.value = "net"
        } else if (_paymentMethodTag.value == "net") {
            _paymentMethodTag.value = when (_selectedPaymentMode.value) {
                PaymentMode.UPI -> "upi"
                PaymentMode.BANK -> "bank_transfer"
                PaymentMode.CASH -> "cash"
            }
        }
        if (status != InvoiceStatus.PARTIAL) {
            _applyAvailableCredits.value = false
        }
    }

    fun setPaidAmount(amount: String) {
        _paidAmount.value = amount
    }

    fun setPaymentMode(mode: PaymentMode) {
        _selectedPaymentMode.value = mode
        _paymentMethodTag.value = when (mode) {
            PaymentMode.UPI -> "upi"
            PaymentMode.BANK -> "bank_transfer"
            PaymentMode.CASH -> "cash"
        }
    }

    fun addLineItem(item: LineItem) {
        val cap = maxReturnableForTitle(item.title)
        val safeItem = if (cap != null) {
            if (cap <= 0.0001) return
            item.copy(quantity = item.quantity.coerceIn(0.001, cap))
        } else {
            item
        }
        _lineItems.value = _lineItems.value + safeItem
    }

    fun updateItemQuantity(index: Int, qty: Double) {
        val current = _lineItems.value.toMutableList()
        if (index in current.indices) {
            val item = current[index]
            val cap = maxReturnableForTitle(item.title)
            val rounded = kotlin.math.round(qty.coerceAtLeast(0.0) * 1000.0) / 1000.0
            val cleanQty = if (rounded <= 0.0001) 0.0 else rounded
            val safeQty = if (cap != null && cap > 0.0) {
                cleanQty.coerceAtMost(cap)
            } else {
                cleanQty
            }
            current[index] = item.copy(quantity = safeQty)
            _lineItems.value = current
        }
    }

    fun updateItemQuantity(index: Int, qty: Int) = updateItemQuantity(index, qty.toDouble())

    fun updateLineItem(index: Int, updated: LineItem) {
        val current = _lineItems.value.toMutableList()
        if (index in current.indices) {
            val cap = maxReturnableForTitle(updated.title)
            val safeUpdated = if (cap != null && cap > 0.0) {
                updated.copy(quantity = updated.quantity.coerceIn(0.001, cap))
            } else {
                updated
            }
            current[index] = safeUpdated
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

    /**
     * Atomically reconciles line items returned from Voice AI (Edit Invoice or mid-invoice Append),
     * preserving existing itemId/batchId/tax-inclusive metadata where matched and allowing
     * voice removals/clears to delete lines cleanly.
     */
    fun replaceLineItems(items: List<LineItem>) {
        val existing = _lineItems.value
        val existingByProductId = existing.filter { it.productId != null && it.productId > 0L }
            .associateBy { it.productId!! }
        val existingByTitle = existing.associateBy { it.title.trim().lowercase() }
        val reconciled = items.mapIndexedNotNull { idx, item ->
            val matched = item.productId?.takeIf { it > 0L }?.let { existingByProductId[it] }
                ?: existingByTitle[item.title.trim().lowercase()]
            val cap = maxReturnableForTitle(item.title)
            val safeQty = if (cap != null) {
                if (cap <= 0.0001) return@mapIndexedNotNull null
                item.quantity.coerceIn(0.001, cap)
            } else {
                item.quantity
            }
            item.copy(
                itemId = matched?.itemId ?: item.itemId.takeIf { it > 0L } ?: (idx + 1L),
                batchId = matched?.batchId ?: item.batchId,
                isTaxIncluded = matched?.isTaxIncluded ?: item.isTaxIncluded,
                quantity = safeQty
            )
        }
        _lineItems.value = reconciled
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
        val isPurchase = _documentMode.value == DocumentMode.PURCHASE
        val existingIndex = _lineItems.value.indexOfFirst {
            (product.id > 0L && it.itemId == product.id) || it.title.equals(product.name, ignoreCase = true)
        }
        return if (existingIndex >= 0) {
            val existing = _lineItems.value[existingIndex]
            val targetQty = if (incrementIfPresent) existing.quantity + quantity else quantity
            val cap = maxReturnableForTitle(existing.title)
            val safeQty = if (cap != null && cap > 0.0) {
                targetQty.coerceIn(0.001, cap)
            } else {
                targetQty.coerceAtLeast(0.001)
            }
            val updated = existing.copy(quantity = safeQty)
            val current = _lineItems.value.toMutableList()
            current[existingIndex] = updated
            _lineItems.value = current
            updated
        } else {
            val effectiveUnitPrice = if (isPurchase && product.purchasePrice > 0.0) product.purchasePrice else product.defaultPrice
            val lineItem = LineItem(
                itemId = if (product.id > 0) product.id else currentEpochMillis(),
                productId = product.serverProductId?.takeIf { it > 0L },
                sku = product.hsnCode.orEmpty(),
                title = product.name,
                unitPrice = effectiveUnitPrice,
                quantity = quantity.coerceAtLeast(0.001),
                gstRatePercent = product.gstRate,
                isTaxIncluded = if (isPurchase) false else product.isTaxIncluded,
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
        if (trimmed.isBlank()) return false
        val isPurchase = _documentMode.value == DocumentMode.PURCHASE
        val matchedProduct = catalogProducts.value.firstOrNull { prod ->
            prod.barcode.equals(trimmed, ignoreCase = true) ||
                prod.sku.equals(trimmed, ignoreCase = true) ||
                prod.hsnCode.equals(trimmed, ignoreCase = true)
        }
        if (matchedProduct != null) {
            val effectiveProduct = if (isPurchase && matchedProduct.purchasePrice > 0.0) {
                matchedProduct.copy(defaultPrice = matchedProduct.purchasePrice)
            } else {
                matchedProduct
            }
            addProductFromCatalog(effectiveProduct, quantity = 1.0, incrementIfPresent = true)
            return true
        }
        val matchedStock = stockItems.value.firstOrNull {
            it.barcode.equals(trimmed, ignoreCase = true) ||
                it.sku.equals(trimmed, ignoreCase = true)
        }
        if (matchedStock != null) {
            val existingIdx = _lineItems.value.indexOfFirst {
                it.itemId == matchedStock.id || it.title.equals(matchedStock.itemName, ignoreCase = true)
            }
            if (existingIdx >= 0) {
                val cur = _lineItems.value[existingIdx]
                updateItemQuantity(existingIdx, cur.quantity + 1.0)
            } else {
                selectStockItem(matchedStock)
            }
            return true
        }
        return false
    }

    suspend fun lookupAndAddBarcode(scannedCode: String): Boolean {
        if (addFromBarcode(scannedCode)) return true
        val trimmed = scannedCode.trim()
        if (trimmed.isBlank()) return false
        val remoteProd = withContext(Dispatchers.Default) {
            productRepository?.fetchProductByBarcode(_activeCompany.value.id, trimmed)?.getOrNull()
        }
        if (remoteProd != null) {
            val effectiveProduct = if (_documentMode.value == DocumentMode.PURCHASE && remoteProd.purchasePrice > 0.0) {
                remoteProd.copy(defaultPrice = remoteProd.purchasePrice)
            } else {
                remoteProd
            }
            addProductFromCatalog(effectiveProduct, quantity = 1.0, incrementIfPresent = true)
            return true
        }
        return false
    }

    fun resetForNewBill() {
        val isReturnOrPurchase = _documentMode.value == DocumentMode.SALES_RETURN ||
            _documentMode.value == DocumentMode.PURCHASE
        _customerName.value = if (isReturnOrPurchase) "" else "Walk-in Customer"
        _customerPhone.value = ""
        _customerGstin.value = ""
        _customerState.value = ""
        _selectedPartyId.value = 0L
        _availableCreditsForParty.value = 0.0
        _applyAvailableCredits.value = false
        _selectedStatus.value = InvoiceStatus.UNPAID
        _isEditingExistingInvoice.value = false
        _isEditingExistingQuotation.value = false
        _isEditingExistingPurchase.value = false
        editingQuotationId = 0L
        editingQuotationOriginal = null
        editingPurchaseId = 0L
        editingPurchaseOriginal = null
        _existingPaidAmount.value = 0.0
        _existingCreditedAmount.value = 0.0
        _existingReturnedAmount.value = 0.0
        _originalInvoiceGrandTotal.value = 0.0
        _earliestAppliedDate.value = null
        _editReturnedQuotas.value = emptyList()
        _lockedOriginalCustomerName.value = null
        _lockedOriginalCustomerPhone.value = null
        _paidAmount.value = ""
        _selectedPaymentMode.value = PaymentMode.CASH
        _paymentMethodTag.value = if (_selectedStatus.value == InvoiceStatus.UNPAID) "net" else "cash"
        _isManualInvoiceNumber.value = false
        _customRoundOffText.value = ""
        _splitPaymentEnabled.value = false
        _splitRows.value = listOf(SplitPaymentRow(method = "cash"), SplitPaymentRow(method = "upi"))
        _lineItems.value = emptyList()
        _discountState.value = InvoiceDiscountState()
        _remarks.value = ""
        _supplierInvoiceNo.value = ""
        _orderRef.value = ""
        _originalInvoiceId.value = null
        _originalInvoiceNumber.value = ""
        _returnItemQuotas.value = emptyList()
        _isLinkedInvoiceFullyReturned.value = false
        _isLoadingReturnQuotas.value = false
        applyPartyAddresses(null)
        if (_documentMode.value == DocumentMode.PURCHASE) {
            viewModelScope.launch {
                val company = _activeCompany.value
                purchaseRepository?.getNextPurchaseNumber(company.id)?.let { nextNum ->
                    _invoiceNumber.value = nextNum
                }
            }
        }
    }

    fun buildCurrentInvoice(): Invoice {
        val parsedPaid = _paidAmount.value.toDoubleOrNull() ?: 0.0
        val disc = _discountState.value
        val base = createInvoiceUseCase.buildInvoice(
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
        val customAdj = _customRoundOffText.value.trim().toDoubleOrNull()
        return if (customAdj != null) {
            val rawTotal = base.grandTotal - base.roundOff
            val effRoundOff = kotlin.math.floor(customAdj * 100.0 + 0.5) / 100.0
            val effTotal = kotlin.math.floor((rawTotal + effRoundOff).coerceAtLeast(0.0) * 100.0 + 0.5) / 100.0
            val effPaid = when (_selectedStatus.value) {
                InvoiceStatus.PAID -> effTotal
                InvoiceStatus.PARTIAL -> parsedPaid.coerceIn(0.0, effTotal)
                InvoiceStatus.UNPAID -> 0.0
            }
            base.copy(
                roundOff = effRoundOff,
                grandTotal = effTotal,
                paidAmount = effPaid,
                balanceDue = (effTotal - effPaid).coerceAtLeast(0.0)
            )
        } else {
            base
        }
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

    private val _returnItemQuotas = MutableStateFlow<List<com.digitalchopda.shared.domain.model.ReturnItemQuota>>(emptyList())
    val returnItemQuotas: StateFlow<List<com.digitalchopda.shared.domain.model.ReturnItemQuota>> = _returnItemQuotas.asStateFlow()

    private val _isLinkedInvoiceFullyReturned = MutableStateFlow(false)
    val isLinkedInvoiceFullyReturned: StateFlow<Boolean> = _isLinkedInvoiceFullyReturned.asStateFlow()

    private val _isLoadingReturnQuotas = MutableStateFlow(false)
    val isLoadingReturnQuotas: StateFlow<Boolean> = _isLoadingReturnQuotas.asStateFlow()

    private var returnQuotaFetchSeq: Long = 0L
    private var lastHydratedRouteKey: String? = null
    private var didCompleteDocumentSave: Boolean = false

    fun consumeInitialHydration(routeKey: String): Boolean {
        if (didCompleteDocumentSave) return false
        if (lastHydratedRouteKey == routeKey) return false
        lastHydratedRouteKey = routeKey
        return true
    }

    fun isInitialAutoSelectBlocked(): Boolean = didCompleteDocumentSave

    fun markDocumentSaved() {
        didCompleteDocumentSave = true
    }

    fun clearSavedLockForNewEntry() {
        didCompleteDocumentSave = false
    }

    fun quotaForItem(title: String): com.digitalchopda.shared.domain.model.ReturnItemQuota? {
        if (_documentMode.value != DocumentMode.SALES_RETURN || _originalInvoiceId.value == null) return null
        val key = title.trim()
        if (key.isEmpty()) return null
        return _returnItemQuotas.value.firstOrNull { it.productName.trim().equals(key, ignoreCase = true) }
    }

    fun maxReturnableForTitle(title: String): Double? {
        if (_documentMode.value != DocumentMode.SALES_RETURN || _originalInvoiceId.value == null) return null
        val quotas = _returnItemQuotas.value
        if (quotas.isEmpty()) return null
        return quotaForItem(title)?.remainingQuantity ?: 0.0
    }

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
            billingRepository.getRecentInvoicesFlow(company.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredPastInvoicesForReturn: StateFlow<List<InvoiceEntity>> = combine(
        pastInvoices,
        _customerName,
        _customerPhone
    ) { invoices, custName, custPhone ->
        val hasCustomer = custName.isNotBlank() && !custName.equals("Walk-in Customer", ignoreCase = true)
        if (!hasCustomer && custPhone.isBlank()) {
            emptyList()
        } else {
            invoices.filter { inv -> invoiceMatchesCustomer(inv, custName, custPhone) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setSupplierInvoiceNo(no: String) {
        _supplierInvoiceNo.value = no
    }

    fun setReturnReason(reason: String) {
        _returnReason.value = reason
    }

    fun setRemarks(rem: String) {
        _remarks.value = rem
    }

    private fun applyReturnQuotas(quotas: List<com.digitalchopda.shared.domain.model.ReturnItemQuota>) {
        _returnItemQuotas.value = quotas
        val allDone = quotas.isNotEmpty() && quotas.all { it.isFullyReturned }
        _isLinkedInvoiceFullyReturned.value = allDone
        _lineItems.value = quotas.filter { !it.isFullyReturned }.map { q ->
            LineItem(
                itemId = if (q.itemId > 0L) q.itemId else currentEpochMillis(),
                productId = q.productId,
                sku = q.sku,
                title = q.productName,
                unitPrice = q.unitPrice,
                quantity = q.remainingQuantity,
                gstRatePercent = q.gstRatePercent,
                isTaxIncluded = q.isTaxIncluded,
                unit = q.unit
            )
        }
    }

    fun clearLinkedInvoiceForReturn() {
        returnQuotaFetchSeq++
        _originalInvoiceId.value = null
        _originalInvoiceNumber.value = ""
        _returnItemQuotas.value = emptyList()
        _isLinkedInvoiceFullyReturned.value = false
        _isLoadingReturnQuotas.value = false
        _lineItems.value = emptyList()
    }

    fun selectInvoiceForReturn(invoice: InvoiceEntity) {
        val seq = ++returnQuotaFetchSeq
        _originalInvoiceId.value = invoice.id
        _originalInvoiceNumber.value = invoice.invoiceNumber
        _customerName.value = invoice.customerName
        _customerPhone.value = invoice.customerPhone
        _returnItemQuotas.value = emptyList()
        _isLinkedInvoiceFullyReturned.value = false
        _isLoadingReturnQuotas.value = true

        viewModelScope.launch {
            val cust = customerRepository.resolveCustomer(_activeCompany.value.id, invoice.customerName, invoice.customerPhone)
            if (cust != null) {
                _customerGstin.value = cust.gstin
                _customerState.value = cust.state
            }

            val companyId = _activeCompany.value.id
            val catalog = catalogProducts.value
            val hasServerOrder = invoice.serverOrderId != null && invoice.serverOrderId > 0L
            val canShowLocalImmediately = invoice.itemsJson.isNotBlank() || !hasServerOrder
            val localQuotas = if (canShowLocalImmediately) {
                withContext(Dispatchers.Default) {
                    creditNoteRepository?.computeLocalReturnItemQuotas(companyId, invoice, emptyList())
                        ?: com.digitalchopda.shared.domain.model.buildReturnItemQuotas(
                            DocumentItemParser.parseLineItems(
                                itemsJson = invoice.itemsJson,
                                itemsSummary = invoice.itemsSummary,
                                defaultSubtotal = invoice.subtotal,
                                allowCatalogFallback = false
                            ),
                            emptyMap()
                        )
                }
            } else {
                emptyList()
            }
            if (seq != returnQuotaFetchSeq) return@launch
            if (localQuotas.isNotEmpty()) {
                applyReturnQuotas(localQuotas)
            }

            val remoteQuotas = withContext(Dispatchers.Default) {
                creditNoteRepository?.fetchAuthoritativeReturnItemQuotas(companyId, invoice, catalog)
            }
            if (seq != returnQuotaFetchSeq) return@launch
            if (!remoteQuotas.isNullOrEmpty()) {
                applyReturnQuotas(remoteQuotas)
            } else if (!canShowLocalImmediately) {
                val fallbackQuotas = withContext(Dispatchers.Default) {
                    creditNoteRepository?.computeLocalReturnItemQuotas(companyId, invoice, emptyList())
                        ?: com.digitalchopda.shared.domain.model.buildReturnItemQuotas(
                            DocumentItemParser.parseLineItems(
                                itemsJson = invoice.itemsJson,
                                itemsSummary = invoice.itemsSummary,
                                defaultSubtotal = invoice.subtotal,
                                allowCatalogFallback = false
                            ),
                            emptyMap()
                        )
                }
                if (seq != returnQuotaFetchSeq) return@launch
                if (fallbackQuotas.isNotEmpty()) {
                    applyReturnQuotas(fallbackQuotas)
                }
            }
            _isLoadingReturnQuotas.value = false
        }
    }

    fun setQuotationDocType(type: String) {
        val normalized = if (type == "proforma") "proforma" else "quotation"
        _quotationDocType.value = normalized
        if (_documentMode.value == DocumentMode.QUOTATION && editingQuotationId == 0L) {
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

    fun loadDocumentForEdit(docType: String, docId: Long, isClone: Boolean = false) {
        viewModelScope.launch {
            if (docType.equals("quotation", ignoreCase = true)) {
                _documentMode.value = DocumentMode.QUOTATION
                val quote = quotationRepository?.getQuotationById(docId)
                if (quote != null) {
                    if (!isClone) {
                        editingQuotationId = quote.id
                        editingQuotationOriginal = quote
                        _isEditingExistingQuotation.value = true
                        _invoiceNumber.value = quote.quotationNumber
                    } else {
                        editingQuotationId = 0L
                        editingQuotationOriginal = null
                        _isEditingExistingQuotation.value = false
                        _invoiceNumber.value = quotationRepository?.getNextQuotationNumber(_activeCompany.value.id, quote.docType)
                            ?: quote.quotationNumber
                    }
                    _quotationDocType.value = quote.docType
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
                    _discountState.value = InvoiceDiscountState(
                        discountType = quote.discountType,
                        discountMode = quote.discountMode,
                        discountValueText = if (quote.discountValue > 0.0) quote.discountValue.toString().removeSuffix(".0") else "",
                        isBeforeTax = quote.isDiscountBeforeTax
                    )
                    val cust = customerRepository.resolveCustomer(_activeCompany.value.id, quote.customerName, quote.customerPhone)
                    if (cust != null) {
                        _selectedPartyId.value = cust.id
                        _customerGstin.value = cust.gstin
                        _customerState.value = cust.state
                        applyPartyAddresses(cust)
                    } else {
                        _selectedPartyId.value = 0L
                        applyPartyAddresses(null)
                    }
                    if (!quote.quotationDate.isNullOrBlank()) _invoiceDate.value = quote.quotationDate.take(10)
                    if (!quote.billingAddress.isNullOrBlank()) _billingAddress.value = quote.billingAddress
                    if (!quote.billingCity.isNullOrBlank()) _billingCity.value = quote.billingCity
                    if (!quote.billingState.isNullOrBlank()) {
                        _billingState.value = quote.billingState
                        _customerState.value = quote.billingState
                    }
                    if (!quote.billingPincode.isNullOrBlank()) _billingPincode.value = quote.billingPincode
                    if (!quote.shippingAddress.isNullOrBlank()) {
                        _shippingAddress.value = quote.shippingAddress
                        _shippingSameAsBilling.value = quote.shippingAddress.equals(_billingAddress.value, ignoreCase = true)
                    }
                    if (!quote.shippingCity.isNullOrBlank()) _shippingCity.value = quote.shippingCity
                    if (!quote.shippingState.isNullOrBlank()) _shippingState.value = quote.shippingState
                    if (!quote.shippingPincode.isNullOrBlank()) _shippingPincode.value = quote.shippingPincode
                }
            } else if (docType.equals("purchase", ignoreCase = true)) {
                _documentMode.value = DocumentMode.PURCHASE
                val pur = purchaseRepository?.getPurchaseById(docId)
                if (pur != null) {
                    if (!isClone) {
                        editingPurchaseId = pur.id
                        editingPurchaseOriginal = pur
                        _isEditingExistingPurchase.value = true
                        _existingPaidAmount.value = pur.paidAmount.coerceAtLeast(0.0)
                        _originalInvoiceGrandTotal.value = pur.grandTotal
                        _invoiceNumber.value = pur.purchaseNumber
                        _supplierInvoiceNo.value = pur.supplierInvoiceNo.ifBlank { pur.vendorBillNumber }
                        _selectedStatus.value = when (pur.paymentStatus.trim().lowercase()) {
                            "paid" -> InvoiceStatus.PAID
                            "partially_paid", "partial" -> InvoiceStatus.PARTIAL
                            else -> InvoiceStatus.UNPAID
                        }
                        _paidAmount.value = if (pur.paidAmount > 0.0) pur.paidAmount.toString().removeSuffix(".0") else ""
                        _selectedPaymentMode.value = when (pur.paymentMethod.trim().lowercase()) {
                            "upi" -> PaymentMode.UPI
                            "bank", "bank_transfer", "neft", "rtgs", "imps", "cheque", "card" -> PaymentMode.BANK
                            else -> PaymentMode.CASH
                        }
                    } else {
                        editingPurchaseId = 0L
                        editingPurchaseOriginal = null
                        _isEditingExistingPurchase.value = false
                        _existingPaidAmount.value = 0.0
                        _existingReturnedAmount.value = 0.0
                        _originalInvoiceGrandTotal.value = 0.0
                        _invoiceNumber.value = purchaseRepository?.getNextPurchaseNumber(_activeCompany.value.id)
                            ?: "PUR-${(currentEpochMillis() % 10000).toString().padStart(4, '0')}"
                        _supplierInvoiceNo.value = ""
                        _selectedStatus.value = InvoiceStatus.UNPAID
                        _paidAmount.value = ""
                    }
                    _remarks.value = pur.notes
                    _selectedGodownId.value = pur.godownId
                    if (pur.purchaseDate > 0L) {
                        _invoiceDate.value = com.digitalchopda.shared.platformFormatDate(pur.purchaseDate, "yyyy-MM-dd")
                    }
                    val cust = customerRepository.getCustomerById(pur.supplierId)
                        ?: customerRepository.getCustomerByIdOrServerId(pur.supplierId)
                    val supplier = if (cust == null) customerRepository.getSupplierById(pur.supplierId) else null
                    val resolvedCust = cust ?: supplier?.let {
                        customerRepository.resolveCustomer(_activeCompany.value.id, it.name, it.phone)
                    }
                    _customerName.value = resolvedCust?.name ?: supplier?.name ?: "Supplier"
                    _customerPhone.value = resolvedCust?.phone ?: supplier?.phone ?: ""
                    _customerGstin.value = resolvedCust?.gstin ?: supplier?.gstin ?: ""
                    _customerState.value = resolvedCust?.state ?: ""
                    _selectedPartyId.value = resolvedCust?.id ?: pur.supplierId
                    resolvedCust?.let { applyPartyAddresses(it) }

                    val catalog = catalogProducts.value
                    _lineItems.value = pur.items.mapIndexed { idx, pItem ->
                        val matchedProd = catalog.firstOrNull { it.name.equals(pItem.productName, ignoreCase = true) }
                        LineItem(
                            itemId = matchedProd?.id ?: (currentEpochMillis() + idx),
                            sku = pItem.hsnCode ?: matchedProd?.hsnCode.orEmpty(),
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
                    if (!isClone) {
                        editingInvoiceId = inv.id
                        editingIdempotencyKey = inv.idempotencyKey
                        _isEditingExistingInvoice.value = true
                        _existingPaidAmount.value = inv.paidAmount.coerceAtLeast(0.0)
                        _originalInvoiceGrandTotal.value = inv.grandTotal
                        _lockedOriginalCustomerName.value = inv.customerName
                        _lockedOriginalCustomerPhone.value = inv.customerPhone
                        _invoiceNumber.value = inv.invoiceNumber
                        try {
                            _selectedStatus.value = InvoiceStatus.valueOf(inv.status)
                        } catch (_: Exception) {}
                        if (inv.paidAmount > 0.0) {
                            _paidAmount.value = inv.paidAmount.toString()
                        }
                    } else {
                        _isEditingExistingInvoice.value = false
                        _existingPaidAmount.value = 0.0
                        _existingCreditedAmount.value = 0.0
                        _existingReturnedAmount.value = 0.0
                        _originalInvoiceGrandTotal.value = 0.0
                        _earliestAppliedDate.value = null
                        _editReturnedQuotas.value = emptyList()
                        _lockedOriginalCustomerName.value = null
                        _lockedOriginalCustomerPhone.value = null
                        _selectedStatus.value = InvoiceStatus.UNPAID
                        _paidAmount.value = ""
                    }
                    _customerName.value = inv.customerName
                    _customerPhone.value = inv.customerPhone
                    try {
                        _selectedPaymentMode.value = PaymentMode.valueOf(inv.paymentMode)
                    } catch (_: Exception) {}
                    val items = DocumentItemParser.parseLineItems(
                        itemsJson = inv.itemsJson,
                        itemsSummary = inv.itemsSummary,
                        defaultSubtotal = inv.subtotal,
                        allowCatalogFallback = false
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
                        applyPartyAddresses(cust)
                    }
                    if (!inv.invoiceDate.isNullOrBlank()) _invoiceDate.value = inv.invoiceDate.take(10)
                    if (!inv.dueDate.isNullOrBlank()) _dueDate.value = inv.dueDate.take(10)
                    if (!inv.orderRef.isNullOrBlank()) _orderRef.value = inv.orderRef
                    if (inv.billingAddressId != null) _billingAddressId.value = inv.billingAddressId
                    if (!inv.billingName.isNullOrBlank()) _billingName.value = inv.billingName
                    if (!inv.billingPhone.isNullOrBlank()) _billingPhone.value = inv.billingPhone
                    if (!inv.billingAddress.isNullOrBlank()) _billingAddress.value = inv.billingAddress
                    if (!inv.billingCity.isNullOrBlank()) _billingCity.value = inv.billingCity
                    if (!inv.billingState.isNullOrBlank()) {
                        _billingState.value = inv.billingState
                        _customerState.value = inv.billingState
                    }
                    if (!inv.billingPincode.isNullOrBlank()) _billingPincode.value = inv.billingPincode
                    if (inv.shippingAddressId != null) _shippingAddressId.value = inv.shippingAddressId
                    if (!inv.shippingName.isNullOrBlank()) _shippingName.value = inv.shippingName
                    if (!inv.shippingPhone.isNullOrBlank()) _shippingPhone.value = inv.shippingPhone
                    if (!inv.shippingAddress.isNullOrBlank()) {
                        _shippingAddress.value = inv.shippingAddress
                        _shippingSameAsBilling.value = inv.shippingAddress.equals(_billingAddress.value, ignoreCase = true)
                    }
                    if (!inv.shippingCity.isNullOrBlank()) _shippingCity.value = inv.shippingCity
                    if (!inv.shippingState.isNullOrBlank()) _shippingState.value = inv.shippingState
                    if (!inv.shippingPincode.isNullOrBlank()) _shippingPincode.value = inv.shippingPincode

                    if (!isClone) {
                        val compId = _activeCompany.value.id
                        val impact = withContext(Dispatchers.Default) {
                            billingRepository.fetchOrderImpact(compId, inv).getOrNull()
                        }
                        if (impact != null) {
                            val impactPaid = impact.payments.sumOf {
                                if (it.totalSettledAmount > 0.0) it.totalSettledAmount else it.allocatedAmount
                            }
                            if (impactPaid > _existingPaidAmount.value) {
                                _existingPaidAmount.value = impactPaid
                            }
                            val impactCredited = impact.creditNotes.sumOf {
                                if (it.totalAmount > 0.0) it.totalAmount else it.amount
                            }
                            _existingCreditedAmount.value = impactCredited
                            _existingReturnedAmount.value = impactCredited
                            val dates = buildList {
                                impact.payments.forEach { p ->
                                    p.paidAt?.trim()?.take(10)?.takeIf { it.length == 10 }?.let { add(it) }
                                }
                                impact.creditNotes.forEach { cn ->
                                    cn.creditNoteDate?.trim()?.take(10)?.takeIf { it.length == 10 }?.let { add(it) }
                                }
                            }
                            _earliestAppliedDate.value = dates.minOrNull()
                        }
                        val catalog = catalogProducts.value
                        val localQuotas = withContext(Dispatchers.Default) {
                            creditNoteRepository?.computeLocalReturnItemQuotas(compId, inv, catalog)
                        }.orEmpty()
                        if (localQuotas.any { it.alreadyReturnedQuantity > 0.001 }) {
                            _editReturnedQuotas.value = localQuotas
                        }
                        val remoteQuotas = withContext(Dispatchers.Default) {
                            creditNoteRepository?.fetchAuthoritativeReturnItemQuotas(compId, inv, catalog)
                        }.orEmpty()
                        if (remoteQuotas.any { it.alreadyReturnedQuantity > 0.001 }) {
                            _editReturnedQuotas.value = remoteQuotas
                            val retAmt = remoteQuotas.sumOf { q ->
                                q.alreadyReturnedQuantity * q.unitPrice * (1.0 + q.gstRatePercent / 100.0)
                            }
                            if (retAmt > _existingReturnedAmount.value) {
                                _existingReturnedAmount.value = retAmt
                            }
                        }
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
        val activeItems = _lineItems.value.filter { it.quantity > 0.0001 }
        if (activeItems.isEmpty()) {
            onError(IllegalStateException("Please set quantity greater than 0 for at least one item"))
            return
        }
        val badPrice = activeItems.firstOrNull { it.unitPrice < 0.0 }
        if (badPrice != null) {
            onError(IllegalStateException("Unit price cannot be negative for \"${badPrice.title}\""))
            return
        }
        val editGuardErr = computeEditValidationError(
            isEditInv = _isEditingExistingInvoice.value && _documentMode.value == DocumentMode.INVOICE,
            grandTotal = taxCalculation.value.grandTotal,
            paid = _existingPaidAmount.value,
            credited = _existingCreditedAmount.value,
            returned = _existingReturnedAmount.value,
            origGrandTotal = _originalInvoiceGrandTotal.value,
            items = activeItems,
            retQuotas = _editReturnedQuotas.value,
            custName = _customerName.value,
            custPhone = _customerPhone.value,
            invDate = _invoiceDate.value,
            earliestApplied = _earliestAppliedDate.value
        )
        if (editGuardErr != null) {
            onError(IllegalStateException(editGuardErr))
            return
        }
        _isSaving.value = true
        viewModelScope.launch {
            try {
                val company = _activeCompany.value
                val parsedPaid = _paidAmount.value.toDoubleOrNull() ?: 0.0
                if (parsedPaid < 0.0) {
                    throw IllegalStateException("Paid amount cannot be negative")
                }
                val currentMode = _documentMode.value

                when (currentMode) {
                    DocumentMode.PURCHASE -> {
                        val purchaseRepo = purchaseRepository
                            ?: throw IllegalStateException("PurchaseRepository is not provided")
                        val partyId = _selectedPartyId.value
                        if (partyId <= 0L || _customerName.value.isBlank() || _customerName.value.equals("Walk-in Customer", ignoreCase = true)) {
                            throw IllegalStateException("Please select a supplier before saving purchase bill")
                        }

                        val domainItems = activeItems.map { item ->
                            val effectiveUnitPrice = if (item.quantity > 0.0) item.subtotal / item.quantity else item.baseUnitPrice
                            PurchaseItem(
                                productName = item.title,
                                quantity = item.quantity.toDouble(),
                                unitPrice = effectiveUnitPrice,
                                gstRate = item.gstRatePercent,
                                hsnCode = item.sku.trim().ifBlank { null }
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
                        val trimmedPurchaseNum = _invoiceNumber.value.trim()
                        if (isPurchaseEdit && trimmedPurchaseNum.isBlank()) {
                            throw IllegalStateException("Purchase number cannot be empty")
                        }
                        if (trimmedPurchaseNum.isNotBlank()) {
                            val dupPur = purchaseRepo.getPurchaseByNumber(company.id, trimmedPurchaseNum)
                            if (dupPur != null && (!isPurchaseEdit || dupPur.id != editingPurchaseId)) {
                                throw IllegalStateException("Purchase number \"$trimmedPurchaseNum\" already exists. Please choose a different number.")
                            }
                        }
                        val origPurchase = editingPurchaseOriginal
                        val serverPurId = origPurchase?.let {
                            it.serverPurchaseId ?: purchaseRepo.getServerPurchaseId(it.id).takeIf { sid -> sid != it.id }
                        }
                        val godownTarget = if (company.multiGodownEnabled) _selectedGodownId.value else origPurchase?.godownId
                        val purchaseId: Long = if (isPurchaseEdit && serverPurId != null && serverPurId > 0L) {
                            val contactServerId = customerRepository.resolveContactServerId(partyId)
                            val req = com.digitalchopda.shared.network.ApiCreatePurchaseRequest(
                                contactId = contactServerId,
                                purchaseNumber = trimmedPurchaseNum.ifBlank { null },
                                supplierInvoiceNo = suppInv,
                                purchaseDate = _invoiceDate.value.takeIf { it.isNotBlank() },
                                paymentStatus = origPurchase.paymentStatus,
                                paymentMethod = origPurchase.paymentMethod,
                                paidAmount = origPurchase.paidAmount,
                                items = domainItems.map { item ->
                                    com.digitalchopda.shared.network.ApiPurchaseItemRequest(
                                        productName = item.productName,
                                        quantity = item.quantity,
                                        unitPrice = item.unitPrice,
                                        gstRate = item.gstRate,
                                        hsnCode = item.hsnCode
                                    )
                                },
                                notes = _remarks.value,
                                godownId = godownTarget
                            )
                            val updateRes = purchaseRepo.updatePurchaseRemote(serverPurId, req)
                            if (updateRes.isFailure) {
                                throw updateRes.exceptionOrNull() ?: RuntimeException("Failed to update purchase")
                            }
                            try { purchaseRepo.syncPurchasesWithServer(company.id) } catch (_: Exception) {}
                            editingPurchaseId
                        } else if (isPurchaseEdit) {
                            val localUpdateRes = purchaseRepo.updateLocalPurchase(
                                purchaseId = editingPurchaseId,
                                supplierId = partyId,
                                supplierInvoiceNo = suppInv,
                                items = domainItems,
                                paymentStatus = payStatus,
                                paymentMethod = payMethod,
                                notes = _remarks.value,
                                paidAmount = parsedPaid,
                                godownId = godownTarget,
                                purchaseNumber = trimmedPurchaseNum.ifBlank { null },
                                purchaseDate = _invoiceDate.value.trim().ifBlank { null },
                                preservePayment = true
                            )
                            if (localUpdateRes.isFailure) {
                                throw localUpdateRes.exceptionOrNull() ?: RuntimeException("Failed to update local purchase")
                            }
                            localUpdateRes.getOrNull() ?: editingPurchaseId
                        } else {
                            val recordRes = purchaseRepo.recordPurchase(
                                companyId = company.id,
                                supplierId = partyId,
                                supplierInvoiceNo = suppInv,
                                items = domainItems,
                                paymentStatus = payStatus,
                                paymentMethod = payMethod,
                                notes = _remarks.value,
                                paidAmount = parsedPaid,
                                godownId = if (company.multiGodownEnabled) _selectedGodownId.value else null,
                                purchaseNumber = _invoiceNumber.value.trim().ifBlank { null },
                                purchaseDate = _invoiceDate.value.trim().ifBlank { null }
                            )
                            if (recordRes.isFailure) {
                                throw recordRes.exceptionOrNull() ?: RuntimeException("Failed to record purchase")
                            }
                            recordRes.getOrNull() ?: 0L
                        }
                        editingPurchaseId = 0L
                        editingPurchaseOriginal = null
                        _isEditingExistingPurchase.value = false
                        val savedPurchase = purchaseRepo.getPurchaseById(purchaseId)
                        val supplierDisplayName = _customerName.value.ifBlank { "Supplier" }
                        val supplierDisplayPhone = _customerPhone.value
                        val purchaseInvoice = createInvoiceUseCase.buildInvoice(
                            company = company,
                            invoiceNumber = savedPurchase?.purchaseNumber ?: suppInv,
                            customerName = supplierDisplayName,
                            customerPhone = supplierDisplayPhone,
                            items = activeItems,
                            isInterState = isInterstate.value,
                            status = _selectedStatus.value,
                            paymentMode = _selectedPaymentMode.value,
                            paidAmount = savedPurchase?.paidAmount ?: parsedPaid,
                            godownId = if (company.multiGodownEnabled) _selectedGodownId.value else null
                        ).copy(
                            id = purchaseId,
                            serverOrderId = savedPurchase?.serverPurchaseId ?: serverPurId
                        )

                        val pdfPath = withContext(Dispatchers.Default) {
                            val purForPdf = savedPurchase ?: com.digitalchopda.shared.domain.model.Purchase(
                                id = purchaseId,
                                companyId = company.id,
                                supplierId = partyId,
                                purchaseNumber = purchaseInvoice.invoiceNumber,
                                vendorBillNumber = suppInv,
                                supplierInvoiceNo = suppInv,
                                subtotal = purchaseInvoice.subtotal,
                                taxAmount = purchaseInvoice.cgst + purchaseInvoice.sgst + purchaseInvoice.igst,
                                grandTotal = purchaseInvoice.grandTotal,
                                paidAmount = purchaseInvoice.paidAmount,
                                paymentStatus = payStatus,
                                paymentMethod = payMethod,
                                notes = _remarks.value,
                                items = domainItems
                            )
                            pdfStorage.generateOfflinePurchasePdf(
                                company = company,
                                purchase = purForPdf,
                                supplierName = supplierDisplayName,
                                supplierPhone = supplierDisplayPhone
                            ) ?: ""
                        }
                        _isSaving.value = false
                        onSuccess(purchaseInvoice, pdfPath)
                    }

                    DocumentMode.SALES_RETURN -> {
                        val creditNoteRepo = creditNoteRepository
                            ?: throw IllegalStateException("CreditNoteRepository is not provided")

                        if (_originalInvoiceId.value != null && _returnItemQuotas.value.isNotEmpty()) {
                            if (_isLinkedInvoiceFullyReturned.value || _returnItemQuotas.value.all { it.isFullyReturned }) {
                                throw IllegalStateException("All items on invoice ${_originalInvoiceNumber.value} have already been returned.")
                            }
                            for (item in activeItems) {
                                val quota = quotaForItem(item.title)
                                    ?: throw IllegalStateException("Item \"${item.title}\" is not part of linked invoice ${_originalInvoiceNumber.value}.")
                                if (quota.remainingQuantity <= 0.0001) {
                                    throw IllegalStateException("\"${item.title}\" has already been 100% returned on ${_originalInvoiceNumber.value}.")
                                }
                                if (item.quantity > quota.remainingQuantity + 0.001) {
                                    throw IllegalStateException(
                                        "Cannot return ${com.digitalchopda.shared.domain.model.formatQuantity(item.quantity)} of \"${item.title}\". Only ${com.digitalchopda.shared.domain.model.formatQuantity(quota.remainingQuantity)} remaining returnable."
                                    )
                                }
                            }
                        }

                        val calc = createInvoiceUseCase.calculateTaxes(activeItems, isInterState = isInterstate.value, autoRoundOff = false)
                        val subtotal = calc.subtotal
                        val totalTax = calc.totalTax
                        val grandRefundTotal = calc.grandTotal
                        val summary = activeItems.joinToString(", ") { "${it.title} (x${com.digitalchopda.shared.domain.model.formatQuantity(it.quantity)})" }
                        val itemsJson = DocumentItemParser.toJson(activeItems)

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

                        val dispatchRes = creditNoteRepo.createAndDispatchCreditNote(entity)
                        if (dispatchRes.isFailure) {
                            throw (dispatchRes.exceptionOrNull() ?: IllegalStateException("Failed to create credit note"))
                        }
                        val savedEntity = dispatchRes.getOrThrow()
                        val newId = savedEntity.id

                        val resolvedServerCnId = savedEntity.serverCreditNoteId
                        val pdfFile = withContext(Dispatchers.Default) {
                            val serverCnId = resolvedServerCnId
                            val backendPdf = if (serverCnId != null && serverCnId > 0L) {
                                try {
                                    creditNoteRepo.downloadBackendCreditNotePdf(
                                        creditNoteId = serverCnId,
                                        filename = "CreditNote_${savedEntity.creditNoteNumber.replace('/', '_')}.pdf"
                                    )
                                } catch (_: Exception) { null }
                            } else null
                            backendPdf ?: pdfStorage.generateOfflineCreditNotePdf(company, savedEntity, activeItems) ?: ""
                        }

                        val returnInvoice = createInvoiceUseCase.buildInvoice(
                            company = company,
                            invoiceNumber = savedEntity.creditNoteNumber,
                            customerName = savedEntity.customerName,
                            customerPhone = savedEntity.customerPhone,
                            items = activeItems,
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
                        val effBillAddr = _billingAddress.value.trim().ifBlank { null }
                        val effBillCity = _billingCity.value.trim().ifBlank { null }
                        val effBillState = _billingState.value.trim().ifBlank { _customerState.value.trim() }.ifBlank { null }
                        val effBillPin = _billingPincode.value.trim().ifBlank { null }
                        val effShipAddr = if (_shippingSameAsBilling.value) effBillAddr else _shippingAddress.value.trim().ifBlank { effBillAddr }
                        val effShipCity = if (_shippingSameAsBilling.value) effBillCity else _shippingCity.value.trim().ifBlank { effBillCity }
                        val effShipState = if (_shippingSameAsBilling.value) effBillState else _shippingState.value.trim().ifBlank { effBillState }
                        val effShipPin = if (_shippingSameAsBilling.value) effBillPin else _shippingPincode.value.trim().ifBlank { effBillPin }
                        val invoice = createInvoiceUseCase.buildInvoice(
                            company = company,
                            invoiceNumber = _invoiceNumber.value,
                            customerName = _customerName.value,
                            customerPhone = _customerPhone.value,
                            items = activeItems,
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
                            godownId = if (company.multiGodownEnabled) _selectedGodownId.value else null,
                            invoiceDate = _invoiceDate.value.trim().ifBlank { null },
                            dueDate = _dueDate.value.trim().ifBlank { null },
                            orderRef = _orderRef.value.trim().ifBlank { null },
                            billingAddressId = _billingAddressId.value,
                            billingName = _billingName.value.trim().ifBlank { null },
                            billingPhone = _billingPhone.value.trim().ifBlank { null },
                            billingAddress = effBillAddr,
                            billingCity = effBillCity,
                            billingState = effBillState,
                            billingPincode = effBillPin,
                            shippingAddressId = _shippingAddressId.value,
                            shippingName = _shippingName.value.trim().ifBlank { null },
                            shippingPhone = _shippingPhone.value.trim().ifBlank { null },
                            shippingAddress = effShipAddr,
                            shippingCity = effShipCity,
                            shippingState = effShipState,
                            shippingPincode = effShipPin,
                            shippingGstin = _shippingGstin.value.trim().ifBlank { null },
                            shippingLegalName = _shippingLegalName.value.trim().ifBlank { null }
                        ).copy(notes = _remarks.value.trim().ifBlank { null })
                        val cleanNumber = invoice.invoiceNumber.replace(com.digitalchopda.shared.util.PhoneSanitizer.SANITIZE_FILENAME_REGEX, "_")
                        val summary = invoice.items.joinToString(", ") { "${it.title} (x${com.digitalchopda.shared.domain.model.formatQuantity(it.quantity)})" }
                        val itemsJson = DocumentItemParser.toJson(invoice.items)
                        val qDocType = _quotationDocType.value
                        val proformaNum = if (qDocType == "proforma") invoice.invoiceNumber else null
                        val isQuotationEdit = editingQuotationId > 0L
                        val existingQuote = editingQuotationOriginal
                        if (isQuotationEdit && existingQuote?.status?.equals("CONVERTED", ignoreCase = true) == true) {
                            throw IllegalStateException("Converted quotation cannot be edited.")
                        }
                        val trimmedQuoteNum = invoice.invoiceNumber.trim()
                        if (isQuotationEdit && trimmedQuoteNum.isBlank()) {
                            throw IllegalStateException("${if (qDocType == "proforma") "Pro-Forma" else "Quotation"} number cannot be empty.")
                        }
                        if (trimmedQuoteNum.isNotBlank()) {
                            val dupQuote = quotationRepository?.getQuotationByNumberAndType(company.id, trimmedQuoteNum, qDocType)
                            if (dupQuote != null && (!isQuotationEdit || dupQuote.id != editingQuotationId)) {
                                val docLabel = if (qDocType == "proforma") "Pro-Forma" else "Quotation"
                                throw IllegalStateException("$docLabel number \"$trimmedQuoteNum\" already exists. Please choose a different number.")
                            }
                        }
                        val serverQId = existingQuote?.serverQuotationId
                        val quotationRes = when {
                            isQuotationEdit && serverQId != null && serverQId > 0L -> {
                                billingRepository.updateAndDispatchQuotation(
                                    serverQuotationId = serverQId,
                                    invoice = invoice,
                                    docType = qDocType,
                                    proformaNumber = proformaNum
                                )
                            }
                            isQuotationEdit -> {
                                val updatedDraft = QuotationEntity(
                                    id = editingQuotationId,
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
                                    discountType = invoice.discountType,
                                    discountMode = invoice.discountMode,
                                    discountValue = invoice.discountValue,
                                    discountAmount = invoice.discountAmount,
                                    isDiscountBeforeTax = invoice.isDiscountBeforeTax,
                                    quotationDate = invoice.invoiceDate,
                                    billingAddress = invoice.billingAddress,
                                    billingCity = invoice.billingCity,
                                    billingState = invoice.billingState,
                                    billingPincode = invoice.billingPincode,
                                    shippingAddress = invoice.shippingAddress,
                                    shippingCity = invoice.shippingCity,
                                    shippingState = invoice.shippingState,
                                    shippingPincode = invoice.shippingPincode,
                                    clientReferenceId = existingQuote?.clientReferenceId ?: generateUuid(),
                                    syncStatus = "PENDING_SYNC",
                                    serverQuotationId = null,
                                    createdAt = existingQuote?.createdAt ?: currentEpochMillis()
                                )
                                quotationRepository?.updateQuotation(updatedDraft)
                                val synced = quotationRepository?.syncQuotationById(editingQuotationId)
                                if (synced?.isSuccess == true) {
                                    Result.success(synced.getOrNull()?.serverQuotationId ?: 0L)
                                } else {
                                    Result.failure(synced?.exceptionOrNull() ?: IllegalStateException("Saved locally; sync pending"))
                                }
                            }
                            else -> {
                                billingRepository.saveAndDispatchQuotation(
                                    company = company,
                                    invoice = invoice,
                                    docType = qDocType,
                                    proformaNumber = proformaNum
                                )
                            }
                        }
                        val qErr = quotationRes.exceptionOrNull()
                        if (qErr is com.digitalchopda.shared.data.repository.ServerValidationException) {
                            throw qErr
                        }
                        val qId = quotationRes.getOrNull()?.takeIf { it > 0L } ?: serverQId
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
                            discountType = invoice.discountType,
                            discountMode = invoice.discountMode,
                            discountValue = invoice.discountValue,
                            discountAmount = invoice.discountAmount,
                            isDiscountBeforeTax = invoice.isDiscountBeforeTax,
                            quotationDate = invoice.invoiceDate,
                            billingAddress = invoice.billingAddress,
                            billingCity = invoice.billingCity,
                            billingState = invoice.billingState,
                            billingPincode = invoice.billingPincode,
                            shippingAddress = invoice.shippingAddress,
                            shippingCity = invoice.shippingCity,
                            shippingState = invoice.shippingState,
                            shippingPincode = invoice.shippingPincode,
                            clientReferenceId = existingQuote?.clientReferenceId ?: generateUuid(),
                            syncStatus = if (qId != null && qId > 0) "SYNCED" else "PENDING_SYNC",
                            serverQuotationId = qId,
                            createdAt = existingQuote?.createdAt ?: currentEpochMillis()
                        )
                        val localQuotationId = if (isQuotationEdit) {
                            quotationRepository?.updateQuotation(quotationEntity)
                            editingQuotationId
                        } else {
                            quotationRepository?.createQuotation(quotationEntity) ?: 0L
                        }
                        editingQuotationId = 0L
                        editingQuotationOriginal = null
                        _isEditingExistingQuotation.value = false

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
                                items = activeItems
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
                        val isEditFlow = editingInvoiceId > 0L
                        val trimmedInvNum = _invoiceNumber.value.trim()
                        if (isEditFlow && trimmedInvNum.isBlank()) {
                            throw IllegalStateException("Invoice number cannot be empty")
                        }
                        if (trimmedInvNum.isNotBlank()) {
                            val dupInv = billingRepository.getInvoiceByNumber(company.id, trimmedInvNum)
                            if (dupInv != null && (!isEditFlow || dupInv.id != editingInvoiceId)) {
                                throw IllegalStateException("Invoice number \"$trimmedInvNum\" already exists. Please choose a different number.")
                            }
                        }
                        val disc = _discountState.value
                        val effBillAddr = _billingAddress.value.trim().ifBlank { null }
                        val effBillCity = _billingCity.value.trim().ifBlank { null }
                        val effBillState = _billingState.value.trim().ifBlank { _customerState.value.trim() }.ifBlank { null }
                        val effBillPin = _billingPincode.value.trim().ifBlank { null }
                        val effShipAddr = if (_shippingSameAsBilling.value) effBillAddr else _shippingAddress.value.trim().ifBlank { effBillAddr }
                        val effShipCity = if (_shippingSameAsBilling.value) effBillCity else _shippingCity.value.trim().ifBlank { effBillCity }
                        val effShipState = if (_shippingSameAsBilling.value) effBillState else _shippingState.value.trim().ifBlank { effBillState }
                        val effShipPin = if (_shippingSameAsBilling.value) effBillPin else _shippingPincode.value.trim().ifBlank { effBillPin }
                        val builtInvoiceBase = createInvoiceUseCase.buildInvoice(
                            company = company,
                            invoiceNumber = trimmedInvNum.ifBlank { _invoiceNumber.value },
                            customerName = _customerName.value.ifBlank { "Walk-in Customer" },
                            customerPhone = _customerPhone.value.ifBlank { "0000000000" },
                            items = activeItems,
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
                            godownId = if (company.multiGodownEnabled) _selectedGodownId.value else null,
                            invoiceDate = _invoiceDate.value.trim().ifBlank { null },
                            dueDate = _dueDate.value.trim().ifBlank { null },
                            orderRef = _orderRef.value.trim().ifBlank { null },
                            billingAddressId = _billingAddressId.value,
                            billingName = _billingName.value.trim().ifBlank { null },
                            billingPhone = _billingPhone.value.trim().ifBlank { null },
                            billingAddress = effBillAddr,
                            billingCity = effBillCity,
                            billingState = effBillState,
                            billingPincode = effBillPin,
                            shippingAddressId = _shippingAddressId.value,
                            shippingName = _shippingName.value.trim().ifBlank { null },
                            shippingPhone = _shippingPhone.value.trim().ifBlank { null },
                            shippingAddress = effShipAddr,
                            shippingCity = effShipCity,
                            shippingState = effShipState,
                            shippingPincode = effShipPin,
                            shippingGstin = _shippingGstin.value.trim().ifBlank { null },
                            shippingLegalName = _shippingLegalName.value.trim().ifBlank { null }
                        ).copy(notes = _remarks.value.trim().ifBlank { null })
                        val customAdjVal = _customRoundOffText.value.trim().toDoubleOrNull()
                        val builtInvoice = if (customAdjVal != null) {
                            val rawTotal = builtInvoiceBase.grandTotal - builtInvoiceBase.roundOff
                            val effRoundOff = kotlin.math.floor(customAdjVal * 100.0 + 0.5) / 100.0
                            val effTotal = kotlin.math.floor((rawTotal + effRoundOff).coerceAtLeast(0.0) * 100.0 + 0.5) / 100.0
                            val effPaid = when (_selectedStatus.value) {
                                InvoiceStatus.PAID -> effTotal
                                InvoiceStatus.PARTIAL -> parsedPaid.coerceIn(0.0, effTotal)
                                InvoiceStatus.UNPAID -> 0.0
                            }
                            builtInvoiceBase.copy(
                                roundOff = effRoundOff,
                                grandTotal = effTotal,
                                paidAmount = effPaid,
                                balanceDue = (effTotal - effPaid).coerceAtLeast(0.0)
                            )
                        } else {
                            builtInvoiceBase
                        }
                        val validSplits = if (!isEditFlow && _splitPaymentEnabled.value) {
                            _splitRows.value.filter { it.parsedAmount > 0.01 }
                        } else emptyList()
                        val useMultiSplit = validSplits.size >= 2
                        val effectiveStatus = when {
                            isEditFlow -> {
                                val prevPaid = _existingPaidAmount.value.coerceAtLeast(0.0)
                                when {
                                    prevPaid > 0.01 && prevPaid >= builtInvoice.grandTotal - 0.01 -> InvoiceStatus.PAID
                                    prevPaid > 0.01 -> InvoiceStatus.PARTIAL
                                    else -> InvoiceStatus.UNPAID
                                }
                            }
                            useMultiSplit -> InvoiceStatus.PARTIAL
                            else -> builtInvoice.status
                        }
                        val effectivePaidForBuild = when {
                            isEditFlow -> _existingPaidAmount.value.coerceAtLeast(0.0)
                            useMultiSplit -> validSplits.first().parsedAmount.coerceIn(0.0, builtInvoice.grandTotal)
                            else -> builtInvoice.paidAmount
                        }
                        val effectiveModeForBuild = if (useMultiSplit) {
                            validSplits.first().toPaymentMode()
                        } else {
                            builtInvoice.paymentMode
                        }
                        val invoice = if (isEditFlow) {
                            builtInvoice.copy(
                                id = editingInvoiceId,
                                idempotencyKey = editingIdempotencyKey ?: builtInvoice.idempotencyKey,
                                status = effectiveStatus,
                                paidAmount = effectivePaidForBuild
                            )
                        } else if (useMultiSplit) {
                            builtInvoice.copy(
                                status = effectiveStatus,
                                paymentMode = effectiveModeForBuild,
                                paidAmount = effectivePaidForBuild,
                                balanceDue = (builtInvoice.grandTotal - effectivePaidForBuild).coerceAtLeast(0.0)
                            )
                        } else {
                            builtInvoice
                        }
                        val shouldApplyCredits = !isEditFlow && _selectedStatus.value == InvoiceStatus.PARTIAL && _applyAvailableCredits.value
                        val saveResult = billingRepository.saveAndDispatchInvoice(
                            company = company,
                            invoice = invoice,
                            applyAvailableCredits = shouldApplyCredits
                        )
                        if (saveResult.isFailure) {
                            throw (saveResult.exceptionOrNull() ?: IllegalStateException("Failed to save invoice"))
                        }
                        val savedEntity = saveResult.getOrNull()
                        if (useMultiSplit && savedEntity != null) {
                            try {
                                val targetPhone = invoice.customerPhone.ifBlank { "0000000000" }
                                var localCust = customerRepository.getCustomerByNameAndPhone(company.id, invoice.customerName, targetPhone)
                                    ?: customerRepository.getCustomerByPhone(company.id, targetPhone)
                                    ?: customerRepository.getCustomerByNameAndPhone(company.id, "Walk-in Customer", "0000000000")
                                if (localCust == null && savedEntity.serverOrderId != null) {
                                    runCatching { customerRepository.syncContactsWithServer(company.id) }
                                    localCust = customerRepository.getCustomerByNameAndPhone(company.id, invoice.customerName, targetPhone)
                                        ?: customerRepository.getCustomerByPhone(company.id, targetPhone)
                                        ?: customerRepository.getCustomerByNameAndPhone(company.id, "Walk-in Customer", "0000000000")
                                }
                                if (localCust != null) {
                                    val srvOrderId = savedEntity.serverOrderId?.takeIf { it > 0L }
                                    for (idx in 1 until validSplits.size) {
                                        val row = validSplits[idx]
                                        if (row.parsedAmount <= 0.01) continue
                                        runCatching {
                                            customerRepository.recordPayment(
                                                companyId = company.id,
                                                customerId = localCust.id,
                                                amount = row.parsedAmount,
                                                isJama = true,
                                                paymentMode = row.method,
                                                notes = "Split payment (${row.displayLabel}) for ${savedEntity.invoiceNumber}",
                                                invoiceId = savedEntity.id,
                                                orderId = srvOrderId,
                                                invoiceNumber = savedEntity.invoiceNumber,
                                                allocations = srvOrderId?.let {
                                                    listOf(
                                                        com.digitalchopda.shared.network.ApiPaymentAllocationItemDto(
                                                            orderId = it,
                                                            amount = row.parsedAmount
                                                        )
                                                    )
                                                }
                                            )
                                        }.onFailure { err ->
                                            platformLog("w", "InvoiceViewModel", "Split row #${idx + 1} failed: ${err.message}")
                                        }
                                    }
                                } else {
                                    platformLog("w", "InvoiceViewModel", "Walk-in/party not cached locally; split rows 2+ skipped until sync.")
                                }
                            } catch (e: Exception) {
                                platformLog("w", "InvoiceViewModel", "Follow-up split payment error: ${e.message}")
                            }
                        }
                        editingInvoiceId = 0L
                        editingIdempotencyKey = null
                        _isEditingExistingInvoice.value = false
                        _isManualInvoiceNumber.value = false
                        _customRoundOffText.value = ""
                        _splitPaymentEnabled.value = false
                        _splitRows.value = listOf(SplitPaymentRow(method = "cash"), SplitPaymentRow(method = "upi"))
                        _existingPaidAmount.value = 0.0
                        _existingCreditedAmount.value = 0.0
                        _existingReturnedAmount.value = 0.0
                        _originalInvoiceGrandTotal.value = 0.0
                        _earliestAppliedDate.value = null
                        _editReturnedQuotas.value = emptyList()
                        _lockedOriginalCustomerName.value = null
                        _lockedOriginalCustomerPhone.value = null

                        val resolvedInvoiceNumber = savedEntity?.invoiceNumber ?: invoice.invoiceNumber
                        val effectiveInvoice = invoice.copy(invoiceNumber = resolvedInvoiceNumber)
                        val cleanNumber = resolvedInvoiceNumber.replace(com.digitalchopda.shared.util.PhoneSanitizer.SANITIZE_FILENAME_REGEX, "_")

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
                            backendPdf ?: pdfStorage.generateOfflineInvoicePdf(company, effectiveInvoice) ?: ""
                        }

                        // Refresh next invoice number for subsequent bills
                        _invoiceNumber.value = billingRepository.getNextInvoiceNumber(company.id)

                        val syncedInvoice = effectiveInvoice.copy(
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
                                billingRepository.syncPendingPayments()
                                billingRepository.syncPaymentsFromFastSync(company.id)
                                billingRepository.syncInvoicesWithServer(company.id)
                                customerRepository.syncContactsWithServer(company.id)
                                productRepository?.syncProductsWithServer(company.id)
                                com.digitalchopda.shared.core.network.SyncCoordinator.emitEvent(
                                    entity = "orders",
                                    action = "mutate",
                                    id = syncedInvoice.id.toString(),
                                    businessId = company.id
                                )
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