package com.digitalchopda.shared.core.designsystem

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Remove
import androidx.compose.ui.window.DialogProperties
import androidx.compose.runtime.DisposableEffect
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Send
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.digitalchopda.shared.core.localization.LocalAppStrings

/**
 * Universal bottom-bar clearance & spacing tokens shared across all 5 main tabs.
 */
object ChopdaLayoutTokens {
    val TabListBottomPadding = 20.dp
    val FabListBottomPadding = 88.dp

    @Composable
    fun nestedTabScaffoldInsets(): WindowInsets =
        WindowInsets.statusBars.only(WindowInsetsSides.Top)
}

/**
 * Standard Midnight Card Surface with 16dp rounded corners & subtle 1dp border stroke
 */
@Composable
fun ChopdaCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 16.dp,
    borderColor: Color = BorderStrokeDark,
    backgroundColor: Color = MidnightCardSurface,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(cornerRadius))
            .border(1.dp, borderColor, RoundedCornerShape(cornerRadius)),
        color = backgroundColor,
        shape = RoundedCornerShape(cornerRadius)
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

/**
 * 🛸 Unified Sovereign Chopda Modal Dialog
 *
 * Ensures:
 * 1. Consistent width (defaults to 94% screen width)
 * 2. Context-dependent dynamic height (wrapContentHeight with max height constraint)
 * 3. Soft-keyboard avoidance (imePadding + optional verticalScroll)
 * 4. Enterprise White-and-Blue design (Rounded 20.dp, 12.dp elevation shadow, BorderStrokeDark)
 * 5. Cohesive Header (optional icon, title, subtitle, close 'X' icon)
 * 6. Ergonomic Bottom-Sheet Presentation Mode (isBottomSheet = true)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChopdaModalDialog(
    onDismissRequest: () -> Unit,
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    iconTint: Color = BrandPrimaryBlue,
    widthFraction: Float = 0.94f,
    maxHeightFraction: Float = 0.88f,
    showCloseButton: Boolean = true,
    scrollable: Boolean = true,
    isBottomSheet: Boolean = false,
    buttons: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    if (isBottomSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

        ModalBottomSheet(
            onDismissRequest = onDismissRequest,
            sheetState = sheetState,
            containerColor = MidnightCardSurface,
            scrimColor = ModalScrimColor,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            dragHandle = null
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
            ) {
                val maxSheetHeight = maxHeight * maxHeightFraction
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = maxSheetHeight)
                        .padding(horizontal = 20.dp)
                        .padding(top = 8.dp, bottom = 12.dp)
                ) {
                // Ergonomic Top Drag Handle
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(38.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(BorderStrokeDark)
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Standardized Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (icon != null) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(iconTint.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = iconTint,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    fontSize = 17.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (!subtitle.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = TextMuted,
                                        fontSize = 12.sp
                                    ),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    if (showCloseButton) {
                        IconButton(
                            onClick = onDismissRequest,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = TextMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Body Content (scrollable if enabled, otherwise tightly wrapped)
                if (scrollable) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        content = content
                    )
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        content = content
                    )
                }

                // Pinned Action Buttons Row (Always visible, never scrolled away)
                if (buttons != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = BorderStrokeDark, thickness = 0.8.dp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(modifier = Modifier.fillMaxWidth()) {
                        buttons()
                    }
                }
            }
            }
        }
    } else {
        Dialog(
            onDismissRequest = onDismissRequest,
            properties = DialogProperties(
                usePlatformDefaultWidth = false
            )
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding()
                    .imePadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                val maxDialogHeight = maxHeight * maxHeightFraction
                Surface(
                    modifier = Modifier
                        .fillMaxWidth(widthFraction)
                        .heightIn(max = maxDialogHeight)
                        .shadow(12.dp, RoundedCornerShape(20.dp), spotColor = Color(0x30000000))
                        .clip(RoundedCornerShape(20.dp))
                        .border(1.dp, BorderStrokeDark, RoundedCornerShape(20.dp)),
                    color = MidnightCardSurface,
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        // Standardized Header Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f, fill = false),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (icon != null) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(iconTint.copy(alpha = 0.12f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            tint = iconTint,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                }
                                Column {
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary,
                                            fontSize = 17.sp
                                        )
                                    )
                                    if (!subtitle.isNullOrBlank()) {
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = subtitle,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = TextMuted,
                                                fontSize = 12.sp
                                            )
                                        )
                                    }
                                }
                            }

                            if (showCloseButton) {
                                IconButton(
                                    onClick = onDismissRequest,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Close",
                                        tint = TextMuted,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Body Content
                        if (scrollable) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f, fill = false)
                                    .verticalScroll(rememberScrollState()),
                                content = content
                            )
                        } else {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                content = content
                            )
                        }

                        // Pinned Action Buttons Row
                        if (buttons != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = BorderStrokeDark, thickness = 0.8.dp)
                            Spacer(modifier = Modifier.height(10.dp))
                            Box(modifier = Modifier.fillMaxWidth()) {
                                buttons()
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * High-impact Glowing Card for Today's Overview & Key Metrics
 */
