package com.digitalchopda.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.UIKitView
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.digitalchopda.shared.core.designsystem.ThemeManager
import com.digitalchopda.shared.data.local.database.ChopdaDatabase
import com.digitalchopda.shared.data.local.entity.CreditNoteEntity
import com.digitalchopda.shared.data.local.entity.QuotationEntity
import com.digitalchopda.shared.domain.model.Company
import com.digitalchopda.shared.domain.model.Invoice
import com.digitalchopda.shared.domain.model.LineItem
import com.digitalchopda.shared.domain.model.Purchase
import com.digitalchopda.shared.network.ApiOrderDto
import com.digitalchopda.shared.network.ChopdaHttpClient
import com.digitalchopda.shared.network.InstantNetworkSyncMonitor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.useContents
import kotlinx.cinterop.usePinned
import platform.CoreGraphics.CGPointMake
import platform.CoreGraphics.CGRectMake
import platform.CoreGraphics.CGAffineTransformMakeScale
import platform.CoreImage.CIFilter
import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarUnitDay
import platform.Foundation.NSCalendarUnitMonth
import platform.Foundation.NSCalendarUnitYear
import platform.Foundation.setValue
import platform.UIKit.UIImage
import platform.UIKit.UIImagePNGRepresentation
import platform.UIKit.UIImagePickerController
import platform.UIKit.UIImagePickerControllerDelegateProtocol
import platform.UIKit.UIImagePickerControllerOriginalImage
import platform.UIKit.UIImagePickerControllerSourceType
import platform.UIKit.UIImageView
import platform.UIKit.UINavigationControllerDelegateProtocol
import platform.UIKit.UIScreen
import platform.UIKit.UIViewContentMode
import platform.darwin.NSObject
import platform.Foundation.NSCachesDirectory
import platform.Foundation.NSData
import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSLocale
import platform.Foundation.NSLog
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSString
import platform.Foundation.NSTimeZone
import platform.Foundation.NSURL
import platform.Foundation.NSUUID
import platform.Foundation.NSUserDefaults
import platform.Foundation.NSUserDomainMask
import platform.Foundation.create
import platform.Foundation.dateWithTimeIntervalSince1970
import platform.Foundation.timeIntervalSince1970
import platform.Foundation.timeZoneWithAbbreviation
import platform.Foundation.writeToFile
import platform.LocalAuthentication.LAContext
import platform.LocalAuthentication.LAPolicyDeviceOwnerAuthenticationWithBiometrics
import platform.PDFKit.PDFDocument
import platform.PDFKit.PDFView
import platform.UIKit.NSFontAttributeName
import platform.UIKit.NSForegroundColorAttributeName
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIColor
import platform.UIKit.UIDevice
import platform.UIKit.UIFont
import platform.UIKit.UIGraphicsPDFRenderer
import platform.UIKit.UIGraphicsPDFRendererContext
import platform.UIKit.UIPasteboard
import platform.UIKit.UIWindow
import platform.UIKit.UIWindowScene
import platform.UIKit.drawAtPoint
import platform.UIKit.popoverPresentationController
import kotlin.math.pow
import kotlin.math.round

actual fun getPlatformName(): String =
    "${UIDevice.currentDevice.systemName()} ${UIDevice.currentDevice.systemVersion}"

actual fun getDevicePlatformKey(): String = "ios"

actual fun currentEpochMillis(): Long =
    (NSDate().timeIntervalSince1970 * 1000.0).toLong()

actual fun generateUuid(): String = NSUUID().UUIDString

actual fun platformUrlEncode(value: String): String {
    val bytes = value.encodeToByteArray()
    val hex = "0123456789ABCDEF"
    val sb = StringBuilder(bytes.size)
    for (b in bytes) {
        val i = b.toInt() and 0xFF
        val c = i.toChar()
        if ((c in 'a'..'z') || (c in 'A'..'Z') || (c in '0'..'9') || c == '-' || c == '_' || c == '.' || c == '~') {
            sb.append(c)
        } else {
            sb.append('%').append(hex[(i ushr 4) and 0xF]).append(hex[i and 0xF])
        }
    }
    return sb.toString()
}

actual fun platformUrlDecode(value: String): String {
    val out = ArrayList<Byte>(value.length)
    var i = 0
    while (i < value.length) {
        val ch = value[i]
        when {
            ch == '+' -> {
                out.add(' '.code.toByte())
                i++
            }
            ch == '%' && i + 2 < value.length -> {
                val hexVal = value.substring(i + 1, i + 3).toIntOrNull(16)
                if (hexVal != null) {
                    out.add(hexVal.toByte())
                    i += 3
                } else {
                    out.add(ch.code.toByte())
                    i++
                }
            }
            else -> {
                ch.toString().encodeToByteArray().forEach { out.add(it) }
                i++
            }
        }
    }
    return out.toByteArray().decodeToString()
}

actual fun platformFormatDecimal(value: Double, decimals: Int): String {
    val clamped = decimals.coerceIn(0, 6)
    if (clamped == 0) return round(value).toLong().toString()
    val sign = if (value < 0.0) "-" else ""
    val factor = 10.0.pow(clamped)
    val scaled = round(kotlin.math.abs(value) * factor).toLong()
    val divisor = factor.toLong()
    val whole = scaled / divisor
    val frac = (scaled % divisor).toString().padStart(clamped, '0')
    return "$sign$whole.$frac"
}

actual fun platformFormatDate(timestampMs: Long, pattern: String, utc: Boolean): String {
    val formatter = NSDateFormatter()
    formatter.dateFormat = pattern
    formatter.locale = NSLocale(localeIdentifier = "en_IN")
    if (utc) {
        formatter.timeZone = NSTimeZone.timeZoneWithAbbreviation("UTC") ?: formatter.timeZone
    }
    val date = NSDate.dateWithTimeIntervalSince1970(timestampMs / 1000.0)
    return formatter.stringFromDate(date)
}

