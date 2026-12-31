package com.digitalchopda.shared.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalchopda.shared.network.ApiSubscriptionPlanDto

/**
 * Checks whether creating another company/firm is allowed under the current plan tier.
 * Mirrors backend `businesses.js` (STARTER = 1, PRO = 5, ENTERPRISE = unlimited when not TRIAL/LIFETIME).
 * Returns null if allowed, or a neutral informational message if the limit is reached.
 */
fun checkCompanyCreationLimitMessage(
    planTier: String,
    subscriptionStatus: String?,
    currentCompanyCount: Int
): String? {
    val statusUpper = subscriptionStatus?.uppercase().orEmpty()
    if (statusUpper == "TRIAL" || statusUpper == "LIFETIME") return null
    return when (planTier.uppercase()) {
        "STARTER" -> if (currentCompanyCount >= 1) {
            "Starter Pro workspaces support 1 company. Additional companies are included in Growth Pro (up to 5) and Multi-Firm Enterprise (unlimited). Manage your workspace plan from your DigitalChopda web account."
        } else null
        "PRO" -> if (currentCompanyCount >= 5) {
            "Growth Pro workspaces support up to 5 companies. Unlimited companies are included in Multi-Firm Enterprise. Manage your workspace plan from your DigitalChopda web account."
        } else null
        else -> null
    }
}

/**
 * Modern Subscription & Plan status card displayed below Company Name in Settings.
 */
object PlanFeatureGate {
    fun normalizedTier(planTier: String): String {
        val t = planTier.uppercase().trim()
        return when {
            t.contains("ENTERPRISE") -> "ENTERPRISE"
            t.contains("PRO") || t.contains("GROWTH") -> "PRO"
            t.contains("STARTER") -> "STARTER"
            else -> "PRO"
        }
    }

    fun isStarterPlan(planTier: String, isExpired: Boolean = false): Boolean =
        !isExpired && normalizedTier(planTier) == "STARTER"

    fun isEnterprisePlan(planTier: String, isExpired: Boolean = false): Boolean =
        !isExpired && normalizedTier(planTier) == "ENTERPRISE"
}

