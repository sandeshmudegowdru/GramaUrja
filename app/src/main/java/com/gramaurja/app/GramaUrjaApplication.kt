package com.gramaurja.app

import android.app.Application
import androidx.lifecycle.ViewModelProvider
import com.gramaurja.app.data.local.AppDatabase
import com.gramaurja.app.data.local.AppPreferences
import com.gramaurja.app.data.remote.FirebaseAdminRemote
import com.gramaurja.app.data.remote.FirebaseAuthRepository
import com.gramaurja.app.data.remote.FirebasePowerRemote
import com.gramaurja.app.data.remote.FirebaseUserRemote
import com.gramaurja.app.data.repository.PowerRepository
import com.gramaurja.app.ui.GramaViewModelFactory
import com.gramaurja.app.util.KannadaVoiceAlerts

/**
 * Application shell exposing shared dependencies for this VTU-scale codebase (manual DI).
 */
class GramaUrjaApplication : Application() {
    lateinit var database: AppDatabase
        private set

    lateinit var preferences: AppPreferences
        private set

    lateinit var voiceAlerts: KannadaVoiceAlerts
        private set

    lateinit var authRepository: FirebaseAuthRepository
        private set
    lateinit var userRemote: FirebaseUserRemote
        private set
    lateinit var powerRemote: FirebasePowerRemote
        private set
    lateinit var adminRemote: FirebaseAdminRemote
        private set

    lateinit var powerRepository: PowerRepository
        private set

    val viewModelFactory: ViewModelProvider.Factory by lazy {
        GramaViewModelFactory(this)
    }

    override fun onCreate() {
        super.onCreate()
        // Initialize Firebase-dependent components after onCreate to ensure Firebase is ready
        database = AppDatabase.create(this)
        preferences = AppPreferences(this)
        voiceAlerts = KannadaVoiceAlerts(this, preferences)
        voiceAlerts.warmUp()

        authRepository = FirebaseAuthRepository()
        userRemote = FirebaseUserRemote()
        powerRemote = FirebasePowerRemote()
        adminRemote = FirebaseAdminRemote()

        powerRepository = PowerRepository(database.powerDao(), powerRemote)
    }
}
