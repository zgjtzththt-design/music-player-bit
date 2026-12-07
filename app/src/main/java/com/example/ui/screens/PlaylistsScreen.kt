package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.PlaylistWithTracks
import com.example.ui.MainUiState
import com.example.ui.components.PixelBadge
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelCard
import com.example.ui.components.PixelIconButton
import com.example.ui.components.PixelPlayIcon
import com.example.ui.components.formatDurationMs
import com.example.ui.components.playlistIconForIndex
import com.example.ui.theme.PixelInk
import com.example.ui.theme.PixelTheme
import com.example.ui.theme.PixelTimerTextStyle

@Composable
fun PlaylistsScreen(
    state: MainUiState,
    onCreatePlaylistClick: () -> Unit,
    onOpenPlaylist: (Long) -> Unit,
    onPlayPlaylist: (PlaylistWithTracks) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = PixelTheme.colors

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.playlists_title),
                style = MaterialTheme.typography.headlineSmall,
                color = colors.ink,
                modifier = Modifier.weight(1f)
            )
            PixelButton(
                text = stringResource(R.string.new_playlist),
                icon = Icons.Rounded.Add,
                onClick = onCreatePlaylistClick,
                containerColor = colors.cyan,
                contentColor = Color.White,
                modifier = Modifier.testTag("create_playlist_btn")
            )
        }

        if (state.playlists.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                PixelCard(containerColor = colors.surfaceCard) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.folderSurface)
                                .border(2.dp, colors.border, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FolderOpen,
                                contentDescription = stringResource(R.string.empty_playlists_title),
                                tint = colors.ink,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                        Text(
                            text = stringResource(R.string.empty_playlists_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.ink,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = stringResource(R.string.empty_playlists_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.mutedText,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 164.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(state.playlists, key = { it.playlist.id }) { item ->
                    val cardBg = colors.cardColors[item.playlist.colorIndex.mod(colors.cardColors.size)]
                    PixelCard(
                        containerColor = cardBg,
                        onClick = { onOpenPlaylist(item.playlist.id) },
                        modifier = Modifier.testTag("playlist_card_${item.playlist.id}")
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(colors.folderSurface)
                                        .border(1.5.dp, colors.border, RoundedCornerShape(8.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = playlistIconForIndex(item.playlist.pixelIconIndex),
                                        contentDescription = null,
                                        tint = colors.ink,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                if (item.tracks.isNotEmpty()) {
                                    PixelIconButton(
                                        contentDescription = stringResource(R.string.cd_play),
                                        onClick = { onPlayPlaylist(item) },
                                        containerColor = colors.coral,
                                        iconTint = Color.White,
                                        size = 40.dp
                                    ) { tint ->
                                        PixelPlayIcon(tint = tint)
                                    }
                                }
                            }

                            Text(
                                text = item.playlist.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            if (item.playlist.description.isNotBlank()) {
                                Text(
                                    text = item.playlist.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.mutedText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.tracks_count_format, item.tracks.size),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.ink
                                )
                                Text(
                                    text = formatDurationMs(item.totalDurationMs),
                                    style = PixelTimerTextStyle,
                                    color = colors.mutedText
                                )
                            }

                            if (item.allOfflineReady) {
                                PixelBadge(
                                    text = stringResource(R.string.badge_offline_ready),
                                    containerColor = colors.mintLight,
                                    contentColor = if (colors.isDark) colors.mint else PixelInk
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
