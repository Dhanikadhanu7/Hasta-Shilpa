package com.example.hastashilpa.repository

import com.example.hastashilpa.database.UserDao
import com.example.hastashilpa.database.UserEntity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await

/**
 * Firebase Authentication + Room persistence for offline profile continuity.
 */
class AuthRepository(
    private val userDao: UserDao,
    private val firebaseAuth: FirebaseAuth,
) {

    val authUserLiveData: FirebaseAuthLiveData = FirebaseAuthLiveData(firebaseAuth)

    fun observeRoomUser(uid: String): Flow<UserEntity?> = userDao.observeUser(uid)

    fun currentFirebaseUser(): FirebaseUser? = firebaseAuth.currentUser

    suspend fun login(email: String, password: String): Result<Unit> {
        return try {
            firebaseAuth.signInWithEmailAndPassword(email, password).await()
            persistCurrentUser()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun register(displayName: String, email: String, password: String): Result<Unit> {
        return try {
            firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            val user = firebaseAuth.currentUser ?: return Result.failure(IllegalStateException("No user"))
            val profile = UserProfileChangeRequest.Builder()
                .setDisplayName(displayName)
                .build()
            user.updateProfile(profile).await()
            persistCurrentUser()
            // Registration in Firebase signs in the new user automatically; sign out so the app returns to login flow.
            firebaseAuth.signOut()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun logout() {
        firebaseAuth.signOut()
    }

    private suspend fun persistCurrentUser() {
        val user = firebaseAuth.currentUser ?: return
        userDao.upsert(
            UserEntity(
                uid = user.uid,
                email = user.email.orEmpty(),
                displayName = user.displayName.orEmpty(),
            ),
        )
    }
}
