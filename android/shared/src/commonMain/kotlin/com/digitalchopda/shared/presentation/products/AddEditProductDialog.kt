package com.digitalchopda.shared.presentation.products

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import com.digitalchopda.shared.core.designsystem.ChopdaModalDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.digitalchopda.shared.core.designsystem.BorderStrokeDark
import com.digitalchopda.shared.core.designsystem.BorderStrokeLight
import com.digitalchopda.shared.core.designsystem.BrandAccentSoft
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlue
import com.digitalchopda.shared.core.designsystem.ChopdaBorder
import com.digitalchopda.shared.core.designsystem.ChopdaPillBadge
import com.digitalchopda.shared.core.designsystem.ChopdaSurfaceVariant
import com.digitalchopda.shared.core.designsystem.BrandPrimaryBlueBorder
import com.digitalchopda.shared.core.designsystem.DangerRed
import com.digitalchopda.shared.core.designsystem.DarkNavy
import com.digitalchopda.shared.core.designsystem.ElevatedSlate
import com.digitalchopda.shared.core.designsystem.EmeraldJama
import com.digitalchopda.shared.core.designsystem.MidnightCardSurface
import com.digitalchopda.shared.core.designsystem.RubyUdhar
import com.digitalchopda.shared.core.designsystem.TextMuted
import com.digitalchopda.shared.core.designsystem.TextSubtle
import com.digitalchopda.shared.core.designsystem.TextWhite
import com.digitalchopda.shared.core.designsystem.bouncyClick
import com.digitalchopda.shared.core.localization.LocalAppStrings
import com.digitalchopda.shared.domain.model.Product

/**
 * Infers the Indian GST tax slab (0%, 5%, 12%, 18%, 28%) based on the HSN code prefix.
 */
fun inferGstRateFromHsn(hsn: String): Double? {
    val clean = hsn.filter { it.isDigit() }
    if (clean.length < 2) return null
    val p2 = clean.take(2).toIntOrNull() ?: return null
    val p4 = if (clean.length >= 4) clean.take(4).toIntOrNull() else null

    if (p4 != null) {
        when (p4) {
            in 101..1008 -> return 0.0 // Animals, meat, fish, fresh veg/fruits, cereals
            in 4901..4905 -> return 0.0 // Books, newspapers
            in 5001..6310 -> return 5.0 // Silk, wool, cotton, manmade fibers, apparel
            in 901..910 -> return 5.0   // Spices, tea, coffee
            in 1501..1518 -> return 5.0 // Edible oils
            in 1701..1704 -> return 5.0 // Sugar
            in 6401..6406 -> return 5.0 // Footwear (<1000)
            in 3001..3006 -> return 12.0 // Pharmaceuticals
            8517 -> return 18.0         // Mobile phones/telecom
            8471 -> return 18.0         // Computers / IT
            in 8415..8418 -> return 28.0 // ACs, refrigerators
            in 8702..8704 -> return 28.0 // Motor vehicles
            2402 -> return 28.0         // Tobacco
            2523 -> return 28.0         // Cement
        }
    }

    return when (p2) {
        in 1..10 -> 0.0     // Fresh Agri & Dairy
        in 50..63 -> 5.0    // Textiles & Fabrics
        in 64..67 -> 5.0    // Footwear
        in 28..38 -> 18.0   // Chemicals & Cosmetics
        in 39..40 -> 18.0   // Plastics & Rubber
        in 44..49 -> 12.0   // Wood & Paper
        in 68..71 -> 18.0   // Stone, Glass, Jewelry
        in 72..83 -> 18.0   // Metals & Steel
        in 84..85 -> 18.0   // Machinery & Electronics
        in 86..89 -> 18.0   // Transport Equipment
        in 90..96 -> 18.0   // Furniture, Toys, Instruments
        else -> null
    }
}

