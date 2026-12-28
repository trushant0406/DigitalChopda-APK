package com.digitalchopda.app.core.printer

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.content.Context
import com.digitalchopda.app.DigitalChopdaApplication
import com.digitalchopda.shared.core.telemetry.ClientTelemetryLogger
import com.digitalchopda.shared.domain.model.Company
import com.digitalchopda.shared.domain.model.Invoice
import com.digitalchopda.shared.domain.model.InvoiceStatus
import com.digitalchopda.shared.domain.model.LineItem
import com.digitalchopda.shared.domain.model.PaymentMode
import com.digitalchopda.shared.domain.model.SyncStatus
import com.digitalchopda.shared.domain.model.formatQuantity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.OutputStream
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean

/**
 * ESC/POS Command Byte Constants
 */
object EscPos {
    val ESC: Byte = 0x1B
    val GS: Byte = 0x1D
    val LF: Byte = 0x0A

    val INIT = byteArrayOf(ESC, '@'.code.toByte())
    val ALIGN_LEFT = byteArrayOf(ESC, 'a'.code.toByte(), 0x00)
    val ALIGN_CENTER = byteArrayOf(ESC, 'a'.code.toByte(), 0x01)
    val ALIGN_RIGHT = byteArrayOf(ESC, 'a'.code.toByte(), 0x02)
    val BOLD_ON = byteArrayOf(ESC, 'E'.code.toByte(), 0x01)
    val BOLD_OFF = byteArrayOf(ESC, 'E'.code.toByte(), 0x00)
    val FEED_LINE = byteArrayOf(LF)
    val CUT_PAPER = byteArrayOf(GS, 'V'.code.toByte(), 0x42, 0x00)
}

/**
 * Formats receipt byte streams for 58mm (32 cols) and 80mm (48 cols) widths
 */
class EscPosFormatter(private val widthMm: Int = 58) {

    private val lineWidth: Int = if (widthMm == 80) 48 else 32

    private fun formatAmt(value: Double): String {
        return if (kotlin.math.abs(value - value.toLong()) < 0.005) {
            value.toLong().toString()
        } else {
            String.format(java.util.Locale.US, "%.2f", value)
        }
    }

