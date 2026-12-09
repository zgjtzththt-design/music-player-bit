package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import android.graphics.BlurMaskFilter
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.TrackEntity
import com.example.data.model.TrackSourceType
import com.example.playback.AudioSpectrumAnalyzer
import com.example.ui.theme.PixelBadgeTextStyle
import com.example.ui.theme.PixelInk
import com.example.ui.theme.PixelTheme
import com.example.ui.theme.PixelTimerTextStyle
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilkscreenFontFamily
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.roundToInt
import kotlin.math.sin

fun View.performPixelTapHaptic() {
    runCatching { performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP) }
}

fun View.performPixelTickHaptic() {
    runCatching { performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK) }
}

@Composable
fun PixelEntranceBox(
    index: Int = 0,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val alphaAnim = remember { Animatable(0f) }
    val offsetYAnim = remember { Animatable(18f) }

    LaunchedEffect(Unit) {
        val delayMs = (index.coerceIn(0, 8) * 32L)
        if (delayMs > 0L) delay(delayMs)
        coroutineScope {
            launch { alphaAnim.animateTo(1f, tween(durationMillis = 220)) }
            launch {
                offsetYAnim.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = 0.72f,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
        }
    }

    Box(
        modifier = modifier.graphicsLayer {
            alpha = alphaAnim.value
            translationY = offsetYAnim.value
        },
        content = content
    )
}

fun pureMonochromeColorFilter(): ColorFilter {
    val contrast = 5.5f
    val translate = (-0.5f * contrast + 0.5f) * 255f
    val lumR = 0.299f * contrast
    val lumG = 0.587f * contrast
    val lumB = 0.114f * contrast
    return ColorFilter.colorMatrix(
        ColorMatrix(
            floatArrayOf(
                lumR, lumG, lumB, 0f, translate,
                lumR, lumG, lumB, 0f, translate,
                lumR, lumG, lumB, 0f, translate,
                0f, 0f, 0f, 1f, 0f
            )
        )
    )
}

val LocalBlurTapEffect = compositionLocalOf { true }

@Composable
fun Modifier.pixelTapGlow(
    depth: Float,
    enabled: Boolean,
    cornerRadius: Dp = 10.dp
): Modifier {
    val paint = remember { Paint() }
    if (!enabled || depth <= 0.01f) return this
    val colors = PixelTheme.colors
    val blurMistColor = if (colors.isDark) colors.pureWhite else Color(0xFF767A80)
    val frostedTint = Color.White
    val blurDp = (2.2f * depth).dp
    return this
        .drawBehind {
            val blurRadiusPx = (16.dp.toPx() * depth).coerceAtLeast(1f)
            val expandPx = 5.dp.toPx() * depth
            val cornerPx = cornerRadius.toPx() + expandPx * 0.5f
            val alpha = if (colors.isDark) {
                (0.28f * depth).coerceIn(0f, 0.28f)
            } else {
                (0.22f * depth).coerceIn(0f, 0.22f)
            }
            drawIntoCanvas { canvas ->
                val fwPaint = paint.asFrameworkPaint()
                fwPaint.isAntiAlias = true
                fwPaint.color = blurMistColor.copy(alpha = alpha).toArgb()
                fwPaint.maskFilter = BlurMaskFilter(blurRadiusPx, BlurMaskFilter.Blur.NORMAL)
                canvas.nativeCanvas.drawRoundRect(
                    -expandPx,
                    -expandPx,
                    size.width + expandPx,
                    size.height + expandPx,
                    cornerPx,
                    cornerPx,
                    fwPaint
                )
            }
        }
        .blur(radius = blurDp, edgeTreatment = BlurredEdgeTreatment.Unbounded)
        .drawWithContent {
            drawContent()
            val center = Offset(size.width / 2f, size.height / 2f)
            val rad = (size.maxDimension * 0.8f).coerceAtLeast(1f)
            val cornerPx = cornerRadius.toPx()
            drawRoundRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        frostedTint.copy(alpha = (0.34f * depth).coerceIn(0f, 0.34f)),
                        frostedTint.copy(alpha = (0.14f * depth).coerceIn(0f, 0.14f)),
                        Color.Transparent
                    ),
                    center = center,
                    radius = rad
                ),
                cornerRadius = CornerRadius(cornerPx, cornerPx)
            )
        }
}

data class PixelRecoilState(
    val interactionSource: MutableInteractionSource,
    val scale: Float,
    val pressDepth: Float
)

