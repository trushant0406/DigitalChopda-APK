package com.digitalchopda.shared.domain.gst

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalchopda.shared.core.designsystem.BentoAmberInk
import com.digitalchopda.shared.core.designsystem.BentoAmberTint
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk
import com.digitalchopda.shared.core.designsystem.DangerRed
import com.digitalchopda.shared.core.designsystem.RubyUdharBg
import com.digitalchopda.shared.core.designsystem.RubyUdharBorder
import com.digitalchopda.shared.core.designsystem.RubyUdharInk
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextPrimary
import com.digitalchopda.shared.core.designsystem.WarningAmber
import com.digitalchopda.shared.core.designsystem.WarningAmberBorder
import com.digitalchopda.shared.core.network.GstUtils

enum class GstAnomalySeverity { CRITICAL, WARNING, INFO }

data class GstAnomalyItem(
    val id: String,
    val severity: GstAnomalySeverity,
    val title: String,
    val detail: String,
    val actionLabel: String? = null,
    val fixType: String? = null // e.g., "switch_to_igst", "switch_to_split"
)

data class GstGuardLineInput(
    val name: String,
    val gstRate: Double,
    val hsnCode: String?,
    val unitPrice: Double? = null
)

/**
 * Pure KMP real-time GST anomaly guard used across Voice Billing, AI Bill Scan,
 * Create Invoice, and Expenses. Reuses statutory rules from [GstUtils].
 */
object GstAnomalyGuard {
    private val VALID_GST_SLABS = setOf(0.0, 0.25, 3.0, 5.0, 12.0, 18.0, 28.0)

    private val BLOCKED_ITC_KEYWORDS = listOf(
        "petrol", "diesel", "fuel", "car repair", "motor", "vehicle",
        "food", "chai", "tea", "coffee", "restaurant", "catering", "lunch", "dinner", "snack",
        "gym", "club", "health insurance", "personal", "gift", "entertainment"
    )

    fun evaluateInvoice(
        companyGstin: String?,
        companyState: String?,
        partyGstin: String?,
        partyState: String?,
        taxMode: String, // "split" (CGST+SGST) or "igst"
        items: List<GstGuardLineInput>
    ): List<GstAnomalyItem> {
        if (items.isEmpty()) return emptyList()
        val issues = mutableListOf<GstAnomalyItem>()

        val cleanPartyGstin = partyGstin?.trim()?.uppercase().orEmpty()
        val isB2B = cleanPartyGstin.length >= 12
        val hasTaxableItem = items.any { it.gstRate > 0.0 }

        // 1. Party GSTIN validity + checksum check
        if (cleanPartyGstin.isNotEmpty()) {
            if (!GstUtils.isValidGstin(cleanPartyGstin)) {
                issues.add(
                    GstAnomalyItem(
                        id = "invalid_gstin",
                        severity = GstAnomalySeverity.CRITICAL,
                        title = "Invalid Party GSTIN format",
                        detail = "\"$cleanPartyGstin\" should be 15 alphanumeric characters (e.g., 24ABCDE1234F1Z5)."
                    )
                )
            } else if (!GstUtils.hasValidGstinChecksum(cleanPartyGstin)) {
                issues.add(
                    GstAnomalyItem(
                        id = "bad_gstin_checksum",
                        severity = GstAnomalySeverity.WARNING,
                        title = "GSTIN check-digit mismatch",
                        detail = "Verify \"$cleanPartyGstin\" before filing GSTR-1."
                    )
                )
            }
        }

        // 2. Intra-state vs Inter-state tax mode mismatch
        val firmCode = GstUtils.resolveStateCode(companyGstin, companyState)
        val partyCode = GstUtils.resolveStateCode(cleanPartyGstin.ifBlank { null }, partyState)
        if (hasTaxableItem && firmCode != null && partyCode != null) {
            val shouldBeIgst = firmCode != partyCode
            val isCurrentlyIgst = taxMode.equals("igst", ignoreCase = true)
            if (shouldBeIgst && !isCurrentlyIgst) {
                val pState = GstUtils.getStateByCode(partyCode) ?: "State $partyCode"
                issues.add(
                    GstAnomalyItem(
                        id = "tax_mode_igst",
                        severity = GstAnomalySeverity.CRITICAL,
                        title = "Inter-state supply needs IGST",
                        detail = "Party is in $pState ($partyCode) while firm is $firmCode. Switch from CGST+SGST to IGST.",
                        actionLabel = "Switch to IGST",
                        fixType = "switch_to_igst"
                    )
                )
            } else if (!shouldBeIgst && isCurrentlyIgst) {
                val pState = GstUtils.getStateByCode(partyCode) ?: "State $partyCode"
                issues.add(
                    GstAnomalyItem(
                        id = "tax_mode_split",
                        severity = GstAnomalySeverity.CRITICAL,
                        title = "Same-state supply needs CGST+SGST",
                        detail = "Both firm and party are in $pState ($partyCode). Switch from IGST to CGST+SGST.",
                        actionLabel = "Use CGST+SGST",
                        fixType = "switch_to_split"
                    )
                )
            }
        }

        // 3. Non-standard GST slab check
        val weirdSlabs = items.filter { it.gstRate !in VALID_GST_SLABS }
        if (weirdSlabs.isNotEmpty()) {
            val sample = weirdSlabs.take(2).joinToString(", ") { "${it.name} (${it.gstRate}%)" }
            issues.add(
                GstAnomalyItem(
                    id = "non_standard_slab",
                    severity = GstAnomalySeverity.WARNING,
                    title = "Unusual GST rate (${weirdSlabs.size} item${if (weirdSlabs.size == 1) "" else "s"})",
                    detail = "Standard slabs are 0, 5, 12, 18, 28%. Check: $sample."
                )
            )
        }

        // 4. Missing HSN/SAC on B2B invoices
        if (isB2B) {
            val missingHsn = items.filter { it.hsnCode.isNullOrBlank() }
            if (missingHsn.isNotEmpty()) {
                val names = missingHsn.take(2).joinToString(", ") { it.name }
                issues.add(
                    GstAnomalyItem(
                        id = "missing_hsn_b2b",
                        severity = GstAnomalySeverity.WARNING,
                        title = "Missing HSN on B2B bill (${missingHsn.size})",
                        detail = "GSTR-1 B2B table requires HSN/SAC codes. Add for: $names${if (missingHsn.size > 2) "…" else ""}."
                    )
                )
            }
        }

        // 5. Missing/zero unit price guard
        val missingRates = items.filter { it.unitPrice == null || it.unitPrice <= 0.0 }
        if (missingRates.isNotEmpty()) {
            issues.add(
                GstAnomalyItem(
                    id = "missing_rate",
                    severity = GstAnomalySeverity.INFO,
                    title = "${missingRates.size} item${if (missingRates.size == 1) "" else "s"} without rate",
                    detail = "Tap item to enter price before finalizing: ${missingRates.first().name}."
                )
            )
        }

        return issues
    }

