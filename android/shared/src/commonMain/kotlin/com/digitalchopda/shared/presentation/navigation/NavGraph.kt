package com.digitalchopda.shared.presentation.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
import com.digitalchopda.shared.presentation.onboarding.OnboardingScreen
import com.digitalchopda.shared.presentation.party.PartyDetailScreen
import com.digitalchopda.shared.presentation.party.RecordPurchaseScreen
import com.digitalchopda.shared.presentation.pdf.PdfViewerScreen
import com.digitalchopda.shared.presentation.products.ProductDetailScreen
import com.digitalchopda.shared.presentation.products.ProductsNavHandoff
import com.digitalchopda.shared.presentation.products.ProductsScreen
import com.digitalchopda.shared.presentation.reports.ReportsScreen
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

    fun decodeIfStillEncoded(value: String): String {
        if (value.isBlank()) return ""
        val hasPercentHex = Regex("%[0-9A-Fa-f]{2}").containsMatchIn(value)
        return if (hasPercentHex) runCatching { platformUrlDecode(value) }.getOrDefault(value) else value
    }

    fun navigateToDocumentDetailDeduped(nextDocType: String, nextDocId: Long) {
        fun normalizeDocType(t: String): String =
            if (t.equals("sales_return", ignoreCase = true)) "credit_note" else t.lowercase()
        val normNextType = normalizeDocType(nextDocType)
        val currentArgs = navController.currentBackStackEntry?.arguments
        val isSameDoc = normalizeDocType(currentArgs?.getString("docType").orEmpty()) == normNextType &&
            currentArgs?.getLong("docId") == nextDocId
        if (isSameDoc) return

        val existingEntry = navController.currentBackStack.value.lastOrNull { entry ->
            entry.destination.route == Screen.DocumentDetail.route &&
                normalizeDocType(entry.arguments?.getString("docType").orEmpty()) == normNextType &&
                entry.arguments?.getLong("docId") == nextDocId
        }
        if (existingEntry != null) {
            while (navController.currentBackStackEntry?.id != existingEntry.id) {
                if (!navController.popBackStack()) break
            }
            return
        }
        navController.navigate(Screen.DocumentDetail.createRoute(nextDocType, nextDocId))
    }

    fun navigateToPaymentDetailDeduped(paymentId: Long) {
        val currentEntry = navController.currentBackStackEntry
        if (currentEntry?.destination?.route == Screen.PaymentDetail.route &&
            currentEntry.arguments?.getLong("paymentId") == paymentId
        ) {
            return
        }
        val existingEntry = navController.currentBackStack.value.lastOrNull { entry ->
            entry.destination.route == Screen.PaymentDetail.route &&
                entry.arguments?.getLong("paymentId") == paymentId
        }
        if (existingEntry != null) {
            while (navController.currentBackStackEntry?.id != existingEntry.id) {
                if (!navController.popBackStack()) break
            }
            return
        }
        navController.navigate(Screen.PaymentDetail.createRoute(paymentId)) {
            launchSingleTop = true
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
            val isBiometricEnabled by container.tokenStorage.biometricEnabledFlow.collectAsStateWithLifecycle()
            SplashScreen(
                isLoggedIn = isLoggedIn,
                languageManager = container.languageManager,
                companyRepository = container.companyRepository,
                authRepository = container.authRepository,
                onWarmupSync = { companyId ->
                    // Single-flight unified /fast-sync (replaces 6 redundant parallel API calls during splash)
                    runCatching { container.refreshAllDomainData(companyId, force = false) }
                },
                onNavigateNext = { loggedIn ->
                    val destination = if (!container.tokenStorage.hasSeenOnboarding()) {
                        Screen.Onboarding.route
                    } else if (!loggedIn) {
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

        // Screen 1.2: First-Launch / Post-Upgrade Onboarding Carousel
        composable(
            route = Screen.Onboarding.route,
            enterTransition = { fadeIn(animationSpec = tween(320)) },
            exitTransition = { fadeOut(animationSpec = tween(260)) }
        ) {
            val isLoggedIn = container.authRepository.isUserLoggedIn()
            val isBiometricEnabled by container.tokenStorage.biometricEnabledFlow.collectAsStateWithLifecycle()
            OnboardingScreen(
                languageManager = container.languageManager,
                onFinish = {
                    container.tokenStorage.setHasSeenOnboarding(true)
                    com.digitalchopda.shared.core.designsystem.ThemeManager.activeMainTab = 0
                    val destination = when {
                        !isLoggedIn -> Screen.LoginRegister.route
                        isBiometricEnabled && !container.isSessionAuthenticated -> Screen.BiometricLock.route
                        else -> Screen.Dashboard.route
                    }
                    navController.navigate(destination) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        // Screen 1.5: Hardware Biometric Lock Screen
        composable(Screen.BiometricLock.route) {
            val bioScope = androidx.compose.runtime.rememberCoroutineScope()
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
                },
                onSignOut = {
                    bioScope.launch {
                        container.authRepository.logout()
                        navController.navigate(Screen.LoginRegister.route) {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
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

        // Shared root container renderer for all 5 dock tabs (avoids 200+ lines of copy-paste)
        fun androidx.navigation.NavGraphBuilder.registerMainTabRoute(route: String, tabIndex: Int) {
            composable(route) {
                MainContainerScreen(
                    container = container,
                    initialTab = tabIndex,
                    onNavigateToGst = { navController.navigate(Screen.GstHub.route) },
                    onNavigateToReports = {
                        navController.navigate(Screen.Reports.route) {
                            launchSingleTop = true
                        }
                    },
                    onNavigateToProducts = { filter, openAdd ->
                        ProductsNavHandoff.set(filter = filter, openAdd = openAdd)
                        navController.navigate(Screen.Products.route) {
                            launchSingleTop = true
                        }
                    },
                    onNavigateToInvoiceSettings = { navController.navigate(Screen.InvoiceSettings.route) },
                    onNavigateToCashAndBank = { navController.navigate(Screen.CashAndBank.route) },
                    onNavigateToExpenses = { navController.navigate(Screen.Expenses.route) },
                    onNavigateToVoiceBilling = { navController.navigate(Screen.VoiceBilling.route) },
                    onNavigateToScanSlip = { mode -> navController.navigate(Screen.ScanSlip.createRoute(mode)) },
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
                    onLogoutSuccess = {
                        navController.navigate(Screen.LoginRegister.route) {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    }
                )
            }
        }

        // Permanent Dock Tab Routes
        registerMainTabRoute(Screen.Dashboard.route, 0)
        registerMainTabRoute(Screen.Party.route, 1)
        registerMainTabRoute(Screen.Billing.route, 2)

        // Screen: AI Voice Billing (Sarvam STT + Gemini Ops)
        composable(Screen.VoiceBilling.route) {
            com.digitalchopda.shared.presentation.voice.VoiceBillingScreen(
                container = container,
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
                onOpenShortcut = { shortcut ->
                    when (shortcut.intent) {
                        "log_expense" -> navController.navigate(Screen.Expenses.route) {
                            popUpTo(Screen.VoiceBilling.route) { inclusive = true }
                        }
                        "khata_payment_in" -> navController.navigate(Screen.Party.route) {
                            popUpTo(Screen.VoiceBilling.route) { inclusive = true }
                        }
                        "adjust_stock" -> navController.navigate(Screen.Products.route) {
                            popUpTo(Screen.VoiceBilling.route) { inclusive = true }
                        }
                    }
                },
                onOpenScanSlip = {
                    navController.navigate(Screen.ScanSlip.createRoute("sales_bill"))
                }
            )
        }

        // Screen: Unified AI Document Scanner (Sales Parchi, Purchase, Expense, Catalog)
        composable(
            route = Screen.ScanSlip.route,
            arguments = listOf(
                navArgument("mode") { type = NavType.StringType; defaultValue = "sales_bill" }
            )
        ) { backStackEntry ->
            val initialMode = backStackEntry.arguments?.getString("mode") ?: "sales_bill"
            com.digitalchopda.shared.presentation.scan.ScanSlipScreen(
                container = container,
                initialMode = initialMode,
                onNavigateBack = { navController.popBackStack() },
                onOpenVoiceBilling = {
                    navController.navigate(Screen.VoiceBilling.route) {
                        popUpTo(Screen.ScanSlip.route) { inclusive = true }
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
                onOpenVoiceAppend = { navController.navigate(Screen.VoiceBilling.route) },
                onOpenScanSlip = { navController.navigate(Screen.ScanSlip.createRoute("sales_bill")) },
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
                    ) {
                        popUpTo(Screen.RecordPurchase.route) { inclusive = true }
                    }
                },
                onNavigateToDocumentDetail = { dType, dId ->
                    navController.navigate(Screen.DocumentDetail.createRoute(dType, dId)) {
                        popUpTo(Screen.RecordPurchase.route) { inclusive = true }
                    }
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
                    ) {
                        launchSingleTop = true
                    }
                },
                onNavigateToPaymentDetail = { paymentId ->
                    navigateToPaymentDetailDeduped(paymentId)
                },
                onNavigateToCreateCreditNote = { orderId ->
                    navController.navigate(Screen.CreateCreditNote.createRoute(invoiceId = orderId))
                },
                onNavigateToDocumentDetail = { nextDocType, nextDocId ->
                    navigateToDocumentDetailDeduped(nextDocType, nextDocId)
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
                    navigateToDocumentDetailDeduped(dType, dId)
                },
                onNavigateToPartyDetail = { partyId, initialTab ->
                    val existingParty = navController.currentBackStack.value.lastOrNull { entry ->
                        entry.destination.route == Screen.PartyDetail.route &&
                            entry.arguments?.getLong("partyId") == partyId
                    }
                    if (existingParty != null) {
                        while (navController.currentBackStackEntry?.id != existingParty.id) {
                            if (!navController.popBackStack()) break
                        }
                    } else {
                        navController.navigate(Screen.PartyDetail.createRoute(partyId, initialTab)) {
                            launchSingleTop = true
                        }
                    }
                },
                onNavigateToPdfViewer = { filePath, docId, customerName, customerPhone, docNumber, docType, serverOrderId ->
                    navController.navigate(
                        Screen.PdfViewer.createRoute(
                            filePath = filePath,
                            invoiceId = docId,
                            customerName = customerName,
                            customerPhone = customerPhone,
                            invoiceNumber = docNumber,
                            docType = docType,
                            serverOrderId = serverOrderId
                        )
                    ) {
                        launchSingleTop = true
                    }
                }
            )
        }

        // Screen 5: Products Catalog Screen (pushed route from Dashboard Quick Actions / Billing Hub)
        composable(Screen.Products.route) {
            ProductsScreen(
                productRepository = container.productRepository,
                companyRepository = container.companyRepository,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToProductDetail = { productId ->
                    navController.navigate(Screen.ProductDetail.createRoute(productId))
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
                        launchSingleTop = true
                    }
                },
                onNavigateToScanCatalog = {
                    navController.navigate(Screen.ScanSlip.createRoute("catalog"))
                }
            )
        }

        // Screen 6: Reports & Revenue Intelligence Screen
        composable(Screen.Reports.route) {
            ReportsScreen(
                container = container,
                onNavigateBack = { navController.popBackStack() },
                onOpenGstExports = {
                    navController.navigate(Screen.GstHub.route) {
                        launchSingleTop = true
                    }
                },
                onViewInvoices = {
                    navController.navigate(Screen.Billing.route) {
                        launchSingleTop = true
                    }
                },
                onOpenPurchases = {
                    navController.navigate(Screen.Billing.route) {
                        launchSingleTop = true
                    }
                },
                onOpenExpenses = {
                    navController.navigate(Screen.Expenses.route) {
                        launchSingleTop = true
                    }
                }
            )
        }

        // Screen 7: GST & Tax Hub Screen
        composable(Screen.GstHub.route) {
            val activeCompany by remember { container.companyRepository.getActiveCompanyFlow() }
                .collectAsStateWithLifecycle(initialValue = container.companyRepository.cachedActiveCompany)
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
                    ) {
                        launchSingleTop = true
                    }
                }
            )
        }

        // Screen 7b: Cash & Bank (Treasury & Expenses)
        composable(Screen.CashAndBank.route) {
            val activeCompany by remember { container.companyRepository.getActiveCompanyFlow() }
                .collectAsStateWithLifecycle(initialValue = container.companyRepository.cachedActiveCompany)
            val showSubDialog = remember { androidx.compose.runtime.mutableStateOf(false) }
            CashAndBankScreen(
                companyRepository = container.companyRepository,
                treasuryRepository = container.treasuryRepository,
                onOpenSubscriptionModal = { showSubDialog.value = true },
                onNavigateBack = { navController.popBackStack() },
                onOpenExpenses = { navController.navigate(Screen.Expenses.route) }
            )
            com.digitalchopda.shared.core.designsystem.SubscriptionPlansDialog(
                isOpen = showSubDialog.value,
                currentPlanTier = activeCompany?.plan ?: "PRO",
                firmName = activeCompany?.firmName ?: "Firm",
                onDismissRequest = { showSubDialog.value = false }
            )
        }

        // Screen 7c: Dedicated Expense Manager (with AI Receipt Scan & Sec 17(5) ITC)
        composable(Screen.Expenses.route) {
            com.digitalchopda.shared.presentation.expenses.ExpensesScreen(
                container = container,
                onNavigateBack = { navController.popBackStack() },
                onScanExpenseReceipt = {
                    navController.navigate(Screen.ScanSlip.createRoute("expense"))
                }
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
                    ) {
                        launchSingleTop = true
                    }
                }
            )
        }

        // Screen 8: Settings & Customization Screen (Permanent Dock Tab 4: Settings)
        registerMainTabRoute(Screen.Settings.route, 4)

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
                    navigateToDocumentDetailDeduped(docType, docId)
                },
                onNavigateToPaymentDetail = { paymentId ->
                    navigateToPaymentDetailDeduped(paymentId)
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
                        launchSingleTop = true
                    }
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
                    navigateToDocumentDetailDeduped(docType, docId)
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
            val filePath = decodeIfStillEncoded(rawPath)
            val invoiceId = backStackEntry.arguments?.getLong("invoiceId") ?: 0L
            val rawCustomerName = backStackEntry.arguments?.getString("customerName").orEmpty()
            val customerName = decodeIfStillEncoded(rawCustomerName)
            val rawPhone = backStackEntry.arguments?.getString("customerPhone").orEmpty()
            val customerPhone = decodeIfStillEncoded(rawPhone)
            val rawNumber = backStackEntry.arguments?.getString("invoiceNumber").orEmpty()
            val invoiceNumber = decodeIfStillEncoded(rawNumber)
            val docType = backStackEntry.arguments?.getString("docType") ?: "invoice"
            val serverOrderId = backStackEntry.arguments?.getLong("serverOrderId") ?: 0L
            val reportId = decodeIfStillEncoded(backStackEntry.arguments?.getString("reportId").orEmpty())
            val fromDate = decodeIfStillEncoded(backStackEntry.arguments?.getString("fromDate").orEmpty())
            val toDate = decodeIfStillEncoded(backStackEntry.arguments?.getString("toDate").orEmpty())
            val activeCompany by remember { container.companyRepository.getActiveCompanyFlow() }
                .collectAsStateWithLifecycle(initialValue = container.companyRepository.cachedActiveCompany)
            val activeCompanyId = activeCompany?.id ?: 0L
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
