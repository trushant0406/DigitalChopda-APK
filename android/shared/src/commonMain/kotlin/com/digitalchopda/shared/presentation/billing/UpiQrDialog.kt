package com.digitalchopda.shared.presentation.billing

import com.digitalchopda.shared.PlatformQrCodeImage
import com.digitalchopda.shared.platformFormatDecimal
import com.digitalchopda.shared.platformUrlEncode
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk
import com.digitalchopda.shared.core.designsystem.ChopdaBorder
import com.digitalchopda.shared.core.designsystem.ChopdaPrimaryButton
import com.digitalchopda.shared.core.designsystem.ChopdaSecondaryTonalButton
import com.digitalchopda.shared.core.designsystem.ChopdaSurfaceVariant
import com.digitalchopda.shared.core.designsystem.ElevatedSlate
import com.digitalchopda.shared.core.designsystem.FONT_FEATURE_TABULAR_NUMBERS
import com.digitalchopda.shared.core.designsystem.SuccessGreen
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextPrimary
import com.digitalchopda.shared.core.designsystem.TextWhite

import com.digitalchopda.shared.core.designsystem.BorderStrokeDark
import com.digitalchopda.shared.core.designsystem.ChopdaModalDialog

@Composable
fun UpiQrDialog(
    upiVpa: String,
    firmName: String,
    amount: Double,
    invoiceNumber: String,
    onDismiss: () -> Unit,
    onPaymentConfirmed: () -> Unit
) {
    val cleanVpa = upiVpa.trim()
    val hasValidVpa = cleanVpa.isNotBlank() && !cleanVpa.equals("merchant@upi", ignoreCase = true)

    val upiUri = remember(cleanVpa, firmName, amount, invoiceNumber) {
        if (!hasValidVpa) return@remember ""
        com.digitalchopda.shared.core.payment.UpiPaymentUtils.buildUpiUri(
            vpa = cleanVpa,
            firmName = firmName,
            amount = amount,
            note = "Bill $invoiceNumber"
        )
    }

    ChopdaModalDialog(
        onDismissRequest = onDismiss,
        title = "Instant Counter UPI",
        subtitle = "Invoice $invoiceNumber",
        icon = Icons.Default.QrCode2,
        iconTint = BrandPrimaryBlue,
        widthFraction = 0.94f,
        maxHeightFraction = 0.88f,
        scrollable = true,
        buttons = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onPaymentConfirmed,
                    enabled = hasValidVpa,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SuccessGreen,
                        contentColor = Color.White
                    ),
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Payment Received",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }

                OutlinedButton(
                    onClick = onDismiss,
                    shape = CircleShape,
                    border = androidx.compose.foundation.BorderStroke(1.dp, ChopdaBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                ) {
                    Text(text = "Cancel", color = TextMuted, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = firmName,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            )
            Text(
                text = if (hasValidVpa) "UPI ID: $cleanVpa" else "Business UPI ID not configured",
                style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
            )

            Spacer(modifier = Modifier.height(14.dp))

            if (hasValidVpa) {
                // High-contrast white optical paper canvas for scanner reliability
                Box(
                    modifier = Modifier
                        .size(220.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                        .border(1.dp, Color(0xFFDDE1E6), RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    PlatformQrCodeImage(
                        content = upiUri,
                        sizeDp = 196,
                        modifier = Modifier.size(196.dp)
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(ChopdaSurfaceVariant)
                        .border(1.dp, ChopdaBorder, RoundedCornerShape(16.dp))
                        .padding(18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Configure your firm's UPI ID in Settings -> Bank & UPI Details to display live payment QR codes.",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "₹ ${platformFormatDecimal(amount, 2)}",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Black,
                    color = BrandPrimaryBlueInk,
                    fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
                )
            )
            Text(
                text = "Scan with any UPI app (GPay, PhonePe, Paytm)",
                style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
            )
        }
    }
}
