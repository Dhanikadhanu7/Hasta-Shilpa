package com.example.hastashilpa.data

import android.content.Context

object AuthPrefs {
    private const val PREFS = "auth_prefs"
    private const val KEY_LAST_EMAIL = "last_email"

    fun saveLastEmail(context: Context, email: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LAST_EMAIL, email.trim())
            .apply()
    }

    fun getLastEmail(context: Context): String {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_LAST_EMAIL, "")
            .orEmpty()
    }
}
