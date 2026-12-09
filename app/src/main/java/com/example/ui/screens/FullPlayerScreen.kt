package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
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
import com.example.data.model.AudioEqPreset
import com.example.data.model.AudioFxConfig
import com.example.data.model.RepeatModeOption
import com.example.data.model.TrackSourceType
import com.example.playback.PlaybackUiState
import com.example.ui.components.AudioFxBottomSheet
import com.example.ui.components.PixelActionIconButton
import com.example.ui.components.PixelArtwork
import com.example.ui.components.PixelBadge
import com.example.ui.components.PixelCard
import com.example.ui.components.PixelEqualizerBars
import com.example.ui.components.PixelIcon
import com.example.ui.components.PixelIconButton
import com.example.ui.components.PixelIconType
import com.example.ui.components.PixelSeekBar
import com.example.ui.components.formatDurationMs
import com.example.ui.components.performPixelTapHaptic
import com.example.ui.components.rememberPixelRecoilState
import com.example.ui.components.rememberTrackCoverPalette
import com.example.ui.theme.PixelInk
import com.example.ui.theme.PixelTheme
import com.example.ui.theme.PixelTimerTextStyle
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun FullPlayerScreen(
    track: TrackEntity,
    queueTracks: List<TrackEntity>,
    playback: PlaybackUiState,
    audioFx: AudioFxConfig,
    onClose: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onSeekByDelta: (Long) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleOffline: () -> Unit,
    onStartSleepTimer: (Int) -> Unit,
    onCancelSleepTimer: () -> Unit,
    onPlayQueueItem: (Int) -> Unit,
    onToggleFxEnabled: (Boolean) -> Unit,
    onSelectPreset: (AudioEqPreset) -> Unit,
    onUpdateBand: (Int, Int) -> Unit,
    onUpdateBassBoost: (Int) -> Unit,
    onSetSpeedAndPitch: (Float, Float) -> Unit,
    onResetFx: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(enabled = true, onBack = onClose)

    val colors = PixelTheme.colors
    val view = LocalView.current
    val density = LocalDensity.current
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val scope = rememberCoroutineScope()

    var showSleepMenu by remember { mutableStateOf(false) }
    var showQueue by remember { mutableStateOf(false) }
    var showFxSheet by remember { mutableStateOf(false) }

    val dismissOffsetY = remember { Animatable(0f) }
    val dismissThresholdPx = with(density) { 110.dp.toPx() }
    val latestClose by rememberUpdatedState(onClose)

    val swipeArtOffsetX = remember { Animatable(0f) }
    val artSwipeThresholdPx = with(density) { 64.dp.toPx() }
    val latestNext by rememberUpdatedState(onSkipNext)
    val latestPrev by rememberUpdatedState(onSkipPrevious)

    var isSeeking by remember { mutableStateOf(false) }
    var sliderDragMs by remember { mutableFloatStateOf(0f) }

    val totalMs = playback.durationMs.coerceAtLeast(track.durationMs).coerceAtLeast(1L)
    val displayPosMs = if (isSeeking) sliderDragMs.toLong() else playback.positionMs.coerceAtMost(totalMs)

    val pulseTransition = rememberInfiniteTransition(label = "player_glow")
    val glowAlpha by pulseTransition.animateFloat(
        initialValue = 0.18f,
        targetValue = 0.38f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

    val coverPalette = rememberTrackCoverPalette(track)
    val blendedPrimary by animateColorAsState(
        targetValue = coverPalette.primary,
        animationSpec = tween(durationMillis = 550),
        label = "cover_blend_primary"
    )
    val blendedSecondary by animateColorAsState(
        targetValue = coverPalette.secondary,
        animationSpec = tween(durationMillis = 550),
        label = "cover_blend_secondary"
    )

    val backgroundModifier = if (colors.isPureDark) {
        Modifier.background(colors.pureBlack)
    } else {
        val topMix = lerp(colors.skyBgGlow, blendedPrimary, if (colors.isDark) 0.56f else 0.44f)
        val midMix = lerp(colors.skyBg, blendedSecondary, if (colors.isDark) 0.40f else 0.34f)
        val bottomMix = lerp(colors.skyBg, blendedPrimary, if (colors.isDark) 0.24f else 0.18f)
        val gridDotColor = lerp(colors.cyan, blendedPrimary, 0.72f)
            .copy(alpha = if (colors.isDark) 0.10f else 0.12f)

        Modifier
            .background(
                Brush.verticalGradient(
                    colors = listOf(topMix, midMix, bottomMix)
                )
            )
            .drawBehind {
                val auraCenter = Offset(size.width * 0.5f, size.height * 0.34f)
                val auraRadius = (size.minDimension * 0.85f).coerceAtLeast(1f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            blendedPrimary.copy(alpha = if (colors.isDark) 0.30f else 0.25f),
                            blendedSecondary.copy(alpha = if (colors.isDark) 0.16f else 0.13f),
                            Color.Transparent
                        ),
                        center = auraCenter,
                        radius = auraRadius
                    ),
                    radius = auraRadius,
                    center = auraCenter
                )
                val step = 28.dp.toPx()
                val dotRadius = 1.3.dp.toPx()
                var y = step / 2f
                while (y < size.height) {
                    var x = step / 2f
                    while (x < size.width) {
                        drawCircle(
                            color = gridDotColor,
                            radius = dotRadius,
                            center = Offset(x, y)
                        )
                        x += step
                    }
                    y += step
                }
            }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                translationY = dismissOffsetY.value
            }
            .then(backgroundModifier)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        detectVerticalDragGestures(
                            onDragEnd = {
                                if (dismissOffsetY.value >= dismissThresholdPx) {
                                    view.performPixelTapHaptic()
                                    latestClose()
                                } else {
                                    scope.launch {
                                        dismissOffsetY.animateTo(
                                            0f,
                                            spring(
                                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                                stiffness = Spring.StiffnessMedium
                                            )
                                        )
                                    }
                                }
                            },
                            onDragCancel = {
                                scope.launch { dismissOffsetY.animateTo(0f) }
                            },
                            onVerticalDrag = { change, dragAmount ->
                                change.consume()
                                val next = (dismissOffsetY.value + dragAmount).coerceAtLeast(0f)
                                scope.launch { dismissOffsetY.snapTo(next) }
                            }
                        )
                    },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                PixelIconButton(
                    icon = PixelIconType.CHEVRON_DOWN,
                    contentDescription = stringResource(R.string.cd_close_player),
                    onClick = onClose,
                    containerColor = colors.surfaceCard,
                    size = 44.dp,
                    modifier = Modifier.testTag("player_minimize_btn")
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.now_playing),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.ink
                    )
                    PixelBadge(
                        text = stringResource(R.string.background_ready),
                        containerColor = colors.mintLight,
                        contentColor = if (colors.isDark) colors.mint else PixelInk
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box {
                        PixelIconButton(
                            icon = PixelIconType.BEDTIME,
                            contentDescription = stringResource(R.string.sleep_timer),
                            onClick = { showSleepMenu = true },
                            containerColor = if (playback.sleepTimerRemainingSec != null) colors.yellow else colors.surfaceCard,
                            iconTint = if (playback.sleepTimerRemainingSec != null) PixelInk else colors.ink,
                            size = 44.dp,
                            modifier = Modifier.testTag("player_sleep_btn")
                        )
                        DropdownMenu(
                            expanded = showSleepMenu,
                            onDismissRequest = { showSleepMenu = false },
                            containerColor = colors.surfaceCard
                        ) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.sleep_off), color = colors.ink) },
                                onClick = {
                                    showSleepMenu = false
                                    onCancelSleepTimer()
                                }
                            )
                            listOf(5, 15, 30, 45, 60).forEach { mins ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            stringResource(R.string.sleep_minutes_format, mins),
                                            color = colors.ink
                                        )
                                    },
                                    onClick = {
                                        showSleepMenu = false
                                        onStartSleepTimer(mins)
                                    }
                                )
                            }
                        }
                    }

                    PixelIconButton(
                        icon = PixelIconType.QUEUE,
                        contentDescription = stringResource(R.string.queue_title),
                        onClick = { showQueue = !showQueue },
                        containerColor = if (showQueue) colors.cyanLight else colors.surfaceCard,
                        iconTint = if (showQueue && colors.isDark) colors.cyan else colors.ink,
                        size = 44.dp,
                        modifier = Modifier.testTag("player_queue_btn")
                    )
                }
            }

            AnimatedVisibility(
                visible = playback.sleepTimerRemainingSec != null,
                enter = expandVertically(tween(200)) + fadeIn(tween(180)),
                exit = shrinkVertically(tween(160)) + fadeOut(tween(140))
            ) {
                playback.sleepTimerRemainingSec?.let { secs ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Spacer(modifier = Modifier.height(8.dp))
                        PixelBadge(
                            text = stringResource(R.string.sleep_remaining_format, secs / 60, secs % 60),
                            containerColor = colors.yellowLight,
                            contentColor = if (colors.isDark) colors.yellow else PixelInk
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            AnimatedContent(
                targetState = showQueue,
                transitionSpec = {
                    (fadeIn(tween(200)) + scaleIn(animationSpec = tween(220), initialScale = 0.96f))
                        .togetherWith(fadeOut(tween(150)) + scaleOut(animationSpec = tween(160), targetScale = 0.96f))
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                label = "player_queue_switch"
            ) { queueVisible ->
                if (queueVisible) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Text(
                            text = stringResource(R.string.queue_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.ink,
                            modifier = Modifier.align(Alignment.Start)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            itemsIndexed(queueTracks, key = { idx, item -> "${item.id}_$idx" }) { index, qTrack ->
                                val active = index == playback.currentIndex
                                PixelCard(
                                    containerColor = when {
                                        colors.isPureDark -> colors.pureBlack
                                        active -> colors.cyanLight
                                        else -> colors.surfaceCard
                                    },
                                    borderColor = if (active) colors.cyan else colors.border,
                                    borderWidth = if (colors.isPureDark && active) 3.dp else 2.dp,
                                    shadowOffset = 2.dp,
                                    onClick = { onPlayQueueItem(index) },
                                    contentPadding = PaddingValues(10.dp),
                                    modifier = Modifier.animateItem()
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        PixelArtwork(track = qTrack, size = 40.dp, isPlaying = active && playback.isPlaying)
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = qTrack.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = colors.ink,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = qTrack.artist,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colors.mutedText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Text(
                                            text = formatDurationMs(qTrack.durationMs),
                                            style = PixelTimerTextStyle,
                                            color = colors.mutedText
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceEvenly
                    ) {
                        val heroCardContainer = if (colors.isPureDark) {
                            colors.pureBlack
                        } else {
                            lerp(colors.creamSurface, blendedPrimary, if (colors.isDark) 0.28f else 0.20f)
                        }
                        val heroCardBorder = if (colors.isPureDark) {
                            colors.border
                        } else {
                            lerp(colors.border, blendedPrimary, if (playback.isPlaying) 0.78f else 0.45f)
                        }
                        val sparklePhase by pulseTransition.animateFloat(
                            initialValue = 0f,
                            targetValue = 6.28318f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(durationMillis = 4800, easing = LinearEasing),
                                repeatMode = RepeatMode.Restart
                            ),
                            label = "hero_sparkles"
                        )
                        val artworkFloatY by pulseTransition.animateFloat(
                            initialValue = if (playback.isPlaying) -3f else 0f,
                            targetValue = if (playback.isPlaying) 3f else 0f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(durationMillis = 1400),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "hero_art_float"
                        )
                        PixelCard(
                            containerColor = heroCardContainer,
                            borderColor = heroCardBorder,
                            shadowOffset = 6.dp,
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .pointerInput(isRtl) {
                                    detectHorizontalDragGestures(
                                        onDragEnd = {
                                            if (abs(swipeArtOffsetX.value) >= artSwipeThresholdPx) {
                                                view.performPixelTapHaptic()
                                                val goNext = if (isRtl) swipeArtOffsetX.value > 0f else swipeArtOffsetX.value < 0f
                                                if (goNext) latestNext() else latestPrev()
                                            }
                                            scope.launch {
                                                swipeArtOffsetX.animateTo(
                                                    0f,
                                                    spring(
                                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                                        stiffness = Spring.StiffnessMedium
                                                    )
                                                )
                                            }
                                        },
                                        onDragCancel = {
                                            scope.launch { swipeArtOffsetX.animateTo(0f) }
                                        },
                                        onHorizontalDrag = { change, dragAmount ->
                                            change.consume()
                                            val clamped = (swipeArtOffsetX.value + dragAmount)
                                                .coerceIn(-artSwipeThresholdPx * 1.4f, artSwipeThresholdPx * 1.4f)
                                            scope.launch { swipeArtOffsetX.snapTo(clamped) }
                                        }
                                    )
                                }
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .then(
                                        if (colors.isPureDark) {
                                            Modifier.background(colors.pureBlack)
                                        } else {
                                            Modifier
                                                .background(
                                                    Brush.radialGradient(
                                                        colors = listOf(
                                                            blendedPrimary.copy(alpha = if (playback.isPlaying) glowAlpha else 0.16f),
                                                            blendedSecondary.copy(alpha = if (playback.isPlaying) glowAlpha * 0.55f else 0.08f),
                                                            Color.Transparent
                                                        )
                                                    )
                                                )
                                                .drawBehind {
                                                    if (playback.isPlaying) {
                                                        val pixelSz = 4.dp.toPx()
                                                        val cx = size.width * 0.5f
                                                        val cy = size.height * 0.45f
                                                        val rx = size.width * 0.40f
                                                        val ry = size.height * 0.36f
                                                        for (i in 0 until 6) {
                                                            val angle = sparklePhase + i * 1.0472f
                                                            val px = cx + cos(angle) * rx
                                                            val py = cy + sin(angle * 1.3f) * ry
                                                            val spAlpha = 0.22f + 0.22f * ((sin(sparklePhase * 2f + i) + 1f) * 0.5f)
                                                            val spColor = if (i % 2 == 0) blendedPrimary else blendedSecondary
                                                            drawRect(
                                                                color = spColor.copy(alpha = spAlpha),
                                                                topLeft = Offset(px - pixelSz / 2f, py - pixelSz / 2f),
                                                                size = Size(pixelSz, pixelSz)
                                                            )
                                                        }
                                                    }
                                                }
                                        }
                                    )
                                    .padding(18.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    AnimatedContent(
                                        targetState = track,
                                        transitionSpec = {
                                            (slideInHorizontally(tween(240)) { it / 4 } + scaleIn(animationSpec = tween(240), initialScale = 0.92f) + fadeIn(tween(200)))
                                                .togetherWith(slideOutHorizontally(tween(180)) { -it / 4 } + scaleOut(animationSpec = tween(180), targetScale = 0.92f) + fadeOut(tween(150)))
                                        },
                                        modifier = Modifier.graphicsLayer {
                                            translationX = swipeArtOffsetX.value
                                            translationY = artworkFloatY
                                        },
                                        label = "full_player_artwork_switch"
                                    ) { currentTrack ->
                                        PixelArtwork(
                                            track = currentTrack,
                                            size = 200.dp,
                                            isPlaying = false,
                                            animateBeat = playback.isPlaying,
                                            accentBorderColor = blendedPrimary
                                        )
                                    }

                                    PixelEqualizerBars(
                                        isPlaying = playback.isPlaying,
                                        barCount = 9,
                                        useLiveAudio = true,
                                        modifier = Modifier
                                            .fillMaxWidth(0.72f)
                                            .height(34.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AnimatedContent(
                                targetState = track,
                                transitionSpec = {
                                    fadeIn(tween(200)).togetherWith(fadeOut(tween(150)))
                                },
                                modifier = Modifier.weight(1f),
                                label = "full_player_meta"
                            ) { displayTrack ->
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = displayTrack.title,
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.ink,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${displayTrack.artist} • ${displayTrack.album}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.mutedText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            if (track.sourceType == TrackSourceType.IMPORTED) {
                                PixelActionIconButton(
                                    onClick = onToggleOffline,
                                    modifier = Modifier.testTag("player_offline_btn")
                                ) {
                                    PixelIcon(
                                        type = if (track.isOfflineAvailable) PixelIconType.CLOUD_DONE else PixelIconType.CLOUD_DOWNLOAD,
                                        contentDescription = stringResource(R.string.save_offline),
                                        tint = if (track.isOfflineAvailable) colors.mint else colors.ink,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }

                            val favPop by animateFloatAsState(
                                targetValue = if (track.isFavorite) 1.18f else 1f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMedium
                                ),
                                label = "player_fav_pop"
                            )
                            PixelActionIconButton(
                                onClick = onToggleFavorite,
                                modifier = Modifier.testTag("player_favorite_btn")
                            ) {
                                PixelIcon(
                                    type = if (track.isFavorite) PixelIconType.HEART_FILLED else PixelIconType.HEART_OUTLINE,
                                    contentDescription = stringResource(R.string.cd_favorite),
                                    tint = if (track.isFavorite) colors.coral else colors.mutedText,
                                    modifier = Modifier
                                        .size(22.dp)
                                        .graphicsLayer {
                                            scaleX = favPop
                                            scaleY = favPop
                                        }
                                )
                            }
                        }

                        Column(modifier = Modifier.fillMaxWidth()) {
                            PixelSeekBar(
                                value = displayPosMs.toFloat(),
                                onValueChange = {
                                    isSeeking = true
                                    sliderDragMs = it
                                },
                                onValueChangeFinished = {
                                    isSeeking = false
                                    onSeekTo(sliderDragMs.toLong())
                                },
                                valueRange = 0f..totalMs.toFloat(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("player_seek_slider")
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = formatDurationMs(displayPosMs),
                                    style = PixelTimerTextStyle,
                                    color = colors.ink
                                )
                                Text(
                                    text = formatDurationMs(totalMs),
                                    style = PixelTimerTextStyle,
                                    color = colors.mutedText
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Quick Studio & -10s/+10s strip
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PixelActionIconButton(
                                onClick = { onSeekByDelta(-10_000L) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("player_replay_10_btn")
                            ) {
                                PixelIcon(
                                    type = PixelIconType.REPLAY_10,
                                    contentDescription = stringResource(R.string.cd_replay_10),
                                    tint = colors.ink,
                                    modifier = Modifier.size(21.dp)
                                )
                            }

                            val fxActive = audioFx.isEqActive || audioFx.isSpeedModified
                            val fxPillShape = RoundedCornerShape(10.dp)
                            val fxRecoil = rememberPixelRecoilState(enabled = true, pressedScale = 0.93f)
                            Row(
                                modifier = Modifier
                                    .testTag("player_fx_studio_btn")
                                    .graphicsLayer {
                                        scaleX = fxRecoil.scale
                                        scaleY = fxRecoil.scale
                                    }
                                    .minimumInteractiveComponentSize()
                                    .clip(fxPillShape)
                                    .background(
                                        when {
                                            colors.isPureDark -> if (fxActive) colors.pureWhite else colors.pureBlack
                                            fxActive -> colors.cyanLight
                                            else -> colors.surfaceCard
                                        }
                                    )
                                    .border(1.8.dp, if (fxActive && !colors.isPureDark) colors.cyan else colors.border, fxPillShape)
                                    .clickable(
                                        interactionSource = fxRecoil.interactionSource,
                                        indication = ripple(),
                                        onClick = {
                                            view.performPixelTapHaptic()
                                            showFxSheet = true
                                        }
                                    )
                                    .padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                PixelIcon(
                                    type = PixelIconType.EQUALIZER,
                                    contentDescription = stringResource(R.string.fx_studio_title),
                                    tint = when {
                                        colors.isPureDark -> if (fxActive) colors.pureBlack else colors.pureWhite
                                        fxActive && colors.isDark -> colors.cyan
                                        else -> colors.ink
                                    },
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = stringResource(R.string.fx_pill_label),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = when {
                                        colors.isPureDark -> if (fxActive) colors.pureBlack else colors.pureWhite
                                        else -> colors.ink
                                    }
                                )
                                if (audioFx.isSpeedModified) {
                                    Text(
                                        text = String.format(Locale.US, "• %.2fx", audioFx.speed),
                                        style = PixelTimerTextStyle,
                                        color = when {
                                            colors.isPureDark -> if (fxActive) colors.pureBlack else colors.pureWhite
                                            else -> colors.coral
                                        }
                                    )
                                }
                            }

                            PixelActionIconButton(
                                onClick = { onSeekByDelta(10_000L) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("player_forward_10_btn")
                            ) {
                                PixelIcon(
                                    type = PixelIconType.FORWARD_10,
                                    contentDescription = stringResource(R.string.cd_forward_10),
                                    tint = colors.ink,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val shuffleScale by animateFloatAsState(
                                targetValue = if (playback.shuffleEnabled) 1.14f else 1f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMedium
                                ),
                                label = "player_shuffle_scale"
                            )
                            PixelActionIconButton(
                                onClick = onToggleShuffle,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("player_shuffle_btn")
                            ) {
                                PixelIcon(
                                    type = PixelIconType.SHUFFLE,
                                    contentDescription = stringResource(R.string.shuffle_label),
                                    tint = if (playback.shuffleEnabled) colors.cyan else colors.mutedText,
                                    modifier = Modifier
                                        .size(22.dp)
                                        .graphicsLayer {
                                            scaleX = shuffleScale
                                            scaleY = shuffleScale
                                        }
                                )
                            }

                            PixelIconButton(
                                icon = PixelIconType.SKIP_PREV,
                                contentDescription = stringResource(R.string.cd_previous),
                                onClick = onSkipPrevious,
                                containerColor = colors.surfaceCard,
                                size = 54.dp,
                                modifier = Modifier.testTag("player_prev_btn")
                            )

                            val playPulseScale by animateFloatAsState(
                                targetValue = if (playback.isPlaying) 1.05f else 1f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMedium
                                ),
                                label = "player_play_pop"
                            )
                            PixelIconButton(
                                icon = if (playback.isPlaying) PixelIconType.PAUSE else PixelIconType.PLAY,
                                contentDescription = stringResource(
                                    if (playback.isPlaying) R.string.cd_pause else R.string.cd_play
                                ),
                                onClick = onTogglePlayPause,
                                containerColor = colors.coral,
                                iconTint = Color.White,
                                size = 68.dp,
                                modifier = Modifier
                                    .testTag("player_play_pause_btn")
                                    .graphicsLayer {
                                        scaleX = playPulseScale
                                        scaleY = playPulseScale
                                    }
                            )

                            PixelIconButton(
                                icon = PixelIconType.SKIP_NEXT,
                                contentDescription = stringResource(R.string.cd_next),
                                onClick = onSkipNext,
                                containerColor = colors.surfaceCard,
                                size = 54.dp,
                                modifier = Modifier.testTag("player_next_btn")
                            )

                            PixelActionIconButton(
                                onClick = onCycleRepeat,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("player_repeat_btn")
                            ) {
                                AnimatedContent(
                                    targetState = playback.repeatMode,
                                    transitionSpec = {
                                        (scaleIn(animationSpec = tween(150), initialScale = 0.72f) + fadeIn(tween(120)))
                                            .togetherWith(scaleOut(animationSpec = tween(100), targetScale = 0.72f) + fadeOut(tween(90)))
                                    },
                                    label = "player_repeat_anim"
                                ) { repeatMode ->
                                    PixelIcon(
                                        type = if (repeatMode == RepeatModeOption.ONE) {
                                            PixelIconType.REPEAT_ONE
                                        } else {
                                            PixelIconType.REPEAT
                                        },
                                        contentDescription = stringResource(R.string.repeat_label),
                                        tint = if (repeatMode != RepeatModeOption.OFF) colors.cyan else colors.mutedText,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showFxSheet) {
        AudioFxBottomSheet(
            audioFx = audioFx,
            onDismiss = { showFxSheet = false },
            onToggleEnabled = onToggleFxEnabled,
            onSelectPreset = onSelectPreset,
            onUpdateBand = onUpdateBand,
            onUpdateBassBoost = onUpdateBassBoost,
            onSetSpeedAndPitch = onSetSpeedAndPitch,
            onReset = onResetFx
        )
    }
}
