package com.digitalchopda.shared.core.document

import com.digitalchopda.shared.PdfScratchStorage
import com.digitalchopda.shared.ShareLauncher

object ReportExportHelper {
    const val MIME_EXCEL = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
    const val MIME_JSON = "application/json"
    const val MIME_ZIP = "application/zip"
    const val MIME_PDF = "application/pdf"
    const val MIME_XML = "application/xml"

    fun saveAndShareBytes(
        pdfStorage: PdfScratchStorage,
        shareLauncher: ShareLauncher,
        filename: String,
        mimeType: String,
        bytes: ByteArray,
        title: String = "Share Report"
    ): String? {
        val path = pdfStorage.saveExportBytes("exports", filename, mimeType, bytes, shareImmediately = false)
            ?: return null
        shareLauncher.shareFile(path, mimeType, title)
        return path
    }

    fun saveAndShareText(
        pdfStorage: PdfScratchStorage,
        shareLauncher: ShareLauncher,
        filename: String,
        mimeType: String,
        content: String,
        title: String = "Share Export"
    ): String? = saveAndShareBytes(pdfStorage, shareLauncher, filename, mimeType, content.encodeToByteArray(), title)
}
