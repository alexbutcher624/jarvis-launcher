package com.jarvis.launcher.ui.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jarvis.launcher.JarvisApplication
import com.jarvis.launcher.data.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    val settings: SettingsRepository = (application as JarvisApplication).settings

    val theme = settings.theme.stateIn(viewModelScope, SharingStarted.Eagerly, "ios_dark")
    val wallpaper = settings.wallpaper.stateIn(viewModelScope, SharingStarted.Eagerly, "ios_dark")
    val iconShape = settings.iconShape.stateIn(viewModelScope, SharingStarted.Eagerly, "squircle")
    val iconScale = settings.iconScale.stateIn(viewModelScope, SharingStarted.Eagerly, 1.0f)
    val showLabels = settings.showLabels.stateIn(viewModelScope, SharingStarted.Eagerly, true)
    val gridColumns = settings.gridColumns.stateIn(viewModelScope, SharingStarted.Eagerly, 4)
    val dockBlur = settings.dockBlur.stateIn(viewModelScope, SharingStarted.Eagerly, true)
    val hideDock = settings.hideDock.stateIn(viewModelScope, SharingStarted.Eagerly, false)
    val clock24h = settings.clock24h.stateIn(viewModelScope, SharingStarted.Eagerly, false)
    val hiddenApps = settings.hiddenApps.stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())
    val lockedApps = settings.lockedApps.stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())
    val dockApps = settings.dockApps.stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())
    val iconTint = settings.iconTint.stateIn(viewModelScope, SharingStarted.Eagerly, false)
    val accent = settings.accent.stateIn(viewModelScope, SharingStarted.Eagerly, null)
    val autoTheme = settings.autoTheme.stateIn(viewModelScope, SharingStarted.Eagerly, false)
    val hiddenEnabled = settings.hiddenEnabled.stateIn(viewModelScope, SharingStarted.Eagerly, false)
    val lockscreen = settings.lockscreenEnabled.stateIn(viewModelScope, SharingStarted.Eagerly, false)
    val volumeHud = settings.volumeHud.stateIn(viewModelScope, SharingStarted.Eagerly, true)
    val agentActions = settings.agentActions.stateIn(viewModelScope, SharingStarted.Eagerly, true)
    val jarvisLang = settings.jarvisLang.stateIn(viewModelScope, SharingStarted.Eagerly, "en")
    val voiceRate = settings.jarvisVoiceRate.stateIn(viewModelScope, SharingStarted.Eagerly, 1.0f)
    val voicePitch = settings.jarvisVoicePitch.stateIn(viewModelScope, SharingStarted.Eagerly, 0.9f)
    val primary = settings.primaryProvider.stateIn(viewModelScope, SharingStarted.Eagerly, "openai")
    val secondary = settings.secondaryProvider.stateIn(viewModelScope, SharingStarted.Eagerly, "none")
    val apiKeys = settings.apiKeys.stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())
    val routines = settings.routines.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun <T> update(block: suspend SettingsRepository.() -> Unit) {
        viewModelScope.launch { block(settings) }
    }
}
