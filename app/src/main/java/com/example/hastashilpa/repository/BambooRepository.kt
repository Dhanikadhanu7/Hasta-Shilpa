package com.example.hastashilpa.repository

import com.example.hastashilpa.data.local.BambooDesignJsonSource
import com.example.hastashilpa.data.local.BambooDesignMappers
import com.example.hastashilpa.database.DesignDao
import com.example.hastashilpa.database.DesignEntity
import com.example.hastashilpa.database.FavoriteDao
import com.example.hastashilpa.database.FavoriteEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/** Single source of truth for all bamboo/cane design data. */
class BambooRepository(
    private val designDao: DesignDao,
    private val favoriteDao: FavoriteDao,
    private val localJson: BambooDesignJsonSource,
) {
    fun observeDesigns(): Flow<List<DesignEntity>> = designDao.observeDesigns()

    fun observeFavoriteIds(uid: String): Flow<Set<String>> =
        favoriteDao.observeFavoriteIds(uid).map { it.toSet() }

    fun observeFavoriteDesigns(uid: String): Flow<List<DesignEntity>> =
        favoriteDao.observeFavoriteDesigns(uid)

    suspend fun toggleFavorite(uid: String, designId: String, shouldFavorite: Boolean) {
        if (shouldFavorite) {
            favoriteDao.insert(FavoriteEntity(userUid = uid, designId = designId))
        } else {
            favoriteDao.delete(uid, designId)
        }
    }

    suspend fun syncLocalCatalog(limit: Int = 600): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val rows = localJson.readRows(limit = limit)
            val entities = BambooDesignMappers.toDesignEntities(rows)
            designDao.insertAll(entities)
            Result.success(entities.size)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getById(id: String): DesignEntity? = designDao.getById(id)
}
