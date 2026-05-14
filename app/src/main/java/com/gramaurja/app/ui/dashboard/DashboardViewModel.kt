package com.gramaurja.app.ui.dashboard

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.gramaurja.app.data.model.PowerState
import com.gramaurja.app.data.model.PowerStatus
import com.gramaurja.app.data.model.UserProfile
import com.gramaurja.app.data.remote.FirebaseUserRemote
import com.gramaurja.app.data.repository.PowerRepository
import com.gramaurja.app.util.KannadaVoiceAlerts
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.coroutineScope

/**
 * Coordinates realtime listeners, offline caches, and optional Kannada cues for the home dashboard.
 */
class DashboardViewModel(
    application: Application,
    private val uid: String,
    private val powerRepository: PowerRepository,
    private val userRemote: FirebaseUserRemote,
    private val voiceAlerts: KannadaVoiceAlerts,
) : AndroidViewModel(application) {
    private val _profile = MutableStateFlow<UserProfile?>(null)
    val profile = _profile.asStateFlow()

    private val _power = MutableStateFlow<PowerStatus?>(null)
    val power = _power.asStateFlow()

    private val _busy = MutableStateFlow(false)
    val busy = _busy.asStateFlow()

    private val _errors = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val errors = _errors.asSharedFlow()

    init {
        viewModelScope.launch {
            userRemote.observeProfile(uid).collect { profile ->
                _profile.value = profile
            }
        }

        viewModelScope.launch {
            userRemote.observeProfile(uid)
                .map { it.zoneId }
                .distinctUntilChanged()
                .collectLatest { zoneId ->
                    if (zoneId.isBlank()) {
                        _power.value = null
                        return@collectLatest
                    }

                    coroutineScope {
                        launch {
                            powerRepository.observeLivePower(zoneId).collect { result ->
                                result.onSuccess { snapshot ->
                                    powerRepository.persistCached(snapshot)
                                }
                            }
                        }

                        launch {
                            powerRepository.observeLiveHistory(zoneId).collect { result ->
                                result.onSuccess { entries ->
                                    powerRepository.persistHistory(entries)
                                }
                            }
                        }

                        launch {
                            var previousAnnounced: PowerState? = null
                            powerRepository.observeCachedPower(zoneId).collect { cached ->
                                _power.value = cached

                                val status = cached?.status ?: return@collect
                                if (status == PowerState.UNKNOWN) return@collect

                                val prior = previousAnnounced
                                if (prior != null && status != prior) {
                                    voiceAlerts.announcePower(status)
                                }
                                previousAnnounced = status
                            }
                        }
                    }
                }
        }
    }

    fun submitPower(state: PowerState) {
        val profileSnapshot = _profile.value
        if (profileSnapshot == null) {
            emitError("Profile still loading — try again in a moment")
            return
        }
        if (profileSnapshot.zoneId.isBlank()) {
            emitError("Please enter your transformer zone under Profile")
            return
        }

        viewModelScope.launch {
            _busy.value = true
            runCatching {
                powerRepository.submitPowerUpdate(profileSnapshot, state)
            }.onFailure { throwable ->
                emitError(throwable.message ?: "Unable to publish status")
            }
            _busy.value = false
        }
    }

    private fun emitError(message: String) {
        viewModelScope.launch {
            _errors.emit(message)
        }
    }
}
