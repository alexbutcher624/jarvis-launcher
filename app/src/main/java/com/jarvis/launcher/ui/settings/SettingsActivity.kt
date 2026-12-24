package com.jarvis.launcher.ui.settings

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jarvis.launcher.BuildConfig
import com.jarvis.launcher.ai.Providers
import com.jarvis.launcher.data.LauncherThemes
import com.jarvis.launcher.data.Wallpapers
import com.jarvis.launcher.ui.lockscreen.LockScreenActivity
import kotlinx.coroutines.launch
import java.security.MessageDigest

class SettingsActivity : ComponentActivity() {
    private val viewModel: SettingsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                SettingsScreen(viewModel = viewModel, onBack = { finish() })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: SettingsViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val scroll = rememberScrollState()

    val theme by viewModel.theme.collectAsState()
    val wallpaper by viewModel.wallpaper.collectAsState()
    val iconShape by viewModel.iconShape.collectAsState()
    val iconScale by viewModel.iconScale.collectAsState()
    val showLabels by viewModel.showLabels.collectAsState()
    val gridColumns by viewModel.gridColumns.collectAsState()
    val dockBlur by viewModel.dockBlur.collectAsState()
    val hideDock by viewModel.hideDock.collectAsState()
    val clock24h by viewModel.clock24h.collectAsState()
    val hiddenApps by viewModel.hiddenApps.collectAsState()
    val lockedApps by viewModel.lockedApps.collectAsState()
    val dockApps by viewModel.dockApps.collectAsState()
    val iconTint by viewModel.iconTint.collectAsState()
    val accent by viewModel.accent.collectAsState()
    val autoTheme by viewModel.autoTheme.collectAsState()
    val hiddenEnabled by viewModel.hiddenEnabled.collectAsState()
    val lockscreen by viewModel.lockscreen.collectAsState()
    val volumeHud by viewModel.volumeHud.collectAsState()
    val agentActions by viewModel.agentActions.collectAsState()
    val jarvisLang by viewModel.jarvisLang.collectAsState()
    val voiceRate by viewModel.voiceRate.collectAsState()
    val voicePitch by viewModel.voicePitch.collectAsState()
    val primary by viewModel.primary.collectAsState()
    val secondary by viewModel.secondary.collectAsState()
    val apiKeys by viewModel.apiKeys.collectAsState()
    val routines by viewModel.routines.collectAsState()