@Composable
fun GlowingSummaryCard(
    title: String,
    primaryValue: String,
    badgeText: String? = null,
    badgeColor: Color = SuccessGreen,
    badgeBgColor: Color = SuccessGreenBg,
    subMetrics: List<Pair<String, String>> = emptyList(),
    modifier: Modifier = Modifier,
    glowColor: Color = CoralPrimary
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 2.dp,
                shape = RoundedCornerShape(16.dp),
                spotColor = Color(0x10000000),
                ambientColor = Color(0x08000000)
            )
            .clip(RoundedCornerShape(16.dp))
            .background(MidnightCardSurface)
            .border(1.dp, BorderStrokeDark, RoundedCornerShape(16.dp))
            .padding(18.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title.uppercase(),
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = TextMuted,
                        letterSpacing = 1.2.sp
                    )
                )
                if (badgeText != null) {
                    StatusPill(
                        text = badgeText,
                        textColor = badgeColor,
                        backgroundColor = badgeBgColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = primaryValue,
                style = MaterialTheme.typography.displayMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = TextWhite
                )
            )

            if (subMetrics.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    subMetrics.forEach { (label, value) ->
                        Column {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(color = TextSubtle)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = value,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextWhite
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════════════════
// 🌟 CANONICAL ENTERPRISE DESIGN SYSTEM PRIMITIVES (Phase 1)
// ════════════════════════════════════════════════════════════════════════════

enum class ChopdaTone {
    NEUTRAL,
    INFO,
    INDIGO,
    PURPLE,
    SUCCESS,
    WARNING,
    DANGER
}

data class ChopdaBadgeStyle(
    val background: Color,
    val border: Color,
    val text: Color
)

@Composable
fun resolveChopdaToneStyle(tone: ChopdaTone): ChopdaBadgeStyle {
    return when (tone) {
        ChopdaTone.NEUTRAL -> ChopdaBadgeStyle(
            background = ElevatedSlate,
            border = BorderStrokeDark,
            text = TextMuted
        )
        ChopdaTone.INFO -> ChopdaBadgeStyle(
            background = BrandAccentSoft,
            border = BrandPrimaryBlueBorder,
            text = BrandPrimaryBlueInk
        )
        ChopdaTone.INDIGO -> ChopdaBadgeStyle(
            background = AccentIndigoBg,
            border = AccentIndigoBorder,
            text = AccentIndigoInk
        )
        ChopdaTone.PURPLE -> ChopdaBadgeStyle(
            background = AccentPurpleBg,
            border = AccentPurpleBorder,
            text = AccentPurpleInk
        )
        ChopdaTone.SUCCESS -> ChopdaBadgeStyle(
            background = EmeraldJamaBg,
            border = EmeraldJamaBorder,
            text = EmeraldJamaInk
        )
        ChopdaTone.WARNING -> ChopdaBadgeStyle(
            background = WarningAmberBg,
            border = WarningAmberBorder,
            text = WarningAmberInk
        )
        ChopdaTone.DANGER -> ChopdaBadgeStyle(
            background = RubyUdharBg,
            border = RubyUdharBorder,
            text = RubyUdharInk
        )
    }
}

/**
 * Adaptive enterprise status chip guaranteed crisp in both Light SaaS and True OLED Dark modes.
 */
@Composable
fun ChopdaStatusChip(
    text: String,
    tone: ChopdaTone = ChopdaTone.NEUTRAL,
    modifier: Modifier = Modifier,
    leadingDot: Boolean = false,
    compact: Boolean = false,
    fontSize: TextUnit = if (compact) 10.sp else 10.5.sp
) {
    val style = resolveChopdaToneStyle(tone)
    val radius = if (compact) 6.dp else 8.dp
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(radius))
            .background(style.background)
            .border(0.8.dp, style.border, RoundedCornerShape(radius))
            .padding(horizontal = if (compact) 6.dp else 8.dp, vertical = if (compact) 2.5.dp else 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (leadingDot) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(style.text)
            )
            Spacer(modifier = Modifier.width(5.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                color = style.text,
                fontWeight = FontWeight.Bold,
                fontSize = fontSize
            ),
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Canonical Primary CTA Button (50.dp height, 12.dp radius, single Brand Blue gradient).
 */
@Composable
fun ChopdaPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    icon: ImageVector? = null,
    trailingArrow: Boolean = false
) {
    val haptic = LocalHapticFeedback.current
    Button(
        onClick = {
            try {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            } catch (_: Exception) {}
            onClick()
        },
        enabled = enabled && !isLoading,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = ElevatedSlate
        ),
        contentPadding = PaddingValues(),
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .shadow(
                elevation = if (enabled && !isLoading) 4.dp else 0.dp,
                shape = RoundedCornerShape(12.dp),
                spotColor = BrandPrimaryBlue.copy(alpha = 0.35f)
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (enabled && !isLoading) BrandPrimaryGradient
                    else Brush.linearGradient(listOf(ElevatedSlate, ElevatedSlate))
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = Color.White,
                    strokeWidth = 2.2.dp
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    if (icon != null) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (enabled) Color.White else TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = text,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (enabled) Color.White else TextMuted,
                            fontSize = 14.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (trailingArrow) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = if (enabled) Color.White else TextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Canonical Secondary Tonal Button (46.dp height, 12.dp radius, adaptive tonal surface + 1.dp border).
 */
@Composable
fun ChopdaSecondaryTonalButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tone: ChopdaTone = ChopdaTone.NEUTRAL,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    height: Dp = 46.dp
) {
    val style = resolveChopdaToneStyle(tone)
    val contentTint = if (tone == ChopdaTone.NEUTRAL) TextPrimary else style.text
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, style.border),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = style.background,
            contentColor = contentTint
        ),
        contentPadding = PaddingValues(horizontal = 14.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentTint,
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.SemiBold,
                color = contentTint,
                fontSize = 13.sp
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Canonical Danger Button for Delete, Void, and Log Out confirmations.
 */
@Composable
fun ChopdaDangerButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    filled: Boolean = true,
    enabled: Boolean = true,
    icon: ImageVector? = null
) {
    val containerColor = if (filled) RubyUdhar else RubyUdharBg
    val contentColor = if (filled) Color.White else RubyUdharInk
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        border = if (filled) null else BorderStroke(1.dp, RubyUdharBorder),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                color = contentColor,
                fontSize = 14.sp
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Canonical Solid Primary/Semantic Modal Action Button (48.dp height, 12.dp radius, crisp white ink).
 */
@Composable
fun ChopdaModalPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = BrandPrimaryBlue,
    enabled: Boolean = true,
    isLoading: Boolean = false
) {
    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = Color.White,
            disabledContainerColor = containerColor.copy(alpha = 0.45f),
            disabledContentColor = Color.White.copy(alpha = 0.85f)
        ),
        modifier = modifier.height(48.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = Color.White,
                strokeWidth = 2.dp,
                modifier = Modifier.size(18.dp)
            )
        } else {
            Text(
                text = text,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Canonical Secondary Outlined Modal Action Button (48.dp height, 12.dp radius, adaptive border & muted ink).
 */
@Composable
fun ChopdaModalSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentColor: Color = TextMuted
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, BorderStrokeDark),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = contentColor
        ),
        modifier = modifier.height(48.dp)
    ) {
        Text(
            text = text,
            fontWeight = FontWeight.SemiBold,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

data class ChopdaTabOption(
    val key: String,
    val label: String,
    val badgeText: String? = null
)

/**
 * Unified Segmented Control (`BrandPrimaryBlue` active pill with crisp white ink across Light & Dark).
 */
@Composable
fun ChopdaSegmentedControl(
    options: List<ChopdaTabOption>,
    selectedKey: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(ElevatedSlate)
            .border(1.dp, BorderStrokeDark, RoundedCornerShape(12.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEach { option ->
            val isSelected = option.key == selectedKey
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(if (isSelected) BrandPrimaryBlue else Color.Transparent)
                    .clickable { onSelect(option.key) },
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 6.dp)
                ) {
                    Text(
                        text = option.label,
                        color = if (isSelected) Color.White else TextMuted,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!option.badgeText.isNullOrBlank()) {
                        Spacer(modifier = Modifier.width(5.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(5.dp))
                                .background(
                                    if (isSelected) Color.White.copy(alpha = 0.22f)
                                    else EmeraldJamaBg
                                )
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = option.badgeText,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isSelected) Color.White else EmeraldJamaInk
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Canonical OutlinedTextField colors for all DigitalChopda screens and popup modals.
 */
@Composable
fun chopdaOutlinedFieldColors(accentColor: Color = BrandPrimaryBlue) = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = accentColor,
    unfocusedBorderColor = BorderStrokeDark,
    errorBorderColor = RubyUdhar,
    focusedContainerColor = MidnightCardSurface,
    unfocusedContainerColor = ElevatedSlate.copy(alpha = 0.45f),
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    disabledTextColor = TextMuted,
    focusedLabelColor = if (accentColor == BrandPrimaryBlue) BrandPrimaryBlueInk else accentColor,
    unfocusedLabelColor = TextMuted,
    focusedPlaceholderColor = TextSubtle,
    unfocusedPlaceholderColor = TextSubtle,
    cursorColor = accentColor
)

/**
 * Unified Enterprise Outlined Input with guaranteed Light + True OLED Dark legibility.
 */
@Composable
fun ChopdaOutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String? = null,
    placeholder: String? = null,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    prefix: (@Composable () -> Unit)? = null,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else 4,
    enabled: Boolean = true,
    isError: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = label?.let { { Text(it, fontSize = 12.sp) } },
        placeholder = placeholder?.let { { Text(it, fontSize = 12.sp, color = TextSubtle) } },
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        prefix = prefix,
        singleLine = singleLine,
        maxLines = maxLines,
        enabled = enabled,
        isError = isError,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.fillMaxWidth(),
        colors = chopdaOutlinedFieldColors()
    )
}

/**
 * Unified Confirmation Dialog replacing raw Material AlertDialog instances.
 */
@Composable
fun ChopdaConfirmDialog(
    onDismissRequest: () -> Unit,
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    cancelText: String = "Cancel",
    icon: ImageVector = Icons.Default.Warning,
    isDanger: Boolean = false
) {
    ChopdaModalDialog(
        onDismissRequest = onDismissRequest,
        title = title,
        icon = icon,
        iconTint = if (isDanger) RubyUdhar else BrandPrimaryBlue,
        widthFraction = 0.92f,
        maxHeightFraction = 0.55f,
        scrollable = false,
        buttons = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ChopdaSecondaryTonalButton(
                    text = cancelText,
                    onClick = onDismissRequest,
                    modifier = Modifier.weight(1f)
                )
                if (isDanger) {
                    ChopdaDangerButton(
                        text = confirmText,
                        onClick = onConfirm,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    ChopdaPrimaryButton(
                        text = confirmText,
                        onClick = onConfirm,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = TextMuted,
                lineHeight = 20.sp
            )
        )
    }
}

/**
 * Calm exception-only connectivity strip shown below headers strictly when offline.
 */
@Composable
fun ChopdaOfflineBanner(
    visible: Boolean,
    pendingCount: Int = 0,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(visible = visible) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(WarningAmberBg)
                .border(1.dp, WarningAmberBorder, RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = WarningAmberInk,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (pendingCount > 0) {
                    "Offline mode • Changes saved safely on this device"
                } else {
                    "Offline mode • Working with saved device data"
                },
                style = MaterialTheme.typography.labelSmall.copy(
                    color = WarningAmberInk,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.5.sp
                ),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/**
 * Compact header theme switcher pill using vector-drawn Sun / Crescent glyph (zero extended-icon bloat).
 */
@Composable
fun ChopdaThemeTogglePill(
    isDark: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MidnightCardSurface)
            .border(1.dp, BorderStrokeDark, RoundedCornerShape(14.dp))
            .clickable { onToggle() }
            .padding(horizontal = 9.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        androidx.compose.foundation.Canvas(modifier = Modifier.size(13.dp)) {
            val r = size.minDimension / 2f
            val c = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
            val tint = BrandPrimaryBlueInk
            if (isDark) {
                drawCircle(color = tint, radius = r * 0.48f, center = c)
                for (deg in 0 until 360 step 45) {
                    val rad = deg.toDouble() * kotlin.math.PI / 180.0
                    val cos = kotlin.math.cos(rad).toFloat()
                    val sin = kotlin.math.sin(rad).toFloat()
                    drawLine(
                        color = tint,
                        start = androidx.compose.ui.geometry.Offset(c.x + cos * r * 0.68f, c.y + sin * r * 0.68f),
                        end = androidx.compose.ui.geometry.Offset(c.x + cos * r * 0.96f, c.y + sin * r * 0.96f),
                        strokeWidth = 1.4.dp.toPx(),
                        cap = androidx.compose.ui.graphics.StrokeCap.Round
                    )
                }
            } else {
                drawCircle(
                    color = tint,
                    radius = r * 0.66f,
                    center = c,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.6.dp.toPx())
                )
                drawCircle(
                    color = tint,
                    radius = r * 0.32f,
                    center = androidx.compose.ui.geometry.Offset(c.x + r * 0.22f, c.y - r * 0.14f)
                )
            }
        }
        Text(
            text = if (isDark) "Light" else "Dark",
            style = MaterialTheme.typography.labelSmall.copy(
                color = BrandPrimaryBlueInk,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp
            )
        )
    }
}

@Composable
@Deprecated("Use ChopdaPrimaryButton instead", ReplaceWith("ChopdaPrimaryButton(text, onClick, modifier, enabled, isLoading, icon)"))
fun CoralGradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    icon: ImageVector? = null
) {
    ChopdaPrimaryButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        isLoading = isLoading,
        icon = icon
    )
}

/**
 * 🌟 Actionable Empty State Card with 1-tap primary action
 */
@Composable
fun EmptyStateCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .border(1.dp, BorderStrokeDark, RoundedCornerShape(18.dp)),
        color = MidnightCardSurface,
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 28.dp, horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(BrandAccentSoft)
                    .border(1.dp, BrandPrimaryBlueBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = BrandPrimaryBlueInk,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    fontSize = 16.sp
                ),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = TextMuted,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                ),
                textAlign = TextAlign.Center
            )
            if (actionText != null && onActionClick != null) {
                Spacer(modifier = Modifier.height(18.dp))
                ChopdaPrimaryButton(
                    text = actionText,
                    onClick = onActionClick,
                    modifier = Modifier.fillMaxWidth(0.85f)
                )
            }
        }
    }
}

