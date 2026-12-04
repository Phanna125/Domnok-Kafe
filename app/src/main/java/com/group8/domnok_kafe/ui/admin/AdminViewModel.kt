package com.group8.domnok_kafe.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.group8.domnok_kafe.data.model.Drink
import com.group8.domnok_kafe.data.model.DrinkCategories
import com.group8.domnok_kafe.data.model.Order
import com.group8.domnok_kafe.data.model.OrderStatuses
import com.group8.domnok_kafe.data.model.PaymentStatuses
import com.group8.domnok_kafe.data.repository.AuthRepository
import com.group8.domnok_kafe.data.repository.MenuRepository
import com.group8.domnok_kafe.data.repository.OrderRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AdminSection(val label: String) {
    ORDERS("Orders"),
    MENU("Menu")
}

enum class AdminOrderFilter(val label: String) {
    ALL("All"),
    ACTIVE("Active"),
    PLACED("Placed"),
    PREPARING("Preparing"),
    READY("Ready"),
    PICKED_UP("Completed");

    fun matches(order: Order): Boolean = when (this) {
        ALL -> true
        ACTIVE -> OrderStatuses.isActive(order.orderStatus)
        PLACED -> order.orderStatus == OrderStatuses.PLACED
        PREPARING -> order.orderStatus == OrderStatuses.PREPARING
        READY -> order.orderStatus == OrderStatuses.READY
        PICKED_UP -> order.orderStatus == OrderStatuses.PICKED_UP
    }
}

/**
 * Combined UI state for the live Wave 4 staff admin dashboard.
 */
data class AdminDashboardState(
    val orders: List<Order> = emptyList(),
    val drinks: List<Drink> = emptyList(),
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null
) {
    val activeQueueCount: Int get() = orders.count { OrderStatuses.isActive(it.orderStatus) }
    val unpaidCount: Int get() = orders.count {
        it.paymentStatus == PaymentStatuses.UNPAID && it.orderStatus != OrderStatuses.CANCELLED
    }
    val inStockCount: Int get() = drinks.count { it.inStock }

    fun filteredOrders(filter: AdminOrderFilter): List<Order> = orders.filter { filter.matches(it) }
}

sealed interface DrinkFormValidation {
    data class Valid(val drink: Drink) : DrinkFormValidation
    data class Invalid(val message: String) : DrinkFormValidation
}

/**
 * Coordinates live Firestore order fulfillment and menu catalog CRUD for café staff.
 */
