package com.example.hastashilpa.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import com.example.hastashilpa.repository.BambooRepository

class MarketplaceViewModel(
    bambooRepository: BambooRepository,
) : ViewModel() {
    val products = bambooRepository.observeDesigns().asLiveData()
}
