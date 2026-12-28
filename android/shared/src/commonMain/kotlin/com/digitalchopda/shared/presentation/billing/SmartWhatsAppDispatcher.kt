package com.digitalchopda.shared.presentation.billing

import com.digitalchopda.shared.ChopdaAppContainer
import com.digitalchopda.shared.core.document.DocumentItemParser
import com.digitalchopda.shared.core.document.PdfCacheUtils
import com.digitalchopda.shared.data.repository.toDomain
import com.digitalchopda.shared.domain.model.Company
import com.digitalchopda.shared.platformFormatDecimal
import com.digitalchopda.shared.platformUrlDecode
import com.digitalchopda.shared.util.PhoneSanitizer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Unified zero-popup WhatsApp & System Share dispatcher.
 *
 * 1. Checks if the business's central Company WhatsApp (Baileys / Cloud API) is connected.
 *    - If connected and the document has/resolves a server ID: sends directly in background
 *      through the backend endpoint without showing any intermediate dialog/popup.
 * 2. If not connected (or offline / server send unavailable):
 *    - Resolves or generates the document PDF locally.
 *    - Fetches the exact backend/web-dashboard message + signed PDF URL when online (or builds
 *      an identical formatted message offline).
 *    - Launches the OS system share sheet (`Intent.createChooser` / `UIActivityViewController`)
 *      with the PDF attached, message pre-filled, and `jid` attached so selecting WhatsApp
 *      opens the party's chat directly.
 */
object SmartWhatsAppDispatcher {

    enum class Outcome {
        SENT_VIA_COMPANY_WHATSAPP,
        OPENED_SYSTEM_SHARE,
        FAILED
    }