@Composable
@Deprecated("Use ChopdaPrimaryButton instead", ReplaceWith("ChopdaPrimaryButton(text, onClick, modifier, enabled, isLoading, icon)"))
fun GoldFoilButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    icon: ImageVector? = null,
    textColor: Color = Color.White
) {
    ChopdaPrimaryButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        isLoading = isLoading,
        icon = icon
    )
}

/**
 * Status Pill (IN STOCK, LOW STOCK, PAID, UNPAID, HOT LEAD, etc.)
 */
@Composable
fun StatusPill(
    text: String,
    textColor: Color,
    backgroundColor: Color,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 10.5.sp
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor)
            .border(0.8.dp, textColor.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            .padding(horizontal = 7.dp, vertical = 2.5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                color = textColor,
                fontWeight = FontWeight.Bold,
                fontSize = fontSize
            ),
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Stepper (- 2 +) for inline quantity changes
 */
@Composable
fun IntQuantityStepper(
    quantity: Int,
    onQuantityChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    min: Int = 1,
    max: Int = 9999
) {
    QuantityStepper(
        quantity = quantity.toDouble(),
        onQuantityChange = { onQuantityChange(it.toInt()) },
        modifier = modifier,
        min = min.toDouble(),
        max = max.toDouble()
    )
}

@Composable
fun QuantityStepper(
    quantity: Double,
    onQuantityChange: (Double) -> Unit,
    modifier: Modifier = Modifier,
    min: Double = 0.01,
    max: Double = 99999.0
) {
    val decStep = if (quantity > 1.0) (quantity - 1.0) else min
    val incStep = quantity + 1.0
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(ElevatedSlate)
            .border(1.dp, BorderStrokeLight, RoundedCornerShape(8.dp)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = { if (quantity > min) onQuantityChange(decStep.coerceAtLeast(min)) },
            modifier = Modifier.size(32.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Remove,
                contentDescription = "Decrease",
                tint = if (quantity > min) TextWhite else TextSubtle,
                modifier = Modifier.size(16.dp)
            )
        }
        Text(
            text = com.digitalchopda.shared.domain.model.formatQuantity(quantity),
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = FontWeight.Bold,
                color = TextWhite
            ),
            modifier = Modifier.padding(horizontal = 8.dp)
        )
        IconButton(
            onClick = { if (quantity < max) onQuantityChange(incStep.coerceAtMost(max)) },
            modifier = Modifier.size(32.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Increase",
                tint = if (quantity < max) TextWhite else TextSubtle,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

/**
 * Pulsing Alert Strip
 */
@Composable
fun PulsingAlertStrip(
    message: String,
    modifier: Modifier = Modifier,
    accentColor: Color = WarningAmber
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(accentColor.copy(alpha = 0.12f))
            .border(1.dp, accentColor.copy(alpha = alpha), RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = accentColor,
                fontWeight = FontWeight.Medium
            )
        )
    }
}

/**
 * Company Switcher Header Component
 */
@Composable
fun CompanySwitcherHeader(
    firmName: String,
    ownerName: String,
    unreadNotifications: Int = 0,
    languageName: String? = null,
    statusPillText: String? = null,
    subtitleText: String? = null,
    onLanguageClick: (() -> Unit)? = null,
    onCompanyClick: () -> Unit,
    onNotificationClick: () -> Unit,
    onFilterClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .weight(1f, fill = false)
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onCompanyClick)
                .padding(vertical = 2.dp)
        ) {
            val (compAvatarBg, compAvatarText) = getAvatarColors(ownerName)
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(compAvatarBg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = ownerName.ifEmpty { "Admin User" }.split(" ").mapNotNull { it.firstOrNull()?.toString() }.take(2).joinToString("").uppercase().ifEmpty { "AU" },
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Black,
                        color = compAvatarText,
                        fontSize = 13.sp
                    )
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = firmName.ifEmpty { "DigitalChopda Firm" },
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary,
                            fontSize = 14.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Switch Firm",
                        tint = BrandPrimaryBlueInk,
                        modifier = Modifier.size(16.dp)
                    )
                }
                val cleanSub = subtitleText?.takeIf { it.isNotBlank() }
                if (cleanSub != null) {
                    Text(
                        text = cleanSub,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextMuted,
                            fontWeight = FontWeight.Medium,
                            fontSize = 10.5.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Language Switcher Pill
            if (onLanguageClick != null) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(ElevatedSlate)
                        .border(1.dp, BorderStrokeDark, RoundedCornerShape(14.dp))
                        .bouncyClick(onClick = onLanguageClick)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🌐", fontSize = 11.sp)
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = languageName ?: "EN",
                            color = BrandPrimaryBlueInk,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp)
                        )
                    }
                }
            }

            // Notification Bell with unclipped badge
            Box(
                modifier = Modifier.padding(top = 4.dp, end = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(ElevatedSlate)
                        .border(1.dp, BorderStrokeDark, CircleShape)
                        .bouncyClick(onClick = onNotificationClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "Notifications",
                        tint = TextMuted,
                        modifier = Modifier.size(17.dp)
                    )
                }
                if (unreadNotifications > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 2.dp, y = (-2).dp)
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(DangerRed)
                            .border(1.5.dp, DeepObsidianCanvas, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (unreadNotifications > 9) "9+" else unreadNotifications.toString(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 8.5.sp
                            )
                        )
                    }
                }
            }
        }
    }
}

