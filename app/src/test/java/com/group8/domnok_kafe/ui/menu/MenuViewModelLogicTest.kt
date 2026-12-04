package com.group8.domnok_kafe.ui.menu

import com.group8.domnok_kafe.data.model.Drink
import com.group8.domnok_kafe.data.model.DrinkCategories
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MenuViewModelLogicTest {

    private val sampleDrinks = listOf(
        Drink(
            id = "iced-latte",
            name = "Iced latte",
            subtitle = "Espresso, milk, a little bliss",
            category = DrinkCategories.COFFEE,
            favorite = true
        ),
        Drink(
            id = "cappuccino",
            name = "Cappuccino",
            subtitle = "Rich espresso, velvety foam",
            category = DrinkCategories.COFFEE
        ),
        Drink(
            id = "iced-matcha-latte",
            name = "Iced matcha latte",
            subtitle = "Ceremonial matcha & silky milk",
            category = DrinkCategories.TEA,
            favorite = true
        )
    )

    @Test
    fun filterDrinksRespectsSelectedCategoryAndSearchQuery() {
        val coffeeOnly = MenuViewModel.filterDrinks(sampleDrinks, DrinkCategories.COFFEE, "")
        assertEquals(listOf("iced-latte", "cappuccino"), coffeeOnly.map { it.id })

        val espressoMatches = MenuViewModel.filterDrinks(sampleDrinks, DrinkCategories.COFFEE, "  espresso ")
        assertEquals(listOf("iced-latte", "cappuccino"), espressoMatches.map { it.id })

        val matchaMatches = MenuViewModel.filterDrinks(sampleDrinks, DrinkCategories.TEA, "matcha")
        assertEquals(listOf("iced-matcha-latte"), matchaMatches.map { it.id })
    }

    @Test
    fun menuUiStateIsEmptyReflectsLoadingAndResults() {
        val loadingState = MenuUiState(drinks = emptyList(), isLoading = true)
        val loadedEmptyState = MenuUiState(drinks = emptyList(), isLoading = false)

        assertFalse(loadingState.isEmpty)
        assertTrue(loadedEmptyState.isEmpty)
    }
}
