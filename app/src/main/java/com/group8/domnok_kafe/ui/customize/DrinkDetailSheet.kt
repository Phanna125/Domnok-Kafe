package com.group8.domnok_kafe.ui.customize

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.group8.domnok_kafe.data.model.Drink
import com.group8.domnok_kafe.ui.cart.CartItem
import com.group8.domnok_kafe.ui.cart.round2

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DrinkDetailSheet(
    drink: Drink,
    onDismiss: () -> Unit,
    onAddToCart: (CartItem) -> Unit
) {
    var size by remember { mutableStateOf(DrinkSize.SMALL) }
    var temp by remember { mutableStateOf(DrinkTemperature.ICED) }
    var sugar by remember { mutableStateOf(SugarLevels.DEFAULT) }
    var ice by remember { mutableStateOf(IceLevels.DEFAULT) }
    var qty by remember { mutableIntStateOf(1) }

    // Hot drinks never get ice.
    val iceLocked = temp == DrinkTemperature.HOT
    val effectiveIce = if (iceLocked) IceLevels.NONE else ice

    val unitPrice = round2(drink.priceUsd + size.extraUsd)
    val total = round2(unitPrice * qty)

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    model = drink.imageUrl,
                    contentDescription = drink.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(72.dp).clip(RoundedCornerShape(16.dp))
                )
                Column {
                    Text(drink.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Text("From $${"%.2f".format(drink.priceUsd)}", style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            OptionGroup("Size") {
                DrinkSize.entries.forEach {
                    FilterChip(
                        selected = size == it, onClick = { size = it },
                        label = { Text(if (it.extraUsd > 0) "${it.label} +$${"%.2f".format(it.extraUsd)}" else it.label) }
                    )
                }
            }
            OptionGroup("Temperature") {
                DrinkTemperature.entries.forEach {
                    FilterChip(selected = temp == it, onClick = { temp = it }, label = { Text(it.label) })
                }
            }
            OptionGroup("Sugar") {
                SugarLevels.all.forEach {
                    FilterChip(selected = sugar == it, onClick = { sugar = it }, label = { Text(it) })
                }
            }
            OptionGroup("Ice") {
                IceLevels.all.forEach {
                    FilterChip(
                        selected = effectiveIce == it,
                        onClick = { ice = it },
                        enabled = !iceLocked,
                        label = { Text(it) }
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()) {
                Text("Quantity", style = MaterialTheme.typography.titleSmall)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilledTonalIconButton(onClick = { if (qty > 1) qty-- }, enabled = qty > 1) {
                        Icon(Icons.Filled.Remove, contentDescription = "Decrease quantity")
                    }
                    Text("$qty", Modifier.padding(horizontal = 16.dp), style = MaterialTheme.typography.titleMedium)
                    FilledTonalIconButton(onClick = { if (qty < 20) qty++ }) {
                        Icon(Icons.Filled.Add, contentDescription = "Increase quantity")
                    }
                }
            }

            Button(
                onClick = {
                    onAddToCart(
                        CartItem(
                            drinkId = drink.id,
                            drinkName = drink.name,
                            imageUrl = drink.imageUrl,
                            size = size.label,
                            temperature = temp.label,
                            sugar = sugar,
                            ice = effectiveIce,
                            quantity = qty,
                            unitPriceUsd = unitPrice
                        )
                    )
                    onDismiss()
                },
                enabled = drink.inStock,
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text(if (drink.inStock) "Add to cart · $${"%.2f".format(total)}" else "Out of stock")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OptionGroup(title: String, chips: @Composable FlowRowScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), content = chips)
    }
}
