package com.gramaurja.app.ui

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.gramaurja.app.GramaUrjaApplication
import com.gramaurja.app.ui.admin.AdminViewModel
import com.gramaurja.app.ui.auth.LoginViewModel
import com.gramaurja.app.ui.auth.RegisterViewModel
import com.gramaurja.app.ui.dashboard.AnalyticsViewModel
import com.gramaurja.app.ui.dashboard.DashboardViewModel
import com.gramaurja.app.ui.history.HistoryViewModel
import com.gramaurja.app.ui.profile.ProfileViewModel
import com.gramaurja.app.ui.pumptimer.PumpTimerViewModel
import com.gramaurja.app.ui.splash.SplashViewModel

/**
 * Central [ViewModelProvider.Factory] — keeps Graph wiring explicit for academic clarity.
 */
class GramaViewModelFactory(
    private val application: Application,
) : ViewModelProvider.Factory {
    private val app: GramaUrjaApplication get() = application as GramaUrjaApplication

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        when {
            modelClass.isAssignableFrom(SplashViewModel::class.java) -> {
                return SplashViewModel(app.authRepository) as T
            }
            modelClass.isAssignableFrom(LoginViewModel::class.java) -> {
                return LoginViewModel(app.authRepository) as T
            }
            modelClass.isAssignableFrom(RegisterViewModel::class.java) -> {
                return RegisterViewModel(app.authRepository, app.userRemote) as T
            }
            modelClass.isAssignableFrom(PumpTimerViewModel::class.java) -> {
                return PumpTimerViewModel() as T
            }
            modelClass.isAssignableFrom(AnalyticsViewModel::class.java) -> {
                return AnalyticsViewModel(app.powerRepository) as T
            }
        }

        val uid =
            app.authRepository.currentUid()
                ?: throw IllegalStateException("Authenticated flows require a Firebase user session")

        return when {
            modelClass.isAssignableFrom(DashboardViewModel::class.java) ->
                DashboardViewModel(
                    application,
                    uid,
                    app.powerRepository,
                    app.userRemote,
                    app.voiceAlerts,
                ) as T
            modelClass.isAssignableFrom(HistoryViewModel::class.java) ->
                HistoryViewModel(
                    application,
                    uid,
                    app.powerRepository,
                    app.userRemote,
                ) as T
            modelClass.isAssignableFrom(ProfileViewModel::class.java) ->
                ProfileViewModel(
                    application,
                    uid,
                    app.authRepository,
                    app.userRemote,
                    app.preferences,
                ) as T
            modelClass.isAssignableFrom(AdminViewModel::class.java) ->
                AdminViewModel(
                    application,
                    uid,
                    app.adminRemote,
                    app.powerRepository,
                    app.userRemote,
                ) as T
            else -> throw IllegalArgumentException("Unknown VM ${modelClass.simpleName}")
        }
    }
}
