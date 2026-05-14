package com.example.hastashilpa.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.hastashilpa.database.DesignEntity
import com.example.hastashilpa.repository.BambooRepository
import kotlinx.coroutines.launch

class BlueprintViewModel(
    private val designId: String,
    private val repository: BambooRepository,
) : ViewModel() {

    private val _design = MutableLiveData<DesignEntity?>()
    val design: LiveData<DesignEntity?> = _design

    init {
        viewModelScope.launch {
            _design.value = repository.getById(designId)
        }
    }

    class Factory(
        private val designId: String,
        private val repository: BambooRepository,
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(BlueprintViewModel::class.java))
            @Suppress("UNCHECKED_CAST")
            return BlueprintViewModel(designId, repository) as T
        }
    }
}
