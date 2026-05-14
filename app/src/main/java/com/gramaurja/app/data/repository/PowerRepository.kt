package com.gramaurja.app.data.repository

import com.gramaurja.app.data.local.dao.PowerDao
import com.gramaurja.app.data.model.PowerHistoryEntry
import com.gramaurja.app.data.model.PowerState
import com.gramaurja.app.data.model.PowerStatus
import com.gramaurja.app.data.model.UserProfile
import com.gramaurja.app.data.remote.FirebasePowerRemote
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Bridges Firebase realtime listeners with Room offline caches.
 */
class PowerRepository(
    private val dao: PowerDao,
    private val remote: FirebasePowerRemote,
) {
    fun observeCachedPower(zoneId: String): Flow<PowerStatus?> =
        dao.observeCachedStatus(zoneId).map { entity ->
            entity?.toPowerStatus()
        }

    fun observeLivePower(zoneId: String): Flow<Result<PowerStatus>> = remote.observePower(zoneId)

    fun observeLiveHistory(zoneId: String): Flow<Result<List<PowerHistoryEntry>>> =
        remote.observeHistory(zoneId)

    suspend fun persistCached(status: PowerStatus) {
        dao.upsertCachedStatus(status.toCachedEntity(System.currentTimeMillis()))
    }

    suspend fun persistHistory(entries: List<PowerHistoryEntry>) {
        if (entries.isEmpty()) return
        dao.insertHistory(entries.map { it.toEntity() })
    }

    suspend fun submitPowerUpdate(profile: UserProfile, state: PowerState) {
        remote.pushPowerUpdate(profile, state)
    }

    fun observeLocalHistoryForZone(zoneId: String, limit: Int = 200): Flow<List<com.gramaurja.app.data.local.entity.PowerHistoryEntity>> =
        dao.observeHistoryForZone(zoneId, limit)

    fun observeLocalHistoryAll(limit: Int = 400): Flow<List<com.gramaurja.app.data.local.entity.PowerHistoryEntity>> =
        dao.observeAllHistory(limit)

    suspend fun deleteLocalHistory(remoteId: String) {
        dao.deleteHistory(remoteId)
    }
}
