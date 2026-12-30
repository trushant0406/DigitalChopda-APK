package com.digitalchopda.shared.presentation.party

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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalchopda.shared.LocalChopdaContainer
import com.digitalchopda.shared.core.designsystem.BrandAccentSoft
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueBorder
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk
import com.digitalchopda.shared.core.designsystem.ChopdaBorder
import com.digitalchopda.shared.core.designsystem.ChopdaModalDialog
import com.digitalchopda.shared.core.designsystem.ChopdaSurface
import com.digitalchopda.shared.core.designsystem.ChopdaSurfaceVariant
import com.digitalchopda.shared.core.designsystem.EmeraldJama
import com.digitalchopda.shared.core.designsystem.EmeraldJamaBg
import com.digitalchopda.shared.core.designsystem.EmeraldJamaBorder
import com.digitalchopda.shared.core.designsystem.EmeraldJamaInk
import com.digitalchopda.shared.core.designsystem.FONT_FEATURE_TABULAR_NUMBERS
import com.digitalchopda.shared.core.designsystem.RubyUdhar
import com.digitalchopda.shared.core.designsystem.RubyUdharBg
import com.digitalchopda.shared.core.designsystem.RubyUdharBorder
import com.digitalchopda.shared.core.designsystem.RubyUdharInk
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextPrimary
import com.digitalchopda.shared.core.designsystem.TextSubtle
import com.digitalchopda.shared.core.designsystem.WarningAmberBg
import com.digitalchopda.shared.core.designsystem.WarningAmberBorder
import com.digitalchopda.shared.core.designsystem.WarningAmberInk
import com.digitalchopda.shared.currentEpochMillis
import com.digitalchopda.shared.data.local.entity.InvoiceEntity
import com.digitalchopda.shared.network.ApiPaymentAllocationItemDto
import com.digitalchopda.shared.network.ApiTreasuryAccountDto
import com.digitalchopda.shared.platformFormatDate
import com.digitalchopda.shared.platformFormatDecimal
import com.digitalchopda.shared.util.PaymentFifoUtils
import kotlin.math.max
import kotlin.math.min
import kotlin.math.round

/**
 * Full enterprise Payment In submission payload mirroring Web RecordPaymentInModal.jsx.
 */
data class PaymentInDraft(
    val amount: Double,
    val paymentMode: String,
    val notes: String,
    val selectedInvoice: InvoiceEntity? = null,
    val allocations: List<ApiPaymentAllocationItemDto>? = null,
    val receiptNumber: String? = null,
    val referenceNo: String? = null,
    val treasuryAccountId: Long? = null,
    val tdsAmount: Double = 0.0,
    val paidAtIso: String? = null,
    val paidAtEpochMs: Long? = null,
    val sendWhatsApp: Boolean = false
)

private val FieldHeight = 44.dp

private fun fmtNum(v: Double): String =
    if (v % 1.0 == 0.0) v.toLong().toString() else platformFormatDecimal(v, 2)

private fun round2(v: Double): Double = round(v * 100.0) / 100.0

private fun modeApiValue(label: String): String = when (label.lowercase()) {
    "upi" -> "upi"
    "bank" -> "bank_transfer"
    "cheque" -> "cheque"
    else -> "cash"
}

