package com.gramaurja.app.data.model

/**
 * Live transformer-zone status mirrored from Firebase and cached offline.
 */
data class PowerStatus(
    val zoneId: String,
    val zoneDisplayName: String?,
    val status: PowerState,
    val timestampMillis: Long,
    val updatedBy: String,
    val updatedByUid: String,
)

enum class PowerState {
    ON,
    OFF,
    UNKNOWN,
    ;

    companion object {
        fun fromFirebase(raw: String?): PowerState = when (raw?.trim()?.uppercase()) {
            "ON", "TRUE", "1" -> ON
            "OFF", "FALSE", "0" -> OFF
            else -> UNKNOWN
        }

        fun toFirebase(state: PowerState): String = when (state) {
            PowerState.ON -> "ON"
            PowerState.OFF -> "OFF"
            PowerState.UNKNOWN -> "UNKNOWN"
        }
    }
}
