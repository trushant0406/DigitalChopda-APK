package com.digitalchopda.app

import android.annotation.SuppressLint
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.fragment.app.FragmentActivity
import com.digitalchopda.app.core.document.PdfCacheUtils
import com.digitalchopda.app.core.network.InstantNetworkSyncMonitor
import com.digitalchopda.app.core.network.RealtimeEventSubscriber
import com.digitalchopda.app.core.sound.SoundEffectsManager
import com.digitalchopda.app.data.work.InvoiceSyncWorker
import com.digitalchopda.app.presentation.billing.BarcodeScannerDialog
import com.digitalchopda.shared.AndroidBasicShareLauncher
import com.digitalchopda.shared.AndroidContextHolder
import com.digitalchopda.shared.AndroidUiHooks
import com.digitalchopda.shared.BackgroundSyncTrigger
import com.digitalchopda.shared.BiometricAuthenticator
import com.digitalchopda.shared.ChopdaAppContainer
import com.digitalchopda.shared.FeedbackDriver
import com.digitalchopda.shared.PdfScratchStorage
import com.digitalchopda.shared.PrinterDeviceInfo
import com.digitalchopda.shared.SecureKeyValueStore
import com.digitalchopda.shared.SoundEffectsDriver
import com.digitalchopda.shared.ThermalPrinterDriver
import com.digitalchopda.shared.UpiLauncher
import com.digitalchopda.shared.core.designsystem.ThemeManager
import com.digitalchopda.shared.data.local.database.ChopdaDatabase
import com.digitalchopda.shared.data.local.entity.CreditNoteEntity
import com.digitalchopda.shared.data.local.entity.QuotationEntity
import com.digitalchopda.shared.domain.model.Company
import com.digitalchopda.shared.domain.model.Invoice
import com.digitalchopda.shared.domain.model.InvoiceStatus
import com.digitalchopda.shared.domain.model.LineItem
import com.digitalchopda.shared.domain.model.PaymentMode
import com.digitalchopda.shared.domain.model.Purchase
import com.digitalchopda.shared.domain.model.SyncStatus
import com.digitalchopda.shared.network.ApiOrderDto
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.lang.ref.WeakReference
import java.util.UUID

internal object AndroidActivityHolder {
    @Volatile
    var currentActivity: WeakReference<FragmentActivity>? = null
}

fun createAndroidSharedContainer(app: DigitalChopdaApplication): ChopdaAppContainer {
    AndroidContextHolder.applicationContext = app.applicationContext
    val kvStore = AndroidSharedKeyValueStore(app)
    ThemeManager.init(kvStore)

    AndroidUiHooks.barcodeScannerContent = { onBarcodeScanned, onDismiss ->
        BarcodeScannerDialog(
            onDismiss = onDismiss,
            onBarcodeScanned = onBarcodeScanned
        )
    }

    val syncTrigger = AndroidSharedSyncTrigger(app)
    com.digitalchopda.shared.network.InstantNetworkSyncMonitor.onManualSyncRequested = {
        syncTrigger.triggerImmediateSync()
    }

    val bridgeScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    bridgeScope.launch {
        InstantNetworkSyncMonitor.isOnline.collect { online ->
            com.digitalchopda.shared.network.InstantNetworkSyncMonitor.setOnline(online)
        }
    }
    bridgeScope.launch {
        InstantNetworkSyncMonitor.isSyncing.collect { syncing ->
            com.digitalchopda.shared.network.InstantNetworkSyncMonitor.setSyncing(syncing)
        }
    }

    return ChopdaAppContainer(
        keyValueStore = kvStore,
        biometricAuthenticator = AndroidSharedBiometricAuthenticator(app),
        upiLauncher = AndroidSharedUpiLauncher(app),
        shareLauncher = AndroidBasicShareLauncher(app),
        pdfStorage = AndroidSharedPdfStorage(app),
        feedbackDriver = AndroidSharedFeedbackDriver(app),
        soundEffectsDriver = AndroidSharedSoundEffectsDriver(),
        thermalPrinterDriver = AndroidSharedThermalPrinterDriver(app),
        syncTrigger = syncTrigger,
        voiceRecorderDriver = com.digitalchopda.shared.AndroidVoiceRecorderDriver(app),
        database = ChopdaDatabase.getInstance(),
        defaultBaseUrl = BuildConfig.BASE_URL,
        appVersionNameValue = BuildConfig.VERSION_NAME,
        appVersionCodeValue = BuildConfig.VERSION_CODE,
        isDebug = BuildConfig.DEBUG,
        distributionChannel = BuildConfig.DISTRIBUTION_CHANNEL
    )
}

