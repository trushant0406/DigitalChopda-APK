package com.digitalchopda.shared.presentation.voice

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import com.digitalchopda.shared.core.designsystem.BrandAccentSoft
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueBorder
import com.digitalchopda.shared.core.designsystem.FONT_FEATURE_TABULAR_NUMBERS
import com.digitalchopda.shared.domain.model.InvoiceStatus
import com.digitalchopda.shared.resources.Res
import com.digitalchopda.shared.resources.illus_billing_invoices
import org.jetbrains.compose.resources.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalchopda.shared.core.designsystem.BentoBlueTint
import com.digitalchopda.shared.core.designsystem.BentoEmeraldTint
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk
import com.digitalchopda.shared.core.designsystem.ChopdaBorder
import com.digitalchopda.shared.core.designsystem.ChopdaSurface
import com.digitalchopda.shared.core.designsystem.ChopdaSurfaceVariant
import com.digitalchopda.shared.core.designsystem.DangerRed
import com.digitalchopda.shared.core.designsystem.SuccessGreen
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextPrimary
import com.digitalchopda.shared.network.ApiVoiceDraftItem
import com.digitalchopda.shared.platformFormatDate
import com.digitalchopda.shared.util.CurrencyFormatter

private val GST_SLABS = listOf(0.0, 5.0, 12.0, 18.0, 28.0)
private val COMMON_UNITS = listOf("PCS", "KG", "GM", "LTR", "ML", "PKT", "BOX", "BAG", "DOZ", "BTL", "MTR", "SQF", "SET", "ROLL", "CAN", "TUB")

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun VoiceEditItemSheet(
    item: ApiVoiceDraftItem,
    onDismiss: () -> Unit,
    onSave: (ApiVoiceDraftItem) -> Unit,
    onDelete: () -> Unit
) {
    var name by remember(item) { mutableStateOf(item.productName) }
    var qty by remember(item) { mutableStateOf(item.quantity) }
    var unit by remember(item) { mutableStateOf(item.unit.ifBlank { "PCS" }) }
    var price by remember(item) { mutableStateOf(item.unitPrice) }
    var gstRate by remember(item) { mutableStateOf(item.gstRate) }
    var hsn by remember(item) { mutableStateOf(item.hsnCode) }
    var discMode by remember(item) { mutableStateOf(if (item.discountMode == "amount") "amount" else "percent") }
    var discVal by remember(item) {
        val initial = if (item.discountMode == "amount") item.discountAmount else item.discountPercent
        mutableStateOf(if (initial > 0.0) initial.toString().removeSuffix(".0") else "")
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = ChopdaSurface,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp)
                .padding(bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Edit Line Item", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(onClick = { onDelete(); onDismiss() }) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete item", tint = DangerRed)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = TextMuted)
                    }
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Item Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BrandPrimaryBlue)
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = qty,
                    onValueChange = { qty = it },
                    label = { Text("Qty") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BrandPrimaryBlue)
                )
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text("Rate (₹)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1.3f),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BrandPrimaryBlue)
                )
            }

            Text("Unit", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextMuted)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                COMMON_UNITS.forEach { u ->
                    val selected = unit.equals(u, ignoreCase = true)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) BrandPrimaryBlue else ChopdaSurfaceVariant,
                        border = BorderStroke(1.dp, if (selected) BrandPrimaryBlue else ChopdaBorder),
                        modifier = Modifier.clickable { unit = u }
                    ) {
                        Text(
                            text = u,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (selected) Color.White else TextPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Text("GST Rate", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextMuted)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                GST_SLABS.forEach { slab ->
                    val selected = gstRate == slab
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) BrandPrimaryBlue else ChopdaSurfaceVariant,
                        border = BorderStroke(1.dp, if (selected) BrandPrimaryBlue else ChopdaBorder),
                        modifier = Modifier.weight(1f).clickable { gstRate = slab }
                    ) {
                        Text(
                            text = "${slab.toInt()}%",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) Color.White else TextPrimary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = discVal,
                    onValueChange = { discVal = it },
                    label = { Text(if (discMode == "amount") "Discount (₹)" else "Discount (%)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    trailingIcon = {
                        Text(
                            text = if (discMode == "amount") "₹" else "%",
                            fontWeight = FontWeight.Bold,
                            color = BrandPrimaryBlue,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(BentoBlueTint)
                                .clickable { discMode = if (discMode == "amount") "percent" else "amount" }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    },
                    modifier = Modifier.weight(1.2f),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BrandPrimaryBlue)
                )
                OutlinedTextField(
                    value = hsn,
                    onValueChange = { hsn = it },
                    label = { Text("HSN") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BrandPrimaryBlue)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = {
                    val d = discVal.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                    onSave(
                        item.copy(
                            productName = name.trim().ifBlank { item.productName },
                            quantity = qty.toDoubleOrNull()?.takeIf { it > 0.0 }?.toString()?.removeSuffix(".0") ?: item.quantity,
                            unit = unit.uppercase(),
                            unitPrice = price.trim(),
                            gstRate = gstRate,
                            hsnCode = hsn.trim(),
                            discountMode = discMode,
                            discountPercent = if (discMode == "percent") d.coerceAtMost(100.0) else 0.0,
                            discountAmount = if (discMode == "amount") d else 0.0,
                            priceSource = if (price.trim() != item.unitPrice) "manual" else item.priceSource
                        )
                    )
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue)
            ) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Apply Changes", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceParkedBillsSheet(
    parkedBills: List<ParkedVoiceBill>,
    onDismiss: () -> Unit,
    onResume: (String) -> Unit,
    onDelete: (String) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = ChopdaSurface,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp)
                .padding(bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Parked Voice Bills", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text("Saved locally on this phone — resume anytime", fontSize = 12.sp, color = TextMuted)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = TextMuted)
                }
            }

            if (parkedBills.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No parked voice bills yet.", color = TextMuted, fontSize = 14.sp)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(parkedBills, key = { it.id }) { bill ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = ChopdaSurfaceVariant,
                            border = BorderStroke(1.dp, ChopdaBorder)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        bill.draft.customerName.ifBlank { "Walk-in Customer" },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.5.sp,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "${bill.draft.items.size} item${if (bill.draft.items.size == 1) "" else "s"} · ${platformFormatDate(bill.savedAtMs, "dd MMM, hh:mm a")}",
                                        fontSize = 12.sp,
                                        color = TextMuted
                                    )
                                    Text(
                                        CurrencyFormatter.format(bill.draft.financials.grandTotal),
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp,
                                        color = BrandPrimaryBlueInk
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = BrandPrimaryBlue,
                                        modifier = Modifier.clickable { onResume(bill.id); onDismiss() }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(Icons.Default.Restore, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                            Text("Resume", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                        }
                                    }
                                    IconButton(onClick = { onDelete(bill.id) }) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = DangerRed, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceSettingsSheet(
    state: VoiceBillingUiState,
    onDismiss: () -> Unit,
    onSelectLang: (String) -> Unit,
    onSelectSttMode: (String) -> Unit,
    onToggleAutoStop: (Boolean) -> Unit,
    onToggleChime: (Boolean) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = ChopdaSurface,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = BrandPrimaryBlue, modifier = Modifier.size(20.dp))
                    Text("Voice AI Settings", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = TextMuted)
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = BentoBlueTint
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Voice turns this month", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = BrandPrimaryBlueInk)
                    Text("${state.usedThisMonth}", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = BrandPrimaryBlue)
                }
            }

            Text("Preferred Language", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = TextMuted)
            VOICE_LANGUAGE_OPTIONS.chunked(3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    row.forEach { opt ->
                        val active = state.langCode == opt.code
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) BrandPrimaryBlue else ChopdaSurfaceVariant,
                            border = BorderStroke(1.dp, if (active) BrandPrimaryBlue else ChopdaBorder),
                            modifier = Modifier.weight(1f).clickable { onSelectLang(opt.code) }
                        ) {
                            Text(
                                text = opt.label,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) Color.White else TextPrimary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            )
                        }
                    }
                }
            }

            Text("Transcript Script", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = TextMuted)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                listOf("translit" to "English Script", "codemix" to "Native Script").forEach { (mode, label) ->
                    val active = state.sttMode == mode
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (active) BrandPrimaryBlue else ChopdaSurfaceVariant,
                        border = BorderStroke(1.dp, if (active) BrandPrimaryBlue else ChopdaBorder),
                        modifier = Modifier.weight(1f).clickable { onSelectSttMode(mode) }
                    ) {
                        Text(
                            text = label,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (active) Color.White else TextPrimary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    }
                }
            }

            HorizontalDivider(color = ChopdaBorder)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Auto-stop on silence", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    Text("Stops 1.7s after you finish speaking", fontSize = 12.sp, color = TextMuted)
                }
                Switch(
                    checked = state.autoStopOnSilence,
                    onCheckedChange = onToggleAutoStop,
                    colors = SwitchDefaults.colors(checkedTrackColor = BrandPrimaryBlue)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Soundbox confirmation chime", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    Text("Subtle beep after each voice update & save", fontSize = 12.sp, color = TextMuted)
                }
                Switch(
                    checked = state.chimeEnabled,
                    onCheckedChange = onToggleChime,
                    colors = SwitchDefaults.colors(checkedTrackColor = BrandPrimaryBlue)
                )
            }
        }
    }
}

