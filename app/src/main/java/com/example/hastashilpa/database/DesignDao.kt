package com.example.hastashilpa.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DesignDao {
    @Query("SELECT * FROM designs ORDER BY title COLLATE NOCASE ASC")
    fun observeDesigns(): Flow<List<DesignEntity>>

    @Query("SELECT * FROM designs WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): DesignEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(designs: List<DesignEntity>)

    @Query("SELECT COUNT(*) FROM designs")
    suspend fun countDesigns(): Int
}
