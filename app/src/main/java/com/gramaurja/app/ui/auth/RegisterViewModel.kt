package com.gramaurja.app.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gramaurja.app.data.model.UserProfile
import com.gramaurja.app.data.remote.FirebaseAuthRepository
import com.gramaurja.app.data.remote.FirebaseUserRemote
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

sealed interface RegisterEvent {
    data object Success : RegisterEvent

    data class Error(val message: String) : RegisterEvent
}

class RegisterViewModel(
    private val authRepository: FirebaseAuthRepository,
    private val userRemote: FirebaseUserRemote,
) : ViewModel() {
    private val _events = MutableSharedFlow<RegisterEvent>(extraBufferCapacity = 1)
    val events = _events.asSharedFlow()

    fun register(
        name: String,
        phone: String,
        village: String,
        zoneId: String,
        email: String,
        password: String,
    ) {
        viewModelScope.launch {
            runCatching {
                authRepository.register(email.trim(), password)
                val uid =
                    authRepository.currentUid()
                        ?: error("Firebase UID missing after registration")
                val trimmedZone = zoneId.trim()
                val profile =
                    UserProfile(
                        uid = uid,
                        name = name.trim(),
                        phone = phone.trim(),
                        village = village.trim(),
                        zoneId = trimmedZone,
                        zoneName = trimmedZone,
                        admin = false,
                        fcmToken = null,
                    )
                userRemote.writeProfile(profile)
                userRemote.refreshMessagingSubscriptions(trimmedZone)
            }.onSuccess {
                _events.emit(RegisterEvent.Success)
            }.onFailure { error ->
                _events.emit(RegisterEvent.Error(error.message ?: "Registration failed"))
            }
        }
    }
}
