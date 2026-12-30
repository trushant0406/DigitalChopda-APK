package com.digitalchopda.shared.presentation.onboarding

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.digitalchopda.shared.core.designsystem.BrandAccentSoft
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueBorder
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueLight
import com.digitalchopda.shared.core.designsystem.ChopdaBorder
import com.digitalchopda.shared.core.designsystem.ChopdaCanvas
import com.digitalchopda.shared.core.designsystem.ChopdaSurface
import com.digitalchopda.shared.core.designsystem.ChopdaSurfaceVariant
import com.digitalchopda.shared.core.designsystem.EmeraldJama
import com.digitalchopda.shared.core.designsystem.IconBlueBg
import com.digitalchopda.shared.core.designsystem.IconBlueInk
import com.digitalchopda.shared.core.designsystem.IconEmeraldBg
import com.digitalchopda.shared.core.designsystem.IconEmeraldInk
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextPrimary
import com.digitalchopda.shared.core.designsystem.TextSubtle
import com.digitalchopda.shared.core.designsystem.bouncyClick
import com.digitalchopda.shared.core.localization.AppLanguage
import com.digitalchopda.shared.core.localization.LanguageManager
import com.digitalchopda.shared.resources.Res
import com.digitalchopda.shared.resources.illus_billing_invoices
import com.digitalchopda.shared.resources.illus_kpi_collected
import com.digitalchopda.shared.resources.illus_scan_slip
import com.digitalchopda.shared.resources.illus_voice_hero
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import kotlin.math.abs

@Immutable
private data class OnboardingSlideCopy(
    val badge: String,
    val title: String,
    val subtitle: String
)

@Immutable
private data class OnboardingCopy(
    val skip: String,
    val next: String,
    val getStarted: String,
    val languageLabel: String,
    val slides: List<OnboardingSlideCopy>
)

private fun copyForLanguage(language: AppLanguage): OnboardingCopy = when (language) {
    AppLanguage.ENGLISH -> OnboardingCopy(
        skip = "Skip",
        next = "Next",
        getStarted = "GET STARTED",
        languageLabel = "Choose language",
        slides = listOf(
            OnboardingSlideCopy(
                badge = "GST & KHATA ERP",
                title = "Welcome to DigitalChopda",
                subtitle = "Smart digital ledger, GST billing & inventory built for Indian businesses."
            ),
            OnboardingSlideCopy(
                badge = "AI VOICE BILLING",
                title = "Voice Billing & Udhar Reminders",
                subtitle = "Speak naturally to create bills and send automated WhatsApp payment reminders."
            ),
            OnboardingSlideCopy(
                badge = "CLOUD BACKUP",
                title = "Business Reports & Auto Sync",
                subtitle = "GST reports, net profit insights & 100% automatic cloud backup across devices."
            )
        )
    )
    AppLanguage.HINDI -> OnboardingCopy(
        skip = "छोड़ें",
        next = "आगे",
        getStarted = "शुरू करें",
        languageLabel = "भाषा चुनें",
        slides = listOf(
            OnboardingSlideCopy(
                badge = "GST और खाताबही",
                title = "डिजिटल चोपड़ा में आपका स्वागत है",
                subtitle = "भारतीय व्यापारियों के लिए स्मार्ट डिजिटल बही-खाता, GST बिलिंग और इन्वेंटरी।"
            ),
            OnboardingSlideCopy(
                badge = "AI वॉइस बिलिंग",
                title = "वॉइस बिलिंग और उधार रिमाइंडर",
                subtitle = "बोलकर सेकंडों में बिल बनाएं और व्हाट्सएप से स्वचालित पेमेंट रिमाइंडर भेजें।"
            ),
            OnboardingSlideCopy(
                badge = "क्लाउड बैकअप",
                title = "व्यापार रिपोर्ट और ऑटो सिंक",
                subtitle = "GST रिपोर्ट, शुद्ध लाभ और सभी डिवाइस पर 100% स्वचालित क्लाउड बैकअप।"
            )
        )
    )
    AppLanguage.GUJARATI -> OnboardingCopy(
        skip = "છોડો",
        next = "આગળ",
        getStarted = "શરૂ કરો",
        languageLabel = "ભાષા પસંદ કરો",
        slides = listOf(
            OnboardingSlideCopy(
                badge = "GST અને ખાતાવહી",
                title = "ડિજિટલ ચોપડામાં સ્વાગત છે",
                subtitle = "ભારતીય વેપારીઓ માટે સ્માર્ટ ડિજિટલ ખાતાવહી, GST બિલિંગ અને ઇન્વેન્ટરી."
            ),
            OnboardingSlideCopy(
                badge = "AI વોઇસ બિલિંગ",
                title = "વોઇસ બિલિંગ અને ઉધાર રિમાઇન્ડર",
                subtitle = "બોલીને સેકન્ડોમાં બિલ બનાવો અને વોટ્સએપ પર આપોઆપ રિમાઇન્ડર મોકલો."
            ),
            OnboardingSlideCopy(
                badge = "ક્લાઉડ બેકઅપ",
                title = "બિઝનેસ રિપોર્ટ્સ અને ઓટો સિંક",
                subtitle = "GST રિપોર્ટ, ચોખ્ખો નફો અને દરેક ડિવાઇસ પર 100% ઓટોમેટિક ક્લાઉડ બેકઅપ."
            )
        )
    )
    AppLanguage.MARATHI -> OnboardingCopy(
        skip = "वगळा",
        next = "पुढे",
        getStarted = "सुरू करा",
        languageLabel = "भाषा निवडा",
        slides = listOf(
            OnboardingSlideCopy(
                badge = "GST आणि खातेवही",
                title = "डिजिटल चोपडामध्ये स्वागत आहे",
                subtitle = "भारतीय व्यवसायांसाठी स्मार्ट डिजिटल खातेवही, GST बिलिंग आणि इन्व्हेंटरी."
            ),
            OnboardingSlideCopy(
                badge = "AI व्हॉइस बिलिंग",
                title = "व्हॉइस बिलिंग व उधार रिमाइंडर",
                subtitle = "बोलून काही सेकंदात बिल तयार करा आणि व्हॉट्सॲपवर स्वयंचलित रिमाइंडर पाठवा."
            ),
            OnboardingSlideCopy(
                badge = "क्लाउड बॅकअप",
                title = "व्यवसाय रिपोर्ट्स आणि ऑटो सिंक",
                subtitle = "GST रिपोर्ट, निव्वळ नफा आणि सर्व डिव्हाइसवर 100% स्वयंचलित क्लाउड बॅकअप."
            )
        )
    )
}

