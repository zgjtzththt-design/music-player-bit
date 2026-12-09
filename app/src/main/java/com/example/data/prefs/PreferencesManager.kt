package com.example.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import com.example.data.model.AppThemeMode
import com.example.data.model.AudioEqPreset
import com.example.data.model.AudioFxConfig
import com.example.data.model.RepeatModeOption
import com.example.data.model.WatchedFolder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.Locale

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "pixelbeat_prefs")

class PreferencesManager(private val context: Context) {

    private object Keys {
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val OFFLINE_MODE_ONLY = booleanPreferencesKey("offline_mode_only")
        val AUTO_SAVE_OFFLINE = booleanPreferencesKey("auto_save_offline")
        val AUTO_SYNC_FOLDERS = booleanPreferencesKey("auto_sync_folders")
        val WATCHED_FOLDERS_JSON = stringPreferencesKey("watched_folders_json")
        val SHUFFLE_ENABLED = booleanPreferencesKey("shuffle_enabled")
        val REPEAT_MODE = stringPreferencesKey("repeat_mode")
        val BLUR_TAP_EFFECT = booleanPreferencesKey("blur_tap_effect")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val FX_ENABLED = booleanPreferencesKey("fx_enabled")
        val FX_PRESET = stringPreferencesKey("fx_preset")
        val FX_BANDS_CSV = stringPreferencesKey("fx_bands_csv")
        val FX_BASS_BOOST = intPreferencesKey("fx_bass_boost")
        val FX_SPEED = floatPreferencesKey("fx_speed")
        val FX_PITCH = floatPreferencesKey("fx_pitch")
        val CUSTOM_BLACK_ARGB = intPreferencesKey("custom_black_argb")
        val CUSTOM_WHITE_ARGB = intPreferencesKey("custom_white_argb")
    }

    private val json = Json { ignoreUnknownKeys = true }

    private fun defaultLanguageCode(): String {
        val sys = Locale.getDefault().language.lowercase()
        return when (sys) {
            "ar", "en", "fr", "es" -> sys
            else -> AppLanguage.ARABIC.code
        }
    }

    val languageFlow: Flow<AppLanguage> = context.dataStore.data.map { prefs ->
        val code = prefs[Keys.LANGUAGE_CODE] ?: defaultLanguageCode()
        AppLanguage.fromCode(code)
    }

    val themeModeFlow: Flow<AppThemeMode> = context.dataStore.data.map { prefs ->
        val raw = prefs[Keys.THEME_MODE] ?: AppThemeMode.SYSTEM.name
        runCatching { AppThemeMode.valueOf(raw) }.getOrDefault(AppThemeMode.SYSTEM)
    }

