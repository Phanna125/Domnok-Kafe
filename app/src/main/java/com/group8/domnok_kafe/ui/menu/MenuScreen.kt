package com.group8.domnok_kafe.ui.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.group8.domnok_kafe.core.components.DrinkArtwork
import com.group8.domnok_kafe.core.components.formatUsd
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
    onAddToCart: (CartItem) -> Unit,
    onSignOut: () -> Unit = {}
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
                    Text("Orders", color = DomNokColors.RoastBrown)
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
                IconButton(onClick = onSignOut) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = "Sign out",
                        tint = DomNokColors.RoastBrown
                    )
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
                                Text("Clear", color = DomNokColors.RoastBrown)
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
            state.featuredDrink?.let { featured ->
                item {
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
                            Text(featured.subtitle, color = DomNokColors.EspressoDark)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "From ${formatUsd(featured.priceSmall)}",
                                fontWeight = FontWeight.Bold,
                                color = DomNokColors.EspressoDark
                            )
                            Text("Tap to customize", color = DomNokColors.RoastBrown)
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
                        CircularProgressIndicator(color = DomNokColors.RoastBrown)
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
            DrinkArtwork(
                imageKey = drink.imageKey,
                modifier = Modifier.size(76.dp),
                cornerRadius = 14.dp
            )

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
                    "From ${formatUsd(drink.priceSmall)}",
                    fontWeight = FontWeight.SemiBold,
                    color = DomNokColors.RoastBrown
                )
            }

            Text(
                if (drink.inStock) "View" else "Sold out",
                style = MaterialTheme.typography.labelMedium,
                color = if (drink.inStock) DomNokColors.RoastBrown else DomNokColors.ErrorRed
            )
        }
    }
}