    /**
     * Quick hint detector for Sec 17(5) blocked ITC on expense/purchase scans.
     */
    fun checkExpenseItcHint(description: String, gstRate: Double): GstAnomalyItem? {
        if (gstRate <= 0.0) return null
        val lower = description.lowercase()
        val hit = BLOCKED_ITC_KEYWORDS.firstOrNull { lower.contains(it) } ?: return null
        return GstAnomalyItem(
            id = "sec_17_5_hint",
            severity = GstAnomalySeverity.WARNING,
            title = "Possible Sec 17(5) Blocked ITC",
            detail = "Detected \"$hit\" with ${gstRate.toInt()}% GST — ITC may be ineligible unless used for taxable outward supply."
        )
    }
}

/**
 * Compact collapsible inline GST Guard banner for Voice, Scan, and CreateInvoice screens.
 */
@Composable
fun GstAnomalyInlineBanner(
    anomalies: List<GstAnomalyItem>,
    onApplyFix: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (anomalies.isEmpty()) return
    val hasCritical = anomalies.any { it.severity == GstAnomalySeverity.CRITICAL }
    var expanded by remember(anomalies.size, hasCritical) { mutableStateOf(hasCritical) }

    val bg = if (hasCritical) RubyUdharBg else BentoAmberTint
    val border = if (hasCritical) RubyUdharBorder else WarningAmberBorder
    val accent = if (hasCritical) DangerRed else WarningAmber
    val ink = if (hasCritical) RubyUdharInk else BentoAmberInk

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(1.dp, border),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Security,
                    contentDescription = "GST Guard",
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "GST Guard · ${anomalies.size} check${if (anomalies.size == 1) "" else "s"}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = ink,
                    modifier = Modifier.weight(1f)
                )
                if (!expanded) {
                    Text(
                        text = anomalies.first().title,
                        fontSize = 11.sp,
                        color = ink.copy(alpha = 0.85f),
                        maxLines = 1
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = ink,
                    modifier = Modifier.size(18.dp)
                )
            }

            if (expanded) {
                Column(
                    modifier = Modifier.padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    anomalies.forEach { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                                Text(
                                    text = item.title,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = item.detail,
                                    fontSize = 10.5.sp,
                                    color = TextMuted,
                                    lineHeight = 14.sp
                                )
                            }
                            if (item.actionLabel != null && item.fixType != null && onApplyFix != null) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(BrandPrimaryBlue)
                                        .clickable { onApplyFix(item.fixType) }
                                        .padding(horizontal = 8.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = item.actionLabel,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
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
