package com.digitalchopda.shared.presentation.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalchopda.shared.ChopdaAppContainer
import com.digitalchopda.shared.LocalChopdaContainer
import com.digitalchopda.shared.core.designsystem.BentoBlueTint
import com.digitalchopda.shared.core.designsystem.BentoEmeraldCircle
import com.digitalchopda.shared.core.designsystem.BentoEmeraldInk
import com.digitalchopda.shared.core.designsystem.BentoEmeraldTint
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueBorder
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk
import com.digitalchopda.shared.core.designsystem.ChopdaBorder
import com.digitalchopda.shared.core.designsystem.ChopdaCanvas
import com.digitalchopda.shared.core.designsystem.ChopdaStatusChip
import com.digitalchopda.shared.core.designsystem.ChopdaSurface
import com.digitalchopda.shared.core.designsystem.ChopdaSurfaceVariant
import com.digitalchopda.shared.core.designsystem.ChopdaTone
import com.digitalchopda.shared.core.designsystem.DigitalChopdaLogoMark
import com.digitalchopda.shared.core.designsystem.EmeraldJamaBg
import com.digitalchopda.shared.core.designsystem.EmeraldJamaBorder
import com.digitalchopda.shared.core.designsystem.EmeraldJamaInk
import com.digitalchopda.shared.core.designsystem.HeroRoyalBorder
import com.digitalchopda.shared.core.designsystem.HeroRoyalEnd
import com.digitalchopda.shared.core.designsystem.HeroRoyalStart
import com.digitalchopda.shared.core.designsystem.RubyUdharBg
import com.digitalchopda.shared.core.designsystem.RubyUdharBorder
import com.digitalchopda.shared.core.designsystem.RubyUdharInk
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextPrimary
import com.digitalchopda.shared.core.designsystem.TextSubtle
import com.digitalchopda.shared.core.designsystem.ThemeManager
import com.digitalchopda.shared.core.localization.AppLanguage
import com.digitalchopda.shared.core.localization.LanguageManager
import com.digitalchopda.shared.core.localization.LocalAppStrings
import com.digitalchopda.shared.core.network.GstUtils
import com.digitalchopda.shared.data.repository.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val GST_STATE_CODES = GstUtils.GST_STATE_CODES

@Immutable
private data class AuthPalette(
    val headerBg: Color,
    val headerEndBg: Color,
    val headerBorder: Color,
    val headerGlow: Color,
    val headerPillBg: Color,
    val headerPillBorder: Color,
    val headerPillIcon: Color,
    val headerPillText: Color,
    val headerSubtext: Color,
    val eyebrowDot: Color,
    val eyebrowText: Color,
    val pageBg: Color,
    val cardBg: Color,
    val cardBorder: Color,
    val inkNavy: Color,
    val tabTrackBg: Color,
    val tabInactiveText: Color,
    val primaryBlue: Color,
    val primaryLink: Color,
    val fieldBg: Color,
    val fieldBorder: Color,
    val gstFieldBg: Color,
    val gstFieldBorder: Color,
    val placeholder: Color,
    val iconMuted: Color,
    val dividerLine: Color,
    val otpOutlineBorder: Color,
    val otpButtonBg: Color,
    val progressInactive: Color,
    val trustCardBg: Color,
    val trustBadgeBg: Color,
    val trustIcon: Color,
    val trustTitle: Color,
    val trustSubtitle: Color,
    val checkboxBorder: Color
)

private fun authPalette(isDark: Boolean): AuthPalette = AuthPalette(
    headerBg = HeroRoyalStart,
    headerEndBg = HeroRoyalEnd,
    headerBorder = HeroRoyalBorder,
    headerGlow = if (isDark) BrandPrimaryBlue.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.14f),
    headerPillBg = Color.White.copy(alpha = if (isDark) 0.12f else 0.15f),
    headerPillBorder = Color.White.copy(alpha = if (isDark) 0.22f else 0.28f),
    headerPillIcon = Color(0xFFE0ECFF),
    headerPillText = Color.White,
    headerSubtext = Color(0xFFDBEAFE),
    eyebrowDot = Color(0xFF6EE7B7),
    eyebrowText = Color(0xFFA7F3D0),
    pageBg = ChopdaCanvas,
    cardBg = ChopdaSurface,
    cardBorder = ChopdaBorder,
    inkNavy = TextPrimary,
    tabTrackBg = ChopdaSurfaceVariant,
    tabInactiveText = TextMuted,
    primaryBlue = BrandPrimaryBlue,
    primaryLink = BrandPrimaryBlueInk,
    fieldBg = ChopdaSurfaceVariant,
    fieldBorder = ChopdaBorder,
    gstFieldBg = BentoBlueTint,
    gstFieldBorder = BrandPrimaryBlueBorder,
    placeholder = TextSubtle,
    iconMuted = TextMuted,
    dividerLine = ChopdaBorder,
    otpOutlineBorder = BrandPrimaryBlueBorder,
    otpButtonBg = ChopdaSurface,
    progressInactive = ChopdaBorder,
    trustCardBg = BentoEmeraldTint,
    trustBadgeBg = BentoEmeraldCircle,
    trustIcon = BentoEmeraldInk,
    trustTitle = BentoEmeraldInk,
    trustSubtitle = TextMuted,
    checkboxBorder = TextSubtle
)

/**
 * Branded Authentication Workspace for Sign In, OTP Login, Password Reset,
 * and 2-Step Business Registration with GSTIN Auto-Fill & DPDP Consent.
 */