    suspend fun dispatch(
        container: ChopdaAppContainer,
        docType: String, // "invoice", "quotation", "proforma", "credit_note", "purchase", "delivery_challan", "payment"
        localId: Long,
        serverId: Long? = null,
        docNumber: String,
        partyName: String,
        partyPhone: String,
        amount: Double = 0.0,
        firmName: String = "",
        companyId: Long = 1L,
        pdfFilePath: String? = null
    ): Outcome {
        val formattedPhone = normalizeWhatsAppPhone(partyPhone)
        val normalizedType = docType.trim().lowercase()

        // 1. Check live WhatsApp connection status (fast timeout so UI never stalls)
        val status = withTimeoutOrNull(3500L) {
            withContext(Dispatchers.Default) {
                runCatching { container.companyRepository.getSettingsStatus().getOrNull() }.getOrNull()
            }
        }
        val webStatus = status?.whatsappWebStatus
        val isCompanyWaConnected = status != null && (
            webStatus.equals("CONNECTED", ignoreCase = true) ||
                (status.whatsappConfigured &&
                    !webStatus.equals("DISCONNECTED", ignoreCase = true) &&
                    !webStatus.equals("LOGGED_OUT", ignoreCase = true) &&
                    !webStatus.equals("ERROR", ignoreCase = true))
            )

        // 2. Resolve authoritative server ID (syncing local-only doc if needed)
        val resolvedServerId = resolveServerId(
            container = container,
            docType = normalizedType,
            localId = localId,
            serverId = serverId,
            docNumber = docNumber,
            companyId = companyId
        )

        var serverWhatsappUrl: String? = null

        // 3. Connected fast-path: auto-send via Company WhatsApp with zero popups
        if (isCompanyWaConnected && resolvedServerId != null && resolvedServerId > 0L && formattedPhone.isNotBlank()) {
            val sendRes = withContext(Dispatchers.Default) {
                runCatching {
                    when (normalizedType) {
                        "quotation", "proforma" -> container.apiService.sendQuotationViaCompanyWhatsApp(resolvedServerId)
                        "credit_note", "sales_return" -> container.apiService.sendCreditNoteViaCompanyWhatsApp(resolvedServerId)
                        "purchase" -> container.apiService.sendPurchaseViaCompanyWhatsApp(resolvedServerId)
                        "delivery_challan", "challan" -> container.apiService.sendDeliveryChallanViaCompanyWhatsApp(resolvedServerId)
                        "payment", "receipt" -> container.apiService.sendPaymentViaCompanyWhatsApp(resolvedServerId)
                        "invoice" -> container.apiService.sendOrderViaCompanyWhatsApp(resolvedServerId)
                        else -> null
                    }
                }.getOrNull()
            }
            val body = sendRes?.body()
            serverWhatsappUrl = body?.whatsappUrl?.takeIf { it.isNotBlank() }
            if (sendRes?.isSuccessful == true && body?.ok == true && body.notConnected != true && (body.sentViaWeb == true || body.queued == true)) {
                if (normalizedType == "invoice" && localId > 0L) {
                    withContext(Dispatchers.Default) {
                        runCatching { container.billingRepository.markWhatsAppDispatched(localId) }
                    }
                }
                container.feedbackDriver.showToast("Sent via Company WhatsApp ✓")
                return Outcome.SENT_VIA_COMPANY_WHATSAPP
            }
        }

        // 4. Not connected (or fallback): fetch exact backend/web message text if not already fetched
        if (serverWhatsappUrl == null && resolvedServerId != null && resolvedServerId > 0L) {
            val metaRes = withTimeoutOrNull(3000L) {
                withContext(Dispatchers.Default) {
                    runCatching {
                        when (normalizedType) {
                            "quotation", "proforma" -> container.apiService.sendQuotationViaCompanyWhatsApp(resolvedServerId)
                            "credit_note", "sales_return" -> container.apiService.sendCreditNoteViaCompanyWhatsApp(resolvedServerId)
                            "purchase" -> container.apiService.sendPurchaseViaCompanyWhatsApp(resolvedServerId)
                            "delivery_challan", "challan" -> container.apiService.sendDeliveryChallanViaCompanyWhatsApp(resolvedServerId)
                            "payment", "receipt" -> container.apiService.sendPaymentViaCompanyWhatsApp(resolvedServerId)
                            "invoice" -> container.apiService.sendOrderViaCompanyWhatsApp(resolvedServerId)
                            else -> null
                        }
                    }.getOrNull()
                }
            }
            serverWhatsappUrl = metaRes?.body()?.whatsappUrl?.takeIf { it.isNotBlank() }
        }

        val resolvedMessage = extractTextFromWhatsappUrl(serverWhatsappUrl)
            ?: buildBackendParityMessage(
                docType = normalizedType,
                docNumber = docNumber,
                partyName = partyName,
                amount = amount,
                firmName = firmName.ifBlank {
                    runCatching { container.companyRepository.cachedActiveCompany?.firmName }.getOrNull().orEmpty()
                }
            )

        // 5. Resolve or generate local PDF file
        val resolvedPdfPath = resolvePdfPath(
            container = container,
            docType = normalizedType,
            localId = localId,
            serverId = resolvedServerId,
            docNumber = docNumber,
            firmName = firmName,
            existingPdfPath = pdfFilePath
        )

        val shareTitle = when (normalizedType) {
            "quotation" -> "Share Quotation $docNumber"
            "proforma" -> "Share Pro-Forma $docNumber"
            "credit_note", "sales_return" -> "Share Credit Note $docNumber"
            "purchase" -> "Share Purchase $docNumber"
            "delivery_challan", "challan" -> "Share Challan $docNumber"
            "payment", "receipt" -> "Share Receipt $docNumber"
            else -> "Share Invoice $docNumber"
        }

        if (!resolvedPdfPath.isNullOrBlank()) {
            container.shareLauncher.shareFile(
                filePath = resolvedPdfPath,
                mimeType = "application/pdf",
                title = shareTitle,
                caption = resolvedMessage,
                recipientPhone = formattedPhone,
                preferWhatsApp = true // Launch WhatsApp / WhatsApp Business directly, falling back to OS chooser
            )
            if (normalizedType == "invoice" && localId > 0L) {
                withContext(Dispatchers.Default) {
                    runCatching { container.billingRepository.markWhatsAppDispatched(localId) }
                }
            }
            return Outcome.OPENED_SYSTEM_SHARE
        }

        if (formattedPhone.isNotBlank()) {
            val opened = container.shareLauncher.openWhatsApp(formattedPhone, resolvedMessage)
            if (opened) return Outcome.OPENED_SYSTEM_SHARE
        }
        container.shareLauncher.shareText(resolvedMessage, shareTitle)
        return Outcome.OPENED_SYSTEM_SHARE
    }

