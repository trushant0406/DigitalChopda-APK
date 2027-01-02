package com.digitalchopda.shared.presentation.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalchopda.shared.core.designsystem.BrandAccentSoft
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.ChopdaBorder
import com.digitalchopda.shared.core.designsystem.ChopdaSurface
import com.digitalchopda.shared.core.designsystem.ChopdaSurfaceVariant
import com.digitalchopda.shared.core.designsystem.EmeraldJama
import com.digitalchopda.shared.core.designsystem.FONT_FEATURE_TABULAR_NUMBERS
import com.digitalchopda.shared.core.designsystem.RubyUdhar
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextPrimary
import com.digitalchopda.shared.core.designsystem.TextSubtle
import com.digitalchopda.shared.core.designsystem.WarningAmberInk
import com.digitalchopda.shared.util.CurrencyFormatter
import com.digitalchopda.shared.util.firmMonogram

private enum class ReminderTone(val label: String) {
    POLITE("Polite"),
    FIRM("Firm"),
    STATEMENT("Statement")
}

private enum class ReminderLang(val label: String) {
    EN("EN"),
    HI("हिंदी"),
    GU("ગુજરાતી")
}

private fun buildSmartReminderMessage(
    customerName: String,
    firmName: String,
    amount: Double,
    upiVpa: String,
    tone: ReminderTone,
    lang: ReminderLang
): String {
    val amtText = CurrencyFormatter.formatCurrencyExact(amount)
    val firm = firmName.ifBlank { "Our Business" }
    val upiLine = if (upiVpa.isNotBlank()) "\nUPI ID: $upiVpa" else ""
    return when (lang) {
        ReminderLang.EN -> when (tone) {
            ReminderTone.POLITE ->
                "Namaste $customerName ji,\nGentle reminder from $firm: your pending balance is $amtText. Kindly clear it at your convenience.$upiLine\nThank you!"
            ReminderTone.FIRM ->
                "Dear $customerName,\nPayment reminder from $firm: $amtText is overdue on your account. Please arrange payment today to avoid any interruption.$upiLine\nRegards, $firm"
            ReminderTone.STATEMENT ->
                "Namaste $customerName ji,\nAccount summary from $firm:\n• Current Pending Balance: $amtText\nPlease confirm once transferred or call us for your full statement PDF.$upiLine"
        }
        ReminderLang.HI -> when (tone) {
            ReminderTone.POLITE ->
                "नमस्ते $customerName जी,\n$firm की ओर से विनम्र निवेदन है कि आपका बकाया $amtText है। कृपया सुविधा अनुसार भुगतान करें।$upiLine\nधन्यवाद!"
            ReminderTone.FIRM ->
                "प्रिय $customerName,\n$firm से रिमाइंडर: आपके खाते पर $amtText बकाया है। कृपया आज ही भुगतान करें।$upiLine\nसादर, $firm"
            ReminderTone.STATEMENT ->
                "नमस्ते $customerName जी,\n$firm खाता विवरण:\n• कुल बकाया: $amtText\nपूर्ण स्टेटमेंट PDF के लिए संपर्क करें।$upiLine"
        }
        ReminderLang.GU -> when (tone) {
            ReminderTone.POLITE ->
                "નમસ્તે $customerName જી,\n$firm તરફથી નમ્ર વિનંતી કે તમારું બાકી બેલેન્સ $amtText છે. કૃપા કરીને અનુકૂળતા મુજબ ચૂકવણી કરશો.$upiLine\nઆભાર!"
            ReminderTone.FIRM ->
                "પ્રિય $customerName,\n$firm તરફથી રિમાઇન્ડર: તમારા ખાતામાં $amtText બાકી છે. કૃપા કરીને આજે જ ચૂકવણી કરવા વિનંતી.$upiLine\n$firm"
            ReminderTone.STATEMENT ->
                "નમસ્તે $customerName જી,\n$firm ખાતા વિગત:\n• કુલ બાકી: $amtText\nપૂર્ણ સ્ટેટમેન્ટ PDF માટે સંપર્ક કરો.$upiLine"
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemindDuesCommandCenterSheet(
    pendingDebtors: List<TopDebtorInfo>,
    firmName: String,
    upiVpa: String,
    onDismiss: () -> Unit,
    onSendWhatsApp: (customerName: String, phone: String, message: String) -> Unit,
    onCallParty: (phone: String) -> Unit,
    onShowToast: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val clipboardManager = LocalClipboardManager.current

    var searchQuery by remember { mutableStateOf("") }
    var filterMode by remember { mutableStateOf("ALL") } // ALL, UNSENT, SENT
    var sortByHighest by remember { mutableStateOf(true) }
    var selectedTone by remember { mutableStateOf(ReminderTone.POLITE) }
    var selectedLang by remember { mutableStateOf(ReminderLang.EN) }
    var showStyleControls by remember { mutableStateOf(false) }
    val remindedMap = remember { mutableStateMapOf<String, String>() }

    val totalPending = remember(pendingDebtors) { pendingDebtors.sumOf { it.balanceDue } }
    val remindedCount = pendingDebtors.count { remindedMap.containsKey("${it.name}|${it.phone}") }
    val progress = if (pendingDebtors.isEmpty()) 0f else remindedCount.toFloat() / pendingDebtors.size.toFloat()

    val filteredDebtors = remember(pendingDebtors, searchQuery, filterMode, sortByHighest, remindedMap.size) {
        val q = searchQuery.trim().lowercase()
        pendingDebtors
            .filter { debtor ->
                val key = "${debtor.name}|${debtor.phone}"
                val matchesSearch = q.isEmpty() ||
                    debtor.name.lowercase().contains(q) ||
                    debtor.phone.contains(q)
                val isSent = remindedMap.containsKey(key)
                val matchesFilter = when (filterMode) {
                    "UNSENT" -> !isSent
                    "SENT" -> isSent
                    else -> true
                }
                matchesSearch && matchesFilter
            }
            .let { list ->
                if (sortByHighest) list.sortedByDescending { it.balanceDue }
                else list.sortedBy { it.name.lowercase() }
            }
    }

    val nextUnsent = remember(pendingDebtors, remindedMap.size) {
        pendingDebtors
            .filter { !remindedMap.containsKey("${it.name}|${it.phone}") && it.phone.isNotBlank() }
            .maxByOrNull { it.balanceDue }
    }

    val previewMessage = remember(selectedTone, selectedLang, firmName, upiVpa, nextUnsent) {
        buildSmartReminderMessage(
            customerName = nextUnsent?.name ?: "Party Name",
            firmName = firmName,
            amount = nextUnsent?.balanceDue ?: 12500.0,
            upiVpa = upiVpa,
            tone = selectedTone,
            lang = selectedLang
        )
    }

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
                .fillMaxHeight(0.92f)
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
                        text = "Collection Center",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary
                    )
                    Text(
                        text = "${selectedTone.label} tone • ${selectedLang.label} message",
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

            // Compact Royal Blue Recovery Hero Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF1D4ED8), Color(0xFF2563EB))
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "TOTAL TO COLLECT",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.7.sp,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                            Text(
                                text = CurrencyFormatter.formatCurrencyExact(totalPending),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White.copy(alpha = 0.18f)
                        ) {
                            Text(
                                text = "${pendingDebtors.size} ${if (pendingDebtors.size == 1) "party" else "parties"}",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.24f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                                    .height(6.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF4ADE80))
                            )
                        }
                        Text(
                            text = "$remindedCount/${pendingDebtors.size} sent",
                            fontSize = 11.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                        )
                    }
                }
            }

            // Single Uncluttered Control Bar: Search + Expandable Message Style Pill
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
                    placeholder = { Text("Search party or phone...", fontSize = 12.5.sp, color = TextMuted) },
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
                    color = if (showStyleControls) BrandPrimaryBlue else ChopdaSurface,
                    border = BorderStroke(1.dp, if (showStyleControls) BrandPrimaryBlue else ChopdaBorder),
                    modifier = Modifier
                        .height(52.dp)
                        .clickable { showStyleControls = !showStyleControls }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            Icons.Default.Tune,
                            contentDescription = "Message style & filters",
                            tint = if (showStyleControls) Color.White else BrandPrimaryBlue,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${selectedTone.label} · ${selectedLang.label}",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (showStyleControls) Color.White else TextPrimary
                        )
                        Icon(
                            if (showStyleControls) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = if (showStyleControls) Color.White else TextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Expandable Message Style, Language, Preview & Filters Drawer
            AnimatedVisibility(
                visible = showStyleControls,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = ChopdaSurface,
                    border = BorderStroke(1.dp, ChopdaBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Tone row
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text("MESSAGE TONE", fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp, color = TextMuted)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ReminderTone.entries.forEach { tone ->
                                    val sel = selectedTone == tone
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (sel) BrandPrimaryBlue else ChopdaSurfaceVariant,
                                        border = BorderStroke(1.dp, if (sel) BrandPrimaryBlue else ChopdaBorder),
                                        modifier = Modifier.weight(1f).clickable { selectedTone = tone }
                                    ) {
                                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 7.dp)) {
                                            Text(tone.label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (sel) Color.White else TextPrimary)
                                        }
                                    }
                                }
                            }
                        }

                        // Language row
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text("LANGUAGE", fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp, color = TextMuted)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ReminderLang.entries.forEach { lang ->
                                    val sel = selectedLang == lang
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (sel) BrandAccentSoft else ChopdaSurfaceVariant,
                                        border = BorderStroke(1.dp, if (sel) BrandPrimaryBlue else ChopdaBorder),
                                        modifier = Modifier.weight(1f).clickable { selectedLang = lang }
                                    ) {
                                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 7.dp)) {
                                            Text(lang.label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (sel) BrandPrimaryBlue else TextPrimary)
                                        }
                                    }
                                }
                            }
                        }

                        // Live preview box
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFF0FDF4),
                            border = BorderStroke(1.dp, Color(0xFFBBF7D0))
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text("LIVE PREVIEW", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF15803D))
                                Text(
                                    text = previewMessage,
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp,
                                    color = Color(0xFF14532D),
                                    maxLines = 4,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // Status & Sort row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val unsentCount = pendingDebtors.size - remindedCount
                            listOf(
                                Triple("ALL", "All", filterMode == "ALL"),
                                Triple("UNSENT", "Pending ($unsentCount)", filterMode == "UNSENT"),
                                Triple("SENT", "Sent ($remindedCount)", filterMode == "SENT")
                            ).forEach { (key, label, active) ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (active) BrandAccentSoft else ChopdaSurfaceVariant,
                                    border = BorderStroke(1.dp, if (active) BrandPrimaryBlue else ChopdaBorder),
                                    modifier = Modifier.clickable { filterMode = key }
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 11.sp,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        color = if (active) BrandPrimaryBlue else TextMuted,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = ChopdaSurfaceVariant,
                                border = BorderStroke(1.dp, ChopdaBorder),
                                modifier = Modifier.clickable { sortByHighest = !sortByHighest }
                            ) {
                                Text(
                                    text = if (sortByHighest) "Sort: High ₹" else "Sort: A–Z",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Spacious Party Recovery Cards
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (filteredDebtors.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (pendingDebtors.isEmpty()) "All customer dues are settled!" else "No matching parties found",
                                color = if (pendingDebtors.isEmpty()) EmeraldJama else TextMuted,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.5.sp
                            )
                        }
                    }
                } else {
                    items(filteredDebtors, key = { "debtor_${it.id}_${it.name}|${it.phone}" }) { debtor ->
                        val debtorKey = "${debtor.name}|${debtor.phone}"
                        val sentVia = remindedMap[debtorKey]
                        val msg = buildSmartReminderMessage(
                            customerName = debtor.name,
                            firmName = firmName,
                            amount = debtor.balanceDue,
                            upiVpa = upiVpa,
                            tone = selectedTone,
                            lang = selectedLang
                        )
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = ChopdaSurface,
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (sentVia != null) EmeraldJama.copy(alpha = 0.45f) else ChopdaBorder
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(11.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (sentVia != null) EmeraldJama.copy(alpha = 0.14f) else BrandAccentSoft),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = firmMonogram(debtor.name, "PT"),
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (sentVia != null) EmeraldJama else BrandPrimaryBlue
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = debtor.name,
                                            fontSize = 14.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = debtor.phone.ifBlank { "No phone saved" },
                                                fontSize = 11.5.sp,
                                                color = TextSubtle
                                            )
                                            if (sentVia != null) {
                                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldJama, modifier = Modifier.size(12.dp))
                                                Text(
                                                    text = "Via $sentVia",
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = EmeraldJama
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = CurrencyFormatter.formatCurrencyExact(debtor.balanceDue),
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = WarningAmberInk,
                                        style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color(0xFF16A34A),
                                        modifier = Modifier
                                            .weight(1.35f)
                                            .height(38.dp)
                                            .clickable {
                                                if (debtor.phone.isBlank()) {
                                                    onShowToast("Add phone number for ${debtor.name} first")
                                                } else {
                                                    remindedMap[debtorKey] = "WhatsApp"
                                                    onSendWhatsApp(debtor.name, debtor.phone, msg)
                                                }
                                            }
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("WhatsApp", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                        }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = BrandAccentSoft,
                                        border = BorderStroke(1.dp, BrandPrimaryBlue.copy(alpha = 0.28f)),
                                        modifier = Modifier
                                            .weight(0.9f)
                                            .height(38.dp)
                                            .clickable {
                                                if (debtor.phone.isBlank()) {
                                                    onShowToast("No phone number saved")
                                                } else {
                                                    remindedMap[debtorKey] = "Call"
                                                    onCallParty(debtor.phone)
                                                }
                                            }
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                            Icon(Icons.Default.Call, contentDescription = null, tint = BrandPrimaryBlue, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Call", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BrandPrimaryBlue)
                                        }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = ChopdaSurfaceVariant,
                                        border = BorderStroke(1.dp, ChopdaBorder),
                                        modifier = Modifier
                                            .weight(0.9f)
                                            .height(38.dp)
                                            .clickable {
                                                clipboardManager.setText(AnnotatedString(msg))
                                                remindedMap[debtorKey] = "Copied"
                                                onShowToast("${selectedTone.label} (${selectedLang.label}) reminder copied")
                                            }
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                            Icon(Icons.Default.ContentCopy, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Copy", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Sticky bottom quick-queue CTA
            if (nextUnsent != null) {
                Surface(
                    color = ChopdaSurface,
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = {
                            val msg = buildSmartReminderMessage(
                                customerName = nextUnsent.name,
                                firmName = firmName,
                                amount = nextUnsent.balanceDue,
                                upiVpa = upiVpa,
                                tone = selectedTone,
                                lang = selectedLang
                            )
                            remindedMap["${nextUnsent.name}|${nextUnsent.phone}"] = "WhatsApp"
                            onSendWhatsApp(nextUnsent.name, nextUnsent.phone, msg)
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .height(46.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Remind Next: ${nextUnsent.name.take(16)} (${CurrencyFormatter.formatCurrencyExact(nextUnsent.balanceDue)})",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
