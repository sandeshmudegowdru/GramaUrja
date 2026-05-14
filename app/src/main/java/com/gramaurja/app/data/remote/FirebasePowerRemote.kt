package com.gramaurja.app.data.remote

import com.gramaurja.app.data.model.PowerHistoryEntry
import com.gramaurja.app.data.model.PowerState
import com.gramaurja.app.data.model.PowerStatus
import com.gramaurja.app.data.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Mock implementation of Power remote.
 */
class FirebasePowerRemote {
    private val _powerStatus = MutableStateFlow(Result.success(
        PowerStatus("ZONE_1", "Main Transformer", PowerState.ON, System.currentTimeMillis(), "Demo", "demo_uid")
    ))
    
    private val _history = MutableStateFlow(Result.success(listOf(
        PowerHistoryEntry("entry_1", "ZONE_1", "Main Transformer", PowerState.ON, System.currentTimeMillis() - 3600000, "Demo", "demo_uid"),
        PowerHistoryEntry("entry_2", "ZONE_1", "Main Transformer", PowerState.OFF, System.currentTimeMillis() - 7200000, "Demo", "demo_uid")
    )))

    fun observePower(zoneId: String): Flow<Result<PowerStatus>> = _powerStatus.asStateFlow()

    fun observeHistory(zoneId: String, limit: Int = 80): Flow<Result<List<PowerHistoryEntry>>> = _history.asStateFlow()

    suspend fun pushPowerUpdate(profile: UserProfile, state: PowerState) {
        val ts = System.currentTimeMillis()
        val entry = PowerHistoryEntry(
            remoteId = ts.toString(),
            zoneId = profile.zoneId,
            zoneDisplayName = profile.zoneName,
            status = state,
            timestampMillis = ts,
            updatedBy = profile.name,
            updatedByUid = profile.uid
        )
        val currentHistory = _history.value.getOrNull() ?: emptyList()
        _history.value = Result.success(listOf(entry) + currentHistory)
        
        _powerStatus.value = Result.success(PowerStatus(
            zoneId = profile.zoneId,
            zoneDisplayName = profile.zoneName,
            status = state,
            timestampMillis = ts,
            updatedBy = profile.name,
            updatedByUid = profile.uid
        ))
    }
}
