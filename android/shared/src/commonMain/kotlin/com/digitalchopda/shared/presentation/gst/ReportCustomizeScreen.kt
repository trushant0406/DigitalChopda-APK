package com.digitalchopda.shared.presentation.gst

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalchopda.shared.LocalChopdaContainer
import com.digitalchopda.shared.core.designsystem.BorderStrokeDark
import com.digitalchopda.shared.core.designsystem.BorderStrokeLight
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.ChopdaCard
import com.digitalchopda.shared.core.designsystem.ChopdaDocumentProgressOverlay
import com.digitalchopda.shared.core.designsystem.ChopdaModalDialog
import com.digitalchopda.shared.core.designsystem.ChopdaPrimaryButton
import com.digitalchopda.shared.core.designsystem.DarkNavy
import com.digitalchopda.shared.core.designsystem.DeepObsidianCanvas
import com.digitalchopda.shared.core.designsystem.ElevatedSlate
import com.digitalchopda.shared.core.designsystem.EmeraldJama
import com.digitalchopda.shared.core.designsystem.EmeraldJamaBg
import com.digitalchopda.shared.core.designsystem.EmeraldJamaBorder
import com.digitalchopda.shared.core.designsystem.MidnightCardSurface
import com.digitalchopda.shared.core.designsystem.PlanFeatureGate
import com.digitalchopda.shared.core.designsystem.PlanFeatureLockedDialog
import com.digitalchopda.shared.core.designsystem.RubyUdhar
import com.digitalchopda.shared.core.designsystem.SubscriptionPlansDialog
import com.digitalchopda.shared.core.designsystem.TextSubtle
import com.digitalchopda.shared.core.designsystem.TextWhite
import com.digitalchopda.shared.core.document.ReportExportHelper
import com.digitalchopda.shared.core.localization.LocalAppStrings
import com.digitalchopda.shared.currentEpochMillis
import com.digitalchopda.shared.network.extractApiError
import com.digitalchopda.shared.platformFormatDate
import com.digitalchopda.shared.platformMonthWindow
import kotlinx.coroutines.launch

private data class PartyFilterChoice(
    val id: Long,
    val name: String,
    val phone: String,
    val gstin: String,
    val partyType: String
)

