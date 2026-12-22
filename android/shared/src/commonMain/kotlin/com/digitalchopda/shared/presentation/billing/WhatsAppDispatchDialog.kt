package com.digitalchopda.shared.presentation.billing

import com.digitalchopda.shared.LocalChopdaContainer
import com.digitalchopda.shared.domain.model.Company
import com.digitalchopda.shared.data.repository.toDomain
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalchopda.shared.core.designsystem.BorderStrokeDark
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk
import com.digitalchopda.shared.core.designsystem.ChopdaModalDialog
import com.digitalchopda.shared.core.designsystem.ChopdaModalSecondaryButton
import com.digitalchopda.shared.core.designsystem.ElevatedSlate
import com.digitalchopda.shared.core.designsystem.EmeraldJama
import com.digitalchopda.shared.core.designsystem.EmeraldJamaBg
import com.digitalchopda.shared.core.designsystem.EmeraldJamaInk
import com.digitalchopda.shared.core.designsystem.RubyUdhar
import com.digitalchopda.shared.core.designsystem.RubyUdharBg
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextPrimary
import com.digitalchopda.shared.core.designsystem.TextSubtle
import com.digitalchopda.shared.core.designsystem.WhatsAppGreen
import com.digitalchopda.shared.core.designsystem.bouncyClick
import com.digitalchopda.shared.core.designsystem.chopdaOutlinedFieldColors
import com.digitalchopda.shared.network.ChopdaApiService
import com.digitalchopda.shared.core.payment.UpiPaymentUtils
import com.digitalchopda.shared.util.CurrencyFormatter
import kotlinx.coroutines.CancellationException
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
    var isOpeningDirectChat by remember { mutableStateOf(false) }
    var isPreparingLocalPdf by remember { mutableStateOf(false) }
    var companySendStatus by remember { mutableStateOf<String?>(null) }
    var companySendError by remember { mutableStateOf<String?>(null) }
    var isCompanyWaConnected by remember(companyId) { mutableStateOf(false) }

    LaunchedEffect(companyId) {
        val status = withContext(Dispatchers.Default) {
            container.companyRepository.getSettingsStatus().getOrNull()
        }
        val webStatus = status?.whatsappWebStatus
        isCompanyWaConnected = status != null && (
            webStatus.equals("CONNECTED", ignoreCase = true) ||
                (status.whatsappConfigured &&
                    !webStatus.equals("DISCONNECTED", ignoreCase = true) &&
                    !webStatus.equals("LOGGED_OUT", ignoreCase = true) &&
                    !webStatus.equals("ERROR", ignoreCase = true))
        )
    }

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

    ChopdaModalDialog(
        onDismissRequest = { if (!isSendingViaCompany && !isPreparingLocalPdf && !isOpeningDirectChat) onDismiss() },
        title = "Send via WhatsApp",
        subtitle = "$docNumber • ${partyName.ifBlank { "Customer" }}",
        icon = Icons.AutoMirrored.Filled.Send,
        iconTint = WhatsAppGreen,
        widthFraction = 0.94f,
        maxHeightFraction = 0.90f,
        scrollable = true,
        buttons = {
            ChopdaModalSecondaryButton(
                text = "Cancel",
                onClick = onDismiss,
                enabled = !isSendingViaCompany && !isPreparingLocalPdf && !isOpeningDirectChat,
                modifier = Modifier.fillMaxWidth()
            )
        }
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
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
                    colors = chopdaOutlinedFieldColors(accentColor = WhatsAppGreen),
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
                                    color = if (isSelected) EmeraldJamaInk else TextMuted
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

                // ─── ACTION OPTION 1: LOGGED-IN COMPANY WHATSAPP WEB (ONLY WHEN BAILEYS IS CONNECTED) ───
                if (isCompanyWaConnected) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.5.dp, WhatsAppGreen.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                        .bouncyClick {
                            if (isSendingViaCompany || isOpeningDirectChat || isPreparingLocalPdf) return@bouncyClick
                            scope.launch {
                                isSendingViaCompany = true
                                try {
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
                                            } catch (e: CancellationException) {
                                                throw e
                                            } catch (_: Exception) {
                                                null
                                            }
                                        }
                                        if (syncedId != null && syncedId > 0) {
                                            targetId = syncedId
                                        }
                                    }

                                    if (targetId == null || targetId <= 0) {
                                        companySendStatus = null
                                        companySendError = "This document is saved on device only. Connect to internet or use Phone WhatsApp below."
                                        return@launch
                                    }

                                    if (apiService == null) {
                                        companySendStatus = null
                                        companySendError = "Network service unavailable."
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
                                        val body = response.body()
                                        if (response.isSuccessful && body?.ok == true && body.notConnected != true && (body.sentViaWeb == true || body.queued == true)) {
                                            companySendStatus = "Dispatched via Company WhatsApp ✓"
                                            kotlinx.coroutines.delay(1200)
                                            onDismiss()
                                        } else {
                                            if (body?.notConnected == true) {
                                                isCompanyWaConnected = false
                                            }
                                            companySendStatus = null
                                            companySendError = body?.error
                                                ?: body?.webError
                                                ?: body?.message
                                                ?: "Company WhatsApp is not connected. Use Phone WhatsApp below."
                                        }
                                    } catch (e: CancellationException) {
                                        throw e
                                    } catch (e: Exception) {
                                        companySendStatus = null
                                        companySendError = com.digitalchopda.shared.util.humanizeUserError(
                                            e.message,
                                            "Could not reach Company WhatsApp."
                                        )
                                    }
                                } finally {
                                    isSendingViaCompany = false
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
                                    color = TextPrimary
                                )
                            )
                            Text(
                                text = "Sends official PDF straight to customer number automatically.",
                                style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                }

                // ─── ACTION OPTION 2: DIRECT CUSTOMER CHAT (NO CONTACT PICKER) ───
                val hasRecipientPhone = phoneInput.filter { it.isDigit() }.length >= 10 ||
                    partyPhone.filter { it.isDigit() }.length >= 10
                if (hasRecipientPhone) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .border(
                                width = if (isCompanyWaConnected) 1.dp else 1.5.dp,
                                color = if (isCompanyWaConnected) BorderStrokeDark else WhatsAppGreen.copy(alpha = 0.65f),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .bouncyClick {
                                if (isOpeningDirectChat || isPreparingLocalPdf || isSendingViaCompany) return@bouncyClick
                                isOpeningDirectChat = true
                                scope.launch {
                                    try {
                                        val msg = buildLocalMessage()
                                        val rawPhone = phoneInput.ifBlank { partyPhone }
                                            .replace(com.digitalchopda.shared.util.PhoneSanitizer.NON_DIGIT_REGEX, "")
                                        val cleanPhone = if (rawPhone.length == 10) "91$rawPhone" else rawPhone

                                        // When Baileys is NOT connected, fetch backend's 7-day signed PDF link (`whatsappUrl`) safely (<5ms)
                                        var directUrl: String? = null
                                        if (!isCompanyWaConnected && apiService != null) {
                                            val targetId = serverOrderId?.takeIf { it > 0L } ?: withContext(Dispatchers.Default) {
                                                runCatching {
                                                    when (docType.lowercase()) {
                                                        "quotation" -> ((if (docId > 0) quotationRepository?.getQuotationById(docId) else null)
                                                            ?: quotationRepository?.getQuotationByNumber(companyId, docNumber))
                                                            ?.let { it.serverQuotationId?.takeIf { id -> id > 0L } ?: quotationRepository?.syncQuotationById(it.id)?.getOrNull()?.serverQuotationId }
                                                        "credit_note" -> (if (docId > 0) container.creditNoteRepository.getCreditNoteById(docId) else null)
                                                            ?.let { it.serverCreditNoteId?.takeIf { id -> id > 0L } ?: container.creditNoteRepository.syncCreditNoteById(it.id).getOrNull()?.serverCreditNoteId }
                                                        else -> ((if (docId > 0) billingRepository?.getInvoiceById(docId) else null)
                                                            ?: billingRepository?.getInvoiceByNumber(companyId, docNumber))
                                                            ?.let { it.serverOrderId?.takeIf { id -> id > 0L } ?: billingRepository?.syncInvoiceById(it.id)?.getOrNull()?.serverOrderId }
                                                    }
                                                }.getOrNull()
                                            }
                                            if (targetId != null && targetId > 0L) {
                                                val res = withContext(Dispatchers.Default) {
                                                    runCatching {
                                                        when (docType.lowercase()) {
                                                            "quotation" -> apiService.sendQuotationViaCompanyWhatsApp(targetId)
                                                            "credit_note" -> apiService.sendCreditNoteViaCompanyWhatsApp(targetId)
                                                            else -> apiService.sendOrderViaCompanyWhatsApp(targetId)
                                                        }
                                                    }.getOrNull()
                                                }
                                                val urlFromServer = res?.body()?.whatsappUrl
                                                if (!urlFromServer.isNullOrBlank()) {
                                                    directUrl = if (cleanPhone.isNotBlank()) {
                                                        urlFromServer.replace(Regex("https://wa\\.me/\\d+"), "https://wa.me/$cleanPhone")
                                                    } else urlFromServer
                                                }
                                            }
                                        }

                                        val opened = if (!directUrl.isNullOrBlank()) {
                                            container.shareLauncher.openUrl(directUrl)
                                        } else {
                                            UpiPaymentUtils.launchWhatsApp(
                                                shareLauncher = container.shareLauncher,
                                                phoneNumber = cleanPhone,
                                                message = msg
                                            )
                                        }

                                        if (opened && docType.lowercase() == "invoice" && docId > 0 && billingRepository != null) {
                                            withContext(Dispatchers.Default) {
                                                billingRepository.markWhatsAppDispatched(docId)
                                            }
                                        }
                                        if (opened) {
                                            onDismiss()
                                        } else {
                                            container.feedbackDriver.showToast("Could not open WhatsApp on this device.", isError = true)
                                        }
                                    } finally {
                                        isOpeningDirectChat = false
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
                                    .background(WhatsAppGreen.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isOpeningDirectChat) {
                                    CircularProgressIndicator(color = WhatsAppGreen, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                                } else {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Send,
                                        contentDescription = null,
                                        tint = WhatsAppGreen,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Direct to +91 ${phoneInput.ifBlank { partyPhone.takeLast(10) }}",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                )
                                Text(
                                    text = "Opens customer chat directly with PDF link (no contact picker).",
                                    style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                }

                // ─── ACTION OPTION 3: ATTACH LOCAL PDF FILE (ANDROID SHARE) ───
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.dp, BorderStrokeDark, RoundedCornerShape(14.dp))
                        .bouncyClick {
                            if (isPreparingLocalPdf || isSendingViaCompany || isOpeningDirectChat) return@bouncyClick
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

                                    onDismiss()
                                } catch (e: Exception) {
                                    container.feedbackDriver.showToast(
                                        com.digitalchopda.shared.util.humanizeUserError(e.message, "Could not open WhatsApp on this device."),
                                        isError = true
                                    )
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
                                tint = BrandPrimaryBlueInk,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Attach PDF File (Phone WhatsApp)",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            )
                            Text(
                                text = "Attaches local PDF document (select chat in WhatsApp if prompted).",
                                style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                            )
                        }
                    }
                }
        }
    }
}
