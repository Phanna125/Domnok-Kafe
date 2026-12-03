package com.group8.domnok_kafe

import com.group8.domnok_kafe.data.model.Drink
import com.group8.domnok_kafe.data.model.DrinkCategories
import com.group8.domnok_kafe.data.model.Order
import com.group8.domnok_kafe.data.model.OrderItem
import com.group8.domnok_kafe.data.model.OrderStatuses
import com.group8.domnok_kafe.data.model.PaymentMethods
import com.group8.domnok_kafe.data.model.PaymentStatuses
import com.group8.domnok_kafe.data.model.User
import com.group8.domnok_kafe.data.model.UserRoles
import com.group8.domnok_kafe.data.repository.OrderRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ModelsAndCartTest {

    private val icedLatte = Drink(
        id = "iced-latte",
        slug = "iced-latte",
        name = "Iced latte",
        subtitle = "Espresso, milk, a little bliss",
        description = "Rich espresso over ice with silky milk.",
        category = DrinkCategories.COFFEE,
        priceSmall = 3.00,
        priceMedium = 3.50,
        priceLarge = 4.00,
        supportsHot = true,
        supportsIced = true,
        favorite = true,
        imageKey = "iced_latte"
    )

    @Test
    fun sizePricingAndRecomputeItemsCalculateCorrectly() {
        assertEquals(3.00, icedLatte.priceForSize("Small"), 0.001)
        assertEquals(3.50, icedLatte.priceForSize("Medium"), 0.001)
        assertEquals(4.00, icedLatte.priceForSize("LARGE"), 0.001)

        val rawItem = OrderItem(
            drinkId = icedLatte.id,
            drinkName = icedLatte.name,
            imageKey = icedLatte.imageKey,
            size = "Large",
            temperature = "Iced",
            sugarLevel = "50% sugar",
            iceLevel = "regular ice",
            quantity = 2,
            unitPriceUsd = icedLatte.priceForSize("Large")
        )

        val recomputed = OrderRepository.recomputeItems(listOf(rawItem)).single()
        assertEquals(8.00, recomputed.lineTotalUsd, 0.001)
        assertEquals("Large · Iced · 50% sugar · regular ice", recomputed.preferenceSummary)
    }

    @Test
    fun hotDrinkOmitsIceInSummaryAndMatchesIdenticalConfig() {
        val hotA = OrderItem(
            drinkId = icedLatte.id,
            drinkName = icedLatte.name,
            size = "Medium",
            temperature = "Hot",
            sugarLevel = "No sugar",
            iceLevel = "no ice",
            quantity = 1,
            unitPriceUsd = 3.50,
            lineTotalUsd = 3.50
        )
        val hotB = hotA.copy(quantity = 3, lineTotalUsd = 10.50)

        assertEquals("Medium · Hot · No sugar", hotA.preferenceSummary)
        assertTrue(hotA.sameConfigAs(hotB))
    }

    @Test
    fun firestoreModelsProvideNoArgDefaultsAndRoleHelpers() {
        val defaultUser = User()
        val defaultDrink = Drink()
        val defaultOrderItem = OrderItem()
        val defaultOrder = Order()

        assertEquals(UserRoles.CUSTOMER, defaultUser.role)
        assertTrue(defaultDrink.inStock)
        assertEquals(1, defaultOrderItem.quantity)
        assertEquals(PaymentMethods.COUNTER, defaultOrder.paymentMethod)
        assertEquals(PaymentStatuses.UNPAID, defaultOrder.paymentStatus)
        assertEquals(OrderStatuses.PLACED, defaultOrder.orderStatus)

        assertTrue(OrderStatuses.isActive(OrderStatuses.PLACED))
        assertTrue(OrderStatuses.isActive(OrderStatuses.PREPARING))
        assertTrue(OrderStatuses.isActive(OrderStatuses.READY))
        assertFalse(OrderStatuses.isActive(OrderStatuses.PICKED_UP))
        assertFalse(OrderStatuses.isActive(OrderStatuses.CANCELLED))
    }
}
