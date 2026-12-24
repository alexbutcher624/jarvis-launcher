package com.jarvis.launcher.ui.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jarvis.launcher.ui.theme.LocalLauncherTheme
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ClockWidget(modifier: Modifier = Modifier) {
    val theme = LocalLauncherTheme.current
    val context = LocalContext.current
    val app = context.applicationContext as com.jarvis.launcher.JarvisApplication
    val h24 by app.settings.clock24h.collectAsState(initial = false)
    var time by remember { mutableStateOf(currentTime(h24)) }
    var date by remember { mutableStateOf(currentDate()) }
    LaunchedEffect(h24) {
        while (true) {
            time = currentTime(h24)
            date = currentDate()
            delay(1000)
        }
    }
    Column(modifier = modifier.padding(start = 24.dp, top = 6.dp, bottom = 2.dp)) {
        Text(date, color = theme.textPrimary.copy(alpha = 0.9f), fontSize = 15.sp)
        Text(time, color = theme.textPrimary, fontSize = 44.sp, fontWeight = FontWeight.Light)
    }
}

private fun currentTime(h24: Boolean): String =
    SimpleDateFormat(if (h24) "HH:mm" else "h:mm", Locale.getDefault()).format(Date())
private fun currentDate(): String = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date())
