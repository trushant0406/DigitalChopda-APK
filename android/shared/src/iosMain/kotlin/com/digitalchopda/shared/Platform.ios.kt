package com.digitalchopda.shared

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.UIKitView
import com.digitalchopda.shared.domain.model.Company
import com.digitalchopda.shared.network.ApiOrderDto
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.CoreGraphics.CGRectMake
import platform.Foundation.NSCachesDirectory
import platform.Foundation.NSData
import platform.Foundation.NSDate
import platform.Foundation.NSFileManager
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSString
import platform.Foundation.NSURL
import platform.Foundation.NSUserDefaults
import platform.Foundation.NSUserDomainMask
import platform.Foundation.NSUUID
import platform.Foundation.create
import platform.Foundation.timeIntervalSince1970
import platform.Foundation.writeToFile
import platform.LocalAuthentication.LAContext
import platform.LocalAuthentication.LAPolicyDeviceOwnerAuthenticationWithBiometrics
import platform.PDFKit.PDFDocument
import platform.PDFKit.PDFView
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIColor
import platform.UIKit.UIDevice
import platform.UIKit.UIFont
import platform.UIKit.UIGraphicsPDFRenderer
import platform.UIKit.UIGraphicsPDFRendererContext
import platform.UIKit.UIWindow
import platform.UIKit.UIWindowScene
import platform.UIKit.NSFontAttributeName
import platform.UIKit.NSForegroundColorAttributeName
import platform.UIKit.drawAtPoint
import platform.UIKit.popoverPresentationController
import platform.CoreGraphics.CGPointMake

actual fun getPlatformName(): String =
    "${UIDevice.currentDevice.systemName()} ${UIDevice.currentDevice.systemVersion}"

actual fun currentEpochMillis(): Long =
    (NSDate().timeIntervalSince1970 * 1000.0).toLong()

actual fun generateUuid(): String = NSUUID().UUIDString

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
    override fun shareFile(filePath: String, mimeType: String, title: String) {
        val rootVC = findTopViewController() ?: return
        val fileUrl = NSURL.fileURLWithPath(filePath)
        val activityVC = UIActivityViewController(activityItems = listOf(fileUrl), applicationActivities = null)
        activityVC.popoverPresentationController?.sourceView = rootVC.view
        rootVC.presentViewController(activityVC, animated = true, completion = null)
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

    override fun generateOfflineInvoicePdf(company: Company, order: ApiOrderDto, template: String): String? {
        val dirPath = "${rootCachePath()}/invoices"
        fileManager.createDirectoryAtPath(dirPath, withIntermediateDirectories = true, attributes = null, error = null)
        val invNum = order.invoiceNumber ?: order.orderNumber ?: "INV-${order.id}"
        val targetPath = "$dirPath/Invoice_${sanitize(invNum)}_${sanitize(template)}.pdf"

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

            drawText(company.firmName.ifBlank { "DigitalChopda Business" }, 36.0, 32.0, titleFont, darkInk)
            drawText("GSTIN: ${company.gstin.ifBlank { "URP" }}", 36.0, 56.0, bodyFont, mutedInk)
            if (company.showMobileOnInvoice && company.phone.isNotBlank()) {
                drawText("Phone: ${company.phone}", 36.0, 72.0, bodyFont, mutedInk)
            }
            drawText("TAX INVOICE", 430.0, 32.0, UIFont.boldSystemFontOfSize(15.0), accentColor)
            drawText("Invoice #: $invNum", 430.0, 54.0, bodyFont, darkInk)
            drawText("Bill To: ${order.customerName ?: order.name ?: "Customer"}", 36.0, 108.0, boldFont, darkInk)

            var y = 148.0
            drawText("ITEMS (${template.uppercase()})", 36.0, y, boldFont, accentColor)
            y += 22.0
            val lineItems = order.items.orEmpty()
            if (lineItems.isEmpty()) {
                drawText(order.itemsSummary ?: "Invoice Line Items", 36.0, y, bodyFont, darkInk)
                y += 18.0
            } else {
                lineItems.take(25).forEachIndexed { idx, item ->
                    val total = item.quantity * item.unitPrice * (1.0 + ((item.gstRate ?: 0.0) / 100.0))
                    drawText("${idx + 1}. ${item.productName.take(36)} x ${item.quantity}", 36.0, y, bodyFont, darkInk)
                    drawText("INR ${kotlin.math.round(total * 100.0) / 100.0}", 440.0, y, bodyFont, darkInk)
                    y += 18.0
                }
            }

            y += 16.0
            val grand = order.grandTotal ?: order.totalAmount ?: 0.0
            drawText("GRAND TOTAL: INR $grand", 340.0, y, UIFont.boldSystemFontOfSize(13.0), accentColor)
            if (company.termsAndConditions.isNotBlank()) {
                drawText("Terms: ${company.termsAndConditions.take(80)}", 36.0, 770.0, bodyFont, mutedInk)
            }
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

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun PlatformPdfDocumentView(
    filePath: String,
    modifier: Modifier
) {
    UIKitView(
        factory = {
            PDFView().apply {
                autoScales = true
                displaysPageBreaks = true
                backgroundColor = UIColor(red = 0.973, green = 0.980, blue = 0.988, alpha = 1.0)
                if (filePath.isNotBlank()) {
                    document = PDFDocument(uRL = NSURL.fileURLWithPath(filePath))
                }
            }
        },
        modifier = modifier,
        update = { pdfView ->
            if (filePath.isNotBlank()) {
                pdfView.document = PDFDocument(uRL = NSURL.fileURLWithPath(filePath))
            }
        }
    )
}
