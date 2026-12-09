package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.TrackEntity
import com.example.data.model.LibraryFilter
import com.example.ui.MainUiState
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelCard
import com.example.ui.components.PixelEntranceBox
import com.example.ui.components.PixelEqualizerBars
import com.example.ui.components.PixelIcon
import com.example.ui.components.PixelIconButton
import com.example.ui.components.PixelIconType
import com.example.ui.components.TrackRowCard
import com.example.ui.components.LocalBlurTapEffect
import com.example.ui.components.pixelTapGlow
import com.example.ui.components.rememberPixelRecoilState
import com.example.ui.theme.PixelInk
import com.example.ui.theme.PixelTheme
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite

@Composable
fun LibraryScreen(
    state: MainUiState,
    onSearchChange: (String) -> Unit,
    onFilterChange: (LibraryFilter) -> Unit,
    onImportAudio: () -> Unit,
    onLinkFolder: () -> Unit,
    onSyncFoldersNow: () -> Unit,
    onPlayTrack: (TrackEntity, List<TrackEntity>) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onToggleOffline: (TrackEntity) -> Unit,
    onAddToPlaylist: (TrackEntity) -> Unit,
    onDeleteTrack: (TrackEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = PixelTheme.colors

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = {
                        Text(
                            text = stringResource(R.string.search_tracks_hint),
                            color = colors.mutedText
                        )
                    },
                    leadingIcon = {
                        PixelIcon(
                            type = PixelIconType.SEARCH,
                            contentDescription = null,
                            tint = colors.ink,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                PixelIcon(
                                    type = PixelIconType.CLEAR,
                                    contentDescription = null,
                                    tint = colors.mutedText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.cyan,
                        unfocusedBorderColor = colors.border,
                        focusedContainerColor = colors.surfaceCard,
                        unfocusedContainerColor = colors.surfaceCard,
                        focusedTextColor = colors.ink,
                        unfocusedTextColor = colors.ink
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("library_search_input")
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChipPixel(
                    label = stringResource(R.string.filter_all),
                    selected = state.libraryFilter == LibraryFilter.ALL,
                    onClick = { onFilterChange(LibraryFilter.ALL) },
                    tag = "filter_all"
                )
                FilterChipPixel(
                    label = stringResource(R.string.filter_offline),
                    selected = state.libraryFilter == LibraryFilter.OFFLINE,
                    onClick = { onFilterChange(LibraryFilter.OFFLINE) },
                    tag = "filter_offline"
                )
                FilterChipPixel(
                    label = stringResource(R.string.filter_imported),
                    selected = state.libraryFilter == LibraryFilter.IMPORTED,
                    onClick = { onFilterChange(LibraryFilter.IMPORTED) },
                    tag = "filter_imported"
                )
                FilterChipPixel(
                    label = stringResource(R.string.filter_favorites),
                    selected = state.libraryFilter == LibraryFilter.FAVORITES,
                    onClick = { onFilterChange(LibraryFilter.FAVORITES) },
                    tag = "filter_favorites"
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PixelButton(
                    text = stringResource(R.string.btn_import_audio),
                    icon = PixelIconType.ADD_CIRCLE,
                    onClick = onImportAudio,
                    containerColor = colors.coral,
                    contentColor = Color.White,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("library_import_btn")
                )
                PixelButton(
                    text = stringResource(R.string.add_watched_folder),
                    icon = PixelIconType.NEW_FOLDER,
                    onClick = onLinkFolder,
                    containerColor = colors.cyan,
                    contentColor = Color.White,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("library_link_folder_btn")
                )
                if (state.watchedFolders.isNotEmpty()) {
                    PixelIconButton(
                        icon = PixelIconType.SYNC,
                        contentDescription = stringResource(R.string.sync_folders_now),
                        onClick = onSyncFoldersNow,
                        containerColor = colors.mintLight,
                        iconTint = if (colors.isDark) colors.mint else PixelInk,
                        size = 48.dp,
                        modifier = Modifier.testTag("library_sync_now_btn")
                    )
                }
            }

            AnimatedVisibility(
                visible = state.isImporting || state.isSyncingFolders || state.isScanningDeviceAudio,
                enter = expandVertically(tween(200)) + fadeIn(tween(180)),
                exit = shrinkVertically(tween(160)) + fadeOut(tween(140))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PixelEqualizerBars(
                        isPlaying = true,
                        barCount = 4,
                        modifier = Modifier
                            .width(18.dp)
                            .height(14.dp)
                    )
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = colors.cyan,
                        strokeWidth = 2.dp
                    )
                    Text(
                        text = stringResource(
                            when {
                                state.isScanningDeviceAudio -> R.string.scanning_device_audio
                                state.isSyncingFolders -> R.string.syncing_folders
                                else -> R.string.btn_import_audio
                            }
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.mutedText
                    )
                }
            }
        }

        AnimatedContent(
            targetState = state.filteredLibraryTracks.isEmpty(),
            transitionSpec = {
                (fadeIn(tween(220)) + scaleIn(animationSpec = tween(220), initialScale = 0.96f))
                    .togetherWith(fadeOut(tween(160)) + scaleOut(animationSpec = tween(160), targetScale = 0.96f))
            },
            modifier = Modifier.weight(1f),
            label = "library_empty_vs_list"
        ) { isEmpty ->
            if (isEmpty) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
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
                                PixelIcon(
                                    type = PixelIconType.LIBRARY,
                                    contentDescription = stringResource(R.string.empty_library_title),
                                    tint = colors.ink,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                            Text(
                                text = stringResource(R.string.empty_library_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.ink,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = stringResource(R.string.empty_library_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.mutedText,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(state.filteredLibraryTracks, key = { _, it -> it.id }) { idx, track ->
                        PixelEntranceBox(index = idx, modifier = Modifier.animateItem()) {
                            TrackRowCard(
                                track = track,
                                isCurrentTrack = state.currentTrack?.id == track.id,
                                isPlaying = state.playback.isPlaying,
                                onPlayClick = { onPlayTrack(track, state.filteredLibraryTracks) },
                                onToggleFavorite = { onToggleFavorite(track.id) },
                                onToggleOffline = { onToggleOffline(track) },
                                onAddToPlaylist = { onAddToPlaylist(track) },
                                onDeleteTrack = { onDeleteTrack(track) }
                            )
                        }
                    }
                    item { Spacer(modifier = Modifier.height(12.dp)) }
                }
            }
        }
    }
}

@Composable
private fun FilterChipPixel(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String
) {
    val colors = PixelTheme.colors
    val recoil = rememberPixelRecoilState(enabled = true, pressedScale = 0.91f)
    val shape = RoundedCornerShape(8.dp)
    val targetBg = when {
        colors.isPureDark -> if (selected) colors.pureWhite else colors.pureBlack
        selected -> colors.yellow
        else -> colors.cyanLight.copy(alpha = 0.7f)
    }
    val targetText = when {
        colors.isPureDark -> if (selected) colors.pureBlack else colors.pureWhite
        selected -> PixelInk
        else -> colors.ink
    }
    val chipBg by animateColorAsState(targetValue = targetBg, animationSpec = tween(200), label = "chip_bg")
    val chipTextColor by animateColorAsState(targetValue = targetText, animationSpec = tween(200), label = "chip_fg")
    val selectedPop by animateFloatAsState(
        targetValue = if (selected) 1.04f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "chip_pop"
    )
    val blurTap = LocalBlurTapEffect.current
    Box(
        modifier = Modifier
            .testTag(tag)
            .pixelTapGlow(recoil.pressDepth, blurTap, cornerRadius = 8.dp)
            .graphicsLayer {
                scaleX = recoil.scale * selectedPop
                scaleY = recoil.scale * selectedPop
            }
            .minimumInteractiveComponentSize()
            .clip(shape)
            .background(chipBg)
            .border(if (selected) 2.dp else 1.5.dp, colors.border, shape)
            .clickable(
                interactionSource = recoil.interactionSource,
                indication = ripple(),
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = chipTextColor
        )
    }
}
