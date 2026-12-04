package com.group8.domnok_kafe.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.group8.domnok_kafe.data.model.Drink
import com.group8.domnok_kafe.data.model.DrinkCategories
import com.group8.domnok_kafe.data.model.OrderStatuses
import com.group8.domnok_kafe.ui.theme.DomNokColors
import java.text.NumberFormat
import java.util.Locale

private val ADMIN_ARTWORK_KEYS = listOf(
    "iced_latte",
    "iced_americano",
    "cappuccino",
    "mocha",
    "matcha_latte",
    "thai_milk_tea",
    "mocha_frappe",
    "butter_croissant"
)

internal fun formatAdminUsd(amount: Double): String =
    NumberFormat.getCurrencyInstance(Locale.US).format(amount)

/**
 * Renders the Menu catalog management section inside AdminDashboardScreen's LazyColumn.
 */
internal fun LazyListScope.manageMenuSection(
    drinks: List<Drink>,
    isSaving: Boolean,
    onSeedSampleDrinks: () -> Unit,
    onToggleStock: (Drink) -> Unit,
    onOpenAddDialog: () -> Unit,
    onOpenEditDialog: (Drink) -> Unit
) {
    item {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Café menu catalog",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = DomNokColors.EspressoDark
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (drinks.isEmpty()) {
                    OutlinedButton(
                        enabled = !isSaving,
                        onClick = onSeedSampleDrinks,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, DomNokColors.RoastBrown),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "Seed 13",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = DomNokColors.RoastBrown
                        )
                    }
                }
                Button(
                    onClick = onOpenAddDialog,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DomNokColors.EspressoDark,
                        contentColor = DomNokColors.CreamBackground
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add drink", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    if (drinks.isEmpty()) {
        item {
            AdminEmptyCard("Menu catalog is empty. Tap Seed 13 for sample café items or Add drink.")
        }
    } else {
        items(drinks, key = { it.id }) { drink ->
            AdminMenuCard(
                drink = drink,
                onToggleAvailable = { onToggleStock(drink) },
                onEdit = { onOpenEditDialog(drink) }
            )
        }
    }
}

