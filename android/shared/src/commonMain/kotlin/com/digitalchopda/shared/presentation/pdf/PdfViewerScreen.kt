package com.digitalchopda.shared.presentation.pdf

import com.digitalchopda.shared.LocalChopdaContainer
import com.digitalchopda.shared.PlatformPdfDocumentView
import com.digitalchopda.shared.platformUrlDecode
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import com.digitalchopda.shared.data.repository.BillingRepository
import com.digitalchopda.shared.data.repository.QuotationRepository
import com.digitalchopda.shared.data.repository.toDomain
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalchopda.shared.core.designsystem.BorderStrokeDark
import com.digitalchopda.shared.core.designsystem.BrandAccentSoft
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueDeep
import com.digitalchopda.shared.core.designsystem.ChopdaDocumentProgressOverlay
import com.digitalchopda.shared.core.designsystem.ChopdaModalDialog
import com.digitalchopda.shared.core.designsystem.ChopdaPrimaryButton
import com.digitalchopda.shared.core.designsystem.DarkNavy
import com.digitalchopda.shared.core.designsystem.DeepObsidianCanvas
import com.digitalchopda.shared.core.designsystem.ElevatedSlate
import com.digitalchopda.shared.core.designsystem.EmeraldJama
import com.digitalchopda.shared.core.designsystem.EmeraldJamaBg
import com.digitalchopda.shared.core.designsystem.MidnightCardSurface
import com.digitalchopda.shared.core.designsystem.RubyUdhar
import com.digitalchopda.shared.core.designsystem.RubyUdharBg
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextSubtle
import com.digitalchopda.shared.core.designsystem.TextWhite
import com.digitalchopda.shared.core.designsystem.bouncyClick
import com.digitalchopda.shared.network.ChopdaApiService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * WhatsApp Dispatch Button State
 */
private enum class WhatsAppSendState {
    IDLE,
    SENDING,
    SENT,
    ERROR
}

