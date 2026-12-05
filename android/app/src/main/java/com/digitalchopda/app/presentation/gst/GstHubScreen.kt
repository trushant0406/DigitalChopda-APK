package com.digitalchopda.app.presentation.gst

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FindInPage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalchopda.app.core.designsystem.BorderStrokeDark
import com.digitalchopda.app.core.designsystem.BorderStrokeLight
import com.digitalchopda.app.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.app.core.designsystem.ChopdaCard
import com.digitalchopda.app.core.designsystem.ChopdaModalDialog
import com.digitalchopda.app.core.designsystem.ChopdaPrimaryButton
import com.digitalchopda.app.core.designsystem.DarkNavy
import com.digitalchopda.app.core.designsystem.DeepObsidianCanvas
import com.digitalchopda.app.core.designsystem.ElevatedSlate
import com.digitalchopda.app.core.designsystem.EmeraldJama
import com.digitalchopda.app.core.designsystem.MidnightCardSurface
import com.digitalchopda.app.core.designsystem.RubyUdhar
import com.digitalchopda.app.core.designsystem.StatusPill
import com.digitalchopda.app.core.designsystem.TextMuted
import com.digitalchopda.app.core.designsystem.TextSubtle
import com.digitalchopda.app.core.designsystem.TextWhite
import com.digitalchopda.app.core.designsystem.WarningAmber
import com.digitalchopda.app.core.designsystem.bouncyClick
import com.digitalchopda.app.core.localization.LocalAppStrings
import com.digitalchopda.app.core.network.GstReportData