@Composable
fun rememberPixelRecoilState(
    enabled: Boolean = true,
    pressedScale: Float = 0.92f
): PixelRecoilState {
    val interactionSource = remember { MutableInteractionSource() }
    val scaleAnim = remember { Animatable(1f) }
    val depthAnim = remember { Animatable(0f) }

    LaunchedEffect(interactionSource, enabled, pressedScale) {
        if (!enabled) {
            scaleAnim.snapTo(1f)
            depthAnim.snapTo(0f)
            return@LaunchedEffect
        }
        var pressJob: Job? = null
        interactionSource.interactions.collect { interaction ->
            when (interaction) {
                is PressInteraction.Press -> {
                    pressJob?.cancel()
                    pressJob = launch {
                        coroutineScope {
                            launch {
                                scaleAnim.animateTo(
                                    pressedScale,
                                    tween(durationMillis = 35, easing = LinearEasing)
                                )
                            }
                            launch {
                                depthAnim.animateTo(
                                    1f,
                                    tween(durationMillis = 35, easing = LinearEasing)
                                )
                            }
                        }
                    }
                }
                is PressInteraction.Release -> {
                    pressJob?.cancel()
                    pressJob = launch {
                        if (depthAnim.value < 0.85f) {
                            coroutineScope {
                                launch {
                                    scaleAnim.animateTo(
                                        pressedScale,
                                        tween(durationMillis = 45, easing = LinearEasing)
                                    )
                                }
                                launch {
                                    depthAnim.animateTo(
                                        1f,
                                        tween(durationMillis = 45, easing = LinearEasing)
                                    )
                                }
                            }
                            delay(55)
                        }
                        coroutineScope {
                            launch {
                                scaleAnim.animateTo(
                                    targetValue = 1f,
                                    animationSpec = spring(
                                        dampingRatio = 0.45f,
                                        stiffness = 620f
                                    )
                                )
                            }
                            launch {
                                depthAnim.animateTo(
                                    targetValue = 0f,
                                    animationSpec = tween(durationMillis = 240)
                                )
                            }
                        }
                    }
                }
                is PressInteraction.Cancel -> {
                    pressJob?.cancel()
                    pressJob = launch {
                        coroutineScope {
                            launch {
                                scaleAnim.animateTo(
                                    1f,
                                    spring(stiffness = Spring.StiffnessMedium)
                                )
                            }
                            launch {
                                depthAnim.animateTo(0f, tween(durationMillis = 150))
                            }
                        }
                    }
                }
            }
        }
    }

    return PixelRecoilState(
        interactionSource = interactionSource,
        scale = scaleAnim.value,
        pressDepth = depthAnim.value
    )
}

@Composable
fun Modifier.pixelAtmosphericBackground(): Modifier {
    val colors = PixelTheme.colors
    if (colors.isPureDark) {
        return this.background(colors.pureBlack)
    }
    val animSkyGlow by animateColorAsState(
        targetValue = colors.skyBgGlow,
        animationSpec = tween(durationMillis = 360),
        label = "bg_sky_glow"
    )
    val animSkyBg by animateColorAsState(
        targetValue = colors.skyBg,
        animationSpec = tween(durationMillis = 360),
        label = "bg_sky"
    )
    val gridDotColor = if (colors.isDark) {
        colors.cyan.copy(alpha = 0.055f)
    } else {
        colors.cyan.copy(alpha = 0.075f)
    }
    return this
        .background(
            Brush.verticalGradient(
                colors = listOf(
                    animSkyGlow,
                    animSkyBg,
                    animSkyBg
                )
            )
        )
        .drawBehind {
            val step = 28.dp.toPx()
            val radius = 1.3.dp.toPx()
            var y = step / 2f
            while (y < size.height) {
                var x = step / 2f
                while (x < size.width) {
                    drawCircle(
                        color = gridDotColor,
                        radius = radius,
                        center = Offset(x, y)
                    )
                    x += step
                }
                y += step
            }
        }
}

