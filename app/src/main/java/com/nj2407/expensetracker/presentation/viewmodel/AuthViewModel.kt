package com.nj2407.expensetracker.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nj2407.expensetracker.domain.usecase.auth.SignInUseCase
import com.nj2407.expensetracker.domain.usecase.auth.SignUpUseCase
import com.nj2407.expensetracker.domain.repository.AuthRepository
import com.nj2407.expensetracker.domain.repository.ExpenseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val signInUseCase: SignInUseCase,
    private val signUpUseCase: SignUpUseCase,
    private val authRepository: AuthRepository,
    private val expenseRepository: ExpenseRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val result = signInUseCase(email.trim(), password.trim())
            result.fold(
                onSuccess = { user ->
                    user?.let { syncData(it.uid) } ?: run {
                        _uiState.value = AuthUiState.Error("Login failed: User null")
                    }
                },
                onFailure = { _uiState.value = AuthUiState.Error(it.message ?: "Login Failed") }
            )
        }
    }

    fun signUp(name: String, email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val result = signUpUseCase(name.trim(), email.trim(), password.trim())
            result.fold(
                onSuccess = { user ->
                    user?.let { syncData(it.uid) } ?: run {
                        _uiState.value = AuthUiState.Error("Signup failed: User null")
                    }
                },
                onFailure = { _uiState.value = AuthUiState.Error(it.message ?: "Signup Failed") }
            )
        }
    }

    private fun syncData(userId: String) {
        viewModelScope.launch {
            // We stay in Loading state while syncing
            val result = expenseRepository.syncFromFirestore(userId)
            result.fold(
                onSuccess = {
                    _uiState.value = AuthUiState.Success
                },
                onFailure = {
                    // Graceful failure: Proceed to main screen even if sync fails
                    // In a real app, we'd trigger a snackbar here.
                    _uiState.value = AuthUiState.Success
                }
            )
        }
    }

    fun resetState() {
        _uiState.value = AuthUiState.Idle
    }

    fun isUserLoggedIn(): Boolean {
        return authRepository.isUserLoggedIn()
    }

    fun sendPasswordResetEmail(email: String) {
        if (email.isBlank()) {
            _uiState.value = AuthUiState.Error("Please enter your email")
            return
        }
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val result = authRepository.sendPasswordResetEmail(email.trim())
            result.fold(
                onSuccess = { _uiState.value = AuthUiState.PasswordResetSent },
                onFailure = { _uiState.value = AuthUiState.Error(it.message ?: "Failed to send reset email") }
            )
        }
    }
}

sealed class AuthUiState {
    object Idle : AuthUiState()
    object Loading : AuthUiState()
    object Success : AuthUiState()
    object PasswordResetSent : AuthUiState()
    data class Error(val message: String) : AuthUiState()
}
