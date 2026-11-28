package com.digitalchopda.app.presentation.party

import android.view.ViewGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.digitalchopda.app.DigitalChopdaApplication
import com.digitalchopda.app.data.repository.CustomerRepository
import com.digitalchopda.app.data.repository.PurchaseRepository
import com.digitalchopda.app.presentation.billing.CreateInvoiceScreen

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
    onPurchaseRecorded: () -> Unit
) {
    val context = LocalContext.current
    val app = context.applicationContext as DigitalChopdaApplication

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        val dialogView = LocalView.current
        DisposableEffect(dialogView) {
            val window = (dialogView.parent as? DialogWindowProvider)?.window
            window?.setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            onDispose {}
        }

        CreateInvoiceScreen(
            billingRepository = app.billingRepository,
            companyRepository = app.companyRepository,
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
            onNavigateBack = onDismiss,
            onPurchaseRecorded = {
                onPurchaseRecorded()
                onDismiss()
            }
        )
    }
}
