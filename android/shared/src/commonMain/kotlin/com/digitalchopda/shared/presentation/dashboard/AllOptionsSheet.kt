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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.AssignmentReturn
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RequestQuote
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.ChopdaActionHubCard
import com.digitalchopda.shared.core.designsystem.ChopdaBorder
import com.digitalchopda.shared.core.designsystem.ChopdaCanvas
import com.digitalchopda.shared.core.designsystem.ChopdaHubActionItem
import com.digitalchopda.shared.core.designsystem.ChopdaIconAccent
import com.digitalchopda.shared.core.designsystem.ChopdaLayoutTokens
import com.digitalchopda.shared.core.designsystem.ChopdaModalDialog
import com.digitalchopda.shared.core.designsystem.ChopdaSurfaceVariant
import com.digitalchopda.shared.core.designsystem.IconVioletBg
import com.digitalchopda.shared.core.designsystem.IconVioletInk
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextPrimary
import com.digitalchopda.shared.core.designsystem.resolveChopdaIconTone

/**
 * Categorized "All Actions" quick launcher sheet sharing the exact 4-column
 * [ChopdaActionHubCard] taxonomy with BillingHubScreen:
 * Sales (8), Purchase (6), Growth & Finance (4), and More Tools (4).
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
    onOpenReports: () -> Unit = {},
    onOpenGstReports: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenInvoiceSettings: () -> Unit,
    onOpenVoiceBilling: () -> Unit,
    onOpenAiScan: (mode: String) -> Unit = {}
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var comingSoonFeature by remember { mutableStateOf<Pair<String, String>?>(null) }

    val blueTone = resolveChopdaIconTone(ChopdaIconAccent.BLUE)
    val indigoTone = resolveChopdaIconTone(ChopdaIconAccent.INDIGO)
    val tealTone = resolveChopdaIconTone(ChopdaIconAccent.TEAL)
    val emeraldTone = resolveChopdaIconTone(ChopdaIconAccent.EMERALD)
    val amberTone = resolveChopdaIconTone(ChopdaIconAccent.AMBER)
    val violetTone = resolveChopdaIconTone(ChopdaIconAccent.VIOLET)
    val cyanTone = resolveChopdaIconTone(ChopdaIconAccent.CYAN)
    val roseTone = resolveChopdaIconTone(ChopdaIconAccent.ROSE)

    val salesActions = remember(
        blueTone, indigoTone, emeraldTone, amberTone, cyanTone, violetTone,
        onDismiss, onCreateInvoice, onCreateQuotation, onCreateCreditNote, onOpenBillingHub
    ) {
        listOf(
            ChopdaHubActionItem("quick_billing", "Quick Billing", Icons.Default.Bolt, blueTone.content, blueTone.background) {
                onDismiss(); onCreateInvoice()
            },
            ChopdaHubActionItem("sales_invoices", "Sales Invoices", Icons.Default.Receipt, blueTone.content, blueTone.background) {
                onDismiss(); onOpenBillingHub()
            },
            ChopdaHubActionItem("quotation", "Quotation", Icons.Default.RequestQuote, indigoTone.content, indigoTone.background) {
                onDismiss(); onCreateQuotation()
            },
            ChopdaHubActionItem("payment_in", "Payment In", Icons.Default.ArrowDownward, emeraldTone.content, emeraldTone.background) {
                onDismiss(); onOpenBillingHub()
            },
            ChopdaHubActionItem("sales_return", "Sales Return", Icons.AutoMirrored.Filled.AssignmentReturn, amberTone.content, amberTone.background) {
                onDismiss(); onOpenBillingHub()
            },
            ChopdaHubActionItem("credit_note", "Credit Note", Icons.AutoMirrored.Filled.ReceiptLong, amberTone.content, amberTone.background) {
                onDismiss(); onCreateCreditNote()
            },
            ChopdaHubActionItem("delivery_challan", "Delivery Challan", Icons.Default.LocalShipping, cyanTone.content, cyanTone.background) {
                onDismiss(); onOpenBillingHub()
            },
            ChopdaHubActionItem(
                id = "recurring_invoices",
                label = "Recurring Invoices",
                icon = Icons.Default.Repeat,
                iconTint = violetTone.content,
                iconBg = violetTone.background,
                badge = "Soon",
                badgeBg = IconVioletBg,
                badgeTint = IconVioletInk
            ) {
                comingSoonFeature = "Recurring Invoices" to
                    "Automated recurring invoice schedules, auto-numbering, and scheduled WhatsApp reminders are coming soon."
            }
        )
    }

    val purchaseActions = remember(
        tealTone, roseTone, amberTone, indigoTone,
        onDismiss, onRecordPurchase, onOpenBillingHub, onOpenParties
    ) {
        listOf(
            ChopdaHubActionItem("purchase_invoices", "Purchase Invoices", Icons.Default.ShoppingBag, tealTone.content, tealTone.background) {
                onDismiss(); onRecordPurchase()
            },
            ChopdaHubActionItem("purchase_orders", "Purchase Orders", Icons.Default.Inventory2, tealTone.content, tealTone.background) {
                onDismiss(); onOpenBillingHub()
            },
            ChopdaHubActionItem("payment_out", "Payment Out", Icons.Default.ArrowUpward, roseTone.content, roseTone.background) {
                onDismiss(); onOpenBillingHub()
            },
            ChopdaHubActionItem("purchase_return", "Purchase Return", Icons.AutoMirrored.Filled.Undo, amberTone.content, amberTone.background) {
                onDismiss(); onOpenBillingHub()
            },
            ChopdaHubActionItem("debit_note", "Debit Note", Icons.Default.Description, amberTone.content, amberTone.background) {
                onDismiss(); onOpenBillingHub()
            },
            ChopdaHubActionItem("vendors", "Vendors", Icons.Default.People, indigoTone.content, indigoTone.background) {
                onDismiss(); onOpenParties()
            }
        )
    }

    val productsActions = remember(
        tealTone, blueTone, amberTone, roseTone,
        onDismiss, onOpenProducts
    ) {
        listOf(
            ChopdaHubActionItem("all_products", "All Products", Icons.Default.Inventory2, tealTone.content, tealTone.background) {
                onDismiss(); onOpenProducts()
            },
            ChopdaHubActionItem("add_product", "Add Product", Icons.Default.AddBox, blueTone.content, blueTone.background) {
                onDismiss()
                com.digitalchopda.shared.presentation.products.ProductsNavHandoff.set(filter = "ALL", openAdd = true)
                onOpenProducts()
            },
            ChopdaHubActionItem("low_stock", "Low Stock", Icons.Default.Warning, amberTone.content, amberTone.background) {
                onDismiss()
                com.digitalchopda.shared.presentation.products.ProductsNavHandoff.set(filter = "LOW", openAdd = false)
                onOpenProducts()
            },
            ChopdaHubActionItem("out_of_stock", "Out of Stock", Icons.Default.ShoppingBag, roseTone.content, roseTone.background) {
                onDismiss()
                com.digitalchopda.shared.presentation.products.ProductsNavHandoff.set(filter = "OUT", openAdd = false)
                onOpenProducts()
            }
        )
    }

    val growthActions = remember(
        violetTone, blueTone, emeraldTone, amberTone,
        onDismiss, onOpenReports, onOpenGstReports, onOpenCashAndBank, onOpenExpenses
    ) {
        listOf(
            ChopdaHubActionItem("reports", "Reports", Icons.Default.BarChart, violetTone.content, violetTone.background) {
                onDismiss(); onOpenReports()
            },
            ChopdaHubActionItem("gst_reports", "GST & Exports", Icons.Default.Assessment, blueTone.content, blueTone.background) {
                onDismiss(); onOpenGstReports()
            },
            ChopdaHubActionItem("cash_and_bank", "Cash & Bank", Icons.Default.AccountBalance, emeraldTone.content, emeraldTone.background) {
                onDismiss(); onOpenCashAndBank()
            },
            ChopdaHubActionItem("expenses", "Expenses", Icons.Default.Payments, amberTone.content, amberTone.background) {
                onDismiss(); onOpenExpenses()
            }
        )
    }

    val moreToolsActions = remember(
        blueTone, indigoTone, emeraldTone, violetTone,
        onDismiss, onOpenBillingHub, onOpenAiScan, onOpenSettings
    ) {
        listOf(
            ChopdaHubActionItem("storefront", "Storefront", Icons.Default.Storefront, blueTone.content, blueTone.background) {
                onDismiss(); onOpenBillingHub()
            },
            ChopdaHubActionItem("ai_bill_scan", "AI Bill Scan", Icons.Default.DocumentScanner, indigoTone.content, indigoTone.background) {
                onDismiss(); onOpenAiScan("sales_bill")
            },
            ChopdaHubActionItem("whatsapp_auto", "WhatsApp Auto", Icons.AutoMirrored.Filled.Chat, emeraldTone.content, emeraldTone.background) {
                onDismiss(); onOpenSettings()
            },
            ChopdaHubActionItem(
                id = "campaigns",
                label = "Campaigns",
                icon = Icons.Default.Campaign,
                iconTint = violetTone.content,
                iconBg = violetTone.background,
                badge = "Soon",
                badgeBg = IconVioletBg,
                badgeTint = IconVioletInk
            ) {
                comingSoonFeature = "Campaigns" to
                    "Targeted WhatsApp broadcast offers, festival greeting templates, and follow-up campaigns are coming soon."
            }
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = Modifier
            .statusBarsPadding()
            .padding(top = 8.dp),
        sheetState = sheetState,
        containerColor = ChopdaCanvas,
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
                .padding(horizontal = ChopdaLayoutTokens.ScreenPadding)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(ChopdaLayoutTokens.CardGap)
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

            ChopdaActionHubCard(
                title = "Sales",
                subtitle = "${salesActions.size} ${if (salesActions.size == 1) "action" else "actions"}",
                actions = salesActions
            )

            ChopdaActionHubCard(
                title = "Purchase",
                subtitle = "${purchaseActions.size} ${if (purchaseActions.size == 1) "action" else "actions"}",
                actions = purchaseActions
            )

            ChopdaActionHubCard(
                title = "Products",
                subtitle = "${productsActions.size} ${if (productsActions.size == 1) "action" else "actions"}",
                actions = productsActions
            )

            ChopdaActionHubCard(
                title = "Growth & Finance",
                subtitle = "${growthActions.size} ${if (growthActions.size == 1) "tool" else "tools"}",
                actions = growthActions
            )

            ChopdaActionHubCard(
                title = "More Tools",
                subtitle = "4 tools",
                actions = moreToolsActions
            )
        }
    }

    comingSoonFeature?.let { (featureTitle, featureDesc) ->
        ChopdaModalDialog(
            onDismissRequest = { comingSoonFeature = null },
            title = featureTitle,
            subtitle = "Coming Soon",
            icon = Icons.Default.Schedule,
            iconTint = IconVioletInk,
            buttons = {
                Button(
                    onClick = { comingSoonFeature = null },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue)
                ) {
                    Text(
                        text = "Got it",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        ) {
            Text(
                text = featureDesc,
                fontSize = 13.5.sp,
                lineHeight = 20.sp,
                color = TextMuted
            )
        }
    }
}