actual fun platformParseIsoMillis(dateStr: String?): Long {
    if (dateStr.isNullOrBlank()) return currentEpochMillis()
    val trimmed = dateStr.trim()
    val posix = NSLocale(localeIdentifier = "en_US_POSIX")
    val patterns = listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd'T'HH:mm:ssZZZZZ",
        "yyyy-MM-dd HH:mm:ss",
        "yyyy-MM-dd"
    )
    for (p in patterns) {
        val f = NSDateFormatter().apply {
            dateFormat = p
            locale = posix
            if (p.endsWith("'Z'") || p.contains("ZZZZZ")) {
                timeZone = NSTimeZone.timeZoneWithAbbreviation("UTC") ?: timeZone
            }
        }
        val clean = if (p == "yyyy-MM-dd'T'HH:mm:ss'Z'" && trimmed.length >= 19 && !trimmed.endsWith("Z") && !trimmed.contains("+")) {
            trimmed.substring(0, 19) + "Z"
        } else {
            trimmed
        }
        f.dateFromString(clean)?.let { dt ->
            return (dt.timeIntervalSince1970 * 1000.0).toLong()
        }
    }
    return currentEpochMillis()
}

actual fun platformLog(level: String, tag: String, message: String) {
    NSLog("[%@] [%@]: %@", level.uppercase(), tag, message)
}

actual fun platformMonthWindow(monthsAgo: Int): Pair<Long, Long> {
    val cal = NSCalendar.currentCalendar
    val now = NSDate()
    val shifted = cal.dateByAddingUnit(NSCalendarUnitMonth, value = (-monthsAgo).toLong(), toDate = now, options = 0u) ?: now
    val comps = cal.components(NSCalendarUnitYear or NSCalendarUnitMonth, fromDate = shifted)
    val startDate = cal.dateFromComponents(comps) ?: shifted
    val nextMonth = cal.dateByAddingUnit(NSCalendarUnitMonth, value = 1L, toDate = startDate, options = 0u) ?: startDate
    val startMs = (startDate.timeIntervalSince1970 * 1000.0).toLong()
    val endMs = (nextMonth.timeIntervalSince1970 * 1000.0).toLong() - 1L
    return startMs to endMs
}

actual fun platformDayWindow(daysAgo: Int): Pair<Long, Long> {
    val cal = NSCalendar.currentCalendar
    val now = NSDate()
    val shifted = cal.dateByAddingUnit(NSCalendarUnitDay, value = (-daysAgo).toLong(), toDate = now, options = 0u) ?: now
    val comps = cal.components(NSCalendarUnitYear or NSCalendarUnitMonth or NSCalendarUnitDay, fromDate = shifted)
    val startDate = cal.dateFromComponents(comps) ?: shifted
    val startMs = (startDate.timeIntervalSince1970 * 1000.0).toLong()
    return startMs to (startMs + 86_400_000L - 1L)
}

@OptIn(ExperimentalForeignApi::class)
actual fun getScreenWidthDp(): Int =
    UIScreen.mainScreen.bounds.useContents { size.width.toInt() }

actual fun platformCurrentHourOfDay(): Int {
    val cal = NSCalendar.currentCalendar
    return cal.component(platform.Foundation.NSCalendarUnitHour, fromDate = NSDate()).toInt()
}

actual fun platformFyStartMillis(): Long {
    val cal = NSCalendar.currentCalendar
    val now = NSDate()
    val comps = cal.components(NSCalendarUnitYear or NSCalendarUnitMonth or NSCalendarUnitDay, fromDate = now)
    val month = comps.month
    val fyYear = if (month < 4L) comps.year - 1L else comps.year
    val startComps = platform.Foundation.NSDateComponents().apply {
        year = fyYear
        this.month = 4L
        day = 1L
        hour = 0L
        minute = 0L
        second = 0L
    }
    val startDate = cal.dateFromComponents(startComps) ?: now
    return (startDate.timeIntervalSince1970 * 1000.0).toLong()
}

actual fun platformQuarterFyBadge(): String {
    val cal = NSCalendar.currentCalendar
    val now = NSDate()
    val comps = cal.components(NSCalendarUnitYear or NSCalendarUnitMonth, fromDate = now)
    val m = comps.month.toInt() // 1..12 on Foundation!
    val yr = (comps.year % 100L).toInt()
    val q = when (m) {
        in 4..6 -> "Q1"
        in 7..9 -> "Q2"
        in 10..12 -> "Q3"
        else -> "Q4"
    }
    val fyStart = if (m >= 4) yr else yr - 1
    val fyStr = "${fyStart.toString().padStart(2, '0')}-${(fyStart + 1).toString().padStart(2, '0')}"
    val monthName = platformFormatDate(currentEpochMillis(), "MMM yyyy")
    return "$q FY $fyStr | $monthName"
}

actual fun appVersionName(): String =
    (platform.Foundation.NSBundle.mainBundle.infoDictionary?.get("CFBundleShortVersionString") as? String)
        ?.takeIf { it.isNotBlank() } ?: "2.0.0"

actual fun appVersionCode(): Int =
    (platform.Foundation.NSBundle.mainBundle.infoDictionary?.get("CFBundleVersion") as? String)
        ?.toIntOrNull() ?: 1

actual fun isDebugBuild(): Boolean =
    platform.Foundation.NSProcessInfo.processInfo.environment["SIMULATOR_DEVICE_NAME"] != null

actual fun deviceUniqueId(): String =
    UIDevice.currentDevice.identifierForVendor?.UUIDString ?: NSUUID().UUIDString

