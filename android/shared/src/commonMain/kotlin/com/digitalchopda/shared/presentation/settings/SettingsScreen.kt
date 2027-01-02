package com.digitalchopda.shared.presentation.settings

import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import com.digitalchopda.shared.resources.Res
import com.digitalchopda.shared.resources.illus_alert_printer
import org.jetbrains.compose.resources.painterResource

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warehouse
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.digitalchopda.shared.ChopdaAppContainer
import com.digitalchopda.shared.LocalChopdaContainer
import com.digitalchopda.shared.PlatformBase64ImagePreview
import com.digitalchopda.shared.presentation.billing.InvoiceNumberingModal
import com.digitalchopda.shared.ThermalPrinterDriver
import com.digitalchopda.shared.core.designsystem.AppThemeMode
import com.digitalchopda.shared.core.designsystem.BorderStrokeDark
import com.digitalchopda.shared.core.designsystem.BrandAccentSoft
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueBorder
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk
import com.digitalchopda.shared.core.designsystem.ChopdaBorder
import com.digitalchopda.shared.core.designsystem.ChopdaCanvas
import com.digitalchopda.shared.core.designsystem.ChopdaCircleBackButton
import com.digitalchopda.shared.core.designsystem.ChopdaGroupedCard
import com.digitalchopda.shared.core.designsystem.ChopdaGroupedRow
import com.digitalchopda.shared.core.designsystem.ChopdaLayoutTokens
import com.digitalchopda.shared.core.designsystem.ChopdaModalDialog
import com.digitalchopda.shared.core.designsystem.ChopdaModalPrimaryButton
import com.digitalchopda.shared.core.designsystem.ChopdaModalSecondaryButton
import com.digitalchopda.shared.core.designsystem.ChopdaPillBadge
import com.digitalchopda.shared.core.designsystem.ChopdaSegmentedControl
import com.digitalchopda.shared.core.designsystem.ChopdaSurface
import com.digitalchopda.shared.core.designsystem.ChopdaSurfaceVariant
import com.digitalchopda.shared.core.designsystem.ChopdaTabOption
import com.digitalchopda.shared.core.designsystem.DangerRed
import com.digitalchopda.shared.core.designsystem.DarkNavy
import com.digitalchopda.shared.core.designsystem.ElevatedSlate
import com.digitalchopda.shared.core.designsystem.EmeraldJama
import com.digitalchopda.shared.core.designsystem.EmeraldJamaBg
import com.digitalchopda.shared.core.designsystem.EmeraldJamaInk
import com.digitalchopda.shared.core.designsystem.FONT_FEATURE_TABULAR_NUMBERS
import com.digitalchopda.shared.core.designsystem.ForceUpdateDialog
import com.digitalchopda.shared.core.designsystem.IconAmberBg
import com.digitalchopda.shared.core.designsystem.IconAmberInk
import com.digitalchopda.shared.core.designsystem.IconBlueBg
import com.digitalchopda.shared.core.designsystem.IconBlueInk
import com.digitalchopda.shared.core.designsystem.IconCyanBg
import com.digitalchopda.shared.core.designsystem.IconCyanInk
import com.digitalchopda.shared.core.designsystem.IconEmeraldBg
import com.digitalchopda.shared.core.designsystem.IconEmeraldInk
import com.digitalchopda.shared.core.designsystem.IconIndigoBg
import com.digitalchopda.shared.core.designsystem.IconIndigoInk
import com.digitalchopda.shared.core.designsystem.IconRoseBg
import com.digitalchopda.shared.core.designsystem.IconRoseInk
import com.digitalchopda.shared.core.designsystem.IconTealBg
import com.digitalchopda.shared.core.designsystem.IconTealInk
import com.digitalchopda.shared.core.designsystem.IconVioletBg
import com.digitalchopda.shared.core.designsystem.IconVioletInk
import com.digitalchopda.shared.core.designsystem.PlanFeatureGate
import com.digitalchopda.shared.core.designsystem.PlanFeatureLockedDialog
import com.digitalchopda.shared.core.designsystem.RubyUdharBg
import com.digitalchopda.shared.core.designsystem.RubyUdharBorder
import com.digitalchopda.shared.core.designsystem.RubyUdharInk
import com.digitalchopda.shared.core.designsystem.StatusPill
import com.digitalchopda.shared.core.designsystem.SubscriptionPlansDialog
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextPrimary
import com.digitalchopda.shared.core.designsystem.TextSubtle
import com.digitalchopda.shared.core.designsystem.ThemeManager
import com.digitalchopda.shared.core.designsystem.UserActivityLogsDialog
import com.digitalchopda.shared.core.designsystem.WarningAmberBg
import com.digitalchopda.shared.core.designsystem.WarningAmberBorder
import com.digitalchopda.shared.core.designsystem.WarningAmberInk
import com.digitalchopda.shared.core.designsystem.checkCompanyCreationLimitMessage
import com.digitalchopda.shared.core.designsystem.getAvatarColors
import com.digitalchopda.shared.core.designsystem.resolveAppUpdateUrl
import com.digitalchopda.shared.core.localization.AppLanguage
import com.digitalchopda.shared.core.localization.LanguageManager
import com.digitalchopda.shared.core.localization.LocalAppStrings
import com.digitalchopda.shared.core.network.GstUtils
import com.digitalchopda.shared.core.network.SyncCoordinator
import com.digitalchopda.shared.data.repository.AuthRepository
import com.digitalchopda.shared.data.repository.CompanyRepository
import com.digitalchopda.shared.domain.model.Company
import com.digitalchopda.shared.getDevicePlatformKey
import com.digitalchopda.shared.network.ApiAiCreditsDto
import com.digitalchopda.shared.network.ApiAppVersionResponse
import com.digitalchopda.shared.network.ApiSettingsStatusResponse
import com.digitalchopda.shared.network.ApiStoreSettingsDto
import com.digitalchopda.shared.network.ApiSubscriptionStatusResponse
import com.digitalchopda.shared.network.InstantNetworkSyncMonitor
import com.digitalchopda.shared.platformUrlEncode
import com.digitalchopda.shared.rememberBluetoothPermissionRequester
import com.digitalchopda.shared.util.humanizeUserError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val PREF_AUTO_CLOUD_BACKUP = "auto_cloud_backup_pref"

private data class SettingsEntry(
    val id: String,
    val title: String,
    val subtitle: String?,
    val searchKeywords: String = "",
    val icon: ImageVector,
    val iconBg: Color,
    val iconTint: Color,
    val badgeText: String? = null,
    val badgeContainerColor: Color? = null,
    val badgeContentColor: Color? = null,
    val onClick: () -> Unit,
    val trailingContent: (@Composable () -> Unit)? = null
)

private fun formatInvoicePreview(prefix: String, nextNumber: Long, padding: Int): String {
    val cleanPrefix = prefix.trim().ifEmpty { "INV-" }
    val safeNext = nextNumber.coerceAtLeast(1L)
    val numStr = if (padding > 0) {
        safeNext.toString().padStart(padding.coerceIn(1, 8), '0')
    } else {
        safeNext.toString()
    }
    return "$cleanPrefix$numStr"
}

private fun formatShortPlanName(rawPlan: String): String = when (rawPlan.trim().uppercase()) {
    "PRO", "GROWTH PRO" -> "Growth Pro"
    "ENTERPRISE" -> "Enterprise"
    "STARTER", "" -> "Starter"
    else -> rawPlan.trim().lowercase().replaceFirstChar { it.uppercase() }
}

private fun formatUserRoleLabel(rawRole: String): String = when (rawRole.trim().lowercase()) {
    "admin" -> "Admin"
    "owner", "" -> "Owner"
    "staff" -> "Staff"
    "manager" -> "Manager"
    "accountant" -> "Accountant"
    else -> rawRole.trim().lowercase().replaceFirstChar { it.uppercase() }
}

private fun formatShortIsoTime(iso: String?): String {
    val clean = iso?.trim().orEmpty()
    if (clean.isBlank()) return "Not synced yet"
    val tIndex = clean.indexOf('T')
    return if (tIndex > 0 && clean.length >= tIndex + 6) {
        "${clean.substring(0, tIndex)} ${clean.substring(tIndex + 1, tIndex + 6)} UTC"
    } else {
        clean.take(19)
    }
}

