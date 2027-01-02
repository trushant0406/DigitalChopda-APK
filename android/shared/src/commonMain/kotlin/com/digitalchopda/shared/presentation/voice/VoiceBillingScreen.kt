package com.digitalchopda.shared.presentation.voice

import com.digitalchopda.shared.domain.model.InvoiceStatus

import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import com.digitalchopda.shared.core.designsystem.AiQuotaUnavailableDialog
import com.digitalchopda.shared.core.designsystem.ChopdaModalDialog
import com.digitalchopda.shared.core.designsystem.ChopdaPrimaryButton
import com.digitalchopda.shared.core.designsystem.RubyUdharBg
import com.digitalchopda.shared.core.designsystem.RubyUdharBorder
import com.digitalchopda.shared.core.designsystem.RubyUdharInk
import com.digitalchopda.shared.core.designsystem.WarningAmberBg
import com.digitalchopda.shared.core.designsystem.WarningAmberBorder
import com.digitalchopda.shared.core.designsystem.WarningAmberInk
import com.digitalchopda.shared.resources.Res
import com.digitalchopda.shared.resources.illus_alert_permission
import com.digitalchopda.shared.resources.illus_voice_hero
import org.jetbrains.compose.resources.painterResource

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PauseCircleOutline
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warehouse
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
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
import com.digitalchopda.shared.core.designsystem.BrandAccentSoft
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueBorder
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk
import com.digitalchopda.shared.core.designsystem.ChopdaBorder
import com.digitalchopda.shared.core.designsystem.ChopdaCanvas
import com.digitalchopda.shared.core.designsystem.ChopdaCircleBackButton
import com.digitalchopda.shared.core.designsystem.ChopdaLayoutTokens
import com.digitalchopda.shared.core.designsystem.AiQuotaUnavailableDialog
import com.digitalchopda.shared.core.designsystem.ChopdaModalDialog
import com.digitalchopda.shared.core.designsystem.ChopdaModalSecondaryButton
import com.digitalchopda.shared.core.designsystem.ChopdaPillBadge
import com.digitalchopda.shared.core.designsystem.ChopdaSurface
import com.digitalchopda.shared.core.designsystem.ChopdaSurfaceVariant
import com.digitalchopda.shared.core.designsystem.DangerRed
import com.digitalchopda.shared.core.designsystem.EmeraldJamaBg
import com.digitalchopda.shared.core.designsystem.EmeraldJamaInk
import com.digitalchopda.shared.core.designsystem.FONT_FEATURE_TABULAR_NUMBERS
import com.digitalchopda.shared.core.designsystem.HeroRoyalEnd
import com.digitalchopda.shared.core.designsystem.HeroRoyalMid
import com.digitalchopda.shared.core.designsystem.HeroRoyalStart
import com.digitalchopda.shared.core.designsystem.IconBlueBg
import com.digitalchopda.shared.core.designsystem.IconBlueInk
import com.digitalchopda.shared.core.designsystem.IconTealBg
import com.digitalchopda.shared.core.designsystem.IconTealInk
import com.digitalchopda.shared.core.designsystem.RubyUdhar
import com.digitalchopda.shared.core.designsystem.StickyFooterBorder
import com.digitalchopda.shared.core.designsystem.StickyFooterTint
import com.digitalchopda.shared.core.designsystem.SuccessGreen
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextPrimary
import com.digitalchopda.shared.core.designsystem.TextSubtle
import com.digitalchopda.shared.core.designsystem.bouncyClick
import com.digitalchopda.shared.core.designsystem.getAvatarColors
import com.digitalchopda.shared.data.local.entity.CustomerEntity
import com.digitalchopda.shared.domain.model.Company
import com.digitalchopda.shared.domain.model.Product
import com.digitalchopda.shared.network.ApiVoiceDraftItem
import com.digitalchopda.shared.network.ApiVoiceShortcutIntent
import com.digitalchopda.shared.network.ApiVoiceWarning
import com.digitalchopda.shared.network.ApiVoiceWarningCandidate
import com.digitalchopda.shared.presentation.billing.BarcodeScannerDialog
import com.digitalchopda.shared.presentation.billing.InvoiceNumberingModal
import com.digitalchopda.shared.rememberAudioPermissionRequester
import com.digitalchopda.shared.util.CurrencyFormatter
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.firstOrNull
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
    onOpenScanSlip: () -> Unit = {},
    viewModel: VoiceBillingViewModel = viewModel { VoiceBillingViewModel(container) }
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val listState = rememberLazyListState()
    var lastHapticMutationToken by remember { mutableStateOf(0L) }
    LaunchedEffect(state.lastAiMutationToken) {
        if (state.lastAiMutationToken > lastHapticMutationToken) {
            lastHapticMutationToken = state.lastAiMutationToken
            try {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            } catch (_: Exception) {}
            val firstMutated = state.lastAiMutatedLineIndices.minOrNull()
            if (firstMutated != null && firstMutated in state.draft.items.indices) {
                val offset = (if (state.isOffline) 1 else 0) +
                    (if (!state.error.isNullOrBlank()) 1 else 0) +
                    (if (state.lastTranscript.isNotBlank() || state.lastDiffSummary.isNotEmpty()) 1 else 0) +
                    state.warnings.count { it.code != "CONFIRM_CLEAR_ITEMS" }
                runCatching { listState.animateScrollToItem(offset + firstMutated) }
            }
        }
    }

    val activeCompanyFlow by remember { container.companyRepository.getActiveCompanyFlow() }
        .collectAsStateWithLifecycle(initialValue = container.companyRepository.cachedActiveCompany)
    val activeCompany = activeCompanyFlow ?: remember {
        Company(id = 1L, firmName = "My Business", ownerName = "Owner", isActive = true)
    }

    LaunchedEffect(activeCompany.id) {
        if (activeCompany.id > 0L) {
            viewModel.refreshNextInvoiceNumber(activeCompany.id)
        }
    }

    val godowns by remember(activeCompany.id) {
        container.productRepository.observeGodowns(activeCompany.id)
    }.collectAsStateWithLifecycle(initialValue = emptyList())
    val selectedGodown = remember(godowns, state.selectedGodownId) {
        godowns.firstOrNull { it.id == state.selectedGodownId }
            ?: godowns.firstOrNull { it.isDefault }
            ?: godowns.firstOrNull()
    }

    val existingCustomers by remember(activeCompany.id) {
        container.customerRepository.getCustomersForCompany(activeCompany.id)
    }.collectAsStateWithLifecycle(initialValue = emptyList())

    // Modal & sheet states
    var editingItemIndex by remember { mutableStateOf<Int?>(null) }
    var showParkedSheet by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showNumberingModal by remember { mutableStateOf(false) }
    var showCustomerSheet by remember { mutableStateOf(false) }
    var showGodownSheet by remember { mutableStateOf(false) }
    var showAiQuotaDialog by remember { mutableStateOf(false) }
    var showBarcodeScanner by remember { mutableStateOf(false) }

    // Top item search bar state
    var itemSearchQuery by remember { mutableStateOf("") }
    var searchedProducts by remember { mutableStateOf<List<Product>>(emptyList()) }
    LaunchedEffect(itemSearchQuery, activeCompany.id) {
        val q = itemSearchQuery.trim()
        if (q.isBlank() || activeCompany.id <= 0L) {
            searchedProducts = emptyList()
        } else {
            delay(180L)
            searchedProducts = runCatching {
                container.productRepository.searchProducts(activeCompany.id, q).firstOrNull().orEmpty().take(25)
            }.getOrDefault(emptyList())
        }
    }

    var showMicPermissionDialog by remember { mutableStateOf(false) }
    val requestMicPermission = rememberAudioPermissionRequester { granted ->
        if (granted) {
            showMicPermissionDialog = false
            viewModel.startRecording()
        } else {
            showMicPermissionDialog = true
        }
    }
    if (showMicPermissionDialog) {
        ChopdaModalDialog(
            onDismissRequest = { showMicPermissionDialog = false },
            title = "Microphone Permission Needed",
            subtitle = "Required for hands-free Voice Billing AI",
            widthFraction = 0.90f,
            scrollable = false
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(Res.drawable.illus_alert_permission),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(80.dp)
                )
                Text(
                    text = "Allow microphone access in Android Settings to dictate bills in English, Hindi, Gujarati, or Marathi.",
                    color = TextMuted,
                    fontSize = 13.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    lineHeight = 18.sp
                )
                ChopdaPrimaryButton(
                    text = "Got It",
                    onClick = { showMicPermissionDialog = false }
                )
            }
        }
    }

    val invoicePillLabel = remember(state.displayInvoiceNumber, activeCompany.invoicePrefix, activeCompany.invoiceNextNumber, activeCompany.invoicePadding) {
        state.displayInvoiceNumber.ifBlank {
            val cleanPrefix = activeCompany.invoicePrefix.ifBlank { "INV-" }
            val safeNext = activeCompany.invoiceNextNumber.coerceAtLeast(1L)
            if (activeCompany.invoicePadding > 0) {
                "$cleanPrefix${safeNext.toString().padStart(activeCompany.invoicePadding.coerceIn(1, 8), '0')}"
            } else {
                "$cleanPrefix$safeNext"
            }
        }
    }
    val branchLabel = selectedGodown?.name?.takeIf { it.isNotBlank() && activeCompany.multiGodownEnabled }
        ?: activeCompany.firmName.ifBlank { "Main Branch" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ChopdaCanvas)
    ) {
        // 1. Clean Top Bar (Back + Title + AI FAST + Branch/Godown Pill + Parked/Settings)
        Surface(
            color = ChopdaSurface,
            shadowElevation = 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = ChopdaLayoutTokens.ScreenPadding, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ChopdaCircleBackButton(
                        size = 36.dp,
                        onClick = {
                            if (state.phase == VoiceRecordingPhase.LISTENING) viewModel.cancelRecording()
                            onNavigateBack()
                        }
                    )

                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Voice Billing",
                            fontSize = 17.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Brush.horizontalGradient(listOf(HeroRoyalStart, HeroRoyalEnd)))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "AI",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }

                    // Branch / Godown selector pill
                    Surface(
                        shape = CircleShape,
                        color = BrandAccentSoft,
                        border = BorderStroke(1.dp, BrandPrimaryBlueBorder),
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { showGodownSheet = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = branchLabel,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = BrandPrimaryBlueInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.width(80.dp)
                            )
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = "Branch",
                                tint = BrandPrimaryBlueInk,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    // Parked drafts pill
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (state.parkedBills.isNotEmpty()) BentoAmberTint else ChopdaSurfaceVariant)
                            .border(1.dp, ChopdaBorder, RoundedCornerShape(10.dp))
                            .bouncyClick { showParkedSheet = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PauseCircleOutline,
                            contentDescription = "Parked bills (${state.parkedBills.size})",
                            tint = if (state.parkedBills.isNotEmpty()) BentoAmberInk else TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(ChopdaSurfaceVariant)
                            .clickable { showSettingsSheet = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Voice settings",
                            tint = TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // 2. Unified Search / Scan-Slip / Barcode Bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = ChopdaLayoutTokens.ScreenPadding)
                        .padding(bottom = 10.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = ChopdaSurface,
                        border = BorderStroke(1.dp, BrandPrimaryBlueBorder)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Spacer(modifier = Modifier.width(12.dp))
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = TextSubtle,
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (itemSearchQuery.isEmpty()) {
                                    Text(
                                        text = "Search item, barcode or SKU...",
                                        fontSize = 13.5.sp,
                                        color = TextSubtle,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                BasicTextField(
                                    value = itemSearchQuery,
                                    onValueChange = { itemSearchQuery = it },
                                    singleLine = true,
                                    textStyle = TextStyle(
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = TextPrimary
                                    ),
                                    cursorBrush = SolidColor(BrandPrimaryBlue),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            if (itemSearchQuery.isNotEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .clickable { itemSearchQuery = "" },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear", tint = TextSubtle, modifier = Modifier.size(16.dp))
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(22.dp)
                                    .background(ChopdaBorder)
                            )
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clickable { onOpenScanSlip() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DocumentScanner,
                                    contentDescription = "Scan slip",
                                    tint = BrandPrimaryBlue,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clickable { showBarcodeScanner = true },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.QrCodeScanner,
                                    contentDescription = "Scan barcode",
                                    tint = BrandPrimaryBlue,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                // Inline search dropdown results (only when user types)
                AnimatedVisibility(visible = searchedProducts.isNotEmpty()) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = ChopdaLayoutTokens.ScreenPadding)
                            .padding(bottom = 10.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = ChopdaSurface,
                        border = BorderStroke(1.dp, ChopdaBorder),
                        shadowElevation = 2.dp
                    ) {
                        Column(modifier = Modifier.heightIn(max = 220.dp)) {
                            searchedProducts.forEachIndexed { idx, prod ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            viewModel.addCatalogProduct(prod)
                                            itemSearchQuery = ""
                                            searchedProducts = emptyList()
                                        }
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = prod.name,
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "GST ${prod.gstRate.toInt()}% • ${prod.unit}",
                                            fontSize = 11.sp,
                                            color = TextSubtle,
                                            style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                                        )
                                    }
                                    Text(
                                        text = CurrencyFormatter.format(prod.defaultPrice),
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = BrandPrimaryBlueInk,
                                        style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                                    )
                                }
                                if (idx < searchedProducts.lastIndex) {
                                    HorizontalDivider(color = ChopdaBorder, thickness = 0.7.dp)
                                }
                            }
                        }
                    }
                }

                // 3. Compact 2-Pill Context Row: Invoice Number | Customer Details
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = ChopdaLayoutTokens.ScreenPadding)
                        .padding(bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Invoice Number Pill -> Opens InvoiceNumberingModal
                    Surface(
                        modifier = Modifier
                            .weight(0.44f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { showNumberingModal = true },
                        shape = RoundedCornerShape(14.dp),
                        color = BrandAccentSoft,
                        border = BorderStroke(1.dp, BrandPrimaryBlueBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (state.isManualInvoiceNumber) "Invoice No • Manual" else "Invoice Number",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                color = ChopdaSurface,
                                border = BorderStroke(1.dp, ChopdaBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = invoicePillLabel,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = BrandPrimaryBlueInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS),
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowDown,
                                        contentDescription = "Edit invoice numbering",
                                        tint = BrandPrimaryBlueInk,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Customer Details Pill -> Opens Customer Picker Sheet
                    Surface(
                        modifier = Modifier
                            .weight(0.56f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { showCustomerSheet = true },
                        shape = RoundedCornerShape(14.dp),
                        color = BrandAccentSoft,
                        border = BorderStroke(1.dp, BrandPrimaryBlueBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = BrandPrimaryBlueInk,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "Customer Details",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextMuted,
                                    maxLines = 1
                                )
                            }
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                color = ChopdaSurface,
                                border = BorderStroke(1.dp, ChopdaBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = state.draft.customerName.ifBlank { "Walk-in Customer" },
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        imageVector = Icons.Default.Tune,
                                        contentDescription = "Change customer",
                                        tint = BrandPrimaryBlueInk,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Subtle meta strip shown only when draft has items or history so empty canvas stays spacious
                AnimatedVisibility(
                    visible = state.draft.items.isNotEmpty() || state.undoStack.isNotEmpty() || state.redoStack.isNotEmpty()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = ChopdaLayoutTokens.ScreenPadding)
                            .padding(bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = ChopdaSurfaceVariant,
                                border = BorderStroke(1.dp, ChopdaBorder),
                                modifier = Modifier.clickable { viewModel.toggleTaxMode() }
                            ) {
                                Text(
                                    text = if (state.draft.taxMode == "igst") "IGST" else "CGST+SGST",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }

                            val payLabel = when {
                                state.draft.paymentStatus == "paid" && state.draft.paymentMethod == "upi" -> "Paid · UPI"
                                state.draft.paymentStatus == "paid" -> "Paid · Cash"
                                state.draft.paymentStatus == "partially_paid" -> "Partial"
                                else -> "Udhaar"
                            }
                            Surface(
                                shape = CircleShape,
                                color = if (state.draft.paymentStatus == "paid") BentoEmeraldTint else BentoAmberTint,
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
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (state.draft.paymentStatus == "paid") BentoEmeraldInk else BentoAmberInk,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = { viewModel.undo() },
                            enabled = state.undoStack.isNotEmpty(),
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.Undo,
                                contentDescription = "Undo",
                                tint = if (state.undoStack.isNotEmpty()) BrandPrimaryBlue else TextMuted.copy(alpha = 0.35f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = { viewModel.redo() },
                            enabled = state.redoStack.isNotEmpty(),
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.Redo,
                                contentDescription = "Redo",
                                tint = if (state.redoStack.isNotEmpty()) BrandPrimaryBlue else TextMuted.copy(alpha = 0.35f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                HorizontalDivider(color = ChopdaBorder, thickness = 0.8.dp)
            }
        }

        // 4. Ultra-Spacious Live-Item Canvas (Box wrapper prevents toast pill from jumping list layout)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                horizontal = ChopdaLayoutTokens.ScreenPadding,
                vertical = 12.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (state.isOffline) {
                item(key = "offline_notice") {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = BentoAmberTint,
                        border = BorderStroke(1.dp, BentoAmberInk.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Offline mode — voice notes queue automatically or search local items above.",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = BentoAmberInk,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                        )
                    }
                }
            }

            if (!state.error.isNullOrBlank()) {
                item(key = "error_banner") {
                    val isQuota = state.isOutOfCredits || state.isDailyAiLimitHit
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isQuota) WarningAmberBg else BentoRoseTint,
                        border = BorderStroke(
                            1.dp,
                            if (isQuota) WarningAmberBorder else DangerRed.copy(alpha = 0.3f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (isQuota) Modifier.clickable { showAiQuotaDialog = true }
                                else Modifier
                            )
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (isQuota) Icons.Default.AutoAwesome else Icons.Default.WarningAmber,
                                contentDescription = null,
                                tint = if (isQuota) WarningAmberInk else BentoRoseInk,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = state.error.orEmpty(),
                                fontSize = 12.5.sp,
                                color = if (isQuota) WarningAmberInk else BentoRoseInk,
                                fontWeight = if (isQuota) FontWeight.Medium else FontWeight.Normal,
                                modifier = Modifier.weight(1f)
                            )
                            if (isQuota) {
                                Surface(
                                    shape = CircleShape,
                                    color = WarningAmberInk.copy(alpha = 0.12f),
                                    border = BorderStroke(0.8.dp, WarningAmberInk.copy(alpha = 0.3f))
                                ) {
                                    Text(
                                        text = "Details",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = WarningAmberInk,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            IconButton(onClick = { viewModel.clearError() }, modifier = Modifier.size(24.dp)) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Dismiss",
                                    tint = if (isQuota) WarningAmberInk else BentoRoseInk,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (state.lastTranscript.isNotBlank() || state.lastDiffSummary.isNotEmpty()) {
                item(key = "diff_strip") {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ChopdaSurface,
                        border = BorderStroke(1.dp, BrandPrimaryBlueBorder),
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
                                        ChopdaPillBadge(
                                            text = d,
                                            containerColor = BrandAccentSoft,
                                            contentColor = BrandPrimaryBlueInk
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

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
                                    if (state.isOffline) "Will parse once online" else "Ready to parse now",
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
                                Text(title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BrandPrimaryBlueInk)
                                Text(subtitle, fontSize = 11.5.sp, color = TextMuted)
                            }
                            Surface(
                                shape = CircleShape,
                                color = BrandPrimaryBlue,
                                modifier = Modifier.clickable {
                                    VoiceShortcutHandoff.put(shortcut)
                                    viewModel.dismissShortcutIntent()
                                    onOpenShortcut(shortcut)
                                }
                            ) {
                                Text(cta, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                            }
                        }
                    }
                }
            }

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

            if (state.draft.items.isEmpty()) {
                item(key = "empty_canvas") {
                    VoiceAiryEmptyState(
                        phase = state.phase,
                        amplitudeFlow = viewModel.amplitudeFlow,
                        modifier = Modifier
                            .fillParentMaxWidth()
                            .fillParentMaxHeight(0.92f)
                    )
                }
            } else {
                itemsIndexed(
                    items = state.draft.items,
                    key = { idx, item ->
                        val base = item.productId?.takeIf { it > 0L }?.let { "p_$it" }
                            ?: "n_${item.productName.trim().lowercase()}"
                        // Keep key stable by identity, falling back to index only for duplicate custom rows
                        val isDup = state.draft.items.count {
                            (it.productId?.takeIf { id -> id > 0L }?.let { id -> "p_$id" }
                                ?: "n_${it.productName.trim().lowercase()}") == base
                        } > 1
                        if (isDup) "${base}_$idx" else base
                    }
                ) { idx, item ->
                    val isAiHighlighted = idx in state.lastAiMutatedLineIndices
                    val badgeLabel = if (isAiHighlighted) (state.lastAiLineBadges[idx] ?: state.lastAiMutationBadge) else null
                    VoiceDraftLineItemCard(
                        index = idx + 1,
                        item = item,
                        isAiHighlighted = isAiHighlighted,
                        aiBadgeText = badgeLabel,
                        modifier = Modifier.animateItem(),
                        onIncrement = { viewModel.adjustItemQty(idx, 1.0) },
                        onDecrement = { viewModel.adjustItemQty(idx, -1.0) },
                        onEdit = { editingItemIndex = idx }
                    )
                }
            }
        }

        // Live floating toast pill overlaid at bottom of canvas (zero layout jump!)
        androidx.compose.animation.AnimatedVisibility(
            visible = !state.voiceToastPill.isNullOrBlank(),
            enter = slideInVertically { it / 2 } + fadeIn(),
            exit = slideOutVertically { it / 2 } + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = Color(0xFF0F172A),
                border = BorderStroke(1.dp, Color(0xFF1E293B)),
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF34D399))
                    )
                    Text(
                        text = state.voiceToastPill.orEmpty(),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Subtle follow-up hint chip overlaid while listening on an existing bill
        androidx.compose.animation.AnimatedVisibility(
            visible = state.phase == VoiceRecordingPhase.LISTENING && state.draft.items.isNotEmpty(),
            enter = slideInVertically { it / 2 } + fadeIn(),
            exit = slideOutVertically { it / 2 } + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = if (!state.voiceToastPill.isNullOrBlank()) 52.dp else 10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = BrandAccentSoft,
                border = BorderStroke(1.dp, BrandPrimaryBlueBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = BrandPrimaryBlue,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "Speak more items, change qty, discount or remove",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BrandPrimaryBlueInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        }

        // 5. Bottom Mic Dock (Slim Command Input + Language Chips + Large Centered Royal Blue START Orb)
        Surface(
            color = ChopdaSurface,
            shadowElevation = 0.dp,
            border = BorderStroke(1.dp, StickyFooterBorder),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars))
                    .padding(horizontal = ChopdaLayoutTokens.ScreenPadding, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val hasItems = state.draft.items.isNotEmpty()
                val canApplyAppend = state.isAppendMode && (hasItems || state.hasMutatedInAppendMode || state.undoStack.isNotEmpty())
                val triggerMicStart: () -> Unit = {
                    try {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    } catch (_: Exception) {}
                    if (container.voiceRecorderDriver.hasPermission()) {
                        viewModel.startRecording()
                    } else {
                        requestMicPermission()
                    }
                }
                val triggerMicStop: () -> Unit = {
                    try {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    } catch (_: Exception) {}
                    viewModel.stopAndProcessRecording()
                }
                val triggerPrimaryCta: () -> Unit = {
                    if (state.isAppendMode) {
                        VoiceAppendResultHandoff.put(viewModel.recomputeDraftFinancials(state.draft))
                        onNavigateBack()
                    } else {
                        viewModel.saveInvoice(activeCompany)
                    }
                }

                // Expandable Totals Breakdown (shown only when items exist & user expands)
                if (hasItems) {
                    val fin = state.draft.financials
                    AnimatedVisibility(
                        visible = state.showTotalsBreakdown,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = StickyFooterTint,
                            modifier = Modifier.fillMaxWidth()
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
                }

                // Slim type-or-speak command input (visible in IDLE so active voice dock stays ultra-clean)
                AnimatedVisibility(
                    visible = state.phase == VoiceRecordingPhase.IDLE,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(ChopdaSurfaceVariant)
                                .border(1.dp, ChopdaBorder, RoundedCornerShape(12.dp))
                                .padding(start = 12.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                if (state.commandText.isEmpty()) {
                                    Text(
                                        if (hasItems) "Or type: \"add 2 soap\", \"10% off\", \"remove rice\""
                                        else "Or type: \"2 kg sugar 45, 10% off\"",
                                        fontSize = 12.sp,
                                        color = TextSubtle,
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
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(if (state.commandText.isNotBlank()) BrandPrimaryBlue else Color.Transparent)
                                    .clickable(enabled = state.commandText.isNotBlank()) {
                                        viewModel.submitTextCommand()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "Send command",
                                    tint = if (state.commandText.isNotBlank()) Color.White else TextSubtle,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        // Compact single-row language chips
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
                                        .clip(CircleShape)
                                        .background(if (selected) BrandPrimaryBlue else ChopdaSurfaceVariant)
                                        .clickable { viewModel.setLanguage(opt.code) }
                                        .padding(horizontal = 11.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = opt.label,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (selected) Color.White else TextMuted
                                    )
                                }
                            }
                        }
                    }
                }

                // SpeakBill-Inspired Adaptive Voice Dock:
                // • 1st use (no items): large centered orb with concentric ripple rings -> Processing bars icon
                // • 2nd use (items on screen): compact left mic beside Total & Save -> morphs inline to Listening capsule!
                AnimatedContent(
                    targetState = Triple(hasItems, state.phase, canApplyAppend),
                    transitionSpec = {
                        (fadeIn(tween(220)) + scaleIn(initialScale = 0.94f, animationSpec = tween(220))) togetherWith
                            (fadeOut(tween(170)) + scaleOut(targetScale = 0.96f, animationSpec = tween(170))) using
                            SizeTransform(clip = false)
                    },
                    label = "VoiceOrbPhase"
                ) { (itemsPresent, phase, allowApply) ->
                    if (itemsPresent || (allowApply && phase == VoiceRecordingPhase.IDLE)) {
                        val fin = state.draft.financials
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 58.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            when (phase) {
                                VoiceRecordingPhase.IDLE -> {
                                    // Compact bottom-LEFT breathing mic orb (SpeakBill 2nd-use signature!)
                                    Box(
                                        modifier = Modifier.size(54.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        val pulse = rememberInfiniteTransition(label = "compactMicPulse")
                                        val ringScale by pulse.animateFloat(
                                            initialValue = 1f,
                                            targetValue = 1.24f,
                                            animationSpec = infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing), RepeatMode.Restart),
                                            label = "cRingScale"
                                        )
                                        val ringAlpha by pulse.animateFloat(
                                            initialValue = 0.25f,
                                            targetValue = 0f,
                                            animationSpec = infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing), RepeatMode.Restart),
                                            label = "cRingAlpha"
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .graphicsLayer {
                                                    scaleX = ringScale
                                                    scaleY = ringScale
                                                    alpha = ringAlpha
                                                }
                                                .clip(CircleShape)
                                                .background(BrandPrimaryBlue)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .shadow(4.dp, CircleShape, ambientColor = BrandPrimaryBlue.copy(alpha = 0.35f))
                                                .clip(CircleShape)
                                                .background(Brush.linearGradient(listOf(HeroRoyalStart, HeroRoyalEnd)))
                                                .bouncyClick(onClick = triggerMicStart),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Mic,
                                                contentDescription = "Speak to add or edit items",
                                                tint = Color.White,
                                                modifier = Modifier.size(23.dp)
                                            )
                                        }
                                    }

                                    // Vertical divider + expandable Total readout
                                    Box(
                                        modifier = Modifier
                                            .width(1.dp)
                                            .height(34.dp)
                                            .background(ChopdaBorder)
                                    )
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { viewModel.toggleTotalsBreakdown() }
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Text(
                                                text = if (state.draft.items.isEmpty()) "0 ITEMS" else "${state.draft.items.size} ITEM${if (state.draft.items.size == 1) "" else "S"}",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 0.4.sp,
                                                color = TextMuted
                                            )
                                            Icon(
                                                if (state.showTotalsBreakdown) Icons.Default.ExpandMore else Icons.Default.ExpandLess,
                                                contentDescription = "Toggle breakdown",
                                                tint = TextMuted,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                        AnimatedContent(
                                            targetState = fin.grandTotal,
                                            transitionSpec = {
                                                val up = targetState >= initialState
                                                (slideInVertically { h -> if (up) h / 2 else -h / 2 } + fadeIn(tween(220))) togetherWith
                                                    (slideOutVertically { h -> if (up) -h / 2 else h / 2 } + fadeOut(tween(180))) using
                                                    SizeTransform(clip = false)
                                            },
                                            label = "VoiceTotalRoll"
                                        ) { totalVal ->
                                            Text(
                                                text = CurrencyFormatter.format(totalVal),
                                                fontSize = 17.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = BrandPrimaryBlueInk,
                                                maxLines = 1,
                                                style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                                            )
                                        }
                                    }
                                }

                                VoiceRecordingPhase.LISTENING -> {
                                    // SpeakBill 2nd-use inline listening capsule (all bill items remain visible above!)
                                    Surface(
                                        shape = CircleShape,
                                        color = BrandAccentSoft,
                                        border = BorderStroke(1.dp, BrandPrimaryBlueBorder),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(52.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(start = 6.dp, end = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier.size(42.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                val pulse = rememberInfiniteTransition(label = "inlineStopPulse")
                                                val rScale by pulse.animateFloat(
                                                    initialValue = 1f,
                                                    targetValue = 1.32f,
                                                    animationSpec = infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Restart),
                                                    label = "iStopScale"
                                                )
                                                val rAlpha by pulse.animateFloat(
                                                    initialValue = 0.35f,
                                                    targetValue = 0f,
                                                    animationSpec = infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Restart),
                                                    label = "iStopAlpha"
                                                )
                                                Box(
                                                    modifier = Modifier
                                                        .size(38.dp)
                                                        .graphicsLayer {
                                                            scaleX = rScale
                                                            scaleY = rScale
                                                            alpha = rAlpha
                                                        }
                                                        .clip(CircleShape)
                                                        .background(BrandPrimaryBlue)
                                                )
                                                Box(
                                                    modifier = Modifier
                                                        .size(38.dp)
                                                        .clip(CircleShape)
                                                        .background(BrandPrimaryBlue)
                                                        .bouncyClick(onClick = triggerMicStop),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(13.dp)
                                                            .clip(RoundedCornerShape(3.dp))
                                                            .background(Color.White)
                                                    )
                                                }
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "Listening",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = BrandPrimaryBlueInk,
                                                    maxLines = 1
                                                )
                                                RecordingTimerText(
                                                    elapsedSecFlow = viewModel.elapsedSecFlow,
                                                    color = TextMuted,
                                                    fontSize = 10.sp
                                                )
                                            }
                                            LiveWaveformVisualizer(
                                                amplitudeFlow = viewModel.amplitudeFlow,
                                                barCount = 5,
                                                barWidthDp = 3.dp,
                                                gapDp = 2.5.dp,
                                                widthDp = 26.dp,
                                                heightDp = 22.dp,
                                                minBarFrac = 0.34f
                                            )
                                            Text(
                                                text = "Cancel",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = BentoRoseInk,
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .clickable { viewModel.cancelRecording() }
                                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }

                                VoiceRecordingPhase.PROCESSING -> {
                                    // SpeakBill 2nd-use inline processing capsule (5 oscillating white bars inside circle!)
                                    Surface(
                                        shape = CircleShape,
                                        color = BrandAccentSoft,
                                        border = BorderStroke(1.dp, BrandPrimaryBlueBorder),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(52.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(start = 7.dp, end = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .clip(CircleShape)
                                                    .background(BrandPrimaryBlue),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                ProcessingBarsIcon(color = Color.White, widthDp = 20.dp, heightDp = 14.dp)
                                            }
                                            Text(
                                                text = state.aiStatusStep ?: "Updating your bill…",
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = BrandPrimaryBlueInk,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }

                            // Primary Save / Apply CTA stays anchored right (dimmed during listening/processing)
                            Button(
                                onClick = triggerPrimaryCta,
                                enabled = phase == VoiceRecordingPhase.IDLE && !state.isSaving,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (state.isAppendMode) BrandPrimaryBlue else SuccessGreen,
                                    disabledContainerColor = (if (state.isAppendMode) BrandPrimaryBlue else SuccessGreen).copy(alpha = 0.45f),
                                    disabledContentColor = Color.White.copy(alpha = 0.85f)
                                ),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                if (state.isSaving) {
                                    CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                                } else {
                                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = if (state.isAppendMode) "Apply" else "Save",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp
                                    )
                                }
                            }
                        }
                    } else {
                        // 1st-use Empty Bill Flow (SpeakBill signature centered orb + concentric rings + processing bars!)
                        when (phase) {
                            VoiceRecordingPhase.IDLE -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                                        Surface(
                                            shape = CircleShape,
                                            color = ChopdaSurfaceVariant,
                                            border = BorderStroke(1.dp, ChopdaBorder),
                                            modifier = Modifier.bouncyClick { onNavigateBack() }
                                        ) {
                                            Text(
                                                text = "Manual",
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = TextPrimary,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                                            )
                                        }
                                    }

                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Box(
                                            modifier = Modifier.size(88.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            val pulse = rememberInfiniteTransition(label = "micIdlePulse")
                                            val haloScale by pulse.animateFloat(
                                                initialValue = 1f,
                                                targetValue = 1.24f,
                                                animationSpec = infiniteRepeatable(
                                                    animation = tween(1400, easing = FastOutSlowInEasing),
                                                    repeatMode = RepeatMode.Restart
                                                ),
                                                label = "idleHaloScale"
                                            )
                                            val haloAlpha by pulse.animateFloat(
                                                initialValue = 0.28f,
                                                targetValue = 0f,
                                                animationSpec = infiniteRepeatable(
                                                    animation = tween(1400, easing = FastOutSlowInEasing),
                                                    repeatMode = RepeatMode.Restart
                                                ),
                                                label = "idleHaloAlpha"
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .size(72.dp)
                                                    .graphicsLayer {
                                                        scaleX = haloScale
                                                        scaleY = haloScale
                                                        alpha = haloAlpha
                                                    }
                                                    .clip(CircleShape)
                                                    .background(BrandPrimaryBlue)
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .size(72.dp)
                                                    .shadow(6.dp, CircleShape, ambientColor = BrandPrimaryBlue.copy(alpha = 0.35f))
                                                    .clip(CircleShape)
                                                    .background(Brush.linearGradient(listOf(HeroRoyalStart, HeroRoyalEnd)))
                                                    .bouncyClick(onClick = triggerMicStart),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Mic,
                                                    contentDescription = "Start voice billing",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(30.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = "START",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 0.8.sp,
                                            color = BrandPrimaryBlueInk
                                        )
                                    }

                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }

                            VoiceRecordingPhase.LISTENING -> {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier.size(124.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        val pulse = rememberInfiniteTransition(label = "micLivePulse")
                                        val ring1Scale by pulse.animateFloat(
                                            initialValue = 1f,
                                            targetValue = 1.62f,
                                            animationSpec = infiniteRepeatable(
                                                animation = tween(1500, easing = FastOutSlowInEasing),
                                                repeatMode = RepeatMode.Restart
                                            ),
                                            label = "ring1Scale"
                                        )
                                        val ring1Alpha by pulse.animateFloat(
                                            initialValue = 0.36f,
                                            targetValue = 0f,
                                            animationSpec = infiniteRepeatable(
                                                animation = tween(1500, easing = FastOutSlowInEasing),
                                                repeatMode = RepeatMode.Restart
                                            ),
                                            label = "ring1Alpha"
                                        )
                                        val ring2Scale by pulse.animateFloat(
                                            initialValue = 1f,
                                            targetValue = 1.62f,
                                            animationSpec = infiniteRepeatable(
                                                animation = tween(1500, easing = FastOutSlowInEasing),
                                                repeatMode = RepeatMode.Restart,
                                                initialStartOffset = StartOffset(500)
                                            ),
                                            label = "ring2Scale"
                                        )
                                        val ring2Alpha by pulse.animateFloat(
                                            initialValue = 0.30f,
                                            targetValue = 0f,
                                            animationSpec = infiniteRepeatable(
                                                animation = tween(1500, easing = FastOutSlowInEasing),
                                                repeatMode = RepeatMode.Restart,
                                                initialStartOffset = StartOffset(500)
                                            ),
                                            label = "ring2Alpha"
                                        )
                                        val ring3Scale by pulse.animateFloat(
                                            initialValue = 1f,
                                            targetValue = 1.62f,
                                            animationSpec = infiniteRepeatable(
                                                animation = tween(1500, easing = FastOutSlowInEasing),
                                                repeatMode = RepeatMode.Restart,
                                                initialStartOffset = StartOffset(1000)
                                            ),
                                            label = "ring3Scale"
                                        )
                                        val ring3Alpha by pulse.animateFloat(
                                            initialValue = 0.24f,
                                            targetValue = 0f,
                                            animationSpec = infiniteRepeatable(
                                                animation = tween(1500, easing = FastOutSlowInEasing),
                                                repeatMode = RepeatMode.Restart,
                                                initialStartOffset = StartOffset(1000)
                                            ),
                                            label = "ring3Alpha"
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(72.dp)
                                                .graphicsLayer {
                                                    scaleX = ring1Scale
                                                    scaleY = ring1Scale
                                                    alpha = ring1Alpha
                                                }
                                                .clip(CircleShape)
                                                .background(BrandPrimaryBlue)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(72.dp)
                                                .graphicsLayer {
                                                    scaleX = ring2Scale
                                                    scaleY = ring2Scale
                                                    alpha = ring2Alpha
                                                }
                                                .clip(CircleShape)
                                                .background(BrandPrimaryBlue)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(72.dp)
                                                .graphicsLayer {
                                                    scaleX = ring3Scale
                                                    scaleY = ring3Scale
                                                    alpha = ring3Alpha
                                                }
                                                .clip(CircleShape)
                                                .background(BrandPrimaryBlue)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(72.dp)
                                                .shadow(6.dp, CircleShape, ambientColor = BrandPrimaryBlue.copy(alpha = 0.4f))
                                                .clip(CircleShape)
                                                .background(Brush.linearGradient(listOf(HeroRoyalStart, HeroRoyalEnd)))
                                                .bouncyClick(onClick = triggerMicStop),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(24.dp)
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(Color.Transparent)
                                                    .border(2.5.dp, Color.White, RoundedCornerShape(6.dp))
                                            )
                                        }
                                    }

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RecordingTimerText(
                                            elapsedSecFlow = viewModel.elapsedSecFlow,
                                            prefix = "Stop · ",
                                            color = BrandPrimaryBlueInk,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .clickable(onClick = triggerMicStop)
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                        Text(
                                            text = "Cancel",
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = TextMuted,
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .clickable { viewModel.cancelRecording() }
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }

                            VoiceRecordingPhase.PROCESSING -> {
                                // SpeakBill 1st-use processing: 5 animated white soundwave bars inside the orb!
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(72.dp)
                                            .shadow(6.dp, CircleShape, ambientColor = BrandPrimaryBlue.copy(alpha = 0.35f))
                                            .clip(CircleShape)
                                            .background(Brush.linearGradient(listOf(HeroRoyalStart, HeroRoyalEnd))),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        ProcessingBarsIcon(color = Color.White, widthDp = 34.dp, heightDp = 24.dp)
                                    }
                                    Text(
                                        text = (state.aiStatusStep ?: "PROCESSING YOUR BILL").uppercase(),
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.9.sp,
                                        color = BrandPrimaryBlueInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // MODALS & BOTTOM SHEETS
    // ════════════════════════════════════════════════════════════════════════

    if (showNumberingModal) {
        InvoiceNumberingModal(
            initialPrefix = activeCompany.invoicePrefix.ifBlank { "INV-" },
            initialNextNumber = activeCompany.invoiceNextNumber.coerceAtLeast(1L).toInt(),
            initialPadding = activeCompany.invoicePadding.coerceAtLeast(0),
            currentManualNumber = if (state.isManualInvoiceNumber) state.displayInvoiceNumber else "",
            initialIsManual = state.isManualInvoiceNumber,
            allowManualMode = true,
            documentLabel = "Voice Billing",
            onDismiss = { showNumberingModal = false },
            onSaveAuto = { prefix, nextNumber, padding ->
                viewModel.saveInvoiceNumberingSeries(activeCompany, prefix, nextNumber, padding) { res ->
                    showNumberingModal = false
                    if (res.isSuccess) {
                        container.feedbackDriver.showToast("Invoice numbering updated")
                    } else {
                        container.feedbackDriver.showToast(
                            res.exceptionOrNull()?.message ?: "Could not save invoice numbering",
                            isError = true
                        )
                    }
                }
            },
            onApplyManual = { manual ->
                viewModel.setManualInvoiceNumber(manual)
                showNumberingModal = false
                container.feedbackDriver.showToast("Using manual bill no: $manual")
            }
        )
    }

    if (showCustomerSheet) {
        VoiceCustomerPickerSheet(
            companyId = activeCompany.id,
            existingCustomers = existingCustomers,
            selectedName = state.draft.customerName,
            container = container,
            onDismiss = { showCustomerSheet = false },
            onSelectWalkIn = {
                viewModel.setCustomerSelection(null, "Walk-in Customer", "0000000000", isWalkIn = true)
                showCustomerSheet = false
            },
            onSelectCustomer = { cust ->
                viewModel.setCustomerSelection(
                    contactId = cust.serverContactId ?: cust.id.takeIf { it > 0L },
                    name = cust.name,
                    phone = cust.phone,
                    gstin = cust.gstin,
                    state = cust.state,
                    isWalkIn = false
                )
                showCustomerSheet = false
            }
        )
    }

    if (showAiQuotaDialog) {
        AiQuotaUnavailableDialog(
            isDailyLimit = state.isDailyAiLimitHit,
            onDismissRequest = { showAiQuotaDialog = false }
        )
    }

    if (showGodownSheet) {
        ChopdaModalDialog(
            onDismissRequest = { showGodownSheet = false },
            title = "Branch / Dispatch Godown",
            subtitle = activeCompany.firmName,
            icon = Icons.Default.Warehouse,
            iconTint = IconTealInk,
            isBottomSheet = true,
            buttons = {
                ChopdaModalSecondaryButton(
                    text = "Close",
                    onClick = { showGodownSheet = false },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        ) {
            if (!activeCompany.multiGodownEnabled || godowns.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ChopdaSurfaceVariant,
                    border = BorderStroke(1.dp, ChopdaBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(activeCompany.firmName.ifBlank { "Main Branch" }, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text("Active billing workspace. Enable Multi-Godown in Invoice Settings to pick warehouse stock.", fontSize = 12.sp, color = TextSubtle, lineHeight = 17.sp)
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.dp, ChopdaBorder, RoundedCornerShape(14.dp))
                ) {
                    godowns.forEachIndexed { idx, g ->
                        val isSelected = selectedGodown?.id == g.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (isSelected) BrandAccentSoft else ChopdaSurface)
                                .clickable {
                                    viewModel.setSelectedGodown(g.id)
                                    showGodownSheet = false
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(g.name, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                                if (!g.city.isNullOrBlank()) {
                                    Text(g.city, fontSize = 11.5.sp, color = TextSubtle)
                                }
                            }
                            if (isSelected) {
                                ChopdaPillBadge(
                                    text = "Active",
                                    containerColor = EmeraldJamaBg,
                                    contentColor = EmeraldJamaInk
                                )
                            }
                        }
                        if (idx < godowns.lastIndex) {
                            HorizontalDivider(color = ChopdaBorder, thickness = 0.7.dp)
                        }
                    }
                }
            }
        }
    }

    if (showBarcodeScanner) {
        BarcodeScannerDialog(
            onBarcodeScanned = { code ->
                showBarcodeScanner = false
                scope.launch {
                    val found = runCatching {
                        container.productRepository.searchProducts(activeCompany.id, code).firstOrNull().orEmpty()
                            .firstOrNull {
                                it.barcode.equals(code, ignoreCase = true) ||
                                    it.sku.equals(code, ignoreCase = true)
                            }
                            ?: container.productRepository.searchProducts(activeCompany.id, code).firstOrNull()?.firstOrNull()
                    }.getOrNull()
                    if (found != null) {
                        viewModel.addCatalogProduct(found)
                        container.feedbackDriver.showToast("Added ${found.name}")
                    } else {
                        container.feedbackDriver.showToast("No product matched \"$code\"", isError = true)
                    }
                }
            },
            onDismiss = { showBarcodeScanner = false }
        )
    }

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
        var isSendingVoiceWhatsApp by remember(saved.invoiceEntity.id) { mutableStateOf(false) }

        val resolveVoicePdf: suspend () -> String? = {
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                val cleanNum = com.digitalchopda.shared.core.document.PdfCacheUtils.sanitizeFilename(saved.invoice.invoiceNumber)
                val backendPdf = saved.invoiceEntity.serverOrderId?.takeIf { it > 0L }?.let { srvId ->
                    runCatching {
                        container.billingRepository.downloadBackendInvoicePdf(
                            backendOrderId = srvId,
                            filename = "Invoice_$cleanNum.pdf"
                        )
                    }.getOrNull()
                }
                backendPdf ?: container.pdfStorage.generateOfflineInvoicePdf(activeCompany, saved.invoice)
            }
        }

        val voiceStatusLabel = when (saved.invoice.status) {
            InvoiceStatus.PAID -> "PAID"
            InvoiceStatus.PARTIAL -> "PARTIAL"
            else -> "UNPAID"
        }

        com.digitalchopda.shared.presentation.billing.DocumentSavedSuccessSheet(
            title = "Invoice Created",
            documentNumber = saved.invoice.invoiceNumber,
            customerName = saved.invoice.customerName,
            grandTotal = saved.invoice.grandTotal,
            statusLabel = voiceStatusLabel,
            isSendingWhatsApp = isSendingVoiceWhatsApp,
            newEntryLabel = "New Voice",
            isVoiceFlow = true,
            onViewPdf = {
                viewModel.dismissSavedResult()
                scope.launch {
                    val path = resolveVoicePdf()
                    if (!path.isNullOrBlank()) {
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
                if (isSendingVoiceWhatsApp) return@DocumentSavedSuccessSheet
                isSendingVoiceWhatsApp = true
                scope.launch {
                    try {
                        val pdfPath = resolveVoicePdf()
                        com.digitalchopda.shared.presentation.billing.SmartWhatsAppDispatcher.dispatch(
                            container = container,
                            docType = "invoice",
                            localId = saved.invoiceEntity.id,
                            serverId = saved.invoiceEntity.serverOrderId,
                            docNumber = saved.invoice.invoiceNumber,
                            partyName = saved.invoice.customerName.ifBlank { "Walk-in Customer" },
                            partyPhone = saved.invoice.customerPhone,
                            amount = saved.invoice.grandTotal,
                            firmName = activeCompany.firmName,
                            companyId = activeCompany.id,
                            pdfFilePath = pdfPath
                        )
                    } finally {
                        isSendingVoiceWhatsApp = false
                    }
                }
            },
            onPrint = {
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
            onNewEntry = { viewModel.startFreshBill() },
            onDismiss = {
                viewModel.dismissSavedResult()
                onNavigateBack()
            }
        )
    }
}

@Composable
private fun VoiceCustomerPickerSheet(
    companyId: Long,
    existingCustomers: List<CustomerEntity>,
    selectedName: String,
    container: ChopdaAppContainer,
    onDismiss: () -> Unit,
    onSelectWalkIn: () -> Unit,
    onSelectCustomer: (CustomerEntity) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var remoteMatches by remember { mutableStateOf<List<CustomerEntity>>(emptyList()) }
    var isSearchingRemote by remember { mutableStateOf(false) }
    val pickerListState = rememberLazyListState()

    val localFiltered = remember(existingCustomers, query) {
        val q = query.trim()
        val list = if (q.isBlank()) {
            existingCustomers
        } else {
            existingCustomers.filter {
                it.name.contains(q, ignoreCase = true) ||
                    it.phone.contains(q) ||
                    it.gstin.contains(q, ignoreCase = true)
            }
        }
        list.distinctBy { it.serverContactId ?: "${it.name.lowercase()}|${it.phone}" }
    }

    // Only hit the network when local Room DB has no match for a 2+ char query
    LaunchedEffect(query, companyId, localFiltered.isEmpty()) {
        val q = query.trim()
        if (q.length < 2 || companyId <= 0L || localFiltered.isNotEmpty()) {
            remoteMatches = emptyList()
            isSearchingRemote = false
        } else {
            isSearchingRemote = true
            delay(250L)
            remoteMatches = runCatching {
                container.customerRepository.searchContactsRemote(companyId, q)
            }.getOrDefault(emptyList())
            isSearchingRemote = false
        }
    }

    LaunchedEffect(query) {
        if (pickerListState.firstVisibleItemIndex > 0 || pickerListState.firstVisibleItemScrollOffset > 0) {
            pickerListState.scrollToItem(0)
        }
    }

    val filtered = remember(localFiltered, remoteMatches) {
        if (remoteMatches.isEmpty()) localFiltered
        else (localFiltered + remoteMatches)
            .distinctBy { it.serverContactId ?: "${it.name.lowercase()}|${it.phone}" }
    }

    ChopdaModalDialog(
        onDismissRequest = onDismiss,
        title = "Select Customer",
        subtitle = "Pick a saved party or bill Walk-in",
        icon = Icons.Default.Person,
        iconTint = IconBlueInk,
        isBottomSheet = true,
        scrollable = false,
        buttons = {
            ChopdaModalSecondaryButton(
                text = "Close",
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            )
        }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(
                modifier = Modifier.fillMaxWidth().height(44.dp),
                shape = RoundedCornerShape(12.dp),
                color = ChopdaSurfaceVariant,
                border = BorderStroke(1.dp, ChopdaBorder)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Search, contentDescription = null, tint = TextSubtle, modifier = Modifier.size(18.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (query.isEmpty()) {
                            Text("Search name, phone or GSTIN...", fontSize = 13.sp, color = TextSubtle)
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            textStyle = TextStyle(fontSize = 13.5.sp, color = TextPrimary, fontWeight = FontWeight.Medium),
                            cursorBrush = SolidColor(BrandPrimaryBlue),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (query.isNotEmpty()) {
                        IconButton(
                            onClick = { query = "" },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Clear search",
                                tint = TextSubtle,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (selectedName.isBlank() || selectedName.equals("Walk-in Customer", true)) BrandAccentSoft else ChopdaSurface,
                border = BorderStroke(1.dp, if (selectedName.isBlank() || selectedName.equals("Walk-in Customer", true)) BrandPrimaryBlue else ChopdaBorder),
                modifier = Modifier.fillMaxWidth().clickable { onSelectWalkIn() }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier.size(34.dp).clip(CircleShape).background(IconBlueBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = IconBlueInk, modifier = Modifier.size(18.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Walk-in Customer", fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                        Text("Counter sale • 0000000000", fontSize = 11.5.sp, color = TextSubtle, style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS))
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (query.isBlank()) {
                        "${filtered.size} saved parties (offline ready)"
                    } else if (isSearchingRemote) {
                        "Searching server…"
                    } else {
                        "${filtered.size} match${if (filtered.size == 1) "" else "es"}"
                    },
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextSubtle,
                    style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                )
            }

            LazyColumn(
                state = pickerListState,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, ChopdaBorder, RoundedCornerShape(14.dp))
            ) {
                if (filtered.isEmpty() && !isSearchingRemote) {
                    item(key = "empty_customers") {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (query.isBlank()) "No saved parties yet" else "No party matches \"$query\"",
                                fontSize = 13.sp,
                                color = TextSubtle
                            )
                        }
                    }
                } else {
                    itemsIndexed(
                        items = filtered,
                        key = { _, c -> if (c.serverContactId != null && c.serverContactId > 0L) "s_${c.serverContactId}" else "l_${c.id}" }
                    ) { idx, cust ->
                        val isSelected = selectedName.isNotBlank() &&
                            !selectedName.equals("Walk-in Customer", true) &&
                            cust.name.equals(selectedName, ignoreCase = true)
                        val (bg, ink) = getAvatarColors(cust.name)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (isSelected) BrandAccentSoft else ChopdaSurface)
                                .clickable { onSelectCustomer(cust) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier.size(34.dp).clip(CircleShape).background(bg),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(cust.name.take(2).uppercase().ifBlank { "P" }, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = ink)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    cust.name,
                                    fontSize = 13.5.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                    color = if (isSelected) BrandPrimaryBlueInk else TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = listOfNotNull(cust.phone.takeIf { it.isNotBlank() }, cust.gstin.takeIf { it.isNotBlank() }).joinToString(" • ").ifBlank { "Saved party" },
                                    fontSize = 11.5.sp,
                                    color = TextSubtle,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = BrandPrimaryBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        if (idx < filtered.lastIndex) {
                            HorizontalDivider(color = ChopdaBorder, thickness = 0.7.dp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecordingTimerText(
    elapsedSecFlow: StateFlow<Int>,
    color: Color,
    fontSize: androidx.compose.ui.unit.TextUnit,
    modifier: Modifier = Modifier,
    prefix: String = "",
    fontWeight: FontWeight = FontWeight.Medium
) {
    val elapsedSec by elapsedSecFlow.collectAsStateWithLifecycle()
    val mins = elapsedSec / 60
    val secs = (elapsedSec % 60).toString().padStart(2, '0')
    Text(
        text = "$prefix$mins:$secs",
        fontSize = fontSize,
        fontWeight = fontWeight,
        color = color,
        maxLines = 1,
        modifier = modifier,
        style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
    )
}

@Composable
private fun ProcessingBarsIcon(
    color: Color = Color.White,
    widthDp: androidx.compose.ui.unit.Dp = 30.dp,
    heightDp: androidx.compose.ui.unit.Dp = 22.dp
) {
    val barCount = 5
    val transition = rememberInfiniteTransition(label = "procBars")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(tween(950, easing = LinearEasing), RepeatMode.Restart),
        label = "procPhase"
    )
    Canvas(modifier = Modifier.width(widthDp).height(heightDp)) {
        val barWidthPx = (size.width / (barCount * 1.9f)).coerceAtLeast(2.dp.toPx())
        val gapPx = ((size.width - barCount * barWidthPx) / (barCount - 1)).coerceAtLeast(1.5.dp.toPx())
        for (i in 0 until barCount) {
            val wave = (sin(phase + i * 0.9f) + 1f) / 2f
            val centerBias = 1f - abs(i - (barCount - 1) / 2f) / (barCount / 2f + 0.8f)
            val frac = (0.28f + 0.72f * centerBias * (0.35f + 0.65f * wave)).coerceIn(0.24f, 1f)
            val barH = size.height * frac
            drawRoundRect(
                color = color,
                topLeft = Offset(i * (barWidthPx + gapPx), (size.height - barH) / 2f),
                size = Size(barWidthPx, barH),
                cornerRadius = CornerRadius(barWidthPx / 2f, barWidthPx / 2f)
            )
        }
    }
}

@Composable
private fun LiveWaveformVisualizer(
    amplitudeFlow: StateFlow<Float>,
    barCount: Int = 5,
    barWidthDp: androidx.compose.ui.unit.Dp = 8.dp,
    gapDp: androidx.compose.ui.unit.Dp = 7.dp,
    widthDp: androidx.compose.ui.unit.Dp = 74.dp,
    heightDp: androidx.compose.ui.unit.Dp = 64.dp,
    minBarFrac: Float = 0.24f
) {
    val amplitude by amplitudeFlow.collectAsStateWithLifecycle()
    val smoothedAmp by animateFloatAsState(
        targetValue = amplitude.coerceIn(0.14f, 1f),
        animationSpec = tween(durationMillis = 110),
        label = "smoothedVoiceAmp"
    )
    val barBrush = remember(HeroRoyalStart, HeroRoyalEnd) {
        Brush.verticalGradient(listOf(HeroRoyalStart, HeroRoyalEnd))
    }
    val transition = rememberInfiniteTransition(label = "waveAnim")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart),
        label = "wavePhase"
    )
    Canvas(
        modifier = Modifier
            .width(widthDp)
            .height(heightDp)
    ) {
        val barWidthPx = barWidthDp.toPx()
        val gapPx = gapDp.toPx()
        val totalWidth = barCount * barWidthPx + (barCount - 1) * gapPx
        val startX = (size.width - totalWidth) / 2f
        for (i in 0 until barCount) {
            val centerBias = 1f - abs(i - (barCount - 1) / 2f) / (barCount / 2f + 0.55f)
            val wave = (sin(phase + i * 0.85f) + 1f) / 2f
            val basePulse = minBarFrac + (1f - minBarFrac) * 0.42f * wave * centerBias
            val voicedBoost = smoothedAmp * 0.68f * centerBias * (0.45f + 0.55f * wave)
            val frac = (basePulse + voicedBoost).coerceIn(minBarFrac.coerceAtMost(0.9f), 1f)
            val barH = size.height * frac
            drawRoundRect(
                brush = barBrush,
                topLeft = Offset(startX + i * (barWidthPx + gapPx), (size.height - barH) / 2f),
                size = Size(barWidthPx, barH),
                cornerRadius = CornerRadius(barWidthPx / 2f, barWidthPx / 2f)
            )
        }
    }
}

@Composable
private fun VoiceAiryEmptyState(
    phase: VoiceRecordingPhase,
    amplitudeFlow: StateFlow<Float>,
    modifier: Modifier = Modifier
) {
    AnimatedContent(
        targetState = phase,
        modifier = modifier,
        transitionSpec = {
            (fadeIn(tween(240)) + scaleIn(initialScale = 0.94f, animationSpec = tween(240))) togetherWith
                (fadeOut(tween(180)) + scaleOut(targetScale = 0.94f, animationSpec = tween(180)))
        },
        label = "VoiceEmptyStatePhase"
    ) { currentPhase ->
        if (currentPhase == VoiceRecordingPhase.LISTENING) {
            // Centered live 5-bar equalizer hero filling the empty canvas
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(164.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    BrandPrimaryBlue.copy(alpha = 0.14f),
                                    BrandPrimaryBlue.copy(alpha = 0.04f),
                                    Color.Transparent
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    LiveWaveformVisualizer(
                        amplitudeFlow = amplitudeFlow,
                        barCount = 5,
                        barWidthDp = 10.dp,
                        gapDp = 9.dp,
                        widthDp = 96.dp,
                        heightDp = 82.dp
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Listening… speak your items & prices",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandPrimaryBlueInk,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Tap STOP when you're done speaking",
                    fontSize = 12.5.sp,
                    color = TextSubtle,
                    textAlign = TextAlign.Center
                )
            }
        } else if (currentPhase == VoiceRecordingPhase.PROCESSING) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(116.dp)
                        .clip(CircleShape)
                        .background(BrandAccentSoft)
                        .border(1.dp, BrandPrimaryBlueBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = BrandPrimaryBlue,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(44.dp)
                    )
                }
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = "Turning your voice into a GST bill…",
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Matching items, rates, GST & party details",
                    fontSize = 12.5.sp,
                    color = TextSubtle,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            // Full-canvas centered hero state (Quick Try Phrases removed)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Soft layered radial halo with 3D clay voice illustration
                Box(
                    modifier = Modifier
                        .size(188.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    BrandPrimaryBlue.copy(alpha = 0.14f),
                                    BrandAccentSoft.copy(alpha = 0.55f),
                                    Color.Transparent
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(136.dp)
                            .clip(CircleShape)
                            .background(ChopdaSurface)
                            .border(1.dp, BrandPrimaryBlueBorder.copy(alpha = 0.7f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(Res.drawable.illus_voice_hero),
                            contentDescription = "Voice Billing AI",
                            modifier = Modifier.size(104.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = "Ready to take your bill",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    textAlign = TextAlign.Center,
                    letterSpacing = (-0.3).sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Tap START below and speak items, quantities, rates, GST or party name naturally.",
                    fontSize = 13.5.sp,
                    lineHeight = 20.sp,
                    color = TextSubtle,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                Spacer(modifier = Modifier.height(22.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf("Items & Qty", "Rates & GST", "Party & Udhaar").forEach { tag ->
                        Surface(
                            shape = CircleShape,
                            color = ChopdaSurface,
                            border = BorderStroke(1.dp, ChopdaBorder)
                        ) {
                            Text(
                                text = tag,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextMuted,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Auto-detects 11+ Indian languages including Gujarati, Hindi, English & Marathi",
                    fontSize = 11.5.sp,
                    color = TextSubtle.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun VoiceDraftLineItemCard(
    index: Int,
    item: ApiVoiceDraftItem,
    isAiHighlighted: Boolean = false,
    aiBadgeText: String? = null,
    modifier: Modifier = Modifier,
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
    val animatedBorder by animateColorAsState(
        targetValue = when {
            isAiHighlighted -> BrandPrimaryBlue
            rate == null -> DangerRed.copy(alpha = 0.5f)
            else -> ChopdaBorder
        },
        animationSpec = tween(durationMillis = if (isAiHighlighted) 250 else 1200),
        label = "aiCardBorder"
    )
    val animatedSurface by animateColorAsState(
        targetValue = if (isAiHighlighted) BentoBlueTint else ChopdaSurface,
        animationSpec = tween(durationMillis = if (isAiHighlighted) 250 else 1200),
        label = "aiCardSurface"
    )

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = animatedSurface,
        border = BorderStroke(
            width = if (isAiHighlighted) 1.6.dp else 1.dp,
            color = animatedBorder
        ),
        modifier = modifier.fillMaxWidth().bouncyClick(onClick = onEdit)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AnimatedVisibility(
                visible = !aiBadgeText.isNullOrBlank(),
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(BrandPrimaryBlue)
                        .padding(horizontal = 8.dp, vertical = 2.5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(10.dp)
                    )
                    Text(
                        text = aiBadgeText.orEmpty(),
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier.size(22.dp).clip(CircleShape).background(BentoBlueTint),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("$index", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = BrandPrimaryBlueInk, style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS))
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
                                color = if (rate == null) BentoRoseInk else TextMuted,
                                style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                            )
                            if (item.gstRate > 0.0) {
                                TagPill("GST ${item.gstRate.toInt()}%", BentoBlueTint, BrandPrimaryBlueInk)
                            }
                            when (item.priceSource) {
                                "catalog" -> TagPill("Catalog", BentoEmeraldTint, BentoEmeraldInk)
                                "party_price" -> TagPill("Party Rate", BentoAmberTint, BentoAmberInk)
                            }
                            if (item.partyLastPrice != null && item.partyLastPrice > 0.0 && item.priceSource != "party_price") {
                                TagPill("Last ${CurrencyFormatter.format(item.partyLastPrice)}", BentoAmberTint, BentoAmberInk)
                            }
                        }
                    }
                }

                Text(
                    text = if (rate != null) CurrencyFormatter.format(lineTotal) else "—",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = BrandPrimaryBlueInk,
                    style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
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
                        modifier = Modifier.padding(horizontal = 8.dp),
                        style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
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
    onPickParty: (ApiVoiceWarningCandidate) -> Unit,
    onPickProduct: (ApiVoiceWarningCandidate) -> Unit,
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
                        warning.candidates.forEach { c -> ActionChip(c.name) { onPickParty(c) } }
                    }
                }
                "AMBIGUOUS_PRODUCT" -> {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        warning.candidates.forEach { c -> ActionChip("${c.name} (₹${c.defaultPrice?.toInt() ?: 0})") { onPickProduct(c) } }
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
        shape = CircleShape,
        color = ChopdaSurface,
        border = BorderStroke(1.dp, BrandPrimaryBlue.copy(alpha = 0.35f)),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = text,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = BrandPrimaryBlueInk,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun TagPill(text: String, bg: Color, ink: Color) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(bg)
            .padding(horizontal = 7.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = ink,
            style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
        )
    }
}

@Composable
private fun BreakdownRow(label: String, value: String, valueColor: Color = TextPrimary) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 12.sp, color = TextMuted)
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = valueColor,
            style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
        )
    }
}