@Composable
fun OnboardingScreen(
    languageManager: LanguageManager,
    onFinish: () -> Unit
) {
    val currentLanguage by languageManager.currentLanguage.collectAsStateWithLifecycle()
    val copy = remember(currentLanguage) { copyForLanguage(currentLanguage) }
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 3 })
    val scope = rememberCoroutineScope()
    val isLastPage = pagerState.currentPage == 2

    val pulseTransition = rememberInfiniteTransition(label = "onboardingPulse")
    val pulseProgress by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseProgress"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ChopdaCanvas)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        // Top Brand + Skip Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(BrandPrimaryBlue, BrandPrimaryBlueLight))
                        )
                )
                Text(
                    text = "DigitalChopda",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    letterSpacing = (-0.2).sp
                )
            }
            if (!isLastPage) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(ChopdaSurface)
                        .border(1.dp, ChopdaBorder, CircleShape)
                        .clickable { onFinish() }
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = copy.skip,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextMuted
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Swipeable 3-slide Pager
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) { page ->
            val pageOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
            val slide = copy.slides[page]
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                when (page) {
                    0 -> WelcomeHeroArt(pageOffset = pageOffset)
                    1 -> VoiceReminderHeroArt(pageOffset = pageOffset, pulseProgress = pulseProgress)
                    else -> ReportsSyncHeroArt(pageOffset = pageOffset, pulseProgress = pulseProgress)
                }

                Spacer(modifier = Modifier.height(22.dp))

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(BrandAccentSoft)
                        .border(1.dp, BrandPrimaryBlueBorder, CircleShape)
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = slide.badge,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.7.sp,
                        color = BrandPrimaryBlueInk
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = slide.title,
                    fontSize = 24.sp,
                    lineHeight = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    textAlign = TextAlign.Center,
                    letterSpacing = (-0.4).sp,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = slide.subtitle,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = TextMuted,
                    textAlign = TextAlign.Center,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Compact 2x2 Language Selector Pills (live translation)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = ChopdaSurface,
            border = BorderStroke(1.dp, ChopdaBorder),
            tonalElevation = 0.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = copy.languageLabel.uppercase(),
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.6.sp,
                    color = TextSubtle
                )
                val langRows = remember {
                    listOf(
                        listOf(AppLanguage.ENGLISH, AppLanguage.HINDI),
                        listOf(AppLanguage.GUJARATI, AppLanguage.MARATHI)
                    )
                }
                langRows.forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pair.forEach { lang ->
                            val selected = currentLanguage == lang
                            val bgColor by animateColorAsState(
                                targetValue = if (selected) BrandAccentSoft else ChopdaSurfaceVariant,
                                label = "langBg"
                            )
                            val borderColor by animateColorAsState(
                                targetValue = if (selected) BrandPrimaryBlue else ChopdaBorder,
                                label = "langBorder"
                            )
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .clip(CircleShape)
                                    .background(bgColor)
                                    .border(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = borderColor,
                                        shape = CircleShape
                                    )
                                    .clickable { languageManager.setLanguage(lang) }
                                    .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = lang.displayName,
                                    fontSize = 13.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) BrandPrimaryBlueInk else TextPrimary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Bottom Dock: Animated Expanding Dot Indicators + Primary CTA
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(3) { index ->
                    val active = pagerState.currentPage == index
                    val dotWidth by animateDpAsState(
                        targetValue = if (active) 26.dp else 7.dp,
                        animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
                        label = "onboardingDot"
                    )
                    val dotColor by animateColorAsState(
                        targetValue = if (active) BrandPrimaryBlue else ChopdaBorder,
                        label = "onboardingDotColor"
                    )
                    Box(
                        modifier = Modifier
                            .height(7.dp)
                            .width(dotWidth)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                }
            }

            Button(
                onClick = {
                    if (isLastPage) {
                        onFinish()
                    } else {
                        scope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    }
                },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrandPrimaryBlue,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 0.dp),
                modifier = Modifier.height(48.dp)
            ) {
                Text(
                    text = if (isLastPage) copy.getStarted else copy.next,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = if (isLastPage) 0.5.sp else 0.sp,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp)
                )
            }
        }
    }
}

