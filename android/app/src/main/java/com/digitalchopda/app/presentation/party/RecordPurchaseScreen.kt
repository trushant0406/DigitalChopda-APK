package com.digitalchopda.app.presentation.party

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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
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
import com.digitalchopda.app.core.designsystem.EmeraldJama
import com.digitalchopda.app.core.designsystem.EmeraldJamaBg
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
import com.digitalchopda.app.core.network.ApiSubscriptionPlanDto
import com.digitalchopda.app.data.local.entity.CustomerEntity
import com.digitalchopda.app.data.repository.CompanyRepository
import com.digitalchopda.app.data.repository.CustomerRepository
import com.digitalchopda.app.data.repository.PurchaseRepository
import com.digitalchopda.app.domain.model.Company
import com.digitalchopda.app.domain.model.PurchaseItem
import com.digitalchopda.app.util.CurrencyFormatter
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class PurchaseScreenItem(
    var name: String = "",
    var qtyText: String = "1",
    var priceText: String = "",
    var gstRate: Double = 18.0
) {
    val quantity: Double get() = qtyText.toDoubleOrNull() ?: 1.0
    val unitPrice: Double get() = priceText.toDoubleOrNull() ?: 0.0
    val subtotal: Double get() = quantity * unitPrice
    val taxAmount: Double get() = subtotal * (gstRate / 100.0)
    val total: Double get() = subtotal + taxAmount
}

