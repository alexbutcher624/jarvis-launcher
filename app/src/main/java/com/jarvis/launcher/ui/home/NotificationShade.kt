package com.jarvis.launcher.ui.home

import android.app.PendingIntent
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.ClearAll
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoNotDisturbOn
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jarvis.launcher.service.JarvisNotificationListener
import com.jarvis.launcher.service.NotificationRepository
import com.jarvis.launcher.ui.theme.LocalLauncherTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NotificationShade(
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalLauncherTheme.current
    val context = LocalContext.current
    val notifications by NotificationRepository.notifications.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(theme.background.copy(alpha = 0.96f))
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date()),
                color = theme.textPrimary, fontSize = 26.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = {
                context.startActivity(Intent(context, com.jarvis.launcher.ui.settings.SettingsActivity::class.java))
            }) {
                Icon(androidx.compose.material.icons.Icons.Filled.Settings, "Settings", tint = theme.textPrimary)
            }
            IconButton(onClick = onClose) {
                Icon(Icons.Filled.ClearAll, "Close", tint = theme.textPrimary)
            }
        }
        Text(
            text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()),
            color = theme.textSecondary, fontSize = 15.sp
        )

        // Quick toggles (control-centre style)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            ToggleChip(Icons.Filled.Wifi, "Wi-Fi", theme)
            ToggleChip(Icons.Filled.Bluetooth, "Bluetooth", theme)
            ToggleChip(Icons.Filled.FlashlightOn, "Torch", theme)
            ToggleChip(Icons.Filled.DoNotDisturbOn, "Focus", theme)
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Notifications", color = theme.textSecondary, fontSize = 14.sp, modifier = Modifier.weight(1f).padding(vertical = 6.dp))
            TextButton(onClick = { com.jarvis.launcher.service.NotificationClearer.clearAll(context) }) {
                Text("Clear all", fontSize = 13.sp)
            }
        }
        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (notifications.isEmpty()) {
                item {
                    Text("No notifications", color = theme.textSecondary, fontSize = 14.sp, modifier = Modifier.padding(top = 24.dp))
                }
            }
            items(notifications, key = { it.key }) { sbn ->
                val n = sbn.notification
                val title = n.extras.getString("android.title") ?: sbn.packageName
                val text = n.extras.getCharSequence("android.text")?.toString() ?: ""
                val appIcon = remember(sbn.packageName) {
                    runCatching {
                        context.packageManager.getApplicationIcon(sbn.packageName).toBitmapCompat().asImageBitmap()
                    }.getOrNull()
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(theme.surfaceTranslucent)
                        .clickable {
                            runCatching {
                                val pi: PendingIntent? = n.contentIntent
                                pi?.send()
                            }
                            onClose()
                        }
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        if (appIcon != null) {
                            androidx.compose.foundation.Image(
                                bitmap = appIcon,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp).padding(end = 8.dp)
                            )
                        }
                        Text(
                            title, color = theme.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { com.jarvis.launcher.service.NotificationClearer.dismiss(context, sbn.key) },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Filled.Close, "Dismiss", tint = theme.textSecondary, modifier = Modifier.size(16.dp))
                        }
                    }
                    if (text.isNotEmpty()) {
                        Text(text, color = theme.textSecondary, fontSize = 13.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
                    }
                    Text(
                        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(sbn.postTime)),
                        color = theme.textSecondary.copy(alpha = 0.6f), fontSize = 11.sp
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun ToggleChip(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, theme: com.jarvis.launcher.data.LauncherTheme) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(theme.primary.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, label, tint = theme.primary, modifier = Modifier.size(26.dp))
        }
        Text(label, color = theme.textSecondary, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
    }
}
