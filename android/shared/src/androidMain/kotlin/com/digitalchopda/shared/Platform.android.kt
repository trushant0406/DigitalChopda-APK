package com.digitalchopda.shared

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.ContactsContract
import android.util.Base64
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import java.io.ByteArrayOutputStream
import java.util.Calendar
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.digitalchopda.shared.data.local.database.ChopdaDatabase
import com.digitalchopda.shared.domain.model.Company
import com.digitalchopda.shared.domain.model.Invoice
import com.digitalchopda.shared.network.ApiOrderDto
import java.io.File
import java.net.URLDecoder
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

actual fun getPlatformName(): String = "Android"

actual fun getDevicePlatformKey(): String = "android"

actual fun currentEpochMillis(): Long = System.currentTimeMillis()

actual fun generateUuid(): String = UUID.randomUUID().toString()

actual fun platformUrlEncode(value: String): String =
    try {
        URLEncoder.encode(value, "UTF-8").replace("+", "%20")
    } catch (_: Exception) {
        value
    }

actual fun platformUrlDecode(value: String): String =
    try {
        URLDecoder.decode(value, "UTF-8")
    } catch (_: Exception) {
        value
    }

actual fun platformFormatDecimal(value: Double, decimals: Int): String =
    String.format(Locale.US, "%.${decimals.coerceIn(0, 6)}f", value)

private val IST_TIME_ZONE: TimeZone = TimeZone.getTimeZone("Asia/Kolkata")

actual fun platformFormatDate(timestampMs: Long, pattern: String, utc: Boolean): String {
    val sdf = SimpleDateFormat(pattern, Locale("en", "IN")).apply {
        timeZone = if (utc) TimeZone.getTimeZone("UTC") else IST_TIME_ZONE
    }
    return sdf.format(Date(timestampMs))
}

actual fun platformParseIsoMillis(dateStr: String?): Long {
    if (dateStr.isNullOrBlank()) return System.currentTimeMillis()
    val trimmed = dateStr.trim()
    try {
        return java.time.OffsetDateTime.parse(trimmed).toInstant().toEpochMilli()
    } catch (_: Exception) {}
    try {
        return java.time.Instant.parse(trimmed).toEpochMilli()
    } catch (_: Exception) {}
    if (trimmed.length == 10 && trimmed[4] == '-' && trimmed[7] == '-') {
        try {
            SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                timeZone = IST_TIME_ZONE
            }.parse(trimmed)?.time?.let { return it }
        } catch (_: Exception) {}
    }
    if (trimmed.length >= 19 && trimmed[10] == ' ') {
        try {
            SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).apply {
                timeZone = IST_TIME_ZONE
            }.parse(trimmed.substring(0, 19))?.time?.let { return it }
        } catch (_: Exception) {}
    }
    return try {
        val clean = if (trimmed.length >= 19) trimmed.substring(0, 19) else trimmed
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.parse(clean)?.time ?: System.currentTimeMillis()
    } catch (_: Exception) {
        System.currentTimeMillis()
    }
}

actual fun platformLog(level: String, tag: String, message: String) {
    try {
        when (level.lowercase()) {
            "error", "fatal" -> Log.e(tag, message)
            "warn", "warning" -> Log.w(tag, message)
            "debug" -> Log.d(tag, message)
            else -> Log.i(tag, message)
        }
    } catch (_: Throwable) {
        println("[$level][$tag] $message")
    }
}

