package com.digitalchopda.shared.presentation.party

import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.digitalchopda.shared.LocalChopdaContainer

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import com.digitalchopda.shared.core.designsystem.ChopdaModalDialog
import com.digitalchopda.shared.core.designsystem.ChopdaModalPrimaryButton
import com.digitalchopda.shared.core.designsystem.ChopdaModalSecondaryButton
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.digitalchopda.shared.core.designsystem.BorderStrokeDark
import com.digitalchopda.shared.core.designsystem.BorderStrokeLight
import com.digitalchopda.shared.core.designsystem.BrandAccentSoft
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.BentoEmeraldTint
import com.digitalchopda.shared.core.designsystem.BentoRoseTint
import com.digitalchopda.shared.core.designsystem.ChopdaBorder
import com.digitalchopda.shared.core.designsystem.ChopdaSurfaceVariant
import com.digitalchopda.shared.core.designsystem.TextPrimary
import com.digitalchopda.shared.core.designsystem.DarkNavy
import com.digitalchopda.shared.core.designsystem.ElevatedSlate
import com.digitalchopda.shared.core.designsystem.EmeraldJama
import com.digitalchopda.shared.core.designsystem.MidnightCardSurface
import com.digitalchopda.shared.core.designsystem.RubyUdhar
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextSubtle
import com.digitalchopda.shared.core.designsystem.TextWhite
import com.digitalchopda.shared.network.ApiGstinLookupResponse
import com.digitalchopda.shared.core.network.GstUtils
import com.digitalchopda.shared.data.local.entity.CustomerEntity
import kotlinx.coroutines.launch

val PARTY_TAG_OPTIONS = listOf("Active Party", "Wholesale", "Retail", "Distributor", "VIP", "Supplier", "Corporate")

