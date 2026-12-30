package com.digitalchopda.shared.core.designsystem

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * High-contrast circular navigation back anchor inspired by modern counter POS UX.
 * Provides an unmistakable touch target (38.dp) with soft spring press feedback.
 */
@Composable
fun ChopdaCircleBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = BrandPrimaryBlue,
    iconTint: Color = Color.White,
    size: Dp = 38.dp,
    contentDescription: String = "Go back"
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(containerColor)
            .bouncyClick(onClick = onClick)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(22.dp)
        )
    }
}

/**
 * Unified rounded search input + vertical divider + filter action pill.
 * Keeps list headers compact and calm across Invoices, Parties, Products, and Expenses.
 */
@Composable
fun ChopdaUnifiedSearchFilterBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    onFilterClick: () -> Unit,
    modifier: Modifier = Modifier,
    activeFilterCount: Int = 0
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp),
        shape = RoundedCornerShape(16.dp),
        color = ChopdaSurface,
        border = BorderStroke(1.dp, ChopdaBorder)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(modifier = Modifier.width(14.dp))
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = TextSubtle,
                modifier = Modifier.size(19.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        fontSize = 14.sp,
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
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary
                    ),
                    cursorBrush = SolidColor(BrandPrimaryBlue),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            AnimatedVisibility(
                visible = query.isNotEmpty(),
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .clickable { onQueryChange("") },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Clear search",
                        tint = TextSubtle,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(24.dp)
                    .background(ChopdaBorder)
            )
            Box(
                modifier = Modifier
                    .width(48.dp)
                    .height(48.dp)
                    .clickable(onClick = onFilterClick)
                    .semantics { contentDescription = "Open filters" },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.FilterList,
                    contentDescription = null,
                    tint = if (activeFilterCount > 0) BrandPrimaryBlue else TextMuted,
                    modifier = Modifier.size(20.dp)
                )
                if (activeFilterCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 10.dp, end = 10.dp)
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(BrandPrimaryBlue)
                    )
                }
            }
        }
    }
}

/**
 * Crisp uppercase section header for grouped Settings and Hub cards.
 */
@Composable
fun ChopdaSectionLabel(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text.uppercase(),
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.6.sp,
        color = TextSubtle,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier.padding(start = 4.dp, bottom = 8.dp)
    )
}

/**
 * Compact full-pill status/value badge with tabular numerals (e.g. `Synced • 2m`, `INV-2026-0001`).
 */
@Composable
fun ChopdaPillBadge(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(containerColor)
            .padding(horizontal = 9.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 10.5.sp,
            lineHeight = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = contentColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
        )
    }
}

/**
 * Single bordered rounded card container grouping related rows (Settings, P&L, Summaries).
 */
@Composable
fun ChopdaGroupedCard(
    modifier: Modifier = Modifier,
    sectionTitle: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(modifier = modifier.fillMaxWidth()) {
        if (!sectionTitle.isNullOrBlank()) {
            ChopdaSectionLabel(text = sectionTitle)
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(ChopdaLayoutTokens.CardRadius),
            color = ChopdaSurface,
            border = BorderStroke(1.dp, ChopdaBorder),
            tonalElevation = 0.dp,
            shadowElevation = 0.dp
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                content = content
            )
        }
    }
}

/**
 * Clean row designed for [ChopdaGroupedCard] with a 40.dp soft-tinted squircle icon container.
 * Pass [badgeText] only for meaningful status/value pills (never redundant "OPEN"/"VIEW" text),
 * or [trailingContent] for switches and custom trailing controls.
 */