actual fun platformMonthWindow(monthsAgo: Int): Pair<Long, Long> {
    val cal = Calendar.getInstance(IST_TIME_ZONE).apply {
        add(Calendar.MONTH, -monthsAgo)
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val start = cal.timeInMillis
    val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    cal.set(Calendar.DAY_OF_MONTH, maxDay)
    cal.set(Calendar.HOUR_OF_DAY, 23)
    cal.set(Calendar.MINUTE, 59)
    cal.set(Calendar.SECOND, 59)
    cal.set(Calendar.MILLISECOND, 999)
    return start to cal.timeInMillis
}

actual fun platformDayWindow(daysAgo: Int): Pair<Long, Long> {
    val cal = Calendar.getInstance(IST_TIME_ZONE).apply {
        add(Calendar.DAY_OF_YEAR, -daysAgo)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val start = cal.timeInMillis
    return start to (start + 86_400_000L - 1L)
}

actual fun platformCurrentHourOfDay(): Int =
    Calendar.getInstance(IST_TIME_ZONE).get(Calendar.HOUR_OF_DAY)

actual fun platformFyStartMillis(): Long {
    val cal = Calendar.getInstance(IST_TIME_ZONE)
    val month = cal.get(Calendar.MONTH)
    val fyYear = if (month < Calendar.APRIL) cal.get(Calendar.YEAR) - 1 else cal.get(Calendar.YEAR)
    cal.set(fyYear, Calendar.APRIL, 1, 0, 0, 0)
    cal.set(Calendar.MILLISECOND, 0)
    return cal.timeInMillis
}

actual fun platformQuarterFyBadge(): String {
    val cal = Calendar.getInstance(IST_TIME_ZONE)
    val m = cal.get(Calendar.MONTH)
    val yr = cal.get(Calendar.YEAR) % 100
    val q = when (m) {
        in 3..5 -> "Q1"
        in 6..8 -> "Q2"
        in 9..11 -> "Q3"
        else -> "Q4"
    }
    val fyStart = if (m >= 3) yr else yr - 1
    val fyStr = "${fyStart.toString().padStart(2, '0')}-${(fyStart + 1).toString().padStart(2, '0')}"
    val monthName = SimpleDateFormat("MMM yyyy", Locale.ENGLISH).format(cal.time)
    return "$q FY $fyStr | $monthName"
}

actual fun getScreenWidthDp(): Int {
    val metrics = Resources.getSystem().displayMetrics
    return if (metrics.density > 0f) (metrics.widthPixels / metrics.density).toInt() else 390
}

actual fun appVersionName(): String {
    val ctx = AndroidContextHolder.applicationContext ?: return "2.0.0"
    return try {
        @Suppress("DEPRECATION")
        ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName ?: "2.0.0"
    } catch (_: Exception) {
        "2.0.0"
    }
}

actual fun appVersionCode(): Int {
    val ctx = AndroidContextHolder.applicationContext ?: return 1
    return try {
        @Suppress("DEPRECATION")
        val info = ctx.packageManager.getPackageInfo(ctx.packageName, 0)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
            info.longVersionCode.toInt()
        } else {
            @Suppress("DEPRECATION")
            info.versionCode
        }
    } catch (_: Exception) {
        1
    }
}

actual fun isDebugBuild(): Boolean {
    val ctx = AndroidContextHolder.applicationContext ?: return false
    return (ctx.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0
}

@android.annotation.SuppressLint("HardwareIds")
actual fun deviceUniqueId(): String {
    val ctx = AndroidContextHolder.applicationContext
    if (ctx != null) {
        val androidId = android.provider.Settings.Secure.getString(
            ctx.contentResolver,
            android.provider.Settings.Secure.ANDROID_ID
        )
        if (!androidId.isNullOrBlank()) return androidId
    }
    return UUID.randomUUID().toString()
}

actual fun firstGraphemeUppercase(text: String): String {
    val trimmed = text.trim()
    if (trimmed.isEmpty()) return "?"
    val boundary = java.text.BreakIterator.getCharacterInstance()
    boundary.setText(trimmed)
    val end = boundary.next()
    val first = if (end != java.text.BreakIterator.DONE && end > 0) trimmed.substring(0, end) else trimmed.take(1)
    return first.uppercase()
}

object AndroidContextHolder {
    @Volatile
    var applicationContext: Context? = null
}

actual fun createChopdaDatabaseBuilder(): RoomDatabase.Builder<ChopdaDatabase> {
    val ctx = AndroidContextHolder.applicationContext
        ?: error("AndroidContextHolder.applicationContext must be initialized before creating ChopdaDatabase")
    val dbFile = ctx.getDatabasePath("digital_chopda_v1.db")
    return Room.databaseBuilder<ChopdaDatabase>(
        context = ctx,
        name = dbFile.absolutePath
    ).setDriver(BundledSQLiteDriver())
}

object AndroidUiHooks {
    var pdfViewerContent: (@Composable (filePath: String, modifier: Modifier) -> Unit)? = null
    var barcodeScannerContent: (@Composable (onBarcodeScanned: (String) -> Unit, onDismiss: () -> Unit) -> Unit)? = null
}

@Composable
actual fun PlatformPdfDocumentView(
    filePath: String,
    modifier: Modifier
) {
    val custom = AndroidUiHooks.pdfViewerContent
    if (custom != null) {
        custom(filePath, modifier)
        return
    }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    var totalPages by remember(filePath) { mutableIntStateOf(0) }
    var activeRenderer by remember(filePath) { mutableStateOf<android.graphics.pdf.PdfRenderer?>(null) }
    val rendererMutex = remember(filePath) { kotlinx.coroutines.sync.Mutex() }
    val maxCachedPages = 5
    val pageCache = remember(filePath) { mutableStateMapOf<Int, Bitmap>() }
    val pageLruOrder = remember(filePath) { mutableListOf<Int>() }
    val pageAspectRatios = remember(filePath) { mutableStateMapOf<Int, Float>() }
    var isLoading by remember(filePath) { mutableStateOf(true) }
    var renderError by remember(filePath) { mutableStateOf<String?>(null) }
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    val currentVisiblePage by remember {
        derivedStateOf {
            if (totalPages == 0) 1 else (listState.firstVisibleItemIndex + 1).coerceAtMost(totalPages)
        }
    }

    DisposableEffect(filePath) {
        var pfd: android.os.ParcelFileDescriptor? = null
        var renderer: android.graphics.pdf.PdfRenderer? = null
        isLoading = true
        renderError = null
        val job = scope.launch(Dispatchers.IO) {
            try {
                val activeFile = File(filePath)
                if (!activeFile.exists() || activeFile.length() == 0L) {
                    withContext(Dispatchers.Main) {
                        renderError = "Document file not found or empty."
                        isLoading = false
                    }
                    return@launch
                }
                pfd = android.os.ParcelFileDescriptor.open(activeFile, android.os.ParcelFileDescriptor.MODE_READ_ONLY)
                val pdfRenderer = android.graphics.pdf.PdfRenderer(pfd!!)
                renderer = pdfRenderer
                val count = pdfRenderer.pageCount
                val ratios = mutableMapOf<Int, Float>()
                for (i in 0 until count.coerceAtMost(10)) {
                    val p = pdfRenderer.openPage(i)
                    ratios[i] = (p.width.toFloat() / p.height.toFloat().coerceAtLeast(1f)).coerceIn(0.4f, 2.5f)
                    p.close()
                }
                withContext(Dispatchers.Main) {
                    pageAspectRatios.putAll(ratios)
                    totalPages = count
                    activeRenderer = pdfRenderer
                    isLoading = false
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    renderError = "Failed to render PDF: ${e.localizedMessage ?: "Error"}"
                    isLoading = false
                }
            }
        }
        onDispose {
            job.cancel()
            activeRenderer = null
            try {
                renderer?.close()
                pfd?.close()
            } catch (_: Exception) {}
            pageCache.values.forEach { if (!it.isRecycled) it.recycle() }
            pageCache.clear()
            pageLruOrder.clear()
        }
    }

    Box(modifier = modifier.background(Color(0xFFF1F5F9))) {
        when {
            renderError != null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(renderError ?: "Error", color = Color(0xFFB91C1C), fontSize = 13.sp)
            }
            isLoading && totalPages == 0 -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF1D4ED8))
            }
            totalPages == 0 -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Document has no pages.", color = Color(0xFF475569), fontSize = 13.sp)
            }
            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                scale = (scale * zoom).coerceIn(1f, 3.5f)
                                offset = if (scale == 1f) Offset.Zero else Offset(offset.x + pan.x, offset.y + pan.y)
                            }
                        }
                ) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                translationX = offset.x
                                translationY = offset.y
                            },
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 48.dp, bottom = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(count = totalPages, key = { index -> "pdf_page_$index" }) { index ->
                            val cachedBitmap = pageCache[index]
                            val ratio = pageAspectRatios[index] ?: 0.707f
                            LaunchedEffect(index, activeRenderer) {
                                val r = activeRenderer ?: return@LaunchedEffect
                                if (pageCache[index] != null) return@LaunchedEffect
                                val rendered = withContext(Dispatchers.IO) {
                                    rendererMutex.lock()
                                    try {
                                        if (activeRenderer !== r) return@withContext null
                                        val page = r.openPage(index)
                                        val pageRatio = (page.width.toFloat() / page.height.toFloat().coerceAtLeast(1f)).coerceIn(0.4f, 2.5f)
                                        val targetW = (page.width * 2.0f).toInt().coerceIn(1, 1600)
                                        val targetH = (targetW / pageRatio).toInt().coerceAtLeast(1)
                                        val bmp = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
                                        android.graphics.Canvas(bmp).drawColor(android.graphics.Color.WHITE)
                                        page.render(bmp, null, null, android.graphics.pdf.PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                                        page.close()
                                        bmp to pageRatio
                                    } catch (_: Exception) {
                                        null
                                    } finally {
                                        rendererMutex.unlock()
                                    }
                                }
                                if (rendered != null) {
                                    val (bmp, pageRatio) = rendered
                                    pageAspectRatios[index] = pageRatio
                                    pageCache[index] = bmp
                                    pageLruOrder.remove(index)
                                    pageLruOrder.add(index)
                                    while (pageLruOrder.size > maxCachedPages) {
                                        val evictIdx = pageLruOrder.removeAt(0)
                                        val evicted = pageCache.remove(evictIdx)
                                        if (evicted != null && evicted !== bmp && !evicted.isRecycled) {
                                            evicted.recycle()
                                        }
                                    }
                                }
                            }
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(ratio)
                                    .shadow(6.dp, RoundedCornerShape(8.dp)),
                                shape = RoundedCornerShape(8.dp),
                                color = Color.White
                            ) {
                                if (cachedBitmap != null && !cachedBitmap.isRecycled) {
                                    Image(
                                        bitmap = cachedBitmap.asImageBitmap(),
                                        contentDescription = "Page ${index + 1}",
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        CircularProgressIndicator(color = Color(0xFF1D4ED8))
                                    }
                                }
                            }
                        }
                    }
                    if (totalPages > 0) {
                        Surface(
                            modifier = Modifier.align(Alignment.TopEnd).padding(horizontal = 16.dp, vertical = 8.dp),
                            shape = RoundedCornerShape(20.dp),
                            color = Color(0xE60F172A)
                        ) {
                            Text(
                                text = "Page $currentVisiblePage / $totalPages",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
actual fun PlatformBarcodeScannerSheet(
    onBarcodeScanned: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val custom = AndroidUiHooks.barcodeScannerContent
    if (custom != null) {
        custom(onBarcodeScanned, onDismiss)
        return
    }
    var manualBarcode by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Scan or Enter Barcode / SKU") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Enter barcode digits manually or connect optical scanner.")
                OutlinedTextField(
                    value = manualBarcode,
                    onValueChange = { manualBarcode = it },
                    label = { Text("Barcode / SKU") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            OutlinedButton(
                onClick = {
                    val code = manualBarcode.trim()
                    if (code.isNotEmpty()) onBarcodeScanned(code)
                }
            ) {
                Text("Use Code")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
actual fun PlatformBackHandler(
    enabled: Boolean,
    onBack: () -> Unit
) {
    BackHandler(enabled = enabled, onBack = onBack)
}

@Composable
actual fun PlatformQrCodeImage(
    content: String,
    sizeDp: Int,
    modifier: Modifier
) {
    val bitmap = remember(content, sizeDp) {
        if (content.isBlank()) null
        else runCatching {
            val px = (sizeDp * 2).coerceIn(180, 640)
            val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, px, px)
            val bmp = Bitmap.createBitmap(px, px, Bitmap.Config.RGB_565)
            val pixels = IntArray(px * px)
            for (y in 0 until px) {
                val rowOffset = y * px
                for (x in 0 until px) {
                    pixels[rowOffset + x] = if (matrix[x, y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE
                }
            }
            bmp.setPixels(pixels, 0, px, 0, 0, px, px)
            bmp
        }.getOrNull()
    }
    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = "UPI QR Code",
            modifier = modifier.size(sizeDp.dp),
            contentScale = ContentScale.Fit
        )
    } else {
        Box(modifier = modifier.size(sizeDp.dp).background(Color(0xFFF1F5F9)))
    }
}

@Composable
actual fun PlatformBase64ImagePreview(
    dataUrl: String,
    modifier: Modifier
) {
    val bitmap = remember(dataUrl) {
        runCatching {
            val clean = dataUrl.trim()
            if (clean.isBlank()) return@runCatching null
            val b64 = if (clean.contains(",")) clean.substringAfter(",") else clean
            val bytes = Base64.decode(b64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        }.getOrNull()
    }
    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = "Image Preview",
            modifier = modifier,
            contentScale = ContentScale.Fit
        )
    }
}

@Composable
actual fun rememberPlatformImageDataUrlPicker(
    onImagePicked: (String) -> Unit
): () -> Unit {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                val decoded = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
                if (decoded != null) {
                    val maxW = 420
                    val scaled = if (decoded.width > maxW) {
                        val ratio = maxW.toFloat() / decoded.width.toFloat()
                        Bitmap.createScaledBitmap(decoded, maxW, (decoded.height * ratio).toInt().coerceAtLeast(1), true)
                    } else decoded
                    val baos = ByteArrayOutputStream()
                    scaled.compress(Bitmap.CompressFormat.PNG, 92, baos)
                    val b64 = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
                    onImagePicked("data:image/png;base64,$b64")
                }
            }
        }
    }
    return { launcher.launch("image/*") }
}

@Composable
actual fun rememberPlatformContactPicker(
    onContactPicked: (name: String, phone: String) -> Unit
): () -> Unit {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val uri: Uri? = result.data?.data
        if (result.resultCode == android.app.Activity.RESULT_OK && uri != null) {
            runCatching {
                val projection = arrayOf(
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                    ContactsContract.CommonDataKinds.Phone.NUMBER
                )
                context.contentResolver.query(uri, projection, null, null, null)?.use { c ->
                    if (c.moveToFirst()) {
                        val nameIdx = c.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                        val numIdx = c.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                        val name = if (nameIdx >= 0) c.getString(nameIdx).orEmpty() else ""
                        val phone = if (numIdx >= 0) c.getString(numIdx).orEmpty() else ""
                        if (name.isNotBlank() || phone.isNotBlank()) {
                            onContactPicked(name, phone)
                        }
                    }
                }
            }
        }
    }
    return {
        runCatching {
            val pickIntent = Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI).apply {
                type = ContactsContract.CommonDataKinds.Phone.CONTENT_TYPE
            }
            launcher.launch(pickIntent)
        }.onFailure {
            Toast.makeText(context, "No contacts picker available on this device", Toast.LENGTH_SHORT).show()
        }
    }
}

