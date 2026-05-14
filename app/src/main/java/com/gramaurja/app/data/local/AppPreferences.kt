package com.gramaurja.app.data.local

import android.content.Context

/**
 * Lightweight preferences for optional Kannada voice cues (local-only).
 */
class AppPreferences(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var voiceAlertsEnabled: Boolean
        get() = prefs.getBoolean(KEY_VOICE, false)
        set(value) = prefs.edit().putBoolean(KEY_VOICE, value).apply()

    companion object {
        private const val PREFS_NAME = "gramaurja_prefs"
        private const val KEY_VOICE = "voice_alerts"
    }
}
