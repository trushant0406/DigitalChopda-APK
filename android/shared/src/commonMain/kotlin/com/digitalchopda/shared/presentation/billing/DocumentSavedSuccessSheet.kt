package com.digitalchopda.shared.presentation.billing

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalchopda.shared.core.designsystem.BentoAmberInk
import com.digitalchopda.shared.core.designsystem.BentoAmberTint
import com.digitalchopda.shared.core.designsystem.BentoEmeraldTint
import com.digitalchopda.shared.core.designsystem.BentoRoseInk
import com.digitalchopda.shared.core.designsystem.BentoRoseTint
import com.digitalchopda.shared.core.designsystem.BrandAccentSoft
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueBorder
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueInk
import com.digitalchopda.shared.core.designsystem.ChopdaBorder
import com.digitalchopda.shared.core.designsystem.ChopdaPillBadge
import com.digitalchopda.shared.core.designsystem.ChopdaSurface
import com.digitalchopda.shared.core.designsystem.EmeraldJamaInk
import com.digitalchopda.shared.core.designsystem.FONT_FEATURE_TABULAR_NUMBERS
import com.digitalchopda.shared.core.designsystem.SuccessGreen
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextPrimary
import com.digitalchopda.shared.core.designsystem.WhatsAppGreen
import com.digitalchopda.shared.resources.Res
import com.digitalchopda.shared.resources.illus_billing_invoices
import com.digitalchopda.shared.util.CurrencyFormatter
import org.jetbrains.compose.resources.painterResource

private val ConfettiBlue = Color(0xFF2563EB)
private val ConfettiEmerald = Color(0xFF10B981)
private val ConfettiAmber = Color(0xFFF59E0B)
private val ConfettiIndigo = Color(0xFF6366F1)
private val ConfettiSky = Color(0xFF38BDF8)
private val ConfettiMint = Color(0xFF34D399)