@Composable
fun ChopdaGroupedRow(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    iconBg: Color = BrandAccentSoft,
    iconTint: Color = BrandPrimaryBlue,
    badgeText: String? = null,
    showDivider: Boolean = true,
    badgeContainerColor: Color? = null,
    badgeContentColor: Color? = null,
    trailingContent: (@Composable () -> Unit)? = null
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = ChopdaLayoutTokens.SettingsRowMinHeight)
                .clickable(onClick = onClick)
                .padding(horizontal = ChopdaLayoutTokens.ScreenPadding, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(ChopdaLayoutTokens.SettingsIconBoxSize)
                    .clip(RoundedCornerShape(ChopdaLayoutTokens.SettingsIconBoxRadius))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = title,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (!badgeText.isNullOrBlank()) {
                        ChopdaPillBadge(
                            text = badgeText,
                            containerColor = badgeContainerColor ?: BrandAccentSoft,
                            contentColor = badgeContentColor ?: BrandPrimaryBlueInk
                        )
                    }
                }
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        color = TextSubtle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                    )
                }
            }
            if (trailingContent != null) {
                trailingContent()
            } else {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = TextSubtle,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        if (showDivider) {
            HorizontalDivider(
                color = ChopdaBorderSubtle,
                thickness = 1.dp,
                modifier = Modifier.padding(
                    start = ChopdaLayoutTokens.SettingsDividerInset,
                    end = ChopdaLayoutTokens.ScreenPadding
                )
            )
        }
    }
}

/**
 * Immutable tile descriptor for [ChopdaActionHubCard].
 */
@Immutable
data class ChopdaHubActionItem(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val iconTint: Color,
    val iconBg: Color,
    val badge: String? = null,
    val badgeBg: Color? = null,
    val badgeTint: Color? = null,
    val enabled: Boolean = true,
    val onClick: () -> Unit
)

/**
 * KMP-safe 4-column Icon Grid Hub card without nested LazyVerticalGrid scroll conflicts.
 */
