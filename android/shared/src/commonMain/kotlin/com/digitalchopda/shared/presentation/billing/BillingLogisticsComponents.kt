package com.digitalchopda.shared.presentation.billing

import com.digitalchopda.shared.LocalChopdaContainer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalchopda.shared.core.designsystem.BorderStrokeDark
import com.digitalchopda.shared.core.designsystem.BrandAccentSoft
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueBorder
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk
import com.digitalchopda.shared.core.designsystem.ChopdaBorder
import com.digitalchopda.shared.core.designsystem.ChopdaBorderSubtle
import com.digitalchopda.shared.core.designsystem.ChopdaModalDialog
import com.digitalchopda.shared.core.designsystem.ChopdaSurface
import com.digitalchopda.shared.core.designsystem.ChopdaSurfaceVariant
import com.digitalchopda.shared.core.designsystem.DarkNavy
import com.digitalchopda.shared.core.designsystem.ElevatedSlate
import com.digitalchopda.shared.core.designsystem.EmeraldJama
import com.digitalchopda.shared.core.designsystem.EmeraldJamaBg
import com.digitalchopda.shared.core.designsystem.EmeraldJamaInk
import com.digitalchopda.shared.core.designsystem.FONT_FEATURE_TABULAR_NUMBERS
import com.digitalchopda.shared.core.designsystem.MidnightCardSurface
import com.digitalchopda.shared.core.designsystem.RubyUdhar
import com.digitalchopda.shared.core.designsystem.RubyUdharBg
import com.digitalchopda.shared.core.designsystem.RubyUdharInk
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextPrimary
import com.digitalchopda.shared.core.designsystem.TextSubtle
import com.digitalchopda.shared.core.designsystem.TextWhite
import com.digitalchopda.shared.core.designsystem.WarningAmber
import com.digitalchopda.shared.core.designsystem.bouncyClick
import com.digitalchopda.shared.network.ApiConvertChallanItemRequest
import com.digitalchopda.shared.network.ApiCreateDebitNoteItemRequest
import com.digitalchopda.shared.network.ApiCreatePurchaseOrderItemRequest
import com.digitalchopda.shared.network.ApiDebitNoteDto
import com.digitalchopda.shared.network.ApiDeliveryChallanDto
import com.digitalchopda.shared.network.ApiPurchaseOrderDto
import com.digitalchopda.shared.network.ApiReceivePoItemRequest
import com.digitalchopda.shared.data.local.entity.CustomerEntity
import com.digitalchopda.shared.core.designsystem.QuantityStepper
import com.digitalchopda.shared.presentation.products.GodownSelectorStrip
import com.digitalchopda.shared.data.repository.PurchaseRepository
import com.digitalchopda.shared.domain.model.Purchase
import com.digitalchopda.shared.util.CurrencyFormatter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
fun DeliveryChallanCard(
    challan: ApiDeliveryChallanDto,
    onConvertClick: () -> Unit,
    onPdfClick: () -> Unit = {},
    onEditClick: () -> Unit = {},
    onStatusClick: (String) -> Unit = {},
    onDeleteClick: () -> Unit = {}
) {
    val st = (challan.status ?: "dispatched").lowercase()
    val isConverted = st == "converted_to_invoice" || st == "cancelled"
    val (badgeText, badgeBg, badgeColor) = when (st) {
        "converted_to_invoice" -> Triple("INVOICED ✓", EmeraldJamaBg, com.digitalchopda.shared.core.designsystem.EmeraldJamaInk)
        "partially_invoiced" -> Triple("PARTIAL INV", com.digitalchopda.shared.core.designsystem.WarningAmberBg, com.digitalchopda.shared.core.designsystem.WarningAmberInk)
        "delivered" -> Triple("DELIVERED", EmeraldJamaBg, com.digitalchopda.shared.core.designsystem.EmeraldJamaInk)
        "in_transit" -> Triple("IN TRANSIT", com.digitalchopda.shared.core.designsystem.WarningAmberBg, com.digitalchopda.shared.core.designsystem.WarningAmberInk)
        "cancelled" -> Triple("CANCELLED", RubyUdharBg, com.digitalchopda.shared.core.designsystem.RubyUdharInk)
        else -> Triple("DISPATCHED", BrandAccentSoft, com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk)
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = ChopdaSurface,
        border = BorderStroke(1.dp, ChopdaBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = challan.challanNumber,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = BrandPrimaryBlueInk,
                            fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                        )
                    )
                    Text(
                        text = "${challan.challanDate?.take(10) ?: ""} • ${challan.transportMode ?: "Road"} ${challan.vehicleNumber.orEmpty()}".trim(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextSubtle,
                            fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                        )
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(badgeBg)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(badgeText, color = badgeColor, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = ChopdaBorderSubtle, thickness = 0.8.dp)
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = challan.customerName ?: "Customer",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    )
                    val itemCnt = challan.itemCount ?: 0
                    Text(
                        text = "$itemCnt ${if (itemCnt == 1) "item" else "items"} • Qty ${com.digitalchopda.shared.domain.model.formatQuantity(challan.totalQuantity ?: 0.0)}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextMuted,
                            fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                        )
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = CurrencyFormatter.formatINR(challan.totalAmount ?: 0.0),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary,
                            fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                        )
                    )
                    if (!isConverted) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(BrandPrimaryBlue)
                                .bouncyClick { onConvertClick() }
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Text("⚡ Convert Bill", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = ChopdaBorderSubtle, thickness = 0.8.dp)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onPdfClick,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, BrandPrimaryBlueBorder),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                    modifier = Modifier.weight(0.9f).height(34.dp)
                ) {
                    Text("PDF", color = BrandPrimaryBlueInk, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                if (!isConverted) {
                    val nextStatus = if (st == "draft") "dispatched" else "delivered"
                    val nextLabel = if (st == "draft") "Dispatch" else "Deliver"
                    OutlinedButton(
                        onClick = onEditClick,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, ChopdaBorder),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                        modifier = Modifier.weight(0.9f).height(34.dp)
                    ) {
                        Text("Edit", color = BrandPrimaryBlueInk, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { onStatusClick(nextStatus) },
                        shape = CircleShape,
                        border = BorderStroke(1.dp, EmeraldJama.copy(alpha = 0.45f)),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                        modifier = Modifier.weight(1.1f).height(34.dp)
                    ) {
                        Text(nextLabel, color = EmeraldJamaInk, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    if (st != "partially_invoiced") {
                        OutlinedButton(
                            onClick = onDeleteClick,
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                            border = BorderStroke(1.dp, RubyUdhar.copy(alpha = 0.4f)),
                            modifier = Modifier.weight(0.9f).height(34.dp)
                        ) {
                            Text("Delete", color = RubyUdharInk, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PurchaseOrderCard(
    po: ApiPurchaseOrderDto,
    onReceiveGrnClick: () -> Unit,
    onUpdateStatusClick: (String) -> Unit,
    onDeleteClick: () -> Unit = {},
    onViewPdfClick: (() -> Unit)? = null
) {
    val st = po.status.lowercase()
    val (badgeText, badgeBg, badgeColor) = when (st) {
        "received" -> Triple("RECEIVED ✓", EmeraldJamaBg, com.digitalchopda.shared.core.designsystem.EmeraldJamaInk)
        "partially_received" -> Triple("PARTIAL GRN", com.digitalchopda.shared.core.designsystem.WarningAmberBg, com.digitalchopda.shared.core.designsystem.WarningAmberInk)
        "ordered", "approved", "sent", "pending" -> Triple(st.uppercase(), BrandAccentSoft, com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk)
        "cancelled" -> Triple("CANCELLED", RubyUdharBg, com.digitalchopda.shared.core.designsystem.RubyUdharInk)
        else -> Triple("OPEN", ElevatedSlate, TextSubtle)
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = ChopdaSurface,
        border = BorderStroke(1.dp, ChopdaBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = po.orderNumber,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = BrandPrimaryBlueInk,
                            fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                        )
                    )
                    Text(
                        text = po.orderDate?.take(10) ?: "",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextSubtle,
                            fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                        )
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(badgeBg)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(badgeText, color = badgeColor, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = ChopdaBorderSubtle, thickness = 0.8.dp)
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = po.supplierName ?: "Supplier #${po.supplierId}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    )
                    if (!po.notes.isNullOrBlank()) {
                        Text(po.notes, style = MaterialTheme.typography.bodySmall.copy(color = TextMuted), maxLines = 1)
                    }
                }
                Text(
                    text = CurrencyFormatter.formatINR(po.totalAmount),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary,
                        fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                    )
                )
            }
            if (st != "received" && st != "cancelled") {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (st == "open" || st == "draft") {
                        OutlinedButton(
                            onClick = { onUpdateStatusClick("ordered") },
                            shape = CircleShape,
                            border = BorderStroke(1.dp, BrandPrimaryBlueBorder),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                            modifier = Modifier.weight(1f).height(34.dp)
                        ) {
                            Text("Mark Ordered", color = BrandPrimaryBlueInk, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                    Button(
                        onClick = onReceiveGrnClick,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldJama),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                        modifier = Modifier.weight(1.2f).height(34.dp)
                    ) {
                        Text("Receive GRN", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onDeleteClick,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, RubyUdhar.copy(alpha = 0.4f)),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                        modifier = Modifier.weight(0.8f).height(34.dp)
                    ) {
                        Text("Delete", color = RubyUdharInk, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
                if (onViewPdfClick != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = onViewPdfClick,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, BrandPrimaryBlueBorder),
                        modifier = Modifier.fillMaxWidth().height(34.dp)
                    ) {
                        Text("View PO PDF", color = BrandPrimaryBlueInk, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            } else if (onViewPdfClick != null) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onViewPdfClick,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, BrandPrimaryBlueBorder),
                    modifier = Modifier.fillMaxWidth().height(34.dp)
                ) {
                    Text("View PO PDF", color = BrandPrimaryBlueInk, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun DebitNoteCard(
    dn: ApiDebitNoteDto,
    onClick: (() -> Unit)? = null,
    onViewPdfClick: (() -> Unit)? = null,
    onDeleteClick: (() -> Unit)? = null
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .let { if (onClick != null) it.clickable { onClick() } else it },
        shape = RoundedCornerShape(16.dp),
        color = ChopdaSurface,
        border = BorderStroke(1.dp, ChopdaBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = dn.debitNoteNumber,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = BrandPrimaryBlueInk,
                            fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                        )
                    )
                    Text(
                        text = dn.debitNoteDate?.take(10) ?: "",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextSubtle,
                            fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                        )
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(com.digitalchopda.shared.core.designsystem.WarningAmberBg)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text((dn.reason ?: "Return").take(18), color = com.digitalchopda.shared.core.designsystem.WarningAmberInk, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = ChopdaBorderSubtle, thickness = 0.8.dp)
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = dn.supplierName ?: "Supplier #${dn.supplierId}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    )
                    if (!dn.originalPurchaseNumber.isNullOrBlank()) {
                        Text("Bill: ${dn.originalPurchaseNumber}", style = MaterialTheme.typography.bodySmall.copy(color = TextMuted))
                    }
                    if (!dn.itemsSummary.isNullOrBlank()) {
                        Text(dn.itemsSummary, style = MaterialTheme.typography.bodySmall.copy(color = TextSubtle), maxLines = 1)
                    }
                }
                Text(
                    text = CurrencyFormatter.formatINR(dn.totalAmount),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary,
                        fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                    )
                )
            }
            if (onViewPdfClick != null || onDeleteClick != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (onViewPdfClick != null) {
                        OutlinedButton(
                            onClick = onViewPdfClick,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, BrandPrimaryBlueBorder),
                            modifier = Modifier.weight(1f).height(34.dp)
                        ) {
                            Text("View PDF", color = BrandPrimaryBlueInk, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (onDeleteClick != null) {
                        OutlinedButton(
                            onClick = onDeleteClick,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, RubyUdhar.copy(alpha = 0.45f)),
                            modifier = Modifier.weight(0.8f).height(34.dp)
                        ) {
                            Text("Delete", color = RubyUdharInk, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChallanConvertDialog(
    challan: ApiDeliveryChallanDto,
    purchaseRepository: PurchaseRepository,
    onDismiss: () -> Unit,
    onConverted: (String) -> Unit
) {
    val container = LocalChopdaContainer.current
    val scope = rememberCoroutineScope()
    var detail by remember { mutableStateOf<ApiDeliveryChallanDto?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var isSubmitting by remember { mutableStateOf(false) }
    val qtyInputs = remember { mutableStateMapOf<Long, String>() }

    LaunchedEffect(challan.id) {
        val res = purchaseRepository.getDeliveryChallanDetail(challan.id)
        detail = res.getOrNull() ?: challan
        detail?.items?.forEachIndexed { idx, it ->
            val key = it.id ?: (idx.toLong() + 1L)
            val rem = (it.quantity - it.invoicedQuantity).coerceAtLeast(0.0)
            qtyInputs[key] = if (rem > 0) rem.toString() else "0"
        }
        isLoading = false
    }

    ChopdaModalDialog(
        onDismissRequest = onDismiss,
        title = "Convert ${challan.challanNumber} to Invoice",
        subtitle = "Partial or full challan split invoicing",
        widthFraction = 0.94f,
        maxHeightFraction = 0.78f,
        scrollable = true,
        buttons = {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                com.digitalchopda.shared.core.designsystem.ChopdaModalSecondaryButton(
                    text = "Cancel",
                    onClick = onDismiss,
                    enabled = !isSubmitting,
                    modifier = Modifier.weight(1f)
                )
                com.digitalchopda.shared.core.designsystem.ChopdaModalPrimaryButton(
                    text = if (isSubmitting) "Converting..." else "⚡ Create Tax Invoice",
                    enabled = !isLoading && !isSubmitting,
                    isLoading = isSubmitting,
                    modifier = Modifier.weight(1.3f),
                    onClick = {
                        scope.launch {
                            isSubmitting = true
                            try {
                                val itemsReq = detail?.items?.mapIndexedNotNull { idx, item ->
                                    val key = item.id ?: (idx.toLong() + 1L)
                                    val q = qtyInputs[key]?.toDoubleOrNull() ?: 0.0
                                    if (q > 0.0) ApiConvertChallanItemRequest(id = item.id, productId = item.productId, quantity = q) else null
                                }
                                val res = purchaseRepository.convertChallanToInvoice(challan.id, itemsReq?.takeIf { it.isNotEmpty() })
                                if (res.isSuccess) onConverted(res.getOrNull() ?: "Invoice created")
                                else container.feedbackDriver.showToast(
                                    com.digitalchopda.shared.util.humanizeUserError(res.exceptionOrNull()?.message, "Could not convert challan."),
                                    isError = true
                                )
                            } catch (e: CancellationException) {
                                throw e
                            } finally {
                                isSubmitting = false
                            }
                        }
                    }
                )
            }
        }
    ) {
        if (isLoading) {
            Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = BrandPrimaryBlue, modifier = Modifier.size(28.dp))
            }
        } else {
            val itemsList = detail?.items.orEmpty()
            if (itemsList.isEmpty()) {
                Text("All remaining quantities in this challan will be converted into an invoice.", color = TextMuted, fontSize = 13.sp)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsList.forEachIndexed { idx, it ->
                        val key = it.id ?: (idx.toLong() + 1L)
                        val rem = (it.quantity - it.invoicedQuantity).coerceAtLeast(0.0)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(it.productName, color = DarkNavy, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Text("Remaining: $rem / ${it.quantity}", color = TextSubtle, fontSize = 11.sp)
                            }
                            OutlinedTextField(
                                value = qtyInputs[key] ?: "",
                                onValueChange = { qtyInputs[key] = it },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.width(84.dp),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BrandPrimaryBlue, unfocusedBorderColor = BorderStrokeDark)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PoReceiveGrnDialog(
    companyId: Long,
    po: ApiPurchaseOrderDto,
    purchaseRepository: PurchaseRepository,
    onDismiss: () -> Unit,
    onReceived: (String) -> Unit
) {
    val container = LocalChopdaContainer.current
    val scope = rememberCoroutineScope()
    val activeCompany by remember(companyId) { container.companyRepository.getActiveCompanyFlow() }
        .collectAsStateWithLifecycle(initialValue = container.companyRepository.cachedActiveCompany)
    var detail by remember { mutableStateOf<ApiPurchaseOrderDto?>(null) }
    var supplierInvoiceNo by remember { mutableStateOf("") }
    var selectedGodownId by remember { mutableStateOf(po.godownId) }
    var isLoading by remember { mutableStateOf(true) }
    var isSubmitting by remember { mutableStateOf(false) }
    val recvInputs = remember { mutableStateMapOf<Long, String>() }

    LaunchedEffect(po.id) {
        val res = purchaseRepository.getPurchaseOrderDetail(po.id)
        detail = res.getOrNull() ?: po
        if (selectedGodownId == null) selectedGodownId = detail?.godownId
        detail?.items?.forEachIndexed { idx, it ->
            val key = it.id ?: (idx.toLong() + 1L)
            val rem = it.remainingQuantity ?: (it.quantity - (it.receivedQuantity ?: 0.0)).coerceAtLeast(0.0)
            recvInputs[key] = if (rem > 0) rem.toString() else "0"
        }
        isLoading = false
    }

    ChopdaModalDialog(
        onDismissRequest = onDismiss,
        title = "Receive GRN (${po.orderNumber})",
        subtitle = "Partial or full inward receipt into stock",
        widthFraction = 0.94f,
        maxHeightFraction = 0.80f,
        scrollable = true,
        buttons = {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                com.digitalchopda.shared.core.designsystem.ChopdaModalSecondaryButton(
                    text = "Cancel",
                    onClick = onDismiss,
                    enabled = !isSubmitting,
                    modifier = Modifier.weight(1f)
                )
                com.digitalchopda.shared.core.designsystem.ChopdaModalPrimaryButton(
                    text = if (isSubmitting) "Receiving..." else "📦 Receive & Bill",
                    containerColor = EmeraldJama,
                    enabled = !isLoading && !isSubmitting,
                    isLoading = isSubmitting,
                    modifier = Modifier.weight(1.3f),
                    onClick = {
                        val parsedEntries = detail?.items.orEmpty().mapIndexed { idx, item ->
                            val key = item.id ?: (idx.toLong() + 1L)
                            val rem = item.remainingQuantity ?: (item.quantity - (item.receivedQuantity ?: 0.0)).coerceAtLeast(0.0)
                            val q = recvInputs[key]?.toDoubleOrNull() ?: 0.0
                            Triple(item, rem, q)
                        }
                        val invalidNegative = parsedEntries.firstOrNull { it.third < 0.0 }
                        if (invalidNegative != null) {
                            container.feedbackDriver.showToast("Received quantity cannot be negative for ${invalidNegative.first.description}", isError = true)
                            return@ChopdaModalPrimaryButton
                        }
                        val overRecv = parsedEntries.firstOrNull { it.third > it.second + 0.0001 }
                        if (overRecv != null) {
                            container.feedbackDriver.showToast("Cannot receive ${overRecv.third} of ${overRecv.first.description} (Pending: ${overRecv.second})", isError = true)
                            return@ChopdaModalPrimaryButton
                        }
                        val itemsReq = parsedEntries
                            .filter { it.third > 0.0001 }
                            .map { (item, _, q) ->
                                ApiReceivePoItemRequest(id = item.id, productId = item.productId, receivedQuantity = q)
                            }
                        if (parsedEntries.isNotEmpty() && itemsReq.isEmpty()) {
                            container.feedbackDriver.showToast("Enter received quantity > 0 for at least one item", isError = true)
                            return@ChopdaModalPrimaryButton
                        }
                        scope.launch {
                            isSubmitting = true
                            try {
                                val res = purchaseRepository.receivePurchaseOrder(
                                    companyId = companyId,
                                    poId = po.id,
                                    supplierInvoiceNo = supplierInvoiceNo,
                                    items = itemsReq.takeIf { it.isNotEmpty() },
                                    godownId = if (activeCompany?.multiGodownEnabled == true) selectedGodownId else detail?.godownId
                                )
                                if (res.isSuccess) {
                                    purchaseRepository.syncPurchaseOrders(companyId)
                                    onReceived(res.getOrNull() ?: "GRN received")
                                } else container.feedbackDriver.showToast(
                                    com.digitalchopda.shared.util.humanizeUserError(res.exceptionOrNull()?.message, "Could not receive order."),
                                    isError = true
                                )
                            } catch (e: CancellationException) {
                                throw e
                            } finally {
                                isSubmitting = false
                            }
                        }
                    }
                )
            }
        }
    ) {
        if (isLoading) {
            Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = EmeraldJama, modifier = Modifier.size(28.dp))
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = supplierInvoiceNo,
                    onValueChange = { supplierInvoiceNo = it },
                    label = { Text("Vendor Invoice / Challan No.") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BrandPrimaryBlue, unfocusedBorderColor = BorderStrokeDark)
                )
                activeCompany?.let { comp ->
                    GodownSelectorStrip(
                        company = comp,
                        productRepository = container.productRepository,
                        label = "Receive Into Godown",
                        selectedGodownId = selectedGodownId,
                        onSelectGodown = { selectedGodownId = it }
                    )
                }
                detail?.items.orEmpty().forEachIndexed { idx, it ->
                    val key = it.id ?: (idx.toLong() + 1L)
                    val rem = it.remainingQuantity ?: (it.quantity - (it.receivedQuantity ?: 0.0)).coerceAtLeast(0.0)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(it.description, color = DarkNavy, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text("Pending: $rem / ${it.quantity} • ₹${it.unitPrice}", color = TextSubtle, fontSize = 11.sp)
                        }
                        OutlinedTextField(
                            value = recvInputs[key] ?: "",
                            onValueChange = { recvInputs[key] = it },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.width(84.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldJama, unfocusedBorderColor = BorderStrokeDark)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun QuickCreateLogisticsDocDialog(
    isPurchaseOrder: Boolean,
    companyId: Long,
    suppliers: List<CustomerEntity>,
    purchaseRepository: PurchaseRepository,
    onDismiss: () -> Unit,
    onCreated: (String) -> Unit
) {
    val container = LocalChopdaContainer.current
    val scope = rememberCoroutineScope()
    val activeCompany by remember(companyId) { container.companyRepository.getActiveCompanyFlow() }
        .collectAsStateWithLifecycle(initialValue = container.companyRepository.cachedActiveCompany)
    val catalogProducts by remember(companyId) { container.productRepository.getRecentProducts(companyId) }
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val eligibleSuppliers = remember(suppliers) {
        suppliers.filter {
            it.partyType.equals("supplier", ignoreCase = true) ||
                it.partyType.equals("both", ignoreCase = true)
        }
    }
    var selectedSupplier by remember(eligibleSuppliers) { mutableStateOf<CustomerEntity?>(null) }
    var supplierDropdownOpen by remember { mutableStateOf(false) }
    var hasAutoOpenedSupplier by remember { mutableStateOf(false) }
    LaunchedEffect(eligibleSuppliers.size) {
        if (!hasAutoOpenedSupplier && selectedSupplier == null && eligibleSuppliers.isNotEmpty()) {
            kotlinx.coroutines.delay(140L)
            supplierDropdownOpen = true
            hasAutoOpenedSupplier = true
        }
    }
    var productName by remember { mutableStateOf("") }
    var productPickerOpen by remember { mutableStateOf(false) }
    var qtyStr by remember { mutableStateOf("1") }
    var priceStr by remember { mutableStateOf("") }
    var gstRate by remember { mutableStateOf(0.0) }
    var hsnCode by remember { mutableStateOf("") }
    var reasonOrNote by remember { mutableStateOf(if (isPurchaseOrder) "" else "Damaged / Rate Difference") }
    var selectedGodownId by remember { mutableStateOf<Long?>(null) }
    var isSaving by remember { mutableStateOf(false) }

    ChopdaModalDialog(
        onDismissRequest = onDismiss,
        title = if (isPurchaseOrder) "Create Purchase Order (PO)" else "Issue Debit Note (Return)",
        subtitle = if (isPurchaseOrder) "Send vendor order for inward delivery" else "Record vendor purchase return / debit note",
        widthFraction = 0.94f,
        maxHeightFraction = 0.78f,
        scrollable = true,
        buttons = {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                com.digitalchopda.shared.core.designsystem.ChopdaModalSecondaryButton(
                    text = "Cancel",
                    onClick = onDismiss,
                    enabled = !isSaving,
                    modifier = Modifier.weight(1f)
                )
                com.digitalchopda.shared.core.designsystem.ChopdaModalPrimaryButton(
                    text = if (isSaving) "Saving..." else if (isPurchaseOrder) "Create PO" else "Issue Debit Note",
                    containerColor = BrandPrimaryBlue,
                    enabled = !isSaving && selectedSupplier != null && productName.isNotBlank() && (qtyStr.toDoubleOrNull() ?: 0.0) > 0.0,
                    isLoading = isSaving,
                    modifier = Modifier.weight(1.3f),
                    onClick = {
                        val sup = selectedSupplier ?: return@ChopdaModalPrimaryButton
                        val q = qtyStr.toDoubleOrNull() ?: 0.0
                        val p = priceStr.toDoubleOrNull() ?: 0.0
                        if (q <= 0.0) {
                            container.feedbackDriver.showToast("Quantity must be greater than 0", isError = true)
                            return@ChopdaModalPrimaryButton
                        }
                        if (p < 0.0) {
                            container.feedbackDriver.showToast("Rate cannot be negative", isError = true)
                            return@ChopdaModalPrimaryButton
                        }
                        scope.launch {
                            isSaving = true
                            try {
                                val gId = if (activeCompany?.multiGodownEnabled == true) selectedGodownId else null
                                val resMsg = if (isPurchaseOrder) {
                                    purchaseRepository.createPurchaseOrderRemote(
                                        companyId = companyId,
                                        supplierId = sup.id,
                                        notes = reasonOrNote,
                                        items = listOf(
                                            ApiCreatePurchaseOrderItemRequest(
                                                productName = productName.trim(),
                                                quantity = q,
                                                unitPrice = p,
                                                gstRate = gstRate,
                                                hsnCode = hsnCode.ifBlank { null }
                                            )
                                        ),
                                        godownId = gId
                                    ).map { "PO ${it.orderNumber} created" }
                                } else {
                                    purchaseRepository.createDebitNoteRemote(
                                        companyId = companyId,
                                        supplierId = sup.id,
                                        reason = reasonOrNote,
                                        originalBillNo = null,
                                        items = listOf(ApiCreateDebitNoteItemRequest(productName = productName.trim(), quantity = q, unitPrice = p)),
                                        godownId = gId
                                    ).map { "Debit Note ${it.debitNoteNumber} issued" }
                                }
                                if (resMsg.isSuccess) onCreated(resMsg.getOrNull() ?: "Saved")
                                else container.feedbackDriver.showToast(
                                    com.digitalchopda.shared.util.humanizeUserError(resMsg.exceptionOrNull()?.message, "Could not save document."),
                                    isError = true
                                )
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
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Select Supplier", color = TextMuted, fontWeight = FontWeight.SemiBold, fontSize = 11.5.sp)
            if (eligibleSuppliers.isEmpty()) {
                Text("No supplier parties found yet", color = RubyUdhar, fontSize = 12.sp)
            } else {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(ElevatedSlate)
                            .border(1.dp, if (supplierDropdownOpen) BrandPrimaryBlue else BorderStrokeDark, RoundedCornerShape(10.dp))
                            .clickable { supplierDropdownOpen = !supplierDropdownOpen }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = selectedSupplier?.name ?: "Choose Supplier...",
                            color = if (selectedSupplier != null) DarkNavy else TextMuted,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                        Text(if (supplierDropdownOpen) "▲" else "▼", color = BrandPrimaryBlue, fontSize = 11.sp)
                    }
                    androidx.compose.material3.DropdownMenu(
                        expanded = supplierDropdownOpen,
                        onDismissRequest = { supplierDropdownOpen = false },
                        modifier = Modifier.background(MidnightCardSurface)
                    ) {
                        eligibleSuppliers.take(150).forEach { sup ->
                            androidx.compose.material3.DropdownMenuItem(
                                text = { Text(sup.name, color = TextWhite, fontSize = 13.sp) },
                                onClick = {
                                    selectedSupplier = sup
                                    supplierDropdownOpen = false
                                }
                            )
                        }
                    }
                }
            }
            if (catalogProducts.isNotEmpty()) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(BrandAccentSoft)
                            .border(1.dp, BrandPrimaryBlue.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                            .clickable { productPickerOpen = !productPickerOpen }
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Pick Product from Catalog",
                            color = BrandPrimaryBlue,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                        Text(if (productPickerOpen) "▲" else "▼", color = BrandPrimaryBlue, fontSize = 11.sp)
                    }
                    androidx.compose.material3.DropdownMenu(
                        expanded = productPickerOpen,
                        onDismissRequest = { productPickerOpen = false },
                        modifier = Modifier.background(MidnightCardSurface)
                    ) {
                        catalogProducts.take(150).forEach { prod ->
                            val rate = if (prod.purchasePrice > 0.0) prod.purchasePrice else prod.defaultPrice
                            androidx.compose.material3.DropdownMenuItem(
                                text = {
                                    Text(
                                        "${prod.name} • ${CurrencyFormatter.formatINR(rate)} (${prod.gstRate.toInt()}% GST)",
                                        color = TextWhite,
                                        fontSize = 12.5.sp
                                    )
                                },
                                onClick = {
                                    productName = prod.name
                                    priceStr = if (rate > 0.0) rate.toString().removeSuffix(".0") else ""
                                    gstRate = prod.gstRate
                                    hsnCode = prod.hsnCode.orEmpty()
                                    productPickerOpen = false
                                }
                            )
                        }
                    }
                }
            }
            OutlinedTextField(
                value = productName,
                onValueChange = { productName = it },
                label = { Text("Item / Product Name *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BrandPrimaryBlue, unfocusedBorderColor = BorderStrokeDark)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = qtyStr,
                    onValueChange = { qtyStr = it },
                    label = { Text("Qty") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BrandPrimaryBlue, unfocusedBorderColor = BorderStrokeDark)
                )
                OutlinedTextField(
                    value = priceStr,
                    onValueChange = { priceStr = it },
                    label = { Text("Rate (₹)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BrandPrimaryBlue, unfocusedBorderColor = BorderStrokeDark)
                )
            }
            OutlinedTextField(
                value = reasonOrNote,
                onValueChange = { reasonOrNote = it },
                label = { Text(if (isPurchaseOrder) "Order Notes" else "Return Reason") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BrandPrimaryBlue, unfocusedBorderColor = BorderStrokeDark)
            )
            activeCompany?.let { comp ->
                GodownSelectorStrip(
                    company = comp,
                    productRepository = container.productRepository,
                    label = if (isPurchaseOrder) "Receive Into Godown" else "Deduct From Godown",
                    selectedGodownId = selectedGodownId,
                    onSelectGodown = { selectedGodownId = it }
                )
            }
        }
    }
}

@Composable
fun CreateDebitNoteDialog(
    companyId: Long,
    suppliers: List<CustomerEntity>,
    purchases: List<Purchase>,
    purchaseRepository: PurchaseRepository,
    initialSupplierId: Long? = null,
    initialPurchaseId: Long? = null,
    onDismiss: () -> Unit,
    onCreated: (String) -> Unit
) {
    val container = LocalChopdaContainer.current
    val scope = rememberCoroutineScope()
    val activeCompany by remember(companyId) { container.companyRepository.getActiveCompanyFlow() }
        .collectAsStateWithLifecycle(initialValue = container.companyRepository.cachedActiveCompany)
    val catalogProducts by remember(companyId) { container.productRepository.getRecentProducts(companyId) }
        .collectAsStateWithLifecycle(initialValue = emptyList())

    var selectedSupplier by remember(suppliers, initialSupplierId) {
        mutableStateOf(
            suppliers.firstOrNull { it.id == initialSupplierId || it.serverContactId == initialSupplierId }
                ?: suppliers.firstOrNull()
        )
    }
    val supplierBills = remember(purchases, selectedSupplier) {
        val sup = selectedSupplier
        if (sup == null) emptyList()
        else purchases.filter { p ->
            p.supplierId == sup.id ||
                (sup.serverContactId != null && p.supplierId == sup.serverContactId)
        }
    }
    var selectedPurchase by remember(supplierBills, initialPurchaseId) {
        mutableStateOf(supplierBills.firstOrNull { it.id == initialPurchaseId || it.serverPurchaseId == initialPurchaseId })
    }
    var isLoadingReturnable by remember { mutableStateOf(false) }
    var returnableResp by remember { mutableStateOf<com.digitalchopda.shared.network.ApiPurchaseReturnableResponse?>(null) }
    val selectedReturnQty = remember { mutableStateMapOf<Int, Double>() }

    // Standalone debit note inputs when not linked to a bill
    var customItemName by remember { mutableStateOf("") }
    var customQtyStr by remember { mutableStateOf("1") }
    var customRateStr by remember { mutableStateOf("") }
    var customGstRate by remember { mutableStateOf(0.0) }
    var reason by remember { mutableStateOf("Purchase Return") }
    var notes by remember { mutableStateOf("") }
    var selectedGodownId by remember { mutableStateOf<Long?>(null) }
    var isSaving by remember { mutableStateOf(false) }

    LaunchedEffect(selectedPurchase?.id) {
        selectedReturnQty.clear()
        val pur = selectedPurchase
        if (pur == null) {
            returnableResp = null
            return@LaunchedEffect
        }
        selectedGodownId = pur.godownId
        isLoadingReturnable = true
        try {
            val res = purchaseRepository.getPurchaseReturnableItems(companyId, pur.id)
            returnableResp = res.getOrNull()
            returnableResp?.items?.forEachIndexed { idx, row ->
                if (row.remainingReturnableQuantity > 0.0001) {
                    selectedReturnQty[idx] = 0.0
                }
            }
        } finally {
            isLoadingReturnable = false
        }
    }

    val returnableRows = returnableResp?.items.orEmpty()
    val linkedReturnTotal = remember(returnableRows, selectedReturnQty.toMap()) {
        returnableRows.mapIndexed { idx, row ->
            val q = selectedReturnQty[idx] ?: 0.0
            val base = q * row.unitPrice
            base * (1.0 + row.gstRate / 100.0)
        }.sum()
    }
    val maxReturnAmount = returnableResp?.maxReturnableAmount ?: Double.MAX_VALUE

    ChopdaModalDialog(
        onDismissRequest = onDismiss,
        title = if (selectedPurchase != null) "Purchase Return (Debit Note)" else "Issue Debit Note",
        subtitle = selectedPurchase?.let { "Linked to ${it.purchaseNumber}" } ?: "Supplier return or rate adjustment",
        widthFraction = 0.95f,
        maxHeightFraction = 0.88f,
        scrollable = true,
        buttons = {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                com.digitalchopda.shared.core.designsystem.ChopdaModalSecondaryButton(
                    text = "Cancel",
                    onClick = onDismiss,
                    enabled = !isSaving,
                    modifier = Modifier.weight(1f)
                )
                com.digitalchopda.shared.core.designsystem.ChopdaModalPrimaryButton(
                    text = if (isSaving) "Issuing..." else "Issue Debit Note",
                    containerColor = BrandPrimaryBlue,
                    enabled = !isSaving && selectedSupplier != null && !isLoadingReturnable,
                    isLoading = isSaving,
                    modifier = Modifier.weight(1.35f),
                    onClick = {
                        val sup = selectedSupplier ?: return@ChopdaModalPrimaryButton
                        val pur = selectedPurchase
                        val gId = if (activeCompany?.multiGodownEnabled == true) selectedGodownId else null
                        val itemsReq = if (pur != null) {
                            returnableRows.mapIndexedNotNull { idx, row ->
                                val q = selectedReturnQty[idx] ?: 0.0
                                if (q > 0.0001) {
                                    ApiCreateDebitNoteItemRequest(
                                        productId = row.productId,
                                        productName = row.productName,
                                        hsnCode = row.hsnCode,
                                        quantity = q,
                                        unitPrice = row.unitPrice,
                                        gstRate = row.gstRate
                                    )
                                } else null
                            }
                        } else {
                            val q = customQtyStr.toDoubleOrNull() ?: 0.0
                            val p = customRateStr.toDoubleOrNull() ?: 0.0
                            if (customItemName.isBlank() || q <= 0.0 || p < 0.0) {
                                emptyList()
                            } else {
                                listOf(
                                    ApiCreateDebitNoteItemRequest(
                                        productName = customItemName.trim(),
                                        quantity = q,
                                        unitPrice = p,
                                        gstRate = customGstRate
                                    )
                                )
                            }
                        }
                        if (itemsReq.isEmpty()) {
                            container.feedbackDriver.showToast(
                                if (pur != null) "Select at least one return item with quantity > 0"
                                else "Enter valid item name, positive quantity, and non-negative rate",
                                isError = true
                            )
                            return@ChopdaModalPrimaryButton
                        }
                        if (pur != null && linkedReturnTotal > maxReturnAmount + 0.05) {
                            container.feedbackDriver.showToast(
                                "Return total (${CurrencyFormatter.formatINR(linkedReturnTotal)}) exceeds remaining returnable cap (${CurrencyFormatter.formatINR(maxReturnAmount)})",
                                isError = true
                            )
                            return@ChopdaModalPrimaryButton
                        }
                        scope.launch {
                            isSaving = true
                            try {
                                val res = purchaseRepository.createDebitNoteRemote(
                                    companyId = companyId,
                                    supplierId = sup.id,
                                    reason = reason,
                                    originalBillNo = pur?.purchaseNumber,
                                    items = itemsReq,
                                    godownId = gId,
                                    purchaseId = pur?.id,
                                    type = if (pur != null) "purchase_return" else "debit_note",
                                    notes = notes.ifBlank { null }
                                )
                                if (res.isSuccess) {
                                    val dnNo = res.getOrNull()?.debitNoteNumber ?: "Debit Note"
                                    onCreated("$dnNo issued")
                                } else {
                                    container.feedbackDriver.showToast(
                                        com.digitalchopda.shared.util.humanizeUserError(res.exceptionOrNull()?.message, "Could not issue debit note."),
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
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Supplier", color = TextMuted, fontWeight = FontWeight.SemiBold, fontSize = 11.5.sp)
            if (suppliers.isEmpty()) {
                Text("No suppliers available yet", color = RubyUdhar, fontSize = 12.sp)
            } else {
                var dnSupplierDropdownOpen by remember { mutableStateOf(false) }
                Box(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(ElevatedSlate)
                            .border(1.dp, if (dnSupplierDropdownOpen) BrandPrimaryBlue else BorderStrokeDark, RoundedCornerShape(10.dp))
                            .clickable { dnSupplierDropdownOpen = !dnSupplierDropdownOpen }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = selectedSupplier?.name ?: "Choose Supplier...",
                            color = if (selectedSupplier != null) DarkNavy else TextMuted,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                        Text(if (dnSupplierDropdownOpen) "▲" else "▼", color = BrandPrimaryBlue, fontSize = 11.sp)
                    }
                    androidx.compose.material3.DropdownMenu(
                        expanded = dnSupplierDropdownOpen,
                        onDismissRequest = { dnSupplierDropdownOpen = false },
                        modifier = Modifier.background(MidnightCardSurface)
                    ) {
                        suppliers.take(150).forEach { sup ->
                            androidx.compose.material3.DropdownMenuItem(
                                text = { Text(sup.name, color = TextWhite, fontSize = 13.sp) },
                                onClick = {
                                    if (selectedSupplier?.id != sup.id) {
                                        selectedSupplier = sup
                                        selectedPurchase = null
                                    }
                                    dnSupplierDropdownOpen = false
                                }
                            )
                        }
                    }
                }
            }

            if (supplierBills.isNotEmpty()) {
                Text("Link Purchase Bill (Enables Stock Return & Qty Caps)", color = TextMuted, fontWeight = FontWeight.SemiBold, fontSize = 11.5.sp)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        val isSel = selectedPurchase == null
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isSel) BrandAccentSoft else ElevatedSlate)
                                .border(1.dp, if (isSel) BrandPrimaryBlue else BorderStrokeDark, RoundedCornerShape(14.dp))
                                .clickable { selectedPurchase = null }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text("Standalone Note", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = if (isSel) BrandPrimaryBlue else TextMuted)
                        }
                    }
                    items(supplierBills, key = { it.id }) { pur ->
                        val isSel = selectedPurchase?.id == pur.id
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isSel) BrandAccentSoft else ElevatedSlate)
                                .border(1.dp, if (isSel) BrandPrimaryBlue else BorderStrokeDark, RoundedCornerShape(14.dp))
                                .clickable { selectedPurchase = pur }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text("${pur.purchaseNumber} (₹${pur.grandTotal.toInt()})", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = if (isSel) BrandPrimaryBlue else DarkNavy)
                        }
                    }
                }
            }

            if (selectedPurchase != null) {
                if (isLoadingReturnable) {
                    Box(modifier = Modifier.fillMaxWidth().padding(18.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = WarningAmber, modifier = Modifier.size(26.dp))
                    }
                } else if (returnableRows.isEmpty() || returnableRows.all { it.remainingReturnableQuantity <= 0.0001 }) {
                    Text(
                        text = "All items on ${selectedPurchase!!.purchaseNumber} have already been returned.",
                        color = RubyUdhar,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                } else {
                    Text(
                        text = "Returnable Cap: ${CurrencyFormatter.formatINR(maxReturnAmount)} • Selected: ${CurrencyFormatter.formatINR(linkedReturnTotal)}",
                        color = if (linkedReturnTotal > maxReturnAmount + 0.05) RubyUdhar else EmeraldJama,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                    returnableRows.forEachIndexed { idx, row ->
                        val rem = row.remainingReturnableQuantity
                        val chosen = selectedReturnQty[idx] ?: 0.0
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(ElevatedSlate)
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(row.productName, color = DarkNavy, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                                Text(
                                    text = "Billed: ${row.purchasedQuantity} • Ret: ${row.returnedQuantity} • Max: $rem @ ₹${row.unitPrice}",
                                    color = if (rem > 0.0) TextSubtle else RubyUdhar,
                                    fontSize = 10.5.sp
                                )
                            }
                            if (rem > 0.0001) {
                                QuantityStepper(
                                    quantity = chosen,
                                    min = 0.0,
                                    max = rem,
                                    onQuantityChange = { selectedReturnQty[idx] = it }
                                )
                            } else {
                                Text("0 left", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            } else {
                if (catalogProducts.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(catalogProducts, key = { it.id }) { prod ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(ElevatedSlate)
                                    .border(1.dp, BorderStrokeDark, RoundedCornerShape(14.dp))
                                    .clickable {
                                        customItemName = prod.name
                                        customRateStr = if (prod.purchasePrice > 0.0) CurrencyFormatter.formatEditableAmount(prod.purchasePrice) else CurrencyFormatter.formatEditableAmount(prod.defaultPrice)
                                        customGstRate = prod.gstRate
                                    }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(prod.name, fontSize = 11.sp, color = DarkNavy, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = customItemName,
                    onValueChange = { customItemName = it },
                    label = { Text("Item / Adjustment Description *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = customQtyStr,
                        onValueChange = { customQtyStr = it },
                        label = { Text("Qty *") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = customRateStr,
                        onValueChange = { customRateStr = it },
                        label = { Text("Rate (₹) *") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(listOf("Purchase Return", "Damaged / Defective", "Rate Difference", "Short Delivery"), key = { it }) { rOpt ->
                    val isSel = reason == rOpt
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isSel) BrandAccentSoft else ElevatedSlate)
                            .border(1.dp, if (isSel) BrandPrimaryBlue else BorderStrokeDark, RoundedCornerShape(14.dp))
                            .clickable { reason = rOpt }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(rOpt, fontSize = 11.sp, color = if (isSel) BrandPrimaryBlue else TextMuted, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes / Reference (Optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            activeCompany?.let { comp ->
                GodownSelectorStrip(
                    company = comp,
                    productRepository = container.productRepository,
                    label = "Deduct Return Stock From Godown",
                    selectedGodownId = selectedGodownId,
                    onSelectGodown = { selectedGodownId = it }
                )
            }
        }
    }
}

@Composable
fun QuickPayPurchaseDialog(
    purchase: Purchase,
    purchaseRepository: PurchaseRepository,
    onDismiss: () -> Unit,
    onPaid: () -> Unit
) {
    val container = LocalChopdaContainer.current
    val scope = rememberCoroutineScope()
    val remainingDue = remember(purchase.id, purchase.grandTotal, purchase.paidAmount) {
        (purchase.grandTotal - purchase.paidAmount).coerceAtLeast(0.0)
    }
    var amountStr by remember(purchase.id, remainingDue) {
        mutableStateOf(CurrencyFormatter.formatEditableAmount(remainingDue))
    }
    var mode by remember { mutableStateOf("CASH") }
    var isPaying by remember { mutableStateOf(false) }

    ChopdaModalDialog(
        onDismissRequest = onDismiss,
        title = "Pay Purchase ${purchase.purchaseNumber}",
        subtitle = "Settle inward supplier bill",
        widthFraction = 0.92f,
        maxHeightFraction = 0.65f,
        scrollable = false,
        buttons = {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                com.digitalchopda.shared.core.designsystem.ChopdaModalSecondaryButton(
                    text = "Cancel",
                    onClick = onDismiss,
                    enabled = !isPaying,
                    modifier = Modifier.weight(1f)
                )
                com.digitalchopda.shared.core.designsystem.ChopdaModalPrimaryButton(
                    text = if (isPaying) "Recording..." else "Record Payout",
                    containerColor = EmeraldJama,
                    enabled = !isPaying,
                    isLoading = isPaying,
                    modifier = Modifier.weight(1.3f),
                    onClick = {
                        val amt = amountStr.toDoubleOrNull() ?: 0.0
                        if (amt <= 0.0) return@ChopdaModalPrimaryButton
                        scope.launch {
                            isPaying = true
                            try {
                                val res = purchaseRepository.payPurchaseBill(
                                    purchaseId = purchase.id,
                                    amount = amt,
                                    paymentMode = mode,
                                    notes = "Paid from Android"
                                )
                                if (res.isSuccess) onPaid()
                                else container.feedbackDriver.showToast(
                                    com.digitalchopda.shared.util.humanizeUserError(res.exceptionOrNull()?.message, "Could not record payment."),
                                    isError = true
                                )
                            } catch (e: CancellationException) {
                                throw e
                            } finally {
                                isPaying = false
                            }
                        }
                    }
                )
            }
        }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Total: ${CurrencyFormatter.formatINR(purchase.grandTotal)} • Paid: ${CurrencyFormatter.formatINR(purchase.paidAmount)} • Due: ${CurrencyFormatter.formatINR(remainingDue)}",
                color = TextMuted,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold
            )
            OutlinedTextField(
                value = amountStr,
                onValueChange = { amountStr = it },
                label = { Text("Payment Amount (₹)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldJama, unfocusedBorderColor = BorderStrokeDark)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                listOf("CASH", "UPI", "BANK").forEach { m ->
                    val sel = mode == m
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (sel) BrandAccentSoft else ElevatedSlate)
                            .border(1.dp, if (sel) BrandPrimaryBlue else BorderStrokeDark, RoundedCornerShape(8.dp))
                            .clickable { mode = m }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(m, color = if (sel) BrandPrimaryBlue else TextMuted, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun CreateEditChallanDialog(
    existingChallan: ApiDeliveryChallanDto? = null,
    customers: List<CustomerEntity>,
    purchaseRepository: PurchaseRepository,
    onDismiss: () -> Unit,
    onSaved: () -> Unit
) {
    val container = LocalChopdaContainer.current
    val scope = rememberCoroutineScope()
    val isEdit = existingChallan != null

    val eligibleCustomers = remember(customers) {
        customers.filter { !it.partyType.equals("supplier", ignoreCase = true) }
    }
    var selectedCustomer by remember {
        mutableStateOf(
            if (existingChallan != null) {
                eligibleCustomers.firstOrNull {
                    it.serverContactId == existingChallan.contactId ||
                        it.name.equals(existingChallan.customerName, ignoreCase = true)
                }
            } else null
        )
    }
    var customerDropdownOpen by remember { mutableStateOf(false) }
    var hasAutoOpenedCustomer by remember { mutableStateOf(false) }
    LaunchedEffect(isEdit, eligibleCustomers.size) {
        if (!isEdit && !hasAutoOpenedCustomer && selectedCustomer == null && eligibleCustomers.isNotEmpty()) {
            kotlinx.coroutines.delay(140L)
            customerDropdownOpen = true
            hasAutoOpenedCustomer = true
        }
    }
    var customerName by remember { mutableStateOf(existingChallan?.customerName ?: selectedCustomer?.name ?: "") }
    var customerPhone by remember { mutableStateOf(existingChallan?.customerPhone ?: selectedCustomer?.phone ?: "") }
    var transportMode by remember { mutableStateOf(existingChallan?.transportMode ?: "Road") }
    var vehicleNumber by remember { mutableStateOf(existingChallan?.vehicleNumber ?: "") }
    var lrNumber by remember { mutableStateOf(existingChallan?.lrNumber ?: "") }
    var ewayBillNo by remember { mutableStateOf(existingChallan?.ewayBillNo ?: "") }
    var billingAddress by remember {
        mutableStateOf(existingChallan?.billingAddress ?: selectedCustomer?.address ?: "")
    }
    var shippingAddress by remember {
        mutableStateOf(
            existingChallan?.shippingAddress
                ?: selectedCustomer?.shippingAddress?.ifBlank { selectedCustomer?.address }
                ?: ""
        )
    }
    var itemName by remember {
        mutableStateOf(existingChallan?.items?.firstOrNull()?.productName ?: "")
    }
    var qtyStr by remember {
        mutableStateOf(
            existingChallan?.items?.firstOrNull()?.quantity?.let {
                if (it % 1.0 == 0.0) it.toInt().toString() else it.toString()
            } ?: "1"
        )
    }
    var priceStr by remember {
        mutableStateOf(existingChallan?.items?.firstOrNull()?.unitPrice?.toString() ?: "0")
    }
    var challanGstRate by remember {
        mutableStateOf(existingChallan?.items?.firstOrNull()?.gstRate ?: 0.0)
    }
    var selectedProductId by remember {
        mutableStateOf(existingChallan?.items?.firstOrNull()?.productId)
    }
    var selectedHsn by remember {
        mutableStateOf(existingChallan?.items?.firstOrNull()?.hsnCode ?: "")
    }
    var isTaxIncluded by remember { mutableStateOf(false) }
    val activeCompanyId = customers.firstOrNull()?.companyId
        ?: container.tokenStorage.getActiveCompanyId()
    val activeCompany by remember { container.companyRepository.getActiveCompanyFlow() }
        .collectAsStateWithLifecycle(initialValue = container.companyRepository.cachedActiveCompany)
    var selectedGodownId by remember { mutableStateOf(existingChallan?.godownId) }
    val catalogProducts by remember(activeCompanyId) {
        container.productRepository.getRecentProducts(activeCompanyId)
    }.collectAsStateWithLifecycle(initialValue = emptyList())
    var notes by remember { mutableStateOf(existingChallan?.notes ?: "") }
    var isSaving by remember { mutableStateOf(false) }

    ChopdaModalDialog(
        onDismissRequest = onDismiss,
        title = if (isEdit) "Edit ${existingChallan!!.challanNumber}" else "New Delivery Challan",
        subtitle = "Dispatch goods without immediate tax invoice"
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (eligibleCustomers.isNotEmpty() && !isEdit) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(ElevatedSlate)
                            .border(1.dp, if (customerDropdownOpen) BrandPrimaryBlue else BorderStrokeDark, RoundedCornerShape(10.dp))
                            .clickable { customerDropdownOpen = !customerDropdownOpen }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = selectedCustomer?.name ?: "Choose Customer...",
                            color = if (selectedCustomer != null) DarkNavy else TextMuted,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                        Text(if (customerDropdownOpen) "▲" else "▼", color = BrandPrimaryBlue, fontSize = 11.sp)
                    }
                    androidx.compose.material3.DropdownMenu(
                        expanded = customerDropdownOpen,
                        onDismissRequest = { customerDropdownOpen = false },
                        modifier = Modifier.background(MidnightCardSurface)
                    ) {
                        eligibleCustomers.take(150).forEach { c ->
                            androidx.compose.material3.DropdownMenuItem(
                                text = { Text(c.name, color = TextWhite, fontSize = 13.sp) },
                                onClick = {
                                    selectedCustomer = c
                                    customerName = c.name
                                    customerPhone = c.phone
                                    billingAddress = c.address
                                    shippingAddress = c.shippingAddress.ifBlank { c.address }
                                    customerDropdownOpen = false
                                }
                            )
                        }
                    }
                }
            }
            OutlinedTextField(
                value = customerName,
                onValueChange = { customerName = it },
                label = { Text("Customer Name *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            if (catalogProducts.isNotEmpty() && !isEdit) {
                Text("Pick from Product Catalog (Optional)", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TextMuted)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(catalogProducts, key = { it.id }) { prod ->
                        val sel = selectedProductId == prod.id || (prod.serverProductId != null && selectedProductId == prod.serverProductId)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (sel) BrandAccentSoft else ElevatedSlate)
                                .border(1.dp, if (sel) BrandPrimaryBlue else BorderStrokeDark, RoundedCornerShape(14.dp))
                                .clickable {
                                    selectedProductId = prod.serverProductId?.takeIf { it > 0L }
                                    itemName = prod.name
                                    selectedHsn = prod.hsnCode.orEmpty()
                                    challanGstRate = prod.gstRate
                                    isTaxIncluded = prod.isTaxIncluded
                                    priceStr = if (prod.defaultPrice % 1.0 == 0.0) prod.defaultPrice.toInt().toString() else prod.defaultPrice.toString()
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "${prod.name} (₹${prod.defaultPrice.toInt()}${if (prod.isTaxIncluded) " Incl." else ""})",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (sel) BrandPrimaryBlue else TextMuted
                            )
                        }
                    }
                }
            }
            OutlinedTextField(
                value = itemName,
                onValueChange = { itemName = it },
                label = { Text("Item / Material Description *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            activeCompany?.let { comp ->
                GodownSelectorStrip(
                    company = comp,
                    productRepository = container.productRepository,
                    label = "Dispatch From Godown",
                    selectedGodownId = selectedGodownId,
                    onSelectGodown = { selectedGodownId = it }
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = qtyStr,
                    onValueChange = { qtyStr = it },
                    label = { Text("Qty *") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = priceStr,
                    onValueChange = { priceStr = it },
                    label = { Text("Rate (₹)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(ElevatedSlate)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val rawP = priceStr.toDoubleOrNull() ?: 0.0
                val qtyV = qtyStr.toDoubleOrNull() ?: 1.0
                val baseP = if (isTaxIncluded && challanGstRate > 0.0) rawP / (1.0 + challanGstRate / 100.0) else rawP
                val totalWithTax = baseP * qtyV * (1.0 + challanGstRate / 100.0)
                Text(
                    text = "Base ${CurrencyFormatter.formatINR(baseP)} × $qtyV + ${challanGstRate.toInt()}% GST = ${CurrencyFormatter.formatINR(totalWithTax)}",
                    fontSize = 10.5.sp,
                    color = EmeraldJama,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = transportMode,
                    onValueChange = { transportMode = it },
                    label = { Text("Transport Mode") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = vehicleNumber,
                    onValueChange = { vehicleNumber = it },
                    label = { Text("Vehicle No.") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = lrNumber,
                    onValueChange = { lrNumber = it },
                    label = { Text("LR / GR No.") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = ewayBillNo,
                    onValueChange = { ewayBillNo = it },
                    label = { Text("E-Way Bill No.") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            OutlinedTextField(
                value = billingAddress,
                onValueChange = { billingAddress = it },
                label = { Text("Billing Address") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = shippingAddress,
                onValueChange = { shippingAddress = it },
                label = { Text("Shipping Address") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Dispatch Notes") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                com.digitalchopda.shared.core.designsystem.ChopdaModalSecondaryButton(
                    text = "Cancel",
                    onClick = onDismiss,
                    enabled = !isSaving,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        val name = customerName.trim()
                        val item = itemName.trim()
                        val qty = qtyStr.toDoubleOrNull() ?: 0.0
                        val price = priceStr.toDoubleOrNull() ?: 0.0
                        if (name.isBlank() || item.isBlank() || qty <= 0.0) {
                            container.feedbackDriver.showToast("Enter customer, item name & valid quantity")
                            return@Button
                        }
                        scope.launch {
                            isSaving = true
                            try {
                                val resolvedServerProductId = selectedProductId?.let { selId ->
                                    catalogProducts.firstOrNull { it.id == selId || it.serverProductId == selId }?.serverProductId ?: selId
                                }
                                val req = com.digitalchopda.shared.network.ApiCreateChallanRequest(
                                    contactId = selectedCustomer?.serverContactId ?: existingChallan?.contactId,
                                    customerName = name,
                                    customerPhone = customerPhone.trim().ifBlank { null },
                                    transportMode = transportMode.trim().ifBlank { "Road" },
                                    vehicleNumber = vehicleNumber.trim().ifBlank { null },
                                    lrNumber = lrNumber.trim().ifBlank { null },
                                    ewayBillNumber = ewayBillNo.trim().ifBlank { null },
                                    billingAddressId = existingChallan?.billingAddressId,
                                    billingAddress = billingAddress.trim().ifBlank { null },
                                    shippingAddressId = existingChallan?.shippingAddressId,
                                    shippingAddress = shippingAddress.trim().ifBlank { billingAddress.trim().ifBlank { null } },
                                    notes = notes.trim().ifBlank { null },
                                    godownId = if (activeCompany?.multiGodownEnabled == true) selectedGodownId else existingChallan?.godownId,
                                    items = listOf(
                                        com.digitalchopda.shared.network.ApiCreateChallanItemRequest(
                                            productId = resolvedServerProductId,
                                            productName = item,
                                            hsnCode = selectedHsn.ifBlank { null },
                                            quantity = qty,
                                            unitPrice = if (isTaxIncluded && challanGstRate > 0.0) {
                                                kotlin.math.round((price / (1.0 + challanGstRate / 100.0)) * 10000.0) / 10000.0
                                            } else price,
                                            gstRate = challanGstRate
                                        )
                                    )
                                )
                                val res = if (isEdit) {
                                    purchaseRepository.updateDeliveryChallan(existingChallan!!.id, req)
                                } else {
                                    purchaseRepository.createDeliveryChallan(req)
                                }
                                res.onSuccess {
                                    container.feedbackDriver.showToast(if (isEdit) "Challan updated" else "Challan created")
                                    onSaved()
                                }.onFailure { err ->
                                    container.feedbackDriver.showToast(
                                        com.digitalchopda.shared.util.humanizeUserError(err.message, "Could not save challan."),
                                        isError = true
                                    )
                                }
                            } catch (e: CancellationException) {
                                throw e
                            } finally {
                                isSaving = false
                            }
                        }
                    },
                    enabled = !isSaving,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandPrimaryBlue,
                        contentColor = Color.White,
                        disabledContainerColor = BrandPrimaryBlue.copy(alpha = 0.45f),
                        disabledContentColor = Color.White.copy(alpha = 0.85f)
                    ),
                    modifier = Modifier.weight(1.3f).height(48.dp)
                ) {
                    Text(if (isSaving) "Saving..." else if (isEdit) "Update Challan" else "Create Challan", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
