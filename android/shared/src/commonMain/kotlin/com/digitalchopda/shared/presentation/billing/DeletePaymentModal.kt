package com.digitalchopda.shared.presentation.billing

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalchopda.shared.core.designsystem.BorderStrokeDark
import com.digitalchopda.shared.core.designsystem.BrandAccentSoft
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueBorder
import com.digitalchopda.shared.core.designsystem.ChopdaBorder
import com.digitalchopda.shared.core.designsystem.ChopdaModalDialog
import com.digitalchopda.shared.core.designsystem.ChopdaSurface
import com.digitalchopda.shared.core.designsystem.ChopdaSurfaceVariant
import com.digitalchopda.shared.core.designsystem.DangerRed
import com.digitalchopda.shared.core.designsystem.DeepObsidianCanvas
import com.digitalchopda.shared.core.designsystem.ElevatedSlate
import com.digitalchopda.shared.core.designsystem.EmeraldJamaBg
import com.digitalchopda.shared.core.designsystem.EmeraldJamaBorder
import com.digitalchopda.shared.core.designsystem.EmeraldJamaInk
import com.digitalchopda.shared.core.designsystem.FONT_FEATURE_TABULAR_NUMBERS
import com.digitalchopda.shared.core.designsystem.MidnightCardSurface
import com.digitalchopda.shared.core.designsystem.RubyUdharBg
import com.digitalchopda.shared.core.designsystem.RubyUdharBorder
import com.digitalchopda.shared.core.designsystem.RubyUdharInk
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextPrimary
import com.digitalchopda.shared.core.designsystem.TextSubtle
import com.digitalchopda.shared.core.designsystem.WarningAmber
import com.digitalchopda.shared.core.designsystem.WarningAmberBg
import com.digitalchopda.shared.core.designsystem.WarningAmberBorder
import com.digitalchopda.shared.core.designsystem.WarningAmberInk
import com.digitalchopda.shared.data.local.entity.PaymentEntity
import com.digitalchopda.shared.network.ApiPaymentImpactResponse
import com.digitalchopda.shared.platformFormatDate
import com.digitalchopda.shared.util.CurrencyFormatter
import com.digitalchopda.shared.util.DateTimeUtils

enum class DeletePaymentActionType {
    SETTLE_LEDGER,
    VOID
}

/**
 * Mirrors Web Dashboard's DeletePaymentModal rule:
 * - If payment has linked invoices or purchases (or is opened scoped to a document),
 *   default to SETTLE_LEDGER (Disassociate and record as advance).
 * - If payment is an unallocated general advance (0 linked invoices and 0 linked purchases),
 *   default to VOID (Delete payment permanently).
 */
fun resolveHasLinkedDocuments(
    impact: ApiPaymentImpactResponse?,
    hasScopedDoc: Boolean = false
): Boolean {
    if (impact != null) {
        return impact.affectedInvoices.isNotEmpty() || impact.affectedPurchases.isNotEmpty()
    }
    return hasScopedDoc
}

fun resolveDefaultDeletePaymentAction(
    impact: ApiPaymentImpactResponse?,
    hasScopedDoc: Boolean = false
): DeletePaymentActionType {
    return if (resolveHasLinkedDocuments(impact, hasScopedDoc)) {
        DeletePaymentActionType.SETTLE_LEDGER
    } else {
        DeletePaymentActionType.VOID
    }
}

/**
 * Disambiguates local Room ID vs server payment ID so auto-increment Room IDs
 * never collide with server payment IDs during lookup/void.
 */
fun resolvePaymentTargetIds(
    localPayment: PaymentEntity?,
    fallbackId: Long?,
    preferServerId: Boolean
): Pair<Long?, Long?> {
    val validFallback = fallbackId?.takeIf { it > 0L }
    val localId = localPayment?.id?.takeIf { it > 0L }
        ?: if (!preferServerId) validFallback else null
    val serverId = localPayment?.serverPaymentId?.takeIf { it > 0L }
        ?: if (preferServerId) validFallback else null
    return localId to serverId
}