private fun formatPriceValue(value: Double): String {
    return if (value % 1.0 == 0.0) {
        value.toLong().toString()
    } else {
        com.digitalchopda.shared.platformFormatDecimal(value, 2)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddEditProductDialog(
    companyId: Long,
    product: Product? = null,
    categories: List<com.digitalchopda.shared.network.ApiProductCategoryDto> = emptyList(),
    onCreateCategory: (suspend (String) -> Result<com.digitalchopda.shared.network.ApiProductCategoryDto>)? = null,
    onDismiss: () -> Unit,
    onSave: (Product) -> Unit
) {
    val strings = LocalAppStrings.current
    val isEditing = product != null

    val initialPriceRaw = product?.defaultPrice
    val initialGst = product?.gstRate ?: 18.0
    val initialIsTaxIncl = product?.isTaxIncluded ?: false
    var isTaxIncluded by remember { mutableStateOf(initialIsTaxIncl) }
    val initialBase = if (initialPriceRaw != null) {
        if (initialIsTaxIncl && initialGst > 0.0) initialPriceRaw / (1.0 + initialGst / 100.0) else initialPriceRaw
    } else null
    val initialFinal = if (initialPriceRaw != null) {
        if (initialIsTaxIncl) initialPriceRaw else initialPriceRaw * (1.0 + initialGst / 100.0)
    } else null

    var name by remember { mutableStateOf(product?.name.orEmpty()) }
    var itemType by remember { mutableStateOf(product?.itemType ?: "product") }
    var hsnCode by remember { mutableStateOf(product?.hsnCode.orEmpty()) }
    var selectedGstRate by remember { mutableStateOf(initialGst) }
    var selectedUnit by remember { mutableStateOf(product?.unit ?: "PCS") }
    var mrpStr by remember { mutableStateOf(if (product?.mrp != null && product.mrp > 0.0) formatPriceValue(product.mrp) else "") }
    var descriptionStr by remember { mutableStateOf(product?.description.orEmpty()) }
    var alternateUnitStr by remember { mutableStateOf(product?.alternateUnit.orEmpty()) }
    var unitConversionRateStr by remember {
        mutableStateOf(if (product?.unitConversionRate != null && product.unitConversionRate > 0.0) formatPriceValue(product.unitConversionRate) else "")
    }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var autoGstNotice by remember { mutableStateOf<String?>(null) }
    var userManuallySetGst by remember { mutableStateOf(isEditing) }

    var priceStr by remember {
        mutableStateOf(if (initialBase != null) formatPriceValue(initialBase) else "")
    }
    var finalPriceStr by remember {
        mutableStateOf(if (initialFinal != null) formatPriceValue(initialFinal) else "")
    }
    var purchasePriceStr by remember {
        mutableStateOf(if (product != null && product.purchasePrice > 0.0) formatPriceValue(product.purchasePrice) else "")
    }
    var openingStockStr by remember {
        mutableStateOf(if (product != null) formatPriceValue(product.stockQuantity) else "0")
    }
    var minStockAlertStr by remember {
        mutableStateOf(if (product != null) formatPriceValue(product.minStockAlert) else "5")
    }
    var skuStr by remember { mutableStateOf(product?.sku.orEmpty()) }
    var barcodeStr by remember { mutableStateOf(product?.barcode.orEmpty()) }
    var wholesalePriceStr by remember {
        mutableStateOf(if (product?.wholesalePrice != null && product.wholesalePrice > 0.0) formatPriceValue(product.wholesalePrice) else "")
    }
    var wholesaleQtyStr by remember {
        mutableStateOf(if (product != null && product.wholesaleQuantity > 0.0) formatPriceValue(product.wholesaleQuantity) else "")
    }
    var batchNumberStr by remember { mutableStateOf(product?.batchNumber.orEmpty()) }
    var expiryDateStr by remember { mutableStateOf(product?.expiryDate.orEmpty()) }
    var showInOnlineStore by remember { mutableStateOf(product?.showInOnlineStore ?: true) }
    var onlinePriceStr by remember {
        mutableStateOf(if (product?.onlinePrice != null && product.onlinePrice > 0.0) formatPriceValue(product.onlinePrice) else "")
    }
    var showStockPricingSection by remember { mutableStateOf(isEditing) }
    var showBarcodeScanner by remember { mutableStateOf(false) }
    var showStoreBatchSection by remember { mutableStateOf(false) }
    var selectedCategoryId by remember { mutableStateOf(product?.categoryId) }
    var selectedCategoryName by remember { mutableStateOf(product?.categoryName) }
    var localCategories by remember(categories) { mutableStateOf(categories) }
    var showNewCatInput by remember { mutableStateOf(false) }
    var newCategoryName by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(isSaving) {
        if (isSaving) {
            kotlinx.coroutines.delay(12_000)
            isSaving = false
        }
    }
    val dialogScope = androidx.compose.runtime.rememberCoroutineScope()

    val commonGstRates = listOf(0.0, 5.0, 12.0, 18.0, 28.0)
    val commonUnits = listOf("PCS", "MTR", "KG", "SET", "BOX", "PKT", "BUNDLE")
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = BrandPrimaryBlue,
        unfocusedBorderColor = ChopdaBorder,
        focusedContainerColor = ChopdaSurfaceVariant,
        unfocusedContainerColor = ChopdaSurfaceVariant,
        focusedTextColor = DarkNavy,
        unfocusedTextColor = DarkNavy,
        focusedLabelColor = BrandPrimaryBlue,
        unfocusedLabelColor = TextMuted
    )

    val initialBaseStr = if (initialBase != null) formatPriceValue(initialBase) else ""
    val initialPurchaseStr = if (product != null && product.purchasePrice > 0.0) formatPriceValue(product.purchasePrice) else ""
    val initialStockStr = if (product != null) formatPriceValue(product.stockQuantity) else "0"
    val initialMinStockStr = if (product != null) formatPriceValue(product.minStockAlert) else "5"
    val initialMrpStr = if (product?.mrp != null && product.mrp > 0.0) formatPriceValue(product.mrp) else ""
    val initialWholesalePriceStr = if (product?.wholesalePrice != null && product.wholesalePrice > 0.0) formatPriceValue(product.wholesalePrice) else ""
    val initialWholesaleQtyStr = if (product != null && product.wholesaleQuantity > 0.0) formatPriceValue(product.wholesaleQuantity) else ""
    val initialOnlinePriceStr = if (product?.onlinePrice != null && product.onlinePrice > 0.0) formatPriceValue(product.onlinePrice) else ""

    val hasUnsavedChanges = name != product?.name.orEmpty() ||
        itemType != (product?.itemType ?: "product") ||
        hsnCode != product?.hsnCode.orEmpty() ||
        selectedGstRate != initialGst ||
        isTaxIncluded != initialIsTaxIncl ||
        selectedUnit != (product?.unit ?: "PCS") ||
        priceStr != initialBaseStr ||
        purchasePriceStr != initialPurchaseStr ||
        openingStockStr != initialStockStr ||
        minStockAlertStr != initialMinStockStr ||
        mrpStr != initialMrpStr ||
        descriptionStr != product?.description.orEmpty() ||
        skuStr != product?.sku.orEmpty() ||
        barcodeStr != product?.barcode.orEmpty() ||
        wholesalePriceStr != initialWholesalePriceStr ||
        wholesaleQtyStr != initialWholesaleQtyStr ||
        batchNumberStr != product?.batchNumber.orEmpty() ||
        expiryDateStr != product?.expiryDate.orEmpty() ||
        onlinePriceStr != initialOnlinePriceStr ||
        selectedCategoryId != product?.categoryId ||
        alternateUnitStr != product?.alternateUnit.orEmpty() ||
        showInOnlineStore != (product?.showInOnlineStore ?: true)

    ChopdaModalDialog(
        onDismissRequest = onDismiss,
        title = if (isEditing) strings.editProductBtn else strings.addProductBtn,
        subtitle = if (isEditing) "Update product details & tax rate" else "Add item to your business catalog",
        icon = Icons.Default.Inventory2,
        iconTint = BrandPrimaryBlue,
        widthFraction = 1f,
        maxHeightFraction = 0.90f,
        isBottomSheet = true,
        hasUnsavedChanges = hasUnsavedChanges,
        buttons = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DarkNavy)
                ) {
                    Text("CANCEL", fontWeight = FontWeight.Bold)
                }

                Button(
                    enabled = !isSaving,
                    onClick = {
                        if (isSaving) return@Button
                        val trimmedName = name.trim()
                        val savedDefaultPrice = priceStr.toDoubleOrNull()
                        if (trimmedName.isBlank()) {
                            errorMessage = "Please enter a product name."
                            return@Button
                        }
                        if (savedDefaultPrice == null || savedDefaultPrice < 0.0) {
                            errorMessage = "Please enter a valid price (>= 0)."
                            return@Button
                        }
                        val isService = itemType.equals("service", ignoreCase = true)
                        val parsedPurchasePrice = if (purchasePriceStr.isBlank()) 0.0 else purchasePriceStr.toDoubleOrNull()
                        if (parsedPurchasePrice == null || parsedPurchasePrice < 0.0) {
                            errorMessage = "Purchase price cannot be negative."
                            return@Button
                        }
                        val parsedOpeningStock = if (openingStockStr.isBlank()) 0.0 else openingStockStr.toDoubleOrNull()
                        if (!isService && !isEditing && (parsedOpeningStock == null || parsedOpeningStock < 0.0)) {
                            errorMessage = "Opening stock cannot be negative."
                            return@Button
                        }
                        val parsedMinAlert = if (minStockAlertStr.isBlank()) 5.0 else minStockAlertStr.toDoubleOrNull()
                        if (!isService && (parsedMinAlert == null || parsedMinAlert < 0.0)) {
                            errorMessage = "Low stock alert quantity cannot be negative."
                            return@Button
                        }
                        val parsedWholesaleQty = if (wholesaleQtyStr.isBlank()) 0.0 else wholesaleQtyStr.toDoubleOrNull()
                        if (parsedWholesaleQty == null || parsedWholesaleQty < 0.0) {
                            errorMessage = "Wholesale min quantity cannot be negative."
                            return@Button
                        }
                        if (unitConversionRateStr.isNotBlank() && (unitConversionRateStr.toDoubleOrNull() ?: 0.0) <= 0.0) {
                            errorMessage = "Unit conversion rate must be greater than 0."
                            return@Button
                        }
                        val effectiveDefaultPrice = if (isTaxIncluded) {
                            finalPriceStr.toDoubleOrNull()?.takeIf { it >= 0.0 }
                                ?: (savedDefaultPrice * (1.0 + selectedGstRate / 100.0))
                        } else {
                            savedDefaultPrice
                        }
                        val roundedDefaultPrice = kotlin.math.round(effectiveDefaultPrice * 100.0) / 100.0
                        isSaving = true
                        onSave(
                            Product(
                                id = product?.id ?: 0L,
                                companyId = companyId,
                                name = trimmedName,
                                defaultPrice = roundedDefaultPrice,
                                hsnCode = hsnCode.trim().ifBlank { null },
                                gstRate = selectedGstRate,
                                unit = selectedUnit,
                                stockQuantity = if (isService) 0.0 else if (isEditing) product?.stockQuantity ?: 0.0 else (parsedOpeningStock ?: 0.0),
                                minStockAlert = if (isService) 0.0 else (parsedMinAlert ?: 5.0),
                                purchasePrice = parsedPurchasePrice,
                                sku = skuStr.trim().ifBlank { null },
                                barcode = barcodeStr.trim().ifBlank { null },
                                primaryImageUrl = product?.primaryImageUrl,
                                wholesalePrice = wholesalePriceStr.toDoubleOrNull()?.takeIf { it > 0.0 },
                                wholesaleQuantity = parsedWholesaleQty,
                                batchNumber = if (isService) null else batchNumberStr.trim().ifBlank { null },
                                expiryDate = if (isService) null else expiryDateStr.trim().ifBlank { null },
                                showInOnlineStore = showInOnlineStore,
                                isTaxIncluded = isTaxIncluded,
                                onlinePrice = onlinePriceStr.toDoubleOrNull()?.takeIf { it > 0.0 },
                                categoryId = selectedCategoryId,
                                categoryName = selectedCategoryName,
                                itemType = if (isService) "service" else "product",
                                mrp = mrpStr.toDoubleOrNull()?.takeIf { it > 0.0 },
                                description = descriptionStr.trim().ifBlank { null },
                                alternateUnit = alternateUnitStr.trim().uppercase().ifBlank { null },
                                unitConversionRate = unitConversionRateStr.toDoubleOrNull()?.takeIf { it > 0.0 },
                                serverProductId = product?.serverProductId,
                                createdAt = product?.createdAt ?: com.digitalchopda.shared.currentEpochMillis()
                            )
                        )
                    },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandPrimaryBlue,
                        contentColor = Color.White
                    )
                ) {
                    Text(if (isEditing) "SAVE" else "ADD PRODUCT", fontWeight = FontWeight.Bold)
                }
            }
        }
    ) {
        if (errorMessage != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(RubyUdhar.copy(alpha = 0.1f))
                            .border(1.dp, RubyUdhar.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = errorMessage ?: "",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = RubyUdhar,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Item Type Toggle (Product vs Service)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("product" to "Product (Goods)", "service" to "Service (Non-Stock)").forEach { (typeKey, label) ->
                        val active = itemType == typeKey
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (active) BrandPrimaryBlue else ElevatedSlate)
                                .border(1.dp, if (active) BrandPrimaryBlue else BorderStrokeDark, RoundedCornerShape(12.dp))
                                .clickable { itemType = typeKey }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (active) Color.White else DarkNavy,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Product Name Field
                Text(
                    text = "${strings.productNameLabel} *",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = DarkNavy,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        errorMessage = null
                    },
                    placeholder = { Text("e.g. Pure Cotton Shahi Saree 6.3m", color = TextSubtle) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandPrimaryBlue,
                        unfocusedBorderColor = ChopdaBorder,
                        focusedContainerColor = ChopdaSurfaceVariant,
                        unfocusedContainerColor = ChopdaSurfaceVariant,
                        focusedTextColor = DarkNavy,
                        unfocusedTextColor = DarkNavy
                    ),
                    shape = RoundedCornerShape(14.dp)
                )

                Spacer(modifier = Modifier.height(14.dp))

                // HSN Code Field (with Auto-GST Detection)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "HSN Code",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = DarkNavy,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    )
                    if (autoGstNotice != null) {
                        ChopdaPillBadge(
                            text = autoGstNotice ?: "",
                            containerColor = BrandAccentSoft,
                            contentColor = BrandPrimaryBlue
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = hsnCode,
                    onValueChange = { inputHsn ->
                        hsnCode = inputHsn
                        errorMessage = null
                        val detected = inferGstRateFromHsn(inputHsn)
                        if (detected != null && !userManuallySetGst) {
                            selectedGstRate = detected
                            autoGstNotice = "✓ Auto-selected ${detected.toInt()}% GST"
                            val p = priceStr.toDoubleOrNull()
                            if (p != null) {
                                val f = p * (1.0 + detected / 100.0)
                                finalPriceStr = formatPriceValue(f)
                            }
                        } else {
                            autoGstNotice = null
                        }
                    },
                    placeholder = { Text("e.g. 5208 (Textiles) or 8471 (Computers)", color = TextSubtle) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandPrimaryBlue,
                        unfocusedBorderColor = ChopdaBorder,
                        focusedContainerColor = ChopdaSurfaceVariant,
                        unfocusedContainerColor = ChopdaSurfaceVariant,
                        focusedTextColor = DarkNavy,
                        unfocusedTextColor = DarkNavy
                    ),
                    shape = RoundedCornerShape(14.dp)
                )

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "HSN classifies product for GST. GST rate updates automatically upon entering HSN.",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSubtle, fontSize = 11.sp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // GST Rate % Selector
                Text(
                    text = "GST Rate (Tax Slab)",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = DarkNavy,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    commonGstRates.forEach { rate ->
                        val isSelected = selectedGstRate == rate
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) BrandPrimaryBlue else ElevatedSlate)
                                .border(
                                    1.dp,
                                    if (isSelected) BrandPrimaryBlue else BorderStrokeDark,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    userManuallySetGst = true
                                    selectedGstRate = rate
                                    autoGstNotice = null
                                    val p = priceStr.toDoubleOrNull()
                                    if (p != null) {
                                        val f = p * (1.0 + rate / 100.0)
                                        finalPriceStr = formatPriceValue(f)
                                    }
                                }
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${rate.toInt()}%",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = if (isSelected) Color.White else DarkNavy,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 13.sp
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Real-time Pricing Row: Base Price & Final Price (with GST)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Base Price Field (Excl. GST)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Price (Base) *",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = DarkNavy,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = priceStr,
                            onValueChange = { raw ->
                                val filtered = raw.filter { ch -> ch.isDigit() || ch == '.' }
                                if (filtered.count { it == '.' } <= 1) {
                                    priceStr = filtered
                                    errorMessage = null
                                    val p = filtered.toDoubleOrNull()
                                    if (p != null) {
                                        val f = p * (1.0 + selectedGstRate / 100.0)
                                        finalPriceStr = formatPriceValue(f)
                                    } else if (filtered.isBlank()) {
                                        finalPriceStr = ""
                                    }
                                }
                            },
                            placeholder = { Text("e.g. 1000", color = TextSubtle) },
                            prefix = { Text("₹ ", fontWeight = FontWeight.Bold, color = DarkNavy) },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal,
                                imeAction = ImeAction.Next
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandPrimaryBlue,
                                unfocusedBorderColor = ChopdaBorder,
                                focusedContainerColor = ChopdaSurfaceVariant,
                                unfocusedContainerColor = ChopdaSurfaceVariant,
                                focusedTextColor = DarkNavy,
                                unfocusedTextColor = DarkNavy
                            ),
                            shape = RoundedCornerShape(14.dp)
                        )
                    }

                    // Final Price Field (with GST)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Final Price (with GST) *",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = DarkNavy,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = finalPriceStr,
                            onValueChange = { raw ->
                                val filtered = raw.filter { ch -> ch.isDigit() || ch == '.' }
                                if (filtered.count { it == '.' } <= 1) {
                                    finalPriceStr = filtered
                                    errorMessage = null
                                    val f = filtered.toDoubleOrNull()
                                    if (f != null) {
                                        // Base price = Final Price / (1 + GST%)
                                        val p = f / (1.0 + selectedGstRate / 100.0)
                                        priceStr = formatPriceValue(p)
                                    } else if (filtered.isBlank()) {
                                        priceStr = ""
                                    }
                                }
                            },
                            placeholder = { Text("e.g. 1180", color = TextSubtle) },
                            prefix = { Text("₹ ", fontWeight = FontWeight.Bold, color = DarkNavy) },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal,
                                imeAction = ImeAction.Done
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandPrimaryBlue,
                                unfocusedBorderColor = ChopdaBorder,
                                focusedContainerColor = ChopdaSurfaceVariant,
                                unfocusedContainerColor = ChopdaSurfaceVariant,
                                focusedTextColor = DarkNavy,
                                unfocusedTextColor = DarkNavy
                            ),
                            shape = RoundedCornerShape(14.dp)
                        )
                    }
                }

                // Tax-inclusive pricing toggle (matches Web AddEditProductModal)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ElevatedSlate)
                        .border(1.dp, BorderStrokeDark, RoundedCornerShape(12.dp))
                        .clickable { isTaxIncluded = !isTaxIncluded }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Prices include GST",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = DarkNavy
                            )
                        )
                        Text(
                            text = if (isTaxIncluded) "Catalog selling price is GST-inclusive" else "GST is added on top of base price",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = TextSubtle,
                                fontSize = 11.sp
                            )
                        )
                    }
                    Switch(
                        checked = isTaxIncluded,
                        onCheckedChange = { isTaxIncluded = it }
                    )
                }

                // Real-time Calculation Breakdown Card
                val liveBase = priceStr.toDoubleOrNull() ?: 0.0
                val liveGstAmount = liveBase * (selectedGstRate / 100.0)
                val liveFinal = liveBase + liveGstAmount

                if (liveBase > 0) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(BrandAccentSoft)
                            .border(1.dp, BrandPrimaryBlueBorder, RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "REAL-TIME TAX BREAKDOWN",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = BrandPrimaryBlue,
                                        fontSize = 10.sp,
                                        letterSpacing = 0.5.sp
                                    )
                                )
                                Text(
                                    text = "${selectedGstRate.toInt()}% GST",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = BrandPrimaryBlue,
                                        fontSize = 11.sp
                                    )
                                )
                            }
                            HorizontalDivider(color = BrandPrimaryBlueBorder, thickness = 1.dp)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Base ₹${com.digitalchopda.shared.platformFormatDecimal(liveBase, 2)} + Tax ₹${com.digitalchopda.shared.platformFormatDecimal(liveGstAmount, 2)}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = TextSubtle,
                                        fontSize = 11.sp
                                    )
                                )
                                Text(
                                    text = "= Final ₹${com.digitalchopda.shared.platformFormatDecimal(liveFinal, 2)}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.Black,
                                        color = DarkNavy,
                                        fontSize = 12.sp
                                    )
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Unit of Measurement Selector
                Text(
                    text = strings.unitLabel,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = DarkNavy,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    commonUnits.forEach { u ->
                        val isSelected = selectedUnit.equals(u, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) BrandAccentSoft else ElevatedSlate)
                                .border(
                                    1.dp,
                                    if (isSelected) BrandPrimaryBlue else BorderStrokeDark,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { selectedUnit = u }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = u,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (isSelected) BrandPrimaryBlue else DarkNavy,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 12.sp
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Category Selector + Quick Add
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Category",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = DarkNavy,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    )
                    if (onCreateCategory != null) {
                        Text(
                            text = if (showNewCatInput) "Cancel" else "+ New Category",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = BrandPrimaryBlue,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.clickable { showNewCatInput = !showNewCatInput }
                        )
                    }
                }
                if (showNewCatInput && onCreateCategory != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newCategoryName,
                            onValueChange = { newCategoryName = it },
                            placeholder = { Text("Category name", color = TextSubtle) },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        Button(
                            onClick = {
                                if (newCategoryName.isNotBlank()) {
                                    dialogScope.launch {
                                        val res = onCreateCategory(newCategoryName.trim())
                                        res.getOrNull()?.let { created ->
                                            localCategories = (localCategories + created).distinctBy { it.id }
                                            selectedCategoryId = created.id
                                            selectedCategoryName = created.name
                                            newCategoryName = ""
                                            showNewCatInput = false
                                        }
                                    }
                                }
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("Add") }
                    }
                }
                if (localCategories.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val isNone = selectedCategoryId == null
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isNone) BrandAccentSoft else ElevatedSlate)
                                .border(1.dp, if (isNone) BrandPrimaryBlue else BorderStrokeDark, RoundedCornerShape(12.dp))
                                .clickable {
                                    selectedCategoryId = null
                                    selectedCategoryName = null
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "General",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (isNone) BrandPrimaryBlue else DarkNavy,
                                    fontWeight = if (isNone) FontWeight.Bold else FontWeight.Medium
                                )
                            )
                        }
                        localCategories.filter { it.name.trim().isNotEmpty() && it.name.trim() !in listOf("-", "—") }.forEach { cat ->
                            val isCatSel = selectedCategoryId == cat.id
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isCatSel) BrandAccentSoft else ElevatedSlate)
                                    .border(1.dp, if (isCatSel) BrandPrimaryBlue else BorderStrokeDark, RoundedCornerShape(12.dp))
                                    .clickable {
                                        selectedCategoryId = cat.id
                                        selectedCategoryName = cat.name
                                    }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = cat.name,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (isCatSel) BrandPrimaryBlue else DarkNavy,
                                        fontWeight = if (isCatSel) FontWeight.Bold else FontWeight.Medium
                                    )
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Collapsible Section 1: Cost Price, Stock & Barcode/SKU
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ElevatedSlate)
                        .border(1.dp, BorderStrokeDark, RoundedCornerShape(12.dp))
                        .clickable { showStockPricingSection = !showStockPricingSection }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Cost Price, Stock & Barcode",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = DarkNavy,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "Purchase rate, opening stock, low-stock alert, SKU",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 11.sp)
                        )
                    }
                    Icon(
                        imageVector = if (showStockPricingSection) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = DarkNavy
                    )
                }

                AnimatedVisibility(visible = showStockPricingSection) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Purchase / Cost Price", style = MaterialTheme.typography.labelSmall.copy(color = DarkNavy, fontWeight = FontWeight.Bold))
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = purchasePriceStr,
                                    onValueChange = { purchasePriceStr = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                    placeholder = { Text("0.00", color = TextSubtle) },
                                    prefix = { Text("₹ ", color = DarkNavy, fontWeight = FontWeight.Bold) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                                    colors = fieldColors,
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("MRP (Optional)", style = MaterialTheme.typography.labelSmall.copy(color = DarkNavy, fontWeight = FontWeight.Bold))
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = mrpStr,
                                    onValueChange = { mrpStr = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                    placeholder = { Text("0.00", color = TextSubtle) },
                                    prefix = { Text("₹ ", color = DarkNavy, fontWeight = FontWeight.Bold) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                                    colors = fieldColors,
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        if (itemType != "service") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Low Stock Alert", style = MaterialTheme.typography.labelSmall.copy(color = DarkNavy, fontWeight = FontWeight.Bold))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    OutlinedTextField(
                                        value = minStockAlertStr,
                                        onValueChange = { minStockAlertStr = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                        placeholder = { Text("5", color = TextSubtle) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                                        colors = fieldColors,
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                if (!isEditing) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Opening Stock ($selectedUnit)", style = MaterialTheme.typography.labelSmall.copy(color = DarkNavy, fontWeight = FontWeight.Bold))
                                        Spacer(modifier = Modifier.height(4.dp))
                                        OutlinedTextField(
                                            value = openingStockStr,
                                            onValueChange = { openingStockStr = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                            placeholder = { Text("0", color = TextSubtle) },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                                            colors = fieldColors,
                                            singleLine = true,
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Alternate Unit (Opt.)", style = MaterialTheme.typography.labelSmall.copy(color = DarkNavy, fontWeight = FontWeight.Bold))
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = alternateUnitStr,
                                    onValueChange = { alternateUnitStr = it.uppercase() },
                                    placeholder = { Text("e.g. BOX", color = TextSubtle) },
                                    colors = fieldColors,
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Conversion Rate", style = MaterialTheme.typography.labelSmall.copy(color = DarkNavy, fontWeight = FontWeight.Bold))
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = unitConversionRateStr,
                                    onValueChange = { unitConversionRateStr = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                    placeholder = { Text("e.g. 12", color = TextSubtle) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                                    colors = fieldColors,
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text("Description / Specification", style = MaterialTheme.typography.labelSmall.copy(color = DarkNavy, fontWeight = FontWeight.Bold))
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = descriptionStr,
                                onValueChange = { descriptionStr = it },
                                placeholder = { Text("Optional catalog description...", color = TextSubtle) },
                                colors = fieldColors,
                                maxLines = 2,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("SKU / Item Code", style = MaterialTheme.typography.labelSmall.copy(color = DarkNavy, fontWeight = FontWeight.Bold))
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = skuStr,
                                    onValueChange = { skuStr = it },
                                    placeholder = { Text("e.g. SKU-101", color = TextSubtle) },
                                    colors = fieldColors,
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Barcode", style = MaterialTheme.typography.labelSmall.copy(color = DarkNavy, fontWeight = FontWeight.Bold))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            text = "Scan",
                                            style = MaterialTheme.typography.labelSmall.copy(color = EmeraldJama, fontWeight = FontWeight.Bold),
                                            modifier = Modifier.clickable { showBarcodeScanner = true }
                                        )
                                        Text(
                                            text = "Gen EAN",
                                            style = MaterialTheme.typography.labelSmall.copy(color = BrandPrimaryBlue, fontWeight = FontWeight.Bold),
                                            modifier = Modifier.clickable {
                                                val rnd = (100000000000L..999999999999L).random()
                                                barcodeStr = "8$rnd"
                                            }
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = barcodeStr,
                                    onValueChange = { barcodeStr = it },
                                    placeholder = { Text("EAN / Scan", color = TextSubtle) },
                                    colors = fieldColors,
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Collapsible Section 2: Wholesale, Batch & Online Storefront
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ElevatedSlate)
                        .border(1.dp, BorderStrokeDark, RoundedCornerShape(12.dp))
                        .clickable { showStoreBatchSection = !showStoreBatchSection }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Wholesale, Batch & Online Store",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = DarkNavy,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "Wholesale tier, batch/expiry, storefront promo price",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 11.sp)
                        )
                    }
                    Icon(
                        imageVector = if (showStoreBatchSection) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = DarkNavy
                    )
                }

                AnimatedVisibility(visible = showStoreBatchSection) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Wholesale Price", style = MaterialTheme.typography.labelSmall.copy(color = DarkNavy, fontWeight = FontWeight.Bold))
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = wholesalePriceStr,
                                    onValueChange = { wholesalePriceStr = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                    placeholder = { Text("Optional", color = TextSubtle) },
                                    prefix = { Text("₹ ", color = DarkNavy, fontWeight = FontWeight.Bold) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                                    colors = fieldColors,
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Min Wholesale Qty", style = MaterialTheme.typography.labelSmall.copy(color = DarkNavy, fontWeight = FontWeight.Bold))
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = wholesaleQtyStr,
                                    onValueChange = { wholesaleQtyStr = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                    placeholder = { Text("e.g. 10", color = TextSubtle) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                                    colors = fieldColors,
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Batch Number", style = MaterialTheme.typography.labelSmall.copy(color = DarkNavy, fontWeight = FontWeight.Bold))
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = batchNumberStr,
                                    onValueChange = { batchNumberStr = it },
                                    placeholder = { Text("Optional", color = TextSubtle) },
                                    colors = fieldColors,
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Expiry (YYYY-MM-DD)", style = MaterialTheme.typography.labelSmall.copy(color = DarkNavy, fontWeight = FontWeight.Bold))
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = expiryDateStr,
                                    onValueChange = { expiryDateStr = it },
                                    placeholder = { Text("2027-12-31", color = TextSubtle) },
                                    colors = fieldColors,
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Show in Online Storefront", style = MaterialTheme.typography.labelMedium.copy(color = DarkNavy, fontWeight = FontWeight.Bold))
                                Text("Visible to buyers on your /store catalog", style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 11.sp))
                            }
                            Switch(checked = showInOnlineStore, onCheckedChange = { showInOnlineStore = it })
                        }

                        if (showInOnlineStore) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text("Online Promo Price (Optional)", style = MaterialTheme.typography.labelSmall.copy(color = DarkNavy, fontWeight = FontWeight.Bold))
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = onlinePriceStr,
                                    onValueChange = { onlinePriceStr = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                    placeholder = { Text("Defaults to Base Price", color = TextSubtle) },
                                    prefix = { Text("₹ ", color = DarkNavy, fontWeight = FontWeight.Bold) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                                    colors = fieldColors,
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

    if (showBarcodeScanner) {
        com.digitalchopda.shared.presentation.billing.BarcodeScannerDialog(
            onDismiss = { showBarcodeScanner = false },
            onBarcodeScanned = { scanned ->
                barcodeStr = scanned
                showBarcodeScanner = false
            }
        )
    }
    }
}
