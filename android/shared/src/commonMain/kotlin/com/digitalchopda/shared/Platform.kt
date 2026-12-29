package com.digitalchopda.shared

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.room.RoomDatabase
import com.digitalchopda.shared.data.local.database.ChopdaDatabase
import com.digitalchopda.shared.data.local.entity.CreditNoteEntity
import com.digitalchopda.shared.data.local.entity.QuotationEntity
import com.digitalchopda.shared.domain.model.Company
import com.digitalchopda.shared.domain.model.Invoice
import com.digitalchopda.shared.domain.model.LineItem
import com.digitalchopda.shared.domain.model.Purchase
import com.digitalchopda.shared.network.ApiOrderDto

expect fun getPlatformName(): String

expect fun getDevicePlatformKey(): String

expect fun currentEpochMillis(): Long

expect fun generateUuid(): String

expect fun platformUrlEncode(value: String): String

expect fun platformUrlDecode(value: String): String

expect fun platformFormatDecimal(value: Double, decimals: Int = 2): String

expect fun platformFormatDate(timestampMs: Long, pattern: String, utc: Boolean = false): String

expect fun platformParseIsoMillis(dateStr: String?): Long

expect fun platformMonthWindow(monthsAgo: Int): Pair<Long, Long>

expect fun platformDayWindow(daysAgo: Int): Pair<Long, Long>

expect fun platformCurrentHourOfDay(): Int

expect fun platformFyStartMillis(): Long

expect fun platformQuarterFyBadge(): String

expect fun getScreenWidthDp(): Int

expect fun appVersionName(): String

expect fun appVersionCode(): Int

expect fun isDebugBuild(): Boolean

expect fun deviceUniqueId(): String

expect fun firstGraphemeUppercase(text: String): String

expect fun platformLog(level: String, tag: String, message: String)

expect fun createChopdaDatabaseBuilder(): RoomDatabase.Builder<ChopdaDatabase>

interface SecureKeyValueStore {
    fun getString(key: String): String?
    fun putString(key: String, value: String)
    fun remove(key: String)
    fun clear()
}

interface BiometricAuthenticator {
    fun isAvailable(): Boolean
    fun authenticate(title: String, subtitle: String, onResult: (Boolean) -> Unit)
}

interface UpiLauncher {
    fun launchUpi(upiUri: String): Boolean
}

interface ShareLauncher {
    fun shareText(text: String, title: String = "Share")
    fun shareFile(
        filePath: String,
        mimeType: String,
        title: String = "Share",
        caption: String = "",
        recipientPhone: String = "",
        preferWhatsApp: Boolean = false
    )
    fun openWhatsApp(phoneNumber: String, message: String): Boolean = false
    fun openDialer(phoneNumber: String): Boolean = false
    fun copyToClipboard(label: String, text: String) {}
    fun openUrl(url: String): Boolean = false
}

interface PdfScratchStorage {
    fun writeTempPdf(subDir: String, filename: String, bytes: ByteArray): String?
    fun generateOfflineInvoicePdf(company: Company, order: ApiOrderDto, template: String): String?
    fun generateOfflineInvoicePdf(company: Company, invoice: Invoice, template: String = company.invoiceTemplate): String? = null
    fun generateOfflineQuotationPdf(company: Company, quotation: QuotationEntity, items: List<LineItem>, template: String = company.invoiceTemplate): String? = null
    fun generateOfflineCreditNotePdf(company: Company, creditNote: CreditNoteEntity, items: List<LineItem>, template: String = company.invoiceTemplate): String? = null
    fun generateOfflinePurchasePdf(company: Company, purchase: Purchase, supplierName: String = "Supplier", supplierPhone: String = ""): String? = null
    fun generateOfflineReceiptPdf(
        company: Company,
        receiptNumber: String,
        customerName: String,
        customerPhone: String,
        amount: Double,
        paymentMode: String,
        referenceNo: String = "",
        notes: String = "",
        createdAt: Long = 0L
    ): String? = null
    fun generateOfflineShippingLabelPdf(company: Company, invoice: Invoice): String? =
        generateOfflineInvoicePdf(company, invoice)
    fun invalidateCachedPdf(subDir: String, filename: String) {}
    fun clearAllPdfs()
    fun saveExportBytes(subDir: String, filename: String, mimeType: String, bytes: ByteArray, shareImmediately: Boolean = true): String? =
        writeTempPdf(subDir, filename, bytes)
    fun saveExportText(subDir: String, filename: String, mimeType: String, content: String, shareImmediately: Boolean = true): String? =
        saveExportBytes(subDir, filename, mimeType, content.encodeToByteArray(), shareImmediately)
}

