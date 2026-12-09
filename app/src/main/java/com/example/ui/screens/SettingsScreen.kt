package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.model.AppThemeMode
import com.example.ui.MainUiState
import com.example.ui.components.LocalBlurTapEffect
import com.example.ui.components.PixelBadge
import com.example.ui.components.PixelEntranceBox
import com.example.ui.components.PixelIcon
import com.example.ui.components.PixelIconType
import com.example.ui.components.formatFileSize
import com.example.ui.components.pixelTapGlow
import com.example.ui.components.rememberPixelRecoilState
import com.example.ui.navigation.SettingsSection
import com.example.ui.theme.PixelInk
import com.example.ui.theme.PixelTheme
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite

@Composable
fun SettingsScreen(
    state: MainUiState,
    hasAudioPermission: Boolean,
    onOpenSection: (SettingsSection) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = PixelTheme.colors
    val context = LocalContext.current
    val notifGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    } else {
        true
    }

    val themeSummary = when (state.themeMode) {
        AppThemeMode.SYSTEM -> stringResource(R.string.theme_system)
        AppThemeMode.LIGHT -> stringResource(R.string.theme_light)
        AppThemeMode.DARK -> stringResource(R.string.theme_dark)
        AppThemeMode.PURE_DARK -> stringResource(R.string.theme_pure_dark)
    }
    val blurBadge = stringResource(
        if (state.blurTapEffect) R.string.settings_blur_badge_on else R.string.settings_blur_badge_off
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = colors.ink
                    )
                    PixelBadge(
                        text = stringResource(R.string.about_badge_short),
                        containerColor = if (colors.isPureDark) colors.pureWhite else colors.cyanLight,
                        contentColor = when {
                            colors.isPureDark -> colors.pureBlack
                            colors.isDark -> colors.cyan
                            else -> PixelInk
                        }
                    )
                }
                Text(
                    text = stringResource(R.string.settings_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.mutedText
                )
            }
        }

        // 1. Appearance & Theme Option
        item {
            PixelEntranceBox(index = 0) {
                SettingsOptionTile(
                    icon = PixelIconType.PALETTE,
                    title = stringResource(R.string.appearance_section),
                    subtitle = stringResource(R.string.appearance_desc),
                    badgeText = "$themeSummary • $blurBadge",
                    accentBg = if (colors.isPureDark) colors.pureWhite else colors.coralLight,
                    accentFg = if (colors.isPureDark) colors.pureBlack else colors.coral,
                    badgeBg = if (colors.isPureDark) colors.pureWhite else colors.coralLight,
                    badgeFg = when {
                        colors.isPureDark -> colors.pureBlack
                        colors.isDark -> colors.coral
                        else -> PixelInk
                    },
                    onClick = { onOpenSection(SettingsSection.APPEARANCE) },
                    testTag = "settings_option_appearance"
                )
            }
        }

        // 2. App Language Option
        item {
            PixelEntranceBox(index = 1) {
                SettingsOptionTile(
                    icon = PixelIconType.LANGUAGE,
                    title = stringResource(R.string.language_section),
                    subtitle = stringResource(R.string.language_desc),
                    badgeText = state.language.nativeName,
                    accentBg = if (colors.isPureDark) colors.pureWhite else colors.cyanLight,
                    accentFg = if (colors.isPureDark) colors.pureBlack else colors.cyan,
                    badgeBg = if (colors.isPureDark) colors.pureWhite else colors.cyanLight,
                    badgeFg = when {
                        colors.isPureDark -> colors.pureBlack
                        colors.isDark -> colors.cyan
                        else -> PixelInk
                    },
                    onClick = { onOpenSection(SettingsSection.LANGUAGE) },
                    testTag = "settings_option_language"
                )
            }
        }

        // 3. Local Audio & Auto-Sync Option
        item {
            PixelEntranceBox(index = 2) {
                val syncBadge = if (state.watchedFolders.isNotEmpty()) {
                    stringResource(R.string.settings_folders_count_format, state.watchedFolders.size)
                } else if (hasAudioPermission) {
                    stringResource(R.string.notif_enabled_badge)
                } else {
                    stringResource(R.string.grant_audio_access_btn)
                }
                SettingsOptionTile(
                    icon = PixelIconType.FOLDER_OPEN,
                    title = stringResource(R.string.auto_sync_section),
                    subtitle = stringResource(R.string.auto_sync_desc),
                    badgeText = syncBadge,
                    accentBg = if (colors.isPureDark) colors.pureWhite else colors.yellowLight,
                    accentFg = when {
                        colors.isPureDark -> colors.pureBlack
                        colors.isDark -> colors.yellow
                        else -> PixelInk
                    },
                    badgeBg = if (colors.isPureDark) colors.pureWhite else colors.yellowLight,
                    badgeFg = when {
                        colors.isPureDark -> colors.pureBlack
                        colors.isDark -> colors.yellow
                        else -> PixelInk
                    },
                    onClick = { onOpenSection(SettingsSection.LOCAL_SYNC) },
                    testTag = "settings_option_local_sync"
                )
            }
        }

        // 4. Offline Vault & Storage Option
        item {
            PixelEntranceBox(index = 3) {
                val vaultSummary = if (state.offlineUsedBytes > 0L) {
                    formatFileSize(state.offlineUsedBytes)
                } else {
                    stringResource(R.string.offline_tracks_count_format, state.offlineReadyCount)
                }
                SettingsOptionTile(
                    icon = PixelIconType.STORAGE,
                    title = stringResource(R.string.offline_storage_section),
                    subtitle = stringResource(
                        if (state.offlineModeOnly) R.string.offline_mode_on_desc else R.string.offline_mode_off_desc
                    ),
                    badgeText = vaultSummary,
                    accentBg = if (colors.isPureDark) colors.pureWhite else colors.mintLight,
                    accentFg = if (colors.isPureDark) colors.pureBlack else colors.mint,
                    badgeBg = if (colors.isPureDark) colors.pureWhite else colors.mintLight,
                    badgeFg = when {
                        colors.isPureDark -> colors.pureBlack
                        colors.isDark -> colors.mint
                        else -> PixelInk
                    },
                    onClick = { onOpenSection(SettingsSection.OFFLINE_STORAGE) },
                    testTag = "settings_option_offline_storage"
                )
            }
        }

        // 5. Background Media Notification Permission Option (Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            item {
                PixelEntranceBox(index = 4) {
                    SettingsOptionTile(
                        icon = PixelIconType.NOTIFICATIONS,
                        title = stringResource(R.string.notif_permission_title),
                        subtitle = stringResource(R.string.notif_permission_desc),
                        badgeText = stringResource(
                            if (notifGranted) R.string.notif_enabled_badge
                            else R.string.settings_notif_required_badge
                        ),
                        accentBg = if (colors.isPureDark) colors.pureWhite else colors.coralLight,
                        accentFg = if (colors.isPureDark) colors.pureBlack else colors.coral,
                        badgeBg = when {
                            colors.isPureDark -> colors.pureWhite
                            notifGranted -> colors.mintLight
                            else -> colors.coralLight
                        },
                        badgeFg = when {
                            colors.isPureDark -> colors.pureBlack
                            notifGranted && colors.isDark -> colors.mint
                            !notifGranted && colors.isDark -> colors.coral
                            else -> PixelInk
                        },
                        onClick = { onOpenSection(SettingsSection.NOTIFICATIONS) },
                        testTag = "settings_option_notifications"
                    )
                }
            }
        }

        // 6. About App Option (Version 1.0 • by xhyper)
        item {
            PixelEntranceBox(index = 5) {
                SettingsOptionTile(
                    icon = PixelIconType.SPARKLE,
                    title = stringResource(R.string.about_app_title),
                    subtitle = stringResource(R.string.about_app_subtitle),
                    badgeText = stringResource(R.string.about_badge_short),
                    accentBg = if (colors.isPureDark) colors.pureWhite else colors.cyan,
                    accentFg = if (colors.isPureDark) colors.pureBlack else colors.onAccent,
                    badgeBg = if (colors.isPureDark) colors.pureWhite else colors.yellowLight,
                    badgeFg = when {
                        colors.isPureDark -> colors.pureBlack
                        colors.isDark -> colors.yellow
                        else -> PixelInk
                    },
                    highlightBorder = !colors.isPureDark,
                    onClick = { onOpenSection(SettingsSection.ABOUT) },
                    testTag = "settings_option_about"
                )
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun SettingsOptionTile(
    icon: PixelIconType,
    title: String,
    subtitle: String,
    badgeText: String,
    accentBg: Color,
    accentFg: Color,
    badgeBg: Color,
    badgeFg: Color,
    onClick: () -> Unit,
    testTag: String,
    highlightBorder: Boolean = false
) {
    val colors = PixelTheme.colors
    val recoil = rememberPixelRecoilState(enabled = true, pressedScale = 0.965f)
    val shadowOffset = 4.dp
    val pressOffset = shadowOffset * recoil.pressDepth
    val shape = RoundedCornerShape(14.dp)
    val blurTapEffect = LocalBlurTapEffect.current

    val cardBg = if (colors.isPureDark) colors.pureBlack else colors.surfaceCard
    val borderColor = when {
        colors.isPureDark -> colors.pureWhite
        highlightBorder -> colors.cyan
        else -> colors.border
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .pixelTapGlow(recoil.pressDepth, blurTapEffect, cornerRadius = 14.dp)
            .graphicsLayer {
                scaleX = recoil.scale
                scaleY = recoil.scale
            }
            .padding(end = shadowOffset, bottom = shadowOffset)
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = shadowOffset, y = shadowOffset)
                .clip(shape)
                .background(colors.shadow)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .offset(x = pressOffset, y = pressOffset)
                .minimumInteractiveComponentSize()
                .clip(shape)
                .background(cardBg)
                .border(if (highlightBorder) 2.5.dp else 2.dp, borderColor, shape)
                .clickable(
                    interactionSource = recoil.interactionSource,
                    indication = ripple(),
                    onClick = onClick
                )
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentBg)
                    .border(
                        width = 2.dp,
                        color = if (colors.isPureDark) colors.pureWhite else colors.border,
                        shape = RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                PixelIcon(
                    type = icon,
                    contentDescription = null,
                    tint = accentFg,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.mutedText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
                PixelBadge(
                    text = badgeText,
                    containerColor = badgeBg,
                    contentColor = badgeFg
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (colors.isPureDark) colors.pureBlack else colors.folderSurface)
                    .border(1.5.dp, colors.border, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                PixelDirectionalChevron(
                    color = colors.ink,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
private fun PixelDirectionalChevron(
    color: Color,
    modifier: Modifier = Modifier
) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Canvas(modifier = modifier) {
        val cols = 5
        val rows = 7
        val cellW = size.width / cols
        val cellH = size.height / rows
        val pattern = arrayOf(
            ".#...",
            "..#..",
            "...#.",
            "....#",
            "...#.",
            "..#..",
            ".#..."
        )
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                if (pattern[r][c] == '#') {
                    val drawCol = if (isRtl) (cols - 1 - c) else c
                    drawRect(
                        color = color,
                        topLeft = Offset(drawCol * cellW, r * cellH),
                        size = Size(cellW + 0.5f, cellH + 0.5f)
                    )
                }
            }
        }
    }
}