    var showPinDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Launcher Settings") },
            navigationIcon = {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            }
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scroll)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            Section("Appearance") {
                SwitchRow("Auto day/night theme", autoTheme) { viewModel.update { setAutoTheme(it) } }
                Text("Theme", fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LauncherThemes.forEach { t ->
                        val selected = t.id == theme
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(t.background)
                                .border(if (selected) 3.dp else 1.dp, if (selected) t.primary else Color.Gray, CircleShape)
                                .clickable { viewModel.update { setTheme(t.id) } }
                        )
                    }
                }
                Text("Wallpaper", fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 10.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Wallpapers.forEach { w ->
                        val selected = w.id == wallpaper
                        Box(
                            modifier = Modifier
                                .size(width = 74.dp, height = 46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(w.brush)
                                .border(if (selected) 3.dp else 1.dp, if (selected) Color.White else Color.Gray, RoundedCornerShape(12.dp))
                                .clickable { viewModel.update { setWallpaper(w.id) } }
                        )
                    }
                }
                PickerRow("Icon shape", iconShape, listOf("squircle" to "Squircle", "rounded" to "Rounded", "circle" to "Circle")) {
                    viewModel.update { setIconShape(it) }
                }
                SliderRow("Icon size", iconScale, 0.8f..1.3f) { viewModel.update { setIconScale(it) } }
                SwitchRow("Show app labels", showLabels) { viewModel.update { setShowLabels(it) } }
                SwitchRow("Tint icons with accent", iconTint) { viewModel.update { setIconTint(it) } }
                SliderRow("Grid columns", gridColumns.toFloat(), 3f..6f, steps = 2) {
                    viewModel.update { setGridColumns(it.toInt()) }
                }
                SwitchRow("Frosted dock", dockBlur) { viewModel.update { setDockBlur(it) } }
                SwitchRow("Hide dock", hideDock) { viewModel.update { setHideDock(it) } }
                SwitchRow("24-hour clock", clock24h) { viewModel.update { setClock24h(it) } }
                AccentColorPicker(accent) { viewModel.update { setAccent(it) } }
                DockPicker(dockApps) { viewModel.update { setDockApps(it) } }
            }

            Section("App lock") {
                Text("Locked apps ask for your PIN (or biometrics) before opening.", fontSize = 13.sp, color = Color.Gray)
                val appsRepo = (LocalContext.current.applicationContext as com.jarvis.launcher.JarvisApplication).appsRepository
                val allApps by appsRepo.apps.collectAsState()
                LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 260.dp)) {
                    items(allApps.sortedBy { it.label.lowercase() }, key = { it.packageName }) { app ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(app.label, fontSize = 14.sp)
                            Switch(
                                checked = app.packageName in lockedApps,
                                onCheckedChange = { on ->
                                    viewModel.update { setLockedApps(if (on) lockedApps + app.packageName else lockedApps - app.packageName) }
                                }
                            )
                        }
                    }
                }
            }

            Section("Hidden apps") {
                SwitchRow("Enable hidden apps", hiddenEnabled) { viewModel.update { setHiddenEnabled(it) } }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TextButton(onClick = { showPinDialog = true }) { Text("Set / change PIN") }
                }
                if (hiddenApps.isNotEmpty()) {
                    Text("Hidden: ${hiddenApps.size} app(s)", fontSize = 13.sp, color = Color.Gray)
                    hiddenApps.forEach { pkg ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(pkg, fontSize = 13.sp)
                            TextButton(onClick = { viewModel.update { setHiddenApps(hiddenApps - pkg) } }) { Text("Unhide") }
                        }
                    }
                }
            }

            Section("System-style features") {
                SwitchRow("iOS-style lock screen", lockscreen) { viewModel.update { setLockscreenEnabled(it) } }
                TextButton(onClick = { context.startActivity(Intent(context, LockScreenActivity::class.java)) }) {
                    Text("Preview lock screen")
                }
                SwitchRow("Volume HUD on volume keys", volumeHud) { viewModel.update { setVolumeHud(it) } }
            }

            Section("JARVIS AI") {
                PickerRow("Language", jarvisLang, listOf("en" to "English (UK)", "hi" to "Hindi", "en-US" to "English (US)", "fr" to "French", "de" to "German", "es" to "Spanish")) {
                    viewModel.update { setJarvisLang(it) }
                }
                SliderRow("Voice speed", voiceRate, 0.5f..2f) { viewModel.update { setVoiceRate(it) } }
                SliderRow("Voice pitch", voicePitch, 0.5f..1.5f) { viewModel.update { setVoicePitch(it) } }
                SwitchRow("Let JARVIS perform on-screen actions", agentActions) { viewModel.update { setAgentActions(it) } }

                Text("API keys", fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 8.dp))
                Providers.forEach { spec ->
                    OutlinedTextField(
                        value = apiKeys[spec.id] ?: "",
                        onValueChange = { viewModel.update { setApiKey(spec.id, it.trim()) } },
                        label = { Text(spec.name) },
                        placeholder = { Text("sk-…") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    )
                    OutlinedTextField(
                        value = apiKeys["model:${spec.id}"] ?: "",
                        onValueChange = { viewModel.update { setModelOverride(spec.id, it.trim()) } },
                        label = { Text("${spec.name} model override") },
                        placeholder = { Text(spec.defaultModel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    )
                }
                PickerRow("Primary provider", primary, Providers.map { it.id to it.name }) {
                    viewModel.update { setPrimaryProvider(it) }
                }
                PickerRow("Fallback provider", secondary, listOf("none" to "None") + Providers.map { it.id to it.name }) {
                    viewModel.update { setSecondaryProvider(it) }
                }

                var showRoutineDialog by remember { mutableStateOf(false) }
                Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text("Routines", fontWeight = FontWeight.SemiBold)
                    TextButton(onClick = { showRoutineDialog = true }) { Text("+ Add") }
                }
                routines.forEach { (name, command) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(name, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Text(command, fontSize = 12.sp, color = Color.Gray)
                        }
                        TextButton(onClick = { viewModel.update { removeRoutine(name) } }) { Text("Delete") }
                    }
                }
                if (showRoutineDialog) {
                    RoutineDialog(
                        onSave = { name, command ->
                            viewModel.update { addRoutine(name, command) }
                            showRoutineDialog = false
                        },
                        onDismiss = { showRoutineDialog = false }
                    )
                }
            }

            Section("Permissions") {
                PermissionButton("Draw over other apps") {
                    context.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}")))
                }
                PermissionButton("Notification access") {
                    context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                }
                PermissionButton("Accessibility (JARVIS actions + volume HUD)") {
                    context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                }
                PermissionButton("Set as default launcher") {
                    val intent = Intent(Settings.ACTION_HOME_SETTINGS)
                    runCatching { context.startActivity(intent) }
                }
                PermissionButton("Ignore battery optimizations") {
                    runCatching {
                        val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:${context.packageName}"))
                        context.startActivity(intent)
                    }
                }
            }

            Section("About") {
                Text("Jarvis Launcher", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("Version ${BuildConfig.VERSION_NAME}", color = Color.Gray, fontSize = 13.sp)
                Text("An iOS-27-inspired launcher with a JARVIS AI core.", fontSize = 13.sp, color = Color.Gray)
                Text("Developer Gautam Jangid", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 6.dp))
            }
        }
    }

    if (showPinDialog) {
        PinDialog(
            onSave = { pin ->
                val hash = MessageDigest.getInstance("SHA-256").digest(pin.toByteArray())
                    .joinToString("") { "%02x".format(it) }
                viewModel.update { setHiddenPinHash(hash) }
                Toast.makeText(context, "PIN saved", Toast.LENGTH_SHORT).show()
                showPinDialog = false
            },
            onDismiss = { showPinDialog = false }
        )
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(title, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        content()
    }
}