/**
 * Smooth Bezier Sales Trend Graph with cyan-to-orange glowing gradient fill
 */
@Composable
fun BezierSalesChart(
    points: List<Float> = listOf(12f, 18f, 15f, 24f, 22f, 29f, 34f),
    labels: List<String> = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"),
    modifier: Modifier = Modifier,
    height: Dp = 150.dp
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MidnightCardSurface)
            .border(1.dp, BorderStrokeDark, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "WEEKLY SALES TREND",
                style = MaterialTheme.typography.labelMedium.copy(
                    color = TextMuted,
                    letterSpacing = 1.sp
                )
            )
            Text(
                text = "+24.8% WOW",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = SuccessGreen,
                    fontWeight = FontWeight.Bold
                )
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        val fillBrush = remember {
            Brush.verticalGradient(
                colors = listOf(
                    ImperialGold.copy(alpha = 0.35f),
                    EmeraldJama.copy(alpha = 0.10f),
                    Color.Transparent
                )
            )
        }
        val strokeBrush = remember {
            Brush.horizontalGradient(
                colors = listOf(ImperialGold, EmeraldJama)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (points.size < 2) return@Canvas

                val maxPoint = points.maxOrNull() ?: 1f
                val minPoint = (points.minOrNull() ?: 0f).coerceAtLeast(0f)
                val range = (maxPoint - minPoint).coerceAtLeast(1f)

                val width = size.width
                val canvasHeight = size.height
                val spacing = width / (points.size - 1)

                val coordinates = points.mapIndexed { index, value ->
                    val x = index * spacing
                    val y = canvasHeight - ((value - minPoint) / range * (canvasHeight * 0.75f) + canvasHeight * 0.1f)
                    Offset(x, y)
                }

                // Build smooth Bezier path
                val strokePath = Path().apply {
                    moveTo(coordinates.first().x, coordinates.first().y)
                    for (i in 0 until coordinates.size - 1) {
                        val current = coordinates[i]
                        val next = coordinates[i + 1]
                        val controlPoint1 = Offset(current.x + (next.x - current.x) / 2f, current.y)
                        val controlPoint2 = Offset(current.x + (next.x - current.x) / 2f, next.y)
                        cubicTo(
                            controlPoint1.x, controlPoint1.y,
                            controlPoint2.x, controlPoint2.y,
                            next.x, next.y
                        )
                    }
                }

                // Fill gradient path
                val fillPath = Path().apply {
                    addPath(strokePath)
                    lineTo(width, canvasHeight)
                    lineTo(0f, canvasHeight)
                    close()
                }

                // Draw gradient fill (Imperial Gold to Emerald Jama glow)
                drawPath(
                    path = fillPath,
                    brush = fillBrush
                )

                // Draw glowing line stroke
                drawPath(
                    path = strokePath,
                    brush = strokeBrush,
                    style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                )

                // Draw coordinate nodes
                coordinates.forEach { coord ->
                    drawCircle(
                        color = MidnightCardSurface,
                        radius = 4.5.dp.toPx(),
                        center = coord
                    )
                    drawCircle(
                        color = ImperialGold,
                        radius = 3.dp.toPx(),
                        center = coord
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            labels.forEach { label ->
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(color = TextSubtle)
                )
            }
        }
    }
}

