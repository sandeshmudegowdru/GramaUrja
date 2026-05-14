package com.gramaurja.app.data.model

/**
 * Single crowdsourced update shown in history / admin cleanup screens.
 */
data class PowerHistoryEntry(
    val remoteId: String,
    val zoneId: String,
    val zoneDisplayName: String?,
    val status: PowerState,
    val timestampMillis: Long,
    val updatedBy: String,
    val updatedByUid: String,
)
