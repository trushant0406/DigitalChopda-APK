package com.digitalchopda.shared.presentation.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.History
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.text.style.TextOverflow
import com.digitalchopda.shared.core.designsystem.BrandAccentSoft
import com.digitalchopda.shared.core.designsystem.CoralGradientButton
import com.digitalchopda.shared.core.designsystem.EmeraldJamaBg
import com.digitalchopda.shared.core.designsystem.SubscriptionPlansDialog
import com.digitalchopda.shared.core.designsystem.SubscriptionStatusCard
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalchopda.shared.ChopdaAppContainer
import com.digitalchopda.shared.LocalChopdaContainer
import com.digitalchopda.shared.PrinterDeviceInfo
import com.digitalchopda.shared.ThermalPrinterDriver
import com.digitalchopda.shared.deviceUniqueId
import com.digitalchopda.shared.getDevicePlatformKey
import com.digitalchopda.shared.platformUrlEncode
import com.digitalchopda.shared.rememberBluetoothPermissionRequester
import com.digitalchopda.shared.core.designsystem.BorderStrokeDark
import com.digitalchopda.shared.core.designsystem.BorderStrokeLight
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.ChopdaCard
import com.digitalchopda.shared.core.designsystem.ChopdaModalDialog
import com.digitalchopda.shared.core.designsystem.ChopdaSegmentedControl
import com.digitalchopda.shared.core.designsystem.ChopdaTabOption
import com.digitalchopda.shared.core.designsystem.DangerRed
import com.digitalchopda.shared.core.designsystem.DarkNavy
import com.digitalchopda.shared.core.designsystem.DeepObsidianCanvas
import com.digitalchopda.shared.core.designsystem.ElevatedSlate
import com.digitalchopda.shared.core.designsystem.EmeraldJama
import com.digitalchopda.shared.core.designsystem.EmeraldJamaInk
import com.digitalchopda.shared.core.designsystem.RubyUdhar
import com.digitalchopda.shared.core.designsystem.RubyUdharBg
import com.digitalchopda.shared.core.designsystem.RubyUdharBorder
import com.digitalchopda.shared.core.designsystem.RubyUdharInk
import com.digitalchopda.shared.core.designsystem.WarningAmber
import com.digitalchopda.shared.core.designsystem.getAvatarColors
import com.digitalchopda.shared.core.designsystem.MidnightCardSurface
import com.digitalchopda.shared.core.designsystem.StatusPill
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextPrimary
import com.digitalchopda.shared.core.designsystem.TextSubtle
import com.digitalchopda.shared.core.designsystem.TextWhite
import com.digitalchopda.shared.core.designsystem.bouncyClick
import com.digitalchopda.shared.core.localization.AppLanguage
import com.digitalchopda.shared.core.localization.LanguageManager
import com.digitalchopda.shared.core.localization.LocalAppStrings
import com.digitalchopda.shared.data.repository.AuthRepository
import com.digitalchopda.shared.data.repository.CompanyRepository
import com.digitalchopda.shared.domain.model.Company
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    companyRepository: CompanyRepository,
    authRepository: AuthRepository,
    languageManager: LanguageManager,
    onNavigateBack: () -> Unit,
    onLogoutSuccess: () -> Unit,
    showBackButton: Boolean = false,
    onNavigateToGst: () -> Unit = {},
    onNavigateToInvoiceSettings: () -> Unit = {},
    container: ChopdaAppContainer = LocalChopdaContainer.current
) {
    val scope = rememberCoroutineScope()
    val strings = LocalAppStrings.current
    val currentLang by languageManager.currentLanguage.collectAsState()
    val isBiometricEnabled by container.tokenStorage.biometricEnabledFlow.collectAsState()
    var versionCheckResult by remember { mutableStateOf<com.digitalchopda.shared.network.ApiAppVersionResponse?>(null) }
    var leaseStatusText by remember { mutableStateOf("Tap to verify active offline invoice range") }

    val activeCompanyFlowVal by remember { companyRepository.getActiveCompanyFlow() }.collectAsState(initial = companyRepository.cachedActiveCompany)
    var activeCompany by remember {
        mutableStateOf(
            Company(
                id = 1L,
                firmName = "My Business",
                ownerName = "Admin User",
                gstin = "",
                phone = "9876543210",
                address = "Surat",
                isActive = true,
                invoicePrefix = "INV-"
            )
        )
    }
    LaunchedEffect(activeCompanyFlowVal) {
        activeCompanyFlowVal?.let { activeCompany = it }
    }

    var waStatusText by remember { mutableStateOf("CHECKING...") }
    var isWaChecking by remember { mutableStateOf(false) }

    fun refreshWaStatus(silent: Boolean = false, showToast: Boolean = false) {
        scope.launch {
            if (!silent) isWaChecking = true
            val res = companyRepository.getSettingsStatus()
            if (!silent) isWaChecking = false
            if (res.isSuccess) {
                val s = res.getOrNull()
                val nextStatus = s?.whatsappWebStatus
                    ?: if (s?.whatsappConfigured == true) "CONNECTED" else "DISCONNECTED"
                waStatusText = nextStatus
                if (s?.whatsappBotEnabled != null && s.whatsappBotEnabled != activeCompany.whatsappBotEnabled) {
                    activeCompany = activeCompany.copy(whatsappBotEnabled = s.whatsappBotEnabled)
                }
                if (showToast) {
                    container.feedbackDriver.showToast("WhatsApp status: $nextStatus")
                }
            } else if (waStatusText == "CHECKING..." || !silent) {
                waStatusText = "NATIVE_MODE"
            }
        }
    }

    var subscriptionStatus by remember { mutableStateOf<com.digitalchopda.shared.network.ApiSubscriptionStatusResponse?>(null) }
    var showPlansDialog by remember { mutableStateOf(false) }
    var isCompaniesExpanded by remember { mutableStateOf(false) }
    var showActivityLogDialog by remember { mutableStateOf(false) }

    fun refreshSubscriptionStatus() {
        scope.launch {
            val subRes = companyRepository.getSubscriptionStatus()
            if (subRes.isSuccess) {
                subscriptionStatus = subRes.getOrNull()
            }
        }
    }

    LaunchedEffect(Unit) {
        try {
            companyRepository.syncCompaniesWithServer()
        } catch (_: Exception) {}
        refreshWaStatus()
        refreshSubscriptionStatus()
    }

    LaunchedEffect(activeCompany.id) {
        refreshSubscriptionStatus()
    }

    LaunchedEffect(Unit) {
        com.digitalchopda.shared.core.network.SyncCoordinator.events.collect { event ->
            when (event.entity) {
                "businesses", "business", "settings", "subscription", "whatsapp" -> {
                    try {
                        companyRepository.syncCompaniesWithServer()
                    } catch (_: Exception) {}
                    refreshWaStatus(silent = true)
                    refreshSubscriptionStatus()
                }
            }
        }
    }

    val companies by remember { companyRepository.getAllCompanies() }.collectAsState(initial = emptyList())
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }
    var showAddCompanyDialog by remember { mutableStateOf(false) }
    var showEditCompanyDialog by remember { mutableStateOf(false) }
    var showInvoicePrefixDialog by remember { mutableStateOf(false) }
    var showUpiVpaDialog by remember { mutableStateOf(false) }
    var showPrinterDialog by remember { mutableStateOf(false) }
    var lockedSettingsFeature by remember { mutableStateOf<Triple<String, String, String>?>(null) }

    var soundboxEnabled by remember { mutableStateOf(container.tokenStorage.isSoundboxEnabled()) }
    var printerRollWidth by remember { mutableStateOf(container.tokenStorage.getPrinterRollWidth()) }

    val displayCompanies = if (companies.isNotEmpty()) companies else listOf(activeCompany)

    Scaffold(
        containerColor = DeepObsidianCanvas,
        contentWindowInsets = if (showBackButton) {
            androidx.compose.material3.ScaffoldDefaults.contentWindowInsets
        } else {
            com.digitalchopda.shared.core.designsystem.ChopdaLayoutTokens.nestedTabScaffoldInsets()
        },
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = strings.settingsTitle.ifEmpty { "Settings & Business Profile" },
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    color = DarkNavy,
                                    letterSpacing = 0.5.sp,
                                    fontSize = 16.sp
                                )
                            )
                            Text(
                                text = "${activeCompany.firmName.ifEmpty { "My Business" }} • Business Configuration",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = TextMuted,
                                    fontSize = 11.sp
                                )
                            )
                        }
                    },
                    navigationIcon = {
                        if (showBackButton) {
                            IconButton(onClick = onNavigateBack) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = DarkNavy
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MidnightCardSurface
                    )
                )
                HorizontalDivider(color = BorderStrokeDark, thickness = 0.8.dp)
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 14.dp),
            contentPadding = PaddingValues(
                top = 10.dp,
                bottom = com.digitalchopda.shared.core.designsystem.ChopdaLayoutTokens.TabListBottomPadding
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // ─── 1. EXECUTIVE MERCHANT PROFILE CARD ───
            item {
                ChopdaCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 14.dp,
                    borderColor = BorderStrokeDark,
                    backgroundColor = MidnightCardSurface,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            val (compAvatarBg, compAvatarText) = getAvatarColors(activeCompany.firmName)
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(compAvatarBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = activeCompany.firmName.take(2).uppercase().ifEmpty { "MB" },
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Black,
                                        color = compAvatarText,
                                        fontSize = 16.sp
                                    )
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = activeCompany.firmName.ifEmpty { "My Business" },
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = DarkNavy,
                                            fontSize = 15.sp
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(EmeraldJamaBg)
                                            .border(0.8.dp, EmeraldJama.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.CheckCircle,
                                                contentDescription = null,
                                                tint = EmeraldJama,
                                                modifier = Modifier.size(10.dp)
                                            )
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text(
                                                text = "Active",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = EmeraldJama,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }

                                    val planTier = (subscriptionStatus?.effectivePlanTier?.takeIf { it.isNotBlank() } ?: activeCompany.plan)
                                        .uppercase()
                                        .ifBlank { "STARTER" }
                                    val (planBg, planBorder, planText) = when (planTier) {
                                        "ENTERPRISE" -> Triple(com.digitalchopda.shared.core.designsystem.AccentPurpleBg, com.digitalchopda.shared.core.designsystem.AccentPurpleBorder, com.digitalchopda.shared.core.designsystem.AccentPurpleInk)
                                        "GROWTH PRO", "PRO" -> Triple(com.digitalchopda.shared.core.designsystem.WarningAmberBg, com.digitalchopda.shared.core.designsystem.WarningAmberBorder, com.digitalchopda.shared.core.designsystem.WarningAmberInk)
                                        else -> Triple(BrandAccentSoft, com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueBorder, com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(planBg)
                                            .border(0.8.dp, planBorder, RoundedCornerShape(6.dp))
                                            .clickable { showPlansDialog = true }
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = if (planTier == "PRO" || planTier == "GROWTH PRO") "GROWTH PRO" else planTier,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = planText,
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.Black
                                            ),
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                                if (activeCompany.ownerName.isNotBlank() && !activeCompany.ownerName.equals(activeCompany.firmName, ignoreCase = true) && !activeCompany.ownerName.equals("Admin User", ignoreCase = true)) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Owner: ${activeCompany.ownerName}",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(top = 2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Phone,
                                        contentDescription = null,
                                        tint = TextSubtle,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = activeCompany.phone.ifEmpty { "Add business phone" },
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = if (activeCompany.phone.isEmpty()) com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk else TextMuted,
                                            fontSize = 11.sp
                                        ),
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Interactive Edit Button
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(ElevatedSlate)
                                .border(1.dp, BorderStrokeDark, RoundedCornerShape(8.dp))
                                .clickable {
                                    if (activeCompany.isExpired) {
                                        showPlansDialog = true
                                    } else {
                                        showEditCompanyDialog = true
                                    }
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit Profile",
                                    tint = BrandPrimaryBlue,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "Edit",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = BrandPrimaryBlue,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp
                                    )
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = BorderStrokeDark, thickness = 0.8.dp)
                    Spacer(modifier = Modifier.height(8.dp))

                    // Compact Merchant Meta Badges
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = TextSubtle,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = activeCompany.address.ifEmpty { "Surat, Gujarat" },
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = TextSubtle,
                                    fontSize = 11.5.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    StatusPill(
                        text = if (activeCompany.gstin.isNotEmpty()) "GSTIN: ${activeCompany.gstin}" else "Prefix: ${activeCompany.invoicePrefix}",
                        textColor = BrandPrimaryBlue,
                        backgroundColor = BrandAccentSoft
                    )
                }
            }

            // ─── 1.5 SUBSCRIPTION & PLAN MANAGEMENT ───
            item {
                SubscriptionStatusCard(
                    planTier = subscriptionStatus?.effectivePlanTier ?: activeCompany.plan,
                    status = subscriptionStatus?.effectiveStatus ?: if (activeCompany.isExpired) "EXPIRED" else "TRIAL",
                    daysLeft = subscriptionStatus?.effectiveDaysLeft ?: 28,
                    isExpired = subscriptionStatus?.isExpired ?: activeCompany.isExpired,
                    onUpgradeClick = { showPlansDialog = true }
                )
            }

            // ─── 2. LINKED BUSINESSES (MULTI-FIRM DROPDOWN ACCORDION) ───
            item {
                ChopdaCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 14.dp,
                    borderColor = BorderStrokeDark,
                    backgroundColor = MidnightCardSurface
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Expandable Header Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { isCompaniesExpanded = !isCompaniesExpanded }
                                .padding(horizontal = 14.dp, vertical = 13.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(BrandAccentSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Business,
                                        contentDescription = null,
                                        tint = BrandPrimaryBlue,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "My Registered Companies (${displayCompanies.size})",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = DarkNavy,
                                                fontSize = 13.5.sp
                                            )
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Active: ${activeCompany.firmName.ifEmpty { "My Firm" }} • ${if (isCompaniesExpanded) "Tap to collapse" else "Tap to view & switch"}",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = TextSubtle,
                                            fontSize = 11.sp
                                        )
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                // Add Firm Action
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(ElevatedSlate)
                                        .border(0.8.dp, BorderStrokeDark, RoundedCornerShape(6.dp))
                                        .clickable {
                                            if (activeCompany.isExpired) {
                                                showPlansDialog = true
                                            } else {
                                                val limitMsg = com.digitalchopda.shared.core.designsystem.checkCompanyCreationLimitMessage(
                                                    planTier = subscriptionStatus?.effectivePlanTier ?: activeCompany.plan,
                                                    subscriptionStatus = subscriptionStatus?.effectiveStatus,
                                                    currentCompanyCount = displayCompanies.size
                                                )
                                                if (limitMsg != null) {
                                                    container.feedbackDriver.showToast(limitMsg, isError = true)
                                                    showPlansDialog = true
                                                } else {
                                                    showAddCompanyDialog = true
                                                }
                                            }
                                        }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = "Add Firm",
                                            tint = BrandPrimaryBlue,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = "Add",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = BrandPrimaryBlue,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.5.sp
                                            )
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Icon(
                                    imageVector = if (isCompaniesExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                    contentDescription = if (isCompaniesExpanded) "Collapse" else "Expand",
                                    tint = TextMuted,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        // Accordion Dropdown Content
                        AnimatedVisibility(
                            visible = isCompaniesExpanded,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                HorizontalDivider(color = BorderStrokeDark, thickness = 0.8.dp)

                                displayCompanies.forEachIndexed { index, comp ->
                                    val isActive = comp.id == activeCompany.id || (activeCompany.firmName == comp.firmName)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(if (isActive) BrandAccentSoft else Color.Transparent)
                                            .clickable {
                                                if (!isActive) {
                                                    scope.launch {
                                                        companyRepository.switchActiveCompany(comp.id)
                                                        activeCompany = comp
                                                        container.feedbackDriver.showToast("Switched active business to ${comp.firmName}")
                                                    }
                                                }
                                            }
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            val (avatarBg, avatarText) = getAvatarColors(comp.firmName)
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(avatarBg),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = comp.firmName.take(2).uppercase(),
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        color = avatarText,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 12.sp
                                                    )
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text(
                                                    text = comp.firmName,
                                                    style = MaterialTheme.typography.titleSmall.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        color = DarkNavy,
                                                        fontSize = 13.5.sp
                                                    )
                                                )
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = if (comp.gstin.isNotEmpty()) "GSTIN: ${comp.gstin}" else "Prefix: ${comp.invoicePrefix.ifEmpty { "INV" }} • Owner: ${comp.ownerName.ifEmpty { "Merchant" }}",
                                                    style = MaterialTheme.typography.bodySmall.copy(
                                                        color = TextSubtle,
                                                        fontSize = 11.sp
                                                    )
                                                )
                                            }
                                        }

                                        if (isActive) {
                                            StatusPill(
                                                text = "Active",
                                                textColor = EmeraldJama,
                                                backgroundColor = EmeraldJamaBg
                                            )
                                        } else {
                                            Text(
                                                text = "Switch ›",
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    color = BrandPrimaryBlue,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.5.sp
                                                )
                                            )
                                        }
                                    }

                                    if (index < displayCompanies.size - 1) {
                                        HorizontalDivider(color = BorderStrokeDark, thickness = 0.8.dp)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ─── 4. POS, BILLING & HARDWARE PREFERENCES ───
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "POS, BILLING & HARDWARE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextSubtle,
                            letterSpacing = 1.1.sp,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        ),
                        modifier = Modifier.padding(start = 2.dp, bottom = 4.dp)
                    )

                    ChopdaCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 14.dp,
                        borderColor = BorderStrokeDark,
                        backgroundColor = MidnightCardSurface
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                            // Dedicated Enterprise Invoice & PDF Customization Sub-Screen
                            SettingsRowItem(
                                icon = Icons.Default.Receipt,
                                iconTint = BrandPrimaryBlue,
                                title = "Invoice, PDF Format & Customization",
                                subtitle = "Format: ${formatPdfTemplateLabel(activeCompany.invoiceTemplate)} • Prefix: ${activeCompany.invoicePrefix.ifEmpty { "INV-" }} • Columns, Signature & Terms",
                                trailingText = "CUSTOMIZE ›",
                                onClick = {
                                    if (activeCompany.isExpired) showPlansDialog = true
                                    else onNavigateToInvoiceSettings()
                                }
                            )

                            HorizontalDivider(color = BorderStrokeDark, modifier = Modifier.padding(vertical = 8.dp))

                            // Invoice Series & Prefix
                            SettingsRowItem(
                                icon = Icons.Default.Receipt,
                                title = "Invoice Series & Prefix",
                                subtitle = "Prefix: \"${activeCompany.invoicePrefix.ifEmpty { "INV" }}\" • Auto-incrementing lease numbers",
                                trailingText = activeCompany.invoicePrefix.ifEmpty { "INV" },
                                onClick = { if (activeCompany.isExpired) showPlansDialog = true else showInvoicePrefixDialog = true }
                            )

                            HorizontalDivider(color = BorderStrokeDark, modifier = Modifier.padding(vertical = 8.dp))

                            // Bank Account & UPI Payment Details
                            SettingsRowItem(
                                icon = Icons.Default.QrCode,
                                title = "Bank & UPI Payment Details",
                                subtitle = if (activeCompany.upiVpa.isNotEmpty() || activeCompany.bankName.isNotEmpty()) {
                                    val parts = mutableListOf<String>()
                                    if (activeCompany.bankName.isNotEmpty()) parts.add(activeCompany.bankName)
                                    if (activeCompany.bankAccountNo.isNotEmpty()) parts.add("A/C: ****${activeCompany.bankAccountNo.takeLast(4)}")
                                    if (activeCompany.bankIfsc.isNotEmpty()) parts.add("IFSC: ${activeCompany.bankIfsc}")
                                    if (activeCompany.upiVpa.isNotEmpty()) parts.add("UPI: ${activeCompany.upiVpa}")
                                    parts.joinToString(" • ")
                                } else "Tap to configure Bank Account, IFSC & UPI VPA for bills",
                                trailingText = if (activeCompany.upiVpa.isNotEmpty() || activeCompany.bankName.isNotEmpty()) "CONFIGURED" else "CONFIGURE",
                                onClick = { if (activeCompany.isExpired) showPlansDialog = true else showUpiVpaDialog = true }
                            )

                            HorizontalDivider(color = BorderStrokeDark, modifier = Modifier.padding(vertical = 8.dp))

                            // Bluetooth Thermal Printer (ESC/POS)
                            SettingsRowItem(
                                icon = Icons.Default.Print,
                                title = "Thermal Receipt Printer (ESC/POS)",
                                subtitle = "${printerRollWidth}mm Roll • Bluetooth SPP paired printers",
                                trailingText = "${printerRollWidth}mm",
                                onClick = { showPrinterDialog = true }
                            )

                            HorizontalDivider(color = BorderStrokeDark, modifier = Modifier.padding(vertical = 8.dp))

                            // Auto Round-Off Grand Total Toggle
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(ElevatedSlate)
                                            .border(1.dp, BorderStrokeDark, RoundedCornerShape(8.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Calculate,
                                            contentDescription = null,
                                            tint = EmeraldJama,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "Auto Round-Off Grand Total",
                                            color = TextWhite,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.5.sp
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = if (activeCompany.autoRoundOff) "Round final invoice to nearest ₹1" else "Keep exact decimals (paise totals without rounding)",
                                            color = TextMuted,
                                            fontSize = 11.5.sp,
                                            lineHeight = 15.sp
                                        )
                                    }
                                }

                                Switch(
                                    checked = activeCompany.autoRoundOff,
                                    onCheckedChange = { isEnabled ->
                                        if (activeCompany.isExpired) {
                                            showPlansDialog = true
                                        } else {
                                            scope.launch {
                                                val updated = activeCompany.copy(autoRoundOff = isEnabled)
                                                companyRepository.updateCompany(updated)
                                                activeCompany = updated
                                                container.feedbackDriver.showToast(
                                                    if (isEnabled) "Auto Round-Off Enabled (Nearest ₹1)" else "Auto Round-Off Disabled (Exact Decimals)"
                                                )
                                            }
                                        }
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = EmeraldJama,
                                        uncheckedThumbColor = TextMuted,
                                        uncheckedTrackColor = ElevatedSlate
                                    )
                                )
                            }

                            HorizontalDivider(color = BorderStrokeDark, modifier = Modifier.padding(vertical = 8.dp))

                            SettingsRowItem(
                                icon = androidx.compose.material.icons.Icons.Default.Assessment,
                                iconTint = BrandPrimaryBlue,
                                title = "GST Filing, E-Way & CA Reports Hub",
                                subtitle = "GSTR-1/2B/3B, JSON/Excel exports & pre-filing audit",
                                trailingText = "OPEN ›",
                                onClick = onNavigateToGst
                            )

                            HorizontalDivider(color = BorderStrokeDark, modifier = Modifier.padding(vertical = 8.dp))

                            SettingsRowItem(
                                icon = androidx.compose.material.icons.Icons.Default.QrCode,
                                iconTint = EmeraldJama,
                                title = "Invoice Numbering & Series",
                                subtitle = leaseStatusText.replace("Leased:", "Active Series:").replace("Active Block:", "Active Series:"),
                                trailingText = "REFRESH",
                                onClick = {
                                    scope.launch {
                                        val api = container.apiService
                                        val deviceId = deviceUniqueId()
                                        try {
                                            val res = api.getCurrentLease(deviceId)
                                            if (res.isSuccessful && res.body() != null) {
                                                val b = res.body()!!
                                                val summary = "${b.prefix ?: "DC"}/${b.financialYear ?: "26-27"} (${b.rangeStart ?: 0}-${b.rangeEnd ?: 0})"
                                                leaseStatusText = "Active Block: $summary"
                                                container.feedbackDriver.showToast("✓ $leaseStatusText")
                                            } else {
                                                val acq = api.acquireLease(com.digitalchopda.shared.network.ApiLeaseRequest(deviceId = deviceId))
                                                if (acq.isSuccessful && acq.body() != null) {
                                                    val b = acq.body()!!
                                                    leaseStatusText = "Leased: ${b.prefix ?: "DC"}/${b.financialYear ?: "26-27"} (${b.rangeStart ?: 0}-${b.rangeEnd ?: 0})"
                                                    container.feedbackDriver.showToast("✓ $leaseStatusText")
                                                } else {
                                                    leaseStatusText = "Online mode (sequential server numbering)"
                                                    container.feedbackDriver.showToast(leaseStatusText)
                                                }
                                            }
                                        } catch (e: Exception) {
                                            leaseStatusText = "Check failed: ${e.message}"
                                        }
                                    }
                                }
                            )

                            HorizontalDivider(color = BorderStrokeDark, modifier = Modifier.padding(vertical = 8.dp))

                            // Retail Counter Soundbox & Chimes
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(ElevatedSlate)
                                            .border(1.dp, BorderStrokeDark, RoundedCornerShape(8.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = null,
                                            tint = BrandPrimaryBlue,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "Counter Soundbox Chimes",
                                            color = DarkNavy,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.sp
                                        )
                                        Spacer(modifier = Modifier.height(1.dp))
                                        Text(
                                            text = if (soundboxEnabled) "Instant auditory chimes on payment & billing" else "Audio confirmation is disabled",
                                            color = TextSubtle,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontSize = 11.5.sp
                                        )
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(ElevatedSlate)
                                            .border(1.dp, BorderStrokeDark, RoundedCornerShape(6.dp))
                                            .clickable {
                                                container.soundEffectsDriver.playSuccess()
                                                container.feedbackDriver.showToast("🔔 Soundbox Payment Chime Tested!")
                                            }
                                            .padding(horizontal = 8.dp, vertical = 5.dp)
                                    ) {
                                        Text(
                                            text = "Test",
                                            color = BrandPrimaryBlue,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.5.sp
                                        )
                                    }

                                    Switch(
                                        checked = soundboxEnabled,
                                        onCheckedChange = { isEnabled ->
                                            soundboxEnabled = isEnabled
                                            container.tokenStorage.setSoundboxEnabled(isEnabled)
                                            if (isEnabled) {
                                                container.soundEffectsDriver.playSuccess()
                                            }
                                            container.feedbackDriver.showToast(
                                                if (isEnabled) "Soundbox Chimes Enabled" else "Soundbox Chimes Muted"
                                            )
                                        },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = Color.White,
                                            checkedTrackColor = BrandPrimaryBlue,
                                            uncheckedTrackColor = ElevatedSlate
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ─── 5. SECURITY & APPEARANCE ───
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "SECURITY & APPEARANCE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextSubtle,
                            letterSpacing = 1.1.sp,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        ),
                        modifier = Modifier.padding(start = 2.dp, bottom = 4.dp)
                    )

                    ChopdaCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 14.dp,
                        borderColor = BorderStrokeDark,
                        backgroundColor = MidnightCardSurface
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                            // Single-row Appearance selector [Light | Dark | Auto]
                            val activeThemeMode = com.digitalchopda.shared.core.designsystem.ThemeManager.themeMode
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Appearance",
                                        color = DarkNavy,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = "${activeThemeMode.label} Mode",
                                        color = TextSubtle,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontSize = 11.5.sp
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(ElevatedSlate)
                                        .border(1.dp, BorderStrokeDark, RoundedCornerShape(8.dp))
                                        .padding(2.dp),
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    com.digitalchopda.shared.core.designsystem.AppThemeMode.entries.forEach { mode ->
                                        val isSelected = activeThemeMode == mode
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(if (isSelected) BrandPrimaryBlue else Color.Transparent)
                                                .clickable {
                                                    com.digitalchopda.shared.core.designsystem.ThemeManager.updateThemeMode(mode)
                                                }
                                                .padding(horizontal = 9.dp, vertical = 5.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = mode.label,
                                                color = if (isSelected) Color.White else DarkNavy,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                fontSize = 11.5.sp
                                            )
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(color = BorderStrokeDark, modifier = Modifier.padding(vertical = 8.dp))

                            // Single-row language segmented pill
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(ElevatedSlate)
                                            .border(1.dp, BorderStrokeDark, RoundedCornerShape(8.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Language,
                                            contentDescription = null,
                                            tint = BrandPrimaryBlue,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "App Language",
                                            color = DarkNavy,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.sp
                                        )
                                        Spacer(modifier = Modifier.height(1.dp))
                                        Text(
                                            text = currentLang.displayName,
                                            color = TextSubtle,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontSize = 11.5.sp
                                        )
                                    }
                                }

                                // Segmented Pill [EN | GJ | HI]
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(ElevatedSlate)
                                        .border(1.dp, BorderStrokeDark, RoundedCornerShape(8.dp))
                                        .padding(2.dp),
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    val langOptions = listOf(
                                        Triple("EN", AppLanguage.ENGLISH, "English"),
                                        Triple("GJ", AppLanguage.GUJARATI, "ગુજરાતી"),
                                        Triple("HI", AppLanguage.HINDI, "हिन्दी")
                                    )

                                    langOptions.forEach { (code, lang, _) ->
                                        val isSelected = currentLang == lang
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(if (isSelected) BrandPrimaryBlue else Color.Transparent)
                                                .clickable {
                                                    languageManager.setLanguage(lang)
                                                    container.feedbackDriver.showToast("Language changed to ${lang.displayName}")
                                                }
                                                .padding(horizontal = 10.dp, vertical = 5.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = code,
                                                color = if (isSelected) Color.White else DarkNavy,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                fontSize = 12.sp
                                            )
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(color = BorderStrokeDark, modifier = Modifier.padding(vertical = 8.dp))

                            // Security & Biometric Lock Toggle
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(ElevatedSlate)
                                            .border(1.dp, BorderStrokeDark, RoundedCornerShape(8.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Fingerprint,
                                            contentDescription = null,
                                            tint = BrandPrimaryBlue,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = strings.biometricLockLabel.ifEmpty { "Biometric Security Lock" },
                                            color = DarkNavy,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.sp
                                        )
                                        Text(
                                            text = strings.biometricLockSubtitle.ifEmpty { "Require fingerprint/face to open app" },
                                            color = TextSubtle,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontSize = 11.5.sp
                                        )
                                    }
                                }
                                Switch(
                                    checked = isBiometricEnabled,
                                    onCheckedChange = { isEnabled ->
                                        container.tokenStorage.setBiometricEnabled(isEnabled)
                                        container.feedbackDriver.showToast(
                                            if (isEnabled) "🔐 Biometric Lock Enabled" else "🔓 Biometric Lock Disabled"
                                        )
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = BrandPrimaryBlue,
                                        uncheckedTrackColor = ElevatedSlate
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // ─── 5.5 WHATSAPP CLOUD BOT & AUTOMATED DISPATCH ───
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "WHATSAPP & COMMUNICATION AUTOMATION",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextSubtle,
                            letterSpacing = 1.1.sp,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        ),
                        modifier = Modifier.padding(start = 2.dp, bottom = 4.dp)
                    )

                    ChopdaCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 14.dp,
                        borderColor = BorderStrokeDark,
                        backgroundColor = MidnightCardSurface
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color(0xFF25D366).copy(alpha = 0.15f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("🤖", fontSize = 20.sp)
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "WhatsApp Cloud Bot Service",
                                            color = DarkNavy,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.5.sp
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "Cloud automated messaging engine",
                                            color = TextSubtle,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                                val (badgeText, badgeColor, badgeBg) = when (waStatusText.uppercase()) {
                                    "CONNECTED" -> Triple("CONNECTED", com.digitalchopda.shared.core.designsystem.EmeraldJamaInk, EmeraldJamaBg)
                                    "QR_READY" -> Triple("SCAN QR", com.digitalchopda.shared.core.designsystem.WarningAmberInk, com.digitalchopda.shared.core.designsystem.WarningAmberBg)
                                    "INITIALIZING" -> Triple("STARTING", com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk, BrandAccentSoft)
                                    "DISCONNECTED", "LOGGED_OUT" -> Triple("OFFLINE", com.digitalchopda.shared.core.designsystem.RubyUdharInk, RubyUdharBg)
                                    "CHECKING..." -> Triple("CHECKING", com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk, BrandAccentSoft)
                                    else -> Triple("DEVICE MODE", com.digitalchopda.shared.core.designsystem.EmeraldJamaInk, EmeraldJamaBg)
                                }
                                StatusPill(
                                    text = badgeText,
                                    textColor = badgeColor,
                                    backgroundColor = badgeBg
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = BorderStrokeDark, thickness = 0.8.dp)
                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Cloud Bot: $waStatusText",
                                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                    )
                                    Text(
                                        text = when (waStatusText.uppercase()) {
                                            "CONNECTED" -> "Cloud bot is online and ready to auto-dispatch bills"
                                            "QR_READY" -> "Scan QR code in Web Dashboard Settings to link WhatsApp"
                                            "INITIALIZING" -> "Starting WhatsApp Web socket..."
                                            "DISCONNECTED", "LOGGED_OUT" -> "WhatsApp session offline — direct device sharing active"
                                            else -> "Direct WhatsApp sharing is active"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 11.sp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(ElevatedSlate)
                                        .border(1.dp, BorderStrokeDark, RoundedCornerShape(8.dp))
                                        .clickable(enabled = !isWaChecking) {
                                            refreshWaStatus(silent = false, showToast = true)
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (isWaChecking) {
                                            CircularProgressIndicator(modifier = Modifier.size(12.dp), strokeWidth = 1.5.dp, color = BrandPrimaryBlue)
                                            Spacer(modifier = Modifier.width(6.dp))
                                        }
                                        Text(
                                            text = "Refresh Status",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = BrandPrimaryBlue,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.5.sp
                                            )
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = BorderStrokeDark, thickness = 0.8.dp)
                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    val isEnterpriseUnlocked = com.digitalchopda.shared.core.designsystem.PlanFeatureGate.isEnterprisePlan(activeCompany.plan, activeCompany.isExpired)
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "Automated Dispatch Bot",
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                color = DarkNavy,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp
                                            )
                                        )
                                        if (!isEnterpriseUnlocked) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(Color(0xFFFEF3C7))
                                                    .border(0.6.dp, Color(0xFFF59E0B), RoundedCornerShape(4.dp))
                                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                                            ) {
                                                Text(
                                                    text = "ENTERPRISE",
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFFB45309)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = if (isEnterpriseUnlocked) {
                                            "Automatically dispatch GST invoice PDFs and payment reminders via WhatsApp bot"
                                        } else {
                                            "24/7 Self-Service WhatsApp Bot requires Multi-Firm Enterprise plan"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 11.sp)
                                    )
                                    if (isEnterpriseUnlocked && activeCompany.whatsappBotEnabled && waStatusText != "CONNECTED") {
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = "Paused: Link WhatsApp session on Web Dashboard to enable auto-send",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = WarningAmber,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 10.5.sp
                                            )
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                val isEnterpriseBotAllowed = com.digitalchopda.shared.core.designsystem.PlanFeatureGate.isEnterprisePlan(activeCompany.plan, activeCompany.isExpired)
                                Switch(
                                    checked = isEnterpriseBotAllowed && activeCompany.whatsappBotEnabled,
                                    onCheckedChange = { isChecked ->
                                        if (activeCompany.isExpired) {
                                            showPlansDialog = true
                                        } else if (!isEnterpriseBotAllowed) {
                                            lockedSettingsFeature = Triple(
                                                "24/7 WhatsApp Customer Bot",
                                                "MULTI-FIRM ENTERPRISE",
                                                "Automated 24/7 WhatsApp Customer Self-Service Bot is included in Multi-Firm Enterprise. Standard invoice & reminder WhatsApp sharing works on all plans."
                                            )
                                        } else {
                                            val prevState = activeCompany
                                            activeCompany = prevState.copy(whatsappBotEnabled = isChecked)
                                            scope.launch {
                                                val res = companyRepository.toggleWhatsappBot(isChecked)
                                                if (res.isSuccess) {
                                                    val confirmed = res.getOrDefault(isChecked)
                                                    activeCompany = activeCompany.copy(whatsappBotEnabled = confirmed)
                                                    container.feedbackDriver.showToast(
                                                        if (confirmed) "WhatsApp Bot Enabled" else "WhatsApp Bot Disabled"
                                                    )
                                                } else {
                                                    activeCompany = prevState
                                                    val msg = res.exceptionOrNull()?.message ?: "Failed to toggle WhatsApp Bot"
                                                    container.feedbackDriver.showToast(msg, isError = true)
                                                    if (msg.contains("Enterprise", ignoreCase = true) || msg.contains("Plan", ignoreCase = true) || msg.contains("expired", ignoreCase = true)) {
                                                        showPlansDialog = true
                                                    }
                                                }
                                            }
                                        }
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = BrandPrimaryBlue,
                                        uncheckedThumbColor = TextMuted,
                                        uncheckedTrackColor = ElevatedSlate
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // ─── 5b. STOREFRONT, E-WAY & ACCOUNT SECURITY ───
            item {
                var showStoreModal by remember { mutableStateOf(false) }
                var showEwayConfigModal by remember { mutableStateOf(false) }
                var showChangePwdModal by remember { mutableStateOf(false) }

                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "STOREFRONT, E-WAY & ACCOUNT",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextSubtle,
                            letterSpacing = 1.1.sp,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        ),
                        modifier = Modifier.padding(start = 2.dp, bottom = 4.dp)
                    )
                    ChopdaCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 14.dp,
                        borderColor = BorderStrokeDark,
                        backgroundColor = MidnightCardSurface
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                            SettingsRowItem(
                                icon = Icons.Default.Storefront,
                                iconTint = BrandPrimaryBlue,
                                title = "Digital Storefront Settings",
                                subtitle = "Enable online catalog, custom slug & store description",
                                onClick = {
                                    if (activeCompany.isExpired) showPlansDialog = true
                                    else showStoreModal = true
                                }
                            )
                            HorizontalDivider(color = BorderStrokeDark, thickness = 1.dp)
                            SettingsRowItem(
                                icon = Icons.Default.LocalShipping,
                                iconTint = EmeraldJama,
                                title = "NIC E-Way Bill Credentials",
                                subtitle = "Configure GSTIN & NIC portal login for 1-tap E-Way Bills",
                                onClick = {
                                    when {
                                        activeCompany.isExpired -> showPlansDialog = true
                                        com.digitalchopda.shared.core.designsystem.PlanFeatureGate.isStarterPlan(activeCompany.plan, activeCompany.isExpired) -> {
                                            lockedSettingsFeature = Triple(
                                                "NIC E-Way Bill Portal Integration",
                                                "GROWTH PRO",
                                                "Configure NIC portal credentials and generate 1-click E-Way Bills on Growth Pro."
                                            )
                                        }
                                        else -> showEwayConfigModal = true
                                    }
                                }
                            )
                            HorizontalDivider(color = BorderStrokeDark, thickness = 1.dp)
                            SettingsRowItem(
                                icon = Icons.Default.Lock,
                                iconTint = WarningAmber,
                                title = "Change Account Password",
                                subtitle = "Update your login password securely",
                                onClick = { showChangePwdModal = true }
                            )
                        }
                    }
                }

                if (showStoreModal) {
                    var storeEnabled by remember { mutableStateOf(false) }
                    var storeSlug by remember { mutableStateOf("") }
                    var storeDesc by remember { mutableStateOf("") }
                    var isSaving by remember { mutableStateOf(false) }
                    LaunchedEffect(Unit) {
                        companyRepository.getStoreSettings().getOrNull()?.let { st ->
                            storeEnabled = st.storeEnabled
                            storeSlug = st.storeSlug.orEmpty()
                            storeDesc = st.storeDescription.orEmpty()
                        }
                    }
                    ChopdaModalDialog(
                        onDismissRequest = { if (!isSaving) showStoreModal = false },
                        title = "Digital Storefront"
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Enable Public Online Store", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                Switch(checked = storeEnabled, onCheckedChange = { storeEnabled = it })
                            }
                            OutlinedTextField(value = storeSlug, onValueChange = { storeSlug = it }, label = { Text("Store URL Slug") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = storeDesc, onValueChange = { storeDesc = it }, label = { Text("Store Description") }, modifier = Modifier.fillMaxWidth())
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(onClick = { showStoreModal = false }, enabled = !isSaving, modifier = Modifier.weight(1f)) { Text("Cancel") }
                                Button(
                                    onClick = {
                                        isSaving = true
                                        scope.launch {
                                            val res = companyRepository.updateStoreSettings(
                                                com.digitalchopda.shared.network.ApiStoreSettingsDto(
                                                    storeSlug = storeSlug.trim().ifBlank { null },
                                                    storeEnabled = storeEnabled,
                                                    storeDescription = storeDesc.trim().ifBlank { null }
                                                )
                                            )
                                            isSaving = false
                                            if (res.isSuccess) {
                                                showStoreModal = false
                                                container.feedbackDriver.showToast("Storefront settings saved")
                                            } else {
                                                container.feedbackDriver.showToast(res.exceptionOrNull()?.message ?: "Save failed", isError = true)
                                            }
                                        }
                                    },
                                    enabled = !isSaving,
                                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue),
                                    modifier = Modifier.weight(1.3f)
                                ) { Text(if (isSaving) "Saving..." else "Save Store", color = Color.White) }
                            }
                        }
                    }
                }

                if (showEwayConfigModal) {
                    var ewayEnabled by remember { mutableStateOf(false) }
                    var ewayGstin by remember { mutableStateOf(activeCompany.gstin) }
                    var ewayUser by remember { mutableStateOf("") }
                    var ewayPass by remember { mutableStateOf("") }
                    var isSaving by remember { mutableStateOf(false) }
                    LaunchedEffect(Unit) {
                        companyRepository.getEwayBillConfig().getOrNull()?.let { cfg ->
                            ewayEnabled = cfg.enabled
                            if (!cfg.gstin.isNullOrBlank()) ewayGstin = cfg.gstin
                            ewayUser = cfg.username.orEmpty()
                        }
                    }
                    ChopdaModalDialog(
                        onDismissRequest = { if (!isSaving) showEwayConfigModal = false },
                        title = "NIC E-Way Bill Config"
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Enable Live E-Way Generation", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                Switch(checked = ewayEnabled, onCheckedChange = { ewayEnabled = it })
                            }
                            OutlinedTextField(value = ewayGstin, onValueChange = { ewayGstin = it }, label = { Text("GSTIN") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = ewayUser, onValueChange = { ewayUser = it }, label = { Text("NIC API Username") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = ewayPass, onValueChange = { ewayPass = it }, label = { Text("NIC API Password (optional if unchanged)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(onClick = { showEwayConfigModal = false }, enabled = !isSaving, modifier = Modifier.weight(1f)) { Text("Cancel") }
                                Button(
                                    onClick = {
                                        isSaving = true
                                        scope.launch {
                                            val res = companyRepository.saveEwayBillConfig(ewayEnabled, ewayGstin.trim(), ewayUser.trim(), ewayPass.trim())
                                            isSaving = false
                                            if (res.isSuccess) {
                                                showEwayConfigModal = false
                                                container.feedbackDriver.showToast("E-Way Bill config saved")
                                            } else {
                                                container.feedbackDriver.showToast(res.exceptionOrNull()?.message ?: "Save failed", isError = true)
                                            }
                                        }
                                    },
                                    enabled = !isSaving,
                                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue),
                                    modifier = Modifier.weight(1.3f)
                                ) { Text(if (isSaving) "Saving..." else "Save Config", color = Color.White) }
                            }
                        }
                    }
                }

                if (showChangePwdModal) {
                    var curPwd by remember { mutableStateOf("") }
                    var newPwd by remember { mutableStateOf("") }
                    var isSaving by remember { mutableStateOf(false) }
                    ChopdaModalDialog(
                        onDismissRequest = { if (!isSaving) showChangePwdModal = false },
                        title = "Change Password"
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(value = curPwd, onValueChange = { curPwd = it }, label = { Text("Current Password") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = newPwd, onValueChange = { newPwd = it }, label = { Text("New Password (min 6 chars)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(onClick = { showChangePwdModal = false }, enabled = !isSaving, modifier = Modifier.weight(1f)) { Text("Cancel") }
                                Button(
                                    onClick = {
                                        if (curPwd.isBlank() || newPwd.length < 6) {
                                            container.feedbackDriver.showToast("Enter current password & new password (6+ chars)")
                                            return@Button
                                        }
                                        isSaving = true
                                        scope.launch {
                                            val res = companyRepository.changePassword(curPwd, newPwd)
                                            isSaving = false
                                            if (res.isSuccess) {
                                                showChangePwdModal = false
                                                container.feedbackDriver.showToast("Password updated successfully")
                                            } else {
                                                container.feedbackDriver.showToast(res.exceptionOrNull()?.message ?: "Failed", isError = true)
                                            }
                                        }
                                    },
                                    enabled = !isSaving,
                                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue),
                                    modifier = Modifier.weight(1.3f)
                                ) { Text(if (isSaving) "Updating..." else "Update Password", color = Color.White) }
                            }
                        }
                    }
                }
            }



            // ─── 6. SUPPORT & BUSINESS HELPLINE ───
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "SUPPORT & BUSINESS HELPLINE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextSubtle,
                            letterSpacing = 1.1.sp,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        ),
                        modifier = Modifier.padding(start = 2.dp, bottom = 4.dp)
                    )

                    ChopdaCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 14.dp,
                        borderColor = BorderStrokeDark,
                        backgroundColor = MidnightCardSurface
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                            // Merchant Support Desk
                            SettingsRowItem(
                                icon = Icons.AutoMirrored.Filled.Chat,
                                title = "Merchant Support Desk",
                                subtitle = "support@digitalchopda.in • Priority business assistance",
                                trailingText = "EMAIL ›",
                                onClick = {
                                    val opened = container.shareLauncher.openUrl(
                                        "mailto:support@digitalchopda.in?subject=${platformUrlEncode("Support Request: ${activeCompany.firmName}")}"
                                    )
                                    if (!opened) {
                                        container.feedbackDriver.showToast("Contact support@digitalchopda.in")
                                    }
                                }
                            )

                            if (authRepository.isAdminUser()) {
                                HorizontalDivider(color = BorderStrokeDark, modifier = Modifier.padding(vertical = 8.dp))

                                SettingsRowItem(
                                    icon = Icons.Default.History,
                                    iconTint = BrandPrimaryBlue,
                                    title = "Business Activity Log",
                                    subtitle = "View bills, edits, stock updates, and staff actions",
                                    trailingText = "VIEW ›",
                                    onClick = { showActivityLogDialog = true }
                                )
                            }

                            HorizontalDivider(color = BorderStrokeDark, modifier = Modifier.padding(vertical = 8.dp))

                            SettingsRowItem(
                                icon = Icons.Default.SystemUpdate,
                                iconTint = BrandPrimaryBlue,
                                title = "Check for App Update",
                                subtitle = "Installed: v${container.appVersionNameValue} (Build ${container.appVersionCodeValue})",
                                trailingText = "CHECK ›",
                                onClick = {
                                    scope.launch {
                                        try {
                                            val res = container.apiService.checkAppVersion(
                                                platform = getDevicePlatformKey(),
                                                version = container.appVersionNameValue,
                                                build = container.appVersionCodeValue,
                                                channel = container.distributionChannel
                                            )
                                            if (res.isSuccessful && res.body() != null) {
                                                val body = res.body()!!
                                                val remoteBuild = body.currentBuild ?: 0
                                                if (body.forceUpdate || body.softUpdate || remoteBuild > container.appVersionCodeValue) {
                                                    versionCheckResult = body
                                                } else {
                                                    container.feedbackDriver.showToast("✓ DigitalChopda is up to date (v${container.appVersionNameValue})")
                                                }
                                            } else {
                                                container.feedbackDriver.showToast("Update check returned ${res.code()}")
                                            }
                                        } catch (e: Exception) {
                                            container.feedbackDriver.showToast("Update check failed: ${e.message}")
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }

            // ─── 6b. ACCOUNT & DATA + LEGAL ───
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "ACCOUNT & DATA",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextSubtle,
                            letterSpacing = 1.1.sp,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        ),
                        modifier = Modifier.padding(start = 2.dp, bottom = 4.dp)
                    )

                    ChopdaCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 14.dp,
                        borderColor = BorderStrokeDark,
                        backgroundColor = MidnightCardSurface
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                            SettingsRowItem(
                                icon = Icons.Default.DeleteOutline,
                                iconTint = DangerRed,
                                title = "Delete Account & Data",
                                subtitle = "Permanently delete your account, workspaces & personal data",
                                trailingText = "DELETE ›",
                                onClick = { showDeleteAccountDialog = true }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "LEGAL & PRIVACY",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextSubtle,
                            letterSpacing = 1.1.sp,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        ),
                        modifier = Modifier.padding(start = 2.dp, bottom = 4.dp)
                    )

                    ChopdaCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 14.dp,
                        borderColor = BorderStrokeDark,
                        backgroundColor = MidnightCardSurface
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                            SettingsRowItem(
                                icon = Icons.Default.Security,
                                iconTint = BrandPrimaryBlue,
                                title = "Privacy Policy",
                                subtitle = "https://digitalchopda.in/privacy",
                                trailingText = "OPEN ›",
                                onClick = { container.shareLauncher.openUrl("https://digitalchopda.in/privacy") }
                            )
                            HorizontalDivider(color = BorderStrokeDark, modifier = Modifier.padding(vertical = 8.dp))
                            SettingsRowItem(
                                icon = Icons.Default.Description,
                                iconTint = BrandPrimaryBlue,
                                title = "Terms of Service",
                                subtitle = "https://digitalchopda.in/terms",
                                trailingText = "OPEN ›",
                                onClick = { container.shareLauncher.openUrl("https://digitalchopda.in/terms") }
                            )
                            HorizontalDivider(color = BorderStrokeDark, modifier = Modifier.padding(vertical = 8.dp))
                            SettingsRowItem(
                                icon = Icons.Default.Info,
                                iconTint = TextSubtle,
                                title = "Delete Account Info",
                                subtitle = "https://digitalchopda.in/delete-account",
                                trailingText = "OPEN ›",
                                onClick = { container.shareLauncher.openUrl("https://digitalchopda.in/delete-account") }
                            )
                        }
                    }
                }
            }

            // ─── 7. LOG OUT BUTTON ───
            item {
                OutlinedButton(
                    onClick = { showLogoutDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.Transparent
                    )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = "Logout",
                        tint = DangerRed,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Log Out Account",
                        color = DangerRed,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }

            // ─── 8. FINTECH BHARAT TRUST FOOTER ───
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "DigitalChopda Enterprise Edition v${container.appVersionNameValue}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextSubtle,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Made with pride in Bharat 🇮🇳 • 100% Offline-First Architecture",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextMuted,
                            fontSize = 10.5.sp
                        )
                    )
                }
            }
        }
    }

    versionCheckResult?.let { info ->
        val baseServer = container.tokenStorage.getBaseUrl().removeSuffix("/api/").removeSuffix("/")
        val resolvedUrl = com.digitalchopda.shared.core.designsystem.resolveAppUpdateUrl(
            distributionChannel = container.distributionChannel,
            serverUpdateUrl = info.updateUrl,
            baseServerOrigin = baseServer
        )
        com.digitalchopda.shared.core.designsystem.ForceUpdateDialog(
            currentVersion = container.appVersionNameValue,
            requiredVersion = info.currentVersion ?: container.appVersionNameValue,
            releaseNotes = info.releaseNotes,
            updateUrl = resolvedUrl,
            isMandatory = info.forceUpdate,
            onDismissSoftUpdate = { versionCheckResult = null }
        )
    }

    if (showDeleteAccountDialog) {
        var reauthMode by remember { mutableStateOf("password") }
        var otpChannel by remember { mutableStateOf("email") }
        var otpTarget by remember {
            val savedId = container.tokenStorage.getMobile()
            mutableStateOf(
                if (savedId.contains("@")) savedId else activeCompany.phone
            )
        }
        var passwordInput by remember { mutableStateOf("") }
        var otpInput by remember { mutableStateOf("") }
        var confirmPhraseInput by remember { mutableStateOf("") }
        var requiresStaffConfirmation by remember { mutableStateOf(false) }
        var staffCountWarning by remember { mutableIntStateOf(0) }
        var confirmStaffDeletion by remember { mutableStateOf(false) }
        var isSendingOtp by remember { mutableStateOf(false) }
        var isDeletingAccount by remember { mutableStateOf(false) }
        var deleteError by remember { mutableStateOf<String?>(null) }
        var otpSentNote by remember { mutableStateOf<String?>(null) }

        val canSubmit = !isDeletingAccount &&
            confirmPhraseInput.trim() == "DELETE" &&
            (!requiresStaffConfirmation || confirmStaffDeletion) &&
            ((reauthMode == "password" && passwordInput.isNotBlank()) ||
                (reauthMode == "otp" && otpInput.trim().length >= 4))

        ChopdaModalDialog(
            onDismissRequest = { if (!isDeletingAccount) showDeleteAccountDialog = false },
            title = "Delete Account & Data",
            subtitle = "Permanent DPDP account erasure",
            icon = Icons.Default.DeleteOutline,
            iconTint = DangerRed,
            widthFraction = 0.94f,
            maxHeightFraction = 0.88f,
            scrollable = true,
            buttons = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { showDeleteAccountDialog = false },
                        enabled = !isDeletingAccount,
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, BorderStrokeDark)
                    ) {
                        Text("Cancel", color = TextMuted, fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = {
                            isDeletingAccount = true
                            deleteError = null
                            scope.launch {
                                val res = authRepository.deleteAccount(
                                    password = if (reauthMode == "password") passwordInput else null,
                                    otp = if (reauthMode == "otp") otpInput.trim() else null,
                                    otpChannel = if (reauthMode == "otp") otpChannel else null,
                                    confirmPhrase = confirmPhraseInput.trim(),
                                    confirmDeleteOwnedWorkspacesAndStaff = confirmStaffDeletion
                                )
                                isDeletingAccount = false
                                if (res.isSuccess) {
                                    container.isSessionAuthenticated = false
                                    showDeleteAccountDialog = false
                                    container.feedbackDriver.showToast("Your account has been permanently deleted.")
                                    onLogoutSuccess()
                                } else {
                                    val ex = res.exceptionOrNull()
                                    if (ex is com.digitalchopda.shared.data.repository.StaffWorkspaceConfirmationRequiredException) {
                                        requiresStaffConfirmation = true
                                        staffCountWarning = ex.staffCount
                                        deleteError = ex.message
                                    } else {
                                        deleteError = ex?.message ?: "Failed to delete account"
                                    }
                                }
                            }
                        },
                        enabled = canSubmit,
                        modifier = Modifier.weight(1.2f).height(46.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DangerRed),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = if (isDeletingAccount) "DELETING..." else "DELETE ACCOUNT",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(RubyUdharBg)
                        .border(1.dp, RubyUdharBorder, RoundedCornerShape(10.dp))
                        .padding(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "This action is permanent and cannot be undone.",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            color = RubyUdharInk
                        )
                        Text(
                            text = "• All personal data, owned businesses, invoices, and party khata records will be permanently erased.",
                            fontSize = 11.5.sp,
                            color = TextPrimary,
                            lineHeight = 16.sp
                        )
                        Text(
                            text = "• Anonymized GST statutory tax summaries (without personal identifiers) are retained for 8 years as required by Indian tax law.",
                            fontSize = 11.5.sp,
                            color = TextPrimary,
                            lineHeight = 16.sp
                        )
                        Text(
                            text = "• If you have an active subscription, manage or cancel it via your DigitalChopda web account.",
                            fontSize = 11.5.sp,
                            color = TextMuted,
                            lineHeight = 16.sp
                        )
                    }
                }

                ChopdaSegmentedControl(
                    options = listOf(
                        ChopdaTabOption("password", "Use Password"),
                        ChopdaTabOption("otp", "Use OTP")
                    ),
                    selectedKey = reauthMode,
                    onSelect = {
                        reauthMode = it
                        deleteError = null
                    }
                )

                if (reauthMode == "password") {
                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = { passwordInput = it },
                        label = { Text("Current Account Password *") },
                        singleLine = true,
                        visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    ChopdaSegmentedControl(
                        options = listOf(
                            ChopdaTabOption("email", "Email OTP"),
                            ChopdaTabOption("phone", "Phone OTP")
                        ),
                        selectedKey = otpChannel,
                        onSelect = {
                            otpChannel = it
                            otpSentNote = null
                            deleteError = null
                        }
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = otpTarget,
                            onValueChange = { otpTarget = it },
                            label = { Text(if (otpChannel == "email") "Registered Email" else "Registered Mobile") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = {
                                if (otpTarget.isBlank()) {
                                    deleteError = "Enter your registered ${if (otpChannel == "email") "email" else "mobile number"}"
                                    return@OutlinedButton
                                }
                                isSendingOtp = true
                                deleteError = null
                                otpSentNote = null
                                scope.launch {
                                    val otpRes = if (otpChannel == "email") {
                                        authRepository.sendEmailOtp(otpTarget.trim(), purpose = "login")
                                            .map { "Verification code sent to ${otpTarget.trim()}" }
                                    } else {
                                        authRepository.sendPhoneOtp(otpTarget.trim())
                                            .map { "OTP sent to ${otpTarget.trim()}" }
                                    }
                                    isSendingOtp = false
                                    if (otpRes.isSuccess) {
                                        otpSentNote = otpRes.getOrNull()
                                    } else {
                                        deleteError = otpRes.exceptionOrNull()?.message ?: "Failed to send OTP"
                                    }
                                }
                            },
                            enabled = !isSendingOtp && !isDeletingAccount
                        ) {
                            Text(if (isSendingOtp) "Sending..." else "Send OTP")
                        }
                    }
                    if (!otpSentNote.isNullOrBlank()) {
                        Text(text = otpSentNote!!, fontSize = 11.5.sp, color = EmeraldJamaInk, fontWeight = FontWeight.SemiBold)
                    }
                    OutlinedTextField(
                        value = otpInput,
                        onValueChange = { if (it.length <= 6) otpInput = it },
                        label = { Text("6-Digit Verification OTP *") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                OutlinedTextField(
                    value = confirmPhraseInput,
                    onValueChange = { confirmPhraseInput = it },
                    label = { Text("Type DELETE to confirm *") },
                    placeholder = { Text("DELETE") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (requiresStaffConfirmation) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(RubyUdharBg)
                            .border(1.dp, DangerRed, RoundedCornerShape(10.dp))
                            .padding(10.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Staff Access Warning ($staffCountWarning staff member(s))",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = DangerRed
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { confirmStaffDeletion = !confirmStaffDeletion }
                            ) {
                                Checkbox(
                                    checked = confirmStaffDeletion,
                                    onCheckedChange = { confirmStaffDeletion = it },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = DangerRed,
                                        uncheckedColor = DangerRed
                                    )
                                )
                                Text(
                                    text = "Yes, permanently delete this business and all staff access too",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = RubyUdharInk
                                )
                            }
                        }
                    }
                }

                if (!deleteError.isNullOrBlank()) {
                    Text(
                        text = deleteError!!,
                        color = DangerRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }

    if (showLogoutDialog) {
        ChopdaModalDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = "Log Out Confirmation",
            subtitle = "Your business data remains backed up",
            icon = Icons.AutoMirrored.Filled.Logout,
            iconTint = DangerRed,
            widthFraction = 0.92f,
            maxHeightFraction = 0.45f,
            scrollable = false,
            buttons = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { showLogoutDialog = false },
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp),
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderStrokeDark)
                    ) {
                        Text("Cancel", color = TextMuted, fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = {
                            scope.launch {
                                authRepository.logout()
                                showLogoutDialog = false
                                onLogoutSuccess()
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DangerRed),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("LOG OUT", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        ) {
            Text(
                text = "Are you sure you want to log out from ${activeCompany.firmName}? Your saved invoices and party ledgers remain safely backed up.",
                color = TextSubtle,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
        }
    }

    SubscriptionPlansDialog(
        isOpen = showPlansDialog,
        currentPlanTier = subscriptionStatus?.effectivePlanTier ?: activeCompany.plan,
        firmName = activeCompany.firmName,
        onDismissRequest = { showPlansDialog = false }
    )

    if (authRepository.isAdminUser()) {
        com.digitalchopda.shared.core.designsystem.UserActivityLogsDialog(
            isOpen = showActivityLogDialog,
            title = "Business Activity Log",
            subtitle = "Edits, invoices, payments, and stock updates",
            onDismissRequest = { showActivityLogDialog = false }
        )
    }

    if (lockedSettingsFeature != null) {
        val (fName, reqPlan, fDesc) = lockedSettingsFeature!!
        com.digitalchopda.shared.core.designsystem.PlanFeatureLockedDialog(
            onDismissRequest = { lockedSettingsFeature = null },
            featureName = fName,
            requiredPlan = reqPlan,
            description = fDesc,
            onUpgradeClick = {
                lockedSettingsFeature = null
                showPlansDialog = true
            }
        )
    }

    if (showAddCompanyDialog) {
        AddCompanyDialog(
            onLookupGstin = { gstin -> companyRepository.lookupGstin(gstin) },
            onDismiss = { showAddCompanyDialog = false },
            onSave = { newComp ->
                scope.launch {
                    val res = companyRepository.createCompanySafe(newComp)
                    if (res.isSuccess) {
                        val newId = res.getOrThrow()
                        companyRepository.switchActiveCompany(newId)
                        activeCompany = newComp.copy(id = newId)
                        showAddCompanyDialog = false
                        container.feedbackDriver.showToast("Company ${newComp.firmName} Added & Activated!")
                    } else {
                        val msg = res.exceptionOrNull()?.message ?: "Could not create company"
                        container.feedbackDriver.showToast(msg, isError = true)
                        showAddCompanyDialog = false
                        if (msg.contains("plan", ignoreCase = true) ||
                            msg.contains("upgrade", ignoreCase = true) ||
                            msg.contains("limit", ignoreCase = true) ||
                            msg.contains("expired", ignoreCase = true)
                        ) {
                            showPlansDialog = true
                        }
                    }
                }
            }
        )
    }

    if (showEditCompanyDialog) {
        AddEditCompanyDialog(
            initialCompany = activeCompany,
            onLookupGstin = { gstin -> companyRepository.lookupGstin(gstin) },
            onDismiss = { showEditCompanyDialog = false },
            onSave = { updatedComp ->
                scope.launch {
                    companyRepository.updateCompany(updatedComp)
                    activeCompany = updatedComp
                    showEditCompanyDialog = false
                    container.feedbackDriver.showToast("Firm Profile Updated Successfully!")
                }
            }
        )
    }

    if (showInvoicePrefixDialog) {
        InvoicePrefixConfigDialog(
            initialPrefix = activeCompany.invoicePrefix.ifEmpty { "INV-" },
            onDismiss = { showInvoicePrefixDialog = false },
            onSave = { newPrefix ->
                scope.launch {
                    val updated = activeCompany.copy(invoicePrefix = newPrefix)
                    companyRepository.updateCompany(updated)
                    activeCompany = updated
                    showInvoicePrefixDialog = false
                    container.feedbackDriver.showToast("Invoice prefix updated to \"$newPrefix\"")
                }
            }
        )
    }

    if (showUpiVpaDialog) {
        BankAndUpiConfigDialog(
            initialCompany = activeCompany,
            onDismiss = { showUpiVpaDialog = false },
            onSave = { newVpa, newBank, newAcc, newIfsc, newBranch ->
                scope.launch {
                    val updated = activeCompany.copy(
                        upiVpa = newVpa,
                        bankName = newBank,
                        bankAccountNo = newAcc,
                        bankIfsc = newIfsc,
                        bankBranch = newBranch
                    )
                    companyRepository.updateCompany(updated)
                    activeCompany = updated
                    showUpiVpaDialog = false
                    container.feedbackDriver.showToast("✅ Bank & UPI details saved successfully")
                }
            }
        )
    }

    if (showPrinterDialog) {
        ThermalPrinterConfigDialog(
            printerDriver = container.thermalPrinterDriver,
            initialRollWidth = printerRollWidth,
            company = activeCompany,
            onDismiss = { showPrinterDialog = false },
            onSaveRollWidth = { width ->
                printerRollWidth = width
                container.tokenStorage.savePrinterRollWidth(width)
                container.thermalPrinterDriver.setRollWidthMm(width)
                container.feedbackDriver.showToast("Printer roll set to ${width}mm")
            }
        )
    }
}

@Composable
fun SettingsRowItem(
    icon: ImageVector,
    iconTint: Color = BrandPrimaryBlue,
    title: String,
    subtitle: String,
    trailingText: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(ElevatedSlate)
                    .border(1.dp, BorderStrokeDark, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(19.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    color = DarkNavy,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = subtitle,
                    color = TextSubtle,
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 11.5.sp
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (trailingText != null) {
                StatusPill(
                    text = trailingText,
                    textColor = BrandPrimaryBlue,
                    backgroundColor = BrandAccentSoft
                )
            }
            Text("›", color = TextSubtle, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun InvoicePrefixConfigDialog(
    initialPrefix: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var prefix by remember { mutableStateOf(initialPrefix) }
    val presets = listOf("INV-", "BIL-", "DC-", "GST-", "RET-")

    ChopdaModalDialog(
        onDismissRequest = onDismiss,
        title = "Invoice Series & Prefix",
        subtitle = "Format for retail counter bills",
        icon = Icons.Default.Receipt,
        iconTint = BrandPrimaryBlue,
        widthFraction = 0.92f,
        maxHeightFraction = 0.65f,
        buttons = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, BorderStrokeDark)
                ) {
                    Text("Cancel", color = TextMuted, fontWeight = FontWeight.SemiBold)
                }
                Button(
                    onClick = { onSave(prefix.trim().ifEmpty { "INV-" }) },
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("SAVE PREFIX", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Enter the prefix for bills generated on this device. Each bill increments automatically in sequence (e.g. ${prefix.ifEmpty { "INV-" }}0042).",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = TextSubtle,
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp
                )
            )
            Spacer(modifier = Modifier.height(14.dp))
            OutlinedTextField(
                value = prefix,
                onValueChange = { prefix = it.uppercase() },
                label = { Text("Invoice Prefix", color = TextSubtle) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BrandPrimaryBlue,
                    unfocusedBorderColor = BorderStrokeDark,
                    focusedTextColor = DarkNavy,
                    unfocusedTextColor = DarkNavy
                )
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Popular Presets:",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = TextSubtle,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp
                )
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                presets.forEach { preset ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (prefix == preset) BrandAccentSoft else ElevatedSlate)
                            .border(1.dp, if (prefix == preset) BrandPrimaryBlue else BorderStrokeDark, RoundedCornerShape(6.dp))
                            .clickable { prefix = preset }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = preset,
                            color = if (prefix == preset) BrandPrimaryBlue else DarkNavy,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BankAndUpiConfigDialog(
    initialCompany: Company,
    onDismiss: () -> Unit,
    onSave: (vpa: String, bankName: String, accountNo: String, ifsc: String, branch: String) -> Unit
) {
    var vpa by remember { mutableStateOf(initialCompany.upiVpa) }
    var bankName by remember { mutableStateOf(initialCompany.bankName) }
    var accountNo by remember { mutableStateOf(initialCompany.bankAccountNo) }
    var ifsc by remember { mutableStateOf(initialCompany.bankIfsc) }
    var branch by remember { mutableStateOf(initialCompany.bankBranch) }

    ChopdaModalDialog(
        onDismissRequest = onDismiss,
        title = "Bank & UPI Payment Details",
        subtitle = "Counter payment collection & invoice bank details",
        icon = Icons.Default.QrCode,
        iconTint = BrandPrimaryBlue,
        widthFraction = 0.94f,
        maxHeightFraction = 0.85f,
        buttons = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, BorderStrokeDark)
                ) {
                    Text("Cancel", color = TextMuted, fontWeight = FontWeight.SemiBold)
                }
                Button(
                    onClick = {
                        onSave(vpa.trim(), bankName.trim(), accountNo.trim(), ifsc.trim().uppercase(), branch.trim())
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("SAVE DETAILS", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "These payment details appear on generated Tax Invoices, Quotations, and receipts for customer direct NEFT/RTGS/UPI transfers.",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = TextSubtle,
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp
                )
            )
            Spacer(modifier = Modifier.height(14.dp))

            // UPI VPA
            OutlinedTextField(
                value = vpa,
                onValueChange = { vpa = it },
                label = { Text("UPI ID / VPA", color = TextSubtle) },
                placeholder = { Text("e.g. merchant@oksbi", color = TextMuted) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BrandPrimaryBlue,
                    unfocusedBorderColor = BorderStrokeDark,
                    focusedTextColor = DarkNavy,
                    unfocusedTextColor = DarkNavy
                )
            )
            Spacer(modifier = Modifier.height(10.dp))

            // Bank Name
            OutlinedTextField(
                value = bankName,
                onValueChange = { bankName = it },
                label = { Text("Bank Name", color = TextSubtle) },
                placeholder = { Text("e.g. State Bank of India", color = TextMuted) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BrandPrimaryBlue,
                    unfocusedBorderColor = BorderStrokeDark,
                    focusedTextColor = DarkNavy,
                    unfocusedTextColor = DarkNavy
                )
            )
            Spacer(modifier = Modifier.height(10.dp))

            // Account Number
            OutlinedTextField(
                value = accountNo,
                onValueChange = { accountNo = it },
                label = { Text("Bank Account Number", color = TextSubtle) },
                placeholder = { Text("e.g. 123456789012", color = TextMuted) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BrandPrimaryBlue,
                    unfocusedBorderColor = BorderStrokeDark,
                    focusedTextColor = DarkNavy,
                    unfocusedTextColor = DarkNavy
                )
            )
            Spacer(modifier = Modifier.height(10.dp))

            // IFSC Code
            OutlinedTextField(
                value = ifsc,
                onValueChange = { ifsc = it },
                label = { Text("IFSC Code", color = TextSubtle) },
                placeholder = { Text("e.g. SBIN0001234", color = TextMuted) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BrandPrimaryBlue,
                    unfocusedBorderColor = BorderStrokeDark,
                    focusedTextColor = DarkNavy,
                    unfocusedTextColor = DarkNavy
                )
            )
            Spacer(modifier = Modifier.height(10.dp))

            // Branch Name
            OutlinedTextField(
                value = branch,
                onValueChange = { branch = it },
                label = { Text("Branch Name", color = TextSubtle) },
                placeholder = { Text("e.g. Ring Road Branch, Surat", color = TextMuted) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BrandPrimaryBlue,
                    unfocusedBorderColor = BorderStrokeDark,
                    focusedTextColor = DarkNavy,
                    unfocusedTextColor = DarkNavy
                )
            )
        }
    }
}

@Composable
fun ThermalPrinterConfigDialog(
    printerDriver: ThermalPrinterDriver,
    initialRollWidth: Int,
    company: Company,
    onDismiss: () -> Unit,
    onSaveRollWidth: (Int) -> Unit
) {
    val container = LocalChopdaContainer.current
    var selectedWidth by remember { mutableStateOf(initialRollWidth) }
    var pairedDevices by remember { mutableStateOf(printerDriver.getAvailablePrinters()) }
    val requestBtPermission = rememberBluetoothPermissionRequester { granted ->
        if (granted) {
            pairedDevices = printerDriver.getAvailablePrinters()
        } else {
            container.feedbackDriver.showToast("Nearby Devices permission is required to list paired Bluetooth printers", isError = true)
        }
    }
    LaunchedEffect(Unit) {
        if (!printerDriver.hasPermission()) {
            requestBtPermission()
        } else {
            pairedDevices = printerDriver.getAvailablePrinters()
        }
    }
    val coroutineScope = rememberCoroutineScope()
    var isPrinting by remember { mutableStateOf(false) }

    ChopdaModalDialog(
        onDismissRequest = onDismiss,
        title = "Thermal Printer (ESC/POS)",
        subtitle = "Bluetooth receipt printer setup",
        icon = Icons.Default.Print,
        iconTint = BrandPrimaryBlue,
        widthFraction = 0.92f,
        maxHeightFraction = 0.75f,
        buttons = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, BorderStrokeDark)
                ) {
                    Text("Close", color = TextMuted, fontWeight = FontWeight.SemiBold)
                }
                Button(
                    onClick = {
                        onSaveRollWidth(selectedWidth)
                        onDismiss()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("DONE", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Roll Width Calibration:",
                style = MaterialTheme.typography.titleSmall.copy(
                    color = DarkNavy,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val widths = listOf(
                    58 to "58mm (2-inch Standard)",
                    80 to "80mm (3-inch Wide)"
                )
                widths.forEach { (width, label) ->
                    val isSel = selectedWidth == width
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSel) BrandAccentSoft else ElevatedSlate)
                            .border(1.dp, if (isSel) BrandPrimaryBlue else BorderStrokeDark, RoundedCornerShape(8.dp))
                            .clickable { selectedWidth = width }
                            .padding(vertical = 10.dp, horizontal = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = if (isSel) BrandPrimaryBlue else DarkNavy,
                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Paired Bluetooth Printers (${pairedDevices.size}):",
                style = MaterialTheme.typography.titleSmall.copy(
                    color = DarkNavy,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            )
            Spacer(modifier = Modifier.height(6.dp))

            if (pairedDevices.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(ElevatedSlate)
                        .padding(12.dp)
                ) {
                    Text(
                        text = "No Bluetooth printers paired yet. Pair your ESC/POS thermal printer in Android Bluetooth Settings, then return here.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextSubtle,
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp
                        )
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(ElevatedSlate)
                ) {
                    pairedDevices.forEachIndexed { idx, device ->
                        val name = device.name
                        val address = device.address
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = name.ifEmpty { "Bluetooth Printer" },
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = DarkNavy,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp
                                    )
                                )
                                Text(
                                    text = address,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = TextSubtle,
                                        fontSize = 11.sp
                                    )
                                )
                            }
                            StatusPill(
                                text = "Paired",
                                textColor = EmeraldJama,
                                backgroundColor = EmeraldJamaBg
                            )
                        }
                        if (idx < pairedDevices.size - 1) {
                            HorizontalDivider(color = BorderStrokeDark, thickness = 0.8.dp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Test Print Button
            OutlinedButton(
                onClick = {
                    if (!isPrinting) {
                        isPrinting = true
                        coroutineScope.launch {
                            try {
                                printerDriver.printTestReceipt(company, selectedWidth)
                                container.feedbackDriver.showToast("Test receipt sent to printer!")
                            } catch (_: Exception) {
                                container.feedbackDriver.showToast("Print sent (Bluetooth offline mode)")
                            } finally {
                                isPrinting = false
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, BrandPrimaryBlue)
            ) {
                Icon(
                    imageVector = Icons.Default.Print,
                    contentDescription = null,
                    tint = BrandPrimaryBlue,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isPrinting) "Printing Test..." else "Print Test Receipt (${selectedWidth}mm)",
                    color = BrandPrimaryBlue,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp
                )
            }
        }
    }
}

@Composable
private fun SyncStatChip(label: String, count: Int, icon: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(ElevatedSlate)
            .border(1.dp, BorderStrokeDark, RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(icon, fontSize = 12.sp)
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = count.toString(),
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = if (count > 0) WarningAmber else DarkNavy
            )
        }
        Text(
            text = label,
            fontSize = 10.sp,
            color = TextSubtle
        )
    }
}


