package com.example.hastashilpa.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hastashilpa.repository.MarketplaceRepository
import kotlinx.coroutines.launch

class MarketplaceAddViewModel(
    private val repository: MarketplaceRepository,
) : ViewModel() {

    private val _state = MutableLiveData<UiState>(UiState.Idle)
    val state: LiveData<UiState> = _state

    fun submit(title: String, priceInr: Double, description: String, artisanName: String) {
        val validationError = validate(title, priceInr, description, artisanName)
        if (validationError != null) {
            _state.value = UiState.Error(validationError)
            return
        }

        viewModelScope.launch {
            _state.value = UiState.Loading
            try {
                repository.addProduct(title, priceInr, description, artisanName)
                _state.value = UiState.Success
            } catch (e: Exception) {
                _state.value = UiState.Error(e.message ?: "Unable to save listing")
            }
        }
    }

    fun consumeState() {
        _state.value = UiState.Idle
    }

    private fun validate(title: String, priceInr: Double, description: String, artisanName: String): String? {
        if (title.isBlank()) return "Title is required."
        if (title.length < 3) return "Title must be at least 3 characters."
        if (priceInr <= 0.0) return "Price must be greater than 0."
        if (priceInr > 1_000_000.0) return "Price looks too high. Please check."
        if (artisanName.isBlank()) return "Artisan name is required."
        if (description.isBlank()) return "Description is required."
        if (description.length < 10) return "Description must be at least 10 characters."
        return null
    }

    sealed class UiState {
        object Idle : UiState()
        object Loading : UiState()
        object Success : UiState()
        data class Error(val message: String) : UiState()
    }
}
