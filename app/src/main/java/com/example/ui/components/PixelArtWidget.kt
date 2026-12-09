package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.TrackEntity
import com.example.playback.AudioSpectrumAnalyzer
import com.example.playback.AudioSpectrumState
import com.example.ui.theme.PixelColorPalette
import com.example.ui.theme.PixelInk
import com.example.ui.theme.PixelTheme
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

enum class PixelArtScene {
    DJ_CAT,
    RETRO_TAPE,
    SYNTH_CITY
}

private const val GRID_COLS = 64
private const val GRID_ROWS = 36

@Composable
fun AnimatedPixelArtWidget(
    currentTrack: TrackEntity?,
    isPlaying: Boolean,
    hasTracks: Boolean,
    onTogglePlayPause: () -> Unit,
    onPlayFallback: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = PixelTheme.colors
    val spectrum by AudioSpectrumAnalyzer.spectrum.collectAsStateWithLifecycle()
    var selectedScene by rememberSaveable { mutableStateOf(PixelArtScene.DJ_CAT) }
    var tapBurstTrigger by remember { mutableIntStateOf(0) }
    var tapGridOrigin by remember { mutableStateOf(Pair(GRID_COLS / 2, GRID_ROWS / 2)) }

    val burstProgress = remember { Animatable(1f) }
    val stageBounce = remember { Animatable(1f) }

    LaunchedEffect(tapBurstTrigger) {
        if (tapBurstTrigger > 0) {
            stageBounce.snapTo(0.96f)
            stageBounce.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
    }

    LaunchedEffect(tapBurstTrigger) {
        if (tapBurstTrigger > 0) {
            burstProgress.snapTo(0f)
            burstProgress.animateTo(1f, tween(durationMillis = 560, easing = LinearEasing))
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "pixel_art_widget_anim")
    val animCycle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (isPlaying) 1300 else 2800,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "pixel_widget_cycle"
    )
    val twinkleCycle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pixel_widget_twinkle"
    )

    val stageCd = stringResource(R.string.cd_pixel_widget_stage)

    PixelCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_pixel_art_widget"),
        containerColor = colors.creamSurface,
        contentPadding = PaddingValues(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Retro Arcade CRT Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // 3 Frequency-Reactive Pixel LEDs (Bass, Mid, Treble)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        val ledColors = if (colors.isPureDark) {
                            listOf(colors.pureWhite, colors.pureWhite, colors.pureWhite)
                        } else {
                            listOf(colors.coral, colors.yellow, colors.mint)
                        }
                        val bandLevels = listOf(spectrum.bass, spectrum.mid, spectrum.treble)
                        ledColors.forEachIndexed { idx, ledColor ->
                            val pulse = if (isPlaying) {
                                (0.45f + bandLevels[idx] * 0.55f).coerceIn(0.45f, 1f)
                            } else {
                                0.5f
                            }
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(ledColor.copy(alpha = pulse))
                                    .border(1.dp, colors.border)
                            )
                        }
                    }
                    Text(
                        text = stringResource(R.string.pixel_widget_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.ink,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                PixelBadge(
                    text = stringResource(
                        if (isPlaying) R.string.pixel_widget_playing else R.string.pixel_widget_idle
                    ),
                    containerColor = when {
                        colors.isPureDark -> if (isPlaying) colors.pureWhite else colors.pureBlack
                        isPlaying -> colors.mintLight
                        else -> colors.yellowLight
                    },
                    contentColor = when {
                        colors.isPureDark -> if (isPlaying) colors.pureBlack else colors.pureWhite
                        isPlaying && colors.isDark -> colors.mint
                        !isPlaying && colors.isDark -> colors.yellow
                        else -> PixelInk
                    }
                )
            }

            // Interactive 64x36 High-Detail Frequency-Reactive Pixel Art Stage
            val stageShape = RoundedCornerShape(12.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(202.dp)
                    .graphicsLayer {
                        val beatScale = if (isPlaying) 1f + spectrum.beatPulse * 0.012f else 1f
                        scaleX = stageBounce.value * beatScale
                        scaleY = stageBounce.value * beatScale
                    }
                    .clip(stageShape)
                    .background(if (colors.isPureDark) colors.pureBlack else Color(0xFF0A111E))
                    .border(2.dp, colors.border, stageShape)
                    .semantics {
                        contentDescription = stageCd
                        role = Role.Button
                    }
                    .testTag("pixel_widget_stage_canvas")
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            val gx = ((offset.x / size.width.coerceAtLeast(1)) * GRID_COLS)
                                .roundToInt()
                                .coerceIn(4, GRID_COLS - 5)
                            val gy = ((offset.y / size.height.coerceAtLeast(1)) * GRID_ROWS)
                                .roundToInt()
                                .coerceIn(4, GRID_ROWS - 5)
                            tapGridOrigin = gx to gy
                            tapBurstTrigger++
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cols = GRID_COLS
                    val rows = GRID_ROWS
                    val cellW = size.width / cols.toFloat()
                    val cellH = size.height / rows.toFloat()

                    when (selectedScene) {
                        PixelArtScene.DJ_CAT -> drawDjCatScene(
                            cols = cols,
                            rows = rows,
                            cellW = cellW,
                            cellH = cellH,
                            cycle = animCycle,
                            twinkle = twinkleCycle,
                            isPlaying = isPlaying,
                            spectrum = spectrum,
                            colors = colors
                        )
                        PixelArtScene.RETRO_TAPE -> drawRetroTapeScene(
                            cols = cols,
                            rows = rows,
                            cellW = cellW,
                            cellH = cellH,
                            cycle = animCycle,
                            twinkle = twinkleCycle,
                            isPlaying = isPlaying,
                            spectrum = spectrum,
                            colors = colors
                        )
                        PixelArtScene.SYNTH_CITY -> drawSynthCityScene(
                            cols = cols,
                            rows = rows,
                            cellW = cellW,
                            cellH = cellH,
                            cycle = animCycle,
                            twinkle = twinkleCycle,
                            isPlaying = isPlaying,
                            spectrum = spectrum,
                            colors = colors
                        )
                    }

                    // CRT subtle scanlines
                    val scanColor = Color.Black.copy(alpha = if (colors.isPureDark) 0f else 0.08f)
                    if (scanColor.alpha > 0f) {
                        for (r in 0 until rows step 2) {
                            drawRect(
                                color = scanColor,
                                topLeft = Offset(0f, r * cellH),
                                size = Size(size.width, cellH * 0.30f)
                            )
                        }
                    }

                    // Tap pixel sparkle burst overlay
                    val burst = burstProgress.value
                    if (burst < 0.99f) {
                        val (ox, oy) = tapGridOrigin
                        val radius = (1f + burst * 9f).roundToInt()
                        val sparkleColor = when {
                            colors.isPureDark -> colors.pureWhite
                            burst < 0.40f -> colors.yellow
                            burst < 0.70f -> colors.coral
                            else -> colors.cyan
                        }
                        val dirs = listOf(
                            1 to 0, -1 to 0, 0 to 1, 0 to -1,
                            1 to 1, -1 to 1, 1 to -1, -1 to -1
                        )
                        dirs.forEach { (dx, dy) ->
                            val px = ox + dx * radius
                            val py = oy + dy * radius
                            if (px in 0 until cols && py in 0 until rows) {
                                drawPixel(px, py, cellW, cellH, sparkleColor.copy(alpha = 1f - burst))
                            }
                            val innerR = (radius * 0.55f).roundToInt()
                            val px2 = ox + dx * innerR
                            val py2 = oy + dy * innerR
                            if (px2 in 0 until cols && py2 in 0 until rows) {
                                drawPixel(px2, py2, cellW, cellH, sparkleColor.copy(alpha = (1f - burst) * 0.75f))
                            }
                        }
                        if (burst < 0.55f) {
                            drawPixelRect(ox - 1, oy, 3, 1, cellW, cellH, if (colors.isPureDark) colors.pureWhite else colors.coral)
                            drawPixelRect(ox, oy - 1, 1, 3, cellW, cellH, if (colors.isPureDark) colors.pureWhite else colors.coral)
                        }
                    }
                }

                // Subtle top-end tap hint pill
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            if (colors.isPureDark) colors.pureBlack.copy(alpha = 0.85f)
                            else Color(0xFF0B111C).copy(alpha = 0.72f)
                        )
                        .border(1.dp, if (colors.isPureDark) colors.pureWhite else colors.cyan.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = stringResource(R.string.pixel_widget_tap_hint),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (colors.isPureDark) colors.pureWhite else Color.White.copy(alpha = 0.88f)
                    )
                }
            }

            // Scene Selector Chips (3 interactive 8-bit modes)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SceneChip(
                    label = stringResource(R.string.pixel_widget_scene_dj),
                    icon = PixelIconType.HEADPHONES,
                    selected = selectedScene == PixelArtScene.DJ_CAT,
                    onClick = { selectedScene = PixelArtScene.DJ_CAT },
                    tag = "pixel_scene_dj",
                    modifier = Modifier.weight(1f)
                )
                SceneChip(
                    label = stringResource(R.string.pixel_widget_scene_tape),
                    icon = PixelIconType.ALBUM,
                    selected = selectedScene == PixelArtScene.RETRO_TAPE,
                    onClick = { selectedScene = PixelArtScene.RETRO_TAPE },
                    tag = "pixel_scene_tape",
                    modifier = Modifier.weight(1f)
                )
                SceneChip(
                    label = stringResource(R.string.pixel_widget_scene_city),
                    icon = PixelIconType.SPARKLE,
                    selected = selectedScene == PixelArtScene.SYNTH_CITY,
                    onClick = { selectedScene = PixelArtScene.SYNTH_CITY },
                    tag = "pixel_scene_city",
                    modifier = Modifier.weight(1f)
                )
            }

            // Compact Live Deck Strip with Real-Time Spectrum Mini Equalizer & Quick Play/Pause
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(9.dp))
                    .background(colors.folderSurface)
                    .border(1.5.dp, colors.border, RoundedCornerShape(9.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LiveSpectrumMiniBars(
                    isPlaying = isPlaying,
                    spectrum = spectrum,
                    modifier = Modifier.size(width = 34.dp, height = 22.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = currentTrack?.title ?: stringResource(R.string.pixel_widget_ready_prompt),
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.ink,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (currentTrack != null) {
                        Text(
                            text = currentTrack.artist,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.mutedText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                PixelIconButton(
                    icon = if (isPlaying) PixelIconType.PAUSE else PixelIconType.PLAY,
                    contentDescription = stringResource(if (isPlaying) R.string.cd_pause else R.string.cd_play),
                    onClick = {
                        if (currentTrack != null) {
                            onTogglePlayPause()
                        } else if (hasTracks) {
                            onPlayFallback()
                        }
                    },
                    containerColor = if (isPlaying) colors.coral else colors.cyan,
                    iconTint = Color.White,
                    size = 48.dp,
                    modifier = Modifier.testTag("pixel_widget_play_btn")
                )
            }
        }
    }
}

@Composable
private fun LiveSpectrumMiniBars(
    isPlaying: Boolean,
    spectrum: AudioSpectrumState,
    modifier: Modifier = Modifier
) {
    val colors = PixelTheme.colors
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Canvas(modifier = modifier) {
        val barCount = 6
        val gap = size.width * 0.08f
        val barWidth = (size.width - gap * (barCount - 1)) / barCount
        val blockCount = 6
        val blockGap = size.height * 0.06f
        val blockHeight = (size.height - blockGap * (blockCount - 1)) / blockCount

        val barColors = if (colors.isPureDark) {
            listOf(colors.pureWhite)
        } else {
            listOf(colors.cyan, colors.coral, colors.yellow, colors.mint, colors.cyan, colors.coral)
        }

        for (i in 0 until barCount) {
            val bandIdx = (i * 2).coerceIn(0, spectrum.bands.lastIndex)
            val level = if (isPlaying) spectrum.bands[bandIdx] else 0f
            val activeBlocks = if (isPlaying) {
                (1 + (level * (blockCount - 1)).roundToInt()).coerceIn(1, blockCount)
            } else {
                1 + (i % 2)
            }
            val visualIdx = if (isRtl) (barCount - 1 - i) else i
            val x = visualIdx * (barWidth + gap)
            val c = barColors[i % barColors.size]
            for (b in 0 until activeBlocks) {
                val y = size.height - (b + 1) * blockHeight - b * blockGap
                drawRect(
                    color = c,
                    topLeft = Offset(x, y),
                    size = Size(barWidth, blockHeight)
                )
            }
        }
    }
}

@Composable
private fun SceneChip(
    label: String,
    icon: PixelIconType,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier
) {
    val colors = PixelTheme.colors
    val recoil = rememberPixelRecoilState(enabled = true, pressedScale = 0.92f)
    val blurTap = LocalBlurTapEffect.current
    val shape = RoundedCornerShape(8.dp)

    val bg by animateColorAsState(
        targetValue = when {
            colors.isPureDark -> if (selected) colors.pureWhite else colors.pureBlack
            selected -> colors.cyanLight
            else -> colors.surfaceCard
        },
        animationSpec = tween(160),
        label = "scene_chip_bg"
    )
    val fg = when {
        colors.isPureDark -> if (selected) colors.pureBlack else colors.pureWhite
        else -> colors.ink
    }
    val iconTint = when {
        colors.isPureDark -> if (selected) colors.pureBlack else colors.pureWhite
        selected -> colors.cyan
        else -> colors.mutedText
    }

    Row(
        modifier = modifier
            .testTag(tag)
            .pixelTapGlow(recoil.pressDepth, blurTap)
            .graphicsLayer {
                scaleX = recoil.scale
                scaleY = recoil.scale
            }
            .minimumInteractiveComponentSize()
            .height(48.dp)
            .clip(shape)
            .background(bg)
            .border(
                width = if (selected) 2.dp else 1.5.dp,
                color = if (selected && !colors.isPureDark) colors.cyan else colors.border,
                shape = shape
            )
            .clickable(
                interactionSource = recoil.interactionSource,
                indication = ripple(),
                onClick = onClick
            )
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        PixelIcon(
            type = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(15.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = fg,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun DrawScope.drawPixel(
    gx: Int,
    gy: Int,
    cellW: Float,
    cellH: Float,
    color: Color
) {
    drawRect(
        color = color,
        topLeft = Offset(gx * cellW, gy * cellH),
        size = Size(cellW + 0.6f, cellH + 0.6f)
    )
}

private fun DrawScope.drawPixelRect(
    gx: Int,
    gy: Int,
    w: Int,
    h: Int,
    cellW: Float,
    cellH: Float,
    color: Color
) {
    if (w <= 0 || h <= 0) return
    drawRect(
        color = color,
        topLeft = Offset(gx * cellW, gy * cellH),
        size = Size(w * cellW + 0.6f, h * cellH + 0.6f)
    )
}

private fun DrawScope.drawStarField(
    cols: Int,
    maxRow: Int,
    cellW: Float,
    cellH: Float,
    twinkle: Float,
    trebleBoost: Float,
    pureDark: Boolean,
    starPrimary: Color,
    starSecondary: Color
) {
    val stars = listOf(
        Triple(4, 3, 0f), Triple(11, 6, 1.1f), Triple(17, 2, 2.3f),
        Triple(23, 5, 0.4f), Triple(41, 3, 1.8f), Triple(47, 7, 2.9f),
        Triple(54, 2, 0.9f), Triple(59, 6, 3.6f), Triple(8, 12, 2.1f),
        Triple(56, 11, 1.4f), Triple(29, 1, 2.7f), Triple(35, 3, 0.2f)
    )
    stars.forEachIndexed { idx, (sx, sy, offset) ->
        if (sx < cols - 1 && sy < maxRow - 1) {
            val wave = (sin(twinkle + offset) + 1f) * 0.5f
            val brightness = (0.25f + 0.50f * wave + trebleBoost * 0.35f).coerceIn(0f, 1f)
            val color = if (idx % 2 == 0) starPrimary else starSecondary
            val c = if (pureDark) {
                starPrimary.copy(alpha = if (brightness > 0.45f) 1f else 0.35f)
            } else {
                color.copy(alpha = brightness)
            }
            drawPixel(sx, sy, cellW, cellH, c)
            // Sparkling 4-arm pixel star cross when treble hits or peak twinkle
            if ((trebleBoost > 0.38f && idx % 2 == 0) || wave > 0.85f) {
                val halo = c.copy(alpha = c.alpha * 0.55f)
                if (sx - 1 >= 0) drawPixel(sx - 1, sy, cellW, cellH, halo)
                if (sx + 1 < cols) drawPixel(sx + 1, sy, cellW, cellH, halo)
                if (sy - 1 >= 0) drawPixel(sx, sy - 1, cellW, cellH, halo)
                if (sy + 1 < maxRow) drawPixel(sx, sy + 1, cellW, cellH, halo)
            }
        }
    }
}

private fun DrawScope.drawDjCatScene(
    cols: Int,
    rows: Int,
    cellW: Float,
    cellH: Float,
    cycle: Float,
    twinkle: Float,
    isPlaying: Boolean,
    spectrum: AudioSpectrumState,
    colors: PixelColorPalette
) {
    val pure = colors.isPureDark
    val bgNight = if (pure) colors.pureBlack else Color(0xFF0A1222)
    val bgUpper = if (pure) colors.pureBlack else Color(0xFF101C33)
    val bgFloor = if (pure) colors.pureBlack else Color(0xFF16243E)

    val catOutline = if (pure) colors.pureWhite else Color(0xFF5A3E2B)
    val catFur = if (pure) colors.pureWhite else Color(0xFFFFF4DA)
    val catShade = if (pure) colors.pureWhite else Color(0xFFF2CC96)
    val headphoneBand = if (pure) colors.pureWhite else colors.cyan
    val accentCoral = if (pure) colors.pureWhite else colors.coral
    val accentYellow = if (pure) colors.pureWhite else colors.yellow
    val accentMint = if (pure) colors.pureWhite else colors.mint
    val deskBody = if (pure) colors.pureBlack else Color(0xFF23324D)
    val deskHighlight = if (pure) colors.pureWhite else Color(0xFF3B4F75)
    val vinylColor = if (pure) colors.pureBlack else Color(0xFF0B0F18)
    val speakerCabinet = if (pure) colors.pureBlack else Color(0xFF1D2940)

    val bass = if (isPlaying) spectrum.bass else 0f
    val mid = if (isPlaying) spectrum.mid else 0f
    val treble = if (isPlaying) spectrum.treble else 0f
    val beat = if (isPlaying) spectrum.beatPulse else 0f

    // 1. Studio Backdrop + Beat-Reactive Stage Spotlights
    drawRect(bgNight)
    drawPixelRect(0, 0, cols, 12, cellW, cellH, bgUpper)
    drawPixelRect(0, 25, cols, rows - 25, cellW, cellH, bgFloor)
    drawPixelRect(
        0, 25, cols, 1, cellW, cellH,
        if (pure) colors.pureWhite else headphoneBand.copy(alpha = 0.28f + bass * 0.55f)
    )

    if (!pure && isPlaying && (bass > 0.15f || beat > 0.15f)) {
        val spotAlpha = (0.08f + bass * 0.14f + beat * 0.12f).coerceIn(0f, 0.30f)
        for (y in 0 until 24) {
            val spread = 2 + y / 3
            drawPixelRect((14 - spread / 2).coerceAtLeast(0), y, spread, 1, cellW, cellH, headphoneBand.copy(alpha = spotAlpha))
            drawPixelRect((50 - spread / 2).coerceAtLeast(0), y, spread, 1, cellW, cellH, accentCoral.copy(alpha = spotAlpha))
        }
    }

    drawStarField(cols, 18, cellW, cellH, twinkle, treble, pure, accentYellow, headphoneBand)

    // 2. Left & Right Bass-Thumping Studio Monitor Speakers (x=2..9 and x=54..61, y=11..25)
    val wooferExpand = isPlaying && (bass > 0.42f || beat > 0.48f)
    listOf(2, 54).forEach { sx ->
        drawPixelRect(sx, 11, 8, 14, cellW, cellH, speakerCabinet)
        if (pure) {
            drawPixelRect(sx, 11, 8, 1, cellW, cellH, colors.pureWhite)
            drawPixelRect(sx, 24, 8, 1, cellW, cellH, colors.pureWhite)
            drawPixelRect(sx, 11, 1, 14, cellW, cellH, colors.pureWhite)
            drawPixelRect(sx + 7, 11, 1, 14, cellW, cellH, colors.pureWhite)
        } else {
            drawPixelRect(sx, 11, 8, 1, cellW, cellH, deskHighlight)
            drawPixelRect(sx + 1, 12, 6, 12, cellW, cellH, Color(0xFF131B2B))
        }

        // Top Tweeter Cone (pulses with Treble)
        val tweeterGlow = if (pure) colors.pureWhite else if (treble > 0.35f) accentYellow else headphoneBand
        drawPixelRect(sx + 3, 13, 2, 2, cellW, cellH, tweeterGlow)
        if (isPlaying && treble > 0.42f) {
            drawPixel(sx + 2, 13, cellW, cellH, tweeterGlow.copy(alpha = 0.6f))
            drawPixel(sx + 5, 13, cellW, cellH, tweeterGlow.copy(alpha = 0.6f))
        }

        // Bottom Woofer Cone (expands with Bass / Beat!)
        val coneColor = if (pure) colors.pureWhite else if (wooferExpand) accentCoral else headphoneBand
        if (wooferExpand) {
            drawPixelRect(sx + 1, 17, 6, 6, cellW, cellH, coneColor)
            drawPixelRect(sx + 2, 18, 4, 4, cellW, cellH, Color(0xFF0A101B))
            drawPixelRect(sx + 3, 19, 2, 2, cellW, cellH, if (pure) colors.pureWhite else accentYellow)
        } else {
            drawPixelRect(sx + 2, 18, 4, 4, cellW, cellH, coneColor)
            drawPixelRect(sx + 3, 19, 2, 2, cellW, cellH, if (pure) colors.pureBlack else Color(0xFF0A101B))
        }
    }

    // 3. Detailed DJ Cat Sprite (centered at cx=25, width=14, height=13)
    val bobOffset = if (isPlaying) {
        ((bass * 1.4f + beat * 1.1f).roundToInt()).coerceIn(0, 2)
    } else {
        if (((cycle * 2f).toInt() % 2) == 1) 1 else 0
    }
    val blink = !isPlaying && cycle > 0.88f
    val happySquint = isPlaying && beat > 0.62f

    val cx = 25
    val cy = 3 + bobOffset

    // Over-ear DJ Headphone Arch
    drawPixelRect(cx + 3, cy, 8, 1, cellW, cellH, headphoneBand)
    drawPixelRect(cx + 2, cy + 1, 2, 1, cellW, cellH, headphoneBand)
    drawPixelRect(cx + 10, cy + 1, 2, 1, cellW, cellH, headphoneBand)
    drawPixel(cx + 1, cy + 2, cellW, cellH, headphoneBand)
    drawPixel(cx + 12, cy + 2, cellW, cellH, headphoneBand)

    // Cat Ears with Shading & Pink Inner Ear
    drawPixelRect(cx + 2, cy + 2, 2, 2, cellW, cellH, catFur)
    drawPixelRect(cx + 10, cy + 2, 2, 2, cellW, cellH, catFur)
    drawPixel(cx + 3, cy + 3, cellW, cellH, accentCoral)
    drawPixel(cx + 10, cy + 3, cellW, cellH, accentCoral)

    // Cat Head Contour & Fur Fill
    drawPixelRect(cx + 2, cy + 4, 10, 6, cellW, cellH, catFur)
    drawPixelRect(cx + 3, cy + 3, 8, 1, cellW, cellH, catFur)
    // Lower jaw cheek shading
    drawPixelRect(cx + 2, cy + 9, 10, 1, cellW, cellH, catShade)
    if (!pure) {
        drawPixel(cx + 3, cy + 8, cellW, cellH, accentCoral.copy(alpha = 0.6f))
        drawPixel(cx + 10, cy + 8, cellW, cellH, accentCoral.copy(alpha = 0.6f))
    }

    // Glowing Headphone Earcups (flash brighter on bass/beat!)
    val cupColor = if (pure) colors.pureWhite else if (bass > 0.45f || beat > 0.45f) accentYellow else accentCoral
    drawPixelRect(cx, cy + 4, 2, 4, cellW, cellH, cupColor)
    drawPixelRect(cx + 12, cy + 4, 2, 4, cellW, cellH, cupColor)
    drawPixelRect(cx + 1, cy + 5, 1, 2, cellW, cellH, headphoneBand)
    drawPixelRect(cx + 12, cy + 5, 1, 2, cellW, cellH, headphoneBand)

    // Whiskers
    drawPixel(cx + 2, cy + 7, cellW, cellH, catOutline)
    drawPixel(cx + 11, cy + 7, cellW, cellH, catOutline)

    // Expressive Eyes & Nose
    val eyeColor = if (pure) colors.pureBlack else PixelInk
    when {
        blink -> {
            drawPixelRect(cx + 4, cy + 6, 2, 1, cellW, cellH, catShade)
            drawPixelRect(cx + 8, cy + 6, 2, 1, cellW, cellH, catShade)
        }
        happySquint -> {
            // Cute arcade "^  ^" beat-drop eyes
            drawPixel(cx + 4, cy + 6, cellW, cellH, eyeColor)
            drawPixel(cx + 5, cy + 5, cellW, cellH, eyeColor)
            drawPixel(cx + 6, cy + 6, cellW, cellH, eyeColor)
            drawPixel(cx + 8, cy + 6, cellW, cellH, eyeColor)
            drawPixel(cx + 9, cy + 5, cellW, cellH, eyeColor)
            drawPixel(cx + 10, cy + 6, cellW, cellH, eyeColor)
        }
        else -> {
            drawPixelRect(cx + 4, cy + 5, 2, 2, cellW, cellH, eyeColor)
            drawPixelRect(cx + 8, cy + 5, 2, 2, cellW, cellH, eyeColor)
            // Eye shine glints
            drawPixel(cx + 4, cy + 5, cellW, cellH, colors.pureWhite)
            drawPixel(cx + 8, cy + 5, cellW, cellH, colors.pureWhite)
        }
    }
    // Nose & cute ":3" smile
    drawPixelRect(cx + 6, cy + 7, 2, 1, cellW, cellH, accentCoral)
    drawPixel(cx + 5, cy + 8, cellW, cellH, eyeColor)
    drawPixel(cx + 8, cy + 8, cellW, cellH, eyeColor)

    // Cat Torso / Hoodie & Beat-Sync Paws
    drawPixelRect(cx + 3, cy + 10, 8, 4, cellW, cellH, if (pure) colors.pureWhite else headphoneBand)
    drawPixelRect(cx + 5, cy + 10, 4, 4, cellW, cellH, catShade)
    val leftPawLift = if (isPlaying && (((cycle * 4f).toInt() % 2 == 0) || beat > 0.55f)) 1 else 0
    val rightPawLift = if (isPlaying && (((cycle * 4f).toInt() % 2 == 1) || bass > 0.55f)) 1 else 0
    drawPixelRect(cx - 2, cy + 13 - leftPawLift, 4, 2, cellW, cellH, catFur)
    drawPixelRect(cx + 12, cy + 13 - rightPawLift, 4, 2, cellW, cellH, catFur)

    // 4. Pro DJ Console & Dual Spinning Vinyl Turntables (x=12..51, y=16..24)
    drawPixelRect(12, 16, 40, 8, cellW, cellH, deskBody)
    drawPixelRect(12, 16, 40, 1, cellW, cellH, deskHighlight)
    if (pure) {
        drawPixelRect(12, 23, 40, 1, cellW, cellH, colors.pureWhite)
        drawPixelRect(12, 16, 1, 8, cellW, cellH, colors.pureWhite)
        drawPixelRect(51, 16, 1, 8, cellW, cellH, colors.pureWhite)
    }

    val spinFrame = if (isPlaying) ((cycle * 8f).toInt() % 4) else 0
    listOf(14, 41).forEachIndexed { idx, vx ->
        // Turntable Platter Base
        drawPixelRect(vx, 17, 9, 6, cellW, cellH, if (pure) colors.pureWhite else Color(0xFF151E30))
        drawPixelRect(vx + 1, 18, 7, 4, cellW, cellH, vinylColor)
        // Vinyl Center Label
        drawPixelRect(vx + 4, 19, 1, 2, cellW, cellH, accentCoral)
        // Rotating Glint Dot
        val glints = listOf(1 to 1, 6 to 1, 6 to 4, 1 to 4)
        val (gx, gy) = glints[(spinFrame + idx * 2) % 4]
        drawPixel(vx + gx, 17 + gy, cellW, cellH, headphoneBand)
        // Metallic Tonearm
        val armX = if (idx == 0) vx + 8 else vx
        drawPixelRect(armX, 17, 1, 4, cellW, cellH, if (pure) colors.pureBlack else accentYellow)
    }

    // Center Mixer with Live Frequency Meters (Bass L, Treble R)
    drawPixelRect(25, 17, 14, 6, cellW, cellH, if (pure) colors.pureBlack else Color(0xFF121A2A))
    val leftMeter = if (isPlaying) (1 + (bass * 4f).roundToInt()).coerceIn(1, 4) else 1
    val rightMeter = if (isPlaying) (1 + (treble * 4f).roundToInt()).coerceIn(1, 4) else 1
    for (m in 0 until leftMeter) {
        drawPixel(27, 21 - m, cellW, cellH, if (pure) colors.pureWhite else if (m == 3) accentCoral else accentMint)
    }
    for (m in 0 until rightMeter) {
        drawPixel(36, 21 - m, cellW, cellH, if (pure) colors.pureWhite else if (m == 3) accentCoral else headphoneBand)
    }
    // Crossfader sliding with Mid energy
    val faderPos = 29 + (if (isPlaying) (mid * 5f).roundToInt().coerceIn(0, 5) else 2)
    drawPixelRect(29, 21, 6, 1, cellW, cellH, if (pure) colors.pureWhite else deskHighlight)
    drawPixelRect(faderPos, 20, 1, 3, cellW, cellH, accentYellow)

    // 5. Treble-Synced Floating Music Notes
    if (isPlaying && (spectrum.energy > 0.08f || mid > 0.08f)) {
        val liftA = ((cycle * 8f + treble * 4f).toInt() % 8)
        val liftB = ((cycle * 8f + mid * 4f + 4).toInt() % 8)
        val ny1 = (11 - liftA).coerceIn(2, 11)
        val ny2 = (12 - liftB).coerceIn(2, 12)
        // Note Left
        drawPixelRect(16, ny1, 2, 1, cellW, cellH, accentYellow)
        drawPixel(16, ny1 + 1, cellW, cellH, accentYellow)
        drawPixelRect(15, ny1 + 2, 2, 1, cellW, cellH, accentYellow)
        // Note Right
        drawPixelRect(46, ny2, 2, 1, cellW, cellH, headphoneBand)
        drawPixel(46, ny2 + 1, cellW, cellH, headphoneBand)
        drawPixelRect(45, ny2 + 2, 2, 1, cellW, cellH, headphoneBand)
    }

    // 6. Full 12-Band Real-Time Audio Frequency Spectrum Wall (rows 27..34)
    val barWidth = 3
    val barGap = 2
    val totalBarW = 12 * barWidth + 11 * barGap // 58 cols
    val startX = (cols - totalBarW) / 2
    val maxBarHeight = 7

    for (b in 0 until 12) {
        val bx = startX + b * (barWidth + barGap)
        val level = if (isPlaying) spectrum.bands[b] else 0f
        val barH = if (isPlaying) {
            (1 + (level * (maxBarHeight - 1)).roundToInt()).coerceIn(1, maxBarHeight)
        } else {
            1
        }
        val barColor = when {
            pure -> colors.pureWhite
            b < 4 -> accentCoral
            b < 8 -> accentYellow
            else -> headphoneBand
        }
        for (h in 0 until barH) {
            drawPixelRect(bx, 34 - h, barWidth, 1, cellW, cellH, barColor)
        }
        // Floating peak cap 1px above hot frequency bands
        if (isPlaying && level > 0.35f) {
            val peakY = (34 - barH - 1).coerceAtLeast(26)
            drawPixelRect(bx, peakY, barWidth, 1, cellW, cellH, if (pure) colors.pureWhite else accentMint)
        }
    }
}

private fun DrawScope.drawRetroTapeScene(
    cols: Int,
    rows: Int,
    cellW: Float,
    cellH: Float,
    cycle: Float,
    twinkle: Float,
    isPlaying: Boolean,
    spectrum: AudioSpectrumState,
    colors: PixelColorPalette
) {
    val pure = colors.isPureDark
    val bgColor = if (pure) colors.pureBlack else Color(0xFF0C1424)
    val shellOuter = if (pure) colors.pureWhite else Color(0xFF334566)
    val shellInner = if (pure) colors.pureBlack else Color(0xFF1A253B)
    val labelTop = if (pure) colors.pureWhite else colors.coral
    val labelMid = if (pure) colors.pureBlack else colors.yellow
    val windowBg = if (pure) colors.pureBlack else Color(0xFF070C15)
    val spoolRing = if (pure) colors.pureWhite else colors.cyan
    val vuMint = if (pure) colors.pureWhite else colors.mint

    val bass = if (isPlaying) spectrum.bass else 0f
    val mid = if (isPlaying) spectrum.mid else 0f
    val treble = if (isPlaying) spectrum.treble else 0f

    drawRect(bgColor)
    drawStarField(cols, rows - 8, cellW, cellH, twinkle, treble, pure, labelMid, spoolRing)

    // 1. Top Live Frequency Oscilloscope Waveform (rows 2..6, x=11..52)
    drawPixelRect(11, 2, 42, 5, cellW, cellH, if (pure) colors.pureBlack else Color(0xFF070B14))
    if (pure) {
        drawPixelRect(11, 2, 42, 1, cellW, cellH, colors.pureWhite)
        drawPixelRect(11, 6, 42, 1, cellW, cellH, colors.pureWhite)
    }
    for (x in 12..51) {
        val norm = (x - 12) / 39f
        val bandIdx = (norm * 11f).toInt().coerceIn(0, 11)
        val bandVal = if (isPlaying) spectrum.bands[bandIdx] else 0f
        val oscWave = sin(twinkle * 3f + x * 0.45f)
        val dy = if (isPlaying) (oscWave * (0.4f + bandVal * 1.8f)).roundToInt().coerceIn(-2, 2) else 0
        val waveColor = when {
            pure -> colors.pureWhite
            bandVal > 0.65f -> labelTop
            bandVal > 0.30f -> labelMid
            else -> spoolRing
        }
        drawPixel(x, 4 + dy, cellW, cellH, waveColor)
    }

    // 2. High-Detail 3D-Shaded Retro Cassette Body (x=12..51, y=8..27)
    drawPixelRect(12, 8, 40, 20, cellW, cellH, shellOuter)
    drawPixelRect(13, 9, 38, 18, cellW, cellH, shellInner)
    if (!pure) {
        // Subtle bevel highlight on top & left inner edge
        drawPixelRect(13, 9, 38, 1, cellW, cellH, Color(0xFF4A628D))
    }

    // Corner Metallic Screws
    listOf(14 to 10, 49 to 10, 14 to 25, 49 to 25).forEach { (sx, sy) ->
        drawPixel(sx, sy, cellW, cellH, spoolRing)
    }

    // Cassette Label Band (y=11..15)
    drawPixelRect(16, 11, 32, 3, cellW, cellH, labelTop)
    drawPixelRect(16, 14, 32, 1, cellW, cellH, labelMid)
    // Micro Pixel Title Marks on Label
    drawPixelRect(18, 12, 8, 1, cellW, cellH, if (pure) colors.pureBlack else colors.pureWhite)
    drawPixelRect(28, 12, 5, 1, cellW, cellH, if (pure) colors.pureBlack else colors.pureWhite.copy(alpha = 0.7f))
    drawPixelRect(43, 12, 3, 1, cellW, cellH, if (pure) colors.pureBlack else labelMid)

    // Transparent Tape Window (x=17..46, y=16..21)
    drawPixelRect(17, 16, 30, 6, cellW, cellH, windowBg)
    if (pure) {
        drawPixelRect(17, 16, 30, 1, cellW, cellH, colors.pureWhite)
        drawPixelRect(17, 21, 30, 1, cellW, cellH, colors.pureWhite)
    }
    // Glass diagonal pixel reflection inside window
    if (!pure) {
        drawPixel(29, 17, cellW, cellH, colors.pureWhite.copy(alpha = 0.25f))
        drawPixel(30, 18, cellW, cellH, colors.pureWhite.copy(alpha = 0.25f))
        drawPixel(31, 19, cellW, cellH, colors.pureWhite.copy(alpha = 0.25f))
    }

    // Animated Magnetic Tape Ribbon between Spools
    val ribbonShift = if (isPlaying) ((cycle * 10f).toInt() % 2) else 0
    for (tx in 26..37 step 2) {
        drawPixel(tx + ribbonShift, 18, cellW, cellH, if (pure) colors.pureWhite else Color(0xFF7082A0))
        drawPixel(tx + (1 - ribbonShift), 19, cellW, cellH, if (pure) colors.pureWhite else Color(0xFF4F5E78))
    }

    // Detailed Rotating Toothed Spools (5x5 wheels at x=19 and x=40)
    val spokeFrame = if (isPlaying) ((cycle * 10f).toInt() % 4) else 0
    listOf(19, 40).forEachIndexed { idx, sx ->
        val spoolAccent = if (pure) colors.pureWhite else if (idx == 0) spoolRing else labelMid
        drawPixelRect(sx + 1, 16, 3, 5, cellW, cellH, spoolAccent)
        drawPixelRect(sx, 17, 5, 3, cellW, cellH, spoolAccent)
        drawPixelRect(sx + 1, 17, 3, 3, cellW, cellH, windowBg)
        drawPixel(sx + 2, 18, cellW, cellH, colors.pureWhite)
        val notch = when ((spokeFrame + idx) % 4) {
            0 -> 2 to 1
            1 -> 3 to 2
            2 -> 2 to 3
            else -> 1 to 2
        }
        drawPixel(sx + notch.first, 16 + notch.second, cellW, cellH, labelTop)
    }

    // Bottom Trapezoid Pinch Rollers & Capstans (y=23..27)
    drawPixelRect(19, 23, 26, 4, cellW, cellH, if (pure) colors.pureWhite else Color(0xFF101725))
    drawPixelRect(23, 24, 2, 2, cellW, cellH, if (pure) colors.pureBlack else labelMid)
    drawPixelRect(39, 24, 2, 2, cellW, cellH, if (pure) colors.pureBlack else labelMid)
    drawPixelRect(30, 25, 4, 1, cellW, cellH, if (pure) colors.pureBlack else spoolRing)

    // 3. Dual Flanking 10-Segment Stereo VU Towers (Bass/Mid Left, Mid/Treble Right)
    val vuLevels = 10
    val leftActive = if (isPlaying) (1 + ((bass * 0.7f + mid * 0.3f) * (vuLevels - 1)).roundToInt()).coerceIn(1, vuLevels) else 2
    val rightActive = if (isPlaying) (1 + ((treble * 0.65f + mid * 0.35f) * (vuLevels - 1)).roundToInt()).coerceIn(1, vuLevels) else 2

    listOf(3 to leftActive, 56 to rightActive).forEach { (vx, active) ->
        drawPixelRect(vx, 7, 5, 21, cellW, cellH, if (pure) colors.pureBlack else Color(0xFF070C15))
        if (pure) {
            drawPixelRect(vx, 7, 5, 1, cellW, cellH, colors.pureWhite)
            drawPixelRect(vx, 27, 5, 1, cellW, cellH, colors.pureWhite)
        }
        for (seg in 0 until active) {
            val segColor = when {
                pure -> colors.pureWhite
                seg >= 8 -> labelTop
                seg >= 5 -> labelMid
                else -> vuMint
            }
            drawPixelRect(vx + 1, 26 - seg * 2, 3, 1, cellW, cellH, segColor)
        }
    }

    // 4. Bottom 12-Band Real-Time Spectrum Strip (rows 29..34)
    val barWidth = 3
    val barGap = 2
    val totalBarW = 12 * barWidth + 11 * barGap
    val startX = (cols - totalBarW) / 2
    for (b in 0 until 12) {
        val bx = startX + b * (barWidth + barGap)
        val level = if (isPlaying) spectrum.bands[b] else 0f
        val barH = if (isPlaying) (1 + (level * 5f).roundToInt()).coerceIn(1, 6) else 1
        val c = when {
            pure -> colors.pureWhite
            b % 3 == 0 -> spoolRing
            b % 3 == 1 -> labelTop
            else -> vuMint
        }
        for (h in 0 until barH) {
            drawPixelRect(bx, 34 - h, barWidth, 1, cellW, cellH, c)
        }
    }
}

private fun DrawScope.drawSynthCityScene(
    cols: Int,
    rows: Int,
    cellW: Float,
    cellH: Float,
    cycle: Float,
    twinkle: Float,
    isPlaying: Boolean,
    spectrum: AudioSpectrumState,
    colors: PixelColorPalette
) {
    val pure = colors.isPureDark
    val skyTop = if (pure) colors.pureBlack else Color(0xFF070B1A)
    val skyHorizon = if (pure) colors.pureBlack else Color(0xFF1A1538)
    val cyan = if (pure) colors.pureWhite else colors.cyan
    val coral = if (pure) colors.pureWhite else colors.coral
    val yellow = if (pure) colors.pureWhite else colors.yellow
    val mint = if (pure) colors.pureWhite else colors.mint
    val backBuilding = if (pure) colors.pureBlack else Color(0xFF131D34)
    val frontBuilding = if (pure) colors.pureBlack else Color(0xFF1C2947)

    val bass = if (isPlaying) spectrum.bass else 0f
    val mid = if (isPlaying) spectrum.mid else 0f
    val treble = if (isPlaying) spectrum.treble else 0f
    val energy = if (isPlaying) spectrum.energy else 0f
    val beat = if (isPlaying) spectrum.beatPulse else 0f

    // 1. Synthwave Sky Gradient & Horizon Glow
    drawRect(skyTop)
    if (!pure) {
        drawPixelRect(0, 12, cols, 16, cellW, cellH, skyHorizon)
        if (bass > 0.15f) {
            drawPixelRect(0, 20, cols, 8, cellW, cellH, coral.copy(alpha = (0.08f + bass * 0.18f).coerceIn(0f, 0.28f)))
        }
    }

    drawStarField(cols, 16, cellW, cellH, twinkle, treble, pure, yellow, cyan)

    // 2. Giant Striped Synthwave Retro Sun / Moon (centered around x=25..38, y=4..17)
    val sunPulse = if (isPlaying && beat > 0.45f) 1 else 0
    val sunTop = 5 - sunPulse
    for (sy in 0 until 11) {
        // Horizontal synthwave scan-cuts in lower half of the sun
        if (sy >= 6 && sy % 2 == 1) continue
        val halfSpan = when {
            sy == 0 || sy == 10 -> 3
            sy == 1 || sy == 9 -> 5
            sy == 2 || sy == 8 -> 6
            else -> 7
        }
        val sunColor = when {
            pure -> colors.pureWhite
            sy < 4 -> yellow
            sy < 7 -> Color(0xFFFF9F43)
            else -> coral
        }
        drawPixelRect(32 - halfSpan, sunTop + sy, halfSpan * 2, 1, cellW, cellH, sunColor)
    }

    // 3. Detailed Gliding Synth Jet with Audio-Reactive Plasma Trail
    val shipX = ((cycle * (cols + 14)).toInt()) % (cols + 14) - 8
    val shipY = 4 + (if (sin(twinkle * 2f) > 0f) 0 else 1)
    if (shipX in -6 until cols) {
        if (shipX + 2 in 0 until cols - 3) {
            drawPixelRect(shipX + 2, shipY, 2, 1, cellW, cellH, coral) // cockpit
            drawPixelRect(shipX, shipY + 1, 6, 1, cellW, cellH, cyan) // fuselage
            drawPixelRect(shipX + 1, shipY + 2, 3, 1, cellW, cellH, yellow) // wing accent
        }
        // Energy-reactive plasma trail length (2..6 pixels)
        val trailLen = if (isPlaying) (2 + (energy * 4f + treble * 2f).roundToInt()).coerceIn(2, 6) else 2
        for (t in 1..trailLen) {
            val tx = shipX - t
            if (tx in 0 until cols) {
                val tc = when {
                    pure -> colors.pureWhite.copy(alpha = 1f - t / 7f)
                    t <= 2 -> yellow
                    t <= 4 -> coral
                    else -> cyan.copy(alpha = 0.65f)
                }
                drawPixel(tx, shipY + 1, cellW, cellH, tc)
            }
        }
    }

    // 4. Back Parallax Skyline Silhouettes pulsing subtly with Mid frequencies
    val backHeights = listOf(10, 14, 9, 15, 11, 13, 9, 14, 10, 12, 8, 13)
    backHeights.forEachIndexed { idx, baseH ->
        val bx = idx * 5 + 2
        val midAdd = if (isPlaying) (mid * 3f).roundToInt() else 0
        val h = (baseH + midAdd).coerceIn(7, 17)
        val topY = 29 - h
        drawPixelRect(bx, topY, 4, h, cellW, cellH, backBuilding)
        if (pure) {
            drawPixelRect(bx, topY, 4, 1, cellW, cellH, colors.pureWhite.copy(alpha = 0.55f))
        }
    }

    // 5. Front-Layer 12 Frequency-Synced Skyscrapers (1 tower per FFT band!)
    val baseFrontHeights = listOf(8, 11, 7, 13, 9, 12, 10, 13, 8, 11, 9, 10)
    val baseRow = 29
    for (idx in 0 until 12) {
        val bx = 2 + idx * 5
        val bandLevel = if (isPlaying) spectrum.bands[idx] else 0f
        val freqHeightBoost = if (isPlaying) (bandLevel * 7f).roundToInt() else 0
        val h = (baseFrontHeights[idx] + freqHeightBoost).coerceIn(6, 20)
        val topY = baseRow - h

        val towerAccent = when {
            pure -> colors.pureWhite
            idx % 3 == 0 -> cyan
            idx % 3 == 1 -> coral
            else -> mint
        }

        // Building Body
        drawPixelRect(bx, topY, 4, h, cellW, cellH, frontBuilding)
        if (pure) {
            drawPixelRect(bx, topY, 4, 1, cellW, cellH, colors.pureWhite)
            drawPixelRect(bx, topY, 1, h, cellW, cellH, colors.pureWhite)
        } else {
            drawPixelRect(bx, topY, 4, 1, cellW, cellH, towerAccent)
        }

        // Rooftop Frequency Spire (shoots upward when band is hot!)
        if (isPlaying && bandLevel > 0.35f) {
            val spireH = (1 + (bandLevel * 3f).roundToInt()).coerceIn(1, 3)
            for (s in 1..spireH) {
                val sy = (topY - s).coerceAtLeast(1)
                drawPixel(bx + 1, sy, cellW, cellH, if (pure) colors.pureWhite else yellow)
            }
        }

        // Lit Pixel Windows
        for (wy in (topY + 2) until baseRow step 2) {
            val litLeft = ((idx + wy + (if (isPlaying) (cycle * 4f).toInt() else 0)) % 2 == 0)
            val litRight = ((idx * 2 + wy) % 3 == 0) || (isPlaying && bandLevel > 0.5f)
            if (litLeft) {
                drawPixel(bx + 1, wy, cellW, cellH, if (pure) colors.pureWhite else yellow.copy(alpha = 0.88f))
            }
            if (litRight) {
                drawPixel(bx + 2, wy, cellW, cellH, if (pure) colors.pureWhite else towerAccent.copy(alpha = 0.78f))
            }
        }

        // Mirrored Neon Water Reflection in Bottom Synth Grid (rows 30..35)
        val reflH = (1 + (bandLevel * 4f).roundToInt()).coerceIn(1, 5)
        for (ry in 0 until reflH) {
            val alpha = (0.55f - ry * 0.11f).coerceIn(0.15f, 0.55f)
            drawPixelRect(bx, 30 + ry, 4, 1, cellW, cellH, towerAccent.copy(alpha = alpha))
        }
    }

    // 6. Synthwave Horizon Neon Grid Floor (rows 29..35)
    drawPixelRect(0, 29, cols, 1, cellW, cellH, if (pure) colors.pureWhite else cyan.copy(alpha = 0.65f + bass * 0.35f))
    if (!pure) {
        drawPixelRect(0, 32, cols, 1, cellW, cellH, coral.copy(alpha = 0.28f + bass * 0.25f))
        drawPixelRect(0, 35, cols, 1, cellW, cellH, cyan.copy(alpha = 0.45f))
    } else {
        drawPixelRect(0, 35, cols, 1, cellW, cellH, colors.pureWhite)
    }
}
