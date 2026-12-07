package com.example.data.repository

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.local.MusicDao
import com.example.data.local.PlaylistEntity
import com.example.data.local.PlaylistTrackCrossRef
import com.example.data.local.TrackEntity
import com.example.data.model.PlaylistWithTracks
import com.example.data.model.TrackSourceType
import com.example.data.model.WatchedFolder
import com.example.data.offline.OfflineFileManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext
import java.util.UUID

class MusicRepository(
    private val context: Context,
    private val dao: MusicDao,
    private val offlineFileManager: OfflineFileManager
) {
    val allTracks: Flow<List<TrackEntity>> = dao.observeAllTracks()

    val playlistsWithTracks: Flow<List<PlaylistWithTracks>> = combine(
        dao.observeAllPlaylists(),
        dao.observeAllCrossRefs(),
        dao.observeAllTracks()
    ) { playlists, crossRefs, tracks ->
        val trackMap = tracks.associateBy { it.id }
        val refsByPlaylist = crossRefs.groupBy { it.playlistId }
        playlists.map { playlist ->
            val orderedTracks = refsByPlaylist[playlist.id]
                .orEmpty()
                .sortedBy { it.position }
                .mapNotNull { trackMap[it.trackId] }
            PlaylistWithTracks(playlist = playlist, tracks = orderedTracks)
        }
    }

    suspend fun seedInitialLibraryIfNeeded() = withContext(Dispatchers.IO) {
        if (dao.getTrackCount() == 0) {
            val pkg = context.packageName
            val now = System.currentTimeMillis()
            val bundledTracks = listOf(
                TrackEntity(
                    id = "bundled_sunny_arcade",
                    title = "Sunny Arcade Hop",
                    artist = "PixelBand 8-Bit",
                    album = "Arcade Classics Vol. 1",
                    durationMs = 22_500L,
                    sourceType = TrackSourceType.BUNDLED,
                    sourceUri = "android.resource://$pkg/raw/track_sunny_arcade",
                    isOfflineAvailable = true,
                    fileSizeBytes = 992_000L,
                    bundledCoverResName = null,
                    accentColorIndex = 0,
                    isFavorite = true,
                    addedAt = now - 5000L
                ),
                TrackEntity(
                    id = "bundled_coral_breeze",
                    title = "Coral Breeze",
                    artist = "ChipWave Studio",
                    album = "Summer Pixels",
                    durationMs = 25_700L,
                    sourceType = TrackSourceType.BUNDLED,
                    sourceUri = "android.resource://$pkg/raw/track_coral_breeze",
                    isOfflineAvailable = true,
                    fileSizeBytes = 1_133_000L,
                    bundledCoverResName = null,
                    accentColorIndex = 1,
                    isFavorite = false,
                    addedAt = now - 4000L
                ),
                TrackEntity(
                    id = "bundled_cloud_castle",
                    title = "Cloud Castle Lullaby",
                    artist = "SkyBit Ensemble",
                    album = "Fluffy Horizons",
                    durationMs = 30_000L,
                    sourceType = TrackSourceType.BUNDLED,
                    sourceUri = "android.resource://$pkg/raw/track_cloud_castle",
                    isOfflineAvailable = true,
                    fileSizeBytes = 1_323_000L,
                    bundledCoverResName = null,
                    accentColorIndex = 2,
                    isFavorite = true,
                    addedAt = now - 3000L
                ),
                TrackEntity(
                    id = "bundled_neon_dash",
                    title = "Pixel Dash 8-Bit",
                    artist = "Turbo Cartridge",
                    album = "Boss Rush OST",
                    durationMs = 20_900L,
                    sourceType = TrackSourceType.BUNDLED,
                    sourceUri = "android.resource://$pkg/raw/track_neon_dash",
                    isOfflineAvailable = true,
                    fileSizeBytes = 921_000L,
                    bundledCoverResName = null,
                    accentColorIndex = 3,
                    isFavorite = false,
                    addedAt = now - 2000L
                ),
                TrackEntity(
                    id = "bundled_starlight_cassette",
                    title = "Starlight Cassette",
                    artist = "TapeBoy Retro",
                    album = "Pocket Vault",
                    durationMs = 28_800L,
                    sourceType = TrackSourceType.BUNDLED,
                    sourceUri = "android.resource://$pkg/raw/track_starlight_cassette",
                    isOfflineAvailable = true,
                    fileSizeBytes = 1_270_000L,
                    bundledCoverResName = null,
                    accentColorIndex = 4,
                    isFavorite = false,
                    addedAt = now - 1000L
                )
            )
            dao.insertTracks(bundledTracks)

            if (dao.getPlaylistCount() == 0) {
                val p1 = dao.insertPlaylist(
                    PlaylistEntity(
                        name = "Arcade Boost",
                        description = "Upbeat 8-bit chiptunes",
                        pixelIconIndex = 0,
                        colorIndex = 0,
                        createdAt = now - 2000L
                    )
                )
                val p2 = dao.insertPlaylist(
                    PlaylistEntity(
                        name = "Cloud Chill",
                        description = "Cozy retro pocket melodies",
                        pixelIconIndex = 1,
                        colorIndex = 1,
                        createdAt = now - 1000L
                    )
                )
                dao.replacePlaylistTrackCrossRefs(
                    listOf(
                        PlaylistTrackCrossRef(p1, "bundled_sunny_arcade", 0),
                        PlaylistTrackCrossRef(p1, "bundled_neon_dash", 1),
                        PlaylistTrackCrossRef(p1, "bundled_coral_breeze", 2),
                        PlaylistTrackCrossRef(p2, "bundled_cloud_castle", 0),
                        PlaylistTrackCrossRef(p2, "bundled_starlight_cassette", 1)
                    )
                )
            }
        }
    }

    suspend fun importAudioUris(uris: List<Uri>, autoCacheOffline: Boolean): Int =
        withContext(Dispatchers.IO) {
            var importedCount = 0
            val existingUris = dao.getAllTracksOnce().map { it.sourceUri }.toSet()

            for (uri in uris) {
                val uriString = uri.toString()
                if (uriString in existingUris) continue

                runCatching {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                }

                val trackId = "imp_${UUID.randomUUID().toString().take(12)}"
                val meta = offlineFileManager.extractMetadata(uri, trackId)

                var offlinePath: String? = null
                var offlineBytes = meta.fileSizeBytes
                var isOffline = false

                if (autoCacheOffline) {
                    val cached = offlineFileManager.cacheUriToOfflineFile(uri, trackId)
                    if (cached != null) {
                        offlinePath = cached.first
                        offlineBytes = cached.second
                        isOffline = true
                    }
                }

                val entity = TrackEntity(
                    id = trackId,
                    title = meta.title,
                    artist = meta.artist,
                    album = meta.album,
                    durationMs = meta.durationMs,
                    sourceType = TrackSourceType.IMPORTED,
                    sourceUri = uriString,
                    offlineFilePath = offlinePath,
                    isOfflineAvailable = isOffline,
                    fileSizeBytes = offlineBytes,
                    coverArtPath = meta.coverArtPath,
                    bundledCoverResName = null,
                    accentColorIndex = (importedCount + 1) % 5,
                    isFavorite = false,
                    addedAt = System.currentTimeMillis()
                )
                dao.insertTrack(entity)
                importedCount++
            }
            importedCount
        }

    suspend fun takeFolderPersistablePermissionAndName(treeUri: Uri): WatchedFolder {
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                treeUri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
        val displayName = offlineFileManager.resolveTreeDisplayName(treeUri)
        return WatchedFolder(uri = treeUri.toString(), displayName = displayName)
    }

    suspend fun syncWatchedFolders(folders: List<WatchedFolder>, autoCacheOffline: Boolean): Int =
        withContext(Dispatchers.IO) {
            if (folders.isEmpty()) return@withContext 0
            val discoveredUris = mutableListOf<Uri>()
            for (folder in folders) {
                val treeUri = runCatching { Uri.parse(folder.uri) }.getOrNull() ?: continue
                discoveredUris.addAll(offlineFileManager.scanAudioUrisFromTree(treeUri))
            }
            if (discoveredUris.isEmpty()) return@withContext 0
            importAudioUris(discoveredUris.distinctBy { it.toString() }, autoCacheOffline)
        }

    suspend fun saveTrackOffline(trackId: String): Boolean = withContext(Dispatchers.IO) {
        val track = dao.getTrackById(trackId) ?: return@withContext false
        if (track.sourceType == TrackSourceType.BUNDLED) return@withContext true
        if (track.isOfflineAvailable && !track.offlineFilePath.isNullOrBlank()) return@withContext true

        val uri = Uri.parse(track.sourceUri)
        val cached = offlineFileManager.cacheUriToOfflineFile(uri, track.id) ?: return@withContext false
        dao.updateTrack(
            track.copy(
                offlineFilePath = cached.first,
                fileSizeBytes = cached.second,
                isOfflineAvailable = true
            )
        )
        true
    }

    suspend fun removeTrackFromOfflineCache(trackId: String): Boolean = withContext(Dispatchers.IO) {
        val track = dao.getTrackById(trackId) ?: return@withContext false
        if (track.sourceType == TrackSourceType.BUNDLED) return@withContext false

        offlineFileManager.deleteOfflineFile(track.offlineFilePath)
        dao.updateTrack(
            track.copy(
                offlineFilePath = null,
                isOfflineAvailable = false
            )
        )
        true
    }

    suspend fun savePlaylistOffline(playlistId: Long): Int = withContext(Dispatchers.IO) {
        val refs = dao.getCrossRefsForPlaylistOnce(playlistId)
        var savedCount = 0
        for (ref in refs) {
            if (saveTrackOffline(ref.trackId)) {
                savedCount++
            }
        }
        savedCount
    }

    suspend fun clearImportedOfflineCache() = withContext(Dispatchers.IO) {
        offlineFileManager.clearAllOfflineTracks()
        val tracks = dao.getAllTracksOnce()
        tracks.filter { it.sourceType == TrackSourceType.IMPORTED && it.isOfflineAvailable }.forEach {
            dao.updateTrack(it.copy(offlineFilePath = null, isOfflineAvailable = false))
        }
    }

    suspend fun getOfflineUsedBytes(): Long = withContext(Dispatchers.IO) {
        offlineFileManager.calculateTotalOfflineBytes()
    }

    suspend fun toggleFavorite(trackId: String) {
        dao.toggleFavorite(trackId)
    }

    suspend fun deleteImportedTrack(trackId: String) = withContext(Dispatchers.IO) {
        val track = dao.getTrackById(trackId) ?: return@withContext
        if (track.sourceType == TrackSourceType.IMPORTED) {
            offlineFileManager.deleteOfflineFile(track.offlineFilePath)
            offlineFileManager.deleteCoverArt(track.coverArtPath)
            dao.deleteTrackById(trackId)
        }
    }

    suspend fun createPlaylist(
        name: String,
        description: String,
        pixelIconIndex: Int,
        colorIndex: Int
    ): Long {
        return dao.insertPlaylist(
            PlaylistEntity(
                name = name.trim(),
                description = description.trim(),
                pixelIconIndex = pixelIconIndex,
                colorIndex = colorIndex
            )
        )
    }

    suspend fun updatePlaylist(playlist: PlaylistEntity) {
        dao.updatePlaylist(playlist.copy(name = playlist.name.trim(), description = playlist.description.trim()))
    }

    suspend fun deletePlaylist(playlistId: Long) {
        dao.deletePlaylistById(playlistId)
    }

    suspend fun addTrackToPlaylist(playlistId: Long, trackId: String) {
        val existing = dao.getCrossRefsForPlaylistOnce(playlistId)
        if (existing.any { it.trackId == trackId }) return
        val maxPos = dao.getMaxPositionForPlaylist(playlistId)
        dao.insertPlaylistTrackCrossRef(
            PlaylistTrackCrossRef(
                playlistId = playlistId,
                trackId = trackId,
                position = maxPos + 1
            )
        )
    }

    suspend fun removeTrackFromPlaylist(playlistId: Long, trackId: String) {
        dao.removeTrackFromPlaylist(playlistId, trackId)
        val remaining = dao.getCrossRefsForPlaylistOnce(playlistId)
        val reindexed = remaining.mapIndexed { idx, ref -> ref.copy(position = idx) }
        if (reindexed.isNotEmpty()) {
            dao.replacePlaylistTrackCrossRefs(reindexed)
        }
    }

    suspend fun moveTrackInPlaylist(playlistId: Long, fromIndex: Int, toIndex: Int) {
        val refs = dao.getCrossRefsForPlaylistOnce(playlistId).toMutableList()
        if (fromIndex !in refs.indices || toIndex !in refs.indices || fromIndex == toIndex) return
        val item = refs.removeAt(fromIndex)
        refs.add(toIndex, item)
        val reindexed = refs.mapIndexed { index, ref -> ref.copy(position = index) }
        dao.replacePlaylistTrackCrossRefs(reindexed)
    }

    suspend fun saveYouTubeTrack(
        song: YouTubeSong,
        streamUrl: String,
        downloadOffline: Boolean
    ): TrackEntity = withContext(Dispatchers.IO) {
        val videoId = YouTubeMusicRepository.extractVideoId(song.url)
        val trackId = if (videoId != null) "yt_$videoId" else "yt_${song.url.hashCode().toString().replace("-", "n")}"
        val existing = dao.getTrackById(trackId)
        if (existing != null &&
            existing.isOfflineAvailable &&
            !existing.offlineFilePath.isNullOrBlank() &&
            java.io.File(existing.offlineFilePath).exists()
        ) {
            return@withContext existing
        }

        val localCover = offlineFileManager.downloadCoverArtFromUrl(song.thumbnailUrl, trackId)
        var offlinePath: String? = existing?.offlineFilePath?.takeIf { java.io.File(it).exists() }
        var offlineBytes = if (offlinePath != null) java.io.File(offlinePath).length() else 0L
        var isOffline = offlinePath != null

        if (downloadOffline && !isOffline) {
            val cached = offlineFileManager.downloadUrlToOfflineFile(streamUrl, trackId)
            if (cached != null) {
                offlinePath = cached.first
                offlineBytes = cached.second
                isOffline = true
            }
        }

        val entity = TrackEntity(
            id = trackId,
            title = song.title,
            artist = song.uploader,
            album = "YouTube",
            durationMs = song.duration * 1000L,
            sourceType = TrackSourceType.IMPORTED,
            sourceUri = streamUrl,
            offlineFilePath = offlinePath,
            isOfflineAvailable = isOffline,
            fileSizeBytes = offlineBytes,
            coverArtPath = localCover ?: song.thumbnailUrl,
            bundledCoverResName = null,
            accentColorIndex = (song.url.hashCode().mod(5) + 5) % 5,
            isFavorite = existing?.isFavorite ?: false,
            addedAt = existing?.addedAt ?: System.currentTimeMillis()
        )
        dao.insertTrack(entity)
        entity
    }

    private val youtubeRepository by lazy { YouTubeMusicRepository() }

    suspend fun searchSongs(query: String): List<YouTubeSong> =
        youtubeRepository.searchSongs(query)

    suspend fun getAudioStreamUrl(videoUrl: String): String? =
        youtubeRepository.getAudioStreamUrl(videoUrl)
}