private val SuccessConfettiBlue = Color(0xFF2563EB)
private val SuccessConfettiEmerald = Color(0xFF10B981)
private val SuccessConfettiAmber = Color(0xFFF59E0B)
private val SuccessConfettiIndigo = Color(0xFF6366F1)
private val SuccessConfettiSky = Color(0xFF38BDF8)
private val SuccessConfettiMint = Color(0xFF34D399)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceSavedSuccessSheet(
    saved: SavedVoiceInvoiceResult,
    onViewPdf: () -> Unit,
    onShareWhatsApp: () -> Unit,
    onThermalPrint: () -> Unit,
    onNewVoiceBill: () -> Unit,
    onDone: () -> Unit
) {
    val badgeScale = remember { Animatable(0f) }
    val checkProgress = remember { Animatable(0f) }
    LaunchedEffect(saved.invoiceEntity.id) {
        badgeScale.snapTo(0f)
        checkProgress.snapTo(0f)
        badgeScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
        checkProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 420)
        )
    }

    val (statusLabel, statusBg, statusInk) = when (saved.invoice.status) {
        InvoiceStatus.PAID -> Triple("PAID", BentoEmeraldTint, com.digitalchopda.shared.core.designsystem.EmeraldJamaInk)
        InvoiceStatus.PARTIAL -> Triple("PARTIAL", com.digitalchopda.shared.core.designsystem.IconAmberBg, com.digitalchopda.shared.core.designsystem.IconAmberInk)
        else -> Triple("UNPAID", com.digitalchopda.shared.core.designsystem.IconRoseBg, com.digitalchopda.shared.core.designsystem.IconRoseInk)
    }

    ModalBottomSheet(
        onDismissRequest = onDone,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = ChopdaSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Celebration illustration + spring-scale emerald checkmark + crisp Canvas confetti dots
            Box(
                modifier = Modifier
                    .size(116.dp)
                    .graphicsLayer {
                        scaleX = badgeScale.value.coerceAtLeast(0.01f)
                        scaleY = badgeScale.value.coerceAtLeast(0.01f)
                    },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(116.dp)) {
                    drawCircle(color = BrandAccentSoft, radius = size.minDimension * 0.44f)
                    val progress = checkProgress.value
                    drawCircle(color = SuccessConfettiBlue.copy(alpha = 0.85f * progress), radius = 4.dp.toPx(), center = Offset(size.width * 0.14f, size.height * 0.22f))
                    drawCircle(color = SuccessConfettiEmerald.copy(alpha = 0.85f * progress), radius = 4.5.dp.toPx(), center = Offset(size.width * 0.86f, size.height * 0.18f))
                    drawCircle(color = SuccessConfettiAmber.copy(alpha = 0.85f * progress), radius = 3.5.dp.toPx(), center = Offset(size.width * 0.10f, size.height * 0.72f))
                    drawCircle(color = SuccessConfettiIndigo.copy(alpha = 0.85f * progress), radius = 4.dp.toPx(), center = Offset(size.width * 0.90f, size.height * 0.68f))
                    drawCircle(color = SuccessConfettiSky.copy(alpha = 0.85f * progress), radius = 3.dp.toPx(), center = Offset(size.width * 0.30f, size.height * 0.10f))
                    drawCircle(color = SuccessConfettiMint.copy(alpha = 0.85f * progress), radius = 3.dp.toPx(), center = Offset(size.width * 0.72f, size.height * 0.10f))
                }
                Image(
                    painter = painterResource(Res.drawable.illus_billing_invoices),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(74.dp)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 10.dp, bottom = 8.dp)
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(SuccessGreen)
                        .border(2.5.dp, ChopdaSurface, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(16.dp)) {
                        val p = checkProgress.value.coerceIn(0f, 1f)
                        val start = Offset(size.width * 0.16f, size.height * 0.52f)
                        val mid = Offset(size.width * 0.42f, size.height * 0.78f)
                        val end = Offset(size.width * 0.86f, size.height * 0.24f)
                        if (p > 0f) {
                            val leg1 = (p * 2f).coerceIn(0f, 1f)
                            drawLine(
                                color = Color.White,
                                start = start,
                                end = Offset(start.x + (mid.x - start.x) * leg1, start.y + (mid.y - start.y) * leg1),
                                strokeWidth = 2.6.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                        if (p > 0.5f) {
                            val leg2 = ((p - 0.5f) * 2f).coerceIn(0f, 1f)
                            drawLine(
                                color = Color.White,
                                start = mid,
                                end = Offset(mid.x + (end.x - mid.x) * leg2, mid.y + (end.y - mid.y) * leg2),
                                strokeWidth = 2.6.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }
            }

            Text("Invoice Created", fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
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
                        text = "#${saved.invoice.invoiceNumber.removePrefix("#")}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandPrimaryBlueInk,
                        style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(statusBg)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = statusLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusInk
                    )
                }
            }

            Text(
                saved.invoice.customerName.ifBlank { "Walk-in Customer" },
                fontSize = 13.5.sp,
                color = TextMuted
            )

            Text(
                CurrencyFormatter.format(saved.invoice.grandTotal),
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold,
                color = BrandPrimaryBlueInk,
                style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
            )

            Button(
                onClick = onShareWhatsApp,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue)
            ) {
                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Share", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onViewPdf,
                    modifier = Modifier.weight(1f).height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ChopdaBorder)
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = BrandPrimaryBlue, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("View PDF", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = TextPrimary, maxLines = 1)
                }
                OutlinedButton(
                    onClick = onDone,
                    modifier = Modifier.weight(1f).height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ChopdaBorder)
                ) {
                    Text("Done", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = TextPrimary)
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onThermalPrint,
                    modifier = Modifier.weight(1f).height(42.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ChopdaBorder)
                ) {
                    Icon(Icons.Default.Print, contentDescription = null, tint = TextMuted, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Print", fontWeight = FontWeight.Medium, fontSize = 12.5.sp, color = TextMuted)
                }
                OutlinedButton(
                    onClick = onNewVoiceBill,
                    modifier = Modifier.weight(1f).height(42.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BrandPrimaryBlueBorder)
                ) {
                    Icon(Icons.Default.Mic, contentDescription = null, tint = BrandPrimaryBlue, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("New Voice", fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp, color = BrandPrimaryBlue)
                }
            }
        }
    }
}
