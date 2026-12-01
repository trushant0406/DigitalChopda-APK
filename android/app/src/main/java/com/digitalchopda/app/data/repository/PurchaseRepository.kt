package com.digitalchopda.app.data.repository

import com.digitalchopda.app.core.network.DigitalChopdaApiService
import com.digitalchopda.app.data.local.database.ChopdaDatabase
import androidx.room.withTransaction
import com.digitalchopda.app.data.local.entity.ProductEntity
import com.digitalchopda.app.data.local.entity.PurchaseEntity
import com.digitalchopda.app.data.local.entity.PurchaseItemEntity
import com.digitalchopda.app.data.local.entity.PurchaseOrderEntity
import com.digitalchopda.app.data.local.entity.PurchaseOrderItemEntity
import com.digitalchopda.app.data.local.entity.DebitNoteEntity
import com.digitalchopda.app.data.local.entity.DebitNoteItemEntity
import com.digitalchopda.app.data.local.entity.StockAdjustmentEntity
import com.digitalchopda.app.data.local.entity.SupplierEntity
import com.digitalchopda.app.domain.model.Purchase
import com.digitalchopda.app.domain.model.PurchaseItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class PurchaseRepository(
    private val db: ChopdaDatabase,
    val apiService: DigitalChopdaApiService? = null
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
        notes: String = ""
    ): Result<Long> {
        if (items.isEmpty()) {
            return Result.failure(IllegalArgumentException("Purchase must contain at least one item"))
        }

        return try {
            val purchaseNumber = getNextPurchaseNumber(companyId)
            val subtotal = items.sumOf { it.subtotal }
            val taxAmount = items.sumOf { it.taxAmount }
            val grandTotal = subtotal + taxAmount

            val purchaseEntity = PurchaseEntity(
                companyId = companyId,
                supplierId = supplierId,
                purchaseNumber = purchaseNumber,
                vendorBillNumber = supplierInvoiceNo,
                supplierInvoiceNo = supplierInvoiceNo,
                subtotal = subtotal,
                taxAmount = taxAmount,
                grandTotal = grandTotal,
                paymentStatus = paymentStatus.lowercase(),
                paymentMethod = paymentMethod.lowercase(),
                notes = notes,
                syncStatus = "PENDING_SYNC",
                clientReferenceId = UUID.randomUUID().toString(),
                purchaseDate = System.currentTimeMillis()
            )

            val purchaseId = db.withTransaction {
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

                // If unpaid or pending, update supplier balance
                if (paymentStatus.equals("unpaid", ignoreCase = true) || paymentStatus.equals("pending", ignoreCase = true)) {
                    val cust = db.customerDao().getCustomerById(supplierId)
                    if (cust != null) {
                        db.customerDao().updateBalance(supplierId, -grandTotal)
                    } else {
                        db.supplierDao().updateBalance(supplierId, grandTotal)
                    }
                }
                pId
            }

            // Attempt live push to server
            if (apiService != null) {
                try {
                    val serverContactId = resolveServerContactId(companyId, supplierId)
                    if (serverContactId == null || serverContactId <= 0L) {
                        android.util.Log.w("PurchaseRepo", "Deferring purchase push until supplier $supplierId syncs")
                        return Result.success(purchaseId)
                    }
                    val req = com.digitalchopda.app.core.network.ApiCreatePurchaseRequest(
                        contactId = serverContactId,
                        purchaseNumber = purchaseNumber,
                        supplierInvoiceNo = supplierInvoiceNo,
                        paymentStatus = paymentStatus.lowercase(),
                        paymentMethod = paymentMethod.lowercase(),
                        items = items.map {
                            com.digitalchopda.app.core.network.ApiPurchaseItemRequest(
                                productName = it.productName.trim(),
                                quantity = it.quantity,
                                unitPrice = it.unitPrice,
                                gstRate = it.gstRate,
                                hsnCode = it.hsnCode?.trim()?.ifBlank { null }
                            )
                        },
                        notes = notes,
                        clientReferenceId = purchaseEntity.clientReferenceId
                    )
                    val res = apiService.createPurchase(req)
                    if (res.isSuccessful && res.body() != null) {
                        val serverPurchase = res.body()!!
                        db.purchaseDao().markPurchaseSynced(purchaseId, serverPurchase.id, "SYNCED")
                    }
                } catch (e: Exception) {
                    android.util.Log.w("PurchaseRepo", "Live purchase dispatch deferred to background sync: ${e.message}")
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
                        com.digitalchopda.app.core.network.ApiCreateContactRequest(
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
                    com.digitalchopda.app.core.network.ApiCreateContactRequest(
                        name = cust.name,
                        phone = cust.phone,
                        partyType = "supplier",
                        partyTag = "Supplier",
                        gstin = cust.gstin.ifBlank { null }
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
                        android.util.Log.w("PurchaseRepo", "Deferring sync for purchase ${p.purchaseNumber}: unresolved supplier contact ID")
                        continue
                    }
                    val finalItems = if (items.isEmpty()) {
                        listOf(
                            com.digitalchopda.app.core.network.ApiPurchaseItemRequest(
                                productName = "General Inward Item",
                                quantity = 1.0,
                                unitPrice = p.grandTotal,
                                gstRate = 0.0,
                                hsnCode = null
                            )
                        )
                    } else {
                        items.map {
                            com.digitalchopda.app.core.network.ApiPurchaseItemRequest(
                                productName = it.productName,
                                quantity = it.quantity,
                                unitPrice = it.unitPrice,
                                gstRate = it.gstRate,
                                hsnCode = it.hsnCode
                            )
                        }
                    }
                    val req = com.digitalchopda.app.core.network.ApiCreatePurchaseRequest(
                        contactId = serverContactId,
                        purchaseNumber = p.purchaseNumber,
                        supplierInvoiceNo = p.supplierInvoiceNo.ifBlank { p.vendorBillNumber },
                        paymentStatus = p.paymentStatus,
                        paymentMethod = p.paymentMethod,
                        items = finalItems,
                        notes = p.notes,
                        clientReferenceId = p.clientReferenceId
                    )
                    val res = api.createPurchase(req)
                    if (res.isSuccessful && res.body() != null) {
                        val serverPur = res.body()!!
                        db.purchaseDao().markPurchaseSynced(p.id, serverPur.id, "SYNCED")
                        count++
                    }
                } catch (e: Exception) {
                    android.util.Log.e("PurchaseRepo", "Failed to sync pending purchase ${p.purchaseNumber}: ${e.message}")
                }
            }
            count
        } catch (e: Exception) {
            android.util.Log.e("PurchaseRepo", "Error in syncPendingPurchases", e)
            0
        }
    }

    suspend fun syncPurchasesWithServer(companyId: Long, serverPurchases: List<com.digitalchopda.app.core.network.ApiPurchaseDto>? = null): Result<Int> {
        val api = apiService ?: return Result.success(0)
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            try {
                // 1. Flush local outbox first
                try {
                    syncPendingPurchases()
                } catch (e: Exception) {
                    android.util.Log.w("PurchaseRepo", "Outbox flush before purchases fetch had errors", e)
                }

                val remotePurchases: List<com.digitalchopda.app.core.network.ApiPurchaseDto> = if (serverPurchases != null) {
                    serverPurchases
                } else {
                    val res = api.getPurchases()
                    if (!res.isSuccessful || res.body() == null) {
                        return@withContext Result.failure(Exception("Failed to fetch purchases: ${res.code()}"))
                    }
                    res.body()!!
                }
                var syncedCount = 0
                db.withTransaction {
                    val localPurchases = db.purchaseDao().getAllPurchasesSync(companyId)
                    val byServerId = localPurchases.filter { it.serverPurchaseId != null }.associateBy { it.serverPurchaseId!! }
                    val byNumber = localPurchases.associateBy { it.purchaseNumber }
                    val customersByServerId = db.customerDao().getCustomersSync(companyId)
                        .filter { it.serverContactId != null }
                        .associateBy { it.serverContactId!! }
                    val remoteServerIds = HashSet<Long>(remotePurchases.size)

                    for (p in remotePurchases) {
                        val pBizId = p.businessId
                        if (pBizId != companyId && companyId != 1L) {
                            continue
                        }
                        remoteServerIds.add(p.id)

                        val existing = byServerId[p.id] ?: byNumber[p.purchaseNumber]
                        val localSupplier = customersByServerId[p.contactId]
                            ?: db.customerDao().getCustomerByServerContactId(p.contactId)
                        val supplierId = localSupplier?.id ?: 1L

                        val purchaseDateMillis = com.digitalchopda.app.util.DateTimeUtils.parseIsoDateToMillis(p.purchaseDate)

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
                            paymentStatus = p.paymentStatus,
                            paymentMethod = p.paymentMethod ?: "cash",
                            notes = p.notes ?: "",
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

                    for (sp in localPurchases) {
                        if (sp.companyId == companyId && sp.serverPurchaseId != null && sp.serverPurchaseId !in remoteServerIds) {
                            db.purchaseDao().deletePurchase(sp.id)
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

                com.digitalchopda.app.core.network.SyncCoordinator.markSynced("purchases:$companyId")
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
        return db.withTransaction {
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
        return db.withTransaction {
            val dnId = db.debitNoteDao().insertDebitNote(debitNote)
            val updatedItems = items.map { it.copy(debitNoteId = dnId) }
            db.debitNoteDao().insertDebitNoteItems(updatedItems)
            dnId
        }
    }

    // --- Delivery Challans (Partial / Full Invoice Conversion) ---
    suspend fun fetchDeliveryChallans(): Result<List<com.digitalchopda.app.core.network.ApiDeliveryChallanDto>> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline"))
        return try {
            val res = api.getDeliveryChallans()
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException("Failed to load challans (${res.code()})"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getDeliveryChallanDetail(challanId: Long): Result<com.digitalchopda.app.core.network.ApiDeliveryChallanDto> {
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
        partialItems: List<com.digitalchopda.app.core.network.ApiConvertChallanItemRequest>? = null
    ): Result<String> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to convert challan"))
        return try {
            val res = api.convertDeliveryChallanToInvoice(
                challanId,
                com.digitalchopda.app.core.network.ApiConvertChallanRequest(items = partialItems)
            )
            if (res.isSuccessful && res.body() != null) {
                val b = res.body()!!
                val invNo = b.order?.invoiceNumber ?: b.order?.orderNumber ?: "Invoice"
                Result.success("Converted to $invNo")
            } else {
                val errBody = res.errorBody()?.string()
                val msg = try {
                    org.json.JSONObject(errBody ?: "{}").optString("error", "Conversion failed (${res.code()})")
                } catch (_: Exception) { "Conversion failed (${res.code()})" }
                Result.failure(IllegalStateException(msg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- Purchase Orders & Partial GRN Conversion ---
    suspend fun syncPurchaseOrders(): Result<List<com.digitalchopda.app.core.network.ApiPurchaseOrderDto>> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline"))
        return try {
            val res = api.getPurchaseOrders()
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException("Failed to load POs (${res.code()})"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getPurchaseOrderDetail(poId: Long): Result<com.digitalchopda.app.core.network.ApiPurchaseOrderDto> {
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
        items: List<com.digitalchopda.app.core.network.ApiCreatePurchaseOrderItemRequest>
    ): Result<com.digitalchopda.app.core.network.ApiPurchaseOrderDto> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to create PO"))
        return try {
            val serverContactId = resolveServerContactId(companyId, supplierId)
                ?: return Result.failure(IllegalStateException("Supplier could not be resolved on server"))
            val res = api.createPurchaseOrder(
                com.digitalchopda.app.core.network.ApiCreatePurchaseOrderRequest(
                    contactId = serverContactId,
                    notes = notes?.ifBlank { null },
                    items = items
                )
            )
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException("Failed to create PO (${res.code()})"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updatePurchaseOrderStatus(poId: Long, status: String): Result<com.digitalchopda.app.core.network.ApiPurchaseOrderDto> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to update PO"))
        return try {
            val res = api.updatePurchaseOrderStatus(poId, mapOf("status" to status))
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException("Status update failed (${res.code()})"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun receivePurchaseOrder(
        companyId: Long,
        poId: Long,
        supplierInvoiceNo: String?,
        items: List<com.digitalchopda.app.core.network.ApiReceivePoItemRequest>?
    ): Result<String> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to receive GRN"))
        return try {
            val body = mutableMapOf<String, Any>()
            if (!supplierInvoiceNo.isNullOrBlank()) body["supplier_invoice_no"] = supplierInvoiceNo.trim()
            if (!items.isNullOrEmpty()) {
                body["items"] = items.map { itReq ->
                    mutableMapOf<String, Any>("received_quantity" to itReq.receivedQuantity).apply {
                        itReq.id?.let { put("id", it) }
                        itReq.productId?.let { put("product_id", it) }
                    }
                }
            }
            val res = api.receivePurchaseOrder(poId, body)
            if (res.isSuccessful) {
                try { syncPurchasesWithServer(companyId) } catch (_: Exception) {}
                val msg = res.body()?.get("message")?.toString() ?: "GRN received & purchase bill updated"
                Result.success(msg)
            } else {
                val errBody = res.errorBody()?.string()
                val msg = try {
                    org.json.JSONObject(errBody ?: "{}").optString("error", "GRN receive failed (${res.code()})")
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
                val errMsg = try {
                    org.json.JSONObject(res.errorBody()?.string() ?: "{}").optString("error", "")
                } catch (_: Exception) { "" }.ifBlank { "Cannot delete Purchase Order (HTTP ${res.code()})" }
                Result.failure(IllegalStateException(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateDeliveryChallanStatus(challanId: Long, status: String): Result<com.digitalchopda.app.core.network.ApiDeliveryChallanDto> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to update challan"))
        return try {
            val res = api.updateDeliveryChallanStatus(challanId, mapOf("status" to status))
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else {
                val errMsg = try {
                    org.json.JSONObject(res.errorBody()?.string() ?: "{}").optString("error", "")
                } catch (_: Exception) { "" }.ifBlank { "Cannot update challan status (HTTP ${res.code()})" }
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
                val errMsg = try {
                    org.json.JSONObject(res.errorBody()?.string() ?: "{}").optString("error", "")
                } catch (_: Exception) { "" }.ifBlank { "Cannot delete delivery challan (HTTP ${res.code()})" }
                Result.failure(IllegalStateException(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchChallanWhatsApp(challanId: Long): Result<com.digitalchopda.app.core.network.ApiChallanWhatsAppResponse> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to share challan"))
        return try {
            val res = api.getDeliveryChallanWhatsApp(challanId)
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException("Failed to prepare WhatsApp message (${res.code()})"))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun createDeliveryChallan(
        request: com.digitalchopda.app.core.network.ApiCreateChallanRequest
    ): Result<com.digitalchopda.app.core.network.ApiDeliveryChallanDto> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to create challan"))
        return try {
            val res = api.createDeliveryChallan(request)
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else {
                val errMsg = try {
                    org.json.JSONObject(res.errorBody()?.string() ?: "{}").optString("error", "")
                } catch (_: Exception) { "" }.ifBlank { "Failed to create delivery challan (HTTP ${res.code()})" }
                Result.failure(IllegalStateException(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateDeliveryChallan(
        challanId: Long,
        request: com.digitalchopda.app.core.network.ApiCreateChallanRequest
    ): Result<com.digitalchopda.app.core.network.ApiDeliveryChallanDto> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to update challan"))
        return try {
            val res = api.updateDeliveryChallan(challanId, request)
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else {
                val errMsg = try {
                    org.json.JSONObject(res.errorBody()?.string() ?: "{}").optString("error", "")
                } catch (_: Exception) { "" }.ifBlank { "Failed to update delivery challan (HTTP ${res.code()})" }
                Result.failure(IllegalStateException(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updatePurchaseRemote(
        serverPurchaseId: Long,
        request: com.digitalchopda.app.core.network.ApiCreatePurchaseRequest
    ): Result<com.digitalchopda.app.core.network.ApiPurchaseDto> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to edit purchase"))
        return try {
            val res = api.updatePurchase(serverPurchaseId, request)
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else {
                val errMsg = try {
                    org.json.JSONObject(res.errorBody()?.string() ?: "{}").optString("error", "")
                } catch (_: Exception) { "" }.ifBlank { "Failed to update purchase (HTTP ${res.code()})" }
                Result.failure(IllegalStateException(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getPurchaseImpact(serverPurchaseId: Long): Result<com.digitalchopda.app.core.network.ApiPurchaseImpactResponse> {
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
            val res = api.deletePurchaseWithAction(localOrServerPurchaseId, payload)
            if (res.isSuccessful) Result.success(Unit)
            else {
                val errMsg = try {
                    org.json.JSONObject(res.errorBody()?.string() ?: "{}").optString("error", "")
                } catch (_: Exception) { "" }.ifBlank { "Cannot delete purchase (HTTP ${res.code()})" }
                Result.failure(IllegalStateException(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun downloadChallanPdf(
        context: android.content.Context,
        challanId: Long,
        filename: String,
        forceRefresh: Boolean = true
    ): java.io.File? {
        val api = apiService ?: return null
        return com.digitalchopda.app.core.document.PdfCacheUtils.downloadAndCachePdf(
            context = context,
            subDir = "challans",
            filename = filename,
            forceRefresh = forceRefresh
        ) { api.getDeliveryChallanPdf(challanId) }
    }

    // --- Debit Notes & Purchase Payments ---
    suspend fun syncDebitNotes(): Result<List<com.digitalchopda.app.core.network.ApiDebitNoteDto>> {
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
        items: List<com.digitalchopda.app.core.network.ApiCreateDebitNoteItemRequest>
    ): Result<com.digitalchopda.app.core.network.ApiDebitNoteDto> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to issue debit note"))
        return try {
            val serverContactId = resolveServerContactId(companyId, supplierId)
                ?: return Result.failure(IllegalStateException("Supplier not resolved on server"))
            val res = api.createDebitNote(
                com.digitalchopda.app.core.network.ApiCreateDebitNoteRequest(
                    contactId = serverContactId,
                    reason = reason.ifBlank { "Purchase Return" },
                    originalBillNo = originalBillNo?.ifBlank { null },
                    items = items
                )
            )
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(IllegalStateException("Failed to create debit note (${res.code()})"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun payPurchaseBill(
        purchaseId: Long,
        amount: Double,
        paymentMode: String,
        notes: String?
    ): Result<Unit> {
        return try {
            val existing = db.purchaseDao().getPurchaseById(purchaseId)
            val resolvedServerId = existing?.serverPurchaseId
            if (resolvedServerId != null && resolvedServerId > 0L && apiService != null) {
                val res = apiService.payPurchase(
                    resolvedServerId,
                    com.digitalchopda.app.core.network.ApiPayPurchaseRequest(
                        amount = amount,
                        paymentMode = paymentMode.lowercase(),
                        notes = notes?.ifBlank { null }
                    )
                )
                if (!res.isSuccessful) {
                    val err = res.errorBody()?.string()
                    val msg = try {
                        org.json.JSONObject(err ?: "{}").optString("error", "Purchase payment failed (${res.code()})")
                    } catch (_: Exception) { "Purchase payment failed (${res.code()})" }
                    return Result.failure(IllegalStateException(msg))
                }
            }
            if (existing != null) {
                val nextStatus = if (amount >= existing.grandTotal - 0.01) "paid" else "partially_paid"
                db.purchaseDao().updatePurchase(existing.copy(paymentStatus = nextStatus))
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