@Composable
private fun AdminMenuCard(
    drink: Drink,
    onToggleAvailable: () -> Unit,
    onEdit: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = DomNokColors.PaperWhite,
        border = BorderStroke(1.dp, DomNokColors.BorderWarm),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AdminDrinkArtwork(
                imageKey = drink.imageKey,
                modifier = Modifier.size(64.dp),
                cornerRadius = 12.dp
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = drink.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DomNokColors.EspressoDark
                    )
                    if (!drink.inStock) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(100))
                                .background(DomNokColors.ErrorRed.copy(alpha = 0.12f))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "Hidden",
                                fontSize = 10.sp,
                                color = DomNokColors.ErrorRed,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
                Text(
                    text = "${drink.category} · ${formatAdminUsd(drink.priceSmall)} / ${formatAdminUsd(drink.priceMedium)} / ${formatAdminUsd(drink.priceLarge)}",
                    fontSize = 12.sp,
                    color = DomNokColors.MutedTaupe
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Switch(
                        checked = drink.inStock,
                        onCheckedChange = { onToggleAvailable() },
                        colors = adminSwitchColors()
                    )
                    Text(
                        text = if (drink.inStock) "In stock" else "Unavailable",
                        fontSize = 11.sp,
                        color = if (drink.inStock) DomNokColors.CompletedText else DomNokColors.ErrorRed,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    TextButton(onClick = onEdit) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp),
                            tint = DomNokColors.RoastBrown
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Edit",
                            fontSize = 12.sp,
                            color = DomNokColors.RoastBrown,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun AdminMenuEditorDialog(
    editingDrink: Drink?,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (Drink) -> Unit
) {
    var name by remember(editingDrink) { mutableStateOf(editingDrink?.name.orEmpty()) }
    var subtitle by remember(editingDrink) { mutableStateOf(editingDrink?.subtitle.orEmpty()) }
    var description by remember(editingDrink) { mutableStateOf(editingDrink?.description.orEmpty()) }
    var category by remember(editingDrink) { mutableStateOf(editingDrink?.category ?: DrinkCategories.COFFEE) }
    var priceSmall by remember(editingDrink) {
        mutableStateOf(editingDrink?.let { String.format(Locale.US, "%.2f", it.priceSmall) } ?: "3.00")
    }
    var priceMedium by remember(editingDrink) {
        mutableStateOf(editingDrink?.let { String.format(Locale.US, "%.2f", it.priceMedium) } ?: "3.50")
    }
    var priceLarge by remember(editingDrink) {
        mutableStateOf(editingDrink?.let { String.format(Locale.US, "%.2f", it.priceLarge) } ?: "4.00")
    }
    var supportsHot by remember(editingDrink) { mutableStateOf(editingDrink?.supportsHot ?: true) }
    var supportsIced by remember(editingDrink) { mutableStateOf(editingDrink?.supportsIced ?: true) }
    var favorite by remember(editingDrink) { mutableStateOf(editingDrink?.favorite ?: false) }
    var inStock by remember(editingDrink) { mutableStateOf(editingDrink?.inStock ?: true) }
    var imageKey by remember(editingDrink) { mutableStateOf(editingDrink?.imageKey ?: "iced_latte") }
    var validationError by remember(editingDrink) { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DomNokColors.PaperWhite,
        title = {
            Text(
                text = if (editingDrink == null) "Add menu item" else "Edit ${editingDrink.name}",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = DomNokColors.EspressoDark
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (validationError != null) {
                    Text(
                        text = validationError.orEmpty(),
                        color = DomNokColors.ErrorRed,
                        fontSize = 12.sp
                    )
                }

                AdminTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = "Drink name",
                    placeholder = "e.g. Coconut Cold Brew"
                )
                AdminTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it },
                    label = "Short tagline",
                    placeholder = "Creamy coconut, smooth cold brew"
                )
                AdminTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = "Description",
                    placeholder = "Full flavor description",
                    singleLine = false
                )

                Text(
                    text = "Category",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = DomNokColors.EspressoDark
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DrinkCategories.ALL.forEach { cat ->
                        AdminSelectablePill(
                            label = cat,
                            selected = category == cat,
                            onClick = { category = cat }
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AdminTextField(
                        value = priceSmall,
                        onValueChange = { priceSmall = it },
                        label = "Small ($)",
                        placeholder = "3.00",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    AdminTextField(
                        value = priceMedium,
                        onValueChange = { priceMedium = it },
                        label = "Med ($)",
                        placeholder = "3.50",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    AdminTextField(
                        value = priceLarge,
                        onValueChange = { priceLarge = it },
                        label = "Large ($)",
                        placeholder = "4.00",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }

                Text(
                    text = "Artwork style",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = DomNokColors.EspressoDark
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ADMIN_ARTWORK_KEYS.forEach { key ->
                        AdminSelectablePill(
                            label = key.replace('_', ' '),
                            selected = imageKey == key,
                            onClick = { imageKey = key }
                        )
                    }
                }

                EditorSwitchRow("Supports Hot", supportsHot) { supportsHot = it }
                EditorSwitchRow("Supports Iced", supportsIced) { supportsIced = it }
                EditorSwitchRow("Featured Favorite", favorite) { favorite = it }
                EditorSwitchRow("Available for Customers", inStock) { inStock = it }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSaving,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DomNokColors.EspressoDark,
                    contentColor = DomNokColors.CreamBackground
                ),
                onClick = {
                    when (
                        val result = AdminViewModel.validateDrinkForm(
                            existingDrink = editingDrink,
                            name = name,
                            subtitle = subtitle,
                            description = description,
                            category = category,
                            priceSmallInput = priceSmall,
                            priceMediumInput = priceMedium,
                            priceLargeInput = priceLarge,
                            supportsHot = supportsHot,
                            supportsIced = supportsIced,
                            favorite = favorite,
                            inStock = inStock,
                            imageKey = imageKey
                        )
                    ) {
                        is DrinkFormValidation.Invalid -> validationError = result.message
                        is DrinkFormValidation.Valid -> {
                            validationError = null
                            onSave(result.drink)
                        }
                    }
                }
            ) {
                Text(if (isSaving) "Saving..." else "Save item", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = DomNokColors.MutedTaupe)
            }
        }
    )
}

@Composable
internal fun AdminEmptyCard(message: String) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = DomNokColors.PaperWhite,
        border = BorderStroke(1.dp, DomNokColors.BorderWarm),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = message,
            color = DomNokColors.MutedTaupe,
            fontSize = 13.sp,
            modifier = Modifier.padding(18.dp)
        )
    }
}

