package com.example.playback

import android.os.SystemClock
import androidx.annotation.OptIn
import androidx.compose.runtime.Immutable
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.audio.TeeAudioProcessor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

@Immutable
data class AudioSpectrumState(
    val bands: List<Float> = List(12) { 0f },
    val bass: Float = 0f,
    val mid: Float = 0f,
    val treble: Float = 0f,
    val energy: Float = 0f,
    val beatPulse: Float = 0f
)

@OptIn(UnstableApi::class)
object AudioSpectrumAnalyzer {

    private const val FFT_SIZE = 512
    private const val BAND_COUNT = 12
    private const val UPDATE_INTERVAL_MS = 32L

    private val _spectrum = MutableStateFlow(AudioSpectrumState())
    val spectrum: StateFlow<AudioSpectrumState> = _spectrum.asStateFlow()

    // Pre-allocated buffers touched only by ExoPlayer's audio rendering thread
    private val sampleRing = FloatArray(FFT_SIZE)
    private var ringCursor = 0
    private var sampleRateHz = 44100
    private var channelCount = 2
    private var encoding = C.ENCODING_PCM_16BIT

    private val hannWindow = FloatArray(FFT_SIZE) { i ->
        (0.5 * (1.0 - cos(2.0 * PI * i / (FFT_SIZE - 1)))).toFloat()
    }
    private val fftReal = FloatArray(FFT_SIZE)
    private val fftImag = FloatArray(FFT_SIZE)
    private val magnitudes = FloatArray(FFT_SIZE / 2)
    private val smoothedBands = FloatArray(BAND_COUNT)
    private var smoothedBass = 0f
    private var smoothedMid = 0f
    private var smoothedTreble = 0f
    private var smoothedEnergy = 0f
    private var runningBassAvg = 0.08f
    private var beatPulse = 0f
    private var lastUpdateMs = 0L

    // Perceptual logarithmic frequency band edges in Hz (sub-bass -> upper treble)
    private val bandEdgesHz = floatArrayOf(
        40f, 80f, 140f, 230f, 380f, 620f,
        1000f, 1600f, 2600f, 4200f, 7000f, 11500f, 17500f
    )

    val bufferSink: TeeAudioProcessor.AudioBufferSink = object : TeeAudioProcessor.AudioBufferSink {
        override fun flush(sampleRateHz: Int, channelCount: Int, encoding: Int) {
            this@AudioSpectrumAnalyzer.sampleRateHz = sampleRateHz.coerceAtLeast(8000)
            this@AudioSpectrumAnalyzer.channelCount = channelCount.coerceAtLeast(1)
            this@AudioSpectrumAnalyzer.encoding = encoding
            ringCursor = 0
        }

        override fun handleBuffer(buffer: ByteBuffer) {
            if (!buffer.hasRemaining()) return
            val ro = buffer.asReadOnlyBuffer().order(ByteOrder.LITTLE_ENDIAN)
            val ch = channelCount.coerceAtLeast(1)

            when (encoding) {
                C.ENCODING_PCM_16BIT -> {
                    val bytesPerFrame = ch * 2
                    val totalFrames = ro.remaining() / bytesPerFrame
                    val step = if (totalFrames > FFT_SIZE) max(1, totalFrames / FFT_SIZE) else 1
                    var frameIdx = 0
                    while (ro.remaining() >= bytesPerFrame) {
                        var monoSum = 0f
                        for (c in 0 until ch) {
                            monoSum += ro.short.toFloat() / 32768f
                        }
                        if (frameIdx % step == 0) {
                            sampleRing[ringCursor] = (monoSum / ch).coerceIn(-1f, 1f)
                            ringCursor = (ringCursor + 1) % FFT_SIZE
                        }
                        frameIdx++
                    }
                }

                C.ENCODING_PCM_FLOAT -> {
                    val bytesPerFrame = ch * 4
                    val totalFrames = ro.remaining() / bytesPerFrame
                    val step = if (totalFrames > FFT_SIZE) max(1, totalFrames / FFT_SIZE) else 1
                    var frameIdx = 0
                    while (ro.remaining() >= bytesPerFrame) {
                        var monoSum = 0f
                        for (c in 0 until ch) {
                            monoSum += ro.float
                        }
                        if (frameIdx % step == 0) {
                            val v = monoSum / ch
                            sampleRing[ringCursor] = if (v.isFinite()) v.coerceIn(-1f, 1f) else 0f
                            ringCursor = (ringCursor + 1) % FFT_SIZE
                        }
                        frameIdx++
                    }
                }

                else -> return
            }

            val now = SystemClock.elapsedRealtime()
            if (now - lastUpdateMs >= UPDATE_INTERVAL_MS) {
                lastUpdateMs = now
                computeAndPublishSpectrum()
            }
        }
    }

    fun clear() {
        smoothedBands.fill(0f)
        smoothedBass = 0f
        smoothedMid = 0f
        smoothedTreble = 0f
        smoothedEnergy = 0f
        beatPulse = 0f
        _spectrum.value = AudioSpectrumState()
    }

