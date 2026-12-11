package com.digitalchopda.shared.presentation.billing

import com.digitalchopda.shared.LocalChopdaContainer
import com.digitalchopda.shared.domain.model.Company
import com.digitalchopda.shared.data.repository.toDomain
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.digitalchopda.shared.core.designsystem.BorderStrokeDark
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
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
import com.digitalchopda.shared.core.designsystem.WhatsAppGreen
import com.digitalchopda.shared.core.designsystem.bouncyClick
import com.digitalchopda.shared.network.ChopdaApiService
import com.digitalchopda.shared.core.payment.UpiPaymentUtils
import com.digitalchopda.shared.util.CurrencyFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

import com.digitalchopda.shared.data.repository.BillingRepository
import com.digitalchopda.shared.data.repository.QuotationRepository

/**
 * Innovative Dual-Route WhatsApp Dispatch Dialog for Android APK
 *
 * Provides merchants with:
 * 1. ⚡ Logged-in Company WhatsApp (Background PDF attachment from server's linked session)
 * 2. 📱 Phone WhatsApp (Direct local Intent with pre-filled message & UPI link)
 */
@Composable
fun WhatsAppDispatchDialog(
    docType: String = "invoice", // "invoice", "quotation", "credit_note"
    docId: Long,
    serverOrderId: Long? = null,
    docNumber: String,
    partyName: String,
    partyPhone: String,
    amount: Double,
    upiVpa: String = "",
    firmName: String,
    companyId: Long = 1L,
    apiService: ChopdaApiService? = null,
    billingRepository: BillingRepository? = null,
    quotationRepository: QuotationRepository? = null,
    pdfFilePath: String? = null,
    onDismiss: () -> Unit
) {
    val container = LocalChopdaContainer.current
    val scope = rememberCoroutineScope()

    var phoneInput by remember { mutableStateOf(partyPhone.replace(com.digitalchopda.shared.util.PhoneSanitizer.NON_DIGIT_REGEX, "").takeLast(10)) }
    var selectedTemplate by remember { mutableStateOf("standard") } // standard, reminder, dispatch, brief
    var isSendingViaCompany by remember { mutableStateOf(false) }
    var isPreparingLocalPdf by remember { mutableStateOf(false) }
    var companySendStatus by remember { mutableStateOf<String?>(null) }
    var companySendError by remember { mutableStateOf<String?>(null) }

    fun buildLocalMessage(): String {
        return when (selectedTemplate) {
            "reminder" -> UpiPaymentUtils.buildWhatsAppReminderMessage(
                customerName = partyName.ifBlank { "Customer" },
                firmName = firmName.ifBlank { "Our Company" },
                amount = amount,
                upiVpa = upiVpa,
                invoiceNumber = docNumber
            )
            "dispatch" -> {
                val formattedAmount = CurrencyFormatter.formatINR(amount)
                """
                |🚚 *Order Dispatched - $docNumber*
                |
                |Dear *${partyName.ifBlank { "Customer" }}*,
                |
                |Your order under $docNumber has been packed and dispatched for delivery!
                |💰 *Total:* $formattedAmount
                |
                |Thank you for doing business with *$firmName*.
                """.trimMargin()
            }
            "brief" -> {
                val formattedAmount = CurrencyFormatter.formatINR(amount)
                """
                |Hi *${partyName.ifBlank { "Customer" }}*,
                |
                |Your $docNumber for $formattedAmount is attached.
                |
                |Thank you,
                |*$firmName*
                """.trimMargin()
            }
            else -> {
                val formattedAmount = CurrencyFormatter.formatINR(amount)
                val upiBlock = if (upiVpa.isNotBlank()) "\n📲 *Pay via UPI:* upi://pay?pa=$upiVpa&pn=${UpiPaymentUtils.urlEncode(firmName)}&am=$amount\n" else ""
                """
                |📄 *$docNumber - Official Document*
                |
                |Dear *${partyName.ifBlank { "Customer" }}*,
                |
                |Thank you for choosing *$firmName*!
                |💰 *Amount:* $formattedAmount
                |$upiBlock
                |Thank you,
                |*$firmName*
                """.trimMargin()
            }
        }
    }

    Dialog(
        onDismissRequest = { if (!isSendingViaCompany) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            val maxDialogHeight = maxHeight * 0.90f
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.94f)
                    .heightIn(max = maxDialogHeight)
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.dp, BorderStrokeDark, RoundedCornerShape(20.dp)),
            color = MidnightCardSurface,
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(WhatsAppGreen),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Send via WhatsApp",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    color = TextWhite
                                )
                            )
                            Text(
                                text = "$docNumber • ${partyName.ifBlank { "Customer" }}",
                                style = MaterialTheme.typography.labelSmall.copy(color = TextSubtle)
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        enabled = !isSendingViaCompany,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = TextMuted
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Recipient Mobile Number Field
                Text(
                    text = "RECIPIENT MOBILE NUMBER (+91)",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextSubtle,
                        letterSpacing = 0.5.sp
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = phoneInput,
                    onValueChange = { phoneInput = it.take(10) },
                    placeholder = { Text("10-digit mobile number", color = TextMuted) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    leadingIcon = {
                        Text(
                            text = "🇮🇳 +91",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextMuted
                            ),
                            modifier = Modifier.padding(start = 12.dp, end = 4.dp)
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandPrimaryBlue,
                        unfocusedBorderColor = BorderStrokeDark,
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite,
                        focusedContainerColor = DeepObsidianCanvas,
                        unfocusedContainerColor = DeepObsidianCanvas
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Template Chips
                Text(
                    text = "SELECT MESSAGE STYLE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextSubtle,
                        letterSpacing = 0.5.sp
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "standard" to "📄 Doc",
                        "reminder" to "🔔 Reminder",
                        "dispatch" to "🚚 Dispatch",
                        "brief" to "💬 Brief"
                    ).forEach { (key, label) ->
                        val isSelected = selectedTemplate == key
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) WhatsAppGreen.copy(alpha = 0.15f) else ElevatedSlate)
                                .border(
                                    1.dp,
                                    if (isSelected) WhatsAppGreen else BorderStrokeDark,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { selectedTemplate = key }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) WhatsAppGreen else TextMuted
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Feedback / Error banner
                if (companySendStatus != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(EmeraldJamaBg)
                            .border(1.dp, EmeraldJama.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                            .padding(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldJama, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = companySendStatus!!, color = EmeraldJama, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                } else if (companySendError != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(RubyUdharBg)
                            .border(1.dp, RubyUdhar.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                            .padding(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = RubyUdhar, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(text = companySendError!!, color = RubyUdhar, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Text(text = "Tip: Tap 'Phone WhatsApp' below to send directly from this phone.", color = TextMuted, fontSize = 11.sp)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // ─── ACTION OPTION 1: LOGGED-IN COMPANY WHATSAPP WEB ───
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.5.dp, WhatsAppGreen.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                        .bouncyClick {
                            if (isSendingViaCompany) return@bouncyClick
                            scope.launch {
                                isSendingViaCompany = true
                                companySendStatus = "Preparing document..."
                                companySendError = null

                                var targetId = serverOrderId?.takeIf { it > 0L }

                                // If targetId is missing or local-only, attempt on-demand eager sync first
                                if (targetId == null || targetId <= 0L) {
                                    companySendStatus = "Preparing document..."
                                    val syncedId = withContext(Dispatchers.Default) {
                                        try {
                                            when {
                                                docType.equals("quotation", ignoreCase = true) -> {
                                                    val q = (if (docId > 0) quotationRepository?.getQuotationById(docId) else null)
                                                        ?: quotationRepository?.getQuotationByNumber(companyId, docNumber)
                                                    if (q != null) {
                                                        q.serverQuotationId?.takeIf { it > 0L }
                                                            ?: quotationRepository?.syncQuotationById(q.id)?.getOrNull()?.serverQuotationId
                                                    } else null
                                                }
                                                docType.equals("credit_note", ignoreCase = true) -> {
                                                    val cn = if (docId > 0) container.creditNoteRepository.getCreditNoteById(docId) else null
                                                    if (cn != null) {
                                                        cn.serverCreditNoteId?.takeIf { it > 0L }
                                                            ?: container.creditNoteRepository.syncCreditNoteById(cn.id).getOrNull()?.serverCreditNoteId
                                                    } else null
                                                }
                                                else -> {
                                                    val inv = (if (docId > 0) billingRepository?.getInvoiceById(docId) else null)
                                                        ?: billingRepository?.getInvoiceByNumber(companyId, docNumber)
                                                    if (inv != null) {
                                                        inv.serverOrderId?.takeIf { it > 0L }
                                                            ?: billingRepository?.syncInvoiceById(inv.id)?.getOrNull()?.serverOrderId
                                                    } else null
                                                }
                                            }
                                        } catch (e: Exception) {
                                            null
                                        }
                                    }
                                    if (syncedId != null && syncedId > 0) {
                                        targetId = syncedId
                                    }
                                }

                                if (targetId == null || targetId <= 0) {
                                    companySendStatus = null
                                    companySendError = "This document is only saved locally. Please connect to internet or send via Phone WhatsApp."
                                    isSendingViaCompany = false
                                    return@launch
                                }

                                if (apiService == null) {
                                    companySendStatus = null
                                    companySendError = "Server network service is currently unavailable."
                                    isSendingViaCompany = false
                                    return@launch
                                }

                                companySendStatus = "Dispatching via Company WhatsApp..."
                                try {
                                    val response = withContext(Dispatchers.Default) {
                                        when (docType) {
                                            "quotation" -> apiService.sendQuotationViaCompanyWhatsApp(targetId)
                                            "credit_note" -> apiService.sendCreditNoteViaCompanyWhatsApp(targetId)
                                            else -> apiService.sendOrderViaCompanyWhatsApp(targetId)
                                        }
                                    }
                                    if (response.isSuccessful && response.body()?.ok == true) {
                                        companySendStatus = "Dispatched via Logged-in Company WhatsApp ✓"
                                        container.feedbackDriver.showToast("Dispatched via Company WhatsApp ✓")
                                        kotlinx.coroutines.delay(1200)
                                        onDismiss()
                                    } else {
                                        val err = response.body()?.error
                                            ?: response.body()?.message
                                            ?: "Company WhatsApp Web is currently disconnected on server."
                                        companySendError = err
                                    }
                                } catch (e: Exception) {
                                    companySendError = e.message ?: "Failed to reach Company WhatsApp server."
                                } finally {
                                    isSendingViaCompany = false
                                }
                            }
                        },
                    color = DeepObsidianCanvas,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(WhatsAppGreen.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSendingViaCompany) {
                                CircularProgressIndicator(color = WhatsAppGreen, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                            } else {
                                Icon(
                                    imageVector = Icons.Default.FlashOn,
                                    contentDescription = null,
                                    tint = WhatsAppGreen,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "⚡ Logged-in Company WhatsApp",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextWhite
                                )
                            )
                            Text(
                                text = "Sends official PDF attachment silently from server's linked session.",
                                style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // ─── ACTION OPTION 2: LOCAL DEVICE WHATSAPP (WITH REAL PDF ATTACHMENT) ───
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.dp, BorderStrokeDark, RoundedCornerShape(14.dp))
                        .bouncyClick {
                            if (isPreparingLocalPdf || isSendingViaCompany) return@bouncyClick
                            isPreparingLocalPdf = true
                            scope.launch {
                                try {
                                    val msg = buildLocalMessage()
                                    val rawPhone = phoneInput.ifBlank { partyPhone }.replace(com.digitalchopda.shared.util.PhoneSanitizer.NON_DIGIT_REGEX, "")
                                    val cleanPhone = if (rawPhone.length == 10) "91$rawPhone" else rawPhone

                                    // 1. Fetch fresh backend PDF on the spot or render live from Room
                                    var targetPath: String? = pdfFilePath?.takeIf { it.isNotBlank() }
                                    if (targetPath == null) {
                                        val cleanDocNumber = com.digitalchopda.shared.core.document.PdfCacheUtils.sanitizeFilename(docNumber)
                                        withContext(Dispatchers.Default) {
                                            val sId = serverOrderId?.takeIf { it > 0L }
                                            if (sId != null) {
                                                targetPath = when (docType.lowercase()) {
                                                    "quotation" -> billingRepository?.downloadBackendQuotationPdf(
                                                        quotationId = sId,
                                                        filename = "Quotation_$cleanDocNumber.pdf"
                                                    )
                                                    "credit_note" -> container.creditNoteRepository.downloadBackendCreditNotePdf(
                                                        creditNoteId = sId,
                                                        filename = "CreditNote_$cleanDocNumber.pdf"
                                                    )
                                                    else -> billingRepository?.downloadBackendInvoicePdf(
                                                        backendOrderId = sId,
                                                        filename = "Invoice_$cleanDocNumber.pdf"
                                                    )
                                                }
                                            }
                                            // 2. Offline fallback using platform PdfScratchStorage
                                            if (targetPath == null) {
                                                val company = billingRepository?.getActiveCompany() ?: Company(
                                                    firmName = firmName.ifBlank { "Our Company" },
                                                    ownerName = "Proprietor",
                                                    upiVpa = upiVpa
                                                )
                                                targetPath = when (docType.lowercase()) {
                                                    "quotation" -> {
                                                        val q = quotationRepository?.getQuotationById(docId)
                                                        if (q != null) {
                                                            val parsedItems = com.digitalchopda.shared.core.document.DocumentItemParser.parseLineItems(q.itemsJson, q.itemsSummary)
                                                            container.pdfStorage.generateOfflineQuotationPdf(company, q, parsedItems)
                                                        } else null
                                                    }
                                                    "credit_note" -> {
                                                        val cn = billingRepository?.getCreditNoteById(docId)
                                                        if (cn != null) {
                                                            val parsedItems = com.digitalchopda.shared.core.document.DocumentItemParser.parseLineItems(cn.itemsJson, cn.itemsSummary)
                                                            container.pdfStorage.generateOfflineCreditNotePdf(company, cn, parsedItems)
                                                        } else null
                                                    }
                                                    else -> {
                                                        val inv = billingRepository?.getInvoiceById(docId)
                                                        if (inv != null) {
                                                            val parsedItems = com.digitalchopda.shared.core.document.DocumentItemParser.parseLineItems(inv.itemsJson, inv.itemsSummary)
                                                            container.pdfStorage.generateOfflineInvoicePdf(company, inv.toDomain(parsedItems))
                                                        } else null
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    // 2. Dispatch via native ShareLauncher (with WhatsApp PDF attachment support on Android & iOS share sheet)
                                    val finalPath = targetPath
                                    if (!finalPath.isNullOrBlank()) {
                                        container.shareLauncher.shareFile(
                                            filePath = finalPath,
                                            mimeType = "application/pdf",
                                            title = "Share Document via WhatsApp",
                                            caption = msg,
                                            recipientPhone = cleanPhone,
                                            preferWhatsApp = true
                                        )
                                    } else {
                                        UpiPaymentUtils.launchWhatsApp(
                                            shareLauncher = container.shareLauncher,
                                            phoneNumber = cleanPhone,
                                            message = msg
                                        )
                                    }

                                    // 3. Mark dispatched audit counter in SQLite
                                    if (docType.lowercase() == "invoice" && docId > 0 && billingRepository != null) {
                                        withContext(Dispatchers.Default) {
                                            billingRepository.markWhatsAppDispatched(docId)
                                        }
                                    }

                                    container.feedbackDriver.showToast("Opening WhatsApp with PDF...")
                                    onDismiss()
                                } catch (e: Exception) {
                                    container.feedbackDriver.showToast("Could not open WhatsApp: ${e.message}", isError = true)
                                } finally {
                                    isPreparingLocalPdf = false
                                }
                            }
                        },
                    color = ElevatedSlate,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(BrandPrimaryBlue.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhoneAndroid,
                                contentDescription = null,
                                tint = BrandPrimaryBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "📱 Phone WhatsApp App",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextWhite
                                )
                            )
                            Text(
                                text = "Attaches official PDF document & pre-fills customer chat directly.",
                                style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                            )
                        }
                    }
                }
            }
        }
        }
    }
}
