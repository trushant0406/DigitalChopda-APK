package com.digitalchopda.shared.presentation.auth

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import com.digitalchopda.shared.core.designsystem.ChopdaThemeTogglePill
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.digitalchopda.shared.core.designsystem.BentoBlueInk
import com.digitalchopda.shared.core.designsystem.BentoBlueTint
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueBorder
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk
import com.digitalchopda.shared.core.designsystem.ChopdaBorder
import com.digitalchopda.shared.core.designsystem.ChopdaCanvas
import com.digitalchopda.shared.core.designsystem.ChopdaCard
import com.digitalchopda.shared.core.designsystem.ChopdaPrimaryButton
import com.digitalchopda.shared.core.designsystem.ChopdaStatusChip
import com.digitalchopda.shared.core.designsystem.ChopdaSurface
import com.digitalchopda.shared.core.designsystem.ChopdaTone
import com.digitalchopda.shared.core.designsystem.GridMeshBackground
import com.digitalchopda.shared.core.designsystem.HeroRoyalEnd
import com.digitalchopda.shared.core.designsystem.HeroRoyalStart
import com.digitalchopda.shared.core.designsystem.RubyUdharInk
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextPrimary
import com.digitalchopda.shared.core.designsystem.TextSubtle
import com.digitalchopda.shared.core.designsystem.ThemeManager
import com.digitalchopda.shared.core.designsystem.bouncyClick
import com.digitalchopda.shared.ChopdaAppContainer
import com.digitalchopda.shared.LocalChopdaContainer
import com.digitalchopda.shared.platformLog
import com.digitalchopda.shared.core.localization.LanguageManager
import com.digitalchopda.shared.core.localization.LocalAppStrings

@Composable
fun BiometricLockScreen(
    languageManager: LanguageManager,
    container: ChopdaAppContainer = LocalChopdaContainer.current,
    onAuthSuccess: () -> Unit,
    onSignOut: (() -> Unit)? = null
) {
    val strings = LocalAppStrings.current
    val currentLang by languageManager.currentLanguage.collectAsStateWithLifecycle()
    val isDark = ThemeManager.shouldUseDarkTheme(isSystemInDarkTheme())

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    fun triggerAuth() {
        if (container.biometricAuthenticator.isAvailable()) {
            try {
                container.biometricAuthenticator.authenticate(
                    title = strings.biometricPromptTitle,
                    subtitle = strings.biometricPromptSubtitle
                ) { success ->
                    if (success) {
                        container.isSessionAuthenticated = true
                        onAuthSuccess()
                    } else {
                        container.feedbackDriver.showToast("Biometric verification cancelled or failed", isError = true)
                    }
                }
            } catch (e: Exception) {
                platformLog("E", "BiometricLockScreen", "Error triggering biometric auth: ${e.message}")
                container.feedbackDriver.showToast("Security verification failed. Please try again.", isError = true)
            }
        } else {
            container.feedbackDriver.showToast("No screen lock / biometric enrolled. Unlock via Android Security or Sign Out.", isError = true)
        }
    }

    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(300L)
        triggerAuth()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ChopdaCanvas)
    ) {
        GridMeshBackground(modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Utility Row (Theme + Language)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ChopdaStatusChip(
                    text = strings.biometricLockedHeader,
                    tone = ChopdaTone.INFO,
                    leadingDot = true
                )

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ChopdaThemeTogglePill(
                        isDark = isDark,
                        onToggle = { ThemeManager.toggleLightDark(isDark) }
                    )

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(ChopdaSurface)
                            .border(1.dp, ChopdaBorder, RoundedCornerShape(14.dp))
                            .bouncyClick {
                                languageManager.cycleNextLanguage()
                            }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Language,
                                contentDescription = null,
                                tint = BrandPrimaryBlueInk,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = currentLang.nativeName,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = BrandPrimaryBlueInk,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }

            // Center Bento Lock Card
            ChopdaCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .shadow(
                        elevation = if (isDark) 0.dp else 10.dp,
                        shape = RoundedCornerShape(24.dp),
                        spotColor = BrandPrimaryBlue.copy(alpha = 0.14f)
                    ),
                cornerRadius = 24.dp,
                borderColor = ChopdaBorder,
                backgroundColor = ChopdaSurface,
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 28.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(152.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(148.dp)
                                .scale(pulseScale)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            BrandPrimaryBlue.copy(alpha = if (isDark) 0.24f else 0.16f),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )

                        Box(
                            modifier = Modifier
                                .size(108.dp)
                                .clip(CircleShape)
                                .background(BentoBlueTint)
                                .border(1.2.dp, BrandPrimaryBlueBorder, CircleShape)
                        )

                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .shadow(
                                    elevation = if (isDark) 0.dp else 10.dp,
                                    shape = CircleShape,
                                    spotColor = BrandPrimaryBlue.copy(alpha = 0.35f)
                                )
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(HeroRoyalStart, HeroRoyalEnd)
                                    )
                                )
                                .bouncyClick { triggerAuth() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Fingerprint,
                                contentDescription = "Biometric Unlock",
                                tint = Color.White,
                                modifier = Modifier.size(44.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "DIGITAL",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Black,
                                color = TextPrimary,
                                letterSpacing = 1.sp
                            )
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "CHOPDA",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Black,
                                color = BentoBlueInk,
                                letterSpacing = 1.sp
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = strings.biometricLockedSubheader,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = TextMuted,
                            textAlign = TextAlign.Center,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    ChopdaPrimaryButton(
                        text = strings.biometricUnlockBtn,
                        icon = Icons.Default.Lock,
                        onClick = { triggerAuth() }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Quick escape actions
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { triggerAuth() }) {
                            Text(
                                text = "Use Device PIN / Password",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = BrandPrimaryBlueInk,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                )
                            )
                        }

                        if (onSignOut != null) {
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .clip(CircleShape)
                                    .background(ChopdaBorder)
                            )
                            TextButton(onClick = onSignOut) {
                                Text(
                                    text = "Sign Out",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = RubyUdharInk,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.5.sp
                                    )
                                )
                            }
                        }
                    }
                }
            }

            Text(
                text = "digitalchopda.in • Protected Business Access",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = TextSubtle,
                    fontSize = 11.sp
                )
            )
        }
    }
}