private enum class AsOfDatePreset(val label: String) {
    TODAY("Today"),
    LAST_MONTH_END("Last Month End"),
    CUSTOM("Custom Date")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportCustomizeScreen(
    reportId: String,
    onNavigateBack: () -> Unit,
    onNavigateToPdfViewer: (
        filePath: String,
        title: String,
        subtitle: String,
        reportId: String,
        fromDate: String,
        toDate: String
    ) -> Unit
) {
    val container = LocalChopdaContainer.current
    val strings = LocalAppStrings.current
    val scope = rememberCoroutineScope()

    val report = remember(reportId) {
        MASTER_REPORT_CATALOG.firstOrNull { it.id == reportId } ?: MASTER_REPORT_CATALOG.first()
    }

    val existingSession = remember(report.id) { ReportFilterSessionStore.get(report.id) }

    // Period States (Web Dashboard exact parity)
    var selectedFy by remember { mutableStateOf(existingSession?.fy ?: AVAILABLE_FINANCIAL_YEARS.first()) }
    var selectedPreset by remember { mutableStateOf(existingSession?.preset ?: ReportPeriodPreset.CURRENT_MONTH) }
    var customFromDate by remember {
        mutableStateOf(
            existingSession?.fromDate?.takeIf { it.isNotBlank() }
                ?: platformFormatDate(platformMonthWindow(0).first, "yyyy-MM-dd")
        )
    }
    var customToDate by remember {
        mutableStateOf(
            existingSession?.toDate?.takeIf { it.isNotBlank() }
                ?: platformFormatDate(currentEpochMillis(), "yyyy-MM-dd")
        )
    }

    // As-Of Date States (for Aging / Balances)
    var selectedAsOfPreset by remember { mutableStateOf(AsOfDatePreset.TODAY) }
    var customAsOfDate by remember {
        mutableStateOf(
            existingSession?.asOfDate?.takeIf { it.isNotBlank() }
                ?: platformFormatDate(currentEpochMillis(), "yyyy-MM-dd")
        )
    }

    // Domain-Specific Filter States
    var selectedParty by remember {
        mutableStateOf<PartyFilterChoice?>(
            existingSession?.contactId?.let { id ->
                PartyFilterChoice(id, existingSession.contactName.ifBlank { "Selected Party" }, "", "", "")
            }
        )
    }
    var showPartyPicker by remember { mutableStateOf(false) }
    var partyTypeToggle by remember { mutableStateOf(existingSession?.partyTypeOverride ?: "all") } // all, customer, supplier
    var nonZeroOnly by remember { mutableStateOf(existingSession?.nonZeroOnly ?: false) }
    var noteTypeFilter by remember { mutableStateOf(existingSession?.noteType ?: "all") }
    var quoteStatusFilter by remember { mutableStateOf(existingSession?.status ?: "all") }
    var stockStatusFilter by remember { mutableStateOf(existingSession?.stockStatus ?: "ALL") }
    var sortBy by remember { mutableStateOf(existingSession?.sortBy ?: "") }
    var sortDir by remember { mutableStateOf(existingSession?.sortDir ?: "desc") }

    var dateError by remember { mutableStateOf<String?>(null) }
    var isGenerating by remember { mutableStateOf(false) }
    var generatingLabel by remember { mutableStateOf("Generating Report...") }

    // Plan & Parties
    var activeFirmName by remember { mutableStateOf("Firm") }
    var activePlanTier by remember { mutableStateOf("PRO") }
    var isPlanExpired by remember { mutableStateOf(false) }
    var showSubscriptionDialog by remember { mutableStateOf(false) }
    var showStarterExportLock by remember { mutableStateOf(false) }
    var showCaShareDialog by remember { mutableStateOf(false) }
    var partyChoices by remember { mutableStateOf<List<PartyFilterChoice>>(emptyList()) }
    var isLoadingParties by remember { mutableStateOf(false) }

    LaunchedEffect(report.id, report.partyFilterMode) {
        try {
            val activeCompany = container.companyRepository.getActiveCompany()
            activeFirmName = activeCompany.firmName
            activePlanTier = activeCompany.plan
            isPlanExpired = activeCompany.isExpired

            if (report.partyFilterMode == PartyFilterMode.CUSTOMER || report.partyFilterMode == PartyFilterMode.SUPPLIER) {
                isLoadingParties = true
                try {
                    val desiredType = if (report.partyFilterMode == PartyFilterMode.SUPPLIER) "supplier" else "customer"
                    val localList = container.database.customerDao().getCustomersSync(activeCompany.id)
                        .filter { it.partyType.equals(desiredType, ignoreCase = true) || desiredType == "customer" && it.partyType.isBlank() }
                        .mapNotNull {
                            val sid = it.serverContactId?.takeIf { id -> id > 0L } ?: return@mapNotNull null
                            PartyFilterChoice(
                                id = sid,
                                name = it.name,
                                phone = it.phone,
                                gstin = it.gstin,
                                partyType = it.partyType
                            )
                        }
                    if (localList.isNotEmpty()) {
                        partyChoices = localList.sortedBy { it.name.lowercase() }
                    }
                    try {
                        val remote = container.apiService.getContacts()
                        val body = remote.body()
                        if (remote.isSuccessful && body != null) {
                            val srv = body
                                .filter { (it.partyType ?: "customer").equals(desiredType, ignoreCase = true) }
                                .map {
                                    PartyFilterChoice(
                                        id = it.id,
                                        name = it.name ?: "Unnamed Party",
                                        phone = it.phone.orEmpty(),
                                        gstin = it.gstin.orEmpty(),
                                        partyType = it.partyType ?: desiredType
                                    )
                                }
                                .sortedBy { it.name.lowercase() }
                            if (srv.isNotEmpty()) partyChoices = srv
                        }
                    } catch (e: kotlinx.coroutines.CancellationException) {
                        throw e
                    } catch (_: Exception) {}
                } finally {
                    isLoadingParties = false
                }
            }
        } catch (_: Exception) {
            isLoadingParties = false
        }
    }

    fun resolveActiveConfig(): ActiveReportFilterConfig? {
        dateError = null
        val dateRegex = Regex("""^\d{4}-\d{2}-\d{2}$""")
        return when (report.dateMode) {
            ReportDateMode.PERIOD -> {
                if (selectedPreset == ReportPeriodPreset.CUSTOM) {
                    if (!dateRegex.matches(customFromDate) || !dateRegex.matches(customToDate)) {
                        dateError = "Use YYYY-MM-DD format for both dates."
                        return null
                    }
                    if (customFromDate > customToDate) {
                        dateError = "From date cannot be after To date."
                        return null
                    }
                }
                val (f, t, lbl) = computeDashboardPeriodRange(selectedFy, selectedPreset, customFromDate, customToDate)
                ActiveReportFilterConfig(
                    fromDate = f,
                    toDate = t,
                    asOfDate = "",
                    periodLabel = lbl,
                    fy = selectedFy,
                    preset = selectedPreset,
                    contactId = selectedParty?.id,
                    contactName = selectedParty?.name.orEmpty(),
                    partyTypeOverride = partyTypeToggle.takeIf { it != "all" },
                    nonZeroOnly = nonZeroOnly,
                    noteType = noteTypeFilter,
                    status = quoteStatusFilter,
                    stockStatus = stockStatusFilter,
                    sortBy = sortBy,
                    sortDir = sortDir
                )
            }
            ReportDateMode.AS_OF_DATE -> {
                val asOf = when (selectedAsOfPreset) {
                    AsOfDatePreset.TODAY -> platformFormatDate(currentEpochMillis(), "yyyy-MM-dd")
                    AsOfDatePreset.LAST_MONTH_END -> platformFormatDate(platformMonthWindow(1).second, "yyyy-MM-dd")
                    AsOfDatePreset.CUSTOM -> {
                        if (!dateRegex.matches(customAsOfDate)) {
                            dateError = "Use YYYY-MM-DD format for As-Of date."
                            return null
                        }
                        customAsOfDate
                    }
                }
                ActiveReportFilterConfig(
                    fromDate = "",
                    toDate = asOf,
                    asOfDate = asOf,
                    periodLabel = "As of $asOf",
                    fy = selectedFy,
                    preset = selectedPreset,
                    partyTypeOverride = partyTypeToggle.takeIf { it != "all" },
                    nonZeroOnly = nonZeroOnly,
                    sortBy = sortBy,
                    sortDir = sortDir
                )
            }
            ReportDateMode.LIVE_SNAPSHOT -> {
                val today = platformFormatDate(currentEpochMillis(), "yyyy-MM-dd")
                ActiveReportFilterConfig(
                    fromDate = "",
                    toDate = today,
                    asOfDate = today,
                    periodLabel = "Live Snapshot ($today)",
                    stockStatus = stockStatusFilter,
                    sortBy = sortBy,
                    sortDir = sortDir
                )
            }
        }
    }

    fun guardPlanAction(action: () -> Unit) {
        if (isPlanExpired) {
            showSubscriptionDialog = true
        } else if (PlanFeatureGate.isStarterPlan(activePlanTier, isPlanExpired)) {
            showStarterExportLock = true
        } else {
            action()
        }
    }

    fun buildPreviewSubtitle(cfg: ActiveReportFilterConfig): String = buildString {
        append(cfg.periodLabel)
        if (cfg.contactName.isNotBlank()) append(" • ${cfg.contactName}")
        if (!cfg.partyTypeOverride.isNullOrBlank()) {
            append(" • ${cfg.partyTypeOverride.replaceFirstChar { it.uppercase() }}")
        }
        if (report.supportsNoteTypeFilter && cfg.noteType != "all") {
            append(" • ${if (cfg.noteType == "debit") "Debit Notes" else "Credit Notes"}")
        }
        if (report.supportsQuoteStatusFilter && cfg.status != "all") {
            append(" • ${cfg.status.replaceFirstChar { it.uppercase() }}")
        }
        if (report.supportsStockStatusFilter && cfg.stockStatus != "ALL") {
            append(" • ${cfg.stockStatus.replace("_", " ")}")
        }
    }

    fun generateAndViewPdf() {
        val cfg = resolveActiveConfig() ?: return
        guardPlanAction {
            ReportFilterSessionStore.put(report.id, cfg)
            scope.launch {
                isGenerating = true
                generatingLabel = "Generating ${report.title}..."
                try {
                    val res = container.apiService.downloadCatalogReport(
                        reportId = report.id,
                        format = "pdf",
                        from = cfg.fromDate.ifBlank { null },
                        to = cfg.toDate.ifBlank { null },
                        partyTypeOverride = cfg.partyTypeOverride,
                        contactId = cfg.contactId,
                        asOfDate = cfg.asOfDate.ifBlank { null },
                        noteType = cfg.noteType,
                        status = cfg.status,
                        stockStatus = cfg.stockStatus,
                        nonZeroOnly = cfg.nonZeroOnly,
                        sortBy = cfg.sortBy.ifBlank { null },
                        sortDir = cfg.sortDir
                    )
                    if (res.isSuccessful && res.body() != null && res.body()!!.isNotEmpty()) {
                        val stamp = cfg.fromDate.ifBlank { cfg.asOfDate.ifBlank { "snapshot" } }
                        val rangeStamp = if (cfg.toDate.isNotBlank() && cfg.toDate != stamp) "${stamp}_to_${cfg.toDate}" else stamp
                        val filterKey = listOf(
                            cfg.contactId?.toString().orEmpty(),
                            cfg.partyTypeOverride.orEmpty(),
                            cfg.noteType,
                            cfg.status,
                            cfg.stockStatus,
                            cfg.nonZeroOnly.toString(),
                            cfg.sortBy,
                            cfg.sortDir
                        ).joinToString("|").hashCode().toUInt().toString(16)
                        val safeName = "${report.id}_${rangeStamp}_${filterKey}.pdf"
                        val filePath = container.pdfStorage.writeTempPdf("reports", safeName, res.body()!!)
                        if (!filePath.isNullOrBlank()) {
                            onNavigateToPdfViewer(
                                filePath,
                                report.title,
                                buildPreviewSubtitle(cfg),
                                report.id,
                                cfg.fromDate,
                                cfg.toDate
                            )
                        } else {
                            container.feedbackDriver.showToast("Could not write generated PDF to storage.", isError = true)
                        }
                    } else {
                        container.feedbackDriver.showToast(extractApiError(res.errorBodyText(), "Failed to generate ${report.title}"), isError = true)
                    }
                } catch (e: Exception) {
                    container.feedbackDriver.showToast(
                        com.digitalchopda.shared.util.humanizeUserError(e.message, "Could not generate report. Check your internet connection."),
                        isError = true
                    )
                } finally {
                    isGenerating = false
                }
            }
        }
    }

    fun generateAndDownloadExport() {
        val cfg = resolveActiveConfig() ?: return
        guardPlanAction {
            ReportFilterSessionStore.put(report.id, cfg)
            scope.launch {
                isGenerating = true
                generatingLabel = "Exporting ${report.exportExtension.uppercase()}..."
                try {
                    val res = container.apiService.downloadCatalogReport(
                        reportId = report.id,
                        format = report.exportFormat,
                        from = cfg.fromDate.ifBlank { null },
                        to = cfg.toDate.ifBlank { null },
                        partyTypeOverride = cfg.partyTypeOverride,
                        contactId = cfg.contactId,
                        asOfDate = cfg.asOfDate.ifBlank { null },
                        noteType = cfg.noteType,
                        status = cfg.status,
                        stockStatus = cfg.stockStatus,
                        nonZeroOnly = cfg.nonZeroOnly,
                        sortBy = cfg.sortBy.ifBlank { null },
                        sortDir = cfg.sortDir
                    )
                    if (res.isSuccessful && res.body() != null && res.body()!!.isNotEmpty()) {
                        val stamp = cfg.fromDate.ifBlank { cfg.asOfDate.ifBlank { "snapshot" } }
                        val rangeStamp = if (cfg.toDate.isNotBlank() && cfg.toDate != stamp) "${stamp}_to_${cfg.toDate}" else stamp
                        val filterKey = listOf(
                            cfg.contactId?.toString().orEmpty(),
                            cfg.partyTypeOverride.orEmpty(),
                            cfg.noteType,
                            cfg.status,
                            cfg.stockStatus,
                            cfg.nonZeroOnly.toString(),
                            cfg.sortBy,
                            cfg.sortDir
                        ).joinToString("|").hashCode().toUInt().toString(16)
                        val fileName = "${report.id}_${rangeStamp}_${filterKey}.${report.exportExtension}"
                        val saved = ReportExportHelper.saveAndShareBytes(
                            pdfStorage = container.pdfStorage,
                            shareLauncher = container.shareLauncher,
                            filename = fileName,
                            mimeType = report.exportMime,
                            bytes = res.body()!!,
                            title = "Export ${report.title}"
                        )
                        if (saved != null) {
                            container.feedbackDriver.showToast("Exported $fileName ✓")
                        }
                    } else {
                        container.feedbackDriver.showToast(extractApiError(res.errorBodyText(), "Failed to export ${report.title}"), isError = true)
                    }
                } catch (e: Exception) {
                    container.feedbackDriver.showToast(
                        com.digitalchopda.shared.util.humanizeUserError(e.message, "Could not export report. Check your internet connection."),
                        isError = true
                    )
                } finally {
                    isGenerating = false
                }
            }
        }
    }

    val (_, _, livePeriodPreview) = remember(selectedFy, selectedPreset, customFromDate, customToDate) {
        computeDashboardPeriodRange(selectedFy, selectedPreset, customFromDate, customToDate)
    }

    Scaffold(
        containerColor = DeepObsidianCanvas,
        topBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = report.title,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = DarkNavy
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = report.group.localizedTitle(strings),
                                style = MaterialTheme.typography.bodySmall.copy(color = TextSubtle)
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = strings.backLabel,
                                tint = DarkNavy
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MidnightCardSurface)
                )
                HorizontalDivider(color = BorderStrokeLight, thickness = 0.7.dp)
            }
        },
        bottomBar = {
            Surface(
                color = MidnightCardSurface,
                shadowElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ChopdaPrimaryButton(
                        text = if (report.supportsPdf) strings.generateReportBtn else "${strings.generateAndDownloadLabel} ${report.exportExtension.uppercase()}",
                        enabled = !isGenerating,
                        onClick = {
                            if (report.supportsPdf) generateAndViewPdf() else generateAndDownloadExport()
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (report.supportsPdf) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(ElevatedSlate)
                                    .border(1.dp, BorderStrokeDark, RoundedCornerShape(10.dp))
                                    .clickable(enabled = !isGenerating) { generateAndDownloadExport() },
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Default.Download, contentDescription = null, tint = BrandPrimaryBlue, modifier = Modifier.size(16.dp))
                                    Text(strings.exportExcelLabel, style = MaterialTheme.typography.labelLarge.copy(color = DarkNavy, fontWeight = FontWeight.SemiBold))
                                }
                            }
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(EmeraldJamaBg)
                                .border(1.dp, EmeraldJamaBorder, RoundedCornerShape(10.dp))
                                .clickable(enabled = !isGenerating) {
                                    if (resolveActiveConfig() != null) {
                                        guardPlanAction { showCaShareDialog = true }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, tint = EmeraldJama, modifier = Modifier.size(16.dp))
                                Text(strings.sendToCaLabel, style = MaterialTheme.typography.labelLarge.copy(color = EmeraldJama, fontWeight = FontWeight.Bold))
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Text(
                        text = report.subtitle,
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextSubtle)
                    )
                }

                // 1. Timeline / Period Customization Card
                item {
                    ChopdaCard(contentPadding = PaddingValues(14.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.DateRange, contentDescription = null, tint = BrandPrimaryBlue, modifier = Modifier.size(18.dp))
                                Text(
                                    text = when (report.dateMode) {
                                        ReportDateMode.PERIOD -> strings.financialYearAndPeriodLabel
                                        ReportDateMode.AS_OF_DATE -> strings.asOfDateLabel
                                        ReportDateMode.LIVE_SNAPSHOT -> strings.snapshotScopeLabel
                                    },
                                    style = MaterialTheme.typography.titleSmall.copy(color = DarkNavy, fontWeight = FontWeight.Bold)
                                )
                            }

                            when (report.dateMode) {
                                ReportDateMode.PERIOD -> {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        AVAILABLE_FINANCIAL_YEARS.forEach { fy ->
                                            val active = selectedFy == fy
                                            OptionChip(
                                                label = "FY $fy",
                                                selected = active,
                                                modifier = Modifier.weight(1f),
                                                onClick = {
                                                    selectedFy = fy
                                                    if (fy != AVAILABLE_FINANCIAL_YEARS.first() && (selectedPreset == ReportPeriodPreset.CURRENT_MONTH || selectedPreset == ReportPeriodPreset.LAST_MONTH)) {
                                                        selectedPreset = ReportPeriodPreset.FULL_FY
                                                    }
                                                }
                                            )
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf(ReportPeriodPreset.Q1, ReportPeriodPreset.Q2, ReportPeriodPreset.Q3, ReportPeriodPreset.Q4).forEach { q ->
                                            OptionChip(
                                                label = q.label,
                                                selected = selectedPreset == q,
                                                modifier = Modifier.weight(1f),
                                                onClick = { selectedPreset = q; dateError = null }
                                            )
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf(ReportPeriodPreset.CURRENT_MONTH, ReportPeriodPreset.LAST_MONTH).forEach { p ->
                                            OptionChip(
                                                label = if (p == ReportPeriodPreset.CURRENT_MONTH) strings.periodCurrentMonth else strings.periodLastMonth,
                                                selected = selectedPreset == p,
                                                modifier = Modifier.weight(1f),
                                                onClick = { selectedFy = AVAILABLE_FINANCIAL_YEARS.first(); selectedPreset = p; dateError = null }
                                            )
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf(ReportPeriodPreset.FULL_FY, ReportPeriodPreset.CUSTOM).forEach { p ->
                                            OptionChip(
                                                label = if (p == ReportPeriodPreset.CUSTOM) strings.periodCustomRange else strings.periodFullFy,
                                                selected = selectedPreset == p,
                                                modifier = Modifier.weight(1f),
                                                onClick = {
                                                    if (p == ReportPeriodPreset.CUSTOM && (customFromDate.isBlank() || customToDate.isBlank())) {
                                                        val (s, e, _) = computeDashboardPeriodRange(selectedFy, selectedPreset, customFromDate, customToDate)
                                                        customFromDate = s
                                                        customToDate = e
                                                    }
                                                    selectedPreset = p
                                                    dateError = null
                                                }
                                            )
                                        }
                                    }

                                    if (selectedPreset == ReportPeriodPreset.CUSTOM) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedTextField(
                                                value = customFromDate,
                                                onValueChange = { customFromDate = it.trim(); dateError = null },
                                                label = { Text("From (YYYY-MM-DD)") },
                                                singleLine = true,
                                                modifier = Modifier.weight(1f)
                                            )
                                            OutlinedTextField(
                                                value = customToDate,
                                                onValueChange = { customToDate = it.trim(); dateError = null },
                                                label = { Text("To (YYYY-MM-DD)") },
                                                singleLine = true,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    } else {
                                        val (resolvedFrom, resolvedTo, _) = computeDashboardPeriodRange(selectedFy, selectedPreset, customFromDate, customToDate)
                                        Text(
                                            text = "$livePeriodPreview ($resolvedFrom to $resolvedTo)",
                                            style = MaterialTheme.typography.bodySmall.copy(color = BrandPrimaryBlue, fontWeight = FontWeight.SemiBold)
                                        )
                                    }
                                }

                                ReportDateMode.AS_OF_DATE -> {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        AsOfDatePreset.entries.forEach { p ->
                                            val lbl = when (p) {
                                                AsOfDatePreset.TODAY -> strings.asOfToday
                                                AsOfDatePreset.LAST_MONTH_END -> strings.asOfLastMonthEnd
                                                AsOfDatePreset.CUSTOM -> strings.asOfCustomDate
                                            }
                                            OptionChip(
                                                label = lbl,
                                                selected = selectedAsOfPreset == p,
                                                modifier = Modifier.weight(1f),
                                                onClick = { selectedAsOfPreset = p; dateError = null }
                                            )
                                        }
                                    }
                                    if (selectedAsOfPreset == AsOfDatePreset.CUSTOM) {
                                        OutlinedTextField(
                                            value = customAsOfDate,
                                            onValueChange = { customAsOfDate = it.trim(); dateError = null },
                                            label = { Text("As-Of Date (YYYY-MM-DD)") },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }

                                ReportDateMode.LIVE_SNAPSHOT -> {
                                    Text(
                                        text = "Real-time closing stock snapshot as of ${platformFormatDate(currentEpochMillis(), "dd MMM yyyy")}.",
                                        style = MaterialTheme.typography.bodySmall.copy(color = BrandPrimaryBlue, fontWeight = FontWeight.Medium)
                                    )
                                }
                            }

                            if (dateError != null) {
                                Text(dateError!!, color = RubyUdhar, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }

                // 2. Party Filter (Only where backend supports Party / Customer / Supplier filtering!)
                if (report.partyFilterMode != PartyFilterMode.NONE) {
                    item {
                        ChopdaCard(contentPadding = PaddingValues(14.dp)) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Default.Person, contentDescription = null, tint = BrandPrimaryBlue, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = when (report.partyFilterMode) {
                                            PartyFilterMode.CUSTOMER -> "Filter by Customer"
                                            PartyFilterMode.SUPPLIER -> "Filter by Supplier"
                                            PartyFilterMode.PARTY_TYPE_TOGGLE -> "Party & Balance Scope"
                                            PartyFilterMode.NONE -> ""
                                        },
                                        style = MaterialTheme.typography.titleSmall.copy(color = DarkNavy, fontWeight = FontWeight.Bold)
                                    )
                                }

                                if (report.partyFilterMode == PartyFilterMode.CUSTOMER || report.partyFilterMode == PartyFilterMode.SUPPLIER) {
                                    val defaultAllLabel = if (report.partyFilterMode == PartyFilterMode.SUPPLIER) "All Suppliers" else "All Customers"
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(ElevatedSlate)
                                            .border(1.dp, BorderStrokeDark, RoundedCornerShape(10.dp))
                                            .clickable { showPartyPicker = true }
                                            .padding(horizontal = 12.dp, vertical = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = selectedParty?.name ?: defaultAllLabel,
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    color = DarkNavy,
                                                    fontWeight = if (selectedParty != null) FontWeight.Bold else FontWeight.Medium
                                                )
                                            )
                                            if (selectedParty != null && selectedParty!!.phone.isNotBlank()) {
                                                Text(
                                                    text = selectedParty!!.phone,
                                                    style = MaterialTheme.typography.bodySmall.copy(color = TextSubtle)
                                                )
                                            }
                                        }
                                        if (selectedParty != null) {
                                            Text(
                                                text = strings.clearLabel,
                                                style = MaterialTheme.typography.labelSmall.copy(color = RubyUdhar, fontWeight = FontWeight.Bold),
                                                modifier = Modifier.clickable { selectedParty = null }.padding(4.dp)
                                            )
                                        } else {
                                            Text(
                                                text = if (isLoadingParties) strings.loadingLabel else strings.selectLabel,
                                                style = MaterialTheme.typography.labelSmall.copy(color = BrandPrimaryBlue, fontWeight = FontWeight.Bold)
                                            )
                                        }
                                    }
                                } else if (report.partyFilterMode == PartyFilterMode.PARTY_TYPE_TOGGLE) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf("all" to strings.filterAll, "customer" to strings.filterCustomers, "supplier" to strings.filterSuppliers).forEach { (k, lbl) ->
                                            OptionChip(
                                                label = lbl,
                                                selected = partyTypeToggle == k,
                                                modifier = Modifier.weight(1f),
                                                onClick = { partyTypeToggle = k }
                                            )
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf(false to "All Balances", true to "Non-Zero / Due Only").forEach { (nz, lbl) ->
                                            OptionChip(
                                                label = lbl,
                                                selected = nonZeroOnly == nz,
                                                modifier = Modifier.weight(1f),
                                                onClick = { nonZeroOnly = nz }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. Domain-Specific Filters (Note Type / Quotation Status / Stock Status)
                if (report.supportsNoteTypeFilter || report.supportsQuoteStatusFilter || report.supportsStockStatusFilter) {
                    item {
                        ChopdaCard(contentPadding = PaddingValues(14.dp)) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Default.Tune, contentDescription = null, tint = BrandPrimaryBlue, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = when {
                                            report.supportsNoteTypeFilter -> "Return Note Type"
                                            report.supportsQuoteStatusFilter -> "Quotation Status"
                                            else -> "Stock Level Filter"
                                        },
                                        style = MaterialTheme.typography.titleSmall.copy(color = DarkNavy, fontWeight = FontWeight.Bold)
                                    )
                                }

                                if (report.supportsNoteTypeFilter) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf("all" to "All Notes", "credit" to "Credit Notes", "debit" to "Debit Notes").forEach { (k, lbl) ->
                                            OptionChip(label = lbl, selected = noteTypeFilter == k, modifier = Modifier.weight(1f)) {
                                                noteTypeFilter = k
                                            }
                                        }
                                    }
                                }

                                if (report.supportsQuoteStatusFilter) {
                                    Row(
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        listOf(
                                            "all" to "All",
                                            "draft" to "Draft",
                                            "sent" to "Sent",
                                            "accepted" to "Accepted",
                                            "declined" to "Declined",
                                            "converted" to "Converted",
                                            "expired" to "Expired"
                                        ).forEach { (k, lbl) ->
                                            OptionChip(label = lbl, selected = quoteStatusFilter == k) {
                                                quoteStatusFilter = k
                                            }
                                        }
                                    }
                                }

                                if (report.supportsStockStatusFilter) {
                                    Row(
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        listOf(
                                            "ALL" to "All Stock",
                                            "IN_STOCK" to "In Stock",
                                            "LOW_STOCK" to "Low Stock",
                                            "OUT_OF_STOCK" to "Out of Stock",
                                            "NEGATIVE_STOCK" to "Negative Stock"
                                        ).forEach { (k, lbl) ->
                                            OptionChip(label = lbl, selected = stockStatusFilter == k) {
                                                stockStatusFilter = k
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 4. Optional Sort Order (Backed by reportRuntime applyReportSort)
                if (report.sortOptions.isNotEmpty()) {
                    item {
                        ChopdaCard(contentPadding = PaddingValues(14.dp)) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = strings.sortReportRowsLabel,
                                    style = MaterialTheme.typography.titleSmall.copy(color = DarkNavy, fontWeight = FontWeight.Bold)
                                )
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OptionChip(label = strings.defaultLabel, selected = sortBy.isBlank()) {
                                        sortBy = ""
                                    }
                                    report.sortOptions.forEach { opt ->
                                        OptionChip(label = opt.label, selected = sortBy == opt.key) {
                                            sortBy = opt.key
                                        }
                                    }
                                }
                                if (sortBy.isNotBlank()) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OptionChip(label = "Highest / Newest", selected = sortDir == "desc", modifier = Modifier.weight(1f)) {
                                            sortDir = "desc"
                                        }
                                        OptionChip(label = "Lowest / A-Z", selected = sortDir == "asc", modifier = Modifier.weight(1f)) {
                                            sortDir = "asc"
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            ChopdaDocumentProgressOverlay(
                visible = isGenerating,
                docBadge = "REPORT",
                title = generatingLabel,
                subtitle = livePeriodPreview
            )
        }
    }

    if (showPartyPicker) {
        PartyPickerDialog(
            title = if (report.partyFilterMode == PartyFilterMode.SUPPLIER) "Select Supplier" else "Select Customer",
            allLabel = if (report.partyFilterMode == PartyFilterMode.SUPPLIER) "All Suppliers" else "All Customers",
            parties = partyChoices,
            isLoading = isLoadingParties,
            onSelect = { choice ->
                selectedParty = choice
                showPartyPicker = false
            },
            onDismiss = { showPartyPicker = false }
        )
    }

    if (showCaShareDialog) {
        val cfg = resolveActiveConfig()
        if (cfg != null) {
            ShareReportToCaDialog(
                report = report,
                filterConfig = cfg,
                onDismiss = { showCaShareDialog = false },
                onShareSuccess = { msg ->
                    showCaShareDialog = false
                    container.feedbackDriver.showToast(msg)
                },
                onShareError = { msg ->
                    container.feedbackDriver.showToast(msg, isError = true)
                }
            )
        }
    }

    if (showStarterExportLock) {
        PlanFeatureLockedDialog(
            onDismissRequest = { showStarterExportLock = false },
            featureName = "GST, CA Bundle & Audit Reports",
            requiredPlan = "GROWTH PRO",
            description = "Generate & export all 30 PDF/Excel reports, GSTR-1/2/3B JSON returns, CA ZIP bundles, and direct CA WhatsApp sharing with Growth Pro.",
            onUpgradeClick = {
                showStarterExportLock = false
                showSubscriptionDialog = true
            }
        )
    }

    SubscriptionPlansDialog(
        isOpen = showSubscriptionDialog,
        currentPlanTier = activePlanTier,
        firmName = activeFirmName,
        onDismissRequest = { showSubscriptionDialog = false }
    )
}

@Composable
private fun OptionChip(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) BrandPrimaryBlue else ElevatedSlate)
            .border(1.dp, if (selected) BrandPrimaryBlue else BorderStrokeDark, RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = if (selected) Color.White else DarkNavy,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun PartyPickerDialog(
    title: String,
    allLabel: String,
    parties: List<PartyFilterChoice>,
    isLoading: Boolean,
    onSelect: (PartyFilterChoice?) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    var search by remember { mutableStateOf("") }
    val filtered = remember(search, parties) {
        val q = search.trim().lowercase()
        if (q.isBlank()) parties else parties.filter {
            it.name.lowercase().contains(q) || it.phone.contains(q) || it.gstin.lowercase().contains(q)
        }
    }

    ChopdaModalDialog(
        onDismissRequest = onDismiss,
        title = title,
        subtitle = "${parties.size} synced parties available",
        icon = Icons.Default.Person,
        iconTint = BrandPrimaryBlue,
        widthFraction = 0.94f
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search name, phone or GSTIN...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                trailingIcon = {
                    if (search.isNotEmpty()) {
                        IconButton(onClick = { search = "" }) {
                            Icon(Icons.Default.Close, contentDescription = strings.clearLabel, modifier = Modifier.size(16.dp))
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (isLoading && parties.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = BrandPrimaryBlue)
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 320.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(BrandPrimaryBlue.copy(alpha = 0.08f))
                            .clickable { onSelect(null) }
                            .padding(horizontal = 12.dp, vertical = 11.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(allLabel, style = MaterialTheme.typography.bodyMedium.copy(color = BrandPrimaryBlue, fontWeight = FontWeight.Bold))
                        Text(strings.resetLabel, style = MaterialTheme.typography.labelSmall.copy(color = BrandPrimaryBlue))
                    }
                }
                items(filtered, key = { "${it.partyType}_${it.id}" }) { party ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(ElevatedSlate)
                            .clickable { onSelect(party) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(party.name, style = MaterialTheme.typography.bodyMedium.copy(color = TextWhite, fontWeight = FontWeight.SemiBold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            if (party.phone.isNotBlank() || party.gstin.isNotBlank()) {
                                Text(
                                    text = listOfNotNull(party.phone.takeIf { it.isNotBlank() }, party.gstin.takeIf { it.isNotBlank() }).joinToString(" • "),
                                    style = MaterialTheme.typography.labelSmall.copy(color = TextSubtle),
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
