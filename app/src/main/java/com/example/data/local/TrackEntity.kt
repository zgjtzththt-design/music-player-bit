package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.TrackSourceType

@Entity(tableName = "tracks")
data class TrackEntity(
    @PrimaryKey val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val sourceType: TrackSourceType,
    val sourceUri: String,
    val offlineFilePath: String? = null,
    val isOfflineAvailable: Boolean = false,
    val fileSizeBytes: Long = 0L,
    val coverArtPath: String? = null,
    val bundledCoverResName: String? = null,
    val accentColorIndex: Int = 0,
    val isFavorite: Boolean = false,
    val addedAt: Long = System.currentTimeMillis()
)
