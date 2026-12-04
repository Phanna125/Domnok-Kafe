package com.group8.domnok_kafe.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.group8.domnok_kafe.core.components.formatUsd
import com.group8.domnok_kafe.data.model.Drink
import com.group8.domnok_kafe.data.model.Order
import com.group8.domnok_kafe.data.model.OrderStatuses
import com.group8.domnok_kafe.data.model.PaymentMethods
import com.group8.domnok_kafe.data.model.PaymentStatuses
import com.group8.domnok_kafe.ui.theme.DomNokBrandHeader
import com.group8.domnok_kafe.ui.theme.DomNokColors
import kotlinx.coroutines.delay

/**
 * Staff & administrator dashboard displaying live pickup orders and café menu management.
 */
@Composable
fun AdminDashboardScreen(
    onSignOut: () -> Unit,
    adminViewModel: AdminViewModel = viewModel()
) {
    val state by adminViewModel.uiState.collectAsState()
    var activeSection by remember { mutableStateOf(AdminSection.ORDERS) }
    var orderFilter by remember { mutableStateOf(AdminOrderFilter.ALL) }
    var cancelTarget by remember { mutableStateOf<Order?>(null) }
    var deleteTarget by remember { mutableStateOf<Drink?>(null) }
    var showMenuEditor by remember { mutableStateOf(false) }
    var editingDrink by remember { mutableStateOf<Drink?>(null) }

    val filteredOrders = remember(state.orders, orderFilter) {
        state.filteredOrders(orderFilter)
    }

    LaunchedEffect(state.infoMessage) {
        if (state.infoMessage != null) {
            delay(3_000L)
            adminViewModel.clearMessages()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DomNokColors.CreamBackground)
    ) {
        AdminTopBar(
            onSignOut = {
                adminViewModel.signOut()
                onSignOut()
            }
        )

        if (state.isLoading || state.isSaving) {
            LinearProgressIndicator(
                color = DomNokColors.EspressoDark,
                trackColor = DomNokColors.WarmSand,
                modifier = Modifier.fillMaxWidth()
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Staff dashboard.",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Normal,
                        color = DomNokColors.EspressoDark
                    )
                    Text(
                        text = "Manage live counter orders and today's café menu.",
                        fontSize = 13.sp,
                        color = DomNokColors.MutedTaupe
                    )
                }
            }

            if (state.errorMessage != null || state.infoMessage != null) {
                item {
                    val isError = state.errorMessage != null
                    val bannerTint = if (isError) DomNokColors.ErrorRed else DomNokColors.CompletedText
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isError) DomNokColors.ErrorRed.copy(alpha = 0.1f) else DomNokColors.CompletedBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = state.errorMessage ?: state.infoMessage.orEmpty(),
                                color = bannerTint,
                                fontSize = 13.sp,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(vertical = 4.dp)
                            )
                            IconButton(
                                onClick = adminViewModel::clearMessages,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Dismiss message",
                                    tint = bannerTint,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AdminMetricCard(
                        title = "Active queue",
                        value = state.activeQueueCount.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    AdminMetricCard(
                        title = "Unpaid",
                        value = state.unpaidCount.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    AdminMetricCard(
                        title = "Menu live",
                        value = "${state.inStockCount}/${state.drinks.size}",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                AdminSectionToggle(
                    activeSection = activeSection,
                    ordersCount = state.orders.size,
                    drinksCount = state.drinks.size,
                    onSelectSection = { activeSection = it }
                )
            }

            if (activeSection == AdminSection.ORDERS) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AdminOrderFilter.entries.forEach { filter ->
                            AdminSelectablePill(
                                label = filter.label,
                                selected = orderFilter == filter,
                                onClick = { orderFilter = filter }
                            )
                        }
                    }
                }

                if (state.isLoading && state.orders.isEmpty()) {
                    item {
                        AdminEmptyCard("Loading orders...")
                    }
                } else if (filteredOrders.isEmpty()) {
                    item {
                        AdminEmptyCard("No orders match the ${orderFilter.label.lowercase()} filter.")
                    }
                } else {
                    items(filteredOrders, key = { it.id }) { order ->
                        AdminOrderCard(
                            order = order,
                            onMarkPaid = { adminViewModel.markOrderPaid(order) },
                            onAdvanceTo = { nextStatus -> adminViewModel.updateOrderStatus(order, nextStatus) },
                            onRequestCancel = { cancelTarget = order }
                        )
                    }
                }
            } else {
                manageMenuSection(
                    drinks = state.drinks,
                    isLoading = state.isLoading,
                    isSaving = state.isSaving,
                    onSeedSampleDrinks = adminViewModel::seedMenuIfNeeded,
                    onToggleStock = adminViewModel::toggleDrinkStock,
                    onOpenAddDialog = {
                        editingDrink = null
                        showMenuEditor = true
                    },
                    onOpenEditDialog = { drink ->
                        editingDrink = drink
                        showMenuEditor = true
                    },
                    onRequestDelete = { drink ->
                        deleteTarget = drink
                    }
                )
            }
        }
    }

    cancelTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { cancelTarget = null },
            containerColor = DomNokColors.PaperWhite,
            title = {
                Text(
                    text = "Cancel ${target.orderCode}?",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DomNokColors.EspressoDark
                )
            },
            text = {
                Text(
                    text = "This marks ${target.customerName}'s order as cancelled. This action is intended for orders that cannot be fulfilled.",
                    fontSize = 13.sp,
                    color = DomNokColors.MutedTaupe
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        adminViewModel.updateOrderStatus(target, OrderStatuses.CANCELLED)
                        cancelTarget = null
                    }
                ) {
                    Text("Cancel order", color = DomNokColors.ErrorRed, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { cancelTarget = null }) {
                    Text("Keep order", color = DomNokColors.RoastBrown)
                }
            }
        )
    }

    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            containerColor = DomNokColors.PaperWhite,
            title = {
                Text(
                    text = "Delete ${target.name}?",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DomNokColors.EspressoDark
                )
            },
            text = {
                Text(
                    text = "This permanently removes ${target.name} from the café menu catalog.",
                    fontSize = 13.sp,
                    color = DomNokColors.MutedTaupe
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        adminViewModel.deleteDrink(target)
                        deleteTarget = null
                    }
                ) {
                    Text("Delete", color = DomNokColors.ErrorRed, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text("Keep item", color = DomNokColors.RoastBrown)
                }
            }
        )
    }

    if (showMenuEditor) {
        AdminMenuEditorDialog(
            editingDrink = editingDrink,
            isSaving = state.isSaving,
            onDismiss = { showMenuEditor = false },
            onSave = { drink ->
                adminViewModel.saveDrink(drink) {
                    showMenuEditor = false
                }
            }
        )
    }
}

