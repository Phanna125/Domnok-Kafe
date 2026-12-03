package com.group8.domnok_kafe.ui.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ScreenTest {

    @Test
    fun customize_buildsRouteWithStringDrinkId() {
        assertEquals("customize/iced-latte", Screen.customize("iced-latte"))
    }

    @Test
    fun khqr_buildsRouteWithFirestoreOrderId() {
        assertEquals("khqr/x8KmP2aQ", Screen.khqr("x8KmP2aQ"))
    }

    @Test
    fun trackOrder_buildsRouteWithFirestoreOrderId() {
        assertEquals("track_order/x8KmP2aQ", Screen.trackOrder("x8KmP2aQ"))
    }

    @Test
    fun routeTemplates_containTheirArgumentPlaceholders() {
        assertTrue(Screen.CUSTOMIZE.contains("{${Screen.ARG_DRINK_ID}}"))
        assertTrue(Screen.KHQR.contains("{${Screen.ARG_ORDER_ID}}"))
        assertTrue(Screen.TRACK_ORDER.contains("{${Screen.ARG_ORDER_ID}}"))
    }

    @Test
    fun allRoutes_areUnique() {
        val routes = listOf(
            Screen.LOGIN, Screen.REGISTER, Screen.MENU, Screen.CUSTOMIZE, Screen.CART,
            Screen.CHECKOUT, Screen.KHQR, Screen.TRACK_ORDER, Screen.MY_ORDERS, Screen.ADMIN_DASHBOARD
        )
        assertEquals(routes.size, routes.toSet().size)
    }
}
