package com.digitalchopda.app.presentation.billing

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraControl
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.materialIcon
import androidx.compose.material.icons.materialPath
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.compose.material3.OutlinedButton
import com.digitalchopda.shared.core.designsystem.BorderStrokeDark
import com.digitalchopda.shared.core.designsystem.BorderStrokeLight
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueLight
import com.digitalchopda.shared.core.designsystem.ChopdaModalDialog
import com.digitalchopda.shared.core.designsystem.ChopdaPrimaryButton
import com.digitalchopda.shared.core.designsystem.ElevatedSlate
import com.digitalchopda.shared.core.designsystem.MidnightCardSurface
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextSubtle
import com.digitalchopda.shared.core.designsystem.TextWhite
import com.google.zxing.BinaryBitmap
import com.google.zxing.MultiFormatReader
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.common.HybridBinarizer
import java.util.concurrent.Executors

@Composable
fun BarcodeScannerDialog(
    onDismiss: () -> Unit,
    onBarcodeScanned: (String) -> Unit
) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    var manualBarcode by remember { mutableStateOf("") }
    var isTorchEnabled by remember { mutableStateOf(false) }
    var continuousScan by remember { mutableStateOf(false) }
    var lastScannedCode by remember { mutableStateOf("") }
    var lastScannedTimeMs by remember { mutableStateOf(0L) }
    var scanCount by remember { mutableStateOf(0) }
    var cameraControl by remember { mutableStateOf<CameraControl?>(null) }

    fun triggerVibration() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vibratorManager?.defaultVibrator?.vibrate(VibrationEffect.createOneShot(100, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                @Suppress("DEPRECATION")
                vibrator?.vibrate(100)
            }
        } catch (_: Exception) {}
    }

    ChopdaModalDialog(
        onDismissRequest = onDismiss,
        title = "Scan Tag / Barcode",
        subtitle = "Point camera or enter SKU manually",
        icon = QrCodeScannerIcon,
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
                    Text(if (continuousScan && scanCount > 0) "Done ($scanCount)" else "Cancel", color = TextMuted, fontWeight = FontWeight.SemiBold)
                }

                if (manualBarcode.isNotBlank()) {
                    Box(modifier = Modifier.weight(1.5f)) {
                        ChopdaPrimaryButton(
                            text = "Add Item",
                            onClick = {
                                onBarcodeScanned(manualBarcode.trim())
                                onDismiss()
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (hasCameraPermission) {
                // CameraX View Container
                Box(
                    modifier = Modifier
                        .size(240.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(2.dp, BrandPrimaryBlue, RoundedCornerShape(16.dp))
                        .background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    CameraPreview(
                        onBarcodeDetected = { code ->
                            val now = System.currentTimeMillis()
                            if (continuousScan && code == lastScannedCode && (now - lastScannedTimeMs) < 1200L) {
                                return@CameraPreview
                            }
                            lastScannedCode = code
                            lastScannedTimeMs = now
                            scanCount++
                            triggerVibration()
                            onBarcodeScanned(code)
                            if (!continuousScan) {
                                onDismiss()
                            }
                        },
                        onCameraControlReady = { control ->
                            cameraControl = control
                        }
                    )

                    // Laser Scanning Animation
                    val infiniteTransition = rememberInfiniteTransition(label = "laser")
                    val laserOffset by infiniteTransition.animateFloat(
                        initialValue = 0.1f,
                        targetValue = 0.9f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(1500, easing = FastOutSlowInEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "laser_y"
                    )

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val yPos = size.height * laserOffset
                        drawLine(
                            color = BrandPrimaryBlueLight,
                            start = Offset(16.dp.toPx(), yPos),
                            end = Offset(size.width - 16.dp.toPx(), yPos),
                            strokeWidth = 3.dp.toPx()
                        )
                    }

                    // Torch Button
                    IconButton(
                        onClick = {
                            isTorchEnabled = !isTorchEnabled
                            cameraControl?.enableTorch(isTorchEnabled)
                        },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(ElevatedSlate.copy(alpha = 0.7f))
                    ) {
                        Icon(
                            imageVector = if (isTorchEnabled) FlashOnIcon else FlashOffIcon,
                            contentDescription = "Flashlight",
                            tint = if (isTorchEnabled) BrandPrimaryBlueLight else TextWhite,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ElevatedSlate)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "📷 Camera Permission Needed",
                            color = TextWhite,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Please enable camera access to scan barcodes directly.",
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        ChopdaPrimaryButton(
                            text = "Grant Camera Permission",
                            onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Point camera at any Box tag, SKU, or QR Code",
                    style = MaterialTheme.typography.labelSmall.copy(color = TextSubtle),
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                androidx.compose.material3.FilterChip(
                    selected = continuousScan,
                    onClick = { continuousScan = !continuousScan },
                    label = { Text(if (continuousScan) "Multi-Scan ON" else "Multi-Scan", fontSize = 11.sp) }
                )
            }
            Spacer(modifier = Modifier.height(10.dp))

            // Manual SKU Entry Fallback
            OutlinedTextField(
                value = manualBarcode,
                onValueChange = { manualBarcode = it },
                label = { Text("Or Type Barcode / SKU manually", color = TextMuted) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = ElevatedSlate,
                    unfocusedContainerColor = ElevatedSlate,
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite
                ),
                shape = RoundedCornerShape(10.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = {
                        if (manualBarcode.isNotBlank()) {
                            onBarcodeScanned(manualBarcode.trim())
                            onDismiss()
                        }
                    }
                )
            )
        }
    }
}

@Composable
private fun CameraPreview(
    onBarcodeDetected: (String) -> Unit,
    onCameraControlReady: (CameraControl) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
    val barcodeReader = remember {
        MultiFormatReader().apply {
            val hints = mapOf(
                com.google.zxing.DecodeHintType.POSSIBLE_FORMATS to listOf(
                    com.google.zxing.BarcodeFormat.QR_CODE,
                    com.google.zxing.BarcodeFormat.EAN_13,
                    com.google.zxing.BarcodeFormat.EAN_8,
                    com.google.zxing.BarcodeFormat.CODE_128,
                    com.google.zxing.BarcodeFormat.CODE_39,
                    com.google.zxing.BarcodeFormat.ITF,
                    com.google.zxing.BarcodeFormat.CODABAR,
                    com.google.zxing.BarcodeFormat.UPC_A,
                    com.google.zxing.BarcodeFormat.UPC_E
                ),
                com.google.zxing.DecodeHintType.TRY_HARDER to true
            )
            setHints(hints)
        }
    }
    val hasDetected = remember { java.util.concurrent.atomic.AtomicBoolean(false) }
    val cameraProviderRef = remember { java.util.concurrent.atomic.AtomicReference<ProcessCameraProvider?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { cameraProviderRef.getAndSet(null)?.unbindAll() }
            cameraExecutor.shutdown()
        }
    }

    AndroidView(
        factory = { ctx ->
            val previewView = PreviewView(ctx)
            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)

            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()
                cameraProviderRef.set(cameraProvider)
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }

                val imageAnalysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()

                imageAnalysis.setAnalyzer(cameraExecutor) { imageProxy ->
                    try {
                        if (!hasDetected.get()) {
                            val detected = decodeBarcode(imageProxy, barcodeReader)
                            if (!detected.isNullOrBlank() && hasDetected.compareAndSet(false, true)) {
                                previewView.post {
                                    onBarcodeDetected(detected)
                                }
                            }
                        }
                    } finally {
                        imageProxy.close()
                    }
                }

                val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                try {
                    cameraProvider.unbindAll()
                    val camera = cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        cameraSelector,
                        preview,
                        imageAnalysis
                    )
                    onCameraControlReady(camera.cameraControl)
                } catch (_: Exception) {}
            }, ContextCompat.getMainExecutor(ctx))

            previewView
        },
        modifier = Modifier.fillMaxSize()
    )
}

