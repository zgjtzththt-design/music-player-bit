package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val description: String = "",
    val pixelIconIndex: Int = 0,
    val colorIndex: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)
