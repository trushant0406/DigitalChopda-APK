package com.digitalchopda.shared.presentation.auth

import androidx.compose.foundation.layout.offset

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import com.digitalchopda.shared.core.designsystem.ChopdaThemeTogglePill
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import com.digitalchopda.shared.core.localization.LocalAppStrings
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import com.digitalchopda.shared.ChopdaAppContainer
import com.digitalchopda.shared.LocalChopdaContainer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.collectAsState
import com.digitalchopda.shared.core.designsystem.BorderStrokeDark
import com.digitalchopda.shared.core.designsystem.BrandAccentSoft
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueBorder
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk
import com.digitalchopda.shared.core.designsystem.ChopdaCard
import com.digitalchopda.shared.core.designsystem.ChopdaOutlinedTextField
import com.digitalchopda.shared.core.designsystem.ChopdaPrimaryButton
import com.digitalchopda.shared.core.designsystem.ChopdaSecondaryTonalButton
import com.digitalchopda.shared.core.designsystem.ChopdaSegmentedControl
import com.digitalchopda.shared.core.designsystem.ChopdaStatusChip
import com.digitalchopda.shared.core.designsystem.ChopdaTabOption
import com.digitalchopda.shared.core.designsystem.ChopdaTone
import com.digitalchopda.shared.core.designsystem.DeepObsidianCanvas
import com.digitalchopda.shared.core.designsystem.DigitalChopdaLogoMark
import com.digitalchopda.shared.core.designsystem.ElevatedSlate
import com.digitalchopda.shared.core.designsystem.EmeraldJama
import com.digitalchopda.shared.core.designsystem.EmeraldJamaBg
import com.digitalchopda.shared.core.designsystem.EmeraldJamaBorder
import com.digitalchopda.shared.core.designsystem.EmeraldJamaInk
import com.digitalchopda.shared.core.designsystem.GridMeshBackground
import com.digitalchopda.shared.core.designsystem.MidnightCardSurface
import com.digitalchopda.shared.core.designsystem.RubyUdharBg
import com.digitalchopda.shared.core.designsystem.RubyUdharBorder
import com.digitalchopda.shared.core.designsystem.RubyUdharInk
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextPrimary
import com.digitalchopda.shared.core.designsystem.TextSubtle
import com.digitalchopda.shared.core.designsystem.ThemeManager
import com.digitalchopda.shared.core.localization.AppLanguage
import com.digitalchopda.shared.core.localization.LanguageManager
import com.digitalchopda.shared.core.network.GstUtils
import com.digitalchopda.shared.data.repository.AuthRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val GST_STATE_CODES = GstUtils.GST_STATE_CODES

