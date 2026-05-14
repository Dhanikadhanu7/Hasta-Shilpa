package com.example.hastashilpa.database

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Mirrors the signed-in Firebase user for offline profile screens and favorites scope. */
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val uid: String,
    val email: String,
    val displayName: String,
    val updatedAt: Long = System.currentTimeMillis(),
)
