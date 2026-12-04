
package com.group8.domnok_kafe.ui.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.group8.domnok_kafe.data.model.Drink
import com.group8.domnok_kafe.ui.cart.CartItem
import com.group8.domnok_kafe.ui.customize.DrinkDetailSheet
import com.group8.domnok_kafe.ui.theme.DomNokColors

@Composable
fun MenuScreen(
    viewModel: MenuViewModel,
    cartCount: Int,
    onCartClick: () -> Unit,
    onOrdersClick: () -> Unit,
    onAddToCart: (CartItem) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedDrink by remember { mutableStateOf<Drink?>(null) }
    var branchExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DomNokColors.CreamBackground)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "DomNok kafe",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = DomNokColors.EspressoDark
                )
                Text(
                    "Coffee made with care",
                    style = MaterialTheme.typography.bodySmall,
                    color = DomNokColors.MutedTaupe
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onOrdersClick) {
                    Text("Orders")
                }
                BadgedBox(
                    badge = {
                        if (cartCount > 0) {
                            Badge { Text(cartCount.toString()) }
                        }
                    }
                ) {
                    IconButton(onClick = onCartClick) {
                        Icon(
                            Icons.Default.ShoppingCart,
                            contentDescription = "Shopping cart",
                            tint = DomNokColors.EspressoDark
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                bottom = 100.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    "Good coffee, good day!",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = DomNokColors.EspressoDark
                )
                Text(
                    "Choose your favorite drink.",
                    color = DomNokColors.MutedTaupe
                )
            }

            // Branch selector
            item {
                Box {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { branchExpanded = true },
                        colors = CardDefaults.cardColors(
                            containerColor = DomNokColors.PaperWhite
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(
                                "PICKUP BRANCH",
                                style = MaterialTheme.typography.labelSmall,
                                color = DomNokColors.MutedTaupe
                            )
                            Text(
                                state.selectedBranch,
                                fontWeight = FontWeight.SemiBold,
                                color = DomNokColors.EspressoDark
                            )
                            Text(
                                "Tap to change branch",
                                style = MaterialTheme.typography.bodySmall,
                                color = DomNokColors.RoastBrown
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = branchExpanded,
                        onDismissRequest = { branchExpanded = false }
                    ) {
                        state.branches.forEach { branch ->
                            DropdownMenuItem(
                                text = { Text(branch) },
                                onClick = {
                                    viewModel.selectBranch(branch)
                                    branchExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            // Search
            item {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = viewModel::updateSearchQuery,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search coffee and drinks...") },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = "Search")
                    },
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            TextButton(onClick = viewModel::clearSearch) {
                                Text("Clear")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp)
                )
            }

            // Categories
            item {
                Text(
                    "Categories",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = DomNokColors.EspressoDark
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.categories) { category ->
                        FilterChip(
                            selected = state.selectedCategory == category,
                            onClick = { viewModel.selectCategory(category) },
                            label = { Text(category) }
                        )
                    }
                }
            }

            // Featured drink
            if (state.featuredDrink != null) {
                item {
                    val featured = state.featuredDrink!!
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedDrink = featured },
                        colors = CardDefaults.cardColors(
                            containerColor = DomNokColors.PromoGold
                        ),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column(Modifier.padding(20.dp)) {
                            Text(
                                "TODAY'S FAVORITE",
                                style = MaterialTheme.typography.labelSmall,
                                color = DomNokColors.EspressoDark
                            )
                            Text(
                                featured.name,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = DomNokColors.EspressoDark
                            )
                            Text(featured.subtitle)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "From $${"%.2f".format(featured.priceSmall)}",
                                fontWeight = FontWeight.Bold
                            )
                            Text("Tap to customize")
                        }
                    }
                }
            }

            item {
                Text(
                    state.selectedCategory,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = DomNokColors.EspressoDark
                )
            }

            if (state.isLoading) {
                item {
                    Box(
                        Modifier.fillMaxWidth().padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            } else if (state.errorMessage != null) {
                item {
                    Text(
                        state.errorMessage ?: "Unable to load menu",
                        color = DomNokColors.ErrorRed
                    )
                }
            } else if (state.isEmpty) {
                item {
                    Text(
                        "No drinks found. Please try another category or search.",
                        color = DomNokColors.MutedTaupe
                    )
                }
            } else {
                items(state.drinks, key = { it.id }) { drink ->
                    DrinkMenuCard(
                        drink = drink,
                        onClick = { selectedDrink = drink }
                    )
                }
            }
        }
    }

    selectedDrink?.let { drink ->
        DrinkDetailSheet(
            drink = drink,
            onDismiss = { selectedDrink = null },
            onAddToCart = onAddToCart
        )
    }
}

@Composable
private fun DrinkMenuCard(
    drink: Drink,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = drink.inStock, onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = DomNokColors.PaperWhite
        )
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .background(
                        DomNokColors.WarmSand,
                        RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    drink.name.take(1).uppercase(),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = DomNokColors.RoastBrown
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    drink.name,
                    fontWeight = FontWeight.Bold,
                    color = DomNokColors.EspressoDark
                )
                Text(
                    drink.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = DomNokColors.MutedTaupe
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "From $${"%.2f".format(drink.priceSmall)}",
                    fontWeight = FontWeight.SemiBold,
                    color = DomNokColors.RoastBrown
                )
            }

            Text(
                if (drink.inStock) "View" else "Sold out",
                style = MaterialTheme.typography.labelMedium,
                color = if (drink.inStock) DomNokColors.RoastBrown
                else DomNokColors.ErrorRed
            )
        }
    }
}