    val offlineModeOnlyFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.OFFLINE_MODE_ONLY] ?: false
    }

    val autoSaveOfflineFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.AUTO_SAVE_OFFLINE] ?: true
    }

    val autoSyncFoldersFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.AUTO_SYNC_FOLDERS] ?: true
    }

    val watchedFoldersFlow: Flow<List<WatchedFolder>> = context.dataStore.data.map { prefs ->
        val raw = prefs[Keys.WATCHED_FOLDERS_JSON].orEmpty()
        if (raw.isBlank()) {
            emptyList()
        } else {
            runCatching { json.decodeFromString<List<WatchedFolder>>(raw) }.getOrDefault(emptyList())
        }
    }

    val shuffleEnabledFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.SHUFFLE_ENABLED] ?: false
    }

    val repeatModeFlow: Flow<RepeatModeOption> = context.dataStore.data.map { prefs ->
        val raw = prefs[Keys.REPEAT_MODE] ?: RepeatModeOption.OFF.name
        runCatching { RepeatModeOption.valueOf(raw) }.getOrDefault(RepeatModeOption.OFF)
    }

    val blurTapEffectFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.BLUR_TAP_EFFECT] ?: true
    }

    val onboardingCompletedFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.ONBOARDING_COMPLETED] ?: false
    }

    val customBlackArgbFlow: Flow<Int?> = context.dataStore.data.map { prefs ->
        prefs[Keys.CUSTOM_BLACK_ARGB]
    }

    val customWhiteArgbFlow: Flow<Int?> = context.dataStore.data.map { prefs ->
        prefs[Keys.CUSTOM_WHITE_ARGB]
    }

    val audioFxFlow: Flow<AudioFxConfig> = context.dataStore.data.map { prefs ->
        val enabled = prefs[Keys.FX_ENABLED] ?: true
        val preset = prefs[Keys.FX_PRESET]?.let { raw ->
            runCatching { AudioEqPreset.valueOf(raw) }.getOrNull()
        } ?: AudioEqPreset.NORMAL
        val parsedBands = prefs[Keys.FX_BANDS_CSV]?.split(",")
            ?.mapNotNull { it.trim().toIntOrNull() }
            ?.takeIf { it.size == 5 }
            ?: preset.defaultBands
        val bass = (prefs[Keys.FX_BASS_BOOST] ?: preset.defaultBass).coerceIn(0, 1000)
        val speed = (prefs[Keys.FX_SPEED] ?: 1.0f).coerceIn(0.6f, 2.0f)
        val pitch = (prefs[Keys.FX_PITCH] ?: 1.0f).coerceIn(0.6f, 1.6f)
        AudioFxConfig(
            enabled = enabled,
            preset = preset,
            bandLevelsMb = parsedBands,
            bassBoostStrength = bass,
            speed = speed,
            pitch = pitch
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE_CODE] = language.code }
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setOfflineModeOnly(enabled: Boolean) {
        context.dataStore.edit { it[Keys.OFFLINE_MODE_ONLY] = enabled }
    }

    suspend fun setAutoSaveOffline(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_SAVE_OFFLINE] = enabled }
    }

    suspend fun setAutoSyncFolders(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_SYNC_FOLDERS] = enabled }
    }

    suspend fun addWatchedFolder(folder: WatchedFolder) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.WATCHED_FOLDERS_JSON]?.takeIf { it.isNotBlank() }?.let {
                runCatching { json.decodeFromString<List<WatchedFolder>>(it) }.getOrDefault(emptyList())
            }.orEmpty()
            val updated = (current.filterNot { it.uri == folder.uri } + folder)
            prefs[Keys.WATCHED_FOLDERS_JSON] = json.encodeToString(updated)
        }
    }

    suspend fun removeWatchedFolder(uri: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.WATCHED_FOLDERS_JSON]?.takeIf { it.isNotBlank() }?.let {
                runCatching { json.decodeFromString<List<WatchedFolder>>(it) }.getOrDefault(emptyList())
            }.orEmpty()
            val updated = current.filterNot { it.uri == uri }
            prefs[Keys.WATCHED_FOLDERS_JSON] = json.encodeToString(updated)
        }
    }

    suspend fun setShuffleEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SHUFFLE_ENABLED] = enabled }
    }

    suspend fun setRepeatMode(mode: RepeatModeOption) {
        context.dataStore.edit { it[Keys.REPEAT_MODE] = mode.name }
    }

    suspend fun setBlurTapEffect(enabled: Boolean) {
        context.dataStore.edit { it[Keys.BLUR_TAP_EFFECT] = enabled }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun saveAudioFxConfig(config: AudioFxConfig) {
        context.dataStore.edit { prefs ->
            prefs[Keys.FX_ENABLED] = config.enabled
            prefs[Keys.FX_PRESET] = config.preset.name
            prefs[Keys.FX_BANDS_CSV] = config.bandLevelsMb.joinToString(",")
            prefs[Keys.FX_BASS_BOOST] = config.bassBoostStrength.coerceIn(0, 1000)
            prefs[Keys.FX_SPEED] = config.speed.coerceIn(0.6f, 2.0f)
            prefs[Keys.FX_PITCH] = config.pitch.coerceIn(0.6f, 1.6f)
        }
    }

    suspend fun setCustomBlackArgb(argb: Int?) {
        context.dataStore.edit { prefs ->
            if (argb == null) {
                prefs.remove(Keys.CUSTOM_BLACK_ARGB)
            } else {
                prefs[Keys.CUSTOM_BLACK_ARGB] = argb
            }
        }
    }

    suspend fun setCustomWhiteArgb(argb: Int?) {
        context.dataStore.edit { prefs ->
            if (argb == null) {
                prefs.remove(Keys.CUSTOM_WHITE_ARGB)
            } else {
                prefs[Keys.CUSTOM_WHITE_ARGB] = argb
            }
        }
    }

    suspend fun resetCustomBlackAndWhite() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.CUSTOM_BLACK_ARGB)
            prefs.remove(Keys.CUSTOM_WHITE_ARGB)
        }
    }
}
