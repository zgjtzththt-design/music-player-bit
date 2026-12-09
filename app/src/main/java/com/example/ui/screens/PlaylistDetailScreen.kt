package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.TrackEntity
import com.example.data.model.PlaylistWithTracks
import com.example.ui.components.PixelActionIconButton
import com.example.ui.components.PixelArtwork
import com.example.ui.components.PixelBadge
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelCard
import com.example.ui.components.PixelEntranceBox
import com.example.ui.components.PixelIcon
import com.example.ui.components.PixelIconType
import com.example.ui.components.formatDurationMs
import com.example.ui.components.playlistIconForIndex
import com.example.ui.theme.PixelInk
import com.example.ui.theme.PixelTheme
import com.example.ui.theme.PixelTimerTextStyle
import com.example.ui.theme.PureBlack

@Composable
fun PlaylistDetailScreen(
    playlistWithTracks: PlaylistWithTracks?,
    currentTrackId: String?,
    isPlaying: Boolean,
    offlineModeOnly: Boolean,
    onBack: () -> Unit,
    onEditPlaylist: () -> Unit,
    onDeletePlaylist: () -> Unit,
    onPlayAll: (Boolean) -> Unit,
    onAddSongsClick: () -> Unit,
    onSavePlaylistOffline: () -> Unit,
    onPlayTrack: (TrackEntity, List<TrackEntity>) -> Unit,
    onMoveTrack: (fromIndex: Int, toIndex: Int) -> Unit,
    onRemoveTrack: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = PixelTheme.colors

    if (playlistWithTracks == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            PixelButton(
                text = stringResource(R.string.nav_playlists),
                onClick = onBack
            )
        }
        return
    }

    val playlist = playlistWithTracks.playlist
    val tracks = if (offlineModeOnly) {
        playlistWithTracks.tracks.filter { it.isOfflineAvailable }
    } else {
        playlistWithTracks.tracks
    }
    val headerBg = colors.cardColors[playlist.colorIndex.mod(colors.cardColors.size)]

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PixelActionIconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("playlist_detail_back")
                ) {
                    PixelIcon(
                        type = PixelIconType.ARROW_BACK,
                        contentDescription = stringResource(R.string.nav_playlists),
                        tint = colors.ink,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Text(
                    text = playlist.name,
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                PixelActionIconButton(onClick = onEditPlaylist) {
                    PixelIcon(
                        type = PixelIconType.EDIT,
                        contentDescription = stringResource(R.string.edit_playlist),
                        tint = colors.ink,
                        modifier = Modifier.size(20.dp)
                    )
                }
                PixelActionIconButton(onClick = onDeletePlaylist) {
                    PixelIcon(
                        type = PixelIconType.DELETE,
                        contentDescription = stringResource(R.string.delete_playlist),
                        tint = colors.coral,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        item {
            PixelCard(containerColor = headerBg) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val isPlaylistPlaying = isPlaying && tracks.any { it.id == currentTrackId }
                        val headerBounceTransition = rememberInfiniteTransition(label = "pl_header_bounce")
                        val headerFloat by headerBounceTransition.animateFloat(
                            initialValue = 0f,
                            targetValue = if (isPlaylistPlaying) -3f else 0f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(durationMillis = 560),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "pl_header_float"
                        )
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(colors.folderSurface)
                                .border(1.5.dp, colors.border, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            PixelIcon(
                                type = playlistIconForIndex(playlist.pixelIconIndex),
                                contentDescription = null,
                                tint = colors.ink,
                                modifier = Modifier
                                    .size(28.dp)
                                    .graphicsLayer {
                                        translationY = headerFloat
                                    }
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = playlist.name,
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.ink
                            )
                            if (playlist.description.isNotBlank()) {
                                Text(
                                    text = playlist.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.mutedText
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.tracks_count_format, tracks.size),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.ink
                                )
                                Text(
                                    text = formatDurationMs(tracks.sumOf { it.durationMs }),
                                    style = PixelTimerTextStyle,
                                    color = colors.mutedText
                                )
                                if (playlistWithTracks.allOfflineReady) {
                                    PixelBadge(
                                        text = stringResource(R.string.badge_offline_ready),
                                        containerColor = colors.mintLight,
                                        contentColor = if (colors.isDark) colors.mint else PixelInk
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PixelButton(
                            text = stringResource(R.string.btn_play_all),
                            icon = PixelIconType.PLAY,
                            onClick = { onPlayAll(false) },
                            enabled = tracks.isNotEmpty(),
                            containerColor = colors.coral,
                            contentColor = Color.White,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("playlist_play_all_btn")
                        )
                        PixelButton(
                            text = stringResource(R.string.btn_shuffle_play),
                            icon = PixelIconType.SHUFFLE,
                            onClick = { onPlayAll(true) },
                            enabled = tracks.isNotEmpty(),
                            containerColor = colors.cyan,
                            contentColor = Color.White,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("playlist_shuffle_btn")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PixelButton(
                            text = stringResource(R.string.add_songs),
                            icon = PixelIconType.ADD,
                            onClick = onAddSongsClick,
                            containerColor = colors.yellow,
                            contentColor = PixelInk,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("playlist_add_songs_btn")
                        )
                        PixelButton(
                            text = stringResource(R.string.download_playlist_offline),
                            icon = PixelIconType.CLOUD_DONE,
                            onClick = onSavePlaylistOffline,
                            enabled = tracks.isNotEmpty() && !playlistWithTracks.allOfflineReady,
                            containerColor = colors.mint,
                            contentColor = PixelInk,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("playlist_offline_btn")
                        )
                    }
                }
            }
        }

        if (tracks.isEmpty()) {
            item {
                PixelCard(containerColor = colors.surfaceCard) {
                    Text(
                        text = stringResource(R.string.empty_playlist_tracks),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.mutedText
                    )
                }
            }
        } else {
            itemsIndexed(tracks, key = { _, item -> item.id }) { index, track ->
                val isCurrent = currentTrackId == track.id
                PixelEntranceBox(index = index, modifier = Modifier.animateItem()) {
                    PixelCard(
                        containerColor = when {
                            colors.isPureDark -> colors.pureBlack
                            isCurrent -> colors.cyanLight
                            else -> colors.surfaceCard
                        },
                        borderColor = if (isCurrent) colors.cyan else colors.border,
                        borderWidth = if (colors.isPureDark && isCurrent) 3.dp else 2.dp,
                        onClick = { onPlayTrack(track, tracks) },
                        contentPadding = PaddingValues(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "%02d".format(index + 1),
                                style = PixelTimerTextStyle,
                                color = colors.mutedText,
                                modifier = Modifier.width(26.dp)
                            )
                            PixelArtwork(
                                track = track,
                                size = 46.dp,
                                isPlaying = isCurrent && isPlaying
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = track.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${track.artist} • ${formatDurationMs(track.durationMs)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.mutedText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            if (!offlineModeOnly) {
                                PixelActionIconButton(
                                    onClick = { if (index > 0) onMoveTrack(index, index - 1) },
                                    enabled = index > 0
                                ) {
                                    PixelIcon(
                                        type = PixelIconType.ARROW_UP,
                                        contentDescription = stringResource(R.string.move_up),
                                        tint = when {
                                            index > 0 -> colors.ink
                                            colors.isPureDark -> colors.pureBlack
                                            else -> colors.mutedText.copy(alpha = 0.35f)
                                        },
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                PixelActionIconButton(
                                    onClick = { if (index < tracks.lastIndex) onMoveTrack(index, index + 1) },
                                    enabled = index < tracks.lastIndex
                                ) {
                                    PixelIcon(
                                        type = PixelIconType.ARROW_DOWN,
                                        contentDescription = stringResource(R.string.move_down),
                                        tint = when {
                                            index < tracks.lastIndex -> colors.ink
                                            colors.isPureDark -> colors.pureBlack
                                            else -> colors.mutedText.copy(alpha = 0.35f)
                                        },
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                PixelActionIconButton(onClick = { onRemoveTrack(track.id) }) {
                                    PixelIcon(
                                        type = PixelIconType.REMOVE_CIRCLE,
                                        contentDescription = stringResource(R.string.remove_from_playlist),
                                        tint = colors.coral,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