@Composable
private fun AdminTopBar(onSignOut: () -> Unit) {
    Surface(
        color = DomNokColors.PaperWhite,
        border = BorderStroke(1.dp, DomNokColors.BorderWarm),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DomNokBrandHeader()
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(100))
                        .background(DomNokColors.WarmSand)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "ADMIN",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = DomNokColors.RoastBrown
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
}

@Composable
private fun AdminSectionToggle(
    activeSection: AdminSection,
    ordersCount: Int,
    drinksCount: Int,
    onSelectSection: (AdminSection) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(DomNokColors.WarmSand)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        AdminSection.entries.forEach { section ->
            val selected = activeSection == section
            val count = if (section == AdminSection.ORDERS) ordersCount else drinksCount
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (selected) DomNokColors.EspressoDark else DomNokColors.WarmSand)
                    .clickable { onSelectSection(section) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${section.label} ($count)",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (selected) DomNokColors.CreamBackground else DomNokColors.EspressoDark
                )
            }
        }
    }
}

@Composable
private fun AdminMetricCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = DomNokColors.PaperWhite,
        border = BorderStroke(1.dp, DomNokColors.BorderWarm)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = value,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = DomNokColors.EspressoDark
            )
            Text(
                text = title,
                fontSize = 11.sp,
                color = DomNokColors.MutedTaupe
            )
        }
    }
}

@Composable
private fun AdminOrderCard(
    order: Order,
    onMarkPaid: () -> Unit,
    onAdvanceTo: (String) -> Unit,
    onRequestCancel: () -> Unit
) {
    val nextAction = AdminViewModel.nextOrderAction(order.orderStatus)
    val canMarkPaid = order.paymentStatus == PaymentStatuses.UNPAID &&
        order.orderStatus != OrderStatuses.CANCELLED
    val isActive = OrderStatuses.isActive(order.orderStatus)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = DomNokColors.PaperWhite,
        border = BorderStroke(1.dp, DomNokColors.BorderWarm),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = order.orderCode,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DomNokColors.EspressoDark
                    )
                    Text(
                        text = "${order.customerName} · ${order.contactPhone}",
                        fontSize = 12.sp,
                        color = DomNokColors.MutedTaupe
                    )
                }
                AdminOrderStatusBadge(status = order.orderStatus)
            }

            Text(
                text = "${order.branch} · ${order.pickupTiming}",
                fontSize = 12.sp,
                color = DomNokColors.RoastBrown
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                order.items.forEach { item ->
                    Text(
                        text = "${item.quantity}× ${item.drinkName} (${item.preferenceSummary})",
                        fontSize = 12.sp,
                        color = DomNokColors.EspressoDark
                    )
                }
            }

            if (order.baristaNote.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = DomNokColors.WarmSand,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Note: ${order.baristaNote}",
                        fontSize = 12.sp,
                        color = DomNokColors.RoastBrown,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formatUsd(order.totalUsd),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DomNokColors.EspressoDark
                )
                val paid = order.paymentStatus == PaymentStatuses.PAID
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(100))
                        .background(if (paid) DomNokColors.CompletedBg else DomNokColors.WarmSand)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${PaymentMethods.labelOf(order.paymentMethod)} · ${PaymentStatuses.labelOf(order.paymentStatus)}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (paid) DomNokColors.CompletedText else DomNokColors.RoastBrown
                    )
                }
            }

            if (nextAction != null || canMarkPaid) {
                HorizontalDivider(color = DomNokColors.BorderWarm)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (canMarkPaid) {
                        OutlinedButton(
                            onClick = onMarkPaid,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, DomNokColors.RoastBrown),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "Mark paid",
                                fontSize = 12.sp,
                                color = DomNokColors.RoastBrown,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    if (nextAction != null) {
                        Button(
                            onClick = { onAdvanceTo(nextAction.second) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DomNokColors.EspressoDark,
                                contentColor = DomNokColors.CreamBackground
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(nextAction.first, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    if (isActive) {
                        TextButton(onClick = onRequestCancel) {
                            Text("Cancel", fontSize = 12.sp, color = DomNokColors.ErrorRed)
                        }
                    }
                }
            }
        }
    }
}
