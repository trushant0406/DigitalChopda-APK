package com.digitalchopda.shared.core.designsystem

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Global reusable KPI card model matching the web dashboard's clean 5-card top strip.
 */
data class ChopdaKpiItem(
    val id: String,
    val label: String,
    val value: String,
    val subtitle: String,
    val accentColor: Color = BrandPrimaryBlue,
    val valueColor: Color = DarkNavy,
    val isSelected: Boolean = false,
    val onClick: (() -> Unit)? = null
)

/**
 * Global reusable filter option & section models for [ChopdaFilterSheet].
 * Any screen (Invoices, Quotations, Credit Notes, Purchases, Payments, Parties, Products)
 * can define its filter groups once and reuse this exact sheet without cluttering the screen.
 */
data class ChopdaFilterOption(
    val key: String,
    val label: String,
    val badge: String? = null
)

data class ChopdaFilterSection(
    val id: String,
    val title: String,
    val options: List<ChopdaFilterOption>,
    val selectedKey: String,
    val onSelect: (String) -> Unit
)

/**
 * Horizontal scrollable KPI strip mirroring the web dashboard top summary cards.
 */
@Composable
fun ChopdaKpiScrollStrip(
    items: List<ChopdaKpiItem>,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(items, key = { it.id }) { item ->
            val borderColor = if (item.isSelected) item.accentColor else BorderStrokeDark
            Surface(
                modifier = Modifier
                    .width(156.dp)
                    .then(
                        if (item.onClick != null) Modifier.clickable { item.onClick.invoke() } else Modifier
                    ),
                shape = RoundedCornerShape(14.dp),
                color = if (item.isSelected) item.accentColor.copy(alpha = 0.04f) else MidnightCardSurface,
                border = BorderStroke(if (item.isSelected) 1.5.dp else 1.dp, borderColor)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = item.label.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (item.isSelected) item.accentColor else TextMuted,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.5.sp,
                            letterSpacing = 0.5.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = item.value,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = item.valueColor,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp
                        ),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = item.subtitle,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (item.isSelected) item.accentColor else TextSubtle,
                            fontWeight = FontWeight.Medium,
                            fontSize = 10.5.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Compact global Filter trigger button with active filter count badge.
 */
@Composable
fun ChopdaFilterTriggerButton(
    activeCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Filters"
) {
    val isActive = activeCount > 0
    Row(
        modifier = modifier
            .height(34.dp)
            .clip(RoundedCornerShape(17.dp))
            .background(if (isActive) BrandAccentSoft else MidnightCardSurface)
            .border(
                width = if (isActive) 1.25.dp else 1.dp,
                color = if (isActive) BrandPrimaryBlue else BorderStrokeDark,
                shape = RoundedCornerShape(17.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Tune,
            contentDescription = label,
            tint = if (isActive) BrandPrimaryBlue else TextMuted,
            modifier = Modifier.size(15.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                color = if (isActive) BrandPrimaryBlue else DarkNavy,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.SemiBold,
                fontSize = 12.sp
            ),
            maxLines = 1,
            softWrap = false
        )
        if (isActive) {
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(BrandPrimaryBlue),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = activeCount.toString(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Airy, spacious global Filter Modal Bottom Sheet matching DigitalChopda's White & Blue / OLED theme.
 * Uses calm soft-tinted selected pills (not a solid wall of blue) and section value readouts for instant scanability.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ChopdaFilterSheet(
    title: String = "Filters",
    sections: List<ChopdaFilterSection>,
    onResetAll: () -> Unit,
    onApply: () -> Unit,
    onDismiss: () -> Unit,
    activeSummaryCount: Int? = null,
    extraContent: (@Composable () -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MidnightCardSurface,
        scrimColor = ModalScrimColor,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(top = 12.dp)
        ) {
            // Drag Handle
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(BorderStrokeDark)
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Clean Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = DarkNavy,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                        )
                        if ((activeSummaryCount ?: 0) > 0) {
                            ChopdaPillBadge(
                                text = "$activeSummaryCount active",
                                containerColor = BrandAccentSoft,
                                contentColor = BrandPrimaryBlueInk
                            )
                        }
                    }
                    Text(
                        text = "Refine your results",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(ElevatedSlate)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = TextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            HorizontalDivider(
                color = BorderStrokeDark.copy(alpha = 0.7f),
                thickness = 0.8.dp,
                modifier = Modifier.padding(top = 14.dp)
            )

            // Spacious Scrollable Filter Groups
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 500.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                sections.forEachIndexed { idx, section ->
                    val selectedLabel = section.options.firstOrNull { it.key == section.selectedKey }?.label
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = section.title.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = TextMuted,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    letterSpacing = 0.7.sp
                                )
                            )
                            if (!selectedLabel.isNullOrBlank()) {
                                Text(
                                    text = selectedLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = BrandPrimaryBlue,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.5.sp
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            section.options.forEach { opt ->
                                val isSel = section.selectedKey == opt.key
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isSel) BrandAccentSoft else ElevatedSlate.copy(alpha = 0.65f))
                                        .border(
                                            width = if (isSel) 1.5.dp else 1.dp,
                                            color = if (isSel) BrandPrimaryBlue else BorderStrokeDark,
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable { section.onSelect(opt.key) }
                                        .padding(horizontal = 13.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (isSel) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = BrandPrimaryBlue,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                    Text(
                                        text = opt.label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = if (isSel) BrandPrimaryBlue else DarkNavy,
                                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 12.5.sp
                                        ),
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                    if (!opt.badge.isNullOrBlank()) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(if (isSel) BrandPrimaryBlue.copy(alpha = 0.14f) else MidnightCardSurface)
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = opt.badge,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = if (isSel) BrandPrimaryBlue else TextMuted,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 10.5.sp
                                                ),
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (idx < sections.lastIndex || extraContent != null) {
                        HorizontalDivider(
                            color = BorderStrokeDark.copy(alpha = 0.5f),
                            thickness = 0.8.dp
                        )
                    }
                }
                if (extraContent != null) {
                    extraContent()
                }
            }

            HorizontalDivider(color = BorderStrokeDark.copy(alpha = 0.85f), thickness = 0.8.dp)

            // Action Footer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MidnightCardSurface)
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onResetAll,
                    modifier = Modifier.weight(0.95f).height(46.dp),
                    shape = RoundedCornerShape(13.dp),
                    border = BorderStroke(1.dp, BorderStrokeDark)
                ) {
                    Text(
                        text = "Reset All",
                        color = DarkNavy,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp
                    )
                }
                Button(
                    onClick = onApply,
                    modifier = Modifier.weight(1.45f).height(46.dp),
                    shape = RoundedCornerShape(13.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue)
                ) {
                    val ctaLabel = if ((activeSummaryCount ?: 0) > 0) {
                        "Apply Filters ($activeSummaryCount)"
                    } else {
                        "Apply Filters"
                    }
                    Text(
                        text = ctaLabel,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}
