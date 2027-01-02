package com.digitalchopda.shared.presentation.scan

import com.digitalchopda.shared.core.designsystem.AiQuotaUnavailableDialog
import com.digitalchopda.shared.core.designsystem.RubyUdharBg
import com.digitalchopda.shared.core.designsystem.RubyUdharInk
import com.digitalchopda.shared.core.designsystem.WarningAmberBg
import com.digitalchopda.shared.core.designsystem.WarningAmberBorder
import com.digitalchopda.shared.core.designsystem.WarningAmberInk

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.digitalchopda.shared.ChopdaAppContainer
import com.digitalchopda.shared.PlatformBase64ImagePreview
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
import com.digitalchopda.shared.core.designsystem.ChopdaSurface
import com.digitalchopda.shared.core.designsystem.ChopdaSurfaceVariant
import com.digitalchopda.shared.core.designsystem.DangerRed
import com.digitalchopda.shared.core.designsystem.HeroRoyalBorder
import com.digitalchopda.shared.core.designsystem.HeroRoyalEnd
import com.digitalchopda.shared.core.designsystem.HeroRoyalMid
import com.digitalchopda.shared.core.designsystem.HeroRoyalStart
import com.digitalchopda.shared.core.designsystem.StickyFooterBorder
import com.digitalchopda.shared.core.designsystem.StickyFooterTint
import com.digitalchopda.shared.core.designsystem.EmeraldJama
import com.digitalchopda.shared.core.designsystem.SuccessGreen
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextPrimary
import com.digitalchopda.shared.core.designsystem.TextSubtle
import com.digitalchopda.shared.core.designsystem.WarningAmber
import com.digitalchopda.shared.core.designsystem.bouncyClick
import com.digitalchopda.shared.network.ApiScanCatalogItemDto
import com.digitalchopda.shared.network.ApiScanExpenseDto
import com.digitalchopda.shared.network.ApiScanItemDto
import com.digitalchopda.shared.network.ApiVoiceWarning
import com.digitalchopda.shared.platformFormatDecimal
import com.digitalchopda.shared.rememberPlatformScanCameraPicker
import com.digitalchopda.shared.rememberPlatformScanFilePicker
import com.digitalchopda.shared.resources.Res
import com.digitalchopda.shared.resources.illus_scan_slip
import org.jetbrains.compose.resources.painterResource
import kotlin.math.round