private fun extractNormalizedYPlane(imageProxy: ImageProxy): Triple<ByteArray, Int, Int> {
    val plane = imageProxy.planes[0]
    val buffer = plane.buffer
    val srcWidth = imageProxy.width
    val srcHeight = imageProxy.height
    val rowStride = plane.rowStride
    val pixelStride = plane.pixelStride

    // Copy Y-plane respecting rowStride & pixelStride so padded rows never skew QR/barcodes.
    val raw = ByteArray(srcWidth * srcHeight)
    val rowBytes = ByteArray(rowStride)
    buffer.rewind()
    for (row in 0 until srcHeight) {
        val remaining = buffer.remaining()
        val toRead = minOf(rowStride, remaining)
        if (toRead <= 0) break
        buffer.get(rowBytes, 0, toRead)
        val rowOffset = row * srcWidth
        if (pixelStride == 1) {
            System.arraycopy(rowBytes, 0, raw, rowOffset, minOf(srcWidth, toRead))
        } else {
            for (col in 0 until srcWidth) {
                val srcIdx = col * pixelStride
                if (srcIdx < toRead) {
                    raw[rowOffset + col] = rowBytes[srcIdx]
                }
            }
        }
    }

    // Rotate frame to match portrait display orientation so 1D barcodes scan cleanly.
    val rotation = imageProxy.imageInfo.rotationDegrees
    return when (rotation) {
        90 -> {
            val rotated = ByteArray(raw.size)
            for (y in 0 until srcHeight) {
                for (x in 0 until srcWidth) {
                    rotated[x * srcHeight + (srcHeight - y - 1)] = raw[y * srcWidth + x]
                }
            }
            Triple(rotated, srcHeight, srcWidth)
        }
        180 -> {
            val rotated = ByteArray(raw.size)
            for (i in raw.indices) {
                rotated[raw.size - 1 - i] = raw[i]
            }
            Triple(rotated, srcWidth, srcHeight)
        }
        270 -> {
            val rotated = ByteArray(raw.size)
            for (y in 0 until srcHeight) {
                for (x in 0 until srcWidth) {
                    rotated[(srcWidth - x - 1) * srcHeight + y] = raw[y * srcWidth + x]
                }
            }
            Triple(rotated, srcHeight, srcWidth)
        }
        else -> Triple(raw, srcWidth, srcHeight)
    }
}

