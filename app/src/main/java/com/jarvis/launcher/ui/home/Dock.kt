package com.jarvis.launcher.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import com.jarvis.launcher.data.AppInfo
import com.jarvis.launcher.ui.jarvis.ArcReactor
import com.jarvis.launcher.ui.theme.LocalLauncherTheme

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Dock(
    dockApps: List<AppInfo>,
    onLaunch: (AppInfo) -> Unit,
    onJarvisTap: () -> Unit,
    onJarvisLongPress: (() -> Unit)? = null,
    dockBlur: Boolean,
    iconScale: Float,
    tintIcons: Boolean = false,
    reactorGlow: Float = 1f,
    modifier: Modifier = Modifier
) {
    val theme = LocalLauncherTheme.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .height(86.dp)
            .clip(RoundedCornerShape(30.dp))
            .background(theme.dock)
            .then(if (dockBlur) Modifier.blur(18.dp) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            dockApps.take(2).forEach { app ->
                DockIcon(app, iconScale, tintIcons, onClick = { onLaunch(app) })
            }
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .combinedClickable(
                        onClick = onJarvisTap,
                        onLongClick = { onJarvisLongPress?.invoke() }
                    ),
                contentAlignment = Alignment.Center
            ) {
                ArcReactor(size = 62.dp, glowAlpha = reactorGlow)
            }
            dockApps.drop(2).take(2).forEach { app ->
                DockIcon(app, iconScale, tintIcons, onClick = { onLaunch(app) })
            }
        }
    }
}

@Composable
private fun DockIcon(app: AppInfo, iconScale: Float, tintIcons: Boolean, onClick: () -> Unit) {
    val theme = LocalLauncherTheme.current
    val iconSize = (52 * iconScale).dp
    Box(
        modifier = Modifier
            .size(iconSize)
            .clip(RoundedCornerShape(24.dp))
            .background(theme.surfaceTranslucent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Image(
            bitmap = remember(app.packageName) { app.icon.toBitmapCompat().asImageBitmap() },
            contentDescription = app.label,
            colorFilter = if (tintIcons) androidx.compose.ui.graphics.ColorFilter.tint(theme.primary, androidx.compose.ui.graphics.BlendMode.SrcIn) else null,
            modifier = Modifier.size(iconSize * 0.82f)
        )
    }
}