@Composable
fun PixelCard(
    modifier: Modifier = Modifier,
    containerColor: Color = PixelTheme.colors.surfaceCard,
    shadowColor: Color = PixelTheme.colors.shadow,
    borderColor: Color = PixelTheme.colors.border,
    shadowOffset: Dp = 4.dp,
    borderWidth: Dp = 2.dp,
    shape: Shape = RoundedCornerShape(12.dp),
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(12.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val recoil = rememberPixelRecoilState(enabled = onClick != null, pressedScale = 0.965f)
    val translation = if (onClick != null) shadowOffset * (0.85f * recoil.pressDepth) else 0.dp
    val scaleVal = if (onClick != null) recoil.scale else 1f
    val animContainerColor by animateColorAsState(
        targetValue = containerColor,
        animationSpec = tween(durationMillis = 240),
        label = "card_bg"
    )
    val animBorderColor by animateColorAsState(
        targetValue = borderColor,
        animationSpec = tween(durationMillis = 240),
        label = "card_border"
    )

    val blurTapEffect = LocalBlurTapEffect.current
    val view = LocalView.current
    Box(
        modifier = modifier
            .pixelTapGlow(recoil.pressDepth, blurTapEffect)
            .graphicsLayer {
                scaleX = scaleVal
                scaleY = scaleVal
            }
            .padding(end = shadowOffset, bottom = shadowOffset)
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = shadowOffset, y = shadowOffset)
                .clip(shape)
                .background(shadowColor)
        )
        val clickMod = if (onClick != null) {
            Modifier.clickable(
                interactionSource = recoil.interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = {
                    view.performPixelTickHaptic()
                    onClick()
                }
            )
        } else {
            Modifier
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset(x = translation, y = translation)
                .clip(shape)
                .background(animContainerColor)
                .border(borderWidth, animBorderColor, shape)
                .then(clickMod)
                .padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun PixelButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: PixelIconType? = null,
    containerColor: Color = PixelTheme.colors.cyan,
    contentColor: Color = Color.White,
    enabled: Boolean = true
) {
    val colors = PixelTheme.colors
    val recoil = rememberPixelRecoilState(enabled = enabled, pressedScale = 0.93f)
    val shadowOffset = 3.dp
    val pressOffset = shadowOffset * recoil.pressDepth
    val shape = RoundedCornerShape(10.dp)
    val effectiveBg = when {
        colors.isPureDark && !enabled -> colors.pureBlack
        colors.isPureDark && containerColor == colors.surfaceCard -> colors.pureBlack
        colors.isPureDark -> colors.pureWhite
        enabled -> containerColor
        else -> containerColor.copy(alpha = 0.42f)
    }
    val effectiveContentColor = when {
        colors.isPureDark -> if (effectiveBg == colors.pureWhite) colors.pureBlack else colors.pureWhite
        else -> contentColor
    }
    val effectiveBorderColor = when {
        colors.isPureDark -> if (effectiveBg == colors.pureWhite) colors.pureBlack else colors.pureWhite
        else -> colors.border
    }

    val blurTapEffect = LocalBlurTapEffect.current
    val view = LocalView.current
    Box(
        modifier = modifier
            .pixelTapGlow(recoil.pressDepth, blurTapEffect)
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
                .offset(x = pressOffset, y = pressOffset)
                .minimumInteractiveComponentSize()
                .height(48.dp)
                .clip(shape)
                .background(effectiveBg)
                .border(2.dp, effectiveBorderColor, shape)
                .clickable(
                    enabled = enabled,
                    interactionSource = recoil.interactionSource,
                    indication = androidx.compose.material3.ripple(),
                    onClick = {
                        view.performPixelTapHaptic()
                        onClick()
                    }
                )
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                PixelIcon(
                    type = icon,
                    contentDescription = null,
                    tint = effectiveContentColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                color = effectiveContentColor,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun PixelIconButton(
    icon: PixelIconType,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = PixelTheme.colors.surfaceCard,
    iconTint: Color = PixelTheme.colors.ink,
    size: Dp = 48.dp
) {
    val colors = PixelTheme.colors
    val recoil = rememberPixelRecoilState(enabled = true, pressedScale = 0.89f)
    val shape = RoundedCornerShape(10.dp)
    val shadowOffset = 3.dp
    val pressOffset = shadowOffset * recoil.pressDepth
    val effectiveBg = when {
        colors.isPureDark && containerColor == colors.surfaceCard -> colors.pureBlack
        colors.isPureDark -> colors.pureWhite
        else -> containerColor
    }
    val effectiveTint = when {
        colors.isPureDark -> if (effectiveBg == colors.pureWhite) colors.pureBlack else colors.pureWhite
        else -> iconTint
    }
    val effectiveBorder = when {
        colors.isPureDark -> if (effectiveBg == colors.pureWhite) colors.pureBlack else colors.pureWhite
        else -> colors.border
    }
    val blurTapEffect = LocalBlurTapEffect.current
    val view = LocalView.current
    Box(
        modifier = modifier
            .pixelTapGlow(recoil.pressDepth, blurTapEffect)
            .graphicsLayer {
                scaleX = recoil.scale
                scaleY = recoil.scale
            }
            .padding(end = shadowOffset, bottom = shadowOffset)
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .offset(x = shadowOffset, y = shadowOffset)
                .clip(shape)
                .background(colors.shadow)
        )
        Box(
            modifier = Modifier
                .size(size)
                .offset(x = pressOffset, y = pressOffset)
                .clip(shape)
                .background(effectiveBg)
                .border(2.dp, effectiveBorder, shape)
                .clickable(
                    interactionSource = recoil.interactionSource,
                    indication = androidx.compose.material3.ripple(),
                    onClick = {
                        view.performPixelTapHaptic()
                        onClick()
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = icon,
                transitionSpec = {
                    (scaleIn(initialScale = 0.65f, animationSpec = tween(150)) + fadeIn(tween(120)))
                        .togetherWith(scaleOut(targetScale = 0.65f, animationSpec = tween(100)) + fadeOut(tween(90)))
                },
                label = "pixel_icon_btn"
            ) { currentIcon ->
                PixelIcon(
                    type = currentIcon,
                    contentDescription = contentDescription,
                    tint = effectiveTint,
                    modifier = Modifier.size(size * 0.48f)
                )
            }
        }
    }
}

@Composable
fun PixelActionIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    pressedScale: Float = 0.84f,
    content: @Composable () -> Unit
) {
    val recoil = rememberPixelRecoilState(enabled = enabled, pressedScale = pressedScale)
    val blurTapEffect = LocalBlurTapEffect.current
    val view = LocalView.current
    IconButton(
        onClick = {
            view.performPixelTickHaptic()
            onClick()
        },
        enabled = enabled,
        interactionSource = recoil.interactionSource,
        modifier = modifier
            .pixelTapGlow(recoil.pressDepth, blurTapEffect, cornerRadius = 24.dp)
            .graphicsLayer {
                scaleX = recoil.scale
                scaleY = recoil.scale
            },
        content = content
    )
}

@Composable
fun PixelBadge(
    text: String,
    containerColor: Color,
    contentColor: Color = PixelTheme.colors.ink,
    modifier: Modifier = Modifier
) {
    val colors = PixelTheme.colors
    val shape = RoundedCornerShape(6.dp)
    val effectiveBg = when {
        colors.isPureDark && containerColor == colors.surfaceCard -> colors.pureBlack
        colors.isPureDark -> colors.pureWhite
        else -> containerColor
    }
    val effectiveText = when {
        colors.isPureDark -> if (effectiveBg == colors.pureWhite) colors.pureBlack else colors.pureWhite
        else -> contentColor
    }
    Box(
        modifier = modifier
            .clip(shape)
            .background(effectiveBg)
            .border(1.5.dp, colors.border, shape)
            .padding(horizontal = 7.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = PixelBadgeTextStyle,
            color = effectiveText,
            maxLines = 1
        )
    }
}

@Composable
fun PixelArtwork(
    track: TrackEntity?,
    modifier: Modifier = Modifier,
    size: Dp = 54.dp,
    isPlaying: Boolean = false,
    animateBeat: Boolean = false,
    accentBorderColor: Color? = null
) {
    val colors = PixelTheme.colors
    val shape = RoundedCornerShape(10.dp)
    val bundledId = resolveBundledCoverDrawable(track?.bundledCoverResName)
    val coverFile = track?.coverArtPath?.let { File(it) }?.takeIf { it.exists() }

    val beatTransition = rememberInfiniteTransition(label = "art_beat")
    val beatPulse by beatTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.035f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 520),
            repeatMode = RepeatMode.Reverse
        ),
        label = "art_beat_scale"
    )
    val noteFloat by beatTransition.animateFloat(
        initialValue = -2f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 680),
            repeatMode = RepeatMode.Reverse
        ),
        label = "art_note_float"
    )
    val effectiveScale = if (animateBeat) beatPulse else 1f
    val activeBorderColor = when {
        colors.isPureDark -> colors.border
        (isPlaying || animateBeat) && accentBorderColor != null -> accentBorderColor
        isPlaying || animateBeat -> colors.cyan
        else -> colors.border
    }

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = effectiveScale
                scaleY = effectiveScale
            }
            .clip(shape)
            .background(colors.coverBg)
            .border(2.dp, activeBorderColor, shape),
        contentAlignment = Alignment.Center
    ) {
        when {
            coverFile != null -> {
                AsyncImage(
                    model = coverFile,
                    contentDescription = stringResource(R.string.cd_album_art),
                    contentScale = ContentScale.Crop,
                    colorFilter = if (colors.isPureDark) pureMonochromeColorFilter() else null,
                    modifier = Modifier.fillMaxSize()
                )
            }
            bundledId != null -> {
                Image(
                    painter = painterResource(id = bundledId),
                    contentDescription = stringResource(R.string.cd_album_art),
                    contentScale = ContentScale.Crop,
                    colorFilter = if (colors.isPureDark) pureMonochromeColorFilter() else null,
                    modifier = Modifier.fillMaxSize()
                )
            }
            else -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val radius = this.size.minDimension / 2f
                    drawCircle(
                        color = colors.coverRing,
                        radius = radius * 0.74f
                    )
                    drawCircle(
                        color = colors.coverBg,
                        radius = radius * 0.56f
                    )
                    drawCircle(
                        color = colors.coverRing,
                        radius = radius * 0.42f,
                        style = Stroke(width = if (colors.isPureDark) 2.dp.toPx() else radius * 0.14f)
                    )
                }
                PixelIcon(
                    type = PixelIconType.MUSIC_NOTE,
                    contentDescription = stringResource(R.string.cd_album_art),
                    tint = colors.coverCenter,
                    modifier = Modifier
                        .size(size * 0.42f)
                        .graphicsLayer {
                            translationY = if (animateBeat || isPlaying) noteFloat else 0f
                        }
                )
            }
        }

        if (isPlaying) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(if (colors.isPureDark) colors.pureBlack.copy(alpha = 0.72f) else Color.Black.copy(alpha = 0.34f)),
                contentAlignment = Alignment.Center
            ) {
                PixelEqualizerBars(
                    isPlaying = true,
                    barCount = 4,
                    modifier = Modifier.size(size * 0.55f)
                )
            }
        }
    }
}

