package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.annotation.StringRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.PixelBeatApp
import com.example.R
import com.example.data.local.PlaylistEntity
import com.example.data.local.TrackEntity
import com.example.data.model.AppLanguage
import com.example.data.model.AppThemeMode
import com.example.data.model.LibraryFilter
import com.example.data.model.PlaylistWithTracks
import com.example.data.model.RepeatModeOption
import com.example.data.model.TrackSourceType
import com.example.data.model.WatchedFolder
import com.example.data.repository.YouTubeMusicRepository
import com.example.data.repository.YouTubeSong
import com.example.playback.PlaybackUiState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

data class UiMessageEvent(
    @StringRes val resId: Int,
    val formatArg: String? = null,
    val formatInt: Int? = null
)

data class MainUiState(
    val allTracks: List<TrackEntity> = emptyList(),
    val visibleTracks: List<TrackEntity> = emptyList(),
    val filteredLibraryTracks: List<TrackEntity> = emptyList(),
    val playlists: List<PlaylistWithTracks> = emptyList(),
    val playback: PlaybackUiState = PlaybackUiState(),
    val currentTrack: TrackEntity? = null,
    val queueTracks: List<TrackEntity> = emptyList(),
    val language: AppLanguage = AppLanguage.ARABIC,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val offlineModeOnly: Boolean = false,
    val autoSaveOffline: Boolean = true,
    val autoSyncFolders: Boolean = true,
    val watchedFolders: List<WatchedFolder> = emptyList(),
    val offlineUsedBytes: Long = 0L,
    val searchQuery: String = "",
    val libraryFilter: LibraryFilter = LibraryFilter.ALL,
    val isImporting: Boolean = false,
    val isSyncingFolders: Boolean = false
) {
    val offlineReadyCount: Int
        get() = allTracks.count { it.isOfflineAvailable }
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as PixelBeatApp
    private val repository = app.container.musicRepository
    private val prefs = app.container.preferencesManager
    private val playbackManager = app.container.playbackControllerManager

    private val searchQueryFlow = MutableStateFlow("")
    private val libraryFilterFlow = MutableStateFlow(LibraryFilter.ALL)
    private val isImportingFlow = MutableStateFlow(false)
    private val isSyncingFoldersFlow = MutableStateFlow(false)
    private val offlineBytesFlow = MutableStateFlow(0L)
    private val transientTracksFlow = MutableStateFlow<Map<String, TrackEntity>>(emptyMap())

    private val _events = MutableSharedFlow<UiMessageEvent>()
    val events: SharedFlow<UiMessageEvent> = _events.asSharedFlow()

    private data class PrefsBundle(
        val language: AppLanguage,
        val themeMode: AppThemeMode,
        val offlineOnly: Boolean,
        val autoSave: Boolean,
        val autoSyncFolders: Boolean,
        val watchedFolders: List<WatchedFolder>
    )

    private val prefsBundleFlow = combine(
        prefs.languageFlow,
        prefs.themeModeFlow,
        prefs.offlineModeOnlyFlow,
        prefs.autoSaveOfflineFlow,
        combine(prefs.autoSyncFoldersFlow, prefs.watchedFoldersFlow) { autoSync, folders ->
            autoSync to folders
        }
    ) { lang, themeMode, offlineOnly, autoSave, (autoSync, folders) ->
        PrefsBundle(lang, themeMode, offlineOnly, autoSave, autoSync, folders)
    }

    private data class FilterBundle(
        val query: String,
        val filter: LibraryFilter,
        val isImporting: Boolean,
        val isSyncingFolders: Boolean,
        val offlineBytes: Long
    )

    private val filterBundleFlow = combine(
        searchQueryFlow,
        libraryFilterFlow,
        isImportingFlow,
        isSyncingFoldersFlow,
        offlineBytesFlow
    ) { query, filter, importing, syncing, bytes ->
        FilterBundle(query, filter, importing, syncing, bytes)
    }

    private val trackSourcesFlow = combine(
        repository.allTracks,
        transientTracksFlow
    ) { allTracks, transientTracks ->
        allTracks to transientTracks
    }

    val uiState: StateFlow<MainUiState> = combine(
        trackSourcesFlow,
        repository.playlistsWithTracks,
        playbackManager.state,
        prefsBundleFlow,
        filterBundleFlow
    ) { (allTracks, transientTracks), playlists, playback, prefsBundle, filterBundle ->
        val visibleTracks = if (prefsBundle.offlineOnly) {
            allTracks.filter { it.isOfflineAvailable }
        } else {
            allTracks
        }

        val query = filterBundle.query.trim().lowercase()
        val libraryTracks = visibleTracks.filter { track ->
            val matchesFilter = when (filterBundle.filter) {
                LibraryFilter.ALL -> true
                LibraryFilter.OFFLINE -> track.isOfflineAvailable
                LibraryFilter.IMPORTED -> track.sourceType == TrackSourceType.IMPORTED
                LibraryFilter.FAVORITES -> track.isFavorite
            }
            val matchesQuery = query.isEmpty() ||
                track.title.lowercase().contains(query) ||
                track.artist.lowercase().contains(query) ||
                track.album.lowercase().contains(query)
            matchesFilter && matchesQuery
        }

        val trackById = transientTracks + allTracks.associateBy { it.id }
        val currentTrack = playback.currentTrackId?.let { trackById[it] }
        val queueTracks = playback.queueTrackIds.mapNotNull { trackById[it] }

        MainUiState(
            allTracks = allTracks,
            visibleTracks = visibleTracks,
            filteredLibraryTracks = libraryTracks,
            playlists = playlists,
            playback = playback,
            currentTrack = currentTrack,
            queueTracks = queueTracks,
            language = prefsBundle.language,
            themeMode = prefsBundle.themeMode,
            offlineModeOnly = prefsBundle.offlineOnly,
            autoSaveOffline = prefsBundle.autoSave,
            autoSyncFolders = prefsBundle.autoSyncFolders,
            watchedFolders = prefsBundle.watchedFolders,
            offlineUsedBytes = filterBundle.offlineBytes,
            searchQuery = filterBundle.query,
            libraryFilter = filterBundle.filter,
            isImporting = filterBundle.isImporting,
            isSyncingFolders = filterBundle.isSyncingFolders
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState()
    )

    init {
        playbackManager.connect()
        refreshOfflineBytes()
        viewModelScope.launch {
            prefs.shuffleEnabledFlow.collect { shuffle ->
                playbackManager.setShuffleEnabled(shuffle)
            }
        }
        viewModelScope.launch {
            prefs.repeatModeFlow.collect { mode ->
                playbackManager.setRepeatMode(mode)
            }
        }
        viewModelScope.launch {
            playbackManager.playbackErrors.collect {
                _events.emit(UiMessageEvent(R.string.yt_stream_failed))
            }
        }
    }

    private fun refreshOfflineBytes() {
        viewModelScope.launch {
            offlineBytesFlow.value = repository.getOfflineUsedBytes()
        }
    }

    fun playTrackFromList(track: TrackEntity, list: List<TrackEntity>) {
        val activeList = if (uiState.value.offlineModeOnly) {
            list.filter { it.isOfflineAvailable }
        } else {
            list
        }
        val idx = activeList.indexOfFirst { it.id == track.id }.coerceAtLeast(0)
        if (activeList.isNotEmpty()) {
            playbackManager.playTracks(activeList, startIndex = idx)
        }
    }

    fun ytTrackId(url: String): String {
        val videoId = YouTubeMusicRepository.extractVideoId(url)
        return if (videoId != null) {
            "yt_$videoId"
        } else {
            "yt_${url.hashCode().toString().replace("-", "n")}"
        }
    }

    suspend fun searchYouTubeSongs(query: String): List<YouTubeSong> =
        repository.searchSongs(query)

    suspend fun resolveYouTubeStreamUrl(videoUrl: String): String? {
        val url = repository.getAudioStreamUrl(videoUrl)
        if (url == null) {
            _events.emit(UiMessageEvent(R.string.yt_stream_failed))
        }
        return url
    }

    fun playYouTubeSong(song: YouTubeSong, streamUrl: String, autoDownloadOffline: Boolean = true) {
        val trackId = ytTrackId(song.url)
        val existingOffline = uiState.value.allTracks.firstOrNull {
            it.id == trackId &&
                it.isOfflineAvailable &&
                !it.offlineFilePath.isNullOrBlank() &&
                File(it.offlineFilePath).exists()
        }
        if (existingOffline != null) {
            playbackManager.playTracks(listOf(existingOffline), startIndex = 0)
            return
        }

        val track = TrackEntity(
            id = trackId,
            title = song.title,
            artist = song.uploader,
            album = "YouTube",
            durationMs = song.duration * 1000L,
            sourceType = TrackSourceType.IMPORTED,
            sourceUri = streamUrl,
            coverArtPath = song.thumbnailUrl,
            isOfflineAvailable = false,
            fileSizeBytes = 0L,
            addedAt = System.currentTimeMillis()
        )
        transientTracksFlow.update { it + (trackId to track) }
        playbackManager.playTracks(listOf(track), startIndex = 0)

        if (autoDownloadOffline) {
            viewModelScope.launch {
                runCatching {
                    val saved = repository.saveYouTubeTrack(song, streamUrl, downloadOffline = true)
                    refreshOfflineBytes()
                    if (saved.isOfflineAvailable) {
                        _events.emit(UiMessageEvent(R.string.yt_download_success, formatArg = song.title))
                    } else {
                        _events.emit(UiMessageEvent(R.string.yt_download_failed))
                    }
                }.onFailure {
                    _events.emit(UiMessageEvent(R.string.yt_download_failed))
                }
            }
        }
    }

    fun downloadYouTubeSong(
        song: YouTubeSong,
        streamUrl: String? = null,
        onFinished: ((Boolean) -> Unit)? = null
    ) {
        viewModelScope.launch {
            try {
                val trackId = ytTrackId(song.url)
                val existingOffline = uiState.value.allTracks.firstOrNull {
                    it.id == trackId &&
                        it.isOfflineAvailable &&
                        !it.offlineFilePath.isNullOrBlank() &&
                        File(it.offlineFilePath).exists()
                }
                if (existingOffline != null) {
                    onFinished?.invoke(true)
                    return@launch
                }

                val realStreamUrl = streamUrl ?: repository.getAudioStreamUrl(song.url)
                if (realStreamUrl == null) {
                    onFinished?.invoke(false)
                    _events.emit(UiMessageEvent(R.string.yt_download_failed))
                    return@launch
                }
                val saved = repository.saveYouTubeTrack(song, realStreamUrl, downloadOffline = true)
                refreshOfflineBytes()
                val success = saved.isOfflineAvailable
                onFinished?.invoke(success)
                if (success) {
                    _events.emit(UiMessageEvent(R.string.yt_download_success, formatArg = song.title))
                } else {
                    _events.emit(UiMessageEvent(R.string.yt_download_failed))
                }
            } catch (e: Exception) {
                onFinished?.invoke(false)
                _events.emit(UiMessageEvent(R.string.yt_download_failed))
            }
        }
    }

    fun downloadMultipleYouTubeSongs(
        songs: List<YouTubeSong>,
        onProgress: (completed: Int, total: Int) -> Unit,
        onFinished: (successCount: Int) -> Unit
    ) {
        viewModelScope.launch {
            var successCount = 0
            songs.forEachIndexed { index, song ->
                try {
                    val trackId = ytTrackId(song.url)
                    val existingOffline = uiState.value.allTracks.firstOrNull {
                        it.id == trackId &&
                            it.isOfflineAvailable &&
                            !it.offlineFilePath.isNullOrBlank() &&
                            File(it.offlineFilePath).exists()
                    }
                    if (existingOffline != null) {
                        successCount++
                    } else {
                        val stream = repository.getAudioStreamUrl(song.url)
                        if (stream != null) {
                            val saved = repository.saveYouTubeTrack(song, stream, downloadOffline = true)
                            if (saved.isOfflineAvailable) successCount++
                        }
                    }
                } catch (_: Exception) {}
                onProgress(index + 1, songs.size)
            }
            refreshOfflineBytes()
            onFinished(successCount)
            if (successCount > 0) {
                _events.emit(UiMessageEvent(R.string.yt_download_multiple_success, formatInt = successCount))
            } else if (songs.isNotEmpty()) {
                _events.emit(UiMessageEvent(R.string.yt_download_failed))
            }
        }
    }

    fun playPlaylist(playlist: PlaylistWithTracks, shuffle: Boolean = false) {
        val playable = if (uiState.value.offlineModeOnly) {
            playlist.tracks.filter { it.isOfflineAvailable }
        } else {
            playlist.tracks
        }
        if (playable.isNotEmpty()) {
            viewModelScope.launch { prefs.setShuffleEnabled(shuffle) }
            playbackManager.playTracks(playable, startIndex = 0, shuffle = shuffle)
        }
    }

    fun playQueueItem(index: Int) = playbackManager.playQueueItem(index)

    fun togglePlayPause() = playbackManager.togglePlayPause()

    fun skipNext() = playbackManager.skipNext()

    fun skipPrevious() = playbackManager.skipPrevious()

    fun seekTo(positionMs: Long) = playbackManager.seekTo(positionMs)

    fun toggleShuffle() {
        val next = !uiState.value.playback.shuffleEnabled
        viewModelScope.launch { prefs.setShuffleEnabled(next) }
        playbackManager.setShuffleEnabled(next)
    }

    fun cycleRepeatMode() {
        val next = when (uiState.value.playback.repeatMode) {
            RepeatModeOption.OFF -> RepeatModeOption.ALL
            RepeatModeOption.ALL -> RepeatModeOption.ONE
            RepeatModeOption.ONE -> RepeatModeOption.OFF
        }
        viewModelScope.launch { prefs.setRepeatMode(next) }
        playbackManager.setRepeatMode(next)
    }

    fun startSleepTimer(minutes: Int) = playbackManager.startSleepTimer(minutes)

    fun cancelSleepTimer() = playbackManager.cancelSleepTimer()

    fun updateSearchQuery(query: String) {
        searchQueryFlow.value = query
    }

    fun updateLibraryFilter(filter: LibraryFilter) {
        libraryFilterFlow.value = filter
    }

    fun toggleOfflineMode() {
        val next = !uiState.value.offlineModeOnly
        viewModelScope.launch {
            prefs.setOfflineModeOnly(next)
        }
    }

    fun setAutoSaveOffline(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setAutoSaveOffline(enabled)
        }
    }

    fun setAutoSyncFolders(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setAutoSyncFolders(enabled)
            if (enabled) {
                syncWatchedFolders(silent = true)
            }
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            prefs.setThemeMode(mode)
        }
    }

    fun toggleQuickDarkMode(currentlyDark: Boolean) {
        val nextMode = when (uiState.value.themeMode) {
            AppThemeMode.LIGHT -> AppThemeMode.DARK
            AppThemeMode.DARK -> AppThemeMode.PURE_DARK
            AppThemeMode.PURE_DARK -> AppThemeMode.LIGHT
            AppThemeMode.SYSTEM -> if (currentlyDark) AppThemeMode.LIGHT else AppThemeMode.DARK
        }
        setThemeMode(nextMode)
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            prefs.setLanguage(language)
        }
    }

    fun importAudioUris(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            isImportingFlow.value = true
            val count = repository.importAudioUris(
                uris = uris,
                autoCacheOffline = uiState.value.autoSaveOffline
            )
            isImportingFlow.value = false
            refreshOfflineBytes()
            if (count > 0) {
                _events.emit(UiMessageEvent(R.string.import_success_format, formatInt = count))
            } else {
                _events.emit(UiMessageEvent(R.string.import_none_msg))
            }
        }
    }

    fun linkWatchedFolder(treeUri: Uri) {
        viewModelScope.launch {
            val folder = repository.takeFolderPersistablePermissionAndName(treeUri)
            prefs.addWatchedFolder(folder)
            isSyncingFoldersFlow.value = true
            val autoSave = prefs.autoSaveOfflineFlow.first()
            val added = repository.syncWatchedFolders(listOf(folder), autoSave)
            isSyncingFoldersFlow.value = false
            refreshOfflineBytes()
            if (added > 0) {
                _events.emit(UiMessageEvent(R.string.import_success_format, formatInt = added))
            } else {
                _events.emit(UiMessageEvent(R.string.folder_linked_msg, formatArg = folder.displayName))
            }
        }
    }

    fun removeWatchedFolder(uriString: String) {
        viewModelScope.launch {
            prefs.removeWatchedFolder(uriString)
            _events.emit(UiMessageEvent(R.string.folder_removed_msg))
        }
    }

    fun syncWatchedFolders(silent: Boolean = false) {
        if (isSyncingFoldersFlow.value) return
        viewModelScope.launch {
            val folders = prefs.watchedFoldersFlow.first()
            if (folders.isEmpty()) return@launch
            if (silent && !prefs.autoSyncFoldersFlow.first()) return@launch

            isSyncingFoldersFlow.value = true
            val autoSave = prefs.autoSaveOfflineFlow.first()
            val added = repository.syncWatchedFolders(folders, autoSave)
            isSyncingFoldersFlow.value = false
            refreshOfflineBytes()

            if (added > 0) {
                _events.emit(UiMessageEvent(R.string.import_success_format, formatInt = added))
            } else if (!silent) {
                _events.emit(UiMessageEvent(R.string.sync_up_to_date_msg))
            }
        }
    }

    fun toggleTrackOffline(track: TrackEntity) {
        if (track.sourceType == TrackSourceType.BUNDLED) return
        viewModelScope.launch {
            if (track.isOfflineAvailable) {
                repository.removeTrackFromOfflineCache(track.id)
                _events.emit(UiMessageEvent(R.string.removed_offline_msg))
            } else {
                val ok = repository.saveTrackOffline(track.id)
                if (ok) {
                    _events.emit(UiMessageEvent(R.string.saved_offline_msg))
                }
            }
            refreshOfflineBytes()
        }
    }

    fun savePlaylistOffline(playlistId: Long) {
        viewModelScope.launch {
            repository.savePlaylistOffline(playlistId)
            refreshOfflineBytes()
            _events.emit(UiMessageEvent(R.string.playlist_cached_msg))
        }
    }

    fun clearOfflineCache() {
        viewModelScope.launch {
            repository.clearImportedOfflineCache()
            refreshOfflineBytes()
            _events.emit(UiMessageEvent(R.string.cache_cleared_msg))
        }
    }

    fun toggleFavorite(trackId: String) {
        viewModelScope.launch {
            repository.toggleFavorite(trackId)
        }
    }

    fun deleteImportedTrack(trackId: String) {
        viewModelScope.launch {
            repository.deleteImportedTrack(trackId)
            refreshOfflineBytes()
            _events.emit(UiMessageEvent(R.string.track_deleted_msg))
        }
    }

    fun createPlaylist(
        name: String,
        description: String,
        iconIndex: Int,
        colorIndex: Int,
        initialTrackId: String? = null
    ) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val id = repository.createPlaylist(name, description, iconIndex, colorIndex)
            if (initialTrackId != null) {
                repository.addTrackToPlaylist(id, initialTrackId)
            }
        }
    }

    fun updatePlaylist(playlist: PlaylistEntity) {
        if (playlist.name.isBlank()) return
        viewModelScope.launch {
            repository.updatePlaylist(playlist)
        }
    }

    fun deletePlaylist(playlistId: Long) {
        viewModelScope.launch {
            repository.deletePlaylist(playlistId)
        }
    }

    fun addTrackToPlaylist(playlist: PlaylistWithTracks, trackId: String) {
        viewModelScope.launch {
            repository.addTrackToPlaylist(playlist.playlist.id, trackId)
            _events.emit(UiMessageEvent(R.string.added_to_playlist_msg, formatArg = playlist.playlist.name))
        }
    }

    fun removeTrackFromPlaylist(playlistId: Long, trackId: String) {
        viewModelScope.launch {
            repository.removeTrackFromPlaylist(playlistId, trackId)
        }
    }

    fun moveTrackInPlaylist(playlistId: Long, fromIndex: Int, toIndex: Int) {
        viewModelScope.launch {
            repository.moveTrackInPlaylist(playlistId, fromIndex, toIndex)
        }
    }
}
