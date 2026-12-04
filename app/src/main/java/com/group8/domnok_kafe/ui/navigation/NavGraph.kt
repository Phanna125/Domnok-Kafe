package com.group8.domnok_kafe.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.group8.domnok_kafe.data.model.UserRoles
import com.group8.domnok_kafe.ui.admin.AdminDashboardScreen
import com.group8.domnok_kafe.ui.auth.AuthViewModel
import com.group8.domnok_kafe.ui.auth.LoginScreen
import com.group8.domnok_kafe.ui.auth.RegisterScreen
import com.group8.domnok_kafe.ui.cart.CartScreen
import com.group8.domnok_kafe.ui.cart.CartViewModel
import com.group8.domnok_kafe.ui.checkout.CheckoutFlowHost
import com.group8.domnok_kafe.ui.checkout.CheckoutViewModel
import com.group8.domnok_kafe.ui.checkout.KhqrPaymentScreen
import com.group8.domnok_kafe.ui.menu.MenuScreen
import com.group8.domnok_kafe.ui.menu.MenuViewModel
import com.group8.domnok_kafe.ui.orders.OrderHistoryScreen
import com.group8.domnok_kafe.ui.orders.OrderTrackingScreen
import com.group8.domnok_kafe.ui.orders.OrderViewModel
import com.group8.domnok_kafe.ui.theme.DomNokBrandHeader
import com.group8.domnok_kafe.ui.theme.DomNokColors

/**
 * App navigation graph.
 *  - LOGIN / REGISTER ........ Phearun (Wave 2 — live Firebase Auth + role routing)
 *  - MENU .................... Englang (live Firestore menu + search + branch selector)
 *  - CUSTOMIZE / CART ........ Kakda (DrinkDetailSheet + shared CartViewModel + CartScreen)
 *  - CHECKOUT / KHQR ......... Cheyseth
 *  - TRACK_ORDER / MY_ORDERS . Reach
 *  - ADMIN_DASHBOARD ......... Phanna
 */
