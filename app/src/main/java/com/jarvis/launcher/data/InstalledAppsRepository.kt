package com.jarvis.launcher.data

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext

class InstalledAppsRepository(private val context: Context) {

    private val pm: PackageManager = context.packageManager
    private val _apps = MutableStateFlow<List<AppInfo>>(emptyList())
    val apps: StateFlow<List<AppInfo>> = _apps

    suspend fun refresh(hidden: Set<String> = emptySet()) = withContext(Dispatchers.IO) {
        val intent = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = pm.queryIntentActivities(intent, 0)
        val list = resolved.mapNotNull { ri ->
            val ai: ApplicationInfo = ri.activityInfo.applicationInfo
            runCatching {
                AppInfo(
                    packageName = ai.packageName,
                    label = pm.getApplicationLabel(ai).toString(),
                    icon = pm.getApplicationIcon(ai),
                    isHidden = ai.packageName in hidden,
                    isSystem = (ai.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                )
            }.getOrNull()
        }.sortedWith(compareBy { it.label.lowercase() })
        _apps.value = list
    }

    fun launchIntentFor(packageName: String): Intent? {
        val intent = pm.getLaunchIntentForPackage(packageName) ?: return null
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return intent
    }

    fun findByName(query: String): List<AppInfo> {
        val q = query.lowercase().trim()
        if (q.isEmpty()) return _apps.value
        return _apps.value.filter {
            it.label.lowercase().contains(q) || it.packageName.lowercase().contains(q)
        }
    }
}