@Composable
fun SubscriptionStatusCard(
    planTier: String,
    status: String,
    daysLeft: Int,
    isExpired: Boolean,
    onUpgradeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tierKey = PlanFeatureGate.normalizedTier(planTier)
    val displayTierName = when (tierKey) {
        "ENTERPRISE" -> "Multi-Firm Enterprise"
        "PRO" -> "Growth Pro"
        else -> "Starter Pro"
    }

    val (tierBg, tierBorder, tierText) = when (tierKey) {
        "ENTERPRISE" -> Triple(AccentPurpleBg, AccentPurpleBorder, AccentPurpleInk)
        "PRO" -> Triple(WarningAmberBg, WarningAmberBorder, WarningAmberInk)
        else -> Triple(BrandAccentSoft, BrandPrimaryBlueBorder, BrandPrimaryBlueInk)
    }

    val statusPillBg = when {
        isExpired -> RubyUdharBg
        status.equals("ACTIVE", ignoreCase = true) || status.equals("LIFETIME", ignoreCase = true) -> EmeraldJamaBg
        daysLeft <= 5 -> WarningAmberBg
        else -> BrandAccentSoft
    }

    val statusPillColor = when {
        isExpired -> RubyUdharInk
        status.equals("ACTIVE", ignoreCase = true) || status.equals("LIFETIME", ignoreCase = true) -> EmeraldJamaInk
        daysLeft <= 5 -> WarningAmberInk
        else -> BrandPrimaryBlueInk
    }

    val statusLabel = when {
        isExpired -> "Plan Inactive"
        status.equals("LIFETIME", ignoreCase = true) -> "Lifetime License"
        status.equals("ACTIVE", ignoreCase = true) -> "Active Plan"
        else -> "Free Trial"
    }

    ChopdaCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 14.dp,
        borderColor = if (isExpired) DangerRed.copy(alpha = 0.4f) else BorderStrokeDark,
        backgroundColor = MidnightCardSurface,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(14.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header: Gem Icon, Plan Name, Status Pill & Tier Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(tierBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Diamond,
                            contentDescription = null,
                            tint = tierText,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = displayTierName,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    fontSize = 14.5.sp
                                )
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isExpired) {
                                "Workspace plan inactive. Manage your plan from your DigitalChopda web account."
                            } else if (status.equals("ACTIVE", ignoreCase = true) || status.equals("LIFETIME", ignoreCase = true)) {
                                when (tierKey) {
                                    "ENTERPRISE" -> "Unlimited Firms • 24/7 WhatsApp Bot • Full Suite"
                                    "PRO" -> "Up to 5 Firms • POS, Logistics & CA Reports"
                                    else -> "Single-Firm GST Billing, Khata & Catalog PDF"
                                }
                            } else {
                                "$daysLeft days left in free activation trial"
                            },
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = if (isExpired) DangerRed else TextSubtle,
                                fontSize = 11.5.sp,
                                lineHeight = 15.sp,
                                fontWeight = if (isExpired) FontWeight.SemiBold else FontWeight.Normal
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(statusPillBg)
                        .border(0.8.dp, statusPillColor.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 7.dp, vertical = 2.5.dp)
                ) {
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = statusPillColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Progress Bar (if trial or standard validity)
            if (!status.equals("LIFETIME", ignoreCase = true)) {
                val totalCycleDays = if (status.equals("ACTIVE", ignoreCase = true) && daysLeft > 35) 365 else 30
                val clampedDays = daysLeft.coerceIn(0, totalCycleDays)
                val progressFraction = (clampedDays.toFloat() / totalCycleDays.toFloat()).coerceIn(0f, 1f)

                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isExpired) "0 Days Remaining" else "$daysLeft of $totalCycleDays Days Remaining",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (isExpired) DangerRed else TextMuted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                        Text(
                            text = if (isExpired) "Expired" else "${(progressFraction * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (isExpired) DangerRed else BrandPrimaryBlue,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(100.dp))
                            .background(ElevatedSlate)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progressFraction)
                                .height(6.dp)
                                .clip(RoundedCornerShape(100.dp))
                                .background(
                                    when {
                                        isExpired -> DangerRed
                                        status.equals("ACTIVE", ignoreCase = true) -> EmeraldJama
                                        daysLeft <= 5 -> WarningAmber
                                        else -> BrandPrimaryBlue
                                    }
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
            }

            // Quick Perks Pill Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val perks = when (tierKey) {
                    "ENTERPRISE" -> listOf("Unlimited Firms", "24/7 WA Bot", "POS & GST")
                    "PRO" -> listOf("POS Thermal", "Multi-Godown", "CA Reports")
                    else -> listOf("GST Invoices", "Khata & UPI", "Catalog PDF")
                }
                perks.forEach { perk ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(ElevatedSlate)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "✓ $perk",
                            fontSize = 10.sp,
                            color = TextSubtle,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (isExpired) {
                ChopdaDangerButton(
                    text = "View Plan Entitlements",
                    icon = Icons.Default.Diamond,
                    onClick = onUpgradeClick
                )
            } else {
                ChopdaPrimaryButton(
                    text = "View Plan Entitlements",
                    icon = Icons.Default.Diamond,
                    onClick = onUpgradeClick
                )
            }
        }
    }
}

/**
 * Read-only Workspace Plan & Entitlements Dialog (Play Store consumption-only compliant).
 */
