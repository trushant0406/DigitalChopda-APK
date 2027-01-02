package com.digitalchopda.shared.presentation.billing

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.digitalchopda.shared.core.designsystem.BrandAccentSoft
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueBorder
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk
import com.digitalchopda.shared.core.designsystem.ChopdaBorder
import com.digitalchopda.shared.core.designsystem.ChopdaLayoutTokens
import com.digitalchopda.shared.core.designsystem.ChopdaModalPrimaryButton
import com.digitalchopda.shared.core.designsystem.ChopdaSurface
import com.digitalchopda.shared.core.designsystem.ChopdaSurfaceVariant
import com.digitalchopda.shared.core.designsystem.DangerRed
import com.digitalchopda.shared.core.designsystem.FONT_FEATURE_TABULAR_NUMBERS
import com.digitalchopda.shared.core.designsystem.IconBlueBg
import com.digitalchopda.shared.core.designsystem.IconBlueInk
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextPrimary
import com.digitalchopda.shared.core.designsystem.TextSubtle
import com.digitalchopda.shared.core.designsystem.chopdaOutlinedFieldColors

private val INVOICE_PREFIX_PRESETS = listOf("INV-", "BIL-", "DC-", "GST-", "RET-")
private val INVOICE_PADDING_OPTIONS = listOf(0, 3, 4, 5, 6)

private fun formatInvoiceSequencePreview(prefix: String, nextNumber: Int, padding: Int): String {
    val cleanPrefix = prefix.trim().ifEmpty { "INV-" }
    val safeNext = nextNumber.coerceAtLeast(1)
    val numStr = if (padding > 0) {
        safeNext.toString().padStart(padding.coerceIn(1, 8), '0')
    } else {
        safeNext.toString()
    }
    return "$cleanPrefix$numStr"
}