/**
 * Dark Grid-Mesh Canvas Background with GPU-accelerated drawWithCache & Sacred Gold Ambient Light
 */
@Composable
fun GridMeshBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit = {}
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DeepObsidianCanvas)
            .drawWithCache {
                val step = 48.dp.toPx()
                val w = size.width
                val h = size.height
                val gridPath = Path().apply {
                    var x = 0f
                    while (x <= w) {
                        moveTo(x, 0f)
                        lineTo(x, h)
                        x += step
                    }
                    var y = 0f
                    while (y <= h) {
                        moveTo(0f, y)
                        lineTo(w, y)
                        y += step
                    }
                }
                val ambientRadialGlow = Brush.radialGradient(
                    colors = listOf(BrandPrimaryBlue.copy(alpha = 0.04f), Color.Transparent),
                    center = Offset(w * 0.5f, 0f),
                    radius = w * 0.9f
                )
                onDrawBehind {
                    drawRect(brush = ambientRadialGlow)
                    drawPath(path = gridPath, color = MeshGridColor, style = Stroke(width = 0.8f))
                }
            }
    ) {
        content()
    }
}

/**
 * ⚡ Tactile 120Hz Spring-Bouncy Modifier with Haptic Impulse
 */
fun Modifier.bouncyClick(
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale = animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "bouncyScale"
    )
    val haptic = LocalHapticFeedback.current

    this
        .graphicsLayer {
            scaleX = scale.value
            scaleY = scale.value
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = {
                try {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                } catch (_: Exception) {}
                onClick()
            }
        )
}

/**
 * 🔱 Sacred Indian Chopda Ledger Cockpit (Dual-Chamber Vault)
 */
@Composable
fun SacredLedgerCockpitCard(
    youWillGetTotal: String,
    youWillGiveTotal: String,
    activePartiesCount: Int,
    onSendAllReminders: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 2.dp,
                shape = RoundedCornerShape(16.dp),
                spotColor = Color(0x0C0F172A),
                ambientColor = Color(0x050F172A)
            )
            .clip(RoundedCornerShape(16.dp))
            .background(MidnightCardSurface)
            .border(1.dp, BorderStrokeDark, RoundedCornerShape(16.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Split Summary (Clean without thick banner)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // Left Column: You'll Get (Receivable)
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "You'll Get (Receivable)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TextMuted,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(EmeraldJamaBg)
                                .border(1.dp, EmeraldJama.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "$activePartiesCount Due",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = EmeraldJama,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.sp
                                )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = youWillGetTotal,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            color = EmeraldJama,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 24.sp
                        )
                    )
                }

                // Subtle vertical divider
                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .width(1.dp)
                        .background(BorderStrokeDark)
                )

                // Right Column: You'll Give (Payable)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "You'll Give (Payable)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TextMuted,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(RubyUdharBg)
                                .border(1.dp, RubyUdhar.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "1 Supplier",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = RubyUdhar,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.sp
                                )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = youWillGiveTotal,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            color = RubyUdhar,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 24.sp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Bottom Action Bar inside card: WhatsApp icon + reminder text
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(ElevatedSlate)
                    .border(1.dp, BorderStrokeDark, RoundedCornerShape(10.dp))
                    .bouncyClick(onClick = onSendAllReminders)
                    .padding(horizontal = 10.dp, vertical = 8.dp)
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
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(WhatsAppGreen.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = null,
                                tint = WhatsAppGreen,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "SEND ALL PAYMENT REMINDERS (Auto-formatted WhatsApp)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = DarkNavy,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            ),
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "›",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = BrandPrimaryBlue,
                            fontWeight = FontWeight.Black
                        )
                    )
                }
            }
        }
    }
}

/**
 * 👥 High-Density Interactive Tactile Chopda Party Item Row
 */
@Composable
fun ChopdaPartyRow(
    name: String,
    phone: String,
    balance: Double,
    lastActive: String,
    onPartyClick: () -> Unit,
    onWhatsAppClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isPositive = balance > 0
    val isSettled = balance == 0.0

    val initials = remember(name) {
        val parts = name.split(" ").filter { it.isNotBlank() }
        if (parts.size >= 2) {
            "${parts[0].first().uppercase()}${parts[1].first().uppercase()}"
        } else {
            name.take(2).uppercase()
        }
    }
    val formattedBalance = remember(balance) {
        com.digitalchopda.shared.util.CurrencyFormatter.format(kotlin.math.abs(balance), includeDecimals = false).removePrefix("₹ ")
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(MidnightCardSurface)
            .border(1.dp, BorderStrokeDark, RoundedCornerShape(10.dp))
            .bouncyClick(onClick = onPartyClick)
            .padding(horizontal = 12.dp, vertical = 9.dp) // High-density: 30% reduced vertical padding
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Circular avatar with initials + Party Info
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                val (partyAvatarBg, partyAvatarText) = getAvatarColors(name)
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(partyAvatarBg),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Black,
                            color = partyAvatarText,
                            fontSize = 11.sp
                        )
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = DarkNavy,
                            fontSize = 13.5.sp
                        ),
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(1.dp))
                    Text(
                        text = "$phone • $lastActive",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextSubtle,
                            fontSize = 11.sp
                        ),
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Right-aligned status badge & direct WhatsApp send icon
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isSettled) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(ElevatedSlate)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Settle",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TextMuted,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        )
                    }
                } else if (isPositive) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(EmeraldJamaBg)
                            .border(1.dp, EmeraldJama.copy(alpha = 0.25f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "₹ $formattedBalance Due ›",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = EmeraldJama,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.5.sp
                            )
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(RubyUdharBg)
                            .border(1.dp, RubyUdhar.copy(alpha = 0.25f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "₹ $formattedBalance Give ›",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = RubyUdhar,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.5.sp
                            )
                        )
                    }
                }

                // WhatsApp 1-tap send icon ➤
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(WhatsAppGreen.copy(alpha = 0.12f))
                        .bouncyClick(onClick = onWhatsAppClick),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "➤",
                        color = WhatsAppGreen,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

