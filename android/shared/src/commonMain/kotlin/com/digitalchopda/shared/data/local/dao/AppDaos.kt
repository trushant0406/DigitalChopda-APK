package com.digitalchopda.shared.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.digitalchopda.shared.data.local.entity.CompanyEntity
import com.digitalchopda.shared.data.local.entity.CreditNoteEntity
import com.digitalchopda.shared.data.local.entity.CustomerEntity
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
import com.digitalchopda.shared.data.local.entity.SupplierEntity
import com.digitalchopda.shared.data.local.entity.OutboxEntity
import com.digitalchopda.shared.data.local.entity.BatchEntity
import com.digitalchopda.shared.data.local.entity.DeliveryChallanEntity
import com.digitalchopda.shared.data.local.entity.PurchaseOrderEntity
import com.digitalchopda.shared.data.local.entity.PurchaseOrderItemEntity
import com.digitalchopda.shared.data.local.entity.DebitNoteEntity
import com.digitalchopda.shared.data.local.entity.DebitNoteItemEntity
import com.digitalchopda.shared.currentEpochMillis
import com.digitalchopda.shared.data.local.entity.ExpenseEntity
import com.digitalchopda.shared.data.local.entity.GodownEntity
import com.digitalchopda.shared.data.local.entity.GodownStockEntity
import com.digitalchopda.shared.data.local.entity.StockTransferEntity
import com.digitalchopda.shared.data.local.entity.TreasuryAccountEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CompanyDao {
    @Query("SELECT * FROM companies ORDER BY id ASC")
    fun getAllCompanies(): Flow<List<CompanyEntity>>

    @Query("SELECT * FROM companies ORDER BY id ASC")
    suspend fun getAllCompaniesSync(): List<CompanyEntity>

    @Query("SELECT * FROM companies WHERE isActive = 1 LIMIT 1")
    suspend fun getActiveCompany(): CompanyEntity?

    @Query("SELECT * FROM companies WHERE isActive = 1 LIMIT 1")
    fun getActiveCompanyFlow(): Flow<CompanyEntity?>

    @Query("SELECT * FROM companies WHERE id = :id")
    suspend fun getCompanyById(id: Long): CompanyEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompany(company: CompanyEntity): Long

    @Update
    suspend fun updateCompany(company: CompanyEntity)

    @Query("UPDATE companies SET isActive = 0")
    suspend fun deactivateAll()

    @Query("UPDATE companies SET isActive = 1 WHERE id = :id")
    suspend fun setActiveCompany(id: Long)

    @Query("SELECT COUNT(*) FROM companies")
    suspend fun getCompanyCount(): Int

    @Query("UPDATE companies SET isExpired = :isExpired WHERE id = :id")
    suspend fun updateExpiredStatus(id: Long, isExpired: Boolean)

    @Query("DELETE FROM companies WHERE id = :id")
    suspend fun deleteCompanyById(id: Long)
}

@Dao
interface LeaseDao {
    @Query("SELECT * FROM sequence_leases WHERE companyId = :companyId ORDER BY id DESC LIMIT 1")
    suspend fun getActiveLease(companyId: Long): LeaseEntity?

    @Query("DELETE FROM sequence_leases WHERE companyId = :companyId")
    suspend fun deleteLeasesForCompany(companyId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateLease(lease: LeaseEntity): Long

    @Update
    suspend fun updateLease(lease: LeaseEntity)
}

@Dao
interface InvoiceDao {
    @Query("SELECT * FROM invoices WHERE companyId = :companyId ORDER BY createdAt DESC, COALESCE(serverOrderId, 9223372036854775807) DESC, id DESC")
    fun getInvoicesForCompany(companyId: Long): Flow<List<InvoiceEntity>>

    @Query("SELECT * FROM invoices WHERE companyId = :companyId ORDER BY createdAt DESC, COALESCE(serverOrderId, 9223372036854775807) DESC, id DESC LIMIT :limit")
    fun getRecentInvoicesFlow(companyId: Long, limit: Int = 250): Flow<List<InvoiceEntity>>

    @Query(
        "SELECT * FROM invoices WHERE companyId = :companyId AND (" +
            "(TRIM(:name) != '' AND TRIM(customerName) = TRIM(:name) COLLATE NOCASE) OR " +
            "(TRIM(:phone) != '' AND TRIM(customerPhone) != '' AND (" +
            "customerPhone = :phone OR (" +
            "LENGTH(REPLACE(REPLACE(REPLACE(customerPhone, ' ', ''), '-', ''), '+91', '')) >= 10 AND " +
            "LENGTH(REPLACE(REPLACE(REPLACE(:phone, ' ', ''), '-', ''), '+91', '')) >= 10 AND " +
            "SUBSTR(REPLACE(REPLACE(REPLACE(customerPhone, ' ', ''), '-', ''), '+91', ''), -10) = SUBSTR(REPLACE(REPLACE(REPLACE(:phone, ' ', ''), '-', ''), '+91', ''), -10)" +
            ")))" +
            ") ORDER BY createdAt DESC, COALESCE(serverOrderId, 9223372036854775807) DESC, id DESC"
    )
    fun getInvoicesForCustomer(companyId: Long, phone: String, name: String): Flow<List<InvoiceEntity>>

    @Query("SELECT * FROM invoices WHERE companyId = :companyId ORDER BY createdAt DESC, COALESCE(serverOrderId, 9223372036854775807) DESC, id DESC LIMIT :limit")
    suspend fun getRecentInvoices(companyId: Long, limit: Int = 10): List<InvoiceEntity>

    @Query("SELECT * FROM invoices WHERE id = :id LIMIT 1")
    suspend fun getInvoiceById(id: Long): InvoiceEntity?

    @Query("SELECT * FROM invoices WHERE companyId = :companyId AND TRIM(invoiceNumber) = TRIM(:invoiceNumber) COLLATE NOCASE LIMIT 1")
    suspend fun getInvoiceByNumber(companyId: Long, invoiceNumber: String): InvoiceEntity?

    @Query("SELECT * FROM invoices WHERE serverOrderId = :serverOrderId LIMIT 1")
    suspend fun getInvoiceByServerOrderId(serverOrderId: Long): InvoiceEntity?

    @Query("SELECT COUNT(*) FROM invoices WHERE companyId = :companyId AND UPPER(COALESCE(status, '')) NOT IN ('VOID', 'VOIDED', 'CANCELLED', 'CANCELED', 'DRAFT')")
    suspend fun getInvoiceCount(companyId: Long): Int