private class AndroidSharedKeyValueStore(
    private val app: DigitalChopdaApplication
) : SecureKeyValueStore {
    private val prefs = app.getSharedPreferences("chopda_shared_kv", Context.MODE_PRIVATE)
    private val vaultKeys = setOf(
        "access_token",
        "refresh_token",
        "user_id",
        "mobile",
        "user_role",
        "active_business_id",
        "is_logged_in"
    )

    override fun getString(key: String): String? {
        if (key in vaultKeys) {
            if (prefs.contains(key)) {
                prefs.edit().remove(key).apply()
            }
            return when (key) {
                "access_token" -> app.tokenStorage.getAccessToken().ifBlank { null }
                "refresh_token" -> app.tokenStorage.getRefreshToken().ifBlank { null }
                "user_id" -> app.tokenStorage.getUserId().ifBlank { null }
                "mobile" -> app.tokenStorage.getMobile().ifBlank { null }
                "user_role" -> app.tokenStorage.getUserRole().ifBlank { null }
                "active_business_id" -> app.tokenStorage.getActiveCompanyId().takeIf { it > 0L }?.toString()
                "is_logged_in" -> if (app.tokenStorage.isLoggedIn()) "true" else "false"
                else -> null
            }
        }
        val savedUrl = prefs.getString(key, null)
        if (savedUrl != null) {
            if (key == "server_base_url" && BuildConfig.DEBUG && (savedUrl.contains("app.digitalchopda.in") || savedUrl.contains("api.digitalchopda.in"))) {
                return app.tokenStorage.getBaseUrl()
            }
            return savedUrl
        }
        return when (key) {
            "server_base_url" -> app.tokenStorage.getBaseUrl()
            "biometric_enabled" -> app.biometricAuthManager.isBiometricEnabled.value.toString()
            else -> null
        }
    }

    override fun putString(key: String, value: String) {
        if (key in vaultKeys) {
            if (prefs.contains(key)) {
                prefs.edit().remove(key).apply()
            }
            when (key) {
                "access_token" -> app.tokenStorage.setAccessToken(value)
                "refresh_token" -> app.tokenStorage.setRefreshToken(value)
                "user_id" -> app.tokenStorage.updateUserId(value)
                "mobile" -> app.tokenStorage.updateMobile(value)
                "user_role" -> app.tokenStorage.updateUserRole(value)
                "active_business_id" -> value.toLongOrNull()?.let { app.tokenStorage.setActiveCompanyId(it) }
                "is_logged_in" -> {
                    val loggedIn = value == "true"
                    if (loggedIn) app.tokenStorage.setLoggedIn(true) else app.tokenStorage.clearTokens()
                }
            }
            return
        }
        prefs.edit().putString(key, value).apply()
        when (key) {
            "server_base_url" -> app.tokenStorage.setBaseUrl(value)
            "biometric_enabled" -> app.biometricAuthManager.setBiometricEnabled(value == "true")
        }
    }

    override fun remove(key: String) {
        prefs.edit().remove(key).apply()
        when (key) {
            "access_token", "refresh_token" -> app.tokenStorage.clearTokens()
            "user_id" -> app.tokenStorage.updateUserId("")
            "mobile" -> app.tokenStorage.updateMobile("")
            "user_role" -> app.tokenStorage.updateUserRole("")
            "active_business_id" -> app.tokenStorage.setActiveCompanyId(0L)
        }
    }

    override fun clear() {
        prefs.edit().clear().apply()
        app.tokenStorage.clear()
    }
}

