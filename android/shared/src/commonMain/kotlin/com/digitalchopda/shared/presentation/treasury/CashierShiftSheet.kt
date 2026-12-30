package com.digitalchopda.shared.presentation.treasury

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalchopda.shared.ChopdaAppContainer
import com.digitalchopda.shared.LocalChopdaContainer
import com.digitalchopda.shared.core.designsystem.BentoAmberTint
import com.digitalchopda.shared.core.designsystem.BentoEmeraldTint
import com.digitalchopda.shared.core.designsystem.BentoRoseTint
import com.digitalchopda.shared.core.designsystem.BrandAccentSoft
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueBorder
import com.digitalchopda.shared.core.designsystem.ChopdaBorder
import com.digitalchopda.shared.core.designsystem.ChopdaBorderSubtle
import com.digitalchopda.shared.core.designsystem.ChopdaCanvas
import com.digitalchopda.shared.core.designsystem.ChopdaShimmerSkeleton
import com.digitalchopda.shared.core.designsystem.ChopdaSurface
import com.digitalchopda.shared.core.designsystem.ChopdaSurfaceVariant
import com.digitalchopda.shared.core.designsystem.EmeraldJama
import com.digitalchopda.shared.core.designsystem.EmeraldJamaBg
import com.digitalchopda.shared.core.designsystem.EmeraldJamaBorder
import com.digitalchopda.shared.core.designsystem.EmeraldJamaInk
import com.digitalchopda.shared.core.designsystem.FONT_FEATURE_TABULAR_NUMBERS
import com.digitalchopda.shared.core.designsystem.HeroRoyalBorder
import com.digitalchopda.shared.core.designsystem.HeroRoyalEnd
import com.digitalchopda.shared.core.designsystem.HeroRoyalMid
import com.digitalchopda.shared.core.designsystem.HeroRoyalStart
import com.digitalchopda.shared.core.designsystem.RubyUdhar
import com.digitalchopda.shared.core.designsystem.RubyUdharBorder
import com.digitalchopda.shared.core.designsystem.RubyUdharInk
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextPrimary
import com.digitalchopda.shared.core.designsystem.TextSubtle
import com.digitalchopda.shared.core.designsystem.WarningAmberBorder
import com.digitalchopda.shared.core.designsystem.WarningAmberInk
import com.digitalchopda.shared.network.ApiClosePosShiftRequest
import com.digitalchopda.shared.network.ApiOpenPosShiftRequest
import com.digitalchopda.shared.network.ApiPosShiftDto
import com.digitalchopda.shared.network.extractApiError
import com.digitalchopda.shared.util.CurrencyFormatter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs

private val FLOAT_PRESETS = listOf(0, 1000, 2000, 5000)