import androidx.compose.material.icons.filled.Warning
import com.digitalchopda.app.core.document.ReportExportHelper
import com.digitalchopda.app.core.network.ApiPreFilingAnomalyDto
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GstHubScreen(
    activeCompanyGstin: String = "",
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val strings = LocalAppStrings.current
    var selectedPeriod by remember { mutableStateOf("October 2026") }
    var reportData by remember {
        mutableStateOf(
            GstReportData(
                period = "October 2026",
                totalInwardTaxLiability = 0.0,
                totalOutwardTaxLiability = 0.0,
                inputTaxCredit = 0.0,
                netGstPayable = 0.0,
                gstr1Status = "NIL SALES",
                gstr3bStatus = "NIL LIABILITY",
                gstr2bStatus = "NO INWARD BILLS"
            )
        )
    }

    var showRateCalcDialog by remember { mutableStateOf(false) }
    var showHsnDirectoryDialog by remember { mutableStateOf(false) }
    var showAnomalySheet by remember { mutableStateOf(false) }
    var showAllReportsSheet by remember { mutableStateOf(false) }
    var showSubscriptionDialog by remember { mutableStateOf(false) }
    var showStarterExportLock by remember { mutableStateOf(false) }
    var activeFirmName by remember { mutableStateOf("Firm") }
    var activePlanTier by remember { mutableStateOf("PRO") }
    var isPlanExpired by remember { mutableStateOf(false) }
    var pendingSyncInvoicesCount by remember { mutableStateOf(0) }
    var anomaliesList by remember { mutableStateOf<List<ApiPreFilingAnomalyDto>>(emptyList()) }
    var isCheckingAnomalies by remember { mutableStateOf(false) }

    suspend fun loadGstData() {
        val app = context.applicationContext as? com.digitalchopda.app.DigitalChopdaApplication
        try {
            val db = app?.database
            val activeCompany = app?.companyRepository?.getActiveCompany()
            if (activeCompany != null) {
                activeFirmName = activeCompany.firmName
                activePlanTier = activeCompany.plan
                isPlanExpired = activeCompany.isExpired
            }
            if (db != null && activeCompany != null) {
                val invoices = db.invoiceDao().getAllInvoicesSync(activeCompany.id)
                val purchases = db.purchaseDao().getAllPurchasesSync(activeCompany.id)

                val totalCgst = invoices.sumOf { it.cgst }
                val totalSgst = invoices.sumOf { it.sgst }
                val totalIgst = invoices.sumOf { it.igst }
                val totalOutward = totalCgst + totalSgst + totalIgst
                val totalInwardItc = purchases.sumOf { it.taxAmount }
                val netPayable = maxOf(0.0, totalOutward - totalInwardItc)
                val totalInv = invoices.size
                pendingSyncInvoicesCount = invoices.count { !it.syncStatus.equals("SYNCED", ignoreCase = true) }
                val b2b = invoices.count { it.customerName.contains("Enterprise", ignoreCase = true) || it.customerName.contains("LLP", ignoreCase = true) || it.customerName.contains("Ltd", ignoreCase = true) }
                val b2c = maxOf(0, totalInv - b2b)

                reportData = GstReportData(
                    period = selectedPeriod,
                    totalInwardTaxLiability = totalInwardItc,
                    totalOutwardTaxLiability = totalOutward,
                    inputTaxCredit = totalInwardItc,
                    netGstPayable = netPayable,
                    gstr1Status = if (invoices.isNotEmpty()) "READY TO FILE ($totalInv Invoices)" else "NIL SALES",
                    gstr3bStatus = if (netPayable > 0.0) "PENDING (₹${String.format(java.util.Locale.US, "%.0f", netPayable)} Due)" else "NIL LIABILITY",
                    gstr2bStatus = if (purchases.isNotEmpty()) "MATCHED (${purchases.size} Purchase Bills)" else "NO INWARD BILLS",
                    b2bCount = b2b,
                    b2cCount = b2c,
                    totalInvoices = totalInv
                )
            }
        } catch (_: Exception) {
            // Keep current calculated values
        }
        try {
            val api = app?.apiService
            if (api != null) {
                val gstRes = api.getGstSummary()
                if (gstRes.isSuccessful && gstRes.body() != null) {
                    val s = gstRes.body()!!
                    val outwardTax = s.outwardSupplies?.totalOutwardTax ?: s.totalOutwardTaxLiability
                    val itcTotal = s.inwardSupplies?.eligibleItc?.total ?: s.inputTaxCredit
                    val cashNet = s.rule88aSetoff?.cashPayable?.total ?: s.netGstPayable.takeIf { it > 0.0 } ?: maxOf(0.0, outwardTax - itcTotal)
                    val invCount = s.outwardSupplies?.invoicesCount ?: reportData.totalInvoices
                    val purCount = s.inwardSupplies?.purchasesCount ?: 0
                    val b2bSrv = s.outwardSupplies?.classification?.b2bCount ?: s.b2bCount
                    val b2cSrv = maxOf(0, invCount - b2bSrv)
                    val srvPeriod = s.period?.label?.takeIf { it.isNotBlank() } ?: selectedPeriod
                    reportData = GstReportData(
                        period = srvPeriod,
                        totalInwardTaxLiability = s.inwardSupplies?.eligibleItc?.total ?: s.totalInwardTaxLiability,
                        totalOutwardTaxLiability = outwardTax,
                        inputTaxCredit = itcTotal,
                        netGstPayable = cashNet,
                        gstr1Status = s.gstr1Status ?: if (invCount > 0) "READY TO FILE ($invCount Invoices)" else "NIL SALES",
                        gstr3bStatus = s.gstr3bStatus ?: if (cashNet > 0.0) "PENDING (₹${String.format(java.util.Locale.US, "%.0f", cashNet)} Due)" else "NIL LIABILITY",
                        gstr2bStatus = s.gstr2bStatus ?: if (purCount > 0) "MATCHED ($purCount Purchase Bills)" else "NO INWARD BILLS",
                        b2bCount = b2bSrv,
                        b2cCount = b2cSrv,
                        totalInvoices = invCount
                    )
                }
                val anomRes = api.getPreFilingAnomalies()
                if (anomRes.isSuccessful && anomRes.body() != null) {
                    anomaliesList = anomRes.body()!!
                }
            }
        } catch (_: Exception) {}
    }

    LaunchedEffect(selectedPeriod) {
        loadGstData()
    }

    LaunchedEffect(Unit) {
        com.digitalchopda.app.core.network.SyncCoordinator.events.collect { event ->
            when (event.entity) {
                "orders", "invoices", "purchases", "credit_notes", "debit_notes", "businesses" -> {
                    loadGstData()
                }
            }
        }
    }

    Scaffold(
        containerColor = DeepObsidianCanvas,
        topBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "GST Filing & CA Reports",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DarkNavy
                                )
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "GSTIN: ${activeCompanyGstin.ifBlank { "Unregistered" }}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = TextSubtle,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 11.sp
                                    )
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(com.digitalchopda.app.core.designsystem.EmeraldJamaBg)
                                        .border(0.6.dp, com.digitalchopda.app.core.designsystem.EmeraldJamaBorder, RoundedCornerShape(6.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(5.dp)
                                                .clip(CircleShape)
                                                .background(com.digitalchopda.app.core.designsystem.EmeraldJamaInk)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (activeCompanyGstin.isNotBlank()) "GST Ready" else "Unregistered",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = com.digitalchopda.app.core.designsystem.EmeraldJamaInk,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                }
                            }
                        }

                        val activePeriodLabel = remember {
                            val cal = java.util.Calendar.getInstance()
                            val m = cal.get(java.util.Calendar.MONTH)
                            val yr = cal.get(java.util.Calendar.YEAR) % 100
                            val q = when (m) {
                                in 3..5 -> "Q1"
                                in 6..8 -> "Q2"
                                in 9..11 -> "Q3"
                                else -> "Q4"
                            }
                            val fyStart = if (m >= 3) yr else yr - 1
                            val fyStr = "%02d-%02d".format(fyStart, fyStart + 1)
                            val monthName = java.text.SimpleDateFormat("MMM yyyy", java.util.Locale.ENGLISH).format(cal.time)
                            "$q FY $fyStr | $monthName"
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(ElevatedSlate)
                                .border(1.dp, BorderStrokeDark, RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = activePeriodLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = com.digitalchopda.app.core.designsystem.TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = DarkNavy
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MidnightCardSurface
                )
            )
            HorizontalDivider(color = BorderStrokeDark, thickness = 0.8.dp)
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 14.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Split Tax Summary Card
            item {
                ChopdaCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 14.dp,
                    borderColor = BorderStrokeDark,
                    backgroundColor = MidnightCardSurface
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left Column: Estimated GST Payable
                        Column(modifier = Modifier.weight(1.1f)) {
                            Text(
                                text = "Estimated GST Payable",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = TextSubtle,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 11.sp
                                )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "₹ %.0f".format(reportData.netGstPayable),
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    color = RubyUdhar,
                                    fontSize = 26.sp
                                )
                            )
                        }

                        // Subtle vertical divider line
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(46.dp)
                                .background(BorderStrokeDark)
                        )
                        Spacer(modifier = Modifier.width(12.dp))

                        // Right Column: Outward Tax & Input Credit (ITC)
                        Column(
                            modifier = Modifier.weight(1.1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Outward Tax:",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = TextSubtle,
                                        fontSize = 12.sp
                                    )
                                )
                                Text(
                                    text = "₹ %.0f".format(reportData.totalOutwardTaxLiability),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = DarkNavy,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Input Credit (ITC):",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = TextSubtle,
                                        fontSize = 12.sp
                                    )
                                )
                                Text(
                                    text = "₹ %.0f".format(reportData.inputTaxCredit),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = EmeraldJama,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = BorderStrokeDark, thickness = 1.dp)

                    // Bottom inside card: Clean outlined [📤 Export] button
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                when {
                                    isPlanExpired -> {
                                        showSubscriptionDialog = true
                                        return@clickable
                                    }
                                    com.digitalchopda.app.core.designsystem.PlanFeatureGate.isStarterPlan(activePlanTier, isPlanExpired) -> {
                                        showStarterExportLock = true
                                        return@clickable
                                    }
                                }
                                scope.launch {
                                    Toast.makeText(context, "Exporting GSTR-1 Excel for CA...", Toast.LENGTH_SHORT).show()
                                    try {
                                        val api = (context.applicationContext as? com.digitalchopda.app.DigitalChopdaApplication)?.apiService
                                        if (api != null) {
                                            val res = api.downloadGstr1Excel()
                                            if (res.isSuccessful && res.body() != null) {
                                                ReportExportHelper.saveAndShare(
                                                    context = context,
                                                    body = res.body()!!,
                                                    filename = "GSTR1_${reportData.period.replace(" ", "_")}.xlsx",
                                                    mimeType = ReportExportHelper.MIME_EXCEL,
                                                    chooserTitle = "Share GSTR-1 Excel with CA"
                                                )
                                                return@launch
                                            }
                                            if (res.code() == 402 || res.code() == 403) {
                                                val errRaw = try { res.errorBody()?.string() } catch (_: Exception) { null }
                                                val errMsg = errRaw?.let {
                                                    try { org.json.JSONObject(it).optString("error").takeIf { s -> s.isNotBlank() } } catch (_: Exception) { null }
                                                } ?: "CA/GST Excel export requires an active Growth Pro workspace plan."
                                                Toast.makeText(context, errMsg, Toast.LENGTH_LONG).show()
                                                showSubscriptionDialog = true
                                                return@launch
                                            }
                                        }
                                        val summaryText = buildString {
                                            appendLine("DigitalChopda GST & CA Summary (${reportData.period})")
                                            appendLine("Total Invoices: ${reportData.totalInvoices}")
                                            appendLine("Outward Tax Liability: ₹${String.format(java.util.Locale.US, "%.2f", reportData.totalOutwardTaxLiability)}")
                                            appendLine("Eligible ITC Claimable: ₹${String.format(java.util.Locale.US, "%.2f", reportData.inputTaxCredit)}")
                                            appendLine("Net Cash Payable: ₹${String.format(java.util.Locale.US, "%.2f", reportData.netGstPayable)}")
                                            appendLine("GSTR-1 Status: ${reportData.gstr1Status}")
                                            append("GSTR-3B Status: ${reportData.gstr3bStatus}")
                                        }
                                        val fallbackFile = ReportExportHelper.writeTextToFile(
                                            context,
                                            summaryText,
                                            "GST_Summary_${reportData.period.replace(" ", "_")}.txt"
                                        )
                                        ReportExportHelper.launchShare(context, fallbackFile, "text/plain", chooserTitle = "Share CA Summary")
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Export failed: ${e.message}", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                            .padding(vertical = 11.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = null,
                                tint = BrandPrimaryBlue,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "📤 Export GSTR-1 Excel",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = BrandPrimaryBlue,
                                    fontSize = 13.sp
                                )
                            )
                        }
                    }

                    HorizontalDivider(color = BorderStrokeDark, thickness = 0.8.dp)

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showAllReportsSheet = true }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "📊 All 12 CA, GSTR & Audit Exports ›",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = EmeraldJama,
                                fontSize = 12.5.sp
                            )
                        )
                    }
                }
            }

            // GST Pre-Filing Anomaly & Health Check
            item {
                ChopdaCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 14.dp,
                    borderColor = if (anomaliesList.isEmpty()) EmeraldJama.copy(alpha = 0.35f) else RubyUdhar.copy(alpha = 0.35f),
                    backgroundColor = if (anomaliesList.isEmpty()) EmeraldJama.copy(alpha = 0.05f) else RubyUdhar.copy(alpha = 0.05f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(if (anomaliesList.isEmpty()) EmeraldJama.copy(alpha = 0.15f) else RubyUdhar.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (anomaliesList.isEmpty()) Icons.Default.CheckCircle else Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = if (anomaliesList.isEmpty()) EmeraldJama else RubyUdhar,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "GST Pre-Filing Health Check",
                                    fontWeight = FontWeight.Bold,
                                    color = DarkNavy,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = if (anomaliesList.isEmpty()) "0 compliance anomalies detected" else "${anomaliesList.size} issues require attention",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = if (anomaliesList.isEmpty()) EmeraldJama else RubyUdhar,
                                        fontSize = 11.5.sp
                                    )
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(BrandPrimaryBlue)
                                .bouncyClick {
                                    scope.launch {
                                        isCheckingAnomalies = true
                                        try {
                                            val api = (context.applicationContext as? com.digitalchopda.app.DigitalChopdaApplication)?.apiService
                                            if (api != null) {
                                                val res = api.getPreFilingAnomalies()
                                                if (res.isSuccessful && res.body() != null) {
                                                    anomaliesList = res.body()!!
                                                }
                                            }
                                        } catch (_: Exception) {}
                                        isCheckingAnomalies = false
                                        showAnomalySheet = true
                                    }
                                }
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Inspect",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            // Tax Breakdown & Compliance Header
            item {
                Text(
                    text = "TAX LIABILITY BREAKDOWN",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TextSubtle,
                        letterSpacing = 1.2.sp,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    ),
                    modifier = Modifier.padding(start = 2.dp, top = 2.dp)
                )
            }

            // Clean Real Tax Summary Card
            item {
                ChopdaCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 14.dp,
                    borderColor = BorderStrokeDark,
                    backgroundColor = MidnightCardSurface
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Monthly Return Period",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = DarkNavy,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${reportData.period} • ${reportData.totalInvoices} Invoices Recorded",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = TextSubtle,
                                        fontSize = 12.sp
                                    )
                                )
                            }
                            StatusPill(
                                text = "RECONCILED",
                                textColor = EmeraldJama,
                                backgroundColor = EmeraldJama.copy(alpha = 0.12f)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Tax Component Breakdown
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(ElevatedSlate)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Total Outward Tax (Output GST)", style = MaterialTheme.typography.bodySmall.copy(color = TextSubtle))
                                Text("₹ %.0f".format(reportData.totalOutwardTaxLiability), style = MaterialTheme.typography.bodySmall.copy(color = DarkNavy, fontWeight = FontWeight.Bold))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Input Tax Credit (Inward ITC)", style = MaterialTheme.typography.bodySmall.copy(color = TextSubtle))
                                Text("₹ %.0f".format(reportData.inputTaxCredit), style = MaterialTheme.typography.bodySmall.copy(color = EmeraldJama, fontWeight = FontWeight.Bold))
                            }
                            HorizontalDivider(color = BorderStrokeDark, thickness = 0.8.dp)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Net Estimated Tax Payable", style = MaterialTheme.typography.bodyMedium.copy(color = DarkNavy, fontWeight = FontWeight.Bold))
                                Text("₹ %.0f".format(reportData.netGstPayable), style = MaterialTheme.typography.bodyMedium.copy(color = RubyUdhar, fontWeight = FontWeight.Black))
                            }
                        }
                    }
                }
            }

            // Web Command Center Statutory Filing Info Card
            item {
                ChopdaCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 14.dp,
                    borderColor = BrandPrimaryBlue.copy(alpha = 0.25f),
                    backgroundColor = BrandPrimaryBlue.copy(alpha = 0.04f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(BrandPrimaryBlue.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = BrandPrimaryBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "GSTN Return Filing Notice",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = DarkNavy,
                                    fontSize = 13.5.sp
                                )
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Official GSTR-1 JSON upload & Rule 88A setoff can be filed directly from the Web Command Center at digitalchopda.in",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = TextSubtle,
                                    fontSize = 11.5.sp,
                                    lineHeight = 16.sp
                                )
                            )
                        }
                    }
                }
            }

            // Quick Tax Tools Header
            item {
                Text(
                    text = "QUICK TAX TOOLS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TextSubtle,
                        letterSpacing = 1.2.sp,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    ),
                    modifier = Modifier.padding(start = 2.dp, top = 2.dp)
                )
            }

            // 2-Column Quick Tools
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MidnightCardSurface)
                            .border(1.dp, BorderStrokeDark, RoundedCornerShape(12.dp))
                            .bouncyClick { showRateCalcDialog = true }
                            .padding(14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Calculate,
                                contentDescription = null,
                                tint = Color(0xFFE11D48), // Rose/Pink accent
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Rate Calculator",
                                color = DarkNavy,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MidnightCardSurface)
                            .border(1.dp, BorderStrokeDark, RoundedCornerShape(12.dp))
                            .bouncyClick { showHsnDirectoryDialog = true }
                            .padding(14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.FindInPage,
                                contentDescription = null,
                                tint = BrandPrimaryBlue, // Blue accent
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "HSN/SAC Finder",
                                color = DarkNavy,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }

            // Offline Sync Footer Verification Card
            item {
                ChopdaCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 12.dp,
                    borderColor = EmeraldJama.copy(alpha = 0.25f),
                    backgroundColor = EmeraldJama.copy(alpha = 0.04f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = EmeraldJama,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (pendingSyncInvoicesCount > 0) {
                                "Offline Base Sync Status: ${reportData.totalInvoices} invoices (${pendingSyncInvoicesCount} pending sync) • GSTR-1 ready for upload to digitalchopda.in"
                            } else {
                                "Offline Base Sync Status: ${reportData.totalInvoices} invoices synced • GSTR-1 ready for digitalchopda.in"
                            },
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = DarkNavy,
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.5.sp,
                                lineHeight = 16.sp
                            )
                        )
                    }
                }
            }
        }
    }

    if (showRateCalcDialog) {
        GstCalculatorDialog(onDismiss = { showRateCalcDialog = false })
    }

    if (showHsnDirectoryDialog) {
        HsnFinderDialog(onDismiss = { showHsnDirectoryDialog = false })
    }

    if (showAnomalySheet) {
        PreFilingAnomalySheet(
            anomalies = anomaliesList,
            onDismiss = { showAnomalySheet = false }
        )
    }

    if (showAllReportsSheet) {
        AllCaReportsDialog(
            isPlanExpired = isPlanExpired,
            isStarterPlan = com.digitalchopda.app.core.designsystem.PlanFeatureGate.isStarterPlan(activePlanTier, isPlanExpired),
            onPlanUpgradeRequired = {
                showAllReportsSheet = false
                if (com.digitalchopda.app.core.designsystem.PlanFeatureGate.isStarterPlan(activePlanTier, isPlanExpired)) {
                    showStarterExportLock = true
                } else {
                    showSubscriptionDialog = true
                }
            },
            onDismiss = { showAllReportsSheet = false }
        )
    }

    if (showStarterExportLock) {
        com.digitalchopda.app.core.designsystem.PlanFeatureLockedDialog(
            onDismissRequest = { showStarterExportLock = false },
            featureName = "25+ CA, GSTR JSON, Tally & Excel Exports",
            requiredPlan = "GROWTH PRO",
            description = "Exporting GSTR-1 JSON, CA Audit ZIP bundles, Tally XML, and GST Excel registers requires Growth Pro.",
            onUpgradeClick = {
                showStarterExportLock = false
                showSubscriptionDialog = true
            }
        )
    }

    com.digitalchopda.app.core.designsystem.SubscriptionPlansDialog(
        isOpen = showSubscriptionDialog,
        currentPlanTier = activePlanTier,
        firmName = activeFirmName,
        onDismissRequest = { showSubscriptionDialog = false }
    )
}

