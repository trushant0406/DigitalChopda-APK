package com.digitalchopda.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.digitalchopda.shared.domain.model.Company
import com.digitalchopda.shared.network.ApiOrderDto
import java.util.UUID

actual fun getPlatformName(): String = "Android"

actual fun currentEpochMillis(): Long = System.currentTimeMillis()

actual fun generateUuid(): String = UUID.randomUUID().toString()

/**
 * Android uses native PdfRenderer in app module (`PdfViewerScreen.kt`);
 * provide safe multiplatform stub in shared Compose for Android targets.
 */
@Composable
actual fun PlatformPdfDocumentView(
    filePath: String,
    modifier: Modifier
) {
    Box(
        modifier = modifier.background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        Text(text = "PDF ready at $filePath", color = Color(0xFF0F172A))
    }
}

object NoOpPdfScratchStorage : PdfScratchStorage {
    override fun writeTempPdf(subDir: String, filename: String, bytes: ByteArray): String? = null
    override fun generateOfflineInvoicePdf(company: Company, order: ApiOrderDto, template: String): String? = null
    override fun clearAllPdfs() {}
}
