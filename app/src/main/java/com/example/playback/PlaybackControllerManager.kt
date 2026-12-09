package com.example.playback

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.data.local.TrackEntity
import com.example.data.model.AudioFxConfig
import com.example.data.model.RepeatModeOption
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File

data class PlaybackUiState(
    val currentTrackId: String? = null,
    val queueTrackIds: List<String> = emptyList(),
    val currentIndex: Int = -1,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatModeOption = RepeatModeOption.OFF,
    val sleepTimerRemainingSec: Int? = null
)

class PlaybackControllerManager(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var controller: MediaController? = null

    private val _state = MutableStateFlow(PlaybackUiState())
    val state: StateFlow<PlaybackUiState> = _state.asStateFlow()

    private var positionPollingJob: Job? = null
    private var sleepTimerJob: Job? = null
    private var pendingAction: ((MediaController) -> Unit)? = null

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            syncFromPlayer()
            if (isPlaying) {
                startPositionPolling()
            } else {
                stopPositionPolling()
                AudioSpectrumAnalyzer.clear()
            }
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            syncFromPlayer()
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            syncFromPlayer()
        }

        override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
            syncFromPlayer()
        }

        override fun onRepeatModeChanged(repeatMode: Int) {
            syncFromPlayer()
        }
    }

    fun connect() {
        if (controllerFuture != null) return
        val sessionToken = SessionToken(
            context,
            ComponentName(context, PixelPlaybackService::class.java)
        )
        val future = MediaController.Builder(context, sessionToken).buildAsync()
        controllerFuture = future
        future.addListener(
            {
                runCatching { future.get() }.getOrNull()?.let { mediaController ->
                    controller = mediaController
                    mediaController.addListener(playerListener)
                    syncFromPlayer()
                    if (mediaController.isPlaying) {
                        startPositionPolling()
                    }
                    pendingAction?.invoke(mediaController)
                    pendingAction = null
                }
            },
            ContextCompat.getMainExecutor(context)
        )
    }

    private fun withController(action: (MediaController) -> Unit) {
        val current = controller
        if (current != null) {
            action(current)
        } else {
            pendingAction = action
            connect()
        }
    }

    fun playTracks(
        tracks: List<TrackEntity>,
        startIndex: Int = 0,
        shuffle: Boolean? = null
    ) {
        if (tracks.isEmpty()) return
        val safeIndex = startIndex.coerceIn(0, tracks.lastIndex)
        val mediaItems = tracks.map { it.toMediaItem() }

        withController { player ->
            shuffle?.let { player.shuffleModeEnabled = it }
            player.setMediaItems(mediaItems, safeIndex, 0L)
            player.prepare()
            player.play()
            syncFromPlayer()
        }
    }

    fun playQueueItem(index: Int) {
        withController { player ->
            if (index in 0 until player.mediaItemCount) {
                player.seekToDefaultPosition(index)
                player.play()
                syncFromPlayer()
            }
        }
    }

    fun togglePlayPause() {
        withController { player ->
            if (player.isPlaying) {
                player.pause()
            } else {
                if (player.playbackState == Player.STATE_IDLE && player.mediaItemCount > 0) {
                    player.prepare()
                }
                player.play()
            }
            syncFromPlayer()
        }
    }

    fun skipNext() {
        withController { player ->
            if (player.hasNextMediaItem()) {
                player.seekToNextMediaItem()
                player.play()
            } else if (player.mediaItemCount > 0) {
                player.seekToDefaultPosition(0)
                player.play()
            }
            syncFromPlayer()
        }
    }

    fun skipPrevious() {
        withController { player ->
            if (player.currentPosition > 3500L) {
                player.seekTo(0L)
            } else if (player.hasPreviousMediaItem()) {
                player.seekToPreviousMediaItem()
                player.play()
            } else {
                player.seekTo(0L)
            }
            syncFromPlayer()
        }
    }

    fun seekTo(positionMs: Long) {
        withController { player ->
            val clamped = positionMs.coerceAtLeast(0L)
            player.seekTo(clamped)
            _state.update { it.copy(positionMs = clamped) }
        }
    }

    fun seekByDelta(deltaMs: Long) {
        withController { player ->
            val dur = player.duration.takeIf { it > 0L } ?: _state.value.durationMs.coerceAtLeast(0L)
            val target = (player.currentPosition + deltaMs).let {
                if (dur > 0L) it.coerceIn(0L, dur) else it.coerceAtLeast(0L)
            }
            player.seekTo(target)
            _state.update { it.copy(positionMs = target) }
        }
    }

    fun applyAudioFx(config: AudioFxConfig) {
        PixelAudioEffectsEngine.applyConfig(config)
        withController { player ->
            val speed = config.speed.coerceIn(0.6f, 2.0f)
            val pitch = config.pitch.coerceIn(0.6f, 1.6f)
            player.playbackParameters = PlaybackParameters(speed, pitch)
        }
    }

    fun setShuffleEnabled(enabled: Boolean) {
        withController { player ->
            player.shuffleModeEnabled = enabled
            syncFromPlayer()
        }
    }

    fun setRepeatMode(mode: RepeatModeOption) {
        withController { player ->
            player.repeatMode = when (mode) {
                RepeatModeOption.OFF -> Player.REPEAT_MODE_OFF
                RepeatModeOption.ALL -> Player.REPEAT_MODE_ALL
                RepeatModeOption.ONE -> Player.REPEAT_MODE_ONE
            }
            syncFromPlayer()
        }
    }

    fun startSleepTimer(minutes: Int) {
        sleepTimerJob?.cancel()
        if (minutes <= 0) {
            _state.update { it.copy(sleepTimerRemainingSec = null) }
            return
        }
        val totalSeconds = minutes * 60
        sleepTimerJob = scope.launch {
            var remaining = totalSeconds
            while (remaining > 0 && isActive) {
                _state.update { it.copy(sleepTimerRemainingSec = remaining) }
                delay(1000L)
                remaining--
            }
            if (isActive) {
                controller?.pause()
                _state.update { it.copy(sleepTimerRemainingSec = null) }
            }
        }
    }

    fun cancelSleepTimer() {
        sleepTimerJob?.cancel()
        sleepTimerJob = null
        _state.update { it.copy(sleepTimerRemainingSec = null) }
    }

    private fun startPositionPolling() {
        positionPollingJob?.cancel()
        positionPollingJob = scope.launch {
            while (isActive) {
                controller?.let { player ->
                    val dur = player.duration.takeIf { it > 0L } ?: _state.value.durationMs
                    _state.update {
                        it.copy(
                            positionMs = player.currentPosition.coerceAtLeast(0L),
                            durationMs = dur
                        )
                    }
                }
                delay(140L)
            }
        }
    }

    private fun stopPositionPolling() {
        positionPollingJob?.cancel()
        positionPollingJob = null
    }

    private fun syncFromPlayer() {
        val player = controller ?: return
        val ids = (0 until player.mediaItemCount).map { idx ->
            player.getMediaItemAt(idx).mediaId
        }
        val currentIdx = player.currentMediaItemIndex
        val currentId = player.currentMediaItem?.mediaId
        val repeatOpt = when (player.repeatMode) {
            Player.REPEAT_MODE_ALL -> RepeatModeOption.ALL
            Player.REPEAT_MODE_ONE -> RepeatModeOption.ONE
            else -> RepeatModeOption.OFF
        }
        val dur = player.duration.takeIf { it > 0L } ?: 0L
        _state.update { prev ->
            prev.copy(
                currentTrackId = currentId,
                queueTrackIds = ids,
                currentIndex = currentIdx,
                isPlaying = player.isPlaying,
                positionMs = player.currentPosition.coerceAtLeast(0L),
                durationMs = if (dur > 0L) dur else prev.durationMs,
                shuffleEnabled = player.shuffleModeEnabled,
                repeatMode = repeatOpt
            )
        }
    }

    private fun TrackEntity.toMediaItem(): MediaItem {
        val offlinePath = offlineFilePath
        val resolvedUri = if (isOfflineAvailable && !offlinePath.isNullOrBlank() && File(offlinePath).exists()) {
            Uri.fromFile(File(offlinePath))
        } else {
            Uri.parse(sourceUri)
        }

        val artUri: Uri? = when {
            !coverArtPath.isNullOrBlank() && File(coverArtPath).exists() -> Uri.fromFile(File(coverArtPath))
            !bundledCoverResName.isNullOrBlank() ->
                Uri.parse("android.resource://${context.packageName}/drawable/$bundledCoverResName")
            else -> null
        }

        val metadata = MediaMetadata.Builder()
            .setTitle(title)
            .setArtist(artist)
            .setAlbumTitle(album)
            .apply { if (artUri != null) setArtworkUri(artUri) }
            .build()

        return MediaItem.Builder()
            .setMediaId(id)
            .setUri(resolvedUri)
            .setMediaMetadata(metadata)
            .build()
    }
}
