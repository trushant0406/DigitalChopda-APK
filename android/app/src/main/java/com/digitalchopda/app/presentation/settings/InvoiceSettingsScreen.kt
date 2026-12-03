package com.digitalchopda.app.presentation.settings

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.digitalchopda.app.core.designsystem.BorderStrokeDark
import com.digitalchopda.app.core.designsystem.BrandAccentSoft
import com.digitalchopda.app.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.app.core.designsystem.ChopdaCard
import com.digitalchopda.app.core.designsystem.DangerRed
import com.digitalchopda.app.core.designsystem.DarkNavy
import com.digitalchopda.app.core.designsystem.DeepObsidianCanvas
import com.digitalchopda.app.core.designsystem.ElevatedSlate
import com.digitalchopda.app.core.designsystem.EmeraldJama
import com.digitalchopda.app.core.designsystem.EmeraldJamaBg
import com.digitalchopda.app.core.designsystem.MidnightCardSurface
import com.digitalchopda.app.core.designsystem.StatusPill
import com.digitalchopda.app.core.designsystem.TextMuted
import com.digitalchopda.app.core.designsystem.TextSubtle
import com.digitalchopda.app.core.designsystem.bouncyClick
import com.digitalchopda.app.core.document.InvoicePdfGenerator
import com.digitalchopda.app.data.repository.CompanyRepository
import com.digitalchopda.app.domain.model.Company
import com.digitalchopda.app.domain.model.Invoice
import com.digitalchopda.app.domain.model.InvoiceStatus
import com.digitalchopda.app.domain.model.LineItem
import com.digitalchopda.app.domain.model.PaymentMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

private data class PdfTemplateSpec(
    val id: String,
    val title: String,
    val badge: String,
    val badgeColor: Color,
    val badgeBg: Color,
    val description: String,
    val accentColor: Color
)

private val PDF_TEMPLATE_SPECS = listOf(
    PdfTemplateSpec(
        id = "spreadsheet",
        title = "Spreadsheet Grid",
        badge = "Recommended",
        badgeColor = Color(0xFF3730A3),
        badgeBg = Color(0xFFEEF2FF),
        description = "Boxed GST grid with line-item HSN, rate, tax % & amount breakdown, and signature block.",
        accentColor = Color(0xFF1E293B)
    ),
    PdfTemplateSpec(
        id = "standard",
        title = "Standard Classic",
        badge = "Classic GST",
        badgeColor = BrandPrimaryBlue,
        badgeBg = BrandAccentSoft,
        description = "Traditional Indian GST format with clean borders, formal tax split columns & bank details.",
        accentColor = BrandPrimaryBlue
    ),
    PdfTemplateSpec(
        id = "modern",
        title = "Modern Accent",
        badge = "Modern",
        badgeColor = Color(0xFF047857),
        badgeBg = EmeraldJamaBg,
        description = "Contemporary layout with colored accent header, zebra item rows & UPI payment QR code.",
        accentColor = Color(0xFF0284C7)
    ),
    PdfTemplateSpec(
        id = "payments",
        title = "With Payment Allocations",
        badge = "Audit & Settlement",
        badgeColor = Color(0xFF6D28D9),
        badgeBg = Color(0xFFF3E8FF),
        description = "Comprehensive invoice format with linked payment receipts and credit note settlement ledger.",
        accentColor = Color(0xFF6D28D9)
    )
)

fun formatPdfTemplateLabel(template: String?): String = when (template?.lowercase()) {
    "standard" -> "Standard Classic"
    "modern" -> "Modern Accent"
    "payments" -> "With Payments"
    else -> "Spreadsheet Grid"
}