class AndroidBasicShareLauncher(private val context: Context) : ShareLauncher {
    override fun shareText(text: String, title: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(Intent.createChooser(intent, title).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        })
    }

    override fun shareFile(
        filePath: String,
        mimeType: String,
        title: String,
        caption: String,
        recipientPhone: String,
        preferWhatsApp: Boolean
    ) {
        val file = File(filePath)
        if (!file.exists()) return
        val contentUri = try {
            androidx.core.content.FileProvider.getUriForFile(
                context,
                "${context.packageName}.provider",
                file
            )
        } catch (e: Exception) {
            platformLog("e", "ShareLauncher", "FileProvider failed for $filePath: ${e.message}")
            android.widget.Toast.makeText(context, "Unable to share this file securely.", android.widget.Toast.LENGTH_SHORT).show()
            return
        }
        val cleanDigits = recipientPhone.filter { it.isDigit() }.trimStart('0')
        val formatted = when {
            cleanDigits == "9999999999" -> ""
            cleanDigits.length == 10 -> "91$cleanDigits"
            cleanDigits.length > 10 -> cleanDigits
            else -> ""
        }
        val jid = if (formatted.isNotBlank()) "$formatted@s.whatsapp.net" else ""
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, contentUri)
            clipData = ClipData.newUri(context.contentResolver, title, contentUri)
            if (caption.isNotBlank()) putExtra(Intent.EXTRA_TEXT, caption)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
            if (jid.isNotBlank()) {
                putExtra("jid", jid)
            }
        }
        fun buildChooserIntent(): Intent = Intent.createChooser(intent, title).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
            if (jid.isNotBlank()) {
                val waExtras = android.os.Bundle().apply {
                    putString("jid", jid)
                    putParcelable(Intent.EXTRA_STREAM, contentUri)
                    if (caption.isNotBlank()) putString(Intent.EXTRA_TEXT, caption)
                }
                val replacementMap = android.os.Bundle().apply {
                    putBundle("com.whatsapp", waExtras)
                    putBundle("com.whatsapp.w4b", waExtras)
                }
                putExtra(Intent.EXTRA_REPLACEMENT_EXTRAS, replacementMap)
            }
        }
        try {
            if (preferWhatsApp) {
                intent.setPackage("com.whatsapp")
                context.startActivity(intent)
            } else {
                context.startActivity(buildChooserIntent())
            }
        } catch (_: Exception) {
            try {
                if (preferWhatsApp) {
                    intent.setPackage("com.whatsapp.w4b")
                    context.startActivity(intent)
                } else {
                    throw IllegalStateException()
                }
            } catch (_: Exception) {
                intent.setPackage(null)
                try {
                    context.startActivity(buildChooserIntent())
                } catch (_: Exception) {
                }
            }
        }
    }

    override fun openWhatsApp(phoneNumber: String, message: String): Boolean {
        val cleanDigits = phoneNumber.filter { it.isDigit() }.trimStart('0')
        val formatted = when {
            cleanDigits == "9999999999" -> ""
            cleanDigits.length == 10 -> "91$cleanDigits"
            cleanDigits.length > 10 -> cleanDigits
            else -> ""
        }
        val encoded = platformUrlEncode(message)
        val uri = Uri.parse(
            if (formatted.isNotBlank()) "https://api.whatsapp.com/send?phone=$formatted&text=$encoded"
            else "https://api.whatsapp.com/send?text=$encoded"
        )
        val packages = listOf("com.whatsapp", "com.whatsapp.w4b", null)
        for (pkg in packages) {
            try {
                val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    if (pkg != null) setPackage(pkg)
                }
                context.startActivity(intent)
                return true
            } catch (_: Exception) {
            }
        }
        copyToClipboard("DigitalChopda Reminder", message)
        Toast.makeText(context, "WhatsApp not installed. Copied to clipboard!", Toast.LENGTH_LONG).show()
        return false
    }

    override fun openDialer(phoneNumber: String): Boolean {
        val uri = Uri.parse("tel:${phoneNumber.trim()}")
        return try {
            context.startActivity(Intent(Intent.ACTION_DIAL, uri).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            })
            true
        } catch (_: Exception) {
            false
        }
    }

    override fun copyToClipboard(label: String, text: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        cm.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    override fun openUrl(url: String): Boolean {
        return try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            })
            true
        } catch (_: Exception) {
            false
        }
    }
}

