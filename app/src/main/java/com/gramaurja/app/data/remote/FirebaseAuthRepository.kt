package com.gramaurja.app.data.remote

import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.callbackFlow

/**
 * Mock implementation to allow the app to run without a valid Firebase API Key.
 * In a real app, this would use com.google.firebase.auth.FirebaseAuth.
 */
class FirebaseAuthRepository {
    private val _currentUid = MutableStateFlow<String?>(null)

    /** Emits `null` after logout and non-null UID once session is "restored". */
    fun observeAuthUid(): Flow<String?> = _currentUid

    suspend fun login(email: String, password: String) {
        // Dummy logic: any non-empty password works for demo
        if (password.isNotBlank()) {
            _currentUid.value = "demo_user_123"
        } else {
            throw Exception("Invalid credentials")
        }
    }

    suspend fun register(email: String, password: String) {
        _currentUid.value = "demo_user_123"
    }

    fun logout() {
        _currentUid.value = null
    }

    fun currentUid(): String? = _currentUid.value
}
