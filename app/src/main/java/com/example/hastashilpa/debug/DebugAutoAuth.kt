package com.example.hastashilpa.debug

import android.content.Context
import com.example.hastashilpa.repository.AuthRepository

/**
 * Debug-only helper: auto-fill + auto-submit auth once, then behave like "remember me".
 *
 * Safe to delete later.
 */
object DebugAutoAuth {

    private const val PREFS = "debug_auto_auth"
    private const val KEY_HAS_RUN = "has_run"
    private const val KEY_DID_REGISTER = "did_register"

    data class Config(
        val displayName: String,
        val email: String,
        val password: String,
    )

    fun hasRun(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_HAS_RUN, false)

    fun markRun(context: Context, didRegister: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_HAS_RUN, true)
            .putBoolean(KEY_DID_REGISTER, didRegister)
            .apply()
    }

    fun didRegister(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_DID_REGISTER, false)

    /**
     * First run:
     * - Try login
     * - If login fails, try register then login
     *
     * Later runs:
     * - Only try login
     */
    suspend fun ensureSignedIn(
        context: Context,
        authRepository: AuthRepository,
        config: Config,
    ): Result<Unit> {
        if (authRepository.currentFirebaseUser() != null) return Result.success(Unit)

        val alreadyRan = hasRun(context)
        val loginAttempt = authRepository.login(config.email, config.password)
        if (loginAttempt.isSuccess) {
            if (!alreadyRan) markRun(context, didRegister = false)
            return loginAttempt
        }

        if (alreadyRan) return loginAttempt

        val registerAttempt = authRepository.register(config.displayName, config.email, config.password)
        if (registerAttempt.isSuccess) {
            markRun(context, didRegister = true)
            return authRepository.login(config.email, config.password)
        }

        return registerAttempt
    }
}