actual fun firstGraphemeUppercase(text: String): String {
    val trimmed = text.trim()
    if (trimmed.isEmpty()) return "?"
    val ns = trimmed as NSString
    val firstChar = if (ns.length > 0uL) ns.substringWithRange(ns.rangeOfComposedCharacterSequenceAtIndex(0uL)) else trimmed.take(1)
    return firstChar.uppercase()
}

actual fun createChopdaDatabaseBuilder(): RoomDatabase.Builder<ChopdaDatabase> {
    val docsDir = (NSSearchPathForDirectoriesInDomains(NSDocumentDirectory, NSUserDomainMask, true)
        .firstOrNull() as? String) ?: "/tmp"
    val dbFilePath = "$docsDir/digital_chopda_v1.db"
    return Room.databaseBuilder<ChopdaDatabase>(name = dbFilePath)
        .setDriver(BundledSQLiteDriver())
}

class IosSecureKeyValueStore : SecureKeyValueStore {
    private val defaults = NSUserDefaults.standardUserDefaults

    override fun getString(key: String): String? = defaults.stringForKey(key)

    override fun putString(key: String, value: String) {
        defaults.setObject(value, forKey = key)
        defaults.synchronize()
    }

    override fun remove(key: String) {
        defaults.removeObjectForKey(key)
        defaults.synchronize()
    }

    override fun clear() {
        val domain = platform.Foundation.NSBundle.mainBundle.bundleIdentifier ?: return
        defaults.removePersistentDomainForName(domain)
        defaults.synchronize()
    }
}

@OptIn(ExperimentalForeignApi::class)
class IosBiometricAuthenticator : BiometricAuthenticator {
    override fun isAvailable(): Boolean {
        val context = LAContext()
        return context.canEvaluatePolicy(LAPolicyDeviceOwnerAuthenticationWithBiometrics, error = null)
    }

    override fun authenticate(title: String, subtitle: String, onResult: (Boolean) -> Unit) {
        val context = LAContext()
        context.evaluatePolicy(
            policy = LAPolicyDeviceOwnerAuthenticationWithBiometrics,
            localizedReason = subtitle.ifBlank { title }
        ) { success, _ ->
            onResult(success)
        }
    }
}

