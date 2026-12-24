package com.jarvis.launcher.ui.home

import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jarvis.launcher.ui.theme.LocalLauncherTheme
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun BatteryRingWidget(modifier: Modifier = Modifier) {
    val theme = LocalLauncherTheme.current
    val context = LocalContext.current
    var battery by remember { mutableIntStateOf(100) }
    LaunchedEffect(Unit) {
        while (true) {
            val status = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val level = status?.getIntExtra(BatteryManager.EXTRA_LEVEL, 100) ?: 100
            val scale = status?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
            battery = level * 100 / scale.coerceAtLeast(1)
            delay(5000)
        }
    }
    val color = when {
        battery > 50 -> Color(0xFF30D158)
        battery > 20 -> Color(0xFFFF9F0A)
        else -> Color(0xFFFF453A)
    }
    Box(modifier = modifier.size(64.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(64.dp)) {
            val sweep = battery / 100f * 360f
            drawArc(Color.White.copy(alpha = 0.2f), startAngle = -90f, sweepAngle = 360f, useCenter = false, style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round))
            drawArc(color, startAngle = -90f, sweepAngle = sweep, useCenter = false, style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round))
            // tick marks
            for (i in 0 until 12) {
                val angle = Math.toRadians((i * 30 - 90).toDouble())
                val inner = size.width / 2 - 10.dp.toPx()
                val outer = size.width / 2 - 4.dp.toPx()
                drawLine(
                    Color.White.copy(alpha = 0.35f),
                    Offset((size.width / 2 + cos(angle) * inner).toFloat(), (size.height / 2 + sin(angle) * inner).toFloat()),
                    Offset((size.width / 2 + cos(angle) * outer).toFloat(), (size.height / 2 + sin(angle) * outer).toFloat()),
                    strokeWidth = 1.5.dp.toPx()
                )
            }
        }
        Text("$battery", color = theme.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    }
}
