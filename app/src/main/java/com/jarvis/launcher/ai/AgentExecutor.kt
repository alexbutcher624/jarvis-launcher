package com.jarvis.launcher.ai

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.AlarmClock
import android.provider.Settings
import android.widget.Toast
import com.jarvis.launcher.data.InstalledAppsRepository
import org.json.JSONObject

object AgentExecutor {

    fun execute(context: Context, rawReply: String): String {
        val action = extractAction(rawReply) ?: return stripAction(rawReply)
        val arg = action.optString("arg", "")
        val spoken = action.optString("reply", "Done.")
        when (action.optString("action")) {
            "open_app" -> {
                val repo = (context.applicationContext as? com.jarvis.launcher.JarvisApplication)?.appsRepository
                    ?: InstalledAppsRepository(context)
                val match = repo.findByName(arg).firstOrNull()
                    ?: repo.apps.value.firstOrNull { it.packageName.contains(arg.lowercase().replace(" ", ""), true) }
                val target = match?.packageName ?: arg
                val intent = repo.launchIntentFor(target)
                if (intent != null) context.startActivity(intent)
                else toast(context, "Couldn't find $arg")
            }
            "call" -> {
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$arg")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }
            }
            "sms" -> {
                runCatching {
                    val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$arg")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(intent)
                }
            }
            "alarm" -> {
                runCatching {
                    val parts = arg.split(":").mapNotNull { it.toIntOrNull() }
                    if (parts.size >= 2) {
                        val intent = Intent(AlarmClock.ACTION_SET_ALARM)
                            .putExtra(AlarmClock.EXTRA_HOUR, parts[0])
                            .putExtra(AlarmClock.EXTRA_MINUTES, parts[1])
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(intent)
                    }
                }
            }
            "open_url" -> runCatching {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(arg)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
            "open_settings" -> runCatching {
                context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
            "wifi_on" -> setWifi(context, true)
            "wifi_off" -> setWifi(context, false)
            "bluetooth_on" -> setBluetooth(true)
            "bluetooth_off" -> setBluetooth(false)
            "dnd_on" -> runCatching {
                val nm = context.getSystemService(android.app.NotificationManager::class.java)
                nm.setInterruptionFilter(android.app.NotificationManager.INTERRUPTION_FILTER_NONE)
            }
            "dnd_off" -> runCatching {
                val nm = context.getSystemService(android.app.NotificationManager::class.java)
                nm.setInterruptionFilter(android.app.NotificationManager.INTERRUPTION_FILTER_ALL)
            }
            "tap_text" -> {
                com.jarvis.launcher.service.JarvisAccessibilityService.executeActionJson("{\"action\":\"tap_text\",\"arg\":\"$arg\"}")
            }
            "swipe_down" -> {
                com.jarvis.launcher.service.JarvisAccessibilityService.executeActionJson("{\"action\":\"swipe_down\"}")
            }
            "go_home" -> {
                runCatching {
                    context.startActivity(
                        Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                }
            }
            "volume" -> runCatching {
                val am = context.getSystemService(Context.AUDIO_SERVICE) as android.media.AudioManager
                val level = arg.toIntOrNull() ?: 50
                val max = am.getStreamMaxVolume(android.media.AudioManager.STREAM_MUSIC)
                am.setStreamVolume(android.media.AudioManager.STREAM_MUSIC, (max * level / 100), 0)
            }
        }
        return spoken
    }

    private fun extractAction(reply: String): JSONObject? {
        val regex = Regex("\\{[^{}]*\"action\"[^{}]*\\}")
        return regex.findAll(reply).lastOrNull()?.let { runCatching { JSONObject(it.value) }.getOrNull() }
    }

    private fun stripAction(reply: String): String =
        Regex("\\{[^{}]*\"action\"[^{}]*\\}").replace(reply, "").trim()

    private fun toast(context: Context, msg: String) =
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()

    @Suppress("DEPRECATION")
    private fun setWifi(context: Context, on: Boolean) {
        runCatching {
            val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as android.net.wifi.WifiManager
            wm.isWifiEnabled = on
        }
    }

    @Suppress("DEPRECATION")
    private fun setBluetooth(on: Boolean) {
        runCatching {
            val adapter = android.bluetooth.BluetoothAdapter.getDefaultAdapter() ?: return
            if (on) adapter.enable() else adapter.disable()
        }
    }
}