private fun decodeBarcode(imageProxy: ImageProxy, reader: MultiFormatReader): String? {
    return try {
        val (bytes, width, height) = extractNormalizedYPlane(imageProxy)
        val source = PlanarYUVLuminanceSource(
            bytes, width, height, 0, 0, width, height, false
        )
        // Try HybridBinarizer first, then inverted luminance (for dark-mode / screen QR codes).
        try {
            reader.decodeWithState(BinaryBitmap(HybridBinarizer(source))).text
        } catch (_: Exception) {
            reader.reset()
            reader.decodeWithState(BinaryBitmap(HybridBinarizer(source.invert()))).text
        }
    } catch (_: Exception) {
        null
    } finally {
        reader.reset()
    }
}

private val FlashOffIcon: ImageVector by lazy {
    materialIcon(name = "Filled.FlashOff") {
        materialPath {
            moveTo(3.27f, 3.0f)
            lineTo(2.0f, 4.27f)
            lineToRelative(5.0f, 5.0f)
            verticalLineTo(13.0f)
            horizontalLineToRelative(3.0f)
            verticalLineToRelative(9.0f)
            lineToRelative(3.58f, -6.14f)
            lineTo(17.73f, 20.0f)
            lineTo(19.0f, 18.73f)
            lineTo(3.27f, 3.0f)
            close()
            moveTo(17.0f, 10.0f)
            horizontalLineToRelative(-4.0f)
            lineToRelative(4.0f, -8.0f)
            horizontalLineTo(7.0f)
            verticalLineToRelative(2.18f)
            lineToRelative(8.46f, 8.46f)
            lineTo(17.0f, 10.0f)
            close()
        }
    }
}

private val FlashOnIcon: ImageVector by lazy {
    materialIcon(name = "Filled.FlashOn") {
        materialPath {
            moveTo(7.0f, 2.0f)
            verticalLineToRelative(11.0f)
            horizontalLineToRelative(3.0f)
            verticalLineToRelative(9.0f)
            lineToRelative(7.0f, -12.0f)
            horizontalLineToRelative(-4.0f)
            lineToRelative(4.0f, -8.0f)
            close()
        }
    }
}

