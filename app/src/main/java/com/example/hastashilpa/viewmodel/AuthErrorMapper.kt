package com.example.hastashilpa.viewmodel

import com.google.firebase.auth.FirebaseAuthException

internal fun Throwable.toAuthUserMessage(defaultMessage: String): String {
    val code = (this as? FirebaseAuthException)?.errorCode ?: return message ?: defaultMessage
    return when (code) {
        "CONFIGURATION_NOT_FOUND" ->
            "Firebase app configuration is incomplete. Check package name, SHA keys, and google-services.json."
        "OPERATION_NOT_ALLOWED" ->
            "Email/Password sign-in is disabled in Firebase. Enable it in Authentication -> Sign-in method."
        "APP_NOT_AUTHORIZED" ->
            "This app is not authorized in Firebase. Verify package name and SHA certificate fingerprints."
        "INVALID_LOGIN_CREDENTIALS" ->
            "Invalid email or password."
        "INVALID_EMAIL" ->
            "Please enter a valid email address."
        "EMAIL_EXISTS",
        "EMAIL_ALREADY_IN_USE" ->
            "This email is already registered. Please sign in."
        "WEAK_PASSWORD" ->
            "Password is too weak. Use at least 6 characters."
        "NETWORK_REQUEST_FAILED" ->
            "Network error. Check your internet connection and try again."
        "TOO_MANY_ATTEMPTS_TRY_LATER" ->
            "Too many attempts. Please wait and try again."
        else -> message ?: defaultMessage
    }
}

