package com.digitalchopda.shared.data.repository

import com.digitalchopda.shared.network.ChopdaApiService
import com.digitalchopda.shared.data.local.database.ChopdaDatabase
import com.digitalchopda.shared.data.local.entity.CustomerEntity
import com.digitalchopda.shared.data.local.entity.GodownStockEntity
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
import com.digitalchopda.shared.network.ApiPurchaseReturnableItemDto
import com.digitalchopda.shared.network.ApiPurchaseReturnableResponse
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
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlin.math.abs
import kotlin.math.round

class PurchaseRepository(
    private val db: ChopdaDatabase,
    val apiService: ChopdaApiService? = null,
    private val pdfStorage: PdfScratchStorage? = null
) {
    fun getPurchasesForCompany(companyId: Long): Flow<List<Purchase>> {
        return combine(
            db.purchaseDao().getPurchasesForCompany(companyId),
            db.purchaseDao().getAllPurchaseItemsFlow(companyId)
        ) { purchases, items ->
            val itemsByPurchaseId = items.groupBy { it.purchaseId }
            purchases.map { p ->
                p.toDomain(itemsByPurchaseId[p.id].orEmpty().map { it.toDomain() })
            }
        }
    }

    fun getRecentPurchasesForCompany(companyId: Long, limit: Int = 250): Flow<List<Purchase>> {
        return combine(
            db.purchaseDao().getRecentPurchasesForCompany(companyId, limit),
            db.purchaseDao().getAllPurchaseItemsFlow(companyId)
        ) { purchases, items ->
            val itemsByPurchaseId = items.groupBy { it.purchaseId }
            purchases.map { p ->
                p.toDomain(itemsByPurchaseId[p.id].orEmpty().map { it.toDomain() })
            }
        }
    }

    fun getPurchasesForSupplier(companyId: Long, supplierId: Long): Flow<List<Purchase>> {
        return combine(
            db.purchaseDao().getPurchasesForSupplier(companyId, supplierId),
            db.purchaseDao().getAllPurchaseItemsFlow(companyId)
        ) { purchases, items ->
            val itemsByPurchaseId = items.groupBy { it.purchaseId }
            purchases.map { p ->
                p.toDomain(itemsByPurchaseId[p.id].orEmpty().map { it.toDomain() })
            }
        }
    }

    suspend fun getPurchaseById(id: Long): Purchase? {
        val entity = db.purchaseDao().getPurchaseById(id) ?: return null
        var items = db.purchaseDao().getPurchaseItems(id).map { it.toDomain() }
        val serverId = entity.serverPurchaseId
        if (items.isEmpty() && serverId != null && serverId > 0L && apiService != null) {
            try {
                val res = apiService.getPurchaseById(serverId)
                val remoteItems = res.body()?.items.orEmpty()
                if (res.isSuccessful && remoteItems.isNotEmpty()) {
                    val itemEntities = remoteItems.map { item ->
                        PurchaseItemEntity(
                            purchaseId = entity.id,
                            productName = item.productName,
                            quantity = item.quantity,
                            unitPrice = item.unitPrice,
                            gstRate = item.gstRate,
                            hsnCode = item.hsnCode,
                            totalAmount = if (item.totalAmount > 0.0) item.totalAmount else (item.quantity * item.unitPrice * (1.0 + item.gstRate / 100.0))
                        )
                    }
                    db.purchaseDao().deletePurchaseItems(entity.id)
                    db.purchaseDao().insertPurchaseItems(itemEntities)
                    items = itemEntities.map { it.toDomain() }
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                platformLog("w", "PurchaseRepo", "Failed to fetch purchase items for #$serverId: ${e.message}")
            }
        }
        return entity.toDomain(items)
    }

    suspend fun getServerPurchaseId(localOrServerId: Long): Long {
        return db.purchaseDao().getPurchaseById(localOrServerId)?.serverPurchaseId ?: localOrServerId
    }

    private fun parseTrailingDigits(number: String): Long? {
        val match = Regex("(\\d+)\\s*$").find(number.trim()) ?: return null
        return match.groupValues.getOrNull(1)?.toLongOrNull()
    }

    suspend fun getNextPurchaseNumber(companyId: Long, queryServer: Boolean = true): String {
        val existingPurchases = db.purchaseDao().getAllPurchasesSync(companyId)
        val existingNumbers = existingPurchases.map { it.purchaseNumber.trim().uppercase() }.toHashSet()
        val maxLocalSeq = existingPurchases.mapNotNull { parseTrailingDigits(it.purchaseNumber) }.maxOrNull() ?: 0L
        var candidate = "PUR-${(maxLocalSeq + 1L).toString().padStart(4, '0')}"

        if (queryServer && apiService != null) {
            try {
                val res = apiService.getNextPurchaseNumber()
                val suggested = res.body()?.suggestedNumber?.trim().orEmpty()
                if (res.isSuccessful && suggested.isNotBlank() && suggested.uppercase() !in existingNumbers) {
                    val serverSeq = parseTrailingDigits(suggested) ?: 0L
                    if (serverSeq > maxLocalSeq) {
                        candidate = suggested
                    }
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                platformLog("w", "PurchaseRepo", "Failed to fetch next purchase number: ${e.message}")
            }
        }
        return candidate
    }

    private suspend fun adjustLocalProductAndGodownStock(
        companyId: Long,
        item: PurchaseItem,
        quantityDelta: Double,
        godownId: Long?,
        purchaseNumber: String,
        reason: String,
        notes: String
    ) {
        if (abs(quantityDelta) <= 0.0001) return
        val productName = item.productName.trim()
        val existingProduct = db.productDao().getProductByName(companyId, productName)
        val adjType = if (quantityDelta >= 0.0) "add" else "reduce"
        val productId: Long
        if (existingProduct != null) {
            val prevStock = existingProduct.stockQuantity
            val newStock = prevStock + quantityDelta
            db.productDao().updateProduct(
                existingProduct.copy(
                    stockQuantity = newStock,
                    purchasePrice = if (quantityDelta > 0.0 && item.unitPrice > 0.0) item.unitPrice else existingProduct.purchasePrice,
                    version = existingProduct.version + 1
                )
            )
            productId = existingProduct.id
            db.stockAdjustmentDao().insertAdjustment(
                StockAdjustmentEntity(
                    companyId = companyId,
                    productId = existingProduct.id,
                    adjustmentType = adjType,
                    quantity = abs(quantityDelta),
                    previousStock = prevStock,
                    newStock = newStock,
                    reason = reason,
                    notes = notes
                )
            )
        } else if (quantityDelta > 0.0) {
            val newProdId = db.productDao().insertProduct(
                ProductEntity(
                    companyId = companyId,
                    name = productName,
                    defaultPrice = item.unitPrice * 1.2,
                    hsnCode = item.hsnCode?.trim()?.ifBlank { null },
                    gstRate = item.gstRate,
                    unit = "PCS",
                    stockQuantity = quantityDelta,
                    minStockAlert = 5.0,
                    purchasePrice = item.unitPrice,
                    version = 1
                )
            )
            productId = newProdId
            db.stockAdjustmentDao().insertAdjustment(
                StockAdjustmentEntity(
                    companyId = companyId,
                    productId = newProdId,
                    adjustmentType = "add",
                    quantity = quantityDelta,
                    previousStock = 0.0,
                    newStock = quantityDelta,
                    reason = reason,
                    notes = notes
                )
            )
        } else {
            return
        }

        if (godownId != null && godownId > 0L) {
            val existingGodownRows = db.godownDao().getProductGodownStockSync(companyId, productId)
            val targetRow = existingGodownRows.firstOrNull { it.godownId == godownId }
            if (targetRow != null) {
                val updatedQty = targetRow.quantity + quantityDelta
                db.godownDao().upsertGodownStocks(
                    listOf(
                        targetRow.copy(
                            quantity = updatedQty,
                            purchasePrice = if (quantityDelta > 0.0 && item.unitPrice > 0.0) item.unitPrice else targetRow.purchasePrice,
                            costValuation = updatedQty * (if (item.unitPrice > 0.0) item.unitPrice else targetRow.purchasePrice),
                            updatedAt = currentEpochMillis()
                        )
                    )
                )
            } else if (quantityDelta > 0.0) {
                val syntheticRowId = -((godownId * 1_000_000L) + productId)
                db.godownDao().upsertGodownStocks(
                    listOf(
                        GodownStockEntity(
                            id = syntheticRowId,
                            companyId = companyId,
                            godownId = godownId,
                            productId = productId,
                            productName = productName,
                            sku = item.hsnCode?.trim()?.ifBlank { null },
                            quantity = quantityDelta,
                            purchasePrice = item.unitPrice,
                            defaultPrice = existingProduct?.defaultPrice ?: (item.unitPrice * 1.2),
                            costValuation = quantityDelta * item.unitPrice,
                            updatedAt = currentEpochMillis()
                        )
                    )
                )
            }
        }
    }

    suspend fun getPurchaseByNumber(companyId: Long, purchaseNumber: String): PurchaseEntity? {
        return db.purchaseDao().getPurchaseByNumber(companyId, purchaseNumber)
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
        godownId: Long? = null,
        autoRoundOff: Boolean = true,
        purchaseNumber: String? = null,
        purchaseDate: String? = null
    ): Result<Long> {
        if (items.isEmpty()) {
            return Result.failure(IllegalArgumentException("Purchase must contain at least one item"))
        }

        return try {
            val resolvedPurchaseNumber = purchaseNumber?.trim()?.takeIf { it.isNotBlank() } ?: getNextPurchaseNumber(companyId)
            val dupLocal = db.purchaseDao().getPurchaseByNumber(companyId, resolvedPurchaseNumber)
            if (dupLocal != null) {
                return Result.failure(IllegalStateException("Purchase number \"$resolvedPurchaseNumber\" already exists. Please choose a different number."))
            }
            val resolvedPurchaseDateMs = purchaseDate?.trim()?.takeIf { it.isNotBlank() }?.let {
                com.digitalchopda.shared.platformParseIsoMillis(it)
            } ?: currentEpochMillis()
            val subtotal = round(items.sumOf { it.subtotal } * 100.0) / 100.0
            val taxAmount = round(items.sumOf { it.taxAmount } * 100.0) / 100.0
            val rawTotal = round((subtotal + taxAmount) * 100.0) / 100.0
            val grandTotal = rawTotal // Match backend POST /purchases (exact 2-decimal paisa, no auto round-off)
            val normalizedStatus = paymentStatus.trim().lowercase()
            val normalizedMethod = normalizeServerPaymentMode(paymentMethod)
            val effectivePaid = when (normalizedStatus) {
                "paid" -> grandTotal
                "partially_paid", "partial" -> paidAmount.coerceIn(0.0, grandTotal)
                else -> 0.0
            }
            val finalStatus = when {
                effectivePaid >= grandTotal - 0.01 && grandTotal > 0.0 -> "paid"
                effectivePaid > 0.009 -> "partially_paid"
                else -> normalizedStatus.ifBlank { "unpaid" }
            }
            val unpaidDelta = (grandTotal - effectivePaid).coerceAtLeast(0.0)

            val purchaseEntity = PurchaseEntity(
                companyId = companyId,
                supplierId = supplierId,
                purchaseNumber = resolvedPurchaseNumber,
                vendorBillNumber = supplierInvoiceNo,
                supplierInvoiceNo = supplierInvoiceNo,
                subtotal = subtotal,
                taxAmount = taxAmount,
                grandTotal = grandTotal,
                paidAmount = effectivePaid,
                paymentStatus = finalStatus,
                paymentMethod = normalizedMethod,
                notes = notes,
                godownId = godownId,
                syncStatus = "PENDING_SYNC",
                clientReferenceId = generateUuid(),
                purchaseDate = resolvedPurchaseDateMs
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

                for (item in items) {
                    adjustLocalProductAndGodownStock(
                        companyId = companyId,
                        item = item,
                        quantityDelta = item.quantity,
                        godownId = godownId,
                        purchaseNumber = resolvedPurchaseNumber,
                        reason = "Supplier Purchase ($resolvedPurchaseNumber)",
                        notes = "Vendor Bill: $supplierInvoiceNo"
                    )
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
                        purchaseNumber = resolvedPurchaseNumber,
                        supplierInvoiceNo = supplierInvoiceNo,
                        purchaseDate = purchaseDate?.trim()?.takeIf { it.isNotBlank() },
                        paymentStatus = finalStatus,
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
                    val res = apiService.createPurchase(req, businessIdOverride = companyId)
                    if (res.isSuccessful && res.body() != null) {
                        val serverPurchase = res.body()!!
                        db.purchaseDao().markPurchaseSynced(
                            id = purchaseId,
                            serverId = serverPurchase.id,
                            syncStatus = "SYNCED",
                            purchaseNumber = serverPurchase.purchaseNumber
                        )
                    } else if (res.code() in 400..499) {
                        val errMsg = com.digitalchopda.shared.network.extractApiError(
                            res.errorBodyText(),
                            "Purchase rejected by server (HTTP ${res.code()})"
                        )
                        db.runInWriteTransaction {
                            for (item in items) {
                                adjustLocalProductAndGodownStock(
                                    companyId = companyId,
                                    item = item,
                                    quantityDelta = -item.quantity,
                                    godownId = godownId,
                                    purchaseNumber = resolvedPurchaseNumber,
                                    reason = "Rollback Rejected Purchase ($resolvedPurchaseNumber)",
                                    notes = errMsg
                                )
                            }
                            if (unpaidDelta > 0.001) {
                                val cust = db.customerDao().getCustomerById(supplierId)
                                if (cust != null) {
                                    db.customerDao().updateBalance(supplierId, unpaidDelta)
                                } else {
                                    db.supplierDao().updateBalance(supplierId, -unpaidDelta)
                                }
                            }
                            db.purchaseDao().deletePurchaseItems(purchaseId)
                            db.purchaseDao().deletePurchase(purchaseId)
                        }
                        return Result.failure(IllegalStateException(errMsg))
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

    suspend fun updateLocalPurchase(
        purchaseId: Long,
        supplierId: Long,
        supplierInvoiceNo: String,
        items: List<PurchaseItem>,
        paymentStatus: String = "unpaid",
        paymentMethod: String = "cash",
        notes: String = "",
        paidAmount: Double = 0.0,
        godownId: Long? = null,
        autoRoundOff: Boolean = true,
        purchaseNumber: String? = null,
        purchaseDate: String? = null,
        preservePayment: Boolean = false
    ): Result<Long> {
        if (items.isEmpty()) {
            return Result.failure(IllegalArgumentException("Purchase must contain at least one item"))
        }
        return try {
            val updatedId = db.runInWriteTransaction {
                val existing = db.purchaseDao().getPurchaseById(purchaseId)
                    ?: throw IllegalStateException("Purchase #$purchaseId not found")
                val targetPurchaseNumber = purchaseNumber?.trim()?.takeIf { it.isNotBlank() } ?: existing.purchaseNumber
                val dupPur = db.purchaseDao().getPurchaseByNumber(existing.companyId, targetPurchaseNumber)
                if (dupPur != null && dupPur.id != purchaseId) {
                    throw IllegalStateException("Purchase number \"$targetPurchaseNumber\" already exists. Please choose a different number.")
                }
                val resolvedPurchaseDateMs = purchaseDate?.trim()?.takeIf { it.isNotBlank() }?.let {
                    com.digitalchopda.shared.platformParseIsoMillis(it).takeIf { ms -> ms > 0L }
                } ?: existing.purchaseDate
                val oldItems = db.purchaseDao().getPurchaseItems(purchaseId).map { it.toDomain() }

                // 1. Reverse previous stock & godown impact
                for (old in oldItems) {
                    adjustLocalProductAndGodownStock(
                        companyId = existing.companyId,
                        item = old,
                        quantityDelta = -old.quantity,
                        godownId = existing.godownId,
                        purchaseNumber = existing.purchaseNumber,
                        reason = "Purchase Edit Reversal (${existing.purchaseNumber})",
                        notes = "Reversed prior bill items before update"
                    )
                }

                // 2. Reverse previous unpaid balance on old supplier
                val oldUnpaid = (existing.grandTotal - existing.paidAmount).coerceAtLeast(0.0)
                if (oldUnpaid > 0.001) {
                    val oldCust = db.customerDao().getCustomerById(existing.supplierId)
                    if (oldCust != null) {
                        db.customerDao().updateBalance(existing.supplierId, oldUnpaid)
                    } else {
                        db.supplierDao().updateBalance(existing.supplierId, -oldUnpaid)
                    }
                }

                // 3. Recompute updated totals & status
                val subtotal = round(items.sumOf { it.subtotal } * 100.0) / 100.0
                val taxAmount = round(items.sumOf { it.taxAmount } * 100.0) / 100.0
                val rawTotal = round((subtotal + taxAmount) * 100.0) / 100.0
                val grandTotal = rawTotal // Match backend PUT /purchases/:id (exact 2-decimal paisa, no auto round-off)
                val normalizedStatus = paymentStatus.trim().lowercase()
                val normalizedMethod = if (preservePayment) existing.paymentMethod else normalizeServerPaymentMode(paymentMethod)
                val effectivePaid = if (preservePayment) {
                    existing.paidAmount.coerceIn(0.0, grandTotal)
                } else {
                    when (normalizedStatus) {
                        "paid" -> grandTotal
                        "partially_paid", "partial" -> paidAmount.coerceIn(0.0, grandTotal)
                        else -> 0.0
                    }
                }
                val finalStatus = when {
                    effectivePaid >= grandTotal - 0.01 && grandTotal > 0.0 -> "paid"
                    effectivePaid > 0.009 -> "partially_paid"
                    else -> if (preservePayment) "unpaid" else normalizedStatus.ifBlank { "unpaid" }
                }
                val newUnpaid = (grandTotal - effectivePaid).coerceAtLeast(0.0)

                // 4. Replace entity & items preserving clientReferenceId & existing payment when requested
                db.purchaseDao().updatePurchase(
                    existing.copy(
                        supplierId = supplierId,
                        purchaseNumber = targetPurchaseNumber,
                        purchaseDate = resolvedPurchaseDateMs,
                        vendorBillNumber = supplierInvoiceNo,
                        supplierInvoiceNo = supplierInvoiceNo,
                        subtotal = subtotal,
                        taxAmount = taxAmount,
                        grandTotal = grandTotal,
                        paidAmount = effectivePaid,
                        paymentStatus = finalStatus,
                        paymentMethod = normalizedMethod,
                        notes = notes,
                        godownId = godownId,
                        syncStatus = if (existing.syncStatus == "SYNCED") "PENDING_SYNC" else existing.syncStatus
                    )
                )
                db.purchaseDao().deletePurchaseItems(purchaseId)
                db.purchaseDao().insertPurchaseItems(
                    items.map { item ->
                        PurchaseItemEntity(
                            purchaseId = purchaseId,
                            productName = item.productName.trim(),
                            quantity = item.quantity,
                            unitPrice = item.unitPrice,
                            gstRate = item.gstRate,
                            hsnCode = item.hsnCode?.trim()?.ifBlank { null },
                            productId = item.productId,
                            totalAmount = item.totalAmount
                        )
                    }
                )

                // 5. Re-apply stock & supplier balance
                for (item in items) {
                    adjustLocalProductAndGodownStock(
                        companyId = existing.companyId,
                        item = item,
                        quantityDelta = item.quantity,
                        godownId = godownId,
                        purchaseNumber = existing.purchaseNumber,
                        reason = "Purchase Edit (${existing.purchaseNumber})",
                        notes = "Vendor Bill: $supplierInvoiceNo"
                    )
                }
                if (newUnpaid > 0.001) {
                    val newCust = db.customerDao().getCustomerById(supplierId)
                    if (newCust != null) {
                        db.customerDao().updateBalance(supplierId, -newUnpaid)
                    } else {
                        db.supplierDao().updateBalance(supplierId, newUnpaid)
                    }
                }
                purchaseId
            }
            Result.success(updatedId)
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
                        ),
                        businessIdOverride = companyId
                    )
                    if (contactRes.isSuccessful && contactRes.body() != null) {
                        val serverContact = contactRes.body()!!
                        return serverContact.id
                    }
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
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
                    ),
                    businessIdOverride = companyId
                )
                if (contactRes.isSuccessful && contactRes.body() != null) {
                    val serverContact = contactRes.body()!!
                    db.customerDao().updateServerContactId(
                        id = cust.id,
                        serverContactId = serverContact.id,
                        outstanding = serverContact.outstanding ?: serverContact.balance ?: cust.balance
                    )
                    return serverContact.id
                } else if (contactRes.code() == 409) {
                    val resolvedId = resolveExistingContactOn409(apiService, db, cust, contactRes.errorBodyText())
                    if (resolvedId != null && resolvedId > 0L) {
                        platformLog("i", "PurchaseRepo", "Resolved 409 duplicate supplier '${cust.name}' to server id=$resolvedId")
                        return resolvedId
                    }
                    platformLog("w", "PurchaseRepo", "Could not resolve 409 supplier '${cust.name}': ${contactRes.errorBodyText()}")
                } else {
                    platformLog("w", "PurchaseRepo", "Failed to create supplier '${cust.name}' (HTTP ${contactRes.code()}): ${contactRes.errorBodyText()}")
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                platformLog("w", "PurchaseRepo", "Error resolving server contact for supplier '${cust.name}': ${e.message}")
            }
        }
        return null
    }

    suspend fun syncPendingPurchases(): Int {
        val api = apiService ?: return 0
        val pending = db.purchaseDao().getPendingSyncPurchases()
        var count = 0
        var transientFailures = 0
        var lastTransientError: String? = null
        for (p in pending) {
            try {
                val items = db.purchaseDao().getPurchaseItems(p.id)
                val serverContactId = resolveServerContactId(p.companyId, p.supplierId)
                if (serverContactId == null || serverContactId <= 0L) {
                    val hasLocalParty = db.customerDao().getCustomerById(p.supplierId) != null ||
                        db.supplierDao().getSupplierById(p.supplierId) != null
                    if (!hasLocalParty) {
                        platformLog("e", "PurchaseRepo", "Permanent rejection for purchase ${p.purchaseNumber}: missing local supplier #${p.supplierId}")
                        db.purchaseDao().updateSyncStatus(p.id, "FAILED")
                    } else {
                        platformLog("w", "PurchaseRepo", "Deferring sync for purchase ${p.purchaseNumber}: unresolved supplier contact ID")
                        transientFailures++
                        lastTransientError = "Unresolved supplier contact ID"
                    }
                    continue
                }
                if (items.isEmpty()) {
                    platformLog("e", "PurchaseRepo", "Permanent rejection for purchase ${p.purchaseNumber}: missing local line items (refusing to fabricate fake item)")
                    db.purchaseDao().updateSyncStatus(p.id, "FAILED")
                    continue
                }
                val finalItems = items.map {
                    val serverProdId = it.productId?.let { localId ->
                        db.productDao().getProductById(localId)?.serverProductId?.takeIf { sid -> sid > 0L }
                    }
                    com.digitalchopda.shared.network.ApiPurchaseItemRequest(
                        productId = serverProdId,
                        productName = it.productName,
                        quantity = it.quantity,
                        unitPrice = it.unitPrice,
                        gstRate = it.gstRate,
                        hsnCode = it.hsnCode
                    )
                }
                val offlinePaidAmount = when {
                    p.paymentStatus.equals("paid", ignoreCase = true) -> p.grandTotal
                    p.paidAmount > 0.0 -> p.paidAmount.coerceAtMost(p.grandTotal)
                    else -> 0.0
                }
                val req = com.digitalchopda.shared.network.ApiCreatePurchaseRequest(
                    contactId = serverContactId,
                    purchaseNumber = p.purchaseNumber,
                    supplierInvoiceNo = p.supplierInvoiceNo.ifBlank { p.vendorBillNumber },
                    paymentStatus = p.paymentStatus,
                    paymentMethod = normalizeServerPaymentMode(p.paymentMethod),
                    paidAmount = offlinePaidAmount,
                    treasuryAccountId = p.treasuryAccountId,
                    items = finalItems,
                    notes = p.notes,
                    godownId = p.godownId,
                    purchaseDate = com.digitalchopda.shared.platformFormatDate(p.purchaseDate, "yyyy-MM-dd"),
                    clientReferenceId = p.clientReferenceId
                )
                val res = api.createPurchase(req, businessIdOverride = p.companyId)
                if (res.isSuccessful && res.body() != null) {
                    val serverPur = res.body()!!
                    db.purchaseDao().markPurchaseSynced(
                        id = p.id,
                        serverId = serverPur.id,
                        syncStatus = "SYNCED",
                        purchaseNumber = serverPur.purchaseNumber
                    )
                    count++
                } else if (res.code() in 400..499 && res.code() !in listOf(401, 408, 429)) {
                    val errMsg = extractApiError(res.errorBodyText(), "Rejected by server (HTTP ${res.code()})")
                    platformLog("e", "PurchaseRepo", "Permanent rejection syncing purchase ${p.purchaseNumber} (HTTP ${res.code()}): $errMsg")
                    db.purchaseDao().updateSyncStatus(p.id, "FAILED")
                } else {
                    val errMsg = extractApiError(res.errorBodyText(), "HTTP ${res.code()}")
                    platformLog("w", "PurchaseRepo", "Transient failure syncing purchase ${p.purchaseNumber} (code=${res.code()}): $errMsg")
                    transientFailures++
                    lastTransientError = errMsg
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                platformLog("w", "PurchaseRepo", "Transient error syncing pending purchase ${p.purchaseNumber}: ${e.message}")
                transientFailures++
                lastTransientError = e.message
            }
        }
        if (transientFailures > 0) {
            throw IllegalStateException("Pending purchase sync deferred ($transientFailures failed: ${lastTransientError ?: "network unavailable"})")
        }
        return count
    }

    suspend fun syncPurchasesWithServer(
        companyId: Long,
        serverPurchases: List<com.digitalchopda.shared.network.ApiPurchaseDto>? = null,
        pruneMissing: Boolean = true
    ): Result<Int> {
        val api = apiService ?: return Result.success(0)
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            try {
                // 1. Flush local outbox first
                try {
                    syncPendingPurchases()
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (e: Exception) {
                    platformLog("w", "PurchaseRepo", "${"Outbox flush before purchases fetch had errors"}: ${e.message}")
                }

                val remotePurchases: List<com.digitalchopda.shared.network.ApiPurchaseDto> = if (serverPurchases != null) {
                    serverPurchases
                } else {
                    val res = api.getPurchases(limit = 200, lite = true)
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
                        if (existing?.syncStatus == "PENDING_SYNC") {
                            continue
                        }
                        val localSupplier = customersByServerId[p.contactId]
                            ?: db.customerDao().getCustomerByServerContactIdForCompany(companyId, p.contactId)
                            ?: if (p.contactId > 0L) {
                                val fallbackCust = CustomerEntity(
                                    companyId = companyId,
                                    name = p.supplierName?.takeIf { it.isNotBlank() } ?: "Supplier #${p.contactId}",
                                    phone = p.supplierPhone ?: "",
                                    partyType = "supplier",
                                    partyTag = "Supplier",
                                    serverContactId = p.contactId
                                )
                                val newCustId = db.customerDao().insertCustomer(fallbackCust)
                                fallbackCust.copy(id = newCustId)
                            } else null
                        val supplierId = localSupplier?.id ?: existing?.supplierId ?: 0L

                        val purchaseDateMillis = com.digitalchopda.shared.util.DateTimeUtils.parseIsoDateToMillis(p.purchaseDate)
                        val createdAtMillis = com.digitalchopda.shared.util.DateTimeUtils
                            .parseIsoDateToMillis(p.createdAt ?: p.purchaseDate)
                            .takeIf { it > 0L }
                            ?: existing?.createdAt
                            ?: currentEpochMillis()

                        val resolvedSupplierInv = p.supplierInvoiceNo?.takeIf { it.isNotBlank() }
                            ?: existing?.supplierInvoiceNo.orEmpty()

                        val purchaseEntity = (existing ?: PurchaseEntity(
                            companyId = companyId,
                            supplierId = supplierId,
                            purchaseNumber = p.purchaseNumber
                        )).copy(
                            companyId = companyId,
                            supplierId = supplierId,
                            purchaseNumber = p.purchaseNumber,
                            supplierInvoiceNo = resolvedSupplierInv,
                            vendorBillNumber = resolvedSupplierInv,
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
                            purchaseDate = purchaseDateMillis,
                            createdAt = createdAtMillis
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

                    val isTruncatedFastSync = remotePurchases.size >= 200
                    if (pruneMissing && !isTruncatedFastSync) {
                        for (sp in localPurchases) {
                            if (sp.companyId == companyId && sp.serverPurchaseId != null && sp.serverPurchaseId !in remoteServerIds) {
                                db.purchaseDao().deletePurchaseItems(sp.id)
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
                                db.purchaseDao().deletePurchaseItems(dup.id)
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

    var lastPurchasesPageHasMore: Boolean? = null
        private set

    suspend fun fetchPurchasesPage(
        companyId: Long,
        paymentStatus: String? = null,
        contactId: Long? = null,
        dateFrom: String? = null,
        dateTo: String? = null,
        query: String? = null,
        page: Int = 1,
        limit: Int = 50
    ): Result<List<Purchase>> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline"))
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            try {
                val res = api.getPurchases(
                    query = query,
                    paymentStatus = paymentStatus,
                    contactId = contactId,
                    dateFrom = dateFrom,
                    dateTo = dateTo,
                    page = page,
                    limit = limit,
                    lite = true
                )
                if (!res.isSuccessful || res.body() == null) {
                    return@withContext Result.failure(IllegalStateException("Failed to load purchases (${res.code()})"))
                }
                val customersByServerId = db.customerDao().getCustomersSync(companyId)
                    .filter { it.serverContactId != null }
                    .associateBy { it.serverContactId!! }
                val mapped = res.body()!!.filter { it.businessId == companyId }.map { p ->
                    val localSupp = customersByServerId[p.contactId]
                    Purchase(
                        id = 0L,
                        companyId = companyId,
                        supplierId = localSupp?.id ?: p.contactId,
                        purchaseNumber = p.purchaseNumber,
                        vendorBillNumber = p.supplierInvoiceNo.orEmpty(),
                        supplierInvoiceNo = p.supplierInvoiceNo.orEmpty(),
                        subtotal = p.subtotal,
                        taxAmount = p.taxAmount,
                        grandTotal = p.totalAmount,
                        paidAmount = p.paidAmount ?: 0.0,
                        paymentStatus = p.paymentStatus,
                        paymentMethod = p.paymentMethod ?: "cash",
                        notes = p.notes.orEmpty(),
                        godownId = p.godownId,
                        purchaseDate = DateTimeUtils.parseIsoDateToMillis(p.purchaseDate),
                        items = emptyList(),
                        serverPurchaseId = p.id,
                        syncStatus = "SYNCED",
                        createdAt = DateTimeUtils.parseIsoDateToMillis(p.createdAt ?: p.purchaseDate)
                            .takeIf { it > 0L } ?: currentEpochMillis()
                    )
                }
                lastPurchasesPageHasMore = res.header("X-Has-More")?.equals("true", ignoreCase = true)
                Result.success(mapped)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun ensurePurchaseCachedInRoom(companyId: Long, purchase: Purchase): Long {
        if (purchase.id > 0L) return purchase.id
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            val all = db.purchaseDao().getAllPurchasesSync(companyId)
            val existing = purchase.serverPurchaseId?.let { srvId -> all.firstOrNull { it.serverPurchaseId == srvId } }
                ?: all.firstOrNull { it.purchaseNumber == purchase.purchaseNumber }
            if (existing != null) existing.id
            else {
                db.purchaseDao().insertPurchase(
                    PurchaseEntity(
                        companyId = companyId,
                        supplierId = purchase.supplierId,
                        purchaseNumber = purchase.purchaseNumber,
                        supplierInvoiceNo = purchase.supplierInvoiceNo,
                        vendorBillNumber = purchase.vendorBillNumber,
                        subtotal = purchase.subtotal,
                        taxAmount = purchase.taxAmount,
                        grandTotal = purchase.grandTotal,
                        paidAmount = purchase.paidAmount,
                        paymentStatus = purchase.paymentStatus,
                        paymentMethod = purchase.paymentMethod,
                        notes = purchase.notes,
                        godownId = purchase.godownId,
                        syncStatus = "SYNCED",
                        serverPurchaseId = purchase.serverPurchaseId,
                        purchaseDate = purchase.purchaseDate,
                        createdAt = purchase.createdAt
                    )
                )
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
    suspend fun fetchDeliveryChallans(
        status: String? = null,
        query: String? = null,
        page: Int? = 1,
        limit: Int? = 50
    ): Result<List<com.digitalchopda.shared.network.ApiDeliveryChallanDto>> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline"))
        return try {
            val res = api.getDeliveryChallans(status = status, query = query, page = page, limit = limit)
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
    fun getPurchaseOrdersForSupplier(companyId: Long, supplierId: Long): Flow<List<PurchaseOrderEntity>> {
        return db.purchaseOrderDao().getOrdersForSupplier(companyId, supplierId)
    }

    suspend fun syncPurchaseOrders(
        companyId: Long = 1L,
        query: String? = null,
        page: Int? = 1,
        limit: Int? = 50
    ): Result<List<com.digitalchopda.shared.network.ApiPurchaseOrderDto>> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline"))
        return try {
            val res = api.getPurchaseOrders(query = query, page = page, limit = limit)
            if (res.isSuccessful && res.body() != null) {
                val remoteOrders = res.body()!!
                db.runInWriteTransaction {
                    val existingOrders = db.purchaseOrderDao().getAllOrdersSync(companyId)
                    val byServerId = existingOrders.filter { it.serverOrderId != null }.associateBy { it.serverOrderId!! }
                    val byNumber = existingOrders.associateBy { it.orderNumber }
                    val customersByServerId = db.customerDao().getCustomersSync(companyId)
                        .filter { it.serverContactId != null }
                        .associateBy { it.serverContactId!! }

                    for (po in remoteOrders) {
                        if (po.businessId != null && po.businessId != companyId) continue
                        val existing = byServerId[po.id] ?: byNumber[po.orderNumber]
                        val localSupplierId = customersByServerId[po.supplierId]?.id ?: po.supplierId
                        val entity = PurchaseOrderEntity(
                            id = existing?.id ?: 0L,
                            companyId = companyId,
                            supplierId = localSupplierId,
                            supplierName = po.supplierName ?: existing?.supplierName ?: "Supplier",
                            orderNumber = po.orderNumber.ifBlank { "PO-${po.id}" },
                            orderDate = DateTimeUtils.parseIsoDateToMillis(po.orderDate),
                            expectedDate = po.expectedDate?.let { DateTimeUtils.parseIsoDateToMillis(it) },
                            subtotal = po.subtotal,
                            taxAmount = po.taxAmount,
                            totalAmount = po.totalAmount,
                            status = po.status,
                            notes = po.notes,
                            godownId = po.godownId,
                            clientReferenceId = existing?.clientReferenceId ?: generateUuid(),
                            syncStatus = "SYNCED",
                            serverOrderId = po.id,
                            createdAt = existing?.createdAt ?: DateTimeUtils.parseIsoDateToMillis(po.createdAt ?: po.orderDate)
                        )
                        val localId = if (existing != null) {
                            db.purchaseOrderDao().updateOrder(entity)
                            existing.id
                        } else {
                            db.purchaseOrderDao().insertOrder(entity)
                        }
                        val remoteItems = po.items.orEmpty()
                        if (remoteItems.isNotEmpty()) {
                            db.purchaseOrderDao().deleteOrderItems(localId)
                            db.purchaseOrderDao().insertOrderItems(
                                remoteItems.map { itRow ->
                                    PurchaseOrderItemEntity(
                                        purchaseOrderId = localId,
                                        productName = itRow.description,
                                        quantity = itRow.quantity,
                                        unitPrice = itRow.unitPrice,
                                        gstRate = itRow.gstRate,
                                        taxAmount = itRow.taxAmount,
                                        totalAmount = itRow.totalAmount,
                                        receivedQuantity = itRow.receivedQuantity ?: 0.0,
                                        hsnCode = itRow.hsnCode
                                    )
                                }
                            )
                        }
                    }
                }
                Result.success(remoteOrders)
            } else {
                Result.failure(IllegalStateException("Failed to load POs (${res.code()})"))
            }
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
            val normalized = status.trim().lowercase()
            val res = api.updatePurchaseOrderStatus(poId, normalized)
            val env = res.body()
            val updatedOrder = env?.order?.let { ord ->
                if (ord.items.isNullOrEmpty() && env.items.isNotEmpty()) ord.copy(items = env.items) else ord
            }
            if (res.isSuccessful && updatedOrder != null) {
                db.purchaseOrderDao().getOrderByServerId(poId)?.let { localPo ->
                    db.purchaseOrderDao().updateOrderStatus(localPo.id, updatedOrder.status)
                }
                Result.success(updatedOrder)
            } else {
                Result.failure(IllegalStateException(extractApiError(res.errorBodyText(), "PO update failed (${res.code()})")))
            }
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
            val resolved = res.body()?.resolvePurchaseDto(request)
            if (res.isSuccessful && resolved != null) Result.success(resolved)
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
        val localPur = db.purchaseDao().getPurchaseById(localOrServerPurchaseId)
            ?: db.purchaseDao().getPurchaseByServerId(localOrServerPurchaseId)

        // Unsynced offline bill: reverse local stock & supplier balance cleanly without server round-trip
        if (localPur != null && (localPur.serverPurchaseId == null || localPur.serverPurchaseId <= 0L)) {
            return try {
                db.runInWriteTransaction {
                    val oldItems = db.purchaseDao().getPurchaseItems(localPur.id).map { it.toDomain() }
                    for (old in oldItems) {
                        adjustLocalProductAndGodownStock(
                            companyId = localPur.companyId,
                            item = old,
                            quantityDelta = -old.quantity,
                            godownId = localPur.godownId,
                            purchaseNumber = localPur.purchaseNumber,
                            reason = "Deleted Unsynced Purchase (${localPur.purchaseNumber})",
                            notes = "Offline bill deleted before sync"
                        )
                    }
                    val unpaid = (localPur.grandTotal - localPur.paidAmount).coerceAtLeast(0.0)
                    if (unpaid > 0.001) {
                        val cust = db.customerDao().getCustomerById(localPur.supplierId)
                        if (cust != null) db.customerDao().updateBalance(localPur.supplierId, unpaid)
                        else db.supplierDao().updateBalance(localPur.supplierId, -unpaid)
                    }
                    db.purchaseDao().deletePurchaseItems(localPur.id)
                    db.purchaseDao().deletePurchase(localPur.id)
                }
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to delete purchase"))
        return try {
            val serverId = localPur?.serverPurchaseId ?: localOrServerPurchaseId
            val payload = if (!paymentAction.isNullOrBlank()) mapOf("payment_action" to paymentAction) else emptyMap()
            val res = api.deletePurchaseWithAction(serverId, payload.toJsonElementMap())
            if (res.isSuccessful) {
                if (localPur != null) {
                    db.runInWriteTransaction {
                        db.purchaseDao().deletePurchaseItems(localPur.id)
                        db.purchaseDao().deletePurchase(localPur.id)
                    }
                }
                Result.success(Unit)
            } else {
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

    suspend fun downloadPurchasePdf(serverOrLocalId: Long, filename: String): String? {
        val api = apiService ?: return null
        val serverId = getServerPurchaseId(serverOrLocalId)
        val res = api.getPurchasePdf(serverId)
        val bytes = res.bytesData ?: return null
        return pdfStorage?.writeTempPdf("purchases", filename, bytes)
    }

    suspend fun downloadPurchaseOrderPdf(serverOrderId: Long, filename: String): String? {
        val api = apiService ?: return null
        val res = api.getPurchaseOrderPdf(serverOrderId)
        val bytes = res.bytesData ?: return null
        return pdfStorage?.writeTempPdf("purchase_orders", filename, bytes)
    }

    suspend fun downloadDebitNotePdf(serverDebitNoteId: Long, filename: String): String? {
        val api = apiService ?: return null
        val res = api.getDebitNotePdf(serverDebitNoteId)
        val bytes = res.bytesData ?: return null
        return pdfStorage?.writeTempPdf("debit_notes", filename, bytes)
    }

    // --- Debit Notes & Purchase Payments ---
    suspend fun syncDebitNotes(
        companyId: Long = 1L,
        query: String? = null,
        page: Int? = 1,
        limit: Int? = 50,
        lite: Boolean = true
    ): Result<List<com.digitalchopda.shared.network.ApiDebitNoteDto>> {
        val api = apiService ?: return Result.failure(IllegalStateException("Offline"))
        return try {
            val res = api.getDebitNotes(query = query, page = page, limit = limit, lite = lite)
            if (res.isSuccessful && res.body() != null) {
                val remoteNotes = res.body()!!
                db.runInWriteTransaction {
                    val existingNotes = db.debitNoteDao().getAllDebitNotesSync(companyId)
                    val byServerId = existingNotes.filter { it.serverDebitNoteId != null }.associateBy { it.serverDebitNoteId!! }
                    val byNumber = existingNotes.associateBy { it.debitNoteNumber }
                    val customersByServerId = db.customerDao().getCustomersSync(companyId)
                        .filter { it.serverContactId != null }
                        .associateBy { it.serverContactId!! }

                    for (dn in remoteNotes) {
                        if (dn.businessId != null && dn.businessId != companyId) continue
                        val existing = byServerId[dn.id] ?: byNumber[dn.debitNoteNumber]
                        val localSupplierId = customersByServerId[dn.supplierId]?.id ?: dn.supplierId
                        val entity = DebitNoteEntity(
                            id = existing?.id ?: 0L,
                            companyId = companyId,
                            supplierId = localSupplierId,
                            supplierName = dn.supplierName ?: existing?.supplierName ?: "Supplier",
                            purchaseId = dn.purchaseId,
                            originalPurchaseNumber = dn.originalPurchaseNumber ?: "",
                            debitNoteNumber = dn.debitNoteNumber,
                            debitNoteDate = DateTimeUtils.parseIsoDateToMillis(dn.debitNoteDate),
                            subtotal = dn.subtotal,
                            taxAmount = dn.taxAmount,
                            totalAmount = dn.totalAmount,
                            balanceRemaining = dn.balanceRemaining,
                            reason = dn.reason ?: "Purchase Return",
                            status = dn.status,
                            itemsSummary = dn.itemsSummary ?: "",
                            godownId = dn.godownId,
                            clientReferenceId = existing?.clientReferenceId ?: generateUuid(),
                            syncStatus = "SYNCED",
                            serverDebitNoteId = dn.id,
                            createdAt = existing?.createdAt ?: DateTimeUtils.parseIsoDateToMillis(dn.createdAt ?: dn.debitNoteDate)
                        )
                        val localId = if (existing != null) {
                            db.debitNoteDao().updateDebitNote(entity)
                            existing.id
                        } else {
                            db.debitNoteDao().insertDebitNote(entity)
                        }
                        val remoteItems = dn.items.orEmpty()
                        if (remoteItems.isNotEmpty()) {
                            db.debitNoteDao().deleteDebitNoteItems(localId)
                            db.debitNoteDao().insertDebitNoteItems(
                                remoteItems.map { itRow ->
                                    DebitNoteItemEntity(
                                        debitNoteId = localId,
                                        productName = itRow.description,
                                        quantity = itRow.quantity,
                                        unitPrice = itRow.unitPrice,
                                        gstRate = itRow.gstRate,
                                        taxAmount = itRow.taxAmount,
                                        totalAmount = itRow.totalAmount,
                                        hsnCode = itRow.hsnCode
                                    )
                                }
                            )
                        }
                    }
                }
                Result.success(remoteNotes)
            } else {
                Result.failure(IllegalStateException("Failed to load debit notes (${res.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getPurchaseReturnableItems(
        companyId: Long,
        localOrServerPurchaseId: Long
    ): Result<ApiPurchaseReturnableResponse> {
        val localPur = db.purchaseDao().getPurchaseById(localOrServerPurchaseId)
        val serverId = localPur?.serverPurchaseId ?: localOrServerPurchaseId
        if (apiService != null && serverId > 0L) {
            try {
                val res = apiService.getPurchaseReturnableItems(serverId)
                if (res.isSuccessful && res.body() != null) {
                    return Result.success(res.body()!!)
                }
            } catch (_: Exception) {}
        }

        // Local fallback when offline or un-synced purchase
        val pur = localPur ?: return Result.failure(IllegalStateException("Purchase bill not found"))
        val items = db.purchaseDao().getPurchaseItems(pur.id)
        val priorDns = db.debitNoteDao().getDebitNotesForPurchase(companyId, pur.serverPurchaseId ?: pur.id)
        val returnedByName = mutableMapOf<String, Double>()
        var priorDebitedAmount = 0.0
        for (dn in priorDns) {
            priorDebitedAmount += dn.totalAmount
            for (dnItem in db.debitNoteDao().getDebitNoteItems(dn.id)) {
                val key = dnItem.productName.trim().lowercase()
                returnedByName[key] = (returnedByName[key] ?: 0.0) + dnItem.quantity
            }
        }
        val remPool = returnedByName.toMutableMap()
        val mapped = items.map { item ->
            val key = item.productName.trim().lowercase()
            val pool = remPool[key] ?: 0.0
            val returnedForRow = minOf(item.quantity, pool)
            remPool[key] = (pool - returnedForRow).coerceAtLeast(0.0)
            val remQty = (item.quantity - returnedForRow).coerceAtLeast(0.0)
            ApiPurchaseReturnableItemDto(
                id = item.id,
                productName = item.productName,
                hsnCode = item.hsnCode,
                unitPrice = item.unitPrice,
                gstRate = item.gstRate,
                quantity = item.quantity,
                purchasedQuantity = item.quantity,
                returnedQuantity = returnedForRow,
                remainingReturnableQuantity = remQty
            )
        }
        val maxReturnableAmount = (pur.grandTotal - priorDebitedAmount).coerceAtLeast(0.0)
        return Result.success(
            ApiPurchaseReturnableResponse(
                purchase = null,
                priorDebitedAmount = priorDebitedAmount,
                maxReturnableAmount = maxReturnableAmount,
                items = mapped
            )
        )
    }

    suspend fun createDebitNoteRemote(
        companyId: Long,
        supplierId: Long,
        reason: String,
        originalBillNo: String?,
        items: List<com.digitalchopda.shared.network.ApiCreateDebitNoteItemRequest>,
        godownId: Long? = null,
        purchaseId: Long? = null,
        type: String = if (purchaseId != null) "purchase_return" else "debit_note",
        notes: String? = null,
        clientReferenceId: String? = null
    ): Result<com.digitalchopda.shared.network.ApiDebitNoteDto> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to issue debit note"))
        return try {
            val serverContactId = resolveServerContactId(companyId, supplierId)
                ?: return Result.failure(IllegalStateException("Supplier not resolved on server"))
            val serverPurchaseId = if (purchaseId != null) getServerPurchaseId(purchaseId) else null
            val res = api.createDebitNote(
                com.digitalchopda.shared.network.ApiCreateDebitNoteRequest(
                    contactId = serverContactId,
                    purchaseId = serverPurchaseId,
                    originalBillNo = originalBillNo?.ifBlank { null },
                    type = type,
                    reason = reason.ifBlank { "Purchase Return" },
                    notes = notes?.ifBlank { null },
                    items = items,
                    godownId = godownId,
                    clientReferenceId = clientReferenceId?.ifBlank { null } ?: com.digitalchopda.shared.generateUuid()
                )
            )
            val env = res.body()
            val createdDn = env?.debitNote?.let { dn ->
                if (dn.items.isNullOrEmpty() && env.items.isNotEmpty()) dn.copy(items = env.items) else dn
            }
            if (res.isSuccessful && createdDn != null) {
                try {
                    syncDebitNotes(companyId)
                    if (type == "purchase_return") {
                        syncPurchasesWithServer(companyId)
                    }
                } catch (_: Exception) {}
                Result.success(createdDn)
            } else {
                Result.failure(IllegalStateException(extractApiError(res.errorBodyText(), "Failed to create debit note (${res.code()})")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteDebitNoteRemote(companyId: Long, serverOrLocalId: Long): Result<Unit> {
        val api = apiService ?: return Result.failure(IllegalStateException("Connect online to delete debit note"))
        return try {
            val local = db.debitNoteDao().getDebitNoteById(serverOrLocalId)
                ?: db.debitNoteDao().getDebitNoteByServerId(serverOrLocalId)
            val serverId = local?.serverDebitNoteId ?: serverOrLocalId
            val res = api.deleteDebitNote(serverId)
            if (res.isSuccessful) {
                if (local != null) {
                    db.runInWriteTransaction {
                        db.debitNoteDao().deleteDebitNoteItems(local.id)
                        db.debitNoteDao().deleteDebitNote(local.id)
                    }
                }
                try { syncPurchasesWithServer(companyId) } catch (_: Exception) {}
                Result.success(Unit)
            } else {
                val errMsg = extractApiError(res.errorBodyText(), "Cannot delete debit note (HTTP ${res.code()})")
                Result.failure(IllegalStateException(errMsg))
            }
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
                        ),
                        businessIdOverride = existing.companyId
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
