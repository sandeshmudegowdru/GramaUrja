package com.gramaurja.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.gramaurja.app.data.local.dao.PowerDao
import com.gramaurja.app.data.local.entity.CachedPowerStatusEntity
import com.gramaurja.app.data.local.entity.PowerHistoryEntity

@Database(
    entities = [
        CachedPowerStatusEntity::class,
        PowerHistoryEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun powerDao(): PowerDao

    companion object {
        private const val DB_NAME = "gramaurja.db"

        fun create(appContext: Context): AppDatabase =
            Room.databaseBuilder(appContext, AppDatabase::class.java, DB_NAME)
                .fallbackToDestructiveMigration()
                .build()
    }
}
