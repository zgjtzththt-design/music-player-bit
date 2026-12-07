package com.example.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.example.data.model.TrackSourceType

class PixelBeatTypeConverters {
    @TypeConverter
    fun fromSourceType(value: TrackSourceType): String = value.name

    @TypeConverter
    fun toSourceType(value: String): TrackSourceType =
        runCatching { TrackSourceType.valueOf(value) }.getOrDefault(TrackSourceType.BUNDLED)
}

@Database(
    entities = [
        TrackEntity::class,
        PlaylistEntity::class,
        PlaylistTrackCrossRef::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(PixelBeatTypeConverters::class)
abstract class PixelBeatDatabase : RoomDatabase() {
    abstract fun musicDao(): MusicDao
}
