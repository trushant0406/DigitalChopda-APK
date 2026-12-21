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
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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

actual fun platformFormatDate(timestampMs: Long, pattern: String, utc: Boolean): String {
    val sdf = SimpleDateFormat(pattern, Locale("en", "IN")).apply {
        if (utc) timeZone = TimeZone.getTimeZone("UTC")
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
            SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(trimmed)?.time?.let { return it }
        } catch (_: Exception) {}
    }
    if (trimmed.length >= 19 && trimmed[10] == ' ') {
        try {
            SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).parse(trimmed.substring(0, 19))?.time?.let { return it }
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
    val cal = Calendar.getInstance().apply {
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
    val cal = Calendar.getInstance().apply {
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
    Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

actual fun platformFyStartMillis(): Long {
    val cal = Calendar.getInstance()
    val month = cal.get(Calendar.MONTH)
    val fyYear = if (month < Calendar.APRIL) cal.get(Calendar.YEAR) - 1 else cal.get(Calendar.YEAR)
    cal.set(fyYear, Calendar.APRIL, 1, 0, 0, 0)
    cal.set(Calendar.MILLISECOND, 0)
    return cal.timeInMillis
}

actual fun platformQuarterFyBadge(): String {
    val cal = Calendar.getInstance()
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
    var totalPages by remember { mutableIntStateOf(0) }
    val renderedPages = remember { mutableStateListOf<Bitmap>() }
    var isLoading by remember { mutableStateOf(true) }
    var renderError by remember { mutableStateOf<String?>(null) }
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
                withContext(Dispatchers.Main) { totalPages = count }
                if (count == 0) {
                    withContext(Dispatchers.Main) {
                        renderedPages.clear()
                        isLoading = false
                    }
                } else {
                    for (i in 0 until count) {
                        val page = pdfRenderer.openPage(i)
                        val w = (page.width * 2.0f).toInt().coerceAtLeast(1)
                        val h = (page.height * 2.0f).toInt().coerceAtLeast(1)
                        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                        android.graphics.Canvas(bmp).drawColor(android.graphics.Color.WHITE)
                        page.render(bmp, null, null, android.graphics.pdf.PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        page.close()
                        withContext(Dispatchers.Main) {
                            if (i == 0) {
                                renderedPages.clear()
                                renderedPages.add(bmp)
                                isLoading = false
                            } else {
                                renderedPages.add(bmp)
                            }
                        }
                    }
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
            try {
                renderer?.close()
                pfd?.close()
                renderedPages.forEach { if (!it.isRecycled) it.recycle() }
                renderedPages.clear()
            } catch (_: Exception) {}
        }
    }

    Box(modifier = modifier.background(Color(0xFFF1F5F9))) {
        when {
            renderError != null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(renderError ?: "Error", color = Color(0xFFB91C1C), fontSize = 13.sp)
            }
            isLoading && renderedPages.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF1D4ED8))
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
                        itemsIndexed(renderedPages, key = { index, _ -> "pdf_page_$index" }) { index, pageBitmap ->
                            Surface(
                                modifier = Modifier.fillMaxWidth().shadow(6.dp, RoundedCornerShape(8.dp)),
                                shape = RoundedCornerShape(8.dp),
                                color = Color.White
                            ) {
                                Image(
                                    bitmap = pageBitmap.asImageBitmap(),
                                    contentDescription = "Page ${index + 1}",
                                    modifier = Modifier.fillMaxWidth()
                                )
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
            for (x in 0 until px) {
                for (y in 0 until px) {
                    bmp.setPixel(x, y, if (matrix[x, y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE)
                }
            }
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

object NoOpPdfScratchStorage : PdfScratchStorage {
    override fun writeTempPdf(subDir: String, filename: String, bytes: ByteArray): String? = null
    override fun generateOfflineInvoicePdf(company: Company, order: ApiOrderDto, template: String): String? = null
    override fun clearAllPdfs() {}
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
        } catch (_: Exception) {
            Uri.fromFile(file)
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
        val clean = phoneNumber.filter { it.isDigit() }
        val formatted = if (clean.length == 10) "91$clean" else clean
        val encoded = platformUrlEncode(message)
        val uri = Uri.parse("https://api.whatsapp.com/send?phone=$formatted&text=$encoded")
        return try {
            context.startActivity(Intent(Intent.ACTION_VIEW, uri).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            })
            true
        } catch (_: Exception) {
            copyToClipboard("DigitalChopda Reminder", message)
            Toast.makeText(context, "WhatsApp not installed. Copied to clipboard!", Toast.LENGTH_LONG).show()
            false
        }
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
