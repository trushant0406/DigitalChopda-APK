package com.digitalchopda.shared.presentation.billing

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.AssignmentReturn
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Transform
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Warning
import com.digitalchopda.shared.core.designsystem.ChopdaModalDialog
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.debounce
import com.digitalchopda.shared.core.designsystem.AccentIndigo
import com.digitalchopda.shared.core.designsystem.BentoAmberInk
import com.digitalchopda.shared.core.designsystem.BentoAmberTint
import com.digitalchopda.shared.core.designsystem.BentoBlueInk
import com.digitalchopda.shared.core.designsystem.BentoBlueTint
import com.digitalchopda.shared.core.designsystem.BentoEmeraldInk
import com.digitalchopda.shared.core.designsystem.BentoEmeraldTint
import com.digitalchopda.shared.core.designsystem.BentoRoseInk
import com.digitalchopda.shared.core.designsystem.BentoRoseTint
import com.digitalchopda.shared.core.designsystem.BrandAccentSoft
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueBorder
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk
import com.digitalchopda.shared.core.designsystem.ChopdaBorder
import com.digitalchopda.shared.core.designsystem.ChopdaBorderSubtle
import com.digitalchopda.shared.core.designsystem.ChopdaCanvas
import com.digitalchopda.shared.core.designsystem.ChopdaCircleBackButton
import com.digitalchopda.shared.core.designsystem.ChopdaConfirmDialog
import com.digitalchopda.shared.core.designsystem.ChopdaDocumentProgressOverlay
import com.digitalchopda.shared.core.designsystem.ChopdaGroupedCard
import com.digitalchopda.shared.core.designsystem.ChopdaStatusChip
import com.digitalchopda.shared.core.designsystem.ChopdaSurface
import com.digitalchopda.shared.core.designsystem.ChopdaSurfaceVariant
import com.digitalchopda.shared.core.designsystem.ChopdaTone
import com.digitalchopda.shared.core.document.ReportExportHelper
import com.digitalchopda.shared.core.designsystem.DangerRed
import com.digitalchopda.shared.core.designsystem.EmeraldJama
import com.digitalchopda.shared.core.designsystem.StickyFooterBorder
import com.digitalchopda.shared.core.designsystem.StickyFooterTint
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextPrimary
import com.digitalchopda.shared.core.designsystem.TextSubtle
import com.digitalchopda.shared.core.designsystem.WarningAmber
import com.digitalchopda.shared.core.localization.LocalAppStrings
import com.digitalchopda.shared.core.designsystem.bouncyClick
import com.digitalchopda.shared.core.designsystem.getAvatarColors
import androidx.compose.foundation.clickable
import com.digitalchopda.shared.LocalChopdaContainer
import com.digitalchopda.shared.PdfScratchStorage
import com.digitalchopda.shared.platformFormatDate
import com.digitalchopda.shared.core.document.DocumentItemParser
import com.digitalchopda.shared.data.local.entity.CreditNoteEntity
import com.digitalchopda.shared.data.local.entity.InvoiceEntity
import com.digitalchopda.shared.data.local.entity.QuotationEntity
import com.digitalchopda.shared.domain.model.Purchase
import com.digitalchopda.shared.data.repository.BillingRepository
import com.digitalchopda.shared.data.repository.CompanyRepository
import com.digitalchopda.shared.data.repository.CreditNoteRepository
import com.digitalchopda.shared.data.repository.CustomerRepository
import com.digitalchopda.shared.data.repository.QuotationRepository
import com.digitalchopda.shared.presentation.party.RecordPaymentDialog
import com.digitalchopda.shared.data.repository.toDomain
import androidx.compose.material.icons.filled.ArrowDownward
import com.digitalchopda.shared.domain.model.Company
import com.digitalchopda.shared.domain.model.LineItem
import com.digitalchopda.shared.util.CurrencyFormatter
import com.digitalchopda.shared.util.formatINR
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed class DocumentModel {
    data class InvoiceDoc(val entity: InvoiceEntity) : DocumentModel()
    data class QuotationDoc(val entity: QuotationEntity) : DocumentModel()
    data class CreditNoteDoc(val entity: CreditNoteEntity) : DocumentModel()
    data class PurchaseDoc(val entity: Purchase, val supplierName: String, val supplierPhone: String) : DocumentModel()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentDetailScreen(
    docType: String, // "invoice", "quotation", "credit_note"
    docId: Long,
    companyRepository: CompanyRepository,
    billingRepository: BillingRepository,
    quotationRepository: QuotationRepository,
    creditNoteRepository: CreditNoteRepository,
    pdfStorage: PdfScratchStorage? = null,
    customerRepository: CustomerRepository? = null,
    onNavigateBack: () -> Unit,
    onNavigateToEdit: (docType: String, docId: Long) -> Unit,
    onNavigateToClone: (docType: String, docId: Long) -> Unit = { _, _ -> },
    onNavigateToPdfViewer: (filePath: String, invoiceId: Long, customerName: String, customerPhone: String, invoiceNumber: String, docType: String, serverOrderId: Long) -> Unit = { _, _, _, _, _, _, _ -> },
    onNavigateToPaymentDetail: (paymentId: Long) -> Unit = {},
    onNavigateToCreateCreditNote: (orderId: Long) -> Unit = {},
    onNavigateToDocumentDetail: (docType: String, docId: Long) -> Unit = { _, _ -> }
) {
    val container = LocalChopdaContainer.current
    val strings = LocalAppStrings.current
    val resolvedPdfStorage = pdfStorage ?: container.pdfStorage
    val scope = rememberCoroutineScope()

    var activeCompany by remember {
        mutableStateOf(
            Company(
                id = 1L,
                firmName = "",
                ownerName = "",
                gstin = "",
                phone = "",
                address = "",
                isActive = true
            )
        )
    }

    var document by remember { mutableStateOf<DocumentModel?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var isGeneratingPdf by remember { mutableStateOf(false) }
    var activePdfJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    var pdfOverlayBadge by remember { mutableStateOf("DOCUMENT") }
    var pdfOverlayTitle by remember { mutableStateOf("Preparing Document...") }
    var pdfOverlaySubtitle by remember { mutableStateOf("Formatting GST document layout") }
    var instantCopyHandler by remember { mutableStateOf<(() -> Unit)?>(null) }
    var showReceivePaymentDialog by remember { mutableStateOf(false) }
    var isUpdatingFulfillment by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var showDeleteCreditNoteModal by remember { mutableStateOf(false) }
    var creditNoteModalInitialAction by remember { mutableStateOf(DeleteCreditNoteActionType.UNLINK) }
    var creditNoteImpactForVoid by remember { mutableStateOf<com.digitalchopda.shared.network.ApiCreditNoteImpactResponse?>(null) }
    var isAnalyzingCreditNoteDelete by remember { mutableStateOf(false) }
    var isSubmittingCreditNoteDelete by remember { mutableStateOf(false) }
    var creditNoteDeleteError by remember { mutableStateOf<String?>(null) }
    var showConvertConfirmDialog by remember { mutableStateOf(false) }
    var showEditImpactWarning by remember { mutableStateOf(false) }
    var showRevisionHistoryDialog by remember { mutableStateOf(false) }
    var showActivityHistorySheet by remember { mutableStateOf(false) }
    var activityHistoryItems by remember { mutableStateOf<List<kotlinx.serialization.json.JsonObject>>(emptyList()) }
    var isLoadingActivityHistory by remember { mutableStateOf(false) }
    var showOverflowMenu by remember { mutableStateOf(false) }
    var orderImpact by remember { mutableStateOf<com.digitalchopda.shared.network.ApiOrderImpactResponse?>(null) }
    var isLoadingImpact by remember { mutableStateOf(false) }
    var showBlockedDeleteModal by remember { mutableStateOf(false) }
    var showEwayBillModal by remember { mutableStateOf(false) }
    var lockedProFeatureTitle by remember { mutableStateOf<String?>(null) }
    var lockedProFeatureDesc by remember { mutableStateOf("") }
    var showSubscriptionDialog by remember { mutableStateOf(false) }
    var linkedTabIndex by remember { mutableIntStateOf(0) }
    var paymentForDeleteModal by remember { mutableStateOf<com.digitalchopda.shared.network.ApiOrderImpactPaymentDto?>(null) }
    var showPurchasePayDialog by remember { mutableStateOf(false) }
    var showPurchaseDebitNoteDialog by remember { mutableStateOf(false) }
    var purchaseDeleteImpact by remember { mutableStateOf<com.digitalchopda.shared.network.ApiPurchaseImpactResponse?>(null) }
    var showPurchaseDeleteBlockedDialog by remember { mutableStateOf(false) }
    var showPurchaseDeleteSettlementDialog by remember { mutableStateOf(false) }
    var paymentImpactResponse by remember { mutableStateOf<com.digitalchopda.shared.network.ApiPaymentImpactResponse?>(null) }
    var isAnalyzingPaymentDelete by remember { mutableStateOf(false) }
    var isSubmittingPaymentDelete by remember { mutableStateOf(false) }
    var paymentDeleteError by remember { mutableStateOf<String?>(null) }
    var availableCreditsResp by remember { mutableStateOf<com.digitalchopda.shared.network.ApiAvailableCreditsResponse?>(null) }
    var creditNoteLiveDetail by remember { mutableStateOf<com.digitalchopda.shared.network.ApiCreditNoteDto?>(null) }
    var showApplyCreditsModal by remember { mutableStateOf(false) }
    var showApplyCnModal by remember { mutableStateOf(false) }
    var cnUnpaidInvoices by remember { mutableStateOf<List<com.digitalchopda.shared.network.ApiUnpaidInvoiceDto>>(emptyList()) }
    var isApplyingCredits by remember { mutableStateOf(false) }
    var applyModalError by remember { mutableStateOf<String?>(null) }
    val detailScrollState = rememberScrollState()
    var paymentsCardY by remember { mutableIntStateOf(0) }

    suspend fun resolveServerCustomerId(localId: Long?, name: String, phone: String): Long? {
        val repo = customerRepository ?: return localId?.takeIf { it > 0L }
        val cust = withContext(Dispatchers.Default) {
            (localId?.takeIf { it > 0L }?.let { repo.getCustomerById(it) })
                ?: (if (name.isNotBlank() && phone.isNotBlank()) repo.getCustomerByNameAndPhone(activeCompany.id, name, phone) else null)
                ?: phone.takeIf { it.isNotBlank() }?.let { repo.getCustomerByPhone(activeCompany.id, it) }
        }
        return if (cust != null) {
            cust.serverContactId?.takeIf { it > 0L }
        } else {
            localId?.takeIf { it > 0L }
        }
    }

    suspend fun refreshOrderImpactIfInvoice() {
        val cnDoc = document as? DocumentModel.CreditNoteDoc
        if (cnDoc != null) {
            val srvCnId = cnDoc.entity.serverCreditNoteId?.takeIf { it > 0L }
            if (srvCnId != null) {
                creditNoteLiveDetail = withContext(Dispatchers.Default) {
                    customerRepository?.fetchCreditNoteDetail(srvCnId)?.getOrNull()
                }
            }
        }
        val invRaw = (document as? DocumentModel.InvoiceDoc)?.entity ?: return
        isLoadingImpact = true
        try {
            val liveSrvInv = withContext(Dispatchers.Default) {
                val sId = invRaw.serverOrderId?.takeIf { it > 0L }
                if (sId != null) {
                    billingRepository.refreshInvoiceFromServer(invRaw.id, sId)
                } else {
                    billingRepository.syncInvoiceById(invRaw.id).getOrNull()?.also { synced ->
                        synced.serverOrderId?.takeIf { it > 0L }?.let { newId ->
                            billingRepository.refreshInvoiceFromServer(invRaw.id, newId)
                        }
                    }
                }
            }
            val inv = liveSrvInv ?: invRaw
            if (liveSrvInv != null) {
                document = DocumentModel.InvoiceDoc(liveSrvInv)
            }
            val res = withContext(Dispatchers.Default) {
                billingRepository.fetchOrderImpact(activeCompany.id, inv)
            }
            res.onSuccess { impact ->
                orderImpact = impact
                if (impact.payments.isEmpty() && impact.creditNotes.isNotEmpty()) {
                    linkedTabIndex = 1
                } else if (impact.payments.isNotEmpty()) {
                    linkedTabIndex = 0
                }
            }
            if (inv.balanceDue > 0.01 && inv.status.lowercase() !in listOf("cancelled", "draft")) {
                val srvCustId = resolveServerCustomerId(null, inv.customerName, inv.customerPhone)
                if (srvCustId != null && srvCustId > 0L) {
                    availableCreditsResp = withContext(Dispatchers.Default) {
                        customerRepository?.fetchCustomerAvailableCredits(srvCustId)?.getOrNull()
                    }
                }
            } else {
                availableCreditsResp = null
            }
        } catch (e: CancellationException) {
            throw e
        } finally {
            isLoadingImpact = false
        }
    }

    suspend fun loadCurrentDocumentFromRoom() {
        activeCompany = companyRepository.getActiveCompany()
        withContext(Dispatchers.Default) {
            when (docType.lowercase()) {
                "quotation" -> {
                    val q = quotationRepository.getQuotationById(docId)
                    if (q != null) document = DocumentModel.QuotationDoc(q)
                }
                "credit_note", "sales_return" -> {
                    val cn = if (docId < 0L) {
                        creditNoteRepository.getCreditNoteByServerId(-docId)
                    } else {
                        creditNoteRepository.getCreditNoteById(docId)
                            ?: creditNoteRepository.getCreditNoteByServerId(docId)
                    }
                    if (cn != null) document = DocumentModel.CreditNoteDoc(cn)
                }
                "purchase" -> {
                    val pur = container.purchaseRepository.getPurchaseById(docId)
                    if (pur != null) {
                        val cust = customerRepository?.getCustomerById(pur.supplierId)
                            ?: customerRepository?.getCustomerByIdOrServerId(pur.supplierId)
                        val supp = if (cust == null) container.purchaseRepository.getSupplierById(pur.supplierId) else null
                        document = DocumentModel.PurchaseDoc(
                            entity = pur,
                            supplierName = cust?.name ?: supp?.name ?: "Supplier",
                            supplierPhone = cust?.phone ?: supp?.phone ?: ""
                        )
                    }
                }
                else -> {
                    val inv = billingRepository.getInvoiceById(docId)
                    if (inv != null) document = DocumentModel.InvoiceDoc(inv)
                }
            }
        }
        isLoading = false
        refreshOrderImpactIfInvoice()
    }

    LaunchedEffect(docType, docId) {
        loadCurrentDocumentFromRoom()
    }

    @OptIn(kotlinx.coroutines.FlowPreview::class)
    LaunchedEffect(docType, docId) {
        com.digitalchopda.shared.core.network.SyncCoordinator.events
            .debounce(300L)
            .collect { event ->
                when (event.entity) {
                    "orders", "invoices", "payments", "quotations", "credit_notes", "purchases", "debit_notes", "businesses", "fast_sync" -> {
                        loadCurrentDocumentFromRoom()
                    }
                }
            }
    }

    fun generateInstantLocalPdf(doc: DocumentModel): String? = when (doc) {
        is DocumentModel.InvoiceDoc -> {
            val inv = doc.entity
            val parsedItems = DocumentItemParser.parseLineItems(inv.itemsJson, inv.itemsSummary)
            resolvedPdfStorage.generateOfflineInvoicePdf(company = activeCompany, invoice = inv.toDomain(parsedItems))
        }
        is DocumentModel.QuotationDoc -> {
            val q = doc.entity
            val parsedItems = DocumentItemParser.parseLineItems(q.itemsJson, q.itemsSummary)
            resolvedPdfStorage.generateOfflineQuotationPdf(activeCompany, q, parsedItems)
        }
        is DocumentModel.CreditNoteDoc -> {
            val cn = doc.entity
            val parsedItems = DocumentItemParser.parseLineItems(cn.itemsJson, cn.itemsSummary)
            resolvedPdfStorage.generateOfflineCreditNotePdf(activeCompany, cn, parsedItems)
        }
        is DocumentModel.PurchaseDoc -> {
            resolvedPdfStorage.generateOfflinePurchasePdf(
                company = activeCompany,
                purchase = doc.entity,
                supplierName = doc.supplierName,
                supplierPhone = doc.supplierPhone
            )
        }
    }

    fun navigateToInAppPdfViewer(doc: DocumentModel, pdfPath: String?) {
        if (pdfPath.isNullOrBlank()) return
        when (doc) {
            is DocumentModel.InvoiceDoc -> onNavigateToPdfViewer(
                pdfPath,
                doc.entity.id,
                doc.entity.customerName,
                doc.entity.customerPhone,
                doc.entity.invoiceNumber,
                "invoice",
                doc.entity.serverOrderId ?: 0L
            )
            is DocumentModel.QuotationDoc -> onNavigateToPdfViewer(
                pdfPath,
                doc.entity.id,
                doc.entity.customerName,
                doc.entity.customerPhone,
                doc.entity.quotationNumber,
                doc.entity.docType.ifBlank { "quotation" },
                doc.entity.serverQuotationId ?: 0L
            )
            is DocumentModel.CreditNoteDoc -> onNavigateToPdfViewer(
                pdfPath,
                doc.entity.id,
                doc.entity.customerName,
                doc.entity.customerPhone,
                doc.entity.creditNoteNumber,
                "credit_note",
                doc.entity.serverCreditNoteId ?: 0L
            )
            is DocumentModel.PurchaseDoc -> onNavigateToPdfViewer(
                pdfPath,
                doc.entity.id,
                doc.supplierName,
                doc.supplierPhone,
                doc.entity.purchaseNumber,
                "purchase",
                doc.entity.serverPurchaseId ?: 0L
            )
        }
    }

    fun launchPdfFile(pdfPath: String?, titleLabel: String, viewInExternalApp: Boolean) {
        if (pdfPath.isNullOrBlank()) return
        container.shareLauncher.shareFile(
            filePath = pdfPath,
            mimeType = "application/pdf",
            title = titleLabel
        )
    }

    suspend fun resolveOrDownloadDocumentPdf(doc: DocumentModel): String? = withContext(Dispatchers.Default) {
        when (doc) {
            is DocumentModel.InvoiceDoc -> {
                val inv = doc.entity
                val cleanNum = com.digitalchopda.shared.core.document.PdfCacheUtils.sanitizeFilename(inv.invoiceNumber)
                val targetOrderId = inv.serverOrderId?.takeIf { it > 0L }
                val downloaded = if (targetOrderId != null) {
                    billingRepository.downloadBackendInvoicePdf(
                        backendOrderId = targetOrderId,
                        filename = "Invoice_$cleanNum.pdf",
                        template = activeCompany.invoiceTemplate.takeIf { it.isNotBlank() }
                    )
                } else {
                    scope.launch(Dispatchers.Default) { try { billingRepository.syncInvoiceById(inv.id) } catch (_: Exception) {} }
                    null
                }
                downloaded ?: generateInstantLocalPdf(doc)
            }
            is DocumentModel.QuotationDoc -> {
                val q = doc.entity
                val cleanNum = com.digitalchopda.shared.core.document.PdfCacheUtils.sanitizeFilename(q.quotationNumber)
                val targetQId = q.serverQuotationId?.takeIf { it > 0L }
                val downloaded = if (targetQId != null) {
                    billingRepository.downloadBackendQuotationPdf(
                        quotationId = targetQId,
                        filename = "Quotation_$cleanNum.pdf",
                        template = activeCompany.effectiveQuotationTemplate
                    )
                } else {
                    scope.launch(Dispatchers.Default) { try { quotationRepository.syncQuotationById(q.id) } catch (_: Exception) {} }
                    null
                }
                downloaded ?: generateInstantLocalPdf(doc)
            }
            is DocumentModel.CreditNoteDoc -> {
                val cn = doc.entity
                val cleanNum = com.digitalchopda.shared.core.document.PdfCacheUtils.sanitizeFilename(cn.creditNoteNumber)
                val targetCnId = cn.serverCreditNoteId?.takeIf { it > 0L }
                val downloaded = if (targetCnId != null) {
                    creditNoteRepository.downloadBackendCreditNotePdf(
                        creditNoteId = targetCnId,
                        filename = "CreditNote_$cleanNum.pdf",
                        template = activeCompany.effectiveCreditNoteTemplate
                    )
                } else {
                    scope.launch(Dispatchers.Default) { try { creditNoteRepository.syncCreditNoteById(cn.id) } catch (_: Exception) {} }
                    null
                }
                downloaded ?: generateInstantLocalPdf(doc)
            }
            is DocumentModel.PurchaseDoc -> {
                val pur = doc.entity
                val cleanNum = com.digitalchopda.shared.core.document.PdfCacheUtils.sanitizeFilename(pur.purchaseNumber)
                val srvId = pur.serverPurchaseId?.takeIf { it > 0L }
                val downloaded = if (srvId != null) {
                    container.purchaseRepository.downloadPurchasePdf(srvId, "Purchase_$cleanNum.pdf")
                } else null
                downloaded ?: generateInstantLocalPdf(doc)
            }
        }
    }

    suspend fun dispatchCurrentDocWhatsApp(currentDoc: DocumentModel, pdfPath: String?) {
        when (currentDoc) {
            is DocumentModel.InvoiceDoc -> SmartWhatsAppDispatcher.dispatch(
                container = container,
                docType = "invoice",
                localId = currentDoc.entity.id,
                serverId = currentDoc.entity.serverOrderId,
                docNumber = currentDoc.entity.invoiceNumber,
                partyName = currentDoc.entity.customerName,
                partyPhone = currentDoc.entity.customerPhone,
                amount = currentDoc.entity.grandTotal,
                firmName = activeCompany.firmName,
                companyId = activeCompany.id,
                pdfFilePath = pdfPath
            )
            is DocumentModel.QuotationDoc -> SmartWhatsAppDispatcher.dispatch(
                container = container,
                docType = currentDoc.entity.docType.ifBlank { "quotation" },
                localId = currentDoc.entity.id,
                serverId = currentDoc.entity.serverQuotationId,
                docNumber = currentDoc.entity.quotationNumber,
                partyName = currentDoc.entity.customerName,
                partyPhone = currentDoc.entity.customerPhone,
                amount = currentDoc.entity.grandTotal,
                firmName = activeCompany.firmName,
                companyId = activeCompany.id,
                pdfFilePath = pdfPath
            )
            is DocumentModel.CreditNoteDoc -> SmartWhatsAppDispatcher.dispatch(
                container = container,
                docType = "credit_note",
                localId = currentDoc.entity.id,
                serverId = currentDoc.entity.serverCreditNoteId,
                docNumber = currentDoc.entity.creditNoteNumber,
                partyName = currentDoc.entity.customerName,
                partyPhone = currentDoc.entity.customerPhone,
                amount = currentDoc.entity.totalAmount,
                firmName = activeCompany.firmName,
                companyId = activeCompany.id,
                pdfFilePath = pdfPath
            )
            is DocumentModel.PurchaseDoc -> SmartWhatsAppDispatcher.dispatch(
                container = container,
                docType = "purchase",
                localId = currentDoc.entity.id,
                serverId = currentDoc.entity.serverPurchaseId,
                docNumber = currentDoc.entity.purchaseNumber,
                partyName = currentDoc.supplierName,
                partyPhone = currentDoc.supplierPhone,
                amount = currentDoc.entity.grandTotal,
                firmName = activeCompany.firmName,
                companyId = activeCompany.id,
                pdfFilePath = pdfPath
            )
        }
    }

    fun openPdf(viewInExternalApp: Boolean = false) {
        val doc = document ?: return
        val number = when (doc) {
            is DocumentModel.InvoiceDoc -> doc.entity.invoiceNumber
            is DocumentModel.QuotationDoc -> doc.entity.quotationNumber
            is DocumentModel.CreditNoteDoc -> doc.entity.creditNoteNumber
            is DocumentModel.PurchaseDoc -> doc.entity.purchaseNumber
        }
        pdfOverlayBadge = when (doc) {
            is DocumentModel.InvoiceDoc -> "TAX INVOICE"
            is DocumentModel.QuotationDoc -> if (doc.entity.docType == "proforma") "PROFORMA INVOICE" else "QUOTATION"
            is DocumentModel.CreditNoteDoc -> "CREDIT NOTE"
            is DocumentModel.PurchaseDoc -> "PURCHASE BILL"
        }
        pdfOverlayTitle = "Preparing $number..."
        pdfOverlaySubtitle = "Fetching official PDF or building instant local copy"
        instantCopyHandler = {
            activePdfJob?.cancel()
            activePdfJob = scope.launch {
                try {
                    val localPath = withContext(Dispatchers.Default) { generateInstantLocalPdf(doc) }
                    isGeneratingPdf = false
                    if (viewInExternalApp) {
                        launchPdfFile(localPath, "Share $number", true)
                    } else {
                        navigateToInAppPdfViewer(doc, localPath)
                    }
                } catch (_: Exception) {
                    isGeneratingPdf = false
                    container.feedbackDriver.showToast("Could not prepare PDF. Please try again.", isError = true)
                }
            }
        }
        activePdfJob?.cancel()
        isGeneratingPdf = true
        activePdfJob = scope.launch {
            try {
                val pdfPath = resolveOrDownloadDocumentPdf(doc)
                if (viewInExternalApp) {
                    launchPdfFile(pdfPath, "Share $number", true)
                } else {
                    navigateToInAppPdfViewer(doc, pdfPath)
                }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                container.feedbackDriver.showToast("Could not prepare PDF. Please try again.", isError = true)
            } finally {
                isGeneratingPdf = false
            }
        }
    }

    fun openShippingLabelPdf() {
        val doc = document ?: return
        val number = when (doc) {
            is DocumentModel.InvoiceDoc -> doc.entity.invoiceNumber
            is DocumentModel.QuotationDoc -> doc.entity.quotationNumber
            is DocumentModel.CreditNoteDoc -> doc.entity.creditNoteNumber
            is DocumentModel.PurchaseDoc -> doc.entity.purchaseNumber
        }
        pdfOverlayBadge = "SHIPPING LABEL"
        pdfOverlayTitle = "Preparing 4×6 Label..."
        pdfOverlaySubtitle = "Formatting parcel barcode and buyer address"
        instantCopyHandler = if (doc !is DocumentModel.CreditNoteDoc && doc !is DocumentModel.PurchaseDoc) {
            {
                activePdfJob?.cancel()
                activePdfJob = scope.launch {
                    val localLabel = withContext(Dispatchers.Default) {
                        when (doc) {
                            is DocumentModel.InvoiceDoc -> {
                                val inv = doc.entity
                                val parsedItems = DocumentItemParser.parseLineItems(inv.itemsJson, inv.itemsSummary)
                                resolvedPdfStorage.generateOfflineShippingLabelPdf(activeCompany, inv.toDomain(parsedItems))
                            }
                            is DocumentModel.QuotationDoc -> {
                                val q = doc.entity
                                val parsedItems = DocumentItemParser.parseLineItems(q.itemsJson, q.itemsSummary)
                                resolvedPdfStorage.generateOfflineShippingLabelPdf(
                                    activeCompany,
                                    com.digitalchopda.shared.domain.model.Invoice(
                                        id = q.id,
                                        companyId = q.companyId,
                                        invoiceNumber = q.quotationNumber,
                                        customerName = q.customerName,
                                        customerPhone = q.customerPhone,
                                        items = parsedItems,
                                        subtotal = q.subtotal,
                                        cgst = q.taxAmount / 2,
                                        sgst = q.taxAmount / 2,
                                        igst = 0.0,
                                        roundOff = 0.0,
                                        grandTotal = q.grandTotal
                                    )
                                )
                            }
                                else -> null
                            }
                        }
                        isGeneratingPdf = false
                        if (!localLabel.isNullOrBlank()) {
                            launchPdfFile(localLabel, "Shipping Label $number", viewInExternalApp = true)
                        }
                    }
                }
            } else null
            activePdfJob?.cancel()
            isGeneratingPdf = true
            activePdfJob = scope.launch {
                try {
                    val pdfPath: String? = withContext(Dispatchers.Default) {
                        when (doc) {
                            is DocumentModel.InvoiceDoc -> {
                                val inv = doc.entity
                                val cleanNum = com.digitalchopda.shared.core.document.PdfCacheUtils.sanitizeFilename(inv.invoiceNumber)
                                val orderId = inv.serverOrderId?.takeIf { it > 0L }
                                val downloaded = if (orderId != null) {
                                    billingRepository.downloadBackendShippingLabelPdf(
                                        backendOrderId = orderId,
                                        filename = "ShippingLabel_$cleanNum.pdf"
                                    )
                                } else null
                                downloaded ?: run {
                                    val parsedItems = DocumentItemParser.parseLineItems(inv.itemsJson, inv.itemsSummary)
                                    resolvedPdfStorage.generateOfflineShippingLabelPdf(activeCompany, inv.toDomain(parsedItems))
                                }
                            }
                            is DocumentModel.QuotationDoc -> {
                                val q = doc.entity
                                val cleanNum = com.digitalchopda.shared.core.document.PdfCacheUtils.sanitizeFilename(q.quotationNumber)
                                val qId = q.serverQuotationId?.takeIf { it > 0L }
                                val downloaded = if (qId != null) {
                                    billingRepository.downloadQuotationShippingLabelPdf(
                                        quotationId = qId,
                                        filename = "ShippingLabel_Quotation_$cleanNum.pdf"
                                    )
                                } else null
                                downloaded ?: run {
                                    val parsedItems = DocumentItemParser.parseLineItems(q.itemsJson, q.itemsSummary)
                                    resolvedPdfStorage.generateOfflineShippingLabelPdf(
                                        activeCompany,
                                        com.digitalchopda.shared.domain.model.Invoice(
                                            id = q.id,
                                            companyId = q.companyId,
                                            invoiceNumber = q.quotationNumber,
                                            customerName = q.customerName,
                                            customerPhone = q.customerPhone,
                                            items = parsedItems,
                                            subtotal = q.subtotal,
                                            cgst = q.taxAmount / 2,
                                            sgst = q.taxAmount / 2,
                                            igst = 0.0,
                                            roundOff = 0.0,
                                            grandTotal = q.grandTotal
                                        )
                                    )
                                }
                            }
                            is DocumentModel.CreditNoteDoc -> null
                            is DocumentModel.PurchaseDoc -> null
                        }
                    }

                    if (!pdfPath.isNullOrBlank()) {
                        launchPdfFile(pdfPath, "Shipping Label $number", viewInExternalApp = true)
                    } else {
                        container.feedbackDriver.showToast("Shipping labels are available for Sales Invoices and Quotations.")
                    }
                } catch (e: Exception) {
                    if (e is kotlinx.coroutines.CancellationException) throw e
                    container.feedbackDriver.showToast("Could not prepare shipping label. Please try again.", isError = true)
                } finally {
                    isGeneratingPdf = false
                }
            }
    }

    fun deleteCurrentDocument(creditNotePaymentAction: String = "keep_advance") {
        val doc = document ?: return
        scope.launch {
            try {
                val errResult: Result<Boolean> = withContext(Dispatchers.Default) {
                    when (doc) {
                        is DocumentModel.InvoiceDoc -> billingRepository.deleteInvoice(doc.entity.id)
                        is DocumentModel.QuotationDoc -> quotationRepository.deleteQuotation(doc.entity.id)
                        is DocumentModel.CreditNoteDoc -> {
                            creditNoteRepository.voidCreditNote(doc.entity.id, creditNotePaymentAction)
                            Result.success(true)
                        }
                        is DocumentModel.PurchaseDoc -> {
                            val delRes = container.purchaseRepository.deletePurchaseWithAction(
                                doc.entity.id,
                                creditNotePaymentAction.ifBlank { null }
                            )
                            if (delRes.isSuccess) Result.success(true)
                            else Result.failure(delRes.exceptionOrNull() ?: IllegalStateException("Failed to delete purchase"))
                        }
                    }
                }
                if (errResult.isSuccess) {
                    container.feedbackDriver.showToast("Document deleted")
                    onNavigateBack()
                } else {
                    val msg = com.digitalchopda.shared.util.humanizeUserError(errResult.exceptionOrNull()?.message, "Could not delete document.")
                    container.feedbackDriver.showToast(msg, isError = true)
                }
            } catch (e: Exception) {
                container.feedbackDriver.showToast(
                    com.digitalchopda.shared.util.humanizeUserError(e.message, "Could not delete document."),
                    isError = true
                )
            }
        }
    }

    fun openCreditNoteDeleteModal(initialAction: DeleteCreditNoteActionType) {
        val doc = document as? DocumentModel.CreditNoteDoc ?: return
        creditNoteModalInitialAction = initialAction
        creditNoteDeleteError = null
        creditNoteImpactForVoid = null
        isAnalyzingCreditNoteDelete = true
        showDeleteCreditNoteModal = true
        scope.launch {
            val impact = withContext(Dispatchers.Default) {
                creditNoteRepository.fetchCreditNoteImpact(doc.entity.id).getOrNull()
            }
            if (creditNoteLiveDetail == null) {
                val srvCnId = doc.entity.serverCreditNoteId?.takeIf { it > 0L }
                if (srvCnId != null) {
                    creditNoteLiveDetail = withContext(Dispatchers.Default) {
                        customerRepository?.fetchCreditNoteDetail(srvCnId)?.getOrNull()
                    }
                }
            }
            creditNoteImpactForVoid = impact
            isAnalyzingCreditNoteDelete = false
        }
    }

    fun requestDeleteDocument() {
        val doc = document ?: return
        if (doc is DocumentModel.InvoiceDoc) {
            scope.launch {
                refreshOrderImpactIfInvoice()
                val impact = orderImpact
                if (impact != null && (impact.hasPayments || impact.hasCreditNotes || !impact.canDelete)) {
                    showBlockedDeleteModal = true
                } else {
                    showDeleteConfirmDialog = true
                }
            }
        } else if (doc is DocumentModel.PurchaseDoc) {
            scope.launch {
                val targetId = withContext(Dispatchers.Default) {
                    container.purchaseRepository.getServerPurchaseId(doc.entity.id)
                }
                val impact = withContext(Dispatchers.Default) {
                    container.purchaseRepository.getPurchaseImpact(targetId).getOrNull()
                }
                purchaseDeleteImpact = impact
                when {
                    impact != null && (impact.hasDebitNotes || !impact.canDelete) -> showPurchaseDeleteBlockedDialog = true
                    impact != null && impact.hasPayments -> showPurchaseDeleteSettlementDialog = true
                    else -> showDeleteConfirmDialog = true
                }
            }
        } else if (doc is DocumentModel.CreditNoteDoc) {
            openCreditNoteDeleteModal(DeleteCreditNoteActionType.UNLINK)
        } else {
            showDeleteConfirmDialog = true
        }
    }

    fun unlinkCurrentCreditNote() {
        openCreditNoteDeleteModal(DeleteCreditNoteActionType.UNLINK)
    }

    fun convertQuotationToInvoice(overrides: com.digitalchopda.shared.network.ApiConvertQuotationRequest = com.digitalchopda.shared.network.ApiConvertQuotationRequest()) {
        val doc = document as? DocumentModel.QuotationDoc ?: return
        val overrideInvNum = overrides.invoiceNumber?.trim().orEmpty()
        scope.launch {
            try {
                if (overrideInvNum.isNotBlank()) {
                    val dupInv = withContext(Dispatchers.Default) {
                        billingRepository.getInvoiceByNumber(activeCompany.id, overrideInvNum)
                    }
                    if (dupInv != null) {
                        container.feedbackDriver.showToast(
                            "Invoice number \"$overrideInvNum\" already exists. Please choose a different number.",
                            isError = true
                        )
                        return@launch
                    }
                }
                val res = quotationRepository.convertQuotationToInvoice(doc.entity.id, activeCompany.id, overrides)
                if (res.isSuccess) {
                    val inv = res.getOrNull()
                    if (inv != null && inv.id > 0L) {
                        onNavigateToDocumentDetail("invoice", inv.id)
                    } else {
                        onNavigateBack()
                    }
                } else {
                    container.feedbackDriver.showToast(
                        com.digitalchopda.shared.util.humanizeUserError(res.exceptionOrNull()?.message, "Could not convert quotation."),
                        isError = true
                    )
                }
            } catch (e: Exception) {
                container.feedbackDriver.showToast(
                    com.digitalchopda.shared.util.humanizeUserError(e.message, "Could not convert quotation."),
                    isError = true
                )
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = ChopdaCanvas,
            topBar = {
                Column(modifier = Modifier.fillMaxWidth()) {
                TopAppBar(
                title = {
                    val titleText = when (val doc = document) {
                        is DocumentModel.InvoiceDoc -> "Invoice ${doc.entity.invoiceNumber}"
                        is DocumentModel.QuotationDoc ->
                            if (doc.entity.docType.equals("proforma", ignoreCase = true)) "Pro-Forma ${doc.entity.quotationNumber}"
                            else "Quotation ${doc.entity.quotationNumber}"
                        is DocumentModel.CreditNoteDoc -> "Credit Note ${doc.entity.creditNoteNumber}"
                        is DocumentModel.PurchaseDoc -> "Purchase ${doc.entity.purchaseNumber}"
                        null -> "Document Details"
                    }
                    Text(
                        text = titleText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(start = 4.dp),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    )
                },
                navigationIcon = {
                    ChopdaCircleBackButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.padding(start = 12.dp, end = 6.dp)
                    )
                },
                actions = {
                    IconButton(onClick = { openPdf(viewInExternalApp = false) }) {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = "View PDF",
                            tint = BrandPrimaryBlue
                        )
                    }
                    Box {
                        IconButton(onClick = { showOverflowMenu = true }) {
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.Default.MoreVert,
                                contentDescription = "More Actions",
                                tint = TextPrimary
                            )
                        }
                        androidx.compose.material3.DropdownMenu(
                            expanded = showOverflowMenu,
                            onDismissRequest = { showOverflowMenu = false },
                            containerColor = ChopdaSurface
                        ) {
                            if (document is DocumentModel.InvoiceDoc || document is DocumentModel.QuotationDoc) {
                                androidx.compose.material3.DropdownMenuItem(
                                    text = { Text("Shipping Label PDF", color = TextPrimary) },
                                    leadingIcon = {
                                        Icon(Icons.Default.LocalShipping, contentDescription = null, tint = BrandPrimaryBlue)
                                    },
                                    onClick = {
                                        showOverflowMenu = false
                                        openShippingLabelPdf()
                                    }
                                )
                            }
                            if (document is DocumentModel.QuotationDoc) {
                                androidx.compose.material3.DropdownMenuItem(
                                    text = { Text("Clone Quotation", color = TextPrimary) },
                                    leadingIcon = {
                                        Icon(Icons.Default.Edit, contentDescription = null, tint = BrandPrimaryBlue)
                                    },
                                    onClick = {
                                        showOverflowMenu = false
                                        val q = (document as DocumentModel.QuotationDoc).entity
                                        scope.launch {
                                            val res = withContext(Dispatchers.Default) {
                                                quotationRepository.cloneQuotation(q.id, activeCompany.id)
                                            }
                                            res.onSuccess { cloned ->
                                                onNavigateToEdit("quotation", cloned.id)
                                            }.onFailure { err ->
                                                container.feedbackDriver.showToast(
                                                    com.digitalchopda.shared.util.humanizeUserError(err.message, "Could not clone quotation."),
                                                    isError = true
                                                )
                                            }
                                        }
                                    }
                                )
                                listOf("sent" to "Mark Sent", "accepted" to "Mark Accepted", "declined" to "Mark Declined").forEach { (stKey, stLabel) ->
                                    androidx.compose.material3.DropdownMenuItem(
                                        text = { Text(stLabel, color = TextPrimary) },
                                        onClick = {
                                            showOverflowMenu = false
                                            val q = (document as DocumentModel.QuotationDoc).entity
                                            scope.launch {
                                                val res = withContext(Dispatchers.Default) {
                                                    quotationRepository.updateQuotationStatusRemote(q.id, q.serverQuotationId, stKey)
                                                }
                                                res.onSuccess {
                                                    quotationRepository.getQuotationById(q.id)?.let { document = DocumentModel.QuotationDoc(it) }
                                                }.onFailure { err ->
                                                    container.feedbackDriver.showToast(
                                                        com.digitalchopda.shared.util.humanizeUserError(err.message, "Could not update status."),
                                                        isError = true
                                                    )
                                                }
                                            }
                                        }
                                    )
                                }
                            }
                            if (document is DocumentModel.PurchaseDoc) {
                                androidx.compose.material3.DropdownMenuItem(
                                    text = { Text("Clone Purchase Bill", color = TextPrimary) },
                                    leadingIcon = {
                                        Icon(Icons.Default.Edit, contentDescription = null, tint = BrandPrimaryBlue)
                                    },
                                    onClick = {
                                        showOverflowMenu = false
                                        if (activeCompany.isExpired) {
                                            showSubscriptionDialog = true
                                        } else {
                                            val pur = (document as DocumentModel.PurchaseDoc).entity
                                            onNavigateToClone("purchase", pur.id)
                                        }
                                    }
                                )
                                androidx.compose.material3.DropdownMenuItem(
                                    text = { Text("Issue Debit Note / Return", color = TextPrimary) },
                                    leadingIcon = {
                                        Icon(Icons.AutoMirrored.Filled.AssignmentReturn, contentDescription = null, tint = WarningAmber)
                                    },
                                    onClick = {
                                        showOverflowMenu = false
                                        if (activeCompany.isExpired) showSubscriptionDialog = true
                                        else showPurchaseDebitNoteDialog = true
                                    }
                                )
                            }
                            if (document is DocumentModel.InvoiceDoc) {
                                val paperWidthMm = if (activeCompany.printerPaper.contains("80")) 80 else 58
                                androidx.compose.material3.DropdownMenuItem(
                                    text = { Text("Clone Invoice", color = TextPrimary) },
                                    leadingIcon = {
                                        Icon(Icons.Default.Edit, contentDescription = null, tint = BrandPrimaryBlue)
                                    },
                                    onClick = {
                                        showOverflowMenu = false
                                        if (activeCompany.isExpired) {
                                            showSubscriptionDialog = true
                                        } else {
                                            val inv = (document as DocumentModel.InvoiceDoc).entity
                                            onNavigateToClone("invoice", inv.id)
                                        }
                                    }
                                )
                                androidx.compose.material3.DropdownMenuItem(
                                    text = { Text("${strings.printReceiptBtn} (${paperWidthMm}mm)", color = TextPrimary) },
                                    leadingIcon = {
                                        Icon(Icons.Default.Print, contentDescription = null, tint = BrandPrimaryBlueInk)
                                    },
                                    onClick = {
                                        showOverflowMenu = false
                                        scope.launch {
                                            val inv = (document as DocumentModel.InvoiceDoc).entity
                                            val invoiceDomain = inv.toDomain()
                                            val res = container.thermalPrinterDriver.printInvoiceReceipt(null, activeCompany, invoiceDomain, paperWidthMm)
                                            container.feedbackDriver.showToast(
                                                if (res.isSuccess) "Receipt sent to printer"
                                                else com.digitalchopda.shared.util.humanizeUserError(res.exceptionOrNull()?.message, "No Bluetooth printer found"),
                                                isError = res.isFailure
                                            )
                                        }
                                    }
                                )
                                androidx.compose.material3.DropdownMenuItem(
                                    text = { Text("Revision & Audit History", color = TextPrimary) },
                                    leadingIcon = {
                                        Icon(Icons.Default.History, contentDescription = null, tint = BrandPrimaryBlue)
                                    },
                                    onClick = {
                                        showOverflowMenu = false
                                        showRevisionHistoryDialog = true
                                    }
                                )
                                androidx.compose.material3.DropdownMenuItem(
                                    text = { Text("View Activity Log", color = TextPrimary) },
                                    leadingIcon = {
                                        Icon(Icons.Default.History, contentDescription = null, tint = TextMuted)
                                    },
                                    onClick = {
                                        showOverflowMenu = false
                                        showActivityHistorySheet = true
                                        isLoadingActivityHistory = true
                                        scope.launch {
                                            try {
                                                val api = container.apiService
                                                val body = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                                                    runCatching {
                                                        when (val d = document) {
                                                            is DocumentModel.InvoiceDoc -> (d.entity.serverOrderId ?: d.entity.id).let { api.getOrderActivities(it).body() }
                                                            is DocumentModel.QuotationDoc -> (d.entity.serverQuotationId ?: d.entity.id).let { api.getQuotationActivities(it).body() }
                                                            is DocumentModel.CreditNoteDoc -> (d.entity.serverCreditNoteId ?: d.entity.id).let { api.getCreditNoteActivities(it).body() }
                                                            is DocumentModel.PurchaseDoc -> (d.entity.serverPurchaseId ?: d.entity.id).let { api.getPurchaseActivities(it).body() }
                                                            else -> null
                                                        }
                                                    }.getOrNull()
                                                }
                                                val arr = (body?.get("activities") ?: body?.get("logs")) as? kotlinx.serialization.json.JsonArray
                                                activityHistoryItems = arr?.mapNotNull { it as? kotlinx.serialization.json.JsonObject }.orEmpty()
                                            } finally {
                                                isLoadingActivityHistory = false
                                            }
                                        }
                                    }
                                )
                                androidx.compose.material3.DropdownMenuItem(
                                    text = { Text("Issue Sales Return (CN)", color = TextPrimary) },
                                    leadingIcon = {
                                        Icon(Icons.Default.Transform, contentDescription = null, tint = WarningAmber)
                                    },
                                    onClick = {
                                        showOverflowMenu = false
                                        if (activeCompany.isExpired) {
                                            showSubscriptionDialog = true
                                        } else {
                                            val inv = (document as DocumentModel.InvoiceDoc).entity
                                            onNavigateToCreateCreditNote(inv.id)
                                        }
                                    }
                                )
                                androidx.compose.material3.DropdownMenuItem(
                                    text = { Text("E-Way Bill", color = BrandPrimaryBlue, fontWeight = FontWeight.SemiBold) },
                                    leadingIcon = {
                                        Icon(Icons.Default.LocalShipping, contentDescription = null, tint = BrandPrimaryBlue)
                                    },
                                    onClick = {
                                        showOverflowMenu = false
                                        when {
                                            activeCompany.isExpired -> showSubscriptionDialog = true
                                            com.digitalchopda.shared.core.designsystem.PlanFeatureGate.isStarterPlan(activeCompany.plan, activeCompany.isExpired) -> {
                                                lockedProFeatureTitle = "1-Click NIC E-Way Bills"
                                                lockedProFeatureDesc = "Generate E-Way Bills, update Part-B vehicle numbers, and download EWB slips on Growth Pro."
                                            }
                                            else -> showEwayBillModal = true
                                        }
                                    }
                                )
                                androidx.compose.material3.DropdownMenuItem(
                                    text = { Text("E-Invoice QR", color = EmeraldJama, fontWeight = FontWeight.SemiBold) },
                                    leadingIcon = {
                                        Icon(Icons.Default.Description, contentDescription = null, tint = EmeraldJama)
                                    },
                                    onClick = {
                                        showOverflowMenu = false
                                        if (activeCompany.isExpired) {
                                            showSubscriptionDialog = true
                                            return@DropdownMenuItem
                                        }
                                        if (com.digitalchopda.shared.core.designsystem.PlanFeatureGate.isStarterPlan(activeCompany.plan, activeCompany.isExpired)) {
                                            lockedProFeatureTitle = "CBIC E-Invoice IRP JSON / IRN QR"
                                            lockedProFeatureDesc = "Generate B2B E-Invoice IRN and verified QR codes with Growth Pro."
                                            return@DropdownMenuItem
                                        }
                                        val inv = (document as DocumentModel.InvoiceDoc).entity
                                        scope.launch {
                                            val srvId = inv.serverOrderId?.takeIf { it > 0L }
                                                ?: withContext(Dispatchers.Default) {
                                                    billingRepository.syncInvoiceById(inv.id).getOrNull()?.serverOrderId
                                                }
                                            if (srvId == null || srvId <= 0L) {
                                                container.feedbackDriver.showToast("Connect to the internet to generate E-Invoice QR.", isError = true)
                                                return@launch
                                            }
                                            val res = withContext(Dispatchers.Default) {
                                                billingRepository.fetchOrderEInvoiceQr(srvId)
                                            }
                                            res.onSuccess { qrRes ->
                                                val info = buildString {
                                                    if (!qrRes.irn.isNullOrBlank()) append("IRN: ${qrRes.irn}\n")
                                                    if (!qrRes.ackNo.isNullOrBlank()) append("Ack #: ${qrRes.ackNo}")
                                                }.ifBlank { "E-Invoice QR generated" }
                                                container.feedbackDriver.showToast(info)
                                            }.onFailure { err ->
                                                container.feedbackDriver.showToast(
                                                    com.digitalchopda.shared.util.humanizeUserError(err.message, "E-Invoice QR unavailable."),
                                                    isError = true
                                                )
                                            }
                                        }
                                    }
                                )
                            }
                            HorizontalDivider(color = ChopdaBorderSubtle)
                            androidx.compose.material3.DropdownMenuItem(
                                text = { Text("Delete Document", color = BentoRoseInk, fontWeight = FontWeight.SemiBold) },
                                leadingIcon = {
                                    Icon(Icons.Default.Delete, contentDescription = null, tint = BentoRoseInk)
                                },
                                onClick = {
                                    showOverflowMenu = false
                                    if (activeCompany.isExpired) {
                                        showSubscriptionDialog = true
                                    } else {
                                        requestDeleteDocument()
                                    }
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ChopdaSurface
                )
            )
            HorizontalDivider(color = ChopdaBorder, thickness = 0.8.dp)
                }
        },
        bottomBar = {
            // FIXED BOTTOM ACTION BAR: [EDIT] & [SEE AS PDF]
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(12.dp),
                color = StickyFooterTint,
                border = BorderStroke(1.dp, StickyFooterBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val isUnpaidInvoice = document is DocumentModel.InvoiceDoc &&
                            !(document as DocumentModel.InvoiceDoc).entity.status.equals("PAID", ignoreCase = true) &&
                            customerRepository != null
                    val isUnpaidPurchase = document is DocumentModel.PurchaseDoc &&
                            !(document as DocumentModel.PurchaseDoc).entity.paymentStatus.equals("paid", ignoreCase = true)
                    val isQuotation = document is DocumentModel.QuotationDoc &&
                        !(document as DocumentModel.QuotationDoc).entity.status.equals("CONVERTED", ignoreCase = true)
                    val isConvertedQuotation = document is DocumentModel.QuotationDoc &&
                        (document as DocumentModel.QuotationDoc).entity.status.equals("CONVERTED", ignoreCase = true)
                    val cnDoc = document as? DocumentModel.CreditNoteDoc
                    val isAppliedCn = cnDoc != null && (
                        (creditNoteLiveDetail?.allocations?.isNotEmpty() == true) ||
                        (cnDoc.entity.isApplied && (cnDoc.entity.originalInvoiceNumber.isNotBlank() || cnDoc.entity.orderId != null))
                    )
                    val hasThreeActions = isUnpaidInvoice || isUnpaidPurchase || isQuotation || isAppliedCn

                    if (isUnpaidPurchase) {
                        Box(
                            modifier = Modifier
                                .weight(1.15f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(BrandPrimaryBlue)
                                .bouncyClick {
                                    if (activeCompany.isExpired) showSubscriptionDialog = true else showPurchasePayDialog = true
                                }
                                .padding(horizontal = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Pay Out",
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    color = Color.White
                                )
                            )
                        }
                    }

                    if (isUnpaidInvoice) {
                        Box(
                            modifier = Modifier
                                .weight(1.15f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(EmeraldJama)
                                .bouncyClick {
                                    if (activeCompany.isExpired) showSubscriptionDialog = true else showReceivePaymentDialog = true
                                }
                                .padding(horizontal = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.ArrowDownward,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "Receive Pay",
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp,
                                        color = Color.White
                                    )
                                )
                            }
                        }
                    }

                    if (isQuotation) {
                        Box(
                            modifier = Modifier
                                .weight(1.05f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(AccentIndigo)
                                .bouncyClick {
                                    if (activeCompany.isExpired) showSubscriptionDialog = true else showConvertConfirmDialog = true
                                }
                                .padding(horizontal = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Transform,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "Convert",
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp,
                                        color = Color.White
                                    )
                                )
                            }
                        }
                    }

                    if (isAppliedCn) {
                        Box(
                            modifier = Modifier
                                .weight(1.0f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(ChopdaSurface)
                                .border(1.dp, ChopdaBorder, RoundedCornerShape(12.dp))
                                .bouncyClick {
                                    if (activeCompany.isExpired) showSubscriptionDialog = true else unlinkCurrentCreditNote()
                                }
                                .padding(horizontal = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Unlink",
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    color = BrandPrimaryBlueInk
                                )
                            )
                        }
                    }

                    // Edit Document Button (hidden once quotation is converted to invoice)
                    if (!isConvertedQuotation) {
                        Box(
                            modifier = Modifier
                                .weight(if (hasThreeActions) 0.85f else 1.0f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(ChopdaSurface)
                                .border(1.dp, ChopdaBorder, RoundedCornerShape(12.dp))
                                .bouncyClick {
                                    if (activeCompany.isExpired) {
                                        showSubscriptionDialog = true
                                    } else if (docType.equals("invoice", ignoreCase = true)) {
                                        scope.launch {
                                            val invEntity = (document as? DocumentModel.InvoiceDoc)?.entity
                                            val impact = orderImpact ?: invEntity?.let {
                                                billingRepository.fetchOrderImpact(activeCompany.id, it).getOrNull()?.also { res -> orderImpact = res }
                                            }
                                            if (impact != null && (impact.payments.isNotEmpty() || impact.creditNotes.isNotEmpty())) {
                                                showEditImpactWarning = true
                                            } else {
                                                onNavigateToEdit(docType, docId)
                                            }
                                        }
                                    } else {
                                        onNavigateToEdit(docType, docId)
                                    }
                                }
                                .padding(horizontal = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = null,
                                    tint = TextPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (hasThreeActions) "Edit" else "Edit Document",
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp,
                                        color = TextPrimary
                                    )
                                )
                            }
                        }
                    }

                    // Unified Smart WhatsApp / System Share Button
                    Box(
                        modifier = Modifier
                            .weight(if (hasThreeActions) 1.05f else 1.15f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(BrandPrimaryBlue)
                            .bouncyClick {
                                val currentDoc = document
                                if (!isGeneratingPdf && currentDoc != null) {
                                    scope.launch {
                                        isGeneratingPdf = true
                                        try {
                                            val pdfPath = resolveOrDownloadDocumentPdf(currentDoc)
                                            dispatchCurrentDocWhatsApp(currentDoc, pdfPath)
                                        } catch (_: Exception) {
                                            container.feedbackDriver.showToast("Could not prepare PDF. Please try again.", isError = true)
                                        } finally {
                                            isGeneratingPdf = false
                                        }
                                    }
                                }
                            }
                            .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isGeneratingPdf) {
                            CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = when (docType.lowercase()) {
                                        "credit_note", "sales_return" -> "SHARE CREDIT NOTE PDF"
                                        "quotation", "proforma" -> "SHARE QUOTATION PDF"
                                        "purchase" -> "SHARE PURCHASE PDF"
                                        else -> strings.sharePdfBtn
                                    },
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp,
                                        color = Color.White
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = BrandPrimaryBlue)
            }
        } else if (document == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("Document not found", color = TextMuted)
            }
        } else {
            val doc = document!!
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(ChopdaCanvas)
                    .verticalScroll(detailScrollState)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Unified Compact Document Header (reused across Invoices, Quotations, Credit Notes & Purchases)
                val (partyName, partyPhone) = when (doc) {
                    is DocumentModel.InvoiceDoc -> Pair(doc.entity.customerName, doc.entity.customerPhone)
                    is DocumentModel.QuotationDoc -> Pair(doc.entity.customerName, doc.entity.customerPhone)
                    is DocumentModel.CreditNoteDoc -> Pair(doc.entity.customerName, doc.entity.customerPhone)
                    is DocumentModel.PurchaseDoc -> Pair(doc.supplierName, doc.supplierPhone)
                }
                val docLabel = when (doc) {
                    is DocumentModel.InvoiceDoc -> "TAX INVOICE"
                    is DocumentModel.QuotationDoc ->
                        if (doc.entity.docType.equals("proforma", ignoreCase = true)) "PRO-FORMA"
                        else "QUOTATION"
                    is DocumentModel.CreditNoteDoc -> "CREDIT NOTE"
                    is DocumentModel.PurchaseDoc -> "PURCHASE BILL"
                }
                val docNumber = when (doc) {
                    is DocumentModel.InvoiceDoc -> doc.entity.invoiceNumber
                    is DocumentModel.QuotationDoc -> doc.entity.quotationNumber
                    is DocumentModel.CreditNoteDoc -> doc.entity.creditNoteNumber
                    is DocumentModel.PurchaseDoc -> doc.entity.purchaseNumber
                }
                val totalAmount = when (doc) {
                    is DocumentModel.InvoiceDoc -> doc.entity.grandTotal
                    is DocumentModel.QuotationDoc -> doc.entity.grandTotal
                    is DocumentModel.CreditNoteDoc -> doc.entity.totalAmount
                    is DocumentModel.PurchaseDoc -> doc.entity.grandTotal
                }
                val docDateText = when (doc) {
                    is DocumentModel.InvoiceDoc -> {
                        val ms = com.digitalchopda.shared.util.DateTimeUtils.parseIsoDateToMillis(doc.entity.invoiceDate?.take(10))
                        if (ms > 0L) platformFormatDate(ms, "dd MMM yyyy")
                        else platformFormatDate(doc.entity.createdAt, "dd MMM yyyy, hh:mm a")
                    }
                    is DocumentModel.QuotationDoc -> {
                        val ms = com.digitalchopda.shared.util.DateTimeUtils.parseIsoDateToMillis(doc.entity.quotationDate?.take(10))
                        if (ms > 0L) platformFormatDate(ms, "dd MMM yyyy")
                        else platformFormatDate(doc.entity.createdAt, "dd MMM yyyy, hh:mm a")
                    }
                    is DocumentModel.CreditNoteDoc -> platformFormatDate(doc.entity.createdAt, "dd MMM yyyy, hh:mm a")
                    is DocumentModel.PurchaseDoc -> platformFormatDate(doc.entity.purchaseDate, "dd MMM yyyy, hh:mm a")
                }
                // Live payment & return totals from orderImpact (prevents stale Room balanceDue after payment/CN)
                val invImpactPayments = orderImpact?.payments.orEmpty()
                val invImpactCredits = orderImpact?.creditNotes.orEmpty()
                val hasLiveImpact = doc is DocumentModel.InvoiceDoc && orderImpact != null && (invImpactPayments.isNotEmpty() || invImpactCredits.isNotEmpty())
                val invPaidDisplay = if (doc is DocumentModel.InvoiceDoc) {
                    if (hasLiveImpact) {
                        invImpactPayments.sumOf { p -> if (p.totalSettledAmount > 0.0) p.totalSettledAmount else p.allocatedAmount }
                    } else doc.entity.paidAmount
                } else 0.0
                val invReturnsDisplay = if (doc is DocumentModel.InvoiceDoc && hasLiveImpact) {
                    invImpactCredits.sumOf { cn -> if (cn.totalAmount > 0.0) cn.totalAmount else cn.amount }
                } else 0.0
                val invDueDisplay = if (doc is DocumentModel.InvoiceDoc) {
                    if (hasLiveImpact) {
                        (doc.entity.grandTotal - invPaidDisplay - invReturnsDisplay).coerceAtLeast(0.0)
                    } else doc.entity.balanceDue
                } else 0.0
                val docSyncStatus = when (doc) {
                    is DocumentModel.InvoiceDoc -> doc.entity.syncStatus
                    is DocumentModel.QuotationDoc -> doc.entity.syncStatus
                    is DocumentModel.CreditNoteDoc -> doc.entity.syncStatus
                    is DocumentModel.PurchaseDoc -> doc.entity.syncStatus
                }.uppercase()
                val isDocSyncFailed = docSyncStatus == "FAILED"
                val isDocSyncPending = docSyncStatus in listOf("PENDING_SYNC", "SYNCING")
                val (statusText, statusTone) = when (doc) {
                    is DocumentModel.InvoiceDoc -> when {
                        isDocSyncFailed -> "SYNC FAILED" to ChopdaTone.DANGER
                        invDueDisplay <= 0.01 && (invPaidDisplay > 0.0 || invReturnsDisplay > 0.0 || doc.entity.status.equals("PAID", ignoreCase = true)) -> "PAID ✓" to ChopdaTone.SUCCESS
                        invPaidDisplay > 0.01 || invReturnsDisplay > 0.01 || doc.entity.status.equals("PARTIAL", ignoreCase = true) -> "PARTIAL" to ChopdaTone.WARNING
                        else -> "UNPAID" to ChopdaTone.DANGER
                    }
                    is DocumentModel.QuotationDoc -> when {
                        isDocSyncFailed -> "SYNC FAILED" to ChopdaTone.DANGER
                        doc.entity.status.uppercase() == "CONVERTED" -> "CONVERTED ✓" to ChopdaTone.SUCCESS
                        doc.entity.status.uppercase() == "ACCEPTED" -> "ACCEPTED ✓" to ChopdaTone.SUCCESS
                        doc.entity.status.uppercase() in listOf("DECLINED", "REJECTED") -> "DECLINED" to ChopdaTone.DANGER
                        doc.entity.status.uppercase() == "SENT" -> "SENT" to ChopdaTone.INFO
                        doc.entity.status.uppercase() == "EXPIRED" -> "EXPIRED" to ChopdaTone.NEUTRAL
                        else -> "PENDING" to ChopdaTone.WARNING
                    }
                    is DocumentModel.CreditNoteDoc -> when {
                        isDocSyncFailed -> "SYNC FAILED" to ChopdaTone.DANGER
                        doc.entity.status.uppercase() in listOf("VOID", "VOIDED", "CANCELLED", "CANCELED") -> "VOIDED" to ChopdaTone.DANGER
                        doc.entity.status.uppercase() in listOf("CLOSED", "APPLIED") || doc.entity.isApplied -> "CLOSED ✓" to ChopdaTone.SUCCESS
                        else -> "OPEN ✓" to ChopdaTone.SUCCESS
                    }
                    is DocumentModel.PurchaseDoc -> when {
                        isDocSyncFailed -> "SYNC FAILED" to ChopdaTone.DANGER
                        doc.entity.paymentStatus.trim().lowercase() == "paid" -> "PAID ✓" to ChopdaTone.SUCCESS
                        doc.entity.paymentStatus.trim().lowercase() in listOf("partially_paid", "partial") -> "PARTIAL" to ChopdaTone.WARNING
                        else -> "UNPAID" to ChopdaTone.DANGER
                    }
                }
                if (isDocSyncFailed || isDocSyncPending) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = if (isDocSyncFailed) BentoRoseTint else BentoAmberTint,
                        border = BorderStroke(
                            1.dp,
                            if (isDocSyncFailed) BentoRoseInk.copy(alpha = 0.4f) else BentoAmberInk.copy(alpha = 0.4f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isDocSyncFailed) "Not synced to server" else "Waiting to sync",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDocSyncFailed) BentoRoseInk else BentoAmberInk
                                    )
                                )
                                Text(
                                    text = if (isDocSyncFailed) "Saved on this device only. Retry to upload." else "Will upload automatically when online.",
                                    style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 11.sp)
                                )
                            }
                            if (isDocSyncFailed) {
                                TextButton(
                                    onClick = {
                                        scope.launch {
                                            withContext(Dispatchers.Default) {
                                                when (doc) {
                                                    is DocumentModel.CreditNoteDoc -> {
                                                        container.database.creditNoteDao().updateSyncStatus(doc.entity.id, "PENDING_SYNC")
                                                        creditNoteRepository?.syncPendingCreditNotes()
                                                    }
                                                    is DocumentModel.InvoiceDoc -> {
                                                        container.database.invoiceDao().updateSyncStatusAndError(doc.entity.id, "PENDING_SYNC", null)
                                                        billingRepository.syncPendingInvoices()
                                                    }
                                                    is DocumentModel.QuotationDoc -> {
                                                        container.database.quotationDao().updateSyncStatus(doc.entity.id, "PENDING_SYNC")
                                                        quotationRepository?.syncPendingQuotations()
                                                    }
                                                    is DocumentModel.PurchaseDoc -> {
                                                        container.purchaseRepository.syncPendingPurchases()
                                                    }
                                                }
                                            }
                                            container.feedbackDriver.showToast("Sync retry triggered")
                                        }
                                    }
                                ) {
                                    Text("Retry", fontWeight = FontWeight.Bold, color = BrandPrimaryBlue)
                                }
                            }
                        }
                    }
                }
                var showFulfillmentMenu by remember(docNumber) { mutableStateOf(false) }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = ChopdaSurface,
                    border = BorderStroke(1.dp, ChopdaBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        // Row 1: Doc type badge + Number + Date  |  Fulfillment dropdown + Payment status chip
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val isCreditNoteHero = doc is DocumentModel.CreditNoteDoc
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (isCreditNoteHero) BentoRoseTint else BentoBlueTint)
                                            .padding(horizontal = 7.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = docLabel,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = if (isCreditNoteHero) BentoRoseInk else BentoBlueInk,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 9.5.sp,
                                                letterSpacing = 0.5.sp
                                            )
                                        )
                                    }
                                    Text(
                                        text = docNumber,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Black,
                                            color = TextPrimary,
                                            letterSpacing = 0.2.sp
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = docDateText,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = TextMuted,
                                        fontSize = 11.sp
                                    )
                                )
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (doc is DocumentModel.InvoiceDoc) {
                                    val inv = doc.entity
                                    val fStatus = inv.fulfillmentStatus.lowercase()
                                    val (fText, fTone) = when (fStatus) {
                                        "ready" -> "READY ▾" to ChopdaTone.INFO
                                        "dispatched" -> "DISPATCHED ▾" to ChopdaTone.PURPLE
                                        "delivered" -> "DELIVERED ✓" to ChopdaTone.SUCCESS
                                        else -> "NOT READY ▾" to ChopdaTone.WARNING
                                    }
                                    val fStyle = com.digitalchopda.shared.core.designsystem.resolveChopdaToneStyle(fTone)
                                    Box {
                                        Row(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(fStyle.background)
                                                .clickable(enabled = !isUpdatingFulfillment) {
                                                    if (activeCompany.isExpired) showSubscriptionDialog = true
                                                    else showFulfillmentMenu = true
                                                }
                                                .padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            if (isUpdatingFulfillment) {
                                                CircularProgressIndicator(
                                                    color = fStyle.text,
                                                    strokeWidth = 1.5.dp,
                                                    modifier = Modifier.size(11.dp)
                                                )
                                            }
                                            Text(
                                                text = fText,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = fStyle.text,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 10.sp
                                                )
                                            )
                                        }
                                        DropdownMenu(
                                            expanded = showFulfillmentMenu,
                                            onDismissRequest = { showFulfillmentMenu = false }
                                        ) {
                                            val options = listOf(
                                                "not_ready" to "Not Ready",
                                                "ready" to "Ready for Dispatch",
                                                "dispatched" to "Dispatched",
                                                "delivered" to "Delivered"
                                            )
                                            options.forEach { (targetKey, targetLabel) ->
                                                DropdownMenuItem(
                                                    text = {
                                                        Text(
                                                            text = if (fStatus == targetKey || (targetKey == "not_ready" && fStatus.isBlank())) "✓ $targetLabel" else targetLabel,
                                                            fontWeight = if (fStatus == targetKey) FontWeight.Bold else FontWeight.Normal
                                                        )
                                                    },
                                                    onClick = {
                                                        showFulfillmentMenu = false
                                                        scope.launch {
                                                            isUpdatingFulfillment = true
                                                            try {
                                                                billingRepository.updateFulfillmentStatus(inv.id, inv.serverOrderId, targetKey)
                                                                val reloaded = withContext(Dispatchers.Default) {
                                                                    billingRepository.getInvoiceById(inv.id)
                                                                }
                                                                if (reloaded != null) {
                                                                    document = DocumentModel.InvoiceDoc(reloaded)
                                                                }
                                                            } catch (e: CancellationException) {
                                                                throw e
                                                            } finally {
                                                                isUpdatingFulfillment = false
                                                            }
                                                        }
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                                ChopdaStatusChip(text = statusText, tone = statusTone, compact = true)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = ChopdaBorderSubtle, thickness = 0.8.dp)
                        Spacer(modifier = Modifier.height(10.dp))

                        // Row 2: Merged Party / Client row with compact WhatsApp & Call icon buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val (avatarBg, avatarText) = getAvatarColors(partyName)
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(avatarBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = partyName.ifBlank { "W" }.take(1).uppercase(),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = avatarText
                                    )
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = partyName.ifBlank { "Walk-in Customer" },
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (partyPhone.isNotBlank()) {
                                    Text(
                                        text = partyPhone,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = TextMuted,
                                            fontSize = 11.sp
                                        )
                                    )
                                }
                            }
                            if (partyPhone.isNotBlank()) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(BentoEmeraldTint)
                                        .clickable {
                                            val currentDoc = document ?: return@clickable
                                            if (isGeneratingPdf) return@clickable
                                            scope.launch {
                                                isGeneratingPdf = true
                                                try {
                                                    val pdfPath = resolveOrDownloadDocumentPdf(currentDoc)
                                                    dispatchCurrentDocWhatsApp(currentDoc, pdfPath)
                                                } catch (_: Exception) {
                                                    container.feedbackDriver.showToast("Could not prepare PDF. Please try again.", isError = true)
                                                } finally {
                                                    isGeneratingPdf = false
                                                }
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.Chat,
                                        contentDescription = "WhatsApp",
                                        tint = BentoEmeraldInk,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(BentoBlueTint)
                                        .clickable { container.shareLauncher.openDialer(partyPhone) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.Call,
                                        contentDescription = "Call",
                                        tint = BentoBlueInk,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = ChopdaBorderSubtle, thickness = 0.8.dp)
                        Spacer(modifier = Modifier.height(10.dp))

                        // Row 3: Receipt-style Total Amount well + Live Paid / Ret. / Due breakdown
                        val hasBalanceDueHero = when (doc) {
                            is DocumentModel.InvoiceDoc -> invDueDisplay > 0.01
                            is DocumentModel.PurchaseDoc -> (doc.entity.grandTotal - doc.entity.paidAmount) > 0.01
                            else -> false
                        }
                        val totalWellBg = when {
                            doc is DocumentModel.CreditNoteDoc -> BentoRoseTint
                            hasBalanceDueHero -> BentoBlueTint
                            else -> BentoEmeraldTint
                        }
                        val totalAmtColor = when {
                            doc is DocumentModel.CreditNoteDoc -> BentoRoseInk
                            hasBalanceDueHero -> TextPrimary
                            else -> BentoEmeraldInk
                        }
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = totalWellBg
                        ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = CurrencyFormatter.formatINR(totalAmount),
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.Black,
                                    color = totalAmtColor,
                                    fontFeatureSettings = "tnum"
                                )
                            )
                            if (doc is DocumentModel.InvoiceDoc) {
                                Column(horizontalAlignment = Alignment.End) {
                                    val settlementParts = buildList {
                                        if (invPaidDisplay > 0.01) add("Paid ${CurrencyFormatter.formatINR(invPaidDisplay)}")
                                        if (invReturnsDisplay > 0.01) add("Ret. ${CurrencyFormatter.formatINR(invReturnsDisplay)}")
                                    }
                                    if (settlementParts.isNotEmpty()) {
                                        Text(
                                            text = settlementParts.joinToString(" · "),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = BentoEmeraldInk,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 11.sp,
                                                fontFeatureSettings = "tnum"
                                            )
                                        )
                                    }
                                    Text(
                                        text = if (invDueDisplay <= 0.01) "Fully Settled" else "Due: ${CurrencyFormatter.formatINR(invDueDisplay)}",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = if (invDueDisplay <= 0.01) BentoEmeraldInk else BentoRoseInk,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontFeatureSettings = "tnum"
                                        )
                                    )
                                }
                            } else if (doc is DocumentModel.PurchaseDoc) {
                                val purDue = (doc.entity.grandTotal - doc.entity.paidAmount).coerceAtLeast(0.0)
                                Column(horizontalAlignment = Alignment.End) {
                                    if (doc.entity.paidAmount > 0.01) {
                                        Text(
                                            text = "Paid ${CurrencyFormatter.formatINR(doc.entity.paidAmount)}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = BentoEmeraldInk,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 11.sp,
                                                fontFeatureSettings = "tnum"
                                            )
                                        )
                                    }
                                    Text(
                                        text = if (purDue <= 0.01) "Fully Settled" else "Due: ${CurrencyFormatter.formatINR(purDue)}",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = if (purDue <= 0.01) BentoEmeraldInk else BentoRoseInk,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontFeatureSettings = "tnum"
                                        )
                                    )
                                }
                            }
                        }
                        }

                        if (doc is DocumentModel.InvoiceDoc && invDueDisplay > 0.01) {
                            val availCred = availableCreditsResp
                            if (availCred != null && availCred.totalAvailableCredit > 0.01 && doc.entity.status.lowercase() !in listOf("cancelled", "draft")) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            if (activeCompany.isExpired) showSubscriptionDialog = true
                                            else {
                                                applyModalError = null
                                                showApplyCreditsModal = true
                                            }
                                        },
                                    shape = RoundedCornerShape(10.dp),
                                    color = BentoBlueTint,
                                    border = BorderStroke(1.dp, BrandPrimaryBlueBorder)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Credits Available: ${CurrencyFormatter.formatINR(availCred.totalAvailableCredit)}",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                color = BrandPrimaryBlueInk,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                        Text(
                                            text = "Apply Now ›",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                color = BrandPrimaryBlueInk,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // If Credit Note: Show Reason and Original Bill
                if (doc is DocumentModel.CreditNoteDoc) {
                    ChopdaGroupedCard(sectionTitle = "SALES RETURN METADATA") {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Return Reason", style = MaterialTheme.typography.bodySmall.copy(color = TextMuted))
                                Text(doc.entity.reason, style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary, fontWeight = FontWeight.Bold))
                            }
                            if (doc.entity.originalInvoiceNumber.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                HorizontalDivider(color = ChopdaBorderSubtle)
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            scope.launch {
                                                val targetInv = withContext(Dispatchers.Default) {
                                                    billingRepository.getInvoiceByNumber(activeCompany.id, doc.entity.originalInvoiceNumber)
                                                        ?: doc.entity.orderId?.takeIf { it > 0L }?.let {
                                                            billingRepository.getInvoiceById(it)
                                                                ?: billingRepository.getInvoiceByServerOrderId(it)
                                                        }
                                                }
                                                if (targetInv != null) {
                                                    onNavigateToDocumentDetail("invoice", targetInv.id)
                                                } else {
                                                    container.feedbackDriver.showToast("Invoice ${doc.entity.originalInvoiceNumber} is still syncing.")
                                                }
                                            }
                                        }
                                        .padding(vertical = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Against Invoice", style = MaterialTheme.typography.bodySmall.copy(color = TextMuted))
                                    Text("${doc.entity.originalInvoiceNumber} ›", style = MaterialTheme.typography.bodySmall.copy(color = BrandPrimaryBlueInk, fontWeight = FontWeight.Bold))
                                }
                            }
                            if (doc.entity.notes.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                HorizontalDivider(color = ChopdaBorderSubtle)
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Remarks", style = MaterialTheme.typography.bodySmall.copy(color = TextMuted))
                                    Text(doc.entity.notes, style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary))
                                }
                            }
                            val liveStatus = creditNoteLiveDetail?.status?.lowercase() ?: doc.entity.status.lowercase()
                            val liveRemaining = creditNoteLiveDetail?.remainingCredit
                                ?: if (doc.entity.isApplied || liveStatus == "closed" || liveStatus == "void" || liveStatus == "voided") 0.0 else doc.entity.totalAmount
                            val effectiveStatusLabel = if (liveRemaining <= 0.01 && liveStatus !in listOf("void", "voided")) "CLOSED" else liveStatus.uppercase()
                            Spacer(modifier = Modifier.height(6.dp))
                            HorizontalDivider(color = ChopdaBorderSubtle)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Remaining Credit", style = MaterialTheme.typography.bodySmall.copy(color = TextMuted))
                                Text(
                                    text = if (liveRemaining > 0.01) CurrencyFormatter.formatINR(liveRemaining) else "₹ 0.00 ($effectiveStatusLabel)",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = if (liveRemaining > 0.01) BentoEmeraldInk else TextMuted,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                            if (liveRemaining > 0.01 && liveStatus !in listOf("void", "closed")) {
                                Spacer(modifier = Modifier.height(10.dp))
                                OutlinedButton(
                                    onClick = {
                                        if (activeCompany.isExpired) {
                                            showSubscriptionDialog = true
                                        } else {
                                            applyModalError = null
                                            scope.launch {
                                                val srvCustId = creditNoteLiveDetail?.contactId
                                                    ?: resolveServerCustomerId(null, doc.entity.customerName, doc.entity.customerPhone)
                                                if (srvCustId == null || srvCustId <= 0L) {
                                                    container.feedbackDriver.showToast("Customer not synced yet")
                                                } else {
                                                    cnUnpaidInvoices = withContext(Dispatchers.Default) {
                                                        customerRepository?.fetchCustomerUnpaidInvoices(srvCustId)?.getOrNull().orEmpty()
                                                    }
                                                    showApplyCnModal = true
                                                }
                                            }
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(containerColor = BentoBlueTint),
                                    border = BorderStroke(1.dp, BrandPrimaryBlueBorder)
                                ) {
                                    Text("Apply Credit to Unpaid Invoices", color = BrandPrimaryBlueInk, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Items Breakdown Table
                val parsedItems = when (doc) {
                    is DocumentModel.InvoiceDoc -> DocumentItemParser.parseLineItems(
                        itemsJson = doc.entity.itemsJson,
                        itemsSummary = doc.entity.itemsSummary,
                        defaultSubtotal = doc.entity.subtotal
                    )
                    is DocumentModel.QuotationDoc -> DocumentItemParser.parseLineItems(
                        itemsJson = doc.entity.itemsJson,
                        itemsSummary = doc.entity.itemsSummary,
                        defaultSubtotal = doc.entity.subtotal
                    )
                    is DocumentModel.CreditNoteDoc -> DocumentItemParser.parseLineItems(
                        itemsJson = doc.entity.itemsJson,
                        itemsSummary = doc.entity.itemsSummary,
                        defaultSubtotal = doc.entity.subtotal
                    )
                    is DocumentModel.PurchaseDoc -> doc.entity.items.map { pItem ->
                        LineItem(
                            sku = pItem.hsnCode.orEmpty(),
                            title = pItem.productName,
                            quantity = pItem.quantity,
                            unitPrice = pItem.unitPrice,
                            gstRatePercent = pItem.gstRate
                        )
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = ChopdaSurface,
                    border = BorderStroke(1.dp, ChopdaBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ITEMIZED PRODUCTS & PRICING",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextSubtle,
                                    letterSpacing = 0.6.sp
                                )
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(BentoBlueTint)
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "${parsedItems.size} ${if (parsedItems.size == 1) "item" else "items"}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = BentoBlueInk,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        if (parsedItems.isEmpty()) {
                            Text("Standard invoice goods", color = TextMuted, fontSize = 13.sp)
                        } else {
                            // Column Headers Row
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ChopdaSurfaceVariant)
                                    .padding(horizontal = 8.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "#",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = TextMuted,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    ),
                                    modifier = Modifier.width(20.dp)
                                )
                                Text(
                                    text = strings.itemsLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = TextMuted,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "Qty",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = TextMuted,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    ),
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.width(34.dp)
                                )
                                Text(
                                    text = "Rate",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = TextMuted,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    ),
                                    textAlign = TextAlign.End,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.width(74.dp)
                                )
                                Text(
                                    text = strings.totalLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = TextMuted,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    ),
                                    textAlign = TextAlign.End,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.width(78.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            parsedItems.forEachIndexed { idx, itm ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 4.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${idx + 1}",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = TextSubtle,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 12.sp
                                        ),
                                        modifier = Modifier.width(20.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                                        Text(
                                            text = itm.title,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                color = TextPrimary,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 13.sp
                                            )
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            if (itm.sku.isNotBlank()) {
                                                Text(
                                                    text = itm.sku,
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        color = TextMuted,
                                                        fontSize = 10.sp
                                                    )
                                                )
                                                Text("•", color = TextMuted, fontSize = 10.sp)
                                            }
                                            Text(
                                                text = "GST ${itm.gstRatePercent.toInt()}%${if (itm.isTaxIncluded) " (Incl.)" else ""}",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = BentoEmeraldInk,
                                                    fontWeight = FontWeight.Medium,
                                                    fontSize = 10.sp
                                                )
                                            )
                                        }
                                        if (itm.discountValue > 0.005) {
                                            val discLabel = if (itm.discountPercent > 0.005) {
                                                val pctText = itm.discountPercent.toString().removeSuffix(".0")
                                                "Disc $pctText% (-${CurrencyFormatter.formatCurrencyExact(itm.discountValue)})"
                                            } else {
                                                "Disc -${CurrencyFormatter.formatCurrencyExact(itm.discountValue)}"
                                            }
                                            Text(
                                                text = discLabel,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = BentoEmeraldInk,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 10.sp
                                                )
                                            )
                                        }
                                    }
                                    Text(
                                        text = com.digitalchopda.shared.domain.model.formatQuantity(itm.quantity),
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        ),
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.width(34.dp)
                                    )
                                    Text(
                                        text = CurrencyFormatter.formatCurrencyExact(itm.baseUnitPrice),
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = TextMuted,
                                            fontSize = 11.sp
                                        ),
                                        textAlign = TextAlign.End,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.width(74.dp)
                                    )
                                    Text(
                                        text = CurrencyFormatter.formatINR(itm.total),
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        ),
                                        textAlign = TextAlign.End,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.width(78.dp)
                                    )
                                }
                                if (idx < parsedItems.size - 1) {
                                    HorizontalDivider(color = ChopdaBorderSubtle, modifier = Modifier.padding(vertical = 2.dp))
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            HorizontalDivider(color = ChopdaBorder, thickness = 1.dp)
                            Spacer(modifier = Modifier.height(6.dp))

                            // Items Total Summary Bar
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Total Qty: ${com.digitalchopda.shared.domain.model.formatQuantity(parsedItems.sumOf { it.quantity })} units",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = TextMuted,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 11.sp
                                    )
                                )
                                Text(
                                    text = "Taxable: ${CurrencyFormatter.formatINR(parsedItems.sumOf { it.subtotal })}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = BentoEmeraldInk,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                )
                            }
                        }
                    }
                }

                // Tax & Totals Card (Receipt-style clean spacing)
                ChopdaGroupedCard(sectionTitle = "FINANCIAL SUMMARY") {
                    Column(modifier = Modifier.padding(16.dp)) {

                        val totalItemDiscounts = parsedItems.sumOf { it.discountValue }
                        when (doc) {
                            is DocumentModel.InvoiceDoc -> {
                                val inv = doc.entity
                                val hasEntityDisc = inv.discountType.equals("entity_level", ignoreCase = true) && inv.discountAmount > 0.005
                                val displaySub = if (hasEntityDisc && inv.isDiscountBeforeTax) inv.subtotal + inv.discountAmount else inv.subtotal
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(if (hasEntityDisc && inv.isDiscountBeforeTax) "Items Subtotal" else "Taxable Subtotal", style = MaterialTheme.typography.bodySmall.copy(color = TextMuted))
                                    Text(CurrencyFormatter.formatCurrencyExact(displaySub), style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary))
                                }
                                if (totalItemDiscounts > 0.005) {
                                    Spacer(modifier = Modifier.height(5.dp))
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Item Discounts", style = MaterialTheme.typography.bodySmall.copy(color = BentoEmeraldInk))
                                        Text("-${CurrencyFormatter.formatCurrencyExact(totalItemDiscounts)}", style = MaterialTheme.typography.bodySmall.copy(color = BentoEmeraldInk))
                                    }
                                }
                                if (hasEntityDisc && inv.isDiscountBeforeTax) {
                                    Spacer(modifier = Modifier.height(5.dp))
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Discount", style = MaterialTheme.typography.bodySmall.copy(color = BentoEmeraldInk))
                                        Text("-${CurrencyFormatter.formatCurrencyExact(inv.discountAmount)}", style = MaterialTheme.typography.bodySmall.copy(color = BentoEmeraldInk))
                                    }
                                }
                                Spacer(modifier = Modifier.height(5.dp))
                                if (inv.cgst > 0 || inv.sgst > 0) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("CGST", style = MaterialTheme.typography.bodySmall.copy(color = TextMuted))
                                        Text(CurrencyFormatter.formatCurrencyExact(inv.cgst), style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary))
                                    }
                                    Spacer(modifier = Modifier.height(5.dp))
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("SGST", style = MaterialTheme.typography.bodySmall.copy(color = TextMuted))
                                        Text(CurrencyFormatter.formatCurrencyExact(inv.sgst), style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary))
                                    }
                                }
                                if (inv.igst > 0) {
                                    Spacer(modifier = Modifier.height(5.dp))
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("IGST", style = MaterialTheme.typography.bodySmall.copy(color = TextMuted))
                                        Text(CurrencyFormatter.formatCurrencyExact(inv.igst), style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary))
                                    }
                                }
                                if (hasEntityDisc && !inv.isDiscountBeforeTax) {
                                    Spacer(modifier = Modifier.height(5.dp))
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Discount (After Tax)", style = MaterialTheme.typography.bodySmall.copy(color = BentoEmeraldInk))
                                        Text("-${CurrencyFormatter.formatCurrencyExact(inv.discountAmount)}", style = MaterialTheme.typography.bodySmall.copy(color = BentoEmeraldInk))
                                    }
                                }
                                if (inv.roundOff != 0.0) {
                                    Spacer(modifier = Modifier.height(5.dp))
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Round Off", style = MaterialTheme.typography.bodySmall.copy(color = TextMuted))
                                        Text(CurrencyFormatter.formatCurrencyExact(inv.roundOff), style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary))
                                    }
                                }
                            }
                            is DocumentModel.QuotationDoc -> {
                                val q = doc.entity
                                val hasQuoteDisc = q.discountType.equals("entity_level", ignoreCase = true) && q.discountAmount > 0.005
                                val displaySub = if (hasQuoteDisc && q.isDiscountBeforeTax) q.subtotal + q.discountAmount else q.subtotal
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(if (hasQuoteDisc && q.isDiscountBeforeTax) "Items Subtotal" else "Subtotal", style = MaterialTheme.typography.bodySmall.copy(color = TextMuted))
                                    Text(CurrencyFormatter.formatCurrencyExact(displaySub), style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary))
                                }
                                if (totalItemDiscounts > 0.005) {
                                    Spacer(modifier = Modifier.height(5.dp))
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Item Discounts", style = MaterialTheme.typography.bodySmall.copy(color = BentoEmeraldInk))
                                        Text("-${CurrencyFormatter.formatCurrencyExact(totalItemDiscounts)}", style = MaterialTheme.typography.bodySmall.copy(color = BentoEmeraldInk))
                                    }
                                }
                                if (hasQuoteDisc && q.isDiscountBeforeTax) {
                                    Spacer(modifier = Modifier.height(5.dp))
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Discount", style = MaterialTheme.typography.bodySmall.copy(color = BentoEmeraldInk))
                                        Text("-${CurrencyFormatter.formatCurrencyExact(q.discountAmount)}", style = MaterialTheme.typography.bodySmall.copy(color = BentoEmeraldInk))
                                    }
                                }
                                Spacer(modifier = Modifier.height(5.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Estimated Tax", style = MaterialTheme.typography.bodySmall.copy(color = TextMuted))
                                    Text(CurrencyFormatter.formatCurrencyExact(q.taxAmount), style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary))
                                }
                                if (hasQuoteDisc && !q.isDiscountBeforeTax) {
                                    Spacer(modifier = Modifier.height(5.dp))
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Discount (After Tax)", style = MaterialTheme.typography.bodySmall.copy(color = BentoEmeraldInk))
                                        Text("-${CurrencyFormatter.formatCurrencyExact(q.discountAmount)}", style = MaterialTheme.typography.bodySmall.copy(color = BentoEmeraldInk))
                                    }
                                }
                            }
                            is DocumentModel.CreditNoteDoc -> {
                                val cn = doc.entity
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Return Subtotal", style = MaterialTheme.typography.bodySmall.copy(color = TextMuted))
                                    Text(CurrencyFormatter.formatCurrencyExact(cn.subtotal), style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary))
                                }
                                Spacer(modifier = Modifier.height(5.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Reversed Tax", style = MaterialTheme.typography.bodySmall.copy(color = TextMuted))
                                    Text(CurrencyFormatter.formatCurrencyExact(cn.taxAmount), style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary))
                                }
                            }
                            is DocumentModel.PurchaseDoc -> {
                                val pur = doc.entity
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Taxable Subtotal", style = MaterialTheme.typography.bodySmall.copy(color = TextMuted))
                                    Text(CurrencyFormatter.formatCurrencyExact(pur.subtotal), style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary))
                                }
                                Spacer(modifier = Modifier.height(5.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Input Tax (GST)", style = MaterialTheme.typography.bodySmall.copy(color = TextMuted))
                                    Text(CurrencyFormatter.formatCurrencyExact(pur.taxAmount), style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary))
                                }
                                val purDue = (pur.grandTotal - pur.paidAmount).coerceAtLeast(0.0)
                                Spacer(modifier = Modifier.height(5.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Paid: ${CurrencyFormatter.formatCurrencyExact(pur.paidAmount)}", style = MaterialTheme.typography.bodySmall.copy(color = BentoEmeraldInk))
                                    Text("Balance Due: ${CurrencyFormatter.formatCurrencyExact(purDue)}", style = MaterialTheme.typography.bodySmall.copy(color = if (purDue > 0.01) BentoRoseInk else BentoEmeraldInk, fontWeight = FontWeight.Bold))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = ChopdaBorderSubtle)
                        Spacer(modifier = Modifier.height(10.dp))

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = if (doc is DocumentModel.CreditNoteDoc) BentoRoseTint else BentoBlueTint
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = strings.totalLabel,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                )
                                Text(
                                    text = CurrencyFormatter.formatCurrencyExact(
                                        when (doc) {
                                            is DocumentModel.InvoiceDoc -> doc.entity.grandTotal
                                            is DocumentModel.QuotationDoc -> doc.entity.grandTotal
                                            is DocumentModel.CreditNoteDoc -> doc.entity.totalAmount
                                            is DocumentModel.PurchaseDoc -> doc.entity.grandTotal
                                        }
                                    ),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Black,
                                        color = if (doc is DocumentModel.CreditNoteDoc) BentoRoseInk else BentoBlueInk,
                                        fontFeatureSettings = "tnum"
                                    )
                                )
                            }
                        }
                    }
                }

                // Linked Payments & Credit Notes Section (Zoho / Web Dashboard Parity)
                if (doc is DocumentModel.InvoiceDoc) {
                    val linkedPayments = orderImpact?.payments ?: emptyList()
                    val linkedCredits = orderImpact?.creditNotes ?: emptyList()
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .onGloballyPositioned { coords ->
                                paymentsCardY = coords.positionInParent().y.toInt()
                            },
                        shape = RoundedCornerShape(18.dp),
                        color = ChopdaSurface,
                        border = BorderStroke(1.dp, ChopdaBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "PAYMENTS & CREDITS APPLIED",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = BrandPrimaryBlueInk,
                                        letterSpacing = 0.6.sp
                                    )
                                )
                                if (isLoadingImpact) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = BrandPrimaryBlue)
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(ChopdaSurfaceVariant)
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(
                                    0 to "Payments (${linkedPayments.size})",
                                    1 to "Credit Notes (${linkedCredits.size})"
                                ).forEach { (tabIdx, tabLabel) ->
                                    val selected = linkedTabIndex == tabIdx
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (selected) BrandPrimaryBlue else Color.Transparent)
                                            .clickable { linkedTabIndex = tabIdx }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = tabLabel,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (selected) Color.White else TextMuted
                                            )
                                        )
                                    }
                                }
                            }

                            if (linkedTabIndex == 0) {
                                if (linkedPayments.isEmpty()) {
                                    Text(
                                        text = "No payments allocated to this invoice yet.",
                                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                                    )
                                } else {
                                    linkedPayments.forEach { p ->
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { onNavigateToPaymentDetail(p.paymentId) },
                                            shape = RoundedCornerShape(12.dp),
                                            color = ChopdaCanvas,
                                            border = BorderStroke(1.dp, ChopdaBorder)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(12.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        Text(
                                                            text = p.receiptNumber ?: "REC-${p.paymentId}",
                                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                                fontWeight = FontWeight.Bold,
                                                                color = TextPrimary
                                                            )
                                                        )
                                                        ChopdaStatusChip(
                                                            text = (p.paymentMode ?: "CASH").uppercase(),
                                                            tone = ChopdaTone.INFO
                                                        )
                                                    }
                                                    Text(
                                                        text = p.paidAt?.take(10) ?: "Tap to view receipt",
                                                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                                                    )
                                                }
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Text(
                                                        text = CurrencyFormatter.formatINR(p.totalSettledAmount),
                                                        style = MaterialTheme.typography.bodyMedium.copy(
                                                            fontWeight = FontWeight.Black,
                                                            color = BentoEmeraldInk
                                                        )
                                                    )
                                                    IconButton(
                                                        onClick = {
                                                            if (activeCompany.isExpired) {
                                                                showSubscriptionDialog = true
                                                                return@IconButton
                                                            }
                                                            paymentForDeleteModal = p
                                                            paymentImpactResponse = null
                                                            paymentDeleteError = null
                                                            isSubmittingPaymentDelete = false
                                                            if (p.paymentId > 0L) {
                                                                isAnalyzingPaymentDelete = true
                                                                scope.launch {
                                                                    val res = withContext(Dispatchers.Default) {
                                                                        billingRepository.fetchPaymentImpact(p.paymentId)
                                                                    }
                                                                    paymentImpactResponse = res.getOrNull()
                                                                    if (res.isFailure) {
                                                                        paymentDeleteError = com.digitalchopda.shared.util.humanizeUserError(
                                                                            res.exceptionOrNull()?.message,
                                                                            "Could not analyze payment impact."
                                                                        )
                                                                    }
                                                                    isAnalyzingPaymentDelete = false
                                                                }
                                                            } else {
                                                                isAnalyzingPaymentDelete = false
                                                            }
                                                        },
                                                        modifier = Modifier.size(30.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.Delete,
                                                            contentDescription = "Unlink or Void Payment",
                                                            tint = BentoRoseInk,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            } else {
                                if (linkedCredits.isEmpty()) {
                                    Text(
                                        text = "No credit notes / sales returns applied to this invoice.",
                                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                                    )
                                } else {
                                    linkedCredits.forEach { cn ->
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    scope.launch {
                                                        val localCn = withContext(Dispatchers.Default) {
                                                            creditNoteRepository.getCreditNoteByServerId(cn.id)
                                                        }
                                                        if (localCn != null) {
                                                            onNavigateToDocumentDetail("credit_note", localCn.id)
                                                        } else if (cn.id > 0L) {
                                                            // Pass negated server ID so DocumentDetailScreen looks up by serverCreditNoteId without colliding with local PKs
                                                            container.feedbackDriver.showToast("Syncing credit note ${cn.creditNoteNumber ?: "#${cn.id}"}…")
                                                            onNavigateToDocumentDetail("credit_note", -cn.id)
                                                        }
                                                    }
                                                },
                                            shape = RoundedCornerShape(12.dp),
                                            color = ChopdaCanvas,
                                            border = BorderStroke(1.dp, ChopdaBorder)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(12.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = cn.creditNoteNumber ?: "CN-${cn.id}",
                                                        style = MaterialTheme.typography.bodyMedium.copy(
                                                            fontWeight = FontWeight.Bold,
                                                            color = TextPrimary
                                                        )
                                                    )
                                                    Text(
                                                        text = "${cn.reason ?: "Sales Return"} • ${cn.creditNoteDate?.take(10) ?: ""}",
                                                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                                                    )
                                                }
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Text(
                                                        text = CurrencyFormatter.formatINR(cn.totalAmount),
                                                        style = MaterialTheme.typography.bodyMedium.copy(
                                                            fontWeight = FontWeight.Black,
                                                            color = BentoRoseInk
                                                        )
                                                    )
                                                    var isUnlinkingCn by remember(cn.id) { mutableStateOf(false) }
                                                    TextButton(
                                                        enabled = !isUnlinkingCn,
                                                        onClick = {
                                                            if (activeCompany.isExpired) {
                                                                showSubscriptionDialog = true
                                                                return@TextButton
                                                            }
                                                            if (isUnlinkingCn) return@TextButton
                                                            isUnlinkingCn = true
                                                            scope.launch {
                                                                try {
                                                                    val res = withContext(Dispatchers.Default) {
                                                                        creditNoteRepository.unlinkCreditNote(cn.id, byServerId = true)
                                                                    }
                                                                    if (res.isSuccess) {
                                                                        container.feedbackDriver.showToast("Credit note unlinked from invoice")
                                                                        loadCurrentDocumentFromRoom()
                                                                    } else {
                                                                        container.feedbackDriver.showToast(
                                                                            com.digitalchopda.shared.util.humanizeUserError(res.exceptionOrNull()?.message, "Could not unlink credit note."),
                                                                            isError = true
                                                                        )
                                                                    }
                                                                } finally {
                                                                    isUnlinkingCn = false
                                                                }
                                                            }
                                                        }
                                                    ) {
                                                        Text(if (isUnlinkingCn) "…" else "Unlink", color = WarningAmber, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    ChopdaDocumentProgressOverlay(
        visible = isGeneratingPdf,
        docBadge = pdfOverlayBadge,
        title = pdfOverlayTitle,
        subtitle = pdfOverlaySubtitle,
        onCancel = {
            activePdfJob?.cancel()
            activePdfJob = null
            isGeneratingPdf = false
        },
        onUseInstantLocalCopy = instantCopyHandler
    )
}

    if (showReceivePaymentDialog && document is DocumentModel.InvoiceDoc && customerRepository != null) {
        val inv = (document as DocumentModel.InvoiceDoc).entity
        RecordPaymentDialog(
            isJama = true,
            partyName = inv.customerName.ifBlank { "Customer" },
            partyPhone = inv.customerPhone,
            unpaidInvoices = listOf(inv),
            initialInvoiceId = inv.id,
            onDismiss = { showReceivePaymentDialog = false },
            onConfirm = { _, _, _, _ -> },
            onConfirmPayment = { draft ->
                scope.launch {
                    val cust = withContext(Dispatchers.Default) {
                        customerRepository.resolveCustomer(activeCompany.id, inv.customerName, inv.customerPhone)
                    }
                    val custId = cust?.id ?: 1L
                    val savedPaymentId = customerRepository.recordPayment(
                        companyId = activeCompany.id,
                        customerId = custId,
                        amount = draft.amount,
                        isJama = true,
                        paymentMode = draft.paymentMode,
                        notes = draft.notes,
                        invoiceId = draft.selectedInvoice?.id ?: inv.id,
                        orderId = draft.selectedInvoice?.serverOrderId ?: inv.serverOrderId,
                        invoiceNumber = draft.selectedInvoice?.invoiceNumber ?: inv.invoiceNumber,
                        allocations = draft.allocations,
                        receiptNumber = draft.receiptNumber,
                        referenceNo = draft.referenceNo,
                        treasuryAccountId = draft.treasuryAccountId,
                        tdsAmount = draft.tdsAmount,
                        paidAtIso = draft.paidAtIso,
                        paidAtEpochMs = draft.paidAtEpochMs,
                        sendWhatsApp = draft.sendWhatsApp
                    )
                    resolvedPdfStorage.invalidateCachedPdf(
                        subDir = "invoices",
                        filename = "Invoice_${com.digitalchopda.shared.core.document.PdfCacheUtils.sanitizeFilename(inv.invoiceNumber)}.pdf"
                    )
                    loadCurrentDocumentFromRoom()
                    showReceivePaymentDialog = false
                    val savedStatus = if (savedPaymentId > 0L) {
                        container.database.paymentDao().getPaymentById(savedPaymentId)?.syncStatus
                    } else null
                    if (savedStatus == "SYNCED") {
                        container.feedbackDriver.showToast("Payment of ${CurrencyFormatter.formatINR(draft.amount)} received for ${inv.invoiceNumber}")
                    } else if (savedPaymentId > 0L) {
                        container.feedbackDriver.showToast("Saved offline — pending sync (${CurrencyFormatter.formatINR(draft.amount)} for ${inv.invoiceNumber})")
                    } else {
                        container.feedbackDriver.showToast("Could not record payment", isError = true)
                    }
                }
            }
        )
    }

    com.digitalchopda.shared.core.designsystem.SubscriptionPlansDialog(
        isOpen = showSubscriptionDialog,
        currentPlanTier = activeCompany.plan,
        firmName = activeCompany.firmName,
        onDismissRequest = { showSubscriptionDialog = false }
    )

    if (showPurchaseDebitNoteDialog && document is DocumentModel.PurchaseDoc) {
        val pur = (document as DocumentModel.PurchaseDoc).entity
        val allParties by remember(activeCompany.id, customerRepository) {
            customerRepository?.getRecentCustomersForCompany(activeCompany.id) ?: kotlinx.coroutines.flow.flowOf(emptyList())
        }.collectAsStateWithLifecycle(initialValue = emptyList())
        val supplierChoices = remember(allParties, pur.supplierId) {
            val sups = allParties.filter { it.partyType.equals("supplier", true) || it.partyType.equals("both", true) || it.id == pur.supplierId || it.serverContactId == pur.supplierId }
            sups.ifEmpty { allParties }
        }
        CreateDebitNoteDialog(
            companyId = activeCompany.id,
            suppliers = supplierChoices,
            purchases = listOf(pur),
            purchaseRepository = container.purchaseRepository,
            initialSupplierId = pur.supplierId,
            initialPurchaseId = pur.id,
            onDismiss = { showPurchaseDebitNoteDialog = false },
            onCreated = { msg ->
                showPurchaseDebitNoteDialog = false
                scope.launch { loadCurrentDocumentFromRoom() }
                container.feedbackDriver.showToast("✓ $msg")
            }
        )
    }

    if (showPurchasePayDialog && document is DocumentModel.PurchaseDoc) {
        val pur = (document as DocumentModel.PurchaseDoc).entity
        QuickPayPurchaseDialog(
            purchase = pur,
            purchaseRepository = container.purchaseRepository,
            onDismiss = { showPurchasePayDialog = false },
            onPaid = {
                showPurchasePayDialog = false
                scope.launch { loadCurrentDocumentFromRoom() }
                container.feedbackDriver.showToast("Payment out recorded")
            }
        )
    }

    if (showDeleteConfirmDialog && document != null) {
        val docName = when (val doc = document) {
            is DocumentModel.InvoiceDoc -> "Invoice ${doc.entity.invoiceNumber}"
            is DocumentModel.QuotationDoc -> "Quotation ${doc.entity.quotationNumber}"
            is DocumentModel.CreditNoteDoc -> "Credit Note ${doc.entity.creditNoteNumber}"
            is DocumentModel.PurchaseDoc -> "Purchase ${doc.entity.purchaseNumber}"
            null -> "Document"
        }
        ChopdaConfirmDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            title = "Delete $docName?",
            message = "This will permanently remove this record from your books. This action cannot be undone.",
            confirmText = "Delete",
            isDanger = true,
            onConfirm = {
                showDeleteConfirmDialog = false
                deleteCurrentDocument(if (document is DocumentModel.PurchaseDoc) "" else "keep_advance")
            }
        )
    }

    if (showPurchaseDeleteBlockedDialog && document is DocumentModel.PurchaseDoc) {
        val pur = (document as DocumentModel.PurchaseDoc).entity
        val dnCount = purchaseDeleteImpact?.debitNotes?.size ?: 0
        ChopdaConfirmDialog(
            onDismissRequest = { showPurchaseDeleteBlockedDialog = false },
            title = "Cannot Delete ${pur.purchaseNumber}",
            message = "This purchase bill has $dnCount linked Debit Note(s). Void or remove the Debit Note(s) first before deleting this purchase.",
            confirmText = "OK",
            isDanger = false,
            onConfirm = { showPurchaseDeleteBlockedDialog = false }
        )
    }

    if (showPurchaseDeleteSettlementDialog && document is DocumentModel.PurchaseDoc) {
        val pur = (document as DocumentModel.PurchaseDoc).entity
        val payCount = purchaseDeleteImpact?.payments?.size ?: 0
        ChopdaModalDialog(
            onDismissRequest = { showPurchaseDeleteSettlementDialog = false },
            title = "Delete Purchase & Linked Payouts?",
            subtitle = pur.purchaseNumber
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "This purchase has $payCount linked supplier payout(s). Choose how to handle them:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )
                Button(
                    onClick = {
                        showPurchaseDeleteSettlementDialog = false
                        deleteCurrentDocument("keep_advance")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue)
                ) {
                    Text("Delete & Keep Payout as Advance", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(
                    onClick = {
                        showPurchaseDeleteSettlementDialog = false
                        deleteCurrentDocument("void_payments")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed)
                ) {
                    Text("Delete Purchase & Linked Payouts", fontWeight = FontWeight.SemiBold)
                }
                TextButton(
                    onClick = { showPurchaseDeleteSettlementDialog = false },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Cancel", color = TextMuted)
                }
            }
        }
    }

    if (showDeleteCreditNoteModal && document is DocumentModel.CreditNoteDoc) {
        val cnDoc = document as DocumentModel.CreditNoteDoc
        DeleteCreditNoteModal(
            creditNote = cnDoc.entity,
            impact = creditNoteImpactForVoid,
            liveDetail = creditNoteLiveDetail,
            initialAction = creditNoteModalInitialAction,
            isAnalyzing = isAnalyzingCreditNoteDelete,
            isSubmitting = isSubmittingCreditNoteDelete,
            errorMessage = creditNoteDeleteError,
            onDismiss = {
                if (!isSubmittingCreditNoteDelete) {
                    showDeleteCreditNoteModal = false
                    creditNoteDeleteError = null
                }
            },
                    onConfirmUnlink = {
                        creditNoteDeleteError = null
                        scope.launch {
                            isSubmittingCreditNoteDelete = true
                            try {
                                val res = withContext(Dispatchers.Default) {
                                    creditNoteRepository.unlinkCreditNote(cnDoc.entity.id)
                                }
                                if (res.isSuccess) {
                                    val refreshed = withContext(Dispatchers.Default) {
                                        creditNoteRepository.getCreditNoteById(cnDoc.entity.id)
                                    }
                                    if (refreshed != null) {
                                        document = DocumentModel.CreditNoteDoc(refreshed)
                                    }
                                    val srvCnId = (refreshed ?: cnDoc.entity).serverCreditNoteId?.takeIf { it > 0L }
                                    if (srvCnId != null) {
                                        creditNoteLiveDetail = withContext(Dispatchers.Default) {
                                            customerRepository?.fetchCreditNoteDetail(srvCnId)?.getOrNull()
                                        }
                                    }
                                    showDeleteCreditNoteModal = false
                                    loadCurrentDocumentFromRoom()
                                    container.feedbackDriver.showToast("✓ Credit Note unlinked & retained as open customer credit")
                                } else {
                                    creditNoteDeleteError = com.digitalchopda.shared.util.humanizeUserError(
                                        res.exceptionOrNull()?.message,
                                        "Could not unlink credit note."
                                    )
                                }
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                creditNoteDeleteError = com.digitalchopda.shared.util.humanizeUserError(
                                    e.message,
                                    "Could not unlink credit note."
                                )
                            } finally {
                                isSubmittingCreditNoteDelete = false
                            }
                        }
                    },
                    onConfirmVoid = { paymentAction ->
                        creditNoteDeleteError = null
                        scope.launch {
                            isSubmittingCreditNoteDelete = true
                            try {
                                withContext(Dispatchers.Default) {
                                    creditNoteRepository.voidCreditNote(cnDoc.entity.id, paymentAction)
                                }
                                showDeleteCreditNoteModal = false
                                container.feedbackDriver.showToast("Credit Note voided & deleted")
                                onNavigateBack()
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                creditNoteDeleteError = com.digitalchopda.shared.util.humanizeUserError(
                                    e.message,
                                    "Could not void credit note."
                                )
                            } finally {
                                isSubmittingCreditNoteDelete = false
                            }
                        }
                    }
        )
    }

    if (showApplyCreditsModal && document is DocumentModel.InvoiceDoc && availableCreditsResp != null) {
        val inv = (document as DocumentModel.InvoiceDoc).entity
        val avail = availableCreditsResp!!
        val allSources = remember(avail) { avail.excessPayments + avail.openCreditNotes }
        val amountMap = remember(avail) { mutableStateMapOf<String, String>() }
        var creditSearchQuery by remember(avail) { mutableStateOf("") }
        val filteredSources = remember(allSources, creditSearchQuery) {
            val q = creditSearchQuery.trim()
            if (q.isBlank()) allSources
            else allSources.filter { src ->
                val label = src.creditNoteNumber ?: src.receiptNumber ?: "${src.sourceType} #${src.id}"
                label.contains(q, ignoreCase = true)
            }
        }
        val totalEnteredSoFar = remember(allSources, amountMap.toMap()) {
            allSources.sumOf { src ->
                amountMap["${src.sourceType}_${src.id}"]?.toDoubleOrNull()?.takeIf { it > 0.0 } ?: 0.0
            }
        }
        ChopdaModalDialog(
            onDismissRequest = { if (!isApplyingCredits) showApplyCreditsModal = false },
            title = "Apply Unused Credits",
            subtitle = "${inv.invoiceNumber} • Due: ${CurrencyFormatter.formatINR(inv.balanceDue)}",
            isBottomSheet = true,
            scrollable = false,
            buttons = {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    com.digitalchopda.shared.core.designsystem.ChopdaModalSecondaryButton(
                        text = "Cancel",
                        onClick = { showApplyCreditsModal = false },
                        enabled = !isApplyingCredits,
                        modifier = Modifier.weight(1f)
                    )
                    com.digitalchopda.shared.core.designsystem.ChopdaModalPrimaryButton(
                        text = if (isApplyingCredits) "Applying..." else "Apply Credits",
                        enabled = !isApplyingCredits,
                        isLoading = isApplyingCredits,
                        modifier = Modifier.weight(1.4f),
                        onClick = {
                            val allocs = allSources.mapNotNull { src ->
                                val amt = amountMap["${src.sourceType}_${src.id}"]?.toDoubleOrNull() ?: 0.0
                                if (amt > 0.009) mapOf("source_type" to src.sourceType, "source_id" to src.id, "amount" to amt) else null
                            }
                            if (allocs.isEmpty()) {
                                applyModalError = "Enter an amount greater than 0 to apply."
                                return@ChopdaModalPrimaryButton
                            }
                            val overSource = allSources.firstOrNull { src ->
                                val amt = amountMap["${src.sourceType}_${src.id}"]?.toDoubleOrNull() ?: 0.0
                                amt > src.availableAmount + 0.01
                            }
                            if (overSource != null) {
                                val srcLabel = overSource.creditNoteNumber ?: overSource.receiptNumber ?: "${overSource.sourceType} #${overSource.id}"
                                applyModalError = "Amount for $srcLabel exceeds available credit (${CurrencyFormatter.formatINR(overSource.availableAmount)})."
                                return@ChopdaModalPrimaryButton
                            }
                            val totalEntered = allocs.sumOf { (it["amount"] as Double) }
                            if (totalEntered > inv.balanceDue + 0.01) {
                                applyModalError = "Total entered exceeds Invoice Balance Due (${CurrencyFormatter.formatINR(inv.balanceDue)})."
                                return@ChopdaModalPrimaryButton
                            }
                            applyModalError = null
                            scope.launch {
                                isApplyingCredits = true
                                try {
                                    val srvOrderId = inv.serverOrderId?.takeIf { it > 0L }
                                        ?: withContext(Dispatchers.Default) { billingRepository.syncInvoiceById(inv.id).getOrNull()?.serverOrderId }
                                    if (srvOrderId == null || srvOrderId <= 0L) {
                                        applyModalError = "Connect online & sync this invoice first to apply credits."
                                        return@launch
                                    }
                                    val res = withContext(Dispatchers.Default) {
                                        customerRepository?.applyCreditsToInvoice(srvOrderId, allocs)
                                            ?: Result.failure(IllegalStateException("Customer repository unavailable"))
                                    }
                                    if (res.isSuccess) {
                                        withContext(Dispatchers.Default) {
                                            billingRepository.refreshInvoiceFromServer(inv.id, srvOrderId)
                                        }
                                        showApplyCreditsModal = false
                                        loadCurrentDocumentFromRoom()
                                        container.feedbackDriver.showToast("Credits applied successfully")
                                    } else {
                                        applyModalError = res.exceptionOrNull()?.message ?: "Failed to apply credits."
                                    }
                                } catch (e: CancellationException) {
                                    throw e
                                } finally {
                                    isApplyingCredits = false
                                }
                            }
                        }
                    )
                }
            }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth().weight(1f, fill = false)) {
                if (!applyModalError.isNullOrBlank()) {
                    Surface(
                        color = DangerRed.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, DangerRed.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = applyModalError!!,
                            color = DangerRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Available: ${CurrencyFormatter.formatINR(avail.totalAvailableCredit)}",
                            color = BrandPrimaryBlue,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = "${allSources.size} source(s) • Entered: ${CurrencyFormatter.formatINR(totalEnteredSoFar)}",
                            color = TextMuted,
                            fontSize = 11.5.sp
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (totalEnteredSoFar > 0.009) {
                            TextButton(onClick = { amountMap.clear() }) {
                                Text("Clear", color = TextMuted, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        TextButton(onClick = {
                            var rem = inv.balanceDue
                            allSources.forEach { src ->
                                val key = "${src.sourceType}_${src.id}"
                                val take = minOf(rem, src.availableAmount).coerceAtLeast(0.0)
                                if (take > 0.009) {
                                    amountMap[key] = com.digitalchopda.shared.platformFormatDecimal(take, 2)
                                } else {
                                    amountMap.remove(key)
                                }
                                rem = (rem - take).coerceAtLeast(0.0)
                            }
                        }) {
                            Text("Auto-Fill", color = BrandPrimaryBlue, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                if (allSources.size > 6) {
                    OutlinedTextField(
                        value = creditSearchQuery,
                        onValueChange = { creditSearchQuery = it },
                        placeholder = { Text("Search CN # or receipt #...", fontSize = 12.5.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
                androidx.compose.foundation.lazy.LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = filteredSources,
                        key = { src -> "${src.sourceType}_${src.id}" },
                        contentType = { "credit_source" }
                    ) { src ->
                        val key = "${src.sourceType}_${src.id}"
                        val label = src.creditNoteNumber ?: src.receiptNumber ?: "${src.sourceType} #${src.id}"
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = label,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Avail: ${CurrencyFormatter.formatINR(src.availableAmount)}",
                                    color = TextMuted,
                                    fontSize = 11.5.sp
                                )
                            }
                            OutlinedTextField(
                                value = amountMap[key] ?: "",
                                onValueChange = { amountMap[key] = it },
                                label = { Text("Apply ₹") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.width(120.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showApplyCnModal && document is DocumentModel.CreditNoteDoc) {
        val cn = (document as DocumentModel.CreditNoteDoc).entity
        val maxRemaining = creditNoteLiveDetail?.remainingCredit ?: cn.totalAmount
        val amountMap = remember(cnUnpaidInvoices) { mutableStateMapOf<Long, String>() }
        ChopdaModalDialog(
            onDismissRequest = { if (!isApplyingCredits) showApplyCnModal = false },
            title = "Apply ${cn.creditNoteNumber} to Invoices",
            subtitle = "Remaining Credit: ${CurrencyFormatter.formatINR(maxRemaining)}",
            isBottomSheet = true,
            scrollable = false,
            buttons = {
                if (cnUnpaidInvoices.isEmpty()) {
                    OutlinedButton(onClick = { showApplyCnModal = false }, modifier = Modifier.fillMaxWidth()) { Text("Close") }
                } else {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        com.digitalchopda.shared.core.designsystem.ChopdaModalSecondaryButton(
                            text = "Cancel",
                            onClick = { showApplyCnModal = false },
                            enabled = !isApplyingCredits,
                            modifier = Modifier.weight(1f)
                        )
                        com.digitalchopda.shared.core.designsystem.ChopdaModalPrimaryButton(
                            text = if (isApplyingCredits) "Applying..." else "Apply Credit",
                            enabled = !isApplyingCredits,
                            isLoading = isApplyingCredits,
                            modifier = Modifier.weight(1.4f),
                            onClick = {
                                val allocs = cnUnpaidInvoices.mapNotNull { uInv ->
                                    val amt = amountMap[uInv.id]?.toDoubleOrNull() ?: 0.0
                                    if (amt > 0.009) mapOf("order_id" to uInv.id, "amount" to amt) else null
                                }
                                if (allocs.isEmpty()) {
                                    applyModalError = "Enter an amount greater than 0 to apply."
                                    return@ChopdaModalPrimaryButton
                                }
                                val overInvoice = cnUnpaidInvoices.firstOrNull { uInv ->
                                    val amt = amountMap[uInv.id]?.toDoubleOrNull() ?: 0.0
                                    amt > uInv.balanceDue + 0.01
                                }
                                if (overInvoice != null) {
                                    val invLabel = overInvoice.invoiceNumber ?: overInvoice.orderNumber ?: "INV-${overInvoice.id}"
                                    applyModalError = "Amount for $invLabel exceeds its balance due (${CurrencyFormatter.formatINR(overInvoice.balanceDue)})."
                                    return@ChopdaModalPrimaryButton
                                }
                                val totalEntered = allocs.sumOf { (it["amount"] as Double) }
                                if (totalEntered > maxRemaining + 0.01) {
                                    applyModalError = "Total entered exceeds remaining credit (${CurrencyFormatter.formatINR(maxRemaining)})."
                                    return@ChopdaModalPrimaryButton
                                }
                                applyModalError = null
                                scope.launch {
                                    isApplyingCredits = true
                                    try {
                                        val srvCnId = cn.serverCreditNoteId?.takeIf { it > 0L }
                                            ?: withContext(Dispatchers.Default) { creditNoteRepository.syncCreditNoteById(cn.id).getOrNull()?.serverCreditNoteId }
                                        if (srvCnId == null || srvCnId <= 0L) {
                                            applyModalError = "Connect online & sync this credit note first."
                                            return@launch
                                        }
                                        val res = withContext(Dispatchers.Default) {
                                            customerRepository?.applyCreditNoteToInvoices(srvCnId, allocs)
                                                ?: Result.failure(IllegalStateException("Customer repository unavailable"))
                                        }
                                        if (res.isSuccess) {
                                            showApplyCnModal = false
                                            loadCurrentDocumentFromRoom()
                                            container.feedbackDriver.showToast("Credit applied to invoice(s)")
                                        } else {
                                            applyModalError = res.exceptionOrNull()?.message ?: "Failed to apply credit."
                                        }
                                    } catch (e: CancellationException) {
                                        throw e
                                    } finally {
                                        isApplyingCredits = false
                                    }
                                }
                            }
                        )
                    }
                }
            }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth().weight(1f, fill = false)) {
                if (!applyModalError.isNullOrBlank()) {
                    Surface(
                        color = DangerRed.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, DangerRed.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = applyModalError!!,
                            color = DangerRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
                if (cnUnpaidInvoices.isEmpty()) {
                    Text("No unpaid invoices found for ${cn.customerName}.", color = TextMuted, fontSize = 13.sp)
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${cnUnpaidInvoices.size} unpaid invoice(s)", color = TextMuted, fontSize = 12.sp)
                        TextButton(onClick = {
                            var rem = maxRemaining
                            cnUnpaidInvoices.forEach { uInv ->
                                val take = minOf(rem, uInv.balanceDue).coerceAtLeast(0.0)
                                amountMap[uInv.id] = if (take > 0.009) com.digitalchopda.shared.platformFormatDecimal(take, 2) else ""
                                rem = (rem - take).coerceAtLeast(0.0)
                            }
                        }) {
                            Text("Auto-Fill", color = BrandPrimaryBlue, fontWeight = FontWeight.Bold)
                        }
                    }
                    androidx.compose.foundation.lazy.LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .heightIn(max = 320.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            items = cnUnpaidInvoices,
                            key = { uInv -> uInv.id },
                            contentType = { "unpaid_inv" }
                        ) { uInv ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = uInv.invoiceNumber ?: uInv.orderNumber ?: "INV-${uInv.id}",
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text("Due: ${CurrencyFormatter.formatINR(uInv.balanceDue)}", color = BentoRoseInk, fontSize = 11.5.sp)
                                }
                                OutlinedTextField(
                                    value = amountMap[uInv.id] ?: "",
                                    onValueChange = { amountMap[uInv.id] = it },
                                    label = { Text("Apply ₹") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier.width(120.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showConvertConfirmDialog && document is DocumentModel.QuotationDoc) {
        val q = (document as DocumentModel.QuotationDoc).entity
        var convInvNum by remember(q.id) { mutableStateOf("") }
        var convPayStatus by remember(q.id) { mutableStateOf("pending") }
        var convPayMethod by remember(q.id) { mutableStateOf("cash") }
        var convNotes by remember(q.id) { mutableStateOf("") }
        ChopdaModalDialog(
            onDismissRequest = { showConvertConfirmDialog = false },
            title = "Convert to Tax Invoice",
            subtitle = "${q.quotationNumber} • ${q.customerName} (${CurrencyFormatter.formatINR(q.grandTotal)})",
            buttons = {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    com.digitalchopda.shared.core.designsystem.ChopdaModalSecondaryButton(
                        text = "Cancel",
                        onClick = { showConvertConfirmDialog = false },
                        modifier = Modifier.weight(1f)
                    )
                    com.digitalchopda.shared.core.designsystem.ChopdaModalPrimaryButton(
                        text = "Convert to Bill",
                        onClick = {
                            showConvertConfirmDialog = false
                            val overrides = com.digitalchopda.shared.network.ApiConvertQuotationRequest(
                                paymentStatus = convPayStatus,
                                paymentMethod = if (convPayStatus == "paid") convPayMethod else null,
                                invoiceNumber = convInvNum.trim().ifBlank { null },
                                notes = convNotes.trim().ifBlank { null }
                            )
                            convertQuotationToInvoice(overrides)
                        },
                        modifier = Modifier.weight(1.4f)
                    )
                }
            }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = convInvNum,
                    onValueChange = { convInvNum = it },
                    label = { Text("Invoice # Override (Auto if blank)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf("pending" to "Unpaid / Credit", "paid" to "Paid Immediately").forEach { (k, lbl) ->
                        val sel = convPayStatus == k
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (sel) BrandAccentSoft else ChopdaSurfaceVariant)
                                .border(1.dp, if (sel) BrandPrimaryBlue else ChopdaBorder, RoundedCornerShape(8.dp))
                                .clickable { convPayStatus = k }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(lbl, color = if (sel) BrandPrimaryBlue else TextMuted, fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                        }
                    }
                }
                if (convPayStatus == "paid") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf("cash" to "Cash", "upi" to "UPI", "bank_transfer" to "Bank").forEach { (m, lbl) ->
                            val sel = convPayMethod == m
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (sel) BentoEmeraldTint else ChopdaSurfaceVariant)
                                    .border(1.dp, if (sel) EmeraldJama else ChopdaBorder, RoundedCornerShape(8.dp))
                                    .clickable { convPayMethod = m }
                                    .padding(vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(lbl, color = if (sel) EmeraldJama else TextMuted, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = convNotes,
                    onValueChange = { convNotes = it },
                    label = { Text("Invoice Notes (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (showEditImpactWarning) {
        val pCount = orderImpact?.payments?.size ?: 0
        val cnCount = orderImpact?.creditNotes?.size ?: 0
        ChopdaConfirmDialog(
            onDismissRequest = { showEditImpactWarning = false },
            title = "Invoice Has Linked Settlements",
            message = "This bill has $pCount payment(s) and $cnCount credit note(s). Editing line totals will recalculate party balance & may be blocked if total drops below settled amounts. Continue to Edit?",
            confirmText = "Edit Anyway",
            isDanger = false,
            onConfirm = {
                showEditImpactWarning = false
                onNavigateToEdit(docType, docId)
            }
        )
    }

    if (showRevisionHistoryDialog && document is DocumentModel.InvoiceDoc) {
        val inv = (document as DocumentModel.InvoiceDoc).entity
        InvoiceRevisionHistoryDialog(
            invoiceId = inv.id,
            invoiceNumber = inv.invoiceNumber,
            billingRepository = billingRepository,
            onDismiss = { showRevisionHistoryDialog = false }
        )
    }

    if (showActivityHistorySheet) {
        ChopdaModalDialog(
            onDismissRequest = { showActivityHistorySheet = false },
            title = "Activity History",
            subtitle = "Audit trail of creates, edits & status updates",
            icon = Icons.Default.History,
            iconTint = BrandPrimaryBlue,
            isBottomSheet = true
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (isLoadingActivityHistory) {
                    Text("Loading activity log...", color = TextMuted, fontSize = 13.sp)
                } else if (activityHistoryItems.isEmpty()) {
                    Text("No activity logs found for this document.", color = TextMuted, fontSize = 13.sp)
                } else {
                    activityHistoryItems.take(30).forEach { obj ->
                        val action = (obj["operation_type"] ?: obj["action"])?.let { (it as? kotlinx.serialization.json.JsonPrimitive)?.content } ?: "ACTIVITY"
                        val desc = (obj["description"] ?: obj["summary"] ?: obj["message"])?.let { (it as? kotlinx.serialization.json.JsonPrimitive)?.content } ?: ""
                        val actor = (obj["operator_name"] ?: obj["user_name"] ?: obj["actor_name"])?.let { (it as? kotlinx.serialization.json.JsonPrimitive)?.content } ?: "User"
                        val ts = (obj["created_at"] as? kotlinx.serialization.json.JsonPrimitive)?.content?.take(16)?.replace("T", " ") ?: ""
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = ChopdaSurfaceVariant,
                            border = BorderStroke(1.dp, ChopdaBorder)
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = action.uppercase(),
                                        color = BrandPrimaryBlue,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.5.sp
                                    )
                                    Text(
                                        text = ts,
                                        color = TextSubtle,
                                        fontSize = 10.sp
                                    )
                                }
                                if (desc.isNotBlank()) {
                                    Text(desc, color = TextPrimary, fontSize = 12.sp)
                                }
                                Text("By $actor", color = TextMuted, fontSize = 10.5.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    // Strict Zoho-style Deletion Interlock Modal (Blocked when Payments or Credit Notes exist)
    if (showBlockedDeleteModal && document is DocumentModel.InvoiceDoc) {
        val inv = (document as DocumentModel.InvoiceDoc).entity
        val pCount = orderImpact?.payments?.size ?: 0
        val cnCount = orderImpact?.creditNotes?.size ?: 0
        ChopdaModalDialog(
            onDismissRequest = { showBlockedDeleteModal = false },
            title = "Cannot Delete Invoice",
            subtitle = inv.invoiceNumber,
            icon = Icons.Default.Warning,
            iconTint = WarningAmber,
            buttons = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { showBlockedDeleteModal = false },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Cancel", color = TextPrimary)
                    }
                    Button(
                        onClick = {
                            showBlockedDeleteModal = false
                            linkedTabIndex = if (pCount > 0) 0 else 1
                            scope.launch {
                                detailScrollState.animateScrollTo(paymentsCardY)
                            }
                        },
                        modifier = Modifier.weight(1.4f),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue)
                    ) {
                        Text("View Payments & Credits", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        ) {
            Text(
                text = "Payments or Credit Notes have been applied to this Invoice. You must unlink or delete all associated payments and credit notes before deleting this invoice.",
                style = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = ChopdaCanvas,
                border = BorderStroke(1.dp, ChopdaBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Text(
                        text = "Payments: $pCount",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, color = EmeraldJama)
                    )
                    Text(
                        text = "Credit Notes: $cnCount",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, color = WarningAmber)
                    )
                }
            }
        }
    }

    // Unified Dashboard-Parity Payment Delete / Unlink Modal (settle_ledger vs void)
    if (paymentForDeleteModal != null) {
        val targetPay = paymentForDeleteModal!!
        val inv = (document as? DocumentModel.InvoiceDoc)?.entity
        DeletePaymentModal(
            receiptNumber = targetPay.receiptNumber ?: "REC-${kotlin.math.abs(targetPay.paymentId)}",
            amount = targetPay.totalPaymentAmount ?: targetPay.totalSettledAmount,
            paymentMode = targetPay.paymentMode,
            paidAt = targetPay.paidAt,
            partyName = inv?.customerName,
            orderId = inv?.serverOrderId ?: inv?.id,
            orderNumber = inv?.invoiceNumber,
            scopedAllocAmount = targetPay.totalSettledAmount,
            isAnalyzing = isAnalyzingPaymentDelete,
            impact = paymentImpactResponse,
            isSubmitting = isSubmittingPaymentDelete,
            errorMessage = paymentDeleteError,
            onDismiss = {
                if (!isSubmittingPaymentDelete) {
                    paymentForDeleteModal = null
                    paymentDeleteError = null
                }
            },
            onConfirm = { keepInLedger, reason ->
                paymentDeleteError = null
                scope.launch {
                    isSubmittingPaymentDelete = true
                    try {
                        val res = withContext(Dispatchers.Default) {
                            billingRepository.voidOrUnlinkPaymentByTarget(
                                localPaymentId = if (targetPay.paymentId < 0L) -targetPay.paymentId else null,
                                serverPaymentId = if (targetPay.paymentId > 0L) targetPay.paymentId else null,
                                keepInLedger = keepInLedger,
                                reason = reason,
                                orderId = if (keepInLedger) inv?.serverOrderId else null,
                                companyIdHint = activeCompany.id
                            )
                        }
                        if (res.isSuccess) {
                            paymentForDeleteModal = null
                            container.feedbackDriver.showToast(
                                if (keepInLedger) "Payment unlinked & retained as customer advance"
                                else "Payment receipt voided & reversed"
                            )
                            loadCurrentDocumentFromRoom()
                        } else {
                            paymentDeleteError = com.digitalchopda.shared.util.humanizeUserError(
                                res.exceptionOrNull()?.message,
                                if (keepInLedger) "Could not unlink payment." else "Could not void payment."
                            )
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } finally {
                        isSubmittingPaymentDelete = false
                    }
                }
            }
        )
    }

    if (lockedProFeatureTitle != null) {
        com.digitalchopda.shared.core.designsystem.PlanFeatureLockedDialog(
            onDismissRequest = { lockedProFeatureTitle = null },
            featureName = lockedProFeatureTitle!!,
            requiredPlan = "GROWTH PRO",
            description = lockedProFeatureDesc,
            onUpgradeClick = {
                lockedProFeatureTitle = null
                showSubscriptionDialog = true
            }
        )
    }

    if (showEwayBillModal && document is DocumentModel.InvoiceDoc) {
        val inv = (document as DocumentModel.InvoiceDoc).entity
        EwayBillActionModal(
            invoice = inv,
            billingRepository = billingRepository,
            onPlanUpgradeRequired = {
                showEwayBillModal = false
                showSubscriptionDialog = true
            },
            onDismiss = { showEwayBillModal = false }
        )
    }
}

@Composable
private fun EwayBillActionModal(
    invoice: InvoiceEntity,
    billingRepository: BillingRepository,
    onPlanUpgradeRequired: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val container = LocalChopdaContainer.current
    val strings = LocalAppStrings.current
    val scope = rememberCoroutineScope()
    var vehicleNo by remember { mutableStateOf("") }
    var distanceKm by remember { mutableStateOf("50") }
    var transporterName by remember { mutableStateOf("") }
    var transMode by remember { mutableStateOf("1") }
    var generatedEwbNo by remember { mutableStateOf(invoice.ewayBillNo) }
    var isBusy by remember { mutableStateOf(false) }

    ChopdaModalDialog(
        onDismissRequest = { if (!isBusy) onDismiss() },
        title = "E-Way Bill • ${invoice.invoiceNumber}",
        subtitle = "Generate 1-Click EWB, update Part-B vehicle, or download slip",
        icon = Icons.Default.LocalShipping,
        iconTint = BrandPrimaryBlue,
        isBottomSheet = true,
        buttons = {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onDismiss,
                    enabled = !isBusy,
                    modifier = Modifier.weight(1f).height(46.dp),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("Close", fontWeight = FontWeight.Bold) }
                Button(
                    onClick = {
                        scope.launch {
                            isBusy = true
                            try {
                                val res = billingRepository.generateEwayBill(
                                    invoice.id,
                                    com.digitalchopda.shared.network.ApiEwayBillGenerateRequest(
                                        vehicleNo = vehicleNo.trim(),
                                        transporterName = transporterName.trim(),
                                        distanceKm = distanceKm.toIntOrNull() ?: 50,
                                        transMode = transMode
                                    )
                                )
                                res.fold(
                                    onSuccess = { body ->
                                        generatedEwbNo = body.ewayBillNo
                                    },
                                    onFailure = { err ->
                                        val rawMsg = err.message
                                        val msg = com.digitalchopda.shared.util.humanizeUserError(rawMsg, "Could not generate E-Way Bill.")
                                        container.feedbackDriver.showToast(msg, isError = true)
                                        if (rawMsg?.contains("Starter", ignoreCase = true) == true ||
                                            rawMsg?.contains("Growth Pro", ignoreCase = true) == true ||
                                            rawMsg?.contains("upgrade", ignoreCase = true) == true ||
                                            rawMsg?.contains("expired", ignoreCase = true) == true
                                        ) {
                                            onPlanUpgradeRequired()
                                        }
                                    }
                                )
                            } catch (e: CancellationException) {
                                throw e
                            } finally {
                                isBusy = false
                            }
                        }
                    },
                    enabled = !isBusy,
                    modifier = Modifier.weight(1.4f).height(46.dp),
                    shape = RoundedCornerShape(12.dp)
                ) { Text(if (isBusy) "Working..." else "Generate EWB", fontWeight = FontWeight.Bold) }
            }
        }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (!generatedEwbNo.isNullOrBlank()) {
                Surface(shape = RoundedCornerShape(10.dp), color = BentoEmeraldTint, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "✓ Active E-Way Bill: $generatedEwbNo",
                        color = BentoEmeraldInk,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
            androidx.compose.material3.OutlinedTextField(
                value = vehicleNo,
                onValueChange = { vehicleNo = it.uppercase() },
                label = { Text("Vehicle No (e.g. GJ01AB1234)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            androidx.compose.material3.OutlinedTextField(
                value = distanceKm,
                onValueChange = { distanceKm = it.filter { ch -> ch.isDigit() } },
                label = { Text("Approx Distance (km)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            androidx.compose.material3.OutlinedTextField(
                value = transporterName,
                onValueChange = { transporterName = it },
                label = { Text("Transporter Name (Optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                listOf("1" to "Road", "2" to "Rail", "3" to "Air", "4" to "Ship").forEach { (code, label) ->
                    val sel = transMode == code
                    androidx.compose.material3.Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (sel) BrandPrimaryBlue else ChopdaSurfaceVariant,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { transMode = code }
                    ) {
                        Text(
                            text = label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (sel) Color.White else TextPrimary,
                            modifier = Modifier.padding(vertical = 7.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        if (vehicleNo.isBlank()) {
                            container.feedbackDriver.showToast("Enter Vehicle No first")
                            return@OutlinedButton
                        }
                        scope.launch {
                            isBusy = true
                            try {
                                val res = billingRepository.updateEwayVehicle(invoice.id, vehicleNo)
                                container.feedbackDriver.showToast(
                                    if (res.isSuccess) "✓ Part-B Vehicle Updated"
                                    else com.digitalchopda.shared.util.humanizeUserError(res.exceptionOrNull()?.message, "Could not update vehicle."),
                                    isError = res.isFailure
                                )
                            } catch (e: CancellationException) {
                                throw e
                            } finally {
                                isBusy = false
                            }
                        }
                    },
                    enabled = !isBusy,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                ) { Text("Update Part-B", fontSize = 11.sp, fontWeight = FontWeight.Bold) }

                OutlinedButton(
                    onClick = {
                        scope.launch {
                            isBusy = true
                            try {
                                val res = billingRepository.downloadEwaySlipPdf(invoice.id)
                                res.fold(
                                    onSuccess = { pdfPath ->
                                        container.shareLauncher.shareFile(
                                            filePath = pdfPath,
                                            mimeType = "application/pdf",
                                            title = "E-Way Slip ${invoice.invoiceNumber}"
                                        )
                                    },
                                    onFailure = { err ->
                                        container.feedbackDriver.showToast(
                                            com.digitalchopda.shared.util.humanizeUserError(err.message, "Slip unavailable."),
                                            isError = true
                                        )
                                    }
                                )
                            } catch (e: CancellationException) {
                                throw e
                            } finally {
                                isBusy = false
                            }
                        }
                    },
                    enabled = !isBusy,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                ) { Text("EWB Slip PDF", fontSize = 11.sp, fontWeight = FontWeight.Bold) }

                OutlinedButton(
                    onClick = {
                        scope.launch {
                            isBusy = true
                            try {
                                val res = billingRepository.cancelEwayBill(invoice.id)
                                if (res.isSuccess) generatedEwbNo = null
                                container.feedbackDriver.showToast(
                                    if (res.isSuccess) "E-Way Bill Cancelled"
                                    else com.digitalchopda.shared.util.humanizeUserError(res.exceptionOrNull()?.message, "Could not cancel E-Way Bill."),
                                    isError = res.isFailure
                                )
                            } catch (e: CancellationException) {
                                throw e
                            } finally {
                                isBusy = false
                            }
                        }
                    },
                    enabled = !isBusy,
                    modifier = Modifier.weight(0.9f),
                    shape = RoundedCornerShape(10.dp)
                ) { Text("Cancel EWB", color = DangerRed, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            }
        }
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
