package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.AppThemeMode
import com.example.ui.MainUiState
import com.example.ui.components.PixelActionIconButton
import com.example.ui.components.PixelBadge
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelCard
import com.example.ui.components.PixelEntranceBox
import com.example.ui.components.PixelIcon
import com.example.ui.components.PixelIconType
import com.example.ui.components.formatFileSize
import com.example.ui.components.rememberPixelRecoilState
import com.example.ui.theme.PixelInk
import com.example.ui.theme.PixelTheme
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite

@Composable
fun SettingsScreen(
    state: MainUiState,
    hasAudioPermission: Boolean,
    onRequestAudioPermission: () -> Unit,
    onScanDeviceAudio: () -> Unit,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onToggleOfflineMode: () -> Unit,
    onToggleAutoSaveOffline: (Boolean) -> Unit,
    onToggleAutoSyncFolders: (Boolean) -> Unit,
    onLinkFolder: () -> Unit,
    onSyncFoldersNow: () -> Unit,
    onRemoveFolder: (String) -> Unit,
    onClearOfflineCache: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = PixelTheme.colors
    val context = LocalContext.current
    var notifGranted by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        )
    }

    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        notifGranted = granted
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineSmall,
                color = colors.ink
            )
        }

        // Appearance & Dark Mode Section
        item {
            PixelEntranceBox(index = 0) {
            PixelCard(containerColor = colors.surfaceCard) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PixelIcon(
                            type = PixelIconType.PALETTE,
                            contentDescription = null,
                            tint = colors.coral,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                text = stringResource(R.string.appearance_section),
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.ink
                            )
                            Text(
                                text = stringResource(R.string.appearance_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.mutedText
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ThemeOptionChip(
                                label = stringResource(R.string.theme_system),
                                icon = PixelIconType.SPARKLE,
                                selected = state.themeMode == AppThemeMode.SYSTEM,
                                onClick = { onSelectThemeMode(AppThemeMode.SYSTEM) },
                                tag = "theme_option_system",
                                modifier = Modifier.weight(1f)
                            )
                            ThemeOptionChip(
                                label = stringResource(R.string.theme_light),
                                icon = PixelIconType.SUN,
                                selected = state.themeMode == AppThemeMode.LIGHT,
                                onClick = { onSelectThemeMode(AppThemeMode.LIGHT) },
                                tag = "theme_option_light",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ThemeOptionChip(
                                label = stringResource(R.string.theme_dark),
                                icon = PixelIconType.MOON,
                                selected = state.themeMode == AppThemeMode.DARK,
                                onClick = { onSelectThemeMode(AppThemeMode.DARK) },
                                tag = "theme_option_dark",
                                modifier = Modifier.weight(1f)
                            )
                            ThemeOptionChip(
                                label = stringResource(R.string.theme_pure_dark),
                                icon = PixelIconType.CONTRAST,
                                selected = state.themeMode == AppThemeMode.PURE_DARK,
                                onClick = { onSelectThemeMode(AppThemeMode.PURE_DARK) },
                                tag = "theme_option_pure_dark",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
            }
        }

        // Auto-Add Local Songs Section
        item {
            PixelEntranceBox(index = 1) {
            PixelCard(containerColor = colors.surfaceCard) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PixelIcon(
                            type = PixelIconType.FOLDER_OPEN,
                            contentDescription = null,
                            tint = colors.cyan,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                text = stringResource(R.string.auto_sync_section),
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.ink
                            )
                            Text(
                                text = stringResource(R.string.auto_sync_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.mutedText
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(colors.folderSurface)
                            .border(1.5.dp, colors.border, RoundedCornerShape(8.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PixelIcon(
                                type = PixelIconType.MUSIC_NOTE,
                                contentDescription = null,
                                tint = colors.coral,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.device_audio_permission_title),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.ink
                                )
                                Text(
                                    text = stringResource(R.string.device_audio_permission_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.mutedText
                                )
                            }
                            if (hasAudioPermission) {
                                PixelBadge(
                                    text = stringResource(R.string.notif_enabled_badge),
                                    containerColor = colors.mintLight,
                                    contentColor = if (colors.isDark) colors.mint else PixelInk
                                )
                            }
                        }

                        if (hasAudioPermission) {
                            PixelButton(
                                text = stringResource(
                                    if (state.isScanningDeviceAudio) {
                                        R.string.scanning_device_audio
                                    } else {
                                        R.string.scan_device_audio_btn
                                    }
                                ),
                                icon = PixelIconType.SYNC,
                                onClick = onScanDeviceAudio,
                                enabled = !state.isScanningDeviceAudio,
                                containerColor = colors.mint,
                                contentColor = PixelInk,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_scan_device_audio_btn")
                            )
                        } else {
                            PixelButton(
                                text = stringResource(R.string.grant_audio_access_btn),
                                icon = PixelIconType.MUSIC_NOTE,
                                onClick = onRequestAudioPermission,
                                containerColor = colors.coral,
                                contentColor = Color.White,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_grant_audio_btn")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.auto_sync_toggle_title),
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.ink
                            )
                            Text(
                                text = stringResource(R.string.auto_sync_toggle_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.mutedText
                            )
                        }
                        Switch(
                            checked = state.autoSyncFolders,
                            onCheckedChange = onToggleAutoSyncFolders,
                            colors = if (colors.isPureDark) {
                                SwitchDefaults.colors(
                                    checkedThumbColor = PureBlack,
                                    checkedTrackColor = PureWhite,
                                    checkedBorderColor = PureWhite,
                                    uncheckedThumbColor = PureWhite,
                                    uncheckedTrackColor = PureBlack,
                                    uncheckedBorderColor = PureWhite
                                )
                            } else {
                                SwitchDefaults.colors(checkedTrackColor = colors.cyan)
                            },
                            modifier = Modifier.testTag("settings_auto_sync_switch")
                        )
                    }

                    if (state.watchedFolders.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(colors.folderSurface)
                                .border(1.5.dp, colors.border, RoundedCornerShape(8.dp))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.no_watched_folders),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.mutedText
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            state.watchedFolders.forEach { folder ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(colors.folderSurface)
                                        .border(1.5.dp, colors.border, RoundedCornerShape(8.dp))
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    PixelIcon(
                                        type = PixelIconType.FOLDER,
                                        contentDescription = null,
                                        tint = colors.cyan,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = folder.displayName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.ink,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    PixelActionIconButton(onClick = { onRemoveFolder(folder.uri) }) {
                                        PixelIcon(
                                            type = PixelIconType.CLEAR,
                                            contentDescription = stringResource(R.string.remove_folder_cd),
                                            tint = colors.coral,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PixelButton(
                            text = stringResource(R.string.add_watched_folder),
                            icon = PixelIconType.NEW_FOLDER,
                            onClick = onLinkFolder,
                            containerColor = colors.cyan,
                            contentColor = Color.White,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_link_folder_btn")
                        )
                        if (state.watchedFolders.isNotEmpty()) {
                            PixelButton(
                                text = stringResource(R.string.sync_folders_now),
                                icon = PixelIconType.SYNC,
                                onClick = onSyncFoldersNow,
                                enabled = !state.isSyncingFolders,
                                containerColor = colors.mint,
                                contentColor = PixelInk,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_sync_now_btn")
                            )
                        }
                    }
                }
            }
            }
        }

        // Language Switcher Section
        item {
            PixelEntranceBox(index = 2) {
            PixelCard(containerColor = colors.surfaceCard) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PixelIcon(
                            type = PixelIconType.LANGUAGE,
                            contentDescription = null,
                            tint = colors.cyan,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                text = stringResource(R.string.language_section),
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.ink
                            )
                            Text(
                                text = stringResource(R.string.language_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.mutedText
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppLanguage.entries.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                pair.forEach { lang ->
                                    val selected = state.language == lang
                                    val shape = RoundedCornerShape(8.dp)
                                    val langRecoil = rememberPixelRecoilState(enabled = true, pressedScale = 0.92f)
                                    val targetLangBg = when {
                                        colors.isPureDark -> if (selected) PureWhite else PureBlack
                                        selected -> colors.cyanLight
                                        else -> colors.surfaceCard
                                    }
                                    val targetLangFg = when {
                                        colors.isPureDark -> if (selected) PureBlack else PureWhite
                                        else -> colors.ink
                                    }
                                    val langBg by animateColorAsState(targetLangBg, tween(200), label = "lang_bg")
                                    val langFg by animateColorAsState(targetLangFg, tween(200), label = "lang_fg")
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("lang_option_${lang.code}")
                                            .graphicsLayer {
                                                scaleX = langRecoil.scale
                                                scaleY = langRecoil.scale
                                            }
                                            .minimumInteractiveComponentSize()
                                            .clip(shape)
                                            .background(langBg)
                                            .border(
                                                width = if (selected) 2.dp else 1.5.dp,
                                                color = if (selected && colors.isDark) colors.cyan else colors.border,
                                                shape = shape
                                            )
                                            .clickable(
                                                interactionSource = langRecoil.interactionSource,
                                                indication = ripple(),
                                                onClick = { onSelectLanguage(lang) }
                                            )
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = lang.nativeName,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = langFg
                                        )
                                        AnimatedVisibility(
                                            visible = selected,
                                            enter = scaleIn(initialScale = 0.5f, animationSpec = tween(180)) + fadeIn(tween(150)),
                                            exit = scaleOut(targetScale = 0.5f, animationSpec = tween(120)) + fadeOut(tween(100))
                                        ) {
                                            PixelIcon(
                                                type = PixelIconType.CHECK_CIRCLE,
                                                contentDescription = null,
                                                tint = if (colors.isPureDark) PureBlack else colors.cyan,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            }
        }

        // Offline Vault & Storage Section
        item {
            PixelEntranceBox(index = 3) {
            PixelCard(containerColor = colors.surfaceCard) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PixelIcon(
                            type = PixelIconType.STORAGE,
                            contentDescription = null,
                            tint = colors.mint,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = stringResource(R.string.offline_storage_section),
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.ink
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.offline_mode_label),
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.ink
                            )
                            Text(
                                text = stringResource(
                                    if (state.offlineModeOnly) R.string.offline_mode_on_desc
                                    else R.string.offline_mode_off_desc
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.mutedText
                            )
                        }
                        Switch(
                            checked = state.offlineModeOnly,
                            onCheckedChange = { onToggleOfflineMode() },
                            colors = if (colors.isPureDark) {
                                SwitchDefaults.colors(
                                    checkedThumbColor = PureBlack,
                                    checkedTrackColor = PureWhite,
                                    checkedBorderColor = PureWhite,
                                    uncheckedThumbColor = PureWhite,
                                    uncheckedTrackColor = PureBlack,
                                    uncheckedBorderColor = PureWhite
                                )
                            } else {
                                SwitchDefaults.colors(checkedTrackColor = colors.mint)
                            },
                            modifier = Modifier.testTag("settings_offline_mode_switch")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.auto_cache_title),
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.ink
                            )
                            Text(
                                text = stringResource(R.string.auto_cache_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.mutedText
                            )
                        }
                        Switch(
                            checked = state.autoSaveOffline,
                            onCheckedChange = onToggleAutoSaveOffline,
                            colors = if (colors.isPureDark) {
                                SwitchDefaults.colors(
                                    checkedThumbColor = PureBlack,
                                    checkedTrackColor = PureWhite,
                                    checkedBorderColor = PureWhite,
                                    uncheckedThumbColor = PureWhite,
                                    uncheckedTrackColor = PureBlack,
                                    uncheckedBorderColor = PureWhite
                                )
                            } else {
                                SwitchDefaults.colors(checkedTrackColor = colors.cyan)
                            },
                            modifier = Modifier.testTag("settings_auto_cache_switch")
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (colors.isPureDark) PureBlack else colors.yellowLight)
                            .border(1.5.dp, colors.border, RoundedCornerShape(8.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = stringResource(R.string.offline_tracks_count_format, state.offlineReadyCount),
                                style = MaterialTheme.typography.titleSmall,
                                color = when {
                                    colors.isPureDark -> PureWhite
                                    colors.isDark -> colors.yellow
                                    else -> colors.ink
                                }
                            )
                            Text(
                                text = stringResource(
                                    R.string.offline_used_format,
                                    formatFileSize(state.offlineUsedBytes)
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.mutedText
                            )
                        }
                    }

                    PixelButton(
                        text = stringResource(R.string.clear_offline_cache),
                        icon = PixelIconType.DELETE_SWEEP,
                        onClick = onClearOfflineCache,
                        enabled = state.offlineUsedBytes > 0L,
                        containerColor = colors.coral,
                        contentColor = Color.White,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("clear_cache_btn")
                    )
                }
            }
            }
        }

        // Background Media Notification Permission Card (Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            item {
                PixelEntranceBox(index = 4) {
                PixelCard(containerColor = colors.surfaceCard) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PixelIcon(
                            type = PixelIconType.NOTIFICATIONS,
                            contentDescription = null,
                            tint = colors.coral,
                            modifier = Modifier.size(22.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.notif_permission_title),
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.ink
                            )
                            Text(
                                text = stringResource(R.string.notif_permission_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.mutedText
                            )
                        }
                        if (notifGranted) {
                            PixelBadge(
                                text = stringResource(R.string.notif_enabled_badge),
                                containerColor = colors.mintLight,
                                contentColor = if (colors.isDark) colors.mint else PixelInk
                            )
                        } else {
                            PixelButton(
                                text = stringResource(R.string.notif_enable_btn),
                                onClick = {
                                    notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                },
                                containerColor = colors.cyan,
                                contentColor = Color.White,
                                modifier = Modifier.testTag("enable_notif_btn")
                            )
                        }
                    }
                }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun ThemeOptionChip(
    label: String,
    icon: PixelIconType,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier
) {
    val colors = PixelTheme.colors
    val recoil = rememberPixelRecoilState(enabled = true, pressedScale = 0.92f)
    val shape = RoundedCornerShape(10.dp)
    val chipBg by animateColorAsState(
        targetValue = when {
            colors.isPureDark -> if (selected) PureWhite else PureBlack
            selected -> colors.cyanLight
            else -> colors.folderSurface
        },
        animationSpec = tween(180),
        label = "theme_chip_bg"
    )
    val chipFg = when {
        colors.isPureDark -> if (selected) PureBlack else PureWhite
        else -> colors.ink
    }
    val chipIconTint by animateColorAsState(
        targetValue = when {
            colors.isPureDark -> if (selected) PureBlack else PureWhite
            selected -> colors.cyan
            else -> colors.mutedText
        },
        animationSpec = tween(180),
        label = "theme_chip_icon"
    )
    val selectedPop by animateFloatAsState(
        targetValue = if (selected) 1.03f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "theme_chip_pop"
    )
    Column(
        modifier = modifier
            .testTag(tag)
            .graphicsLayer {
                scaleX = recoil.scale * selectedPop
                scaleY = recoil.scale * selectedPop
            }
            .minimumInteractiveComponentSize()
            .clip(shape)
            .background(chipBg)
            .border(
                width = if (selected) 2.dp else 1.5.dp,
                color = if (selected) colors.cyan else colors.border,
                shape = shape
            )
            .clickable(
                interactionSource = recoil.interactionSource,
                indication = ripple(),
                onClick = onClick
            )
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        PixelIcon(
            type = icon,
            contentDescription = label,
            tint = chipIconTint,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = chipFg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
