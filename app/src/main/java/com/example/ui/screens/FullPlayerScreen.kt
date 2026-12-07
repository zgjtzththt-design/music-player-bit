package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.TrackEntity
import com.example.data.model.RepeatModeOption
import com.example.data.model.TrackSourceType
import com.example.playback.PlaybackUiState
import com.example.ui.components.PixelActionIconButton
import com.example.ui.components.PixelArtwork
import com.example.ui.components.PixelBadge
import com.example.ui.components.PixelCard
import com.example.ui.components.PixelEqualizerBars
import com.example.ui.components.PixelIconButton
import com.example.ui.components.PixelSeekBar
import com.example.ui.components.formatDurationMs
import com.example.ui.components.pixelAtmosphericBackground
import com.example.ui.theme.PixelInk
import com.example.ui.theme.PixelTheme
import com.example.ui.theme.PixelTimerTextStyle
import com.example.ui.theme.PureBlack

@Composable
fun FullPlayerScreen(
    track: TrackEntity,
    queueTracks: List<TrackEntity>,
    playback: PlaybackUiState,
    onClose: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleOffline: () -> Unit,
    onStartSleepTimer: (Int) -> Unit,
    onCancelSleepTimer: () -> Unit,
    onPlayQueueItem: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(enabled = true, onBack = onClose)

    val colors = PixelTheme.colors
    var showSleepMenu by remember { mutableStateOf(false) }
    var showQueue by remember { mutableStateOf(false) }

    var isSeeking by remember { mutableStateOf(false) }
    var sliderDragMs by remember { mutableFloatStateOf(0f) }

    val totalMs = playback.durationMs.coerceAtLeast(track.durationMs).coerceAtLeast(1L)
    val displayPosMs = if (isSeeking) sliderDragMs.toLong() else playback.positionMs.coerceAtMost(totalMs)

    val pulseTransition = rememberInfiniteTransition(label = "player_glow")
    val glowAlpha by pulseTransition.animateFloat(
        initialValue = 0.16f,
        targetValue = 0.34f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .pixelAtmosphericBackground()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                PixelIconButton(
                    icon = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = stringResource(R.string.cd_close_player),
                    onClick = onClose,
                    containerColor = colors.surfaceCard,
                    size = 44.dp,
                    modifier = Modifier.testTag("player_minimize_btn")
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.now_playing),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.ink
                    )
                    PixelBadge(
                        text = stringResource(R.string.background_ready),
                        containerColor = colors.mintLight,
                        contentColor = if (colors.isDark) colors.mint else PixelInk
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box {
                        PixelIconButton(
                            icon = Icons.Rounded.Bedtime,
                            contentDescription = stringResource(R.string.sleep_timer),
                            onClick = { showSleepMenu = true },
                            containerColor = if (playback.sleepTimerRemainingSec != null) colors.yellow else colors.surfaceCard,
                            iconTint = if (playback.sleepTimerRemainingSec != null) PixelInk else colors.ink,
                            size = 44.dp,
                            modifier = Modifier.testTag("player_sleep_btn")
                        )
                        DropdownMenu(
                            expanded = showSleepMenu,
                            onDismissRequest = { showSleepMenu = false },
                            containerColor = colors.surfaceCard
                        ) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.sleep_off), color = colors.ink) },
                                onClick = {
                                    showSleepMenu = false
                                    onCancelSleepTimer()
                                }
                            )
                            listOf(5, 15, 30, 45, 60).forEach { mins ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            stringResource(R.string.sleep_minutes_format, mins),
                                            color = colors.ink
                                        )
                                    },
                                    onClick = {
                                        showSleepMenu = false
                                        onStartSleepTimer(mins)
                                    }
                                )
                            }
                        }
                    }

                    PixelIconButton(
                        icon = Icons.AutoMirrored.Rounded.QueueMusic,
                        contentDescription = stringResource(R.string.queue_title),
                        onClick = { showQueue = !showQueue },
                        containerColor = if (showQueue) colors.cyanLight else colors.surfaceCard,
                        iconTint = if (showQueue && colors.isDark) colors.cyan else colors.ink,
                        size = 44.dp,
                        modifier = Modifier.testTag("player_queue_btn")
                    )
                }
            }

            playback.sleepTimerRemainingSec?.let { secs ->
                Spacer(modifier = Modifier.height(8.dp))
                PixelBadge(
                    text = stringResource(R.string.sleep_remaining_format, secs / 60, secs % 60),
                    containerColor = colors.yellowLight,
                    contentColor = if (colors.isDark) colors.yellow else PixelInk
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (showQueue) {
                Text(
                    text = stringResource(R.string.queue_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.ink,
                    modifier = Modifier.align(Alignment.Start)
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(queueTracks, key = { idx, item -> "${item.id}_$idx" }) { index, qTrack ->
                        val active = index == playback.currentIndex
                        PixelCard(
                            containerColor = when {
                                colors.isPureDark -> PureBlack
                                active -> colors.cyanLight
                                else -> colors.surfaceCard
                            },
                            borderColor = if (active) colors.cyan else colors.border,
                            borderWidth = if (colors.isPureDark && active) 3.dp else 2.dp,
                            shadowOffset = 2.dp,
                            onClick = { onPlayQueueItem(index) },
                            contentPadding = PaddingValues(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PixelArtwork(track = qTrack, size = 40.dp, isPlaying = active && playback.isPlaying)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = qTrack.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.ink,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = qTrack.artist,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.mutedText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = formatDurationMs(qTrack.durationMs),
                                    style = PixelTimerTextStyle,
                                    color = colors.mutedText
                                )
                            }
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    PixelCard(
                        containerColor = colors.creamSurface,
                        borderColor = if (playback.isPlaying) colors.cyan else colors.border,
                        shadowOffset = 6.dp,
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (colors.isPureDark) {
                                        Modifier.background(PureBlack)
                                    } else {
                                        Modifier.background(
                                            Brush.radialGradient(
                                                colors = listOf(
                                                    colors.cyan.copy(alpha = if (playback.isPlaying) glowAlpha else 0.08f),
                                                    colors.coral.copy(alpha = if (playback.isPlaying) glowAlpha * 0.4f else 0.02f),
                                                    Color.Transparent
                                                )
                                            )
                                        )
                                    }
                                )
                                .padding(18.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                PixelArtwork(
                                    track = track,
                                    size = 210.dp,
                                    isPlaying = false
                                )

                                PixelEqualizerBars(
                                    isPlaying = playback.isPlaying,
                                    barCount = 9,
                                    modifier = Modifier
                                        .fillMaxWidth(0.65f)
                                        .height(34.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = track.title,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${track.artist} • ${track.album}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.mutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (track.sourceType == TrackSourceType.IMPORTED) {
                            PixelActionIconButton(
                                onClick = onToggleOffline,
                                modifier = Modifier.testTag("player_offline_btn")
                            ) {
                                Icon(
                                    imageVector = if (track.isOfflineAvailable) Icons.Rounded.CloudDone else Icons.Outlined.CloudDownload,
                                    contentDescription = stringResource(R.string.save_offline),
                                    tint = if (track.isOfflineAvailable) colors.mint else colors.ink
                                )
                            }
                        }

                        PixelActionIconButton(
                            onClick = onToggleFavorite,
                            modifier = Modifier.testTag("player_favorite_btn")
                        ) {
                            Icon(
                                imageVector = if (track.isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = stringResource(R.string.cd_favorite),
                                tint = if (track.isFavorite) colors.coral else colors.mutedText
                            )
                        }
                    }

                    Column(modifier = Modifier.fillMaxWidth()) {
                        PixelSeekBar(
                            value = displayPosMs.toFloat(),
                            onValueChange = {
                                isSeeking = true
                                sliderDragMs = it
                            },
                            onValueChangeFinished = {
                                isSeeking = false
                                onSeekTo(sliderDragMs.toLong())
                            },
                            valueRange = 0f..totalMs.toFloat(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("player_seek_slider")
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = formatDurationMs(displayPosMs),
                                style = PixelTimerTextStyle,
                                color = colors.ink
                            )
                            Text(
                                text = formatDurationMs(totalMs),
                                style = PixelTimerTextStyle,
                                color = colors.mutedText
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PixelActionIconButton(
                            onClick = onToggleShuffle,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("player_shuffle_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shuffle,
                                contentDescription = stringResource(R.string.shuffle_label),
                                tint = if (playback.shuffleEnabled) colors.cyan else colors.mutedText
                            )
                        }

                        PixelIconButton(
                            icon = Icons.Rounded.SkipPrevious,
                            contentDescription = stringResource(R.string.cd_previous),
                            onClick = onSkipPrevious,
                            containerColor = colors.surfaceCard,
                            size = 54.dp,
                            modifier = Modifier.testTag("player_prev_btn")
                        )

                        PixelIconButton(
                            icon = if (playback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = stringResource(
                                if (playback.isPlaying) R.string.cd_pause else R.string.cd_play
                            ),
                            onClick = onTogglePlayPause,
                            containerColor = colors.coral,
                            iconTint = Color.White,
                            size = 68.dp,
                            modifier = Modifier.testTag("player_play_pause_btn")
                        )

                        PixelIconButton(
                            icon = Icons.Rounded.SkipNext,
                            contentDescription = stringResource(R.string.cd_next),
                            onClick = onSkipNext,
                            containerColor = colors.surfaceCard,
                            size = 54.dp,
                            modifier = Modifier.testTag("player_next_btn")
                        )

                        PixelActionIconButton(
                            onClick = onCycleRepeat,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("player_repeat_btn")
                        ) {
                            Icon(
                                imageVector = if (playback.repeatMode == RepeatModeOption.ONE) {
                                    Icons.Rounded.RepeatOne
                                } else {
                                    Icons.Rounded.Repeat
                                },
                                contentDescription = stringResource(R.string.repeat_label),
                                tint = if (playback.repeatMode != RepeatModeOption.OFF) colors.cyan else colors.mutedText
                            )
                        }
                    }
                }
            }
        }
    }
}