    fun formatInvoiceReceipt(company: Company, invoice: Invoice): ByteArray {
        val out = ByteArrayOutputStream()

        out.write(EscPos.INIT)
        out.write(EscPos.ALIGN_CENTER)
        out.write(EscPos.BOLD_ON)
        out.write("${company.firmName}\n".toByteArray(Charsets.UTF_8))
        out.write(EscPos.BOLD_OFF)

        if (company.gstin.isNotEmpty()) {
            out.write("GSTIN: ${company.gstin}\n".toByteArray(Charsets.UTF_8))
        }
        if (company.showMobileOnInvoice && company.phone.isNotEmpty()) {
            out.write("Phone: ${company.phone}\n".toByteArray(Charsets.UTF_8))
        }

        val isAdvanced = company.thermalLayout.equals("advanced", ignoreCase = true)
        out.write(divider())
        if (isAdvanced) {
            out.write(EscPos.ALIGN_CENTER)
            out.write(EscPos.BOLD_ON)
            out.write("TAX INVOICE (DETAILED GST)\n".toByteArray(Charsets.UTF_8))
            out.write(EscPos.BOLD_OFF)
            out.write(divider())
        }
        out.write(EscPos.ALIGN_LEFT)
        out.write("Invoice: ${invoice.invoiceNumber}\n".toByteArray(Charsets.UTF_8))
        out.write("Customer: ${invoice.customerName} (${invoice.customerPhone})\n".toByteArray(Charsets.UTF_8))
        if (isAdvanced && invoice.customerGstin.isNotBlank()) {
            out.write("Buyer GSTIN: ${invoice.customerGstin}\n".toByteArray(Charsets.UTF_8))
        }
        out.write(divider())

        // Line Items Table Header
        val isEntityDisc = invoice.discountType.equals("entity_level", ignoreCase = true) && invoice.discountAmount > 0.005
        if (lineWidth == 32) {
            out.write("Item       Qty    Rate    Amount\n".toByteArray(Charsets.UTF_8))
            out.write(divider())
            invoice.items.forEach { item ->
                val rawTitle = item.title.trim()
                val qty = formatQuantity(item.quantity).padStart(4)
                val rate = formatAmt(item.baseUnitPrice).padStart(7)
                val dispTot = if (isEntityDisc) item.subtotal else item.total
                val tot = formatAmt(dispTot).padStart(8)
                if (rawTitle.length > 10 || qty.length > 4 || rate.length > 7) {
                    out.write("$rawTitle\n".toByteArray(Charsets.UTF_8))
                    out.write("${"".padEnd(10)} $qty $rate $tot\n".toByteArray(Charsets.UTF_8))
                } else {
                    out.write("${rawTitle.padEnd(10)} $qty $rate $tot\n".toByteArray(Charsets.UTF_8))
                }
                if (isAdvanced) {
                    val hsn = if (company.showHsnOnInvoice && item.sku.isNotBlank()) "HSN:${item.sku} " else ""
                    out.write("  ${hsn}GST:${item.gstRatePercent.toInt()}%\n".toByteArray(Charsets.UTF_8))
                }
                if (company.showDiscountOnInvoice && !invoice.discountType.equals("entity_level", ignoreCase = true) && item.discountValue > 0.005) {
                    out.write("  Disc: -Rs.${formatAmt(item.discountValue)}\n".toByteArray(Charsets.UTF_8))
                }
            }
        } else {
            out.write("Item Description      Qty    Rate   GST   Amount\n".toByteArray(Charsets.UTF_8))
            out.write(divider())
            invoice.items.forEach { item ->
                val rawTitle = item.title.trim()
                val qty = formatQuantity(item.quantity).padStart(5)
                val rate = formatAmt(item.baseUnitPrice).padStart(7)
                val gst = "${item.gstRatePercent.toInt()}%".padStart(5)
                val dispTot = if (isEntityDisc) item.subtotal else item.total
                val tot = formatAmt(dispTot).padStart(8)
                if (rawTitle.length > 19 || qty.length > 5 || rate.length > 7) {
                    out.write("$rawTitle\n".toByteArray(Charsets.UTF_8))
                    out.write("${"".padEnd(19)} $qty $rate $gst $tot\n".toByteArray(Charsets.UTF_8))
                } else {
                    out.write("${rawTitle.padEnd(19)} $qty $rate $gst $tot\n".toByteArray(Charsets.UTF_8))
                }
                if (isAdvanced && company.showHsnOnInvoice && item.sku.isNotBlank()) {
                    out.write("  HSN: ${item.sku}\n".toByteArray(Charsets.UTF_8))
                }
                if (company.showDiscountOnInvoice && !invoice.discountType.equals("entity_level", ignoreCase = true) && item.discountValue > 0.005) {
                    out.write("  Disc: -Rs.${formatAmt(item.discountValue)}\n".toByteArray(Charsets.UTF_8))
                }
            }
        }

        out.write(divider())
        out.write(EscPos.ALIGN_RIGHT)
        val displaySub = if (isEntityDisc && invoice.isDiscountBeforeTax) invoice.subtotal + invoice.discountAmount else invoice.subtotal
        out.write("${if (isEntityDisc && invoice.isDiscountBeforeTax) "SubTotal:" else "Subtotal:"}  Rs.${formatAmt(displaySub)}\n".toByteArray(Charsets.UTF_8))
        if (company.showDiscountOnInvoice && isEntityDisc && invoice.isDiscountBeforeTax) {
            out.write("Discount: -Rs.${formatAmt(invoice.discountAmount)}\n".toByteArray(Charsets.UTF_8))
        }
        if (invoice.igst > 0.0) {
            out.write("IGST:      Rs.${formatAmt(invoice.igst)}\n".toByteArray(Charsets.UTF_8))
        } else {
            out.write("CGST:      Rs.${formatAmt(invoice.cgst)}\n".toByteArray(Charsets.UTF_8))
            out.write("SGST:      Rs.${formatAmt(invoice.sgst)}\n".toByteArray(Charsets.UTF_8))
        }
        if (isAdvanced && invoice.items.isNotEmpty()) {
            out.write(EscPos.ALIGN_CENTER)
            out.write(divider())
            out.write("GST SLAB BREAKDOWN\n".toByteArray(Charsets.UTF_8))
            out.write(EscPos.ALIGN_LEFT)
            val grouped = invoice.items.groupBy { it.gstRatePercent.toInt() }.toSortedMap(compareByDescending { it })
            grouped.forEach { (rate, slabItems) ->
                val slabTaxable = slabItems.sumOf { it.subtotal }
                val slabTax = slabItems.sumOf { it.total - it.subtotal }
                val splitTxt = if (invoice.igst > 0.0) {
                    "I:${formatAmt(slabTax)}"
                } else {
                    "C:${formatAmt(slabTax / 2.0)} S:${formatAmt(slabTax / 2.0)}"
                }
                out.write("${rate}% (Rs.${formatAmt(slabTaxable)})  $splitTxt\n".toByteArray(Charsets.UTF_8))
            }
            out.write(EscPos.ALIGN_RIGHT)
        }
        if (company.showDiscountOnInvoice && isEntityDisc && !invoice.isDiscountBeforeTax) {
            out.write("Discount: -Rs.${formatAmt(invoice.discountAmount)}\n".toByteArray(Charsets.UTF_8))
        }
        if (invoice.roundOff != 0.0) {
            out.write("Round Off: Rs.${formatAmt(invoice.roundOff)}\n".toByteArray(Charsets.UTF_8))
        }
        out.write(EscPos.BOLD_ON)
        out.write("GRAND TOTAL: Rs.${formatAmt(invoice.grandTotal)}\n".toByteArray(Charsets.UTF_8))
        out.write(EscPos.BOLD_OFF)
        if ((isAdvanced || company.showPreviousBalance) && invoice.paidAmount > 0.01) {
            out.write("Paid:        Rs.${formatAmt(invoice.paidAmount)}\n".toByteArray(Charsets.UTF_8))
            out.write("Balance Due: Rs.${formatAmt(invoice.balanceDue)}\n".toByteArray(Charsets.UTF_8))
        }

        // Dynamic NPCI UPI QR Code Block
        val upiVpa = company.upiVpa.trim()
        if (company.showUpiQrOnInvoice && upiVpa.isNotEmpty() && invoice.grandTotal > 0) {
            out.write(divider())
            out.write(EscPos.ALIGN_CENTER)
            out.write(EscPos.BOLD_ON)
            out.write("SCAN & PAY WITH ANY UPI APP\n".toByteArray(Charsets.UTF_8))
            out.write(EscPos.BOLD_OFF)

            val note = "Bill ${invoice.invoiceNumber}"
            val qrAmount = if (invoice.balanceDue > 0.01) invoice.balanceDue else invoice.grandTotal
            val upiPayload = com.digitalchopda.shared.core.payment.UpiPaymentUtils.buildUpiUri(
                vpa = upiVpa,
                firmName = company.firmName,
                amount = qrAmount,
                note = note
            )
            val qrSize = if (widthMm == 80) 336 else 256
            val bitMatrix = com.digitalchopda.app.core.payment.UpiPaymentUtils.generateQrBitMatrix(upiPayload, qrSize)
            if (bitMatrix != null) {
                out.write(formatQrRasterBitImage(bitMatrix, widthMm))
                out.write(EscPos.FEED_LINE)
            }

            out.write(EscPos.ALIGN_CENTER)
            out.write("Google Pay | PhonePe | Paytm | BHIM\n".toByteArray(Charsets.UTF_8))
            out.write("UPI ID: $upiVpa\n".toByteArray(Charsets.UTF_8))
        }

        out.write(divider())
        out.write(EscPos.ALIGN_CENTER)
        out.write("Thank you for your business!\n".toByteArray(Charsets.UTF_8))
        out.write("Powered by DIGITALCHOPDA.IN\n".toByteArray(Charsets.UTF_8))
        out.write(EscPos.FEED_LINE)
        out.write(EscPos.FEED_LINE)
        out.write(EscPos.CUT_PAPER)

        return out.toByteArray()
    }