private fun settingsMatches(entry: SettingsEntry, query: String): Boolean {
    if (query.isBlank()) return true
    val needle = query.trim().lowercase()
    return entry.title.lowercase().contains(needle) ||
        (entry.subtitle?.lowercase()?.contains(needle) == true) ||
        entry.searchKeywords.lowercase().contains(needle)
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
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
    onNavigateToCashAndBank: () -> Unit = {},
    onNavigateToExpenses: () -> Unit = {},
    onNavigateToVoiceBilling: () -> Unit = {},
    onNavigateToScanSlip: (mode: String) -> Unit = {},
    container: ChopdaAppContainer = LocalChopdaContainer.current
) {
    val scope = rememberCoroutineScope()
    val strings = LocalAppStrings.current
    val currentLang by languageManager.currentLanguage.collectAsStateWithLifecycle()
    val isBiometricEnabled by container.tokenStorage.biometricEnabledFlow.collectAsStateWithLifecycle()
    val isOnline by InstantNetworkSyncMonitor.isOnline.collectAsStateWithLifecycle()
    val isSyncingOutbox by InstantNetworkSyncMonitor.isSyncing.collectAsStateWithLifecycle()
    val isSseConnected by SyncCoordinator.isSseConnected.collectAsStateWithLifecycle()
    val activeThemeMode = ThemeManager.themeMode
    val isAdmin = remember { authRepository.isAdminUser() }
    val userRoleLabel = remember {
        formatUserRoleLabel(
            authRepository.getUserRole().ifBlank { if (isAdmin) "admin" else "owner" }
        )
    }

    val activeCompanyFlowVal by remember { companyRepository.getActiveCompanyFlow() }
        .collectAsStateWithLifecycle(initialValue = companyRepository.cachedActiveCompany)
    var activeCompany by remember {
        mutableStateOf(
            companyRepository.cachedActiveCompany ?: Company(
                id = 0L,
                firmName = "My Business",
                ownerName = "Admin User",
                gstin = "",
                phone = "",
                address = "",
                isActive = true,
                invoicePrefix = "INV-"
            )
        )
    }
    LaunchedEffect(activeCompanyFlowVal) {
        activeCompanyFlowVal?.let { activeCompany = it }
    }

    val pendingSyncCount by remember(activeCompany.id) {
        container.billingRepository.observePendingSyncCount(activeCompany.id)
    }.collectAsStateWithLifecycle(initialValue = 0)

    val companies by remember { companyRepository.getAllCompanies() }
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val displayCompanies = remember(companies, activeCompany) {
        if (companies.isNotEmpty()) companies else listOf(activeCompany)
    }

    // Search state
    var isSearchOpen by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    // WhatsApp status state
    var waStatusText by remember { mutableStateOf("CHECKING...") }
    var waQrDataUrl by remember { mutableStateOf<String?>(null) }
    var waLastError by remember { mutableStateOf<String?>(null) }
    var isWaChecking by remember { mutableStateOf(false) }

    // Subscription & AI Credits state
    var subscriptionStatus by remember { mutableStateOf<ApiSubscriptionStatusResponse?>(null) }
    var aiCredits by remember { mutableStateOf<ApiAiCreditsDto?>(null) }
    var versionCheckResult by remember { mutableStateOf<ApiAppVersionResponse?>(null) }

    // Local preferences
    var soundboxEnabled by remember { mutableStateOf(container.tokenStorage.isSoundboxEnabled()) }
    var printerRollWidth by remember { mutableStateOf(container.tokenStorage.getPrinterRollWidth()) }
    var autoCloudBackupPref by remember {
        mutableStateOf(container.tokenStorage.getPref(PREF_AUTO_CLOUD_BACKUP, "false") == "true")
    }
    var isManualSyncing by remember { mutableStateOf(false) }
    var isExportingBackup by remember { mutableStateOf(false) }
    var lastFastSyncIso by remember(activeCompany.id) {
        mutableStateOf(container.tokenStorage.getLastFastSyncTime(activeCompany.id))
    }

    // Modal visibility states
    var showPlansDialog by remember { mutableStateOf(false) }
    var showCompaniesSheet by remember { mutableStateOf(false) }
    var showGstDetailsDialog by remember { mutableStateOf(false) }
    var showUpiVpaDialog by remember { mutableStateOf(false) }
    var showStoreModal by remember { mutableStateOf(false) }
    var showEwayConfigModal by remember { mutableStateOf(false) }
    var showInvoicePrefixDialog by remember { mutableStateOf(false) }
    var showPaymentTermsDialog by remember { mutableStateOf(false) }
    var showPrinterDialog by remember { mutableStateOf(false) }
    var showFastSyncDialog by remember { mutableStateOf(false) }
    var showBackupDialog by remember { mutableStateOf(false) }
    var showStaffDialog by remember { mutableStateOf(false) }
    var showWaSheet by remember { mutableStateOf(false) }
    var showWaQrDialog by remember { mutableStateOf(false) }
    var showActivityLogDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showChangePwdModal by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showSupportDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }
    var showAddCompanyDialog by remember { mutableStateOf(false) }
    var showEditCompanyDialog by remember { mutableStateOf(false) }
    var deleteTargetCompany by remember { mutableStateOf<Company?>(null) }
    var lockedSettingsFeature by remember { mutableStateOf<Triple<String, String, String>?>(null) }

    val isPlanExpired = subscriptionStatus?.isExpired ?: activeCompany.isExpired
    val planTierRaw = subscriptionStatus?.effectivePlanTier?.takeIf { it.isNotBlank() } ?: activeCompany.plan
    val planDisplayName = remember(planTierRaw) { formatShortPlanName(planTierRaw) }
    val planDaysLeft = subscriptionStatus?.effectiveDaysLeft ?: 28
    val isStarterPlan = PlanFeatureGate.isStarterPlan(planTierRaw, isPlanExpired)

    fun applyWaStatus(s: ApiSettingsStatusResponse) {
        val nextStatus = s.whatsappWebStatus
            ?: if (s.whatsappConfigured) "CONNECTED" else "DISCONNECTED"
        waStatusText = nextStatus
        waQrDataUrl = s.whatsappWebQr
        waLastError = s.whatsappLastError
        if (s.whatsappBotEnabled != null && s.whatsappBotEnabled != activeCompany.whatsappBotEnabled) {
            activeCompany = activeCompany.copy(whatsappBotEnabled = s.whatsappBotEnabled)
        }
    }

    fun refreshWaStatus(silent: Boolean = false, autoInitIfDisconnected: Boolean = false) {
        scope.launch {
            if (!silent) isWaChecking = true
            try {
                val res = companyRepository.getSettingsStatus()
                val s = res.getOrNull()
                if (s != null) {
                    applyWaStatus(s)
                    val statusUpper = (s.whatsappWebStatus ?: "").uppercase()
                    if (autoInitIfDisconnected && statusUpper != "CONNECTED" && s.whatsappWebQr.isNullOrBlank()) {
                        val connRes = if (statusUpper == "LOGGED_OUT" || statusUpper == "ERROR") {
                            companyRepository.reconnectWhatsApp(forceReset = true)
                        } else {
                            companyRepository.connectWhatsApp()
                        }
                        connRes.getOrNull()?.let { applyWaStatus(it) }
                    }
                } else if (waStatusText == "CHECKING..." || !silent) {
                    waStatusText = "NATIVE_MODE"
                }
            } catch (e: CancellationException) {
                throw e
            } finally {
                if (!silent) isWaChecking = false
            }
        }
    }

    fun refreshSubscriptionStatus() {
        scope.launch {
            val subRes = companyRepository.getSubscriptionStatus()
            if (subRes.isSuccess) {
                subscriptionStatus = subRes.getOrNull()
            }
            val creditsRes = runCatching { container.apiService.getAiCredits() }.getOrNull()
            if (creditsRes != null && creditsRes.isSuccessful) {
                aiCredits = creditsRes.body()
            }
        }
    }

    fun triggerBackupExport() {
        if (isExportingBackup) return
        scope.launch {
            isExportingBackup = true
            try {
                val exportRes = authRepository.downloadAccountBackupZip()
                if (exportRes.isSuccess) {
                    val bytes = exportRes.getOrNull() ?: ByteArray(0)
                    val savedPath = container.pdfStorage.saveExportBytes(
                        subDir = "backups",
                        filename = "DigitalChopda_Full_Backup.zip",
                        mimeType = "application/zip",
                        bytes = bytes,
                        shareImmediately = true
                    )
                    if (savedPath != null) {
                        container.feedbackDriver.showToast("Backup exported (${bytes.size / 1024} KB)")
                    } else {
                        container.feedbackDriver.showToast("Failed to save backup archive", isError = true)
                    }
                } else {
                    container.feedbackDriver.showToast(
                        humanizeUserError(
                            exportRes.exceptionOrNull()?.message,
                            "Could not download backup archive. Please try again."
                        ),
                        isError = true
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } finally {
                isExportingBackup = false
            }
        }
    }

    fun triggerAppUpdateCheck() {
        scope.launch {
            try {
                val res = container.apiService.checkAppVersion(
                    platform = getDevicePlatformKey(),
                    version = container.appVersionNameValue,
                    build = container.appVersionCodeValue,
                    channel = container.distributionChannel
                )
                val body = res.body()
                if (res.isSuccessful && body != null) {
                    val remoteBuild = body.currentBuild ?: 0
                    if (body.forceUpdate || body.softUpdate || remoteBuild > container.appVersionCodeValue) {
                        versionCheckResult = body
                    } else {
                        container.feedbackDriver.showToast("DigitalChopda is up to date (v${container.appVersionNameValue})")
                    }
                } else {
                    container.feedbackDriver.showToast("Could not check for updates. Please try again.", isError = true)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                container.feedbackDriver.showToast("Could not check for updates. Check your connection.", isError = true)
            }
        }
    }

    fun triggerAddFirmFlow() {
        if (isPlanExpired) {
            showPlansDialog = true
            return
        }
        val limitMsg = checkCompanyCreationLimitMessage(
            planTier = planTierRaw,
            subscriptionStatus = subscriptionStatus?.effectiveStatus,
            currentCompanyCount = displayCompanies.size
        )
        if (limitMsg != null) {
            container.feedbackDriver.showToast(limitMsg, isError = true)
            showPlansDialog = true
        } else {
            showCompaniesSheet = false
            showAddCompanyDialog = true
        }
    }

    LaunchedEffect(showWaSheet, showWaQrDialog, waStatusText) {
        val shouldPoll = (showWaSheet || showWaQrDialog || waStatusText.equals("INITIALIZING", true)) &&
            !waStatusText.equals("CONNECTED", true) &&
            !waStatusText.equals("NATIVE_MODE", true)
        while (shouldPoll) {
            delay(1500L)
            val s = companyRepository.getSettingsStatus().getOrNull() ?: continue
            applyWaStatus(s)
            if (s.whatsappWebStatus.equals("CONNECTED", true)) break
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
        lastFastSyncIso = container.tokenStorage.getLastFastSyncTime(activeCompany.id)
    }

    LaunchedEffect(Unit) {
        SyncCoordinator.events.collect { event ->
            when (event.entity) {
                "businesses", "business", "settings", "subscription", "whatsapp" -> {
                    try {
                        companyRepository.syncCompaniesWithServer()
                    } catch (_: Exception) {}
                    refreshWaStatus(silent = true)
                    refreshSubscriptionStatus()
                }
                "fast_sync" -> {
                    lastFastSyncIso = container.tokenStorage.getLastFastSyncTime(activeCompany.id)
                }
            }
        }
    }

    // Derived labels for crisp rows
    val invoicePreview = remember(activeCompany.invoicePrefix, activeCompany.invoiceNextNumber, activeCompany.invoicePadding) {
        formatInvoicePreview(activeCompany.invoicePrefix, activeCompany.invoiceNextNumber, activeCompany.invoicePadding)
    }
    val bankSummary = remember(activeCompany.bankAccountNo, activeCompany.upiVpa, activeCompany.bankName) {
        when {
            activeCompany.bankAccountNo.isNotBlank() && activeCompany.upiVpa.isNotBlank() ->
                "A/C ****${activeCompany.bankAccountNo.takeLast(4)} • ${activeCompany.upiVpa}"
            activeCompany.bankAccountNo.isNotBlank() ->
                "${activeCompany.bankName.ifBlank { "Bank" }} • A/C ****${activeCompany.bankAccountNo.takeLast(4)}"
            activeCompany.upiVpa.isNotBlank() -> "UPI: ${activeCompany.upiVpa}"
            else -> "Not configured"
        }
    }
    val syncBadge = remember(isOnline, isSyncingOutbox, isManualSyncing, pendingSyncCount) {
        when {
            isSyncingOutbox || isManualSyncing -> Triple("Syncing", IconCyanBg, IconCyanInk)
            !isOnline -> Triple("Offline", WarningAmberBg, WarningAmberInk)
            pendingSyncCount > 0 -> Triple("$pendingSyncCount pending", WarningAmberBg, WarningAmberInk)
            else -> Triple("Synced", EmeraldJamaBg, EmeraldJamaInk)
        }
    }
    val waBadge = remember(waStatusText) {
        when (waStatusText.uppercase()) {
            "CONNECTED" -> Triple("Connected", EmeraldJamaBg, EmeraldJamaInk)
            "QR_READY" -> Triple("Link QR", WarningAmberBg, WarningAmberInk)
            "INITIALIZING", "CHECKING..." -> Triple("Connecting", BrandAccentSoft, BrandPrimaryBlueInk)
            "DISCONNECTED", "LOGGED_OUT", "ERROR" -> Triple("Off", RubyUdharBg, RubyUdharInk)
            else -> Triple("Device", IconEmeraldBg, IconEmeraldInk)
        }
    }
    val langShortCode = remember(currentLang) {
        when (currentLang) {
            AppLanguage.ENGLISH -> "EN"
            AppLanguage.GUJARATI -> "GJ"
            AppLanguage.HINDI -> "HI"
            AppLanguage.MARATHI -> "MR"
        }
    }
    val termsLabel = remember(activeCompany.defaultDueDays) {
        if (activeCompany.defaultDueDays <= 0) "Receipt" else "Net ${activeCompany.defaultDueDays}d"
    }

    // Build categorized Settings rows
    val businessEntries = listOf(
        SettingsEntry(
            id = "business_profile",
            title = "Business Profile",
            subtitle = activeCompany.address.ifBlank { activeCompany.phone.ifBlank { "Name, phone & address" } },
            searchKeywords = "firm owner name address phone email edit profile",
            icon = Icons.Default.Business,
            iconBg = IconBlueBg,
            iconTint = IconBlueInk,
            onClick = {
                if (isPlanExpired) showPlansDialog = true
                else showEditCompanyDialog = true
            }
        ),
        SettingsEntry(
            id = "gst_details",
            title = "GST Details",
            subtitle = activeCompany.gstin.ifBlank { "Add GSTIN & state" },
            searchKeywords = "gstin pan tax state registration gst hub",
            icon = Icons.Default.Verified,
            iconBg = IconIndigoBg,
            iconTint = IconIndigoInk,
            onClick = { showGstDetailsDialog = true }
        ),
        SettingsEntry(
            id = "multi_branch",
            title = "Multi-Branch",
            subtitle = "Active: ${activeCompany.firmName.ifBlank { "My Firm" }}",
            searchKeywords = "companies firms switch branch workspace add delete",
            icon = Icons.Default.Warehouse,
            iconBg = IconTealBg,
            iconTint = IconTealInk,
            onClick = { showCompaniesSheet = true },
            trailingContent = {
                TrailingPillAndChevron(
                    text = "${displayCompanies.size}",
                    containerColor = IconTealBg,
                    contentColor = IconTealInk
                )
            }
        ),
        SettingsEntry(
            id = "bank_upi",
            title = "Bank & UPI",
            subtitle = bankSummary,
            searchKeywords = "bank account ifsc branch upi vpa qr payment",
            icon = Icons.Default.AccountBalance,
            iconBg = IconEmeraldBg,
            iconTint = IconEmeraldInk,
            onClick = {
                if (isPlanExpired) showPlansDialog = true
                else showUpiVpaDialog = true
            }
        ),
        SettingsEntry(
            id = "storefront",
            title = "Digital Storefront",
            subtitle = "Online catalog & shareable link",
            searchKeywords = "online store catalog slug link description",
            icon = Icons.Default.Storefront,
            iconBg = IconVioletBg,
            iconTint = IconVioletInk,
            onClick = {
                if (isPlanExpired) showPlansDialog = true
                else showStoreModal = true
            }
        ),
        SettingsEntry(
            id = "eway_bill",
            title = "E-Way Bill API",
            subtitle = "NIC portal credentials",
            searchKeywords = "eway nic gsp transport credential api",
            icon = Icons.Default.LocalShipping,
            iconBg = IconCyanBg,
            iconTint = IconCyanInk,
            badgeText = if (isStarterPlan) "PRO" else null,
            badgeContainerColor = WarningAmberBg,
            badgeContentColor = WarningAmberInk,
            onClick = {
                when {
                    isPlanExpired -> showPlansDialog = true
                    isStarterPlan -> {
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
    )

    val billingEntries = listOf(
        SettingsEntry(
            id = "invoice_numbering",
            title = "Invoice Numbering",
            subtitle = "Prefix, start # & padding",
            searchKeywords = "invoice series prefix sequence start number padding bill",
            icon = Icons.Default.EditNote,
            iconBg = IconBlueBg,
            iconTint = IconBlueInk,
            onClick = {
                if (isPlanExpired) showPlansDialog = true
                else showInvoicePrefixDialog = true
            },
            trailingContent = {
                TrailingPillAndChevron(
                    text = invoicePreview,
                    containerColor = BrandAccentSoft,
                    contentColor = BrandPrimaryBlueInk
                )
            }
        ),
        SettingsEntry(
            id = "pdf_templates",
            title = "PDF Templates",
            subtitle = formatPdfTemplateLabel(activeCompany.invoiceTemplate),
            searchKeywords = "pdf format template classic modern logo signature round off",
            icon = Icons.Default.Description,
            iconBg = IconIndigoBg,
            iconTint = IconIndigoInk,
            onClick = {
                if (isPlanExpired) showPlansDialog = true
                else onNavigateToInvoiceSettings()
            }
        ),
        SettingsEntry(
            id = "payment_terms",
            title = "Payment Terms",
            subtitle = "Default invoice due days",
            searchKeywords = "due days credit period net payment terms",
            icon = Icons.Default.Schedule,
            iconBg = IconAmberBg,
            iconTint = IconAmberInk,
            onClick = {
                if (isPlanExpired) showPlansDialog = true
                else showPaymentTermsDialog = true
            },
            trailingContent = {
                TrailingPillAndChevron(
                    text = termsLabel,
                    containerColor = IconAmberBg,
                    contentColor = IconAmberInk
                )
            }
        ),
        SettingsEntry(
            id = "thermal_printer",
            title = "Thermal Printer",
            subtitle = "Bluetooth ESC/POS setup",
            searchKeywords = "printer bluetooth esc pos receipt 58mm 80mm roll",
            icon = Icons.Default.Print,
            iconBg = IconTealBg,
            iconTint = IconTealInk,
            onClick = { showPrinterDialog = true },
            trailingContent = {
                TrailingPillAndChevron(
                    text = "${printerRollWidth}mm",
                    containerColor = IconTealBg,
                    contentColor = IconTealInk
                )
            }
        ),
        SettingsEntry(
            id = "soundbox",
            title = "Soundbox Alerts",
            subtitle = "Spoken payment confirmations",
            searchKeywords = "audio chime sound voice alert test speaker",
            icon = Icons.AutoMirrored.Filled.VolumeUp,
            iconBg = IconEmeraldBg,
            iconTint = IconEmeraldInk,
            onClick = {
                val next = !soundboxEnabled
                soundboxEnabled = next
                container.tokenStorage.setSoundboxEnabled(next)
                if (next) container.soundEffectsDriver.playSuccess()
            },
            trailingContent = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(IconEmeraldBg)
                            .clickable { container.soundEffectsDriver.playSuccess() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Test Soundbox",
                            tint = IconEmeraldInk,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Switch(
                        checked = soundboxEnabled,
                        onCheckedChange = { enabled ->
                            soundboxEnabled = enabled
                            container.tokenStorage.setSoundboxEnabled(enabled)
                            if (enabled) container.soundEffectsDriver.playSuccess()
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = BrandPrimaryBlue,
                            uncheckedTrackColor = ChopdaSurfaceVariant
                        )
                    )
                }
            }
        )
    )

    val syncEntries = buildList {
        add(
            SettingsEntry(
                id = "fastsync",
                title = "FastSync Status",
                subtitle = "Pending queue & server sync",
                searchKeywords = "sync offline queue outbox server refresh delta",
                icon = Icons.Default.Refresh,
                iconBg = IconCyanBg,
                iconTint = IconCyanInk,
                onClick = { showFastSyncDialog = true },
                trailingContent = {
                    TrailingPillAndChevron(
                        text = syncBadge.first,
                        containerColor = syncBadge.second,
                        contentColor = syncBadge.third
                    )
                }
            )
        )
        add(
            SettingsEntry(
                id = "cloud_backup",
                title = "Auto Cloud Backup",
                subtitle = if (isExportingBackup) "Preparing archive .ZIP..." else "Export archive .ZIP • Auto soon",
                searchKeywords = "backup export zip archive cloud download restore data",
                icon = Icons.Default.Download,
                iconBg = IconBlueBg,
                iconTint = IconBlueInk,
                onClick = { showBackupDialog = true },
                trailingContent = {
                    TrailingPillAndChevron(
                        text = if (isExportingBackup) "Saving" else "Backup",
                        containerColor = BrandAccentSoft,
                        contentColor = BrandPrimaryBlueInk
                    )
                }
            )
        )
        add(
            SettingsEntry(
                id = "staff_permissions",
                title = "Staff & Permissions",
                subtitle = "Role access & team controls",
                searchKeywords = "team staff users rbac role permissions access owner admin",
                icon = Icons.Default.People,
                iconBg = IconIndigoBg,
                iconTint = IconIndigoInk,
                onClick = { showStaffDialog = true },
                trailingContent = {
                    TrailingPillAndChevron(
                        text = userRoleLabel,
                        containerColor = IconIndigoBg,
                        contentColor = IconIndigoInk
                    )
                }
            )
        )
        add(
            SettingsEntry(
                id = "whatsapp_auto",
                title = "WhatsApp Auto",
                subtitle = "Baileys link & auto dispatch",
                searchKeywords = "whatsapp baileys qr link bot auto dispatch reminders",
                icon = Icons.AutoMirrored.Filled.Chat,
                iconBg = IconEmeraldBg,
                iconTint = IconEmeraldInk,
                onClick = {
                    showWaSheet = true
                    refreshWaStatus(silent = false)
                },
                trailingContent = {
                    TrailingPillAndChevron(
                        text = waBadge.first,
                        containerColor = waBadge.second,
                        contentColor = waBadge.third
                    )
                }
            )
        )
        if (isAdmin) {
            add(
                SettingsEntry(
                    id = "activity_log",
                    title = "Activity Log",
                    subtitle = "Bills, edits & stock history",
                    searchKeywords = "audit activity log history admin changes",
                    icon = Icons.Default.History,
                    iconBg = IconAmberBg,
                    iconTint = IconAmberInk,
                    onClick = { showActivityLogDialog = true }
                )
            )
        }
    }

    val preferenceEntries = listOf(
        SettingsEntry(
            id = "language",
            title = "Language",
            subtitle = currentLang.displayName,
            searchKeywords = "language english gujarati hindi locale",
            icon = Icons.Default.Language,
            iconBg = IconBlueBg,
            iconTint = IconBlueInk,
            onClick = { showLanguageDialog = true },
            trailingContent = {
                TrailingPillAndChevron(
                    text = langShortCode,
                    containerColor = BrandAccentSoft,
                    contentColor = BrandPrimaryBlueInk
                )
            }
        ),
        SettingsEntry(
            id = "theme",
            title = "Theme",
            subtitle = "Display appearance mode",
            searchKeywords = "appearance dark light auto oled mode theme",
            icon = Icons.Default.Tune,
            iconBg = IconVioletBg,
            iconTint = IconVioletInk,
            onClick = { showThemeDialog = true },
            trailingContent = {
                TrailingPillAndChevron(
                    text = activeThemeMode.label,
                    containerColor = IconVioletBg,
                    contentColor = IconVioletInk
                )
            }
        ),
        SettingsEntry(
            id = "biometric",
            title = strings.biometricLockLabel.ifEmpty { "Biometric Lock" },
            subtitle = strings.biometricLockSubtitle.ifEmpty { "Require fingerprint or face" },
            searchKeywords = "biometric fingerprint face security app lock",
            icon = Icons.Default.Fingerprint,
            iconBg = IconIndigoBg,
            iconTint = IconIndigoInk,
            onClick = { container.tokenStorage.setBiometricEnabled(!isBiometricEnabled) },
            trailingContent = {
                Switch(
                    checked = isBiometricEnabled,
                    onCheckedChange = { container.tokenStorage.setBiometricEnabled(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = BrandPrimaryBlue,
                        uncheckedTrackColor = ChopdaSurfaceVariant
                    )
                )
            }
        ),
        SettingsEntry(
            id = "change_password",
            title = "Change Password",
            subtitle = "Update account password",
            searchKeywords = "password login security credentials",
            icon = Icons.Default.Lock,
            iconBg = IconAmberBg,
            iconTint = IconAmberInk,
            onClick = { showChangePwdModal = true }
        ),
        SettingsEntry(
            id = "privacy_policy",
            title = "Privacy & Policy",
            subtitle = "Privacy, terms & data info",
            searchKeywords = "privacy policy terms service legal dpdp",
            icon = Icons.Default.Shield,
            iconBg = IconTealBg,
            iconTint = IconTealInk,
            onClick = { showPrivacyDialog = true }
        ),
        SettingsEntry(
            id = "support_updates",
            title = "Support & Updates",
            subtitle = "Help desk & v${container.appVersionNameValue}",
            searchKeywords = "support help email update version check",
            icon = Icons.Default.SystemUpdate,
            iconBg = IconCyanBg,
            iconTint = IconCyanInk,
            onClick = { showSupportDialog = true }
        ),
        SettingsEntry(
            id = "delete_account",
            title = "Delete Account",
            subtitle = "Permanently erase account & data",
            searchKeywords = "delete erase account remove data dpdp",
            icon = Icons.Default.DeleteOutline,
            iconBg = IconRoseBg,
            iconTint = IconRoseInk,
            onClick = { showDeleteAccountDialog = true }
        )
    )

    val filteredBusiness = remember(businessEntries, searchQuery) {
        businessEntries.filter { settingsMatches(it, searchQuery) }
    }
    val filteredBilling = remember(billingEntries, searchQuery) {
        billingEntries.filter { settingsMatches(it, searchQuery) }
    }
    val filteredSync = remember(syncEntries, searchQuery) {
        syncEntries.filter { settingsMatches(it, searchQuery) }
    }
    val filteredPreferences = remember(preferenceEntries, searchQuery) {
        preferenceEntries.filter { settingsMatches(it, searchQuery) }
    }
    val isFiltering = searchQuery.isNotBlank()
    val hasAnySearchMatch = filteredBusiness.isNotEmpty() ||
        filteredBilling.isNotEmpty() ||
        filteredSync.isNotEmpty() ||
        filteredPreferences.isNotEmpty()

    Scaffold(
        containerColor = ChopdaCanvas,
        contentWindowInsets = if (showBackButton) {
            ScaffoldDefaults.contentWindowInsets
        } else {
            ChopdaLayoutTokens.nestedTabScaffoldInsets()
        },
        topBar = {
            Column(modifier = Modifier.background(ChopdaSurface)) {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "Settings",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    fontSize = 18.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = activeCompany.firmName.ifBlank { "My Business" },
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = TextSubtle,
                                    fontSize = 12.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    navigationIcon = {
                        if (showBackButton) {
                            Box(modifier = Modifier.padding(start = 12.dp, end = 6.dp)) {
                                ChopdaCircleBackButton(
                                    size = 36.dp,
                                    contentDescription = "Back",
                                    onClick = onNavigateBack
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                isSearchOpen = !isSearchOpen
                                if (!isSearchOpen) searchQuery = ""
                            }
                        ) {
                            Icon(
                                imageVector = if (isSearchOpen) Icons.Default.Close else Icons.Default.Search,
                                contentDescription = if (isSearchOpen) "Close search" else "Search settings",
                                tint = TextPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = ChopdaSurface)
                )
                AnimatedVisibility(
                    visible = isSearchOpen,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = ChopdaLayoutTokens.ScreenPadding,
                                end = ChopdaLayoutTokens.ScreenPadding,
                                bottom = 10.dp
                            )
                    ) {
                        SettingsInlineSearchField(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it },
                            placeholder = "Search settings..."
                        )
                    }
                }
                HorizontalDivider(color = ChopdaBorder, thickness = 1.dp)
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = ChopdaLayoutTokens.ScreenPadding),
            contentPadding = PaddingValues(
                top = 14.dp,
                bottom = ChopdaLayoutTokens.TabListBottomPadding + 12.dp
            ),
            verticalArrangement = Arrangement.spacedBy(ChopdaLayoutTokens.SectionGap)
        ) {
            if (!isFiltering) {
                // 1. Airy Profile Hero Card + Slim Subscription Banner grouped tightly
                item(key = "hero_and_plan") {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(ChopdaLayoutTokens.CardRadius),
                            color = ChopdaSurface,
                            border = BorderStroke(1.dp, ChopdaBorder),
                            tonalElevation = 0.dp,
                            shadowElevation = 0.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(BrandAccentSoft)
                                        .border(1.dp, BrandPrimaryBlueBorder, RoundedCornerShape(14.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = com.digitalchopda.shared.util.firmMonogram(activeCompany.firmName, "MB"),
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = BrandPrimaryBlue
                                    )
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = activeCompany.firmName.ifBlank { "My Business" },
                                        fontSize = 16.sp,
                                        lineHeight = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        ChopdaPillBadge(
                                            text = if (isPlanExpired) "Expired" else "Active",
                                            containerColor = if (isPlanExpired) RubyUdharBg else EmeraldJamaBg,
                                            contentColor = if (isPlanExpired) RubyUdharInk else EmeraldJamaInk
                                        )
                                        ChopdaPillBadge(
                                            text = userRoleLabel.uppercase(),
                                            containerColor = BrandAccentSoft,
                                            contentColor = BrandPrimaryBlueInk
                                        )
                                    }
                                    if (activeCompany.phone.isNotBlank()) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Phone,
                                                contentDescription = null,
                                                tint = TextSubtle,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = activeCompany.phone,
                                                fontSize = 12.sp,
                                                color = TextSubtle,
                                                maxLines = 1,
                                                style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                                            )
                                        }
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(ChopdaSurfaceVariant)
                                        .border(1.dp, ChopdaBorder, CircleShape)
                                        .clickable {
                                            if (isPlanExpired) showPlansDialog = true
                                            else showEditCompanyDialog = true
                                        }
                                        .padding(horizontal = 12.dp, vertical = 7.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Edit profile",
                                            tint = BrandPrimaryBlue,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = "Edit",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = BrandPrimaryBlue
                                        )
                                    }
                                }
                            }
                        }

                        // Slim Subscription Banner
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { showPlansDialog = true },
                            shape = RoundedCornerShape(16.dp),
                            color = if (isPlanExpired) RubyUdharBg else BrandAccentSoft,
                            border = BorderStroke(
                                1.dp,
                                if (isPlanExpired) RubyUdharBorder else BrandPrimaryBlueBorder
                            ),
                            tonalElevation = 0.dp,
                            shadowElevation = 0.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = null,
                                        tint = if (isPlanExpired) RubyUdharInk else BrandPrimaryBlue,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = if (isPlanExpired) {
                                            "$planDisplayName • Plan expired"
                                        } else {
                                            "$planDisplayName • $planDaysLeft ${if (planDaysLeft == 1) "day" else "days"} left"
                                        },
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isPlanExpired) RubyUdharInk else TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(if (isPlanExpired) RubyUdharInk else BrandPrimaryBlue)
                                        .padding(horizontal = 12.dp, vertical = 5.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (isPlanExpired) "Renew" else "Plans",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        // AI Credits Breakdown Card (all credit calculation lives in Settings)
                        aiCredits?.let { cr ->
                            val rem = cr.effectiveRemaining()
                            val creditColor = when {
                                cr.isExhausted -> RubyUdharInk
                                cr.isLow -> WarningAmberInk
                                else -> BrandPrimaryBlue
                            }
                            val creditBg = when {
                                cr.isExhausted -> RubyUdharBg
                                cr.isLow -> WarningAmberBg
                                else -> ChopdaSurface
                            }
                            val creditBorder = when {
                                cr.isExhausted -> RubyUdharBorder
                                cr.isLow -> WarningAmberBorder
                                else -> ChopdaBorder
                            }
                            val monthlyProgress = if (cr.monthlyAllowance > 0) {
                                (cr.monthlyRemaining.toFloat() / cr.monthlyAllowance.toFloat()).coerceIn(0f, 1f)
                            } else 0f
                            val breakdownParts = buildList {
                                add("Monthly ${cr.monthlyRemaining}/${cr.monthlyAllowance}")
                                if (cr.topupRemaining > 0) add("Top-Up ${cr.topupRemaining}")
                                add("Today ${cr.dailyUsed}/${cr.dailyCap}")
                            }
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = creditBg,
                                border = BorderStroke(1.dp, creditBorder),
                                tonalElevation = 0.dp,
                                shadowElevation = 0.dp
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 11.dp),
                                    verticalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.AutoAwesome,
                                                contentDescription = null,
                                                tint = creditColor,
                                                modifier = Modifier.size(17.dp)
                                            )
                                            Text(
                                                text = "AI Credits",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = TextPrimary
                                            )
                                        }
                                        Text(
                                            text = "$rem left",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = creditColor,
                                            style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(5.dp)
                                            .clip(CircleShape)
                                            .background(ChopdaBorder.copy(alpha = 0.55f))
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(monthlyProgress)
                                                .height(5.dp)
                                                .clip(CircleShape)
                                                .background(creditColor)
                                        )
                                    }
                                    Text(
                                        text = breakdownParts.joinToString("  •  "),
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = TextSubtle,
                                        style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                                    )
                                    Text(
                                        text = "Voice & AI Scan use credits (2 cr/page, 3 cr catalog) • Manual billing is free",
                                        fontSize = 10.5.sp,
                                        color = TextSubtle
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (isFiltering && !hasAnySearchMatch) {
                item(key = "empty_search") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(ChopdaLayoutTokens.CardRadius),
                        color = ChopdaSurface,
                        border = BorderStroke(1.dp, ChopdaBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = TextSubtle,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = "No settings match \"$searchQuery\"",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Try searching GST, invoice, printer, sync or language.",
                                fontSize = 12.sp,
                                color = TextSubtle
                            )
                        }
                    }
                }
            }

            // 2. BUSINESS & BRANCHES
            if (filteredBusiness.isNotEmpty()) {
                item(key = "section_business") {
                    SettingsGroupedSection(
                        title = "BUSINESS & BRANCHES",
                        entries = filteredBusiness
                    )
                }
            }

            // 3. BILLING & INVOICES
            if (filteredBilling.isNotEmpty()) {
                item(key = "section_billing") {
                    SettingsGroupedSection(
                        title = "BILLING & INVOICES",
                        entries = filteredBilling
                    )
                }
            }

            // 4. SYNC, BACKUP & DEVICES
            if (filteredSync.isNotEmpty()) {
                item(key = "section_sync") {
                    SettingsGroupedSection(
                        title = "SYNC, BACKUP & DEVICES",
                        entries = filteredSync
                    )
                }
            }

            // 5. APP PREFERENCES & ACCOUNT
            if (filteredPreferences.isNotEmpty()) {
                item(key = "section_prefs") {
                    SettingsGroupedSection(
                        title = "APP PREFERENCES & ACCOUNT",
                        entries = filteredPreferences
                    )
                }
            }

            if (!isFiltering) {
                // 6. Centered Soft-Rose Log Out Pill & Footer
                item(key = "logout_footer") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp, bottom = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(IconRoseBg)
                                .clickable { showLogoutDialog = true }
                                .padding(horizontal = 28.dp, vertical = 13.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Logout,
                                    contentDescription = "Log Out",
                                    tint = IconRoseInk,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Log Out",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = IconRoseInk
                                )
                            }
                        }

                        Text(
                            text = "DigitalChopda v${container.appVersionNameValue}",
                            fontSize = 11.5.sp,
                            color = TextSubtle,
                            fontWeight = FontWeight.Medium,
                            style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                        )
                    }
                }
            }
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // MODALS & BOTTOM SHEETS
    // ════════════════════════════════════════════════════════════════════════

    if (showGstDetailsDialog) {
        val gstinClean = activeCompany.gstin.trim().uppercase()
        val derivedPan = GstUtils.extractPanFromGstin(gstinClean) ?: "—"
        val resolvedCode = GstUtils.resolveStateCode(gstinClean, activeCompany.stateCode)
            ?: activeCompany.stateCode.ifBlank { "24" }
        val stateName = GstUtils.getStateByCode(resolvedCode) ?: "State $resolvedCode"

        ChopdaModalDialog(
            onDismissRequest = { showGstDetailsDialog = false },
            title = "GST Details",
            subtitle = activeCompany.firmName,
            icon = Icons.Default.Verified,
            iconTint = IconIndigoInk,
            isBottomSheet = true,
            buttons = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ChopdaModalSecondaryButton(
                        text = "Edit Details",
                        onClick = {
                            showGstDetailsDialog = false
                            if (isPlanExpired) showPlansDialog = true
                            else showEditCompanyDialog = true
                        },
                        modifier = Modifier.weight(1f)
                    )
                    ChopdaModalPrimaryButton(
                        text = "Open GST Hub",
                        onClick = {
                            showGstDetailsDialog = false
                            onNavigateToGst()
                        },
                        modifier = Modifier.weight(1.2f)
                    )
                }
            }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val isRegistered = gstinClean.length == 15
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Registration Status",
                        fontSize = 13.sp,
                        color = TextSubtle
                    )
                    ChopdaPillBadge(
                        text = if (isRegistered) "GST Registered" else "Unregistered",
                        containerColor = if (isRegistered) EmeraldJamaBg else WarningAmberBg,
                        contentColor = if (isRegistered) EmeraldJamaInk else WarningAmberInk
                    )
                }
                SettingsInfoTile(label = "GSTIN", value = gstinClean.ifBlank { "Not configured" })
                SettingsInfoTile(label = "PAN", value = derivedPan)
                SettingsInfoTile(label = "State of Supply", value = "$stateName ($resolvedCode)")
            }
        }
    }

    if (showCompaniesSheet) {
        var branchSearch by remember { mutableStateOf("") }
        val filteredFirms = remember(displayCompanies, branchSearch) {
            val q = branchSearch.trim().lowercase()
            if (q.isBlank()) displayCompanies
            else displayCompanies.filter {
                it.firmName.lowercase().contains(q) ||
                    it.gstin.lowercase().contains(q) ||
                    it.ownerName.lowercase().contains(q) ||
                    it.phone.lowercase().contains(q) ||
                    it.invoicePrefix.lowercase().contains(q)
            }
        }

        ChopdaModalDialog(
            onDismissRequest = { showCompaniesSheet = false },
            title = "Multi-Branch & Firms",
            subtitle = "${filteredFirms.size} of ${displayCompanies.size} businesses",
            icon = Icons.Default.Warehouse,
            iconTint = IconTealInk,
            isBottomSheet = true,
            scrollable = false,
            buttons = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ChopdaModalSecondaryButton(
                        text = "Close",
                        onClick = { showCompaniesSheet = false },
                        modifier = Modifier.weight(1f)
                    )
                    ChopdaModalPrimaryButton(
                        text = "+ Add Firm",
                        onClick = { triggerAddFirmFlow() },
                        modifier = Modifier.weight(1.2f)
                    )
                }
            }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SettingsInlineSearchField(
                    query = branchSearch,
                    onQueryChange = { branchSearch = it },
                    placeholder = "Search firm, GSTIN or prefix..."
                )

                if (filteredFirms.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No firms match \"$branchSearch\"",
                            fontSize = 13.sp,
                            color = TextSubtle
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 380.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, ChopdaBorder, RoundedCornerShape(14.dp)),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        itemsIndexed(
                            items = filteredFirms,
                            key = { _, comp -> if (comp.id > 0L) comp.id else comp.firmName.hashCode().toLong() }
                        ) { index, comp ->
                            val isActive = comp.id == activeCompany.id
                            val (avatarBg, avatarText) = getAvatarColors(comp.firmName)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(if (isActive) BrandAccentSoft else ChopdaSurface)
                                    .clickable {
                                        if (!isActive) {
                                            scope.launch {
                                                companyRepository.switchActiveCompany(comp.id)
                                                activeCompany = comp
                                                showCompaniesSheet = false
                                                container.feedbackDriver.showToast("Switched to ${comp.firmName}")
                                            }
                                        }
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(avatarBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = com.digitalchopda.shared.util.firmMonogram(comp.firmName, "MB"),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = avatarText
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = comp.firmName,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (comp.gstin.isNotBlank()) "GSTIN: ${comp.gstin}" else "Prefix: ${comp.invoicePrefix.ifEmpty { "INV-" }}",
                                        fontSize = 11.5.sp,
                                        color = TextSubtle,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                                    )
                                }
                                if (isActive) {
                                    ChopdaPillBadge(
                                        text = "Active",
                                        containerColor = EmeraldJamaBg,
                                        contentColor = EmeraldJamaInk
                                    )
                                } else {
                                    Text(
                                        text = "Switch",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = BrandPrimaryBlue
                                    )
                                }
                                if (displayCompanies.size > 1 && comp.id > 0L) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(IconRoseBg)
                                            .clickable {
                                                showCompaniesSheet = false
                                                deleteTargetCompany = comp
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DeleteOutline,
                                            contentDescription = "Delete Business",
                                            tint = IconRoseInk,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                            if (index < filteredFirms.lastIndex) {
                                HorizontalDivider(color = ChopdaBorder, thickness = 0.7.dp)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showInvoicePrefixDialog) {
        InvoiceNumberingDialog(
            initialPrefix = activeCompany.invoicePrefix.ifEmpty { "INV-" },
            initialNextNumber = activeCompany.invoiceNextNumber.coerceAtLeast(1L),
            initialPadding = activeCompany.invoicePadding.coerceAtLeast(0),
            onDismiss = { showInvoicePrefixDialog = false },
            onSave = { prefix, nextNumber, padding, onError ->
                scope.launch {
                    val updated = activeCompany.copy(
                        invoicePrefix = prefix,
                        invoiceNextNumber = nextNumber,
                        invoicePadding = padding
                    )
                    val res = companyRepository.saveInvoiceSettings(updated)
                    if (res.isSuccess) {
                        activeCompany = res.getOrDefault(updated)
                        showInvoicePrefixDialog = false
                        container.feedbackDriver.showToast(
                            "Invoice numbering updated (${formatInvoicePreview(prefix, nextNumber, padding)})"
                        )
                    } else {
                        val msg = humanizeUserError(
                            res.exceptionOrNull()?.message,
                            "Could not update invoice numbering."
                        )
                        onError(msg)
                        container.feedbackDriver.showToast(msg, isError = true)
                    }
                }
            }
        )
    }

    if (showPaymentTermsDialog) {
        var selectedDays by remember(activeCompany.defaultDueDays) {
            mutableIntStateOf(activeCompany.defaultDueDays.coerceAtLeast(0))
        }
        var isSavingTerms by remember { mutableStateOf(false) }
        var termsError by remember { mutableStateOf<String?>(null) }
        val dayChoices = listOf(0, 7, 15, 30, 45, 60)

        ChopdaModalDialog(
            onDismissRequest = { if (!isSavingTerms) showPaymentTermsDialog = false },
            title = "Payment Terms",
            subtitle = "Default due period for new sales invoices",
            icon = Icons.Default.Schedule,
            iconTint = IconAmberInk,
            isBottomSheet = true,
            buttons = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ChopdaModalSecondaryButton(
                        text = "Cancel",
                        enabled = !isSavingTerms,
                        onClick = { showPaymentTermsDialog = false },
                        modifier = Modifier.weight(1f)
                    )
                    ChopdaModalPrimaryButton(
                        text = if (isSavingTerms) "Saving..." else "Save Terms",
                        enabled = !isSavingTerms,
                        isLoading = isSavingTerms,
                        modifier = Modifier.weight(1.2f),
                        onClick = {
                            termsError = null
                            scope.launch {
                                isSavingTerms = true
                                try {
                                    val updated = activeCompany.copy(defaultDueDays = selectedDays)
                                    val res = companyRepository.saveInvoiceSettings(updated)
                                    if (res.isSuccess) {
                                        activeCompany = res.getOrDefault(updated)
                                        showPaymentTermsDialog = false
                                        container.feedbackDriver.showToast(
                                            if (selectedDays == 0) "Default set to Due on Receipt"
                                            else "Default payment terms set to Net $selectedDays ${if (selectedDays == 1) "day" else "days"}"
                                        )
                                    } else {
                                        val msg = humanizeUserError(
                                            res.exceptionOrNull()?.message,
                                            "Could not save payment terms."
                                        )
                                        termsError = msg
                                        container.feedbackDriver.showToast(msg, isError = true)
                                    }
                                } catch (e: CancellationException) {
                                    throw e
                                } finally {
                                    isSavingTerms = false
                                }
                            }
                        }
                    )
                }
            }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    dayChoices.forEach { days ->
                        val isSelected = selectedDays == days
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (isSelected) BrandPrimaryBlue else ChopdaSurfaceVariant)
                                .border(
                                    1.dp,
                                    if (isSelected) BrandPrimaryBlue else ChopdaBorder,
                                    CircleShape
                                )
                                .clickable { selectedDays = days }
                                .padding(horizontal = 16.dp, vertical = 9.dp)
                        ) {
                            Text(
                                text = if (days == 0) "Due on Receipt" else "Net $days ${if (days == 1) "day" else "days"}",
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else TextPrimary,
                                style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                            )
                        }
                    }
                }
                Text(
                    text = if (selectedDays == 0) {
                        "New invoices will default to due immediately on receipt."
                    } else {
                        "New invoices will automatically set due date to $selectedDays ${if (selectedDays == 1) "day" else "days"} from invoice date."
                    },
                    fontSize = 12.5.sp,
                    color = TextSubtle,
                    lineHeight = 18.sp
                )
                if (!termsError.isNullOrBlank()) {
                    Text(
                        text = termsError!!,
                        fontSize = 12.sp,
                        color = DangerRed,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }

    if (showFastSyncDialog) {
        ChopdaModalDialog(
            onDismissRequest = { if (!isManualSyncing) showFastSyncDialog = false },
            title = "FastSync Status",
            subtitle = "Real-time cloud & offline queue health",
            icon = Icons.Default.Refresh,
            iconTint = IconCyanInk,
            isBottomSheet = true,
            buttons = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ChopdaModalSecondaryButton(
                        text = "Close",
                        enabled = !isManualSyncing,
                        onClick = { showFastSyncDialog = false },
                        modifier = Modifier.weight(1f)
                    )
                    ChopdaModalPrimaryButton(
                        text = if (isManualSyncing || isSyncingOutbox) "Syncing..." else "Sync Now",
                        enabled = !isManualSyncing && !isSyncingOutbox && activeCompany.id > 0L,
                        isLoading = isManualSyncing || isSyncingOutbox,
                        modifier = Modifier.weight(1.2f),
                        onClick = {
                            scope.launch {
                                isManualSyncing = true
                                try {
                                    val ok = container.refreshAllDomainData(activeCompany.id, force = true)
                                    lastFastSyncIso = container.tokenStorage.getLastFastSyncTime(activeCompany.id)
                                    if (ok) {
                                        container.feedbackDriver.showToast("All records synced cleanly")
                                    } else {
                                        container.feedbackDriver.showToast(
                                            "Partial sync completed. Check connection if items remain.",
                                            isError = true
                                        )
                                    }
                                } catch (e: CancellationException) {
                                    throw e
                                } catch (e: Exception) {
                                    container.feedbackDriver.showToast(
                                        humanizeUserError(e.message, "Sync failed. Please check connection."),
                                        isError = true
                                    )
                                } finally {
                                    isManualSyncing = false
                                }
                            }
                        }
                    )
                }
            }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SettingsInfoTile(
                    label = "Network",
                    value = if (isOnline) "Online" else "Offline",
                    valueColor = if (isOnline) EmeraldJamaInk else WarningAmberInk
                )
                SettingsInfoTile(
                    label = "Live Events (SSE)",
                    value = if (isSseConnected) "Connected" else "Standby",
                    valueColor = if (isSseConnected) EmeraldJamaInk else TextSubtle
                )
                SettingsInfoTile(
                    label = "Pending Outbox",
                    value = if (pendingSyncCount == 0) "0 items • All synced" else "$pendingSyncCount pending changes",
                    valueColor = if (pendingSyncCount == 0) EmeraldJamaInk else WarningAmberInk
                )
                SettingsInfoTile(
                    label = "Last FastSync",
                    value = formatShortIsoTime(lastFastSyncIso)
                )
            }
        }
    }

    if (showBackupDialog) {
        ChopdaModalDialog(
            onDismissRequest = { if (!isExportingBackup) showBackupDialog = false },
            title = "Auto Cloud Backup",
            subtitle = "Full business export & backup preferences",
            icon = Icons.Default.Download,
            iconTint = IconBlueInk,
            isBottomSheet = true,
            buttons = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ChopdaModalSecondaryButton(
                        text = "Close",
                        enabled = !isExportingBackup,
                        onClick = { showBackupDialog = false },
                        modifier = Modifier.weight(0.9f)
                    )
                    ChopdaModalPrimaryButton(
                        text = if (isExportingBackup) "Exporting..." else "Download Backup (.ZIP)",
                        enabled = !isExportingBackup,
                        isLoading = isExportingBackup,
                        modifier = Modifier.weight(1.5f),
                        onClick = { triggerBackupExport() }
                    )
                }
            }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = ChopdaSurfaceVariant,
                    border = BorderStroke(1.dp, ChopdaBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Auto Backup Reminder",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary
                                )
                                ChopdaPillBadge(
                                    text = "LOCAL",
                                    containerColor = BrandAccentSoft,
                                    contentColor = BrandPrimaryBlueInk
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Saved on this device only. Scheduled cloud auto-backup is coming soon.",
                                fontSize = 11.5.sp,
                                color = TextSubtle,
                                lineHeight = 15.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Switch(
                            checked = autoCloudBackupPref,
                            onCheckedChange = { enabled ->
                                autoCloudBackupPref = enabled
                                container.tokenStorage.putPref(PREF_AUTO_CLOUD_BACKUP, enabled.toString())
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = BrandPrimaryBlue,
                                uncheckedTrackColor = ChopdaSurface
                            )
                        )
                    }
                }
                Text(
                    text = "Download a complete .ZIP snapshot of all businesses, invoices, party khata ledgers, and GST registers anytime.",
                    fontSize = 12.5.sp,
                    color = TextSubtle,
                    lineHeight = 18.sp
                )
            }
        }
    }

    if (showStaffDialog) {
        ChopdaModalDialog(
            onDismissRequest = { showStaffDialog = false },
            title = "Staff & Permissions",
            subtitle = "Role access for ${activeCompany.firmName}",
            icon = Icons.Default.People,
            iconTint = IconIndigoInk,
            isBottomSheet = true,
            buttons = {
                ChopdaModalPrimaryButton(
                    text = "Got It",
                    onClick = { showStaffDialog = false },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SettingsInfoTile(
                    label = "Your Current Role",
                    value = userRoleLabel.uppercase(),
                    valueColor = BrandPrimaryBlueInk
                )
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = BrandAccentSoft,
                    border = BorderStroke(1.dp, BrandPrimaryBlueBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Team invites & role matrix coming soon",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandPrimaryBlueInk
                        )
                        Text(
                            text = "Inviting staff members and customizing granular billing/report permissions will arrive in an upcoming release.",
                            fontSize = 12.sp,
                            color = TextMuted,
                            lineHeight = 17.sp
                        )
                    }
                }
            }
        }
    }

    if (showWaSheet) {
        val isEnterpriseUnlocked = PlanFeatureGate.isEnterprisePlan(planTierRaw, isPlanExpired)
        ChopdaModalDialog(
            onDismissRequest = { showWaSheet = false },
            title = "WhatsApp Auto",
            subtitle = "Baileys link & automated dispatch bot",
            icon = Icons.AutoMirrored.Filled.Chat,
            iconTint = IconEmeraldInk,
            isBottomSheet = true,
            buttons = {
                ChopdaModalSecondaryButton(
                    text = "Close",
                    onClick = { showWaSheet = false },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Connection Status",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextSubtle
                    )
                    ChopdaPillBadge(
                        text = waBadge.first,
                        containerColor = waBadge.second,
                        contentColor = waBadge.third
                    )
                }

                Text(
                    text = when (waStatusText.uppercase()) {
                        "CONNECTED" -> "Linked & online for direct PDF and reminder dispatch."
                        "QR_READY" -> "QR code ready — scan from WhatsApp → Linked Devices."
                        "INITIALIZING" -> "Connecting to WhatsApp Business..."
                        "DISCONNECTED", "LOGGED_OUT" -> "Offline — tap Link QR or share via device WhatsApp."
                        else -> "Direct device WhatsApp sharing is active."
                    },
                    fontSize = 12.5.sp,
                    color = TextSubtle,
                    lineHeight = 18.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ChopdaModalSecondaryButton(
                        text = if (isWaChecking) "Checking..." else "Refresh",
                        enabled = !isWaChecking,
                        modifier = Modifier.weight(1f),
                        onClick = { refreshWaStatus(silent = false, autoInitIfDisconnected = true) }
                    )
                    ChopdaModalPrimaryButton(
                        text = when {
                            waStatusText.equals("CONNECTED", true) -> "View Session"
                            !waQrDataUrl.isNullOrBlank() -> "Show QR"
                            else -> "Link QR"
                        },
                        enabled = !isWaChecking,
                        isLoading = isWaChecking,
                        modifier = Modifier.weight(1.2f),
                        onClick = {
                            scope.launch {
                                isWaChecking = true
                                try {
                                    val res = if (waStatusText.equals("LOGGED_OUT", true) || waStatusText.equals("ERROR", true)) {
                                        companyRepository.reconnectWhatsApp(forceReset = true)
                                    } else {
                                        companyRepository.connectWhatsApp()
                                    }
                                    val s = res.getOrNull()
                                    if (s != null) {
                                        applyWaStatus(s)
                                        showWaQrDialog = true
                                    } else {
                                        container.feedbackDriver.showToast(
                                            humanizeUserError(res.exceptionOrNull()?.message, "Could not load QR link. Please try again."),
                                            isError = true
                                        )
                                    }
                                } catch (e: CancellationException) {
                                    throw e
                                } finally {
                                    isWaChecking = false
                                }
                            }
                        }
                    )
                }

                if (!waQrDataUrl.isNullOrBlank() && !waStatusText.equals("CONNECTED", true)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(ChopdaSurfaceVariant)
                            .border(1.dp, ChopdaBorder, RoundedCornerShape(14.dp))
                            .clickable { showWaQrDialog = true }
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Scan from WhatsApp → Linked Devices",
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White)
                                .border(1.dp, ChopdaBorder, RoundedCornerShape(10.dp))
                                .padding(8.dp)
                        ) {
                            PlatformBase64ImagePreview(
                                dataUrl = waQrDataUrl!!,
                                modifier = Modifier.size(168.dp)
                            )
                        }
                        Text(
                            text = "Tap QR to enlarge",
                            color = TextSubtle,
                            fontSize = 11.sp
                        )
                    }
                } else if (!waLastError.isNullOrBlank()) {
                    Text(
                        text = waLastError!!,
                        fontSize = 12.sp,
                        color = DangerRed,
                        lineHeight = 16.sp
                    )
                }

                HorizontalDivider(color = ChopdaBorder, thickness = 0.8.dp)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Automated Dispatch Bot",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                            if (!isEnterpriseUnlocked) {
                                ChopdaPillBadge(
                                    text = "ENTERPRISE",
                                    containerColor = WarningAmberBg,
                                    contentColor = WarningAmberInk
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isEnterpriseUnlocked) {
                                "Auto-send GST invoice PDFs and payment reminders on WhatsApp"
                            } else {
                                "24/7 Self-Service Bot requires Multi-Firm Enterprise plan"
                            },
                            fontSize = 11.5.sp,
                            color = TextSubtle,
                            lineHeight = 15.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Switch(
                        checked = isEnterpriseUnlocked && activeCompany.whatsappBotEnabled,
                        onCheckedChange = { isChecked ->
                            if (isPlanExpired) {
                                showWaSheet = false
                                showPlansDialog = true
                            } else if (!isEnterpriseUnlocked) {
                                showWaSheet = false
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
                                    } else {
                                        activeCompany = prevState
                                        val rawMsg = res.exceptionOrNull()?.message
                                        val msg = humanizeUserError(rawMsg, "Could not update WhatsApp Bot setting.")
                                        container.feedbackDriver.showToast(msg, isError = true)
                                        if (rawMsg?.contains("Enterprise", ignoreCase = true) == true ||
                                            rawMsg?.contains("Plan", ignoreCase = true) == true ||
                                            rawMsg?.contains("expired", ignoreCase = true) == true
                                        ) {
                                            showWaSheet = false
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
                            uncheckedTrackColor = ChopdaSurfaceVariant
                        )
                    )
                }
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
            title = "Digital Storefront",
            subtitle = "Online catalog & shareable storefront link",
            icon = Icons.Default.Storefront,
            iconTint = IconVioletInk,
            isBottomSheet = true
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Enable Public Online Store",
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                    Switch(checked = storeEnabled, onCheckedChange = { storeEnabled = it })
                }
                OutlinedTextField(
                    value = storeSlug,
                    onValueChange = { storeSlug = it },
                    label = { Text("Store URL Slug") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = storeDesc,
                    onValueChange = { storeDesc = it },
                    label = { Text("Store Description") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    ChopdaModalSecondaryButton(
                        text = "Cancel",
                        onClick = { showStoreModal = false },
                        enabled = !isSaving,
                        modifier = Modifier.weight(1f)
                    )
                    ChopdaModalPrimaryButton(
                        text = if (isSaving) "Saving..." else "Save Store",
                        enabled = !isSaving,
                        isLoading = isSaving,
                        modifier = Modifier.weight(1.3f),
                        onClick = {
                            scope.launch {
                                isSaving = true
                                try {
                                    val res = companyRepository.updateStoreSettings(
                                        ApiStoreSettingsDto(
                                            storeSlug = storeSlug.trim().ifBlank { null },
                                            storeEnabled = storeEnabled,
                                            storeDescription = storeDesc.trim().ifBlank { null }
                                        )
                                    )
                                    if (res.isSuccess) {
                                        showStoreModal = false
                                        container.feedbackDriver.showToast("Storefront settings saved")
                                    } else {
                                        container.feedbackDriver.showToast(
                                            humanizeUserError(res.exceptionOrNull()?.message, "Could not save storefront settings."),
                                            isError = true
                                        )
                                    }
                                } catch (e: CancellationException) {
                                    throw e
                                } finally {
                                    isSaving = false
                                }
                            }
                        }
                    )
                }
            }
        }
    }

    if (showEwayConfigModal) {
        var ewayEnabled by remember { mutableStateOf(false) }
        var ewayProvider by remember { mutableStateOf("sandbox") }
        var ewayEnvironment by remember { mutableStateOf("production") }
        var ewayUser by remember { mutableStateOf("") }
        var ewayPass by remember { mutableStateOf("") }
        var ewayHasPassword by remember { mutableStateOf(false) }
        var ewayClientId by remember { mutableStateOf("") }
        var ewayClientSecret by remember { mutableStateOf("") }
        var ewayHasClientSecret by remember { mutableStateOf(false) }
        var ewayStatus by remember { mutableStateOf("unconfigured") }
        var showAdvancedGsp by remember { mutableStateOf(false) }
        var isSaving by remember { mutableStateOf(false) }
        var isTesting by remember { mutableStateOf(false) }
        var testFeedback by remember { mutableStateOf<String?>(null) }
        LaunchedEffect(Unit) {
            companyRepository.getEwayBillConfig().getOrNull()?.let { cfg ->
                ewayEnabled = cfg.enabled
                if (cfg.provider.isNotBlank()) ewayProvider = cfg.provider
                if (cfg.environment.isNotBlank()) ewayEnvironment = cfg.environment
                ewayUser = cfg.username.orEmpty()
                ewayHasPassword = cfg.hasPassword
                ewayClientId = cfg.clientId.orEmpty()
                ewayHasClientSecret = cfg.hasClientSecret
                ewayStatus = cfg.status
                if (!cfg.clientId.isNullOrBlank() || cfg.provider != "sandbox" || cfg.environment != "production") {
                    showAdvancedGsp = true
                }
            }
        }
        ChopdaModalDialog(
            onDismissRequest = { if (!isSaving && !isTesting) showEwayConfigModal = false },
            title = "NIC E-Way Bill Config",
            subtitle = "Business GSTIN: ${activeCompany.gstin.ifBlank { "Set GSTIN in Business Profile" }}",
            icon = Icons.Default.LocalShipping,
            iconTint = IconCyanInk,
            isBottomSheet = true
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Enable Live E-Way Generation",
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                    Switch(checked = ewayEnabled, onCheckedChange = { ewayEnabled = it })
                }
                OutlinedTextField(
                    value = ewayUser,
                    onValueChange = { ewayUser = it },
                    label = { Text("NIC API Username") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = ewayPass,
                    onValueChange = { ewayPass = it },
                    label = { Text(if (ewayHasPassword) "NIC API Password (•••••••• saved)" else "NIC API Password") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(ElevatedSlate)
                        .clickable { showAdvancedGsp = !showAdvancedGsp }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "GSP Gateway & Environment ($ewayProvider • $ewayEnvironment)",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DarkNavy
                    )
                    Icon(
                        imageVector = if (showAdvancedGsp) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = DarkNavy
                    )
                }
                if (showAdvancedGsp) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf("sandbox" to "Sandbox GSP", "masterindia" to "MasterIndia", "cleartax" to "ClearTax", "direct" to "Direct NIC").forEach { (key, label) ->
                            val selected = ewayProvider == key
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) BrandPrimaryBlue else ElevatedSlate)
                                    .border(1.dp, if (selected) BrandPrimaryBlue else BorderStrokeDark, RoundedCornerShape(8.dp))
                                    .clickable { ewayProvider = key }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (selected) Color.White else DarkNavy)
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf("production" to "Live Production", "sandbox" to "Sandbox Test").forEach { (envKey, envLabel) ->
                            val selected = ewayEnvironment == envKey
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) BrandAccentSoft else ElevatedSlate)
                                    .border(1.dp, if (selected) BrandPrimaryBlue else BorderStrokeDark, RoundedCornerShape(8.dp))
                                    .clickable { ewayEnvironment = envKey }
                                    .padding(vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(envLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (selected) BrandPrimaryBlue else DarkNavy)
                            }
                        }
                    }
                    OutlinedTextField(
                        value = ewayClientId,
                        onValueChange = { ewayClientId = it },
                        label = { Text("Custom GSP Client ID (Optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = ewayClientSecret,
                        onValueChange = { ewayClientSecret = it },
                        label = { Text(if (ewayHasClientSecret) "Client Secret (•••••••• saved)" else "Custom GSP Client Secret (Optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (!testFeedback.isNullOrBlank()) {
                    Text(
                        text = testFeedback!!,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (ewayStatus == "connected") EmeraldJama else DangerRed
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    ChopdaModalSecondaryButton(
                        text = if (isTesting) "Testing..." else "Test",
                        enabled = !isSaving && !isTesting,
                        modifier = Modifier.weight(0.9f),
                        onClick = {
                            scope.launch {
                                isTesting = true
                                try {
                                    val res = companyRepository.testEwayBillConfig(
                                        username = ewayUser.trim(),
                                        password = ewayPass.trim(),
                                        provider = ewayProvider,
                                        environment = ewayEnvironment,
                                        clientId = ewayClientId.trim(),
                                        clientSecret = ewayClientSecret.trim()
                                    )
                                    res.onSuccess { tr ->
                                        ewayStatus = tr.status ?: if (tr.success) "connected" else "error"
                                        testFeedback = tr.message ?: tr.error ?: if (tr.success) "Connection verified" else "Verification failed"
                                    }.onFailure { err ->
                                        ewayStatus = "error"
                                        testFeedback = humanizeUserError(err.message, "Connection test failed.")
                                    }
                                } catch (e: CancellationException) {
                                    throw e
                                } finally {
                                    isTesting = false
                                }
                            }
                        }
                    )
                    ChopdaModalPrimaryButton(
                        text = if (isSaving) "Saving..." else "Save Config",
                        enabled = !isSaving && !isTesting,
                        isLoading = isSaving,
                        modifier = Modifier.weight(1.4f),
                        onClick = {
                            scope.launch {
                                isSaving = true
                                try {
                                    val res = companyRepository.saveEwayBillConfig(
                                        enabled = ewayEnabled,
                                        username = ewayUser.trim(),
                                        password = ewayPass.trim(),
                                        provider = ewayProvider,
                                        environment = ewayEnvironment,
                                        clientId = ewayClientId.trim(),
                                        clientSecret = ewayClientSecret.trim()
                                    )
                                    if (res.isSuccess) {
                                        showEwayConfigModal = false
                                        container.feedbackDriver.showToast(res.getOrNull()?.message ?: "E-Way Bill config saved")
                                    } else {
                                        container.feedbackDriver.showToast(
                                            humanizeUserError(res.exceptionOrNull()?.message, "Could not save E-Way Bill settings."),
                                            isError = true
                                        )
                                    }
                                } catch (e: CancellationException) {
                                    throw e
                                } finally {
                                    isSaving = false
                                }
                            }
                        }
                    )
                }
            }
        }
    }

    if (showLanguageDialog) {
        val langOptions = listOf(
            Triple("EN", AppLanguage.ENGLISH, "English"),
            Triple("GJ", AppLanguage.GUJARATI, "ગુજરાતી"),
            Triple("HI", AppLanguage.HINDI, "हिन्दी"),
            Triple("MR", AppLanguage.MARATHI, "मराठी")
        )
        ChopdaModalDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = "App Language",
            subtitle = "Choose your preferred display language",
            icon = Icons.Default.Language,
            iconTint = IconBlueInk,
            isBottomSheet = true
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, ChopdaBorder, RoundedCornerShape(14.dp))
            ) {
                langOptions.forEachIndexed { idx, (code, lang, nativeName) ->
                    val selected = currentLang == lang
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (selected) BrandAccentSoft else ChopdaSurface)
                            .clickable {
                                languageManager.setLanguage(lang)
                                showLanguageDialog = false
                            }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ChopdaPillBadge(
                            text = code,
                            containerColor = if (selected) BrandPrimaryBlue else ChopdaSurfaceVariant,
                            contentColor = if (selected) Color.White else TextMuted
                        )
                        Text(
                            text = nativeName,
                            fontSize = 14.5.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        if (selected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Selected",
                                tint = BrandPrimaryBlue,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    if (idx < langOptions.lastIndex) {
                        HorizontalDivider(color = ChopdaBorder, thickness = 0.8.dp)
                    }
                }
            }
        }
    }

    if (showThemeDialog) {
        ChopdaModalDialog(
            onDismissRequest = { showThemeDialog = false },
            title = "Theme",
            subtitle = "Switch between light, OLED dark or system mode",
            icon = Icons.Default.Tune,
            iconTint = IconVioletInk,
            isBottomSheet = true
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, ChopdaBorder, RoundedCornerShape(14.dp))
            ) {
                val modes = AppThemeMode.entries
                modes.forEachIndexed { idx, mode ->
                    val selected = activeThemeMode == mode
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (selected) BrandAccentSoft else ChopdaSurface)
                            .clickable {
                                ThemeManager.updateThemeMode(mode)
                                showThemeDialog = false
                            }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${mode.label} Mode",
                            fontSize = 14.5.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = TextPrimary
                        )
                        if (selected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Selected",
                                tint = BrandPrimaryBlue,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    if (idx < modes.lastIndex) {
                        HorizontalDivider(color = ChopdaBorder, thickness = 0.8.dp)
                    }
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
            title = "Change Password",
            subtitle = "Update your login password securely",
            icon = Icons.Default.Lock,
            iconTint = IconAmberInk,
            isBottomSheet = true
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = curPwd,
                    onValueChange = { curPwd = it },
                    label = { Text("Current Password") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = newPwd,
                    onValueChange = { newPwd = it },
                    label = { Text("New Password (min 6 chars)") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    ChopdaModalSecondaryButton(
                        text = "Cancel",
                        onClick = { showChangePwdModal = false },
                        enabled = !isSaving,
                        modifier = Modifier.weight(1f)
                    )
                    ChopdaModalPrimaryButton(
                        text = if (isSaving) "Updating..." else "Update Password",
                        enabled = !isSaving,
                        isLoading = isSaving,
                        modifier = Modifier.weight(1.3f),
                        onClick = {
                            if (curPwd.isBlank() || newPwd.length < 6) {
                                container.feedbackDriver.showToast("Enter current password & new password (6+ chars)")
                                return@ChopdaModalPrimaryButton
                            }
                            scope.launch {
                                isSaving = true
                                try {
                                    val res = companyRepository.changePassword(curPwd, newPwd)
                                    if (res.isSuccess) {
                                        showChangePwdModal = false
                                        container.feedbackDriver.showToast("Password updated")
                                    } else {
                                        container.feedbackDriver.showToast(
                                            humanizeUserError(res.exceptionOrNull()?.message, "Could not update password."),
                                            isError = true
                                        )
                                    }
                                } catch (e: CancellationException) {
                                    throw e
                                } finally {
                                    isSaving = false
                                }
                            }
                        }
                    )
                }
            }
        }
    }

    if (showPrivacyDialog) {
        ChopdaModalDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = "Privacy & Policy",
            subtitle = "Legal documents & data transparency",
            icon = Icons.Default.Shield,
            iconTint = IconTealInk,
            isBottomSheet = true
        ) {
            ChopdaGroupedCard {
                ChopdaGroupedRow(
                    title = "Privacy Policy",
                    subtitle = "digitalchopda.in/privacy",
                    icon = Icons.Default.Security,
                    iconBg = IconTealBg,
                    iconTint = IconTealInk,
                    onClick = { container.shareLauncher.openUrl("https://digitalchopda.in/privacy") }
                )
                ChopdaGroupedRow(
                    title = "Terms of Service",
                    subtitle = "digitalchopda.in/terms",
                    icon = Icons.Default.Description,
                    iconBg = IconBlueBg,
                    iconTint = IconBlueInk,
                    onClick = { container.shareLauncher.openUrl("https://digitalchopda.in/terms") }
                )
                ChopdaGroupedRow(
                    title = "Web Account Deletion",
                    subtitle = "digitalchopda.in/delete-account",
                    icon = Icons.Default.Info,
                    iconBg = IconIndigoBg,
                    iconTint = IconIndigoInk,
                    showDivider = false,
                    onClick = { container.shareLauncher.openUrl("https://digitalchopda.in/delete-account") }
                )
            }
        }
    }

    if (showSupportDialog) {
        ChopdaModalDialog(
            onDismissRequest = { showSupportDialog = false },
            title = "Support & Updates",
            subtitle = "Installed: v${container.appVersionNameValue} (Build ${container.appVersionCodeValue})",
            icon = Icons.Default.SystemUpdate,
            iconTint = IconCyanInk,
            isBottomSheet = true
        ) {
            ChopdaGroupedCard {
                ChopdaGroupedRow(
                    title = "Email Support",
                    subtitle = "support@digitalchopda.in",
                    icon = Icons.AutoMirrored.Filled.Chat,
                    iconBg = IconBlueBg,
                    iconTint = IconBlueInk,
                    onClick = {
                        val opened = container.shareLauncher.openUrl(
                            "mailto:support@digitalchopda.in?subject=${platformUrlEncode("Support Request: ${activeCompany.firmName}")}"
                        )
                        if (!opened) {
                            container.feedbackDriver.showToast("Contact support@digitalchopda.in")
                        }
                    }
                )
                ChopdaGroupedRow(
                    title = "Check for Update",
                    subtitle = "Check Play / latest app release",
                    icon = Icons.Default.SystemUpdate,
                    iconBg = IconCyanBg,
                    iconTint = IconCyanInk,
                    showDivider = false,
                    onClick = {
                        showSupportDialog = false
                        triggerAppUpdateCheck()
                    }
                )
            }
        }
    }

    versionCheckResult?.let { info ->
        val baseServer = container.tokenStorage.getBaseUrl().removeSuffix("/api/").removeSuffix("/")
        val resolvedUrl = resolveAppUpdateUrl(
            distributionChannel = container.distributionChannel,
            serverUpdateUrl = info.updateUrl,
            baseServerOrigin = baseServer
        )
        ForceUpdateDialog(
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
        var passwordInput by remember { mutableStateOf("") }
        var otpInput by remember { mutableStateOf("") }
        var confirmPhraseInput by remember { mutableStateOf("") }
        var isSendingOtp by remember { mutableStateOf(false) }
        var isDeletingAccount by remember { mutableStateOf(false) }
        var deleteError by remember { mutableStateOf<String?>(null) }
        var otpSentNote by remember { mutableStateOf<String?>(null) }

        val canSubmit = !isDeletingAccount &&
            confirmPhraseInput.trim() == "DELETE" &&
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
                            deleteError = null
                            scope.launch {
                                isDeletingAccount = true
                                try {
                                    val res = authRepository.deleteAccount(
                                        password = if (reauthMode == "password") passwordInput else null,
                                        otp = if (reauthMode == "otp") otpInput.trim() else null,
                                        otpChannel = if (reauthMode == "otp") "email" else null,
                                        confirmPhrase = confirmPhraseInput.trim(),
                                        confirmDeleteOwnedWorkspacesAndStaff = true
                                    )
                                    if (res.isSuccess) {
                                        container.isSessionAuthenticated = false
                                        showDeleteAccountDialog = false
                                        container.feedbackDriver.showToast("Your account has been permanently deleted.")
                                        onLogoutSuccess()
                                    } else {
                                        deleteError = res.exceptionOrNull()?.message ?: "Failed to delete account"
                                    }
                                } catch (e: CancellationException) {
                                    throw e
                                } finally {
                                    isDeletingAccount = false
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
                        ChopdaTabOption("otp", "Use Email OTP")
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
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Text(
                        text = "A 6-digit verification code will be sent strictly to your registered account email.",
                        fontSize = 11.5.sp,
                        color = TextMuted,
                        lineHeight = 16.sp
                    )
                    Button(
                        onClick = {
                            deleteError = null
                            otpSentNote = null
                            scope.launch {
                                isSendingOtp = true
                                try {
                                    val otpRes = authRepository.requestAccountDeletionOtp()
                                    if (otpRes.isSuccess) {
                                        otpSentNote = otpRes.getOrNull()
                                    } else {
                                        deleteError = otpRes.exceptionOrNull()?.message ?: "Failed to send Email OTP"
                                    }
                                } catch (e: CancellationException) {
                                    throw e
                                } finally {
                                    isSendingOtp = false
                                }
                            }
                        },
                        enabled = !isSendingOtp && !isDeletingAccount,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(if (isSendingOtp) "Sending Email OTP..." else "Send Deletion OTP to Registered Email")
                    }
                    if (!otpSentNote.isNullOrBlank()) {
                        Text(text = otpSentNote!!, fontSize = 11.5.sp, color = EmeraldJamaInk, fontWeight = FontWeight.SemiBold)
                    }
                    OutlinedTextField(
                        value = otpInput,
                        onValueChange = { if (it.length <= 6) otpInput = it },
                        label = { Text("6-Digit Email Verification OTP *") },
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
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, BorderStrokeDark)
                    ) {
                        Text("Cancel", color = TextMuted, fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = {
                            scope.launch {
                                authRepository.logout()
                                container.isSessionAuthenticated = false
                                showLogoutDialog = false
                                onLogoutSuccess()
                            }
                        },
                        modifier = Modifier.weight(1f).height(46.dp),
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
        currentPlanTier = planTierRaw,
        firmName = activeCompany.firmName,
        onDismissRequest = { showPlansDialog = false }
    )

    if (isAdmin) {
        UserActivityLogsDialog(
            isOpen = showActivityLogDialog,
            title = "Business Activity Log",
            subtitle = "Edits, invoices, payments, and stock updates",
            onDismissRequest = { showActivityLogDialog = false }
        )
    }

    if (lockedSettingsFeature != null) {
        val (fName, reqPlan, fDesc) = lockedSettingsFeature!!
        PlanFeatureLockedDialog(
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
                    container.feedbackDriver.showToast("Bank & UPI details saved successfully")
                }
            }
        )
    }

    if (showWaQrDialog) {
        ChopdaModalDialog(
            onDismissRequest = { showWaQrDialog = false },
            title = "WhatsApp Business",
            subtitle = "Link your business WhatsApp to send PDFs & reminders",
            icon = Icons.AutoMirrored.Filled.Chat,
            iconTint = EmeraldJama,
            widthFraction = 0.92f,
            buttons = {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { showWaQrDialog = false },
                        modifier = Modifier.weight(1f).height(44.dp),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, BorderStrokeDark)
                    ) {
                        Text("Close", color = TextMuted, fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick = {
                            if (isWaChecking) return@Button
                            scope.launch {
                                isWaChecking = true
                                try {
                                    val res = if (waStatusText.equals("CONNECTED", true)) {
                                        companyRepository.getSettingsStatus()
                                    } else {
                                        companyRepository.reconnectWhatsApp(
                                            forceReset = waStatusText.equals("LOGGED_OUT", true) || waStatusText.equals("ERROR", true)
                                        )
                                    }
                                    res.getOrNull()?.let { applyWaStatus(it) }
                                } catch (e: CancellationException) {
                                    throw e
                                } finally {
                                    isWaChecking = false
                                }
                            }
                        },
                        enabled = !isWaChecking,
                        modifier = Modifier.weight(1f).height(44.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = if (isWaChecking) "LOADING..." else if (waStatusText.equals("CONNECTED", true)) "REFRESH" else "NEW QR",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatusPill(
                    text = "Status: $waStatusText",
                    textColor = if (waStatusText.equals("CONNECTED", true)) EmeraldJamaInk else BrandPrimaryBlueInk,
                    backgroundColor = if (waStatusText.equals("CONNECTED", true)) EmeraldJamaBg else BrandAccentSoft
                )
                if (!waQrDataUrl.isNullOrBlank() && !waStatusText.equals("CONNECTED", true)) {
                    Text(
                        text = "Scan this QR from WhatsApp → Linked Devices:",
                        fontSize = 12.sp,
                        color = TextSubtle
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White)
                            .border(1.dp, BorderStrokeDark, RoundedCornerShape(12.dp))
                            .padding(10.dp)
                    ) {
                        PlatformBase64ImagePreview(
                            dataUrl = waQrDataUrl!!,
                            modifier = Modifier.size(210.dp)
                        )
                    }
                } else if (waStatusText.equals("CONNECTED", true)) {
                    Text(
                        text = "Your WhatsApp Business session is active and ready for 1-tap bill and report dispatch.",
                        fontSize = 12.5.sp,
                        color = TextSubtle,
                        lineHeight = 18.sp
                    )
                } else if (isWaChecking || waStatusText.equals("INITIALIZING", true) || waStatusText.equals("CHECKING...", true)) {
                    CircularProgressIndicator(
                        color = BrandPrimaryBlue,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        text = "Generating pairing QR code...",
                        fontSize = 12.sp,
                        color = TextSubtle,
                        lineHeight = 17.sp
                    )
                } else {
                    Text(
                        text = waLastError?.takeIf { it.isNotBlank() }
                            ?: "Tap NEW QR below to generate a fresh WhatsApp pairing QR code.",
                        fontSize = 12.sp,
                        color = TextSubtle,
                        lineHeight = 17.sp
                    )
                }
            }
        }
    }

    deleteTargetCompany?.let { target ->
        var deletePhrase by remember(target.id) { mutableStateOf("") }
        var isDeletingBiz by remember(target.id) { mutableStateOf(false) }
        var bizDeleteError by remember(target.id) { mutableStateOf<String?>(null) }

        ChopdaModalDialog(
            onDismissRequest = { if (!isDeletingBiz) deleteTargetCompany = null },
            title = "Delete Business Workspace",
            subtitle = target.firmName,
            icon = Icons.Default.DeleteOutline,
            iconTint = DangerRed,
            widthFraction = 0.92f,
            buttons = {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { deleteTargetCompany = null },
                        enabled = !isDeletingBiz,
                        modifier = Modifier.weight(1f).height(44.dp),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, BorderStrokeDark)
                    ) {
                        Text("Cancel", color = TextMuted, fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick = {
                            bizDeleteError = null
                            scope.launch {
                                isDeletingBiz = true
                                try {
                                    val res = companyRepository.deleteBusiness(target.id, deletePhrase.trim())
                                    if (res.isSuccess) {
                                        deleteTargetCompany = null
                                        container.feedbackDriver.showToast(res.getOrDefault("Business deleted"))
                                    } else {
                                        bizDeleteError = res.exceptionOrNull()?.message ?: "Failed to delete business"
                                    }
                                } catch (e: CancellationException) {
                                    throw e
                                } finally {
                                    isDeletingBiz = false
                                }
                            }
                        },
                        enabled = !isDeletingBiz && deletePhrase.trim() == "DELETE",
                        modifier = Modifier.weight(1.2f).height(44.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DangerRed),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(if (isDeletingBiz) "DELETING..." else "DELETE FIRM", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Permanently deletes ${target.firmName} and its invoices, parties, stock, and ledgers (statutory GST totals are anonymized & retained for 8 years).",
                    fontSize = 12.sp,
                    color = TextSubtle,
                    lineHeight = 17.sp
                )
                OutlinedTextField(
                    value = deletePhrase,
                    onValueChange = { deletePhrase = it },
                    label = { Text("Type DELETE to confirm *") },
                    placeholder = { Text("DELETE") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (!bizDeleteError.isNullOrBlank()) {
                    Text(
                        text = bizDeleteError!!,
                        color = DangerRed,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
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
                val paper = if (width == 80) "80mm" else "58mm"
                if (!activeCompany.printerPaper.trim().equals(paper, ignoreCase = true)) {
                    val updated = activeCompany.copy(printerPaper = paper)
                    activeCompany = updated
                    if (!updated.isExpired) {
                        scope.launch {
                            withContext(Dispatchers.Default) {
                                companyRepository.saveInvoiceSettings(updated)
                            }
                        }
                    }
                }
            }
        )
    }
}

@Composable
private fun SettingsGroupedSection(
    title: String,
    entries: List<SettingsEntry>
) {
    ChopdaGroupedCard(sectionTitle = title) {
        entries.forEachIndexed { idx, entry ->
            ChopdaGroupedRow(
                title = entry.title,
                subtitle = entry.subtitle,
                icon = entry.icon,
                iconBg = entry.iconBg,
                iconTint = entry.iconTint,
                badgeText = entry.badgeText,
                badgeContainerColor = entry.badgeContainerColor,
                badgeContentColor = entry.badgeContentColor,
                showDivider = idx < entries.lastIndex,
                trailingContent = entry.trailingContent,
                onClick = entry.onClick
            )
        }
    }
}

@Composable
private fun TrailingPillAndChevron(
    text: String,
    containerColor: Color,
    contentColor: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        ChopdaPillBadge(
            text = text,
            containerColor = containerColor,
            contentColor = contentColor
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = TextSubtle,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun SettingsInfoTile(
    label: String,
    value: String,
    valueColor: Color = TextPrimary
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(ChopdaSurfaceVariant)
            .border(1.dp, ChopdaBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 12.5.sp,
            color = TextSubtle,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            fontSize = 13.sp,
            color = valueColor,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
        )
    }
}

@Composable
private fun SettingsInlineSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp),
        shape = RoundedCornerShape(14.dp),
        color = ChopdaSurfaceVariant,
        border = BorderStroke(1.dp, ChopdaBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = TextSubtle,
                modifier = Modifier.size(18.dp)
            )
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        fontSize = 13.5.sp,
                        color = TextSubtle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary
                    ),
                    cursorBrush = SolidColor(BrandPrimaryBlue),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (query.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .clickable { onQueryChange("") },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Clear",
                        tint = TextSubtle,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun InvoiceNumberingDialog(
    initialPrefix: String,
    initialNextNumber: Long,
    initialPadding: Int,
    onDismiss: () -> Unit,
    onSave: (prefix: String, nextNumber: Long, padding: Int, onError: (String) -> Unit) -> Unit
) {
    InvoiceNumberingModal(
        initialPrefix = initialPrefix,
        initialNextNumber = initialNextNumber.coerceIn(1L, Int.MAX_VALUE.toLong()).toInt(),
        initialPadding = initialPadding,
        allowManualMode = false,
        documentLabel = "Sales Invoice",
        onDismiss = onDismiss,
        onSaveAuto = { prefix, nextNumber, padding ->
            onSave(prefix, nextNumber.toLong(), padding) {}
        }
    )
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
    val cleanTrailing = remember(trailingText) {
        trailingText?.replace("›", "")?.trim()?.takeIf { it.isNotEmpty() }
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(ChopdaLayoutTokens.SettingsIconBoxSize)
                    .clip(RoundedCornerShape(ChopdaLayoutTokens.SettingsIconBoxRadius))
                    .background(BrandAccentSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    color = TextSubtle,
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (cleanTrailing != null) {
                StatusPill(
                    text = cleanTrailing,
                    textColor = BrandPrimaryBlue,
                    backgroundColor = BrandAccentSoft
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                contentDescription = null,
                tint = TextSubtle,
                modifier = Modifier.size(12.dp)
            )
        }
    }
}

@Composable
fun InvoicePrefixConfigDialog(
    initialPrefix: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    InvoiceNumberingDialog(
        initialPrefix = initialPrefix,
        initialNextNumber = 1L,
        initialPadding = 0,
        onDismiss = onDismiss,
        onSave = { prefix, _, _, _ -> onSave(prefix) }
    )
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
                    modifier = Modifier.weight(1f).height(46.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, BorderStrokeDark)
                ) {
                    Text("Cancel", color = TextMuted, fontWeight = FontWeight.SemiBold)
                }
                Button(
                    onClick = {
                        onSave(vpa.trim(), bankName.trim(), accountNo.trim(), ifsc.trim().uppercase(), branch.trim())
                    },
                    modifier = Modifier.weight(1f).height(46.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("SAVE DETAILS", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "These payment details appear on generated Tax Invoices, Quotations, and receipts for customer direct NEFT/RTGS/UPI transfers.",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = TextSubtle,
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp
                )
            )
            Spacer(modifier = Modifier.height(14.dp))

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
    var selectedWidth by remember { mutableIntStateOf(initialRollWidth) }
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
                    modifier = Modifier.weight(1f).height(46.dp),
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
                    modifier = Modifier.weight(1f).height(46.dp),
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
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ElevatedSlate)
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Image(
                        painter = painterResource(Res.drawable.illus_alert_printer),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(64.dp)
                    )
                    Text(
                        text = "No Bluetooth printers paired yet. Pair your ESC/POS thermal printer in Android Bluetooth Settings, then return here.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextSubtle,
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp
                        ),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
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
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = device.name.ifEmpty { "Bluetooth Printer" },
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = DarkNavy,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp
                                    )
                                )
                                Text(
                                    text = device.address,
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
                        if (idx < pairedDevices.lastIndex) {
                            HorizontalDivider(color = BorderStrokeDark, thickness = 0.8.dp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = {
                    if (!isPrinting) {
                        isPrinting = true
                        coroutineScope.launch {
                            try {
                                val printResult = printerDriver.printTestReceipt(company, selectedWidth)
                                if (printResult.isSuccess && printResult.getOrDefault(false)) {
                                    container.feedbackDriver.showToast("Test receipt sent to printer")
                                } else {
                                    val reason = printResult.exceptionOrNull()?.message?.takeIf { it.isNotBlank() }
                                        ?: "Check Bluetooth printer connection and try again."
                                    container.feedbackDriver.showToast("Print failed: $reason", isError = true)
                                }
                            } catch (_: Exception) {
                                container.feedbackDriver.showToast("Could not print receipt. Check printer connection.", isError = true)
                            } finally {
                                isPrinting = false
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(44.dp),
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
