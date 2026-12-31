package com.digitalchopda.shared.presentation.main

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import com.digitalchopda.shared.ChopdaAppContainer
import com.digitalchopda.shared.LocalChopdaContainer
import com.digitalchopda.shared.PlatformBackHandler
import com.digitalchopda.shared.core.designsystem.DeepObsidianCanvas
import com.digitalchopda.shared.core.designsystem.SubscriptionPlansDialog
import com.digitalchopda.shared.core.designsystem.ThemeManager
import com.digitalchopda.shared.domain.model.Company
import com.digitalchopda.shared.presentation.billing.BillingHubScreen
import com.digitalchopda.shared.presentation.dashboard.DashboardScreen
import com.digitalchopda.shared.presentation.dashboard.FloatingCapsuleDock
import com.digitalchopda.shared.presentation.party.PartyScreen
import com.digitalchopda.shared.presentation.settings.SettingsScreen

/**
 * Main Unified Container with Permanent Bottom Navigation Dock (KMP Shared)
 *
 * Hosts the 4 tab slots + elevated center Voice/Create orb:
 * 0 -> Dashboard (Executive Hero & Quick Actions)
 * 1 -> Party (Party Master & Khata 360)
 * 2 -> Billing (Billing, Documents, Products & Reports Hub)
 * 4 -> Settings (Firm Config, GST Tax Hub & Biometrics)
 * (Products is now a pushed route opened from Billing Hub / Dashboard Quick Actions.)
 */