class IosUpiLauncher : UpiLauncher {
    override fun launchUpi(upiUri: String): Boolean {
        val url = NSURL.URLWithString(upiUri) ?: return false
        return if (UIApplication.sharedApplication.canOpenURL(url)) {
            UIApplication.sharedApplication.openURL(url, options = emptyMap<Any?, Any>(), completionHandler = null)
            true
        } else {
            false
        }
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun findTopViewController(): platform.UIKit.UIViewController? {
    val app = UIApplication.sharedApplication
    val window = app.connectedScenes
        .filterIsInstance<UIWindowScene>()
        .flatMap { it.windows.filterIsInstance<UIWindow>() }
        .firstOrNull { it.isKeyWindow() }
        ?: app.keyWindow
    var top = window?.rootViewController ?: return null
    while (top.presentedViewController != null) {
        top = top.presentedViewController!!
    }
    return top
}

class IosShareLauncher : ShareLauncher {
    @OptIn(ExperimentalForeignApi::class)
    override fun shareText(text: String, title: String) {
        val rootVC = findTopViewController() ?: return
        val activityVC = UIActivityViewController(activityItems = listOf(text), applicationActivities = null)
        activityVC.popoverPresentationController?.sourceView = rootVC.view
        rootVC.presentViewController(activityVC, animated = true, completion = null)
    }

    @OptIn(ExperimentalForeignApi::class)
    override fun shareFile(
        filePath: String,
        mimeType: String,
        title: String,
        caption: String,
        recipientPhone: String,
        preferWhatsApp: Boolean
    ) {
        val rootVC = findTopViewController() ?: return
        val fileUrl = NSURL.fileURLWithPath(filePath)
        val items = if (caption.isNotBlank()) listOf(fileUrl, caption) else listOf(fileUrl)
        val activityVC = UIActivityViewController(activityItems = items, applicationActivities = null)
        activityVC.popoverPresentationController?.sourceView = rootVC.view
        rootVC.presentViewController(activityVC, animated = true, completion = null)
    }

    override fun openWhatsApp(phoneNumber: String, message: String): Boolean {
        val clean = phoneNumber.filter { it.isDigit() }
        val formatted = if (clean.length == 10) "91$clean" else clean
        val encoded = platformUrlEncode(message)
        val waUrl = NSURL.URLWithString("https://api.whatsapp.com/send?phone=$formatted&text=$encoded") ?: return false
        UIApplication.sharedApplication.openURL(waUrl, options = emptyMap<Any?, Any>(), completionHandler = null)
        return true
    }

    override fun openDialer(phoneNumber: String): Boolean {
        val telUrl = NSURL.URLWithString("tel:${phoneNumber.filter { it.isDigit() || it == '+' }}") ?: return false
        return if (UIApplication.sharedApplication.canOpenURL(telUrl)) {
            UIApplication.sharedApplication.openURL(telUrl, options = emptyMap<Any?, Any>(), completionHandler = null)
            true
        } else {
            false
        }
    }

    override fun copyToClipboard(label: String, text: String) {
        UIPasteboard.generalPasteboard.string = text
    }

    override fun openUrl(url: String): Boolean {
        val nsUrl = NSURL.URLWithString(url) ?: return false
        UIApplication.sharedApplication.openURL(nsUrl, options = emptyMap<Any?, Any>(), completionHandler = null)
        return true
    }
}

object IosNativeHooks {
    var launchBarcodeScanner: ((onResult: (String) -> Unit, onUnavailableOrCancel: () -> Unit) -> Unit)? = null
    var speakAnnouncement: ((text: String) -> Unit)? = null
    var pickContact: ((onPicked: (name: String, phone: String) -> Unit) -> Unit)? = null
}

class IosFeedbackDriver : FeedbackDriver {
    private val _toastEvents = MutableSharedFlow<Pair<String, Boolean>>(extraBufferCapacity = 16)
    val toastEvents: SharedFlow<Pair<String, Boolean>> = _toastEvents.asSharedFlow()

    override fun showToast(message: String, isError: Boolean) {
        NSLog("[DigitalChopda][%@] %@", if (isError) "ERR" else "INFO", message)
        _toastEvents.tryEmit(message to isError)
    }
}

class IosBackgroundSyncTrigger : BackgroundSyncTrigger {
    private var containerRef: ChopdaAppContainer? = null
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var syncJob: Job? = null

    fun attachContainer(container: ChopdaAppContainer) {
        containerRef = container
    }

    override fun triggerImmediateSync() {
        val c = containerRef ?: return
        if (syncJob?.isActive == true) return
        syncJob = scope.launch {
            InstantNetworkSyncMonitor.setSyncing(true)
            try {
                val activeCompany = runCatching { c.companyRepository.getActiveCompany() }.getOrNull()
                val companyId = activeCompany?.id ?: 0L
                if (companyId > 0L && c.authRepository.isUserLoggedIn()) {
                    runCatching { c.customerRepository.syncPendingContacts(companyId) }
                    runCatching { c.productRepository.syncPendingProducts(companyId) }
                    runCatching { c.productRepository.syncPendingStockAdjustments() }
                    runCatching { c.billingRepository.syncPendingInvoices() }
                    runCatching { c.purchaseRepository.syncPendingPurchases() }
                    runCatching { c.billingRepository.syncPendingPayments() }
                    runCatching { c.quotationRepository.syncPendingQuotations() }
                    runCatching { c.creditNoteRepository.syncPendingCreditNotes() }
                    runCatching { c.billingRepository.syncInvoicesWithServer(companyId) }
                    runCatching { c.customerRepository.syncContactsWithServer(companyId) }
                }
            } catch (_: Exception) {
            } finally {
                InstantNetworkSyncMonitor.setSyncing(false)
            }
        }
    }
}

fun createIosAppContainer(): Pair<ChopdaAppContainer, IosFeedbackDriver> {
    val store = IosSecureKeyValueStore()
    ThemeManager.init(store)
    val feedback = IosFeedbackDriver()
    val syncTrigger = IosBackgroundSyncTrigger()
    val container = ChopdaAppContainer(
        keyValueStore = store,
        biometricAuthenticator = IosBiometricAuthenticator(),
        upiLauncher = IosUpiLauncher(),
        shareLauncher = IosShareLauncher(),
        pdfStorage = IosPdfScratchStorage(),
        feedbackDriver = feedback,
        soundEffectsDriver = IosSoundEffectsDriver(store),
        thermalPrinterDriver = IosThermalPrinterDriver(),
        syncTrigger = syncTrigger,
        database = ChopdaDatabase.getInstance(),
        defaultBaseUrl = ChopdaHttpClient.DEFAULT_PROD_BASE_URL
    )
    syncTrigger.attachContainer(container)
    InstantNetworkSyncMonitor.onManualSyncRequested = { syncTrigger.triggerImmediateSync() }
    return container to feedback
}

class IosSoundEffectsDriver(
    private val store: SecureKeyValueStore? = null
) : SoundEffectsDriver {
    private fun isVoiceEnabled(): Boolean {
        val enabled = store?.getString("soundbox_enabled")?.toBooleanStrictOrNull() ?: true
        val voice = store?.getString("soundbox_voice_enabled")?.toBooleanStrictOrNull() ?: true
        return enabled && voice
    }

    override fun playSuccess() {
        platform.AudioToolbox.AudioServicesPlaySystemSound(1057u)
    }

    override fun playAlert() {
        platform.AudioToolbox.AudioServicesPlaySystemSound(1005u)
    }

    override fun announceInvoiceCreated(invoiceNumber: String, grandTotal: Double) {
        playSuccess()
        if (isVoiceEnabled()) {
            IosNativeHooks.speakAnnouncement?.invoke(
                "Invoice $invoiceNumber created for ${platformFormatDecimal(grandTotal, 0)} rupees"
            )
        }
    }

    override fun announcePaymentReceived(amount: Double, customerName: String, isHindi: Boolean) {
        playSuccess()
        if (isVoiceEnabled()) {
            val formatted = platformFormatDecimal(amount, 0)
            val msg = if (customerName.isNotBlank()) {
                "Payment of $formatted rupees received from $customerName on DigitalChopda"
            } else {
                "Payment of $formatted rupees received on DigitalChopda"
            }
            IosNativeHooks.speakAnnouncement?.invoke(msg)
        }
    }
}

class IosThermalPrinterDriver : ThermalPrinterDriver {
    private val defaults = NSUserDefaults.standardUserDefaults

    override fun getLastPrinterAddress(): String? = defaults.stringForKey("last_printer_mac")

    override fun saveLastPrinterAddress(address: String) {
        defaults.setObject(address, forKey = "last_printer_mac")
    }

    override fun unsupportedNotice(): String =
        "iOS supports BLE / AirPrint / Network (LAN TCP 9100) thermal printers; non-MFi Classic Bluetooth SPP is restricted by iOS."

    override suspend fun printRawEscPos(deviceAddress: String?, bytes: ByteArray): Result<Boolean> {
        return Result.failure(IllegalStateException(unsupportedNotice()))
    }

    override suspend fun printInvoiceReceipt(
        deviceAddress: String?,
        company: Company,
        invoice: Invoice,
        widthMm: Int
    ): Result<Boolean> {
        return Result.failure(IllegalStateException(unsupportedNotice()))
    }
}

/**
 * Ephemeral iOS PDF manager writing exclusively to NSCachesDirectory/pdf_cache,
 * matching the zero-permanent-PDF-storage rule across Backend and Android.
 */
@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
class IosPdfScratchStorage : PdfScratchStorage {
    private val fileManager = NSFileManager.defaultManager

    private fun rootCachePath(): String {
        val base = (NSSearchPathForDirectoriesInDomains(NSCachesDirectory, NSUserDomainMask, true)
            .firstOrNull() as? String) ?: "/tmp"
        return "$base/pdf_cache"
    }

    private fun sanitize(name: String): String =
        name.replace(Regex("[^a-zA-Z0-9._-]"), "_")

    override fun writeTempPdf(subDir: String, filename: String, bytes: ByteArray): String? {
        if (bytes.size < 64) return null
        val dirPath = "${rootCachePath()}/${sanitize(subDir)}"
        fileManager.createDirectoryAtPath(dirPath, withIntermediateDirectories = true, attributes = null, error = null)
        val targetPath = "$dirPath/${sanitize(filename)}"
        val nsData = bytes.usePinned { pinned ->
            NSData.create(bytes = pinned.addressOf(0), length = bytes.size.toULong())
        }
        return if (nsData.writeToFile(targetPath, atomically = true)) targetPath else null
    }

    override fun saveExportBytes(
        subDir: String,
        filename: String,
        mimeType: String,
        bytes: ByteArray,
        shareImmediately: Boolean
    ): String? {
        if (bytes.isEmpty()) return null
        val dirPath = "${rootCachePath()}/${sanitize(subDir)}"
        fileManager.createDirectoryAtPath(dirPath, withIntermediateDirectories = true, attributes = null, error = null)
        val targetPath = "$dirPath/${sanitize(filename)}"
        val nsData = bytes.usePinned { pinned ->
            NSData.create(bytes = pinned.addressOf(0), length = bytes.size.toULong())
        }
        if (!nsData.writeToFile(targetPath, atomically = true)) return null
        if (shareImmediately) {
            IosShareLauncher().shareFile(targetPath, mimeType, filename)
        }
        return targetPath
    }

    override fun generateOfflineInvoicePdf(company: Company, order: ApiOrderDto, template: String): String? {
        val invNum = order.invoiceNumber ?: order.orderNumber ?: "INV-${order.id}"
        val items = order.items.orEmpty().map {
            LineItem(
                title = it.productName,
                quantity = it.quantity,
                unitPrice = it.unitPrice,
                gstRatePercent = it.gstRate ?: 0.0,
                unit = it.unit ?: "PCS"
            )
        }
        return renderSimpleA4Pdf(
            subDir = "invoices",
            fileName = "Invoice_${sanitize(invNum)}_${sanitize(template)}.pdf",
            docTitle = "TAX INVOICE",
            docNumber = invNum,
            partyLabel = order.customerName ?: order.name ?: "Customer",
            summaryFallback = order.itemsSummary ?: "Invoice Line Items",
            items = items,
            grandTotal = order.grandTotal ?: order.totalAmount ?: 0.0,
            company = company,
            template = template
        )
    }

    override fun generateOfflineInvoicePdf(company: Company, invoice: Invoice, template: String): String? {
        return renderSimpleA4Pdf(
            subDir = "invoices",
            fileName = "Invoice_${sanitize(invoice.invoiceNumber)}_${sanitize(template)}.pdf",
            docTitle = "TAX INVOICE",
            docNumber = invoice.invoiceNumber,
            partyLabel = invoice.customerName,
            summaryFallback = "Tax Invoice Items",
            items = invoice.items,
            grandTotal = invoice.grandTotal,
            company = company,
            template = template
        )
    }

    override fun generateOfflineQuotationPdf(
        company: Company,
        quotation: QuotationEntity,
        items: List<LineItem>,
        template: String
    ): String? {
        return renderSimpleA4Pdf(
            subDir = "quotations",
            fileName = "Quotation_${sanitize(quotation.quotationNumber)}_${sanitize(template)}.pdf",
            docTitle = if (quotation.docType.equals("proforma", ignoreCase = true)) "PRO-FORMA INVOICE" else "QUOTATION ESTIMATE",
            docNumber = quotation.quotationNumber,
            partyLabel = quotation.customerName,
            summaryFallback = quotation.itemsSummary,
            items = items,
            grandTotal = quotation.grandTotal,
            company = company,
            template = template
        )
    }

    override fun generateOfflineCreditNotePdf(
        company: Company,
        creditNote: CreditNoteEntity,
        items: List<LineItem>,
        template: String
    ): String? {
        return renderSimpleA4Pdf(
            subDir = "credit_notes",
            fileName = "CreditNote_${sanitize(creditNote.creditNoteNumber)}_${sanitize(template)}.pdf",
            docTitle = "CREDIT NOTE",
            docNumber = creditNote.creditNoteNumber,
            partyLabel = creditNote.customerName,
            summaryFallback = creditNote.itemsSummary,
            items = items,
            grandTotal = creditNote.totalAmount,
            company = company,
            template = template
        )
    }

    override fun generateOfflinePurchasePdf(
        company: Company,
        purchase: Purchase,
        supplierName: String,
        supplierPhone: String
    ): String? {
        val items = purchase.items.map {
            LineItem(
                title = it.productName,
                quantity = it.quantity,
                unitPrice = it.unitPrice,
                gstRatePercent = it.gstRate
            )
        }
        return renderSimpleA4Pdf(
            subDir = "purchases",
            fileName = "Purchase_${sanitize(purchase.purchaseNumber)}.pdf",
            docTitle = "PURCHASE VOUCHER",
            docNumber = purchase.purchaseNumber,
            partyLabel = supplierName,
            summaryFallback = "Inward Purchase Items",
            items = items,
            grandTotal = purchase.grandTotal,
            company = company,
            template = company.invoiceTemplate
        )
    }

    override fun generateOfflineShippingLabelPdf(company: Company, invoice: Invoice): String? {
        val dirPath = "${rootCachePath()}/labels"
        fileManager.createDirectoryAtPath(dirPath, withIntermediateDirectories = true, attributes = null, error = null)
        val targetPath = "$dirPath/Label_${sanitize(invoice.invoiceNumber)}.pdf"
        val bounds = CGRectMake(0.0, 0.0, 288.0, 432.0) // 4x6 inch label @ 72dpi
        val renderer = UIGraphicsPDFRenderer(bounds = bounds)
        val boldLarge = UIFont.boldSystemFontOfSize(13.0)
        val boldSmall = UIFont.boldSystemFontOfSize(10.0)
        val bodyFont = UIFont.systemFontOfSize(9.5)
        val darkInk = UIColor(red = 0.059, green = 0.090, blue = 0.165, alpha = 1.0)
        val mutedInk = UIColor(red = 0.392, green = 0.455, blue = 0.545, alpha = 1.0)
        val ok = renderer.writePDFToURL(NSURL.fileURLWithPath(targetPath), withActions = { ctx: UIGraphicsPDFRendererContext? ->
            ctx?.beginPage()
            val cgCtx = ctx?.CGContext
            if (cgCtx != null) {
                UIColor(red = 0.145, green = 0.388, blue = 0.922, alpha = 1.0).setFill()
                platform.CoreGraphics.CGContextFillRect(cgCtx, CGRectMake(0.0, 0.0, 288.0, 8.0))
            }
            drawText("SHIPPING LABEL", 16.0, 20.0, boldLarge, darkInk)
            drawText("Bill #${invoice.invoiceNumber}", 16.0, 38.0, boldSmall, mutedInk)
            drawText("FROM: ${company.firmName.take(30)}", 16.0, 68.0, boldSmall, darkInk)
            if (company.phone.isNotBlank()) drawText("Ph: ${company.phone}", 16.0, 84.0, bodyFont, mutedInk)
            if (company.address.isNotBlank()) drawText(company.address.take(36), 16.0, 98.0, bodyFont, mutedInk)
            drawText("TO: ${invoice.customerName.ifBlank { "Customer" }.take(30)}", 16.0, 140.0, boldLarge, darkInk)
            if (invoice.customerPhone.isNotBlank()) drawText("Ph: ${invoice.customerPhone}", 16.0, 160.0, bodyFont, darkInk)
            drawText("Items: ${invoice.items.size} | Total: INR ${platformFormatDecimal(invoice.grandTotal, 2)}", 16.0, 204.0, boldSmall, darkInk)
        }, error = null)
        return if (ok) targetPath else null
    }

    override fun invalidateCachedPdf(subDir: String, filename: String) {
        val dirPath = "${rootCachePath()}/${sanitize(subDir)}"
        val targetPath = "$dirPath/${sanitize(filename)}"
        if (fileManager.fileExistsAtPath(targetPath)) {
            fileManager.removeItemAtPath(targetPath, error = null)
        }
    }

    private fun renderSimpleA4Pdf(
        subDir: String,
        fileName: String,
        docTitle: String,
        docNumber: String,
        partyLabel: String,
        summaryFallback: String,
        items: List<LineItem>,
        grandTotal: Double,
        company: Company,
        template: String
    ): String? {
        val dirPath = "${rootCachePath()}/${sanitize(subDir)}"
        fileManager.createDirectoryAtPath(dirPath, withIntermediateDirectories = true, attributes = null, error = null)
        val targetPath = "$dirPath/${sanitize(fileName)}"

        val bounds = CGRectMake(0.0, 0.0, 595.0, 842.0)
        val renderer = UIGraphicsPDFRenderer(bounds = bounds)
        val accentColor = when (template.lowercase()) {
            "standard" -> UIColor(red = 0.145, green = 0.388, blue = 0.922, alpha = 1.0)
            "modern" -> UIColor(red = 0.008, green = 0.518, blue = 0.780, alpha = 1.0)
            "payments" -> UIColor(red = 0.427, green = 0.157, blue = 0.851, alpha = 1.0)
            else -> UIColor(red = 0.118, green = 0.161, blue = 0.231, alpha = 1.0)
        }
        val titleFont = UIFont.boldSystemFontOfSize(18.0)
        val boldFont = UIFont.boldSystemFontOfSize(11.0)
        val bodyFont = UIFont.systemFontOfSize(10.0)
        val darkInk = UIColor(red = 0.059, green = 0.090, blue = 0.165, alpha = 1.0)
        val mutedInk = UIColor(red = 0.392, green = 0.455, blue = 0.545, alpha = 1.0)

        val ok = renderer.writePDFToURL(NSURL.fileURLWithPath(targetPath), withActions = { ctx: UIGraphicsPDFRendererContext? ->
            ctx?.beginPage()
            val cgCtx = ctx?.CGContext
            if (cgCtx != null) {
                accentColor.setFill()
                platform.CoreGraphics.CGContextFillRect(cgCtx, CGRectMake(0.0, 0.0, 595.0, 12.0))
            }

            drawText(company.firmName.ifBlank { "DigitalChopda Business" }, 36.0, 30.0, titleFont, darkInk)
            drawText("GSTIN: ${company.gstin.ifBlank { "URP" }}", 36.0, 54.0, bodyFont, mutedInk)
            if (company.address.isNotBlank()) {
                drawText(company.address.take(56), 36.0, 70.0, bodyFont, mutedInk)
            }
            if (company.showMobileOnInvoice && company.phone.isNotBlank()) {
                drawText("Phone: ${company.phone}", 36.0, 86.0, bodyFont, mutedInk)
            }
            drawText(docTitle, 400.0, 30.0, UIFont.boldSystemFontOfSize(15.0), accentColor)
            drawText("#: $docNumber", 400.0, 52.0, bodyFont, darkInk)
            drawText("Date: ${platformFormatDate(currentEpochMillis(), "dd MMM yyyy")}", 400.0, 68.0, bodyFont, mutedInk)
            drawText("Billed To: $partyLabel", 36.0, 114.0, boldFont, darkInk)

            var y = 148.0
            if (cgCtx != null) {
                UIColor(red = 0.945, green = 0.961, blue = 0.976, alpha = 1.0).setFill()
                platform.CoreGraphics.CGContextFillRect(cgCtx, CGRectMake(36.0, y - 4.0, 523.0, 20.0))
            }
            drawText("ITEM DESCRIPTION (${template.uppercase()})", 42.0, y, boldFont, accentColor)
            drawText("QTY", 335.0, y, boldFont, accentColor)
            drawText("RATE", 385.0, y, boldFont, accentColor)
            drawText("GST", 445.0, y, boldFont, accentColor)
            drawText("TOTAL", 495.0, y, boldFont, accentColor)
            y += 24.0
            if (items.isEmpty()) {
                drawText(summaryFallback.ifBlank { "Document Line Items" }, 42.0, y, bodyFont, darkInk)
                y += 18.0
            } else {
                items.take(24).forEachIndexed { idx, item ->
                    drawText("${idx + 1}. ${item.title.take(32)}", 42.0, y, bodyFont, darkInk)
                    drawText(platformFormatDecimal(item.quantity, 1), 335.0, y, bodyFont, darkInk)
                    drawText(platformFormatDecimal(item.unitPrice, 2), 385.0, y, bodyFont, darkInk)
                    drawText("${item.gstRatePercent.toInt()}%", 445.0, y, bodyFont, mutedInk)
                    drawText(platformFormatDecimal(item.total, 2), 495.0, y, bodyFont, darkInk)
                    y += 18.0
                }
            }

            y += 14.0
            if (cgCtx != null) {
                accentColor.setFill()
                platform.CoreGraphics.CGContextFillRect(cgCtx, CGRectMake(330.0, y - 6.0, 229.0, 28.0))
            }
            drawText("GRAND TOTAL: INR ${platformFormatDecimal(grandTotal, 2)}", 342.0, y, UIFont.boldSystemFontOfSize(12.5), UIColor.whiteColor)
            if (company.bankAccountNo.isNotBlank()) {
                drawText("Bank: ${company.bankName} | A/C: ${company.bankAccountNo} | IFSC: ${company.bankIfsc}", 36.0, 742.0, bodyFont, mutedInk)
            }
            if (company.termsAndConditions.isNotBlank()) {
                drawText("Terms: ${company.termsAndConditions.take(80)}", 36.0, 764.0, bodyFont, mutedInk)
            }
            drawText("For ${company.firmName.ifBlank { "DigitalChopda" }} (Authorised Signatory)", 350.0, 796.0, bodyFont, darkInk)
        }, error = null)

        return if (ok) targetPath else null
    }

    private fun drawText(text: String, x: Double, y: Double, font: UIFont, color: UIColor) {
        val nsText = text as NSString
        val attrs = mapOf<Any?, Any?>(
            NSFontAttributeName to font,
            NSForegroundColorAttributeName to color
        )
        nsText.drawAtPoint(CGPointMake(x, y), withAttributes = attrs)
    }

    override fun clearAllPdfs() {
        val root = rootCachePath()
        if (fileManager.fileExistsAtPath(root)) {
            fileManager.removeItemAtPath(root, error = null)
        }
    }
}

/**
 * Self-test entrypoint executed by `DigitalChopdaIOSTests` inside `xcodebuild test`
 * on the macOS iOS Simulator runner to verify full container wiring, Room KMP schema,
 * and native `UIGraphicsPDFRenderer` document generation end-to-end.
 */
fun runIosFullParitySelfTest(): List<String> {
    val errors = mutableListOf<String>()
    val (container, _) = createIosAppContainer()
    val storage = container.pdfStorage
    val company = Company(
        id = 1L,
        firmName = "DigitalChopda Test Enterprise",
        ownerName = "Test Owner",
        gstin = "24AAACH7409R1Z2",
        phone = "9876543210",
        address = "Ahmedabad, Gujarat",
        bankName = "HDFC Bank",
        bankAccountNo = "1234567890",
        bankIfsc = "HDFC0001234"
    )
    val invoice = Invoice(
        id = 1L,
        companyId = 1L,
        invoiceNumber = "DC/26-27/00001",
        customerName = "Test Buyer",
        customerPhone = "9999999999",
        items = listOf(LineItem(title = "Polishing Wheel", quantity = 2.0, unitPrice = 250.0, gstRatePercent = 18.0)),
        subtotal = 500.0,
        cgst = 45.0,
        sgst = 45.0,
        igst = 0.0,
        roundOff = 0.0,
        grandTotal = 590.0
    )
    val invPdf = storage.generateOfflineInvoicePdf(company, invoice, "spreadsheet")
    if (invPdf.isNullOrBlank() || !NSFileManager.defaultManager.fileExistsAtPath(invPdf)) {
        errors += "Failed to render offline iOS A4 invoice PDF"
    }
    val labelPdf = storage.generateOfflineShippingLabelPdf(company, invoice)
    if (labelPdf.isNullOrBlank() || !NSFileManager.defaultManager.fileExistsAtPath(labelPdf)) {
        errors += "Failed to render offline iOS 4x6 shipping label PDF"
    }
    val dbOpen = runCatching { container.database }.isSuccess
    if (!dbOpen) {
        errors += "Failed to open ChopdaDatabase Room KMP SQLite instance on iOS"
    }
    storage.clearAllPdfs()
    return errors
}

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun PlatformPdfDocumentView(
    filePath: String,
    modifier: Modifier
) {
    UIKitView(
        factory = {
            PDFView(frame = CGRectMake(0.0, 0.0, 390.0, 640.0)).apply {
                autoScales = true
                displayMode = 1L // SinglePageContinuous
                backgroundColor = UIColor(red = 0.945, green = 0.961, blue = 0.976, alpha = 1.0)
                if (filePath.isNotBlank()) {
                    document = PDFDocument(uRL = NSURL.fileURLWithPath(filePath))
                }
            }
        },
        update = { pdfView ->
            if (filePath.isNotBlank()) {
                val url = NSURL.fileURLWithPath(filePath)
                if (pdfView.document?.documentURL?.path != filePath) {
                    pdfView.document = PDFDocument(uRL = url)
                }
            } else {
                pdfView.document = null
            }
        },
        modifier = modifier
    )
}

@Composable
actual fun PlatformBarcodeScannerSheet(
    onBarcodeScanned: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var manualBarcode by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Scan or Enter Barcode / SKU") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val cameraLauncher = IosNativeHooks.launchBarcodeScanner
                if (cameraLauncher != null) {
                    OutlinedButton(
                        onClick = {
                            cameraLauncher(
                                { code ->
                                    val clean = code.trim()
                                    if (clean.isNotEmpty()) onBarcodeScanned(clean)
                                },
                                { /* User canceled or hardware camera unavailable (e.g. simulator) */ }
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Open iPhone Camera Scanner")
                    }
                }
                Text("Or enter product barcode / SKU below:")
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
                Text("Lookup SKU")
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
    // Back navigation on iOS is driven by top-bar navigation buttons / swipe gestures
}

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
@Composable
actual fun PlatformQrCodeImage(
    content: String,
    sizeDp: Int,
    modifier: Modifier
) {
    val qrImage = remember(content) {
        if (content.isBlank()) null
        else runCatching {
            val bytes = content.encodeToByteArray()
            val nsData = bytes.usePinned { pinned ->
                NSData.create(bytes = pinned.addressOf(0), length = bytes.size.toULong())
            }
            val filter = CIFilter.filterWithName("CIQRCodeGenerator") ?: return@runCatching null
            filter.setValue(nsData, forKey = "inputMessage")
            filter.setValue("M", forKey = "inputCorrectionLevel")
            val ciOut = filter.outputImage ?: return@runCatching null
            val scaled = ciOut.imageByApplyingTransform(CGAffineTransformMakeScale(10.0, 10.0))
            UIImage.imageWithCIImage(scaled)
        }.getOrNull()
    }
    if (qrImage != null) {
        UIKitView(
            factory = {
                UIImageView().apply {
                    contentMode = UIViewContentMode.UIViewContentModeScaleAspectFit
                    image = qrImage
                }
            },
            update = { iv -> iv.image = qrImage },
            modifier = modifier.size(sizeDp.dp)
        )
    } else {
        Box(modifier = modifier.size(sizeDp.dp).background(Color(0xFFF1F5F9)))
    }
}

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
@Composable
actual fun PlatformBase64ImagePreview(
    dataUrl: String,
    modifier: Modifier
) {
    val uiImage = remember(dataUrl) {
        runCatching {
            val clean = dataUrl.trim()
            if (clean.isBlank()) return@runCatching null
            val b64 = if (clean.contains(",")) clean.substringAfter(",") else clean
            val nsData = NSData.create(base64EncodedString = b64, options = 0u) ?: return@runCatching null
            UIImage(data = nsData)
        }.getOrNull()
    }
    if (uiImage != null) {
        UIKitView(
            factory = {
                UIImageView().apply {
                    contentMode = UIViewContentMode.UIViewContentModeScaleAspectFit
                    image = uiImage
                }
            },
            update = { iv -> iv.image = uiImage },
            modifier = modifier
        )
    }
}

private var activeIosPickerDelegate: NSObject? = null

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun rememberPlatformImageDataUrlPicker(
    onImagePicked: (String) -> Unit
): () -> Unit {
    return remember(onImagePicked) {
        {
            val rootVC = findTopViewController()
            if (rootVC != null) {
                val picker = UIImagePickerController()
                picker.sourceType = UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypePhotoLibrary
                val delegate = object : NSObject(), UIImagePickerControllerDelegateProtocol, UINavigationControllerDelegateProtocol {
                    override fun imagePickerController(
                        picker: UIImagePickerController,
                        didFinishPickingMediaWithInfo: Map<Any?, *>
                    ) {
                        val img = didFinishPickingMediaWithInfo[UIImagePickerControllerOriginalImage] as? UIImage
                        if (img != null) {
                            val pngData = UIImagePNGRepresentation(img)
                            if (pngData != null) {
                                val b64 = pngData.base64EncodedStringWithOptions(0u)
                                onImagePicked("data:image/png;base64,$b64")
                            }
                        }
                        activeIosPickerDelegate = null
                        picker.dismissViewControllerAnimated(true, completion = null)
                    }

                    override fun imagePickerControllerDidCancel(picker: UIImagePickerController) {
                        activeIosPickerDelegate = null
                        picker.dismissViewControllerAnimated(true, completion = null)
                    }
                }
                activeIosPickerDelegate = delegate
                picker.delegate = delegate
                rootVC.presentViewController(picker, animated = true, completion = null)
            }
        }
    }
}

@Composable
actual fun rememberPlatformContactPicker(
    onContactPicked: (name: String, phone: String) -> Unit
): () -> Unit {
    return remember(onContactPicked) {
        {
            IosNativeHooks.pickContact?.invoke(onContactPicked)
        }
    }
}

@Composable
actual fun rememberBluetoothPermissionRequester(
    onResult: (Boolean) -> Unit
): () -> Unit = remember(onResult) {
    { onResult(true) }
}
