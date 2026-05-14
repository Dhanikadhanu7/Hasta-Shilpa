package com.example.hastashilpa.repository

import com.example.hastashilpa.database.MarketplaceDao
import com.example.hastashilpa.database.MarketplaceProductEntity
import com.example.hastashilpa.data.local.BambooDesignJsonSource
import com.example.hastashilpa.data.local.BambooDesignMappers
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.util.UUID

class MarketplaceRepository(
    private val marketplaceDao: MarketplaceDao,
    private val localJson: BambooDesignJsonSource,
) {

    fun observeProducts(): Flow<List<MarketplaceProductEntity>> = marketplaceDao.observeProducts()

    /** Seeds/merges marketplace rows from local JSON into Room. */
    suspend fun seedFromLocalJson(limit: Int = 600): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val rows = localJson.readRows(limit = limit)
            val entities = BambooDesignMappers.toMarketplaceEntities(rows)
            marketplaceDao.insertAll(entities)
            Result.success(entities.size)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addProduct(title: String, priceInr: Double, description: String, artisanName: String) {
        require(title.isNotBlank()) { "Title is required." }
        require(artisanName.isNotBlank()) { "Artisan name is required." }
        require(description.isNotBlank()) { "Description is required." }
        require(priceInr > 0.0) { "Price must be greater than 0." }

        val entity = MarketplaceProductEntity(
            id = UUID.randomUUID().toString(),
            title = title.trim(),
            category = "eco-friendly handcrafted products",
            material = "Bamboo and cane",
            laborHours = 0.0,
            bambooPoles = 0,
            localMaterialCost = 0.0,
            suggestedPrice = priceInr,
            dimensions = "Custom",
            description = description.trim(),
            imageUrl = "",
            blueprintImageUrl = "",
            blueprintPdfUrl = "",
            artisanName = artisanName.trim(),
        )
        marketplaceDao.insert(entity)
    }

    suspend fun getProduct(id: String): MarketplaceProductEntity? = marketplaceDao.getById(id)
}