@Composable
actual fun rememberBluetoothPermissionRequester(
    onResult: (Boolean) -> Unit
): () -> Unit {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = onResult
    )
    return remember(launcher) {
        {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                launcher.launch(android.Manifest.permission.BLUETOOTH_CONNECT)
            } else {
                onResult(true)
            }
        }
    }
}

@Composable
actual fun rememberAudioPermissionRequester(
    onResult: (Boolean) -> Unit
): () -> Unit {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = onResult
    )
    return remember(context, launcher) {
        {
            val granted = androidx.core.content.ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.RECORD_AUDIO
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            if (granted) {
                onResult(true)
            } else {
                launcher.launch(android.Manifest.permission.RECORD_AUDIO)
            }
        }
    }
}

private fun compressBitmapForScan(
    decoded: Bitmap,
    maxDim: Int = 1600,
    jpegQuality: Int = 82
): Pair<ByteArray, String> {
    val w = decoded.width.coerceAtLeast(1)
    val h = decoded.height.coerceAtLeast(1)
    val largest = maxOf(w, h)
    val scaled = if (largest > maxDim) {
        val ratio = maxDim.toFloat() / largest.toFloat()
        Bitmap.createScaledBitmap(
            decoded,
            (w * ratio).toInt().coerceAtLeast(1),
            (h * ratio).toInt().coerceAtLeast(1),
            true
        )
    } else {
        decoded
    }
    val out = ByteArrayOutputStream()
    scaled.compress(Bitmap.CompressFormat.JPEG, jpegQuality, out)
    val fullBytes = out.toByteArray()

    // Compact thumbnail preview for Compose Image strip
    val thumbMax = 320
    val thumbScale = if (maxOf(scaled.width, scaled.height) > thumbMax) {
        val r = thumbMax.toFloat() / maxOf(scaled.width, scaled.height).toFloat()
        Bitmap.createScaledBitmap(
            scaled,
            (scaled.width * r).toInt().coerceAtLeast(1),
            (scaled.height * r).toInt().coerceAtLeast(1),
            true
        )
    } else scaled
    val thumbOut = ByteArrayOutputStream()
    thumbScale.compress(Bitmap.CompressFormat.JPEG, 70, thumbOut)
    val preview = "data:image/jpeg;base64," + Base64.encodeToString(thumbOut.toByteArray(), Base64.NO_WRAP)
    return fullBytes to preview
}

