package com.digitalchopda.shared.presentation.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.digitalchopda.shared.ChopdaAppContainer
import com.digitalchopda.shared.LocalChopdaContainer
import com.digitalchopda.shared.core.designsystem.ChopdaCanvas
import com.digitalchopda.shared.core.designsystem.ThemeManager
import com.digitalchopda.shared.core.telemetry.ClientTelemetryLogger
import com.digitalchopda.shared.platformUrlDecode
import com.digitalchopda.shared.presentation.auth.BiometricLockScreen
import com.digitalchopda.shared.presentation.auth.LoginRegisterScreen
import com.digitalchopda.shared.presentation.billing.CreateCreditNoteScreen
import com.digitalchopda.shared.presentation.billing.CreateInvoiceScreen
import com.digitalchopda.shared.presentation.billing.DocumentDetailScreen
import com.digitalchopda.shared.presentation.billing.PaymentDetailScreen
import com.digitalchopda.shared.presentation.gst.GstHubScreen
import com.digitalchopda.shared.presentation.main.MainContainerScreen
import com.digitalchopda.shared.presentation.party.PartyDetailScreen
import com.digitalchopda.shared.presentation.party.RecordPurchaseScreen
import com.digitalchopda.shared.presentation.pdf.PdfViewerScreen
import com.digitalchopda.shared.presentation.products.ProductDetailScreen
import com.digitalchopda.shared.presentation.settings.InvoiceSettingsScreen
import com.digitalchopda.shared.presentation.splash.SplashScreen
import com.digitalchopda.shared.presentation.treasury.CashAndBankScreen
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

