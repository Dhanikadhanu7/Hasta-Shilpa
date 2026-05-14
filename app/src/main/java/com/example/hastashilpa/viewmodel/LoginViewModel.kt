package com.example.hastashilpa.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hastashilpa.repository.AuthRepository
import kotlinx.coroutines.launch

class LoginViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _state = MutableLiveData<UiState>(UiState.Idle)
    val state: LiveData<UiState> = _state

    fun login(email: String, password: String) {
        val trimmedEmail = email.trim()
        if (trimmedEmail.isBlank()) {
            _state.value = UiState.Error("Please enter your email.")
            return
        }
        if (password.isBlank()) {
            _state.value = UiState.Error("Please enter your password.")
            return
        }
        viewModelScope.launch {
            _state.value = UiState.Loading
            val result = authRepository.login(trimmedEmail, password)
            _state.value = result.fold(
                onSuccess = { UiState.Success },
                onFailure = { UiState.Error(it.toAuthUserMessage("Sign-in failed")) },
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