/**
 * 🎯 3-Way Perspective Slider with Dark Navy Active Pill
 */
@Composable
fun ChopdaPerspectiveSlider(
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val tabs = listOf(strings.tabParties, strings.tabCashbook, strings.tabInvoices)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(ElevatedSlate)
            .border(1.dp, BorderStrokeDark, RoundedCornerShape(12.dp))
            .padding(3.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            tabs.forEachIndexed { index, title ->
                val isSelected = selectedIndex == index
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(9.dp))
                        .background(
                            if (isSelected) BrandPrimaryBlue // Active in brand blue
                            else Color.Transparent
                        )
                        .then(
                            if (isSelected) Modifier.shadow(1.dp, RoundedCornerShape(9.dp), spotColor = BrandPrimaryBlue.copy(alpha = 0.25f))
                            else Modifier
                        )
                        .bouncyClick { onTabSelected(index) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) Color.White else TextMuted,
                            fontSize = 12.sp
                        )
                    )
                }
            }
        }
    }
}

/**
 * 🌟 Animated Digital Chopda Ledger Emblem for Loading Overlays
 */
@Composable
fun ChopdaAnimatedLogo(
    modifier: Modifier = Modifier,
    scale: Float = 1f
) {
    val infiniteTransition = rememberInfiniteTransition(label = "ChopdaEmblemPulse")

    // Breathing scale animation
    val breathingScale by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathingScale"
    )

    // Halo pulse animation
    val haloAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "haloAlpha"
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = breathingScale * scale
                scaleY = breathingScale * scale
            },
        contentAlignment = Alignment.Center
    ) {
        // 1. Golden & Royal Blue Aura Glow behind emblem
        Box(
            modifier = Modifier
                .size(190.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFF59E0B).copy(alpha = 0.45f * haloAlpha),
                            BrandPrimaryBlue.copy(alpha = 0.30f * haloAlpha),
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                )
        )

        // 2. The Digital Chopda Ledger Book
        Box(
            modifier = Modifier
                .size(width = 132.dp, height = 150.dp)
                .shadow(
                    elevation = 16.dp,
                    shape = RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp, topEnd = 18.dp, bottomEnd = 18.dp),
                    ambientColor = Color(0x301E3A8A),
                    spotColor = Color(0x501D4ED8)
                )
                .clip(RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp, topEnd = 18.dp, bottomEnd = 18.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF1E3A8A),
                            BrandPrimaryBlue,
                            Color(0xFF2563EB)
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(300f, 300f)
                    )
                )
                .border(
                    width = 2.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            Color(0xFFFDE68A),
                            Color(0xFFD97706),
                            Color(0xFFF59E0B),
                            Color(0xFFFDE68A)
                        )
                    ),
                    shape = RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp, topEnd = 18.dp, bottomEnd = 18.dp)
                )
        ) {
            // Left Book Spine with stitches
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .width(18.dp)
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color(0xFF0F172A),
                                Color(0xFF1E293B),
                                Color(0xFF1E3A8A)
                            )
                        )
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 10.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    repeat(5) {
                        Box(
                            modifier = Modifier
                                .width(10.dp)
                                .height(2.dp)
                                .clip(RoundedCornerShape(1.dp))
                                .background(Color(0xFFF59E0B).copy(alpha = 0.9f))
                        )
                    }
                }
            }

            // Hanging Satin Golden Bookmark
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-20).dp, y = (-2).dp)
                    .width(13.dp)
                    .height(50.dp)
                    .shadow(3.dp, RoundedCornerShape(bottomStart = 3.dp, bottomEnd = 3.dp), spotColor = Color(0xFFB45309))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFFFBBF24),
                                Color(0xFFD97706),
                                Color(0xFFB45309)
                            )
                        )
                    )
            )

            // Front Cover: Inner Filigree & Central Medallion
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 22.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                // Subtle Inner Hairline
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .border(1.dp, Color(0xFFFDE68A).copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                )

                // Central Medallion
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(
                                        Color(0xFFFEF3C7),
                                        Color(0xFFFDE68A),
                                        Color(0xFFD97706)
                                    )
                                )
                            )
                            .border(2.dp, Color(0xFFFFFBEB), CircleShape)
                            .shadow(6.dp, CircleShape, spotColor = Color(0xFFF59E0B)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "₹",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF78350F),
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(7.dp))

                    Text(
                        text = "DIGITAL CHOPDA",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFFFDE68A),
                        letterSpacing = 1.2.sp
                    )

                    Spacer(modifier = Modifier.height(1.dp))

                    Text(
                        text = "બહી-ખાતા",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.95f),
                        letterSpacing = 0.4.sp
                    )
                }
            }
        }
    }
}

/**
 * Enterprise Document Progress Modal matching Dashboard Light SaaS & True OLED Dark modes.
 *
 * - Debounces visibility by 180ms so instant local renders (< 180ms) never flash a modal.
 * - Exposes optional Cancel and Instant Local Copy actions during slow remote downloads.
 */