/**
 * Single Source of Truth celebration bottom sheet shown after saving ANY document
 * (Manual Tax Invoice, Voice Invoice, Quotation, Pro-Forma, Purchase Bill, or Credit Note).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentSavedSuccessSheet(
    title: String,
    documentNumber: String,
    customerName: String,
    grandTotal: Double,
    statusLabel: String? = null,
    isSendingWhatsApp: Boolean = false,
    newEntryLabel: String = "New Bill",
    isVoiceFlow: Boolean = false,
    onShareWhatsApp: () -> Unit,
    onViewPdf: () -> Unit,
    onPrint: () -> Unit,
    onNewEntry: () -> Unit,
    onViewDetails: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val badgeScale = remember { Animatable(0f) }
    val checkProgress = remember { Animatable(0f) }

    LaunchedEffect(documentNumber, grandTotal) {
        badgeScale.snapTo(0f)
        checkProgress.snapTo(0f)
        badgeScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
        checkProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 420)
        )
    }

    val normalizedStatus = statusLabel?.trim()?.uppercase().orEmpty()
    val (pillBg, pillInk) = when (normalizedStatus) {
        "PAID", "COMPLETED" -> BentoEmeraldTint to EmeraldJamaInk
        "PARTIAL", "PARTIALLY_PAID", "PARTIALLY PAID" -> BentoAmberTint to BentoAmberInk
        "UNPAID", "PENDING", "DUE", "OVERDUE" -> BentoRoseTint to BentoRoseInk
        else -> BrandAccentSoft to BrandPrimaryBlueInk
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = ChopdaSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Animated Celebration Badge (3D WebP + confetti + spring checkmark)
            Box(
                modifier = Modifier
                    .size(116.dp)
                    .graphicsLayer {
                        scaleX = badgeScale.value.coerceAtLeast(0.01f)
                        scaleY = badgeScale.value.coerceAtLeast(0.01f)
                    },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(116.dp)) {
                    drawCircle(color = BrandAccentSoft, radius = size.minDimension * 0.44f)
                    val p = checkProgress.value
                    drawCircle(color = ConfettiBlue.copy(alpha = 0.85f * p), radius = 4.dp.toPx(), center = Offset(size.width * 0.14f, size.height * 0.22f))
                    drawCircle(color = ConfettiEmerald.copy(alpha = 0.85f * p), radius = 4.5.dp.toPx(), center = Offset(size.width * 0.86f, size.height * 0.18f))
                    drawCircle(color = ConfettiAmber.copy(alpha = 0.85f * p), radius = 3.5.dp.toPx(), center = Offset(size.width * 0.10f, size.height * 0.72f))
                    drawCircle(color = ConfettiIndigo.copy(alpha = 0.85f * p), radius = 4.dp.toPx(), center = Offset(size.width * 0.90f, size.height * 0.68f))
                    drawCircle(color = ConfettiSky.copy(alpha = 0.85f * p), radius = 3.dp.toPx(), center = Offset(size.width * 0.30f, size.height * 0.10f))
                    drawCircle(color = ConfettiMint.copy(alpha = 0.85f * p), radius = 3.dp.toPx(), center = Offset(size.width * 0.72f, size.height * 0.10f))
                }
                Image(
                    painter = painterResource(Res.drawable.illus_billing_invoices),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(74.dp)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 10.dp, bottom = 8.dp)
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(SuccessGreen)
                        .border(2.5.dp, ChopdaSurface, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(16.dp)) {
                        val p = checkProgress.value.coerceIn(0f, 1f)
                        val start = Offset(size.width * 0.16f, size.height * 0.52f)
                        val mid = Offset(size.width * 0.42f, size.height * 0.78f)
                        val end = Offset(size.width * 0.86f, size.height * 0.24f)
                        if (p > 0f) {
                            val leg1 = (p * 2f).coerceIn(0f, 1f)
                            drawLine(
                                color = Color.White,
                                start = start,
                                end = Offset(start.x + (mid.x - start.x) * leg1, start.y + (mid.y - start.y) * leg1),
                                strokeWidth = 2.6.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                        if (p > 0.5f) {
                            val leg2 = ((p - 0.5f) * 2f).coerceIn(0f, 1f)
                            drawLine(
                                color = Color.White,
                                start = mid,
                                end = Offset(mid.x + (end.x - mid.x) * leg2, mid.y + (end.y - mid.y) * leg2),
                                strokeWidth = 2.6.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }
            }

            Text(
                text = title,
                fontSize = 21.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ChopdaPillBadge(
                    text = "#${documentNumber.removePrefix("#")}",
                    containerColor = BrandAccentSoft,
                    contentColor = BrandPrimaryBlueInk
                )
                if (normalizedStatus.isNotBlank()) {
                    ChopdaPillBadge(
                        text = normalizedStatus.replace('_', ' '),
                        containerColor = pillBg,
                        contentColor = pillInk
                    )
                }
            }

            Text(
                text = customerName.ifBlank { "Walk-in Customer" },
                fontSize = 13.5.sp,
                color = TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = CurrencyFormatter.formatINR(grandTotal),
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold,
                color = BrandPrimaryBlueInk,
                style = TextStyle(fontFeatureSettings = FONT_FEATURE_TABULAR_NUMBERS)
            )

            // Primary Action: Send via WhatsApp (with spinner guard)
            Button(
                onClick = { if (!isSendingWhatsApp) onShareWhatsApp() },
                enabled = !isSendingWhatsApp,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = WhatsAppGreen,
                    disabledContainerColor = WhatsAppGreen.copy(alpha = 0.72f)
                )
            ) {
                if (isSendingWhatsApp) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isSendingWhatsApp) "Sending..." else "Send via WhatsApp",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color.White
                )
            }

            // Secondary Row: View PDF + (View Details or Done)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onViewPdf,
                    modifier = Modifier.weight(1f).height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ChopdaBorder)
                ) {
                    Icon(
                        imageVector = Icons.Default.PictureAsPdf,
                        contentDescription = null,
                        tint = BrandPrimaryBlue,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "View PDF",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = TextPrimary,
                        maxLines = 1
                    )
                }
                if (onViewDetails != null) {
                    OutlinedButton(
                        onClick = onViewDetails,
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ChopdaBorder)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = null,
                            tint = BrandPrimaryBlue,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "View Details",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = TextPrimary,
                            maxLines = 1
                        )
                    }
                } else {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ChopdaBorder)
                    ) {
                        Text(
                            text = "Done",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = TextPrimary,
                            maxLines = 1
                        )
                    }
                }
            }

            // Utility Row: Print + New Bill / New Voice
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onPrint,
                    modifier = Modifier.weight(1f).height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ChopdaBorder)
                ) {
                    Icon(
                        imageVector = Icons.Default.Print,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Print Slip",
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.5.sp,
                        color = TextMuted,
                        maxLines = 1
                    )
                }
                OutlinedButton(
                    onClick = onNewEntry,
                    modifier = Modifier.weight(1f).height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BrandPrimaryBlueBorder)
                ) {
                    Icon(
                        imageVector = if (isVoiceFlow) Icons.Default.Mic else Icons.Default.Add,
                        contentDescription = null,
                        tint = BrandPrimaryBlue,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = newEntryLabel,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.5.sp,
                        color = BrandPrimaryBlue,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