@Composable
fun DigitalChopdaNavGraph(
    navController: NavHostController,
    container: ChopdaAppContainer = LocalChopdaContainer.current
) {
    DisposableEffect(navController) {
        val currentBaseRoute = navController.currentDestination?.route?.substringBefore('/')?.substringBefore('?')
        if (!currentBaseRoute.isNullOrBlank()) {
            ThemeManager.activeRoute = currentBaseRoute
        }
        val listener = NavController.OnDestinationChangedListener { _, destination, _ ->
            val routeName = destination.route?.substringBefore('/')?.substringBefore('?')
            if (!routeName.isNullOrBlank()) {
                ClientTelemetryLogger.currentScreenName = routeName
                ThemeManager.activeRoute = routeName
            }
        }
        navController.addOnDestinationChangedListener(listener)
        onDispose {
            navController.removeOnDestinationChangedListener(listener)
        }
    }

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        modifier = Modifier
            .fillMaxSize()
            .background(ChopdaCanvas),
        enterTransition = {
            slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(300)
            ) + fadeIn(animationSpec = tween(300))
        },
        exitTransition = {
            slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(300)
            ) + fadeOut(animationSpec = tween(300))
        },
        popEnterTransition = {
            slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(300)
            ) + fadeIn(animationSpec = tween(300))
        },
        popExitTransition = {
            slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(300)
            ) + fadeOut(animationSpec = tween(300))
        }
    ) {
        // Screen 1: Splash Screen
        composable(
            route = Screen.Splash.route,
            exitTransition = { fadeOut(animationSpec = tween(350)) }
        ) {
            val isLoggedIn = container.authRepository.isUserLoggedIn()
            val isBiometricEnabled by container.tokenStorage.biometricEnabledFlow.collectAsState()
            SplashScreen(
                isLoggedIn = isLoggedIn,
                languageManager = container.languageManager,
                companyRepository = container.companyRepository,
                authRepository = container.authRepository,
                onWarmupSync = { companyId ->
                    coroutineScope {
                        launch { runCatching { container.billingRepository.syncInvoicesWithServer(companyId) } }
                        launch { runCatching { container.quotationRepository.syncQuotationsWithServer(companyId) } }
                        launch { runCatching { container.customerRepository.syncContactsWithServer(companyId) } }
                        launch { runCatching { container.productRepository.syncProductsWithServer(companyId) } }
                        launch { runCatching { container.purchaseRepository.syncPurchasesWithServer(companyId) } }
                        launch { runCatching { container.creditNoteRepository.syncCreditNotesWithServer(companyId) } }
                    }
                },
                onNavigateNext = { loggedIn ->
                    val destination = if (!loggedIn) {
                        Screen.LoginRegister.route
                    } else if (isBiometricEnabled && !container.isSessionAuthenticated) {
                        Screen.BiometricLock.route
                    } else {
                        Screen.Dashboard.route
                    }
                    navController.navigate(destination) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        // Screen 1.5: Hardware Biometric Lock Screen
        composable(Screen.BiometricLock.route) {
            BiometricLockScreen(
                languageManager = container.languageManager,
                container = container,
                onAuthSuccess = {
                    val destination = if (container.authRepository.isUserLoggedIn()) {
                        Screen.Dashboard.route
                    } else {
                        Screen.LoginRegister.route
                    }
                    navController.navigate(destination) {
                        popUpTo(Screen.BiometricLock.route) { inclusive = true }
                    }
                }
            )
        }

        // Screen 2: Login & Register Screen
        composable(
            route = Screen.LoginRegister.route,
            enterTransition = { fadeIn(animationSpec = tween(400)) },
            exitTransition = { fadeOut(animationSpec = tween(300)) }
        ) {
            LoginRegisterScreen(
                authRepository = container.authRepository,
                languageManager = container.languageManager,
                container = container,
                onLoginSuccess = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.LoginRegister.route) { inclusive = true }
                    }
                }
            )
        }

        // Screen 3: Operations Dashboard (Permanent Dock Tab 0: Chopda)
        composable(Screen.Dashboard.route) {
            MainContainerScreen(
                container = container,
                initialTab = 0,
                onNavigateToGst = { navController.navigate(Screen.GstHub.route) },
                onNavigateToInvoiceSettings = { navController.navigate(Screen.InvoiceSettings.route) },
                onNavigateToCashAndBank = { navController.navigate(Screen.CashAndBank.route) },
                onNavigateToPartyDetail = { partyId, initialTab ->
                    navController.navigate(Screen.PartyDetail.createRoute(partyId, initialTab))
                },
                onNavigateToProductDetail = { productId ->
                    navController.navigate(Screen.ProductDetail.createRoute(productId))
                },
                onNavigateToPaymentDetail = { paymentId ->
                    navController.navigate(Screen.PaymentDetail.createRoute(paymentId))
                },
                onNavigateToCreateInvoice = { mode, editId ->
                    navController.navigate(Screen.CreateInvoice.createRoute(mode, editId))
                },
                onNavigateToCloneDocument = { mode, docId ->
                    navController.navigate(Screen.CreateInvoice.createRoute(mode, docId, isClone = true))
                },
                onConvertStorefrontOrderToInvoice = { sfOrderId, pId, pName, pPhone ->
                    navController.navigate(
                        Screen.CreateInvoice.createRoute(
                            mode = "invoice",
                            editId = 0L,
                            partyId = pId,
                            partyName = pName,
                            partyPhone = pPhone,
                            storefrontOrderId = sfOrderId
                        )
                    )
                },
                onNavigateToCreateCreditNote = { navController.navigate(Screen.CreateCreditNote.createRoute()) },
                onNavigateToRecordPurchase = { navController.navigate(Screen.RecordPurchase.createRoute()) },
                onNavigateToDocumentDetail = { docType, docId ->
                    navController.navigate(Screen.DocumentDetail.createRoute(docType, docId))
                },
                onNavigateToPdfViewer = { filePath, invoiceId, customerName, customerPhone, invoiceNumber ->
                    navController.navigate(
                        Screen.PdfViewer.createRoute(
                            filePath = filePath,
                            invoiceId = invoiceId,
                            customerName = customerName,
                            customerPhone = customerPhone,
                            invoiceNumber = invoiceNumber
                        )
                    )
                },
                onLogoutSuccess = {
                    navController.navigate(Screen.LoginRegister.route) {
                        popUpTo(Screen.Dashboard.route) { inclusive = true }
                    }
                }
            )
        }

        // Screen 3.5: Party Master Screen (Permanent Dock Tab 1: Party)
        composable(Screen.Party.route) {
            MainContainerScreen(
                container = container,
                initialTab = 1,
                onNavigateToGst = { navController.navigate(Screen.GstHub.route) },
                onNavigateToInvoiceSettings = { navController.navigate(Screen.InvoiceSettings.route) },
                onNavigateToCashAndBank = { navController.navigate(Screen.CashAndBank.route) },
                onNavigateToPartyDetail = { partyId, initialTab ->
                    navController.navigate(Screen.PartyDetail.createRoute(partyId, initialTab))
                },
                onNavigateToProductDetail = { productId ->
                    navController.navigate(Screen.ProductDetail.createRoute(productId))
                },
                onNavigateToPaymentDetail = { paymentId ->
                    navController.navigate(Screen.PaymentDetail.createRoute(paymentId))
                },
                onNavigateToCreateInvoice = { mode, editId ->
                    navController.navigate(Screen.CreateInvoice.createRoute(mode, editId))
                },
                onNavigateToCloneDocument = { mode, docId ->
                    navController.navigate(Screen.CreateInvoice.createRoute(mode, docId, isClone = true))
                },
                onConvertStorefrontOrderToInvoice = { sfOrderId, pId, pName, pPhone ->
                    navController.navigate(
                        Screen.CreateInvoice.createRoute(
                            mode = "invoice",
                            editId = 0L,
                            partyId = pId,
                            partyName = pName,
                            partyPhone = pPhone,
                            storefrontOrderId = sfOrderId
                        )
                    )
                },
                onNavigateToCreateCreditNote = { navController.navigate(Screen.CreateCreditNote.createRoute()) },
                onNavigateToRecordPurchase = { navController.navigate(Screen.RecordPurchase.createRoute()) },
                onNavigateToDocumentDetail = { docType, docId ->
                    navController.navigate(Screen.DocumentDetail.createRoute(docType, docId))
                },
                onNavigateToPdfViewer = { filePath, invoiceId, customerName, customerPhone, invoiceNumber ->
                    navController.navigate(
                        Screen.PdfViewer.createRoute(
                            filePath = filePath,
                            invoiceId = invoiceId,
                            customerName = customerName,
                            customerPhone = customerPhone,
                            invoiceNumber = invoiceNumber
                        )
                    )
                },
                onLogoutSuccess = {
                    navController.navigate(Screen.LoginRegister.route) {
                        popUpTo(Screen.Dashboard.route) { inclusive = true }
                    }
                }
            )
        }

        // Screen 4: Billing Hub Screen (Permanent Dock Tab 2: Billing & Documents)
        composable(Screen.Billing.route) {
            MainContainerScreen(
                container = container,
                initialTab = 2,
                onNavigateToGst = { navController.navigate(Screen.GstHub.route) },
                onNavigateToInvoiceSettings = { navController.navigate(Screen.InvoiceSettings.route) },
                onNavigateToCashAndBank = { navController.navigate(Screen.CashAndBank.route) },
                onNavigateToPartyDetail = { partyId, initialTab ->
                    navController.navigate(Screen.PartyDetail.createRoute(partyId, initialTab))
                },
                onNavigateToProductDetail = { productId ->
                    navController.navigate(Screen.ProductDetail.createRoute(productId))
                },
                onNavigateToPaymentDetail = { paymentId ->
                    navController.navigate(Screen.PaymentDetail.createRoute(paymentId))
                },
                onNavigateToCreateInvoice = { mode, editId ->
                    navController.navigate(Screen.CreateInvoice.createRoute(mode, editId))
                },
                onNavigateToCloneDocument = { mode, docId ->
                    navController.navigate(Screen.CreateInvoice.createRoute(mode, docId, isClone = true))
                },
                onConvertStorefrontOrderToInvoice = { sfOrderId, pId, pName, pPhone ->
                    navController.navigate(
                        Screen.CreateInvoice.createRoute(
                            mode = "invoice",
                            editId = 0L,
                            partyId = pId,
                            partyName = pName,
                            partyPhone = pPhone,
                            storefrontOrderId = sfOrderId
                        )
                    )
                },
                onNavigateToCreateCreditNote = { navController.navigate(Screen.CreateCreditNote.createRoute()) },
                onNavigateToRecordPurchase = { navController.navigate(Screen.RecordPurchase.createRoute()) },
                onNavigateToDocumentDetail = { docType, docId ->
                    navController.navigate(Screen.DocumentDetail.createRoute(docType, docId))
                },
                onNavigateToPdfViewer = { filePath, invoiceId, customerName, customerPhone, invoiceNumber ->
                    navController.navigate(
                        Screen.PdfViewer.createRoute(
                            filePath = filePath,
                            invoiceId = invoiceId,
                            customerName = customerName,
                            customerPhone = customerPhone,
                            invoiceNumber = invoiceNumber
                        )
                    )
                },
                onLogoutSuccess = {
                    navController.navigate(Screen.LoginRegister.route) {
                        popUpTo(Screen.Dashboard.route) { inclusive = true }
                    }
                }
            )
        }

        // Screen 4.2: Create / Edit Invoice, Quotation, Credit Note, or Purchase
        composable(
            route = Screen.CreateInvoice.route,
            arguments = listOf(
                navArgument("mode") { type = NavType.StringType; defaultValue = "invoice" },
                navArgument("editId") { type = NavType.LongType; defaultValue = 0L },
                navArgument("isClone") { type = NavType.BoolType; defaultValue = false },
                navArgument("partyId") { type = NavType.LongType; defaultValue = 0L },
                navArgument("partyName") { type = NavType.StringType; defaultValue = "" },
                navArgument("partyPhone") { type = NavType.StringType; defaultValue = "" },
                navArgument("productId") { type = NavType.LongType; defaultValue = 0L },
                navArgument("productName") { type = NavType.StringType; defaultValue = "" },
                navArgument("storefrontOrderId") { type = NavType.LongType; defaultValue = 0L }
            )
        ) { backStackEntry ->
            val mode = backStackEntry.arguments?.getString("mode") ?: "invoice"
            val editId = backStackEntry.arguments?.getLong("editId") ?: 0L
            val isClone = backStackEntry.arguments?.getBoolean("isClone") ?: false
            val partyId = backStackEntry.arguments?.getLong("partyId") ?: 0L
            val rawName = backStackEntry.arguments?.getString("partyName") ?: ""
            val partyName = if (rawName.isNotBlank()) platformUrlDecode(rawName) else ""
            val rawPhone = backStackEntry.arguments?.getString("partyPhone") ?: ""
            val partyPhone = if (rawPhone.isNotBlank()) platformUrlDecode(rawPhone) else ""
            val productId = backStackEntry.arguments?.getLong("productId") ?: 0L
            val rawProdName = backStackEntry.arguments?.getString("productName") ?: ""
            val productName = if (rawProdName.isNotBlank()) platformUrlDecode(rawProdName) else ""
            val storefrontOrderId = backStackEntry.arguments?.getLong("storefrontOrderId") ?: 0L
            CreateInvoiceScreen(
                billingRepository = container.billingRepository,
                companyRepository = container.companyRepository,
                inventoryRepository = container.inventoryRepository,
                customerRepository = container.customerRepository,
                pdfStorage = container.pdfStorage,
                productRepository = container.productRepository,
                quotationRepository = container.quotationRepository,
                purchaseRepository = container.purchaseRepository,
                creditNoteRepository = container.creditNoteRepository,
                initialMode = mode,
                editId = editId,
                isClone = isClone,
                initialPartyId = partyId,
                initialPartyName = partyName,
                initialPartyPhone = partyPhone,
                initialProductId = productId,
                initialProductName = productName,
                initialStorefrontOrderId = storefrontOrderId,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToDocumentDetail = { docType, docId ->
                    val popTarget = if (editId > 0L && !isClone &&
                        navController.previousBackStackEntry?.destination?.route == Screen.DocumentDetail.route
                    ) {
                        Screen.DocumentDetail.route
                    } else {
                        Screen.CreateInvoice.route
                    }
                    navController.navigate(Screen.DocumentDetail.createRoute(docType, docId)) {
                        popUpTo(popTarget) { inclusive = true }
                    }
                },
                onNavigateToPdfViewer = { filePath, invoiceId, customerName, customerPhone, invoiceNumber, docType, serverOrderId ->
                    navController.navigate(
                        Screen.PdfViewer.createRoute(
                            filePath = filePath,
                            invoiceId = invoiceId,
                            customerName = customerName,
                            customerPhone = customerPhone,
                            invoiceNumber = invoiceNumber,
                            docType = docType,
                            serverOrderId = serverOrderId
                        )
                    ) {
                        popUpTo(Screen.CreateInvoice.route) { inclusive = true }
                    }
                }
            )
        }

        // Screen 4.3: Create Sales Return / Credit Note Full-Screen
        composable(
            route = Screen.CreateCreditNote.route,
            arguments = listOf(
                navArgument("partyId") { type = NavType.LongType; defaultValue = 0L },
                navArgument("invoiceId") { type = NavType.LongType; defaultValue = 0L }
            )
        ) { backStackEntry ->
            val partyId = backStackEntry.arguments?.getLong("partyId") ?: 0L
            val invoiceId = backStackEntry.arguments?.getLong("invoiceId") ?: 0L
            CreateCreditNoteScreen(
                companyRepository = container.companyRepository,
                customerRepository = container.customerRepository,
                billingRepository = container.billingRepository,
                creditNoteRepository = container.creditNoteRepository,
                initialCustomerId = if (partyId > 0L) partyId else null,
                initialInvoiceId = if (invoiceId > 0L) invoiceId else null,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToPdfViewer = { filePath, invoiceIdVal, customerName, customerPhone, invoiceNumber, docType, serverOrderId ->
                    navController.navigate(
                        Screen.PdfViewer.createRoute(
                            filePath = filePath,
                            invoiceId = invoiceIdVal,
                            customerName = customerName,
                            customerPhone = customerPhone,
                            invoiceNumber = invoiceNumber,
                            docType = docType,
                            serverOrderId = serverOrderId
                        )
                    ) {
                        popUpTo(Screen.CreateCreditNote.route) { inclusive = true }
                    }
                }
            )
        }

        // Screen 4.4: Record Inward Purchase Cargo / Bill Full-Screen
        composable(
            route = Screen.RecordPurchase.route,
            arguments = listOf(
                navArgument("supplierId") { type = NavType.LongType; defaultValue = 0L },
                navArgument("supplierName") { type = NavType.StringType; defaultValue = "" }
            )
        ) { backStackEntry ->
            val supplierId = backStackEntry.arguments?.getLong("supplierId") ?: 0L
            val rawName = backStackEntry.arguments?.getString("supplierName") ?: ""
            val supplierName = if (rawName.isNotBlank()) platformUrlDecode(rawName) else ""
            RecordPurchaseScreen(
                companyRepository = container.companyRepository,
                purchaseRepository = container.purchaseRepository,
                customerRepository = container.customerRepository,
                supplierId = supplierId,
                supplierName = supplierName,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToPdfViewer = { filePath, invoiceId, customerName, customerPhone, invoiceNumber, docType, serverOrderId ->
                    navController.navigate(
                        Screen.PdfViewer.createRoute(
                            filePath = filePath,
                            invoiceId = invoiceId,
                            customerName = customerName,
                            customerPhone = customerPhone,
                            invoiceNumber = invoiceNumber,
                            docType = docType,
                            serverOrderId = serverOrderId
                        )
                    )
                },
                onNavigateToDocumentDetail = { dType, dId ->
                    navController.navigate(Screen.DocumentDetail.createRoute(dType, dId))
                }
            )
        }

        // Screen 4.5: Document Detail Screen (Invoices, Quotations, Sales Returns)
        composable(
            route = Screen.DocumentDetail.route,
            arguments = listOf(
                navArgument("docType") { type = NavType.StringType },
                navArgument("docId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val docType = backStackEntry.arguments?.getString("docType") ?: "invoice"
            val docId = backStackEntry.arguments?.getLong("docId") ?: 0L
            DocumentDetailScreen(
                docType = docType,
                docId = docId,
                companyRepository = container.companyRepository,
                billingRepository = container.billingRepository,
                quotationRepository = container.quotationRepository,
                creditNoteRepository = container.creditNoteRepository,
                pdfStorage = container.pdfStorage,
                customerRepository = container.customerRepository,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEdit = { type, id ->
                    navController.navigate(Screen.CreateInvoice.createRoute(type, id))
                },
                onNavigateToClone = { type, id ->
                    navController.navigate(Screen.CreateInvoice.createRoute(type, id, isClone = true))
                },
                onNavigateToPdfViewer = { filePath, invoiceId, customerName, customerPhone, invoiceNumber, dType, serverOrderId ->
                    navController.navigate(
                        Screen.PdfViewer.createRoute(
                            filePath = filePath,
                            invoiceId = invoiceId,
                            customerName = customerName,
                            customerPhone = customerPhone,
                            invoiceNumber = invoiceNumber,
                            docType = dType,
                            serverOrderId = serverOrderId
                        )
                    )
                },
                onNavigateToPaymentDetail = { paymentId ->
                    navController.navigate(Screen.PaymentDetail.createRoute(paymentId))
                },
                onNavigateToCreateCreditNote = { orderId ->
                    navController.navigate(Screen.CreateCreditNote.createRoute(invoiceId = orderId))
                },
                onNavigateToDocumentDetail = { nextDocType, nextDocId ->
                    navController.navigate(Screen.DocumentDetail.createRoute(nextDocType, nextDocId)) {
                        popUpTo(Screen.DocumentDetail.route) { inclusive = true }
                    }
                }
            )
        }

        // Screen 4.6: Dedicated Payment Detail Screen
        composable(
            route = Screen.PaymentDetail.route,
            arguments = listOf(
                navArgument("paymentId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val paymentId = backStackEntry.arguments?.getLong("paymentId") ?: 0L
            PaymentDetailScreen(
                paymentId = paymentId,
                companyRepository = container.companyRepository,
                billingRepository = container.billingRepository,
                customerRepository = container.customerRepository,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToDocumentDetail = { dType, dId ->
                    navController.navigate(Screen.DocumentDetail.createRoute(dType, dId))
                },
                onNavigateToPartyDetail = { partyId, initialTab ->
                    navController.navigate(Screen.PartyDetail.createRoute(partyId, initialTab))
                }
            )
        }

        // Screen 5: Products Catalog Screen (Permanent Dock Tab 3: Products)
        composable(Screen.Products.route) {
            MainContainerScreen(
                container = container,
                initialTab = 3,
                onNavigateToGst = { navController.navigate(Screen.GstHub.route) },
                onNavigateToInvoiceSettings = { navController.navigate(Screen.InvoiceSettings.route) },
                onNavigateToCashAndBank = { navController.navigate(Screen.CashAndBank.route) },
                onNavigateToPartyDetail = { partyId, initialTab ->
                    navController.navigate(Screen.PartyDetail.createRoute(partyId, initialTab))
                },
                onNavigateToProductDetail = { productId ->
                    navController.navigate(Screen.ProductDetail.createRoute(productId))
                },
                onNavigateToPaymentDetail = { paymentId ->
                    navController.navigate(Screen.PaymentDetail.createRoute(paymentId))
                },
                onNavigateToCreateInvoice = { mode, editId ->
                    navController.navigate(Screen.CreateInvoice.createRoute(mode, editId))
                },
                onNavigateToCloneDocument = { mode, docId ->
                    navController.navigate(Screen.CreateInvoice.createRoute(mode, docId, isClone = true))
                },
                onConvertStorefrontOrderToInvoice = { sfOrderId, pId, pName, pPhone ->
                    navController.navigate(
                        Screen.CreateInvoice.createRoute(
                            mode = "invoice",
                            editId = 0L,
                            partyId = pId,
                            partyName = pName,
                            partyPhone = pPhone,
                            storefrontOrderId = sfOrderId
                        )
                    )
                },
                onNavigateToCreateCreditNote = { navController.navigate(Screen.CreateCreditNote.createRoute()) },
                onNavigateToRecordPurchase = { navController.navigate(Screen.RecordPurchase.createRoute()) },
                onNavigateToDocumentDetail = { docType, docId ->
                    navController.navigate(Screen.DocumentDetail.createRoute(docType, docId))
                },
                onNavigateToPdfViewer = { filePath, invoiceId, customerName, customerPhone, invoiceNumber ->
                    navController.navigate(
                        Screen.PdfViewer.createRoute(
                            filePath = filePath,
                            invoiceId = invoiceId,
                            customerName = customerName,
                            customerPhone = customerPhone,
                            invoiceNumber = invoiceNumber
                        )
                    )
                },
                onLogoutSuccess = {
                    navController.navigate(Screen.LoginRegister.route) {
                        popUpTo(Screen.Dashboard.route) { inclusive = true }
                    }
                }
            )
        }

        // Screen 7: GST & Tax Hub Screen
        composable(Screen.GstHub.route) {
            val activeCompany by remember { container.companyRepository.getActiveCompanyFlow() }
                .collectAsState(initial = container.companyRepository.cachedActiveCompany)
            GstHubScreen(
                activeCompanyGstin = activeCompany?.gstin.orEmpty(),
                onNavigateBack = { navController.popBackStack() },
                onOpenReportConfig = { reportId ->
                    navController.navigate(Screen.ReportConfig.createRoute(reportId))
                }
            )
        }

        // Screen 7a: Enterprise Report Configuration & Generation Screen
        composable(
            route = Screen.ReportConfig.route,
            arguments = listOf(navArgument("reportId") { type = NavType.StringType })
        ) { backStackEntry ->
            val rawReportId = backStackEntry.arguments?.getString("reportId").orEmpty()
            val reportId = runCatching { platformUrlDecode(rawReportId) }.getOrDefault(rawReportId)
            com.digitalchopda.shared.presentation.gst.ReportCustomizeScreen(
                reportId = reportId,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToPdfViewer = { filePath, title, subtitle, rId, fromDate, toDate ->
                    navController.navigate(
                        Screen.PdfViewer.createRoute(
                            filePath = filePath,
                            invoiceId = 0L,
                            customerName = subtitle,
                            customerPhone = "",
                            invoiceNumber = title,
                            docType = "report",
                            serverOrderId = 0L,
                            reportId = rId,
                            fromDate = fromDate,
                            toDate = toDate
                        )
                    )
                }
            )
        }

        // Screen 7b: Cash & Bank (Treasury & Expenses)
        composable(Screen.CashAndBank.route) {
            CashAndBankScreen(
                companyRepository = container.companyRepository,
                treasuryRepository = container.treasuryRepository,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Screen 8b: Enterprise Invoice & PDF Customization Screen
        composable(Screen.InvoiceSettings.route) {
            InvoiceSettingsScreen(
                companyRepository = container.companyRepository,
                container = container,
                onNavigateBack = { navController.popBackStack() },
                onPreviewPdf = { filePath, customerName, invoiceNumber ->
                    navController.navigate(
                        Screen.PdfViewer.createRoute(
                            filePath = filePath,
                            invoiceId = 0L,
                            customerName = customerName,
                            customerPhone = "",
                            invoiceNumber = invoiceNumber,
                            docType = "invoice",
                            serverOrderId = 0L
                        )
                    )
                }
            )
        }

        // Screen 8: Settings & Customization Screen (Permanent Dock Tab 4: Settings)
        composable(Screen.Settings.route) {
            MainContainerScreen(
                container = container,
                initialTab = 4,
                onNavigateToGst = { navController.navigate(Screen.GstHub.route) },
                onNavigateToInvoiceSettings = { navController.navigate(Screen.InvoiceSettings.route) },
                onNavigateToCashAndBank = { navController.navigate(Screen.CashAndBank.route) },
                onNavigateToPartyDetail = { partyId, initialTab ->
                    navController.navigate(Screen.PartyDetail.createRoute(partyId, initialTab))
                },
                onNavigateToProductDetail = { productId ->
                    navController.navigate(Screen.ProductDetail.createRoute(productId))
                },
                onNavigateToPaymentDetail = { paymentId ->
                    navController.navigate(Screen.PaymentDetail.createRoute(paymentId))
                },
                onNavigateToCreateInvoice = { mode, editId ->
                    navController.navigate(Screen.CreateInvoice.createRoute(mode, editId))
                },
                onNavigateToCloneDocument = { mode, docId ->
                    navController.navigate(Screen.CreateInvoice.createRoute(mode, docId, isClone = true))
                },
                onConvertStorefrontOrderToInvoice = { sfOrderId, pId, pName, pPhone ->
                    navController.navigate(
                        Screen.CreateInvoice.createRoute(
                            mode = "invoice",
                            editId = 0L,
                            partyId = pId,
                            partyName = pName,
                            partyPhone = pPhone,
                            storefrontOrderId = sfOrderId
                        )
                    )
                },
                onNavigateToCreateCreditNote = { navController.navigate(Screen.CreateCreditNote.createRoute()) },
                onNavigateToRecordPurchase = { navController.navigate(Screen.RecordPurchase.createRoute()) },
                onNavigateToDocumentDetail = { docType, docId ->
                    navController.navigate(Screen.DocumentDetail.createRoute(docType, docId))
                },
                onNavigateToPdfViewer = { filePath, invoiceId, customerName, customerPhone, invoiceNumber ->
                    navController.navigate(
                        Screen.PdfViewer.createRoute(
                            filePath = filePath,
                            invoiceId = invoiceId,
                            customerName = customerName,
                            customerPhone = customerPhone,
                            invoiceNumber = invoiceNumber
                        )
                    )
                },
                onLogoutSuccess = {
                    navController.navigate(Screen.LoginRegister.route) {
                        popUpTo(Screen.Dashboard.route) { inclusive = true }
                    }
                }
            )
        }

        // Screen 8.5: Party 360 Unified Hub
        composable(
            route = Screen.PartyDetail.route,
            arguments = listOf(
                navArgument("partyId") { type = NavType.LongType },
                navArgument("initialTab") { type = NavType.IntType; defaultValue = 0 }
            )
        ) { backStackEntry ->
            val partyId = backStackEntry.arguments?.getLong("partyId") ?: 0L
            val initialTab = backStackEntry.arguments?.getInt("initialTab") ?: 0
            PartyDetailScreen(
                partyId = partyId,
                initialTab = initialTab,
                companyRepository = container.companyRepository,
                customerRepository = container.customerRepository,
                billingRepository = container.billingRepository,
                quotationRepository = container.quotationRepository,
                purchaseRepository = container.purchaseRepository,
                languageManager = container.languageManager,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToCreateInvoice = { customerName, customerPhone, pId ->
                    navController.navigate(
                        Screen.CreateInvoice.createRoute(
                            mode = "invoice",
                            editId = 0L,
                            partyId = pId,
                            partyName = customerName,
                            partyPhone = customerPhone
                        )
                    )
                },
                onNavigateToDocumentDetail = { docType, docId ->
                    navController.navigate(Screen.DocumentDetail.createRoute(docType, docId))
                },
                onNavigateToPaymentDetail = { paymentId ->
                    navController.navigate(Screen.PaymentDetail.createRoute(paymentId))
                },
                onNavigateToPdfViewer = { filePath, invoiceId, customerName, customerPhone, invoiceNumber ->
                    navController.navigate(
                        Screen.PdfViewer.createRoute(
                            filePath = filePath,
                            invoiceId = invoiceId,
                            customerName = customerName,
                            customerPhone = customerPhone,
                            invoiceNumber = invoiceNumber
                        )
                    )
                }
            )
        }

        // Screen 8.6: Product 360 Unified Detail Hub
        composable(
            route = Screen.ProductDetail.route,
            arguments = listOf(
                navArgument("productId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getLong("productId") ?: 0L
            ProductDetailScreen(
                productId = productId,
                productRepository = container.productRepository,
                companyRepository = container.companyRepository,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToCreateInvoice = { prodId, prodName ->
                    navController.navigate(
                        Screen.CreateInvoice.createRoute(
                            mode = "invoice",
                            editId = 0L,
                            productId = prodId,
                            productName = prodName
                        )
                    )
                },
                onNavigateToDocumentDetail = { docType, docId ->
                    navController.navigate(Screen.DocumentDetail.createRoute(docType, docId))
                }
            )
        }

        // Screen 9: Native In-App PDF Viewer & Dual-Channel Sharing Dock
        composable(
            route = Screen.PdfViewer.route,
            arguments = listOf(
                navArgument("filePath") { type = NavType.StringType },
                navArgument("invoiceId") { type = NavType.LongType; defaultValue = 0L },
                navArgument("customerName") { type = NavType.StringType; defaultValue = "" },
                navArgument("customerPhone") { type = NavType.StringType; defaultValue = "" },
                navArgument("invoiceNumber") { type = NavType.StringType; defaultValue = "" },
                navArgument("docType") { type = NavType.StringType; defaultValue = "invoice" },
                navArgument("serverOrderId") { type = NavType.LongType; defaultValue = 0L },
                navArgument("reportId") { type = NavType.StringType; defaultValue = "" },
                navArgument("fromDate") { type = NavType.StringType; defaultValue = "" },
                navArgument("toDate") { type = NavType.StringType; defaultValue = "" }
            )
        ) { backStackEntry ->
            val rawPath = backStackEntry.arguments?.getString("filePath").orEmpty()
            val filePath = if (rawPath.isNotBlank()) platformUrlDecode(rawPath) else ""
            val invoiceId = backStackEntry.arguments?.getLong("invoiceId") ?: 0L
            val rawCustomerName = backStackEntry.arguments?.getString("customerName").orEmpty()
            val customerName = runCatching { platformUrlDecode(rawCustomerName).replace("+", " ") }
                .getOrElse { rawCustomerName.replace("+", " ") }
            val rawPhone = backStackEntry.arguments?.getString("customerPhone").orEmpty()
            val customerPhone = runCatching { platformUrlDecode(rawPhone) }.getOrElse { rawPhone }
            val rawNumber = backStackEntry.arguments?.getString("invoiceNumber").orEmpty()
            val invoiceNumber = runCatching { platformUrlDecode(rawNumber) }.getOrElse { rawNumber }
            val docType = backStackEntry.arguments?.getString("docType") ?: "invoice"
            val serverOrderId = backStackEntry.arguments?.getLong("serverOrderId") ?: 0L
            val reportId = runCatching { platformUrlDecode(backStackEntry.arguments?.getString("reportId").orEmpty()) }.getOrDefault("")
            val fromDate = runCatching { platformUrlDecode(backStackEntry.arguments?.getString("fromDate").orEmpty()) }.getOrDefault("")
            val toDate = runCatching { platformUrlDecode(backStackEntry.arguments?.getString("toDate").orEmpty()) }.getOrDefault("")
            val activeCompany by remember { container.companyRepository.getActiveCompanyFlow() }
                .collectAsState(initial = container.companyRepository.cachedActiveCompany)
            val activeCompanyId = activeCompany?.id ?: 1L
            PdfViewerScreen(
                filePath = filePath,
                invoiceId = invoiceId,
                customerName = customerName,
                customerPhone = customerPhone,
                invoiceNumber = invoiceNumber,
                docType = docType,
                serverOrderId = if (serverOrderId > 0L) serverOrderId else null,
                reportId = reportId,
                fromDate = fromDate,
                toDate = toDate,
                companyId = activeCompanyId,
                apiService = container.apiService,
                billingRepository = container.billingRepository,
                quotationRepository = container.quotationRepository,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
