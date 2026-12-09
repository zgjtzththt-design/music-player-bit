package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color as AndroidColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import com.example.data.local.TrackEntity
import com.example.ui.theme.PixelColorPalette
import com.example.ui.theme.PixelTheme
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.max
import kotlin.math.sqrt

data class ExtractedCoverPalette(
    val primary: Color,
    val secondary: Color,
    val hasCoverArt: Boolean = false
)

internal fun extractCoverPaletteFromBitmap(bitmap: Bitmap): Pair<Color, Color>? {
    val width = bitmap.width
    val height = bitmap.height
    if (width <= 0 || height <= 0) return null

    val pixels = IntArray(width * height)
    bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

    class ColorBucket {
        var score: Float = 0f
        var count: Int = 0
        var sumR: Long = 0L
        var sumG: Long = 0L
        var sumB: Long = 0L
    }

    val buckets = HashMap<Int, ColorBucket>()
    val hsv = FloatArray(3)

    for (argb in pixels) {
        val alpha = (argb ushr 24) and 0xFF
        if (alpha < 128) continue

        val r = (argb ushr 16) and 0xFF
        val g = (argb ushr 8) and 0xFF
        val b = argb and 0xFF

        AndroidColor.RGBToHSV(r, g, b, hsv)
        val sat = hsv[1]
        val value = hsv[2]

        val weight = when {
            value < 0.12f -> 0.15f
            value > 0.94f && sat < 0.14f -> 0.18f
            sat >= 0.35f -> 1.4f + sat * 3.0f
            sat >= 0.15f -> 1.0f + sat * 1.5f
            else -> 0.45f
        }

        val key = ((r shr 4) shl 8) or ((g shr 4) shl 4) or (b shr 4)
        val bucket = buckets.getOrPut(key) { ColorBucket() }
        bucket.score += weight
        bucket.count += 1
        bucket.sumR += r
        bucket.sumG += g
        bucket.sumB += b
    }

    if (buckets.isEmpty()) return null

    val sorted = buckets.values.sortedByDescending { it.score }
    val primaryBucket = sorted.first()
    val pR = (primaryBucket.sumR / primaryBucket.count).toInt().coerceIn(0, 255)
    val pG = (primaryBucket.sumG / primaryBucket.count).toInt().coerceIn(0, 255)
    val pB = (primaryBucket.sumB / primaryBucket.count).toInt().coerceIn(0, 255)
    val primaryColor = Color(red = pR, green = pG, blue = pB)

    fun colorDistance(b1R: Int, b1G: Int, b1B: Int, bucket: ColorBucket): Float {
        val r = (bucket.sumR / bucket.count).toInt()
        val g = (bucket.sumG / bucket.count).toInt()
        val b = (bucket.sumB / bucket.count).toInt()
        val dr = (b1R - r).toFloat()
        val dg = (b1G - g).toFloat()
        val db = (b1B - b).toFloat()
        return sqrt(dr * dr + dg * dg + db * db)
    }

    val distinctBucket = sorted.drop(1).firstOrNull { colorDistance(pR, pG, pB, it) >= 85f }
        ?: sorted.drop(1).firstOrNull { colorDistance(pR, pG, pB, it) >= 42f }

    val secondaryColor = if (distinctBucket != null) {
        val sR = (distinctBucket.sumR / distinctBucket.count).toInt().coerceIn(0, 255)
        val sG = (distinctBucket.sumG / distinctBucket.count).toInt().coerceIn(0, 255)
        val sB = (distinctBucket.sumB / distinctBucket.count).toInt().coerceIn(0, 255)
        Color(red = sR, green = sG, blue = sB)
    } else {
        AndroidColor.RGBToHSV(pR, pG, pB, hsv)
        hsv[0] = (hsv[0] + 34f) % 360f
        hsv[1] = (hsv[1] * 0.85f).coerceIn(0.25f, 0.9f)
        hsv[2] = if (hsv[2] > 0.6f) hsv[2] * 0.8f else (hsv[2] + 0.22f).coerceAtMost(0.92f)
        Color(AndroidColor.HSVToColor(hsv))
    }

    return primaryColor to secondaryColor
}