@Composable
fun SubscriptionPlansDialog(
    isOpen: Boolean,
    currentPlanTier: String,
    firmName: String,
    onDismissRequest: () -> Unit
) {
    if (!isOpen) return

    val normalizedCurrent = PlanFeatureGate.normalizedTier(currentPlanTier)
    val defaultPlans = remember {
        listOf(
            ApiSubscriptionPlanDto(
                key = "STARTER",
                name = "Starter Pro",
                tagline = "Complete single-firm GST billing, Khata, catalog PDF & automated WhatsApp reminders",
                popular = false,
                features = listOf(
                    "1,000 AI Credits/mo (Up to 100 min Voice Billing or 500 AI Bill Scans)",
                    "1 Registered Company Workspace (Dedicated GSTIN & Prefix)",
                    "Unlimited GST Tax Invoices, Dual-Mode PDFs & Dynamic UPI QR",
                    "Safe Invoice Edit/Delete with Revision Audit Trail",
                    "Quotations / Estimates, Sales Orders & Credit Notes (Returns)",
                    "Purchases, Purchase Orders, Debit Notes & Expense Vouchers",
                    "Unlimited Customers & Suppliers (Digital Khata Ledger)",
                    "FIFO Multi-Invoice Settlement (Partial Pay, TDS/TCS & Discounts)",
                    "Customer Self-Service Khata Portal (Magic Link & UPI Pay)",
                    "Product & Service Inventory (Wholesale Tiers, Party Pricing & Excel Import)",
                    "Digital Product Catalog Access & A4 PDF Sharing (No Storefront)",
                    "Automated WhatsApp & Email Bills, Receipts & Payment Reminders",
                    "Android Companion App & Offline-First Cloud Sync"
                )
            ),
            ApiSubscriptionPlanDto(
                key = "PRO",
                name = "Growth Pro",
                tagline = "Starter Pro + Online Digital Store, Express Counter & 25 CA/GST Reports",
                popular = true,
                features = listOf(
                    "Everything in Starter Pro included",
                    "3,000 AI Credits/mo (Up to 300 min Voice Billing or 1,500 AI Bill Scans)",
                    "Up to 5 Registered Company Workspaces (1-Click Switcher)",
                    "Zero-Commission Online Digital Storefront & Order Inbox (/store)",
                    "Express Billing Counter, Multi-Bill Hold, Cashier Shifts & Thermal Bills (58mm/80mm)",
                    "4-Up A4 Shipping Labels, Barcode Printing & Low-Stock Reorder Radar",
                    "Near-Expiry / FEFO Batch Tracking & Serial / Dual-IMEI Warranty Tracking",
                    "Delivery Challans & Dispatch Logistics (1-Click Convert to Tax Invoice)",
                    "Multi-Godown Warehouses & Inter-Godown Stock Transfers",
                    "25+ GST & CA Reports: GSTR-1 JSON, 4-Way GSTR-2B Match & GSTR-3B Rule 88A",
                    "Pre-Filing Anomaly Check, Tally/Busy XML & 1-Click 9-File CA Audit ZIP",
                    "CBIC E-Invoice IRP JSON/QR, NIC E-Way Bill JSON & Two-Way B2B Handshake"
                )
            ),
            ApiSubscriptionPlanDto(
                key = "ENTERPRISE",
                name = "Multi-Firm Enterprise",
                tagline = "Combined Starter + Growth Pro with Unlimited Firms, 24/7 WhatsApp Bot & Priority Support",
                popular = false,
                features = listOf(
                    "Everything in Starter Pro & Growth Pro combined",
                    "6,000 AI Credits/mo (Up to 600 min Voice Billing or 3,000 AI Bill Scans)",
                    "Unlimited Company Creation & Instant Multi-Firm Switcher",
                    "24/7 WhatsApp Self-Service Customer Bot (UPI QR, Khata Passbook & Re-Order)",
                    "Unlimited Online Digital Storefronts & 24/7 WhatsApp Bot Sessions per Firm",
                    "Unlimited Express Billing Terminals & Multi-Branch Cashier Shifts",
                    "Multi-Warehouse Inventory Control, Batches & Dual IMEI Serialization",
                    "Multi-Firm Consolidated GSTR Compliance, CA Audit ZIP & B2B Handshake",
                    "Role-Based Staff Cost & Profit Margin Masking Protection",
                    "Dedicated Priority WhatsApp Relationship Manager & Guided Bulk Onboarding"
                )
            )
        )
    }

    ChopdaModalDialog(
        onDismissRequest = onDismissRequest,
        title = "Workspace Plan & Entitlements",
        subtitle = "Active workspace entitlements for $firmName",
        icon = Icons.Default.Diamond,
        iconTint = BrandPrimaryBlue,
        widthFraction = 1f,
        maxHeightFraction = 0.88f,
        isBottomSheet = true,
        scrollable = true,
        buttons = {
            ChopdaPrimaryButton(
                text = "Close",
                onClick = onDismissRequest
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(ElevatedSlate)
                    .border(1.dp, BorderStrokeDark, RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "Plan changes and billing management are available through your DigitalChopda web account.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = TextMuted,
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 3 Tier Entitlement Cards (Read-Only)
            defaultPlans.forEach { plan ->
                val isCurrentPlan = normalizedCurrent.equals(plan.key, ignoreCase = true)

                ChopdaCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    cornerRadius = 14.dp,
                    borderColor = if (isCurrentPlan) BrandPrimaryBlueBorder else BorderStrokeDark,
                    backgroundColor = if (isCurrentPlan) BrandAccentSoft else MidnightCardSurface,
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(14.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = plan.name,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary,
                                        fontSize = 15.sp
                                    )
                                )
                                plan.tagline?.let {
                                    Text(
                                        text = it,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = TextSubtle,
                                            fontSize = 11.sp
                                        )
                                    )
                                }
                            }

                            if (isCurrentPlan) {
                                Spacer(modifier = Modifier.width(8.dp))
                                ChopdaStatusChip(
                                    text = "Active Plan",
                                    tone = ChopdaTone.SUCCESS,
                                    compact = true
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = BorderStrokeDark, thickness = 0.6.dp)
                        Spacer(modifier = Modifier.height(10.dp))

                        // Feature Checklist
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            plan.features.forEach { feat ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = EmeraldJama,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = feat,
                                        fontSize = 11.5.sp,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

