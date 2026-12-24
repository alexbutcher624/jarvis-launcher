package com.jarvis.launcher.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.settingsStore: DataStore<Preferences> by preferencesDataStore("jarvis_settings")

class SettingsRepository(private val context: Context) {

    private val store get() = context.settingsStore

    companion object {
        val THEME = stringPreferencesKey("theme")
        val WALLPAPER = stringPreferencesKey("wallpaper")
        val ICON_SHAPE = stringPreferencesKey("icon_shape")
        val ICON_SCALE = floatPreferencesKey("icon_scale")
        val SHOW_LABELS = booleanPreferencesKey("show_labels")
        val GRID_COLUMNS = intPreferencesKey("grid_columns")
        val DOCK_BLUR = booleanPreferencesKey("dock_blur")
        val HIDDEN_APPS = stringSetPreferencesKey("hidden_apps")
        val HIDDEN_PIN = stringPreferencesKey("hidden_pin_hash")
        val HIDDEN_ENABLED = booleanPreferencesKey("hidden_enabled")
        val LOCKSCREEN_ENABLED = booleanPreferencesKey("lockscreen_enabled")
        val VOLUME_HUD = booleanPreferencesKey("volume_hud")
        val AGENT_ACTIONS = booleanPreferencesKey("agent_actions")
        val JARVIS_LANG = stringPreferencesKey("jarvis_lang")
        val JARVIS_VOICE_RATE = floatPreferencesKey("jarvis_voice_rate")
        val JARVIS_VOICE_PITCH = floatPreferencesKey("jarvis_voice_pitch")
        val PRIMARY_PROVIDER = stringPreferencesKey("primary_provider")
        val SECONDARY_PROVIDER = stringPreferencesKey("secondary_provider")
        val API_KEYS = stringPreferencesKey("api_keys_json")
        val CHAT_HISTORY = stringPreferencesKey("chat_history_json")
        val LOCKED_APPS = stringSetPreferencesKey("locked_apps")
        val DOCK_APPS = stringSetPreferencesKey("dock_apps")
        val ICON_TINT = booleanPreferencesKey("icon_tint")
        val ACCENT = stringPreferencesKey("accent_hex")
        val ROUTINES = stringSetPreferencesKey("routines")
        val RECENT = stringSetPreferencesKey("recent_packages")
        val AUTO_THEME = booleanPreferencesKey("auto_theme")
        val HIDE_DOCK = booleanPreferencesKey("hide_dock")
        val CLOCK_24H = booleanPreferencesKey("clock_24h")
    }

    val clock24h: Flow<Boolean> = store.data.map { it[CLOCK_24H] ?: false }
    suspend fun setClock24h(v: Boolean) = store.edit { it[CLOCK_24H] = v }

    val hideDock: Flow<Boolean> = store.data.map { it[HIDE_DOCK] ?: false }
    suspend fun setHideDock(v: Boolean) = store.edit { it[HIDE_DOCK] = v }

    private val RECENT_JSON = stringPreferencesKey("recent_json")

    val recentPackages: Flow<List<String>> = store.data.map { prefs ->
        runCatching {
            JSONArray(prefs[RECENT_JSON] ?: "[]").let { arr ->
                (0 until arr.length()).map { arr.getString(it) }
            }
        }.getOrElse { emptyList() }
    }

    val autoTheme: Flow<Boolean> = store.data.map { it[AUTO_THEME] ?: false }

    suspend fun addRecent(packageName: String) {
        val current = store.data.first()[RECENT_JSON]?.let { raw ->
            runCatching { JSONArray(raw).let { arr -> (0 until arr.length()).map { arr.getString(it) } } }.getOrElse { emptyList() }
        } ?: emptyList()
        val next = (listOf(packageName) + current.filterNot { it == packageName }).take(6)
        store.edit { it[RECENT_JSON] = JSONArray(next).toString() }
    }

    suspend fun setAutoTheme(v: Boolean) = store.edit { it[AUTO_THEME] = v }

    private val LAST_JARVIS = stringPreferencesKey("last_jarvis_reply")
    val lastJarvisReply: Flow<String> = store.data.map { it[LAST_JARVIS] ?: "" }
    suspend fun setLastJarvisReply(v: String) = store.edit { it[LAST_JARVIS] = v.take(140) }

    val routines: Flow<List<Pair<String, String>>> = store.data.map { prefs ->
        (prefs[ROUTINES] ?: emptySet()).mapNotNull { entry ->
            val parts = entry.split("|", limit = 2)
            if (parts.size == 2) parts[0] to parts[1] else null
        }
    }

    suspend fun addRoutine(name: String, command: String) {
        val current = store.data.first()[ROUTINES] ?: emptySet()
        store.edit { it[ROUTINES] = current + "$name|$command" }
    }

    suspend fun removeRoutine(name: String) {
        val current = store.data.first()[ROUTINES] ?: emptySet()
        store.edit { it[ROUTINES] = current.filterNot { it.startsWith("$name|") }.toSet() }
    }

    val lockedApps: Flow<Set<String>> = store.data.map { it[LOCKED_APPS] ?: emptySet() }
    val dockApps: Flow<Set<String>> = store.data.map { it[DOCK_APPS] ?: emptySet() }
    val iconTint: Flow<Boolean> = store.data.map { it[ICON_TINT] ?: false }
    val accent: Flow<String?> = store.data.map { it[ACCENT] }

    suspend fun setLockedApps(v: Set<String>) = store.edit { it[LOCKED_APPS] = v }
    suspend fun setDockApps(v: Set<String>) = store.edit { it[DOCK_APPS] = v }
    suspend fun setIconTint(v: Boolean) = store.edit { it[ICON_TINT] = v }
    suspend fun setAccent(v: String?) = store.edit { if (v == null) it.remove(ACCENT) else it[ACCENT] = v }

