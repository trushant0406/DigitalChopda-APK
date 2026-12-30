package com.digitalchopda.shared.presentation.billing

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalchopda.shared.core.designsystem.BorderStrokeDark
import com.digitalchopda.shared.core.designsystem.BrandAccentSoft
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.ChopdaBorder
import com.digitalchopda.shared.core.designsystem.ChopdaCanvas
import com.digitalchopda.shared.core.designsystem.ChopdaSurface
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueBorder
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk
import com.digitalchopda.shared.core.designsystem.ChopdaModalDialog
import com.digitalchopda.shared.core.designsystem.DarkNavy
import com.digitalchopda.shared.core.designsystem.DeepObsidianCanvas
import com.digitalchopda.shared.core.designsystem.ElevatedSlate
import com.digitalchopda.shared.core.designsystem.MidnightCardSurface
import com.digitalchopda.shared.core.designsystem.RubyUdharBg
import com.digitalchopda.shared.core.designsystem.RubyUdharBorder
import com.digitalchopda.shared.core.designsystem.RubyUdharInk
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextPrimary
import com.digitalchopda.shared.core.designsystem.TextSubtle
import com.digitalchopda.shared.network.ApiContactAddressDto

private fun formatLocalityText(city: String, state: String, pincode: String): String {
    val locality = listOf(city.trim(), state.trim()).filter { it.isNotBlank() }.joinToString(", ")
    val pin = pincode.trim()
    return when {
        locality.isNotBlank() && pin.isNotBlank() -> "$locality - $pin"
        locality.isNotBlank() -> locality
        pin.isNotBlank() -> pin
        else -> ""
    }
}

private fun isSameSnapshotAddress(
    aAddr: String, aCity: String, aState: String, aPin: String,
    bAddr: String, bCity: String, bState: String, bPin: String
): Boolean {
    val norm = { s: String -> s.trim().lowercase() }
    val hasAny = norm(aAddr).isNotBlank() || norm(aCity).isNotBlank() || norm(aState).isNotBlank() || norm(aPin).isNotBlank()
    return hasAny &&
        norm(aAddr) == norm(bAddr) &&
        norm(aCity) == norm(bCity) &&
        norm(aState) == norm(bState) &&
        norm(aPin) == norm(bPin)
}

/**
 * Zoho Books / Web Dashboard-parity Billing & Shipping Details accordion card.
 * Replaces legacy "Invoice details" (duplicate dates/order ref) with structured
 * Billing Address, Billing GST, Shipping Address, Same as Billing, Shipping GST, and Saved Branch Book.
 */
