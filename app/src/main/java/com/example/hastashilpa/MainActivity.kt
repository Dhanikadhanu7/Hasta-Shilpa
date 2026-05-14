package com.example.hastashilpa

import android.content.Context
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.findNavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.navOptions
import androidx.navigation.ui.setupWithNavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import com.example.hastashilpa.data.LocaleHelper
import com.example.hastashilpa.data.SettingsPreferences
import com.example.hastashilpa.databinding.ActivityMainBinding
import com.google.firebase.auth.FirebaseAuth

/**
 * Single-activity host for Navigation Component; start destination adapts to Firebase session.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun attachBaseContext(newBase: Context) {
        val prefs = SettingsPreferences(newBase)
        super.attachBaseContext(LocaleHelper.wrap(newBase, prefs.languageCode()))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        SettingsPreferences(this).applyTheme()
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            val navController = findNavController()
            val graph = navController.navInflater.inflate(R.navigation.nav_graph)
            val startDestination = intent?.getIntExtra(EXTRA_START_DESTINATION_ID, 0)
                ?.takeIf { it != 0 }
                // IMPORTANT: only Splash decides Home vs Login. If MainActivity is launched directly
                // (e.g., from IDE run configuration), default to Login to avoid bypassing auth flow.
                ?: R.id.loginFragment
            graph.setStartDestination(startDestination)
            navController.graph = graph
        }
        setupBottomNav(findNavController())
    }

    private fun findNavController(): NavController {
        val navHost = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        return navHost.navController
    }

    private fun setupBottomNav(navController: NavController) {
        val topLevel = setOf(
            R.id.homeFragment,
            R.id.marketplaceFragment,
            R.id.costCalculatorFragment,
            R.id.favoritesFragment,
            R.id.settingsFragment,
        )

        binding.bottomNav.setOnItemSelectedListener { item ->
            val destinationId = item.itemId
            if (destinationId == navController.currentDestination?.id) return@setOnItemSelectedListener true
            if (destinationId == R.id.homeFragment) {
                navController.navigate(
                    R.id.homeFragment,
                    null,
                    navOptions {
                        launchSingleTop = true
                        restoreState = true
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                    },
                )
            } else {
                navController.navigate(
                    destinationId,
                    null,
                    navOptions {
                        launchSingleTop = true
                        restoreState = true
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                    },
                )
            }
            true
        }

        navController.addOnDestinationChangedListener { _, destination, _ ->
            val shouldShow = destination.id in topLevel
            binding.bottomNav.visibility = if (shouldShow) View.VISIBLE else View.GONE
            if (shouldShow) {
                val selected = destination.hierarchy.firstOrNull { it.id in topLevel }?.id ?: destination.id
                if (binding.bottomNav.selectedItemId != selected) {
                    binding.bottomNav.selectedItemId = selected
                }
            }
        }
    }

    companion object {
        const val EXTRA_START_DESTINATION_ID = "start_destination_id"
    }
}
