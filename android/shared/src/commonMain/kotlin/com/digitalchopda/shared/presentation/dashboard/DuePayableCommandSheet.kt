package com.digitalchopda.shared.presentation.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalchopda.shared.core.designsystem.BentoAmberTint
import com.digitalchopda.shared.core.designsystem.BentoRoseTint
import com.digitalchopda.shared.core.designsystem.BrandAccentSoft
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.ChopdaBorder
import com.digitalchopda.shared.core.designsystem.ChopdaSurface
import com.digitalchopda.shared.core.designsystem.ChopdaSurfaceVariant
import com.digitalchopda.shared.core.designsystem.EmeraldJama
import com.digitalchopda.shared.core.designsystem.EmeraldJamaBorder
import com.digitalchopda.shared.core.designsystem.EmeraldJamaInk
import com.digitalchopda.shared.core.designsystem.FONT_FEATURE_TABULAR_NUMBERS
import com.digitalchopda.shared.core.designsystem.RubyUdhar
import com.digitalchopda.shared.core.designsystem.RubyUdharBorder
import com.digitalchopda.shared.core.designsystem.RubyUdharInk
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextPrimary
import com.digitalchopda.shared.core.designsystem.TextSubtle
import com.digitalchopda.shared.core.designsystem.WarningAmberBorder
import com.digitalchopda.shared.core.designsystem.WarningAmberInk
import com.digitalchopda.shared.data.local.entity.CustomerEntity
import com.digitalchopda.shared.util.CurrencyFormatter
import com.digitalchopda.shared.util.firmMonogram
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DuePayableCommandSheet(
    isReceivables: Boolean,
    totalAmount: Double,
    overdueBillsCount: Int,
    parties: List<CustomerEntity>,
    agingReport: AgingReport,
    onDismiss: () -> Unit,
    onSendWhatsApp: (customerName: String, phone: String, amount: Double) -> Unit,
    onCallParty: (phone: String) -> Unit,
    onRecordPayment: (partyName: String, amount: Double, isPaymentIn: Boolean) -> Unit,
    onOpenCollectionCenter: () -> Unit,
    onViewAllParties: () -> Unit,
    onShowToast: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var searchQuery by remember { mutableStateOf("") }
    var sortByHighest by remember { mutableStateOf(true) }

    val realParties = remember(parties, isReceivables) {
        parties.filter { c ->
            if (isReceivables) c.balance > 0.01 else c.balance < -0.01
        }
    }

    val filteredParties = remember(realParties, searchQuery, sortByHighest) {
        val q = searchQuery.trim().lowercase()
        realParties
            .filter { c ->
                q.isEmpty() ||
                    c.name.lowercase().contains(q) ||
                    c.phone.contains(q)
            }
            .let { list ->
                if (sortByHighest) list.sortedByDescending { abs(it.balance) }
                else list.sortedBy { it.name.lowercase() }
            }
    }

    // Only show aging buckets that have real > 0 dated balance (never fake/empty boxes!)
    val nonZeroBuckets = remember(agingReport, isReceivables) {
        if (isReceivables) agingReport.buckets.filter { it.amount > 0.01 } else emptyList()
    }

    val heroTint = if (isReceivables) BentoAmberTint else BentoRoseTint
    val heroBorder = if (isReceivables) WarningAmberBorder else RubyUdharBorder
    val accentColor = if (isReceivables) WarningAmberInk else RubyUdharInk
    val softAccentBg = if (isReceivables) BentoAmberTint else BentoRoseTint
    val softBadgeBg = if (isReceivables) Color(0xFFFEF3C7) else Color(0xFFFEE2E2)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ChopdaSurfaceVariant,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 4.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(ChopdaBorder)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
                .navigationBarsPadding()
        ) {
            // Clean Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isReceivables) "Pending Dues" else "Supplier Payables",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary
                    )
                    Text(
                        text = if (isReceivables) "Live customer balances to receive" else "Live vendor balances to pay",
                        fontSize = 12.sp,
                        color = TextMuted
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(ChopdaSurface)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = TextPrimary, modifier = Modifier.size(18.dp))
                }
            }

            // Cohesive Soft Pastel Hero Card (matches Dashboard Bento tokens & WCAG AA/AAA)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                shape = RoundedCornerShape(16.dp),
                color = heroTint,
                border = BorderStroke(1.dp, heroBorder)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (isReceivables) "TOTAL TO RECEIVE" else "TOTAL TO PAY",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.7.sp,
                        color = accentColor
                    )
                    Text(
                        text = CurrencyFormatter.formatCurrencyExact(totalAmount),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = accentColor,
                        style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = ChopdaSurface.copy(alpha = 0.92f),
                            border = BorderStroke(1.dp, heroBorder)
                        ) {
                            Text(
                                text = "${realParties.size} ${if (realParties.size == 1) (if (isReceivables) "customer" else "supplier") else (if (isReceivables) "customers" else "suppliers")}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = accentColor,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                        if (isReceivables && overdueBillsCount > 0) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = BentoRoseTint,
                                border = BorderStroke(1.dp, RubyUdharBorder)
                            ) {
                                Text(
                                    text = "$overdueBillsCount overdue ${if (overdueBillsCount == 1) "bill" else "bills"}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = RubyUdharInk,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Real Aging Pills (ONLY shown when real dated invoice aging exists!)
            if (nonZeroBuckets.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(nonZeroBuckets, key = { it.label }) { bucket ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ChopdaSurface,
                            border = BorderStroke(1.dp, ChopdaBorder)
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)) {
                                Text(bucket.label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextMuted)
                                Text(
                                    text = CurrencyFormatter.formatCurrency(bucket.amount),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = accentColor,
                                    style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                                )
                            }
                        }
                    }
                }
            }

            // Clean Search + Sort row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextMuted, modifier = Modifier.size(18.dp)) },
                    placeholder = { Text(if (isReceivables) "Search customer or phone..." else "Search supplier or phone...", fontSize = 12.5.sp, color = TextMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = ChopdaSurface,
                        unfocusedContainerColor = ChopdaSurface,
                        focusedBorderColor = BrandPrimaryBlue,
                        unfocusedBorderColor = ChopdaBorder
                    ),
                    modifier = Modifier.weight(1f).height(52.dp)
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ChopdaSurface,
                    border = BorderStroke(1.dp, ChopdaBorder),
                    modifier = Modifier.height(52.dp).clickable { sortByHighest = !sortByHighest }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.SwapVert, contentDescription = "Sort", tint = BrandPrimaryBlue, modifier = Modifier.size(16.dp))
                        Text(if (sortByHighest) "High ₹" else "A–Z", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    }
                }
            }

            // Real Ranked Party List
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (filteredParties.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (realParties.isEmpty()) {
                                    if (isReceivables) "No pending customer receivables!" else "All supplier bills are settled!"
                                } else {
                                    "No matching parties found"
                                },
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (realParties.isEmpty()) EmeraldJama else TextMuted
                            )
                        }
                    }
                } else {
                    items(filteredParties, key = { it.id }) { party ->
                        val absBal = abs(party.balance)
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = ChopdaSurface,
                            border = BorderStroke(1.dp, ChopdaBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(13.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(11.dp))
                                            .background(softBadgeBg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = firmMonogram(party.name, "PT"),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = accentColor
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = party.name,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = party.phone.ifBlank { "No phone saved" },
                                            fontSize = 11.sp,
                                            color = TextSubtle
                                        )
                                    }
                                    Text(
                                        text = CurrencyFormatter.formatCurrencyExact(absBal),
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = accentColor,
                                        style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (isReceivables) {
                                        Surface(
                                            shape = RoundedCornerShape(9.dp),
                                            color = Color(0xFF16A34A),
                                            modifier = Modifier.weight(1.2f).height(36.dp).clickable {
                                                if (party.phone.isBlank()) onShowToast("Add phone number for ${party.name} first")
                                                else onSendWhatsApp(party.name, party.phone, absBal)
                                            }
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                                                Spacer(modifier = Modifier.width(5.dp))
                                                Text("Remind", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                            }
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(9.dp),
                                            color = BrandAccentSoft,
                                            border = BorderStroke(1.dp, BrandPrimaryBlue.copy(alpha = 0.28f)),
                                            modifier = Modifier.weight(0.85f).height(36.dp).clickable {
                                                if (party.phone.isBlank()) onShowToast("No phone number saved")
                                                else onCallParty(party.phone)
                                            }
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                                Icon(Icons.Default.Call, contentDescription = null, tint = BrandPrimaryBlue, modifier = Modifier.size(13.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Call", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BrandPrimaryBlue)
                                            }
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(9.dp),
                                            color = ChopdaSurfaceVariant,
                                            border = BorderStroke(1.dp, ChopdaBorder),
                                            modifier = Modifier.weight(1f).height(36.dp).clickable {
                                                onRecordPayment(party.name, absBal, true)
                                            }
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                                Icon(Icons.Default.ArrowDownward, contentDescription = null, tint = EmeraldJama, modifier = Modifier.size(13.dp))
                                                Spacer(modifier = Modifier.width(3.dp))
                                                Text("Receive", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = EmeraldJama)
                                            }
                                        }
                                    } else {
                                        Surface(
                                            shape = RoundedCornerShape(9.dp),
                                            color = RubyUdhar,
                                            modifier = Modifier.weight(1.3f).height(36.dp).clickable {
                                                onRecordPayment(party.name, absBal, false)
                                            }
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                                Icon(Icons.Default.ArrowUpward, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                                                Spacer(modifier = Modifier.width(5.dp))
                                                Text("Record Payment Out", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                            }
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(9.dp),
                                            color = BrandAccentSoft,
                                            border = BorderStroke(1.dp, BrandPrimaryBlue.copy(alpha = 0.28f)),
                                            modifier = Modifier.weight(0.85f).height(36.dp).clickable {
                                                if (party.phone.isBlank()) onShowToast("No phone number saved")
                                                else onCallParty(party.phone)
                                            }
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                                Icon(Icons.Default.Call, contentDescription = null, tint = BrandPrimaryBlue, modifier = Modifier.size(13.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Call", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BrandPrimaryBlue)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Sticky Bottom Primary CTA
            Surface(color = ChopdaSurface, shadowElevation = 6.dp, modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = {
                        if (isReceivables) onOpenCollectionCenter() else onViewAllParties()
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = if (isReceivables) BrandPrimaryBlue else RubyUdhar),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .height(46.dp)
                ) {
                    Text(
                        text = if (isReceivables) "Open Collection Center" else "View All Suppliers in Parties",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}
