package com.digitalchopda.shared.presentation.billing

import com.digitalchopda.shared.platformFormatDate

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalchopda.shared.core.designsystem.BorderStrokeDark
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk
import com.digitalchopda.shared.core.designsystem.ChopdaBorder
import com.digitalchopda.shared.core.designsystem.ChopdaModalDialog
import com.digitalchopda.shared.core.designsystem.ChopdaModalPrimaryButton
import com.digitalchopda.shared.core.designsystem.ChopdaSurfaceVariant
import com.digitalchopda.shared.core.designsystem.ElevatedSlate
import com.digitalchopda.shared.core.designsystem.EmeraldJama
import com.digitalchopda.shared.core.designsystem.EmeraldJamaInk
import com.digitalchopda.shared.core.designsystem.FONT_FEATURE_TABULAR_NUMBERS
import com.digitalchopda.shared.core.designsystem.RubyUdharInk
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextPrimary
import com.digitalchopda.shared.data.repository.BillingRepository
import com.digitalchopda.shared.domain.model.OrderRevision
import com.digitalchopda.shared.util.CurrencyFormatter
import kotlinx.coroutines.flow.collectLatest

/**
 * 📜 Invoice Revision History Modal
 * Shows chronological audit trail of item modifications, price deltas, and payment preservation
 * Parity with Web Platform's InvoiceRevisionHistoryModal.jsx
 */
@Composable
fun InvoiceRevisionHistoryDialog(
    invoiceId: Long,
    invoiceNumber: String,
    billingRepository: BillingRepository,
    onDismiss: () -> Unit
) {
    var revisions by remember { mutableStateOf<List<OrderRevision>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(invoiceId) {
        billingRepository.getInvoiceRevisions(invoiceId).collectLatest { list ->
            revisions = list
            isLoading = false
        }
    }

    ChopdaModalDialog(
        onDismissRequest = onDismiss,
        title = "Revision History",
        subtitle = "Invoice: $invoiceNumber",
        icon = Icons.Default.History,
        iconTint = BrandPrimaryBlue,
        widthFraction = 0.94f,
        maxHeightFraction = 0.88f,
        scrollable = false,
        buttons = {
            ChopdaModalPrimaryButton(
                text = "Close",
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            )
        }
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
                // Payment Preservation Guarantee Notice
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = EmeraldJama.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldJama.copy(alpha = 0.25f))
                ) {
                    Text(
                        text = "🔒 Payment Preservation Guarantee: Previous cash/UPI payments and settlements remain 100% intact across revisions.",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = EmeraldJamaInk,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp
                        ),
                        modifier = Modifier.padding(10.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (isLoading) {
                    Box(modifier = Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = BrandPrimaryBlue, strokeWidth = 2.dp)
                    }
                } else if (revisions.isEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "No edits recorded",
                                style = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary, fontWeight = FontWeight.Bold)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "This invoice is in its original issued state (Revision 0).",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(
                            items = revisions,
                            key = { it.id }
                        ) { rev ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = ChopdaSurfaceVariant,
                                shape = RoundedCornerShape(16.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, ChopdaBorder)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(BrandPrimaryBlue.copy(alpha = 0.14f))
                                                .padding(horizontal = 9.dp, vertical = 3.dp)
                                        ) {
                                            Text(
                                                text = "Rev #${rev.revisionNumber}",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    color = BrandPrimaryBlueInk,
                                                    fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                                                )
                                            )
                                        }

                                        Text(
                                            text = platformFormatDate(rev.createdAt, "dd MMM yyyy, hh:mm a"),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = TextMuted,
                                                fontSize = 10.sp,
                                                fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                                            )
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    if (!rev.reason.isNullOrBlank()) {
                                        Text(
                                            text = "Reason: ${rev.reason}",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontWeight = FontWeight.Medium,
                                                color = TextPrimary
                                            )
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Previous: ${CurrencyFormatter.formatINR(rev.previousTotal)}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = TextMuted,
                                                fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                                            )
                                        )

                                        val isPositive = rev.deltaAmount >= 0.0
                                        Text(
                                            text = "${if (isPositive) "+" else ""}${CurrencyFormatter.formatINR(rev.deltaAmount)}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = if (isPositive) EmeraldJamaInk else RubyUdharInk,
                                                fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                                            )
                                        )

                                        Text(
                                            text = "New: ${CurrencyFormatter.formatINR(rev.newTotal)}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = TextPrimary,
                                                fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
        }
    }
}
