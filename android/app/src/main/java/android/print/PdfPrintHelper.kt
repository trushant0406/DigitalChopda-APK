package android.print

import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import java.io.File

/**
 * Minimal bridge allowing [PrintDocumentAdapter] to write directly to a [File]
 * without launching Android's interactive Print UI dialog.
 */
class PdfPrintHelper(private val printAttributes: PrintAttributes) {

    fun print(
        printAdapter: PrintDocumentAdapter,
        outputFile: File,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        try {
            outputFile.parentFile?.mkdirs()
            if (outputFile.exists()) outputFile.delete()
            outputFile.createNewFile()

            printAdapter.onLayout(
                null,
                printAttributes,
                null,
                object : PrintDocumentAdapter.LayoutResultCallback() {
                    override fun onLayoutFinished(info: PrintDocumentInfo?, changed: Boolean) {
                        val pfd = try {
                            ParcelFileDescriptor.open(
                                outputFile,
                                ParcelFileDescriptor.MODE_READ_WRITE or ParcelFileDescriptor.MODE_TRUNCATE
                            )
                        } catch (e: Exception) {
                            onError(e.message ?: "Failed to open output PDF file")
                            return
                        }

                        printAdapter.onWrite(
                            arrayOf(PageRange.ALL_PAGES),
                            pfd,
                            CancellationSignal(),
                            object : PrintDocumentAdapter.WriteResultCallback() {
                                override fun onWriteFinished(pages: Array<out PageRange>?) {
                                    runCatching { pfd.close() }
                                    if (outputFile.exists() && outputFile.length() > 0L) {
                                        onSuccess()
                                    } else {
                                        onError("Generated PDF file is empty")
                                    }
                                }

                                override fun onWriteFailed(error: CharSequence?) {
                                    runCatching { pfd.close() }
                                    onError(error?.toString() ?: "PDF write failed")
                                }

                                override fun onWriteCancelled() {
                                    runCatching { pfd.close() }
                                    onError("PDF write cancelled")
                                }
                            }
                        )
                    }

                    override fun onLayoutFailed(error: CharSequence?) {
                        onError(error?.toString() ?: "PDF layout failed")
                    }

                    override fun onLayoutCancelled() {
                        onError("PDF layout cancelled")
                    }
                },
                null
            )
        } catch (e: Exception) {
            onError(e.message ?: "PdfPrintHelper error")
        }
    }
}
