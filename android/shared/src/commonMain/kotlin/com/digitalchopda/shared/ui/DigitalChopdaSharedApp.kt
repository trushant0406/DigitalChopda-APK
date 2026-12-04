package com.digitalchopda.shared.ui

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalchopda.shared.PdfScratchStorage
import com.digitalchopda.shared.PlatformPdfDocumentView
import com.digitalchopda.shared.SecureKeyValueStore
import com.digitalchopda.shared.ShareLauncher
import com.digitalchopda.shared.domain.model.Company
import com.digitalchopda.shared.getPlatformName
import com.digitalchopda.shared.network.ApiBusinessDto
import com.digitalchopda.shared.network.ApiBusinessSettingsDto
import com.digitalchopda.shared.network.ApiContactDto
import com.digitalchopda.shared.network.ApiDashboardOverviewResponse
import com.digitalchopda.shared.network.ApiOrderDto
import com.digitalchopda.shared.network.ApiUpdateBusinessProfileRequest
import com.digitalchopda.shared.network.ChopdaApiClient
import com.digitalchopda.shared.network.ChopdaHttpClient
import kotlinx.coroutines.launch

private val PrimaryBlue = Color(0xFF2952E3)
private val BlueSoft = Color(0xFFEFF4FF)
private val CanvasWhite = Color(0xFFF8FAFC)
private val CardWhite = Color(0xFFFFFFFF)
private val InkDark = Color(0xFF0F172A)
private val MutedSlate = Color(0xFF64748B)
private val BorderLight = Color(0xFFE2E8F0)
private val EmeraldOk = Color(0xFF059669)
private val DangerRed = Color(0xFFDC2626)

