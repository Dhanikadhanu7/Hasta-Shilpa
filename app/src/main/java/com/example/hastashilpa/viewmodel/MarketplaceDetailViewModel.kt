package com.example.hastashilpa.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.hastashilpa.database.DesignEntity
import com.example.hastashilpa.repository.BambooRepository
import kotlinx.coroutines.launch

class MarketplaceDetailViewModel(
    private val designId: String,
    private val repository: BambooRepository,
) : ViewModel() {

    private val _product = MutableLiveData<DesignEntity?>()
    val product: LiveData<DesignEntity?> = _product

    init {
        viewModelScope.launch {
            _product.value = repository.getById(designId)
        }
    }

    class Factory(
        private val designId: String,
        private val repository: BambooRepository,
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(MarketplaceDetailViewModel::class.java))
            @Suppress("UNCHECKED_CAST")
            return MarketplaceDetailViewModel(designId, repository) as T
        }
    }
}
