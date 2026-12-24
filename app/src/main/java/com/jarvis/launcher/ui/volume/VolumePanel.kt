package com.jarvis.launcher.ui.volume

import android.media.AudioManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.RingVolume
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun VolumePanel() {
    val context = LocalContext.current
    val am = context.getSystemService(AudioManager::class.java)

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(28.dp))
            .background(Color(0xE61C1C1E))
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        VolumeRow(Icons.Filled.VolumeUp, "Media", am, AudioManager.STREAM_MUSIC, Color(0xFF35D6FF))
        VolumeRow(Icons.Filled.RingVolume, "Ringtone", am, AudioManager.STREAM_RING, Color(0xFF5E5CE6))
        VolumeRow(Icons.Filled.Notifications, "Notifications", am, AudioManager.STREAM_NOTIFICATION, Color(0xFFFF9F0A))
        VolumeRow(Icons.Filled.Call, "Calls", am, AudioManager.STREAM_VOICE_CALL, Color(0xFF30D158))
        VolumeRow(Icons.Filled.Alarm, "Alarm", am, AudioManager.STREAM_ALARM, Color(0xFFFF453A))
    }
}

@Composable
private fun VolumeRow(
    icon: ImageVector,
    label: String,
    am: AudioManager,
    stream: Int,
    accent: Color
) {
    val max = am.getStreamMaxVolume(stream).coerceAtLeast(1)
    var value by remember(stream) { mutableFloatStateOf(am.getStreamVolume(stream).toFloat() / max) }
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Icon(icon, label, tint = accent, modifier = Modifier.size(22.dp))
        Slider(
            value = value,
            onValueChange = { v ->
                value = v
                am.setStreamVolume(stream, (v * max).toInt(), 0)
            },
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp)
                .height(24.dp),
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = accent,
                inactiveTrackColor = Color.White.copy(alpha = 0.25f)
            )
        )
    }
}