internal fun adaptColorForAmbientSurface(color: Color, isDark: Boolean): Color {
    val hsv = FloatArray(3)
    AndroidColor.colorToHSV(color.toArgb(), hsv)
    if (isDark) {
        hsv[1] = hsv[1].coerceIn(0.28f, 0.88f)
        hsv[2] = hsv[2].coerceIn(0.42f, 0.78f)
    } else {
        hsv[1] = hsv[1].coerceIn(0.24f, 0.85f)
        hsv[2] = hsv[2].coerceIn(0.58f, 0.92f)
    }
    return Color(AndroidColor.HSVToColor(hsv))
}

private fun fallbackTrackPalette(
    track: TrackEntity?,
    colors: PixelColorPalette
): ExtractedCoverPalette {
    if (colors.isPureDark) {
        return ExtractedCoverPalette(
            primary = colors.pureBlack,
            secondary = colors.pureWhite,
            hasCoverArt = false
        )
    }
    val accents = colors.accentColors.ifEmpty { listOf(colors.cyan, colors.coral) }
    val idx = (track?.accentColorIndex ?: 0).mod(accents.size)
    val nextIdx = (idx + 1).mod(accents.size)
    return ExtractedCoverPalette(
        primary = accents[idx],
        secondary = accents[nextIdx],
        hasCoverArt = false
    )
}

private fun decodeSampledBitmapFromFile(file: File, maxDim: Int = 48): Bitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.absolutePath, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

    var sampleSize = 1
    while (max(bounds.outWidth / sampleSize, bounds.outHeight / sampleSize) > maxDim * 2) {
        sampleSize *= 2
    }
    val opts = BitmapFactory.Options().apply {
        inSampleSize = sampleSize
        inPreferredConfig = Bitmap.Config.ARGB_8888
    }
    return BitmapFactory.decodeFile(file.absolutePath, opts)
}

@Composable
fun rememberTrackCoverPalette(track: TrackEntity?): ExtractedCoverPalette {
    val colors = PixelTheme.colors
    val context = LocalContext.current
    val initialFallback = fallbackTrackPalette(track, colors)

    val palette by produceState(
        initialValue = initialFallback,
        key1 = track?.id,
        key2 = track?.coverArtPath,
        key3 = "${track?.bundledCoverResName}_${track?.accentColorIndex}_${colors.isDark}_${colors.isPureDark}_${colors.pureBlack}_${colors.pureWhite}"
    ) {
        if (colors.isPureDark) {
            value = ExtractedCoverPalette(colors.pureBlack, colors.pureWhite, hasCoverArt = false)
            return@produceState
        }

        val extracted = withContext(Dispatchers.IO) {
            val coverPath = track?.coverArtPath
            val bitmap: Bitmap? = when {
                !coverPath.isNullOrBlank() -> {
                    val file = File(coverPath)
                    if (file.exists()) decodeSampledBitmapFromFile(file) else null
                }
                else -> {
                    val bundledId = resolveBundledCoverDrawable(track?.bundledCoverResName)
                    if (bundledId != null) {
                        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                        BitmapFactory.decodeResource(context.resources, bundledId, bounds)
                        var sampleSize = 1
                        while (max(bounds.outWidth / sampleSize, bounds.outHeight / sampleSize) > 96) {
                            sampleSize *= 2
                        }
                        val opts = BitmapFactory.Options().apply {
                            inSampleSize = sampleSize
                            inPreferredConfig = Bitmap.Config.ARGB_8888
                        }
                        BitmapFactory.decodeResource(context.resources, bundledId, opts)
                    } else {
                        null
                    }
                }
            }
            try {
                bitmap?.let { extractCoverPaletteFromBitmap(it) }
            } finally {
                bitmap?.recycle()
            }
        }

        value = if (extracted != null) {
            ExtractedCoverPalette(
                primary = adaptColorForAmbientSurface(extracted.first, colors.isDark),
                secondary = adaptColorForAmbientSurface(extracted.second, colors.isDark),
                hasCoverArt = true
            )
        } else {
            fallbackTrackPalette(track, colors)
        }
    }

    return palette
}
