@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

package com.gramaurja.app.ui.history

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.gramaurja.app.data.local.entity.PowerHistoryEntity
import com.gramaurja.app.data.remote.FirebaseUserRemote
import com.gramaurja.app.data.repository.PowerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

enum class HistoryFilter {
    MY_ZONE,
    ALL_CACHED,
}

/**
 * RecyclerView feed backed by Room with optional multi-zone cache + simple text search.
 */
class HistoryViewModel(
    application: Application,
    uid: String,
    private val powerRepository: PowerRepository,
    userRemote: FirebaseUserRemote,
) : AndroidViewModel(application) {
    private val filterMode = MutableStateFlow(HistoryFilter.MY_ZONE)
    private val query = MutableStateFlow("")

    val items: StateFlow<List<PowerHistoryEntity>> =
        combine(
            userRemote.observeProfile(uid),
            filterMode,
            query,
        ) { profile, filter, q ->
            Triple(profile.zoneId, filter, q)
        }.flatMapLatest { (zoneId, filter, q) ->
            val flow =
                when (filter) {
                    HistoryFilter.MY_ZONE ->
                        powerRepository.observeLocalHistoryForZone(
                            zoneId.ifBlank { "__unset__" },
                            limit = 400,
                        )
                    HistoryFilter.ALL_CACHED ->
                        powerRepository.observeLocalHistoryAll(limit = 800)
                }

            flow.map { list ->
                val needle = q.trim().lowercase()
                if (needle.isEmpty()) {
                    list
                } else {
                    list.filter {
                        it.updatedBy.lowercase().contains(needle) ||
                            it.zoneId.lowercase().contains(needle) ||
                            it.statusRaw.lowercase().contains(needle) ||
                            (it.zoneDisplayName?.lowercase()?.contains(needle) == true)
                    }
                }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    fun setFilter(mode: HistoryFilter) {
        filterMode.value = mode
    }

    fun updateQuery(text: String) {
        query.value = text
    }
}