@Composable
private fun WelcomeHeroArt(pageOffset: Float) {
    val clamped = abs(pageOffset).coerceIn(0f, 1f)
    Box(
        modifier = Modifier
            .size(238.dp)
            .graphicsLayer {
                translationX = pageOffset * -28f
                scaleX = 1f - clamped * 0.08f
                scaleY = 1f - clamped * 0.08f
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(204.dp)
                .clip(RoundedCornerShape(42.dp))
                .background(
                    Brush.radialGradient(
                        colors = listOf(IconBlueBg, BrandAccentSoft, ChopdaSurface)
                    )
                )
                .border(1.dp, BrandPrimaryBlueBorder, RoundedCornerShape(42.dp)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(Res.drawable.illus_billing_invoices),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(152.dp)
            )
        }

        // Floating glass pill: ₹ GST
        FloatingGlassPill(
            text = "₹ GST",
            bg = ChopdaSurface.copy(alpha = 0.94f),
            border = BrandPrimaryBlueBorder,
            textColor = BrandPrimaryBlueInk,
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = 2.dp, y = 18.dp)
                .graphicsLayer { translationX = pageOffset * -18f }
        )

        // Floating glass pill: Smart Khata
        FloatingGlassPill(
            text = "Smart Khata",
            bg = IconEmeraldBg.copy(alpha = 0.95f),
            border = EmeraldJama.copy(alpha = 0.35f),
            textColor = IconEmeraldInk,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = (-2).dp, y = (-18).dp)
                .graphicsLayer { translationX = pageOffset * 20f }
        )
    }
}

