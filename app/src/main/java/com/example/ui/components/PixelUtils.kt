package com.example.ui.components

import androidx.annotation.DrawableRes

fun formatDurationMs(ms: Long): String {
    val totalSeconds = (ms.coerceAtLeast(0L) / 1000L).toInt()
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%02d:%02d".format(minutes, seconds)
}

fun formatFileSize(bytes: Long): String {
    if (bytes <= 0L) return "0 KB"
    val kb = bytes / 1024.0
    if (kb < 1024.0) return "%.0f KB".format(kb)
    val mb = kb / 1024.0
    return "%.1f MB".format(mb)
}

@DrawableRes
fun resolveBundledCoverDrawable(resName: String?): Int? {
    // Default tracks use clean neutral standard cover art rather than colorful cartoon illustrations
    return null
}

val PlaylistPixelIcons: List<PixelIconType> = listOf(
    PixelIconType.FOLDER,
    PixelIconType.QUEUE,
    PixelIconType.LIBRARY,
    PixelIconType.ALBUM,
    PixelIconType.HEADPHONES,
    PixelIconType.MUSIC_NOTE
)

fun playlistIconForIndex(index: Int): PixelIconType {
    return PlaylistPixelIcons[index.mod(PlaylistPixelIcons.size)]
}
