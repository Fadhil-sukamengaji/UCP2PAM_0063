package com.example.ternakku.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.repository.TernakRepository
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isAuthenticated: Boolean = false
)

class AuthViewModel(private val repository: TernakRepository) : ViewModel() {
    var uiState by mutableStateOf(AuthUiState(isAuthenticated = repository.isLoggedIn()))
        private set

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            uiState = uiState.copy(errorMessage = "Email dan password wajib diisi")
            return
        }
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, successMessage = null)
            val result = repository.login(email.trim(), password)
            uiState = result.fold(
                onSuccess = {
                    uiState.copy(isLoading = false, isAuthenticated = true, successMessage = it.message)
                },
                onFailure = {
                    uiState.copy(isLoading = false, errorMessage = it.message)
                }
            )
        }
    }

    fun register(username: String, email: String, password: String, onSuccess: () -> Unit) {
        if (username.isBlank() || email.isBlank() || password.isBlank()) {
            uiState = uiState.copy(errorMessage = "Semua kolom wajib diisi")
            return
        }
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, successMessage = null)
            val result = repository.register(username.trim(), email.trim(), password)
            uiState = result.fold(
                onSuccess = {
                    onSuccess()
                    uiState.copy(isLoading = false, successMessage = it.message)
                },
                onFailure = {
                    uiState.copy(isLoading = false, errorMessage = it.message)
                }
            )
        }
    }

    fun logout() {
        repository.logout()
        uiState = AuthUiState(isAuthenticated = false)
    }

    fun clearMessages() {
        uiState = uiState.copy(errorMessage = null, successMessage = null)
    }
}