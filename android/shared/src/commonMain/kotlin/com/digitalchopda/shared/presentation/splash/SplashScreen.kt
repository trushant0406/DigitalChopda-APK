package com.digitalchopda.shared.presentation.splash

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
import com.digitalchopda.shared.core.designsystem.ChopdaThemeTogglePill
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import com.digitalchopda.shared.currentEpochMillis
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.digitalchopda.shared.core.designsystem.BentoBlueInk
import com.digitalchopda.shared.core.designsystem.BentoBlueTint
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueBorder
import com.digitalchopda.shared.core.designsystem.ChopdaCanvas
import com.digitalchopda.shared.core.designsystem.ChopdaSurface
import com.digitalchopda.shared.core.designsystem.ChopdaSurfaceVariant
import com.digitalchopda.shared.core.designsystem.DigitalChopdaLogoMark
import com.digitalchopda.shared.core.designsystem.GridMeshBackground
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextPrimary
import com.digitalchopda.shared.core.designsystem.TextSubtle
import com.digitalchopda.shared.core.designsystem.ThemeManager
import com.digitalchopda.shared.core.designsystem.resolveChopdaToneStyle
import com.digitalchopda.shared.core.localization.AppLanguage
import com.digitalchopda.shared.core.localization.LanguageManager
import com.digitalchopda.shared.core.localization.LocalAppStrings
import com.digitalchopda.shared.data.repository.AuthRepository
import com.digitalchopda.shared.data.repository.CompanyRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Enterprise FinTech Splash Screen aligned cleanly with the Dashboard Bento White & Blue / True Dark OLED design system.
 */
