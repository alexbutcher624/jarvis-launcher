package com.jarvis.launcher.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.jarvis.launcher.data.LauncherTheme

val LocalLauncherTheme = staticCompositionLocalOf<LauncherTheme> {
    LauncherTheme("ios_dark", "iOS Dark", Color.Black, Color(0xFF1C1C1E), Color(0xCC1C1C1E),
        Color(0xFF0A84FF), Color.White, Color.White, Color(0xFF98989D), Color(0x80FFFFFF), Color(0xFF64D2FF))
}

@Composable
fun JarvisTheme(launcherTheme: LauncherTheme, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalLauncherTheme provides launcherTheme) {
        MaterialTheme(
            colorScheme = darkColorScheme(
                primary = launcherTheme.primary,
                onPrimary = launcherTheme.onPrimary,
                background = launcherTheme.background,
                surface = launcherTheme.surface,
                onSurface = launcherTheme.textPrimary
            ),
            content = content
        )
    }
}
