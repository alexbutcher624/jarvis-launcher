package com.jarvis.launcher.data

import android.graphics.drawable.Drawable

data class AppInfo(
    val packageName: String,
    val label: String,
    val icon: Drawable,
    val isHidden: Boolean = false,
    val isSystem: Boolean = false
)
