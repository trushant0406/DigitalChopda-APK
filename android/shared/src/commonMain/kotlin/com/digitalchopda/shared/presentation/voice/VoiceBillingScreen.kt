package com.digitalchopda.shared.presentation.voice

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PauseCircleOutline
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.digitalchopda.shared.ChopdaAppContainer
import com.digitalchopda.shared.LocalChopdaContainer
import com.digitalchopda.shared.core.designsystem.BentoAmberInk
import com.digitalchopda.shared.core.designsystem.BentoAmberTint
import com.digitalchopda.shared.core.designsystem.BentoBlueTint
import com.digitalchopda.shared.core.designsystem.BentoEmeraldInk
import com.digitalchopda.shared.core.designsystem.BentoEmeraldTint
import com.digitalchopda.shared.core.designsystem.BentoRoseInk
import com.digitalchopda.shared.core.designsystem.BentoRoseTint
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk
import com.digitalchopda.shared.core.designsystem.ChopdaBorder
import com.digitalchopda.shared.core.designsystem.ChopdaCanvas
import com.digitalchopda.shared.core.designsystem.ChopdaCircleBackButton
import com.digitalchopda.shared.core.designsystem.ChopdaSurface
import com.digitalchopda.shared.core.designsystem.ChopdaSurfaceVariant
import com.digitalchopda.shared.core.designsystem.DangerRed
import com.digitalchopda.shared.core.designsystem.HeroRoyalEnd
import com.digitalchopda.shared.core.designsystem.HeroRoyalMid
import com.digitalchopda.shared.core.designsystem.HeroRoyalStart
import com.digitalchopda.shared.core.designsystem.StickyFooterBorder
import com.digitalchopda.shared.core.designsystem.StickyFooterTint
import com.digitalchopda.shared.core.designsystem.SuccessGreen
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextPrimary
import com.digitalchopda.shared.core.designsystem.bouncyClick
import com.digitalchopda.shared.domain.gst.GstAnomalyGuard
import com.digitalchopda.shared.domain.gst.GstAnomalyInlineBanner
import com.digitalchopda.shared.domain.gst.GstGuardLineInput
import com.digitalchopda.shared.domain.model.Company
import com.digitalchopda.shared.network.ApiVoiceDraftItem
import com.digitalchopda.shared.network.ApiVoiceShortcutIntent
import com.digitalchopda.shared.network.ApiVoiceWarning
import com.digitalchopda.shared.rememberAudioPermissionRequester
import com.digitalchopda.shared.resources.Res
import com.digitalchopda.shared.resources.illus_voice_hero
import com.digitalchopda.shared.util.CurrencyFormatter
import org.jetbrains.compose.resources.painterResource
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VoiceBillingScreen(
    container: ChopdaAppContainer = LocalChopdaContainer.current,
    onNavigateBack: () -> Unit,
    onNavigateToPdfViewer: (filePath: String, invoiceId: Long, customerName: String, customerPhone: String, invoiceNumber: String, docType: String, serverOrderId: Long) -> Unit = { _, _, _, _, _, _, _ -> },
    onOpenShortcut: (ApiVoiceShortcutIntent) -> Unit = {},
    viewModel: VoiceBillingViewModel = viewModel { VoiceBillingViewModel(container) }
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val liveAmplitude by viewModel.amplitudeFlow.collectAsStateWithLifecycle()
    val elapsedSec by viewModel.elapsedSecFlow.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    val activeCompanyFlow by remember { container.companyRepository.getActiveCompanyFlow() }
        .collectAsStateWithLifecycle(initialValue = container.companyRepository.cachedActiveCompany)
    val activeCompany = activeCompanyFlow ?: remember {
        Company(id = 1L, firmName = "DigitalChopda", ownerName = "Owner", isActive = true)
    }

    var editingItemIndex by remember { mutableStateOf<Int?>(null) }
    var showParkedSheet by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }

    val requestMicPermission = rememberAudioPermissionRequester { granted ->
        if (granted) {
            viewModel.startRecording()
        } else {
            container.feedbackDriver.showToast("Microphone permission is needed to use Voice Billing.", isError = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ChopdaCanvas)
    ) {
        // 1. Compact Header Bar
        Surface(
            color = ChopdaSurface,
            shadowElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ChopdaCircleBackButton(onClick = {
                    if (state.phase == VoiceRecordingPhase.LISTENING) viewModel.cancelRecording()
                    onNavigateBack()
                })
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Voice Billing",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Brush.horizontalGradient(listOf(HeroRoyalStart, HeroRoyalEnd)))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("AI FAST", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        }
                    }
                    val subtitle = when {
                        state.isOffline -> "Offline · Park drafts or type manually"
                        state.lastLatencyMs > 0L -> "Last turn ${state.lastLatencyMs / 1000.0}s · ${state.usedThisMonth} turns this month"
                        else -> "Speak Gujarati, Hindi or English naturally"
                    }
                    Text(
                        text = subtitle,
                        fontSize = 11.5.sp,
                        color = if (state.isOffline) BentoRoseInk else TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Parked Bills pill
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (state.parkedBills.isNotEmpty()) BentoAmberTint else ChopdaSurfaceVariant,
                    border = BorderStroke(1.dp, ChopdaBorder),
                    modifier = Modifier.bouncyClick { showParkedSheet = true }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Default.PauseCircleOutline,
                            contentDescription = "Parked bills",
                            tint = if (state.parkedBills.isNotEmpty()) BentoAmberInk else TextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${state.parkedBills.size}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (state.parkedBills.isNotEmpty()) BentoAmberInk else TextPrimary
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(ChopdaSurfaceVariant)
                        .clickable { showSettingsSheet = true },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Settings, contentDescription = "Voice settings", tint = TextPrimary, modifier = Modifier.size(18.dp))
                }
            }
        }

        // 2. Context Strip: Party · Tax · Payment · Undo/Redo
        Surface(
            color = ChopdaSurface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Party Chip
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = BentoBlueTint,
                            border = BorderStroke(1.dp, BrandPrimaryBlue.copy(alpha = 0.25f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Default.Person, contentDescription = null, tint = BrandPrimaryBlue, modifier = Modifier.size(14.dp))
                                Text(
                                    text = state.draft.customerName.ifBlank { "Walk-in" },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BrandPrimaryBlueInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // Tax Mode Toggle Chip
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ChopdaSurfaceVariant,
                            border = BorderStroke(1.dp, ChopdaBorder),
                            modifier = Modifier.clickable { viewModel.toggleTaxMode() }
                        ) {
                            Text(
                                text = if (state.draft.taxMode == "igst") "IGST" else "CGST+SGST",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                            )
                        }

                        // Payment Quick Cycle Chip
                        val payLabel = when {
                            state.draft.paymentStatus == "paid" && state.draft.paymentMethod == "upi" -> "Paid · UPI"
                            state.draft.paymentStatus == "paid" -> "Paid · Cash"
                            state.draft.paymentStatus == "partially_paid" -> "Partial"
                            else -> "Udhaar"
                        }
                        val payBg = if (state.draft.paymentStatus == "paid") BentoEmeraldTint else BentoAmberTint
                        val payInk = if (state.draft.paymentStatus == "paid") BentoEmeraldInk else BentoAmberInk
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = payBg,
                            modifier = Modifier.clickable {
                                when {
                                    state.draft.paymentStatus == "pending" -> viewModel.setPaymentChoice("paid", "cash")
                                    state.draft.paymentStatus == "paid" && state.draft.paymentMethod != "upi" -> viewModel.setPaymentChoice("paid", "upi")
                                    else -> viewModel.setPaymentChoice("pending", "credit")
                                }
                            }
                        ) {
                            Text(
                                text = payLabel,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = payInk,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                            )
                        }
                    }

                    // Undo / Redo
                    IconButton(
                        onClick = { viewModel.undo() },
                        enabled = state.undoStack.isNotEmpty(),
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.Undo,
                            contentDescription = "Undo",
                            tint = if (state.undoStack.isNotEmpty()) BrandPrimaryBlue else TextMuted.copy(alpha = 0.4f),
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    IconButton(
                        onClick = { viewModel.redo() },
                        enabled = state.redoStack.isNotEmpty(),
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.Redo,
                            contentDescription = "Redo",
                            tint = if (state.redoStack.isNotEmpty()) BrandPrimaryBlue else TextMuted.copy(alpha = 0.4f),
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
                HorizontalDivider(color = ChopdaBorder)
            }
        }

        // 3. Scrollable Voice Draft Canvas
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Error banner
            if (!state.error.isNullOrBlank()) {
                item(key = "error_banner") {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = BentoRoseTint,
                        border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.WarningAmber, contentDescription = null, tint = BentoRoseInk, modifier = Modifier.size(18.dp))
                            Text(state.error.orEmpty(), fontSize = 12.5.sp, color = BentoRoseInk, modifier = Modifier.weight(1f))
                            IconButton(onClick = { viewModel.clearError() }, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = BentoRoseInk, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            // Transcript + Diff Strip
            if (state.lastTranscript.isNotBlank() || state.lastDiffSummary.isNotEmpty()) {
                item(key = "diff_strip") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ChopdaSurface,
                        border = BorderStroke(1.dp, BrandPrimaryBlue.copy(alpha = 0.2f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (state.lastTranscript.isNotBlank()) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = BrandPrimaryBlue, modifier = Modifier.size(14.dp))
                                    Text(
                                        text = "\"${state.lastTranscript}\"",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = TextPrimary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            if (state.lastDiffSummary.isNotEmpty()) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    state.lastDiffSummary.forEach { d ->
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(BentoBlueTint)
                                                .padding(horizontal = 8.dp, vertical = 3.dp)
                                        ) {
                                            Text(d, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = BrandPrimaryBlueInk)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Confirm Clear safety card
            if (state.requiresConfirmClear) {
                item(key = "confirm_clear") {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = BentoAmberTint,
                        border = BorderStroke(1.dp, BentoAmberInk.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                "Clear all items from this bill?",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = BentoAmberInk,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = ChopdaSurface,
                                modifier = Modifier.clickable { viewModel.dismissConfirmClear() }
                            ) {
                                Text("Keep", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextPrimary, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = DangerRed,
                                modifier = Modifier.clickable { viewModel.confirmClearAllItems() }
                            ) {
                                Text("Clear", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                            }
                        }
                    }
                }
            }

            // Offline Voice Queue Banner
            if (state.offlineQueue.isNotEmpty()) {
                item(key = "offline_queue_banner") {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = BentoAmberTint,
                        border = BorderStroke(1.dp, BentoAmberInk.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.PauseCircleOutline, contentDescription = null, tint = BentoAmberInk, modifier = Modifier.size(18.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "${state.offlineQueue.size} voice note${if (state.offlineQueue.size == 1) "" else "s"} queued offline",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BentoAmberInk
                                )
                                Text(
                                    if (state.isOffline) "Will parse once internet returns" else "Ready to parse now",
                                    fontSize = 11.sp,
                                    color = BentoAmberInk.copy(alpha = 0.85f)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (state.isOffline) ChopdaSurface.copy(alpha = 0.6f) else BrandPrimaryBlue,
                                modifier = Modifier.clickable(enabled = !state.isOffline && state.phase == VoiceRecordingPhase.IDLE) {
                                    viewModel.processNextOfflineQueuedItem()
                                }
                            ) {
                                Text(
                                    "Parse Next",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (state.isOffline) TextMuted else Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Zero-Typing Shortcut Intent Action Card (Payment-In / Expense / Stock)
            state.shortcutIntent?.let { shortcut ->
                item(key = "shortcut_intent_card") {
                    val (title, subtitle, cta) = when (shortcut.intent) {
                        "log_expense" -> Triple(
                            "Log Expense · ${CurrencyFormatter.format(shortcut.amount ?: 0.0)}",
                            "${shortcut.categoryHint ?: "Expense"} · ${(shortcut.paymentMethod ?: "cash").uppercase()}",
                            "Open Expenses"
                        )
                        "khata_payment_in" -> Triple(
                            "Payment In · ${CurrencyFormatter.format(shortcut.amount ?: 0.0)}",
                            "From ${shortcut.partyName ?: "Party"} · ${(shortcut.paymentMethod ?: "cash").uppercase()}",
                            "Open Parties"
                        )
                        else -> Triple(
                            "Adjust Stock · ${if ((shortcut.quantityDelta ?: 0.0) >= 0) "+" else ""}${shortcut.quantityDelta?.toInt() ?: 0} ${shortcut.unit ?: "PCS"}",
                            shortcut.itemName ?: "Product",
                            "Open Inventory"
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = BentoBlueTint,
                        border = BorderStroke(1.dp, BrandPrimaryBlue.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = BrandPrimaryBlue, modifier = Modifier.size(20.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(title, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = BrandPrimaryBlueInk)
                                Text(subtitle, fontSize = 11.5.sp, color = TextMuted)
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = BrandPrimaryBlue,
                                modifier = Modifier.clickable {
                                    VoiceShortcutHandoff.put(shortcut)
                                    viewModel.dismissShortcutIntent()
                                    onOpenShortcut(shortcut)
                                }
                            ) {
                                Text(cta, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp))
                            }
                        }
                    }
                }
            }

            // Live GST Anomaly Guard Banner
            if (state.draft.items.isNotEmpty()) {
                item(key = "gst_guard_banner") {
                    val anomalies = remember(activeCompany.gstin, activeCompany.stateCode, state.draft.gstin, state.draft.state, state.draft.taxMode, state.draft.items) {
                        GstAnomalyGuard.evaluateInvoice(
                            companyGstin = activeCompany.gstin,
                            companyState = activeCompany.stateCode,
                            partyGstin = state.draft.gstin,
                            partyState = state.draft.state,
                            taxMode = state.draft.taxMode,
                            items = state.draft.items.map {
                                GstGuardLineInput(
                                    name = it.productName,
                                    gstRate = it.gstRate,
                                    hsnCode = it.hsnCode,
                                    unitPrice = it.unitPrice.toDoubleOrNull()
                                )
                            }
                        )
                    }
                    GstAnomalyInlineBanner(
                        anomalies = anomalies,
                        onApplyFix = { fix ->
                            when (fix) {
                                "switch_to_igst" -> viewModel.setTaxMode("igst")
                                "switch_to_split" -> viewModel.setTaxMode("split")
                            }
                        }
                    )
                }
            }

            // Actionable Warning Cards
            itemsIndexed(
                items = state.warnings.filterNot { it.code == "CONFIRM_CLEAR_ITEMS" },
                key = { i, w -> "warn_${i}_${w.code}_${w.lineNo}" }
            ) { _, warning ->
                VoiceWarningCard(
                    warning = warning,
                    onPickParty = { cand -> viewModel.resolveAmbiguousParty(warning, cand) },
                    onPickProduct = { cand -> viewModel.resolveAmbiguousProduct(warning, cand) },
                    onPickPriceBasis = { isTotal -> viewModel.resolvePriceBasis(warning, isTotal) },
                    onApplyLastPrice = { viewModel.applyPartyLastPrice(warning) },
                    onEditRate = {
                        val idx = (warning.lineNo ?: 0) - 1
                        if (idx in state.draft.items.indices) editingItemIndex = idx
                    }
                )
            }

            // Empty State OR Itemized Draft List
            if (state.draft.items.isEmpty()) {
                item(key = "empty_hero") {
                    VoiceEmptyStateCard(
                        phase = state.phase,
                        onTapSample = { sample -> viewModel.submitTextCommand(sample) }
                    )
                }
            } else {
                itemsIndexed(
                    items = state.draft.items,
                    key = { idx, item -> "line_${idx}_${item.productName}_${item.productId}" }
                ) { idx, item ->
                    VoiceDraftLineItemCard(
                        index = idx + 1,
                        item = item,
                        onIncrement = { viewModel.adjustItemQty(idx, 1.0) },
                        onDecrement = { viewModel.adjustItemQty(idx, -1.0) },
                        onEdit = { editingItemIndex = idx }
                    )
                }
            }

            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(6.dp))
            }
        }

        // 4. Sticky Expandable Total + Hybrid Input + Live Waveform Orb
        Surface(
            color = ChopdaSurface,
            shadowElevation = 10.dp,
            border = BorderStroke(1.dp, StickyFooterBorder),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Expandable Total Bar when items exist
                if (state.draft.items.isNotEmpty()) {
                    val fin = state.draft.financials
                    AnimatedVisibility(
                        visible = state.showTotalsBreakdown,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = StickyFooterTint,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                BreakdownRow("Subtotal", CurrencyFormatter.format(fin.itemsSubtotal))
                                if (fin.totalDiscount > 0.0) {
                                    BreakdownRow("Discount", "-${CurrencyFormatter.format(fin.totalDiscount)}", valueColor = BentoEmeraldInk)
                                }
                                if (fin.igstAmount > 0.0) {
                                    BreakdownRow("IGST", CurrencyFormatter.format(fin.igstAmount))
                                } else {
                                    BreakdownRow("CGST + SGST", CurrencyFormatter.format(fin.taxAmount))
                                }
                                if (abs(fin.roundOff) > 0.001) {
                                    BreakdownRow("Round Off", CurrencyFormatter.format(fin.roundOff))
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { viewModel.toggleTotalsBreakdown() }
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                "${state.draft.items.size} items · Total",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextMuted
                            )
                            Icon(
                                if (state.showTotalsBreakdown) Icons.Default.ExpandMore else Icons.Default.ExpandLess,
                                contentDescription = "Toggle breakdown",
                                tint = TextMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            CurrencyFormatter.format(fin.grandTotal),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = BrandPrimaryBlueInk
                        )
                    }
                }

                // Hybrid Type-or-Speak Bar (for noisy shops)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(ChopdaSurfaceVariant)
                        .border(1.dp, ChopdaBorder, RoundedCornerShape(14.dp))
                        .padding(start = 12.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        if (state.commandText.isEmpty()) {
                            Text(
                                "Or type: \"2 kg sugar 45, 10% off\"",
                                fontSize = 12.5.sp,
                                color = TextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = state.commandText,
                            onValueChange = { viewModel.updateCommandText(it) },
                            singleLine = true,
                            textStyle = TextStyle(fontSize = 13.sp, color = TextPrimary, fontWeight = FontWeight.Medium),
                            cursorBrush = SolidColor(BrandPrimaryBlue),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(onSend = { viewModel.submitTextCommand() }),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (state.commandText.isNotBlank()) BrandPrimaryBlue else Color.Transparent)
                            .clickable(enabled = state.commandText.isNotBlank() && state.phase != VoiceRecordingPhase.PROCESSING) {
                                viewModel.submitTextCommand()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send command",
                            tint = if (state.commandText.isNotBlank()) Color.White else TextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                // Language selector pills (compact single row)
                if (state.phase == VoiceRecordingPhase.IDLE) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        VOICE_LANGUAGE_OPTIONS.forEach { opt ->
                            val selected = state.langCode == opt.code
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(if (selected) BrandPrimaryBlue else ChopdaSurfaceVariant)
                                    .clickable { viewModel.setLanguage(opt.code) }
                                    .padding(horizontal = 11.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = opt.label,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color.White else TextMuted
                                )
                            }
                        }
                    }
                }

                // Center-Stage Animated Voice Orb + Action Controls
                AnimatedContent(
                    targetState = state.phase,
                    label = "VoiceOrbPhase"
                ) { phase ->
                    when (phase) {
                        VoiceRecordingPhase.IDLE -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (state.draft.items.isNotEmpty()) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = ChopdaSurfaceVariant,
                                        border = BorderStroke(1.dp, ChopdaBorder),
                                        modifier = Modifier.height(50.dp).bouncyClick { viewModel.parkCurrentDraft() }
                                    ) {
                                        Box(modifier = Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                                            Text("Park", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                        }
                                    }
                                }

                                // Primary Mic Orb Button
                                val pulse = rememberInfiniteTransition(label = "micPulse")
                                val ringScale by pulse.animateFloat(
                                    initialValue = 1f,
                                    targetValue = 1.07f,
                                    animationSpec = infiniteRepeatable(
                                        animation = tween(1100, easing = FastOutSlowInEasing),
                                        repeatMode = RepeatMode.Reverse
                                    ),
                                    label = "ringScale"
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp)
                                        .shadow(6.dp, RoundedCornerShape(18.dp), ambientColor = BrandPrimaryBlue.copy(alpha = 0.3f))
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(Brush.horizontalGradient(listOf(HeroRoyalStart, HeroRoyalMid, HeroRoyalEnd)))
                                        .bouncyClick {
                                            if (container.voiceRecorderDriver.hasPermission()) {
                                                viewModel.startRecording()
                                            } else {
                                                requestMicPermission()
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(30.dp)
                                                .scale(ringScale)
                                                .clip(CircleShape)
                                                .background(Color.White.copy(alpha = 0.22f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.Mic, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                        }
                                        Text(
                                            text = if (state.draft.items.isEmpty()) "Tap to Speak" else "Add / Edit by Voice",
                                            fontSize = 14.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White
                                        )
                                    }
                                }

                                if (state.draft.items.isNotEmpty()) {
                                    Button(
                                        onClick = {
                                            if (state.isAppendMode) {
                                                VoiceAppendResultHandoff.put(viewModel.recomputeDraftFinancials(state.draft))
                                                onNavigateBack()
                                            } else {
                                                viewModel.saveInvoice(activeCompany)
                                            }
                                        },
                                        enabled = !state.isSaving,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = if (state.isAppendMode) BrandPrimaryBlue else SuccessGreen),
                                        contentPadding = PaddingValues(horizontal = 14.dp),
                                        modifier = Modifier.height(52.dp)
                                    ) {
                                        if (state.isSaving) {
                                            CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                                        } else {
                                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(if (state.isAppendMode) "Apply" else "Save", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                                        }
                                    }
                                }
                            }
                        }

                        VoiceRecordingPhase.LISTENING -> {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                LiveWaveformVisualizer(amplitude = liveAmplitude)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    // Cancel
                                    Surface(
                                        shape = CircleShape,
                                        color = BentoRoseTint,
                                        modifier = Modifier.size(46.dp).clickable { viewModel.cancelRecording() }
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Default.Close, contentDescription = "Cancel", tint = BentoRoseInk, modifier = Modifier.size(22.dp))
                                        }
                                    }

                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        val mins = elapsedSec / 60
                                        val secs = elapsedSec % 60
                                        val secStr = secs.toString().padStart(2, '0')
                                        Text(
                                            text = "Listening · $mins:$secStr / 0:${state.maxDurationSec}",
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = BrandPrimaryBlueInk
                                        )
                                        Text(
                                            text = if (state.autoStopOnSilence) "Auto-stops when you pause" else "Tap checkmark when done",
                                            fontSize = 11.sp,
                                            color = TextMuted
                                        )
                                    }

                                    // Stop & Process
                                    Surface(
                                        shape = CircleShape,
                                        color = BrandPrimaryBlue,
                                        modifier = Modifier.size(46.dp).clickable { viewModel.stopAndProcessRecording() }
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Default.Check, contentDescription = "Done speaking", tint = Color.White, modifier = Modifier.size(24.dp))
                                        }
                                    }
                                }
                            }
                        }

                        VoiceRecordingPhase.PROCESSING -> {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(BentoBlueTint),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                CircularProgressIndicator(
                                    color = BrandPrimaryBlue,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Understanding your bill...",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BrandPrimaryBlueInk
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Bottom Sheets
    editingItemIndex?.let { idx ->
        state.draft.items.getOrNull(idx)?.let { item ->
            VoiceEditItemSheet(
                item = item,
                onDismiss = { editingItemIndex = null },
                onSave = { updated -> viewModel.updateItem(idx, updated) },
                onDelete = { viewModel.removeItem(idx) }
            )
        }
    }

    if (showParkedSheet) {
        VoiceParkedBillsSheet(
            parkedBills = state.parkedBills,
            onDismiss = { showParkedSheet = false },
            onResume = { id -> viewModel.resumeParkedBill(id) },
            onDelete = { id -> viewModel.deleteParkedBill(id) }
        )
    }

    if (showSettingsSheet) {
        VoiceSettingsSheet(
            state = state,
            onDismiss = { showSettingsSheet = false },
            onSelectLang = { viewModel.setLanguage(it) },
            onSelectSttMode = { viewModel.setSttMode(it) },
            onToggleAutoStop = { viewModel.setAutoStopOnSilence(it) },
            onToggleChime = { viewModel.setChimeEnabled(it) }
        )
    }

    state.savedResult?.let { saved ->
        VoiceSavedSuccessSheet(
            saved = saved,
            onViewPdf = {
                viewModel.dismissSavedResult()
                scope.launch {
                    val path = container.pdfStorage.generateOfflineInvoicePdf(activeCompany, saved.invoice)
                    if (path != null) {
                        onNavigateToPdfViewer(
                            path,
                            saved.invoiceEntity.id,
                            saved.invoice.customerName,
                            saved.invoice.customerPhone,
                            saved.invoice.invoiceNumber,
                            "invoice",
                            saved.invoiceEntity.serverOrderId ?: 0L
                        )
                    } else {
                        container.feedbackDriver.showToast("Could not open PDF.", isError = true)
                    }
                }
            },
            onShareWhatsApp = {
                val msg = buildString {
                    append("*${activeCompany.firmName}*\n")
                    append("Invoice: *${saved.invoice.invoiceNumber}*\n")
                    append("Total: *${CurrencyFormatter.format(saved.invoice.grandTotal)}*\n")
                    append("Status: ${saved.invoice.status.name}")
                }
                if (saved.invoice.customerPhone.isNotBlank()) {
                    container.shareLauncher.openWhatsApp(saved.invoice.customerPhone, msg)
                } else {
                    container.shareLauncher.shareText(msg, "Share Invoice")
                }
            },
            onThermalPrint = {
                scope.launch {
                    val res = container.thermalPrinterDriver.printInvoiceReceipt(
                        deviceAddress = container.thermalPrinterDriver.getLastPrinterAddress(),
                        company = activeCompany,
                        invoice = saved.invoice,
                        widthMm = container.thermalPrinterDriver.getRollWidthMm()
                    )
                    if (res.isSuccess) {
                        container.feedbackDriver.showToast("Sent to thermal printer.")
                    } else {
                        container.feedbackDriver.showToast(
                            res.exceptionOrNull()?.message ?: "Connect a printer in Settings first.",
                            isError = true
                        )
                    }
                }
            },
            onNewVoiceBill = { viewModel.startFreshBill() },
            onDone = {
                viewModel.dismissSavedResult()
                onNavigateBack()
            }
        )
    }
}

@Composable
private fun LiveWaveformVisualizer(amplitude: Float) {
    val barCount = 24
    val transition = rememberInfiniteTransition(label = "waveAnim")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Restart),
        label = "wavePhase"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(34.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally)
    ) {
        for (i in 0 until barCount) {
            val centerBias = 1f - abs(i - (barCount - 1) / 2f) / (barCount / 2f)
            val wave = ((sin(phase + i * 0.55f) + 1f) / 2f)
            val boosted = (0.18f + (amplitude.coerceIn(0.08f, 1f) * 0.82f * centerBias * (0.45f + 0.55f * wave)))
            val heightDp = (6 + 26 * boosted).dp
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(heightDp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(
                        Brush.verticalGradient(listOf(HeroRoyalStart, HeroRoyalEnd))
                    )
            )
        }
    }
}

@Composable
private fun VoiceEmptyStateCard(
    phase: VoiceRecordingPhase,
    onTapSample: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 18.dp, bottom = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Image(
            painter = painterResource(Res.drawable.illus_voice_hero),
            contentDescription = "Voice billing",
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(112.dp)
        )

        Text(
            text = if (phase == VoiceRecordingPhase.LISTENING) "Speak your items & prices..." else "Speak like you bill at the counter",
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Add multiple items, GST rates, discounts, party name & GPay/udhaar in one go — or build turn by turn.",
            fontSize = 12.5.sp,
            color = TextMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Column(
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                "TAP TO TRY A PHRASE",
                fontSize = 10.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = BrandPrimaryBlue,
                modifier = Modifier.padding(start = 4.dp)
            )
            VOICE_SAMPLE_PHRASES.forEach { sample ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ChopdaSurface,
                    border = BorderStroke(1.dp, ChopdaBorder),
                    modifier = Modifier.fillMaxWidth().bouncyClick { onTapSample(sample) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = BrandPrimaryBlue, modifier = Modifier.size(16.dp))
                        Text(
                            text = "\"$sample\"",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VoiceDraftLineItemCard(
    index: Int,
    item: ApiVoiceDraftItem,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onEdit: () -> Unit
) {
    val qty = item.quantity.toDoubleOrNull() ?: 1.0
    val rate = item.unitPrice.toDoubleOrNull()
    val gross = if (rate != null) qty * rate else 0.0
    val discAmt = if (item.discountMode == "amount") item.discountAmount else gross * (item.discountPercent / 100.0)
    val net = (gross - discAmt).coerceAtLeast(0.0)
    val lineTotal = net + (net * item.gstRate / 100.0)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ChopdaSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (rate == null) DangerRed.copy(alpha = 0.5f) else ChopdaBorder
        ),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onEdit)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(BentoBlueTint),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("$index", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = BrandPrimaryBlueInk)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = item.productName,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (rate != null) "${CurrencyFormatter.format(rate)}/${item.unit}" else "Tap to enter rate",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (rate == null) BentoRoseInk else TextMuted
                            )
                            if (item.gstRate > 0.0) {
                                TagPill("GST ${item.gstRate.toInt()}%", BentoBlueTint, BrandPrimaryBlueInk)
                            }
                            when (item.priceSource) {
                                "catalog" -> TagPill("Catalog", BentoEmeraldTint, BentoEmeraldInk)
                                "party_price" -> TagPill("Party Rate", BentoAmberTint, BentoAmberInk)
                            }
                            if (item.partyLastPrice != null && item.partyLastPrice > 0.0 && item.priceSource != "party_price") {
                                val lpLabel = "Last ${CurrencyFormatter.format(item.partyLastPrice)}"
                                TagPill(lpLabel, BentoAmberTint, BentoAmberInk)
                            }
                        }
                    }
                }

                Text(
                    text = if (rate != null) CurrencyFormatter.format(lineTotal) else "—",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = BrandPrimaryBlueInk
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Stepper
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(ChopdaSurfaceVariant)
                        .border(1.dp, ChopdaBorder, RoundedCornerShape(10.dp)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(32.dp).clickable(onClick = onDecrement),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Decrease qty", tint = TextPrimary, modifier = Modifier.size(16.dp))
                    }
                    Text(
                        text = "${item.quantity} ${item.unit}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                    Box(
                        modifier = Modifier.size(32.dp).clickable(onClick = onIncrement),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Increase qty", tint = BrandPrimaryBlue, modifier = Modifier.size(16.dp))
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (discAmt > 0.01) {
                        val dLabel = if (item.discountMode == "amount") "-₹${item.discountAmount.toInt()}" else "-${item.discountPercent.toInt()}%"
                        TagPill(dLabel, BentoEmeraldTint, BentoEmeraldInk)
                    }
                    Icon(Icons.Default.Edit, contentDescription = "Edit item", tint = TextMuted, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VoiceWarningCard(
    warning: ApiVoiceWarning,
    onPickParty: (com.digitalchopda.shared.network.ApiVoiceWarningCandidate) -> Unit,
    onPickProduct: (com.digitalchopda.shared.network.ApiVoiceWarningCandidate) -> Unit,
    onPickPriceBasis: (treatAsLineTotal: Boolean) -> Unit,
    onApplyLastPrice: () -> Unit,
    onEditRate: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = BentoAmberTint,
        border = BorderStroke(1.dp, BentoAmberInk.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Default.WarningAmber, contentDescription = null, tint = BentoAmberInk, modifier = Modifier.size(16.dp))
                Text(warning.message, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = BentoAmberInk)
            }
            when (warning.code) {
                "AMBIGUOUS_PARTY" -> {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        warning.candidates.forEach { c ->
                            ActionChip(c.name) { onPickParty(c) }
                        }
                    }
                }
                "AMBIGUOUS_PRODUCT" -> {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        warning.candidates.forEach { c ->
                            ActionChip("${c.name} (₹${c.defaultPrice?.toInt() ?: 0})") { onPickProduct(c) }
                        }
                    }
                }
                "AMBIGUOUS_PRICE_BASIS" -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ActionChip("Per ${warning.unit ?: "unit"}") { onPickPriceBasis(false) }
                        ActionChip("Total for ${warning.qty ?: 1}") { onPickPriceBasis(true) }
                    }
                }
                "PRICE_DRIFT" -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        warning.partyLastPrice?.let { lp ->
                            ActionChip("Use Last ${CurrencyFormatter.format(lp)}") { onApplyLastPrice() }
                        }
                        ActionChip("Keep Spoken") { onEditRate() }
                    }
                }
                "RATE_REQUIRED" -> {
                    ActionChip("Enter Rate") { onEditRate() }
                }
            }
        }
    }
}

@Composable
private fun ActionChip(text: String, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = ChopdaSurface,
        border = BorderStroke(1.dp, BrandPrimaryBlue.copy(alpha = 0.35f)),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = text,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = BrandPrimaryBlueInk,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun TagPill(text: String, bg: Color, ink: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(text, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = ink)
    }
}

@Composable
private fun BreakdownRow(label: String, value: String, valueColor: Color = TextPrimary) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 12.sp, color = TextMuted)
        Text(value, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = valueColor)
    }
}
