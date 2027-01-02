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
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Transform
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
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
import com.digitalchopda.shared.data.local.entity.CreditNoteEntity
import com.digitalchopda.shared.network.ApiCreditNoteAllocationDto
import com.digitalchopda.shared.network.ApiCreditNoteDto
import com.digitalchopda.shared.network.ApiCreditNoteImpactResponse
import com.digitalchopda.shared.platformFormatDate
import com.digitalchopda.shared.util.CurrencyFormatter
import com.digitalchopda.shared.util.DateTimeUtils

enum class DeleteCreditNoteActionType {
    UNLINK,
    VOID
}

fun resolveCreditNoteHasAllocations(
    creditNote: CreditNoteEntity,
    impact: ApiCreditNoteImpactResponse?,
    liveDetail: ApiCreditNoteDto?
): Boolean {
    val allocCount = (impact?.allocations?.size ?: 0).coerceAtLeast(liveDetail?.allocations?.size ?: 0)
    if (allocCount > 0) return true
    val isApplied = impact?.isApplied ?: liveDetail?.isApplied ?: creditNote.isApplied
    val origNo = impact?.originalInvoiceNo ?: liveDetail?.originalInvoiceNo ?: creditNote.originalInvoiceNumber
    val orderId = impact?.orderId ?: liveDetail?.orderId ?: creditNote.orderId
    return isApplied && (orderId != null || origNo.isNotBlank())
}