interface FeedbackDriver {
    fun showToast(message: String, isError: Boolean = false)
}

interface SoundEffectsDriver {
    fun playSuccess()
    fun playAlert()
}

data class PrinterDeviceInfo(
    val name: String,
    val address: String,
    val transport: String = "BLE" // BLE, SPP, LAN
)

interface ThermalPrinterDriver {
    fun getLastPrinterAddress(): String? = null
    fun saveLastPrinterAddress(address: String) {}
    fun getRollWidthMm(): Int = 58
    fun setRollWidthMm(widthMm: Int) {}
    fun hasPermission(): Boolean = true
    fun getAvailablePrinters(): List<PrinterDeviceInfo> = emptyList()
    suspend fun printRawEscPos(deviceAddress: String?, bytes: ByteArray): Result<Boolean>
    suspend fun printInvoiceReceipt(deviceAddress: String?, company: Company, invoice: Invoice, widthMm: Int = 58): Result<Boolean>
    suspend fun printTestReceipt(company: Company, widthMm: Int = 58): Result<Boolean> =
        printRawEscPos(getLastPrinterAddress(), ByteArray(0))
    fun unsupportedNotice(): String? = null
}

@Composable
expect fun rememberBluetoothPermissionRequester(
    onResult: (Boolean) -> Unit
): () -> Unit

@Composable
expect fun rememberAudioPermissionRequester(
    onResult: (Boolean) -> Unit
): () -> Unit

data class ScanPickedFile(
    val bytes: ByteArray,
    val mimeType: String,
    val fileName: String,
    val previewDataUrl: String? = null
)

@Composable
expect fun rememberPlatformScanCameraPicker(
    onFilePicked: (ScanPickedFile) -> Unit,
    onError: (String) -> Unit = {}
): () -> Unit

@Composable
expect fun rememberPlatformScanFilePicker(
    allowPdf: Boolean = true,
    onFilePicked: (ScanPickedFile) -> Unit,
    onError: (String) -> Unit = {}
): () -> Unit

data class VoiceRecordingResult(
    val bytes: ByteArray,
    val mimeType: String,
    val fileName: String,
    val durationSec: Double,
    val peakLevel: Float
)

interface VoiceRecorderDriver {
    val amplitudeFlow: kotlinx.coroutines.flow.StateFlow<Float>
    val elapsedSecFlow: kotlinx.coroutines.flow.StateFlow<Int>
    val autoStopEvents: kotlinx.coroutines.flow.Flow<Unit>
    fun hasPermission(): Boolean = false
    fun setAutoStopOnSilence(enabled: Boolean) {}
    fun startRecording(maxDurationSec: Int = 28): Result<Unit> =
        Result.failure(UnsupportedOperationException("Voice recording is not yet available on this platform."))
    fun stopRecording(): VoiceRecordingResult? = null
    fun cancelRecording() {}
}

object NoOpVoiceRecorderDriver : VoiceRecorderDriver {
    private val _amp = kotlinx.coroutines.flow.MutableStateFlow(0f)
    private val _elapsed = kotlinx.coroutines.flow.MutableStateFlow(0)
    private val _autoStop = kotlinx.coroutines.flow.MutableSharedFlow<Unit>()
    override val amplitudeFlow: kotlinx.coroutines.flow.StateFlow<Float> = _amp
    override val elapsedSecFlow: kotlinx.coroutines.flow.StateFlow<Int> = _elapsed
    override val autoStopEvents: kotlinx.coroutines.flow.Flow<Unit> = _autoStop
}

interface BackgroundSyncTrigger {
    fun triggerImmediateSync() {}
    fun restartSseForCompany(companyId: Long) {}
}

@Composable
expect fun PlatformPdfDocumentView(
    filePath: String,
    modifier: Modifier = Modifier
)

@Composable
expect fun PlatformBarcodeScannerSheet(
    onBarcodeScanned: (String) -> Unit,
    onDismiss: () -> Unit
)

@Composable
expect fun PlatformBackHandler(
    enabled: Boolean = true,
    onBack: () -> Unit
)

@Composable
expect fun PlatformQrCodeImage(
    content: String,
    sizeDp: Int = 180,
    modifier: Modifier = Modifier
)

@Composable
expect fun PlatformBase64ImagePreview(
    dataUrl: String,
    modifier: Modifier = Modifier
)

@Composable
expect fun rememberPlatformImageDataUrlPicker(
    onImagePicked: (String) -> Unit
): () -> Unit

@Composable
expect fun rememberPlatformContactPicker(
    onContactPicked: (name: String, phone: String) -> Unit
): () -> Unit
