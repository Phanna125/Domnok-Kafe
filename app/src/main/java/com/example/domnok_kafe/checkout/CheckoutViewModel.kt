package com.example.domnok_kafe.checkout

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class CheckoutUiState(
    val customerName: String = "",
    val phoneNumber: String = "",
    val pickupTime: String = "ASAP (10-15 mins)",
    val baristaNote: String = "",
    val branch: String = "APL BKK1, Phnom Penh",
    val paymentMethod: String = "KHQR", // "KHQR" or "COUNTER"
    val totalUsd: Double = 0.0,
    val generatedOrderCode: String = "",
    val isSubmitting: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null
)

class CheckoutViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CheckoutUiState())
    val uiState: StateFlow<CheckoutUiState> = _uiState.asStateFlow()

    fun updateCustomerName(name: String) {
        _uiState.update { it.copy(customerName = name, errorMessage = null) }
    }

    fun updatePhoneNumber(phone: String) {
        _uiState.update { it.copy(phoneNumber = phone) }
    }

    fun updatePickupTime(time: String) {
        _uiState.update { it.copy(pickupTime = time) }
    }

    fun updateBaristaNote(note: String) {
        _uiState.update { it.copy(baristaNote = note) }
    }

    fun selectPaymentMethod(method: String) {
        _uiState.update { it.copy(paymentMethod = method) }
    }

    fun setOrderTotal(amount: Double) {
        _uiState.update { it.copy(totalUsd = amount) }
    }

    fun submitOrder(onNavigateToKhqr: (String) -> Unit, onOrderComplete: () -> Unit) {
        val current = _uiState.value
        if (current.customerName.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please enter your pickup name") }
            return
        }

        _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }

        val orderCode = "DNK-${(1000..9999).random()}"

        if (current.paymentMethod == "KHQR") {
            _uiState.update {
                it.copy(
                    isSubmitting = false,
                    generatedOrderCode = orderCode
                )
            }
            onNavigateToKhqr(orderCode)
        } else {
            _uiState.update {
                it.copy(
                    isSubmitting = false,
                    generatedOrderCode = orderCode,
                    isSuccess = true
                )
            }
            onOrderComplete()
        }
    }
}