@Composable
fun DeleteCreditNoteModal(
    creditNote: CreditNoteEntity,
    impact: ApiCreditNoteImpactResponse?,
    liveDetail: ApiCreditNoteDto?,
    initialAction: DeleteCreditNoteActionType = DeleteCreditNoteActionType.VOID,
    isAnalyzing: Boolean = false,
    isSubmitting: Boolean = false,
    errorMessage: String? = null,
    onDismiss: () -> Unit,
    onConfirmUnlink: () -> Unit,
    onConfirmVoid: (paymentAction: String) -> Unit
) {
    val canUnlink = resolveCreditNoteHasAllocations(creditNote, impact, liveDetail)

    var actionType by remember(creditNote.id, initialAction, canUnlink) {
        mutableStateOf(
            if (initialAction == DeleteCreditNoteActionType.UNLINK && canUnlink) {
                DeleteCreditNoteActionType.UNLINK
            } else if (canUnlink && initialAction == DeleteCreditNoteActionType.UNLINK) {
                DeleteCreditNoteActionType.UNLINK
            } else if (initialAction == DeleteCreditNoteActionType.VOID) {
                DeleteCreditNoteActionType.VOID
            } else if (canUnlink) {
                DeleteCreditNoteActionType.UNLINK
            } else {
                DeleteCreditNoteActionType.VOID
            }
        )
    }

    var refundPaymentAction by remember(creditNote.id) { mutableStateOf("keep_advance") }

    LaunchedEffect(canUnlink, initialAction) {
        if (!canUnlink) {
            actionType = DeleteCreditNoteActionType.VOID
        } else if (initialAction == DeleteCreditNoteActionType.UNLINK) {
            actionType = DeleteCreditNoteActionType.UNLINK
        }
    }

    val effectiveAction = if (canUnlink && actionType == DeleteCreditNoteActionType.UNLINK) {
        DeleteCreditNoteActionType.UNLINK
    } else {
        DeleteCreditNoteActionType.VOID
    }
    val isUnlink = effectiveAction == DeleteCreditNoteActionType.UNLINK

    val cnNumber = (impact?.creditNoteNumber?.takeIf { it.isNotBlank() }
        ?: liveDetail?.creditNoteNumber?.takeIf { it.isNotBlank() }
        ?: creditNote.creditNoteNumber.ifBlank { "#${creditNote.id}" })
    val customerName = (impact?.contactName?.takeIf { it.isNotBlank() }
        ?: liveDetail?.contactName?.takeIf { it.isNotBlank() }
        ?: creditNote.customerName.ifBlank { "Customer" })
    val totalAmount = impact?.totalAmount ?: liveDetail?.totalAmount ?: creditNote.totalAmount
    val amountText = CurrencyFormatter.formatCurrencyExact(totalAmount)

    val displayDate = run {
        val raw = impact?.creditNoteDate ?: liveDetail?.creditNoteDate
        val parsed = DateTimeUtils.parseIsoDateToMillis(raw)
        when {
            parsed > 0L -> platformFormatDate(parsed, "dd MMM yyyy")
            !raw.isNullOrBlank() -> raw.take(10)
            creditNote.createdAt > 0L -> platformFormatDate(creditNote.createdAt, "dd MMM yyyy")
            else -> "Today"
        }
    }

    val allocations: List<ApiCreditNoteAllocationDto> = remember(impact, liveDetail, creditNote) {
        val srvAllocs = impact?.allocations?.takeIf { it.isNotEmpty() }
            ?: liveDetail?.allocations?.takeIf { it.isNotEmpty() }
        if (!srvAllocs.isNullOrEmpty()) {
            srvAllocs
        } else if (canUnlink) {
            val invNo = impact?.originalInvoiceNo?.takeIf { it.isNotBlank() }
                ?: liveDetail?.originalInvoiceNo?.takeIf { it.isNotBlank() }
                ?: creditNote.originalInvoiceNumber.ifBlank { creditNote.orderId?.let { "INV-$it" } ?: "Linked Invoice" }
            val appliedAmt = impact?.appliedAmount ?: liveDetail?.appliedAmount ?: totalAmount
            listOf(
                ApiCreditNoteAllocationDto(
                    orderId = impact?.orderId ?: liveDetail?.orderId ?: creditNote.orderId ?: 0L,
                    appliedAmount = appliedAmt,
                    invoiceNumber = invNo
                )
            )
        } else {
            emptyList()
        }
    }

    val affectedAmount = remember(allocations, totalAmount) {
        val sum = allocations.sumOf { it.appliedAmount }
        if (sum > 0.0) sum else totalAmount
    }
    val affectedAmountText = CurrencyFormatter.formatCurrencyExact(affectedAmount)

    val itemSummaries = remember(impact, liveDetail, creditNote) {
        val impactItems = impact?.items?.takeIf { it.isNotEmpty() } ?: liveDetail?.items.orEmpty()
        if (impactItems.isNotEmpty()) {
            impactItems.map { "${it.productName} × ${com.digitalchopda.shared.domain.model.formatQuantity(it.quantity)}" }
        } else if (creditNote.itemsSummary.isNotBlank()) {
            listOf(creditNote.itemsSummary)
        } else {
            emptyList()
        }
    }

    val linkedRefunds = impact?.payments ?: liveDetail?.refundPayments.orEmpty()
    val hasRefunds = (impact?.hasRefunds == true) || linkedRefunds.isNotEmpty()

    ChopdaModalDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        title = if (isUnlink) "Unlink Credit Note • $cnNumber" else "Delete Credit Note • $cnNumber",
        subtitle = if (isUnlink) {
            "Release invoice link & keep credit open in passbook"
        } else {
            "Inspect accounting impact before unlinking or voiding"
        },
        icon = if (isUnlink) Icons.Default.Transform else Icons.Default.Delete,
        iconTint = if (isUnlink) WarningAmber else DangerRed,
        scrollable = true,
        buttons = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (isUnlink) {
                        "CN remains active; $affectedAmountText moves to Open Customer Credit."
                    } else {
                        "Permanent action: $cnNumber will be removed and stock re-deducted."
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
                            if (isUnlink) {
                                onConfirmUnlink()
                            } else {
                                onConfirmVoid(if (hasRefunds) refundPaymentAction else "keep_advance")
                            }
                        },
                        enabled = !isAnalyzing && !isSubmitting,
                        modifier = Modifier.weight(1.6f).height(46.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isUnlink) WarningAmber else DangerRed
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
                                text = if (isUnlink) "Unlinking..." else "Voiding...",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Text(
                                text = if (isUnlink) {
                                    if (allocations.size > 1) "Unlink All (${allocations.size})" else "Unlink Credit"
                                } else {
                                    "Void & Delete"
                                },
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
                    text = "Checking credit note allocations & refunds...",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontWeight = FontWeight.Medium)
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // 1. Voucher Summary Card (matching Web CreditNoteImpactModal)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = ChopdaSurfaceVariant,
                    border = BorderStroke(1.dp, ChopdaBorder)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CnSummaryMetricCell(
                                label = "CUSTOMER",
                                value = customerName,
                                isStrong = true,
                                modifier = Modifier.weight(1.3f)
                            )
                            CnSummaryMetricCell(
                                label = "DATE",
                                value = displayDate,
                                modifier = Modifier.weight(0.9f)
                            )
                        }

                        if (itemSummaries.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "RETURNED ITEMS",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = TextSubtle,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.5.sp
                                    )
                                )
                                Text(
                                    text = itemSummaries.joinToString(", "),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 11.5.sp
                                    ),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "INVOICE LINK",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = TextSubtle,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.5.sp
                                )
                            )
                            if (allocations.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    allocations.forEach { alloc ->
                                        val invLabel = alloc.invoiceNumber?.takeIf { it.isNotBlank() }
                                            ?: alloc.orderNumber?.takeIf { it.isNotBlank() }
                                            ?: "INV-${alloc.orderId}"
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = invLabel,
                                                    style = MaterialTheme.typography.bodySmall.copy(
                                                        color = TextPrimary,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 12.sp
                                                    )
                                                )
                                                Text(
                                                    text = "Applied",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        color = BrandPrimaryBlue,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 9.5.sp
                                                    ),
                                                    modifier = Modifier
                                                        .clip(CircleShape)
                                                        .background(BrandAccentSoft)
                                                        .border(1.dp, BrandPrimaryBlueBorder, CircleShape)
                                                        .padding(horizontal = 7.dp, vertical = 1.5.dp)
                                                )
                                            }
                                            Text(
                                                text = CurrencyFormatter.formatCurrencyExact(alloc.appliedAmount),
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    color = TextPrimary,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp,
                                                    fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                                                )
                                            )
                                        }
                                    }
                                }
                            } else {
                                Text(
                                    text = "Open Credit (No Invoice Link)",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = BrandPrimaryBlue,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.5.sp
                                    ),
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(BrandAccentSoft)
                                        .border(1.dp, BrandPrimaryBlueBorder, CircleShape)
                                        .padding(horizontal = 9.dp, vertical = 3.dp)
                                )
                            }
                        }

                        HorizontalDivider(color = ChopdaBorder, thickness = 0.7.dp)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isUnlink) "Credit to Unlink" else "Credit Note Amount",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = TextMuted,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                )
                            )
                            Text(
                                text = if (isUnlink) affectedAmountText else amountText,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = if (isUnlink) WarningAmberInk else DangerRed,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp,
                                    fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                                )
                            )
                        }
                    }
                }

                // 2. Option Cards (Unlink vs Permanent Void & Delete — matching DeletePaymentModal)
                if (canUnlink) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(enabled = !isSubmitting) {
                                actionType = DeleteCreditNoteActionType.UNLINK
                            },
                        shape = RoundedCornerShape(16.dp),
                        color = if (isUnlink) WarningAmberBg else ChopdaSurface,
                        border = BorderStroke(
                            width = if (isUnlink) 1.8.dp else 1.dp,
                            color = if (isUnlink) WarningAmber else ChopdaBorder
                        )
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            CnRadioCircle(selected = isUnlink, activeColor = WarningAmber)
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Unlink credit note (Keep open credit)",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        ),
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Text(
                                        text = "SAFE",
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
                                    text = "Detach from ${if (allocations.size > 1) "${allocations.size} linked invoices" else allocations.firstOrNull()?.invoiceNumber ?: "linked invoice"} and retain $affectedAmountText in $customerName's passbook as Open Customer Credit.",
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

                // Permanent Void & Delete Card
                val isVoidSelected = !isUnlink
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(enabled = !isSubmitting) {
                            actionType = DeleteCreditNoteActionType.VOID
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
                        CnRadioCircle(selected = isVoidSelected, activeColor = DangerRed)
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Permanently void & delete",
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
                                text = "Remove $cnNumber permanently, reverse $amountText customer credit, and re-deduct returned stock.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = TextMuted,
                                    fontSize = 11.5.sp,
                                    lineHeight = 16.sp
                                )
                            )
                        }
                    }
                }

                // 3. Linked Refund Payment Choice (when hasRefunds and Permanent Void selected)
                if (isVoidSelected && hasRefunds) {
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
                                    text = "${linkedRefunds.size} linked refund ${if (linkedRefunds.size == 1) "voucher" else "vouchers"} detected",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = WarningAmberInk,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                            listOf(
                                "keep_advance" to "Keep Refund Payment as Unallocated Advance",
                                "void_payments" to "Also Void Linked Refund Payments"
                            ).forEach { (key, label) ->
                                val selected = refundPaymentAction == key
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable(enabled = !isSubmitting) { refundPaymentAction = key },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (selected) BrandAccentSoft else MidnightCardSurface,
                                    border = BorderStroke(1.dp, if (selected) BrandPrimaryBlue else BorderStrokeDark)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        CnRadioCircle(selected = selected, activeColor = BrandPrimaryBlue)
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = TextPrimary,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 11.5.sp
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 4. "What happens after this action" 3-Row Impact Matrix (matching Web CreditNoteImpactModal)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "WHAT HAPPENS AFTER THIS ACTION",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextMuted,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        )
                    )
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = ChopdaSurface,
                        border = BorderStroke(1.dp, ChopdaBorder)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            // Row 1: Khata Balance
                            CnImpactMatrixRow(
                                icon = Icons.Default.Description,
                                iconTint = if (isUnlink) EmeraldJamaInk else DangerRed,
                                title = "Customer Khata Net Balance",
                                description = if (isUnlink) {
                                    "$affectedAmountText stays in $customerName's passbook as Open Customer Credit."
                                } else {
                                    "Removes $amountText credit from passbook — customer receivable increases by $amountText."
                                },
                                badgeText = if (isUnlink) "No Change" else "+$amountText Due",
                                badgeBg = if (isUnlink) EmeraldJamaBg else RubyUdharBg,
                                badgeBorder = if (isUnlink) EmeraldJamaBorder else RubyUdharBorder,
                                badgeTextColor = if (isUnlink) EmeraldJamaInk else RubyUdharInk
                            )
                            HorizontalDivider(color = BorderStrokeDark, thickness = 0.7.dp)

                            // Row 2: Linked Invoice(s) Balance Due
                            val invTitle = when {
                                allocations.size > 1 -> "Linked Invoices (${allocations.size}) Balance Due"
                                allocations.size == 1 -> "Invoice ${allocations.first().invoiceNumber ?: "INV-${allocations.first().orderId}"} Due"
                                else -> "Invoice Link"
                            }
                            val invDesc = when {
                                allocations.isEmpty() -> "This credit note has no active invoice allocations — invoice balances stay unchanged."
                                isUnlink -> "Invoice due increases by $affectedAmountText so you can collect cash or apply credit later."
                                else -> "Invoice balance restores by +$affectedAmountText and items become returnable again."
                            }
                            CnImpactMatrixRow(
                                icon = Icons.Default.Receipt,
                                iconTint = if (allocations.isNotEmpty()) WarningAmber else TextSubtle,
                                title = invTitle,
                                description = invDesc,
                                badgeText = if (allocations.isNotEmpty()) "+$affectedAmountText Due" else "Unchanged",
                                badgeBg = if (allocations.isNotEmpty()) WarningAmberBg else DeepObsidianCanvas,
                                badgeBorder = if (allocations.isNotEmpty()) WarningAmberBorder else BorderStrokeDark,
                                badgeTextColor = if (allocations.isNotEmpty()) WarningAmberInk else TextMuted
                            )
                            HorizontalDivider(color = BorderStrokeDark, thickness = 0.7.dp)

                            // Row 3: Inventory Stock
                            CnImpactMatrixRow(
                                icon = Icons.Default.ShoppingBag,
                                iconTint = if (isUnlink) EmeraldJamaInk else DangerRed,
                                title = "Product Inventory Stock",
                                description = if (isUnlink) {
                                    "Returned goods stay in stock and $cnNumber remains active."
                                } else {
                                    "Returned item quantities will be deducted back out of inventory stock."
                                },
                                badgeText = if (isUnlink) "Preserved" else "Re-deducted",
                                badgeBg = if (isUnlink) EmeraldJamaBg else RubyUdharBg,
                                badgeBorder = if (isUnlink) EmeraldJamaBorder else RubyUdharBorder,
                                badgeTextColor = if (isUnlink) EmeraldJamaInk else RubyUdharInk
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CnSummaryMetricCell(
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
                fontSize = if (isStrong) 13.sp else 12.sp
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CnImpactMatrixRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    description: String,
    badgeText: String,
    badgeBg: Color,
    badgeBorder: Color,
    badgeTextColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(11.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Row(
            modifier = Modifier.weight(1f).padding(end = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.padding(top = 2.dp).size(15.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = TextMuted,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                )
            }
        }
        Text(
            text = badgeText,
            style = MaterialTheme.typography.labelSmall.copy(
                color = badgeTextColor,
                fontWeight = FontWeight.Bold,
                fontSize = 9.5.sp
            ),
            maxLines = 1,
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(badgeBg)
                .border(1.dp, badgeBorder, RoundedCornerShape(50))
                .padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun CnRadioCircle(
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
