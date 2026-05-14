package com.gramaurja.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.gramaurja.app.data.local.entity.CachedPowerStatusEntity
import com.gramaurja.app.data.local.entity.PowerHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PowerDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCachedStatus(entity: CachedPowerStatusEntity)

    @Query("SELECT * FROM cached_power_status WHERE zoneId = :zoneId LIMIT 1")
    fun observeCachedStatus(zoneId: String): Flow<CachedPowerStatusEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(entries: List<PowerHistoryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistoryItem(entry: PowerHistoryEntity)

    @Query(
        "SELECT * FROM power_history WHERE zoneId = :zoneId ORDER BY timestampMillis DESC LIMIT :limit",
    )
    fun observeHistoryForZone(zoneId: String, limit: Int): Flow<List<PowerHistoryEntity>>

    @Query("SELECT * FROM power_history ORDER BY timestampMillis DESC LIMIT :limit")
    fun observeAllHistory(limit: Int): Flow<List<PowerHistoryEntity>>

    @Query("DELETE FROM power_history WHERE remoteId = :remoteId")
    suspend fun deleteHistory(remoteId: String)

    @Query("DELETE FROM power_history WHERE zoneId = :zoneId")
    suspend fun clearZoneHistory(zoneId: String)

    @Query("SELECT COUNT(*) FROM power_history")
    suspend fun countHistory(): Int
}