@Composable
fun NavGraph(
    authViewModel: AuthViewModel = viewModel()
) {
    val navController = rememberNavController()
    val orderViewModel: OrderViewModel = viewModel()
    val cartViewModel: CartViewModel = viewModel()
    val menuViewModel: MenuViewModel = viewModel()

    val currentUser by authViewModel.currentUser.collectAsState()
    val isSessionChecked by authViewModel.isSessionChecked.collectAsState()
    val authState by authViewModel.authState.collectAsState()
    val infoMessage by authViewModel.infoMessage.collectAsState()
    val cartState by cartViewModel.state.collectAsState()

    if (!isSessionChecked) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                DomNokBrandHeader()
                CircularProgressIndicator(color = DomNokColors.RoastBrown)
            }
        }
        return
    }

    val startDestination = when {
        currentUser == null -> Screen.LOGIN
        currentUser?.role == UserRoles.ADMIN -> Screen.ADMIN_DASHBOARD
        else -> Screen.MENU
    }

    fun navigateToLoginAndClearStack() {
        authViewModel.signOut()
        cartViewModel.clear()
        navController.navigate(Screen.LOGIN) {
            popUpTo(0) { inclusive = true }
        }
    }

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Screen.LOGIN) {
            LoginScreen(
                authState = authState,
                infoMessage = infoMessage,
                onSignIn = { email, password ->
                    authViewModel.login(email, password) { user ->
                        val destination = if (user.role == UserRoles.ADMIN) {
                            Screen.ADMIN_DASHBOARD
                        } else {
                            Screen.MENU
                        }
                        navController.navigate(destination) {
                            popUpTo(Screen.LOGIN) { inclusive = true }
                        }
                    }
                },
                onForgotPassword = { email ->
                    authViewModel.resetPassword(email)
                },
                onNavigateToRegister = {
                    authViewModel.clearError()
                    navController.navigate(Screen.REGISTER)
                },
                onDismissMessages = { authViewModel.clearError() }
            )
        }
        composable(Screen.REGISTER) {
            RegisterScreen(
                authState = authState,
                onRegister = { name, email, phone, password ->
                    authViewModel.register(name, email, phone, password) {
                        navController.navigate(Screen.MENU) {
                            popUpTo(Screen.LOGIN) { inclusive = true }
                        }
                    }
                },
                onBack = {
                    authViewModel.clearError()
                    navController.popBackStack()
                },
                onDismissMessages = { authViewModel.clearError() }
            )
        }
        composable(Screen.MENU) {
            MenuScreen(
                viewModel = menuViewModel,
                cartCount = cartState.totalCups,
                onCartClick = { navController.navigate(Screen.CART) },
                onOrdersClick = { navController.navigate(Screen.MY_ORDERS) },
                onSignOut = { navigateToLoginAndClearStack() },
                onAddToCart = { item -> cartViewModel.add(item) }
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
            CartScreen(
                cartViewModel = cartViewModel,
                onBack = { navController.popBackStack() },
                onBrowseMenu = { navController.popBackStack() },
                onCheckout = { navController.navigate(Screen.CHECKOUT) }
            )
        }

        // Checkout flow connected to shared CartViewModel and order tracking
        composable(Screen.CHECKOUT) {
            CheckoutFlowHost(
                cartViewModel = cartViewModel,
                customerName = currentUser?.name,
                customerPhone = currentUser?.phone,
                onExitCheckout = {
                    navController.popBackStack(Screen.MENU, inclusive = false)
                },
                onNavigateToOrderTracking = { orderId ->
                    navController.navigate(Screen.trackOrder(orderId)) {
                        popUpTo(Screen.MENU) { inclusive = false }
                    }
                }
            )
        }

        // Direct KHQR payment route
        composable(
            route = Screen.KHQR,
            arguments = listOf(navArgument(Screen.ARG_ORDER_ID) { type = NavType.StringType })
        ) { backStack ->
            val orderId = backStack.arguments?.getString(Screen.ARG_ORDER_ID) ?: return@composable
            val checkoutViewModel: CheckoutViewModel = viewModel()
            KhqrPaymentScreen(
                customerName = currentUser?.name.orEmpty(),
                orderCode = orderId,
                totalUsd = cartState.totalUsd,
                onNavigateBack = { navController.popBackStack() },
                onPaymentConfirmed = { _, _, _ ->
                    checkoutViewModel.confirmKhqrPaid(
                        orderId = orderId,
                        onConfirmed = {
                            cartViewModel.clear()
                            navController.navigate(Screen.trackOrder(orderId)) {
                                popUpTo(Screen.MENU) { inclusive = false }
                            }
                        },
                        onError = {}
                    )
                }
            )
        }

        composable(
            route = Screen.TRACK_ORDER,
            arguments = listOf(navArgument(Screen.ARG_ORDER_ID) { type = NavType.StringType })
        ) { backStack ->
            val orderId = backStack.arguments?.getString(Screen.ARG_ORDER_ID)
                ?: return@composable

            OrderTrackingScreen(
                orderId = orderId,
                viewModel = orderViewModel
            )
        }
        composable(Screen.MY_ORDERS) {
            val userId = Firebase.auth.currentUser?.uid

            if (userId != null) {
                OrderHistoryScreen(
                    userId = userId,
                    viewModel = orderViewModel,
                    onOrderClick = { orderId ->
                        navController.navigate(Screen.trackOrder(orderId))
                    },
                    onReorder = {
                        // TODO: Connect to Kakda's Cart implementation when it is merged.
                    }
                )
            } else {
                PlaceholderScreen(
                    title = "Please log in to view your orders."
                )
            }
        }
        composable(Screen.ADMIN_DASHBOARD) {
            AdminDashboardScreen(
                onSignOut = { navigateToLoginAndClearStack() }
            )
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