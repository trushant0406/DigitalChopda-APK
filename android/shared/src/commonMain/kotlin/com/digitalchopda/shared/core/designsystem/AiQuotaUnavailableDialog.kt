package com.digitalchopda.shared.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Play Store consumption-only compliant informational dialog shown when AI usage
 * is paused (either monthly workspace allowance reached or daily fair-use limit hit).
 *
 * Intentionally contains:
 * - No credit balance math (detailed usage lives in Settings only)
 * - No prices, currency literals, purchase CTAs, or external checkout links
 */
@Composable
fun AiQuotaUnavailableDialog(
    isDailyLimit: Boolean = false,
    onDismissRequest: () -> Unit
) {
    val badgeLabel = if (isDailyLimit) "DAILY FAIR-USE LIMIT" else "WORKSPACE AI USAGE"
    val dialogTitle = if (isDailyLimit) "Daily AI Limit Reached" else "AI Usage Limit Reached"
    val dialogSubtitle = if (isDailyLimit) {
        "Voice Billing & AI Scan reset at midnight IST"
    } else {
        "Voice Billing & AI Scan are currently paused"
    }
    val headline = if (isDailyLimit) {
        "Today's AI limit is complete"
    } else {
        "Workspace AI allowance reached"
    }
    val description = if (isDailyLimit) {
        "Your workspace has reached today's fair-use AI limit. AI features will automatically resume at midnight IST. You can view detailed usage in Settings."
    } else {
        "Your workspace has used its available AI allowance for Voice Billing and AI Bill Scan. You can review your detailed usage breakdown in Settings."
    }
    val unlimitedPerks = listOf(
        "Manual GST Invoices, Quotations & Sales Orders",
        "Express POS Billing & Thermal Receipt Printing",
        "Customer Khata, Payments & WhatsApp Sharing",
        "Full Inventory, Batches & Cloud Sync"
    )

    ChopdaModalDialog(
        onDismissRequest = onDismissRequest,
        title = dialogTitle,
        subtitle = dialogSubtitle,
        icon = if (isDailyLimit) Icons.Default.Info else Icons.Default.AutoAwesome,
        iconTint = WarningAmberInk,
        widthFraction = 0.92f,
        scrollable = true
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(100.dp))
                    .background(WarningAmberBg)
                    .border(1.dp, WarningAmberBorder, RoundedCornerShape(100.dp))
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = WarningAmberInk,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = badgeLabel,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = WarningAmberInk,
                    letterSpacing = 0.8.sp
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = headline,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = DarkNavy,
                    fontSize = 20.sp
                ),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = TextMuted,
                    fontSize = 13.5.sp,
                    lineHeight = 19.sp
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.height(18.dp))

            ChopdaGroupedCard(
                sectionTitle = "Always Included & Unlimited"
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    unlimitedPerks.forEach { perk ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = EmeraldJamaInk,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = perk,
                                fontSize = 12.5.sp,
                                color = DarkNavy,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Neutral non-linked account management notice (matches SubscriptionPlansDialog)
            Text(
                text = "Manage your workspace plan and AI usage from your DigitalChopda web account.",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = TextMuted,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.height(18.dp))

            ChopdaPrimaryButton(
                text = "Got It",
                onClick = onDismissRequest
            )
        }
    }
}