@Composable
fun AddEditPartyDialog(
    companyId: Long,
    party: CustomerEntity? = null,
    onLookupGstin: (suspend (String) -> Result<ApiGstinLookupResponse>)? = null,
    externalIsSaving: Boolean? = null,
    onDismiss: () -> Unit,
    onSave: (CustomerEntity) -> Unit
) {
    val isEdit = party != null
    val container = LocalChopdaContainer.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf(party?.name ?: "") }
    var phone by remember { mutableStateOf(party?.phone ?: "") }
    var partyType by remember {
        mutableStateOf(
            if (party?.partyType.equals("supplier", ignoreCase = true)) "supplier" else "customer"
        )
    } // customer / supplier
    var partyTag by remember { mutableStateOf(party?.partyTag ?: "Active Party") }
    var openingBalance by remember { mutableStateOf(if ((party?.openingBalance ?: 0.0) != 0.0) party!!.openingBalance.toString() else "0") }
    var openingBalanceType by remember { mutableStateOf(party?.openingBalanceType ?: "to_receive") } // to_receive / to_pay
    var creditLimit by remember { mutableStateOf(if ((party?.creditLimit ?: 0.0) != 0.0) party!!.creditLimit.toString() else "0") }
    var gstin by remember { mutableStateOf(party?.gstin ?: "") }
    var pan by remember { mutableStateOf(party?.pan ?: "") }
    var address by remember { mutableStateOf(party?.address ?: "") }
    var city by remember { mutableStateOf(party?.city ?: "") }
    var state by remember { mutableStateOf(party?.state ?: "Gujarat") }
    var pincode by remember { mutableStateOf(party?.pincode ?: "") }
    var email by remember { mutableStateOf(party?.email ?: "") }
    var shippingSameAsBilling by remember {
        mutableStateOf(
            party == null ||
                party.shippingAddress.isBlank() ||
                party.shippingAddress.equals(party.address, ignoreCase = true)
        )
    }
    var shippingAddress by remember { mutableStateOf(party?.shippingAddress?.ifBlank { party.address } ?: "") }
    var shippingCity by remember { mutableStateOf(party?.shippingCity?.ifBlank { party.city } ?: "") }
    var shippingState by remember { mutableStateOf(party?.shippingState?.ifBlank { party.state } ?: "Gujarat") }
    var shippingPincode by remember { mutableStateOf(party?.shippingPincode?.ifBlank { party.pincode } ?: "") }
    var creditPeriodDays by remember { mutableStateOf((party?.creditPeriodDays ?: 30).toString()) }
    var overdueInterestRate by remember {
        mutableStateOf(if ((party?.overdueInterestRate ?: 0.0) > 0.0) party!!.overdueInterestRate.toString() else "")
    }

    val initialGstin = remember(party?.id) { party?.gstin?.trim()?.uppercase() ?: "" }
    var lastLookedUpGstin by remember(party?.id) { mutableStateOf(initialGstin) }
    var isFetchingGst by remember { mutableStateOf(false) }
    var gstVerifiedName by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var internalIsSaving by remember { mutableStateOf(false) }
    val isSaving = externalIsSaving ?: internalIsSaving

    val handleAutoFetchGstin: (String) -> Unit = { targetGstin ->
        val cleanGst = targetGstin.trim().uppercase()
        if (cleanGst.length == 15 && onLookupGstin != null && !isFetchingGst) {
            lastLookedUpGstin = cleanGst
            isFetchingGst = true
            errorMessage = null
            scope.launch {
                try {
                    val res = onLookupGstin(cleanGst)
                    if (res.isSuccess) {
                        val data = res.getOrNull()
                        if (data != null && data.success) {
                            val officialName = data.name?.ifBlank { data.tradeName } ?: data.tradeName ?: ""
                            if (name.isBlank() || name.startsWith("Party", ignoreCase = true)) {
                                name = officialName
                            }
                            if (!data.billingAddress.isNullOrBlank()) {
                                address = data.billingAddress
                                if (shippingSameAsBilling) shippingAddress = data.billingAddress
                            }
                            if (!data.city.isNullOrBlank()) {
                                city = data.city
                                if (shippingSameAsBilling) shippingCity = data.city
                            }
                            if (!data.state.isNullOrBlank()) {
                                state = data.state
                                if (shippingSameAsBilling) shippingState = data.state
                            }
                            if (!data.pan.isNullOrBlank()) {
                                pan = data.pan
                            } else {
                                val derived = GstUtils.extractPanFromGstin(cleanGst)
                                if (derived != null) pan = derived
                            }
                            gstVerifiedName = officialName
                            try {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            } catch (_: Exception) {}
                        } else {
                            errorMessage = data?.message ?: "Could not verify GSTIN details"
                        }
                    } else {
                        errorMessage = res.exceptionOrNull()?.message ?: "GST portal lookup failed"
                    }
                } finally {
                    isFetchingGst = false
                }
            }
        }
    }

    // Auto-detect Indian State & PAN, and trigger auto-fetch when 15 characters are entered
    LaunchedEffect(gstin) {
        val cleanGst = gstin.trim().uppercase()
        if (cleanGst.length >= 2) {
            val st = GstUtils.getStateFromGstin(cleanGst)
            if (st != null) state = st
        }
        if (cleanGst.length >= 12 && pan.isBlank()) {
            val derivedPan = GstUtils.extractPanFromGstin(cleanGst)
            if (derivedPan != null) pan = derivedPan
        }
        if (
            cleanGst.length == 15 &&
            cleanGst != lastLookedUpGstin &&
            gstVerifiedName == null &&
            !isFetchingGst &&
            onLookupGstin != null
        ) {
            handleAutoFetchGstin(cleanGst)
        }
    }

    val initialPartyType = if (party?.partyType.equals("supplier", ignoreCase = true)) "supplier" else "customer"
    val initialOpeningBalance = if ((party?.openingBalance ?: 0.0) != 0.0) party!!.openingBalance.toString() else "0"
    val initialCreditLimit = if ((party?.creditLimit ?: 0.0) != 0.0) party!!.creditLimit.toString() else "0"
    val initialOverdueInterestRate = if ((party?.overdueInterestRate ?: 0.0) > 0.0) party!!.overdueInterestRate.toString() else ""
    val initialShippingAddress = party?.shippingAddress?.ifBlank { party.address } ?: ""
    val initialShippingCity = party?.shippingCity?.ifBlank { party.city } ?: ""
    val initialShippingState = party?.shippingState?.ifBlank { party.state } ?: "Gujarat"
    val initialShippingPincode = party?.shippingPincode?.ifBlank { party.pincode } ?: ""
    val hasUnsavedChanges = name != (party?.name ?: "") ||
        phone != (party?.phone ?: "") ||
        partyType != initialPartyType ||
        partyTag != (party?.partyTag ?: "Active Party") ||
        openingBalance != initialOpeningBalance ||
        openingBalanceType != (party?.openingBalanceType ?: "to_receive") ||
        creditLimit != initialCreditLimit ||
        gstin != (party?.gstin ?: "") ||
        pan != (party?.pan ?: "") ||
        address != (party?.address ?: "") ||
        city != (party?.city ?: "") ||
        state != (party?.state ?: "Gujarat") ||
        pincode != (party?.pincode ?: "") ||
        email != (party?.email ?: "") ||
        creditPeriodDays != (party?.creditPeriodDays?.toString() ?: "30") ||
        overdueInterestRate != initialOverdueInterestRate ||
        shippingAddress != initialShippingAddress ||
        shippingCity != initialShippingCity ||
        shippingState != initialShippingState ||
        shippingPincode != initialShippingPincode

    ChopdaModalDialog(
        onDismissRequest = onDismiss,
        title = if (isEdit) "Edit Party" else "+ Add New Party",
        subtitle = "Khata Master • Sovereign Ledger",
        icon = Icons.Default.Person,
        widthFraction = 1f,
        maxHeightFraction = 0.92f,
        isBottomSheet = true,
        hasUnsavedChanges = hasUnsavedChanges,
        buttons = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ChopdaModalSecondaryButton(
                    text = "Cancel",
                    onClick = onDismiss,
                    enabled = !isSaving,
                    modifier = Modifier.weight(1f)
                )

                ChopdaModalPrimaryButton(
                    text = if (isEdit) "UPDATE PARTY" else "SAVE PARTY",
                    containerColor = BrandPrimaryBlue,
                    enabled = !isSaving,
                    isLoading = isSaving,
                    modifier = Modifier.weight(1.5f),
                    onClick = {
                        if (isSaving) return@ChopdaModalPrimaryButton
                        if (name.isBlank()) {
                            errorMessage = "Party name is required"
                            return@ChopdaModalPrimaryButton
                        }
                        val digitsOnlyPhone = phone.filter { it.isDigit() }
                        if (digitsOnlyPhone.length < 10 || digitsOnlyPhone.length > 15) {
                            errorMessage = "Enter a valid 10 to 15 digit phone number"
                            return@ChopdaModalPrimaryButton
                        }
                        val cleanGstInput = gstin.trim().uppercase()
                        if (cleanGstInput.isNotEmpty() && !Regex("^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][0-9A-Z]Z[0-9A-Z]$").matches(cleanGstInput)) {
                            errorMessage = "Enter a valid 15-character GSTIN (e.g. 24ABCDE1234F1Z5)"
                            return@ChopdaModalPrimaryButton
                        }
                        val cleanPanInput = pan.trim().uppercase()
                        if (cleanPanInput.isNotEmpty() && !Regex("^[A-Z]{5}[0-9]{4}[A-Z]$").matches(cleanPanInput)) {
                            errorMessage = "Enter a valid 10-character PAN (e.g. ABCDE1234F)"
                            return@ChopdaModalPrimaryButton
                        }

                        val openBalNum = (openingBalance.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
                        val credLimitNum = (creditLimit.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)

                        val initialOpeningSigned = if (party != null) {
                            if (party.openingBalanceType == "to_receive") party.openingBalance else -party.openingBalance
                        } else 0.0
                        val newOpeningSigned = if (openingBalanceType == "to_receive") openBalNum else -openBalNum
                        val openingDelta = newOpeningSigned - initialOpeningSigned

                        val finalBalance = if (party != null) {
                            party.balance + openingDelta
                        } else {
                            newOpeningSigned
                        }

                        val resolvedCreditDays = creditPeriodDays.toIntOrNull()?.coerceAtLeast(0) ?: 30
                        val resolvedOverdueRate = overdueInterestRate.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                        val effShipAddr = if (shippingSameAsBilling) address.trim() else shippingAddress.trim()
                        val effShipCity = if (shippingSameAsBilling) city.trim() else shippingCity.trim()
                        val effShipState = if (shippingSameAsBilling) state.trim() else shippingState.trim()
                        val effShipPin = if (shippingSameAsBilling) pincode.trim() else shippingPincode.trim()

                        val newParty = party?.copy(
                            companyId = companyId,
                            name = name.trim(),
                            phone = digitsOnlyPhone,
                            partyType = partyType,
                            partyTag = partyTag,
                            openingBalance = openBalNum,
                            openingBalanceType = openingBalanceType,
                            creditLimit = credLimitNum,
                            creditPeriodDays = resolvedCreditDays,
                            overdueInterestRate = resolvedOverdueRate,
                            gstin = cleanGstInput,
                            pan = cleanPanInput,
                            address = address.trim(),
                            city = city.trim(),
                            state = state.trim(),
                            pincode = pincode.trim(),
                            email = email.trim(),
                            shippingName = name.trim(),
                            shippingPhone = digitsOnlyPhone,
                            shippingAddress = effShipAddr,
                            shippingCity = effShipCity,
                            shippingState = effShipState,
                            shippingPincode = effShipPin,
                            balance = finalBalance
                        ) ?: CustomerEntity(
                            id = 0L,
                            companyId = companyId,
                            name = name.trim(),
                            phone = digitsOnlyPhone,
                            partyType = partyType,
                            partyTag = partyTag,
                            openingBalance = openBalNum,
                            openingBalanceType = openingBalanceType,
                            creditLimit = credLimitNum,
                            creditPeriodDays = resolvedCreditDays,
                            overdueInterestRate = resolvedOverdueRate,
                            gstin = cleanGstInput,
                            pan = cleanPanInput,
                            address = address.trim(),
                            city = city.trim(),
                            state = state.trim(),
                            pincode = pincode.trim(),
                            email = email.trim(),
                            shippingName = name.trim(),
                            shippingPhone = digitsOnlyPhone,
                            shippingAddress = effShipAddr,
                            shippingCity = effShipCity,
                            shippingState = effShipState,
                            shippingPincode = effShipPin,
                            balance = finalBalance
                        )
                        if (externalIsSaving == null) internalIsSaving = true
                        onSave(newParty)
                    }
                )
            }
        }
    ) {
        // Error message
                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = RubyUdhar,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                // Party Name Field
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; errorMessage = null },
                    label = { Text("Party Name *") },
                    placeholder = { Text("e.g. Ramesh Bhai / Sharma Textiles") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = BrandPrimaryBlue,
                        unfocusedBorderColor = ChopdaBorder,
                        focusedLabelColor = BrandPrimaryBlue,
                        unfocusedLabelColor = TextSubtle
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Phone Field
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it; errorMessage = null },
                    label = { Text("Mobile Phone *") },
                    placeholder = { Text("e.g. 9876543210") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone,
                        imeAction = ImeAction.Next
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = BrandPrimaryBlue,
                        unfocusedBorderColor = ChopdaBorder,
                        focusedLabelColor = BrandPrimaryBlue,
                        unfocusedLabelColor = TextSubtle
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Party Type Selector (Customer / Supplier)
                Text(
                    text = "PARTY TYPE",
                    color = TextSubtle,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("customer" to "Customer", "supplier" to "Supplier").forEach { (type, label) ->
                        val isSelected = partyType == type
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) BrandPrimaryBlue else ElevatedSlate)
                                .border(1.dp, if (isSelected) BrandPrimaryBlue else BorderStrokeDark, RoundedCornerShape(10.dp))
                                .clickable { partyType = type }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = if (isSelected) Color.White else DarkNavy,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Tag Chips
                Text(
                    text = "CATEGORY / TAG",
                    color = TextSubtle,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                val tagOptions = remember(party?.partyTag) {
                    val customTag = party?.partyTag?.trim().orEmpty()
                    if (customTag.isNotBlank() && PARTY_TAG_OPTIONS.none { it.equals(customTag, ignoreCase = true) }) {
                        listOf(customTag) + PARTY_TAG_OPTIONS
                    } else {
                        PARTY_TAG_OPTIONS
                    }
                }
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(
                        items = tagOptions,
                        key = { it }
                    ) { tag ->
                        val isSelected = partyTag == tag
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) BrandAccentSoft else ElevatedSlate)
                                .border(1.dp, if (isSelected) BrandPrimaryBlue else BorderStrokeDark, RoundedCornerShape(10.dp))
                                .clickable { partyTag = tag }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = tag,
                                color = if (isSelected) BrandPrimaryBlue else DarkNavy,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Opening Khata & Credit Terms (matches Web Dashboard)
                val openingAmtValue = openingBalance.toDoubleOrNull() ?: 0.0
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Opening Khata & Credit Terms",
                        color = DarkNavy,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (openingAmtValue > 0.0) {
                            val dirLabel = if (openingBalanceType == "to_receive") "Receivable" else "Payable"
                            "$dirLabel (${com.digitalchopda.shared.util.CurrencyFormatter.formatINR(openingAmtValue)})"
                        } else {
                            "Settled (₹0)"
                        },
                        color = if (openingAmtValue > 0.0) BrandPrimaryBlue else EmeraldJama,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))

                // Opening ₹ & Direction
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = openingBalance,
                        onValueChange = { openingBalance = it },
                        label = { Text("Opening ₹") },
                        placeholder = { Text("0") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Next
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = BrandPrimaryBlue,
                            unfocusedBorderColor = ChopdaBorder,
                            focusedLabelColor = BrandPrimaryBlue,
                            unfocusedLabelColor = TextSubtle
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Direction",
                            color = TextSubtle,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (openingBalanceType == "to_receive") BentoEmeraldTint else ChopdaSurfaceVariant)
                                    .border(1.dp, if (openingBalanceType == "to_receive") EmeraldJama else BorderStrokeDark, RoundedCornerShape(10.dp))
                                    .clickable { openingBalanceType = "to_receive" }
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "To Receive",
                                    color = if (openingBalanceType == "to_receive") EmeraldJama else DarkNavy,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (openingBalanceType == "to_pay") BentoRoseTint else ChopdaSurfaceVariant)
                                    .border(1.dp, if (openingBalanceType == "to_pay") RubyUdhar else BorderStrokeDark, RoundedCornerShape(10.dp))
                                    .clickable { openingBalanceType = "to_pay" }
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "To Pay",
                                    color = if (openingBalanceType == "to_pay") RubyUdhar else DarkNavy,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Credit Limit
                OutlinedTextField(
                    value = creditLimit,
                    onValueChange = { creditLimit = it },
                    label = { Text("Credit Limit (₹)") },
                    placeholder = { Text("0.00") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Next
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = BrandPrimaryBlue,
                        unfocusedBorderColor = ChopdaBorder,
                        focusedLabelColor = BrandPrimaryBlue,
                        unfocusedLabelColor = TextSubtle
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Statutory Header & 1-Tap Auto Fill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "STATUTORY & TAX DETAILS",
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
                Spacer(modifier = Modifier.height(6.dp))

                // GSTIN & PAN
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = gstin,
                        onValueChange = {
                            gstin = it.uppercase()
                            if (it.length != 15) gstVerifiedName = null
                        },
                        label = { Text("GSTIN (15-digit)") },
                        placeholder = { Text("24XXXXX...") },
                        singleLine = true,
                        trailingIcon = {
                            if (isFetchingGst) {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(16.dp),
                                    color = BrandPrimaryBlue
                                )
                            } else if (gstVerifiedName != null) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Verified",
                                    tint = EmeraldJama,
                                    modifier = Modifier.size(18.dp)
                                )
                            } else if (onLookupGstin != null && gstin.trim().length == 15) {
                                IconButton(onClick = { handleAutoFetchGstin(gstin) }) {
                                    Icon(
                                        imageVector = Icons.Default.Bolt,
                                        contentDescription = "Fetch GST Details",
                                        tint = BrandPrimaryBlue,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Characters,
                            imeAction = ImeAction.Next
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = if (gstVerifiedName != null) EmeraldJama else BrandPrimaryBlue,
                            unfocusedBorderColor = if (gstVerifiedName != null) EmeraldJama.copy(alpha = 0.7f) else BorderStrokeDark,
                            focusedLabelColor = if (gstVerifiedName != null) EmeraldJama else BrandPrimaryBlue,
                            unfocusedLabelColor = TextSubtle
                        ),
                        modifier = Modifier.weight(1.2f)
                    )

                    OutlinedTextField(
                        value = pan,
                        onValueChange = { pan = it.uppercase() },
                        label = { Text("PAN Number") },
                        placeholder = { Text("ABCDE1234F") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Characters,
                            imeAction = ImeAction.Next
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = BrandPrimaryBlue,
                            unfocusedBorderColor = ChopdaBorder,
                            focusedLabelColor = BrandPrimaryBlue,
                            unfocusedLabelColor = TextSubtle
                        ),
                        modifier = Modifier.weight(0.9f)
                    )
                }

                if (gstVerifiedName != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 4.dp, start = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Verified",
                            tint = EmeraldJama,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "✓ Verified: $gstVerifiedName ($state)",
                            color = EmeraldJama,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Address & City
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = city,
                        onValueChange = { city = it },
                        label = { Text("City") },
                        placeholder = { Text("Surat") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = BrandPrimaryBlue,
                            unfocusedBorderColor = ChopdaBorder,
                            focusedLabelColor = BrandPrimaryBlue,
                            unfocusedLabelColor = TextSubtle
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = state,
                        onValueChange = { state = it },
                        label = { Text("State") },
                        placeholder = { Text("Gujarat") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = BrandPrimaryBlue,
                            unfocusedBorderColor = ChopdaBorder,
                            focusedLabelColor = BrandPrimaryBlue,
                            unfocusedLabelColor = TextSubtle
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = pincode,
                        onValueChange = { pincode = it.filter { ch -> ch.isDigit() }.take(6) },
                        label = { Text("Pincode") },
                        placeholder = { Text("395002") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = BrandPrimaryBlue,
                            unfocusedBorderColor = ChopdaBorder,
                            focusedLabelColor = BrandPrimaryBlue,
                            unfocusedLabelColor = TextSubtle
                        ),
                        modifier = Modifier.weight(0.9f)
                    )
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email (Optional)") },
                        placeholder = { Text("party@email.com") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = BrandPrimaryBlue,
                            unfocusedBorderColor = ChopdaBorder,
                            focusedLabelColor = BrandPrimaryBlue,
                            unfocusedLabelColor = TextSubtle
                        ),
                        modifier = Modifier.weight(1.3f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = address,
                    onValueChange = {
                        address = it
                        if (shippingSameAsBilling) shippingAddress = it
                    },
                    label = { Text("Billing Address") },
                    placeholder = { Text("Shop / Office address...") },
                    maxLines = 2,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Next
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = BrandPrimaryBlue,
                        unfocusedBorderColor = ChopdaBorder,
                        focusedLabelColor = BrandPrimaryBlue,
                        unfocusedLabelColor = TextSubtle
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(ElevatedSlate)
                        .clickable { shippingSameAsBilling = !shippingSameAsBilling }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Shipping address same as Billing",
                        color = DarkNavy,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    androidx.compose.material3.Switch(
                        checked = shippingSameAsBilling,
                        onCheckedChange = { shippingSameAsBilling = it }
                    )
                }

                if (!shippingSameAsBilling) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = shippingAddress,
                        onValueChange = { shippingAddress = it },
                        label = { Text("Shipping Address") },
                        placeholder = { Text("Warehouse / Site delivery address...") },
                        maxLines = 2,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = BrandPrimaryBlue,
                            unfocusedBorderColor = ChopdaBorder,
                            focusedLabelColor = BrandPrimaryBlue,
                            unfocusedLabelColor = TextSubtle
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = shippingCity,
                            onValueChange = { shippingCity = it },
                            label = { Text("Ship City") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedBorderColor = BrandPrimaryBlue,
                                unfocusedBorderColor = ChopdaBorder,
                                focusedLabelColor = BrandPrimaryBlue,
                                unfocusedLabelColor = TextSubtle
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = shippingState,
                            onValueChange = { shippingState = it },
                            label = { Text("Ship State") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedBorderColor = BrandPrimaryBlue,
                                unfocusedBorderColor = ChopdaBorder,
                                focusedLabelColor = BrandPrimaryBlue,
                                unfocusedLabelColor = TextSubtle
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = shippingPincode,
                            onValueChange = { shippingPincode = it.filter { ch -> ch.isDigit() }.take(6) },
                            label = { Text("Pin") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedBorderColor = BrandPrimaryBlue,
                                unfocusedBorderColor = ChopdaBorder,
                                focusedLabelColor = BrandPrimaryBlue,
                                unfocusedLabelColor = TextSubtle
                            ),
                            modifier = Modifier.weight(0.8f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = creditPeriodDays,
                        onValueChange = { creditPeriodDays = it.filter { ch -> ch.isDigit() }.take(3) },
                        label = { Text("Credit Days") },
                        placeholder = { Text("30") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = BrandPrimaryBlue,
                            unfocusedBorderColor = ChopdaBorder,
                            focusedLabelColor = BrandPrimaryBlue,
                            unfocusedLabelColor = TextSubtle
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = overdueInterestRate,
                        onValueChange = { overdueInterestRate = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Overdue Int % p.a.") },
                        placeholder = { Text("0.0") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = BrandPrimaryBlue,
                            unfocusedBorderColor = ChopdaBorder,
                            focusedLabelColor = BrandPrimaryBlue,
                            unfocusedLabelColor = TextSubtle
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
    }
}
