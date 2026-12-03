package com.group8.domnok_kafe.ui.navigation

/** All app routes. Firestore document IDs are Strings, so every route argument uses NavType.StringType. */
object Screen {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val MENU = "menu"
    const val CUSTOMIZE = "customize/{drinkId}"
    const val CART = "cart"
    const val CHECKOUT = "checkout"
    const val KHQR = "khqr/{orderId}"
    const val TRACK_ORDER = "track_order/{orderId}"
    const val MY_ORDERS = "my_orders"
    const val ADMIN_DASHBOARD = "admin_dashboard"

    const val ARG_DRINK_ID = "drinkId"
    const val ARG_ORDER_ID = "orderId"

    fun customize(drinkId: String) = "customize/$drinkId"
    fun khqr(orderId: String) = "khqr/$orderId"
    fun trackOrder(orderId: String) = "track_order/$orderId"
}
