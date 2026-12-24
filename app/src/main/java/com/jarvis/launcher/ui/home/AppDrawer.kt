package com.jarvis.launcher.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jarvis.launcher.data.AppInfo
import com.jarvis.launcher.ui.theme.LocalLauncherTheme

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppDrawer(
    apps: List<AppInfo>,
    onLaunch: (AppInfo) -> Unit,
    onClose: () -> Unit,
    onLongPressApp: ((AppInfo) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val theme = LocalLauncherTheme.current
    var query by remember { mutableStateOf("") }
    val filtered = remember(query, apps) {
        if (query.isBlank()) apps.sortedBy { it.label.lowercase() }
        else apps.filter { it.label.lowercase().contains(query.lowercase()) }.sortedBy { it.label.lowercase() }
    }
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(theme.background.copy(alpha = 0.97f))
            .padding(16.dp)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search apps", fontSize = 14.sp) },
            singleLine = true,
            shape = RoundedCornerShape(50.dp),
            modifier = Modifier.fillMaxWidth()
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(top = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(filtered, key = { it.packageName }) { app ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .combinedClickable(
                            onClick = { onLaunch(app); onClose() },
                            onLongClick = { onLongPressApp?.invoke(app) }
                        )
                        .padding(vertical = 8.dp, horizontal = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(appIconShape("squircle"))
                            .background(theme.surfaceTranslucent),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            bitmap = remember(app.packageName) { app.icon.toBitmapCompat().asImageBitmap() },
                            contentDescription = app.label,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Text(app.label, color = theme.textPrimary, fontSize = 15.sp, modifier = Modifier.padding(start = 14.dp))
                }
            }
        }
    }
}