@Composable
fun BillToShipToPanel(
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    partyId: Long,
    partyName: String,
    partyPhone: String,
    billingAddressId: Long? = null,
    billingName: String,
    billingPhone: String,
    billingAddress: String,
    billingCity: String,
    billingState: String,
    billingPincode: String,
    billingGstin: String,
    shippingAddressId: Long? = null,
    shippingName: String,
    shippingPhone: String,
    shippingAddress: String,
    shippingCity: String,
    shippingState: String,
    shippingPincode: String,
    shippingGstin: String,
    shippingLegalName: String,
    savedAddresses: List<ApiContactAddressDto>,
    isLoadingAddresses: Boolean,
    onCopyBillingToShipping: () -> Unit,
    onSelectSavedAddress: (role: String, addr: ApiContactAddressDto) -> Unit,
    onApplyOrSaveAddress: (
        role: String,
        attentionName: String,
        phone: String,
        address: String,
        city: String,
        state: String,
        pincode: String,
        gstin: String,
        legalName: String,
        label: String,
        addressType: String,
        editingAddrId: Long?,
        saveToPartyBook: Boolean,
        onComplete: (String?) -> Unit
    ) -> Unit
) {
    var modalRole by remember { mutableStateOf<String?>(null) } // "billing" | "shipping"
    var startInFormMode by remember { mutableStateOf(false) }
    var startAsNew by remember { mutableStateOf(false) }

    val billLocality = formatLocalityText(billingCity, billingState, billingPincode)
    val shipLocality = formatLocalityText(shippingCity, shippingState, shippingPincode)
    val hasBillingAny = billingAddress.isNotBlank() || billLocality.isNotBlank() || billingName.isNotBlank()
    val hasShippingAny = shippingAddress.isNotBlank() || shipLocality.isNotBlank() ||
        shippingName.isNotBlank() || shippingGstin.isNotBlank() || shippingLegalName.isNotBlank()

    val isShippingDifferent = remember(
        billingAddress, billingCity, billingState, billingPincode, billingGstin,
        shippingAddress, shippingCity, shippingState, shippingPincode, shippingGstin, shippingLegalName, partyName
    ) {
        val norm = { s: String -> s.trim().lowercase() }
        val diffAddr =
            (norm(shippingAddress).isNotBlank() && norm(shippingAddress) != norm(billingAddress)) ||
            (norm(shippingCity).isNotBlank() && norm(shippingCity) != norm(billingCity)) ||
            (norm(shippingState).isNotBlank() && norm(shippingState) != norm(billingState)) ||
            (norm(shippingPincode).isNotBlank() && norm(shippingPincode) != norm(billingPincode))
        val diffGstin = norm(shippingGstin).isNotBlank() && norm(shippingGstin) != norm(billingGstin)
        val diffLegal = norm(shippingLegalName).isNotBlank() && norm(shippingLegalName) != norm(billingName.ifBlank { partyName })
        diffAddr || diffGstin || diffLegal
    }

    val statusPillText = when {
        isShippingDifferent -> "Ship: ${shippingCity.trim().ifBlank { "Custom" }}"
        hasBillingAny -> "Same as Billing"
        else -> "Optional"
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        // Header Row (matching Web: Building icon + "Billing & Shipping Details" + Pill + Chevron)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onToggleExpanded() }
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Business,
                contentDescription = null,
                tint = BrandPrimaryBlue,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "Billing & Shipping Details",
                style = MaterialTheme.typography.labelMedium.copy(
                    color = DarkNavy,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = statusPillText,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = if (isShippingDifferent) BrandPrimaryBlueInk else TextMuted,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp
                ),
                maxLines = 1,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (isShippingDifferent) BrandAccentSoft else ElevatedSlate)
                    .border(
                        width = 1.dp,
                        color = if (isShippingDifferent) BrandPrimaryBlueBorder else BorderStrokeDark,
                        shape = RoundedCornerShape(6.dp)
                    )
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            )
            Icon(
                imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                contentDescription = "Toggle billing & shipping details",
                tint = TextMuted,
                modifier = Modifier.size(18.dp)
            )
        }

        if (expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HorizontalDivider(color = BorderStrokeDark.copy(alpha = 0.6f))

                // ── BILLING ADDRESS SECTION ──
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable {
                                    startInFormMode = false
                                    startAsNew = false
                                    modalRole = "billing"
                                }
                                .padding(vertical = 2.dp)
                        ) {
                            Text(
                                text = "BILLING ADDRESS",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = TextMuted,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.6.sp,
                                    fontSize = 10.5.sp
                                )
                            )
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Select or edit Billing Address",
                                tint = TextMuted,
                                modifier = Modifier.size(12.dp)
                            )
                        }

                        if (savedAddresses.isNotEmpty()) {
                            Text(
                                text = "${savedAddresses.size} saved",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = BrandPrimaryBlue,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 10.sp
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(BrandAccentSoft)
                                    .clickable {
                                        startInFormMode = false
                                        startAsNew = false
                                        modalRole = "billing"
                                    }
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    if (hasBillingAny) {
                        val displayParty = partyName.takeIf { it.isNotBlank() && !it.equals("Walk-in Customer", ignoreCase = true) }
                            ?: billingName
                        if (displayParty.isNotBlank()) {
                            Text(
                                text = displayParty,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = DarkNavy,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (billingName.isNotBlank() && !billingName.equals(displayParty, ignoreCase = true)) {
                            Text(
                                text = "Attn: $billingName",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = TextMuted,
                                    fontSize = 11.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (billingAddress.isNotBlank()) {
                            Text(
                                text = billingAddress,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = TextPrimary,
                                    fontSize = 11.5.sp
                                ),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (billLocality.isNotBlank()) {
                            Text(
                                text = billLocality,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = TextMuted,
                                    fontSize = 11.5.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable {
                                    startInFormMode = savedAddresses.isEmpty()
                                    startAsNew = savedAddresses.isEmpty()
                                    modalRole = "billing"
                                }
                                .padding(vertical = 3.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = BrandPrimaryBlue, modifier = Modifier.size(14.dp))
                            Text(
                                text = "Add Billing Address",
                                color = BrandPrimaryBlue,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    HorizontalDivider(
                        color = BorderStrokeDark.copy(alpha = 0.45f),
                        modifier = Modifier.padding(vertical = 3.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "BILLING GST:",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TextSubtle,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                        )
                        Text(
                            text = if (billingGstin.isNotBlank()) {
                                "Registered (${billingGstin.trim().uppercase()})"
                            } else {
                                "Unregistered Business"
                            },
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = DarkNavy,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                HorizontalDivider(color = BorderStrokeDark.copy(alpha = 0.6f))

                // ── SHIPPING ADDRESS SECTION ──
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable {
                                    startInFormMode = false
                                    startAsNew = false
                                    modalRole = "shipping"
                                }
                                .padding(vertical = 2.dp)
                        ) {
                            Text(
                                text = "SHIPPING ADDRESS",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = TextMuted,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.6.sp,
                                    fontSize = 10.5.sp
                                )
                            )
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Select or edit Shipping Address",
                                tint = TextMuted,
                                modifier = Modifier.size(12.dp)
                            )
                        }

                        if (hasBillingAny) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { onCopyBillingToShipping() }
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "Same as Billing",
                                    tint = TextMuted,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = "Same as Billing",
                                    color = TextMuted,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    if (hasShippingAny) {
                        val shipDisplayParty = shippingLegalName.takeIf { it.isNotBlank() }
                            ?: partyName.takeIf { it.isNotBlank() && !it.equals("Walk-in Customer", ignoreCase = true) }
                            ?: shippingName
                        if (shipDisplayParty.isNotBlank()) {
                            Text(
                                text = shipDisplayParty,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = DarkNavy,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (shippingName.isNotBlank() && !shippingName.equals(shipDisplayParty, ignoreCase = true)) {
                            Text(
                                text = "Attn: $shippingName",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = TextMuted,
                                    fontSize = 11.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (shippingAddress.isNotBlank()) {
                            Text(
                                text = shippingAddress,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = TextPrimary,
                                    fontSize = 11.5.sp
                                ),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (shipLocality.isNotBlank()) {
                            Text(
                                text = shipLocality,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = TextMuted,
                                    fontSize = 11.5.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable {
                                    startInFormMode = savedAddresses.isEmpty()
                                    startAsNew = savedAddresses.isEmpty()
                                    modalRole = "shipping"
                                }
                                .padding(vertical = 3.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = BrandPrimaryBlue, modifier = Modifier.size(14.dp))
                            Text(
                                text = "Add Shipping Address",
                                color = BrandPrimaryBlue,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    HorizontalDivider(
                        color = BorderStrokeDark.copy(alpha = 0.45f),
                        modifier = Modifier.padding(vertical = 3.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "SHIPPING GST:",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = TextSubtle,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            )
                            val shipGstDisplay = when {
                                shippingGstin.isNotBlank() && shippingLegalName.isNotBlank() ->
                                    "${shippingGstin.trim().uppercase()} · ${shippingLegalName.trim()}"
                                shippingGstin.isNotBlank() -> shippingGstin.trim().uppercase()
                                shippingLegalName.isNotBlank() -> shippingLegalName.trim()
                                else -> "—"
                            }
                            Text(
                                text = shipGstDisplay,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = DarkNavy,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 11.5.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = {
                                startInFormMode = true
                                startAsNew = !hasShippingAny && shippingAddressId == null
                                modalRole = "shipping"
                            },
                            modifier = Modifier.size(26.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Shipping Address & Consignee GST",
                                tint = TextMuted,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    val activeRole = modalRole
    if (activeRole != null) {
        val isBilling = activeRole == "billing"
        BillShipAddressModal(
            role = activeRole,
            partyId = partyId,
            defaultPhone = partyPhone,
            savedAddresses = savedAddresses,
            isLoadingAddresses = isLoadingAddresses,
            startInForm = startInFormMode,
            startAsNew = startAsNew,
            currentAddressId = if (isBilling) billingAddressId else shippingAddressId,
            currentAttention = if (isBilling) billingName else shippingName,
            currentPhone = if (isBilling) billingPhone else shippingPhone,
            currentAddress = if (isBilling) billingAddress else shippingAddress,
            currentCity = if (isBilling) billingCity else shippingCity,
            currentState = if (isBilling) billingState else shippingState,
            currentPincode = if (isBilling) billingPincode else shippingPincode,
            currentGstin = if (isBilling) billingGstin else shippingGstin,
            currentLegalName = if (isBilling) "" else shippingLegalName,
            onDismiss = { modalRole = null },
            onSelectSaved = { addr ->
                onSelectSavedAddress(activeRole, addr)
                modalRole = null
            },
            onSaveOrApply = { att, ph, addr, cty, st, pin, gst, lgl, lbl, addrType, editId, saveToBook, finishCb ->
                onApplyOrSaveAddress(
                    activeRole,
                    att,
                    ph,
                    addr,
                    cty,
                    st,
                    pin,
                    gst,
                    lgl,
                    lbl,
                    addrType,
                    editId,
                    saveToBook
                ) { err ->
                    val shouldClose = err == null || err.startsWith("DEFERRED:")
                    finishCb(err)
                    if (shouldClose) {
                        modalRole = null
                    }
                }
            }
        )
    }
}

@Composable
private fun BillShipAddressModal(
    role: String,
    partyId: Long,
    defaultPhone: String,
    savedAddresses: List<ApiContactAddressDto>,
    isLoadingAddresses: Boolean,
    startInForm: Boolean,
    startAsNew: Boolean,
    currentAddressId: Long?,
    currentAttention: String,
    currentPhone: String,
    currentAddress: String,
    currentCity: String,
    currentState: String,
    currentPincode: String,
    currentGstin: String,
    currentLegalName: String,
    onDismiss: () -> Unit,
    onSelectSaved: (ApiContactAddressDto) -> Unit,
    onSaveOrApply: (
        attentionName: String,
        phone: String,
        address: String,
        city: String,
        state: String,
        pincode: String,
        gstin: String,
        legalName: String,
        label: String,
        addressType: String,
        editingAddrId: Long?,
        saveToPartyBook: Boolean,
        finishCb: (String?) -> Unit
    ) -> Unit
) {
    val isBilling = role == "billing"
    var isFormMode by remember(role, startInForm) { mutableStateOf(startInForm) }
    var editingAddrId by remember(role, startInForm, startAsNew) {
        mutableStateOf(if (startInForm && !startAsNew) currentAddressId?.takeIf { it != 0L } else null)
    }

    var attention by remember(role, startInForm, startAsNew) { mutableStateOf(if (startAsNew) "" else currentAttention) }
    var phone by remember(role, startInForm, startAsNew) { mutableStateOf(if (startAsNew) defaultPhone else currentPhone.ifBlank { defaultPhone }) }
    var address by remember(role, startInForm, startAsNew) { mutableStateOf(if (startAsNew) "" else currentAddress) }
    var city by remember(role, startInForm, startAsNew) { mutableStateOf(if (startAsNew) "" else currentCity) }
    var state by remember(role, startInForm, startAsNew) { mutableStateOf(if (startAsNew) "" else currentState) }
    var pincode by remember(role, startInForm, startAsNew) { mutableStateOf(if (startAsNew) "" else currentPincode) }
    var gstin by remember(role, startInForm, startAsNew) { mutableStateOf(if (startAsNew) "" else currentGstin) }
    var legalName by remember(role, startInForm, startAsNew) { mutableStateOf(if (startAsNew) "" else currentLegalName) }
    var label by remember(role, startInForm, startAsNew) { mutableStateOf("") }
    var addressType by remember(role, startInForm, startAsNew) {
        mutableStateOf(
            savedAddresses.firstOrNull { currentAddressId != null && it.id == currentAddressId }?.addressType
                ?: "both"
        )
    }
    var saveToBook by remember(role, partyId, startInForm, startAsNew) {
        mutableStateOf(
            if (startAsNew) partyId > 0L
            else partyId > 0L && currentAddressId != null && currentAddressId > 0L
        )
    }
    var isSaving by remember { mutableStateOf(false) }
    var modalError by remember { mutableStateOf<String?>(null) }

    val sortedAddresses = remember(savedAddresses, role) {
        savedAddresses.sortedWith(
            compareBy<ApiContactAddressDto> {
                if (it.addressType == "both" || it.addressType == role) 0 else 1
            }.thenBy {
                if (isBilling) { if (it.isDefaultBilling) 0 else 1 }
                else { if (it.isDefaultShipping) 0 else 1 }
            }
        )
    }

    fun openFormWith(
        addrId: Long?,
        att: String,
        ph: String,
        addr: String,
        cty: String,
        st: String,
        pin: String,
        gst: String,
        lgl: String,
        lbl: String,
        addrType: String = "both",
        defaultSave: Boolean
    ) {
        editingAddrId = addrId
        attention = att
        phone = ph
        address = addr
        city = cty
        state = st
        pincode = pin
        gstin = gst
        legalName = lgl
        label = lbl
        addressType = if (addrType in listOf("billing", "shipping", "both")) addrType else "both"
        saveToBook = defaultSave
        modalError = null
        isFormMode = true
    }

    ChopdaModalDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        title = if (isFormMode) {
            "${if (editingAddrId != null) "Edit" else "New"} ${if (isBilling) "Billing" else "Shipping"} Address"
        } else {
            "Select ${if (isBilling) "Billing" else "Shipping"} Address"
        },
        subtitle = if (isFormMode) {
            "Applies to this document${if (partyId > 0L) " & saved address book" else ""}"
        } else {
            "${sortedAddresses.size} saved branch address(es)"
        },
        icon = Icons.Default.LocationOn,
        iconTint = BrandPrimaryBlue,
        scrollable = true,
        buttons = {
            if (isFormMode) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        enabled = !isSaving,
                        onClick = {
                            modalError = null
                            if (sortedAddresses.isNotEmpty() && !startInForm) {
                                isFormMode = false
                            } else {
                                onDismiss()
                            }
                        },
                        modifier = Modifier.weight(1f).height(44.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Back", color = TextMuted, fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        enabled = !isSaving,
                        onClick = {
                            if (address.trim().isBlank() && city.trim().isBlank() && state.trim().isBlank()) {
                                modalError = "Please enter street address, city, or state."
                                return@Button
                            }
                            modalError = null
                            isSaving = true
                            onSaveOrApply(
                                attention,
                                phone,
                                address,
                                city,
                                state,
                                pincode,
                                gstin,
                                legalName,
                                label,
                                addressType,
                                editingAddrId,
                                saveToBook
                            ) { err ->
                                isSaving = false
                                if (err != null && !err.startsWith("DEFERRED:")) {
                                    modalError = err
                                }
                            }
                        },
                        modifier = Modifier.weight(1.4f).height(44.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue)
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Text(
                            text = if (isSaving) "Saving..." else if (saveToBook && partyId > 0L) "Save & Apply" else "Apply",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = {
                            openFormWith(
                                addrId = null,
                                att = "",
                                ph = defaultPhone,
                                addr = "",
                                cty = "",
                                st = "",
                                pin = "",
                                gst = "",
                                lgl = "",
                                lbl = "",
                                addrType = "both",
                                defaultSave = partyId > 0L
                            )
                        }
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = BrandPrimaryBlue, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("New address", color = BrandPrimaryBlue, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(
                            onClick = {
                                openFormWith(
                                    addrId = currentAddressId?.takeIf { it != 0L },
                                    att = currentAttention,
                                    ph = currentPhone.ifBlank { defaultPhone },
                                    addr = currentAddress,
                                    cty = currentCity,
                                    st = currentState,
                                    pin = currentPincode,
                                    gst = currentGstin,
                                    lgl = currentLegalName,
                                    lbl = "",
                                    addrType = "both",
                                    defaultSave = partyId > 0L && currentAddressId != null && currentAddressId > 0L
                                )
                            }
                        ) {
                            Text("Edit Current", color = BrandPrimaryBlue, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                        }
                        TextButton(onClick = onDismiss) {
                            Text("Close", color = TextMuted, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp)
                        }
                    }
                }
            }
        }
    ) {
        if (!isFormMode) {
            if (isLoadingAddresses && sortedAddresses.isEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = BrandPrimaryBlue)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Loading saved addresses...", color = TextMuted, fontSize = 12.sp)
                }
            } else if (sortedAddresses.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = ChopdaCanvas,
                    border = BorderStroke(1.dp, ChopdaBorder)
                ) {
                    Text(
                        text = "No saved addresses yet for this party. Tap \"Edit Current\" or \"+ New address\" below.",
                        color = TextMuted,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    sortedAddresses.forEach { addr ->
                        val isSelected = (currentAddressId != null && currentAddressId != 0L && addr.id == currentAddressId) ||
                            isSameSnapshotAddress(
                                addr.address.orEmpty(), addr.city.orEmpty(), addr.state.orEmpty(), addr.pincode.orEmpty(),
                                currentAddress, currentCity, currentState, currentPincode
                            )
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectSaved(addr) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) BrandAccentSoft else ChopdaSurface,
                            border = BorderStroke(
                                width = if (isSelected) 1.6.dp else 1.dp,
                                color = if (isSelected) BrandPrimaryBlue else ChopdaBorder
                            )
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(11.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = addr.attentionName?.takeIf { it.isNotBlank() }
                                                ?: addr.label?.takeIf { it.isNotBlank() }
                                                ?: "Saved Address",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = DarkNavy,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.5.sp
                                            )
                                        )
                                        val badgeText = addr.label?.takeIf { it.isNotBlank() }
                                            ?: if (addr.isDefaultBilling) "Primary Billing"
                                            else if (addr.isDefaultShipping) "Primary Shipping"
                                            else ""
                                        if (badgeText.isNotBlank()) {
                                            Text(
                                                text = badgeText,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = BrandPrimaryBlue,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 9.5.sp
                                                ),
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(BrandAccentSoft)
                                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                    if (!addr.address.isNullOrBlank()) {
                                        Text(addr.address, color = TextPrimary, fontSize = 11.5.sp)
                                    }
                                    val loc = formatLocalityText(addr.city.orEmpty(), addr.state.orEmpty(), addr.pincode.orEmpty())
                                    if (loc.isNotBlank()) {
                                        Text(loc, color = TextMuted, fontSize = 11.sp)
                                    }
                                    if (!addr.gstin.isNullOrBlank()) {
                                        Text("GSTIN: ${addr.gstin}", color = BrandPrimaryBlue, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Selected",
                                            tint = BrandPrimaryBlue,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                    }
                                    IconButton(
                                        onClick = {
                                            openFormWith(
                                                addrId = addr.id.takeIf { it != 0L },
                                                att = addr.attentionName.orEmpty(),
                                                ph = addr.phone.orEmpty(),
                                                addr = addr.address.orEmpty(),
                                                cty = addr.city.orEmpty(),
                                                st = addr.state.orEmpty(),
                                                pin = addr.pincode.orEmpty(),
                                                gst = addr.gstin.orEmpty(),
                                                lgl = addr.legalName.orEmpty(),
                                                lbl = addr.label.orEmpty(),
                                                addrType = addr.addressType ?: "both",
                                                defaultSave = partyId > 0L && addr.id > 0L
                                            )
                                        },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Edit address",
                                            tint = TextMuted,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!modalError.isNullOrBlank()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        color = RubyUdharBg,
                        border = BorderStroke(1.dp, RubyUdharBorder)
                    ) {
                        Text(
                            text = modalError!!,
                            color = RubyUdharInk,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf("both" to "Both", "billing" to "Billing Only", "shipping" to "Shipping Only").forEach { (key, title) ->
                        val active = addressType == key
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) BrandAccentSoft else ElevatedSlate)
                                .border(1.dp, if (active) BrandPrimaryBlue else BorderStrokeDark, RoundedCornerShape(8.dp))
                                .clickable { addressType = key }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = title,
                                fontSize = 10.5.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) BrandPrimaryBlue else TextMuted
                            )
                        }
                    }
                }
                if (partyId > 0L) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(ElevatedSlate)
                            .clickable { saveToBook = !saveToBook }
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Save to party address book", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = DarkNavy)
                            Text("Reuse for future bills", fontSize = 10.sp, color = TextMuted)
                        }
                        Switch(checked = saveToBook, onCheckedChange = { saveToBook = it })
                    }
                    if (saveToBook) {
                        OutlinedTextField(
                            value = label,
                            onValueChange = { label = it },
                            label = { Text("Branch / Address Label (e.g. Godown, Branch 2)", fontSize = 11.sp) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                }
                OutlinedTextField(
                    value = attention,
                    onValueChange = { attention = it },
                    label = { Text("Attention / Contact Name", fontSize = 11.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number", fontSize = 11.sp) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text(if (isBilling) "Billing Street Address" else "Shipping Street Address", fontSize = 11.sp) },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = city,
                        onValueChange = { city = it },
                        label = { Text("City", fontSize = 11.sp) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    )
                    OutlinedTextField(
                        value = state,
                        onValueChange = { state = it },
                        label = { Text("State", fontSize = 11.sp) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    )
                    OutlinedTextField(
                        value = pincode,
                        onValueChange = { pincode = it.filter { ch -> ch.isDigit() }.take(6) },
                        label = { Text("Pin", fontSize = 11.sp) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(0.75f),
                        shape = RoundedCornerShape(8.dp)
                    )
                }
                if (isBilling) {
                    OutlinedTextField(
                        value = gstin,
                        onValueChange = { raw ->
                            val clean = raw.uppercase().filter { ch -> ch.isLetterOrDigit() }.take(15)
                            gstin = clean
                            if (clean.length >= 2) {
                                com.digitalchopda.shared.core.network.GstUtils.getStateFromGstin(clean)?.let { state = it }
                            }
                        },
                        label = { Text("Billing GSTIN (Optional)", fontSize = 11.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )
                } else {
                    OutlinedTextField(
                        value = legalName,
                        onValueChange = { legalName = it },
                        label = { Text("Consignee Legal / Trade Name (Optional)", fontSize = 11.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )
                    OutlinedTextField(
                        value = gstin,
                        onValueChange = { raw ->
                            val clean = raw.uppercase().filter { ch -> ch.isLetterOrDigit() }.take(15)
                            gstin = clean
                            if (clean.length >= 2) {
                                com.digitalchopda.shared.core.network.GstUtils.getStateFromGstin(clean)?.let { state = it }
                            }
                        },
                        label = { Text("Shipping GSTIN (Optional)", fontSize = 11.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )
                }
            }
        }
    }
}
