package com.digitalchopda.shared.presentation.party

import com.digitalchopda.shared.LocalChopdaContainer
import com.digitalchopda.shared.currentEpochMillis

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalchopda.shared.core.designsystem.BorderStrokeDark
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk
import com.digitalchopda.shared.core.designsystem.ChopdaModalDialog
import com.digitalchopda.shared.core.designsystem.ChopdaModalPrimaryButton
import com.digitalchopda.shared.core.designsystem.ChopdaModalSecondaryButton
import com.digitalchopda.shared.core.designsystem.ElevatedSlate
import com.digitalchopda.shared.core.designsystem.EmeraldJamaInk
import com.digitalchopda.shared.core.designsystem.RubyUdhar
import com.digitalchopda.shared.core.designsystem.RubyUdharInk
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextPrimary
import com.digitalchopda.shared.core.designsystem.TextSubtle
import com.digitalchopda.shared.core.designsystem.chopdaOutlinedFieldColors
import com.digitalchopda.shared.data.repository.CustomerRepository
import com.digitalchopda.shared.util.CurrencyFormatter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/**
 * 💸 Record Payment Out Dialog (Paying Supplier / Settling Debt)
 * Parity with Web Platform's RecordPaymentOutModal.jsx
 */
@Composable
fun RecordPaymentOutDialog(
    companyId: Long,
    partyId: Long,
    partyName: String,
    currentBalanceDue: Double,
    unpaidPurchases: List<com.digitalchopda.shared.domain.model.Purchase> = emptyList(),
    initialPurchaseId: Long? = null,
    customerRepository: CustomerRepository,
    onDismiss: () -> Unit,
    onPaymentRecorded: () -> Unit
) {
    val container = LocalChopdaContainer.current
    val scope = rememberCoroutineScope()

    var selectedPurchase by remember(unpaidPurchases, initialPurchaseId) {
        mutableStateOf(unpaidPurchases.firstOrNull { it.id == initialPurchaseId })
    }
    var amountText by remember(selectedPurchase) {
        mutableStateOf(
            if (selectedPurchase != null) {
                val remaining = (selectedPurchase!!.grandTotal - selectedPurchase!!.paidAmount).coerceAtLeast(0.0)
                CurrencyFormatter.formatEditableAmount(remaining)
            } else {
                CurrencyFormatter.formatEditableAmount(currentBalanceDue)
            }
        )
    }
    var selectedMode by remember { mutableStateOf("Bank") } // Bank, UPI, Cash, Cheque
    var referenceNo by remember { mutableStateOf("") }
    var notesText by remember { mutableStateOf("") }
    var paymentDateStr by remember {
        mutableStateOf(
            com.digitalchopda.shared.platformFormatDate(
                currentEpochMillis(),
                "yyyy-MM-dd"
            )
        )
    }
    var isSaving by remember { mutableStateOf(false) }
    var isExpired by remember { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(companyId) {
        isExpired = container.companyRepository.getActiveCompany()?.isExpired == true
    }

    val amount = amountText.toDoubleOrNull() ?: 0.0
    val newBalance = (currentBalanceDue - amount).coerceAtLeast(0.0)

    val modes = listOf("Bank", "UPI", "Cash", "Cheque")

    ChopdaModalDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        title = "Record Payment Out",
        subtitle = "Paying supplier: $partyName",
        icon = Icons.Default.ArrowUpward,
        iconTint = RubyUdhar,
        widthFraction = 0.94f,
        maxHeightFraction = 0.90f,
        scrollable = true,
        buttons = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ChopdaModalSecondaryButton(
                    text = "Cancel",
                    onClick = onDismiss,
                    enabled = !isSaving,
                    modifier = Modifier.weight(1f)
                )

                ChopdaModalPrimaryButton(
                    text = "Record Payment",
                    containerColor = BrandPrimaryBlue,
                    enabled = !isSaving && !isExpired,
                    isLoading = isSaving,
                    modifier = Modifier.weight(1.4f),
                    onClick = {
                        if (isExpired) {
                            container.feedbackDriver.showToast("Subscription expired. Please renew to record payments.", isError = true)
                            return@ChopdaModalPrimaryButton
                        }
                        if (amount <= 0.0) {
                            container.feedbackDriver.showToast("Please enter a valid amount")
                            return@ChopdaModalPrimaryButton
                        }

                        scope.launch {
                            isSaving = true
                            try {
                                val res = customerRepository.recordPaymentOut(
                                    companyId = companyId,
                                    partyId = partyId,
                                    amount = amount,
                                    paymentMode = selectedMode,
                                    referenceNo = referenceNo,
                                    notes = notesText,
                                    purchaseId = selectedPurchase?.id,
                                    paidAt = paymentDateStr.trim().ifBlank { null }
                                )
                                if (res.isSuccess) {
                                    val savedId = res.getOrDefault(0L)
                                    val savedStatus = if (savedId > 0L) {
                                        container.database.paymentDao().getPaymentById(savedId)?.syncStatus
                                    } else null
                                    if (savedStatus == "SYNCED") {
                                        container.feedbackDriver.showToast("✓ Payment of ${CurrencyFormatter.formatINR(amount)} recorded")
                                    } else {
                                        container.feedbackDriver.showToast("Saved offline — pending sync (${CurrencyFormatter.formatINR(amount)})")
                                    }
                                    onPaymentRecorded()
                                    onDismiss()
                                } else {
                                    container.feedbackDriver.showToast(
                                        com.digitalchopda.shared.util.humanizeUserError(
                                            res.exceptionOrNull()?.message,
                                            "Could not record payment. Please try again."
                                        ),
                                        isError = true
                                    )
                                }
                            } catch (e: CancellationException) {
                                throw e
                            } finally {
                                isSaving = false
                            }
                        }
                    }
                )
            }
        }
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
                if (isExpired) {
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        color = RubyUdhar.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, RubyUdhar.copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = "Subscription expired. Renew your plan to record new payments.",
                            color = RubyUdharInk,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
                // Current Debt Tally Banner
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = ElevatedSlate,
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderStrokeDark)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "CURRENT DEBT TO PAY",
                                style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 9.sp)
                            )
                            Text(
                                text = CurrencyFormatter.formatINR(currentBalanceDue),
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = RubyUdharInk)
                            )
                        }

                        Text(
                            text = "➔",
                            style = MaterialTheme.typography.titleMedium.copy(color = TextMuted)
                        )

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "REMAINING DEBT",
                                style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 9.sp)
                            )
                            Text(
                                text = CurrencyFormatter.formatINR(newBalance),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    color = if (newBalance <= 0.0) EmeraldJamaInk else TextPrimary
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (unpaidPurchases.isNotEmpty()) {
                    Text(
                        text = "SETTLE PURCHASE BILL (OPTIONAL)",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextSubtle,
                            letterSpacing = 0.5.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            val sel = selectedPurchase == null
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (sel) BrandPrimaryBlue.copy(alpha = 0.16f) else ElevatedSlate)
                                    .border(1.dp, if (sel) BrandPrimaryBlue else BorderStrokeDark, RoundedCornerShape(10.dp))
                                    .clickable { selectedPurchase = null }
                                    .padding(horizontal = 10.dp, vertical = 7.dp)
                            ) {
                                Text("On-Account Advance", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (sel) BrandPrimaryBlueInk else TextMuted)
                            }
                        }
                        items(unpaidPurchases, key = { it.id }) { pur ->
                            val sel = selectedPurchase?.id == pur.id
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (sel) BrandPrimaryBlue.copy(alpha = 0.16f) else ElevatedSlate)
                                    .border(1.dp, if (sel) BrandPrimaryBlue else BorderStrokeDark, RoundedCornerShape(10.dp))
                                    .clickable {
                                        selectedPurchase = pur
                                        val remaining = (pur.grandTotal - pur.paidAmount).coerceAtLeast(0.0)
                                        amountText = CurrencyFormatter.formatEditableAmount(remaining)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 7.dp)
                            ) {
                            val remaining = (pur.grandTotal - pur.paidAmount).coerceAtLeast(0.0)
                                Text(
                                    text = "${pur.purchaseNumber} (${CurrencyFormatter.formatCurrency(remaining)})",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (sel) BrandPrimaryBlueInk else TextPrimary
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }

                // Amount Field
                Text(
                    text = "AMOUNT PAID (₹)",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextSubtle,
                        letterSpacing = 0.5.sp
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    placeholder = { Text("0.00", color = TextMuted) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    leadingIcon = {
                        Text(
                            text = "₹",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = BrandPrimaryBlueInk
                            ),
                            modifier = Modifier.padding(start = 12.dp, end = 4.dp)
                        )
                    },
                    colors = chopdaOutlinedFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Payment Mode Selector
                Text(
                    text = "PAYMENT MODE",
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
                    modes.forEach { mode ->
                        val isSelected = selectedMode == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) BrandPrimaryBlue.copy(alpha = 0.16f) else ElevatedSlate)
                                .border(
                                    1.dp,
                                    if (isSelected) BrandPrimaryBlue else BorderStrokeDark,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { selectedMode = mode }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = mode,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) BrandPrimaryBlueInk else TextPrimary
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Reference / Cheque No
                Text(
                    text = "REFERENCE / UTR / CHEQUE NO (OPTIONAL)",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextSubtle,
                        letterSpacing = 0.5.sp
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = referenceNo,
                    onValueChange = { referenceNo = it },
                    placeholder = { Text("e.g. UTR-9823412 or Cheque 00213", color = TextMuted) },
                    singleLine = true,
                    colors = chopdaOutlinedFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Notes
                Text(
                    text = "REMARKS / NOTES (OPTIONAL)",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextSubtle,
                        letterSpacing = 0.5.sp
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = notesText,
                    onValueChange = { notesText = it },
                    placeholder = { Text("e.g. Cleared bill for batch 4", color = TextMuted) },
                    singleLine = true,
                    colors = chopdaOutlinedFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "PAYMENT DATE (YYYY-MM-DD)",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextSubtle,
                        letterSpacing = 0.5.sp
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = paymentDateStr,
                    onValueChange = { paymentDateStr = it.take(10) },
                    placeholder = { Text("YYYY-MM-DD", color = TextMuted) },
                    singleLine = true,
                    colors = chopdaOutlinedFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
        }
    }
}
