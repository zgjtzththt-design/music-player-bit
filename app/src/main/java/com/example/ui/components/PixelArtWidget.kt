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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.TrackEntity
import com.example.ui.theme.PixelColorPalette
import com.example.ui.theme.PixelInk
import com.example.ui.theme.PixelTheme
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

enum class PixelArtScene {
    DJ_CAT,
    RETRO_TAPE,
    SYNTH_CITY
}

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
    var selectedScene by rememberSaveable { mutableStateOf(PixelArtScene.DJ_CAT) }
    var tapBurstTrigger by remember { mutableIntStateOf(0) }
    var tapGridOrigin by remember { mutableStateOf(Pair(20, 11)) }

    val burstProgress = remember { Animatable(1f) }
    val stageBounce = remember { Animatable(1f) }

    LaunchedEffect(tapBurstTrigger) {
        if (tapBurstTrigger > 0) {
            burstProgress.snapTo(0f)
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
                durationMillis = if (isPlaying) 1400 else 2800,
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
                    // 3 Pixel LEDs
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        val ledColors = if (colors.isPureDark) {
                            listOf(PureWhite, PureWhite, PureWhite)
                        } else {
                            listOf(colors.coral, colors.yellow, colors.mint)
                        }
                        ledColors.forEachIndexed { idx, ledColor ->
                            val pulse = if (isPlaying && ((animCycle * 3f).toInt() % 3 == idx)) 1f else 0.6f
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
                        colors.isPureDark -> if (isPlaying) PureWhite else PureBlack
                        isPlaying -> colors.mintLight
                        else -> colors.yellowLight
                    },
                    contentColor = when {
                        colors.isPureDark -> if (isPlaying) PureBlack else PureWhite
                        isPlaying && colors.isDark -> colors.mint
                        !isPlaying && colors.isDark -> colors.yellow
                        else -> PixelInk
                    }
                )
            }

            // Interactive 40x22 Pixel Art Stage Canvas
            val stageShape = RoundedCornerShape(10.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(164.dp)
                    .graphicsLayer {
                        scaleX = stageBounce.value
                        scaleY = stageBounce.value
                    }
                    .clip(stageShape)
                    .background(if (colors.isPureDark) PureBlack else Color(0xFF0E1624))
                    .border(2.dp, colors.border, stageShape)
                    .semantics {
                        contentDescription = stageCd
                        role = Role.Button
                    }
                    .testTag("pixel_widget_stage_canvas")
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            val gx = ((offset.x / size.width.coerceAtLeast(1)) * 40f).roundToInt().coerceIn(4, 35)
                            val gy = ((offset.y / size.height.coerceAtLeast(1)) * 22f).roundToInt().coerceIn(3, 18)
                            tapGridOrigin = gx to gy
                            tapBurstTrigger++
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cols = 40
                    val rows = 22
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
                            colors = colors
                        )
                    }

                    // CRT scanline subtle pixel overlay
                    val scanColor = Color.Black.copy(alpha = if (colors.isPureDark) 0f else 0.10f)
                    if (scanColor.alpha > 0f) {
                        for (r in 0 until rows step 2) {
                            drawRect(
                                color = scanColor,
                                topLeft = Offset(0f, r * cellH),
                                size = Size(size.width, cellH * 0.35f)
                            )
                        }
                    }

                    // Tap sparkle burst overlay
                    val burst = burstProgress.value
                    if (burst < 0.99f) {
                        val (ox, oy) = tapGridOrigin
                        val radius = (1f + burst * 6f).roundToInt()
                        val sparkleColor = when {
                            colors.isPureDark -> PureWhite
                            burst < 0.45f -> colors.yellow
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
                        }
                        if (burst < 0.5f) {
                            drawPixel(ox, oy, cellW, cellH, if (colors.isPureDark) PureWhite else colors.coral)
                        }
                    }
                }

                // Subtle bottom-end tap hint pill
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            if (colors.isPureDark) PureBlack.copy(alpha = 0.85f)
                            else Color(0xFF0B111C).copy(alpha = 0.72f)
                        )
                        .border(1.dp, if (colors.isPureDark) PureWhite else colors.cyan.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = stringResource(R.string.pixel_widget_tap_hint),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (colors.isPureDark) PureWhite else Color.White.copy(alpha = 0.88f)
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

            // Compact Live Deck Strip with Quick Play/Pause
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
                PixelEqualizerBars(
                    isPlaying = isPlaying,
                    barCount = 4,
                    modifier = Modifier.size(22.dp)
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
            colors.isPureDark -> if (selected) PureWhite else PureBlack
            selected -> colors.cyanLight
            else -> colors.surfaceCard
        },
        animationSpec = tween(160),
        label = "scene_chip_bg"
    )
    val fg = when {
        colors.isPureDark -> if (selected) PureBlack else PureWhite
        else -> colors.ink
    }
    val iconTint = when {
        colors.isPureDark -> if (selected) PureBlack else PureWhite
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
        size = Size(cellW + 0.5f, cellH + 0.5f)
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
    drawRect(
        color = color,
        topLeft = Offset(gx * cellW, gy * cellH),
        size = Size(w * cellW + 0.5f, h * cellH + 0.5f)
    )
}

