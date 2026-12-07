package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.ui.graphics.vector.ImageVector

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

val PlaylistPixelIcons: List<ImageVector> = listOf(
    Icons.Rounded.Folder,
    Icons.AutoMirrored.Rounded.QueueMusic,
    Icons.Rounded.LibraryMusic,
    Icons.Rounded.Album,
    Icons.Rounded.Headphones,
    Icons.Rounded.MusicNote
)

fun playlistIconForIndex(index: Int): ImageVector {
    return PlaylistPixelIcons[index.mod(PlaylistPixelIcons.size)]
}
