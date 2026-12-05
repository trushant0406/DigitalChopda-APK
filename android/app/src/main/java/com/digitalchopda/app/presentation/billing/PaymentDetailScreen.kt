package com.digitalchopda.app.presentation.billing

import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalchopda.app.core.designsystem.BorderStrokeDark
import com.digitalchopda.app.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.app.core.designsystem.BrandPrimaryBlueInk
import com.digitalchopda.app.core.designsystem.ChopdaStatusChip
import com.digitalchopda.app.core.designsystem.ChopdaTone
import com.digitalchopda.app.core.designsystem.DangerRed
import com.digitalchopda.app.core.designsystem.DeepObsidianCanvas
import com.digitalchopda.app.core.designsystem.EmeraldJama
import com.digitalchopda.app.core.designsystem.MidnightCardSurface
import com.digitalchopda.app.core.designsystem.RubyUdhar
import com.digitalchopda.app.core.designsystem.TextMuted
import com.digitalchopda.app.core.designsystem.TextPrimary
import com.digitalchopda.app.core.designsystem.TextSubtle
import com.digitalchopda.app.core.designsystem.TextWhite
import com.digitalchopda.app.core.designsystem.WarningAmber
import com.digitalchopda.app.core.document.UniversalShareEngine
import com.digitalchopda.app.core.network.ApiPaymentDetailResponse
import com.digitalchopda.app.core.network.ApiPaymentImpactResponse
import com.digitalchopda.app.core.network.SyncCoordinator
import com.digitalchopda.app.data.local.entity.PaymentEntity
import com.digitalchopda.app.data.repository.BillingRepository
import com.digitalchopda.app.data.repository.CompanyRepository
import com.digitalchopda.app.data.repository.CustomerRepository
import com.digitalchopda.app.util.CurrencyFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentDetailScreen(
    paymentId: Long,
    companyRepository: CompanyRepository,
    billingRepository: BillingRepository,
    customerRepository: CustomerRepository,
    onNavigateBack: () -> Unit,
    onNavigateToDocumentDetail: (docType: String, docId: Long) -> Unit,
    onNavigateToPartyDetail: (partyId: Long, initialTab: Int) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }

    var localPayment by remember { mutableStateOf<PaymentEntity?>(null) }
    var serverDetail by remember { mutableStateOf<ApiPaymentDetailResponse?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var showOverflowMenu by remember { mutableStateOf(false) }

    var showDeleteModal by remember { mutableStateOf(false) }
    var showEditModal by remember { mutableStateOf(false) }
    var isAnalyzingImpact by remember { mutableStateOf(false) }
    var paymentImpact by remember { mutableStateOf<ApiPaymentImpactResponse?>(null) }

    suspend fun loadPaymentData() {
        val local = withContext(Dispatchers.IO) {
            billingRepository.getPaymentById(paymentId)
                ?: billingRepository.getPaymentByServerId(paymentId)
        }
        localPayment = local
        val sId = local?.serverPaymentId ?: paymentId.takeIf { it > 0L }
        if (sId != null && sId > 0L) {
            val detailRes = withContext(Dispatchers.IO) {
                billingRepository.fetchPaymentDetail(sId)
            }
            detailRes.onSuccess { serverDetail = it }
        }
        isLoading = false
    }

    LaunchedEffect(paymentId) {
        loadPaymentData()
    }

    LaunchedEffect(paymentId) {
        SyncCoordinator.events.collect { ev ->
            if (ev.entity in listOf("payments", "orders", "contacts")) {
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
        else -> "ADVANCE CREDIT" to ChopdaTone.WARNING
    }

    fun openDeleteFlow() {
        val targetId = localPayment?.serverPaymentId ?: paymentId
        showDeleteModal = true
        isAnalyzingImpact = true
        paymentImpact = null
        scope.launch {
            val res = withContext(Dispatchers.IO) {
                billingRepository.fetchPaymentImpact(targetId)
            }
            paymentImpact = res.getOrNull()
            isAnalyzingImpact = false
        }
    }

    fun shareReceiptText() {
        val msg = "Payment Receipt $receiptNum\nParty: $partyName\nAmount: ${CurrencyFormatter.formatCurrencyExact(payAmount)}\nMode: $payMode"
        UniversalShareEngine.shareTextMessage(
            context = context,
            message = msg,
            recipientPhone = partyPhone,
            chooserTitle = "Share Receipt $receiptNum"
        )
    }

    Scaffold(
        topBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
            TopAppBar(
                title = {
                    Text(
                        text = "Receipt $receiptNum",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showEditModal = true }) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.Edit,
                            contentDescription = "Edit Receipt",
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
                            containerColor = MidnightCardSurface
                        ) {
                            DropdownMenuItem(
                                text = { Text("Share on WhatsApp", color = TextPrimary) },
                                leadingIcon = {
                                    Icon(Icons.Default.Description, contentDescription = null, tint = EmeraldJama)
                                },
                                onClick = {
                                    showOverflowMenu = false
                                    shareReceiptText()
                                }
                            )
                            HorizontalDivider(color = BorderStrokeDark)
                            DropdownMenuItem(
                                text = { Text("Unlink / Void Receipt", color = DangerRed, fontWeight = FontWeight.SemiBold) },
                                leadingIcon = {
                                    Icon(Icons.Default.Delete, contentDescription = null, tint = DangerRed)
                                },
                                onClick = {
                                    showOverflowMenu = false
                                    openDeleteFlow()
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MidnightCardSurface)
            )
            HorizontalDivider(color = BorderStrokeDark, thickness = 0.8.dp)
            }
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MidnightCardSurface,
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderStrokeDark)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { openDeleteFlow() },
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, DangerRed)
                    ) {
                        Text("Unlink / Void", color = DangerRed, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { shareReceiptText() },
                        modifier = Modifier.weight(1.2f).height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue)
                    ) {
                        Text("Share Receipt", color = Color.White, fontWeight = FontWeight.Bold)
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
                    .background(DeepObsidianCanvas),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = BrandPrimaryBlue)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(DeepObsidianCanvas)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Hero Amount & Status Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MidnightCardSurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderStrokeDark)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "PAYMENT RECEIPT",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = TextSubtle,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.8.sp
                                    )
                                )
                                Text(
                                    text = receiptNum,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Black,
                                        color = TextWhite
                                    )
                                )
                            }
                            ChopdaStatusChip(text = statusLabel, tone = statusTone)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column {
                                Text("Amount Received", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted))
                                Text(
                                    text = CurrencyFormatter.formatCurrencyExact(payAmount),
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.Black,
                                        color = EmeraldJama
                                    )
                                )
                            }
                            ChopdaStatusChip(text = payMode, tone = ChopdaTone.INFO)
                        }

                        if (serverDetail?.closingBalance != null) {
                            HorizontalDivider(color = BorderStrokeDark)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Closing Party Balance", style = MaterialTheme.typography.bodySmall.copy(color = TextMuted))
                                Text(
                                    text = CurrencyFormatter.formatCurrencyExact(serverDetail!!.closingBalance!!),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = if (serverDetail!!.closingBalance!! > 0) RubyUdhar else EmeraldJama
                                    )
                                )
                            }
                        }
                    }
                }

                // Party Card
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val localCustId = localPayment?.customerId
                            if (localCustId != null && localCustId > 0L) {
                                onNavigateToPartyDetail(localCustId, 0)
                            }
                        },
                    shape = RoundedCornerShape(16.dp),
                    color = MidnightCardSurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderStrokeDark)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(BrandPrimaryBlue.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = partyName.take(1).uppercase(),
                                    color = BrandPrimaryBlueInk,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(partyName, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                if (partyPhone.isNotBlank()) {
                                    Text(partyPhone, color = TextMuted, fontSize = 12.sp)
                                }
                            }
                        }
                        if (partyPhone.isNotBlank()) {
                            IconButton(
                                onClick = {
                                    try {
                                        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$partyPhone")))
                                    } catch (_: Exception) {}
                                }
                            ) {
                                Icon(Icons.Default.Call, contentDescription = "Call", tint = EmeraldJama)
                            }
                        }
                    }
                }

                // Tabs: Settlement Allocations | Particulars
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MidnightCardSurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderStrokeDark)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(DeepObsidianCanvas)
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
                                        .clip(RoundedCornerShape(8.dp))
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
                                    shape = RoundedCornerShape(10.dp),
                                    color = WarningAmber.copy(alpha = 0.12f),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, WarningAmber.copy(alpha = 0.4f))
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Unallocated Advance Credit", color = WarningAmber, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text(CurrencyFormatter.formatINR(unallocatedAmt), color = WarningAmber, fontWeight = FontWeight.Black, fontSize = 13.sp)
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
                                                    val localInv = withContext(Dispatchers.IO) {
                                                        billingRepository.getRecentInvoices(company.id, 500)
                                                            .firstOrNull { it.serverOrderId == alloc.orderId || it.id == alloc.orderId }
                                                    }
                                                    if (localInv != null) {
                                                        onNavigateToDocumentDetail("invoice", localInv.id)
                                                    } else {
                                                        Toast.makeText(context, "Invoice ${alloc.invoiceNumber ?: "#${alloc.orderId}"} not synced locally yet", Toast.LENGTH_SHORT).show()
                                                    }
                                                }
                                            },
                                        shape = RoundedCornerShape(12.dp),
                                        color = DeepObsidianCanvas,
                                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderStrokeDark)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(
                                                    text = alloc.invoiceNumber ?: "INV-${alloc.orderId}",
                                                    color = TextWhite,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp
                                                )
                                                Text(
                                                    text = "Bill Total: ${CurrencyFormatter.formatINR(alloc.grandTotal)}",
                                                    color = TextMuted,
                                                    fontSize = 11.sp
                                                )
                                            }
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text(
                                                    text = CurrencyFormatter.formatINR(alloc.totalSettledAmount),
                                                    color = EmeraldJama,
                                                    fontWeight = FontWeight.Black,
                                                    fontSize = 14.sp
                                                )
                                                if (alloc.discountAmount > 0.01 || alloc.tdsAmount > 0.01) {
                                                    Text(
                                                        text = "Disc/TDS: ${CurrencyFormatter.formatINR(alloc.discountAmount + alloc.tdsAmount)}",
                                                        color = BrandPrimaryBlue,
                                                        fontSize = 10.sp
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            val tsText = localPayment?.createdAt?.let { dateFormat.format(Date(it)) }
                                ?: serverDetail?.payment?.paidAt?.take(16)
                                ?: "—"
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Receipt Date", color = TextMuted, fontSize = 12.sp)
                                    Text(tsText, color = TextWhite, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Payment Mode", color = TextMuted, fontSize = 12.sp)
                                    Text(payMode, color = TextWhite, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Sync Status", color = TextMuted, fontSize = 12.sp)
                                    Text(localPayment?.syncStatus ?: "SYNCED", color = BrandPrimaryBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                if (notes.isNotBlank()) {
                                    HorizontalDivider(color = BorderStrokeDark)
                                    Text("Notes", color = TextMuted, fontSize = 11.sp)
                                    Text(notes, color = TextWhite, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeleteModal) {
        val targetLocalId = localPayment?.id ?: paymentId
        TwoTierPaymentActionModal(
            receiptNumber = receiptNum,
            amount = payAmount,
            isAnalyzing = isAnalyzingImpact,
            impact = paymentImpact,
            onDismiss = { showDeleteModal = false },
            onUnlinkKeepAdvance = {
                scope.launch {
                    val res = withContext(Dispatchers.IO) {
                        billingRepository.voidOrUnlinkPayment(
                            paymentId = targetLocalId,
                            keepInLedger = true,
                            reason = "Unlinked from Payment Detail"
                        )
                    }
                    showDeleteModal = false
                    if (res.isSuccess) {
                        Toast.makeText(context, "Receipt unlinked & retained as customer advance", Toast.LENGTH_SHORT).show()
                        loadPaymentData()
                    } else {
                        Toast.makeText(context, res.exceptionOrNull()?.message ?: "Failed to unlink receipt", Toast.LENGTH_LONG).show()
                    }
                }
            },
            onVoidPermanently = {
                scope.launch {
                    val res = withContext(Dispatchers.IO) {
                        billingRepository.voidOrUnlinkPayment(
                            paymentId = targetLocalId,
                            keepInLedger = false,
                            reason = "Voided from Payment Detail"
                        )
                    }
                    showDeleteModal = false
                    if (res.isSuccess) {
                        Toast.makeText(context, "Receipt voided & reversed", Toast.LENGTH_SHORT).show()
                        onNavigateBack()
                    } else {
                        Toast.makeText(context, res.exceptionOrNull()?.message ?: "Failed to void receipt", Toast.LENGTH_LONG).show()
                    }
                }
            }
        )
    }

    if (showEditModal) {
        var editAmountStr by remember(payAmount) { mutableStateOf(if (payAmount > 0.0) payAmount.toString() else "") }
        var editMode by remember(payMode) { mutableStateOf(payMode.lowercase()) }
        var editRefNo by remember { mutableStateOf("") }
        var editNotes by remember(notes) { mutableStateOf(notes) }
        var isUpdating by remember { mutableStateOf(false) }

        com.digitalchopda.app.core.designsystem.ChopdaModalDialog(
            onDismissRequest = { if (!isUpdating) showEditModal = false },
            title = "Edit Receipt $receiptNum",
            subtitle = partyName
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = editAmountStr,
                    onValueChange = { editAmountStr = it },
                    label = { Text("Amount (₹) *") },
                    singleLine = true,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf("cash" to "Cash", "upi" to "UPI", "bank" to "Bank", "cheque" to "Cheque").forEach { (mKey, mLabel) ->
                        val sel = editMode == mKey
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (sel) com.digitalchopda.app.core.designsystem.BrandAccentSoft else com.digitalchopda.app.core.designsystem.ElevatedSlate)
                                .border(1.dp, if (sel) BrandPrimaryBlue else BorderStrokeDark, RoundedCornerShape(8.dp))
                                .clickable { editMode = mKey }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(mLabel, color = if (sel) BrandPrimaryBlue else TextMuted, fontWeight = FontWeight.Bold, fontSize = 11.sp)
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
                    label = { Text("Notes") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { showEditModal = false },
                        enabled = !isUpdating,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancel", color = TextMuted)
                    }
                    Button(
                        onClick = {
                            val amt = editAmountStr.toDoubleOrNull() ?: 0.0
                            if (amt <= 0.0) {
                                Toast.makeText(context, "Enter valid amount", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            isUpdating = true
                            val targetServerId = localPayment?.serverPaymentId ?: paymentId
                            scope.launch {
                                val res = withContext(Dispatchers.IO) {
                                    customerRepository.updatePayment(
                                        serverPaymentId = targetServerId,
                                        amount = amt,
                                        paymentMode = editMode,
                                        referenceNo = editRefNo.trim().ifBlank { null },
                                        notes = editNotes.trim().ifBlank { null }
                                    )
                                }
                                isUpdating = false
                                res.onSuccess {
                                    showEditModal = false
                                    Toast.makeText(context, "Payment updated", Toast.LENGTH_SHORT).show()
                                    loadPaymentData()
                                }.onFailure { err ->
                                    Toast.makeText(context, err.message ?: "Update failed", Toast.LENGTH_LONG).show()
                                }
                            }
                        },
                        enabled = !isUpdating,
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
