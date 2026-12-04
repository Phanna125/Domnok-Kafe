package com.group8.domnok_kafe.ui.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.group8.domnok_kafe.data.model.Order
import com.group8.domnok_kafe.data.model.OrderItem
import com.group8.domnok_kafe.data.model.PaymentMethods
import com.group8.domnok_kafe.data.repository.OrderRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class PaymentOption(val id: String, val label: String) {
    KHQR(PaymentMethods.KHQR, "KHQR Scan"),
    CASH(PaymentMethods.COUNTER, "Pay at Counter")
}

enum class PickupTimingOption(val label: String) {
    ASAP("ASAP • 10-15 mins"),
    IN_30_MIN("In 30 mins")
}

data class CheckoutUiState(
    val branchName: String = "APL · BKK1, Phnom Penh",
    val pickupTiming: PickupTimingOption = PickupTimingOption.ASAP,
    val customerName: String = "",
    val customerPhone: String = "",
    val baristaNote: String = "",
    val selectedPayment: PaymentOption = PaymentOption.KHQR,
    val subtotalUsd: Double = 0.00,
    val cartItems: List<OrderItem> = emptyList(),
    val firestoreOrderId: String = "",
    val generatedOrderCode: String = "",
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null
)

class CheckoutViewModel(
    private val orderRepository: OrderRepository = OrderRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(CheckoutUiState())
    val uiState: StateFlow<CheckoutUiState> = _uiState.asStateFlow()

    fun syncCartData(
        totalUsd: Double,
        items: List<OrderItem>,
        defaultCustomerName: String? = null,
        defaultCustomerPhone: String? = null
    ) {
        _uiState.update { state ->
            state.copy(
                subtotalUsd = totalUsd,
                cartItems = items,
                customerName = if (state.customerName.isBlank() && !defaultCustomerName.isNullOrBlank()) {
                    defaultCustomerName
                } else {
                    state.customerName
                },
                customerPhone = if (state.customerPhone.isBlank() && !defaultCustomerPhone.isNullOrBlank()) {
                    defaultCustomerPhone
                } else {
                    state.customerPhone
                }
            )
        }
    }

    fun setOrderTotal(totalUsd: Double) {
        if (totalUsd > 0.0) {
            _uiState.update { it.copy(subtotalUsd = totalUsd) }
        }
    }

    fun onPickupTimingSelected(timing: PickupTimingOption) {
        _uiState.update { it.copy(pickupTiming = timing) }
    }

    fun onCustomerNameChanged(name: String) {
        _uiState.update { it.copy(customerName = name, errorMessage = null) }
    }

    fun onCustomerPhoneChanged(phone: String) {
        _uiState.update { it.copy(customerPhone = phone, errorMessage = null) }
    }

    fun onBaristaNoteChanged(note: String) {
        _uiState.update { it.copy(baristaNote = note) }
    }

    fun onPaymentSelected(option: PaymentOption) {
        _uiState.update { it.copy(selectedPayment = option) }
    }

    fun submitOrder(
        onNavigateToKhqr: (orderId: String, orderCode: String, totalUsd: Double) -> Unit,
        onCashOrderPlaced: (orderId: String, orderCode: String) -> Unit
    ) {
        val current = _uiState.value
        if (current.isSubmitting) return

        if (current.customerName.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please enter your pickup name.") }
            return
        }
        if (current.customerPhone.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please enter your phone number.") }
            return
        }
        if (current.cartItems.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Your cart is empty.") }
            return
        }

        // Reuse existing pending KHQR order if user navigated back without switching payment method
        if (current.firestoreOrderId.isNotBlank() &&
            current.generatedOrderCode.isNotBlank() &&
            current.selectedPayment == PaymentOption.KHQR
        ) {
            onNavigateToKhqr(current.firestoreOrderId, current.generatedOrderCode, current.subtotalUsd)
            return
        }

        val userId = Firebase.auth.currentUser?.uid.orEmpty()

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }

            val newOrder = Order(
                userId = userId,
                customerName = current.customerName.trim(),
                contactPhone = current.customerPhone.trim(),
                branch = current.branchName,
                pickupTiming = current.pickupTiming.label,
                baristaNote = current.baristaNote.trim(),
                paymentMethod = current.selectedPayment.id,
                items = current.cartItems,
                totalUsd = current.subtotalUsd
            )

            orderRepository.placeOrder(newOrder)
                .onSuccess { savedOrder ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            firestoreOrderId = savedOrder.id,
                            generatedOrderCode = savedOrder.orderCode,
                            errorMessage = null
                        )
                    }
                    if (current.selectedPayment == PaymentOption.KHQR) {
                        onNavigateToKhqr(savedOrder.id, savedOrder.orderCode, savedOrder.totalUsd)
                    } else {
                        onCashOrderPlaced(savedOrder.id, savedOrder.orderCode)
                    }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = e.message ?: "Failed to place order."
                        )
                    }
                }
        }
    }

    fun confirmKhqrPaid(
        orderId: String,
        onConfirmed: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (orderId.isBlank()) {
            onError("Missing order reference.")
            return
        }
        viewModelScope.launch {
            orderRepository.confirmKhqrPayment(orderId)
                .onSuccess { onConfirmed() }
                .onFailure { e ->
                    onError(e.message ?: "Unable to verify payment. Please try again.")
                }
        }
    }
}