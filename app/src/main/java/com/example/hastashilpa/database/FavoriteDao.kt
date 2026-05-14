package com.example.hastashilpa.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {
    @Query(
        """
        SELECT designs.* FROM designs
        INNER JOIN favorites ON designs.id = favorites.designId
        WHERE favorites.userUid = :uid
        ORDER BY favorites.savedAt DESC
        """,
    )
    fun observeFavoriteDesigns(uid: String): Flow<List<DesignEntity>>

    @Query("SELECT designId FROM favorites WHERE userUid = :uid")
    fun observeFavoriteIds(uid: String): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE userUid = :uid AND designId = :designId")
    suspend fun delete(uid: String, designId: String)
}
