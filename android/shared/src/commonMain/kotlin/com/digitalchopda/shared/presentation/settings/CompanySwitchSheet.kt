package com.digitalchopda.shared.presentation.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import com.digitalchopda.shared.core.designsystem.ChopdaModalDialog
import com.digitalchopda.shared.core.designsystem.ChopdaPrimaryButton
import com.digitalchopda.shared.core.designsystem.EmeraldJama
import com.digitalchopda.shared.network.ApiGstinLookupResponse
import com.digitalchopda.shared.core.network.GstUtils
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalchopda.shared.core.designsystem.BorderStrokeDark
import com.digitalchopda.shared.core.designsystem.BorderStrokeLight
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.DarkNavy
import com.digitalchopda.shared.core.designsystem.ElevatedSlate
import com.digitalchopda.shared.core.designsystem.EmeraldJama
import com.digitalchopda.shared.core.designsystem.MidnightCardSurface
import com.digitalchopda.shared.core.designsystem.StatusPill
import com.digitalchopda.shared.core.designsystem.SubscriptionPlansDialog
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextSubtle
import com.digitalchopda.shared.core.designsystem.bouncyClick
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.digitalchopda.shared.LocalChopdaContainer
import com.digitalchopda.shared.data.repository.CompanyRepository
import com.digitalchopda.shared.domain.model.Company
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompanySwitchSheet(
    companyRepository: CompanyRepository,
    currentActiveCompanyId: Long,
    sheetState: SheetState = rememberModalBottomSheetState(),
    onDismiss: () -> Unit,
    onCompanySelected: (Company) -> Unit
) {
    val companies by remember { companyRepository.getAllCompanies() }.collectAsStateWithLifecycle(initialValue = emptyList())
    var showAddDialog by remember { mutableStateOf(false) }
    var isSwitchingCompany by remember { mutableStateOf(false) }
    var showSubscriptionDialog by remember { mutableStateOf(false) }
    var liveSubStatus by remember { mutableStateOf<com.digitalchopda.shared.network.ApiSubscriptionStatusResponse?>(null) }
    val container = LocalChopdaContainer.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        try {
            companyRepository.syncCompaniesWithServer()
        } catch (_: Exception) {}
        try {
            liveSubStatus = companyRepository.getSubscriptionStatus().getOrNull()
        } catch (_: Exception) {}
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MidnightCardSurface,
        scrimColor = com.digitalchopda.shared.core.designsystem.ModalScrimColor,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(top = 8.dp, bottom = 12.dp)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(38.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(BorderStrokeDark)
            )
            Spacer(modifier = Modifier.height(12.dp))
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "MANAGE BUSINESSES",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = BrandPrimaryBlue,
                            letterSpacing = 1.2.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Switch Active Company",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = DarkNavy
                        )
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = TextSubtle
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Companies List
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(companies, key = { it.id }, contentType = { "company_item" }) { comp ->
                    val isActive = comp.id == currentActiveCompanyId
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isActive) ElevatedSlate else MidnightCardSurface)
                            .border(
                                width = if (isActive) 1.5.dp else 1.dp,
                                color = if (isActive) BrandPrimaryBlue else BorderStrokeDark,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable(enabled = !isSwitchingCompany) {
                                isSwitchingCompany = true
                                scope.launch {
                                    try {
                                        companyRepository.switchActiveCompany(comp.id)
                                        onCompanySelected(comp)
                                        onDismiss()
                                    } finally {
                                        isSwitchingCompany = false
                                    }
                                }
                            }
                            .padding(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                // Avatar / Logo initial
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(if (isActive) BrandPrimaryBlue else ElevatedSlate)
                                        .border(
                                            1.dp,
                                            if (isActive) BrandPrimaryBlue else BorderStrokeDark,
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = comp.firmName.take(2).uppercase(),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = if (isActive) Color.White else DarkNavy
                                        )
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column {
                                    Text(
                                        text = comp.firmName,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = DarkNavy
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = if (comp.gstin.isNotEmpty()) "GSTIN: ${comp.gstin}" else "Prefix: ${comp.invoicePrefix} • ${comp.financialYear}",
                                        style = MaterialTheme.typography.bodySmall.copy(color = TextSubtle)
                                    )
                                }
                            }

                            if (isActive) {
                                StatusPill(
                                    text = "ACTIVE",
                                    textColor = EmeraldJama,
                                    backgroundColor = EmeraldJama.copy(alpha = 0.12f)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Add Company Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(BrandPrimaryBlue)
                    .bouncyClick {
                        val currentActive = companies.find { it.id == currentActiveCompanyId }
                        val isExp = liveSubStatus?.isExpired ?: (currentActive?.isExpired == true)
                        if (isExp) {
                            showSubscriptionDialog = true
                        } else {
                            val limitMsg = com.digitalchopda.shared.core.designsystem.checkCompanyCreationLimitMessage(
                                planTier = liveSubStatus?.effectivePlanTier ?: (currentActive?.plan ?: "PRO"),
                                subscriptionStatus = liveSubStatus?.status,
                                currentCompanyCount = companies.size
                            )
                            if (limitMsg != null) {
                                container.feedbackDriver.showToast(limitMsg, isError = true)
                                showSubscriptionDialog = true
                            } else {
                                showAddDialog = true
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "ADD NEW COMPANY / FIRM",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
        }
    }

    val currentActiveComp = remember(companies, currentActiveCompanyId) {
        companies.find { it.id == currentActiveCompanyId }
    }
    SubscriptionPlansDialog(
        isOpen = showSubscriptionDialog,
        currentPlanTier = currentActiveComp?.plan ?: "PRO",
        firmName = currentActiveComp?.firmName ?: "Firm",
        onDismissRequest = { showSubscriptionDialog = false }
    )

    if (showAddDialog) {
        AddCompanyDialog(
            onLookupGstin = { gstin -> companyRepository.lookupGstin(gstin) },
            onDismiss = { showAddDialog = false },
            onSave = { newComp ->
                scope.launch {
                    val res = companyRepository.createCompanySafe(newComp)
                    if (res.isSuccess) {
                        val newId = res.getOrThrow()
                        companyRepository.switchActiveCompany(newId)
                        onCompanySelected(newComp.copy(id = newId))
                        showAddDialog = false
                        onDismiss()
                    } else {
                        val msg = res.exceptionOrNull()?.message ?: "Could not create company"
                        container.feedbackDriver.showToast(msg, isError = true)
                        showAddDialog = false
                        if (msg.contains("plan", ignoreCase = true) ||
                            msg.contains("upgrade", ignoreCase = true) ||
                            msg.contains("limit", ignoreCase = true) ||
                            msg.contains("expired", ignoreCase = true)
                        ) {
                            showSubscriptionDialog = true
                        }
                    }
                }
            }
        )
    }
}

@Composable
fun AddEditCompanyDialog(
    initialCompany: Company? = null,
    onLookupGstin: (suspend (String) -> Result<ApiGstinLookupResponse>)? = null,
    onDismiss: () -> Unit,
    onSave: (Company) -> Unit
) {
    val isEditing = initialCompany != null
    val container = LocalChopdaContainer.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var firmName by remember { mutableStateOf(initialCompany?.firmName ?: "") }
    var ownerName by remember { mutableStateOf(initialCompany?.ownerName ?: "") }
    var gstin by remember { mutableStateOf(initialCompany?.gstin ?: "") }
    var phone by remember { mutableStateOf(initialCompany?.phone ?: "") }
    var address by remember { mutableStateOf(initialCompany?.address ?: "") }
    var invoicePrefix by remember { mutableStateOf(initialCompany?.invoicePrefix ?: "DC") }
    var upiVpa by remember { mutableStateOf(initialCompany?.upiVpa ?: "") }

    var isFetchingGst by remember { mutableStateOf(false) }
    var isSavingFirm by remember { mutableStateOf(false) }
    var gstVerifiedName by remember { mutableStateOf<String?>(null) }
    var lastLookedUpGstin by remember { mutableStateOf(initialCompany?.gstin?.trim()?.uppercase() ?: "") }
    var detectedState by remember { mutableStateOf<String?>(null) }

    fun derivePrefix(name: String): String {
        val words = name.trim().split(com.digitalchopda.shared.util.PhoneSanitizer.WHITESPACE_REGEX).filter { it.isNotBlank() }
        val raw = if (words.size >= 2) {
            "${words[0].take(1)}${words[1].take(1)}"
        } else {
            words.firstOrNull()?.take(2) ?: "DC"
        }
        return raw.uppercase().filter { it.isLetter() }.ifEmpty { "DC" }
    }

    val handleAutoFetchGstin: (String) -> Unit = { targetGstin ->
        val cleanGst = targetGstin.trim().uppercase()
        if (cleanGst.length == 15 && onLookupGstin != null && !isFetchingGst) {
            lastLookedUpGstin = cleanGst
            isFetchingGst = true
            scope.launch {
                try {
                    val res = onLookupGstin(cleanGst)
                    if (res.isSuccess) {
                        val data = res.getOrNull()
                        if (data != null && data.success) {
                            val officialName = data.name?.ifBlank { data.tradeName } ?: data.tradeName ?: ""
                            if (officialName.isNotBlank()) {
                                firmName = officialName
                                if (invoicePrefix == "DC" || invoicePrefix.isBlank()) {
                                    invoicePrefix = derivePrefix(officialName)
                                }
                            }
                            if (!data.tradeName.isNullOrBlank()) {
                                ownerName = data.tradeName
                            }
                            if (!data.billingAddress.isNullOrBlank()) {
                                address = data.billingAddress
                            }
                            if (!data.state.isNullOrBlank()) {
                                detectedState = data.state
                            }
                            gstVerifiedName = officialName
                            try {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            } catch (_: Exception) {}
                        }
                    }
                } finally {
                    isFetchingGst = false
                }
            }
        }
    }

    LaunchedEffect(gstin) {
        val cleanGst = gstin.trim().uppercase()
        if (cleanGst.length >= 2) {
            val st = GstUtils.getStateFromGstin(cleanGst)
            if (st != null) detectedState = st
        }
        if (cleanGst.length == 15 && cleanGst != lastLookedUpGstin && gstVerifiedName == null && !isFetchingGst && onLookupGstin != null) {
            handleAutoFetchGstin(cleanGst)
        }
    }

    ChopdaModalDialog(
        onDismissRequest = onDismiss,
        title = if (isEditing) "Edit Company / Vyapar" else "Add New Company / Vyapar",
        subtitle = if (isEditing) "Update profile & tax compliance details" else "Create separate book & invoice series",
        icon = Icons.Default.Business,
        iconTint = BrandPrimaryBlue,
        widthFraction = 0.94f,
        maxHeightFraction = 0.88f,
        scrollable = true,
        buttons = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderStrokeDark)
                ) {
                    Text("Cancel", color = TextMuted, fontWeight = FontWeight.SemiBold)
                }

                Box(modifier = Modifier.weight(1.5f)) {
                    ChopdaPrimaryButton(
                        text = if (isEditing) "SAVE CHANGES" else "SAVE FIRM",
                        enabled = firmName.isNotBlank() && !isSavingFirm,
                        onClick = {
                            if (isSavingFirm) return@ChopdaPrimaryButton
                            isSavingFirm = true
                            val base = initialCompany ?: Company(
                                id = 0L,
                                firmName = firmName.trim(),
                                ownerName = ownerName.trim().ifBlank { "Owner" },
                                isActive = true,
                                createdAt = com.digitalchopda.shared.currentEpochMillis()
                            )
                            onSave(
                                base.copy(
                                    firmName = firmName.trim(),
                                    ownerName = ownerName.trim().ifBlank { base.ownerName },
                                    gstin = gstin.trim(),
                                    phone = phone.trim(),
                                    address = address.trim(),
                                    invoicePrefix = invoicePrefix.trim().ifEmpty { "DC" },
                                    upiVpa = upiVpa.trim()
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // GSTIN Input with Instant Auto-Fill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "GSTIN (Enter for Instant Auto-Fill)",
                    color = TextSubtle,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                if (onLookupGstin != null && gstin.trim().length == 15 && !isFetchingGst) {
                    Text(
                        text = "⚡ Auto-Fill Details",
                        color = BrandPrimaryBlue,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable { handleAutoFetchGstin(gstin) }
                            .padding(vertical = 2.dp)
                    )
                }
            }

            OutlinedTextField(
                value = gstin,
                onValueChange = {
                    val up = it.uppercase()
                    gstin = up
                    if (up.length != 15) gstVerifiedName = null
                },
                label = { Text("GSTIN (Optional)", color = TextSubtle) },
                placeholder = { Text("24AAAAA0000A1Z5", color = TextMuted) },
                trailingIcon = {
                    if (isFetchingGst) {
                        CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(16.dp), color = BrandPrimaryBlue)
                    } else if (gstVerifiedName != null) {
                        Icon(Icons.Default.CheckCircle, contentDescription = "Verified", tint = EmeraldJama, modifier = Modifier.size(18.dp))
                    } else if (onLookupGstin != null && gstin.trim().length == 15) {
                        IconButton(onClick = { handleAutoFetchGstin(gstin) }) {
                            Icon(Icons.Default.Bolt, contentDescription = "Fetch GST Details", tint = BrandPrimaryBlue, modifier = Modifier.size(18.dp))
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = ElevatedSlate,
                    unfocusedContainerColor = ElevatedSlate,
                    focusedBorderColor = if (gstVerifiedName != null) EmeraldJama else BrandPrimaryBlue,
                    unfocusedBorderColor = if (gstVerifiedName != null) EmeraldJama.copy(alpha = 0.7f) else BorderStrokeDark,
                    focusedTextColor = DarkNavy,
                    unfocusedTextColor = DarkNavy
                ),
                shape = RoundedCornerShape(10.dp)
            )

            if (gstVerifiedName != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(start = 2.dp)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldJama, modifier = Modifier.size(13.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "✓ Verified: $gstVerifiedName" + (if (detectedState != null) " ($detectedState)" else ""),
                        color = EmeraldJama,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            OutlinedTextField(
                value = firmName,
                onValueChange = { firmName = it },
                label = { Text("Firm / Trade Name *", color = TextSubtle) },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = ElevatedSlate,
                    unfocusedContainerColor = ElevatedSlate,
                    focusedBorderColor = BrandPrimaryBlue,
                    unfocusedBorderColor = BorderStrokeDark,
                    focusedTextColor = DarkNavy,
                    unfocusedTextColor = DarkNavy
                ),
                shape = RoundedCornerShape(10.dp)
            )

            OutlinedTextField(
                value = ownerName,
                onValueChange = { ownerName = it },
                label = { Text("Owner / Contact Name", color = TextSubtle) },
                placeholder = { Text("e.g. Rajesh Patel", color = TextMuted) },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = ElevatedSlate,
                    unfocusedContainerColor = ElevatedSlate,
                    focusedBorderColor = BrandPrimaryBlue,
                    unfocusedBorderColor = BorderStrokeDark,
                    focusedTextColor = DarkNavy,
                    unfocusedTextColor = DarkNavy
                ),
                shape = RoundedCornerShape(10.dp)
            )

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it.take(15) },
                label = { Text("Business Mobile / Phone", color = TextSubtle) },
                placeholder = { Text("e.g. 9876543210", color = TextMuted) },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = ElevatedSlate,
                    unfocusedContainerColor = ElevatedSlate,
                    focusedBorderColor = BrandPrimaryBlue,
                    unfocusedBorderColor = BorderStrokeDark,
                    focusedTextColor = DarkNavy,
                    unfocusedTextColor = DarkNavy
                ),
                shape = RoundedCornerShape(10.dp)
            )

            OutlinedTextField(
                value = invoicePrefix,
                onValueChange = { invoicePrefix = it.uppercase() },
                label = { Text("Invoice Prefix", color = TextSubtle) },
                placeholder = { Text("e.g. DC", color = TextMuted) },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = ElevatedSlate,
                    unfocusedContainerColor = ElevatedSlate,
                    focusedBorderColor = BrandPrimaryBlue,
                    unfocusedBorderColor = BorderStrokeDark,
                    focusedTextColor = DarkNavy,
                    unfocusedTextColor = DarkNavy
                ),
                shape = RoundedCornerShape(10.dp)
            )

            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text("Shop / Office Address", color = TextSubtle) },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = ElevatedSlate,
                    unfocusedContainerColor = ElevatedSlate,
                    focusedBorderColor = BrandPrimaryBlue,
                    unfocusedBorderColor = BorderStrokeDark,
                    focusedTextColor = DarkNavy,
                    unfocusedTextColor = DarkNavy
                ),
                shape = RoundedCornerShape(10.dp)
            )

            OutlinedTextField(
                value = upiVpa,
                onValueChange = { upiVpa = it.trim() },
                label = { Text("UPI Payment ID / VPA (Optional)", color = TextSubtle) },
                placeholder = { Text("e.g. sharmatraders@oksbi", color = TextMuted) },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = ElevatedSlate,
                    unfocusedContainerColor = ElevatedSlate,
                    focusedBorderColor = BrandPrimaryBlue,
                    unfocusedBorderColor = BorderStrokeDark,
                    focusedTextColor = DarkNavy,
                    unfocusedTextColor = DarkNavy
                ),
                shape = RoundedCornerShape(10.dp)
            )
        }
    }
}

@Composable
fun AddCompanyDialog(
    onLookupGstin: (suspend (String) -> Result<ApiGstinLookupResponse>)? = null,
    onDismiss: () -> Unit,
    onSave: (Company) -> Unit
) = AddEditCompanyDialog(initialCompany = null, onLookupGstin = onLookupGstin, onDismiss = onDismiss, onSave = onSave)

