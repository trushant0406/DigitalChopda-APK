package com.digitalchopda.shared.presentation.party

import androidx.compose.runtime.Composable
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.digitalchopda.shared.LocalChopdaContainer
import com.digitalchopda.shared.data.repository.CustomerRepository
import com.digitalchopda.shared.data.repository.PurchaseRepository
import com.digitalchopda.shared.presentation.billing.CreateInvoiceScreen

/**
 * Unified Record Inward Purchase Bill modal.
 * Delegates 100% to CreateInvoiceScreen in "purchase" mode so every purchase entry point
 * shares identical UI, catalog product dropdown, quick chips, barcode scanner, and item editing.
 */
@Composable
fun RecordPurchaseDialog(
    companyId: Long,
    supplierId: Long = 0L,
    supplierName: String = "",
    purchaseRepository: PurchaseRepository,
    customerRepository: CustomerRepository? = null,
    onDismiss: () -> Unit,
    onPurchaseRecorded: () -> Unit,
    onNavigateToPdfViewer: (filePath: String, invoiceId: Long, customerName: String, customerPhone: String, invoiceNumber: String, docType: String, serverOrderId: Long) -> Unit = { _, _, _, _, _, _, _ -> },
    onNavigateToDocumentDetail: (docType: String, docId: Long) -> Unit = { _, _ -> }
) {
    val container = LocalChopdaContainer.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        )
    ) {
        CreateInvoiceScreen(
            billingRepository = container.billingRepository,
            companyRepository = container.companyRepository,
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
            onNavigateBack = onDismiss,
            onPurchaseRecorded = {
                onPurchaseRecorded()
            },
            onNavigateToPdfViewer = { filePath, invoiceId, customerName, customerPhone, invoiceNumber, docType, serverOrderId ->
                onDismiss()
                onNavigateToPdfViewer(filePath, invoiceId, customerName, customerPhone, invoiceNumber, docType, serverOrderId)
            },
            onNavigateToDocumentDetail = { dType, dId ->
                onDismiss()
                onNavigateToDocumentDetail(dType, dId)
            }
        )
    }
}
