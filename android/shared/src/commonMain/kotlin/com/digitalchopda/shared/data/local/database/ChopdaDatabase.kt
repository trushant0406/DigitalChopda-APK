package com.digitalchopda.shared.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.room.ConstructedBy
import androidx.room.RoomDatabaseConstructor
import androidx.room.immediateTransaction
import androidx.room.useWriterConnection
import androidx.room.execSQL as pooledExecSQL
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import com.digitalchopda.shared.createChopdaDatabaseBuilder
import com.digitalchopda.shared.platformLog
import kotlin.concurrent.Volatile
import com.digitalchopda.shared.data.local.dao.CompanyDao
import com.digitalchopda.shared.data.local.dao.CreditNoteDao
import com.digitalchopda.shared.data.local.dao.CustomerDao
import com.digitalchopda.shared.data.local.dao.InvoiceDao
import com.digitalchopda.shared.data.local.dao.ItemDao
import com.digitalchopda.shared.data.local.dao.LeadDao
import com.digitalchopda.shared.data.local.dao.LeaseDao
import com.digitalchopda.shared.data.local.dao.OrderRevisionDao
import com.digitalchopda.shared.data.local.dao.PaymentDao
import com.digitalchopda.shared.data.local.dao.ProductDao
import com.digitalchopda.shared.data.local.dao.PurchaseDao
import com.digitalchopda.shared.data.local.dao.QuotationDao
import com.digitalchopda.shared.data.local.dao.StockAdjustmentDao
import com.digitalchopda.shared.data.local.dao.SupplierDao
import com.digitalchopda.shared.data.local.dao.OutboxDao
import com.digitalchopda.shared.data.local.dao.BatchDao
import com.digitalchopda.shared.data.local.dao.DeliveryChallanDao
import com.digitalchopda.shared.data.local.dao.PurchaseOrderDao
import com.digitalchopda.shared.data.local.dao.DebitNoteDao
import com.digitalchopda.shared.data.local.dao.GodownDao
import com.digitalchopda.shared.data.local.dao.TreasuryDao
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
import com.digitalchopda.shared.data.local.entity.TreasuryAccountEntity
import com.digitalchopda.shared.data.local.entity.ExpenseEntity
import com.digitalchopda.shared.data.local.entity.GodownEntity
import com.digitalchopda.shared.data.local.entity.GodownStockEntity
import com.digitalchopda.shared.data.local.entity.StockTransferEntity
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Suppress("NO_ACTUAL_FOR_EXPECT")
expect object ChopdaDatabaseConstructor : RoomDatabaseConstructor<ChopdaDatabase> {
    override fun initialize(): ChopdaDatabase
}

@Database(
    entities = [
        CompanyEntity::class,
        LeaseEntity::class,
        InvoiceEntity::class,
        PaymentEntity::class,
        ItemEntity::class,
        LeadEntity::class,
        CustomerEntity::class,
        QuotationEntity::class,
        SupplierEntity::class,
        PurchaseEntity::class,
        PurchaseItemEntity::class,
        StockAdjustmentEntity::class,
        OrderRevisionEntity::class,
        ProductEntity::class,
        CreditNoteEntity::class,
        OutboxEntity::class,
        BatchEntity::class,
        DeliveryChallanEntity::class,
        PurchaseOrderEntity::class,
        PurchaseOrderItemEntity::class,
        DebitNoteEntity::class,
        DebitNoteItemEntity::class,
        TreasuryAccountEntity::class,
        ExpenseEntity::class,
        GodownEntity::class,
        GodownStockEntity::class,
        StockTransferEntity::class
    ],
    version = 38,
    exportSchema = true
)
@ConstructedBy(ChopdaDatabaseConstructor::class)
abstract class ChopdaDatabase : RoomDatabase() {
    suspend fun <R> runInWriteTransaction(block: suspend () -> R): R =
        useWriterConnection { transactor ->
            transactor.immediateTransaction {
                block()
            }
        }

    suspend fun clearAllCachedData() {
        val tables = listOf(
            "outbox_sync_queue", "stock_transfers", "godown_stocks", "godowns",
            "expenses", "treasury_accounts", "debit_note_items",
            "debit_notes", "purchase_order_items", "purchase_orders", "delivery_challans",
            "batches", "order_revisions", "stock_adjustments", "purchase_items",
            "purchases", "suppliers", "credit_notes", "quotations", "customers",
            "leads", "products", "inventory_items", "payments", "invoices",
            "sequence_leases", "companies"
        )
        useWriterConnection<Unit> { transactor ->
            transactor.immediateTransaction<Unit> {
                tables.forEach { tbl ->
                    pooledExecSQL("DELETE FROM $tbl")
                }
            }
        }
    }

    abstract fun companyDao(): CompanyDao
    abstract fun leaseDao(): LeaseDao
    abstract fun invoiceDao(): InvoiceDao
    abstract fun paymentDao(): PaymentDao
    abstract fun itemDao(): ItemDao
    abstract fun leadDao(): LeadDao
    abstract fun customerDao(): CustomerDao
    abstract fun quotationDao(): QuotationDao
    abstract fun supplierDao(): SupplierDao
    abstract fun purchaseDao(): PurchaseDao
    abstract fun productDao(): ProductDao
    abstract fun creditNoteDao(): CreditNoteDao
    abstract fun treasuryDao(): TreasuryDao
    abstract fun stockAdjustmentDao(): StockAdjustmentDao
    abstract fun orderRevisionDao(): OrderRevisionDao
    abstract fun outboxDao(): OutboxDao
    abstract fun batchDao(): BatchDao
    abstract fun deliveryChallanDao(): DeliveryChallanDao
    abstract fun purchaseOrderDao(): PurchaseOrderDao
    abstract fun debitNoteDao(): DebitNoteDao
    abstract fun godownDao(): GodownDao

    companion object {
        @Volatile
        private var INSTANCE: ChopdaDatabase? = null

        val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(connection: SQLiteConnection) {
                connection.execSQL("ALTER TABLE invoices ADD COLUMN itemsJson TEXT NOT NULL DEFAULT ''")
                connection.execSQL("ALTER TABLE quotations ADD COLUMN itemsJson TEXT NOT NULL DEFAULT ''")
                connection.execSQL("ALTER TABLE credit_notes ADD COLUMN itemsJson TEXT NOT NULL DEFAULT ''")
            }
        }

