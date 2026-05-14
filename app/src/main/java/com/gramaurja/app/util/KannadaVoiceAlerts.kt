package com.gramaurja.app.util

import android.content.Context
import android.speech.tts.TextToSpeech
import com.gramaurja.app.data.local.AppPreferences
import com.gramaurja.app.data.model.PowerState
import java.util.Locale

/**
 * Optional Kannada announcements when crowdsourced status flips between ON and OFF.
 */
class KannadaVoiceAlerts(
    context: Context,
    private val prefs: AppPreferences,
) : TextToSpeech.OnInitListener {
    private val appContext = context.applicationContext
    private var engine: TextToSpeech? = null
    private var ready = false

    fun warmUp() {
        if (engine == null) {
            engine = TextToSpeech(appContext, this)
        }
    }

    override fun onInit(status: Int) {
        ready = status == TextToSpeech.SUCCESS
    }

    fun announcePower(state: PowerState) {
        if (!prefs.voiceAlertsEnabled) return
        warmUp()
        if (!ready) return

        val phrase =
            when (state) {
                PowerState.ON -> "ವಿದ್ಯುತ್ ಆನ್ ಆಗಿದೆ"
                PowerState.OFF -> "ವಿದ್ಯುತ್ ಆಫ್ ಆಗಿದೆ"
                PowerState.UNKNOWN -> return
            }

        val locale = Locale("kn", "IN")
        val langResult = engine?.setLanguage(locale)
        if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
            engine?.language = Locale.US
            engine?.speak(
                when (state) {
                    PowerState.ON -> "Power is now ON"
                    PowerState.OFF -> "Power is now OFF"
                    PowerState.UNKNOWN -> return
                },
                TextToSpeech.QUEUE_FLUSH,
                null,
                "gramaurja-power",
            )
        } else {
            engine?.speak(phrase, TextToSpeech.QUEUE_FLUSH, null, "gramaurja-power")
        }
    }

    fun shutdown() {
        engine?.stop()
        engine?.shutdown()
        engine = null
        ready = false
    }
}