@Composable
fun PixelEqualizerBars(
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    barCount: Int = 5,
    useLiveAudio: Boolean = false
) {
    val colors = PixelTheme.colors
    val spectrum by AudioSpectrumAnalyzer.spectrum.collectAsStateWithLifecycle()
    val transition = rememberInfiniteTransition(label = "pixel_eq")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28318f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "eq_phase"
    )
    val barColors = if (colors.isPureDark) {
        listOf(colors.pureWhite)
    } else {
        listOf(colors.cyan, colors.coral, colors.yellow, colors.mint, colors.cyan)
    }

    Canvas(modifier = modifier) {
        val totalBars = barCount.coerceAtLeast(3)
        val gap = size.width * 0.08f
        val barWidth = (size.width - gap * (totalBars - 1)) / totalBars
        val blockCount = 6
        val blockGap = size.height * 0.06f
        val blockHeight = (size.height - blockGap * (blockCount - 1)) / blockCount
        val hasFftEnergy = useLiveAudio && isPlaying && spectrum.energy > 0.02f

        for (i in 0 until totalBars) {
            val activeBlocks = when {
                hasFftEnergy -> {
                    val bandIdx = ((i.toFloat() / totalBars) * spectrum.bands.size).toInt()
                        .coerceIn(0, spectrum.bands.lastIndex)
                    val level = spectrum.bands[bandIdx]
                    (1 + (level * blockCount).roundToInt()).coerceIn(1, blockCount)
                }
                isPlaying -> {
                    val wave = (sin(phase + i * 1.15f) + 1f) * 0.5f
                    (2 + (wave * (blockCount - 1)).toInt()).coerceIn(1, blockCount)
                }
                else -> 1 + (i % 2)
            }
            val color = barColors[i % barColors.size]
            val x = i * (barWidth + gap)
            for (b in 0 until activeBlocks) {
                val y = size.height - (b + 1) * blockHeight - b * blockGap
                drawRect(
                    color = color,
                    topLeft = Offset(x, y),
                    size = Size(barWidth, blockHeight)
                )
            }
        }
    }
}

