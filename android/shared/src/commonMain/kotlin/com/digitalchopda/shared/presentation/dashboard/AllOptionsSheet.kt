package com.digitalchopda.shared.presentation.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.RequestQuote
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalchopda.shared.core.designsystem.BentoAmberInk
import com.digitalchopda.shared.core.designsystem.BentoAmberTint
import com.digitalchopda.shared.core.designsystem.BentoBlueTint
import com.digitalchopda.shared.core.designsystem.BentoEmeraldInk
import com.digitalchopda.shared.core.designsystem.BentoEmeraldTint
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk
import com.digitalchopda.shared.core.designsystem.ChopdaBorder
import com.digitalchopda.shared.core.designsystem.ChopdaSurface
import com.digitalchopda.shared.core.designsystem.ChopdaSurfaceVariant
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextPrimary
import com.digitalchopda.shared.core.designsystem.bouncyClick

private data class QuickOptionItem(
    val label: String,
    val icon: ImageVector,
    val badge: String? = null,
    val tintBg: Color = Color.Unspecified,
    val tintIcon: Color = Color.Unspecified,
    val onClick: () -> Unit
)

/**
 * Categorized "All Options" quick launcher sheet inspired by modern billing apps.
 * Surfaces Sales, Purchase, and Finance & GST workflows in one clean scannable grid.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllOptionsSheet(
    onDismiss: () -> Unit,
    onCreateInvoice: () -> Unit,
    onCreateQuotation: () -> Unit,
    onCreateCreditNote: () -> Unit,
    onOpenBillingHub: () -> Unit,
    onOpenParties: () -> Unit,
    onRecordPurchase: () -> Unit,
    onOpenProducts: () -> Unit,
    onOpenCashAndBank: () -> Unit,
    onOpenExpenses: () -> Unit = {},
    onOpenCashierShift: () -> Unit = {},
    onOpenGstReports: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenInvoiceSettings: () -> Unit,
    onOpenVoiceBilling: () -> Unit,
    onOpenAiScan: (mode: String) -> Unit = {}
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ChopdaSurface,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 6.dp)
                    .size(width = 40.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(ChopdaBorder)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 18.dp)
                .padding(bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "All Actions",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Quick access to billing, inventory & GST",
                        fontSize = 12.5.sp,
                        color = TextMuted
                    )
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(ChopdaSurfaceVariant)
                        .clickable { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = TextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            OptionGroupCard(
                title = "Sales",
                items = listOf(
                    QuickOptionItem(
                        label = "Voice Bill",
                        icon = Icons.Default.Mic,
                        badge = "AI",
                        tintBg = BentoBlueTint,
                        tintIcon = BrandPrimaryBlue
                    ) { onDismiss(); onOpenVoiceBilling() },
                    QuickOptionItem(
                        label = "AI Scan",
                        icon = Icons.Default.DocumentScanner,
                        badge = "OCR",
                        tintBg = BentoBlueTint,
                        tintIcon = BrandPrimaryBlue
                    ) { onDismiss(); onOpenAiScan("sales_bill") },
                    QuickOptionItem(
                        label = "New Invoice",
                        icon = Icons.Default.Bolt,
                        tintBg = BentoBlueTint,
                        tintIcon = BrandPrimaryBlue
                    ) { onDismiss(); onCreateInvoice() },
                    QuickOptionItem(
                        label = "Quotation",
                        icon = Icons.Default.RequestQuote
                    ) { onDismiss(); onCreateQuotation() },
                    QuickOptionItem(
                        label = "Sales Bills",
                        icon = Icons.Default.Description
                    ) { onDismiss(); onOpenBillingHub() },
                    QuickOptionItem(
                        label = "Credit Note",
                        icon = Icons.AutoMirrored.Filled.ReceiptLong
                    ) { onDismiss(); onCreateCreditNote() },
                    QuickOptionItem(
                        label = "Parties",
                        icon = Icons.Default.People
                    ) { onDismiss(); onOpenParties() }
                )
            )

            OptionGroupCard(
                title = "Purchase & Stock",
                items = listOf(
                    QuickOptionItem(
                        label = "New Purchase",
                        icon = Icons.Default.ShoppingCart,
                        tintBg = BentoAmberTint,
                        tintIcon = BentoAmberInk
                    ) { onDismiss(); onRecordPurchase() },
                    QuickOptionItem(
                        label = "Inventory",
                        icon = Icons.Default.Inventory2
                    ) { onDismiss(); onOpenProducts() },
                    QuickOptionItem(
                        label = "Purchase Bills",
                        icon = Icons.Default.Receipt
                    ) { onDismiss(); onOpenBillingHub() }
                )
            )

            OptionGroupCard(
                title = "Finance & Settings",
                items = listOf(
                    QuickOptionItem(
                        label = "Cash & Bank",
                        icon = Icons.Default.AccountBalance,
                        tintBg = BentoEmeraldTint,
                        tintIcon = BentoEmeraldInk
                    ) { onDismiss(); onOpenCashAndBank() },
                    QuickOptionItem(
                        label = "Expenses",
                        icon = Icons.Default.Payments,
                        tintBg = BentoAmberTint,
                        tintIcon = BentoAmberInk
                    ) { onDismiss(); onOpenExpenses() },
                    QuickOptionItem(
                        label = "Cashier Shift",
                        icon = Icons.Default.PointOfSale,
                        tintBg = BentoBlueTint,
                        tintIcon = BrandPrimaryBlue
                    ) { onDismiss(); onOpenCashierShift() },
                    QuickOptionItem(
                        label = "GST Reports",
                        icon = Icons.Default.Assessment,
                        tintBg = BentoBlueTint,
                        tintIcon = BrandPrimaryBlue
                    ) { onDismiss(); onOpenGstReports() },
                    QuickOptionItem(
                        label = "Bill Design",
                        icon = Icons.Default.Tune
                    ) { onDismiss(); onOpenInvoiceSettings() },
                    QuickOptionItem(
                        label = "Settings",
                        icon = Icons.Default.Settings
                    ) { onDismiss(); onOpenSettings() }
                )
            )
        }
    }
}

@Composable
private fun OptionGroupCard(
    title: String,
    items: List<QuickOptionItem>
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.Bold,
            color = BrandPrimaryBlueInk,
            modifier = Modifier.padding(start = 2.dp)
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = ChopdaSurfaceVariant.copy(alpha = 0.65f),
            border = BorderStroke(1.dp, ChopdaBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 14.dp, horizontal = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items.chunked(4).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        rowItems.forEach { item ->
                            val bg = if (item.tintBg != Color.Unspecified) item.tintBg else ChopdaSurface
                            val iconTint = if (item.tintIcon != Color.Unspecified) item.tintIcon else BrandPrimaryBlue
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .bouncyClick(onClick = item.onClick)
                                    .padding(vertical = 2.dp, horizontal = 2.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box {
                                    Box(
                                        modifier = Modifier
                                            .size(50.dp)
                                            .clip(CircleShape)
                                            .background(bg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = item.icon,
                                            contentDescription = item.label,
                                            tint = iconTint,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    if (!item.badge.isNullOrBlank()) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(BrandPrimaryBlue)
                                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                        ) {
                                            Text(
                                                text = item.badge,
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = item.label,
                                    fontSize = 11.sp,
                                    lineHeight = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        repeat(4 - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}
