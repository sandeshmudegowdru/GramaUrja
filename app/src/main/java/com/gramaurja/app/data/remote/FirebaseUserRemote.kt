package com.gramaurja.app.data.remote

import com.gramaurja.app.data.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull

/**
 * Mock implementation of User remote.
 */
class FirebaseUserRemote {
    private val profileMap = mutableMapOf<String, MutableStateFlow<UserProfile?>>()

    fun observeProfile(uid: String): Flow<UserProfile> {
        return profileMap.getOrPut(uid) { 
            MutableStateFlow(UserProfile(uid = uid, name = "Demo User", phone = "9999999999", village = "Demo Village", zoneId = "ZONE_1")) 
        }.filterNotNull()
    }

    suspend fun writeProfile(profile: UserProfile) {
        profileMap.getOrPut(profile.uid) { MutableStateFlow(null) }.value = profile
    }

    suspend fun refreshMessagingSubscriptions(zoneId: String) {
        // No-op in mock
    }

    suspend fun unregisterZoneTopic(zoneId: String) {
        // No-op in mock
    }
}
