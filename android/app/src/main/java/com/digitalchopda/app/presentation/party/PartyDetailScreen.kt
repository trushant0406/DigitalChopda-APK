package com.digitalchopda.app.presentation.party

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Transform
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import com.digitalchopda.app.core.designsystem.ChopdaDocumentProgressOverlay
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalchopda.app.core.designsystem.BorderStrokeDark
import com.digitalchopda.app.core.designsystem.BorderStrokeLight
import com.digitalchopda.app.core.designsystem.BrandAccentSoft
import com.digitalchopda.app.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.app.core.designsystem.ChopdaCard
import com.digitalchopda.app.core.designsystem.DarkNavy
import com.digitalchopda.app.core.designsystem.DeepObsidianCanvas
import com.digitalchopda.app.core.designsystem.SubscriptionPlansDialog
import com.digitalchopda.app.core.designsystem.ElevatedSlate
import com.digitalchopda.app.core.designsystem.EmeraldJama
import com.digitalchopda.app.core.designsystem.ImperialGold
import com.digitalchopda.app.core.designsystem.MidnightCardSurface
import com.digitalchopda.app.core.designsystem.RubyUdhar
import com.digitalchopda.app.core.designsystem.StatusPill
import com.digitalchopda.app.core.designsystem.TextMuted
import com.digitalchopda.app.core.designsystem.TextSubtle
import com.digitalchopda.app.core.designsystem.TextWhite
import com.digitalchopda.app.core.designsystem.bouncyClick
import com.digitalchopda.app.core.localization.LanguageManager
import com.digitalchopda.app.core.localization.LocalAppStrings
import com.digitalchopda.app.data.local.entity.InvoiceEntity
import com.digitalchopda.app.data.local.entity.QuotationEntity
import com.digitalchopda.app.data.repository.BillingRepository
import com.digitalchopda.app.data.repository.CompanyRepository
import com.digitalchopda.app.data.repository.CustomerRepository
import com.digitalchopda.app.data.repository.QuotationRepository
import com.digitalchopda.app.domain.model.Company
import com.digitalchopda.app.domain.model.Party360Detail
import com.digitalchopda.app.domain.model.PartyLedgerEntry
import com.digitalchopda.app.core.designsystem.getAvatarColors
import com.digitalchopda.app.util.CurrencyFormatter
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PartyDetailScreen(
    partyId: Long,
    initialTab: Int = 0,
    companyRepository: CompanyRepository,
    customerRepository: CustomerRepository,
    billingRepository: BillingRepository,
    quotationRepository: QuotationRepository,
    purchaseRepository: com.digitalchopda.app.data.repository.PurchaseRepository? = null,
    languageManager: LanguageManager? = null,
    onNavigateBack: () -> Unit,
    onNavigateToCreateInvoice: (customerName: String, customerPhone: String, partyId: Long) -> Unit = { _, _, _ -> },
    onNavigateToDocumentDetail: (docType: String, docId: Long) -> Unit = { _, _ -> },
    onNavigateToPdfViewer: (filePath: String, invoiceId: Long, customerName: String, customerPhone: String, invoiceNumber: String) -> Unit = { _, _, _, _, _ -> }
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val strings = LocalAppStrings.current

    val localPartyDetail by remember(partyId) { customerRepository.getParty360Stream(partyId) }
        .collectAsStateWithLifecycle(initialValue = null)

    var serverLedger by remember { mutableStateOf<Party360Detail?>(null) }
    var isFetchingServerLedger by remember { mutableStateOf(false) }

    suspend fun refreshCloudLedgerNow() {
        isFetchingServerLedger = true
        try {
            val localCustomer = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                customerRepository.getCustomerByIdOrServerId(partyId)
            }
            val targetServerId = localCustomer?.serverContactId?.takeIf { it > 0L }
            if (targetServerId != null) {
                val res = customerRepository.fetchCustomerLedger(targetServerId)
                if (res.isSuccess && res.getOrNull() != null) {
                    serverLedger = res.getOrNull()
                }
            }
        } catch (e: Exception) {
            android.util.Log.w("PartyDetailScreen", "Cloud ledger fetch note: ${e.message}")
        } finally {
            isFetchingServerLedger = false
        }
    }

    LaunchedEffect(partyId) {
        refreshCloudLedgerNow()
    }

    LaunchedEffect(partyId) {
        com.digitalchopda.app.core.network.SyncCoordinator.events.collect { event ->
            when (event.entity) {
                "orders", "invoices", "payments", "credit", "contacts", "parties", "credit_notes", "purchases", "businesses" -> {
                    refreshCloudLedgerNow()
                }
            }
        }
    }

    val partyDetail = remember(serverLedger, localPartyDetail) {
        val s = serverLedger
        val l = localPartyDetail
        if (s != null && l != null) {
            l.copy(
                customer = s.customer,
                ledgerEntries = if (s.ledgerEntries.isNotEmpty()) s.ledgerEntries else l.ledgerEntries,
                totalBilled = if (s.totalBilled > 0) s.totalBilled else l.totalBilled,
                totalCollected = if (s.totalCollected > 0) s.totalCollected else l.totalCollected,
                netOutstanding = s.netOutstanding,
                invoices = l.invoices,
                quotations = l.quotations,
                payments = l.payments
            )
        } else {
            s ?: l
        }
    }

    val activeCompanyFlowVal by remember { companyRepository.getActiveCompanyFlow() }.collectAsStateWithLifecycle(initialValue = companyRepository.cachedActiveCompany)
    val activeCompany = activeCompanyFlowVal ?: remember(partyDetail) {
        val cid = partyDetail?.customer?.companyId ?: 1L
        Company(
            id = cid,
            firmName = "",
            ownerName = "",
            gstin = "",
            phone = "",
            address = "",
            isActive = true
        )
    }
    var showSubscriptionDialog by remember { mutableStateOf(false) }

    var selectedTab by remember { mutableIntStateOf(initialTab) }
    var ledgerFilter by remember { mutableStateOf("ALL") } // ALL, INVOICES, PAYMENTS
    var statementPeriod by remember { mutableStateOf("ALL") } // ALL, THIS_MONTH, 30D, THIS_FY
    var showOverflowMenu by remember { mutableStateOf(false) }
    var showDeletePartyDialog by remember { mutableStateOf(false) }
    var archivePromptMessage by remember { mutableStateOf<String?>(null) }

    val periodBounds = remember(statementPeriod) {
        val cal = java.util.Calendar.getInstance()
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val toStr = fmt.format(cal.time)
        when (statementPeriod) {
            "THIS_MONTH" -> {
                cal.set(java.util.Calendar.DAY_OF_MONTH, 1)
                cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
                cal.set(java.util.Calendar.MINUTE, 0)
                cal.set(java.util.Calendar.SECOND, 0)
                Triple(fmt.format(cal.time), toStr, cal.timeInMillis)
            }
            "30D" -> {
                cal.add(java.util.Calendar.DAY_OF_YEAR, -30)
                Triple(fmt.format(cal.time), toStr, cal.timeInMillis)
            }
            "THIS_FY" -> {
                val month = cal.get(java.util.Calendar.MONTH)
                val fyYear = if (month < java.util.Calendar.APRIL) cal.get(java.util.Calendar.YEAR) - 1 else cal.get(java.util.Calendar.YEAR)
                cal.set(fyYear, java.util.Calendar.APRIL, 1, 0, 0, 0)
                Triple(fmt.format(cal.time), toStr, cal.timeInMillis)
            }
            else -> Triple<String?, String?, Long?>(null, null, null)
        }
    }

    var showPaymentInDialog by remember { mutableStateOf(false) }
    var showPaymentOutDialog by remember { mutableStateOf(false) }
    var showRecordPurchaseDialog by remember { mutableStateOf(false) }
    var isGeneratingStatementPdf by remember { mutableStateOf(false) }
    var statementPdfJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    var invoiceForPayment by remember { mutableStateOf<com.digitalchopda.app.data.local.entity.InvoiceEntity?>(null) }
    var showPaymentReminderDialog by remember { mutableStateOf(false) }
    var showEditPartyDialog by remember { mutableStateOf(false) }
    var paymentToVoid by remember { mutableStateOf<com.digitalchopda.app.data.local.entity.PaymentEntity?>(null) }
    var paymentVoidImpactText by remember { mutableStateOf<String?>(null) }

    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }
    val shortDateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    Scaffold(
        containerColor = DeepObsidianCanvas,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = partyDetail?.customer?.companyName?.ifBlank { partyDetail?.customer?.name } ?: "Party Profile",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = DarkNavy,
                                fontSize = 16.sp
                            ),
                            maxLines = 1,
                            modifier = Modifier.basicMarquee(iterations = Int.MAX_VALUE)
                        )
                        Text(
                            text = partyDetail?.customer?.phone ?: "",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TextSubtle,
                                fontSize = 11.5.sp
                            )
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
                    partyDetail?.customer?.let { customer ->
                        // Primary Quick Action: Call
                        IconButton(
                            onClick = {
                                val intent = Intent(Intent.ACTION_DIAL).apply {
                                    data = Uri.parse("tel:${customer.phone}")
                                }
                                context.startActivity(intent)
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Call,
                                contentDescription = "Call",
                                tint = EmeraldJama,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // Clean Overflow Menu (replaces 4 extra TopAppBar icons)
                        Box {
                            IconButton(onClick = { showOverflowMenu = true }) {
                                Icon(
                                    imageVector = androidx.compose.material.icons.Icons.Default.MoreVert,
                                    contentDescription = "More Party Actions",
                                    tint = DarkNavy
                                )
                            }
                            androidx.compose.material3.DropdownMenu(
                                expanded = showOverflowMenu,
                                onDismissRequest = { showOverflowMenu = false },
                                containerColor = MidnightCardSurface
                            ) {
                                androidx.compose.material3.DropdownMenuItem(
                                    text = { Text("Payment Reminder (WhatsApp)", color = DarkNavy) },
                                    leadingIcon = { Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, tint = EmeraldJama) },
                                    onClick = {
                                        showOverflowMenu = false
                                        showPaymentReminderDialog = true
                                    }
                                )
                                androidx.compose.material3.DropdownMenuItem(
                                    text = { Text("Passbook Statement PDF", color = DarkNavy) },
                                    leadingIcon = { Icon(Icons.Default.Description, contentDescription = null, tint = BrandPrimaryBlue) },
                                    onClick = {
                                        showOverflowMenu = false
                                        statementPdfJob?.cancel()
                                        isGeneratingStatementPdf = true
                                        statementPdfJob = scope.launch {
                                            try {
                                                val pdfFile = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                                    val safeName = customer.name.replace(com.digitalchopda.app.util.PhoneSanitizer.SANITIZE_FILENAME_REGEX, "_")
                                                    val sContactId = if (customer.serverContactId != null && customer.serverContactId > 0L) {
                                                        customer.serverContactId
                                                    } else {
                                                        kotlinx.coroutines.withTimeoutOrNull(3500L) {
                                                            customerRepository.syncContactsWithServer(activeCompany.id)
                                                        }
                                                        customerRepository.getCustomerById(customer.id)?.serverContactId
                                                    }

                                                    if (sContactId != null && sContactId > 0L) {
                                                        billingRepository.downloadBackendStatementPdf(
                                                            context = context,
                                                            customerId = sContactId,
                                                            filename = "Statement_${safeName}_${statementPeriod}.pdf",
                                                            forceRefresh = true,
                                                            from = periodBounds.first,
                                                            to = periodBounds.second
                                                        )
                                                    } else null
                                                }
                                                isGeneratingStatementPdf = false
                                                if (pdfFile != null && pdfFile.exists()) {
                                                    onNavigateToPdfViewer(
                                                        pdfFile.absolutePath,
                                                        customer.id,
                                                        customer.name,
                                                        customer.phone,
                                                        "Statement-${customer.name}"
                                                    )
                                                } else {
                                                    Toast.makeText(
                                                        context,
                                                        "Connect to internet once to sync this party's statement.",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                }
                                            } catch (e: Exception) {
                                                if (e is kotlinx.coroutines.CancellationException) return@launch
                                                isGeneratingStatementPdf = false
                                                Toast.makeText(context, "Could not open statement PDF.", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    }
                                )
                                androidx.compose.material3.DropdownMenuItem(
                                    text = { Text("Share Customer Portal (CPP)", color = DarkNavy) },
                                    leadingIcon = { Icon(Icons.Default.Language, contentDescription = null, tint = BrandPrimaryBlue) },
                                    onClick = {
                                        showOverflowMenu = false
                                        val portalUrl = "https://app.digitalchopda.in/portal/${customer.phone}"
                                        val shareText = "Dear ${customer.name},\nView your real-time ledger statement and unpaid bills online:\n$portalUrl\n\nThank you,\n${activeCompany.firmName}"
                                        com.digitalchopda.app.core.document.UniversalShareEngine.shareTextMessage(
                                            context = context,
                                            message = shareText,
                                            recipientPhone = customer.phone,
                                            chooserTitle = "Share Customer Portal (CPP)"
                                        )
                                    }
                                )
                                if (purchaseRepository != null) {
                                    androidx.compose.material3.DropdownMenuItem(
                                        text = { Text("Record Inward Purchase", color = DarkNavy) },
                                        leadingIcon = { Icon(Icons.Default.Inventory2, contentDescription = null, tint = BrandPrimaryBlue) },
                                        onClick = {
                                            showOverflowMenu = false
                                            if (activeCompany.isExpired) {
                                                showSubscriptionDialog = true
                                            } else {
                                                showRecordPurchaseDialog = true
                                            }
                                        }
                                    )
                                }
                                androidx.compose.material3.DropdownMenuItem(
                                    text = { Text("Edit Party Profile", color = DarkNavy) },
                                    leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null, tint = DarkNavy) },
                                    onClick = {
                                        showOverflowMenu = false
                                        if (activeCompany.isExpired) showSubscriptionDialog = true else showEditPartyDialog = true
                                    }
                                )
                                HorizontalDivider(color = BorderStrokeDark)
                                androidx.compose.material3.DropdownMenuItem(
                                    text = { Text("Delete / Archive Party", color = RubyUdhar, fontWeight = FontWeight.SemiBold) },
                                    leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = RubyUdhar) },
                                    onClick = {
                                        showOverflowMenu = false
                                        if (activeCompany.isExpired) showSubscriptionDialog = true else showDeletePartyDialog = true
                                    }
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MidnightCardSurface)
            )
            HorizontalDivider(color = BorderStrokeDark, thickness = 0.8.dp)
        },
        bottomBar = {
            // Fixed Bottom Action Dock
            Surface(
                color = MidnightCardSurface,
                shadowElevation = 8.dp,
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderStrokeDark)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // + Receive Payment (Credit)
                    Button(
                        onClick = {
                            if (activeCompany.isExpired) {
                                showSubscriptionDialog = true
                            } else {
                                showPaymentInDialog = true
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldJama)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowDownward,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "+ Receive",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color.White
                        )
                    }

                    // - Give Credit (Debit)
                    Button(
                        onClick = {
                            if (activeCompany.isExpired) {
                                showSubscriptionDialog = true
                            } else {
                                showPaymentOutDialog = true
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RubyUdhar)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowUpward,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "- Give",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color.White
                        )
                    }

                    // + Create Bill
                    Button(
                        onClick = {
                            if (activeCompany.isExpired) {
                                showSubscriptionDialog = true
                            } else {
                                scope.launch {
                                    val c = partyDetail?.customer ?: customerRepository.getCustomerById(partyId)
                                    if (c != null) {
                                        onNavigateToCreateInvoice(c.name, c.phone, c.id)
                                    }
                                }
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PointOfSale,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "+ New Bill",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color.White
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        if (partyDetail == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    androidx.compose.material3.CircularProgressIndicator(
                        color = BrandPrimaryBlue,
                        modifier = Modifier.size(36.dp),
                        strokeWidth = 3.dp
                    )
                    Text("Loading Party 360° Data...", color = TextMuted, fontSize = 13.5.sp)
                }
            }
        } else {
            val detail = partyDetail!!
            val customer = detail.customer

            val filteredEntries = remember(detail.ledgerEntries, ledgerFilter, periodBounds) {
                val minTs = periodBounds.third
                detail.ledgerEntries.filter { entry ->
                    val matchesType = when (ledgerFilter) {
                        "INVOICES" -> entry.voucherType == "Sales Invoices"
                        "PAYMENTS" -> entry.voucherType.startsWith("Payment")
                        else -> true
                    }
                    val matchesPeriod = minTs == null || entry.date >= minTs
                    matchesType && matchesPeriod
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Cockpit Card: Balance & Party Identifiers
                item {
                    ChopdaCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 16.dp,
                        borderColor = BorderStrokeDark,
                        backgroundColor = MidnightCardSurface
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val (avatarBg, avatarText) = remember(customer.name) { getAvatarColors(customer.name) }
                                    Box(
                                        modifier = Modifier
                                            .size(50.dp)
                                            .clip(CircleShape)
                                            .background(avatarBg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = customer.name.take(2).uppercase(),
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Black,
                                                color = avatarText,
                                                fontSize = 18.sp
                                            )
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = customer.name,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = DarkNavy,
                                                fontSize = 16.sp
                                            )
                                        )
                                        if (customer.companyName.isNotBlank() && customer.companyName != customer.name) {
                                            Text(
                                                text = customer.companyName,
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    color = TextSubtle,
                                                    fontSize = 12.sp
                                                )
                                            )
                                        }
                                        if (customer.gstin.isNotBlank()) {
                                            Text(
                                                text = "GSTIN: ${customer.gstin}",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = BrandPrimaryBlue,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 11.sp
                                                )
                                            )
                                        }
                                    }
                                }

                                // Party Type Status Pill
                                StatusPill(
                                    text = customer.partyType.ifBlank { "CUSTOMER" },
                                    textColor = BrandPrimaryBlue,
                                    backgroundColor = BrandPrimaryBlue.copy(alpha = 0.12f)
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))
                            HorizontalDivider(color = BorderStrokeDark, thickness = 0.8.dp)
                            Spacer(modifier = Modifier.height(14.dp))

                            // Running Balance Bar
                            val netBal = if (detail.netOutstanding != 0.0) detail.netOutstanding else customer.balance
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = if (netBal > 0) "BALANCED ${CurrencyFormatter.formatCurrency(Math.abs(netBal))} Due" else if (netBal < 0) "YOU'LL GIVE" else "SETTLED ₹ 0",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = if (netBal > 0) EmeraldJama else if (netBal < 0) RubyUdhar else TextSubtle,
                                            letterSpacing = 0.8.sp,
                                            fontSize = 11.sp
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = CurrencyFormatter.formatCurrency(Math.abs(netBal)),
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontWeight = FontWeight.Black,
                                            color = if (netBal > 0) EmeraldJama else if (netBal < 0) RubyUdhar else DarkNavy,
                                            fontSize = 24.sp
                                        )
                                    )
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "TOTAL BILLED: ${CurrencyFormatter.formatCurrency(detail.totalBilled)}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = TextMuted,
                                            fontSize = 11.sp
                                        )
                                    )
                                    Text(
                                        text = "COLLECTED: ${CurrencyFormatter.formatCurrency(detail.totalCollected)}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = EmeraldJama,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 11.sp
                                        )
                                    )
                                    if (customer.creditLimit > 0) {
                                        Text(
                                            text = "LIMIT: ${CurrencyFormatter.formatCurrency(customer.creditLimit)}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = TextSubtle,
                                                fontSize = 10.5.sp
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 4-Tab Capsule Swiper [Ledger | Invoices | Quotations | Lead & Profile]
                item {
                    val tabs = listOf(
                        "Passbook (${detail.ledgerEntries.size})",
                        "Invoices (${detail.invoices.size})",
                        "Quotations (${detail.quotations.size})",
                        "Profile & Details"
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(ElevatedSlate)
                            .border(1.dp, BorderStrokeDark, RoundedCornerShape(12.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        tabs.forEachIndexed { index, tabTitle ->
                            val isSelected = selectedTab == index
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(34.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) BrandPrimaryBlue else Color.Transparent)
                                    .clickable { selectedTab = index }
                                    .padding(horizontal = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = tabTitle,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) Color.White else DarkNavy,
                                        fontSize = 11.sp
                                    ),
                                    maxLines = 1,
                                    modifier = Modifier.basicMarquee(iterations = Int.MAX_VALUE)
                                )
                            }
                        }
                    }
                }

                // TAB 0: KHATA LEDGER
                if (selectedTab == 0) {
                    item {
                        // Filter Pills: All, Bills Only, Payments Only
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "TRANSACTION LEDGER",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextSubtle,
                                    letterSpacing = 0.8.sp,
                                    fontSize = 11.sp
                                )
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("ALL" to "All", "INVOICES" to "Invoices", "PAYMENTS" to "Payments").forEach { (key, label) ->
                                    val isSel = ledgerFilter == key
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (isSel) BrandAccentSoft else ElevatedSlate)
                                            .clickable { ledgerFilter = key }
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = if (isSel) BrandPrimaryBlue else TextSubtle,
                                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                                fontSize = 10.5.sp
                                            )
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        // Statement Period Filter Chips (syncs with Statement PDF ?from=&to=)
                        androidx.compose.foundation.lazy.LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val periods = listOf(
                                "ALL" to "All Time",
                                "THIS_MONTH" to "This Month",
                                "30D" to "Last 30D",
                                "THIS_FY" to "This FY"
                            )
                            items(periods.size) { idx ->
                                val (key, label) = periods[idx]
                                val isSel = statementPeriod == key
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (isSel) BrandPrimaryBlue else ElevatedSlate)
                                        .clickable { statementPeriod = key }
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = if (isSel) Color.White else TextMuted,
                                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 11.sp
                                        )
                                    )
                                }
                            }
                        }
                    }

                    if (filteredEntries.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("No transactions recorded yet", color = TextMuted)
                            }
                        }
                    } else {
                        items(
                            items = filteredEntries,
                            key = { it.id }
                        ) { entry ->
                            val matchingPayment = if (entry.voucherType.startsWith("Payment", ignoreCase = true)) {
                                detail.payments.firstOrNull { pay ->
                                    (entry.refNumber.isNotBlank() && pay.receiptNumber == entry.refNumber) ||
                                        entry.id == "pay_${pay.id}"
                                }
                            } else null
                            LedgerRowCard(
                                entry = entry,
                                dateFormat = shortDateFormat,
                                onVoidPaymentClick = matchingPayment?.let { pay ->
                                    {
                                        paymentToVoid = pay
                                        paymentVoidImpactText = "Checking invoice settlements & ledger impact..."
                                        scope.launch {
                                            val impactRes = pay.serverPaymentId?.takeIf { it > 0L }?.let { srvId ->
                                                customerRepository.getPaymentImpact(srvId).getOrNull()
                                            }
                                            paymentVoidImpactText = if (impactRes != null) {
                                                val affected = impactRes.affectedInvoices.size
                                                "Voiding ${pay.receiptNumber.ifBlank { "Payment" }} (${CurrencyFormatter.formatCurrency(pay.amount)}) will reopen $affected linked invoice(s) and update party balance."
                                            } else {
                                                "Voiding ${pay.receiptNumber.ifBlank { "Payment" }} (${CurrencyFormatter.formatCurrency(pay.amount)}) will reverse this payment from the party khata."
                                            }
                                        }
                                    }
                                }
                            )
                        }
                    }
                }

                // TAB 1: INVOICES & BILLS
                if (selectedTab == 1) {
                    if (detail.invoices.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 40.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("No bills generated yet", fontWeight = FontWeight.Bold, color = DarkNavy)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("No bills generated for this party yet", color = TextMuted, fontSize = 12.sp)
                                }
                            }
                        }
                    } else {
                        items(
                            items = detail.invoices,
                            key = { it.id }
                        ) { inv ->
                            PartyInvoiceCard(
                                invoice = inv,
                                onPreviewClick = {
                                    onNavigateToDocumentDetail("invoice", inv.id)
                                },
                                onPrintClick = {
                                    Toast.makeText(context, "Printing Invoice ${inv.invoiceNumber} via Bluetooth", Toast.LENGTH_SHORT).show()
                                },
                                onReceivePaymentClick = if (inv.balanceDue > 0.01 && !inv.status.equals("PAID", ignoreCase = true)) {
                                    {
                                        invoiceForPayment = inv
                                        showPaymentInDialog = true
                                    }
                                } else null
                            )
                        }
                    }
                }

                // TAB 2: QUOTATIONS / ESTIMATES
                if (selectedTab == 2) {
                    if (detail.quotations.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 40.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("No quotations issued yet", fontWeight = FontWeight.Bold, color = DarkNavy)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("No quotations issued for this party yet", color = TextMuted, fontSize = 12.sp)
                                }
                            }
                        }
                    } else {
                        items(
                            items = detail.quotations,
                            key = { it.id }
                        ) { quote ->
                            PartyQuotationCard(
                                quotation = quote,
                                onConvertClick = {
                                    onNavigateToCreateInvoice(quote.customerName, quote.customerPhone, partyId)
                                },
                                onClick = {
                                    onNavigateToDocumentDetail("quotation", quote.id)
                                }
                            )
                        }
                    }
                }

                // TAB 3: MERCHANT BUSINESS PROFILE & KYC
                if (selectedTab == 3) {
                    item {
                        ChopdaCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 14.dp,
                            borderColor = BorderStrokeDark,
                            backgroundColor = MidnightCardSurface
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "MERCHANT BUSINESS PROFILE & KYC",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = BrandPrimaryBlue,
                                            letterSpacing = 0.8.sp,
                                            fontSize = 11.sp
                                        )
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(BrandAccentSoft)
                                                .clickable { showEditPartyDialog = true }
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = "✎ Edit",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = BrandPrimaryBlue,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp
                                                )
                                            )
                                        }
                                        StatusPill(
                                            text = customer.partyType.ifBlank { "CUSTOMER" },
                                            textColor = EmeraldJama,
                                            backgroundColor = EmeraldJama.copy(alpha = 0.12f)
                                        )
                                    }
                                }

                                HorizontalDivider(color = BorderStrokeDark, thickness = 0.8.dp)

                                PartyDetailField(label = "Party / Firm Name", value = customer.companyName.ifBlank { customer.name })
                                PartyDetailField(label = "Contact Phone", value = customer.phone.ifBlank { "—" })
                                PartyDetailField(label = "GSTIN", value = customer.gstin.ifBlank { "Not Registered" })
                                PartyDetailField(label = "PAN", value = customer.pan.ifBlank { "—" })
                                PartyDetailField(label = "City / State", value = "${customer.city.ifBlank { "Surat" }}, ${customer.state.ifBlank { "Gujarat" }}")
                                PartyDetailField(label = "Billing Address", value = customer.address.ifBlank { "—" })
                                PartyDetailField(label = "Credit Limit", value = if (customer.creditLimit > 0) "₹ ${customer.creditLimit.toInt()}" else "No Credit Limit")
                                if (customer.leadNotes.isNotBlank()) {
                                    PartyDetailField(label = "Khata Notes", value = customer.leadNotes)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal Dialog: Record Payment In (જમા)
    if (showPaymentInDialog) {
        val unpaidInvoices = partyDetail?.invoices?.filter {
            !it.status.equals("PAID", ignoreCase = true) && it.balanceDue > 0.01
        } ?: emptyList()
        RecordPaymentDialog(
            isJama = true,
            partyName = partyDetail?.customer?.name ?: "Customer",
            unpaidInvoices = unpaidInvoices,
            initialInvoiceId = invoiceForPayment?.id,
            onDismiss = {
                showPaymentInDialog = false
                invoiceForPayment = null
            },
            onConfirm = { amount, mode, notes, selectedInvoice ->
                scope.launch {
                    customerRepository.recordPayment(
                        companyId = activeCompany.id,
                        customerId = partyId,
                        amount = amount,
                        isJama = true,
                        paymentMode = mode,
                        notes = notes,
                        invoiceId = selectedInvoice?.id,
                        orderId = selectedInvoice?.serverOrderId,
                        invoiceNumber = selectedInvoice?.invoiceNumber
                    )
                    showPaymentInDialog = false
                    invoiceForPayment = null
                    val againstText = if (selectedInvoice != null) " against ${selectedInvoice.invoiceNumber}" else ""
                    Toast.makeText(context, "✅ Recorded + ${CurrencyFormatter.formatCurrency(amount)}$againstText Payment In", Toast.LENGTH_SHORT).show()
                }
            },
            onConfirmWithAllocations = { amount, mode, notes, selectedInvoice, allocations ->
                scope.launch {
                    customerRepository.recordPayment(
                        companyId = activeCompany.id,
                        customerId = partyId,
                        amount = amount,
                        isJama = true,
                        paymentMode = mode,
                        notes = notes,
                        invoiceId = selectedInvoice?.id,
                        orderId = selectedInvoice?.serverOrderId,
                        invoiceNumber = selectedInvoice?.invoiceNumber,
                        allocations = allocations
                    )
                    showPaymentInDialog = false
                    invoiceForPayment = null
                    val againstText = if (!allocations.isNullOrEmpty()) {
                        " (Allocated across ${allocations.size} bills)"
                    } else if (selectedInvoice != null) {
                        " against ${selectedInvoice.invoiceNumber}"
                    } else ""
                    Toast.makeText(context, "✅ Recorded + ${CurrencyFormatter.formatCurrency(amount)}$againstText Payment In", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    // Modal Dialog: Record Payment Out (Supplier Payment / Debt Settlement)
    if (showPaymentOutDialog) {
        RecordPaymentOutDialog(
            companyId = activeCompany.id,
            partyId = partyId,
            partyName = partyDetail?.customer?.companyName?.ifBlank { partyDetail?.customer?.name } ?: partyDetail?.customer?.name ?: "Supplier",
            currentBalanceDue = Math.abs(partyDetail?.netOutstanding ?: 0.0),
            customerRepository = customerRepository,
            onDismiss = { showPaymentOutDialog = false },
            onPaymentRecorded = {
                showPaymentOutDialog = false
            }
        )
    }

    // Modal Dialog: Record Inward Purchase (Vendor Stock Purchase)
    if (showRecordPurchaseDialog && purchaseRepository != null) {
        RecordPurchaseDialog(
            companyId = activeCompany.id,
            supplierId = partyId,
            supplierName = partyDetail?.customer?.companyName?.ifBlank { partyDetail?.customer?.name ?: "" } ?: partyDetail?.customer?.name ?: "Supplier",
            purchaseRepository = purchaseRepository,
            onDismiss = { showRecordPurchaseDialog = false },
            onPurchaseRecorded = {
                showRecordPurchaseDialog = false
            }
        )
    }

    // Modal Dialog: WhatsApp Payment Reminder with Direct NPCI UPI Link
    if (showPaymentReminderDialog) {
        val cust = partyDetail?.customer
        val netBal = partyDetail?.netOutstanding ?: 0.0
        PaymentReminderDialog(
            partyName = cust?.companyName?.ifBlank { cust.name } ?: cust?.name ?: "Customer",
            partyPhone = cust?.phone ?: "",
            outstandingAmount = netBal,
            activeCompany = activeCompany,
            onSendBotStatement = {
                scope.launch {
                    val res = customerRepository.sendStatementViaCompanyWhatsApp(partyId)
                    Toast.makeText(
                        context,
                        res.getOrNull() ?: (res.exceptionOrNull()?.message ?: "Could not dispatch bot statement"),
                        Toast.LENGTH_LONG
                    ).show()
                }
            },
            onDismiss = { showPaymentReminderDialog = false }
        )
    }

    if (paymentToVoid != null) {
        val pay = paymentToVoid!!
        com.digitalchopda.app.core.designsystem.ChopdaConfirmDialog(
            onDismissRequest = { paymentToVoid = null },
            title = "Void Payment ${pay.receiptNumber.ifBlank { "" }}?",
            message = paymentVoidImpactText ?: "This will reverse ${CurrencyFormatter.formatCurrency(pay.amount)}.",
            confirmText = "Void Payment",
            isDanger = true,
            onConfirm = {
                paymentToVoid = null
                scope.launch {
                    val res = billingRepository.voidPayment(pay.id)
                    if (res.isSuccess) {
                        val targetServerId = partyDetail?.customer?.serverContactId?.takeIf { it > 0L }
                        if (targetServerId != null) {
                            customerRepository.fetchCustomerLedger(targetServerId).getOrNull()?.let { serverLedger = it }
                        }
                        Toast.makeText(context, "Payment voided & khata updated", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, res.exceptionOrNull()?.message ?: "Failed to void payment", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )
    }

    if (showDeletePartyDialog && partyDetail?.customer != null) {
        val cust = partyDetail.customer
        com.digitalchopda.app.core.designsystem.ChopdaConfirmDialog(
            onDismissRequest = { showDeletePartyDialog = false },
            title = "Delete ${cust.name}?",
            message = "If this party has existing invoices, payments, or challans, permanent deletion is blocked for accounting integrity.",
            confirmText = "Delete Party",
            isDanger = true,
            onConfirm = {
                showDeletePartyDialog = false
                scope.launch {
                    val res = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                        customerRepository.deleteOrArchiveCustomer(cust.id, archive = false)
                    }
                    if (res.isSuccess) {
                        Toast.makeText(context, res.getOrNull() ?: "Party deleted", Toast.LENGTH_SHORT).show()
                        onNavigateBack()
                    } else {
                        val msg = res.exceptionOrNull()?.message ?: "Cannot delete party."
                        if (msg.contains("archive", ignoreCase = true) || msg.contains("transactions", ignoreCase = true)) {
                            archivePromptMessage = msg
                        } else {
                            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                        }
                    }
                }
            }
        )
    }

    if (archivePromptMessage != null && partyDetail?.customer != null) {
        val cust = partyDetail.customer
        com.digitalchopda.app.core.designsystem.ChopdaConfirmDialog(
            onDismissRequest = { archivePromptMessage = null },
            title = "Cannot Permanently Delete",
            message = archivePromptMessage!!,
            confirmText = "Archive Party",
            isDanger = false,
            onConfirm = {
                archivePromptMessage = null
                scope.launch {
                    val res = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                        customerRepository.deleteOrArchiveCustomer(cust.id, archive = true)
                    }
                    if (res.isSuccess) {
                        Toast.makeText(context, "Party archived successfully", Toast.LENGTH_SHORT).show()
                        onNavigateBack()
                    } else {
                        Toast.makeText(context, res.exceptionOrNull()?.message ?: "Archive failed", Toast.LENGTH_LONG).show()
                    }
                }
            }
        )
    }

    SubscriptionPlansDialog(
        isOpen = showSubscriptionDialog,
        currentPlanTier = activeCompany.plan,
        firmName = activeCompany.firmName,
        onDismissRequest = { showSubscriptionDialog = false }
    )

    if (showEditPartyDialog && partyDetail?.customer != null) {
        val cust = partyDetail.customer
        AddEditPartyDialog(
            companyId = activeCompany.id,
            party = cust,
            onLookupGstin = { gstin -> customerRepository.lookupGstin(gstin) },
            onDismiss = { showEditPartyDialog = false },
            onSave = { edited ->
                scope.launch {
                    val res = customerRepository.updatePartyDetails(
                        customerId = cust.id,
                        name = edited.name,
                        phone = edited.phone,
                        partyType = edited.partyType,
                        partyTag = edited.partyTag,
                        creditLimit = edited.creditLimit,
                        gstin = edited.gstin,
                        pan = edited.pan,
                        address = edited.address,
                        city = edited.city,
                        state = edited.state
                    )
                    if (res.isSuccess) {
                        showEditPartyDialog = false
                        val targetServerId = cust.serverContactId?.takeIf { it > 0L }
                        if (targetServerId != null) {
                            customerRepository.fetchCustomerLedger(targetServerId).getOrNull()?.let { serverLedger = it }
                        }
                        Toast.makeText(context, "✓ Party details updated", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, res.exceptionOrNull()?.message ?: "Update failed", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )
    }

    ChopdaDocumentProgressOverlay(
        visible = isGeneratingStatementPdf,
        docBadge = "STATEMENT",
        title = "Preparing Account Statement...",
        subtitle = "Loading ledger entries and tax summary",
        onCancel = {
            statementPdfJob?.cancel()
            statementPdfJob = null
            isGeneratingStatementPdf = false
        }
    )
}

@Composable
private fun LedgerRowCard(
    entry: PartyLedgerEntry,
    dateFormat: SimpleDateFormat,
    onVoidPaymentClick: (() -> Unit)? = null
) {
    val isCredit = entry.credit > 0
    ChopdaCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 12.dp,
        borderColor = BorderStrokeDark,
        backgroundColor = MidnightCardSurface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = entry.voucherType,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (isCredit) EmeraldJama else if (entry.debit > 0) RubyUdhar else DarkNavy,
                            fontSize = 13.5.sp
                        )
                    )
                    if (entry.refNumber.isNotBlank()) {
                        Text(
                            text = "• ${entry.refNumber}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TextSubtle,
                                fontSize = 11.sp
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = entry.particulars,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = DarkNavy,
                        fontSize = 12.sp
                    ),
                    maxLines = 1
                )
                    Text(
                        text = dateFormat.format(Date(entry.date)),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextMuted,
                            fontSize = 10.5.sp
                        )
                    )
                    if (onVoidPaymentClick != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Void Receipt",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = RubyUdhar,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp
                            ),
                            modifier = Modifier.clickable { onVoidPaymentClick() }
                        )
                    }
                }

            Column(horizontalAlignment = Alignment.End) {
                if (entry.debit > 0) {
                    Text(
                        text = "- ${CurrencyFormatter.formatCurrency(entry.debit)}",
                        textAlign = TextAlign.End,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = RubyUdhar,
                            fontSize = 14.sp
                        )
                    )
                }
                if (entry.credit > 0) {
                    Text(
                        text = "+ ${CurrencyFormatter.formatCurrency(entry.credit)}",
                        textAlign = TextAlign.End,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = EmeraldJama,
                            fontSize = 14.sp
                        )
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Bal: ${CurrencyFormatter.formatCurrency(entry.runningBalance)}",
                    textAlign = TextAlign.End,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TextSubtle,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp
                    )
                )
            }
        }
    }
}

@Composable
private fun PartyInvoiceCard(
    invoice: InvoiceEntity,
    onPreviewClick: () -> Unit,
    onPrintClick: () -> Unit,
    onReceivePaymentClick: (() -> Unit)? = null
) {
    val isFullyPaid = invoice.status.equals("PAID", ignoreCase = true) || invoice.balanceDue <= 0.01
    val effectiveStatus = when {
        invoice.balanceDue <= 0.01 || invoice.status.equals("PAID", ignoreCase = true) -> "PAID"
        invoice.paidAmount > 0.0 || invoice.status.equals("PARTIAL", ignoreCase = true) -> "PARTIAL"
        else -> invoice.status.ifBlank { "UNPAID" }
    }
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
                        text = invoice.invoiceNumber,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = DarkNavy,
                            fontSize = 15.sp
                        )
                    )
                    Text(
                        text = invoice.itemsSummary,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextSubtle,
                            fontSize = 12.sp
                        ),
                        maxLines = 1
                    )
                }

                StatusPill(
                    text = effectiveStatus,
                    textColor = when (effectiveStatus) {
                        "PAID" -> EmeraldJama
                        "PARTIAL" -> BrandPrimaryBlue
                        else -> RubyUdhar
                    },
                    backgroundColor = when (effectiveStatus) {
                        "PAID" -> EmeraldJama.copy(alpha = 0.12f)
                        "PARTIAL" -> BrandPrimaryBlue.copy(alpha = 0.12f)
                        else -> RubyUdhar.copy(alpha = 0.12f)
                    }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = BorderStrokeDark, thickness = 0.8.dp)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "₹ ${invoice.grandTotal.toInt()}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            color = DarkNavy,
                            fontSize = 16.sp
                        )
                    )
                    if (!isFullyPaid && invoice.balanceDue > 0.01) {
                        Text(
                            text = "Due: ₹ ${String.format(java.util.Locale.US, "%.2f", invoice.balanceDue)}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = RubyUdhar,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp
                            )
                        )
                    } else {
                        Text(
                            text = "✓ Paid in Full",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = EmeraldJama,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp
                            )
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!isFullyPaid && invoice.balanceDue > 0.01 && onReceivePaymentClick != null) {
                        Button(
                            onClick = onReceivePaymentClick,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldJama),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowDownward,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("Receive", fontSize = 11.5.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }

                    OutlinedButton(
                        onClick = onPreviewClick,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Visibility,
                            contentDescription = null,
                            tint = BrandPrimaryBlue,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("View PDF", fontSize = 11.5.sp, color = BrandPrimaryBlue)
                    }

                    OutlinedButton(
                        onClick = onPrintClick,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Print,
                            contentDescription = null,
                            tint = DarkNavy,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Print", fontSize = 11.5.sp, color = DarkNavy)
                    }
                }
            }
        }
    }
}

@Composable
private fun PartyQuotationCard(
    quotation: QuotationEntity,
    onConvertClick: () -> Unit,
    onClick: () -> Unit = {}
) {
    ChopdaCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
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
                        text = quotation.quotationNumber,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = DarkNavy,
                            fontSize = 15.sp
                        )
                    )
                    Text(
                        text = quotation.itemsSummary,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextSubtle,
                            fontSize = 12.sp
                        ),
                        maxLines = 1
                    )
                }

                StatusPill(
                    text = quotation.status,
                    textColor = BrandPrimaryBlue,
                    backgroundColor = BrandPrimaryBlue.copy(alpha = 0.12f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = BorderStrokeDark, thickness = 0.8.dp)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "₹ ${quotation.grandTotal.toInt()}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Black,
                        color = DarkNavy,
                        fontSize = 16.sp
                    )
                )

                Button(
                    onClick = onConvertClick,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue),
                    modifier = Modifier.height(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Transform,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("⚡ Convert to Bill", fontSize = 11.5.sp, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun PartyDetailField(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = TextSubtle,
                fontSize = 12.sp
            )
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.SemiBold,
                color = DarkNavy,
                fontSize = 13.sp
            )
        )
    }
}
