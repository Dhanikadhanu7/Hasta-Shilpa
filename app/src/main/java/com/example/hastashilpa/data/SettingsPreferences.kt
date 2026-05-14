package com.example.hastashilpa.data

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate

/** Persists handcrafted UI preferences (theme + language code). */
class SettingsPreferences(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun applyTheme() {
        val mode = when (prefs.getString(KEY_THEME, VALUE_SYSTEM)) {
            VALUE_LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
            VALUE_DARK -> AppCompatDelegate.MODE_NIGHT_YES
            else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
        AppCompatDelegate.setDefaultNightMode(mode)
    }

    fun themeMode(): String = prefs.getString(KEY_THEME, VALUE_SYSTEM) ?: VALUE_SYSTEM

    fun setThemeMode(mode: String) {
        prefs.edit().putString(KEY_THEME, mode).apply()
        applyTheme()
    }

    fun languageCode(): String = prefs.getString(KEY_LANGUAGE, "en") ?: "en"

    fun setLanguageCode(code: String) {
        prefs.edit().putString(KEY_LANGUAGE, code).apply()
    }

    companion object {
        private const val PREFS_NAME = "hasta_prefs"
        private const val KEY_THEME = "theme"
        private const val KEY_LANGUAGE = "language"
        const val VALUE_LIGHT = "light"
        const val VALUE_DARK = "dark"
        const val VALUE_SYSTEM = "system"
    }
}
