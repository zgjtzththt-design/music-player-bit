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
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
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
import com.example.data.model.LibraryFilter
import com.example.data.model.PlaylistWithTracks
import com.example.data.model.TrackSourceType
import com.example.ui.MainUiState
import com.example.ui.components.AnimatedPixelArtWidget
import com.example.ui.components.LocalBlurTapEffect
import com.example.ui.components.PixelBadge
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelCard
import com.example.ui.components.PixelEntranceBox
import com.example.ui.components.PixelIcon
import com.example.ui.components.PixelIconButton
import com.example.ui.components.PixelIconType
import com.example.ui.components.TrackRowCard
import com.example.ui.components.pixelTapGlow
import com.example.ui.components.playlistIconForIndex
import com.example.ui.components.pureMonochromeColorFilter
import com.example.ui.components.rememberPixelRecoilState
import com.example.ui.theme.PixelInk
import com.example.ui.theme.PixelTheme
import com.example.ui.theme.PixelTimerTextStyle
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite

@Composable
fun HomeScreen(
    state: MainUiState,
    onPlayTrack: (TrackEntity, List<TrackEntity>) -> Unit,
    onPlayAll: () -> Unit,
    onShufflePlay: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onImportAudio: () -> Unit,
    onOpenPlaylist: (Long) -> Unit,
    onOpenLibraryFilter: (LibraryFilter) -> Unit,
    onOpenPlaylistsTab: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onToggleOffline: (TrackEntity) -> Unit,
    onAddToPlaylist: (TrackEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = PixelTheme.colors
    val bundled = state.visibleTracks.filter { it.sourceType == TrackSourceType.BUNDLED }
    val imported = state.visibleTracks.filter { it.sourceType == TrackSourceType.IMPORTED }
    val favoriteCount = state.visibleTracks.count { it.isFavorite }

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
        // 1. Upgraded Hero Arcade Deck Card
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
                                .height(160.dp)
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
                                                    colors.pureBlack.copy(alpha = 0.85f),
                                                    colors.pureBlack
                                                )
                                            } else {
                                                listOf(
                                                    Color.Black.copy(alpha = 0.14f),
                                                    Color(0xFF0E1624).copy(alpha = 0.86f)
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
                                    containerColor = if (colors.isPureDark) colors.pureBlack else colors.surfaceCard.copy(alpha = 0.92f),
                                    contentColor = colors.ink
                                )
                                PixelBadge(
                                    text = "${state.offlineReadyCount} ${stringResource(R.string.badge_offline_ready)}",
                                    containerColor = colors.mintLight,
                                    contentColor = when {
                                        colors.isPureDark -> colors.pureBlack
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
                                    contentColor = if (colors.isPureDark) colors.pureBlack else PixelInk,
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
                                    color = if (colors.isPureDark) colors.pureWhite else Color.White.copy(alpha = 0.9f)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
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
                                text = stringResource(R.string.btn_shuffle_play),
                                icon = PixelIconType.SHUFFLE,
                                onClick = onShufflePlay,
                                enabled = state.visibleTracks.isNotEmpty(),
                                containerColor = colors.yellow,
                                contentColor = PixelInk,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_shuffle_all_btn")
                            )
                            PixelIconButton(
                                icon = PixelIconType.ADD_CIRCLE,
                                contentDescription = stringResource(R.string.btn_import_audio),
                                onClick = onImportAudio,
                                containerColor = colors.cyan,
                                iconTint = Color.White,
                                size = 48.dp,
                                modifier = Modifier.testTag("home_import_audio_btn")
                            )
                        }
                    }
                }
            }
        }

        // 2. Interactive Animated Pixel Art Widget
        item {
            PixelEntranceBox(index = 1) {
                AnimatedPixelArtWidget(
                    currentTrack = state.currentTrack,
                    isPlaying = state.playback.isPlaying,
                    hasTracks = state.visibleTracks.isNotEmpty(),
                    onTogglePlayPause = onTogglePlayPause,
                    onPlayFallback = onPlayAll
                )
            }
        }

        // 3. Quick Overview Stat Tiles
        item {
            PixelEntranceBox(index = 2) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HomeQuickStatTile(
                        label = stringResource(R.string.stat_total_tracks),
                        count = state.visibleTracks.size,
                        icon = PixelIconType.MUSIC_NOTE,
                        accentColor = colors.cyan,
                        accentSurface = colors.cyanLight,
                        onClick = { onOpenLibraryFilter(LibraryFilter.ALL) },
                        tag = "home_stat_tracks",
                        modifier = Modifier.weight(1f)
                    )
                    HomeQuickStatTile(
                        label = stringResource(R.string.stat_favorites),
                        count = favoriteCount,
                        icon = PixelIconType.HEART_FILLED,
                        accentColor = colors.coral,
                        accentSurface = colors.coralLight,
                        onClick = { onOpenLibraryFilter(LibraryFilter.FAVORITES) },
                        tag = "home_stat_favorites",
                        modifier = Modifier.weight(1f)
                    )
                    HomeQuickStatTile(
                        label = stringResource(R.string.stat_offline),
                        count = state.offlineReadyCount,
                        icon = PixelIconType.CLOUD_DONE,
                        accentColor = colors.mint,
                        accentSurface = colors.mintLight,
                        onClick = { onOpenLibraryFilter(LibraryFilter.OFFLINE) },
                        tag = "home_stat_offline",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 4. Quick Playlists Carousel
        if (state.playlists.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HomeSectionHeader(
                        title = stringResource(R.string.section_quick_playlists),
                        icon = PixelIconType.PLAYLISTS,
                        iconTint = colors.cyan,
                        count = state.playlists.size,
                        actionLabel = stringResource(R.string.see_all_btn),
                        onActionClick = onOpenPlaylistsTab,
                        actionTag = "home_see_all_playlists"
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

        // 5. Recent Imported Tracks
        if (imported.isNotEmpty()) {
            item {
                HomeSectionHeader(
                    title = stringResource(R.string.section_recent_tracks),
                    icon = PixelIconType.FOLDER_OPEN,
                    iconTint = colors.coral,
                    count = imported.size,
                    actionLabel = stringResource(R.string.see_all_btn),
                    onActionClick = { onOpenLibraryFilter(LibraryFilter.IMPORTED) },
                    actionTag = "home_see_all_imported"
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

        // 6. Bundled Pixel Originals
        if (bundled.isNotEmpty()) {
            item {
                HomeSectionHeader(
                    title = stringResource(R.string.section_bundled_tracks),
                    icon = PixelIconType.SPARKLE,
                    iconTint = colors.yellow,
                    count = bundled.size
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
private fun HomeQuickStatTile(
    label: String,
    count: Int,
    icon: PixelIconType,
    accentColor: Color,
    accentSurface: Color,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier
) {
    val colors = PixelTheme.colors
    PixelCard(
        containerColor = colors.surfaceCard,
        onClick = onClick,
        shadowOffset = 3.dp,
        contentPadding = PaddingValues(10.dp),
        modifier = modifier.testTag(tag)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(if (colors.isPureDark) colors.pureBlack else accentSurface)
                        .border(1.5.dp, colors.border, RoundedCornerShape(7.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    PixelIcon(
                        type = icon,
                        contentDescription = null,
                        tint = if (colors.isPureDark) colors.pureWhite else accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = count.toString(),
                    style = PixelTimerTextStyle,
                    color = colors.ink,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = colors.mutedText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun HomeSectionHeader(
    title: String,
    icon: PixelIconType,
    iconTint: Color,
    count: Int,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    actionTag: String? = null
) {
    val colors = PixelTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(colors.creamSurface)
                    .border(1.5.dp, colors.border, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                PixelIcon(
                    type = icon,
                    contentDescription = null,
                    tint = if (colors.isPureDark) colors.pureWhite else iconTint,
                    modifier = Modifier.size(17.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            PixelBadge(
                text = count.toString(),
                containerColor = colors.surfaceCard,
                contentColor = colors.ink
            )
        }

        if (actionLabel != null && onActionClick != null) {
            val recoil = rememberPixelRecoilState(enabled = true, pressedScale = 0.92f)
            val blurTap = LocalBlurTapEffect.current
            val chipShape = RoundedCornerShape(8.dp)
            Box(
                modifier = Modifier
                    .then(if (actionTag != null) Modifier.testTag(actionTag) else Modifier)
                    .pixelTapGlow(recoil.pressDepth, blurTap)
                    .graphicsLayer {
                        scaleX = recoil.scale
                        scaleY = recoil.scale
                    }
                    .minimumInteractiveComponentSize()
                    .clip(chipShape)
                    .background(colors.creamSurface)
                    .border(1.5.dp, colors.border, chipShape)
                    .clickable(
                        interactionSource = recoil.interactionSource,
                        indication = ripple(),
                        onClick = onActionClick
                    )
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.ink,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun QuickPlaylistCard(
    item: PlaylistWithTracks,
    onClick: () -> Unit
) {
    val colors = PixelTheme.colors
    val bgColor = colors.cardColors[item.playlist.colorIndex.mod(colors.cardColors.size)]
    val accentBarColor = if (colors.isPureDark) {
        colors.pureWhite
    } else {
        listOf(colors.cyan, colors.coral, colors.yellow, colors.mint)[
            item.playlist.colorIndex.mod(4)
        ]
    }

    PixelCard(
        containerColor = bgColor,
        onClick = onClick,
        contentPadding = PaddingValues(0.dp),
        modifier = Modifier
            .width(174.dp)
            .testTag("quick_playlist_${item.playlist.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .background(accentBarColor)
            )
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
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
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.tracks_count_format, item.tracks.size),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.mutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    PixelIcon(
                        type = PixelIconType.PLAY,
                        contentDescription = null,
                        tint = if (colors.isPureDark) colors.pureWhite else accentBarColor,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}