@Composable
internal fun AdminSelectablePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) DomNokColors.EspressoDark else DomNokColors.PaperWhite,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) DomNokColors.EspressoDark else DomNokColors.BorderWarm
        )
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = if (selected) DomNokColors.CreamBackground else DomNokColors.RoastBrown,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
        )
    }
}

@Composable
internal fun AdminOrderStatusBadge(status: String, modifier: Modifier = Modifier) {
    val (bg, fg) = when (status) {
        OrderStatuses.PICKED_UP -> DomNokColors.CompletedBg to DomNokColors.CompletedText
        OrderStatuses.CANCELLED -> DomNokColors.ErrorRed.copy(alpha = 0.12f) to DomNokColors.ErrorRed
        else -> DomNokColors.WarmSand to DomNokColors.RoastBrown
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(100))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = OrderStatuses.labelOf(status),
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = fg
        )
    }
}

@Composable
private fun AdminTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    singleLine: Boolean = true
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = DomNokColors.EspressoDark,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = DomNokColors.MutedTaupe, fontSize = 13.sp) },
            singleLine = singleLine,
            keyboardOptions = keyboardOptions,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = DomNokColors.PaperWhite,
                unfocusedContainerColor = DomNokColors.PaperWhite,
                focusedBorderColor = DomNokColors.EspressoDark,
                unfocusedBorderColor = DomNokColors.BorderWarm,
                focusedTextColor = DomNokColors.EspressoDark,
                unfocusedTextColor = DomNokColors.EspressoDark
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun EditorSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 13.sp, color = DomNokColors.EspressoDark)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = adminSwitchColors()
        )
    }
}

@Composable
private fun adminSwitchColors() = SwitchDefaults.colors(
    checkedThumbColor = DomNokColors.CreamBackground,
    checkedTrackColor = DomNokColors.EspressoDark,
    uncheckedThumbColor = DomNokColors.MutedTaupe,
    uncheckedTrackColor = DomNokColors.WarmSand
)

@Composable
private fun AdminDrinkArtwork(
    imageKey: String,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 12.dp
) {
    val palette = when {
        imageKey.contains("matcha") -> listOf(Color(0xFFE1ECD8), Color(0xFF5D8A4E), Color(0xFFF4F0E6))
        imageKey.contains("frappe") -> listOf(Color(0xFFEBE0D4), Color(0xFF6B4226), Color(0xFFFDF8F2))
        imageKey.contains("tea") || imageKey.contains("peach") ->
            listOf(Color(0xFFF5E3CE), Color(0xFFC86D3B), Color(0xFFFBEAD4))
        imageKey.contains("croissant") || imageKey.contains("muffin") ->
            listOf(Color(0xFFF3E4CE), Color(0xFFB5763C), Color(0xFF75441E))
        else -> listOf(Color(0xFFEEE5D9), Color(0xFF704A35), Color(0xFFF8F4ED))
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(palette[0])
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (imageKey.contains("croissant") || imageKey.contains("muffin")) {
                drawOval(
                    color = palette[1],
                    topLeft = Offset(w * 0.18f, h * 0.30f),
                    size = Size(w * 0.64f, h * 0.42f)
                )
                drawOval(
                    color = palette[2],
                    topLeft = Offset(w * 0.30f, h * 0.38f),
                    size = Size(w * 0.40f, h * 0.24f)
                )
            } else {
                val cupLeft = w * 0.27f
                val cupWidth = w * 0.46f
                val cupTop = h * 0.24f
                val cupHeight = h * 0.60f

                drawLine(
                    color = DomNokColors.EspressoDark,
                    start = Offset(w * 0.56f, h * 0.10f),
                    end = Offset(w * 0.48f, h * 0.50f),
                    strokeWidth = w * 0.055f,
                    cap = StrokeCap.Round
                )
                drawRoundRect(
                    color = palette[1],
                    topLeft = Offset(cupLeft, cupTop),
                    size = Size(cupWidth, cupHeight),
                    cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
                )
                drawRoundRect(
                    color = palette[2],
                    topLeft = Offset(cupLeft, cupTop),
                    size = Size(cupWidth, cupHeight * 0.32f),
                    cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
                )
            }
        }
    }
}
