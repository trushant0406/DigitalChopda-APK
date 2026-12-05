package com.digitalchopda.app.data.repository

import android.content.Context
import java.io.File
import com.digitalchopda.app.core.network.ApiCreateOrderRequest
import com.digitalchopda.app.core.network.ApiOrderItemRequest
import com.digitalchopda.app.core.network.ApiPaymentInRequest
import com.digitalchopda.app.core.network.ApiQuotationRequest
import com.digitalchopda.app.core.network.ApiQuotationItemRequest
import com.digitalchopda.app.core.network.AuthResponse
import com.digitalchopda.app.core.network.DigitalChopdaApiService
import com.digitalchopda.app.core.security.TokenStorage
import com.digitalchopda.app.data.local.database.ChopdaDatabase
import androidx.room.withTransaction
import com.digitalchopda.app.data.local.entity.CompanyEntity
import com.digitalchopda.app.data.local.entity.CreditNoteEntity
import com.digitalchopda.app.data.local.entity.CustomerEntity
import com.digitalchopda.app.data.local.entity.InvoiceEntity
import com.digitalchopda.app.data.local.entity.ItemEntity
import com.digitalchopda.app.data.local.entity.LeadEntity
import com.digitalchopda.app.data.local.entity.LeaseEntity
import com.digitalchopda.app.data.local.entity.OrderRevisionEntity
import com.digitalchopda.app.data.local.entity.PaymentEntity
import com.digitalchopda.app.data.local.entity.ProductEntity
import com.digitalchopda.app.data.local.entity.PurchaseEntity
import com.digitalchopda.app.data.local.entity.PurchaseItemEntity
import com.digitalchopda.app.data.local.entity.QuotationEntity
import com.digitalchopda.app.data.local.entity.StockAdjustmentEntity
import com.digitalchopda.app.data.local.entity.SupplierEntity
import com.digitalchopda.app.domain.model.Party360Detail
import com.digitalchopda.app.domain.model.PartyLedgerEntry
import com.digitalchopda.app.domain.model.Company
import com.digitalchopda.app.domain.model.InventoryItem
import com.digitalchopda.app.domain.model.Invoice
import com.digitalchopda.app.domain.model.InvoiceStatus
import com.digitalchopda.app.domain.model.Lead
import com.digitalchopda.app.domain.model.LeadPriority
import com.digitalchopda.app.domain.model.OrderRevision
import com.digitalchopda.app.domain.model.PaymentMode
import com.digitalchopda.app.domain.model.Product
import com.digitalchopda.app.domain.model.Purchase
import com.digitalchopda.app.domain.model.PurchaseItem
import com.digitalchopda.app.domain.model.SequenceLease
import com.digitalchopda.app.domain.model.StockAdjustment
import com.digitalchopda.app.domain.model.SyncStatus
import com.digitalchopda.app.domain.usecase.AllocateLeaseUseCase
import com.digitalchopda.app.domain.usecase.CreateInvoiceUseCase
import com.digitalchopda.app.domain.usecase.RebaseStockUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CompanyRepository(
    private val db: ChopdaDatabase,
    private val tokenStorage: TokenStorage,
    val apiService: DigitalChopdaApiService? = null
) {
    @Volatile
    var cachedActiveCompany: Company? = null
        private set

    fun getAllCompanies(): Flow<List<Company>> = db.companyDao().getAllCompanies().map { list ->
        list.map { it.toDomain() }
    }

    fun getActiveCompanyFlow(): Flow<Company?> = db.companyDao().getActiveCompanyFlow().map { entity ->
        entity?.toDomain()?.also { cachedActiveCompany = it }
    }

    suspend fun getActiveCompany(): Company {
        val savedId = tokenStorage.getActiveCompanyId()
        if (savedId > 0) {
            val byId = db.companyDao().getCompanyById(savedId)
            if (byId != null) return byId.toDomain().also { cachedActiveCompany = it }
        }
        val activeEntity = db.companyDao().getActiveCompany()
        if (activeEntity != null) return activeEntity.toDomain().also { cachedActiveCompany = it }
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
        db.companyDao().deactivateAll()
        db.companyDao().setActiveCompany(companyId)
        tokenStorage.setActiveCompanyId(companyId)
        com.digitalchopda.app.core.network.SyncCoordinator.emitEvent("businesses", "switch", companyId.toString(), companyId)
        try {
            com.digitalchopda.app.core.network.RealtimeEventSubscriber.restartForCompany(
                com.digitalchopda.app.DigitalChopdaApplication.instance,
                companyId
            )
        } catch (_: Exception) {}
        try {
            com.digitalchopda.app.core.network.InstantNetworkSyncMonitor.triggerManualSync(
                com.digitalchopda.app.DigitalChopdaApplication.instance
            )
        } catch (_: Exception) {}
    }

    suspend fun addCompany(company: Company): Long {
        return createCompanySafe(company).getOrElse { throw it }
    }

    suspend fun createCompanySafe(company: Company): Result<Long> {
        var serverId: Long? = null
        if (apiService != null) {
            try {
                val req = com.digitalchopda.app.core.network.ApiCreateBusinessRequest(
                    name = company.firmName,
                    tradeName = company.ownerName,
                    gstin = company.gstin.ifBlank { null },
                    phone = company.phone.ifBlank { null },
                    address = company.address.ifBlank { null },
                    invoicePrefix = company.invoicePrefix.ifBlank { "INV-" }
                )
                val res = apiService.createBusiness(req)
                if (res.isSuccessful && res.body() != null) {
                    serverId = res.body()!!.id
                } else {
                    val errText = try { res.errorBody()?.string() } catch (_: Exception) { null }
                    val parsedMsg = errText?.let { raw ->
                        try {
                            org.json.JSONObject(raw).optString("error").takeIf { it.isNotBlank() }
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
                android.util.Log.e("CompanyRepository", "Failed to create company on server", e)
                if (e !is java.io.IOException) {
                    return Result.failure(e)
                }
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

        // Keep active lease prefix aligned with updated company prefix
        val currentLease = db.leaseDao().getActiveLease(company.id)
        if (currentLease != null && company.invoicePrefix.isNotBlank() && currentLease.prefix != company.invoicePrefix) {
            db.leaseDao().updateLease(currentLease.copy(prefix = company.invoicePrefix))
        }

        // Live Cloud Synchronization: Push bank & company profile updates to backend PostgreSQL
        if (apiService != null && company.id > 0) {
            try {
                val req = com.digitalchopda.app.core.network.ApiUpdateBusinessRequest(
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
                    android.util.Log.w("CompanyRepository", "Server rejected business update (${res.code()}): ${res.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                android.util.Log.e("CompanyRepository", "Failed to sync company updates to server", e)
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
                    showUpiQrOnInvoice = s?.showUpiQrOnInvoice ?: current.showUpiQrOnInvoice,
                    defaultDueDays = s?.defaultDueDays ?: dto.defaultCreditPeriodDays ?: current.defaultDueDays,
                    negativeStockPolicy = s?.negativeStockPolicy ?: current.negativeStockPolicy,
                    receiptPrefix = s?.receiptPrefix ?: current.receiptPrefix,
                    receiptNextNumber = s?.receiptNextNumber ?: current.receiptNextNumber,
                    printerPaper = s?.printerPaper ?: current.printerPaper,
                    thermalLayout = s?.thermalLayout ?: current.thermalLayout
                )
                db.companyDao().updateCompany(merged.toEntity())
                cachedActiveCompany = merged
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

        val currentLease = db.leaseDao().getActiveLease(updated.id)
        if (currentLease != null && updated.invoicePrefix.isNotBlank() && currentLease.prefix != updated.invoicePrefix) {
            db.leaseDao().updateLease(currentLease.copy(prefix = updated.invoicePrefix))
        }

        // Invalidate any short-lived PDF scratch cache so the new template/columns render on next open
        try {
            com.digitalchopda.app.core.document.PdfCacheUtils.clearAllCachedPdfs(
                com.digitalchopda.app.DigitalChopdaApplication.instance
            )
        } catch (_: Exception) {}

        val api = apiService ?: return Result.success(updated)
        return try {
            val req = com.digitalchopda.app.core.network.ApiUpdateBusinessProfileRequest(
                name = updated.firmName,
                tradeName = updated.ownerName,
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
                com.digitalchopda.app.core.network.SyncCoordinator.emitEvent("businesses", "update", updated.id.toString(), updated.id)
                Result.success(db.companyDao().getCompanyById(updated.id)?.toDomain() ?: updated)
            } else {
                val errTxt = try { res.errorBody()?.string() } catch (_: Exception) { null }
                val errMsg = errTxt?.let { raw ->
                    try { org.json.JSONObject(raw).optString("error").takeIf { it.isNotBlank() } } catch (_: Exception) { null }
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
                db.withTransaction {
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
                                existingCompany.showUpiQrOnInvoice != entity.showUpiQrOnInvoice ||
                                existingCompany.logoImage != entity.logoImage ||
                                existingCompany.signatureImage != entity.signatureImage ||
                                existingCompany.termsAndConditions != entity.termsAndConditions ||
                                existingCompany.invoiceNotes != entity.invoiceNotes
                            )
                        ) {
                            pdfSettingsChanged = true
                        }
                        db.companyDao().insertCompany(entity)
                        syncedDomainList.add(entity.toDomain())

                        // Keep active lease prefix aligned with server business settings
                        val currentLease = db.leaseDao().getActiveLease(biz.id)
                        if (currentLease != null && biz.invoicePrefix != null && currentLease.prefix != biz.invoicePrefix) {
                            db.leaseDao().updateLease(currentLease.copy(prefix = biz.invoicePrefix))
                        }
                    }
                }
                if (pdfSettingsChanged) {
                    try {
                        com.digitalchopda.app.core.document.PdfCacheUtils.clearAllCachedPdfs(
                            com.digitalchopda.app.DigitalChopdaApplication.instance
                        )
                    } catch (_: Exception) {}
                }
                com.digitalchopda.app.core.network.SyncCoordinator.markSynced("companies:$activeId")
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
    suspend fun lookupGstin(gstin: String): Result<com.digitalchopda.app.core.network.ApiGstinLookupResponse> {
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
                    val raw = response.errorBody()?.string()
                    if (!raw.isNullOrBlank()) org.json.JSONObject(raw).optString("error") else "Failed to lookup GSTIN details"
                } catch (_: Exception) { "Failed to lookup GSTIN details" }
                Result.failure(Exception(errBody.ifBlank { "Failed to lookup GSTIN details" }))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getSettingsStatus(): Result<com.digitalchopda.app.core.network.ApiSettingsStatusResponse> {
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

    suspend fun reconnectWhatsApp(): Result<com.digitalchopda.app.core.network.ApiSettingsStatusResponse> {
        val api = apiService ?: return Result.failure(IllegalStateException("No network client"))
        return try {
            val res = api.reconnectWhatsAppWeb()
            if (res.isSuccessful && res.body() != null) {
                Result.success(res.body()!!)
            } else {
                Result.failure(Exception("HTTP ${res.code()}"))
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
                val errBody = res.errorBody()?.string()
                val errMsg = try {
                    org.json.JSONObject(errBody ?: "{}").optString("error", "Failed to toggle WhatsApp Bot (${res.code()})")
                } catch (_: Exception) { "Failed to toggle WhatsApp Bot (${res.code()})" }
                Result.failure(IllegalStateException(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getStoreSettings(): Result<com.digitalchopda.app.core.network.ApiStoreSettingsDto> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline mode"))
        return try {
            val res = api.getStoreSettings()
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException("Failed to load store settings (${res.code()})"))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun updateStoreSettings(req: com.digitalchopda.app.core.network.ApiStoreSettingsDto): Result<com.digitalchopda.app.core.network.ApiStoreSettingsDto> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online"))
        return try {
            val res = api.updateStoreSettings(req)
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException("Failed to update store (${res.code()})"))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun getEwayBillConfig(): Result<com.digitalchopda.app.core.network.ApiEwayConfigDto> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline mode"))
        return try {
            val res = api.getEwayBillConfig()
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException("Failed to load E-Way config (${res.code()})"))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun saveEwayBillConfig(enabled: Boolean, gstin: String, username: String, password: String): Result<Unit> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online"))
        return try {
            val payload = mutableMapOf<String, Any>("enabled" to enabled, "gstin" to gstin, "username" to username)
            if (password.isNotBlank()) payload["password"] = password
            val res = api.saveEwayBillConfig(payload)
            if (res.isSuccessful) Result.success(Unit)
            else Result.failure(IllegalStateException("Failed to save E-Way config (${res.code()})"))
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
            val res = api.changePassword(com.digitalchopda.app.core.network.ApiChangePasswordRequest(currentPassword, newPassword))
            if (res.isSuccessful) Result.success(Unit)
            else {
                val errMsg = try {
                    org.json.JSONObject(res.errorBody()?.string() ?: "{}").optString("error", "")
                } catch (_: Exception) { "" }.ifBlank { "Password change failed (${res.code()})" }
                Result.failure(IllegalStateException(errMsg))
            }
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun getSubscriptionStatus(): Result<com.digitalchopda.app.core.network.ApiSubscriptionStatusResponse> {
        val api = apiService ?: return Result.failure(IllegalStateException("No network client"))
        return try {
            val res = api.getSubscriptionStatus()
            if (res.isSuccessful && res.body() != null) {
                val sub = res.body()!!
                val activeId = tokenStorage.getActiveCompanyId()
                if (activeId > 0) {
                    db.companyDao().updateExpiredStatus(activeId, sub.isExpired)
                }
                Result.success(sub)
            } else {
                Result.failure(Exception("HTTP ${res.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

class BillingRepository(
    private val db: ChopdaDatabase,
    val apiService: DigitalChopdaApiService? = null
) {
    private val allocateLeaseUseCase = AllocateLeaseUseCase()

    fun getInvoicesForCompany(companyId: Long): Flow<List<InvoiceEntity>> {
        return db.invoiceDao().getInvoicesForCompany(companyId)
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

    suspend fun getInvoiceById(id: Long): InvoiceEntity? {
        return db.invoiceDao().getInvoiceById(id)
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

    suspend fun syncInvoicesWithServer(companyId: Long, serverOrders: List<com.digitalchopda.app.core.network.ApiOrderDto>? = null): Result<Int> {
        val api = apiService ?: return Result.success(0)
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            try {
                // Flush local pending invoices first
                try {
                    syncPendingInvoices()
                } catch (e: Exception) {
                    android.util.Log.w("BillingRepo", "Outbox flush before order fetch had errors", e)
                }

                val remoteOrders: List<com.digitalchopda.app.core.network.ApiOrderDto> = if (serverOrders != null) {
                    serverOrders
                } else {
                    val res = api.getOrders()
                    if (!res.isSuccessful || res.body() == null) {
                        return@withContext Result.failure(Exception("Failed to fetch orders: ${res.code()}"))
                    }
                    res.body()!!
                }
                var syncedCount = 0
                db.withTransaction {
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
                                val base = kotlin.math.round(net * 100.0) / 100.0
                                val tax = kotlin.math.round(net * ((it.gstRate ?: 0.0) / 100.0) * 100.0) / 100.0
                                subAcc += base
                                taxAcc += tax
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
                        val createdAtMillis = com.digitalchopda.app.util.DateTimeUtils.parseIsoDateToMillis(o.createdAt ?: o.invoiceDate)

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
                                o.items.joinToString(", ") { "${it.productName} ×${com.digitalchopda.app.domain.model.formatQuantity(it.quantity)}" }
                            } else {
                                null
                            }

                        val itemsJsonStr = if (!o.items.isNullOrEmpty()) {
                            val lineItems = o.items.map { item ->
                                com.digitalchopda.app.domain.model.LineItem(
                                    title = item.productName,
                                    sku = item.hsnCode.orEmpty(),
                                    unitPrice = item.unitPrice,
                                    quantity = item.quantity,
                                    gstRatePercent = item.gstRate ?: 18.0,
                                    discountPercent = item.discountPercent ?: 0.0,
                                    discountAmount = item.discountAmount ?: 0.0,
                                    unit = item.unit?.ifBlank { "PCS" } ?: "PCS"
                                )
                            }
                            com.digitalchopda.app.core.document.DocumentItemParser.toJson(lineItems)
                        } else ""

                        val existing = byServerId[o.id] ?: byNumber[invoiceNum]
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
                                    serverOrderId = o.id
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
                                    idempotencyKey = "server-${o.id}-${System.currentTimeMillis()}",
                                    serverOrderId = o.id,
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
                    for (existingInv in existingAll) {
                        if (existingInv.companyId == companyId && (
                                (existingInv.serverOrderId != null && existingInv.serverOrderId !in remoteOrderIds && existingInv.syncStatus == "SYNCED") ||
                                (existingInv.serverOrderId == null && existingInv.syncStatus == "SYNCED")
                            )
                        ) {
                            db.invoiceDao().deleteInvoice(existingInv.id)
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

                com.digitalchopda.app.core.network.SyncCoordinator.markSynced("invoices:$companyId")
                Result.success(syncedCount)
            } catch (e: Exception) {
                android.util.Log.e("BillingRepository", "Error syncing orders/invoices from server", e)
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
                val updated = existing.copy(
                    grandTotal = grandTot,
                    paidAmount = recAmount,
                    status = statusStr,
                    cgst = if (o.taxMode?.equals("igst", ignoreCase = true) == true) 0.0 else ((o.taxAmount ?: (existing.cgst + existing.sgst + existing.igst)) / 2.0),
                    sgst = if (o.taxMode?.equals("igst", ignoreCase = true) == true) 0.0 else ((o.taxAmount ?: (existing.cgst + existing.sgst + existing.igst)) / 2.0),
                    igst = if (o.taxMode?.equals("igst", ignoreCase = true) == true) (o.taxAmount ?: (existing.cgst + existing.sgst + existing.igst)) else 0.0,
                    roundOff = o.roundOff ?: existing.roundOff,
                    fulfillmentStatus = o.fulfillmentStatus ?: existing.fulfillmentStatus,
                    syncStatus = "SYNCED"
                )
                db.invoiceDao().updateInvoice(updated)
                updated
            } else null
        } catch (_: Exception) { null }
    }

    suspend fun syncPaymentsWithServer(
        companyId: Long,
        serverPayments: List<com.digitalchopda.app.core.network.ApiPaymentDto>,
        pruneMissing: Boolean = true
    ): Result<Int> {
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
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
                db.withTransaction {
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
                        val paidAtMillis = sp.paidAt?.let { com.digitalchopda.app.util.DateTimeUtils.parseIsoDateToMillis(it) }
                            ?: System.currentTimeMillis()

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
                            receiptNumber = sp.receiptNumber ?: existing?.receiptNumber ?: "REC-${sp.id}",
                            notes = sp.notes ?: existing?.notes ?: "",
                            syncStatus = "SYNCED",
                            serverPaymentId = sp.id,
                            clientReferenceId = sp.clientReferenceId ?: existing?.clientReferenceId ?: java.util.UUID.randomUUID().toString(),
                            serverContactId = sp.contactId ?: existing?.serverContactId,
                            isSettlement = sp.isSettlement ?: existing?.isSettlement ?: false,
                            isVoid = sp.isVoid ?: existing?.isVoid ?: false,
                            createdAt = paidAtMillis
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
                com.digitalchopda.app.core.network.SyncCoordinator.markSynced("payments:$companyId")
                Result.success(syncedCount)
            } catch (e: Exception) {
                android.util.Log.e("BillingRepository", "Error syncing payments from server", e)
                Result.failure(e)
            }
        }
    }

    suspend fun updateFulfillmentStatus(invoiceId: Long, serverOrderId: Long?, nextStatus: String): Result<Unit> {
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            try {
                if (serverOrderId != null && serverOrderId > 0 && apiService != null) {
                    try {
                        val res = apiService.updateOrderStatus(serverOrderId, mapOf("fulfillment_status" to nextStatus))
                        if (!res.isSuccessful) {
                            val errText = res.errorBody()?.string().orEmpty()
                            val msg = Regex("\"error\"\\s*:\\s*\"([^\"]+)\"").find(errText)?.groupValues?.getOrNull(1)
                                ?: "Failed to update status (${res.code()})"
                            return@withContext Result.failure(Exception(msg))
                        }
                    } catch (e: Exception) {
                        android.util.Log.w("BillingRepository", "Offline or network error updating fulfillment status: ${e.message}")
                    }
                }
                db.invoiceDao().updateFulfillmentStatus(invoiceId, nextStatus)
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun getNextInvoiceNumber(companyId: Long): String {
        // Try live backend next number check when online
        if (apiService != null) {
            try {
                val nextRes = apiService.getNextInvoiceNumber()
                if (nextRes.isSuccessful && nextRes.body() != null) {
                    return nextRes.body()!!.suggestedNumber
                }
            } catch (_: Exception) {}
        }

        val company = db.companyDao().getCompanyById(companyId)
        val companyPrefix = company?.invoicePrefix?.trim()?.ifBlank { "DC" } ?: "DC"
        val companyFy = company?.financialYear?.ifBlank { "26-27" } ?: "26-27"

        // Cloud sequence lease fallback or dynamic acquisition
        var lease = db.leaseDao().getActiveLease(companyId)
        if (lease != null && lease.prefix != companyPrefix) {
            lease = lease.copy(prefix = companyPrefix)
            db.leaseDao().updateLease(lease)
        }

        if (lease == null || lease.toDomain().needsRenewal) {
            if (apiService != null) {
                try {
                    val leaseRes = apiService.acquireLease(
                        com.digitalchopda.app.core.network.ApiLeaseRequest(
                            deviceId = "DEVICE-01",
                            requestedBlockSize = 200
                        )
                    )
                    if (leaseRes.isSuccessful && leaseRes.body() != null) {
                        val body = leaseRes.body()!!
                        val newLease = LeaseEntity(
                            companyId = companyId,
                            prefix = body.prefix ?: companyPrefix,
                            financialYear = body.financialYear ?: companyFy,
                            rangeStart = body.rangeStart ?: 1001L,
                            rangeEnd = body.rangeEnd ?: 1200L,
                            currentCursor = body.rangeStart ?: 1001L,
                            deviceId = "DEVICE-01",
                            lastRenewedAt = System.currentTimeMillis()
                        )
                        db.leaseDao().insertOrUpdateLease(newLease)
                        lease = newLease
                    }
                } catch (_: Exception) {}
            }
        }

        if (lease == null) {
            lease = LeaseEntity(
                companyId = companyId,
                prefix = companyPrefix,
                financialYear = companyFy,
                rangeStart = 1001L,
                rangeEnd = 1200L,
                currentCursor = 1001L
            )
            db.leaseDao().insertOrUpdateLease(lease)
        }
        val domainLease = lease.toDomain()
        return domainLease.currentFormattedNumber()
    }

    suspend fun saveAndDispatchInvoice(
        company: Company,
        invoice: Invoice,
        applyAvailableCredits: Boolean = false
    ): Result<InvoiceEntity> {
        val summary = invoice.items.joinToString(", ") { "${it.title} (x${it.quantity})" }
        val itemsJson = com.digitalchopda.app.core.document.DocumentItemParser.toJson(invoice.items)
        val isEdit = invoice.id > 0L
        val existingInvoice = if (isEdit) db.invoiceDao().getInvoiceById(invoice.id) else null

        var finalInvoiceNumber = invoice.invoiceNumber

        val targetId: Long = db.withTransaction {
            if (isEdit && existingInvoice != null) {
                // Edit Mode: Retain invoice number, record revision snapshot, and update record
                finalInvoiceNumber = existingInvoice.invoiceNumber
                val revCount = db.orderRevisionDao().getRevisionCount(existingInvoice.id)
                db.orderRevisionDao().insertRevision(
                    OrderRevisionEntity(
                        companyId = company.id,
                        orderId = existingInvoice.id,
                        revisionNumber = revCount + 1,
                        revisionDate = System.currentTimeMillis(),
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
                    paidAmount = if (invoice.status == InvoiceStatus.PAID) invoice.grandTotal else if (invoice.status == InvoiceStatus.PARTIAL) invoice.paidAmount else existingInvoice.paidAmount,
                    status = invoice.status.name,
                    paymentMode = invoice.paymentMode.name,
                    syncStatus = SyncStatus.PENDING_SYNC.name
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
                    }
                }

                // Reconcile Product Inventory Stock on Edit
                if (existingInvoice.itemsJson.isNotBlank()) {
                    val oldParsed = com.digitalchopda.app.core.document.DocumentItemParser.parseLineItems(
                        itemsJson = existingInvoice.itemsJson,
                        itemsSummary = existingInvoice.itemsSummary
                    )
                    for (oldItem in oldParsed) {
                        if (oldItem.quantity > 0) {
                            val prod = db.productDao().getProductByName(company.id, oldItem.title)
                            if (prod != null) {
                                db.productDao().updateStock(prod.id, prod.stockQuantity + oldItem.quantity.toDouble())
                            }
                        }
                    }
                }
                    for (newItem in invoice.items) {
                    if (newItem.quantity > 0) {
                        val prod = db.productDao().getProductByName(company.id, newItem.title)
                        if (prod != null) {
                            db.productDao().updateStock(prod.id, prod.stockQuantity - newItem.quantity)
                        }
                    }
                }

                existingInvoice.id
            } else {
                // New Invoice Creation: Advance Sequence Lease locally (Rule 46)
                val leaseEntity = db.leaseDao().getActiveLease(company.id)
                if (leaseEntity != null) {
                    val res = allocateLeaseUseCase.allocateNextInvoiceNumber(leaseEntity.toDomain())
                    db.leaseDao().updateLease(
                        leaseEntity.copy(
                            currentCursor = res.updatedLease.currentCursor
                        )
                    )
                }
                finalInvoiceNumber = invoice.invoiceNumber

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
                    syncStatus = SyncStatus.PENDING_SYNC.name,
                    idempotencyKey = invoice.idempotencyKey
                )
                val newId = db.invoiceDao().insertInvoice(entity)

                // 1. Immediately Update Customer Khata Balance (Double-Entry Debit for unpaid balance)
                val balanceDue = entity.grandTotal - entity.paidAmount
                if (balanceDue > 0.001 && invoice.customerPhone.isNotBlank()) {
                    val customer = db.customerDao().resolveCustomer(company.id, invoice.customerName, invoice.customerPhone)
                    if (customer != null) {
                        db.customerDao().updateBalance(customer.id, balanceDue)
                    }
                }

                // 2. Immediately Decrement Local Product Stock for each item (allows negative stock parity with Backend)
                for (item in invoice.items) {
                    if (item.quantity > 0) {
                        val prod = db.productDao().getProductByName(company.id, item.title)
                        if (prod != null) {
                            db.productDao().updateStock(prod.id, prod.stockQuantity - item.quantity)
                        }
                    }
                }

                newId
            }
        }

        // Central Depot Dispatch: Push to live backend with Idempotency Key
        try {
            if (apiService != null) {
                val matchedCust = db.customerDao().resolveCustomer(company.id, invoice.customerName, invoice.customerPhone)
                val orderRequest = ApiCreateOrderRequest(
                    phone = invoice.customerPhone.ifBlank { "9999999999" },
                    name = invoice.customerName.ifBlank { "Walk-in Customer" },
                    items = invoice.items.map {
                        ApiOrderItemRequest(
                            productName = it.title,
                            quantity = it.quantity,
                            unitPrice = it.baseUnitPrice,
                            gstRate = it.gstRatePercent,
                            unit = it.unit.ifBlank { "PCS" },
                            sku = it.sku,
                            isTaxInclusive = it.isTaxIncluded,
                            discountPercent = it.discountPercent,
                            discountAmount = it.discountAmount
                        )
                    },
                    paymentStatus = when (invoice.status) {
                        InvoiceStatus.PAID -> "paid"
                        InvoiceStatus.PARTIAL -> "partially_paid"
                        InvoiceStatus.UNPAID -> "pending"
                    },
                    paymentMethod = invoice.paymentMode.name.lowercase(),
                    paidAmount = if (invoice.status == InvoiceStatus.PARTIAL) invoice.paidAmount else if (invoice.status == InvoiceStatus.PAID) invoice.grandTotal else null,
                    createInvoice = true,
                    invoiceNumber = finalInvoiceNumber,
                    gstin = matchedCust?.gstin?.takeIf { it.isNotBlank() },
                    state = matchedCust?.state?.takeIf { it.isNotBlank() },
                    taxMode = if (invoice.igst > 0.0) "igst" else "split",
                    roundOff = invoice.roundOff,
                    notes = if (isEdit) "Updated via DigitalChopda Mobile App" else "Created via DigitalChopda Mobile App",
                    clientUuid = invoice.idempotencyKey,
                    idempotencyKey = invoice.idempotencyKey,
                    contactId = matchedCust?.serverContactId,
                    applyAvailableCredits = !isEdit && applyAvailableCredits
                )

                if (isEdit && existingInvoice?.serverOrderId != null) {
                    val updateResp = apiService.updateOrder(existingInvoice.serverOrderId, orderRequest)
                    if (updateResp.isSuccessful) {
                        db.invoiceDao().updateSyncStatus(targetId, SyncStatus.SYNCED.name)
                    } else if (updateResp.code() in 400..499) {
                        val rawErr = try { updateResp.errorBody()?.string() } catch (_: Exception) { null }
                        val parsedErr = rawErr?.let { body ->
                            try { org.json.JSONObject(body).optString("error").takeIf { it.isNotBlank() } } catch (_: Exception) { null }
                        } ?: "Invoice update rejected by server (HTTP ${updateResp.code()})"
                        // Restore previous local invoice state since server rejected the edit
                        db.invoiceDao().updateInvoice(existingInvoice)
                        return Result.failure(IllegalStateException(parsedErr))
                    }
                } else {
                    val resp = apiService.createOrder(orderRequest)
                    if (resp.isSuccessful) {
                        val serverOrderId = resp.body()?.id
                        if (serverOrderId != null) {
                            db.invoiceDao().updateServerOrderIdAndSyncStatus(targetId, serverOrderId, SyncStatus.SYNCED.name)
                        } else {
                            db.invoiceDao().updateSyncStatus(targetId, SyncStatus.SYNCED.name)
                        }
                    }
                }
            }
        } catch (_: Exception) {
            // Preserves PENDING_SYNC for automatic outbox flush on reconnection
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
        context: Context,
        backendOrderId: Long,
        filename: String,
        forceRefresh: Boolean = true,
        template: String? = null
    ): File? {
        val api = apiService ?: return null
        return com.digitalchopda.app.core.document.PdfCacheUtils.downloadAndCachePdf(
            context = context,
            subDir = "invoices",
            filename = filename,
            forceRefresh = forceRefresh
        ) { api.getOrderPdf(backendOrderId, template) }
    }

    suspend fun downloadBackendQuotationPdf(
        context: Context,
        quotationId: Long,
        filename: String,
        forceRefresh: Boolean = true,
        template: String? = null
    ): File? {
        val api = apiService ?: return null
        return com.digitalchopda.app.core.document.PdfCacheUtils.downloadAndCachePdf(
            context = context,
            subDir = "quotations",
            filename = filename,
            forceRefresh = forceRefresh
        ) { api.getQuotationPdf(quotationId, template) }
    }

    suspend fun downloadBackendShippingLabelPdf(
        context: Context,
        backendOrderId: Long,
        filename: String,
        forceRefresh: Boolean = true
    ): File? {
        val api = apiService ?: return null
        return com.digitalchopda.app.core.document.PdfCacheUtils.downloadAndCachePdf(
            context = context,
            subDir = "shipping_labels",
            filename = filename,
            forceRefresh = forceRefresh
        ) { api.getOrderShippingLabelPdf(backendOrderId) }
    }

    suspend fun downloadQuotationShippingLabelPdf(
        context: Context,
        quotationId: Long,
        filename: String,
        forceRefresh: Boolean = true
    ): File? {
        val api = apiService ?: return null
        return com.digitalchopda.app.core.document.PdfCacheUtils.downloadAndCachePdf(
            context = context,
            subDir = "shipping_labels",
            filename = filename,
            forceRefresh = forceRefresh
        ) { api.getQuotationShippingLabelPdf(quotationId) }
    }

    suspend fun fetchOrderImpact(companyId: Long, invoice: InvoiceEntity): Result<com.digitalchopda.app.core.network.ApiOrderImpactResponse> {
        if (invoice.serverOrderId != null && apiService != null) {
            try {
                val res = apiService.getOrderImpact(invoice.serverOrderId)
                if (res.isSuccessful && res.body() != null) {
                    return Result.success(res.body()!!)
                }
            } catch (e: Exception) {
                android.util.Log.w("BillingRepo", "getOrderImpact remote failed, falling back to local DB: ${e.message}")
            }
        }
        val localPayments = db.paymentDao().getPaymentsSync(companyId)
            .filter { p -> p.invoiceId == invoice.id || (invoice.serverOrderId != null && p.orderId == invoice.serverOrderId) }
            .map { p ->
                com.digitalchopda.app.core.network.ApiOrderImpactPaymentDto(
                    paymentId = p.serverPaymentId ?: p.id,
                    receiptNumber = p.receiptNumber,
                    allocatedAmount = p.amount,
                    totalSettledAmount = p.amount,
                    totalPaymentAmount = p.amount,
                    paymentMode = p.paymentMode,
                    notes = p.notes
                )
            }
        val localCredits = db.creditNoteDao().getAllCreditNotesSync(companyId)
            .filter { cn -> cn.orderId == invoice.id || (invoice.serverOrderId != null && cn.orderId == invoice.serverOrderId) }
            .map { cn ->
                com.digitalchopda.app.core.network.ApiOrderImpactCreditNoteDto(
                    id = cn.serverCreditNoteId ?: cn.id,
                    creditNoteNumber = cn.creditNoteNumber,
                    amount = cn.totalAmount,
                    totalAmount = cn.totalAmount,
                    creditNoteDate = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date(cn.createdAt)),
                    reason = cn.reason,
                    notes = cn.notes
                )
            }
        return Result.success(
            com.digitalchopda.app.core.network.ApiOrderImpactResponse(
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
                        val errBody = try { res.errorBody()?.string() } catch (_: Exception) { null }
                        val errMsg = try {
                            if (!errBody.isNullOrBlank()) org.json.JSONObject(errBody).optString("error", "") else ""
                        } catch (_: Exception) { "" }.ifBlank {
                            "Cannot delete invoice (HTTP ${res.code()}). Please unlink payments or credit notes first."
                        }
                        return Result.failure(IllegalStateException(errMsg))
                    }
                }
                db.withTransaction {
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
                        val parsedItems = com.digitalchopda.app.core.document.DocumentItemParser.parseLineItems(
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
        db.invoiceDao().updateWhatsAppSent(invoiceId, System.currentTimeMillis())
    }

    suspend fun editInvoiceWithRevision(
        orderId: Long,
        updatedItems: List<com.digitalchopda.app.domain.model.LineItem>,
        reason: String? = null
    ): Result<InvoiceEntity> {
        return try {
            val invoice = db.invoiceDao().getInvoiceById(orderId)
                ?: return Result.failure(IllegalArgumentException("Invoice not found"))

            val oldItemsJson = invoice.itemsJson
            val oldGrandTotal = invoice.grandTotal

            val newSubtotal = updatedItems.sumOf { it.subtotal }
            val newTax = updatedItems.sumOf { it.gstAmount }
            val newGrandTotal = updatedItems.sumOf { it.total }
            val deltaAmount = newGrandTotal - oldGrandTotal
            val newItemsJson = com.digitalchopda.app.core.document.DocumentItemParser.toJson(updatedItems)
            val newSummary = updatedItems.joinToString(", ") { "${it.title} (x${it.quantity})" }

            val revCount = db.orderRevisionDao().getRevisionCount(orderId)
            val revision = OrderRevisionEntity(
                companyId = invoice.companyId,
                orderId = orderId,
                revisionNumber = revCount + 1,
                revisionDate = System.currentTimeMillis(),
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
                cgst = newTax / 2.0,
                sgst = newTax / 2.0,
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

    suspend fun fetchOrdersSummary(): com.digitalchopda.app.core.network.ApiOrdersSummaryResponse? {
        val api = apiService ?: return null
        return try {
            val res = api.getOrdersSummary()
            if (res.isSuccessful) res.body() else null
        } catch (_: Exception) {
            null
        }
    }

    suspend fun fetchDashboardSummary(): com.digitalchopda.app.core.network.ApiDashboardSummaryResponse? {
        val api = apiService ?: return null
        return try {
            val res = api.getDashboardSummary()
            if (res.isSuccessful) res.body() else null
        } catch (_: Exception) {
            null
        }
    }

    suspend fun fetchDashboardAnalytics(period: String = "30d"): com.digitalchopda.app.core.network.ApiDashboardAnalyticsResponse? {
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
            val req = ApiQuotationRequest(
                phone = invoice.customerPhone.ifBlank { "9999999999" },
                name = invoice.customerName.ifBlank { "Customer / Prospect" },
                items = invoice.items.map {
                    ApiQuotationItemRequest(
                        productName = it.title,
                        quantity = it.quantity,
                        rate = it.baseUnitPrice,
                        gstRate = it.gstRatePercent,
                        unit = it.unit.ifBlank { "PCS" },
                        hsnCode = it.sku.takeIf { s -> s.isNotBlank() }
                    )
                },
                termsAndConditions = "Standard commercial terms apply. Valid for 15 days from issue date.",
                docType = docType,
                proformaNumber = proformaNumber ?: if (docType == "proforma") invoice.invoiceNumber else null
            )
            val resp = api.createQuotation(req)
            if (resp.isSuccessful && resp.body() != null) {
                Result.success(resp.body()!!.id)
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
            val req = ApiQuotationRequest(
                phone = invoice.customerPhone.ifBlank { "9999999999" },
                name = invoice.customerName.ifBlank { "Customer / Prospect" },
                items = invoice.items.map {
                    ApiQuotationItemRequest(
                        productName = it.title,
                        quantity = it.quantity,
                        rate = it.baseUnitPrice,
                        gstRate = it.gstRatePercent,
                        unit = it.unit.ifBlank { "PCS" },
                        hsnCode = it.sku.takeIf { s -> s.isNotBlank() }
                    )
                },
                termsAndConditions = "Standard commercial terms apply. Valid for 15 days from issue date.",
                docType = docType,
                proformaNumber = proformaNumber ?: if (docType == "proforma") invoice.invoiceNumber else null
            )
            val resp = api.updateQuotation(serverQuotationId, req)
            if (resp.isSuccessful && resp.body() != null) {
                Result.success(resp.body()!!.id)
            } else {
                val errMsg = try {
                    org.json.JSONObject(resp.errorBody()?.string() ?: "{}").optString("error", "")
                } catch (_: Exception) { "" }.ifBlank { "Quotation update failed: ${resp.code()}" }
                Result.failure(IllegalStateException(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun downloadBackendStatementPdf(
        context: Context,
        customerId: Long,
        filename: String,
        forceRefresh: Boolean = true,
        from: String? = null,
        to: String? = null
    ): File? {
        val api = apiService ?: return null
        return com.digitalchopda.app.core.document.PdfCacheUtils.downloadAndCachePdf(
            context = context,
            subDir = "statements",
            filename = filename,
            forceRefresh = forceRefresh
        ) { api.getCustomerStatementPdf(customerId, from, to) }
    }

    suspend fun downloadBackendPaymentReceiptPdf(
        context: Context,
        paymentId: Long,
        filename: String,
        forceRefresh: Boolean = true
    ): File? {
        val api = apiService ?: return null
        return com.digitalchopda.app.core.document.PdfCacheUtils.downloadAndCachePdf(
            context = context,
            subDir = "receipts",
            filename = filename,
            forceRefresh = forceRefresh
        ) { api.getPaymentReceiptPdf(paymentId) }
    }

    suspend fun syncPendingInvoices(): Int {
        val api = apiService ?: return 0
        val pending = db.invoiceDao().getPendingSyncInvoices()
        var syncedCount = 0
        for (inv in pending) {
            try {
                val parsedItems = com.digitalchopda.app.core.document.DocumentItemParser.parseLineItems(
                    itemsJson = inv.itemsJson,
                    itemsSummary = inv.itemsSummary,
                    defaultSubtotal = inv.subtotal
                )
                val orderItems = if (parsedItems.isNotEmpty()) {
                    parsedItems.map { item ->
                        ApiOrderItemRequest(
                            productName = item.title.ifBlank { "Item" },
                            quantity = item.quantity,
                            unitPrice = item.baseUnitPrice,
                            gstRate = item.gstRatePercent,
                            unit = item.unit.ifBlank { "PCS" },
                            sku = item.sku,
                            isTaxInclusive = item.isTaxIncluded,
                            discountPercent = item.discountPercent,
                            discountAmount = item.discountAmount
                        )
                    }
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

                val isPaid = inv.status.equals("PAID", ignoreCase = true)
                val isPartial = inv.status.equals("PARTIAL", ignoreCase = true) || inv.status.equals("PARTIALLY_PAID", ignoreCase = true)
                val mappedPaymentStatus = when {
                    isPaid -> "paid"
                    isPartial -> "partially_paid"
                    else -> "pending"
                }
                val paidAmt = when {
                    isPartial -> inv.paidAmount
                    isPaid -> inv.grandTotal
                    else -> null
                }

                val matchedCust = db.customerDao().resolveCustomer(inv.companyId, inv.customerName, inv.customerPhone)
                val orderRequest = ApiCreateOrderRequest(
                    phone = inv.customerPhone.ifBlank { "9999999999" },
                    name = inv.customerName.ifBlank { "Walk-in Customer" },
                    items = orderItems,
                    paymentStatus = mappedPaymentStatus,
                    paymentMethod = inv.paymentMode.lowercase(),
                    paidAmount = paidAmt,
                    createInvoice = true,
                    invoiceNumber = inv.invoiceNumber,
                    gstin = matchedCust?.gstin?.takeIf { it.isNotBlank() },
                    state = matchedCust?.state?.takeIf { it.isNotBlank() },
                    taxMode = if (inv.igst > 0.0) "igst" else "split",
                    roundOff = inv.roundOff,
                    notes = "Synced from Mobile Outbox",
                    contactId = matchedCust?.serverContactId,
                    clientReferenceId = inv.clientReferenceId,
                    clientUuid = inv.idempotencyKey,
                    idempotencyKey = inv.idempotencyKey
                )
                val res = api.createOrder(orderRequest)
                if (res.isSuccessful) {
                    val serverId = res.body()?.id ?: 0L
                    db.invoiceDao().updateServerOrderIdAndSyncStatus(inv.id, serverId, SyncStatus.SYNCED.name)
                    syncedCount++
                } else {
                    db.invoiceDao().incrementSyncAttempts(inv.id)
                }
            } catch (e: Exception) {
                android.util.Log.e("BillingRepo", "Failed to sync invoice ${inv.invoiceNumber}", e)
                try {
                    db.invoiceDao().incrementSyncAttempts(inv.id)
                } catch (_: Exception) {}
            }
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
            val parsedItems = com.digitalchopda.app.core.document.DocumentItemParser.parseLineItems(
                itemsJson = inv.itemsJson,
                itemsSummary = inv.itemsSummary,
                defaultSubtotal = inv.subtotal
            )
            val orderItems = if (parsedItems.isNotEmpty()) {
                parsedItems.map { item ->
                    ApiOrderItemRequest(
                        productName = item.title.ifBlank { "Item" },
                        quantity = item.quantity,
                        unitPrice = item.baseUnitPrice,
                        gstRate = item.gstRatePercent,
                        unit = item.unit.ifBlank { "PCS" },
                        sku = item.sku,
                        isTaxInclusive = item.isTaxIncluded,
                        discountPercent = item.discountPercent,
                        discountAmount = item.discountAmount
                    )
                }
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

            val matchedCust = db.customerDao().resolveCustomer(inv.companyId, inv.customerName, inv.customerPhone)
            val orderRequest = ApiCreateOrderRequest(
                phone = inv.customerPhone.ifBlank { "9999999999" },
                name = inv.customerName.ifBlank { "Walk-in Customer" },
                items = orderItems,
                paymentStatus = when (inv.status.uppercase()) {
                    "PAID" -> "paid"
                    "PARTIAL", "PARTIALLY_PAID" -> "partially_paid"
                    else -> "pending"
                },
                paymentMethod = inv.paymentMode.lowercase(),
                paidAmount = if (inv.status.equals("PARTIAL", ignoreCase = true) || inv.status.equals("PARTIALLY_PAID", ignoreCase = true)) inv.paidAmount else if (inv.status.equals("PAID", ignoreCase = true)) inv.grandTotal else null,
                createInvoice = true,
                invoiceNumber = inv.invoiceNumber,
                gstin = matchedCust?.gstin?.takeIf { it.isNotBlank() },
                state = matchedCust?.state?.takeIf { it.isNotBlank() },
                taxMode = if (inv.igst > 0.0) "igst" else "split",
                roundOff = inv.roundOff,
                notes = "Synced on demand",
                contactId = matchedCust?.serverContactId,
                clientReferenceId = inv.clientReferenceId,
                clientUuid = inv.idempotencyKey,
                idempotencyKey = inv.idempotencyKey
            )
            val res = api.createOrder(orderRequest)
            if (res.isSuccessful && res.body() != null) {
                val serverId = res.body()!!.id
                db.invoiceDao().updateServerOrderIdAndSyncStatus(inv.id, serverId, SyncStatus.SYNCED.name)
                Result.success(inv.copy(serverOrderId = serverId, syncStatus = SyncStatus.SYNCED.name))
            } else {
                Result.failure(Exception("Server returned ${res.code()}: ${res.errorBody()?.string()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun syncPendingPayments(): Int {
        val api = apiService ?: return 0
        val pending = db.paymentDao().getPendingSyncPayments()
        var syncedCount = 0
        for (pmt in pending) {
            try {
                val resolvedOrderId = pmt.orderId ?: if (pmt.invoiceId != null) {
                    db.invoiceDao().getInvoiceById(pmt.invoiceId)?.serverOrderId
                } else null

                val resolvedContact = if (pmt.customerId != null && pmt.customerId > 0L) {
                    db.customerDao().getCustomerByIdOrServerId(pmt.customerId)
                } else null
                    ?: if (pmt.customerPhone.isNotBlank()) {
                        db.customerDao().resolveCustomer(pmt.companyId, pmt.customerName, pmt.customerPhone)
                    } else null

                val resolvedPhone = pmt.customerPhone.ifBlank { resolvedContact?.phone ?: "" }
                val resolvedContactId = pmt.serverContactId ?: resolvedContact?.serverContactId ?: pmt.customerId

                val isDebit = !pmt.isJama // true = You Got (Credit), false = You Gave (Debit)
                if (isDebit) {
                    if (resolvedContactId == null) {
                        continue
                    }
                    val khataReq = com.digitalchopda.app.core.network.ApiCreateKhataTransactionRequest(
                        contactId = resolvedContactId,
                        entryType = "debit",
                        amount = pmt.amount,
                        transactionDate = null,
                        particulars = pmt.notes.ifBlank { "Debit" },
                        paymentMode = pmt.paymentMode.lowercase(),
                        referenceNo = pmt.receiptNumber.ifBlank { null },
                        notes = pmt.notes.ifBlank { null },
                        clientReferenceId = pmt.clientReferenceId
                    )
                    val res = api.createKhataTransaction(khataReq)
                    if (res.isSuccessful) {
                        val body = res.body()
                        val serverId = body?.id ?: 0L
                        db.paymentDao().markSynced(
                            id = pmt.id,
                            serverId = serverId,
                            receiptNumber = pmt.receiptNumber,
                            syncStatus = "SYNCED"
                        )
                        syncedCount++
                    }
                } else {
                    val req = ApiPaymentInRequest(
                        contactId = resolvedContactId,
                        phone = resolvedPhone.ifBlank { null },
                        name = pmt.customerName.ifBlank { resolvedContact?.name },
                        amount = pmt.amount,
                        paymentMode = pmt.paymentMode.lowercase(),
                        orderId = resolvedOrderId,
                        notes = pmt.notes.ifBlank { "Mobile Payment In" },
                        paidAt = null,
                        clientReferenceId = pmt.clientReferenceId
                    )
                    val res = api.createPaymentIn(req)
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
                    } else if (res.code() == 404 && resolvedPhone.isBlank() && pmt.customerName.isBlank()) {
                        // Orphaned payment voucher from older test seed with no customer details - prune to prevent deadlock
                        db.paymentDao().markSynced(
                            id = pmt.id,
                            serverId = 0L,
                            receiptNumber = pmt.receiptNumber,
                            syncStatus = "SYNCED"
                        )
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("BillingRepo", "Failed to sync payment ${pmt.id}", e)
            }
        }
        return syncedCount
    }

    suspend fun getRecentInvoices(companyId: Long, limit: Int = 10): List<InvoiceEntity> {
        return db.invoiceDao().getRecentInvoices(companyId, limit)
    }

    fun getPaymentsForCompany(companyId: Long): Flow<List<PaymentEntity>> {
        return db.paymentDao().getPaymentsForCompany(companyId)
    }

    suspend fun getPaymentById(paymentId: Long): PaymentEntity? {
        return db.paymentDao().getPaymentById(paymentId)
    }

    suspend fun getPaymentByServerId(serverPaymentId: Long): PaymentEntity? {
        return db.paymentDao().getPaymentByServerId(serverPaymentId)
    }

    suspend fun fetchPaymentDetail(serverPaymentId: Long): Result<com.digitalchopda.app.core.network.ApiPaymentDetailResponse> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline mode"))
        return try {
            val res = api.getPaymentDetail(serverPaymentId)
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException("Failed to load payment details (${res.code()})"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchPaymentImpact(serverPaymentId: Long): Result<com.digitalchopda.app.core.network.ApiPaymentImpactResponse> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline mode"))
        return try {
            val res = api.getPaymentImpact(serverPaymentId)
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException("Failed to analyze payment impact (${res.code()})"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchOrderEInvoiceQr(serverOrderId: Long): Result<com.digitalchopda.app.core.network.ApiEInvoiceQrResponse> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline mode"))
        return try {
            val res = api.getOrderEInvoiceQr(serverOrderId)
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else {
                val errMsg = try {
                    org.json.JSONObject(res.errorBody()?.string() ?: "{}").optString("error", "")
                } catch (_: Exception) { "" }.ifBlank { "E-Invoice QR unavailable (${res.code()})" }
                Result.failure(IllegalStateException(errMsg))
            }
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun voidOrUnlinkPayment(
        paymentId: Long,
        keepInLedger: Boolean,
        reason: String = "Voided by user",
        orderId: Long? = null
    ): Result<Unit> {
        return try {
            val p = db.paymentDao().getPaymentById(paymentId)
                ?: db.paymentDao().getPaymentByServerId(paymentId)
                ?: return Result.failure(IllegalArgumentException("Payment not found"))

            if (apiService != null && p.serverPaymentId != null) {
                val payload = mutableMapOf<String, Any>(
                    "keep_in_ledger" to keepInLedger,
                    "reason" to reason
                )
                if (orderId != null) {
                    payload["order_id"] = orderId
                }
                val res = apiService.deletePayment(p.serverPaymentId, payload)
                if (!res.isSuccessful) {
                    val errBody = try { res.errorBody()?.string() } catch (_: Exception) { null }
                    val errMsg = try {
                        if (!errBody.isNullOrBlank()) org.json.JSONObject(errBody).optString("error", "") else ""
                    } catch (_: Exception) { "" }.ifBlank {
                        "Failed to update payment (HTTP ${res.code()})"
                    }
                    return Result.failure(IllegalStateException(errMsg))
                }
            }

            db.withTransaction {
                if (p.invoiceId != null) {
                    val inv = db.invoiceDao().getInvoiceById(p.invoiceId)
                    if (inv != null) {
                        val newPaid = (inv.paidAmount - p.amount).coerceAtLeast(0.0)
                        val newStatus = if (newPaid <= 0.001) "PENDING" else "PARTIAL"
                        db.invoiceDao().updatePaidAmountAndStatus(p.invoiceId, newPaid, newStatus)
                    }
                }
                if (keepInLedger) {
                    db.paymentDao().insertPayment(
                        p.copy(
                            invoiceId = null,
                            orderId = null,
                            invoiceNumber = "",
                            isSettlement = false
                        )
                    )
                } else {
                    if (p.customerId != null) {
                        val reverseDelta = if (p.isJama) p.amount else -p.amount
                        db.customerDao().updateBalance(p.customerId, reverseDelta)
                    }
                    db.paymentDao().deletePayment(p.id)
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun voidPayment(paymentId: Long, reason: String = "Voided by user"): Result<Unit> {
        return voidOrUnlinkPayment(paymentId = paymentId, keepInLedger = false, reason = reason)
    }

    suspend fun fetchStorefrontOrders(status: String? = null, q: String? = null): Result<com.digitalchopda.app.core.network.ApiStorefrontOrdersResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val api = apiService ?: return@withContext Result.failure(IllegalStateException("Network unavailable"))
                val res = api.getStorefrontOrders(status = status, q = q)
                if (res.isSuccessful && res.body() != null) {
                    Result.success(res.body()!!)
                } else {
                    Result.failure(Exception("Failed to load storefront orders (${res.code()})"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun fetchStorefrontOrderDetail(orderId: Long): Result<com.digitalchopda.app.core.network.ApiStorefrontOrderDto> {
        return withContext(Dispatchers.IO) {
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

    suspend fun updateStorefrontOrderStatus(orderId: Long, status: String): Result<com.digitalchopda.app.core.network.ApiStorefrontOrderDto> {
        return withContext(Dispatchers.IO) {
            try {
                val api = apiService ?: return@withContext Result.failure(IllegalStateException("Network unavailable"))
                val res = api.updateStorefrontOrderStatus(orderId, com.digitalchopda.app.core.network.ApiUpdateStorefrontStatusRequest(status))
                if (res.isSuccessful && res.body() != null) {
                    Result.success(res.body()!!)
                } else {
                    val errText = res.errorBody()?.string().orEmpty()
                    val msg = Regex("\"error\"\\s*:\\s*\"([^\"]+)\"").find(errText)?.groupValues?.getOrNull(1)
                        ?: "Failed to update status (${res.code()})"
                    Result.failure(Exception(msg))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun markStorefrontOrderConverted(storefrontOrderId: Long, serverOrderId: Long): Result<com.digitalchopda.app.core.network.ApiStorefrontOrderDto> {
        return withContext(Dispatchers.IO) {
            try {
                val api = apiService ?: return@withContext Result.failure(IllegalStateException("Network unavailable"))
                val res = api.updateStorefrontOrderStatus(
                    storefrontOrderId,
                    com.digitalchopda.app.core.network.ApiUpdateStorefrontStatusRequest(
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
        return withContext(Dispatchers.IO) {
            try {
                val api = apiService ?: return@withContext Result.failure(IllegalStateException("Network unavailable"))
                val res = api.convertStorefrontOrderToInvoice(orderId)
                if (!res.isSuccessful || res.body() == null) {
                    val errText = res.errorBody()?.string().orEmpty()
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

    suspend fun fetchEwayBillHub(): Result<com.digitalchopda.app.core.network.ApiEwayHubResponse> {
        return withContext(Dispatchers.IO) {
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
        req: com.digitalchopda.app.core.network.ApiEwayBillGenerateRequest
    ): Result<com.digitalchopda.app.core.network.ApiEwayBillResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val api = apiService ?: return@withContext Result.failure(IllegalStateException("Network unavailable"))
                val inv = db.invoiceDao().getInvoiceById(localInvoiceId)
                val serverId = inv?.serverOrderId ?: localInvoiceId
                val res = api.generateEwayBill(serverId, req)
                if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
                else {
                    val err = Regex("\"error\"\\s*:\\s*\"([^\"]+)\"").find(res.errorBody()?.string().orEmpty())?.groupValues?.getOrNull(1)
                    Result.failure(Exception(err ?: "E-Way Bill generation failed (${res.code()})"))
                }
            } catch (e: Exception) { Result.failure(e) }
        }
    }

    suspend fun updateEwayVehicle(localInvoiceId: Long, vehicleNo: String): Result<com.digitalchopda.app.core.network.ApiEwayBillResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val api = apiService ?: return@withContext Result.failure(IllegalStateException("Network unavailable"))
                val inv = db.invoiceDao().getInvoiceById(localInvoiceId)
                val serverId = inv?.serverOrderId ?: localInvoiceId
                val res = api.updateEwayVehicle(serverId, com.digitalchopda.app.core.network.ApiEwayBillUpdateVehicleRequest(vehicleNo = vehicleNo.trim()))
                if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
                else Result.failure(Exception("Vehicle update failed (${res.code()})"))
            } catch (e: Exception) { Result.failure(e) }
        }
    }

    suspend fun cancelEwayBill(localInvoiceId: Long, reason: String = "Cancelled by user"): Result<com.digitalchopda.app.core.network.ApiEwayBillResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val api = apiService ?: return@withContext Result.failure(IllegalStateException("Network unavailable"))
                val inv = db.invoiceDao().getInvoiceById(localInvoiceId)
                val serverId = inv?.serverOrderId ?: localInvoiceId
                val res = api.cancelEwayBill(serverId, com.digitalchopda.app.core.network.ApiEwayBillCancelRequest(cancelRmrk = reason))
                if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
                else Result.failure(Exception("Cancel E-Way Bill failed (${res.code()})"))
            } catch (e: Exception) { Result.failure(e) }
        }
    }

    suspend fun downloadEwaySlipPdf(localInvoiceId: Long, cacheDir: java.io.File): Result<java.io.File> {
        return withContext(Dispatchers.IO) {
            try {
                val api = apiService ?: return@withContext Result.failure(IllegalStateException("Network unavailable"))
                val inv = db.invoiceDao().getInvoiceById(localInvoiceId)
                val serverId = inv?.serverOrderId ?: localInvoiceId
                val res = api.downloadEwayBillSlipPdf(serverId)
                if (!res.isSuccessful || res.body() == null) return@withContext Result.failure(Exception("Failed to download EWB slip (${res.code()})"))
                val outFile = java.io.File(cacheDir, "EWayBill_${serverId}_${System.currentTimeMillis()}.pdf")
                res.body()!!.byteStream().use { input -> outFile.outputStream().use { output -> input.copyTo(output) } }
                Result.success(outFile)
            } catch (e: Exception) { Result.failure(e) }
        }
    }
}

class InventoryRepository(
    private val db: ChopdaDatabase,
    private val apiService: DigitalChopdaApiService? = null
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
        val now = System.currentTimeMillis()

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

    suspend fun syncProductsWithServer(companyId: Long): Result<Int> = withContext(Dispatchers.IO) {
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

    suspend fun syncStockDeltaWithServer(itemId: Long, delta: Int, baseVersion: Int): Result<com.digitalchopda.app.core.network.StockRebaseResponse> {
        if (apiService != null) {
            try {
                val resp = apiService.rebaseStockDelta(
                    com.digitalchopda.app.core.network.ApiStockSyncDeltaRequest(
                        itemId = itemId,
                        deltaQuantity = delta,
                        baseVersion = baseVersion
                    )
                )
                if (resp.isSuccessful && resp.body() != null) {
                    val body = resp.body()!!
                    val newQty = body.updatedQuantity ?: 0
                    val newVer = body.updatedVersion ?: (baseVersion + 1)
                    db.itemDao().updateStockQuantityAndVersion(itemId, newQty, newVer, System.currentTimeMillis())
                    return Result.success(
                        com.digitalchopda.app.core.network.StockRebaseResponse(
                            success = true,
                            itemId = itemId,
                            updatedQuantity = newQty,
                            updatedVersion = newVer,
                            rebasedCleanly = body.rebasedCleanly ?: true
                        )
                    )
                }
            } catch (e: Exception) {
                return Result.failure(e)
            }
        }
        return Result.failure(IllegalStateException("No network client configured for stock sync"))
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
    private val apiService: DigitalChopdaApiService? = null
) {
    fun getCustomers(companyId: Long): Flow<List<CustomerEntity>> = getCustomersForCompany(companyId)

    fun getCustomersForCompany(companyId: Long): Flow<List<CustomerEntity>> {
        return db.customerDao().getCustomersForCompany(companyId)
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
    suspend fun lookupGstin(gstin: String): Result<com.digitalchopda.app.core.network.ApiGstinLookupResponse> {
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
                    val s = res.errorBody()?.string()
                    if (!s.isNullOrBlank()) org.json.JSONObject(s).optString("error", "") else ""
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
    suspend fun fetchCustomerLedger(contactId: Long): Result<Party360Detail> {
        val api = apiService ?: return Result.failure(IllegalStateException("API Service not available"))
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            try {
                val res = api.getCustomerLedger(contactId)
                if (!res.isSuccessful || res.body() == null) {
                    return@withContext Result.failure(Exception("Failed to load ledger: ${res.code()}"))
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
                    serverContactId = serverContact?.id ?: contactId,
                    serverOutstanding = body.netBalance ?: 0.0
                )

                val entries = body.entries?.map { e ->
                    val dateMillis = com.digitalchopda.app.util.DateTimeUtils.parseIsoDateToMillis(e.date)
                    PartyLedgerEntry(
                        id = e.id ?: "entry-${System.currentTimeMillis()}",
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
                        paymentMode = e.paymentMode ?: "—"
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
                        netOutstanding = netOutstanding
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

                    // Assemble raw ledger entries
                    val rawEntries = mutableListOf<PartyLedgerEntry>()

                    // 1. Opening Balance (Explicit or Synced from Party Balance)
                    val txNet = partyInvoices.sumOf { it.grandTotal } -
                            partyPayments.filter { it.isJama }.sumOf { it.amount } +
                            partyPayments.filter { !it.isJama }.sumOf { it.amount }

                    val hasExplicitOpen = customer.openingBalance != 0.0
                    val effectiveOpeningBalance = when {
                        hasExplicitOpen -> customer.openingBalance
                        kotlin.math.abs(customer.balance - txNet) > 0.01 -> kotlin.math.abs(customer.balance - txNet)
                        partyInvoices.isEmpty() && partyPayments.isEmpty() && customer.balance != 0.0 -> kotlin.math.abs(customer.balance)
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
                                date = customer.openingBalanceDate ?: (System.currentTimeMillis() - 30L * 24 * 60 * 60 * 1000),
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

                    // 2. Sales Invoices (Debits to customer / Udhar)
                    for (inv in partyInvoices) {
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

                    // 3. Payments (Jama / Udhar)
                    for (pay in partyPayments) {
                        val isCredit = pay.isJama
                        val coCreatedInv = partyInvoices.firstOrNull { inv ->
                            val sameDoc = (pay.invoiceId != null && pay.invoiceId == inv.id) ||
                                (pay.orderId != null && pay.orderId == inv.serverOrderId) ||
                                (pay.invoiceNumber.isNotBlank() && pay.invoiceNumber == inv.invoiceNumber)
                            sameDoc && kotlin.math.abs(pay.createdAt - inv.createdAt) <= 15_000L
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
                        entry.copy(runningBalance = Math.round(running * 100.0) / 100.0)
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
        allocations: List<com.digitalchopda.app.core.network.ApiPaymentAllocationItemDto>? = null
    ): Long {
        val paymentId = db.withTransaction {
            val customer = db.customerDao().getCustomerById(customerId) ?: return@withTransaction -1L
            val receiptNo = "REC-${System.currentTimeMillis() % 100000}"

            var targetInvoiceId = invoiceId
            var targetOrderId = orderId
            var targetInvoiceNumber = invoiceNumber ?: ""

            if (!allocations.isNullOrEmpty()) {
                val matchedNumbers = mutableListOf<String>()
                for (item in allocations) {
                    val invoice = db.invoiceDao().getInvoiceByServerOrderId(item.orderId)
                        ?: db.invoiceDao().getInvoiceById(item.orderId)
                    if (invoice != null) {
                        matchedNumbers.add(invoice.invoiceNumber)
                        val newPaidAmount = invoice.paidAmount + item.amount
                        val newStatus = if (newPaidAmount >= (invoice.grandTotal - 0.001)) "PAID" else "PARTIAL"
                        db.invoiceDao().updatePaidAmountAndStatus(invoice.id, newPaidAmount, newStatus)
                        if (targetInvoiceId == null) targetInvoiceId = invoice.id
                        if (targetOrderId == null) targetOrderId = invoice.serverOrderId
                    }
                }
                if (matchedNumbers.isNotEmpty()) {
                    targetInvoiceNumber = matchedNumbers.joinToString(", ")
                }
            } else if (targetInvoiceId != null) {
                val invoice = db.invoiceDao().getInvoiceById(targetInvoiceId)
                if (invoice != null) {
                    if (targetInvoiceNumber.isBlank()) {
                        targetInvoiceNumber = invoice.invoiceNumber
                    }
                    if (targetOrderId == null) {
                        targetOrderId = invoice.serverOrderId
                    }
                    val newPaidAmount = invoice.paidAmount + amount
                    val newStatus = if (newPaidAmount >= (invoice.grandTotal - 0.001)) "PAID" else "PARTIAL"
                    db.invoiceDao().updatePaidAmountAndStatus(targetInvoiceId, newPaidAmount, newStatus)
                }
            } else if (targetOrderId != null) {
                val invoice = db.invoiceDao().getInvoiceByServerOrderId(targetOrderId)
                if (invoice != null) {
                    targetInvoiceId = invoice.id
                    if (targetInvoiceNumber.isBlank()) {
                        targetInvoiceNumber = invoice.invoiceNumber
                    }
                    val newPaidAmount = invoice.paidAmount + amount
                    val newStatus = if (newPaidAmount >= (invoice.grandTotal - 0.001)) "PAID" else "PARTIAL"
                    db.invoiceDao().updatePaidAmountAndStatus(invoice.id, newPaidAmount, newStatus)
                }
            }

            val payment = PaymentEntity(
                companyId = companyId,
                customerId = customerId,
                customerName = customer.name,
                customerPhone = customer.phone,
                amount = amount,
                isJama = isJama,
                paymentMode = paymentMode.lowercase(),
                receiptNumber = receiptNo,
                notes = notes,
                syncStatus = "PENDING_SYNC",
                invoiceId = targetInvoiceId,
                orderId = targetOrderId,
                invoiceNumber = targetInvoiceNumber,
                isSettlement = !allocations.isNullOrEmpty() || targetInvoiceId != null
            )
            val insertedId = db.paymentDao().insertPayment(payment)
            val delta = if (isJama) -amount else amount
            db.customerDao().updateBalance(customerId, delta)
            insertedId
        }

        if (paymentId > 0 && apiService != null) {
            withContext(Dispatchers.IO) {
                try {
                    val pmt = db.paymentDao().getPaymentById(paymentId) ?: return@withContext
                    // Mark as SYNCING so background sync worker does not pick it up concurrently
                    db.paymentDao().updateSyncStatus(paymentId, "SYNCING")
                    val customer = db.customerDao().getCustomerById(customerId)
                    val resolvedContactId = customer?.serverContactId ?: customerId
                    if (isJama) {
                        val req = ApiPaymentInRequest(
                            contactId = resolvedContactId,
                            phone = customer?.phone?.ifBlank { null },
                            name = customer?.name?.ifBlank { null },
                            amount = amount,
                            paymentMode = paymentMode.lowercase(),
                            orderId = pmt.orderId,
                            notes = notes.ifBlank { "Mobile Payment In" },
                            paidAt = null,
                            clientReferenceId = pmt.clientReferenceId,
                            allocations = allocations
                        )
                        val res = apiService.createPaymentIn(req)
                        if (res.isSuccessful && res.body() != null) {
                            val body = res.body()!!
                            db.paymentDao().markSynced(
                                id = paymentId,
                                serverId = body.id ?: 0L,
                                receiptNumber = body.receiptNumber ?: pmt.receiptNumber,
                                syncStatus = "SYNCED"
                            )
                        } else {
                            db.paymentDao().updateSyncStatus(paymentId, "PENDING_SYNC")
                        }
                    } else {
                        val khataReq = com.digitalchopda.app.core.network.ApiCreateKhataTransactionRequest(
                            contactId = resolvedContactId,
                            entryType = "debit",
                            amount = amount,
                            transactionDate = null,
                            particulars = notes.ifBlank { "Payment Out" },
                            paymentMode = paymentMode.lowercase(),
                            referenceNo = pmt.receiptNumber.ifBlank { null },
                            notes = notes.ifBlank { null },
                            clientReferenceId = pmt.clientReferenceId
                        )
                        val res = apiService.createKhataTransaction(khataReq)
                        if (res.isSuccessful && res.body() != null) {
                            db.paymentDao().markSynced(
                                id = paymentId,
                                serverId = res.body()!!.id,
                                receiptNumber = pmt.receiptNumber,
                                syncStatus = "SYNCED"
                            )
                        } else {
                            db.paymentDao().updateSyncStatus(paymentId, "PENDING_SYNC")
                        }
                    }
                } catch (e: Exception) {
                    android.util.Log.e("CustomerRepo", "Failed immediate payment sync: ${e.message}")
                    db.paymentDao().updateSyncStatus(paymentId, "PENDING_SYNC")
                }
            }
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

            val safeClientRefId = party.clientReferenceId.ifBlank { java.util.UUID.randomUUID().toString() }
            var entityToSave = if (party.clientReferenceId != safeClientRefId) party.copy(clientReferenceId = safeClientRefId) else party

            if (apiService != null) {
                val req = com.digitalchopda.app.core.network.ApiCreateContactRequest(
                    name = entityToSave.name,
                    phone = entityToSave.phone,
                    partyType = entityToSave.partyType,
                    partyTag = entityToSave.partyTag,
                    openingBalance = entityToSave.openingBalance,
                    openingBalanceType = entityToSave.openingBalanceType,
                    creditLimit = entityToSave.creditLimit,
                    gstin = entityToSave.gstin.ifBlank { null },
                    pan = entityToSave.pan.ifBlank { null },
                    billingAddress = entityToSave.address.ifBlank { null },
                    city = entityToSave.city.ifBlank { null },
                    state = entityToSave.state.ifBlank { null },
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
                    } else {
                        val errBody = createRes.errorBody()?.string()
                        val errMsg = try {
                            org.json.JSONObject(errBody ?: "{}").optString("error", "Failed to create party (${createRes.code()})")
                        } catch (_: Exception) {
                            "Failed to create party (${createRes.code()})"
                        }
                        return Result.failure(IllegalStateException(errMsg))
                    }
                } catch (e: java.io.IOException) {
                    // Offline fallback: save locally as unsynced
                    android.util.Log.w("CustomerRepo", "Network unavailable, saving party offline: ${e.message}")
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
        var count = 0
        for (u in unsynced) {
            try {
                val req = com.digitalchopda.app.core.network.ApiCreateContactRequest(
                    name = u.name,
                    phone = com.digitalchopda.app.util.PhoneSanitizer.normalize(u.phone),
                    partyType = u.partyType,
                    partyTag = u.partyTag,
                    openingBalance = u.openingBalance,
                    openingBalanceType = u.openingBalanceType,
                    creditLimit = u.creditLimit,
                    gstin = u.gstin.ifBlank { null },
                    pan = u.pan.ifBlank { null },
                    billingAddress = u.address.ifBlank { null },
                    city = u.city.ifBlank { null },
                    state = u.state.ifBlank { null },
                    clientReferenceId = u.clientReferenceId
                )
                val createRes = api.createContact(req)
                if (createRes.isSuccessful && createRes.body() != null) {
                    val serverContact = createRes.body()!!
                    db.customerDao().updateServerContactId(
                        id = u.id,
                        serverContactId = serverContact.id,
                        outstanding = serverContact.outstanding ?: serverContact.balance ?: u.balance
                    )
                    count++
                }
            } catch (e: Exception) {
                android.util.Log.e("CustomerRepo", "Error syncing local contact ${u.phone}", e)
            }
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
        state: String
    ): Result<Unit> {
        return try {
            val existing = db.customerDao().getCustomerById(customerId)
                ?: return Result.failure(IllegalArgumentException("Party not found"))
            val cleanName = name.trim()
            val cleanPhone = phone.trim()
            val updatedLocal = existing.copy(
                name = cleanName,
                phone = cleanPhone,
                partyType = partyType,
                partyTag = partyTag,
                creditLimit = creditLimit,
                gstin = gstin.trim().uppercase(),
                pan = pan.trim().uppercase(),
                address = address.trim(),
                city = city.trim(),
                state = state.trim()
            )
            if (apiService != null && existing.serverContactId != null && existing.serverContactId > 0L) {
                val res = apiService.updateContact(
                    existing.serverContactId,
                    com.digitalchopda.app.core.network.ApiCreateContactRequest(
                        name = cleanName,
                        phone = cleanPhone,
                        partyType = partyType,
                        partyTag = partyTag,
                        openingBalance = existing.openingBalance,
                        openingBalanceType = existing.openingBalanceType,
                        creditLimit = creditLimit,
                        gstin = gstin.trim().uppercase().ifBlank { null },
                        pan = pan.trim().uppercase().ifBlank { null },
                        billingAddress = address.trim().ifBlank { null },
                        city = city.trim().ifBlank { null },
                        state = state.trim().ifBlank { null },
                        clientReferenceId = existing.clientReferenceId
                    )
                )
                if (!res.isSuccessful) {
                    val errBody = res.errorBody()?.string()
                    val err = try {
                        org.json.JSONObject(errBody ?: "{}").optString("error", "Failed to update party (${res.code()})")
                    } catch (_: Exception) { "Failed to update party (${res.code()})" }
                    return Result.failure(IllegalStateException(err))
                }
            }
            db.customerDao().insertCustomer(updatedLocal)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun sendStatementViaCompanyWhatsApp(customerId: Long): Result<String> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline: Cloud bot unavailable"))
        return try {
            val customer = getCustomerByIdOrServerId(customerId)
            val serverId = customer?.serverContactId ?: customerId
            val res = api.sendStatementViaCompanyWhatsApp(serverId)
            if (res.isSuccessful && res.body()?.ok != false) {
                Result.success(res.body()?.message ?: "Statement queued on WhatsApp Bot")
            } else {
                val errBody = res.errorBody()?.string()
                val err = try {
                    org.json.JSONObject(errBody ?: "{}").optString("error", res.body()?.error ?: "WhatsApp Bot unavailable")
                } catch (_: Exception) { res.body()?.error ?: "WhatsApp Bot unavailable" }
                Result.failure(IllegalStateException(err))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getCreditSummary(): Result<com.digitalchopda.app.core.network.ApiCreditSummaryResponse> {
        val api = apiService ?: return Result.failure(IllegalStateException("No network client"))
        return try {
            val res = api.getCreditSummary()
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException("Failed to fetch credit summary (${res.code()})"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getPaymentImpact(serverPaymentId: Long): Result<com.digitalchopda.app.core.network.ApiPaymentImpactResponse> {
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
    ): Result<com.digitalchopda.app.core.network.ApiPaymentDetailResponse> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to edit payment"))
        return try {
            val req = com.digitalchopda.app.core.network.ApiUpdatePaymentRequest(
                amount = amount,
                paymentMode = paymentMode,
                referenceNo = referenceNo,
                paidAt = paidAt,
                notes = notes
            )
            val res = api.updatePayment(serverPaymentId, req)
            if (res.isSuccessful && res.body() != null) {
                Result.success(res.body()!!)
            } else {
                val errMsg = try {
                    org.json.JSONObject(res.errorBody()?.string() ?: "{}").optString("error", "")
                } catch (_: Exception) { "" }.ifBlank { "Payment update failed (${res.code()})" }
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
                val errMsg = try {
                    org.json.JSONObject(res.errorBody()?.string() ?: "{}").optString("error", "")
                } catch (_: Exception) { "" }.ifBlank { "Failed to delete Khata entry (${res.code()})" }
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
                com.digitalchopda.app.core.network.ApiUpdateKhataTxRequest(
                    amount = amount,
                    entryType = entryType,
                    particulars = particulars,
                    paymentMode = paymentMode,
                    notes = notes
                )
            )
            if (res.isSuccessful) Result.success(Unit)
            else {
                val errMsg = try {
                    org.json.JSONObject(res.errorBody()?.string() ?: "{}").optString("error", "")
                } catch (_: Exception) { "" }.ifBlank { "Failed to update Khata entry (${res.code()})" }
                Result.failure(IllegalStateException(errMsg))
            }
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun fetchPortalPaymentSubmissions(status: String? = "pending"): Result<List<com.digitalchopda.app.core.network.ApiPortalPaymentSubmissionDto>> {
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
                val errMsg = try {
                    org.json.JSONObject(res.errorBody()?.string() ?: "{}").optString("error", "")
                } catch (_: Exception) { "" }.ifBlank { "Review failed (${res.code()})" }
                Result.failure(IllegalStateException(errMsg))
            }
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun fetchCustomerUnpaidInvoices(serverCustomerId: Long): Result<List<com.digitalchopda.app.core.network.ApiUnpaidInvoiceDto>> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline mode"))
        return try {
            val res = api.getCustomerUnpaidInvoices(serverCustomerId)
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException("Failed to load unpaid invoices (${res.code()})"))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun fetchCustomerAvailableCredits(serverCustomerId: Long): Result<com.digitalchopda.app.core.network.ApiAvailableCreditsResponse> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline mode"))
        return try {
            val res = api.getCustomerAvailableCredits(serverCustomerId)
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException("Failed to load available credits (${res.code()})"))
        } catch (e: Exception) { Result.failure(e) }
    }

    private fun parseApiError(errBody: String?, fallback: String): String {
        if (errBody.isNullOrBlank()) return fallback
        return try {
            val obj = org.json.JSONObject(errBody)
            obj.optString("error").takeIf { it.isNotBlank() }
                ?: obj.optString("message").takeIf { it.isNotBlank() }
                ?: fallback
        } catch (_: Exception) {
            errBody.take(180)
        }
    }

    suspend fun fetchCreditNoteDetail(serverCreditNoteId: Long): Result<com.digitalchopda.app.core.network.ApiCreditNoteDto> {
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
                mapOf("use_applied_date" to false, "allocations" to allocations)
            )
            if (res.isSuccessful) Result.success(Unit)
            else {
                val errBody = runCatching { res.errorBody()?.string() }.getOrNull()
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
                mapOf("use_applied_date" to false, "allocations" to allocations)
            )
            if (res.isSuccessful) Result.success(Unit)
            else {
                val errBody = runCatching { res.errorBody()?.string() }.getOrNull()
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
                    val errBody = try { res.errorBody()?.string() } catch (_: Exception) { null }
                    val errMsg = try {
                        if (!errBody.isNullOrBlank()) org.json.JSONObject(errBody).optString("error", "") else ""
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

    suspend fun syncContactsWithServer(companyId: Long, serverContacts: List<com.digitalchopda.app.core.network.ApiContactDto>? = null): Result<Int> {
        val api = apiService ?: return Result.failure(IllegalStateException("No network client"))
        return try {
            // First push any unsynced offline customers created locally
            syncPendingContacts(companyId)

            val contacts: List<com.digitalchopda.app.core.network.ApiContactDto> = if (serverContacts != null) {
                serverContacts
            } else {
                val res = api.getContacts()
                if (res.isSuccessful && res.body() != null) {
                    res.body()!!
                } else {
                    val errMsg = "Failed to fetch contacts: ${res.code()}"
                    android.util.Log.e("CustomerRepo", errMsg)
                    return Result.failure(Exception(errMsg))
                }
            }
                android.util.Log.i("CustomerRepo", "syncContactsWithServer(company=$companyId) fetched ${contacts.size} contacts")
                val localCustomers = db.customerDao().getCustomersSync(companyId)
                val byServerId = localCustomers.filter { it.serverContactId != null }.associateBy { it.serverContactId }
                // Migration 079: Multi-party shared phone numbers — only match unlinked local rows by (name, phone)
                // so two distinct parties sharing one phone number never overwrite each other.
                val unlinkedByNameAndPhone = localCustomers
                    .filter { it.serverContactId == null }
                    .associateBy { "${it.name.trim().lowercase()}|${com.digitalchopda.app.util.PhoneSanitizer.normalize(it.phone)}" }

                db.withTransaction {
                    for (c in contacts) {
                        val safePhone = c.phone.orEmpty()
                        val normPhone = com.digitalchopda.app.util.PhoneSanitizer.normalize(safePhone)
                        val cNameKey = "${(c.name ?: "").trim().lowercase()}|$normPhone"
                        val existing = byServerId[c.id]
                            ?: unlinkedByNameAndPhone[cNameKey]
                        val openingBal = c.openingBalance ?: 0.0
                        val defaultOpening = if (c.openingBalanceType?.equals("to_receive", ignoreCase = true) == true) openingBal else if (c.openingBalanceType?.equals("to_pay", ignoreCase = true) == true) -openingBal else 0.0
                        val resolvedBalance = c.outstanding ?: c.balance ?: defaultOpening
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
                            serverContactId = c.id,
                            clientReferenceId = existing?.clientReferenceId ?: java.util.UUID.randomUUID().toString(),
                            serverOutstanding = resolvedBalance
                        )
                        db.customerDao().insertCustomer(entity)
                    }

                    // 🧹 Authoritative Reconciliation: Prune stale or reseeded parties that no longer exist on Central Depot
                    val remoteServerIds = contacts.map { it.id }.toSet()
                    val currentLocal = db.customerDao().getCustomersSync(companyId)
                    val stale = currentLocal.filter { it.serverContactId != null && it.serverContactId !in remoteServerIds }
                    for (s in stale) {
                        db.customerDao().deleteCustomer(s.id)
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
                com.digitalchopda.app.core.network.SyncCoordinator.markSynced("contacts:$companyId")
                Result.success(contacts.size)
        } catch (e: Exception) {
            android.util.Log.e("CustomerRepo", "syncContactsWithServer failed for company=$companyId", e)
            Result.failure(e)
        }
    }

    suspend fun recordPaymentOut(
        companyId: Long,
        partyId: Long,
        amount: Double,
        paymentMode: String,
        referenceNo: String,
        notes: String
    ): Result<Long> {
        return try {
            val id = db.withTransaction {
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

                val payment = PaymentEntity(
                    companyId = companyId,
                    customerId = partyId,
                    customerPhone = phone,
                    customerName = name,
                    amount = amount,
                    isJama = false, // Debit: You Gave money
                    isSettlement = true,
                    paymentMode = paymentMode.lowercase(),
                    receiptNumber = referenceNo.ifBlank { "PAY-${System.currentTimeMillis() % 100000}" },
                    notes = notes.ifBlank { "Supplier Payment Out" },
                    syncStatus = "PENDING_SYNC"
                )
                db.paymentDao().insertPayment(payment)
            }
            if (id > 0 && apiService != null) {
                withContext(Dispatchers.IO) {
                    try {
                        val pmt = db.paymentDao().getPaymentById(id)
                        db.paymentDao().updateSyncStatus(id, "SYNCING")
                        val customer = db.customerDao().getCustomerById(partyId)
                        val resolvedContactId = customer?.serverContactId ?: partyId
                        val khataReq = com.digitalchopda.app.core.network.ApiCreateKhataTransactionRequest(
                            contactId = resolvedContactId,
                            entryType = "debit",
                            amount = amount,
                            transactionDate = null,
                            particulars = notes.ifBlank { "Supplier Payment Out" },
                            paymentMode = paymentMode.lowercase(),
                            referenceNo = referenceNo.ifBlank { null },
                            notes = notes.ifBlank { null },
                            clientReferenceId = pmt?.clientReferenceId
                        )
                        val res = apiService.createKhataTransaction(khataReq)
                        if (res.isSuccessful && res.body() != null) {
                            db.paymentDao().markSynced(
                                id = id,
                                serverId = res.body()!!.id,
                                receiptNumber = referenceNo.ifBlank { "PAY-$id" },
                                syncStatus = "SYNCED"
                            )
                        } else {
                            db.paymentDao().updateSyncStatus(id, "PENDING_SYNC")
                        }
                    } catch (e: Exception) {
                        android.util.Log.e("CustomerRepo", "Failed immediate payment out sync: ${e.message}")
                        db.paymentDao().updateSyncStatus(id, "PENDING_SYNC")
                    }
                }
            }
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

class QuotationRepository(
    private val db: ChopdaDatabase,
    val apiService: DigitalChopdaApiService? = null
) {
    fun getQuotationsForCompany(companyId: Long): Flow<List<QuotationEntity>> {
        return db.quotationDao().getQuotationsForCompany(companyId)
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
                    val errMsg = try {
                        org.json.JSONObject(res.errorBody()?.string() ?: "{}").optString("error", "")
                    } catch (_: Exception) { "" }.ifBlank { "Status update failed (${res.code()})" }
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
        for (q in pending) {
            try {
                val parsedItems = com.digitalchopda.app.core.document.DocumentItemParser.parseLineItems(
                    itemsJson = q.itemsJson,
                    itemsSummary = q.itemsSummary,
                    defaultSubtotal = q.subtotal
                )
                val itemsReq = if (parsedItems.isNotEmpty()) {
                    parsedItems.map {
                        ApiQuotationItemRequest(
                            productName = it.title.ifBlank { "Quotation Item" },
                            quantity = it.quantity,
                            rate = it.baseUnitPrice,
                            gstRate = it.gstRatePercent,
                            unit = it.unit.ifBlank { "PCS" },
                            hsnCode = it.sku.takeIf { s -> s.isNotBlank() }
                        )
                    }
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
                    items = itemsReq,
                    termsAndConditions = "Standard commercial terms apply. Valid for 15 days from issue date.",
                    docType = q.docType,
                    proformaNumber = q.proformaNumber ?: if (q.docType == "proforma") q.quotationNumber else null
                )
                val res = api.createQuotation(req)
                if (res.isSuccessful && res.body() != null) {
                    val srvId = res.body()!!.id
                    db.quotationDao().updateServerQuotationIdAndSyncStatus(q.id, srvId, "SYNCED")
                    syncedCount++
                }
            } catch (e: Exception) {
                android.util.Log.e("QuotationRepo", "Failed to sync quotation ${q.quotationNumber}", e)
            }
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
            val parsedItems = com.digitalchopda.app.core.document.DocumentItemParser.parseLineItems(
                itemsJson = q.itemsJson,
                itemsSummary = q.itemsSummary,
                defaultSubtotal = q.subtotal
            )
            val itemsReq = if (parsedItems.isNotEmpty()) {
                parsedItems.map {
                    ApiQuotationItemRequest(
                        productName = it.title.ifBlank { "Quotation Item" },
                        quantity = it.quantity,
                        rate = it.baseUnitPrice,
                        gstRate = it.gstRatePercent,
                        unit = it.unit.ifBlank { "PCS" },
                        hsnCode = it.sku.takeIf { s -> s.isNotBlank() }
                    )
                }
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
                items = itemsReq,
                termsAndConditions = "Standard commercial terms apply. Valid for 15 days from issue date.",
                docType = q.docType,
                proformaNumber = q.proformaNumber ?: if (q.docType == "proforma") q.quotationNumber else null
            )
            val res = api.createQuotation(req)
            if (res.isSuccessful && res.body() != null) {
                val srvId = res.body()!!.id
                db.quotationDao().updateServerQuotationIdAndSyncStatus(q.id, srvId, "SYNCED")
                Result.success(q.copy(serverQuotationId = srvId, syncStatus = "SYNCED"))
            } else {
                Result.failure(Exception("Server returned ${res.code()}: ${res.errorBody()?.string()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun syncQuotationsWithServer(companyId: Long, serverQuotations: List<com.digitalchopda.app.core.network.ApiQuotationDto>? = null): Result<Int> {
        val api = apiService ?: return Result.success(0)
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            try {
                // Flush pending local outbox first
                try {
                    syncPendingQuotations()
                } catch (e: Exception) {
                    android.util.Log.w("QuotationRepo", "Outbox flush before quotation fetch had errors", e)
                }

                val remoteQuotations: List<com.digitalchopda.app.core.network.ApiQuotationDto> = if (serverQuotations != null) {
                    serverQuotations
                } else {
                    val res = api.getQuotations()
                    if (!res.isSuccessful || res.body() == null) {
                        return@withContext Result.failure(Exception("Failed to fetch quotations: ${res.code()}"))
                    }
                    res.body()!!
                }
                var syncedCount = 0
                db.withTransaction {
                    val localQuotations = db.quotationDao().getAllQuotationsSync(companyId)
                    val byServerId = localQuotations.filter { it.serverQuotationId != null }.associateBy { it.serverQuotationId!! }
                    val byNumber = localQuotations.associateBy { it.quotationNumber }
                    val remoteServerIds = HashSet<Long>(remoteQuotations.size)

                    for (q in remoteQuotations) {
                        val qBizId = q.businessId ?: 1L
                        if (qBizId != companyId && companyId != 1L) {
                            continue
                        }
                        remoteServerIds.add(q.id)
                        val resolvedDocType = q.docType?.lowercase()?.takeIf { it == "proforma" || it == "quotation" } ?: "quotation"
                        val quoteNumber = q.proformaNumber?.takeIf { it.isNotBlank() }
                            ?: q.quotationNumber
                            ?: if (resolvedDocType == "proforma") "PI-${q.id.toString().padStart(4, '0')}" else "QT-${q.id.toString().padStart(4, '0')}"
                        val custName = q.billToName ?: "Customer"
                        val custMobile = q.billToMobile ?: q.billToPhone ?: ""
                        val subTot = q.subtotal ?: 0.0
                        val taxTot = q.taxAmount ?: 0.0
                        val grandTot = q.totalAmount ?: (subTot + taxTot)
                        val statusStr = q.status?.uppercase() ?: "PENDING"
                        val createdAtMillis = com.digitalchopda.app.util.DateTimeUtils.parseIsoDateToMillis(q.createdAt)
                        val acceptedAtMillis = q.acceptedAt?.let { com.digitalchopda.app.util.DateTimeUtils.parseIsoDateToMillis(it) }
                        val declinedAtMillis = q.declinedAt?.let { com.digitalchopda.app.util.DateTimeUtils.parseIsoDateToMillis(it) }

                        val existing = byServerId[q.id] ?: byNumber[quoteNumber]
                        if (existing != null) {
                            db.quotationDao().updateQuotation(
                                existing.copy(
                                    docType = resolvedDocType,
                                    proformaNumber = q.proformaNumber ?: existing.proformaNumber,
                                    customerName = custName,
                                    customerPhone = custMobile,
                                    subtotal = subTot,
                                    taxAmount = taxTot,
                                    grandTotal = grandTot,
                                    status = statusStr,
                                    acceptedAt = acceptedAtMillis ?: existing.acceptedAt,
                                    declinedAt = declinedAtMillis ?: existing.declinedAt,
                                    declinedReason = q.declinedReason ?: existing.declinedReason,
                                    serverQuotationId = q.id,
                                    syncStatus = "SYNCED"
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
                                    itemsSummary = "Quotation line items",
                                    subtotal = subTot,
                                    taxAmount = taxTot,
                                    grandTotal = grandTot,
                                    status = statusStr,
                                    acceptedAt = acceptedAtMillis,
                                    declinedAt = declinedAtMillis,
                                    declinedReason = q.declinedReason,
                                    serverQuotationId = q.id,
                                    syncStatus = "SYNCED",
                                    createdAt = createdAtMillis
                                )
                            )
                        }
                        syncedCount++
                    }

                    for (sq in localQuotations) {
                        if (sq.companyId == companyId && sq.serverQuotationId != null && sq.serverQuotationId !in remoteServerIds) {
                            db.quotationDao().deleteQuotation(sq.id)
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

                com.digitalchopda.app.core.network.SyncCoordinator.markSynced("quotations:$companyId")
                Result.success(syncedCount)
            } catch (e: Exception) {
                android.util.Log.e("QuotationRepository", "Error syncing quotations from server", e)
                Result.failure(e)
            }
        }
    }

    suspend fun convertQuotationToInvoice(quotationId: Long, companyId: Long): Result<InvoiceEntity> {
        val q = db.quotationDao().getQuotationById(quotationId)
            ?: return Result.failure(IllegalArgumentException("Quotation not found"))

        if (q.status.equals("CONVERTED", ignoreCase = true)) {
            return Result.failure(IllegalStateException("Quotation is already converted"))
        }

        val parsedQuoteItems = com.digitalchopda.app.core.document.DocumentItemParser.parseLineItems(
            itemsJson = q.itemsJson,
            itemsSummary = q.itemsSummary,
            defaultSubtotal = q.subtotal
        )
        val matchedCustForGst = db.customerDao().resolveCustomer(companyId, q.customerName, q.customerPhone)
        val activeComp = db.companyDao().getActiveCompany()
        val custStateCode = com.digitalchopda.app.core.network.GstUtils.resolveStateCode(
            gstin = matchedCustForGst?.gstin,
            stateName = matchedCustForGst?.state
        )
        val offlineInterState = custStateCode != null &&
            activeComp?.stateCode?.isNotBlank() == true &&
            custStateCode != activeComp.stateCode

        // Try online conversion first if connected
        if (apiService != null && q.serverQuotationId != null && q.serverQuotationId > 0) {
            try {
                val res = apiService.convertQuotationToInvoice(q.serverQuotationId)
                val orderDto = res.body()?.order
                if (res.isSuccessful && orderDto != null) {
                    db.quotationDao().updateStatus(quotationId, "CONVERTED")
                    val invNumber = orderDto.invoiceNumber ?: "INV-${orderDto.id}"
                    val itemsSummary = if (!orderDto.items.isNullOrEmpty()) {
                        orderDto.items.joinToString(", ") {
                            "${it.productName} ×${com.digitalchopda.app.domain.model.formatQuantity(it.quantity)}"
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
                        idempotencyKey = java.util.UUID.randomUUID().toString(),
                        fulfillmentStatus = orderDto.fulfillmentStatus ?: "not_ready",
                        serverOrderId = orderDto.id,
                        createdAt = System.currentTimeMillis()
                    )
                    val invId = db.withTransaction {
                        val id = db.invoiceDao().insertInvoice(invoiceEntity)
                        val customer = db.customerDao().resolveCustomer(companyId, q.customerName, q.customerPhone)
                        if (customer != null && invoiceEntity.balanceDue > 0) {
                            db.customerDao().updateBalance(customer.id, invoiceEntity.balanceDue)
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
                    return Result.success(invoiceEntity.copy(id = invId))
                }
            } catch (e: Exception) {
                android.util.Log.w("QuotationRepo", "Online conversion failed, falling back to local: ${e.message}")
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
                "INV-${System.currentTimeMillis() % 100000}"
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
                idempotencyKey = java.util.UUID.randomUUID().toString(),
                clientReferenceId = java.util.UUID.randomUUID().toString(),
                createdAt = System.currentTimeMillis()
            )
            val invId = db.withTransaction {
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
                    val errMsg = try {
                        org.json.JSONObject(res.errorBody()?.string() ?: "").optString("error", "")
                    } catch (_: Exception) { "" }.ifBlank { "Cannot delete quotation (HTTP ${res.code()})" }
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
                clientReferenceId = java.util.UUID.randomUUID().toString(),
                syncStatus = "PENDING_SYNC",
                createdAt = System.currentTimeMillis()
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
    val apiService: DigitalChopdaApiService? = null
) {
    fun getCreditNotesForCompany(companyId: Long): Flow<List<CreditNoteEntity>> {
        return db.creditNoteDao().getCreditNotesForCompany(companyId)
    }

    fun getCreditNotesForCustomer(companyId: Long, phone: String, name: String): Flow<List<CreditNoteEntity>> {
        return db.creditNoteDao().getCreditNotesForCustomer(companyId, phone, name)
    }

    suspend fun getCreditNoteById(id: Long): CreditNoteEntity? {
        return db.creditNoteDao().getCreditNoteById(id)
    }

    suspend fun getNextCreditNoteNumber(companyId: Long): String {
        val count = db.creditNoteDao().getCreditNoteCount(companyId)
        return "CN-${(count + 1).toString().padStart(4, '0')}"
    }

    suspend fun createCreditNote(creditNote: CreditNoteEntity): Long {
        return db.withTransaction {
            val id = db.creditNoteDao().insertCreditNote(creditNote)
            val customer = db.customerDao().resolveCustomer(creditNote.companyId, creditNote.customerName, creditNote.customerPhone)
            if (customer != null) {
                db.customerDao().updateBalance(customer.id, -creditNote.totalAmount)
            }
            if (creditNote.itemsJson.isNotBlank()) {
                val parsedItems = com.digitalchopda.app.core.document.DocumentItemParser.parseLineItems(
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

    suspend fun fetchCreditNoteImpact(localCreditNoteId: Long): Result<com.digitalchopda.app.core.network.ApiCreditNoteImpactResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val api = apiService ?: return@withContext Result.failure(IllegalStateException("Network unavailable"))
                val cn = db.creditNoteDao().getCreditNoteById(localCreditNoteId)
                val serverCnId = cn?.serverCreditNoteId ?: localCreditNoteId
                val res = api.getCreditNoteImpact(serverCnId)
                if (res.isSuccessful && res.body() != null) {
                    Result.success(res.body()!!)
                } else {
                    Result.failure(Exception("Failed to inspect credit note impact (${res.code()})"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun unlinkCreditNote(id: Long): Result<Boolean> {
        val cn = db.creditNoteDao().getCreditNoteById(id)
            ?: db.creditNoteDao().getCreditNoteByServerId(id)
        val serverCnId = cn?.serverCreditNoteId ?: id
        if (apiService != null && serverCnId > 0L) {
            try {
                val res = apiService.unlinkCreditNote(serverCnId)
                if (!res.isSuccessful) {
                    val errMsg = try {
                        org.json.JSONObject(res.errorBody()?.string() ?: "").optString("error", "")
                    } catch (_: Exception) { "" }.ifBlank { "Server returned ${res.code()}" }
                    return Result.failure(Exception(errMsg))
                }
            } catch (e: Exception) {
                return Result.failure(e)
            }
        } else if (cn == null) {
            return Result.failure(IllegalArgumentException("Credit note not found"))
        }
        if (cn != null) {
            db.creditNoteDao().updateIsApplied(cn.id, false)
        }
        return Result.success(true)
    }

    suspend fun voidCreditNote(id: Long, paymentAction: String = "keep_advance") {
        val cn = db.creditNoteDao().getCreditNoteById(id)
            ?: db.creditNoteDao().getCreditNoteByServerId(id)
        if (cn != null && cn.status != "VOIDED") {
            if (cn.serverCreditNoteId != null && apiService != null) {
                val res = apiService.voidCreditNote(cn.serverCreditNoteId, paymentAction)
                if (!res.isSuccessful) {
                    val errMsg = try {
                        org.json.JSONObject(res.errorBody()?.string() ?: "").optString("error", "")
                    } catch (_: Exception) { "" }.ifBlank { "Cannot void credit note (HTTP ${res.code()})" }
                    throw IllegalStateException(errMsg)
                }
            }
            db.withTransaction {
                db.creditNoteDao().voidCreditNote(cn.id)
                val customer = db.customerDao().resolveCustomer(cn.companyId, cn.customerName, cn.customerPhone)
                if (customer != null) {
                    db.customerDao().updateBalance(customer.id, cn.totalAmount)
                }
                if (cn.itemsJson.isNotBlank()) {
                    val parsedItems = com.digitalchopda.app.core.document.DocumentItemParser.parseLineItems(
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
        context: Context,
        creditNoteId: Long,
        filename: String,
        forceRefresh: Boolean = true,
        template: String? = null
    ): File? {
        val api = apiService ?: return null
        return com.digitalchopda.app.core.document.PdfCacheUtils.downloadAndCachePdf(
            context = context,
            subDir = "credit_notes",
            filename = filename,
            forceRefresh = forceRefresh
        ) { api.getCreditNotePdf(creditNoteId, template) }
    }

    suspend fun syncPendingCreditNotes(): Int {
        val api = apiService ?: return 0
        val pending = db.creditNoteDao().getPendingSyncCreditNotes()
        var synced = 0
        for (cn in pending) {
            try {
                val contact = db.customerDao().resolveCustomer(cn.companyId, cn.customerName, cn.customerPhone)
                val contactId = contact?.serverContactId ?: contact?.id ?: 1L
                val lineItems = com.digitalchopda.app.core.document.DocumentItemParser.parseLineItems(
                    itemsJson = cn.itemsJson,
                    itemsSummary = cn.itemsSummary,
                    defaultSubtotal = cn.subtotal
                )
                val itemsReq = if (lineItems.isNotEmpty()) {
                    lineItems.map {
                        com.digitalchopda.app.core.network.ApiCreditNoteItemDto(
                            productName = it.title.ifBlank { "Item" },
                            quantity = it.quantity.toDouble(),
                            unitPrice = it.baseUnitPrice,
                            gstRate = it.gstRatePercent
                        )
                    }
                } else {
                    listOf(
                        com.digitalchopda.app.core.network.ApiCreditNoteItemDto(
                            productName = cn.itemsSummary.ifBlank { "Returned Goods" },
                            quantity = 1.0,
                            unitPrice = cn.subtotal,
                            gstRate = 0.0
                        )
                    )
                }

                val resolvedOrderId = cn.orderId?.let { localOrdId ->
                    db.invoiceDao().getInvoiceById(localOrdId)?.serverOrderId
                }

                val req = com.digitalchopda.app.core.network.ApiCreateCreditNoteRequest(
                    contactId = contactId,
                    orderId = resolvedOrderId,
                    creditNoteNumber = cn.creditNoteNumber,
                    reason = cn.reason,
                    notes = cn.notes.ifBlank { null },
                    items = itemsReq,
                    clientReferenceId = cn.clientReferenceId
                )
                val res = api.createCreditNote(req)
                if (res.isSuccessful && res.body() != null) {
                    val serverId = res.body()!!.id
                    db.creditNoteDao().markSynced(cn.id, serverId)
                    synced++
                }
            } catch (e: Exception) {
                android.util.Log.e("CreditNoteRepo", "Failed to sync credit note ${cn.creditNoteNumber}", e)
            }
        }
        return synced
    }

    suspend fun syncCreditNotesWithServer(companyId: Long, serverCreditNotes: List<com.digitalchopda.app.core.network.ApiCreditNoteDto>? = null): Result<Int> {
        val api = apiService ?: return Result.success(0)
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            try {
                try {
                    syncPendingCreditNotes()
                } catch (e: Exception) {
                    android.util.Log.w("CreditNoteRepo", "Outbox flush before credit notes fetch had errors", e)
                }

                val remoteList: List<com.digitalchopda.app.core.network.ApiCreditNoteDto> = if (serverCreditNotes != null) {
                    serverCreditNotes
                } else {
                    val res = api.getCreditNotes()
                    if (!res.isSuccessful || res.body() == null) {
                        return@withContext Result.failure(Exception("Failed to fetch credit notes: ${res.code()}"))
                    }
                    res.body()!!
                }
                var syncedCount = 0
                db.withTransaction {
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
                        val createdAtMillis = com.digitalchopda.app.util.DateTimeUtils.parseIsoDateToMillis(cn.createdAt)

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
                            reason = cn.reason ?: "Return",
                            notes = cn.notes ?: "",
                            subtotal = subtotal,
                            taxAmount = taxAmount,
                            totalAmount = totalAmount,
                            status = status,
                            isApplied = cn.isApplied ?: true,
                            syncStatus = "SYNCED",
                            serverCreditNoteId = cn.id,
                            createdAt = createdAtMillis
                        )

                        if (existing != null) {
                            db.creditNoteDao().updateCreditNote(entity)
                        } else {
                            db.creditNoteDao().insertCreditNote(entity)
                        }
                        syncedCount++
                    }

                    for (scn in localCreditNotes) {
                        if (scn.companyId == companyId && scn.serverCreditNoteId != null && scn.serverCreditNoteId !in remoteServerIds) {
                            db.creditNoteDao().deleteCreditNote(scn.id)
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

                com.digitalchopda.app.core.network.SyncCoordinator.markSynced("creditNotes:$companyId")
                Result.success(syncedCount)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}

class ProductRepository(
    private val db: ChopdaDatabase,
    private val apiService: DigitalChopdaApiService? = null
) {
    fun getProducts(companyId: Long): Flow<List<Product>> {
        return db.productDao().getProductsForCompany(companyId).map { list ->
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

    suspend fun getProductById(id: Long): Product? {
        return db.productDao().getProductById(id)?.toDomain()
    }

    fun observeProductById(id: Long): Flow<Product?> {
        return db.productDao().observeProductById(id).map { it?.toDomain() }
    }

    fun getProductCustomerPurchases(companyId: Long, productName: String): Flow<List<com.digitalchopda.app.domain.model.ProductCustomerPurchase>> {
        return db.invoiceDao().getInvoicesForCompany(companyId).map { invoices ->
            val purchases = mutableListOf<com.digitalchopda.app.domain.model.ProductCustomerPurchase>()
            val normTargetName = productName.trim().lowercase()
            for (inv in invoices) {
                val parsedItems = com.digitalchopda.app.core.document.DocumentItemParser.parseLineItems(
                    itemsJson = inv.itemsJson,
                    itemsSummary = inv.itemsSummary,
                    defaultSubtotal = inv.subtotal
                )
                for (item in parsedItems) {
                    val itemTitleNorm = item.title.trim().lowercase()
                    if (itemTitleNorm == normTargetName || itemTitleNorm.contains(normTargetName) || normTargetName.contains(itemTitleNorm)) {
                        purchases.add(
                            com.digitalchopda.app.domain.model.ProductCustomerPurchase(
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

    fun getProductSupplierReceipts(companyId: Long, productName: String): Flow<List<com.digitalchopda.app.domain.model.ProductSupplierReceipt>> {
        return db.purchaseDao().getPurchasesForCompany(companyId).map { purchases ->
            val receipts = mutableListOf<com.digitalchopda.app.domain.model.ProductSupplierReceipt>()
            val normTargetName = productName.trim().lowercase()
            for (p in purchases) {
                val items = db.purchaseDao().getPurchaseItems(p.id)
                for (item in items) {
                    val itemNorm = item.productName.trim().lowercase()
                    if (itemNorm == normTargetName || itemNorm.contains(normTargetName) || normTargetName.contains(itemNorm)) {
                        val supplier = db.supplierDao().getSupplierById(p.supplierId)
                        receipts.add(
                            com.digitalchopda.app.domain.model.ProductSupplierReceipt(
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
        for (prod in pending) {
            if (prod.serverProductId != null && prod.serverProductId > 0L) {
                db.productDao().markProductSynced(prod.id, prod.serverProductId, "SYNCED")
                continue
            }
            try {
                val req = com.digitalchopda.app.core.network.ApiCreateProductRequest(
                    name = prod.name.trim(),
                    defaultPrice = prod.defaultPrice,
                    hsnCode = prod.hsnCode?.trim()?.ifBlank { null },
                    gstRate = prod.gstRate,
                    barcode = prod.barcode,
                    sku = prod.sku,
                    isTaxInclusive = prod.isTaxIncluded,
                    stockQuantity = prod.stockQuantity,
                    minStockAlert = prod.minStockAlert,
                    purchasePrice = prod.purchasePrice,
                    primaryImageUrl = prod.primaryImageUrl,
                    wholesalePrice = prod.wholesalePrice,
                    wholesaleQuantity = if (prod.wholesaleQuantity > 0) prod.wholesaleQuantity else null,
                    batchNumber = prod.batchNumber,
                    expiryDate = prod.expiryDate,
                    showInOnlineStore = prod.showInOnlineStore,
                    onlinePrice = prod.onlinePrice
                )
                val res = api.createProduct(req)
                if (res.isSuccessful && res.body() != null) {
                    db.productDao().markProductSynced(prod.id, res.body()!!.id, "SYNCED")
                    syncedCount++
                }
            } catch (e: Exception) {
                android.util.Log.w("ProductRepo", "Pending product push failed for ${prod.name}: ${e.message}")
            }
        }
        return syncedCount
    }

    suspend fun syncProductsWithServer(companyId: Long, serverProducts: List<com.digitalchopda.app.core.network.ApiProductDto>? = null): Result<Int> {
        val api = apiService ?: return Result.failure(IllegalStateException("No network client"))
        return try {
            try { syncPendingProducts(companyId) } catch (_: Exception) {}

            val remoteList: List<com.digitalchopda.app.core.network.ApiProductDto> = if (serverProducts != null) {
                serverProducts
            } else {
                val res = api.getProducts()
                if (res.isSuccessful && res.body() != null) {
                    res.body()!!
                } else {
                    return Result.failure(Exception("Failed to fetch products: ${res.code()}"))
                }
            }

            db.withTransaction {
                val currentProducts = db.productDao().getAllProductsSync(companyId)
                val byServerId = currentProducts.filter { it.serverProductId != null }.associateBy { it.serverProductId!! }
                val byName = currentProducts.associateBy { it.name }
                val byLowerName = currentProducts.associateBy { it.name.trim().lowercase() }
                val remoteProductIds = HashSet<Long>(remoteList.size)

                for (p in remoteList) {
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
                        createdAt = existing?.createdAt ?: System.currentTimeMillis()
                    )
                    db.productDao().upsertProduct(entity)
                }

                for (sp in currentProducts) {
                    if (sp.companyId == companyId && (
                            (sp.serverProductId != null && sp.serverProductId !in remoteProductIds && sp.syncStatus == "SYNCED") ||
                            (sp.serverProductId == null && sp.syncStatus == "SYNCED")
                        )
                    ) {
                        db.productDao().deleteProduct(sp.id)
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

            com.digitalchopda.app.core.network.SyncCoordinator.markSynced("products:$companyId")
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
            syncStatus = "PENDING_SYNC"
        )
        return try {
            val id = db.productDao().insertProduct(entity)
            if (apiService != null) {
                try {
                    val req = com.digitalchopda.app.core.network.ApiCreateProductRequest(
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
                        categoryId = entity.categoryId
                    )
                    val remoteRes = apiService.createProduct(req)
                    if (remoteRes.isSuccessful && remoteRes.body() != null) {
                        val remote = remoteRes.body()!!
                        db.productDao().updateProduct(entity.copy(id = id, serverProductId = remote.id, syncStatus = "SYNCED"))
                    }
                } catch (e: Exception) {
                    android.util.Log.e("ProductRepo", "Failed to sync created product to server: ${e.message}")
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
            wholesalePrice = product.wholesalePrice ?: existingEntity?.wholesalePrice,
            wholesaleQuantity = product.wholesaleQuantity,
            batchNumber = product.batchNumber ?: existingEntity?.batchNumber,
            expiryDate = product.expiryDate ?: existingEntity?.expiryDate,
            showInOnlineStore = product.showInOnlineStore,
            isTaxIncluded = product.isTaxIncluded,
            onlinePrice = product.onlinePrice ?: existingEntity?.onlinePrice,
            categoryId = product.categoryId ?: existingEntity?.categoryId,
            categoryName = product.categoryName ?: existingEntity?.categoryName,
            version = (existingEntity?.version ?: 1) + 1,
            serverProductId = existingEntity?.serverProductId,
            createdAt = product.createdAt
        )
        return try {
            db.productDao().updateProduct(entity)
            if (apiService != null && existingEntity?.serverProductId != null) {
                try {
                    val req = com.digitalchopda.app.core.network.ApiCreateProductRequest(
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
                        primaryImageUrl = entity.primaryImageUrl,
                        wholesalePrice = entity.wholesalePrice,
                        wholesaleQuantity = if (entity.wholesaleQuantity > 0) entity.wholesaleQuantity else null,
                        batchNumber = entity.batchNumber,
                        expiryDate = entity.expiryDate,
                        showInOnlineStore = entity.showInOnlineStore,
                        onlinePrice = entity.onlinePrice,
                        unit = entity.unit,
                        categoryId = entity.categoryId
                    )
                    val remoteRes = apiService.updateProduct(existingEntity.serverProductId, req)
                    if (remoteRes.isSuccessful) {
                        db.productDao().updateProduct(entity.copy(syncStatus = "SYNCED"))
                    }
                } catch (e: Exception) {
                    android.util.Log.e("ProductRepo", "Failed to update product on server: ${e.message}")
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
        notes: String? = null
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
                notes = notes
            )
            val adjId = db.stockAdjustmentDao().insertAdjustment(adjustmentEntity)

            if (apiService != null && product.serverProductId != null) {
                try {
                    val req = com.digitalchopda.app.core.network.ApiStockAdjustmentRequest(
                        productId = product.serverProductId,
                        adjustmentType = adjustmentType.lowercase(),
                        quantity = quantity,
                        reason = reason,
                        notes = notes
                    )
                    val res = apiService.adjustStock(req)
                    if (res.isSuccessful) {
                        db.stockAdjustmentDao().markAdjustmentSynced(adjId, "SYNCED")
                    }
                } catch (e: Exception) {
                    android.util.Log.w("ProductRepo", "Stock adjustment live sync deferred: ${e.message}")
                }
            }

            Result.success(adjustmentEntity.copy(id = adjId).toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun syncPendingStockAdjustments(): Int {
        val api = apiService ?: return 0
        return try {
            val pending = db.stockAdjustmentDao().getPendingSyncAdjustments()
            var count = 0
            for (adj in pending) {
                try {
                    val prod = db.productDao().getProductById(adj.productId)
                    if (prod == null || prod.serverProductId == null) {
                        // Orphaned local adjustment without server product - prune to clear outbox
                        db.stockAdjustmentDao().markAdjustmentSynced(adj.id, "SYNCED")
                        continue
                    }
                    val serverProdId = prod.serverProductId
                    val req = com.digitalchopda.app.core.network.ApiStockAdjustmentRequest(
                        productId = serverProdId,
                        adjustmentType = adj.adjustmentType,
                        quantity = adj.quantity,
                        reason = adj.reason,
                        notes = adj.notes
                    )
                    val res = api.adjustStock(req)
                    if (res.isSuccessful || res.code() == 404) {
                        db.stockAdjustmentDao().markAdjustmentSynced(adj.id, "SYNCED")
                        if (res.isSuccessful) count++
                    }
                } catch (e: Exception) {
                    android.util.Log.e("ProductRepo", "Failed to sync adjustment ${adj.id}: ${e.message}")
                }
            }
            count
        } catch (e: Exception) {
            0
        }
    }

    suspend fun fetchProductStockTimeline(localProductId: Long): Result<com.digitalchopda.app.core.network.ApiProductStockTimelineResponse> {
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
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

    suspend fun downloadCatalogPdf(cacheDir: java.io.File): Result<java.io.File> {
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            try {
                val api = apiService ?: return@withContext Result.failure(IllegalStateException("Network unavailable"))
                val res = api.downloadProductCatalogPdf()
                if (!res.isSuccessful || res.body() == null) {
                    return@withContext Result.failure(Exception("Failed to download catalog (${res.code()})"))
                }
                val outFile = java.io.File(cacheDir, "DigitalChopda_Catalog_${System.currentTimeMillis()}.pdf")
                res.body()!!.byteStream().use { input ->
                    outFile.outputStream().use { output -> input.copyTo(output) }
                }
                Result.success(outFile)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun fetchCategories(): Result<List<com.digitalchopda.app.core.network.ApiProductCategoryDto>> {
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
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

    suspend fun createCategory(name: String): Result<com.digitalchopda.app.core.network.ApiProductCategoryDto> {
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            try {
                val api = apiService ?: return@withContext Result.failure(IllegalStateException("Network unavailable"))
                val res = api.createProductCategory(com.digitalchopda.app.core.network.ApiCreateCategoryRequest(name = name.trim()))
                if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
                else Result.failure(Exception("Failed to create category (${res.code()})"))
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun fetchGodowns(): Result<List<com.digitalchopda.app.core.network.ApiGodownDto>> {
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            try {
                val api = apiService ?: return@withContext Result.failure(IllegalStateException("Network unavailable"))
                val res = api.getGodowns()
                if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
                else Result.failure(Exception("Failed to fetch godowns (${res.code()})"))
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun createGodown(name: String, city: String? = null, isDefault: Boolean = false): Result<com.digitalchopda.app.core.network.ApiGodownDto> {
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            try {
                val api = apiService ?: return@withContext Result.failure(IllegalStateException("Network unavailable"))
                val res = api.createGodown(com.digitalchopda.app.core.network.ApiCreateGodownRequest(name = name.trim(), city = city?.trim()?.ifBlank { null }, isDefault = isDefault))
                if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
                else Result.failure(Exception("Failed to create godown (${res.code()})"))
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun fetchGodownStock(godownId: Long): Result<List<com.digitalchopda.app.core.network.ApiGodownStockItemDto>> {
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            try {
                val api = apiService ?: return@withContext Result.failure(IllegalStateException("Network unavailable"))
                val res = api.getGodownStock(godownId)
                if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
                else Result.failure(Exception("Failed to fetch godown stock (${res.code()})"))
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
        notes: String? = null
    ): Result<Unit> {
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            try {
                val api = apiService ?: return@withContext Result.failure(IllegalStateException("Network unavailable"))
                val serverProdId = db.productDao().getProductById(productId)?.serverProductId ?: productId
                val res = api.transferGodownStock(
                    com.digitalchopda.app.core.network.ApiGodownTransferRequest(
                        sourceGodownId = sourceGodownId,
                        destinationGodownId = destinationGodownId,
                        notes = notes?.trim()?.ifBlank { null },
                        items = listOf(com.digitalchopda.app.core.network.ApiGodownTransferItemRequest(serverProdId, quantity))
                    )
                )
                if (res.isSuccessful) Result.success(Unit)
                else {
                    val errText = res.errorBody()?.string().orEmpty()
                    val msg = Regex("\"error\"\\s*:\\s*\"([^\"]+)\"").find(errText)?.groupValues?.getOrNull(1)
                        ?: "Transfer failed (${res.code()})"
                    Result.failure(Exception(msg))
                }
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
                    val errText = res.errorBody()?.string().orEmpty()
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
                    gstRate = p.gstRate ?: 0.0,
                    unit = "PCS",
                    stockQuantity = p.stockQuantity,
                    minStockAlert = p.minStockAlert ?: 5.0,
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
                    onlinePrice = p.onlinePrice ?: 0.0
                )
                val insertedId = db.productDao().insertProduct(entity)
                Result.success(entity.copy(id = insertedId).toDomain())
            } else {
                val errBody = res.errorBody()?.string()
                val err = try {
                    org.json.JSONObject(errBody ?: "{}").optString("error", "Product not found for barcode '$code'")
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

class AuthRepository(
    private val tokenStorage: TokenStorage,
    private val apiService: DigitalChopdaApiService? = null,
    private val db: ChopdaDatabase? = null,
    private val billingRepository: BillingRepository? = null,
    private val quotationRepository: QuotationRepository? = null,
    private val customerRepository: CustomerRepository? = null,
    private val productRepository: ProductRepository? = null,
    private val purchaseRepository: PurchaseRepository? = null,
    private val creditNoteRepository: CreditNoteRepository? = null,
    private val companyRepository: CompanyRepository? = null
) {
    suspend fun loginWithPassword(usernameOrMobile: String, pass: String?): Result<AuthResponse> {
        val api = apiService ?: return Result.failure(IllegalStateException("No network client configured for login"))
        try {
            val req = com.digitalchopda.app.core.network.ApiLoginRequest(
                username = usernameOrMobile.trim(),
                password = pass
            )
            val res = api.login(req)
            if (res.isSuccessful && res.body()?.token != null) {
                return processSuccessfulLogin(res.body()!!, usernameOrMobile.trim())
            } else {
                val parsedError = try {
                    val errorString = res.errorBody()?.string()
                    if (!errorString.isNullOrBlank()) {
                        org.json.JSONObject(errorString).optString("error", "")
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
            val res = api.verifyOtp(com.digitalchopda.app.core.network.ApiVerifyOtpRequest(phone = mobile.trim(), otp = otp.trim()))
            if (res.isSuccessful && res.body()?.token != null) {
                processSuccessfulLogin(res.body()!!, mobile.trim())
            } else {
                val parsedError = try {
                    val errorString = res.errorBody()?.string()
                    if (!errorString.isNullOrBlank()) {
                        org.json.JSONObject(errorString).optString("error", "")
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

    suspend fun sendPhoneOtp(mobile: String): Result<com.digitalchopda.app.core.network.ApiSendOtpResponse> {
        val api = apiService ?: return Result.failure(IllegalStateException("No network client configured"))
        return try {
            val res = api.sendOtp(com.digitalchopda.app.core.network.ApiSendOtpRequest(phone = mobile.trim()))
            if (res.isSuccessful && res.body() != null) {
                Result.success(res.body()!!)
            } else {
                val parsedError = try {
                    val s = res.errorBody()?.string()
                    if (!s.isNullOrBlank()) org.json.JSONObject(s).optString("error", "") else ""
                } catch (_: Exception) { "" }.ifBlank { "Failed to send SMS OTP (Code ${res.code()})" }
                Result.failure(IllegalArgumentException(parsedError))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun hydrateSessionFromServer(): Result<Boolean> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline"))
        return try {
            val res = api.getMe()
            if (res.isSuccessful && res.body() != null) {
                val body = res.body()!!
                body.user?.role?.takeIf { it.isNotBlank() }?.let { role ->
                    tokenStorage.updateUserRole(role)
                }
                val activeBizId = body.businesses?.firstOrNull()?.id ?: tokenStorage.getActiveCompanyId()
                if (activeBizId > 0L) {
                    tokenStorage.setActiveCompanyId(activeBizId)
                }
                Result.success(true)
            } else {
                Result.failure(IllegalStateException("Session check returned ${res.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun sendEmailOtp(email: String, purpose: String = "register", phone: String? = null): Result<com.digitalchopda.app.core.network.ApiSendEmailOtpResponse> {
        val api = apiService ?: return Result.failure(IllegalStateException("No network client configured"))
        return try {
            val req = com.digitalchopda.app.core.network.ApiSendEmailOtpRequest(
                email = email.trim().lowercase(),
                purpose = purpose,
                phone = phone?.trim()?.ifBlank { null }
            )
            val res = api.sendEmailOtp(req)
            if (res.isSuccessful && res.body() != null) {
                Result.success(res.body()!!)
            } else {
                val errorString = try {
                    val s = res.errorBody()?.string()
                    if (!s.isNullOrBlank()) org.json.JSONObject(s).optString("error", "") else ""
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
            val req = com.digitalchopda.app.core.network.ApiVerifyEmailOtpRequest(
                email = email.trim().lowercase(),
                otp = otp.trim()
            )
            val res = api.verifyEmailOtp(req)
            if (res.isSuccessful && res.body()?.token != null) {
                processSuccessfulLogin(res.body()!!, email.trim())
            } else {
                val errorString = try {
                    val s = res.errorBody()?.string()
                    if (!s.isNullOrBlank()) org.json.JSONObject(s).optString("error", "") else ""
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
            val req = com.digitalchopda.app.core.network.ApiRegisterRequest(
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
                    val s = res.errorBody()?.string()
                    if (!s.isNullOrBlank()) org.json.JSONObject(s).optString("error", "") else ""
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
            val req = com.digitalchopda.app.core.network.ApiResetPasswordRequest(
                email = email.trim().lowercase(),
                otp = otp.trim(),
                newPassword = newPass.trim()
            )
            val res = api.resetPassword(req)
            if (res.isSuccessful) {
                Result.success(Unit)
            } else {
                val errorString = try {
                    val s = res.errorBody()?.string()
                    if (!s.isNullOrBlank()) org.json.JSONObject(s).optString("error", "") else ""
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
    suspend fun lookupPublicGstin(gstin: String): Result<com.digitalchopda.app.core.network.ApiGstinLookupResponse> {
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
                    val s = res.errorBody()?.string()
                    if (!s.isNullOrBlank()) org.json.JSONObject(s).optString("error", "") else ""
                } catch (_: Exception) { "" }.ifBlank { "Failed to lookup GSTIN details" }
                Result.failure(IllegalArgumentException(errorString))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun processSuccessfulLogin(body: com.digitalchopda.app.core.network.ApiLoginResponse, sessionIdentifier: String): Result<AuthResponse> {
        val token = body.token!!
        val refreshTok = body.refreshToken?.takeIf { it.isNotBlank() } ?: token
        val userId = body.user?.id?.toString() ?: "1"
        val prevUserId = tokenStorage.getUserId()
        if (db != null && prevUserId.isNotBlank() && prevUserId != userId) {
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                try {
                    db.clearAllTables()
                } catch (_: Exception) {}
                try {
                    com.digitalchopda.app.core.document.PdfCacheUtils.clearAllCachedPdfs(
                        com.digitalchopda.app.DigitalChopdaApplication.instance
                    )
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

        try {
            com.digitalchopda.app.core.network.RealtimeEventSubscriber.restartForCompany(
                com.digitalchopda.app.DigitalChopdaApplication.instance,
                activeBizId
            )
        } catch (_: Exception) {}

        try {
            com.digitalchopda.app.core.network.InstantNetworkSyncMonitor.triggerManualSync(
                com.digitalchopda.app.DigitalChopdaApplication.instance
            )
        } catch (_: Exception) {}

        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
            try {
                companyRepository?.syncCompaniesWithServer()
                billingRepository?.syncInvoicesWithServer(activeBizId)
                quotationRepository?.syncQuotationsWithServer(activeBizId)
                customerRepository?.syncContactsWithServer(activeBizId)
                productRepository?.syncProductsWithServer(activeBizId)
                purchaseRepository?.syncPurchasesWithServer(activeBizId)
                creditNoteRepository?.syncCreditNotesWithServer(activeBizId)
            } catch (e: Exception) {
                android.util.Log.e("AuthRepository", "Post-login sync failed", e)
            }
        }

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
                val req = com.digitalchopda.app.core.network.ApiCreateBusinessRequest(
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
            accessToken = "m_acc_off_${System.currentTimeMillis()}",
            refreshToken = "m_ref_off_${System.currentTimeMillis()}",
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
        com.digitalchopda.app.core.network.SyncCoordinator.reset()
        tokenStorage.clear()
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            try {
                db?.clearAllTables()
            } catch (e: Exception) {
                android.util.Log.e("AuthRepository", "Failed to clear database on logout", e)
            }
            try {
                com.digitalchopda.app.core.document.PdfCacheUtils.clearAllCachedPdfs(
                    com.digitalchopda.app.DigitalChopdaApplication.instance
                )
            } catch (_: Exception) {}
        }
    }

    suspend fun deleteAccount(
        password: String? = null,
        otp: String? = null,
        otpChannel: String? = null,
        confirmPhrase: String = "DELETE",
        confirmDeleteOwnedWorkspacesAndStaff: Boolean = false
    ): Result<com.digitalchopda.app.core.network.ApiDeleteAccountResponse> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect to internet to delete your account"))
        return try {
            val req = com.digitalchopda.app.core.network.ApiDeleteAccountRequest(
                password = password?.takeIf { it.isNotBlank() },
                otp = otp?.trim()?.takeIf { it.isNotBlank() },
                otpChannel = otpChannel?.trim()?.takeIf { it.isNotBlank() },
                confirmPhrase = confirmPhrase.trim(),
                confirmDeleteOwnedWorkspacesAndStaff = confirmDeleteOwnedWorkspacesAndStaff
            )
            val res = api.deleteAccount(req)
            if (res.isSuccessful && res.body() != null) {
                com.digitalchopda.app.core.network.SyncCoordinator.reset()
                tokenStorage.clear()
                try {
                    com.digitalchopda.app.DigitalChopdaApplication.instance
                        .getSharedPreferences("chopda_shared_kv", android.content.Context.MODE_PRIVATE)
                        .edit()
                        .clear()
                        .commit()
                } catch (_: Throwable) {}
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    try {
                        db?.clearAllTables()
                    } catch (e: Exception) {
                        android.util.Log.e("AuthRepository", "Failed to clear database on deleteAccount", e)
                    }
                    try {
                        com.digitalchopda.app.core.document.PdfCacheUtils.clearAllCachedPdfs(
                            com.digitalchopda.app.DigitalChopdaApplication.instance
                        )
                    } catch (_: Throwable) {}
                }
                Result.success(res.body()!!)
            } else {
                val errRaw = try { res.errorBody()?.string() } catch (_: Exception) { null }
                val json = errRaw?.let { raw ->
                    try { org.json.JSONObject(raw) } catch (_: Exception) { null }
                }
                val code = json?.optString("code", "")?.takeIf { it.isNotBlank() }
                val msg = json?.optString("error", "")?.takeIf { it.isNotBlank() }
                    ?: "Failed to delete account (Code ${res.code()})"
                if (res.code() == 409 && code == "STAFF_WORKSPACE_CONFIRMATION_REQUIRED") {
                    val staffCount = json.optInt("staffCount", 1)
                    Result.failure(
                        StaffWorkspaceConfirmationRequiredException(
                            staffCount = staffCount,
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
    invoiceTemplate = invoiceTemplate,
    quotationTemplate = quotationTemplate,
    creditNoteTemplate = creditNoteTemplate,
    showHsnOnInvoice = showHsnOnInvoice,
    showDescOnInvoice = showDescOnInvoice,
    showDiscountOnInvoice = showDiscountOnInvoice,
    showPreviousBalance = showPreviousBalance,
    showMobileOnInvoice = showMobileOnInvoice,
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
    createdAt = createdAt
)

fun com.digitalchopda.app.core.network.ApiBusinessDto.toCompanyEntity(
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
        invoiceTemplate = s?.invoiceTemplate?.takeIf { it.isNotBlank() } ?: existing?.invoiceTemplate ?: "spreadsheet",
        quotationTemplate = s?.quotationTemplate?.takeIf { it.isNotBlank() } ?: existing?.quotationTemplate ?: "",
        creditNoteTemplate = s?.creditNoteTemplate?.takeIf { it.isNotBlank() } ?: existing?.creditNoteTemplate ?: "",
        showHsnOnInvoice = s?.showHsnOnInvoice ?: existing?.showHsnOnInvoice ?: true,
        showDescOnInvoice = s?.showDescOnInvoice ?: existing?.showDescOnInvoice ?: true,
        showDiscountOnInvoice = s?.showDiscountOnInvoice ?: existing?.showDiscountOnInvoice ?: true,
        showPreviousBalance = s?.showPreviousBalance ?: existing?.showPreviousBalance ?: false,
        showMobileOnInvoice = s?.showMobileOnInvoice ?: existing?.showMobileOnInvoice ?: true,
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
        thermalLayout = s?.thermalLayout ?: existing?.thermalLayout ?: "compact"
    )
}

fun Company.toApiSettingsDto() = com.digitalchopda.app.core.network.ApiBusinessSettingsDto(
    autoRoundOff = autoRoundOff,
    invoiceTemplate = invoiceTemplate.ifBlank { "spreadsheet" },
    quotationTemplate = quotationTemplate.takeIf { it.isNotBlank() },
    creditNoteTemplate = creditNoteTemplate.takeIf { it.isNotBlank() },
    showHsnOnInvoice = showHsnOnInvoice,
    showDescOnInvoice = showDescOnInvoice,
    showDiscountOnInvoice = showDiscountOnInvoice,
    showPreviousBalance = showPreviousBalance,
    showMobileOnInvoice = showMobileOnInvoice,
    showUpiQrOnInvoice = showUpiQrOnInvoice,
    defaultDueDays = defaultDueDays,
    negativeStockPolicy = negativeStockPolicy,
    receiptPrefix = receiptPrefix,
    receiptNextNumber = receiptNextNumber.takeIf { it > 0L },
    invoiceNotes = invoiceNotes,
    printerPaper = printerPaper,
    thermalLayout = thermalLayout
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
    invoiceTemplate = invoiceTemplate,
    quotationTemplate = quotationTemplate,
    creditNoteTemplate = creditNoteTemplate,
    showHsnOnInvoice = showHsnOnInvoice,
    showDescOnInvoice = showDescOnInvoice,
    showDiscountOnInvoice = showDiscountOnInvoice,
    showPreviousBalance = showPreviousBalance,
    showMobileOnInvoice = showMobileOnInvoice,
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
    lastRenewedAt = lastRenewedAt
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
    createdAt = createdAt
)

fun PurchaseItemEntity.toDomain() = PurchaseItem(
    id = id,
    purchaseId = purchaseId,
    productName = productName,
    quantity = quantity,
    unitPrice = unitPrice,
    gstRate = gstRate,
    hsnCode = hsnCode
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
    paymentStatus = paymentStatus,
    paymentMethod = paymentMethod,
    notes = notes,
    purchaseDate = purchaseDate,
    items = items,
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

fun InvoiceEntity.toDomain(items: List<com.digitalchopda.app.domain.model.LineItem> = emptyList()) = Invoice(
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
    createdAt = createdAt
)

