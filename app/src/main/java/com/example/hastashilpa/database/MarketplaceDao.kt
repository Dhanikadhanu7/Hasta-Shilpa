package com.example.hastashilpa.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MarketplaceDao {
    @Query("SELECT * FROM marketplace_products ORDER BY createdAt DESC")
    fun observeProducts(): Flow<List<MarketplaceProductEntity>>

    @Query("SELECT COUNT(*) FROM marketplace_products")
    suspend fun countProducts(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(product: MarketplaceProductEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(products: List<MarketplaceProductEntity>)

    @Query("SELECT * FROM marketplace_products WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): MarketplaceProductEntity?
}