private fun decodeScaledBitmapWithExif(
    filePath: String,
    maxDim: Int = 1600
): Bitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(filePath, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    var sample = 1
    while (maxOf(bounds.outWidth / sample, bounds.outHeight / sample) > maxDim * 2) {
        sample *= 2
    }
    val opts = BitmapFactory.Options().apply { inSampleSize = sample }
    val raw = BitmapFactory.decodeFile(filePath, opts) ?: return null
    val rotationDeg = runCatching {
        val exif = android.media.ExifInterface(filePath)
        when (exif.getAttributeInt(android.media.ExifInterface.TAG_ORIENTATION, android.media.ExifInterface.ORIENTATION_NORMAL)) {
            android.media.ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            android.media.ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            android.media.ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
    }.getOrDefault(0f)
    if (rotationDeg == 0f) return raw
    val matrix = android.graphics.Matrix().apply { postRotate(rotationDeg) }
    val rotated = Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true)
    if (rotated !== raw) raw.recycle()
    return rotated
}

@Composable
actual fun rememberPlatformScanCameraPicker(
    onFilePicked: (ScanPickedFile) -> Unit,
    onError: (String) -> Unit
): () -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pendingFilePath by rememberSaveable { mutableStateOf<String?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val path = pendingFilePath
        pendingFilePath = null
        if (!success || path.isNullOrBlank()) return@rememberLauncherForActivityResult
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val file = File(path)
                    if (!file.exists() || file.length() == 0L) error("Captured photo was empty.")
                    val decoded = decodeScaledBitmapWithExif(file.absolutePath, maxDim = 1600)
                        ?: error("Could not read captured photo.")
                    val (bytes, preview) = compressBitmapForScan(decoded)
                    runCatching { file.delete() }
                    ScanPickedFile(
                        bytes = bytes,
                        mimeType = "image/jpeg",
                        fileName = "scan_${System.currentTimeMillis()}.jpg",
                        previewDataUrl = preview
                    )
                }
            }
            result.onSuccess(onFilePicked).onFailure { onError(it.message ?: "Failed to read captured photo.") }
        }
    }

    fun launchCapture() {
        runCatching {
            val dir = File(context.cacheDir, "scan_slips").apply { mkdirs() }
            val file = File(dir, "capture_${System.currentTimeMillis()}.jpg")
            pendingFilePath = file.absolutePath
            val uri = androidx.core.content.FileProvider.getUriForFile(
                context,
                "${context.packageName}.provider",
                file
            )
            cameraLauncher.launch(uri)
        }.onFailure {
            onError(it.message ?: "Camera unavailable on this device.")
        }
    }

    val permLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) launchCapture() else onError("Camera permission is required to scan bills.")
    }

    return remember(context, cameraLauncher, permLauncher) {
        {
            val granted = androidx.core.content.ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.CAMERA
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            if (granted) launchCapture() else permLauncher.launch(android.Manifest.permission.CAMERA)
        }
    }
}

