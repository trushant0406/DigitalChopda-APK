package com.digitalchopda.app.presentation.splash

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Security
import com.digitalchopda.app.core.designsystem.ChopdaThemeTogglePill
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.digitalchopda.app.core.designsystem.BorderStrokeDark
import com.digitalchopda.app.core.designsystem.BrandAccentSoft
import com.digitalchopda.app.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.app.core.designsystem.BrandPrimaryBlueBorder
import com.digitalchopda.app.core.designsystem.BrandPrimaryBlueInk
import com.digitalchopda.app.core.designsystem.ChopdaStatusChip
import com.digitalchopda.app.core.designsystem.ChopdaTone
import com.digitalchopda.app.core.designsystem.DeepObsidianCanvas
import com.digitalchopda.app.core.designsystem.DigitalChopdaLogoMark
import com.digitalchopda.app.core.designsystem.ElevatedSlate
import com.digitalchopda.app.core.designsystem.GridMeshBackground
import com.digitalchopda.app.core.designsystem.MidnightCardSurface
import com.digitalchopda.app.core.designsystem.TextMuted
import com.digitalchopda.app.core.designsystem.TextPrimary
import com.digitalchopda.app.core.designsystem.TextSubtle
import com.digitalchopda.app.core.designsystem.ThemeManager
import com.digitalchopda.app.core.designsystem.resolveChopdaToneStyle
import com.digitalchopda.app.core.localization.AppLanguage
import com.digitalchopda.app.core.localization.LanguageManager
import com.digitalchopda.app.core.localization.LocalAppStrings
import com.digitalchopda.app.data.repository.AuthRepository
import com.digitalchopda.app.data.repository.CompanyRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Enterprise FinTech Splash Screen aligned cleanly with the Dashboard Bento White & Blue / True Dark OLED design system.
 */
