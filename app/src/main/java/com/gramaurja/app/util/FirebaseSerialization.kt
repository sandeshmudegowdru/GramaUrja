package com.gramaurja.app.util

import com.google.firebase.database.DataSnapshot
import com.gramaurja.app.data.model.PowerHistoryEntry
import com.gramaurja.app.data.model.PowerState
import com.gramaurja.app.data.model.PowerStatus
import com.gramaurja.app.data.model.UserProfile

internal fun DataSnapshot.toUserProfile(uid: String): UserProfile =
    UserProfile(
        uid = uid,
        name = child("name").value?.toString().orEmpty(),
        phone = child("phone").value?.toString().orEmpty(),
        village = child("village").value?.toString().orEmpty(),
        zoneId = child("zoneId").value?.toString().orEmpty(),
        zoneName = child("zoneName").value?.toString().orEmpty(),
        admin = child("admin").getValue(Boolean::class.java) == true,
        fcmToken = child("fcmToken").value?.toString(),
    )

internal fun DataSnapshot.toPowerStatus(zoneId: String): PowerStatus {
    val statusRaw = child("status").value?.toString()
    val state = PowerState.fromFirebase(statusRaw)
    return PowerStatus(
        zoneId = zoneId,
        zoneDisplayName = child("zoneName").value?.toString(),
        status = state,
        timestampMillis = child("timestamp").getValue(Long::class.java) ?: System.currentTimeMillis(),
        updatedBy = child("updatedBy").value?.toString().orEmpty(),
        updatedByUid = child("updatedByUid").value?.toString().orEmpty(),
    )
}

internal fun DataSnapshot.toHistoryEntry(zoneId: String, remoteId: String): PowerHistoryEntry =
    PowerHistoryEntry(
        remoteId = remoteId,
        zoneId = zoneId,
        zoneDisplayName = child("zoneName").value?.toString(),
        status = PowerState.fromFirebase(child("status").value?.toString()),
        timestampMillis = child("timestamp").getValue(Long::class.java) ?: System.currentTimeMillis(),
        updatedBy = child("updatedBy").value?.toString().orEmpty(),
        updatedByUid = child("updatedByUid").value?.toString().orEmpty(),
    )
