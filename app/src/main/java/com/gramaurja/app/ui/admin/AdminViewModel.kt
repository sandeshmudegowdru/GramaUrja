package com.gramaurja.app.ui.admin

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.gramaurja.app.data.local.entity.PowerHistoryEntity
import com.gramaurja.app.data.remote.AdminReportSummary
import com.gramaurja.app.data.remote.FirebaseAdminRemote
import com.gramaurja.app.data.remote.FirebaseUserRemote
import com.gramaurja.app.data.repository.PowerRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AdminEvent {
    data object ZoneAdded : AdminEvent

    data object EntryDeleted : AdminEvent

    data class Error(val message: String) : AdminEvent
}

/**
 * Administrative helpers — remember to enforce RBAC through Firebase Security Rules.
 */
class AdminViewModel(
    application: Application,
    uid: String,
    private val adminRemote: FirebaseAdminRemote,
    private val powerRepository: PowerRepository,
    userRemote: FirebaseUserRemote,
) : AndroidViewModel(application) {
    private val _summary = MutableStateFlow<AdminReportSummary?>(null)
    val summary = _summary.asStateFlow()

    private val _events = MutableSharedFlow<AdminEvent>(extraBufferCapacity = 1)
    val events = _events.asSharedFlow()

    val isAdmin: StateFlow<Boolean> =
        userRemote.observeProfile(uid)
            .map { it.admin }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    val recentEntries: StateFlow<List<PowerHistoryEntity>> =
        powerRepository.observeLocalHistoryAll(limit = 120)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        refreshSummary()
    }

    fun refreshSummary() {
        viewModelScope.launch {
            runCatching {
                adminRemote.loadReportSummary()
            }.onSuccess {
                _summary.value = it
            }.onFailure { throwable ->
                _events.emit(AdminEvent.Error(throwable.message ?: "Unable to load reports"))
            }
        }
    }

    fun addZone(
        zoneId: String,
        displayName: String,
    ) {
        viewModelScope.launch {
            runCatching {
                adminRemote.addZone(zoneId, displayName)
            }.onSuccess {
                _events.emit(AdminEvent.ZoneAdded)
                refreshSummary()
            }.onFailure { throwable ->
                _events.emit(AdminEvent.Error(throwable.message ?: "Unable to add zone"))
            }
        }
    }

    fun deleteEntry(entry: PowerHistoryEntity) {
        viewModelScope.launch {
            runCatching {
                adminRemote.deleteHistoryEntry(entry.zoneId, entry.remoteId)
                powerRepository.deleteLocalHistory(entry.remoteId)
            }.onSuccess {
                _events.emit(AdminEvent.EntryDeleted)
                refreshSummary()
            }.onFailure { throwable ->
                _events.emit(AdminEvent.Error(throwable.message ?: "Unable to delete entry"))
            }
        }
    }
}
