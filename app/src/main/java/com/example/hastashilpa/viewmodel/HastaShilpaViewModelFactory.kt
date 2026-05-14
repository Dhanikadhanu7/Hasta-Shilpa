package com.example.hastashilpa.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.hastashilpa.HastaShilpaApp
import com.example.hastashilpa.data.SettingsPreferences

@Suppress("UNCHECKED_CAST")
class HastaShilpaViewModelFactory(
    private val app: HastaShilpaApp,
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(LoginViewModel::class.java) ->
                LoginViewModel(app.authRepository) as T
            modelClass.isAssignableFrom(RegisterViewModel::class.java) ->
                RegisterViewModel(app.authRepository) as T
            modelClass.isAssignableFrom(HomeViewModel::class.java) ->
                HomeViewModel(app.bambooRepository, app.authRepository) as T
            modelClass.isAssignableFrom(CostCalculatorViewModel::class.java) ->
                CostCalculatorViewModel() as T
            modelClass.isAssignableFrom(MarketplaceViewModel::class.java) ->
                MarketplaceViewModel(app.bambooRepository) as T
            modelClass.isAssignableFrom(MarketplaceAddViewModel::class.java) ->
                MarketplaceAddViewModel(app.marketplaceRepository) as T
            modelClass.isAssignableFrom(SettingsViewModel::class.java) ->
                SettingsViewModel(app.authRepository, SettingsPreferences(app)) as T
            else -> throw IllegalArgumentException("Unknown VM ${modelClass.simpleName}")
        }
    }
}
