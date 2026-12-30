package com.digitalchopda.shared.presentation.navigation

import com.digitalchopda.shared.platformUrlEncode

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Onboarding : Screen("onboarding")
    data object BiometricLock : Screen("biometric_lock")
    data object LoginRegister : Screen("auth")
    data object Dashboard : Screen("dashboard")
    data object Party : Screen("party")
    data object Billing : Screen("billing")
    data object VoiceBilling : Screen("voice_billing")
    data object ScanSlip : Screen("scan_slip?mode={mode}") {
        fun createRoute(mode: String = "sales_bill"): String = "scan_slip?mode=$mode"
    }
    data object CreateInvoice : Screen("create_invoice?mode={mode}&editId={editId}&isClone={isClone}&partyId={partyId}&partyName={partyName}&partyPhone={partyPhone}&productId={productId}&productName={productName}&storefrontOrderId={storefrontOrderId}") {
        fun createRoute(
            mode: String = "invoice",
            editId: Long = 0L,
            isClone: Boolean = false,
            partyId: Long = 0L,
            partyName: String = "",
            partyPhone: String = "",
            productId: Long = 0L,
            productName: String = "",
            storefrontOrderId: Long = 0L
        ): String {
            val encName = if (partyName.isNotBlank()) platformUrlEncode(partyName) else ""
            val encPhone = if (partyPhone.isNotBlank()) platformUrlEncode(partyPhone) else ""
            val encProd = if (productName.isNotBlank()) platformUrlEncode(productName) else ""
            return "create_invoice?mode=$mode&editId=$editId&isClone=$isClone&partyId=$partyId&partyName=$encName&partyPhone=$encPhone&productId=$productId&productName=$encProd&storefrontOrderId=$storefrontOrderId"
        }
    }
    data object CreateCreditNote : Screen("create_credit_note?partyId={partyId}&invoiceId={invoiceId}") {
        fun createRoute(partyId: Long = 0L, invoiceId: Long = 0L): String =
            "create_credit_note?partyId=$partyId&invoiceId=$invoiceId"
    }
    data object RecordPurchase : Screen("record_purchase?supplierId={supplierId}&supplierName={supplierName}") {
        fun createRoute(supplierId: Long = 0L, supplierName: String = ""): String {
            val encName = if (supplierName.isNotBlank()) platformUrlEncode(supplierName) else ""
            return "record_purchase?supplierId=$supplierId&supplierName=$encName"
        }
    }
    data object Products : Screen("products")
    data object ProductDetail : Screen("product_detail/{productId}") {
        fun createRoute(productId: Long): String = "product_detail/$productId"
    }
    data object GstHub : Screen("gst_hub")
    data object Reports : Screen("reports")
    data object ReportConfig : Screen("report_config/{reportId}") {
        fun createRoute(reportId: String): String = "report_config/${platformUrlEncode(reportId)}"
    }
    data object CashAndBank : Screen("cash_and_bank")
    data object Expenses : Screen("expenses")
    data object Settings : Screen("settings")
    data object InvoiceSettings : Screen("invoice_settings")
    data object DocumentDetail : Screen("document_detail/{docType}/{docId}") {
        fun createRoute(docType: String, docId: Long): String {
            return "document_detail/$docType/$docId"
        }
    }
    data object PaymentDetail : Screen("payment_detail/{paymentId}") {
        fun createRoute(paymentId: Long): String {
            return "payment_detail/$paymentId"
        }
    }
    data object PartyDetail : Screen("party_detail/{partyId}?initialTab={initialTab}") {
        fun createRoute(partyId: Long, initialTab: Int = 0): String {
            return "party_detail/$partyId?initialTab=$initialTab"
        }
    }
    data object PdfViewer : Screen("pdf_viewer?filePath={filePath}&invoiceId={invoiceId}&customerName={customerName}&customerPhone={customerPhone}&invoiceNumber={invoiceNumber}&docType={docType}&serverOrderId={serverOrderId}&reportId={reportId}&fromDate={fromDate}&toDate={toDate}") {
        fun createRoute(
            filePath: String,
            invoiceId: Long = 0L,
            customerName: String = "",
            customerPhone: String = "",
            invoiceNumber: String = "",
            docType: String = "invoice",
            serverOrderId: Long = 0L,
            reportId: String = "",
            fromDate: String = "",
            toDate: String = ""
        ): String {
            val encodedPath = platformUrlEncode(filePath)
            val encodedName = platformUrlEncode(customerName)
            val encodedPhone = platformUrlEncode(customerPhone)
            val encodedNumber = platformUrlEncode(invoiceNumber)
            val encodedDocType = platformUrlEncode(docType)
            val encodedReportId = platformUrlEncode(reportId)
            val encodedFrom = platformUrlEncode(fromDate)
            val encodedTo = platformUrlEncode(toDate)
            return "pdf_viewer?filePath=$encodedPath&invoiceId=$invoiceId&customerName=$encodedName&customerPhone=$encodedPhone&invoiceNumber=$encodedNumber&docType=$encodedDocType&serverOrderId=$serverOrderId&reportId=$encodedReportId&fromDate=$encodedFrom&toDate=$encodedTo"
        }
    }
}