    /**
     * Converts a ZXing BitMatrix into universal ESC/POS standard raster bit-image (GS v 0).
     * Automatically calculates dot density and centers the QR code horizontally.
     */
    fun formatQrRasterBitImage(bitMatrix: com.google.zxing.common.BitMatrix, widthMm: Int = 58): ByteArray {
        val qrSize = bitMatrix.width
        val totalLineWidthBytes = if (widthMm == 80) 72 else 48
        val qrWidthBytes = (qrSize + 7) / 8
        val leftPadBytes = ((totalLineWidthBytes - qrWidthBytes) / 2).coerceAtLeast(0)
        val rightPadBytes = (totalLineWidthBytes - qrWidthBytes - leftPadBytes).coerceAtLeast(0)
        val actualWidthBytes = leftPadBytes + qrWidthBytes + rightPadBytes

        val out = ByteArrayOutputStream()
        // GS v 0 m xL xH yL yH
        out.write(0x1D)
        out.write(0x76)
        out.write(0x30)
        out.write(0x00) // mode 0: normal
        out.write(actualWidthBytes % 256)
        out.write(actualWidthBytes / 256)
        out.write(qrSize % 256)
        out.write(qrSize / 256)

        for (y in 0 until qrSize) {
            // Left padding (whitespace)
            for (p in 0 until leftPadBytes) {
                out.write(0x00)
            }
            // QR data bits
            var currentByte = 0
            var bitCount = 0
            for (x in 0 until qrSize) {
                val isBlack = bitMatrix.get(x, y)
                currentByte = (currentByte shl 1) or (if (isBlack) 1 else 0)
                bitCount++
                if (bitCount == 8) {
                    out.write(currentByte)
                    currentByte = 0
                    bitCount = 0
                }
            }
            if (bitCount > 0) {
                currentByte = currentByte shl (8 - bitCount)
                out.write(currentByte)
            }
            // Right padding (whitespace)
            for (p in 0 until rightPadBytes) {
                out.write(0x00)
            }
        }
        return out.toByteArray()
    }

