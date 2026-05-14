package com.gramaurja.app.ui.profile

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.gramaurja.app.data.local.AppPreferences
import com.gramaurja.app.data.model.UserProfile
import com.gramaurja.app.data.remote.FirebaseAuthRepository
import com.gramaurja.app.data.remote.FirebaseUserRemote
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface ProfileEvent {
    data object Saved : ProfileEvent

    data class Error(val message: String) : ProfileEvent
}

/**
 * Profile mutations refresh FCM topics whenever the transformer zone changes.
 */
class ProfileViewModel(
    application: Application,
    private val uid: String,
    private val authRepository: FirebaseAuthRepository,
    private val userRemote: FirebaseUserRemote,
    val preferences: AppPreferences,
) : AndroidViewModel(application) {
    private val _profile = MutableStateFlow<UserProfile?>(null)
    val profile = _profile.asStateFlow()

    private val _events = MutableSharedFlow<ProfileEvent>(extraBufferCapacity = 1)
    val events = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            userRemote.observeProfile(uid).collect { profile ->
                _profile.value = profile
            }
        }
    }

    fun refreshVoicePreference(enabled: Boolean) {
        preferences.voiceAlertsEnabled = enabled
    }

    fun saveProfile(
        name: String,
        phone: String,
        village: String,
        zoneId: String,
        zoneName: String,
        isAdmin: Boolean,
    ) {
        viewModelScope.launch {
            runCatching {
                val trimmedZone = zoneId.trim()
                val previousZone = _profile.value?.zoneId
                val updated =
                    UserProfile(
                        uid = uid,
                        name = name.trim(),
                        phone = phone.trim(),
                        village = village.trim(),
                        zoneId = trimmedZone,
                        zoneName = zoneName.trim().ifBlank { trimmedZone },
                        admin = isAdmin,
                        fcmToken = _profile.value?.fcmToken,
                    )

                userRemote.writeProfile(updated)

                if (!previousZone.isNullOrBlank() && previousZone != trimmedZone) {
                    userRemote.unregisterZoneTopic(previousZone)
                }
                if (trimmedZone.isNotBlank()) {
                    userRemote.refreshMessagingSubscriptions(trimmedZone)
                }
            }.onSuccess {
                _events.emit(ProfileEvent.Saved)
            }.onFailure { throwable ->
                _events.emit(ProfileEvent.Error(throwable.message ?: "Unable to save"))
            }
        }
    }

    fun logout() {
        authRepository.logout()
    }
}
