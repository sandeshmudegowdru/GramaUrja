package com.gramaurja.app.ui.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gramaurja.app.data.remote.FirebaseAuthRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

enum class SplashDestination {
    Login,
    Main,
}

class SplashViewModel(
    private val authRepository: FirebaseAuthRepository,
) : ViewModel() {
    private val events = Channel<SplashDestination>(Channel.BUFFERED)
    val destinations = events.receiveAsFlow()

    fun startRouting() {
        viewModelScope.launch {
            delay(450)
            val dest =
                if (authRepository.currentUid() != null) {
                    SplashDestination.Main
                } else {
                    SplashDestination.Login
                }
            events.send(dest)
        }
    }
}