/**
 * Counter Cash Drawer / Cashier Shift Reconciliation Sheet.
 * Wired to `/api/pos/shifts/current`, `/open`, `/close`, and `/history`.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CashierShiftSheet(
    onDismiss: () -> Unit,
    container: ChopdaAppContainer = LocalChopdaContainer.current,
    defaultCashierName: String = "Main Cashier"
) {
    val scope = rememberCoroutineScope()
    val api = container.apiService

    var isLoading by remember { mutableStateOf(true) }
    var isSubmitting by remember { mutableStateOf(false) }
    var activeShift by remember { mutableStateOf<ApiPosShiftDto?>(null) }
    var history by remember { mutableStateOf<List<ApiPosShiftDto>>(emptyList()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var showHistory by remember { mutableStateOf(false) }

    // Open form
    var cashierName by remember { mutableStateOf(defaultCashierName) }
    var openingFloatText by remember { mutableStateOf("0") }
    var openNotes by remember { mutableStateOf("") }

    // Close form
    var physicalCashText by remember { mutableStateOf("") }
    var closeNotes by remember { mutableStateOf("") }

    fun loadShift() {
        scope.launch {
            isLoading = true
            errorMsg = null
            try {
                withContext(Dispatchers.Default) {
                    val curDef = async { api.getCurrentPosShift() }
                    val histDef = async { api.getPosShiftHistory() }
                    val curRes = curDef.await()
                    val histRes = histDef.await()
                    val curBody = curRes.body()
                    if (curRes.isSuccessful && curBody != null) {
                        activeShift = if (curBody.hasOpenShift == true) curBody.shift else null
                        activeShift?.let { s ->
                            physicalCashText = CurrencyFormatter.formatEditableAmount(s.effectiveExpectedCash).ifBlank { "0" }
                        }
                    } else if (!curRes.isSuccessful) {
                        errorMsg = extractApiError(curRes.errorText, "Unable to fetch drawer shift")
                    }
                    val histBody = histRes.body()
                    if (histRes.isSuccessful && histBody != null) {
                        history = histBody
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorMsg = e.message ?: "Network error"
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(Unit) { loadShift() }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = BrandPrimaryBlue,
        unfocusedBorderColor = ChopdaBorder,
        focusedLabelColor = BrandPrimaryBlue,
        unfocusedLabelColor = TextSubtle,
        cursorColor = BrandPrimaryBlue,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedContainerColor = ChopdaCanvas,
        unfocusedContainerColor = ChopdaCanvas
    )

    ModalBottomSheet(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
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
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 18.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(BrandAccentSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PointOfSale,
                        contentDescription = null,
                        tint = BrandPrimaryBlue,
                        modifier = Modifier.size(21.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Cashier Shift",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        val open = activeShift != null
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (open) EmeraldJamaBg else ChopdaSurfaceVariant)
                                .border(0.8.dp, if (open) EmeraldJamaBorder else ChopdaBorder, CircleShape)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (open) "OPEN" else "CLOSED",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (open) EmeraldJamaInk else TextMuted
                            )
                        }
                    }
                    Text(
                        text = "Cash-in-drawer float & end-of-day audit",
                        fontSize = 12.sp,
                        color = TextSubtle
                    )
                }
                IconButton(onClick = { if (!isSubmitting) onDismiss() }, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = TextMuted)
                }
            }

            if (!errorMsg.isNullOrBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = BentoRoseTint,
                    border = BorderStroke(1.dp, RubyUdharBorder)
                ) {
                    Text(errorMsg.orEmpty(), color = RubyUdharInk, fontSize = 12.sp, modifier = Modifier.padding(10.dp))
                }
            }

            if (isLoading) {
                ChopdaShimmerSkeleton(height = 120.dp, cornerRadius = 18.dp)
                ChopdaShimmerSkeleton(height = 68.dp, cornerRadius = 14.dp)
            } else {
                val shift = activeShift
                if (shift != null) {
                    val stats = shift.liveStats
                    val expected = shift.effectiveExpectedCash
                    val physical = physicalCashText.toDoubleOrNull() ?: 0.0
                    val variance = physical - expected
                    val isBalanced = abs(variance) < 0.5

                    // Royal Blue Expected Cash Card
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.dp, HeroRoyalBorder)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(listOf(HeroRoyalStart, HeroRoyalMid, HeroRoyalEnd))
                                )
                                .padding(16.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column {
                                        Text(
                                            text = "EXPECTED IN DRAWER",
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.7.sp,
                                            color = Color.White.copy(alpha = 0.78f)
                                        )
                                        Text(
                                            text = CurrencyFormatter.formatINR(expected),
                                            fontSize = 27.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White,
                                            style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = shift.cashierName?.ifBlank { "Main Cashier" } ?: "Main Cashier",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                        shift.openedAt?.take(16)?.replace("T", " ")?.let {
                                            Text(
                                                text = "Since $it",
                                                fontSize = 10.5.sp,
                                                color = Color.White.copy(alpha = 0.72f)
                                            )
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ShiftStatChip("Float", CurrencyFormatter.formatINR(stats?.openingCashFloat ?: shift.openingCash), Modifier.weight(1f))
                                    ShiftStatChip("+ Cash In", CurrencyFormatter.formatINR(stats?.cashPaymentsIn ?: 0.0), Modifier.weight(1f))
                                    ShiftStatChip("- Out/Exp", CurrencyFormatter.formatINR((stats?.cashPaymentsOut ?: 0.0) + (stats?.cashExpensesPaid ?: 0.0)), Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    // Reconciliation Form
                    Text("Close & Reconcile Shift", fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = TextPrimary)

                    OutlinedTextField(
                        value = physicalCashText,
                        onValueChange = { physicalCashText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Physical Counted Cash (₹)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Live variance banner
                    if (physicalCashText.isNotBlank()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = when {
                                isBalanced -> BentoEmeraldTint
                                variance > 0 -> BentoAmberTint
                                else -> BentoRoseTint
                            },
                            border = BorderStroke(
                                1.dp,
                                when {
                                    isBalanced -> EmeraldJamaBorder
                                    variance > 0 -> WarningAmberBorder
                                    else -> RubyUdharBorder
                                }
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (isBalanced) Icons.Default.TaskAlt else Icons.Default.WarningAmber,
                                    contentDescription = null,
                                    tint = when {
                                        isBalanced -> EmeraldJamaInk
                                        variance > 0 -> WarningAmberInk
                                        else -> RubyUdharInk
                                    },
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = when {
                                        isBalanced -> "Drawer is perfectly balanced (₹0 variance)"
                                        variance > 0 -> "Surplus of ${CurrencyFormatter.formatINR(variance)}"
                                        else -> "Shortage of ${CurrencyFormatter.formatINR(abs(variance))}"
                                    },
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = when {
                                        isBalanced -> EmeraldJamaInk
                                        variance > 0 -> WarningAmberInk
                                        else -> RubyUdharInk
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = closeNotes,
                        onValueChange = { closeNotes = it },
                        label = { Text("Closing Notes (optional)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            isSubmitting = true
                            errorMsg = null
                            scope.launch {
                                val res = withContext(Dispatchers.Default) {
                                    api.closePosShift(
                                        ApiClosePosShiftRequest(
                                            shiftId = shift.id,
                                            closingCashPhysical = physical,
                                            notes = closeNotes.trim().ifBlank { null }
                                        )
                                    )
                                }
                                isSubmitting = false
                                if (res.isSuccessful) {
                                    container.feedbackDriver.showToast("Shift closed & reconciled")
                                    closeNotes = ""
                                    loadShift()
                                } else {
                                    errorMsg = extractApiError(res.errorText, "Failed to close shift")
                                }
                            }
                        },
                        enabled = !isSubmitting,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = RubyUdhar)
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Text("Close & Reconcile Shift", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                } else {
                    // Open New Shift Form
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = ChopdaCanvas,
                        border = BorderStroke(1.dp, ChopdaBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.LockOpen, contentDescription = null, tint = BrandPrimaryBlue, modifier = Modifier.size(18.dp))
                                Text("Open New Drawer Shift", fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                            }
                            OutlinedTextField(
                                value = cashierName,
                                onValueChange = { cashierName = it },
                                label = { Text("Cashier Name") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = openingFloatText,
                                onValueChange = { openingFloatText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                label = { Text("Opening Cash Float (₹)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                shape = RoundedCornerShape(12.dp),
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FLOAT_PRESETS.forEach { preset ->
                                    val sel = openingFloatText == preset.toString()
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(if (sel) BrandPrimaryBlue else ChopdaSurface)
                                            .border(1.dp, if (sel) BrandPrimaryBlue else BrandPrimaryBlueBorder, CircleShape)
                                            .clickable { openingFloatText = preset.toString() }
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = CurrencyFormatter.formatINR(preset),
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (sel) Color.White else BrandPrimaryBlue,
                                            style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                                        )
                                    }
                                }
                            }
                            OutlinedTextField(
                                value = openNotes,
                                onValueChange = { openNotes = it },
                                label = { Text("Notes (optional)") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    isSubmitting = true
                                    errorMsg = null
                                    scope.launch {
                                        val res = withContext(Dispatchers.Default) {
                                            api.openPosShift(
                                                ApiOpenPosShiftRequest(
                                                    cashierName = cashierName.trim().ifBlank { "Main Cashier" },
                                                    openingCashFloat = openingFloatText.toDoubleOrNull() ?: 0.0,
                                                    notes = openNotes.trim().ifBlank { null }
                                                )
                                            )
                                        }
                                        isSubmitting = false
                                        if (res.isSuccessful) {
                                            container.feedbackDriver.showToast("Cashier shift opened")
                                            openNotes = ""
                                            loadShift()
                                        } else {
                                            errorMsg = extractApiError(res.errorText, "Failed to open shift")
                                        }
                                    }
                                },
                                enabled = !isSubmitting,
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue)
                            ) {
                                if (isSubmitting) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                                } else {
                                    Text("Start Shift", fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                    }
                }

                // History accordion
                if (history.isNotEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = ChopdaSurface,
                        border = BorderStroke(1.dp, ChopdaBorder)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showHistory = !showHistory }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Default.History, contentDescription = null, tint = BrandPrimaryBlue, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "Recent Shift History (${history.size})",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = if (showHistory) "Hide" else "View",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = BrandPrimaryBlue
                                )
                            }
                            AnimatedVisibility(visible = showHistory) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    history.take(8).forEachIndexed { idx, h ->
                                        if (idx >= 0) HorizontalDivider(color = ChopdaBorderSubtle, thickness = 1.dp)
                                        val diff = h.discrepancyAmount ?: ((h.closingCash ?: 0.0) - (h.expectedCash ?: 0.0))
                                        val bal = abs(diff) < 0.5
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = h.cashierName?.ifBlank { "Cashier" } ?: "Cashier",
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = TextPrimary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "Float ${CurrencyFormatter.formatINR(h.openingCash)} • ${h.openedAt?.take(10).orEmpty()}",
                                                    fontSize = 11.sp,
                                                    color = TextSubtle
                                                )
                                            }
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text(
                                                    text = CurrencyFormatter.formatINR(h.closingCash ?: h.effectiveExpectedCash),
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = TextPrimary,
                                                    style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                                                )
                                                Text(
                                                    text = when {
                                                        h.status.equals("open", ignoreCase = true) -> "ACTIVE"
                                                        bal -> "Balanced"
                                                        diff > 0 -> "+${CurrencyFormatter.formatINR(diff)}"
                                                        else -> "-${CurrencyFormatter.formatINR(abs(diff))}"
                                                    },
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = when {
                                                        h.status.equals("open", ignoreCase = true) -> BrandPrimaryBlue
                                                        bal -> EmeraldJamaInk
                                                        diff > 0 -> WarningAmberInk
                                                        else -> RubyUdharInk
                                                    },
                                                    style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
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
        }
    }
}

@Composable
private fun ShiftStatChip(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(alpha = 0.14f))
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Text(text = label, fontSize = 10.sp, color = Color.White.copy(alpha = 0.78f), maxLines = 1)
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
        )
    }
}
