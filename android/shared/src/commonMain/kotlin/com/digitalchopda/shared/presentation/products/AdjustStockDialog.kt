package com.digitalchopda.shared.presentation.products

import com.digitalchopda.shared.LocalChopdaContainer

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
import com.digitalchopda.shared.core.designsystem.DangerRed
import com.digitalchopda.shared.core.designsystem.ElevatedSlate
import com.digitalchopda.shared.core.designsystem.EmeraldJama
import com.digitalchopda.shared.core.designsystem.EmeraldJamaInk
import com.digitalchopda.shared.core.designsystem.RubyUdhar
import com.digitalchopda.shared.core.designsystem.RubyUdharInk
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextPrimary
import com.digitalchopda.shared.core.designsystem.TextSubtle
import com.digitalchopda.shared.core.designsystem.chopdaOutlinedFieldColors
import com.digitalchopda.shared.data.repository.ProductRepository
import com.digitalchopda.shared.domain.model.Product
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/**
 * Quick Stock Adjustment Dialog (Inventory Reconciliation)
 * Parity with Web Platform's AdjustStockModal.jsx
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdjustStockDialog(
    product: Product,
    productRepository: ProductRepository,
    onDismiss: () -> Unit,
    onAdjusted: () -> Unit
) {
    val container = LocalChopdaContainer.current
    val scope = rememberCoroutineScope()
    val activeCompany by remember { container.companyRepository.getActiveCompanyFlow() }
        .collectAsStateWithLifecycle(initialValue = container.companyRepository.cachedActiveCompany)
    var selectedGodownId by remember { mutableStateOf<Long?>(null) }

    var adjustmentType by remember { mutableStateOf("add") }
    var quantityText by remember { mutableStateOf("") }
    var selectedReason by remember { mutableStateOf("Supplier Delivery") }
    var customNotes by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }

    val qty = quantityText.toDoubleOrNull() ?: 0.0

    val calculatedNewStock = when (adjustmentType) {
        "add" -> product.stockQuantity + qty
        "reduce" -> (product.stockQuantity - qty).coerceAtLeast(0.0)
        "set" -> qty
        else -> product.stockQuantity
    }

    val reasonPresets = when (adjustmentType) {
        "add" -> listOf("Supplier Delivery", "Customer Return", "Inventory Found", "Other Inward / Purchase")
        "reduce" -> listOf("Damaged Goods", "Physical Theft / Loss", "Scrap / Expired", "Sample", "Internal Use")
        else -> listOf("Physical Shelf Audit", "Annual Stock Count", "Correction of Error")
    }

    val activeAccentColor = when (adjustmentType) {
        "add" -> EmeraldJama
        "reduce" -> RubyUdhar
        else -> BrandPrimaryBlue
    }

    ChopdaModalDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        title = "Adjust Stock Quantity",
        subtitle = "${product.name} • Current: ${com.digitalchopda.shared.domain.model.formatQuantity(product.stockQuantity)} ${product.unit}",
        icon = Icons.Default.Inventory,
        iconTint = activeAccentColor,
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
                    text = "Confirm Adjustment",
                    containerColor = activeAccentColor,
                    enabled = !isSaving,
                    isLoading = isSaving,
                    modifier = Modifier.weight(1.4f),
                    onClick = {
                        val parsedQty = quantityText.trim().toDoubleOrNull()
                        if (parsedQty == null || (adjustmentType == "set" && parsedQty < 0.0) || (adjustmentType != "set" && parsedQty <= 0.0)) {
                            container.feedbackDriver.showToast(
                                if (adjustmentType == "set") "Please enter a stock quantity >= 0" else "Please enter a quantity greater than 0",
                                isError = true
                            )
                            return@ChopdaModalPrimaryButton
                        }

                        scope.launch {
                            isSaving = true
                            try {
                                val res = productRepository.adjustStock(
                                    companyId = product.companyId,
                                    productId = product.id,
                                    adjustmentType = adjustmentType,
                                    quantity = qty,
                                    reason = selectedReason,
                                    notes = customNotes.ifBlank { null },
                                    godownId = if (activeCompany?.multiGodownEnabled == true) selectedGodownId else null
                                )
                                if (res.isSuccess) {
                                    container.feedbackDriver.showToast("✓ Stock updated to ${com.digitalchopda.shared.domain.model.formatQuantity(calculatedNewStock)} ${product.unit}")
                                    onAdjusted()
                                    onDismiss()
                                } else {
                                    container.feedbackDriver.showToast(
                                        com.digitalchopda.shared.util.humanizeUserError(
                                            res.exceptionOrNull()?.message,
                                            "Could not update stock. Please try again."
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
                // Adjustment Type Selector Tabs (Add / Reduce / Set)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        Triple("add", "+ Add Stock", Pair(EmeraldJama, EmeraldJamaInk)),
                        Triple("reduce", "- Reduce", Pair(RubyUdhar, RubyUdharInk)),
                        Triple("set", "= Set Exact", Pair(BrandPrimaryBlue, BrandPrimaryBlueInk))
                    ).forEach { (type, label, colorsPair) ->
                        val (accent, ink) = colorsPair
                        val isSelected = adjustmentType == type
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) accent.copy(alpha = 0.16f) else ElevatedSlate)
                                .border(
                                    1.dp,
                                    if (isSelected) accent else BorderStrokeDark,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    adjustmentType = type
                                    selectedReason = when (type) {
                                        "add" -> "Supplier Delivery"
                                        "reduce" -> "Damaged Goods"
                                        else -> "Physical Shelf Audit"
                                    }
                                }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) ink else TextMuted
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                activeCompany?.let { comp ->
                    if (comp.multiGodownEnabled) {
                        GodownSelectorStrip(
                            company = comp,
                            productRepository = productRepository,
                            label = "Target Godown",
                            selectedGodownId = selectedGodownId,
                            onSelectGodown = { selectedGodownId = it },
                            modifier = Modifier.padding(bottom = 14.dp)
                        )
                    }
                }

                // Quantity Input Field
                Text(
                    text = when (adjustmentType) {
                        "add" -> "UNITS TO ADD (+)"
                        "reduce" -> "UNITS TO REDUCE (-)"
                        else -> "NEW EXACT STOCK COUNT (=)"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextSubtle,
                        letterSpacing = 0.5.sp
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = quantityText,
                    onValueChange = { raw ->
                        val filtered = raw.filter { ch -> ch.isDigit() || ch == '.' }
                        if (filtered.count { it == '.' } <= 1) {
                            quantityText = filtered
                        }
                    },
                    placeholder = { Text("e.g. 10", color = TextMuted) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    trailingIcon = {
                        Text(
                            text = product.unit,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextMuted
                            ),
                            modifier = Modifier.padding(end = 12.dp)
                        )
                    },
                    colors = chopdaOutlinedFieldColors(accentColor = activeAccentColor),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Live Stock Tally Card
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
                                text = "CURRENT STOCK",
                                style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 9.sp)
                            )
                            Text(
                                text = "${com.digitalchopda.shared.domain.model.formatQuantity(product.stockQuantity)} ${product.unit}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = TextPrimary)
                            )
                        }

                        Text(
                            text = "➔",
                            style = MaterialTheme.typography.titleMedium.copy(color = TextMuted)
                        )

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "NEW PROJECTED STOCK",
                                style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 9.sp)
                            )
                            Text(
                                text = "${com.digitalchopda.shared.domain.model.formatQuantity(calculatedNewStock)} ${product.unit}",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    color = if (calculatedNewStock <= 0.0) DangerRed else EmeraldJamaInk
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Reason Presets
                Text(
                    text = "REASON FOR ADJUSTMENT",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextSubtle,
                        letterSpacing = 0.5.sp
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    reasonPresets.forEach { preset ->
                        val isSelected = selectedReason == preset
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) BrandPrimaryBlue.copy(alpha = 0.16f) else ElevatedSlate)
                                .border(
                                    1.dp,
                                    if (isSelected) BrandPrimaryBlue else BorderStrokeDark,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { selectedReason = preset }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = preset,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) BrandPrimaryBlueInk else TextPrimary
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Optional Notes
                Text(
                    text = "REMARKS / AUDIT NOTE (OPTIONAL)",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextSubtle,
                        letterSpacing = 0.5.sp
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = customNotes,
                    onValueChange = { customNotes = it },
                    placeholder = { Text("e.g. Shelf count verified", color = TextMuted) },
                    singleLine = true,
                    colors = chopdaOutlinedFieldColors(accentColor = activeAccentColor),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
        }
    }
}
