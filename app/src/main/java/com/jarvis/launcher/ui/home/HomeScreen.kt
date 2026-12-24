package com.jarvis.launcher.ui.home

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.jarvis.launcher.ai.JarvisViewModel
import com.jarvis.launcher.data.AppInfo
import com.jarvis.launcher.data.wallpaperById
import com.jarvis.launcher.ui.jarvis.JarvisSheet
import kotlinx.coroutines.launch
import java.security.MessageDigest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel,
    wallpaperId: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val apps by viewModel.apps.collectAsState()
    val iconShape by viewModel.iconShape.collectAsState()
    val iconScale by viewModel.iconScale.collectAsState()
    val showLabels by viewModel.showLabels.collectAsState()
    val columns by viewModel.gridColumns.collectAsState()
    val dockBlur by viewModel.dockBlur.collectAsState()
    val hidden by viewModel.hiddenApps.collectAsState()

    var shadeOpen by remember { mutableStateOf(false) }
    var jarvisOpen by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var showHiddenUnlock by remember { mutableStateOf(false) }
    var hiddenUnlocked by remember { mutableStateOf(false) }
    var appToHide by remember { mutableStateOf<AppInfo?>(null) }

    val jarvisViewModel: JarvisViewModel = viewModel()

    val visibleApps = apps.filter { !it.isHidden || (it.packageName in hidden && hiddenUnlocked) }
    val filtered = if (query.isBlank()) visibleApps else visibleApps.filter {
        it.label.lowercase().contains(query.lowercase())
    }

    val dockApps = remember(apps) {
        val preferred = listOf(
            "com.android.dialer", "com.google.android.dialer", "com.android.messaging",
            "com.google.android.apps.messaging", "com.android.chrome", "org.mozilla.firefox",
            "com.google.android.apps.camera", "com.spotify.music", "com.google.android.youtube"
        )
        val picked = preferred.mapNotNull { p -> apps.firstOrNull { it.packageName == p } }
        (picked + apps.filter { it !in picked }).distinctBy { it.packageName }.take(4)
    }

    Box(modifier = modifier.fillMaxSize().background(wallpaperById(wallpaperId).brush)) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        detectVerticalDragGestures { _, drag ->
                            if (drag > 60 && !shadeOpen) shadeOpen = true
                            else if (drag < -80 && shadeOpen) shadeOpen = false
                        }
                    }
            ) {
                StatusBar()
            }

            // Search pill + hidden-apps lock
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search", fontSize = 14.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(50.dp),
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { showHiddenUnlock = true }) {
                    Icon(Icons.Filled.Lock, "Hidden apps", tint = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.85f))
                }
            }

            AppGrid(
                apps = filtered,
                columns = columns,
                rows = 5,
                iconShape = iconShape,
                iconScale = iconScale,
                showLabels = showLabels,
                modifier = Modifier.weight(1f),
                onLongPressApp = { app -> appToHide = app },
                onLaunch = { app ->
                    val intent = viewModel.appsRepo.launchIntentFor(app.packageName)
                    if (intent != null) context.startActivity(intent)
                    else Toast.makeText(context, "Cannot open ${app.label}", Toast.LENGTH_SHORT).show()
                }
            )

            Dock(
                dockApps = dockApps,
                onLaunch = { app ->
                    viewModel.appsRepo.launchIntentFor(app.packageName)?.let { context.startActivity(it) }
                },
                onJarvisTap = { jarvisOpen = true },
                dockBlur = dockBlur,
                iconScale = iconScale
            )
        }

        if (shadeOpen) {
            NotificationShade(onClose = { shadeOpen = false })
        }

        if (jarvisOpen) {
            ModalBottomSheet(onDismissRequest = { jarvisOpen = false }) {
                JarvisSheet(viewModel = jarvisViewModel, onDismiss = { jarvisOpen = false })
            }
        }

        if (showHiddenUnlock) {
            HiddenUnlockDialog(
                onUnlock = { pin ->
                    scope.launch {
                        val hash = sha256(pin)
                        val stored = viewModel.settings.getHiddenPinHash()
                        if (stored.isEmpty() || stored == hash) {
                            hiddenUnlocked = true
                            showHiddenUnlock = false
                            Toast.makeText(context, "Hidden apps unlocked", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Wrong PIN", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                onDismiss = { showHiddenUnlock = false }
            )
        }

        appToHide?.let { app ->
            AlertDialog(
                onDismissRequest = { appToHide = null },
                title = { Text("Hide ${app.label}?") },
                text = { Text("It will move to the hidden apps section.") },
                confirmButton = {
                    TextButton(onClick = {
                        scope.launch {
                            viewModel.settings.setHiddenApps(hidden + app.packageName)
                            viewModel.refreshApps()
                        }
                        appToHide = null
                    }) { Text("Hide") }
                },
                dismissButton = {
                    TextButton(onClick = { appToHide = null }) { Text("Cancel") }
                }
            )
        }
    }
}

private fun sha256(input: String): String =
    MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        .joinToString("") { "%02x".format(it) }

@Composable
private fun HiddenUnlockDialog(onUnlock: (String) -> Unit, onDismiss: () -> Unit) {
    var pin by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Unlock hidden apps") },
        text = {
            OutlinedTextField(
                value = pin,
                onValueChange = { pin = it.filter { c -> c.isDigit() }.take(8) },
                label = { Text("PIN") },
                singleLine = true
            )
        },
        confirmButton = {
            TextButton(onClick = { if (pin.isNotEmpty()) onUnlock(pin) }) { Text("Unlock") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
