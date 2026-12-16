package com.digitalchopda.shared.data.repository

import com.digitalchopda.shared.network.ChopdaApiService
import com.digitalchopda.shared.data.local.database.ChopdaDatabase
import com.digitalchopda.shared.data.local.entity.ProductEntity
import com.digitalchopda.shared.data.local.entity.PurchaseEntity
import com.digitalchopda.shared.data.local.entity.PurchaseItemEntity
import com.digitalchopda.shared.data.local.entity.PurchaseOrderEntity
import com.digitalchopda.shared.data.local.entity.PurchaseOrderItemEntity
import com.digitalchopda.shared.data.local.entity.DebitNoteEntity
import com.digitalchopda.shared.data.local.entity.DebitNoteItemEntity
import com.digitalchopda.shared.data.local.entity.PaymentEntity
import com.digitalchopda.shared.data.local.entity.StockAdjustmentEntity
import com.digitalchopda.shared.data.local.entity.SupplierEntity
import com.digitalchopda.shared.network.ApiPaymentOutRequest
import com.digitalchopda.shared.network.ApiPurchaseAllocationItemDto
import com.digitalchopda.shared.network.normalizeServerPaymentMode
import com.digitalchopda.shared.domain.model.Purchase
import com.digitalchopda.shared.domain.model.PurchaseItem
import com.digitalchopda.shared.BackgroundSyncTrigger
import com.digitalchopda.shared.PdfScratchStorage
import com.digitalchopda.shared.currentEpochMillis
import com.digitalchopda.shared.generateUuid
import com.digitalchopda.shared.network.extractApiError
import com.digitalchopda.shared.network.toJsonElementMap
import com.digitalchopda.shared.platformLog
import com.digitalchopda.shared.util.DateTimeUtils
import com.digitalchopda.shared.util.PhoneSanitizer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PurchaseRepository(
    private val db: ChopdaDatabase,
    val apiService: ChopdaApiService? = null,
    private val pdfStorage: PdfScratchStorage? = null
) {
    fun getPurchasesForCompany(companyId: Long): Flow<List<Purchase>> {
        return db.purchaseDao().getPurchasesForCompany(companyId).map { list ->
            list.map { it.toDomain() }
        }
    }

    fun getPurchasesForSupplier(companyId: Long, supplierId: Long): Flow<List<Purchase>> {
        return db.purchaseDao().getPurchasesForSupplier(companyId, supplierId).map { list ->
            list.map { it.toDomain() }
        }
    }

    suspend fun getPurchaseById(id: Long): Purchase? {
        val entity = db.purchaseDao().getPurchaseById(id) ?: return null
        val items = db.purchaseDao().getPurchaseItems(id).map { it.toDomain() }
        return entity.toDomain(items)
    }

    suspend fun getServerPurchaseId(localOrServerId: Long): Long {
        return db.purchaseDao().getPurchaseById(localOrServerId)?.serverPurchaseId ?: localOrServerId
    }

    suspend fun getNextPurchaseNumber(companyId: Long): String {
        val count = db.purchaseDao().getPurchaseCountSync(companyId)
        return "PUR-${(count + 1).toString().padStart(4, '0')}"
    }

    suspend fun recordPurchase(
        companyId: Long,
        supplierId: Long,
        supplierInvoiceNo: String,
        items: List<PurchaseItem>,
        paymentStatus: String = "unpaid",
        paymentMethod: String = "cash",
        notes: String = "",
        paidAmount: Double = 0.0,
        treasuryAccountId: Long? = null,
        godownId: Long? = null
    ): Result<Long> {
        if (items.isEmpty()) {
            return Result.failure(IllegalArgumentException("Purchase must contain at least one item"))
        }

        return try {
            val purchaseNumber = getNextPurchaseNumber(companyId)
            val subtotal = items.sumOf { it.subtotal }
            val taxAmount = items.sumOf { it.taxAmount }
            val grandTotal = subtotal + taxAmount
            val normalizedStatus = paymentStatus.trim().lowercase()
            val normalizedMethod = normalizeServerPaymentMode(paymentMethod)
            val effectivePaid = when (normalizedStatus) {
                "paid" -> grandTotal
                "partially_paid", "partial" -> paidAmount.coerceIn(0.0, grandTotal)
                else -> 0.0
            }
            val unpaidDelta = (grandTotal - effectivePaid).coerceAtLeast(0.0)

            val purchaseEntity = PurchaseEntity(
                companyId = companyId,
                supplierId = supplierId,
                purchaseNumber = purchaseNumber,
                vendorBillNumber = supplierInvoiceNo,
                supplierInvoiceNo = supplierInvoiceNo,
                subtotal = subtotal,
                taxAmount = taxAmount,
                grandTotal = grandTotal,
                paidAmount = effectivePaid,
                paymentStatus = normalizedStatus,
                paymentMethod = normalizedMethod,
                notes = notes,
                godownId = godownId,
                syncStatus = "PENDING_SYNC",
                clientReferenceId = generateUuid(),
                purchaseDate = currentEpochMillis()
            )

            val purchaseId = db.runInWriteTransaction {
                val pId = db.purchaseDao().insertPurchase(purchaseEntity)

                val itemEntities = items.map { item ->
                    PurchaseItemEntity(
                        purchaseId = pId,
                        productName = item.productName.trim(),
                        quantity = item.quantity,
                        unitPrice = item.unitPrice,
                        gstRate = item.gstRate,
                        hsnCode = item.hsnCode?.trim()?.ifBlank { null },
                        totalAmount = item.totalAmount
                    )
                }
                db.purchaseDao().insertPurchaseItems(itemEntities)

                // Auto-increment stock in catalog or create new product
                for (item in items) {
                    val productName = item.productName.trim()
                    val existingProduct = db.productDao().getProductByName(companyId, productName)
                    if (existingProduct != null) {
                        val prevStock = existingProduct.stockQuantity
                        val newStock = prevStock + item.quantity
                        db.productDao().updateProduct(
                            existingProduct.copy(
                                stockQuantity = newStock,
                                purchasePrice = item.unitPrice,
                                version = existingProduct.version + 1
                            )
                        )
                        // Log stock adjustment audit
                        db.stockAdjustmentDao().insertAdjustment(
                            StockAdjustmentEntity(
                                companyId = companyId,
                                productId = existingProduct.id,
                                adjustmentType = "add",
                                quantity = item.quantity,
                                previousStock = prevStock,
                                newStock = newStock,
                                reason = "Supplier Purchase ($purchaseNumber)",
                                notes = "Vendor Bill: $supplierInvoiceNo"
                            )
                        )
                    } else {
                        // Create product in catalog
                        val newProdId = db.productDao().insertProduct(
                            ProductEntity(
                                companyId = companyId,
                                name = productName,
                                defaultPrice = item.unitPrice * 1.2, // standard default price
                                hsnCode = item.hsnCode?.trim()?.ifBlank { null },
                                gstRate = item.gstRate,
                                unit = "PCS",
                                stockQuantity = item.quantity,
                                minStockAlert = 5.0,
                                purchasePrice = item.unitPrice,
                                version = 1
                            )
                        )
                        db.stockAdjustmentDao().insertAdjustment(
                            StockAdjustmentEntity(
                                companyId = companyId,
                                productId = newProdId,
                                adjustmentType = "add",
                                quantity = item.quantity,
                                previousStock = 0.0,
                                newStock = item.quantity,
                                reason = "Supplier Purchase ($purchaseNumber)",
                                notes = "Initial stock from bill: $supplierInvoiceNo"
                            )
                        )
                    }
                }

                // Update supplier balance for the unpaid portion of the bill
                if (unpaidDelta > 0.001) {
                    val cust = db.customerDao().getCustomerById(supplierId)
                    if (cust != null) {
                        db.customerDao().updateBalance(supplierId, -unpaidDelta)
                    } else {
                        db.supplierDao().updateBalance(supplierId, unpaidDelta)
                    }
                }
                pId
            }

            // Attempt live push to server
            if (apiService != null) {
                try {
                    val serverContactId = resolveServerContactId(companyId, supplierId)
                    if (serverContactId == null || serverContactId <= 0L) {
                        platformLog("w", "PurchaseRepo", "Deferring purchase push until supplier $supplierId syncs")
                        return Result.success(purchaseId)
                    }
                    val req = com.digitalchopda.shared.network.ApiCreatePurchaseRequest(
                        contactId = serverContactId,
                        purchaseNumber = purchaseNumber,
                        supplierInvoiceNo = supplierInvoiceNo,
                        paymentStatus = normalizedStatus,
                        paymentMethod = normalizedMethod,
                        paidAmount = effectivePaid,
                        treasuryAccountId = treasuryAccountId,
                        items = items.map {
                            com.digitalchopda.shared.network.ApiPurchaseItemRequest(
                                productName = it.productName.trim(),
                                quantity = it.quantity,
                                unitPrice = it.unitPrice,
                                gstRate = it.gstRate,
                                hsnCode = it.hsnCode?.trim()?.ifBlank { null }
                            )
                        },
                        notes = notes,
                        godownId = godownId,
                        clientReferenceId = purchaseEntity.clientReferenceId
                    )
                    val res = apiService.createPurchase(req)
                    if (res.isSuccessful && res.body() != null) {
                        val serverPurchase = res.body()!!
                        db.purchaseDao().markPurchaseSynced(purchaseId, serverPurchase.id, "SYNCED")
                    }
                } catch (e: Exception) {
                    platformLog("w", "PurchaseRepo", "Live purchase dispatch deferred to background sync: ${e.message}")
                }
            }

            Result.success(purchaseId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun resolveServerContactId(companyId: Long, supplierId: Long): Long? {
        val supp = db.supplierDao().getSupplierById(supplierId)
        if (supp != null) {
            val matchingCust = db.customerDao().resolveCustomer(companyId, supp.name, supp.phone)
            if (matchingCust?.serverContactId != null) return matchingCust.serverContactId

            if (apiService != null) {
                try {
                    val contactRes = apiService.createContact(
                        com.digitalchopda.shared.network.ApiCreateContactRequest(
                            name = supp.name,
                            phone = supp.phone,
                            partyType = "supplier",
                            partyTag = "Supplier",
                            gstin = supp.gstin.ifBlank { null }
                        )
                    )
                    if (contactRes.isSuccessful && contactRes.body() != null) {
                        val serverContact = contactRes.body()!!
                        return serverContact.id
                    }
                } catch (_: Exception) {}
            }
        }

        val cust = db.customerDao().getCustomerById(supplierId)
        if (cust?.serverContactId != null) return cust.serverContactId
        if (cust != null && apiService != null) {
            try {
                val contactRes = apiService.createContact(
                    com.digitalchopda.shared.network.ApiCreateContactRequest(
                        name = cust.name,
                        phone = cust.phone,
                        partyType = "supplier",
                        partyTag = "Supplier",
                        gstin = cust.gstin.ifBlank { null },
                        pan = cust.pan.ifBlank { null },
                        billingAddress = cust.address.ifBlank { null },
                        city = cust.city.ifBlank { null },
                        state = cust.state.ifBlank { null },
                        pincode = cust.pincode.ifBlank { null },
                        shippingName = cust.shippingName.ifBlank { null },
                        shippingPhone = cust.shippingPhone.ifBlank { null },
                        shippingAddress = cust.shippingAddress.ifBlank { null },
                        shippingCity = cust.shippingCity.ifBlank { null },
                        shippingState = cust.shippingState.ifBlank { null },
                        shippingPincode = cust.shippingPincode.ifBlank { null },
                        email = cust.email.ifBlank { null },
                        creditPeriodDays = cust.creditPeriodDays,
                        overdueInterestRate = cust.overdueInterestRate,
                        clientReferenceId = cust.clientReferenceId.ifBlank { null }
                    )
                )
                if (contactRes.isSuccessful && contactRes.body() != null) {
                    val serverContact = contactRes.body()!!
                    db.customerDao().updateServerContactId(
                        id = cust.id,
                        serverContactId = serverContact.id,
                        outstanding = serverContact.outstanding ?: serverContact.balance ?: cust.balance
                    )
                    return serverContact.id
                }
            } catch (_: Exception) {}
        }
        return null
    }

    suspend fun syncPendingPurchases(): Int {
        val api = apiService ?: return 0
        return try {
            val pending = db.purchaseDao().getPendingSyncPurchases()
            var count = 0
            for (p in pending) {
                try {
                    val items = db.purchaseDao().getPurchaseItems(p.id)
                    val serverContactId = resolveServerContactId(p.companyId, p.supplierId)
                    if (serverContactId == null || serverContactId <= 0L) {
                        platformLog("w", "PurchaseRepo", "Deferring sync for purchase ${p.purchaseNumber}: unresolved supplier contact ID")
                        continue
                    }
                    val finalItems = if (items.isEmpty()) {
                        listOf(
                            com.digitalchopda.shared.network.ApiPurchaseItemRequest(
                                productName = "General Inward Item",
                                quantity = 1.0,
                                unitPrice = p.grandTotal,
                                gstRate = 0.0,
                                hsnCode = null
                            )
                        )
                    } else {
                        items.map {
                            com.digitalchopda.shared.network.ApiPurchaseItemRequest(
                                productName = it.productName,
                                quantity = it.quantity,
                                unitPrice = it.unitPrice,
                                gstRate = it.gstRate,
                                hsnCode = it.hsnCode
                            )
                        }
                    }
                    val offlinePaidAmount = when (p.paymentStatus.lowercase()) {
                        "paid" -> p.grandTotal
                        else -> 0.0
                    }
                    val req = com.digitalchopda.shared.network.ApiCreatePurchaseRequest(
                        contactId = serverContactId,
                        purchaseNumber = p.purchaseNumber,
                        supplierInvoiceNo = p.supplierInvoiceNo.ifBlank { p.vendorBillNumber },
                        paymentStatus = p.paymentStatus,
                        paymentMethod = normalizeServerPaymentMode(p.paymentMethod),
                        paidAmount = offlinePaidAmount,
                        items = finalItems,
                        notes = p.notes,
                        godownId = p.godownId,
                        clientReferenceId = p.clientReferenceId
                    )
                    val res = api.createPurchase(req)
                    if (res.isSuccessful && res.body() != null) {
                        val serverPur = res.body()!!
                        db.purchaseDao().markPurchaseSynced(p.id, serverPur.id, "SYNCED")
                        count++
                    }
                } catch (e: Exception) {
                    platformLog("e", "PurchaseRepo", "Failed to sync pending purchase ${p.purchaseNumber}: ${e.message}")
                }
            }
            count
        } catch (e: Exception) {
            platformLog("e", "PurchaseRepo", "${"Error in syncPendingPurchases"}: ${e.message}")
            0
        }
    }

    suspend fun syncPurchasesWithServer(companyId: Long, serverPurchases: List<com.digitalchopda.shared.network.ApiPurchaseDto>? = null): Result<Int> {
        val api = apiService ?: return Result.success(0)
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            try {
                // 1. Flush local outbox first
                try {
                    syncPendingPurchases()
                } catch (e: Exception) {
                    platformLog("w", "PurchaseRepo", "${"Outbox flush before purchases fetch had errors"}: ${e.message}")
                }

                val remotePurchases: List<com.digitalchopda.shared.network.ApiPurchaseDto> = if (serverPurchases != null) {
                    serverPurchases
                } else {
                    val res = api.getPurchases()
                    if (!res.isSuccessful || res.body() == null) {
                        return@withContext Result.failure(Exception("Failed to fetch purchases: ${res.code()}"))
                    }
                    res.body()!!
                }
                var syncedCount = 0
                db.runInWriteTransaction {
                    val localPurchases = db.purchaseDao().getAllPurchasesSync(companyId)
                    val byServerId = localPurchases.filter { it.serverPurchaseId != null }.associateBy { it.serverPurchaseId!! }
                    val byNumber = localPurchases.associateBy { it.purchaseNumber }
                    val customersByServerId = db.customerDao().getCustomersSync(companyId)
                        .filter { it.serverContactId != null }
                        .associateBy { it.serverContactId!! }
                    val remoteServerIds = HashSet<Long>(remotePurchases.size)

                    for (p in remotePurchases) {
                        val pBizId = p.businessId
                        if (pBizId != companyId) {
                            continue
                        }
                        remoteServerIds.add(p.id)

                        val existing = byServerId[p.id] ?: byNumber[p.purchaseNumber]
                        val localSupplier = customersByServerId[p.contactId]
                            ?: db.customerDao().getCustomerByServerContactId(p.contactId)
                        val supplierId = localSupplier?.id ?: 1L

                        val purchaseDateMillis = com.digitalchopda.shared.util.DateTimeUtils.parseIsoDateToMillis(p.purchaseDate)

                        val purchaseEntity = (existing ?: PurchaseEntity(
                            companyId = companyId,
                            supplierId = supplierId,
                            purchaseNumber = p.purchaseNumber
                        )).copy(
                            companyId = companyId,
                            supplierId = supplierId,
                            purchaseNumber = p.purchaseNumber,
                            supplierInvoiceNo = p.supplierInvoiceNo ?: "",
                            vendorBillNumber = p.supplierInvoiceNo ?: "",
                            subtotal = p.subtotal,
                            taxAmount = p.taxAmount,
                            grandTotal = p.totalAmount,
                            paidAmount = p.paidAmount ?: existing?.paidAmount ?: 0.0,
                            paymentStatus = p.paymentStatus,
                            paymentMethod = p.paymentMethod ?: "cash",
                            notes = p.notes ?: "",
                            godownId = p.godownId ?: existing?.godownId,
                            syncStatus = "SYNCED",
                            serverPurchaseId = p.id,
                            purchaseDate = purchaseDateMillis
                        )

                        if (existing != null) {
                            db.purchaseDao().updatePurchase(purchaseEntity)
                            if (p.items.isNotEmpty()) {
                                db.purchaseDao().deletePurchaseItems(existing.id)
                                val itemEntities = p.items.map { item ->
                                    PurchaseItemEntity(
                                        purchaseId = existing.id,
                                        productName = item.productName,
                                        quantity = item.quantity,
                                        unitPrice = item.unitPrice,
                                        gstRate = item.gstRate,
                                        hsnCode = item.hsnCode,
                                        totalAmount = if (item.totalAmount > 0.0) item.totalAmount else (item.quantity * item.unitPrice * (1.0 + item.gstRate / 100.0))
                                    )
                                }
                                db.purchaseDao().insertPurchaseItems(itemEntities)
                            }
                        } else {
                            val newId = db.purchaseDao().insertPurchase(purchaseEntity)
                            if (p.items.isNotEmpty()) {
                                val itemEntities = p.items.map { item ->
                                    PurchaseItemEntity(
                                        purchaseId = newId,
                                        productName = item.productName,
                                        quantity = item.quantity,
                                        unitPrice = item.unitPrice,
                                        gstRate = item.gstRate,
                                        hsnCode = item.hsnCode,
                                        totalAmount = if (item.totalAmount > 0.0) item.totalAmount else (item.quantity * item.unitPrice * (1.0 + item.gstRate / 100.0))
                                    )
                                }
                                db.purchaseDao().insertPurchaseItems(itemEntities)
                            }
                        }
                        syncedCount++
                    }

                    val isTruncatedFastSync = serverPurchases != null && remotePurchases.size >= 200
                    if (!isTruncatedFastSync) {
                        for (sp in localPurchases) {
                            if (sp.companyId == companyId && sp.serverPurchaseId != null && sp.serverPurchaseId !in remoteServerIds) {
                                db.purchaseDao().deletePurchase(sp.id)
                            }
                        }
                    }

                    val grouped = localPurchases
                        .filter { it.serverPurchaseId != null && it.serverPurchaseId in remoteServerIds }
                        .groupBy { it.serverPurchaseId!! }
                    for ((_, duplicates) in grouped) {
                        if (duplicates.size > 1) {
                            for (dup in duplicates.sortedByDescending { it.id }.drop(1)) {
                                db.purchaseDao().deletePurchase(dup.id)
                            }
                        }
                    }
                }

                com.digitalchopda.shared.core.network.SyncCoordinator.markSynced("purchases:$companyId")
                Result.success(syncedCount)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    fun getSuppliers(companyId: Long): Flow<List<SupplierEntity>> {
        return db.supplierDao().getSuppliersForCompany(companyId)
    }

    suspend fun addSupplier(supplier: SupplierEntity): Long {
        return db.supplierDao().insertSupplier(supplier)
    }

    suspend fun getSupplierById(id: Long): SupplierEntity? {
        return db.supplierDao().getSupplierById(id)
    }

    // --- Purchase Orders ---
    fun getPurchaseOrders(companyId: Long): Flow<List<PurchaseOrderEntity>> {
        return db.purchaseOrderDao().getAllOrders(companyId)
    }

    suspend fun getPurchaseOrderById(orderId: Long): PurchaseOrderEntity? {
        return db.purchaseOrderDao().getOrderById(orderId)
    }

    suspend fun getPurchaseOrderItems(orderId: Long): List<PurchaseOrderItemEntity> {
        return db.purchaseOrderDao().getOrderItems(orderId)
    }

    suspend fun savePurchaseOrder(order: PurchaseOrderEntity, items: List<PurchaseOrderItemEntity>): Long {
        return db.runInWriteTransaction {
            val orderId = db.purchaseOrderDao().insertOrder(order)
            val updatedItems = items.map { it.copy(purchaseOrderId = orderId) }
            db.purchaseOrderDao().insertOrderItems(updatedItems)
            orderId
        }
    }

    // --- Debit Notes (Purchase Returns) ---
    fun getDebitNotes(companyId: Long): Flow<List<DebitNoteEntity>> {
        return db.debitNoteDao().getAllDebitNotes(companyId)
    }

    suspend fun getDebitNoteById(debitNoteId: Long): DebitNoteEntity? {
        return db.debitNoteDao().getDebitNoteById(debitNoteId)
    }

    suspend fun getDebitNoteItems(debitNoteId: Long): List<DebitNoteItemEntity> {
        return db.debitNoteDao().getDebitNoteItems(debitNoteId)
    }

    suspend fun saveDebitNote(debitNote: DebitNoteEntity, items: List<DebitNoteItemEntity>): Long {
        return db.runInWriteTransaction {
            val dnId = db.debitNoteDao().insertDebitNote(debitNote)
            val updatedItems = items.map { it.copy(debitNoteId = dnId) }
            db.debitNoteDao().insertDebitNoteItems(updatedItems)
            dnId
        }
    }

    // --- Delivery Challans (Partial / Full Invoice Conversion) ---
    suspend fun fetchDeliveryChallans(): Result<List<com.digitalchopda.shared.network.ApiDeliveryChallanDto>> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline"))
        return try {
            val res = api.getDeliveryChallans()
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException("Failed to load challans (${res.code()})"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getDeliveryChallanDetail(challanId: Long): Result<com.digitalchopda.shared.network.ApiDeliveryChallanDto> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline"))
        return try {
            val res = api.getDeliveryChallanById(challanId)
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException("Challan load error (${res.code()})"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun convertChallanToInvoice(
        challanId: Long,
        partialItems: List<com.digitalchopda.shared.network.ApiConvertChallanItemRequest>? = null
    ): Result<String> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to convert challan"))
        return try {
            val res = api.convertDeliveryChallanToInvoice(
                challanId,
                com.digitalchopda.shared.network.ApiConvertChallanRequest(items = partialItems)
            )
            if (res.isSuccessful && res.body() != null) {
                val b = res.body()!!
                val invNo = b.order?.invoiceNumber ?: b.order?.orderNumber ?: "Invoice"
                Result.success("Converted to $invNo")
            } else {
                val errBody = res.errorBodyText()
                val msg = try {
                    extractApiError(errBody ?: "{}", "Conversion failed (${res.code()})")
                } catch (_: Exception) { "Conversion failed (${res.code()})" }
                Result.failure(IllegalStateException(msg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- Purchase Orders & Partial GRN Conversion ---
    suspend fun syncPurchaseOrders(): Result<List<com.digitalchopda.shared.network.ApiPurchaseOrderDto>> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline"))
        return try {
            val res = api.getPurchaseOrders()
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException("Failed to load POs (${res.code()})"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getPurchaseOrderDetail(poId: Long): Result<com.digitalchopda.shared.network.ApiPurchaseOrderDto> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline"))
        return try {
            val res = api.getPurchaseOrderById(poId)
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException("PO load error (${res.code()})"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createPurchaseOrderRemote(
        companyId: Long,
        supplierId: Long,
        notes: String?,
        items: List<com.digitalchopda.shared.network.ApiCreatePurchaseOrderItemRequest>,
        godownId: Long? = null
    ): Result<com.digitalchopda.shared.network.ApiPurchaseOrderDto> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to create PO"))
        return try {
            val serverContactId = resolveServerContactId(companyId, supplierId)
                ?: return Result.failure(IllegalStateException("Supplier could not be resolved on server"))
            val res = api.createPurchaseOrder(
                com.digitalchopda.shared.network.ApiCreatePurchaseOrderRequest(
                    contactId = serverContactId,
                    notes = notes?.ifBlank { null },
                    items = items,
                    godownId = godownId
                )
            )
            val env = res.body()
            val createdOrder = env?.order?.let { ord ->
                if (ord.items.isNullOrEmpty() && env.items.isNotEmpty()) ord.copy(items = env.items) else ord
            }
            if (res.isSuccessful && createdOrder != null) Result.success(createdOrder)
            else Result.failure(IllegalStateException(extractApiError(res.errorBodyText(), "Failed to create PO (${res.code()})")))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updatePurchaseOrderStatus(poId: Long, status: String): Result<com.digitalchopda.shared.network.ApiPurchaseOrderDto> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to update PO"))
        return try {
            val detailRes = api.getPurchaseOrderById(poId)
            val po = detailRes.body()
                ?: return Result.failure(IllegalStateException("Purchase Order #$poId could not be loaded"))
            val itemsReq = po.items.orEmpty().map { itRow ->
                com.digitalchopda.shared.network.ApiCreatePurchaseOrderItemRequest(
                    productId = itRow.productId,
                    productName = itRow.description,
                    quantity = itRow.quantity,
                    unitPrice = itRow.unitPrice,
                    gstRate = itRow.gstRate,
                    hsnCode = itRow.hsnCode
                )
            }
            if (itemsReq.isEmpty()) {
                return Result.failure(IllegalStateException("PO has no line items to update"))
            }
            val updatedNotes = buildString {
                val base = po.notes.orEmpty().trim()
                if (base.isNotEmpty()) append(base).append(" • ")
                append("Marked ${status.uppercase()}")
            }
            val req = com.digitalchopda.shared.network.ApiCreatePurchaseOrderRequest(
                contactId = po.supplierId,
                poNumber = po.orderNumber.ifBlank { null },
                poDate = po.orderDate?.take(10),
                dueDate = po.expectedDate?.take(10),
                notes = updatedNotes,
                items = itemsReq,
                godownId = po.godownId
            )
            val res = api.updatePurchaseOrder(poId, req)
            val env = res.body()
            val updatedOrder = env?.order?.let { ord ->
                if (ord.items.isNullOrEmpty() && env.items.isNotEmpty()) ord.copy(items = env.items) else ord
            }
            if (res.isSuccessful && updatedOrder != null) Result.success(updatedOrder)
            else Result.failure(IllegalStateException(extractApiError(res.errorBodyText(), "PO update failed (${res.code()})")))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun receivePurchaseOrder(
        companyId: Long,
        poId: Long,
        supplierInvoiceNo: String?,
        items: List<com.digitalchopda.shared.network.ApiReceivePoItemRequest>?,
        godownId: Long? = null
    ): Result<String> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to receive GRN"))
        return try {
            val body = mutableMapOf<String, Any>()
            if (!supplierInvoiceNo.isNullOrBlank()) body["supplier_invoice_no"] = supplierInvoiceNo.trim()
            if (godownId != null && godownId > 0L) body["godown_id"] = godownId
            if (!items.isNullOrEmpty()) {
                body["items"] = items.map { itReq ->
                    mutableMapOf<String, Any>("received_quantity" to itReq.receivedQuantity).apply {
                        itReq.id?.let { put("id", it) }
                        itReq.productId?.let { put("product_id", it) }
                    }
                }
            }
            val res = api.receivePurchaseOrder(poId, body.toJsonElementMap())
            if (res.isSuccessful) {
                try { syncPurchasesWithServer(companyId) } catch (_: Exception) {}
                val msg = res.body()?.get("message")?.toString() ?: "GRN received & purchase bill updated"
                Result.success(msg)
            } else {
                val errBody = res.errorBodyText()
                val msg = try {
                    extractApiError(errBody ?: "{}", "GRN receive failed (${res.code()})")
                } catch (_: Exception) { "GRN receive failed (${res.code()})" }
                Result.failure(IllegalStateException(msg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deletePurchaseOrder(poId: Long): Result<Unit> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to delete PO"))
        return try {
            val res = api.deletePurchaseOrder(poId)
            if (res.isSuccessful) Result.success(Unit)
            else {
                val errMsg = com.digitalchopda.shared.network.extractApiError(res.errorBodyText(), "Cannot delete Purchase Order (HTTP ${res.code()})")
                Result.failure(IllegalStateException(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateDeliveryChallanStatus(challanId: Long, status: String): Result<com.digitalchopda.shared.network.ApiDeliveryChallanDto> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to update challan"))
        return try {
            val res = api.updateDeliveryChallanStatus(challanId, mapOf("status" to status))
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else {
                val errMsg = com.digitalchopda.shared.network.extractApiError(res.errorBodyText(), "Cannot update challan status (HTTP ${res.code()})")
                Result.failure(IllegalStateException(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteDeliveryChallan(challanId: Long): Result<Unit> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to delete challan"))
        return try {
            val res = api.deleteDeliveryChallan(challanId)
            if (res.isSuccessful) Result.success(Unit)
            else {
                val errMsg = com.digitalchopda.shared.network.extractApiError(res.errorBodyText(), "Cannot delete delivery challan (HTTP ${res.code()})")
                Result.failure(IllegalStateException(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchChallanWhatsApp(challanId: Long): Result<com.digitalchopda.shared.network.ApiChallanWhatsAppResponse> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to share challan"))
        return try {
            val res = api.getDeliveryChallanWhatsApp(challanId)
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException("Failed to prepare WhatsApp message (${res.code()})"))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun createDeliveryChallan(
        request: com.digitalchopda.shared.network.ApiCreateChallanRequest
    ): Result<com.digitalchopda.shared.network.ApiDeliveryChallanDto> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to create challan"))
        return try {
            val res = api.createDeliveryChallan(request)
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else {
                val errMsg = com.digitalchopda.shared.network.extractApiError(res.errorBodyText(), "Failed to create delivery challan (HTTP ${res.code()})")
                Result.failure(IllegalStateException(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateDeliveryChallan(
        challanId: Long,
        request: com.digitalchopda.shared.network.ApiCreateChallanRequest
    ): Result<com.digitalchopda.shared.network.ApiDeliveryChallanDto> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to update challan"))
        return try {
            val res = api.updateDeliveryChallan(challanId, request)
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else {
                val errMsg = com.digitalchopda.shared.network.extractApiError(res.errorBodyText(), "Failed to update delivery challan (HTTP ${res.code()})")
                Result.failure(IllegalStateException(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updatePurchaseRemote(
        serverPurchaseId: Long,
        request: com.digitalchopda.shared.network.ApiCreatePurchaseRequest
    ): Result<com.digitalchopda.shared.network.ApiPurchaseDto> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to edit purchase"))
        return try {
            val res = api.updatePurchase(serverPurchaseId, request)
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else {
                val errMsg = com.digitalchopda.shared.network.extractApiError(res.errorBodyText(), "Failed to update purchase (HTTP ${res.code()})")
                Result.failure(IllegalStateException(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getPurchaseImpact(serverPurchaseId: Long): Result<com.digitalchopda.shared.network.ApiPurchaseImpactResponse> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to check purchase impact"))
        return try {
            val res = api.getPurchaseImpact(serverPurchaseId)
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException("Failed to analyze purchase impact (HTTP ${res.code()})"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deletePurchaseWithAction(
        localOrServerPurchaseId: Long,
        paymentAction: String? = null
    ): Result<Unit> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to delete purchase"))
        return try {
            val payload = if (!paymentAction.isNullOrBlank()) mapOf("payment_action" to paymentAction) else emptyMap()
            val res = api.deletePurchaseWithAction(localOrServerPurchaseId, payload.toJsonElementMap())
            if (res.isSuccessful) Result.success(Unit)
            else {
                val errMsg = com.digitalchopda.shared.network.extractApiError(res.errorBodyText(), "Cannot delete purchase (HTTP ${res.code()})")
                Result.failure(IllegalStateException(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun downloadChallanPdf(
        challanId: Long,
        filename: String
    ): String? {
        val api = apiService ?: return null
        val res = api.getDeliveryChallanPdf(challanId)
        val bytes = res.bytesData ?: return null
        return pdfStorage?.writeTempPdf("challans", filename, bytes)
    }

    // --- Debit Notes & Purchase Payments ---
    suspend fun syncDebitNotes(): Result<List<com.digitalchopda.shared.network.ApiDebitNoteDto>> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline"))
        return try {
            val res = api.getDebitNotes()
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException("Failed to load debit notes (${res.code()})"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createDebitNoteRemote(
        companyId: Long,
        supplierId: Long,
        reason: String,
        originalBillNo: String?,
        items: List<com.digitalchopda.shared.network.ApiCreateDebitNoteItemRequest>,
        godownId: Long? = null
    ): Result<com.digitalchopda.shared.network.ApiDebitNoteDto> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to issue debit note"))
        return try {
            val serverContactId = resolveServerContactId(companyId, supplierId)
                ?: return Result.failure(IllegalStateException("Supplier not resolved on server"))
            val res = api.createDebitNote(
                com.digitalchopda.shared.network.ApiCreateDebitNoteRequest(
                    contactId = serverContactId,
                    reason = reason.ifBlank { "Purchase Return" },
                    originalBillNo = originalBillNo?.ifBlank { null },
                    items = items,
                    godownId = godownId
                )
            )
            val env = res.body()
            val createdDn = env?.debitNote?.let { dn ->
                if (dn.items.isNullOrEmpty() && env.items.isNotEmpty()) dn.copy(items = env.items) else dn
            }
            if (res.isSuccessful && createdDn != null) Result.success(createdDn)
            else Result.failure(IllegalStateException(extractApiError(res.errorBodyText(), "Failed to create debit note (${res.code()})")))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun payPurchaseBill(
        purchaseId: Long,
        amount: Double,
        paymentMode: String,
        notes: String?,
        treasuryAccountId: Long? = null
    ): Result<Unit> {
        return try {
            if (amount <= 0.0) {
                return Result.failure(IllegalArgumentException("Payment amount must be positive"))
            }
            val existing = db.purchaseDao().getPurchaseById(purchaseId)
                ?: return Result.failure(IllegalStateException("Purchase bill not found"))
            val resolvedServerId = existing.serverPurchaseId
            val normalizedMode = normalizeServerPaymentMode(paymentMode)
            val clientRefId = generateUuid()

            var serverPaymentId: Long? = null
            var voucherNumber = "OUT-${currentEpochMillis() % 100000}"
            var syncStatus = "PENDING_SYNC"
            var resolvedContactId: Long? = null

            if (resolvedServerId != null && resolvedServerId > 0L && apiService != null) {
                resolvedContactId = resolveServerContactId(existing.companyId, existing.supplierId)
                if (resolvedContactId != null && resolvedContactId > 0L) {
                    val res = apiService.createPaymentOut(
                        ApiPaymentOutRequest(
                            contactId = resolvedContactId,
                            amount = amount,
                            paymentMode = normalizedMode,
                            purchaseId = resolvedServerId,
                            treasuryAccountId = treasuryAccountId,
                            notes = notes?.ifBlank { null },
                            clientReferenceId = clientRefId,
                            allocations = listOf(
                                ApiPurchaseAllocationItemDto(
                                    purchaseId = resolvedServerId,
                                    amount = amount,
                                    notes = notes?.ifBlank { null }
                                )
                            )
                        )
                    )
                    if (!res.isSuccessful) {
                        val err = res.errorBodyText()
                        val msg = try {
                            extractApiError(err ?: "{}", "Purchase payment failed (${res.code()})")
                        } catch (_: Exception) { "Purchase payment failed (${res.code()})" }
                        return Result.failure(IllegalStateException(msg))
                    }
                    val body = res.body()
                    if (body != null) {
                        serverPaymentId = body.id
                        voucherNumber = body.voucherNumber ?: body.receiptNumber ?: voucherNumber
                        syncStatus = "SYNCED"
                    }
                }
            }

            val nextPaidAmount = (existing.paidAmount + amount).coerceAtMost(existing.grandTotal)
            db.runInWriteTransaction {
                val nextStatus = if (nextPaidAmount >= existing.grandTotal - 0.01) "paid" else "partially_paid"
                db.purchaseDao().updatePurchase(existing.copy(paidAmount = nextPaidAmount, paymentStatus = nextStatus))

                val cust = db.customerDao().getCustomerById(existing.supplierId)
                val supp = if (cust == null) db.supplierDao().getSupplierById(existing.supplierId) else null
                if (cust != null) {
                    db.customerDao().updateBalance(cust.id, amount)
                } else if (supp != null) {
                    db.supplierDao().updateBalance(supp.id, -amount)
                }

                db.paymentDao().insertPayment(
                    PaymentEntity(
                        companyId = existing.companyId,
                        customerId = cust?.id ?: existing.supplierId,
                        customerPhone = cust?.phone ?: supp?.phone ?: "",
                        customerName = cust?.name ?: supp?.name ?: "Supplier",
                        purchaseId = resolvedServerId ?: existing.id,
                        invoiceNumber = existing.purchaseNumber,
                        amount = amount,
                        isJama = false,
                        paymentMode = normalizedMode,
                        receiptNumber = voucherNumber,
                        notes = notes?.ifBlank { null } ?: "Payment for ${existing.purchaseNumber}",
                        syncStatus = syncStatus,
                        serverPaymentId = serverPaymentId,
                        clientReferenceId = clientRefId,
                        serverContactId = resolvedContactId,
                        isSettlement = true
                    )
                )
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
