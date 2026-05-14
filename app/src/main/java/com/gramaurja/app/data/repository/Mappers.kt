package com.gramaurja.app.data.repository

import com.gramaurja.app.data.local.entity.CachedPowerStatusEntity
import com.gramaurja.app.data.local.entity.PowerHistoryEntity
import com.gramaurja.app.data.model.PowerHistoryEntry
import com.gramaurja.app.data.model.PowerState
import com.gramaurja.app.data.model.PowerStatus

internal fun CachedPowerStatusEntity.toPowerStatus(): PowerStatus =
    PowerStatus(
        zoneId = zoneId,
        zoneDisplayName = zoneDisplayName,
        status = PowerState.fromFirebase(statusRaw),
        timestampMillis = timestampMillis,
        updatedBy = updatedBy,
        updatedByUid = updatedByUid,
    )

internal fun PowerStatus.toCachedEntity(syncedAtMillis: Long): CachedPowerStatusEntity =
    CachedPowerStatusEntity(
        zoneId = zoneId,
        zoneDisplayName = zoneDisplayName,
        statusRaw = PowerState.toFirebase(status),
        timestampMillis = timestampMillis,
        updatedBy = updatedBy,
        updatedByUid = updatedByUid,
        syncedAtMillis = syncedAtMillis,
    )

internal fun PowerHistoryEntity.toEntry(): PowerHistoryEntry =
    PowerHistoryEntry(
        remoteId = remoteId,
        zoneId = zoneId,
        zoneDisplayName = zoneDisplayName,
        status = PowerState.fromFirebase(statusRaw),
        timestampMillis = timestampMillis,
        updatedBy = updatedBy,
        updatedByUid = updatedByUid,
    )

internal fun PowerHistoryEntry.toEntity(): PowerHistoryEntity =
    PowerHistoryEntity(
        remoteId = remoteId,
        zoneId = zoneId,
        zoneDisplayName = zoneDisplayName,
        statusRaw = PowerState.toFirebase(status),
        timestampMillis = timestampMillis,
        updatedBy = updatedBy,
        updatedByUid = updatedByUid,
    )
