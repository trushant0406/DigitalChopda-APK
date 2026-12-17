package com.digitalchopda.shared.presentation.party

import androidx.compose.runtime.Composable
import com.digitalchopda.shared.LocalChopdaContainer
import com.digitalchopda.shared.data.repository.CompanyRepository
import com.digitalchopda.shared.data.repository.CustomerRepository
import com.digitalchopda.shared.data.repository.PurchaseRepository
import com.digitalchopda.shared.presentation.billing.CreateInvoiceScreen

/**
 * 📥 Inward Purchase Bill Entry - Universal Document Engine Facade
 */
@Composable
fun RecordPurchaseScreen(
    companyRepository: CompanyRepository,
    purchaseRepository: PurchaseRepository,
    customerRepository: CustomerRepository? = null,
    supplierId: Long = 0L,
    supplierName: String = "",
    onNavigateBack: () -> Unit,
    onPurchaseRecorded: () -> Unit = {},
    onNavigateToPdfViewer: (filePath: String, invoiceId: Long, customerName: String, customerPhone: String, invoiceNumber: String, docType: String, serverOrderId: Long) -> Unit = { _, _, _, _, _, _, _ -> },
    onNavigateToDocumentDetail: (docType: String, docId: Long) -> Unit = { _, _ -> }
) {
    val container = LocalChopdaContainer.current

    CreateInvoiceScreen(
        billingRepository = container.billingRepository,
        companyRepository = companyRepository,
        inventoryRepository = container.inventoryRepository,
        customerRepository = customerRepository ?: container.customerRepository,
        pdfStorage = container.pdfStorage,
        productRepository = container.productRepository,
        quotationRepository = container.quotationRepository,
        purchaseRepository = purchaseRepository,
        creditNoteRepository = container.creditNoteRepository,
        initialMode = "purchase",
        initialPartyId = supplierId,
        initialPartyName = supplierName,
        onNavigateBack = onNavigateBack,
        onPurchaseRecorded = onPurchaseRecorded,
        onNavigateToPdfViewer = onNavigateToPdfViewer,
        onNavigateToDocumentDetail = onNavigateToDocumentDetail
    )
}
