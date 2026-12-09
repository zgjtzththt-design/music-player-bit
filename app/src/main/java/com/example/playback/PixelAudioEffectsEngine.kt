package com.example.playback

import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import com.example.data.model.AudioFxConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Attaches real Android Equalizer & BassBoost DSP effects to ExoPlayer's audioSessionId.
 * Safe no-op fallback if a device/emulator audio HAL rejects hardware effects.
 */
object PixelAudioEffectsEngine {

    private val _isSupported = MutableStateFlow(true)
    val isSupported: StateFlow<Boolean> = _isSupported.asStateFlow()

    private var currentSessionId: Int = 0
    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var latestConfig: AudioFxConfig = AudioFxConfig()

    @Synchronized
    fun attachToAudioSession(audioSessionId: Int) {
        if (audioSessionId <= 0) return
        if (audioSessionId == currentSessionId && equalizer != null) {
            applyConfig(latestConfig)
            return
        }
        release()
        currentSessionId = audioSessionId

        var anyAttached = false
        runCatching {
            val eq = Equalizer(0, audioSessionId)
            equalizer = eq
            anyAttached = true
        }
        runCatching {
            val bb = BassBoost(0, audioSessionId)
            bassBoost = bb
            anyAttached = true
        }
        _isSupported.value = anyAttached
        applyConfig(latestConfig)
    }

    @Synchronized
    fun applyConfig(config: AudioFxConfig) {
        latestConfig = config
        val eq = equalizer
        if (eq != null) {
            runCatching {
                eq.enabled = config.enabled
                val bandCount = eq.numberOfBands.toInt().coerceAtLeast(1)
                val range = eq.bandLevelRange
                val minLevel = range.getOrElse(0) { -1500 }
                val maxLevel = range.getOrElse(1) { 1500 }

                for (b in 0 until bandCount) {
                    val mappedIndex = if (bandCount <= 1) {
                        0
                    } else {
                        ((b.toFloat() / (bandCount - 1)) * (config.bandLevelsMb.lastIndex)).toInt()
                            .coerceIn(0, config.bandLevelsMb.lastIndex)
                    }
                    val targetMb = if (config.enabled) {
                        config.bandLevelsMb[mappedIndex].coerceIn(minLevel.toInt(), maxLevel.toInt())
                    } else {
                        0
                    }
                    eq.setBandLevel(b.toShort(), targetMb.toShort())
                }
            }
        }

        val bb = bassBoost
        if (bb != null) {
            runCatching {
                val active = config.enabled && config.bassBoostStrength > 0
                bb.enabled = active
                if (bb.strengthSupported) {
                    val strength = if (active) config.bassBoostStrength.coerceIn(0, 1000) else 0
                    bb.setStrength(strength.toShort())
                }
            }
        }
    }

    @Synchronized
    fun release() {
        runCatching { equalizer?.release() }
        runCatching { bassBoost?.release() }
        equalizer = null
        bassBoost = null
        currentSessionId = 0
    }
}