@Composable
fun ChopdaDocumentProgressOverlay(
    visible: Boolean,
    title: String = "Preparing Document...",
    subtitle: String = "Formatting GST document layout...",
    docBadge: String = "DOCUMENT",
    onCancel: (() -> Unit)? = null,
    onUseInstantLocalCopy: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var shouldRender by remember { mutableStateOf(false) }
    var showEscapeHatch by remember { mutableStateOf(false) }

    LaunchedEffect(visible) {
        if (visible) {
            kotlinx.coroutines.delay(180L)
            shouldRender = true
            kotlinx.coroutines.delay(1200L)
            showEscapeHatch = true
        } else {
            shouldRender = false
            showEscapeHatch = false
        }
    }

    AnimatedVisibility(
        visible = shouldRender,
        enter = fadeIn(tween(180)),
        exit = fadeOut(tween(150))
    ) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = true
                ) { /* Consume taps */ }
                .background(ModalScrimColor),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .padding(horizontal = 28.dp)
                    .fillMaxWidth()
                    .shadow(
                        elevation = 16.dp,
                        shape = RoundedCornerShape(20.dp),
                        spotColor = BrandPrimaryBlue.copy(alpha = 0.25f)
                    )
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.dp, BorderStrokeDark, RoundedCornerShape(20.dp)),
                color = MidnightCardSurface,
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ChopdaStatusChip(
                        text = docBadge,
                        tone = ChopdaTone.INFO,
                        leadingDot = true
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(BrandAccentSoft)
                            .border(1.dp, BrandPrimaryBlueBorder, RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        DigitalChopdaLogoMark(
                            size = 42.dp,
                            animated = true,
                            showGlow = false
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            fontSize = 16.sp
                        ),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextMuted,
                            fontSize = 12.5.sp
                        ),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    androidx.compose.material3.LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth(0.86f)
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = BrandPrimaryBlue,
                        trackColor = ElevatedSlate
                    )

                    if (showEscapeHatch && (onUseInstantLocalCopy != null || onCancel != null)) {
                        Spacer(modifier = Modifier.height(18.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (onCancel != null) {
                                ChopdaSecondaryTonalButton(
                                    text = "Cancel",
                                    onClick = onCancel,
                                    modifier = Modifier.weight(1f),
                                    height = 42.dp
                                )
                            }
                            if (onUseInstantLocalCopy != null) {
                                ChopdaSecondaryTonalButton(
                                    text = "Open Instant Copy",
                                    onClick = onUseInstantLocalCopy,
                                    tone = ChopdaTone.INFO,
                                    icon = Icons.Default.Description,
                                    modifier = Modifier.weight(1.3f),
                                    height = 42.dp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChopdaPdfLoadingOverlay(
    visible: Boolean,
    title: String = "Preparing Document...",
    subtitle: String = "Formatting GST document layout...",
    modifier: Modifier = Modifier
) {
    ChopdaDocumentProgressOverlay(
        visible = visible,
        title = title,
        subtitle = subtitle,
        modifier = modifier
    )
}

/**
 * Outbox Sync Status Badge
 *
 * Displays a live reassurance indicator of cloud sync status.
 * - When pendingCount == 0: Green "☁️ Synced" pill.
 * - When pendingCount > 0: Amber "⏳ $pendingCount Pending" pill with 1-tap trigger to force sync.
 */
@Composable
fun SyncStatusPill(
    pendingCount: Int,
    onSyncClick: () -> Unit,
    modifier: Modifier = Modifier,
    isOnline: Boolean = true,
    isSyncing: Boolean = false
) {
    val (backgroundColor, contentColor, label) = when {
        !isOnline -> Triple(RubyUdharBg, RubyUdhar, if (pendingCount > 0) "🔴 $pendingCount Offline" else "🔴 Offline")
        isSyncing -> Triple(WarningAmberBg, WarningAmber, "🔄 Syncing...")
        pendingCount > 0 -> Triple(WarningAmberBg, WarningAmber, "⏳ $pendingCount Pending")
        else -> Triple(EmeraldJamaBg, EmeraldJama, "☁️ Synced")
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor)
            .border(1.dp, contentColor.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            .clickable(onClick = onSyncClick)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(contentColor)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = contentColor,
                    fontSize = 11.sp
                )
            )
        }
    }
}

// ════════════════════════════════════════════════════════════════════════════
// 🏛️ REUSABLE ENTERPRISE DESIGN SYSTEM COMPONENTS (Light + True Dark OLED)
// ════════════════════════════════════════════════════════════════════════════

data class EnterpriseMetricCell(
    val label: String,
    val value: String,
    val valueColor: Color? = null,
    val onClick: () -> Unit = {}
)

data class EnterprisePillAction(
    val label: String,
    val onClick: () -> Unit
)

data class EnterpriseChartPoint(
    val label: String,
    val primary: Double,
    val secondary: Double
)

/**
 * Reusable matte-navy (#0F172A / #131A26) Enterprise Hero Header Band
 * with DigitalChopda branding, Company Switcher pill, Bell alerts,
 * Hero metric + collected badge, and dual crisp action buttons.
 */
@Composable
fun EnterpriseHeroHeaderBand(
    firmName: String,
    heroLabel: String,
    heroValue: String,
    heroBadgeText: String,
    primaryActionLabel: String,
    secondaryActionLabel: String,
    unreadNotifications: Int = 0,
    languageName: String? = null,
    onCompanyClick: () -> Unit = {},
    onNotificationClick: () -> Unit = {},
    onLanguageClick: (() -> Unit)? = null,
    onPrimaryAction: () -> Unit = {},
    onSecondaryAction: () -> Unit = {}
) {
    val isDark = ThemeManager.isDarkActive
    val bandBg = if (isDark) Color(0xFF131A26) else Color(0xFF0F172A)
    val chipBg = Color.White.copy(alpha = 0.10f)
    val chipBorder = Color.White.copy(alpha = 0.16f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(bandBg)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        // Top Brand + Company Switcher + Bell
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF1E293B))
                        .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "DC",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Color(0xFF38BDF8),
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp
                        )
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "DigitalChopda",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (languageName != null && onLanguageClick != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(chipBg)
                            .border(1.dp, chipBorder, RoundedCornerShape(16.dp))
                            .clickable { onLanguageClick() }
                            .padding(horizontal = 8.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = languageName.take(2).uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.White.copy(alpha = 0.9f),
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(chipBg)
                        .border(1.dp, chipBorder, RoundedCornerShape(16.dp))
                        .clickable { onCompanyClick() }
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = firmName.uppercase(),
                        maxLines = 1,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.5.sp
                        )
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Switch Company",
                        tint = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.size(14.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .clickable { onNotificationClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "Alerts",
                        tint = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(20.dp)
                    )
                    if (unreadNotifications > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 3.dp, end = 3.dp)
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFEF4444))
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = heroLabel,
            style = MaterialTheme.typography.labelSmall.copy(
                color = Color(0xFF94A3B8),
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp
            )
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = heroValue,
                style = MaterialTheme.typography.headlineMedium.copy(
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 30.sp
                ),
                maxLines = 1
            )
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF10B981).copy(alpha = 0.16f),
                border = BorderStroke(1.dp, Color(0xFF34D399).copy(alpha = 0.28f))
            ) {
                Text(
                    text = heroBadgeText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color(0xFF6EE7B7),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp
                    ),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val primaryBg = if (isDark) Color(0xFF38BDF8) else Color.White
            val primaryInk = Color(0xFF0F172A)
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = primaryBg,
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clickable { onPrimaryAction() }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = primaryActionLabel,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = primaryInk,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        ),
                        maxLines = 1
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isDark) Color.Transparent else Color.White,
                border = if (isDark) BorderStroke(1.dp, Color(0xFF334155)) else null,
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clickable { onSecondaryAction() }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = secondaryActionLabel,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = if (isDark) Color.White else Color(0xFF0F172A),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * Reusable Unified 2x2 Financial Quadrant Card with crisp 1dp internal hairline cross-dividers.
 */