@Composable
fun ScanSlipScreen(
    container: ChopdaAppContainer,
    initialMode: String = "sales_bill",
    onNavigateBack: () -> Unit,
    onOpenVoiceBilling: () -> Unit = {}
) {
    val vm = remember(container, initialMode) { ScanSlipViewModel(container, initialMode) }
    val state by vm.uiState.collectAsStateWithLifecycle()
    var showAiQuotaDialog by remember { mutableStateOf(false) }

    val launchCamera = rememberPlatformScanCameraPicker(
        onFilePicked = { vm.addFile(it) },
        onError = { vm.reportError(it) }
    )
    val launchFilePicker = rememberPlatformScanFilePicker(
        allowPdf = true,
        onFilePicked = { vm.addFile(it) },
        onError = { vm.reportError(it) }
    )

    val hasResult = state.result != null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ChopdaCanvas)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Compact top header
            Surface(
                color = ChopdaSurface,
                shadowElevation = 0.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ChopdaCircleBackButton(onClick = onNavigateBack)
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "AI Bill Scan",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(BrandPrimaryBlue)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "OCR",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                }
                            }
                            Text(
                                text = state.mode.hint,
                                fontSize = 11.5.sp,
                                color = TextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (hasResult) {
                            TextButton(onClick = { vm.startNewScan() }) {
                                Text("Rescan", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = BrandPrimaryBlue)
                            }
                        }
                    }

                    // 4-mode switcher pill bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ScanDocMode.entries.forEach { mode ->
                            val selected = mode == state.mode
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) BrandPrimaryBlue else ChopdaSurfaceVariant,
                                border = BorderStroke(1.dp, if (selected) BrandPrimaryBlue else ChopdaBorder),
                                modifier = Modifier.bouncyClick { vm.selectMode(mode) }
                            ) {
                                Text(
                                    text = mode.label,
                                    fontSize = 12.5.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) Color.White else TextMuted,
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Main scrollable body
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 14.dp,
                    bottom = if (hasResult) 136.dp else 32.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Offline banner
                if (state.isOffline) {
                    item("offline") {
                        AlertBanner(
                            text = "You are offline. Reconnect to run AI OCR scanning.",
                            bg = BentoAmberTint,
                            ink = BentoAmberInk
                        )
                    }
                }

                // Error / AI quota banner
                state.error?.let { msg ->
                    item("error") {
                        val isQuota = state.isOutOfCredits || state.isDailyAiLimitHit
                        if (isQuota) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = WarningAmberBg,
                                border = BorderStroke(1.dp, WarningAmberBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showAiQuotaDialog = true }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = WarningAmberInk,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = msg,
                                        fontSize = 12.5.sp,
                                        color = WarningAmberInk,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.weight(1f)
                                    )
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
                                    IconButton(
                                        onClick = { vm.clearError() },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Close,
                                            contentDescription = "Dismiss",
                                            tint = WarningAmberInk,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        } else {
                            AlertBanner(
                                text = msg,
                                bg = BentoRoseTint,
                                ink = BentoRoseInk,
                                onDismiss = { vm.clearError() }
                            )
                        }
                    }
                }

                if (showAiQuotaDialog) {
                    item("ai_quota_dialog_anchor") {
                        AiQuotaUnavailableDialog(
                            isDailyLimit = state.isDailyAiLimitHit,
                            onDismissRequest = { showAiQuotaDialog = false }
                        )
                    }
                }

                // Save outcome card
                state.saveOutcome?.let { outcome ->
                    item("saved") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = BentoEmeraldTint,
                            border = BorderStroke(1.dp, EmeraldJama.copy(alpha = 0.35f))
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = null,
                                    tint = BentoEmeraldInk,
                                    modifier = Modifier.size(30.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(outcome.title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                    Text(outcome.subtitle, fontSize = 12.5.sp, color = TextMuted)
                                }
                                TextButton(onClick = { vm.startNewScan() }) {
                                    Text("Scan Next", fontWeight = FontWeight.Bold, color = BentoEmeraldInk)
                                }
                            }
                        }
                    }
                }

                val scan = state.result
                if (scan == null) {
                    // Hero scanner viewfinder card
                    item("viewfinder") {
                        ScannerHeroCard(
                            mode = state.mode,
                            isScanning = state.isScanning,
                            pageCount = state.attachedFiles.size,
                            maxPages = state.maxPages,
                            onTakePhoto = launchCamera,
                            onPickFile = launchFilePicker
                        )
                    }

                    // Multi-page thumbnail strip
                    if (state.attachedFiles.isNotEmpty()) {
                        item("pages") {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                color = ChopdaSurface,
                                border = BorderStroke(1.dp, ChopdaBorder)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Stitched Pages (${state.attachedFiles.size}/${state.maxPages})",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        )
                                        if (state.attachedFiles.size < state.maxPages) {
                                            Text(
                                                text = "+ Add Page",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = BrandPrimaryBlue,
                                                modifier = Modifier.clickable { launchCamera() }
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        state.attachedFiles.forEachIndexed { idx, file ->
                                            Box(
                                                modifier = Modifier
                                                    .size(width = 84.dp, height = 104.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(ChopdaSurfaceVariant)
                                                    .border(1.dp, ChopdaBorder, RoundedCornerShape(12.dp))
                                            ) {
                                                if (!file.previewDataUrl.isNullOrBlank()) {
                                                    PlatformBase64ImagePreview(
                                                        dataUrl = file.previewDataUrl,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                } else {
                                                    Column(
                                                        modifier = Modifier.fillMaxSize(),
                                                        verticalArrangement = Arrangement.Center,
                                                        horizontalAlignment = Alignment.CenterHorizontally
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.PictureAsPdf,
                                                            contentDescription = "PDF",
                                                            tint = BentoRoseInk,
                                                            modifier = Modifier.size(28.dp)
                                                        )
                                                        Text("PDF", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextMuted)
                                                    }
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .align(Alignment.TopEnd)
                                                        .padding(4.dp)
                                                        .size(22.dp)
                                                        .clip(CircleShape)
                                                        .background(Color.Black.copy(alpha = 0.65f))
                                                        .clickable { vm.removeFile(idx) },
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(Icons.Default.Close, contentDescription = "Remove", tint = Color.White, modifier = Modifier.size(13.dp))
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .align(Alignment.BottomStart)
                                                        .padding(4.dp)
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(BrandPrimaryBlue)
                                                        .padding(horizontal = 5.dp, vertical = 1.dp)
                                                ) {
                                                    Text("P${idx + 1}", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                                }
                                            }
                                        }
                                    }

                                    Button(
                                        onClick = { vm.runScan() },
                                        enabled = !state.isScanning && !state.isOffline,
                                        modifier = Modifier.fillMaxWidth().height(48.dp),
                                        shape = RoundedCornerShape(16.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue)
                                    ) {
                                        if (state.isScanning) {
                                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                                            Spacer(Modifier.width(10.dp))
                                            Text("Reading slip with Gemini Vision...", fontWeight = FontWeight.Bold)
                                        } else {
                                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(8.dp))
                                            Text("Extract with AI OCR", fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Innovative tips strip
                    item("tips") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = BrandAccentSoft,
                            border = BorderStroke(1.dp, BrandPrimaryBlueBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("Why DigitalChopda AI Scan is smarter", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BrandPrimaryBlueInk)
                                Text("• Reads handwritten Gujarati, Hindi & English parchis", fontSize = 12.sp, color = TextMuted)
                                Text("• Math Audit catches smudged totals before saving", fontSize = 12.sp, color = TextMuted)
                                Text("• Matches catalog SKUs, party rates & GSTIN checksums", fontSize = 12.sp, color = TextMuted)
                                Text("• Tap \"Edit with Voice\" to tweak scanned bills hands-free", fontSize = 12.sp, color = TextMuted)
                            }
                        }
                    }
                } else {
                    // REVIEW VIEW

                    // Math audit + confidence + latency summary strip
                    item("summary_pills") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ConfidencePill(confidence = scan.overallConfidence)
                            scan.mathAudit?.let { audit ->
                                if (audit.printedTotal != null) {
                                    StatusPill(
                                        label = if (audit.isBalanced) "Math Balanced ₹${platformFormatDecimal(audit.computedTotal, 0)}"
                                        else "Δ ₹${platformFormatDecimal(audit.delta, 0)} Mismatch",
                                        bg = if (audit.isBalanced) BentoEmeraldTint else BentoAmberTint,
                                        ink = if (audit.isBalanced) BentoEmeraldInk else BentoAmberInk
                                    )
                                }
                            }
                            StatusPill(
                                label = "${scan.pagesScanned}p · ${platformFormatDecimal(scan.latencyMs / 1000.0, 1)}s",
                                bg = BentoBlueTint,
                                ink = BrandPrimaryBlueInk
                            )
                        }
                    }

                    // Warnings / 1-tap disambiguation cards
                    if (state.warnings.isNotEmpty()) {
                        itemsIndexed(state.warnings, key = { idx, w -> "warn_${w.code}_$idx" }) { _, w ->
                            WarningCard(
                                warning = w,
                                onSelectCandidate = { cand ->
                                    if (w.code == "AMBIGUOUS_PARTY") vm.resolveAmbiguousParty(w, cand)
                                    else vm.resolveAmbiguousProduct(w, cand)
                                }
                            )
                        }
                    }

                    when (state.mode) {
                        ScanDocMode.SALES_BILL, ScanDocMode.PURCHASE -> {
                            item("party_card") {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(18.dp),
                                    color = ChopdaSurface,
                                    border = BorderStroke(1.dp, ChopdaBorder)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = if (state.mode == ScanDocMode.PURCHASE) "Supplier" else "Customer",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = TextSubtle
                                            )
                                            if (state.matchedContactId != null) {
                                                StatusPill("Matched", BentoEmeraldTint, BentoEmeraldInk)
                                            }
                                        }
                                        Text(
                                            text = state.partyName.ifBlank { "Walk-in Customer" },
                                            fontSize = 15.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        )
                                        val meta = listOfNotNull(
                                            state.docNumber.takeIf { it.isNotBlank() }?.let { "Bill #$it" },
                                            state.docDate.takeIf { it.isNotBlank() },
                                            state.partyGstin.takeIf { it.isNotBlank() }?.let { "GSTIN: $it" },
                                            if (state.taxMode == "igst") "IGST" else "CGST+SGST"
                                        ).joinToString(" · ")
                                        if (meta.isNotBlank()) {
                                            Text(meta, fontSize = 12.sp, color = TextMuted)
                                        }
                                    }
                                }
                            }

                            itemsIndexed(state.items, key = { idx, it -> "scan_item_${it.lineNo}_$idx" }) { idx, item ->
                                ScannedLineItemCard(
                                    item = item,
                                    onDecQty = { vm.adjustItemQty(idx, -1.0) },
                                    onIncQty = { vm.adjustItemQty(idx, 1.0) },
                                    onRemove = { vm.removeItem(idx) }
                                )
                            }
                        }

                        ScanDocMode.EXPENSE -> {
                            state.expenseDraft?.let { exp ->
                                item("expense_review") {
                                    ExpenseReviewCard(
                                        resetKey = "${scan.latencyMs}_${scan.pagesScanned}_${scan.overallConfidence}",
                                        expense = exp,
                                        categories = state.expenseCategories,
                                        selectedCategoryId = state.selectedCategoryId,
                                        onSelectCategory = { id, name -> vm.selectExpenseCategory(id, name) },
                                        onUpdate = { vm.updateExpenseField(it) }
                                    )
                                }
                            }
                        }

                        ScanDocMode.CATALOG -> {
                            item("catalog_header") {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${state.selectedCatalogIndices.size}/${state.catalogItems.size} selected (${scan.newCount} new, ${scan.existingCount} existing)",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextMuted
                                    )
                                    val allSelected = state.selectedCatalogIndices.size == state.catalogItems.size
                                    TextButton(onClick = { vm.toggleAllCatalogItems(!allSelected) }) {
                                        Text(if (allSelected) "Clear" else "Select All", fontSize = 12.sp, color = BrandPrimaryBlue)
                                    }
                                }
                            }
                            itemsIndexed(state.catalogItems, key = { idx, it -> "cat_${it.lineNo}_$idx" }) { idx, item ->
                                CatalogPreviewCard(
                                    item = item,
                                    selected = idx in state.selectedCatalogIndices,
                                    onToggle = { vm.toggleCatalogItem(idx) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Sticky Review Action Footer
        AnimatedVisibility(
            visible = hasResult && state.saveOutcome == null,
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = StickyFooterTint,
                border = BorderStroke(1.dp, StickyFooterBorder),
                shadowElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (state.mode == ScanDocMode.SALES_BILL || state.mode == ScanDocMode.PURCHASE) {
                        val total = vm.computedItemsGrandTotal()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("${state.items.size} item(s)", fontSize = 11.5.sp, color = TextMuted)
                                val roundedTotal = if (state.mode == ScanDocMode.SALES_BILL) round(total) else total
                                val roundOff = roundedTotal - total
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = "₹ ${platformFormatDecimal(roundedTotal, if (roundOff == 0.0) 2 else 0)}",
                                        fontSize = 19.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = BrandPrimaryBlueInk
                                    )
                                    if (state.mode == ScanDocMode.SALES_BILL && kotlin.math.abs(roundOff) >= 0.01) {
                                        Text(
                                            text = "R/O ${if (roundOff > 0) "+" else ""}${platformFormatDecimal(roundOff, 2)}",
                                            fontSize = 10.sp,
                                            color = TextSubtle
                                        )
                                    }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (state.mode == ScanDocMode.SALES_BILL) {
                                    OutlinedButton(
                                        onClick = {
                                            if (vm.handOffToVoiceBilling()) onOpenVoiceBilling()
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, BrandPrimaryBlue)
                                    ) {
                                        Icon(Icons.Default.Mic, contentDescription = null, tint = BrandPrimaryBlue, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(5.dp))
                                        Text("Voice", color = BrandPrimaryBlue, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                }
                                Button(
                                    onClick = { vm.saveReviewedDocument() },
                                    enabled = !state.isSaving,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue)
                                ) {
                                    if (state.isSaving) {
                                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                                    } else {
                                        Text(
                                            text = if (state.mode == ScanDocMode.PURCHASE) "Save Purchase" else "Save Invoice",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        Button(
                            onClick = { vm.saveReviewedDocument() },
                            enabled = !state.isSaving,
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue)
                        ) {
                            if (state.isSaving) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                            } else {
                                val label = when (state.mode) {
                                    ScanDocMode.EXPENSE -> "Save Expense ₹${platformFormatDecimal(state.expenseDraft?.amount ?: 0.0, 2)}"
                                    else -> "Import ${state.selectedCatalogIndices.size} Product(s)"
                                }
                                Text(label, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScannerHeroCard(
    mode: ScanDocMode,
    isScanning: Boolean,
    pageCount: Int,
    maxPages: Int,
    onTakePhoto: () -> Unit,
    onPickFile: () -> Unit
) {
    val transition = rememberInfiniteTransition()
    val scanOffset by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(HeroRoyalStart, HeroRoyalMid, HeroRoyalEnd)))
            .border(1.dp, HeroRoyalBorder, RoundedCornerShape(24.dp))
            .padding(20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color.White.copy(alpha = 0.14f))
                    .border(1.5.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(22.dp)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(Res.drawable.illus_scan_slip),
                    contentDescription = "Scan bill",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(72.dp)
                )
                if (isScanning) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .align(Alignment.TopCenter)
                            .offset(y = (scanOffset * 84).dp)
                            .background(Color(0xFF7DD3FC))
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Scan ${mode.label}",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Snap up to $maxPages pages or upload JPG / PNG / PDF",
                    fontSize = 12.5.sp,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onTakePhoto,
                    enabled = !isScanning && pageCount < maxPages,
                    modifier = Modifier.weight(1f).height(46.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF1D4ED8))
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Camera", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onPickFile,
                    enabled = !isScanning && pageCount < maxPages,
                    modifier = Modifier.weight(1f).height(46.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.7f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                ) {
                    Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Gallery/PDF", fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun ScannedLineItemCard(
    item: ApiScanItemDto,
    onDecQty: () -> Unit,
    onIncQty: () -> Unit,
    onRemove: () -> Unit
) {
    val lineNet = item.quantity * item.unitPrice
    val lineTotal = lineNet + lineNet * (item.gstRate / 100.0)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = ChopdaSurface,
        border = BorderStroke(1.dp, ChopdaBorder)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = item.productName.ifBlank { item.scannedName },
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    val details = listOfNotNull(
                        "₹${platformFormatDecimal(item.unitPrice, 2)}/${item.unit}",
                        if (item.gstRate > 0) "${platformFormatDecimal(item.gstRate, 0)}% GST" else null,
                        item.hsnCode.takeIf { it.isNotBlank() }?.let { "HSN $it" }
                    ).joinToString(" · ")
                    Text(details, fontSize = 12.sp, color = TextMuted)
                }
                ConfidencePill(item.confidence)
            }

            if (!item.priceHint.isNullOrBlank()) {
                StatusPill(item.priceHint, BentoAmberTint, BentoAmberInk)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SmallCircleIcon(Icons.Default.Remove, "Decrease", onDecQty)
                    Text(
                        text = "${platformFormatDecimal(item.quantity, if (item.quantity % 1.0 == 0.0) 0 else 2)} ${item.unit}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    SmallCircleIcon(Icons.Default.Add, "Increase", onIncQty)
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(BentoRoseTint)
                            .clickable(onClick = onRemove),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Remove", tint = BentoRoseInk, modifier = Modifier.size(15.dp))
                    }
                }
                Text(
                    text = "₹${platformFormatDecimal(lineTotal, 2)}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary
                )
            }
        }
    }
}

@Composable
private fun ExpenseReviewCard(
    resetKey: String,
    expense: ApiScanExpenseDto,
    categories: List<com.digitalchopda.shared.network.ApiScanExpenseCategoryOption>,
    selectedCategoryId: Long?,
    onSelectCategory: (Long?, String) -> Unit,
    onUpdate: ((ApiScanExpenseDto) -> ApiScanExpenseDto) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = ChopdaSurface,
        border = BorderStroke(1.dp, ChopdaBorder)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Expense Receipt", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                StatusPill(
                    label = if (expense.itcEligibility == "eligible") "ITC Eligible" else "Sec 17(5) Non-ITC",
                    bg = if (expense.itcEligibility == "eligible") BentoEmeraldTint else BentoAmberTint,
                    ink = if (expense.itcEligibility == "eligible") BentoEmeraldInk else BentoAmberInk
                )
            }
            OutlinedTextField(
                value = expense.vendorName,
                onValueChange = { v -> onUpdate { it.copy(vendorName = v) } },
                label = { Text("Vendor Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                var amountText by remember(resetKey) {
                    mutableStateOf(
                        if (expense.amount > 0) {
                            if (expense.amount % 1.0 == 0.0) expense.amount.toLong().toString()
                            else platformFormatDecimal(expense.amount, 2)
                        } else ""
                    )
                }
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { v ->
                        if (v.isEmpty() || v.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                            amountText = v
                            onUpdate { it.copy(amount = v.toDoubleOrNull() ?: 0.0) }
                        }
                    },
                    label = { Text("Total (₹)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = expense.paymentMode,
                    onValueChange = { v -> onUpdate { it.copy(paymentMode = v.lowercase()) } },
                    label = { Text("Mode") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            if (categories.isNotEmpty()) {
                Text("Category", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = TextSubtle)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { cat ->
                        val active = cat.id == selectedCategoryId
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) BrandPrimaryBlue else ChopdaSurfaceVariant,
                            modifier = Modifier.clickable { onSelectCategory(cat.id, cat.name) }
                        ) {
                            Text(
                                text = cat.name,
                                fontSize = 11.5.sp,
                                color = if (active) Color.White else TextMuted,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            } else {
                Text("Suggested Category: ${expense.suggestedCategoryName}", fontSize = 12.sp, color = TextMuted)
            }
        }
    }
}

@Composable
private fun CatalogPreviewCard(
    item: ApiScanCatalogItemDto,
    selected: Boolean,
    onToggle: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onToggle),
        shape = RoundedCornerShape(16.dp),
        color = ChopdaSurface,
        border = BorderStroke(1.dp, if (selected) BrandPrimaryBlue else ChopdaBorder)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Checkbox(
                checked = selected,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(checkedColor = BrandPrimaryBlue)
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(item.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                val meta = listOfNotNull(
                    "Sell ₹${platformFormatDecimal(item.defaultPrice, 0)}",
                    item.purchasePrice?.let { "Cost ₹${platformFormatDecimal(it, 0)}" },
                    item.mrp?.let { "MRP ₹${platformFormatDecimal(it, 0)}" },
                    "${platformFormatDecimal(item.gstRate, 0)}% GST"
                ).joinToString(" · ")
                Text(meta, fontSize = 11.5.sp, color = TextMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusPill(
                        label = if (item.alreadyExists) "Exists" else "New",
                        bg = if (item.alreadyExists) BentoAmberTint else BentoEmeraldTint,
                        ink = if (item.alreadyExists) BentoAmberInk else BentoEmeraldInk
                    )
                    item.priceDiffPct?.let { diff ->
                        if (diff != 0.0) {
                            StatusPill(
                                label = "${if (diff > 0) "+" else ""}${round(diff).toInt()}%",
                                bg = BentoBlueTint,
                                ink = BrandPrimaryBlueInk
                            )
                        }
                    }
                }
            }
            ConfidencePill(item.confidence)
        }
    }
}

@Composable
private fun WarningCard(
    warning: ApiVoiceWarning,
    onSelectCandidate: (com.digitalchopda.shared.network.ApiVoiceWarningCandidate) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = BentoAmberTint,
        border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.35f))
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.WarningAmber, contentDescription = null, tint = BentoAmberInk, modifier = Modifier.size(18.dp))
                Text(warning.message, fontSize = 12.sp, color = TextPrimary, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
            }
            if (warning.candidates.isNotEmpty()) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    warning.candidates.forEach { cand ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ChopdaSurface,
                            border = BorderStroke(1.dp, BrandPrimaryBlueBorder),
                            modifier = Modifier.clickable { onSelectCandidate(cand) }
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                Text(
                                    text = cand.name,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = BrandPrimaryBlueInk,
                                    maxLines = 1
                                )
                                val detail = cand.sublabel?.takeIf { it.isNotBlank() }
                                    ?: cand.phone?.takeIf { it.isNotBlank() }
                                    ?: listOfNotNull(
                                        cand.defaultPrice?.let { "₹${platformFormatDecimal(it, 2)}" },
                                        cand.gstRate?.let { "${platformFormatDecimal(it, 0)}% GST" },
                                        cand.hsnCode?.takeIf { it.isNotBlank() }?.let { "HSN $it" }
                                    ).joinToString(" · ").takeIf { it.isNotBlank() }
                                if (!detail.isNullOrBlank()) {
                                    Text(
                                        text = detail,
                                        fontSize = 10.sp,
                                        color = TextMuted,
                                        maxLines = 1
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

@Composable
private fun AlertBanner(
    text: String,
    bg: Color,
    ink: Color,
    onDismiss: (() -> Unit)? = null
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = bg,
        border = BorderStroke(1.dp, ink.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text, fontSize = 12.5.sp, color = ink, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
            if (onDismiss != null) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "Dismiss",
                    tint = ink,
                    modifier = Modifier.size(16.dp).clickable(onClick = onDismiss)
                )
            }
        }
    }
}

@Composable
private fun ConfidencePill(confidence: Int) {
    val bg = when {
        confidence >= 85 -> BentoEmeraldTint
        confidence >= 70 -> BentoAmberTint
        else -> BentoRoseTint
    }
    val ink = when {
        confidence >= 85 -> BentoEmeraldInk
        confidence >= 70 -> BentoAmberInk
        else -> BentoRoseInk
    }
    StatusPill(label = "$confidence%", bg = bg, ink = ink)
}

@Composable
private fun StatusPill(label: String, bg: Color, ink: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = label,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            color = ink,
            maxLines = 1
        )
    }
}

@Composable
private fun SmallCircleIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    desc: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(ChopdaSurfaceVariant)
            .border(1.dp, ChopdaBorder, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = desc, tint = TextPrimary, modifier = Modifier.size(15.dp))
    }
}
