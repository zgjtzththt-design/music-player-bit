package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ui.components.PixelBadge
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelIconType
import com.example.ui.components.performPixelTapHaptic
import com.example.ui.components.performPixelTickHaptic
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
import com.example.ui.theme.PixelYellowLight
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilkscreenFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

private data class PixelConfettiParticle(
    val angleRad: Float,
    val speedFactor: Float,
    val sizeUnits: Float,
    val colorIndex: Int,
    val isNote: Boolean
)

/**
 * Animated Soft-Pixel Easter Egg Modal triggered by tapping Version 1.0 repeatedly.
 * Transitions smoothly through:
 *  Phase 0: Wobbling speckled pixel egg with glowing rings & forming cracks
 *  Phase 1: Splitting shell halves + soft pixel confetti explosion
 *  Phase 2: Dancing 8-bit PixelChick DJ mascot (tap stage to jump & boost groove!)
 */
@Composable
fun PixelEasterEggDialog(
    onDismiss: () -> Unit
) {
    val colors = PixelTheme.colors
    val view = LocalView.current
    val scope = rememberCoroutineScope()

    var runId by remember { mutableIntStateOf(0) }
    // 0 = egg wobble, 1 = cracking burst, 2 = hatched dancing mascot
    var hatchPhase by remember { mutableIntStateOf(0) }
    var comboCount by remember { mutableIntStateOf(0) }
    var paletteShift by remember { mutableIntStateOf(0) }

    val burstProgress = remember { Animatable(0f) }
    val mascotJump = remember { Animatable(0f) }
    val dialogEnter = remember { Animatable(0.84f) }

    LaunchedEffect(Unit) {
        dialogEnter.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }

    LaunchedEffect(runId) {
        hatchPhase = 0
        comboCount = 0
        burstProgress.snapTo(0f)
        mascotJump.snapTo(0f)

        delay(1150L)
        if (hatchPhase == 0) {
            hatchPhase = 1
            view.performPixelTapHaptic()
            launch {
                burstProgress.snapTo(0f)
                burstProgress.animateTo(1f, tween(durationMillis = 820, easing = FastOutSlowInEasing))
            }
            delay(520L)
            hatchPhase = 2
            mascotJump.snapTo(1f)
            mascotJump.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "easter_egg_loop")
    val beatPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28318f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "easter_beat"
    )
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "easter_glow"
    )

    val particles = remember {
        List(28) { idx ->
            PixelConfettiParticle(
                angleRad = (idx / 28f) * 6.28318f + (idx % 3) * 0.14f,
                speedFactor = 0.55f + (idx % 5) * 0.16f,
                sizeUnits = if (idx % 4 == 0) 4.5f else 3.2f,
                colorIndex = idx % 5,
                isNote = idx % 7 == 0
            )
        }
    }

    fun handleStageTap() {
        when (hatchPhase) {
            0 -> {
                // Crack open immediately on tap!
                view.performPixelTapHaptic()
                hatchPhase = 1
                scope.launch {
                    launch {
                        burstProgress.snapTo(0f)
                        burstProgress.animateTo(1f, tween(durationMillis = 760, easing = FastOutSlowInEasing))
                    }
                    delay(420L)
                    hatchPhase = 2
                    mascotJump.snapTo(1f)
                    mascotJump.animateTo(
                        targetValue = 0f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
                }
            }
            1 -> {
                view.performPixelTickHaptic()
            }
            else -> {
                view.performPixelTapHaptic()
                comboCount++
                paletteShift++
                scope.launch {
                    launch {
                        burstProgress.snapTo(0f)
                        burstProgress.animateTo(1f, tween(durationMillis = 680, easing = FastOutSlowInEasing))
                    }
                    launch {
                        mascotJump.snapTo(1f)
                        mascotJump.animateTo(
                            targetValue = 0f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            )
                        )
                    }
                }
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        BackHandler(onBack = onDismiss)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (colors.isPureDark) colors.pureBlack.copy(alpha = 0.88f)
                    else Color(0xFF0A111E).copy(alpha = 0.68f)
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 20.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            val cardShape = RoundedCornerShape(28.dp)
            val stageShape = RoundedCornerShape(22.dp)

            val shellBrush = if (colors.isPureDark) {
                Brush.verticalGradient(listOf(colors.pureBlack, colors.pureBlack))
            } else if (colors.isDark) {
                Brush.verticalGradient(listOf(Color(0xFF1A253B), Color(0xFF131B2C)))
            } else {
                Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF3FAFF), Color(0xFFF6F1FF)))
            }

            val stageBrush = if (colors.isPureDark) {
                Brush.verticalGradient(listOf(colors.pureBlack, colors.pureBlack))
            } else if (colors.isDark) {
                Brush.verticalGradient(listOf(Color(0xFF10192B), Color(0xFF1C2944)))
            } else {
                Brush.verticalGradient(listOf(PixelCyanLight.copy(alpha = 0.72f), PixelLavenderLight.copy(alpha = 0.82f), PixelMintLight.copy(alpha = 0.68f)))
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .testTag("easter_egg_dialog")
                    .graphicsLayer {
                        scaleX = dialogEnter.value
                        scaleY = dialogEnter.value
                    }
                    .drawBehind {
                        if (!colors.isPureDark) {
                            drawRoundRect(
                                color = colors.cyan.copy(alpha = 0.16f * glowPulse),
                                topLeft = Offset(-6.dp.toPx(), -4.dp.toPx()),
                                size = Size(size.width + 12.dp.toPx(), size.height + 14.dp.toPx()),
                                cornerRadius = CornerRadius(32.dp.toPx(), 32.dp.toPx())
                            )
                        }
                    }
                    .clip(cardShape)
                    .background(shellBrush)
                    .border(
                        width = if (colors.isPureDark) 2.5.dp else 1.5.dp,
                        color = if (colors.isPureDark) colors.pureWhite else colors.cyan.copy(alpha = 0.42f),
                        shape = cardShape
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {} // Consume inside clicks so backdrop doesn't dismiss
                    )
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header Badges
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PixelBadge(
                        text = stringResource(R.string.about_easter_badge),
                        containerColor = if (colors.isPureDark) colors.pureWhite else colors.yellowLight,
                        contentColor = if (colors.isPureDark) colors.pureBlack else PixelInk
                    )
                    if (comboCount > 0) {
                        PixelBadge(
                            text = stringResource(R.string.about_easter_combo_format, comboCount),
                            containerColor = if (colors.isPureDark) colors.pureWhite else colors.coral,
                            contentColor = if (colors.isPureDark) colors.pureBlack else colors.pureWhite
                        )
                    } else {
                        PixelBadge(
                            text = "v1.0",
                            containerColor = if (colors.isPureDark) colors.pureBlack else colors.cyanLight,
                            contentColor = if (colors.isPureDark) colors.pureWhite else colors.ink
                        )
                    }
                }

                // Animated Soft-Pixel Stage Canvas
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .testTag("easter_egg_stage")
                        .minimumInteractiveComponentSize()
                        .clip(stageShape)
                        .background(stageBrush)
                        .border(
                            width = if (colors.isPureDark) 2.dp else 1.5.dp,
                            color = if (colors.isPureDark) colors.pureWhite else colors.border.copy(alpha = 0.14f),
                            shape = stageShape
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(),
                            onClick = { handleStageTap() }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val particlePalette = if (colors.isPureDark) {
                            listOf(colors.pureWhite)
                        } else {
                            listOf(
                                PixelCyan,
                                PixelCoral,
                                PixelYellow,
                                PixelMint,
                                PixelLavender
                            )
                        }

                        // Soft ambient glow halo behind egg/mascot
                        val center = Offset(size.width / 2f, size.height * 0.54f)
                        val haloColor = if (colors.isPureDark) {
                            colors.pureWhite.copy(alpha = 0.08f)
                        } else {
                            particlePalette[paletteShift % particlePalette.size].copy(alpha = 0.20f + 0.10f * glowPulse)
                        }
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(haloColor, Color.Transparent),
                                center = center,
                                radius = size.minDimension * 0.52f
                            ),
                            center = center,
                            radius = size.minDimension * 0.52f
                        )

                        // Soft twinkling pixel stars in corners
                        val starCoords = listOf(
                            0.14f to 0.20f,
                            0.85f to 0.18f,
                            0.18f to 0.76f,
                            0.84f to 0.72f,
                            0.32f to 0.16f,
                            0.68f to 0.22f
                        )
                        starCoords.forEachIndexed { idx, (nx, ny) ->
                            val sx = nx * size.width
                            val sy = ny * size.height + sin(beatPhase + idx * 1.1f) * 3.dp.toPx()
                            val tw = 0.35f + 0.65f * ((sin(beatPhase * 1.5f + idx * 0.9f) + 1f) * 0.5f)
                            val pUnit = (2.2f + (idx % 2) * 0.8f).dp.toPx()
                            val sc = particlePalette[(idx + paletteShift) % particlePalette.size].copy(alpha = tw)
                            drawRect(sc, Offset(sx - pUnit, sy), Size(pUnit * 3f, pUnit))
                            drawRect(sc, Offset(sx, sy - pUnit), Size(pUnit, pUnit * 3f))
                        }

                        // Ground shadow pill (pixelated soft shadow)
                        val jumpLift = mascotJump.value
                        val bounceBob = if (hatchPhase == 2) ((sin(beatPhase * 2f) + 1f) * 0.5f) else 0f
                        val totalLiftRatio = (jumpLift * 0.45f + bounceBob * 0.12f).coerceIn(0f, 1f)
                        val shadowW = (62.dp.toPx()) * (1f - totalLiftRatio * 0.38f)
                        val shadowH = 7.dp.toPx()
                        val shadowY = size.height * 0.82f
                        drawRect(
                            color = if (colors.isPureDark) colors.pureWhite.copy(alpha = 0.25f) else colors.ink.copy(alpha = 0.14f),
                            topLeft = Offset(center.x - shadowW / 2f, shadowY),
                            size = Size(shadowW, shadowH)
                        )

                        // Pixel sprite unit size
                        val unit = (size.minDimension / 24f).coerceAtLeast(4f)

                        when (hatchPhase) {
                            0 -> {
                                // Wobbling Pixel Easter Egg with subtle crack preview
                                val wobble = sin(beatPhase * 3f) * 5.dp.toPx()
                                val squashY = 1f + sin(beatPhase * 6f) * 0.04f
                                val eggTopLeft = Offset(
                                    x = center.x - (14 * unit) / 2f + wobble,
                                    y = center.y - (16 * unit) / 2f
                                )
                                drawPixelMatrix(
                                    matrix = PIXEL_EGG_MATRIX,
                                    topLeft = eggTopLeft,
                                    cellWidth = unit,
                                    cellHeight = unit * squashY,
                                    colorMap = mapOf(
                                        'O' to if (colors.isPureDark) colors.pureWhite else PixelInk,
                                        'W' to if (colors.isPureDark) colors.pureBlack else Color(0xFFFFFCF2),
                                        'C' to if (colors.isPureDark) colors.pureWhite else PixelCyan,
                                        'M' to if (colors.isPureDark) colors.pureWhite else PixelMint,
                                        'P' to if (colors.isPureDark) colors.pureWhite else PixelCoral,
                                        'Y' to if (colors.isPureDark) colors.pureWhite else PixelYellow,
                                        'K' to if (colors.isPureDark) colors.pureWhite else PixelInk
                                    )
                                )
                            }

                            1 -> {
                                // Cracking apart top & bottom shell halves
                                val split = burstProgress.value.coerceIn(0f, 1f)
                                val topOffset = -split * 30.dp.toPx()
                                val bottomOffset = split * 14.dp.toPx()
                                val baseLeft = center.x - (14 * unit) / 2f
                                val baseTop = center.y - (16 * unit) / 2f
                                val eggColors = mapOf(
                                    'O' to if (colors.isPureDark) colors.pureWhite else PixelInk,
                                    'W' to if (colors.isPureDark) colors.pureBlack else Color(0xFFFFFCF2),
                                    'C' to if (colors.isPureDark) colors.pureWhite else PixelCyan,
                                    'M' to if (colors.isPureDark) colors.pureWhite else PixelMint,
                                    'P' to if (colors.isPureDark) colors.pureWhite else PixelCoral,
                                    'Y' to if (colors.isPureDark) colors.pureWhite else PixelYellow
                                )
                                drawPixelMatrix(
                                    matrix = PIXEL_EGG_TOP_HALF,
                                    topLeft = Offset(baseLeft, baseTop + topOffset),
                                    cellWidth = unit,
                                    cellHeight = unit,
                                    colorMap = eggColors
                                )
                                drawPixelMatrix(
                                    matrix = PIXEL_EGG_BOTTOM_HALF,
                                    topLeft = Offset(baseLeft, baseTop + 8 * unit + bottomOffset),
                                    cellWidth = unit,
                                    cellHeight = unit,
                                    colorMap = eggColors
                                )
                            }

                            else -> {
                                // Hatched Dancing PixelChick DJ Mascot!
                                val isArmUp = sin(beatPhase * 2f) >= 0f
                                val isBlinking = sin(beatPhase * 0.5f) > 0.94f
                                val bouncePx = sin(beatPhase * 2f) * 5.dp.toPx()
                                val jumpPx = jumpLift * 34.dp.toPx()
                                val swayPx = cos(beatPhase) * 4.dp.toPx()

                                val spriteMatrix = when {
                                    isBlinking -> PIXEL_CHICK_BLINK_MATRIX
                                    isArmUp -> PIXEL_CHICK_UP_MATRIX
                                    else -> PIXEL_CHICK_DOWN_MATRIX
                                }
                                val accentMain = particlePalette[paletteShift % particlePalette.size]
                                val accentSub = particlePalette[(paletteShift + 1) % particlePalette.size]

                                val spriteLeft = center.x - (16 * unit) / 2f + swayPx
                                val spriteTop = center.y - (16 * unit) / 2f - bouncePx - jumpPx

                                drawPixelMatrix(
                                    matrix = spriteMatrix,
                                    topLeft = Offset(spriteLeft, spriteTop),
                                    cellWidth = unit,
                                    cellHeight = unit,
                                    colorMap = mapOf(
                                        'O' to if (colors.isPureDark) colors.pureWhite else PixelInk,
                                        'Y' to if (colors.isPureDark) colors.pureWhite else DarkYellow,
                                        'L' to if (colors.isPureDark) colors.pureWhite else PixelYellowLight,
                                        'B' to if (colors.isPureDark) colors.pureBlack else DarkCoral,
                                        'H' to if (colors.isPureDark) colors.pureWhite else accentMain,
                                        'C' to if (colors.isPureDark) colors.pureWhite else accentSub,
                                        'E' to if (colors.isPureDark) colors.pureBlack else PixelInk,
                                        'W' to if (colors.isPureDark) colors.pureBlack else colors.pureWhite
                                    )
                                )

                                // Orbiting floating pixel music notes around the mascot
                                val noteA = Offset(
                                    x = center.x - 66.dp.toPx() + cos(beatPhase) * 6.dp.toPx(),
                                    y = center.y - 36.dp.toPx() + sin(beatPhase * 2f) * 8.dp.toPx()
                                )
                                val noteB = Offset(
                                    x = center.x + 56.dp.toPx() + sin(beatPhase) * 6.dp.toPx(),
                                    y = center.y - 28.dp.toPx() - sin(beatPhase * 2f) * 8.dp.toPx()
                                )
                                drawMiniPixelNote(
                                    topLeft = noteA,
                                    unit = 3.dp.toPx(),
                                    color = if (colors.isPureDark) colors.pureWhite else accentMain
                                )
                                drawMiniPixelNote(
                                    topLeft = noteB,
                                    unit = 3.dp.toPx(),
                                    color = if (colors.isPureDark) colors.pureWhite else accentSub
                                )
                            }
                        }

                        // Soft Pixel Confetti Burst (when cracking or when tapped)
                        val burst = burstProgress.value
                        if (burst in 0.01f..0.99f) {
                            val alpha = (1f - burst).coerceIn(0f, 1f)
                            val maxRadius = size.minDimension * 0.56f
                            particles.forEach { p ->
                                val dist = burst * p.speedFactor * maxRadius
                                val px = center.x + cos(p.angleRad) * dist
                                val py = center.y + sin(p.angleRad) * dist + (burst * burst * 28.dp.toPx())
                                val pSize = p.sizeUnits.dp.toPx()
                                val c = particlePalette[(p.colorIndex + paletteShift) % particlePalette.size].copy(alpha = alpha)
                                if (p.isNote) {
                                    drawMiniPixelNote(Offset(px, py), pSize * 0.65f, c)
                                } else {
                                    drawRect(c, Offset(px, py), Size(pSize, pSize))
                                }
                            }
                        }
                    }
                }

                // Dynamic Title & Subtitle
                AnimatedContent(
                    targetState = hatchPhase >= 2,
                    transitionSpec = {
                        (fadeIn(tween(220)) + scaleIn(initialScale = 0.92f)) togetherWith
                            (fadeOut(tween(150)) + scaleOut(targetScale = 0.96f))
                    },
                    label = "easter_title_anim"
                ) { hatched ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = stringResource(
                                if (hatched) R.string.about_easter_title_hatched
                                else R.string.about_easter_title_hatching
                            ),
                            fontFamily = SilkscreenFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = colors.ink,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = stringResource(R.string.about_easter_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.mutedText,
                            textAlign = TextAlign.Center,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Bottom Action Row (48.dp+ touch targets)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PixelButton(
                        text = stringResource(R.string.about_easter_replay),
                        icon = PixelIconType.SPARKLE,
                        onClick = {
                            view.performPixelTickHaptic()
                            runId++
                        },
                        containerColor = if (colors.isPureDark) colors.pureBlack else colors.cyanLight,
                        contentColor = if (colors.isPureDark) colors.pureWhite else colors.ink,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("easter_egg_replay_btn")
                    )
                    PixelButton(
                        text = stringResource(R.string.btn_close),
                        icon = PixelIconType.CHECK,
                        onClick = {
                            view.performPixelTickHaptic()
                            onDismiss()
                        },
                        containerColor = if (colors.isPureDark) colors.pureWhite else colors.coral,
                        contentColor = if (colors.isPureDark) colors.pureBlack else colors.pureWhite,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("easter_egg_close_btn")
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawPixelMatrix(
    matrix: Array<String>,
    topLeft: Offset,
    cellWidth: Float,
    cellHeight: Float,
    colorMap: Map<Char, Color>
) {
    matrix.forEachIndexed { rowIdx, row ->
        row.forEachIndexed { colIdx, ch ->
            if (ch != '.') {
                val color = colorMap[ch] ?: return@forEachIndexed
                drawRect(
                    color = color,
                    topLeft = Offset(topLeft.x + colIdx * cellWidth, topLeft.y + rowIdx * cellHeight),
                    size = Size(cellWidth + 0.6f, cellHeight + 0.6f)
                )
            }
        }
    }
}

private fun DrawScope.drawMiniPixelNote(
    topLeft: Offset,
    unit: Float,
    color: Color
) {
    val coords = listOf(
        2 to 0, 3 to 0, 4 to 0,
        2 to 1, 4 to 1,
        2 to 2,
        0 to 3, 1 to 3, 2 to 3,
        0 to 4, 1 to 4
    )
    coords.forEach { (cx, cy) ->
        drawRect(
            color = color,
            topLeft = Offset(topLeft.x + cx * unit, topLeft.y + cy * unit),
            size = Size(unit + 0.4f, unit + 0.4f)
        )
    }
}

// 14x16 Speckled Pixel Easter Egg
private val PIXEL_EGG_MATRIX = arrayOf(
    ".....OOOO.....",
    "...OOWWWWO....",
    "..OWWYYYYWWO..",
    ".OWWYYYYYYWWO.",
    ".OWCCCCCCCCWO.",
    "OWCMMMMMMMMCWO",
    "OWWCCCCCCCCWWO",
    "OWWKKWWWWKKWWO",
    "OWWWKKWWKKWWWO",
    "OWPPPPPPPPPPWO",
    "OWPYYYYYYYYPWO",
    ".OWPPPPPPPPWO.",
    ".OWWCCCCCCWWO.",
    "..OWWCCCCWWO..",
    "...OOWWWWO....",
    ".....OOOO....."
)

// Top half (8 rows) & Bottom half (8 rows) for cracking animation
private val PIXEL_EGG_TOP_HALF = arrayOf(
    ".....OOOO.....",
    "...OOWWWWO....",
    "..OWWYYYYWWO..",
    ".OWWYYYYYYWWO.",
    ".OWCCCCCCCCWO.",
    "OWCMMMMMMMMCWO",
    "OWWCCCCCCCCWWO",
    "OWW..WWWW..WWO"
)

private val PIXEL_EGG_BOTTOM_HALF = arrayOf(
    "OWWW..WW..WWWO",
    "OWPPPPPPPPPPWO",
    "OWPYYYYYYYYPWO",
    ".OWPPPPPPPPWO.",
    ".OWWCCCCCCWWO.",
    "..OWWCCCCWWO..",
    "...OOWWWWO....",
    ".....OOOO....."
)

// 16x16 PixelBeat Chick DJ Mascot (arms up)
private val PIXEL_CHICK_UP_MATRIX = arrayOf(
    "....HHHHHHHH....",
    "...HCCCCCCCCCH..",
    "..HCOOOOOOOOCH..",
    ".HCOYYYYYYYYOCH.",
    ".HCYYLLYYLLYYCH.",
    ".HCYYEYYYYYEYCH.",
    ".HCYYYYBBYYYYCH.",
    "OHCYYYBBBBYYYCHO",
    "OYOYYYYYYYYYYOYO",
    "OYYOYYYYYYYYOYYO",
    ".OOYYYYYYYYYYOO.",
    "...OYYYYYYYYO...",
    "...OYYYYYYYYO...",
    "....OOYYYYOO....",
    "....BO....BO....",
    "...BBO....OBB..."
)

// 16x16 PixelBeat Chick DJ Mascot (arms down bounce)
private val PIXEL_CHICK_DOWN_MATRIX = arrayOf(
    "................",
    "....HHHHHHHH....",
    "...HCCCCCCCCCH..",
    "..HCOOOOOOOOCH..",
    ".HCOYYYYYYYYOCH.",
    ".HCYYLLYYLLYYCH.",
    ".HCYYEYYYYYEYCH.",
    ".HCYYYYBBYYYYCH.",
    ".OHCYYYYYYYYCHO.",
    "..OYYYYYYYYYYO..",
    ".OYYOYYYYYYOYYO.",
    ".OO.OYYYYYYO.OO.",
    "....OYYYYYYO....",
    "....OOYYYYOO....",
    "....BO....BO....",
    "...BBO....OBB..."
)

// 16x16 PixelBeat Chick DJ Mascot (blinking eyes)
private val PIXEL_CHICK_BLINK_MATRIX = arrayOf(
    "....HHHHHHHH....",
    "...HCCCCCCCCCH..",
    "..HCOOOOOOOOCH..",
    ".HCOYYYYYYYYOCH.",
    ".HCYYLLYYLLYYCH.",
    ".HCEEYYYYYYEECH.",
    ".HCYYYYBBYYYYCH.",
    "OHCYYYBBBBYYYCHO",
    "OYOYYYYYYYYYYOYO",
    "OYYOYYYYYYYYOYYO",
    ".OOYYYYYYYYYYOO.",
    "...OYYYYYYYYO...",
    "...OYYYYYYYYO...",
    "....OOYYYYOO....",
    "....BO....BO....",
    "...BBO....OBB..."
)