/**
 * 📥 Sovereign Full-Screen Inward Purchase Bill Entry
 * Fully harmonized with CreateInvoiceScreen:
 * - Sovereign full-screen destination (No dialog window clipping)
 * - Identical TopAppBar with MidnightCardSurface, DarkNavy back button, and emerald badge
 * - 100% visible bottom action dock with navigationBarsPadding()
 * - Subscription paywall enforcement when activeCompany.isExpired
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordPurchaseScreen(
    companyRepository: CompanyRepository,
    purchaseRepository: PurchaseRepository,
    customerRepository: CustomerRepository? = null,
    supplierId: Long = 0L,
    supplierName: String = "",
    onNavigateBack: () -> Unit,
    onPurchaseRecorded: () -> Unit = {}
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

    val existingCustomers: List<CustomerEntity> by (customerRepository?.getCustomers(activeCompany.id) ?: kotlinx.coroutines.flow.flowOf(emptyList<CustomerEntity>())).collectAsState(initial = emptyList())
    var selectedSupplierId by remember { mutableStateOf(supplierId) }
    var enteredSupplierName by remember { mutableStateOf(supplierName) }
    var enteredSupplierPhone by remember { mutableStateOf("") }
    var showSupplierPicker by remember { mutableStateOf(false) }
    var supplierSearchQuery by remember { mutableStateOf("") }

    var supplierInvoiceNo by remember { mutableStateOf("") }
    var paymentStatus by remember { mutableStateOf("unpaid") } // "unpaid" (Credit), "paid"
    var paymentMethod by remember { mutableStateOf("cash") } // "cash", "upi", "bank"
    var notesText by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }

    // Paywall Modal State
    var showSubscriptionModal by remember { mutableStateOf(false) }

    val items = remember {
        mutableStateListOf(
            PurchaseScreenItem(name = "", qtyText = "1", priceText = "", gstRate = 18.0)
        )
    }

    val totalSubtotal = items.sumOf { it.subtotal }
    val totalTax = items.sumOf { it.taxAmount }
    val grandTotal = totalSubtotal + totalTax

    fun submitPurchase() {
        if (isSaving) return

        // 🔒 Subscription Paywall Gate
        if (activeCompany.isExpired) {
            Toast.makeText(context, "Subscription Expired. Please upgrade to record purchases.", Toast.LENGTH_LONG).show()
            showSubscriptionModal = true
            return
        }

        val validItems = items.filter { it.name.isNotBlank() && it.unitPrice > 0.0 }
        if (validItems.isEmpty()) {
            Toast.makeText(context, "Please enter at least one product with name and price", Toast.LENGTH_SHORT).show()
            return
        }

        scope.launch {
            isSaving = true
            val finalSupplierId = if (selectedSupplierId > 0L) {
                selectedSupplierId
            } else {
                val match = existingCustomers.firstOrNull { it.name.equals(enteredSupplierName.trim(), ignoreCase = true) }
                if (match != null) {
                    match.id
                } else {
                    val newParty = CustomerEntity(
                        companyId = activeCompany.id,
                        name = enteredSupplierName.trim().ifBlank { "General Vendor" },
                        phone = enteredSupplierPhone.trim(),
                        partyType = "supplier"
                    )
                    val created = customerRepository?.createParty(newParty)?.getOrNull()
                    created ?: 1L
                }
            }

            val domainItems = validItems.map { draft ->
                PurchaseItem(
                    productName = draft.name.trim(),
                    quantity = draft.quantity,
                    unitPrice = draft.unitPrice,
                    gstRate = draft.gstRate
                )
            }
            val res = purchaseRepository.recordPurchase(
                companyId = activeCompany.id,
                supplierId = finalSupplierId,
                supplierInvoiceNo = supplierInvoiceNo.trim().ifBlank { "PUR-${System.currentTimeMillis() % 10000}" },
                items = domainItems,
                paymentStatus = paymentStatus,
                paymentMethod = paymentMethod,
                notes = notesText
            )
            isSaving = false
            if (res.isSuccess) {
                Toast.makeText(context, "✓ Inward purchase recorded! Stock added.", Toast.LENGTH_SHORT).show()
                onPurchaseRecorded()
                onNavigateBack()
            } else {
                Toast.makeText(context, "Failed: ${res.exceptionOrNull()?.message}", Toast.LENGTH_LONG).show()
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
                                    text = "Record Purchase Bill",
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
                                        .background(EmeraldJamaBg)
                                        .border(1.dp, EmeraldJama.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = "INWARD STOCK",
                                        color = EmeraldJama,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Text(
                                text = "${activeCompany.firmName.ifBlank { "Store" }} • Auto-increments inventory & creates payable",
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

                        // Full-width Primary CTA: SAVE PURCHASE BILL
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(EmeraldJama, Color(0xFF22C55E))
                                    )
                                )
                                .shadow(4.dp, RoundedCornerShape(12.dp), spotColor = EmeraldJama.copy(alpha = 0.35f))
                                .bouncyClick { submitPurchase() },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSaving) {
                                CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                            } else {
                                Text(
                                    text = "➤ SAVE PURCHASE BILL (${CurrencyFormatter.formatCurrency(grandTotal)})",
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
                contentPadding = androidx.compose.foundation.layout.PaddingValues(top = 10.dp, bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Inward Purchase Metadata Card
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
                                Text(
                                    text = "NEW INWARD PURCHASE",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Black,
                                        color = EmeraldJama,
                                        fontSize = 14.sp
                                    )
                                )
                                val todayStr = remember {
                                    SimpleDateFormat("dd-MMM-yyyy", Locale.getDefault()).format(Date())
                                }
                                Text(
                                    text = todayStr,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = TextMuted,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "SUPPLIER INVOICE / BILL NO *",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextSubtle,
                                    letterSpacing = 0.5.sp,
                                    fontSize = 10.5.sp
                                )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = supplierInvoiceNo,
                                onValueChange = { supplierInvoiceNo = it },
                                placeholder = { Text("e.g. BILL-9821 / GST-042", color = TextMuted, fontSize = 12.sp) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = EmeraldJama,
                                    unfocusedBorderColor = BorderStrokeDark,
                                    focusedContainerColor = ElevatedSlate,
                                    unfocusedContainerColor = ElevatedSlate
                                ),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            )
                        }
                    }
                }

                // 2. Supplier / Vendor Card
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
                                Text(
                                    text = "PURCHASE FROM VENDOR (SUPPLIER)",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = TextSubtle,
                                        letterSpacing = 0.5.sp,
                                        fontSize = 10.5.sp
                                    )
                                )
                                Text(
                                    text = "⚡ Search / New",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BrandPrimaryBlue,
                                    modifier = Modifier.clickable { showSupplierPicker = true }
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))

                            val selectedSupplier = existingCustomers.firstOrNull { it.id == selectedSupplierId }
                            val displayName = selectedSupplier?.name ?: enteredSupplierName.ifBlank { "Select Supplier / Vendor..." }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(ElevatedSlate)
                                    .border(1.dp, BorderStrokeDark, RoundedCornerShape(10.dp))
                                    .clickable { showSupplierPicker = true }
                                    .padding(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    val (avatarBg, avatarText) = getAvatarColors(displayName)
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(avatarBg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = displayName.take(2).uppercase(),
                                            color = avatarText,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = displayName,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = if (selectedSupplierId > 0 || enteredSupplierName.isNotBlank()) DarkNavy else TextMuted
                                            )
                                        )
                                        Text(
                                            text = selectedSupplier?.phone?.ifBlank { "Tap to choose vendor from ledger" } ?: "Tap to choose vendor from ledger",
                                            style = MaterialTheme.typography.bodySmall.copy(color = TextSubtle, fontSize = 11.sp)
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowDown,
                                        contentDescription = "Select Supplier",
                                        tint = TextMuted
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. Purchased Goods / Items Section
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
                                        text = "PURCHASED GOODS / ITEMS",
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
                                            text = "${items.size} ${if (items.size == 1) "item" else "items"}",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextMuted
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = EmeraldJamaBg,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldJama.copy(alpha = 0.3f)),
                                    modifier = Modifier.clickable {
                                        items.add(
                                            PurchaseScreenItem(name = "", qtyText = "1", priceText = "", gstRate = 18.0)
                                        )
                                    }
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = "Add Item", tint = EmeraldJama, modifier = Modifier.size(12.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("+ Add Item", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmeraldJama)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            items.forEachIndexed { index, draft ->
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
                                                    color = EmeraldJama,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 10.sp
                                                )
                                            )
                                            if (items.size > 1) {
                                                IconButton(
                                                    onClick = { items.removeAt(index) },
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
                                            placeholder = { Text("Product name (e.g. Copper Wire)", color = TextMuted, fontSize = 12.sp) },
                                            singleLine = true,
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = EmeraldJama,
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
                                                value = draft.qtyText,
                                                onValueChange = { draft.qtyText = it },
                                                label = { Text("Qty", fontSize = 10.sp) },
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                                singleLine = true,
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedBorderColor = EmeraldJama,
                                                    unfocusedBorderColor = BorderStrokeDark,
                                                    focusedContainerColor = MidnightCardSurface,
                                                    unfocusedContainerColor = MidnightCardSurface
                                                ),
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(8.dp)
                                            )

                                            // Rate
                                            OutlinedTextField(
                                                value = draft.priceText,
                                                onValueChange = { draft.priceText = it },
                                                label = { Text("Rate (₹)", fontSize = 10.sp) },
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                                singleLine = true,
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedBorderColor = EmeraldJama,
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
                                                        val isSelected = draft.gstRate == rate
                                                        Box(
                                                            modifier = Modifier
                                                                .clip(RoundedCornerShape(4.dp))
                                                                .background(if (isSelected) EmeraldJama else MidnightCardSurface)
                                                                .border(1.dp, if (isSelected) EmeraldJama else BorderStrokeDark, RoundedCornerShape(4.dp))
                                                                .clickable { draft.gstRate = rate }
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
                                            Text("Line Total (Inc. Tax)", fontSize = 10.sp, color = TextMuted)
                                            Text(
                                                text = "₹ ${String.format(Locale.US, "%.2f", draft.total)}",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = EmeraldJama
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }
                    }
                }

                // 4. Purchase Financials & Tax Card
                item {
                    ChopdaCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 14.dp,
                        backgroundColor = MidnightCardSurface,
                        borderColor = BorderStrokeDark
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "PURCHASE FINANCIALS & TAX",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextSubtle,
                                    letterSpacing = 0.5.sp,
                                    fontSize = 10.5.sp
                                )
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Taxable Subtotal", style = MaterialTheme.typography.bodySmall.copy(color = TextMuted))
                                Text(
                                    text = "₹ ${String.format(Locale.US, "%.2f", totalSubtotal)}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = DarkNavy)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Input Tax Credit (GST)", style = MaterialTheme.typography.bodySmall.copy(color = TextMuted))
                                Text(
                                    text = "₹ ${String.format(Locale.US, "%.2f", totalTax)}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = DarkNavy)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            HorizontalDivider(color = BorderStrokeDark, thickness = 0.8.dp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Grand Total Payable",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black, color = DarkNavy)
                                )
                                Text(
                                    text = "₹ ${String.format(Locale.US, "%.2f", grandTotal)}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black, color = EmeraldJama)
                                )
                            }
                        }
                    }
                }

                // 5. Payment Settlement & Remarks Card
                item {
                    ChopdaCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 14.dp,
                        backgroundColor = MidnightCardSurface,
                        borderColor = BorderStrokeDark
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "PAYMENT SETTLEMENT",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextSubtle,
                                    letterSpacing = 0.5.sp,
                                    fontSize = 10.5.sp
                                )
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val isCredit = paymentStatus == "unpaid"
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isCredit) RubyUdharBg else ElevatedSlate)
                                        .border(1.dp, if (isCredit) RubyUdhar else BorderStrokeDark, RoundedCornerShape(8.dp))
                                        .clickable { paymentStatus = "unpaid" }
                                        .padding(vertical = 9.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "⏳ Credit / Pay Later",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (isCredit) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isCredit) RubyUdhar else TextMuted
                                        )
                                    )
                                }

                                val isPaid = paymentStatus == "paid"
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isPaid) EmeraldJamaBg else ElevatedSlate)
                                        .border(1.dp, if (isPaid) EmeraldJama else BorderStrokeDark, RoundedCornerShape(8.dp))
                                        .clickable { paymentStatus = "paid" }
                                        .padding(vertical = 9.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "✓ Paid Immediately",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (isPaid) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isPaid) EmeraldJama else TextMuted
                                        )
                                    )
                                }
                            }

                            if (paymentStatus == "paid") {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "PAYMENT METHOD",
                                    style = MaterialTheme.typography.labelSmall.copy(color = TextSubtle, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf("cash" to "Cash", "upi" to "UPI", "bank" to "Bank Transfer").forEach { (method, label) ->
                                        val isSelected = paymentMethod == method
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isSelected) BrandPrimaryBlue.copy(alpha = 0.15f) else ElevatedSlate)
                                                .border(1.dp, if (isSelected) BrandPrimaryBlue else BorderStrokeDark, RoundedCornerShape(8.dp))
                                                .clickable { paymentMethod = method }
                                                .padding(vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isSelected) BrandPrimaryBlue else TextMuted
                                                )
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "REMARKS / NOTES (OPTIONAL)",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextSubtle,
                                    letterSpacing = 0.5.sp,
                                    fontSize = 10.5.sp
                                )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = notesText,
                                onValueChange = { notesText = it },
                                placeholder = { Text("e.g. Received via Truck #GJ-03-AK-2910", color = TextMuted, fontSize = 12.sp) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = EmeraldJama,
                                    unfocusedBorderColor = BorderStrokeDark,
                                    focusedContainerColor = ElevatedSlate,
                                    unfocusedContainerColor = ElevatedSlate
                                ),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            )
                        }
                    }
                }
            }
        }

        // Supplier Selection Modal
        if (showSupplierPicker) {
            androidx.compose.ui.window.Dialog(
                onDismissRequest = { showSupplierPicker = false }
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
                            Text("Select Supplier / Vendor", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = DarkNavy)
                            IconButton(onClick = { showSupplierPicker = false }) {
                                Icon(Icons.Default.Close, contentDescription = "Close", tint = DarkNavy)
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = supplierSearchQuery,
                            onValueChange = { supplierSearchQuery = it },
                            placeholder = { Text("Search supplier name or mobile...", color = TextMuted, fontSize = 12.sp) },
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = TextMuted) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = EmeraldJama,
                                unfocusedBorderColor = BorderStrokeDark,
                                focusedContainerColor = ElevatedSlate,
                                unfocusedContainerColor = ElevatedSlate
                            )
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        val filteredList = existingCustomers.filter {
                            supplierSearchQuery.isBlank() ||
                                it.name.contains(supplierSearchQuery, ignoreCase = true) ||
                                it.phone.contains(supplierSearchQuery)
                        }

                        LazyColumn(modifier = Modifier.heightIn(max = 300.dp)) {
                            if (supplierSearchQuery.isNotBlank() && filteredList.none { it.name.equals(supplierSearchQuery.trim(), ignoreCase = true) }) {
                                item {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                selectedSupplierId = 0L
                                                enteredSupplierName = supplierSearchQuery.trim()
                                                showSupplierPicker = false
                                            }
                                            .padding(vertical = 10.dp, horizontal = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = "New", tint = EmeraldJama)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("+ Create new supplier \"$supplierSearchQuery\"", fontWeight = FontWeight.Bold, color = EmeraldJama, fontSize = 13.sp)
                                    }
                                    HorizontalDivider(color = BorderStrokeDark, thickness = 0.5.dp)
                                }
                            }
                            items(filteredList.size) { idx ->
                                val sup = filteredList[idx]
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            selectedSupplierId = sup.id
                                            enteredSupplierName = sup.name
                                            enteredSupplierPhone = sup.phone
                                            showSupplierPicker = false
                                        }
                                        .padding(vertical = 10.dp, horizontal = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val (avatarBg, avatarText) = getAvatarColors(sup.name)
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(avatarBg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(sup.name.take(2).uppercase(), color = avatarText, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(sup.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DarkNavy)
                                        Text(sup.phone.ifBlank { "Supplier" }, fontSize = 11.sp, color = TextMuted)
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
