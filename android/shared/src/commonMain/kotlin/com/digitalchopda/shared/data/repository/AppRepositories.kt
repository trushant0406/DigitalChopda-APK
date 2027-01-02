package com.digitalchopda.shared.data.repository

import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.sync.withLock

import com.digitalchopda.shared.network.ApiCreateOrderRequest
import com.digitalchopda.shared.network.ApiOrderItemDto
import com.digitalchopda.shared.network.ApiOrderItemRequest
import com.digitalchopda.shared.network.ApiPaymentInRequest
import com.digitalchopda.shared.network.ApiPaymentOutRequest
import com.digitalchopda.shared.network.ApiPurchaseAllocationItemDto
import com.digitalchopda.shared.network.ApiQuotationRequest
import com.digitalchopda.shared.network.ApiQuotationItemRequest
import com.digitalchopda.shared.network.normalizeServerPaymentMode
import com.digitalchopda.shared.network.ChopdaApiService
import com.digitalchopda.shared.core.security.TokenStorage
import com.digitalchopda.shared.data.local.database.ChopdaDatabase
import com.digitalchopda.shared.data.local.entity.CompanyEntity
import com.digitalchopda.shared.data.local.entity.CreditNoteEntity
import com.digitalchopda.shared.data.local.entity.CustomerEntity
import com.digitalchopda.shared.data.local.entity.GodownEntity
import com.digitalchopda.shared.data.local.entity.GodownStockEntity
import com.digitalchopda.shared.data.local.entity.InvoiceEntity
import com.digitalchopda.shared.data.local.entity.ItemEntity
import com.digitalchopda.shared.data.local.entity.LeadEntity
import com.digitalchopda.shared.data.local.entity.LeaseEntity
import com.digitalchopda.shared.data.local.entity.OrderRevisionEntity
import com.digitalchopda.shared.data.local.entity.PaymentEntity
import com.digitalchopda.shared.data.local.entity.ProductEntity
import com.digitalchopda.shared.data.local.entity.PurchaseEntity
import com.digitalchopda.shared.data.local.entity.PurchaseItemEntity
import com.digitalchopda.shared.data.local.entity.QuotationEntity
import com.digitalchopda.shared.data.local.entity.StockAdjustmentEntity
import com.digitalchopda.shared.data.local.entity.StockTransferEntity
import com.digitalchopda.shared.data.local.entity.SupplierEntity
import com.digitalchopda.shared.domain.model.Party360Detail
import com.digitalchopda.shared.domain.model.PartyLedgerEntry
import com.digitalchopda.shared.domain.model.Company
import com.digitalchopda.shared.domain.model.InventoryItem
import com.digitalchopda.shared.domain.model.Invoice
import com.digitalchopda.shared.domain.model.InvoiceStatus
import com.digitalchopda.shared.domain.model.Lead
import com.digitalchopda.shared.domain.model.LeadPriority
import com.digitalchopda.shared.domain.model.LineItem
import com.digitalchopda.shared.domain.model.OrderRevision
import com.digitalchopda.shared.domain.model.PaymentMode
import com.digitalchopda.shared.domain.model.Product
import com.digitalchopda.shared.domain.model.Purchase
import com.digitalchopda.shared.domain.model.PurchaseItem
import com.digitalchopda.shared.domain.model.SequenceLease
import com.digitalchopda.shared.domain.model.StockAdjustment
import com.digitalchopda.shared.domain.model.SyncStatus
import com.digitalchopda.shared.domain.usecase.AllocateLeaseUseCase
import com.digitalchopda.shared.domain.usecase.CreateInvoiceUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import com.digitalchopda.shared.BackgroundSyncTrigger
import com.digitalchopda.shared.PdfScratchStorage
import com.digitalchopda.shared.currentEpochMillis
import com.digitalchopda.shared.generateUuid
import com.digitalchopda.shared.network.extractApiError
import com.digitalchopda.shared.network.extractExistingPartyIdFromConflict
import com.digitalchopda.shared.network.toJsonElementMap
import com.digitalchopda.shared.platformFormatDate
import com.digitalchopda.shared.platformLog
import com.digitalchopda.shared.util.DateTimeUtils
import com.digitalchopda.shared.util.PhoneSanitizer
import kotlin.concurrent.Volatile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ServerValidationException(message: String) : IllegalStateException(message)

internal suspend fun resolveExistingContactOn409(
    api: ChopdaApiService,
    db: ChopdaDatabase,
    localContact: CustomerEntity,
    errorBodyText: String?
): Long? {
    val parsedId = extractExistingPartyIdFromConflict(errorBodyText)
    if (parsedId != null && parsedId > 0L) {
        db.customerDao().updateServerContactId(
            id = localContact.id,
            serverContactId = parsedId,
            outstanding = localContact.balance
        )
        return parsedId
    }
    val normPhone = PhoneSanitizer.normalize(localContact.phone)
    val queryTerm = normPhone.ifBlank { localContact.name.trim() }
    if (queryTerm.isBlank()) return null
    val listRes = runCatching { api.getContacts(query = queryTerm, limit = 50) }.getOrNull()
    val candidates = listRes?.takeIf { it.isSuccessful }?.body().orEmpty()
    val targetName = localContact.name.trim().lowercase()
    val match = candidates.firstOrNull { dto ->
        val dtoName = dto.name?.trim()?.lowercase().orEmpty()
        val dtoPhone = PhoneSanitizer.normalize(dto.phone ?: "")
        (normPhone.isNotBlank() && dtoPhone == normPhone && dtoName == targetName) ||
            (normPhone.isBlank() && dtoName == targetName)
    } ?: candidates.singleOrNull { dto ->
        normPhone.isNotBlank() && PhoneSanitizer.normalize(dto.phone ?: "") == normPhone
    }
    return match?.id?.takeIf { it > 0L }?.also { resolvedId ->
        db.customerDao().updateServerContactId(
            id = localContact.id,
            serverContactId = resolvedId,
            outstanding = match.outstanding ?: match.balance ?: localContact.balance
        )
    }
}

class CompanyRepository(
    private val db: ChopdaDatabase,
    private val tokenStorage: TokenStorage,
    val apiService: ChopdaApiService? = null,
    private val pdfStorage: PdfScratchStorage? = null,
    private val syncTrigger: BackgroundSyncTrigger? = null
) {
    private data class SubscriptionCacheEntry(
        val fetchedAtMs: Long,
        val response: com.digitalchopda.shared.network.ApiSubscriptionStatusResponse
    )

    private val subscriptionMutex = kotlinx.coroutines.sync.Mutex()
    @Volatile
    private var subscriptionCache: Map<Long, SubscriptionCacheEntry> = emptyMap()
    @Volatile
    private var subscriptionCacheEpoch: Long = 0L

    fun invalidateSubscriptionCache(companyId: Long? = null) {
        subscriptionCacheEpoch++
        subscriptionCache = if (companyId == null) emptyMap() else subscriptionCache - companyId
    }

    @Volatile
    var cachedActiveCompany: Company? = null
        private set

    fun clearCachedActiveCompany() {
        cachedActiveCompany = null
    }

    fun getAllCompanies(): Flow<List<Company>> = db.companyDao().getAllCompanies().map { list ->
        list.map { it.toDomain() }
    }

    fun getActiveCompanyFlow(): Flow<Company?> = db.companyDao().getActiveCompanyFlow().map { entity ->
        entity?.toDomain()?.also { cachedActiveCompany = it }
    }

    suspend fun getActiveCompany(): Company {
        val savedId = tokenStorage.getActiveCompanyId()
        val activeEntity = db.companyDao().getActiveCompany()
        if (savedId > 0) {
            val byId = db.companyDao().getCompanyById(savedId)
            if (byId != null) {
                if (activeEntity?.id != byId.id || !byId.isActive) {
                    db.runInWriteTransaction {
                        db.companyDao().deactivateAll()
                        db.companyDao().setActiveCompany(byId.id)
                    }
                }
                return byId.copy(isActive = true).toDomain().also { cachedActiveCompany = it }
            }
        }
        if (activeEntity != null) {
            if (savedId <= 0L) {
                tokenStorage.setActiveCompanyId(activeEntity.id)
            }
            return activeEntity.toDomain().also { cachedActiveCompany = it }
        }
        return Company(
            id = if (savedId > 0) savedId else 0L,
            firmName = "My Business",
            ownerName = "Owner",
            gstin = "",
            phone = "",
            address = "",
            isActive = false,
            invoicePrefix = "INV-"
        )
    }

    suspend fun switchActiveCompany(companyId: Long) {
        invalidateSubscriptionCache()
        cachedActiveCompany = null
        runCatching { pdfStorage?.clearAllPdfs() }
        com.digitalchopda.shared.presentation.gst.ReportFilterSessionStore.clear()
        com.digitalchopda.shared.presentation.gst.ReportFilterSessionStore.activeCompanyId = companyId
        db.runInWriteTransaction {
            db.companyDao().deactivateAll()
            db.companyDao().setActiveCompany(companyId)
        }
        tokenStorage.setActiveCompanyId(companyId)
        com.digitalchopda.shared.core.network.SyncCoordinator.emitEvent("businesses", "switch", companyId.toString(), companyId)
        runCatching { syncTrigger?.restartSseForCompany(companyId) }
        runCatching { syncTrigger?.triggerImmediateSync() }
    }

    suspend fun addCompany(company: Company): Long {
        return createCompanySafe(company).getOrElse { throw it }
    }

    suspend fun createCompanySafe(company: Company): Result<Long> {
        var serverId: Long? = null
        if (apiService != null) {
            try {
                val req = com.digitalchopda.shared.network.ApiCreateBusinessRequest(
                    name = company.firmName,
                    tradeName = company.ownerName.ifBlank { null },
                    gstin = company.gstin.ifBlank { null },
                    phone = company.phone.ifBlank { null },
                    mobile = company.phone.ifBlank { null },
                    address = company.address.ifBlank { null },
                    invoicePrefix = company.invoicePrefix.ifBlank { "INV-" }
                )
                val res = apiService.createBusiness(req)
                if (res.isSuccessful && res.body() != null) {
                    serverId = res.body()!!.id
                } else {
                    val errText = try { res.errorBodyText() } catch (_: Exception) { null }
                    val parsedMsg = errText?.let { raw ->
                        try {
                            extractApiError(raw, "").takeIf { it.isNotBlank() }
                        } catch (_: Exception) { null }
                    }
                    val msg = parsedMsg ?: when (res.code()) {
                        402 -> "Your workspace plan is inactive. Manage your workspace plan from your DigitalChopda web account."
                        403 -> "Company limit reached for your current workspace plan. Manage your workspace plan from your DigitalChopda web account."
                        else -> "Failed to create company (${res.code()})"
                    }
                    return Result.failure(Exception(msg))
                }
            } catch (e: Exception) {
                platformLog("e", "CompanyRepository", "${"Failed to create company on server"}: ${e.message}")
                return Result.failure(e)
            }
        }
        val entity = CompanyEntity(
            id = serverId ?: 0L,
            firmName = company.firmName,
            ownerName = company.ownerName,
            gstin = company.gstin,
            phone = company.phone,
            address = company.address,
            stateCode = company.stateCode,
            financialYear = company.financialYear,
            invoicePrefix = company.invoicePrefix,
            currencySymbol = company.currencySymbol,
            isActive = false,
            upiVpa = company.upiVpa,
            autoRoundOff = company.autoRoundOff
        )
        return Result.success(db.companyDao().insertCompany(entity))
    }

    suspend fun updateCompany(company: Company) {
        val entity = company.toEntity()
        db.companyDao().updateCompany(entity)

        // Keep active offline sub-series lease aligned with updated company prefix
        alignLeasePrefixWithCompany(db, company.id, company.invoicePrefix)

        // Live Cloud Synchronization: Push bank & company profile updates to backend PostgreSQL
        if (apiService != null && company.id > 0) {
            try {
                val req = com.digitalchopda.shared.network.ApiUpdateBusinessRequest(
                    name = company.firmName,
                    tradeName = company.ownerName,
                    gstin = company.gstin.ifBlank { null },
                    mobile = company.phone.ifBlank { null },
                    address = company.address.ifBlank { null },
                    bankName = company.bankName.ifBlank { null },
                    bankAccountNo = company.bankAccountNo.ifBlank { null },
                    bankIfsc = company.bankIfsc.ifBlank { null },
                    bankBranch = company.bankBranch.ifBlank { null },
                    vpa = company.upiVpa.ifBlank { null },
                    invoicePrefix = company.invoicePrefix.ifBlank { null },
                    whatsappBotEnabled = company.whatsappBotEnabled,
                    autoRoundOff = company.autoRoundOff,
                    settings = company.toApiSettingsDto()
                )
                val res = apiService.updateBusiness(company.id, req)
                if (!res.isSuccessful) {
                    platformLog("w", "CompanyRepository", "Server rejected business update (${res.code()}): ${res.errorBodyText()}")
                }
            } catch (e: Exception) {
                platformLog("e", "CompanyRepository", "${"Failed to sync company updates to server"}: ${e.message}")
            }
        }
    }

    /**
     * Fetches the active tenant's full profile + invoice settings from `/api/business-profile`
     * so InvoiceSettingsScreen always starts synced with the latest Web Dashboard configuration.
     */
    suspend fun fetchAndSyncBusinessProfile(companyId: Long): Result<Company> {
        val current = db.companyDao().getCompanyById(companyId)?.toDomain() ?: getActiveCompany()
        val api = apiService ?: return Result.success(current)
        return try {
            val res = api.getBusinessProfile()
            if (res.isSuccessful && res.body() != null) {
                val dto = res.body()!!
                val s = dto.settings
                val merged = current.copy(
                    firmName = dto.name.ifBlank { current.firmName },
                    ownerName = dto.tradeName?.takeIf { it.isNotBlank() } ?: current.ownerName,
                    gstin = dto.gstin ?: current.gstin,
                    phone = dto.mobile ?: current.phone,
                    address = dto.address ?: current.address,
                    upiVpa = dto.vpa ?: current.upiVpa,
                    bankName = dto.bankName ?: current.bankName,
                    bankAccountNo = dto.bankAccountNo ?: current.bankAccountNo,
                    bankIfsc = dto.bankIfsc ?: current.bankIfsc,
                    bankBranch = dto.bankBranch ?: current.bankBranch,
                    invoicePrefix = dto.invoicePrefix?.takeIf { it.isNotBlank() } ?: current.invoicePrefix,
                    invoiceNextNumber = dto.invoiceNextNumber ?: current.invoiceNextNumber,
                    invoicePadding = dto.invoicePadding ?: current.invoicePadding,
                    termsAndConditions = dto.termsAndConditions ?: current.termsAndConditions,
                    invoiceNotes = dto.invoiceNotes ?: s?.invoiceNotes ?: current.invoiceNotes,
                    signatureImage = dto.signatureImage ?: current.signatureImage,
                    logoImage = dto.logoImage ?: current.logoImage,
                    autoRoundOff = s?.autoRoundOff ?: current.autoRoundOff,
                    invoiceTemplate = s?.invoiceTemplate?.takeIf { it.isNotBlank() } ?: current.invoiceTemplate,
                    showHsnOnInvoice = s?.showHsnOnInvoice ?: current.showHsnOnInvoice,
                    showDescOnInvoice = s?.showDescOnInvoice ?: current.showDescOnInvoice,
                    showDiscountOnInvoice = s?.showDiscountOnInvoice ?: current.showDiscountOnInvoice,
                    showPreviousBalance = s?.showPreviousBalance ?: current.showPreviousBalance,
                    showMobileOnInvoice = s?.showMobileOnInvoice ?: current.showMobileOnInvoice,
                    showAttentionOnInvoice = s?.showAttentionOnInvoice ?: current.showAttentionOnInvoice,
                    showUpiQrOnInvoice = s?.showUpiQrOnInvoice ?: current.showUpiQrOnInvoice,
                    defaultDueDays = s?.defaultDueDays ?: dto.defaultCreditPeriodDays ?: current.defaultDueDays,
                    negativeStockPolicy = s?.negativeStockPolicy ?: current.negativeStockPolicy,
                    receiptPrefix = s?.receiptPrefix ?: current.receiptPrefix,
                    receiptNextNumber = s?.receiptNextNumber ?: current.receiptNextNumber,
                    printerPaper = s?.printerPaper ?: current.printerPaper,
                    thermalLayout = s?.thermalLayout ?: current.thermalLayout,
                    multiGodownEnabled = s?.multiGodownEnabled ?: current.multiGodownEnabled
                )
                db.companyDao().updateCompany(merged.toEntity())
                cachedActiveCompany = merged
                tokenStorage.savePrinterRollWidth(
                    if (merged.printerPaper.trim().equals("80mm", ignoreCase = true)) 80 else 58
                )
                Result.success(merged)
            } else {
                Result.success(current)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Persists full Invoice & PDF Customization to Room SQLite first, then pushes via `PUT /api/business-profile`
     * so Dashboard and Backend immediate PDF renders reflect changes cleanly.
     */
    suspend fun saveInvoiceSettings(updated: Company): Result<Company> {
        db.companyDao().updateCompany(updated.toEntity())
        cachedActiveCompany = updated
        tokenStorage.savePrinterRollWidth(
            if (updated.printerPaper.trim().equals("80mm", ignoreCase = true)) 80 else 58
        )

        alignLeasePrefixWithCompany(db, updated.id, updated.invoicePrefix)

        // Invalidate any short-lived PDF scratch cache so the new template/columns render on next open
        try {
            pdfStorage?.clearAllPdfs()
        } catch (_: Exception) {}

        val api = apiService ?: return Result.success(updated)
        return try {
            val req = com.digitalchopda.shared.network.ApiUpdateBusinessProfileRequest(
                name = updated.firmName,
                tradeName = null, // Omit via explicitNulls=false so invoice settings never overwrite trade_name with ownerName
                gstin = updated.gstin.ifBlank { null },
                mobile = updated.phone.ifBlank { null },
                address = updated.address.ifBlank { null },
                bankName = updated.bankName.ifBlank { null },
                bankAccountNo = updated.bankAccountNo.ifBlank { null },
                bankIfsc = updated.bankIfsc.ifBlank { null },
                bankBranch = updated.bankBranch.ifBlank { null },
                vpa = updated.upiVpa.ifBlank { null },
                invoicePrefix = updated.invoicePrefix.ifBlank { "INV-" },
                invoiceNextNumber = updated.invoiceNextNumber.coerceAtLeast(1L),
                invoicePadding = updated.invoicePadding.coerceAtLeast(0),
                termsAndConditions = updated.termsAndConditions,
                invoiceNotes = updated.invoiceNotes,
                signatureImage = updated.signatureImage.ifBlank { "" },
                logoImage = updated.logoImage.ifBlank { null },
                autoRoundOff = updated.autoRoundOff,
                negativeStockPolicy = updated.negativeStockPolicy,
                settings = updated.toApiSettingsDto()
            )
            val res = api.updateBusinessProfileFull(req)
            if (res.isSuccessful) {
                syncCompaniesWithServer()
                com.digitalchopda.shared.core.network.SyncCoordinator.emitEvent("businesses", "update", updated.id.toString(), updated.id)
                Result.success(db.companyDao().getCompanyById(updated.id)?.toDomain() ?: updated)
            } else {
                val errTxt = try { res.errorBodyText() } catch (_: Exception) { null }
                val errMsg = errTxt?.let { raw ->
                    try { extractApiError(raw, "").takeIf { it.isNotBlank() } } catch (_: Exception) { null }
                } ?: "Failed to save invoice settings (${res.code()})"
                Result.failure(Exception(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun syncCompaniesWithServer(): Result<List<Company>> {
        val api = apiService ?: return Result.failure(IllegalStateException("No network client"))
        return try {
            val response = api.getBusinesses()
            if (response.isSuccessful && response.body() != null) {
                val remoteList = response.body()!!
                val savedActiveId = tokenStorage.getActiveCompanyId()
                val activeId = if (remoteList.any { it.id == savedActiveId }) savedActiveId else (remoteList.firstOrNull()?.id ?: savedActiveId)
                if (activeId > 0 && activeId != savedActiveId) {
                    tokenStorage.setActiveCompanyId(activeId)
                }
                val syncedDomainList = ArrayList<Company>(remoteList.size)
                var pdfSettingsChanged = false
                db.runInWriteTransaction {
                    val existingMap = db.companyDao().getAllCompaniesSync().associateBy { it.id }
                    db.companyDao().deactivateAll()
                    for (biz in remoteList) {
                        val existingCompany = existingMap[biz.id]
                        val entity = biz.toCompanyEntity(
                            isActive = (biz.id == activeId),
                            existing = existingCompany
                        )
                        if (existingCompany != null && (
                                existingCompany.invoiceTemplate != entity.invoiceTemplate ||
                                existingCompany.quotationTemplate != entity.quotationTemplate ||
                                existingCompany.creditNoteTemplate != entity.creditNoteTemplate ||
                                existingCompany.showHsnOnInvoice != entity.showHsnOnInvoice ||
                                existingCompany.showDescOnInvoice != entity.showDescOnInvoice ||
                                existingCompany.showDiscountOnInvoice != entity.showDiscountOnInvoice ||
                                existingCompany.showPreviousBalance != entity.showPreviousBalance ||
                                existingCompany.showMobileOnInvoice != entity.showMobileOnInvoice ||
                                existingCompany.showAttentionOnInvoice != entity.showAttentionOnInvoice ||
                                existingCompany.showUpiQrOnInvoice != entity.showUpiQrOnInvoice ||
                                existingCompany.logoImage != entity.logoImage ||
                                existingCompany.signatureImage != entity.signatureImage ||
                                existingCompany.termsAndConditions != entity.termsAndConditions
                            )
                        ) {
                            pdfSettingsChanged = true
                        }
                        db.companyDao().insertCompany(entity)
                        syncedDomainList.add(entity.toDomain())

                        // Keep active offline sub-series lease prefix aligned with server business settings
                        alignLeasePrefixWithCompany(db, biz.id, biz.invoicePrefix)
                    }
                }
                if (pdfSettingsChanged) {
                    runCatching { pdfStorage?.clearAllPdfs() }
                }
                com.digitalchopda.shared.core.network.SyncCoordinator.markSynced("companies:$activeId")
                Result.success(syncedDomainList)
            } else {
                Result.failure(Exception("Failed to fetch businesses: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 🔍 Sovereign GSTIN Taxpayer Lookup for Company Setup
     */
    suspend fun searchContactsRemote(companyId: Long, query: String): List<CustomerEntity> {
        val api = apiService ?: return emptyList()
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            try {
                val res = api.getContacts(query = query.trim().ifBlank { null })
                if (!res.isSuccessful || res.body() == null) return@withContext emptyList()
                res.body()!!.take(50).map { c ->
                    val safePhone = c.phone?.trim().orEmpty()
                    val openingBal = c.openingBalance ?: 0.0
                    val defaultOpening = if (c.openingBalanceType?.equals("to_receive", ignoreCase = true) == true) openingBal
                    else if (c.openingBalanceType?.equals("to_pay", ignoreCase = true) == true) -openingBal else 0.0
                    val resolvedBalance = c.outstanding ?: c.balance ?: defaultOpening
                    CustomerEntity(
                        id = 0L,
                        companyId = companyId,
                        name = c.name?.takeIf { it.isNotBlank() } ?: "Contact $safePhone",
                        phone = safePhone,
                        gstin = c.gstin ?: "",
                        pan = c.pan ?: "",
                        balance = resolvedBalance,
                        address = c.billingAddress ?: c.city ?: "",
                        city = c.city ?: "",
                        state = c.state ?: "",
                        creditLimit = c.creditLimit ?: 0.0,
                        openingBalance = openingBal,
                        openingBalanceType = c.openingBalanceType ?: if (resolvedBalance >= 0) "to_receive" else "to_pay",
                        partyType = c.partyType ?: "customer",
                        partyTag = c.partyTag ?: "Active Party",
                        email = c.email ?: "",
                        pincode = c.pincode ?: "",
                        serverContactId = c.id,
                        serverOutstanding = resolvedBalance
                    )
                }
            } catch (_: Exception) {
                emptyList()
            }
        }
    }

    suspend fun ensureCustomerCachedInRoom(companyId: Long, customer: CustomerEntity): CustomerEntity {
        if (customer.id > 0L) return customer
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            val existing = customer.serverContactId?.let { db.customerDao().getCustomerByServerContactIdForCompany(companyId, it) }
                ?: db.customerDao().resolveCustomer(companyId, customer.name, customer.phone)
            if (existing != null) existing
            else {
                val newId = db.customerDao().insertCustomer(customer.copy(companyId = companyId))
                customer.copy(id = newId, companyId = companyId)
            }
        }
    }

    suspend fun lookupGstin(gstin: String): Result<com.digitalchopda.shared.network.ApiGstinLookupResponse> {
        val cleanGst = gstin.trim().uppercase()
        if (cleanGst.length != 15) {
            return Result.failure(IllegalArgumentException("GSTIN must be 15 characters"))
        }
        val api = apiService ?: return Result.failure(IllegalStateException("API Service not available"))
        return try {
            val response = api.lookupGstin(cleanGst)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val errBody = try {
                    val raw = response.errorBodyText()
                    if (!raw.isNullOrBlank()) extractApiError(raw, "") else "Failed to lookup GSTIN details"
                } catch (_: Exception) { "Failed to lookup GSTIN details" }
                Result.failure(Exception(errBody.ifBlank { "Failed to lookup GSTIN details" }))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getSettingsStatus(): Result<com.digitalchopda.shared.network.ApiSettingsStatusResponse> {
        val api = apiService ?: return Result.failure(IllegalStateException("No network client"))
        return try {
            val res = api.getSettingsStatus()
            if (res.isSuccessful && res.body() != null) {
                Result.success(res.body()!!)
            } else {
                Result.failure(Exception("HTTP ${res.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun reconnectWhatsApp(forceReset: Boolean = false): Result<com.digitalchopda.shared.network.ApiSettingsStatusResponse> {
        val api = apiService ?: return Result.failure(IllegalStateException("No network client"))
        return try {
            val res = api.reconnectWhatsAppWeb(forceReset = forceReset)
            if (res.isSuccessful && res.body() != null) {
                var latest = res.body()!!
                if (latest.whatsappWebStatus.equals("INITIALIZING", ignoreCase = true) && latest.whatsappWebQr.isNullOrBlank()) {
                    kotlinx.coroutines.delay(900L)
                    getSettingsStatus().getOrNull()?.let { latest = it }
                }
                Result.success(latest)
            } else {
                Result.failure(Exception("HTTP ${res.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun connectWhatsApp(): Result<com.digitalchopda.shared.network.ApiSettingsStatusResponse> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to start WhatsApp linking"))
        return try {
            val initRes = api.connectWhatsAppWeb()
            if (!initRes.isSuccessful) {
                return Result.failure(
                    IllegalStateException(
                        extractApiError(initRes.errorBodyText() ?: "{}", "WhatsApp connect returned ${initRes.code()}")
                    )
                )
            }
            var latest = initRes.body()
            if (latest == null || (latest.whatsappWebStatus.equals("INITIALIZING", ignoreCase = true) && latest.whatsappWebQr.isNullOrBlank())) {
                kotlinx.coroutines.delay(900L)
                latest = getSettingsStatus().getOrNull() ?: latest
            }
            if (latest != null) Result.success(latest) else getSettingsStatus()
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteBusiness(companyId: Long, confirmPhrase: String = "DELETE"): Result<String> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to delete business workspace"))
        return try {
            val res = api.deleteBusiness(companyId, com.digitalchopda.shared.network.ApiDeleteBusinessRequest(confirmPhrase))
            if (res.isSuccessful) {
                db.companyDao().deleteCompanyById(companyId)
                val remaining = db.companyDao().getAllCompaniesSync()
                val next = remaining.firstOrNull()
                if (next != null) {
                    db.companyDao().deactivateAll()
                    db.companyDao().setActiveCompany(next.id)
                    tokenStorage.setActiveCompanyId(next.id)
                    syncTrigger?.restartSseForCompany(next.id)
                    com.digitalchopda.shared.core.network.SyncCoordinator.markSynced("businesses")
                }
                Result.success("Business workspace permanently deleted.")
            } else if (res.code() == 404) {
                Result.failure(IllegalStateException("Single-business deletion is not enabled on this server branch yet. Use Account & Data deletion or update backend."))
            } else {
                val msg = extractApiError(res.errorBodyText() ?: "{}", "Failed to delete business (${res.code()})")
                Result.failure(IllegalStateException(msg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun toggleWhatsappBot(enabled: Boolean): Result<Boolean> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to toggle Cloud Bot"))
        return try {
            val res = api.toggleWhatsappBot(mapOf("enabled" to enabled))
            if (res.isSuccessful && res.body() != null) {
                val finalVal = res.body()!!.whatsappBotEnabled
                val current = db.companyDao().getActiveCompany()
                if (current != null && current.whatsappBotEnabled != finalVal) {
                    db.companyDao().updateCompany(current.copy(whatsappBotEnabled = finalVal))
                }
                Result.success(finalVal)
            } else {
                val errBody = res.errorBodyText()
                val errMsg = try {
                    extractApiError(errBody ?: "{}", "Failed to toggle WhatsApp Bot (${res.code()})")
                } catch (_: Exception) { "Failed to toggle WhatsApp Bot (${res.code()})" }
                Result.failure(IllegalStateException(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getStoreSettings(): Result<com.digitalchopda.shared.network.ApiStoreSettingsDto> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline mode"))
        return try {
            val res = api.getStoreSettings()
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException("Failed to load store settings (${res.code()})"))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun updateStoreSettings(req: com.digitalchopda.shared.network.ApiStoreSettingsDto): Result<com.digitalchopda.shared.network.ApiStoreSettingsDto> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online"))
        return try {
            val res = api.updateStoreSettings(req)
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException("Failed to update store (${res.code()})"))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun getEwayBillConfig(): Result<com.digitalchopda.shared.network.ApiEwayConfigDto> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline mode"))
        return try {
            val res = api.getEwayBillConfig()
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException("Failed to load E-Way config (${res.code()})"))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun saveEwayBillConfig(
        enabled: Boolean,
        username: String,
        password: String,
        provider: String = "sandbox",
        environment: String = "production",
        clientId: String = "",
        clientSecret: String = ""
    ): Result<com.digitalchopda.shared.network.ApiEwayConfigSaveResponse> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online"))
        return try {
            val req = com.digitalchopda.shared.network.ApiSaveEwayConfigRequest(
                enabled = enabled,
                provider = provider.ifBlank { "sandbox" },
                username = username.trim(),
                password = password.trim().ifBlank { null },
                clientId = clientId.trim().ifBlank { null },
                clientSecret = clientSecret.trim().ifBlank { null },
                environment = environment.ifBlank { "production" }
            )
            val res = api.saveEwayBillConfig(req)
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException(extractApiError(res.errorBodyText(), "Failed to save E-Way config (${res.code()})")))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun testEwayBillConfig(
        username: String,
        password: String,
        provider: String = "sandbox",
        environment: String = "production",
        clientId: String = "",
        clientSecret: String = ""
    ): Result<com.digitalchopda.shared.network.ApiEwayConfigTestResultDto> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online"))
        return try {
            val req = com.digitalchopda.shared.network.ApiTestEwayConfigRequest(
                username = username.trim(),
                password = password.trim().ifBlank { null },
                provider = provider.ifBlank { "sandbox" },
                clientId = clientId.trim().ifBlank { null },
                clientSecret = clientSecret.trim().ifBlank { null },
                environment = environment.ifBlank { "production" }
            )
            val res = api.testEwayBillConfig(req)
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException(extractApiError(res.errorBodyText(), "E-Way test failed (${res.code()})")))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun setWhatsAppEngine(engine: String): Result<Unit> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online"))
        return try {
            val res = api.setWhatsAppEngine(mapOf("engine" to engine))
            if (res.isSuccessful) Result.success(Unit)
            else Result.failure(IllegalStateException("Failed to switch WhatsApp engine (${res.code()})"))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun changePassword(currentPassword: String, newPassword: String): Result<Unit> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online"))
        return try {
            val res = api.changePassword(com.digitalchopda.shared.network.ApiChangePasswordRequest(currentPassword, newPassword))
            if (res.isSuccessful) Result.success(Unit)
            else {
                val errMsg = extractApiError(res.errorBodyText(), "Password change failed (${res.code()})")
                Result.failure(IllegalStateException(errMsg))
            }
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun getSubscriptionStatus(force: Boolean = false): Result<com.digitalchopda.shared.network.ApiSubscriptionStatusResponse> {
        val api = apiService ?: return Result.failure(IllegalStateException("No network client"))
        val ttlMs = 15_000L
        val fastActiveId = tokenStorage.getActiveCompanyId()
        if (!force && fastActiveId > 0L) {
            val cached = subscriptionCache[fastActiveId]
            if (cached != null && (currentEpochMillis() - cached.fetchedAtMs) < ttlMs) {
                return Result.success(cached.response)
            }
        }
        return subscriptionMutex.withLock {
            val activeId = tokenStorage.getActiveCompanyId()
            val epochAtStart = subscriptionCacheEpoch
            if (!force && activeId > 0L) {
                val cached = subscriptionCache[activeId]
                if (cached != null && (currentEpochMillis() - cached.fetchedAtMs) < ttlMs) {
                    return@withLock Result.success(cached.response)
                }
            }
            try {
                val res = api.getSubscriptionStatus()
                if (res.isSuccessful && res.body() != null) {
                    val sub = res.body()!!
                    if (activeId > 0L) {
                        db.companyDao().updateExpiredStatus(activeId, sub.isExpired)
                        if (subscriptionCacheEpoch == epochAtStart) {
                            subscriptionCache = subscriptionCache + (activeId to SubscriptionCacheEntry(currentEpochMillis(), sub))
                        }
                    }
                    Result.success(sub)
                } else {
                    Result.failure(Exception("HTTP ${res.code()}"))
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}

private suspend fun alignLeasePrefixWithCompany(
    db: ChopdaDatabase,
    companyId: Long,
    bizInvoicePrefix: String?
) {
    val currentLease = db.leaseDao().getActiveLease(companyId) ?: return
    if (currentLease.seriesMode == "device_subseries") {
        val desiredPrefix = com.digitalchopda.shared.domain.model.buildOfflineSubseriesPrefix(
            bizPrefix = bizInvoicePrefix,
            deviceTag = currentLease.deviceTag.ifBlank { "M1" },
            padding = currentLease.padding
        )
        if (currentLease.prefix != desiredPrefix || currentLease.formatStyle != "direct") {
            db.leaseDao().updateLease(currentLease.copy(prefix = desiredPrefix, formatStyle = "direct"))
        }
    }
}

private fun deriveFallbackDeviceTag(deviceId: String): String {
    if (deviceId.isBlank() || deviceId == "DEVICE-01") return "M1"
    val clean = deviceId.replace(Regex("[^a-zA-Z0-9]"), "").uppercase()
    if (clean.length <= 2) return "M${clean.ifBlank { "1" }}"
    val hash = (deviceId.hashCode().toLong() and 0x7FFFFFFFL) % 1296L
    val chars = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ"
    val c1 = chars[((hash / 36L) % 36L).toInt()]
    val c2 = chars[(hash % 36L).toInt()]
    return "M$c1$c2"
}

private fun extractTrailingSequence(prefix: String, invoiceNumber: String): Long? {
    if (!invoiceNumber.startsWith(prefix)) return null
    val suffix = invoiceNumber.removePrefix(prefix)
    if (suffix.isBlank() || !suffix.all { it.isDigit() }) return null
    return suffix.toLongOrNull()
}

internal fun LineItem.preTaxDiscountAmount(): Double =
    if (discountAmount > 0.0 && isTaxIncluded && gstRatePercent > 0.0) discountValue else discountAmount

private suspend fun resolveApiOrderItemRequests(
    db: ChopdaDatabase,
    companyId: Long,
    items: List<LineItem>
): List<ApiOrderItemRequest> = items.map { item ->
    val resolvedProductId = item.productId?.takeIf { it > 0L }
        ?: db.productDao().getProductByName(companyId, item.title)?.serverProductId?.takeIf { it > 0L }
    ApiOrderItemRequest(
        productId = resolvedProductId,
        productName = item.title.ifBlank { "Item" },
        quantity = item.quantity,
        unitPrice = item.baseUnitPrice,
        gstRate = item.gstRatePercent,
        unit = item.unit.ifBlank { "PCS" },
        sku = item.sku,
        hsnCode = item.sku.takeIf { it.isNotBlank() },
        batchId = item.batchId?.takeIf { it > 0L },
        isTaxInclusive = item.isTaxIncluded,
        discountMode = item.discountMode.ifBlank { if (item.discountAmount > 0.0 && item.discountPercent <= 0.0) "amount" else "percent" },
        discountPercent = item.discountPercent,
        discountAmount = item.preTaxDiscountAmount()
    )
}

private fun List<LineItem>.toApiQuotationItemRequests(): List<ApiQuotationItemRequest> = map {
    ApiQuotationItemRequest(
        productId = it.productId?.takeIf { id -> id > 0L },
        productName = it.title.ifBlank { "Quotation Item" },
        quantity = it.quantity,
        rate = it.baseUnitPrice,
        gstRate = it.gstRatePercent,
        unit = it.unit.ifBlank { "PCS" },
        hsnCode = it.sku.takeIf { s -> s.isNotBlank() },
        isTaxIncluded = it.isTaxIncluded,
        discountMode = it.discountMode.ifBlank { if (it.discountAmount > 0.0 && it.discountPercent <= 0.0) "amount" else "percent" },
        discountPercent = it.discountPercent,
        discountAmount = it.preTaxDiscountAmount()
    )
}

private fun buildSyncedOrderItemsJson(items: List<ApiOrderItemDto>?): String {
    if (items.isNullOrEmpty()) return ""
    val lineItems = items.map { item ->
        val dAmt = item.discountAmount ?: 0.0
        val dPct = item.discountPercent ?: 0.0
        com.digitalchopda.shared.domain.model.LineItem(
            productId = item.productId,
            title = item.productName,
            sku = item.hsnCode.orEmpty(),
            unitPrice = item.unitPrice,
            quantity = item.quantity,
            gstRatePercent = item.gstRate ?: 0.0,
            discountPercent = dPct,
            discountAmount = dAmt,
            discountMode = item.discountMode?.ifBlank { null } ?: if (dAmt > 0.0 && dPct <= 0.0) "amount" else "percent",
            unit = item.unit?.ifBlank { "PCS" } ?: "PCS",
            batchId = item.batchId
        )
    }
    return com.digitalchopda.shared.core.document.DocumentItemParser.toJson(lineItems)
}

class BillingRepository(
    private val db: ChopdaDatabase,
    val apiService: ChopdaApiService? = null,
    private val pdfStorage: PdfScratchStorage? = null,
    private val deviceIdProvider: () -> String = { "DEVICE-01" }
) {
    private val allocateLeaseUseCase = AllocateLeaseUseCase()
    private val offlineLeaseMutex = kotlinx.coroutines.sync.Mutex()

    fun getInvoicesForCompany(companyId: Long): Flow<List<InvoiceEntity>> {
        return db.invoiceDao().getInvoicesForCompany(companyId)
    }

    fun getRecentInvoicesFlow(companyId: Long, limit: Int = 250): Flow<List<InvoiceEntity>> {
        return db.invoiceDao().getRecentInvoicesFlow(companyId, limit)
    }

    fun observePendingSyncCount(): Flow<Int> {
        return combine(
            db.invoiceDao().observePendingSyncInvoiceCount(),
            db.paymentDao().observePendingSyncPaymentCount(),
            db.customerDao().observePendingSyncCustomerCount(),
            db.stockAdjustmentDao().observePendingSyncAdjustmentCount()
        ) { invoiceCount, paymentCount, customerCount, adjustmentCount ->
            invoiceCount + paymentCount + customerCount + adjustmentCount
        }
    }

    fun observePendingSyncCount(companyId: Long): Flow<Int> {
        return combine(
            db.invoiceDao().observePendingSyncInvoiceCountForCompany(companyId),
            db.paymentDao().observePendingSyncPaymentCountForCompany(companyId),
            db.customerDao().observePendingSyncCustomerCountForCompany(companyId),
            db.stockAdjustmentDao().observePendingSyncAdjustmentCountForCompany(companyId)
        ) { invoiceCount, paymentCount, customerCount, adjustmentCount ->
            invoiceCount + paymentCount + customerCount + adjustmentCount
        }
    }

    fun observePendingInvoiceCount(): Flow<Int> = db.invoiceDao().observePendingSyncInvoiceCount()
    fun observePendingPaymentCount(): Flow<Int> = db.paymentDao().observePendingSyncPaymentCount()
    fun observePendingCustomerCount(): Flow<Int> = db.customerDao().observePendingSyncCustomerCount()
    fun observePendingAdjustmentCount(): Flow<Int> = db.stockAdjustmentDao().observePendingSyncAdjustmentCount()

    suspend fun getActiveCompany(): Company? {
        return db.companyDao().getActiveCompany()?.toDomain()
    }

    suspend fun getCreditNoteById(id: Long): CreditNoteEntity? {
        return db.creditNoteDao().getCreditNoteById(id)
    }

    suspend fun getCreditNoteByNumber(companyId: Long, creditNoteNumber: String): CreditNoteEntity? {
        return db.creditNoteDao().getCreditNoteByNumber(companyId, creditNoteNumber)
    }

    suspend fun getInvoiceById(id: Long): InvoiceEntity? {
        return db.invoiceDao().getInvoiceById(id)
    }

    suspend fun getInvoiceByServerOrderId(serverOrderId: Long): InvoiceEntity? {
        return db.invoiceDao().getInvoiceByServerOrderId(serverOrderId)
    }

    suspend fun getInvoiceByNumber(companyId: Long, invoiceNumber: String): InvoiceEntity? {
        return db.invoiceDao().getInvoiceByNumber(companyId, invoiceNumber)
    }

    suspend fun getTotalSales(companyId: Long): Double {
        return db.invoiceDao().getTotalSales(companyId) ?: 0.0
    }

    suspend fun getInvoiceCount(companyId: Long): Int {
        return db.invoiceDao().getInvoiceCount(companyId)
    }

    suspend fun syncInvoicesWithServer(
        companyId: Long,
        serverOrders: List<com.digitalchopda.shared.network.ApiOrderDto>? = null,
        pruneMissing: Boolean = true
    ): Result<Int> {
        val api = apiService ?: return Result.success(0)
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            try {
                // Flush local pending invoices first
                try {
                    syncPendingInvoices()
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (e: Exception) {
                    platformLog("w", "BillingRepo", "${"Outbox flush before order fetch had errors"}: ${e.message}")
                }

                val remoteOrders: List<com.digitalchopda.shared.network.ApiOrderDto> = if (serverOrders != null) {
                    serverOrders
                } else {
                    val res = api.getOrders(limit = 200)
                    if (!res.isSuccessful || res.body() == null) {
                        return@withContext Result.failure(Exception("Failed to fetch orders: ${res.code()}"))
                    }
                    res.body()!!
                }
                var syncedCount = 0
                db.runInWriteTransaction {
                    val existingAll = db.invoiceDao().getAllInvoicesSync(companyId)
                    val byServerId = existingAll.filter { it.serverOrderId != null }.associateBy { it.serverOrderId!! }
                    val byNumber = existingAll.associateBy { it.invoiceNumber }
                    val remoteOrderIds = HashSet<Long>(remoteOrders.size)

                    for (o in remoteOrders) {
                        val oBizId = o.businessId ?: companyId
                        if (oBizId != companyId) {
                            continue
                        }
                        remoteOrderIds.add(o.id)
                        val invoiceNum = o.invoiceNumber ?: o.orderNumber ?: "INV-${o.id}"
                        val custName = o.customerName ?: o.name ?: "Customer"
                        val custPhone = o.customerPhone ?: o.phone ?: ""
                        val existing = byServerId[o.id] ?: byNumber[invoiceNum]
                        val grandTot = o.grandTotal ?: existing?.grandTotal ?: 0.0
                        val resolvedRoundOff = o.roundOff ?: existing?.roundOff ?: 0.0
                        val computedFromItems: Pair<Double, Double>? = if ((o.totalAmount == null || o.taxAmount == null) && !o.items.isNullOrEmpty()) {
                            var subAcc = 0.0
                            var taxAcc = 0.0
                            for (it in o.items) {
                                val raw = it.quantity * it.unitPrice
                                val disc = when {
                                    (it.discountAmount ?: 0.0) > 0.0 -> it.discountAmount ?: 0.0
                                    (it.discountPercent ?: 0.0) > 0.0 -> kotlin.math.round(raw * ((it.discountPercent ?: 0.0) / 100.0) * 100.0) / 100.0
                                    else -> 0.0
                                }
                                val net = (raw - disc).coerceAtLeast(0.0)
                                val base = kotlin.math.round(net * 100.0) / 100.0
                                val tax = kotlin.math.round(net * ((it.gstRate ?: 0.0) / 100.0) * 100.0) / 100.0
                                subAcc += base
                                taxAcc += tax
                            }
                            Pair(kotlin.math.round(subAcc * 100.0) / 100.0, kotlin.math.round(taxAcc * 100.0) / 100.0)
                        } else null
                        val subTot = o.totalAmount ?: computedFromItems?.first ?: existing?.subtotal ?: (grandTot - resolvedRoundOff)
                        val taxTot = o.taxAmount ?: computedFromItems?.second ?: existing?.let { it.cgst + it.sgst + it.igst } ?: 0.0
                        val isPaid = o.paymentStatus?.equals("paid", ignoreCase = true) == true
                        val isPartial = o.paymentStatus?.equals("partially_paid", ignoreCase = true) == true
                        val statusStr = when {
                            isPaid -> "PAID"
                            isPartial -> "PARTIAL"
                            else -> "UNPAID"
                        }
                        val settledFromDue = o.balanceDue?.let { (grandTot - it).coerceIn(0.0, grandTot) }
                        val recAmount = settledFromDue
                            ?: ((o.receivedAmount ?: 0.0) + (o.creditedAmount ?: 0.0)).takeIf { it > 0.001 }
                            ?: (if (isPaid) grandTot else (existing?.paidAmount ?: 0.0))
                        val createdAtMillis = com.digitalchopda.shared.util.DateTimeUtils
                            .parseIsoDateToMillis(o.createdAt ?: o.invoiceDate)
                            .takeIf { it > 0L }
                            ?: existing?.createdAt
                            ?: com.digitalchopda.shared.currentEpochMillis()

                        val isIgst = if (o.taxMode != null) {
                            o.taxMode.equals("igst", ignoreCase = true)
                        } else {
                            (existing?.igst ?: 0.0) > 0.0
                        }
                        val resolvedCgst = if (isIgst) 0.0 else taxTot / 2.0
                        val resolvedSgst = if (isIgst) 0.0 else taxTot / 2.0
                        val resolvedIgst = if (isIgst) taxTot else 0.0
                        val resolvedPayMode = when (o.paymentMethod?.lowercase()) {
                            "upi" -> "UPI"
                            "bank", "bank_transfer", "neft", "rtgs", "imps", "cheque" -> "BANK"
                            else -> "CASH"
                        }

                        val derivedSummary = o.itemsSummary?.takeIf { it.isNotBlank() }
                            ?: if (!o.items.isNullOrEmpty()) {
                                o.items.joinToString(", ") { "${it.productName} ×${com.digitalchopda.shared.domain.model.formatQuantity(it.quantity)}" }
                            } else {
                                null
                            }

                        val itemsJsonStr = buildSyncedOrderItemsJson(o.items)

                        val fulfillment = o.fulfillmentStatus ?: existing?.fulfillmentStatus ?: "not_ready"

                        if (existing != null) {
                            db.invoiceDao().updateInvoice(
                                existing.copy(
                                    companyId = companyId,
                                    invoiceNumber = invoiceNum,
                                    customerName = custName,
                                    customerPhone = custPhone,
                                    itemsSummary = derivedSummary ?: existing.itemsSummary.ifBlank { "Goods / Services" },
                                    itemsJson = if (itemsJsonStr.isNotBlank()) itemsJsonStr else existing.itemsJson,
                                    subtotal = subTot,
                                    cgst = resolvedCgst,
                                    sgst = resolvedSgst,
                                    igst = resolvedIgst,
                                    roundOff = resolvedRoundOff,
                                    grandTotal = grandTot,
                                    paidAmount = recAmount,
                                    status = statusStr,
                                    paymentMode = if (o.paymentMethod != null) resolvedPayMode else existing.paymentMode,
                                    fulfillmentStatus = fulfillment,
                                    syncStatus = "SYNCED",
                                    serverOrderId = o.id,
                                    discountType = o.discountType ?: "none",
                                    discountMode = o.discountMode ?: "percent",
                                    discountValue = o.discountValue ?: 0.0,
                                    discountAmount = o.discountAmount ?: 0.0,
                                    isDiscountBeforeTax = o.isDiscountBeforeTax ?: true,
                                    godownId = o.godownId ?: existing.godownId,
                                    ewayBillNo = o.ewayBillNo ?: existing.ewayBillNo,
                                    invoiceDate = o.invoiceDate?.take(10) ?: existing.invoiceDate,
                                    dueDate = o.dueDate?.take(10) ?: existing.dueDate,
                                    orderRef = o.orderRef ?: existing.orderRef,
                                    billingAddressId = o.billingAddressId ?: existing.billingAddressId,
                                    billingName = o.billingName ?: existing.billingName,
                                    billingPhone = o.billingPhone ?: existing.billingPhone,
                                    billingAddress = o.billingAddress ?: existing.billingAddress,
                                    billingCity = o.billingCity ?: existing.billingCity,
                                    billingState = o.billingState ?: existing.billingState,
                                    billingPincode = o.billingPincode ?: existing.billingPincode,
                                    shippingAddressId = o.shippingAddressId ?: existing.shippingAddressId,
                                    shippingName = o.shippingName ?: existing.shippingName,
                                    shippingPhone = o.shippingPhone ?: existing.shippingPhone,
                                    shippingAddress = o.deliveryAddress ?: existing.shippingAddress,
                                    shippingCity = o.shippingCity ?: existing.shippingCity,
                                    shippingState = o.shippingState ?: existing.shippingState,
                                    shippingPincode = o.shippingPincode ?: existing.shippingPincode,
                                    createdAt = if (createdAtMillis > 0L) createdAtMillis else existing.createdAt
                                )
                            )
                        } else {
                            db.invoiceDao().insertInvoice(
                                InvoiceEntity(
                                    companyId = companyId,
                                    invoiceNumber = invoiceNum,
                                    customerName = custName,
                                    customerPhone = custPhone,
                                    itemsSummary = derivedSummary ?: "Goods / Services",
                                    itemsJson = itemsJsonStr,
                                    subtotal = subTot,
                                    cgst = resolvedCgst,
                                    sgst = resolvedSgst,
                                    igst = resolvedIgst,
                                    roundOff = resolvedRoundOff,
                                    grandTotal = grandTot,
                                    paidAmount = recAmount,
                                    status = statusStr,
                                    paymentMode = resolvedPayMode,
                                    fulfillmentStatus = fulfillment,
                                    syncStatus = "SYNCED",
                                    idempotencyKey = "server-${o.id}-${currentEpochMillis()}",
                                    serverOrderId = o.id,
                                    discountType = o.discountType ?: "none",
                                    discountMode = o.discountMode ?: "percent",
                                    discountValue = o.discountValue ?: 0.0,
                                    discountAmount = o.discountAmount ?: 0.0,
                                    isDiscountBeforeTax = o.isDiscountBeforeTax ?: true,
                                    godownId = o.godownId,
                                    ewayBillNo = o.ewayBillNo,
                                    invoiceDate = o.invoiceDate?.take(10),
                                    dueDate = o.dueDate?.take(10),
                                    orderRef = o.orderRef,
                                    billingAddressId = o.billingAddressId,
                                    billingName = o.billingName,
                                    billingPhone = o.billingPhone,
                                    billingAddress = o.billingAddress,
                                    billingCity = o.billingCity,
                                    billingState = o.billingState,
                                    billingPincode = o.billingPincode,
                                    shippingAddressId = o.shippingAddressId,
                                    shippingName = o.shippingName,
                                    shippingPhone = o.shippingPhone,
                                    shippingAddress = o.deliveryAddress,
                                    shippingCity = o.shippingCity,
                                    shippingState = o.shippingState,
                                    shippingPincode = o.shippingPincode,
                                    createdAt = createdAtMillis
                                )
                            )
                        }
                        syncedCount++
                    }

                    // 🧹 Authoritative Reconciliation: Prune stale/duplicate synced invoices from preloaded list
                    val groupedInvoices = existingAll
                        .filter { it.companyId == companyId && it.serverOrderId != null && it.serverOrderId in remoteOrderIds }
                        .groupBy { it.serverOrderId!! }
                    val isTruncatedFastSync = remoteOrders.size >= 200
                    if (pruneMissing && !isTruncatedFastSync) {
                        for (existingInv in existingAll) {
                            if (existingInv.companyId == companyId && (
                                    (existingInv.serverOrderId != null && existingInv.serverOrderId !in remoteOrderIds && existingInv.syncStatus == "SYNCED") ||
                                    (existingInv.serverOrderId == null && existingInv.syncStatus == "SYNCED")
                                )
                            ) {
                                db.invoiceDao().deleteInvoice(existingInv.id)
                            }
                        }
                    }
                    for ((_, duplicates) in groupedInvoices) {
                        if (duplicates.size > 1) {
                            val sorted = duplicates.sortedByDescending { it.id }
                            for (dup in sorted.drop(1)) {
                                db.invoiceDao().deleteInvoice(dup.id)
                            }
                        }
                    }
                }

                com.digitalchopda.shared.core.network.SyncCoordinator.markSynced("invoices:$companyId")
                Result.success(syncedCount)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                platformLog("e", "BillingRepository", "${"Error syncing orders/invoices from server"}: ${e.message}")
                Result.failure(e)
            }
        }
    }

    suspend fun fetchBillingHubSummary(): Result<com.digitalchopda.shared.network.ApiBillingHubSummaryResponse> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline mode"))
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            try {
                val res = api.getBillingHubSummary()
                if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
                else Result.failure(IllegalStateException("Summary failed (${res.code()})"))
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    fun mapServerOrderToEntity(
        companyId: Long,
        o: com.digitalchopda.shared.network.ApiOrderDto,
        existing: InvoiceEntity? = null
    ): InvoiceEntity {
        val invoiceNum = o.invoiceNumber ?: o.orderNumber ?: "INV-${o.id}"
        val custName = o.customerName ?: o.name ?: "Customer"
        val custPhone = o.customerPhone ?: o.phone ?: ""
        val grandTot = o.grandTotal ?: 0.0
        val resolvedRoundOff = o.roundOff ?: 0.0
        val computedFromItems: Pair<Double, Double>? = if ((o.totalAmount == null || o.taxAmount == null) && !o.items.isNullOrEmpty()) {
            var subAcc = 0.0
            var taxAcc = 0.0
            for (it in o.items) {
                val raw = it.quantity * it.unitPrice
                val disc = when {
                    (it.discountAmount ?: 0.0) > 0.0 -> it.discountAmount ?: 0.0
                    (it.discountPercent ?: 0.0) > 0.0 -> kotlin.math.round(raw * ((it.discountPercent ?: 0.0) / 100.0) * 100.0) / 100.0
                    else -> 0.0
                }
                val net = (raw - disc).coerceAtLeast(0.0)
                subAcc += kotlin.math.round(net * 100.0) / 100.0
                taxAcc += kotlin.math.round(net * ((it.gstRate ?: 0.0) / 100.0) * 100.0) / 100.0
            }
            Pair(kotlin.math.round(subAcc * 100.0) / 100.0, kotlin.math.round(taxAcc * 100.0) / 100.0)
        } else null
        val subTot = o.totalAmount ?: computedFromItems?.first ?: (grandTot - resolvedRoundOff)
        val taxTot = o.taxAmount ?: computedFromItems?.second ?: 0.0
        val isPaid = o.paymentStatus?.equals("paid", ignoreCase = true) == true
        val isPartial = o.paymentStatus?.equals("partially_paid", ignoreCase = true) == true
        val statusStr = when {
            isPaid -> "PAID"
            isPartial -> "PARTIAL"
            else -> "UNPAID"
        }
        val settledFromDue = o.balanceDue?.let { (grandTot - it).coerceIn(0.0, grandTot) }
        val recAmount = settledFromDue
            ?: ((o.receivedAmount ?: 0.0) + (o.creditedAmount ?: 0.0)).takeIf { it > 0.001 }
            ?: (if (isPaid) grandTot else 0.0)
        val createdAtMillis = com.digitalchopda.shared.util.DateTimeUtils
            .parseIsoDateToMillis(o.createdAt ?: o.invoiceDate)
            .takeIf { it > 0L }
            ?: existing?.createdAt
            ?: com.digitalchopda.shared.currentEpochMillis()
        val isIgst = o.taxMode?.equals("igst", ignoreCase = true) == true
        val resolvedCgst = if (isIgst) 0.0 else taxTot / 2.0
        val resolvedSgst = if (isIgst) 0.0 else taxTot / 2.0
        val resolvedIgst = if (isIgst) taxTot else 0.0
        val resolvedPayMode = when (o.paymentMethod?.lowercase()) {
            "upi" -> "UPI"
            "bank", "bank_transfer", "neft", "rtgs", "imps", "cheque" -> "BANK"
            else -> "CASH"
        }
        val derivedSummary = o.itemsSummary?.takeIf { it.isNotBlank() }
            ?: if (!o.items.isNullOrEmpty()) {
                o.items.joinToString(", ") { "${it.productName} ×${com.digitalchopda.shared.domain.model.formatQuantity(it.quantity)}" }
            } else null
        val itemsJsonStr = buildSyncedOrderItemsJson(o.items)
        val fulfillment = o.fulfillmentStatus ?: existing?.fulfillmentStatus ?: "not_ready"

        return InvoiceEntity(
            id = existing?.id ?: 0L,
            companyId = companyId,
            invoiceNumber = invoiceNum,
            customerName = custName,
            customerPhone = custPhone,
            itemsSummary = derivedSummary ?: existing?.itemsSummary?.ifBlank { "Goods / Services" } ?: "Goods / Services",
            itemsJson = if (itemsJsonStr.isNotBlank()) itemsJsonStr else existing?.itemsJson ?: "",
            subtotal = subTot,
            cgst = resolvedCgst,
            sgst = resolvedSgst,
            igst = resolvedIgst,
            roundOff = resolvedRoundOff,
            grandTotal = grandTot,
            paidAmount = recAmount,
            status = statusStr,
            paymentMode = if (o.paymentMethod != null) resolvedPayMode else existing?.paymentMode ?: "CASH",
            fulfillmentStatus = fulfillment,
            syncStatus = "SYNCED",
            idempotencyKey = existing?.idempotencyKey ?: "server-${o.id}-${currentEpochMillis()}",
            serverOrderId = o.id,
            discountType = o.discountType ?: "none",
            discountMode = o.discountMode ?: "percent",
            discountValue = o.discountValue ?: 0.0,
            discountAmount = o.discountAmount ?: 0.0,
            isDiscountBeforeTax = o.isDiscountBeforeTax ?: true,
            godownId = o.godownId ?: existing?.godownId,
            ewayBillNo = o.ewayBillNo ?: existing?.ewayBillNo,
            invoiceDate = o.invoiceDate?.take(10) ?: existing?.invoiceDate,
            dueDate = o.dueDate?.take(10) ?: existing?.dueDate,
            orderRef = o.orderRef ?: existing?.orderRef,
            billingAddressId = o.billingAddressId ?: existing?.billingAddressId,
            billingName = o.billingName ?: existing?.billingName,
            billingPhone = o.billingPhone ?: existing?.billingPhone,
            billingAddress = o.billingAddress ?: existing?.billingAddress,
            billingCity = o.billingCity ?: existing?.billingCity,
            billingState = o.billingState ?: existing?.billingState,
            billingPincode = o.billingPincode ?: existing?.billingPincode,
            shippingAddressId = o.shippingAddressId ?: existing?.shippingAddressId,
            shippingName = o.shippingName ?: existing?.shippingName,
            shippingPhone = o.shippingPhone ?: existing?.shippingPhone,
            shippingAddress = o.deliveryAddress ?: existing?.shippingAddress,
            shippingCity = o.shippingCity ?: existing?.shippingCity,
            shippingState = o.shippingState ?: existing?.shippingState,
            shippingPincode = o.shippingPincode ?: existing?.shippingPincode,
            createdAt = createdAtMillis
        )
    }

    var lastOrdersPageHasMore: Boolean? = null
        private set

    suspend fun fetchOrdersPage(
        companyId: Long,
        status: String? = null,
        paymentStatus: String? = null,
        fulfillmentStatus: String? = null,
        source: String? = null,
        dateFrom: String? = null,
        dateTo: String? = null,
        contactId: Long? = null,
        isInvoice: Boolean? = null,
        query: String? = null,
        page: Int = 1,
        limit: Int = 50,
        lite: Boolean = true
    ): Result<List<InvoiceEntity>> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline mode"))
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            try {
                val res = api.getOrders(
                    status = status,
                    paymentStatus = paymentStatus,
                    fulfillmentStatus = fulfillmentStatus,
                    source = source,
                    dateFrom = dateFrom,
                    dateTo = dateTo,
                    contactId = contactId,
                    isInvoice = isInvoice,
                    query = query,
                    page = page,
                    limit = limit,
                    lite = lite
                )
                if (!res.isSuccessful || res.body() == null) {
                    return@withContext Result.failure(IllegalStateException("Failed to fetch orders (${res.code()})"))
                }
                val mapped = res.body()!!
                    .filter { (it.businessId ?: companyId) == companyId }
                    .map { o -> mapServerOrderToEntity(companyId, o) }
                lastOrdersPageHasMore = res.header("X-Has-More")?.equals("true", ignoreCase = true)
                Result.success(mapped)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun fetchOrdersStats(
        paymentStatus: String? = null,
        fulfillmentStatus: String? = null,
        source: String? = null,
        dateFrom: String? = null,
        dateTo: String? = null,
        contactId: Long? = null,
        isInvoice: Boolean? = true,
        query: String? = null
    ): Result<com.digitalchopda.shared.network.ApiOrdersStatsResponse> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline mode"))
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            try {
                val res = api.getOrdersStats(
                    paymentStatus = paymentStatus,
                    fulfillmentStatus = fulfillmentStatus,
                    source = source,
                    dateFrom = dateFrom,
                    dateTo = dateTo,
                    contactId = contactId,
                    isInvoice = isInvoice,
                    query = query
                )
                if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
                else Result.failure(IllegalStateException("Failed to fetch order stats (${res.code()})"))
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun ensureOrderCachedInRoom(companyId: Long, invoice: InvoiceEntity): Long {
        if (invoice.id > 0L) return invoice.id
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            val srvId = invoice.serverOrderId
            val existing = (if (srvId != null && srvId > 0L) db.invoiceDao().getInvoiceByServerOrderId(srvId) else null)
                ?: db.invoiceDao().getInvoiceByNumber(companyId, invoice.invoiceNumber)
            if (existing != null) {
                db.invoiceDao().updateInvoice(
                    invoice.copy(
                        id = existing.id,
                        idempotencyKey = existing.idempotencyKey,
                        itemsJson = invoice.itemsJson.ifBlank { existing.itemsJson },
                        itemsSummary = invoice.itemsSummary.ifBlank { existing.itemsSummary }
                    )
                )
                existing.id
            } else {
                db.invoiceDao().insertInvoice(invoice)
            }
        }
    }

    suspend fun fetchPaymentsPage(
        companyId: Long,
        isOut: Boolean,
        paymentMode: String? = null,
        contactId: Long? = null,
        dateFrom: String? = null,
        dateTo: String? = null,
        query: String? = null,
        limit: Int = 50,
        offset: Int = 0
    ): Result<List<PaymentEntity>> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline mode"))
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            try {
                val res = if (isOut) {
                    api.getPaymentsOut(
                        query = query,
                        paymentMode = paymentMode,
                        contactId = contactId,
                        dateFrom = dateFrom,
                        dateTo = dateTo,
                        limit = limit,
                        offset = offset
                    )
                } else {
                    api.getPaymentsIn(
                        query = query,
                        paymentMode = paymentMode,
                        contactId = contactId,
                        dateFrom = dateFrom,
                        dateTo = dateTo,
                        limit = limit,
                        offset = offset
                    )
                }
                if (!res.isSuccessful || res.body() == null) {
                    return@withContext Result.failure(IllegalStateException("Failed to fetch payments (${res.code()})"))
                }
                val mapped = res.body()!!.map { p ->
                    val createdMs = com.digitalchopda.shared.util.DateTimeUtils
                        .parseIsoDateToMillis(p.paidAt)
                        .takeIf { it > 0L }
                        ?: com.digitalchopda.shared.currentEpochMillis()
                    val partyName = if (isOut) (p.supplierName ?: p.customerName ?: "Supplier") else (p.customerName ?: "Customer")
                    val partyPhone = if (isOut) (p.supplierPhone ?: p.customerPhone ?: "") else (p.customerPhone ?: "")
                    val refDoc = if (isOut) (p.allocatedBills?.takeIf { it.isNotBlank() } ?: p.purchaseNumber ?: p.invoiceNumber ?: "")
                    else (p.allocatedInvoices?.takeIf { it.isNotBlank() } ?: p.invoiceNumber ?: "")
                    PaymentEntity(
                        id = 0L,
                        companyId = p.businessId ?: companyId,
                        customerId = p.contactId ?: 0L,
                        customerPhone = partyPhone,
                        customerName = partyName,
                        invoiceId = p.orderId,
                        purchaseId = p.purchaseId,
                        invoiceNumber = refDoc,
                        amount = p.amount,
                        isJama = !isOut,
                        paymentMode = (p.paymentMode ?: "cash").uppercase(),
                        receiptNumber = p.receiptNumber ?: "REC-${p.id}",
                        notes = p.notes ?: "",
                        syncStatus = "SYNCED",
                        serverPaymentId = p.id,
                        clientReferenceId = p.clientReferenceId ?: "srv_${p.id}",
                        serverContactId = p.contactId,
                        isSettlement = p.isSettlement ?: false,
                        isVoid = p.isVoid ?: false,
                        createdAt = createdMs
                    )
                }
                Result.success(mapped)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun refreshInvoiceFromServer(localId: Long, serverOrderId: Long): InvoiceEntity? {
        val api = apiService ?: return null
        if (serverOrderId <= 0L) return null
        return try {
            val res = api.getOrderDetail(serverOrderId)
            val o = if (res.isSuccessful) res.body() else null
            if (o != null) {
                val existing = db.invoiceDao().getInvoiceById(localId) ?: return null
                val grandTot = o.grandTotal ?: existing.grandTotal
                val paySt = o.paymentStatus?.lowercase().orEmpty()
                val fulSt = o.fulfillmentStatus?.lowercase().orEmpty()
                val isPaid = paySt == "paid"
                val isPartial = paySt == "partially_paid"
                val statusStr = when {
                    paySt in setOf("cancelled", "canceled") || fulSt in setOf("cancelled", "canceled") -> "CANCELLED"
                    paySt in setOf("void", "voided") -> "VOID"
                    paySt == "draft" -> "DRAFT"
                    isPaid -> "PAID"
                    isPartial -> "PARTIAL"
                    else -> "UNPAID"
                }
                val settledFromDue = o.balanceDue?.let { (grandTot - it).coerceIn(0.0, grandTot) }
                val recAmount = settledFromDue
                    ?: ((o.receivedAmount ?: 0.0) + (o.creditedAmount ?: 0.0)).takeIf { it > 0.001 }
                    ?: (if (isPaid) grandTot else 0.0)
                val derivedSummary = o.itemsSummary?.takeIf { it.isNotBlank() }
                    ?: if (!o.items.isNullOrEmpty()) {
                        o.items.joinToString(", ") { "${it.productName} ×${com.digitalchopda.shared.domain.model.formatQuantity(it.quantity)}" }
                    } else {
                        null
                    }
                val itemsJsonStr = buildSyncedOrderItemsJson(o.items)
                val updated = existing.copy(
                    itemsSummary = derivedSummary ?: existing.itemsSummary,
                    itemsJson = if (itemsJsonStr.isNotBlank()) itemsJsonStr else existing.itemsJson,
                    subtotal = o.totalAmount ?: existing.subtotal,
                    grandTotal = grandTot,
                    paidAmount = recAmount,
                    status = statusStr,
                    cgst = if (o.taxMode?.equals("igst", ignoreCase = true) == true) 0.0 else ((o.taxAmount ?: (existing.cgst + existing.sgst + existing.igst)) / 2.0),
                    sgst = if (o.taxMode?.equals("igst", ignoreCase = true) == true) 0.0 else ((o.taxAmount ?: (existing.cgst + existing.sgst + existing.igst)) / 2.0),
                    igst = if (o.taxMode?.equals("igst", ignoreCase = true) == true) (o.taxAmount ?: (existing.cgst + existing.sgst + existing.igst)) else 0.0,
                    roundOff = o.roundOff ?: existing.roundOff,
                    fulfillmentStatus = o.fulfillmentStatus ?: existing.fulfillmentStatus,
                    discountType = o.discountType ?: existing.discountType,
                    discountMode = o.discountMode ?: existing.discountMode,
                    discountValue = o.discountValue ?: existing.discountValue,
                    discountAmount = o.discountAmount ?: existing.discountAmount,
                    isDiscountBeforeTax = o.isDiscountBeforeTax ?: existing.isDiscountBeforeTax,
                    godownId = o.godownId ?: existing.godownId,
                    ewayBillNo = o.ewayBillNo ?: existing.ewayBillNo,
                    invoiceDate = o.invoiceDate?.take(10) ?: existing.invoiceDate,
                    dueDate = o.dueDate?.take(10) ?: existing.dueDate,
                    orderRef = o.orderRef ?: existing.orderRef,
                    billingAddressId = o.billingAddressId ?: existing.billingAddressId,
                    billingName = o.billingName ?: existing.billingName,
                    billingPhone = o.billingPhone ?: existing.billingPhone,
                    billingAddress = o.billingAddress ?: existing.billingAddress,
                    billingCity = o.billingCity ?: existing.billingCity,
                    billingState = o.billingState ?: existing.billingState,
                    billingPincode = o.billingPincode ?: existing.billingPincode,
                    shippingAddressId = o.shippingAddressId ?: existing.shippingAddressId,
                    shippingName = o.shippingName ?: existing.shippingName,
                    shippingPhone = o.shippingPhone ?: existing.shippingPhone,
                    shippingAddress = o.deliveryAddress ?: existing.shippingAddress,
                    shippingCity = o.shippingCity ?: existing.shippingCity,
                    shippingState = o.shippingState ?: existing.shippingState,
                    shippingPincode = o.shippingPincode ?: existing.shippingPincode,
                    syncStatus = "SYNCED"
                )
                db.invoiceDao().updateInvoice(updated)
                updated
            } else null
        } catch (_: Exception) { null }
    }

    suspend fun syncPaymentsFromFastSync(companyId: Long): Result<Int> {
        val api = apiService ?: return Result.failure(IllegalStateException("No network client"))
        return try {
            val res = api.fastSyncGet()
            val data = res.takeIf { it.isSuccessful }?.body()?.data
                ?: return Result.failure(IllegalStateException("Failed to fetch fast sync: ${res.code()}"))
            val countRes = syncPaymentsWithServer(companyId, data.payments, pruneMissing = !data.paymentsTruncated)
            runCatching { syncInvoicesWithServer(companyId, data.orders, pruneMissing = false) }
            countRes
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun syncPaymentsWithServer(
        companyId: Long,
        serverPayments: List<com.digitalchopda.shared.network.ApiPaymentDto>,
        pruneMissing: Boolean = true
    ): Result<Int> {
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            try {
                val localPayments = db.paymentDao().getPaymentsSync(companyId)
                val byServerId = localPayments.filter { it.serverPaymentId != null }.associateBy { it.serverPaymentId }
                val byClientRef = localPayments.associateBy { it.clientReferenceId }
                val byReceiptNo = localPayments.filter { it.receiptNumber.isNotBlank() }.associateBy { it.receiptNumber }

                val localCustomers = db.customerDao().getCustomersSync(companyId)
                val custByServerId = localCustomers.filter { it.serverContactId != null }.associateBy { it.serverContactId }
                val custByPhone = localCustomers.associateBy { it.phone }
                val remotePaymentIds = HashSet<Long>(serverPayments.size)

                var syncedCount = 0
                db.runInWriteTransaction {
                    for (sp in serverPayments) {
                        val spBizId = sp.businessId ?: companyId
                        if (spBizId != companyId) continue
                        remotePaymentIds.add(sp.id)

                        val existing = byServerId[sp.id]
                            ?: (sp.clientReferenceId?.let { byClientRef[it] })
                            ?: (sp.receiptNumber?.let { byReceiptNo[it] })

                        val matchedCust = (sp.contactId?.let { custByServerId[it] })
                            ?: (sp.customerPhone?.let { custByPhone[it] })

                        val isJama = !sp.direction.equals("out", ignoreCase = true)
                        val paidAtMillis = sp.paidAt?.let { com.digitalchopda.shared.util.DateTimeUtils.parseIsoDateToMillis(it) }
                            ?: currentEpochMillis()
                        val defaultPrefix = if (isJama) "REC" else "OUT"
                        val fallbackReceipt = "$defaultPrefix-${sp.id.toString().padStart(4, '0')}"

                        val entity = PaymentEntity(
                            id = existing?.id ?: 0L,
                            companyId = companyId,
                            customerId = matchedCust?.id ?: existing?.customerId,
                            customerPhone = sp.customerPhone ?: matchedCust?.phone ?: existing?.customerPhone ?: "",
                            customerName = sp.customerName ?: matchedCust?.name ?: existing?.customerName ?: "",
                            invoiceId = existing?.invoiceId,
                            orderId = sp.orderId ?: existing?.orderId,
                            purchaseId = sp.purchaseId ?: existing?.purchaseId,
                            invoiceNumber = sp.invoiceNumber ?: existing?.invoiceNumber ?: "",
                            amount = sp.amount,
                            isJama = isJama,
                            paymentMode = (sp.paymentMode ?: existing?.paymentMode ?: "cash").lowercase(),
                            receiptNumber = sp.receiptNumber ?: existing?.receiptNumber ?: fallbackReceipt,
                            notes = sp.notes ?: existing?.notes ?: "",
                            syncStatus = "SYNCED",
                            serverPaymentId = sp.id,
                            clientReferenceId = sp.clientReferenceId ?: existing?.clientReferenceId ?: generateUuid(),
                            serverContactId = sp.contactId ?: existing?.serverContactId,
                            isSettlement = sp.isSettlement ?: existing?.isSettlement ?: false,
                            isVoid = sp.isVoid ?: existing?.isVoid ?: false,
                            createdAt = paidAtMillis,
                            allocationsJson = sp.allocations?.let {
                                com.digitalchopda.shared.network.ChopdaHttpClient.jsonConfig.encodeToString(
                                    kotlinx.serialization.builtins.ListSerializer(
                                        com.digitalchopda.shared.network.ApiPaymentAllocationDto.serializer()
                                    ),
                                    it
                                )
                            } ?: existing?.allocationsJson,
                            referenceNo = sp.referenceNo ?: existing?.referenceNo,
                            treasuryAccountId = sp.treasuryAccountId ?: existing?.treasuryAccountId,
                            tdsAmount = sp.tdsAmount ?: existing?.tdsAmount ?: 0.0,
                            paidAtEpochMs = if (sp.paidAt != null) paidAtMillis else existing?.paidAtEpochMs,
                            unallocatedAmount = sp.unallocatedAmount ?: existing?.unallocatedAmount ?: 0.0
                        )
                        db.paymentDao().insertPayment(entity)
                        syncedCount++
                    }

                    if (pruneMissing) {
                        // Prune payments-table receipts voided/deleted on server while preserving khata direct debits
                        for (lp in localPayments) {
                            if (lp.companyId == companyId &&
                                lp.syncStatus == "SYNCED" &&
                                (lp.isJama || lp.purchaseId != null) &&
                                lp.serverPaymentId != null &&
                                lp.serverPaymentId !in remotePaymentIds
                            ) {
                                db.paymentDao().deletePayment(lp.id)
                            }
                        }
                    }

                    val groupedPayments = localPayments
                        .filter { it.companyId == companyId && it.serverPaymentId != null && it.serverPaymentId in remotePaymentIds }
                        .groupBy { it.serverPaymentId!! }
                    for ((_, duplicates) in groupedPayments) {
                        if (duplicates.size > 1) {
                            for (dup in duplicates.sortedByDescending { it.id }.drop(1)) {
                                db.paymentDao().deletePayment(dup.id)
                            }
                        }
                    }
                }
                com.digitalchopda.shared.core.network.SyncCoordinator.markSynced("payments:$companyId")
                Result.success(syncedCount)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                platformLog("e", "BillingRepository", "${"Error syncing payments from server"}: ${e.message}")
                Result.failure(e)
            }
        }
    }

    suspend fun updateFulfillmentStatus(invoiceId: Long, serverOrderId: Long?, nextStatus: String): Result<Unit> {
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            try {
                if (serverOrderId != null && serverOrderId > 0 && apiService != null) {
                    try {
                        val res = apiService.updateOrderStatus(serverOrderId, mapOf("fulfillment_status" to nextStatus))
                        if (!res.isSuccessful) {
                            val errText = res.errorBodyText().orEmpty()
                            val msg = Regex("\"error\"\\s*:\\s*\"([^\"]+)\"").find(errText)?.groupValues?.getOrNull(1)
                                ?: "Failed to update status (${res.code()})"
                            return@withContext Result.failure(Exception(msg))
                        }
                    } catch (e: Exception) {
                        platformLog("w", "BillingRepository", "Offline or network error updating fulfillment status: ${e.message}")
                    }
                }
                db.invoiceDao().updateFulfillmentStatus(invoiceId, nextStatus)
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    private fun leaseFromServerResponse(
        companyId: Long,
        resolvedDeviceId: String,
        companyPrefix: String,
        companyFy: String,
        body: com.digitalchopda.shared.network.ApiLeaseResponse
    ): LeaseEntity {
        val safePad = (body.padding ?: 4).coerceIn(3, 6)
        val tag = body.deviceTag?.takeIf { it.isNotBlank() } ?: "M1"
        val resolvedPrefix = body.prefix?.takeIf { it.isNotBlank() }
            ?: com.digitalchopda.shared.domain.model.buildOfflineSubseriesPrefix(companyPrefix, tag, safePad)
        val start = (body.rangeStart ?: 1L).coerceAtLeast(1L)
        val end = (body.rangeEnd ?: (start + 199L)).coerceAtLeast(start)
        return LeaseEntity(
            companyId = companyId,
            prefix = resolvedPrefix,
            financialYear = body.financialYear ?: companyFy,
            rangeStart = start,
            rangeEnd = end,
            currentCursor = start,
            deviceId = resolvedDeviceId,
            lastRenewedAt = currentEpochMillis(),
            padding = safePad,
            formatStyle = body.formatStyle ?: "direct",
            seriesMode = body.seriesMode ?: "device_subseries",
            deviceTag = tag
        )
    }

    private suspend fun getOrCreateLocalSubseriesLease(companyId: Long): LeaseEntity {
        val company = db.companyDao().getCompanyById(companyId)
        val companyPrefix = company?.invoicePrefix?.trim()?.ifBlank { "INV-" } ?: "INV-"
        val companyFy = company?.financialYear?.ifBlank { "26-27" } ?: "26-27"
        val resolvedDeviceId = deviceIdProvider().ifBlank { "DEVICE-01" }

        var lease = db.leaseDao().getActiveLease(companyId)
        if (lease != null && lease.seriesMode == "device_subseries" && lease.formatStyle == "direct") {
            val expectedPrefix = com.digitalchopda.shared.domain.model.buildOfflineSubseriesPrefix(
                bizPrefix = companyPrefix,
                deviceTag = lease.deviceTag.ifBlank { "M1" },
                padding = lease.padding
            )
            if (lease.prefix != expectedPrefix || lease.deviceId != resolvedDeviceId) {
                lease = lease.copy(prefix = expectedPrefix, deviceId = resolvedDeviceId)
                db.leaseDao().updateLease(lease)
            }
            return lease
        }

        // First-time offline fallback (or upgrading from legacy INV-/FY/1001 lease)
        val fallbackTag = deriveFallbackDeviceTag(resolvedDeviceId)
        val padding = (company?.invoicePadding ?: 4).coerceIn(4, 5)
        val offlinePrefix = com.digitalchopda.shared.domain.model.buildOfflineSubseriesPrefix(
            bizPrefix = companyPrefix,
            deviceTag = fallbackTag,
            padding = padding
        )
        val existingMax = db.invoiceDao().getAllInvoicesSync(companyId)
            .mapNotNull { extractTrailingSequence(offlinePrefix, it.invoiceNumber) }
            .maxOrNull() ?: 0L
        val startSeq = (existingMax + 1L).coerceAtLeast(1L)
        val newLease = LeaseEntity(
            companyId = companyId,
            prefix = offlinePrefix,
            financialYear = companyFy,
            rangeStart = startSeq,
            rangeEnd = startSeq + 199L,
            currentCursor = startSeq,
            deviceId = resolvedDeviceId,
            padding = padding,
            formatStyle = "direct",
            seriesMode = "device_subseries",
            deviceTag = fallbackTag
        )
        db.leaseDao().deleteLeasesForCompany(companyId)
        db.leaseDao().insertOrUpdateLease(newLease)
        return db.leaseDao().getActiveLease(companyId) ?: newLease
    }

    suspend fun ensureOfflineSubseriesLease(companyId: Long): LeaseEntity? {
        val api = apiService ?: return null
        val company = db.companyDao().getCompanyById(companyId)
        val companyPrefix = company?.invoicePrefix?.trim()?.ifBlank { "INV-" } ?: "INV-"
        val companyFy = company?.financialYear?.ifBlank { "26-27" } ?: "26-27"
        val resolvedDeviceId = deviceIdProvider().ifBlank { "DEVICE-01" }
        val expectedPadding = (company?.invoicePadding ?: 4).coerceIn(4, 5)
        val existing = db.leaseDao().getActiveLease(companyId)
        val expectedSubseriesPrefix = existing?.let {
            val tag = it.deviceTag.ifBlank { "M1" }
            com.digitalchopda.shared.domain.model.buildOfflineSubseriesPrefix(
                bizPrefix = companyPrefix,
                deviceTag = tag,
                padding = expectedPadding
            )
        }
        var needsServerAcquire = existing == null ||
            existing.seriesMode != "device_subseries" ||
            existing.formatStyle != "direct" ||
            existing.deviceTag.isBlank() ||
            existing.padding != expectedPadding ||
            existing.prefix != expectedSubseriesPrefix ||
            existing.deviceId != resolvedDeviceId ||
            existing.toDomain().needsRenewal ||
            existing.toDomain().isExhausted

        // Permanent device_subseries leases only need periodic server sanity checks (24h) when healthy & non-exhausted
        if (!needsServerAcquire && com.digitalchopda.shared.core.network.SyncCoordinator.shouldSyncScreenEntry("lease-verify:$companyId:$resolvedDeviceId", minFreshMs = 86_400_000L)) {
            val verified = try {
                val cur = api.getCurrentLease(resolvedDeviceId, businessIdOverride = companyId)
                com.digitalchopda.shared.core.network.SyncCoordinator.markSynced("lease-verify:$companyId:$resolvedDeviceId")
                val body = cur.body()
                if (cur.isSuccessful && body != null && body.seriesMode == "device_subseries" && body.formatStyle == "direct") {
                    true
                } else {
                    needsServerAcquire = true
                    false
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (_: Exception) {
                // Network hiccup: don't overwrite local cache
                true
            }
            if (verified && !needsServerAcquire) return existing
        } else if (!needsServerAcquire) {
            return existing
        }

        return try {
            val leaseRes = api.acquireLease(
                request = com.digitalchopda.shared.network.ApiLeaseRequest(
                    deviceId = resolvedDeviceId,
                    requestedBlockSize = 200,
                    seriesMode = "device_subseries"
                ),
                businessIdOverride = companyId
            )
            val body = leaseRes.body()
            if (leaseRes.isSuccessful && body != null) {
                val newLease = leaseFromServerResponse(companyId, resolvedDeviceId, companyPrefix, companyFy, body)
                val localMax = db.invoiceDao().getAllInvoicesSync(companyId)
                    .mapNotNull { extractTrailingSequence(newLease.prefix, it.invoiceNumber) }
                    .maxOrNull() ?: 0L
                val safeCursor = maxOf(newLease.currentCursor, localMax + 1L)
                val adjustedLease = newLease.copy(
                    currentCursor = safeCursor,
                    rangeEnd = maxOf(newLease.rangeEnd, safeCursor + 199L)
                )
                db.leaseDao().deleteLeasesForCompany(companyId)
                db.leaseDao().insertOrUpdateLease(adjustedLease)
                db.leaseDao().getActiveLease(companyId) ?: adjustedLease
            } else {
                existing
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (_: Exception) {
            existing
        }
    }

    private suspend fun allocateNextOfflineSubseriesNumber(companyId: Long): String {
        return offlineLeaseMutex.withLock {
            val lease = getOrCreateLocalSubseriesLease(companyId)
            val existingNumbers = db.invoiceDao().getAllInvoicesSync(companyId).map { it.invoiceNumber }.toHashSet()
            var workingLease = lease
            var alloc = allocateLeaseUseCase.allocateNextInvoiceNumber(workingLease.toDomain())
            while (alloc.allocatedNumber in existingNumbers) {
                workingLease = alloc.updatedLease.let {
                    workingLease.copy(currentCursor = it.currentCursor)
                }
                alloc = allocateLeaseUseCase.allocateNextInvoiceNumber(workingLease.toDomain())
            }
            db.leaseDao().updateLease(
                workingLease.copy(
                    currentCursor = alloc.updatedLease.currentCursor,
                    rangeEnd = maxOf(workingLease.rangeEnd, alloc.updatedLease.currentCursor + 199L)
                )
            )
            alloc.allocatedNumber
        }
    }

    suspend fun getNextInvoiceNumber(companyId: Long): String {
        // Try live backend next number check when online
        if (apiService != null) {
            try {
                val nextRes = apiService.getNextInvoiceNumber()
                if (nextRes.isSuccessful && nextRes.body() != null) {
                    // Proactively warm offline device sub-series lease while online
                    try { ensureOfflineSubseriesLease(companyId) } catch (e: kotlinx.coroutines.CancellationException) { throw e } catch (_: Exception) {}
                    return nextRes.body()!!.suggestedNumber
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (_: Exception) {}
        }

        val refreshedLease = try { ensureOfflineSubseriesLease(companyId) } catch (_: Exception) { null }
        val lease = refreshedLease ?: getOrCreateLocalSubseriesLease(companyId)
        val existingNumbers = db.invoiceDao().getAllInvoicesSync(companyId).map { it.invoiceNumber }.toHashSet()
        var candidateLease = lease
        var candidateNumber = candidateLease.toDomain().currentFormattedNumber()
        while (candidateNumber in existingNumbers) {
            val nextCursor = candidateLease.currentCursor + 1L
            candidateLease = candidateLease.copy(
                currentCursor = nextCursor,
                rangeEnd = maxOf(candidateLease.rangeEnd, nextCursor + 199L)
            )
            candidateNumber = candidateLease.toDomain().currentFormattedNumber()
        }
        if (candidateLease.currentCursor != lease.currentCursor) {
            db.leaseDao().updateLease(candidateLease)
        }
        return candidateNumber
    }

    suspend fun saveAndDispatchInvoice(
        company: Company,
        invoice: Invoice,
        applyAvailableCredits: Boolean = false
    ): Result<InvoiceEntity> {
        val summary = invoice.items.joinToString(", ") { "${it.title} (x${it.quantity})" }
        val itemsJson = com.digitalchopda.shared.core.document.DocumentItemParser.toJson(invoice.items)
        val isEdit = invoice.id > 0L
        val existingInvoice = if (isEdit) db.invoiceDao().getInvoiceById(invoice.id) else null

        var finalInvoiceNumber = invoice.invoiceNumber
        var usedOfflineSubseries = false
        var rollbackCustId: Long? = null
        var rollbackDeltaDue: Double = 0.0
        val rollbackStockPrev = mutableListOf<Pair<Long, Double>>()

        val targetId: Long = db.runInWriteTransaction {
            if (isEdit && existingInvoice != null) {
                // Edit Mode: Preserve user-edited invoice number (or fallback), preserve old payments untouched, record revision snapshot
                finalInvoiceNumber = invoice.invoiceNumber.trim().ifBlank { existingInvoice.invoiceNumber }
                val preservedPaid = existingInvoice.paidAmount.coerceAtLeast(0.0)
                val derivedEditStatus = when {
                    preservedPaid > 0.01 && preservedPaid >= invoice.grandTotal - 0.01 -> InvoiceStatus.PAID
                    preservedPaid > 0.01 -> InvoiceStatus.PARTIAL
                    else -> InvoiceStatus.UNPAID
                }
                val revCount = db.orderRevisionDao().getRevisionCount(existingInvoice.id)
                db.orderRevisionDao().insertRevision(
                    OrderRevisionEntity(
                        companyId = company.id,
                        orderId = existingInvoice.id,
                        revisionNumber = revCount + 1,
                        revisionDate = currentEpochMillis(),
                        previousTotal = existingInvoice.grandTotal,
                        newTotal = invoice.grandTotal,
                        deltaAmount = invoice.grandTotal - existingInvoice.grandTotal,
                        reason = "Mobile Edit - Rev ${revCount + 1}",
                        itemsSnapshotJson = existingInvoice.itemsJson.ifBlank { "[]" },
                        newItemsSnapshotJson = itemsJson
                    )
                )

                val updatedEntity = existingInvoice.copy(
                    invoiceNumber = finalInvoiceNumber,
                    customerName = invoice.customerName,
                    customerPhone = invoice.customerPhone,
                    itemsSummary = summary,
                    itemsJson = itemsJson,
                    subtotal = invoice.subtotal,
                    cgst = invoice.cgst,
                    sgst = invoice.sgst,
                    igst = invoice.igst,
                    roundOff = invoice.roundOff,
                    grandTotal = invoice.grandTotal,
                    paidAmount = preservedPaid,
                    status = derivedEditStatus.name,
                    paymentMode = invoice.paymentMode.name,
                    syncStatus = SyncStatus.PENDING_SYNC.name,
                    discountType = invoice.discountType,
                    discountMode = invoice.discountMode,
                    discountValue = invoice.discountValue,
                    discountAmount = invoice.discountAmount,
                    isDiscountBeforeTax = invoice.isDiscountBeforeTax,
                    godownId = invoice.godownId,
                    invoiceDate = invoice.invoiceDate ?: existingInvoice.invoiceDate,
                    dueDate = invoice.dueDate ?: existingInvoice.dueDate,
                    orderRef = invoice.orderRef ?: existingInvoice.orderRef,
                    billingAddressId = invoice.billingAddressId ?: existingInvoice.billingAddressId,
                    billingName = invoice.billingName ?: existingInvoice.billingName,
                    billingPhone = invoice.billingPhone ?: existingInvoice.billingPhone,
                    billingAddress = invoice.billingAddress ?: existingInvoice.billingAddress,
                    billingCity = invoice.billingCity ?: existingInvoice.billingCity,
                    billingState = invoice.billingState ?: existingInvoice.billingState,
                    billingPincode = invoice.billingPincode ?: existingInvoice.billingPincode,
                    shippingAddressId = invoice.shippingAddressId ?: existingInvoice.shippingAddressId,
                    shippingName = invoice.shippingName ?: existingInvoice.shippingName,
                    shippingPhone = invoice.shippingPhone ?: existingInvoice.shippingPhone,
                    shippingAddress = invoice.shippingAddress ?: existingInvoice.shippingAddress,
                    shippingCity = invoice.shippingCity ?: existingInvoice.shippingCity,
                    shippingState = invoice.shippingState ?: existingInvoice.shippingState,
                    shippingPincode = invoice.shippingPincode ?: existingInvoice.shippingPincode
                )
                db.invoiceDao().updateInvoice(updatedEntity)

                // Reconcile Customer Balance on Edit
                val oldDue = existingInvoice.grandTotal - existingInvoice.paidAmount
                val newDue = updatedEntity.grandTotal - updatedEntity.paidAmount
                val deltaDue = newDue - oldDue
                if (kotlin.math.abs(deltaDue) > 0.001 && updatedEntity.customerPhone.isNotBlank()) {
                    val customer = db.customerDao().resolveCustomer(company.id, updatedEntity.customerName, updatedEntity.customerPhone)
                    if (customer != null) {
                        db.customerDao().updateBalance(customer.id, deltaDue)
                        rollbackCustId = customer.id
                        rollbackDeltaDue = deltaDue
                    }
                }

                // Reconcile Product Inventory Stock on Edit
                val touchedProductsPrev = linkedMapOf<Long, Double>()
                if (existingInvoice.itemsJson.isNotBlank()) {
                    val oldParsed = com.digitalchopda.shared.core.document.DocumentItemParser.parseLineItems(
                        itemsJson = existingInvoice.itemsJson,
                        itemsSummary = existingInvoice.itemsSummary
                    )
                    for (oldItem in oldParsed) {
                        if (oldItem.quantity > 0) {
                            val prod = db.productDao().getProductByName(company.id, oldItem.title)
                            if (prod != null) {
                                if (!touchedProductsPrev.containsKey(prod.id)) {
                                    touchedProductsPrev[prod.id] = prod.stockQuantity
                                }
                                db.productDao().updateStock(prod.id, prod.stockQuantity + oldItem.quantity.toDouble())
                            }
                        }
                    }
                }
                for (newItem in invoice.items) {
                    if (newItem.quantity > 0) {
                        val prod = db.productDao().getProductByName(company.id, newItem.title)
                        if (prod != null) {
                            if (!touchedProductsPrev.containsKey(prod.id)) {
                                touchedProductsPrev[prod.id] = prod.stockQuantity
                            }
                            db.productDao().updateStock(prod.id, prod.stockQuantity - newItem.quantity)
                        }
                    }
                }
                touchedProductsPrev.forEach { (pid, origQty) -> rollbackStockPrev.add(pid to origQty) }

                existingInvoice.id
            } else {
                // New Invoice Creation: Advance offline device sub-series ONLY if already using it or completely offline
                val leaseEntity = db.leaseDao().getActiveLease(company.id)
                val isOfflineSeries = leaseEntity != null &&
                    leaseEntity.seriesMode == "device_subseries" &&
                    leaseEntity.formatStyle == "direct" &&
                    invoice.invoiceNumber.startsWith(leaseEntity.prefix)
                if (isOfflineSeries && leaseEntity != null) {
                    val res = allocateLeaseUseCase.allocateNextInvoiceNumber(leaseEntity.toDomain())
                    db.leaseDao().updateLease(
                        leaseEntity.copy(
                            currentCursor = res.updatedLease.currentCursor,
                            rangeEnd = maxOf(leaseEntity.rangeEnd, res.updatedLease.currentCursor + 199L)
                        )
                    )
                    usedOfflineSubseries = true
                    finalInvoiceNumber = invoice.invoiceNumber
                } else if (apiService == null) {
                    val fallbackLease = getOrCreateLocalSubseriesLease(company.id)
                    val res = allocateLeaseUseCase.allocateNextInvoiceNumber(fallbackLease.toDomain())
                    db.leaseDao().updateLease(
                        fallbackLease.copy(
                            currentCursor = res.updatedLease.currentCursor,
                            rangeEnd = maxOf(fallbackLease.rangeEnd, res.updatedLease.currentCursor + 199L)
                        )
                    )
                    usedOfflineSubseries = true
                    finalInvoiceNumber = res.allocatedNumber
                } else {
                    finalInvoiceNumber = invoice.invoiceNumber
                }

                val entity = InvoiceEntity(
                    companyId = company.id,
                    invoiceNumber = finalInvoiceNumber,
                    customerName = invoice.customerName,
                    customerPhone = invoice.customerPhone,
                    itemsSummary = summary,
                    itemsJson = itemsJson,
                    subtotal = invoice.subtotal,
                    cgst = invoice.cgst,
                    sgst = invoice.sgst,
                    igst = invoice.igst,
                    roundOff = invoice.roundOff,
                    grandTotal = invoice.grandTotal,
                    paidAmount = if (invoice.status == InvoiceStatus.PAID) invoice.grandTotal else if (invoice.status == InvoiceStatus.PARTIAL) invoice.paidAmount else 0.0,
                    status = invoice.status.name,
                    paymentMode = invoice.paymentMode.name,
                    syncStatus = if (apiService != null) "SYNCING" else SyncStatus.PENDING_SYNC.name,
                    idempotencyKey = invoice.idempotencyKey,
                    discountType = invoice.discountType,
                    discountMode = invoice.discountMode,
                    discountValue = invoice.discountValue,
                    discountAmount = invoice.discountAmount,
                    isDiscountBeforeTax = invoice.isDiscountBeforeTax,
                    godownId = invoice.godownId,
                    invoiceDate = invoice.invoiceDate,
                    dueDate = invoice.dueDate,
                    orderRef = invoice.orderRef,
                    billingAddressId = invoice.billingAddressId,
                    billingName = invoice.billingName,
                    billingPhone = invoice.billingPhone,
                    billingAddress = invoice.billingAddress,
                    billingCity = invoice.billingCity,
                    billingState = invoice.billingState,
                    billingPincode = invoice.billingPincode,
                    shippingAddressId = invoice.shippingAddressId,
                    shippingName = invoice.shippingName,
                    shippingPhone = invoice.shippingPhone,
                    shippingAddress = invoice.shippingAddress,
                    shippingCity = invoice.shippingCity,
                    shippingState = invoice.shippingState,
                    shippingPincode = invoice.shippingPincode
                )
                val newId = db.invoiceDao().insertInvoice(entity)

                // 1. Immediately Update Customer Khata Balance (Double-Entry Debit for unpaid balance)
                val balanceDue = entity.grandTotal - entity.paidAmount
                if (balanceDue > 0.001 && invoice.customerPhone.isNotBlank()) {
                    val customer = db.customerDao().resolveCustomer(company.id, invoice.customerName, invoice.customerPhone)
                    if (customer != null) {
                        db.customerDao().updateBalance(customer.id, balanceDue)
                        rollbackCustId = customer.id
                        rollbackDeltaDue = balanceDue
                    }
                }

                // 2. Immediately Decrement Local Product Stock for each item (allows negative stock parity with Backend)
                val touchedProductsPrev = linkedMapOf<Long, Double>()
                for (item in invoice.items) {
                    if (item.quantity > 0) {
                        val prod = db.productDao().getProductByName(company.id, item.title)
                        if (prod != null) {
                            if (!touchedProductsPrev.containsKey(prod.id)) {
                                touchedProductsPrev[prod.id] = prod.stockQuantity
                            }
                            db.productDao().updateStock(prod.id, prod.stockQuantity - item.quantity)
                        }
                    }
                }
                touchedProductsPrev.forEach { (pid, origQty) -> rollbackStockPrev.add(pid to origQty) }

                newId
            }
        }

        // Central Depot Dispatch: Push to live backend with Idempotency Key
        try {
            if (apiService != null) {
                val matchedCust = db.customerDao().resolveCustomer(company.id, invoice.customerName, invoice.customerPhone)
                val orderItems = resolveApiOrderItemRequests(db, company.id, invoice.items)
                val effBillAddr = invoice.billingAddress?.trim()?.ifBlank { null } ?: matchedCust?.address?.ifBlank { null }
                val effBillCity = invoice.billingCity?.trim()?.ifBlank { null } ?: matchedCust?.city?.ifBlank { null }
                val effBillState = invoice.billingState?.trim()?.ifBlank { null } ?: invoice.customerState.trim().ifBlank { matchedCust?.state.orEmpty() }.takeIf { it.isNotBlank() }
                val effBillPin = invoice.billingPincode?.trim()?.ifBlank { null } ?: matchedCust?.pincode?.ifBlank { null }
                val effShipAddr = invoice.shippingAddress?.trim()?.ifBlank { null } ?: matchedCust?.shippingAddress?.ifBlank { null } ?: effBillAddr
                val effShipCity = invoice.shippingCity?.trim()?.ifBlank { null } ?: matchedCust?.shippingCity?.ifBlank { null } ?: effBillCity
                val effShipState = invoice.shippingState?.trim()?.ifBlank { null } ?: matchedCust?.shippingState?.ifBlank { null } ?: effBillState
                val effShipPin = invoice.shippingPincode?.trim()?.ifBlank { null } ?: matchedCust?.shippingPincode?.ifBlank { null } ?: effBillPin
                val preservedPaidForEdit = existingInvoice?.paidAmount?.coerceAtLeast(0.0) ?: 0.0
                val editPaymentStatus = when {
                    preservedPaidForEdit > 0.01 && preservedPaidForEdit >= invoice.grandTotal - 0.01 -> "paid"
                    preservedPaidForEdit > 0.01 -> "partially_paid"
                    else -> "pending"
                }
                val orderRequest = ApiCreateOrderRequest(
                    phone = invoice.customerPhone.ifBlank { "9999999999" },
                    name = invoice.customerName.ifBlank { "Walk-in Customer" },
                    city = effBillCity,
                    pincode = effBillPin,
                    items = orderItems,
                    paymentStatus = if (isEdit) {
                        editPaymentStatus
                    } else {
                        when (invoice.status) {
                            InvoiceStatus.PAID -> "paid"
                            InvoiceStatus.PARTIAL -> "partially_paid"
                            InvoiceStatus.UNPAID -> "pending"
                        }
                    },
                    paymentMethod = if (isEdit) null else invoice.paymentMode.name.lowercase(),
                    paidAmount = if (isEdit) null else if (invoice.status == InvoiceStatus.PARTIAL) invoice.paidAmount else if (invoice.status == InvoiceStatus.PAID) invoice.grandTotal else null,
                    createInvoice = true,
                    invoiceNumber = finalInvoiceNumber,
                    invoiceDate = invoice.invoiceDate?.ifBlank { null },
                    dueDate = invoice.dueDate?.ifBlank { null },
                    orderRef = invoice.orderRef?.ifBlank { null },
                    gstin = invoice.customerGstin.trim().ifBlank { matchedCust?.gstin.orEmpty() }.takeIf { it.isNotBlank() },
                    state = effBillState,
                    taxMode = if (invoice.igst > 0.0) "igst" else "split",
                    roundOff = invoice.roundOff,
                    billingAddressId = invoice.billingAddressId?.takeIf { it > 0L },
                    billingName = invoice.billingName?.ifBlank { null } ?: invoice.customerName.ifBlank { null },
                    billingPhone = invoice.billingPhone?.ifBlank { null } ?: invoice.customerPhone.ifBlank { null },
                    billingAddress = effBillAddr,
                    billingCity = effBillCity,
                    billingState = effBillState,
                    billingPincode = effBillPin,
                    shippingAddressId = invoice.shippingAddressId?.takeIf { it > 0L },
                    shippingName = invoice.shippingName?.ifBlank { null } ?: matchedCust?.shippingName?.ifBlank { null } ?: invoice.customerName.ifBlank { null },
                    shippingPhone = invoice.shippingPhone?.ifBlank { null } ?: matchedCust?.shippingPhone?.ifBlank { null } ?: invoice.customerPhone.ifBlank { null },
                    shippingAddress = effShipAddr,
                    shippingCity = effShipCity,
                    shippingState = effShipState,
                    shippingPincode = effShipPin,
                    shippingGstin = invoice.shippingGstin?.trim()?.ifBlank { null },
                    shippingLegalName = invoice.shippingLegalName?.trim()?.ifBlank { null },
                    notes = invoice.notes?.trim()?.takeIf { it.isNotEmpty() } ?: if (isEdit) "" else null,
                    clientUuid = invoice.idempotencyKey,
                    idempotencyKey = invoice.idempotencyKey,
                    contactId = matchedCust?.serverContactId,
                    applyAvailableCredits = !isEdit && applyAvailableCredits,
                    discountType = invoice.discountType,
                    discountMode = invoice.discountMode,
                    discountValue = invoice.discountValue,
                    discountAmount = invoice.discountAmount,
                    isDiscountBeforeTax = invoice.isDiscountBeforeTax,
                    godownId = invoice.godownId,
                    voidPaymentIds = if (isEdit) emptyList() else null,
                    voiceSessionId = invoice.voiceSessionId?.takeIf { it.isNotBlank() }
                )

                if (isEdit && existingInvoice?.serverOrderId != null) {
                    val updateResp = apiService.updateOrder(existingInvoice.serverOrderId, orderRequest, businessIdOverride = company.id)
                    if (updateResp.isSuccessful) {
                        db.invoiceDao().updateSyncStatus(targetId, SyncStatus.SYNCED.name)
                    } else if (updateResp.code() in 400..499) {
                        val rawErr = try { updateResp.errorBodyText() } catch (_: Exception) { null }
                        val parsedErr = rawErr?.let { body ->
                            try { extractApiError(body, "").takeIf { it.isNotBlank() } } catch (_: Exception) { null }
                        } ?: "Invoice update rejected by server (HTTP ${updateResp.code()})"
                        // Restore previous local invoice, customer balance, and product stock since server rejected the edit
                        db.invoiceDao().updateInvoice(existingInvoice)
                        if (rollbackCustId != null && kotlin.math.abs(rollbackDeltaDue) > 0.001) {
                            db.customerDao().updateBalance(rollbackCustId!!, -rollbackDeltaDue)
                        }
                        for ((pid, origQty) in rollbackStockPrev) {
                            db.productDao().updateStock(pid, origQty)
                        }
                        return Result.failure(IllegalStateException(parsedErr))
                    } else {
                        db.invoiceDao().updateSyncStatus(targetId, SyncStatus.PENDING_SYNC.name)
                    }
                } else {
                    val resp = apiService.createOrder(orderRequest, businessIdOverride = company.id)
                    if (resp.isSuccessful) {
                        val serverOrderId = resp.body()?.id
                        if (serverOrderId != null) {
                            db.invoiceDao().updateServerOrderIdAndSyncStatus(targetId, serverOrderId, SyncStatus.SYNCED.name)
                        } else {
                            db.invoiceDao().updateSyncStatus(targetId, SyncStatus.SYNCED.name)
                        }
                    } else if (resp.code() in 400..499) {
                        val rawErr = try { resp.errorBodyText() } catch (_: Exception) { null }
                        val parsedErr = rawErr?.let { body ->
                            try { extractApiError(body, "").takeIf { it.isNotBlank() } } catch (_: Exception) { null }
                        } ?: "Invoice rejected by server (HTTP ${resp.code()})"
                        // Clean rollback so rejected orders (e.g. negative_stock_policy=block) do not orphan locally
                        db.invoiceDao().deleteInvoice(targetId)
                        if (rollbackCustId != null && kotlin.math.abs(rollbackDeltaDue) > 0.001) {
                            db.customerDao().updateBalance(rollbackCustId!!, -rollbackDeltaDue)
                        }
                        for ((pid, origQty) in rollbackStockPrev) {
                            db.productDao().updateStock(pid, origQty)
                        }
                        return Result.failure(IllegalStateException(parsedErr))
                    } else {
                        if (!isEdit && !usedOfflineSubseries) {
                            val offlineNum = allocateNextOfflineSubseriesNumber(company.id)
                            finalInvoiceNumber = offlineNum
                            db.invoiceDao().updateInvoiceNumberAndSyncStatus(targetId, offlineNum, SyncStatus.PENDING_SYNC.name, null)
                        } else {
                            db.invoiceDao().updateSyncStatus(targetId, SyncStatus.PENDING_SYNC.name)
                        }
                    }
                }
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (_: Exception) {
            try {
                if (!isEdit && !usedOfflineSubseries) {
                    val offlineNum = allocateNextOfflineSubseriesNumber(company.id)
                    finalInvoiceNumber = offlineNum
                    db.invoiceDao().updateInvoiceNumberAndSyncStatus(targetId, offlineNum, SyncStatus.PENDING_SYNC.name, null)
                } else {
                    db.invoiceDao().updateSyncStatus(targetId, SyncStatus.PENDING_SYNC.name)
                }
            } catch (_: Exception) {}
        }

        val finalEntity = db.invoiceDao().getInvoiceById(targetId)
        return Result.success(finalEntity ?: InvoiceEntity(
            id = targetId,
            companyId = company.id,
            invoiceNumber = finalInvoiceNumber,
            customerName = invoice.customerName,
            customerPhone = invoice.customerPhone,
            itemsSummary = summary,
            itemsJson = itemsJson,
            subtotal = invoice.subtotal,
            cgst = invoice.cgst,
            sgst = invoice.sgst,
            igst = invoice.igst,
            roundOff = invoice.roundOff,
            grandTotal = invoice.grandTotal,
            paidAmount = if (invoice.status.name.equals("PAID", ignoreCase = true)) invoice.grandTotal else 0.0,
            status = invoice.status.name,
            paymentMode = invoice.paymentMode.name,
            syncStatus = SyncStatus.PENDING_SYNC.name,
            idempotencyKey = invoice.idempotencyKey
        ))
    }

    suspend fun downloadBackendInvoicePdf(
        backendOrderId: Long,
        filename: String,
        template: String? = null
    ): String? {
        val api = apiService ?: return null
        val bytes = api.getOrderPdf(backendOrderId, template).bytesData ?: return null
        return pdfStorage?.writeTempPdf("invoices", filename, bytes)
    }

    suspend fun downloadBackendQuotationPdf(
        quotationId: Long,
        filename: String,
        template: String? = null
    ): String? {
        val api = apiService ?: return null
        val bytes = api.getQuotationPdf(quotationId, template).bytesData ?: return null
        return pdfStorage?.writeTempPdf("quotations", filename, bytes)
    }

    suspend fun downloadBackendShippingLabelPdf(
        backendOrderId: Long,
        filename: String
    ): String? {
        val api = apiService ?: return null
        val bytes = api.getOrderShippingLabelPdf(backendOrderId).bytesData ?: return null
        return pdfStorage?.writeTempPdf("shipping_labels", filename, bytes)
    }

    suspend fun downloadQuotationShippingLabelPdf(
        quotationId: Long,
        filename: String
    ): String? {
        val api = apiService ?: return null
        val bytes = api.getQuotationShippingLabelPdf(quotationId).bytesData ?: return null
        return pdfStorage?.writeTempPdf("shipping_labels", filename, bytes)
    }

    suspend fun fetchOrderImpact(companyId: Long, invoice: InvoiceEntity): Result<com.digitalchopda.shared.network.ApiOrderImpactResponse> {
        if (invoice.serverOrderId != null && apiService != null) {
            try {
                val res = apiService.getOrderImpact(invoice.serverOrderId)
                if (res.isSuccessful && res.body() != null) {
                    return Result.success(res.body()!!)
                }
            } catch (e: Exception) {
                platformLog("w", "BillingRepo", "getOrderImpact remote failed, falling back to local DB: ${e.message}")
            }
        }
        val localPayments = db.paymentDao().getPaymentsSync(companyId)
            .filter { p -> p.invoiceId == invoice.id || (invoice.serverOrderId != null && p.orderId == invoice.serverOrderId) }
            .map { p ->
                com.digitalchopda.shared.network.ApiOrderImpactPaymentDto(
                    paymentId = p.serverPaymentId?.takeIf { it > 0L } ?: -p.id,
                    receiptNumber = p.receiptNumber,
                    allocatedAmount = p.amount,
                    totalSettledAmount = p.amount,
                    totalPaymentAmount = p.amount,
                    paymentMode = p.paymentMode,
                    notes = p.notes
                )
            }
        val localCredits = db.creditNoteDao().getAllCreditNotesSync(companyId)
            .filter { cn ->
                cn.status.uppercase() !in setOf("VOID", "VOIDED") &&
                    (cn.orderId == invoice.id || (invoice.serverOrderId != null && cn.orderId == invoice.serverOrderId))
            }
            .map { cn ->
                com.digitalchopda.shared.network.ApiOrderImpactCreditNoteDto(
                    id = cn.serverCreditNoteId ?: cn.id,
                    creditNoteNumber = cn.creditNoteNumber,
                    amount = cn.totalAmount,
                    totalAmount = cn.totalAmount,
                    creditNoteDate = platformFormatDate(cn.createdAt, "yyyy-MM-dd"),
                    reason = cn.reason,
                    notes = cn.notes
                )
            }
        return Result.success(
            com.digitalchopda.shared.network.ApiOrderImpactResponse(
                orderId = invoice.serverOrderId ?: invoice.id,
                invoiceNumber = invoice.invoiceNumber,
                canDelete = localPayments.isEmpty() && localCredits.isEmpty(),
                hasCreditNotes = localCredits.isNotEmpty(),
                hasPayments = localPayments.isNotEmpty(),
                payments = localPayments,
                creditNotes = localCredits
            )
        )
    }

    suspend fun deleteInvoice(invoiceId: Long): Result<Boolean> {
        return try {
            val inv = db.invoiceDao().getInvoiceById(invoiceId)
            if (inv != null) {
                if (inv.serverOrderId != null && apiService != null) {
                    val res = apiService.deleteOrder(inv.serverOrderId)
                    if (!res.isSuccessful) {
                        val errBody = try { res.errorBodyText() } catch (_: Exception) { null }
                        val errMsg = try {
                            if (!errBody.isNullOrBlank()) extractApiError(errBody, "") else ""
                        } catch (_: Exception) { "" }.ifBlank {
                            "Cannot delete invoice (HTTP ${res.code()}). Please unlink payments or credit notes first."
                        }
                        return Result.failure(IllegalStateException(errMsg))
                    }
                }
                db.runInWriteTransaction {
                    // 1. Reverse customer Khata balance
                    val balanceDue = inv.grandTotal - inv.paidAmount
                    if (balanceDue > 0.001 && inv.customerPhone.isNotBlank()) {
                        val customer = db.customerDao().resolveCustomer(inv.companyId, inv.customerName, inv.customerPhone)
                        if (customer != null) {
                            db.customerDao().updateBalance(customer.id, -balanceDue)
                        }
                    }

                    // 2. Restore product inventory stock
                    if (inv.itemsJson.isNotBlank()) {
                        val parsedItems = com.digitalchopda.shared.core.document.DocumentItemParser.parseLineItems(
                            itemsJson = inv.itemsJson,
                            itemsSummary = inv.itemsSummary
                        )
                        for (item in parsedItems) {
                            if (item.quantity > 0) {
                                val prod = db.productDao().getProductByName(inv.companyId, item.title)
                                if (prod != null) {
                                    db.productDao().updateStock(prod.id, prod.stockQuantity + item.quantity.toDouble())
                                }
                            }
                        }
                    }

                    db.invoiceDao().deleteInvoice(invoiceId)
                }
            }
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getInvoiceRevisions(orderId: Long): Flow<List<OrderRevision>> {
        return db.orderRevisionDao().getRevisionsForOrder(orderId).map { list ->
            list.map { it.toDomain() }
        }
    }

    suspend fun markWhatsAppDispatched(invoiceId: Long) {
        db.invoiceDao().updateWhatsAppSent(invoiceId, currentEpochMillis())
    }

    suspend fun editInvoiceWithRevision(
        orderId: Long,
        updatedItems: List<com.digitalchopda.shared.domain.model.LineItem>,
        reason: String? = null
    ): Result<InvoiceEntity> {
        return try {
            val invoice = db.invoiceDao().getInvoiceById(orderId)
                ?: return Result.failure(IllegalArgumentException("Invoice not found"))

            val oldItemsJson = invoice.itemsJson
            val oldGrandTotal = invoice.grandTotal

            val calc = com.digitalchopda.shared.domain.usecase.CreateInvoiceUseCase().calculateTaxes(
                items = updatedItems,
                isInterState = invoice.igst > 0.0,
                autoRoundOff = invoice.roundOff != 0.0,
                discountType = invoice.discountType,
                discountMode = invoice.discountMode,
                discountValue = invoice.discountValue,
                isDiscountBeforeTax = invoice.isDiscountBeforeTax
            )
            val newSubtotal = calc.subtotal
            val newGrandTotal = calc.grandTotal
            val deltaAmount = newGrandTotal - oldGrandTotal
            val newItemsJson = com.digitalchopda.shared.core.document.DocumentItemParser.toJson(updatedItems)
            val newSummary = updatedItems.joinToString(", ") { "${it.title} (x${it.quantity})" }

            val revCount = db.orderRevisionDao().getRevisionCount(orderId)
            val revision = OrderRevisionEntity(
                companyId = invoice.companyId,
                orderId = orderId,
                revisionNumber = revCount + 1,
                revisionDate = currentEpochMillis(),
                previousTotal = oldGrandTotal,
                newTotal = newGrandTotal,
                deltaAmount = deltaAmount,
                reason = reason ?: "Order Modified",
                itemsSnapshotJson = oldItemsJson.ifBlank { "[]" },
                newItemsSnapshotJson = newItemsJson
            )
            db.orderRevisionDao().insertRevision(revision)

            // Recalculate status preserving payments
            val paidAmount = invoice.paidAmount
            val newStatus = when {
                paidAmount >= newGrandTotal && newGrandTotal > 0 -> "PAID"
                paidAmount > 0 -> "PARTIAL"
                else -> "UNPAID"
            }

            val updatedInvoice = invoice.copy(
                itemsSummary = newSummary,
                itemsJson = newItemsJson,
                subtotal = newSubtotal,
                cgst = calc.cgst,
                sgst = calc.sgst,
                igst = calc.igst,
                roundOff = calc.roundOff,
                discountAmount = calc.orderDiscountAmount,
                grandTotal = newGrandTotal,
                status = newStatus,
                syncStatus = "PENDING_SYNC"
            )
            db.invoiceDao().updateInvoice(updatedInvoice)

            val customer = db.customerDao().resolveCustomer(invoice.companyId, invoice.customerName, invoice.customerPhone)
            if (customer != null) {
                db.customerDao().updateBalance(customer.id, deltaAmount)
            }

            Result.success(updatedInvoice)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchDashboardBootstrap(period: String = "30d", refresh: Boolean = false): com.digitalchopda.shared.network.ApiDashboardBootstrapResponse? {
        val api = apiService ?: return null
        return try {
            val res = api.getDashboardBootstrap(period, refresh)
            if (res.isSuccessful) res.body() else null
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
    }

    suspend fun fetchOrdersSummary(): com.digitalchopda.shared.network.ApiOrdersSummaryResponse? {
        val api = apiService ?: return null
        return try {
            val res = api.getOrdersSummary()
            if (res.isSuccessful) res.body() else null
        } catch (_: Exception) {
            null
        }
    }

    suspend fun fetchDashboardSummary(): com.digitalchopda.shared.network.ApiDashboardSummaryResponse? {
        val api = apiService ?: return null
        return try {
            val res = api.getDashboardSummary()
            if (res.isSuccessful) res.body() else null
        } catch (_: Exception) {
            null
        }
    }

    suspend fun fetchDashboardAnalytics(period: String = "30d"): com.digitalchopda.shared.network.ApiDashboardAnalyticsResponse? {
        val api = apiService ?: return null
        return try {
            val res = api.getDashboardAnalytics(period)
            if (res.isSuccessful) res.body() else null
        } catch (_: Exception) {
            null
        }
    }

    suspend fun saveAndDispatchQuotation(
        company: Company,
        invoice: Invoice,
        docType: String = "quotation",
        proformaNumber: String? = null
    ): Result<Long> {
        val api = apiService ?: return Result.failure(IllegalStateException("No network client configured"))
        return try {
            val matchedCust = db.customerDao().resolveCustomer(company.id, invoice.customerName, invoice.customerPhone)
            val effBillAddr = invoice.billingAddress?.trim()?.ifBlank { null } ?: matchedCust?.address?.ifBlank { null }
            val effBillCity = invoice.billingCity?.trim()?.ifBlank { null } ?: matchedCust?.city?.ifBlank { null }
            val effBillState = invoice.billingState?.trim()?.ifBlank { null } ?: invoice.customerState.trim().ifBlank { matchedCust?.state.orEmpty() }.takeIf { it.isNotBlank() }
            val effBillPin = invoice.billingPincode?.trim()?.ifBlank { null } ?: matchedCust?.pincode?.ifBlank { null }
            val effShipAddr = invoice.shippingAddress?.trim()?.ifBlank { null } ?: matchedCust?.shippingAddress?.ifBlank { null } ?: effBillAddr
            val effShipCity = invoice.shippingCity?.trim()?.ifBlank { null } ?: matchedCust?.shippingCity?.ifBlank { null } ?: effBillCity
            val effShipState = invoice.shippingState?.trim()?.ifBlank { null } ?: matchedCust?.shippingState?.ifBlank { null } ?: effBillState
            val effShipPin = invoice.shippingPincode?.trim()?.ifBlank { null } ?: matchedCust?.shippingPincode?.ifBlank { null } ?: effBillPin
            val req = ApiQuotationRequest(
                contactId = matchedCust?.serverContactId,
                phone = invoice.customerPhone.ifBlank { "9999999999" },
                name = invoice.customerName.ifBlank { "Customer / Prospect" },
                city = effBillCity,
                pincode = effBillPin,
                gstin = invoice.customerGstin.trim().ifBlank { matchedCust?.gstin.orEmpty() }.takeIf { it.isNotBlank() },
                pan = matchedCust?.pan?.ifBlank { null },
                billingAddressId = invoice.billingAddressId?.takeIf { it > 0L },
                billingName = invoice.billingName?.ifBlank { null } ?: invoice.customerName.ifBlank { null },
                billingPhone = invoice.billingPhone?.ifBlank { null } ?: invoice.customerPhone.ifBlank { null },
                billingAddress = effBillAddr,
                billingCity = effBillCity,
                billingState = effBillState,
                billingPincode = effBillPin,
                billingGstin = invoice.customerGstin.trim().ifBlank { matchedCust?.gstin.orEmpty() }.takeIf { it.isNotBlank() },
                shippingAddressId = invoice.shippingAddressId?.takeIf { it > 0L },
                shippingName = invoice.shippingName?.ifBlank { null } ?: matchedCust?.shippingName?.ifBlank { null } ?: invoice.customerName.ifBlank { null },
                shippingPhone = invoice.shippingPhone?.ifBlank { null } ?: matchedCust?.shippingPhone?.ifBlank { null } ?: invoice.customerPhone.ifBlank { null },
                shippingAddress = effShipAddr,
                shippingCity = effShipCity,
                shippingState = effShipState,
                shippingPincode = effShipPin,
                shippingGstin = invoice.shippingGstin?.trim()?.ifBlank { null },
                shippingLegalName = invoice.shippingLegalName?.trim()?.ifBlank { null },
                state = effBillState,
                quotationDate = invoice.invoiceDate?.ifBlank { null },
                expiryDate = invoice.dueDate?.ifBlank { null },
                items = invoice.items.toApiQuotationItemRequests(),
                termsAndConditions = "Standard commercial terms apply. Valid for 15 days from issue date.",
                notes = invoice.notes?.trim()?.takeIf { it.isNotEmpty() } ?: "",
                docType = docType,
                quotationNumber = invoice.invoiceNumber.trim().ifBlank { null },
                proformaNumber = proformaNumber ?: if (docType == "proforma") invoice.invoiceNumber else null,
                godownId = invoice.godownId,
                discountType = invoice.discountType,
                discountMode = invoice.discountMode,
                discountValue = invoice.discountValue,
                discountAmount = invoice.discountAmount,
                isDiscountBeforeTax = invoice.isDiscountBeforeTax
            )
            val resp = api.createQuotation(req)
            if (resp.isSuccessful && resp.body() != null) {
                Result.success(resp.body()!!.id)
            } else if (resp.code() in 400..499) {
                val errMsg = com.digitalchopda.shared.network.extractApiError(resp.errorBodyText(), "Quotation rejected by server (${resp.code()})")
                Result.failure(ServerValidationException(errMsg))
            } else {
                Result.failure(Exception("Quotation creation failed: ${resp.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateAndDispatchQuotation(
        serverQuotationId: Long,
        invoice: Invoice,
        docType: String = "quotation",
        proformaNumber: String? = null
    ): Result<Long> {
        val api = apiService ?: return Result.failure(IllegalStateException("No network client configured"))
        return try {
            val matchedCust = db.customerDao().resolveCustomer(invoice.companyId, invoice.customerName, invoice.customerPhone)
            val effBillAddr = invoice.billingAddress?.trim()?.ifBlank { null } ?: matchedCust?.address?.ifBlank { null }
            val effBillCity = invoice.billingCity?.trim()?.ifBlank { null } ?: matchedCust?.city?.ifBlank { null }
            val effBillState = invoice.billingState?.trim()?.ifBlank { null } ?: invoice.customerState.trim().ifBlank { matchedCust?.state.orEmpty() }.takeIf { it.isNotBlank() }
            val effBillPin = invoice.billingPincode?.trim()?.ifBlank { null } ?: matchedCust?.pincode?.ifBlank { null }
            val effShipAddr = invoice.shippingAddress?.trim()?.ifBlank { null } ?: matchedCust?.shippingAddress?.ifBlank { null } ?: effBillAddr
            val effShipCity = invoice.shippingCity?.trim()?.ifBlank { null } ?: matchedCust?.shippingCity?.ifBlank { null } ?: effBillCity
            val effShipState = invoice.shippingState?.trim()?.ifBlank { null } ?: matchedCust?.shippingState?.ifBlank { null } ?: effBillState
            val effShipPin = invoice.shippingPincode?.trim()?.ifBlank { null } ?: matchedCust?.shippingPincode?.ifBlank { null } ?: effBillPin
            val req = ApiQuotationRequest(
                contactId = matchedCust?.serverContactId,
                phone = invoice.customerPhone.ifBlank { "9999999999" },
                name = invoice.customerName.ifBlank { "Customer / Prospect" },
                city = effBillCity,
                pincode = effBillPin,
                gstin = invoice.customerGstin.trim().ifBlank { matchedCust?.gstin.orEmpty() }.takeIf { it.isNotBlank() },
                pan = matchedCust?.pan?.ifBlank { null },
                billingAddressId = invoice.billingAddressId?.takeIf { it > 0L },
                billingName = invoice.billingName?.ifBlank { null } ?: invoice.customerName.ifBlank { null },
                billingPhone = invoice.billingPhone?.ifBlank { null } ?: invoice.customerPhone.ifBlank { null },
                billingAddress = effBillAddr,
                billingCity = effBillCity,
                billingState = effBillState,
                billingPincode = effBillPin,
                billingGstin = invoice.customerGstin.trim().ifBlank { matchedCust?.gstin.orEmpty() }.takeIf { it.isNotBlank() },
                shippingAddressId = invoice.shippingAddressId?.takeIf { it > 0L },
                shippingName = invoice.shippingName?.ifBlank { null } ?: matchedCust?.shippingName?.ifBlank { null } ?: invoice.customerName.ifBlank { null },
                shippingPhone = invoice.shippingPhone?.ifBlank { null } ?: matchedCust?.shippingPhone?.ifBlank { null } ?: invoice.customerPhone.ifBlank { null },
                shippingAddress = effShipAddr,
                shippingCity = effShipCity,
                shippingState = effShipState,
                shippingPincode = effShipPin,
                shippingGstin = invoice.shippingGstin?.trim()?.ifBlank { null },
                shippingLegalName = invoice.shippingLegalName?.trim()?.ifBlank { null },
                state = effBillState,
                quotationDate = invoice.invoiceDate?.ifBlank { null },
                expiryDate = invoice.dueDate?.ifBlank { null },
                items = invoice.items.toApiQuotationItemRequests(),
                termsAndConditions = "Standard commercial terms apply. Valid for 15 days from issue date.",
                notes = invoice.notes?.trim()?.takeIf { it.isNotEmpty() } ?: "",
                docType = docType,
                quotationNumber = invoice.invoiceNumber.trim().ifBlank { null },
                proformaNumber = proformaNumber ?: if (docType == "proforma") invoice.invoiceNumber else null,
                godownId = invoice.godownId,
                discountType = invoice.discountType,
                discountMode = invoice.discountMode,
                discountValue = invoice.discountValue,
                discountAmount = invoice.discountAmount,
                isDiscountBeforeTax = invoice.isDiscountBeforeTax
            )
            val resp = api.updateQuotation(serverQuotationId, req)
            if (resp.isSuccessful && resp.body() != null) {
                Result.success(resp.body()!!.quotation?.id ?: serverQuotationId)
            } else if (resp.code() in 400..499) {
                val errMsg = com.digitalchopda.shared.network.extractApiError(resp.errorBodyText(), "Quotation update failed: ${resp.code()}")
                Result.failure(ServerValidationException(errMsg))
            } else {
                val errMsg = com.digitalchopda.shared.network.extractApiError(resp.errorBodyText(), "Quotation update failed: ${resp.code()}")
                Result.failure(IllegalStateException(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun downloadBackendStatementPdf(
        customerId: Long,
        filename: String,
        from: String? = null,
        to: String? = null,
        periodLabel: String? = null
    ): String? {
        val api = apiService ?: return null
        val bytes = api.getCustomerStatementPdf(customerId, from, to, periodLabel).bytesData ?: return null
        return pdfStorage?.writeTempPdf("statements", filename, bytes)
    }

    suspend fun downloadBackendPaymentReceiptPdf(
        paymentId: Long,
        filename: String
    ): String? {
        val api = apiService ?: return null
        val bytes = api.getPaymentReceiptPdf(paymentId).bytesData ?: return null
        return pdfStorage?.writeTempPdf("receipts", filename, bytes)
    }

    private suspend fun buildPendingOrderRequest(
        inv: InvoiceEntity,
        notesLabel: String
    ): ApiCreateOrderRequest {
        val parsedItems = com.digitalchopda.shared.core.document.DocumentItemParser.parseLineItems(
            itemsJson = inv.itemsJson,
            itemsSummary = inv.itemsSummary,
            defaultSubtotal = inv.subtotal
        )
        val orderItems = if (parsedItems.isNotEmpty()) {
            resolveApiOrderItemRequests(db, inv.companyId, parsedItems)
        } else {
            listOf(
                ApiOrderItemRequest(
                    productName = inv.itemsSummary.ifBlank { "General Items" },
                    quantity = 1.0,
                    unitPrice = inv.subtotal,
                    gstRate = 18.0
                )
            )
        }

        // Prevent duplicate ghost payments on the backend: if linked PENDING_SYNC/SYNCING
        // payment rows already exist in Room for this invoice, subtract their total so
        // POST /api/orders only records any truly unbacked initial payment.
        val pendingLinkedPayments = db.paymentDao().getPaymentsForInvoice(inv.id)
            .firstOrNull()
            .orEmpty()
            .filter { !it.syncStatus.equals(SyncStatus.SYNCED.name, ignoreCase = true) }
        val pendingPaidTotal = pendingLinkedPayments.sumOf { it.amount }
        val unbackedPaidAmount = (inv.paidAmount - pendingPaidTotal).coerceAtLeast(0.0)
        val isFullyUnbackedPaid = unbackedPaidAmount >= (inv.grandTotal - 0.01) && inv.grandTotal > 0.0
        val isPartiallyUnbackedPaid = !isFullyUnbackedPaid && unbackedPaidAmount > 0.005
        val mappedPaymentStatus = when {
            isFullyUnbackedPaid -> "paid"
            isPartiallyUnbackedPaid -> "partially_paid"
            else -> "pending"
        }
        val paidAmt = when {
            isPartiallyUnbackedPaid -> unbackedPaidAmount
            isFullyUnbackedPaid -> inv.grandTotal
            else -> null
        }

        val matchedCust = db.customerDao().resolveCustomer(inv.companyId, inv.customerName, inv.customerPhone)
        return ApiCreateOrderRequest(
            phone = inv.customerPhone.ifBlank { "9999999999" },
            name = inv.customerName.ifBlank { "Walk-in Customer" },
            city = inv.billingCity?.ifBlank { null } ?: matchedCust?.city?.ifBlank { null },
            pincode = inv.billingPincode?.ifBlank { null } ?: matchedCust?.pincode?.ifBlank { null },
            items = orderItems,
            paymentStatus = mappedPaymentStatus,
            paymentMethod = inv.paymentMode.lowercase(),
            paidAmount = paidAmt,
            createInvoice = true,
            invoiceNumber = inv.invoiceNumber,
            invoiceDate = inv.invoiceDate?.ifBlank { null },
            dueDate = inv.dueDate?.ifBlank { null },
            orderRef = inv.orderRef?.ifBlank { null },
            gstin = matchedCust?.gstin?.takeIf { it.isNotBlank() },
            state = inv.billingState?.ifBlank { null } ?: matchedCust?.state?.takeIf { it.isNotBlank() },
            taxMode = if (inv.igst > 0.0) "igst" else "split",
            roundOff = inv.roundOff,
            billingAddressId = inv.billingAddressId,
            billingName = inv.billingName?.ifBlank { null } ?: inv.customerName.ifBlank { null },
            billingPhone = inv.billingPhone?.ifBlank { null } ?: inv.customerPhone.ifBlank { null },
            billingAddress = inv.billingAddress?.ifBlank { null } ?: matchedCust?.address?.ifBlank { null },
            billingCity = inv.billingCity?.ifBlank { null } ?: matchedCust?.city?.ifBlank { null },
            billingState = inv.billingState?.ifBlank { null } ?: matchedCust?.state?.ifBlank { null },
            billingPincode = inv.billingPincode?.ifBlank { null } ?: matchedCust?.pincode?.ifBlank { null },
            shippingAddressId = inv.shippingAddressId,
            shippingName = inv.shippingName?.ifBlank { null } ?: matchedCust?.shippingName?.ifBlank { null } ?: inv.customerName.ifBlank { null },
            shippingPhone = inv.shippingPhone?.ifBlank { null } ?: matchedCust?.shippingPhone?.ifBlank { null } ?: inv.customerPhone.ifBlank { null },
            shippingAddress = inv.shippingAddress?.ifBlank { null } ?: matchedCust?.shippingAddress?.ifBlank { null } ?: inv.billingAddress?.ifBlank { null } ?: matchedCust?.address?.ifBlank { null },
            shippingCity = inv.shippingCity?.ifBlank { null } ?: matchedCust?.shippingCity?.ifBlank { null } ?: inv.billingCity?.ifBlank { null },
            shippingState = inv.shippingState?.ifBlank { null } ?: matchedCust?.shippingState?.ifBlank { null } ?: inv.billingState?.ifBlank { null },
            shippingPincode = inv.shippingPincode?.ifBlank { null } ?: matchedCust?.shippingPincode?.ifBlank { null } ?: inv.billingPincode?.ifBlank { null },
            notes = notesLabel,
            contactId = matchedCust?.serverContactId,
            clientReferenceId = inv.clientReferenceId,
            clientUuid = inv.idempotencyKey,
            idempotencyKey = inv.idempotencyKey,
            discountType = inv.discountType,
            discountMode = inv.discountMode,
            discountValue = inv.discountValue,
            discountAmount = inv.discountAmount,
            isDiscountBeforeTax = inv.isDiscountBeforeTax,
            godownId = inv.godownId,
            invoiceTemplate = inv.invoiceTemplate.ifBlank { "spreadsheet" }
        )
    }

    suspend fun syncPendingInvoices(): Int {
        val api = apiService ?: return 0
        val pending = db.invoiceDao().getPendingSyncInvoices()
        var syncedCount = 0
        var transientFailures = 0
        var lastTransientError: String? = null

        for (inv in pending) {
            if (inv.serverOrderId != null && inv.serverOrderId > 0L) {
                db.invoiceDao().updateSyncStatusAndError(inv.id, SyncStatus.SYNCED.name, null)
                continue
            }
            try {
                val orderRequest = buildPendingOrderRequest(inv, "Synced from Mobile Outbox")
                val res = api.createOrder(orderRequest, businessIdOverride = inv.companyId)
                if (res.isSuccessful) {
                    val serverId = res.body()?.id ?: 0L
                    if (serverId > 0L) {
                        db.invoiceDao().updateServerOrderIdAndSyncStatus(inv.id, serverId, SyncStatus.SYNCED.name)
                    } else {
                        db.invoiceDao().updateSyncStatusAndError(inv.id, SyncStatus.SYNCED.name, null)
                    }
                    syncedCount++
                } else if (res.code() in 400..499 && res.code() != 401 && res.code() != 408 && res.code() != 429) {
                    val errMsg = extractApiError(res.errorBodyText(), "Rejected by server (HTTP ${res.code()})")
                    platformLog("e", "BillingRepo", "Permanent rejection syncing ${inv.invoiceNumber} (HTTP ${res.code()}): $errMsg")
                    db.invoiceDao().incrementSyncAttempts(inv.id)
                    db.invoiceDao().updateSyncStatusAndError(inv.id, SyncStatus.FAILED.name, errMsg)
                } else {
                    val errMsg = extractApiError(res.errorBodyText(), "HTTP ${res.code()}")
                    platformLog("w", "BillingRepo", "Transient sync failure for ${inv.invoiceNumber} (code=${res.code()}): $errMsg")
                    db.invoiceDao().incrementSyncAttempts(inv.id)
                    db.invoiceDao().updateSyncStatusAndError(inv.id, SyncStatus.PENDING_SYNC.name, errMsg)
                    transientFailures++
                    lastTransientError = errMsg
                }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                platformLog("w", "BillingRepo", "Transient exception syncing ${inv.invoiceNumber}: ${e.message}")
                try {
                    db.invoiceDao().incrementSyncAttempts(inv.id)
                    db.invoiceDao().updateSyncStatusAndError(inv.id, SyncStatus.PENDING_SYNC.name, e.message)
                } catch (_: Exception) {}
                transientFailures++
                lastTransientError = e.message
            }
        }
        if (transientFailures > 0) {
            throw IllegalStateException("Pending invoice sync deferred ($transientFailures failed: ${lastTransientError ?: "network unavailable"})")
        }
        return syncedCount
    }

    suspend fun syncInvoiceById(localId: Long): Result<InvoiceEntity> {
        val api = apiService ?: return Result.failure(IllegalStateException("No network client configured"))
        val inv = db.invoiceDao().getInvoiceById(localId)
            ?: return Result.failure(IllegalArgumentException("Invoice with ID $localId not found"))
        if (inv.serverOrderId != null && inv.serverOrderId > 0L) {
            return Result.success(inv)
        }
        return try {
            val orderRequest = buildPendingOrderRequest(inv, "Synced on demand")
            val res = api.createOrder(orderRequest, businessIdOverride = inv.companyId)
            if (res.isSuccessful && res.body() != null) {
                val serverId = res.body()!!.id
                db.invoiceDao().updateServerOrderIdAndSyncStatus(inv.id, serverId, SyncStatus.SYNCED.name)
                Result.success(inv.copy(serverOrderId = serverId, syncStatus = SyncStatus.SYNCED.name, syncError = null))
            } else {
                val errMsg = extractApiError(res.errorBodyText(), "Server returned ${res.code()}")
                if (res.code() in 400..499 && res.code() != 401 && res.code() != 408 && res.code() != 429) {
                    db.invoiceDao().updateSyncStatusAndError(inv.id, SyncStatus.FAILED.name, errMsg)
                } else {
                    db.invoiceDao().updateSyncStatusAndError(inv.id, SyncStatus.PENDING_SYNC.name, errMsg)
                }
                Result.failure(Exception(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun syncPendingPayments(): Int {
        val api = apiService ?: return 0
        val pending = db.paymentDao().getPendingSyncPayments()
        var syncedCount = 0
        var transientFailures = 0
        var lastTransientError: String? = null
        for (pmt in pending) {
            try {
                var resolvedOrderId: Long? = pmt.orderId
                if (resolvedOrderId == null && (pmt.invoiceId != null || pmt.invoiceNumber.isNotBlank())) {
                    val linkedInv = pmt.invoiceId?.let { db.invoiceDao().getInvoiceById(it) }
                        ?: pmt.invoiceNumber.takeIf { it.isNotBlank() }?.let { db.invoiceDao().getInvoiceByNumber(pmt.companyId, it) }
                    if (linkedInv != null && (linkedInv.serverOrderId == null || linkedInv.serverOrderId <= 0L)) {
                        platformLog("w", "BillingRepo", "Deferring payment ${pmt.id}: linked invoice ${linkedInv.invoiceNumber} has no serverOrderId yet (syncStatus=${linkedInv.syncStatus})")
                        transientFailures++
                        lastTransientError = "Linked invoice pending sync"
                        continue
                    }
                    resolvedOrderId = linkedInv?.serverOrderId
                }

                val resolvedContact = if (pmt.customerId != null && pmt.customerId > 0L) {
                    db.customerDao().getCustomerByIdOrServerId(pmt.customerId)
                } else null
                    ?: if (pmt.customerPhone.isNotBlank()) {
                        db.customerDao().resolveCustomer(pmt.companyId, pmt.customerName, pmt.customerPhone)
                    } else null

                val resolvedPhone = pmt.customerPhone.ifBlank { resolvedContact?.phone ?: "" }
                val resolvedContactId = pmt.serverContactId ?: resolvedContact?.serverContactId
                if (resolvedContactId == null && resolvedContact != null) {
                    platformLog("w", "BillingRepo", "Deferring payment ${pmt.id}: linked contact ${resolvedContact.name} not yet synced")
                    transientFailures++
                    lastTransientError = "Linked party pending sync"
                    continue
                }

                val isDebit = !pmt.isJama // true = You Got (Credit), false = You Gave (Debit)
                if (isDebit) {
                    if (resolvedContactId == null && resolvedPhone.isBlank() && pmt.customerName.isBlank()) {
                        platformLog("e", "BillingRepo", "Permanent rejection for payment ${pmt.id}: missing party details")
                        db.paymentDao().updateSyncStatus(pmt.id, "FAILED")
                        continue
                    }
                    var resolvedPurchaseId: Long? = pmt.purchaseId?.takeIf { it > 0L }
                    if (resolvedPurchaseId != null) {
                        val localPur = db.purchaseDao().getPurchaseById(resolvedPurchaseId)
                        if (localPur != null) {
                            if (localPur.serverPurchaseId == null && localPur.syncStatus == "PENDING_SYNC") {
                                platformLog("w", "BillingRepo", "Deferring payment ${pmt.id}: linked purchase ${localPur.purchaseNumber} not yet synced")
                                transientFailures++
                                lastTransientError = "Linked purchase pending sync"
                                continue
                            }
                            resolvedPurchaseId = localPur.serverPurchaseId
                        }
                    }
                    val savedPurchaseAllocations: List<ApiPurchaseAllocationItemDto>? =
                        pmt.allocationsJson?.takeIf { it.isNotBlank() }?.let { raw ->
                            runCatching {
                                com.digitalchopda.shared.network.ChopdaHttpClient.jsonConfig.decodeFromString(
                                    kotlinx.serialization.builtins.ListSerializer(
                                        ApiPurchaseAllocationItemDto.serializer()
                                    ),
                                    raw
                                )
                            }.getOrNull()
                        }
                    val payoutReq = ApiPaymentOutRequest(
                        contactId = resolvedContactId,
                        phone = resolvedPhone.ifBlank { null },
                        name = pmt.customerName.ifBlank { resolvedContact?.name },
                        amount = pmt.amount,
                        paymentMode = normalizeServerPaymentMode(pmt.paymentMode),
                        purchaseId = resolvedPurchaseId,
                        treasuryAccountId = pmt.treasuryAccountId,
                        referenceNo = pmt.referenceNo?.takeIf { it.isNotBlank() },
                        notes = pmt.notes.ifBlank { "Mobile Payment Out" },
                        paidAt = pmt.paidAtEpochMs?.let { com.digitalchopda.shared.platformFormatDate(it, "yyyy-MM-dd") },
                        clientReferenceId = pmt.clientReferenceId,
                        allocations = savedPurchaseAllocations?.takeIf { it.isNotEmpty() }
                            ?: resolvedPurchaseId?.let { pid ->
                                listOf(ApiPurchaseAllocationItemDto(purchaseId = pid, amount = pmt.amount, notes = pmt.notes.ifBlank { null }))
                            }
                    )
                    val res = api.createPaymentOut(payoutReq, businessIdOverride = pmt.companyId)
                    if (res.isSuccessful) {
                        val body = res.body()
                        val serverId = body?.id ?: 0L
                        val voucherNo = body?.voucherNumber ?: body?.receiptNumber ?: pmt.receiptNumber
                        db.paymentDao().markSynced(
                            id = pmt.id,
                            serverId = serverId,
                            receiptNumber = voucherNo,
                            syncStatus = "SYNCED"
                        )
                        syncedCount++
                    } else if (res.code() in 400..499 && res.code() !in listOf(401, 408, 429)) {
                        val errMsg = extractApiError(res.errorBodyText(), "Rejected by server (HTTP ${res.code()})")
                        platformLog("e", "BillingRepo", "Permanent rejection syncing payment out ${pmt.id} (HTTP ${res.code()}): $errMsg")
                        db.paymentDao().updateSyncStatus(pmt.id, "FAILED")
                    } else {
                        val errMsg = extractApiError(res.errorBodyText(), "HTTP ${res.code()}")
                        platformLog("w", "BillingRepo", "Transient sync failure for payment out ${pmt.id} (code=${res.code()}): $errMsg")
                        transientFailures++
                        lastTransientError = errMsg
                    }
                } else {
                    val savedAllocations: List<com.digitalchopda.shared.network.ApiPaymentAllocationItemDto>? =
                        pmt.allocationsJson?.takeIf { it.isNotBlank() }?.let { raw ->
                            runCatching {
                                com.digitalchopda.shared.network.ChopdaHttpClient.jsonConfig.decodeFromString(
                                    kotlinx.serialization.builtins.ListSerializer(
                                        com.digitalchopda.shared.network.ApiPaymentAllocationItemDto.serializer()
                                    ),
                                    raw
                                )
                            }.getOrNull()
                        }

                    // If multi-bill split references any local invoice not yet synced, defer until it gets a serverOrderId
                    var pendingLinkedBill = false
                    val resolvedAllocations = savedAllocations?.let { list ->
                        val mapped = mutableListOf<com.digitalchopda.shared.network.ApiPaymentAllocationItemDto>()
                        for (item in list) {
                            val srvOrder = if (item.orderId > 0L) {
                                val byServer = db.invoiceDao().getInvoiceByServerOrderId(item.orderId)
                                val byLocal = if (byServer == null) db.invoiceDao().getInvoiceById(item.orderId) else null
                                when {
                                    byServer != null -> byServer.serverOrderId ?: item.orderId
                                    byLocal != null -> {
                                        if (byLocal.serverOrderId == null && byLocal.syncStatus in listOf("PENDING_SYNC", "SYNCING")) {
                                            pendingLinkedBill = true
                                            null
                                        } else byLocal.serverOrderId
                                    }
                                    else -> item.orderId
                                }
                            } else null
                            if (srvOrder != null && srvOrder > 0L) {
                                mapped.add(item.copy(orderId = srvOrder))
                            }
                        }
                        mapped
                    }
                    if (pendingLinkedBill) {
                        platformLog("w", "BillingRepo", "Deferring split payment ${pmt.id}: one or more linked invoices pending sync")
                        transientFailures++
                        lastTransientError = "Linked invoice pending sync"
                        continue
                    }

                    val effectiveOrderId = if (resolvedAllocations != null && resolvedAllocations.size > 1) {
                        null // Unambiguously route backend to Branch 1 (split_settlement)
                    } else if (resolvedAllocations != null && resolvedAllocations.isEmpty()) {
                        null // Pure general advance
                    } else {
                        resolvedOrderId
                    }

                    val req = ApiPaymentInRequest(
                        contactId = resolvedContactId,
                        phone = resolvedPhone.ifBlank { null },
                        name = pmt.customerName.ifBlank { resolvedContact?.name },
                        amount = pmt.amount,
                        paymentMode = normalizeServerPaymentMode(pmt.paymentMode),
                        orderId = effectiveOrderId,
                        notes = pmt.notes.ifBlank { "Mobile Payment In" },
                        paidAt = pmt.paidAtEpochMs?.let { platformFormatDate(it, "yyyy-MM-dd") },
                        referenceNo = pmt.referenceNo?.takeIf { it.isNotBlank() },
                        tdsAmount = pmt.tdsAmount.takeIf { it > 0.0 },
                        receiptNumber = pmt.receiptNumber.takeIf { it.isNotBlank() && !it.startsWith("REC-") },
                        treasuryAccountId = pmt.treasuryAccountId,
                        clientReferenceId = pmt.clientReferenceId,
                        allocations = resolvedAllocations
                    )
                    val res = api.createPaymentIn(req, businessIdOverride = pmt.companyId)
                    if (res.isSuccessful) {
                        val body = res.body()
                        val serverId = body?.id ?: 0L
                        val receiptNo = body?.receiptNumber ?: pmt.receiptNumber
                        db.paymentDao().markSynced(
                            id = pmt.id,
                            serverId = serverId,
                            receiptNumber = receiptNo,
                            syncStatus = "SYNCED"
                        )
                        syncedCount++
                    } else if (res.code() in 400..499 && res.code() !in listOf(401, 408, 429)) {
                        val errMsg = extractApiError(res.errorBodyText(), "Rejected by server (HTTP ${res.code()})")
                        platformLog("e", "BillingRepo", "Permanent rejection syncing payment in ${pmt.id} (HTTP ${res.code()}): $errMsg")
                        db.paymentDao().updateSyncStatus(pmt.id, "FAILED")
                    } else {
                        val errMsg = extractApiError(res.errorBodyText(), "HTTP ${res.code()}")
                        platformLog("w", "BillingRepo", "Transient sync failure for payment in ${pmt.id} (code=${res.code()}): $errMsg")
                        transientFailures++
                        lastTransientError = errMsg
                    }
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                platformLog("w", "BillingRepo", "Transient error syncing payment ${pmt.id}: ${e.message}")
                transientFailures++
                lastTransientError = e.message
            }
        }
        if (transientFailures > 0) {
            throw IllegalStateException("Pending payment sync deferred ($transientFailures failed: ${lastTransientError ?: "network unavailable"})")
        }
        return syncedCount
    }

    suspend fun getRecentInvoices(companyId: Long, limit: Int = 10): List<InvoiceEntity> {
        return db.invoiceDao().getRecentInvoices(companyId, limit)
    }

    fun getPaymentsForCompany(companyId: Long): Flow<List<PaymentEntity>> {
        return db.paymentDao().getPaymentsForCompany(companyId)
    }

    fun getRecentPaymentsForCompany(companyId: Long, limit: Int = 250): Flow<List<PaymentEntity>> {
        return db.paymentDao().getRecentPaymentsForCompany(companyId, limit)
    }

    suspend fun getPaymentById(paymentId: Long): PaymentEntity? {
        return db.paymentDao().getPaymentById(paymentId)
    }

    suspend fun getPaymentByServerId(serverPaymentId: Long): PaymentEntity? {
        return db.paymentDao().getPaymentByServerId(serverPaymentId)
    }

    suspend fun fetchPaymentDetail(serverPaymentId: Long): Result<com.digitalchopda.shared.network.ApiPaymentDetailResponse> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline mode"))
        return try {
            val res = api.getPaymentDetail(serverPaymentId)
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException("Failed to load payment details (${res.code()})"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchPaymentImpact(serverPaymentId: Long): Result<com.digitalchopda.shared.network.ApiPaymentImpactResponse> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline mode"))
        return try {
            val res = api.getPaymentImpact(serverPaymentId)
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException("Failed to analyze payment impact (${res.code()})"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchOrderEInvoiceQr(serverOrderId: Long): Result<com.digitalchopda.shared.network.ApiEInvoiceQrResponse> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline mode"))
        return try {
            val res = api.getOrderEInvoiceQr(serverOrderId)
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else {
                val errMsg = extractApiError(res.errorBodyText(), "E-Invoice QR unavailable (${res.code()})")
                Result.failure(IllegalStateException(errMsg))
            }
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun resolvePayment(paymentId: Long, preferServerId: Boolean = false): PaymentEntity? {
        if (paymentId <= 0L) return null
        return if (preferServerId) {
            db.paymentDao().getPaymentByServerId(paymentId) ?: db.paymentDao().getPaymentById(paymentId)
        } else {
            db.paymentDao().getPaymentById(paymentId) ?: db.paymentDao().getPaymentByServerId(paymentId)
        }
    }

    suspend fun voidOrUnlinkPaymentByTarget(
        localPaymentId: Long? = null,
        serverPaymentId: Long? = null,
        keepInLedger: Boolean,
        reason: String = "Voided by user",
        orderId: Long? = null,
        purchaseId: Long? = null,
        companyIdHint: Long? = null
    ): Result<Unit> {
        return try {
            val validLocalId = localPaymentId?.takeIf { it > 0L }
            val validServerId = serverPaymentId?.takeIf { it > 0L }

            val p = when {
                validLocalId != null -> db.paymentDao().getPaymentById(validLocalId)
                    ?: validServerId?.let { db.paymentDao().getPaymentByServerId(it) }
                validServerId != null -> db.paymentDao().getPaymentByServerId(validServerId)
                else -> null
            }

            val targetServerId = validServerId ?: p?.serverPaymentId?.takeIf { it > 0L }
            if (p == null && targetServerId == null) {
                return Result.failure(IllegalArgumentException("Payment not found"))
            }

            if (targetServerId != null) {
                val api = apiService
                    ?: return Result.failure(IllegalStateException("Connect to the internet to update this payment."))
                val payload = mutableMapOf<String, Any>(
                    "keep_in_ledger" to keepInLedger,
                    "reason" to reason.ifBlank {
                        if (keepInLedger) "Settled in ledger as advance" else "Deleted by user"
                    }
                )
                if (orderId != null) {
                    payload["order_id"] = orderId
                }
                if (purchaseId != null) {
                    payload["purchase_id"] = purchaseId
                }
                val res = api.deletePayment(targetServerId, payload.toJsonElementMap())
                if (!res.isSuccessful) {
                    val errBody = try { res.errorBodyText() } catch (_: Exception) { null }
                    val errMsg = try {
                        if (!errBody.isNullOrBlank()) extractApiError(errBody, "") else ""
                    } catch (_: Exception) { "" }.ifBlank {
                        "Failed to update payment (HTTP ${res.code()})"
                    }
                    return Result.failure(IllegalStateException(errMsg))
                }
            }

            if (p != null) {
                db.runInWriteTransaction {
                    val inv = p.invoiceId?.let { db.invoiceDao().getInvoiceById(it) }
                        ?: p.orderId?.takeIf { it > 0L }?.let { db.invoiceDao().getInvoiceByServerOrderId(it) }
                    val matchesScopedOrder = orderId == null ||
                        inv?.serverOrderId == orderId ||
                        inv?.id == orderId
                    if (inv != null && matchesScopedOrder) {
                        val newPaid = (inv.paidAmount - p.amount).coerceAtLeast(0.0)
                        val newStatus = when {
                            inv.grandTotal > 0.01 && newPaid >= inv.grandTotal - 0.01 -> "PAID"
                            newPaid <= 0.001 -> "UNPAID"
                            else -> "PARTIAL"
                        }
                        db.invoiceDao().updatePaidAmountAndStatus(inv.id, newPaid, newStatus)
                    }

                    val targetPurId = purchaseId ?: p.purchaseId
                    if (targetPurId != null && targetPurId > 0L) {
                        val pur = db.purchaseDao().getPurchaseByServerId(targetPurId)
                            ?: db.purchaseDao().getPurchaseById(targetPurId)
                        if (pur != null) {
                            val newPaid = (pur.paidAmount - p.amount).coerceAtLeast(0.0)
                            val newStatus = when {
                                pur.grandTotal <= 0.01 || newPaid >= pur.grandTotal - 0.01 -> "paid"
                                newPaid > 0.01 -> "partially_paid"
                                else -> "unpaid"
                            }
                            db.purchaseDao().updatePurchase(pur.copy(paidAmount = newPaid, paymentStatus = newStatus))
                        }
                    }

                    if (keepInLedger) {
                        val clearDocLinks = (orderId == null && purchaseId == null) ||
                            (orderId != null && (p.orderId == orderId || p.invoiceId == orderId || inv?.serverOrderId == orderId)) ||
                            (purchaseId != null && p.purchaseId == purchaseId)
                        if (clearDocLinks) {
                            db.paymentDao().insertPayment(
                                p.copy(
                                    invoiceId = null,
                                    orderId = null,
                                    purchaseId = if (purchaseId != null || orderId == null) null else p.purchaseId,
                                    invoiceNumber = "",
                                    isSettlement = false
                                )
                            )
                        } else {
                            db.paymentDao().insertPayment(p.copy(isSettlement = false))
                        }
                    } else {
                        if (p.customerId != null) {
                            val cust = db.customerDao().getCustomerById(p.customerId)
                            if (cust != null) {
                                val reverseDelta = if (p.isJama) p.amount else -p.amount
                                db.customerDao().updateBalance(cust.id, reverseDelta)
                            } else if (!p.isJama) {
                                val supp = db.supplierDao().getSupplierById(p.customerId)
                                if (supp != null) {
                                    db.supplierDao().updateBalance(supp.id, p.amount)
                                }
                            }
                        }
                        db.paymentDao().deletePayment(p.id)
                    }
                }
            }

            val api = apiService
            if (targetServerId != null && api != null) {
                val syncCompanyId = p?.companyId ?: companyIdHint ?: 1L
                runCatching {
                    // Targeted payment + invoice sync after voiding/deleting instead of redundant full fastSyncGet()
                    val linkedInv = p?.invoiceId?.let { db.invoiceDao().getInvoiceById(it) }
                    if (linkedInv?.serverOrderId != null) {
                        refreshInvoiceFromServer(linkedInv.id, linkedInv.serverOrderId)
                    }
                    syncPaymentsFromFastSync(syncCompanyId)
                }
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun voidOrUnlinkPayment(
        paymentId: Long,
        keepInLedger: Boolean,
        reason: String = "Voided by user",
        orderId: Long? = null,
        purchaseId: Long? = null,
        preferServerId: Boolean = false
    ): Result<Unit> {
        return voidOrUnlinkPaymentByTarget(
            localPaymentId = if (preferServerId) null else paymentId,
            serverPaymentId = if (preferServerId) paymentId else null,
            keepInLedger = keepInLedger,
            reason = reason,
            orderId = orderId,
            purchaseId = purchaseId
        )
    }

    suspend fun voidPayment(paymentId: Long, reason: String = "Voided by user"): Result<Unit> {
        return voidOrUnlinkPayment(paymentId = paymentId, keepInLedger = false, reason = reason)
    }

    suspend fun fetchStorefrontOrders(
        status: String? = null,
        q: String? = null,
        limit: Int? = null,
        offset: Int? = null
    ): Result<com.digitalchopda.shared.network.ApiStorefrontOrdersResponse> {
        return withContext(Dispatchers.Default) {
            try {
                val api = apiService ?: return@withContext Result.failure(IllegalStateException("Network unavailable"))
                val res = api.getStorefrontOrders(status = status, q = q, limit = limit, offset = offset)
                if (res.isSuccessful && res.body() != null) {
                    val body = res.body()!!
                    val headerHasMore = res.header("X-Has-More")?.equals("true", ignoreCase = true)
                    val headerTotal = res.header("X-Total-Count")?.toIntOrNull()
                    Result.success(
                        body.copy(
                            hasMore = headerHasMore ?: body.hasMore,
                            filteredCount = body.filteredCount ?: headerTotal
                        )
                    )
                } else {
                    Result.failure(Exception("Failed to load storefront orders (${res.code()})"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun fetchStorefrontOrderDetail(orderId: Long): Result<com.digitalchopda.shared.network.ApiStorefrontOrderDto> {
        return withContext(Dispatchers.Default) {
            try {
                val api = apiService ?: return@withContext Result.failure(IllegalStateException("Network unavailable"))
                val res = api.getStorefrontOrder(orderId)
                if (res.isSuccessful && res.body() != null) {
                    Result.success(res.body()!!)
                } else {
                    Result.failure(Exception("Failed to load order detail (${res.code()})"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun updateStorefrontOrderStatus(orderId: Long, status: String): Result<com.digitalchopda.shared.network.ApiStorefrontOrderDto> {
        return withContext(Dispatchers.Default) {
            try {
                val api = apiService ?: return@withContext Result.failure(IllegalStateException("Network unavailable"))
                val res = api.updateStorefrontOrderStatus(orderId, com.digitalchopda.shared.network.ApiUpdateStorefrontStatusRequest(status))
                if (res.isSuccessful && res.body() != null) {
                    Result.success(res.body()!!)
                } else {
                    val errText = res.errorBodyText().orEmpty()
                    val msg = Regex("\"error\"\\s*:\\s*\"([^\"]+)\"").find(errText)?.groupValues?.getOrNull(1)
                        ?: "Failed to update status (${res.code()})"
                    Result.failure(Exception(msg))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun markStorefrontOrderConverted(storefrontOrderId: Long, serverOrderId: Long): Result<com.digitalchopda.shared.network.ApiStorefrontOrderDto> {
        return withContext(Dispatchers.Default) {
            try {
                val api = apiService ?: return@withContext Result.failure(IllegalStateException("Network unavailable"))
                val res = api.updateStorefrontOrderStatus(
                    storefrontOrderId,
                    com.digitalchopda.shared.network.ApiUpdateStorefrontStatusRequest(
                        status = "confirmed",
                        convertedOrderId = serverOrderId
                    )
                )
                if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
                else Result.failure(Exception("Failed to link storefront order (${res.code()})"))
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun convertStorefrontOrderToInvoice(orderId: Long, companyId: Long): Result<Long> {
        return withContext(Dispatchers.Default) {
            try {
                val api = apiService ?: return@withContext Result.failure(IllegalStateException("Network unavailable"))
                val res = api.convertStorefrontOrderToInvoice(orderId)
                if (!res.isSuccessful || res.body() == null) {
                    val errText = res.errorBodyText().orEmpty()
                    val msg = Regex("\"error\"\\s*:\\s*\"([^\"]+)\"").find(errText)?.groupValues?.getOrNull(1)
                        ?: "Failed to convert order (${res.code()})"
                    return@withContext Result.failure(Exception(msg))
                }
                val body = res.body()!!
                val serverOrderId = body.order?.id ?: body.storefrontOrder?.convertedOrderId ?: 0L
                runCatching { syncInvoicesWithServer(companyId) }
                val localInvoice = if (serverOrderId > 0L) db.invoiceDao().getInvoiceByServerOrderId(serverOrderId) else null
                Result.success(localInvoice?.id ?: serverOrderId)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun fetchEwayBillHub(): Result<com.digitalchopda.shared.network.ApiEwayHubResponse> {
        return withContext(Dispatchers.Default) {
            try {
                val api = apiService ?: return@withContext Result.failure(IllegalStateException("Network unavailable"))
                val res = api.getEwayBillHub()
                if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
                else Result.failure(Exception("Failed to load E-Way hub (${res.code()})"))
            } catch (e: Exception) { Result.failure(e) }
        }
    }

    suspend fun generateEwayBill(
        localInvoiceId: Long,
        req: com.digitalchopda.shared.network.ApiEwayBillGenerateRequest
    ): Result<com.digitalchopda.shared.network.ApiEwayBillResponse> {
        return withContext(Dispatchers.Default) {
            try {
                val api = apiService ?: return@withContext Result.failure(IllegalStateException("Network unavailable"))
                val inv = db.invoiceDao().getInvoiceById(localInvoiceId)
                val serverId = inv?.serverOrderId ?: localInvoiceId
                val res = api.generateEwayBill(serverId, req)
                if (res.isSuccessful && res.body() != null) {
                    val body = res.body()!!
                    if (inv != null && !body.ewayBillNo.isNullOrBlank()) {
                        db.invoiceDao().updateInvoice(inv.copy(ewayBillNo = body.ewayBillNo))
                    }
                    Result.success(body)
                } else {
                    val err = Regex("\"error\"\\s*:\\s*\"([^\"]+)\"").find(res.errorBodyText().orEmpty())?.groupValues?.getOrNull(1)
                    Result.failure(Exception(err ?: "E-Way Bill generation failed (${res.code()})"))
                }
            } catch (e: Exception) { Result.failure(e) }
        }
    }

    suspend fun updateEwayVehicle(localInvoiceId: Long, vehicleNo: String): Result<com.digitalchopda.shared.network.ApiEwayBillResponse> {
        return withContext(Dispatchers.Default) {
            try {
                val api = apiService ?: return@withContext Result.failure(IllegalStateException("Network unavailable"))
                val inv = db.invoiceDao().getInvoiceById(localInvoiceId)
                val serverId = inv?.serverOrderId ?: localInvoiceId
                val res = api.updateEwayVehicle(serverId, com.digitalchopda.shared.network.ApiEwayBillUpdateVehicleRequest(vehicleNo = vehicleNo.trim()))
                if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
                else Result.failure(Exception(extractApiError(res.errorBodyText(), "Vehicle update failed (${res.code()})")))
            } catch (e: Exception) { Result.failure(e) }
        }
    }

    suspend fun cancelEwayBill(localInvoiceId: Long, reason: String = "Order Cancelled / Data Entry Correction"): Result<com.digitalchopda.shared.network.ApiEwayBillResponse> {
        return withContext(Dispatchers.Default) {
            try {
                val api = apiService ?: return@withContext Result.failure(IllegalStateException("Network unavailable"))
                val inv = db.invoiceDao().getInvoiceById(localInvoiceId)
                val serverId = inv?.serverOrderId ?: localInvoiceId
                val res = api.cancelEwayBill(
                    serverId,
                    com.digitalchopda.shared.network.ApiEwayBillCancelRequest(
                        cancelReason = reason.trim().ifBlank { "Order Cancelled / Data Entry Correction" }
                    )
                )
                if (res.isSuccessful && res.body() != null) {
                    if (inv != null) {
                        db.invoiceDao().updateInvoice(inv.copy(ewayBillNo = null))
                    }
                    Result.success(res.body()!!)
                } else {
                    Result.failure(Exception(extractApiError(res.errorBodyText(), "Cancel E-Way Bill failed (${res.code()})")))
                }
            } catch (e: Exception) { Result.failure(e) }
        }
    }

    suspend fun downloadEwaySlipPdf(localInvoiceId: Long): Result<String> {
        return withContext(Dispatchers.Default) {
            try {
                val api = apiService ?: return@withContext Result.failure(IllegalStateException("Network unavailable"))
                val inv = db.invoiceDao().getInvoiceById(localInvoiceId)
                val serverId = inv?.serverOrderId ?: localInvoiceId
                val res = api.downloadEwayBillSlipPdf(serverId)
                val bytes = res.bytesData ?: return@withContext Result.failure(Exception("Failed to download EWB slip (${res.code()})"))
                val path = pdfStorage?.writeTempPdf("eway", "EWayBill_${serverId}_${currentEpochMillis()}.pdf", bytes)
                    ?: return@withContext Result.failure(IllegalStateException("PDF storage unavailable"))
                Result.success(path)
            } catch (e: Exception) { Result.failure(e) }
        }
    }
}

class InventoryRepository(
    private val db: ChopdaDatabase,
    private val apiService: ChopdaApiService? = null
) {
    fun getItemsForCompany(companyId: Long): Flow<List<InventoryItem>> {
        return db.itemDao().getItemsForCompany(companyId).map { list ->
            list.map { it.toDomain() }
        }
    }

    fun getLowStockItems(companyId: Long): Flow<List<InventoryItem>> {
        return db.itemDao().getLowStockItems(companyId).map { list ->
            list.map { it.toDomain() }
        }
    }

    suspend fun adjustQuantity(itemId: Long, delta: Int) {
        val item = db.itemDao().getItemById(itemId) ?: return
        val newQty = (item.quantity + delta).coerceAtLeast(0)
        val newVer = item.version + 1
        val now = currentEpochMillis()

        db.itemDao().updateStockQuantityAndVersion(itemId, newQty, newVer, now)
    }

    suspend fun addItem(item: InventoryItem): Long {
        val entity = ItemEntity(
            companyId = item.companyId,
            sku = item.sku,
            barcode = item.barcode,
            itemName = item.itemName,
            packSize = item.packSize,
            quantity = item.quantity,
            sellingPrice = item.sellingPrice,
            costPrice = item.costPrice,
            gstRatePercent = item.gstRatePercent,
            minStockThreshold = item.minStockThreshold,
            version = 1
        )
        return db.itemDao().insertItem(entity)
    }

    suspend fun syncProductsWithServer(companyId: Long): Result<Int> = withContext(Dispatchers.Default) {
        val api = apiService ?: return@withContext Result.failure(IllegalStateException("No network client"))
        try {
            val response = api.getProducts()
            if (response.isSuccessful && response.body() != null) {
                val remoteItems = response.body()!!
                val entities = remoteItems.map { p ->
                    ItemEntity(
                        companyId = companyId,
                        sku = p.sku ?: "PROD-${p.id}",
                        barcode = p.barcode ?: "",
                        itemName = p.name,
                        packSize = "1 Unit",
                        quantity = p.stockQuantity.toInt(),
                        sellingPrice = p.defaultPrice,
                        costPrice = p.defaultPrice * 0.7,
                        gstRatePercent = p.gstRate ?: 18.0,
                        minStockThreshold = 5,
                        version = p.version
                    )
                }
                // Atomically chunk upserts in background transaction to prevent excessive Room flow recompositions
                db.itemDao().upsertItemsBatch(entities, chunkSize = 100)
                Result.success(remoteItems.size)
            } else {
                Result.failure(Exception("Failed to fetch products: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

class LeadRepository(private val db: ChopdaDatabase) {
    fun getLeadsForCompany(companyId: Long): Flow<List<Lead>> {
        return db.leadDao().getLeadsForCompany(companyId).map { list ->
            list.map { it.toDomain() }
        }
    }

    suspend fun addLead(lead: Lead): Long {
        val entity = LeadEntity(
            companyId = lead.companyId,
            customerName = lead.customerName,
            businessName = lead.businessName,
            phone = lead.phone,
            priority = lead.priority.name,
            requirementDetails = lead.requirementDetails,
            expectedDealValue = lead.expectedDealValue,
            followUpTimestamp = lead.followUpTimestamp
        )
        return db.leadDao().insertLead(entity)
    }
}

class CustomerRepository(
    private val db: ChopdaDatabase,
    private val apiService: ChopdaApiService? = null,
    private val keyValueStore: com.digitalchopda.shared.SecureKeyValueStore? = null
) {
    private val maxFailedContactSignaturesPerCompany = 500
    @Volatile
    private var permanentlyFailedContactSignaturesCache: Map<Long, Set<String>> = emptyMap()

    private fun failedContactsKey(companyId: Long): String = "perm_failed_contacts:$companyId"

    private fun getPermanentlyFailedSignatures(companyId: Long): Set<String> {
        permanentlyFailedContactSignaturesCache[companyId]?.let { return it }
        val raw = keyValueStore?.getString(failedContactsKey(companyId)).orEmpty()
        val parsed = if (raw.isBlank()) {
            emptySet()
        } else {
            raw.lineSequence().filter { it.isNotBlank() }.toCollection(LinkedHashSet())
        }
        permanentlyFailedContactSignaturesCache = permanentlyFailedContactSignaturesCache + (companyId to parsed)
        return parsed
    }

    private fun recordPermanentlyFailedSignature(companyId: Long, signature: String) {
        val current = LinkedHashSet(getPermanentlyFailedSignatures(companyId))
        current.remove(signature)
        current.add(signature)
        while (current.size > maxFailedContactSignaturesPerCompany) {
            val first = current.firstOrNull() ?: break
            current.remove(first)
        }
        permanentlyFailedContactSignaturesCache = permanentlyFailedContactSignaturesCache + (companyId to current)
        keyValueStore?.putString(failedContactsKey(companyId), current.joinToString("\n"))
    }

    fun clearPermanentlyFailedContacts(companyId: Long? = null) {
        if (companyId != null) {
            permanentlyFailedContactSignaturesCache = permanentlyFailedContactSignaturesCache - companyId
            keyValueStore?.remove(failedContactsKey(companyId))
        } else {
            val keys = permanentlyFailedContactSignaturesCache.keys
            permanentlyFailedContactSignaturesCache = emptyMap()
            keys.forEach { keyValueStore?.remove(failedContactsKey(it)) }
        }
    }

    fun getCustomers(companyId: Long): Flow<List<CustomerEntity>> = getCustomersForCompany(companyId)

    fun getCustomersForCompany(companyId: Long): Flow<List<CustomerEntity>> {
        return db.customerDao().getCustomersForCompany(companyId)
    }

    fun getRecentCustomersForCompany(companyId: Long, limit: Int = 250): Flow<List<CustomerEntity>> {
        return db.customerDao().getRecentCustomersForCompany(companyId, limit)
    }

    suspend fun getCustomerById(id: Long): CustomerEntity? {
        return db.customerDao().getCustomerByIdOrServerId(id)
    }

    suspend fun getCustomerByIdOrServerId(id: Long): CustomerEntity? {
        return db.customerDao().getCustomerByIdOrServerId(id)
    }

    suspend fun getSupplierById(id: Long): SupplierEntity? {
        return db.supplierDao().getSupplierById(id)
    }

    suspend fun getCustomerByPhone(companyId: Long, phone: String): CustomerEntity? {
        return db.customerDao().getCustomerByPhone(companyId, phone)
    }

    suspend fun getCustomerByNameAndPhone(companyId: Long, name: String, phone: String): CustomerEntity? {
        return db.customerDao().getCustomerByNameAndPhone(companyId, name, phone)
    }

    suspend fun resolveCustomer(companyId: Long, name: String, phone: String): CustomerEntity? {
        return db.customerDao().resolveCustomer(companyId, name, phone)
    }

    suspend fun addCustomer(customer: CustomerEntity): Long {
        val res = createParty(customer)
        return res.getOrDefault(0L)
    }

    suspend fun updateBalance(customerId: Long, delta: Double) {
        db.customerDao().updateBalance(customerId, delta)
    }

    suspend fun updateLeadInfo(id: Long, priority: String, expectedDealValue: Double, notes: String, followUpDate: Long?) {
        db.customerDao().updateLeadInfo(id, priority, expectedDealValue, notes, followUpDate)
    }

    suspend fun updateCreditLimit(id: Long, limit: Double) {
        db.customerDao().updateCreditLimit(id, limit)
    }

    fun searchCustomers(companyId: Long, query: String): Flow<List<CustomerEntity>> {
        return db.customerDao().searchCustomers(companyId, query)
    }

    suspend fun deleteCustomer(id: Long) {
        db.customerDao().deleteCustomer(id)
    }

    fun getUnpaidInvoicesForParty(companyId: Long, phone: String, name: String): Flow<List<InvoiceEntity>> {
        return db.invoiceDao().getUnpaidInvoicesForCustomer(companyId, phone, name)
    }

    suspend fun getUnpaidInvoicesForPartySync(companyId: Long, phone: String, name: String): List<InvoiceEntity> {
        return db.invoiceDao().getUnpaidInvoicesForCustomerSync(companyId, phone, name)
    }

    /**
     * 🔍 Official GST Portal / Registry Taxpayer Lookup
     * Resolves legal name, trade name, billing address, and active status for a given GSTIN.
     */
    suspend fun searchContactsRemote(companyId: Long, query: String): List<CustomerEntity> {
        val api = apiService ?: return emptyList()
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            try {
                val res = api.getContacts(query = query.trim().ifBlank { null })
                if (!res.isSuccessful || res.body() == null) return@withContext emptyList()
                res.body()!!.take(50).map { c ->
                    val safePhone = c.phone?.trim().orEmpty()
                    val openingBal = c.openingBalance ?: 0.0
                    val defaultOpening = if (c.openingBalanceType?.equals("to_receive", ignoreCase = true) == true) openingBal
                    else if (c.openingBalanceType?.equals("to_pay", ignoreCase = true) == true) -openingBal else 0.0
                    val resolvedBalance = c.outstanding ?: c.balance ?: defaultOpening
                    CustomerEntity(
                        id = 0L,
                        companyId = companyId,
                        name = c.name?.takeIf { it.isNotBlank() } ?: "Contact $safePhone",
                        phone = safePhone,
                        gstin = c.gstin ?: "",
                        pan = c.pan ?: "",
                        balance = resolvedBalance,
                        address = c.billingAddress ?: c.city ?: "",
                        city = c.city ?: "",
                        state = c.state ?: "",
                        creditLimit = c.creditLimit ?: 0.0,
                        openingBalance = openingBal,
                        openingBalanceType = c.openingBalanceType ?: if (resolvedBalance >= 0) "to_receive" else "to_pay",
                        partyType = c.partyType ?: "customer",
                        partyTag = c.partyTag ?: "Active Party",
                        email = c.email ?: "",
                        pincode = c.pincode ?: "",
                        serverContactId = c.id,
                        serverOutstanding = resolvedBalance
                    )
                }
            } catch (_: Exception) {
                emptyList()
            }
        }
    }

    suspend fun ensureCustomerCachedInRoom(companyId: Long, customer: CustomerEntity): CustomerEntity {
        if (customer.id > 0L) return customer
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            val existing = customer.serverContactId?.let { db.customerDao().getCustomerByServerContactIdForCompany(companyId, it) }
                ?: db.customerDao().resolveCustomer(companyId, customer.name, customer.phone)
            if (existing != null) existing
            else {
                val newId = db.customerDao().insertCustomer(customer.copy(companyId = companyId))
                customer.copy(id = newId, companyId = companyId)
            }
        }
    }

    suspend fun lookupGstin(gstin: String): Result<com.digitalchopda.shared.network.ApiGstinLookupResponse> {
        val api = apiService ?: return Result.failure(IllegalStateException("No network client configured"))
        val cleanGst = gstin.trim().uppercase()
        if (cleanGst.length != 15) {
            return Result.failure(IllegalArgumentException("GSTIN must be 15 characters"))
        }
        return try {
            val res = api.lookupGstin(cleanGst)
            if (res.isSuccessful && res.body() != null) {
                Result.success(res.body()!!)
            } else {
                val errorString = try {
                    val s = res.errorBodyText()
                    if (!s.isNullOrBlank()) extractApiError(s, "") else ""
                } catch (_: Exception) { "" }.ifBlank { "Failed to lookup GSTIN details" }
                Result.failure(IllegalArgumentException(errorString))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 🌐 Direct Cloud-Enriched Party Ledger Fetch
     * Calls authoritative backend endpoint GET /api/credit/customers/:id/ledger (parity with Web Dashboard)
     */
    suspend fun fetchCustomerLedger(
        contactId: Long,
        limit: Int? = 50,
        offset: Int? = 0,
        order: String? = "desc"
    ): Result<Party360Detail> {
        val api = apiService ?: return Result.failure(IllegalStateException("API Service not available"))
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            try {
                val res = api.getCustomerLedger(contactId, limit = limit, offset = offset, order = order)
                if (!res.isSuccessful || res.body() == null) {
                    val detail = res.errorBodyText()?.takeIf { it.isNotBlank() }?.let { " ($it)" } ?: ""
                    return@withContext Result.failure(Exception("Failed to load ledger: ${res.code()}$detail"))
                }
                val body = res.body()!!
                val serverContact = body.customer
                val localCust = db.customerDao().getCustomerByServerContactId(contactId)
                    ?: db.customerDao().getCustomerById(contactId)
                val customerEntity = localCust?.copy(
                    balance = body.netBalance ?: localCust.balance,
                    serverOutstanding = body.netBalance ?: localCust.serverOutstanding
                ) ?: CustomerEntity(
                    id = 0L,
                    companyId = localCust?.companyId ?: 1L,
                    name = serverContact?.name ?: "Party",
                    phone = serverContact?.phone ?: "",
                    gstin = serverContact?.gstin ?: "",
                    balance = body.netBalance ?: 0.0,
                    address = serverContact?.billingAddress ?: "",
                    companyName = serverContact?.name ?: "",
                    city = serverContact?.city ?: "",
                    state = serverContact?.state ?: "",
                    pan = serverContact?.pan ?: "",
                    creditLimit = serverContact?.creditLimit ?: 0.0,
                    partyType = serverContact?.partyType ?: "customer",
                    email = serverContact?.email ?: "",
                    pincode = serverContact?.pincode ?: "",
                    shippingName = serverContact?.shippingName ?: "",
                    shippingPhone = serverContact?.shippingPhone ?: "",
                    shippingAddress = serverContact?.shippingAddress ?: "",
                    shippingCity = serverContact?.shippingCity ?: "",
                    shippingState = serverContact?.shippingState ?: "",
                    shippingPincode = serverContact?.shippingPincode ?: "",
                    creditPeriodDays = serverContact?.creditPeriodDays ?: 30,
                    overdueInterestRate = serverContact?.overdueInterestRate ?: 0.0,
                    serverContactId = serverContact?.id ?: contactId,
                    serverOutstanding = body.netBalance ?: 0.0
                )

                val entries = body.entries?.map { e ->
                    val dateMillis = com.digitalchopda.shared.util.DateTimeUtils.parseIsoDateToMillis(e.date)
                    PartyLedgerEntry(
                        id = e.id ?: "entry-${currentEpochMillis()}",
                        date = dateMillis,
                        voucherType = e.voucher ?: when (e.type) {
                            "order" -> "Sales Invoices"
                            "payment" -> if ((e.credit ?: 0.0) > 0) "Payment In" else "Payment Out"
                            "credit_note" -> "Credit Note"
                            "opening_balance" -> "Opening Balance"
                            else -> "Voucher"
                        },
                        refNumber = e.srNo ?: e.reference ?: "—",
                        particulars = e.particulars ?: e.description ?: "Transaction",
                        debit = e.debit ?: 0.0,
                        credit = e.credit ?: 0.0,
                        runningBalance = e.runningBalance ?: e.balance ?: 0.0,
                        paymentMode = e.paymentMode ?: "—",
                        dueDateLabel = e.dueDateLabel,
                        allocationsBreakdown = e.allocationsBreakdown
                            ?.filter { !it.label.isNullOrBlank() }
                            ?.map { b ->
                                com.digitalchopda.shared.domain.model.PartyLedgerAllocationLine(
                                    type = b.type ?: "allocation",
                                    orderId = b.orderId,
                                    purchaseId = b.purchaseId,
                                    invoiceNumber = b.invoiceNumber,
                                    amount = b.amount ?: 0.0,
                                    label = b.label.orEmpty()
                                )
                            } ?: emptyList()
                    )
                } ?: emptyList()

                val totalBilled = body.totalDebit ?: entries.sumOf { it.debit }
                val totalCollected = body.totalCredit ?: entries.sumOf { it.credit }
                val netOutstanding = body.netBalance ?: (totalBilled - totalCollected)

                Result.success(
                    Party360Detail(
                        customer = customerEntity,
                        invoices = emptyList(),
                        quotations = emptyList(),
                        payments = emptyList(),
                        ledgerEntries = entries,
                        totalBilled = totalBilled,
                        totalCollected = totalCollected,
                        netOutstanding = netOutstanding,
                        totalLedgerCount = body.totalCount ?: entries.size,
                        hasMoreLedgerEntries = body.hasMore ?: false
                    )
                )
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    /**
     * 🌐 Complete 360° Party Ledger & Transaction Aggregator (Offline-first Room Flow)
     * Computes running balance across Invoices (debit), Payments (credit/debit), and Opening Balance.
     */
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    fun getParty360Stream(customerId: Long): Flow<Party360Detail?> =
        db.customerDao().getCustomerByIdOrServerIdFlow(customerId).flatMapLatest { customer ->
            if (customer == null) {
                flowOf(null)
            } else {
                val companyId = customer.companyId
                combine(
                    db.invoiceDao().getInvoicesForCustomer(companyId, customer.phone, customer.name),
                    db.quotationDao().getQuotationsForCustomer(companyId, customer.phone, customer.name),
                    db.paymentDao().getPaymentsForParty(companyId, customer.id, customer.phone, customer.name)
                ) { partyInvoices, partyQuotations, partyPayments ->

                    // Assemble raw ledger entries (exclude voided/cancelled/draft invoices from offline math)
                    val activeInvoices = partyInvoices.filter { inv ->
                        val st = inv.status.trim().uppercase()
                        st !in setOf("VOID", "VOIDED", "CANCELLED", "CANCELED", "DRAFT")
                    }
                    val rawEntries = mutableListOf<PartyLedgerEntry>()

                    // 1. Opening Balance (Explicit or Synced from Party Balance; exclude voided payments)
                    val activePayments = partyPayments.filter { !it.isVoid }
                    val txNet = activeInvoices.sumOf { it.grandTotal } -
                            activePayments.filter { it.isJama }.sumOf { it.amount } +
                            activePayments.filter { !it.isJama }.sumOf { it.amount }

                    val hasExplicitOpen = customer.openingBalance != 0.0
                    val effectiveOpeningBalance = when {
                        hasExplicitOpen -> customer.openingBalance
                        kotlin.math.abs(customer.balance - txNet) > 0.01 -> kotlin.math.abs(customer.balance - txNet)
                        activeInvoices.isEmpty() && activePayments.isEmpty() && customer.balance != 0.0 -> kotlin.math.abs(customer.balance)
                        else -> 0.0
                    }
                    val effectiveOpeningType = when {
                        hasExplicitOpen -> customer.openingBalanceType
                        (customer.balance - txNet) >= 0 -> "to_receive"
                        else -> "to_pay"
                    }

                    if (effectiveOpeningBalance > 0.0) {
                        val isToReceive = effectiveOpeningType.equals("to_receive", ignoreCase = true)
                        rawEntries.add(
                            PartyLedgerEntry(
                                id = "open-${customer.id}",
                                date = customer.openingBalanceDate ?: (currentEpochMillis() - 30L * 24 * 60 * 60 * 1000),
                                voucherType = "Opening Balance",
                                refNumber = "OPEN-BAL",
                                particulars = "Opening Balance (${if (isToReceive) "To Receive" else "To Pay"})",
                                debit = if (isToReceive) effectiveOpeningBalance else 0.0,
                                credit = if (!isToReceive) effectiveOpeningBalance else 0.0,
                                runningBalance = 0.0,
                                paymentMode = "—"
                            )
                        )
                    }

                    // 2. Sales Invoices (Debits to customer / Udhar — exclude void/cancelled/draft)
                    for (inv in activeInvoices) {
                        rawEntries.add(
                            PartyLedgerEntry(
                                id = "inv-${inv.id}",
                                date = inv.createdAt,
                                voucherType = "Sales Invoices",
                                refNumber = inv.invoiceNumber,
                                particulars = inv.itemsSummary.ifBlank { "Tax Invoice" },
                                debit = inv.grandTotal,
                                credit = 0.0,
                                runningBalance = 0.0,
                                paymentMode = inv.paymentMode
                            )
                        )
                    }

                    // 3. Payments (Jama / Udhar) — O(1) invoice lookup maps
                    val invById = partyInvoices.associateBy { it.id }
                    val invByServerOrderId = partyInvoices.mapNotNull { inv -> inv.serverOrderId?.let { it to inv } }.toMap()
                    val invByNumber = partyInvoices.filter { it.invoiceNumber.isNotBlank() }.associateBy { it.invoiceNumber }
                    for (pay in partyPayments) {
                        val isCredit = pay.isJama
                        val candidateInv = (pay.invoiceId?.let { invById[it] })
                            ?: (pay.orderId?.let { invByServerOrderId[it] })
                            ?: (pay.invoiceNumber.takeIf { it.isNotBlank() }?.let { invByNumber[it] })
                        val coCreatedInv = candidateInv?.takeIf { inv ->
                            kotlin.math.abs(pay.createdAt - inv.createdAt) <= 15_000L
                        }
                        val effectivePayDate = if (coCreatedInv != null && pay.createdAt >= coCreatedInv.createdAt) {
                            coCreatedInv.createdAt - 1L
                        } else {
                            pay.createdAt
                        }
                        val particularText = when {
                            pay.invoiceNumber.isNotBlank() -> "Against ${pay.invoiceNumber}" + (if (pay.notes.isNotBlank()) " - ${pay.notes}" else "")
                            pay.notes.isNotBlank() -> pay.notes
                            isCredit -> "Payment Received (Cash/UPI)"
                            else -> "Amount Paid Out"
                        }
                        rawEntries.add(
                            PartyLedgerEntry(
                                id = "pay-${pay.id}",
                                date = effectivePayDate,
                                voucherType = if (isCredit) "Payment In" else "Payment Out",
                                refNumber = pay.receiptNumber.ifBlank { "REC-${pay.id}" },
                                particulars = particularText,
                                debit = if (!isCredit) pay.amount else 0.0,
                                credit = if (isCredit) pay.amount else 0.0,
                                runningBalance = 0.0,
                                paymentMode = pay.paymentMode.uppercase()
                            )
                        )
                    }

                    // Sort chronologically ascending for accurate running balance accumulation
                    rawEntries.sortBy { it.date }

                    var running = 0.0
                    var totalBilled = 0.0
                    var totalCollected = 0.0

                    val computedEntries = rawEntries.map { entry ->
                        running = running + entry.debit - entry.credit
                        if (entry.voucherType == "Sales Invoices" || (entry.voucherType == "Opening Balance" && entry.debit > 0)) {
                            totalBilled += entry.debit
                        }
                        if (entry.credit > 0) {
                            totalCollected += entry.credit
                        }
                        entry.copy(runningBalance = kotlin.math.round(running * 100.0) / 100.0)
                    }

                    Party360Detail(
                        customer = customer,
                        invoices = partyInvoices,
                        quotations = partyQuotations,
                        payments = partyPayments,
                        ledgerEntries = computedEntries,
                        totalBilled = totalBilled,
                        totalCollected = totalCollected,
                        netOutstanding = if (computedEntries.isNotEmpty()) running else customer.balance
                    )
                }
            }
        }

    fun getParty360Stream(companyId: Long, customerId: Long): Flow<Party360Detail?> = getParty360Stream(customerId)

    suspend fun getNextReceiptNumber(): String? {
        val api = apiService ?: return null
        return runCatching {
            val res = api.getNextReceiptNumber()
            if (res.isSuccessful) res.body()?.resolvedNumber?.takeIf { it.isNotBlank() } else null
        }.getOrNull()
    }

    suspend fun getTreasuryAccounts(): List<com.digitalchopda.shared.network.ApiTreasuryAccountDto> {
        val api = apiService ?: return emptyList()
        return runCatching {
            val res = api.getTreasuryAccounts()
            if (res.isSuccessful) res.body() ?: emptyList() else emptyList()
        }.getOrElse { emptyList() }
    }

    suspend fun recordPayment(
        companyId: Long,
        customerId: Long,
        amount: Double,
        isJama: Boolean,
        paymentMode: String,
        notes: String,
        invoiceId: Long? = null,
        orderId: Long? = null,
        invoiceNumber: String? = null,
        allocations: List<com.digitalchopda.shared.network.ApiPaymentAllocationItemDto>? = null,
        receiptNumber: String? = null,
        referenceNo: String? = null,
        treasuryAccountId: Long? = null,
        tdsAmount: Double = 0.0,
        paidAtIso: String? = null,
        paidAtEpochMs: Long? = null,
        sendWhatsApp: Boolean = false
    ): Long {
        val allocationsJson = if (allocations != null) {
            runCatching {
                com.digitalchopda.shared.network.ChopdaHttpClient.jsonConfig.encodeToString(
                    kotlinx.serialization.builtins.ListSerializer(
                        com.digitalchopda.shared.network.ApiPaymentAllocationItemDto.serializer()
                    ),
                    allocations
                )
            }.getOrNull()
        } else null

        val paymentId = db.runInWriteTransaction {
            val customer = db.customerDao().getCustomerById(customerId) ?: return@runInWriteTransaction -1L
            val receiptNo = receiptNumber?.trim()?.takeIf { it.isNotBlank() }
                ?: "REC-${currentEpochMillis() % 100000}"

            var targetInvoiceId = invoiceId
            var targetOrderId = orderId
            var targetInvoiceNumber = invoiceNumber ?: ""
            var computedUnallocated = 0.0

            if (!allocations.isNullOrEmpty()) {
                val matchedNumbers = mutableListOf<String>()
                var totalAllocatedCash = 0.0
                for (item in allocations) {
                    val invoice = db.invoiceDao().getInvoiceByServerOrderId(item.orderId)
                        ?: db.invoiceDao().getInvoiceById(item.orderId)
                    if (invoice != null) {
                        matchedNumbers.add(invoice.invoiceNumber)
                        val (newPaidAmount, _) = com.digitalchopda.shared.util.PaymentFifoUtils.computeCappedSingleBillPayment(
                            grandTotal = invoice.grandTotal,
                            currentPaidAmount = invoice.paidAmount,
                            paymentCash = item.amount,
                            tdsAmount = item.tdsAmount ?: 0.0
                        )
                        val newStatus = if (newPaidAmount >= (invoice.grandTotal - 0.001)) "PAID" else "PARTIAL"
                        db.invoiceDao().updatePaidAmountAndStatus(invoice.id, newPaidAmount, newStatus)
                        totalAllocatedCash += item.amount
                        if (allocations.size == 1) {
                            if (targetInvoiceId == null) targetInvoiceId = invoice.id
                            if (targetOrderId == null) targetOrderId = invoice.serverOrderId
                        }
                    }
                }
                if (allocations.size > 1) {
                    // Multi-bill split: do not falsely bind to only the first bill
                    targetInvoiceId = null
                    targetOrderId = null
                }
                computedUnallocated = maxOf(0.0, amount - totalAllocatedCash)
                if (matchedNumbers.isNotEmpty()) {
                    targetInvoiceNumber = matchedNumbers.joinToString(", ")
                }
            } else if (allocations != null && allocations.isEmpty()) {
                // Explicit 100% pure general advance
                targetInvoiceId = null
                targetOrderId = null
                computedUnallocated = amount
            } else if (targetInvoiceId != null) {
                val invoice = db.invoiceDao().getInvoiceById(targetInvoiceId)
                if (invoice != null) {
                    if (targetInvoiceNumber.isBlank()) {
                        targetInvoiceNumber = invoice.invoiceNumber
                    }
                    if (targetOrderId == null) {
                        targetOrderId = invoice.serverOrderId
                    }
                    val (newPaidAmount, excess) = com.digitalchopda.shared.util.PaymentFifoUtils.computeCappedSingleBillPayment(
                        grandTotal = invoice.grandTotal,
                        currentPaidAmount = invoice.paidAmount,
                        paymentCash = amount,
                        tdsAmount = tdsAmount
                    )
                    val newStatus = if (newPaidAmount >= (invoice.grandTotal - 0.001)) "PAID" else "PARTIAL"
                    db.invoiceDao().updatePaidAmountAndStatus(targetInvoiceId, newPaidAmount, newStatus)
                    computedUnallocated = excess
                }
            } else if (targetOrderId != null) {
                val invoice = db.invoiceDao().getInvoiceByServerOrderId(targetOrderId)
                if (invoice != null) {
                    targetInvoiceId = invoice.id
                    if (targetInvoiceNumber.isBlank()) {
                        targetInvoiceNumber = invoice.invoiceNumber
                    }
                    val (newPaidAmount, excess) = com.digitalchopda.shared.util.PaymentFifoUtils.computeCappedSingleBillPayment(
                        grandTotal = invoice.grandTotal,
                        currentPaidAmount = invoice.paidAmount,
                        paymentCash = amount,
                        tdsAmount = tdsAmount
                    )
                    val newStatus = if (newPaidAmount >= (invoice.grandTotal - 0.001)) "PAID" else "PARTIAL"
                    db.invoiceDao().updatePaidAmountAndStatus(invoice.id, newPaidAmount, newStatus)
                    computedUnallocated = excess
                }
            } else {
                computedUnallocated = amount
            }

            val payment = PaymentEntity(
                companyId = companyId,
                customerId = customerId,
                customerName = customer.name,
                customerPhone = customer.phone,
                amount = amount,
                isJama = isJama,
                paymentMode = normalizeServerPaymentMode(paymentMode),
                receiptNumber = receiptNo,
                notes = notes,
                syncStatus = "PENDING_SYNC",
                invoiceId = targetInvoiceId,
                orderId = targetOrderId,
                invoiceNumber = targetInvoiceNumber,
                isSettlement = !allocations.isNullOrEmpty() || targetInvoiceId != null,
                allocationsJson = allocationsJson,
                referenceNo = referenceNo?.trim()?.takeIf { it.isNotBlank() },
                treasuryAccountId = treasuryAccountId,
                tdsAmount = tdsAmount,
                paidAtEpochMs = paidAtEpochMs,
                unallocatedAmount = computedUnallocated
            )
            val insertedId = db.paymentDao().insertPayment(payment)
            val delta = if (isJama) -(amount + tdsAmount) else amount
            db.customerDao().updateBalance(customerId, delta)
            insertedId
        }

        if (paymentId > 0 && apiService != null) {
            withContext(Dispatchers.Default) {
                try {
                    val pmt = db.paymentDao().getPaymentById(paymentId) ?: return@withContext
                    // Mark as SYNCING so background sync worker does not pick it up concurrently
                    db.paymentDao().updateSyncStatus(paymentId, "SYNCING")
                    var customer = db.customerDao().getCustomerById(customerId)
                    if (customer != null && (customer.serverContactId == null || customer.serverContactId <= 0L)) {
                        runCatching { kotlinx.coroutines.withTimeoutOrNull(3000L) { syncPendingContacts(companyId) } }
                        customer = db.customerDao().getCustomerById(customerId) ?: customer
                    }
                    val resolvedContactId = customer?.serverContactId ?: customerId
                    if (isJama) {
                        val reqOrderId = if (allocations != null && (allocations.size > 1 || allocations.isEmpty())) {
                            null
                        } else {
                            pmt.orderId
                        }
                        val req = ApiPaymentInRequest(
                            contactId = resolvedContactId,
                            phone = customer?.phone?.ifBlank { null },
                            name = customer?.name?.ifBlank { null },
                            amount = amount,
                            paymentMode = normalizeServerPaymentMode(paymentMode),
                            orderId = reqOrderId,
                            notes = notes.ifBlank { "Mobile Payment In" },
                            paidAt = paidAtIso,
                            referenceNo = referenceNo?.trim()?.takeIf { it.isNotBlank() },
                            tdsAmount = tdsAmount.takeIf { it > 0.0 },
                            receiptNumber = receiptNumber?.trim()?.takeIf { it.isNotBlank() },
                            treasuryAccountId = treasuryAccountId,
                            sendWhatsApp = sendWhatsApp.takeIf { it },
                            clientReferenceId = pmt.clientReferenceId,
                            allocations = allocations
                        )
                        val res = kotlinx.coroutines.withTimeoutOrNull(10_000L) { apiService.createPaymentIn(req) }
                        if (res != null && res.isSuccessful && res.body() != null) {
                            val body = res.body()!!
                            db.paymentDao().markSynced(
                                id = paymentId,
                                serverId = body.id ?: 0L,
                                receiptNumber = body.receiptNumber ?: pmt.receiptNumber,
                                syncStatus = "SYNCED"
                            )
                        } else if (res != null && res.code() in 400..499 && res.code() !in listOf(401, 408, 429)) {
                            val errMsg = extractApiError(
                                res.errorBodyText() ?: "{}",
                                "Payment rejected by server (${res.code()})"
                            )
                            db.runInWriteTransaction {
                                if (customer != null) {
                                    db.customerDao().updateBalance(customerId, amount)
                                }
                                db.paymentDao().deletePayment(paymentId)
                            }
                            throw IllegalStateException(errMsg)
                        } else {
                            db.paymentDao().updateSyncStatus(paymentId, "PENDING_SYNC")
                        }
                    } else {
                        val payoutReq = ApiPaymentOutRequest(
                            contactId = customer?.serverContactId ?: customerId,
                            phone = customer?.phone?.ifBlank { null },
                            name = customer?.name?.ifBlank { null },
                            amount = amount,
                            paymentMode = normalizeServerPaymentMode(paymentMode),
                            referenceNo = pmt.receiptNumber.ifBlank { null },
                            notes = notes.ifBlank { "Mobile Payment Out" },
                            clientReferenceId = pmt.clientReferenceId
                        )
                        val res = kotlinx.coroutines.withTimeoutOrNull(3000L) {
                            apiService.createPaymentOut(payoutReq, businessIdOverride = companyId)
                        }
                        if (res != null && res.isSuccessful && res.body() != null) {
                            val body = res.body()!!
                            db.paymentDao().markSynced(
                                id = paymentId,
                                serverId = body.id ?: 0L,
                                receiptNumber = body.voucherNumber ?: body.receiptNumber ?: pmt.receiptNumber,
                                syncStatus = "SYNCED"
                            )
                        } else {
                            db.paymentDao().updateSyncStatus(paymentId, "PENDING_SYNC")
                        }
                    }
                } catch (e: Exception) {
                    platformLog("e", "CustomerRepo", "Failed immediate payment sync: ${e.message}")
                    db.paymentDao().updateSyncStatus(paymentId, "PENDING_SYNC")
                }
            }
        }
        if (paymentId > 0L) {
            com.digitalchopda.shared.core.network.SyncCoordinator.emitEvent(
                entity = "payments",
                action = "mutate",
                id = paymentId.toString(),
                businessId = companyId
            )
        }
        return paymentId
    }

    suspend fun createParty(party: CustomerEntity): Result<Long> {
        return try {
            val cleanPhone = party.phone.filter { it.isDigit() }.let { if (it.length > 10) it.takeLast(10) else it }
            val exactDup = db.customerDao().getCustomerByNameAndPhone(party.companyId, party.name, cleanPhone)
            if (exactDup != null) {
                return Result.failure(IllegalStateException("A party named '${party.name}' with phone '${party.phone}' already exists."))
            }

            val safeClientRefId = party.clientReferenceId.ifBlank { generateUuid() }
            var entityToSave = party.copy(
                phone = cleanPhone,
                shippingPhone = party.shippingPhone.ifBlank { cleanPhone }.let { sp ->
                    if (sp == party.phone) cleanPhone else sp
                },
                clientReferenceId = safeClientRefId
            )

            if (apiService != null) {
                val req = com.digitalchopda.shared.network.ApiCreateContactRequest(
                    name = entityToSave.name,
                    phone = entityToSave.phone,
                    partyType = entityToSave.partyType,
                    partyTag = entityToSave.partyTag,
                    openingBalance = entityToSave.openingBalance,
                    openingBalanceType = entityToSave.openingBalanceType,
                    creditLimit = entityToSave.creditLimit,
                    creditPeriodDays = entityToSave.creditPeriodDays,
                    overdueInterestRate = entityToSave.overdueInterestRate,
                    gstin = entityToSave.gstin.ifBlank { null },
                    pan = entityToSave.pan.ifBlank { null },
                    billingAddress = entityToSave.address.ifBlank { null },
                    city = entityToSave.city.ifBlank { null },
                    state = entityToSave.state.ifBlank { null },
                    pincode = entityToSave.pincode.ifBlank { null },
                    shippingName = entityToSave.shippingName.ifBlank { null },
                    shippingPhone = entityToSave.shippingPhone.ifBlank { null },
                    shippingAddress = entityToSave.shippingAddress.ifBlank { null },
                    shippingCity = entityToSave.shippingCity.ifBlank { null },
                    shippingState = entityToSave.shippingState.ifBlank { null },
                    shippingPincode = entityToSave.shippingPincode.ifBlank { null },
                    email = entityToSave.email.ifBlank { null },
                    clientReferenceId = safeClientRefId
                )
                try {
                    val createRes = apiService.createContact(req)
                    if (createRes.isSuccessful && createRes.body() != null) {
                        val serverContact = createRes.body()!!
                        entityToSave = entityToSave.copy(
                            serverContactId = serverContact.id,
                            serverOutstanding = serverContact.outstanding ?: serverContact.balance ?: party.balance
                        )
                    } else if (createRes.code() in 400..499 && createRes.code() !in listOf(401, 408, 429)) {
                        val errBody = createRes.errorBodyText()
                        val errMsg = try {
                            extractApiError(errBody ?: "{}", "Failed to create party (${createRes.code()})")
                        } catch (_: Exception) {
                            "Failed to create party (${createRes.code()})"
                        }
                        return Result.failure(IllegalStateException(errMsg))
                    } else {
                        // Network error (code=0), timeout (408), rate limit (429), or 5xx: save locally offline
                        platformLog("w", "CustomerRepo", "Network unavailable (code=${createRes.code()}), saving party offline")
                    }
                } catch (e: Exception) {
                    // Offline fallback: save locally as unsynced
                    platformLog("w", "CustomerRepo", "Network unavailable, saving party offline: ${e.message}")
                }
            }

            val localId = db.customerDao().insertCustomer(entityToSave)
            Result.success(localId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun syncPendingContacts(companyId: Long): Int {
        val api = apiService ?: return 0
        val unsynced = db.customerDao().getUnsyncedCustomers(companyId)
        val permanentlyFailed = getPermanentlyFailedSignatures(companyId)
        var count = 0
        var transientFailures = 0
        var lastTransientError: String? = null
        for (u in unsynced) {
            val sig = "${u.companyId}:${u.id}:${u.name}:${u.phone}:${u.gstin}"
            if (sig in permanentlyFailed) continue
            try {
                val req = com.digitalchopda.shared.network.ApiCreateContactRequest(
                    name = u.name,
                    phone = com.digitalchopda.shared.util.PhoneSanitizer.normalize(u.phone),
                    partyType = u.partyType,
                    partyTag = u.partyTag,
                    openingBalance = u.openingBalance,
                    openingBalanceType = u.openingBalanceType,
                    creditLimit = u.creditLimit,
                    creditPeriodDays = u.creditPeriodDays,
                    overdueInterestRate = u.overdueInterestRate,
                    gstin = u.gstin.ifBlank { null },
                    pan = u.pan.ifBlank { null },
                    billingAddress = u.address.ifBlank { null },
                    city = u.city.ifBlank { null },
                    state = u.state.ifBlank { null },
                    pincode = u.pincode.ifBlank { null },
                    shippingName = u.shippingName.ifBlank { null },
                    shippingPhone = u.shippingPhone.ifBlank { null },
                    shippingAddress = u.shippingAddress.ifBlank { null },
                    shippingCity = u.shippingCity.ifBlank { null },
                    shippingState = u.shippingState.ifBlank { null },
                    shippingPincode = u.shippingPincode.ifBlank { null },
                    email = u.email.ifBlank { null },
                    clientReferenceId = u.clientReferenceId
                )
                val createRes = api.createContact(req, businessIdOverride = u.companyId)
                if (createRes.isSuccessful && createRes.body() != null) {
                    val serverContact = createRes.body()!!
                    db.customerDao().updateServerContactId(
                        id = u.id,
                        serverContactId = serverContact.id,
                        outstanding = serverContact.outstanding ?: serverContact.balance ?: u.balance
                    )
                    count++
                } else if (createRes.code() == 409) {
                    val resolvedId = resolveExistingContactOn409(api, db, u, createRes.errorBodyText())
                    if (resolvedId != null && resolvedId > 0L) {
                        platformLog("i", "CustomerRepo", "Resolved duplicate contact ${u.name} (${u.phone}) to server id=$resolvedId")
                        count++
                    } else {
                        val errMsg = extractApiError(createRes.errorBodyText(), "Duplicate contact conflict (HTTP 409)")
                        platformLog("w", "CustomerRepo", "Could not resolve 409 contact ${u.phone}: $errMsg")
                        transientFailures++
                        lastTransientError = errMsg
                    }
                } else if (createRes.code() in 400..499 && createRes.code() !in listOf(401, 408, 429)) {
                    val errMsg = extractApiError(createRes.errorBodyText(), "Rejected by server (HTTP ${createRes.code()})")
                    platformLog("e", "CustomerRepo", "Permanent rejection syncing contact ${u.phone} (HTTP ${createRes.code()}): $errMsg")
                    recordPermanentlyFailedSignature(companyId, sig)
                } else {
                    val errMsg = extractApiError(createRes.errorBodyText(), "HTTP ${createRes.code()}")
                    platformLog("w", "CustomerRepo", "Transient failure syncing contact ${u.phone} (code=${createRes.code()}): $errMsg")
                    transientFailures++
                    lastTransientError = errMsg
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                platformLog("w", "CustomerRepo", "Transient error syncing local contact ${u.phone}: ${e.message}")
                transientFailures++
                lastTransientError = e.message
            }
        }
        if (transientFailures > 0) {
            throw IllegalStateException("Pending contact sync deferred ($transientFailures failed: ${lastTransientError ?: "network unavailable"})")
        }
        return count
    }

    suspend fun updatePartyDetails(
        customerId: Long,
        name: String,
        phone: String,
        partyType: String,
        partyTag: String,
        creditLimit: Double,
        gstin: String,
        pan: String,
        address: String,
        city: String,
        state: String,
        email: String? = null,
        pincode: String? = null,
        shippingName: String? = null,
        shippingPhone: String? = null,
        shippingAddress: String? = null,
        shippingCity: String? = null,
        shippingState: String? = null,
        shippingPincode: String? = null,
        creditPeriodDays: Int? = null,
        overdueInterestRate: Double? = null,
        openingBalance: Double? = null,
        openingBalanceType: String? = null
    ): Result<Unit> {
        return try {
            val existing = db.customerDao().getCustomerById(customerId)
                ?: return Result.failure(IllegalArgumentException("Party not found"))
            val cleanName = name.trim()
            val cleanPhone = phone.filter { it.isDigit() }.let { if (it.length > 10) it.takeLast(10) else it }
                .ifBlank { phone.trim() }
            val cleanEmail = email?.trim() ?: existing.email
            val cleanPincode = pincode?.trim() ?: existing.pincode
            val cleanShipName = shippingName?.trim() ?: existing.shippingName
            val cleanShipPhone = shippingPhone?.trim() ?: existing.shippingPhone
            val cleanShipAddress = shippingAddress?.trim() ?: existing.shippingAddress
            val cleanShipCity = shippingCity?.trim() ?: existing.shippingCity
            val cleanShipState = shippingState?.trim() ?: existing.shippingState
            val cleanShipPincode = shippingPincode?.trim() ?: existing.shippingPincode
            val resolvedCreditDays = creditPeriodDays ?: existing.creditPeriodDays
            val resolvedOverdueRate = overdueInterestRate ?: existing.overdueInterestRate
            val resolvedOpeningBalance = openingBalance ?: existing.openingBalance
            val resolvedOpeningBalanceType = openingBalanceType ?: existing.openingBalanceType
            val oldSignedOpening = if (existing.openingBalanceType == "to_receive") existing.openingBalance else -existing.openingBalance
            val newSignedOpening = if (resolvedOpeningBalanceType == "to_receive") resolvedOpeningBalance else -resolvedOpeningBalance
            val resolvedBalance = existing.balance + (newSignedOpening - oldSignedOpening)
            val updatedLocal = existing.copy(
                name = cleanName,
                phone = cleanPhone,
                partyType = partyType,
                partyTag = partyTag,
                openingBalance = resolvedOpeningBalance,
                openingBalanceType = resolvedOpeningBalanceType,
                balance = resolvedBalance,
                creditLimit = creditLimit,
                creditPeriodDays = resolvedCreditDays,
                overdueInterestRate = resolvedOverdueRate,
                gstin = gstin.trim().uppercase(),
                pan = pan.trim().uppercase(),
                address = address.trim(),
                city = city.trim(),
                state = state.trim(),
                email = cleanEmail,
                pincode = cleanPincode,
                shippingName = cleanShipName,
                shippingPhone = cleanShipPhone,
                shippingAddress = cleanShipAddress,
                shippingCity = cleanShipCity,
                shippingState = cleanShipState,
                shippingPincode = cleanShipPincode
            )
            if (apiService != null && existing.serverContactId != null && existing.serverContactId > 0L) {
                val res = apiService.updateContact(
                    existing.serverContactId,
                    com.digitalchopda.shared.network.ApiCreateContactRequest(
                        name = cleanName,
                        phone = cleanPhone,
                        partyType = partyType,
                        partyTag = partyTag,
                        openingBalance = resolvedOpeningBalance,
                        openingBalanceType = resolvedOpeningBalanceType,
                        creditLimit = creditLimit,
                        creditPeriodDays = resolvedCreditDays,
                        overdueInterestRate = resolvedOverdueRate,
                        gstin = gstin.trim().uppercase(),
                        pan = pan.trim().uppercase(),
                        billingAddress = address.trim(),
                        city = city.trim(),
                        state = state.trim(),
                        pincode = cleanPincode,
                        shippingName = cleanShipName,
                        shippingPhone = cleanShipPhone,
                        shippingAddress = cleanShipAddress,
                        shippingCity = cleanShipCity,
                        shippingState = cleanShipState,
                        shippingPincode = cleanShipPincode,
                        email = cleanEmail,
                        clientReferenceId = existing.clientReferenceId
                    )
                )
                if (!res.isSuccessful) {
                    val errBody = res.errorBodyText()
                    val err = try {
                        extractApiError(errBody ?: "{}", "Failed to update party (${res.code()})")
                    } catch (_: Exception) { "Failed to update party (${res.code()})" }
                    return Result.failure(IllegalStateException(err))
                }
                val serverContact = res.body()
                val syncedEntity = if (serverContact != null) {
                    updatedLocal.copy(
                        phone = serverContact.phone?.takeIf { it.isNotBlank() } ?: updatedLocal.phone,
                        serverOutstanding = serverContact.outstanding ?: serverContact.balance ?: updatedLocal.serverOutstanding
                    )
                } else {
                    updatedLocal
                }
                db.customerDao().insertCustomer(syncedEntity)
                return Result.success(Unit)
            }
            db.customerDao().insertCustomer(updatedLocal)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun sendStatementViaCompanyWhatsApp(
        customerId: Long,
        fromDate: String? = null,
        toDate: String? = null,
        periodLabel: String? = null,
        phone: String? = null,
        message: String? = null
    ): Result<String> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline: Cloud bot unavailable"))
        return try {
            val customer = getCustomerByIdOrServerId(customerId)
            val serverId = customer?.serverContactId ?: customerId
            val res = api.sendStatementViaCompanyWhatsApp(
                id = serverId,
                fromDate = fromDate,
                toDate = toDate,
                periodLabel = periodLabel,
                phone = phone,
                message = message
            )
            if (res.isSuccessful && res.body()?.ok != false) {
                Result.success(res.body()?.message ?: "Statement queued on WhatsApp Bot")
            } else {
                val errBody = res.errorBodyText()
                val err = try {
                    extractApiError(errBody ?: "{}", res.body()?.error ?: "WhatsApp Bot unavailable")
                } catch (_: Exception) { res.body()?.error ?: "WhatsApp Bot unavailable" }
                Result.failure(IllegalStateException(err))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getCreditSummary(): Result<com.digitalchopda.shared.network.ApiCreditSummaryResponse> {
        val api = apiService ?: return Result.failure(IllegalStateException("No network client"))
        return try {
            val res = api.getCreditSummary()
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException("Failed to fetch credit summary (${res.code()})"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getPaymentImpact(serverPaymentId: Long): Result<com.digitalchopda.shared.network.ApiPaymentImpactResponse> {
        val api = apiService ?: return Result.failure(IllegalStateException("No network client"))
        return try {
            val res = api.getPaymentImpact(serverPaymentId)
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException("Failed to check payment impact (${res.code()})"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updatePayment(
        serverPaymentId: Long,
        amount: Double,
        paymentMode: String,
        referenceNo: String? = null,
        paidAt: String? = null,
        notes: String? = null
    ): Result<com.digitalchopda.shared.network.ApiPaymentDetailResponse> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to edit payment"))
        return try {
            val normalizedMode = normalizeServerPaymentMode(paymentMode)
            val req = com.digitalchopda.shared.network.ApiUpdatePaymentRequest(
                amount = amount,
                paymentMode = normalizedMode,
                referenceNo = referenceNo ?: "",
                paidAt = paidAt,
                notes = notes ?: ""
            )
            val res = api.updatePayment(serverPaymentId, req)
            if (res.isSuccessful && res.body() != null) {
                val existingLocal = db.paymentDao().getPaymentByServerId(serverPaymentId)
                if (existingLocal != null) {
                    val amtDelta = amount - existingLocal.amount
                    db.runInWriteTransaction {
                        db.paymentDao().updateLocalPaymentByServerId(
                            serverPaymentId = serverPaymentId,
                            amount = amount,
                            paymentMode = normalizedMode,
                            receiptNumber = existingLocal.receiptNumber,
                            referenceNo = referenceNo?.trim()?.ifBlank { null },
                            notes = notes?.trim()?.ifBlank { null }
                        )
                        val localCustId = existingLocal.customerId
                        if (kotlin.math.abs(amtDelta) > 0.001 && localCustId != null && localCustId > 0L) {
                            val balDelta = if (existingLocal.isJama) -amtDelta else amtDelta
                            db.customerDao().updateBalance(localCustId, balDelta)
                        }
                    }
                }
                Result.success(res.body()!!)
            } else {
                val errMsg = extractApiError(res.errorBodyText(), "Payment update failed (${res.code()})")
                Result.failure(IllegalStateException(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteKhataTransaction(transactionId: Long): Result<Unit> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to delete Khata entry"))
        return try {
            val res = api.deleteKhataTransaction(transactionId)
            if (res.isSuccessful) Result.success(Unit)
            else {
                val errMsg = extractApiError(res.errorBodyText(), "Failed to delete Khata entry (${res.code()})")
                Result.failure(IllegalStateException(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun resolveContactServerId(localOrServerId: Long): Long {
        return db.customerDao().getCustomerById(localOrServerId)?.serverContactId ?: localOrServerId
    }

    suspend fun updateKhataTransaction(
        transactionId: Long,
        amount: Double,
        entryType: String,
        particulars: String?,
        paymentMode: String?,
        notes: String?
    ): Result<Unit> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to edit Khata entry"))
        return try {
            val res = api.updateKhataTransaction(
                transactionId,
                com.digitalchopda.shared.network.ApiUpdateKhataTxRequest(
                    amount = amount,
                    entryType = entryType,
                    particulars = particulars,
                    paymentMode = paymentMode,
                    notes = notes
                )
            )
            if (res.isSuccessful) Result.success(Unit)
            else {
                val errMsg = extractApiError(res.errorBodyText(), "Failed to update Khata entry (${res.code()})")
                Result.failure(IllegalStateException(errMsg))
            }
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun fetchPortalPaymentSubmissions(status: String? = "pending_verification"): Result<List<com.digitalchopda.shared.network.ApiPortalPaymentSubmissionDto>> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline mode"))
        return try {
            val res = api.getPortalPaymentSubmissions(status)
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException("Failed to fetch submissions (${res.code()})"))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun reviewPortalPaymentSubmission(submissionId: Long, approve: Boolean, reason: String? = null): Result<Unit> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to review submission"))
        return try {
            val payload = mutableMapOf("action" to if (approve) "approve" else "reject")
            if (!reason.isNullOrBlank()) payload["rejection_reason"] = reason
            val res = api.reviewPortalPaymentSubmission(submissionId, payload)
            if (res.isSuccessful) Result.success(Unit)
            else {
                val errMsg = extractApiError(res.errorBodyText(), "Review failed (${res.code()})")
                Result.failure(IllegalStateException(errMsg))
            }
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun fetchCustomerUnpaidInvoices(serverCustomerId: Long): Result<List<com.digitalchopda.shared.network.ApiUnpaidInvoiceDto>> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline mode"))
        return try {
            val res = api.getCustomerUnpaidInvoices(serverCustomerId)
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException("Failed to load unpaid invoices (${res.code()})"))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun fetchCustomerAvailableCredits(serverCustomerId: Long): Result<com.digitalchopda.shared.network.ApiAvailableCreditsResponse> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline mode"))
        return try {
            val res = api.getCustomerAvailableCredits(serverCustomerId)
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException("Failed to load available credits (${res.code()})"))
        } catch (e: Exception) { Result.failure(e) }
    }

    private fun parseApiError(errBody: String?, fallback: String): String =
        extractApiError(errBody, fallback)

    suspend fun fetchCreditNoteDetail(serverCreditNoteId: Long): Result<com.digitalchopda.shared.network.ApiCreditNoteDto> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline mode"))
        return try {
            val res = api.getCreditNoteDetail(serverCreditNoteId)
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException("Failed to load credit note (${res.code()})"))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun applyCreditsToInvoice(
        serverOrderId: Long,
        allocations: List<Map<String, Any>>
    ): Result<Unit> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline mode"))
        return try {
            val res = api.applyCreditsToInvoice(
                serverOrderId,
                mapOf("use_applied_date" to false, "allocations" to allocations).toJsonElementMap()
            )
            if (res.isSuccessful) Result.success(Unit)
            else {
                val errBody = runCatching { res.errorBodyText() }.getOrNull()
                Result.failure(IllegalStateException(parseApiError(errBody, "Failed to apply credits (${res.code()})")))
            }
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun applyCreditNoteToInvoices(
        serverCreditNoteId: Long,
        allocations: List<Map<String, Any>>
    ): Result<Unit> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline mode"))
        return try {
            val res = api.applyCreditNoteToInvoices(
                serverCreditNoteId,
                mapOf("use_applied_date" to false, "allocations" to allocations).toJsonElementMap()
            )
            if (res.isSuccessful) Result.success(Unit)
            else {
                val errBody = runCatching { res.errorBodyText() }.getOrNull()
                Result.failure(IllegalStateException(parseApiError(errBody, "Failed to apply credit note (${res.code()})")))
            }
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun deleteOrArchiveCustomer(customerId: Long, archive: Boolean = false): Result<String> {
        return try {
            val cust = db.customerDao().getCustomerById(customerId)
                ?: return Result.failure(IllegalArgumentException("Party not found"))
            if (cust.serverContactId != null && cust.serverContactId > 0L && apiService != null) {
                val res = apiService.deleteContact(cust.serverContactId, if (archive) true else null)
                if (!res.isSuccessful) {
                    val errBody = try { res.errorBodyText() } catch (_: Exception) { null }
                    val errMsg = try {
                        if (!errBody.isNullOrBlank()) extractApiError(errBody, "") else ""
                    } catch (_: Exception) { "" }.ifBlank {
                        "Cannot delete party (HTTP ${res.code()}). You can archive it instead."
                    }
                    return Result.failure(IllegalStateException(errMsg))
                }
            }
            db.customerDao().deleteCustomer(customerId)
            Result.success(if (archive) "Party archived successfully" else "Party deleted successfully")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchPartyAddresses(partyId: Long): Result<List<com.digitalchopda.shared.network.ApiContactAddressDto>> {
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            val cust = db.customerDao().getCustomerById(partyId)
            fun buildLocalFallback(): List<com.digitalchopda.shared.network.ApiContactAddressDto> {
                if (cust == null) return emptyList()
                val out = mutableListOf<com.digitalchopda.shared.network.ApiContactAddressDto>()
                if (cust.address.isNotBlank() || cust.city.isNotBlank() || cust.state.isNotBlank() || cust.pincode.isNotBlank()) {
                    out.add(
                        com.digitalchopda.shared.network.ApiContactAddressDto(
                            id = -1L,
                            contactId = cust.serverContactId ?: cust.id,
                            addressType = "billing",
                            label = "Primary Billing",
                            attentionName = cust.name,
                            phone = cust.phone,
                            address = cust.address,
                            city = cust.city,
                            state = cust.state,
                            pincode = cust.pincode,
                            gstin = cust.gstin,
                            isDefaultBilling = true
                        )
                    )
                }
                if (cust.shippingAddress.isNotBlank() || cust.shippingCity.isNotBlank() || cust.shippingState.isNotBlank() || cust.shippingPincode.isNotBlank()) {
                    out.add(
                        com.digitalchopda.shared.network.ApiContactAddressDto(
                            id = -2L,
                            contactId = cust.serverContactId ?: cust.id,
                            addressType = "shipping",
                            label = "Primary Shipping",
                            attentionName = cust.shippingName.ifBlank { cust.name },
                            phone = cust.shippingPhone.ifBlank { cust.phone },
                            address = cust.shippingAddress,
                            city = cust.shippingCity,
                            state = cust.shippingState,
                            pincode = cust.shippingPincode,
                            isDefaultShipping = true
                        )
                    )
                }
                return out
            }
            try {
                val api = apiService ?: return@withContext Result.success(buildLocalFallback())
                val serverId = cust?.serverContactId?.takeIf { it > 0L }
                    ?: if (cust == null && partyId > 0L) partyId else 0L
                if (serverId <= 0L) {
                    return@withContext Result.success(buildLocalFallback())
                }
                val res = api.getContactAddresses(serverId)
                if (res.isSuccessful && res.body() != null) {
                    Result.success(res.body()!!)
                } else {
                    Result.success(buildLocalFallback())
                }
            } catch (_: Exception) {
                Result.success(buildLocalFallback())
            }
        }
    }

    suspend fun upsertPartyAddress(
        partyId: Long,
        addrId: Long?,
        request: com.digitalchopda.shared.network.ApiUpsertContactAddressRequest
    ): Result<com.digitalchopda.shared.network.ApiContactAddressDto> {
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            try {
                val api = apiService ?: return@withContext Result.failure(IllegalStateException("Network unavailable"))
                var cust = db.customerDao().getCustomerById(partyId)
                if (cust != null && (cust.serverContactId == null || cust.serverContactId <= 0L)) {
                    runCatching { syncPendingContacts(cust.companyId) }
                    cust = db.customerDao().getCustomerById(partyId)
                }
                val serverId = cust?.serverContactId?.takeIf { it > 0L }
                    ?: if (cust == null && partyId > 0L) partyId else 0L
                if (serverId <= 0L) {
                    return@withContext Result.failure(IllegalStateException("Party pending sync; saved for this bill"))
                }
                val res = if (addrId != null && addrId > 0L) {
                    api.updateContactAddress(serverId, addrId, request)
                } else {
                    api.createContactAddress(serverId, request)
                }
                if (res.isSuccessful && res.body() != null) {
                    val saved = res.body()!!
                    if (cust != null) {
                        var updatedCust = cust
                        if (saved.isDefaultBilling || (updatedCust.address.isBlank() && saved.addressType != "shipping")) {
                            updatedCust = updatedCust.copy(
                                address = saved.address?.trim().orEmpty().ifBlank { updatedCust.address },
                                city = saved.city?.trim().orEmpty().ifBlank { updatedCust.city },
                                state = saved.state?.trim().orEmpty().ifBlank { updatedCust.state },
                                pincode = saved.pincode?.trim().orEmpty().ifBlank { updatedCust.pincode },
                                gstin = saved.gstin?.trim()?.uppercase().orEmpty().ifBlank { updatedCust.gstin }
                            )
                        }
                        if (saved.isDefaultShipping || (updatedCust.shippingAddress.isBlank() && saved.addressType != "billing")) {
                            updatedCust = updatedCust.copy(
                                shippingName = saved.attentionName?.trim().orEmpty().ifBlank { updatedCust.shippingName },
                                shippingPhone = saved.phone?.trim().orEmpty().ifBlank { updatedCust.shippingPhone },
                                shippingAddress = saved.address?.trim().orEmpty().ifBlank { updatedCust.shippingAddress },
                                shippingCity = saved.city?.trim().orEmpty().ifBlank { updatedCust.shippingCity },
                                shippingState = saved.state?.trim().orEmpty().ifBlank { updatedCust.shippingState },
                                shippingPincode = saved.pincode?.trim().orEmpty().ifBlank { updatedCust.shippingPincode }
                            )
                        }
                        if (updatedCust != cust) {
                            runCatching { db.customerDao().updateCustomer(updatedCust) }
                        }
                    }
                    Result.success(saved)
                } else {
                    Result.failure(IllegalStateException(extractApiError(res.errorBodyText(), "Failed to save address (${res.code()})")))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun syncContactsWithServer(
        companyId: Long,
        serverContacts: List<com.digitalchopda.shared.network.ApiContactDto>? = null,
        force: Boolean = false,
        pruneMissing: Boolean = true
    ): Result<Int> {
        val api = apiService ?: return Result.failure(IllegalStateException("No network client"))
        return try {
            // First push any unsynced offline customers created locally
            try {
                syncPendingContacts(companyId)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                platformLog("w", "CustomerRepo", "Outbox flush before contacts fetch had errors: ${e.message}")
            }

            if (serverContacts == null && !force &&
                com.digitalchopda.shared.core.network.SyncCoordinator.wasRecentlyFastSynced(companyId, windowMs = 5_000L)
            ) {
                platformLog("d", "CustomerRepo", "syncContactsWithServer(company=$companyId) skipped (recent FastSync < 5s)")
                return Result.success(0)
            }

            val contacts: List<com.digitalchopda.shared.network.ApiContactDto> = if (serverContacts != null) {
                serverContacts
            } else {
                val res = api.getContacts()
                if (res.isSuccessful && res.body() != null) {
                    res.body()!!
                } else {
                    val detail = res.errorBodyText()?.takeIf { it.isNotBlank() }?.let { " ($it)" } ?: ""
                    val errMsg = "Failed to fetch contacts: ${res.code()}$detail"
                    platformLog("e", "CustomerRepo", errMsg)
                    return Result.failure(Exception(errMsg))
                }
            }
                val sourceLabel = if (serverContacts != null) "applied fast-sync" else "fetched"
                platformLog("i", "CustomerRepo", "syncContactsWithServer(company=$companyId) $sourceLabel ${contacts.size} contacts")
                val localCustomers = db.customerDao().getCustomersSync(companyId)
                val byServerId = localCustomers.filter { it.serverContactId != null }.associateBy { it.serverContactId }
                // Migration 079: Multi-party shared phone numbers — only match unlinked local rows by (name, phone)
                // so two distinct parties sharing one phone number never overwrite each other.
                val unlinkedByNameAndPhone = localCustomers
                    .filter { it.serverContactId == null }
                    .associateBy { "${it.name.trim().lowercase()}|${com.digitalchopda.shared.util.PhoneSanitizer.normalize(it.phone)}" }

                db.runInWriteTransaction {
                    for (c in contacts) {
                        val safePhone = c.phone.orEmpty()
                        val normPhone = com.digitalchopda.shared.util.PhoneSanitizer.normalize(safePhone)
                        val cNameKey = "${(c.name ?: "").trim().lowercase()}|$normPhone"
                        val existing = byServerId[c.id]
                            ?: unlinkedByNameAndPhone[cNameKey]
                        val openingBal = c.openingBalance ?: existing?.openingBalance ?: 0.0
                        val defaultOpening = if (c.openingBalanceType?.equals("to_receive", ignoreCase = true) == true) openingBal else if (c.openingBalanceType?.equals("to_pay", ignoreCase = true) == true) -openingBal else 0.0
                        val resolvedBalance = c.outstanding ?: c.balance ?: existing?.serverOutstanding ?: existing?.balance ?: defaultOpening
                        val entity = CustomerEntity(
                            id = existing?.id ?: 0,
                            companyId = companyId,
                            name = c.name?.takeIf { it.isNotBlank() } ?: "Contact $safePhone",
                            phone = safePhone,
                            gstin = c.gstin ?: "",
                            pan = c.pan ?: "",
                            balance = resolvedBalance,
                            address = c.billingAddress ?: c.city ?: "",
                            city = c.city ?: "",
                            state = c.state ?: "",
                            creditLimit = c.creditLimit ?: 0.0,
                            openingBalance = openingBal,
                            openingBalanceType = c.openingBalanceType ?: if (resolvedBalance >= 0) "to_receive" else "to_pay",
                            partyType = c.partyType ?: "customer",
                            partyTag = c.partyTag ?: "Active Party",
                            email = c.email ?: existing?.email ?: "",
                            pincode = c.pincode ?: existing?.pincode ?: "",
                            shippingName = c.shippingName ?: existing?.shippingName ?: "",
                            shippingPhone = c.shippingPhone ?: existing?.shippingPhone ?: "",
                            shippingAddress = c.shippingAddress ?: existing?.shippingAddress ?: "",
                            shippingCity = c.shippingCity ?: existing?.shippingCity ?: "",
                            shippingState = c.shippingState ?: existing?.shippingState ?: "",
                            shippingPincode = c.shippingPincode ?: existing?.shippingPincode ?: "",
                            creditPeriodDays = c.creditPeriodDays ?: existing?.creditPeriodDays ?: 30,
                            overdueInterestRate = c.overdueInterestRate ?: existing?.overdueInterestRate ?: 0.0,
                            serverContactId = c.id,
                            clientReferenceId = existing?.clientReferenceId ?: generateUuid(),
                            serverOutstanding = resolvedBalance
                        )
                        db.customerDao().insertCustomer(entity)
                    }

                    // 🧹 Authoritative Reconciliation: Prune stale or reseeded parties ONLY on full non-delta snapshots
                    val isTruncatedFastSync = serverContacts != null && contacts.size >= 5000
                    if (pruneMissing && !isTruncatedFastSync) {
                        val remoteServerIds = contacts.map { it.id }.toSet()
                        val currentLocal = db.customerDao().getCustomersSync(companyId)
                        val stale = currentLocal.filter { it.serverContactId != null && it.serverContactId !in remoteServerIds }
                        for (s in stale) {
                            db.customerDao().deleteCustomer(s.id)
                        }
                    }

                    // Deduplicate local records sharing the same serverContactId
                    val remaining = db.customerDao().getCustomersSync(companyId)
                    val groupedByServerId = remaining.filter { it.serverContactId != null }.groupBy { it.serverContactId!! }
                    for ((_, duplicates) in groupedByServerId) {
                        if (duplicates.size > 1) {
                            val sorted = duplicates.sortedByDescending { it.id }
                            for (dup in sorted.drop(1)) {
                                db.customerDao().deleteCustomer(dup.id)
                            }
                        }
                    }
                }
                com.digitalchopda.shared.core.network.SyncCoordinator.markSynced("contacts:$companyId")
                Result.success(contacts.size)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            platformLog("e", "CustomerRepo", "${"syncContactsWithServer failed for company=$companyId"}: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun syncContactsPage(
        companyId: Long,
        page: Int = 1,
        limit: Int = 50
    ): Result<Pair<Int, Boolean>> {
        val api = apiService ?: return Result.failure(IllegalStateException("No network client"))
        return try {
            val res = api.getContacts(page = page, limit = limit)
            if (res.isSuccessful && res.body() != null) {
                val rows = res.body()!!
                val hasMore = res.header("X-Has-More")?.equals("true", ignoreCase = true) == true
                syncContactsWithServer(companyId, serverContacts = rows, force = true, pruneMissing = false)
                Result.success(rows.size to hasMore)
            } else {
                Result.failure(Exception("Failed to fetch contacts page $page: ${res.code()}"))
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun recordPaymentOut(
        companyId: Long,
        partyId: Long,
        amount: Double,
        paymentMode: String,
        referenceNo: String,
        notes: String,
        purchaseId: Long? = null,
        paidAt: String? = null,
        treasuryAccountId: Long? = null,
        allocations: List<ApiPurchaseAllocationItemDto>? = null
    ): Result<Long> {
        return try {
            val id = db.runInWriteTransaction {
                val customer = db.customerDao().getCustomerById(partyId)
                val supplier = if (customer == null) db.supplierDao().getSupplierById(partyId) else null

                if (customer == null && supplier == null) {
                    throw IllegalArgumentException("Party not found")
                }

                val phone = customer?.phone ?: supplier?.phone ?: ""
                val name = customer?.name ?: supplier?.name ?: "Supplier"

                // Reduce balance / debt
                if (customer != null) {
                    db.customerDao().updateBalance(partyId, amount)
                } else if (supplier != null) {
                    db.supplierDao().updateBalance(partyId, -amount)
                }

                var matchedPurchaseNo = ""
                var resolvedServerPurchaseId: Long? = null
                if (purchaseId != null) {
                    val pur = db.purchaseDao().getPurchaseById(purchaseId)
                    if (pur != null) {
                        matchedPurchaseNo = pur.purchaseNumber
                        resolvedServerPurchaseId = pur.serverPurchaseId?.takeIf { it > 0L }
                        val nextPaidAmount = (pur.paidAmount + amount).coerceAtMost(pur.grandTotal)
                        val nextStatus = if (nextPaidAmount >= pur.grandTotal - 0.01) "paid" else "partially_paid"
                        db.purchaseDao().updatePurchase(
                            pur.copy(
                                paidAmount = nextPaidAmount,
                                paymentStatus = nextStatus
                            )
                        )
                    }
                }

                val resolvedPaidAtMs = paidAt?.trim()?.takeIf { it.isNotBlank() }?.let {
                    com.digitalchopda.shared.platformParseIsoMillis(it)
                }
                val encodedAllocations = allocations?.takeIf { it.isNotEmpty() }?.let { list ->
                    runCatching {
                        com.digitalchopda.shared.network.ChopdaHttpClient.jsonConfig.encodeToString(
                            kotlinx.serialization.builtins.ListSerializer(ApiPurchaseAllocationItemDto.serializer()),
                            list
                        )
                    }.getOrNull()
                }
                val payment = PaymentEntity(
                    companyId = companyId,
                    customerId = partyId,
                    customerPhone = phone,
                    customerName = name,
                    purchaseId = resolvedServerPurchaseId ?: purchaseId,
                    invoiceNumber = matchedPurchaseNo,
                    amount = amount,
                    isJama = false, // Debit: You Gave money
                    isSettlement = purchaseId != null || !allocations.isNullOrEmpty(),
                    paymentMode = normalizeServerPaymentMode(paymentMode),
                    treasuryAccountId = treasuryAccountId,
                    receiptNumber = "PAY-${currentEpochMillis() % 100000}",
                    referenceNo = referenceNo.ifBlank { null },
                    paidAtEpochMs = resolvedPaidAtMs,
                    notes = notes.ifBlank { "Supplier Payment Out" },
                    allocationsJson = encodedAllocations,
                    syncStatus = "PENDING_SYNC"
                )
                db.paymentDao().insertPayment(payment)
            }
            if (id > 0 && apiService != null) {
                val rejectionErr: String? = withContext(Dispatchers.Default) {
                    try {
                        val pmt = db.paymentDao().getPaymentById(id)
                        db.paymentDao().updateSyncStatus(id, "SYNCING")
                        val customer = db.customerDao().getCustomerById(partyId)
                        val supplier = if (customer == null) db.supplierDao().getSupplierById(partyId) else null
                        val resolvedContactId = customer?.serverContactId
                        val resolvedServerPurchaseId = if (purchaseId != null) {
                            db.purchaseDao().getPurchaseById(purchaseId)?.serverPurchaseId?.takeIf { it > 0L }
                        } else null
                        val payoutReq = ApiPaymentOutRequest(
                            contactId = resolvedContactId,
                            phone = (customer?.phone ?: supplier?.phone)?.ifBlank { null },
                            name = (customer?.name ?: supplier?.name)?.ifBlank { null },
                            amount = amount,
                            paymentMode = normalizeServerPaymentMode(paymentMode),
                            purchaseId = resolvedServerPurchaseId,
                            treasuryAccountId = treasuryAccountId,
                            referenceNo = referenceNo.ifBlank { null },
                            notes = notes.ifBlank { "Supplier Payment Out" },
                            paidAt = paidAt?.ifBlank { null },
                            clientReferenceId = pmt?.clientReferenceId,
                            allocations = allocations?.takeIf { it.isNotEmpty() } ?: if (resolvedServerPurchaseId != null) {
                                listOf(
                                    ApiPurchaseAllocationItemDto(
                                        purchaseId = resolvedServerPurchaseId,
                                        amount = amount,
                                        notes = notes.ifBlank { null }
                                    )
                                )
                            } else null
                        )
                        val res = apiService.createPaymentOut(payoutReq, businessIdOverride = companyId)
                        if (res.isSuccessful && res.body() != null) {
                            val body = res.body()!!
                            db.paymentDao().markSynced(
                                id = id,
                                serverId = body.id ?: 0L,
                                receiptNumber = body.voucherNumber ?: body.receiptNumber ?: referenceNo.ifBlank { "OUT-$id" },
                                syncStatus = "SYNCED"
                            )
                        } else if (res.code() in 400..499 && res.code() !in listOf(401, 408, 429)) {
                            val errMsg = extractApiError(
                                res.errorBodyText() ?: "{}",
                                "Payment rejected by server (${res.code()})"
                            )
                            db.runInWriteTransaction {
                                val c = db.customerDao().getCustomerById(partyId)
                                val s = if (c == null) db.supplierDao().getSupplierById(partyId) else null
                                if (c != null) {
                                    db.customerDao().updateBalance(partyId, -amount)
                                } else if (s != null) {
                                    db.supplierDao().updateBalance(partyId, amount)
                                }
                                if (purchaseId != null) {
                                    val pur = db.purchaseDao().getPurchaseById(purchaseId)
                                    if (pur != null) {
                                        val revertedPaid = (pur.paidAmount - amount).coerceAtLeast(0.0)
                                        val revertedStatus = when {
                                            revertedPaid >= pur.grandTotal - 0.01 -> "paid"
                                            revertedPaid > 0.01 -> "partially_paid"
                                            else -> "unpaid"
                                        }
                                        db.purchaseDao().updatePurchase(
                                            pur.copy(paidAmount = revertedPaid, paymentStatus = revertedStatus)
                                        )
                                    }
                                }
                                db.paymentDao().deletePayment(id)
                            }
                            return@withContext errMsg
                        } else {
                            db.paymentDao().updateSyncStatus(id, "PENDING_SYNC")
                        }
                    } catch (e: Exception) {
                        platformLog("e", "CustomerRepo", "Failed immediate payment out sync: ${e.message}")
                        db.paymentDao().updateSyncStatus(id, "PENDING_SYNC")
                    }
                    null
                }
                if (rejectionErr != null) {
                    return Result.failure(IllegalStateException(rejectionErr))
                }
            }
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun recordKhataGive(
        companyId: Long,
        partyId: Long,
        amount: Double,
        paymentMode: String,
        particulars: String,
        notes: String
    ): Result<Long> {
        return try {
            val customer = db.customerDao().getCustomerById(partyId)
                ?: return Result.failure(IllegalArgumentException("Customer not found"))
            val srvContactId = customer.serverContactId?.takeIf { it > 0L }
            val clientRefId = generateUuid()
            if (srvContactId != null && apiService != null) {
                val res = withContext(Dispatchers.Default) {
                    apiService.createKhataTransaction(
                        com.digitalchopda.shared.network.ApiCreateKhataTransactionRequest(
                            contactId = srvContactId,
                            entryType = "debit",
                            amount = amount,
                            particulars = particulars.ifBlank { "Credit Given (- Give)" },
                            paymentMode = normalizeServerPaymentMode(paymentMode),
                            notes = notes.ifBlank { null },
                            clientReferenceId = clientRefId
                        )
                    )
                }
                if (!res.isSuccessful) {
                    val err = try { extractApiError(res.errorBodyText() ?: "{}", "Failed to record khata debit (${res.code()})") } catch (_: Exception) { "Failed to record khata debit (${res.code()})" }
                    return Result.failure(IllegalStateException(err))
                }
                db.runInWriteTransaction {
                    db.customerDao().updateBalance(partyId, amount)
                }
                return Result.success(res.body()?.id ?: 0L)
            }
            recordPayment(
                companyId = companyId,
                customerId = partyId,
                amount = amount,
                isJama = false,
                paymentMode = paymentMode,
                notes = notes.ifBlank { particulars.ifBlank { "Credit Given (- Give)" } }
            ).let { Result.success(it) }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

class QuotationRepository(
    private val db: ChopdaDatabase,
    val apiService: ChopdaApiService? = null
) {
    fun getQuotationsForCompany(companyId: Long): Flow<List<QuotationEntity>> {
        return db.quotationDao().getQuotationsForCompany(companyId)
    }

    fun getRecentQuotationsForCompany(companyId: Long, limit: Int = 250): Flow<List<QuotationEntity>> {
        return db.quotationDao().getRecentQuotationsForCompany(companyId, limit)
    }

    fun getQuotationsForCustomer(companyId: Long, phone: String, name: String): Flow<List<QuotationEntity>> {
        return db.quotationDao().getQuotationsForCustomer(companyId, phone, name)
    }

    suspend fun getQuotationById(id: Long): QuotationEntity? {
        return db.quotationDao().getQuotationById(id)
    }

    suspend fun getQuotationByNumber(companyId: Long, quotationNumber: String): QuotationEntity? {
        return db.quotationDao().getQuotationByNumber(companyId, quotationNumber)
    }

    suspend fun getQuotationByNumberAndType(companyId: Long, quotationNumber: String, docType: String): QuotationEntity? {
        val normType = if (docType.equals("proforma", ignoreCase = true)) "proforma" else "quotation"
        return db.quotationDao().getQuotationByNumberAndType(companyId, quotationNumber, normType)
    }

    suspend fun getQuotationCount(companyId: Long): Int {
        return db.quotationDao().getQuotationCount(companyId)
    }

    suspend fun getNextQuotationNumber(companyId: Long, docType: String = "quotation"): String {
        val normalized = if (docType.equals("proforma", ignoreCase = true)) "proforma" else "quotation"
        val api = apiService
        if (api != null) {
            try {
                val res = api.getNextQuotationNumber(normalized)
                if (res.isSuccessful && res.body() != null) {
                    val raw = res.body()!!.suggestedNumber.trim()
                    if (raw.isNotBlank()) {
                        return if (normalized == "proforma") {
                            if (raw.startsWith("PI-", ignoreCase = true)) raw else "PI-${raw.padStart(4, '0')}"
                        } else {
                            if (raw.startsWith("EST-", ignoreCase = true)) raw else "EST-${raw.padStart(4, '0')}"
                        }
                    }
                }
            } catch (_: Exception) {}
        }
        val count = db.quotationDao().getQuotationCount(companyId)
        val prefix = if (normalized == "proforma") "PI" else "EST"
        return "$prefix-${(count + 1).toString().padStart(4, '0')}"
    }

    suspend fun createQuotation(quotation: QuotationEntity): Long {
        return db.quotationDao().insertQuotation(quotation)
    }

    suspend fun updateQuotation(quotation: QuotationEntity) {
        db.quotationDao().updateQuotation(quotation)
    }

    suspend fun updateStatus(id: Long, status: String) {
        db.quotationDao().updateStatus(id, status)
    }

    suspend fun updateQuotationStatusRemote(localId: Long, serverQuotationId: Long?, status: String): Result<Unit> {
        val api = apiService
        return try {
            if (api != null && serverQuotationId != null && serverQuotationId > 0L) {
                val res = api.updateQuotationStatus(serverQuotationId, mapOf("status" to status))
                if (!res.isSuccessful) {
                    val errMsg = extractApiError(res.errorBodyText(), "Status update failed (${res.code()})")
                    return Result.failure(IllegalStateException(errMsg))
                }
            }
            db.quotationDao().updateStatus(localId, status.uppercase())
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun updateSyncStatus(id: Long, syncStatus: String) {
        db.quotationDao().updateSyncStatus(id, syncStatus)
    }

    suspend fun updateServerQuotationIdAndSyncStatus(id: Long, serverQuotationId: Long, syncStatus: String) {
        db.quotationDao().updateServerQuotationIdAndSyncStatus(id, serverQuotationId, syncStatus)
    }

    suspend fun syncPendingQuotations(): Int {
        val api = apiService ?: return 0
        val pending = db.quotationDao().getPendingSyncQuotations()
        var syncedCount = 0
        var transientFailures = 0
        var lastTransientError: String? = null
        for (q in pending) {
            try {
                val parsedItems = com.digitalchopda.shared.core.document.DocumentItemParser.parseLineItems(
                    itemsJson = q.itemsJson,
                    itemsSummary = q.itemsSummary,
                    defaultSubtotal = q.subtotal
                )
                val itemsReq = if (parsedItems.isNotEmpty()) {
                    parsedItems.toApiQuotationItemRequests()
                } else {
                    val inferredGstRate = if (q.subtotal > 0.01 && q.taxAmount > 0.01) {
                        kotlin.math.round((q.taxAmount / q.subtotal) * 100.0)
                    } else 0.0
                    listOf(
                        ApiQuotationItemRequest(
                            productName = q.itemsSummary.ifBlank { "Quotation Item" },
                            quantity = 1.0,
                            rate = q.subtotal,
                            gstRate = inferredGstRate,
                            unit = "PCS"
                        )
                    )
                }
                val req = ApiQuotationRequest(
                    phone = q.customerPhone.ifBlank { "9999999999" },
                    name = q.customerName.ifBlank { "Customer / Prospect" },
                    billingAddress = q.billingAddress?.ifBlank { null },
                    billingCity = q.billingCity?.ifBlank { null },
                    billingState = q.billingState?.ifBlank { null },
                    billingPincode = q.billingPincode?.ifBlank { null },
                    shippingAddress = q.shippingAddress?.ifBlank { null },
                    shippingCity = q.shippingCity?.ifBlank { null },
                    shippingState = q.shippingState?.ifBlank { null },
                    shippingPincode = q.shippingPincode?.ifBlank { null },
                    quotationDate = q.quotationDate?.ifBlank { null },
                    items = itemsReq,
                    termsAndConditions = "Standard commercial terms apply. Valid for 15 days from issue date.",
                    docType = q.docType,
                    proformaNumber = q.proformaNumber ?: if (q.docType == "proforma") q.quotationNumber else null,
                    discountType = q.discountType,
                    discountMode = q.discountMode,
                    discountValue = q.discountValue,
                    discountAmount = q.discountAmount,
                    isDiscountBeforeTax = q.isDiscountBeforeTax,
                    clientReferenceId = q.clientReferenceId.ifBlank { null }
                )
                val res = api.createQuotation(req, businessIdOverride = q.companyId)
                if (res.isSuccessful && res.body() != null) {
                    val srvId = res.body()!!.id
                    db.quotationDao().updateServerQuotationIdAndSyncStatus(q.id, srvId, "SYNCED")
                    syncedCount++
                } else if (res.code() in 400..499 && res.code() !in listOf(401, 408, 429)) {
                    val errMsg = extractApiError(res.errorBodyText(), "Rejected by server (HTTP ${res.code()})")
                    platformLog("e", "QuotationRepo", "Permanent rejection syncing quotation ${q.quotationNumber} (HTTP ${res.code()}): $errMsg")
                    db.quotationDao().updateSyncStatus(q.id, "FAILED")
                } else {
                    val errMsg = extractApiError(res.errorBodyText(), "HTTP ${res.code()}")
                    platformLog("w", "QuotationRepo", "Transient failure syncing quotation ${q.quotationNumber} (code=${res.code()}): $errMsg")
                    transientFailures++
                    lastTransientError = errMsg
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                platformLog("w", "QuotationRepo", "Transient error syncing quotation ${q.quotationNumber}: ${e.message}")
                transientFailures++
                lastTransientError = e.message
            }
        }
        if (transientFailures > 0) {
            throw IllegalStateException("Pending quotation sync deferred ($transientFailures failed: ${lastTransientError ?: "network unavailable"})")
        }
        return syncedCount
    }

    suspend fun syncQuotationById(localId: Long): Result<QuotationEntity> {
        val api = apiService ?: return Result.failure(IllegalStateException("No network client configured"))
        val q = db.quotationDao().getQuotationById(localId)
            ?: return Result.failure(IllegalArgumentException("Quotation with ID $localId not found"))
        if (q.serverQuotationId != null && q.serverQuotationId > 0L) {
            return Result.success(q)
        }
        return try {
            val parsedItems = com.digitalchopda.shared.core.document.DocumentItemParser.parseLineItems(
                itemsJson = q.itemsJson,
                itemsSummary = q.itemsSummary,
                defaultSubtotal = q.subtotal
            )
            val itemsReq = if (parsedItems.isNotEmpty()) {
                parsedItems.toApiQuotationItemRequests()
            } else {
                listOf(
                    ApiQuotationItemRequest(
                        productName = q.itemsSummary.ifBlank { "Quotation Item" },
                        quantity = 1.0,
                        rate = q.subtotal,
                        gstRate = 18.0,
                        unit = "PCS"
                    )
                )
            }
            val req = ApiQuotationRequest(
                phone = q.customerPhone.ifBlank { "9999999999" },
                name = q.customerName.ifBlank { "Customer / Prospect" },
                billingAddress = q.billingAddress?.ifBlank { null },
                billingCity = q.billingCity?.ifBlank { null },
                billingState = q.billingState?.ifBlank { null },
                billingPincode = q.billingPincode?.ifBlank { null },
                shippingAddress = q.shippingAddress?.ifBlank { null },
                shippingCity = q.shippingCity?.ifBlank { null },
                shippingState = q.shippingState?.ifBlank { null },
                shippingPincode = q.shippingPincode?.ifBlank { null },
                quotationDate = q.quotationDate?.ifBlank { null },
                items = itemsReq,
                termsAndConditions = "Standard commercial terms apply. Valid for 15 days from issue date.",
                docType = q.docType,
                proformaNumber = q.proformaNumber ?: if (q.docType == "proforma") q.quotationNumber else null,
                discountType = q.discountType,
                discountMode = q.discountMode,
                discountValue = q.discountValue,
                discountAmount = q.discountAmount,
                isDiscountBeforeTax = q.isDiscountBeforeTax
            )
            val res = api.createQuotation(req)
            if (res.isSuccessful && res.body() != null) {
                val srvId = res.body()!!.id
                db.quotationDao().updateServerQuotationIdAndSyncStatus(q.id, srvId, "SYNCED")
                Result.success(q.copy(serverQuotationId = srvId, syncStatus = "SYNCED"))
            } else {
                Result.failure(Exception("Server returned ${res.code()}: ${res.errorBodyText()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun syncQuotationsWithServer(
        companyId: Long,
        serverQuotations: List<com.digitalchopda.shared.network.ApiQuotationDto>? = null,
        pruneMissing: Boolean = true
    ): Result<Int> {
        val api = apiService ?: return Result.success(0)
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            try {
                // Flush pending local outbox first
                try {
                    syncPendingQuotations()
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (e: Exception) {
                    platformLog("w", "QuotationRepo", "${"Outbox flush before quotation fetch had errors"}: ${e.message}")
                }

                val remoteQuotations: List<com.digitalchopda.shared.network.ApiQuotationDto> = if (serverQuotations != null) {
                    serverQuotations
                } else {
                    val res = api.getQuotations(limit = 200)
                    if (!res.isSuccessful || res.body() == null) {
                        return@withContext Result.failure(Exception("Failed to fetch quotations: ${res.code()}"))
                    }
                    res.body()!!
                }
                var syncedCount = 0
                db.runInWriteTransaction {
                    val localQuotations = db.quotationDao().getAllQuotationsSync(companyId)
                    val byServerId = localQuotations.filter { it.serverQuotationId != null }.associateBy { it.serverQuotationId!! }
                    val byNumber = localQuotations.associateBy { it.quotationNumber }
                    val remoteServerIds = HashSet<Long>(remoteQuotations.size)

                    for (q in remoteQuotations) {
                        val qBizId = q.businessId ?: companyId
                        if (qBizId != companyId) {
                            continue
                        }
                        remoteServerIds.add(q.id)
                        val resolvedDocType = q.docType?.lowercase()?.takeIf { it == "proforma" || it == "quotation" } ?: "quotation"
                        val quoteNumber = q.proformaNumber?.takeIf { it.isNotBlank() }
                            ?: q.quotationNumber
                            ?: if (resolvedDocType == "proforma") "PI-${q.id.toString().padStart(4, '0')}" else "QT-${q.id.toString().padStart(4, '0')}"
                        val custName = q.billToName ?: "Customer"
                        val custMobile = q.billToMobile ?: q.billToPhone ?: ""
                        val existing = byServerId[q.id] ?: byNumber[quoteNumber]
                        val subTot = q.subtotal ?: existing?.subtotal ?: 0.0
                        val taxTot = q.taxAmount ?: existing?.taxAmount ?: 0.0
                        val grandTot = q.totalAmount ?: existing?.grandTotal ?: (subTot + taxTot)
                        val statusStr = q.status?.uppercase() ?: existing?.status ?: "PENDING"
                        val createdAtMillis = com.digitalchopda.shared.util.DateTimeUtils
                            .parseIsoDateToMillis(q.createdAt ?: q.quotationDate)
                            .takeIf { it > 0L }
                            ?: existing?.createdAt
                            ?: com.digitalchopda.shared.currentEpochMillis()
                        val acceptedAtMillis = q.acceptedAt?.let { com.digitalchopda.shared.util.DateTimeUtils.parseIsoDateToMillis(it) }
                        val declinedAtMillis = q.declinedAt?.let { com.digitalchopda.shared.util.DateTimeUtils.parseIsoDateToMillis(it) }
                        val mappedLineItems = q.items.orEmpty().mapIndexed { idx, qi ->
                            com.digitalchopda.shared.domain.model.LineItem(
                                itemId = (idx + 1).toLong(),
                                sku = qi.hsnCode.orEmpty(),
                                title = qi.productName,
                                unitPrice = qi.rate,
                                quantity = qi.quantity.coerceAtLeast(0.001),
                                gstRatePercent = qi.gstRate,
                                isTaxIncluded = qi.isTaxIncluded,
                                discountPercent = qi.discountPercent,
                                discountAmount = qi.discountAmount,
                                discountMode = qi.discountMode.ifBlank { if (qi.discountAmount > 0.0 && qi.discountPercent <= 0.0) "amount" else "percent" },
                                unit = qi.unit.ifBlank { "PCS" }
                            )
                        }
                        val parsedSummary = if (mappedLineItems.isNotEmpty()) {
                            mappedLineItems.joinToString(", ") { "${it.title} (x${com.digitalchopda.shared.domain.model.formatQuantity(it.quantity)})" }
                        } else {
                            existing?.itemsSummary ?: "Quotation line items"
                        }
                        val parsedJson = if (mappedLineItems.isNotEmpty()) {
                            com.digitalchopda.shared.core.document.DocumentItemParser.toJson(mappedLineItems)
                        } else {
                            existing?.itemsJson ?: ""
                        }
                        if (existing != null) {
                            db.quotationDao().updateQuotation(
                                existing.copy(
                                    docType = resolvedDocType,
                                    proformaNumber = q.proformaNumber ?: existing.proformaNumber,
                                    customerName = custName,
                                    customerPhone = custMobile,
                                    itemsSummary = parsedSummary,
                                    itemsJson = parsedJson,
                                    subtotal = subTot,
                                    taxAmount = taxTot,
                                    grandTotal = grandTot,
                                    status = statusStr,
                                    acceptedAt = acceptedAtMillis ?: existing.acceptedAt,
                                    declinedAt = declinedAtMillis ?: existing.declinedAt,
                                    declinedReason = q.declinedReason ?: existing.declinedReason,
                                    discountType = q.discountType ?: existing.discountType,
                                    discountMode = q.discountMode ?: existing.discountMode,
                                    discountValue = q.discountValue ?: existing.discountValue,
                                    discountAmount = q.discountAmount ?: existing.discountAmount,
                                    isDiscountBeforeTax = q.isDiscountBeforeTax ?: existing.isDiscountBeforeTax,
                                    quotationDate = q.quotationDate?.take(10) ?: existing.quotationDate,
                                    billingAddress = q.billingAddress ?: existing.billingAddress,
                                    billingCity = q.billingCity ?: existing.billingCity,
                                    billingState = q.billingState ?: existing.billingState,
                                    billingPincode = q.billingPincode ?: existing.billingPincode,
                                    shippingAddress = q.shippingAddress ?: existing.shippingAddress,
                                    shippingCity = q.shippingCity ?: existing.shippingCity,
                                    shippingState = q.shippingState ?: existing.shippingState,
                                    shippingPincode = q.shippingPincode ?: existing.shippingPincode,
                                    serverQuotationId = q.id,
                                    syncStatus = "SYNCED",
                                    createdAt = if (createdAtMillis > 0L) createdAtMillis else existing.createdAt
                                )
                            )
                        } else {
                            db.quotationDao().insertQuotation(
                                QuotationEntity(
                                    companyId = companyId,
                                    quotationNumber = quoteNumber,
                                    docType = resolvedDocType,
                                    proformaNumber = q.proformaNumber,
                                    customerName = custName,
                                    customerPhone = custMobile,
                                    itemsSummary = parsedSummary,
                                    itemsJson = parsedJson,
                                    subtotal = subTot,
                                    taxAmount = taxTot,
                                    grandTotal = grandTot,
                                    status = statusStr,
                                    acceptedAt = acceptedAtMillis,
                                    declinedAt = declinedAtMillis,
                                    declinedReason = q.declinedReason,
                                    discountType = q.discountType ?: "none",
                                    discountMode = q.discountMode ?: "percent",
                                    discountValue = q.discountValue ?: 0.0,
                                    discountAmount = q.discountAmount ?: 0.0,
                                    isDiscountBeforeTax = q.isDiscountBeforeTax ?: true,
                                    quotationDate = q.quotationDate?.take(10),
                                    billingAddress = q.billingAddress,
                                    billingCity = q.billingCity,
                                    billingState = q.billingState,
                                    billingPincode = q.billingPincode,
                                    shippingAddress = q.shippingAddress,
                                    shippingCity = q.shippingCity,
                                    shippingState = q.shippingState,
                                    shippingPincode = q.shippingPincode,
                                    serverQuotationId = q.id,
                                    syncStatus = "SYNCED",
                                    createdAt = createdAtMillis
                                )
                            )
                        }
                        syncedCount++
                    }

                    val isTruncatedFastSync = remoteQuotations.size >= 200
                    if (pruneMissing && !isTruncatedFastSync) {
                        for (sq in localQuotations) {
                            if (sq.companyId == companyId && sq.serverQuotationId != null && sq.serverQuotationId !in remoteServerIds) {
                                db.quotationDao().deleteQuotation(sq.id)
                            }
                        }
                    }

                    val grouped = localQuotations
                        .filter { it.serverQuotationId != null && it.serverQuotationId in remoteServerIds }
                        .groupBy { it.serverQuotationId!! }
                    for ((_, duplicates) in grouped) {
                        if (duplicates.size > 1) {
                            for (dup in duplicates.sortedByDescending { it.id }.drop(1)) {
                                db.quotationDao().deleteQuotation(dup.id)
                            }
                        }
                    }
                }

                com.digitalchopda.shared.core.network.SyncCoordinator.markSynced("quotations:$companyId")
                Result.success(syncedCount)
            } catch (e: Exception) {
                platformLog("e", "QuotationRepository", "${"Error syncing quotations from server"}: ${e.message}")
                Result.failure(e)
            }
        }
    }

    var lastQuotationsPageHasMore: Boolean? = null
        private set

    suspend fun fetchQuotationsPage(
        companyId: Long,
        docType: String? = null,
        status: String? = null,
        contactId: Long? = null,
        dateFrom: String? = null,
        dateTo: String? = null,
        query: String? = null,
        page: Int = 1,
        limit: Int = 50
    ): Result<List<QuotationEntity>> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline mode"))
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            try {
                val res = api.getQuotations(
                    query = query,
                    docType = docType,
                    status = status,
                    contactId = contactId,
                    dateFrom = dateFrom,
                    dateTo = dateTo,
                    page = page,
                    limit = limit
                )
                if (!res.isSuccessful || res.body() == null) {
                    return@withContext Result.failure(IllegalStateException("Failed to fetch quotations (${res.code()})"))
                }
                val mapped = res.body()!!.filter { (it.businessId ?: companyId) == companyId }.map { q ->
                    val resolvedDocType = q.docType?.lowercase()?.takeIf { it == "proforma" || it == "quotation" } ?: "quotation"
                    val quoteNumber = q.proformaNumber?.takeIf { it.isNotBlank() }
                        ?: q.quotationNumber
                        ?: if (resolvedDocType == "proforma") "PI-${q.id.toString().padStart(4, '0')}" else "QT-${q.id.toString().padStart(4, '0')}"
                    val subTot = q.subtotal ?: 0.0
                    val taxTot = q.taxAmount ?: 0.0
                    val grandTot = q.totalAmount ?: (subTot + taxTot)
                    val mappedLineItems = q.items.orEmpty().mapIndexed { idx, qi ->
                        com.digitalchopda.shared.domain.model.LineItem(
                            itemId = (idx + 1).toLong(),
                            sku = qi.hsnCode.orEmpty(),
                            title = qi.productName,
                            unitPrice = qi.rate,
                            quantity = qi.quantity.coerceAtLeast(0.001),
                            gstRatePercent = qi.gstRate,
                            isTaxIncluded = qi.isTaxIncluded,
                            discountPercent = qi.discountPercent,
                            discountAmount = qi.discountAmount,
                            discountMode = qi.discountMode.ifBlank { if (qi.discountAmount > 0.0 && qi.discountPercent <= 0.0) "amount" else "percent" },
                            unit = qi.unit.ifBlank { "PCS" }
                        )
                    }
                    val parsedSummary = if (mappedLineItems.isNotEmpty()) {
                        mappedLineItems.joinToString(", ") { "${it.title} (x${com.digitalchopda.shared.domain.model.formatQuantity(it.quantity)})" }
                    } else "Quotation line items"
                    val parsedJson = if (mappedLineItems.isNotEmpty()) com.digitalchopda.shared.core.document.DocumentItemParser.toJson(mappedLineItems) else ""
                    QuotationEntity(
                        id = 0L,
                        companyId = companyId,
                        quotationNumber = quoteNumber,
                        docType = resolvedDocType,
                        proformaNumber = q.proformaNumber,
                        customerName = q.billToName ?: "Customer",
                        customerPhone = q.billToMobile ?: q.billToPhone ?: "",
                        itemsSummary = parsedSummary,
                        itemsJson = parsedJson,
                        subtotal = subTot,
                        taxAmount = taxTot,
                        grandTotal = grandTot,
                        status = q.status?.uppercase() ?: "PENDING",
                        acceptedAt = q.acceptedAt?.let { com.digitalchopda.shared.util.DateTimeUtils.parseIsoDateToMillis(it) },
                        declinedAt = q.declinedAt?.let { com.digitalchopda.shared.util.DateTimeUtils.parseIsoDateToMillis(it) },
                        declinedReason = q.declinedReason,
                        discountType = q.discountType ?: "none",
                        discountMode = q.discountMode ?: "percent",
                        discountValue = q.discountValue ?: 0.0,
                        discountAmount = q.discountAmount ?: 0.0,
                        isDiscountBeforeTax = q.isDiscountBeforeTax ?: true,
                        quotationDate = q.quotationDate?.take(10),
                        billingAddress = q.billingAddress,
                        billingCity = q.billingCity,
                        billingState = q.billingState,
                        billingPincode = q.billingPincode,
                        shippingAddress = q.shippingAddress,
                        shippingCity = q.shippingCity,
                        shippingState = q.shippingState,
                        shippingPincode = q.shippingPincode,
                        serverQuotationId = q.id,
                        syncStatus = "SYNCED",
                        createdAt = com.digitalchopda.shared.util.DateTimeUtils.parseIsoDateToMillis(q.createdAt ?: q.quotationDate)
                            .takeIf { it > 0L } ?: com.digitalchopda.shared.currentEpochMillis()
                    )
                }
                lastQuotationsPageHasMore = res.header("X-Has-More")?.equals("true", ignoreCase = true)
                Result.success(mapped)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun ensureQuotationCachedInRoom(companyId: Long, quotation: QuotationEntity): Long {
        if (quotation.id > 0L) return quotation.id
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            val all = db.quotationDao().getAllQuotationsSync(companyId)
            val existing = quotation.serverQuotationId?.let { srvId -> all.firstOrNull { it.serverQuotationId == srvId } }
                ?: all.firstOrNull { it.quotationNumber == quotation.quotationNumber }
            if (existing != null) {
                db.quotationDao().updateQuotation(quotation.copy(id = existing.id))
                existing.id
            } else {
                db.quotationDao().insertQuotation(quotation)
            }
        }
    }

    suspend fun convertQuotationToInvoice(
        quotationId: Long,
        companyId: Long,
        overrides: com.digitalchopda.shared.network.ApiConvertQuotationRequest = com.digitalchopda.shared.network.ApiConvertQuotationRequest()
    ): Result<InvoiceEntity> {
        val q = db.quotationDao().getQuotationById(quotationId)
            ?: return Result.failure(IllegalArgumentException("Quotation not found"))

        if (q.status.equals("CONVERTED", ignoreCase = true)) {
            return Result.failure(IllegalStateException("Quotation is already converted"))
        }

        val parsedQuoteItems = com.digitalchopda.shared.core.document.DocumentItemParser.parseLineItems(
            itemsJson = q.itemsJson,
            itemsSummary = q.itemsSummary,
            defaultSubtotal = q.subtotal
        )
        val matchedCustForGst = db.customerDao().resolveCustomer(companyId, q.customerName, q.customerPhone)
        val activeComp = db.companyDao().getActiveCompany()
        val custStateCode = com.digitalchopda.shared.core.network.GstUtils.resolveStateCode(
            gstin = matchedCustForGst?.gstin,
            stateName = matchedCustForGst?.state
        )
        val offlineInterState = custStateCode != null &&
            activeComp?.stateCode?.isNotBlank() == true &&
            custStateCode != activeComp.stateCode

        // Try online conversion first if connected
        if (apiService != null && q.serverQuotationId != null && q.serverQuotationId > 0) {
            try {
                val res = apiService.convertQuotationToInvoice(q.serverQuotationId, overrides)
                val orderDto = res.body()?.order
                if (res.isSuccessful && orderDto != null) {
                    db.quotationDao().updateStatus(quotationId, "CONVERTED")
                    val invNumber = orderDto.invoiceNumber ?: "INV-${orderDto.id}"
                    val itemsSummary = if (!orderDto.items.isNullOrEmpty()) {
                        orderDto.items.joinToString(", ") {
                            "${it.productName} ×${com.digitalchopda.shared.domain.model.formatQuantity(it.quantity)}"
                        }
                    } else {
                        q.itemsSummary
                    }
                    val totalTaxAmt = orderDto.taxAmount ?: q.taxAmount
                    val isOnlineIgst = orderDto.taxMode?.equals("igst", ignoreCase = true)
                        ?: offlineInterState
                    val mappedStatus = when (orderDto.paymentStatus?.lowercase()) {
                        "paid" -> "PAID"
                        "partially_paid", "partial" -> "PARTIAL"
                        else -> "UNPAID"
                    }
                    val resolvedPayMode = when (orderDto.paymentMethod?.lowercase()) {
                        "upi" -> "UPI"
                        "bank", "bank_transfer", "neft", "rtgs", "imps" -> "BANK"
                        else -> "CASH"
                    }
                    val invoiceEntity = InvoiceEntity(
                        companyId = companyId,
                        invoiceNumber = invNumber,
                        customerName = orderDto.name ?: q.customerName,
                        customerPhone = orderDto.phone ?: q.customerPhone,
                        itemsSummary = itemsSummary,
                        itemsJson = q.itemsJson,
                        subtotal = orderDto.totalAmount ?: q.subtotal,
                        cgst = if (isOnlineIgst) 0.0 else totalTaxAmt / 2.0,
                        sgst = if (isOnlineIgst) 0.0 else totalTaxAmt / 2.0,
                        igst = if (isOnlineIgst) totalTaxAmt else 0.0,
                        roundOff = orderDto.roundOff ?: 0.0,
                        grandTotal = orderDto.grandTotal ?: q.grandTotal,
                        paidAmount = orderDto.receivedAmount ?: 0.0,
                        status = mappedStatus,
                        paymentMode = resolvedPayMode,
                        syncStatus = "SYNCED",
                        idempotencyKey = generateUuid(),
                        fulfillmentStatus = orderDto.fulfillmentStatus ?: "not_ready",
                        serverOrderId = orderDto.id,
                        discountType = orderDto.discountType ?: "none",
                        discountMode = orderDto.discountMode ?: "percent",
                        discountValue = orderDto.discountValue ?: 0.0,
                        discountAmount = orderDto.discountAmount ?: 0.0,
                        isDiscountBeforeTax = orderDto.isDiscountBeforeTax ?: true,
                        createdAt = currentEpochMillis()
                    )
                    val invId = db.runInWriteTransaction {
                        val id = db.invoiceDao().insertInvoice(invoiceEntity)
                        val customer = db.customerDao().resolveCustomer(companyId, q.customerName, q.customerPhone)
                        if (customer != null && invoiceEntity.balanceDue > 0) {
                            db.customerDao().updateBalance(customer.id, invoiceEntity.balanceDue)
                        }
                        for (item in parsedQuoteItems) {
                            if (item.quantity > 0) {
                                val prod = db.productDao().getProductByName(companyId, item.title)
                                if (prod != null && !prod.itemType.equals("service", ignoreCase = true)) {
                                    db.productDao().updateStock(prod.id, prod.stockQuantity - item.quantity)
                                }
                            }
                        }
                        id
                    }
                    return Result.success(invoiceEntity.copy(id = invId))
                } else if (res.code() in 400..499) {
                    return Result.failure(IllegalStateException("Quotation conversion rejected (${res.code()}): ${res.errorBodyText() ?: "Request failed"}"))
                }
            } catch (e: Exception) {
                platformLog("w", "QuotationRepo", "Online conversion failed, falling back to local: ${e.message}")
            }
        }

        // Local-first conversion
        return try {
            val leaseEntity = db.leaseDao().getActiveLease(companyId)
            val invNumber = if (leaseEntity != null) {
                val leaseRes = AllocateLeaseUseCase().allocateNextInvoiceNumber(leaseEntity.toDomain())
                db.leaseDao().updateLease(leaseEntity.copy(currentCursor = leaseRes.updatedLease.currentCursor))
                leaseRes.allocatedNumber
            } else {
                "INV-${currentEpochMillis() % 100000}"
            }

            val invoiceEntity = InvoiceEntity(
                companyId = companyId,
                invoiceNumber = invNumber,
                customerName = q.customerName,
                customerPhone = q.customerPhone,
                itemsSummary = q.itemsSummary,
                itemsJson = q.itemsJson,
                subtotal = q.subtotal,
                cgst = if (offlineInterState) 0.0 else q.taxAmount / 2.0,
                sgst = if (offlineInterState) 0.0 else q.taxAmount / 2.0,
                igst = if (offlineInterState) q.taxAmount else 0.0,
                roundOff = 0.0,
                grandTotal = q.grandTotal,
                paidAmount = 0.0,
                status = "UNPAID",
                paymentMode = "CASH",
                syncStatus = "PENDING_SYNC",
                idempotencyKey = generateUuid(),
                clientReferenceId = generateUuid(),
                discountType = q.discountType,
                discountMode = q.discountMode,
                discountValue = q.discountValue,
                discountAmount = q.discountAmount,
                isDiscountBeforeTax = q.isDiscountBeforeTax,
                createdAt = currentEpochMillis()
            )
            val invId = db.runInWriteTransaction {
                val id = db.invoiceDao().insertInvoice(invoiceEntity)
                db.quotationDao().updateStatus(quotationId, "CONVERTED")
                val customer = db.customerDao().resolveCustomer(companyId, q.customerName, q.customerPhone)
                if (customer != null) {
                    db.customerDao().updateBalance(customer.id, q.grandTotal)
                }
                for (item in parsedQuoteItems) {
                    if (item.quantity > 0) {
                        val prod = db.productDao().getProductByName(companyId, item.title)
                        if (prod != null) {
                            db.productDao().updateStock(prod.id, prod.stockQuantity - item.quantity)
                        }
                    }
                }
                id
            }

            Result.success(invoiceEntity.copy(id = invId))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteQuotation(id: Long): Result<Boolean> {
        return try {
            val q = db.quotationDao().getQuotationById(id)
            if (q?.serverQuotationId != null && q.serverQuotationId > 0L && apiService != null) {
                val res = apiService.deleteQuotation(q.serverQuotationId)
                if (!res.isSuccessful) {
                    val errMsg = extractApiError(res.errorBodyText(), "Cannot delete quotation (HTTP ${res.code()})")
                    return Result.failure(IllegalStateException(errMsg))
                }
            }
            db.quotationDao().deleteQuotation(id)
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun cloneQuotation(quotationId: Long, companyId: Long): Result<QuotationEntity> {
        return try {
            val orig = db.quotationDao().getQuotationById(quotationId)
                ?: return Result.failure(IllegalArgumentException("Quotation not found"))
            val nextNum = getNextQuotationNumber(companyId, orig.docType)
            val cloned = orig.copy(
                id = 0L,
                quotationNumber = nextNum,
                status = "DRAFT",
                serverQuotationId = null,
                clientReferenceId = generateUuid(),
                syncStatus = "PENDING_SYNC",
                createdAt = currentEpochMillis()
            )
            val newId = db.quotationDao().insertQuotation(cloned)
            syncPendingQuotations()
            val refreshed = db.quotationDao().getQuotationById(newId) ?: cloned.copy(id = newId)
            Result.success(refreshed)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

class CreditNoteRepository(
    private val db: ChopdaDatabase,
    val apiService: ChopdaApiService? = null,
    private val pdfStorage: PdfScratchStorage? = null
) {
    fun getCreditNotesForCompany(companyId: Long): Flow<List<CreditNoteEntity>> {
        return db.creditNoteDao().getCreditNotesForCompany(companyId)
    }

    fun getRecentCreditNotesForCompany(companyId: Long, limit: Int = 250): Flow<List<CreditNoteEntity>> {
        return db.creditNoteDao().getRecentCreditNotesForCompany(companyId, limit)
    }

    fun getCreditNotesForCustomer(companyId: Long, phone: String, name: String): Flow<List<CreditNoteEntity>> {
        return db.creditNoteDao().getCreditNotesForCustomer(companyId, phone, name)
    }

    suspend fun getCreditNoteById(id: Long): CreditNoteEntity? {
        return db.creditNoteDao().getCreditNoteById(id)
    }

    suspend fun getCreditNoteByNumber(companyId: Long, creditNoteNumber: String): CreditNoteEntity? {
        return db.creditNoteDao().getCreditNoteByNumber(companyId, creditNoteNumber)
    }

    private suspend fun getMatchingCreditNotesForInvoice(
        companyId: Long,
        invoice: InvoiceEntity
    ): List<CreditNoteEntity> {
        val all = db.creditNoteDao().getAllCreditNotesSync(companyId)
        return all.filter { cn ->
            !cn.status.equals("VOIDED", ignoreCase = true) && (
                (cn.orderId != null && (cn.orderId == invoice.id || (invoice.serverOrderId != null && cn.orderId == invoice.serverOrderId))) ||
                    (invoice.invoiceNumber.isNotBlank() && cn.originalInvoiceNumber.equals(invoice.invoiceNumber, ignoreCase = true))
                )
        }
    }

    suspend fun computeLocalReturnItemQuotas(
        companyId: Long,
        invoice: InvoiceEntity,
        catalogProducts: List<Product> = emptyList()
    ): List<com.digitalchopda.shared.domain.model.ReturnItemQuota> {
        val billedItems = com.digitalchopda.shared.core.document.DocumentItemParser.parseLineItems(
            itemsJson = invoice.itemsJson,
            itemsSummary = invoice.itemsSummary,
            defaultSubtotal = invoice.subtotal,
            allowCatalogFallback = false
        )
        if (billedItems.isEmpty()) return emptyList()

        val linkedNotes = getMatchingCreditNotesForInvoice(companyId, invoice)
        val returnedByName = mutableMapOf<String, Double>()
        for (cn in linkedNotes) {
            val cnItems = com.digitalchopda.shared.core.document.DocumentItemParser.parseLineItems(
                itemsJson = cn.itemsJson,
                itemsSummary = cn.itemsSummary,
                defaultSubtotal = cn.subtotal,
                catalogProducts = catalogProducts
            )
            for (ci in cnItems) {
                val key = ci.title.trim().lowercase()
                if (key.isNotBlank() && ci.quantity > 0.0) {
                    returnedByName[key] = (returnedByName[key] ?: 0.0) + ci.quantity
                }
            }
        }
        return com.digitalchopda.shared.domain.model.buildReturnItemQuotas(billedItems, returnedByName)
    }

    suspend fun fetchAuthoritativeReturnItemQuotas(
        companyId: Long,
        invoice: InvoiceEntity,
        catalogProducts: List<Product> = emptyList()
    ): List<com.digitalchopda.shared.domain.model.ReturnItemQuota>? {
        val api = apiService ?: return null
        val srvId = invoice.serverOrderId?.takeIf { it > 0L } ?: return null
        return try {
            val res = api.getReturnableOrderItems(srvId)
            val body = if (res.isSuccessful) res.body() else null
            val cloudItems = body?.items ?: return null
            if (cloudItems.isEmpty()) return null

            // Subtract any still-unsynced local credit notes so pending offline returns aren't double-counted
            val unsyncedNotes = getMatchingCreditNotesForInvoice(companyId, invoice)
                .filter { !it.syncStatus.equals("SYNCED", ignoreCase = true) || it.serverCreditNoteId == null }
            val pendingLocalByName = mutableMapOf<String, Double>()
            for (cn in unsyncedNotes) {
                val cnItems = com.digitalchopda.shared.core.document.DocumentItemParser.parseLineItems(
                    itemsJson = cn.itemsJson,
                    itemsSummary = cn.itemsSummary,
                    defaultSubtotal = cn.subtotal,
                    catalogProducts = catalogProducts
                )
                for (ci in cnItems) {
                    val key = ci.title.trim().lowercase()
                    if (key.isNotBlank() && ci.quantity > 0.0) {
                        pendingLocalByName[key] = (pendingLocalByName[key] ?: 0.0) + ci.quantity
                    }
                }
            }

            val catalogByName = catalogProducts.associateBy { it.name.trim().lowercase() }
            cloudItems.map { dto ->
                val key = dto.productName.trim().lowercase()
                val billed = (dto.billedQuantity ?: dto.quantity).coerceAtLeast(0.0)
                val serverAlreadyReturned = (dto.alreadyReturnedQuantity ?: (billed - (dto.remainingReturnableQuantity ?: dto.quantity))).coerceAtLeast(0.0)
                val pendingDelta = pendingLocalByName[key] ?: 0.0
                val consumedDelta = minOf((billed - serverAlreadyReturned).coerceAtLeast(0.0), pendingDelta)
                if (pendingLocalByName.containsKey(key)) {
                    pendingLocalByName[key] = (pendingDelta - consumedDelta).coerceAtLeast(0.0)
                }
                val totalReturned = (serverAlreadyReturned + consumedDelta).coerceAtMost(billed)
                val rawRem = (billed - totalReturned).coerceAtLeast(0.0)
                val rem = if (rawRem <= 0.0001) 0.0 else kotlin.math.round(rawRem * 10000.0) / 10000.0
                val catalogMatch = catalogByName[key]
                com.digitalchopda.shared.domain.model.ReturnItemQuota(
                    productName = dto.productName,
                    billedQuantity = billed,
                    alreadyReturnedQuantity = kotlin.math.round(totalReturned * 10000.0) / 10000.0,
                    remainingQuantity = rem,
                    unitPrice = dto.unitPrice,
                    gstRatePercent = dto.gstRate ?: 0.0,
                    isTaxIncluded = false,
                    unit = catalogMatch?.unit?.ifBlank { "PCS" } ?: "PCS",
                    sku = dto.hsnCode ?: catalogMatch?.hsnCode.orEmpty(),
                    itemId = catalogMatch?.id ?: dto.id ?: 0L,
                    productId = catalogMatch?.serverProductId
                )
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
    }

    suspend fun createAndDispatchCreditNote(creditNote: CreditNoteEntity): Result<CreditNoteEntity> {
        val normalizedNumber = creditNote.creditNoteNumber.trim()
        if (normalizedNumber.isNotBlank()) {
            val dupLocal = db.creditNoteDao().getCreditNoteByNumber(creditNote.companyId, normalizedNumber)
            if (dupLocal != null) {
                return Result.failure(
                    ServerValidationException("Credit Note number \"$normalizedNumber\" already exists. Please choose a different number.")
                )
            }
        }
        val entityToSave = creditNote.copy(creditNoteNumber = normalizedNumber.ifBlank { "CN-0001" })
        val newId = createCreditNote(entityToSave)
        val savedLocal = db.creditNoteDao().getCreditNoteById(newId) ?: entityToSave.copy(id = newId)

        val api = apiService ?: return Result.success(savedLocal)
        return try {
            val contact = db.customerDao().resolveCustomer(savedLocal.companyId, savedLocal.customerName, savedLocal.customerPhone)
            val contactId = contact?.serverContactId?.takeIf { it > 0L }
                ?: return Result.success(savedLocal)
            val resolvedOrderId = if (savedLocal.orderId != null && savedLocal.orderId > 0L) {
                val linkedInv = db.invoiceDao().getInvoiceById(savedLocal.orderId)
                    ?: savedLocal.originalInvoiceNumber.takeIf { it.isNotBlank() }?.let { db.invoiceDao().getInvoiceByNumber(savedLocal.companyId, it) }
                if (linkedInv != null && (linkedInv.serverOrderId == null || linkedInv.serverOrderId <= 0L)) {
                    // Linked invoice is not synced yet; keep CN in PENDING_SYNC for topological outbox push.
                    return Result.success(savedLocal)
                }
                linkedInv?.serverOrderId ?: db.invoiceDao().getInvoiceByServerOrderId(savedLocal.orderId)?.serverOrderId
            } else null
            val lineItems = com.digitalchopda.shared.core.document.DocumentItemParser.parseLineItems(
                itemsJson = savedLocal.itemsJson,
                itemsSummary = savedLocal.itemsSummary,
                defaultSubtotal = savedLocal.subtotal
            )
            val itemsReq = if (lineItems.isNotEmpty()) {
                lineItems.map {
                    com.digitalchopda.shared.network.ApiCreditNoteItemDto(
                        productId = it.productId?.takeIf { pid -> pid > 0L },
                        productName = it.title.ifBlank { "Item" },
                        quantity = it.quantity.toDouble(),
                        unitPrice = it.baseUnitPrice,
                        gstRate = it.gstRatePercent
                    )
                }
            } else {
                listOf(
                    com.digitalchopda.shared.network.ApiCreditNoteItemDto(
                        productName = savedLocal.itemsSummary.ifBlank { "Returned Goods" },
                        quantity = 1.0,
                        unitPrice = savedLocal.subtotal,
                        gstRate = 0.0
                    )
                )
            }
            val req = com.digitalchopda.shared.network.ApiCreateCreditNoteRequest(
                contactId = contactId,
                orderId = resolvedOrderId,
                creditNoteNumber = savedLocal.creditNoteNumber,
                creditNoteDate = com.digitalchopda.shared.platformFormatDate(savedLocal.createdAt, "yyyy-MM-dd"),
                reason = savedLocal.reason,
                notes = savedLocal.notes.ifBlank { null },
                items = itemsReq,
                clientReferenceId = savedLocal.clientReferenceId,
                godownId = savedLocal.godownId
            )
            val res = kotlinx.coroutines.withTimeoutOrNull(8000L) { api.createCreditNote(req) }
            if (res == null) {
                Result.success(savedLocal)
            } else if (res.isSuccessful && res.body() != null) {
                db.creditNoteDao().markSynced(newId, res.body()!!.id)
                Result.success(db.creditNoteDao().getCreditNoteById(newId) ?: savedLocal.copy(serverCreditNoteId = res.body()!!.id, syncStatus = "SYNCED"))
            } else if (res.code() == 409) {
                val errMsg = com.digitalchopda.shared.network.extractApiError(res.errorBodyText(), "Credit Note conflict on server (HTTP 409)")
                Result.failure(ServerValidationException(errMsg))
            } else if (res.code() == 401) {
                val errMsg = com.digitalchopda.shared.network.extractApiError(res.errorBodyText(), "Session expired. Please sign in again.")
                Result.failure(ServerValidationException(errMsg))
            } else if (res.code() in 400..499 && res.code() !in listOf(401, 408, 429)) {
                val errMsg = com.digitalchopda.shared.network.extractApiError(res.errorBodyText(), "Credit Note rejected by server (HTTP ${res.code()})")
                db.runInWriteTransaction {
                    db.creditNoteDao().deleteCreditNote(newId)
                    val customer = db.customerDao().resolveCustomer(savedLocal.companyId, savedLocal.customerName, savedLocal.customerPhone)
                    if (customer != null) {
                        db.customerDao().updateBalance(customer.id, savedLocal.totalAmount)
                    }
                    if (savedLocal.itemsJson.isNotBlank()) {
                        val parsedItems = com.digitalchopda.shared.core.document.DocumentItemParser.parseLineItems(
                            itemsJson = savedLocal.itemsJson,
                            itemsSummary = savedLocal.itemsSummary
                        )
                        for (item in parsedItems) {
                            if (item.quantity > 0) {
                                val product = db.productDao().getProductByName(savedLocal.companyId, item.title)
                                if (product != null) {
                                    db.productDao().updateStock(product.id, product.stockQuantity - item.quantity)
                                }
                            }
                        }
                    }
                }
                Result.failure(ServerValidationException(errMsg))
            } else {
                Result.success(savedLocal)
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (_: Exception) {
            Result.success(savedLocal)
        }
    }

    suspend fun getNextCreditNoteNumber(companyId: Long): String {
        val existingNotes = db.creditNoteDao().getAllCreditNotesSync(companyId)
        val existingNumbers = existingNotes.map { it.creditNoteNumber.trim().uppercase() }.toHashSet()
        val trailingRegex = Regex("(\\d+)\\s*$")
        val maxLocalSeq = existingNotes.mapNotNull {
            trailingRegex.find(it.creditNoteNumber.trim())?.groupValues?.getOrNull(1)?.toLongOrNull()
        }.maxOrNull() ?: 0L
        var candidate = "CN-${(maxLocalSeq + 1L).toString().padStart(4, '0')}"

        val api = apiService
        if (api != null) {
            try {
                val res = api.getNextCreditNoteNumber()
                val suggested = res.body()?.suggestedNumber?.trim().orEmpty()
                if (res.isSuccessful && suggested.isNotBlank() && suggested.uppercase() !in existingNumbers) {
                    val srvSeq = trailingRegex.find(suggested)?.groupValues?.getOrNull(1)?.toLongOrNull() ?: 0L
                    if (srvSeq > maxLocalSeq) {
                        candidate = suggested
                    }
                }
            } catch (_: Exception) {}
        }
        return candidate
    }

    suspend fun createCreditNote(creditNote: CreditNoteEntity): Long {
        return db.runInWriteTransaction {
            val id = db.creditNoteDao().insertCreditNote(creditNote)
            val customer = db.customerDao().resolveCustomer(creditNote.companyId, creditNote.customerName, creditNote.customerPhone)
            if (customer != null) {
                db.customerDao().updateBalance(customer.id, -creditNote.totalAmount)
            }
            if (creditNote.itemsJson.isNotBlank()) {
                val parsedItems = com.digitalchopda.shared.core.document.DocumentItemParser.parseLineItems(
                    itemsJson = creditNote.itemsJson,
                    itemsSummary = creditNote.itemsSummary
                )
                for (item in parsedItems) {
                    if (item.quantity > 0) {
                        val product = db.productDao().getProductByName(creditNote.companyId, item.title)
                        if (product != null) {
                            db.productDao().updateStock(product.id, product.stockQuantity + item.quantity.toDouble())
                        }
                    }
                }
            }
            id
        }
    }

    suspend fun getCreditNoteByServerId(serverId: Long): CreditNoteEntity? =
        db.creditNoteDao().getCreditNoteByServerId(serverId)

    suspend fun fetchCreditNoteImpact(localCreditNoteId: Long): Result<com.digitalchopda.shared.network.ApiCreditNoteImpactResponse> {
        return withContext(Dispatchers.Default) {
            val cn = db.creditNoteDao().getCreditNoteById(localCreditNoteId)
                ?: db.creditNoteDao().getCreditNoteByServerId(localCreditNoteId)
            fun buildLocalFallback(): com.digitalchopda.shared.network.ApiCreditNoteImpactResponse? {
                if (cn == null) return null
                val parsedItems = com.digitalchopda.shared.core.document.DocumentItemParser.parseLineItems(
                    itemsJson = cn.itemsJson,
                    itemsSummary = cn.itemsSummary,
                    defaultSubtotal = cn.subtotal
                ).map { li ->
                    com.digitalchopda.shared.network.ApiCreditNoteImpactItemDto(
                        id = li.itemId,
                        productId = li.productId,
                        productName = li.title,
                        quantity = li.quantity,
                        unitPrice = li.unitPrice,
                        gstRate = li.gstRatePercent,
                        total = li.total
                    )
                }
                val fallbackAllocs = if (cn.isApplied && (cn.orderId != null || cn.originalInvoiceNumber.isNotBlank())) {
                    listOf(
                        com.digitalchopda.shared.network.ApiCreditNoteAllocationDto(
                            orderId = cn.orderId ?: 0L,
                            appliedAmount = cn.totalAmount,
                            invoiceNumber = cn.originalInvoiceNumber.ifBlank { cn.orderId?.let { "INV-$it" } }
                        )
                    )
                } else emptyList()
                val appliedAmt = if (fallbackAllocs.isNotEmpty()) cn.totalAmount else 0.0
                return com.digitalchopda.shared.network.ApiCreditNoteImpactResponse(
                    creditNoteId = cn.serverCreditNoteId ?: cn.id,
                    creditNoteNumber = cn.creditNoteNumber,
                    contactName = cn.customerName,
                    orderId = cn.orderId,
                    originalInvoiceNo = cn.originalInvoiceNumber.ifBlank { null },
                    isApplied = cn.isApplied,
                    totalAmount = cn.totalAmount,
                    appliedAmount = appliedAmt,
                    refundedAmount = 0.0,
                    remainingCredit = (cn.totalAmount - appliedAmt).coerceAtLeast(0.0),
                    allocations = fallbackAllocs,
                    items = parsedItems
                )
            }
            try {
                val api = apiService ?: return@withContext buildLocalFallback()?.let { Result.success(it) }
                    ?: Result.failure(IllegalStateException("Network unavailable"))
                val serverCnId = cn?.serverCreditNoteId?.takeIf { it > 0L }
                    ?: if (cn == null) localCreditNoteId else 0L
                if (serverCnId <= 0L) {
                    return@withContext buildLocalFallback()?.let { Result.success(it) }
                        ?: Result.failure(IllegalArgumentException("Credit note not found"))
                }
                val res = api.getCreditNoteImpact(serverCnId)
                if (res.isSuccessful && res.body() != null) {
                    Result.success(res.body()!!)
                } else {
                    Result.failure(Exception(com.digitalchopda.shared.network.extractApiError(res.errorBodyText(), "Failed to inspect credit note impact (${res.code()})")))
                }
            } catch (e: Exception) {
                buildLocalFallback()?.let { Result.success(it) } ?: Result.failure(e)
            }
        }
    }

    suspend fun unlinkCreditNote(id: Long, byServerId: Boolean = false): Result<Boolean> {
        val cn = if (byServerId) {
            db.creditNoteDao().getCreditNoteByServerId(id) ?: db.creditNoteDao().getCreditNoteById(id)
        } else {
            db.creditNoteDao().getCreditNoteById(id) ?: db.creditNoteDao().getCreditNoteByServerId(id)
        }
        val serverCnId = cn?.serverCreditNoteId ?: if (byServerId) id else 0L
        if (apiService != null && serverCnId > 0L) {
            try {
                val res = apiService.unlinkCreditNote(serverCnId)
                if (!res.isSuccessful) {
                    val errMsg = extractApiError(res.errorBodyText(), "Server returned ${res.code()}")
                    return Result.failure(Exception(errMsg))
                }
            } catch (e: Exception) {
                return Result.failure(e)
            }
        } else if (cn == null) {
            return Result.failure(IllegalArgumentException("Credit note not found"))
        }
        if (cn != null) {
            db.creditNoteDao().clearInvoiceLink(cn.id)
            com.digitalchopda.shared.core.network.SyncCoordinator.emitEvent(
                "credit_notes",
                "unlink",
                cn.id.toString(),
                cn.companyId
            )
            com.digitalchopda.shared.core.network.SyncCoordinator.emitEvent(
                "orders",
                "update",
                (cn.orderId ?: 0L).toString(),
                cn.companyId
            )
        }
        return Result.success(true)
    }

    suspend fun voidCreditNote(id: Long, paymentAction: String = "keep_advance") {
        val cn = db.creditNoteDao().getCreditNoteById(id)
            ?: db.creditNoteDao().getCreditNoteByServerId(id)
        if (cn != null && !cn.status.equals("VOIDED", ignoreCase = true) && !cn.status.equals("VOID", ignoreCase = true)) {
            if (cn.serverCreditNoteId != null) {
                val api = apiService
                    ?: throw IllegalStateException("Connect to the internet to void this synced credit note.")
                val res = api.voidCreditNote(cn.serverCreditNoteId, paymentAction)
                if (!res.isSuccessful) {
                    val errMsg = extractApiError(res.errorBodyText(), "Cannot void credit note (HTTP ${res.code()})")
                    throw IllegalStateException(errMsg)
                }
            }
            db.runInWriteTransaction {
                db.creditNoteDao().voidCreditNote(cn.id)
                val customer = db.customerDao().resolveCustomer(cn.companyId, cn.customerName, cn.customerPhone)
                if (customer != null) {
                    db.customerDao().updateBalance(customer.id, cn.totalAmount)
                }
                if (cn.itemsJson.isNotBlank()) {
                    val parsedItems = com.digitalchopda.shared.core.document.DocumentItemParser.parseLineItems(
                        itemsJson = cn.itemsJson,
                        itemsSummary = cn.itemsSummary
                    )
                    for (item in parsedItems) {
                        if (item.quantity > 0) {
                            val product = db.productDao().getProductByName(cn.companyId, item.title)
                            if (product != null) {
                                db.productDao().updateStock(product.id, product.stockQuantity - item.quantity)
                            }
                        }
                    }
                }
            }
        }
    }

    suspend fun syncCreditNoteById(creditNoteId: Long): Result<CreditNoteEntity> {
        val cn = db.creditNoteDao().getCreditNoteById(creditNoteId) ?: return Result.failure(Exception("Credit note not found"))
        if (cn.serverCreditNoteId != null && cn.serverCreditNoteId > 0L) return Result.success(cn)
        try {
            syncPendingCreditNotes()
        } catch (_: Exception) {}
        val updated = db.creditNoteDao().getCreditNoteById(creditNoteId) ?: cn
        return Result.success(updated)
    }

    suspend fun downloadBackendCreditNotePdf(
        creditNoteId: Long,
        filename: String,
        template: String? = null
    ): String? {
        val api = apiService ?: return null
        val bytes = api.getCreditNotePdf(creditNoteId, template).bytesData ?: return null
        return pdfStorage?.writeTempPdf("credit_notes", filename, bytes)
    }

    suspend fun syncPendingCreditNotes(): Int {
        val api = apiService ?: return 0
        val pending = db.creditNoteDao().getPendingSyncCreditNotes()
        var synced = 0
        var transientFailures = 0
        var lastTransientError: String? = null
        for (cn in pending) {
            try {
                val contact = db.customerDao().resolveCustomer(cn.companyId, cn.customerName, cn.customerPhone)
                var contactId: Long? = contact?.serverContactId?.takeIf { it > 0L }
                if (contactId == null) {
                    if (contact != null) {
                        val contactReq = com.digitalchopda.shared.network.ApiCreateContactRequest(
                            name = contact.name,
                            phone = com.digitalchopda.shared.util.PhoneSanitizer.normalize(contact.phone),
                            partyType = contact.partyType,
                            partyTag = contact.partyTag,
                            openingBalance = contact.openingBalance,
                            openingBalanceType = contact.openingBalanceType,
                            creditLimit = contact.creditLimit,
                            creditPeriodDays = contact.creditPeriodDays,
                            overdueInterestRate = contact.overdueInterestRate,
                            gstin = contact.gstin.ifBlank { null },
                            pan = contact.pan.ifBlank { null },
                            billingAddress = contact.address.ifBlank { null },
                            city = contact.city.ifBlank { null },
                            state = contact.state.ifBlank { null },
                            pincode = contact.pincode.ifBlank { null },
                            shippingName = contact.shippingName.ifBlank { null },
                            shippingPhone = contact.shippingPhone.ifBlank { null },
                            shippingAddress = contact.shippingAddress.ifBlank { null },
                            shippingCity = contact.shippingCity.ifBlank { null },
                            shippingState = contact.shippingState.ifBlank { null },
                            shippingPincode = contact.shippingPincode.ifBlank { null },
                            email = contact.email.ifBlank { null },
                            clientReferenceId = contact.clientReferenceId
                        )
                        val contactRes = api.createContact(contactReq, businessIdOverride = cn.companyId)
                        if (contactRes.isSuccessful && contactRes.body() != null) {
                            val srvContact = contactRes.body()!!
                            db.customerDao().updateServerContactId(
                                id = contact.id,
                                serverContactId = srvContact.id,
                                outstanding = srvContact.outstanding ?: srvContact.balance ?: contact.balance
                            )
                            contactId = srvContact.id
                        } else if (contactRes.code() == 409) {
                            val resolvedId = resolveExistingContactOn409(api, db, contact, contactRes.errorBodyText())
                            if (resolvedId != null && resolvedId > 0L) {
                                platformLog("i", "CreditNoteRepo", "Resolved duplicate contact ${contact.name} (${contact.phone}) to server id=$resolvedId for ${cn.creditNoteNumber}")
                                contactId = resolvedId
                            } else {
                                val errMsg = extractApiError(contactRes.errorBodyText(), "Duplicate contact conflict (HTTP 409)")
                                platformLog("w", "CreditNoteRepo", "Could not resolve 409 contact for ${cn.creditNoteNumber}: $errMsg")
                                transientFailures++
                                lastTransientError = errMsg
                                continue
                            }
                        } else if (contactRes.code() in 400..499 && contactRes.code() !in listOf(401, 408, 429)) {
                            val errMsg = extractApiError(contactRes.errorBodyText(), "Contact rejected (HTTP ${contactRes.code()})")
                            platformLog("e", "CreditNoteRepo", "Permanent rejection resolving contact for ${cn.creditNoteNumber}: $errMsg")
                            db.creditNoteDao().updateSyncStatus(cn.id, "FAILED")
                            continue
                        }
                    } else if (cn.customerName.isBlank() && cn.customerPhone.isBlank()) {
                        platformLog("e", "CreditNoteRepo", "Permanent rejection for credit note ${cn.creditNoteNumber}: missing customer")
                        db.creditNoteDao().updateSyncStatus(cn.id, "FAILED")
                        continue
                    }
                }
                if (contactId == null || contactId <= 0L) {
                    platformLog("w", "CreditNoteRepo", "Deferring credit note ${cn.creditNoteNumber}: customer contact not yet synced")
                    transientFailures++
                    lastTransientError = "Customer contact pending sync"
                    continue
                }

                var resolvedOrderId: Long? = null
                if ((cn.orderId != null && cn.orderId > 0L) || cn.originalInvoiceNumber.isNotBlank()) {
                    val localInv = (cn.orderId?.takeIf { it > 0L }?.let { db.invoiceDao().getInvoiceById(it) })
                        ?: cn.originalInvoiceNumber.takeIf { it.isNotBlank() }?.let { db.invoiceDao().getInvoiceByNumber(cn.companyId, it) }
                    if (localInv != null) {
                        if (localInv.serverOrderId != null && localInv.serverOrderId > 0L) {
                            resolvedOrderId = localInv.serverOrderId
                        } else {
                            platformLog("w", "CreditNoteRepo", "Deferring credit note ${cn.creditNoteNumber}: linked invoice ${localInv.invoiceNumber} has no serverOrderId yet (syncStatus=${localInv.syncStatus})")
                            transientFailures++
                            lastTransientError = "Linked invoice pending sync"
                            continue
                        }
                    } else if (cn.orderId != null && cn.orderId > 0L) {
                        resolvedOrderId = db.invoiceDao().getInvoiceByServerOrderId(cn.orderId)?.serverOrderId
                    }
                }

                val lineItems = com.digitalchopda.shared.core.document.DocumentItemParser.parseLineItems(
                    itemsJson = cn.itemsJson,
                    itemsSummary = cn.itemsSummary,
                    defaultSubtotal = cn.subtotal
                )
                val itemsReq = if (lineItems.isNotEmpty()) {
                    lineItems.map {
                        com.digitalchopda.shared.network.ApiCreditNoteItemDto(
                            productName = it.title.ifBlank { "Item" },
                            quantity = it.quantity.toDouble(),
                            unitPrice = it.baseUnitPrice,
                            gstRate = it.gstRatePercent
                        )
                    }
                } else {
                    listOf(
                        com.digitalchopda.shared.network.ApiCreditNoteItemDto(
                            productName = cn.itemsSummary.ifBlank { "Returned Goods" },
                            quantity = 1.0,
                            unitPrice = cn.subtotal,
                            gstRate = 0.0
                        )
                    )
                }

                val req = com.digitalchopda.shared.network.ApiCreateCreditNoteRequest(
                    contactId = contactId,
                    orderId = resolvedOrderId,
                    creditNoteNumber = cn.creditNoteNumber,
                    creditNoteDate = com.digitalchopda.shared.platformFormatDate(cn.createdAt, "yyyy-MM-dd"),
                    reason = cn.reason,
                    notes = cn.notes.ifBlank { null },
                    items = itemsReq,
                    clientReferenceId = cn.clientReferenceId,
                    godownId = cn.godownId
                )
                val res = api.createCreditNote(req, businessIdOverride = cn.companyId)
                if (res.isSuccessful && res.body() != null) {
                    val serverId = res.body()!!.id
                    db.creditNoteDao().markSynced(cn.id, serverId)
                    synced++
                } else if (res.code() in 400..499 && res.code() !in listOf(401, 408, 429)) {
                    val errMsg = extractApiError(res.errorBodyText(), "Rejected by server (HTTP ${res.code()})")
                    platformLog("e", "CreditNoteRepo", "Permanent rejection syncing credit note ${cn.creditNoteNumber} (HTTP ${res.code()}): $errMsg")
                    db.creditNoteDao().updateSyncStatus(cn.id, "FAILED")
                } else {
                    val errMsg = extractApiError(res.errorBodyText(), "HTTP ${res.code()}")
                    platformLog("w", "CreditNoteRepo", "Transient failure syncing credit note ${cn.creditNoteNumber} (code=${res.code()}): $errMsg")
                    transientFailures++
                    lastTransientError = errMsg
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                platformLog("w", "CreditNoteRepo", "Transient error syncing credit note ${cn.creditNoteNumber}: ${e.message}")
                transientFailures++
                lastTransientError = e.message
            }
        }
        if (transientFailures > 0) {
            throw IllegalStateException("Pending credit note sync deferred ($transientFailures failed: ${lastTransientError ?: "network unavailable"})")
        }
        return synced
    }

    suspend fun syncCreditNotesWithServer(
        companyId: Long,
        serverCreditNotes: List<com.digitalchopda.shared.network.ApiCreditNoteDto>? = null,
        pruneMissing: Boolean = true
    ): Result<Int> {
        val api = apiService ?: return Result.success(0)
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            try {
                try {
                    syncPendingCreditNotes()
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (e: Exception) {
                    platformLog("w", "CreditNoteRepo", "${"Outbox flush before credit notes fetch had errors"}: ${e.message}")
                }

                val remoteList: List<com.digitalchopda.shared.network.ApiCreditNoteDto> = if (serverCreditNotes != null) {
                    serverCreditNotes
                } else {
                    val res = api.getCreditNotes(limit = 200)
                    if (!res.isSuccessful || res.body() == null) {
                        return@withContext Result.failure(Exception("Failed to fetch credit notes: ${res.code()}"))
                    }
                    res.body()!!
                }
                var syncedCount = 0
                db.runInWriteTransaction {
                    val localCreditNotes = db.creditNoteDao().getAllCreditNotesSync(companyId)
                    val byServerId = localCreditNotes.filter { it.serverCreditNoteId != null }.associateBy { it.serverCreditNoteId!! }
                    val byNumber = localCreditNotes.associateBy { it.creditNoteNumber }
                    val customersByServerId = db.customerDao().getCustomersSync(companyId)
                        .filter { it.serverContactId != null }
                        .associateBy { it.serverContactId!! }
                    val remoteServerIds = HashSet<Long>(remoteList.size)

                    for (cn in remoteList) {
                        val cnBizId = cn.businessId ?: companyId
                        if (cnBizId != companyId) {
                            continue
                        }
                        remoteServerIds.add(cn.id)
                        val existing = byServerId[cn.id] ?: byNumber[cn.creditNoteNumber]
                        val contact = cn.contactId?.let { customersByServerId[it] }
                        val custName = contact?.name ?: cn.contactName ?: "Customer"
                        val custPhone = contact?.phone ?: cn.contactPhone ?: ""

                        val totalAmount = cn.totalAmount ?: 0.0
                        val subtotal = cn.subtotal ?: totalAmount
                        val taxAmount = cn.taxAmount ?: 0.0
                        val status = when (cn.status?.trim()?.lowercase()) {
                            "void", "cancelled" -> "VOID"
                            "closed" -> "CLOSED"
                            "open" -> "OPEN"
                            else -> "ACTIVE"
                        }
                        val createdAtMillis = com.digitalchopda.shared.util.DateTimeUtils
                            .parseIsoDateToMillis(cn.createdAt ?: cn.creditNoteDate)
                            .takeIf { it > 0L }
                            ?: existing?.createdAt
                            ?: com.digitalchopda.shared.currentEpochMillis()

                        val entity = (existing ?: CreditNoteEntity(
                            companyId = companyId,
                            creditNoteNumber = cn.creditNoteNumber,
                            customerName = custName,
                            customerPhone = custPhone,
                            reason = cn.reason ?: "Return"
                        )).copy(
                            companyId = companyId,
                            creditNoteNumber = cn.creditNoteNumber,
                            customerName = custName,
                            customerPhone = custPhone,
                            orderId = cn.orderId ?: existing?.orderId,
                            originalInvoiceNumber = cn.originalInvoiceNo ?: existing?.originalInvoiceNumber ?: "",
                            itemsSummary = cn.itemsSummary ?: existing?.itemsSummary ?: "",
                            reason = cn.reason ?: "Return",
                            notes = cn.notes ?: "",
                            subtotal = subtotal,
                            taxAmount = taxAmount,
                            totalAmount = totalAmount,
                            status = status,
                            isApplied = cn.isApplied ?: (cn.allocations.isNotEmpty() || existing?.isApplied == true),
                            godownId = cn.godownId ?: existing?.godownId,
                            syncStatus = "SYNCED",
                            serverCreditNoteId = cn.id,
                            discountType = cn.discountType ?: existing?.discountType,
                            discountMode = cn.discountMode ?: existing?.discountMode,
                            discountValue = cn.discountValue ?: existing?.discountValue ?: 0.0,
                            discountAmount = cn.discountAmount ?: existing?.discountAmount ?: 0.0,
                            isDiscountBeforeTax = cn.isDiscountBeforeTax ?: existing?.isDiscountBeforeTax ?: true,
                            createdAt = createdAtMillis
                        )

                        if (existing != null) {
                            db.creditNoteDao().updateCreditNote(entity)
                        } else {
                            db.creditNoteDao().insertCreditNote(entity)
                        }
                        syncedCount++
                    }

                    val isTruncatedFastSync = remoteList.size >= 200
                    if (pruneMissing && !isTruncatedFastSync) {
                        for (scn in localCreditNotes) {
                            if (scn.companyId == companyId && scn.serverCreditNoteId != null && scn.serverCreditNoteId !in remoteServerIds) {
                                db.creditNoteDao().deleteCreditNote(scn.id)
                            }
                        }
                    }

                    val grouped = localCreditNotes
                        .filter { it.serverCreditNoteId != null && it.serverCreditNoteId in remoteServerIds }
                        .groupBy { it.serverCreditNoteId!! }
                    for ((_, duplicates) in grouped) {
                        if (duplicates.size > 1) {
                            for (dup in duplicates.sortedByDescending { it.id }.drop(1)) {
                                db.creditNoteDao().deleteCreditNote(dup.id)
                            }
                        }
                    }
                }

                com.digitalchopda.shared.core.network.SyncCoordinator.markSynced("creditNotes:$companyId")
                Result.success(syncedCount)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    var lastCreditNotesPageHasMore: Boolean? = null
        private set

    suspend fun fetchCreditNotesPage(
        companyId: Long,
        query: String? = null,
        page: Int = 1,
        limit: Int = 50
    ): Result<List<CreditNoteEntity>> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline mode"))
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            try {
                val res = api.getCreditNotes(query = query, page = page, limit = limit)
                if (!res.isSuccessful || res.body() == null) {
                    return@withContext Result.failure(IllegalStateException("Failed to fetch credit notes (${res.code()})"))
                }
                val mapped = res.body()!!.filter { (it.businessId ?: companyId) == companyId }.map { cn ->
                    val totalAmount = cn.totalAmount ?: 0.0
                    val subtotal = cn.subtotal ?: totalAmount
                    val taxAmount = cn.taxAmount ?: 0.0
                    val status = when (cn.status?.trim()?.lowercase()) {
                        "void", "cancelled" -> "VOID"
                        "closed" -> "CLOSED"
                        "open" -> "OPEN"
                        else -> "ACTIVE"
                    }
                    CreditNoteEntity(
                        id = 0L,
                        companyId = companyId,
                        creditNoteNumber = cn.creditNoteNumber,
                        customerName = cn.contactName ?: "Customer",
                        customerPhone = cn.contactPhone ?: "",
                        orderId = cn.orderId,
                        originalInvoiceNumber = cn.originalInvoiceNo ?: "",
                        itemsSummary = cn.itemsSummary ?: "",
                        reason = cn.reason ?: "Return",
                        notes = cn.notes ?: "",
                        subtotal = subtotal,
                        taxAmount = taxAmount,
                        totalAmount = totalAmount,
                        status = status,
                        isApplied = cn.isApplied ?: cn.allocations.isNotEmpty(),
                        godownId = cn.godownId,
                        syncStatus = "SYNCED",
                        serverCreditNoteId = cn.id,
                        discountType = cn.discountType,
                        discountMode = cn.discountMode,
                        discountValue = cn.discountValue ?: 0.0,
                        discountAmount = cn.discountAmount ?: 0.0,
                        isDiscountBeforeTax = cn.isDiscountBeforeTax ?: true,
                        createdAt = com.digitalchopda.shared.util.DateTimeUtils.parseIsoDateToMillis(cn.createdAt ?: cn.creditNoteDate)
                            .takeIf { it > 0L } ?: com.digitalchopda.shared.currentEpochMillis()
                    )
                }
                lastCreditNotesPageHasMore = res.header("X-Has-More")?.equals("true", ignoreCase = true)
                Result.success(mapped)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun ensureCreditNoteCachedInRoom(companyId: Long, creditNote: CreditNoteEntity): Long {
        if (creditNote.id > 0L) return creditNote.id
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            val all = db.creditNoteDao().getAllCreditNotesSync(companyId)
            val existing = creditNote.serverCreditNoteId?.let { srvId -> all.firstOrNull { it.serverCreditNoteId == srvId } }
                ?: all.firstOrNull { it.creditNoteNumber == creditNote.creditNoteNumber }
            if (existing != null) {
                db.creditNoteDao().updateCreditNote(creditNote.copy(id = existing.id))
                existing.id
            } else {
                db.creditNoteDao().insertCreditNote(creditNote)
            }
        }
    }
}

class ProductRepository(
    private val db: ChopdaDatabase,
    private val apiService: ChopdaApiService? = null,
    private val pdfStorage: PdfScratchStorage? = null
) {
    fun getProducts(companyId: Long): Flow<List<Product>> {
        return db.productDao().getProductsForCompany(companyId).map { list ->
            list.map { it.toDomain() }
        }
    }

    fun getRecentProducts(companyId: Long, limit: Int = 250): Flow<List<Product>> {
        return db.productDao().getRecentProductsForCompany(companyId, limit).map { list ->
            list.map { it.toDomain() }
        }
    }

    fun searchProducts(companyId: Long, query: String): Flow<List<Product>> {
        return db.productDao().searchProducts(companyId, query).map { list ->
            list.map { it.toDomain() }
        }
    }

    fun getProductCount(companyId: Long): Flow<Int> {
        return db.productDao().getProductCount(companyId)
    }

    private fun com.digitalchopda.shared.network.ApiProductDto.toDomain(companyId: Long): Product = Product(
        id = 0L,
        companyId = companyId,
        name = name,
        defaultPrice = defaultPrice,
        hsnCode = hsnCode,
        gstRate = gstRate ?: 18.0,
        unit = unit ?: "PCS",
        stockQuantity = stockQuantity,
        minStockAlert = minStockAlert ?: 5.0,
        purchasePrice = purchasePrice ?: 0.0,
        sku = sku,
        barcode = barcode,
        primaryImageUrl = primaryImageUrl,
        wholesalePrice = wholesalePrice,
        wholesaleQuantity = wholesaleQuantity ?: 0.0,
        batchNumber = batchNumber,
        expiryDate = expiryDate,
        showInOnlineStore = showInOnlineStore ?: true,
        isTaxIncluded = isTaxInclusive,
        onlinePrice = onlinePrice,
        categoryId = categoryId,
        categoryName = categoryName,
        itemType = itemType ?: "product",
        mrp = mrp,
        description = description,
        alternateUnit = alternateUnit,
        unitConversionRate = unitConversionRate,
        serverProductId = id
    )

    suspend fun fetchProductsSummary(): Result<com.digitalchopda.shared.network.ApiProductsSummaryResponse> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline"))
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            try {
                val res = api.getProductsSummary()
                val body = res.body()
                if (res.isSuccessful && body != null) {
                    Result.success(body)
                } else {
                    Result.failure(IllegalStateException("HTTP ${res.code()}"))
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    var lastProductsPageHasMore: Boolean? = null
        private set

    suspend fun fetchProductsPage(
        companyId: Long,
        categoryId: Long? = null,
        itemType: String? = null,
        query: String? = null,
        gstRate: Double? = null,
        stockFilter: String? = null,
        page: Int = 1,
        limit: Int = 50
    ): Result<List<Product>> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline mode"))
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            try {
                val res = api.getProducts(
                    categoryId = categoryId,
                    itemType = itemType,
                    query = query,
                    gstRate = gstRate,
                    stockFilter = stockFilter,
                    page = page,
                    limit = limit
                )
                if (!res.isSuccessful || res.body() == null) {
                    return@withContext Result.failure(IllegalStateException("Failed to fetch products (${res.code()})"))
                }
                val mapped = res.body()!!
                    .filter { (it.businessId ?: companyId) == companyId }
                    .map { it.toDomain(companyId) }
                lastProductsPageHasMore = res.header("X-Has-More")?.equals("true", ignoreCase = true)
                Result.success(mapped)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun searchProductsRemote(companyId: Long, query: String): List<Product> {
        val api = apiService ?: return emptyList()
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            try {
                val res = api.searchProducts(query.trim())
                if (!res.isSuccessful || res.body() == null) return@withContext emptyList()
                res.body()!!.map { it.toDomain(companyId) }
            } catch (_: Exception) {
                emptyList()
            }
        }
    }

    suspend fun ensureProductCachedInRoom(companyId: Long, product: Product): Long {
        if (product.id > 0L) return product.id
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            val srvId = product.serverProductId
            val existing = (if (srvId != null && srvId > 0L) db.productDao().getProductByServerId(companyId, srvId) else null)
                ?: db.productDao().getProductByName(companyId, product.name)
            val entity = ProductEntity(
                id = existing?.id ?: 0L,
                companyId = companyId,
                name = product.name,
                defaultPrice = product.defaultPrice,
                hsnCode = product.hsnCode ?: existing?.hsnCode,
                gstRate = product.gstRate,
                unit = product.unit,
                stockQuantity = product.stockQuantity,
                minStockAlert = product.minStockAlert,
                purchasePrice = product.purchasePrice,
                sku = product.sku ?: existing?.sku,
                barcode = product.barcode ?: existing?.barcode,
                version = existing?.version ?: 1,
                syncStatus = "SYNCED",
                serverProductId = product.serverProductId ?: existing?.serverProductId,
                primaryImageUrl = product.primaryImageUrl ?: existing?.primaryImageUrl,
                wholesalePrice = product.wholesalePrice ?: existing?.wholesalePrice,
                wholesaleQuantity = product.wholesaleQuantity,
                batchNumber = product.batchNumber ?: existing?.batchNumber,
                expiryDate = product.expiryDate ?: existing?.expiryDate,
                hasBatches = existing?.hasBatches ?: false,
                hasSerials = existing?.hasSerials ?: false,
                showInOnlineStore = product.showInOnlineStore,
                isTaxIncluded = product.isTaxIncluded,
                onlinePrice = product.onlinePrice ?: existing?.onlinePrice,
                categoryId = product.categoryId ?: existing?.categoryId,
                categoryName = product.categoryName ?: existing?.categoryName,
                itemType = product.itemType,
                mrp = product.mrp ?: existing?.mrp,
                description = product.description ?: existing?.description,
                alternateUnit = product.alternateUnit ?: existing?.alternateUnit,
                unitConversionRate = product.unitConversionRate ?: existing?.unitConversionRate,
                createdAt = existing?.createdAt ?: currentEpochMillis()
            )
            db.productDao().upsertProduct(entity).let { insertedId ->
                existing?.id ?: insertedId
            }
        }
    }

    suspend fun getProductById(id: Long): Product? {
        return db.productDao().getProductById(id)?.toDomain()
    }

    suspend fun getProductByServerId(companyId: Long, serverProductId: Long): Product? {
        return db.productDao().getProductByServerId(companyId, serverProductId)?.toDomain()
    }

    suspend fun getProductByName(companyId: Long, name: String): Product? {
        val norm = name.trim().lowercase()
        if (norm.isBlank()) return null
        return db.productDao().getProductsForCompany(companyId)
            .firstOrNull()
            ?.firstOrNull { it.name.trim().lowercase() == norm }
            ?.toDomain()
    }

    fun observeProductById(id: Long): Flow<Product?> {
        return db.productDao().observeProductById(id).map { it?.toDomain() }
    }

    fun getProductCustomerPurchases(companyId: Long, productName: String): Flow<List<com.digitalchopda.shared.domain.model.ProductCustomerPurchase>> {
        return db.invoiceDao().getRecentInvoicesFlow(companyId, limit = 250).map { invoices ->
            val purchases = mutableListOf<com.digitalchopda.shared.domain.model.ProductCustomerPurchase>()
            val normTargetName = productName.trim().lowercase()
            for (inv in invoices) {
                val parsedItems = com.digitalchopda.shared.core.document.DocumentItemParser.parseLineItems(
                    itemsJson = inv.itemsJson,
                    itemsSummary = inv.itemsSummary,
                    defaultSubtotal = inv.subtotal
                )
                for (item in parsedItems) {
                    val itemTitleNorm = item.title.trim().lowercase()
                    if (itemTitleNorm == normTargetName || itemTitleNorm.contains(normTargetName) || normTargetName.contains(itemTitleNorm)) {
                        purchases.add(
                            com.digitalchopda.shared.domain.model.ProductCustomerPurchase(
                                invoiceId = inv.id,
                                invoiceNumber = inv.invoiceNumber,
                                customerName = inv.customerName.ifBlank { "Cash Customer" },
                                customerPhone = inv.customerPhone,
                                quantity = item.quantity,
                                unitPrice = item.unitPrice,
                                totalAmount = item.total,
                                invoiceDate = inv.createdAt,
                                status = inv.status
                            )
                        )
                    }
                }
            }
            purchases.sortedByDescending { it.invoiceDate }
        }
    }

    fun getProductSupplierReceipts(companyId: Long, productName: String): Flow<List<com.digitalchopda.shared.domain.model.ProductSupplierReceipt>> {
        return db.purchaseDao().getRecentPurchasesForCompany(companyId, limit = 250).map { purchases ->
            val receipts = mutableListOf<com.digitalchopda.shared.domain.model.ProductSupplierReceipt>()
            val normTargetName = productName.trim().lowercase()
            for (p in purchases) {
                val items = db.purchaseDao().getPurchaseItems(p.id)
                for (item in items) {
                    val itemNorm = item.productName.trim().lowercase()
                    if (itemNorm == normTargetName || itemNorm.contains(normTargetName) || normTargetName.contains(itemNorm)) {
                        val supplier = db.supplierDao().getSupplierById(p.supplierId)
                        receipts.add(
                            com.digitalchopda.shared.domain.model.ProductSupplierReceipt(
                                purchaseId = p.id,
                                purchaseNumber = p.purchaseNumber,
                                supplierName = supplier?.name ?: "Supplier #${p.supplierId}",
                                supplierPhone = supplier?.phone ?: "",
                                quantity = item.quantity,
                                unitPrice = item.unitPrice,
                                totalAmount = item.totalAmount,
                                purchaseDate = p.purchaseDate
                            )
                        )
                    }
                }
            }
            receipts.sortedByDescending { it.purchaseDate }
        }
    }

    suspend fun syncPendingProducts(companyId: Long): Int {
        val api = apiService ?: return 0
        val pending = db.productDao().getPendingSyncProducts(companyId)
        var syncedCount = 0
        var transientFailures = 0
        var lastTransientError: String? = null
        val unsyncedInvoicesForCompany = db.invoiceDao().getPendingSyncInvoices()
            .filter { it.companyId == companyId && (it.serverOrderId == null || it.serverOrderId <= 0L) }
        val unsyncedCreditNotesForCompany = db.creditNoteDao().getPendingSyncCreditNotes()
            .filter { it.companyId == companyId && (it.serverCreditNoteId == null || it.serverCreditNoteId <= 0L) }
        val unsyncedPurchasesForCompany = db.purchaseDao().getPendingSyncPurchases()
            .filter { it.companyId == companyId && (it.serverPurchaseId == null || it.serverPurchaseId <= 0L) }
        val unsyncedAdjustmentsForCompany = db.stockAdjustmentDao().getPendingSyncAdjustments()
            .filter { it.companyId == companyId }
        for (prod in pending) {
            try {
                // For brand-new offline products (serverProductId == null), recover opening stock by
                // reversing pending offline invoice deductions, credit-note returns, purchase inward qty,
                // and manual stock adjustments so the backend does not double-adjust stock on sync.
                val uploadStockQuantity = if (prod.serverProductId == null || prod.serverProductId <= 0L) {
                    var soldPending = 0.0
                    for (inv in unsyncedInvoicesForCompany) {
                        val parsed = com.digitalchopda.shared.core.document.DocumentItemParser.parseLineItems(
                            itemsJson = inv.itemsJson,
                            itemsSummary = inv.itemsSummary
                        )
                        soldPending += parsed
                            .filter { (it.productId != null && it.productId == prod.id) || it.title.equals(prod.name, ignoreCase = true) }
                            .sumOf { it.quantity }
                    }
                    var returnedPending = 0.0
                    for (cn in unsyncedCreditNotesForCompany) {
                        val parsed = com.digitalchopda.shared.core.document.DocumentItemParser.parseLineItems(
                            itemsJson = cn.itemsJson,
                            itemsSummary = cn.itemsSummary
                        )
                        returnedPending += parsed
                            .filter { (it.productId != null && it.productId == prod.id) || it.title.equals(prod.name, ignoreCase = true) }
                            .sumOf { it.quantity }
                    }
                    var purchasedPending = 0.0
                    for (pur in unsyncedPurchasesForCompany) {
                        val pItems = db.purchaseDao().getPurchaseItems(pur.id)
                        purchasedPending += pItems
                            .filter { it.productId == prod.id || it.productName.equals(prod.name, ignoreCase = true) }
                            .sumOf { it.quantity }
                    }
                    val adjustedPending = unsyncedAdjustmentsForCompany
                        .filter { it.productId == prod.id }
                        .sumOf { adj ->
                            when (adj.adjustmentType.uppercase()) {
                                "IN", "ADD", "PURCHASE", "OPENING", "RETURN" -> adj.quantity
                                "OUT", "REMOVE", "SALE", "DAMAGE", "REDUCE" -> -adj.quantity
                                else -> 0.0
                            }
                        }
                    (prod.stockQuantity + soldPending - returnedPending - purchasedPending - adjustedPending).coerceAtLeast(0.0)
                } else {
                    prod.stockQuantity
                }
                val req = com.digitalchopda.shared.network.ApiCreateProductRequest(
                    name = prod.name.trim(),
                    defaultPrice = prod.defaultPrice,
                    hsnCode = prod.hsnCode?.trim()?.ifBlank { null },
                    gstRate = prod.gstRate,
                    barcode = prod.barcode,
                    sku = prod.sku,
                    isTaxInclusive = prod.isTaxIncluded,
                    stockQuantity = uploadStockQuantity,
                    minStockAlert = prod.minStockAlert,
                    purchasePrice = prod.purchasePrice,
                    primaryImageUrl = prod.primaryImageUrl,
                    wholesalePrice = prod.wholesalePrice,
                    wholesaleQuantity = if (prod.wholesaleQuantity > 0) prod.wholesaleQuantity else null,
                    batchNumber = prod.batchNumber,
                    expiryDate = prod.expiryDate,
                    showInOnlineStore = prod.showInOnlineStore,
                    onlinePrice = prod.onlinePrice,
                    unit = prod.unit,
                    categoryId = prod.categoryId,
                    itemType = prod.itemType,
                    mrp = prod.mrp,
                    description = prod.description,
                    alternateUnit = prod.alternateUnit,
                    unitConversionRate = prod.unitConversionRate
                )
                val res = if (prod.serverProductId != null && prod.serverProductId > 0L) {
                    api.updateProduct(prod.serverProductId, req, businessIdOverride = prod.companyId)
                } else {
                    api.createProduct(req, businessIdOverride = prod.companyId)
                }
                if (res.isSuccessful && res.body() != null) {
                    db.productDao().markProductSynced(prod.id, res.body()!!.id, "SYNCED")
                    syncedCount++
                } else if (res.code() == 409) {
                    val lookup = runCatching { api.getProducts(query = prod.name, limit = 25) }.getOrNull()
                    val existing = lookup?.takeIf { it.isSuccessful }?.body()?.firstOrNull {
                        it.name.trim().equals(prod.name.trim(), ignoreCase = true)
                    }
                    if (existing != null && existing.id > 0L) {
                        db.productDao().markProductSynced(prod.id, existing.id, "SYNCED")
                        platformLog("i", "ProductRepo", "Resolved 409 duplicate product '${prod.name}' to server id=${existing.id}")
                        syncedCount++
                    } else {
                        val errMsg = extractApiError(res.errorBodyText(), "Product conflict (HTTP 409)")
                        platformLog("w", "ProductRepo", "Could not resolve 409 product '${prod.name}': $errMsg")
                        transientFailures++
                        lastTransientError = errMsg
                    }
                } else if (res.code() in 400..499 && res.code() !in listOf(401, 408, 429)) {
                    val errMsg = extractApiError(res.errorBodyText(), "Rejected by server (HTTP ${res.code()})")
                    platformLog("e", "ProductRepo", "Permanent rejection syncing product ${prod.name} (HTTP ${res.code()}): $errMsg")
                    db.productDao().updateSyncStatus(prod.id, "FAILED")
                } else {
                    val errMsg = extractApiError(res.errorBodyText(), "HTTP ${res.code()}")
                    platformLog("w", "ProductRepo", "Transient failure syncing product ${prod.name} (code=${res.code()}): $errMsg")
                    transientFailures++
                    lastTransientError = errMsg
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                platformLog("w", "ProductRepo", "Pending product push failed for ${prod.name}: ${e.message}")
                transientFailures++
                lastTransientError = e.message
            }
        }
        if (transientFailures > 0) {
            throw IllegalStateException("Pending product sync deferred ($transientFailures failed: ${lastTransientError ?: "network unavailable"})")
        }
        return syncedCount
    }

    suspend fun syncProductsWithServer(
        companyId: Long,
        serverProducts: List<com.digitalchopda.shared.network.ApiProductDto>? = null,
        pruneMissing: Boolean = true
    ): Result<Int> {
        val api = apiService ?: return Result.failure(IllegalStateException("No network client"))
        return try {
            try {
                syncPendingProducts(companyId)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (_: Exception) {}

            val remoteList: List<com.digitalchopda.shared.network.ApiProductDto> = if (serverProducts != null) {
                serverProducts
            } else {
                val res = api.getProducts()
                if (res.isSuccessful && res.body() != null) {
                    res.body()!!
                } else {
                    return Result.failure(Exception("Failed to fetch products: ${res.code()}"))
                }
            }

            db.runInWriteTransaction {
                val currentProducts = db.productDao().getAllProductsSync(companyId)
                val byServerId = currentProducts.filter { it.serverProductId != null }.associateBy { it.serverProductId!! }
                val byName = currentProducts.associateBy { it.name }
                val byLowerName = currentProducts.associateBy { it.name.trim().lowercase() }
                val remoteProductIds = HashSet<Long>(remoteList.size)

                for (p in remoteList) {
                    if (p.businessId != null && p.businessId != companyId) continue
                    remoteProductIds.add(p.id)
                    val existing = byServerId[p.id] ?: byName[p.name] ?: byLowerName[p.name.trim().lowercase()]
                    val entity = ProductEntity(
                        id = existing?.id ?: 0,
                        companyId = companyId,
                        name = p.name,
                        defaultPrice = p.defaultPrice,
                        hsnCode = p.hsnCode ?: existing?.hsnCode,
                        gstRate = p.gstRate ?: existing?.gstRate ?: 18.0,
                        unit = p.unit ?: existing?.unit ?: "PCS",
                        stockQuantity = p.stockQuantity ?: existing?.stockQuantity ?: 0.0,
                        minStockAlert = p.minStockAlert ?: existing?.minStockAlert ?: 5.0,
                        purchasePrice = p.purchasePrice ?: existing?.purchasePrice ?: 0.0,
                        sku = p.sku ?: existing?.sku,
                        barcode = p.barcode ?: existing?.barcode,
                        version = existing?.version ?: 1,
                        syncStatus = "SYNCED",
                        serverProductId = p.id,
                        primaryImageUrl = p.primaryImageUrl ?: existing?.primaryImageUrl,
                        wholesalePrice = p.wholesalePrice ?: existing?.wholesalePrice,
                        wholesaleQuantity = p.wholesaleQuantity ?: existing?.wholesaleQuantity ?: 0.0,
                        batchNumber = p.batchNumber ?: existing?.batchNumber,
                        expiryDate = p.expiryDate ?: existing?.expiryDate,
                        showInOnlineStore = p.showInOnlineStore ?: existing?.showInOnlineStore ?: true,
                        isTaxIncluded = p.isTaxInclusive,
                        onlinePrice = p.onlinePrice ?: existing?.onlinePrice,
                        categoryId = p.categoryId ?: existing?.categoryId,
                        categoryName = p.categoryName ?: existing?.categoryName,
                        itemType = p.itemType ?: existing?.itemType ?: "product",
                        mrp = p.mrp ?: existing?.mrp,
                        description = p.description ?: existing?.description,
                        alternateUnit = p.alternateUnit ?: existing?.alternateUnit,
                        unitConversionRate = p.unitConversionRate ?: existing?.unitConversionRate,
                        createdAt = existing?.createdAt ?: currentEpochMillis()
                    )
                    db.productDao().upsertProduct(entity)
                }

                val isTruncatedFastSync = serverProducts != null && remoteList.size >= 500
                if (pruneMissing && !isTruncatedFastSync) {
                    for (sp in currentProducts) {
                        if (sp.companyId == companyId && (
                                (sp.serverProductId != null && sp.serverProductId !in remoteProductIds && sp.syncStatus == "SYNCED") ||
                                (sp.serverProductId == null && sp.syncStatus == "SYNCED")
                            )
                        ) {
                            db.productDao().deleteProduct(sp.id)
                        }
                    }
                }

                val groupedProducts = currentProducts
                    .filter { it.serverProductId != null && it.serverProductId in remoteProductIds }
                    .groupBy { it.serverProductId!! }
                for ((_, duplicates) in groupedProducts) {
                    if (duplicates.size > 1) {
                        for (dup in duplicates.sortedByDescending { it.id }.drop(1)) {
                            db.productDao().deleteProduct(dup.id)
                        }
                    }
                }
            }

            com.digitalchopda.shared.core.network.SyncCoordinator.markSynced("products:$companyId")
            Result.success(remoteList.size)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addProduct(product: Product): Result<Long> {
        val trimmedName = product.name.trim()
        if (trimmedName.isBlank()) {
            return Result.failure(IllegalArgumentException("Product name is required"))
        }
        val existing = db.productDao().getProductByName(product.companyId, trimmedName)
        if (existing != null) {
            return Result.failure(IllegalArgumentException("That product already exists in your catalog"))
        }
        val entity = ProductEntity(
            companyId = product.companyId,
            name = trimmedName,
            defaultPrice = product.defaultPrice,
            hsnCode = product.hsnCode?.trim()?.ifBlank { null },
            gstRate = product.gstRate,
            unit = product.unit.trim().ifBlank { "PCS" },
            stockQuantity = product.stockQuantity,
            minStockAlert = product.minStockAlert,
            purchasePrice = product.purchasePrice,
            sku = product.sku?.trim()?.ifBlank { null },
            barcode = product.barcode?.trim()?.ifBlank { null },
            primaryImageUrl = product.primaryImageUrl,
            wholesalePrice = product.wholesalePrice,
            wholesaleQuantity = product.wholesaleQuantity,
            batchNumber = product.batchNumber,
            expiryDate = product.expiryDate,
            showInOnlineStore = product.showInOnlineStore,
            isTaxIncluded = product.isTaxIncluded,
            onlinePrice = product.onlinePrice,
            categoryId = product.categoryId,
            categoryName = product.categoryName,
            itemType = product.itemType,
            mrp = product.mrp,
            description = product.description,
            alternateUnit = product.alternateUnit,
            unitConversionRate = product.unitConversionRate,
            syncStatus = if (apiService != null) "SYNCING" else "PENDING_SYNC"
        )
        return try {
            val id = db.productDao().insertProduct(entity)
            if (apiService != null) {
                try {
                    val req = com.digitalchopda.shared.network.ApiCreateProductRequest(
                        name = trimmedName,
                        defaultPrice = product.defaultPrice,
                        hsnCode = product.hsnCode?.trim()?.ifBlank { null },
                        gstRate = product.gstRate,
                        barcode = entity.barcode,
                        sku = entity.sku,
                        isTaxInclusive = product.isTaxIncluded,
                        stockQuantity = entity.stockQuantity,
                        minStockAlert = entity.minStockAlert,
                        purchasePrice = entity.purchasePrice,
                        primaryImageUrl = product.primaryImageUrl,
                        wholesalePrice = product.wholesalePrice,
                        wholesaleQuantity = if (product.wholesaleQuantity > 0) product.wholesaleQuantity else null,
                        batchNumber = product.batchNumber,
                        expiryDate = product.expiryDate,
                        showInOnlineStore = product.showInOnlineStore,
                        onlinePrice = product.onlinePrice,
                        unit = entity.unit,
                        categoryId = entity.categoryId,
                        itemType = entity.itemType,
                        mrp = entity.mrp,
                        description = entity.description,
                        alternateUnit = entity.alternateUnit,
                        unitConversionRate = entity.unitConversionRate
                    )
                    val remoteRes = apiService.createProduct(req)
                    if (remoteRes.isSuccessful && remoteRes.body() != null) {
                        val remote = remoteRes.body()!!
                        db.productDao().updateProduct(entity.copy(id = id, serverProductId = remote.id, syncStatus = "SYNCED"))
                    } else if (remoteRes.code() in 400..499 && remoteRes.code() !in listOf(401, 408, 429)) {
                        val errMsg = extractApiError(
                            remoteRes.errorBodyText() ?: "{}",
                            "Failed to create product (${remoteRes.code()})"
                        )
                        db.productDao().deleteProduct(id)
                        return Result.failure(IllegalStateException(errMsg))
                    } else {
                        db.productDao().updateProduct(entity.copy(id = id, syncStatus = "PENDING_SYNC"))
                    }
                } catch (e: Exception) {
                    db.productDao().updateProduct(entity.copy(id = id, syncStatus = "PENDING_SYNC"))
                    platformLog("e", "ProductRepo", "Failed to sync created product to server: ${e.message}")
                }
            }
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateProduct(product: Product): Result<Unit> {
        val trimmedName = product.name.trim()
        if (trimmedName.isBlank()) {
            return Result.failure(IllegalArgumentException("Product name is required"))
        }
        val existing = db.productDao().getProductByName(product.companyId, trimmedName)
        if (existing != null && existing.id != product.id) {
            return Result.failure(IllegalArgumentException("Another product with that name already exists"))
        }
        val existingEntity = db.productDao().getProductById(product.id)
        val entity = ProductEntity(
            id = product.id,
            companyId = product.companyId,
            name = trimmedName,
            defaultPrice = product.defaultPrice,
            hsnCode = product.hsnCode?.trim()?.ifBlank { null },
            gstRate = product.gstRate,
            unit = product.unit.trim().ifBlank { "PCS" },
            stockQuantity = product.stockQuantity,
            minStockAlert = product.minStockAlert,
            purchasePrice = product.purchasePrice,
            sku = product.sku?.trim()?.ifBlank { null },
            barcode = product.barcode?.trim()?.ifBlank { null },
            primaryImageUrl = product.primaryImageUrl ?: existingEntity?.primaryImageUrl,
            wholesalePrice = product.wholesalePrice,
            wholesaleQuantity = product.wholesaleQuantity,
            batchNumber = product.batchNumber,
            expiryDate = product.expiryDate,
            showInOnlineStore = product.showInOnlineStore,
            isTaxIncluded = product.isTaxIncluded,
            onlinePrice = product.onlinePrice,
            categoryId = product.categoryId,
            categoryName = product.categoryName,
            itemType = product.itemType,
            mrp = product.mrp,
            description = product.description,
            alternateUnit = product.alternateUnit,
            unitConversionRate = product.unitConversionRate,
            version = (existingEntity?.version ?: 1) + 1,
            syncStatus = "PENDING_SYNC",
            serverProductId = existingEntity?.serverProductId,
            createdAt = product.createdAt
        )
        return try {
            db.productDao().updateProduct(entity)
            if (apiService != null && existingEntity?.serverProductId != null) {
                try {
                    val req = com.digitalchopda.shared.network.ApiCreateProductRequest(
                        name = trimmedName,
                        defaultPrice = product.defaultPrice,
                        hsnCode = product.hsnCode?.trim() ?: "",
                        gstRate = product.gstRate,
                        barcode = entity.barcode ?: "",
                        sku = entity.sku ?: "",
                        isTaxInclusive = product.isTaxIncluded,
                        stockQuantity = entity.stockQuantity,
                        minStockAlert = entity.minStockAlert,
                        purchasePrice = entity.purchasePrice,
                        primaryImageUrl = entity.primaryImageUrl,
                        wholesalePrice = entity.wholesalePrice,
                        wholesaleQuantity = if (entity.wholesaleQuantity > 0) entity.wholesaleQuantity else null,
                        batchNumber = entity.batchNumber ?: "",
                        expiryDate = entity.expiryDate ?: "",
                        showInOnlineStore = entity.showInOnlineStore,
                        onlinePrice = entity.onlinePrice,
                        unit = entity.unit,
                        categoryId = entity.categoryId,
                        itemType = entity.itemType,
                        mrp = entity.mrp,
                        description = entity.description ?: "",
                        alternateUnit = entity.alternateUnit ?: "",
                        unitConversionRate = entity.unitConversionRate
                    )
                    val remoteRes = apiService.updateProduct(existingEntity.serverProductId, req, businessIdOverride = product.companyId)
                    if (remoteRes.isSuccessful) {
                        db.productDao().updateProduct(entity.copy(syncStatus = "SYNCED"))
                    } else if (remoteRes.code() in 400..499 && remoteRes.code() !in listOf(401, 408, 429)) {
                        val errMsg = extractApiError(
                            remoteRes.errorBodyText() ?: "{}",
                            "Failed to update product (${remoteRes.code()})"
                        )
                        db.productDao().updateProduct(existingEntity)
                        return Result.failure(IllegalStateException(errMsg))
                    }
                } catch (e: Exception) {
                    platformLog("e", "ProductRepo", "Failed to update product on server: ${e.message}")
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getLowStockProducts(companyId: Long): Flow<List<Product>> {
        return db.productDao().getLowStockProducts(companyId).map { list ->
            list.map { it.toDomain() }
        }
    }

    fun getStockHistory(companyId: Long, productId: Long): Flow<List<StockAdjustment>> {
        return db.stockAdjustmentDao().getAdjustmentsForProduct(companyId, productId).map { list ->
            list.map { it.toDomain() }
        }
    }

    suspend fun adjustStock(
        companyId: Long,
        productId: Long,
        adjustmentType: String,
        quantity: Double,
        reason: String = "Manual Adjustment",
        notes: String? = null,
        godownId: Long? = null
    ): Result<StockAdjustment> {
        if (!listOf("add", "reduce", "set").contains(adjustmentType.lowercase())) {
            return Result.failure(IllegalArgumentException("adjustmentType must be 'add', 'reduce', or 'set'"))
        }
        if (quantity < 0) {
            return Result.failure(IllegalArgumentException("quantity must be non-negative"))
        }

        return try {
            val product = db.productDao().getProductById(productId)
                ?: return Result.failure(IllegalArgumentException("Product not found"))

            val prevStock = product.stockQuantity
            val newStock = when (adjustmentType.lowercase()) {
                "add" -> prevStock + quantity
                "reduce" -> (prevStock - quantity).coerceAtLeast(0.0)
                "set" -> quantity
                else -> prevStock
            }

            db.productDao().updateProduct(
                product.copy(
                    stockQuantity = newStock,
                    version = product.version + 1
                )
            )

            val adjustmentEntity = StockAdjustmentEntity(
                companyId = companyId,
                productId = productId,
                adjustmentType = adjustmentType.lowercase(),
                quantity = quantity,
                previousStock = prevStock,
                newStock = newStock,
                reason = reason,
                notes = notes,
                godownId = godownId
            )
            val adjId = db.stockAdjustmentDao().insertAdjustment(adjustmentEntity)

            if (apiService != null && product.serverProductId != null) {
                try {
                    val req = com.digitalchopda.shared.network.ApiStockAdjustmentRequest(
                        productId = product.serverProductId,
                        adjustmentType = adjustmentType.lowercase(),
                        quantity = quantity,
                        reason = reason,
                        notes = notes,
                        godownId = godownId,
                        clientReferenceId = adjustmentEntity.clientReferenceId
                    )
                    val res = apiService.adjustStock(req)
                    if (res.isSuccessful) {
                        db.stockAdjustmentDao().markAdjustmentSynced(adjId, "SYNCED")
                    } else if (res.code() in 400..499 && res.code() !in listOf(401, 408, 429)) {
                        val errMsg = extractApiError(
                            res.errorBodyText() ?: "{}",
                            "Stock adjustment rejected (${res.code()})"
                        )
                        db.productDao().updateProduct(product)
                        db.stockAdjustmentDao().markAdjustmentSynced(adjId, "FAILED")
                        return Result.failure(IllegalStateException(errMsg))
                    }
                } catch (e: Exception) {
                    platformLog("w", "ProductRepo", "Stock adjustment live sync deferred: ${e.message}")
                }
            }

            Result.success(adjustmentEntity.copy(id = adjId).toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun syncPendingStockAdjustments(): Int {
        val api = apiService ?: return 0
        val pending = db.stockAdjustmentDao().getPendingSyncAdjustments()
        var count = 0
        var transientFailures = 0
        var lastTransientError: String? = null
        for (adj in pending) {
            try {
                val prod = db.productDao().getProductById(adj.productId)
                if (prod == null || prod.syncStatus == "FAILED") {
                    db.stockAdjustmentDao().markAdjustmentSynced(adj.id, "FAILED")
                    continue
                }
                val serverProdId = prod.serverProductId
                if (serverProdId == null || serverProdId <= 0L) {
                    if (prod.syncStatus in listOf("PENDING_SYNC", "SYNCING")) {
                        transientFailures++
                        lastTransientError = "Product pending sync"
                    } else {
                        db.stockAdjustmentDao().markAdjustmentSynced(adj.id, "FAILED")
                    }
                    continue
                }
                val req = com.digitalchopda.shared.network.ApiStockAdjustmentRequest(
                    productId = serverProdId,
                    adjustmentType = adj.adjustmentType,
                    quantity = adj.quantity,
                    reason = adj.reason,
                    notes = adj.notes,
                    godownId = adj.godownId,
                    clientReferenceId = adj.clientReferenceId.ifBlank { null }
                )
                val res = api.adjustStock(req, businessIdOverride = adj.companyId)
                if (res.isSuccessful) {
                    db.stockAdjustmentDao().markAdjustmentSynced(adj.id, "SYNCED")
                    count++
                } else if (res.code() in 400..499 && res.code() !in listOf(401, 408, 429)) {
                    val errMsg = extractApiError(res.errorBodyText(), "Rejected by server (HTTP ${res.code()})")
                    platformLog("e", "ProductRepo", "Permanent rejection syncing adjustment ${adj.id} (HTTP ${res.code()}): $errMsg")
                    db.stockAdjustmentDao().markAdjustmentSynced(adj.id, "FAILED")
                } else {
                    val errMsg = extractApiError(res.errorBodyText(), "HTTP ${res.code()}")
                    platformLog("w", "ProductRepo", "Transient failure syncing adjustment ${adj.id} (code=${res.code()}): $errMsg")
                    transientFailures++
                    lastTransientError = errMsg
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                platformLog("w", "ProductRepo", "Transient error syncing adjustment ${adj.id}: ${e.message}")
                transientFailures++
                lastTransientError = e.message
            }
        }
        if (transientFailures > 0) {
            throw IllegalStateException("Pending stock adjustment sync deferred ($transientFailures failed: ${lastTransientError ?: "network unavailable"})")
        }
        return count
    }

    suspend fun fetchProductStockTimeline(localProductId: Long): Result<com.digitalchopda.shared.network.ApiProductStockTimelineResponse> {
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            try {
                val api = apiService ?: return@withContext Result.failure(IllegalStateException("Network unavailable"))
                val localProd = db.productDao().getProductById(localProductId)
                val serverId = localProd?.serverProductId ?: localProductId
                val res = api.getProductStockTimeline(serverId)
                if (res.isSuccessful && res.body() != null) {
                    Result.success(res.body()!!)
                } else {
                    Result.failure(Exception("Failed to load stock timeline (${res.code()})"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun downloadCatalogPdf(
        q: String? = null,
        categoryId: Long? = null,
        gstRate: Double? = null,
        itemType: String? = null,
        stockStatus: String? = null
    ): Result<String> {
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            try {
                val api = apiService ?: return@withContext Result.failure(IllegalStateException("Network unavailable"))
                val res = api.downloadProductCatalogPdf(
                    q = q,
                    categoryId = categoryId,
                    gstRate = gstRate,
                    itemType = itemType,
                    stockStatus = stockStatus
                )
                val bytes = res.bytesData ?: return@withContext Result.failure(Exception("Failed to download catalog (${res.code()})"))
                val path = pdfStorage?.writeTempPdf("catalog", "DigitalChopda_Catalog_${currentEpochMillis()}.pdf", bytes)
                    ?: return@withContext Result.failure(IllegalStateException("PDF storage unavailable"))
                Result.success(path)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun fetchCategories(): Result<List<com.digitalchopda.shared.network.ApiProductCategoryDto>> {
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            try {
                val api = apiService ?: return@withContext Result.failure(IllegalStateException("Network unavailable"))
                val res = api.getProductCategories()
                if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
                else Result.failure(Exception("Failed to fetch categories (${res.code()})"))
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun createCategory(name: String): Result<com.digitalchopda.shared.network.ApiProductCategoryDto> {
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            try {
                val api = apiService ?: return@withContext Result.failure(IllegalStateException("Network unavailable"))
                val res = api.createProductCategory(com.digitalchopda.shared.network.ApiCreateCategoryRequest(name = name.trim()))
                if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
                else Result.failure(Exception("Failed to create category (${res.code()})"))
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    fun observeGodowns(companyId: Long): Flow<List<com.digitalchopda.shared.network.ApiGodownDto>> {
        return db.godownDao().getGodownsFlow(companyId).map { list ->
            list.map {
                com.digitalchopda.shared.network.ApiGodownDto(
                    id = it.id,
                    name = it.name,
                    code = it.code,
                    address = it.address,
                    city = it.city,
                    pincode = it.pincode,
                    managerName = it.managerName,
                    phone = it.phone,
                    isDefault = it.isDefault,
                    isActive = it.isActive,
                    distinctProducts = it.distinctProducts,
                    totalStockQuantity = it.totalStockQuantity,
                    costValuation = it.costValuation,
                    retailValuation = it.retailValuation
                )
            }
        }
    }

    suspend fun syncGodownsFromFastSync(
        companyId: Long,
        godowns: List<com.digitalchopda.shared.network.ApiGodownDto>,
        stocks: List<com.digitalchopda.shared.network.ApiGodownStockItemDto>,
        transfers: List<com.digitalchopda.shared.network.ApiGodownTransferHistoryDto>
    ) {
        if (godowns.isNotEmpty()) {
            db.godownDao().clearGodownsForCompany(companyId)
            db.godownDao().upsertGodowns(
                godowns.map {
                    GodownEntity(
                        id = it.id,
                        companyId = companyId,
                        name = it.name,
                        code = it.code,
                        address = it.address,
                        city = it.city,
                        pincode = it.pincode,
                        managerName = it.managerName,
                        phone = it.phone,
                        isDefault = it.isDefault,
                        isActive = it.isActive,
                        distinctProducts = it.distinctProducts,
                        totalStockQuantity = it.totalStockQuantity,
                        costValuation = it.costValuation,
                        retailValuation = it.retailValuation
                    )
                }
            )
        }
        if (stocks.isNotEmpty()) {
            db.godownDao().clearAllGodownStockForCompany(companyId)
            db.godownDao().upsertGodownStocks(
                stocks.mapIndexed { idx, s ->
                    GodownStockEntity(
                        id = if (s.id > 0L) s.id else (idx.toLong() + 1L),
                        companyId = companyId,
                        godownId = s.godownId,
                        productId = s.productId,
                        batchId = s.batchId,
                        productName = s.productName,
                        sku = s.sku,
                        unit = s.unit,
                        batchNumber = s.batchNumber,
                        expiryDate = s.expiryDate,
                        quantity = s.quantity,
                        purchasePrice = s.purchasePrice,
                        defaultPrice = s.defaultPrice,
                        costValuation = s.costValuation
                    )
                }
            )
        }
        if (transfers.isNotEmpty()) {
            // Upsert only (backend caps stock_transfers at LIMIT 100; never wipe older local transfer history)
            db.godownDao().upsertStockTransfers(
                transfers.map { t ->
                    StockTransferEntity(
                        id = t.id,
                        companyId = companyId,
                        transferNumber = t.transferNumber,
                        transferDate = t.transferDate,
                        sourceGodownId = t.sourceGodownId,
                        destinationGodownId = t.destinationGodownId,
                        sourceGodownName = t.sourceGodownName ?: "Source",
                        destinationGodownName = t.destinationGodownName ?: "Destination",
                        status = t.status,
                        vehicleNumber = t.vehicleNumber,
                        notes = t.notes,
                        itemCount = t.itemCount,
                        totalQuantity = t.totalQuantity
                    )
                }
            )
        }
    }

    suspend fun fetchGodowns(companyId: Long? = null): Result<List<com.digitalchopda.shared.network.ApiGodownDto>> {
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            val activeCid = companyId ?: db.companyDao().getActiveCompany()?.id ?: 1L
            try {
                val api = apiService
                if (api != null) {
                    val res = api.getGodowns()
                    if (res.isSuccessful && res.body() != null) {
                        val list = res.body()!!
                        db.godownDao().clearGodownsForCompany(activeCid)
                        db.godownDao().upsertGodowns(
                            list.map {
                                GodownEntity(
                                    id = it.id,
                                    companyId = activeCid,
                                    name = it.name,
                                    code = it.code,
                                    address = it.address,
                                    city = it.city,
                                    pincode = it.pincode,
                                    managerName = it.managerName,
                                    phone = it.phone,
                                    isDefault = it.isDefault,
                                    isActive = it.isActive,
                                    distinctProducts = it.distinctProducts,
                                    totalStockQuantity = it.totalStockQuantity,
                                    costValuation = it.costValuation,
                                    retailValuation = it.retailValuation
                                )
                            }
                        )
                        return@withContext Result.success(list)
                    }
                }
                val cached = db.godownDao().getGodownsSync(activeCid)
                if (cached.isNotEmpty() || apiService == null) {
                    Result.success(
                        cached.map {
                            com.digitalchopda.shared.network.ApiGodownDto(
                                id = it.id,
                                name = it.name,
                                code = it.code,
                                address = it.address,
                                city = it.city,
                                pincode = it.pincode,
                                managerName = it.managerName,
                                phone = it.phone,
                                isDefault = it.isDefault,
                                isActive = it.isActive,
                                distinctProducts = it.distinctProducts,
                                totalStockQuantity = it.totalStockQuantity,
                                costValuation = it.costValuation,
                                retailValuation = it.retailValuation
                            )
                        }
                    )
                } else {
                    Result.failure(Exception("Failed to fetch godowns"))
                }
            } catch (e: Exception) {
                val cached = db.godownDao().getGodownsSync(activeCid)
                if (cached.isNotEmpty()) {
                    Result.success(
                        cached.map {
                            com.digitalchopda.shared.network.ApiGodownDto(
                                id = it.id,
                                name = it.name,
                                code = it.code,
                                address = it.address,
                                city = it.city,
                                pincode = it.pincode,
                                managerName = it.managerName,
                                phone = it.phone,
                                isDefault = it.isDefault,
                                isActive = it.isActive,
                                distinctProducts = it.distinctProducts,
                                totalStockQuantity = it.totalStockQuantity,
                                costValuation = it.costValuation,
                                retailValuation = it.retailValuation
                            )
                        }
                    )
                } else Result.failure(e)
            }
        }
    }

    suspend fun createGodown(
        name: String,
        city: String? = null,
        isDefault: Boolean = false,
        code: String? = null,
        address: String? = null,
        pincode: String? = null,
        managerName: String? = null,
        phone: String? = null
    ): Result<com.digitalchopda.shared.network.ApiGodownDto> {
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            try {
                val api = apiService ?: return@withContext Result.failure(IllegalStateException("Network unavailable"))
                val res = api.createGodown(
                    com.digitalchopda.shared.network.ApiCreateGodownRequest(
                        name = name.trim(),
                        code = code?.trim()?.ifBlank { null },
                        address = address?.trim()?.ifBlank { null },
                        city = city?.trim()?.ifBlank { null },
                        pincode = pincode?.trim()?.ifBlank { null },
                        managerName = managerName?.trim()?.ifBlank { null },
                        phone = phone?.trim()?.ifBlank { null },
                        isDefault = isDefault
                    )
                )
                if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
                else Result.failure(Exception(extractApiError(res.errorBodyText(), "Failed to create godown (${res.code()})")))
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun updateGodown(
        godownId: Long,
        name: String,
        city: String? = null,
        isDefault: Boolean = false,
        code: String? = null,
        address: String? = null,
        pincode: String? = null,
        managerName: String? = null,
        phone: String? = null
    ): Result<com.digitalchopda.shared.network.ApiGodownDto> {
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            try {
                val api = apiService ?: return@withContext Result.failure(IllegalStateException("Network unavailable"))
                val res = api.updateGodown(
                    godownId,
                    com.digitalchopda.shared.network.ApiCreateGodownRequest(
                        name = name.trim(),
                        code = code?.trim()?.ifBlank { null },
                        address = address?.trim()?.ifBlank { null },
                        city = city?.trim()?.ifBlank { null },
                        pincode = pincode?.trim()?.ifBlank { null },
                        managerName = managerName?.trim()?.ifBlank { null },
                        phone = phone?.trim()?.ifBlank { null },
                        isDefault = isDefault
                    )
                )
                if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
                else Result.failure(Exception(extractApiError(res.errorBodyText(), "Failed to update godown (${res.code()})")))
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun deleteGodown(godownId: Long): Result<Unit> {
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            try {
                val api = apiService ?: return@withContext Result.failure(IllegalStateException("Network unavailable"))
                val res = api.deleteGodown(godownId)
                if (res.isSuccessful) Result.success(Unit)
                else Result.failure(Exception(extractApiError(res.errorBodyText(), "Cannot delete godown (${res.code()})")))
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun fetchGodownStock(godownId: Long, companyId: Long? = null): Result<List<com.digitalchopda.shared.network.ApiGodownStockItemDto>> {
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            val activeCid = companyId ?: db.companyDao().getActiveCompany()?.id ?: 1L
            try {
                val api = apiService
                if (api != null) {
                    val res = api.getGodownStock(godownId)
                    if (res.isSuccessful && res.body() != null) {
                        val rows = res.body()!!
                        db.godownDao().clearGodownStockForGodown(activeCid, godownId)
                        db.godownDao().upsertGodownStocks(
                            rows.mapIndexed { idx, s ->
                                GodownStockEntity(
                                    id = if (s.id > 0L) s.id else (godownId * 100000L + idx + 1L),
                                    companyId = activeCid,
                                    godownId = godownId,
                                    productId = s.productId,
                                    batchId = s.batchId,
                                    productName = s.productName,
                                    sku = s.sku,
                                    unit = s.unit,
                                    batchNumber = s.batchNumber,
                                    expiryDate = s.expiryDate,
                                    quantity = s.quantity,
                                    purchasePrice = s.purchasePrice,
                                    defaultPrice = s.defaultPrice,
                                    costValuation = s.costValuation
                                )
                            }
                        )
                        return@withContext Result.success(rows)
                    }
                }
                val cached = db.godownDao().getGodownStockSync(activeCid, godownId)
                Result.success(
                    cached.map {
                        com.digitalchopda.shared.network.ApiGodownStockItemDto(
                            id = it.id,
                            godownId = it.godownId,
                            productId = it.productId,
                            batchId = it.batchId,
                            productName = it.productName,
                            sku = it.sku,
                            unit = it.unit,
                            defaultPrice = it.defaultPrice,
                            purchasePrice = it.purchasePrice,
                            quantity = it.quantity,
                            costValuation = it.costValuation,
                            batchNumber = it.batchNumber,
                            expiryDate = it.expiryDate
                        )
                    }
                )
            } catch (e: Exception) {
                val cached = db.godownDao().getGodownStockSync(activeCid, godownId)
                if (cached.isNotEmpty()) {
                    Result.success(
                        cached.map {
                            com.digitalchopda.shared.network.ApiGodownStockItemDto(
                                id = it.id,
                                godownId = it.godownId,
                                productId = it.productId,
                                batchId = it.batchId,
                                productName = it.productName,
                                sku = it.sku,
                                unit = it.unit,
                                defaultPrice = it.defaultPrice,
                                purchasePrice = it.purchasePrice,
                                quantity = it.quantity,
                                costValuation = it.costValuation,
                                batchNumber = it.batchNumber,
                                expiryDate = it.expiryDate
                            )
                        }
                    )
                } else Result.failure(e)
            }
        }
    }

    suspend fun setGodownStock(
        godownId: Long,
        productId: Long,
        quantity: Double,
        batchId: Long? = null,
        reason: String? = null
    ): Result<Unit> {
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            try {
                val api = apiService ?: return@withContext Result.failure(IllegalStateException("Network unavailable"))
                val res = api.setGodownStock(
                    godownId,
                    com.digitalchopda.shared.network.ApiSetGodownStockRequest(
                        productId = productId,
                        batchId = batchId,
                        quantity = quantity,
                        reason = reason?.trim()?.ifBlank { null }
                    )
                )
                if (res.isSuccessful) Result.success(Unit)
                else Result.failure(Exception(extractApiError(res.errorBodyText(), "Failed to set godown stock (${res.code()})")))
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun fetchProductGodownStock(localProductId: Long): Result<List<com.digitalchopda.shared.network.ApiProductGodownStockDto>> {
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            try {
                val api = apiService ?: return@withContext Result.failure(IllegalStateException("Network unavailable"))
                val serverId = db.productDao().getProductById(localProductId)?.serverProductId ?: localProductId
                val res = api.getProductGodownStock(serverId)
                if (res.isSuccessful && res.body() != null) Result.success(res.body()!!.breakdown)
                else Result.failure(Exception("Failed to fetch product godown split (${res.code()})"))
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun reconcileGodownDrift(): Result<Unit> {
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            try {
                val api = apiService ?: return@withContext Result.failure(IllegalStateException("Network unavailable"))
                val res = api.reconcileGodownDrift()
                if (res.isSuccessful) Result.success(Unit)
                else Result.failure(Exception(extractApiError(res.errorBodyText(), "Reconciliation failed (${res.code()})")))
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun transferGodownStock(
        sourceGodownId: Long,
        destinationGodownId: Long,
        productId: Long,
        quantity: Double,
        notes: String? = null,
        vehicleNumber: String? = null
    ): Result<Unit> {
        return transferGodownItems(
            sourceGodownId = sourceGodownId,
            destinationGodownId = destinationGodownId,
            items = listOf(productId to quantity),
            notes = notes,
            vehicleNumber = vehicleNumber
        )
    }

    suspend fun transferGodownItems(
        sourceGodownId: Long,
        destinationGodownId: Long,
        items: List<Pair<Long, Double>>,
        notes: String? = null,
        vehicleNumber: String? = null
    ): Result<Unit> {
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            try {
                val api = apiService ?: return@withContext Result.failure(IllegalStateException("Network unavailable"))
                val mappedItems = items.filter { it.second > 0.0 }.map { (prodId, qty) ->
                    val serverProdId = db.productDao().getProductById(prodId)?.serverProductId ?: prodId
                    com.digitalchopda.shared.network.ApiGodownTransferItemRequest(serverProdId, qty)
                }
                if (mappedItems.isEmpty()) {
                    return@withContext Result.failure(IllegalArgumentException("Add at least one item with positive quantity"))
                }
                val res = api.transferGodownStock(
                    com.digitalchopda.shared.network.ApiGodownTransferRequest(
                        sourceGodownId = sourceGodownId,
                        destinationGodownId = destinationGodownId,
                        vehicleNumber = vehicleNumber?.trim()?.ifBlank { null },
                        notes = notes?.trim()?.ifBlank { null },
                        items = mappedItems
                    )
                )
                if (res.isSuccessful) Result.success(Unit)
                else Result.failure(Exception(extractApiError(res.errorBodyText(), "Transfer failed (${res.code()})")))
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun fetchGodownTransferHistory(companyId: Long? = null): Result<List<com.digitalchopda.shared.network.ApiGodownTransferHistoryDto>> {
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            val activeCid = companyId ?: db.companyDao().getActiveCompany()?.id ?: 1L
            try {
                val api = apiService
                if (api != null) {
                    val res = api.getGodownTransferHistory()
                    if (res.isSuccessful && res.body() != null) {
                        val list = res.body()!!
                        db.godownDao().clearStockTransfersForCompany(activeCid)
                        db.godownDao().upsertStockTransfers(
                            list.map { t ->
                                StockTransferEntity(
                                    id = t.id,
                                    companyId = activeCid,
                                    transferNumber = t.transferNumber,
                                    transferDate = t.transferDate,
                                    sourceGodownId = t.sourceGodownId,
                                    destinationGodownId = t.destinationGodownId,
                                    sourceGodownName = t.sourceGodownName ?: "Source",
                                    destinationGodownName = t.destinationGodownName ?: "Destination",
                                    status = t.status,
                                    vehicleNumber = t.vehicleNumber,
                                    notes = t.notes,
                                    itemCount = t.itemCount,
                                    totalQuantity = t.totalQuantity
                                )
                            }
                        )
                        return@withContext Result.success(list)
                    }
                }
                val cached = db.godownDao().getStockTransfersSync(activeCid)
                Result.success(
                    cached.map {
                        com.digitalchopda.shared.network.ApiGodownTransferHistoryDto(
                            id = it.id,
                            transferNumber = it.transferNumber,
                            transferDate = it.transferDate,
                            sourceGodownId = it.sourceGodownId,
                            destinationGodownId = it.destinationGodownId,
                            sourceGodownName = it.sourceGodownName,
                            destinationGodownName = it.destinationGodownName,
                            status = it.status,
                            vehicleNumber = it.vehicleNumber,
                            notes = it.notes,
                            itemCount = it.itemCount,
                            totalQuantity = it.totalQuantity
                        )
                    }
                )
            } catch (e: Exception) {
                val cached = db.godownDao().getStockTransfersSync(activeCid)
                if (cached.isNotEmpty()) {
                    Result.success(
                        cached.map {
                            com.digitalchopda.shared.network.ApiGodownTransferHistoryDto(
                                id = it.id,
                                transferNumber = it.transferNumber,
                                transferDate = it.transferDate,
                                sourceGodownId = it.sourceGodownId,
                                destinationGodownId = it.destinationGodownId,
                                sourceGodownName = it.sourceGodownName,
                                destinationGodownName = it.destinationGodownName,
                                status = it.status,
                                vehicleNumber = it.vehicleNumber,
                                notes = it.notes,
                                itemCount = it.itemCount,
                                totalQuantity = it.totalQuantity
                            )
                        }
                    )
                } else Result.failure(e)
            }
        }
    }

    suspend fun fetchGodownTransferDetail(id: Long): Result<com.digitalchopda.shared.network.ApiGodownTransferDetailDto> {
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            try {
                val api = apiService ?: return@withContext Result.failure(IllegalStateException("Network unavailable"))
                val res = api.getGodownTransferDetail(id)
                if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
                else Result.failure(Exception("Failed to fetch transfer detail (${res.code()})"))
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun cancelGodownTransfer(id: Long): Result<Unit> {
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            try {
                val api = apiService ?: return@withContext Result.failure(IllegalStateException("Network unavailable"))
                val res = api.cancelGodownTransfer(id)
                if (res.isSuccessful) Result.success(Unit)
                else Result.failure(Exception(extractApiError(res.errorBodyText(), "Failed to cancel transfer (${res.code()})")))
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun deleteProduct(id: Long): Result<Unit> {
        return try {
            val product = db.productDao().getProductById(id)
            if (product?.serverProductId != null && apiService != null) {
                val res = apiService.deleteProduct(product.serverProductId)
                if (!res.isSuccessful && res.code() != 404) {
                    val errText = res.errorBodyText().orEmpty()
                    val msg = Regex("\"error\"\\s*:\\s*\"([^\"]+)\"").find(errText)?.groupValues?.getOrNull(1)
                        ?: "Cannot delete product (${res.code()})"
                    return Result.failure(Exception(msg))
                }
            }
            db.productDao().deleteProduct(id)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchProductByBarcode(companyId: Long, barcode: String): Result<Product> {
        val code = barcode.trim()
        if (code.isBlank()) return Result.failure(IllegalArgumentException("Empty barcode"))
        return try {
            val local = db.productDao().getAllProductsSync(companyId).firstOrNull { prod ->
                prod.barcode.equals(code, ignoreCase = true) || prod.sku.equals(code, ignoreCase = true)
            }
            if (local != null) {
                return Result.success(local.toDomain())
            }
            val api = apiService ?: return Result.failure(IllegalStateException("Product not found offline"))
            val res = api.getProductByBarcode(code)
            if (res.isSuccessful && res.body() != null) {
                val p = res.body()!!
                val entity = ProductEntity(
                    companyId = companyId,
                    serverProductId = p.id,
                    name = p.name,
                    defaultPrice = p.defaultPrice,
                    hsnCode = p.hsnCode,
                    gstRate = p.gstRate ?: 18.0,
                    unit = p.unit?.trim()?.ifBlank { "PCS" } ?: "PCS",
                    stockQuantity = p.stockQuantity,
                    minStockAlert = p.minStockAlert ?: 0.0,
                    purchasePrice = p.purchasePrice ?: 0.0,
                    sku = p.sku,
                    barcode = p.barcode ?: code,
                    primaryImageUrl = p.primaryImageUrl,
                    wholesalePrice = p.wholesalePrice ?: 0.0,
                    wholesaleQuantity = p.wholesaleQuantity ?: 0.0,
                    batchNumber = p.batchNumber,
                    expiryDate = p.expiryDate,
                    showInOnlineStore = p.showInOnlineStore == true,
                    isTaxIncluded = p.isTaxInclusive,
                    onlinePrice = p.onlinePrice ?: 0.0,
                    categoryId = p.categoryId,
                    categoryName = p.categoryName,
                    itemType = p.itemType ?: "product",
                    mrp = p.mrp,
                    description = p.description,
                    alternateUnit = p.alternateUnit,
                    unitConversionRate = p.unitConversionRate ?: 1.0,
                    syncStatus = "SYNCED"
                )
                val insertedId = db.productDao().upsertProduct(entity)
                val resolvedId = if (insertedId > 0L) insertedId else (db.productDao().getProductByServerId(companyId, p.id)?.id ?: 0L)
                Result.success(entity.copy(id = resolvedId).toDomain())
            } else {
                val errBody = res.errorBodyText()
                val err = try {
                    extractApiError(errBody ?: "{}", "Product not found for barcode '$code'")
                } catch (_: Exception) { "Product not found for barcode '$code'" }
                Result.failure(IllegalStateException(err))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

class StaffWorkspaceConfirmationRequiredException(
    val staffCount: Int,
    override val message: String
) : Exception(message)

data class AuthResponse(
    val success: Boolean,
    val accessToken: String,
    val refreshToken: String,
    val userId: String,
    val ownerName: String,
    val companies: List<com.digitalchopda.shared.domain.model.Company>,
    val message: String? = null
)

class AuthRepository(
    private val tokenStorage: TokenStorage,
    private val apiService: ChopdaApiService? = null,
    private val db: ChopdaDatabase? = null,
    private val billingRepository: BillingRepository? = null,
    private val quotationRepository: QuotationRepository? = null,
    private val customerRepository: CustomerRepository? = null,
    private val productRepository: ProductRepository? = null,
    private val purchaseRepository: PurchaseRepository? = null,
    private val creditNoteRepository: CreditNoteRepository? = null,
    private val companyRepository: CompanyRepository? = null,
    private val pdfStorage: PdfScratchStorage? = null,
    private val syncTrigger: BackgroundSyncTrigger? = null
) {
    suspend fun loginWithPassword(usernameOrMobile: String, pass: String?): Result<AuthResponse> {
        val api = apiService ?: return Result.failure(IllegalStateException("No network client configured for login"))
        try {
            val req = com.digitalchopda.shared.network.ApiLoginRequest(
                username = usernameOrMobile.trim(),
                password = pass
            )
            val res = api.login(req)
            if (res.isSuccessful && res.body()?.token != null) {
                return processSuccessfulLogin(res.body()!!, usernameOrMobile.trim())
            } else {
                val parsedError = try {
                    val errorString = res.errorBodyText()
                    if (!errorString.isNullOrBlank()) {
                        extractApiError(errorString, "")
                    } else ""
                } catch (_: Exception) { "" }.ifBlank {
                    res.body()?.error ?: "Invalid credentials (Code ${res.code()})"
                }
                return Result.failure(IllegalArgumentException(parsedError))
            }
        } catch (e: Exception) {
            return Result.failure(e)
        }
    }

    suspend fun verifyOtp(mobile: String, otp: String): Result<AuthResponse> {
        val api = apiService ?: return Result.failure(IllegalStateException("No network client configured"))
        return try {
            val res = api.verifyOtp(com.digitalchopda.shared.network.ApiVerifyOtpRequest(phone = mobile.trim(), otp = otp.trim()))
            if (res.isSuccessful && res.body()?.token != null) {
                processSuccessfulLogin(res.body()!!, mobile.trim())
            } else {
                val parsedError = try {
                    val errorString = res.errorBodyText()
                    if (!errorString.isNullOrBlank()) {
                        extractApiError(errorString, "")
                    } else ""
                } catch (_: Exception) { "" }.ifBlank {
                    res.body()?.error ?: "Invalid OTP (Code ${res.code()})"
                }
                Result.failure(IllegalArgumentException(parsedError))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun sendPhoneOtp(mobile: String): Result<com.digitalchopda.shared.network.ApiSendOtpResponse> {
        val api = apiService ?: return Result.failure(IllegalStateException("No network client configured"))
        return try {
            val res = api.sendOtp(com.digitalchopda.shared.network.ApiSendOtpRequest(phone = mobile.trim()))
            if (res.isSuccessful && res.body() != null) {
                Result.success(res.body()!!)
            } else {
                val parsedError = try {
                    val s = res.errorBodyText()
                    if (!s.isNullOrBlank()) extractApiError(s, "") else ""
                } catch (_: Exception) { "" }.ifBlank { "Failed to send SMS OTP (Code ${res.code()})" }
                Result.failure(IllegalArgumentException(parsedError))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun ensureFreshSession(): Boolean {
        if (tokenStorage.isLoggedIn()) return true
        return forceRefreshSession()
    }

    suspend fun forceRefreshSession(): Boolean {
        val refreshTok = tokenStorage.getRefreshToken()
        val api = apiService
        if (refreshTok.isBlank() || api == null) return false
        return try {
            val res = api.refreshToken(refreshTok)
            val body = res.body()
            if (res.isSuccessful && body != null && !body.token.isNullOrBlank()) {
                tokenStorage.saveTokens(body.token, body.refreshToken ?: refreshTok)
                body.user?.role?.takeIf { it.isNotBlank() }?.let { tokenStorage.updateUserRole(it) }
                true
            } else {
                if (res.code() in listOf(400, 401, 403)) {
                    tokenStorage.clearTokens()
                }
                false
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
    }

    suspend fun hydrateSessionFromServer(): Result<Boolean> {
        ensureFreshSession()
        val api = apiService ?: return Result.failure(IllegalStateException("Offline"))
        return try {
            val res = api.getMe()
            if (res.isSuccessful && res.body() != null) {
                val body = res.body()!!
                body.user?.role?.takeIf { it.isNotBlank() }?.let { role ->
                    tokenStorage.updateUserRole(role)
                }
                val currentSavedId = tokenStorage.getActiveCompanyId()
                val bizIds = body.businesses?.map { it.id }.orEmpty()
                val activeBizId = if (currentSavedId > 0L && (bizIds.isEmpty() || bizIds.contains(currentSavedId))) {
                    currentSavedId
                } else {
                    bizIds.firstOrNull() ?: currentSavedId
                }
                if (activeBizId > 0L) {
                    tokenStorage.setActiveCompanyId(activeBizId)
                    if (db != null) {
                        val currentActive = db.companyDao().getActiveCompany()
                        if (currentActive?.id != activeBizId && db.companyDao().getCompanyById(activeBizId) != null) {
                            db.runInWriteTransaction {
                                db.companyDao().deactivateAll()
                                db.companyDao().setActiveCompany(activeBizId)
                            }
                        }
                    }
                }
                Result.success(true)
            } else {
                Result.failure(IllegalStateException("Session check returned ${res.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun sendEmailOtp(email: String, purpose: String = "register", phone: String? = null): Result<com.digitalchopda.shared.network.ApiSendEmailOtpResponse> {
        val api = apiService ?: return Result.failure(IllegalStateException("No network client configured"))
        return try {
            val req = com.digitalchopda.shared.network.ApiSendEmailOtpRequest(
                email = email.trim().lowercase(),
                purpose = purpose,
                phone = phone?.trim()?.ifBlank { null }
            )
            val res = api.sendEmailOtp(req)
            if (res.isSuccessful && res.body() != null) {
                Result.success(res.body()!!)
            } else {
                val errorString = try {
                    val s = res.errorBodyText()
                    if (!s.isNullOrBlank()) extractApiError(s, "") else ""
                } catch (_: Exception) { "" }.ifBlank { "Failed to send verification code (Code ${res.code()})" }
                Result.failure(IllegalArgumentException(errorString))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun verifyEmailOtp(email: String, otp: String): Result<AuthResponse> {
        val api = apiService ?: return Result.failure(IllegalStateException("No network client configured"))
        return try {
            val req = com.digitalchopda.shared.network.ApiVerifyEmailOtpRequest(
                email = email.trim().lowercase(),
                otp = otp.trim()
            )
            val res = api.verifyEmailOtp(req)
            if (res.isSuccessful && res.body()?.token != null) {
                processSuccessfulLogin(res.body()!!, email.trim())
            } else {
                val errorString = try {
                    val s = res.errorBodyText()
                    if (!s.isNullOrBlank()) extractApiError(s, "") else ""
                } catch (_: Exception) { "" }.ifBlank { "Invalid or expired verification code" }
                Result.failure(IllegalArgumentException(errorString))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun registerWithEmailOtp(
        name: String,
        businessName: String,
        email: String,
        phone: String,
        otp: String,
        pass: String,
        gstin: String? = null,
        state: String? = null
    ): Result<AuthResponse> {
        val api = apiService ?: return Result.failure(IllegalStateException("No network client configured"))
        return try {
            val req = com.digitalchopda.shared.network.ApiRegisterRequest(
                name = name.trim(),
                businessName = businessName.trim(),
                email = email.trim().lowercase(),
                phone = phone.trim(),
                otp = otp.trim(),
                password = pass.trim(),
                gstin = gstin?.trim()?.ifBlank { null },
                state = state?.trim()?.ifBlank { null }
            )
            val res = api.register(req)
            if (res.isSuccessful && res.body()?.token != null) {
                processSuccessfulLogin(res.body()!!, email.trim())
            } else {
                val errorString = try {
                    val s = res.errorBodyText()
                    if (!s.isNullOrBlank()) extractApiError(s, "") else ""
                } catch (_: Exception) { "" }.ifBlank { "Registration failed (Code ${res.code()})" }
                Result.failure(IllegalArgumentException(errorString))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun resetPassword(email: String, otp: String, newPass: String): Result<Unit> {
        val api = apiService ?: return Result.failure(IllegalStateException("No network client configured"))
        return try {
            val req = com.digitalchopda.shared.network.ApiResetPasswordRequest(
                email = email.trim().lowercase(),
                otp = otp.trim(),
                newPassword = newPass.trim()
            )
            val res = api.resetPassword(req)
            if (res.isSuccessful) {
                Result.success(Unit)
            } else {
                val errorString = try {
                    val s = res.errorBodyText()
                    if (!s.isNullOrBlank()) extractApiError(s, "") else ""
                } catch (_: Exception) { "" }.ifBlank { "Failed to reset password (Code ${res.code()})" }
                Result.failure(IllegalArgumentException(errorString))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 🌐 Public Onboarding GSTIN Taxpayer Lookup
     * Used during registration to auto-fill official Trade Name, Owner Name & State.
     */
    suspend fun lookupPublicGstin(gstin: String): Result<com.digitalchopda.shared.network.ApiGstinLookupResponse> {
        val api = apiService ?: return Result.failure(IllegalStateException("No network client configured"))
        val cleanGst = gstin.trim().uppercase()
        if (cleanGst.length != 15) {
            return Result.failure(IllegalArgumentException("GSTIN must be exactly 15 characters"))
        }
        return try {
            val res = api.lookupPublicGstin(cleanGst)
            if (res.isSuccessful && res.body() != null) {
                Result.success(res.body()!!)
            } else {
                val errorString = try {
                    val s = res.errorBodyText()
                    if (!s.isNullOrBlank()) extractApiError(s, "") else ""
                } catch (_: Exception) { "" }.ifBlank { "Failed to lookup GSTIN details" }
                Result.failure(IllegalArgumentException(errorString))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun processSuccessfulLogin(body: com.digitalchopda.shared.network.ApiLoginResponse, sessionIdentifier: String): Result<AuthResponse> {
        val token = body.token!!
        val refreshTok = body.refreshToken?.takeIf { it.isNotBlank() } ?: token
        val userId = body.user?.id?.toString() ?: "1"
        val prevUserId = tokenStorage.getUserId()
        if (db != null && prevUserId.isNotBlank() && prevUserId != userId) {
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                try {
                    db.clearAllCachedData()
                } catch (_: Exception) {}
                try {
                    pdfStorage?.clearAllPdfs()
                } catch (_: Exception) {}
            }
        }
        val activeBizId = body.activeBusiness?.id ?: body.businesses?.firstOrNull()?.id ?: 1L
        val resolvedRole = body.user?.role?.takeIf { it.isNotBlank() }
            ?: body.activeBusiness?.userRole?.takeIf { it.isNotBlank() }
            ?: ""

        tokenStorage.saveTokens(token, refreshTok)
        tokenStorage.saveUserSession(userId, sessionIdentifier, activeBizId, resolvedRole)

        val companiesList = body.businesses?.map { b ->
            b.toCompanyEntity(
                isActive = (b.id == activeBizId),
                fallbackOwnerName = body.user?.name
            ).toDomain()
        } ?: listOf(
            (body.activeBusiness?.toCompanyEntity(
                isActive = true,
                fallbackOwnerName = body.user?.name
            ) ?: CompanyEntity(
                id = activeBizId,
                firmName = body.activeBusiness?.name ?: "DigitalChopda Store",
                ownerName = body.user?.name ?: "Owner",
                isActive = true
            )).toDomain()
        )

        if (db != null) {
            db.companyDao().deactivateAll()
            for (c in companiesList) {
                db.companyDao().insertCompany(c.toEntity())
            }
            db.companyDao().setActiveCompany(activeBizId)
        }

        tokenStorage.setActiveCompanyId(activeBizId)

        runCatching { syncTrigger?.restartSseForCompany(activeBizId) }
        // Single unified fast-sync via SyncTrigger replaces the redundant 8-call sequential post-login storm
        runCatching { syncTrigger?.triggerImmediateSync() }

        return Result.success(
            AuthResponse(
                success = true,
                accessToken = token,
                refreshToken = refreshTok,
                userId = userId,
                ownerName = body.user?.name ?: body.user?.username ?: "Merchant",
                companies = companiesList
            )
        )
    }

    suspend fun registerMerchant(
        firmName: String,
        ownerName: String,
        mobileNumber: String,
        pass: String
    ): Result<AuthResponse> {
        val cleanFirm = firmName.trim()
        val cleanOwner = ownerName.trim().ifBlank { cleanFirm }
        val cleanMobile = mobileNumber.trim()
        val cleanPass = pass.trim()

        val generatedPrefix = cleanFirm
            .split(" ")
            .filter { it.isNotBlank() }
            .map { it.first().uppercaseChar() }
            .take(3)
            .joinToString("")
            .ifBlank { "INV" } + "-"

        // 1. Try remote backend if online
        var remoteBizId: Long? = null
        val api = apiService
        if (api != null) {
            try {
                val req = com.digitalchopda.shared.network.ApiCreateBusinessRequest(
                    name = cleanFirm,
                    tradeName = cleanOwner,
                    phone = cleanMobile,
                    invoicePrefix = generatedPrefix
                )
                val res = api.createBusiness(req)
                if (res.isSuccessful && res.body() != null) {
                    remoteBizId = res.body()!!.id
                }
            } catch (_: Exception) {
                // Offline fallback
            }
        }

        // 2. Sovereign Native Offline Registration in Room
        val companyId = if (db != null) {
            db.companyDao().deactivateAll()
            val entity = CompanyEntity(
                id = remoteBizId ?: 0L,
                firmName = cleanFirm,
                ownerName = cleanOwner,
                phone = cleanMobile,
                invoicePrefix = generatedPrefix,
                isActive = true
            )
            db.companyDao().insertCompany(entity)
        } else {
            remoteBizId ?: 1L
        }

        val auth = AuthResponse(
            success = true,
            accessToken = "m_acc_off_${currentEpochMillis()}",
            refreshToken = "m_ref_off_${currentEpochMillis()}",
            userId = cleanMobile.ifBlank { "1" },
            ownerName = cleanOwner,
            companies = listOf(
                Company(
                    id = companyId,
                    firmName = cleanFirm,
                    ownerName = cleanOwner,
                    phone = cleanMobile,
                    invoicePrefix = generatedPrefix,
                    isActive = true
                )
            )
        )

        tokenStorage.saveTokens(auth.accessToken, auth.refreshToken)
        tokenStorage.saveUserSession(auth.userId, cleanMobile, companyId, "merchant")
        return Result.success(auth)
    }

    suspend fun logout() {
        companyRepository?.invalidateSubscriptionCache()
        companyRepository?.clearCachedActiveCompany()
        com.digitalchopda.shared.presentation.gst.ReportFilterSessionStore.clear()
        com.digitalchopda.shared.presentation.gst.ReportFilterSessionStore.activeCompanyId = 0L
        com.digitalchopda.shared.core.network.SyncCoordinator.reset()
        tokenStorage.clear()
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            try {
                db?.clearAllCachedData()
            } catch (e: Exception) {
                platformLog("e", "AuthRepository", "${"Failed to clear database on logout"}: ${e.message}")
            }
            try {
                pdfStorage?.clearAllPdfs()
            } catch (_: Exception) {}
        }
    }

    suspend fun requestAccountDeletionOtp(): Result<String> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect to internet to send Email OTP"))
        return try {
            val res = api.requestAccountDeletionOtp()
            if (res.isSuccessful && res.body()?.success == true) {
                Result.success(res.body()?.message ?: "Verification OTP sent to your registered email")
            } else {
                Result.failure(IllegalArgumentException(extractApiError(res.errorBodyText(), "Failed to send Email OTP")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun downloadAccountBackupZip(): Result<ByteArray> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect to internet to download backup"))
        return try {
            val res = api.downloadAccountBackupZip()
            if (res.isSuccessful && res.body() != null) {
                Result.success(res.body()!!)
            } else {
                Result.failure(IllegalArgumentException(extractApiError(res.errorBodyText(), "Failed to export backup")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteAccount(
        password: String? = null,
        otp: String? = null,
        otpChannel: String? = "email",
        confirmPhrase: String = "DELETE",
        confirmDeleteOwnedWorkspacesAndStaff: Boolean = true
    ): Result<com.digitalchopda.shared.network.ApiDeleteAccountResponse> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect to internet to delete your account"))
        return try {
            val req = com.digitalchopda.shared.network.ApiDeleteAccountRequest(
                password = password?.takeIf { it.isNotBlank() },
                otp = otp?.trim()?.takeIf { it.isNotBlank() },
                otpChannel = otpChannel?.trim()?.takeIf { it.isNotBlank() },
                confirmPhrase = confirmPhrase.trim(),
                confirmDeleteOwnedWorkspacesAndStaff = confirmDeleteOwnedWorkspacesAndStaff
            )
            val res = api.deleteAccount(req)
            if (res.isSuccessful && res.body() != null) {
                companyRepository?.invalidateSubscriptionCache()
                companyRepository?.clearCachedActiveCompany()
                com.digitalchopda.shared.core.network.SyncCoordinator.reset()
                tokenStorage.clearAll()
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                    try {
                        db?.clearAllCachedData()
                    } catch (e: Exception) {
                        platformLog("e", "AuthRepository", "Failed to clear database on deleteAccount: ${e.message}")
                    }
                    try {
                        pdfStorage?.clearAllPdfs()
                    } catch (_: Exception) {}
                }
                Result.success(res.body()!!)
            } else {
                val errRaw = try { res.errorBodyText() } catch (_: Exception) { null }
                val parsed = errRaw?.let { raw ->
                    try {
                        com.digitalchopda.shared.network.ChopdaHttpClient.jsonConfig.decodeFromString(
                            com.digitalchopda.shared.network.ApiDeleteAccountResponse.serializer(),
                            raw
                        )
                    } catch (_: Exception) { null }
                }
                val code = parsed?.code
                val msg = parsed?.error?.takeIf { it.isNotBlank() }
                    ?: errRaw?.let { extractApiError(it, "") }?.takeIf { it.isNotBlank() }
                    ?: "Failed to delete account (Code ${res.code()})"
                if (res.code() == 409 && code == "STAFF_WORKSPACE_CONFIRMATION_REQUIRED") {
                    Result.failure(
                        StaffWorkspaceConfirmationRequiredException(
                            staffCount = parsed.staffCount ?: 1,
                            message = msg
                        )
                    )
                } else {
                    Result.failure(IllegalArgumentException(msg))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun isUserLoggedIn(): Boolean = tokenStorage.isLoggedIn()

    fun isAdminUser(): Boolean = tokenStorage.isAdminUser()

    fun getUserRole(): String = tokenStorage.getUserRole()
}

// Entity Mappers
fun Company.toEntity() = CompanyEntity(
    id = id,
    firmName = firmName,
    ownerName = ownerName,
    gstin = gstin,
    phone = phone,
    address = address,
    stateCode = stateCode,
    financialYear = financialYear,
    invoicePrefix = invoicePrefix,
    currencySymbol = currencySymbol,
    isActive = isActive,
    upiVpa = upiVpa,
    bankName = bankName,
    bankAccountNo = bankAccountNo,
    bankIfsc = bankIfsc,
    bankBranch = bankBranch,
    whatsappBotEnabled = whatsappBotEnabled,
    autoRoundOff = autoRoundOff,
    plan = plan,
    isExpired = isExpired,
    isSuspended = isSuspended,
    invoiceTemplate = invoiceTemplate,
    quotationTemplate = quotationTemplate,
    creditNoteTemplate = creditNoteTemplate,
    showHsnOnInvoice = showHsnOnInvoice,
    showDescOnInvoice = showDescOnInvoice,
    showDiscountOnInvoice = showDiscountOnInvoice,
    showPreviousBalance = showPreviousBalance,
    showMobileOnInvoice = showMobileOnInvoice,
    showAttentionOnInvoice = showAttentionOnInvoice,
    showUpiQrOnInvoice = showUpiQrOnInvoice,
    defaultDueDays = defaultDueDays,
    negativeStockPolicy = negativeStockPolicy,
    invoiceNextNumber = invoiceNextNumber,
    invoicePadding = invoicePadding,
    receiptPrefix = receiptPrefix,
    receiptNextNumber = receiptNextNumber,
    termsAndConditions = termsAndConditions,
    invoiceNotes = invoiceNotes,
    signatureImage = signatureImage,
    logoImage = logoImage,
    printerPaper = printerPaper,
    thermalLayout = thermalLayout,
    multiGodownEnabled = multiGodownEnabled,
    createdAt = createdAt
)

fun com.digitalchopda.shared.network.ApiBusinessDto.toCompanyEntity(
    isActive: Boolean,
    existing: CompanyEntity? = null,
    fallbackOwnerName: String? = null
): CompanyEntity {
    val resolvedGstin = gstin?.takeIf { it.isNotBlank() } ?: existing?.gstin ?: ""
    val resolvedStateCode = if (resolvedGstin.length >= 2 && resolvedGstin.substring(0, 2).all { it.isDigit() }) {
        resolvedGstin.substring(0, 2)
    } else {
        existing?.stateCode ?: "24"
    }
    val s = settings
    return CompanyEntity(
        id = id,
        firmName = name,
        ownerName = tradeName?.takeIf { it.isNotBlank() } ?: fallbackOwnerName ?: name,
        gstin = resolvedGstin,
        phone = mobile?.takeIf { it.isNotBlank() } ?: phone?.takeIf { it.isNotBlank() } ?: existing?.phone ?: "",
        address = address?.takeIf { it.isNotBlank() } ?: existing?.address ?: "",
        stateCode = resolvedStateCode,
        financialYear = existing?.financialYear ?: "26-27",
        invoicePrefix = invoicePrefix ?: existing?.invoicePrefix ?: "INV-",
        isActive = isActive,
        upiVpa = vpa ?: existing?.upiVpa ?: "",
        bankName = bankName ?: existing?.bankName ?: "",
        bankAccountNo = bankAccountNo ?: existing?.bankAccountNo ?: "",
        bankIfsc = bankIfsc ?: existing?.bankIfsc ?: "",
        bankBranch = bankBranch ?: existing?.bankBranch ?: "",
        whatsappBotEnabled = whatsappBotEnabled,
        autoRoundOff = s?.autoRoundOff ?: existing?.autoRoundOff ?: true,
        plan = plan ?: existing?.plan ?: "STARTER",
        isExpired = isExpired ?: (subscriptionStatus?.equals("EXPIRED", ignoreCase = true) ?: existing?.isExpired ?: false),
        isSuspended = isSuspended ?: existing?.isSuspended ?: false,
        invoiceTemplate = s?.invoiceTemplate?.takeIf { it.isNotBlank() } ?: existing?.invoiceTemplate ?: "spreadsheet",
        quotationTemplate = s?.quotationTemplate?.takeIf { it.isNotBlank() } ?: existing?.quotationTemplate ?: "",
        creditNoteTemplate = s?.creditNoteTemplate?.takeIf { it.isNotBlank() } ?: existing?.creditNoteTemplate ?: "",
        showHsnOnInvoice = s?.showHsnOnInvoice ?: existing?.showHsnOnInvoice ?: true,
        showDescOnInvoice = s?.showDescOnInvoice ?: existing?.showDescOnInvoice ?: true,
        showDiscountOnInvoice = s?.showDiscountOnInvoice ?: existing?.showDiscountOnInvoice ?: true,
        showPreviousBalance = s?.showPreviousBalance ?: existing?.showPreviousBalance ?: false,
        showMobileOnInvoice = s?.showMobileOnInvoice ?: existing?.showMobileOnInvoice ?: true,
        showAttentionOnInvoice = s?.showAttentionOnInvoice ?: existing?.showAttentionOnInvoice ?: false,
        showUpiQrOnInvoice = s?.showUpiQrOnInvoice ?: existing?.showUpiQrOnInvoice ?: true,
        defaultDueDays = s?.defaultDueDays ?: defaultCreditPeriodDays ?: existing?.defaultDueDays ?: 15,
        negativeStockPolicy = s?.negativeStockPolicy ?: existing?.negativeStockPolicy ?: "warn",
        invoiceNextNumber = invoiceNextNumber ?: existing?.invoiceNextNumber ?: 1L,
        invoicePadding = invoicePadding ?: existing?.invoicePadding ?: 0,
        receiptPrefix = s?.receiptPrefix ?: existing?.receiptPrefix ?: "",
        receiptNextNumber = s?.receiptNextNumber ?: existing?.receiptNextNumber ?: 1L,
        termsAndConditions = termsAndConditions ?: existing?.termsAndConditions ?: "",
        invoiceNotes = s?.invoiceNotes ?: existing?.invoiceNotes ?: "",
        signatureImage = signatureImage ?: existing?.signatureImage ?: "",
        logoImage = logoImage ?: existing?.logoImage ?: "",
        printerPaper = s?.printerPaper ?: existing?.printerPaper ?: "58mm",
        thermalLayout = s?.thermalLayout ?: existing?.thermalLayout ?: "compact",
        multiGodownEnabled = s?.multiGodownEnabled ?: existing?.multiGodownEnabled ?: false
    )
}

fun Company.toApiSettingsDto() = com.digitalchopda.shared.network.ApiBusinessSettingsDto(
    autoRoundOff = autoRoundOff,
    invoiceTemplate = invoiceTemplate.ifBlank { "spreadsheet" },
    quotationTemplate = quotationTemplate.takeIf { it.isNotBlank() },
    creditNoteTemplate = creditNoteTemplate.takeIf { it.isNotBlank() },
    showHsnOnInvoice = showHsnOnInvoice,
    showDescOnInvoice = showDescOnInvoice,
    showDiscountOnInvoice = showDiscountOnInvoice,
    showPreviousBalance = showPreviousBalance,
    showMobileOnInvoice = showMobileOnInvoice,
    showAttentionOnInvoice = showAttentionOnInvoice,
    showUpiQrOnInvoice = showUpiQrOnInvoice,
    defaultDueDays = defaultDueDays,
    negativeStockPolicy = negativeStockPolicy,
    receiptPrefix = receiptPrefix,
    receiptNextNumber = receiptNextNumber.takeIf { it > 0L },
    invoiceNotes = invoiceNotes,
    printerPaper = printerPaper,
    thermalLayout = thermalLayout,
    multiGodownEnabled = multiGodownEnabled
)

fun CompanyEntity.toDomain() = Company(
    id = id,
    firmName = firmName,
    ownerName = ownerName,
    gstin = gstin,
    phone = phone,
    address = address,
    stateCode = stateCode,
    financialYear = financialYear,
    invoicePrefix = invoicePrefix,
    currencySymbol = currencySymbol,
    isActive = isActive,
    upiVpa = upiVpa,
    bankName = bankName,
    bankAccountNo = bankAccountNo,
    bankIfsc = bankIfsc,
    bankBranch = bankBranch,
    whatsappBotEnabled = whatsappBotEnabled,
    autoRoundOff = autoRoundOff,
    plan = plan ?: "STARTER",
    isExpired = isExpired,
    isSuspended = isSuspended,
    invoiceTemplate = invoiceTemplate,
    quotationTemplate = quotationTemplate,
    creditNoteTemplate = creditNoteTemplate,
    showHsnOnInvoice = showHsnOnInvoice,
    showDescOnInvoice = showDescOnInvoice,
    showDiscountOnInvoice = showDiscountOnInvoice,
    showPreviousBalance = showPreviousBalance,
    showMobileOnInvoice = showMobileOnInvoice,
    showAttentionOnInvoice = showAttentionOnInvoice,
    showUpiQrOnInvoice = showUpiQrOnInvoice,
    defaultDueDays = defaultDueDays,
    negativeStockPolicy = negativeStockPolicy,
    invoiceNextNumber = invoiceNextNumber,
    invoicePadding = invoicePadding,
    receiptPrefix = receiptPrefix,
    receiptNextNumber = receiptNextNumber,
    termsAndConditions = termsAndConditions,
    invoiceNotes = invoiceNotes,
    signatureImage = signatureImage,
    logoImage = logoImage,
    printerPaper = printerPaper,
    thermalLayout = thermalLayout,
    multiGodownEnabled = multiGodownEnabled,
    createdAt = createdAt
)

fun LeaseEntity.toDomain() = SequenceLease(
    id = id,
    companyId = companyId,
    prefix = prefix,
    financialYear = financialYear,
    rangeStart = rangeStart,
    rangeEnd = rangeEnd,
    currentCursor = currentCursor,
    deviceId = deviceId,
    lastRenewedAt = lastRenewedAt,
    padding = padding,
    formatStyle = formatStyle,
    seriesMode = seriesMode,
    deviceTag = deviceTag
)

fun ItemEntity.toDomain() = InventoryItem(
    id = id,
    companyId = companyId,
    sku = sku,
    barcode = barcode,
    itemName = itemName,
    packSize = packSize,
    quantity = quantity,
    sellingPrice = sellingPrice,
    costPrice = costPrice,
    gstRatePercent = gstRatePercent,
    minStockThreshold = minStockThreshold,
    version = version,
    lastUpdated = lastUpdated
)

fun LeadEntity.toDomain() = Lead(
    id = id,
    companyId = companyId,
    customerName = customerName,
    businessName = businessName,
    phone = phone,
    priority = try { LeadPriority.valueOf(priority) } catch (_: Exception) { LeadPriority.HOT },
    requirementDetails = requirementDetails,
    expectedDealValue = expectedDealValue,
    followUpTimestamp = followUpTimestamp,
    isClosed = isClosed
)

fun ProductEntity.toDomain() = Product(
    id = id,
    companyId = companyId,
    name = name,
    defaultPrice = defaultPrice,
    hsnCode = hsnCode,
    gstRate = gstRate,
    unit = unit,
    stockQuantity = stockQuantity,
    minStockAlert = minStockAlert,
    purchasePrice = purchasePrice,
    sku = sku,
    barcode = barcode,
    primaryImageUrl = primaryImageUrl,
    wholesalePrice = wholesalePrice,
    wholesaleQuantity = wholesaleQuantity,
    batchNumber = batchNumber,
    expiryDate = expiryDate,
    showInOnlineStore = showInOnlineStore,
    isTaxIncluded = isTaxIncluded,
    onlinePrice = onlinePrice,
    categoryId = categoryId,
    categoryName = categoryName,
    itemType = itemType,
    mrp = mrp,
    description = description,
    alternateUnit = alternateUnit,
    unitConversionRate = unitConversionRate,
    serverProductId = serverProductId,
    createdAt = createdAt
)

fun PurchaseItemEntity.toDomain() = PurchaseItem(
    id = id,
    purchaseId = purchaseId,
    productName = productName,
    quantity = quantity,
    unitPrice = unitPrice,
    gstRate = gstRate,
    hsnCode = hsnCode,
    productId = productId
)

fun PurchaseEntity.toDomain(items: List<PurchaseItem> = emptyList()) = Purchase(
    id = id,
    companyId = companyId,
    supplierId = supplierId,
    purchaseNumber = purchaseNumber,
    vendorBillNumber = vendorBillNumber,
    supplierInvoiceNo = supplierInvoiceNo,
    subtotal = subtotal,
    taxAmount = taxAmount,
    grandTotal = grandTotal,
    paidAmount = paidAmount,
    paymentStatus = paymentStatus,
    paymentMethod = paymentMethod,
    notes = notes,
    godownId = godownId,
    supplierState = supplierState,
    supplierGstin = supplierGstin,
    treasuryAccountId = treasuryAccountId,
    purchaseDate = purchaseDate,
    items = items,
    serverPurchaseId = serverPurchaseId,
    syncStatus = syncStatus,
    createdAt = createdAt
)

fun StockAdjustmentEntity.toDomain() = StockAdjustment(
    id = id,
    companyId = companyId,
    productId = productId,
    adjustmentType = adjustmentType,
    quantity = quantity,
    previousStock = previousStock,
    newStock = newStock,
    reason = reason,
    notes = notes,
    createdAt = createdAt
)

fun OrderRevisionEntity.toDomain() = OrderRevision(
    id = id,
    companyId = companyId,
    orderId = orderId,
    revisionNumber = revisionNumber,
    revisionDate = revisionDate,
    previousTotal = previousTotal,
    newTotal = newTotal,
    deltaAmount = deltaAmount,
    reason = reason,
    itemsSnapshotJson = itemsSnapshotJson,
    newItemsSnapshotJson = newItemsSnapshotJson,
    createdAt = createdAt
)

fun InvoiceEntity.toDomain(items: List<com.digitalchopda.shared.domain.model.LineItem> = emptyList()) = Invoice(
    id = id,
    companyId = companyId,
    invoiceNumber = invoiceNumber,
    customerName = customerName,
    customerPhone = customerPhone,
    items = items,
    subtotal = subtotal,
    cgst = cgst,
    sgst = sgst,
    igst = igst,
    roundOff = roundOff,
    grandTotal = grandTotal,
    paidAmount = paidAmount,
    balanceDue = balanceDue,
    status = when (status.uppercase()) {
        "PARTIAL", "PARTIALLY_PAID" -> InvoiceStatus.PARTIAL
        "UNPAID", "PENDING", "CREDIT" -> InvoiceStatus.UNPAID
        else -> InvoiceStatus.PAID
    },
    paymentMode = try { PaymentMode.valueOf(paymentMode) } catch (_: Exception) { PaymentMode.UPI },
    syncStatus = try { SyncStatus.valueOf(syncStatus) } catch (_: Exception) { SyncStatus.PENDING_SYNC },
    serverOrderId = serverOrderId,
    idempotencyKey = idempotencyKey,
    createdAt = createdAt,
    invoiceDate = invoiceDate,
    dueDate = dueDate,
    orderRef = orderRef,
    billingAddressId = billingAddressId,
    billingName = billingName,
    billingPhone = billingPhone,
    billingAddress = billingAddress,
    billingCity = billingCity,
    billingState = billingState,
    billingPincode = billingPincode,
    shippingAddressId = shippingAddressId,
    shippingName = shippingName,
    shippingPhone = shippingPhone,
    shippingAddress = shippingAddress,
    shippingCity = shippingCity,
    shippingState = shippingState,
    shippingPincode = shippingPincode,
    discountType = discountType,
    discountMode = discountMode,
    discountValue = discountValue,
    discountAmount = discountAmount,
    isDiscountBeforeTax = isDiscountBeforeTax,
    godownId = godownId
)