    private suspend fun resolveServerId(
        container: ChopdaAppContainer,
        docType: String,
        localId: Long,
        serverId: Long?,
        docNumber: String,
        companyId: Long
    ): Long? {
        if (serverId != null && serverId > 0L) return serverId
        return withContext(Dispatchers.Default) {
            runCatching {
                when (docType) {
                    "quotation", "proforma" -> {
                        val q = (if (localId > 0L) container.quotationRepository.getQuotationById(localId) else null)
                            ?: container.quotationRepository.getQuotationByNumber(companyId, docNumber)
                        q?.serverQuotationId?.takeIf { it > 0L }
                            ?: q?.let { container.quotationRepository.syncQuotationById(it.id).getOrNull()?.serverQuotationId }
                    }
                    "credit_note", "sales_return" -> {
                        val cn = if (localId > 0L) container.creditNoteRepository.getCreditNoteById(localId) else null
                        cn?.serverCreditNoteId?.takeIf { it > 0L }
                            ?: cn?.let { container.creditNoteRepository.syncCreditNoteById(it.id).getOrNull()?.serverCreditNoteId }
                    }
                    "purchase" -> {
                        val pur = if (localId > 0L) container.purchaseRepository.getPurchaseById(localId) else null
                        pur?.serverPurchaseId?.takeIf { it > 0L }
                    }
                    "payment", "receipt" -> {
                        val pay = if (localId < 0L) container.billingRepository.getPaymentById(-localId)
                            else container.billingRepository.resolvePayment(localId, preferServerId = true)
                        pay?.serverPaymentId?.takeIf { it > 0L }
                    }
                    "delivery_challan", "challan" -> {
                        localId.takeIf { it > 0L }
                    }
                    "purchase_order", "debit_note", "statement", "catalog", "shipping_label", "eway_bill", "report" -> {
                        null
                    }
                    "invoice" -> {
                        val inv = (if (localId > 0L) container.billingRepository.getInvoiceById(localId) else null)
                            ?: container.billingRepository.getInvoiceByNumber(companyId, docNumber)
                        inv?.serverOrderId?.takeIf { it > 0L }
                            ?: inv?.let { container.billingRepository.syncInvoiceById(it.id).getOrNull()?.serverOrderId }
                    }
                    else -> null
                }
            }.getOrNull()
        }
    }