private enum class SharedScreen { MAIN, INVOICE_SETTINGS, PDF_VIEWER }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DigitalChopdaSharedApp(
    keyValueStore: SecureKeyValueStore,
    pdfStorage: PdfScratchStorage,
    shareLauncher: ShareLauncher
) {
    val scope = rememberCoroutineScope()
    var baseUrl by remember {
        mutableStateOf(keyValueStore.getString("server_base_url") ?: ChopdaHttpClient.DEFAULT_PROD_BASE_URL)
    }
    var accessToken by remember { mutableStateOf(keyValueStore.getString("access_token").orEmpty()) }
    var activeBusinessId by remember {
        mutableStateOf(keyValueStore.getString("active_business_id")?.toLongOrNull() ?: 1L)
    }

    val apiClient = remember(baseUrl, accessToken, activeBusinessId) {
        ChopdaApiClient(
            ChopdaHttpClient.create(
                baseUrlProvider = { baseUrl },
                tokenProvider = { accessToken.takeIf { it.isNotBlank() } },
                companyIdProvider = { activeBusinessId }
            )
        )
    }

    var currentScreen by remember { mutableStateOf(SharedScreen.MAIN) }
    var currentTab by remember { mutableIntStateOf(0) }
    var statusBanner by remember { mutableStateOf<String?>(null) }

    var businesses by remember { mutableStateOf<List<ApiBusinessDto>>(emptyList()) }
    var activeCompany by remember {
        mutableStateOf(Company(id = activeBusinessId, firmName = "My Business", ownerName = "Owner"))
    }
    var summary by remember { mutableStateOf(ApiDashboardOverviewResponse()) }
    var orders by remember { mutableStateOf<List<ApiOrderDto>>(emptyList()) }
    var contacts by remember { mutableStateOf<List<ApiContactDto>>(emptyList()) }
    var isRefreshing by remember { mutableStateOf(false) }

    // PDF viewer state
    var viewingOrder by remember { mutableStateOf<ApiOrderDto?>(null) }
    var viewingPdfPath by remember { mutableStateOf("") }
    var viewingTemplate by remember { mutableStateOf("spreadsheet") }
    var isPdfLoading by remember { mutableStateOf(false) }

    suspend fun refreshAllData() {
        if (accessToken.isBlank()) return
        isRefreshing = true
        apiClient.getBusinesses().onSuccess { list ->
            businesses = list
            val chosen = list.firstOrNull { it.id == activeBusinessId } ?: list.firstOrNull()
            if (chosen != null) {
                activeBusinessId = chosen.id
                keyValueStore.putString("active_business_id", chosen.id.toString())
                activeCompany = chosen.toDomainCompany(isActive = true)
            }
        }
        apiClient.getBusinessProfile().onSuccess { prof ->
            val s = prof.settings
            activeCompany = activeCompany.copy(
                firmName = prof.name.ifBlank { activeCompany.firmName },
                ownerName = prof.tradeName ?: activeCompany.ownerName,
                gstin = prof.gstin ?: activeCompany.gstin,
                phone = prof.mobile ?: activeCompany.phone,
                address = prof.address ?: activeCompany.address,
                invoicePrefix = prof.invoicePrefix ?: activeCompany.invoicePrefix,
                invoiceNextNumber = prof.invoiceNextNumber ?: activeCompany.invoiceNextNumber,
                invoicePadding = prof.invoicePadding ?: activeCompany.invoicePadding,
                termsAndConditions = prof.termsAndConditions ?: activeCompany.termsAndConditions,
                invoiceNotes = prof.invoiceNotes ?: s?.invoiceNotes ?: activeCompany.invoiceNotes,
                signatureImage = prof.signatureImage ?: activeCompany.signatureImage,
                invoiceTemplate = s?.invoiceTemplate ?: activeCompany.invoiceTemplate,
                showHsnOnInvoice = s?.showHsnOnInvoice ?: activeCompany.showHsnOnInvoice,
                showDescOnInvoice = s?.showDescOnInvoice ?: activeCompany.showDescOnInvoice,
                showDiscountOnInvoice = s?.showDiscountOnInvoice ?: activeCompany.showDiscountOnInvoice,
                showPreviousBalance = s?.showPreviousBalance ?: activeCompany.showPreviousBalance,
                showMobileOnInvoice = s?.showMobileOnInvoice ?: activeCompany.showMobileOnInvoice,
                showUpiQrOnInvoice = s?.showUpiQrOnInvoice ?: activeCompany.showUpiQrOnInvoice,
                defaultDueDays = s?.defaultDueDays ?: prof.defaultCreditPeriodDays ?: activeCompany.defaultDueDays,
                negativeStockPolicy = s?.negativeStockPolicy ?: activeCompany.negativeStockPolicy,
                autoRoundOff = s?.autoRoundOff ?: activeCompany.autoRoundOff,
                printerPaper = s?.printerPaper ?: activeCompany.printerPaper,
                thermalLayout = s?.thermalLayout ?: activeCompany.thermalLayout
            )
        }
        apiClient.getDashboardOverview().onSuccess { summary = it }
        apiClient.getOrders().onSuccess { orders = it }
        apiClient.getContacts().onSuccess { contacts = it }
        isRefreshing = false
    }

    fun openOrderPdf(order: ApiOrderDto, templateOverride: String? = null) {
        val tpl = templateOverride?.takeIf { it.isNotBlank() } ?: activeCompany.invoiceTemplate.ifBlank { "spreadsheet" }
        viewingOrder = order
        viewingTemplate = tpl
        currentScreen = SharedScreen.PDF_VIEWER
        isPdfLoading = true
        scope.launch {
            val invNum = order.invoiceNumber ?: order.orderNumber ?: "INV-${order.id}"
            val remotePath = apiClient.fetchOrderPdfBytes(order.id, tpl).getOrNull()?.let { bytes ->
                pdfStorage.writeTempPdf("invoices", "Invoice_${invNum}_$tpl.pdf", bytes)
            }
            viewingPdfPath = remotePath
                ?: pdfStorage.generateOfflineInvoicePdf(activeCompany, order, tpl).orEmpty()
            isPdfLoading = false
        }
    }

    LaunchedEffect(accessToken, activeBusinessId) {
        if (accessToken.isNotBlank()) {
            refreshAllData()
        }
    }

    MaterialTheme {
        if (accessToken.isBlank()) {
            SharedLoginScreen(
                baseUrl = baseUrl,
                onBaseUrlChange = {
                    baseUrl = ChopdaHttpClient.normalizeBaseUrl(it)
                    keyValueStore.putString("server_base_url", baseUrl)
                },
                apiClient = apiClient,
                onLoginSuccess = { resp ->
                    val token = resp.token.orEmpty()
                    val bizId = resp.activeBusiness?.id ?: resp.businesses?.firstOrNull()?.id ?: 1L
                    keyValueStore.putString("access_token", token)
                    keyValueStore.putString("active_business_id", bizId.toString())
                    activeBusinessId = bizId
                    accessToken = token
                }
            )
            return@MaterialTheme
        }

        when (currentScreen) {
            SharedScreen.INVOICE_SETTINGS -> {
                SharedInvoiceSettingsScreen(
                    company = activeCompany,
                    onBack = { currentScreen = SharedScreen.MAIN },
                    onSave = { updated ->
                        scope.launch {
                            val req = ApiUpdateBusinessProfileRequest(
                                invoicePrefix = updated.invoicePrefix,
                                invoiceNextNumber = updated.invoiceNextNumber,
                                invoicePadding = updated.invoicePadding,
                                termsAndConditions = updated.termsAndConditions,
                                invoiceNotes = updated.invoiceNotes,
                                autoRoundOff = updated.autoRoundOff,
                                negativeStockPolicy = updated.negativeStockPolicy,
                                settings = ApiBusinessSettingsDto(
                                    autoRoundOff = updated.autoRoundOff,
                                    invoiceTemplate = updated.invoiceTemplate,
                                    showHsnOnInvoice = updated.showHsnOnInvoice,
                                    showDescOnInvoice = updated.showDescOnInvoice,
                                    showDiscountOnInvoice = updated.showDiscountOnInvoice,
                                    showPreviousBalance = updated.showPreviousBalance,
                                    showMobileOnInvoice = updated.showMobileOnInvoice,
                                    showUpiQrOnInvoice = updated.showUpiQrOnInvoice,
                                    defaultDueDays = updated.defaultDueDays,
                                    negativeStockPolicy = updated.negativeStockPolicy,
                                    receiptPrefix = updated.receiptPrefix,
                                    receiptNextNumber = updated.receiptNextNumber,
                                    invoiceNotes = updated.invoiceNotes,
                                    printerPaper = updated.printerPaper,
                                    thermalLayout = updated.thermalLayout
                                )
                            )
                            val res = apiClient.updateBusinessProfile(req)
                            if (res.isSuccess) {
                                activeCompany = updated
                                pdfStorage.clearAllPdfs()
                                statusBanner = "Invoice & PDF settings synced"
                                currentScreen = SharedScreen.MAIN
                            } else {
                                statusBanner = res.exceptionOrNull()?.message ?: "Save failed"
                            }
                        }
                    }
                )
            }

            SharedScreen.PDF_VIEWER -> {
                val ord = viewingOrder
                Scaffold(
                    containerColor = CanvasWhite,
                    topBar = {
                        Column {
                            TopAppBar(
                                title = {
                                    Text(
                                        text = "Invoice ${ord?.invoiceNumber ?: ord?.orderNumber ?: ""}",
                                        fontWeight = FontWeight.Bold,
                                        color = InkDark,
                                        fontSize = 16.sp
                                    )
                                },
                                navigationIcon = {
                                    IconButton(onClick = { currentScreen = SharedScreen.MAIN }) {
                                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = InkDark)
                                    }
                                },
                                actions = {
                                    if (viewingPdfPath.isNotBlank()) {
                                        IconButton(onClick = {
                                            shareLauncher.shareFile(viewingPdfPath, "application/pdf", "Share Invoice")
                                        }) {
                                            Icon(Icons.Default.Share, contentDescription = "Share PDF", tint = PrimaryBlue)
                                        }
                                    }
                                },
                                colors = TopAppBarDefaults.topAppBarColors(containerColor = CardWhite)
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(CardWhite)
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    "spreadsheet" to "Spreadsheet Grid",
                                    "standard" to "Standard Classic",
                                    "modern" to "Modern Accent",
                                    "payments" to "With Payments"
                                ).forEach { (tplId, label) ->
                                    val selected = viewingTemplate == tplId
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(if (selected) PrimaryBlue else Color(0xFFF1F5F9))
                                            .clickable { if (ord != null) openOrderPdf(ord, tplId) }
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = label,
                                            fontSize = 12.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) Color.White else InkDark
                                        )
                                    }
                                }
                            }
                            HorizontalDivider(color = BorderLight)
                        }
                    }
                ) { pad ->
                    Box(modifier = Modifier.fillMaxSize().padding(pad)) {
                        if (isPdfLoading) {
                            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = PrimaryBlue)
                        } else if (viewingPdfPath.isNotBlank()) {
                            PlatformPdfDocumentView(filePath = viewingPdfPath, modifier = Modifier.fillMaxSize())
                        } else {
                            Text("Unable to render PDF", color = DangerRed, modifier = Modifier.align(Alignment.Center))
                        }
                    }
                }
            }

            SharedScreen.MAIN -> {
                Scaffold(
                    containerColor = CanvasWhite,
                    topBar = {
                        TopAppBar(
                            title = {
                                Column {
                                    Text(
                                        text = activeCompany.firmName,
                                        fontWeight = FontWeight.Bold,
                                        color = InkDark,
                                        fontSize = 16.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${getPlatformName()} • app.digitalchopda.in",
                                        color = MutedSlate,
                                        fontSize = 11.sp
                                    )
                                }
                            },
                            actions = {
                                IconButton(onClick = { scope.launch { refreshAllData() } }) {
                                    Icon(Icons.Default.Refresh, contentDescription = "Sync", tint = PrimaryBlue)
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(containerColor = CardWhite)
                        )
                    },
                    bottomBar = {
                        NavigationBar(containerColor = CardWhite) {
                            listOf(
                                Triple(0, "Home", Icons.Default.Dashboard),
                                Triple(1, "Parties", Icons.Default.People),
                                Triple(2, "Invoices", Icons.Default.Description),
                                Triple(3, "Settings", Icons.Default.Settings)
                            ).forEach { (idx, label, icon) ->
                                NavigationBarItem(
                                    selected = currentTab == idx,
                                    onClick = { currentTab = idx },
                                    icon = { Icon(icon, contentDescription = label) },
                                    label = { Text(label, fontSize = 11.sp) }
                                )
                            }
                        }
                    }
                ) { padding ->
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(padding),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        statusBanner?.let { msg ->
                            item {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = BlueSoft,
                                    border = BorderStroke(1.dp, PrimaryBlue.copy(alpha = 0.25f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(msg, color = PrimaryBlue, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(12.dp))
                                }
                            }
                        }

                        if (isRefreshing) {
                            item {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = PrimaryBlue)
                                    Text("Syncing live ledger...", fontSize = 12.sp, color = MutedSlate)
                                }
                            }
                        }

                        when (currentTab) {
                            0 -> {
                                item { KpiCard("Today's Sales", "₹ ${summary.todaySales}", "${summary.totalInvoices} Invoices", PrimaryBlue) }
                                item { KpiCard("Pending Receivable", "₹ ${summary.pendingPayment}", "Khata To Collect", EmeraldOk) }
                                item { KpiCard("Payables / Low Stock", "₹ ${summary.toPayTotal}", "${summary.lowStockCount} Low Stock Items", InkDark) }
                            }
                            1 -> {
                                items(contacts) { party ->
                                    SharedRowCard(
                                        title = party.name ?: party.phone ?: "Unnamed Party",
                                        subtitle = "${party.phone} • ${party.partyType ?: "customer"}",
                                        trailing = "₹ ${party.balance ?: party.outstanding ?: 0.0}"
                                    )
                                }
                            }
                            2 -> {
                                items(orders) { ord ->
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = CardWhite),
                                        border = BorderStroke(1.dp, BorderLight),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth().clickable { openOrderPdf(ord) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(ord.invoiceNumber ?: ord.orderNumber ?: "#${ord.id}", fontWeight = FontWeight.Bold, color = InkDark)
                                                Text("${ord.customerName ?: ord.name ?: "Walk-in"} • ${ord.paymentStatus ?: ""}", fontSize = 12.sp, color = MutedSlate)
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text("₹ ${ord.grandTotal ?: ord.totalAmount ?: 0.0}", fontWeight = FontWeight.Bold, color = PrimaryBlue)
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Icon(Icons.Default.PictureAsPdf, contentDescription = "Open PDF", tint = PrimaryBlue)
                                            }
                                        }
                                    }
                                }
                            }
                            else -> {
                                item {
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = CardWhite),
                                        border = BorderStroke(1.dp, BorderLight),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth().clickable { currentScreen = SharedScreen.INVOICE_SETTINGS }
                                    ) {
                                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Description, contentDescription = null, tint = PrimaryBlue)
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("Invoice, PDF Format & Customization", fontWeight = FontWeight.Bold, color = InkDark)
                                                Text(
                                                    "Template: ${activeCompany.invoiceTemplate} • Prefix: ${activeCompany.invoicePrefix}",
                                                    fontSize = 12.sp,
                                                    color = MutedSlate
                                                )
                                            }
                                            Text("OPEN ›", color = PrimaryBlue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        }
                                    }
                                }
                                if (businesses.size > 1) {
                                    items(businesses) { biz ->
                                        val isCurr = biz.id == activeCompany.id
                                        Card(
                                            colors = CardDefaults.cardColors(containerColor = if (isCurr) BlueSoft else CardWhite),
                                            border = BorderStroke(1.dp, if (isCurr) PrimaryBlue else BorderLight),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth().clickable {
                                                activeBusinessId = biz.id
                                                keyValueStore.putString("active_business_id", biz.id.toString())
                                            }
                                        ) {
                                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.Business, contentDescription = null, tint = PrimaryBlue)
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Text(biz.name, fontWeight = FontWeight.Bold, color = InkDark, modifier = Modifier.weight(1f))
                                                if (isCurr) Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldOk)
                                            }
                                        }
                                    }
                                }
                                item {
                                    OutlinedButton(
                                        onClick = {
                                            pdfStorage.clearAllPdfs()
                                            keyValueStore.clear()
                                            accessToken = ""
                                            statusBanner = null
                                        },
                                        border = BorderStroke(1.dp, DangerRed),
                                        modifier = Modifier.fillMaxWidth().height(48.dp)
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = DangerRed)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Logout & Wipe PDF Cache", color = DangerRed, fontWeight = FontWeight.Bold)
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
private fun SharedLoginScreen(
    baseUrl: String,
    onBaseUrlChange: (String) -> Unit,
    apiClient: ChopdaApiClient,
    onLoginSuccess: (com.digitalchopda.shared.network.ApiLoginResponse) -> Unit
) {
    val scope = rememberCoroutineScope()
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var serverInput by remember { mutableStateOf(baseUrl) }
    var loading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier.fillMaxSize().background(CanvasWhite).padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("DigitalChopda", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = PrimaryBlue)
        Text("Cross-Platform Business & GST Suite (${getPlatformName()})", fontSize = 12.sp, color = MutedSlate)
        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username / Phone / Email") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
            value = serverInput,
            onValueChange = {
                serverInput = it
                onBaseUrlChange(it)
            },
            label = { Text("Server API URL") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        errorMsg?.let {
            Spacer(modifier = Modifier.height(8.dp))
            Text(it, color = DangerRed, fontSize = 12.sp)
        }
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = {
                if (loading) return@Button
                loading = true
                errorMsg = null
                scope.launch {
                    val res = apiClient.loginWithPassword(username, password)
                    loading = false
                    if (res.isSuccess) onLoginSuccess(res.getOrThrow())
                    else errorMsg = res.exceptionOrNull()?.message ?: "Sign in failed"
                }
            },
            enabled = !loading && username.isNotBlank() && password.isNotBlank(),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            if (loading) CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
            else Text("Sign In", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SharedInvoiceSettingsScreen(
    company: Company,
    onBack: () -> Unit,
    onSave: (Company) -> Unit
) {
    var draft by remember(company) { mutableStateOf(company) }
    var tab by remember { mutableIntStateOf(0) }

    Scaffold(
        containerColor = CanvasWhite,
        topBar = {
            Column {
                TopAppBar(
                    title = { Text("Invoice & PDF Settings", fontWeight = FontWeight.Bold, color = InkDark) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = InkDark)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = CardWhite)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CardWhite)
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("PDF Format", "Columns & Rules", "Numbering", "Terms & Footer").forEachIndexed { idx, title ->
                        val active = tab == idx
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(18.dp))
                                .background(if (active) PrimaryBlue else Color(0xFFF1F5F9))
                                .clickable { tab = idx }
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Text(title, color = if (active) Color.White else InkDark, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                HorizontalDivider(color = BorderLight)
            }
        },
        bottomBar = {
            Surface(color = CardWhite, border = BorderStroke(1.dp, BorderLight)) {
                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f)) { Text("Cancel") }
                    Button(
                        onClick = { onSave(draft) },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        modifier = Modifier.weight(1.5f)
                    ) {
                        Text("Save Settings", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    ) { pad ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (tab) {
                0 -> {
                    val tpls = listOf(
                        "spreadsheet" to "Spreadsheet Grid (Recommended)",
                        "standard" to "Standard Classic GST",
                        "modern" to "Modern Accent + UPI QR",
                        "payments" to "With Payment Allocations"
                    )
                    items(tpls) { (id, name) ->
                        val selected = draft.invoiceTemplate == id
                        Card(
                            colors = CardDefaults.cardColors(containerColor = if (selected) BlueSoft else CardWhite),
                            border = BorderStroke(1.dp, if (selected) PrimaryBlue else BorderLight),
                            modifier = Modifier.fillMaxWidth().clickable { draft = draft.copy(invoiceTemplate = id) }
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(name, fontWeight = FontWeight.Bold, color = InkDark, modifier = Modifier.weight(1f))
                                if (selected) Icon(Icons.Default.CheckCircle, contentDescription = null, tint = PrimaryBlue)
                            }
                        }
                    }
                }
                1 -> {
                    item { ToggleLine("Show HSN / SAC Code", draft.showHsnOnInvoice) { draft = draft.copy(showHsnOnInvoice = it) } }
                    item { ToggleLine("Show Item Description", draft.showDescOnInvoice) { draft = draft.copy(showDescOnInvoice = it) } }
                    item { ToggleLine("Show Discount Column", draft.showDiscountOnInvoice) { draft = draft.copy(showDiscountOnInvoice = it) } }
                    item { ToggleLine("Show Previous Balance", draft.showPreviousBalance) { draft = draft.copy(showPreviousBalance = it) } }
                    item { ToggleLine("Show Business Mobile", draft.showMobileOnInvoice) { draft = draft.copy(showMobileOnInvoice = it) } }
                    item { ToggleLine("Show UPI Payment QR", draft.showUpiQrOnInvoice) { draft = draft.copy(showUpiQrOnInvoice = it) } }
                    item { ToggleLine("Auto Round-Off Total", draft.autoRoundOff) { draft = draft.copy(autoRoundOff = it) } }
                }
                2 -> {
                    item {
                        OutlinedTextField(
                            value = draft.invoicePrefix,
                            onValueChange = { draft = draft.copy(invoicePrefix = it.take(16)) },
                            label = { Text("Invoice Prefix") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = draft.invoiceNextNumber.toString(),
                            onValueChange = { v -> draft = draft.copy(invoiceNextNumber = v.filter { it.isDigit() }.toLongOrNull() ?: 1L) },
                            label = { Text("Next Sequence Number") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                else -> {
                    item {
                        OutlinedTextField(
                            value = draft.termsAndConditions,
                            onValueChange = { draft = draft.copy(termsAndConditions = it) },
                            label = { Text("Default Terms & Conditions") },
                            minLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = draft.invoiceNotes,
                            onValueChange = { draft = draft.copy(invoiceNotes = it) },
                            label = { Text("Invoice Footer Note") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiCard(title: String, value: String, sub: String, accent: Color) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, BorderLight),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, fontSize = 12.sp, color = MutedSlate, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = accent)
            Text(sub, fontSize = 11.5.sp, color = MutedSlate)
        }
    }
}

@Composable
private fun SharedRowCard(title: String, subtitle: String, trailing: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, BorderLight),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, color = InkDark)
                Text(subtitle, fontSize = 12.sp, color = MutedSlate)
            }
            Text(trailing, fontWeight = FontWeight.Bold, color = PrimaryBlue)
        }
    }
}

@Composable
private fun ToggleLine(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, BorderLight),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, fontWeight = FontWeight.SemiBold, color = InkDark)
            Switch(checked = checked, onCheckedChange = onChange)
        }
    }
}

private fun ApiBusinessDto.toDomainCompany(isActive: Boolean): Company {
    val s = settings
    return Company(
        id = id,
        firmName = name,
        ownerName = tradeName ?: name,
        gstin = gstin.orEmpty(),
        phone = mobile ?: phone.orEmpty(),
        address = address.orEmpty(),
        invoicePrefix = invoicePrefix ?: "INV-",
        isActive = isActive,
        upiVpa = vpa.orEmpty(),
        bankName = bankName.orEmpty(),
        bankAccountNo = bankAccountNo.orEmpty(),
        bankIfsc = bankIfsc.orEmpty(),
        bankBranch = bankBranch.orEmpty(),
        whatsappBotEnabled = whatsappBotEnabled,
        autoRoundOff = s?.autoRoundOff ?: true,
        plan = plan ?: "STARTER",
        isExpired = isExpired ?: (subscriptionStatus?.equals("EXPIRED", ignoreCase = true) ?: false),
        invoiceTemplate = s?.invoiceTemplate ?: "spreadsheet",
        showHsnOnInvoice = s?.showHsnOnInvoice ?: true,
        showDescOnInvoice = s?.showDescOnInvoice ?: true,
        showDiscountOnInvoice = s?.showDiscountOnInvoice ?: true,
        showPreviousBalance = s?.showPreviousBalance ?: false,
        showMobileOnInvoice = s?.showMobileOnInvoice ?: true,
        showUpiQrOnInvoice = s?.showUpiQrOnInvoice ?: true,
        defaultDueDays = s?.defaultDueDays ?: defaultCreditPeriodDays ?: 15,
        negativeStockPolicy = s?.negativeStockPolicy ?: "warn",
        invoiceNextNumber = invoiceNextNumber ?: 1L,
        invoicePadding = invoicePadding ?: 0,
        receiptPrefix = s?.receiptPrefix.orEmpty(),
        receiptNextNumber = s?.receiptNextNumber ?: 1L,
        termsAndConditions = termsAndConditions.orEmpty(),
        invoiceNotes = s?.invoiceNotes.orEmpty(),
        signatureImage = signatureImage.orEmpty(),
        logoImage = logoImage.orEmpty(),
        printerPaper = s?.printerPaper ?: "58mm",
        thermalLayout = s?.thermalLayout ?: "compact"
    )
}