@Composable
fun SplashScreen(
    isLoggedIn: Boolean,
    languageManager: LanguageManager,
    companyRepository: CompanyRepository? = null,
    authRepository: AuthRepository? = null,
    onNavigateNext: (isLoggedIn: Boolean) -> Unit
) {
    val view = LocalView.current
    val density = LocalDensity.current.density
    val scope = rememberCoroutineScope()
    val strings = LocalAppStrings.current
    val currentLang by languageManager.currentLanguage.collectAsStateWithLifecycle()
    val isDark = ThemeManager.shouldUseDarkTheme(isSystemInDarkTheme())

    val entryAlpha = remember { Animatable(0f) }
    val emblemScale = remember { Animatable(0.84f) }
    val titleAlpha = remember { Animatable(0f) }
    val titleSlide = remember { Animatable(12f) }
    val progressBarProgress = remember { Animatable(0.25f) }
    val exitAlpha = remember { Animatable(1f) }

    var currentStatusIndex by remember { mutableIntStateOf(0) }

    val infiniteTransition = rememberInfiniteTransition(label = "splashHalo")
    val haloPulse by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "haloPulse"
    )

    val hasNavigated = remember { mutableStateOf(false) }

    fun completeAndNavigate(finalLoggedInState: Boolean) {
        if (!hasNavigated.value) {
            hasNavigated.value = true
            try {
                view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
            } catch (_: Exception) {}

            scope.launch {
                exitAlpha.animateTo(0f, tween(160))
                onNavigateNext(finalLoggedInState)
            }
        }
    }

    LaunchedEffect(Unit) {
        val startupInit = async(Dispatchers.IO) {
            try {
                companyRepository?.getActiveCompany()
            } catch (_: Exception) {}
            try {
                authRepository?.isUserLoggedIn() ?: isLoggedIn
            } catch (_: Exception) {
                isLoggedIn
            }
        }

        launch { entryAlpha.animateTo(1f, tween(160, easing = LinearOutSlowInEasing)) }
        launch {
            emblemScale.animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow)
            )
        }
        launch { titleAlpha.animateTo(1f, tween(180)) }
        launch { titleSlide.animateTo(0f, tween(180, easing = FastOutSlowInEasing)) }

        val finalLoggedInState = startupInit.await()
        if (!finalLoggedInState) {
            currentStatusIndex = 1
            progressBarProgress.animateTo(0.75f, tween(130, easing = FastOutSlowInEasing))
        }
        currentStatusIndex = 2
        progressBarProgress.animateTo(1f, tween(100, easing = FastOutSlowInEasing))
        delay(60L)
        completeAndNavigate(finalLoggedInState)
    }

    val statusTexts = listOf(
        strings.splashStepInit,
        strings.splashStepVault,
        strings.splashStepReady
    )

    val statusSubtitles = listOf(
        strings.splashStepSubInit,
        strings.splashStepSubVault,
        strings.splashStepSubReady
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepObsidianCanvas)
            .graphicsLayer { alpha = exitAlpha.value }
    ) {
        GridMeshBackground(modifier = Modifier.fillMaxSize())

        // Restrained top radial depth wash matching Dashboard canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width * 0.5f, size.height * 0.34f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        BrandPrimaryBlue.copy(alpha = if (isDark) 0.16f else 0.08f),
                        BrandAccentSoft.copy(alpha = if (isDark) 0.14f else 0.32f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = size.width * 0.78f * haloPulse
                ),
                center = center,
                radius = size.width * 0.78f * haloPulse
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp)
                .graphicsLayer { alpha = entryAlpha.value }
        ) {
            // 1. Calm Top Utility Bar matching Dashboard Header Language
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ChopdaStatusChip(
                    text = strings.sacredInvocation,
                    tone = ChopdaTone.INFO,
                    leadingDot = true
                )

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ChopdaThemeTogglePill(
                        isDark = isDark,
                        onToggle = { ThemeManager.toggleLightDark(isDark) }
                    )

                    // Quick Language Switch Pill
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(MidnightCardSurface)
                            .border(1.dp, BorderStrokeDark, RoundedCornerShape(14.dp))
                            .clickable {
                                try {
                                    view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                                } catch (_: Exception) {}
                                languageManager.cycleNextLanguage()
                            }
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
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
                                    AppLanguage.ENGLISH -> "EN"
                                },
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandPrimaryBlueInk
                            )
                        }
                    }
                }
            }

            // 2. Center Brand Identity Block (Bento Card Frame + Official Mark)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(vertical = 12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .graphicsLayer {
                            scaleX = emblemScale.value
                            scaleY = emblemScale.value
                        }
                        .shadow(
                            elevation = if (isDark) 0.dp else 10.dp,
                            shape = RoundedCornerShape(24.dp),
                            spotColor = BrandPrimaryBlue.copy(alpha = 0.22f)
                        )
                        .clip(RoundedCornerShape(24.dp))
                        .background(MidnightCardSurface)
                        .border(1.dp, BorderStrokeDark, RoundedCornerShape(24.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    DigitalChopdaLogoMark(
                        size = 62.dp,
                        animated = true,
                        showGlow = false
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.graphicsLayer {
                        alpha = titleAlpha.value
                        translationY = titleSlide.value * density
                    }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "DIGITAL",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.Black,
                                color = TextPrimary,
                                letterSpacing = 1.2.sp,
                                fontSize = 26.sp
                            )
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "CHOPDA",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.Black,
                                color = BrandPrimaryBlueInk,
                                letterSpacing = 1.2.sp,
                                fontSize = 26.sp
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = strings.cloudSyncTag,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = TextMuted,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp
                        ),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // 3. Bottom Adaptive Bento Readiness Card (Matches Dashboard Surface & Stroke)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .border(1.dp, BorderStrokeDark, RoundedCornerShape(18.dp)),
                    color = MidnightCardSurface,
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        AnimatedContent(
                            targetState = currentStatusIndex,
                            transitionSpec = { fadeIn(tween(160)) togetherWith fadeOut(tween(120)) },
                            label = "splashStep"
                        ) { idx ->
                            val stepIcon = when (idx) {
                                0 -> Icons.Default.Security
                                1 -> Icons.Default.Receipt
                                else -> Icons.Default.CheckCircle
                            }
                            val tone = when (idx) {
                                0 -> ChopdaTone.INFO
                                1 -> ChopdaTone.INDIGO
                                else -> ChopdaTone.SUCCESS
                            }
                            val style = resolveChopdaToneStyle(tone)

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(style.background)
                                        .border(1.dp, style.border, RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = stepIcon,
                                        contentDescription = null,
                                        tint = style.text,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = statusTexts.getOrElse(idx) { strings.splashStepReady },
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary,
                                            fontSize = 13.5.sp
                                        ),
                                        maxLines = 1
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = statusSubtitles.getOrElse(idx) { strings.splashStepSubReady },
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = TextMuted,
                                            fontSize = 11.5.sp
                                        ),
                                        maxLines = 1
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(ElevatedSlate)
                                        .border(0.8.dp, BorderStrokeDark, RoundedCornerShape(6.dp))
                                        .padding(horizontal = 7.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = "${(progressBarProgress.value * 100).toInt()}%",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        LinearProgressIndicator(
                            progress = { progressBarProgress.value.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = BrandPrimaryBlue,
                            trackColor = ElevatedSlate
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CapabilityCaption("GST Billing")
                            Text("•", fontSize = 10.sp, color = TextSubtle)
                            CapabilityCaption("Party Khata")
                            Text("•", fontSize = 10.sp, color = TextSubtle)
                            CapabilityCaption("Cloud Backup")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "digitalchopda.in • MSME Business Suite",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TextSubtle,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun CapabilityCaption(text: String) {
    Text(
        text = text,
        fontSize = 10.5.sp,
        fontWeight = FontWeight.SemiBold,
        color = TextMuted
    )
}