    @Query(
        "SELECT COALESCE((SELECT SUM(grandTotal) FROM invoices WHERE companyId = :companyId AND UPPER(COALESCE(status, '')) NOT IN ('VOID', 'VOIDED', 'CANCELLED', 'CANCELED', 'DRAFT')), 0.0) - " +
            "COALESCE((SELECT SUM(totalAmount) FROM credit_notes WHERE companyId = :companyId AND UPPER(COALESCE(status, '')) NOT IN ('VOID', 'VOIDED', 'CANCELLED', 'CANCELED')), 0.0)"
    )
    suspend fun getTotalSales(companyId: Long): Double?

    @Query("SELECT * FROM invoices WHERE companyId = :companyId")
    suspend fun getAllInvoicesSync(companyId: Long): List<InvoiceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoice(invoice: InvoiceEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAllInvoices(invoices: List<InvoiceEntity>): List<Long>

    @Update
    suspend fun updateInvoice(invoice: InvoiceEntity)

    @Query("UPDATE invoices SET syncStatus = :syncStatus WHERE id = :id")
    suspend fun updateSyncStatus(id: Long, syncStatus: String)

    @Query("UPDATE invoices SET invoiceNumber = :invoiceNumber, syncStatus = :syncStatus, syncError = :syncError WHERE id = :id")
    suspend fun updateInvoiceNumberAndSyncStatus(id: Long, invoiceNumber: String, syncStatus: String, syncError: String? = null)

    @Query("UPDATE invoices SET syncStatus = :syncStatus, syncError = :syncError WHERE id = :id")
    suspend fun updateSyncStatusAndError(id: Long, syncStatus: String, syncError: String?)

    @Query("UPDATE invoices SET serverOrderId = :serverOrderId, syncStatus = :syncStatus, syncError = NULL WHERE id = :id")
    suspend fun updateServerOrderIdAndSyncStatus(id: Long, serverOrderId: Long, syncStatus: String)

    @Query(
        "SELECT * FROM invoices WHERE companyId = :companyId AND UPPER(COALESCE(status, '')) NOT IN ('PAID', 'VOID', 'VOIDED', 'CANCELLED', 'CANCELED', 'DRAFT') AND (" +
            "(TRIM(:name) != '' AND TRIM(customerName) = TRIM(:name) COLLATE NOCASE) OR " +
            "(TRIM(:phone) != '' AND TRIM(customerPhone) != '' AND (" +
            "customerPhone = :phone OR (" +
            "LENGTH(REPLACE(REPLACE(REPLACE(customerPhone, ' ', ''), '-', ''), '+91', '')) >= 10 AND " +
            "LENGTH(REPLACE(REPLACE(REPLACE(:phone, ' ', ''), '-', ''), '+91', '')) >= 10 AND " +
            "SUBSTR(REPLACE(REPLACE(REPLACE(customerPhone, ' ', ''), '-', ''), '+91', ''), -10) = SUBSTR(REPLACE(REPLACE(REPLACE(:phone, ' ', ''), '-', ''), '+91', ''), -10)" +
            ")))" +
            ") ORDER BY id ASC"
    )
    fun getUnpaidInvoicesForCustomer(companyId: Long, phone: String, name: String): Flow<List<InvoiceEntity>>

    @Query(
        "SELECT * FROM invoices WHERE companyId = :companyId AND UPPER(COALESCE(status, '')) NOT IN ('PAID', 'VOID', 'VOIDED', 'CANCELLED', 'CANCELED', 'DRAFT') AND (" +
            "(TRIM(:name) != '' AND TRIM(customerName) = TRIM(:name) COLLATE NOCASE) OR " +
            "(TRIM(:phone) != '' AND TRIM(customerPhone) != '' AND (" +
            "customerPhone = :phone OR (" +
            "LENGTH(REPLACE(REPLACE(REPLACE(customerPhone, ' ', ''), '-', ''), '+91', '')) >= 10 AND " +
            "LENGTH(REPLACE(REPLACE(REPLACE(:phone, ' ', ''), '-', ''), '+91', '')) >= 10 AND " +
            "SUBSTR(REPLACE(REPLACE(REPLACE(customerPhone, ' ', ''), '-', ''), '+91', ''), -10) = SUBSTR(REPLACE(REPLACE(REPLACE(:phone, ' ', ''), '-', ''), '+91', ''), -10)" +
            ")))" +
            ") ORDER BY id ASC"
    )
    suspend fun getUnpaidInvoicesForCustomerSync(companyId: Long, phone: String, name: String): List<InvoiceEntity>

    @Query("UPDATE invoices SET paidAmount = :paidAmount, status = :status WHERE id = :id")
    suspend fun updatePaidAmountAndStatus(id: Long, paidAmount: Double, status: String)

    @Query("UPDATE invoices SET fulfillmentStatus = :fulfillmentStatus WHERE id = :id")
    suspend fun updateFulfillmentStatus(id: Long, fulfillmentStatus: String)

    @Query("SELECT * FROM invoices WHERE syncStatus IN ('PENDING_SYNC', 'SYNCING')")
    suspend fun getPendingSyncInvoices(): List<InvoiceEntity>

    @Query("SELECT COUNT(*) FROM invoices WHERE syncStatus IN ('PENDING_SYNC', 'SYNCING', 'FAILED')")
    fun observePendingSyncInvoiceCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM invoices WHERE companyId = :companyId AND syncStatus IN ('PENDING_SYNC', 'SYNCING', 'FAILED')")
    fun observePendingSyncInvoiceCountForCompany(companyId: Long): Flow<Int>

    @Query("UPDATE invoices SET whatsappSentCount = whatsappSentCount + 1, lastWhatsappSentAt = :timestamp WHERE id = :id")
    suspend fun updateWhatsAppSent(id: Long, timestamp: Long)

    @Query("UPDATE invoices SET syncAttempts = syncAttempts + 1 WHERE id = :id")
    suspend fun incrementSyncAttempts(id: Long)

    @Query("DELETE FROM invoices WHERE id = :id")
    suspend fun deleteInvoice(id: Long)

    @Query("DELETE FROM invoices WHERE companyId = :companyId AND serverOrderId IN (:serverIds)")
    suspend fun deleteInvoicesByServerIds(companyId: Long, serverIds: List<Long>)
}

@Dao
interface PaymentDao {
    @Query("SELECT * FROM payments WHERE companyId = :companyId AND isVoid = 0 ORDER BY createdAt DESC, COALESCE(serverPaymentId, 9223372036854775807) DESC, id DESC")
    fun getPaymentsForCompany(companyId: Long): Flow<List<PaymentEntity>>

    @Query("SELECT * FROM payments WHERE companyId = :companyId AND isVoid = 0 ORDER BY createdAt DESC, COALESCE(serverPaymentId, 9223372036854775807) DESC, id DESC LIMIT :limit")
    fun getRecentPaymentsForCompany(companyId: Long, limit: Int = 250): Flow<List<PaymentEntity>>