private fun DrawScope.drawStarField(
    cols: Int,
    maxRow: Int,
    cellW: Float,
    cellH: Float,
    twinkle: Float,
    pureDark: Boolean,
    starPrimary: Color,
    starSecondary: Color
) {
    val stars = listOf(
        Triple(3, 2, 0f), Triple(8, 5, 1.2f), Triple(13, 1, 2.5f),
        Triple(26, 2, 0.7f), Triple(31, 4, 1.9f), Triple(36, 2, 3.1f),
        Triple(5, 9, 2.1f), Triple(34, 8, 0.4f), Triple(18, 1, 1.6f)
    )
    stars.forEachIndexed { idx, (sx, sy, offset) ->
        if (sx < cols && sy < maxRow) {
            val wave = (sin(twinkle + offset) + 1f) * 0.5f
            val alpha = if (pureDark) {
                if (wave > 0.35f) 1f else 0.3f
            } else {
                0.28f + 0.72f * wave
            }
            val color = if (idx % 2 == 0) starPrimary else starSecondary
            drawPixel(sx, sy, cellW, cellH, color.copy(alpha = alpha))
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
    colors: PixelColorPalette
) {
    val pure = colors.isPureDark
    val bgNight = if (pure) PureBlack else Color(0xFF0E1728)
    val bgFloor = if (pure) PureBlack else Color(0xFF17243D)
    val catFur = if (pure) PureWhite else Color(0xFFFFF3D6)
    val catShade = if (pure) PureWhite else Color(0xFFF3CFA0)
    val headphoneColor = if (pure) PureWhite else colors.cyan
    val accentCoral = if (pure) PureWhite else colors.coral
    val accentYellow = if (pure) PureWhite else colors.yellow
    val accentMint = if (pure) PureWhite else colors.mint
    val deskColor = if (pure) PureWhite else Color(0xFF2B3A55)
    val vinylColor = if (pure) PureBlack else Color(0xFF090D16)

    // Backdrop & floor horizon
    drawRect(bgNight)
    drawPixelRect(0, 15, cols, rows - 15, cellW, cellH, bgFloor)
    drawPixelRect(0, 15, cols, 1, cellW, cellH, if (pure) PureWhite else colors.cyan.copy(alpha = 0.4f))

    drawStarField(cols, 13, cellW, cellH, twinkle, pure, accentYellow, headphoneColor)

    val beatStep = if (isPlaying) ((cycle * 4f).toInt() % 2) else ((cycle * 2f).toInt() % 2)
    val bobY = if (beatStep == 1) 1 else 0
    val blink = !isPlaying && cycle > 0.88f

    // Pixel Cat Body & Head (centered around x=16..23)
    val cx = 16
    val cy = 3 + bobY

    // Headphone band
    drawPixelRect(cx + 1, cy, 6, 1, cellW, cellH, headphoneColor)
    drawPixel(cx, cy + 1, cellW, cellH, headphoneColor)
    drawPixel(cx + 7, cy + 1, cellW, cellH, headphoneColor)

    // Cat ears
    drawPixel(cx + 1, cy + 1, cellW, cellH, catFur)
    drawPixel(cx + 6, cy + 1, cellW, cellH, catFur)
    drawPixel(cx + 2, cy + 2, cellW, cellH, accentCoral)
    drawPixel(cx + 5, cy + 2, cellW, cellH, accentCoral)

    // Cat head block
    drawPixelRect(cx + 1, cy + 2, 6, 5, cellW, cellH, catFur)
    drawPixel(cx + 2, cy + 2, cellW, cellH, accentCoral)
    drawPixel(cx + 5, cy + 2, cellW, cellH, accentCoral)

    // Headphone ear cups
    drawPixelRect(cx, cy + 3, 1, 3, cellW, cellH, accentCoral)
    drawPixelRect(cx + 7, cy + 3, 1, 3, cellW, cellH, accentCoral)

    // Eyes & Nose
    val eyeColor = if (pure) PureBlack else PixelInk
    if (blink) {
        drawPixel(cx + 2, cy + 4, cellW, cellH, catShade)
        drawPixel(cx + 5, cy + 4, cellW, cellH, catShade)
    } else {
        drawPixel(cx + 2, cy + 3, cellW, cellH, eyeColor)
        drawPixel(cx + 2, cy + 4, cellW, cellH, eyeColor)
        drawPixel(cx + 5, cy + 3, cellW, cellH, eyeColor)
        drawPixel(cx + 5, cy + 4, cellW, cellH, eyeColor)
    }
    drawPixel(cx + 3, cy + 5, cellW, cellH, accentCoral)
    drawPixel(cx + 4, cy + 5, cellW, cellH, accentCoral)

    // Cat shoulders / paws
    drawPixelRect(cx + 1, cy + 7, 6, 3, cellW, cellH, catShade)
    val leftPawY = cy + 9 - (if (isPlaying && beatStep == 0) 1 else 0)
    val rightPawY = cy + 9 - (if (isPlaying && beatStep == 1) 1 else 0)
    drawPixelRect(cx - 1, leftPawY, 2, 1, cellW, cellH, catFur)
    drawPixelRect(cx + 7, rightPawY, 2, 1, cellW, cellH, catFur)

    // DJ Console Desk (rows 11..16, x=8..31)
    drawPixelRect(8, 12, 24, 5, cellW, cellH, deskColor)
    if (pure) {
        drawPixelRect(9, 13, 22, 3, cellW, cellH, PureBlack)
    }

    // Two Spinning Turntables
    val spinFrame = (cycle * 4f).toInt() % 4
    listOf(10, 25).forEach { vx ->
        drawPixelRect(vx, 13, 5, 3, cellW, cellH, vinylColor)
        drawPixel(vx + 2, 14, cellW, cellH, accentCoral)
        val glintOffsets = listOf(0 to 0, 4 to 0, 4 to 2, 0 to 2)
        val (gx, gy) = glintOffsets[spinFrame]
        drawPixel(vx + gx, 13 + gy, cellW, cellH, headphoneColor)
    }

    // Mixer LEDs & Crossfader in center
    val faderX = 18 + (if (isPlaying) ((cycle * 4f).toInt() % 3) else 1)
    drawPixelRect(17, 14, 6, 1, cellW, cellH, if (pure) PureWhite else Color(0xFF131B2B))
    drawPixel(faderX, 14, cellW, cellH, accentYellow)
    drawPixel(18, 13, cellW, cellH, if (beatStep == 0) accentMint else accentCoral)
    drawPixel(21, 13, cellW, cellH, if (beatStep == 1) accentMint else headphoneColor)

    // Floating Pixel Music Notes when playing
    if (isPlaying) {
        val floatStep = (cycle * 6f).toInt() % 6
        val note1Y = (8 - floatStep).coerceAtLeast(1)
        val note2Y = (10 - ((floatStep + 3) % 6)).coerceAtLeast(1)
        // Left note
        drawPixel(10, note1Y, cellW, cellH, accentYellow)
        drawPixel(11, note1Y, cellW, cellH, accentYellow)
        drawPixel(10, note1Y + 1, cellW, cellH, accentYellow)
        drawPixel(9, note1Y + 2, cellW, cellH, accentYellow)
        drawPixel(10, note1Y + 2, cellW, cellH, accentYellow)
        // Right note
        drawPixel(29, note2Y, cellW, cellH, headphoneColor)
        drawPixel(30, note2Y, cellW, cellH, headphoneColor)
        drawPixel(29, note2Y + 1, cellW, cellH, headphoneColor)
        drawPixel(28, note2Y + 2, cellW, cellH, headphoneColor)
        drawPixel(29, note2Y + 2, cellW, cellH, headphoneColor)
    }

    // Bottom 12-bar Pixel Equalizer (rows 18..20)
    for (b in 0 until 12) {
        val barX = 4 + b * 3
        val wave = (sin(twinkle * 2f + b * 0.8f) + 1f) * 0.5f
        val barH = if (isPlaying) (1 + (wave * 3f).toInt()).coerceIn(1, 3) else 1
        val barColor = when {
            pure -> PureWhite
            b % 3 == 0 -> headphoneColor
            b % 3 == 1 -> accentCoral
            else -> accentMint
        }
        for (h in 0 until barH) {
            drawPixelRect(barX, 20 - h, 2, 1, cellW, cellH, barColor)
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
    colors: PixelColorPalette
) {
    val pure = colors.isPureDark
    val bgColor = if (pure) PureBlack else Color(0xFF10192B)
    val shellOuter = if (pure) PureWhite else Color(0xFF2B3A54)
    val shellInner = if (pure) PureBlack else Color(0xFF1B2538)
    val labelTop = if (pure) PureWhite else colors.coral
    val labelStripe = if (pure) PureWhite else colors.yellow
    val windowBg = if (pure) PureBlack else Color(0xFF0A101B)
    val spoolRing = if (pure) PureWhite else colors.cyan
    val vuMint = if (pure) PureWhite else colors.mint

    drawRect(bgColor)
    drawStarField(cols, rows, cellW, cellH, twinkle, pure, labelStripe, spoolRing)

    // Cassette Outer Body (x=7..32, y=3..18)
    drawPixelRect(7, 3, 26, 16, cellW, cellH, shellOuter)
    drawPixelRect(8, 4, 24, 14, cellW, cellH, shellInner)

    // Corner Screws
    listOf(9 to 5, 30 to 5, 9 to 16, 30 to 16).forEach { (sx, sy) ->
        drawPixel(sx, sy, cellW, cellH, spoolRing)
    }

    // Label Band
    drawPixelRect(10, 5, 20, 3, cellW, cellH, labelTop)
    drawPixelRect(10, 8, 20, 1, cellW, cellH, labelStripe)

    // Tape Window (x=11..28, y=10..13)
    drawPixelRect(11, 10, 18, 4, cellW, cellH, windowBg)
    if (pure) {
        drawPixelRect(11, 10, 18, 1, cellW, cellH, PureWhite)
        drawPixelRect(11, 13, 18, 1, cellW, cellH, PureWhite)
    }

    // Tape Ribbon connecting spools
    val ribbonShift = if (isPlaying) ((cycle * 8f).toInt() % 2) else 0
    for (tx in 16..23 step 2) {
        drawPixel(tx + ribbonShift, 11, cellW, cellH, if (pure) PureWhite else colors.mutedText)
    }

    // Spinning Spools at x=13..15 and x=24..26
    val spokeFrame = if (isPlaying) ((cycle * 8f).toInt() % 4) else 0
    listOf(13, 24).forEach { sx ->
        drawPixelRect(sx, 10, 3, 3, cellW, cellH, spoolRing)
        drawPixel(sx + 1, 11, cellW, cellH, windowBg)
        val notch = when (spokeFrame) {
            0 -> 1 to 0
            1 -> 2 to 1
            2 -> 1 to 2
            else -> 0 to 1
        }
        drawPixel(sx + notch.first, 10 + notch.second, cellW, cellH, labelStripe)
    }

    // Trapezoid bottom pinch rollers
    drawPixelRect(13, 15, 14, 3, cellW, cellH, if (pure) PureWhite else Color(0xFF111827))
    drawPixel(16, 16, cellW, cellH, labelStripe)
    drawPixel(23, 16, cellW, cellH, labelStripe)
    drawPixelRect(19, 16, 2, 1, cellW, cellH, spoolRing)

    // Side Vertical VU Meters (x=2..4 and x=35..37)
    val vuLevels = 8
    for (side in listOf(2, 35)) {
        val phaseShift = if (side == 2) 0f else 1.1f
        val wave = (sin(twinkle * 2.2f + phaseShift) + 1f) * 0.5f
        val active = if (isPlaying) (2 + (wave * (vuLevels - 1)).toInt()).coerceIn(1, vuLevels) else 2
        for (i in 0 until active) {
            val col = when {
                pure -> PureWhite
                i >= 6 -> colors.coral
                i >= 4 -> colors.yellow
                else -> vuMint
            }
            drawPixelRect(side, 17 - i * 2, 3, 1, cellW, cellH, col)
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
    colors: PixelColorPalette
) {
    val pure = colors.isPureDark
    val skyColor = if (pure) PureBlack else Color(0xFF0A1020)
    val cyan = if (pure) PureWhite else colors.cyan
    val coral = if (pure) PureWhite else colors.coral
    val yellow = if (pure) PureWhite else colors.yellow
    val mint = if (pure) PureWhite else colors.mint
    val buildingColor = if (pure) PureBlack else Color(0xFF1A2640)

    drawRect(skyColor)
    drawStarField(cols, 12, cellW, cellH, twinkle, pure, yellow, cyan)

    // Pixel Moon (x=32..35, y=2..5)
    drawPixelRect(33, 2, 3, 4, cellW, cellH, yellow)
    drawPixelRect(32, 3, 1, 2, cellW, cellH, yellow)
    drawPixelRect(34, 3, 2, 2, cellW, cellH, skyColor)

    // Gliding Pixel Spaceship
    val shipX = ((cycle * cols).toInt()) % (cols + 8) - 4
    val shipY = 4 + (if (sin(twinkle * 2f) > 0f) 0 else 1)
    if (shipX in 0 until cols - 3) {
        drawPixelRect(shipX, shipY + 1, 4, 1, cellW, cellH, cyan)
        drawPixelRect(shipX + 1, shipY, 2, 1, cellW, cellH, coral)
        if (shipX - 1 >= 0) drawPixel(shipX - 1, shipY + 1, cellW, cellH, yellow)
        if (shipX - 2 >= 0 && isPlaying) drawPixel(shipX - 2, shipY + 1, cellW, cellH, coral)
    }

    // Audio-Reactive Equalizer Skyline Buildings
    val baseHeights = listOf(7, 10, 6, 12, 8, 11, 7, 9, 6, 8)
    baseHeights.forEachIndexed { idx, baseH ->
        val bx = idx * 4
        val wave = (sin(twinkle * 2f + idx * 0.9f) + 1f) * 0.5f
        val pulseAdd = if (isPlaying) (wave * 4f).toInt() else 0
        val h = (baseH + pulseAdd).coerceIn(5, 14)
        val topY = rows - h

        drawPixelRect(bx, topY, 3, h, cellW, cellH, buildingColor)
        if (pure) {
            drawPixelRect(bx, topY, 3, 1, cellW, cellH, PureWhite)
            drawPixelRect(bx, topY, 1, h, cellW, cellH, PureWhite)
        } else {
            val roofColor = when (idx % 3) {
                0 -> cyan
                1 -> coral
                else -> mint
            }
            drawPixelRect(bx, topY, 3, 1, cellW, cellH, roofColor)
        }

        // Lit Pixel Windows
        for (wy in (topY + 2) until (rows - 1) step 2) {
            val lit = ((idx + wy + (if (isPlaying) (cycle * 4f).toInt() else 0)) % 2 == 0)
            if (lit) {
                drawPixel(bx + 1, wy, cellW, cellH, if (pure) PureWhite else yellow.copy(alpha = 0.85f))
            }
        }
    }

    // Synth horizon ground line
    drawPixelRect(0, rows - 1, cols, 1, cellW, cellH, cyan)
}
