package com.group8.domnok_kafe.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.group8.domnok_kafe.core.util.UiState
import com.group8.domnok_kafe.data.model.User
import com.group8.domnok_kafe.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepo: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _authState = MutableStateFlow<UiState<User>>(UiState.Idle)
    val authState: StateFlow<UiState<User>> = _authState.asStateFlow()

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _infoMessage = MutableStateFlow<String?>(null)
    val infoMessage: StateFlow<String?> = _infoMessage.asStateFlow()

    private val _isSessionChecked = MutableStateFlow(false)
    val isSessionChecked: StateFlow<Boolean> = _isSessionChecked.asStateFlow()

    init {
        checkExistingSession()
    }

    private fun checkExistingSession() = viewModelScope.launch {
        _currentUser.value = authRepo.getCurrentUser()
        _isSessionChecked.value = true
    }

    fun login(email: String, password: String, onSuccess: (User) -> Unit) {
        if (email.isBlank() || !email.trim().contains("@") || password.isBlank()) {
            _authState.value = UiState.Error("Please enter a valid email and password.")
            return
        }
        viewModelScope.launch {
            _infoMessage.value = null
            _authState.value = UiState.Loading
            authRepo.login(email, password)
                .onSuccess { user ->
                    _currentUser.value = user
                    _authState.value = UiState.Success(user)
                    onSuccess(user)
                }
                .onFailure {
                    _authState.value = UiState.Error(it.localizedMessage ?: "Sign in failed")
                }
        }
    }

    fun register(
        name: String,
        email: String,
        phone: String,
        password: String,
        onSuccess: (User) -> Unit
    ) {
        if (name.isBlank() || email.isBlank() || !email.trim().contains("@") || password.length < 6) {
            _authState.value = UiState.Error("Enter name, valid email, and password (min 6 chars).")
            return
        }
        viewModelScope.launch {
            _infoMessage.value = null
            _authState.value = UiState.Loading
            authRepo.register(name, email, phone, password)
                .onSuccess { user ->
                    _currentUser.value = user
                    _authState.value = UiState.Success(user)
                    onSuccess(user)
                }
                .onFailure {
                    _authState.value = UiState.Error(it.localizedMessage ?: "Registration failed")
                }
        }
    }

    fun resetPassword(email: String, onSent: () -> Unit = {}) = viewModelScope.launch {
        if (email.isBlank()) {
            _authState.value = UiState.Error("Please enter your email address first.")
            return@launch
        }
        authRepo.sendPasswordReset(email)
            .onSuccess {
                _authState.value = UiState.Idle
                _infoMessage.value = "Password reset email sent to ${email.trim()}."
                onSent()
            }
            .onFailure {
                _authState.value = UiState.Error(it.localizedMessage ?: "Failed to send reset email")
            }
    }

    fun signOut() {
        authRepo.signOut()
        _currentUser.value = null
        _authState.value = UiState.Idle
        _infoMessage.value = null
    }

    fun clearError() {
        if (_authState.value is UiState.Error) _authState.value = UiState.Idle
        _infoMessage.value = null
    }
}