private class AndroidSharedBiometricAuthenticator(
    private val app: DigitalChopdaApplication
) : BiometricAuthenticator {
    override fun isAvailable(): Boolean = app.biometricAuthManager.canAuthenticate()

    override fun authenticate(title: String, subtitle: String, onResult: (Boolean) -> Unit) {
        val activity = AndroidActivityHolder.currentActivity?.get()
        if (activity == null) {
            // Fail closed: never bypass biometric/device-credential verification when Activity is unavailable.
            onResult(false)
            return
        }
        app.biometricAuthManager.authenticate(
            activity = activity,
            title = title,
            subtitle = subtitle,
            onSuccess = { onResult(true) },
            onError = { onResult(false) }
        )
    }
}

private class AndroidSharedUpiLauncher(private val context: Context) : UpiLauncher {
    override fun launchUpi(upiUri: String): Boolean {
        return try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(upiUri)).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            })
            true
        } catch (_: Exception) {
            false
        }
    }
}

private class AndroidSharedFeedbackDriver(private val app: DigitalChopdaApplication) : FeedbackDriver {
    private val mainHandler = Handler(Looper.getMainLooper())

    override fun showToast(message: String, isError: Boolean) {
        if (!isError || message.isBlank()) return
        mainHandler.post {
            if (!app.emitToast(message, isError = true)) {
                Toast.makeText(
                    app,
                    message,
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}

private class AndroidSharedSoundEffectsDriver : SoundEffectsDriver {
    override fun playSuccess() = SoundEffectsManager.playInvoiceCreatedSound()

    override fun playAlert() = SoundEffectsManager.playQuickChirp()
}

private class AndroidSharedSyncTrigger(private val context: Context) : BackgroundSyncTrigger {
    override fun triggerImmediateSync() {
        InvoiceSyncWorker.enqueueImmediateSync(context)
    }

    override fun restartSseForCompany(companyId: Long) {
        RealtimeEventSubscriber.restartForCompany(context, companyId)
    }
}

private class AndroidSharedThermalPrinterDriver(
    private val app: DigitalChopdaApplication
) : ThermalPrinterDriver {
    private val sppUuid: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
    private val prefs = app.getSharedPreferences("chopda_printer_prefs", Context.MODE_PRIVATE)

    override fun getLastPrinterAddress(): String? = app.printerManager.getLastPrinterAddress()

    override fun saveLastPrinterAddress(address: String) = app.printerManager.saveLastPrinterAddress(address)

    override fun getRollWidthMm(): Int = prefs.getInt("roll_width_mm", 58)

    override fun setRollWidthMm(widthMm: Int) {
        prefs.edit().putInt("roll_width_mm", widthMm).apply()
    }

    override fun hasPermission(): Boolean = app.printerManager.hasBluetoothPermission()

    override fun getAvailablePrinters(): List<PrinterDeviceInfo> =
        app.printerManager.getPairedPrinters().map { (name, address) ->
            PrinterDeviceInfo(name = name, address = address, transport = "SPP")
        }

    override suspend fun printRawEscPos(deviceAddress: String?, bytes: ByteArray): Result<Boolean> =
        app.printerManager.printRawEscPos(deviceAddress = deviceAddress, bytes = bytes)

    override suspend fun printInvoiceReceipt(
        deviceAddress: String?,
        company: Company,
        invoice: Invoice,
        widthMm: Int
    ): Result<Boolean> = app.printerManager.printInvoiceReceipt(
        deviceAddress = deviceAddress,
        company = company,
        invoice = invoice,
        widthMm = widthMm
    )

    override suspend fun printTestReceipt(company: Company, widthMm: Int): Result<Boolean> =
        app.printerManager.printTestReceipt(company, widthMm)
}

private class AndroidSharedPdfStorage(
    private val app: DigitalChopdaApplication
) : PdfScratchStorage {
    override fun writeTempPdf(subDir: String, filename: String, bytes: ByteArray): String? {
        if (bytes.size < 64) return null
        val target = File(PdfCacheUtils.getScratchDir(app, subDir), PdfCacheUtils.sanitizeFilename(filename))
        target.writeBytes(bytes)
        PdfCacheUtils.pruneIfNeeded(app)
        return target.absolutePath
    }

    override fun saveExportBytes(
        subDir: String,
        filename: String,
        mimeType: String,
        bytes: ByteArray,
        shareImmediately: Boolean
    ): String? {
        if (bytes.isEmpty()) return null
        val target = File(PdfCacheUtils.getScratchDir(app, subDir), PdfCacheUtils.sanitizeFilename(filename))
        target.writeBytes(bytes)
        PdfCacheUtils.pruneIfNeeded(app)
        if (shareImmediately) {
            AndroidBasicShareLauncher(app).shareFile(target.absolutePath, mimeType, filename)
        }
        return target.absolutePath
    }

    override fun generateOfflineInvoicePdf(company: Company, order: ApiOrderDto, template: String): String? {
        val items = order.items.orEmpty().map {
            LineItem(
                sku = it.hsnCode.orEmpty(),
                title = it.productName,
                unitPrice = it.unitPrice,
                quantity = it.quantity,
                gstRatePercent = it.gstRate ?: 0.0,
                discountPercent = it.discountPercent ?: 0.0,
                discountAmount = it.discountAmount ?: 0.0,
                unit = it.unit ?: "PCS"
            )
        }
        val grand = order.grandTotal ?: order.totalAmount ?: 0.0
        val tax = order.taxAmount ?: 0.0
        val isInter = order.taxMode.equals("interstate", ignoreCase = true) || order.taxMode.equals("igst", ignoreCase = true)
        val paid = order.receivedAmount ?: 0.0
        val mappedStatus = when (order.paymentStatus?.trim()?.lowercase()) {
            "paid" -> com.digitalchopda.shared.domain.model.InvoiceStatus.PAID
            "partially_paid", "partial" -> com.digitalchopda.shared.domain.model.InvoiceStatus.PARTIAL
            else -> com.digitalchopda.shared.domain.model.InvoiceStatus.UNPAID
        }
        val mappedMode = when (order.paymentMethod?.trim()?.lowercase()) {
            "upi" -> com.digitalchopda.shared.domain.model.PaymentMode.UPI
            "bank", "bank_transfer", "neft", "rtgs", "imps", "cheque", "card" -> com.digitalchopda.shared.domain.model.PaymentMode.BANK
            else -> com.digitalchopda.shared.domain.model.PaymentMode.CASH
        }
        val invoice = Invoice(
            id = order.id,
            companyId = company.id,
            invoiceNumber = order.invoiceNumber ?: order.orderNumber ?: "INV-${order.id}",
            customerName = order.customerName ?: order.name ?: "Customer",
            customerPhone = order.customerPhone ?: order.phone ?: "",
            items = items,
            subtotal = grand - tax,
            cgst = if (isInter) 0.0 else tax / 2.0,
            sgst = if (isInter) 0.0 else tax / 2.0,
            igst = if (isInter) tax else 0.0,
            roundOff = order.roundOff ?: 0.0,
            grandTotal = grand,
            paidAmount = paid,
            balanceDue = order.balanceDue ?: (grand - paid).coerceAtLeast(0.0),
            status = mappedStatus,
            paymentMode = mappedMode,
            customerGstin = order.gstin.orEmpty(),
            invoiceDate = order.invoiceDate,
            billingAddress = order.billingAddress,
            shippingAddress = order.deliveryAddress,
            discountType = order.discountType ?: "none",
            discountAmount = order.discountAmount ?: 0.0
        )
        return app.pdfGenerator.generateInvoicePdf(company, invoice, template).absolutePath
    }

    override fun generateOfflineInvoicePdf(company: Company, invoice: Invoice, template: String): String? =
        app.pdfGenerator.generateInvoicePdf(company, invoice, template).absolutePath

    override fun generateOfflineQuotationPdf(
        company: Company,
        quotation: QuotationEntity,
        items: List<LineItem>,
        template: String
    ): String? =
        app.pdfGenerator.generateQuotationPdf(
            company = company,
            quotation = quotation,
            items = items,
            template = template
        ).absolutePath

    override fun generateOfflineCreditNotePdf(
        company: Company,
        creditNote: CreditNoteEntity,
        items: List<LineItem>,
        template: String
    ): String? =
        app.pdfGenerator.generateCreditNotePdf(
            company = company,
            creditNote = creditNote,
            items = items,
            template = template
        ).absolutePath

    override fun generateOfflinePurchasePdf(
        company: Company,
        purchase: Purchase,
        supplierName: String,
        supplierPhone: String
    ): String? {
        val rawTotal = purchase.subtotal + purchase.taxAmount
        val calcRoundOff = kotlin.math.round((purchase.grandTotal - rawTotal) * 100.0) / 100.0
        val mappedStatus = when (purchase.paymentStatus.trim().lowercase()) {
            "paid" -> com.digitalchopda.shared.domain.model.InvoiceStatus.PAID
            "partially_paid", "partial" -> com.digitalchopda.shared.domain.model.InvoiceStatus.PARTIAL
            else -> com.digitalchopda.shared.domain.model.InvoiceStatus.UNPAID
        }
        val mappedMode = when (purchase.paymentMethod.trim().lowercase()) {
            "upi" -> com.digitalchopda.shared.domain.model.PaymentMode.UPI
            "bank", "bank_transfer", "neft", "rtgs", "imps", "cheque", "card" -> com.digitalchopda.shared.domain.model.PaymentMode.BANK
            else -> com.digitalchopda.shared.domain.model.PaymentMode.CASH
        }
        val supplierStateCode = com.digitalchopda.shared.core.network.GstUtils.resolveStateCode(
            gstin = purchase.supplierGstin.ifBlank { null },
            stateName = purchase.supplierState.ifBlank { null }
        )
        val isInterState = supplierStateCode != null &&
            company.stateCode.isNotBlank() &&
            supplierStateCode != company.stateCode
        val invoiceLike = Invoice(
            id = purchase.id,
            companyId = purchase.companyId,
            invoiceNumber = purchase.purchaseNumber.ifBlank { purchase.supplierInvoiceNo },
            customerName = supplierName.ifBlank { "Supplier" },
            customerPhone = supplierPhone,
            customerGstin = purchase.supplierGstin,
            items = purchase.items.map {
                LineItem(
                    sku = it.hsnCode.orEmpty(),
                    title = it.productName,
                    quantity = it.quantity,
                    unitPrice = it.unitPrice,
                    gstRatePercent = it.gstRate
                )
            },
            subtotal = purchase.subtotal,
            cgst = if (isInterState) 0.0 else purchase.taxAmount / 2.0,
            sgst = if (isInterState) 0.0 else purchase.taxAmount / 2.0,
            igst = if (isInterState) purchase.taxAmount else 0.0,
            roundOff = calcRoundOff,
            grandTotal = purchase.grandTotal,
            status = mappedStatus,
            paymentMode = mappedMode,
            paidAmount = purchase.paidAmount,
            createdAt = purchase.purchaseDate
        )
        return app.pdfGenerator.generateInvoicePdf(
            company = company,
            invoice = invoiceLike,
            documentTitle = "PURCHASE BILL",
            numberLabel = "Bill #",
            partyLabel = "SUPPLIER:"
        ).absolutePath
    }

    override fun generateOfflineReceiptPdf(
        company: Company,
        receiptNumber: String,
        customerName: String,
        customerPhone: String,
        amount: Double,
        paymentMode: String,
        referenceNo: String,
        notes: String,
        createdAt: Long
    ): String? =
        app.pdfGenerator.generatePaymentReceiptPdf(
            company = company,
            receiptNumber = receiptNumber.ifBlank { "RECEIPT" },
            customerName = customerName.ifBlank { "Customer" },
            customerPhone = customerPhone,
            amount = amount,
            paymentMode = paymentMode.ifBlank { "CASH" },
            referenceNo = referenceNo,
            notes = notes,
            createdAt = if (createdAt > 0L) createdAt else System.currentTimeMillis()
        ).absolutePath

    override fun generateOfflineShippingLabelPdf(company: Company, invoice: Invoice): String? =
        app.pdfGenerator.generateShippingLabelPdf(company, invoice).absolutePath

    override fun invalidateCachedPdf(subDir: String, filename: String) {
        val target = File(PdfCacheUtils.getScratchDir(app, subDir), PdfCacheUtils.sanitizeFilename(filename))
        if (target.exists()) target.delete()
    }

    override fun clearAllPdfs() = PdfCacheUtils.clearAllCachedPdfs(app)
}
