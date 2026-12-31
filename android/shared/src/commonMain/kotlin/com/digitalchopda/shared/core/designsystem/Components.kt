package com.digitalchopda.shared.core.designsystem

import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import com.digitalchopda.shared.resources.Res
import com.digitalchopda.shared.resources.illus_alert_offline
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.Velocity
import kotlinx.coroutines.launch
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
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Remove
import androidx.compose.ui.window.DialogProperties
import androidx.compose.runtime.DisposableEffect
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.SheetValue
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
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

    val ScreenPadding = 16.dp
    val CardRadius = 18.dp
    val HeroCardRadius = 20.dp
    val PillRadius = 999.dp
    val CardGap = 16.dp
    val SectionGap = 20.dp
    val SettingsRowMinHeight = 56.dp
    val SettingsIconBoxSize = 40.dp
    val SettingsIconBoxRadius = 11.dp
    val SettingsDividerInset = 68.dp
    val ActionIconSize = 48.dp
    val ActionIconRadius = 14.dp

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

/**
 * Pure decision helper for header-only swipe-to-dismiss on bottom sheets.
 * Dismisses when dragged beyond [thresholdPx] OR flung downward past [flingVelocityPx]
 * after at least a minimal intentional downward pull.
 */
internal fun shouldDismissSheetOnHeaderDrag(
    offsetY: Float,
    velocityY: Float,
    thresholdPx: Float,
    flingVelocityPx: Float
): Boolean {
    if (offsetY <= 0f) return false
    if (offsetY >= thresholdPx) return true
    return offsetY >= 24f && velocityY >= flingVelocityPx
}

/**
 * Pure helper determining whether a dismiss action should show a discard confirmation dialog
 * or close the modal/sheet immediately.
 */
