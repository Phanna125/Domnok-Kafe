package com.group8.domnok_kafe.ui.checkout

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.random.Random

enum class PaymentOption(val id: String, val label: String) {
    KHQR("KHQR", "KHQR Scan"),
    CASH("CASH", "Pay at Counter")
}

enum class PickupTimingOption(val label: String) {
    ASAP("ASAP • 10-15 mins"),
    IN_30_MIN("In 30 mins")
}

data class CheckoutUiState(
    val branchName: String = "APL - BKK1, Phnom Penh",
    val pickupTiming: PickupTimingOption = PickupTimingOption.ASAP,
    val customerName: String = "Seth",
    val customerPhone: String = "+855 12 345 678",
    val baristaNote: String = "Less ice, please.",
    val selectedPayment: PaymentOption = PaymentOption.KHQR,
    val subtotalUsd: Double = 8.00,
    val generatedOrderCode: String = "",
    val errorMessage: String? = null
)

class CheckoutViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CheckoutUiState())
    val uiState: StateFlow<CheckoutUiState> = _uiState.asStateFlow()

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
        onNavigateToKhqr: (orderCode: String, totalUsd: Double) -> Unit,
        onCashOrderPlaced: (orderCode: String) -> Unit
    ) {
        val current = _uiState.value
        if (current.customerName.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please enter your pickup name.") }
            return
        }
        if (current.customerPhone.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please enter your phone number.") }
            return
        }

        val code = "APL-${Random.nextInt(1000, 9999)}"
        _uiState.update { it.copy(generatedOrderCode = code, errorMessage = null) }

        if (current.selectedPayment == PaymentOption.KHQR) {
            onNavigateToKhqr(code, current.subtotalUsd)
        } else {
            onCashOrderPlaced(code)
        }
    }
}