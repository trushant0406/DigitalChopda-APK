package com.digitalchopda.shared.presentation.billing

import com.digitalchopda.shared.LocalChopdaContainer
import com.digitalchopda.shared.platformFormatDate

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalchopda.shared.core.designsystem.BentoAmberTint
import com.digitalchopda.shared.core.designsystem.BentoAmberInk
import com.digitalchopda.shared.core.designsystem.BentoBlueTint
import com.digitalchopda.shared.core.designsystem.BentoBlueInk
import com.digitalchopda.shared.core.designsystem.BentoEmeraldTint
import com.digitalchopda.shared.core.designsystem.BentoEmeraldInk
import com.digitalchopda.shared.core.designsystem.BentoRoseInk
import com.digitalchopda.shared.core.designsystem.BentoRoseTint
import com.digitalchopda.shared.core.designsystem.BrandAccentSoft
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk
import com.digitalchopda.shared.core.designsystem.ChopdaBorder
import com.digitalchopda.shared.core.designsystem.ChopdaBorderSubtle
import com.digitalchopda.shared.core.designsystem.ChopdaCanvas
import com.digitalchopda.shared.core.designsystem.ChopdaCircleBackButton
import com.digitalchopda.shared.core.designsystem.ChopdaGroupedCard
import com.digitalchopda.shared.core.designsystem.ChopdaPillBadge
import com.digitalchopda.shared.core.designsystem.ChopdaStatusChip
import com.digitalchopda.shared.core.designsystem.ChopdaSurface
import com.digitalchopda.shared.core.designsystem.ChopdaSurfaceVariant
import com.digitalchopda.shared.core.designsystem.ChopdaTone
import com.digitalchopda.shared.core.designsystem.DangerRed
import com.digitalchopda.shared.core.designsystem.FONT_FEATURE_TABULAR_NUMBERS
import com.digitalchopda.shared.core.designsystem.IconEmeraldBg
import com.digitalchopda.shared.core.designsystem.IconEmeraldInk
import com.digitalchopda.shared.core.designsystem.StickyFooterBorder
import com.digitalchopda.shared.core.designsystem.StickyFooterTint
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextPrimary
import com.digitalchopda.shared.core.designsystem.getAvatarColors
import com.digitalchopda.shared.core.localization.LocalAppStrings
import com.digitalchopda.shared.network.ApiPaymentDetailResponse
import com.digitalchopda.shared.network.ApiPaymentImpactResponse
import com.digitalchopda.shared.core.network.SyncCoordinator
import com.digitalchopda.shared.data.local.entity.PaymentEntity
import com.digitalchopda.shared.data.repository.BillingRepository
import com.digitalchopda.shared.data.repository.CompanyRepository
import com.digitalchopda.shared.data.repository.CustomerRepository
import com.digitalchopda.shared.util.CurrencyFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentDetailScreen(
    paymentId: Long,
    companyRepository: CompanyRepository,
    billingRepository: BillingRepository,
    customerRepository: CustomerRepository,
    onNavigateBack: () -> Unit,
    onNavigateToDocumentDetail: (docType: String, docId: Long) -> Unit,
    onNavigateToPartyDetail: (partyId: Long, initialTab: Int) -> Unit,
    onNavigateToPdfViewer: (filePath: String, docId: Long, customerName: String, customerPhone: String, docNumber: String, docType: String, serverOrderId: Long) -> Unit = { _, _, _, _, _, _, _ -> }
) {
    val container = LocalChopdaContainer.current
    val strings = LocalAppStrings.current
    val scope = rememberCoroutineScope()

    var localPayment by remember { mutableStateOf<PaymentEntity?>(null) }
    var serverDetail by remember { mutableStateOf<ApiPaymentDetailResponse?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var isPlanExpired by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var showOverflowMenu by remember { mutableStateOf(false) }

    var showDeleteModal by remember { mutableStateOf(false) }
    var showEditModal by remember { mutableStateOf(false) }
    var isAnalyzingImpact by remember { mutableStateOf(false) }
    var isSubmittingDelete by remember { mutableStateOf(false) }
    var deleteModalError by remember { mutableStateOf<String?>(null) }
    var paymentImpact by remember { mutableStateOf<ApiPaymentImpactResponse?>(null) }

    suspend fun loadPaymentData() {
        val local = withContext(Dispatchers.Default) {
            if (paymentId < 0L) {
                billingRepository.getPaymentById(-paymentId)
            } else {
                billingRepository.resolvePayment(paymentId, preferServerId = true)
            }
        }
        localPayment = local
        isPlanExpired = withContext(Dispatchers.Default) {
            companyRepository.getActiveCompany()?.isExpired == true
        }
        val sId = local?.serverPaymentId?.takeIf { it > 0L } ?: paymentId.takeIf { it > 0L }
        if (sId != null && sId > 0L) {
            val detailRes = withContext(Dispatchers.Default) {
                billingRepository.fetchPaymentDetail(sId)
            }
            detailRes.onSuccess { serverDetail = it }
        }
        isLoading = false
    }

    LaunchedEffect(paymentId) {
        loadPaymentData()
    }

    @OptIn(kotlinx.coroutines.FlowPreview::class)
    LaunchedEffect(paymentId) {
        SyncCoordinator.events
            .debounce(300L)
            .collect { ev ->
                if (ev.entity in listOf("payments", "orders", "contacts", "fast_sync")) {
                    loadPaymentData()
                }
            }
    }

    val receiptNum = serverDetail?.payment?.receiptNumber
        ?: localPayment?.receiptNumber
        ?: "REC-$paymentId"
    val payAmount = serverDetail?.payment?.amount ?: localPayment?.amount ?: 0.0
    val unallocatedAmt = serverDetail?.payment?.unallocatedAmount ?: 0.0
    val payMode = (serverDetail?.payment?.paymentMode ?: localPayment?.paymentMode ?: "CASH").uppercase()
    val partyName = serverDetail?.payment?.customerName ?: localPayment?.customerName ?: "Customer"
    val partyPhone = serverDetail?.payment?.customerPhone ?: localPayment?.customerPhone ?: ""
    val notes = serverDetail?.payment?.notes ?: localPayment?.notes ?: ""
    val allocations = serverDetail?.allocations ?: emptyList()

    val (statusLabel, statusTone) = when {
        allocations.isNotEmpty() && unallocatedAmt <= 0.01 -> "SETTLED IN FULL" to ChopdaTone.SUCCESS
        allocations.isNotEmpty() && unallocatedAmt > 0.01 -> "SPLIT SETTLEMENT" to ChopdaTone.INFO
        serverDetail == null && (localPayment?.invoiceId != null || !localPayment?.invoiceNumber.isNullOrBlank()) ->
            "LINKED SETTLEMENT" to ChopdaTone.INFO
        else -> "ADVANCE CREDIT" to ChopdaTone.WARNING
    }

    fun openDeleteFlow() {
        if (isPlanExpired) {
            container.feedbackDriver.showToast("Subscription expired. Please renew to delete payments.", isError = true)
            return
        }
        val targetServerId = localPayment?.serverPaymentId?.takeIf { it > 0L } ?: paymentId.takeIf { it > 0L }
        showDeleteModal = true
        paymentImpact = null
        deleteModalError = null
        isSubmittingDelete = false
        if (targetServerId != null) {
            isAnalyzingImpact = true
            scope.launch {
                val res = withContext(Dispatchers.Default) {
                    billingRepository.fetchPaymentImpact(targetServerId)
                }
                paymentImpact = res.getOrNull()
                if (res.isFailure) {
                    deleteModalError = com.digitalchopda.shared.util.humanizeUserError(
                        res.exceptionOrNull()?.message,
                        "Could not analyze payment impact."
                    )
                }
                isAnalyzingImpact = false
            }
        } else {
            isAnalyzingImpact = false
        }
    }

    fun shareReceiptText() {
        val targetServerId = localPayment?.serverPaymentId?.takeIf { it > 0L } ?: paymentId.takeIf { it > 0L }
        scope.launch {
            SmartWhatsAppDispatcher.dispatch(
                container = container,
                docType = "payment",
                localId = paymentId,
                serverId = targetServerId,
                docNumber = receiptNum,
                partyName = partyName,
                partyPhone = partyPhone,
                amount = payAmount,
                companyId = container.tokenStorage.getActiveCompanyId()
            )
        }
    }

    Scaffold(
        containerColor = ChopdaCanvas,
        topBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
            TopAppBar(
                title = {
                    Column(modifier = Modifier.padding(start = 4.dp)) {
                        Text(
                            text = "Receipt $receiptNum",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        )
                        Text(
                            text = partyName,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TextMuted,
                                fontSize = 11.sp
                            )
                        )
                    }
                },
                navigationIcon = {
                    ChopdaCircleBackButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.padding(start = 12.dp, end = 6.dp)
                    )
                },
                actions = {
                        IconButton(onClick = {
                            if (isPlanExpired) {
                                container.feedbackDriver.showToast("Subscription expired. Please renew to edit payments.", isError = true)
                            } else {
                                showEditModal = true
                            }
                        }) {
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.Default.Edit,
                                contentDescription = "Edit Receipt",
                                tint = BrandPrimaryBlue
                            )
                        }
                        IconButton(onClick = {
                            scope.launch {
                                val targetServerId = localPayment?.serverPaymentId?.takeIf { it > 0L } ?: paymentId.takeIf { it > 0L }
                                if (targetServerId == null) {
                                    container.feedbackDriver.showToast("Payment is not synced yet. Showing offline receipt.")
                                }
                                val safeRecNum = com.digitalchopda.shared.core.document.PdfCacheUtils.sanitizeFilename(
                                    receiptNum.ifBlank { (targetServerId ?: paymentId).toString() }
                                )
                                var pdfPath: String? = null
                                if (targetServerId != null && targetServerId > 0L) {
                                    pdfPath = withContext(Dispatchers.Default) {
                                        billingRepository.downloadBackendPaymentReceiptPdf(
                                            paymentId = targetServerId,
                                            filename = "Receipt_$safeRecNum.pdf"
                                        )
                                    }
                                }
                                if (pdfPath.isNullOrBlank()) {
                                    pdfPath = withContext(Dispatchers.Default) {
                                        runCatching {
                                            val company = companyRepository.getActiveCompany()
                                            container.pdfStorage.generateOfflineReceiptPdf(
                                                company = company,
                                                receiptNumber = receiptNum,
                                                customerName = partyName,
                                                customerPhone = partyPhone,
                                                amount = payAmount,
                                                paymentMode = payMode,
                                                referenceNo = localPayment?.invoiceNumber.orEmpty(),
                                                notes = notes,
                                                createdAt = localPayment?.createdAt ?: 0L
                                            )
                                        }.getOrNull()
                                    }
                                }
                                if (!pdfPath.isNullOrBlank()) {
                                    onNavigateToPdfViewer(
                                        pdfPath,
                                        localPayment?.id ?: paymentId,
                                        partyName,
                                        partyPhone,
                                        receiptNum,
                                        "payment",
                                        targetServerId ?: 0L
                                    )
                                } else {
                                    container.feedbackDriver.showToast("Could not prepare receipt PDF. Please try again.", isError = true)
                                }
                            }
                        }) {
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.Default.Description,
                                contentDescription = "Receipt PDF",
                                tint = BrandPrimaryBlue
                            )
                        }
                    IconButton(onClick = { shareReceiptText() }) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share Receipt",
                            tint = BrandPrimaryBlue
                        )
                    }
                    Box {
                        IconButton(onClick = { showOverflowMenu = true }) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "More Actions",
                                tint = TextPrimary
                            )
                        }
                        DropdownMenu(
                            expanded = showOverflowMenu,
                            onDismissRequest = { showOverflowMenu = false },
                            containerColor = ChopdaSurface
                        ) {
                            DropdownMenuItem(
                                text = { Text("Share on WhatsApp", color = TextPrimary) },
                                leadingIcon = {
                                    Icon(Icons.Default.Description, contentDescription = null, tint = BentoEmeraldInk)
                                },
                                onClick = {
                                    showOverflowMenu = false
                                    shareReceiptText()
                                }
                            )
                            HorizontalDivider(color = ChopdaBorderSubtle)
                            DropdownMenuItem(
                                text = { Text("Unlink / Void Receipt", color = BentoRoseInk, fontWeight = FontWeight.SemiBold) },
                                leadingIcon = {
                                    Icon(Icons.Default.Delete, contentDescription = null, tint = BentoRoseInk)
                                },
                                onClick = {
                                    showOverflowMenu = false
                                    openDeleteFlow()
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ChopdaSurface)
            )
            HorizontalDivider(color = ChopdaBorder, thickness = 0.8.dp)
            }
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = StickyFooterTint,
                border = BorderStroke(1.dp, StickyFooterBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            if (isPlanExpired) {
                                container.feedbackDriver.showToast("Subscription expired. Please renew to delete payments.", isError = true)
                            } else {
                                openDeleteFlow()
                            }
                        },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = BentoRoseTint),
                        border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.55f))
                    ) {
                        Text("Unlink / Void", color = BentoRoseInk, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { shareReceiptText() },
                        modifier = Modifier.weight(1.25f).height(48.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    ) { innerPadding ->
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(ChopdaCanvas),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = BrandPrimaryBlue)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(ChopdaCanvas)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Hero Amount & Status Card (Receipt-style clean spacing)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = ChopdaSurface,
                    border = BorderStroke(1.dp, ChopdaBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(IconEmeraldBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ArrowDownward,
                                        contentDescription = null,
                                        tint = IconEmeraldInk,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "PAYMENT RECEIPT",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = BentoEmeraldInk,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.7.sp,
                                            fontSize = 10.sp
                                        )
                                    )
                                    ChopdaPillBadge(
                                        text = "#$receiptNum",
                                        containerColor = BrandAccentSoft,
                                        contentColor = BrandPrimaryBlueInk
                                    )
                                }
                            }
                            ChopdaStatusChip(text = statusLabel, tone = statusTone)
                        }

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = BentoEmeraldTint
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        strings.amountLabel.uppercase(),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = TextMuted,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.5.sp,
                                            fontSize = 10.sp
                                        )
                                    )
                                Text(
                                    text = CurrencyFormatter.formatCurrencyExact(payAmount),
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.Black,
                                        color = BentoEmeraldInk,
                                        fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                                    )
                                )
                                }
                                val payModePretty = payMode.trim().replace('_', ' ').split(' ').filter { it.isNotBlank() }.joinToString(" ") { w -> if (w.lowercase() in setOf("upi", "neft", "rtgs", "imps", "pos", "cod")) w.uppercase() else w.lowercase().replaceFirstChar { it.uppercase() } }
                                ChopdaStatusChip(text = payModePretty, tone = ChopdaTone.INFO)
                            }
                        }

                        if (serverDetail?.closingBalance != null) {
                            HorizontalDivider(color = ChopdaBorderSubtle)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Closing Party Balance", style = MaterialTheme.typography.bodySmall.copy(color = TextMuted))
                                Text(
                                    text = CurrencyFormatter.formatCurrencyExact(serverDetail!!.closingBalance!!),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = if (serverDetail!!.closingBalance!! > 0) BentoRoseInk else BentoEmeraldInk,
                                        fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                                    )
                                )
                            }
                        }
                    }
                }

                // Party Card
                val (avatarBg, avatarText) = getAvatarColors(partyName)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            scope.launch {
                                val localCustId = localPayment?.customerId?.takeIf { it > 0L }
                                    ?: serverDetail?.payment?.contactId?.takeIf { it > 0L }?.let { srvId ->
                                        withContext(Dispatchers.Default) {
                                            customerRepository.getCustomerByIdOrServerId(srvId)?.id
                                        }
                                    }
                                if (localCustId != null && localCustId > 0L) {
                                    onNavigateToPartyDetail(localCustId, 0)
                                }
                            }
                        },
                    shape = RoundedCornerShape(18.dp),
                    color = ChopdaSurface,
                    border = BorderStroke(1.dp, ChopdaBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(avatarBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = partyName.ifBlank { "C" }.take(1).uppercase(),
                                    color = avatarText,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    partyName,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (partyPhone.isNotBlank()) {
                                    Text(partyPhone, color = TextMuted, fontSize = 12.sp)
                                }
                            }
                        }
                        if (partyPhone.isNotBlank()) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(BentoBlueTint)
                                    .clickable { container.shareLauncher.openDialer(partyPhone) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Call,
                                    contentDescription = "Call",
                                    tint = BentoBlueInk,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }
                }

                // Tabs: Settlement Allocations | Particulars
                ChopdaGroupedCard(sectionTitle = "SETTLEMENT & DETAILS") {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(CircleShape)
                                .background(ChopdaSurfaceVariant)
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                0 to "Allocations (${allocations.size})",
                                1 to "Particulars & Audit"
                            ).forEach { (idx, label) ->
                                val isSelected = selectedTab == idx
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(CircleShape)
                                        .background(if (isSelected) BrandPrimaryBlue else Color.Transparent)
                                        .clickable { selectedTab = idx }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) Color.White else TextMuted
                                        )
                                    )
                                }
                            }
                        }

                        if (selectedTab == 0) {
                            if (unallocatedAmt > 0.01) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    color = BentoAmberTint,
                                    border = BorderStroke(1.dp, BentoAmberInk.copy(alpha = 0.35f))
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Unallocated Advance Credit", color = BentoAmberInk, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text(
                                            CurrencyFormatter.formatINR(unallocatedAmt),
                                            color = BentoAmberInk,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 13.sp,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                                        )
                                    }
                                }
                            }
                            if (allocations.isEmpty()) {
                                Text(
                                    text = localPayment?.invoiceNumber?.takeIf { it.isNotBlank() }?.let {
                                        "Settled against $it"
                                    } ?: "Recorded as On-Account Advance in customer Khata.",
                                    style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                                )
                            } else {
                                allocations.forEach { alloc ->
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                scope.launch {
                                                    val company = companyRepository.getActiveCompany()
                                                    val localInv = withContext(Dispatchers.Default) {
                                                        billingRepository.getInvoiceByServerOrderId(alloc.orderId)
                                                            ?.takeIf { it.companyId == company.id }
                                                            ?: billingRepository.getInvoiceById(alloc.orderId)
                                                                ?.takeIf { it.companyId == company.id }
                                                    }
                                                    if (localInv != null) {
                                                        onNavigateToDocumentDetail("invoice", localInv.id)
                                                    } else {
                                                        container.feedbackDriver.showToast("Invoice ${alloc.invoiceNumber ?: "#${alloc.orderId}"} is still syncing.")
                                                    }
                                                }
                                            },
                                        shape = RoundedCornerShape(16.dp),
                                        color = ChopdaCanvas,
                                        border = BorderStroke(1.dp, ChopdaBorder)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(
                                                    text = alloc.invoiceNumber ?: "INV-${alloc.orderId}",
                                                    color = TextPrimary,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp
                                                )
                                                Text(
                                                    text = "Bill Total: ${CurrencyFormatter.formatINR(alloc.grandTotal)}",
                                                    color = TextMuted,
                                                    fontSize = 11.sp,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                                                )
                                            }
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text(
                                                    text = CurrencyFormatter.formatINR(alloc.totalSettledAmount),
                                                    color = BentoEmeraldInk,
                                                    fontWeight = FontWeight.Black,
                                                    fontSize = 14.sp,
                                                    style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                                                )
                                                if (alloc.discountAmount > 0.01 || alloc.tdsAmount > 0.01) {
                                                    Text(
                                                        text = "Disc/TDS: ${CurrencyFormatter.formatINR(alloc.discountAmount + alloc.tdsAmount)}",
                                                        color = BrandPrimaryBlueInk,
                                                        fontSize = 10.sp,
                                                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            val tsText = localPayment?.createdAt?.let { platformFormatDate(it, "dd MMM yyyy, hh:mm a") }
                                ?: serverDetail?.payment?.paidAt?.take(16)
                                ?: "—"
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Receipt Date", color = TextMuted, fontSize = 12.5.sp)
                                    Text(tsText, color = TextPrimary, fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
                                }
                                HorizontalDivider(color = ChopdaBorderSubtle)
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Payment Mode", color = TextMuted, fontSize = 12.5.sp)
                                    val payModeDisplay = payMode.trim().replace('_', ' ').split(' ').filter { it.isNotBlank() }.joinToString(" ") { w -> if (w.lowercase() in setOf("upi", "neft", "rtgs", "imps", "pos", "cod")) w.uppercase() else w.lowercase().replaceFirstChar { it.uppercase() } }
                                    Text(payModeDisplay, color = TextPrimary, fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
                                }
                                HorizontalDivider(color = ChopdaBorderSubtle)
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Sync Status", color = TextMuted, fontSize = 12.5.sp)
                                    val pmtSync = (localPayment?.syncStatus ?: "SYNCED").uppercase()
                                    val pmtSyncColor = when (pmtSync) {
                                        "FAILED" -> BentoRoseInk
                                        "PENDING_SYNC", "SYNCING" -> BentoAmberInk
                                        else -> BentoEmeraldInk
                                    }
                                    val pmtSyncLabel = pmtSync.replace('_', ' ').split(' ').filter { it.isNotBlank() }.joinToString(" ") { it.lowercase().replaceFirstChar { c -> c.uppercase() } }
                                    Text(pmtSyncLabel, color = pmtSyncColor, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                                }
                                if (notes.isNotBlank()) {
                                    HorizontalDivider(color = ChopdaBorderSubtle)
                                    Text(strings.noteLabel, color = TextMuted, fontSize = 11.sp)
                                    Text(notes, color = TextPrimary, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeleteModal) {
        val (targetLocalId, targetServerId) = resolvePaymentTargetIds(
            localPayment = localPayment,
            fallbackId = if (paymentId < 0L) -paymentId else paymentId,
            preferServerId = paymentId > 0L
        )
        DeletePaymentModal(
            receiptNumber = receiptNum,
            amount = payAmount,
            paymentMode = payMode,
            paidAt = serverDetail?.payment?.paidAt,
            paidAtMillis = localPayment?.createdAt,
            partyName = partyName,
            isAnalyzing = isAnalyzingImpact,
            impact = paymentImpact,
            isSubmitting = isSubmittingDelete,
            errorMessage = deleteModalError,
            onDismiss = {
                if (!isSubmittingDelete) {
                    showDeleteModal = false
                    deleteModalError = null
                }
            },
            onConfirm = { keepInLedger, reason ->
                isSubmittingDelete = true
                deleteModalError = null
                scope.launch {
                    try {
                        val res = withContext(Dispatchers.Default) {
                            billingRepository.voidOrUnlinkPaymentByTarget(
                                localPaymentId = targetLocalId,
                                serverPaymentId = targetServerId,
                                keepInLedger = keepInLedger,
                                reason = reason,
                                companyIdHint = localPayment?.companyId
                            )
                        }
                        if (res.isSuccess) {
                            showDeleteModal = false
                            if (keepInLedger) {
                                container.feedbackDriver.showToast("Receipt unlinked & retained as customer advance")
                                loadPaymentData()
                            } else {
                                container.feedbackDriver.showToast("Receipt voided & reversed")
                                onNavigateBack()
                            }
                        } else {
                            deleteModalError = com.digitalchopda.shared.util.humanizeUserError(
                                res.exceptionOrNull()?.message,
                                if (keepInLedger) "Could not unlink receipt." else "Could not void receipt."
                            )
                        }
                    } finally {
                        isSubmittingDelete = false
                    }
                }
            }
        )
    }

    if (showEditModal) {
        var editAmountStr by remember(payAmount) { mutableStateOf(if (payAmount > 0.0) payAmount.toString() else "") }
        var editMode by remember(payMode) {
            val lower = payMode.lowercase()
            mutableStateOf(
                when {
                    lower.contains("bank") -> "bank_transfer"
                    lower in setOf("cash", "upi", "cheque", "card", "petty_cash") -> lower
                    else -> "cash"
                }
            )
        }
        val existingRefNo = serverDetail?.payment?.referenceNo.orEmpty()
        var editRefNo by remember(existingRefNo) { mutableStateOf(existingRefNo) }
        var editNotes by remember(notes) { mutableStateOf(notes) }
        var isUpdating by remember { mutableStateOf(false) }

        com.digitalchopda.shared.core.designsystem.ChopdaModalDialog(
            onDismissRequest = { if (!isUpdating) showEditModal = false },
            title = "Edit Receipt $receiptNum",
            subtitle = partyName
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = editAmountStr,
                    onValueChange = { raw ->
                        val filtered = buildString {
                            var hasDot = false
                            for (ch in raw) {
                                when {
                                    ch.isDigit() -> append(ch)
                                    ch == '.' && !hasDot -> {
                                        hasDot = true
                                        append(ch)
                                    }
                                }
                            }
                        }
                        editAmountStr = filtered
                    },
                    label = { Text(strings.amountLabel) },
                    singleLine = true,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                    listOf("cash" to "Cash", "upi" to "UPI", "bank_transfer" to "Bank", "cheque" to "Cheque", "card" to "Card", "petty_cash" to "Petty").forEach { (mKey, mLabel) ->
                        val sel = editMode == mKey
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (sel) BrandAccentSoft else ChopdaSurfaceVariant)
                                .border(1.dp, if (sel) BrandPrimaryBlue else ChopdaBorder, CircleShape)
                                .clickable { editMode = mKey }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(mLabel, color = if (sel) BrandPrimaryBlueInk else TextMuted, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
                OutlinedTextField(
                    value = editRefNo,
                    onValueChange = { editRefNo = it },
                    label = { Text("Reference / UTR No.") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = editNotes,
                    onValueChange = { editNotes = it },
                    label = { Text(strings.noteLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { showEditModal = false },
                        enabled = !isUpdating,
                        shape = CircleShape,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancel", color = TextMuted)
                    }
                    Button(
                        onClick = {
                            if (isPlanExpired) {
                                container.feedbackDriver.showToast("Subscription expired. Please renew to edit payments.", isError = true)
                                return@Button
                            }
                            val amt = editAmountStr.toDoubleOrNull() ?: 0.0
                            if (amt <= 0.0) {
                                container.feedbackDriver.showToast("Enter valid amount")
                                return@Button
                            }
                            val targetServerId = localPayment?.serverPaymentId?.takeIf { it > 0L } ?: paymentId.takeIf { it > 0L }
                            if (targetServerId == null) {
                                container.feedbackDriver.showToast("Connect to the internet to edit this payment.", isError = true)
                                return@Button
                            }
                            isUpdating = true
                            scope.launch {
                                try {
                                    val res = withContext(Dispatchers.Default) {
                                        customerRepository.updatePayment(
                                            serverPaymentId = targetServerId,
                                            amount = amt,
                                            paymentMode = editMode,
                                            referenceNo = editRefNo.trim().ifBlank { null },
                                            notes = editNotes.trim().ifBlank { null }
                                        )
                                    }
                                    res.onSuccess {
                                        showEditModal = false
                                        container.feedbackDriver.showToast("Payment updated")
                                        loadPaymentData()
                                    }.onFailure { err ->
                                        container.feedbackDriver.showToast(
                                            com.digitalchopda.shared.util.humanizeUserError(err.message, "Could not update payment."),
                                            isError = true
                                        )
                                    }
                                } finally {
                                    isUpdating = false
                                }
                            }
                        },
                        enabled = !isUpdating,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue),
                        modifier = Modifier.weight(1.3f)
                    ) {
                        Text(if (isUpdating) "Saving..." else "Save Changes", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
