package com.group8.domnok_kafe.ui.cart

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
// REMOVED: import coil.compose.AsyncImage

/**
 * @param onCheckout called with the cart total in USD; navigate to Checkout (Nim Cheyseth's screen).
 *                   Checkout reads items via cartViewModel.toOrderItems().
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    cartViewModel: CartViewModel,
    onBack: () -> Unit,
    onBrowseMenu: () -> Unit,
    onCheckout: (totalUsd: Double) -> Unit
) {
    val state by cartViewModel.state.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Your cart") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (!state.isEmpty) {
                        TextButton(onClick = cartViewModel::clear) { Text("Clear") }
                    }
                }
            )
        },
        bottomBar = { if (!state.isEmpty) SummaryBar(state, onCheckout) }
    ) { padding ->
        if (state.isEmpty) {
            EmptyCart(Modifier.padding(padding), onBrowseMenu)
        } else {
            LazyColumn(
                Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.items, key = { it.lineId }) { item ->
                    CartLine(
                        item,
                        onInc = { cartViewModel.increment(item.lineId) },
                        onDec = { cartViewModel.decrement(item.lineId) },
                        onRemove = { cartViewModel.remove(item.lineId) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CartLine(item: CartItem, onInc: () -> Unit, onDec: () -> Unit, onRemove: () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {

            // Replaced AsyncImage with Placeholder Box
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = item.drinkName.take(1).uppercase(),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.Top) {
                    Text(item.drinkName, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold)
                    IconButton(onClick = onRemove, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Filled.Delete, contentDescription = "Remove ${item.drinkName}")
                    }
                }
                Text(item.optionsSummary, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FilledTonalIconButton(onClick = onDec, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Filled.Remove, contentDescription = "Decrease quantity")
                        }
                        Text("${item.quantity}", Modifier.padding(horizontal = 12.dp),
                            style = MaterialTheme.typography.titleMedium)
                        FilledTonalIconButton(onClick = onInc, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Filled.Add, contentDescription = "Increase quantity")
                        }
                    }
                    Text("$${"%.2f".format(item.lineTotalUsd)}", style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun SummaryBar(state: CartUiState, onCheckout: (Double) -> Unit) {
    Surface(tonalElevation = 3.dp, shadowElevation = 8.dp) {
        Column(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            state.items.forEach {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${it.quantity} × ${it.drinkName} (${it.size})", style = MaterialTheme.typography.bodyMedium)
                    Text("$${"%.2f".format(it.lineTotalUsd)}", style = MaterialTheme.typography.bodyMedium)
                }
            }
            HorizontalDivider()
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Total (${state.totalCups} ${if (state.totalCups == 1) "cup" else "cups"})",
                    style = MaterialTheme.typography.titleMedium)
                Text("$${"%.2f".format(state.totalUsd)}", style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold)
            }
            Button(onClick = { onCheckout(state.totalUsd) }, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                Text("Go to checkout")
            }
        }
    }
}

@Composable
private fun EmptyCart(modifier: Modifier, onBrowseMenu: () -> Unit) {
    Column(
        modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Your cart is empty", style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text("Pick a drink from the menu to start your order.", textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(20.dp))
        Button(onClick = onBrowseMenu) { Text("Browse menu") }
    }
}