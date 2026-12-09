package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.TrackEntity
import com.example.playback.PlaybackUiState
import com.example.ui.theme.PixelTheme
import kotlinx.coroutines.launch
import kotlin.math.abs

@Composable
fun MiniPlayerContent(
    track: TrackEntity,
    playback: PlaybackUiState,
    onExpand: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = PixelTheme.colors
    val view = LocalView.current
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    val barRecoil = rememberPixelRecoilState(enabled = true, pressedScale = 0.975f)
    val blurTap = LocalBlurTapEffect.current
    val swipeOffsetX = remember { Animatable(0f) }
    val swipeThresholdPx = with(density) { 54.dp.toPx() }
    val expandThresholdPx = with(density) { 36.dp.toPx() }

    val latestExpand by rememberUpdatedState(onExpand)
    val latestNext by rememberUpdatedState(onSkipNext)
    val latestPrev by rememberUpdatedState(onSkipPrevious)

    val progress = if (playback.durationMs > 0L) {
        (playback.positionMs.toFloat() / playback.durationMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("mini_player_bar")
            .pixelTapGlow(barRecoil.pressDepth, blurTap, cornerRadius = 14.dp)
            .graphicsLayer {
                scaleX = barRecoil.scale
                scaleY = barRecoil.scale
            }
            .pointerInput(isRtl) {
                var totalDragX = 0f
                var totalDragY = 0f
                var axisLocked = 0 // 0=none, 1=horizontal, 2=vertical
                detectDragGestures(
                    onDragStart = {
                        totalDragX = 0f
                        totalDragY = 0f
                        axisLocked = 0
                    },
                    onDrag = { change, dragAmount ->
                        totalDragX += dragAmount.x
                        totalDragY += dragAmount.y
                        if (axisLocked == 0 && (abs(totalDragX) > 10f || abs(totalDragY) > 10f)) {
                            axisLocked = if (abs(totalDragX) >= abs(totalDragY)) 1 else 2
                        }
                        if (axisLocked == 1) {
                            change.consume()
                            val clamped = totalDragX.coerceIn(-swipeThresholdPx * 1.35f, swipeThresholdPx * 1.35f)
                            scope.launch { swipeOffsetX.snapTo(clamped) }
                        } else if (axisLocked == 2 && totalDragY < 0f) {
                            change.consume()
                        }
                    },
                    onDragEnd = {
                        when (axisLocked) {
                            1 -> {
                                if (abs(totalDragX) >= swipeThresholdPx) {
                                    view.performPixelTapHaptic()
                                    val goNext = if (isRtl) totalDragX > 0f else totalDragX < 0f
                                    if (goNext) latestNext() else latestPrev()
                                }
                                scope.launch {
                                    swipeOffsetX.animateTo(
                                        0f,
                                        spring(
                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                            stiffness = Spring.StiffnessMedium
                                        )
                                    )
                                }
                            }
                            2 -> {
                                if (totalDragY <= -expandThresholdPx) {
                                    view.performPixelTapHaptic()
                                    latestExpand()
                                }
                            }
                        }
                    },
                    onDragCancel = {
                        scope.launch {
                            swipeOffsetX.animateTo(0f, spring(stiffness = Spring.StiffnessMedium))
                        }
                    }
                )
            }
            .clickable(
                interactionSource = barRecoil.interactionSource,
                indication = ripple(),
                onClick = {
                    view.performPixelTickHaptic()
                    onExpand()
                }
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .graphicsLayer {
                        translationX = swipeOffsetX.value
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                PixelArtwork(
                    track = track,
                    size = 42.dp,
                    isPlaying = playback.isPlaying
                )
                Spacer(modifier = Modifier.width(10.dp))
                AnimatedContent(
                    targetState = track,
                    transitionSpec = {
                        (slideInVertically(tween(220)) { it / 2 } + fadeIn(tween(200)) + scaleIn(initialScale = 0.95f, animationSpec = tween(220)))
                            .togetherWith(slideOutVertically(tween(160)) { -it / 2 } + fadeOut(tween(140)))
                    },
                    modifier = Modifier.weight(1f),
                    label = "mini_track_switch"
                ) { displayTrack ->
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = displayTrack.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = displayTrack.artist,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.mutedText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(4.dp))
            PixelIconButton(
                icon = if (playback.isPlaying) PixelIconType.PAUSE else PixelIconType.PLAY,
                contentDescription = stringResource(
                    if (playback.isPlaying) R.string.cd_pause else R.string.cd_play
                ),
                onClick = onTogglePlayPause,
                containerColor = colors.coral,
                iconTint = Color.White,
                size = 42.dp,
                modifier = Modifier.testTag("mini_player_play_pause")
            )
            Spacer(modifier = Modifier.width(2.dp))
            PixelActionIconButton(
                onClick = onSkipNext,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("mini_player_next")
            ) {
                PixelIcon(
                    type = PixelIconType.SKIP_NEXT,
                    contentDescription = stringResource(R.string.cd_next),
                    tint = colors.ink,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        PixelMiniProgressBar(progress = progress)
    }
}

@Composable
fun MiniPlayerBar(
    track: TrackEntity,
    playback: PlaybackUiState,
    onExpand: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = PixelTheme.colors
    val shape = RoundedCornerShape(14.dp)
    val shadowOffset = 3.dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 580.dp)
                .fillMaxWidth()
                .padding(end = shadowOffset, bottom = shadowOffset)
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(x = shadowOffset, y = shadowOffset)
                    .clip(shape)
                    .background(colors.shadow)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(colors.creamSurface)
                    .border(2.dp, colors.border, shape)
            ) {
                MiniPlayerContent(
                    track = track,
                    playback = playback,
                    onExpand = onExpand,
                    onTogglePlayPause = onTogglePlayPause,
                    onSkipNext = onSkipNext,
                    onSkipPrevious = onSkipPrevious
                )
            }
        }
    }
}
