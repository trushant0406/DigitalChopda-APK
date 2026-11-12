package com.digitalchopda.app.presentation.party

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.digitalchopda.app.DigitalChopdaApplication
import com.digitalchopda.app.data.repository.CompanyRepository
import com.digitalchopda.app.data.repository.CustomerRepository
import com.digitalchopda.app.data.repository.PurchaseRepository
import com.digitalchopda.app.presentation.billing.CreateInvoiceScreen

/**
 * 📥 Inward Purchase Bill Entry - Universal Document Engine Facade
 * Delegates 100% to CreateInvoiceScreen in 'purchase' mode:
 * - Shared Bento Grid layout with identical spacing and design tokens
 * - Dynamic Vendor / Supplier metadata fields (Bill # and Bill Date)
 * - Full catalog search, barcode scanner, speech-to-text, and steppers
 * - Zero-breakage signature preservation
 */
@Composable
fun RecordPurchaseScreen(
    companyRepository: CompanyRepository,
    purchaseRepository: PurchaseRepository,
    customerRepository: CustomerRepository? = null,
    supplierId: Long = 0L,
    supplierName: String = "",
    onNavigateBack: () -> Unit,
    onPurchaseRecorded: () -> Unit = {}
) {
    val context = LocalContext.current
    val app = context.applicationContext as DigitalChopdaApplication

    CreateInvoiceScreen(
        billingRepository = app.billingRepository,
        companyRepository = companyRepository,
        inventoryRepository = app.inventoryRepository,
        customerRepository = customerRepository ?: app.customerRepository,
        pdfGenerator = app.pdfGenerator,
        printerManager = app.printerManager,
        productRepository = app.productRepository,
        quotationRepository = app.quotationRepository,
        purchaseRepository = purchaseRepository,
        creditNoteRepository = app.creditNoteRepository,
        initialMode = "purchase",
        initialPartyId = supplierId,
        initialPartyName = supplierName,
        onNavigateBack = onNavigateBack,
        onPurchaseRecorded = onPurchaseRecorded
    )
}
