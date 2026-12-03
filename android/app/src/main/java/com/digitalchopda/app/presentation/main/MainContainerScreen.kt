package com.digitalchopda.app.presentation.main

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.digitalchopda.app.core.designsystem.SubscriptionPlansDialog
import com.digitalchopda.app.domain.model.Company
import com.digitalchopda.app.DigitalChopdaApplication
import com.digitalchopda.app.core.designsystem.DeepObsidianCanvas
import com.digitalchopda.app.presentation.billing.BillingHubScreen
import com.digitalchopda.app.presentation.dashboard.DashboardScreen
import com.digitalchopda.app.presentation.dashboard.FloatingCapsuleDock
import com.digitalchopda.app.presentation.party.PartyScreen
import com.digitalchopda.app.presentation.products.ProductsScreen
import com.digitalchopda.app.presentation.settings.SettingsScreen

/**
 * 🛸 Main Unified Container with Permanent Bottom Navigation Dock
 *
 * Hosts the 5 core modules:
 * 0 -> Chopda (Operations & Ledger Dashboard)
 * 1 -> Party (Party Master & Khata 360)
 * 2 -> Billing (Billing & Documents Hub: Invoices, Quotations, Sales Returns)
 * 3 -> Product (Catalog & Inventory)
 * 4 -> Settings (Firm Config, GST Tax Hub & Biometrics)
 *
 * Provides fluid horizontal transitions and ensures all screen contents adjust
 * cleanly within the available vertical space above the permanent dock.
 */
