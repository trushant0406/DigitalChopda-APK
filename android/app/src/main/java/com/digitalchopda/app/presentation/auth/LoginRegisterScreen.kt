package com.digitalchopda.app.presentation.auth

import androidx.compose.foundation.layout.offset
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Receipt

import android.app.Activity
import android.view.HapticFeedbackConstants
import android.widget.Toast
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
import com.digitalchopda.app.core.designsystem.ChopdaThemeTogglePill
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.digitalchopda.app.BuildConfig
import com.digitalchopda.app.core.designsystem.BorderStrokeDark
import com.digitalchopda.app.core.designsystem.BrandAccentSoft
import com.digitalchopda.app.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.app.core.designsystem.BrandPrimaryBlueBorder
import com.digitalchopda.app.core.designsystem.BrandPrimaryBlueInk
import com.digitalchopda.app.core.designsystem.ChopdaCard
import com.digitalchopda.app.core.designsystem.ChopdaOutlinedTextField
import com.digitalchopda.app.core.designsystem.ChopdaPrimaryButton
import com.digitalchopda.app.core.designsystem.ChopdaSecondaryTonalButton
import com.digitalchopda.app.core.designsystem.ChopdaSegmentedControl
import com.digitalchopda.app.core.designsystem.ChopdaStatusChip
import com.digitalchopda.app.core.designsystem.ChopdaTabOption
import com.digitalchopda.app.core.designsystem.ChopdaTone
import com.digitalchopda.app.core.designsystem.DeepObsidianCanvas
import com.digitalchopda.app.core.designsystem.DigitalChopdaLogoMark
import com.digitalchopda.app.core.designsystem.ElevatedSlate
import com.digitalchopda.app.core.designsystem.EmeraldJama
import com.digitalchopda.app.core.designsystem.EmeraldJamaBg
import com.digitalchopda.app.core.designsystem.EmeraldJamaBorder
import com.digitalchopda.app.core.designsystem.EmeraldJamaInk
import com.digitalchopda.app.core.designsystem.GridMeshBackground
import com.digitalchopda.app.core.designsystem.MidnightCardSurface
import com.digitalchopda.app.core.designsystem.RubyUdharBg
import com.digitalchopda.app.core.designsystem.RubyUdharBorder
import com.digitalchopda.app.core.designsystem.RubyUdharInk
import com.digitalchopda.app.core.designsystem.TextMuted
import com.digitalchopda.app.core.designsystem.TextPrimary
import com.digitalchopda.app.core.designsystem.TextSubtle
import com.digitalchopda.app.core.designsystem.ThemeManager
import com.digitalchopda.app.core.localization.AppLanguage
import com.digitalchopda.app.core.localization.LanguageManager
import com.digitalchopda.app.core.network.GstUtils
import com.digitalchopda.app.core.security.BiometricAuthManager
import com.digitalchopda.app.data.repository.AuthRepository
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
    biometricAuthManager: BiometricAuthManager? = null,
    onLoginSuccess: () -> Unit
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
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
                        (context as? Activity)?.window?.decorView?.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                    } catch (_: Exception) {}
                    Toast.makeText(context, "GSTIN details auto-filled: $officialBiz", Toast.LENGTH_SHORT).show()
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
                    val devHint = if (BuildConfig.DEBUG) {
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
                Toast.makeText(context, "Welcome to DigitalChopda!", Toast.LENGTH_SHORT).show()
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
                Toast.makeText(context, "Password reset successfully. Please sign in.", Toast.LENGTH_LONG).show()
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

    // Force light status-bar icons while Matte Navy hero is on screen
    val view = androidx.compose.ui.platform.LocalView.current
    if (!view.isInEditMode) {
        androidx.compose.runtime.DisposableEffect(view, isDark) {
            val window = (view.context as? Activity)?.window
            val controller = window?.let { androidx.core.view.WindowCompat.getInsetsController(it, view) }
            val prevLight = controller?.isAppearanceLightStatusBars ?: !isDark
            controller?.isAppearanceLightStatusBars = false
            onDispose {
                controller?.isAppearanceLightStatusBars = !ThemeManager.isDarkActive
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
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(screenScrollState)
                .graphicsLayer { alpha = entryAlpha.value },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            // 1. Full-Bleed Matte Navy Hero Header Band (Matching Dashboard EnterpriseHeroHeaderBand)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF0B1220), Color(0xFF0F172A))
                        )
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(top = 10.dp, bottom = if (isImeVisible) 24.dp else 36.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Compact Top Utility Row (Theme + Language)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .height(28.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.08f))
                                .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(14.dp))
                                .padding(horizontal = 10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(Color(0xFF10B981))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "GST ERP • v2.0",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White.copy(alpha = 0.88f)
                            )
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
                                val currentLang by languageManager.currentLanguage.collectAsStateWithLifecycle()
                                Row(
                                    modifier = Modifier
                                        .height(28.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color.White.copy(alpha = 0.10f))
                                        .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(14.dp))
                                        .clickable {
                                            try {
                                                (context as? Activity)?.window?.decorView?.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                                            } catch (_: Exception) {}
                                            languageManager.cycleNextLanguage()
                                        }
                                        .padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Language,
                                        contentDescription = null,
                                        tint = Color.White,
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
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }

                    if (!isImeVisible) {
                        Spacer(modifier = Modifier.height(14.dp))

                        // DC Monogram Hero Mark
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White.copy(alpha = 0.08f))
                                .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            DigitalChopdaLogoMark(size = 36.dp, animated = false, showGlow = false)
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = when {
                                forgotMode -> "Reset Password"
                                else -> "DigitalChopda"
                            },
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                fontSize = 22.sp,
                                letterSpacing = (-0.4).sp
                            ),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(3.dp))

                        Text(
                            text = when {
                                forgotMode -> "Recover access via your registered email"
                                else -> "GST Billing, Khata & Inventory"
                            },
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color(0xFF94A3B8),
                                fontSize = 12.5.sp,
                                textAlign = TextAlign.Center
                            )
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Emerald GST Compliance & Offline Shield Pill
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0xFF064E3B).copy(alpha = 0.55f))
                                .border(1.dp, Color(0xFF10B981).copy(alpha = 0.35f), RoundedCornerShape(20.dp))
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF34D399),
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "100% GST Compliant • Cloud & Offline Compatible",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF6EE7B7)
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (forgotMode) "Reset Password" else "DigitalChopda",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                fontSize = 18.sp
                            ),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // 2. ONE Unified Overlapping Floating Card (Fixed Sign In | Register pill + Scrollable Outer Column)
            ChopdaCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .padding(horizontal = 18.dp)
                    .offset(y = (-18).dp),
                cornerRadius = 18.dp,
                borderColor = BorderStrokeDark,
                backgroundColor = MidnightCardSurface,
                contentPadding = PaddingValues(18.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (!forgotMode) {
                        ChopdaSegmentedControl(
                            options = listOf(
                                ChopdaTabOption("login", "Sign In"),
                                ChopdaTabOption("register", "Register", "30D")
                            ),
                            selectedKey = activeTab,
                            onSelect = { tab ->
                                activeTab = tab
                                errorMessage = null
                                successMessage = null
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(14.dp))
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
                                onValueChange = { if (it.length <= 6) forgotOtp = it },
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
                            onValueChange = { usernameOrMobile = it },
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
                                    onValueChange = { if (it.length <= 6) loginEmailOtp = it },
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

                        if (biometricAuthManager != null && biometricAuthManager.canAuthenticate() && authRepository.isUserLoggedIn()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            ChopdaSecondaryTonalButton(
                                text = "Biometric Quick Sign In",
                                icon = Icons.Default.Fingerprint,
                                tone = ChopdaTone.SUCCESS,
                                onClick = {
                                    val activity = context as? FragmentActivity
                                    if (activity != null) {
                                        biometricAuthManager.authenticate(
                                            activity = activity,
                                            title = "DigitalChopda Biometric Unlock",
                                            subtitle = "Verify fingerprint or device screen lock to sign in",
                                            onSuccess = {
                                                if (authRepository.isUserLoggedIn()) {
                                                    biometricAuthManager.markSessionAuthenticated()
                                                    onLoginSuccess()
                                                } else {
                                                    Toast.makeText(
                                                        context,
                                                        "Please sign in with credentials once to link biometrics",
                                                        Toast.LENGTH_LONG
                                                    ).show()
                                                }
                                            },
                                            onError = { err ->
                                                errorMessage = "Biometric check: $err"
                                            }
                                        )
                                    } else {
                                        errorMessage = "Activity context required for biometric unlock"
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

                            Spacer(modifier = Modifier.height(16.dp))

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
                                onValueChange = { if (it.length <= 6) regOtp = it },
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

            // 3. Space-Optimized Innovative 3-Tile Bento Capability Strip (Sign In only when IME closed) & Security Footer
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .padding(horizontal = 18.dp)
                    .offset(y = (-4).dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (activeTab == "login" && !forgotMode && !isImeVisible) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            Triple("Rule 46 GST", "Auto Tax Split", Icons.Default.Receipt),
                            Triple("Khata & UPI", "1-Tap Remind", Icons.Default.QrCode2),
                            Triple("Offline Sync", "Encrypted DB", Icons.Default.Lock)
                        ).forEach { (title, sub, ic) ->
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MidnightCardSurface)
                                    .border(1.dp, BorderStrokeDark, RoundedCornerShape(12.dp))
                                    .padding(horizontal = 8.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = ic,
                                    contentDescription = null,
                                    tint = BrandPrimaryBlue,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = title,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    maxLines = 1
                                )
                                Text(
                                    text = sub,
                                    fontSize = 9.5.sp,
                                    color = TextMuted,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }

                Text(
                    text = "256-bit Encrypted • Sovereign Local Storage • 30-Day Free Trial",
                    fontSize = 11.sp,
                    color = TextSubtle,
                    textAlign = TextAlign.Center
                )

                if (BuildConfig.DEBUG && activeTab == "login" && !forgotMode) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(ElevatedSlate)
                            .border(1.dp, BorderStrokeDark, RoundedCornerShape(10.dp))
                            .clickable {
                                usernameOrMobile = "admin"
                                password = "DigitalChopda@2026#Admin!"
                                isOtpSignInMode = false
                                Toast.makeText(context, "Demo credentials filled", Toast.LENGTH_SHORT).show()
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

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
