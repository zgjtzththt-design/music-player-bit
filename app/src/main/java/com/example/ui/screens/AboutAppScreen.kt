package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.LocalBlurTapEffect
import com.example.ui.components.PixelBadge
import com.example.ui.components.PixelEntranceBox
import com.example.ui.components.PixelEqualizerBars
import com.example.ui.components.PixelIcon
import com.example.ui.components.PixelIconType
import com.example.ui.components.performPixelTapHaptic
import com.example.ui.components.performPixelTickHaptic
import com.example.ui.components.pixelTapGlow
import com.example.ui.components.pureMonochromeColorFilter
import com.example.ui.components.rememberPixelRecoilState
import com.example.ui.theme.DarkCoral
import com.example.ui.theme.DarkCyan
import com.example.ui.theme.DarkMint
import com.example.ui.theme.DarkYellow
import com.example.ui.theme.PixelCoral
import com.example.ui.theme.PixelCoralLight
import com.example.ui.theme.PixelCyan
import com.example.ui.theme.PixelCyanLight
import com.example.ui.theme.PixelInk
import com.example.ui.theme.PixelLavender
import com.example.ui.theme.PixelLavenderLight
import com.example.ui.theme.PixelMint
import com.example.ui.theme.PixelMintLight
import com.example.ui.theme.PixelTheme
import com.example.ui.theme.PixelYellow
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilkscreenFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

private const val EASTER_EGG_REQUIRED_TAPS = 5

