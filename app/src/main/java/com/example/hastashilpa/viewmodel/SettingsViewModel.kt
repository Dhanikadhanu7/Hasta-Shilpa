package com.example.hastashilpa.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.example.hastashilpa.data.SettingsPreferences
import com.example.hastashilpa.database.UserEntity
import com.example.hastashilpa.repository.AuthRepository
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val authRepository: AuthRepository,
    private val preferences: SettingsPreferences,
) : ViewModel() {

    private val refreshUser = MutableLiveData(0)

    val roomUser: LiveData<UserEntity?> = refreshUser.switchMap {
        val uid = authRepository.currentFirebaseUser()?.uid
        if (uid == null) MutableLiveData<UserEntity?>(null)
        else authRepository.observeRoomUser(uid).asLiveData()
    }

    val themeMode: String get() = preferences.themeMode()
    val languageCode: String get() = preferences.languageCode()

    fun refreshProfile() {
        refreshUser.value = (refreshUser.value ?: 0) + 1
    }

    fun setThemeMode(mode: String) {
        preferences.setThemeMode(mode)
    }

    fun setLanguage(code: String) {
        preferences.setLanguageCode(code)
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            authRepository.logout()
            onDone()
        }
    }
}