private fun refLabelForMode(mode: String): String = when (mode.lowercase()) {
    "upi" -> "UPI REF / UTR NO."
    "bank" -> "BANK REF / UTR NO."
    "cheque" -> "CHEQUE NUMBER"
    else -> "REFERENCE NO. (OPTIONAL)"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordPaymentDialog(
    isJama: Boolean,
    partyName: String,
    partyPhone: String = "",
    unpaidInvoices: List<InvoiceEntity> = emptyList(),
    initialInvoiceId: Long? = null,
    onDismiss: () -> Unit,
    onConfirm: (amount: Double, paymentMode: String, notes: String, selectedInvoice: InvoiceEntity?) -> Unit,
    onConfirmWithAllocations: ((amount: Double, paymentMode: String, notes: String, selectedInvoice: InvoiceEntity?, allocations: List<ApiPaymentAllocationItemDto>?) -> Unit)? = null,
    onConfirmPayment: ((PaymentInDraft) -> Unit)? = null
) {
    val container = LocalChopdaContainer.current
    val haptic = LocalHapticFeedback.current

    // Sort open bills oldest-first (Water Bucket FIFO)
    val validInvoices = remember(unpaidInvoices) {
        PaymentFifoUtils.sortInvoicesForFifo(unpaidInvoices)
    }
    val totalOpenDue = remember(validInvoices) {
        round2(validInvoices.sumOf { max(0.0, it.balanceDue) })
    }

    // Default to pinned invoice when opened from a specific bill; otherwise Multi-Bill Checklist
    var selectedInvoice by remember(initialInvoiceId, validInvoices) {
        mutableStateOf(
            if (initialInvoiceId != null) validInvoices.firstOrNull { it.id == initialInvoiceId } else null
        )
    }
    var isMultiBillMode by remember(initialInvoiceId, validInvoices.size) {
        mutableStateOf(isJama && initialInvoiceId == null && validInvoices.size > 1)
    }
    var isCustomAllocation by remember { mutableStateOf(false) }
    var showAllocationSheet by remember { mutableStateOf(false) }

    val allocatedMap = remember { mutableStateMapOf<Long, Double>() }
    val selectedInvoiceIds = remember { mutableStateMapOf<Long, Boolean>() }

    val initialAmtStr = remember(initialInvoiceId, validInvoices) {
        val inv = if (initialInvoiceId != null) validInvoices.firstOrNull { it.id == initialInvoiceId } else null
        when {
            inv != null -> fmtNum(inv.balanceDue)
            isJama && totalOpenDue > 0.0 -> fmtNum(totalOpenDue)
            else -> ""
        }
    }
    var amountText by remember { mutableStateOf(initialAmtStr) }
    var selectedMode by remember { mutableStateOf(if (isJama) "UPI" else "Cash") }
    var notesText by remember { mutableStateOf("") }
    var referenceNoText by remember { mutableStateOf("") }
    var receiptNumberText by remember { mutableStateOf("") }
    var paymentDateMs by remember { mutableStateOf(currentEpochMillis()) }
    var showDatePicker by remember { mutableStateOf(false) }

    // Treasury Accounts (Deposit To)
    var treasuryAccounts by remember { mutableStateOf<List<ApiTreasuryAccountDto>>(emptyList()) }
    var selectedTreasuryId by remember { mutableStateOf<Long?>(null) }
    var treasuryExpanded by remember { mutableStateOf(false) }

    // WhatsApp receipt toggle
    var sendWhatsApp by remember { mutableStateOf(false) }

    var amountError by remember { mutableStateOf<String?>(null) }
    var invoiceDropdownExpanded by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }

    // Helper: apply Water Bucket FIFO across validInvoices
    fun applyAutoFifo(totalCash: Double) {
        val res = PaymentFifoUtils.autoSelectAndAllocateFifo(
            totalCash = totalCash,
            invoices = validInvoices,
            requireServerOrderId = true
        )
        allocatedMap.clear()
        selectedInvoiceIds.clear()
        validInvoices.forEach { inv ->
            val v = res.allocations[inv.id] ?: 0.0
            if (res.selectedInvoiceIds.contains(inv.id) && v > 0.0) {
                selectedInvoiceIds[inv.id] = true
                allocatedMap[inv.id] = v
            }
        }
        isCustomAllocation = false
    }

    // Seed initial Auto-FIFO allocations on mount when opening in multi-bill mode
    LaunchedEffect(isMultiBillMode, validInvoices) {
        if (isJama && isMultiBillMode && allocatedMap.isEmpty()) {
            val amt = amountText.toDoubleOrNull() ?: 0.0
            if (amt > 0.0) applyAutoFifo(amt)
        }
    }

    // Fetch next receipt number & treasury accounts in background (graceful offline fallback)
    LaunchedEffect(isJama) {
        if (!isJama) return@LaunchedEffect
        val repo = container.customerRepository
        runCatching {
            repo.getNextReceiptNumber()?.let { next ->
                if (receiptNumberText.isBlank()) receiptNumberText = next
            }
        }
        runCatching {
            val accs = repo.getTreasuryAccounts()
            if (accs.isNotEmpty()) {
                treasuryAccounts = accs
                val modeFiltered = PaymentFifoUtils.filterTreasuryAccountsForMode(accs, modeApiValue(selectedMode))
                selectedTreasuryId = (modeFiltered.firstOrNull { it.isDefault } ?: modeFiltered.firstOrNull())?.id
            }
        }
    }

    val visibleTreasuryAccounts = remember(treasuryAccounts, selectedMode) {
        PaymentFifoUtils.filterTreasuryAccountsForMode(treasuryAccounts, modeApiValue(selectedMode))
    }

    val primaryColor = if (isJama) EmeraldJama else RubyUdhar
    val primaryInk = if (isJama) EmeraldJamaInk else RubyUdharInk
    val titleText = if (isJama) "Record Payment In" else "Payment Out (Give)"
    val subText = if (isJama) "Party: $partyName" else "Give credit to $partyName"
    val modes = if (isJama) listOf("UPI", "Cash", "Bank", "Cheque") else listOf("Cash", "UPI", "Bank", "Cheque")

    val currentAmount = amountText.toDoubleOrNull() ?: 0.0
    val totalAllocated = if (isJama && isMultiBillMode && validInvoices.size > 1) {
        round2(allocatedMap.entries.filter { selectedInvoiceIds[it.key] == true }.sumOf { it.value })
    } else 0.0
    val activeSelectedCount = if (isJama && isMultiBillMode) {
        selectedInvoiceIds.count { it.value }
    } else 0
    val isOverAllocated = isJama && isMultiBillMode && totalAllocated > currentAmount + 0.01
    val unallocatedAdvance = max(0.0, round2(currentAmount - totalAllocated))

    // Pre-invoice payment date validation guard
    val paymentIsoDate = remember(paymentDateMs) { platformFormatDate(paymentDateMs, "yyyy-MM-dd") }
    val dateConflictInvoice = remember(
        paymentIsoDate,
        isMultiBillMode,
        selectedInvoice,
        validInvoices,
        selectedInvoiceIds.toMap(),
        allocatedMap.toMap()
    ) {
        if (!isJama) return@remember null
        val checkList = when {
            isMultiBillMode -> validInvoices.filter {
                selectedInvoiceIds[it.id] == true && ((allocatedMap[it.id] ?: 0.0) > 0.0)
            }
            selectedInvoice != null -> listOf(selectedInvoice!!)
            else -> emptyList()
        }
        checkList.firstOrNull { inv ->
            val invDateIso = platformFormatDate(inv.createdAt, "yyyy-MM-dd")
            paymentIsoDate < invDateIso
        }
    }

    val hasUnsavedChanges = !isSaving && (
        amountText != initialAmtStr ||
            notesText.isNotBlank() ||
            referenceNoText.isNotBlank()
        )

    // Date Picker Dialog
    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = paymentDateMs)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { paymentDateMs = it }
                    showDatePicker = false
                }) { Text("Save", color = BrandPrimaryBlue, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel", color = TextMuted) }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    // Dedicated Second Bottom Sheet: Compact Single-Line Invoice Allocation
    if (showAllocationSheet && isJama && validInvoices.size > 1) {
        InvoiceAllocationSheet(
            invoices = validInvoices,
            totalCashReceived = currentAmount,
            selectedInvoiceIds = selectedInvoiceIds,
            allocatedMap = allocatedMap,
            onAutoFifo = { applyAutoFifo(currentAmount) },
            onSelectAll = {
                val eligibleIds = validInvoices
                    .filter { (it.serverOrderId ?: 0L) > 0L }
                    .map { it.id }
                    .toSet()
                val allocs = PaymentFifoUtils.calculateFifoAllocations(
                    totalCash = currentAmount,
                    checkedIds = eligibleIds,
                    invoices = validInvoices,
                    requireServerOrderId = true
                )
                selectedInvoiceIds.clear()
                allocatedMap.clear()
                eligibleIds.forEach { id ->
                    selectedInvoiceIds[id] = true
                    allocatedMap[id] = allocs[id] ?: 0.0
                }
                isCustomAllocation = true
            },
            onClearAll = {
                selectedInvoiceIds.clear()
                allocatedMap.clear()
                isCustomAllocation = true
            },
            onToggleInvoice = { inv, checked ->
                val nextSet = selectedInvoiceIds.entries
                    .filter { it.value }
                    .map { it.key }
                    .toMutableSet()
                if (checked) nextSet.add(inv.id) else nextSet.remove(inv.id)
                val recalc = PaymentFifoUtils.calculateFifoAllocations(
                    totalCash = currentAmount,
                    checkedIds = nextSet,
                    invoices = validInvoices,
                    requireServerOrderId = true
                )
                selectedInvoiceIds[inv.id] = checked
                nextSet.forEach { id -> allocatedMap[id] = recalc[id] ?: 0.0 }
                if (!checked) allocatedMap[inv.id] = 0.0
                isCustomAllocation = true
            },
            onAmountChange = { inv, newVal ->
                val clamped = min(max(0.0, newVal), inv.balanceDue)
                selectedInvoiceIds[inv.id] = clamped > 0.0
                allocatedMap[inv.id] = clamped
                isCustomAllocation = true
            },
            onFillFull = { inv ->
                selectedInvoiceIds[inv.id] = true
                allocatedMap[inv.id] = inv.balanceDue
                val sum = allocatedMap.entries
                    .filter { selectedInvoiceIds[it.key] == true }
                    .sumOf { it.value }
                if (sum > currentAmount) amountText = fmtNum(sum)
                isCustomAllocation = true
            },
            onDismiss = { showAllocationSheet = false }
        )
    }

    fun submitPayment() {
        if (isSaving) return
        val amt = amountText.toDoubleOrNull()
        if (amt == null || amt <= 0.0) {
            amountError = "Enter a valid amount greater than ₹0"
            return
        }
        if (dateConflictInvoice != null) {
            amountError = "Payment date cannot be earlier than ${dateConflictInvoice.invoiceNumber} date"
            return
        }
        if (isOverAllocated) {
            amountError = "Allocated (₹${platformFormatDecimal(totalAllocated, 2)}) exceeds payment (₹${platformFormatDecimal(amt, 2)})"
            return
        }
        isSaving = true
        runCatching { haptic.performHapticFeedback(HapticFeedbackType.LongPress) }

        val modeApi = modeApiValue(selectedMode)
        val cleanReceipt = receiptNumberText.trim().takeIf { it.isNotBlank() }
        val cleanRef = referenceNoText.trim().takeIf { it.isNotBlank() }
        val cleanNotes = notesText.trim()

        val allocationsPayload: List<ApiPaymentAllocationItemDto>? = when {
            !isJama -> null
            isMultiBillMode && validInvoices.size > 1 -> validInvoices.mapNotNull { inv ->
                val srvId = inv.serverOrderId?.takeIf { it > 0L }
                val take = allocatedMap[inv.id] ?: 0.0
                if (selectedInvoiceIds[inv.id] == true && srvId != null && take > 0.0) {
                    ApiPaymentAllocationItemDto(orderId = srvId, amount = round2(take))
                } else null
            }
            selectedInvoice != null -> {
                val srvId = selectedInvoice!!.serverOrderId?.takeIf { it > 0L }
                if (srvId != null) {
                    val due = max(0.0, selectedInvoice!!.balanceDue)
                    listOf(
                        ApiPaymentAllocationItemDto(
                            orderId = srvId,
                            amount = round2(min(amt, due)),
                            tdsAmount = 0.0
                        )
                    )
                } else null
            }
            else -> emptyList() // Explicit 100% general advance
        }

        val draft = PaymentInDraft(
            amount = round2(amt),
            paymentMode = modeApi,
            notes = cleanNotes,
            selectedInvoice = if (isMultiBillMode) null else selectedInvoice,
            allocations = allocationsPayload,
            receiptNumber = cleanReceipt,
            referenceNo = cleanRef,
            treasuryAccountId = selectedTreasuryId,
            tdsAmount = 0.0,
            paidAtIso = paymentIsoDate,
            paidAtEpochMs = paymentDateMs,
            sendWhatsApp = sendWhatsApp
        )

        when {
            onConfirmPayment != null -> onConfirmPayment(draft)
            onConfirmWithAllocations != null -> onConfirmWithAllocations(
                draft.amount,
                draft.paymentMode,
                draft.notes,
                draft.selectedInvoice,
                draft.allocations
            )
            else -> onConfirm(
                draft.amount,
                draft.paymentMode,
                draft.notes,
                draft.selectedInvoice
            )
        }
    }

    ChopdaModalDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        title = titleText,
        subtitle = subText,
        icon = if (isJama) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward,
        iconTint = primaryInk,
        widthFraction = 1f,
        maxHeightFraction = 0.92f,
        scrollable = true,
        isBottomSheet = true,
        hasUnsavedChanges = hasUnsavedChanges,
        buttons = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Compact 3-stat Settlement Summary Strip
                if (isJama && currentAmount > 0.0) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SummaryPill(
                            label = "RECEIVED",
                            value = "₹${platformFormatDecimal(currentAmount, 2)}",
                            bg = ChopdaSurfaceVariant,
                            border = ChopdaBorder,
                            ink = TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        if (isMultiBillMode && validInvoices.size > 1) {
                            SummaryPill(
                                label = "SETTLED ($activeSelectedCount)",
                                value = "−₹${platformFormatDecimal(totalAllocated, 2)}",
                                bg = if (isOverAllocated) RubyUdharBg else EmeraldJamaBg,
                                border = if (isOverAllocated) RubyUdharBorder else EmeraldJamaBorder,
                                ink = if (isOverAllocated) RubyUdharInk else EmeraldJamaInk,
                                modifier = Modifier.weight(1f)
                            )
                            SummaryPill(
                                label = if (unallocatedAdvance > 0.01) "ADVANCE" else "BALANCE",
                                value = "₹${platformFormatDecimal(unallocatedAdvance, 2)}",
                                bg = if (unallocatedAdvance > 0.01) BrandAccentSoft else ChopdaSurfaceVariant,
                                border = if (unallocatedAdvance > 0.01) BrandPrimaryBlueBorder else ChopdaBorder,
                                ink = if (unallocatedAdvance > 0.01) BrandPrimaryBlueInk else TextMuted,
                                modifier = Modifier.weight(1f)
                            )
                        } else if (selectedInvoice != null) {
                            val due = selectedInvoice!!.balanceDue
                            val excess = max(0.0, round2(currentAmount - due))
                            SummaryPill(
                                label = if (excess > 0.01) "EXCESS → ADV" else "REMAINING",
                                value = "₹${platformFormatDecimal(if (excess > 0.01) excess else max(0.0, due - currentAmount), 2)}",
                                bg = if (excess > 0.01) BrandAccentSoft else ChopdaSurfaceVariant,
                                border = if (excess > 0.01) BrandPrimaryBlueBorder else ChopdaBorder,
                                ink = if (excess > 0.01) BrandPrimaryBlueInk else TextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                val ctaLabel = when {
                    !isJama -> "Confirm − Give"
                    dateConflictInvoice != null -> "Date Before Invoice Date"
                    isMultiBillMode && activeSelectedCount > 0 && unallocatedAdvance > 0.01 ->
                        "Save & Settle $activeSelectedCount Bills (+₹${fmtNum(unallocatedAdvance)} Adv)"
                    isMultiBillMode && activeSelectedCount > 0 ->
                        "Save & Settle $activeSelectedCount Bill${if (activeSelectedCount > 1) "s" else ""}"
                    isMultiBillMode -> "Save as General Advance"
                    selectedInvoice != null && currentAmount > selectedInvoice!!.balanceDue + 0.01 ->
                        "Save & Settle (+₹${fmtNum(currentAmount - selectedInvoice!!.balanceDue)} Adv)"
                    selectedInvoice != null -> "Save Payment for ${selectedInvoice!!.invoiceNumber}"
                    else -> "Save Payment In"
                }

                Button(
                    onClick = { submitPayment() },
                    enabled = !isSaving && dateConflictInvoice == null && !isOverAllocated,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = primaryColor,
                        disabledContainerColor = primaryColor.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.AccountBalanceWallet,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = ctaLabel,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Context Badges: Outstanding Bills + Live Receipt #
            if (isJama) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(BrandAccentSoft)
                            .border(1.dp, BrandPrimaryBlueBorder, CircleShape)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${validInvoices.size} unpaid bill${if (validInvoices.size == 1) "" else "s"}" +
                                if (totalOpenDue > 0.0) " · Due ₹${fmtNum(totalOpenDue)}" else "",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = BrandPrimaryBlueInk,
                            style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                        )
                    }
                    if (receiptNumberText.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(ChopdaSurfaceVariant)
                                .border(1.dp, ChopdaBorder, CircleShape)
                                .padding(horizontal = 9.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "#$receiptNumberText",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextMuted,
                                style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                            )
                        }
                    }
                }
            }

            // Hero Amount Input (sleek 52dp single-line container) + 1-tap Full Due chip
            Column(modifier = Modifier.fillMaxWidth()) {
                val quickFillDue = when {
                    selectedInvoice != null && !isMultiBillMode -> selectedInvoice!!.balanceDue
                    totalOpenDue > 0.0 -> totalOpenDue
                    else -> 0.0
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isJama) "AMOUNT RECEIVED (₹) *" else "AMOUNT GIVEN (₹) *",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSubtle,
                        letterSpacing = 0.5.sp
                    )
                    if (isJama && quickFillDue > 0.0) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(BrandAccentSoft)
                                .border(1.dp, BrandPrimaryBlueBorder, CircleShape)
                                .clickable {
                                    amountText = fmtNum(quickFillDue)
                                    amountError = null
                                    if (isMultiBillMode) applyAutoFifo(quickFillDue)
                                }
                                .padding(horizontal = 9.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Full Due: ₹${fmtNum(quickFillDue)}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandPrimaryBlueInk,
                                style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ChopdaSurface)
                        .border(
                            width = 1.5.dp,
                            color = if (amountError != null) RubyUdhar else primaryColor.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "₹",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryInk
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    BasicTextField(
                        value = amountText,
                        onValueChange = { raw ->
                            val filtered = raw.filter { ch -> ch.isDigit() || ch == '.' }
                            amountText = filtered
                            amountError = null
                            if (isJama && isMultiBillMode) {
                                applyAutoFifo(filtered.toDoubleOrNull() ?: 0.0)
                            }
                        },
                        singleLine = true,
                        cursorBrush = SolidColor(primaryColor),
                        textStyle = TextStyle(
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary,
                            fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                        ),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier.weight(1f),
                        decorationBox = { inner ->
                            Box(contentAlignment = Alignment.CenterStart) {
                                if (amountText.isEmpty()) {
                                    Text(
                                        text = "0.00",
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextSubtle.copy(alpha = 0.6f)
                                    )
                                }
                                inner()
                            }
                        }
                    )
                }
                if (amountError != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(amountError!!, color = RubyUdharInk, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                }
            }

            // Date Conflict Warning Banner
            if (dateConflictInvoice != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(RubyUdharBg)
                        .border(1.dp, RubyUdharBorder, RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.WarningAmber,
                        contentDescription = null,
                        tint = RubyUdharInk,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Date ($paymentIsoDate) is earlier than ${dateConflictInvoice.invoiceNumber} (${platformFormatDate(dateConflictInvoice.createdAt, "yyyy-MM-dd")}).",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = RubyUdharInk
                    )
                }
            }

            // SETTLE AGAINST (Compact Summary Row -> Opens dedicated Allocation Sheet for Multi-Bill)
            if (isJama && validInvoices.isNotEmpty()) {
                if (isMultiBillMode && validInvoices.size > 1) {
                    val strategyLabel = when {
                        activeSelectedCount == 0 -> "General Advance (On-Account)"
                        isCustomAllocation -> "Custom Split · $activeSelectedCount of ${validInvoices.size} bills"
                        else -> "Auto-FIFO · $activeSelectedCount of ${validInvoices.size} bills"
                    }
                    val subSummary = when {
                        activeSelectedCount == 0 -> "Tap to pick specific invoices"
                        isOverAllocated -> "Over-allocated by ₹${fmtNum(totalAllocated - currentAmount)}"
                        unallocatedAdvance > 0.01 -> "₹${fmtNum(totalAllocated)} settled · ₹${fmtNum(unallocatedAdvance)} advance"
                        else -> "₹${fmtNum(totalAllocated)} allocated oldest-first"
                    }
                    val cardBg = when {
                        isOverAllocated -> RubyUdharBg
                        activeSelectedCount > 0 -> EmeraldJamaBg.copy(alpha = 0.65f)
                        else -> ChopdaSurfaceVariant.copy(alpha = 0.55f)
                    }
                    val cardBorder = when {
                        isOverAllocated -> RubyUdharBorder
                        activeSelectedCount > 0 -> EmeraldJamaBorder
                        else -> ChopdaBorder
                    }
                    val accentInk = when {
                        isOverAllocated -> RubyUdharInk
                        activeSelectedCount > 0 -> EmeraldJamaInk
                        else -> BrandPrimaryBlueInk
                    }

                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "SETTLE AGAINST",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSubtle,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(5.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(cardBg)
                                .border(1.dp, cardBorder, RoundedCornerShape(16.dp))
                                .clickable { showAllocationSheet = true }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(ChopdaSurface)
                                        .border(1.dp, cardBorder, RoundedCornerShape(8.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (activeSelectedCount > 0 && !isCustomAllocation) Icons.Default.Bolt else Icons.Default.Receipt,
                                        contentDescription = null,
                                        tint = accentInk,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = strategyLabel,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = subSummary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = if (isOverAllocated) RubyUdharInk else TextMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(ChopdaSurface)
                                    .border(1.dp, cardBorder, RoundedCornerShape(7.dp))
                                    .padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "Edit",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = accentInk
                                )
                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = null,
                                    tint = accentInk,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                } else {
                    // Single Bill Selector / Pinned Invoice Breakdown
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "SETTLE AGAINST BILL",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextSubtle,
                                letterSpacing = 0.5.sp
                            )
                            if (validInvoices.size > 1) {
                                Text(
                                    text = "Split across ${validInvoices.size} bills",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BrandPrimaryBlueInk,
                                    modifier = Modifier.clickable {
                                        isMultiBillMode = true
                                        selectedInvoice = null
                                        applyAutoFifo(currentAmount)
                                        showAllocationSheet = true
                                    }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(5.dp))
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(FieldHeight)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(ChopdaSurfaceVariant.copy(alpha = 0.5f))
                                    .border(
                                        1.dp,
                                        if (selectedInvoice != null) BrandPrimaryBlueBorder else ChopdaBorder,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable { invoiceDropdownExpanded = true }
                                    .padding(horizontal = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Receipt,
                                        contentDescription = null,
                                        tint = if (selectedInvoice != null) BrandPrimaryBlueInk else TextSubtle,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = selectedInvoice?.let { "${it.invoiceNumber} · Due ₹${fmtNum(it.balanceDue)}" }
                                            ?: "General Advance / On-Account",
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.5.sp,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = TextMuted)
                            }
                            DropdownMenu(
                                expanded = invoiceDropdownExpanded,
                                onDismissRequest = { invoiceDropdownExpanded = false },
                                modifier = Modifier.fillMaxWidth(0.86f)
                            ) {
                                DropdownMenuItem(
                                    text = { Text("General Advance / On-Account", fontWeight = FontWeight.SemiBold, color = TextPrimary) },
                                    onClick = {
                                        selectedInvoice = null
                                        invoiceDropdownExpanded = false
                                    }
                                )
                                HorizontalDivider(color = ChopdaBorder)
                                validInvoices.forEach { inv ->
                                    DropdownMenuItem(
                                        text = {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(inv.invoiceNumber, fontWeight = FontWeight.Bold, color = TextPrimary)
                                                Text("Due ₹${fmtNum(inv.balanceDue)}", fontWeight = FontWeight.Bold, color = RubyUdharInk, fontSize = 12.sp)
                                            }
                                        },
                                        onClick = {
                                            selectedInvoice = inv
                                            amountText = fmtNum(inv.balanceDue)
                                            amountError = null
                                            invoiceDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Payment Mode Segmented Control
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "PAYMENT MODE",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSubtle,
                    letterSpacing = 0.5.sp,
                    modifier = Modifier.padding(bottom = 5.dp)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .background(ChopdaSurfaceVariant)
                        .border(1.dp, ChopdaBorder, CircleShape)
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    modes.forEach { mode ->
                        val isSelected = selectedMode == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(if (isSelected) primaryColor else Color.Transparent)
                                .clickable {
                                    selectedMode = mode
                                    if (treasuryAccounts.isNotEmpty()) {
                                        val filtered = PaymentFifoUtils.filterTreasuryAccountsForMode(
                                            treasuryAccounts,
                                            modeApiValue(mode)
                                        )
                                        if (filtered.none { it.id == selectedTreasuryId }) {
                                            selectedTreasuryId = (filtered.firstOrNull { it.isDefault } ?: filtered.firstOrNull())?.id
                                        }
                                    }
                                }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = mode,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else TextPrimary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            // Metadata Row: Payment Date & Receipt # (exact matching 44.dp height!)
            if (isJama) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("PAYMENT DATE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextSubtle, letterSpacing = 0.5.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(FieldHeight)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (dateConflictInvoice != null) RubyUdharBg else ChopdaSurfaceVariant.copy(alpha = 0.45f))
                                .border(1.dp, if (dateConflictInvoice != null) RubyUdharBorder else ChopdaBorder, RoundedCornerShape(10.dp))
                                .clickable { showDatePicker = true }
                                .padding(horizontal = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Icon(Icons.Default.CalendarToday, contentDescription = null, tint = TextMuted, modifier = Modifier.size(14.dp))
                            Text(
                                text = platformFormatDate(paymentDateMs, "dd MMM yyyy"),
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary,
                                maxLines = 1
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("RECEIPT #", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextSubtle, letterSpacing = 0.5.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        CompactTextField(
                            value = receiptNumberText,
                            onValueChange = { receiptNumberText = it },
                            placeholder = "Auto"
                        )
                    }
                }

                // Deposit To (Cash & Bank Treasury Account)
                if (visibleTreasuryAccounts.isNotEmpty()) {
                    val activeAcc = visibleTreasuryAccounts.firstOrNull { it.id == selectedTreasuryId }
                        ?: visibleTreasuryAccounts.first()
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text("DEPOSIT TO (CASH & BANK)", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextSubtle, letterSpacing = 0.5.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(FieldHeight)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(ChopdaSurfaceVariant.copy(alpha = 0.45f))
                                    .border(1.dp, ChopdaBorder, RoundedCornerShape(10.dp))
                                    .clickable { treasuryExpanded = true }
                                    .padding(horizontal = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${activeAcc.accountName} (₹${fmtNum(activeAcc.currentBalance)})",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = TextMuted)
                            }
                            DropdownMenu(
                                expanded = treasuryExpanded,
                                onDismissRequest = { treasuryExpanded = false }
                            ) {
                                visibleTreasuryAccounts.forEach { acc ->
                                    DropdownMenuItem(
                                        text = { Text("${acc.accountName} · ₹${fmtNum(acc.currentBalance)}", color = TextPrimary) },
                                        onClick = {
                                            selectedTreasuryId = acc.id
                                            treasuryExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // Reference / UTR + Notes side-by-side compact row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(refLabelForMode(selectedMode), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextSubtle, letterSpacing = 0.4.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(modifier = Modifier.height(4.dp))
                        CompactTextField(
                            value = referenceNoText,
                            onValueChange = { referenceNoText = it },
                            placeholder = "e.g. 629103829102"
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("NOTES (OPTIONAL)", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextSubtle, letterSpacing = 0.4.sp, maxLines = 1)
                        Spacer(modifier = Modifier.height(4.dp))
                        CompactTextField(
                            value = notesText,
                            onValueChange = { notesText = it },
                            placeholder = "Remarks",
                            imeAction = ImeAction.Done
                        )
                    }
                }
            } else {
                // Payment Out Notes
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("NOTES / REMARKS (OPTIONAL)", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextSubtle, letterSpacing = 0.4.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    CompactTextField(
                        value = notesText,
                        onValueChange = { notesText = it },
                        placeholder = "e.g. Paid via Cash",
                        imeAction = ImeAction.Done
                    )
                }
            }

            // WhatsApp Receipt Toggle (compact single row)
            if (isJama && partyPhone.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (sendWhatsApp) EmeraldJamaBg else ChopdaSurfaceVariant.copy(alpha = 0.4f))
                        .border(1.dp, if (sendWhatsApp) EmeraldJamaBorder else ChopdaBorder, RoundedCornerShape(10.dp))
                        .clickable { sendWhatsApp = !sendWhatsApp }
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "WhatsApp Receipt",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (sendWhatsApp) EmeraldJamaInk else TextPrimary
                        )
                        Text(
                            text = "Send receipt to $partyPhone",
                            fontSize = 10.5.sp,
                            color = TextSubtle
                        )
                    }
                    Switch(
                        checked = sendWhatsApp,
                        onCheckedChange = { sendWhatsApp = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = EmeraldJama)
                    )
                }
            }
        }
    }
}

/**
 * Dedicated second bottom sheet for ultra-compact, single-line-per-invoice allocation.
 */
@Composable
private fun InvoiceAllocationSheet(
    invoices: List<InvoiceEntity>,
    totalCashReceived: Double,
    selectedInvoiceIds: Map<Long, Boolean>,
    allocatedMap: Map<Long, Double>,
    onAutoFifo: () -> Unit,
    onSelectAll: () -> Unit,
    onClearAll: () -> Unit,
    onToggleInvoice: (InvoiceEntity, Boolean) -> Unit,
    onAmountChange: (InvoiceEntity, Double) -> Unit,
    onFillFull: (InvoiceEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val selectedCount = selectedInvoiceIds.count { it.value }
    val totalAllocated = round2(allocatedMap.entries.filter { selectedInvoiceIds[it.key] == true }.sumOf { it.value })
    val diff = round2(totalCashReceived - totalAllocated)
    val isOver = diff < -0.01

    ChopdaModalDialog(
        onDismissRequest = onDismiss,
        title = "Settle Against Invoices",
        subtitle = "Received ₹${fmtNum(totalCashReceived)} · oldest due first",
        icon = Icons.Default.Receipt,
        iconTint = EmeraldJamaInk,
        widthFraction = 1f,
        maxHeightFraction = 0.85f,
        scrollable = true,
        isBottomSheet = true,
        buttons = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(9.dp))
                        .background(if (isOver) RubyUdharBg else ChopdaSurfaceVariant)
                        .border(1.dp, if (isOver) RubyUdharBorder else ChopdaBorder, RoundedCornerShape(9.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Allocated ($selectedCount/${invoices.size})",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isOver) RubyUdharInk else TextMuted
                    )
                    Text(
                        text = when {
                            isOver -> "₹${fmtNum(totalAllocated)} (Over ₹${fmtNum(-diff)})"
                            diff > 0.01 -> "₹${fmtNum(totalAllocated)} · +₹${fmtNum(diff)} Adv"
                            else -> "₹${fmtNum(totalAllocated)} · Exact"
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = when {
                            isOver -> RubyUdharInk
                            diff > 0.01 -> BrandPrimaryBlueInk
                            else -> EmeraldJamaInk
                        }
                    )
                }
                Button(
                    onClick = onDismiss,
                    enabled = !isOver,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldJama,
                        disabledContainerColor = EmeraldJama.copy(alpha = 0.4f)
                    ),
                    modifier = Modifier.fillMaxWidth().height(46.dp)
                ) {
                    Text(
                        text = if (isOver) "Fix Over-Allocation" else "Done ($selectedCount Selected)",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Toolbar: Auto-FIFO | Select All | Clear (Adv)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ActionChip(
                    label = "Auto-FIFO",
                    icon = Icons.Default.Bolt,
                    bg = EmeraldJamaBg,
                    border = EmeraldJamaBorder,
                    ink = EmeraldJamaInk,
                    onClick = onAutoFifo
                )
                ActionChip(
                    label = "Select All",
                    bg = ChopdaSurfaceVariant,
                    border = ChopdaBorder,
                    ink = TextPrimary,
                    onClick = onSelectAll
                )
                ActionChip(
                    label = "Clear (Adv)",
                    bg = ChopdaSurfaceVariant,
                    border = ChopdaBorder,
                    ink = TextMuted,
                    onClick = onClearAll
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Table Container with single-line rows separated by hairline dividers
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, ChopdaBorder, RoundedCornerShape(16.dp))
                    .background(ChopdaSurface)
            ) {
                // Micro Column Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ChopdaSurfaceVariant)
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "INVOICE & DUE",
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSubtle,
                        letterSpacing = 0.5.sp,
                        modifier = Modifier.weight(1f).padding(start = 28.dp)
                    )
                    Text(
                        text = "SETTLE (₹)",
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSubtle,
                        letterSpacing = 0.5.sp,
                        textAlign = TextAlign.End,
                        modifier = Modifier.width(126.dp)
                    )
                }

                HorizontalDivider(color = ChopdaBorder)

                invoices.forEachIndexed { idx, inv ->
                    val isSynced = (inv.serverOrderId ?: 0L) > 0L
                    val isChecked = selectedInvoiceIds[inv.id] == true && isSynced
                    val allocVal = allocatedMap[inv.id] ?: 0.0
                    val isFullCleared = isChecked && allocVal >= inv.balanceDue - 0.01
                    val isPartial = isChecked && allocVal > 0.0 && !isFullCleared

                    val rowBg = when {
                        isFullCleared -> EmeraldJamaBg.copy(alpha = 0.35f)
                        isPartial -> WarningAmberBg.copy(alpha = 0.35f)
                        else -> ChopdaSurface
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(rowBg)
                            .clickable(enabled = isSynced) { onToggleInvoice(inv, !isChecked) }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Compact 20dp checkbox
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(
                                    when {
                                        !isSynced -> ChopdaSurfaceVariant
                                        isChecked -> EmeraldJama
                                        else -> ChopdaSurface
                                    }
                                )
                                .border(
                                    width = 1.5.dp,
                                    color = when {
                                        !isSynced -> ChopdaBorder
                                        isChecked -> EmeraldJama
                                        else -> TextSubtle
                                    },
                                    shape = RoundedCornerShape(5.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isChecked) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }

                        // Invoice # + tiny rank tag + due sub-line
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = inv.invoiceNumber,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSynced) TextPrimary else TextSubtle,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (idx == 0) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(WarningAmberBg)
                                            .padding(horizontal = 4.dp, vertical = 1.dp)
                                    ) {
                                        Text(
                                            text = "#1",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = WarningAmberInk
                                        )
                                    }
                                }
                            }
                            Text(
                                text = if (isSynced) {
                                    "${platformFormatDate(inv.createdAt, "dd MMM")} · ₹${fmtNum(inv.balanceDue)}"
                                } else {
                                    "Pending sync"
                                },
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (isSynced) RubyUdharInk else TextSubtle,
                                maxLines = 1
                            )
                        }

                        // Single-line compact inline input box + Full chip
                        if (isSynced) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .width(86.dp)
                                        .height(32.dp)
                                        .clip(RoundedCornerShape(7.dp))
                                        .background(ChopdaSurface)
                                        .border(
                                            width = 1.dp,
                                            color = when {
                                                isFullCleared -> EmeraldJamaBorder
                                                isPartial -> WarningAmberBorder
                                                else -> ChopdaBorder
                                            },
                                            shape = RoundedCornerShape(7.dp)
                                        )
                                        .padding(horizontal = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("₹", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = TextMuted)
                                    BasicTextField(
                                        value = if (allocVal > 0.0) fmtNum(allocVal) else "",
                                        onValueChange = { raw ->
                                            val parsed = raw.filter { ch -> ch.isDigit() || ch == '.' }
                                                .toDoubleOrNull() ?: 0.0
                                            onAmountChange(inv, parsed)
                                        },
                                        singleLine = true,
                                        cursorBrush = SolidColor(EmeraldJama),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        textStyle = TextStyle(
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary,
                                            textAlign = TextAlign.End,
                                            fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                                        ),
                                        modifier = Modifier.weight(1f),
                                        decorationBox = { inner ->
                                            Box(contentAlignment = Alignment.CenterEnd) {
                                                if (allocVal <= 0.0) {
                                                    Text(
                                                        text = "0",
                                                        fontSize = 12.sp,
                                                        color = TextSubtle.copy(alpha = 0.6f)
                                                    )
                                                }
                                                inner()
                                            }
                                        }
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .height(32.dp)
                                        .clip(RoundedCornerShape(7.dp))
                                        .background(if (isFullCleared) EmeraldJamaBg else ChopdaSurfaceVariant)
                                        .border(
                                            1.dp,
                                            if (isFullCleared) EmeraldJamaBorder else ChopdaBorder,
                                            RoundedCornerShape(7.dp)
                                        )
                                        .clickable { onFillFull(inv) }
                                        .padding(horizontal = 7.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Full",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isFullCleared) EmeraldJamaInk else TextMuted
                                    )
                                }
                            }
                        }
                    }

                    if (idx < invoices.lastIndex) {
                        HorizontalDivider(color = ChopdaBorder.copy(alpha = 0.7f))
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    imeAction: ImeAction = ImeAction.Next,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(FieldHeight)
            .clip(RoundedCornerShape(10.dp))
            .background(ChopdaSurfaceVariant.copy(alpha = 0.45f))
            .border(1.dp, ChopdaBorder, RoundedCornerShape(10.dp))
            .padding(horizontal = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            cursorBrush = SolidColor(BrandPrimaryBlue),
            keyboardOptions = KeyboardOptions(imeAction = imeAction),
            textStyle = TextStyle(
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            ),
            modifier = Modifier.weight(1f),
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            fontSize = 12.sp,
                            color = TextSubtle,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    inner()
                }
            }
        )
    }
}

@Composable
private fun SummaryPill(
    label: String,
    value: String,
    bg: Color,
    border: Color,
    ink: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(8.dp))
            .padding(horizontal = 6.dp, vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = ink.copy(alpha = 0.8f),
            maxLines = 1
        )
        Text(
            text = value,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = ink,
            maxLines = 1,
            style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
        )
    }
}

@Composable
private fun ActionChip(
    label: String,
    bg: Color,
    border: Color,
    ink: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(bg)
            .border(1.dp, border, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = ink, modifier = Modifier.size(12.dp))
        }
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = ink
        )
    }
}