@Composable
actual fun rememberPlatformScanFilePicker(
    allowPdf: Boolean,
    onFilePicked: (ScanPickedFile) -> Unit,
    onError: (String) -> Unit
): () -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val mime = context.contentResolver.getType(uri)?.lowercase() ?: "image/jpeg"
                    if (mime.startsWith("application/pdf")) {
                        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                            ?: error("Could not read PDF.")
                        if (bytes.size > 8 * 1024 * 1024) error("PDF exceeds 8 MB limit.")
                        ScanPickedFile(
                            bytes = bytes,
                            mimeType = "application/pdf",
                            fileName = "scan_${System.currentTimeMillis()}.pdf",
                            previewDataUrl = null
                        )
                    } else {
                        val decoded = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
                            ?: error("Unsupported image file.")
                        val (bytes, preview) = compressBitmapForScan(decoded)
                        ScanPickedFile(
                            bytes = bytes,
                            mimeType = "image/jpeg",
                            fileName = "scan_${System.currentTimeMillis()}.jpg",
                            previewDataUrl = preview
                        )
                    }
                }
            }
            result.onSuccess(onFilePicked).onFailure { onError(it.message ?: "Failed to read selected file.") }
        }
    }

    return remember(launcher, allowPdf) {
        {
            val types = if (allowPdf) arrayOf("image/*", "application/pdf") else arrayOf("image/*")
            launcher.launch(types)
        }
    }
}