    val chatHistory: Flow<List<Pair<String, String>>> = store.data.map { prefs ->
        runCatching {
            val arr = JSONArray(prefs[CHAT_HISTORY] ?: "[]")
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                o.getString("role") to o.getString("text")
            }
        }.getOrElse { emptyList() }
    }

    suspend fun saveChatHistory(history: List<Pair<String, String>>) {
        val arr = JSONArray()
        history.takeLast(40).forEach { (role, text) ->
            arr.put(JSONObject().put("role", role).put("text", text))
        }
        store.edit { it[CHAT_HISTORY] = arr.toString() }
    }

    val theme: Flow<String> = store.data.map { it[THEME] ?: "ios_dark" }
    val wallpaper: Flow<String> = store.data.map { it[WALLPAPER] ?: "ios_dark" }
    val iconShape: Flow<String> = store.data.map { it[ICON_SHAPE] ?: "squircle" }
    val iconScale: Flow<Float> = store.data.map { it[ICON_SCALE] ?: 1.0f }
    val showLabels: Flow<Boolean> = store.data.map { it[SHOW_LABELS] ?: true }
    val gridColumns: Flow<Int> = store.data.map { it[GRID_COLUMNS] ?: 4 }
    val dockBlur: Flow<Boolean> = store.data.map { it[DOCK_BLUR] ?: true }
    val hiddenApps: Flow<Set<String>> = store.data.map { it[HIDDEN_APPS] ?: emptySet() }
    val hiddenEnabled: Flow<Boolean> = store.data.map { it[HIDDEN_ENABLED] ?: false }
    val lockscreenEnabled: Flow<Boolean> = store.data.map { it[LOCKSCREEN_ENABLED] ?: false }
    val volumeHud: Flow<Boolean> = store.data.map { it[VOLUME_HUD] ?: true }
    val agentActions: Flow<Boolean> = store.data.map { it[AGENT_ACTIONS] ?: true }
    val jarvisLang: Flow<String> = store.data.map { it[JARVIS_LANG] ?: "en" }
    val jarvisVoiceRate: Flow<Float> = store.data.map { it[JARVIS_VOICE_RATE] ?: 1.0f }
    val jarvisVoicePitch: Flow<Float> = store.data.map { it[JARVIS_VOICE_PITCH] ?: 0.9f }
    val primaryProvider: Flow<String> = store.data.map { it[PRIMARY_PROVIDER] ?: "openai" }
    val secondaryProvider: Flow<String> = store.data.map { it[SECONDARY_PROVIDER] ?: "none" }
    val apiKeys: Flow<Map<String, String>> = store.data.map { prefs ->
        runCatching {
            val raw = prefs[API_KEYS] ?: "{}"
            val json = JSONObject(raw)
            json.keys().asSequence().associateWith { json.getString(it) }
        }.getOrElse { emptyMap() }
    }

    suspend fun setTheme(v: String) = store.edit { it[THEME] = v }
    suspend fun setWallpaper(v: String) = store.edit { it[WALLPAPER] = v }
    suspend fun setIconShape(v: String) = store.edit { it[ICON_SHAPE] = v }
    suspend fun setIconScale(v: Float) = store.edit { it[ICON_SCALE] = v }
    suspend fun setShowLabels(v: Boolean) = store.edit { it[SHOW_LABELS] = v }
    suspend fun setGridColumns(v: Int) = store.edit { it[GRID_COLUMNS] = v }
    suspend fun setDockBlur(v: Boolean) = store.edit { it[DOCK_BLUR] = v }
    suspend fun setHiddenApps(v: Set<String>) = store.edit { it[HIDDEN_APPS] = v }
    suspend fun setHiddenPinHash(v: String) = store.edit { it[HIDDEN_PIN] = v }
    suspend fun setHiddenEnabled(v: Boolean) = store.edit { it[HIDDEN_ENABLED] = v }
    suspend fun setLockscreenEnabled(v: Boolean) = store.edit { it[LOCKSCREEN_ENABLED] = v }
    suspend fun setVolumeHud(v: Boolean) = store.edit { it[VOLUME_HUD] = v }
    suspend fun setAgentActions(v: Boolean) = store.edit { it[AGENT_ACTIONS] = v }
    suspend fun setJarvisLang(v: String) = store.edit { it[JARVIS_LANG] = v }
    suspend fun setVoiceRate(v: Float) = store.edit { it[JARVIS_VOICE_RATE] = v }
    suspend fun setVoicePitch(v: Float) = store.edit { it[JARVIS_VOICE_PITCH] = v }
    suspend fun setPrimaryProvider(v: String) = store.edit { it[PRIMARY_PROVIDER] = v }
    suspend fun setSecondaryProvider(v: String) = store.edit { it[SECONDARY_PROVIDER] = v }

    suspend fun setApiKey(provider: String, key: String) {
        val current = store.data.first()[API_KEYS] ?: "{}"
        val json = runCatching { JSONObject(current) }.getOrElse { JSONObject() }
        if (key.isBlank()) json.remove(provider) else json.put(provider, key)
        store.edit { it[API_KEYS] = json.toString() }
    }

    suspend fun setModelOverride(provider: String, model: String) {
        val current = store.data.first()[API_KEYS] ?: "{}"
        val json = runCatching { JSONObject(current) }.getOrElse { JSONObject() }
        if (model.isBlank()) json.remove("model:$provider") else json.put("model:$provider", model)
        store.edit { it[API_KEYS] = json.toString() }
    }

    suspend fun getHiddenPinHash(): String = store.data.first()[HIDDEN_PIN] ?: ""
}
