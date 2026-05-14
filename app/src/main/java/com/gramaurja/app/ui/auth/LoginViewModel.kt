package com.gramaurja.app.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gramaurja.app.data.remote.FirebaseAuthRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

sealed interface LoginEvent {
    data object Success : LoginEvent

    data class Error(val message: String) : LoginEvent
}

class LoginViewModel(
    private val authRepository: FirebaseAuthRepository,
) : ViewModel() {
    private val _events = MutableSharedFlow<LoginEvent>(extraBufferCapacity = 1)
    val events = _events.asSharedFlow()

    fun login(
        email: String,
        password: String,
    ) {
        viewModelScope.launch {
            runCatching {
                authRepository.login(email.trim(), password)
            }.onSuccess {
                _events.emit(LoginEvent.Success)
            }.onFailure { error ->
                _events.emit(LoginEvent.Error(error.message ?: "Login failed"))
            }
        }
    }
}
