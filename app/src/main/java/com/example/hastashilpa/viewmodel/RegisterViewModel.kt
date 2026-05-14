package com.example.hastashilpa.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hastashilpa.repository.AuthRepository
import kotlinx.coroutines.launch

class RegisterViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _state = MutableLiveData<UiState>(UiState.Idle)
    val state: LiveData<UiState> = _state

    fun register(displayName: String, email: String, password: String) {
        val trimmedName = displayName.trim()
        val trimmedEmail = email.trim()
        if (trimmedName.isBlank()) {
            _state.value = UiState.Error("Please enter your name.")
            return
        }
        if (trimmedEmail.isBlank()) {
            _state.value = UiState.Error("Please enter your email.")
            return
        }
        if (password.length < 6) {
            _state.value = UiState.Error("Password must be at least 6 characters.")
            return
        }
        viewModelScope.launch {
            _state.value = UiState.Loading
            val result = authRepository.register(trimmedName, trimmedEmail, password)
            _state.value = result.fold(
                onSuccess = { UiState.Success },
                onFailure = { UiState.Error(it.toAuthUserMessage("Registration failed")) },
            )
        }
    }

    fun consumeState() {
        _state.value = UiState.Idle
    }

    sealed class UiState {
        object Idle : UiState()
        object Loading : UiState()
        object Success : UiState()
        data class Error(val message: String) : UiState()
    }
}
