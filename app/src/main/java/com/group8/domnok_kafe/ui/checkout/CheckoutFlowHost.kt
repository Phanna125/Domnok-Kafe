package com.group8.domnok_kafe.ui.checkout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.util.Locale

private sealed interface CheckoutRoute {
    data object CheckoutForm : CheckoutRoute
    data class KhqrScan(val orderCode: String, val totalUsd: Double) : CheckoutRoute
    data class OrderSuccess(
        val orderCode: String,
        val paymentMethodLabel: String,
        val pickupLabel: String,
        val totalUsd: Double
    ) : CheckoutRoute
}

@Composable
fun CheckoutFlowHost(
    cartTotalUsd: Double = 8.00,
    onExitCheckout: () -> Unit = {},
    onNavigateToOrderTracking: (orderCode: String) -> Unit = {}
) {
    val checkoutViewModel: CheckoutViewModel = viewModel()
    val uiState by checkoutViewModel.uiState.collectAsState()
    var route by remember { mutableStateOf<CheckoutRoute>(CheckoutRoute.CheckoutForm) }

    when (val current = route) {
        is CheckoutRoute.CheckoutForm -> {
            CheckoutScreen(
                cartTotalUsd = cartTotalUsd,
                viewModel = checkoutViewModel,
                onNavigateBack = onExitCheckout,
                onNavigateToKhqr = { code, total ->
                    route = CheckoutRoute.KhqrScan(code, total)
                },
                onOrderComplete = { code ->
                    route = CheckoutRoute.OrderSuccess(
                        orderCode = code,
                        paymentMethodLabel = "Pay at Counter • PENDING",
                        pickupLabel = uiState.pickupTiming.label,
                        totalUsd = uiState.subtotalUsd
                    )
                }
            )
        }

        is CheckoutRoute.KhqrScan -> {
            KhqrPaymentScreen(
                customerName = uiState.customerName,
                orderCode = current.orderCode,
                totalUsd = current.totalUsd,
                onNavigateBack = { route = CheckoutRoute.CheckoutForm },
                onPaymentConfirmed = { provider, code, total ->
                    route = CheckoutRoute.OrderSuccess(
                        orderCode = code,
                        paymentMethodLabel = "KHQR ($provider) • PAID",
                        pickupLabel = uiState.pickupTiming.label,
                        totalUsd = total
                    )
                }
            )
        }

        is CheckoutRoute.OrderSuccess -> {
            OrderConfirmationScreen(
                orderCode = current.orderCode,
                paymentLabel = current.paymentMethodLabel,
                pickupLabel = current.pickupLabel,
                totalUsd = current.totalUsd,
                onTrackOrder = { onNavigateToOrderTracking(current.orderCode) },
                onBackToMenu = onExitCheckout
            )
        }
    }
}

@Composable
fun OrderConfirmationScreen(
    orderCode: String,
    paymentLabel: String,
    pickupLabel: String,
    totalUsd: Double,
    onTrackOrder: () -> Unit,
    onBackToMenu: () -> Unit
) {
    val cream = Color(0xFFF8F4ED)
    val espresso = Color(0xFF39251D)
    val roast = Color(0xFF704A35)
    val emerald = Color(0xFF2E8B57)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = cream
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(emerald),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Success",
                    tint = Color.White,
                    modifier = Modifier.size(30.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Payment\nsuccessful.",
                style = MaterialTheme.typography.headlineLarge,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = espresso,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Your order is sent to the barista\nat APL - BKK1.",
                style = MaterialTheme.typography.bodyMedium,
                color = roast,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(28.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    ReceiptRow(label = "Order Code", value = orderCode, valueColor = espresso)
                    ReceiptRow(
                        label = "Payment",
                        value = paymentLabel,
                        valueColor = if (paymentLabel.contains("PAID")) emerald else roast
                    )
                    ReceiptRow(label = "Pickup", value = pickupLabel, valueColor = espresso)

                    HorizontalDivider(color = Color(0xFFEDE6DA))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Total",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = espresso
                        )
                        Text(
                            text = "$${String.format(Locale.US, "%.2f", totalUsd)} USD",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = espresso
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = onTrackOrder,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = espresso)
            ) {
                Text(
                    text = "Track order",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            TextButton(onClick = onBackToMenu) {
                Text(
                    text = "Back to menu",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = espresso
                )
            }
        }
    }
}

@Composable
private fun ReceiptRow(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF704A35))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = valueColor
        )
    }
}