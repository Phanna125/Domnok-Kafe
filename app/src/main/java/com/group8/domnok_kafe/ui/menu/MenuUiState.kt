
package com.group8.domnok_kafe.ui.menu

import com.group8.domnok_kafe.data.model.Drink
import com.group8.domnok_kafe.data.model.DrinkCategories

data class MenuUiState(
    val drinks: List<Drink> = emptyList(),
    val categories: List<String> = DrinkCategories.ALL,
    val selectedCategory: String = DrinkCategories.COFFEE,
    val searchQuery: String = "",
    val branches: List<String> = listOf(
        "APL · BKK1",
        "APL · Toul Kork",
        "APL · Riverside"
    ),
    val selectedBranch: String = "APL · BKK1",
    val isLoading: Boolean = true,
    val errorMessage: String? = null
) {
    val featuredDrink: Drink?
        get() = drinks.firstOrNull { it.favorite }

    val isEmpty: Boolean
        get() = drinks.isEmpty() && !isLoading
}