@Composable
fun OfflineModeTogglePill(
    offlineModeOnly: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = PixelTheme.colors
    val recoil = rememberPixelRecoilState(enabled = true, pressedScale = 0.91f)
    val shape = RoundedCornerShape(20.dp)
    val targetBg = when {
        colors.isPureDark -> if (offlineModeOnly) colors.pureWhite else colors.pureBlack
        offlineModeOnly -> colors.mintLight
        else -> colors.surfaceCard
    }
    val targetFg = when {
        colors.isPureDark -> if (offlineModeOnly) colors.pureBlack else colors.pureWhite
        else -> colors.ink
    }
    val targetDot = when {
        colors.isPureDark -> targetFg
        offlineModeOnly -> colors.mint
        else -> colors.mutedText
    }
    val targetBorder = when {
        colors.isPureDark -> colors.pureWhite
        offlineModeOnly -> colors.mint
        else -> colors.border
    }

    val bgColor by animateColorAsState(targetBg, tween(180), label = "offline_bg")
    val fgColor by animateColorAsState(targetFg, tween(180), label = "offline_fg")
    val dotColor by animateColorAsState(targetDot, tween(180), label = "offline_dot")
    val borderColor by animateColorAsState(targetBorder, tween(180), label = "offline_border")

    val blurTapEffect = LocalBlurTapEffect.current
    Row(
        modifier = modifier
            .testTag("offline_mode_toggle")
            .pixelTapGlow(recoil.pressDepth, blurTapEffect, cornerRadius = 20.dp)
            .graphicsLayer {
                scaleX = recoil.scale
                scaleY = recoil.scale
            }
            .minimumInteractiveComponentSize()
            .clip(shape)
            .background(bgColor)
            .border(1.8.dp, borderColor, shape)
            .clickable(
                interactionSource = recoil.interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onToggle
            )
            .padding(horizontal = 11.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AnimatedContent(
            targetState = offlineModeOnly,
            transitionSpec = {
                (scaleIn(animationSpec = tween(150), initialScale = 0.7f) + fadeIn(tween(120)))
                    .togetherWith(scaleOut(animationSpec = tween(100), targetScale = 0.7f) + fadeOut(tween(90)))
            },
            label = "offline_icon"
        ) { isOffline ->
            PixelIcon(
                type = if (isOffline) PixelIconType.CLOUD_DONE else PixelIconType.CLOUD_OFF,
                contentDescription = stringResource(R.string.offline_mode_label),
                tint = dotColor,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = stringResource(R.string.offline_mode_label),
            style = MaterialTheme.typography.labelMedium,
            color = fgColor,
            maxLines = 1
        )
    }
}

@Composable
fun TrackRowCard(
    track: TrackEntity,
    isCurrentTrack: Boolean,
    isPlaying: Boolean,
    onPlayClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleOffline: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onDeleteTrack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = PixelTheme.colors
    var menuExpanded by remember { mutableStateOf(false) }

    PixelCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("track_card_${track.id}"),
        containerColor = when {
            colors.isPureDark -> colors.pureBlack
            isCurrentTrack -> colors.cyanLight
            else -> colors.surfaceCard
        },
        borderColor = if (isCurrentTrack) colors.cyan else colors.border,
        borderWidth = if (colors.isPureDark && isCurrentTrack) 3.dp else 2.dp,
        onClick = onPlayClick,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PixelArtwork(
                track = track,
                size = 54.dp,
                isPlaying = isCurrentTrack && isPlaying
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.ink,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = track.artist,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = formatDurationMs(track.durationMs),
                        style = PixelTimerTextStyle,
                        color = colors.ink
                    )
                    if (track.sourceType == TrackSourceType.BUNDLED) {
                        PixelBadge(
                            text = stringResource(R.string.badge_bundled),
                            containerColor = colors.yellowLight,
                            contentColor = when {
                                colors.isPureDark -> colors.pureBlack
                                colors.isDark -> colors.yellow
                                else -> PixelInk
                            }
                        )
                    }
                    if (track.isOfflineAvailable) {
                        PixelBadge(
                            text = stringResource(R.string.badge_offline_ready),
                            containerColor = colors.mintLight,
                            contentColor = when {
                                colors.isPureDark -> colors.pureBlack
                                colors.isDark -> colors.mint
                                else -> PixelInk
                            }
                        )
                    }
                }
            }

            val favScale by animateFloatAsState(
                targetValue = if (track.isFavorite) 1.15f else 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                ),
                label = "fav_pop"
            )
            PixelActionIconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.testTag("favorite_btn_${track.id}")
            ) {
                PixelIcon(
                    type = if (track.isFavorite) PixelIconType.HEART_FILLED else PixelIconType.HEART_OUTLINE,
                    contentDescription = stringResource(R.string.cd_favorite),
                    tint = if (track.isFavorite) colors.coral else colors.mutedText,
                    modifier = Modifier
                        .size(20.dp)
                        .graphicsLayer {
                            scaleX = favScale
                            scaleY = favScale
                        }
                )
            }

            PixelActionIconButton(
                onClick = { menuExpanded = true },
                modifier = Modifier.testTag("track_menu_${track.id}")
            ) {
                PixelIcon(
                    type = PixelIconType.MORE_VERT,
                    contentDescription = stringResource(R.string.track_options_title),
                    tint = colors.ink,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }

    if (menuExpanded) {
        TrackOptionsPixelBottomSheet(
            track = track,
            isCurrentTrack = isCurrentTrack,
            isPlaying = isPlaying,
            onDismiss = { menuExpanded = false },
            onPlayClick = {
                menuExpanded = false
                onPlayClick()
            },
            onToggleFavorite = {
                menuExpanded = false
                onToggleFavorite()
            },
            onAddToPlaylist = {
                menuExpanded = false
                onAddToPlaylist()
            },
            onToggleOffline = {
                menuExpanded = false
                onToggleOffline()
            },
            onDeleteTrack = onDeleteTrack?.let { deleteAction ->
                {
                    menuExpanded = false
                    deleteAction()
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackOptionsPixelBottomSheet(
    track: TrackEntity,
    isCurrentTrack: Boolean,
    isPlaying: Boolean,
    onDismiss: () -> Unit,
    onPlayClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onToggleOffline: () -> Unit,
    onDeleteTrack: (() -> Unit)? = null
) {
    val colors = PixelTheme.colors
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
                    .widthIn(max = 560.dp)
                    .testTag("track_options_sheet_${track.id}")
                    .clip(sheetShape)
                    .background(sheetBg)
                    .border(3.dp, colors.border, sheetShape)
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

                // Title header with pixel close button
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
                                .size(10.dp)
                                .background(if (colors.isPureDark) colors.pureWhite else colors.cyan)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.track_options_title),
                            fontFamily = SilkscreenFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = colors.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    PixelIconButton(
                        icon = PixelIconType.CLEAR,
                        contentDescription = stringResource(R.string.btn_close),
                        onClick = onDismiss,
                        containerColor = colors.surfaceCard,
                        iconTint = colors.ink,
                        size = 48.dp,
                        modifier = Modifier.testTag("track_sheet_close_top")
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Large Track Info Preview Card
                PixelCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = when {
                        colors.isPureDark -> colors.pureBlack
                        isCurrentTrack -> colors.cyanLight
                        else -> colors.surfaceCard
                    },
                    borderColor = if (isCurrentTrack) colors.cyan else colors.border,
                    borderWidth = 2.5.dp,
                    shadowOffset = 4.dp,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PixelArtwork(
                            track = track,
                            size = 72.dp,
                            isPlaying = isCurrentTrack && isPlaying
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = track.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.ink,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = track.artist,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.mutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                PixelBadge(
                                    text = formatDurationMs(track.durationMs),
                                    containerColor = if (colors.isPureDark) colors.pureWhite else colors.surfaceTint,
                                    contentColor = if (colors.isPureDark) colors.pureBlack else colors.ink
                                )
                                PixelBadge(
                                    text = if (track.sourceType == TrackSourceType.BUNDLED) {
                                        stringResource(R.string.badge_bundled)
                                    } else {
                                        stringResource(R.string.badge_local_uri)
                                    },
                                    containerColor = if (colors.isPureDark) colors.pureWhite else colors.yellowLight,
                                    contentColor = when {
                                        colors.isPureDark -> colors.pureBlack
                                        colors.isDark -> colors.yellow
                                        else -> PixelInk
                                    }
                                )
                                if (track.isOfflineAvailable) {
                                    PixelBadge(
                                        text = stringResource(R.string.badge_offline_ready),
                                        containerColor = if (colors.isPureDark) colors.pureWhite else colors.mintLight,
                                        contentColor = when {
                                            colors.isPureDark -> colors.pureBlack
                                            colors.isDark -> colors.mint
                                            else -> PixelInk
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Spacious Pixel Action List (scrollable on compact heights)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PixelSheetActionItem(
                        icon = PixelIconType.PLAY,
                        title = stringResource(R.string.play_now),
                        subtitle = stringResource(R.string.play_now_desc),
                        accentBg = if (colors.isPureDark) colors.pureWhite else colors.cyanLight,
                        accentFg = if (colors.isPureDark) colors.pureBlack else colors.cyan,
                        onClick = onPlayClick,
                        testTag = "sheet_action_play"
                    )

                    PixelSheetActionItem(
                        icon = if (track.isFavorite) PixelIconType.HEART_FILLED else PixelIconType.HEART_OUTLINE,
                        title = stringResource(
                            if (track.isFavorite) R.string.remove_favorite else R.string.add_favorite
                        ),
                        subtitle = stringResource(R.string.cd_favorite),
                        accentBg = if (colors.isPureDark) colors.pureWhite else colors.coralLight,
                        accentFg = if (colors.isPureDark) colors.pureBlack else colors.coral,
                        onClick = onToggleFavorite,
                        testTag = "sheet_action_favorite"
                    )

                    PixelSheetActionItem(
                        icon = PixelIconType.PLAYLIST_ADD,
                        title = stringResource(R.string.add_to_playlist),
                        subtitle = stringResource(R.string.add_to_playlist_desc),
                        accentBg = if (colors.isPureDark) colors.pureWhite else colors.yellowLight,
                        accentFg = when {
                            colors.isPureDark -> colors.pureBlack
                            colors.isDark -> colors.yellow
                            else -> PixelInk
                        },
                        onClick = onAddToPlaylist,
                        testTag = "sheet_action_playlist"
                    )

                    if (track.sourceType == TrackSourceType.IMPORTED) {
                        PixelSheetActionItem(
                            icon = if (track.isOfflineAvailable) {
                                PixelIconType.CLOUD_DONE
                            } else {
                                PixelIconType.CLOUD_DOWNLOAD
                            },
                            title = stringResource(
                                if (track.isOfflineAvailable) R.string.remove_offline else R.string.save_offline
                            ),
                            subtitle = stringResource(
                                if (track.isOfflineAvailable) R.string.remove_offline_desc else R.string.save_offline_desc
                            ),
                            accentBg = if (colors.isPureDark) colors.pureWhite else colors.mintLight,
                            accentFg = if (colors.isPureDark) colors.pureBlack else colors.mint,
                            onClick = onToggleOffline,
                            testTag = "sheet_action_offline"
                        )

                        if (onDeleteTrack != null) {
                            PixelSheetActionItem(
                                icon = PixelIconType.DELETE,
                                title = stringResource(R.string.delete_track),
                                subtitle = stringResource(R.string.delete_track_desc),
                                accentBg = if (colors.isPureDark) colors.pureWhite else colors.coralLight,
                                accentFg = if (colors.isPureDark) colors.pureBlack else colors.coral,
                                isDestructive = true,
                                onClick = onDeleteTrack,
                                testTag = "sheet_action_delete"
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                PixelButton(
                    text = stringResource(R.string.btn_close),
                    onClick = onDismiss,
                    containerColor = colors.surfaceCard,
                    contentColor = colors.ink,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("track_sheet_close_bottom")
                )

                Spacer(modifier = Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}

@Composable
private fun PixelSheetActionItem(
    icon: PixelIconType,
    title: String,
    subtitle: String,
    accentBg: Color,
    accentFg: Color,
    onClick: () -> Unit,
    testTag: String,
    isDestructive: Boolean = false
) {
    val colors = PixelTheme.colors
    val recoil = rememberPixelRecoilState(enabled = true, pressedScale = 0.965f)
    val shadowOffset = 3.dp
    val pressOffset = shadowOffset * recoil.pressDepth
    val shape = RoundedCornerShape(14.dp)
    val blurTapEffect = LocalBlurTapEffect.current

    val cardBg = when {
        colors.isPureDark -> colors.pureBlack
        isDestructive -> colors.coralLight
        else -> colors.surfaceCard
    }
    val cardBorder = when {
        colors.isPureDark -> colors.pureWhite
        isDestructive -> colors.coral
        else -> colors.border
    }
    val titleColor = when {
        colors.isPureDark -> colors.pureWhite
        isDestructive -> colors.coral
        else -> colors.ink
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
                .border(2.dp, cardBorder, shape)
                .clickable(
                    interactionSource = recoil.interactionSource,
                    indication = androidx.compose.material3.ripple(),
                    onClick = onClick
                )
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accentBg)
                    .border(
                        width = 2.dp,
                        color = if (colors.isPureDark) colors.pureWhite else colors.border,
                        shape = RoundedCornerShape(10.dp)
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
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(if (colors.isPureDark) colors.pureWhite else accentFg)
            )
        }
    }
}

@Composable
fun PixelSeekBar(
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = PixelTheme.colors
    val view = LocalView.current
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val currentOnChange by rememberUpdatedState(onValueChange)
    val currentOnFinish by rememberUpdatedState(onValueChangeFinished)
    val currentRange by rememberUpdatedState(valueRange)
    var isDragging by remember { mutableStateOf(false) }
    var lastHapticBucket by remember { mutableStateOf(-1) }

    val start = valueRange.start
    val end = valueRange.endInclusive
    val span = (end - start).coerceAtLeast(1f)
    val targetFraction = ((value - start) / span).coerceIn(0f, 1f)
    val smoothFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = tween(
            durationMillis = if (isDragging) 16 else 135,
            easing = LinearEasing
        ),
        label = "seek_smooth"
    )
    val fraction = if (isDragging) targetFraction else smoothFraction

    fun mapOffsetToValue(xPx: Float, widthPx: Float): Float {
        if (widthPx <= 0f) return currentRange.start
        val raw = (xPx / widthPx).coerceIn(0f, 1f)
        val norm = if (isRtl) 1f - raw else raw
        val rangeSpan = (currentRange.endInclusive - currentRange.start).coerceAtLeast(1f)
        val bucket = (norm * 24f).toInt()
        if (bucket != lastHapticBucket) {
            lastHapticBucket = bucket
            view.performPixelTickHaptic()
        }
        return currentRange.start + norm * rangeSpan
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .height(48.dp)
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = value.coerceIn(start, end),
                    range = valueRange
                )
            }
            .pointerInput(isRtl) {
                detectTapGestures { offset ->
                    view.performPixelTapHaptic()
                    currentOnChange(mapOffsetToValue(offset.x, size.width.toFloat()))
                    currentOnFinish()
                }
            }
            .pointerInput(isRtl) {
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        isDragging = true
                        lastHapticBucket = -1
                        currentOnChange(mapOffsetToValue(offset.x, size.width.toFloat()))
                    },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        currentOnChange(mapOffsetToValue(change.position.x, size.width.toFloat()))
                    },
                    onDragEnd = {
                        isDragging = false
                        currentOnFinish()
                    },
                    onDragCancel = {
                        isDragging = false
                        currentOnFinish()
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
        ) {
            val shadowPx = 2.dp.toPx()
            val borderPx = 2.dp.toPx()
            val trackH = 14.dp.toPx()
            val trackLeft = 6.dp.toPx()
            val trackRight = (size.width - 6.dp.toPx()).coerceAtLeast(trackLeft + 10f)
            val trackW = trackRight - trackLeft
            val trackTop = (size.height - trackH) / 2f

            // Hard pixel drop shadow under the bar
            drawRect(
                color = colors.shadow,
                topLeft = Offset(trackLeft + shadowPx, trackTop + shadowPx),
                size = Size(trackW, trackH)
            )

            // Pixel bar background
            drawRect(
                color = colors.surfaceCard,
                topLeft = Offset(trackLeft, trackTop),
                size = Size(trackW, trackH)
            )

            // Inner segmented pixel meter blocks
            val innerPad = 3.dp.toPx()
            val innerLeft = trackLeft + innerPad
            val innerTop = trackTop + innerPad
            val innerW = (trackW - innerPad * 2f).coerceAtLeast(4f)
            val innerH = (trackH - innerPad * 2f).coerceAtLeast(4f)

            val desiredBlockW = 6.dp.toPx()
            val blockGap = 2.dp.toPx()
            val blockCount = ((innerW + blockGap) / (desiredBlockW + blockGap))
                .toInt()
                .coerceAtLeast(8)
            val step = (innerW + blockGap) / blockCount
            val blockW = (step - blockGap).coerceAtLeast(2f)
            val activeCount = if (fraction <= 0f) {
                0
            } else {
                kotlin.math.ceil(fraction * blockCount).toInt().coerceIn(1, blockCount)
            }

            for (i in 0 until blockCount) {
                val visualIndex = if (isRtl) (blockCount - 1 - i) else i
                val x = innerLeft + visualIndex * step
                val blockColor = when {
                    colors.isPureDark -> if (i < activeCount) colors.pureWhite else colors.pureBlack
                    i >= activeCount -> colors.surfaceTint
                    i == activeCount - 1 -> colors.yellow
                    i % 2 == 0 -> colors.cyan
                    else -> colors.mint
                }
                drawRect(
                    color = blockColor,
                    topLeft = Offset(x, innerTop),
                    size = Size(blockW, innerH)
                )
            }

            // Crisp pixel border around track
            drawRect(
                color = colors.border,
                topLeft = Offset(trackLeft, trackTop),
                size = Size(trackW, trackH),
                style = Stroke(width = borderPx)
            )

            // Pixel playhead thumb block
            val thumbW = if (isDragging) 18.dp.toPx() else 14.dp.toPx()
            val thumbH = if (isDragging) 26.dp.toPx() else 22.dp.toPx()
            val rawThumbCenter = if (isRtl) {
                trackRight - fraction * trackW
            } else {
                trackLeft + fraction * trackW
            }
            val thumbLeft = (rawThumbCenter - thumbW / 2f)
                .coerceIn(0f, (size.width - thumbW).coerceAtLeast(0f))
            val thumbTop = (size.height - thumbH) / 2f

            // Thumb drop shadow
            drawRect(
                color = colors.shadow,
                topLeft = Offset(thumbLeft + shadowPx, thumbTop + shadowPx),
                size = Size(thumbW, thumbH)
            )
            // Thumb face
            drawRect(
                color = if (colors.isPureDark) colors.pureWhite else colors.coral,
                topLeft = Offset(thumbLeft, thumbTop),
                size = Size(thumbW, thumbH)
            )
            // Crisp top-left pixel glint inside thumb
            val glintSize = 3.dp.toPx()
            drawRect(
                color = if (colors.isPureDark) colors.pureBlack else Color.White.copy(alpha = 0.85f),
                topLeft = Offset(thumbLeft + 3.dp.toPx(), thumbTop + 3.dp.toPx()),
                size = Size(glintSize, glintSize)
            )
            // Thumb border
            drawRect(
                color = if (colors.isPureDark) colors.pureBlack else colors.border,
                topLeft = Offset(thumbLeft, thumbTop),
                size = Size(thumbW, thumbH),
                style = Stroke(width = borderPx)
            )
        }
    }
}

@Composable
fun PixelMiniProgressBar(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val colors = PixelTheme.colors
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val clamped by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 135, easing = LinearEasing),
        label = "mini_progress_smooth"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp)
            .background(colors.creamSurface)
            .padding(horizontal = 2.dp, vertical = 1.dp)
    ) {
        val desiredBlockW = 5.dp.toPx()
        val gap = 2.dp.toPx()
        val blockCount = ((size.width + gap) / (desiredBlockW + gap)).toInt().coerceAtLeast(8)
        val step = (size.width + gap) / blockCount
        val blockW = (step - gap).coerceAtLeast(2f)
        val activeCount = if (clamped <= 0f) {
            0
        } else {
            kotlin.math.ceil(clamped * blockCount).toInt().coerceIn(1, blockCount)
        }

        for (i in 0 until blockCount) {
            val visualIdx = if (isRtl) (blockCount - 1 - i) else i
            val x = visualIdx * step
            val blockColor = when {
                colors.isPureDark -> if (i < activeCount) colors.pureWhite else colors.pureBlack
                i >= activeCount -> colors.surfaceTint
                i == activeCount - 1 -> colors.coral
                else -> colors.cyan
            }
            drawRect(
                color = blockColor,
                topLeft = Offset(x, 0f),
                size = Size(blockW, size.height)
            )
        }
    }
}
