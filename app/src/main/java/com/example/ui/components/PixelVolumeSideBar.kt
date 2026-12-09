package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.PixelTheme
import com.example.ui.theme.PixelTimerTextStyle
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun PixelVolumeSideBar(
    visible: Boolean,
    currentVolume: Int,
    maxVolume: Int,
    interactionKey: Int,
    onSetVolume: (Int) -> Unit,
    onStepUp: () -> Unit,
    onStepDown: () -> Unit,
    onToggleMute: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = PixelTheme.colors
    val safeMax = maxVolume.coerceAtLeast(1)
    val clampedVol = currentVolume.coerceIn(0, safeMax)
    val fraction = (clampedVol.toFloat() / safeMax.toFloat()).coerceIn(0f, 1f)
    val percent = (fraction * 100f).roundToInt()

    var isDragging by remember { mutableStateOf(false) }
    val currentOnDismiss by rememberUpdatedState(onDismiss)
    val currentOnSetVolume by rememberUpdatedState(onSetVolume)

    LaunchedEffect(visible, interactionKey, isDragging) {
        if (visible && !isDragging) {
            delay(2600L)
            currentOnDismiss()
        }
    }

    val panelScale by animateFloatAsState(
        targetValue = if (isDragging) 1.04f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "vol_bar_scale"
    )

    val speakerIcon = when {
        clampedVol == 0 -> PixelIconType.VOLUME_MUTE
        fraction < 0.35f -> PixelIconType.VOLUME_LOW
        fraction < 0.72f -> PixelIconType.VOLUME_MID
        else -> PixelIconType.VOLUME_HIGH
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.CenterEnd
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = slideInHorizontally(
                animationSpec = spring(
                    dampingRatio = 0.72f,
                    stiffness = Spring.StiffnessMedium
                ),
                initialOffsetX = { it + 48 }
            ) + fadeIn(tween(150)),
            exit = slideOutHorizontally(
                animationSpec = tween(220),
                targetOffsetX = { it + 48 }
            ) + fadeOut(tween(180))
        ) {
            val shape = RoundedCornerShape(14.dp)
            val shadowOffset = 4.dp

            Box(
                modifier = Modifier
                    .testTag("pixel_volume_sidebar")
                    .graphicsLayer {
                        scaleX = panelScale
                        scaleY = panelScale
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

                Column(
                    modifier = Modifier
                        .width(62.dp)
                        .clip(shape)
                        .background(colors.creamSurface)
                        .border(2.dp, colors.border, shape)
                        .padding(vertical = 8.dp, horizontal = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Percentage badge
                    PixelBadge(
                        text = "$percent%",
                        containerColor = when {
                            colors.isPureDark -> colors.pureWhite
                            clampedVol == 0 -> colors.coralLight
                            else -> colors.yellowLight
                        },
                        contentColor = when {
                            colors.isPureDark -> colors.pureBlack
                            clampedVol == 0 -> colors.coral
                            else -> colors.ink
                        }
                    )

                    // Volume + button (48dp touch target)
                    val upRecoil = rememberPixelRecoilState(enabled = true, pressedScale = 0.86f)
                    val blurTap = LocalBlurTapEffect.current
                    Box(
                        modifier = Modifier
                            .testTag("volume_step_up_btn")
                            .pixelTapGlow(upRecoil.pressDepth, blurTap, cornerRadius = 8.dp)
                            .graphicsLayer {
                                scaleX = upRecoil.scale
                                scaleY = upRecoil.scale
                            }
                            .minimumInteractiveComponentSize()
                            .size(48.dp, 36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (colors.isPureDark) colors.pureBlack else colors.folderSurface)
                            .border(1.5.dp, colors.border, RoundedCornerShape(8.dp))
                            .clickable(
                                interactionSource = upRecoil.interactionSource,
                                indication = ripple(),
                                onClick = onStepUp
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        PixelIcon(
                            type = PixelIconType.VOLUME_PLUS,
                            contentDescription = stringResource(R.string.cd_volume_up),
                            tint = colors.ink,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // Segmented Pixel Vertical Volume Meter
                    val segmentCount = 12
                    val activeSegments = if (clampedVol == 0) {
                        0
                    } else {
                        kotlin.math.ceil(fraction * segmentCount).toInt().coerceIn(1, segmentCount)
                    }

                    Box(
                        modifier = Modifier
                            .testTag("volume_meter_track")
                            .width(44.dp)
                            .height(172.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (colors.isPureDark) colors.pureBlack else colors.surfaceCard)
                            .border(2.dp, colors.border, RoundedCornerShape(8.dp))
                            .semantics {
                                progressBarRangeInfo = ProgressBarRangeInfo(
                                    current = clampedVol.toFloat(),
                                    range = 0f..safeMax.toFloat()
                                )
                            }
                            .pointerInput(safeMax) {
                                detectTapGestures { offset ->
                                    val h = size.height.toFloat().coerceAtLeast(1f)
                                    val norm = (1f - (offset.y / h)).coerceIn(0f, 1f)
                                    currentOnSetVolume((norm * safeMax).roundToInt())
                                }
                            }
                            .pointerInput(safeMax) {
                                detectVerticalDragGestures(
                                    onDragStart = { offset ->
                                        isDragging = true
                                        val h = size.height.toFloat().coerceAtLeast(1f)
                                        val norm = (1f - (offset.y / h)).coerceIn(0f, 1f)
                                        currentOnSetVolume((norm * safeMax).roundToInt())
                                    },
                                    onVerticalDrag = { change, _ ->
                                        change.consume()
                                        val h = size.height.toFloat().coerceAtLeast(1f)
                                        val norm = (1f - (change.position.y / h)).coerceIn(0f, 1f)
                                        currentOnSetVolume((norm * safeMax).roundToInt())
                                    },
                                    onDragEnd = { isDragging = false },
                                    onDragCancel = { isDragging = false }
                                )
                            }
                            .padding(5.dp)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val gap = 3.dp.toPx()
                            val segH = (size.height - gap * (segmentCount - 1)) / segmentCount

                            for (i in 0 until segmentCount) {
                                val isLit = i < activeSegments
                                val isTopLit = i == activeSegments - 1
                                // Bottom to top
                                val top = size.height - (i + 1) * segH - i * gap
                                val segColor = when {
                                    colors.isPureDark -> if (isLit) colors.pureWhite else colors.pureBlack
                                    !isLit -> colors.surfaceTint
                                    i >= segmentCount - 2 -> colors.coral
                                    i >= segmentCount - 5 -> colors.yellow
                                    isTopLit -> colors.mint
                                    else -> colors.cyan
                                }

                                val insetX = if (isTopLit && isDragging) 0f else 1.dp.toPx()
                                drawRect(
                                    color = segColor,
                                    topLeft = Offset(insetX, top),
                                    size = Size((size.width - insetX * 2f).coerceAtLeast(2f), segH)
                                )

                                if (isLit && !colors.isPureDark) {
                                    // Crisp retro top-left pixel highlight on lit blocks
                                    drawRect(
                                        color = Color.White.copy(alpha = 0.35f),
                                        topLeft = Offset(insetX, top),
                                        size = Size((size.width - insetX * 2f).coerceAtLeast(2f), (segH * 0.28f).coerceAtLeast(1.5f))
                                    )
                                }
                            }
                        }
                    }

                    // Volume - button (48dp touch target)
                    val downRecoil = rememberPixelRecoilState(enabled = true, pressedScale = 0.86f)
                    Box(
                        modifier = Modifier
                            .testTag("volume_step_down_btn")
                            .pixelTapGlow(downRecoil.pressDepth, blurTap, cornerRadius = 8.dp)
                            .graphicsLayer {
                                scaleX = downRecoil.scale
                                scaleY = downRecoil.scale
                            }
                            .minimumInteractiveComponentSize()
                            .size(48.dp, 36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (colors.isPureDark) colors.pureBlack else colors.folderSurface)
                            .border(1.5.dp, colors.border, RoundedCornerShape(8.dp))
                            .clickable(
                                interactionSource = downRecoil.interactionSource,
                                indication = ripple(),
                                onClick = onStepDown
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        PixelIcon(
                            type = PixelIconType.VOLUME_MINUS,
                            contentDescription = stringResource(R.string.cd_volume_down),
                            tint = colors.ink,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // Mute/Unmute speaker icon toggle (48dp touch target)
                    val muteRecoil = rememberPixelRecoilState(enabled = true, pressedScale = 0.85f)
                    val muteBg = when {
                        colors.isPureDark -> if (clampedVol == 0) colors.pureWhite else colors.pureBlack
                        clampedVol == 0 -> colors.coral
                        else -> colors.cyanLight
                    }
                    val muteTint = when {
                        colors.isPureDark -> if (clampedVol == 0) colors.pureBlack else colors.pureWhite
                        clampedVol == 0 -> Color.White
                        else -> colors.ink
                    }

                    Box(
                        modifier = Modifier
                            .testTag("volume_mute_btn")
                            .pixelTapGlow(muteRecoil.pressDepth, blurTap, cornerRadius = 10.dp)
                            .graphicsLayer {
                                scaleX = muteRecoil.scale
                                scaleY = muteRecoil.scale
                            }
                            .minimumInteractiveComponentSize()
                            .size(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(muteBg)
                            .border(1.8.dp, colors.border, RoundedCornerShape(10.dp))
                            .clickable(
                                interactionSource = muteRecoil.interactionSource,
                                indication = ripple(),
                                onClick = onToggleMute
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        AnimatedContent(
                            targetState = speakerIcon,
                            transitionSpec = {
                                (scaleIn(initialScale = 0.72f, animationSpec = tween(140)) + fadeIn(tween(120)))
                                    .togetherWith(scaleOut(targetScale = 0.72f, animationSpec = tween(100)) + fadeOut(tween(90)))
                            },
                            label = "volume_speaker_icon"
                        ) { icon ->
                            PixelIcon(
                                type = icon,
                                contentDescription = stringResource(
                                    if (clampedVol == 0) R.string.cd_volume_unmute else R.string.cd_volume_mute
                                ),
                                tint = muteTint,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Text(
                        text = stringResource(R.string.volume_short_label),
                        style = PixelTimerTextStyle,
                        fontWeight = FontWeight.Bold,
                        color = colors.mutedText,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(1.dp))
                }
            }
        }
    }
}
