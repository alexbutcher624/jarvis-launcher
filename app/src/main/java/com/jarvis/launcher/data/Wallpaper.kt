package com.jarvis.launcher.data

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

data class Wallpaper(
    val id: String,
    val name: String,
    val brush: Brush
)

val Wallpapers = listOf(
    Wallpaper("ios_dark", "iOS Dark", Brush.verticalGradient(listOf(Color(0xFF000000), Color(0xFF0B1026), Color(0xFF000000)))),
    Wallpaper("aurora", "Aurora", Brush.linearGradient(listOf(Color(0xFF001A2E), Color(0xFF0A3D2E), Color(0xFF1B0B2E)), start = androidx.compose.ui.geometry.Offset.Zero, end = androidx.compose.ui.geometry.Offset(1000f, 1000f))),
    Wallpaper("ember", "Ember", Brush.radialGradient(listOf(Color(0xFF4A0E0E), Color(0xFF12040A), Color.Black), center = androidx.compose.ui.geometry.Offset(500f, 300f), radius = 900f)),
    Wallpaper("lagoon", "Lagoon", Brush.linearGradient(listOf(Color(0xFF003B46), Color(0xFF07575B), Color(0xFF0A1128)), start = androidx.compose.ui.geometry.Offset.Zero, end = androidx.compose.ui.geometry.Offset(800f, 1200f))),
    Wallpaper("orchid", "Orchid", Brush.radialGradient(listOf(Color(0xFF3B1040), Color(0xFF12061F), Color.Black), center = androidx.compose.ui.geometry.Offset(700f, 500f), radius = 800f)),
    Wallpaper("graphite", "Graphite", Brush.verticalGradient(listOf(Color(0xFF232526), Color(0xFF0F0F10), Color(0xFF2C2D30)))),
    Wallpaper("sunset_blvd", "Sunset Blvd", Brush.linearGradient(listOf(Color(0xFFFF512F), Color(0xFFDD2476), Color(0xFF1B0B2E)), start = androidx.compose.ui.geometry.Offset.Zero, end = androidx.compose.ui.geometry.Offset(900f, 1400f))),
    Wallpaper("deep_space", "Deep Space", Brush.radialGradient(listOf(Color(0xFF1B2735), Color(0xFF090A0F), Color.Black), center = androidx.compose.ui.geometry.Offset(400f, 400f), radius = 1100f)),
    Wallpaper("mint", "Mint", Brush.linearGradient(listOf(Color(0xFF0F3D3E), Color(0xFF134E4A), Color(0xFF052E2B)), start = androidx.compose.ui.geometry.Offset.Zero, end = androidx.compose.ui.geometry.Offset(1000f, 1000f))),
    Wallpaper("royal", "Royal", Brush.radialGradient(listOf(Color(0xFF2E1A47), Color(0xFF14092B), Color.Black), center = androidx.compose.ui.geometry.Offset(600f, 400f), radius = 950f)),
    Wallpaper("crimson", "Crimson", Brush.verticalGradient(listOf(Color(0xFF2B0A12), Color(0xFF4A0E1E), Color(0xFF0D0308)))),
    Wallpaper("steel", "Steel", Brush.linearGradient(listOf(Color(0xFF3A4750), Color(0xFF1C262B), Color(0xFF0B0F12)), start = androidx.compose.ui.geometry.Offset.Zero, end = androidx.compose.ui.geometry.Offset(700f, 1100f)))
)

fun wallpaperById(id: String): Wallpaper = Wallpapers.firstOrNull { it.id == id } ?: Wallpapers[0]