/**
 * Enterprise Authentication Workspace matching Dashboard White & Blue SaaS + True Dark OLED design.
 *
 * Preserves full feature parity:
 * - Sign In (Password or Mobile/Email OTP)
 * - Hardware Biometric Quick Sign In
 * - 2-Step Registration with automatic 15-char GSTIN lookup & Indian state detection
 * - Forgot Password 2-step reset flow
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

    // Top Level Tabs: "login" or "register"
    var activeTab by remember { mutableStateOf("login") }

    // --- Sign In Tab States ---
    var isOtpSignInMode by remember { mutableStateOf(false) }
    var usernameOrMobile by remember { mutableStateOf("") }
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

    // --- Register Free States ---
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
        isFetchingGst = true
        errorMessage = null
        scope.launch {
            val result = authRepository.lookupPublicGstin(cleanGst)
            isFetchingGst = false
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
                    container.feedbackDriver.showToast("GSTIN details auto-filled: $officialBiz")
                }
            } else {
                val code = cleanGst.take(2)
                if (GST_STATE_CODES.containsKey(code)) {
                    detectedState = GST_STATE_CODES[code]
                }
            }
        }
    }

    LaunchedEffect(regGstin) {
        val cleanGst = regGstin.trim().uppercase()
        if (cleanGst.length >= 2) {
            detectedState = GST_STATE_CODES[cleanGst.take(2)]
        } else {
            detectedState = null
        }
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
        isLoading = true
        errorMessage = null
        successMessage = null
        scope.launch {
            val result = authRepository.loginWithPassword(usernameOrMobile.trim(), password)
            isLoading = false
            if (result.isSuccess) {
                onLoginSuccess()
            } else {
                errorMessage = result.exceptionOrNull()?.message ?: "Authentication failed. Please verify credentials."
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
        isLoading = true
        errorMessage = null
        scope.launch {
            if (isEmail) {
                val cleanEmail = rawIdentifier.lowercase()
                val result = authRepository.sendEmailOtp(cleanEmail, purpose = "login")
                isLoading = false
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
                isLoading = false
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
        isLoading = true
        errorMessage = null
        scope.launch {
            val result = if (isEmail) {
                authRepository.verifyEmailOtp(rawIdentifier.lowercase(), loginEmailOtp.trim())
            } else {
                val cleanPhone = if (digitsOnly.length > 10) digitsOnly.takeLast(10) else digitsOnly
                authRepository.verifyOtp(cleanPhone, loginEmailOtp.trim())
            }
            isLoading = false
            if (result.isSuccess) {
                onLoginSuccess()
            } else {
                errorMessage = result.exceptionOrNull()?.message ?: "Invalid or expired verification code"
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

        isLoading = true
        errorMessage = null
        scope.launch {
            val result = authRepository.sendEmailOtp(cleanEmail, purpose = "register", phone = cleanPhone)
            isLoading = false
            if (result.isSuccess) {
                regStep = "verify"
                regCountdown = 60
                successMessage = "Verification code sent to $cleanEmail"
            } else {
                errorMessage = result.exceptionOrNull()?.message ?: "Failed to send verification code"
            }
        }
    }

    fun handleRegisterStep2() {
        if (regOtp.trim().length != 6) {
            errorMessage = "Please enter the 6-digit verification code"
            return
        }
        isLoading = true
        errorMessage = null
        scope.launch {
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
            isLoading = false
            if (result.isSuccess) {
                container.feedbackDriver.showToast("Welcome to DigitalChopda!")
                onLoginSuccess()
            } else {
                errorMessage = result.exceptionOrNull()?.message ?: "Registration failed. Please check verification code."
            }
        }
    }

    fun handleSendForgotOtp() {
        val cleanEmail = forgotEmail.trim().lowercase()
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            errorMessage = "Please enter your registered email address"
            return
        }
        isLoading = true
        errorMessage = null
        scope.launch {
            val result = authRepository.sendEmailOtp(cleanEmail, purpose = "reset")
            isLoading = false
            if (result.isSuccess) {
                forgotStep = "verify"
                forgotCountdown = 60
                successMessage = "Reset code sent to $cleanEmail"
            } else {
                errorMessage = result.exceptionOrNull()?.message ?: "No account found with this email"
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
        isLoading = true
        errorMessage = null
        scope.launch {
            val result = authRepository.resetPassword(forgotEmail.trim().lowercase(), forgotOtp.trim(), newPassword)
            isLoading = false
            if (result.isSuccess) {
                container.feedbackDriver.showToast("Password reset successfully. Please sign in.")
                forgotMode = false
                forgotStep = "request"
                usernameOrMobile = forgotEmail
                password = ""
                successMessage = "Password reset successfully. Sign in with your new password."
            } else {
                errorMessage = result.exceptionOrNull()?.message ?: "Password reset failed"
            }
        }
    }

    val screenScrollState = rememberScrollState()
    val density = LocalDensity.current
    val isImeVisible = WindowInsets.ime.getBottom(density) > 0

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepObsidianCanvas)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(screenScrollState)
                .padding(horizontal = 18.dp)
                .graphicsLayer { alpha = entryAlpha.value },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            // 1. Clean Enterprise Header (Brand + Theme/Language Switchers)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .padding(top = if (isImeVisible) 8.dp else 18.dp, bottom = if (isImeVisible) 12.dp else 18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(BrandAccentSoft)
                                .border(1.dp, BrandPrimaryBlueBorder, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            DigitalChopdaLogoMark(size = 24.dp, animated = false, showGlow = false)
                        }
                        Column {
                            Text(
                                text = "DigitalChopda",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TextPrimary,
                                    fontSize = 18.sp,
                                    letterSpacing = (-0.3).sp
                                )
                            )
                            Text(
                                text = "Business GST & Khata",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = TextMuted,
                                    fontSize = 11.5.sp
                                )
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ChopdaThemeTogglePill(
                            isDark = isDark,
                            onToggle = { ThemeManager.toggleLightDark(isDark) }
                        )

                        if (languageManager != null) {
                            val currentLang by languageManager.currentLanguage.collectAsState()
                            Row(
                                modifier = Modifier
                                    .height(28.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MidnightCardSurface)
                                    .border(1.dp, BorderStrokeDark, RoundedCornerShape(14.dp))
                                    .clickable {
                                        try {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        } catch (_: Exception) {}
                                        languageManager.cycleNextLanguage()
                                    }
                                    .padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Language,
                                    contentDescription = null,
                                    tint = BrandPrimaryBlueInk,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = when (currentLang) {
                                        AppLanguage.GUJARATI -> "ગુજરાતી"
                                        AppLanguage.HINDI -> "हिंदी"
                                        AppLanguage.ENGLISH -> "English"
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                }

                if (!isImeVisible) {
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = when {
                            forgotMode -> "Reset Password"
                            activeTab == "register" -> "Create Business Account"
                            else -> "Sign in to your account"
                        },
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary,
                            fontSize = 22.sp,
                            letterSpacing = (-0.4).sp
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = when {
                            forgotMode -> "Recover access via your registered email address"
                            activeTab == "register" -> "Set up your GST billing & khata workspace in 2 quick steps"
                            else -> "Access your GST invoices, party khata & inventory"
                        },
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextMuted,
                            fontSize = 13.sp
                        )
                    )
                }
            }

            // 2. Focused Enterprise Auth Card (Zero negative offsets or inner scroll traps)
            ChopdaCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp),
                cornerRadius = 20.dp,
                borderColor = BorderStrokeDark,
                backgroundColor = MidnightCardSurface,
                contentPadding = PaddingValues(20.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (!forgotMode) {
                        ChopdaSegmentedControl(
                            options = listOf(
                                ChopdaTabOption("login", "Sign In"),
                                ChopdaTabOption("register", "Create Account")
                            ),
                            selectedKey = activeTab,
                            onSelect = { tab ->
                                activeTab = tab
                                errorMessage = null
                                successMessage = null
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth()
                    ) {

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
                                tint = BrandPrimaryBlueInk,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Back to Sign In",
                                color = BrandPrimaryBlueInk,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        if (forgotStep == "request") {
                            Text(
                                text = "Reset Your Password",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "Enter your registered email to receive a 6-digit reset code.",
                                fontSize = 12.sp,
                                color = TextMuted,
                                modifier = Modifier.padding(bottom = 14.dp)
                            )

                            ChopdaOutlinedTextField(
                                value = forgotEmail,
                                onValueChange = { forgotEmail = it },
                                label = "Registered Email Address *",
                                placeholder = "name@business.com",
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Email,
                                        contentDescription = null,
                                        tint = BrandPrimaryBlueInk,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Email,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(onDone = { handleSendForgotOtp() })
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            ChopdaPrimaryButton(
                                text = "Send Reset Code",
                                onClick = { handleSendForgotOtp() },
                                isLoading = isLoading,
                                trailingArrow = true
                            )
                        } else {
                            Text(
                                text = "Create New Password",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "Enter the 6-digit code sent to $forgotEmail",
                                fontSize = 12.sp,
                                color = TextMuted,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )

                            ChopdaOutlinedTextField(
                                value = forgotOtp,
                                onValueChange = { val clean = it.filter(Char::isDigit).take(6); forgotOtp = clean },
                                label = "6-Digit Reset Code *",
                                placeholder = "123456",
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.VpnKey,
                                        contentDescription = null,
                                        tint = BrandPrimaryBlueInk,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Next
                                ),
                                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) })
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            ChopdaOutlinedTextField(
                                value = newPassword,
                                onValueChange = { newPassword = it },
                                label = "New Password (min 6 chars) *",
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = BrandPrimaryBlueInk,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Password,
                                    imeAction = ImeAction.Next
                                ),
                                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) })
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            ChopdaOutlinedTextField(
                                value = confirmPassword,
                                onValueChange = { confirmPassword = it },
                                label = "Confirm New Password *",
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = BrandPrimaryBlueInk,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Password,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(onDone = { handleResetPasswordSubmit() })
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            ChopdaPrimaryButton(
                                text = "Reset Password & Sign In",
                                onClick = { handleResetPasswordSubmit() },
                                isLoading = isLoading,
                                trailingArrow = true
                            )
                        }
                    }

                    // ── CASE B: SIGN IN TAB ──
                    else if (activeTab == "login") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isOtpSignInMode) "Mobile / Email OTP" else "Password Sign In",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            )

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(BrandAccentSoft)
                                    .border(0.8.dp, BrandPrimaryBlueBorder, RoundedCornerShape(8.dp))
                                    .clickable {
                                        isOtpSignInMode = !isOtpSignInMode
                                        errorMessage = null
                                        successMessage = null
                                    }
                                    .padding(horizontal = 9.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (isOtpSignInMode) "Use Password" else "Sign In with OTP",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BrandPrimaryBlueInk
                                )
                            }
                        }

                        ChopdaOutlinedTextField(
                            value = usernameOrMobile,
                            onValueChange = { next ->
                                if (next != usernameOrMobile && loginOtpSent) {
                                    loginOtpSent = false
                                    loginEmailOtp = ""
                                }
                                usernameOrMobile = next
                            },
                            label = if (isOtpSignInMode) "10-Digit Mobile or Email *" else "Mobile, Email or Username *",
                            placeholder = if (isOtpSignInMode) "e.g. 9825123456 or name@firm.in" else "e.g. 9825123456 or admin",
                            leadingIcon = {
                                Icon(
                                    imageVector = if (isOtpSignInMode) Icons.Default.PhoneAndroid else Icons.Default.Person,
                                    contentDescription = null,
                                    tint = BrandPrimaryBlueInk,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Text,
                                imeAction = if (isOtpSignInMode) ImeAction.Done else ImeAction.Next
                            ),
                            keyboardActions = KeyboardActions(
                                onNext = { focusManager.moveFocus(FocusDirection.Down) },
                                onDone = { if (isOtpSignInMode) handleSendLoginOtp() }
                            )
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        if (!isOtpSignInMode) {
                            ChopdaOutlinedTextField(
                                value = password,
                                onValueChange = { password = it },
                                label = "Password *",
                                placeholder = "••••••••",
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = BrandPrimaryBlueInk,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                trailingIcon = {
                                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                        Icon(
                                            imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                            contentDescription = "Toggle password visibility",
                                            tint = TextMuted,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                },
                                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Password,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(onDone = { handlePasswordLogin() })
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Text(
                                    text = "Forgot Password?",
                                    color = BrandPrimaryBlueInk,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable {
                                            forgotMode = true
                                            forgotStep = "request"
                                            errorMessage = null
                                        }
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ChopdaOutlinedTextField(
                                    value = loginEmailOtp,
                                    onValueChange = { loginEmailOtp = it.filter(Char::isDigit).take(6) },
                                    label = "6-Digit Code *",
                                    placeholder = "123456",
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.VpnKey,
                                            contentDescription = null,
                                            tint = BrandPrimaryBlueInk,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    },
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number,
                                        imeAction = ImeAction.Done
                                    ),
                                    keyboardActions = KeyboardActions(onDone = { handleVerifyLoginOtp() }),
                                    modifier = Modifier.weight(1f)
                                )

                                val canSendOtp = loginOtpCountdown <= 0 && !isLoading
                                Box(
                                    modifier = Modifier
                                        .padding(top = 6.dp)
                                        .height(50.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (canSendOtp) BrandAccentSoft else ElevatedSlate)
                                        .border(
                                            1.dp,
                                            if (canSendOtp) BrandPrimaryBlueBorder else BorderStrokeDark,
                                            RoundedCornerShape(12.dp)
                                        )
                                        .clickable(enabled = canSendOtp) { handleSendLoginOtp() }
                                        .padding(horizontal = 14.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (loginOtpCountdown > 0) "${loginOtpCountdown}s" else if (loginOtpSent) "Resend" else "Get Code",
                                        color = if (canSendOtp) BrandPrimaryBlueInk else TextMuted,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))
                        }

                        ChopdaPrimaryButton(
                            text = if (isOtpSignInMode) "Verify OTP & Sign In" else "Open Dashboard",
                            onClick = { if (isOtpSignInMode) handleVerifyLoginOtp() else handlePasswordLogin() },
                            isLoading = isLoading,
                            trailingArrow = true
                        )

                        if (container.biometricAuthenticator.isAvailable() && authRepository.isUserLoggedIn()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            ChopdaSecondaryTonalButton(
                                text = "Biometric Quick Sign In",
                                icon = Icons.Default.Fingerprint,
                                tone = ChopdaTone.SUCCESS,
                                onClick = {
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
                            )
                        }
                    }

                    // ── CASE C: REGISTER FREE TAB ──
                    else {
                        if (regStep == "details") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Business & Owner Details",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "Step 1 of 2 • Set up your company profile",
                                        fontSize = 11.5.sp,
                                        color = TextMuted
                                    )
                                }
                                ChopdaStatusChip(text = "STEP 1/2", tone = ChopdaTone.INFO, compact = true)
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Highlighted GSTIN Quick-Setup Strip inside card
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ElevatedSlate)
                                    .border(1.dp, BorderStrokeDark, RoundedCornerShape(12.dp))
                                    .padding(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "GSTIN (Optional • Auto-fills firm)",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    if (isFetchingGst) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(12.dp),
                                                strokeWidth = 1.6.dp,
                                                color = BrandPrimaryBlueInk
                                            )
                                            Spacer(modifier = Modifier.width(5.dp))
                                            Text(
                                                text = "Fetching...",
                                                fontSize = 11.sp,
                                                color = BrandPrimaryBlueInk,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    } else if (regGstin.trim().length == 15) {
                                        ChopdaStatusChip(
                                            text = "Auto-Fill",
                                            tone = ChopdaTone.INFO,
                                            compact = true,
                                            modifier = Modifier.clickable { handleAutoFetchGstin() }
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                ChopdaOutlinedTextField(
                                    value = regGstin,
                                    onValueChange = {
                                        val clean = it.uppercase().filter { c -> c.isLetterOrDigit() }.take(15)
                                        regGstin = clean
                                        if (clean.length < 15) {
                                            gstVerifiedName = null
                                        }
                                    },
                                    placeholder = "e.g. 24AAACR1234A1Z5",
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.QrCodeScanner,
                                            contentDescription = null,
                                            tint = BrandPrimaryBlueInk,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    },
                                    trailingIcon = {
                                        if (gstVerifiedName != null) {
                                            Icon(
                                                imageVector = Icons.Default.CheckCircle,
                                                contentDescription = "Verified GSTIN",
                                                tint = EmeraldJamaInk,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    },
                                    keyboardOptions = KeyboardOptions(
                                        capitalization = KeyboardCapitalization.Characters,
                                        imeAction = ImeAction.Next
                                    ),
                                    keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) })
                                )

                                if (gstVerifiedName != null || detectedState != null) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    val statusLabel = if (gstVerifiedName != null) {
                                        "Verified: $gstVerifiedName" + if (detectedState != null) " ($detectedState)" else ""
                                    } else {
                                        "State Detected: $detectedState"
                                    }
                                    ChopdaStatusChip(
                                        text = statusLabel,
                                        tone = ChopdaTone.SUCCESS,
                                        leadingDot = true,
                                        compact = true
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            ChopdaOutlinedTextField(
                                value = regBusinessName,
                                onValueChange = { regBusinessName = it },
                                label = "Shop / Business Name *",
                                placeholder = "e.g. Rajesh Textiles",
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Business,
                                        contentDescription = null,
                                        tint = BrandPrimaryBlueInk,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Words,
                                    imeAction = ImeAction.Next
                                ),
                                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) })
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            ChopdaOutlinedTextField(
                                value = regOwnerName,
                                onValueChange = { regOwnerName = it },
                                label = "Owner Full Name *",
                                placeholder = "e.g. Rajesh Sharma",
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = null,
                                        tint = BrandPrimaryBlueInk,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Words,
                                    imeAction = ImeAction.Next
                                ),
                                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) })
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            ChopdaOutlinedTextField(
                                value = regPhone,
                                onValueChange = { if (it.length <= 10) regPhone = it.filter(Char::isDigit) },
                                label = "10-Digit Mobile *",
                                placeholder = "e.g. 9825123456",
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Phone,
                                        contentDescription = null,
                                        tint = BrandPrimaryBlueInk,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Phone,
                                    imeAction = ImeAction.Next
                                ),
                                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) })
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            ChopdaOutlinedTextField(
                                value = regEmail,
                                onValueChange = { regEmail = it },
                                label = "Email Address *",
                                placeholder = "name@business.com",
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Email,
                                        contentDescription = null,
                                        tint = BrandPrimaryBlueInk,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Email,
                                    imeAction = ImeAction.Next
                                ),
                                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) })
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            ChopdaOutlinedTextField(
                                value = regPassword,
                                onValueChange = { regPassword = it },
                                label = "Password (min 6 chars) *",
                                placeholder = "••••••••",
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = BrandPrimaryBlueInk,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                trailingIcon = {
                                    IconButton(onClick = { regPasswordVisible = !regPasswordVisible }) {
                                        Icon(
                                            imageVector = if (regPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                            contentDescription = "Toggle password visibility",
                                            tint = TextMuted,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                },
                                visualTransformation = if (regPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Password,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(onDone = { handleRegisterStep1() })
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { dpdpConsentAccepted = !dpdpConsentAccepted }
                                    .padding(vertical = 4.dp)
                            ) {
                                Checkbox(
                                    checked = dpdpConsentAccepted,
                                    onCheckedChange = { dpdpConsentAccepted = it },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = BrandPrimaryBlue,
                                        uncheckedColor = TextMuted
                                    )
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = strings.dpdpConsentLabel,
                                        fontSize = 12.sp,
                                        color = TextPrimary,
                                        lineHeight = 16.sp
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.padding(top = 2.dp)
                                    ) {
                                        Text(
                                            text = "Privacy Policy",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = BrandPrimaryBlueInk,
                                            modifier = Modifier.clickable {
                                                container.shareLauncher.openUrl("https://digitalchopda.in/privacy")
                                            }
                                        )
                                        Text(
                                            text = "Terms of Service",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = BrandPrimaryBlueInk,
                                            modifier = Modifier.clickable {
                                                container.shareLauncher.openUrl("https://digitalchopda.in/terms")
                                            }
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            ChopdaPrimaryButton(
                                text = "Send Verification Code",
                                onClick = { handleRegisterStep1() },
                                isLoading = isLoading,
                                trailingArrow = true
                            )
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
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
                                        tint = BrandPrimaryBlueInk,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Edit Details",
                                        color = BrandPrimaryBlueInk,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                ChopdaStatusChip(text = "STEP 2 OF 2", tone = ChopdaTone.INFO, compact = true)
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "Verify Your Email Address",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "We sent a 6-digit verification code to:\n$regEmail",
                                fontSize = 12.sp,
                                color = TextMuted,
                                modifier = Modifier.padding(bottom = 14.dp)
                            )

                            ChopdaOutlinedTextField(
                                value = regOtp,
                                onValueChange = { regOtp = it.filter(Char::isDigit).take(6) },
                                label = "6-Digit Verification Code *",
                                placeholder = "123456",
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.VpnKey,
                                        contentDescription = null,
                                        tint = BrandPrimaryBlueInk,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(onDone = { handleRegisterStep2() })
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Didn't receive code?", fontSize = 12.sp, color = TextMuted)

                                if (regCountdown > 0) {
                                    Text(
                                        text = "Resend in ${regCountdown}s",
                                        fontSize = 12.sp,
                                        color = TextSubtle,
                                        fontWeight = FontWeight.Medium
                                    )
                                } else {
                                    Text(
                                        text = "Resend OTP",
                                        fontSize = 12.sp,
                                        color = BrandPrimaryBlueInk,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.clickable {
                                            scope.launch {
                                                isLoading = true
                                                val res = authRepository.sendEmailOtp(regEmail.trim().lowercase(), "register", regPhone)
                                                isLoading = false
                                                if (res.isSuccess) {
                                                    regCountdown = 60
                                                    successMessage = "New verification code sent to $regEmail"
                                                } else {
                                                    errorMessage = res.exceptionOrNull()?.message ?: "Failed to resend code"
                                                }
                                            }
                                        }
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            ChopdaPrimaryButton(
                                text = "Verify OTP & Launch Chopda",
                                onClick = { handleRegisterStep2() },
                                isLoading = isLoading,
                                trailingArrow = true
                            )
                        }
                    }
                    }
                }
            }

            // 3. Quiet Enterprise Footer (Zero overlapping capability strips)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .padding(top = 18.dp, bottom = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "256-bit Encrypted • Offline-First GST Ledger",
                    fontSize = 11.5.sp,
                    color = TextSubtle,
                    textAlign = TextAlign.Center
                )

                if (container.isDebug && activeTab == "login" && !forgotMode) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(ElevatedSlate)
                            .border(1.dp, BorderStrokeDark, RoundedCornerShape(10.dp))
                            .clickable {
                                usernameOrMobile = "admin"
                                password = "DigitalChopda@2026#Admin!"
                                isOtpSignInMode = false
                                container.feedbackDriver.showToast("Demo credentials filled")
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Debug: Quick Fill Demo Admin",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextMuted
                        )
                    }
                }
            }
        }
    }
}
