package com.example.ui.screens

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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.LocalBlurTapEffect
import com.example.ui.components.PixelBadge
import com.example.ui.components.PixelCard
import com.example.ui.components.PixelEntranceBox
import com.example.ui.components.PixelEqualizerBars
import com.example.ui.components.PixelIcon
import com.example.ui.components.PixelIconType
import com.example.ui.components.pixelTapGlow
import com.example.ui.components.pureMonochromeColorFilter
import com.example.ui.components.rememberPixelRecoilState
import com.example.ui.theme.DarkCoral
import com.example.ui.theme.DarkCyan
import com.example.ui.theme.DarkMint
import com.example.ui.theme.DarkYellow
import com.example.ui.theme.PixelInk
import com.example.ui.theme.PixelTheme
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilkscreenFontFamily
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AboutAppContent(
    modifier: Modifier = Modifier
) {
    val colors = PixelTheme.colors
    val scope = rememberCoroutineScope()
    val blurTap = LocalBlurTapEffect.current

    val infiniteTransition = rememberInfiniteTransition(label = "about_stage_anim")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28318f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "about_wave"
    )
    val floatBob by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "about_bob"
    )
    val sparklePulse by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "about_sparkle"
    )

    val burstAnim = remember { Animatable(0f) }
    var paletteShift by remember { mutableIntStateOf(0) }

    fun triggerCartridgePulse() {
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

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("about_app_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Hero Retro Cartridge CRT Stage
        item {
            PixelEntranceBox(index = 0) {
                val heroRecoil = rememberPixelRecoilState(enabled = true, pressedScale = 0.97f)
                val crtBg = if (colors.isPureDark) PureBlack else Color(0xFF0C1526)
                val crtTopGlow = if (colors.isPureDark) PureBlack else Color(0xFF142642)
                val cartridgeShellBg = if (colors.isPureDark) PureBlack else colors.surfaceCard
                val shellShape = RoundedCornerShape(18.dp)
                val crtShape = RoundedCornerShape(14.dp)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("about_hero_cartridge")
                        .pixelTapGlow(heroRecoil.pressDepth, blurTap, cornerRadius = 18.dp)
                        .graphicsLayer {
                            scaleX = heroRecoil.scale
                            scaleY = heroRecoil.scale
                        }
                        .padding(end = 5.dp, bottom = 5.dp)
                ) {
                    // Hard pixel offset shadow
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .offset(x = 5.dp, y = 5.dp)
                            .clip(shellShape)
                            .background(colors.shadow)
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shellShape)
                            .background(cartridgeShellBg)
                            .border(2.5.dp, colors.border, shellShape)
                            .clickable(
                                interactionSource = heroRecoil.interactionSource,
                                indication = ripple(),
                                onClick = { triggerCartridgePulse() }
                            )
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Top Cartridge Grip Ridges & Indicator LED
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(if (colors.isPureDark) PureWhite else DarkMint)
                                        .border(1.dp, colors.border)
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
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                repeat(4) {
                                    Box(
                                        modifier = Modifier
                                            .size(width = 12.dp, height = 5.dp)
                                            .background(colors.border)
                                    )
                                }
                            }
                        }

                        // Inner CRT Holographic Viewport
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(crtShape)
                                .background(Brush.verticalGradient(listOf(crtTopGlow, crtBg)))
                                .border(2.dp, colors.border, crtShape)
                                .padding(horizontal = 16.dp, vertical = 20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            // Animated Starfield, Burst Particles & CRT Scanlines
                            Canvas(modifier = Modifier.matchParentSize()) {
                                val step = 8.dp.toPx()
                                var y = 0f
                                while (y < size.height) {
                                    drawRect(
                                        color = Color.White.copy(alpha = if (colors.isPureDark) 0.05f else 0.03f),
                                        topLeft = Offset(0f, y),
                                        size = Size(size.width, 1.5.dp.toPx())
                                    )
                                    y += step
                                }

                                // Twinkling 8-bit pixel stars
                                val starPositions = listOf(
                                    0.10f to 0.16f,
                                    0.86f to 0.18f,
                                    0.16f to 0.78f,
                                    0.88f to 0.74f,
                                    0.30f to 0.14f,
                                    0.72f to 0.24f
                                )
                                val starColors = if (colors.isPureDark) {
                                    listOf(PureWhite)
                                } else {
                                    listOf(DarkCyan, DarkYellow, DarkCoral, DarkMint)
                                }
                                starPositions.forEachIndexed { idx, (nx, ny) ->
                                    val px = nx * size.width
                                    val py = ny * size.height
                                    val s = (2.2f + (idx % 2) * 1f).dp.toPx()
                                    val tw = (0.35f + 0.65f * ((sin(wavePhase + idx * 1.4f) + 1f) * 0.5f))
                                    val c = starColors[(idx + paletteShift) % starColors.size].copy(alpha = tw)
                                    drawRect(c, Offset(px - s, py), Size(s * 3f, s))
                                    drawRect(c, Offset(px, py - s), Size(s, s * 3f))
                                }

                                // Tap burst radial pixel ring
                                val burst = burstAnim.value
                                if (burst > 0.02f) {
                                    val center = Offset(size.width / 2f, size.height * 0.42f)
                                    val radius = (1f - burst) * 110.dp.toPx() + 26.dp.toPx()
                                    val particleSize = 4.dp.toPx()
                                    for (p in 0 until 10) {
                                        val angle = p * 0.6283f + paletteShift * 0.3f
                                        val px = center.x + cos(angle) * radius
                                        val py = center.y + sin(angle) * radius
                                        drawRect(
                                            color = starColors[p % starColors.size].copy(alpha = burst),
                                            topLeft = Offset(px, py),
                                            size = Size(particleSize, particleSize)
                                        )
                                    }
                                }
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Floating App Icon Cartridge Emblem
                                Box(
                                    modifier = Modifier
                                        .graphicsLayer {
                                            translationY = floatBob - burstAnim.value * 12f
                                            val tapScale = 1f + burstAnim.value * 0.12f
                                            scaleX = tapScale
                                            scaleY = tapScale
                                        }
                                        .size(86.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(if (colors.isPureDark) PureBlack else Color(0xFF182A46))
                                        .border(
                                            width = 3.dp,
                                            color = if (colors.isPureDark) PureWhite else DarkCyan,
                                            shape = RoundedCornerShape(18.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.ic_pixelbeat_fg_1796560329093),
                                        contentDescription = stringResource(R.string.app_name),
                                        contentScale = ContentScale.Crop,
                                        colorFilter = if (colors.isPureDark) pureMonochromeColorFilter() else null,
                                        modifier = Modifier
                                            .size(66.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                    )
                                }

                                // Kinetic Wave Wordmark
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                    val letters = "PIXELBEAT"
                                    val crtPalette = if (colors.isPureDark) {
                                        listOf(PureWhite)
                                    } else {
                                        listOf(
                                            PureWhite,
                                            DarkCyan,
                                            PureWhite,
                                            DarkCoral,
                                            DarkYellow,
                                            PureWhite,
                                            DarkMint,
                                            DarkCyan,
                                            DarkCoral
                                        )
                                    }
                                    Row(
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        letters.forEachIndexed { idx, ch ->
                                            val w = sin(wavePhase - idx * 0.55f)
                                            Text(
                                                text = ch.toString(),
                                                fontFamily = SilkscreenFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 24.sp,
                                                color = crtPalette[(idx + paletteShift) % crtPalette.size],
                                                modifier = Modifier
                                                    .graphicsLayer {
                                                        translationY = w * 4f - burstAnim.value * 8f
                                                    }
                                                    .padding(horizontal = 0.5.dp)
                                            )
                                        }
                                    }
                                }

                                // Live Equalizer + Tap Hint
                                PixelEqualizerBars(
                                    isPlaying = true,
                                    barCount = 9,
                                    modifier = Modifier.size(width = 110.dp, height = 22.dp)
                                )

                                Text(
                                    text = stringResource(R.string.about_tap_stage_hint),
                                    fontFamily = SilkscreenFontFamily,
                                    fontSize = 10.sp,
                                    color = if (colors.isPureDark) PureWhite.copy(alpha = sparklePulse) else DarkCyan.copy(alpha = 0.7f + 0.3f * sparklePulse),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Highlight Showcase: Version 1.0 & By xhyper
        item {
            PixelEntranceBox(index = 1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Version 1.0 Card
                    PixelCard(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("about_version_card"),
                        containerColor = if (colors.isPureDark) PureBlack else colors.cyanLight,
                        borderColor = if (colors.isPureDark) PureWhite else colors.cyan,
                        borderWidth = 2.5.dp,
                        shadowOffset = 4.dp,
                        contentPadding = PaddingValues(14.dp)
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
                                    tint = if (colors.isPureDark) PureWhite else colors.cyan,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = stringResource(R.string.about_version_label),
                                    fontFamily = SilkscreenFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = if (colors.isPureDark) PureWhite else colors.mutedText,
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
                            PixelBadge(
                                text = stringResource(R.string.about_release_tag),
                                containerColor = if (colors.isPureDark) PureWhite else colors.surfaceCard,
                                contentColor = if (colors.isPureDark) PureBlack else colors.ink
                            )
                        }
                    }

                    // Created By xhyper Card
                    PixelCard(
                        modifier = Modifier
                            .weight(1.15f)
                            .testTag("about_creator_card"),
                        containerColor = if (colors.isPureDark) PureBlack else colors.coralLight,
                        borderColor = if (colors.isPureDark) PureWhite else colors.coral,
                        borderWidth = 2.5.dp,
                        shadowOffset = 4.dp,
                        contentPadding = PaddingValues(14.dp)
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
                                    tint = if (colors.isPureDark) PureWhite else colors.coral,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = stringResource(R.string.about_creator_label),
                                    fontFamily = SilkscreenFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = if (colors.isPureDark) PureWhite else colors.mutedText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = stringResource(R.string.about_creator_name),
                                fontFamily = SilkscreenFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp,
                                color = if (colors.isPureDark) PureWhite else colors.coral,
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

        // 3. 8-Bit Spec Grid
        item {
            PixelEntranceBox(index = 2) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AboutSpecTile(
                            icon = PixelIconType.MUSIC_NOTE,
                            label = stringResource(R.string.about_spec_engine_label),
                            value = stringResource(R.string.about_spec_engine_val),
                            accentBg = if (colors.isPureDark) PureWhite else colors.yellowLight,
                            accentFg = when {
                                colors.isPureDark -> PureBlack
                                colors.isDark -> colors.yellow
                                else -> PixelInk
                            },
                            modifier = Modifier.weight(1f)
                        )
                        AboutSpecTile(
                            icon = PixelIconType.CLOUD_DONE,
                            label = stringResource(R.string.about_spec_offline_label),
                            value = stringResource(R.string.about_spec_offline_val),
                            accentBg = if (colors.isPureDark) PureWhite else colors.mintLight,
                            accentFg = when {
                                colors.isPureDark -> PureBlack
                                colors.isDark -> colors.mint
                                else -> PixelInk
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AboutSpecTile(
                            icon = PixelIconType.PALETTE,
                            label = stringResource(R.string.about_spec_themes_label),
                            value = stringResource(R.string.about_spec_themes_val),
                            accentBg = if (colors.isPureDark) PureWhite else colors.coralLight,
                            accentFg = when {
                                colors.isPureDark -> PureBlack
                                colors.isDark -> colors.coral
                                else -> PixelInk
                            },
                            modifier = Modifier.weight(1f)
                        )
                        AboutSpecTile(
                            icon = PixelIconType.LANGUAGE,
                            label = stringResource(R.string.about_spec_lang_label),
                            value = stringResource(R.string.about_spec_lang_val),
                            accentBg = if (colors.isPureDark) PureWhite else colors.cyanLight,
                            accentFg = when {
                                colors.isPureDark -> PureBlack
                                colors.isDark -> colors.cyan
                                else -> PixelInk
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 4. Footer Cartridge Stamp
        item {
            PixelEntranceBox(index = 3) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (colors.isPureDark) PureBlack else colors.creamSurface)
                        .border(2.dp, colors.border, RoundedCornerShape(12.dp))
                        .padding(vertical = 12.dp, horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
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
}

@Composable
private fun AboutSpecTile(
    icon: PixelIconType,
    label: String,
    value: String,
    accentBg: Color,
    accentFg: Color,
    modifier: Modifier = Modifier
) {
    val colors = PixelTheme.colors
    PixelCard(
        modifier = modifier,
        containerColor = if (colors.isPureDark) PureBlack else colors.surfaceCard,
        shadowOffset = 3.dp,
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(accentBg)
                    .border(1.5.dp, colors.border, RoundedCornerShape(8.dp)),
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
