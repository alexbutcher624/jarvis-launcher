package com.jarvis.launcher

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.speech.tts.TextToSpeech
import com.jarvis.launcher.data.SettingsRepository
import java.util.Locale

class JarvisApplication : Application(), TextToSpeech.OnInitListener {

    lateinit var settings: SettingsRepository
        private set

    lateinit var appsRepository: com.jarvis.launcher.data.InstalledAppsRepository
        private set

    var tts: TextToSpeech? = null
        private set

    override fun onCreate() {
        super.onCreate()
        settings = SettingsRepository(this)
        appsRepository = com.jarvis.launcher.data.InstalledAppsRepository(this)
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel("jarvis", "JARVIS", NotificationManager.IMPORTANCE_HIGH)
        )
        TextToSpeech(this, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val engine = tts
            engine?.let {
                it.language = Locale.UK
                it.setSpeechRate(1.0f)
            }
        }
    }
}