class AdminViewModel(
    private val orderRepo: OrderRepository = OrderRepository(),
    private val menuRepo: MenuRepository = MenuRepository(),
    private val authRepo: AuthRepository = AuthRepository()
) : ViewModel() {

    private val actionStatus = MutableStateFlow<Pair<String?, String?>>(null to null)
    private val isSaving = MutableStateFlow(false)

    val uiState: StateFlow<AdminDashboardState> = combine(
        orderRepo.observeAllOrders(),
        menuRepo.observeAllDrinks(),
        isSaving,
        actionStatus
    ) { orders, drinks, saving, (err, info) ->
        AdminDashboardState(
            orders = orders,
            drinks = drinks,
            isLoading = false,
            isSaving = saving,
            errorMessage = err,
            infoMessage = info
        )
    }.catch { ex ->
        val raw = ex.localizedMessage.orEmpty()
        val friendly = if (raw.contains("PERMISSION_DENIED", ignoreCase = true)) {
            "Admin sign-in required. Sign in with an ADMIN account (users/{uid}.role == \"ADMIN\") to view orders & menu."
        } else {
            raw.ifBlank { "Unable to sync admin data from Firestore." }
        }
        emit(AdminDashboardState(isLoading = false, errorMessage = friendly))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AdminDashboardState())

    fun seedMenuIfNeeded() = viewModelScope.launch {
        isSaving.value = true
        menuRepo.seedSampleDrinksIfEmpty()
            .onSuccess { seeded ->
                actionStatus.value = null to if (seeded) {
                    "Seeded 13 sample café drinks"
                } else {
                    "Catalog already populated"
                }
            }
            .onFailure { actionStatus.value = it.localizedMessage to null }
        isSaving.value = false
    }

    fun markOrderPaid(order: Order) = viewModelScope.launch {
        orderRepo.markOrderPaid(order.id)
            .onSuccess { actionStatus.value = null to "${order.orderCode} marked Paid" }
            .onFailure { actionStatus.value = it.localizedMessage to null }
    }

    fun updateOrderStatus(order: Order, nextStatus: String) = viewModelScope.launch {
        orderRepo.updateOrderStatus(order.id, nextStatus)
            .onSuccess {
                actionStatus.value = null to "${order.orderCode} → ${OrderStatuses.labelOf(nextStatus)}"
            }
            .onFailure { actionStatus.value = it.localizedMessage to null }
    }

    fun toggleDrinkStock(drink: Drink) = viewModelScope.launch {
        val nextInStock = !drink.inStock
        menuRepo.toggleInStock(drink.id, nextInStock)
            .onSuccess {
                val label = if (nextInStock) "In stock" else "Unavailable"
                actionStatus.value = null to "${drink.name} is now $label"
            }
            .onFailure { actionStatus.value = it.localizedMessage to null }
    }

    fun saveDrink(drink: Drink, onSaved: () -> Unit) = viewModelScope.launch {
        isSaving.value = true
        menuRepo.saveDrink(drink)
            .onSuccess {
                isSaving.value = false
                actionStatus.value = null to "Saved ${drink.name}"
                onSaved()
            }
            .onFailure {
                isSaving.value = false
                actionStatus.value = it.localizedMessage to null
            }
    }

    fun signOut() {
        authRepo.signOut()
    }

    fun deleteDrink(drink: Drink, onDeleted: () -> Unit = {}) = viewModelScope.launch {
        isSaving.value = true
        menuRepo.deleteDrink(drink.id)
            .onSuccess {
                isSaving.value = false
                actionStatus.value = null to "Deleted ${drink.name}"
                onDeleted()
            }
            .onFailure {
                isSaving.value = false
                actionStatus.value = it.localizedMessage to null
            }
    }

    fun clearMessages() {
        actionStatus.value = null to null
    }

    companion object {
        private const val MIN_PRICE_USD = 0.50
        private const val MAX_PRICE_USD = 1000.00

        /** Next one-tap fulfillment CTA label and target status for an order card. */
        fun nextOrderAction(currentStatus: String): Pair<String, String>? = when (currentStatus) {
            OrderStatuses.PLACED -> "Start preparing" to OrderStatuses.PREPARING
            OrderStatuses.PREPARING -> "Mark ready" to OrderStatuses.READY
            OrderStatuses.READY -> "Complete pickup" to OrderStatuses.PICKED_UP
            else -> null
        }

        /** Validates admin drink form inputs against app UX and firestore.rules constraints. */
        fun validateDrinkForm(
            existingDrink: Drink?,
            name: String,
            subtitle: String,
            description: String,
            category: String,
            priceSmallInput: String,
            priceMediumInput: String,
            priceLargeInput: String,
            supportsHot: Boolean,
            supportsIced: Boolean,
            favorite: Boolean,
            inStock: Boolean,
            imageKey: String
        ): DrinkFormValidation {
            val trimmedName = name.trim()
            val trimmedSubtitle = subtitle.trim()
            val trimmedDescription = description.trim()
            val cleanImageKey = imageKey.trim().ifBlank { "iced_latte" }
            val small = priceSmallInput.trim().toDoubleOrNull()
            val medium = priceMediumInput.trim().toDoubleOrNull()
            val large = priceLargeInput.trim().toDoubleOrNull()

            return when {
                trimmedName.isBlank() || trimmedSubtitle.isBlank() || trimmedDescription.isBlank() -> {
                    DrinkFormValidation.Invalid("Please fill name, tagline, and description.")
                }
                trimmedName.length > 120 -> {
                    DrinkFormValidation.Invalid("Drink name must be 120 characters or less.")
                }
                trimmedSubtitle.length > 200 -> {
                    DrinkFormValidation.Invalid("Tagline must be 200 characters or less.")
                }
                trimmedDescription.length > 1000 -> {
                    DrinkFormValidation.Invalid("Description must be 1000 characters or less.")
                }
                category !in DrinkCategories.ALL -> {
                    DrinkFormValidation.Invalid("Select a valid category.")
                }
                small == null || medium == null || large == null ||
                    small !in MIN_PRICE_USD..MAX_PRICE_USD ||
                    medium !in MIN_PRICE_USD..MAX_PRICE_USD ||
                    large !in MIN_PRICE_USD..MAX_PRICE_USD -> {
                    DrinkFormValidation.Invalid("All sizes must be valid USD prices between $0.50 and $1000.00.")
                }
                !supportsHot && !supportsIced -> {
                    DrinkFormValidation.Invalid("Select at least Hot or Iced.")
                }
                cleanImageKey.contains("..") || cleanImageKey.length > 200 -> {
                    DrinkFormValidation.Invalid("Invalid artwork key.")
                }
                else -> DrinkFormValidation.Valid(
                    Drink(
                        id = existingDrink?.id.orEmpty(),
                        slug = existingDrink?.slug.orEmpty(),
                        name = trimmedName,
                        subtitle = trimmedSubtitle,
                        description = trimmedDescription,
                        category = category,
                        priceSmall = small,
                        priceMedium = medium,
                        priceLarge = large,
                        supportsHot = supportsHot,
                        supportsIced = supportsIced,
                        favorite = favorite,
                        imageKey = cleanImageKey,
                        inStock = inStock
                    )
                )
            }
        }
    }
}
