package com.gramaurja.app.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gramaurja.app.data.local.entity.PowerHistoryEntity
import com.gramaurja.app.data.model.PowerState
import com.gramaurja.app.data.repository.PowerRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class AnalyticsPoint(
    val label: String,
    val onRatio: Float,
)

/**
 * Lightweight chart series derived purely from cached Room rows (demo-friendly analytics).
 */
class AnalyticsViewModel(
    powerRepository: PowerRepository,
) : ViewModel() {
    val weeklySeries: StateFlow<List<AnalyticsPoint>> =
        powerRepository.observeLocalHistoryAll(limit = 3_000).map { rows ->
            buildLastSevenDays(rows)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    private fun buildLastSevenDays(entries: List<PowerHistoryEntity>): List<AnalyticsPoint> {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)

        val dayMillis = 24L * 60L * 60L * 1000L
        val end = calendar.timeInMillis
        val start = end - dayMillis * 6

        val buckets = LinkedHashMap<Long, Pair<Int, Int>>() // dayStart -> onCount,total

        for (offset in 0 until 7) {
            val key = start + offset * dayMillis
            buckets[key] = 0 to 0
        }

        entries.forEach { entity ->
            val ts = entity.timestampMillis
            if (ts < start || ts > end + dayMillis) return@forEach

            calendar.timeInMillis = ts
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)
            val dayKey = calendar.timeInMillis
            if (!buckets.containsKey(dayKey)) return@forEach

            val current = buckets.getValue(dayKey)
            val isOn = PowerState.fromFirebase(entity.statusRaw) == PowerState.ON
            buckets[dayKey] =
                if (isOn) {
                    current.first + 1 to current.second + 1
                } else {
                    current.first to current.second + 1
                }
        }

        val labelFormat = SimpleDateFormat("EEE", Locale.getDefault())

        return buckets.entries.sortedBy { it.key }.map { (dayStart, counts) ->
            val (onCount, total) = counts
            val ratio =
                if (total == 0) {
                    0f
                } else {
                    onCount.toFloat() / total.toFloat()
                }
            AnalyticsPoint(
                label = labelFormat.format(dayStart),
                onRatio = ratio,
            )
        }
    }
}
