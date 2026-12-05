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

    override fun getString(key: String): String? {
        prefs.getString(key, null)?.let { return it }
        return when (key) {
            "access_token" -> app.tokenStorage.getAccessToken().ifBlank { null }
            "refresh_token" -> app.tokenStorage.getRefreshToken().ifBlank { null }
            "user_id" -> app.tokenStorage.getUserId().ifBlank { null }
            "user_role" -> app.tokenStorage.getUserRole().ifBlank { null }
            "active_business_id" -> app.tokenStorage.getActiveCompanyId().takeIf { it > 0L }?.toString()
            "is_logged_in" -> if (app.tokenStorage.isLoggedIn()) "true" else "false"
            "server_base_url" -> app.tokenStorage.getBaseUrl()
            "biometric_enabled" -> app.biometricAuthManager.isBiometricEnabled.value.toString()
            else -> null
        }
    }

    override fun putString(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
        when (key) {
            "access_token" -> {
                val refresh = getString("refresh_token").orEmpty()
                app.tokenStorage.saveTokens(value, refresh)
            }
            "refresh_token" -> {
                val access = getString("access_token").orEmpty()
                app.tokenStorage.saveTokens(access, value)
            }
            "active_business_id" -> value.toLongOrNull()?.let { app.tokenStorage.setActiveCompanyId(it) }
            "user_role" -> app.tokenStorage.updateUserRole(value)
            "server_base_url" -> app.tokenStorage.setBaseUrl(value)
            "biometric_enabled" -> app.biometricAuthManager.setBiometricEnabled(value == "true")
            "is_logged_in" -> if (value == "false") app.tokenStorage.clearTokens()
        }
    }

    override fun remove(key: String) {
        prefs.edit().remove(key).apply()
        if (key == "access_token" || key == "refresh_token") {
            app.tokenStorage.clearTokens()
        }
    }

    override fun clear() {
        prefs.edit().clear().commit()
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
            onResult(!isAvailable())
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

private class AndroidSharedFeedbackDriver(private val context: Context) : FeedbackDriver {
    private val mainHandler = Handler(Looper.getMainLooper())

    override fun showToast(message: String, isError: Boolean) {
        mainHandler.post {
            Toast.makeText(
                context,
                message,
                if (isError) Toast.LENGTH_LONG else Toast.LENGTH_SHORT
            ).show()
        }
    }
}

private class AndroidSharedSoundEffectsDriver : SoundEffectsDriver {
    override fun playSuccess() = SoundEffectsManager.playInvoiceCreatedSound()

    override fun playAlert() = SoundEffectsManager.playQuickChirp()

    override fun announceInvoiceCreated(invoiceNumber: String, grandTotal: Double) {
        SoundEffectsManager.announceInvoiceCreated(invoiceNumber, grandTotal)
    }

    override fun announcePaymentReceived(amount: Double, customerName: String, isHindi: Boolean) {
        SoundEffectsManager.announcePaymentReceived(amount, customerName, isHindi)
    }
}

private class AndroidSharedSyncTrigger(private val context: Context) : BackgroundSyncTrigger {
    override fun triggerImmediateSync() {
        InvoiceSyncWorker.enqueueImmediateSync(context)
    }

    override fun restartSseForCompany(companyId: Long) {
        RealtimeEventSubscriber.start(context)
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

    @SuppressLint("MissingPermission")
    override suspend fun printRawEscPos(deviceAddress: String?, bytes: ByteArray): Result<Boolean> =
        withContext(Dispatchers.IO) {
            try {
                if (!hasPermission()) {
                    return@withContext Result.failure(IllegalStateException("Grant Nearby Devices (Bluetooth) permission to print"))
                }
                val bm = app.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
                val adapter = bm?.adapter ?: return@withContext Result.failure(IllegalStateException("Bluetooth hardware unavailable"))
                val target = deviceAddress?.ifBlank { null }
                    ?: getLastPrinterAddress()
                    ?: adapter.bondedDevices.firstOrNull()?.address
                    ?: return@withContext Result.failure(IllegalStateException("No paired Bluetooth printer found"))
                saveLastPrinterAddress(target)
                val device = adapter.getRemoteDevice(target)
                device.createRfcommSocketToServiceRecord(sppUuid).use { socket ->
                    socket.connect()
                    socket.outputStream.use { os ->
                        os.write(bytes)
                        os.flush()
                    }
                }
                Result.success(true)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    override suspend fun printInvoiceReceipt(
        deviceAddress: String?,
        company: Company,
        invoice: Invoice,
        widthMm: Int
    ): Result<Boolean> = app.printerManager.printInvoiceReceipt(
        deviceAddress = deviceAddress,
        company = company.toAppModel(),
        invoice = invoice.toAppModel(),
        widthMm = widthMm
    )

    override suspend fun printTestReceipt(company: Company, widthMm: Int): Result<Boolean> =
        app.printerManager.printTestReceipt(company.toAppModel(), widthMm)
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
        if (shareImmediately) {
            AndroidBasicShareLauncher(app).shareFile(target.absolutePath, mimeType, filename)
        }
        return target.absolutePath
    }

    override fun generateOfflineInvoicePdf(company: Company, order: ApiOrderDto, template: String): String? {
        val items = order.items.orEmpty().map {
            LineItem(
                title = it.productName,
                quantity = it.quantity,
                unitPrice = it.unitPrice,
                gstRatePercent = it.gstRate ?: 0.0,
                unit = it.unit ?: "PCS"
            )
        }
        val grand = order.grandTotal ?: order.totalAmount ?: 0.0
        val tax = order.taxAmount ?: 0.0
        val isInter = order.taxMode.equals("interstate", ignoreCase = true) || order.taxMode.equals("igst", ignoreCase = true)
        val paid = order.receivedAmount ?: 0.0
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
            balanceDue = order.balanceDue ?: (grand - paid).coerceAtLeast(0.0)
        )
        return app.pdfGenerator.generateInvoicePdf(company.toAppModel(), invoice.toAppModel(), template).absolutePath
    }

    override fun generateOfflineInvoicePdf(company: Company, invoice: Invoice, template: String): String? =
        app.pdfGenerator.generateInvoicePdf(company.toAppModel(), invoice.toAppModel(), template).absolutePath

    override fun generateOfflineQuotationPdf(
        company: Company,
        quotation: QuotationEntity,
        items: List<LineItem>,
        template: String
    ): String? =
        app.pdfGenerator.generateQuotationPdf(
            company = company.toAppModel(),
            quotation = quotation.toAppEntity(),
            items = items.map { it.toAppModel() }
        ).absolutePath

    override fun generateOfflineCreditNotePdf(
        company: Company,
        creditNote: CreditNoteEntity,
        items: List<LineItem>,
        template: String
    ): String? =
        app.pdfGenerator.generateCreditNotePdf(
            company = company.toAppModel(),
            creditNote = creditNote.toAppEntity(),
            items = items.map { it.toAppModel() }
        ).absolutePath

    override fun generateOfflinePurchasePdf(
        company: Company,
        purchase: Purchase,
        supplierName: String,
        supplierPhone: String
    ): String? {
        val invoiceLike = Invoice(
            id = purchase.id,
            companyId = purchase.companyId,
            invoiceNumber = purchase.purchaseNumber,
            customerName = supplierName,
            customerPhone = supplierPhone,
            items = purchase.items.map {
                LineItem(
                    title = it.productName,
                    quantity = it.quantity,
                    unitPrice = it.unitPrice,
                    gstRatePercent = it.gstRate
                )
            },
            subtotal = purchase.subtotal,
            cgst = purchase.taxAmount / 2.0,
            sgst = purchase.taxAmount / 2.0,
            igst = 0.0,
            roundOff = 0.0,
            grandTotal = purchase.grandTotal
        )
        return app.pdfGenerator.generateInvoicePdf(company.toAppModel(), invoiceLike.toAppModel()).absolutePath
    }

    override fun generateOfflineShippingLabelPdf(company: Company, invoice: Invoice): String? =
        app.pdfGenerator.generateShippingLabelPdf(company.toAppModel(), invoice.toAppModel()).absolutePath

    override fun invalidateCachedPdf(subDir: String, filename: String) {
        val target = File(PdfCacheUtils.getScratchDir(app, subDir), PdfCacheUtils.sanitizeFilename(filename))
        if (target.exists()) target.delete()
    }

    override fun clearAllPdfs() = PdfCacheUtils.clearAllCachedPdfs(app)
}

private fun Company.toAppModel() = com.digitalchopda.app.domain.model.Company(
    id = id,
    firmName = firmName,
    ownerName = ownerName,
    gstin = gstin,
    phone = phone,
    address = address,
    stateCode = stateCode,
    financialYear = financialYear,
    invoicePrefix = invoicePrefix,
    currencySymbol = currencySymbol,
    isActive = isActive,
    upiVpa = upiVpa,
    bankName = bankName,
    bankAccountNo = bankAccountNo,
    bankIfsc = bankIfsc,
    bankBranch = bankBranch,
    whatsappBotEnabled = whatsappBotEnabled,
    autoRoundOff = autoRoundOff,
    plan = plan,
    isExpired = isExpired,
    invoiceTemplate = invoiceTemplate,
    quotationTemplate = quotationTemplate,
    creditNoteTemplate = creditNoteTemplate,
    showHsnOnInvoice = showHsnOnInvoice,
    showDescOnInvoice = showDescOnInvoice,
    showDiscountOnInvoice = showDiscountOnInvoice,
    showPreviousBalance = showPreviousBalance,
    showMobileOnInvoice = showMobileOnInvoice,
    showUpiQrOnInvoice = showUpiQrOnInvoice,
    defaultDueDays = defaultDueDays,
    negativeStockPolicy = negativeStockPolicy,
    invoiceNextNumber = invoiceNextNumber,
    invoicePadding = invoicePadding,
    receiptPrefix = receiptPrefix,
    receiptNextNumber = receiptNextNumber,
    termsAndConditions = termsAndConditions,
    invoiceNotes = invoiceNotes,
    signatureImage = signatureImage,
    logoImage = logoImage,
    printerPaper = printerPaper,
    thermalLayout = thermalLayout,
    createdAt = createdAt
)

private fun LineItem.toAppModel() = com.digitalchopda.app.domain.model.LineItem(
    itemId = itemId,
    sku = sku,
    title = title,
    unitPrice = unitPrice,
    quantity = quantity,
    gstRatePercent = gstRatePercent,
    isTaxIncluded = isTaxIncluded,
    discountPercent = discountPercent,
    discountAmount = discountAmount,
    unit = unit
)

private fun Invoice.toAppModel() = com.digitalchopda.app.domain.model.Invoice(
    id = id,
    companyId = companyId,
    invoiceNumber = invoiceNumber,
    customerName = customerName,
    customerPhone = customerPhone,
    items = items.map { it.toAppModel() },
    subtotal = subtotal,
    cgst = cgst,
    sgst = sgst,
    igst = igst,
    roundOff = roundOff,
    grandTotal = grandTotal,
    paidAmount = paidAmount,
    balanceDue = balanceDue,
    status = when (status) {
        InvoiceStatus.UNPAID -> com.digitalchopda.app.domain.model.InvoiceStatus.UNPAID
        InvoiceStatus.PAID -> com.digitalchopda.app.domain.model.InvoiceStatus.PAID
        InvoiceStatus.PARTIAL -> com.digitalchopda.app.domain.model.InvoiceStatus.PARTIAL
    },
    paymentMode = when (paymentMode) {
        PaymentMode.CASH -> com.digitalchopda.app.domain.model.PaymentMode.CASH
        PaymentMode.UPI -> com.digitalchopda.app.domain.model.PaymentMode.UPI
        PaymentMode.BANK -> com.digitalchopda.app.domain.model.PaymentMode.BANK
    },
    syncStatus = when (syncStatus) {
        SyncStatus.PENDING_SYNC -> com.digitalchopda.app.domain.model.SyncStatus.PENDING_SYNC
        SyncStatus.SYNCED -> com.digitalchopda.app.domain.model.SyncStatus.SYNCED
        SyncStatus.FAILED -> com.digitalchopda.app.domain.model.SyncStatus.FAILED
    },
    serverOrderId = serverOrderId,
    idempotencyKey = idempotencyKey,
    createdAt = createdAt
)

private fun QuotationEntity.toAppEntity() = com.digitalchopda.app.data.local.entity.QuotationEntity(
    id = id,
    companyId = companyId,
    quotationNumber = quotationNumber,
    docType = docType,
    proformaNumber = proformaNumber,
    customerName = customerName,
    customerPhone = customerPhone,
    itemsSummary = itemsSummary,
    itemsJson = itemsJson,
    subtotal = subtotal,
    taxAmount = taxAmount,
    grandTotal = grandTotal,
    validUntil = validUntil,
    status = status,
    acceptedAt = acceptedAt,
    declinedAt = declinedAt,
    declinedReason = declinedReason,
    syncStatus = syncStatus,
    serverQuotationId = serverQuotationId,
    clientReferenceId = clientReferenceId,
    createdAt = createdAt
)

private fun CreditNoteEntity.toAppEntity() = com.digitalchopda.app.data.local.entity.CreditNoteEntity(
    id = id,
    companyId = companyId,
    creditNoteNumber = creditNoteNumber,
    customerName = customerName,
    customerPhone = customerPhone,
    orderId = orderId,
    originalInvoiceNumber = originalInvoiceNumber,
    reason = reason,
    itemsSummary = itemsSummary,
    itemsJson = itemsJson,
    subtotal = subtotal,
    taxAmount = taxAmount,
    totalAmount = totalAmount,
    notes = notes,
    status = status,
    isApplied = isApplied,
    serverCreditNoteId = serverCreditNoteId,
    clientReferenceId = clientReferenceId,
    syncStatus = syncStatus,
    createdAt = createdAt
)
