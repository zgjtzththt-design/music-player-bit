package com.example.data.model

import com.example.data.local.PlaylistEntity
import com.example.data.local.TrackEntity
import kotlinx.serialization.Serializable

enum class TrackSourceType {
    BUNDLED,
    IMPORTED
}

enum class AppThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
    PURE_DARK
}

@Serializable
data class WatchedFolder(
    val uri: String,
    val displayName: String
)

enum class AppLanguage(
    val code: String,
    val nativeName: String,
    val isRtl: Boolean
) {
    ARABIC("ar", "العربية", true),
    ENGLISH("en", "English", false),
    FRENCH("fr", "Français", false),
    SPANISH("es", "Español", false);

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ARABIC
    }
}

enum class RepeatModeOption {
    OFF,
    ALL,
    ONE
}

enum class LibraryFilter {
    ALL,
    OFFLINE,
    IMPORTED,
    FAVORITES
}

data class PlaylistWithTracks(
    val playlist: PlaylistEntity,
    val tracks: List<TrackEntity>
) {
    val totalDurationMs: Long
        get() = tracks.sumOf { it.durationMs }

    val allOfflineReady: Boolean
        get() = tracks.isNotEmpty() && tracks.all { it.isOfflineAvailable }
}

enum class AudioEqPreset(
    val defaultBands: List<Int>,
    val defaultBass: Int
) {
    NORMAL(listOf(0, 0, 0, 0, 0), 0),
    ARCADE_8BIT(listOf(280, -120, 320, 480, 620), 260),
    BASS_BOOST(listOf(780, 520, 120, -60, 140), 750),
    NIGHT_LOFI(listOf(360, 260, 80, -280, -520), 380),
    VOCAL_POP(listOf(-180, 140, 540, 420, 180), 120),
    CUSTOM(listOf(0, 0, 0, 0, 0), 0)
}

data class AudioFxConfig(
    val enabled: Boolean = true,
    val preset: AudioEqPreset = AudioEqPreset.NORMAL,
    val bandLevelsMb: List<Int> = AudioEqPreset.NORMAL.defaultBands,
    val bassBoostStrength: Int = 0,
    val speed: Float = 1.0f,
    val pitch: Float = 1.0f
) {
    val isSpeedModified: Boolean
        get() = kotlin.math.abs(speed - 1.0f) > 0.02f || kotlin.math.abs(pitch - 1.0f) > 0.02f

    val isEqActive: Boolean
        get() = enabled && (preset != AudioEqPreset.NORMAL || bassBoostStrength > 20 || bandLevelsMb.any { kotlin.math.abs(it) > 20 })
}