@Composable
fun AboutAppContent(
    modifier: Modifier = Modifier
) {
    val colors = PixelTheme.colors
    val scope = rememberCoroutineScope()
    val view = LocalView.current
    val blurTap = LocalBlurTapEffect.current

    val infiniteTransition = rememberInfiniteTransition(label = "soft_about_anim")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28318f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "soft_wave"
    )
    val floatBob by infiniteTransition.animateFloat(
        initialValue = -4.5f,
        targetValue = 4.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "soft_bob"
    )
    val auraPulse by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1350, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "soft_aura"
    )

    val burstAnim = remember { Animatable(0f) }
    var paletteShift by remember { mutableIntStateOf(0) }

    // Version 1.0 Repeated-Tap Easter Egg State
    var versionTapCount by remember { mutableIntStateOf(0) }
    var showEasterEgg by remember { mutableStateOf(false) }
    val versionJiggle = remember { Animatable(0f) }

    LaunchedEffect(versionTapCount) {
        if (versionTapCount in 1 until EASTER_EGG_REQUIRED_TAPS) {
            delay(2800L)
            versionTapCount = 0
        }
    }

    fun triggerHeroPulse() {
        view.performPixelTapHaptic()
        paletteShift++
        scope.launch {
            burstAnim.snapTo(1f)
            burstAnim.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }

    fun handleVersionTap() {
        val nextCount = versionTapCount + 1
        if (nextCount >= EASTER_EGG_REQUIRED_TAPS) {
            versionTapCount = 0
            view.performPixelTapHaptic()
            showEasterEgg = true
        } else {
            versionTapCount = nextCount
            view.performPixelTickHaptic()
            scope.launch {
                versionJiggle.snapTo(if (nextCount % 2 == 0) 1f else -1f)
                versionJiggle.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioHighBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("about_app_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Soft-Pixel Ambient Hero Showcase
        item {
            PixelEntranceBox(index = 0) {
                val heroRecoil = rememberPixelRecoilState(enabled = true, pressedScale = 0.975f)
                val heroShape = RoundedCornerShape(28.dp)

                val heroBrush = when {
                    colors.isPureDark -> Brush.verticalGradient(listOf(colors.pureBlack, colors.pureBlack))
                    colors.isDark -> Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF142138),
                            Color(0xFF192946),
                            Color(0xFF152538)
                        )
                    )
                    else -> Brush.linearGradient(
                        colors = listOf(
                            PixelCyanLight.copy(alpha = 0.92f),
                            PixelLavenderLight.copy(alpha = 0.88f),
                            PixelMintLight.copy(alpha = 0.90f)
                        )
                    )
                }

                val heroBorderColor = when {
                    colors.isPureDark -> colors.pureWhite
                    colors.isDark -> colors.cyan.copy(alpha = 0.34f)
                    else -> Color.White.copy(alpha = 0.85f)
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("about_hero_cartridge")
                        .softPixelShadow(
                            cornerRadius = 28.dp,
                            glowColor = if (colors.isPureDark) colors.pureWhite else colors.cyan,
                            isPureDark = colors.isPureDark,
                            alpha = if (colors.isPureDark) 0.25f else 0.16f
                        )
                        .pixelTapGlow(heroRecoil.pressDepth, blurTap, cornerRadius = 28.dp)
                        .graphicsLayer {
                            scaleX = heroRecoil.scale
                            scaleY = heroRecoil.scale
                        }
                        .clip(heroShape)
                        .background(heroBrush)
                        .border(
                            width = if (colors.isPureDark) 2.dp else 1.5.dp,
                            color = heroBorderColor,
                            shape = heroShape
                        )
                        .clickable(
                            interactionSource = heroRecoil.interactionSource,
                            indication = ripple(),
                            onClick = { triggerHeroPulse() }
                        )
                        .padding(horizontal = 18.dp, vertical = 20.dp)
                ) {
                    // Ambient Soft-Pixel Clouds, Stars & Tap Burst Canvas
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val pastelStars = if (colors.isPureDark) {
                            listOf(colors.pureWhite)
                        } else if (colors.isDark) {
                            listOf(DarkCyan, DarkCoral, DarkYellow, DarkMint)
                        } else {
                            listOf(PixelCyan, PixelCoral, PixelLavender, PixelMint)
                        }

                        // Soft pixel clouds drifting gently
                        val cloudColor = when {
                            colors.isPureDark -> colors.pureWhite.copy(alpha = 0.12f)
                            colors.isDark -> Color.White.copy(alpha = 0.06f)
                            else -> Color.White.copy(alpha = 0.65f)
                        }
                        val cloudDriftA = sin(wavePhase) * 8.dp.toPx()
                        val cloudDriftB = cos(wavePhase) * 7.dp.toPx()
                        drawSoftPixelCloud(
                            topLeft = Offset(10.dp.toPx() + cloudDriftA, 22.dp.toPx()),
                            unit = 5.dp.toPx(),
                            color = cloudColor
                        )
                        drawSoftPixelCloud(
                            topLeft = Offset(size.width - 78.dp.toPx() + cloudDriftB, size.height - 46.dp.toPx()),
                            unit = 4.5.dp.toPx(),
                            color = cloudColor
                        )

                        // Soft twinkling 4-point pixel sparkles
                        val sparkles = listOf(
                            0.12f to 0.34f,
                            0.88f to 0.24f,
                            0.18f to 0.78f,
                            0.84f to 0.72f,
                            0.28f to 0.16f,
                            0.74f to 0.18f
                        )
                        sparkles.forEachIndexed { idx, (nx, ny) ->
                            val px = nx * size.width
                            val py = ny * size.height + sin(wavePhase + idx * 1.1f) * 2.5.dp.toPx()
                            val tw = 0.32f + 0.68f * ((sin(wavePhase * 1.4f + idx * 1.3f) + 1f) * 0.5f)
                            val unit = (2.2f + (idx % 2) * 0.8f).dp.toPx()
                            val c = pastelStars[(idx + paletteShift) % pastelStars.size].copy(alpha = tw)
                            drawRect(c, Offset(px - unit, py), Size(unit * 3f, unit))
                            drawRect(c, Offset(px, py - unit), Size(unit, unit * 3f))
                        }

                        // Expanding soft pixel ripple on tap
                        val burst = burstAnim.value
                        if (burst > 0.02f) {
                            val center = Offset(size.width / 2f, size.height * 0.44f)
                            val radius = (1f - burst) * 116.dp.toPx() + 28.dp.toPx()
                            val pSize = 5.dp.toPx()
                            for (p in 0 until 12) {
                                val angle = p * 0.5236f + paletteShift * 0.28f
                                val px = center.x + cos(angle) * radius
                                val py = center.y + sin(angle) * radius
                                drawRect(
                                    color = pastelStars[p % pastelStars.size].copy(alpha = burst),
                                    topLeft = Offset(px, py),
                                    size = Size(pSize, pSize)
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Top Soft Frosted Pill Badge
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(
                                    when {
                                        colors.isPureDark -> colors.pureBlack
                                        colors.isDark -> Color.White.copy(alpha = 0.08f)
                                        else -> Color.White.copy(alpha = 0.72f)
                                    }
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (colors.isPureDark) colors.pureWhite else colors.border.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(50)
                                )
                                .padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(
                                        if (colors.isPureDark) colors.pureWhite
                                        else colors.mint.copy(alpha = 0.55f + 0.45f * auraPulse)
                                    )
                            )
                            Text(
                                text = stringResource(R.string.tagline_arcade),
                                fontFamily = SilkscreenFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = colors.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Soft Levitating PixelBeat Emblem with Breathing Halo
                        Box(
                            modifier = Modifier
                                .size(96.dp)
                                .graphicsLayer {
                                    translationY = floatBob - burstAnim.value * 10f
                                    val tapScale = 1f + burstAnim.value * 0.11f
                                    scaleX = tapScale
                                    scaleY = tapScale
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(92.dp)
                                    .clip(RoundedCornerShape(26.dp))
                                    .background(
                                        if (colors.isPureDark) colors.pureWhite.copy(alpha = 0.14f)
                                        else colors.cyan.copy(alpha = 0.14f * auraPulse)
                                    )
                            )
                            Box(
                                modifier = Modifier
                                    .size(80.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(
                                        if (colors.isPureDark) colors.pureBlack
                                        else if (colors.isDark) Color(0xFF1F2F4C)
                                        else colors.pureWhite
                                    )
                                    .border(
                                        width = if (colors.isPureDark) 2.dp else 1.5.dp,
                                        color = if (colors.isPureDark) colors.pureWhite else colors.cyan.copy(alpha = 0.45f),
                                        shape = RoundedCornerShape(22.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_pixelbeat_fg_1796560329093),
                                    contentDescription = stringResource(R.string.app_name),
                                    contentScale = ContentScale.Crop,
                                    colorFilter = if (colors.isPureDark) pureMonochromeColorFilter() else null,
                                    modifier = Modifier
                                        .size(62.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                )
                            }
                        }

                        // Soft Kinetic Wave PIXELBEAT Wordmark
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            val letters = "PIXELBEAT"
                            val wordmarkPalette = when {
                                colors.isPureDark -> listOf(colors.pureWhite)
                                colors.isDark -> listOf(colors.pureWhite, DarkCyan, DarkMint, DarkYellow, DarkCoral)
                                else -> listOf(PixelInk, PixelCyan, PixelLavender, PixelCoral, PixelMint)
                            }
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                letters.forEachIndexed { idx, ch ->
                                    val w = sin(wavePhase - idx * 0.52f)
                                    Text(
                                        text = ch.toString(),
                                        fontFamily = SilkscreenFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 24.sp,
                                        color = wordmarkPalette[(idx + paletteShift) % wordmarkPalette.size],
                                        modifier = Modifier
                                            .graphicsLayer {
                                                translationY = w * 3.5f - burstAnim.value * 7f
                                            }
                                            .padding(horizontal = 0.5.dp)
                                    )
                                }
                            }
                        }

                        PixelEqualizerBars(
                            isPlaying = true,
                            barCount = 11,
                            modifier = Modifier.size(width = 120.dp, height = 20.dp)
                        )

                        Text(
                            text = stringResource(R.string.about_tap_stage_hint),
                            fontFamily = SilkscreenFontFamily,
                            fontSize = 10.sp,
                            color = if (colors.isPureDark) colors.pureWhite.copy(alpha = 0.85f) else colors.mutedText,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // 2. Soft-Pixel Highlight Cards: Version 1.0 (Easter Egg Trigger) & Created By xhyper
        item {
            PixelEntranceBox(index = 1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Version 1.0 Interactive Card (5 rapid taps -> Pixel Easter Egg!)
                    val versionRecoil = rememberPixelRecoilState(enabled = true, pressedScale = 0.95f)
                    val versionShape = RoundedCornerShape(22.dp)
                    val versionBg = when {
                        colors.isPureDark -> Brush.verticalGradient(listOf(colors.pureBlack, colors.pureBlack))
                        colors.isDark -> Brush.linearGradient(listOf(Color(0xFF163245), Color(0xFF152033)))
                        else -> Brush.linearGradient(listOf(PixelCyanLight, Color(0xFFFFFFFF)))
                    }
                    val versionBorder by animateColorAsState(
                        targetValue = when {
                            colors.isPureDark -> colors.pureWhite
                            versionTapCount > 0 -> colors.cyan
                            else -> colors.cyan.copy(alpha = 0.38f)
                        },
                        animationSpec = tween(200),
                        label = "version_border"
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("about_version_card")
                            .softPixelShadow(
                                cornerRadius = 22.dp,
                                glowColor = if (colors.isPureDark) colors.pureWhite else colors.cyan,
                                isPureDark = colors.isPureDark,
                                alpha = if (versionTapCount > 0) 0.24f else 0.12f
                            )
                            .pixelTapGlow(versionRecoil.pressDepth, blurTap, cornerRadius = 22.dp)
                            .graphicsLayer {
                                scaleX = versionRecoil.scale
                                scaleY = versionRecoil.scale
                                rotationZ = versionJiggle.value * 3.5f
                            }
                            .minimumInteractiveComponentSize()
                            .clip(versionShape)
                            .background(versionBg)
                            .border(
                                width = if (colors.isPureDark || versionTapCount > 0) 2.dp else 1.5.dp,
                                color = versionBorder,
                                shape = versionShape
                            )
                            .clickable(
                                interactionSource = versionRecoil.interactionSource,
                                indication = ripple(),
                                onClick = { handleVersionTap() }
                            )
                            .padding(14.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                PixelIcon(
                                    type = PixelIconType.SPARKLE,
                                    contentDescription = null,
                                    tint = if (colors.isPureDark) colors.pureWhite else colors.cyan,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = stringResource(R.string.about_version_label),
                                    fontFamily = SilkscreenFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = if (colors.isPureDark) colors.pureWhite else colors.mutedText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Text(
                                text = stringResource(R.string.about_version_value),
                                fontFamily = SilkscreenFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 34.sp,
                                color = colors.ink,
                                maxLines = 1
                            )

                            if (versionTapCount == 0) {
                                PixelBadge(
                                    text = stringResource(R.string.about_release_tag),
                                    containerColor = if (colors.isPureDark) colors.pureWhite else colors.surfaceCard,
                                    contentColor = if (colors.isPureDark) colors.pureBlack else colors.ink
                                )
                            } else {
                                val remaining = (EASTER_EGG_REQUIRED_TAPS - versionTapCount).coerceAtLeast(1)
                                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    // 5 Soft Pixel Progress Dots
                                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                        repeat(EASTER_EGG_REQUIRED_TAPS) { step ->
                                            val filled = step < versionTapCount
                                            Box(
                                                modifier = Modifier
                                                    .size(width = 10.dp, height = 6.dp)
                                                    .clip(RoundedCornerShape(3.dp))
                                                    .background(
                                                        when {
                                                            colors.isPureDark -> if (filled) colors.pureWhite else colors.pureWhite.copy(alpha = 0.25f)
                                                            filled -> colors.cyan
                                                            else -> colors.border.copy(alpha = 0.16f)
                                                        }
                                                    )
                                            )
                                        }
                                    }
                                    Text(
                                        text = if (remaining == 1) {
                                            stringResource(R.string.about_version_tap_one)
                                        } else {
                                            stringResource(R.string.about_version_tap_more_format, remaining)
                                        },
                                        fontFamily = SilkscreenFontFamily,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (colors.isPureDark) colors.pureWhite else colors.cyan,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    // Created By xhyper Soft-Pixel Card
                    val creatorShape = RoundedCornerShape(22.dp)
                    val creatorBg = when {
                        colors.isPureDark -> Brush.verticalGradient(listOf(colors.pureBlack, colors.pureBlack))
                        colors.isDark -> Brush.linearGradient(listOf(Color(0xFF391D2A), Color(0xFF1A1F33)))
                        else -> Brush.linearGradient(listOf(PixelCoralLight, PixelLavenderLight.copy(alpha = 0.65f)))
                    }

                    Box(
                        modifier = Modifier
                            .weight(1.15f)
                            .testTag("about_creator_card")
                            .softPixelShadow(
                                cornerRadius = 22.dp,
                                glowColor = if (colors.isPureDark) colors.pureWhite else colors.coral,
                                isPureDark = colors.isPureDark,
                                alpha = 0.12f
                            )
                            .clip(creatorShape)
                            .background(creatorBg)
                            .border(
                                width = if (colors.isPureDark) 2.dp else 1.5.dp,
                                color = if (colors.isPureDark) colors.pureWhite else colors.coral.copy(alpha = 0.36f),
                                shape = creatorShape
                            )
                            .padding(14.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                PixelIcon(
                                    type = PixelIconType.HEADPHONES,
                                    contentDescription = null,
                                    tint = if (colors.isPureDark) colors.pureWhite else colors.coral,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = stringResource(R.string.about_creator_label),
                                    fontFamily = SilkscreenFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = if (colors.isPureDark) colors.pureWhite else colors.mutedText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = stringResource(R.string.about_creator_name),
                                fontFamily = SilkscreenFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp,
                                color = if (colors.isPureDark) colors.pureWhite else colors.coral,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = stringResource(R.string.about_creator_tagline),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.ink,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // 3. Soft-Pixel Spec Bento Grid (2x2)
        item {
            PixelEntranceBox(index = 2) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SoftAboutSpecTile(
                            icon = PixelIconType.MUSIC_NOTE,
                            label = stringResource(R.string.about_spec_engine_label),
                            value = stringResource(R.string.about_spec_engine_val),
                            accentBg = if (colors.isPureDark) colors.pureWhite else colors.yellowLight,
                            accentFg = when {
                                colors.isPureDark -> colors.pureBlack
                                colors.isDark -> colors.yellow
                                else -> PixelInk
                            },
                            glowAccent = if (colors.isPureDark) colors.pureWhite else colors.yellow,
                            modifier = Modifier.weight(1f)
                        )
                        SoftAboutSpecTile(
                            icon = PixelIconType.CLOUD_DONE,
                            label = stringResource(R.string.about_spec_offline_label),
                            value = stringResource(R.string.about_spec_offline_val),
                            accentBg = if (colors.isPureDark) colors.pureWhite else colors.mintLight,
                            accentFg = when {
                                colors.isPureDark -> colors.pureBlack
                                colors.isDark -> colors.mint
                                else -> PixelInk
                            },
                            glowAccent = if (colors.isPureDark) colors.pureWhite else colors.mint,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SoftAboutSpecTile(
                            icon = PixelIconType.PALETTE,
                            label = stringResource(R.string.about_spec_themes_label),
                            value = stringResource(R.string.about_spec_themes_val),
                            accentBg = if (colors.isPureDark) colors.pureWhite else colors.coralLight,
                            accentFg = when {
                                colors.isPureDark -> colors.pureBlack
                                colors.isDark -> colors.coral
                                else -> PixelInk
                            },
                            glowAccent = if (colors.isPureDark) colors.pureWhite else colors.coral,
                            modifier = Modifier.weight(1f)
                        )
                        SoftAboutSpecTile(
                            icon = PixelIconType.LANGUAGE,
                            label = stringResource(R.string.about_spec_lang_label),
                            value = stringResource(R.string.about_spec_lang_val),
                            accentBg = if (colors.isPureDark) colors.pureWhite else colors.cyanLight,
                            accentFg = when {
                                colors.isPureDark -> colors.pureBlack
                                colors.isDark -> colors.cyan
                                else -> PixelInk
                            },
                            glowAccent = if (colors.isPureDark) colors.pureWhite else colors.cyan,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 4. Soft Pixel Footer Pill
        item {
            PixelEntranceBox(index = 3) {
                val footerShape = RoundedCornerShape(18.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(footerShape)
                        .background(
                            if (colors.isPureDark) colors.pureBlack
                            else colors.surfaceCard.copy(alpha = 0.92f)
                        )
                        .border(
                            width = if (colors.isPureDark) 2.dp else 1.2.dp,
                            color = if (colors.isPureDark) colors.pureWhite else colors.border.copy(alpha = 0.14f),
                            shape = footerShape
                        )
                        .padding(vertical = 12.dp, horizontal = 16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PixelIcon(
                        type = PixelIconType.HEART_FILLED,
                        contentDescription = null,
                        tint = if (colors.isPureDark) colors.pureWhite else colors.coral.copy(alpha = 0.55f + 0.45f * auraPulse),
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .size(14.dp)
                    )
                    Text(
                        text = stringResource(R.string.about_footer_stamp),
                        fontFamily = SilkscreenFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = colors.ink,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }

    AnimatedVisibility(
        visible = showEasterEgg,
        enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.9f),
        exit = fadeOut(tween(150)) + scaleOut(targetScale = 0.94f)
    ) {
        if (showEasterEgg) {
            PixelEasterEggDialog(onDismiss = { showEasterEgg = false })
        }
    }
}

@Composable
private fun SoftAboutSpecTile(
    icon: PixelIconType,
    label: String,
    value: String,
    accentBg: Color,
    accentFg: Color,
    glowAccent: Color,
    modifier: Modifier = Modifier
) {
    val colors = PixelTheme.colors
    val tileShape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier
            .softPixelShadow(
                cornerRadius = 20.dp,
                glowColor = glowAccent,
                isPureDark = colors.isPureDark,
                alpha = 0.08f
            )
            .clip(tileShape)
            .background(if (colors.isPureDark) colors.pureBlack else colors.surfaceCard)
            .border(
                width = if (colors.isPureDark) 2.dp else 1.2.dp,
                color = if (colors.isPureDark) colors.pureWhite else colors.border.copy(alpha = 0.14f),
                shape = tileShape
            )
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentBg)
                    .border(
                        width = 1.dp,
                        color = if (colors.isPureDark) colors.pureWhite else glowAccent.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                PixelIcon(
                    type = icon,
                    contentDescription = null,
                    tint = accentFg,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    fontFamily = SilkscreenFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = colors.mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private fun Modifier.softPixelShadow(
    cornerRadius: Dp,
    glowColor: Color,
    isPureDark: Boolean,
    alpha: Float = 0.14f
): Modifier = this.drawBehind {
    val rad = cornerRadius.toPx()
    if (isPureDark) {
        drawRoundRect(
            color = glowColor.copy(alpha = 0.25f),
            topLeft = Offset(3.dp.toPx(), 4.dp.toPx()),
            size = size,
            cornerRadius = CornerRadius(rad, rad)
        )
    } else {
        drawRoundRect(
            color = glowColor.copy(alpha = alpha),
            topLeft = Offset(0f, 5.dp.toPx()),
            size = Size(size.width, size.height + 2.dp.toPx()),
            cornerRadius = CornerRadius(rad + 2.dp.toPx(), rad + 2.dp.toPx())
        )
    }
}

private fun DrawScope.drawSoftPixelCloud(
    topLeft: Offset,
    unit: Float,
    color: Color
) {
    val blocks = listOf(
        2 to 0, 3 to 0, 4 to 0, 5 to 0,
        1 to 1, 2 to 1, 3 to 1, 4 to 1, 5 to 1, 6 to 1, 7 to 1,
        0 to 2, 1 to 2, 2 to 2, 3 to 2, 4 to 2, 5 to 2, 6 to 2, 7 to 2, 8 to 2
    )
    blocks.forEach { (cx, cy) ->
        drawRect(
            color = color,
            topLeft = Offset(topLeft.x + cx * unit, topLeft.y + cy * unit),
            size = Size(unit + 0.5f, unit + 0.5f)
        )
    }
}