    private fun divider(): ByteArray {
        val line = "-".repeat(lineWidth) + "\n"
        return line.toByteArray(Charsets.UTF_8)
    }
}

/**
 * Bluetooth SPP Thermal Printer Manager
 */
class BluetoothPrinterManager(private val context: Context) {

    private val sppUuid: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
    private val prefs = context.getSharedPreferences("chopda_printer_prefs", Context.MODE_PRIVATE)

    fun getLastPrinterAddress(): String? {
        return prefs.getString("last_printer_mac", null)
    }

    fun saveLastPrinterAddress(address: String) {
        prefs.edit().putString("last_printer_mac", address).apply()
    }

    fun hasBluetoothPermission(): Boolean {
        return if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            androidx.core.content.ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.BLUETOOTH_CONNECT
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    @SuppressLint("MissingPermission")
    fun getPairedPrinters(): List<Pair<String, String>> {
        if (!hasBluetoothPermission()) return emptyList()
        return try {
            val bm = context.getSystemService(Context.BLUETOOTH_SERVICE) as? android.bluetooth.BluetoothManager
            val adapter = bm?.adapter ?: return emptyList()
            if (!adapter.isEnabled) return emptyList()
            adapter.bondedDevices.map { (it.name ?: "Bluetooth Printer") to it.address }
        } catch (_: Exception) {
            emptyList()
        }
    }

    @SuppressLint("MissingPermission")
    suspend fun printRawEscPos(
        deviceAddress: String?,
        bytes: ByteArray
    ): Result<Boolean> = withContext(Dispatchers.IO) {
        return@withContext try {
            if (!hasBluetoothPermission()) {
                return@withContext Result.failure(IllegalStateException("Grant Nearby Devices (Bluetooth) permission to print"))
            }
            val bm = context.getSystemService(Context.BLUETOOTH_SERVICE) as? android.bluetooth.BluetoothManager
            val adapter = bm?.adapter
                ?: return@withContext Result.failure(IllegalStateException("Bluetooth hardware not available on this device"))
            if (!adapter.isEnabled) {
                return@withContext Result.failure(IllegalStateException("Bluetooth is turned off"))
            }
            val targetAddress = deviceAddress?.ifBlank { null }
                ?: getLastPrinterAddress()
                ?: adapter.bondedDevices.firstOrNull { it.name?.contains("printer", ignoreCase = true) == true }?.address
                ?: adapter.bondedDevices.firstOrNull()?.address
                ?: return@withContext Result.failure(IllegalStateException("No paired Bluetooth printer found"))

            runCatching { adapter.cancelDiscovery() }
            val device: BluetoothDevice = adapter.getRemoteDevice(targetAddress)
            val socket: BluetoothSocket = device.createRfcommSocketToServiceRecord(sppUuid)
            try {
                connectSocketWithTimeout(socket, 10_000L)
                saveLastPrinterAddress(targetAddress)
                socket.outputStream.use { os: OutputStream ->
                    os.write(bytes)
                    os.flush()
                }
            } finally {
                runCatching { socket.close() }
            }
            Result.success(true)
        } catch (e: Exception) {
            android.util.Log.e("BluetoothPrinter", "Error printing raw ESC/POS bytes", e)
            Result.failure(e)
        }
    }

    private suspend fun connectSocketWithTimeout(socket: BluetoothSocket, timeoutMs: Long) = coroutineScope {
        val timedOut = AtomicBoolean(false)
        val timer = launch(Dispatchers.IO) {
            delay(timeoutMs)
            timedOut.set(true)
            runCatching { socket.close() }
        }
        try {
            socket.connect()
        } catch (e: IOException) {
            if (timedOut.get()) {
                throw IOException("Printer connection timed out after ${timeoutMs / 1000}s", e)
            }
            throw e
        } finally {
            timer.cancel()
        }
    }

    @SuppressLint("MissingPermission")
    suspend fun printInvoiceReceipt(
        deviceAddress: String?,
        company: Company,
        invoice: Invoice,
        widthMm: Int = 58
    ): Result<Boolean> = withContext(Dispatchers.IO) {
        return@withContext try {
            if (!hasBluetoothPermission()) {
                return@withContext Result.failure(IllegalStateException("Grant Nearby Devices (Bluetooth) permission to print"))
            }
            val bm = context.getSystemService(Context.BLUETOOTH_SERVICE) as? android.bluetooth.BluetoothManager
            val adapter = bm?.adapter
                ?: return@withContext Result.failure(IllegalStateException("Bluetooth hardware not available on this device"))
            if (!adapter.isEnabled) {
                return@withContext Result.failure(IllegalStateException("Bluetooth is turned off"))
            }
            val targetAddress = deviceAddress?.ifBlank { null }
                ?: getLastPrinterAddress()
                ?: adapter.bondedDevices.firstOrNull { it.name?.contains("printer", ignoreCase = true) == true }?.address
                ?: adapter.bondedDevices.firstOrNull()?.address
                ?: return@withContext Result.failure(IllegalStateException("No paired Bluetooth printer found"))

            runCatching { adapter.cancelDiscovery() }
            val device: BluetoothDevice = adapter.getRemoteDevice(targetAddress)
            val socket: BluetoothSocket = device.createRfcommSocketToServiceRecord(sppUuid)
            try {
                connectSocketWithTimeout(socket, 10_000L)
                saveLastPrinterAddress(targetAddress)
                socket.outputStream.use { os: OutputStream ->
                    val formatter = EscPosFormatter(widthMm)
                    val bytes = formatter.formatInvoiceReceipt(company, invoice)
                    os.write(bytes)
                    os.flush()
                }
            } finally {
                runCatching { socket.close() }
            }
            Result.success(true)
        } catch (e: Exception) {
            android.util.Log.e("BluetoothPrinter", "Error printing receipt", e)
            val kvStore = (context.applicationContext as? DigitalChopdaApplication)?.sharedContainer?.keyValueStore
            ClientTelemetryLogger.recordError(
                store = kvStore,
                level = "error",
                errorCode = "THERMAL_PRINT_FAILED",
                message = "Bluetooth print failed (${widthMm}mm): ${e.message ?: "Socket error"}",
                throwable = e,
                originScreen = "ThermalPrinterManager",
                businessId = company.id.takeIf { it > 0L }
            )
            Result.failure(e)
        }
    }

    @SuppressLint("MissingPermission")
    suspend fun printTestReceipt(
        company: Company,
        widthMm: Int = 58
    ): Result<Boolean> = withContext(Dispatchers.IO) {
        return@withContext try {
            val dummyInvoice = Invoice(
                id = 0L,
                companyId = company.id,
                invoiceNumber = "TEST-001",
                customerName = "Thermal Test Counter",
                customerPhone = "9999999999",
                items = listOf(
                    LineItem(
                        itemId = 1L,
                        sku = "TEST-SKU",
                        title = "Test Item (Printer Calibration)",
                        unitPrice = 100.0,
                        quantity = 1.0,
                        gstRatePercent = 5.0
                    )
                ),
                subtotal = 100.0,
                cgst = 2.5,
                sgst = 2.5,
                igst = 0.0,
                roundOff = 0.0,
                grandTotal = 105.0,
                status = InvoiceStatus.PAID,
                paymentMode = PaymentMode.CASH,
                syncStatus = SyncStatus.SYNCED,
                createdAt = System.currentTimeMillis()
            )
            val testCompany = if (company.upiVpa.isBlank()) company.copy(upiVpa = "merchant@upi") else company
            printInvoiceReceipt(null, testCompany, dummyInvoice, widthMm)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