@Composable
fun GstCalculatorDialog(onDismiss: () -> Unit) {
    var amountStr by remember { mutableStateOf("10000") }
    var selectedRate by remember { mutableDoubleStateOf(18.0) }

    val amount = amountStr.toDoubleOrNull() ?: 0.0
    val gstAmount = amount * (selectedRate / 100.0)
    val totalAmount = amount + gstAmount

    ChopdaModalDialog(
        onDismissRequest = onDismiss,
        title = "GST Rate Calculator",
        subtitle = "Instant slab & tax breakdown",
        icon = Icons.Default.Calculate,
        iconTint = BrandPrimaryBlue,
        widthFraction = 0.94f,
        maxHeightFraction = 0.75f,
        scrollable = true,
        buttons = {
            ChopdaPrimaryButton(
                text = "DONE",
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            )
        }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = amountStr,
                onValueChange = { amountStr = it },
                label = { Text("Base Amount (₹)", color = TextSubtle) },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = ElevatedSlate,
                    unfocusedContainerColor = ElevatedSlate,
                    focusedTextColor = DarkNavy,
                    unfocusedTextColor = DarkNavy,
                    focusedBorderColor = BrandPrimaryBlue,
                    unfocusedBorderColor = BorderStrokeDark
                ),
                shape = RoundedCornerShape(10.dp)
            )

            Text(
                text = "Select GST Tax Slab",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = DarkNavy
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(5.0, 12.0, 18.0, 28.0).forEach { rate ->
                    val isSelected = selectedRate == rate
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) BrandPrimaryBlue else ElevatedSlate)
                            .border(
                                1.dp,
                                if (isSelected) BrandPrimaryBlue else BorderStrokeDark,
                                RoundedCornerShape(8.dp)
                            )
                            .clickable { selectedRate = rate }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${rate.toInt()}%",
                            color = if (isSelected) Color.White else DarkNavy,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(ElevatedSlate)
                    .border(1.dp, BorderStrokeDark, RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("GST Tax Amount (${selectedRate.toInt()}%):", color = TextSubtle, fontSize = 13.sp)
                        Text("₹ %.2f".format(gstAmount), color = BrandPrimaryBlue, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                    }
                    HorizontalDivider(color = BorderStrokeDark, thickness = 0.8.dp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total Payable (with GST):", color = DarkNavy, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                        Text("₹ %.2f".format(totalAmount), color = DarkNavy, fontWeight = FontWeight.Black, fontSize = 15.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun HsnFinderDialog(onDismiss: () -> Unit) {
    val hsnItems = listOf(
        Pair("5208", "Woven fabrics of cotton" to "GST 5%"),
        Pair("5007", "Woven fabrics of silk" to "GST 5%"),
        Pair("6204", "Women kurtis, suits & ensembles" to "GST 12%"),
        Pair("8517", "Mobile smartphones & telecom devices" to "GST 18%"),
        Pair("9983", "Information technology consulting" to "GST 18%"),
        Pair("6109", "T-shirts, singlets and other vests" to "GST 5%"),
        Pair("7113", "Articles of jewellery & parts of precious metal" to "GST 3%")
    )

    ChopdaModalDialog(
        onDismissRequest = onDismiss,
        title = "HSN / SAC Code Directory",
        subtitle = "Common trade codes & GST slabs",
        icon = Icons.Default.FindInPage,
        iconTint = BrandPrimaryBlue,
        widthFraction = 0.94f,
        maxHeightFraction = 0.78f,
        scrollable = true,
        buttons = {
            ChopdaPrimaryButton(
                text = "CLOSE",
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            )
        }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            hsnItems.forEach { (code, info) ->
                val (desc, slab) = info
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(ElevatedSlate)
                        .border(1.dp, BorderStrokeDark, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "HSN $code",
                                fontWeight = FontWeight.Bold,
                                color = DarkNavy,
                                fontSize = 13.5.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = desc,
                                color = TextSubtle,
                                fontSize = 12.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(BrandPrimaryBlue.copy(alpha = 0.12f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = slab,
                                color = BrandPrimaryBlue,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AllCaReportsDialog(
    isPlanExpired: Boolean = false,
    isStarterPlan: Boolean = false,
    onPlanUpgradeRequired: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var downloadingKey by remember { mutableStateOf<String?>(null) }
    var selectedPeriod by remember { mutableStateOf("THIS_FY") } // THIS_MONTH, THIS_FY, ALL_TIME

    val periodDates = remember(selectedPeriod) {
        val cal = java.util.Calendar.getInstance()
        val fmt = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
        val toDate = fmt.format(cal.time)
        when (selectedPeriod) {
            "THIS_MONTH" -> {
                cal.set(java.util.Calendar.DAY_OF_MONTH, 1)
                fmt.format(cal.time) to toDate
            }
            "THIS_FY" -> {
                val month = cal.get(java.util.Calendar.MONTH)
                val fyYear = if (month < java.util.Calendar.APRIL) cal.get(java.util.Calendar.YEAR) - 1 else cal.get(java.util.Calendar.YEAR)
                cal.set(fyYear, java.util.Calendar.APRIL, 1)
                fmt.format(cal.time) to toDate
            }
            else -> null to null
        }
    }

    val reportEntries = remember {
        listOf(
            Triple("ca_zip", "Full CA Audit Bundle (ZIP)", ReportExportHelper.MIME_ZIP),
            Triple("gstr1_json", "GSTR-1 Portal JSON", ReportExportHelper.MIME_JSON),
            Triple("gstr1_xlsx", "GSTR-1 Sales Excel", ReportExportHelper.MIME_EXCEL),
            Triple("gstr2_xlsx", "GSTR-2 ITC Reconciliation", ReportExportHelper.MIME_EXCEL),
            Triple("gstr3b_xlsx", "GSTR-3B Monthly Return", ReportExportHelper.MIME_EXCEL),
            Triple("hsn_xlsx", "HSN-Wise Tax Summary", ReportExportHelper.MIME_EXCEL),
            Triple("sales_xlsx", "Sales Register (Excel)", ReportExportHelper.MIME_EXCEL),
            Triple("purchases_xlsx", "Purchase Register (Excel)", ReportExportHelper.MIME_EXCEL),
            Triple("stock_xlsx", "Inventory Valuation Sheet", ReportExportHelper.MIME_EXCEL),
            Triple("parties_xlsx", "Party Balances & Khata", ReportExportHelper.MIME_EXCEL),
            Triple("daybook_xlsx", "Daily Daybook Register", ReportExportHelper.MIME_EXCEL),
            Triple("pnl_xlsx", "Profit & Loss Statement", ReportExportHelper.MIME_EXCEL),
            Triple("tally_xml", "Tally Prime XML Export", "application/xml")
        )
    }

    ChopdaModalDialog(
        onDismissRequest = onDismiss,
        title = "CA & Tax Compliance Exports",
        subtitle = "12 GST, Audit & Financial Registers",
        icon = androidx.compose.material.icons.Icons.Default.Assessment,
        iconTint = BrandPrimaryBlue,
        widthFraction = 0.94f,
        maxHeightFraction = 0.82f,
        scrollable = true,
        buttons = {
            ChopdaPrimaryButton(
                text = "DONE",
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            )
        }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("THIS_FY" to "This FY", "THIS_MONTH" to "This Month", "ALL_TIME" to "All Time").forEach { (key, label) ->
                    val isSel = selectedPeriod == key
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSel) BrandPrimaryBlue else ElevatedSlate)
                            .border(1.dp, if (isSel) BrandPrimaryBlue else BorderStrokeDark, RoundedCornerShape(10.dp))
                            .clickable { selectedPeriod = key }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = if (isSel) Color.White else TextMuted,
                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 11.5.sp
                        )
                    }
                }
            }
            reportEntries.forEach { (key, title, mime) ->
                val isBusy = downloadingKey == key
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(ElevatedSlate)
                        .border(1.dp, BorderStrokeDark, RoundedCornerShape(10.dp))
                        .clickable(enabled = downloadingKey == null) {
                            if (isPlanExpired || isStarterPlan) {
                                onPlanUpgradeRequired()
                                return@clickable
                            }
                            scope.launch {
                                downloadingKey = key
                                val api = (context.applicationContext as? com.digitalchopda.app.DigitalChopdaApplication)?.apiService
                                if (api == null) {
                                    Toast.makeText(context, "Connect online to export CA files", Toast.LENGTH_SHORT).show()
                                    downloadingKey = null
                                    return@launch
                                }
                                try {
                                    val (fromD, toD) = periodDates
                                    val (res, fname) = when (key) {
                                        "ca_zip" -> api.downloadCaBundleZip(from = fromD, to = toD) to "DigitalChopda_CA_Bundle.zip"
                                        "gstr1_json" -> api.downloadGstr1Json(from = fromD, to = toD) to "GSTR1_Portal.json"
                                        "gstr1_xlsx" -> api.downloadGstr1Excel(from = fromD, to = toD) to "GSTR1_Report.xlsx"
                                        "gstr2_xlsx" -> api.downloadGstr2Excel(from = fromD, to = toD) to "GSTR2_ITC.xlsx"
                                        "gstr3b_xlsx" -> api.downloadGstr3bExcel(from = fromD, to = toD) to "GSTR3B_Summary.xlsx"
                                        "hsn_xlsx" -> api.downloadHsnExcel(from = fromD, to = toD) to "HSN_Tax_Summary.xlsx"
                                        "sales_xlsx" -> api.downloadSalesRegister(from = fromD, to = toD) to "Sales_Register.xlsx"
                                        "purchases_xlsx" -> api.downloadPurchaseRegister(from = fromD, to = toD) to "Purchase_Register.xlsx"
                                        "stock_xlsx" -> api.downloadStockReport(from = fromD, to = toD) to "Stock_Valuation.xlsx"
                                        "parties_xlsx" -> api.downloadPartyBalances(from = fromD, to = toD) to "Party_Balances.xlsx"
                                        "daybook_xlsx" -> api.downloadDayBook(from = fromD, to = toD) to "DayBook_Register.xlsx"
                                        "tally_xml" -> api.downloadTallyXml(from = fromD, to = toD) to "DigitalChopda_Tally.xml"
                                        else -> api.downloadProfitLoss(from = fromD, to = toD) to "Profit_And_Loss.xlsx"
                                    }
                                    if (res.isSuccessful && res.body() != null) {
                                        ReportExportHelper.saveAndShare(
                                            context = context,
                                            body = res.body()!!,
                                            filename = fname,
                                            mimeType = mime,
                                            chooserTitle = "Share $title"
                                        )
                                    } else {
                                        if (res.code() == 402 || res.code() == 403) {
                                            val errRaw = try { res.errorBody()?.string() } catch (_: Exception) { null }
                                            val errMsg = errRaw?.let {
                                                try { org.json.JSONObject(it).optString("error").takeIf { s -> s.isNotBlank() } } catch (_: Exception) { null }
                                            } ?: "CA/GST report export requires an active Growth Pro workspace plan."
                                            Toast.makeText(context, errMsg, Toast.LENGTH_LONG).show()
                                            onPlanUpgradeRequired()
                                        } else {
                                            Toast.makeText(context, "Export failed (${res.code()})", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Export error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                                } finally {
                                    downloadingKey = null
                                }
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        color = DarkNavy,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = if (isBusy) "Exporting..." else "Export ›",
                        color = BrandPrimaryBlue,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}
