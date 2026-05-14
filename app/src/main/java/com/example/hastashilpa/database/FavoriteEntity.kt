package com.example.hastashilpa.database

import androidx.room.Entity

@Entity(
    tableName = "favorites",
    primaryKeys = ["userUid", "designId"],
)
data class FavoriteEntity(
    val userUid: String,
    val designId: String,
    val savedAt: Long = System.currentTimeMillis(),
)