@Composable
fun MainContainerScreen(
    container: ChopdaAppContainer = LocalChopdaContainer.current,
    initialTab: Int = 0,
    onNavigateToPartyDetail: (partyId: Long, initialTab: Int) -> Unit = { _, _ -> },
    onNavigateToProductDetail: (productId: Long) -> Unit = {},
    onNavigateToCreateInvoice: (mode: String, editId: Long) -> Unit = { _, _ -> },
    onNavigateToCloneDocument: (mode: String, docId: Long) -> Unit = { _, _ -> },
    onConvertStorefrontOrderToInvoice: (storefrontOrderId: Long, partyId: Long, partyName: String, partyPhone: String) -> Unit = { _, _, _, _ -> },
    onNavigateToCreateCreditNote: () -> Unit = {},
    onNavigateToRecordPurchase: () -> Unit = {},
    onNavigateToDocumentDetail: (docType: String, docId: Long) -> Unit = { _, _ -> },
    onNavigateToPaymentDetail: (paymentId: Long) -> Unit = {},
    onNavigateToPdfViewer: (filePath: String, invoiceId: Long, customerName: String, customerPhone: String, invoiceNumber: String, docType: String, serverOrderId: Long) -> Unit,
    onNavigateToGst: () -> Unit = {},
    onNavigateToReports: () -> Unit = {},
    onNavigateToProducts: (filter: String?, openAdd: Boolean) -> Unit = { _, _ -> },
    onNavigateToInvoiceSettings: () -> Unit = {},
    onNavigateToCashAndBank: () -> Unit = {},
    onNavigateToExpenses: () -> Unit = {},
    onNavigateToVoiceBilling: () -> Unit = {},
    onNavigateToScanSlip: (mode: String) -> Unit = {},
    onLogoutSuccess: () -> Unit
) {
    var currentTab by rememberSaveable(initialTab) { mutableIntStateOf(if (initialTab == 3) 0 else initialTab) }
    val saveableStateHolder = rememberSaveableStateHolder()

    SideEffect {
        ThemeManager.activeMainTab = currentTab
        com.digitalchopda.shared.core.telemetry.ClientTelemetryLogger.currentScreenName = when (currentTab) {
            0 -> "dashboard"
            1 -> "parties"
            2 -> "billing"
            4 -> "settings"
            else -> "dashboard"
        }
    }

    val activeCompanyFlowVal by remember { container.companyRepository.getActiveCompanyFlow() }
        .collectAsStateWithLifecycle(initialValue = container.companyRepository.cachedActiveCompany)
    val activeCompany = activeCompanyFlowVal ?: remember {
        Company(
            id = 0L,
            firmName = "DigitalChopda Firm",
            ownerName = "Admin",
            isActive = true
        )
    }

    var showSubscriptionPlansDialog by remember { mutableStateOf(false) }
    var showQuickCreateSheet by remember { mutableStateOf(false) }

    LaunchedEffect(activeCompany.id) {
        try {
            container.companyRepository.getSubscriptionStatus()
        } catch (_: Exception) {}
    }

    // Sub-screens (BillingHubScreen / ProductsScreen) manage their own sub-section back stack;
    // avoid hijacking root back navigation to force Tab 0 (Dashboard).

    Scaffold(
        containerColor = DeepObsidianCanvas,
        bottomBar = {
            FloatingCapsuleDock(
                currentTab = currentTab,
                onTabSelect = { tabIndex ->
                    currentTab = tabIndex
                },
                onCenterActionClick = { showQuickCreateSheet = true }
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
                    saveableStateHolder.SaveableStateProvider(key = "tab_$tab") {
                        when (tab) {
                            0 -> DashboardScreen(
                                companyRepository = container.companyRepository,
                                billingRepository = container.billingRepository,
                                customerRepository = container.customerRepository,
                                productRepository = container.productRepository,
                                onNavigateToParty = { currentTab = 1 },
                                onNavigateToBilling = { currentTab = 2 },
                                onNavigateToStock = { onNavigateToProducts("ALL", false) },
                                onNavigateToProducts = onNavigateToProducts,
                                onNavigateToReports = onNavigateToReports,
                                onNavigateToSettings = { currentTab = 4 },
                                onNavigateToCreateInvoice = onNavigateToCreateInvoice,
                                onNavigateToRecordPurchase = onNavigateToRecordPurchase,
                                onNavigateToPartyDetail = onNavigateToPartyDetail,
                                onNavigateToProductDetail = onNavigateToProductDetail,
                                onNavigateToDocumentDetail = onNavigateToDocumentDetail,
                                onNavigateToCashAndBank = onNavigateToCashAndBank,
                                onNavigateToExpenses = onNavigateToExpenses,
                                onNavigateToGst = onNavigateToGst,
                                onNavigateToCreateCreditNote = onNavigateToCreateCreditNote,
                                onNavigateToInvoiceSettings = onNavigateToInvoiceSettings,
                                onNavigateToVoiceBilling = onNavigateToVoiceBilling,
                                onNavigateToScanSlip = onNavigateToScanSlip,
                                onOpenSubscriptionModal = { showSubscriptionPlansDialog = true },
                                showBottomDock = false
                            )
                            1 -> PartyScreen(
                                customerRepository = container.customerRepository,
                                companyRepository = container.companyRepository,
                                billingRepository = container.billingRepository,
                                onNavigateBack = { currentTab = 0 },
                                onNavigateToPartyDetail = onNavigateToPartyDetail,
                                onOpenSubscriptionModal = { showSubscriptionPlansDialog = true }
                            )
                            2 -> BillingHubScreen(
                                companyRepository = container.companyRepository,
                                billingRepository = container.billingRepository,
                                quotationRepository = container.quotationRepository,
                                creditNoteRepository = container.creditNoteRepository,
                                customerRepository = container.customerRepository,
                                purchaseRepository = container.purchaseRepository,
                                pdfStorage = container.pdfStorage,
                                onNavigateToCreateInvoice = { onNavigateToCreateInvoice("invoice", 0L) },
                                onNavigateToCreateQuotation = { onNavigateToCreateInvoice("quotation", 0L) },
                                onConvertStorefrontOrderToInvoice = onConvertStorefrontOrderToInvoice,
                                onNavigateToCreateCreditNote = onNavigateToCreateCreditNote,
                                onNavigateToRecordPurchase = onNavigateToRecordPurchase,
                                onNavigateToEditPurchase = { purId -> onNavigateToCreateInvoice("purchase", purId) },
                                onNavigateToClonePurchase = { purId -> onNavigateToCloneDocument("purchase", purId) },
                                onOpenSubscriptionModal = { showSubscriptionPlansDialog = true },
                                onNavigateToDocumentDetail = onNavigateToDocumentDetail,
                                onNavigateToPdfViewer = onNavigateToPdfViewer,
                                onNavigateToPaymentDetail = onNavigateToPaymentDetail,
                                onNavigateToVoiceBilling = onNavigateToVoiceBilling,
                                onNavigateToScanSlip = onNavigateToScanSlip,
                                onNavigateToCashAndBank = onNavigateToCashAndBank,
                                onNavigateToGstHub = onNavigateToGst,
                                onNavigateToReports = onNavigateToReports,
                                onNavigateToProducts = onNavigateToProducts,
                                onNavigateToExpenses = onNavigateToExpenses,
                                onNavigateToParties = { currentTab = 1 },
                                onNavigateToSettings = { currentTab = 4 }
                            )
                            4 -> SettingsScreen(
                                companyRepository = container.companyRepository,
                                authRepository = container.authRepository,
                                languageManager = container.languageManager,
                                onNavigateBack = { currentTab = 0 },
                                onLogoutSuccess = onLogoutSuccess,
                                onNavigateToGst = onNavigateToGst,
                                onNavigateToInvoiceSettings = onNavigateToInvoiceSettings,
                                onNavigateToCashAndBank = onNavigateToCashAndBank,
                                onNavigateToExpenses = onNavigateToExpenses,
                                onNavigateToVoiceBilling = onNavigateToVoiceBilling,
                                onNavigateToScanSlip = onNavigateToScanSlip
                            )
                            else -> DashboardScreen(
                                companyRepository = container.companyRepository,
                                billingRepository = container.billingRepository,
                                customerRepository = container.customerRepository,
                                productRepository = container.productRepository,
                                onNavigateToParty = { currentTab = 1 },
                                onNavigateToBilling = { currentTab = 2 },
                                onNavigateToStock = { onNavigateToProducts("ALL", false) },
                                onNavigateToProducts = onNavigateToProducts,
                                onNavigateToReports = onNavigateToReports,
                                onNavigateToSettings = { currentTab = 4 },
                                onNavigateToCreateInvoice = onNavigateToCreateInvoice,
                                onNavigateToRecordPurchase = onNavigateToRecordPurchase,
                                onNavigateToPartyDetail = onNavigateToPartyDetail,
                                onNavigateToProductDetail = onNavigateToProductDetail,
                                onNavigateToDocumentDetail = onNavigateToDocumentDetail,
                                onNavigateToCashAndBank = onNavigateToCashAndBank,
                                onNavigateToExpenses = onNavigateToExpenses,
                                onNavigateToGst = onNavigateToGst,
                                onNavigateToCreateCreditNote = onNavigateToCreateCreditNote,
                                onNavigateToInvoiceSettings = onNavigateToInvoiceSettings,
                                onNavigateToVoiceBilling = onNavigateToVoiceBilling,
                                onNavigateToScanSlip = onNavigateToScanSlip,
                                onOpenSubscriptionModal = { showSubscriptionPlansDialog = true },
                                showBottomDock = false
                            )
                        }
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

    if (showQuickCreateSheet) {
        com.digitalchopda.shared.presentation.dashboard.QuickCreateChoiceSheet(
            onDismiss = { showQuickCreateSheet = false },
            onVoiceBilling = {
                showQuickCreateSheet = false
                if (activeCompany.isExpired) showSubscriptionPlansDialog = true
                else onNavigateToVoiceBilling()
            },
            onScanBill = {
                showQuickCreateSheet = false
                if (activeCompany.isExpired) showSubscriptionPlansDialog = true
                else onNavigateToScanSlip("sales_bill")
            },
            onManualInvoice = {
                showQuickCreateSheet = false
                if (activeCompany.isExpired) showSubscriptionPlansDialog = true
                else onNavigateToCreateInvoice("invoice", 0L)
            },
            onQuotation = {
                showQuickCreateSheet = false
                if (activeCompany.isExpired) showSubscriptionPlansDialog = true
                else onNavigateToCreateInvoice("quotation", 0L)
            },
            onPurchaseBill = {
                showQuickCreateSheet = false
                if (activeCompany.isExpired) showSubscriptionPlansDialog = true
                else onNavigateToRecordPurchase()
            }
        )
    }
}
