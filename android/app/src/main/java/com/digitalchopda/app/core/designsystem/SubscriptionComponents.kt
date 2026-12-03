package com.digitalchopda.app.core.designsystem

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalchopda.app.core.network.ApiSubscriptionPlanDto
import com.digitalchopda.app.core.payment.UpiPaymentUtils
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import java.util.Locale

/**
 * Checks whether creating another company/firm is allowed under the current plan tier.
 * Mirrors backend `businesses.js` (STARTER = 1, PRO = 5, ENTERPRISE = unlimited when not TRIAL/LIFETIME).
 * Returns null if allowed, or a user-facing upgrade prompt message if the limit is reached.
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
            "Starter Pro supports 1 company workspace. Upgrade to Growth Pro (up to 5) or Enterprise (unlimited)."
        } else null
        "PRO" -> if (currentCompanyCount >= 5) {
            "Growth Pro supports up to 5 company workspaces. Upgrade to Multi-Firm Enterprise for unlimited companies."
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
        isExpired -> "Trial Expired"
        status.equals("LIFETIME", ignoreCase = true) -> "Lifetime License"
        status.equals("ACTIVE", ignoreCase = true) -> "Paid Subscription"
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
                                "Access locked. Upgrade to restore billing."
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
                                fontWeight = if (isExpired) FontWeight.SemiBold else FontWeight.Normal
                            )
                        )
                    }
                }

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
                    text = "Renew Plan Now",
                    icon = Icons.Default.Star,
                    onClick = onUpgradeClick
                )
            } else {
                ChopdaPrimaryButton(
                    text = "Upgrade / View Plans",
                    icon = Icons.Default.Diamond,
                    onClick = onUpgradeClick
                )
            }
        }
    }
}

/**
 * Interactive 3-tier Plan Showroom dialog matching Web SubscriptionPage.jsx.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubscriptionPlansDialog(
    isOpen: Boolean,
    currentPlanTier: String,
    firmName: String,
    onDismissRequest: () -> Unit
) {
    if (!isOpen) return

    val context = LocalContext.current
    var billingCycle by remember { mutableStateOf("annual") } // "monthly" | "annual"
    var selectedPlanForUpgrade by remember { mutableStateOf<ApiSubscriptionPlanDto?>(null) }

    val defaultPlans = remember {
        listOf(
            ApiSubscriptionPlanDto(
                key = "STARTER",
                name = "Starter Pro",
                tagline = "Complete single-firm GST billing, Khata, catalog PDF & automated WhatsApp reminders",
                monthlyPrice = 199,
                annualPrice = 1999,
                popular = false,
                features = listOf(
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
                    "Automated WhatsApp & Email Bills, Receipts & Payment Reminders (₹0 Fees)",
                    "Android Companion App & Offline Room SQLite Cloud Sync"
                )
            ),
            ApiSubscriptionPlanDto(
                key = "PRO",
                name = "Growth Pro",
                tagline = "Starter Pro + Online Digital Store, Express Counter & 25 CA/GST Reports",
                monthlyPrice = 499,
                annualPrice = 4999,
                popular = true,
                features = listOf(
                    "Everything in Starter Pro included",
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
                monthlyPrice = 999,
                annualPrice = 9999,
                popular = false,
                features = listOf(
                    "Everything in Starter Pro & Growth Pro combined",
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
        title = "DigitalChopda Vyapar Plans",
        subtitle = "Simple, transparent pricing for Bharat's vyaparis • 100% GST claimable",
        icon = Icons.Default.Diamond,
        iconTint = BrandPrimaryBlue,
        widthFraction = 1f,
        maxHeightFraction = 0.88f,
        isBottomSheet = true,
        scrollable = true
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Billing Cycle Switcher: Monthly vs Annual (Save 20%)
            ChopdaSegmentedControl(
                options = listOf(
                    ChopdaTabOption("monthly", "Monthly"),
                    ChopdaTabOption("annual", "Annual Billing", "SAVE 20%")
                ),
                selectedKey = billingCycle,
                onSelect = { billingCycle = it }
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 3 Tier Plan Cards
            defaultPlans.forEach { plan ->
                val isAnnual = billingCycle == "annual"
                val price = if (isAnnual) plan.annualPrice else plan.monthlyPrice
                val isCurrentPlan = currentPlanTier.contains(plan.key, ignoreCase = true)

                ChopdaCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    cornerRadius = 14.dp,
                    borderColor = if (plan.popular) BrandPrimaryBlueBorder else BorderStrokeDark,
                    backgroundColor = if (plan.popular) BrandAccentSoft else MidnightCardSurface,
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

                            if (plan.popular) {
                                Spacer(modifier = Modifier.width(8.dp))
                                ChopdaStatusChip(
                                    text = "MOST POPULAR",
                                    tone = ChopdaTone.WARNING,
                                    compact = true
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Price Row
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "₹",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkNavy,
                                modifier = Modifier.padding(bottom = 2.dp)
                            )
                            Text(
                                text = String.format(Locale.US, "%,d", price),
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Black,
                                color = DarkNavy
                            )
                            Text(
                                text = if (isAnnual) " /year" else " /month",
                                fontSize = 12.sp,
                                color = TextMuted,
                                modifier = Modifier.padding(bottom = 3.dp)
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Text(
                                text = if (isAnnual) "Billed annually" else "+18% GST",
                                fontSize = 10.5.sp,
                                color = TextSubtle,
                                modifier = Modifier.padding(bottom = 3.dp)
                            )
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

                        Spacer(modifier = Modifier.height(14.dp))

                        if (plan.popular) {
                            ChopdaPrimaryButton(
                                text = if (isCurrentPlan) "Renew ${plan.name}" else "Choose ${plan.name}",
                                onClick = { selectedPlanForUpgrade = plan },
                                trailingArrow = true
                            )
                        } else {
                            ChopdaSecondaryTonalButton(
                                text = if (isCurrentPlan) "Renew ${plan.name}" else "Choose ${plan.name}",
                                tone = ChopdaTone.NEUTRAL,
                                onClick = { selectedPlanForUpgrade = plan }
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    // Upgrade Bottom Sheet with UPI QR and WhatsApp
    selectedPlanForUpgrade?.let { plan ->
        SubscriptionUpgradeSheet(
            plan = plan,
            billingCycle = billingCycle,
            firmName = firmName,
            onDismiss = { selectedPlanForUpgrade = null }
        )
    }
}

/**
 * Dynamic UPI QR & 1-Tap WhatsApp Activation Bottom Sheet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubscriptionUpgradeSheet(
    plan: ApiSubscriptionPlanDto,
    billingCycle: String,
    firmName: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val isAnnual = billingCycle == "annual"
    val basePrice = if (isAnnual) plan.annualPrice else plan.monthlyPrice
    val gstAmount = (basePrice * 0.18).toInt()
    val totalAmount = basePrice + gstAmount

    val upiVpa = "chopda@icici"
    val upiUri = remember(totalAmount, plan.key) {
        "upi://pay?pa=$upiVpa&pn=DigitalChopda&am=$totalAmount.00&cu=INR&tn=Plan-${plan.key}-$billingCycle"
    }

    val qrBitmap = remember(upiUri) {
        generateQrBitmap(upiUri, size = 480)
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MidnightCardSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Activate ${plan.name}",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            fontSize = 18.sp
                        )
                    )
                    Text(
                        text = "${if (isAnnual) "Annual Subscription" else "Monthly Subscription"} • $firmName",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextSubtle,
                            fontSize = 12.sp
                        )
                    )
                }

                IconButton(onClick = onDismiss) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = TextMuted)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Pricing summary card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(ElevatedSlate)
                    .border(1.dp, BorderStrokeDark, RoundedCornerShape(12.dp))
                    .padding(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Plan Base Price", fontSize = 12.sp, color = TextMuted)
                        Text(text = "₹${String.format(Locale.US, "%,d", basePrice)}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "GST (18%)", fontSize = 12.sp, color = TextMuted)
                        Text(text = "₹${String.format(Locale.US, "%,d", gstAmount)}", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = TextMuted)
                    }
                    HorizontalDivider(color = BorderStrokeDark, thickness = 0.6.dp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Total Payable Amount", fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text(text = "₹${String.format(Locale.US, "%,d", totalAmount)}", fontSize = 16.sp, fontWeight = FontWeight.Black, color = BrandPrimaryBlueInk)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // QR Code Box
            Text(
                text = "SCAN & PAY VIA ANY UPI APP",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextSubtle,
                letterSpacing = 0.8.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .size(200.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White)
                    .border(1.5.dp, BorderStrokeDark, RoundedCornerShape(14.dp))
                    .padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                if (qrBitmap != null) {
                    Image(
                        bitmap = qrBitmap.asImageBitmap(),
                        contentDescription = "UPI QR Code",
                        modifier = Modifier.size(180.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.QrCode2,
                        contentDescription = null,
                        tint = BrandPrimaryBlue,
                        modifier = Modifier.size(60.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Copy UPI ID button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(BrandAccentSoft)
                    .border(0.8.dp, BrandPrimaryBlueBorder, RoundedCornerShape(8.dp))
                    .clickable {
                        val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cb.setPrimaryClip(ClipData.newPlainText("UPI ID", upiVpa))
                        Toast.makeText(context, "UPI ID copied: $upiVpa", Toast.LENGTH_SHORT).show()
                    }
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(text = "UPI: $upiVpa", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = BrandPrimaryBlueInk)
                Spacer(modifier = Modifier.width(4.dp))
                Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Copy", tint = BrandPrimaryBlueInk, modifier = Modifier.size(12.dp))
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 1-Tap WhatsApp Activation Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF25D366))
                    .clickable {
                        val message = """
                        |🙏 *Namaste DigitalChopda Support!*
                        |
                        |I want to activate a subscription plan:
                        |🏢 *Business:* $firmName
                        |💎 *Plan:* ${plan.name} (${billingCycle.uppercase()})
                        |💰 *Amount:* ₹${String.format(Locale.US, "%,d", totalAmount)} (incl. GST)
                        |
                        |I have completed the payment via UPI to `$upiVpa`. Please confirm and activate my plan.
                        |
                        |Thank you!
                        """.trimMargin()

                        UpiPaymentUtils.launchWhatsApp(
                            context = context,
                            phoneNumber = "+919510099905",
                            message = message
                        )
                        onDismiss()
                    },
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "💬 ACTIVATE VIA WHATSAPP SUPPORT ›",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Instant activation within 5 minutes of confirmation.",
                fontSize = 11.sp,
                color = TextSubtle,
                textAlign = TextAlign.Center
            )
        }
    }
}

private fun generateQrBitmap(content: String, size: Int): Bitmap? {
    return try {
        val bitMatrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, size, size)
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565)
        for (x in 0 until size) {
            for (y in 0 until size) {
                bitmap.setPixel(
                    x,
                    y,
                    if (bitMatrix[x, y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE
                )
            }
        }
        bitmap
    } catch (_: Exception) {
        null
    }
}