    @Query("SELECT * FROM payments WHERE companyId = :companyId")
    suspend fun getPaymentsSync(companyId: Long): List<PaymentEntity>

    @Query("SELECT * FROM payments WHERE serverPaymentId = :serverPaymentId LIMIT 1")
    suspend fun getPaymentByServerId(serverPaymentId: Long): PaymentEntity?

    @Query(
        "SELECT * FROM payments WHERE companyId = :companyId AND isVoid = 0 AND (" +
            "customerId = :customerId OR " +
            "(TRIM(:name) != '' AND TRIM(customerName) = TRIM(:name) COLLATE NOCASE) OR " +
            "(TRIM(:phone) != '' AND TRIM(customerPhone) != '' AND (" +
            "customerPhone = :phone OR (" +
            "LENGTH(REPLACE(REPLACE(REPLACE(customerPhone, ' ', ''), '-', ''), '+91', '')) >= 10 AND " +
            "LENGTH(REPLACE(REPLACE(REPLACE(:phone, ' ', ''), '-', ''), '+91', '')) >= 10 AND " +
            "SUBSTR(REPLACE(REPLACE(REPLACE(customerPhone, ' ', ''), '-', ''), '+91', ''), -10) = SUBSTR(REPLACE(REPLACE(REPLACE(:phone, ' ', ''), '-', ''), '+91', ''), -10)" +
            ")))" +
            ") ORDER BY createdAt DESC, COALESCE(serverPaymentId, 9223372036854775807) DESC, id DESC"
    )
    fun getPaymentsForParty(companyId: Long, customerId: Long, phone: String, name: String): Flow<List<PaymentEntity>>

    @Query("SELECT * FROM payments WHERE companyId = :companyId AND isVoid = 0 AND ((TRIM(:phone) != '' AND customerPhone = :phone) OR (TRIM(:phone) = '' AND TRIM(:name) != '' AND customerName = :name)) ORDER BY createdAt DESC, COALESCE(serverPaymentId, 9223372036854775807) DESC, id DESC")
    fun getPaymentsForParty(companyId: Long, phone: String, name: String): Flow<List<PaymentEntity>>

    @Query("SELECT * FROM payments WHERE invoiceId = :invoiceId AND isVoid = 0 ORDER BY id ASC")
    fun getPaymentsForInvoice(invoiceId: Long): Flow<List<PaymentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: PaymentEntity): Long

    @Query("SELECT * FROM payments WHERE syncStatus = 'PENDING_SYNC'")
    suspend fun getPendingSyncPayments(): List<PaymentEntity>

    @Query("SELECT COUNT(*) FROM payments WHERE syncStatus = 'PENDING_SYNC'")
    fun observePendingSyncPaymentCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM payments WHERE companyId = :companyId AND syncStatus = 'PENDING_SYNC'")
    fun observePendingSyncPaymentCountForCompany(companyId: Long): Flow<Int>

    @Query("UPDATE payments SET syncStatus = :syncStatus, serverPaymentId = :serverId, receiptNumber = :receiptNumber WHERE id = :id")
    suspend fun markSynced(id: Long, serverId: Long, receiptNumber: String, syncStatus: String = "SYNCED")

    @Query("UPDATE payments SET amount = :amount, paymentMode = :paymentMode, receiptNumber = COALESCE(:receiptNumber, receiptNumber), referenceNo = :referenceNo, notes = :notes WHERE serverPaymentId = :serverPaymentId")
    suspend fun updateLocalPaymentByServerId(serverPaymentId: Long, amount: Double, paymentMode: String, receiptNumber: String?, referenceNo: String?, notes: String?)

    @Query("UPDATE payments SET syncStatus = :syncStatus WHERE id = :id")
    suspend fun updateSyncStatus(id: Long, syncStatus: String)

    @Query("SELECT * FROM payments WHERE id = :id LIMIT 1")
    suspend fun getPaymentById(id: Long): PaymentEntity?

    @Query("DELETE FROM payments WHERE id = :id")
    suspend fun deletePayment(id: Long)

    @Query("DELETE FROM payments WHERE companyId = :companyId AND serverPaymentId IN (:serverIds)")
    suspend fun deletePaymentsByServerIds(companyId: Long, serverIds: List<Long>)
}

@Dao
interface ItemDao {
    @Query("SELECT * FROM inventory_items WHERE companyId = :companyId ORDER BY itemName ASC")
    fun getItemsForCompany(companyId: Long): Flow<List<ItemEntity>>

    @Query("SELECT * FROM inventory_items WHERE companyId = :companyId AND quantity <= minStockThreshold")
    fun getLowStockItems(companyId: Long): Flow<List<ItemEntity>>

    @Query("SELECT * FROM inventory_items WHERE id = :id")
    suspend fun getItemById(id: Long): ItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: ItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<ItemEntity>): List<Long>

    @Transaction
    suspend fun upsertItemsBatch(items: List<ItemEntity>, chunkSize: Int = 100) {
        items.chunked(chunkSize).forEach { chunk ->
            insertItems(chunk)
        }
    }

    @Update
    suspend fun updateItem(item: ItemEntity)

    @Query("UPDATE inventory_items SET quantity = :quantity, version = :version, lastUpdated = :lastUpdated WHERE id = :id")
    suspend fun updateStockQuantityAndVersion(id: Long, quantity: Int, version: Int, lastUpdated: Long)
}

@Dao
interface LeadDao {
    @Query("SELECT * FROM leads WHERE companyId = :companyId ORDER BY followUpTimestamp ASC")
    fun getLeadsForCompany(companyId: Long): Flow<List<LeadEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLead(lead: LeadEntity): Long

    @Update
    suspend fun updateLead(lead: LeadEntity)
}

@Dao
interface CustomerDao {
    @Query("SELECT * FROM customers WHERE companyId = :companyId ORDER BY name ASC")
    fun getCustomersForCompany(companyId: Long): Flow<List<CustomerEntity>>

    @Query("SELECT * FROM customers WHERE companyId = :companyId ORDER BY name ASC LIMIT :limit")
    fun getRecentCustomersForCompany(companyId: Long, limit: Int = 250): Flow<List<CustomerEntity>>

    @Query("SELECT * FROM customers WHERE id = :id")
    suspend fun getCustomerById(id: Long): CustomerEntity?

    @Query("SELECT * FROM customers WHERE id = :id")
    fun getCustomerByIdFlow(id: Long): Flow<CustomerEntity?>

    @Query("SELECT * FROM customers WHERE id = :id OR serverContactId = :id ORDER BY CASE WHEN id = :id THEN 0 ELSE 1 END LIMIT 1")
    fun getCustomerByIdOrServerIdFlow(id: Long): Flow<CustomerEntity?>

