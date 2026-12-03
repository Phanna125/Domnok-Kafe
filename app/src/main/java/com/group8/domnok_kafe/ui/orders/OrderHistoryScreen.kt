package com.group8.domnok_kafe.ui.orders

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.group8.domnok_kafe.data.model.Order
import com.group8.domnok_kafe.data.model.OrderStatuses

@Composable
fun OrderHistoryScreen(
    userId: String,
    viewModel: OrderViewModel,
    onOrderClick: (String) -> Unit,
    onReorder: (Order) -> Unit,
    modifier: Modifier = Modifier
) {
    val historyFlow = remember(userId) {
        viewModel.observeHistory(userId)
    }

    val state by historyFlow.collectAsStateWithLifecycle()

    when {
        state.isLoading -> {
            Column(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(12.dp))
                Text("Loading your orders...")
            }
        }

        else -> {
            val errorMessage = state.errorMessage

            if (errorMessage != null) {
                Column(
                    modifier = modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            } else {
                OrderHistoryContent(
                    state = state,
                    onOrderClick = onOrderClick,
                    onReorder = onReorder,
                    modifier = modifier
                )
            }
        }
    }
}

@Composable
private fun OrderHistoryContent(
    state: OrderHistoryState,
    onOrderClick: (String) -> Unit,
    onReorder: (Order) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "My Orders",
                style = MaterialTheme.typography.headlineSmall
            )
        }

        item {
            Text(
                text = "Active Orders",
                style = MaterialTheme.typography.titleLarge
            )
        }

        if (state.activeOrders.isEmpty()) {
            item {
                Text(
                    text = "You have no active orders.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(
                items = state.activeOrders,
                key = { it.id }
            ) { order ->
                OrderHistoryCard(
                    order = order,
                    showReorder = false,
                    onClick = { onOrderClick(order.id) },
                    onReorder = {}
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))

            HorizontalDivider()

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Order History",
                style = MaterialTheme.typography.titleLarge
            )
        }

        if (state.pastOrders.isEmpty()) {
            item {
                Text(
                    text = "No previous orders yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(
                items = state.pastOrders,
                key = { it.id }
            ) { order ->
                OrderHistoryCard(
                    order = order,
                    showReorder = true,
                    onClick = { onOrderClick(order.id) },
                    onReorder = { onReorder(order) }
                )
            }
        }
    }
}

@Composable
private fun OrderHistoryCard(
    order: Order,
    showReorder: Boolean,
    onClick: () -> Unit,
    onReorder: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = order.orderCode.ifBlank { order.id },
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = statusLabel(order.orderStatus),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "${order.items.size} item(s)",
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = order.branch,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$${"%.2f".format(order.totalUsd)}",
                    style = MaterialTheme.typography.titleMedium
                )

                if (showReorder) {
                    Button(
                        onClick = onReorder
                    ) {
                        Text("Reorder")
                    }
                }
            }
        }
    }
}

private fun statusLabel(status: String): String {
    return when (status) {
        OrderStatuses.PLACED -> "Order placed"
        OrderStatuses.PREPARING -> "Preparing"
        OrderStatuses.READY -> "Ready for pickup"
        OrderStatuses.PICKED_UP -> "Completed"
        OrderStatuses.CANCELLED -> "Cancelled"
        else -> status
    }
}