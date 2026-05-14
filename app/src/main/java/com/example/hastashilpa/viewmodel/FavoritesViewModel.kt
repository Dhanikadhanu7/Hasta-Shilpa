package com.example.hastashilpa.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import com.example.hastashilpa.HastaShilpaApp
import com.example.hastashilpa.repository.BambooRepository

class FavoritesViewModel(
    bambooRepository: BambooRepository,
    userUid: String,
) : ViewModel() {

    val favorites = bambooRepository.observeFavoriteDesigns(userUid).asLiveData()

    class Factory(
        private val app: HastaShilpaApp,
        private val userUid: String,
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(FavoritesViewModel::class.java))
            @Suppress("UNCHECKED_CAST")
            return FavoritesViewModel(app.bambooRepository, userUid) as T
        }
    }
}
