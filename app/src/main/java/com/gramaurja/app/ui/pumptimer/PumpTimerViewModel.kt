package com.gramaurja.app.ui.pumptimer

import androidx.lifecycle.ViewModel
import com.gramaurja.app.util.PumpCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class PumpTimerViewModel : ViewModel() {
    private val _recommendedMinutes = MutableStateFlow<Int?>(null)
    val recommendedMinutes = _recommendedMinutes.asStateFlow()

    fun calculate(
        crop: PumpCalculator.Crop,
        acres: Double,
        horsePower: Double,
    ) {
        _recommendedMinutes.value =
            runCatching {
                PumpCalculator.recommendedMinutes(crop, acres, horsePower)
            }.getOrNull()
    }
}