internal fun shouldPromptDiscardOnDismiss(hasUnsavedChanges: Boolean): Boolean = hasUnsavedChanges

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
    hasUnsavedChanges: Boolean = false,
    discardTitle: String = "Discard changes?",
    discardMessage: String = "You have unsaved changes. Closing this will clear what you entered.",
    buttons: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    var showDiscardConfirm by remember { mutableStateOf(false) }
    val latestOnDismiss by rememberUpdatedState(onDismissRequest)
    val latestHasUnsaved by rememberUpdatedState(hasUnsavedChanges)
    val headerDragOffset = remember { Animatable(0f) }

    val requestDismiss: () -> Unit = {
        if (shouldPromptDiscardOnDismiss(latestHasUnsaved)) {
            showDiscardConfirm = true
            scope.launch {
                headerDragOffset.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow))
            }
        } else {
            latestOnDismiss()
        }
    }

    // Swallow leftover downward scroll/fling from the inner body so scrolling never drags the sheet.
    val bodyScrollGuard = remember {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset = if (available.y > 0f) Offset(0f, available.y) else Offset.Zero

            override suspend fun onPostFling(
                consumed: Velocity,
                available: Velocity
            ): Velocity = if (available.y > 0f) Velocity(0f, available.y) else Velocity.Zero
        }
    }

    if (showDiscardConfirm) {
        AlertDialog(
            onDismissRequest = { showDiscardConfirm = false },
            containerColor = MidnightCardSurface,
            title = {
                Text(
                    text = discardTitle,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                )
            },
            text = {
                Text(
                    text = discardMessage,
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDiscardConfirm = false
                        latestOnDismiss()
                    }
                ) {
                    Text(
                        text = "Discard",
                        color = RubyUdhar,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardConfirm = false }) {
                    Text(
                        text = "Keep Editing",
                        color = BrandPrimaryBlue,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        )
    }

    if (isBottomSheet) {
        val sheetState = rememberModalBottomSheetState(
            skipPartiallyExpanded = true,
            // Lock built-in body swipe-to-hide so scrolling inside content never dismisses the sheet.
            // Dismissal is handled intentionally via header drag, X button, Cancel, scrim tap, or Back.
            confirmValueChange = { targetValue -> targetValue != SheetValue.Hidden }
        )
        val dismissThresholdPx = remember(density) { with(density) { 96.dp.toPx() } }
        val dismissFlingVelocityPx = remember(density) { with(density) { 1200.dp.toPx() } }

        ModalBottomSheet(
            onDismissRequest = requestDismiss,
            sheetState = sheetState,
            containerColor = MidnightCardSurface,
            scrimColor = ModalScrimColor,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            dragHandle = null
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { translationY = headerDragOffset.value }
                    .navigationBarsPadding()
                    .imePadding()
            ) {
                val maxSheetHeight = maxHeight * maxHeightFraction
                val maxSheetHeightPx = remember(maxSheetHeight, density) {
                    with(density) { maxSheetHeight.toPx().coerceAtLeast(dismissThresholdPx * 3f) }
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = maxSheetHeight)
                        .padding(horizontal = 20.dp)
                        .padding(top = 8.dp, bottom = 12.dp)
                ) {
                // Header-only drag region (pill + title row): intentional swipe-down closes sheet
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .draggable(
                            orientation = Orientation.Vertical,
                            state = rememberDraggableState { delta ->
                                val next = (headerDragOffset.value + delta).coerceAtLeast(0f)
                                scope.launch { headerDragOffset.snapTo(next) }
                            },
                            onDragStopped = { velocity ->
                                if (shouldDismissSheetOnHeaderDrag(
                                        offsetY = headerDragOffset.value,
                                        velocityY = velocity,
                                        thresholdPx = dismissThresholdPx,
                                        flingVelocityPx = dismissFlingVelocityPx
                                    )
                                ) {
                                    if (shouldPromptDiscardOnDismiss(latestHasUnsaved)) {
                                        showDiscardConfirm = true
                                        scope.launch {
                                            headerDragOffset.animateTo(
                                                0f,
                                                spring(stiffness = Spring.StiffnessMediumLow)
                                            )
                                        }
                                    } else {
                                        scope.launch {
                                            headerDragOffset.animateTo(
                                                maxSheetHeightPx,
                                                tween(durationMillis = 180, easing = FastOutSlowInEasing)
                                            )
                                            latestOnDismiss()
                                        }
                                    }
                                } else {
                                    scope.launch {
                                        headerDragOffset.animateTo(
                                            0f,
                                            spring(stiffness = Spring.StiffnessMediumLow)
                                        )
                                    }
                                }
                            }
                        )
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
                            onClick = requestDismiss,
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
                } // end header-only drag region

                Spacer(modifier = Modifier.height(16.dp))

                // Body Content (scrollable if enabled, otherwise tightly wrapped)
                if (scrollable) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .nestedScroll(bodyScrollGuard)
                            .verticalScroll(rememberScrollState()),
                        content = content
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .nestedScroll(bodyScrollGuard),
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
            onDismissRequest = requestDismiss,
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
                                    onClick = requestDismiss,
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
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(style.background)
            .border(0.8.dp, style.border, CircleShape)
            .padding(horizontal = if (compact) 7.dp else 9.dp, vertical = if (compact) 2.5.dp else 3.5.dp),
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
                fontSize = fontSize,
                fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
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
            Image(
                painter = painterResource(Res.drawable.illus_alert_offline),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(22.dp)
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
    illustration: DrawableResource? = null,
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
            if (illustration != null) {
                Image(
                    painter = painterResource(illustration),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(84.dp)
                )
            } else {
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
                Button(
                    onClick = onActionClick,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandPrimaryBlue,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                    modifier = Modifier.height(44.dp)
                ) {
                    Text(
                        text = actionText,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            color = Color.White
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }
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
            .clip(CircleShape)
            .background(backgroundColor)
            .border(0.8.dp, textColor.copy(alpha = 0.35f), CircleShape)
            .padding(horizontal = 8.dp, vertical = 2.5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                color = textColor,
                fontWeight = FontWeight.Bold,
                fontSize = fontSize,
                fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS
            ),
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}


@Composable
fun QuantityStepper(
    quantity: Double,
    onQuantityChange: (Double) -> Unit,
    modifier: Modifier = Modifier,
    min: Double = 0.0,
    max: Double = 99999.0
) {
    val canDecrease = quantity > min + 1e-6
    val canIncrease = quantity < max - 1e-6
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(ElevatedSlate)
            .border(1.dp, BorderStrokeLight, RoundedCornerShape(8.dp)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = {
                if (canDecrease) {
                    onQuantityChange(com.digitalchopda.shared.domain.model.stepQuantityDown(quantity, min))
                }
            },
            enabled = canDecrease,
            modifier = Modifier.size(32.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Remove,
                contentDescription = "Decrease",
                tint = if (canDecrease) TextWhite else TextSubtle,
                modifier = Modifier.size(16.dp)
            )
        }
        Text(
            text = com.digitalchopda.shared.domain.model.formatQuantity(quantity),
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = FontWeight.Bold,
                color = if (quantity <= 0.0001) TextMuted else TextWhite
            ),
            modifier = Modifier.padding(horizontal = 8.dp)
        )
        IconButton(
            onClick = {
                if (canIncrease) {
                    onQuantityChange(com.digitalchopda.shared.domain.model.stepQuantityUp(quantity, max))
                }
            },
            enabled = canIncrease,
            modifier = Modifier.size(32.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Increase",
                tint = if (canIncrease) TextWhite else TextSubtle,
                modifier = Modifier.size(16.dp)
            )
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



// ════════════════════════════════════════════════════════════════════════════
// 🏛️ REUSABLE ENTERPRISE DESIGN SYSTEM COMPONENTS (Light + True Dark OLED)
// ════════════════════════════════════════════════════════════════════════════

