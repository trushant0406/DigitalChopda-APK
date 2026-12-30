package com.digitalchopda.shared.presentation.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import com.digitalchopda.shared.core.designsystem.ChopdaBorder
import com.digitalchopda.shared.core.designsystem.ChopdaBorderSubtle
import com.digitalchopda.shared.core.designsystem.ChopdaIconAccent
import com.digitalchopda.shared.core.designsystem.ChopdaLayoutTokens
import com.digitalchopda.shared.core.designsystem.ChopdaMethodChoiceCard
import com.digitalchopda.shared.core.designsystem.ChopdaSurface
import com.digitalchopda.shared.core.designsystem.ChopdaSurfaceVariant
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextPrimary
import com.digitalchopda.shared.core.designsystem.TextSubtle
import com.digitalchopda.shared.core.designsystem.bouncyClick
import com.digitalchopda.shared.core.designsystem.resolveChopdaIconTone

/**
 * Create Sales Invoice bottom sheet triggered by the center Dock Orb (full quick actions)
 * or Sales Invoices "+" FAB ([salesInvoiceOnly] = true, focused 2-card Voice + Manual view).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickCreateChoiceSheet(
    onDismiss: () -> Unit,
    onVoiceBilling: () -> Unit,
    onScanBill: () -> Unit = {},
    onManualInvoice: () -> Unit,
    onQuotation: () -> Unit = {},
    onPurchaseBill: () -> Unit = {},
    salesInvoiceOnly: Boolean = false
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = Modifier
            .statusBarsPadding()
            .padding(top = 8.dp),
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
                .navigationBarsPadding()
                .padding(horizontal = ChopdaLayoutTokens.ScreenPadding)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Create Sales Invoice",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (salesInvoiceOnly) {
                            "Choose voice AI or manual entry"
                        } else {
                            "Choose your preferred creation method"
                        },
                        fontSize = 13.sp,
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(ChopdaSurfaceVariant)
                        .clickable(onClick = onDismiss),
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

            ChopdaMethodChoiceCard(
                title = "Voice Billing",
                subtitle = "Speak naturally to generate invoice",
                icon = Icons.Default.Mic,
                highlighted = true,
                badgeText = "AI FAST",
                onClick = onVoiceBilling
            )

            ChopdaMethodChoiceCard(
                title = "Manual Entry",
                subtitle = "Standard itemized invoice entry",
                icon = Icons.Default.EditNote,
                onClick = onManualInvoice
            )

            if (!salesInvoiceOnly) {
                val indigoTone = resolveChopdaIconTone(ChopdaIconAccent.INDIGO)
                val blueTone = resolveChopdaIconTone(ChopdaIconAccent.BLUE)
                val tealTone = resolveChopdaIconTone(ChopdaIconAccent.TEAL)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = ChopdaBorderSubtle,
                        thickness = 1.dp
                    )
                    Text(
                        text = "More options",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextSubtle,
                        maxLines = 1
                    )
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = ChopdaBorderSubtle,
                        thickness = 1.dp
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CompactQuickCreateTile(
                        title = "Scan Bill",
                        subtitle = "Snap receipt to fill",
                        icon = Icons.Default.DocumentScanner,
                        iconBg = indigoTone.background,
                        iconTint = indigoTone.content,
                        onClick = onScanBill,
                        modifier = Modifier.weight(1f)
                    )
                    CompactQuickCreateTile(
                        title = "Quotation",
                        subtitle = "Draft quote",
                        icon = Icons.Default.Description,
                        iconBg = blueTone.background,
                        iconTint = blueTone.content,
                        onClick = onQuotation,
                        modifier = Modifier.weight(1f)
                    )
                    CompactQuickCreateTile(
                        title = "Purchase",
                        subtitle = "Inward bill",
                        icon = Icons.Default.ShoppingCart,
                        iconBg = tealTone.background,
                        iconTint = tealTone.content,
                        onClick = onPurchaseBill,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactQuickCreateTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .bouncyClick(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = ChopdaSurface,
        border = BorderStroke(1.dp, ChopdaBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = title,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                fontSize = 10.5.sp,
                lineHeight = 13.sp,
                color = TextSubtle,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

