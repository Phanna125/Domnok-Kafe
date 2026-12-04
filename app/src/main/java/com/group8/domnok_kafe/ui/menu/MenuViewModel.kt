package com.group8.domnok_kafe.ui.menu

import androidx.lifecycle.ViewModel
import com.group8.domnok_kafe.data.model.Drink
import com.group8.domnok_kafe.data.model.DrinkCategories
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MenuViewModel : ViewModel() {

    private val allDrinks = listOf(

        // COFFEE
        Drink(
            id = "1",
            slug = "iced-latte",
            name = "Iced Latte",
            subtitle = "Espresso with fresh milk",
            category = DrinkCategories.COFFEE,
            priceSmall = 2.00,
            priceMedium = 2.50,
            priceLarge = 3.00,
            favorite = true,
            imageKey = "iced_latte"
        ),
        Drink(
            id = "2",
            slug = "americano",
            name = "Americano",
            subtitle = "Espresso with water",
            category = DrinkCategories.COFFEE,
            priceSmall = 1.50,
            priceMedium = 2.00,
            priceLarge = 2.50
        ),
        Drink(
            id = "3",
            slug = "cappuccino",
            name = "Cappuccino",
            subtitle = "Espresso with milk foam",
            category = DrinkCategories.COFFEE,
            priceSmall = 2.00,
            priceMedium = 2.50,
            priceLarge = 3.00
        ),
        Drink(
            id = "4",
            slug = "mocha",
            name = "Mocha",
            subtitle = "Coffee with chocolate",
            category = DrinkCategories.COFFEE,
            priceSmall = 2.50,
            priceMedium = 3.00,
            priceLarge = 3.50
        ),
        Drink(
            id = "5",
            slug = "caramel-macchiato",
            name = "Caramel Macchiato",
            subtitle = "Coffee with caramel",
            category = DrinkCategories.COFFEE,
            priceSmall = 2.50,
            priceMedium = 3.00,
            priceLarge = 3.50
        ),

        // TEA
        Drink(
            id = "6",
            slug = "matcha-latte",
            name = "Matcha Latte",
            subtitle = "Japanese green tea with milk",
            category = DrinkCategories.TEA,
            priceSmall = 2.00,
            priceMedium = 2.50,
            priceLarge = 3.00
        ),
        Drink(
            id = "7",
            slug = "thai-tea",
            name = "Thai Tea",
            subtitle = "Traditional Thai milk tea",
            category = DrinkCategories.TEA,
            priceSmall = 1.50,
            priceMedium = 2.00,
            priceLarge = 2.50
        ),
        Drink(
            id = "8",
            slug = "lemon-tea",
            name = "Lemon Tea",
            subtitle = "Refreshing tea with lemon",
            category = DrinkCategories.TEA,
            priceSmall = 1.50,
            priceMedium = 2.00,
            priceLarge = 2.50
        ),

        // FRAPPE
        Drink(
            id = "9",
            slug = "chocolate-frappe",
            name = "Chocolate Frappe",
            subtitle = "Blended chocolate drink",
            category = DrinkCategories.FRAPPE,
            priceSmall = 2.50,
            priceMedium = 3.00,
            priceLarge = 3.50
        ),
        Drink(
            id = "10",
            slug = "mocha-frappe",
            name = "Mocha Frappe",
            subtitle = "Coffee blended with chocolate",
            category = DrinkCategories.FRAPPE,
            priceSmall = 2.50,
            priceMedium = 3.00,
            priceLarge = 3.50
        ),
        Drink(
            id = "11",
            slug = "matcha-frappe",
            name = "Matcha Frappe",
            subtitle = "Blended Japanese matcha",
            category = DrinkCategories.FRAPPE,
            priceSmall = 2.50,
            priceMedium = 3.00,
            priceLarge = 3.50
        ),

        // MORE
        Drink(
            id = "12",
            slug = "strawberry-smoothie",
            name = "Strawberry Smoothie",
            subtitle = "Fresh strawberry smoothie",
            category = DrinkCategories.MORE,
            priceSmall = 2.00,
            priceMedium = 2.50,
            priceLarge = 3.00
        ),
        Drink(
            id = "13",
            slug = "mango-smoothie",
            name = "Mango Smoothie",
            subtitle = "Fresh mango smoothie",
            category = DrinkCategories.MORE,
            priceSmall = 2.00,
            priceMedium = 2.50,
            priceLarge = 3.00
        )
    )

    private val branches = listOf(
        "APL · BKK1",
        "APL · Toul Kork",
        "APL · Riverside"
    )

    private val _uiState = MutableStateFlow(
        MenuUiState(
            drinks = allDrinks,
            isLoading = false,
            errorMessage = null
        )
    )

    val uiState: StateFlow<MenuUiState> = _uiState.asStateFlow()

    private fun refreshMenu() {
        val current = _uiState.value

        val filtered = allDrinks.filter { drink ->
            val matchesCategory =
                drink.category.equals(
                    current.selectedCategory,
                    ignoreCase = true
                )

            val matchesSearch =
                drink.name.contains(current.searchQuery, ignoreCase = true) ||
                        drink.subtitle.contains(current.searchQuery, ignoreCase = true)

            matchesCategory && matchesSearch
        }

        _uiState.value = current.copy(
            drinks = filtered,
            isLoading = false,
            errorMessage = null
        )
    }

    fun selectCategory(category: String) {
        _uiState.value = _uiState.value.copy(
            selectedCategory = category
        )
        refreshMenu()
    }

    fun updateSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(
            searchQuery = query
        )
        refreshMenu()
    }

    fun selectBranch(branch: String) {
        if (branch in branches) {
            _uiState.value = _uiState.value.copy(
                selectedBranch = branch
            )
        }
    }

    fun clearSearch() {
        updateSearchQuery("")
    }
}