@Composable
fun ChopdaActionHubCard(
    title: String,
    subtitle: String? = null,
    actions: List<ChopdaHubActionItem>,
    modifier: Modifier = Modifier,
    columns: Int = 4
) {
    val safeColumns = columns.coerceAtLeast(1)
    val rows = remember(actions, safeColumns) { actions.chunked(safeColumns) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(ChopdaLayoutTokens.CardRadius),
        color = ChopdaSurface,
        border = BorderStroke(1.dp, ChopdaBorder),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 16.dp)
        ) {
            if (title.isNotBlank() || !subtitle.isNullOrBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp)
                        .padding(bottom = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = subtitle,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextSubtle,
                            maxLines = 1,
                            style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                        )
                    }
                }
            }
            rows.forEachIndexed { rowIndex, rowItems ->
                if (rowIndex > 0) {
                    Spacer(modifier = Modifier.height(14.dp))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    rowItems.forEach { item ->
                        key(item.id) {
                            ChopdaHubActionTile(
                                item = item,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    repeat(safeColumns - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun ChopdaHubActionTile(
    item: ChopdaHubActionItem,
    modifier: Modifier = Modifier
) {
    val defaultBadgeTint = if (ThemeManager.isDarkActive) Color(0xFF0F1115) else Color.White
    val iconShape = RoundedCornerShape(ChopdaLayoutTokens.ActionIconRadius)
    Column(
        modifier = modifier
            .clip(iconShape)
            .then(
                if (item.enabled) Modifier.bouncyClick(onClick = item.onClick)
                else Modifier
            )
            .graphicsLayer { alpha = if (item.enabled) 1f else 0.45f }
            .padding(start = 2.dp, end = 2.dp, top = 6.dp, bottom = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(ChopdaLayoutTokens.ActionIconSize)
                    .clip(iconShape)
                    .background(item.iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    tint = item.iconTint,
                    modifier = Modifier.size(22.dp)
                )
            }
            if (!item.badge.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 6.dp, y = (-5).dp)
                        .clip(CircleShape)
                        .background(item.badgeBg ?: BrandPrimaryBlue)
                        .border(1.5.dp, ChopdaSurface, CircleShape)
                        .padding(horizontal = 5.dp, vertical = 1.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = item.badge,
                        fontSize = 8.5.sp,
                        lineHeight = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = item.badgeTint ?: defaultBadgeTint,
                        maxLines = 1,
                        softWrap = false,
                        style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = item.label,
            fontSize = 11.5.sp,
            lineHeight = 14.sp,
            fontWeight = FontWeight.Medium,
            color = TextPrimary,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 28.dp)
        )
    }
}

/**
 * Eye toggle button to mask sensitive currency figures in front of counter customers.
 */
@Composable
fun ChopdaAmountPrivacyToggle(
    hidden: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = Color.White.copy(alpha = 0.85f)
) {
    Box(
        modifier = modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.14f))
            .clickable(onClick = onToggle)
            .semantics {
                contentDescription = if (hidden) "Show amounts" else "Hide amounts"
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (hidden) Icons.Default.VisibilityOff else Icons.Default.Visibility,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(17.dp)
        )
    }
}

/**
 * Reusable sticky footer checkout bar for invoice creation, voice billing, and purchase flows.
 */
@Composable
fun ChopdaStickyTotalFooter(
    label: String,
    formattedAmount: String,
    ctaText: String,
    onCtaClick: () -> Unit,
    modifier: Modifier = Modifier,
    modeBadge: String? = null,
    ctaEnabled: Boolean = true,
    ctaIcon: ImageVector? = null,
    onVoiceClick: (() -> Unit)? = null,
    voiceContentDescription: String = "Speak to add items"
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = StickyFooterTint,
        border = BorderStroke(1.dp, StickyFooterBorder),
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars))
                .padding(horizontal = 16.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Text(
                        text = label.uppercase(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.55.sp,
                        color = TextSubtle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!modeBadge.isNullOrBlank()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(BentoBlueCircle)
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = modeBadge,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = BentoBlueInk,
                                maxLines = 1
                            )
                        }
                    }
                }
                Text(
                    text = formattedAmount,
                    fontSize = if (onVoiceClick != null) 21.sp else 24.sp,
                    lineHeight = if (onVoiceClick != null) 25.sp else 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.6).sp,
                    color = BrandPrimaryBlueInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
                )
            }
            if (onVoiceClick != null) {
                // SpeakBill-inspired circular voice mic trigger anchored in the invoice checkout bar
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(BrandAccentSoft)
                        .border(1.2.dp, BrandPrimaryBlueBorder, CircleShape)
                        .bouncyClick(onClick = onVoiceClick)
                        .semantics { contentDescription = voiceContentDescription },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(BrandPrimaryBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            Row(
                modifier = Modifier
                    .height(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (ctaEnabled) BrandPrimaryBlue
                        else BrandPrimaryBlue.copy(alpha = 0.42f)
                    )
                    .then(
                        if (ctaEnabled) Modifier.bouncyClick(onClick = onCtaClick)
                        else Modifier
                    )
                    .padding(horizontal = if (onVoiceClick != null) 18.dp else 24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Text(
                    text = ctaText,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1
                )
                if (ctaIcon != null) {
                    Icon(
                        imageVector = ctaIcon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }
    }
}

/**
 * Ranked creation mode card used inside Quick Create / Method Choice bottom sheets.
 */
@Composable
fun ChopdaMethodChoiceCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    badgeText: String? = null
) {
    val bg = if (highlighted) BentoBlueTint else ChopdaSurface
    val border = if (highlighted) BrandPrimaryBlueBorder else ChopdaBorder
    val iconBg = if (highlighted) BrandPrimaryBlue else ChopdaSurfaceVariant
    val iconTint = if (highlighted) Color.White else TextPrimary

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .bouncyClick(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = bg,
        border = BorderStroke(if (highlighted) 1.4.dp else 1.dp, border),
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = title,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1
                    )
                    if (!badgeText.isNullOrBlank()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(BrandPrimaryBlue)
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = badgeText,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }
                Text(
                    text = subtitle,
                    fontSize = 12.5.sp,
                    color = TextSubtle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = if (highlighted) BrandPrimaryBlue else TextSubtle,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

/**
 * Lightweight smooth shimmer placeholder for loading cards and KPI rows.
 */
@Composable
fun ChopdaShimmerSkeleton(
    modifier: Modifier = Modifier,
    height: Dp = 64.dp,
    cornerRadius: Dp = 14.dp
) {
    val transition = rememberInfiniteTransition(label = "ChopdaShimmer")
    val shift by transition.animateFloat(
        initialValue = -300f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ChopdaShimmerShift"
    )
    val baseColor = if (ThemeManager.isDarkActive) Color(0xFF1F2532) else Color(0xFFEFF3F9)
    val highlightColor = if (ThemeManager.isDarkActive) Color(0xFF2B3447) else Color(0xFFF8FAFF)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(cornerRadius))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(baseColor, highlightColor, baseColor),
                    start = Offset(shift, 0f),
                    end = Offset(shift + 300f, 120f)
                )
            )
    )
}