@Composable
private fun VoiceReminderHeroArt(
    pageOffset: Float,
    pulseProgress: Float
) {
    val ringColor = BrandPrimaryBlue
    Box(
        modifier = Modifier
            .size(238.dp)
            .graphicsLayer { translationX = pageOffset * -24f },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(228.dp)) {
            val c = Offset(size.width / 2f, size.height / 2f)
            val baseR = size.minDimension * 0.28f
            val r1 = baseR + pulseProgress * (size.minDimension * 0.20f)
            val p2 = (pulseProgress + 0.5f) % 1f
            val r2 = baseR + p2 * (size.minDimension * 0.20f)
            drawCircle(
                color = ringColor.copy(alpha = (1f - pulseProgress) * 0.28f),
                radius = r1,
                center = c,
                style = Stroke(width = 2.dp.toPx())
            )
            drawCircle(
                color = ringColor.copy(alpha = (1f - p2) * 0.24f),
                radius = r2,
                center = c,
                style = Stroke(width = 2.dp.toPx())
            )
        }

        Box(
            modifier = Modifier
                .size(164.dp)
                .clip(CircleShape)
                .background(BrandAccentSoft)
                .border(1.5.dp, BrandPrimaryBlueBorder, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(Res.drawable.illus_voice_hero),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(126.dp)
            )
        }

        // Mini tilted Scan Slip card
        Surface(
            modifier = Modifier
                .size(66.dp)
                .align(Alignment.BottomStart)
                .offset(x = 8.dp, y = (-14).dp)
                .graphicsLayer { rotationZ = -9f }
                .shadow(6.dp, RoundedCornerShape(16.dp), spotColor = Color(0x220F172A)),
            shape = RoundedCornerShape(16.dp),
            color = ChopdaSurface,
            border = BorderStroke(1.dp, ChopdaBorder)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(6.dp)) {
                Image(
                    painter = painterResource(Res.drawable.illus_scan_slip),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(50.dp)
                )
            }
        }

        // Floating emerald Remind Sent pill
        Surface(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-2).dp, y = 20.dp),
            shape = CircleShape,
            color = IconEmeraldBg,
            border = BorderStroke(1.dp, EmeraldJama.copy(alpha = 0.35f)),
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = IconEmeraldInk,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = "Remind Sent",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = IconEmeraldInk
                )
            }
        }
    }
}

@Composable
private fun ReportsSyncHeroArt(
    pageOffset: Float,
    pulseProgress: Float
) {
    val barBlue = BrandPrimaryBlue
    val barLight = BrandPrimaryBlueLight
    val barGreen = EmeraldJama
    val softBlue = IconBlueBg
    Box(
        modifier = Modifier
            .size(238.dp)
            .graphicsLayer { translationX = pageOffset * -24f },
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.size(204.dp),
            shape = RoundedCornerShape(36.dp),
            color = ChopdaSurface,
            border = BorderStroke(1.dp, BrandPrimaryBlueBorder),
            shadowElevation = 0.dp
        ) {
            Box(modifier = Modifier.fillMaxSize().padding(18.dp)) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 18.dp, bottom = 8.dp)
                ) {
                    val heights = listOf(0.32f, 0.50f, 0.44f, 0.70f, 0.88f)
                    val gap = 10.dp.toPx()
                    val barW = (size.width - gap * (heights.size - 1)) / heights.size
                    val baseY = size.height
                    val linePath = Path()
                    heights.forEachIndexed { idx, frac ->
                        val h = size.height * frac
                        val x = idx * (barW + gap)
                        val y = baseY - h
                        // Soft 3D backing bar
                        drawRoundRect(
                            color = softBlue,
                            topLeft = Offset(x + 3.dp.toPx(), y - 3.dp.toPx()),
                            size = Size(barW, h),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        )
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                colors = if (idx == heights.lastIndex) {
                                    listOf(barGreen, barBlue)
                                } else {
                                    listOf(barLight, barBlue)
                                },
                                startY = y,
                                endY = baseY
                            ),
                            topLeft = Offset(x, y),
                            size = Size(barW, h),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        )
                        val pt = Offset(x + barW / 2f, y - 8.dp.toPx())
                        if (idx == 0) linePath.moveTo(pt.x, pt.y) else linePath.lineTo(pt.x, pt.y)
                    }
                    drawPath(
                        path = linePath,
                        color = barGreen,
                        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                Image(
                    painter = painterResource(Res.drawable.illus_kpi_collected),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(54.dp)
                        .align(Alignment.TopStart)
                )
            }
        }

        // Animated Cloud Sync pill
        Surface(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-2).dp, y = 16.dp)
                .graphicsLayer {
                    translationY = (0.5f - abs(pulseProgress - 0.5f)) * -6f
                },
            shape = CircleShape,
            color = IconBlueBg,
            border = BorderStroke(1.dp, BrandPrimaryBlueBorder),
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CloudDone,
                    contentDescription = null,
                    tint = IconBlueInk,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "Auto Sync",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = IconBlueInk
                )
            }
        }
    }
}

@Composable
private fun FloatingGlassPill(
    text: String,
    bg: Color,
    border: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = bg,
        border = BorderStroke(1.dp, border),
        shadowElevation = 3.dp
    ) {
        Text(
            text = text,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = textColor,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}
