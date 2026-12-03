package com.digitalchopda.app.presentation.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.digitalchopda.app.DigitalChopdaApplication
import com.digitalchopda.app.presentation.auth.BiometricLockScreen
import com.digitalchopda.app.presentation.auth.LoginRegisterScreen
import com.digitalchopda.app.presentation.billing.CreateCreditNoteScreen
import com.digitalchopda.app.presentation.billing.CreateInvoiceScreen
import com.digitalchopda.app.presentation.billing.DocumentDetailScreen
import com.digitalchopda.app.presentation.dashboard.DashboardScreen
import com.digitalchopda.app.presentation.gst.GstHubScreen
import com.digitalchopda.app.presentation.leads.LeadsScreen
import com.digitalchopda.app.presentation.main.MainContainerScreen
import com.digitalchopda.app.presentation.party.PartyDetailScreen
import com.digitalchopda.app.presentation.party.RecordPurchaseScreen
import com.digitalchopda.app.presentation.pdf.PdfViewerScreen
import com.digitalchopda.app.presentation.products.ProductDetailScreen
import com.digitalchopda.app.presentation.products.ProductsScreen
import com.digitalchopda.app.presentation.settings.SettingsScreen
import com.digitalchopda.app.presentation.splash.SplashScreen
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

@Composable
fun DigitalChopdaNavGraph(
    navController: NavHostController,
    app: DigitalChopdaApplication
) {
    androidx.compose.runtime.DisposableEffect(navController) {
        val listener = androidx.navigation.NavController.OnDestinationChangedListener { _, destination, _ ->
            val routeName = destination.route?.substringBefore('/')?.substringBefore('?')
            if (!routeName.isNullOrBlank()) {
                com.digitalchopda.app.core.telemetry.ClientTelemetryLogger.currentScreenName = routeName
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
        // Screen 1: Splash Screen (Crossfade Exit to Login/Dashboard)
        composable(
            route = Screen.Splash.route,
            exitTransition = { fadeOut(animationSpec = tween(350)) }
        ) {
            val isLoggedIn = app.authRepository.isUserLoggedIn()
            val isBiometricEnabled by app.biometricAuthManager.isBiometricEnabled.collectAsStateWithLifecycle()
            SplashScreen(
                isLoggedIn = isLoggedIn,
                languageManager = app.languageManager,
                companyRepository = app.companyRepository,
                authRepository = app.authRepository,
                onWarmupSync = { companyId ->
                    coroutineScope {
                        launch { runCatching { app.billingRepository.syncInvoicesWithServer(companyId) } }
                        launch { runCatching { app.quotationRepository.syncQuotationsWithServer(companyId) } }
                        launch { runCatching { app.customerRepository.syncContactsWithServer(companyId) } }
                        launch { runCatching { app.productRepository.syncProductsWithServer(companyId) } }
                        launch { runCatching { app.purchaseRepository.syncPurchasesWithServer(companyId) } }
                        launch { runCatching { app.creditNoteRepository.syncCreditNotesWithServer(companyId) } }
                    }
                },
                onNavigateNext = { loggedIn ->
                    val destination = if (isBiometricEnabled && !app.biometricAuthManager.isSessionAuthenticated) {
                        Screen.BiometricLock.route
                    } else if (loggedIn) {
                        Screen.Dashboard.route
                    } else {
                        Screen.LoginRegister.route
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
                biometricAuthManager = app.biometricAuthManager,
                languageManager = app.languageManager,
                onAuthSuccess = {
                    val destination = if (app.authRepository.isUserLoggedIn()) {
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

        // Screen 2: Login & Register Screen (Seamless Crossfade Transition from Splash)
        composable(
            route = Screen.LoginRegister.route,
            enterTransition = { fadeIn(animationSpec = tween(400)) },
            exitTransition = { fadeOut(animationSpec = tween(300)) }
        ) {
            LoginRegisterScreen(
                authRepository = app.authRepository,
                languageManager = app.languageManager,
                biometricAuthManager = app.biometricAuthManager,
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
                app = app,
                initialTab = 0,
                onNavigateToLeads = { navController.navigate(Screen.Leads.route) },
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
                app = app,
                initialTab = 1,
                onNavigateToLeads = { navController.navigate(Screen.Leads.route) },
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
                app = app,
                initialTab = 2,
                onNavigateToLeads = { navController.navigate(Screen.Leads.route) },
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

        // Screen 4.2: Create / Edit Invoice or Quotation Full-Screen
        composable(
            route = Screen.CreateInvoice.route,
            arguments = listOf(
                navArgument("mode") { type = NavType.StringType; defaultValue = "invoice" },
                navArgument("editId") { type = NavType.LongType; defaultValue = 0L },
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
            val partyId = backStackEntry.arguments?.getLong("partyId") ?: 0L
            val rawName = backStackEntry.arguments?.getString("partyName") ?: ""
            val partyName = if (rawName.isNotBlank()) java.net.URLDecoder.decode(rawName, "UTF-8") else ""
            val rawPhone = backStackEntry.arguments?.getString("partyPhone") ?: ""
            val partyPhone = if (rawPhone.isNotBlank()) java.net.URLDecoder.decode(rawPhone, "UTF-8") else ""
            val productId = backStackEntry.arguments?.getLong("productId") ?: 0L
            val rawProdName = backStackEntry.arguments?.getString("productName") ?: ""
            val productName = if (rawProdName.isNotBlank()) java.net.URLDecoder.decode(rawProdName, "UTF-8") else ""
            val storefrontOrderId = backStackEntry.arguments?.getLong("storefrontOrderId") ?: 0L
            CreateInvoiceScreen(
                billingRepository = app.billingRepository,
                companyRepository = app.companyRepository,
                inventoryRepository = app.inventoryRepository,
                customerRepository = app.customerRepository,
                pdfGenerator = app.pdfGenerator,
                printerManager = app.printerManager,
                productRepository = app.productRepository,
                quotationRepository = app.quotationRepository,
                initialMode = mode,
                editId = editId,
                initialPartyId = partyId,
                initialPartyName = partyName,
                initialPartyPhone = partyPhone,
                initialProductId = productId,
                initialProductName = productName,
                initialStorefrontOrderId = storefrontOrderId,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToDocumentDetail = { docType, docId ->
                    navController.navigate(Screen.DocumentDetail.createRoute(docType, docId))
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
                    )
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
                companyRepository = app.companyRepository,
                customerRepository = app.customerRepository,
                billingRepository = app.billingRepository,
                creditNoteRepository = app.creditNoteRepository,
                pdfGenerator = app.pdfGenerator,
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
                    )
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
            val supplierName = if (rawName.isNotBlank()) java.net.URLDecoder.decode(rawName, "UTF-8") else ""
            RecordPurchaseScreen(
                companyRepository = app.companyRepository,
                purchaseRepository = app.purchaseRepository,
                customerRepository = app.customerRepository,
                supplierId = supplierId,
                supplierName = supplierName,
                onNavigateBack = { navController.popBackStack() }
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
                companyRepository = app.companyRepository,
                billingRepository = app.billingRepository,
                quotationRepository = app.quotationRepository,
                creditNoteRepository = app.creditNoteRepository,
                pdfGenerator = app.pdfGenerator,
                customerRepository = app.customerRepository,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEdit = { type, id ->
                    navController.navigate(Screen.CreateInvoice.createRoute(type, id))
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
                }
            )
        }

        // Screen 4.6: Dedicated Payment Detail Screen (PaymentDetailPane.jsx Parity)
        composable(
            route = Screen.PaymentDetail.route,
            arguments = listOf(
                navArgument("paymentId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val paymentId = backStackEntry.arguments?.getLong("paymentId") ?: 0L
            com.digitalchopda.app.presentation.billing.PaymentDetailScreen(
                paymentId = paymentId,
                companyRepository = app.companyRepository,
                billingRepository = app.billingRepository,
                customerRepository = app.customerRepository,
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
                app = app,
                initialTab = 3,
                onNavigateToLeads = { navController.navigate(Screen.Leads.route) },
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

        // Screen 6: Leads Manager Screen
        composable(Screen.Leads.route) {
            LeadsScreen(
                leadRepository = app.leadRepository,
                companyRepository = app.companyRepository,
                customerRepository = app.customerRepository,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToPartyDetail = { partyId, initialTab ->
                    navController.navigate(Screen.PartyDetail.createRoute(partyId, initialTab))
                }
            )
        }

        // Screen 7: GST & Tax Hub Screen
        composable(Screen.GstHub.route) {
            val activeCompany by remember { app.companyRepository.getActiveCompanyFlow() }.collectAsStateWithLifecycle(initialValue = app.companyRepository.cachedActiveCompany)
            GstHubScreen(
                activeCompanyGstin = activeCompany?.gstin.orEmpty(),
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Screen 7b: Cash & Bank (Treasury & Expenses)
        composable(Screen.CashAndBank.route) {
            com.digitalchopda.app.presentation.treasury.CashAndBankScreen(
                companyRepository = app.companyRepository,
                treasuryRepository = app.treasuryRepository,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Screen 8b: Enterprise Invoice & PDF Customization Screen
        composable(Screen.InvoiceSettings.route) {
            com.digitalchopda.app.presentation.settings.InvoiceSettingsScreen(
                companyRepository = app.companyRepository,
                pdfGenerator = app.pdfGenerator,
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
                app = app,
                initialTab = 4,
                onNavigateToLeads = { navController.navigate(Screen.Leads.route) },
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

        // Screen 8.5: Party 360° Unified Hub (Ledger, Invoices, Quotations, Lead Profile)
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
                companyRepository = app.companyRepository,
                customerRepository = app.customerRepository,
                billingRepository = app.billingRepository,
                quotationRepository = app.quotationRepository,
                purchaseRepository = app.purchaseRepository,
                languageManager = app.languageManager,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToCreateInvoice = { customerName, customerPhone, partyId ->
                    navController.navigate(
                        Screen.CreateInvoice.createRoute(
                            mode = "invoice",
                            editId = 0L,
                            partyId = partyId,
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

        // Screen 8.6: Product 360° Unified Detail Hub (Stock Cockpit, Passbook, Customer Breakdown, Inward Receipts)
        composable(
            route = Screen.ProductDetail.route,
            arguments = listOf(
                navArgument("productId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getLong("productId") ?: 0L
            ProductDetailScreen(
                productId = productId,
                productRepository = app.productRepository,
                companyRepository = app.companyRepository,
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
                navArgument("serverOrderId") { type = NavType.LongType; defaultValue = 0L }
            )
        ) { backStackEntry ->
            val filePath = backStackEntry.arguments?.getString("filePath").orEmpty()
            val invoiceId = backStackEntry.arguments?.getLong("invoiceId") ?: 0L
            val rawCustomerName = backStackEntry.arguments?.getString("customerName").orEmpty()
            val customerName = try {
                java.net.URLDecoder.decode(rawCustomerName, "UTF-8").replace("+", " ")
            } catch (e: Exception) {
                rawCustomerName.replace("+", " ")
            }
            val customerPhone = backStackEntry.arguments?.getString("customerPhone").orEmpty()
            val invoiceNumber = backStackEntry.arguments?.getString("invoiceNumber").orEmpty()
            val docType = backStackEntry.arguments?.getString("docType") ?: "invoice"
            val serverOrderId = backStackEntry.arguments?.getLong("serverOrderId") ?: 0L
            val activeCompany by remember { app.companyRepository.getActiveCompanyFlow() }.collectAsStateWithLifecycle(initialValue = app.companyRepository.cachedActiveCompany)
            val activeCompanyId = activeCompany?.id ?: 1L
            PdfViewerScreen(
                filePath = filePath,
                invoiceId = invoiceId,
                customerName = customerName,
                customerPhone = customerPhone,
                invoiceNumber = invoiceNumber,
                docType = docType,
                serverOrderId = if (serverOrderId > 0L) serverOrderId else null,
                companyId = activeCompanyId,
                apiService = app.apiService,
                billingRepository = app.billingRepository,
                quotationRepository = app.quotationRepository,
                fileProviderUriBuilder = { file -> app.pdfGenerator.getFileProviderUri(file) },
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
