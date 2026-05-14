package com.example.hastashilpa.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        DesignEntity::class,
        FavoriteEntity::class,
        UserEntity::class,
        MarketplaceProductEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class HastaShilpaDatabase : RoomDatabase() {

    abstract fun designDao(): DesignDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun userDao(): UserDao
    abstract fun marketplaceDao(): MarketplaceDao

    companion object {
        @Volatile
        private var instance: HastaShilpaDatabase? = null

        fun getInstance(context: Context): HastaShilpaDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    HastaShilpaDatabase::class.java,
                    "hasta_shilpa.db",
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { instance = it }
            }
        }
    }
}