    private suspend fun resolvePdfPath(
        container: ChopdaAppContainer,
        docType: String,
        localId: Long,
        serverId: Long?,
        docNumber: String,
        firmName: String,
        existingPdfPath: String?
    ): String? {
        if (!existingPdfPath.isNullOrBlank()) return existingPdfPath
        val cleanDocNumber = PdfCacheUtils.sanitizeFilename(docNumber.ifBlank { localId.toString() })
        return withContext(Dispatchers.Default) {
            var path: String? = null
            if (serverId != null && serverId > 0L) {
                path = runCatching {
                    when (docType) {
                        "quotation", "proforma" -> container.billingRepository.downloadBackendQuotationPdf(
                            quotationId = serverId,
                            filename = "Quotation_$cleanDocNumber.pdf"
                        )
                        "credit_note", "sales_return" -> container.creditNoteRepository.downloadBackendCreditNotePdf(
                            creditNoteId = serverId,
                            filename = "CreditNote_$cleanDocNumber.pdf"
                        )
                        "purchase" -> container.purchaseRepository.downloadPurchasePdf(
                            serverOrLocalId = serverId,
                            filename = "Purchase_$cleanDocNumber.pdf"
                        )
                        "delivery_challan", "challan" -> container.purchaseRepository.downloadChallanPdf(
                            challanId = serverId,
                            filename = "Challan_$cleanDocNumber.pdf"
                        )
                        "payment", "receipt" -> container.billingRepository.downloadBackendPaymentReceiptPdf(
                            paymentId = serverId,
                            filename = "Receipt_$cleanDocNumber.pdf"
                        )
                        "purchase_order" -> container.purchaseRepository.downloadPurchaseOrderPdf(
                            serverOrderId = serverId,
                            filename = "PO_$cleanDocNumber.pdf"
                        )
                        "debit_note" -> container.purchaseRepository.downloadDebitNotePdf(
                            serverDebitNoteId = serverId,
                            filename = "DebitNote_$cleanDocNumber.pdf"
                        )
                        "invoice" -> container.billingRepository.downloadBackendInvoicePdf(
                            backendOrderId = serverId,
                            filename = "Invoice_$cleanDocNumber.pdf"
                        )
                        else -> null
                    }
                }.getOrNull()
            }
            if (path.isNullOrBlank() && localId > 0L) {
                val company = runCatching { container.companyRepository.getActiveCompany() }.getOrNull()
                    ?: Company(firmName = firmName.ifBlank { "Our Company" }, ownerName = "Proprietor")
                path = runCatching {
                    when (docType) {
                        "quotation", "proforma" -> {
                            val q = container.quotationRepository.getQuotationById(localId)
                            q?.let {
                                val parsed = DocumentItemParser.parseLineItems(it.itemsJson, it.itemsSummary)
                                container.pdfStorage.generateOfflineQuotationPdf(company, it, parsed)
                            }
                        }
                        "credit_note", "sales_return" -> {
                            val cn = container.creditNoteRepository.getCreditNoteById(localId)
                            cn?.let {
                                val parsed = DocumentItemParser.parseLineItems(it.itemsJson, it.itemsSummary)
                                container.pdfStorage.generateOfflineCreditNotePdf(company, it, parsed)
                            }
                        }
                        "purchase" -> {
                            val pur = container.purchaseRepository.getPurchaseById(localId)
                            pur?.let {
                                container.pdfStorage.generateOfflinePurchasePdf(company, it)
                            }
                        }
                        "payment", "receipt" -> {
                            val pay = if (localId < 0L) container.billingRepository.getPaymentById(-localId)
                                else container.billingRepository.resolvePayment(localId, preferServerId = true)
                            pay?.let {
                                container.pdfStorage.generateOfflineReceiptPdf(
                                    company = company,
                                    receiptNumber = it.receiptNumber,
                                    customerName = it.customerName,
                                    customerPhone = it.customerPhone,
                                    amount = it.amount,
                                    paymentMode = it.paymentMode,
                                    referenceNo = it.invoiceNumber,
                                    notes = it.notes,
                                    createdAt = it.createdAt
                                )
                            }
                        }
                        "invoice" -> {
                            val inv = container.billingRepository.getInvoiceById(localId)
                            inv?.let {
                                val parsed = DocumentItemParser.parseLineItems(it.itemsJson, it.itemsSummary)
                                container.pdfStorage.generateOfflineInvoicePdf(company, it.toDomain(parsed))
                            }
                        }
                        else -> null
                    }
                }.getOrNull()
            }
            path
        }
    }

    fun normalizeWhatsAppPhone(rawPhone: String?): String {
        val digits = rawPhone.orEmpty().replace(PhoneSanitizer.NON_DIGIT_REGEX, "").trimStart('0')
        if (digits.isBlank() || digits == "9999999999") return ""
        return if (digits.length == 10) "91$digits" else digits
    }

