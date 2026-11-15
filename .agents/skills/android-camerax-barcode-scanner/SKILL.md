---
name: android-camerax-barcode-scanner
description: Optimizes CameraX and Google ML Kit Barcode/QR scanning for high-throughput Android POS checkouts, inventory stock audits, and UPI payments, with zero UI thread jank, frame debouncing, and lifecycle-safe executor management.
---

# Android CameraX & Barcode/QR Scanner Playbook

This skill establishes the production standard for camera-driven retail checkout, product barcode search, and UPI QR code parsing using Jetpack CameraX and Google ML Kit Barcode Scanning.

---

## 1. The Core Philosophy ("Conveyor Belt Scanner" Analogy)
At an airport sorting facility, bags fly past at 30 miles per hour:
- If the laser scanner stops the entire conveyor belt every time it reads a barcode, everything grinds to a halt.
- A high-speed sorting scanner processes the video feed on a dedicated background motor, emits an immediate confirmation beep, and keeps the conveyor belt moving effortlessly.

In an Android POS app, camera frame analysis **MUST NEVER** block the UI thread or cause Jetpack Compose frames to drop.

---

## 2. Architecture & Pipeline

```text
[CameraX PreviewView] ──> [ImageAnalysis (STRATEGY_KEEP_ONLY_LATEST)]
                                  │
                                  ▼ (Runs on Background Executor)
                       [Google ML Kit BarcodeScanner]
                                  │
                                  ▼ (On Barcode Detected)
                       [Debounce & Haptic Feedback]
                                  │
                                  ▼ (Switch to Main Thread)
                       [OnBarcodeScanned(barcodeValue)]
```

---

## 3. Mandatory Invariants

### Invariant 1: Dedicated Background Executor
Never run frame analysis on `Dispatchers.Main` or the calling thread:
```kotlin
val cameraExecutor = Executors.newSingleThreadExecutor()
imageAnalysis.setAnalyzer(cameraExecutor) { imageProxy ->
    processImageProxy(imageProxy)
}
```
Always shut down the executor when the Composable leaves the composition:
```kotlin
DisposableEffect(Unit) {
    onDispose {
        cameraExecutor.shutdown()
    }
}
```

### Invariant 2: Always Close `ImageProxy` in `finally`
ML Kit processes frames asynchronously. If you fail to call `imageProxy.close()`, CameraX runs out of internal frame buffers and the camera freezes permanently!
```kotlin
@androidx.annotation.OptIn(androidx.camera.core.ExperimentalGetImage::class)
private fun processImageProxy(
    imageProxy: ImageProxy,
    barcodeScanner: BarcodeScanner,
    onBarcodeDetected: (String) -> Unit
) {
    val mediaImage = imageProxy.image
    if (mediaImage != null) {
        val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
        barcodeScanner.process(image)
            .addOnSuccessListener { barcodes ->
                barcodes.firstOrNull()?.rawValue?.let { value ->
                    onBarcodeDetected(value)
                }
            }
            .addOnCompleteListener {
                // MANDATORY: Always close imageProxy so next frame can be processed
                imageProxy.close()
            }
    } else {
        imageProxy.close()
    }
}
```

### Invariant 3: Frame Debounce & Audio/Haptic Confirmation
A cashier pointing the camera at a barcode will receive 30 identical detections per second.
- Implement a minimum 1.5-second debounce window before scanning the identical barcode string again.
- Fire an immediate tactile `HapticFeedbackType.LongPress` or tone generator on valid detection so the cashier knows the item was added without checking the screen.

### Invariant 4: Supported Barcode Formats
Configure the scanner for retail and payment formats:
```kotlin
val options = BarcodeScannerOptions.Builder()
    .setBarcodeFormats(
        Barcode.FORMAT_EAN_13,
        Barcode.FORMAT_EAN_8,
        Barcode.FORMAT_UPC_A,
        Barcode.FORMAT_UPC_E,
        Barcode.FORMAT_CODE_128,
        Barcode.FORMAT_QR_CODE
    )
    .build()
```
