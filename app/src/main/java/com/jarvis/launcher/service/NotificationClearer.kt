package com.jarvis.launcher.service

import android.content.Context

object NotificationClearer {
    private var listener: JarvisNotificationListener? = null

    fun bind(service: JarvisNotificationListener) {
        listener = service
    }

    fun clearAll(context: Context) {
        runCatching { listener?.clearAll() }
    }
}
