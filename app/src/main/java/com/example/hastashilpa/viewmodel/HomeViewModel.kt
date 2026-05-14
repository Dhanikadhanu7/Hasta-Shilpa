package com.example.hastashilpa.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.hastashilpa.repository.AuthRepository
import com.example.hastashilpa.repository.BambooRepository
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class HomeViewModel(
    private val bambooRepository: BambooRepository,
    authRepository: AuthRepository,
) : ViewModel() {

    private val uid: String? = authRepository.currentFirebaseUser()?.uid

    val homeCards: LiveData<List<HomeCardUi>> = if (uid.isNullOrBlank()) {
        bambooRepository.observeDesigns()
            .map { designs ->
                designs.map { d ->
                    HomeCardUi(
                        id = d.id,
                        title = d.title,
                        category = d.category,
                        imageUrl = d.imageUrl,
                        isFavorite = false,
                    )
                }
            }
            .asLiveData()
    } else {
        combine(
            bambooRepository.observeDesigns(),
            bambooRepository.observeFavoriteIds(uid),
        ) { designs, favoriteIds ->
            designs.map { d ->
                HomeCardUi(
                    id = d.id,
                    title = d.title,
                    category = d.category,
                    imageUrl = d.imageUrl,
                    isFavorite = favoriteIds.contains(d.id),
                )
            }
        }.asLiveData()
    }

    fun toggleFavorite(designId: String, shouldFavorite: Boolean) {
        val currentUid = uid ?: return
        viewModelScope.launch {
            bambooRepository.toggleFavorite(currentUid, designId, shouldFavorite)
        }
    }

    data class HomeCardUi(
        val id: String,
        val title: String,
        val category: String,
        val imageUrl: String,
        val isFavorite: Boolean,
    )
}