    private fun computeAndPublishSpectrum() {
        var rmsAcc = 0f
        for (i in 0 until FFT_SIZE) {
            val s = sampleRing[(ringCursor + i) % FFT_SIZE]
            rmsAcc += s * s
            fftReal[i] = s * hannWindow[i]
            fftImag[i] = 0f
        }
        val rms = sqrt(rmsAcc / FFT_SIZE).coerceIn(0f, 1f)

        performFft(fftReal, fftImag)

        val halfN = FFT_SIZE / 2
        for (bin in 1 until halfN) {
            val re = fftReal[bin]
            val im = fftImag[bin]
            magnitudes[bin] = sqrt(re * re + im * im) / (FFT_SIZE / 4f)
        }

        val nyquist = sampleRateHz / 2f
        val binHz = nyquist / halfN

        val publishedBands = ArrayList<Float>(BAND_COUNT)
        for (b in 0 until BAND_COUNT) {
            val lowHz = bandEdgesHz[b]
            val highHz = min(nyquist, bandEdgesHz[b + 1])
            val startBin = max(1, (lowHz / binHz).toInt())
            val endBin = max(startBin, min(halfN - 1, (highHz / binHz).toInt()))

            var peakMag = 0f
            var sumMag = 0f
            var count = 0
            for (bin in startBin..endBin) {
                val m = magnitudes[bin]
                if (m > peakMag) peakMag = m
                sumMag += m
                count++
            }
            val avgMag = if (count > 0) sumMag / count else 0f
            val combined = peakMag * 0.6f + avgMag * 0.4f

            // Gentle spectral tilt boost for higher frequencies + perceptual log scaling
            val freqBoost = 1f + b * 0.22f
            val scaled = (ln(1f + combined * 12f * freqBoost) / 2.6f).coerceIn(0f, 1f)

            val prev = smoothedBands[b]
            val next = if (scaled > prev) {
                prev + (scaled - prev) * 0.68f
            } else {
                prev * 0.80f + scaled * 0.20f
            }
            smoothedBands[b] = next
            publishedBands.add(next)
        }

        val rawBass = ((smoothedBands[0] + smoothedBands[1] + smoothedBands[2]) / 3f).coerceIn(0f, 1f)
        val rawMid = ((smoothedBands[3] + smoothedBands[4] + smoothedBands[5] + smoothedBands[6] + smoothedBands[7]) / 5f).coerceIn(0f, 1f)
        val rawTreble = ((smoothedBands[8] + smoothedBands[9] + smoothedBands[10] + smoothedBands[11]) / 4f).coerceIn(0f, 1f)
        val rawEnergy = (ln(1f + rms * 8f) / 2.0f).coerceIn(0f, 1f)

        smoothedBass = smoothedBass * 0.45f + rawBass * 0.55f
        smoothedMid = smoothedMid * 0.45f + rawMid * 0.55f
        smoothedTreble = smoothedTreble * 0.45f + rawTreble * 0.55f
        smoothedEnergy = smoothedEnergy * 0.50f + rawEnergy * 0.50f

        runningBassAvg = runningBassAvg * 0.90f + rawBass * 0.10f
        if (rawBass > runningBassAvg * 1.28f && rawBass > 0.22f) {
            beatPulse = max(beatPulse, ((rawBass - runningBassAvg) * 2.4f).coerceIn(0.35f, 1f))
        } else {
            beatPulse *= 0.78f
        }

        _spectrum.value = AudioSpectrumState(
            bands = publishedBands,
            bass = smoothedBass,
            mid = smoothedMid,
            treble = smoothedTreble,
            energy = smoothedEnergy,
            beatPulse = beatPulse.coerceIn(0f, 1f)
        )
    }

    private fun performFft(real: FloatArray, imag: FloatArray) {
        val n = real.size
        var j = 0
        for (i in 1 until n) {
            var bit = n shr 1
            while (j and bit != 0) {
                j = j xor bit
                bit = bit shr 1
            }
            j = j xor bit
            if (i < j) {
                val tr = real[i]
                real[i] = real[j]
                real[j] = tr
                val ti = imag[i]
                imag[i] = imag[j]
                imag[j] = ti
            }
        }

        var len = 2
        while (len <= n) {
            val ang = (-2.0 * PI / len)
            val wLenCos = cos(ang).toFloat()
            val wLenSin = sin(ang).toFloat()
            var i = 0
            while (i < n) {
                var wCos = 1f
                var wSin = 0f
                val halfLen = len shr 1
                for (k in 0 until halfLen) {
                    val uRe = real[i + k]
                    val uIm = imag[i + k]
                    val idx2 = i + k + halfLen
                    val vRe = real[idx2] * wCos - imag[idx2] * wSin
                    val vIm = real[idx2] * wSin + imag[idx2] * wCos

                    real[i + k] = uRe + vRe
                    imag[i + k] = uIm + vIm
                    real[idx2] = uRe - vRe
                    imag[idx2] = uIm - vIm

                    val nextWCos = wCos * wLenCos - wSin * wLenSin
                    wSin = wCos * wLenSin + wSin * wLenCos
                    wCos = nextWCos
                }
                i += len
            }
            len = len shl 1
        }
    }
}