/**
 * ⚡ Native In-App PDF Viewer & Dual-Channel Sharing Dock
 *
 * Implements:
 * 1. Native zero-dependency multi-page rendering using Android's `PdfRenderer`
 * 2. Pinch-to-zoom & double-tap zoom with strict memory reclamation on disposal
 * 3. Page count indicator chip (`Page X of Y`)
 * 4. Dual-Action Sharing Dock:
 *    - Option 1 (Primary Blue): Direct dispatch via Company Headless WhatsApp Web API
 *    - Option 2 (Secondary Outlined): Native multi-app system chooser via FileProvider
 * 5. Smart Fallback Sheet when Headless WhatsApp session is offline/disconnected
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfViewerScreen(
    filePath: String,
    invoiceId: Long,
    customerName: String,
    customerPhone: String,
    invoiceNumber: String,
    docType: String = "invoice",
    serverOrderId: Long? = null,
    reportId: String = "",
    fromDate: String = "",
    toDate: String = "",
    companyId: Long = 1L,
    apiService: ChopdaApiService? = null,
    billingRepository: BillingRepository? = null,
    quotationRepository: QuotationRepository? = null,
    onNavigateBack: () -> Unit
) {
    val container = LocalChopdaContainer.current
    val resolvedApiService = apiService ?: container.apiService
    val resolvedBillingRepo = billingRepository ?: container.billingRepository
    val resolvedQuotationRepo = quotationRepository ?: container.quotationRepository
    val scope = rememberCoroutineScope()

    var currentServerOrderId by remember(serverOrderId) {
        mutableStateOf(if (serverOrderId != null && serverOrderId > 0L) serverOrderId else null)
    }
    var hasAuthoritativeBackendPdf by remember(filePath) {
        mutableStateOf(serverOrderId != null && serverOrderId > 0L)
    }
    val resolvedDocType = remember(docType, invoiceNumber) {
        if (docType.isNotBlank() && !docType.equals("invoice", ignoreCase = true)) docType
        else if (invoiceNumber.startsWith("PUR", ignoreCase = true)) "purchase"
        else if (invoiceNumber.startsWith("PO", ignoreCase = true)) "purchase_order"
        else if (invoiceNumber.startsWith("DN", ignoreCase = true) || invoiceNumber.startsWith("PR-", ignoreCase = true)) "debit_note"
        else if (invoiceNumber.startsWith("CN", ignoreCase = true)) "credit_note"
        else if (invoiceNumber.startsWith("QT", ignoreCase = true) || invoiceNumber.startsWith("EST", ignoreCase = true)) "quotation"
        else docType.ifBlank { "invoice" }
    }

    val cleanCustomerName = remember(customerName) {
        platformUrlDecode(customerName).replace("+", " ")
    }
    var resolvedCustomerPhone by remember(customerPhone) {
        mutableStateOf(
            runCatching { platformUrlDecode(customerPhone) }.getOrDefault(customerPhone).trim()
        )
    }
    var resolvedAmount by remember { mutableStateOf(0.0) }
    var resolvedFirmName by remember { mutableStateOf("") }

    LaunchedEffect(invoiceId, invoiceNumber, resolvedDocType, companyId) {
        withContext(Dispatchers.Default) {
            try {
                val company = runCatching { container.companyRepository.getActiveCompany() }.getOrNull()
                if (company != null && company.firmName.isNotBlank()) {
                    resolvedFirmName = company.firmName
                }
                if (resolvedDocType.equals("purchase", ignoreCase = true)) {
                    val pur = if (invoiceId > 0) container.purchaseRepository.getPurchaseById(invoiceId) else null
                    if (pur != null) {
                        if ((currentServerOrderId == null || currentServerOrderId!! <= 0L) && (pur.serverPurchaseId ?: 0L) > 0L) {
                            currentServerOrderId = pur.serverPurchaseId
                        }
                        if (resolvedAmount <= 0.0) resolvedAmount = pur.grandTotal
                        if (resolvedCustomerPhone.isBlank() && pur.supplierId > 0L) {
                            val sup = container.customerRepository.getCustomerById(pur.supplierId)
                                ?: container.customerRepository.getSupplierById(pur.supplierId)?.let {
                                    container.customerRepository.resolveCustomer(companyId, it.name, it.phone)
                                }
                            sup?.phone?.takeIf { it.isNotBlank() }?.let { resolvedCustomerPhone = it }
                        }
                    }
                } else if (resolvedDocType.equals("purchase_order", ignoreCase = true)) {
                    if ((currentServerOrderId == null || currentServerOrderId!! <= 0L) && invoiceId > 0L) {
                        currentServerOrderId = invoiceId
                    }
                } else if (resolvedDocType.equals("debit_note", ignoreCase = true)) {
                    if ((currentServerOrderId == null || currentServerOrderId!! <= 0L) && invoiceId > 0L) {
                        currentServerOrderId = invoiceId
                    }
                } else if (resolvedDocType.equals("credit_note", ignoreCase = true)) {
                    val cn = if (invoiceId > 0) container.creditNoteRepository.getCreditNoteById(invoiceId) else null
                    if (cn != null) {
                        if ((currentServerOrderId == null || currentServerOrderId!! <= 0L) && (cn.serverCreditNoteId ?: 0L) > 0L) {
                            currentServerOrderId = cn.serverCreditNoteId
                        }
                        if (resolvedAmount <= 0.0) resolvedAmount = cn.totalAmount
                        if (resolvedCustomerPhone.isBlank()) {
                            resolvedCustomerPhone = cn.customerPhone.takeIf { it.isNotBlank() }
                                ?: container.customerRepository.resolveCustomer(companyId, cn.customerName, "")?.phone.orEmpty()
                        }
                    }
                } else if (resolvedDocType.equals("quotation", ignoreCase = true)) {
                    val q = (if (invoiceId > 0) resolvedQuotationRepo.getQuotationById(invoiceId) else null)
                        ?: resolvedQuotationRepo.getQuotationByNumber(companyId, invoiceNumber)
                    if (q != null) {
                        if (resolvedAmount <= 0.0) resolvedAmount = q.grandTotal
                        if (resolvedCustomerPhone.isBlank()) {
                            resolvedCustomerPhone = q.customerPhone.takeIf { it.isNotBlank() }
                                ?: container.customerRepository.resolveCustomer(companyId, q.customerName, "")?.phone.orEmpty()
                        }
                        if (currentServerOrderId == null || currentServerOrderId!! <= 0L) {
                            if (q.serverQuotationId != null && q.serverQuotationId > 0) {
                                currentServerOrderId = q.serverQuotationId
                            } else {
                                val syncRes = resolvedQuotationRepo.syncQuotationById(q.id)
                                syncRes.getOrNull()?.serverQuotationId?.let { sId ->
                                    currentServerOrderId = sId
                                }
                            }
                        }
                    }
                } else if (resolvedDocType.equals("payment", ignoreCase = true) || resolvedDocType.equals("receipt", ignoreCase = true)) {
                    val pay = if (invoiceId < 0L) resolvedBillingRepo.getPaymentById(-invoiceId)
                        else resolvedBillingRepo.resolvePayment(invoiceId, preferServerId = true)
                    if (pay != null) {
                        if ((currentServerOrderId == null || currentServerOrderId!! <= 0L) && (pay.serverPaymentId ?: 0L) > 0L) {
                            currentServerOrderId = pay.serverPaymentId
                        }
                        if (resolvedAmount <= 0.0) resolvedAmount = pay.amount
                        if (resolvedCustomerPhone.isBlank() && pay.customerPhone.isNotBlank()) {
                            resolvedCustomerPhone = pay.customerPhone
                        }
                    } else if ((currentServerOrderId == null || currentServerOrderId!! <= 0L) && invoiceId > 0L) {
                        currentServerOrderId = invoiceId
                    }
                } else if (
                    !resolvedDocType.equals("report", ignoreCase = true) &&
                    !resolvedDocType.equals("statement", ignoreCase = true) &&
                    !resolvedDocType.equals("catalog", ignoreCase = true) &&
                    !resolvedDocType.equals("delivery_challan", ignoreCase = true) &&
                    !resolvedDocType.equals("challan", ignoreCase = true) &&
                    !resolvedDocType.equals("eway_bill", ignoreCase = true) &&
                    !resolvedDocType.equals("shipping_label", ignoreCase = true)
                ) {
                    val inv = (if (invoiceId > 0) resolvedBillingRepo.getInvoiceById(invoiceId) else null)
                        ?: resolvedBillingRepo.getInvoiceByNumber(companyId, invoiceNumber)
                    if (inv != null) {
                        if (resolvedAmount <= 0.0) resolvedAmount = inv.grandTotal
                        if (resolvedCustomerPhone.isBlank()) {
                            resolvedCustomerPhone = inv.customerPhone.takeIf { it.isNotBlank() }
                                ?: container.customerRepository.resolveCustomer(companyId, inv.customerName, "")?.phone.orEmpty()
                        }
                        if (currentServerOrderId == null || currentServerOrderId!! <= 0L) {
                            if (inv.serverOrderId != null && inv.serverOrderId > 0) {
                                currentServerOrderId = inv.serverOrderId
                            } else {
                                val syncRes = resolvedBillingRepo.syncInvoiceById(inv.id)
                                syncRes.getOrNull()?.serverOrderId?.let { sId ->
                                    currentServerOrderId = sId
                                }
                            }
                        }
                    }
                }
                if (resolvedCustomerPhone.isBlank() && cleanCustomerName.isNotBlank() && !cleanCustomerName.equals("Walk-in Customer", ignoreCase = true)) {
                    container.customerRepository.resolveCustomer(companyId, cleanCustomerName, "")
                        ?.phone?.takeIf { it.isNotBlank() }?.let { resolvedCustomerPhone = it }
                }
            } catch (_: Exception) {}
        }
    }

    var activeFilePath by remember(filePath) { mutableStateOf(filePath) }
    var selectedTemplate by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    LaunchedEffect(currentServerOrderId, selectedTemplate) {
        val srvId = currentServerOrderId?.takeIf { it > 0L } ?: return@LaunchedEffect
        val tpl = selectedTemplate ?: return@LaunchedEffect
        if (hasAuthoritativeBackendPdf || resolvedDocType.lowercase() in setOf("report", "statement", "catalog", "payment", "receipt", "eway_bill", "shipping_label")) return@LaunchedEffect
        val cleanNum = com.digitalchopda.shared.core.document.PdfCacheUtils.sanitizeFilename(
            invoiceNumber.ifBlank { invoiceId.toString() }
        )
        val remotePath = withContext(Dispatchers.Default) {
            runCatching {
                when {
                    resolvedDocType.equals("purchase", ignoreCase = true) ->
                        container.purchaseRepository.downloadPurchasePdf(
                            serverOrLocalId = srvId,
                            filename = "Purchase_${cleanNum}.pdf"
                        )
                    resolvedDocType.equals("purchase_order", ignoreCase = true) ->
                        container.purchaseRepository.downloadPurchaseOrderPdf(
                            serverOrderId = srvId,
                            filename = "PO_${cleanNum}.pdf"
                        )
                    resolvedDocType.equals("debit_note", ignoreCase = true) ->
                        container.purchaseRepository.downloadDebitNotePdf(
                            serverDebitNoteId = srvId,
                            filename = "DebitNote_${cleanNum}.pdf"
                        )
                    resolvedDocType.equals("quotation", ignoreCase = true) ->
                        resolvedBillingRepo.downloadBackendQuotationPdf(
                            quotationId = srvId,
                            filename = "Quotation_${cleanNum}_${tpl}.pdf",
                            template = tpl
                        )
                    resolvedDocType.equals("credit_note", ignoreCase = true) ->
                        container.creditNoteRepository.downloadBackendCreditNotePdf(
                            creditNoteId = srvId,
                            filename = "CreditNote_${cleanNum}_${tpl}.pdf",
                            template = tpl
                        )
                    else ->
                        resolvedBillingRepo.downloadBackendInvoicePdf(
                            backendOrderId = srvId,
                            filename = "Invoice_${cleanNum}_${tpl}.pdf",
                            template = tpl
                        )
                }
            }.getOrNull()
        }
        if (!remotePath.isNullOrBlank()) {
            activeFilePath = remotePath
            hasAuthoritativeBackendPdf = true
        }
    }

    val reportEntry = remember(reportId) {
        com.digitalchopda.shared.presentation.gst.MASTER_REPORT_CATALOG.firstOrNull { it.id == reportId }
    }
    val sessionConfig = remember(reportId, fromDate, toDate, customerName) {
        com.digitalchopda.shared.presentation.gst.ReportFilterSessionStore.get(reportId)
            ?: com.digitalchopda.shared.presentation.gst.ActiveReportFilterConfig(
                fromDate = fromDate,
                toDate = toDate,
                periodLabel = platformUrlDecode(customerName).replace("+", " ")
            )
    }
    val activeReportSubtitle = remember(customerName, sessionConfig) {
        platformUrlDecode(customerName).replace("+", " ").ifBlank { sessionConfig.periodLabel }
    }
    var showReportExportOptions by remember { mutableStateOf(false) }
    var showReportCaShareDialog by remember { mutableStateOf(false) }

    LaunchedEffect(companyId) {
        if (selectedTemplate == null) {
            val activeTpl = withContext(Dispatchers.Default) {
                try {
                    val company = container.companyRepository.getActiveCompany()
                    when {
                        resolvedDocType.equals("quotation", ignoreCase = true) -> company.effectiveQuotationTemplate
                        resolvedDocType.equals("credit_note", ignoreCase = true) -> company.effectiveCreditNoteTemplate
                        else -> company.invoiceTemplate
                    }
                } catch (_: Exception) {
                    null
                }
            }
            selectedTemplate = activeTpl?.takeIf { it.isNotBlank() } ?: "spreadsheet"
        }
    }

    fun switchTemplate(nextTemplate: String) {
        if (selectedTemplate == nextTemplate && !isLoading) return
        selectedTemplate = nextTemplate
        scope.launch {
            isLoading = true
            try {
                val cleanNum = com.digitalchopda.shared.core.document.PdfCacheUtils.sanitizeFilename(
                    invoiceNumber.ifBlank { invoiceId.toString() }
                )
                val targetPath = withContext(Dispatchers.Default) {
                    val remotePath = when {
                        currentServerOrderId != null && currentServerOrderId!! > 0L && resolvedDocType.equals("purchase", ignoreCase = true) ->
                            container.purchaseRepository.downloadPurchasePdf(
                                serverOrLocalId = currentServerOrderId!!,
                                filename = "Purchase_${cleanNum}.pdf"
                            )
                        currentServerOrderId != null && currentServerOrderId!! > 0L && resolvedDocType.equals("purchase_order", ignoreCase = true) ->
                            container.purchaseRepository.downloadPurchaseOrderPdf(
                                serverOrderId = currentServerOrderId!!,
                                filename = "PO_${cleanNum}.pdf"
                            )
                        currentServerOrderId != null && currentServerOrderId!! > 0L && resolvedDocType.equals("debit_note", ignoreCase = true) ->
                            container.purchaseRepository.downloadDebitNotePdf(
                                serverDebitNoteId = currentServerOrderId!!,
                                filename = "DebitNote_${cleanNum}.pdf"
                            )
                        currentServerOrderId != null && currentServerOrderId!! > 0L && resolvedDocType.equals("quotation", ignoreCase = true) ->
                            resolvedBillingRepo.downloadBackendQuotationPdf(
                                quotationId = currentServerOrderId!!,
                                filename = "Quotation_${cleanNum}_${nextTemplate}.pdf",
                                template = nextTemplate
                            )
                        currentServerOrderId != null && currentServerOrderId!! > 0L && resolvedDocType.equals("credit_note", ignoreCase = true) ->
                            container.creditNoteRepository.downloadBackendCreditNotePdf(
                                creditNoteId = currentServerOrderId!!,
                                filename = "CreditNote_${cleanNum}_${nextTemplate}.pdf",
                                template = nextTemplate
                            )
                        currentServerOrderId != null && currentServerOrderId!! > 0L ->
                            resolvedBillingRepo.downloadBackendInvoicePdf(
                                backendOrderId = currentServerOrderId!!,
                                filename = "Invoice_${cleanNum}_${nextTemplate}.pdf",
                                template = nextTemplate
                            )
                        else -> null
                    }
                    if (!remotePath.isNullOrBlank()) {
                        remotePath
                    } else if (invoiceId > 0L) {
                        val company = container.companyRepository.getActiveCompany()
                        when {
                            resolvedDocType.equals("quotation", ignoreCase = true) -> {
                                val q = resolvedQuotationRepo.getQuotationById(invoiceId)
                                if (q != null) {
                                    val items = com.digitalchopda.shared.core.document.DocumentItemParser.parseLineItems(q.itemsJson, q.itemsSummary)
                                    container.pdfStorage.generateOfflineQuotationPdf(company, q, items, template = nextTemplate)
                                } else null
                            }
                            resolvedDocType.equals("credit_note", ignoreCase = true) -> {
                                val cn = container.creditNoteRepository.getCreditNoteById(invoiceId)
                                if (cn != null) {
                                    val items = com.digitalchopda.shared.core.document.DocumentItemParser.parseLineItems(cn.itemsJson, cn.itemsSummary)
                                    container.pdfStorage.generateOfflineCreditNotePdf(company, cn, items, template = nextTemplate)
                                } else null
                            }
                            resolvedDocType.equals("invoice", ignoreCase = true) -> {
                                val inv = resolvedBillingRepo.getInvoiceById(invoiceId)
                                if (inv != null) {
                                    val items = com.digitalchopda.shared.core.document.DocumentItemParser.parseLineItems(inv.itemsJson, inv.itemsSummary)
                                    container.pdfStorage.generateOfflineInvoicePdf(company, inv.toDomain(items), template = nextTemplate)
                                } else null
                            }
                            else -> null
                        }
                    } else null
                }
                if (!targetPath.isNullOrBlank()) {
                    activeFilePath = targetPath
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                container.feedbackDriver.showToast(
                    com.digitalchopda.shared.util.humanizeUserError(e.message, "Could not switch preview format. Please try again."),
                    isError = true
                )
            } finally {
                isLoading = false
            }
        }
    }

    // WhatsApp Dispatch States
    var whatsAppState by remember { mutableStateOf(WhatsAppSendState.IDLE) }
    var whatsAppErrorMessage by remember { mutableStateOf<String?>(null) }
    var showFallbackSheet by remember { mutableStateOf(false) }

    val whatsAppGreen = Color(0xFF25D366)
    var isSmartSendingWhatsApp by remember { mutableStateOf(false) }

    // ─── OPTION 2: SYSTEM MULTI-APP SHARE CHOOSER (WITH DIRECT PARTY WHATSAPP JID + PARITY MESSAGE) ───
    fun shareViaSystemChooser() {
        scope.launch {
            val caption = if (resolvedDocType == "report") {
                "Shared from DigitalChopda: $invoiceNumber"
            } else {
                com.digitalchopda.shared.presentation.billing.SmartWhatsAppDispatcher.resolveShareMessage(
                    container = container,
                    docType = resolvedDocType,
                    localId = invoiceId,
                    serverId = currentServerOrderId,
                    docNumber = invoiceNumber,
                    partyName = cleanCustomerName,
                    amount = resolvedAmount,
                    firmName = resolvedFirmName,
                    companyId = companyId
                )
            }
            container.shareLauncher.shareFile(
                filePath = activeFilePath,
                mimeType = "application/pdf",
                title = "Share Document $invoiceNumber",
                caption = caption,
                recipientPhone = resolvedCustomerPhone,
                preferWhatsApp = false
            )
        }
    }

    // ─── OPTION 1: DISPATCH TO PARTY DIRECTLY VIA LOGGED-IN WHATSAPP ───
    fun sendToWhatsAppParty() {
        container.shareLauncher.shareFile(
            filePath = activeFilePath,
            mimeType = "application/pdf",
            title = "Share Document $invoiceNumber",
            caption = "Hello $customerName,\nPlease find your document $invoiceNumber attached.\nThank you for your business!",
            recipientPhone = customerPhone,
            preferWhatsApp = true
        )
    }

    // ─── OPTION 1B: OPTIONAL DISPATCH VIA COMPANY HEADLESS WHATSAPP ───
    fun sendViaCompanyWhatsApp() {
        if (whatsAppState == WhatsAppSendState.SENDING) return

        scope.launch {
            whatsAppState = WhatsAppSendState.SENDING
            try {
                var targetId = currentServerOrderId
                if (targetId == null || targetId <= 0L) {
                    val syncedTarget = withContext(Dispatchers.Default) {
                        try {
                            if (resolvedDocType.equals("quotation", ignoreCase = true)) {
                                val q = (if (invoiceId > 0) resolvedQuotationRepo.getQuotationById(invoiceId) else null)
                                    ?: resolvedQuotationRepo.getQuotationByNumber(companyId, invoiceNumber)
                                if (q != null) {
                                    if (q.serverQuotationId != null && q.serverQuotationId > 0) {
                                        q.serverQuotationId
                                    } else {
                                        resolvedQuotationRepo.syncQuotationById(q.id).getOrNull()?.serverQuotationId
                                    }
                                } else null
                            } else {
                                val inv = (if (invoiceId > 0) resolvedBillingRepo.getInvoiceById(invoiceId) else null)
                                    ?: resolvedBillingRepo.getInvoiceByNumber(companyId, invoiceNumber)
                                if (inv != null) {
                                    if (inv.serverOrderId != null && inv.serverOrderId > 0) {
                                        inv.serverOrderId
                                    } else {
                                        resolvedBillingRepo.syncInvoiceById(inv.id).getOrNull()?.serverOrderId
                                    }
                                } else null
                            }
                        } catch (_: Exception) {
                            null
                        }
                    }
                    if (syncedTarget != null && syncedTarget > 0L) {
                        currentServerOrderId = syncedTarget
                        targetId = syncedTarget
                    }
                }

                if (targetId == null || targetId <= 0L) {
                    whatsAppState = WhatsAppSendState.ERROR
                    whatsAppErrorMessage = "This document is only saved locally. Please connect to internet or use Phone WhatsApp."
                    showFallbackSheet = true
                    return@launch
                }

                val response = withContext(Dispatchers.Default) {
                    when (resolvedDocType.lowercase()) {
                        "quotation", "proforma" -> resolvedApiService.sendQuotationViaCompanyWhatsApp(targetId)
                        "credit_note", "sales_return" -> resolvedApiService.sendCreditNoteViaCompanyWhatsApp(targetId)
                        "purchase" -> resolvedApiService.sendPurchaseViaCompanyWhatsApp(targetId)
                        "delivery_challan", "challan" -> resolvedApiService.sendDeliveryChallanViaCompanyWhatsApp(targetId)
                        "payment", "receipt" -> resolvedApiService.sendPaymentViaCompanyWhatsApp(targetId)
                        "invoice" -> resolvedApiService.sendOrderViaCompanyWhatsApp(targetId)
                        else -> null
                    }
                }
                if (response == null) {
                    whatsAppState = WhatsAppSendState.ERROR
                    whatsAppErrorMessage = "Direct WhatsApp bot dispatch is not supported for this document type. Use Share instead."
                    showFallbackSheet = true
                    return@launch
                }

                val body = response.body()
                if (response.isSuccessful && body?.ok == true && body.notConnected != true && (body.sentViaWeb == true || body.queued == true)) {
                    whatsAppState = WhatsAppSendState.SENT
                    container.feedbackDriver.showToast("Dispatched via Company WhatsApp ✓")
                } else if (body?.notConnected == true && !body.whatsappUrl.isNullOrBlank()) {
                    whatsAppState = WhatsAppSendState.IDLE
                    val opened = container.shareLauncher.openUrl(body.whatsappUrl)
                    if (!opened) {
                        showFallbackSheet = true
                    }
                } else {
                    val errorMsg = body?.error
                        ?: body?.webError
                        ?: body?.message
                        ?: "Company WhatsApp is not connected right now."
                    whatsAppState = WhatsAppSendState.ERROR
                    whatsAppErrorMessage = errorMsg
                    showFallbackSheet = true
                }
            } catch (e: Exception) {
                whatsAppState = WhatsAppSendState.ERROR
                whatsAppErrorMessage = e.message ?: "Failed to reach Company WhatsApp Server."
                showFallbackSheet = true
            }
        }
    }

    // Customer display & phone resolution handled above

    Scaffold(
        containerColor = DeepObsidianCanvas,
        topBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (invoiceNumber.isNotBlank()) {
                                when (resolvedDocType.lowercase()) {
                                    "purchase" -> "Purchase Bill $invoiceNumber"
                                    "purchase_order" -> "Purchase Order $invoiceNumber"
                                    "debit_note" -> "Debit Note $invoiceNumber"
                                    "credit_note", "sales_return" -> "Credit Note $invoiceNumber"
                                    "quotation" -> "Quotation $invoiceNumber"
                                    "proforma" -> "Pro-Forma $invoiceNumber"
                                    "payment", "receipt" -> "Receipt $invoiceNumber"
                                    "delivery_challan", "challan" -> "Challan $invoiceNumber"
                                    "statement", "catalog", "report" -> invoiceNumber
                                    else -> "Invoice $invoiceNumber"
                                }
                            } else "Document Viewer",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = DarkNavy
                            )
                        )
                        val subDisplay = if (resolvedDocType == "report") activeReportSubtitle else cleanCustomerName
                        if (subDisplay.isNotBlank()) {
                            Text(
                                text = if (resolvedDocType == "report") subDisplay
                                else "Party: $cleanCustomerName ${if (resolvedCustomerPhone.isNotBlank()) "($resolvedCustomerPhone)" else ""}",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextSubtle)
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = DarkNavy
                        )
                    }
                },
                actions = {
                    if (resolvedDocType == "report" && reportEntry != null) {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = "Customize Filters",
                                tint = BrandPrimaryBlue
                            )
                        }
                        Box(
                            modifier = Modifier
                                .padding(end = 10.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(1.dp, BorderStrokeDark, RoundedCornerShape(8.dp))
                                .background(ElevatedSlate)
                                .clickable(enabled = !isLoading) { showReportExportOptions = true }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Export",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = DarkNavy,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                    } else {
                        // Quick top share shortcut
                        IconButton(onClick = { shareViaSystemChooser() }) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Share",
                                tint = DarkNavy
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MidnightCardSurface
                )
            )
            if (invoiceId > 0L && (resolvedDocType.equals("invoice", true) || resolvedDocType.equals("quotation", true) || resolvedDocType.equals("credit_note", true))) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MidnightCardSurface)
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(
                        "spreadsheet" to "Spreadsheet Grid",
                        "standard" to "Standard Classic",
                        "modern" to "Modern Accent",
                        "payments" to "With Payments"
                    ).forEach { (tplId, label) ->
                        val active = (selectedTemplate ?: "spreadsheet").equals(tplId, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (active) BrandPrimaryBlue else ElevatedSlate)
                                .border(1.dp, if (active) BrandPrimaryBlue else BorderStrokeDark, RoundedCornerShape(16.dp))
                                .clickable { switchTemplate(tplId) }
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (active) Color.White else DarkNavy,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 11.5.sp
                                )
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = BorderStrokeDark, thickness = 0.8.dp)
            }
        },
        bottomBar = {
            // ─── DUAL-ACTION SHARING DOCK (WHITE & BLUE) ───
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(12.dp),
                color = MidnightCardSurface,
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderStrokeDark)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (resolvedDocType != "report") {
                            // Button 1: Smart Share on WhatsApp (zero popup when connected; system chooser with PDF + message + jid when disconnected)
                            Box(
                                modifier = Modifier
                                    .weight(1.2f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(whatsAppGreen)
                                    .bouncyClick {
                                        if (isSmartSendingWhatsApp) return@bouncyClick
                                        isSmartSendingWhatsApp = true
                                        scope.launch {
                                            try {
                                                com.digitalchopda.shared.presentation.billing.SmartWhatsAppDispatcher.dispatch(
                                                    container = container,
                                                    docType = resolvedDocType,
                                                    localId = invoiceId,
                                                    serverId = currentServerOrderId,
                                                    docNumber = invoiceNumber,
                                                    partyName = cleanCustomerName,
                                                    partyPhone = resolvedCustomerPhone,
                                                    amount = resolvedAmount,
                                                    firmName = resolvedFirmName,
                                                    companyId = companyId,
                                                    pdfFilePath = activeFilePath
                                                )
                                            } finally {
                                                isSmartSendingWhatsApp = false
                                            }
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                ) {
                                    if (isSmartSendingWhatsApp) {
                                        CircularProgressIndicator(
                                            color = Color.White,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Chat,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isSmartSendingWhatsApp) "Sending..." else "Share on WhatsApp",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    )
                                }
                            }
                        } else if (reportEntry != null) {
                            Box(
                                modifier = Modifier
                                    .weight(1.2f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(whatsAppGreen)
                                    .bouncyClick { showReportCaShareDialog = true },
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Chat,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Send to CA (WhatsApp)",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    )
                                }
                            }
                        }

                        // Button 2: Share (System Chooser for external apps)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.5.dp, BrandPrimaryBlue, RoundedCornerShape(12.dp))
                                .background(MidnightCardSurface)
                                .bouncyClick { shareViaSystemChooser() },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(horizontal = 10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = null,
                                    tint = BrandPrimaryBlue,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (resolvedDocType == "report") "Share Report PDF" else "Share",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        color = BrandPrimaryBlue
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(DeepObsidianCanvas)
        ) {
            PlatformPdfDocumentView(
                filePath = activeFilePath,
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (isLoading) Modifier.blur(14.dp) else Modifier)
            )

            ChopdaDocumentProgressOverlay(
                visible = isLoading,
                docBadge = "PDF PREVIEW",
                title = "Opening Document...",
                subtitle = "Preparing print preview"
            )
        }
    }

    // ─── SMART FALLBACK BOTTOM SHEET (WHITE & BLUE) ───
    if (showFallbackSheet) {
        val sheetState = rememberModalBottomSheetState()
        ModalBottomSheet(
            onDismissRequest = { showFallbackSheet = false },
            sheetState = sheetState,
            containerColor = MidnightCardSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(24.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(RubyUdharBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = RubyUdhar,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Company WhatsApp Offline",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextWhite
                            )
                        )
                        Text(
                            text = "Central dispatch session is unreachable",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = whatsAppErrorMessage
                        ?: "The headless Company WhatsApp Web session is currently disconnected or waiting for QR re-authentication.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted)
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Action: Fallback to System Chooser Immediately
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(BrandPrimaryBlue)
                        .bouncyClick {
                            showFallbackSheet = false
                            shareViaSystemChooser()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Share via Personal WhatsApp / Other Apps",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Action: Dismiss
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, BorderStrokeDark, RoundedCornerShape(12.dp))
                        .background(ElevatedSlate)
                        .bouncyClick { showFallbackSheet = false },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Dismiss",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = TextMuted,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showReportExportOptions && reportEntry != null) {
        ChopdaModalDialog(
            onDismissRequest = { showReportExportOptions = false },
            title = "Export ${reportEntry.title}",
            subtitle = activeReportSubtitle,
            icon = Icons.Default.Share,
            iconTint = BrandPrimaryBlue
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ChopdaPrimaryButton(
                    text = "Download / Share PDF",
                    onClick = {
                        showReportExportOptions = false
                        shareViaSystemChooser()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ElevatedSlate)
                        .border(1.dp, BorderStrokeDark, RoundedCornerShape(12.dp))
                        .clickable {
                            showReportExportOptions = false
                            scope.launch {
                                isLoading = true
                                try {
                                    val res = resolvedApiService.downloadCatalogReport(
                                        reportId = reportEntry.id,
                                        format = reportEntry.exportFormat,
                                        from = sessionConfig.fromDate.ifBlank { null },
                                        to = sessionConfig.toDate.ifBlank { null },
                                        partyTypeOverride = sessionConfig.partyTypeOverride,
                                        contactId = sessionConfig.contactId,
                                        asOfDate = sessionConfig.asOfDate.ifBlank { null },
                                        noteType = sessionConfig.noteType,
                                        status = sessionConfig.status,
                                        stockStatus = sessionConfig.stockStatus,
                                        nonZeroOnly = sessionConfig.nonZeroOnly,
                                        sortBy = sessionConfig.sortBy.ifBlank { null },
                                        sortDir = sessionConfig.sortDir
                                    )
                                    if (res.isSuccessful && res.body() != null && res.body()!!.isNotEmpty()) {
                                        val stamp = sessionConfig.fromDate.ifBlank { sessionConfig.asOfDate.ifBlank { "report" } }
                                        val fileName = "${reportEntry.id}_${stamp}.${reportEntry.exportExtension}"
                                        com.digitalchopda.shared.core.document.ReportExportHelper.saveAndShareBytes(
                                            pdfStorage = container.pdfStorage,
                                            shareLauncher = container.shareLauncher,
                                            filename = fileName,
                                            mimeType = reportEntry.exportMime,
                                            bytes = res.body()!!,
                                            title = "Export ${reportEntry.title}"
                                        )
                                        container.feedbackDriver.showToast("Exported $fileName ✓")
                                    } else {
                                        container.feedbackDriver.showToast("Failed to export ${reportEntry.exportExtension.uppercase()}")
                                    }
                                } catch (e: CancellationException) {
                                    throw e
                                } catch (e: Exception) {
                                    container.feedbackDriver.showToast(
                                        com.digitalchopda.shared.util.humanizeUserError(e.message, "Could not export report. Please try again."),
                                        isError = true
                                    )
                                } finally {
                                    isLoading = false
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Export Excel (.${reportEntry.exportExtension})",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = DarkNavy,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }
        }
    }

    if (showReportCaShareDialog && reportEntry != null) {
        com.digitalchopda.shared.presentation.gst.ShareReportToCaDialog(
            report = reportEntry,
            filterConfig = sessionConfig,
            onDismiss = { showReportCaShareDialog = false },
            onShareSuccess = { msg ->
                showReportCaShareDialog = false
                container.feedbackDriver.showToast(msg)
            },
            onShareError = { msg ->
                container.feedbackDriver.showToast(msg)
            }
        )
    }
}