        val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(connection: SQLiteConnection) {
                connection.execSQL("ALTER TABLE invoices ADD COLUMN paidAmount REAL NOT NULL DEFAULT 0.0")
                connection.execSQL("UPDATE invoices SET paidAmount = grandTotal WHERE status = 'PAID'")
                connection.execSQL("ALTER TABLE payments ADD COLUMN invoiceId INTEGER")
                connection.execSQL("ALTER TABLE payments ADD COLUMN orderId INTEGER")
                connection.execSQL("ALTER TABLE payments ADD COLUMN invoiceNumber TEXT NOT NULL DEFAULT ''")
                connection.execSQL("CREATE INDEX IF NOT EXISTS index_payments_invoiceId ON payments (invoiceId)")
                connection.execSQL("CREATE INDEX IF NOT EXISTS index_payments_orderId ON payments (orderId)")
            }
        }

        val MIGRATION_11_12 = object : Migration(11, 12) {
            override fun migrate(connection: SQLiteConnection) {
                // Invoices
                connection.execSQL("ALTER TABLE invoices ADD COLUMN clientReferenceId TEXT NOT NULL DEFAULT ''")
                connection.execSQL("ALTER TABLE invoices ADD COLUMN syncAttempts INTEGER NOT NULL DEFAULT 0")

                // Payments
                connection.execSQL("ALTER TABLE payments ADD COLUMN clientReferenceId TEXT NOT NULL DEFAULT ''")
                connection.execSQL("ALTER TABLE payments ADD COLUMN serverContactId INTEGER")

                // Customers
                connection.execSQL("ALTER TABLE customers ADD COLUMN serverContactId INTEGER")
                connection.execSQL("ALTER TABLE customers ADD COLUMN clientReferenceId TEXT NOT NULL DEFAULT ''")
                connection.execSQL("ALTER TABLE customers ADD COLUMN serverOutstanding REAL NOT NULL DEFAULT 0.0")

                // Credit Notes
                connection.execSQL("ALTER TABLE credit_notes ADD COLUMN clientReferenceId TEXT NOT NULL DEFAULT ''")
                connection.execSQL("ALTER TABLE credit_notes ADD COLUMN syncStatus TEXT NOT NULL DEFAULT 'PENDING_SYNC'")
            }
        }

        val MIGRATION_12_13 = object : Migration(12, 13) {
            override fun migrate(connection: SQLiteConnection) {
                connection.execSQL("ALTER TABLE invoices ADD COLUMN fulfillmentStatus TEXT NOT NULL DEFAULT 'not_ready'")
            }
        }

        val MIGRATION_13_14 = object : Migration(13, 14) {
            override fun migrate(connection: SQLiteConnection) {
                connection.execSQL("ALTER TABLE quotations ADD COLUMN syncStatus TEXT NOT NULL DEFAULT 'PENDING_SYNC'")
                connection.execSQL("ALTER TABLE quotations ADD COLUMN serverQuotationId INTEGER")
                connection.execSQL("ALTER TABLE quotations ADD COLUMN clientReferenceId TEXT NOT NULL DEFAULT ''")
                connection.execSQL("CREATE INDEX IF NOT EXISTS index_quotations_syncStatus ON quotations (syncStatus)")
                connection.execSQL("CREATE INDEX IF NOT EXISTS index_quotations_serverQuotationId ON quotations (serverQuotationId)")
            }
        }

        val MIGRATION_14_15 = object : Migration(14, 15) {
            override fun migrate(connection: SQLiteConnection) {
                // 1. Companies - Bank details
                connection.execSQL("ALTER TABLE companies ADD COLUMN bankName TEXT NOT NULL DEFAULT ''")
                connection.execSQL("ALTER TABLE companies ADD COLUMN bankAccountNo TEXT NOT NULL DEFAULT ''")
                connection.execSQL("ALTER TABLE companies ADD COLUMN bankIfsc TEXT NOT NULL DEFAULT ''")
                connection.execSQL("ALTER TABLE companies ADD COLUMN bankBranch TEXT NOT NULL DEFAULT ''")

                // 2. Invoices - WhatsApp audit fields
                connection.execSQL("ALTER TABLE invoices ADD COLUMN whatsappSentCount INTEGER NOT NULL DEFAULT 0")
                connection.execSQL("ALTER TABLE invoices ADD COLUMN lastWhatsappSentAt INTEGER")

                // 3. Products - Stock & Catalog fields
                connection.execSQL("ALTER TABLE products ADD COLUMN stockQuantity REAL NOT NULL DEFAULT 0.0")
                connection.execSQL("ALTER TABLE products ADD COLUMN minStockAlert REAL NOT NULL DEFAULT 5.0")
                connection.execSQL("ALTER TABLE products ADD COLUMN purchasePrice REAL NOT NULL DEFAULT 0.0")
                connection.execSQL("ALTER TABLE products ADD COLUMN sku TEXT")
                connection.execSQL("ALTER TABLE products ADD COLUMN barcode TEXT")
                connection.execSQL("ALTER TABLE products ADD COLUMN version INTEGER NOT NULL DEFAULT 1")

                // 4. Payments - Settlement & Void audit
                connection.execSQL("ALTER TABLE payments ADD COLUMN isSettlement INTEGER NOT NULL DEFAULT 0")
                connection.execSQL("ALTER TABLE payments ADD COLUMN isVoid INTEGER NOT NULL DEFAULT 0")
                connection.execSQL("ALTER TABLE payments ADD COLUMN voidReason TEXT")
                connection.execSQL("ALTER TABLE payments ADD COLUMN voidedAt INTEGER")

                // 5. Purchases - Enhanced columns & indices
                connection.execSQL("ALTER TABLE purchases ADD COLUMN supplierInvoiceNo TEXT NOT NULL DEFAULT ''")
                connection.execSQL("ALTER TABLE purchases ADD COLUMN subtotal REAL NOT NULL DEFAULT 0.0")
                connection.execSQL("ALTER TABLE purchases ADD COLUMN taxAmount REAL NOT NULL DEFAULT 0.0")
                connection.execSQL("ALTER TABLE purchases ADD COLUMN paymentMethod TEXT NOT NULL DEFAULT 'cash'")
                connection.execSQL("ALTER TABLE purchases ADD COLUMN notes TEXT NOT NULL DEFAULT ''")
                connection.execSQL("ALTER TABLE purchases ADD COLUMN syncStatus TEXT NOT NULL DEFAULT 'PENDING_SYNC'")
                connection.execSQL("ALTER TABLE purchases ADD COLUMN serverPurchaseId INTEGER")
                connection.execSQL("ALTER TABLE purchases ADD COLUMN clientReferenceId TEXT NOT NULL DEFAULT ''")
                connection.execSQL("ALTER TABLE purchases ADD COLUMN createdAt INTEGER NOT NULL DEFAULT 0")
                connection.execSQL("CREATE INDEX IF NOT EXISTS index_purchases_companyId ON purchases (companyId)")
                connection.execSQL("CREATE INDEX IF NOT EXISTS index_purchases_supplierId ON purchases (supplierId)")
                connection.execSQL("CREATE INDEX IF NOT EXISTS index_purchases_purchaseNumber ON purchases (purchaseNumber)")

                // 6. Purchase Items table
                connection.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS purchase_items (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        purchaseId INTEGER NOT NULL,
                        productName TEXT NOT NULL,
                        quantity REAL NOT NULL,
                        unitPrice REAL NOT NULL,
                        gstRate REAL NOT NULL DEFAULT 0.0,
                        hsnCode TEXT
                    )
                    """.trimIndent()
                )
                connection.execSQL("CREATE INDEX IF NOT EXISTS index_purchase_items_purchaseId ON purchase_items (purchaseId)")

                // 7. Stock Adjustments table
                connection.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS stock_adjustments (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        companyId INTEGER NOT NULL,
                        productId INTEGER NOT NULL,
                        adjustmentType TEXT NOT NULL,
                        quantity REAL NOT NULL,
                        previousStock REAL NOT NULL,
                        newStock REAL NOT NULL,
                        reason TEXT NOT NULL DEFAULT 'Manual Adjustment',
                        notes TEXT,
                        clientReferenceId TEXT NOT NULL DEFAULT '',
                        syncStatus TEXT NOT NULL DEFAULT 'PENDING_SYNC',
                        createdAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                connection.execSQL("CREATE INDEX IF NOT EXISTS index_stock_adjustments_companyId_productId ON stock_adjustments (companyId, productId)")
                connection.execSQL("CREATE INDEX IF NOT EXISTS index_stock_adjustments_companyId_createdAt ON stock_adjustments (companyId, createdAt)")

                // 8. Order Revisions table
                connection.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS order_revisions (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        companyId INTEGER NOT NULL,
                        orderId INTEGER NOT NULL,
                        revisionNumber INTEGER NOT NULL DEFAULT 1,
                        revisionDate INTEGER NOT NULL DEFAULT 0,
                        previousTotal REAL NOT NULL,
                        newTotal REAL NOT NULL,
                        deltaAmount REAL NOT NULL DEFAULT 0.0,
                        reason TEXT,
                        itemsSnapshotJson TEXT NOT NULL DEFAULT '[]',
                        newItemsSnapshotJson TEXT NOT NULL DEFAULT '[]',
                        createdAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                connection.execSQL("CREATE INDEX IF NOT EXISTS index_order_revisions_companyId_orderId ON order_revisions (companyId, orderId)")
                connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_order_revisions_orderId_revisionNumber ON order_revisions (orderId, revisionNumber)")
            }
        }

        val MIGRATION_15_16 = object : Migration(15, 16) {
            override fun migrate(connection: SQLiteConnection) {
                connection.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS outbox_sync_queue (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        companyId INTEGER NOT NULL,
                        idempotencyKey TEXT NOT NULL,
                        entityType TEXT NOT NULL,
                        actionType TEXT NOT NULL,
                        payloadJson TEXT NOT NULL,
                        status TEXT NOT NULL DEFAULT 'PENDING',
                        retryCount INTEGER NOT NULL DEFAULT 0,
                        lastError TEXT,
                        createdAt INTEGER NOT NULL DEFAULT 0,
                        syncedAt INTEGER
                    )
                    """.trimIndent()
                )
                connection.execSQL("CREATE INDEX IF NOT EXISTS index_outbox_sync_queue_companyId_status ON outbox_sync_queue (companyId, status)")
                connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_outbox_sync_queue_idempotencyKey ON outbox_sync_queue (idempotencyKey)")
                connection.execSQL("CREATE INDEX IF NOT EXISTS index_outbox_sync_queue_createdAt ON outbox_sync_queue (createdAt)")
            }
        }

        val MIGRATION_16_17 = object : Migration(16, 17) {
            override fun migrate(connection: SQLiteConnection) {
                connection.execSQL("ALTER TABLE products ADD COLUMN primaryImageUrl TEXT")
                connection.execSQL("ALTER TABLE products ADD COLUMN wholesalePrice REAL")
                connection.execSQL("ALTER TABLE products ADD COLUMN wholesaleQuantity REAL NOT NULL DEFAULT 1.0")
                connection.execSQL("ALTER TABLE products ADD COLUMN batchNumber TEXT")
                connection.execSQL("ALTER TABLE products ADD COLUMN expiryDate TEXT")
                connection.execSQL("ALTER TABLE products ADD COLUMN showInOnlineStore INTEGER NOT NULL DEFAULT 1")
            }
        }

        val MIGRATION_17_18 = object : Migration(17, 18) {
            override fun migrate(connection: SQLiteConnection) {
                // 1. Invoices E-Invoice & E-Way Bill fields
                connection.execSQL("ALTER TABLE invoices ADD COLUMN irn TEXT")
                connection.execSQL("ALTER TABLE invoices ADD COLUMN ackNo TEXT")
                connection.execSQL("ALTER TABLE invoices ADD COLUMN signedQrCode TEXT")
                connection.execSQL("ALTER TABLE invoices ADD COLUMN ewayBillNo TEXT")

                // 2. Products Batches & Serials flags
                connection.execSQL("ALTER TABLE products ADD COLUMN hasBatches INTEGER NOT NULL DEFAULT 0")
                connection.execSQL("ALTER TABLE products ADD COLUMN hasSerials INTEGER NOT NULL DEFAULT 0")

                // 3. Batches table
                connection.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS batches (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        companyId INTEGER NOT NULL,
                        productId INTEGER NOT NULL,
                        batchNumber TEXT NOT NULL,
                        expiryDate INTEGER,
                        manufacturingDate INTEGER,
                        mrp REAL NOT NULL DEFAULT 0.0,
                        purchasePrice REAL NOT NULL DEFAULT 0.0,
                        openingQuantity REAL NOT NULL DEFAULT 0.0,
                        currentQuantity REAL NOT NULL DEFAULT 0.0,
                        createdAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                connection.execSQL("CREATE INDEX IF NOT EXISTS index_batches_companyId_productId ON batches (companyId, productId)")
                connection.execSQL("CREATE INDEX IF NOT EXISTS index_batches_batchNumber ON batches (batchNumber)")

                // 4. Delivery Challans table
                connection.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS delivery_challans (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        companyId INTEGER NOT NULL,
                        challanNumber TEXT NOT NULL,
                        recipientName TEXT NOT NULL,
                        recipientPhone TEXT,
                        shippingAddress TEXT,
                        dispatchDate INTEGER NOT NULL DEFAULT 0,
                        transportMode TEXT NOT NULL DEFAULT 'road',
                        vehicleNumber TEXT,
                        ewayBillNo TEXT,
                        totalQuantity REAL NOT NULL DEFAULT 0.0,
                        status TEXT NOT NULL DEFAULT 'out_for_delivery',
                        orderId INTEGER,
                        itemsJson TEXT NOT NULL DEFAULT '[]',
                        syncStatus TEXT NOT NULL DEFAULT 'PENDING_SYNC',
                        createdAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                connection.execSQL("CREATE INDEX IF NOT EXISTS index_delivery_challans_companyId ON delivery_challans (companyId)")
                connection.execSQL("CREATE INDEX IF NOT EXISTS index_delivery_challans_challanNumber ON delivery_challans (challanNumber)")
            }
        }

        val MIGRATION_18_19 = object : Migration(18, 19) {
            override fun migrate(connection: SQLiteConnection) {
                // 1. Payments: Linkage to Inward Purchase bills
                connection.execSQL("ALTER TABLE payments ADD COLUMN purchaseId INTEGER")
                connection.execSQL("CREATE INDEX IF NOT EXISTS index_payments_purchaseId ON payments (purchaseId)")

                // 2. Companies: WhatsApp Bot & Subscription Tier
                connection.execSQL("ALTER TABLE companies ADD COLUMN whatsappBotEnabled INTEGER NOT NULL DEFAULT 0")
                connection.execSQL("ALTER TABLE companies ADD COLUMN plan TEXT NOT NULL DEFAULT 'STARTER'")
                connection.execSQL("ALTER TABLE companies ADD COLUMN isExpired INTEGER NOT NULL DEFAULT 0")

                // 3. Purchase Items: Total Amount field
                connection.execSQL("ALTER TABLE purchase_items ADD COLUMN totalAmount REAL NOT NULL DEFAULT 0.0")

                // 4. Purchase Orders
                connection.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS purchase_orders (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        companyId INTEGER NOT NULL,
                        supplierId INTEGER NOT NULL,
                        supplierName TEXT NOT NULL DEFAULT '',
                        orderNumber TEXT NOT NULL,
                        orderDate INTEGER NOT NULL DEFAULT 0,
                        expectedDate INTEGER,
                        subtotal REAL NOT NULL DEFAULT 0.0,
                        taxAmount REAL NOT NULL DEFAULT 0.0,
                        totalAmount REAL NOT NULL DEFAULT 0.0,
                        status TEXT NOT NULL DEFAULT 'draft',
                        notes TEXT,
                        clientReferenceId TEXT NOT NULL DEFAULT '',
                        syncStatus TEXT NOT NULL DEFAULT 'PENDING_SYNC',
                        serverOrderId INTEGER,
                        createdAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                connection.execSQL("CREATE INDEX IF NOT EXISTS index_purchase_orders_companyId ON purchase_orders (companyId)")
                connection.execSQL("CREATE INDEX IF NOT EXISTS index_purchase_orders_supplierId ON purchase_orders (supplierId)")
                connection.execSQL("CREATE INDEX IF NOT EXISTS index_purchase_orders_orderNumber ON purchase_orders (orderNumber)")

                // 5. Purchase Order Items
                connection.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS purchase_order_items (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        purchaseOrderId INTEGER NOT NULL,
                        productName TEXT NOT NULL,
                        quantity REAL NOT NULL,
                        unitPrice REAL NOT NULL,
                        gstRate REAL NOT NULL DEFAULT 0.0,
                        taxAmount REAL NOT NULL DEFAULT 0.0,
                        totalAmount REAL NOT NULL DEFAULT 0.0,
                        hsnCode TEXT
                    )
                    """.trimIndent()
                )
                connection.execSQL("CREATE INDEX IF NOT EXISTS index_purchase_order_items_purchaseOrderId ON purchase_order_items (purchaseOrderId)")

                // 6. Debit Notes (Purchase Returns)
                connection.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS debit_notes (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        companyId INTEGER NOT NULL,
                        supplierId INTEGER NOT NULL,
                        supplierName TEXT NOT NULL DEFAULT '',
                        purchaseId INTEGER,
                        originalPurchaseNumber TEXT NOT NULL DEFAULT '',
                        debitNoteNumber TEXT NOT NULL,
                        debitNoteDate INTEGER NOT NULL DEFAULT 0,
                        subtotal REAL NOT NULL DEFAULT 0.0,
                        taxAmount REAL NOT NULL DEFAULT 0.0,
                        totalAmount REAL NOT NULL DEFAULT 0.0,
                        balanceRemaining REAL NOT NULL DEFAULT 0.0,
                        reason TEXT NOT NULL DEFAULT 'Purchase Return',
                        status TEXT NOT NULL DEFAULT 'issued',
                        itemsSummary TEXT NOT NULL DEFAULT '',
                        notes TEXT,
                        clientReferenceId TEXT NOT NULL DEFAULT '',
                        syncStatus TEXT NOT NULL DEFAULT 'PENDING_SYNC',
                        serverDebitNoteId INTEGER,
                        createdAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                connection.execSQL("CREATE INDEX IF NOT EXISTS index_debit_notes_companyId ON debit_notes (companyId)")
                connection.execSQL("CREATE INDEX IF NOT EXISTS index_debit_notes_supplierId ON debit_notes (supplierId)")
                connection.execSQL("CREATE INDEX IF NOT EXISTS index_debit_notes_purchaseId ON debit_notes (purchaseId)")
                connection.execSQL("CREATE INDEX IF NOT EXISTS index_debit_notes_debitNoteNumber ON debit_notes (debitNoteNumber)")

                // 7. Debit Note Items
                connection.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS debit_note_items (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        debitNoteId INTEGER NOT NULL,
                        productName TEXT NOT NULL,
                        quantity REAL NOT NULL,
                        unitPrice REAL NOT NULL,
                        gstRate REAL NOT NULL DEFAULT 0.0,
                        taxAmount REAL NOT NULL DEFAULT 0.0,
                        totalAmount REAL NOT NULL DEFAULT 0.0,
                        hsnCode TEXT
                    )
                    """.trimIndent()
                )
                connection.execSQL("CREATE INDEX IF NOT EXISTS index_debit_note_items_debitNoteId ON debit_note_items (debitNoteId)")
            }
        }

        val MIGRATION_19_20 = object : Migration(19, 20) {
            override fun migrate(connection: SQLiteConnection) {
                connection.execSQL("CREATE INDEX IF NOT EXISTS index_purchase_orders_supplierId ON purchase_orders (supplierId)")
                connection.execSQL("CREATE INDEX IF NOT EXISTS index_debit_notes_supplierId ON debit_notes (supplierId)")
                connection.execSQL("CREATE INDEX IF NOT EXISTS index_debit_notes_purchaseId ON debit_notes (purchaseId)")
            }
        }

        val MIGRATION_20_21 = object : Migration(20, 21) {
            override fun migrate(connection: SQLiteConnection) {
                connection.execSQL("ALTER TABLE products ADD COLUMN isTaxIncluded INTEGER NOT NULL DEFAULT 0")
                connection.execSQL("ALTER TABLE products ADD COLUMN onlinePrice REAL")
            }
        }

        val MIGRATION_21_22 = object : Migration(21, 22) {
            override fun migrate(connection: SQLiteConnection) {
                connection.execSQL("ALTER TABLE companies ADD COLUMN autoRoundOff INTEGER NOT NULL DEFAULT 1")
            }
        }

        val MIGRATION_22_23 = object : Migration(22, 23) {
            override fun migrate(connection: SQLiteConnection) {
                // Backend Migrations 075 & 078: Quotations portal workflow + Pro-Forma support
                connection.execSQL("ALTER TABLE quotations ADD COLUMN docType TEXT NOT NULL DEFAULT 'quotation'")
                connection.execSQL("ALTER TABLE quotations ADD COLUMN proformaNumber TEXT")
                connection.execSQL("ALTER TABLE quotations ADD COLUMN acceptedAt INTEGER")
                connection.execSQL("ALTER TABLE quotations ADD COLUMN declinedAt INTEGER")
                connection.execSQL("ALTER TABLE quotations ADD COLUMN declinedReason TEXT")
                connection.execSQL("CREATE INDEX IF NOT EXISTS index_quotations_docType ON quotations (docType)")

                // Backend Migration 076: Invoice template parity
                connection.execSQL("ALTER TABLE invoices ADD COLUMN invoiceTemplate TEXT NOT NULL DEFAULT 'standard'")

                // Backend Migration 077: Credit note isApplied unlinking parity
                connection.execSQL("ALTER TABLE credit_notes ADD COLUMN isApplied INTEGER NOT NULL DEFAULT 1")

                // Backend Migration 078: Purchase order item partial inward GRN receivedQuantity
                connection.execSQL("ALTER TABLE purchase_order_items ADD COLUMN receivedQuantity REAL NOT NULL DEFAULT 0.0")
            }
        }

        val MIGRATION_23_24 = object : Migration(23, 24) {
            override fun migrate(connection: SQLiteConnection) {
                connection.execSQL("CREATE INDEX IF NOT EXISTS index_sequence_leases_companyId ON sequence_leases (companyId)")
                connection.execSQL("CREATE INDEX IF NOT EXISTS index_leads_companyId ON leads (companyId)")
                connection.execSQL("CREATE INDEX IF NOT EXISTS index_leads_phone ON leads (phone)")
                connection.execSQL("CREATE INDEX IF NOT EXISTS index_suppliers_companyId ON suppliers (companyId)")
                connection.execSQL("CREATE INDEX IF NOT EXISTS index_suppliers_phone ON suppliers (phone)")
            }
        }

        val MIGRATION_24_25 = object : Migration(24, 25) {
            override fun migrate(connection: SQLiteConnection) {
                connection.execSQL("ALTER TABLE products ADD COLUMN categoryId INTEGER")
                connection.execSQL("ALTER TABLE products ADD COLUMN categoryName TEXT")
            }
        }

        val MIGRATION_25_26 = object : Migration(25, 26) {
            override fun migrate(connection: SQLiteConnection) {
                connection.execSQL(
                    "CREATE TABLE IF NOT EXISTS treasury_accounts (" +
                        "id INTEGER NOT NULL PRIMARY KEY, " +
                        "companyId INTEGER NOT NULL, " +
                        "accountName TEXT NOT NULL, " +
                        "accountType TEXT NOT NULL DEFAULT 'bank', " +
                        "accountNumber TEXT, " +
                        "bankIfsc TEXT, " +
                        "bankName TEXT, " +
                        "branchName TEXT, " +
                        "upiId TEXT, " +
                        "openingBalance REAL NOT NULL DEFAULT 0.0, " +
                        "currentBalance REAL NOT NULL DEFAULT 0.0, " +
                        "isDefault INTEGER NOT NULL DEFAULT 0, " +
                        "updatedAt INTEGER NOT NULL DEFAULT 0)"
                )
                connection.execSQL("CREATE INDEX IF NOT EXISTS index_treasury_accounts_companyId ON treasury_accounts (companyId)")
                connection.execSQL(
                    "CREATE TABLE IF NOT EXISTS expenses (" +
                        "id INTEGER NOT NULL PRIMARY KEY, " +
                        "companyId INTEGER NOT NULL, " +
                        "categoryId INTEGER, " +
                        "categoryName TEXT, " +
                        "amount REAL NOT NULL DEFAULT 0.0, " +
                        "paymentMode TEXT NOT NULL DEFAULT 'cash', " +
                        "treasuryAccountId INTEGER, " +
                        "vendorName TEXT, " +
                        "taxRate REAL NOT NULL DEFAULT 0.0, " +
                        "gstAmount REAL NOT NULL DEFAULT 0.0, " +
                        "hsnCode TEXT, " +
                        "notes TEXT, " +
                        "expenseDate TEXT, " +
                        "updatedAt INTEGER NOT NULL DEFAULT 0)"
                )
                connection.execSQL("CREATE INDEX IF NOT EXISTS index_expenses_companyId ON expenses (companyId)")
            }
        }

        val MIGRATION_26_27 = object : Migration(26, 27) {
            override fun migrate(connection: SQLiteConnection) {
                connection.execSQL("ALTER TABLE companies ADD COLUMN invoiceTemplate TEXT NOT NULL DEFAULT 'spreadsheet'")
                connection.execSQL("ALTER TABLE companies ADD COLUMN showHsnOnInvoice INTEGER NOT NULL DEFAULT 1")
                connection.execSQL("ALTER TABLE companies ADD COLUMN showDescOnInvoice INTEGER NOT NULL DEFAULT 1")
                connection.execSQL("ALTER TABLE companies ADD COLUMN showDiscountOnInvoice INTEGER NOT NULL DEFAULT 1")
                connection.execSQL("ALTER TABLE companies ADD COLUMN showPreviousBalance INTEGER NOT NULL DEFAULT 0")
                connection.execSQL("ALTER TABLE companies ADD COLUMN showMobileOnInvoice INTEGER NOT NULL DEFAULT 1")
                connection.execSQL("ALTER TABLE companies ADD COLUMN showUpiQrOnInvoice INTEGER NOT NULL DEFAULT 1")
                connection.execSQL("ALTER TABLE companies ADD COLUMN defaultDueDays INTEGER NOT NULL DEFAULT 15")
                connection.execSQL("ALTER TABLE companies ADD COLUMN negativeStockPolicy TEXT NOT NULL DEFAULT 'warn'")
                connection.execSQL("ALTER TABLE companies ADD COLUMN invoiceNextNumber INTEGER NOT NULL DEFAULT 1")
                connection.execSQL("ALTER TABLE companies ADD COLUMN invoicePadding INTEGER NOT NULL DEFAULT 0")
                connection.execSQL("ALTER TABLE companies ADD COLUMN receiptPrefix TEXT NOT NULL DEFAULT ''")
                connection.execSQL("ALTER TABLE companies ADD COLUMN receiptNextNumber INTEGER NOT NULL DEFAULT 1")
                connection.execSQL("ALTER TABLE companies ADD COLUMN termsAndConditions TEXT NOT NULL DEFAULT ''")
                connection.execSQL("ALTER TABLE companies ADD COLUMN invoiceNotes TEXT NOT NULL DEFAULT ''")
                connection.execSQL("ALTER TABLE companies ADD COLUMN signatureImage TEXT NOT NULL DEFAULT ''")
                connection.execSQL("ALTER TABLE companies ADD COLUMN logoImage TEXT NOT NULL DEFAULT ''")
                connection.execSQL("ALTER TABLE companies ADD COLUMN printerPaper TEXT NOT NULL DEFAULT '58mm'")
                connection.execSQL("ALTER TABLE companies ADD COLUMN thermalLayout TEXT NOT NULL DEFAULT 'compact'")
            }
        }

        val MIGRATION_27_28 = object : Migration(27, 28) {
            override fun migrate(connection: SQLiteConnection) {
                connection.execSQL("ALTER TABLE companies ADD COLUMN quotationTemplate TEXT NOT NULL DEFAULT ''")
                connection.execSQL("ALTER TABLE companies ADD COLUMN creditNoteTemplate TEXT NOT NULL DEFAULT ''")
            }
        }

        val MIGRATION_28_29 = object : Migration(28, 29) {
            override fun migrate(connection: SQLiteConnection) {
                connection.execSQL("ALTER TABLE invoices ADD COLUMN discountType TEXT NOT NULL DEFAULT 'none'")
                connection.execSQL("ALTER TABLE invoices ADD COLUMN discountMode TEXT NOT NULL DEFAULT 'percent'")
                connection.execSQL("ALTER TABLE invoices ADD COLUMN discountValue REAL NOT NULL DEFAULT 0.0")
                connection.execSQL("ALTER TABLE invoices ADD COLUMN discountAmount REAL NOT NULL DEFAULT 0.0")
                connection.execSQL("ALTER TABLE invoices ADD COLUMN isDiscountBeforeTax INTEGER NOT NULL DEFAULT 1")
            }
        }

        val MIGRATION_29_30 = object : Migration(29, 30) {
            override fun migrate(connection: SQLiteConnection) {
                connection.execSQL("ALTER TABLE companies ADD COLUMN multiGodownEnabled INTEGER NOT NULL DEFAULT 0")
                connection.execSQL("ALTER TABLE invoices ADD COLUMN godownId INTEGER")
                connection.execSQL("ALTER TABLE purchases ADD COLUMN godownId INTEGER")
                connection.execSQL("ALTER TABLE purchase_orders ADD COLUMN godownId INTEGER")
                connection.execSQL("ALTER TABLE debit_notes ADD COLUMN godownId INTEGER")
                connection.execSQL("ALTER TABLE credit_notes ADD COLUMN godownId INTEGER")
                connection.execSQL("ALTER TABLE delivery_challans ADD COLUMN godownId INTEGER")
                connection.execSQL("ALTER TABLE stock_adjustments ADD COLUMN godownId INTEGER")

                connection.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS godowns (
                        id INTEGER NOT NULL PRIMARY KEY,
                        companyId INTEGER NOT NULL,
                        name TEXT NOT NULL,
                        code TEXT,
                        address TEXT,
                        city TEXT,
                        pincode TEXT,
                        managerName TEXT,
                        phone TEXT,
                        isDefault INTEGER NOT NULL DEFAULT 0,
                        isActive INTEGER NOT NULL DEFAULT 1,
                        distinctProducts INTEGER NOT NULL DEFAULT 0,
                        totalStockQuantity REAL NOT NULL DEFAULT 0.0,
                        costValuation REAL NOT NULL DEFAULT 0.0,
                        retailValuation REAL NOT NULL DEFAULT 0.0,
                        updatedAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                connection.execSQL("CREATE INDEX IF NOT EXISTS index_godowns_companyId ON godowns (companyId)")

                connection.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS godown_stocks (
                        id INTEGER NOT NULL PRIMARY KEY,
                        companyId INTEGER NOT NULL,
                        godownId INTEGER NOT NULL,
                        productId INTEGER NOT NULL,
                        batchId INTEGER,
                        productName TEXT NOT NULL DEFAULT '',
                        sku TEXT,
                        unit TEXT NOT NULL DEFAULT 'PCS',
                        batchNumber TEXT,
                        expiryDate TEXT,
                        quantity REAL NOT NULL DEFAULT 0.0,
                        purchasePrice REAL NOT NULL DEFAULT 0.0,
                        defaultPrice REAL NOT NULL DEFAULT 0.0,
                        costValuation REAL NOT NULL DEFAULT 0.0,
                        updatedAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                connection.execSQL("CREATE INDEX IF NOT EXISTS index_godown_stocks_companyId ON godown_stocks (companyId)")
                connection.execSQL("CREATE INDEX IF NOT EXISTS index_godown_stocks_companyId_godownId_productId ON godown_stocks (companyId, godownId, productId)")

                connection.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS stock_transfers (
                        id INTEGER NOT NULL PRIMARY KEY,
                        companyId INTEGER NOT NULL,
                        transferNumber TEXT NOT NULL DEFAULT '',
                        transferDate TEXT,
                        sourceGodownId INTEGER NOT NULL DEFAULT 0,
                        destinationGodownId INTEGER NOT NULL DEFAULT 0,
                        sourceGodownName TEXT NOT NULL DEFAULT '',
                        destinationGodownName TEXT NOT NULL DEFAULT '',
                        status TEXT NOT NULL DEFAULT 'completed',
                        vehicleNumber TEXT,
                        notes TEXT,
                        itemCount INTEGER NOT NULL DEFAULT 0,
                        totalQuantity REAL NOT NULL DEFAULT 0.0,
                        updatedAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                connection.execSQL("CREATE INDEX IF NOT EXISTS index_stock_transfers_companyId ON stock_transfers (companyId)")
            }
        }

        val MIGRATION_30_31 = object : Migration(30, 31) {
            override fun migrate(connection: SQLiteConnection) {
                connection.execSQL("ALTER TABLE purchases ADD COLUMN paidAmount REAL NOT NULL DEFAULT 0.0")
            }
        }

        val MIGRATION_31_32 = object : Migration(31, 32) {
            override fun migrate(connection: SQLiteConnection) {
                connection.execSQL("ALTER TABLE quotations ADD COLUMN discountType TEXT NOT NULL DEFAULT 'none'")
                connection.execSQL("ALTER TABLE quotations ADD COLUMN discountMode TEXT NOT NULL DEFAULT 'percent'")
                connection.execSQL("ALTER TABLE quotations ADD COLUMN discountValue REAL NOT NULL DEFAULT 0.0")
                connection.execSQL("ALTER TABLE quotations ADD COLUMN discountAmount REAL NOT NULL DEFAULT 0.0")
                connection.execSQL("ALTER TABLE quotations ADD COLUMN isDiscountBeforeTax INTEGER NOT NULL DEFAULT 1")
            }
        }

        val MIGRATION_32_33 = object : Migration(32, 33) {
            override fun migrate(connection: SQLiteConnection) {
                // Invoices billing/shipping address & dates parity
                connection.execSQL("ALTER TABLE invoices ADD COLUMN invoiceDate TEXT")
                connection.execSQL("ALTER TABLE invoices ADD COLUMN dueDate TEXT")
                connection.execSQL("ALTER TABLE invoices ADD COLUMN orderRef TEXT")
                connection.execSQL("ALTER TABLE invoices ADD COLUMN billingAddressId INTEGER")
                connection.execSQL("ALTER TABLE invoices ADD COLUMN billingName TEXT")
                connection.execSQL("ALTER TABLE invoices ADD COLUMN billingPhone TEXT")
                connection.execSQL("ALTER TABLE invoices ADD COLUMN billingAddress TEXT")
                connection.execSQL("ALTER TABLE invoices ADD COLUMN billingCity TEXT")
                connection.execSQL("ALTER TABLE invoices ADD COLUMN billingState TEXT")
                connection.execSQL("ALTER TABLE invoices ADD COLUMN billingPincode TEXT")
                connection.execSQL("ALTER TABLE invoices ADD COLUMN shippingAddressId INTEGER")
                connection.execSQL("ALTER TABLE invoices ADD COLUMN shippingName TEXT")
                connection.execSQL("ALTER TABLE invoices ADD COLUMN shippingPhone TEXT")
                connection.execSQL("ALTER TABLE invoices ADD COLUMN shippingAddress TEXT")
                connection.execSQL("ALTER TABLE invoices ADD COLUMN shippingCity TEXT")
                connection.execSQL("ALTER TABLE invoices ADD COLUMN shippingState TEXT")
                connection.execSQL("ALTER TABLE invoices ADD COLUMN shippingPincode TEXT")

                // Products service/MRP/alternate unit parity
                connection.execSQL("ALTER TABLE products ADD COLUMN itemType TEXT NOT NULL DEFAULT 'product'")
                connection.execSQL("ALTER TABLE products ADD COLUMN mrp REAL")
                connection.execSQL("ALTER TABLE products ADD COLUMN description TEXT")
                connection.execSQL("ALTER TABLE products ADD COLUMN alternateUnit TEXT")
                connection.execSQL("ALTER TABLE products ADD COLUMN unitConversionRate REAL")

                // Customers shipping/credit terms/email/pincode parity
                connection.execSQL("ALTER TABLE customers ADD COLUMN email TEXT NOT NULL DEFAULT ''")
                connection.execSQL("ALTER TABLE customers ADD COLUMN pincode TEXT NOT NULL DEFAULT ''")
                connection.execSQL("ALTER TABLE customers ADD COLUMN shippingName TEXT NOT NULL DEFAULT ''")
                connection.execSQL("ALTER TABLE customers ADD COLUMN shippingPhone TEXT NOT NULL DEFAULT ''")
                connection.execSQL("ALTER TABLE customers ADD COLUMN shippingAddress TEXT NOT NULL DEFAULT ''")
                connection.execSQL("ALTER TABLE customers ADD COLUMN shippingCity TEXT NOT NULL DEFAULT ''")
                connection.execSQL("ALTER TABLE customers ADD COLUMN shippingState TEXT NOT NULL DEFAULT ''")
                connection.execSQL("ALTER TABLE customers ADD COLUMN shippingPincode TEXT NOT NULL DEFAULT ''")
                connection.execSQL("ALTER TABLE customers ADD COLUMN creditPeriodDays INTEGER NOT NULL DEFAULT 30")
                connection.execSQL("ALTER TABLE customers ADD COLUMN overdueInterestRate REAL NOT NULL DEFAULT 0.0")

                // Quotations billing/shipping address & quotation date parity
                connection.execSQL("ALTER TABLE quotations ADD COLUMN quotationDate TEXT")
                connection.execSQL("ALTER TABLE quotations ADD COLUMN billingAddress TEXT")
                connection.execSQL("ALTER TABLE quotations ADD COLUMN billingCity TEXT")
                connection.execSQL("ALTER TABLE quotations ADD COLUMN billingState TEXT")
                connection.execSQL("ALTER TABLE quotations ADD COLUMN billingPincode TEXT")
                connection.execSQL("ALTER TABLE quotations ADD COLUMN shippingAddress TEXT")
                connection.execSQL("ALTER TABLE quotations ADD COLUMN shippingCity TEXT")
                connection.execSQL("ALTER TABLE quotations ADD COLUMN shippingState TEXT")
                connection.execSQL("ALTER TABLE quotations ADD COLUMN shippingPincode TEXT")
            }
        }

        val MIGRATION_33_34 = object : Migration(33, 34) {
            override fun migrate(connection: SQLiteConnection) {
                connection.execSQL("ALTER TABLE sequence_leases ADD COLUMN padding INTEGER NOT NULL DEFAULT 4")
                connection.execSQL("ALTER TABLE sequence_leases ADD COLUMN formatStyle TEXT NOT NULL DEFAULT 'fy_slash'")
                connection.execSQL("ALTER TABLE sequence_leases ADD COLUMN seriesMode TEXT NOT NULL DEFAULT 'shared_range'")
                connection.execSQL("ALTER TABLE sequence_leases ADD COLUMN deviceTag TEXT NOT NULL DEFAULT ''")
                connection.execSQL("ALTER TABLE invoices ADD COLUMN syncError TEXT")
            }
        }

        val MIGRATION_34_35 = object : Migration(34, 35) {
            override fun migrate(connection: SQLiteConnection) {
                connection.execSQL("ALTER TABLE companies ADD COLUMN showAttentionOnInvoice INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_35_36 = object : Migration(35, 36) {
            override fun migrate(connection: SQLiteConnection) {
                connection.execSQL("ALTER TABLE payments ADD COLUMN allocationsJson TEXT DEFAULT NULL")
                connection.execSQL("ALTER TABLE payments ADD COLUMN referenceNo TEXT DEFAULT NULL")
                connection.execSQL("ALTER TABLE payments ADD COLUMN treasuryAccountId INTEGER DEFAULT NULL")
                connection.execSQL("ALTER TABLE payments ADD COLUMN tdsAmount REAL NOT NULL DEFAULT 0.0")
                connection.execSQL("ALTER TABLE payments ADD COLUMN paidAtEpochMs INTEGER DEFAULT NULL")
                connection.execSQL("ALTER TABLE payments ADD COLUMN unallocatedAmount REAL NOT NULL DEFAULT 0.0")
            }
        }

        val MIGRATION_36_37 = object : Migration(36, 37) {
            override fun migrate(connection: SQLiteConnection) {
                connection.execSQL("ALTER TABLE purchases ADD COLUMN supplierState TEXT NOT NULL DEFAULT ''")
                connection.execSQL("ALTER TABLE purchases ADD COLUMN supplierGstin TEXT NOT NULL DEFAULT ''")
                connection.execSQL("ALTER TABLE purchases ADD COLUMN treasuryAccountId INTEGER DEFAULT NULL")
                connection.execSQL("ALTER TABLE purchase_items ADD COLUMN productId INTEGER DEFAULT NULL")
            }
        }

        val MIGRATION_37_38 = object : Migration(37, 38) {
            override fun migrate(connection: SQLiteConnection) {
                connection.execSQL("ALTER TABLE companies ADD COLUMN isSuspended INTEGER NOT NULL DEFAULT 0")
                connection.execSQL("ALTER TABLE credit_notes ADD COLUMN discountType TEXT DEFAULT NULL")
                connection.execSQL("ALTER TABLE credit_notes ADD COLUMN discountMode TEXT DEFAULT NULL")
                connection.execSQL("ALTER TABLE credit_notes ADD COLUMN discountValue REAL NOT NULL DEFAULT 0.0")
                connection.execSQL("ALTER TABLE credit_notes ADD COLUMN discountAmount REAL NOT NULL DEFAULT 0.0")
                connection.execSQL("ALTER TABLE credit_notes ADD COLUMN isDiscountBeforeTax INTEGER NOT NULL DEFAULT 1")
            }
        }

        private val ALL_TABLES_PREFS_CLEANUP = Unit

        fun buildDatabase(builder: RoomDatabase.Builder<ChopdaDatabase> = createChopdaDatabaseBuilder()): ChopdaDatabase {
            return builder
                .setJournalMode(RoomDatabase.JournalMode.WRITE_AHEAD_LOGGING)
                .addMigrations(
                    MIGRATION_9_10,
                    MIGRATION_10_11,
                    MIGRATION_11_12,
                    MIGRATION_12_13,
                    MIGRATION_13_14,
                    MIGRATION_14_15,
                    MIGRATION_15_16,
                    MIGRATION_16_17,
                    MIGRATION_17_18,
                    MIGRATION_18_19,
                    MIGRATION_19_20,
                    MIGRATION_20_21,
                    MIGRATION_21_22,
                    MIGRATION_22_23,
                    MIGRATION_23_24,
                    MIGRATION_24_25,
                    MIGRATION_25_26,
                    MIGRATION_26_27,
                    MIGRATION_27_28,
                    MIGRATION_28_29,
                    MIGRATION_29_30,
                    MIGRATION_30_31,
                    MIGRATION_31_32,
                    MIGRATION_32_33,
                    MIGRATION_33_34,
                    MIGRATION_34_35,
                    MIGRATION_35_36,
                    MIGRATION_36_37,
                    MIGRATION_37_38
                )
                .addCallback(object : Callback() {
                    override fun onOpen(connection: SQLiteConnection) {
                        super.onOpen(connection)
                        try {
                            connection.execSQL("PRAGMA synchronous = NORMAL")
                            connection.execSQL("PRAGMA temp_store = MEMORY")
                        } catch (e: Exception) {
                            platformLog("warn", "ChopdaDatabase", "Could not apply SQLite pragmas: ${e.message}")
                        }
                    }
                })
                .build()
        }

        fun getInstance(): ChopdaDatabase {
            return INSTANCE ?: run {
                val created = buildDatabase()
                if (INSTANCE == null) INSTANCE = created
                INSTANCE!!
            }
        }
    }
}
