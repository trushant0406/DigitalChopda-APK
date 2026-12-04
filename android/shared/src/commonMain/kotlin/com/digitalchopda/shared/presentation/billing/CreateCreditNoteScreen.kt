package com.digitalchopda.shared.presentation.billing

import androidx.compose.runtime.Composable
import com.digitalchopda.shared.LocalChopdaContainer
import com.digitalchopda.shared.data.local.entity.CreditNoteEntity
import com.digitalchopda.shared.data.repository.BillingRepository
import com.digitalchopda.shared.data.repository.CompanyRepository
import com.digitalchopda.shared.data.repository.CreditNoteRepository
import com.digitalchopda.shared.data.repository.CustomerRepository

/**
 * 🧾 Sales Return / Credit Note Entry - Universal Document Engine Facade
 */
@Composable
fun CreateCreditNoteScreen(
    companyRepository: CompanyRepository,
    customerRepository: CustomerRepository,
    billingRepository: BillingRepository,
    creditNoteRepository: CreditNoteRepository,
    initialInvoiceId: Long? = null,
    initialCustomerId: Long? = null,
    onNavigateBack: () -> Unit,
    onNavigateToPdfViewer: (filePath: String, invoiceId: Long, customerName: String, customerPhone: String, invoiceNumber: String, docType: String, serverOrderId: Long) -> Unit = { _, _, _, _, _, _, _ -> },
    onCreditNoteCreated: (CreditNoteEntity, String) -> Unit = { _, _ -> }
) {
    val container = LocalChopdaContainer.current

    CreateInvoiceScreen(
        billingRepository = billingRepository,
        companyRepository = companyRepository,
        inventoryRepository = container.inventoryRepository,
        customerRepository = customerRepository,
        pdfStorage = container.pdfStorage,
        productRepository = container.productRepository,
        quotationRepository = container.quotationRepository,
        purchaseRepository = container.purchaseRepository,
        creditNoteRepository = creditNoteRepository,
        initialMode = "credit_note",
        initialPartyId = initialCustomerId ?: 0L,
        initialInvoiceId = initialInvoiceId ?: 0L,
        onNavigateBack = onNavigateBack,
        onNavigateToPdfViewer = onNavigateToPdfViewer,
        onCreditNoteCreated = onCreditNoteCreated
    )
}
