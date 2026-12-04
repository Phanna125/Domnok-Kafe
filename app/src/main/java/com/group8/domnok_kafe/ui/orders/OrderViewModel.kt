package com.group8.domnok_kafe.ui.orders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.group8.domnok_kafe.data.model.Order
import com.group8.domnok_kafe.data.model.OrderStatuses
import com.group8.domnok_kafe.data.repository.OrderRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class OrderHistoryState(
    val activeOrders: List<Order> = emptyList(),
    val pastOrders: List<Order> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

data class OrderTrackingState(
    val order: Order? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)
class OrderViewModel(
    private val orderRepo: OrderRepository = OrderRepository()
) : ViewModel() {

    fun observeOrder(orderId: String): StateFlow<OrderTrackingState> {
        return orderRepo
            .observeOrderById(orderId)
            .map { order ->
                OrderTrackingState(
                    order = order,
                    isLoading = false
                )
            }
            .catch { error ->
                emit(
                    OrderTrackingState(
                        isLoading = false,
                        errorMessage = error.message ?: "Unable to load order."
                    )
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = OrderTrackingState()
            )
    }

    fun observeHistory(userId: String): StateFlow<OrderHistoryState> {
        return orderRepo
            .observeMyOrders(userId)
            .map { orders ->
                OrderHistoryState(
                    activeOrders = orders.filter {
                        OrderStatuses.isActive(it.orderStatus)
                    },
                    pastOrders = orders.filter {
                        it.orderStatus == OrderStatuses.PICKED_UP ||
                                it.orderStatus == OrderStatuses.CANCELLED
                    },
                    isLoading = false
                )
            }
            .catch { error ->
                emit(
                    OrderHistoryState(
                        isLoading = false,
                        errorMessage = error.message ?: "Unable to load orders."
                    )
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = OrderHistoryState()
            )
    }
}
