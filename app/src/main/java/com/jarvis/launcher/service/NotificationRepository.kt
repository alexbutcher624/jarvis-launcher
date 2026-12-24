package com.jarvis.launcher.service

import android.service.notification.StatusBarNotification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object NotificationRepository {
    private val _notifications = MutableStateFlow<List<StatusBarNotification>>(emptyList())
    val notifications: StateFlow<List<StatusBarNotification>> = _notifications

    private val _badges = MutableStateFlow<Map<String, Int>>(emptyMap())
    val badges: StateFlow<Map<String, Int>> = _badges

    fun update(list: List<StatusBarNotification>) {
        _notifications.value = list.sortedByDescending { it.postTime }
        _badges.value = list.groupingBy { it.packageName }.eachCount()
    }

    fun clear() {
        _notifications.value = emptyList()
    }
}
