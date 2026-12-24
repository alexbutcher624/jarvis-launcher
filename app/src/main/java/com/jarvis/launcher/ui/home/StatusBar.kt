package com.jarvis.launcher.ui.home

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jarvis.launcher.ui.theme.LocalLauncherTheme
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StatusBar(modifier: Modifier = Modifier) {
    val theme = LocalLauncherTheme.current
    val context = LocalContext.current
    val app = context.applicationContext as com.jarvis.launcher.JarvisApplication
    val h24 by app.settings.clock24h.collectAsState(initial = false)
    var time by remember { mutableStateOf(currentTime(h24)) }
    var battery by remember { mutableIntStateOf(100) }
    var charging by remember { mutableStateOf(false) }
    LaunchedEffect(h24) {
        while (true) {
            time = currentTime(h24)
            val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            val status = context.registerReceiver(null, filter)
            battery = status?.getIntExtra(BatteryManager.EXTRA_LEVEL, 100) ?: 100
            val scale = status?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
            battery = (battery * 100 / scale.coerceAtLeast(1))
            charging = status?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) == BatteryManager.BATTERY_STATUS_CHARGING
            delay(1000)
        }
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = time,
            color = theme.textPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        )
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.SignalCellularAlt, null, tint = theme.textPrimary, modifier = Modifier.height(16.dp))
            Icon(Icons.Filled.Wifi, null, tint = theme.textPrimary, modifier = Modifier.height(16.dp).padding(horizontal = 6.dp))
            Text("$battery%", color = theme.textPrimary, fontSize = 12.sp, modifier = Modifier.padding(end = 4.dp))
            Icon(
                if (charging) Icons.Filled.BatteryChargingFull else Icons.Filled.BatteryFull,
                null, tint = theme.textPrimary, modifier = Modifier.height(18.dp)
            )
        }
    }
}

private fun currentTime(h24: Boolean): String =
    SimpleDateFormat(if (h24) "HH:mm" else "h:mm", Locale.getDefault()).format(Date())
