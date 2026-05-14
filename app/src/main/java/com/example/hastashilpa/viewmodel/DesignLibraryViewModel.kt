package com.example.hastashilpa.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.hastashilpa.HastaShilpaApp
import com.example.hastashilpa.database.DesignEntity
import com.example.hastashilpa.repository.BambooRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DesignLibraryViewModel(
    private val repository: BambooRepository,
    private val userUid: String,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val category = MutableStateFlow<String?>(null)

    val designs: StateFlow<List<DesignEntity>> = combine(
        repository.observeDesigns(),
        query,
        category,
    ) { list, q, cat ->
        list.filter { design ->
            val matchesCat = cat.isNullOrBlank() ||
                cat.equals("All", ignoreCase = true) ||
                design.category.equals(cat, ignoreCase = true)
            val matchesQuery = q.isBlank() ||
                design.title.contains(q, ignoreCase = true) ||
                design.description.contains(q, ignoreCase = true)
            matchesCat && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val favoriteIds: StateFlow<Set<String>> = repository.observeFavoriteIds(userUid)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    private val _syncState = MutableLiveData<SyncUi>(SyncUi.Idle)
    val syncState: LiveData<SyncUi> = _syncState

    fun setQuery(value: String) {
        query.value = value
    }

    fun setCategory(value: String?) {
        category.value = value
    }

    fun syncNow() {
        viewModelScope.launch {
            _syncState.value = SyncUi.Loading
            val result = repository.syncLocalCatalog()
            _syncState.value = result.fold(
                onSuccess = { SyncUi.Done(it) },
                onFailure = { SyncUi.Error(it.message ?: "Unable to sync catalog") },
            )
        }
    }

    fun consumeSync() {
        _syncState.value = SyncUi.Idle
    }

    fun toggleFavorite(designId: String, favorite: Boolean) {
        viewModelScope.launch {
            repository.toggleFavorite(userUid, designId, favorite)
        }
    }

    sealed class SyncUi {
        object Idle : SyncUi()
        object Loading : SyncUi()
        data class Done(val inserted: Int) : SyncUi()
        data class Error(val message: String) : SyncUi()
    }

    class Factory(
        private val app: HastaShilpaApp,
        private val userUid: String,
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(DesignLibraryViewModel::class.java))
            @Suppress("UNCHECKED_CAST")
            return DesignLibraryViewModel(app.bambooRepository, userUid) as T
        }
    }
}