class AndroidVoiceRecorderDriver(
    private val context: Context
) : VoiceRecorderDriver {
    private val _amplitude = kotlinx.coroutines.flow.MutableStateFlow(0f)
    override val amplitudeFlow: kotlinx.coroutines.flow.StateFlow<Float> = _amplitude

    private val _elapsedSec = kotlinx.coroutines.flow.MutableStateFlow(0)
    override val elapsedSecFlow: kotlinx.coroutines.flow.StateFlow<Int> = _elapsedSec

    private val _autoStopEvents = kotlinx.coroutines.flow.MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    override val autoStopEvents: kotlinx.coroutines.flow.Flow<Unit> = _autoStopEvents

    private val scope = kotlinx.coroutines.CoroutineScope(
        kotlinx.coroutines.Dispatchers.Default + kotlinx.coroutines.SupervisorJob()
    )
    private var monitorJob: kotlinx.coroutines.Job? = null
    private var recorder: android.media.MediaRecorder? = null
    private var outputFile: File? = null
    private var startedAtMs: Long = 0L
    private var peakLevel: Float = 0f
    private var autoStopOnSilence: Boolean = true
    private var maxDurationSec: Int = 28

    override fun hasPermission(): Boolean {
        return androidx.core.content.ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.RECORD_AUDIO
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
    }

    override fun setAutoStopOnSilence(enabled: Boolean) {
        autoStopOnSilence = enabled
    }

    @Synchronized
    override fun startRecording(maxDurationSec: Int): Result<Unit> {
        if (!hasPermission()) {
            return Result.failure(SecurityException("Microphone permission is required for voice billing."))
        }
        cancelRecording()
        this.maxDurationSec = maxDurationSec.coerceIn(5, 28)
        return try {
            val voiceDir = File(context.cacheDir, "voice_bills").apply { mkdirs() }
            val file = File(voiceDir, "voice_${System.currentTimeMillis()}.m4a")
            outputFile = file
            val mr = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                android.media.MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                android.media.MediaRecorder()
            }
            mr.apply {
                setAudioSource(android.media.MediaRecorder.AudioSource.VOICE_RECOGNITION)
                setOutputFormat(android.media.MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(android.media.MediaRecorder.AudioEncoder.AAC)
                setAudioSamplingRate(16_000)
                setAudioEncodingBitRate(32_000)
                setAudioChannels(1)
                setMaxDuration(this@AndroidVoiceRecorderDriver.maxDurationSec * 1000)
                setOutputFile(file.absolutePath)
                prepare()
                start()
            }
            recorder = mr
            startedAtMs = System.currentTimeMillis()
            peakLevel = 0f
            _elapsedSec.value = 0
            _amplitude.value = 0f
            startMonitoring()
            Result.success(Unit)
        } catch (e: Exception) {
            cancelRecording()
            Result.failure(e)
        }
    }

    private fun startMonitoring() {
        monitorJob?.cancel()
        monitorJob = scope.launch {
            var firstSpeechAtMs = 0L
            var lastSpeechAtMs = 0L
            var firedAutoStop = false
            while (recorder != null) {
                kotlinx.coroutines.delay(65L)
                val mr = recorder ?: break
                val now = System.currentTimeMillis()
                val elapsed = ((now - startedAtMs) / 1000L).toInt().coerceAtLeast(0)
                _elapsedSec.value = elapsed.coerceAtMost(maxDurationSec)
                val rawAmp = runCatching { mr.maxAmplitude }.getOrDefault(0)
                // Normalize MediaRecorder amplitude (0..32767) with light speech curve
                val normalized = (kotlin.math.sqrt(rawAmp.toDouble() / 16000.0)).toFloat().coerceIn(0f, 1f)
                _amplitude.value = normalized
                if (normalized > peakLevel) peakLevel = normalized

                if (normalized >= 0.24f) {
                    if (firstSpeechAtMs == 0L) firstSpeechAtMs = now
                    lastSpeechAtMs = now
                }

                if (!firedAutoStop && elapsed >= maxDurationSec) {
                    firedAutoStop = true
                    _autoStopEvents.tryEmit(Unit)
                    break
                }

                if (autoStopOnSilence &&
                    !firedAutoStop &&
                    firstSpeechAtMs > 0L &&
                    (now - firstSpeechAtMs) >= 850L &&
                    (now - lastSpeechAtMs) >= 1_750L
                ) {
                    firedAutoStop = true
                    _autoStopEvents.tryEmit(Unit)
                    break
                }
            }
        }
    }

    @Synchronized
    override fun stopRecording(): VoiceRecordingResult? {
        monitorJob?.cancel()
        monitorJob = null
        val mr = recorder
        recorder = null
        val file = outputFile
        outputFile = null
        val durationSec = ((System.currentTimeMillis() - startedAtMs) / 1000.0).coerceAtLeast(0.4)
        val recordedPeak = peakLevel
        _amplitude.value = 0f
        _elapsedSec.value = 0
        if (mr != null) {
            runCatching { mr.stop() }
            runCatching { mr.reset() }
            runCatching { mr.release() }
        }
        val bytes = file?.takeIf { it.exists() }?.let { f ->
            runCatching { f.readBytes() }.getOrNull().also { runCatching { f.delete() } }
        } ?: return null
        if (bytes.isEmpty()) return null
        return VoiceRecordingResult(
            bytes = bytes,
            mimeType = "audio/mp4",
            fileName = "voice-bill.m4a",
            durationSec = durationSec,
            peakLevel = recordedPeak
        )
    }

    @Synchronized
    override fun cancelRecording() {
        monitorJob?.cancel()
        monitorJob = null
        val mr = recorder
        recorder = null
        val file = outputFile
        outputFile = null
        _amplitude.value = 0f
        _elapsedSec.value = 0
        if (mr != null) {
            runCatching { mr.stop() }
            runCatching { mr.reset() }
            runCatching { mr.release() }
        }
        file?.let { runCatching { it.delete() } }
    }
}
