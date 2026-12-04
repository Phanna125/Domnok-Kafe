package com.group8.domnok_kafe.ui.admin

import com.group8.domnok_kafe.data.model.Drink
import com.group8.domnok_kafe.data.model.DrinkCategories
import com.group8.domnok_kafe.data.model.Order
import com.group8.domnok_kafe.data.model.OrderStatuses
import com.group8.domnok_kafe.data.model.PaymentStatuses
import com.group8.domnok_kafe.data.repository.MenuRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AdminDashboardLogicTest {

    @Test
    fun dashboardStateComputesKpisAndFiltersOrders() {
        val placedUnpaid = Order(
            id = "o1",
            orderCode = "APL-1001",
            orderStatus = OrderStatuses.PLACED,
            paymentStatus = PaymentStatuses.UNPAID
        )
        val preparingPaid = Order(
            id = "o2",
            orderCode = "APL-1002",
            orderStatus = OrderStatuses.PREPARING,
            paymentStatus = PaymentStatuses.PAID
        )
        val readyUnpaid = Order(
            id = "o3",
            orderCode = "APL-1003",
            orderStatus = OrderStatuses.READY,
            paymentStatus = PaymentStatuses.UNPAID
        )
        val pickedUpPaid = Order(
            id = "o4",
            orderCode = "APL-1004",
            orderStatus = OrderStatuses.PICKED_UP,
            paymentStatus = PaymentStatuses.PAID
        )
        val cancelledUnpaid = Order(
            id = "o5",
            orderCode = "APL-1005",
            orderStatus = OrderStatuses.CANCELLED,
            paymentStatus = PaymentStatuses.UNPAID
        )

        val state = AdminDashboardState(
            orders = listOf(placedUnpaid, preparingPaid, readyUnpaid, pickedUpPaid, cancelledUnpaid),
            drinks = listOf(
                Drink(id = "d1", inStock = true),
                Drink(id = "d2", inStock = false),
                Drink(id = "d3", inStock = true)
            )
        )

        assertEquals(3, state.activeQueueCount)
        assertEquals(2, state.unpaidCount) // Cancelled orders are excluded from unpaid KPI
        assertEquals(2, state.inStockCount)
        assertEquals(5, state.filteredOrders(AdminOrderFilter.ALL).size)
        assertEquals(listOf("o1", "o2", "o3"), state.filteredOrders(AdminOrderFilter.ACTIVE).map { it.id })
        assertEquals(listOf("o1"), state.filteredOrders(AdminOrderFilter.PLACED).map { it.id })
        assertEquals(listOf("o2"), state.filteredOrders(AdminOrderFilter.PREPARING).map { it.id })
        assertEquals(listOf("o3"), state.filteredOrders(AdminOrderFilter.READY).map { it.id })
        assertEquals(listOf("o4"), state.filteredOrders(AdminOrderFilter.PICKED_UP).map { it.id })
    }

    @Test
    fun nextOrderActionFollowsFulfillmentPipeline() {
        assertEquals("Start preparing" to OrderStatuses.PREPARING, AdminViewModel.nextOrderAction(OrderStatuses.PLACED))
        assertEquals("Mark ready" to OrderStatuses.READY, AdminViewModel.nextOrderAction(OrderStatuses.PREPARING))
        assertEquals("Complete pickup" to OrderStatuses.PICKED_UP, AdminViewModel.nextOrderAction(OrderStatuses.READY))
        assertNull(AdminViewModel.nextOrderAction(OrderStatuses.PICKED_UP))
        assertNull(AdminViewModel.nextOrderAction(OrderStatuses.CANCELLED))
    }

    @Test
    fun validateDrinkFormRejectsInvalidInputsAndPreservesIdentityWhenValid() {
        val blankFields = AdminViewModel.validateDrinkForm(
            existingDrink = null,
            name = " ",
            subtitle = "Rich espresso",
            description = "Desc",
            category = DrinkCategories.COFFEE,
            priceSmallInput = "3.00",
            priceMediumInput = "3.50",
            priceLargeInput = "4.00",
            supportsHot = true,
            supportsIced = true,
            favorite = false,
            inStock = true,
            imageKey = "iced_latte"
        )
        assertTrue(blankFields is DrinkFormValidation.Invalid)

        val lowPrice = AdminViewModel.validateDrinkForm(
            existingDrink = null,
            name = "Espresso",
            subtitle = "Single shot",
            description = "Bold",
            category = DrinkCategories.COFFEE,
            priceSmallInput = "0.25",
            priceMediumInput = "3.00",
            priceLargeInput = "3.50",
            supportsHot = true,
            supportsIced = false,
            favorite = false,
            inStock = true,
            imageKey = "iced_americano"
        )
        assertTrue(lowPrice is DrinkFormValidation.Invalid)

        val noTemp = AdminViewModel.validateDrinkForm(
            existingDrink = null,
            name = "Espresso",
            subtitle = "Single shot",
            description = "Bold",
            category = DrinkCategories.COFFEE,
            priceSmallInput = "2.50",
            priceMediumInput = "3.00",
            priceLargeInput = "3.50",
            supportsHot = false,
            supportsIced = false,
            favorite = false,
            inStock = true,
            imageKey = "iced_americano"
        )
        assertTrue(noTemp is DrinkFormValidation.Invalid)

        val badImageKey = AdminViewModel.validateDrinkForm(
            existingDrink = null,
            name = "Espresso",
            subtitle = "Single shot",
            description = "Bold",
            category = DrinkCategories.COFFEE,
            priceSmallInput = "2.50",
            priceMediumInput = "3.00",
            priceLargeInput = "3.50",
            supportsHot = true,
            supportsIced = false,
            favorite = false,
            inStock = true,
            imageKey = "../secret"
        )
        assertTrue(badImageKey is DrinkFormValidation.Invalid)

        val existing = Drink(id = "iced-latte", slug = "iced-latte")
        val valid = AdminViewModel.validateDrinkForm(
            existingDrink = existing,
            name = " Iced Latte ",
            subtitle = " Silky milk ",
            description = " Smooth espresso ",
            category = DrinkCategories.COFFEE,
            priceSmallInput = "3.00",
            priceMediumInput = "3.50",
            priceLargeInput = "4.00",
            supportsHot = true,
            supportsIced = true,
            favorite = true,
            inStock = false,
            imageKey = "iced_latte"
        )
        assertTrue(valid is DrinkFormValidation.Valid)
        val saved = (valid as DrinkFormValidation.Valid).drink
        assertEquals("iced-latte", saved.id)
        assertEquals("iced-latte", saved.slug)
        assertEquals("Iced Latte", saved.name)
        assertEquals(3.50, saved.priceMedium, 0.001)
    }

    @Test
    fun menuSlugAndDocIdAvoidOverwritingExistingItems() {
        assertEquals("iced-latte", MenuRepository.buildSlug("Iced Latte!"))
        assertEquals("drink-abc123", MenuRepository.buildSlug("!!!", fallbackSuffix = "abc123"))
        assertEquals(
            "iced-latte",
            MenuRepository.resolveDocumentId(slug = "iced-latte", existingId = "", slugExists = false, collisionSuffix = "9f1a")
        )
        assertEquals(
            "iced-latte-9f1a",
            MenuRepository.resolveDocumentId(slug = "iced-latte", existingId = "", slugExists = true, collisionSuffix = "9f1a")
        )
        assertEquals(
            "iced-latte",
            MenuRepository.resolveDocumentId(slug = "new-slug", existingId = "iced-latte", slugExists = true, collisionSuffix = "9f1a")
        )
    }
}
