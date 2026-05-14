package com.gramaurja.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_power_status")
data class CachedPowerStatusEntity(
    @PrimaryKey val zoneId: String,
    val zoneDisplayName: String?,
    val statusRaw: String,
    val timestampMillis: Long,
    val updatedBy: String,
    val updatedByUid: String,
    val syncedAtMillis: Long,
)
