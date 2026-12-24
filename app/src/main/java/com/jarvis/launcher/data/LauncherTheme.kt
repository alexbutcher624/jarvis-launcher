package com.jarvis.launcher.data

import androidx.compose.ui.graphics.Color

data class LauncherTheme(
    val id: String,
    val name: String,
    val background: Color,
    val surface: Color,
    val surfaceTranslucent: Color,
    val primary: Color,
    val onPrimary: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val dock: Color,
    val accentGlow: Color
)

val LauncherThemes = listOf(
    LauncherTheme("ios_dark", "iOS Dark", Color(0xFF000000), Color(0xFF1C1C1E), Color(0xCC1C1C1E),
        Color(0xFF0A84FF), Color.White, Color.White, Color(0xFF98989D), Color(0x80FFFFFF), Color(0xFF64D2FF)),
    LauncherTheme("ios_light", "iOS Light", Color(0xFFF2F2F7), Color.White, Color(0xE5FFFFFF),
        Color(0xFF007AFF), Color.White, Color.Black, Color(0xFF8E8E93), Color(0x80FFFFFF), Color(0xFF0A84FF)),
    LauncherTheme("arc_reactor", "Arc Reactor", Color(0xFF05070D), Color(0xFF0E1420), Color(0xCC0E1420),
        Color(0xFF35D6FF), Color(0xFF02131A), Color(0xFFE6F7FF), Color(0xFF7FA6B8), Color(0x660E1420), Color(0xFF35D6FF)),
    LauncherTheme("stark_gold", "Stark Gold", Color(0xFF120D05), Color(0xFF241A0C), Color(0xCC241A0C),
        Color(0xFFFFC857), Color(0xFF1A1206), Color(0xFFFFF3D6), Color(0xFFA08A5F), Color(0x66241A0C), Color(0xFFFFC857)),
    LauncherTheme("midnight", "Midnight", Color(0xFF0A0E27), Color(0xFF151A3A), Color(0xCC151A3A),
        Color(0xFF7C83FD), Color.White, Color.White, Color(0xFF8B90B8), Color(0x66151A3A), Color(0xFF7C83FD)),
    LauncherTheme("ocean", "Ocean", Color(0xFF02141F), Color(0xFF07253A), Color(0xCC07253A),
        Color(0xFF2EC5CE), Color(0xFF02181B), Color(0xFFE0F7FA), Color(0xFF6FA3AD), Color(0x6607253A), Color(0xFF2EC5CE)),
    LauncherTheme("sunset", "Sunset", Color(0xFF1D0B14), Color(0xFF351527), Color(0xCC351527),
        Color(0xFFFF6B9D), Color(0xFF2A0A15), Color(0xFFFFE3EE), Color(0xFFB08095), Color(0x66351527), Color(0xFFFF6B9D)),
    LauncherTheme("forest", "Forest", Color(0xFF07120B), Color(0xFF0F2416), Color(0xCC0F2416),
        Color(0xFF4ADE80), Color(0xFF04140A), Color(0xFFE7F8EC), Color(0xFF7FA98A), Color(0x660F2416), Color(0xFF4ADE80)),
    LauncherTheme("mono", "Monochrome", Color(0xFF0A0A0A), Color(0xFF161616), Color(0xCC161616),
        Color(0xFFFFFFFF), Color.Black, Color.White, Color(0xFF8A8A8A), Color(0x66161616), Color(0xFFFFFFFF)),
    LauncherTheme("candy", "Candy", Color(0xFF1A0F1E), Color(0xFF2B1B33), Color(0xCC2B1B33),
        Color(0xFFC084FC), Color(0xFF22102B), Color(0xFFF5EBFF), Color(0xFFA98BC0), Color(0x662B1B33), Color(0xFFC084FC)),
    LauncherTheme("stealth", "Stealth", Color(0xFF050505), Color(0xFF0D0D0D), Color(0xCC0D0D0D),
        Color(0xFFE11D48), Color.White, Color(0xFFFAFAFA), Color(0xFF6B6B6B), Color(0x660D0D0D), Color(0xFFE11D48)),
    LauncherTheme("arctic", "Arctic", Color(0xFF0B1220), Color(0xFF16233B), Color(0xCC16233B),
        Color(0xFF93C5FD), Color(0xFF0B1220), Color(0xFFEAF2FF), Color(0xFF8CA3C3), Color(0x6616233B), Color(0xFF93C5FD))
)

fun themeById(id: String, accentHex: String? = null): LauncherTheme {
    val base = LauncherThemes.firstOrNull { it.id == id } ?: LauncherThemes[0]
    if (accentHex.isNullOrBlank()) return base
    val accent = runCatching { Color(android.graphics.Color.parseColor(accentHex)) }.getOrNull() ?: return base
    return base.copy(primary = accent, accentGlow = accent)
}
