package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AudioEqPreset
import com.example.data.model.AudioFxConfig
import com.example.ui.theme.PixelInk
import com.example.ui.theme.PixelTheme
import com.example.ui.theme.PixelTimerTextStyle
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilkscreenFontFamily
import kotlin.math.abs
import kotlin.math.roundToInt

private val eqBandLabels = listOf("60Hz", "230", "910", "3.6k", "14k")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioFxBottomSheet(
    audioFx: AudioFxConfig,
    onDismiss: () -> Unit,
    onToggleEnabled: (Boolean) -> Unit,
    onSelectPreset: (AudioEqPreset) -> Unit,
    onUpdateBand: (Int, Int) -> Unit,
    onUpdateBassBoost: (Int) -> Unit,
    onSetSpeedAndPitch: (Float, Float) -> Unit,
    onReset: () -> Unit
) {
    val colors = PixelTheme.colors
    val view = LocalView.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val sheetShape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
    val sheetBg = if (colors.isPureDark) colors.pureBlack else colors.creamSurface

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.Transparent,
        dragHandle = null,
        scrimColor = Color.Black.copy(alpha = 0.62f),
        contentWindowInsets = { WindowInsets(0) }
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.BottomCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp)
                    .testTag("audio_fx_sheet")
                    .clip(sheetShape)
                    .background(sheetBg)
                    .border(3.dp, colors.border, sheetShape)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 14.dp)
            ) {
                // Chunky 8-bit drag bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 10.dp, height = 6.dp)
                            .background(if (colors.isPureDark) colors.pureWhite else colors.cyan)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .size(width = 44.dp, height = 6.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(colors.border)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .size(width = 10.dp, height = 6.dp)
                            .background(if (colors.isPureDark) colors.pureWhite else colors.coral)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Title & Master Enable + Close
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (colors.isPureDark) colors.pureBlack else colors.cyanLight)
                                .border(1.8.dp, colors.border, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            PixelIcon(
                                type = PixelIconType.EQUALIZER,
                                contentDescription = null,
                                tint = if (colors.isPureDark) colors.pureWhite else colors.cyan,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.fx_studio_title),
                            fontFamily = SilkscreenFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = colors.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val toggleShape = RoundedCornerShape(8.dp)
                        val toggleRecoil = rememberPixelRecoilState(enabled = true, pressedScale = 0.92f)
                        Box(
                            modifier = Modifier
                                .testTag("fx_master_toggle")
                                .graphicsLayer {
                                    scaleX = toggleRecoil.scale
                                    scaleY = toggleRecoil.scale
                                }
                                .minimumInteractiveComponentSize()
                                .clip(toggleShape)
                                .background(
                                    when {
                                        colors.isPureDark -> if (audioFx.enabled) colors.pureWhite else colors.pureBlack
                                        audioFx.enabled -> colors.mint
                                        else -> colors.surfaceCard
                                    }
                                )
                                .border(2.dp, colors.border, toggleShape)
                                .clickable(
                                    interactionSource = toggleRecoil.interactionSource,
                                    indication = ripple(),
                                    onClick = {
                                        view.performPixelTapHaptic()
                                        onToggleEnabled(!audioFx.enabled)
                                    }
                                )
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(
                                    if (audioFx.enabled) R.string.fx_state_on else R.string.fx_state_off
                                ),
                                fontFamily = SilkscreenFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = when {
                                    colors.isPureDark -> if (audioFx.enabled) colors.pureBlack else colors.pureWhite
                                    audioFx.enabled -> PixelInk
                                    else -> colors.mutedText
                                }
                            )
                        }

                        PixelIconButton(
                            icon = PixelIconType.CLEAR,
                            contentDescription = stringResource(R.string.btn_close),
                            onClick = onDismiss,
                            containerColor = colors.surfaceCard,
                            iconTint = colors.ink,
                            size = 44.dp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Sound Presets Carousel
                Text(
                    text = stringResource(R.string.fx_presets_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.ink
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(AudioEqPreset.entries, key = { it.name }) { preset ->
                        val selected = audioFx.preset == preset
                        val label = when (preset) {
                            AudioEqPreset.NORMAL -> stringResource(R.string.fx_preset_normal)
                            AudioEqPreset.ARCADE_8BIT -> stringResource(R.string.fx_preset_arcade)
                            AudioEqPreset.BASS_BOOST -> stringResource(R.string.fx_preset_bass)
                            AudioEqPreset.NIGHT_LOFI -> stringResource(R.string.fx_preset_lofi)
                            AudioEqPreset.VOCAL_POP -> stringResource(R.string.fx_preset_vocal)
                            AudioEqPreset.CUSTOM -> stringResource(R.string.fx_preset_custom)
                        }
                        val chipShape = RoundedCornerShape(10.dp)
                        val recoil = rememberPixelRecoilState(enabled = true, pressedScale = 0.92f)
                        Box(
                            modifier = Modifier
                                .testTag("fx_preset_${preset.name}")
                                .graphicsLayer {
                                    scaleX = recoil.scale
                                    scaleY = recoil.scale
                                }
                                .minimumInteractiveComponentSize()
                                .clip(chipShape)
                                .background(
                                    when {
                                        colors.isPureDark -> if (selected) colors.pureWhite else colors.pureBlack
                                        selected -> colors.cyan
                                        else -> colors.surfaceCard
                                    }
                                )
                                .border(2.dp, if (selected) colors.border else colors.border.copy(alpha = 0.7f), chipShape)
                                .clickable(
                                    interactionSource = recoil.interactionSource,
                                    indication = ripple(),
                                    onClick = {
                                        view.performPixelTapHaptic()
                                        onSelectPreset(preset)
                                    }
                                )
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = when {
                                    colors.isPureDark -> if (selected) colors.pureBlack else colors.pureWhite
                                    selected -> Color.White
                                    else -> colors.ink
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 5-Band Pixel Equalizer Card
                PixelCard(
                    containerColor = colors.surfaceCard,
                    shadowOffset = 3.dp,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.fx_equalizer_label),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.ink
                            )
                            PixelBadge(
                                text = "5-BAND",
                                containerColor = colors.yellowLight,
                                contentColor = if (colors.isDark) colors.yellow else PixelInk
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val bandColors = if (colors.isPureDark) {
                                listOf(colors.pureWhite, colors.pureWhite, colors.pureWhite, colors.pureWhite, colors.pureWhite)
                            } else {
                                listOf(colors.coral, colors.yellow, colors.mint, colors.cyan, colors.coral)
                            }
                            for (i in 0 until 5) {
                                val levelMb = audioFx.bandLevelsMb.getOrElse(i) { 0 }
                                PixelVerticalEqFader(
                                    label = eqBandLabels[i],
                                    levelMb = levelMb,
                                    enabled = audioFx.enabled,
                                    accentColor = bandColors[i],
                                    onLevelChange = { onUpdateBand(i, it) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Bass Boost Card
                PixelCard(
                    containerColor = colors.surfaceCard,
                    shadowOffset = 3.dp,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        val bassPercent = ((audioFx.bassBoostStrength / 1000f) * 100).roundToInt()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.fx_bass_boost_label),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.ink
                            )
                            Text(
                                text = "$bassPercent%",
                                style = PixelTimerTextStyle,
                                fontWeight = FontWeight.Bold,
                                color = if (colors.isPureDark) colors.pureWhite else colors.coral
                            )
                        }
                        PixelSeekBar(
                            value = audioFx.bassBoostStrength.toFloat(),
                            valueRange = 0f..1000f,
                            onValueChange = { onUpdateBassBoost(it.roundToInt()) },
                            onValueChangeFinished = {},
                            modifier = Modifier.testTag("fx_bass_slider")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Speed & Pitch Vibe Studio Card
                PixelCard(
                    containerColor = colors.surfaceCard,
                    shadowOffset = 3.dp,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                PixelIcon(
                                    type = PixelIconType.SPEED,
                                    contentDescription = null,
                                    tint = if (colors.isPureDark) colors.pureWhite else colors.cyan,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = stringResource(R.string.fx_speed_vibe_label),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.ink
                                )
                            }
                            Text(
                                text = String.format(java.util.Locale.US, "%.2fx", audioFx.speed),
                                style = PixelTimerTextStyle,
                                fontWeight = FontWeight.Bold,
                                color = if (colors.isPureDark) colors.pureWhite else colors.cyan
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SpeedVibePill(
                                label = stringResource(R.string.fx_vibe_chill),
                                selected = abs(audioFx.speed - 0.85f) < 0.03f && abs(audioFx.pitch - 0.90f) < 0.03f,
                                onClick = { onSetSpeedAndPitch(0.85f, 0.90f) },
                                modifier = Modifier.weight(1f)
                            )
                            SpeedVibePill(
                                label = "1.0x",
                                selected = abs(audioFx.speed - 1.0f) < 0.03f && abs(audioFx.pitch - 1.0f) < 0.03f,
                                onClick = { onSetSpeedAndPitch(1.0f, 1.0f) },
                                modifier = Modifier.weight(1f)
                            )
                            SpeedVibePill(
                                label = stringResource(R.string.fx_vibe_turbo),
                                selected = abs(audioFx.speed - 1.20f) < 0.03f && abs(audioFx.pitch - 1.12f) < 0.03f,
                                onClick = { onSetSpeedAndPitch(1.20f, 1.12f) },
                                modifier = Modifier.weight(1f)
                            )
                            SpeedVibePill(
                                label = "1.5x",
                                selected = abs(audioFx.speed - 1.50f) < 0.03f && abs(audioFx.pitch - 1.0f) < 0.03f,
                                onClick = { onSetSpeedAndPitch(1.50f, 1.0f) },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        PixelSeekBar(
                            value = audioFx.speed,
                            valueRange = 0.70f..1.80f,
                            onValueChange = { raw ->
                                val stepped = ((raw * 20f).roundToInt() / 20f).coerceIn(0.70f, 1.80f)
                                onSetSpeedAndPitch(stepped, audioFx.pitch)
                            },
                            onValueChangeFinished = {},
                            modifier = Modifier.testTag("fx_speed_slider")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PixelButton(
                        text = stringResource(R.string.fx_reset_btn),
                        onClick = onReset,
                        containerColor = colors.surfaceCard,
                        contentColor = colors.ink,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("fx_reset_btn")
                    )
                    PixelButton(
                        text = stringResource(R.string.btn_close),
                        onClick = onDismiss,
                        containerColor = colors.cyan,
                        contentColor = Color.White,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("fx_done_btn")
                    )
                }

                Spacer(modifier = Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
            }
        }
    }
}

@Composable
private fun PixelVerticalEqFader(
    label: String,
    levelMb: Int,
    enabled: Boolean,
    accentColor: Color,
    onLevelChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = PixelTheme.colors
    val view = LocalView.current
    val latestOnChange by rememberUpdatedState(onLevelChange)
    var lastBucket by remember { mutableIntStateOf(0) }
    val normalized = ((levelMb + 1500f) / 3000f).coerceIn(0f, 1f)
    val smoothNorm by animateFloatAsState(
        targetValue = normalized,
        animationSpec = tween(durationMillis = 80),
        label = "eq_fader_$label"
    )

    fun mapYToMb(yPx: Float, heightPx: Float): Int {
        if (heightPx <= 0f) return 0
        val frac = (1f - (yPx / heightPx)).coerceIn(0f, 1f)
        val rawMb = (-1500 + (frac * 3000f)).roundToInt()
        val snapped = (rawMb / 100) * 100
        val bucket = (frac * 12f).roundToInt()
        if (bucket != lastBucket) {
            lastBucket = bucket
            view.performPixelTickHaptic()
        }
        return snapped.coerceIn(-1500, 1500)
    }

    val dbVal = levelMb / 100
    val dbText = if (dbVal > 0) "+$dbVal" else "$dbVal"

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = dbText,
            style = PixelTimerTextStyle.copy(fontSize = 10.sp),
            color = if (enabled) colors.ink else colors.mutedText,
            maxLines = 1
        )
        Box(
            modifier = Modifier
                .width(48.dp)
                .height(118.dp)
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        view.performPixelTapHaptic()
                        latestOnChange(mapYToMb(offset.y, size.height.toFloat()))
                    }
                }
                .pointerInput(Unit) {
                    detectVerticalDragGestures(
                        onDragStart = { offset ->
                            latestOnChange(mapYToMb(offset.y, size.height.toFloat()))
                        },
                        onVerticalDrag = { change, _ ->
                            change.consume()
                            latestOnChange(mapYToMb(change.position.y, size.height.toFloat()))
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .width(24.dp)
                    .fillMaxSize()
            ) {
                val trackW = size.width
                val trackH = size.height
                drawRect(
                    color = if (colors.isPureDark) colors.pureBlack else colors.creamSurface,
                    topLeft = Offset.Zero,
                    size = Size(trackW, trackH)
                )

                val segments = 10
                val pad = 3.dp.toPx()
                val gap = 2.dp.toPx()
                val innerW = (trackW - pad * 2f).coerceAtLeast(4f)
                val innerH = (trackH - pad * 2f).coerceAtLeast(10f)
                val segH = ((innerH - gap * (segments - 1)) / segments).coerceAtLeast(2f)
                val activeCount = (smoothNorm * segments).roundToInt().coerceIn(0, segments)

                for (s in 0 until segments) {
                    val segY = pad + (segments - 1 - s) * (segH + gap)
                    val active = s < activeCount
                    val segColor = when {
                        colors.isPureDark -> if (active) colors.pureWhite else colors.pureBlack
                        !enabled -> if (active) colors.mutedText.copy(alpha = 0.45f) else colors.surfaceTint
                        active -> accentColor
                        else -> colors.surfaceTint
                    }
                    drawRect(
                        color = segColor,
                        topLeft = Offset(pad, segY),
                        size = Size(innerW, segH)
                    )
                }

                drawRect(
                    color = colors.border,
                    topLeft = Offset.Zero,
                    size = Size(trackW, trackH),
                    style = Stroke(width = 2.dp.toPx())
                )

                // Thumb cap
                val thumbH = 9.dp.toPx()
                val thumbY = (trackH - thumbH) * (1f - smoothNorm)
                drawRect(
                    color = if (colors.isPureDark) colors.pureWhite else colors.ink,
                    topLeft = Offset(-3.dp.toPx(), thumbY),
                    size = Size(trackW + 6.dp.toPx(), thumbH)
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.mutedText,
            maxLines = 1
        )
    }
}

@Composable
private fun SpeedVibePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = PixelTheme.colors
    val view = LocalView.current
    val recoil = rememberPixelRecoilState(enabled = true, pressedScale = 0.92f)
    val shape = RoundedCornerShape(8.dp)
    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = recoil.scale
                scaleY = recoil.scale
            }
            .minimumInteractiveComponentSize()
            .clip(shape)
            .background(
                when {
                    colors.isPureDark -> if (selected) colors.pureWhite else colors.pureBlack
                    selected -> colors.yellow
                    else -> colors.creamSurface
                }
            )
            .border(1.8.dp, colors.border, shape)
            .clickable(
                interactionSource = recoil.interactionSource,
                indication = ripple(),
                onClick = {
                    view.performPixelTapHaptic()
                    onClick()
                }
            )
            .padding(horizontal = 6.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = when {
                colors.isPureDark -> if (selected) colors.pureBlack else colors.pureWhite
                selected -> PixelInk
                else -> colors.ink
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