@Composable
fun EnterpriseMetricQuadrantCard(
    topLeft: EnterpriseMetricCell,
    topRight: EnterpriseMetricCell,
    bottomLeft: EnterpriseMetricCell,
    bottomRight: EnterpriseMetricCell,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MidnightCardSurface,
        border = BorderStroke(1.dp, BorderStrokeDark)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max)
            ) {
                EnterpriseQuadrantCellView(cell = topLeft, modifier = Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(1.dp)
                        .background(BorderStrokeDark)
                )
                EnterpriseQuadrantCellView(cell = topRight, modifier = Modifier.weight(1f))
            }
            HorizontalDivider(thickness = 1.dp, color = BorderStrokeDark)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max)
            ) {
                EnterpriseQuadrantCellView(cell = bottomLeft, modifier = Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(1.dp)
                        .background(BorderStrokeDark)
                )
                EnterpriseQuadrantCellView(cell = bottomRight, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun EnterpriseQuadrantCellView(
    cell: EnterpriseMetricCell,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .clickable { cell.onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = cell.label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = TextMuted,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp
            ),
            maxLines = 1
        )
        Text(
            text = cell.value,
            style = MaterialTheme.typography.titleLarge.copy(
                color = cell.valueColor ?: DarkNavy,
                fontWeight = FontWeight.Bold,
                fontSize = 21.sp
            ),
            maxLines = 1
        )
    }
}

/**
 * Reusable Sleek Bordered Pill Action Strip (+ Party, + Invoice, + Bill, + Voucher).
 */
@Composable
fun EnterprisePillActionStrip(
    actions: List<EnterprisePillAction>,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        actions.forEach { action ->
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MidnightCardSurface,
                border = BorderStroke(1.dp, BorderStrokeDark),
                modifier = Modifier
                    .height(38.dp)
                    .clickable { action.onClick() }
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 12.dp)
                ) {
                    Text(
                        text = action.label,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = DarkNavy,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        ),
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

/**
 * Reusable Smooth Dual-Line Bezier Area Chart Card (Billed vs Collected).
 */
@Composable
fun EnterpriseDualLineChartCard(
    title: String,
    points: List<EnterpriseChartPoint>,
    periods: List<String>,
    selectedPeriod: String,
    onPeriodSelect: (String) -> Unit,
    primaryLegend: String = "Billed",
    secondaryLegend: String = "Collected",
    modifier: Modifier = Modifier
) {
    val isDark = ThemeManager.isDarkActive
    val primaryLineColor = if (isDark) Color(0xFF38BDF8) else Color(0xFF2563EB)
    val secondaryLineColor = if (isDark) Color(0xFF10B981) else Color(0xFF059669)
    val gridColor = BorderStrokeDark.copy(alpha = 0.7f)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MidnightCardSurface,
        border = BorderStroke(1.dp, BorderStrokeDark)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = DarkNavy,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                )

                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    periods.forEach { p ->
                        val isSel = selectedPeriod.equals(p, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSel) (if (isDark) Color(0xFF1E293B) else Color(0xFF0F172A)) else Color.Transparent)
                                .clickable { onPeriodSelect(p) }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = p.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (isSel) Color.White else TextMuted,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 10.5.sp
                                )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Legend
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(primaryLineColor))
                Spacer(modifier = Modifier.width(5.dp))
                Text(primaryLegend, style = MaterialTheme.typography.labelSmall, color = TextMuted, fontSize = 11.sp)
                Spacer(modifier = Modifier.width(14.dp))
                Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(secondaryLineColor))
                Spacer(modifier = Modifier.width(5.dp))
                Text(secondaryLegend, style = MaterialTheme.typography.labelSmall, color = TextMuted, fontSize = 11.sp)
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (points.isNotEmpty()) {
                val maxVal = (points.maxOfOrNull { maxOf(it.primary, it.secondary) } ?: 100.0).coerceAtLeast(100.0)
                val midVal = maxVal / 2.0

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(145.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Y-Axis Labels
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(end = 8.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.End
                    ) {
                        val fmtAxis: (Double) -> String = { v ->
                            if (v >= 1000.0) "₹${(v / 1000.0).toInt()}k" else "₹${v.toInt()}"
                        }
                        Text(fmtAxis(maxVal), style = MaterialTheme.typography.labelSmall, color = TextSubtle, fontSize = 10.sp)
                        Text(fmtAxis(midVal), style = MaterialTheme.typography.labelSmall, color = TextSubtle, fontSize = 10.sp)
                        Text("₹0", style = MaterialTheme.typography.labelSmall, color = TextSubtle, fontSize = 10.sp)
                    }

                    Canvas(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        val w = size.width
                        val h = size.height
                        val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)

                        // Subtle horizontal gridlines
                        listOf(0.05f, 0.50f, 0.95f).forEach { frac ->
                            drawLine(
                                color = gridColor,
                                start = Offset(0f, h * frac),
                                end = Offset(w, h * frac),
                                strokeWidth = 1.dp.toPx(),
                                pathEffect = if (frac < 0.9f) dashEffect else null
                            )
                        }

                        val n = points.size
                        val spacing = if (n > 1) w / (n - 1) else w

                        fun buildSmoothPath(values: List<Double>): Pair<Path, Path> {
                            val coords = values.mapIndexed { i, v ->
                                val x = i * spacing
                                val norm = (v / maxVal).toFloat().coerceIn(0f, 1f)
                                val y = (h * 0.95f) - (norm * (h * 0.88f))
                                Offset(x, y)
                            }
                            val strokePath = Path().apply {
                                moveTo(coords.first().x, coords.first().y)
                                for (i in 0 until coords.size - 1) {
                                    val c = coords[i]
                                    val next = coords[i + 1]
                                    val midX = c.x + (next.x - c.x) / 2f
                                    cubicTo(midX, c.y, midX, next.y, next.x, next.y)
                                }
                            }
                            val fillPath = Path().apply {
                                addPath(strokePath)
                                lineTo(coords.last().x, h * 0.95f)
                                lineTo(coords.first().x, h * 0.95f)
                                close()
                            }
                            return strokePath to fillPath
                        }

                        val (secStroke, secFill) = buildSmoothPath(points.map { it.secondary })
                        drawPath(
                            path = secFill,
                            brush = Brush.verticalGradient(
                                listOf(secondaryLineColor.copy(alpha = 0.18f), Color.Transparent)
                            )
                        )
                        drawPath(
                            path = secStroke,
                            color = secondaryLineColor,
                            style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
                        )

                        val (priStroke, priFill) = buildSmoothPath(points.map { it.primary })
                        drawPath(
                            path = priFill,
                            brush = Brush.verticalGradient(
                                listOf(primaryLineColor.copy(alpha = 0.24f), Color.Transparent)
                            )
                        )
                        drawPath(
                            path = priStroke,
                            color = primaryLineColor,
                            style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                val xAxisPoints = if (points.size <= 5) points else listOf(
                    0,
                    (points.size - 1) / 4,
                    (points.size - 1) / 2,
                    ((points.size - 1) * 3) / 4,
                    points.size - 1
                ).distinct().map { points[it] }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 32.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    xAxisPoints.forEach { pt ->
                        Text(pt.label, style = MaterialTheme.typography.labelSmall, color = TextSubtle, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}
