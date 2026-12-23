package com.digitalchopda.app.core.document

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.print.PdfPrintHelper
import android.print.PrintAttributes
import android.webkit.WebView
import android.webkit.WebViewClient
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

/**
 * Renders HTML/CSS documents directly into crisp vector PDFs using Android's
 * built-in Chromium [WebView] print engine — matching the backend Puppeteer PDF
 * renderer with zero extra binary bloat.
 */
object HtmlToPdfRenderer {

    enum class PageSize {
        A4,
        SHIPPING_LABEL_4X6
    }

    fun renderHtmlToPdf(
        context: Context,
        html: String,
        outputFile: File,
        pageSize: PageSize = PageSize.A4,
        timeoutSeconds: Long = 12L
    ): Boolean {
        val mainHandler = Handler(Looper.getMainLooper())
        val latch = CountDownLatch(1)
        val success = AtomicBoolean(false)

        val mediaSize = when (pageSize) {
            PageSize.A4 -> PrintAttributes.MediaSize.ISO_A4
            PageSize.SHIPPING_LABEL_4X6 -> PrintAttributes.MediaSize(
                "DC_LABEL_4X6",
                "Shipping Label 4x6",
                4000, // mils (4 inches)
                6000  // mils (6 inches)
            )
        }

        val attributes = PrintAttributes.Builder()
            .setMediaSize(mediaSize)
            .setResolution(PrintAttributes.Resolution("pdf", "pdf", 300, 300))
            .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
            .build()

        val webViewRef = AtomicReference<WebView?>(null)

        val task = Runnable {
            try {
                val webView = WebView(context.applicationContext)
                webViewRef.set(webView)
                webView.settings.apply {
                    javaScriptEnabled = false
                    allowFileAccess = false
                    allowContentAccess = false
                    domStorageEnabled = false
                    useWideViewPort = true
                    loadWithOverviewMode = true
                }
                webView.setBackgroundColor(android.graphics.Color.WHITE)
                webView.webViewClient = object : WebViewClient() {
                    private var printed = false

                    override fun onPageFinished(view: WebView?, url: String?) {
                        if (printed || view == null) return
                        printed = true
                        mainHandler.postDelayed({
                            try {
                                val adapter = view.createPrintDocumentAdapter(outputFile.nameWithoutExtension)
                                PdfPrintHelper(attributes).print(
                                    printAdapter = adapter,
                                    outputFile = outputFile,
                                    onSuccess = {
                                        success.set(true)
                                        runCatching { webView.destroy() }
                                        latch.countDown()
                                    },
                                    onError = {
                                        android.util.Log.w("HtmlToPdfRenderer", "Print adapter error for ${outputFile.name}")
                                        success.set(false)
                                        runCatching { webView.destroy() }
                                        latch.countDown()
                                    }
                                )
                            } catch (e: Exception) {
                                android.util.Log.w("HtmlToPdfRenderer", "Failed to start PDF print adapter: ${e.message}", e)
                                success.set(false)
                                runCatching { webView.destroy() }
                                latch.countDown()
                            }
                        }, 80L)
                    }
                }
                webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
            } catch (e: Exception) {
                android.util.Log.w("HtmlToPdfRenderer", "Failed to initialize WebView for PDF render: ${e.message}", e)
                success.set(false)
                latch.countDown()
            }
        }

        if (Looper.myLooper() == Looper.getMainLooper()) {
            android.util.Log.w("HtmlToPdfRenderer", "renderHtmlToPdf invoked on Main thread for ${outputFile.name}; aborting to avoid deadlock")
            // Avoid deadlocking the main thread; caller should invoke from background thread.
            return false
        }

        mainHandler.post(task)
        val completed = latch.await(timeoutSeconds, TimeUnit.SECONDS)
        if (!completed) {
            android.util.Log.w("HtmlToPdfRenderer", "Timed out after ${timeoutSeconds}s rendering ${outputFile.name}")
            mainHandler.post { runCatching { webViewRef.get()?.destroy() } }
            return false
        }
        return success.get() && outputFile.exists() && outputFile.length() > 0L
    }
}