    suspend fun resolveShareMessage(
        container: ChopdaAppContainer,
        docType: String,
        localId: Long,
        serverId: Long? = null,
        docNumber: String,
        partyName: String,
        amount: Double = 0.0,
        firmName: String = "",
        companyId: Long = 1L
    ): String {
        val normalizedType = docType.trim().lowercase()
        val resolvedServerId = resolveServerId(
            container = container,
            docType = normalizedType,
            localId = localId,
            serverId = serverId,
            docNumber = docNumber,
            companyId = companyId
        )
        var serverWhatsappUrl: String? = null
        if (resolvedServerId != null && resolvedServerId > 0L) {
            val metaRes = withTimeoutOrNull(2500L) {
                withContext(Dispatchers.Default) {
                    runCatching {
                        when (normalizedType) {
                            "quotation", "proforma" -> container.apiService.sendQuotationViaCompanyWhatsApp(resolvedServerId)
                            "credit_note", "sales_return" -> container.apiService.sendCreditNoteViaCompanyWhatsApp(resolvedServerId)
                            "purchase" -> container.apiService.sendPurchaseViaCompanyWhatsApp(resolvedServerId)
                            "delivery_challan", "challan" -> container.apiService.sendDeliveryChallanViaCompanyWhatsApp(resolvedServerId)
                            "payment", "receipt" -> container.apiService.sendPaymentViaCompanyWhatsApp(resolvedServerId)
                            "invoice" -> container.apiService.sendOrderViaCompanyWhatsApp(resolvedServerId)
                            else -> null
                        }
                    }.getOrNull()
                }
            }
            serverWhatsappUrl = metaRes?.body()?.whatsappUrl?.takeIf { it.isNotBlank() }
        }
        return extractTextFromWhatsappUrl(serverWhatsappUrl)
            ?: buildBackendParityMessage(
                docType = normalizedType,
                docNumber = docNumber,
                partyName = partyName,
                amount = amount,
                firmName = firmName.ifBlank {
                    runCatching { container.companyRepository.cachedActiveCompany?.firmName }.getOrNull().orEmpty()
                }
            )
    }

    private fun extractTextFromWhatsappUrl(url: String?): String? {
        if (url.isNullOrBlank()) return null
        val qIdx = url.indexOf('?')
        if (qIdx < 0) return null
        val query = url.substring(qIdx + 1)
        val textParam = query.split('&').firstOrNull { it.startsWith("text=") } ?: return null
        val raw = textParam.removePrefix("text=")
        return platformUrlDecode(raw).takeIf { it.isNotBlank() }
    }

    private fun buildBackendParityMessage(
        docType: String,
        docNumber: String,
        partyName: String,
        amount: Double,
        firmName: String
    ): String {
        val safeParty = partyName.ifBlank { "Customer" }
        val safeFirm = firmName.ifBlank { "us" }
        val amtFormatted = platformFormatDecimal(amount, 2)
        return when (docType) {
            "quotation", "proforma" -> {
                val label = if (docType == "proforma") "Pro-Forma Invoice" else "Quotation"
                "Hello *$safeParty*,\n\nPlease find attached your $label *$docNumber* for *₹$amtFormatted* from *$safeFirm*.\n\nThank you for your business!"
            }
            "credit_note", "sales_return" ->
                "Hello *$safeParty*,\n\nPlease find attached your Credit Note *$docNumber* for *₹$amtFormatted* from *$safeFirm*.\n\nThis amount has been credited to your account ledger.\n\nThank you!"
            "purchase" ->
                "Hello *${partyName.ifBlank { "Supplier" }}*,\n\nPlease find attached Purchase Bill *$docNumber* for *₹$amtFormatted* from *$safeFirm*.\n\nThank you!"
            "delivery_challan", "challan" ->
                "Hello *$safeParty*,\n\nPlease find attached Delivery Challan *$docNumber* from *$safeFirm*.\n\nThank you!"
            "payment", "receipt" ->
                "🧾 *Payment Receipt $docNumber*\n\nDear *$safeParty*,\nThank you for your payment of *₹$amtFormatted*.\n\nPlease find your official payment receipt PDF attached.\n— *$safeFirm*"
            else ->
                "Hello *$safeParty*,\n\nPlease find attached your Tax Invoice *$docNumber* for *₹$amtFormatted* from *$safeFirm*.\n\nThank you for your business!"
        }
    }
}
