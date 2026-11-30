package com.digitalchopda.app.core.document

import android.content.Context
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.ResponseBody
import retrofit2.Response
import java.io.File

/**
 * Canonical disk-first PDF download cache with bounded remote latency and atomic temp writes.
 */
object PdfCacheUtils {
    private const val MAX_CACHE_BYTES = 50L * 1024 * 1024 // 50 MB LRU cap
    private val PDF_SUBDIRS = listOf("invoices", "quotations", "credit_notes", "statements", "receipts", "challans", "eway_slips")

    fun sanitizeFilename(filename: String): String =
        filename.replace(Regex("[^a-zA-Z0-9._-]"), "_")

    fun pruneIfNeeded(context: Context, maxBytes: Long = MAX_CACHE_BYTES) {
        try {
            val allPdfs = PDF_SUBDIRS
                .map { File(context.filesDir, it) }
                .filter { it.exists() && it.isDirectory }
                .flatMap { dir ->
                    dir.listFiles { f -> f.isFile && !f.name.startsWith(".") && f.name.endsWith(".pdf", ignoreCase = true) }
                        ?.toList()
                        ?: emptyList()
                }
            var totalBytes = allPdfs.sumOf { it.length() }
            if (totalBytes <= maxBytes) return
            for (file in allPdfs.sortedBy { it.lastModified() }) {
                if (totalBytes <= maxBytes) break
                val size = file.length()
                val marker = File(file.parentFile, ".${file.name}.cloud")
                if (file.delete()) {
                    marker.delete()
                    totalBytes -= size
                }
            }
        } catch (_: Exception) {}
    }

    fun invalidate(context: Context, subDir: String, filename: String) {
        try {
            val dir = File(context.filesDir, subDir)
            val safeName = sanitizeFilename(filename)
            File(dir, ".$safeName.cloud").delete()
            File(dir, safeName).delete()
        } catch (_: Exception) {}
    }

    suspend fun downloadAndCachePdf(
        context: Context,
        subDir: String,
        filename: String,
        forceRefresh: Boolean = false,
        timeoutMs: Long = 4500L,
        fetchCall: suspend () -> Response<ResponseBody>
    ): File? {
        val dir = File(context.filesDir, subDir).apply { mkdirs() }
        val safeName = sanitizeFilename(filename)
        val targetFile = File(dir, safeName)
        val cloudMarker = File(dir, ".$safeName.cloud")

        if (!forceRefresh && targetFile.exists() && targetFile.length() > 256L && cloudMarker.exists()) {
            return targetFile
        }

        return try {
            val response = withTimeoutOrNull(timeoutMs) {
                fetchCall()
            } ?: return null

            if (response.isSuccessful && response.body() != null) {
                val tmpFile = File(dir, "$safeName.tmp")
                response.body()!!.byteStream().use { input ->
                    tmpFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                if (tmpFile.exists() && tmpFile.length() > 256L) {
                    if (targetFile.exists()) targetFile.delete()
                    if (tmpFile.renameTo(targetFile)) {
                        try {
                            cloudMarker.writeText("1")
                        } catch (_: Exception) {}
                        pruneIfNeeded(context)
                        targetFile
                    } else {
                        tmpFile.delete()
                        null
                    }
                } else {
                    tmpFile.delete()
                    null
                }
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }
}