@Composable
fun SplashScreen(
    isLoggedIn: Boolean,
    languageManager: LanguageManager,
    companyRepository: CompanyRepository? = null,
    authRepository: AuthRepository? = null,
    onWarmupSync: (suspend (Long) -> Unit)? = null,
    onNavigateNext: (isLoggedIn: Boolean) -> Unit
) {
    val haptic = LocalHapticFeedback.current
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
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            } catch (_: Exception) {}

            scope.launch {
                exitAlpha.animateTo(0f, tween(160))
                onNavigateNext(finalLoggedInState)
            }
        }
    }

    LaunchedEffect(Unit) {
        val splashStartMs = currentEpochMillis()
        val startupInit = async(Dispatchers.Default) {
            val company = try {
                companyRepository?.getActiveCompany()
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                com.digitalchopda.shared.platformLog("w", "SplashScreen", "Failed to load active company on startup: ${e.message}")
                null
            }
            val loggedIn = try {
                if (authRepository != null) {
                    authRepository.ensureFreshSession()
                    authRepository.isUserLoggedIn()
                } else {
                    isLoggedIn
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                com.digitalchopda.shared.platformLog("w", "SplashScreen", "Failed to refresh session on startup: ${e.message}")
                isLoggedIn
            }
            Pair(company?.id ?: 0L, loggedIn)
        }

        launch { entryAlpha.animateTo(1f, tween(220, easing = LinearOutSlowInEasing)) }
        launch {
            emblemScale.animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow)
            )
        }
        launch { titleAlpha.animateTo(1f, tween(240)) }
        launch { titleSlide.animateTo(0f, tween(240, easing = FastOutSlowInEasing)) }

        val (activeCompanyId, finalLoggedInState) = startupInit.await()
        val warmupJob = if (finalLoggedInState && activeCompanyId > 0L && onWarmupSync != null) {
            async(Dispatchers.Default) {
                try {
                    onWarmupSync(activeCompanyId)
                } catch (_: Exception) {}
            }
        } else null

        if (!finalLoggedInState) {
            currentStatusIndex = 1
            progressBarProgress.animateTo(0.75f, tween(260, easing = FastOutSlowInEasing))
        }
        currentStatusIndex = 2
        progressBarProgress.animateTo(1f, tween(220, easing = FastOutSlowInEasing))

        val elapsedBeforeWait = com.digitalchopda.shared.currentEpochMillis() - splashStartMs
        val remainingMs = (1000L - elapsedBeforeWait).coerceAtLeast(0L)
        if (warmupJob != null && remainingMs > 0L) {
            withTimeoutOrNull(remainingMs) {
                warmupJob.await()
            }
        }
        val totalElapsed = com.digitalchopda.shared.currentEpochMillis() - splashStartMs
        val finalDelay = (1000L - totalElapsed).coerceAtLeast(0L)
        if (finalDelay > 0L) {
            delay(finalDelay)
        }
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
            .background(ChopdaCanvas)
            .graphicsLayer { alpha = exitAlpha.value }
    ) {
        GridMeshBackground(modifier = Modifier.fillMaxSize())

        // Restrained top radial depth wash matching Dashboard canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width * 0.5f, size.height * 0.34f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        BrandPrimaryBlue.copy(alpha = if (isDark) 0.18f else 0.10f),
                        BentoBlueTint.copy(alpha = if (isDark) 0.18f else 0.42f),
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
                .padding(horizontal = 24.dp, vertical = 28.dp)
                .graphicsLayer { alpha = entryAlpha.value }
        ) {
            // Top Spacer for balanced optical centering
            Spacer(modifier = Modifier.height(24.dp))

            // Center Brand Identity Block (Minimalist Aura + Squircle Emblem + Wordmark)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(vertical = 12.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    // Subtle outer concentric ring
                    Box(
                        modifier = Modifier
                            .size(128.dp)
                            .graphicsLayer {
                                scaleX = haloPulse
                                scaleY = haloPulse
                            }
                            .clip(CircleShape)
                            .background(BentoBlueTint.copy(alpha = if (isDark) 0.55f else 0.75f))
                            .border(
                                1.dp,
                                BrandPrimaryBlueBorder.copy(alpha = if (isDark) 0.65f else 0.85f),
                                CircleShape
                            )
                    )

                    Box(
                        modifier = Modifier
                            .size(94.dp)
                            .graphicsLayer {
                                scaleX = emblemScale.value
                                scaleY = emblemScale.value
                            }
                            .shadow(
                                elevation = if (isDark) 0.dp else 14.dp,
                                shape = RoundedCornerShape(26.dp),
                                spotColor = BrandPrimaryBlue.copy(alpha = 0.28f)
                            )
                            .clip(RoundedCornerShape(26.dp))
                            .background(ChopdaSurface)
                            .border(1.dp, BrandPrimaryBlueBorder, RoundedCornerShape(26.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        DigitalChopdaLogoMark(
                            size = 58.dp,
                            animated = true,
                            showGlow = false
                        )
                    }
                }

                Spacer(modifier = Modifier.height(26.dp))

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
                                letterSpacing = 1.4.sp,
                                fontSize = 27.sp
                            )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "CHOPDA",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.Black,
                                color = BentoBlueInk,
                                letterSpacing = 1.4.sp,
                                fontSize = 27.sp
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(BentoBlueTint)
                            .border(1.dp, BrandPrimaryBlueBorder, RoundedCornerShape(20.dp))
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "GST BILLING  •  KHATA  •  INVENTORY",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = BentoBlueInk,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                letterSpacing = 0.8.sp
                            )
                        )
                    }
                }
            }

            // Minimalist Bottom Progress & Brand Signature
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                AnimatedContent(
                    targetState = currentStatusIndex,
                    transitionSpec = { fadeIn(tween(140)) togetherWith fadeOut(tween(100)) },
                    label = "splashStep"
                ) { idx ->
                    Text(
                        text = statusTexts.getOrElse(idx) { strings.splashStepReady },
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = TextMuted,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp
                        ),
                        maxLines = 1
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                LinearProgressIndicator(
                    progress = { progressBarProgress.value.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .width(152.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = BrandPrimaryBlue,
                    trackColor = ChopdaSurfaceVariant
                )

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "digitalchopda.in",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TextSubtle,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.5.sp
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
