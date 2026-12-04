package com.group8.domnok_kafe.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.group8.domnok_kafe.ui.checkout.CheckoutFlowHost
import com.group8.domnok_kafe.ui.checkout.KhqrPaymentScreen
import com.group8.domnok_kafe.ui.theme.DomNokBrandHeader
import com.group8.domnok_kafe.ui.theme.DomNokColors

/**
 * Wave 1 navigation shell.
 * Each teammate's real screen replaces its PlaceholderScreen when their PR is merged into dev:
 *  - LOGIN / REGISTER ........ Phearun (Wave 2, role routing CUSTOMER -> MENU, ADMIN -> ADMIN_DASHBOARD)
 *  - MENU .................... Englang
 *  - CUSTOMIZE / CART ........ Kakda (shared activity-scoped CartViewModel)
 *  - CHECKOUT / KHQR ......... Cheyseth
 *  - TRACK_ORDER / MY_ORDERS . Reach
 *  - ADMIN_DASHBOARD ......... Phanna
 */
@Composable
fun NavGraph() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Screen.LOGIN) {
        composable(Screen.LOGIN) {
            // TODO(Wave 2 - Phearun): replace with LoginScreen + Firebase role routing; remove these demo bypass buttons.
            PlaceholderScreen(
                title = "Login (Phearun · Wave 2)",
                actions = listOf(
                    "Register" to { navController.navigate(Screen.REGISTER) },
                    "Continue as Customer" to {
                        navController.navigate(Screen.MENU) { popUpTo(Screen.LOGIN) { inclusive = true } }
                    },
                    "Continue as Admin" to {
                        navController.navigate(Screen.ADMIN_DASHBOARD) { popUpTo(Screen.LOGIN) { inclusive = true } }
                    }
                )
            )
        }
        composable(Screen.REGISTER) {
            PlaceholderScreen(
                title = "Register (Phearun · Wave 2)",
                actions = listOf("Back to Login" to { navController.popBackStack(); Unit })
            )
        }
        composable(Screen.MENU) {
            PlaceholderScreen(
                title = "Menu (Englang)",
                actions = listOf(
                    "Open Iced Latte" to { navController.navigate(Screen.customize("iced-latte")) },
                    "Cart" to { navController.navigate(Screen.CART) },
                    "My Orders" to { navController.navigate(Screen.MY_ORDERS) }
                )
            )
        }
        composable(
            route = Screen.CUSTOMIZE,
            arguments = listOf(navArgument(Screen.ARG_DRINK_ID) { type = NavType.StringType })
        ) { backStack ->
            val drinkId = backStack.arguments?.getString(Screen.ARG_DRINK_ID) ?: return@composable
            PlaceholderScreen(
                title = "Customize \"$drinkId\" (Kakda)",
                actions = listOf("Add to cart" to { navController.navigate(Screen.CART) })
            )
        }
        composable(Screen.CART) {
            PlaceholderScreen(
                title = "Cart (Kakda)",
                actions = listOf("Checkout" to { navController.navigate(Screen.CHECKOUT) })
            )
        }

        // ✅ ផ្នែករបស់ Cheyseth (Checkout -> KHQR Payment -> Order Confirmation)
        composable(Screen.CHECKOUT) {
            CheckoutFlowHost(
                cartTotalUsd = 8.00,
                onExitCheckout = {
                    navController.popBackStack(Screen.MENU, inclusive = false)
                },
                onNavigateToOrderTracking = { orderCode ->
                    navController.navigate(Screen.trackOrder(orderCode)) {
                        popUpTo(Screen.MENU) { inclusive = false }
                    }
                }
            )
        }

        // ✅ ផ្លូវកាត់ចូលផ្ទាំង KHQR ដោយផ្ទាល់ (ប្រសិនបើមានការហៅពី Screen.khqr)
        composable(
            route = Screen.KHQR,
            arguments = listOf(navArgument(Screen.ARG_ORDER_ID) { type = NavType.StringType })
        ) { backStack ->
            val orderId = backStack.arguments?.getString(Screen.ARG_ORDER_ID) ?: return@composable
            KhqrPaymentScreen(
                orderCode = orderId,
                totalUsd = 8.00,
                onNavigateBack = { navController.popBackStack() },
                onPaymentConfirmed = { _, code, _ ->
                    navController.navigate(Screen.trackOrder(code)) {
                        popUpTo(Screen.MENU) { inclusive = false }
                    }
                }
            )
        }

        composable(
            route = Screen.TRACK_ORDER,
            arguments = listOf(navArgument(Screen.ARG_ORDER_ID) { type = NavType.StringType })
        ) { backStack ->
            val orderId = backStack.arguments?.getString(Screen.ARG_ORDER_ID) ?: return@composable
            PlaceholderScreen(
                title = "Track Order #$orderId (Reach)",
                actions = listOf("Back to Menu" to { navController.popBackStack(Screen.MENU, inclusive = false); Unit })
            )
        }
        composable(Screen.MY_ORDERS) {
            PlaceholderScreen(title = "My Orders (Reach)")
        }
        composable(Screen.ADMIN_DASHBOARD) {
            PlaceholderScreen(title = "Admin Dashboard (Phanna)")
        }
    }
}

@Composable
private fun PlaceholderScreen(
    title: String,
    actions: List<Pair<String, () -> Unit>> = emptyList()
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
    ) {
        DomNokBrandHeader()
        Text(title, color = DomNokColors.EspressoDark)
        actions.forEach { (label, onClick) ->
            Button(onClick = onClick) { Text(label) }
        }
    }
}