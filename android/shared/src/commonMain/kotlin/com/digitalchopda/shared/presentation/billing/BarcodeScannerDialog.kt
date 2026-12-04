package com.digitalchopda.shared.presentation.billing

import androidx.compose.runtime.Composable
import com.digitalchopda.shared.PlatformBarcodeScannerSheet

@Composable
fun BarcodeScannerDialog(
    onBarcodeScanned: (String) -> Unit,
    onDismiss: () -> Unit
) {
    PlatformBarcodeScannerSheet(
        onBarcodeScanned = onBarcodeScanned,
        onDismiss = onDismiss
    )
}
