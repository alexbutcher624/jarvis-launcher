package com.jarvis.launcher.service

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class JarvisNotificationListener : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        NotificationClearer.bind(this)
        refresh()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        refresh()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        refresh()
    }

    fun clearAll() {
        runCatching { cancelAllNotifications() }
        NotificationRepository.clear()
    }

    private fun refresh() {
        runCatching {
            NotificationRepository.update(activeNotifications?.toList() ?: emptyList())
        }
    }
}
