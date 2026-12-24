package com.jarvis.launcher.ui.home

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.viewmodel.compose.viewModel
import com.jarvis.launcher.ai.JarvisViewModel
import com.jarvis.launcher.data.AppInfo
import com.jarvis.launcher.data.wallpaperById
import com.jarvis.launcher.service.NotificationRepository
import com.jarvis.launcher.ui.jarvis.JarvisSheet
import com.jarvis.launcher.ui.settings.SettingsActivity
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
    val hideDock by viewModel.hideDock.collectAsState()
    val hidden by viewModel.hiddenApps.collectAsState()
    val locked by viewModel.lockedApps.collectAsState()
    val dockSetting by viewModel.dockAppsSetting.collectAsState()
    val iconTint by viewModel.iconTint.collectAsState()
    val badges by NotificationRepository.badges.collectAsState()

    var shadeOpen by remember { mutableStateOf(false) }
    var drawerOpen by remember { mutableStateOf(false) }
    var jarvisOpen by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var showHiddenUnlock by remember { mutableStateOf(false) }
    var hiddenUnlocked by remember { mutableStateOf(false) }
    var appToManage by remember { mutableStateOf<AppInfo?>(null) }
    var pendingLaunch by remember { mutableStateOf<AppInfo?>(null) }
    var showReactorMenu by remember { mutableStateOf(false) }
    val unlockedSession = remember { mutableSetOf<String>() }

    val jarvisViewModel: JarvisViewModel = viewModel()
    val jarvisState by jarvisViewModel.state.collectAsState()
    val lastJarvis by viewModel.settings.lastJarvisReply.collectAsState(initial = "")

    val visibleApps = apps.filter { !it.isHidden || (it.packageName in hidden && hiddenUnlocked) }
    val filtered = if (query.isBlank()) visibleApps else visibleApps.filter {
        it.label.lowercase().contains(query.lowercase())
    }

    val dockApps = remember(apps, dockSetting) {
        if (dockSetting.isNotEmpty()) {
            apps.filter { it.packageName in dockSetting }.take(4)
        } else {
            val preferred = listOf(
                "com.android.dialer", "com.google.android.dialer", "com.android.messaging",
                "com.google.android.apps.messaging", "com.android.chrome", "org.mozilla.firefox",
                "com.google.android.apps.camera", "com.spotify.music", "com.google.android.youtube"
            )
            val picked = preferred.mapNotNull { p -> apps.firstOrNull { it.packageName == p } }
            (picked + apps.filter { it !in picked }).distinctBy { it.packageName }.take(4)
        }
    }

    fun launchApp(app: AppInfo) {
        if (app.packageName in locked && app.packageName !in unlockedSession) {
            pendingLaunch = app
            showHiddenUnlock = true
            return
        }
        val intent = viewModel.appsRepo.launchIntentFor(app.packageName)
        if (intent != null) {
            scope.launch { viewModel.settings.addRecent(app.packageName) }
            androidx.compose.ui.platform.LocalView.current.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY)
            context.startActivity(intent)
        } else Toast.makeText(context, "Cannot open ${app.label}", Toast.LENGTH_SHORT).show()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(wallpaperById(wallpaperId).brush)
            .pointerInput(Unit) {
                detectVerticalDragGestures { _, drag ->
                    if (drag > 80 && !shadeOpen) shadeOpen = true
                    else if (drag < -120 && !drawerOpen && !shadeOpen) drawerOpen = true
                    else if (drag < -80 && shadeOpen) shadeOpen = false
                }
            }
    ) {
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

            val roleManager = context.getSystemService(android.app.role.RoleManager::class.java)
            val isDefaultHome = roleManager?.isRoleHeld(android.app.role.RoleManager.ROLE_HOME) == true
            if (!isDefaultHome) {
                androidx.compose.material3.TextButton(
                    onClick = { runCatching { context.startActivity(Intent(Settings.ACTION_HOME_SETTINGS)) } },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                ) {
                    Text("Set Jarvis Launcher as your default home app", fontSize = 13.sp)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        detectTapGestures(onDoubleTap = { jarvisOpen = true })
                    },
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                ClockWidget(modifier = Modifier.weight(1f))
                BatteryRingWidget(modifier = Modifier.padding(end = 24.dp))
            }
            if (lastJarvis.isNotBlank()) {
                Text(
                    "JARVIS: $lastJarvis",
                    color = Color.White.copy(alpha = 0.75f),
                    fontSize = 12.sp,
                    maxLines = 2,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 2.dp)
                )
            }

            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search", fontSize = 14.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(50.dp),
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { drawerOpen = true }) {
                    Icon(Icons.Filled.Apps, "All apps", tint = Color.White.copy(alpha = 0.85f))
                }
                IconButton(onClick = { showHiddenUnlock = true }) {
                    Icon(Icons.Filled.Lock, "Hidden apps", tint = Color.White.copy(alpha = 0.85f))
                }
            }

            val recents by viewModel.recentPackages.collectAsState()
            val recentApps = recents.mapNotNull { pkg -> apps.firstOrNull { it.packageName == pkg } }
            if (query.isBlank() && recentApps.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 2.dp),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)
                ) {
                    recentApps.forEach { app ->
                        Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(appIconShape(iconShape))
                                    .background(androidx.compose.ui.graphics.Color.White.copy(alpha = 0.12f))
                                    .clickable { launchApp(app) },
                                contentAlignment = androidx.compose.ui.Alignment.Center
                            ) {
                                Image(
                                    bitmap = remember(app.packageName) { app.icon.toBitmapCompat().asImageBitmap() },
                                    contentDescription = app.label,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (query.isNotBlank() && filtered.isEmpty()) {
                Column(
                    modifier = Modifier.weight(1f).padding(24.dp),
                    horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
                ) {
                    Text("No apps found for \"$query\"", color = Color.White.copy(alpha = 0.8f), fontSize = 15.sp)
                    androidx.compose.material3.TextButton(onClick = {
                        runCatching {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=${Uri.encode(query)}"))
                            )
                        }
                    }) { Text("Search the web instead", fontSize = 14.sp) }
                }
            } else AppGrid(
                apps = filtered,
                columns = columns,
                rows = 4,
                iconShape = iconShape,
                iconScale = iconScale,
                showLabels = showLabels,
                badges = badges,
                tintIcons = iconTint,
                modifier = Modifier.weight(1f),
                onLongPressApp = { app -> appToManage = app },
                onLaunch = { app -> launchApp(app) }
            )

            if (!hideDock) Dock(
                dockApps = dockApps,
                onLaunch = { app -> launchApp(app) },
                onJarvisTap = { jarvisOpen = true },
                onJarvisLongPress = { showReactorMenu = true },
                dockBlur = dockBlur,
                iconScale = iconScale,
                tintIcons = iconTint,
                reactorGlow = if (jarvisState == com.jarvis.launcher.ai.JarvisState.Idle) 0.8f else 1f
            )
        }

        if (shadeOpen) {
            NotificationShade(onClose = { shadeOpen = false })
        }

        if (drawerOpen) {
            AppDrawer(
                apps = visibleApps,
                onLaunch = { app -> launchApp(app) },
                onClose = { drawerOpen = false },
                onLongPressApp = { app -> appToManage = app }
            )
        }

        if (jarvisOpen) {
            ModalBottomSheet(onDismissRequest = { jarvisOpen = false }) {
                JarvisSheet(viewModel = jarvisViewModel, onDismiss = { jarvisOpen = false })
            }
        }

        if (showHiddenUnlock) {
            val activity = context as? FragmentActivity
            val canBiometric = activity != null && BiometricManager.from(context)
                .canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL) == BiometricManager.BIOMETRIC_SUCCESS
            HiddenUnlockDialog(
                showBiometric = canBiometric,
                onBiometric = {
                    activity?.let { act ->
                        val prompt = BiometricPrompt(act, ContextCompat.getMainExecutor(context),
                            object : BiometricPrompt.AuthenticationCallback() {
                                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                                    hiddenUnlocked = true
                                    pendingLaunch?.let {
                                        unlockedSession.add(it.packageName)
                                        launchApp(it)
                                        pendingLaunch = null
                                    }
                                    showHiddenUnlock = false
                                }
                            })
                        prompt.authenticate(
                            BiometricPrompt.PromptInfo.Builder()
                                .setTitle("Unlock hidden apps")
                                .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL)
                                .build()
                        )
                    }
                },
                onUnlock = { pin ->
                    scope.launch {
                        val hash = sha256(pin)
                        val stored = viewModel.settings.getHiddenPinHash()
                        if (stored.isEmpty() || stored == hash) {
                            hiddenUnlocked = true
                            pendingLaunch?.let {
                                unlockedSession.add(it.packageName)
                                launchApp(it)
                                pendingLaunch = null
                            }
                            showHiddenUnlock = false
                            Toast.makeText(context, "Unlocked", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Wrong PIN", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                onDismiss = { showHiddenUnlock = false }
            )
        }

        if (showReactorMenu) {
            val torchOn = remember { mutableStateOf(false) }
            AlertDialog(
                onDismissRequest = { showReactorMenu = false },
                title = { Text("JARVIS quick actions") },
                text = {
                    Column(verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(4.dp)) {
                        TextButton(onClick = {
                            runCatching {
                                val cm = context.getSystemService(android.hardware.camera2.CameraManager::class.java)
                                val camId = cm.cameraIdList.firstOrNull()
                                if (camId != null) {
                                    torchOn.value = !torchOn.value
                                    cm.setTorchMode(camId, torchOn.value)
                                }
                            }
                            showReactorMenu = false
                        }, modifier = Modifier.fillMaxWidth()) { Text(if (torchOn.value) "Turn torch off" else "Turn torch on") }
                        TextButton(onClick = {
                            com.jarvis.launcher.service.JarvisAccessibilityService.instance?.performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_TAKE_SCREENSHOT)
                            showReactorMenu = false
                        }, modifier = Modifier.fillMaxWidth()) { Text("Take screenshot") }
                        TextButton(onClick = {
                            runCatching {
                                val nm = context.getSystemService(android.app.NotificationManager::class.java)
                                val on = nm.currentInterruptionFilter == android.app.NotificationManager.INTERRUPTION_FILTER_ALL
                                nm.setInterruptionFilter(if (on) android.app.NotificationManager.INTERRUPTION_FILTER_NONE else android.app.NotificationManager.INTERRUPTION_FILTER_ALL)
                            }
                            showReactorMenu = false
                        }, modifier = Modifier.fillMaxWidth()) { Text("Toggle Do Not Disturb") }
                        TextButton(onClick = {
                            runCatching { context.startActivity(Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS)) }
                            showReactorMenu = false
                        }, modifier = Modifier.fillMaxWidth()) { Text("Airplane mode settings") }
                    }
                },
                confirmButton = { TextButton(onClick = { showReactorMenu = false }) { Text("Close") } }
            )
        }

        appToManage?.let { app ->
            AlertDialog(
                onDismissRequest = { appToManage = null },
                title = { Text(app.label) },
                text = { Text("Choose an action for this app.") },
                confirmButton = {
                    TextButton(onClick = {
                        scope.launch {
                            viewModel.settings.setHiddenApps(hidden + app.packageName)
                            viewModel.refreshApps()
                        }
                        appToManage = null
                    }) { Text("Hide") }
                },
                dismissButton = {
                    Column {
                        TextButton(onClick = {
                            runCatching {
                                context.startActivity(
                                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${app.packageName}"))
                                )
                            }
                            appToManage = null
                        }) { Text("App info") }
                        TextButton(onClick = {
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_DELETE, Uri.parse("package:${app.packageName}"))
                                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                )
                            }
                            appToManage = null
                        }) { Text("Uninstall") }
                        TextButton(onClick = { appToManage = null }) { Text("Cancel") }
                    }
                }
            )
        }
    }
}

private fun sha256(input: String): String =
    MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        .joinToString("") { "%02x".format(it) }

@Composable
private fun HiddenUnlockDialog(
    showBiometric: Boolean,
    onBiometric: () -> Unit,
    onUnlock: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var pin by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Unlock hidden apps") },
        text = {
            Column {
                OutlinedTextField(
                    value = pin,
                    onValueChange = { pin = it.filter { c -> c.isDigit() }.take(8) },
                    label = { Text("PIN") },
                    singleLine = true
                )
                if (showBiometric) {
                    TextButton(onClick = onBiometric) { Text("Use fingerprint / face instead") }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { if (pin.isNotEmpty()) onUnlock(pin) }) { Text("Unlock") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