/**
 * Shared Invoice Numbering modal supporting Auto Sequence (prefix, next number, padding)
 * and optional per-bill Manual Entry override across Settings, Voice Billing, and Create Invoice.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InvoiceNumberingModal(
    initialPrefix: String,
    initialNextNumber: Int,
    initialPadding: Int,
    currentManualNumber: String = "",
    initialIsManual: Boolean = false,
    allowManualMode: Boolean = true,
    documentLabel: String = "Sales Invoice",
    onDismiss: () -> Unit,
    onSaveAuto: (prefix: String, nextNumber: Int, padding: Int) -> Unit,
    onApplyManual: ((manualNumber: String) -> Unit)? = null,
) {
    var isManual by remember(allowManualMode, initialIsManual) {
        mutableStateOf(allowManualMode && initialIsManual)
    }
    var prefix by remember(initialPrefix) {
        mutableStateOf(initialPrefix.ifBlank { "INV-" })
    }
    var nextNumberText by remember(initialNextNumber) {
        mutableStateOf(initialNextNumber.coerceAtLeast(1).toString())
    }
    var padding by remember(initialPadding) {
        mutableIntStateOf(initialPadding.coerceIn(0, 6))
    }
    var manualNumberText by remember(currentManualNumber, initialPrefix, initialNextNumber, initialPadding) {
        mutableStateOf(
            currentManualNumber.ifBlank {
                formatInvoiceSequencePreview(initialPrefix, initialNextNumber, initialPadding)
            }
        )
    }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val parsedNext = nextNumberText.trim().toIntOrNull()?.coerceAtLeast(1) ?: 1
    val livePreview = remember(prefix, parsedNext, padding) {
        formatInvoiceSequencePreview(prefix, parsedNext, padding)
    }
    val subtitleAnnotated = remember(documentLabel) {
        buildAnnotatedString {
            append("Configure how invoice numbers are generated for ")
            withStyle(SpanStyle(color = TextPrimary, fontWeight = FontWeight.SemiBold)) {
                append(documentLabel)
            }
            append(".")
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .systemBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            val maxDialogHeight = maxHeight * 0.90f
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = maxDialogHeight)
                    .shadow(
                        elevation = 16.dp,
                        shape = RoundedCornerShape(24.dp),
                        spotColor = Color(0x280F172A)
                    )
                    .border(1.dp, ChopdaBorder, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                color = ChopdaSurface,
                tonalElevation = 0.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(ChopdaLayoutTokens.SettingsIconBoxSize)
                                    .clip(RoundedCornerShape(ChopdaLayoutTokens.SettingsIconBoxRadius))
                                    .background(IconBlueBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = null,
                                    tint = IconBlueInk,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Text(
                                text = "Invoice Numbering",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = TextSubtle,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = subtitleAnnotated,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = TextMuted
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Scrollable body so small viewports + IME never clip controls or buttons
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        if (allowManualMode) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                ModalFieldLabel("Numbering Mode")
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    ModeSelectPill(
                                        label = "Auto Sequence",
                                        selected = !isManual,
                                        onClick = {
                                            isManual = false
                                            errorMsg = null
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                    ModeSelectPill(
                                        label = "Manual Entry",
                                        selected = isManual,
                                        onClick = {
                                            isManual = true
                                            errorMsg = null
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        if (!isManual) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                ModalFieldLabel("Invoice Prefix")
                                OutlinedTextField(
                                    value = prefix,
                                    onValueChange = {
                                        prefix = it.uppercase().take(16)
                                        errorMsg = null
                                    },
                                    singleLine = true,
                                    placeholder = { Text("INV-") },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = chopdaOutlinedFieldColors(),
                                    textStyle = TextStyle(
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = TextPrimary,
                                        fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    INVOICE_PREFIX_PRESETS.forEach { preset ->
                                        val selected = prefix.trim() == preset
                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(if (selected) BrandAccentSoft else ChopdaSurfaceVariant)
                                                .border(
                                                    width = 1.dp,
                                                    color = if (selected) BrandPrimaryBlue else ChopdaBorder,
                                                    shape = CircleShape
                                                )
                                                .clickable {
                                                    prefix = preset
                                                    errorMsg = null
                                                }
                                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = preset,
                                                fontSize = 11.5.sp,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (selected) BrandPrimaryBlueInk else TextPrimary
                                            )
                                        }
                                    }
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                ModalFieldLabel("Next Starting Number")
                                OutlinedTextField(
                                    value = nextNumberText,
                                    onValueChange = { input ->
                                        nextNumberText = input.filter { it.isDigit() }.take(9)
                                        errorMsg = null
                                    },
                                    singleLine = true,
                                    placeholder = { Text("1") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = chopdaOutlinedFieldColors(),
                                    textStyle = TextStyle(
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = TextPrimary,
                                        fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                ModalFieldLabel("Zero Padding")
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    INVOICE_PADDING_OPTIONS.forEach { pad ->
                                        val selected = padding == pad
                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(if (selected) BrandPrimaryBlue else ChopdaSurfaceVariant)
                                                .border(
                                                    width = 1.dp,
                                                    color = if (selected) BrandPrimaryBlue else ChopdaBorder,
                                                    shape = CircleShape
                                                )
                                                .clickable { padding = pad }
                                                .padding(horizontal = 13.dp, vertical = 7.dp)
                                        ) {
                                            Text(
                                                text = if (pad == 0) "None" else "$pad",
                                                fontSize = 12.sp,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (selected) Color.White else TextPrimary,
                                                style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                                            )
                                        }
                                    }
                                }
                            }

                            // Soft-blue live preview pill
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = BrandAccentSoft,
                                border = BorderStroke(1.dp, BrandPrimaryBlueBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 11.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Next Invoice:",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = TextMuted
                                    )
                                    Text(
                                        text = livePreview,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = BrandPrimaryBlueInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                                    )
                                }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                ModalFieldLabel("Invoice Number")
                                OutlinedTextField(
                                    value = manualNumberText,
                                    onValueChange = {
                                        manualNumberText = it.uppercase().take(30)
                                        errorMsg = null
                                    },
                                    singleLine = true,
                                    placeholder = { Text("e.g. LB511") },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = chopdaOutlinedFieldColors(),
                                    textStyle = TextStyle(
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextPrimary,
                                        fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    text = "Must be unique for this business; overrides auto sequence for this bill only.",
                                    fontSize = 12.sp,
                                    lineHeight = 17.sp,
                                    color = TextSubtle
                                )
                            }
                        }

                        if (!errorMsg.isNullOrBlank()) {
                            Text(
                                text = errorMsg!!,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DangerRed
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Pinned Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ChopdaSurfaceVariant,
                                contentColor = TextMuted
                            ),
                            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text(
                                text = "Cancel",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                        ChopdaModalPrimaryButton(
                            text = if (isManual) "Apply Number" else "Save Settings",
                            modifier = Modifier.weight(1.15f),
                            onClick = {
                                if (isManual) {
                                    val cleanManual = manualNumberText.trim()
                                    if (cleanManual.isEmpty()) {
                                        errorMsg = "Enter a valid invoice number."
                                        return@ChopdaModalPrimaryButton
                                    }
                                    errorMsg = null
                                    onApplyManual?.invoke(cleanManual)
                                } else {
                                    val validNext = nextNumberText.trim().toIntOrNull()
                                    if (validNext == null || validNext < 1) {
                                        errorMsg = "Enter a valid starting number (1 or higher)."
                                        return@ChopdaModalPrimaryButton
                                    }
                                    errorMsg = null
                                    onSaveAuto(prefix.trim().ifEmpty { "INV-" }, validNext, padding)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ModalFieldLabel(text: String) {
    Text(
        text = text.uppercase(),
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.6.sp,
        color = TextSubtle
    )
}

@Composable
private fun ModeSelectPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(46.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) BrandAccentSoft else ChopdaSurface,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) BrandPrimaryBlue else ChopdaBorder
        ),
        tonalElevation = 0.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontSize = 13.5.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (selected) BrandPrimaryBlueInk else TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
