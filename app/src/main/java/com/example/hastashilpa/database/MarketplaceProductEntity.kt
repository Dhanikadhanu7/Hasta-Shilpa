package com.example.hastashilpa.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "marketplace_products")
data class MarketplaceProductEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String,
    val material: String,
    val laborHours: Double,
    val bambooPoles: Int,
    val localMaterialCost: Double,
    val suggestedPrice: Double,
    val dimensions: String,
    val description: String,
    val imageUrl: String,
    val blueprintImageUrl: String,
    val blueprintPdfUrl: String,
    val artisanName: String,
    val createdAt: Long = System.currentTimeMillis(),
)
