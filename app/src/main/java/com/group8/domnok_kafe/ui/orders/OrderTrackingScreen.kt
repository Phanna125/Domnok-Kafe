package com.group8.domnok_kafe.ui.orders

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.group8.domnok_kafe.data.model.Order
import com.group8.domnok_kafe.data.model.OrderStatuses

@Composable
fun OrderTrackingScreen(
    orderId: String,
    viewModel: OrderViewModel,
    modifier: Modifier = Modifier
) {
    val orderFlow = remember(orderId) {
        viewModel.observeOrder(orderId)
    }

    val state by orderFlow.collectAsStateWithLifecycle()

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

                Text("Loading order...")
            }
        }

        state.errorMessage != null -> {
            Column(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Unable to load order",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = state.errorMessage ?: "Unable to load order.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        state.order != null -> {
            OrderTrackingContent(
                order = state.order!!,
                modifier = modifier
            )
        }
    }
}

@Composable
private fun OrderTrackingContent(
    order: Order,
    modifier: Modifier = Modifier
) {
    val steps = listOf(
        TrackingStep(
            status = OrderStatuses.PLACED,
            title = "Order placed",
            description = "Your order has been received.",
            icon = Icons.Default.ShoppingBag
        ),
        TrackingStep(
            status = OrderStatuses.PREPARING,
            title = "Preparing",
            description = "Your drinks are being freshly prepared.",
            icon = Icons.Default.LocalCafe
        ),
        TrackingStep(
            status = OrderStatuses.READY,
            title = "Ready for pickup",
            description = "Your order is ready at the counter.",
            icon = Icons.Default.Storefront
        ),
        TrackingStep(
            status = OrderStatuses.PICKED_UP,
            title = "Picked up",
            description = "Enjoy your coffee!",
            icon = Icons.Default.Check
        )
    )

    val currentIndex = when (order.orderStatus) {
        OrderStatuses.PLACED -> 0
        OrderStatuses.PREPARING -> 1
        OrderStatuses.READY -> 2
        OrderStatuses.PICKED_UP -> 3
        else -> -1
    }

    Column(
        modifier = modifier
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Order ${order.orderCode.ifBlank { order.id }}",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = order.branch,
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (order.orderStatus == OrderStatuses.CANCELLED) {
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Order Cancelled",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "This order has been cancelled.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        } else {
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    steps.forEachIndexed { index, step ->
                        TrackingStepRow(
                            step = step,
                            isCompleted = index <= currentIndex,
                            isCurrent = index == currentIndex
                        )

                        if (index < steps.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(
                                    start = 20.dp,
                                    top = 4.dp,
                                    bottom = 4.dp
                                )
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Order summary",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        order.items.forEach { item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${item.quantity} × ${item.drinkName}"
                )

                Text(
                    text = "$${"%.2f".format(item.lineTotalUsd)}"
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        HorizontalDivider()

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Total",
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = "$${"%.2f".format(order.totalUsd)}",
                style = MaterialTheme.typography.titleMedium
            )
        }

        if (order.baristaNote.isNotBlank()) {
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Barista note",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = order.baristaNote,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

private data class TrackingStep(
    val status: String,
    val title: String,
    val description: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

@Composable
private fun TrackingStepRow(
    step: TrackingStep,
    isCompleted: Boolean,
    isCurrent: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = step.icon,
            contentDescription = step.title,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .padding(8.dp),
            tint = if (isCompleted) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        )

        Spacer(modifier = Modifier.size(12.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = step.title,
                style = if (isCurrent) {
                    MaterialTheme.typography.titleMedium
                } else {
                    MaterialTheme.typography.bodyLarge
                }
            )

            Text(
                text = step.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}