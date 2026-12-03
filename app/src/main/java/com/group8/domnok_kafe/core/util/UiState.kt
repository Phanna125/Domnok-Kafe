package com.group8.domnok_kafe.core.util

/**
 * Shared UI state wrapper for asynchronous operations across all feature ViewModels.
 */
sealed interface UiState<out T> {
    data object Idle : UiState<Nothing>
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
