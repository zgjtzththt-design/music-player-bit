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
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.AppThemeMode
import com.example.ui.MainUiState
import com.example.ui.components.CustomColorPickerDialog
import com.example.ui.components.LocalBlurTapEffect
import com.example.ui.components.PixelActionIconButton
import com.example.ui.components.PixelBadge
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelCard
import com.example.ui.components.PixelEntranceBox
import com.example.ui.components.PixelIcon
import com.example.ui.components.PixelIconButton
import com.example.ui.components.PixelIconType
import com.example.ui.components.formatFileSize
import com.example.ui.components.performPixelTapHaptic
import com.example.ui.components.performPixelTickHaptic
import com.example.ui.components.pixelTapGlow
import com.example.ui.components.rememberPixelRecoilState
import com.example.ui.navigation.SettingsSection
import com.example.ui.theme.DarkCyan
import com.example.ui.theme.DarkSkyBg
import com.example.ui.theme.DarkSurfaceCard
import com.example.ui.theme.PixelCyan
import com.example.ui.theme.PixelInk
import com.example.ui.theme.PixelSkyBg
import com.example.ui.theme.PixelTheme
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilkscreenFontFamily

@Composable
fun SettingsDetailScreen(
    section: SettingsSection,
    state: MainUiState,
    hasAudioPermission: Boolean,
    onBack: () -> Unit,
    onRequestAudioPermission: () -> Unit,
    onScanDeviceAudio: () -> Unit,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    onSetCustomBlackArgb: (Int?) -> Unit,
    onSetCustomWhiteArgb: (Int?) -> Unit,
    onResetCustomColors: () -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onToggleOfflineMode: () -> Unit,
    onToggleAutoSaveOffline: (Boolean) -> Unit,
    onToggleAutoSyncFolders: (Boolean) -> Unit,
    onToggleBlurTapEffect: (Boolean) -> Unit,
    onLinkFolder: () -> Unit,
    onSyncFoldersNow: () -> Unit,
    onRemoveFolder: (String) -> Unit,
    onClearOfflineCache: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = PixelTheme.colors
    val sectionTitle = when (section) {
        SettingsSection.APPEARANCE -> stringResource(R.string.appearance_section)
        SettingsSection.LANGUAGE -> stringResource(R.string.language_section)
        SettingsSection.LOCAL_SYNC -> stringResource(R.string.auto_sync_section)
        SettingsSection.OFFLINE_STORAGE -> stringResource(R.string.offline_storage_section)
        SettingsSection.NOTIFICATIONS -> stringResource(R.string.notif_permission_title)
        SettingsSection.ABOUT -> stringResource(R.string.about_app_title)
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Top Back Navigation Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PixelIconButton(
                icon = PixelIconType.ARROW_BACK,
                contentDescription = stringResource(R.string.cd_settings_back),
                onClick = onBack,
                containerColor = colors.surfaceCard,
                iconTint = colors.ink,
                size = 48.dp,
                modifier = Modifier.testTag("settings_detail_back")
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = sectionTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.mutedText,
                    maxLines = 1
                )
            }
        }

        when (section) {
            SettingsSection.APPEARANCE -> {
                AppearanceDetailContent(
                    state = state,
                    onSelectThemeMode = onSelectThemeMode,
                    onSetCustomBlackArgb = onSetCustomBlackArgb,
                    onSetCustomWhiteArgb = onSetCustomWhiteArgb,
                    onResetCustomColors = onResetCustomColors,
                    onToggleBlurTapEffect = onToggleBlurTapEffect,
                    modifier = Modifier.weight(1f)
                )
            }

            SettingsSection.LANGUAGE -> {
                LanguageDetailContent(
                    selectedLanguage = state.language,
                    onSelectLanguage = onSelectLanguage,
                    modifier = Modifier.weight(1f)
                )
            }

            SettingsSection.LOCAL_SYNC -> {
                LocalSyncDetailContent(
                    state = state,
                    hasAudioPermission = hasAudioPermission,
                    onRequestAudioPermission = onRequestAudioPermission,
                    onScanDeviceAudio = onScanDeviceAudio,
                    onToggleAutoSyncFolders = onToggleAutoSyncFolders,
                    onLinkFolder = onLinkFolder,
                    onSyncFoldersNow = onSyncFoldersNow,
                    onRemoveFolder = onRemoveFolder,
                    modifier = Modifier.weight(1f)
                )
            }

            SettingsSection.OFFLINE_STORAGE -> {
                OfflineStorageDetailContent(
                    state = state,
                    onToggleOfflineMode = onToggleOfflineMode,
                    onToggleAutoSaveOffline = onToggleAutoSaveOffline,
                    onClearOfflineCache = onClearOfflineCache,
                    modifier = Modifier.weight(1f)
                )
            }

            SettingsSection.NOTIFICATIONS -> {
                NotificationsDetailContent(
                    modifier = Modifier.weight(1f)
                )
            }

            SettingsSection.ABOUT -> {
                AboutAppContent(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun AppearanceDetailContent(
    state: MainUiState,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    onSetCustomBlackArgb: (Int?) -> Unit,
    onSetCustomWhiteArgb: (Int?) -> Unit,
    onResetCustomColors: () -> Unit,
    onToggleBlurTapEffect: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = PixelTheme.colors
    var editingBlackPicker by remember { mutableStateOf(false) }
    var editingWhitePicker by remember { mutableStateOf(false) }

    val blackPresets = remember {
        listOf(
            Color(0xFF18181B), // Charcoal
            Color(0xFF0D1B2A), // Obsidian Navy
            Color(0xFF231410), // Espresso Brown
            Color(0xFF0F231C), // Forest Night
            Color(0xFF1F122E), // Deep Plum
            Color(0xFF1E293B)  // Slate
        )
    }
    val whitePresets = remember {
        listOf(
            Color(0xFFFFF6E0), // Warm Cream
            Color(0xFFE6F7FF), // Ice Sky
            Color(0xFFE6FFF4), // Mint Mist
            Color(0xFFFFEBF0), // Blossom
            Color(0xFFF1EBFF), // Soft Lavender
            Color(0xFFE2E8F0)  // Soft Silver
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            PixelEntranceBox(index = 0) {
                PixelCard(containerColor = colors.surfaceCard) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = stringResource(R.string.appearance_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.mutedText
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ThemeDetailCard(
                                label = stringResource(R.string.theme_system),
                                desc = stringResource(R.string.onboarding_theme_system_desc),
                                icon = PixelIconType.SPARKLE,
                                swatchPrimary = colors.cyan,
                                swatchBg = colors.surfaceTint,
                                selected = state.themeMode == AppThemeMode.SYSTEM,
                                onClick = { onSelectThemeMode(AppThemeMode.SYSTEM) },
                                tag = "theme_option_system",
                                modifier = Modifier.weight(1f)
                            )
                            ThemeDetailCard(
                                label = stringResource(R.string.theme_light),
                                desc = stringResource(R.string.onboarding_theme_light_desc),
                                icon = PixelIconType.SUN,
                                swatchPrimary = PixelCyan,
                                swatchBg = PixelSkyBg,
                                selected = state.themeMode == AppThemeMode.LIGHT,
                                onClick = { onSelectThemeMode(AppThemeMode.LIGHT) },
                                tag = "theme_option_light",
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ThemeDetailCard(
                                label = stringResource(R.string.theme_dark),
                                desc = stringResource(R.string.onboarding_theme_dark_desc),
                                icon = PixelIconType.MOON,
                                swatchPrimary = DarkCyan,
                                swatchBg = DarkSkyBg,
                                selected = state.themeMode == AppThemeMode.DARK,
                                onClick = { onSelectThemeMode(AppThemeMode.DARK) },
                                tag = "theme_option_dark",
                                modifier = Modifier.weight(1f)
                            )
                            ThemeDetailCard(
                                label = stringResource(R.string.theme_pure_dark),
                                desc = stringResource(R.string.onboarding_theme_pure_dark_desc),
                                icon = PixelIconType.CONTRAST,
                                swatchPrimary = colors.pureWhite,
                                swatchBg = colors.pureBlack,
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

        // Black & White Color Customization Card
        item {
            PixelEntranceBox(index = 1) {
                val hasCustomBw = state.customBlackArgb != null || state.customWhiteArgb != null
                PixelCard(
                    containerColor = colors.surfaceCard,
                    modifier = Modifier.testTag("settings_bw_colors_card")
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.bw_colors_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.ink
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = stringResource(R.string.bw_colors_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.mutedText
                                )
                            }
                            if (hasCustomBw) {
                                Spacer(modifier = Modifier.width(8.dp))
                                PixelButton(
                                    text = stringResource(R.string.bw_reset_all_btn),
                                    icon = PixelIconType.CLEAR,
                                    onClick = onResetCustomColors,
                                    containerColor = if (colors.isPureDark) colors.pureWhite else colors.coralLight,
                                    contentColor = if (colors.isPureDark) colors.pureBlack else PixelInk,
                                    modifier = Modifier.testTag("reset_bw_colors_btn")
                                )
                            }
                        }

                        ColorOverrideRow(
                            label = stringResource(R.string.bw_black_label),
                            selectedArgb = state.customBlackArgb,
                            defaultColor = PureBlack,
                            presets = blackPresets,
                            onSelectArgb = onSetCustomBlackArgb,
                            onOpenCustomPicker = { editingBlackPicker = true },
                            pickerButtonTag = "custom_black_picker_btn",
                            badgeTag = "custom_black_current_badge"
                        )

                        ColorOverrideRow(
                            label = stringResource(R.string.bw_white_label),
                            selectedArgb = state.customWhiteArgb,
                            defaultColor = PureWhite,
                            presets = whitePresets,
                            onSelectArgb = onSetCustomWhiteArgb,
                            onOpenCustomPicker = { editingWhitePicker = true },
                            pickerButtonTag = "custom_white_picker_btn",
                            badgeTag = "custom_white_current_badge"
                        )
                    }
                }
            }
        }

        item {
            PixelEntranceBox(index = 2) {
                PixelCard(containerColor = colors.surfaceCard) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.blur_tap_effect_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.ink
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = stringResource(R.string.blur_tap_effect_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.mutedText
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Switch(
                                checked = state.blurTapEffect,
                                onCheckedChange = onToggleBlurTapEffect,
                                colors = pixelSwitchColors(),
                                modifier = Modifier.testTag("settings_blur_tap_effect_switch")
                            )
                        }

                        Text(
                            text = stringResource(R.string.settings_blur_preview_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.mutedText
                        )

                        PixelButton(
                            text = stringResource(R.string.settings_blur_test_btn),
                            icon = PixelIconType.SPARKLE,
                            onClick = {},
                            containerColor = colors.cyan,
                            contentColor = colors.onAccent,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_blur_test_btn")
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }

    if (editingBlackPicker) {
        CustomColorPickerDialog(
            title = stringResource(R.string.bw_picker_title_black),
            initialColor = state.customBlackArgb?.let { Color(it) } ?: PureBlack,
            defaultColor = PureBlack,
            quickPalette = blackPresets,
            onDismiss = { editingBlackPicker = false },
            onApplyColor = { argb ->
                onSetCustomBlackArgb(argb)
                editingBlackPicker = false
            }
        )
    }

    if (editingWhitePicker) {
        CustomColorPickerDialog(
            title = stringResource(R.string.bw_picker_title_white),
            initialColor = state.customWhiteArgb?.let { Color(it) } ?: PureWhite,
            defaultColor = PureWhite,
            quickPalette = whitePresets,
            onDismiss = { editingWhitePicker = false },
            onApplyColor = { argb ->
                onSetCustomWhiteArgb(argb)
                editingWhitePicker = false
            }
        )
    }
}

@Composable
private fun ColorOverrideRow(
    label: String,
    selectedArgb: Int?,
    defaultColor: Color,
    presets: List<Color>,
    onSelectArgb: (Int?) -> Unit,
    onOpenCustomPicker: () -> Unit,
    pickerButtonTag: String,
    badgeTag: String
) {
    val colors = PixelTheme.colors
    val view = LocalView.current
    val activeColor = selectedArgb?.let { Color(it) } ?: defaultColor
    val hexText = selectedArgb?.let { argb ->
        String.format("#%02X%02X%02X", (argb shr 16) and 0xFF, (argb shr 8) and 0xFF, argb and 0xFF)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (colors.isPureDark) colors.pureBlack else colors.folderSurface)
            .border(1.5.dp, colors.border, RoundedCornerShape(14.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(activeColor)
                        .border(1.5.dp, colors.border, RoundedCornerShape(8.dp))
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            PixelBadge(
                text = hexText ?: stringResource(R.string.bw_default_badge),
                containerColor = if (colors.isPureDark) colors.pureWhite else colors.surfaceCard,
                contentColor = if (colors.isPureDark) colors.pureBlack else colors.ink,
                modifier = Modifier.testTag(badgeTag)
            )
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Default swatch
            item(key = "default") {
                val isSelected = selectedArgb == null
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .background(defaultColor)
                        .border(
                            width = if (isSelected) 3.dp else 1.5.dp,
                            color = if (isSelected) colors.cyan else colors.border,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(),
                            onClick = {
                                view.performPixelTickHaptic()
                                onSelectArgb(null)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        PixelIcon(
                            type = PixelIconType.CHECK,
                            contentDescription = stringResource(R.string.bw_default_badge),
                            tint = if (defaultColor == PureBlack) PureWhite else PixelInk,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            itemsIndexed(presets) { _, preset ->
                val presetArgb = preset.toArgb()
                val isSelected = selectedArgb == presetArgb
                val checkTint = if (
                    ((presetArgb shr 16) and 0xFF) * 0.299f +
                    ((presetArgb shr 8) and 0xFF) * 0.587f +
                    (presetArgb and 0xFF) * 0.114f < 140f
                ) {
                    PureWhite
                } else {
                    PixelInk
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .background(preset)
                        .border(
                            width = if (isSelected) 3.dp else 1.5.dp,
                            color = if (isSelected) colors.cyan else colors.border,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(),
                            onClick = {
                                view.performPixelTickHaptic()
                                onSelectArgb(presetArgb)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        PixelIcon(
                            type = PixelIconType.CHECK,
                            contentDescription = null,
                            tint = checkTint,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Custom RGB Picker Button
            item(key = "custom_picker") {
                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .minimumInteractiveComponentSize()
                        .testTag(pickerButtonTag)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (colors.isPureDark) colors.pureWhite else colors.cyanLight)
                        .border(1.5.dp, colors.border, RoundedCornerShape(12.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(),
                            onClick = {
                                view.performPixelTapHaptic()
                                onOpenCustomPicker()
                            }
                        )
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PixelIcon(
                        type = PixelIconType.PALETTE,
                        contentDescription = stringResource(R.string.bw_custom_picker_btn),
                        tint = if (colors.isPureDark) colors.pureBlack else colors.ink,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(R.string.bw_custom_picker_btn),
                        fontFamily = SilkscreenFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = if (colors.isPureDark) colors.pureBlack else colors.ink
                    )
                }
            }
        }
    }
}

@Composable
private fun LanguageDetailContent(
    selectedLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = PixelTheme.colors
    val blurTap = LocalBlurTapEffect.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = stringResource(R.string.language_desc),
                style = MaterialTheme.typography.bodySmall,
                color = colors.mutedText
            )
        }

        AppLanguage.entries.forEachIndexed { idx, lang ->
            item(key = lang.code) {
                PixelEntranceBox(index = idx) {
                    val selected = selectedLanguage == lang
                    val shape = RoundedCornerShape(14.dp)
                    val langRecoil = rememberPixelRecoilState(enabled = true, pressedScale = 0.96f)
                    val targetBg = when {
                        colors.isPureDark -> if (selected) colors.pureWhite else colors.pureBlack
                        selected -> colors.cyanLight
                        else -> colors.surfaceCard
                    }
                    val targetFg = when {
                        colors.isPureDark -> if (selected) colors.pureBlack else colors.pureWhite
                        else -> colors.ink
                    }
                    val bgColor by animateColorAsState(targetBg, tween(200), label = "lang_detail_bg")
                    val fgColor by animateColorAsState(targetFg, tween(200), label = "lang_detail_fg")

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lang_option_${lang.code}")
                            .pixelTapGlow(langRecoil.pressDepth, blurTap, cornerRadius = 14.dp)
                            .graphicsLayer {
                                scaleX = langRecoil.scale
                                scaleY = langRecoil.scale
                            }
                            .minimumInteractiveComponentSize()
                            .clip(shape)
                            .background(bgColor)
                            .border(
                                width = if (selected) 2.5.dp else 2.dp,
                                color = if (selected && !colors.isPureDark) colors.cyan else colors.border,
                                shape = shape
                            )
                            .clickable(
                                interactionSource = langRecoil.interactionSource,
                                indication = ripple(),
                                onClick = { onSelectLanguage(lang) }
                            )
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = lang.nativeName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = fgColor
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            PixelBadge(
                                text = stringResource(
                                    if (lang.isRtl) R.string.onboarding_lang_rtl_tag
                                    else R.string.onboarding_lang_ltr_tag
                                ),
                                containerColor = when {
                                    colors.isPureDark -> if (selected) colors.pureBlack else colors.pureWhite
                                    selected -> colors.surfaceCard
                                    else -> colors.folderSurface
                                },
                                contentColor = when {
                                    colors.isPureDark -> if (selected) colors.pureWhite else colors.pureBlack
                                    else -> colors.ink
                                }
                            )
                        }

                        AnimatedVisibility(
                            visible = selected,
                            enter = scaleIn(initialScale = 0.5f, animationSpec = tween(180)) + fadeIn(tween(150)),
                            exit = scaleOut(targetScale = 0.5f, animationSpec = tween(120)) + fadeOut(tween(100))
                        ) {
                            PixelIcon(
                                type = PixelIconType.CHECK_CIRCLE,
                                contentDescription = null,
                                tint = if (colors.isPureDark) colors.pureBlack else colors.cyan,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun LocalSyncDetailContent(
    state: MainUiState,
    hasAudioPermission: Boolean,
    onRequestAudioPermission: () -> Unit,
    onScanDeviceAudio: () -> Unit,
    onToggleAutoSyncFolders: (Boolean) -> Unit,
    onLinkFolder: () -> Unit,
    onSyncFoldersNow: () -> Unit,
    onRemoveFolder: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = PixelTheme.colors
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            PixelEntranceBox(index = 0) {
                PixelCard(containerColor = colors.surfaceCard) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PixelIcon(
                                type = PixelIconType.MUSIC_NOTE,
                                contentDescription = null,
                                tint = colors.coral,
                                modifier = Modifier.size(22.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.device_audio_permission_title),
                                    style = MaterialTheme.typography.titleMedium,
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
                                    contentColor = if (colors.isDark && !colors.isPureDark) colors.mint else PixelInk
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
                }
            }
        }

        item {
            PixelEntranceBox(index = 1) {
                PixelCard(containerColor = colors.surfaceCard) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.auto_sync_toggle_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.ink
                                )
                                Text(
                                    text = stringResource(R.string.auto_sync_toggle_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.mutedText
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Switch(
                                checked = state.autoSyncFolders,
                                onCheckedChange = onToggleAutoSyncFolders,
                                colors = pixelSwitchColors(),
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

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun OfflineStorageDetailContent(
    state: MainUiState,
    onToggleOfflineMode: () -> Unit,
    onToggleAutoSaveOffline: (Boolean) -> Unit,
    onClearOfflineCache: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = PixelTheme.colors
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            PixelEntranceBox(index = 0) {
                PixelCard(containerColor = colors.surfaceCard) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.offline_mode_label),
                                    style = MaterialTheme.typography.titleMedium,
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
                            Spacer(modifier = Modifier.width(12.dp))
                            Switch(
                                checked = state.offlineModeOnly,
                                onCheckedChange = { onToggleOfflineMode() },
                                colors = pixelSwitchColors(checkedAccent = colors.mint),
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
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.ink
                                )
                                Text(
                                    text = stringResource(R.string.auto_cache_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.mutedText
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Switch(
                                checked = state.autoSaveOffline,
                                onCheckedChange = onToggleAutoSaveOffline,
                                colors = pixelSwitchColors(),
                                modifier = Modifier.testTag("settings_auto_cache_switch")
                            )
                        }
                    }
                }
            }
        }

        item {
            PixelEntranceBox(index = 1) {
                PixelCard(containerColor = colors.surfaceCard) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (colors.isPureDark) colors.pureBlack else colors.yellowLight)
                                .border(1.5.dp, colors.border, RoundedCornerShape(10.dp))
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = stringResource(
                                        R.string.offline_tracks_count_format,
                                        state.offlineReadyCount
                                    ),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = when {
                                        colors.isPureDark -> colors.pureWhite
                                        colors.isDark -> colors.yellow
                                        else -> colors.ink
                                    }
                                )
                                Spacer(modifier = Modifier.height(2.dp))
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

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun NotificationsDetailContent(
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
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            PixelEntranceBox(index = 0) {
                PixelCard(containerColor = colors.surfaceCard) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            PixelIcon(
                                type = PixelIconType.NOTIFICATIONS,
                                contentDescription = null,
                                tint = colors.coral,
                                modifier = Modifier.size(26.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.notif_permission_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.ink
                                )
                                Text(
                                    text = stringResource(R.string.notif_permission_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.mutedText
                                )
                            }
                        }

                        if (notifGranted) {
                            PixelBadge(
                                text = stringResource(R.string.notif_enabled_badge),
                                containerColor = if (colors.isPureDark) colors.pureWhite else colors.mintLight,
                                contentColor = when {
                                    colors.isPureDark -> colors.pureBlack
                                    colors.isDark -> colors.mint
                                    else -> PixelInk
                                }
                            )
                        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            PixelButton(
                                text = stringResource(R.string.notif_enable_btn),
                                icon = PixelIconType.NOTIFICATIONS,
                                onClick = {
                                    notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                },
                                containerColor = colors.cyan,
                                contentColor = Color.White,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("enable_notif_btn")
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeDetailCard(
    label: String,
    desc: String,
    icon: PixelIconType,
    swatchPrimary: Color,
    swatchBg: Color,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier
) {
    val colors = PixelTheme.colors
    val recoil = rememberPixelRecoilState(enabled = true, pressedScale = 0.94f)
    val shape = RoundedCornerShape(12.dp)
    val chipBg by animateColorAsState(
        targetValue = when {
            colors.isPureDark -> if (selected) colors.pureWhite else colors.pureBlack
            selected -> colors.cyanLight
            else -> colors.folderSurface
        },
        animationSpec = tween(180),
        label = "theme_detail_bg"
    )
    val chipFg = when {
        colors.isPureDark -> if (selected) colors.pureBlack else colors.pureWhite
        else -> colors.ink
    }
    val subFg = when {
        colors.isPureDark -> if (selected) colors.pureBlack else colors.pureWhite.copy(alpha = 0.8f)
        else -> colors.mutedText
    }
    val selectedPop by animateFloatAsState(
        targetValue = if (selected) 1.02f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "theme_detail_pop"
    )
    val blurTap = LocalBlurTapEffect.current

    Column(
        modifier = modifier
            .testTag(tag)
            .pixelTapGlow(recoil.pressDepth, blurTap, cornerRadius = 12.dp)
            .graphicsLayer {
                scaleX = recoil.scale * selectedPop
                scaleY = recoil.scale * selectedPop
            }
            .minimumInteractiveComponentSize()
            .clip(shape)
            .background(chipBg)
            .border(
                width = if (selected) 2.5.dp else 1.5.dp,
                color = if (selected && !colors.isPureDark) colors.cyan else colors.border,
                shape = shape
            )
            .clickable(
                interactionSource = recoil.interactionSource,
                indication = ripple(),
                onClick = onClick
            )
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(swatchBg)
                    .border(1.5.dp, colors.border, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                PixelIcon(
                    type = icon,
                    contentDescription = label,
                    tint = swatchPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }

            if (selected) {
                PixelIcon(
                    type = PixelIconType.CHECK_CIRCLE,
                    contentDescription = null,
                    tint = if (colors.isPureDark) colors.pureBlack else colors.cyan,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = chipFg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = desc,
                style = MaterialTheme.typography.labelSmall,
                color = subFg,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun pixelSwitchColors(
    checkedAccent: Color = PixelTheme.colors.cyan
) = if (PixelTheme.colors.isPureDark) {
    val c = PixelTheme.colors
    SwitchDefaults.colors(
        checkedThumbColor = c.pureBlack,
        checkedTrackColor = c.pureWhite,
        checkedBorderColor = c.pureWhite,
        uncheckedThumbColor = c.pureWhite,
        uncheckedTrackColor = c.pureBlack,
        uncheckedBorderColor = c.pureWhite
    )
} else {
    SwitchDefaults.colors(checkedTrackColor = checkedAccent)
}
