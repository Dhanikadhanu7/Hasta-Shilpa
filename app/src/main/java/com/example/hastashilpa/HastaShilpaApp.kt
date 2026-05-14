package com.example.hastashilpa

import android.app.Application
import android.util.Log
import androidx.lifecycle.ViewModelProvider
import com.example.hastashilpa.data.local.BambooDesignJsonSource
import com.example.hastashilpa.database.HastaShilpaDatabase
import com.example.hastashilpa.repository.AuthRepository
import com.example.hastashilpa.repository.BambooRepository
import com.example.hastashilpa.repository.MarketplaceRepository
import com.example.hastashilpa.viewmodel.HastaShilpaViewModelFactory
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class HastaShilpaApp : Application() {

    lateinit var database: HastaShilpaDatabase
        private set

    lateinit var authRepository: AuthRepository
        private set

    lateinit var bambooRepository: BambooRepository
        private set

    lateinit var marketplaceRepository: MarketplaceRepository
        private set

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        database = HastaShilpaDatabase.getInstance(this)
        val localJson = BambooDesignJsonSource(this)
        authRepository = AuthRepository(database.userDao(), FirebaseAuth.getInstance())
        bambooRepository = BambooRepository(
            database.designDao(),
            database.favoriteDao(),
            localJson,
        )
        marketplaceRepository = MarketplaceRepository(database.marketplaceDao(), localJson)

        applicationScope.launch {
            seedIfEmpty()
            reseedFromJsonIfNeeded()
        }
    }

    private suspend fun seedIfEmpty() {
        val designsEmpty = database.designDao().countDesigns() == 0
        Log.d("JSON_DEBUG", "DB counts: designsEmpty=$designsEmpty")
        if (!designsEmpty) return

        if (designsEmpty) {
            val seeded = bambooRepository.syncLocalCatalog(limit = 800).getOrNull()
            Log.d("JSON_DEBUG", "Seeded designs from JSON = ${seeded ?: -1}")
        }

    }

    /**
     * Ensures existing installs still get JSON content at least once,
     * without requiring users to uninstall/clear data.
     */
    private suspend fun reseedFromJsonIfNeeded() {
        val prefs = getSharedPreferences("json_seed_prefs", MODE_PRIVATE)
        val alreadySeeded = prefs.getBoolean("bamboo_designs_seeded_v1", false)
        if (alreadySeeded) return

        val seededDesigns = bambooRepository.syncLocalCatalog(limit = 800).getOrNull() ?: 0
        Log.d("JSON_DEBUG", "Reseed attempt: designs=$seededDesigns")
        if (seededDesigns > 0) {
            prefs.edit().putBoolean("bamboo_designs_seeded_v1", true).apply()
            Log.d("JSON_DEBUG", "Marked bamboo_designs_seeded_v1=true")
        }
    }

    fun defaultViewModelFactory(): ViewModelProvider.Factory =
        HastaShilpaViewModelFactory(this)
}
