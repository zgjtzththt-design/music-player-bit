package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.PlaylistEntity
import com.example.data.local.TrackEntity
import com.example.data.model.PlaylistWithTracks
import com.example.ui.theme.PixelTheme
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite

@Composable
fun CreateOrEditPlaylistDialog(
    existing: PlaylistEntity? = null,
    onDismiss: () -> Unit,
    onConfirm: (name: String, desc: String, iconIndex: Int, colorIndex: Int) -> Unit
) {
    val colors = PixelTheme.colors
    var name by remember { mutableStateOf(existing?.name.orEmpty()) }
    var description by remember { mutableStateOf(existing?.description.orEmpty()) }
    var selectedIcon by remember { mutableIntStateOf(existing?.pixelIconIndex ?: 0) }
    var selectedColor by remember { mutableIntStateOf(existing?.colorIndex ?: 0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceCard,
        title = {
            Text(
                text = stringResource(if (existing == null) R.string.new_playlist else R.string.edit_playlist),
                style = MaterialTheme.typography.headlineSmall,
                color = colors.ink
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.playlist_name_label)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("playlist_name_input")
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(stringResource(R.string.playlist_desc_label)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("playlist_desc_input")
                )
                Text(
                    text = stringResource(R.string.playlist_icon_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.ink
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    PlaylistPixelIcons.forEachIndexed { idx, pixelIconType ->
                        val isSelected = selectedIcon == idx
                        val shape = RoundedCornerShape(8.dp)
                        val iconRecoil = rememberPixelRecoilState(enabled = true, pressedScale = 0.88f)
                        val iconPop by animateFloatAsState(
                            targetValue = if (isSelected) 1.08f else 1f,
                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                            label = "dlg_icon_pop"
                        )
                        val iconBoxBg by animateColorAsState(
                            targetValue = if (isSelected) colors.cyan else colors.folderSurface,
                            animationSpec = tween(180),
                            label = "dlg_icon_bg"
                        )
                        val blurTap = LocalBlurTapEffect.current
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .pixelTapGlow(iconRecoil.pressDepth, blurTap, cornerRadius = 8.dp)
                                .graphicsLayer {
                                    scaleX = iconRecoil.scale * iconPop
                                    scaleY = iconRecoil.scale * iconPop
                                }
                                .clip(shape)
                                .background(iconBoxBg)
                                .border(
                                    width = if (isSelected) 2.dp else 1.5.dp,
                                    color = if (isSelected && colors.isDark) colors.cyan else colors.border,
                                    shape = shape
                                )
                                .clickable(
                                    interactionSource = iconRecoil.interactionSource,
                                    indication = ripple(),
                                    onClick = { selectedIcon = idx }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            PixelIcon(
                                type = pixelIconType,
                                contentDescription = null,
                                tint = when {
                                    colors.isPureDark -> if (isSelected) colors.pureBlack else colors.pureWhite
                                    isSelected -> Color.White
                                    else -> colors.ink
                                },
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                Text(
                    text = stringResource(R.string.playlist_color_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.ink
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    colors.accentColors.forEachIndexed { idx, accentColor ->
                        val isSelected = selectedColor == idx
                        val shape = RoundedCornerShape(8.dp)
                        val colorRecoil = rememberPixelRecoilState(enabled = true, pressedScale = 0.88f)
                        val swatchPop by animateFloatAsState(
                            targetValue = if (isSelected) 1.12f else 1f,
                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                            label = "dlg_swatch_pop"
                        )
                        val blurTap = LocalBlurTapEffect.current
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .pixelTapGlow(colorRecoil.pressDepth, blurTap, cornerRadius = 8.dp)
                                .graphicsLayer {
                                    scaleX = colorRecoil.scale * swatchPop
                                    scaleY = colorRecoil.scale * swatchPop
                                }
                                .clip(shape)
                                .background(accentColor)
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.5.dp,
                                    color = if (isSelected) colors.cyan else colors.border,
                                    shape = shape
                                )
                                .clickable(
                                    interactionSource = colorRecoil.interactionSource,
                                    indication = ripple(),
                                    onClick = { selectedColor = idx }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            androidx.compose.animation.AnimatedVisibility(
                                visible = isSelected,
                                enter = scaleIn(initialScale = 0.4f, animationSpec = tween(160)) + fadeIn(tween(140)),
                                exit = scaleOut(targetScale = 0.4f, animationSpec = tween(110)) + fadeOut(tween(100))
                            ) {
                                PixelIcon(
                                    type = PixelIconType.CHECK,
                                    contentDescription = null,
                                    tint = colors.ink,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            PixelButton(
                text = stringResource(if (existing == null) R.string.btn_create else R.string.btn_save),
                enabled = name.isNotBlank(),
                onClick = { onConfirm(name, description, selectedIcon, selectedColor) },
                containerColor = colors.coral,
                modifier = Modifier.testTag("playlist_confirm_btn")
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.btn_cancel), color = colors.mutedText)
            }
        }
    )
}

@Composable
fun AddToPlaylistDialog(
    track: TrackEntity,
    playlists: List<PlaylistWithTracks>,
    onDismiss: () -> Unit,
    onSelectPlaylist: (PlaylistWithTracks) -> Unit,
    onCreateNewWithTrack: () -> Unit
) {
    val colors = PixelTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceCard,
        title = {
            Column {
                Text(
                    text = stringResource(R.string.add_to_playlist),
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.ink
                )
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PixelButton(
                    text = stringResource(R.string.new_playlist),
                    icon = PixelIconType.ADD,
                    onClick = onCreateNewWithTrack,
                    containerColor = colors.cyan,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(4.dp))
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 260.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(playlists, key = { it.playlist.id }) { item ->
                        val color = colors.cardColors[item.playlist.colorIndex.mod(colors.cardColors.size)]
                        val alreadyIn = item.tracks.any { it.id == track.id }
                        PixelCard(
                            containerColor = color,
                            shadowOffset = 2.dp,
                            onClick = { onSelectPlaylist(item) }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PixelIcon(
                                    type = playlistIconForIndex(item.playlist.pixelIconIndex),
                                    contentDescription = null,
                                    tint = colors.ink,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.playlist.name,
                                        style = MaterialTheme.typography.titleSmall,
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
                                if (alreadyIn) {
                                    PixelIcon(
                                        type = PixelIconType.CHECK_CIRCLE,
                                        contentDescription = null,
                                        tint = colors.mint,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.btn_cancel), color = colors.mutedText)
            }
        }
    )
}

@Composable
fun PickSongsForPlaylistDialog(
    allTracks: List<TrackEntity>,
    existingTrackIds: Set<String>,
    onDismiss: () -> Unit,
    onToggleTrackInPlaylist: (track: TrackEntity, isCurrentlyInPlaylist: Boolean) -> Unit
) {
    val colors = PixelTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceCard,
        title = {
            Text(
                text = stringResource(R.string.add_songs),
                style = MaterialTheme.typography.headlineSmall,
                color = colors.ink
            )
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 320.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(allTracks, key = { it.id }) { track ->
                    val inPlaylist = track.id in existingTrackIds
                    val rowRecoil = rememberPixelRecoilState(enabled = true, pressedScale = 0.96f)
                    val rowBg = when {
                        colors.isPureDark -> if (inPlaylist) colors.pureWhite else colors.pureBlack
                        inPlaylist -> colors.cyanLight
                        else -> colors.surfaceCard
                    }
                    val rowFg = when {
                        colors.isPureDark -> if (inPlaylist) colors.pureBlack else colors.pureWhite
                        else -> colors.ink
                    }
                    val rowSub = when {
                        colors.isPureDark -> if (inPlaylist) colors.pureBlack else colors.pureWhite
                        else -> colors.mutedText
                    }
                    val blurTap = LocalBlurTapEffect.current
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .pixelTapGlow(rowRecoil.pressDepth, blurTap, cornerRadius = 8.dp)
                            .graphicsLayer {
                                scaleX = rowRecoil.scale
                                scaleY = rowRecoil.scale
                            }
                            .clip(RoundedCornerShape(8.dp))
                            .background(rowBg)
                            .border(1.5.dp, colors.border, RoundedCornerShape(8.dp))
                            .clickable(
                                interactionSource = rowRecoil.interactionSource,
                                indication = ripple(),
                                onClick = { onToggleTrackInPlaylist(track, inPlaylist) }
                            )
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PixelArtwork(track = track, size = 38.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = track.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = rowFg,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = track.artist,
                                style = MaterialTheme.typography.bodySmall,
                                color = rowSub,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        PixelIcon(
                            type = if (inPlaylist) PixelIconType.CHECK_CIRCLE else PixelIconType.CIRCLE_OUTLINE,
                            contentDescription = null,
                            tint = when {
                                colors.isPureDark -> rowFg
                                inPlaylist -> colors.mint
                                else -> colors.mutedText
                            },
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            PixelButton(
                text = stringResource(R.string.btn_save),
                onClick = onDismiss,
                containerColor = colors.cyan
            )
        }
    )
}