@Composable
fun LoginRegisterScreen(
    authRepository: AuthRepository,
    languageManager: LanguageManager? = null,
    container: ChopdaAppContainer = LocalChopdaContainer.current,
    onLoginSuccess: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    val strings = LocalAppStrings.current
    val isDark = ThemeManager.shouldUseDarkTheme(isSystemInDarkTheme())
    val palette = remember(isDark) { authPalette(isDark) }

    // Top Level Tabs: "login" or "register"
    var activeTab by rememberSaveable { mutableStateOf("login") }

    // --- Sign In Tab States ---
    var isOtpSignInMode by rememberSaveable { mutableStateOf(false) }
    var usernameOrMobile by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var loginEmailOtp by remember { mutableStateOf("") }
    var loginOtpSent by remember { mutableStateOf(false) }
    var loginOtpCountdown by remember { mutableIntStateOf(0) }

    // --- Forgot Password States ---
    var forgotMode by remember { mutableStateOf(false) }
    var forgotStep by remember { mutableStateOf("request") }
    var forgotEmail by remember { mutableStateOf("") }
    var forgotOtp by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var forgotCountdown by remember { mutableIntStateOf(0) }

    // --- Register Business Account States ---
    var regStep by remember { mutableStateOf("details") }
    var regBusinessName by remember { mutableStateOf("") }
    var regOwnerName by remember { mutableStateOf("") }
    var regPhone by remember { mutableStateOf("") }
    var regEmail by remember { mutableStateOf("") }
    var regPassword by remember { mutableStateOf("") }
    var regPasswordVisible by remember { mutableStateOf(false) }
    var regGstin by remember { mutableStateOf("") }
    var detectedState by remember { mutableStateOf<String?>(null) }
    var isFetchingGst by remember { mutableStateOf(false) }
    var gstVerifiedName by remember { mutableStateOf<String?>(null) }
    var regOtp by remember { mutableStateOf("") }
    var regCountdown by remember { mutableIntStateOf(0) }
    var dpdpConsentAccepted by remember { mutableStateOf(false) }

    // --- UI Status States ---
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    fun handleAutoFetchGstin(rawGstin: String? = null) {
        val cleanGst = (rawGstin ?: regGstin).trim().uppercase()
        if (cleanGst.length != 15) return
        errorMessage = null
        scope.launch {
            isFetchingGst = true
            try {
                val result = authRepository.lookupPublicGstin(cleanGst)
                if (result.isSuccess) {
                    val data = result.getOrNull()
                    if (data != null && data.success) {
                        val officialBiz = (data.tradeName ?: data.name ?: "").trim()
                        val officialOwner = (data.legalName ?: data.tradeName ?: data.name ?: "").trim()
                        if (officialBiz.isNotBlank()) {
                            regBusinessName = officialBiz
                            gstVerifiedName = officialBiz
                        }
                        if (officialOwner.isNotBlank()) {
                            regOwnerName = officialOwner
                        }
                        if (!data.state.isNullOrBlank()) {
                            detectedState = data.state
                        }
                        try {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        } catch (_: Exception) {}
                    }
                } else {
                    val code = cleanGst.take(2)
                    if (GST_STATE_CODES.containsKey(code)) {
                        detectedState = GST_STATE_CODES[code]
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } finally {
                isFetchingGst = false
            }
        }
    }

    LaunchedEffect(regGstin) {
        val cleanGst = regGstin.trim().uppercase()
        detectedState = if (cleanGst.length >= 2) GST_STATE_CODES[cleanGst.take(2)] else null
        if (cleanGst.length == 15 && gstVerifiedName == null && !isFetchingGst) {
            handleAutoFetchGstin(cleanGst)
        }
    }

    LaunchedEffect(loginOtpCountdown) {
        if (loginOtpCountdown > 0) {
            delay(1000L)
            loginOtpCountdown -= 1
        }
    }

    LaunchedEffect(regCountdown) {
        if (regCountdown > 0) {
            delay(1000L)
            regCountdown -= 1
        }
    }

    LaunchedEffect(forgotCountdown) {
        if (forgotCountdown > 0) {
            delay(1000L)
            forgotCountdown -= 1
        }
    }

    val entryAlpha = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        entryAlpha.animateTo(1f, tween(220, easing = FastOutSlowInEasing))
    }

    fun handlePasswordLogin() {
        if (usernameOrMobile.isBlank()) {
            errorMessage = "Please enter mobile number, email or username"
            return
        }
        if (password.isBlank()) {
            errorMessage = "Please enter your password"
            return
        }
        errorMessage = null
        successMessage = null
        scope.launch {
            isLoading = true
            try {
                val result = authRepository.loginWithPassword(usernameOrMobile.trim(), password)
                if (result.isSuccess) {
                    onLoginSuccess()
                } else {
                    errorMessage = result.exceptionOrNull()?.message ?: "Authentication failed. Please verify credentials."
                }
            } catch (e: CancellationException) {
                throw e
            } finally {
                isLoading = false
            }
        }
    }

    fun handleSendLoginOtp() {
        val rawIdentifier = usernameOrMobile.trim()
        val isEmail = rawIdentifier.contains("@")
        val digitsOnly = rawIdentifier.filter { it.isDigit() }
        if (!isEmail && digitsOnly.length < 10) {
            errorMessage = "Enter a valid 10-digit mobile number or registered email to receive OTP"
            return
        }
        errorMessage = null
        scope.launch {
            isLoading = true
            try {
                if (isEmail) {
                    val cleanEmail = rawIdentifier.lowercase()
                    val result = authRepository.sendEmailOtp(cleanEmail, purpose = "login")
                    if (result.isSuccess) {
                        loginOtpSent = true
                        loginOtpCountdown = 60
                        successMessage = "6-digit code sent to $cleanEmail"
                    } else {
                        errorMessage = result.exceptionOrNull()?.message ?: "Failed to send verification code"
                    }
                } else {
                    val cleanPhone = if (digitsOnly.length > 10) digitsOnly.takeLast(10) else digitsOnly
                    val result = authRepository.sendPhoneOtp(cleanPhone)
                    if (result.isSuccess) {
                        loginOtpSent = true
                        loginOtpCountdown = 60
                        val devHint = if (container.isDebug) {
                            result.getOrNull()?.devOtp?.takeIf { it.isNotBlank() }?.let { " (Test OTP: $it)" } ?: ""
                        } else ""
                        successMessage = "6-digit OTP sent to +91 $cleanPhone$devHint"
                    } else {
                        errorMessage = result.exceptionOrNull()?.message ?: "Failed to send OTP to +91 $cleanPhone"
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } finally {
                isLoading = false
            }
        }
    }

    fun handleVerifyLoginOtp() {
        val rawIdentifier = usernameOrMobile.trim()
        val isEmail = rawIdentifier.contains("@")
        val digitsOnly = rawIdentifier.filter { it.isDigit() }
        if (loginEmailOtp.trim().length != 6) {
            errorMessage = "Please enter the 6-digit verification code"
            return
        }
        errorMessage = null
        scope.launch {
            isLoading = true
            try {
                val result = if (isEmail) {
                    authRepository.verifyEmailOtp(rawIdentifier.lowercase(), loginEmailOtp.trim())
                } else {
                    val cleanPhone = if (digitsOnly.length > 10) digitsOnly.takeLast(10) else digitsOnly
                    authRepository.verifyOtp(cleanPhone, loginEmailOtp.trim())
                }
                if (result.isSuccess) {
                    onLoginSuccess()
                } else {
                    errorMessage = result.exceptionOrNull()?.message ?: "Invalid or expired verification code"
                }
            } catch (e: CancellationException) {
                throw e
            } finally {
                isLoading = false
            }
        }
    }

    fun handleRegisterStep1() {
        if (regBusinessName.isBlank()) {
            errorMessage = "Please enter your shop or business name"
            return
        }
        if (regOwnerName.isBlank()) {
            errorMessage = "Please enter owner full name"
            return
        }
        val cleanPhone = regPhone.filter { it.isDigit() }
        if (cleanPhone.length < 10) {
            errorMessage = "Please enter a valid 10-digit mobile number"
            return
        }
        val cleanEmail = regEmail.trim().lowercase()
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            errorMessage = "Please enter a valid email address"
            return
        }
        if (regPassword.length < 6) {
            errorMessage = "Password must be at least 6 characters"
            return
        }
        if (!dpdpConsentAccepted) {
            errorMessage = "Please accept the Terms of Service & Privacy Policy to continue"
            return
        }

        errorMessage = null
        scope.launch {
            isLoading = true
            try {
                val result = authRepository.sendEmailOtp(cleanEmail, purpose = "register", phone = cleanPhone)
                if (result.isSuccess) {
                    regStep = "verify"
                    regCountdown = 60
                    successMessage = "Verification code sent to $cleanEmail"
                } else {
                    errorMessage = result.exceptionOrNull()?.message ?: "Failed to send verification code"
                }
            } catch (e: CancellationException) {
                throw e
            } finally {
                isLoading = false
            }
        }
    }

    fun handleRegisterStep2() {
        if (regOtp.trim().length != 6) {
            errorMessage = "Please enter the 6-digit verification code"
            return
        }
        errorMessage = null
        scope.launch {
            isLoading = true
            try {
                val result = authRepository.registerWithEmailOtp(
                    name = regOwnerName.trim(),
                    businessName = regBusinessName.trim(),
                    email = regEmail.trim().lowercase(),
                    phone = regPhone.trim(),
                    otp = regOtp.trim(),
                    pass = regPassword.trim(),
                    gstin = regGstin.trim().ifBlank { null },
                    state = detectedState
                )
                if (result.isSuccess) {
                    onLoginSuccess()
                } else {
                    errorMessage = result.exceptionOrNull()?.message ?: "Registration failed. Please check verification code."
                }
            } catch (e: CancellationException) {
                throw e
            } finally {
                isLoading = false
            }
        }
    }

    fun handleSendForgotOtp() {
        val cleanEmail = forgotEmail.trim().lowercase()
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            errorMessage = "Please enter your registered email address"
            return
        }
        errorMessage = null
        scope.launch {
            isLoading = true
            try {
                val result = authRepository.sendEmailOtp(cleanEmail, purpose = "reset")
                if (result.isSuccess) {
                    forgotStep = "verify"
                    forgotCountdown = 60
                    successMessage = "Reset code sent to $cleanEmail"
                } else {
                    errorMessage = result.exceptionOrNull()?.message ?: "No account found with this email"
                }
            } catch (e: CancellationException) {
                throw e
            } finally {
                isLoading = false
            }
        }
    }

    fun handleResetPasswordSubmit() {
        if (forgotOtp.trim().length != 6) {
            errorMessage = "Please enter the 6-digit reset code"
            return
        }
        if (newPassword.length < 6) {
            errorMessage = "New password must be at least 6 characters"
            return
        }
        if (newPassword != confirmPassword) {
            errorMessage = "Passwords do not match"
            return
        }
        errorMessage = null
        scope.launch {
            isLoading = true
            try {
                val result = authRepository.resetPassword(forgotEmail.trim().lowercase(), forgotOtp.trim(), newPassword)
                if (result.isSuccess) {
                    forgotMode = false
                    forgotStep = "request"
                    usernameOrMobile = forgotEmail
                    password = ""
                    successMessage = "Password reset successfully. Sign in with your new password."
                } else {
                    errorMessage = result.exceptionOrNull()?.message ?: "Password reset failed"
                }
            } catch (e: CancellationException) {
                throw e
            } finally {
                isLoading = false
            }
        }
    }

    val screenScrollState = rememberScrollState()
    val density = LocalDensity.current
    val isImeVisible = WindowInsets.ime.getBottom(density) > 0
    val currentLang = languageManager?.currentLanguage?.collectAsStateWithLifecycle()?.value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.pageBg)
            .graphicsLayer { alpha = entryAlpha.value },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Pinned Deep Navy Full-Bleed Branded Header (#14234C + radial glow + ledger gridlines)
        // Keeping header pinned prevents scrolled banners/fields from colliding with white status bar icons (API 36 edge-to-edge).
        AuthBrandedHeader(
            palette = palette,
            isDark = isDark,
            activeTab = activeTab,
            forgotMode = forgotMode,
            isImeVisible = isImeVisible,
            currentLanguage = currentLang,
            onToggleTheme = { ThemeManager.toggleLightDark(isDark) },
            onCycleLanguage = if (languageManager != null) {
                {
                    try {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    } catch (_: Exception) {}
                    languageManager.cycleNextLanguage()
                }
            } else null
        )

        // 2. Scrollable Authentication Surface below pinned header
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(screenScrollState),
            contentAlignment = Alignment.TopCenter
        ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = if (activeTab == "register" && !forgotMode) 14.dp else 18.dp,
                    bottom = 22.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = palette.cardBg,
                border = BorderStroke(1.dp, palette.cardBorder),
                shadowElevation = if (isDark) 0.dp else 2.dp
            ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 18.dp)
            ) {
            if (!forgotMode) {
                AuthSegmentedTabs(
                    palette = palette,
                    selectedTab = activeTab,
                    onSelect = { tab ->
                        activeTab = tab
                        errorMessage = null
                        successMessage = null
                    }
                )
                Spacer(modifier = Modifier.height(if (activeTab == "register") 12.dp else 20.dp))
            }

            // Validation / Server Feedback Banners
            AnimatedVisibility(visible = errorMessage != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(RubyUdharBg)
                        .border(1.dp, RubyUdharBorder, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = errorMessage.orEmpty(),
                        color = RubyUdharInk,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            AnimatedVisibility(visible = successMessage != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(EmeraldJamaBg)
                        .border(1.dp, EmeraldJamaBorder, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = EmeraldJamaInk,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = successMessage.orEmpty(),
                        color = EmeraldJamaInk,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // ── CASE A: FORGOT PASSWORD FLOW ──
            if (forgotMode) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            forgotMode = false
                            forgotStep = "request"
                            errorMessage = null
                        }
                        .padding(vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        tint = palette.primaryLink,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Back to Sign in",
                        color = palette.primaryLink,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (forgotStep == "request") {
                    Text(
                        text = "Reset password",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 22.sp,
                        color = palette.inkNavy
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Enter your registered email address to receive a 6-digit reset code.",
                        fontSize = 13.sp,
                        color = palette.placeholder,
                        modifier = Modifier.padding(bottom = 14.dp)
                    )

                    AuthLabeledField(
                        palette = palette,
                        value = forgotEmail,
                        onValueChange = { forgotEmail = it },
                        label = "Registered email address *",
                        placeholder = "name@example.com",
                        leadingIcon = Icons.Default.Person,
                        fieldHeight = 52.dp,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { handleSendForgotOtp() })
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    AuthPrimaryButton(
                        text = "Send reset code",
                        palette = palette,
                        isLoading = isLoading,
                        height = 52.dp,
                        onClick = { handleSendForgotOtp() }
                    )
                } else {
                    Text(
                        text = "Create new password",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 22.sp,
                        color = palette.inkNavy
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Enter the 6-digit code sent to $forgotEmail",
                        fontSize = 13.sp,
                        color = palette.placeholder,
                        modifier = Modifier.padding(bottom = 14.dp)
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        AuthLabeledField(
                            palette = palette,
                            value = forgotOtp,
                            onValueChange = { forgotOtp = it.filter(Char::isDigit).take(6) },
                            label = "6-digit reset code *",
                            placeholder = "123456",
                            leadingIcon = Icons.Default.PhoneAndroid,
                            fieldHeight = 52.dp,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Next
                            ),
                            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) })
                        )

                        AuthLabeledField(
                            palette = palette,
                            value = newPassword,
                            onValueChange = { newPassword = it },
                            label = "New password *",
                            placeholder = "At least 6 characters",
                            leadingIcon = Icons.Default.Lock,
                            isPassword = true,
                            passwordVisible = false,
                            fieldHeight = 52.dp,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Next
                            ),
                            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) })
                        )

                        AuthLabeledField(
                            palette = palette,
                            value = confirmPassword,
                            onValueChange = { confirmPassword = it },
                            label = "Confirm new password *",
                            placeholder = "Re-enter new password",
                            leadingIcon = Icons.Default.Lock,
                            isPassword = true,
                            passwordVisible = false,
                            fieldHeight = 52.dp,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(onDone = { handleResetPasswordSubmit() })
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    AuthPrimaryButton(
                        text = "Reset password & sign in",
                        palette = palette,
                        isLoading = isLoading,
                        height = 52.dp,
                        onClick = { handleResetPasswordSubmit() }
                    )
                }
            }

            // ── CASE B: SIGN IN TAB ──
            else if (activeTab == "login") {
                Text(
                    text = if (isOtpSignInMode) "Sign in with OTP" else "Sign in with password",
                    fontSize = 23.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.inkNavy,
                    lineHeight = 29.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    AuthLabeledField(
                        palette = palette,
                        value = usernameOrMobile,
                        onValueChange = { next ->
                            if (next != usernameOrMobile && loginOtpSent) {
                                loginOtpSent = false
                                loginEmailOtp = ""
                            }
                            usernameOrMobile = next
                        },
                        label = if (isOtpSignInMode) "10-digit mobile or email *" else "Mobile, email or username *",
                        placeholder = if (isOtpSignInMode) "Enter 10-digit mobile or email" else "Enter your mobile, email or username",
                        leadingIcon = if (isOtpSignInMode) Icons.Default.PhoneAndroid else Icons.Default.Person,
                        fieldHeight = 52.dp,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = if (isOtpSignInMode) ImeAction.Done else ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Down) },
                            onDone = { if (isOtpSignInMode) handleSendLoginOtp() }
                        )
                    )

                    if (!isOtpSignInMode) {
                        AuthLabeledField(
                            palette = palette,
                            value = password,
                            onValueChange = { password = it },
                            label = "Password *",
                            placeholder = "Enter your password",
                            leadingIcon = Icons.Default.Lock,
                            isPassword = true,
                            passwordVisible = passwordVisible,
                            onTogglePasswordVisibility = { passwordVisible = !passwordVisible },
                            fieldHeight = 52.dp,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(onDone = { handlePasswordLogin() })
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            AuthLabeledField(
                                palette = palette,
                                value = loginEmailOtp,
                                onValueChange = { loginEmailOtp = it.filter(Char::isDigit).take(6) },
                                label = "6-digit verification code *",
                                placeholder = "123456",
                                leadingIcon = Icons.Default.Lock,
                                fieldHeight = 52.dp,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(onDone = { handleVerifyLoginOtp() }),
                                modifier = Modifier.weight(1f)
                            )

                            val canSendOtp = loginOtpCountdown <= 0 && !isLoading
                            Surface(
                                shape = RoundedCornerShape(11.dp),
                                color = if (canSendOtp) palette.tabTrackBg else palette.fieldBg,
                                border = BorderStroke(1.dp, if (canSendOtp) palette.otpOutlineBorder else palette.fieldBorder),
                                modifier = Modifier
                                    .height(52.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .clickable(enabled = canSendOtp) { handleSendLoginOtp() }
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp)
                                ) {
                                    Text(
                                        text = if (loginOtpCountdown > 0) "${loginOtpCountdown}s" else if (loginOtpSent) "Resend" else "Get Code",
                                        color = if (canSendOtp) palette.primaryLink else palette.placeholder,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }

                if (!isOtpSignInMode) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Forgot password?",
                            color = palette.primaryLink,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable {
                                    forgotMode = true
                                    forgotStep = "request"
                                    errorMessage = null
                                }
                                .padding(horizontal = 4.dp, vertical = 6.dp)
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.height(16.dp))
                }

                AuthPrimaryButton(
                    text = if (isOtpSignInMode) "Verify OTP & Sign in" else "Sign in",
                    palette = palette,
                    isLoading = isLoading,
                    height = 52.dp,
                    onClick = { if (isOtpSignInMode) handleVerifyLoginOtp() else handlePasswordLogin() }
                )

                Spacer(modifier = Modifier.height(22.dp))

                // Alternative Sign-in Divider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HorizontalDivider(modifier = Modifier.weight(1f), thickness = 1.dp, color = palette.dividerLine)
                    Text(
                        text = "or",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = palette.placeholder
                    )
                    HorizontalDivider(modifier = Modifier.weight(1f), thickness = 1.dp, color = palette.dividerLine)
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Secondary Outlined Pill Button: Sign in with OTP / Password
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = palette.otpButtonBg,
                    border = BorderStroke(1.dp, palette.otpOutlineBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .clickable {
                            isOtpSignInMode = !isOtpSignInMode
                            errorMessage = null
                            successMessage = null
                        }
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isOtpSignInMode) Icons.Default.Lock else Icons.Default.PhoneAndroid,
                            contentDescription = null,
                            tint = palette.primaryLink,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isOtpSignInMode) "Sign in with password" else "Sign in with OTP",
                            color = palette.primaryLink,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                val biometricAvailable = remember(container.biometricAuthenticator) {
                    container.biometricAuthenticator.isAvailable()
                }
                if (biometricAvailable && authRepository.isUserLoggedIn()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = palette.trustCardBg,
                        border = BorderStroke(1.dp, EmeraldJamaBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable {
                                container.biometricAuthenticator.authenticate(
                                    title = "DigitalChopda Biometric Unlock",
                                    subtitle = "Verify biometrics to sign in"
                                ) { success ->
                                    if (success) {
                                        if (authRepository.isUserLoggedIn()) {
                                            container.isSessionAuthenticated = true
                                            onLoginSuccess()
                                        } else {
                                            container.feedbackDriver.showToast("Please sign in with credentials once to link biometrics")
                                        }
                                    } else {
                                        errorMessage = "Biometric check failed or cancelled"
                                    }
                                }
                            }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Fingerprint,
                                contentDescription = null,
                                tint = EmeraldJamaInk,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Biometric Quick Sign In",
                                color = EmeraldJamaInk,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Soft-Mint Encryption & Offline Trust Card
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(13.dp))
                        .background(palette.trustCardBg)
                        .padding(horizontal = 14.dp, vertical = 13.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(palette.trustBadgeBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = null,
                            tint = palette.trustIcon,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = "256-bit encryption",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.trustTitle
                        )
                        Text(
                            text = "Offline-first GST ledger",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Normal,
                            color = palette.trustSubtitle
                        )
                    }
                }
            }

            // ── CASE C: CREATE ACCOUNT TAB ──
            else {
                // Step Title + Pill + Dual Progress Indicator
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (regStep == "details") "Business & owner details" else "Verify your email",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.inkNavy
                        )

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(7.dp))
                                .background(palette.tabTrackBg)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (regStep == "details") "STEP 1 OF 2" else "STEP 2 OF 2",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp,
                                color = palette.primaryLink
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(3.dp)
                                .clip(RoundedCornerShape(1.5.dp))
                                .background(palette.primaryBlue)
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(3.dp)
                                .clip(RoundedCornerShape(1.5.dp))
                                .background(if (regStep == "verify") palette.primaryBlue else palette.progressInactive)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (regStep == "details") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        // 1. Highlighted GSTIN Auto-Fill Field
                        AuthLabeledField(
                            palette = palette,
                            value = regGstin,
                            onValueChange = {
                                val clean = it.uppercase().filter { c -> c.isLetterOrDigit() }.take(15)
                                regGstin = clean
                                if (clean.length < 15) {
                                    gstVerifiedName = null
                                }
                            },
                            label = "GSTIN",
                            trailingLabelContent = {
                                when {
                                    isFetchingGst -> {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(11.dp),
                                                strokeWidth = 1.5.dp,
                                                color = palette.primaryLink
                                            )
                                            Spacer(modifier = Modifier.width(5.dp))
                                            Text(
                                                text = "Fetching details...",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = palette.primaryLink
                                            )
                                        }
                                    }
                                    regGstin.trim().length == 15 && gstVerifiedName == null -> {
                                        Text(
                                            text = "Auto-fill details",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = palette.primaryLink,
                                            modifier = Modifier.clickable { handleAutoFetchGstin() }
                                        )
                                    }
                                    else -> {
                                        Text(
                                            text = "Optional · Auto-fills business details",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = palette.primaryLink,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            },
                            placeholder = "e.g. 24AAACR1234A1Z5",
                            fieldHeight = 46.dp,
                            containerBg = palette.gstFieldBg,
                            borderColorOverride = palette.gstFieldBorder,
                            trailingIcon = if (gstVerifiedName != null) {
                                {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Verified GSTIN",
                                        tint = EmeraldJamaInk,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            } else null,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Characters,
                                imeAction = ImeAction.Next
                            ),
                            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) })
                        )

                        if (gstVerifiedName != null || detectedState != null) {
                            val statusLabel = if (gstVerifiedName != null) {
                                "Verified: $gstVerifiedName" + if (detectedState != null) " ($detectedState)" else ""
                            } else {
                                "State detected: $detectedState"
                            }
                            ChopdaStatusChip(
                                text = statusLabel,
                                tone = ChopdaTone.SUCCESS,
                                leadingDot = true,
                                compact = true
                            )
                        }

                        // 2. Shop / business name *
                        AuthLabeledField(
                            palette = palette,
                            value = regBusinessName,
                            onValueChange = { regBusinessName = it },
                            label = "Shop / business name *",
                            placeholder = "Enter your shop or business name",
                            fieldHeight = 46.dp,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = ImeAction.Next
                            ),
                            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) })
                        )

                        // 3. Owner full name *
                        AuthLabeledField(
                            palette = palette,
                            value = regOwnerName,
                            onValueChange = { regOwnerName = it },
                            label = "Owner full name *",
                            placeholder = "Enter the owner's full name",
                            fieldHeight = 46.dp,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = ImeAction.Next
                            ),
                            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) })
                        )

                        // 4. Mobile number * with +91 | divider
                        AuthLabeledField(
                            palette = palette,
                            value = regPhone,
                            onValueChange = { if (it.length <= 10) regPhone = it.filter(Char::isDigit) },
                            label = "Mobile number *",
                            placeholder = "Enter a 10-digit mobile number",
                            fieldHeight = 46.dp,
                            prefixContent = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                                ) {
                                    Text(
                                        text = "+91",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = palette.inkNavy
                                    )
                                    Box(
                                        modifier = Modifier
                                            .width(1.dp)
                                            .height(17.dp)
                                            .background(palette.fieldBorder)
                                    )
                                }
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Phone,
                                imeAction = ImeAction.Next
                            ),
                            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) })
                        )

                        // 5. Email address *
                        AuthLabeledField(
                            palette = palette,
                            value = regEmail,
                            onValueChange = { regEmail = it },
                            label = "Email address *",
                            placeholder = "name@example.com",
                            fieldHeight = 46.dp,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Next
                            ),
                            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) })
                        )

                        // 6. Password *
                        AuthLabeledField(
                            palette = palette,
                            value = regPassword,
                            onValueChange = { regPassword = it },
                            label = "Password *",
                            placeholder = "At least 6 characters",
                            fieldHeight = 46.dp,
                            isPassword = true,
                            passwordVisible = regPasswordVisible,
                            onTogglePasswordVisibility = { regPasswordVisible = !regPasswordVisible },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(onDone = { handleRegisterStep1() })
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Terms and privacy consent
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { dpdpConsentAccepted = !dpdpConsentAccepted }
                    ) {
                        Box(
                            modifier = Modifier
                                .width(36.dp)
                                .height(44.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(19.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (dpdpConsentAccepted) palette.primaryBlue else palette.pageBg)
                                    .border(
                                        width = 1.dp,
                                        color = if (dpdpConsentAccepted) palette.primaryBlue else palette.checkboxBorder,
                                        shape = RoundedCornerShape(4.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (dpdpConsentAccepted) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Accepted",
                                        tint = Color.White,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = if (currentLang == AppLanguage.ENGLISH || currentLang == null) {
                                    "I agree to the terms and privacy policy."
                                } else {
                                    strings.dpdpConsentLabel
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = palette.inkNavy,
                                lineHeight = 16.sp
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                Text(
                                    text = "Terms of Service",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.primaryLink,
                                    modifier = Modifier.clickable {
                                        container.shareLauncher.openUrl("https://digitalchopda.in/terms")
                                    }
                                )
                                Text(
                                    text = "Privacy Policy",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.primaryLink,
                                    modifier = Modifier.clickable {
                                        container.shareLauncher.openUrl("https://digitalchopda.in/privacy")
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    AuthPrimaryButton(
                        text = "Send verification code",
                        palette = palette,
                        isLoading = isLoading,
                        height = 50.dp,
                        onClick = { handleRegisterStep1() }
                    )
                } else {
                    // Step 2: Email OTP Verification
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { regStep = "details"; errorMessage = null }
                            .padding(vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            tint = palette.primaryLink,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Edit business details",
                            color = palette.primaryLink,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "We sent a 6-digit verification code to\n$regEmail",
                        fontSize = 13.sp,
                        color = palette.placeholder,
                        lineHeight = 19.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    AuthLabeledField(
                        palette = palette,
                        value = regOtp,
                        onValueChange = { regOtp = it.filter(Char::isDigit).take(6) },
                        label = "6-digit verification code *",
                        placeholder = "123456",
                        leadingIcon = Icons.Default.Lock,
                        fieldHeight = 52.dp,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { handleRegisterStep2() })
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Didn't receive the code?",
                            fontSize = 12.5.sp,
                            color = palette.placeholder
                        )
                        if (regCountdown > 0) {
                            Text(
                                text = "Resend in ${regCountdown}s",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = palette.placeholder
                            )
                        } else {
                            Text(
                                text = "Resend code",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.primaryLink,
                                modifier = Modifier.clickable {
                                    scope.launch {
                                        isLoading = true
                                        try {
                                            val res = authRepository.sendEmailOtp(
                                                regEmail.trim().lowercase(),
                                                "register",
                                                regPhone
                                            )
                                            if (res.isSuccess) {
                                                regCountdown = 60
                                                successMessage = "New verification code sent to $regEmail"
                                            } else {
                                                errorMessage = res.exceptionOrNull()?.message ?: "Failed to resend code"
                                            }
                                        } catch (e: CancellationException) {
                                            throw e
                                        } finally {
                                            isLoading = false
                                        }
                                    }
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    AuthPrimaryButton(
                        text = "Verify OTP & launch Chopda",
                        palette = palette,
                        isLoading = isLoading,
                        height = 50.dp,
                        onClick = { handleRegisterStep2() }
                    )
                }
            }
            }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "digitalchopda.in • GST Billing & Offline-First Khata",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = TextSubtle,
                textAlign = TextAlign.Center
            )
        }
        }
    }
}

@Composable
private fun AuthBrandedHeader(
    palette: AuthPalette,
    isDark: Boolean,
    activeTab: String,
    forgotMode: Boolean,
    isImeVisible: Boolean,
    currentLanguage: AppLanguage?,
    onToggleTheme: () -> Unit,
    onCycleLanguage: (() -> Unit)?
) {
    val isCompactHeader = activeTab == "register" && !forgotMode
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(
                    colors = listOf(palette.headerBg, palette.headerEndBg)
                )
            )
            .animateContentSize(animationSpec = tween(220))
    ) {
        // Decorative Radial Glow + Subtle Right-Side Ledger Ruled Grid
        Canvas(modifier = Modifier.matchParentSize()) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(palette.headerGlow, Color.Transparent),
                    center = Offset(size.width, size.height),
                    radius = size.width * 0.72f
                )
            )
            val gridStartX = size.width * 0.59f
            val colStep = size.width * 0.0534f
            var x = gridStartX
            val gridLineColor = Color.White.copy(alpha = 0.06f)
            while (x < size.width) {
                drawLine(
                    color = gridLineColor,
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1.dp.toPx()
                )
                x += colStep
            }
            val rowStartY = size.height * 0.31f
            val rowStep = size.height * 0.078f
            var y = rowStartY
            while (y < size.height) {
                drawLine(
                    color = gridLineColor,
                    start = Offset(gridStartX, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx()
                )
                y += rowStep
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 24.dp)
        ) {
            // Top Bar: Brand Mark + Digital Chopda + Dark/Language Pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box {
                        DigitalChopdaLogoMark(
                            size = 37.dp,
                            animated = false,
                            showGlow = false
                        )
                        // Emerald online workspace dot matching header brand mark
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(9.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(Color(0xFF10B981))
                                .border(1.5.dp, Color.White, RoundedCornerShape(5.dp))
                        )
                    }
                    Text(
                        text = "Digital Chopda",
                        color = Color.White,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HeaderPreferencePill(
                        palette = palette,
                        text = if (isDark) "Light" else "Dark",
                        onClick = onToggleTheme,
                        leadingContent = {
                            Canvas(modifier = Modifier.size(14.dp)) {
                                val r = size.minDimension / 2f
                                val c = Offset(size.width / 2f, size.height / 2f)
                                if (isDark) {
                                    drawCircle(color = palette.headerPillIcon, radius = r * 0.45f, center = c)
                                    for (deg in 0 until 360 step 45) {
                                        val rad = deg.toDouble() * PI / 180.0
                                        val dx = cos(rad).toFloat()
                                        val dy = sin(rad).toFloat()
                                        drawLine(
                                            color = palette.headerPillIcon,
                                            start = Offset(c.x + dx * r * 0.68f, c.y + dy * r * 0.68f),
                                            end = Offset(c.x + dx * r * 0.96f, c.y + dy * r * 0.96f),
                                            strokeWidth = 1.2.dp.toPx(),
                                            cap = StrokeCap.Round
                                        )
                                    }
                                } else {
                                    // Crisp crescent moon stroke
                                    drawArc(
                                        color = palette.headerPillIcon,
                                        startAngle = 35f,
                                        sweepAngle = 255f,
                                        useCenter = false,
                                        topLeft = Offset(c.x - r * 0.72f, c.y - r * 0.72f),
                                        size = Size(r * 1.44f, r * 1.44f),
                                        style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)
                                    )
                                }
                            }
                        }
                    )

                    if (onCycleLanguage != null) {
                        HeaderPreferencePill(
                            palette = palette,
                            text = when (currentLanguage) {
                                AppLanguage.GUJARATI -> "ગુજરાતી"
                                AppLanguage.HINDI -> "हिंदी"
                                AppLanguage.MARATHI -> "मराठी"
                                AppLanguage.ENGLISH, null -> "English"
                            },
                            onClick = onCycleLanguage,
                            leadingContent = {
                                Icon(
                                    imageVector = Icons.Default.Language,
                                    contentDescription = "Switch language",
                                    tint = palette.headerPillIcon,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        )
                    }
                }
            }

            if (!isImeVisible) {
                if (isCompactHeader) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp, bottom = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Create business account",
                            color = Color.White,
                            fontSize = 29.sp,
                            lineHeight = 36.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.7).sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Set up your GST billing and khata workspace.",
                            color = palette.headerSubtext,
                            fontSize = 14.sp,
                            lineHeight = 20.sp
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 18.dp, bottom = 22.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(palette.eyebrowDot, RoundedCornerShape(1.dp))
                                )
                                Text(
                                    text = if (forgotMode) "ACCOUNT RECOVERY" else "BUSINESS WORKSPACE",
                                    color = palette.eyebrowText,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 1.4.sp
                                )
                            }

                            Text(
                                text = if (forgotMode) "Reset password" else "Welcome back",
                                color = Color.White,
                                fontSize = 38.sp,
                                lineHeight = 44.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-1.1).sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Text(
                                text = if (forgotMode) {
                                    "Recover access securely via your registered email address."
                                } else {
                                    "Access your GST invoices, party khata and inventory in one place."
                                },
                                color = palette.headerSubtext,
                                fontSize = 14.sp,
                                lineHeight = 20.sp
                            )
                        }

                        // Decorative Miniature Ledger Rules + Checkmark Graphic
                        Canvas(
                            modifier = Modifier
                                .padding(bottom = 4.dp)
                                .size(width = 76.dp, height = 37.dp)
                        ) {
                            val strokeOuter = Color(0x7381A0FF)
                            val strokeLine = Color(0x94C2D3FF)
                            drawRoundRect(
                                color = strokeOuter,
                                topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                                size = Size(size.width - 2.dp.toPx(), size.height - 2.dp.toPx()),
                                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                                style = Stroke(width = 1.dp.toPx())
                            )
                            // Ruled ledger lines on left 55%
                            val lineStartX = size.width * 0.12f
                            val lineEndX = size.width * 0.50f
                            listOf(0.28f, 0.50f, 0.72f).forEach { yFrac ->
                                drawLine(
                                    color = strokeLine,
                                    start = Offset(lineStartX, size.height * yFrac),
                                    end = Offset(lineEndX, size.height * yFrac),
                                    strokeWidth = 1.1.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            }
                            // Vertical divider before check cell
                            drawLine(
                                color = strokeOuter,
                                start = Offset(size.width * 0.65f, 2.dp.toPx()),
                                end = Offset(size.width * 0.65f, size.height - 2.dp.toPx()),
                                strokeWidth = 1.dp.toPx()
                            )
                            // Mint checkmark on right cell
                            val checkPath = Path().apply {
                                moveTo(size.width * 0.76f, size.height * 0.50f)
                                lineTo(size.width * 0.82f, size.height * 0.59f)
                                lineTo(size.width * 0.90f, size.height * 0.40f)
                            }
                            drawPath(
                                path = checkPath,
                                color = palette.eyebrowDot,
                                style = Stroke(
                                    width = 1.6.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )
                        }
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(1.dp)
                .background(palette.headerBorder)
        )
    }
}