@Composable
private fun SwitchRow(label: String, value: Boolean, onChange: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontSize = 14.sp)
        Switch(checked = value, onCheckedChange = onChange)
    }
}

@Composable
private fun SliderRow(label: String, value: Float, range: ClosedFloatingPointRange<Float>, steps: Int = 0, onChange: (Float) -> Unit) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, fontSize = 14.sp)
            Text(if (steps > 0) value.toInt().toString() else "%.2f".format(value), fontSize = 12.sp, color = Color.Gray)
        }
        Slider(value = value, onValueChange = onChange, valueRange = range, steps = steps)
    }
}

@Composable
private fun PickerRow(label: String, value: String, options: List<Pair<String, String>>, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val current = options.firstOrNull { it.first == value }?.second ?: value
    Column {
        Text(label, fontSize = 14.sp)
        Box {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .clickable { expanded = true }
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(current, fontSize = 14.sp)
                Text("▾", color = Color.Gray)
            }
            androidx.compose.material3.DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { (id, name) ->
                    androidx.compose.material3.DropdownMenuItem(
                        text = { Text(name) },
                        onClick = { onSelect(id); expanded = false },
                        leadingIcon = if (id == value) { { Icon(Icons.Filled.Check, null, modifier = Modifier.size(16.dp)) } } else null
                    )
                }
            }
        }
    }
}

@Composable
private fun PermissionButton(label: String, onClick: () -> Unit) {
    TextButton(onClick = onClick, modifier = Modifier.fillMaxWidth()) { Text(label) }
}

@Composable
private fun AccentColorPicker(current: String?, onSelect: (String?) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val swatches = listOf(
        null to "Theme default",
        "#FF35D6FF" to "Arc Cyan", "#FF5E5CE6" to "Indigo", "#FFFF9F0A" to "Amber",
        "#FF30D158" to "Green", "#FFFF453A" to "Red", "#FFC084FC" to "Purple", "#FFFFFFFF" to "White"
    )
    Column {
        Text("Accent colour", fontSize = 14.sp)
        Box {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .clickable { expanded = true }
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(runCatching { Color(android.graphics.Color.parseColor(current ?: "#FF35D6FF")) }.getOrElse { Color(0xFF35D6FF) })
                    )
                    Text((swatches.firstOrNull { it.first == current }?.second ?: "Custom"), fontSize = 14.sp, modifier = Modifier.padding(start = 10.dp))
                }
                Text("▾", color = Color.Gray)
            }
            androidx.compose.material3.DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                swatches.forEach { (hex, name) ->
                    androidx.compose.material3.DropdownMenuItem(
                        text = { Text(name) },
                        onClick = { onSelect(hex); expanded = false },
                        leadingIcon = if (hex == current) { { Icon(Icons.Filled.Check, null, modifier = Modifier.size(16.dp)) } } else null
                    )
                }
            }
        }
    }
}

@Composable
private fun DockPicker(selected: Set<String>, onChange: (Set<String>) -> Unit) {
    val context = LocalContext.current
    val appsRepo = (context.applicationContext as com.jarvis.launcher.JarvisApplication).appsRepository
    val allApps by appsRepo.apps.collectAsState()
    var expanded by remember { mutableStateOf(false) }
    Column {
        Text("Dock apps (up to 4)", fontSize = 14.sp)
        TextButton(onClick = { expanded = true }) {
            Text(if (selected.isEmpty()) "Auto (default apps)" else "${selected.size} selected")
        }
    }
    if (expanded) {
        AlertDialog(
            onDismissRequest = { expanded = false },
            title = { Text("Choose dock apps") },
            text = {
                LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp)) {
                    items(allApps.sortedBy { it.label.lowercase() }, key = { it.packageName }) { app ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(app.label, fontSize = 14.sp)
                            Switch(
                                checked = app.packageName in selected,
                                onCheckedChange = { on ->
                                    val next = if (on) selected + app.packageName else selected - app.packageName
                                    onChange(next.take(4).toSet())
                                }
                            )
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { expanded = false }) { Text("Done") } }
        )
    }
}

@Composable
private fun RoutineDialog(onSave: (String, String) -> Unit, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var command by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New routine") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name (e.g. Good morning)") }, singleLine = true)
                OutlinedTextField(value = command, onValueChange = { command = it }, label = { Text("JARVIS command") }, singleLine = true)
            }
        },
        confirmButton = {
            TextButton(onClick = { if (name.isNotBlank() && command.isNotBlank()) onSave(name.trim(), command.trim()) }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun PinDialog(onSave: (String) -> Unit, onDismiss: () -> Unit) {
    var pin by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Set hidden-apps PIN") },
        text = {
            OutlinedTextField(
                value = pin,
                onValueChange = { pin = it.filter(Char::isDigit).take(8) },
                label = { Text("4–8 digit PIN") },
                singleLine = true
            )
        },
        confirmButton = {
            TextButton(onClick = { if (pin.length >= 4) onSave(pin) }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
