package com.example.ui.components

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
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
                    PlaylistPixelIcons.forEachIndexed { idx, iconVec ->
                        val isSelected = selectedIcon == idx
                        val shape = RoundedCornerShape(8.dp)
                        val iconRecoil = rememberPixelRecoilState(enabled = true, pressedScale = 0.88f)
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .graphicsLayer {
                                    scaleX = iconRecoil.scale
                                    scaleY = iconRecoil.scale
                                }
                                .clip(shape)
                                .background(if (isSelected) colors.cyan else colors.folderSurface)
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
                            Icon(
                                imageVector = iconVec,
                                contentDescription = null,
                                tint = when {
                                    colors.isPureDark -> if (isSelected) PureBlack else PureWhite
                                    isSelected -> Color.White
                                    else -> colors.ink
                                },
                                modifier = Modifier.size(22.dp)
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
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .graphicsLayer {
                                    scaleX = colorRecoil.scale
                                    scaleY = colorRecoil.scale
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
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = colors.ink,
                                    modifier = Modifier.size(18.dp)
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
                    icon = Icons.Rounded.Add,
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
                                Icon(
                                    imageVector = playlistIconForIndex(item.playlist.pixelIconIndex),
                                    contentDescription = null,
                                    tint = colors.ink,
                                    modifier = Modifier.size(24.dp)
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
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = colors.mint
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
                        colors.isPureDark -> if (inPlaylist) PureWhite else PureBlack
                        inPlaylist -> colors.cyanLight
                        else -> colors.surfaceCard
                    }
                    val rowFg = when {
                        colors.isPureDark -> if (inPlaylist) PureBlack else PureWhite
                        else -> colors.ink
                    }
                    val rowSub = when {
                        colors.isPureDark -> if (inPlaylist) PureBlack else PureWhite
                        else -> colors.mutedText
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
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
                        Icon(
                            imageVector = if (inPlaylist) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = when {
                                colors.isPureDark -> rowFg
                                inPlaylist -> colors.mint
                                else -> colors.mutedText
                            }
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