@Composable
private fun HeaderPreferencePill(
    palette: AuthPalette,
    text: String,
    onClick: () -> Unit,
    leadingContent: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .height(38.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(palette.headerPillBg)
            .border(1.dp, palette.headerPillBorder, RoundedCornerShape(11.dp))
            .clickable { onClick() }
            .padding(horizontal = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        leadingContent()
        Text(
            text = text,
            color = palette.headerPillText,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Composable
private fun AuthSegmentedTabs(
    palette: AuthPalette,
    selectedTab: String,
    onSelect: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(palette.tabTrackBg)
            .border(1.dp, palette.cardBorder, RoundedCornerShape(999.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        listOf("login" to "Sign in", "register" to "Create account").forEach { (key, title) ->
            val selected = selectedTab == key
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (selected) palette.primaryBlue else Color.Transparent)
                    .clickable { onSelect(key) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = title,
                    color = if (selected) Color.White else palette.tabInactiveText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun AuthLabeledField(
    palette: AuthPalette,
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    modifier: Modifier = Modifier,
    fieldHeight: Dp = 52.dp,
    leadingIcon: ImageVector? = null,
    prefixContent: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    trailingLabelContent: (@Composable () -> Unit)? = null,
    containerBg: Color = palette.fieldBg,
    borderColorOverride: Color? = null,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onTogglePasswordVisibility: (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    var isFocused by remember { mutableStateOf(false) }
    val activeBorderColor = when {
        isFocused -> palette.primaryBlue
        borderColorOverride != null -> borderColorOverride
        else -> palette.fieldBorder
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.inkNavy,
                modifier = Modifier.clearAndSetSemantics {}
            )
            if (trailingLabelContent != null) {
                Spacer(modifier = Modifier.width(8.dp))
                trailingLabelContent()
            }
        }

        val startPadding = 12.dp
        val endPadding = if (isPassword && onTogglePasswordVisibility != null) 0.dp else 12.dp

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(fieldHeight)
                .clip(RoundedCornerShape(11.dp))
                .background(containerBg)
                .border(
                    width = if (isFocused) 1.5.dp else 1.dp,
                    color = activeBorderColor,
                    shape = RoundedCornerShape(11.dp)
                )
                .padding(start = startPadding, end = endPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = palette.primaryLink,
                    modifier = Modifier.size(18.dp)
                )
            }
            if (prefixContent != null) {
                prefixContent()
            }

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        fontSize = 13.sp,
                        color = palette.placeholder,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        color = palette.inkNavy,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Normal
                    ),
                    cursorBrush = SolidColor(palette.primaryBlue),
                    visualTransformation = if (isPassword && !passwordVisible) {
                        PasswordVisualTransformation()
                    } else {
                        VisualTransformation.None
                    },
                    keyboardOptions = keyboardOptions,
                    keyboardActions = keyboardActions,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = label }
                        .onFocusChanged { isFocused = it.isFocused }
                )
            }

            if (isPassword && onTogglePasswordVisibility != null) {
                IconButton(
                    onClick = onTogglePasswordVisibility,
                    modifier = Modifier.size(width = 48.dp, height = fieldHeight)
                ) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = "Toggle password visibility",
                        tint = palette.iconMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            } else if (trailingIcon != null) {
                trailingIcon()
            }
        }
    }
}

@Composable
private fun AuthPrimaryButton(
    text: String,
    palette: AuthPalette,
    isLoading: Boolean,
    height: Dp = 52.dp,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = palette.primaryBlue,
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(999.dp))
            .clickable(enabled = !isLoading) { onClick() }
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = Color.White
                )
            } else {
                Text(
                    text = text,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}