private val QrCodeScannerIcon: ImageVector by lazy {
    materialIcon(name = "Filled.QrCodeScanner") {
        materialPath {
            moveTo(9.5f, 6.5f)
            verticalLineToRelative(3.0f)
            horizontalLineToRelative(-3.0f)
            verticalLineToRelative(-3.0f)
            horizontalLineTo(9.5f)
            moveTo(11.0f, 5.0f)
            horizontalLineTo(5.0f)
            verticalLineToRelative(6.0f)
            horizontalLineToRelative(6.0f)
            verticalLineTo(5.0f)
            lineTo(11.0f, 5.0f)
            close()
            moveTo(9.5f, 14.5f)
            verticalLineToRelative(3.0f)
            horizontalLineToRelative(-3.0f)
            verticalLineToRelative(-3.0f)
            horizontalLineTo(9.5f)
            moveTo(11.0f, 13.0f)
            horizontalLineTo(5.0f)
            verticalLineToRelative(6.0f)
            horizontalLineToRelative(6.0f)
            verticalLineTo(13.0f)
            lineTo(11.0f, 13.0f)
            close()
            moveTo(17.5f, 6.5f)
            verticalLineToRelative(3.0f)
            horizontalLineToRelative(-3.0f)
            verticalLineToRelative(-3.0f)
            horizontalLineTo(17.5f)
            moveTo(19.0f, 5.0f)
            horizontalLineToRelative(-6.0f)
            verticalLineToRelative(6.0f)
            horizontalLineToRelative(6.0f)
            verticalLineTo(5.0f)
            lineTo(19.0f, 5.0f)
            close()
            moveTo(13.0f, 13.0f)
            horizontalLineToRelative(1.5f)
            verticalLineToRelative(1.5f)
            horizontalLineTo(13.0f)
            verticalLineTo(13.0f)
            close()
            moveTo(14.5f, 14.5f)
            horizontalLineTo(16.0f)
            verticalLineTo(16.0f)
            horizontalLineToRelative(-1.5f)
            verticalLineTo(14.5f)
            close()
            moveTo(16.0f, 13.0f)
            horizontalLineToRelative(1.5f)
            verticalLineToRelative(1.5f)
            horizontalLineTo(16.0f)
            verticalLineTo(13.0f)
            close()
            moveTo(13.0f, 16.0f)
            horizontalLineToRelative(1.5f)
            verticalLineToRelative(1.5f)
            horizontalLineTo(13.0f)
            verticalLineTo(16.0f)
            close()
            moveTo(14.5f, 17.5f)
            horizontalLineTo(16.0f)
            verticalLineTo(19.0f)
            horizontalLineToRelative(-1.5f)
            verticalLineTo(17.5f)
            close()
            moveTo(16.0f, 16.0f)
            horizontalLineToRelative(1.5f)
            verticalLineToRelative(1.5f)
            horizontalLineTo(16.0f)
            verticalLineTo(16.0f)
            close()
            moveTo(17.5f, 14.5f)
            horizontalLineTo(19.0f)
            verticalLineTo(16.0f)
            horizontalLineToRelative(-1.5f)
            verticalLineTo(14.5f)
            close()
            moveTo(17.5f, 17.5f)
            horizontalLineTo(19.0f)
            verticalLineTo(19.0f)
            horizontalLineToRelative(-1.5f)
            verticalLineTo(17.5f)
            close()
            moveTo(22.0f, 7.0f)
            horizontalLineToRelative(-2.0f)
            verticalLineTo(4.0f)
            horizontalLineToRelative(-3.0f)
            verticalLineTo(2.0f)
            horizontalLineToRelative(5.0f)
            verticalLineTo(7.0f)
            close()
            moveTo(22.0f, 22.0f)
            verticalLineToRelative(-5.0f)
            horizontalLineToRelative(-2.0f)
            verticalLineToRelative(3.0f)
            horizontalLineToRelative(-3.0f)
            verticalLineToRelative(2.0f)
            horizontalLineTo(22.0f)
            close()
            moveTo(2.0f, 22.0f)
            horizontalLineToRelative(5.0f)
            verticalLineToRelative(-2.0f)
            horizontalLineTo(4.0f)
            verticalLineToRelative(-3.0f)
            horizontalLineTo(2.0f)
            verticalLineTo(22.0f)
            close()
            moveTo(2.0f, 2.0f)
            verticalLineToRelative(5.0f)
            horizontalLineToRelative(2.0f)
            verticalLineTo(4.0f)
            horizontalLineToRelative(3.0f)
            verticalLineTo(2.0f)
            horizontalLineTo(2.0f)
            close()
        }
    }
}
