package com.digitalchopda.app.core.document

import android.content.Context
import java.io.File

/**
 * Ephemeral on-the-spot PDF scratch manager using `context.cacheDir/pdf_cache`.
 * Matches the backend zero-permanent-PDF-storage rule: source records live in Room SQLite,
 * while PDFs are rendered fresh from backend or native PdfDocument into OS-reclaimable cacheDir.
 */
object PdfCacheUtils {
    private const val CACHE_ROOT = "pdf_cache"
    private const val MAX_CACHE_BYTES = 20L * 1024 * 1024 // 20 MB ephemeral cap
    private val PDF_SUBDIRS = listOf(
        "invoices",
        "quotations",
        "credit_notes",
        "purchases",
        "purchase_orders",
        "debit_notes",
        "statements",
        "receipts",
        "challans",
        "eway",
        "eway_slips",
        "shipping_labels",
        "catalog",
        "exports"
    )

    fun sanitizeFilename(filename: String): String =
        filename.replace(Regex("[^a-zA-Z0-9._-]"), "_")

    fun getScratchDir(context: Context, subDir: String): File =
        File(File(context.cacheDir, CACHE_ROOT), subDir).apply { mkdirs() }

    fun clearLegacyPersistentPdfs(context: Context) {
        try {
            for (sub in PDF_SUBDIRS) {
                val legacyDir = File(context.filesDir, sub)
                if (legacyDir.exists() && legacyDir.isDirectory) {
                    legacyDir.deleteRecursively()
                }
            }
        } catch (_: Exception) {}
    }

    fun clearAllCachedPdfs(context: Context) {
        try {
            val cacheRoot = File(context.cacheDir, CACHE_ROOT)
            if (cacheRoot.exists()) {
                cacheRoot.deleteRecursively()
            }
            val legacyPdfsCache = File(context.cacheDir, "pdfs")
            if (legacyPdfsCache.exists()) {
                legacyPdfsCache.deleteRecursively()
            }
        } catch (_: Exception) {}
        clearLegacyPersistentPdfs(context)
    }

    fun pruneIfNeeded(context: Context, maxBytes: Long = MAX_CACHE_BYTES) {
        try {
            val cacheRoot = File(context.cacheDir, CACHE_ROOT)
            val dirs = (cacheRoot.listFiles { f -> f.isDirectory }?.toList().orEmpty())
                .ifEmpty { PDF_SUBDIRS.map { File(cacheRoot, it) }.filter { it.exists() && it.isDirectory } }
            val allPdfs = dirs
                .flatMap { dir ->
                    dir.listFiles { f -> f.isFile && !f.name.startsWith(".") }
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
            val safeName = sanitizeFilename(filename)
            val cacheDir = File(File(context.cacheDir, CACHE_ROOT), subDir)
            File(cacheDir, ".$safeName.cloud").delete()
            File(cacheDir, safeName).delete()

            val legacyDir = File(context.filesDir, subDir)
            File(legacyDir, ".$safeName.cloud").delete()
            File(legacyDir, safeName).delete()
        } catch (_: Exception) {}
    }
}