    @Query("SELECT * FROM customers WHERE id = :id OR serverContactId = :id ORDER BY CASE WHEN id = :id THEN 0 ELSE 1 END LIMIT 1")
    suspend fun getCustomerByIdOrServerId(id: Long): CustomerEntity?

    @Query("SELECT * FROM customers WHERE companyId = :companyId AND phone = :phone LIMIT 1")
    suspend fun getCustomerByPhone(companyId: Long, phone: String): CustomerEntity?

    @Query("SELECT * FROM customers WHERE companyId = :companyId AND phone = :phone AND LOWER(TRIM(name)) = LOWER(TRIM(:name)) LIMIT 1")
    suspend fun getCustomerByNameAndPhone(companyId: Long, name: String, phone: String): CustomerEntity?

    suspend fun resolveCustomer(companyId: Long, name: String, phone: String): CustomerEntity? {
        if (name.isNotBlank() && phone.isNotBlank()) {
            getCustomerByNameAndPhone(companyId, name, phone)?.let { return it }
        }
        if (phone.isNotBlank()) {
            return getCustomerByPhone(companyId, phone)
        }
        return null
    }

    @Query("SELECT * FROM customers WHERE companyId = :companyId AND phone = :phone")
    suspend fun getCustomersByPhone(companyId: Long, phone: String): List<CustomerEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomer(customer: CustomerEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAllCustomers(customers: List<CustomerEntity>): List<Long>

    @Update
    suspend fun updateCustomer(customer: CustomerEntity)

    @Query("UPDATE customers SET balance = balance + :delta WHERE id = :id")
    suspend fun updateBalance(id: Long, delta: Double)

    @Query("UPDATE customers SET leadPriority = :priority, expectedDealValue = :expectedDealValue, leadNotes = :notes, nextFollowUpDate = :followUpDate WHERE id = :id")
    suspend fun updateLeadInfo(id: Long, priority: String, expectedDealValue: Double, notes: String, followUpDate: Long?)

    @Query("UPDATE customers SET creditLimit = :creditLimit WHERE id = :id")
    suspend fun updateCreditLimit(id: Long, creditLimit: Double)

    @Query("SELECT * FROM customers WHERE companyId = :companyId AND (name LIKE '%' || :query || '%' OR phone LIKE '%' || :query || '%') ORDER BY name ASC")
    fun searchCustomers(companyId: Long, query: String): Flow<List<CustomerEntity>>

    @Query("DELETE FROM customers WHERE id = :id")
    suspend fun deleteCustomer(id: Long)

    @Query("DELETE FROM customers WHERE companyId = :companyId AND serverContactId IN (:serverIds)")
    suspend fun deleteCustomersByServerIds(companyId: Long, serverIds: List<Long>)

    @Query("SELECT COUNT(*) FROM customers WHERE companyId = :companyId")
    suspend fun getCustomerCount(companyId: Long): Int

    @Query("SELECT * FROM customers WHERE companyId = :companyId AND serverContactId IS NULL")
    suspend fun getUnsyncedCustomers(companyId: Long): List<CustomerEntity>

    @Query("UPDATE customers SET serverContactId = :serverContactId, serverOutstanding = :outstanding WHERE id = :id")
    suspend fun updateServerContactId(id: Long, serverContactId: Long, outstanding: Double)

    @Query("SELECT * FROM customers WHERE serverContactId = :serverContactId LIMIT 1")
    suspend fun getCustomerByServerContactId(serverContactId: Long): CustomerEntity?

    @Query("SELECT * FROM customers WHERE companyId = :companyId AND serverContactId = :serverContactId LIMIT 1")
    suspend fun getCustomerByServerContactIdForCompany(companyId: Long, serverContactId: Long): CustomerEntity?

    @Query("SELECT * FROM customers WHERE companyId = :companyId")
    suspend fun getCustomersSync(companyId: Long): List<CustomerEntity>

    @Query("SELECT COUNT(*) FROM customers WHERE serverContactId IS NULL")
    fun observePendingSyncCustomerCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM customers WHERE companyId = :companyId AND serverContactId IS NULL")
    fun observePendingSyncCustomerCountForCompany(companyId: Long): Flow<Int>
}

@Dao
interface QuotationDao {
    @Query("SELECT * FROM quotations WHERE companyId = :companyId ORDER BY createdAt DESC, COALESCE(serverQuotationId, 9223372036854775807) DESC, id DESC")
    fun getQuotationsForCompany(companyId: Long): Flow<List<QuotationEntity>>

    @Query("SELECT * FROM quotations WHERE companyId = :companyId ORDER BY createdAt DESC, COALESCE(serverQuotationId, 9223372036854775807) DESC, id DESC LIMIT :limit")
    fun getRecentQuotationsForCompany(companyId: Long, limit: Int = 250): Flow<List<QuotationEntity>>

    @Query("SELECT * FROM quotations WHERE companyId = :companyId AND ((TRIM(:phone) != '' AND customerPhone = :phone) OR (TRIM(:phone) = '' AND TRIM(:name) != '' AND customerName = :name)) ORDER BY createdAt DESC, COALESCE(serverQuotationId, 9223372036854775807) DESC, id DESC")
    fun getQuotationsForCustomer(companyId: Long, phone: String, name: String): Flow<List<QuotationEntity>>

    @Query("SELECT * FROM quotations WHERE id = :id LIMIT 1")
    suspend fun getQuotationById(id: Long): QuotationEntity?

    @Query("SELECT * FROM quotations WHERE companyId = :companyId AND TRIM(quotationNumber) = TRIM(:quotationNumber) COLLATE NOCASE LIMIT 1")
    suspend fun getQuotationByNumber(companyId: Long, quotationNumber: String): QuotationEntity?

    @Query("SELECT * FROM quotations WHERE companyId = :companyId AND TRIM(quotationNumber) = TRIM(:quotationNumber) COLLATE NOCASE AND LOWER(COALESCE(docType, 'quotation')) = LOWER(:docType) LIMIT 1")
    suspend fun getQuotationByNumberAndType(companyId: Long, quotationNumber: String, docType: String): QuotationEntity?

    @Query("SELECT COUNT(*) FROM quotations WHERE companyId = :companyId")
    suspend fun getQuotationCount(companyId: Long): Int

    @Query("SELECT * FROM quotations WHERE companyId = :companyId")
    suspend fun getAllQuotationsSync(companyId: Long): List<QuotationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuotation(quotation: QuotationEntity): Long

    @Update
    suspend fun updateQuotation(quotation: QuotationEntity)

