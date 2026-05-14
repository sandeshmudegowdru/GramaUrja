package com.gramaurja.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "power_history",
    indices = [
        Index(value = ["remoteId"], unique = true),
        Index(value = ["zoneId", "timestampMillis"]),
    ],
)
data class PowerHistoryEntity(
    @PrimaryKey(autoGenerate = true) val localId: Long = 0,
    val remoteId: String,
    val zoneId: String,
    val zoneDisplayName: String?,
    val statusRaw: String,
    val timestampMillis: Long,
    val updatedBy: String,
    val updatedByUid: String,
)