/**
 * Enterprise-grade, zero-clutter Invoice & PDF Customization screen matching the Web Dashboard's
 * invoice settings across 4 focused pill tabs (`PDF Format`, `Columns & Rules`, `Numbering`, `Signature & Terms`).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvoiceSettingsScreen(
    companyRepository: CompanyRepository,
    pdfGenerator: InvoicePdfGenerator,
    onNavigateBack: () -> Unit,
    onPreviewPdf: (filePath: String, customerName: String, invoiceNumber: String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val activeCompanyFlow by remember { companyRepository.getActiveCompanyFlow() }
        .collectAsStateWithLifecycle(initialValue = companyRepository.cachedActiveCompany)

    var baselineCompany by remember {
        mutableStateOf(activeCompanyFlow ?: Company(id = 1L, firmName = "My Business", ownerName = "Owner"))
    }
    var draft by remember { mutableStateOf(baselineCompany) }
    var initializedFromServer by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var isSyncing by remember { mutableStateOf(true) }
    var selectedTab by remember { mutableIntStateOf(0) }

    LaunchedEffect(activeCompanyFlow?.id) {
        val current = activeCompanyFlow ?: withContext(Dispatchers.IO) { companyRepository.getActiveCompany() }
        if (!initializedFromServer) {
            baselineCompany = current
            draft = current
        }
        val res = withContext(Dispatchers.IO) { companyRepository.fetchAndSyncBusinessProfile(current.id) }
        res.getOrNull()?.let { synced ->
            baselineCompany = synced
            if (!initializedFromServer || draft == current) {
                draft = synced
            }
        }
        initializedFromServer = true
        isSyncing = false
    }

    val hasChanges = draft != baselineCompany

    val signaturePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                try {
                    val input = context.contentResolver.openInputStream(uri)
                    val decoded = input?.use { BitmapFactory.decodeStream(it) }
                    if (decoded != null) {
                        val maxW = 560
                        val scaled = if (decoded.width > maxW) {
                            val ratio = maxW.toFloat() / decoded.width.toFloat()
                            Bitmap.createScaledBitmap(decoded, maxW, (decoded.height * ratio).toInt().coerceAtLeast(1), true)
                        } else decoded
                        val baos = ByteArrayOutputStream()
                        scaled.compress(Bitmap.CompressFormat.PNG, 92, baos)
                        val b64 = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
                        val dataUrl = "data:image/png;base64,$b64"
                        withContext(Dispatchers.Main) {
                            draft = draft.copy(signatureImage = dataUrl)
                            Toast.makeText(context, "Signature loaded — tap Save to sync", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            Toast.makeText(context, "Could not decode image", Toast.LENGTH_SHORT).show()
                        }
                    }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(context, "Failed to read signature: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    fun previewCurrentSamplePdf() {
        scope.launch {
            val file = withContext(Dispatchers.IO) {
                val sampleItems = listOf(
                    LineItem(title = "Sample GST Product A", quantity = 2.0, unitPrice = 500.0, gstRatePercent = 18.0),
                    LineItem(title = "Consultancy / Service B", quantity = 1.0, unitPrice = 1000.0, gstRatePercent = 18.0)
                )
                val nextFormatted = formatNextNumber(draft.invoicePrefix, draft.invoiceNextNumber, draft.invoicePadding)
                val sampleInvoice = Invoice(
                    id = 0L,
                    companyId = draft.id,
                    invoiceNumber = nextFormatted,
                    customerName = "Sample Customer Pvt Ltd",
                    customerPhone = "9876543210",
                    items = sampleItems,
                    subtotal = 2000.0,
                    cgst = 180.0,
                    sgst = 180.0,
                    igst = 0.0,
                    roundOff = 0.0,
                    grandTotal = 2360.0,
                    paidAmount = 1000.0,
                    status = InvoiceStatus.PARTIAL,
                    paymentMode = PaymentMode.UPI
                )
                pdfGenerator.generateInvoicePdf(draft, sampleInvoice, templateOverride = draft.invoiceTemplate)
            }
            onPreviewPdf(
                file.absolutePath,
                "Sample Preview (${formatPdfTemplateLabel(draft.invoiceTemplate)})",
                formatNextNumber(draft.invoicePrefix, draft.invoiceNextNumber, draft.invoicePadding)
            )
        }
    }

    val tabs = listOf(
        Pair("PDF Format", Icons.Default.Description),
        Pair("Columns & Rules", Icons.Default.Tune),
        Pair("Numbering", Icons.Default.Receipt),
        Pair("Signature & Terms", Icons.Default.Edit)
    )

    Scaffold(
        containerColor = DeepObsidianCanvas,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "Invoice & PDF Settings",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = DarkNavy,
                                    fontSize = 17.sp
                                )
                            )
                            Text(
                                text = "${draft.firmName} • ${formatPdfTemplateLabel(draft.invoiceTemplate)}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = TextSubtle,
                                    fontSize = 11.5.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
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
                    actions = {
                        Box(
                            modifier = Modifier
                                .padding(end = 10.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(BrandAccentSoft)
                                .border(1.dp, BrandPrimaryBlue.copy(alpha = 0.28f), RoundedCornerShape(10.dp))
                                .bouncyClick { previewCurrentSamplePdf() }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Visibility,
                                    contentDescription = "Preview Sample PDF",
                                    tint = BrandPrimaryBlue,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "Preview",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = BrandPrimaryBlue,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MidnightCardSurface)
                )
                HorizontalDivider(color = BorderStrokeDark, thickness = 0.8.dp)

                // Clean Pill Tabs bar — keeps UI airy and non-congested on mobile
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MidnightCardSurface)
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tabs.forEachIndexed { idx, (label, icon) ->
                        val active = selectedTab == idx
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (active) BrandPrimaryBlue else ElevatedSlate)
                                .border(
                                    1.dp,
                                    if (active) BrandPrimaryBlue else BorderStrokeDark,
                                    RoundedCornerShape(20.dp)
                                )
                                .clickable { selectedTab = idx }
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (active) Color.White else TextSubtle,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = if (active) Color.White else DarkNavy,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                                    fontSize = 12.5.sp
                                )
                            )
                        }
                    }
                }
                HorizontalDivider(color = BorderStrokeDark, thickness = 0.8.dp)
            }
        },
        bottomBar = {
            if (hasChanges || isSaving) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(10.dp),
                    color = MidnightCardSurface,
                    border = BorderStroke(1.dp, BorderStrokeDark)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { draft = baselineCompany },
                            enabled = !isSaving,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, BorderStrokeDark),
                            modifier = Modifier.weight(0.9f).height(46.dp)
                        ) {
                            Text("Discard", color = TextSubtle, fontWeight = FontWeight.SemiBold)
                        }
                        Button(
                            onClick = {
                                if (isSaving) return@Button
                                isSaving = true
                                scope.launch {
                                    val res = withContext(Dispatchers.IO) {
                                        companyRepository.saveInvoiceSettings(draft)
                                    }
                                    isSaving = false
                                    if (res.isSuccess) {
                                        val saved = res.getOrDefault(draft)
                                        baselineCompany = saved
                                        draft = saved
                                        Toast.makeText(
                                            context,
                                            "Invoice & PDF settings synced with cloud",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    } else {
                                        Toast.makeText(
                                            context,
                                            res.exceptionOrNull()?.message ?: "Saved locally; server sync failed",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                }
                            },
                            enabled = !isSaving,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue),
                            modifier = Modifier.weight(1.5f).height(46.dp)
                        ) {
                            if (isSaving) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                            } else {
                                Text(
                                    text = "Save Invoice Settings",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (isSyncing) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(strokeWidth = 2.dp, color = BrandPrimaryBlue, modifier = Modifier.size(14.dp))
                        Text(
                            text = "Syncing latest settings from dashboard...",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSubtle, fontSize = 11.5.sp)
                        )
                    }
                }
            }

            when (selectedTab) {
                // ─── TAB 0: PDF FORMAT & THERMAL ROLL ───
                0 -> {
                    item {
                        SectionHeading(
                            title = "Default Document & PDF Format",
                            subtitle = "Applies identically across Web Dashboard, Android APK, Quotations, Credit Notes & WhatsApp PDFs."
                        )
                    }
                    items(PDF_TEMPLATE_SPECS.size) { index ->
                        val spec = PDF_TEMPLATE_SPECS[index]
                        val selected = draft.invoiceTemplate.equals(spec.id, ignoreCase = true)
                        ChopdaCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .bouncyClick { draft = draft.copy(invoiceTemplate = spec.id) },
                            cornerRadius = 14.dp,
                            borderColor = if (selected) BrandPrimaryBlue else BorderStrokeDark,
                            backgroundColor = if (selected) BrandAccentSoft.copy(alpha = 0.55f) else MidnightCardSurface
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Mini Wireframe Thumbnail
                                Box(
                                    modifier = Modifier
                                        .size(width = 48.dp, height = 62.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.White)
                                        .border(
                                            1.2.dp,
                                            if (selected) BrandPrimaryBlue else BorderStrokeDark,
                                            RoundedCornerShape(8.dp)
                                        )
                                        .padding(5.dp)
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(6.dp)
                                                .clip(RoundedCornerShape(2.dp))
                                                .background(spec.accentColor)
                                        )
                                        Box(modifier = Modifier.fillMaxWidth(0.7f).height(3.dp).background(Color(0xFFCBD5E1)))
                                        Spacer(modifier = Modifier.height(2.dp))
                                        repeat(3) { rowIdx ->
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(5.dp)
                                                    .background(
                                                        if (spec.id == "modern" && rowIdx % 2 == 1) Color(0xFFE0F2FE) else Color(0xFFF1F5F9)
                                                    )
                                                    .border(
                                                        if (spec.id == "spreadsheet" || spec.id == "payments") 0.5.dp else 0.dp,
                                                        Color(0xFFCBD5E1)
                                                    )
                                            )
                                        }
                                        if (spec.id == "payments") {
                                            Box(modifier = Modifier.fillMaxWidth().height(5.dp).background(Color(0xFFEDE9FE)))
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = spec.title,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = DarkNavy,
                                                fontSize = 14.sp
                                            )
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        StatusPill(
                                            text = spec.badge,
                                            textColor = spec.badgeColor,
                                            backgroundColor = spec.badgeBg
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = spec.description,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = TextSubtle,
                                            fontSize = 11.5.sp,
                                            lineHeight = 15.sp
                                        )
                                    )
                                }

                                if (selected) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Selected",
                                        tint = BrandPrimaryBlue,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        ChopdaCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 14.dp,
                            borderColor = BorderStrokeDark,
                            backgroundColor = MidnightCardSurface
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Print, contentDescription = null, tint = BrandPrimaryBlue, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "POS Thermal Print Format",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = DarkNavy)
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    SelectableChip(
                                        label = "58mm (2-Inch)",
                                        selected = draft.printerPaper == "58mm",
                                        modifier = Modifier.weight(1f)
                                    ) { draft = draft.copy(printerPaper = "58mm") }
                                    SelectableChip(
                                        label = "80mm (3-Inch)",
                                        selected = draft.printerPaper == "80mm",
                                        modifier = Modifier.weight(1f)
                                    ) { draft = draft.copy(printerPaper = "80mm") }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    SelectableChip(
                                        label = "High-Speed Compact",
                                        selected = draft.thermalLayout == "compact",
                                        modifier = Modifier.weight(1f)
                                    ) { draft = draft.copy(thermalLayout = "compact") }
                                    SelectableChip(
                                        label = "Advanced GST Split",
                                        selected = draft.thermalLayout == "advanced",
                                        modifier = Modifier.weight(1f)
                                    ) { draft = draft.copy(thermalLayout = "advanced") }
                                }
                            }
                        }
                    }
                }

                // ─── TAB 1: COLUMNS & BILLING RULES ───
                1 -> {
                    item {
                        SectionHeading(
                            title = "Invoice Columns & Display Toggles",
                            subtitle = "Control which fields appear on printed & WhatsApp-shared GST PDFs."
                        )
                    }
                    item {
                        ChopdaCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 14.dp,
                            borderColor = BorderStrokeDark,
                            backgroundColor = MidnightCardSurface
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                                InvoiceSettingToggleRow(
                                    title = "Show HSN / SAC Code Column",
                                    subtitle = "Display product HSN/SAC code next to item names",
                                    checked = draft.showHsnOnInvoice,
                                    onCheckedChange = { draft = draft.copy(showHsnOnInvoice = it) }
                                )
                                HorizontalDivider(color = BorderStrokeDark)
                                InvoiceSettingToggleRow(
                                    title = "Show Item Description",
                                    subtitle = "Print line-item description/notes beneath product title",
                                    checked = draft.showDescOnInvoice,
                                    onCheckedChange = { draft = draft.copy(showDescOnInvoice = it) }
                                )
                                HorizontalDivider(color = BorderStrokeDark)
                                InvoiceSettingToggleRow(
                                    title = "Show Discount Column",
                                    subtitle = "Display item-level discount percentage and amount",
                                    checked = draft.showDiscountOnInvoice,
                                    onCheckedChange = { draft = draft.copy(showDiscountOnInvoice = it) }
                                )
                                HorizontalDivider(color = BorderStrokeDark)
                                InvoiceSettingToggleRow(
                                    title = "Show Previous Customer Balance",
                                    subtitle = "Print opening/previous party Khata balance on invoice",
                                    checked = draft.showPreviousBalance,
                                    onCheckedChange = { draft = draft.copy(showPreviousBalance = it) }
                                )
                                HorizontalDivider(color = BorderStrokeDark)
                                InvoiceSettingToggleRow(
                                    title = "Show Business Mobile on Invoice",
                                    subtitle = "Display your company contact number in PDF header",
                                    checked = draft.showMobileOnInvoice,
                                    onCheckedChange = { draft = draft.copy(showMobileOnInvoice = it) }
                                )
                                HorizontalDivider(color = BorderStrokeDark)
                                InvoiceSettingToggleRow(
                                    title = "Show UPI Payment QR on Invoice",
                                    subtitle = "Render dynamic UPI scan-to-pay QR code using your VPA",
                                    checked = draft.showUpiQrOnInvoice,
                                    onCheckedChange = { draft = draft.copy(showUpiQrOnInvoice = it) }
                                )
                            }
                        }
                    }

                    item {
                        SectionHeading(
                            title = "Invoicing & Stock Rules",
                            subtitle = "Matches Dashboard rounding, due dates & low-stock billing behavior."
                        )
                    }
                    item {
                        ChopdaCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 14.dp,
                            borderColor = BorderStrokeDark,
                            backgroundColor = MidnightCardSurface
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                InvoiceSettingToggleRow(
                                    title = "Auto Round-Off Grand Total",
                                    subtitle = "Round final invoice grand total to nearest ₹1",
                                    checked = draft.autoRoundOff,
                                    onCheckedChange = { draft = draft.copy(autoRoundOff = it) }
                                )
                                HorizontalDivider(color = BorderStrokeDark)

                                Text(
                                    text = "Default Credit Due Period",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = DarkNavy)
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(
                                        0 to "Immediate",
                                        7 to "Net 7d",
                                        15 to "Net 15d",
                                        30 to "Net 30d",
                                        45 to "Net 45d",
                                        60 to "Net 60d"
                                    ).forEach { (days, label) ->
                                        SelectableChip(
                                            label = label,
                                            selected = draft.defaultDueDays == days
                                        ) { draft = draft.copy(defaultDueDays = days) }
                                    }
                                }

                                HorizontalDivider(color = BorderStrokeDark)
                                Text(
                                    text = "Negative Stock Policy at Billing",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = DarkNavy)
                                )
                                listOf(
                                    Triple("warn", "Allow with Warning", "Recommended for fast billing counters"),
                                    Triple("block", "Strictly Block Sale", "Zero negative inventory permitted"),
                                    Triple("allow", "Allow Silently", "No alert when stock reaches zero")
                                ).forEach { (code, title, desc) ->
                                    val selected = draft.negativeStockPolicy.equals(code, ignoreCase = true)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (selected) BrandAccentSoft else ElevatedSlate)
                                            .border(1.dp, if (selected) BrandPrimaryBlue else BorderStrokeDark, RoundedCornerShape(10.dp))
                                            .clickable { draft = draft.copy(negativeStockPolicy = code) }
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = if (selected) Icons.Default.CheckCircle else Icons.Default.Settings,
                                            contentDescription = null,
                                            tint = if (selected) BrandPrimaryBlue else TextSubtle,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DarkNavy)
                                            Text(desc, fontSize = 11.sp, color = TextSubtle)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // ─── TAB 2: DOCUMENT NUMBERING & AUTO-SEQUENCE ───
                2 -> {
                    item {
                        SectionHeading(
                            title = "Invoice & Receipt Sequence Counter",
                            subtitle = "Rule 46 sequential prefixes synchronized with PostgreSQL."
                        )
                    }
                    item {
                        ChopdaCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 14.dp,
                            borderColor = BorderStrokeDark,
                            backgroundColor = MidnightCardSurface
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = "Tax Invoice Series",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = DarkNavy)
                                )
                                OutlinedTextField(
                                    value = draft.invoicePrefix,
                                    onValueChange = { draft = draft.copy(invoicePrefix = it.take(16)) },
                                    label = { Text("Invoice Prefix (e.g. INV-, DC/26-27/)") },
                                    singleLine = true,
                                    colors = settingsFieldColors(),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                    OutlinedTextField(
                                        value = draft.invoiceNextNumber.toString(),
                                        onValueChange = { v ->
                                            val parsed = v.filter { it.isDigit() }.toLongOrNull() ?: 1L
                                            draft = draft.copy(invoiceNextNumber = parsed.coerceAtLeast(1L))
                                        },
                                        label = { Text("Next Sequence #") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        colors = settingsFieldColors(),
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = draft.invoicePadding.toString(),
                                        onValueChange = { v ->
                                            val parsed = v.filter { it.isDigit() }.toIntOrNull() ?: 0
                                            draft = draft.copy(invoicePadding = parsed.coerceIn(0, 6))
                                        },
                                        label = { Text("Zero Padding (0-6)") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        colors = settingsFieldColors(),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(BrandAccentSoft)
                                        .border(1.dp, BrandPrimaryBlue.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                                        .padding(horizontal = 12.dp, vertical = 10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "NEXT INVOICE PREVIEW",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextSubtle
                                        )
                                        Text(
                                            text = formatNextNumber(draft.invoicePrefix, draft.invoiceNextNumber, draft.invoicePadding),
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 15.sp,
                                            color = BrandPrimaryBlue
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        ChopdaCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 14.dp,
                            borderColor = BorderStrokeDark,
                            backgroundColor = MidnightCardSurface
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = "Payment Receipt Series",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = DarkNavy)
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                    OutlinedTextField(
                                        value = draft.receiptPrefix,
                                        onValueChange = { draft = draft.copy(receiptPrefix = it.take(16)) },
                                        label = { Text("Prefix (Blank = Numeric)") },
                                        singleLine = true,
                                        colors = settingsFieldColors(),
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = draft.receiptNextNumber.toString(),
                                        onValueChange = { v ->
                                            val parsed = v.filter { it.isDigit() }.toLongOrNull() ?: 1L
                                            draft = draft.copy(receiptNextNumber = parsed.coerceAtLeast(1L))
                                        },
                                        label = { Text("Next Receipt #") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        colors = settingsFieldColors(),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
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
                                        Text("NEXT RECEIPT PREVIEW", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSubtle)
                                        Text(
                                            text = "${draft.receiptPrefix}${draft.receiptNextNumber}",
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = DarkNavy
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // ─── TAB 3: SIGNATURE, SEAL & TERMS ───
                else -> {
                    item {
                        SectionHeading(
                            title = "Authorised Signature & Invoice Terms",
                            subtitle = "Embedded automatically on every Invoice, Quotation & Payment Receipt PDF."
                        )
                    }
                    item {
                        ChopdaCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 14.dp,
                            borderColor = BorderStrokeDark,
                            backgroundColor = MidnightCardSurface
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = "Authorised Signature / Company Seal",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = DarkNavy)
                                )

                                val previewBitmap = remember(draft.signatureImage) {
                                    decodeBase64DataUrl(draft.signatureImage)
                                }

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(110.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.White)
                                        .border(1.dp, BorderStrokeDark, RoundedCornerShape(12.dp))
                                        .clickable { signaturePicker.launch("image/*") },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (previewBitmap != null) {
                                        Image(
                                            bitmap = previewBitmap.asImageBitmap(),
                                            contentDescription = "Authorised Signature",
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.fillMaxSize().padding(10.dp)
                                        )
                                    } else if (draft.signatureImage.isNotBlank()) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldJama, modifier = Modifier.size(24.dp))
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "Cloud signature active (${draft.signatureImage.take(32)}...)",
                                                fontSize = 11.5.sp,
                                                color = DarkNavy,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text("Tap to replace signature image", fontSize = 11.sp, color = TextSubtle)
                                        }
                                    } else {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Icon(Icons.Default.Add, contentDescription = null, tint = BrandPrimaryBlue, modifier = Modifier.size(24.dp))
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text("Tap to upload Signature PNG/JPG", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = DarkNavy)
                                            Text("Synced with Web Dashboard PDFs", fontSize = 11.sp, color = TextSubtle)
                                        }
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                    OutlinedButton(
                                        onClick = { signaturePicker.launch("image/*") },
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, BrandPrimaryBlue),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null, tint = BrandPrimaryBlue, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(if (draft.signatureImage.isBlank()) "Upload Signature" else "Change", color = BrandPrimaryBlue)
                                    }
                                    if (draft.signatureImage.isNotBlank()) {
                                        OutlinedButton(
                                            onClick = { draft = draft.copy(signatureImage = "") },
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.45f)),
                                            modifier = Modifier.weight(0.7f)
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = null, tint = DangerRed, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Remove", color = DangerRed)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        ChopdaCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 14.dp,
                            borderColor = BorderStrokeDark,
                            backgroundColor = MidnightCardSurface
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                OutlinedTextField(
                                    value = draft.termsAndConditions,
                                    onValueChange = { draft = draft.copy(termsAndConditions = it) },
                                    label = { Text("Default Terms & Conditions") },
                                    minLines = 3,
                                    maxLines = 6,
                                    colors = settingsFieldColors(),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = draft.invoiceNotes,
                                    onValueChange = { draft = draft.copy(invoiceNotes = it) },
                                    label = { Text("Invoice Thank-You / Footer Message") },
                                    singleLine = false,
                                    minLines = 2,
                                    maxLines = 3,
                                    colors = settingsFieldColors(),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }
}

@Composable
private fun SectionHeading(title: String, subtitle: String) {
    Column(modifier = Modifier.fillMaxWidth().padding(top = 2.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                color = DarkNavy,
                fontSize = 14.5.sp
            )
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall.copy(
                color = TextSubtle,
                fontSize = 11.5.sp,
                lineHeight = 15.sp
            )
        )
    }
}

@Composable
private fun InvoiceSettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = DarkNavy,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.5.sp
                )
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = TextSubtle,
                    fontSize = 11.5.sp,
                    lineHeight = 15.sp
                )
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = EmeraldJama,
                uncheckedThumbColor = TextMuted,
                uncheckedTrackColor = ElevatedSlate
            )
        )
    }
}

@Composable
private fun SelectableChip(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) BrandAccentSoft else ElevatedSlate)
            .border(1.dp, if (selected) BrandPrimaryBlue else BorderStrokeDark, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) BrandPrimaryBlue else DarkNavy,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun settingsFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = BrandPrimaryBlue,
    unfocusedBorderColor = BorderStrokeDark,
    focusedTextColor = DarkNavy,
    unfocusedTextColor = DarkNavy,
    focusedLabelColor = BrandPrimaryBlue,
    unfocusedLabelColor = TextSubtle
)

private fun formatNextNumber(prefix: String, nextNumber: Long, padding: Int): String {
    val cleanPrefix = prefix.ifBlank { "INV-" }
    val padded = if (padding > 0) nextNumber.toString().padStart(padding, '0') else nextNumber.toString()
    return "$cleanPrefix$padded"
}

private fun decodeBase64DataUrl(raw: String): Bitmap? {
    if (!raw.startsWith("data:image", ignoreCase = true)) return null
    return try {
        val commaIdx = raw.indexOf(',')
        if (commaIdx <= 0) return null
        val bytes = Base64.decode(raw.substring(commaIdx + 1), Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    } catch (_: Exception) {
        null
    }
}
