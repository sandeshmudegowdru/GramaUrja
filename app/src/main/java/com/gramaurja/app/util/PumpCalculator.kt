package com.gramaurja.app.util

/**
 * Simple heuristic irrigation timer — tune coefficients with agronomy guidance for production use.
 *
 * Model (minutes) ≈ (acreDemandLitres / effectiveLitresPerMinute)
 * where effectiveLitresPerMinute scales with pump HP.
 */
object PumpCalculator {

    enum class Crop(val litersPerAcreRough: Double, val labelResStrategy: String) {
        Paddy(180_000.0, "paddy"),
        SUGARCANE(220_000.0, "sugarcane"),
        COCONUT(140_000.0, "coconut"),
        TOMATO(110_000.0, "tomato"),
    }

    /**
     * @param acres irrigated area
     * @param pumpHp nameplate HP (positive)
     * @return recommended continuous pumping duration in whole minutes (minimum 5)
     */
    fun recommendedMinutes(crop: Crop, acres: Double, pumpHp: Double): Int {
        require(acres > 0) { "Land size must be positive" }
        require(pumpHp > 0) { "Pump HP must be positive" }

        val litresNeeded = crop.litersPerAcreRough * acres
        val litresPerMinute = pumpHp * LITRES_PER_MINUTE_PER_HP
        val rawMinutes = litresNeeded / litresPerMinute
        return rawMinutes.roundToMinutesCoerced()
    }

    private fun Double.roundToMinutesCoerced(): Int =
        kotlin.math.round(this).toInt().coerceAtLeast(MIN_MINUTES)

    private const val LITRES_PER_MINUTE_PER_HP = 520.0 // heuristic discharge coefficient
    private const val MIN_MINUTES = 5
}
