package com.jarvis.launcher.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.jarvis.launcher.JarvisApplication
import com.jarvis.launcher.data.InstalledAppsRepository
import com.jarvis.launcher.data.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    val settings: SettingsRepository = (application as JarvisApplication).settings
    val appsRepo = (application as JarvisApplication).appsRepository

    private val _splashDone = kotlinx.coroutines.flow.MutableStateFlow(false)
    val splashDone: StateFlow<Boolean> = _splashDone

    fun completeSplash() { _splashDone.value = true }

    val themeId = settings.theme.stateIn(viewModelScope, SharingStarted.Eagerly, "ios_dark")
    val wallpaperId = settings.wallpaper.stateIn(viewModelScope, SharingStarted.Eagerly, "ios_dark")
    val iconShape = settings.iconShape.stateIn(viewModelScope, SharingStarted.Eagerly, "squircle")
    val iconScale = settings.iconScale.stateIn(viewModelScope, SharingStarted.Eagerly, 1.0f)
    val showLabels = settings.showLabels.stateIn(viewModelScope, SharingStarted.Eagerly, true)
    val gridColumns = settings.gridColumns.stateIn(viewModelScope, SharingStarted.Eagerly, 4)
    val dockBlur = settings.dockBlur.stateIn(viewModelScope, SharingStarted.Eagerly, true)
    val hiddenApps = settings.hiddenApps.stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())
    val lockedApps = settings.lockedApps.stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())
    val dockAppsSetting = settings.dockApps.stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())
    val iconTint = settings.iconTint.stateIn(viewModelScope, SharingStarted.Eagerly, false)
    val accent = settings.accent.stateIn(viewModelScope, SharingStarted.Eagerly, null)
    val recentPackages = settings.recentPackages.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val autoTheme = settings.autoTheme.stateIn(viewModelScope, SharingStarted.Eagerly, false)
    val hideDock = settings.hideDock.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val effectiveThemeId: StateFlow<String> = kotlinx.coroutines.flow.combine(themeId, autoTheme) { id, auto ->
        if (!auto) id
        else {
            val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
            if (hour in 7..18) "ios_light" else "ios_dark"
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, "ios_dark")
    val apps: StateFlow<List<com.jarvis.launcher.data.AppInfo>> =
        appsRepo.apps.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    init {
        viewModelScope.launch {
            appsRepo.refresh(settings.hiddenApps.stateIn(viewModelScope).value)
        }
        viewModelScope.launch {
            settings.hiddenApps.collect { hidden -> appsRepo.refresh(hidden) }
        }
    }

    fun refreshApps() {
        viewModelScope.launch {
            appsRepo.refresh(settings.hiddenApps.stateIn(viewModelScope).value)
        }
    }

    companion object {
        fun factory(application: Application): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    HomeViewModel(application) as T
            }
    }
}
