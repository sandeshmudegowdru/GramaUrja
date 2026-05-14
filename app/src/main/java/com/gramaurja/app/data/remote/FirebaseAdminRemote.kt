package com.gramaurja.app.data.remote

data class AdminReportSummary(
    val zoneCount: Int,
    val historyEntryCount: Int,
)

/**
 * Mock implementation of Admin remote.
 */
class FirebaseAdminRemote {
    suspend fun addZone(zoneId: String, displayName: String) {
        // No-op in mock
    }

    suspend fun deleteHistoryEntry(zoneId: String, remoteId: String) {
        // No-op in mock
    }

    suspend fun loadReportSummary(): AdminReportSummary {
        return AdminReportSummary(
            zoneCount = 5,
            historyEntryCount = 150
        )
    }
}