@Composable
fun MainContainerScreen(
    app: DigitalChopdaApplication,
    initialTab: Int = 0,
    onNavigateToLeads: () -> Unit,
    onNavigateToPartyDetail: (partyId: Long, initialTab: Int) -> Unit = { _, _ -> },
    onNavigateToProductDetail: (productId: Long) -> Unit = {},
    onNavigateToCreateInvoice: (mode: String, editId: Long) -> Unit = { _, _ -> },
    onConvertStorefrontOrderToInvoice: (storefrontOrderId: Long, partyId: Long, partyName: String, partyPhone: String) -> Unit = { _, _, _, _ -> },
    onNavigateToCreateCreditNote: () -> Unit = {},
    onNavigateToRecordPurchase: () -> Unit = {},
    onNavigateToDocumentDetail: (docType: String, docId: Long) -> Unit = { _, _ -> },
    onNavigateToPaymentDetail: (paymentId: Long) -> Unit = {},
    onNavigateToPdfViewer: (filePath: String, invoiceId: Long, customerName: String, customerPhone: String, invoiceNumber: String) -> Unit,
    onNavigateToGst: () -> Unit = {},
    onNavigateToInvoiceSettings: () -> Unit = {},
    onNavigateToCashAndBank: () -> Unit = {},
    onLogoutSuccess: () -> Unit
) {
    var currentTab by rememberSaveable { mutableIntStateOf(initialTab) }

    val activeCompanyFlowVal by remember { app.companyRepository.getActiveCompanyFlow() }.collectAsStateWithLifecycle(initialValue = app.companyRepository.cachedActiveCompany)
    val activeCompany = activeCompanyFlowVal ?: remember {
        Company(
            id = 1L,
            firmName = "DigitalChopda Firm",
            ownerName = "Admin",
            isActive = true
        )
    }

    var showSubscriptionPlansDialog by remember { mutableStateOf(false) }

    // Fetch subscription status directly from cloud on load to ensure isExpired is 100% fresh
    LaunchedEffect(activeCompany.id) {
        try {
            app.companyRepository.getSubscriptionStatus()
        } catch (_: Exception) {}
    }

    // Intercept back presses on secondary tabs to gracefully return to Chopda (Tab 0)
    BackHandler(enabled = currentTab != 0) {
        currentTab = 0
    }
    Scaffold(
        containerColor = DeepObsidianCanvas,
        bottomBar = {
            FloatingCapsuleDock(
                currentTab = currentTab,
                onTabSelect = { tabIndex ->
                    currentTab = tabIndex
                }
            )
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding()),
            color = DeepObsidianCanvas
        ) {
            AnimatedContent(
                targetState = currentTab,
                transitionSpec = {
                    (slideInVertically(
                        animationSpec = spring(
                            dampingRatio = 0.82f,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        initialOffsetY = { fullHeight -> (fullHeight * 0.08f).toInt() }
                    ) + fadeIn(
                        animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing)
                    ) + scaleIn(
                        initialScale = 0.95f,
                        animationSpec = spring(
                            dampingRatio = 0.82f,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        transformOrigin = TransformOrigin(0.5f, 1.0f)
                    )) togetherWith (
                        fadeOut(
                            animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing)
                        ) + scaleOut(
                            targetScale = 0.98f,
                            animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
                            transformOrigin = TransformOrigin(0.5f, 1.0f)
                        )
                    )
                },
                label = "PermanentDockTabTransition"
            ) { tab ->
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = DeepObsidianCanvas
                ) {
                    when (tab) {
                        0 -> DashboardScreen(
                            companyRepository = app.companyRepository,
                            billingRepository = app.billingRepository,
                            customerRepository = app.customerRepository,
                            languageManager = app.languageManager,
                            onNavigateToParty = { currentTab = 1 },
                            onNavigateToBilling = { currentTab = 2 },
                            onNavigateToStock = { currentTab = 3 },
                            onNavigateToSettings = { currentTab = 4 },
                            onNavigateToCreateInvoice = onNavigateToCreateInvoice,
                            onNavigateToRecordPurchase = onNavigateToRecordPurchase,
                            onNavigateToPartyDetail = onNavigateToPartyDetail,
                            onNavigateToDocumentDetail = onNavigateToDocumentDetail,
                            onNavigateToCashAndBank = onNavigateToCashAndBank,
                            onOpenSubscriptionModal = { showSubscriptionPlansDialog = true },
                            showBottomDock = false
                        )
                        1 -> PartyScreen(
                            customerRepository = app.customerRepository,
                            companyRepository = app.companyRepository,
                            billingRepository = app.billingRepository,
                            onNavigateBack = { currentTab = 0 },
                            onNavigateToPartyDetail = onNavigateToPartyDetail,
                            onOpenSubscriptionModal = { showSubscriptionPlansDialog = true },
                            onNavigateToLeads = onNavigateToLeads
                        )
                        2 -> BillingHubScreen(
                            companyRepository = app.companyRepository,
                            billingRepository = app.billingRepository,
                            quotationRepository = app.quotationRepository,
                            creditNoteRepository = app.creditNoteRepository,
                            customerRepository = app.customerRepository,
                            purchaseRepository = app.purchaseRepository,
                            pdfGenerator = app.pdfGenerator,
                            onNavigateToCreateInvoice = { onNavigateToCreateInvoice("invoice", 0L) },
                            onNavigateToCreateQuotation = { onNavigateToCreateInvoice("quotation", 0L) },
                            onConvertStorefrontOrderToInvoice = onConvertStorefrontOrderToInvoice,
                            onNavigateToCreateCreditNote = onNavigateToCreateCreditNote,
                            onNavigateToRecordPurchase = onNavigateToRecordPurchase,
                            onNavigateToEditPurchase = { purId -> onNavigateToCreateInvoice("purchase", purId) },
                            onOpenSubscriptionModal = { showSubscriptionPlansDialog = true },
                            onNavigateToDocumentDetail = onNavigateToDocumentDetail,
                            onNavigateToPdfViewer = onNavigateToPdfViewer,
                            onNavigateToPaymentDetail = onNavigateToPaymentDetail
                        )
                        3 -> ProductsScreen(
                            productRepository = app.productRepository,
                            companyRepository = app.companyRepository,
                            onNavigateBack = { currentTab = 0 },
                            onNavigateToProductDetail = onNavigateToProductDetail,
                            onNavigateToPdfViewer = onNavigateToPdfViewer,
                            onOpenSubscriptionModal = { showSubscriptionPlansDialog = true }
                        )
                        4 -> SettingsScreen(
                            companyRepository = app.companyRepository,
                            authRepository = app.authRepository,
                            languageManager = app.languageManager,
                            biometricAuthManager = app.biometricAuthManager,
                            onNavigateBack = { currentTab = 0 },
                            onLogoutSuccess = onLogoutSuccess,
                            onNavigateToGst = onNavigateToGst,
                            onNavigateToInvoiceSettings = onNavigateToInvoiceSettings
                        )
                        else -> DashboardScreen(
                            companyRepository = app.companyRepository,
                            billingRepository = app.billingRepository,
                            customerRepository = app.customerRepository,
                            languageManager = app.languageManager,
                            onNavigateToParty = { currentTab = 1 },
                            onNavigateToBilling = { currentTab = 2 },
                            onNavigateToStock = { currentTab = 3 },
                            onNavigateToSettings = { currentTab = 4 },
                            onNavigateToCreateInvoice = onNavigateToCreateInvoice,
                            onNavigateToRecordPurchase = onNavigateToRecordPurchase,
                            onNavigateToPartyDetail = onNavigateToPartyDetail,
                            onNavigateToDocumentDetail = onNavigateToDocumentDetail,
                            onNavigateToCashAndBank = onNavigateToCashAndBank,
                            onOpenSubscriptionModal = { showSubscriptionPlansDialog = true },
                            showBottomDock = false
                        )
                    }
                }
            }
        }
    }

    SubscriptionPlansDialog(
        isOpen = showSubscriptionPlansDialog,
        currentPlanTier = activeCompany.plan,
        firmName = activeCompany.firmName,
        onDismissRequest = { showSubscriptionPlansDialog = false }
    )
}