    @Query("SELECT * FROM quotations WHERE serverQuotationId = :serverQuotationId LIMIT 1")
    suspend fun getQuotationByServerId(serverQuotationId: Long): QuotationEntity?

    @Query("UPDATE quotations SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String)

    @Query("UPDATE quotations SET syncStatus = :syncStatus WHERE id = :id")
    suspend fun updateSyncStatus(id: Long, syncStatus: String)

    @Query("UPDATE quotations SET serverQuotationId = :serverQuotationId, syncStatus = :syncStatus WHERE id = :id")
    suspend fun updateServerQuotationIdAndSyncStatus(id: Long, serverQuotationId: Long, syncStatus: String)

    @Query("SELECT * FROM quotations WHERE syncStatus = 'PENDING_SYNC'")
    suspend fun getPendingSyncQuotations(): List<QuotationEntity>

    @Query("DELETE FROM quotations WHERE id = :id")
    suspend fun deleteQuotation(id: Long)
}

@Dao
interface SupplierDao {
    @Query("SELECT * FROM suppliers WHERE companyId = :companyId ORDER BY name ASC")
    fun getSuppliersForCompany(companyId: Long): Flow<List<SupplierEntity>>

    @Query("SELECT * FROM suppliers WHERE id = :id LIMIT 1")
    suspend fun getSupplierById(id: Long): SupplierEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSupplier(supplier: SupplierEntity): Long

    @Update
    suspend fun updateSupplier(supplier: SupplierEntity)

    @Query("UPDATE suppliers SET balanceToPay = balanceToPay + :delta WHERE id = :id")
    suspend fun updateBalance(id: Long, delta: Double)

    @Query("SELECT * FROM suppliers WHERE companyId = :companyId AND phone = :phone LIMIT 1")
    suspend fun getSupplierByPhone(companyId: Long, phone: String): SupplierEntity?

    @Query("SELECT COUNT(*) FROM suppliers WHERE companyId = :companyId")
    suspend fun getSupplierCount(companyId: Long): Int

    @Query("DELETE FROM suppliers WHERE id = :id")
    suspend fun deleteSupplier(id: Long)
}

@Dao
interface PurchaseDao {
    @Query("SELECT * FROM purchases WHERE companyId = :companyId ORDER BY createdAt DESC, purchaseDate DESC, COALESCE(serverPurchaseId, 9223372036854775807) DESC, id DESC")
    fun getPurchasesForCompany(companyId: Long): Flow<List<PurchaseEntity>>

    @Query("SELECT * FROM purchases WHERE companyId = :companyId ORDER BY createdAt DESC, purchaseDate DESC, COALESCE(serverPurchaseId, 9223372036854775807) DESC, id DESC LIMIT :limit")
    fun getRecentPurchasesForCompany(companyId: Long, limit: Int = 250): Flow<List<PurchaseEntity>>

    @Query("SELECT * FROM purchases WHERE companyId = :companyId AND supplierId = :supplierId ORDER BY createdAt DESC, purchaseDate DESC, COALESCE(serverPurchaseId, 9223372036854775807) DESC, id DESC")
    fun getPurchasesForSupplier(companyId: Long, supplierId: Long): Flow<List<PurchaseEntity>>

    @Query("SELECT * FROM purchases WHERE id = :id LIMIT 1")
    suspend fun getPurchaseById(id: Long): PurchaseEntity?

    @Query("SELECT * FROM purchase_items WHERE purchaseId = :purchaseId")
    suspend fun getPurchaseItems(purchaseId: Long): List<PurchaseItemEntity>

    @Query("SELECT * FROM purchase_items WHERE purchaseId = :purchaseId")
    fun getPurchaseItemsFlow(purchaseId: Long): Flow<List<PurchaseItemEntity>>

