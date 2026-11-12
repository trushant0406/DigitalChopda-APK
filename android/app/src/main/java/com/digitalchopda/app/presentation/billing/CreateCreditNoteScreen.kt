package com.digitalchopda.app.presentation.billing

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.digitalchopda.app.DigitalChopdaApplication
import com.digitalchopda.app.core.document.InvoicePdfGenerator
import com.digitalchopda.app.data.local.entity.CreditNoteEntity
import com.digitalchopda.app.data.repository.BillingRepository
import com.digitalchopda.app.data.repository.CompanyRepository
import com.digitalchopda.app.data.repository.CreditNoteRepository
import com.digitalchopda.app.data.repository.CustomerRepository
import java.io.File

/**
 * 🧾 Sales Return / Credit Note Entry - Universal Document Engine Facade
 * Delegates 100% to CreateInvoiceScreen in 'credit_note' mode:
 * - Shared Bento Grid layout with identical spacing and design tokens
 * - Dynamic Return Reason and Original Bill Reference selectors
 * - Full catalog search, barcode scanner, speech-to-text, and steppers
 * - Zero-breakage signature preservation
 */
@Composable
fun CreateCreditNoteScreen(
    companyRepository: CompanyRepository,
    customerRepository: CustomerRepository,
    billingRepository: BillingRepository,
    creditNoteRepository: CreditNoteRepository,
    pdfGenerator: InvoicePdfGenerator,
    initialInvoiceId: Long? = null,
    initialCustomerId: Long? = null,
    onNavigateBack: () -> Unit,
    onNavigateToPdfViewer: (filePath: String, invoiceId: Long, customerName: String, customerPhone: String, invoiceNumber: String, docType: String, serverOrderId: Long) -> Unit = { _, _, _, _, _, _, _ -> },
    onCreditNoteCreated: (CreditNoteEntity, File) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val app = context.applicationContext as DigitalChopdaApplication

    CreateInvoiceScreen(
        billingRepository = billingRepository,
        companyRepository = companyRepository,
        inventoryRepository = app.inventoryRepository,
        customerRepository = customerRepository,
        pdfGenerator = pdfGenerator,
        printerManager = app.printerManager,
        productRepository = app.productRepository,
        quotationRepository = app.quotationRepository,
        purchaseRepository = app.purchaseRepository,
        creditNoteRepository = creditNoteRepository,
        initialMode = "credit_note",
        initialPartyId = initialCustomerId ?: 0L,
        initialInvoiceId = initialInvoiceId ?: 0L,
        onNavigateBack = onNavigateBack,
        onNavigateToPdfViewer = onNavigateToPdfViewer,
        onCreditNoteCreated = onCreditNoteCreated
    )
}
