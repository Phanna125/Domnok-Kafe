package com.group8.domnok_kafe.ui.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.group8.domnok_kafe.data.model.Drink
import com.group8.domnok_kafe.data.model.DrinkCategories
import com.group8.domnok_kafe.data.repository.MenuRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/**
 * Observes live in-stock drinks from Cloud Firestore and applies category, search, and branch UI filters.
 */
class MenuViewModel(
    menuRepository: MenuRepository = MenuRepository()
) : ViewModel() {

    private val branches = listOf(
        "APL · BKK1",
        "APL · Toul Kork",
        "APL · Riverside"
    )

    private val selectedCategory = MutableStateFlow(DrinkCategories.COFFEE)
    private val searchQuery = MutableStateFlow("")
    private val selectedBranch = MutableStateFlow(branches.first())

    val uiState: StateFlow<MenuUiState> = combine(
        menuRepository.observeAvailableDrinks(),
        selectedCategory,
        searchQuery,
        selectedBranch
    ) { availableDrinks, category, query, branch ->
        val filtered = filterDrinks(availableDrinks, category, query)
        MenuUiState(
            drinks = filtered,
            featuredDrink = availableDrinks.firstOrNull { it.favorite } ?: availableDrinks.firstOrNull(),
            categories = DrinkCategories.ALL,
            selectedCategory = category,
            searchQuery = query,
            branches = branches,
            selectedBranch = branch,
            isLoading = false,
            errorMessage = null
        )
    }.catch { error ->
        emit(
            MenuUiState(
                selectedCategory = selectedCategory.value,
                searchQuery = searchQuery.value,
                branches = branches,
                selectedBranch = selectedBranch.value,
                isLoading = false,
                errorMessage = error.localizedMessage ?: "Unable to load menu from Firestore."
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MenuUiState()
    )

    fun selectCategory(category: String) {
        if (category in DrinkCategories.ALL) {
            selectedCategory.value = category
        }
    }

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun selectBranch(branch: String) {
        if (branch in branches) {
            selectedBranch.value = branch
        }
    }

    fun clearSearch() {
        searchQuery.value = ""
    }

    companion object {
        fun filterDrinks(
            drinks: List<Drink>,
            selectedCategory: String,
            searchQuery: String
        ): List<Drink> {
            val trimmedQuery = searchQuery.trim()
            return drinks.filter { drink ->
                val matchesCategory = drink.category.equals(selectedCategory, ignoreCase = true)
                val matchesSearch = trimmedQuery.isEmpty() ||
                    drink.name.contains(trimmedQuery, ignoreCase = true) ||
                    drink.subtitle.contains(trimmedQuery, ignoreCase = true)
                matchesCategory && matchesSearch
            }
        }
    }
}
