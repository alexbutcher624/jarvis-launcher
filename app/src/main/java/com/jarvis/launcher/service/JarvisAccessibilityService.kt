package com.jarvis.launcher.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.jarvis.launcher.data.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.json.JSONObject

class JarvisAccessibilityService : AccessibilityService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val handler = Handler(Looper.getMainLooper())

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}

    override fun onInterrupt() {}

    override fun onKeyEvent(event: KeyEvent?): Boolean {
        if (event == null || event.action != KeyEvent.ACTION_DOWN) return super.onKeyEvent(event)
        val code = event.keyCode
        if (code == KeyEvent.KEYCODE_VOLUME_UP || code == KeyEvent.KEYCODE_VOLUME_DOWN) {
            scope.launch {
                val settings = SettingsRepository(applicationContext)
                val enabled = kotlinx.coroutines.flow.first(settings.volumeHud)
                if (enabled) VolumeOverlayService.show(applicationContext, code)
            }
        }
        return super.onKeyEvent(event)
    }

    companion object {
        var instance: JarvisAccessibilityService? = null

        fun onServiceConnected(service: JarvisAccessibilityService) {
            instance = service
        }

        /** Skydive-style agentic tap: find a visible node by text and click it. */
        fun tapOnText(text: String, exact: Boolean = false): Boolean {
            val root = instance?.rootInActiveWindow ?: return false
            val nodes = root.findAccessibilityNodeInfosByText(text)
            val target = nodes.firstOrNull { n ->
                val t = n.text?.toString() ?: ""
                if (exact) t.equals(text, ignoreCase = true) else t.contains(text, ignoreCase = true)
            } ?: return false
            var node: AccessibilityNodeInfo? = target
            while (node != null && !node.isClickable) node = node.parent
            return (node ?: target).performAction(AccessibilityNodeInfo.ACTION_CLICK)
        }

        fun performGestureSwipeDown() {
            val svc = instance ?: return
            val root = svc.rootInActiveWindow ?: return
            val w = root.boundsInScreen.width().toFloat()
            val h = root.boundsInScreen.height().toFloat()
            val path = Path().apply {
                moveTo(w / 2, h * 0.05f)
                lineTo(w / 2, h * 0.6f)
            }
            svc.dispatchGesture(
                GestureDescription.Builder()
                    .addStroke(GestureDescription.StrokeDescription(path, 0, 250))
                    .build(),
                null, null
            )
        }

        fun executeActionJson(json: String): Boolean {
            return runCatching {
                val obj = JSONObject(json)
                when (obj.optString("action")) {
                    "tap_text" -> tapOnText(obj.optString("arg"))
                    "swipe_down" -> { performGestureSwipeDown(); true }
                    else -> false
                }
            }.getOrDefault(false)
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        onServiceConnected(this)
    }
}