private fun formatShortSlashDate(rawDate: String?, fallbackMillis: Long? = null): String {
    val millis = rawDate?.takeIf { it.isNotBlank() }?.let {
        DateTimeUtils.parseIsoDateToMillis(it).takeIf { ms -> ms > 0L }
    } ?: fallbackMillis?.takeIf { it > 0L }
    return if (millis != null) {
        platformFormatDate(millis, "dd/MM/yyyy")
    } else {
        rawDate?.take(10)?.ifBlank { "—" } ?: "—"
    }
}

private fun formatModeLabel(mode: String?): String {
    val clean = mode?.trim().orEmpty().lowercase()
    return when {
        clean.isBlank() -> "Cash"
        clean == "upi" -> "UPI"
        clean == "bank_transfer" || clean == "bank" -> "Bank"
        clean == "card" -> "Card"
        clean == "cheque" -> "Cheque"
        clean == "petty_cash" -> "Petty Cash"
        else -> clean.replaceFirstChar { it.uppercase() }
    }
}

@Composable
fun DeletePaymentModal(
    receiptNumber: String,
    amount: Double,
    paymentMode: String? = null,
    paidAt: String? = null,
    paidAtMillis: Long? = null,
    partyName: String? = null,
    orderId: Long? = null,
    orderNumber: String? = null,
    purchaseId: Long? = null,
    purchaseNumber: String? = null,
    scopedAllocAmount: Double? = null,
    isAnalyzing: Boolean,
    impact: ApiPaymentImpactResponse?,
    isSubmitting: Boolean = false,
    errorMessage: String? = null,
    onDismiss: () -> Unit,
    onConfirm: (keepInLedger: Boolean, reason: String) -> Unit
) {
    val hasScopedDoc = orderId != null || purchaseId != null || !orderNumber.isNullOrBlank() || !purchaseNumber.isNullOrBlank()
    val hasLinkedDocs = resolveHasLinkedDocuments(impact, hasScopedDoc)
    val canDisassociate = if (impact != null) hasLinkedDocs else true

    var actionType by remember(receiptNumber, orderId, purchaseId) {
        mutableStateOf(resolveDefaultDeletePaymentAction(impact, hasScopedDoc))
    }
    var reason by remember(receiptNumber, orderId, purchaseId) {
        mutableStateOf("")
    }

    LaunchedEffect(impact, hasScopedDoc) {
        if (impact != null) {
            val defaultAction = resolveDefaultDeletePaymentAction(impact, hasScopedDoc)
            actionType = defaultAction
            if (defaultAction == DeletePaymentActionType.VOID && reason.isBlank()) {
                reason = "Marked paid by mistake"
            }
        }
    }

    val impactPayment = impact?.payment
    val displayReceipt = impactPayment?.receiptNumber?.takeIf { it.isNotBlank() }
        ?: receiptNumber.ifBlank { "Receipt" }
    val totalAmount = impactPayment?.amount?.takeIf { it > 0.0 } ?: amount
    val displayMode = formatModeLabel(impactPayment?.paymentMode ?: paymentMode)
    val displayDate = formatShortSlashDate(impactPayment?.paidAt ?: paidAt, paidAtMillis)
    val displayParty = impact?.party?.name?.takeIf { it.isNotBlank() }
        ?: partyName?.takeIf { it.isNotBlank() }
        ?: "Customer"

    val affectedInvoices = impact?.affectedInvoices ?: emptyList()
    val affectedPurchases = impact?.affectedPurchases ?: emptyList()

    val currentInvoiceAlloc = orderId?.let { oid ->
        affectedInvoices.firstOrNull { it.orderId == oid }
    }
    val currentPurchaseAlloc = purchaseId?.let { pid ->
        affectedPurchases.firstOrNull { it.purchaseId == pid }
    }
    val currentAllocAmount = when {
        currentInvoiceAlloc != null -> currentInvoiceAlloc.totalSettledAmount.takeIf { it > 0.0 }
            ?: currentInvoiceAlloc.allocatedAmount
        currentPurchaseAlloc != null -> currentPurchaseAlloc.totalSettledAmount.takeIf { it > 0.0 }
            ?: currentPurchaseAlloc.allocatedAmount
        scopedAllocAmount != null && scopedAllocAmount > 0.0 -> scopedAllocAmount
        else -> totalAmount
    }

    val isVoidSelected = actionType == DeletePaymentActionType.VOID || !canDisassociate

    ChopdaModalDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        title = "Delete Payment • $displayReceipt",
        subtitle = "Are you sure you want to delete this payment receipt?",
        icon = if (!isVoidSelected) Icons.Default.Receipt else Icons.Default.Delete,
        iconTint = if (!isVoidSelected) BrandPrimaryBlue else DangerRed,
        scrollable = true,
        buttons = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (!isVoidSelected) {
                        "Payment will be unlinked and recorded as advance payment."
                    } else {
                        "Payment will be permanently deleted."
                    },
                    style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 11.sp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        enabled = !isSubmitting,
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = CircleShape
                    ) {
                        Text("Cancel", color = TextMuted, fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick = {
                            val keepInLedger = !isVoidSelected
                            val finalReason = reason.trim().ifBlank {
                                if (keepInLedger) "Settled in ledger as advance" else "Deleted by user"
                            }
                            onConfirm(keepInLedger, finalReason)
                        },
                        enabled = !isAnalyzing && !isSubmitting,
                        modifier = Modifier.weight(1.6f).height(46.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (!isVoidSelected) BrandPrimaryBlue else DangerRed
                        )
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (!isVoidSelected) "Processing..." else "Deleting...",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Text(
                                text = if (!isVoidSelected) "Disassociate & Advance" else "Delete Payment",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    ) {
        if (!errorMessage.isNullOrBlank()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = RubyUdharBg,
                border = BorderStroke(1.dp, RubyUdharBorder)
            ) {
                Text(
                    text = errorMessage,
                    color = RubyUdharInk,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(10.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        if (isAnalyzing) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 22.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = BrandPrimaryBlue
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Checking payment details...",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontWeight = FontWeight.Medium)
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // 1. Receipt Summary Card (4-field grid matching Web Dashboard)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = ChopdaSurfaceVariant,
                    border = BorderStroke(1.dp, ChopdaBorder)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            SummaryMetricCell(
                                label = "AMOUNT",
                                value = CurrencyFormatter.formatCurrencyExact(totalAmount),
                                isStrong = true,
                                modifier = Modifier.weight(1f)
                            )
                            SummaryMetricCell(
                                label = "PAYMENT MODE",
                                value = displayMode,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            SummaryMetricCell(
                                label = "DATE",
                                value = displayDate,
                                modifier = Modifier.weight(1f)
                            )
                            SummaryMetricCell(
                                label = "PARTY NAME",
                                value = displayParty,
                                isStrong = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // 2. Multi-Invoice Split Warning Table
                if (affectedInvoices.size > 1) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = WarningAmberBg,
                        border = BorderStroke(1.dp, WarningAmberBorder)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(11.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = WarningAmber,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Payment is split across ${affectedInvoices.size} invoices (${CurrencyFormatter.formatCurrencyExact(totalAmount)})",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = WarningAmberInk,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                color = MidnightCardSurface,
                                border = BorderStroke(1.dp, WarningAmberBorder)
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(WarningAmberBg.copy(alpha = 0.6f))
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = "INVOICE #",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = WarningAmberInk
                                            ),
                                            modifier = Modifier.weight(1.3f)
                                        )
                                        Text(
                                            text = "DATE",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = WarningAmberInk
                                            ),
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "SETTLED",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = WarningAmberInk
                                            )
                                        )
                                    }
                                    affectedInvoices.forEachIndexed { idx, inv ->
                                        val isCurrent = orderId != null && inv.orderId == orderId
                                        val allocAmt = inv.totalSettledAmount.takeIf { it > 0.0 } ?: inv.allocatedAmount
                                        if (idx > 0) HorizontalDivider(color = BorderStrokeDark, thickness = 0.6.dp)
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .then(if (isCurrent) Modifier.background(BrandAccentSoft) else Modifier)
                                                .padding(horizontal = 10.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                modifier = Modifier.weight(1.3f),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = inv.invoiceNumber ?: "INV-${inv.orderId}",
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        color = TextPrimary,
                                                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.SemiBold,
                                                        fontSize = 11.5.sp
                                                    ),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (isCurrent) {
                                                    Text(
                                                        text = "Current",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontSize = 9.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = BrandPrimaryBlue
                                                        ),
                                                        modifier = Modifier
                                                            .clip(CircleShape)
                                                            .background(BrandAccentSoft)
                                                            .border(1.dp, BrandPrimaryBlueBorder, CircleShape)
                                                            .padding(horizontal = 6.dp, vertical = 1.5.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = formatShortSlashDate(inv.invoiceDate),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = TextMuted,
                                                    fontSize = 11.sp,
                                                    fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                                                ),
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = CurrencyFormatter.formatCurrencyExact(allocAmt),
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    color = TextPrimary,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.5.sp,
                                                    fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. Multi-Purchase Split Warning Table (for Payment Out)
                if (affectedPurchases.size > 1) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = WarningAmberBg,
                        border = BorderStroke(1.dp, WarningAmberBorder)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(11.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = WarningAmber,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Payment is split across ${affectedPurchases.size} purchase bills (${CurrencyFormatter.formatCurrencyExact(totalAmount)})",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = WarningAmberInk,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                            affectedPurchases.forEach { pur ->
                                val allocAmt = pur.totalSettledAmount.takeIf { it > 0.0 } ?: pur.allocatedAmount
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = pur.billNumber ?: "PUR-${pur.purchaseId}",
                                        style = MaterialTheme.typography.labelMedium.copy(color = TextPrimary, fontWeight = FontWeight.SemiBold)
                                    )
                                    Text(
                                        text = CurrencyFormatter.formatCurrencyExact(allocAmt),
                                        style = MaterialTheme.typography.labelMedium.copy(color = TextPrimary, fontWeight = FontWeight.Bold)
                                    )
                                }
                            }
                        }
                    }
                }

                // 4. Contextual Action Question
                val promptText = when {
                    !orderNumber.isNullOrBlank() ->
                        "This payment is recorded against invoice $orderNumber. How would you like to proceed?"
                    !purchaseNumber.isNullOrBlank() ->
                        "This payment is recorded against purchase bill $purchaseNumber. How would you like to proceed?"
                    affectedInvoices.size == 1 ->
                        "This payment is recorded against invoice ${affectedInvoices.first().invoiceNumber ?: "this invoice"}. How would you like to proceed?"
                    affectedPurchases.size == 1 ->
                        "This payment is recorded against purchase bill ${affectedPurchases.first().billNumber ?: "this bill"}. How would you like to proceed?"
                    hasLinkedDocs ->
                        "This payment is linked to ${affectedInvoices.size + affectedPurchases.size} ${if (affectedInvoices.size + affectedPurchases.size == 1) "bill" else "bills"}. How would you like to proceed?"
                    else ->
                        "This payment is recorded as an unallocated advance in $displayParty's account."
                }
                Text(
                    text = promptText,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                )

                // 5. Option 1: Disassociate and record as advance payment (when linked to document(s))
                if (canDisassociate) {
                    val isSelected = !isVoidSelected
                    val targetDocText = when {
                        !orderNumber.isNullOrBlank() -> "invoice $orderNumber"
                        !purchaseNumber.isNullOrBlank() -> "bill $purchaseNumber"
                        affectedInvoices.size == 1 -> "invoice ${affectedInvoices.first().invoiceNumber ?: "this invoice"}"
                        affectedPurchases.size == 1 -> "bill ${affectedPurchases.first().billNumber ?: "this bill"}"
                        else -> "linked bills"
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(enabled = !isSubmitting) {
                                actionType = DeletePaymentActionType.SETTLE_LEDGER
                            },
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) BrandAccentSoft else ChopdaSurface,
                        border = BorderStroke(
                            width = if (isSelected) 1.8.dp else 1.dp,
                            color = if (isSelected) BrandPrimaryBlue else ChopdaBorder
                        )
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            RadioCheckCircle(
                                selected = isSelected,
                                activeColor = BrandPrimaryBlue
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Disassociate and record as advance payment",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        ),
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Text(
                                        text = "RECOMMENDED",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = EmeraldJamaInk,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.sp
                                        ),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(EmeraldJamaBg)
                                            .border(1.dp, EmeraldJamaBorder, RoundedCornerShape(50))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Text(
                                    text = "Unlink this payment from $targetDocText and keep ${CurrencyFormatter.formatCurrencyExact(currentAllocAmount)} as an advance payment in $displayParty's account.",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = TextMuted,
                                        fontSize = 11.5.sp,
                                        lineHeight = 16.sp
                                    )
                                )
                            }
                        }
                    }
                }

                // 6. Option 2: Delete payment permanently (Void)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(enabled = !isSubmitting) {
                            actionType = DeletePaymentActionType.VOID
                        },
                    shape = RoundedCornerShape(16.dp),
                    color = if (isVoidSelected) RubyUdharBg else ChopdaSurface,
                    border = BorderStroke(
                        width = if (isVoidSelected) 1.8.dp else 1.dp,
                        color = if (isVoidSelected) DangerRed else ChopdaBorder
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        RadioCheckCircle(
                            selected = isVoidSelected,
                            activeColor = DangerRed
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Delete payment permanently",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                )
                                Text(
                                    text = "VOID",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = RubyUdharInk,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.sp
                                    ),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(RubyUdharBg)
                                        .border(1.dp, RubyUdharBorder, RoundedCornerShape(50))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = "Permanently delete this payment of ${CurrencyFormatter.formatCurrencyExact(totalAmount)} and update cash/bank and customer balances.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = TextMuted,
                                    fontSize = 11.5.sp,
                                    lineHeight = 16.sp
                                )
                            )
                        }
                    }
                }

                // 7. Audit Reason Presets + Input (for Option 2)
                if (isVoidSelected) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = ChopdaSurface,
                        border = BorderStroke(1.dp, ChopdaBorder)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(11.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "REASON FOR DELETING (OPTIONAL)",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = TextMuted,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf("Mistake", "Duplicate payment", "Cancelled").forEach { preset ->
                                    val selected = reason == preset
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(if (selected) RubyUdharBg else ChopdaSurfaceVariant)
                                            .border(
                                                1.dp,
                                                if (selected) DangerRed else ChopdaBorder,
                                                CircleShape
                                            )
                                            .clickable(enabled = !isSubmitting) { reason = preset }
                                            .padding(horizontal = 10.dp, vertical = 5.dp)
                                    ) {
                                        Text(
                                            text = preset,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = if (selected) RubyUdharInk else TextMuted,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                fontSize = 11.sp
                                            )
                                        )
                                    }
                                }
                            }
                            OutlinedTextField(
                                value = reason,
                                onValueChange = { reason = it },
                                placeholder = { Text("e.g. Marked paid by mistake or duplicate entry", fontSize = 12.sp) },
                                singleLine = true,
                                enabled = !isSubmitting,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryMetricCell(
    label: String,
    value: String,
    isStrong: Boolean = false,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = TextSubtle,
                fontWeight = FontWeight.Bold,
                fontSize = 9.5.sp
            )
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(
                color = TextPrimary,
                fontWeight = if (isStrong) FontWeight.Bold else FontWeight.SemiBold,
                fontSize = if (isStrong) 13.5.sp else 12.sp,
                fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
            ),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun RadioCheckCircle(
    selected: Boolean,
    activeColor: Color
) {
    Box(
        modifier = Modifier
            .padding(top = 2.dp)
            .size(18.dp)
            .clip(CircleShape)
            .background(if (selected) activeColor else MidnightCardSurface)
            .border(
                width = 1.6.dp,
                color = if (selected) activeColor else TextSubtle,
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(12.dp)
            )
        }
    }
}
