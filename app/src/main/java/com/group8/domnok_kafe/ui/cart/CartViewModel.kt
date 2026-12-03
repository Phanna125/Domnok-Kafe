package com.group8.domnok_kafe.ui.cart

import androidx.lifecycle.ViewModel
import com.group8.domnok_kafe.data.model.OrderItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

private const val MAX_QTY = 20

data class CartUiState(
    val items: List<CartItem> = emptyList()
) {
    val totalCups: Int get() = items.sumOf { it.quantity }
    val totalUsd: Double get() = round2(items.sumOf { it.lineTotalUsd })
    val isEmpty: Boolean get() = items.isEmpty()
}

/**
 * Local-only cart (no Firestore here). It must be SHARED between Menu, Cart and Checkout:
 * create it once in NavGraph / MainActivity with
 *   val cartVm: CartViewModel = viewModel(LocalContext.current as ComponentActivity)
 * and pass the same instance to every screen.
 */
class CartViewModel : ViewModel() {

    private val _state = MutableStateFlow(CartUiState())
    val state: StateFlow<CartUiState> = _state.asStateFlow()

    fun add(item: CartItem) = _state.update { s ->
        val capped = item.copy(quantity = item.quantity.coerceAtMost(MAX_QTY))
        val existing = s.items.firstOrNull { it.sameConfigAs(capped) }
        if (existing == null) s.copy(items = s.items + capped)
        else s.copy(items = s.items.map {
            if (it.lineId == existing.lineId)
                it.copy(quantity = (it.quantity + capped.quantity).coerceAtMost(MAX_QTY))
            else it
        })
    }

    fun increment(lineId: String) = _state.update { s ->
        s.copy(items = s.items.map {
            if (it.lineId == lineId) it.copy(quantity = (it.quantity + 1).coerceAtMost(MAX_QTY)) else it
        })
    }

    fun decrement(lineId: String) = changeQty(lineId, -1)

    private fun changeQty(lineId: String, delta: Int) = _state.update { s ->
        s.copy(items = s.items.mapNotNull {
            if (it.lineId != lineId) it
            else (it.quantity + delta).takeIf { q -> q > 0 }?.let { q -> it.copy(quantity = q) }
        })
    }

    fun remove(lineId: String) = _state.update { s ->
        s.copy(items = s.items.filterNot { it.lineId == lineId })
    }

    fun clear() = _state.update { CartUiState() }

    // ---- Hand-off to Checkout (Nim Cheyseth) ----

    /** Total in USD to display on Checkout / KHQR. */
    fun totalUsd(): Double = _state.value.totalUsd

    /**
     * Converts cart lines to the shared Firestore model.
     */
    fun toOrderItems(): List<OrderItem> = _state.value.items.map {
        OrderItem(
            drinkId = it.drinkId,
            drinkName = it.drinkName,
            imageKey = it.imageUrl,
            size = it.size,
            temperature = it.temperature,
            sugarLevel = it.sugar,
            iceLevel = it.ice,
            quantity = it.quantity,
            unitPriceUsd = it.unitPriceUsd,
            lineTotalUsd = it.lineTotalUsd
        )
    }
}