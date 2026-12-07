package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.TrackEntity
import com.example.data.model.PlaylistWithTracks
import com.example.data.model.TrackSourceType
import com.example.ui.MainUiState
import com.example.ui.components.PixelBadge
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelCard
import com.example.ui.components.PixelEntranceBox
import com.example.ui.components.PixelIcon
import com.example.ui.components.PixelIconType
import com.example.ui.components.TrackRowCard
import com.example.ui.components.playlistIconForIndex
import com.example.ui.components.pureMonochromeColorFilter
import com.example.ui.theme.PixelInk
import com.example.ui.theme.PixelTheme
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite

@Composable
fun HomeScreen(
    state: MainUiState,
    onPlayTrack: (TrackEntity, List<TrackEntity>) -> Unit,
    onPlayAll: () -> Unit,
    onImportAudio: () -> Unit,
    onOpenPlaylist: (Long) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onToggleOffline: (TrackEntity) -> Unit,
    onAddToPlaylist: (TrackEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = PixelTheme.colors
    val bundled = state.visibleTracks.filter { it.sourceType == TrackSourceType.BUNDLED }
    val imported = state.visibleTracks.filter { it.sourceType == TrackSourceType.IMPORTED }

    val (heroScale, badgeFloatY) = if (state.playback.isPlaying) {
        val heroMotion = rememberInfiniteTransition(label = "home_hero_motion")
        val heroScaleAnim by heroMotion.animateFloat(
            initialValue = 1.0f,
            targetValue = 1.045f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3600, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "home_hero_scale"
        )
        val badgeFloatAnim by heroMotion.animateFloat(
            initialValue = -2f,
            targetValue = 2f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1600),
                repeatMode = RepeatMode.Reverse
            ),
            label = "home_badge_float"
        )
        heroScaleAnim to badgeFloatAnim
    } else {
        1f to 0f
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            PixelEntranceBox(index = 0) {
            PixelCard(
                containerColor = colors.surfaceCard,
                contentPadding = PaddingValues(0.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(176.dp)
                            .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_pixel_arcade_1796560329046),
                            contentDescription = stringResource(R.string.hero_title),
                            contentScale = ContentScale.Crop,
                            colorFilter = if (colors.isPureDark) pureMonochromeColorFilter() else null,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = heroScale
                                    scaleY = heroScale
                                }
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = if (colors.isPureDark) {
                                            listOf(
                                                Color.Transparent,
                                                PureBlack.copy(alpha = 0.85f),
                                                PureBlack
                                            )
                                        } else {
                                            listOf(
                                                Color.Black.copy(alpha = 0.14f),
                                                Color(0xFF0E1624).copy(alpha = 0.84f)
                                            )
                                        }
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            PixelBadge(
                                text = stringResource(R.string.tracks_count_format, state.visibleTracks.size),
                                containerColor = if (colors.isPureDark) PureBlack else colors.surfaceCard.copy(alpha = 0.92f),
                                contentColor = colors.ink
                            )
                            PixelBadge(
                                text = "${state.offlineReadyCount} ${stringResource(R.string.badge_offline_ready)}",
                                containerColor = colors.mintLight,
                                contentColor = when {
                                    colors.isPureDark -> PureBlack
                                    colors.isDark -> colors.mint
                                    else -> PixelInk
                                }
                            )
                        }

                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(14.dp)
                        ) {
                            PixelBadge(
                                text = stringResource(R.string.tagline_arcade),
                                containerColor = colors.yellow,
                                contentColor = if (colors.isPureDark) PureBlack else PixelInk,
                                modifier = Modifier.graphicsLayer {
                                    translationY = badgeFloatY
                                }
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = stringResource(R.string.hero_title),
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stringResource(R.string.hero_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = if (colors.isPureDark) PureWhite else Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PixelButton(
                            text = stringResource(R.string.btn_play_all),
                            icon = PixelIconType.PLAY,
                            onClick = onPlayAll,
                            enabled = state.visibleTracks.isNotEmpty(),
                            containerColor = colors.coral,
                            contentColor = Color.White,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_play_all_btn")
                        )
                        PixelButton(
                            text = stringResource(R.string.btn_import_audio),
                            icon = PixelIconType.ADD_CIRCLE,
                            onClick = onImportAudio,
                            containerColor = colors.cyan,
                            contentColor = Color.White,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_import_audio_btn")
                        )
                    }
                }
            }
            }
        }

        if (state.playlists.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.section_quick_playlists),
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.ink
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        itemsIndexed(state.playlists, key = { _, it -> it.playlist.id }) { idx, item ->
                            PixelEntranceBox(index = idx, modifier = Modifier.animateItem()) {
                                QuickPlaylistCard(
                                    item = item,
                                    onClick = { onOpenPlaylist(item.playlist.id) }
                                )
                            }
                        }
                    }
                }
            }
        }

        if (imported.isNotEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.section_recent_tracks),
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.ink
                )
            }
            itemsIndexed(imported.take(5), key = { _, it -> "imp_${it.id}" }) { idx, track ->
                PixelEntranceBox(index = idx, modifier = Modifier.animateItem()) {
                    TrackRowCard(
                        track = track,
                        isCurrentTrack = state.currentTrack?.id == track.id,
                        isPlaying = state.playback.isPlaying,
                        onPlayClick = { onPlayTrack(track, state.visibleTracks) },
                        onToggleFavorite = { onToggleFavorite(track.id) },
                        onToggleOffline = { onToggleOffline(track) },
                        onAddToPlaylist = { onAddToPlaylist(track) }
                    )
                }
            }
        }

        if (bundled.isNotEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.section_bundled_tracks),
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.ink
                )
            }
            itemsIndexed(bundled, key = { _, it -> "bnd_${it.id}" }) { idx, track ->
                PixelEntranceBox(index = idx, modifier = Modifier.animateItem()) {
                    TrackRowCard(
                        track = track,
                        isCurrentTrack = state.currentTrack?.id == track.id,
                        isPlaying = state.playback.isPlaying,
                        onPlayClick = { onPlayTrack(track, state.visibleTracks) },
                        onToggleFavorite = { onToggleFavorite(track.id) },
                        onToggleOffline = { onToggleOffline(track) },
                        onAddToPlaylist = { onAddToPlaylist(track) }
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun QuickPlaylistCard(
    item: PlaylistWithTracks,
    onClick: () -> Unit
) {
    val colors = PixelTheme.colors
    val bgColor = colors.cardColors[item.playlist.colorIndex.mod(colors.cardColors.size)]
    PixelCard(
        containerColor = bgColor,
        onClick = onClick,
        modifier = Modifier
            .width(168.dp)
            .testTag("quick_playlist_${item.playlist.id}")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.folderSurface)
                        .border(1.5.dp, colors.border, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    PixelIcon(
                        type = playlistIconForIndex(item.playlist.pixelIconIndex),
                        contentDescription = null,
                        tint = colors.ink,
                        modifier = Modifier.size(20.dp)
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
            Text(
                text = item.playlist.name,
                style = MaterialTheme.typography.titleMedium,
                color = colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stringResource(R.string.tracks_count_format, item.tracks.size),
                style = MaterialTheme.typography.bodySmall,
                color = colors.mutedText
            )
        }
    }
}
