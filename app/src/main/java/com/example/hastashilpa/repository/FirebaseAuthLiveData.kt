package com.example.hastashilpa.repository

import androidx.lifecycle.LiveData
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser

/** Bridges Firebase auth listener to LiveData for ViewModels (repository-facing). */
class FirebaseAuthLiveData(
    private val auth: FirebaseAuth,
) : LiveData<FirebaseUser?>() {

    private val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        postValue(firebaseAuth.currentUser)
    }

    override fun onActive() {
        auth.addAuthStateListener(listener)
        listener.onAuthStateChanged(auth)
    }

    override fun onInactive() {
        auth.removeAuthStateListener(listener)
    }
}
