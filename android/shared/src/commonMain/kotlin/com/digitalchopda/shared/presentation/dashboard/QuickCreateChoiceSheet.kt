package com.digitalchopda.shared.presentation.dashboard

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.RequestQuote
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalchopda.shared.core.designsystem.ChopdaBorder
import com.digitalchopda.shared.core.designsystem.ChopdaMethodChoiceCard
import com.digitalchopda.shared.core.designsystem.ChopdaSurface
import com.digitalchopda.shared.core.designsystem.ChopdaSurfaceVariant
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextPrimary

/**
 * SpeakBill-inspired creation method bottom sheet triggered by the center Dock Orb
 * or Billing Hub "+" button. Highlights Voice Billing (AI FAST) above manual entry.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickCreateChoiceSheet(
    onDismiss: () -> Unit,
    onVoiceBilling: () -> Unit,
    onScanBill: () -> Unit = {},
    onManualInvoice: () -> Unit,
    onQuotation: () -> Unit,
    onPurchaseBill: () -> Unit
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
                .navigationBarsPadding()
                .padding(horizontal = 18.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Create Sales Invoice",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Choose your preferred creation method",
                        fontSize = 13.sp,
                        color = TextMuted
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
                subtitle = "Speak naturally in Gujarati, Hindi or English",
                icon = Icons.Default.Mic,
                highlighted = true,
                badgeText = "AI FAST",
                onClick = onVoiceBilling
            )

            ChopdaMethodChoiceCard(
                title = "Scan Bill / Parchi",
                subtitle = "Photo or PDF of handwritten slip, purchase or receipt",
                icon = Icons.Default.DocumentScanner,
                highlighted = true,
                badgeText = "AI OCR",
                onClick = onScanBill
            )

            ChopdaMethodChoiceCard(
                title = "Manual Entry",
                subtitle = "Standard itemized GST invoice entry",
                icon = Icons.Default.EditNote,
                onClick = onManualInvoice
            )

            ChopdaMethodChoiceCard(
                title = "Quotation / Estimate",
                subtitle = "Draft quote without deducting stock",
                icon = Icons.Default.RequestQuote,
                onClick = onQuotation
            )

            ChopdaMethodChoiceCard(
                title = "Purchase Bill",
                subtitle = "Record supplier inward bill & stock",
                icon = Icons.Default.ShoppingCart,
                onClick = onPurchaseBill
            )
        }
    }
}