    @Query("SELECT pi.* FROM purchase_items pi INNER JOIN purchases p ON p.id = pi.purchaseId WHERE p.companyId = :companyId ORDER BY pi.id ASC")
    fun getAllPurchaseItemsFlow(companyId: Long): Flow<List<PurchaseItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPurchase(purchase: PurchaseEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPurchaseItems(items: List<PurchaseItemEntity>)

    @Update
    suspend fun updatePurchase(purchase: PurchaseEntity)

    @Query("DELETE FROM purchases WHERE id = :id")
    suspend fun deletePurchase(id: Long)

    @Query("DELETE FROM purchase_items WHERE purchaseId = :purchaseId")
    suspend fun deletePurchaseItems(purchaseId: Long)

    @Query("SELECT * FROM purchases WHERE syncStatus = 'PENDING_SYNC'")
    suspend fun getPendingSyncPurchases(): List<PurchaseEntity>

    @Query("UPDATE purchases SET syncStatus = :syncStatus, serverPurchaseId = :serverId, purchaseNumber = COALESCE(NULLIF(:purchaseNumber, ''), purchaseNumber) WHERE id = :id")
    suspend fun markPurchaseSynced(id: Long, serverId: Long, syncStatus: String = "SYNCED", purchaseNumber: String = "")

    @Query("UPDATE purchases SET syncStatus = :syncStatus WHERE id = :id")
    suspend fun updateSyncStatus(id: Long, syncStatus: String)

    @Query("SELECT COUNT(*) FROM purchases WHERE companyId = :companyId")
    fun getPurchaseCount(companyId: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM purchases WHERE companyId = :companyId")
    suspend fun getPurchaseCountSync(companyId: Long): Int

    @Query("SELECT SUM(grandTotal) FROM purchases WHERE companyId = :companyId AND UPPER(COALESCE(paymentStatus, '')) NOT IN ('VOID', 'VOIDED', 'CANCELLED', 'CANCELED', 'DRAFT')")
    suspend fun getTotalPurchases(companyId: Long): Double?

    @Query("SELECT * FROM purchases WHERE serverPurchaseId = :serverId LIMIT 1")
    suspend fun getPurchaseByServerId(serverId: Long): PurchaseEntity?

    @Query("SELECT * FROM purchases WHERE companyId = :companyId AND TRIM(purchaseNumber) = TRIM(:purchaseNumber) COLLATE NOCASE LIMIT 1")
    suspend fun getPurchaseByNumber(companyId: Long, purchaseNumber: String): PurchaseEntity?

    @Query("SELECT * FROM purchases WHERE companyId = :companyId")
    suspend fun getAllPurchasesSync(companyId: Long): List<PurchaseEntity>
}

@Dao
interface ProductDao {
    @Query("SELECT * FROM products WHERE companyId = :companyId ORDER BY name ASC")
    fun getProductsForCompany(companyId: Long): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE companyId = :companyId ORDER BY name ASC LIMIT :limit")
    fun getRecentProductsForCompany(companyId: Long, limit: Int = 250): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE companyId = :companyId AND (name LIKE '%' || :query || '%' OR hsnCode LIKE '%' || :query || '%' OR sku LIKE '%' || :query || '%' OR barcode LIKE '%' || :query || '%') ORDER BY name ASC")
    fun searchProducts(companyId: Long, query: String): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE companyId = :companyId AND COALESCE(itemType, 'product') <> 'service' AND ((minStockAlert > 0 AND stockQuantity <= minStockAlert) OR stockQuantity <= 0) ORDER BY stockQuantity ASC, name ASC")
    fun getLowStockProducts(companyId: Long): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE companyId = :companyId AND COALESCE(itemType, 'product') <> 'service' AND stockQuantity <= 0 ORDER BY name ASC")
    fun getOutOfStockProducts(companyId: Long): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    suspend fun getProductById(id: Long): ProductEntity?

    @Query("SELECT * FROM products WHERE companyId = :companyId AND serverProductId = :serverProductId LIMIT 1")
    suspend fun getProductByServerId(companyId: Long, serverProductId: Long): ProductEntity?

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    fun observeProductById(id: Long): Flow<ProductEntity?>

    @Query("SELECT * FROM products WHERE companyId = :companyId AND name = :name LIMIT 1")
    suspend fun getProductByName(companyId: Long, name: String): ProductEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertProduct(product: ProductEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProduct(product: ProductEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(products: List<ProductEntity>): List<Long>

    @Update
    suspend fun updateProduct(product: ProductEntity)

    @Query("UPDATE products SET stockQuantity = :newStock, version = version + 1 WHERE id = :productId")
    suspend fun updateStock(productId: Long, newStock: Double)

    @Query("DELETE FROM products WHERE id = :id")
    suspend fun deleteProduct(id: Long)

    @Query("SELECT COUNT(*) FROM products WHERE companyId = :companyId")
    fun getProductCount(companyId: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM products WHERE companyId = :companyId")
    suspend fun getProductCountSync(companyId: Long): Int

    @Query("SELECT * FROM products WHERE companyId = :companyId")
    suspend fun getAllProductsSync(companyId: Long): List<ProductEntity>

    @Query("SELECT * FROM products WHERE companyId = :companyId AND syncStatus = 'PENDING_SYNC'")
    suspend fun getPendingSyncProducts(companyId: Long): List<ProductEntity>

    @Query("UPDATE products SET serverProductId = :serverProductId, syncStatus = :syncStatus WHERE id = :id")
    suspend fun markProductSynced(id: Long, serverProductId: Long, syncStatus: String = "SYNCED")

    @Query("UPDATE products SET syncStatus = :syncStatus WHERE id = :id")
    suspend fun updateSyncStatus(id: Long, syncStatus: String)
}

@Dao
interface CreditNoteDao {
    @Query("SELECT * FROM credit_notes WHERE companyId = :companyId ORDER BY createdAt DESC, COALESCE(serverCreditNoteId, 9223372036854775807) DESC, id DESC")
    fun getCreditNotesForCompany(companyId: Long): Flow<List<CreditNoteEntity>>

    @Query("SELECT * FROM credit_notes WHERE companyId = :companyId ORDER BY createdAt DESC, COALESCE(serverCreditNoteId, 9223372036854775807) DESC, id DESC LIMIT :limit")
    fun getRecentCreditNotesForCompany(companyId: Long, limit: Int = 250): Flow<List<CreditNoteEntity>>

    @Query("SELECT * FROM credit_notes WHERE companyId = :companyId AND ((TRIM(:phone) != '' AND customerPhone = :phone) OR (TRIM(:phone) = '' AND TRIM(:name) != '' AND customerName = :name)) ORDER BY createdAt DESC, COALESCE(serverCreditNoteId, 9223372036854775807) DESC, id DESC")
    fun getCreditNotesForCustomer(companyId: Long, phone: String, name: String): Flow<List<CreditNoteEntity>>

    @Query("SELECT * FROM credit_notes WHERE id = :id LIMIT 1")
    suspend fun getCreditNoteById(id: Long): CreditNoteEntity?

    @Query("SELECT * FROM credit_notes WHERE companyId = :companyId AND TRIM(creditNoteNumber) = TRIM(:creditNoteNumber) COLLATE NOCASE LIMIT 1")
    suspend fun getCreditNoteByNumber(companyId: Long, creditNoteNumber: String): CreditNoteEntity?

    @Query("SELECT COUNT(*) FROM credit_notes WHERE companyId = :companyId")
    suspend fun getCreditNoteCount(companyId: Long): Int

    @Query("SELECT * FROM credit_notes WHERE companyId = :companyId")
    suspend fun getAllCreditNotesSync(companyId: Long): List<CreditNoteEntity>

    @Query("SELECT SUM(totalAmount) FROM credit_notes WHERE companyId = :companyId AND UPPER(COALESCE(status, '')) NOT IN ('VOID', 'VOIDED', 'CANCELLED', 'CANCELED')")
    suspend fun getTotalRefunds(companyId: Long): Double?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCreditNote(creditNote: CreditNoteEntity): Long

    @Update
    suspend fun updateCreditNote(creditNote: CreditNoteEntity)

    @Query("UPDATE credit_notes SET status = 'VOIDED' WHERE id = :id")
    suspend fun voidCreditNote(id: Long)

    @Query("UPDATE credit_notes SET isApplied = :isApplied WHERE id = :id")
    suspend fun updateIsApplied(id: Long, isApplied: Boolean)

    @Query("UPDATE credit_notes SET isApplied = 0, orderId = NULL, originalInvoiceNumber = '' WHERE id = :id")
    suspend fun clearInvoiceLink(id: Long)

    @Query("DELETE FROM credit_notes WHERE id = :id")
    suspend fun deleteCreditNote(id: Long)

    @Query("DELETE FROM credit_notes WHERE companyId = :companyId AND serverCreditNoteId IN (:serverIds)")
    suspend fun deleteCreditNotesByServerIds(companyId: Long, serverIds: List<Long>)

    @Query("SELECT * FROM credit_notes WHERE syncStatus = 'PENDING_SYNC'")
    suspend fun getPendingSyncCreditNotes(): List<CreditNoteEntity>

    @Query("UPDATE credit_notes SET syncStatus = :syncStatus, serverCreditNoteId = :serverId WHERE id = :id")
    suspend fun markSynced(id: Long, serverId: Long, syncStatus: String = "SYNCED")

    @Query("UPDATE credit_notes SET syncStatus = :syncStatus WHERE id = :id")
    suspend fun updateSyncStatus(id: Long, syncStatus: String)

    @Query("SELECT * FROM credit_notes WHERE serverCreditNoteId = :serverId LIMIT 1")
    suspend fun getCreditNoteByServerId(serverId: Long): CreditNoteEntity?
}

@Dao
interface StockAdjustmentDao {
    @Query("SELECT * FROM stock_adjustments WHERE companyId = :companyId AND productId = :productId ORDER BY createdAt DESC")
    fun getAdjustmentsForProduct(companyId: Long, productId: Long): Flow<List<StockAdjustmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAdjustment(adjustment: StockAdjustmentEntity): Long

    @Query("SELECT * FROM stock_adjustments WHERE syncStatus = 'PENDING_SYNC'")
    suspend fun getPendingSyncAdjustments(): List<StockAdjustmentEntity>

    @Query("UPDATE stock_adjustments SET syncStatus = :syncStatus WHERE id = :id")
    suspend fun markAdjustmentSynced(id: Long, syncStatus: String = "SYNCED")

    @Query("SELECT COUNT(*) FROM stock_adjustments WHERE syncStatus = 'PENDING_SYNC'")
    fun observePendingSyncAdjustmentCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM stock_adjustments WHERE companyId = :companyId AND syncStatus = 'PENDING_SYNC'")
    fun observePendingSyncAdjustmentCountForCompany(companyId: Long): Flow<Int>
}

@Dao
interface OrderRevisionDao {
    @Query("SELECT * FROM order_revisions WHERE orderId = :orderId ORDER BY revisionNumber ASC")
    fun getRevisionsForOrder(orderId: Long): Flow<List<OrderRevisionEntity>>

    @Query("SELECT COUNT(*) FROM order_revisions WHERE orderId = :orderId")
    suspend fun getRevisionCount(orderId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRevision(revision: OrderRevisionEntity): Long
}

@Dao
interface OutboxDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun enqueue(outbox: OutboxEntity): Long

    @Query("SELECT * FROM outbox_sync_queue WHERE companyId = :companyId AND status = 'PENDING' ORDER BY createdAt ASC LIMIT :limit")
    suspend fun getPendingBatch(companyId: Long, limit: Int = 50): List<OutboxEntity>

    /**
     * Single fast SQL round-trip across all 8 offline-mutation tables so sync workers
     * can skip empty push waves instantaneously.
     */
    @Query(
        """
        SELECT
            (SELECT COUNT(*) FROM customers WHERE companyId = :companyId AND serverContactId IS NULL) +
            (SELECT COUNT(*) FROM products WHERE companyId = :companyId AND syncStatus = 'PENDING_SYNC') +
            (SELECT COUNT(*) FROM invoices WHERE companyId = :companyId AND syncStatus IN ('PENDING_SYNC', 'SYNCING')) +
            (SELECT COUNT(*) FROM purchases WHERE companyId = :companyId AND syncStatus = 'PENDING_SYNC') +
            (SELECT COUNT(*) FROM payments WHERE companyId = :companyId AND syncStatus = 'PENDING_SYNC') +
            (SELECT COUNT(*) FROM quotations WHERE companyId = :companyId AND syncStatus = 'PENDING_SYNC') +
            (SELECT COUNT(*) FROM credit_notes WHERE companyId = :companyId AND syncStatus = 'PENDING_SYNC') +
            (SELECT COUNT(*) FROM stock_adjustments WHERE companyId = :companyId AND syncStatus = 'PENDING_SYNC')
        """
    )
    suspend fun getTotalPendingSyncCount(companyId: Long): Int

    @Query("UPDATE outbox_sync_queue SET status = 'SYNCING' WHERE id IN (:ids)")
    suspend fun markSyncing(ids: List<Long>)

    @Query("UPDATE outbox_sync_queue SET status = 'SYNCED', syncedAt = :syncedAt, lastError = null WHERE idempotencyKey = :idempotencyKey")
    suspend fun markSynced(idempotencyKey: String, syncedAt: Long = currentEpochMillis())

    @Query("UPDATE outbox_sync_queue SET status = 'FAILED', retryCount = retryCount + 1, lastError = :error WHERE idempotencyKey = :idempotencyKey")
    suspend fun markFailed(idempotencyKey: String, error: String)

    @Query("SELECT COUNT(*) FROM outbox_sync_queue WHERE companyId = :companyId AND status = 'PENDING'")
    fun observePendingCount(companyId: Long): Flow<Int>

    @Query("DELETE FROM outbox_sync_queue WHERE status = 'SYNCED' AND syncedAt < :beforeTimestamp")
    suspend fun pruneSynced(beforeTimestamp: Long)
}

@Dao
interface BatchDao {
    @Query("SELECT * FROM batches WHERE productId = :productId ORDER BY expiryDate ASC")
    fun getBatchesForProduct(productId: Long): Flow<List<BatchEntity>>

    @Query("SELECT * FROM batches WHERE companyId = :companyId ORDER BY expiryDate ASC")
    fun getAllBatches(companyId: Long): Flow<List<BatchEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBatch(batch: BatchEntity): Long

    @Update
    suspend fun updateBatch(batch: BatchEntity)
}

@Dao
interface DeliveryChallanDao {
    @Query("SELECT * FROM delivery_challans WHERE companyId = :companyId ORDER BY createdAt DESC, id DESC")
    fun getAllChallans(companyId: Long): Flow<List<DeliveryChallanEntity>>

    @Query("SELECT * FROM delivery_challans WHERE id = :id")
    suspend fun getChallanById(id: Long): DeliveryChallanEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChallan(challan: DeliveryChallanEntity): Long

    @Update
    suspend fun updateChallan(challan: DeliveryChallanEntity)
}

@Dao
interface PurchaseOrderDao {
    @Query("SELECT * FROM purchase_orders WHERE companyId = :companyId ORDER BY createdAt DESC, COALESCE(serverOrderId, 9223372036854775807) DESC, id DESC")
    fun getAllOrders(companyId: Long): Flow<List<PurchaseOrderEntity>>

    @Query("SELECT * FROM purchase_orders WHERE companyId = :companyId AND supplierId = :supplierId ORDER BY createdAt DESC, COALESCE(serverOrderId, 9223372036854775807) DESC, id DESC")
    fun getOrdersForSupplier(companyId: Long, supplierId: Long): Flow<List<PurchaseOrderEntity>>

    @Query("SELECT * FROM purchase_orders WHERE companyId = :companyId ORDER BY createdAt DESC, COALESCE(serverOrderId, 9223372036854775807) DESC, id DESC")
    suspend fun getAllOrdersSync(companyId: Long): List<PurchaseOrderEntity>

    @Query("SELECT * FROM purchase_orders WHERE id = :id")
    suspend fun getOrderById(id: Long): PurchaseOrderEntity?

    @Query("SELECT * FROM purchase_orders WHERE serverOrderId = :serverId LIMIT 1")
    suspend fun getOrderByServerId(serverId: Long): PurchaseOrderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: PurchaseOrderEntity): Long

    @Update
    suspend fun updateOrder(order: PurchaseOrderEntity)

    @Query("UPDATE purchase_orders SET status = :status WHERE id = :id")
    suspend fun updateOrderStatus(id: Long, status: String)

    @Query("DELETE FROM purchase_orders WHERE id = :id")
    suspend fun deleteOrder(id: Long)

    @Query("SELECT * FROM purchase_order_items WHERE purchaseOrderId = :orderId")
    suspend fun getOrderItems(orderId: Long): List<PurchaseOrderItemEntity>

    @Query("SELECT poi.* FROM purchase_order_items poi INNER JOIN purchase_orders po ON po.id = poi.purchaseOrderId WHERE po.companyId = :companyId ORDER BY poi.id ASC")
    fun getAllOrderItemsFlow(companyId: Long): Flow<List<PurchaseOrderItemEntity>>

    @Query("DELETE FROM purchase_order_items WHERE purchaseOrderId = :orderId")
    suspend fun deleteOrderItems(orderId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrderItems(items: List<PurchaseOrderItemEntity>)
}

@Dao
interface DebitNoteDao {
    @Query("SELECT * FROM debit_notes WHERE companyId = :companyId ORDER BY createdAt DESC, COALESCE(serverDebitNoteId, 9223372036854775807) DESC, id DESC")
    fun getAllDebitNotes(companyId: Long): Flow<List<DebitNoteEntity>>

    @Query("SELECT * FROM debit_notes WHERE companyId = :companyId ORDER BY createdAt DESC, COALESCE(serverDebitNoteId, 9223372036854775807) DESC, id DESC")
    suspend fun getAllDebitNotesSync(companyId: Long): List<DebitNoteEntity>

    @Query("SELECT * FROM debit_notes WHERE companyId = :companyId AND purchaseId = :purchaseId AND status != 'cancelled' ORDER BY createdAt DESC, COALESCE(serverDebitNoteId, 9223372036854775807) DESC, id DESC")
    suspend fun getDebitNotesForPurchase(companyId: Long, purchaseId: Long): List<DebitNoteEntity>

    @Query("SELECT * FROM debit_notes WHERE id = :id")
    suspend fun getDebitNoteById(id: Long): DebitNoteEntity?

    @Query("SELECT * FROM debit_notes WHERE serverDebitNoteId = :serverId LIMIT 1")
    suspend fun getDebitNoteByServerId(serverId: Long): DebitNoteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDebitNote(debitNote: DebitNoteEntity): Long

    @Update
    suspend fun updateDebitNote(debitNote: DebitNoteEntity)

    @Query("DELETE FROM debit_notes WHERE id = :id")
    suspend fun deleteDebitNote(id: Long)

    @Query("SELECT * FROM debit_note_items WHERE debitNoteId = :debitNoteId")
    suspend fun getDebitNoteItems(debitNoteId: Long): List<DebitNoteItemEntity>

    @Query("SELECT dni.* FROM debit_note_items dni INNER JOIN debit_notes dn ON dn.id = dni.debitNoteId WHERE dn.companyId = :companyId ORDER BY dni.id ASC")
    fun getAllDebitNoteItemsFlow(companyId: Long): Flow<List<DebitNoteItemEntity>>

    @Query("DELETE FROM debit_note_items WHERE debitNoteId = :debitNoteId")
    suspend fun deleteDebitNoteItems(debitNoteId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDebitNoteItems(items: List<DebitNoteItemEntity>)
}

@Dao
interface TreasuryDao {
    @Query("SELECT * FROM treasury_accounts WHERE companyId = :companyId ORDER BY id ASC")
    fun getAccounts(companyId: Long): Flow<List<com.digitalchopda.shared.data.local.entity.TreasuryAccountEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAccounts(accounts: List<com.digitalchopda.shared.data.local.entity.TreasuryAccountEntity>)

    @Query("DELETE FROM treasury_accounts WHERE companyId = :companyId")
    suspend fun clearAccountsForCompany(companyId: Long)

    @Query("SELECT * FROM expenses WHERE companyId = :companyId ORDER BY updatedAt DESC, id DESC")
    fun getExpenses(companyId: Long): Flow<List<com.digitalchopda.shared.data.local.entity.ExpenseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExpenses(expenses: List<com.digitalchopda.shared.data.local.entity.ExpenseEntity>)

    @Query("DELETE FROM expenses WHERE companyId = :companyId")
    suspend fun clearExpensesForCompany(companyId: Long)
}

@Dao
interface GodownDao {
    @Query("SELECT * FROM godowns WHERE companyId = :companyId ORDER BY isDefault DESC, id ASC")
    fun getGodownsFlow(companyId: Long): Flow<List<GodownEntity>>

    @Query("SELECT * FROM godowns WHERE companyId = :companyId ORDER BY isDefault DESC, id ASC")
    suspend fun getGodownsSync(companyId: Long): List<GodownEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGodowns(godowns: List<GodownEntity>)

    @Query("DELETE FROM godowns WHERE companyId = :companyId")
    suspend fun clearGodownsForCompany(companyId: Long)

    @Query("SELECT * FROM godown_stocks WHERE companyId = :companyId AND godownId = :godownId ORDER BY productName ASC")
    suspend fun getGodownStockSync(companyId: Long, godownId: Long): List<GodownStockEntity>

    @Query("SELECT * FROM godown_stocks WHERE companyId = :companyId AND productId = :productId")
    suspend fun getProductGodownStockSync(companyId: Long, productId: Long): List<GodownStockEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGodownStocks(rows: List<GodownStockEntity>)

    @Query("DELETE FROM godown_stocks WHERE companyId = :companyId")
    suspend fun clearAllGodownStockForCompany(companyId: Long)

    @Query("DELETE FROM godown_stocks WHERE companyId = :companyId AND godownId = :godownId")
    suspend fun clearGodownStockForGodown(companyId: Long, godownId: Long)

    @Query("SELECT * FROM stock_transfers WHERE companyId = :companyId ORDER BY updatedAt DESC, id DESC")
    fun getStockTransfersFlow(companyId: Long): Flow<List<StockTransferEntity>>

    @Query("SELECT * FROM stock_transfers WHERE companyId = :companyId ORDER BY updatedAt DESC, id DESC")
    suspend fun getStockTransfersSync(companyId: Long): List<StockTransferEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStockTransfers(transfers: List<StockTransferEntity>)

    @Query("DELETE FROM stock_transfers WHERE companyId = :companyId")
    suspend fun clearStockTransfersForCompany(companyId: Long)
}


