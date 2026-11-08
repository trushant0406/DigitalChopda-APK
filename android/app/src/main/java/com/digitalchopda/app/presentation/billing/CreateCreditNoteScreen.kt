package com.digitalchopda.app.presentation.billing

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalchopda.app.core.designsystem.BorderStrokeDark
import com.digitalchopda.app.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.app.core.designsystem.ChopdaCard
import com.digitalchopda.app.core.designsystem.DarkNavy
import com.digitalchopda.app.core.designsystem.DeepObsidianCanvas
import com.digitalchopda.app.core.designsystem.ElevatedSlate
import com.digitalchopda.app.core.designsystem.MidnightCardSurface
import com.digitalchopda.app.core.designsystem.RubyUdhar
import com.digitalchopda.app.core.designsystem.RubyUdharBg
import com.digitalchopda.app.core.designsystem.SubscriptionPlansDialog
import com.digitalchopda.app.core.designsystem.SubscriptionUpgradeSheet
import com.digitalchopda.app.core.designsystem.TextMuted
import com.digitalchopda.app.core.designsystem.TextSubtle
import com.digitalchopda.app.core.designsystem.TextWhite
import com.digitalchopda.app.core.designsystem.bouncyClick
import com.digitalchopda.app.core.designsystem.getAvatarColors
import com.digitalchopda.app.core.document.DocumentItemParser
import com.digitalchopda.app.core.document.InvoicePdfGenerator
import com.digitalchopda.app.core.network.ApiSubscriptionPlanDto
import com.digitalchopda.app.data.local.entity.CreditNoteEntity
import com.digitalchopda.app.data.local.entity.CustomerEntity
import com.digitalchopda.app.data.local.entity.InvoiceEntity
import com.digitalchopda.app.data.repository.BillingRepository
import com.digitalchopda.app.data.repository.CompanyRepository
import com.digitalchopda.app.data.repository.CreditNoteRepository
import com.digitalchopda.app.data.repository.CustomerRepository
import com.digitalchopda.app.domain.model.Company
import com.digitalchopda.app.domain.model.LineItem
import com.digitalchopda.app.util.CurrencyFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 🧾 Sovereign Full-Screen Sales Return / Credit Note Entry
 * Fully harmonized with CreateInvoiceScreen:
 * - Sovereign full-screen destination (No dialog window clipping)
 * - Identical TopAppBar with MidnightCardSurface, DarkNavy back button, and colored badge
 * - 100% visible bottom action dock with navigationBarsPadding()
 * - Subscription paywall enforcement when activeCompany.isExpired
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateCreditNoteScreen(
    companyRepository: CompanyRepository,
    customerRepository: CustomerRepository,
    billingRepository: BillingRepository,
    creditNoteRepository: CreditNoteRepository,
    pdfGenerator: InvoicePdfGenerator,
    initialInvoiceId: Long? = null,
    initialCustomerId: Long? = null,
    onNavigateBack: () -> Unit,
    onNavigateToPdfViewer: (filePath: String, invoiceId: Long, customerName: String, customerPhone: String, invoiceNumber: String, docType: String, serverOrderId: Long) -> Unit = { _, _, _, _, _, _, _ -> },
    onCreditNoteCreated: (CreditNoteEntity, File) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var activeCompany by remember {
        mutableStateOf(
            Company(
                id = 1L,
                firmName = "Sharma Traders",
                ownerName = "Amit Sharma",
                gstin = "24AAACS1429B1Z8",
                phone = "+91 98765 43210",
                address = "Surat, Gujarat",
                isActive = true
            )
        )
    }

    LaunchedEffect(Unit) {
        activeCompany = companyRepository.getActiveCompany()
    }

    val customers by customerRepository.getCustomersForCompany(activeCompany.id).collectAsState(initial = emptyList())
    val invoices by billingRepository.getInvoicesForCompany(activeCompany.id).collectAsState(initial = emptyList())

    var selectedCustomer by remember { mutableStateOf<CustomerEntity?>(null) }
    var selectedInvoice by remember { mutableStateOf<InvoiceEntity?>(null) }

    var creditNoteNumber by remember { mutableStateOf("CN-0001") }
    val returnReasons = remember {
        listOf(
            "Sales Return",
            "Damaged / Defective Goods",
            "Incorrect Item Delivered",
            "Post-Sale Discount / Rate Difference",
            "Order Cancellation / Partial Refund",
            "Quality Not Satisfactory",
            "Other"
        )
    }
    var selectedReason by remember { mutableStateOf(returnReasons[0]) }
    var reasonDropdownExpanded by remember { mutableStateOf(false) }
    var invoiceDropdownExpanded by remember { mutableStateOf(false) }
    var notes by remember { mutableStateOf("") }
    var refundMethod by remember { mutableStateOf("khata") } // "khata" (Adjust balance), "cash" (Cash/UPI refund)

    val returnItems = remember {
        mutableStateListOf(
            ReturnItemDraft(name = "", quantity = 1, unitPrice = 0.0, gstRatePercent = 5.0)
        )
    }

    var isSaving by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Paywall Modal State
    var showSubscriptionModal by remember { mutableStateOf(false) }

    // Customer Selection Modal
    var showCustomerPicker by remember { mutableStateOf(false) }
    var customerSearchQuery by remember { mutableStateOf("") }

    LaunchedEffect(activeCompany.id) {
        creditNoteNumber = creditNoteRepository.getNextCreditNoteNumber(activeCompany.id)
    }

    LaunchedEffect(initialCustomerId, customers) {
        if (initialCustomerId != null && selectedCustomer == null) {
            selectedCustomer = customers.firstOrNull { it.id == initialCustomerId }
        }
    }

    fun populateFromInvoice(inv: InvoiceEntity) {
        selectedInvoice = inv
        if (selectedCustomer == null) {
            selectedCustomer = customers.firstOrNull { it.phone == inv.customerPhone }
        }
        val parsed = DocumentItemParser.parseLineItems(
            itemsJson = inv.itemsJson,
            itemsSummary = inv.itemsSummary,
            defaultSubtotal = inv.subtotal
        )
        returnItems.clear()
        if (parsed.isNotEmpty()) {
            parsed.forEach { item ->
                returnItems.add(
                    ReturnItemDraft(
                        name = item.title,
                        quantity = item.quantity.toInt().coerceAtLeast(1),
                        unitPrice = item.unitPrice,
                        gstRatePercent = item.gstRatePercent
                    )
                )
            }
        } else {
            returnItems.add(
                ReturnItemDraft(
                    name = inv.itemsSummary.split(",").firstOrNull()?.trim() ?: "Returned Item",
                    quantity = 1,
                    unitPrice = inv.subtotal,
                    gstRatePercent = 5.0
                )
            )
        }

        if (inv.serverOrderId != null && creditNoteRepository.apiService != null) {
            scope.launch {
                try {
                    val res = creditNoteRepository.apiService.getReturnableOrderItems(inv.serverOrderId)
                    if (res.isSuccessful && res.body() != null) {
                        val cloudItems = res.body()!!.items
                        if (cloudItems.isNotEmpty()) {
                            returnItems.clear()
                            cloudItems.forEach { cItem ->
                                returnItems.add(
                                    ReturnItemDraft(
                                        name = cItem.productName,
                                        quantity = cItem.quantity.toInt().coerceAtLeast(1),
                                        unitPrice = cItem.unitPrice,
                                        gstRatePercent = cItem.gstRate ?: 5.0
                                    )
                                )
                            }
                        }
                    }
                } catch (_: Exception) {}
            }
        }
    }

    LaunchedEffect(initialInvoiceId, invoices) {
        if (initialInvoiceId != null && selectedInvoice == null) {
            val inv = invoices.firstOrNull { it.id == initialInvoiceId }
            if (inv != null) {
                populateFromInvoice(inv)
            }
        }
    }

    val totalSubtotal = returnItems.sumOf { it.subtotal }
    val totalTax = returnItems.sumOf { it.taxAmount }
    val grandRefundTotal = totalSubtotal + totalTax

    fun submitCreditNote() {
        if (isSaving) return

        // 🔒 Subscription Paywall Gate
        if (activeCompany.isExpired) {
            Toast.makeText(context, "Subscription Expired. Please upgrade to record returns.", Toast.LENGTH_LONG).show()
            showSubscriptionModal = true
            return
        }

        if (selectedCustomer == null) {
            errorMessage = "Please select a party/customer for this credit note"
            Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
            return
        }
        val validItems = returnItems.filter { it.name.isNotBlank() && it.quantity > 0 }
        if (validItems.isEmpty()) {
            errorMessage = "Please enter at least one item with name and quantity > 0"
            Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
            return
        }

        isSaving = true
        errorMessage = null

        scope.launch {
            try {
                val cust = selectedCustomer!!
                val summary = validItems.joinToString(", ") { "${it.name} (x${it.quantity})" }
                val lineItems = validItems.map {
                    LineItem(
                        title = it.name,
                        quantity = it.quantity,
                        unitPrice = it.unitPrice,
                        gstRatePercent = it.gstRatePercent
                    )
                }
                val itemsJson = DocumentItemParser.toJson(lineItems)
                val entity = CreditNoteEntity(
                    companyId = activeCompany.id,
                    creditNoteNumber = creditNoteNumber.trim().ifBlank { "CN-0001" },
                    customerName = cust.name,
                    customerPhone = cust.phone,
                    orderId = selectedInvoice?.id,
                    originalInvoiceNumber = selectedInvoice?.invoiceNumber ?: "",
                    reason = selectedReason,
                    itemsSummary = summary,
                    itemsJson = itemsJson,
                    subtotal = totalSubtotal,
                    taxAmount = totalTax,
                    totalAmount = grandRefundTotal,
                    notes = notes.trim(),
                    status = "ACTIVE"
                )

                val newId = creditNoteRepository.createCreditNote(entity)
                val savedEntity = entity.copy(id = newId)

                val pdfFile = withContext(Dispatchers.IO) {
                    pdfGenerator.generateCreditNotePdf(activeCompany, savedEntity, lineItems)
                }

                isSaving = false
                Toast.makeText(context, "Credit Note ${savedEntity.creditNoteNumber} Issued ✓", Toast.LENGTH_SHORT).show()
                onCreditNoteCreated(savedEntity, pdfFile)
                onNavigateToPdfViewer(
                    pdfFile.absolutePath,
                    savedEntity.id,
                    savedEntity.customerName,
                    savedEntity.customerPhone,
                    savedEntity.creditNoteNumber,
                    "credit_note",
                    0L
                )
            } catch (e: Exception) {
                isSaving = false
                errorMessage = e.localizedMessage ?: "Failed to issue credit note"
                Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = DeepObsidianCanvas,
            topBar = {
                TopAppBar(
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = DarkNavy
                            )
                        }
                    },
                    title = {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "New Sales Return",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Black,
                                        color = DarkNavy,
                                        letterSpacing = 0.3.sp,
                                        fontSize = 16.sp
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(RubyUdharBg)
                                        .border(1.dp, RubyUdhar.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = "CREDIT NOTE",
                                        color = RubyUdhar,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Text(
                                text = "${activeCompany.firmName.ifBlank { "Store" }} • Reverses GST & updates khata",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 11.sp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MidnightCardSurface
                    )
                )
                HorizontalDivider(color = BorderStrokeDark, thickness = 0.8.dp)
            },
            bottomBar = {
                Surface(
                    color = Color.Transparent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Cancel / Back Pill
                        Box(
                            modifier = Modifier
                                .height(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MidnightCardSurface)
                                .border(1.dp, BorderStrokeDark, RoundedCornerShape(12.dp))
                                .shadow(2.dp, RoundedCornerShape(12.dp), spotColor = Color(0x0F0F172A))
                                .bouncyClick { onNavigateBack() }
                                .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "✕ Cancel",
                                color = DarkNavy,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            )
                        }

                        // Full-width Primary CTA: ISSUE CREDIT NOTE
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(RubyUdhar, Color(0xFFEF4444))
                                    )
                                )
                                .shadow(4.dp, RoundedCornerShape(12.dp), spotColor = RubyUdhar.copy(alpha = 0.35f))
                                .bouncyClick { submitCreditNote() },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSaving) {
                                CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                            } else {
                                Text(
                                    text = "➤ ISSUE CREDIT NOTE (${CurrencyFormatter.formatCurrency(grandRefundTotal)})",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        fontSize = 12.sp
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(top = 8.dp, bottom = 90.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // ─── 1. MERGED CREDIT NOTE & PARTY META CARD (matches CreateInvoiceScreen) ───
                item {
                    ChopdaCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 14.dp,
                        backgroundColor = MidnightCardSurface,
                        borderColor = BorderStrokeDark
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            // CN No & Date Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "CN: ",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = TextMuted,
                                            fontSize = 12.sp
                                        )
                                    )
                                    Text(
                                        text = creditNoteNumber.ifBlank { "CN-AUTO" },
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Black,
                                            color = RubyUdhar,
                                            fontSize = 13.5.sp
                                        )
                                    )
                                }
                                val todayStr = remember {
                                    SimpleDateFormat("dd-MMM-yyyy", Locale.getDefault()).format(Date())
                                }
                                Text(
                                    text = todayStr,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = TextMuted,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.5.sp
                                    )
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Compact Party Selector
                            val custName = selectedCustomer?.name ?: "Select Customer / Party..."
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ElevatedSlate)
                                    .border(1.dp, BorderStrokeDark, RoundedCornerShape(8.dp))
                                    .clickable { showCustomerPicker = true }
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    val (avatarBg, avatarText) = getAvatarColors(custName)
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(avatarBg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = custName.take(2).uppercase(),
                                            color = avatarText,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = custName,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = if (selectedCustomer != null) DarkNavy else TextMuted,
                                                fontSize = 13.sp
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = selectedCustomer?.phone?.ifBlank { "Tap to choose customer from khata" } ?: "Tap to choose customer from khata",
                                            style = MaterialTheme.typography.bodySmall.copy(color = TextSubtle, fontSize = 10.5.sp),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowDown,
                                        contentDescription = "Select Party",
                                        tint = TextMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            HorizontalDivider(color = BorderStrokeDark, thickness = 1.dp)
                            Spacer(modifier = Modifier.height(8.dp))

                            // 2-Column: Reason & Original Invoice Ref
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Return Reason Dropdown
                                Box(modifier = Modifier.weight(1f)) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(ElevatedSlate)
                                            .border(1.dp, BorderStrokeDark, RoundedCornerShape(8.dp))
                                            .clickable { reasonDropdownExpanded = true }
                                            .padding(horizontal = 8.dp, vertical = 7.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("REASON", fontSize = 9.sp, color = TextSubtle, fontWeight = FontWeight.Bold)
                                                Text(
                                                    text = selectedReason,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = DarkNavy,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Icon(Icons.Default.ArrowDropDown, contentDescription = "Select Reason", tint = TextMuted, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                    DropdownMenu(
                                        expanded = reasonDropdownExpanded,
                                        onDismissRequest = { reasonDropdownExpanded = false }
                                    ) {
                                        returnReasons.forEach { reason ->
                                            DropdownMenuItem(
                                                text = { Text(reason, fontSize = 12.sp) },
                                                onClick = {
                                                    selectedReason = reason
                                                    reasonDropdownExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }

                                // Original Invoice Reference Dropdown
                                Box(modifier = Modifier.weight(1.1f)) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(ElevatedSlate)
                                            .border(1.dp, BorderStrokeDark, RoundedCornerShape(8.dp))
                                            .clickable { invoiceDropdownExpanded = true }
                                            .padding(horizontal = 8.dp, vertical = 7.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("INVOICE REF", fontSize = 9.sp, color = TextSubtle, fontWeight = FontWeight.Bold)
                                                Text(
                                                    text = selectedInvoice?.invoiceNumber ?: "Direct (None)",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = DarkNavy,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Icon(Icons.Default.ArrowDropDown, contentDescription = "Select Invoice", tint = TextMuted, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                    DropdownMenu(
                                        expanded = invoiceDropdownExpanded,
                                        onDismissRequest = { invoiceDropdownExpanded = false }
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text("None (Direct Credit Note)", fontSize = 12.sp) },
                                            onClick = {
                                                selectedInvoice = null
                                                invoiceDropdownExpanded = false
                                            }
                                        )
                                        invoices.take(15).forEach { inv ->
                                            DropdownMenuItem(
                                                text = {
                                                    Column {
                                                        Text("${inv.invoiceNumber} • ${inv.customerName}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                        Text(
                                                            "${inv.itemsSummary.take(30)} • ₹${inv.grandTotal}",
                                                            fontSize = 10.sp,
                                                            color = TextMuted
                                                        )
                                                    }
                                                },
                                                onClick = {
                                                    populateFromInvoice(inv)
                                                    invoiceDropdownExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. Returned Items Section
                item {
                    ChopdaCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 14.dp,
                        backgroundColor = MidnightCardSurface,
                        borderColor = BorderStrokeDark
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "RETURNED ITEMS",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = TextSubtle,
                                            letterSpacing = 0.5.sp,
                                            fontSize = 10.5.sp
                                        )
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(ElevatedSlate)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "${returnItems.size} ${if (returnItems.size == 1) "item" else "items"}",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextMuted
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = RubyUdharBg,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, RubyUdhar.copy(alpha = 0.3f)),
                                    modifier = Modifier.clickable {
                                        returnItems.add(
                                            ReturnItemDraft(name = "", quantity = 1, unitPrice = 0.0, gstRatePercent = 5.0)
                                        )
                                    }
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = "Add Item", tint = RubyUdhar, modifier = Modifier.size(12.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("+ Add Item", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RubyUdhar)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            returnItems.forEachIndexed { index, draft ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(ElevatedSlate)
                                        .border(1.dp, BorderStrokeDark, RoundedCornerShape(10.dp))
                                        .padding(10.dp)
                                ) {
                                    Column {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = "Item #${index + 1}",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = RubyUdhar,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 10.sp
                                                )
                                            )
                                            if (returnItems.size > 1) {
                                                IconButton(
                                                    onClick = { returnItems.removeAt(index) },
                                                    modifier = Modifier.size(24.dp)
                                                ) {
                                                    Icon(Icons.Default.Delete, contentDescription = "Remove Item", tint = RubyUdhar, modifier = Modifier.size(16.dp))
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(4.dp))

                                        OutlinedTextField(
                                            value = draft.name,
                                            onValueChange = { draft.name = it },
                                            placeholder = { Text("Product name / return description", color = TextMuted, fontSize = 12.sp) },
                                            singleLine = true,
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = RubyUdhar,
                                                unfocusedBorderColor = BorderStrokeDark,
                                                focusedContainerColor = MidnightCardSurface,
                                                unfocusedContainerColor = MidnightCardSurface
                                            ),
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(8.dp)
                                        )

                                        Spacer(modifier = Modifier.height(8.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            // Qty
                                            OutlinedTextField(
                                                value = if (draft.quantity > 0) draft.quantity.toString() else "",
                                                onValueChange = { draft.quantity = it.toIntOrNull() ?: 0 },
                                                label = { Text("Qty", fontSize = 10.sp) },
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                singleLine = true,
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedBorderColor = RubyUdhar,
                                                    unfocusedBorderColor = BorderStrokeDark,
                                                    focusedContainerColor = MidnightCardSurface,
                                                    unfocusedContainerColor = MidnightCardSurface
                                                ),
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(8.dp)
                                            )

                                            // Rate
                                            OutlinedTextField(
                                                value = if (draft.unitPrice > 0.0) draft.unitPrice.toString() else "",
                                                onValueChange = { draft.unitPrice = it.toDoubleOrNull() ?: 0.0 },
                                                label = { Text("Rate (₹)", fontSize = 10.sp) },
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                                singleLine = true,
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedBorderColor = RubyUdhar,
                                                    unfocusedBorderColor = BorderStrokeDark,
                                                    focusedContainerColor = MidnightCardSurface,
                                                    unfocusedContainerColor = MidnightCardSurface
                                                ),
                                                modifier = Modifier.weight(1.3f),
                                                shape = RoundedCornerShape(8.dp)
                                            )

                                            // GST % Chips
                                            Column(modifier = Modifier.weight(1.7f)) {
                                                Text("GST %", fontSize = 9.sp, color = TextSubtle, fontWeight = FontWeight.Bold)
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    listOf(0.0, 5.0, 12.0, 18.0, 28.0).forEach { rate ->
                                                        val isSelected = draft.gstRatePercent == rate
                                                        Box(
                                                            modifier = Modifier
                                                                .clip(RoundedCornerShape(4.dp))
                                                                .background(if (isSelected) RubyUdhar else MidnightCardSurface)
                                                                .border(1.dp, if (isSelected) RubyUdhar else BorderStrokeDark, RoundedCornerShape(4.dp))
                                                                .clickable { draft.gstRatePercent = rate }
                                                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                                        ) {
                                                            Text(
                                                                text = "${rate.toInt()}%",
                                                                fontSize = 9.sp,
                                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                                color = if (isSelected) Color.White else TextMuted
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(6.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("Line Refund Total", fontSize = 10.sp, color = TextMuted)
                                            Text(
                                                text = "₹ ${String.format(Locale.US, "%.2f", draft.total)}",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = RubyUdhar
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }
                    }
                }

                // ─── 4. 2-COLUMN RETURN FINANCIALS & SETTLEMENT CARD ───
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MidnightCardSurface)
                            .border(1.dp, BorderStrokeDark, RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Left Column: Return Financials Summary
                        Column(modifier = Modifier.weight(1.1f)) {
                            Text(
                                text = "RETURN FINANCIALS",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = TextMuted,
                                    letterSpacing = 0.8.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            )
                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Taxable Return", color = TextMuted, fontSize = 11.sp)
                                Text("₹ ${String.format(Locale.US, "%.2f", totalSubtotal)}", color = DarkNavy, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Reversed GST", color = TextMuted, fontSize = 11.sp)
                                Text("₹ ${String.format(Locale.US, "%.2f", totalTax)}", color = DarkNavy, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            HorizontalDivider(color = BorderStrokeDark)
                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Refund Total",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        color = DarkNavy,
                                        fontSize = 11.5.sp
                                    )
                                )
                                Text(
                                    text = "₹ ${String.format(Locale.US, "%.2f", grandRefundTotal)}",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        color = RubyUdhar,
                                        fontSize = 14.5.sp
                                    )
                                )
                            }
                        }

                        // Vertical Divider
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(95.dp)
                                .background(BorderStrokeDark)
                        )

                        // Right Column: Refund Settlement
                        Column(
                            modifier = Modifier.weight(0.9f),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "SETTLEMENT",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = TextMuted,
                                    letterSpacing = 0.8.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            )
                            Spacer(modifier = Modifier.height(6.dp))

                            // Toggle: [Khata] vs [Cash/UPI]
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ElevatedSlate)
                                    .padding(2.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                val isKhata = refundMethod == "khata"
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isKhata) RubyUdharBg else Color.Transparent)
                                        .border(1.dp, if (isKhata) RubyUdhar else Color.Transparent, RoundedCornerShape(6.dp))
                                        .clickable { refundMethod = "khata" }
                                        .padding(vertical = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Khata",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isKhata) RubyUdhar else TextMuted
                                    )
                                }

                                val isCash = refundMethod == "cash"
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isCash) RubyUdharBg else Color.Transparent)
                                        .border(1.dp, if (isCash) RubyUdhar else Color.Transparent, RoundedCornerShape(6.dp))
                                        .clickable { refundMethod = "cash" }
                                        .padding(vertical = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Cash/UPI",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isCash) RubyUdhar else TextMuted
                                    )
                                }
                            }
                        }
                    }
                }

                // ─── 5. COMPACT REMARKS / NOTES ───
                item {
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        placeholder = { Text("Remarks / Defect Notes (optional)", color = TextMuted, fontSize = 11.5.sp) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RubyUdhar,
                            unfocusedBorderColor = BorderStrokeDark,
                            focusedContainerColor = MidnightCardSurface,
                            unfocusedContainerColor = MidnightCardSurface
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )
                }
            }
        }

        // Customer Selection Modal
        if (showCustomerPicker) {
            androidx.compose.ui.window.Dialog(
                onDismissRequest = { showCustomerPicker = false }
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MidnightCardSurface)
                        .border(1.dp, BorderStrokeDark, RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Select Customer", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = DarkNavy)
                            IconButton(onClick = { showCustomerPicker = false }) {
                                Icon(Icons.Default.Close, contentDescription = "Close", tint = DarkNavy)
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = customerSearchQuery,
                            onValueChange = { customerSearchQuery = it },
                            placeholder = { Text("Search by name or phone...", color = TextMuted, fontSize = 12.sp) },
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = TextMuted) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = RubyUdhar,
                                unfocusedBorderColor = BorderStrokeDark,
                                focusedContainerColor = ElevatedSlate,
                                unfocusedContainerColor = ElevatedSlate
                            )
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        val filteredList = customers.filter {
                            customerSearchQuery.isBlank() ||
                                it.name.contains(customerSearchQuery, ignoreCase = true) ||
                                it.phone.contains(customerSearchQuery)
                        }
                        LazyColumn(modifier = Modifier.heightIn(max = 300.dp)) {
                            items(filteredList.size) { idx ->
                                val cust = filteredList[idx]
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            selectedCustomer = cust
                                            showCustomerPicker = false
                                        }
                                        .padding(vertical = 10.dp, horizontal = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val (avatarBg, avatarText) = getAvatarColors(cust.name)
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(avatarBg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(cust.name.take(2).uppercase(), color = avatarText, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(cust.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DarkNavy)
                                        Text(cust.phone.ifBlank { "No phone" }, fontSize = 11.sp, color = TextMuted)
                                    }
                                }
                                HorizontalDivider(color = BorderStrokeDark, thickness = 0.5.dp)
                            }
                        }
                    }
                }
            }
        }

        // 🔒 Subscription Upgrade Modal Triggered on Expired Plan
        SubscriptionPlansDialog(
            isOpen = showSubscriptionModal,
            currentPlanTier = activeCompany.plan,
            firmName = activeCompany.firmName,
            onDismissRequest = { showSubscriptionModal = false }
        )
    }
}
