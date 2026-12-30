package com.digitalchopda.shared.presentation.products

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalchopda.shared.core.designsystem.BentoBlueTint
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueBorder
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk
import com.digitalchopda.shared.core.designsystem.ChopdaBorder
import com.digitalchopda.shared.core.designsystem.ChopdaSurfaceVariant
import com.digitalchopda.shared.core.designsystem.TextPrimary
import com.digitalchopda.shared.core.designsystem.TextSubtle
import com.digitalchopda.shared.data.repository.ProductRepository
import com.digitalchopda.shared.domain.model.Company

/**
 * Reusable Compose Multiplatform header-level Godown / Warehouse selector strip.
 *
 * Completely hidden when [company.multiGodownEnabled] is false (keeping single-godown
 * billing, purchase, and adjustment screens untouched while backend routes to primary).
 */
@Composable
fun GodownSelectorStrip(
    company: Company,
    productRepository: ProductRepository,
    label: String,
    selectedGodownId: Long?,
    onSelectGodown: (Long?) -> Unit,
    modifier: Modifier = Modifier
) {
    if (!company.multiGodownEnabled) return

    val godowns by productRepository.observeGodowns(company.id).collectAsStateWithLifecycle(initialValue = emptyList())

    LaunchedEffect(company.id, company.multiGodownEnabled) {
        productRepository.fetchGodowns(company.id)
    }

    LaunchedEffect(godowns, selectedGodownId) {
        if (godowns.isNotEmpty() && (selectedGodownId == null || godowns.none { it.id == selectedGodownId })) {
            val def = godowns.firstOrNull { it.isDefault } ?: godowns.first()
            onSelectGodown(def.id)
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Storefront,
                contentDescription = null,
                tint = BrandPrimaryBlue,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    color = TextSubtle,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                    fontSize = 10.5.sp
                )
            )
        }

        if (godowns.isEmpty()) {
            Surface(
                shape = CircleShape,
                color = ChopdaSurfaceVariant,
                border = BorderStroke(1.dp, ChopdaBorder)
            ) {
                Text(
                    text = "Primary Godown (Auto)",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    fontSize = 11.5.sp,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        } else {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(godowns, key = { it.id }) { g ->
                    val isSelected = selectedGodownId == g.id
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isSelected) BrandPrimaryBlue else BentoBlueTint)
                            .then(if (!isSelected) Modifier.border(1.dp, BrandPrimaryBlueBorder, CircleShape) else Modifier)
                            .clickable { onSelectGodown(g.id) }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = if (g.isDefault) "${g.name} ★" else g.name,
                            color = if (isSelected) Color.White else BrandPrimaryBlueInk,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
